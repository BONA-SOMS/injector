# BONA Injector

BONA Injector is an Android floating developer workspace. It provides an optional on-screen overlay, a multi-language editor, and a local console for notes and development output.

> This project is a development overlay, not a game injector. It does not attach to other apps, modify game memory, bypass protections, or execute arbitrary code inside a game.

## Supported language modes
C, C++, C#, CS, Lua, Luau, Java, and Python editor modes with syntax-friendly editing. Language modes do not imply that a runtime/compiler is bundled.

## Build
Open this repository in Android Studio (JDK 17, Android Gradle Plugin 8.7.3 / Gradle 8.9), or download the **BONA Debug APK** from the GitHub Actions artifact after a successful workflow run.

## Overlay permission
Tap **Enable floating icon** in the app and grant Android's *Display over other apps* permission. Android may restrict overlays in secure screens or certain games.

## Project
- Kotlin
- Jetpack Compose
- Android min SDK 23, target SDK 35
- GitHub Actions builds a debug APK on pushes and manual runs
