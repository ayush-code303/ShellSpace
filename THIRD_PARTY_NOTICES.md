# Third-Party Software Notices

This inventory lists third-party open-source components incorporated into, compiled with,
or referenced at runtime by **ShellSpace** (`com.shellspace.desktop`).

| Component | Location | License | Upstream |
|---|---|---|---|
| Android Linux orchestrator base | `app/`, `scripts/`, `native/` | GPL-3.0 | <https://github.com/zenithblue-oss/fluxlinux> |
| Termux terminal-emulator &amp; view (`v0.118.0`) | `terminal-emulator/`, Gradle dep | GPL-3.0 | <https://github.com/termux/termux-app> |
| Termux:X11 Android &amp; native `libXlorie` server | `termux-x11/`, `stub/` | GPL-3.0 (retained BSD notices where applicable) | <https://github.com/termux/termux-x11> |
| PRoot &amp; loader patch | `native/patches/proot/` | GPL-2.0-or-later | <https://github.com/termux/proot> |
| Termux packages build system | `scripts/setup_native_deps.sh` (`native/termux-packages`) | GPL-3.0 / per-package | <https://github.com/termux/termux-packages> |
| X.Org / X11 native dependencies (16 repos) | `scripts/setup_native_deps.sh` (`termux-x11/src/main/cpp/*`) | MIT / X11 / BSD / per-repo | <https://gitlab.freedesktop.org/xorg> |
| Mesa Turnip &amp; PanVK GPU drivers (runtime opt-in) | Downloaded at runtime | MIT / Apache-2.0 / per-release | `lfdevs/mesa-for-android-container`, `zenithblue-oss/panvk-kbase-android` |
| Papirus icon theme &amp; Vimix cursors | `app/src/main/assets/xfce4/` | GPL-3.0 | Papirus Development Team / vinceliuice |
| Shizuku API &amp; Provider | Gradle dependency | Apache-2.0 | <https://github.com/RikkaApps/Shizuku-API> |
| Haze glassmorphism library | Gradle dependency | Apache-2.0 | <https://github.com/chrisbanes/haze> |
| OkHttp | Gradle dependency | Apache-2.0 | <https://square.github.io/okhttp/> |
| React 19, Vite, Tailwind CSS v4, Lucide | `web/` | MIT / ISC | Respective upstream projects |

Full license texts are shipped in [LICENSE](LICENSE), [LICENSES/GPL-3.0.txt](LICENSES/GPL-3.0.txt),
and [LICENSES/GPL-2.0.txt](LICENSES/GPL-2.0.txt).

## Runtime Linux Distributions

Rootfs archives and guest packages installed at runtime remain governed by their respective
upstream distribution licenses. Copyright and license files under guest `/usr/share/doc/`
must be preserved.
