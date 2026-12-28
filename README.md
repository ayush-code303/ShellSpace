<div align="center">
  <img src="assets/logo/shellspace-icon.png" alt="ShellSpace Icon" width="118" />
  <h1>ShellSpace</h1>
  <p><strong>Full Linux Desktops &amp; Workstations on Android — 12 Distros, PRoot &amp; Chroot, In-App X11, PulseAudio, GPU Acceleration &amp; Linux App Store</strong></p>

  <img src="assets/logo/shellspace-banner.jpg" alt="ShellSpace Hero Banner" width="100%" />

  <br/><br/>

  <a href="https://github.com/ayush-code303/ShellSpace/actions/workflows/ci.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/ayush-code303/ShellSpace/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI" alt="CI Status">
  </a>
  <a href="https://github.com/ayush-code303/ShellSpace/releases/tag/v1.0.0">
    <img src="https://img.shields.io/badge/Release-v1.0.0-60A5FA?style=for-the-badge&logo=github&logoColor=white" alt="Release v1.0.0">
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-GPL--3.0-22C55E?style=for-the-badge&logo=gnu&logoColor=white" alt="GPL-3.0 License">
  </a>
  <a href="https://ayush-code303.github.io/ShellSpace/">
    <img src="https://img.shields.io/badge/Live%20Web%20Companion-GitHub%20Pages-38BDF8?style=for-the-badge&logo=react&logoColor=white" alt="Web Companion">
  </a>
  <img src="https://img.shields.io/badge/Android-Kotlin%20%C2%B7%20Compose-8B5CF6?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin Jetpack Compose">
</div>

---

## Overview

**ShellSpace** transforms modern ARM64 Android phones and tablets into full Linux workstations with no external Termux or Termux:X11 APK required. It combines a native **Kotlin + Jetpack Compose** Android orchestrator (`com.shellspace.desktop`) with an embedded **X11 display server**, **16 KB page-aligned terminal emulator**, **PulseAudio TCP audio host**, **hardware-accelerated GPU drivers**, a curated **multi-distro Linux App Store**, and an interactive **React 19 Web Companion** preview.

---

## Highlights

| Feature | Details |
|---|---|
| **12 Linux Distributions** | Debian 13, Alpine 3.24, Fedora 44, Void, openSUSE Tumbleweed, Deepin 25, Chimera, Manjaro ARM, Ubuntu 26.04, Kali Rolling, Parrot 7.2, and Arch ARM |
| **Rootless &amp; Rooted Modes** | **PRoot** (no root required on Android 8+) and native **Chroot** (Magisk / KernelSU / APatch BusyBox) |
| **In-App X11 &amp; Desktops** | Embedded X11 display server (`libXlorie`) with pre-themed **XFCE4** (plus optional **KDE Plasma** on Debian) |
| **Built-In Linux App Store** | Search curated desktop, dev, virtualization (`QEMU`, `Podman`), creative, office, and security packages with distro-aware commands for `apt`, `apk`, `dnf`, `pacman`, `xbps`, and `zypper` |
| **Hardware Acceleration** | Auto-detection &amp; installation for **Turnip + Zink** (Adreno), **PanVK** (Mali v10+), and **VirGL** fallback |
| **Audio &amp; System Fixes** | Embedded **PulseAudio** (`127.0.0.1` TCP), shared storage access, and **Phantom Process Killer** fix via Shizuku, root, or ADB |
| **Dark Navy Panther Theme** | Signature midnight navy (`#070D19`) glassmorphic UI with WCAG AAA muted text contrast, plus Light, AMOLED Black, Nord, Dracula, Gruvbox, and System themes |
| **Web Companion** | Responsive React 19 + TypeScript + Vite + Tailwind v4 workstation dashboard in [`web/`](web/) |

---

## Supported Distributions

Every distribution installs in either **PRoot** (rootless) or **Chroot** (rooted) mode with **XFCE4**, **X11**, and **PulseAudio**. Verified `aarch64` rootfs archives are downloaded on demand after explicit opt-in and checked against pinned SHA-256 checksums.

<div align="center">
  <table>
    <tr>
      <td align="center" width="16%"><img src="app/src/main/res/drawable/distro_debian.webp" width="44"/><br/><b>Debian</b><br/>13 Trixie</td>
      <td align="center" width="16%"><img src="app/src/main/res/drawable/distro_alpine.webp" width="44"/><br/><b>Alpine</b><br/>3.24</td>
      <td align="center" width="16%"><img src="app/src/main/res/drawable/distro_fedora.webp" width="44"/><br/><b>Fedora</b><br/>44</td>
      <td align="center" width="16%"><img src="app/src/main/res/drawable/distro_void.webp" width="44"/><br/><b>Void</b><br/>Rolling</td>
      <td align="center" width="16%"><img src="app/src/main/res/drawable/distro_opensuse.webp" width="44"/><br/><b>openSUSE</b><br/>Tumbleweed</td>
      <td align="center" width="16%"><img src="app/src/main/res/drawable/distro_deepin.webp" width="44"/><br/><b>Deepin</b><br/>25</td>
    </tr>
    <tr>
      <td align="center"><img src="app/src/main/res/drawable/distro_chimera.webp" width="44"/><br/><b>Chimera</b><br/>musl / apk</td>
      <td align="center"><img src="app/src/main/res/drawable/distro_manjaro.webp" width="44"/><br/><b>Manjaro</b><br/>ARM</td>
      <td align="center"><img src="app/src/main/res/drawable/distro_ubuntu.webp" width="44"/><br/><b>Ubuntu</b><br/>26.04</td>
      <td align="center"><img src="app/src/main/res/drawable/distro_kali.webp" width="44"/><br/><b>Kali</b><br/>Rolling</td>
      <td align="center"><img src="app/src/main/res/drawable/distro_parrot.webp" width="44"/><br/><b>Parrot</b><br/>7.2</td>
      <td align="center"><img src="app/src/main/res/drawable/distro_arch.webp" width="44"/><br/><b>Arch</b><br/>ARM</td>
    </tr>
  </table>
</div>

| Distribution | Package Manager | PRoot | Chroot | XFCE4 + X11 | PulseAudio | Optional Stacks |
|---|---|:---:|:---:|:---:|:---:|---|
| Debian 13 | `apt` | Yes | Yes | Yes | Yes | KDE Plasma, Web/App/Data/Game/Office/Graphics/Security |
| Alpine 3.24 | `apk` | Yes | Yes | Yes | Yes | Lightweight musl workstation |
| Fedora 44 | `dnf` | Yes | Yes | Yes | Yes | Upstream dev toolchain |
| Void Linux | `xbps` | Yes | Yes | Yes | Yes | Rolling minimal desktop |
| openSUSE Tumbleweed | `zypper` | Yes | Yes | Yes | Yes | Rolling enterprise-grade base |
| Deepin 25 | `apt` | Yes | Yes | Yes | Yes | Modern Debian-derived userland |
| Chimera Linux | `apk` | Yes | Yes | Yes | Yes | BSD userland + musl + Clang |
| Manjaro ARM | `pacman` | Yes | Yes | Yes | Yes | Arch-based ARM environment |
| Ubuntu 26.04 LTS | `apt` | Yes | Yes | Yes | Yes | Broad PPA &amp; LTS compatibility |
| Kali Linux | `apt` | Yes | Yes | Yes | Yes | Security &amp; auditing toolkits |
| Parrot 7.2 | `apt` | Yes | Yes | Yes | Yes | Security &amp; privacy workstation |
| Arch Linux ARM | `pacman` | Yes | Yes | Yes | Yes | Minimal rolling ARM64 setup |

---

## Architecture

<p align="center">
  <img src="assets/screenshots/shellspace-architecture.jpg" alt="ShellSpace Workstation Architecture" width="100%" />
</p>

```mermaid
flowchart TB
    subgraph Device["Android Device (API 26+ / arm64-v8a)"]
        App["ShellSpace App<br/>Kotlin + Jetpack Compose (com.shellspace.desktop)"]
        Store["Linux App Store<br/>APT · APK · DNF · Pacman · XBPS · Zypper"]

        subgraph Embedded["Embedded Host Runtime"]
            Term["Terminal Emulator<br/>16 KB page-aligned libtermux.so"]
            X11["In-App X11 Server<br/>libXlorie"]
            Pulse["PulseAudio Host<br/>TCP 127.0.0.1"]
        end

        subgraph Modes["Container Backends"]
            PRoot["PRoot (Rootless)"]
            Chroot["Chroot (Rooted)"]
        end

        subgraph Guests["12 Linux Workstations"]
            DE["XFCE4 / KDE Plasma Desktop"]
            GPU["Turnip · PanVK · VirGL"]
        end
    end

    App --> Store
    App --> Term
    App --> X11
    App --> Pulse
    Term --> PRoot
    Term --> Chroot
    PRoot --> Guests
    Chroot --> Guests
    DE --> X11
    DE --> Pulse
    X11 --> GPU
```

---

## GPU Acceleration

| GPU Vendor | Driver Path | Status |
|---|---|---|
| Qualcomm Adreno | Turnip + Zink (Vulkan) | Best performance |
| MediaTek / ARM Mali (v10+) | PanVK (Vulkan) | Supported |
| Other / Fallback | VirGL (OpenGL ES) | Universal fallback |

See [GPU Acceleration Guide](docs/GPU_ACCELERATION.md) for tuning and fallback options.

---

## Repository Layout

```text
ShellSpace/
├── .github/workflows/       # CI, Host Bootstrap build, APK Release build, Web Pages deploy
├── app/                     # Android Jetpack Compose app (com.shellspace.desktop)
│   └── src/main/
│       ├── assets/          # 12-distro guest/host scripts, XFCE themes, Panther wallpapers
│       ├── kotlin/          # Core engine, Linux App Store, Glass UI, Dark Navy theme
│       └── res/             # Adaptive launcher icons, monochrome icon, distro icons
├── assets/                  # Branding icon, hero banner, architecture visual, fastfetch preset
├── docs/                    # Architecture, Building & CI, GPU Acceleration docs
├── native/                  # Source-build helpers (guest shim, loader.apk, package lists, patches)
├── scripts/                 # Bootstrap builder, native dep fetcher, SHA verifier, rootfs mirror
├── stub/                    # Compile-only Android framework stubs
├── terminal-emulator/       # Embedded terminal library (16 KB page aligned)
├── termux-x11/              # Embedded X11 display server (ShellSpace Desktop)
└── web/                     # React 19 + TypeScript + Vite + Tailwind v4 Web Companion
```

---

## Building &amp; CI Workflows

ShellSpace includes four automated GitHub Actions workflows:

| Workflow | Trigger | Purpose |
|---|---|---|
| [`ci.yml`](.github/workflows/ci.yml) | Push / PR to `main` | Checks all shell scripts (`bash -n`), Python scripts (`py_compile`), 12 rootfs SHA-256 pins, Web Companion `tsc` + Vite build, and Android JVM unit tests |
| [`build-bootstrap.yml`](.github/workflows/build-bootstrap.yml) | Manual | Compiles custom-prefix `com.shellspace.desktop` Termux host packages from source using Termux's Docker builder + NDK r29 |
| [`build-apk.yml`](.github/workflows/build-apk.yml) | Manual / `v*` tag | Fetches pinned X11 deps, stages verified `com.shellspace.desktop` bootstrap, builds &amp; signs `ShellSpace-vX.Y.Z-arm64-v8a.apk`, verifies host assets, and publishes to Releases |
| [`deploy-web.yml`](.github/workflows/deploy-web.yml) | Push to `web/**` | Builds and deploys the Web Companion dashboard to GitHub Pages |
| [`mirror-rootfs.yml`](.github/workflows/mirror-rootfs.yml) | Manual | Verifies SHA-256 and mirrors the 12 rootfs archives + `desktop-assets-v1` packs to Releases |

### Quick Local Checks

```bash
# 1. Verify scripts & all 12 rootfs SHA-256 pins
bash scripts/verify_rootfs_shas.sh

# 2. Run Android unit tests without building the 122 MB native bootstrap
./gradlew :app:testDebugUnitTest -PskipBootstrapCheck=true

# 3. Run the Web Companion locally
cd web && npm ci && npm run dev
```

For full native APK and `com.shellspace.desktop` host bootstrap builds, see [docs/BUILDING.md](docs/BUILDING.md).

---

## Documentation

- [Architecture Overview](docs/ARCHITECTURE.md)
- [Building Bootstrap, APK &amp; Mirroring Rootfs](docs/BUILDING.md)
- [GPU Acceleration Guide](docs/GPU_ACCELERATION.md)
- [Release Compliance Checklist](COMPLIANCE.md)
- [Changelog](CHANGELOG.md)
- [Third-Party Notices](THIRD_PARTY_NOTICES.md)

---

## License

ShellSpace is free and open-source software licensed under the **GNU General Public License v3.0 (GPL-3.0)**.
See [LICENSE](LICENSE), [NOTICE.md](NOTICE.md), and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for complete licensing and upstream attribution details.

<div align="center">
  <sub>Maintained by <a href="https://github.com/ayush-code303">@ayush-code303</a></sub>
</div>
