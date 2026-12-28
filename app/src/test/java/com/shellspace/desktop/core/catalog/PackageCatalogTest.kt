package com.shellspace.desktop.core.catalog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PackageCatalogTest {

    @Test
    fun packageIds_areUniqueAndUrlsUseHttps() {
        val ids = PackageCatalog.packages.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        for (pkg in PackageCatalog.packages) {
            assertTrue("${pkg.id} URL must use HTTPS", pkg.upstreamUrl.startsWith("https://"))
            assertTrue("${pkg.id} must declare dependencies", pkg.dependencies.isNotEmpty())
        }
    }

    @Test
    fun packageManagerForDistro_mapsAllFamilies() {
        assertEquals(PackageManagerType.APK, PackageCatalog.packageManagerForDistro("alpine"))
        assertEquals(PackageManagerType.APK, PackageCatalog.packageManagerForDistro("chimera"))
        assertEquals(PackageManagerType.DNF, PackageCatalog.packageManagerForDistro("fedora"))
        assertEquals(PackageManagerType.PACMAN, PackageCatalog.packageManagerForDistro("arch"))
        assertEquals(PackageManagerType.PACMAN, PackageCatalog.packageManagerForDistro("manjaro"))
        assertEquals(PackageManagerType.XBPS, PackageCatalog.packageManagerForDistro("void"))
        assertEquals(PackageManagerType.ZYPPER, PackageCatalog.packageManagerForDistro("opensuse"))
        assertEquals(PackageManagerType.APT, PackageCatalog.packageManagerForDistro("debian"))
        assertEquals(PackageManagerType.APT, PackageCatalog.packageManagerForDistro("ubuntu"))
    }

    @Test
    fun filter_matchesQueryAndCategory() {
        val all = PackageCatalog.filter("", "All")
        assertEquals(PackageCatalog.packages.size, all.size)
        val virt = PackageCatalog.filter("qemu", "Virtualization")
        assertTrue(virt.size >= 2)
        val firefox = PackageCatalog.filter("firefox", "Internet")
        assertEquals(1, firefox.size)
        assertEquals("sudo apt update && sudo apt install -y firefox-esr", firefox.first().installCommand(PackageManagerType.APT))
        assertEquals("sudo apk add firefox", firefox.first().installCommand(PackageManagerType.APK))
    }
}
