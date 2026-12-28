#!/usr/bin/env bash
# verify_apk_host_assets.sh — verify built APK bundles required arm64 host binaries,
# uncompressed assets/bootstrap.tar, and zero embedded rootfs archives.
set -euo pipefail

APK="${1:-}"
if [ -z "$APK" ] || [ ! -f "$APK" ]; then
  echo "Usage: $0 <path-to-apk>" >&2
  exit 2
fi

fail=0
echo "=== verifying host assets in $APK ==="

for entry in \
  "lib/arm64-v8a/libbash.so" \
  "lib/arm64-v8a/libproot.so" \
  "lib/arm64-v8a/libloader.so" \
  "lib/arm64-v8a/libloader32.so" \
  "lib/arm64-v8a/libpulseaudio.so" \
  "lib/arm64-v8a/libpactl.so"; do
  if [ "$(unzip -l "$APK" | grep -c " $entry$")" -gt 0 ]; then
    echo "  [OK] $entry"
  else
    echo "  [MISSING] $entry"
    fail=1
  fi
done

bootstrap_count="$(unzip -l "$APK" | grep -c " assets/bootstrap.tar$" || true)"
if [ "$bootstrap_count" -gt 0 ]; then
  method=$(unzip -v "$APK" | grep " assets/bootstrap.tar$" | awk '{print $2}')
  if [ "$method" = "Stored" ]; then
    echo "  [OK] assets/bootstrap.tar stored uncompressed"
  else
    echo "  [FAIL] assets/bootstrap.tar compressed ($method) — check noCompress"
    fail=1
  fi
else
  echo "  [MISSING] assets/bootstrap.tar"
  fail=1
fi

rootfs_entries=$(unzip -l "$APK" | grep -c "assets/rootfs/" || true)
if [ "$rootfs_entries" -eq 0 ]; then
  echo "  [OK] zero assets/rootfs/* entries (on-demand download)"
else
  echo "  [FAIL] APK contains $rootfs_entries assets/rootfs/* entries — must be zero"
  fail=1
fi

for so in libsoxr.so libandroid-execinfo.so libFLAC.so libmp3lame.so; do
  if [ "$(unzip -l "$APK" | grep -c " assets/pulse-runtime/$so$")" -gt 0 ]; then
    echo "  [OK] assets/pulse-runtime/$so"
  else
    echo "  [MISSING] assets/pulse-runtime/$so"
    fail=1
  fi
done

[ "$fail" -eq 0 ] && echo "PASS" || { echo "FAIL"; exit 1; }
