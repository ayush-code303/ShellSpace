# ShellSpace Architecture

ShellSpace (`com.shellspace.desktop`) is organized into five cohesive layers:

1. **Jetpack Compose UI (`app/src/main/kotlin/com/shellspace/desktop/ui/`)**
   - Glassmorphic Dark Navy Panther design system (`Color.kt`, `Theme.kt`, `Type.kt`).
   - Bottom navigation tabs: **Home**, **Distros**, and **Store** (`AppCatalogScreen`), with **Terminal** and **Settings** in the top bar.
   - Guided onboarding, install progress panel, PRoot/Chroot storage managers, GPU/X11/Audio settings, and live troubleshooting/logcat viewer.

2. **Linux App Store (`core/catalog/PackageCatalog.kt`)**
   - Curated registry of verified desktop, development, virtualization, graphics, office, media, and security packages.
   - Automatically maps distro families to `apt`, `apk`, `dnf`, `pacman`, `xbps`, or `zypper` commands with package-name overrides.

3. **Container &amp; Execution Engine (`core/terminal/`, `core/proot/`, `core/chroot/`, `core/root/`)**
   - `TermuxHostPaths` is the single source of truth deriving `/data/data/com.shellspace.desktop/files/usr` from `BuildConfig.APPLICATION_ID`.
   - Generates `shellspace-host.env`, configures W^X-safe `nativeLibraryDir` paths (`libbash.so`, `libproot.so`, `libloader.so`, `libloader32.so`, `libpulseaudio.so`, `libpactl.so`).
   - Supports rootless **PRoot** and rooted **Chroot** (Magisk / KernelSU / APatch BusyBox).

4. **Embedded Graphics &amp; Audio (`termux-x11/`, `terminal-emulator/`, `core/gpu/`)**
   - Embedded X11 server (`libXlorie`) and 16 KB page-aligned terminal (`libtermux.so`).
   - `PulseHost` runs PulseAudio on `127.0.0.1` TCP for guest audio.
   - `GpuDriverInstaller` &amp; `PanvkInstaller` handle Turnip (Adreno) and PanVK (Mali v10+) acceleration with VirGL fallback.

5. **Web Companion (`web/`)**
   - Standalone React 19 + TypeScript + Vite + Tailwind CSS v4 workstation preview dashboard supporting interactive catalog browsing, VM templates, storage analytics, and terminal preview.
