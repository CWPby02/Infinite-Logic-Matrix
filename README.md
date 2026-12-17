# CWP Video Studio

An offline-first Android coding-reel and video-editing studio starter built with Kotlin and Jetpack Compose.

## Current foundation
- Kotlin + Jetpack Compose + Material 3
- AndroidX Media3 playback/export dependencies
- HTML editor with Android WebView live preview
- WPM-based typing simulation
- GitHub Actions debug APK build

## Build
Open this project in Android Studio with JDK 17 and Android SDK 36, sync Gradle, then run the app. The GitHub Actions workflow installs Gradle 8.13 and builds a debug APK.

## Roadmap
1. Coding Studio: responsive 9:16 / 16:9 workspace, advanced editor, typing playback and audio.
2. Typography and reusable motion templates.
3. Multi-track video/audio timeline and export.
4. Offline-first assistive tools.

## Engineering notes
- This is an initial foundation, not a finished editor or recorder.
- FFmpegKit is retired/archived and is intentionally not included. Media3 and Android platform APIs are the initial media foundation.
- MP4 capture, audio synchronization, syntax highlighting and production export still need implementation and device testing.
- No paid API is required by this starter.
