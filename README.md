# HiStream TV

Android TV streaming launcher for Android 6.0 (API 23) and newer.

## Features
- Glass-style dark home screen with a red-and-black original streaming icon.
- Opens the HiStream catalogue at `https://histream.lol/explore?prov=hotstar`.
- Embedded ExoPlayer for supported direct MP4, HLS (`.m3u8`) and DASH (`.mpd`) media URLs.
- TV remote navigation and full-screen playback.

## Build
Requires JDK 17, Android SDK platform 35, and Gradle 8.9.

```bash
gradle :app:assembleDebug
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Playback notes
The app can play supported direct stream URLs with its embedded player. Some sites use DRM, protected streams, tokenized URLs, or custom web-player logic; those may remain playable only in the site's own player or may not work in Android WebView. The app does not bypass DRM, subscriptions, geoblocking, or other access controls.

Minimum Android version: 6.0 (API 23). Target SDK: 28.
