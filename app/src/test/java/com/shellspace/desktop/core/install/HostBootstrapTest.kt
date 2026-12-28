package com.shellspace.desktop.core.install

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HostBootstrapTest {

    @Test
    fun pin_targetsShellSpaceApplicationIdOnRootfsTag() {
        assertEquals(
            "bootstrap_com.shellspace.desktop.tar",
            HostBootstrap.SHELLSPACE.fileName
        )
        assertTrue(HostBootstrap.SHELLSPACE.sha256.matches(Regex("[0-9a-f]{64}")))
        assertTrue(HostBootstrap.SHELLSPACE.url.startsWith(HostBootstrap.RELEASE_BASE))
        assertTrue(HostBootstrap.SHELLSPACE.url.endsWith(HostBootstrap.SHELLSPACE.fileName))
        assertTrue(HostBootstrap.SHELLSPACE.minBytes >= 50L * 1024L * 1024L)
    }

    @Test
    fun forApplicationId_returnsShellSpacePin() {
        assertEquals(
            HostBootstrap.SHELLSPACE,
            HostBootstrap.forApplicationId(HostBootstrap.SHELLSPACE_PACKAGE)
        )
        assertEquals(HostBootstrap.SHELLSPACE, HostBootstrap.forApplicationId("unknown"))
    }

    @Test
    fun downloadsFromRelease_bundledInReleaseApk() {
        assertFalse(HostBootstrap.downloadsFromRelease(HostBootstrap.SHELLSPACE_PACKAGE))
    }
}
