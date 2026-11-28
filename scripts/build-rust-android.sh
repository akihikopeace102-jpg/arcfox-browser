#!/usr/bin/env bash
set -euo pipefail

# Builds the Rust adblock core for Android ABIs and copies .so files into jniLibs.
# Prereqs: rustup, cargo-ndk, Android NDK, targets installed.
#   rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
#   cargo install cargo-ndk

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
CRATE="$ROOT/rust/adblock"
OUT="$ROOT/app/src/main/jniLibs"

cd "$CRATE"
for TARGET in arm64-v8a armeabi-v7a x86_64; do
  echo "==> Building $TARGET"
  cargo ndk -t "$TARGET" -o "$OUT" build --release
done

echo "Done. .so files are in $OUT"
