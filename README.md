<!-- SPDX-FileCopyrightText: 2015 - 2026 Rime community and Huiyi contributors -->
<!-- SPDX-License-Identifier: GPL-3.0-or-later -->

![会意输入法 · Huiyi Keyboard ｜ 轻点回复、上滑截长图、下滑说想法](doc/showcase/gestures.svg)

<h1 align="center">说一句你想怎么回，AI 看懂聊天，帮你写好</h1>

<p align="center">
  <strong><a href="https://github.com/jerrytian98-max/huiyi-ime/releases/latest">下载最新 Android APK</a></strong> ·
  <a href="#第一次使用">首次配置</a> ·
  <a href="doc/PRIVACY.md">隐私说明</a> ·
  <a href="README.en.md">English</a>
</p>

**会意输入法**是一款基于 [Trime](https://github.com/osfans/trime) 和 [Rime](https://rime.im) 的开源安卓中英文输入法。你主动截图后，AI 结合聊天内容和你的要求，把草稿填回当前输入框。**你可以继续改，发送由你决定。**

> **对方**　明天下午三点能开个会吗？开会前把提纲发我一份吧。<br>
> **你按住「会意一下」下滑，说**　改到周五，提纲今晚给，别太客气。<br>
> **输入框里的草稿**　明天下午我没空，改到周五行吗？提纲今晚发你。

普通打字在本机完成。截图回复需要自备视觉模型 API Key，下滑说要求还需云端语音服务。上面是示例对话。

## 看它怎么回

https://github.com/user-attachments/assets/fc7016b2-3290-434c-824e-d292b897e75d

默认直接填入第一条草稿。想自己挑一句，打开 **AI 设置 → 提供多个回复选项**。点「再次生成」会沿用本次截图和要求，退出后再次触发会重新截图。

<p align="center">
  <img src="doc/showcase/chat.png" width="31%" alt="第一步，在聊天输入框中调出键盘，点击会意一下">
  <img src="doc/showcase/choices.png" width="31%" alt="第二步，从三条 AI 回复中选择一条，或再次生成">
  <img src="doc/showcase/draft.png" width="31%" alt="第三步，草稿已填回原输入框，等待编辑或发送">
</p>

<sub>三张图依次展示唤起键盘、挑选回复和填入草稿。截图来自 Android 模拟器，使用虚构聊天和本地模拟回复。</sub>

## 一个按键，三种用法

| 在「会意一下」上操作 | 适合什么时候用 | 需要什么 |
| --- | --- | --- |
| **轻点** | 看当前屏幕上的对话，拟一条回复 | 视觉模型、截屏授权 |
| **按住上滑** | 前面还有几屏聊天，尝试边滚动边截取，松手后拼接并生成 | 视觉模型、Android 11+、快捷截屏 |
| **按住下滑** | 想改时间、拒绝邀请，或指定语气。说完松手，键盘转写要求后截图 | 视觉模型、截屏授权、云端语音、麦克风 |

只想把说的话打出来？**长按空格说话，松开转写**，不需要截图。日常输入内置雾凇拼音，支持全键盘、九宫格、英文、剪贴板和深浅配色。

## 第一次使用

1. **安装键盘。** 在[最新版本](https://github.com/jerrytian98-max/huiyi-ime/releases/latest)的 **Assets** 中选择以 `arm64-debug.apk` 结尾的文件。当前提供 Android 8.0+ 的 arm64 调试签名包。[直接下载 v0.1.50 APK](https://github.com/jerrytian98-max/huiyi-ime/releases/download/v0.1.50/huiyi-android-v0.1.50-arm64-debug.apk)。
2. **启用并选中会意输入法。** 打开应用，按引导完成系统设置。首次部署词库需要一点时间。只用中英文输入，到这里就可以了。
3. **配置截图回复。** 点键盘左上角齿轮，进入 **AI 设置 → 文字与图片模型**。填入服务商提供的完整 HTTPS 地址、支持图片输入的模型名和自己的 Key，然后点「保存设置」。
4. **试一次。** 打开一段不含隐私的测试对话，点进输入框，轻点「会意一下」，按系统提示授权截图。检查草稿后再发送。

<details>
<summary><strong>模型怎么填？只用截图回复也要配置语音吗？</strong></summary>

只试截图回复时，可在「语音输入 → 识别方式」选「系统语音服务」，无需填写云端语音凭证。长按空格和下滑说要求需要另外配置云端语音。

| 设置项 | 填写内容 |
| --- | --- |
| 服务地址（HTTPS） | 兼容 OpenAI Chat Completions 的完整地址，例如 `https://api.example.com/v1/chat/completions`。示例域名请替换，不能只填主机名。 |
| AI 回复模型（需支持图片） | 服务商提供的视觉模型 ID，确认该接口支持图片输入。纯文本模型无法读图。 |
| 文字整理模型 | 同一服务支持的文本模型 ID |
| 文字与 AI 回复 API Key | 自己的密钥。v0.1.50 公开包不附带服务凭证。 |
| AI 回复系统提示词 | 可选，例如「先说结论，像平时聊天一样，别替我承诺时间。」 |

要用语音手势，在「识别方式」选择腾讯云语音识别，填写 AppID、SecretId、SecretKey 和识别模型，或选择兼容接口云端转写，填写转写地址、模型和密钥。语音 Key 留空时会沿用文字 Key，请确认两个接口都可信。

</details>

<details>
<summary><strong>为什么每次都要授权？长截图或回填失败怎么办？</strong></summary>

- 普通截图按 Android 提示授权。Android 11 及以上可在「AI 设置 → 截屏与权限」开启「快捷截屏」，再到系统无障碍设置手动授权。随时可以关闭。
- 有些系统会限制侧载应用的无障碍权限，部分聊天页面不支持滚动截图。可以先轻点试单屏截图。受保护的页面可能黑屏或无法截图。
- 键盘会尝试恢复之前的光标。如果应用切换了输入框或焦点丢失，请回到原输入框，按提示复制或手动插入。
- 当前仅提供 Android 版。安装前可在发布页核对 SHA-256。签名不兼容时可能需要卸载旧版，请先备份词库和设置。

</details>

## 哪些内容会发出去？

截图由你主动触发。**整个可见屏幕都可能出现在图片里**，包括通知和头像。截图、回复要求和自定义提示词会发给你选择的模型服务商。云端转写会上传录音，服务商可能收费或保留数据。密钥通过 Android Keystore 加密保存在本机。详见[隐私说明](doc/PRIVACY.md)。

## 兼容性与参与

| 环境 | 已验证的范围 |
| --- | --- |
| Android 15 模拟器 · v0.1.50 | 使用模拟服务验证单屏和滚动截图、三条候选、再次生成、光标回填和深浅配色 |
| 三星 One UI 及其他品牌真机 | 仍需更多实测，尤其是截屏授权、页面滚动和焦点恢复 |

接下来优先关注首次配置、不同机型的长截图和回填体验。欢迎[反馈兼容性](https://github.com/jerrytian98-max/huiyi-ime/issues/new/choose)，附上机型、系统与应用版本、操作步骤和结果。**请勿上传真实聊天、录音、密钥或未脱敏的日志。**

如果会意帮你少了一次复制粘贴，欢迎点个 **Star**，也欢迎[参与开发](.github/CONTRIBUTING.md)。

<details>
<summary><strong>从源码构建与代码导览</strong></summary>

准备 JDK 17、Android SDK/NDK、Python 3 和 Git。以下为 Windows PowerShell 命令。

```powershell
git clone --recurse-submodules https://github.com/jerrytian98-max/huiyi-ime.git
cd huiyi-ime
./gradlew.bat :app:assembleDebug -PpublicRelease=true
```

配置好 `JAVA_HOME`、`ANDROID_HOME` 后，也可运行 `./script/Build-Android.ps1 -PublicRelease`。公开构建不嵌入服务凭证。自行发行时请使用并妥善保管自己的签名密钥。

从[手势与请求流程](app/src/main/java/com/osfans/trime/ai/AiInputController.kt)、[滚动截图](app/src/main/java/com/osfans/trime/ai/AiAccessibilityCaptureService.kt)、[回复回填](app/src/main/java/com/osfans/trime/ai/AiCaptureInsertion.kt)、[方案和词库](app/src/main/assets/shared/)或[设置界面](app/src/main/java/com/osfans/trime/ui/main/settings/)开始阅读。

</details>

## 许可与致谢

本项目遵循 [GPL-3.0-or-later](LICENSE)。感谢 [Trime](https://github.com/osfans/trime)、[Rime](https://rime.im)、[雾凇拼音](https://github.com/iDvel/rime-ice)、[OpenCC](https://github.com/BYVoid/OpenCC) 和[贡献者](doc/AUTHORS)。第三方组件与资源保留[各自许可](app/src/main/assets/shared/licenses/)。
