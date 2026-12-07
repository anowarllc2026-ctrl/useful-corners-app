# ANOWAR AI Translator (Android starter)

Android app starter for translating visible English notification text into Bengali using on-device ML Kit Translation, then showing a small overlay.

## Build
Open this `anowar-translator` folder in Android Studio (Giraffe or newer), allow Gradle sync, then Build > Build APK(s).

## First-run setup
1. Install the APK on an Android phone.
2. Open ANOWAR AI Translator.
3. Enable Notification Access for this app.
4. Allow "Display over other apps".
5. The first translation may wait for the English-to-Bengali language model download.

## Important limits
- Android only. iOS does not allow an app to read all other apps' notifications this way.
- Only text exposed in notifications can be translated. Hidden message bodies cannot be read.
- Some apps suppress notification previews; those messages cannot be translated.
- This starter intentionally skips common OTP/verification-code messages.
- Notification access is sensitive. Review the permission carefully and only install a build you trust.
- The project has not yet been built or tested on a physical OPPO device. Android Studio build and device testing are still required.
