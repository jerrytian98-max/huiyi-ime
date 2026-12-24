<!-- SPDX-FileCopyrightText: 2015 - 2026 Rime community and Huiyi contributors -->
<!-- SPDX-License-Identifier: GPL-3.0-or-later -->

![Huiyi Keyboard · Tap to draft, swipe up for more context, swipe down to speak](doc/showcase/gestures-en.svg)

<h1 align="center">Say what you mean. Get a draft right in the chat.</h1>

<p align="center">
  <strong><a href="https://github.com/jerrytian98-max/huiyi-ime/releases/latest">Download the Android APK</a></strong> ·
  <a href="#quick-start">Quick start</a> ·
  <a href="#privacy">Privacy</a> ·
  <a href="README.md">简体中文</a>
</p>

**Huiyi (会意输入法)** is an open-source Chinese and English keyboard for Android, built on [Trime](https://github.com/osfans/trime) and [Rime](https://rime.im). Trigger a screenshot and the keyboard uses your chosen vision model to draft a reply at the cursor. **You can edit it. Only you press Send.**

> **Incoming**　Can we meet at three tomorrow? Could you send the outline before then?<br>
> **You swipe down and say**　Move it to Friday. I'll send the outline tonight. Keep it casual.<br>
> **Draft**　Tomorrow afternoon doesn't work for me. How about Friday? I'll send the outline tonight.

This is an example. Regular typing runs on your device. Screenshot replies require your own vision API key. Spoken instructions also require cloud transcription.

## See it in action

https://github.com/user-attachments/assets/fc7016b2-3290-434c-824e-d292b897e75d

By default, the first draft goes straight into the text field. To choose from three drafts instead, enable **提供多个回复选项** in AI settings. Regenerating reuses the same screenshot and instructions. Dismiss the panel and trigger a new capture to start over.

<p align="center">
  <img src="doc/showcase/chat.png" width="31%" alt="Open the keyboard and tap the center button">
  <img src="doc/showcase/choices.png" width="31%" alt="Pick one of three suggested replies or regenerate">
  <img src="doc/showcase/draft.png" width="31%" alt="Review the draft in the original chat field before sending">
</p>

<sub>Android emulator screenshots with a fictional conversation and mock replies. Open the keyboard, choose a reply, then edit the draft.</sub>

## One button, three gestures

| On the center button (会意一下) | What it does | Requirements |
| --- | --- | --- |
| **Tap** | Draft a reply from the visible conversation. | Vision model and screen capture permission |
| **Hold and swipe up** | Try to capture earlier messages as the chat scrolls. Release to combine the screenshots and draft a reply. | Vision model, Android 11+ and Quick Capture |
| **Hold and swipe down** | Tell Huiyi what to say or how to say it. Release to transcribe your instructions and capture the chat. | Vision model, capture permission, cloud transcription and microphone access |

**Hold the space bar** to dictate without taking a screenshot. Release to insert the transcript. The keyboard also supports Rime Ice Pinyin, QWERTY and nine-key layouts, English input, clipboard history and light and dark colors.

## Quick start

1. Open the [latest release](https://github.com/jerrytian98-max/huiyi-ime/releases/latest) and select the file ending in `arm64-debug.apk` under **Assets**. The debug-signed APK supports arm64 phones running Android 8.0 or later. [Direct download for v0.1.50](https://github.com/jerrytian98-max/huiyi-ime/releases/download/v0.1.50/huiyi-android-v0.1.50-arm64-debug.apk).
2. Open the app and follow the prompts to enable and select Huiyi. Building the dictionary can take a moment on first launch. You can now type without setting up any AI service.
3. Tap the gear on the keyboard, then **AI 设置 → 文字与图片模型**. Enter a full HTTPS endpoint, a model ID that supports images and your own API key. Tap **保存设置** to save.
4. Open a test chat with no sensitive information. Focus the text field, tap **会意一下** and follow Android's capture prompt. Review the draft before sending.

<details>
<summary><strong>Which API settings do I need?</strong></summary>

To try screenshot replies without cloud speech credentials, select **系统语音服务** under **语音输入 → 识别方式**. The two hold-to-talk gestures require a configured cloud transcription service.

| Setting | Value |
| --- | --- |
| 服务地址（HTTPS） | A complete OpenAI-compatible Chat Completions endpoint, such as `https://api.example.com/v1/chat/completions`. Replace this placeholder with your provider's actual URL. |
| AI 回复模型（需支持图片） | The ID of a vision model that accepts image input at that endpoint |
| 文字整理模型 | A text model ID from the same provider |
| 文字与 AI 回复 API Key | Your own API key. The public v0.1.50 build includes no service credentials. |
| AI 回复系统提示词 | Optional style instructions, for example “Keep it short. Don't make commitments on my behalf.” |

For voice gestures, choose Tencent Cloud ASR and supply your AppID, SecretId, SecretKey and recognition model, or configure a compatible transcription endpoint, model and key. Leaving the separate speech key blank reuses the text API key, so only configure trusted endpoints.

</details>

<details>
<summary><strong>Capture permissions, compatibility and missing drafts</strong></summary>

- Standard capture follows Android's permission prompts. On Android 11+, you can enable **快捷截屏** in AI settings and grant the corresponding accessibility permission in Android settings. You can revoke it at any time.
- Some devices restrict accessibility for sideloaded apps. If scrolling fails, try a single tap. Apps that block screenshots may return blank images or prevent capture.
- Huiyi tries to restore the original cursor. If the app changes focus, return to the original field and follow the prompt to insert or copy the draft manually.
- Only Android is supported today. Check the SHA-256 digest on the release page. If a signature mismatch forces you to uninstall first, back up your settings and dictionary.

</details>

## Privacy

Capture starts when you trigger it. **The entire visible screen may be included**, including notifications and avatars. Screenshots, transcribed instructions and your custom prompt go to your configured model provider. Cloud transcription sends audio to your speech provider. Providers may charge fees and retain data. Credentials are encrypted locally using Android Keystore. [Detailed privacy notes in Chinese](doc/PRIVACY.md).

## Compatibility and contributions

| Environment | Verification |
| --- | --- |
| Android 15 emulator · v0.1.50 | Single and scrolling captures, three suggestions, regeneration, cursor insertion and both color schemes tested with mock services |
| Samsung One UI and other physical devices | More reports needed, especially for capture permissions, scrolling and focus restoration |

Priorities include easier setup and more reliable scrolling and cursor restoration across devices. [Report your experience](https://github.com/jerrytian98-max/huiyi-ime/issues/new/choose) with device, OS, app version, steps and results. **Please omit private chats, recordings, API keys and unredacted logs.**

If Huiyi saved you a copy and paste, consider starring the project. [Contributions are welcome](.github/CONTRIBUTING.md).

<details>
<summary><strong>Build from source and explore the code</strong></summary>

Install JDK 17, the Android SDK and NDK, Python 3 and Git. In Windows PowerShell, run the following commands.

```powershell
git clone --recurse-submodules https://github.com/jerrytian98-max/huiyi-ime.git
cd huiyi-ime
./gradlew.bat :app:assembleDebug -PpublicRelease=true
```

With `JAVA_HOME` and `ANDROID_HOME` configured, you can also run `./script/Build-Android.ps1 -PublicRelease`. Public builds omit bundled credentials. Use your own signing key for distribution and store it securely.

Explore [gestures and requests](app/src/main/java/com/osfans/trime/ai/AiInputController.kt), [scrolling capture](app/src/main/java/com/osfans/trime/ai/AiAccessibilityCaptureService.kt), [draft insertion](app/src/main/java/com/osfans/trime/ai/AiCaptureInsertion.kt), [input schemas and dictionaries](app/src/main/assets/shared/) and [settings](app/src/main/java/com/osfans/trime/ui/main/settings/).

</details>

## License and credits

Licensed under [GPL-3.0-or-later](LICENSE). Thanks to [Trime](https://github.com/osfans/trime), [Rime](https://rime.im), [Rime Ice](https://github.com/iDvel/rime-ice), [OpenCC](https://github.com/BYVoid/OpenCC) and the [contributors](doc/AUTHORS). Third-party components and assets retain [their own licenses](app/src/main/assets/shared/licenses/).
