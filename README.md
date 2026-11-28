# ArcFox

A minimal, speed-focused Android browser prototype with an Arc-inspired UI and a built-in ad/tracker blocker. **Rebuilt around Android WebView** for reliable, fast APK builds.

## Why WebView now

The earlier GeckoView-based stack was closer to "Firefox-based", but it kept failing CI/builds due to engine/AGP/SDK dependency drift. This rebuild prioritizes a working APK:

- **Engine:** Android System WebView (Chromium-based on most devices)
- **UI:** Kotlin + Jetpack Compose, dark minimal bottom-bar layout, tab sheet
- **Blocking:** built-in host/suffix blocker via `WebViewClient.shouldInterceptRequest`
- **Speed:** single WebView with per-tab state save/restore, lean dependencies, R8/resource shrinking for release

## What’s included

```text
app/                         Android app (Kotlin + Compose + WebView)
  src/main/java/com/arcfox/browser/
    ArcFoxApp.kt
    MainActivity.kt
    engine/
      AdBlocker.kt           fast host/suffix request blocking
      BrowserTab.kt          tab model + WebView state bundle
      SessionManager.kt      tab lifecycle, URL normalize/search
    ui/
      BrowserScreen.kt       WebView + bottom bar + tab sheet
      BrowserViewModel.kt
      theme/
.github/workflows/build.yml  CI APK build
rust/adblock/                Rust core skeleton for future native engine work
```

## Build an APK (GitHub Actions)

1. Push to GitHub.
2. Run **Actions → Build Android APK**.
3. Download the `arcfox-debug-apk` artifact.

## Build locally

Prereqs: JDK 17, Android SDK Platform 35, Build-Tools 35.0.0.

```bash
chmod +x ./gradlew
./gradlew :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Notes

- This is a **prototype**. WebView gives reliability; GeckoView gave Firefox-engine fidelity. If you want Firefox/Gecko again later, add it as a separate engine backend once the app shell is stable.
- Ad blocking is currently a lightweight built-in host/suffix list. Expand with curated lists or a native engine later.
- Debug APK only; configure signing for release.
