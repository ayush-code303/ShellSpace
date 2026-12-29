package com.shellspace.desktop.core.terminal

import com.shellspace.desktop.core.root.ChrootPaths
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure argv shape tests for chroot sessions (SSOT helper; no device / no Context). */
class ChrootCommandBuilderTest {

    private val helper = ChrootPaths.CHROOT_HELPER

    @Test
    fun sessionExec_isSystemSh() {
        assertEquals("/system/bin/sh", ChrootCommandBuilder.SESSION_EXEC)
        assertEquals("/system/bin/sh", ChrootPaths.SESSION_EXEC)
    }

    @Test
    fun interactiveUser_loginZsh() {
        val inner = ChrootCommandBuilder.buildRootInner("exec zsh", user = "shellspace")
        assertEquals("exec sh $helper login --user shellspace --shell zsh", inner)
    }

    @Test
    fun interactiveRoot_loginBash() {
        val inner = ChrootCommandBuilder.buildRootInner("", user = "root")
        assertEquals("exec sh $helper login --user root --shell bash", inner)
    }

    @Test
    fun interactiveRoot_explicitZshPref() {
        val inner = ChrootCommandBuilder.buildRootInner(
            "",
            user = "root",
            loginShellRoot = GuestLoginShell.DEFAULT.chrootFlag
        )
        assertEquals("exec sh $helper login --user root --shell zsh", inner)
    }

    @Test
    fun interactiveUser_loginBash() {
        val inner = ChrootCommandBuilder.buildRootInner(
            "exec zsh",
            user = "shellspace",
            loginShellGuest = "bash"
        )
        assertEquals("exec sh $helper login --user shellspace --shell bash", inner)
    }

    @Test
    fun interactiveRoot_honorsBashPref() {
        val inner = ChrootCommandBuilder.buildRootInner(
            "exec zsh",
            user = "root",
            loginShellRoot = "bash"
        )
        assertEquals("exec sh $helper login --user root --shell bash", inner)
    }

    @Test
    fun interactiveAlpine_loginSh() {
        val inner = ChrootCommandBuilder.buildRootInner(
            "exec zsh",
            user = "shellspace",
            loginShellGuest = "sh",
            loginShellRoot = "sh"
        )
        assertEquals("exec sh $helper login --user shellspace --shell sh", inner)
    }

    @Test
    fun workdir_login_usesWorkdir() {
        val inner = ChrootCommandBuilder.buildRootInner("mkdir -p /home/shellspace/proj && cd /home/shellspace/proj && exec zsh", user = "shellspace")
        assertEquals("exec sh $helper login --user shellspace --shell zsh --workdir '/home/shellspace/proj'", inner)
    }

    @Test
    fun workdir_execBash_usesWorkdirAndShellFromParams() {
        val inner = ChrootCommandBuilder.buildRootInner(
            "mkdir -p /home/shellspace/proj && cd /home/shellspace/proj && exec bash",
            user = "shellspace",
            loginShellGuest = "bash"
        )
        assertEquals(
            "exec sh $helper login --user shellspace --shell bash --workdir '/home/shellspace/proj'",
            inner
        )
    }

    @Test
    fun simpleCommand_routesToSh() {
        val inner = ChrootCommandBuilder.buildRootInner("whoami; id", user = "shellspace")
        assertEquals("exec sh $helper sh --user shellspace -- 'whoami; id'", inner)
    }

    @Test
    fun complexCommand_routesToB64() {
        val inner = ChrootCommandBuilder.buildRootInner("echo \$HOME && echo \"hi\"", user = "shellspace")
        assertTrue(inner.startsWith("exec sh $helper b64 --user shellspace -- "))
        assertTrue(inner.dropLast(1).endsWith("==") || inner.length > "exec sh $helper b64 --user shellspace -- ".length + 8)
    }

    @Test
    fun b64Payload_decodesToOriginal() {
        val payload = "echo \$HOME && echo \"hi\""
        val inner = ChrootCommandBuilder.buildRootInner(payload, user = "shellspace")
        val b64 = inner.substringAfter("-- ")
        val decoded = String(java.util.Base64.getDecoder().decode(b64))
        assertEquals(payload, decoded)
    }

    @Test
    fun rootSimpleCommand_routesToSh() {
        val inner = ChrootCommandBuilder.buildRootInner("echo hi", user = "root")
        assertEquals("exec sh $helper sh --user root -- 'echo hi'", inner)
    }

    @Test
    fun quotePayload_forcesB64() {
        // Single quotes break the `sh -- '...'` wrapper → must route to b64.
        val inner = ChrootCommandBuilder.buildRootInner("echo it's", user = "shellspace")
        assertTrue(inner.startsWith("exec sh $helper b64 --user shellspace -- "))
    }

    @Test
    fun winchWrap_preservesCommand() {
        val wrapped = ChrootCommandBuilder.winchWrap("su -c 'x'")
        assertTrue(wrapped.startsWith("trap 'kill -WINCH -"))
        assertTrue(wrapped.endsWith("WINCH; su -c 'x'"))
    }

    @Test
    fun rootSessionArgv_startsWithSystemShDashC() {
        val winch = InstallSessionFactory.rootSessionWinchCommand("su -c 'sh /tmp/x.sh'")
        val argv = InstallSessionFactory.rootSessionArgv(winch)
        assertEquals(3, argv.size)
        assertEquals("/system/bin/sh", argv[0])
        assertEquals("-c", argv[1])
        assertEquals(winch, argv[2])
        assertTrue(argv[2].startsWith("trap 'kill -WINCH -"))
    }

    @Test
    fun buildEnv_androidPathAndGuestHome() {
        val env = ChrootCommandBuilder.buildEnv(user = "root")
        assertEquals("/root", env["HOME"])
        assertEquals("/system/bin:/system/xbin:/sbin:" + System.getenv("PATH").orEmpty(), env["PATH"])
        val userEnv = ChrootCommandBuilder.buildEnv(user = "shellspace")
        assertEquals("/home/shellspace", userEnv["HOME"])
        assertEquals("tcp:127.0.0.1", userEnv["PULSE_SERVER"])
        assertEquals(ChrootPaths.CHROOT_PATH, userEnv["SHELLSPACE_CHROOT"])
    }

    @Test
    fun buildEnv_alpinePath() {
        val env = ChrootCommandBuilder.buildEnv(
            user = "shellspace",
            chrootPath = ChrootPaths.ALPINE_CHROOT_PATH
        )
        assertEquals(ChrootPaths.ALPINE_CHROOT_PATH, env["SHELLSPACE_CHROOT"])
    }
}
