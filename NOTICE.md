# ShellSpace Notices

Copyright (C) 2026 ShellSpace Contributors (`ayush-code303/ShellSpace`).

ShellSpace is free and open-source software licensed under the GNU General Public License,
version 3.0 (GPL-3.0). See [LICENSE](LICENSE) for the full license text.

## Modification Notice (GPL-3.0 Section 5(a))

Modified and unified on **2026-12-28** for the **ShellSpace** project (`com.shellspace.desktop`):
- Re-architected application ID, Kotlin package namespace, deep-link scheme (`shellspace://`),
  guest user defaults, and notification channels to `com.shellspace.desktop`.
- Replaced UI theming with the ShellSpace Dark Navy Panther design system (`Color.kt`, `Theme.kt`,
  `ThemePreferences.kt`) and original branding icons, adaptive launcher assets, wallpapers, and banners.
- Added the native Compose **Linux App Store** (`PackageCatalog.kt`, `AppCatalogScreen.kt`,
  `PackageCatalogTest.kt`) with multi-package-manager command generation.
- Fixed the `BASE_INSTALL` deep-link callback handler in `MainActivity.kt` and removed a stray
  trailing fence syntax error in `setup_debian_chroot.sh`.
- Simplified Gradle configuration to a single-flavor build with fail-closed bootstrap staging
  and added automated GitHub Actions CI, bootstrap, APK release, and Web Companion workflows.

## Upstream Attribution

ShellSpace incorporates and builds upon GPL-licensed open-source Android/Linux projects:
- **zenithblue-oss/fluxlinux** (GPL-3.0) — upstream Android Linux orchestrator codebase and
  guest/host setup scripts (`https://github.com/zenithblue-oss/fluxlinux`).
- **termux/termux-app** (GPL-3.0) — embedded `terminal-emulator` and `terminal-view` components.
- **termux/termux-x11** (GPL-3.0, with retained BSD notices) — embedded X11 display server (`libXlorie`).
- **termux/proot** (GPL-2.0-or-later) and **termux/proot-distro** — rootless container execution.
- **termux/termux-packages** — custom-prefix host package build recipes.

See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for full component details.

## No Warranty / No Endorsement

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
All third-party trademarks (Debian, Ubuntu, Alpine, Fedora, Void, openSUSE, Deepin, Chimera,
Manjaro, Kali, Parrot, Arch, QEMU, Mozilla, etc.) belong to their respective owners.
