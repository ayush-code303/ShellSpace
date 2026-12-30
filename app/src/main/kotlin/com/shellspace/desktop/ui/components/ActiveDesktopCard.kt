package com.shellspace.desktop.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shellspace.desktop.core.data.DistroRepository
import com.shellspace.desktop.core.desktop.DesktopSession
import com.shellspace.desktop.ui.theme.ShellSpaceAccentCyan

@Composable
fun ActiveDesktopCard(
    session: DesktopSession,
    onOpen: () -> Unit,
    onStop: () -> Unit,
    onLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val cardShape = RoundedCornerShape(20.dp)
    val isRunning = session.phase == DesktopSession.Phase.Running
    val statusColor = if (isRunning) Color(0xFF34D399) else Color(0xFFFBBF24)
    val deName = if (session.type == DesktopSession.Type.KDE) "KDE Plasma" else "XFCE4"
    val titleText = if (isRunning) {
        "${session.distroName} Desktop"
    } else {
        "Starting ${session.distroName}…"
    }
    val subtitleText = if (isRunning) {
        "$deName live on display :0"
    } else {
        "Launching $deName on display :0…"
    }
    val statusLabel = if (isRunning) "LIVE" else "STARTING"
    val a11yDesc = "$titleText. $subtitleText"

    val distro = DistroRepository.supportedDistros.find { it.id == session.distroId }
    val iconRes = distro?.iconRes

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(
                        Color(0xFF111C33),
                        Color(0xFF0A1120)
                    )
                )
            )
            .border(BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)), cardShape)
            .semantics(mergeDescendants = true) {
                contentDescription = a11yDesc
            }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .matchParentSize()
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .width(4.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(statusColor, statusColor.copy(alpha = 0.35f))
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, top = 15.dp, end = 16.dp, bottom = 15.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0F172A))
                        .border(BorderStroke(1.dp, statusColor.copy(alpha = 0.28f)), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (iconRes != null) {
                        Image(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(30.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.DesktopWindows,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = titleText,
                            color = Color(0xFFF8FAFC),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            maxLines = 1,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(statusColor.copy(alpha = 0.16f))
                                .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = statusLabel,
                                color = statusColor,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitleText,
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactAction(
                    label = "Open",
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    onClick = onOpen,
                    containerColor = Color(0xFF38BDF8),
                    contentColor = Color(0xFF04111D),
                    modifier = Modifier.weight(1.05f)
                )
                CompactAction(
                    label = "Stop",
                    icon = Icons.Default.Stop,
                    onClick = onStop,
                    containerColor = Color(0xFFEF4444).copy(alpha = 0.90f),
                    contentColor = Color.White,
                    modifier = Modifier.weight(0.9f)
                )
                CompactAction(
                    label = "Logs",
                    icon = Icons.AutoMirrored.Filled.Article,
                    onClick = onLogs,
                    containerColor = Color(0xFF1E293B),
                    contentColor = Color(0xFFE2E8F0),
                    modifier = Modifier.weight(0.9f)
                )
            }
        }
    }
}
