# Changelog

## v1.3.0 — 2026-12-30

### Fixed
- **Critical GUI Desktop Start Bug (Stuck on `Starting…` after `Stop`)**: In `DesktopLauncher.kt`, `guiUserStopping` remained `true` after stopping a desktop, causing subsequent manual `Start` attempts to return early from `prepareHost()` without launching `start_gui.sh` and leaving the UI permanently stuck on `Starting…` / `LIVE`. Introduced a monotonic `startGeneration` token, reset `guiUserStopping = false` on every `start()`, and guarded all async callbacks (`prepareHost`, chroot probe, `start` `onLine`/`onDone`, `stop` chroot thread/`onDone`).
- **Accurate Home Workstation Status**: Matched the top Workstation pill badge to the real session phase (`LIVE` / `STARTING` / `READY`) instead of showing green `LIVE` during startup, and replaced the confusing `31 available` count with clear distro status copy.
- **Stale Settings Copy**: Updated the `External Termux` setting description to remove the outdated `ShellSpace ≤ v1.8.0` reference.

### Added
- **Redesigned Desktop Console (Log Dialog)**: Dark-navy modal surface, recessed obsidian terminal view, accurate status pill (`Stopped / Ready` / `Starting…` / `Live`), and **Clear**, **Copy**, and **Open X11** actions backed by `DesktopLauncher.clearLog()`.
- **Redesigned Active Desktop Card**: Dark-navy gradient card with glowing status accent bar, `LIVE` / `STARTING` pill badge, and high-contrast Open / Stop / Logs buttons.
- **Redesigned Settings Screen**: Compact Workstation brand header with `HOST OK` badge, grouped rounded section cards (`Environment`, `Linux Containers`, `Help & Actions`, `Community & Credits`), tinted rounded icon chips, and clean hairline dividers.
- **Refined Welcome Screen**: Slightly taller hero panther card, friendlier `Self-Contained` pill, and `"No root required • Guided setup takes only a few minutes"` caption above `Launch Setup`.

## v1.2.0 — 2026-12-29

### Added
- **New Flagship 1920×1080 Dark & Light Wallpapers**: Replaced `shellspace-dark.png`, `shellspace-light.png`, `web/public/main-wallpaper.jpg`, and the bundled web catalog wallpaper with custom high-contrast midnight-navy cosmic aurora + wireframe panther artwork (dark) and frosted alabaster glass silk waves (light).
- **Bootstrap SHA-256 Verification in CI**: `.github/workflows/build-apk.yml` now strictly verifies `bootstrap_com.shellspace.desktop.tar` against the pinned hash in `HostBootstrap.kt` before staging.

### Fixed
- **Software GPU Mode (`llvmpipe`) Unreachable Bug**: Allowed `SHELLSPACE_GPU_RUNTIME=software` in both copies of `shellspace_gpu_apply_runtime()` (`shellspace_gpu_common.sh`) instead of coercing it to `virgl`.
- **Metasploit Installer Download Bug**: Replaced 4× duplicate `curl` calls and draft comments in `setup_cybersec_debian.sh` with one safe `curl -fsSL` download, and guarded the trailing `read -p` prompt with `[ -t 0 ]`.
- **Dead Documentation Links**: Updated 3 broken `docs/tutorial/*.md` links in `PrerequisitesScreen.kt` to real docs (`docs/BUILDING.md`, `docs/ARCHITECTURE.md`, `docs/GPU_ACCELERATION.md`).
- **DesktopLauncher Stop/Start Race & Duplicate Check**: Honored `guiUserStopping` inside `prepareHost` and chroot-probe callbacks so stopping during startup cancels cleanly; removed duplicate `SHELLSPACE_DESKTOP_READY` check.
- **PackageCatalog Multi-Distro Overrides**: Added missing `DNF`, `XBPS`, and `ZYPPER` overrides for `python3`, `rust`, `qemu-aarch64`, and `qemu-x86_64`.
- **Debian 13 Chroot Partial-Extract Bug**: Required `.shellspace_configured` marker plus shell binary instead of OR-ing `bin/sh`, and honored `SHELLSPACE_CHROOT`.
- **Turnip Marker & Binary Grep Safety**: Stopped deleting `/etc/shellspace/turnip_version` before download, checked positional arg count, and switched to `grep -aq` on binary `.so` files in `setup_hw_accel_guest.sh`.
- **Alpine & Debian Customization Fixes**: Switched Alpine `.zshrc` locale to musl-native `C.UTF-8`, fixed `.zprofile` so non-interactive login shells don't source `.zshrc`, guarded empty `TFILE`/`CFILE`, moved Debian `xfsettingsd` launch inside the active-session block, and removed hardcoded `Asia/Kolkata` timezone.
- **Termux KDE Wallpaper URL & Shell Escaping**: Switched `setup_customization_kde_termux.sh` from a third-party repo URL to ShellSpace's own wallpaper asset, guarded trailing `read -p`, single-quote escaped `envBlock` exports in `MainActivity.kt`, and guarded cancelled chroot log lines in `OnboardingInstallRunner.kt`.
- **Web Companion Polish**: Synced stale `1.0.1` version strings in `web/` to `1.2.0` and upgraded `http://os.archlinuxarm.org/` to HTTPS.

## v1.1.0 — 2026-12-29

### Added
- **Redesigned ShellSpace Welcome & Dashboard UI**: Top-anchored hero panther workstation banner with version pill, full-bleed rounded ShellSpace emblem, 2-column capability tiles (`PRoot & Chroot`, `XFCE4 & KDE`), quick stat chips, gradient `Launch Setup` CTA button, Workstation summary hero strip on Home, dark-navy pill action buttons in TopBar, floating 26dp bottom dock with active pill indicator, and elevated 18dp gradient distro cards.
- **Unified X11 Idle Emblem & Dark Navy Theme**: Replaced the legacy X11 idle graphic with a custom wireframe panther + terminal monitor emblem and re-themed `termux-x11` colors to ShellSpace's Dark Navy Panther palette (`#070D19` / `#60A5FA`).

### Fixed
- **Replaced all leftover legacy mascot & author images**: Updated `onboarding_bg_1.webp`, `onboarding_1.webp`, `logo.webp`, `ic_logo.webp` (full-bleed square crop — fixes nested square icon badge), and `x11_idle_mascot.webp`; removed unused `me.webp` and unused legacy flavor directories (`app/src/zenithblue`, `app/src/ivarna`).
- **Fixed Arch & Alpine user-creation bugs**: Corrected `usermod -l` / `useradd` / sudoers rules in `setup_arch_family.sh`, `setup_arch_chroot.sh`, and `setup_alpine_family.sh` to create/manage user `shellspace` consistently instead of the old username.
- **Zero remaining legacy brand references**: Cleaned all remaining comments, identifiers, temp suffixes, and unit test names across scripts, Kotlin code, tests, and docs (preserving required GPL-3.0 upstream notices in `LICENSE`, `NOTICE.md`, and `THIRD_PARTY_NOTICES.md`).

## v1.0.1 — 2026-12-28

### Fixed
- Removed the stale "Upgrading from ShellSpace 1.x?" dialog in `MainActivity.kt` that erroneously appeared on fresh installs when Termux was installed on the device.
- Updated `scripts/package_host_assets.sh` to extract PulseAudio runtime overlay libraries (`libsoxr.so`, `libandroid-execinfo.so`, `libFLAC.so`, `libmp3lame.so`) directly from `bootstrap.tar` during CI APK builds, and added a strict gate in `scripts/verify_apk_host_assets.sh`.
- Updated onboarding `ConsentPage` copy to accurately reflect ShellSpace's bundled host runtime and on-demand SHA-256-verified distro rootfs archives (`3–126 MiB`).
- Cleaned up the final four legacy temp/cache filenames for wallpaper, full install, root tasks, and chroot assets.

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
