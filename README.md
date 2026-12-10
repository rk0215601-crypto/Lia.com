# KeyNova Keyboard

A native Android keyboard starter project built with Kotlin.

## Features currently implemented
- Android Input Method Service (IME)
- Soft neumorphism-inspired keyboard keys
- Emoji quick insert
- Normal / bold key-label toggle
- Clipboard panel with recent clipboard items exposed by Android
- Voice-recognition intent handoff to an installed speech app
- More menu and number/symbol layout toggle
- English keyboard layout and Hindi IME subtype declaration

## Build
Open this repository in Android Studio and let Gradle sync. Build the APK with:
`./gradlew assembleDebug`

If the Gradle wrapper is not present, use Android Studio's Gradle sync/build or generate a wrapper with a locally installed Gradle.

## Enable
Install the APK, open KeyNova Keyboard, tap **Enable KeyNova**, enable it in Android input settings, then tap **Choose KeyNova Keyboard**.

## Notes
This is an initial functional starter, not a finished Play Store release. Hindi transliteration, a full font picker, theme editor, voice-result insertion, and automated tests still need implementation. Android may restrict clipboard history access depending on OS version and foreground state.


## Android APK build
A GitHub Actions workflow builds the debug APK on pushes to the default branch and uploads it as the `KeyNova-debug-apk` artifact. You can also start it manually from the Actions tab using **Build KeyNova Debug APK**.
