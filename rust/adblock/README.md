# arcfox-adblock

Rust core for ArcFox's native ad blocking.

## Status

Phase 0 skeleton. The API is intentionally small so the Android app can wire
UniFFI/JNI before the real filter engine lands.

## Build (desktop/CI)

```bash
# Install targets
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android

# Build with cargo-ndk (example: arm64)
cargo ndk -t arm64-v8a -o ../../app/src/main/jniLibs build --release
```

## Next

- Replace placeholder with Brave's `adblock` crate or a custom matcher.
- Generate Kotlin bindings via UniFFI.
- Add a Gradle task to build/copy `.so` artifacts before Android build.
