# ArcFox

A minimal, speed-focused Android browser prototype on **GeckoView** (Firefox engine), with an Arc-inspired UI direction, a bundled built-in blocker, and a Rust adblock core skeleton.

> Status: **prototype scaffold**. The code is structured to be built on desktop/CI with Android SDK. This environment (Termux) was used to generate and package the source.

## What's included

- **GeckoView browser core** - single `GeckoRuntime`, multi-tab `GeckoSession` management.
- **Arc-ish minimal UI** - dark Compose UI, bottom omnibar, tab sheet, blocked-count indicator.
- **Built-in blocking (two layers)**
  - **Native lightweight blocker**: `AdBlocker` host/suffix checks hooked into `NavigationDelegate.onLoadRequest` for fast early blocking.
  - **Bundled uBlock Origin**: `app/src/main/assets/extensions/uBlock0.xpi` installed via GeckoView `WebExtensionController.ensureBuiltIn(...)` at startup. Provides real filter-list coverage.
- **Speed/memory** - background tab parking (closes excess live GeckoSessions, restores URL/state on select), R8+resource shrinking in release, single runtime.
- **Rust skeleton** - `rust/adblock/` UniFFI-ready crate with aggressive release profile for the future native filter engine.
- **CI workflow** - `.github/workflows/build.yml` builds a debug APK on GitHub Actions and uploads it as an artifact.

## Project layout

```text
app/                         Android app (Kotlin + Compose + GeckoView)
  src/main/assets/extensions/uBlock0.xpi
  src/main/java/com/arcfox/browser/
    ArcFoxApp.kt             GeckoRuntime singleton + extension install
    MainActivity.kt
    engine/
      AdBlocker.kt           fast host/suffix blocker
      BrowserTab.kt          tab model + session state
      ExtensionManager.kt    bundled WebExtension install
      SessionManager.kt      tabs, parking, navigation, delegates
    ui/
      BrowserScreen.kt       GeckoView + bottom bar + tab sheet
      BrowserViewModel.kt
      theme/
rust/adblock/                Rust UniFFI skeleton
.github/workflows/build.yml  CI APK build
scripts/build-rust-android.sh
```

## Build an APK (recommended: GitHub Actions)

1. Push this repo to GitHub.
2. Open **Actions** → **Build Android APK** → run workflow (or push to `main`).
3. Download the `arcfox-debug-apk` artifact.

## Build locally (desktop/CI)

Prereqs: JDK 17, Android SDK Platform 35, Build-Tools 35.0.0.

```bash
chmod +x ./gradlew
./gradlew :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Rust native engine (Phase 3)

```bash
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
cargo install cargo-ndk
./scripts/build-rust-android.sh
```

Then generate UniFFI Kotlin bindings and call `should_block_url(...)` from the navigation path.

## Known prototype caveats

- **GeckoView API drift**: delegate signatures can vary by GeckoView version. If build fails, adjust `NavigationDelegate`/`GeckoResult`/`AllowOrDeny` usage against the pinned version in `gradle/libs.versions.toml`. The current pin is GeckoView 128 ESR for AGP 8.7 / compileSdk 35 compatibility.
- **Session restore**: parked tabs save/restore Gecko session state best-effort; full persistent session storage is still TODO.
- **uBlock in GeckoView**: extension behavior depends on GeckoView extension support for the bundled build. The native `AdBlocker` provides a fallback layer.
- **Not a signed release browser**: debug builds only. For release, configure signing, update channel, branding, and privacy review.

## Licensing / notices

- ArcFox source in this scaffold: add your chosen license before publishing.
- **GeckoView / Firefox components**: Mozilla Public License 2.0.
- **uBlock Origin** (`assets/extensions/uBlock0.xpi`): GPLv3. If you redistribute a build including it, comply with uBlock Origin's license and include corresponding source/notice obligations.
- Do not use Firefox/Mozilla trademarks for your browser name/branding without permission.
