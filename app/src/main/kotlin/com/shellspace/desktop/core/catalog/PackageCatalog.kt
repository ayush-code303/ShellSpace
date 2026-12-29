package com.shellspace.desktop.core.catalog

/**
 * Curated Linux App Store registry shipped inside ShellSpace.
 *
 * Generates distro-accurate install commands for every supported guest package
 * manager (`apt`, `apk`, `dnf`, `pacman`, `xbps`, `zypper`) without hardcoding
 * a single distribution.
 */
enum class PackageManagerType(val label: String, val installPrefix: String) {
    APT("APT (Debian/Ubuntu/Kali/Parrot/Deepin)", "sudo apt update && sudo apt install -y"),
    APK("APK (Alpine/Chimera)", "sudo apk add"),
    DNF("DNF (Fedora)", "sudo dnf install -y"),
    PACMAN("Pacman (Arch/Manjaro)", "sudo pacman -S --noconfirm"),
    XBPS("XBPS (Void Linux)", "sudo xbps-install -Sy"),
    ZYPPER("Zypper (openSUSE)", "sudo zypper install -y")
}

data class CatalogPackage(
    val id: String,
    val displayName: String,
    val packageName: String,
    val category: String,
    val description: String,
    val versionHint: String,
    val sizeEstimate: String,
    val upstreamUrl: String,
    val dependencies: List<String>,
    val gui: Boolean = true,
    val packageOverrides: Map<PackageManagerType, String> = emptyMap()
) {
    fun resolvedPackage(pm: PackageManagerType): String =
        packageOverrides[pm] ?: packageName

    fun installCommand(pm: PackageManagerType): String =
        "${pm.installPrefix} ${resolvedPackage(pm)}"
}

object PackageCatalog {

    val categories: List<String> = listOf(
        "All",
        "Internet",
        "Development",
        "Virtualization",
        "Graphics",
        "Office",
        "Media",
        "Security"
    )

    val packages: List<CatalogPackage> = listOf(
        CatalogPackage(
            id = "firefox",
            displayName = "Firefox",
            packageName = "firefox",
            category = "Internet",
            description = "Full desktop web browser with hardware compositing and extension support.",
            versionHint = "ESR / Latest",
            sizeEstimate = "240 MB",
            upstreamUrl = "https://www.mozilla.org/firefox/",
            dependencies = listOf("libgtk-3-0", "libdbus-glib-1-2", "mesa-vulkan-drivers"),
            packageOverrides = mapOf(PackageManagerType.APT to "firefox-esr")
        ),
        CatalogPackage(
            id = "chromium",
            displayName = "Chromium",
            packageName = "chromium",
            category = "Internet",
            description = "Open-source Chromium browser tuned for X11 desktop sessions.",
            versionHint = "Stable",
            sizeEstimate = "295 MB",
            upstreamUrl = "https://www.chromium.org/",
            dependencies = listOf("libnss3", "libgbm1", "libasound2")
        ),
        CatalogPackage(
            id = "neovim",
            displayName = "Neovim",
            packageName = "neovim",
            category = "Development",
            description = "Extensible modal terminal code editor with Lua plugin ecosystem and LSP.",
            versionHint = "0.10+",
            sizeEstimate = "28 MB",
            upstreamUrl = "https://neovim.io/",
            dependencies = listOf("libuv1", "lua-luv", "tree-sitter"),
            gui = false
        ),
        CatalogPackage(
            id = "nodejs",
            displayName = "Node.js & npm",
            packageName = "nodejs",
            category = "Development",
            description = "JavaScript runtime and npm package manager for React, Vite, and API servers.",
            versionHint = "LTS",
            sizeEstimate = "85 MB",
            upstreamUrl = "https://nodejs.org/",
            dependencies = listOf("npm", "ca-certificates", "python3"),
            gui = false,
            packageOverrides = mapOf(
                PackageManagerType.APT to "nodejs npm",
                PackageManagerType.APK to "nodejs npm",
                PackageManagerType.PACMAN to "nodejs npm"
            )
        ),
        CatalogPackage(
            id = "python3",
            displayName = "Python 3 Toolkit",
            packageName = "python3",
            category = "Development",
            description = "Python runtime, pip, and virtual environment tooling for automation and ML.",
            versionHint = "3.12+",
            sizeEstimate = "64 MB",
            upstreamUrl = "https://www.python.org/",
            dependencies = listOf("python3-pip", "python3-venv"),
            gui = false,
            packageOverrides = mapOf(
                PackageManagerType.APT to "python3 python3-pip python3-venv",
                PackageManagerType.APK to "python3 py3-pip",
                PackageManagerType.DNF to "python3 python3-pip",
                PackageManagerType.PACMAN to "python python-pip",
                PackageManagerType.XBPS to "python3 python3-pip",
                PackageManagerType.ZYPPER to "python3 python3-pip"
            )
        ),
        CatalogPackage(
            id = "rust",
            displayName = "Rust & Cargo",
            packageName = "rustc",
            category = "Development",
            description = "Systems programming compiler and Cargo build tool for native ARM64 binaries.",
            versionHint = "Stable",
            sizeEstimate = "320 MB",
            upstreamUrl = "https://www.rust-lang.org/",
            dependencies = listOf("cargo", "build-essential"),
            gui = false,
            packageOverrides = mapOf(
                PackageManagerType.APT to "rustc cargo",
                PackageManagerType.APK to "rust cargo",
                PackageManagerType.DNF to "rust cargo",
                PackageManagerType.PACMAN to "rust",
                PackageManagerType.XBPS to "rust",
                PackageManagerType.ZYPPER to "rust cargo"
            )
        ),
        CatalogPackage(
            id = "git",
            displayName = "Git & GitHub CLI",
            packageName = "git",
            category = "Development",
            description = "Distributed version control paired with the official GitHub CLI.",
            versionHint = "Latest",
            sizeEstimate = "35 MB",
            upstreamUrl = "https://git-scm.com/",
            dependencies = listOf("curl", "openssh-client", "ca-certificates"),
            gui = false,
            packageOverrides = mapOf(
                PackageManagerType.APT to "git gh",
                PackageManagerType.PACMAN to "git github-cli"
            )
        ),
        CatalogPackage(
            id = "qemu-aarch64",
            displayName = "QEMU ARM64",
            packageName = "qemu-system-aarch64",
            category = "Virtualization",
            description = "Full-system ARM64 machine emulator and virtualizer for guest Linux VMs.",
            versionHint = "9.x",
            sizeEstimate = "110 MB",
            upstreamUrl = "https://www.qemu.org/",
            dependencies = listOf("qemu-utils", "libslirp0", "libvirt"),
            gui = false,
            packageOverrides = mapOf(
                PackageManagerType.APT to "qemu-system-arm qemu-utils",
                PackageManagerType.PACMAN to "qemu-system-aarch64",
                PackageManagerType.DNF to "qemu-system-aarch64",
                PackageManagerType.XBPS to "qemu",
                PackageManagerType.ZYPPER to "qemu-arm"
            )
        ),
        CatalogPackage(
            id = "qemu-x86_64",
            displayName = "QEMU x86_64",
            packageName = "qemu-system-x86_64",
            category = "Virtualization",
            description = "Emulate x86_64 PC environments and amd64-only binaries via TCG.",
            versionHint = "9.x",
            sizeEstimate = "125 MB",
            upstreamUrl = "https://www.qemu.org/",
            dependencies = listOf("qemu-utils", "ovmf"),
            gui = false,
            packageOverrides = mapOf(
                PackageManagerType.APT to "qemu-system-x86 qemu-utils",
                PackageManagerType.DNF to "qemu-system-x86",
                PackageManagerType.PACMAN to "qemu-system-x86",
                PackageManagerType.XBPS to "qemu",
                PackageManagerType.ZYPPER to "qemu-x86"
            )
        ),
        CatalogPackage(
            id = "podman",
            displayName = "Podman",
            packageName = "podman",
            category = "Virtualization",
            description = "Daemonless OCI container engine compatible with Docker CLI workflows.",
            versionHint = "5.x",
            sizeEstimate = "78 MB",
            upstreamUrl = "https://podman.io/",
            dependencies = listOf("crun", "slirp4netns", "fuse-overlayfs"),
            gui = false
        ),
        CatalogPackage(
            id = "gimp",
            displayName = "GIMP",
            packageName = "gimp",
            category = "Graphics",
            description = "Raster image editor for photo retouching, layers, masks, and graphic design.",
            versionHint = "2.10 / 3.0",
            sizeEstimate = "180 MB",
            upstreamUrl = "https://www.gimp.org/",
            dependencies = listOf("libgegl-0.4-0", "libbabl-0.1-0")
        ),
        CatalogPackage(
            id = "inkscape",
            displayName = "Inkscape",
            packageName = "inkscape",
            category = "Graphics",
            description = "Vector graphics editor for SVG icons, diagrams, and print layouts.",
            versionHint = "1.3+",
            sizeEstimate = "155 MB",
            upstreamUrl = "https://inkscape.org/",
            dependencies = listOf("libgtkmm-3.0-1v5", "libpoppler-glib8")
        ),
        CatalogPackage(
            id = "blender",
            displayName = "Blender",
            packageName = "blender",
            category = "Graphics",
            description = "3D modeling, animation, and rendering suite powered by OpenGL/Vulkan.",
            versionHint = "4.x",
            sizeEstimate = "420 MB",
            upstreamUrl = "https://www.blender.org/",
            dependencies = listOf("libopenimageio2.4", "libopenal1")
        ),
        CatalogPackage(
            id = "libreoffice",
            displayName = "LibreOffice",
            packageName = "libreoffice",
            category = "Office",
            description = "Complete office productivity suite with Writer, Calc, and Impress.",
            versionHint = "24.x",
            sizeEstimate = "510 MB",
            upstreamUrl = "https://www.libreoffice.org/",
            dependencies = listOf("libreoffice-writer", "libreoffice-calc", "libreoffice-impress")
        ),
        CatalogPackage(
            id = "vlc",
            displayName = "VLC Media Player",
            packageName = "vlc",
            category = "Media",
            description = "Cross-platform audio and video player with PulseAudio output routing.",
            versionHint = "3.x",
            sizeEstimate = "95 MB",
            upstreamUrl = "https://www.videolan.org/vlc/",
            dependencies = listOf("libavcodec", "libpulse0")
        ),
        CatalogPackage(
            id = "ffmpeg",
            displayName = "FFmpeg",
            packageName = "ffmpeg",
            category = "Media",
            description = "Command-line audio/video transcoder, streamer, and filter engine.",
            versionHint = "7.x",
            sizeEstimate = "72 MB",
            upstreamUrl = "https://ffmpeg.org/",
            dependencies = listOf("libavformat", "libavfilter", "libx264"),
            gui = false
        ),
        CatalogPackage(
            id = "nmap",
            displayName = "Nmap",
            packageName = "nmap",
            category = "Security",
            description = "Network discovery and security auditing scanner for authorized testing.",
            versionHint = "7.95",
            sizeEstimate = "24 MB",
            upstreamUrl = "https://nmap.org/",
            dependencies = listOf("libpcap0.8", "liblua5.4-0"),
            gui = false
        ),
        CatalogPackage(
            id = "wireshark",
            displayName = "Wireshark",
            packageName = "wireshark",
            category = "Security",
            description = "Graphical network protocol analyzer for packet inspection and diagnostics.",
            versionHint = "4.x",
            sizeEstimate = "120 MB",
            upstreamUrl = "https://www.wireshark.org/",
            dependencies = listOf("libpcap0.8", "qt6-base")
        )
    )

    fun packageManagerForDistro(distroId: String): PackageManagerType =
        when {
            distroId.contains("alpine") || distroId.contains("chimera") -> PackageManagerType.APK
            distroId.contains("fedora") -> PackageManagerType.DNF
            distroId.contains("arch") || distroId.contains("manjaro") -> PackageManagerType.PACMAN
            distroId.contains("void") -> PackageManagerType.XBPS
            distroId.contains("opensuse") || distroId.contains("suse") -> PackageManagerType.ZYPPER
            else -> PackageManagerType.APT
        }

    fun filter(query: String, category: String): List<CatalogPackage> {
        val q = query.trim().lowercase()
        return packages.filter { pkg ->
            val catOk = category == "All" || pkg.category.equals(category, ignoreCase = true)
            val queryOk = q.isEmpty() ||
                pkg.displayName.lowercase().contains(q) ||
                pkg.packageName.lowercase().contains(q) ||
                pkg.description.lowercase().contains(q) ||
                pkg.category.lowercase().contains(q)
            catOk && queryOk
        }
    }
}
