#!/usr/bin/env bash
# mirror_rootfs_release.sh — download, SHA-256 verify, and upload the 12 pinned
# Linux rootfs archives (+ sha256sums.txt) to this repository's `rootfs` release,
# and optionally mirror desktop theme assets to `desktop-assets-v1`.
#
# Usage:
#   ./scripts/mirror_rootfs_release.sh <source-rootfs-base-url> [target-repo] [source-assets-base-url]
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SRC_BASE="${1:?usage: $0 <source-rootfs-base-url> [owner/repo] [source-assets-base-url]}"
TARGET_REPO="${2:-ayush-code303/ShellSpace}"
ASSETS_BASE="${3:-}"
TAG="rootfs"
ASSETS_TAG="desktop-assets-v1"
WORKDIR="${ROOT}/.rootfs-mirror-tmp"

mkdir -p "$WORKDIR"
trap 'rm -rf "$WORKDIR"' EXIT

# Parse the 12 canonical name|sha256 pairs directly from DistroInstallProfile.kt (SSOT)
mapfile -t PINS < <(awk '
  /const val [A-Z_]+ROOTFS_NAME = "/ {
    n = $0; sub(/^.*ROOTFS_NAME = "/, "", n); sub(/".*$/, "", n)
    name = n; next
  }
  /const val [A-Z_]+ROOTFS_SHA256 =/ { pending = 1; next }
  pending && /^[[:space:]]*"[0-9a-f]{64}"/ {
    sha = $0; sub(/^[[:space:]]*"/, "", sha); sub(/".*$/, "", sha)
    if (name != "") { print name "|" sha }
    name = ""; pending = 0
  }
' "$ROOT/app/src/main/kotlin/com/shellspace/desktop/core/install/DistroInstallProfile.kt")

if [ "${#PINS[@]}" -ne 12 ]; then
  echo "ERROR: expected 12 rootfs pins from DistroInstallProfile.kt, got ${#PINS[@]}" >&2
  exit 1
fi

if ! gh release view "$TAG" -R "$TARGET_REPO" >/dev/null 2>&1; then
  gh release create "$TAG" -R "$TARGET_REPO" \
    --title "ShellSpace Linux Rootfs Archives (12 distros)" \
    --notes "Pinned aarch64 Linux rootfs archives verified by SHA-256."
fi

SUMS_FILE="$WORKDIR/sha256sums.txt"
: > "$SUMS_FILE"

for entry in "${PINS[@]}"; do
  name="${entry%%|*}"
  expected_sha="${entry##*|}"
  out="$WORKDIR/$name"
  echo "[*] Fetching $name..."
  curl -fL --retry 3 -o "$out" "${SRC_BASE%/}/$name"
  actual_sha="$(sha256sum "$out" | awk '{print $1}')"
  if [ "$actual_sha" != "$expected_sha" ]; then
    echo "ERROR: SHA-256 mismatch for $name (got $actual_sha, expected $expected_sha)" >&2
    exit 1
  fi
  echo "${actual_sha}  ${name}" >> "$SUMS_FILE"
  echo "  [OK] $name verified — uploading to $TARGET_REPO@$TAG"
  gh release upload "$TAG" "$out" -R "$TARGET_REPO" --clobber
  rm -f "$out"
done

gh release upload "$TAG" "$SUMS_FILE" -R "$TARGET_REPO" --clobber
echo "All 12 pinned rootfs archives + sha256sums.txt verified and mirrored to $TARGET_REPO@$TAG."

if [ -n "$ASSETS_BASE" ]; then
  if ! gh release view "$ASSETS_TAG" -R "$TARGET_REPO" >/dev/null 2>&1; then
    gh release create "$ASSETS_TAG" -R "$TARGET_REPO" \
      --title "ShellSpace Desktop Assets v1" \
      --notes "Shared desktop theme, icon, cursor, font, and wallpaper packs for ShellSpace guests."
  fi
  for asset in cursor.zip font.zip icons.zip theme.zip wallpaper.png wallpaper.zip; do
    out="$WORKDIR/$asset"
    echo "[*] Fetching desktop asset $asset..."
    curl -fL --retry 3 -o "$out" "${ASSETS_BASE%/}/$asset"
    echo "  [OK] uploading $asset to $TARGET_REPO@$ASSETS_TAG"
    gh release upload "$ASSETS_TAG" "$out" -R "$TARGET_REPO" --clobber
    rm -f "$out"
  done
  echo "All desktop assets mirrored to $TARGET_REPO@$ASSETS_TAG."
fi
