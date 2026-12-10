"""Check the first-run Huiyi journey on the disposable AOSP API 35 emulator."""
from pathlib import Path
from adb_shell.adb_device import AdbDeviceTcp
import json
import re
import shlex
import time
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
evidence = root / 'build/test-evidence'
evidence.mkdir(parents=True, exist_ok=True)
pkg = 'com.rimeai.keyboard.debug'
ime = pkg + '/com.osfans.trime.ime.core.TrimeInputMethodService'
d = AdbDeviceTcp('127.0.0.1', 5557, default_transport_timeout_s=30)
d.connect(auth_timeout_s=5)

def shell(cmd):
    return d.shell(cmd, read_timeout_s=30, transport_timeout_s=30, timeout_s=35)

def nodes():
    output = shell('uiautomator dump /data/local/tmp/huiyi-window.xml')
    if 'dumped to:' not in output:
        return []
    return list(ET.fromstring(shell('cat /data/local/tmp/huiyi-window.xml')).iter('node'))

def find(text=None, resource_id=None, package=pkg, timeout=30):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        for n in nodes():
            if (package is None or n.get('package') == package) and (
                (text is not None and n.get('text') == text)
                or (resource_id is not None and n.get('resource-id') == resource_id)
            ):
                return n
        time.sleep(.4)
    raise AssertionError('Missing UI element: ' + ascii(text or resource_id))

def tap(n):
    x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
    shell(f'input tap {(x1+x2)//2} {(y1+y2)//2}')

def picture(name):
    shell('screencap -p /data/local/tmp/huiyi-screen.png')
    d.pull('/data/local/tmp/huiyi-screen.png', str(evidence / name))

def start(locale):
    shell('cmd locale set-app-locales ' + pkg + ' --locales ' + locale)
    shell('am force-stop ' + pkg)
    shell('am start -W -n ' + pkg + '/com.osfans.trime.ui.main.MainActivity')

result = {'ai_api_called': False}
original_enabled = shell('settings get secure enabled_input_methods').strip()
original_selected = shell('settings get secure default_input_method').strip()
original_locales = shell('cmd locale get-app-locales ' + pkg)
try:
    shell('ime set com.android.inputmethod.latin/.LatinIME')
    shell('ime disable ' + ime)
    start('en-US')
    find('Enable the keyboard')
    picture('huiyi-setup-english.png')
    start('zh-TW')
    find('啟用會意輸入法')
    result['locales'] = 'PASS: English and Traditional Chinese first-run labels'

    start('zh-CN')
    find('启用会意输入法')
    picture('huiyi-setup-enable.png')
    shell('input swipe 925 1110 180 1110 450')
    find('第 1 步，共 2 步')
    assert not any(n.get('text') == '下一步' for n in nodes())

    # Cancelling the system settings visit keeps the user at the pending step.
    tap(find('打开系统设置'))
    find('Huiyi Keyboard (Internal Test)', package='com.android.settings')
    shell('input keyevent KEYCODE_BACK')
    find('启用会意输入法')
    tap(find('稍后设置'))
    find('设置会意输入法')
    start('zh-CN')
    tap(find('设置会意输入法'))
    find('启用会意输入法')
    result['skip'] = 'PASS: defer setup, reopen settings, and resume from the settings home'

    tap(find('打开系统设置'))
    label = find('Huiyi Keyboard (Internal Test)', package='com.android.settings')
    _, top, _, bottom = map(int, re.findall(r'\d+', label.get('bounds')))
    # Use the switch rather than the row, which opens the keyboard's settings.
    switches = [n for n in nodes() if n.get('class') == 'android.widget.Switch']
    toggle = next(n for n in switches if top < int(re.findall(r'\d+', n.get('bounds'))[1]) < bottom)
    picture('huiyi-system-input-methods.png')
    tap(toggle)
    tap(find('OK', package='com.android.settings'))
    find('Huiyi Keyboard (Internal Test)', package='com.android.settings')
    assert ime in shell('settings get secure enabled_input_methods')
    shell('input keyevent KEYCODE_BACK')
    find('切换到会意输入法')
    picture('huiyi-setup-select.png')

    tap(find('打开输入法列表'))
    find('Huiyi Keyboard (Internal Test)', package=None)
    shell('input keyevent KEYCODE_BACK')
    find('切换到会意输入法')
    tap(find('打开输入法列表'))
    tap(find('Huiyi Keyboard (Internal Test)', package=None))
    find('设置完成')
    picture('huiyi-setup-ready.png')
    assert shell('settings get secure default_input_method').strip() == ime
    result['system_ime_ui'] = 'PASS: system enable and picker, cancellation and automatic progression'
    print('PASS actual Android settings and input-method picker', flush=True)

    tap(find('试打一下'))
    practice_screen = nodes()
    if any(n.get('text') == '正在准备拼音词库' for n in practice_screen):
        picture('huiyi-setup-preparing.png')
        result['dictionary_wait'] = 'PASS: preparation message displayed while Pinyin was unavailable'
    find('输入文本', timeout=180)
    assert 'mInputShown=true' in shell('dumpsys input_method')
    picture('huiyi-setup-try-input.png')
    # The keyboard draws its keys itself. Tap the default layout on the 1080×2400 AVD.
    shell('input tap 750 2020; input tap 805 1720; input tap 640 1880; input tap 116 1880; input tap 910 1720; input tap 540 2170')
    find('你好')
    shell('input tap 86 2170; input tap 640 1880; input tap 805 1720')
    find('你好hi')
    picture('huiyi-setup-try-typed.png')
    result['practice'] = 'PASS: one tap opened the practice field; Huiyi typed 你好 and hi'
    print('PASS first typing in Chinese and English', flush=True)
    shell('input keyevent KEYCODE_BACK')
    if any(n.get('text') == '测试输入' for n in nodes()):
        shell('input keyevent KEYCODE_BACK')
    find('会意输入法（内测）')
    find('听懂话，看懂意')
    assert not any(n.get('text') in ('没有通知权限', '设置会意输入法') for n in nodes())
    picture('huiyi-main.png')
    tap(find('AI 设置'))
    find('会意 AI 设置')
    assert 'AiSettingsActivity' in shell('dumpsys activity activities')
    result['simplified_ui'] = 'PASS: setup, settings home, and AI settings entry'
    print('PASS main title, slogan and AI settings', flush=True)
finally:
    shell('am force-stop ' + pkg)
    shell('settings put secure enabled_input_methods ' + shlex.quote(original_enabled))
    shell('settings put secure default_input_method ' + shlex.quote(original_selected))
    match = re.search(r'\[(.*?)\]', original_locales)
    shell('cmd locale set-app-locales ' + pkg + (' --locales ' + shlex.quote(match[1]) if match and match[1] else ''))
    d.close()
(evidence / 'huiyi-brand-ui-result.json').write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding='utf-8')
