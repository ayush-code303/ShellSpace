package com.shellspace.desktop.core.install

/**
 * Host `bootstrap.tar` metadata for `com.shellspace.desktop`.
 *
 * Official release APKs bundle `assets/bootstrap.tar` (built from source via
 * `build-bootstrap.yml` with prefix `/data/data/com.shellspace.desktop/files/usr`).
 * This URL serves as a repair fallback if the bundled archive is unavailable.
 */
object HostBootstrap {

    const val RELEASE_BASE =
        "https://github.com/ayush-code303/ShellSpace/releases/download/rootfs"

    const val SHELLSPACE_PACKAGE = "com.shellspace.desktop"

    /**
     * Pinned bootstrap archive definition.
     * Update [sha256] after publishing the first `com.shellspace.desktop` bootstrap release
     * built by `.github/workflows/build-bootstrap.yml`.
     */
    val SHELLSPACE = PinnedReleaseArchive(
        fileName = "bootstrap_com.shellspace.desktop.tar",
        sha256 = "0000000000000000000000000000000000000000000000000000000000000000",
        url = "$RELEASE_BASE/bootstrap_com.shellspace.desktop.tar",
        minBytes = 50L * 1024L * 1024L
    )

    fun forApplicationId(applicationId: String = SHELLSPACE_PACKAGE): PinnedReleaseArchive =
        when (applicationId) {
            SHELLSPACE_PACKAGE -> SHELLSPACE
            else -> SHELLSPACE
        }

    /** True when the APK does not bundle `assets/bootstrap.tar` internally. */
    @Suppress("UNUSED_PARAMETER")
    fun downloadsFromRelease(applicationId: String = SHELLSPACE_PACKAGE): Boolean = false
}
