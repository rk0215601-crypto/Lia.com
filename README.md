# KeyNova Keyboard — React Native
React Native Android setup/customization app with a native Android InputMethodService for the actual keyboard.

## Features
- Soft 3D / neumorphism-inspired customization screen and live keyboard preview
- Android enable/select keyboard setup
- English and basic direct-Devanagari Hindi layout
- Emoji, font style, voice typing, clipboard and More menu
- Local preferences; typed text is not uploaded

## Build
GitHub Actions builds a debug APK on pushes to `react-native-rebuild` or manual dispatch. Download the `KeyNova-ReactNative-debug-apk` artifact from Actions.

Local prerequisites: Node 20, JDK 17, Android SDK and Gradle 8.10.2.
```sh
npm install
gradle -p android assembleDebug
```

## Notes
- Android requires users to enable and select third-party keyboards manually.
- Hindi is a basic direct Devanagari layout, not phonetic transliteration.
- Voice recognition depends on the phone's speech service.
- Clipboard shows current Android clipboard content, not persistent history.
- Font styling affects keyboard labels, not text typed in other apps.
- Release signing is not configured; workflow creates a debug APK.
