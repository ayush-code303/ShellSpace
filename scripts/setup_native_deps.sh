#!/usr/bin/env bash
# setup_native_deps.sh — fetch pinned upstream native source trees required to
# compile libXlorie (termux-x11) and custom-prefix Termux host packages.
#
# Usage:
#   ./scripts/setup_native_deps.sh --all        # termux-packages + 16 X11 repos
#   ./scripts/setup_native_deps.sh --bootstrap  # native/termux-packages only
#   ./scripts/setup_native_deps.sh --x11        # termux-x11/src/main/cpp/* only
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MODE="${1:---all}"

fetch_pinned() {
  local rel_path="$1"
  local url="$2"
  local sha="$3"
  local dest="$ROOT/$rel_path"

  if [ -d "$dest/.git" ]; then
    local cur
    cur="$(git -C "$dest" rev-parse HEAD 2>/dev/null || true)"
    if [ "$cur" = "$sha" ]; then
      echo "  [OK] $rel_path @ ${sha:0:12}"
      return 0
    fi
  fi

  echo "  [FETCH] $rel_path @ ${sha:0:12}"
  rm -rf "$dest"
  mkdir -p "$(dirname "$dest")"
  git init -q "$dest"
  git -C "$dest" remote add origin "$url"
  git -C "$dest" fetch --depth=1 origin "$sha" || {
    echo "  [FALLBACK] shallow SHA fetch unavailable; performing full clone for $rel_path"
    rm -rf "$dest"
    git clone "$url" "$dest"
  }
  git -C "$dest" checkout --detach -q "$sha"
}

if [ "$MODE" = "--all" ] || [ "$MODE" = "--bootstrap" ]; then
  echo "=== Fetching native/termux-packages ==="
  fetch_pinned "native/termux-packages" "https://github.com/termux/termux-packages.git" "ebe0dcc596f9b79fc443ec61f769475136c834e6"
fi

if [ "$MODE" = "--all" ] || [ "$MODE" = "--x11" ]; then
  echo "=== Fetching termux-x11 native C/C++ dependencies (16 repos) ==="
  fetch_pinned "termux-x11/src/main/cpp/bzip2"        "https://gitlab.com/bzip2/bzip2.git"                      "6a8690fc8d26c815e798c588f796eabe9d684cf0"
  fetch_pinned "termux-x11/src/main/cpp/libepoxy"     "https://github.com/anholt/libepoxy.git"                  "c84bc9459357a40e46e2fec0408d04fbdde2c973"
  fetch_pinned "termux-x11/src/main/cpp/libfontenc"   "https://gitlab.freedesktop.org/xorg/lib/libfontenc.git"  "780d1f6f192a331de7b298a96e23ebc44d2a884b"
  fetch_pinned "termux-x11/src/main/cpp/libtirpc"     "https://github.com/alisw/libtirpc.git"                   "5ca4ca92f629d9d83e83544b9239abaaacf0a527"
  fetch_pinned "termux-x11/src/main/cpp/libx11"       "https://gitlab.freedesktop.org/xorg/lib/libx11.git"      "6c75545a1deb51f5903992c52af6bc35cc9bc103"
  fetch_pinned "termux-x11/src/main/cpp/libxau"       "https://gitlab.freedesktop.org/xorg/lib/libxau.git"      "a9c65683e68b3a4349afee5d7673b393fb924d2e"
  fetch_pinned "termux-x11/src/main/cpp/libxcvt"      "https://gitlab.freedesktop.org/xorg/lib/libxcvt.git"     "dd8631c61465cc0de5e476c7a98e56528d62b163"
  fetch_pinned "termux-x11/src/main/cpp/libxdmcp"     "https://gitlab.freedesktop.org/xorg/lib/libxdmcp.git"    "1192d3bc407348ff316bd3bffc791b3ac73f591b"
  fetch_pinned "termux-x11/src/main/cpp/libxfont"     "https://gitlab.freedesktop.org/xorg/lib/libxfont.git"    "88b9df882c0ea91d7bb468aa4792ef1b6f13aa9d"
  fetch_pinned "termux-x11/src/main/cpp/libxkbfile"   "https://gitlab.freedesktop.org/xorg/lib/libxkbfile.git"  "42e5dedd7fd3c7c73f3870a8751893c03c1afc69"
  fetch_pinned "termux-x11/src/main/cpp/libxshmfence" "https://gitlab.freedesktop.org/xorg/lib/libxshmfence.git" "89f064748554e11832a3ec783945e1f4c7fe846e"
  fetch_pinned "termux-x11/src/main/cpp/libxtrans"    "https://gitlab.freedesktop.org/xorg/lib/libxtrans.git"   "cf05ba4a10c90da2c63805a5375e983b174e28b0"
  fetch_pinned "termux-x11/src/main/cpp/pixman"       "https://gitlab.freedesktop.org/pixman/pixman.git"        "9cc163c9da0fb4da430641715313d95a6ec466d9"
  fetch_pinned "termux-x11/src/main/cpp/xkbcomp"      "https://gitlab.freedesktop.org/xorg/app/xkbcomp.git"     "2c7789785981ad1fce3858c726615b49293f7de0"
  fetch_pinned "termux-x11/src/main/cpp/xorgproto"    "https://gitlab.freedesktop.org/xorg/proto/xorgproto.git" "fcb7e9a1a0b593a44740d83b0babddd331fea830"
  fetch_pinned "termux-x11/src/main/cpp/xserver"      "https://gitlab.freedesktop.org/xorg/xserver.git"         "65d790bd208ec380b196eb98f144abb0b32e334d"
fi

echo "Native dependencies ready."
