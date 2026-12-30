package com.shellspace.desktop.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings as AndroidSettings
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.material.icons.filled.SdStorage
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.shellspace.desktop.R
import com.shellspace.desktop.core.system.SharedStorageAccess
import com.shellspace.desktop.core.utils.ThemeMode
import com.shellspace.desktop.ui.components.GlassSettingCard

/**
 * Settings hub (nativecode-style): nav cards open detail pages.
 * Legacy Termux leftover manager on its own page; connection-fix / Prerequisites cards removed.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    permissionState: PermissionState,
    onStartService: (Intent) -> Unit,
    onStartActivity: (Intent) -> Unit,
    onNavigateToOnboarding: (() -> Unit)? = null,
    onNavigateToTroubleshooting: (() -> Unit)? = null,
    onNavigateToRootCheck: (() -> Unit)? = null,
    onNavigateToTerminalSettings: (() -> Unit)? = null,
    onNavigateToX11Settings: (() -> Unit)? = null,
    onNavigateToAudioSettings: (() -> Unit)? = null,
    onNavigateToChrootSettings: (() -> Unit)? = null,
    onNavigateToProotSettings: (() -> Unit)? = null,
    onNavigateToLegacyTermuxSettings: (() -> Unit)? = null,
    onThemeChanged: ((ThemeMode) -> Unit)? = null,
    currentTheme: ThemeMode = ThemeMode.SYSTEM
) {
    // Keep unused params so call sites stay stable (permission / theme hooks).
    @Suppress("UNUSED_PARAMETER")
    val _permissionState = permissionState
    @Suppress("UNUSED_PARAMETER")
    val _onStartService = onStartService
    @Suppress("UNUSED_PARAMETER")
    val _onStartActivity = onStartActivity
    @Suppress("UNUSED_PARAMETER")
    val _onThemeChanged = onThemeChanged
    @Suppress("UNUSED_PARAMETER")
    val _currentTheme = currentTheme
    @Suppress("UNUSED_PARAMETER")
    val _onNavigateToRootCheck = onNavigateToRootCheck

    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Settings",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Compact ShellSpace Workstation Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(
                                Color(0xFF0F1E38),
                                Color(0xFF141833),
                                Color(0xFF0B1325)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                Color(0xFF60A5FA).copy(alpha = 0.42f),
                                Color(0xFF8B5CF6).copy(alpha = 0.28f)
                            )
                        ),
                        RoundedCornerShape(22.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo),
                        contentDescription = "ShellSpace Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF60A5FA).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "ShellSpace",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF8FAFC)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "v${com.shellspace.desktop.BuildConfig.VERSION_NAME} • ARM64 Workstation",
                            fontSize = 12.5.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF34D399).copy(alpha = 0.14f))
                            .border(1.dp, Color(0xFF34D399).copy(alpha = 0.4f), RoundedCornerShape(50))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "HOST OK",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF34D399),
                            letterSpacing = 0.7.sp
                        )
                    }
                }
            }

            SettingsSectionLabel("ENVIRONMENT")
            SettingsGroupCard {
                if (SharedStorageAccess.declared(context)) {
                    var lifecycleKey by remember { mutableIntStateOf(0) }
                    val lifecycleOwner = LocalLifecycleOwner.current
                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, e ->
                            if (e == Lifecycle.Event.ON_RESUME) lifecycleKey++
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }
                    val granted = remember(lifecycleKey) { SharedStorageAccess.granted() }
                    SettingsGroupRow(
                        icon = Icons.Default.SdStorage,
                        accent = if (granted) Color(0xFF34D399) else Color(0xFFFBBF24),
                        title = "Shared Storage",
                        subtitle = if (granted) "/sdcard and USB OTG mounted in guests"
                        else "Tap to enable All files access",
                        onClick = { SharedStorageAccess.openSettings(context) }
                    )
                    SettingsRowDivider()
                }
                if (com.shellspace.desktop.core.system.PhantomProcessFixer.applicable()) {
                    var showPhantom by remember { mutableStateOf(false) }
                    val phantomState = com.shellspace.desktop.core.system.PhantomProcessFixer.state(context)
                    val isDisabled = phantomState == com.shellspace.desktop.core.system.PhantomProcessFixer.State.DISABLED
                    SettingsGroupRow(
                        icon = Icons.Default.Warning,
                        accent = if (isDisabled) Color(0xFF34D399) else Color(0xFFF59E0B),
                        title = "Process Killer Fix",
                        subtitle = when (phantomState) {
                            com.shellspace.desktop.core.system.PhantomProcessFixer.State.DISABLED -> "Disabled — desktops won't be killed"
                            com.shellspace.desktop.core.system.PhantomProcessFixer.State.ENABLED -> "Enabled — tap to disable via Root, Shizuku or ADB"
                            else -> "Check status & fix via Root, Shizuku or ADB"
                        },
                        onClick = { showPhantom = true }
                    )
                    if (showPhantom) {
                        com.shellspace.desktop.ui.components.PhantomProcessDialog(warning = false) { showPhantom = false }
                    }
                    SettingsRowDivider()
                }
                SettingsGroupRow(
                    icon = Icons.Default.Terminal,
                    accent = Color(0xFF60A5FA),
                    title = "Terminal",
                    subtitle = "Font zoom, extra keys, and default shell",
                    onClick = { onNavigateToTerminalSettings?.invoke() }
                )
                SettingsRowDivider()
                SettingsGroupRow(
                    icon = Icons.Default.DisplaySettings,
                    accent = Color(0xFF38BDF8),
                    title = "X11 Display",
                    subtitle = "Scale, fullscreen, and touch/mouse input",
                    onClick = { onNavigateToX11Settings?.invoke() }
                )
                SettingsRowDivider()
                SettingsGroupRow(
                    icon = Icons.Default.VolumeUp,
                    accent = Color(0xFFA78BFA),
                    title = "Audio",
                    subtitle = "Host PulseAudio status, restart, and logs",
                    onClick = { onNavigateToAudioSettings?.invoke() }
                )
            }

            SettingsSectionLabel("LINUX CONTAINERS")
            SettingsGroupCard {
                SettingsGroupRow(
                    icon = Icons.Default.Storage,
                    accent = Color(0xFFA78BFA),
                    title = "Chroot Storage",
                    subtitle = "Rooted installs, disk usage, and orphan cleanup",
                    onClick = { onNavigateToChrootSettings?.invoke() }
                )
                SettingsRowDivider()
                SettingsGroupRow(
                    icon = Icons.Default.Folder,
                    accent = Color(0xFF38BDF8),
                    title = "PRoot Containers",
                    subtitle = "Rootless containers and app-storage size",
                    onClick = { onNavigateToProotSettings?.invoke() }
                )
                SettingsRowDivider()
                SettingsGroupRow(
                    icon = Icons.Default.History,
                    accent = Color(0xFF94A3B8),
                    title = "External Termux",
                    subtitle = "Inspect or clean leftover external Termux installs",
                    onClick = { onNavigateToLegacyTermuxSettings?.invoke() }
                )
            }

            SettingsSectionLabel("HELP & ACTIONS")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onNavigateToOnboarding != null) {
                    Button(
                        onClick = { onNavigateToOnboarding() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3B82F6),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("Setup Guide", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                if (onNavigateToTroubleshooting != null) {
                    OutlinedButton(
                        onClick = { onNavigateToTroubleshooting() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF93C5FD)
                        ),
                        border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.45f)),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("Troubleshoot", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            SettingsSectionLabel("COMMUNITY & CREDITS")
            SettingsGroupCard {
                SettingsGroupRow(
                    icon = Icons.Default.DisplaySettings,
                    accent = Color(0xFF38BDF8),
                    title = "Documentation",
                    subtitle = "Guides, architecture, and GPU acceleration",
                    onClick = { openUrl(context, "https://github.com/ayush-code303/ShellSpace#readme") }
                )
                SettingsRowDivider()
                SettingsGroupRow(
                    icon = Icons.Default.Warning,
                    accent = Color(0xFF60A5FA),
                    title = "Issues & Feedback",
                    subtitle = "Report bugs or request new distros",
                    onClick = { openUrl(context, "https://github.com/ayush-code303/ShellSpace/issues") }
                )
                SettingsRowDivider()
                SettingsGroupRow(
                    icon = Icons.Rounded.Favorite,
                    accent = Color(0xFFFBBF24),
                    title = "Star on GitHub",
                    subtitle = "ayush-code303/ShellSpace",
                    onClick = { openUrl(context, "https://github.com/ayush-code303/ShellSpace") }
                )
            }

            // Open-source credits compact card
            SettingsGroupCard {
                Column(Modifier.padding(16.dp).fillMaxWidth()) {
                    Text(
                        "Open-source License & Credits",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    listOf(
                        "GPL-3.0 License" to "https://github.com/ayush-code303/ShellSpace/blob/main/LICENSE",
                        "Third-Party Notices" to "https://github.com/ayush-code303/ShellSpace/blob/main/THIRD_PARTY_NOTICES.md",
                        "Termux Team" to "https://github.com/termux",
                        "PRoot Distro" to "https://github.com/termux/proot-distro",
                        "Termux:X11" to "https://github.com/termux/termux-x11"
                    ).forEach { (name, url) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openUrl(context, url) }
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(name, color = Color(0xFFCBD5E1), fontSize = 13.5.sp)
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Maintainer card
            GlassSettingCard(onClick = { openUrl(context, "https://github.com/ayush-code303") }) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo),
                        contentDescription = "ShellSpace",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Maintained by Ayush",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF8FAFC)
                        )
                        Text(
                            "@ayush-code303",
                            fontSize = 12.5.sp,
                            color = Color(0xFF60A5FA)
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF64748B)
                    )
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SettingsSectionLabel(label: String) {
    Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFF60A5FA),
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0C1425).copy(alpha = 0.90f))
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(20.dp))
    ) {
        content()
    }
}

@Composable
private fun SettingsRowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 68.dp, end = 16.dp)
            .height(1.dp)
            .background(Color(0xFF1E293B).copy(alpha = 0.85f))
    )
}

@Composable
private fun SettingsGroupRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.15f))
                .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF1F5F9)
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color(0xFF94A3B8)
            )
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFF64748B),
            modifier = Modifier.size(20.dp)
        )
    }
}

private fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: Exception) {
        Log.e("Settings", "Error opening URL", e)
    }
}
