#!/usr/bin/env bash
# package_host_assets.sh — stage host bootstrap + jniLibs into app/src/main.
#
# Usage:
#   ./scripts/package_host_assets.sh [com.shellspace.desktop]
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APP_ID="${1:-com.shellspace.desktop}"
BOOTSTRAP_SRC="$ROOT/native/bootstrap/$APP_ID"
OUT_ASSETS="$ROOT/app/src/main/assets"
OUT_JNI="$ROOT/app/src/main/jniLibs"

sha256_of() {
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum "$1" | awk '{print $1}'
  else
    shasum -a 256 "$1" | awk '{print $1}'
  fi
}

if [ "$APP_ID" != "com.shellspace.desktop" ]; then
  echo "ERROR: unsupported application id '$APP_ID' (expected com.shellspace.desktop)" >&2
  exit 2
fi

missing=0
for f in \
  "$BOOTSTRAP_SRC/bootstrap.tar" \
  "$BOOTSTRAP_SRC/jniLibs/arm64-v8a/libbash.so" \
  "$BOOTSTRAP_SRC/jniLibs/arm64-v8a/libproot.so" \
  "$BOOTSTRAP_SRC/jniLibs/arm64-v8a/libloader.so" \
  "$BOOTSTRAP_SRC/jniLibs/arm64-v8a/libloader32.so" \
  "$BOOTSTRAP_SRC/jniLibs/arm64-v8a/libpulseaudio.so" \
  "$BOOTSTRAP_SRC/jniLibs/arm64-v8a/libpactl.so"; do
  if [ ! -f "$f" ]; then
    echo "ERROR: missing $f — run build_packages_for_appid.sh + assemble_bootstrap.py first" >&2
    missing=1
  fi
done
if [ "$missing" -eq 1 ]; then exit 1; fi

mkdir -p "$OUT_ASSETS" "$OUT_JNI/arm64-v8a"
cp -f "$BOOTSTRAP_SRC/bootstrap.tar" "$OUT_ASSETS/bootstrap.tar"
cp -f "$BOOTSTRAP_SRC/jniLibs/arm64-v8a/"*.so "$OUT_JNI/arm64-v8a/"

mkdir -p "$OUT_ASSETS/pulse-runtime"
lib_root="$BOOTSTRAP_SRC/root/data/data/$APP_ID/files/usr/lib"
for so in libsoxr.so libsoxr-lsr.so libandroid-execinfo.so libFLAC.so libmp3lame.so; do
  if [ -e "$lib_root/$so" ]; then
    cp -fL "$lib_root/$so" "$OUT_ASSETS/pulse-runtime/$so"
  elif tar -tf "$BOOTSTRAP_SRC/bootstrap.tar" "usr/lib/$so" >/dev/null 2>&1; then
    tar -xOf "$BOOTSTRAP_SRC/bootstrap.tar" "usr/lib/$so" > "$OUT_ASSETS/pulse-runtime/$so"
  fi
done

echo "=== staged host assets for $APP_ID ==="
echo "  app/src/main/assets/bootstrap.tar  $(du -h "$OUT_ASSETS/bootstrap.tar" | awk '{print $1}')  sha256=$(sha256_of "$OUT_ASSETS/bootstrap.tar")"
echo "  app/src/main/assets/pulse-runtime/ $(ls "$OUT_ASSETS/pulse-runtime" 2>/dev/null | tr '\n' ' ')"
echo "  app/src/main/jniLibs/arm64-v8a/    $(ls "$OUT_JNI/arm64-v8a" | tr '\n' ' ')"
