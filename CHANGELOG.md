# Changelog

## v1.0.1 — 2026-12-28

### Fixed
- Removed the stale "Upgrading from ShellSpace 1.x?" dialog in `MainActivity.kt` that erroneously appeared on fresh installs when Termux was installed on the device.
- Updated `scripts/package_host_assets.sh` to extract PulseAudio runtime overlay libraries (`libsoxr.so`, `libandroid-execinfo.so`, `libFLAC.so`, `libmp3lame.so`) directly from `bootstrap.tar` during CI APK builds, and added a strict gate in `scripts/verify_apk_host_assets.sh`.
- Updated onboarding `ConsentPage` copy to accurately reflect ShellSpace's bundled host runtime and on-demand SHA-256-verified distro rootfs archives (`3–126 MiB`).
- Cleaned up the final four legacy temp/cache identifiers (`flux_dark.jpg`, `flux_full_install.sh`, `flux_root_task.sh`, `flux_chroot_assets`).

## v1.0.0 — 2026-12-28

### Added
- **Unified ShellSpace Repository (`com.shellspace.desktop`)** combining the native Android Linux workstation orchestrator (12 distributions, PRoot &amp; Chroot, embedded X11, PulseAudio, Turnip/PanVK/VirGL GPU drivers, Shizuku Phantom Process fix) with the React 19 Web Companion (`web/`).
- **Native Jetpack Compose Linux App Store (`AppCatalogScreen`)** featuring 18 curated packages with search, category chips, dependency manifests, and distro-aware install commands for `apt`, `apk`, `dnf`, `pacman`, `xbps`, and `zypper`.
- **Dark Navy Panther Theme** (`#070D19` background, `#0F172A` surface, `#60A5FA` primary, `#38BDF8` cyan, `#8B5CF6` violet) with WCAG AAA muted text contrast, plus custom rounded/adaptive/monochrome launcher icons, dark/light desktop wallpapers, hero banner, and architecture artwork.
- **Automated GitHub Actions Pipelines**: `ci.yml`, `build-bootstrap.yml`, `build-apk.yml`, and `deploy-web.yml`.
- **Reproducible Dependency &amp; Mirror Scripts**: `scripts/setup_native_deps.sh` (exact pinned SHAs for `termux-packages` and 16 X11 repos) and `scripts/mirror_rootfs_release.sh`.
- **Unit Test Coverage**: Added `PackageCatalogTest` and updated `HostBootstrapTest` and `ShellSpaceContrastTokensTest`.

### Fixed
- Fixed `BASE_INSTALL` deep-link callback in `MainActivity.kt` to mark `currentTask.distroId` installed upon completion.
- Removed stray trailing markdown fence syntax error in `app/src/main/assets/scripts/debian/chroot/setup/setup_debian_chroot.sh`.
- Restored real upstream PanVK driver API URL (`zenithblue-oss/panvk-kbase-android`) after package namespace refactor.
- Simplified Gradle build to single clean `com.shellspace.desktop` configuration with fail-closed bootstrap staging and `-PskipBootstrapCheck=true` support for CI unit tests.
