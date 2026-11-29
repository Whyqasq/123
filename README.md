# StudyGuard — Android browser starter

StudyGuard is a small Android WebView browser starter for opening **Всеосвіта** and **На Урок** in one app.

## Included
- Two platform shortcuts.
- WebView with JavaScript, DOM storage and cookies enabled for normal site operation.
- Fullscreen / immersive UI.
- Screen-pinning request through Android `startLockTask()`.
- WebView state restoration and cookie flushing.
- Focus-loss status message.
- HTTPS-only content settings (mixed content disabled), file access disabled, Safe Browsing enabled.

## Important limitations
- This app does **not** hide app switching, defeat a website's proctoring/anti-cheating checks, or suppress Google Assistant.
- Android does not let an ordinary app silently intercept the Home key. `startLockTask()` invokes Android's user-visible screen-pinning behavior on a regular phone. Strong kiosk enforcement requires the device to be provisioned as a Device Owner by an administrator.
- Websites may behave differently in WebView than in Chrome. Test sign-in, CAPTCHA, file uploads, video, and test submission before relying on it.
- This starter has not been compiled or tested on a physical device in this environment.

## Open in Android Studio
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open this `StudyGuard` folder.
3. Allow Gradle sync and install missing SDK components if prompted.
4. Connect an Android phone with USB debugging enabled, or create an emulator.
5. Press Run.

## Project settings
- Application ID: `com.studyguard.browser`
- Minimum Android: 6.0 (API 23)
- Target SDK: 35
- Kotlin + Android WebView

## Responsible use
Use only on devices you own or are authorized to administer, and follow the assessment rules of your school/university.
