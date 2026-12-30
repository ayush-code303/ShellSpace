package com.shellspace.desktop.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shellspace.desktop.core.data.DistroRepository
import com.shellspace.desktop.core.data.Distro
import com.shellspace.desktop.core.data.ScriptManager
import com.shellspace.desktop.core.data.TermuxIntentFactory

import com.shellspace.desktop.core.desktop.DesktopLauncher
import com.shellspace.desktop.core.desktop.DesktopSession
import com.shellspace.desktop.core.desktop.DesktopSessionQuery
import com.shellspace.desktop.core.root.RootShell
import com.shellspace.desktop.core.utils.StateManager
import com.shellspace.desktop.ui.components.ActiveDesktopCard
import com.shellspace.desktop.ui.components.MethodTab
import com.shellspace.desktop.ui.components.MethodTabs
import com.shellspace.desktop.ui.components.isChrootCard
import com.shellspace.desktop.ui.theme.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun HomeScreen(
    permissionState: PermissionState,
    hazeState: HazeState,
    scriptRefreshTrigger: Int = 0,
    onStartService: (android.content.Intent) -> Unit,
    onStartActivity: (android.content.Intent) -> Unit,
    onNavigateToInstall: (com.shellspace.desktop.core.data.Distro) -> Unit,
    onNavigateToSettings: (com.shellspace.desktop.core.data.Distro) -> Unit,
    onOpenTerminal: (distroId: String, root: Boolean) -> Unit = { _, _ -> },
    /** Switch bottom-nav to Terminal after an in-app session is opened (e.g. Qwen). */
    onShowTerminal: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    // State for Launch Popup
    val distroToLaunch = remember { mutableStateOf<com.shellspace.desktop.core.data.Distro?>(null) }
    // State for KDE GPU mode picker (sub-dialog)
    val showKdeGpuPicker = remember { mutableStateOf<com.shellspace.desktop.core.data.Distro?>(null) }
    // Live desktop start/stop logs (termux-lib VIEW LOGS parity)
    val desktopUi by DesktopLauncher.uiState.collectAsState()
    var showDesktopLogs by remember { mutableStateOf(false) }
    // Only auto-open on a *new* tick (start/fail). Do NOT open when Home is
    // re-entered while tick is already > 0 from a prior start — that made the
    // Graphical Desktop Log dialog appear every time the user went Home.
    var lastSeenAutoShowTick by remember { mutableIntStateOf(-1) }
    LaunchedEffect(desktopUi.autoShowLogsTick) {
        val tick = desktopUi.autoShowLogsTick
        if (lastSeenAutoShowTick < 0) {
            // First observation after this Home composition: consume current tick.
            lastSeenAutoShowTick = tick
            return@LaunchedEffect
        }
        if (tick > lastSeenAutoShowTick) {
            lastSeenAutoShowTick = tick
            showDesktopLogs = true
        }
    }
    
    // Refresh key to trigger recomposition
    val refreshKey = remember { mutableStateOf(0) }

    // React to external refresh trigger (from MainActivity)
    LaunchedEffect(scriptRefreshTrigger) {
        if (scriptRefreshTrigger > 0) {
            refreshKey.value++
        }
    }
    // Recompose cards when desktop phase changes
    LaunchedEffect(desktopUi.phase, desktopUi.displayReady) {
        refreshKey.value++
    }

    val stateRefresh by StateManager.refreshTrigger.collectAsState()
    val session = remember(desktopUi, stateRefresh, refreshKey.value) {
        DesktopSessionQuery.current(context, desktopUi)
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Trigger initial refresh on mount
        LaunchedEffect(Unit) {
            refreshKey.value++
        }

        // Installed Distros Detection — filesystem truth (plan P4-T13): a stale
        // "installed" pref without a rootfs on disk must show Install, not a broken shell.
        val installedDistros = remember(refreshKey.value) {
            DistroRepository.sortForDistroPage(
                DistroRepository.supportedDistros.filter {
                    com.shellspace.desktop.core.terminal.TerminalLauncher.isDistroInstalledOnFs(context, it.id)
                }
            )
        }

        if (session != null) {
            Spacer(modifier = Modifier.height(8.dp))
            ActiveDesktopCard(
                session = session,
                onOpen = { DesktopLauncher.reopenDisplay(context) },
                onStop = {
                    try {
                        DesktopLauncher.stop(context, session.distroId) {
                            refreshKey.value++
                        }
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(context, "Stop failed: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                onLogs = { showDesktopLogs = true },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Distinct ShellSpace Workstation Hero Strip
        val isLive = session?.phase == DesktopSession.Phase.Running
        val isStarting = session?.phase == DesktopSession.Phase.Starting
        val badgeColor = when {
            isLive -> Color(0xFF34D399)
            isStarting -> Color(0xFFFBBF24)
            else -> Color(0xFF60A5FA)
        }
        val badgeText = when {
            isLive -> "LIVE"
            isStarting -> "STARTING"
            else -> "READY"
        }
        val workstationSummary = when {
            installedDistros.isEmpty() -> "No distro installed yet • open Distros tab"
            installedDistros.size == 1 -> "1 distro ready • PRoot & Chroot"
            else -> "${installedDistros.size} distros ready • PRoot & Chroot"
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF0F1E38),
                            Color(0xFF141833),
                            Color(0xFF0B1325)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            badgeColor.copy(alpha = 0.40f),
                            Color(0xFF8B5CF6).copy(alpha = 0.22f)
                        )
                    ),
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 16.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MY WORKSTATION",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF60A5FA),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = workstationSummary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF1F5F9)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(badgeColor.copy(alpha = 0.16f))
                    .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .padding(horizontal = 11.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(badgeColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = badgeColor,
                    letterSpacing = 0.8.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Installed Distros",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        val prootInstalled = installedDistros.filter { !it.isChrootCard() }
        val chrootInstalled = installedDistros.filter { it.isChrootCard() }
        var methodTab by remember { mutableStateOf(MethodTab.PROOT) }
        var rootAvailable by remember { mutableStateOf(false) }
        val visibleDistros = if (methodTab == MethodTab.CHROOT) {
            chrootInstalled
        } else {
            prootInstalled
        }

        fun probeRoot(force: Boolean = false) {
            RootShell.probeRootAvailable(forceClearCache = force) { ok ->
                rootAvailable = ok
            }
        }
        LaunchedEffect(Unit) { probeRoot() }
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    probeRoot(force = true)
                    // Drop a "desktop running" card whose X server died with the app.
                    coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        DesktopSessionQuery.reconcileStale(context)
                    }
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        Spacer(modifier = Modifier.height(8.dp))

        MethodTabs(
            selected = methodTab,
            onSelected = { tab ->
                methodTab = tab
                if (tab == MethodTab.CHROOT) probeRoot(force = true)
            },
            prootCount = prootInstalled.size,
            chrootCount = chrootInstalled.size
        )

        if (methodTab == MethodTab.CHROOT && !rootAvailable && chrootInstalled.isNotEmpty()) {
            Text(
                text = "Installed, but no root given to the app. Grant superuser to ShellSpace to start these guests.",
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.92f),
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (installedDistros.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No distros installed yet",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Install a distribution from the Distros tab",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
            }
        } else if (visibleDistros.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (methodTab == MethodTab.CHROOT) {
                        "No chroot guests installed"
                    } else {
                        "No PRoot guests installed"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            visibleDistros.forEach { distro ->
                val desktopForThis =
                    desktopUi.distroId == null || desktopUi.distroId == distro.id
                val isStarting =
                    desktopForThis && desktopUi.phase == DesktopLauncher.Phase.Starting
                val isRunning =
                    StateManager.isGuiRunning(context, distro.id) ||
                        (desktopForThis && desktopUi.phase == DesktopLauncher.Phase.Running)
                val logsOk =
                    desktopForThis && (desktopUi.logsAvailable || desktopUi.logText.isNotBlank())
                val needsRoot = distro.isChrootCard()
                val canStart = !needsRoot || rootAvailable
                com.shellspace.desktop.ui.components.DistroCard(
                    distro = distro,
                    isInstalled = true,
                    isGuiRunning = isRunning,
                    isGuiStarting = isStarting,
                    logsAvailable = logsOk ||
                        com.shellspace.desktop.core.desktop.GuiDesktopLog.hasContent(context),
                    startEnabled = canStart,
                    statusMessage = if (needsRoot && !rootAvailable) {
                        "Installed · no root given to app"
                    } else {
                        null
                    },
                    statusIsError = needsRoot && !rootAvailable,
                    onInstall = { onNavigateToInstall(distro) },
                    onUninstall = { /* Handled in Settings */ },
                    onNavigateToSettings = { onNavigateToSettings(distro) },
                    onNavigateToStart = {
                        if (!canStart) {
                            android.widget.Toast.makeText(
                                context,
                                "Grant superuser to ShellSpace first",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        } else if (session != null && session.distroId != distro.id) {
                            android.widget.Toast.makeText(
                                context,
                                "Stop ${session.distroName} ${session.type} first",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            distroToLaunch.value = distro
                        }
                    },
                    onOpenDisplay = {
                        DesktopLauncher.reopenDisplay(context)
                    },
                    onViewLogs = { showDesktopLogs = true },
                    onStop = {
                        try {
                            DesktopLauncher.stop(context, distro.id) {
                                refreshKey.value++
                            }
                        } catch (e: Exception) {
                            android.widget.Toast.makeText(context, "Stop failed: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }

        // Keep the last card above the floating bottom nav (72 + 24*2 padding).
        Spacer(modifier = Modifier.height(128.dp))
    }

    // Launch mode dialog (shell / root / desktop)
    if (distroToLaunch.value != null) {
        val distro = distroToLaunch.value!!
        val accent = MaterialTheme.colorScheme.secondary
        val titleColor = MaterialTheme.colorScheme.onBackground
        val muted = MaterialTheme.colorScheme.onSurfaceVariant
        val llmInstalled = StateManager.isComponentInstalled(context, distro.id, "vulkan_llamacpp")
        val modelInstalled = StateManager.isComponentInstalled(context, distro.id, "qwen25_model")
        val kdeInstalled = StateManager.isComponentInstalled(context, distro.id, "kde_plasma")
        val isGuiRunning = StateManager.isGuiRunning(context, distro.id)
        val runningType = StateManager.getGuiRunningType(context, distro.id)

        androidx.compose.ui.window.Dialog(
            onDismissRequest = { distroToLaunch.value = null },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false
            )
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.92f),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(accent.copy(alpha = 0.12f))
                            .border(
                                BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                                RoundedCornerShape(20.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (distro.iconRes != null) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = distro.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(48.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Start ${distro.name}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                    Text(
                        text = "Choose launch mode",
                        style = MaterialTheme.typography.bodyMedium,
                        color = muted,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(Modifier.height(22.dp))

                    // Shell — in-app terminal (no external Termux)
                    LaunchModeAction(
                        icon = Icons.Filled.Terminal,
                        label = "Open Shell",
                        subtitle = "User session",
                        containerColor = Color(0xFFF8BBD9),
                        contentColor = Color(0xFF4A1028),
                        onClick = {
                            onOpenTerminal(distro.id, false)
                            distroToLaunch.value = null
                        }
                    )

                    Spacer(Modifier.height(10.dp))

                    LaunchModeAction(
                        icon = Icons.Filled.AdminPanelSettings,
                        label = "Open Root Shell",
                        subtitle = "Privileged session",
                        containerColor = Color(0xFFB71C1C),
                        contentColor = Color.White,
                        onClick = {
                            onOpenTerminal(distro.id, true)
                            distroToLaunch.value = null
                        }
                    )

                    if (llmInstalled && modelInstalled) {
                        Spacer(Modifier.height(10.dp))
                        LaunchModeAction(
                            icon = Icons.Filled.Psychology,
                            label = "Run Qwen2.5-1.5B",
                            subtitle = "In-app model session",
                            containerColor = Color(0xFF5E35B1),
                            contentColor = Color.White,
                            onClick = {
                                val scriptManager = ScriptManager(context)
                                val scriptContent = scriptManager.getScriptContent(
                                    "debian/common/addon/launch_qwen25.sh"
                                )
                                val scriptB64 = android.util.Base64.encodeToString(
                                    scriptContent.toByteArray(),
                                    android.util.Base64.NO_WRAP
                                )
                                val payload = "echo '$scriptB64' | base64 -d | bash"
                                com.shellspace.desktop.core.terminal.ShellSpaceTerminalSessionManager.openSessionAfterHost(
                                    context,
                                    type = "shell",
                                    title = "Qwen2.5-1.5B",
                                    shellCmd = payload,
                                    method = com.shellspace.desktop.core.data.terminalComponentFor(distro.id).method,
                                    onResult = { result ->
                                        if (result == com.shellspace.desktop.core.terminal.ShellSpaceTerminalSessionManager.SessionOpenResult.OPENED) {
                                            onShowTerminal()
                                        }
                                    }
                                )
                                distroToLaunch.value = null
                            }
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    val isCurrentSessionXfce = session != null && session.distroId == distro.id && session.type == DesktopSession.Type.XFCE4
                    LaunchModeAction(
                        icon = Icons.Filled.DesktopWindows,
                        label = if (isCurrentSessionXfce) "Open XFCE4" else "Launch XFCE4",
                        subtitle = if (isCurrentSessionXfce) "Running on :0" else "Graphical desktop",
                        containerColor = Color(0xFF6A1B9A),
                        contentColor = Color.White,
                        onClick = {
                            if (session != null && session.distroId != distro.id) {
                                android.widget.Toast.makeText(
                                    context,
                                    "Stop ${session.distroName} ${session.type} first",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            } else if (isCurrentSessionXfce) {
                                DesktopLauncher.reopenDisplay(context)
                                distroToLaunch.value = null
                            } else {
                                try {
                                    DesktopLauncher.start(context, distro.id) { ok ->
                                        refreshKey.value++
                                        if (!ok) showDesktopLogs = true
                                    }
                                    showDesktopLogs = true
                                    distroToLaunch.value = null
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(
                                        context,
                                        "Launch failed: ${e.message}",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    )

                    Spacer(Modifier.height(10.dp))

                    val isCurrentSessionKde = session != null && session.distroId == distro.id && session.type == DesktopSession.Type.KDE
                    LaunchModeAction(
                        icon = Icons.Filled.Widgets,
                        label = if (isCurrentSessionKde) "Open KDE Plasma" else if (kdeInstalled) "Launch KDE Plasma" else "Launch KDE",
                        subtitle = if (isCurrentSessionKde) "Running on :0" else if (kdeInstalled) "GPU mode picker" else "Not installed",
                        containerColor = if (kdeInstalled) {
                            Color(0xFF283593)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        contentColor = if (kdeInstalled) {
                            Color.White
                        } else {
                            muted
                        },
                        enabled = true,
                        onClick = {
                            if (session != null && session.distroId != distro.id) {
                                android.widget.Toast.makeText(
                                    context,
                                    "Stop ${session.distroName} ${session.type} first",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            } else if (isCurrentSessionKde) {
                                DesktopLauncher.reopenDisplay(context)
                                distroToLaunch.value = null
                            } else if (session != null || DesktopLauncher.isSessionActive()) {
                                android.widget.Toast.makeText(
                                    context,
                                    "Stop ${session?.distroName ?: "active desktop"} ${session?.type ?: ""} first",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            } else if (kdeInstalled) {
                                showKdeGpuPicker.value = distro
                            } else if (!kdeInstalled) {
                                android.widget.Toast.makeText(
                                    context,
                                    "Install KDE Plasma Desktop first from Settings.",
                                    android.widget.Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    )

                    if (isGuiRunning) {
                        Spacer(Modifier.height(10.dp))
                        LaunchModeAction(
                            icon = Icons.Filled.Stop,
                            label = if (runningType == "kde") "Stop KDE Plasma" else "Stop XFCE4",
                            subtitle = "End desktop session",
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                            onClick = {
                                DesktopLauncher.stop(context, distro.id)
                                distroToLaunch.value = null
                            }
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    TextButton(
                        onClick = { distroToLaunch.value = null },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = titleColor)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Cancel", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    // ─── Graphical Desktop live logs (termux-lib VIEW LOGS) ─────────────────
    if (showDesktopLogs) {
        DesktopLogsDialog(
            logText = if (desktopUi.logText.isNotBlank()) {
                desktopUi.logText
            } else {
                DesktopLauncher.readLog(context)
            },
            phase = desktopUi.phase,
            onDismiss = { showDesktopLogs = false },
            onOpenX11 = {
                DesktopLauncher.reopenDisplay(context)
            },
            onCopy = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val text = if (desktopUi.logText.isNotBlank()) {
                    desktopUi.logText
                } else {
                    DesktopLauncher.readLog(context)
                }
                cm.setPrimaryClip(ClipData.newPlainText("desktop_log", text))
                android.widget.Toast.makeText(context, "Log copied", android.widget.Toast.LENGTH_SHORT).show()
            },
            onClear = {
                DesktopLauncher.clearLog(context)
                android.widget.Toast.makeText(context, "Log cleared", android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }

    // ─── KDE GPU Mode Picker Sub-Dialog ───────────────────────────────────────
    if (showKdeGpuPicker.value != null) {
        val distro = showKdeGpuPicker.value!!
        // Same built-in X11 path as XFCE; gpu null = installed driver, "software" = llvmpipe.
        val launchKde = { gpu: String? ->
            val curr = DesktopSessionQuery.current(context, DesktopLauncher.uiState.value)
            if (curr != null || DesktopLauncher.isSessionActive()) {
                if (curr?.distroId == distro.id && curr.type == DesktopSession.Type.KDE) {
                    DesktopLauncher.reopenDisplay(context)
                } else {
                    android.widget.Toast.makeText(
                        context,
                        "Stop ${curr?.distroName ?: "active desktop"} first",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                DesktopLauncher.start(context, distro.id, "kde", gpu) { ok ->
                    refreshKey.value++
                    if (!ok) showDesktopLogs = true
                }
            }
            showKdeGpuPicker.value = null
            distroToLaunch.value = null
        }
        KdeGpuPickerDialog(
            distro = distro,
            onDismiss = { showKdeGpuPicker.value = null },
            onSelectHardware = { launchKde(null) },
            onSelectSoftware = { launchKde("software") }
        )
    }
}

// ─── Desktop start/stop log dialog ─────────────────────────────────────────────
@Composable
private fun DesktopLogsDialog(
    logText: String,
    phase: DesktopLauncher.Phase,
    onDismiss: () -> Unit,
    onOpenX11: () -> Unit,
    onCopy: () -> Unit,
    onClear: () -> Unit
) {
    val scroll = rememberScrollState()
    LaunchedEffect(logText) {
        scroll.animateScrollTo(scroll.maxValue)
    }

    val accent = Color(0xFF60A5FA)
    val logFg = Color(0xFFE2E8F0)
    val logBg = Color(0xFF050A14)
    val phaseLabel = when (phase) {
        DesktopLauncher.Phase.Starting -> "Starting…"
        DesktopLauncher.Phase.Running -> "Live"
        DesktopLauncher.Phase.Idle -> "Stopped / Ready"
    }
    val phaseIcon = when (phase) {
        DesktopLauncher.Phase.Starting -> Icons.Filled.Sync
        DesktopLauncher.Phase.Running -> Icons.Filled.PlayArrow
        DesktopLauncher.Phase.Idle -> Icons.Filled.Schedule
    }
    val phaseTint = when (phase) {
        DesktopLauncher.Phase.Starting -> Color(0xFFFBBF24)
        DesktopLauncher.Phase.Running -> Color(0xFF34D399)
        DesktopLauncher.Phase.Idle -> Color(0xFF94A3B8)
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.76f)
                .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0B1222),
            tonalElevation = 8.dp
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent.copy(alpha = 0.14f))
                                .border(1.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DesktopWindows,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Desktop Console",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Color(0xFFF8FAFC)
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(phaseTint.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = phaseIcon,
                                    contentDescription = null,
                                    tint = phaseTint,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    phaseLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = phaseTint
                                )
                            }
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = Color(0xFFCBD5E1)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(logBg)
                        .border(
                            BorderStroke(1.dp, Color(0xFF1E293B)),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = logText.ifBlank { "No desktop logs yet. Tap Start on a distro to launch." },
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = logFg,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scroll)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onClear,
                        modifier = Modifier.weight(0.75f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFCBD5E1)
                        ),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Text("Clear", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = onCopy,
                        modifier = Modifier.weight(0.85f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = accent
                        ),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Copy", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    Button(
                        onClick = onOpenX11,
                        enabled = phase != DesktopLauncher.Phase.Idle,
                        modifier = Modifier.weight(1.1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF38BDF8),
                            contentColor = Color(0xFF04111D),
                            disabledContainerColor = Color(0xFF1E293B),
                            disabledContentColor = Color(0xFF64748B)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Open X11", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// ─── Launch mode action row ────────────────────────────────────────────────────
@Composable
private fun LaunchModeAction(
    icon: ImageVector,
    label: String,
    subtitle: String,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.45f),
            disabledContentColor = contentColor.copy(alpha = 0.55f)
        ),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = Modifier.fillMaxWidth().height(64.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(contentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(
                    label,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = contentColor
                )
                Text(
                    subtitle,
                    fontSize = 11.sp,
                    color = contentColor.copy(alpha = 0.78f)
                )
            }
        }
    }
}

// ─── KDE GPU Picker Dialog ─────────────────────────────────────────────────────
@Composable
private fun KdeGpuPickerDialog(
    distro: com.shellspace.desktop.core.data.Distro,
    onDismiss: () -> Unit,
    onSelectHardware: () -> Unit,
    onSelectSoftware: () -> Unit
) {
    val ctx = LocalContext.current
    val driverBadge = remember(distro.id) {
        com.shellspace.desktop.core.gpu.GpuDriverInstaller.badge(ctx, distro.id)
    }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1E1E1E).copy(alpha = 0.95f),
                            Color(0xFF121212).copy(alpha = 0.98f)
                        )
                    )
                )
                .border(
                    BorderStroke(1.dp, Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )),
                    RoundedCornerShape(28.dp)
                )
        ) {
            // Top glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Widgets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "KDE Plasma",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose GPU Renderer",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(28.dp))

                // GPU Option Cards — Vertical List of Horizontal Cards
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ── Turnip Card ─────────────────────────
                    GpuOptionCard(
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Filled.Bolt,
                        title = "Hardware",
                        subtitle = "Installed GPU driver",
                        description = "Turnip / PanVK / VirGL, whichever is installed. Best performance.",
                        accentColor = Color(0xFFFF6F00),
                        badgeText = driverBadge,
                        onClick = onSelectHardware
                    )

                    // ── Software Card ───────────────────────
                    GpuOptionCard(
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Filled.Memory,
                        title = "Software",
                        subtitle = "LLVMpipe",
                        description = "CPU-only. No GPU required. Works on all devices.",
                        accentColor = Color(0xFF4CAF50),
                        badgeText = "Safe Fallback",
                        onClick = onSelectSoftware
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Info note
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Hardware needs a GPU driver installed. Software works on any device (slower).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }


                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Cancel", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ─── Reusable GPU Option Card ──────────────────────────────────────────────────
@Composable
private fun GpuOptionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    description: String,
    accentColor: Color,
    badgeText: String?,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        accentColor.copy(alpha = 0.18f),
                        accentColor.copy(alpha = 0.06f)
                    )
                )
            )
            .border(
                BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (badgeText != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accentColor.copy(alpha = 0.25f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeText,
                                fontSize = 9.sp,
                                color = accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

