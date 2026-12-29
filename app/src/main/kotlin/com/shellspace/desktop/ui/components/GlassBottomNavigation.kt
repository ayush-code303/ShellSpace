package com.shellspace.desktop.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild

/** Bottom tabs: Home · Distros · Store. Terminal & Settings live on the global top bar. */
enum class BottomTab(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    DISTROS("Distros", Icons.Default.List),
    STORE("Store", Icons.Default.Apps),
    TERMINAL("Terminal", Icons.Default.Terminal)
}

private val BottomNavItems = listOf(BottomTab.HOME, BottomTab.DISTROS, BottomTab.STORE)

@Composable
fun GlassBottomNavigation(
    selectedTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val blurBackgroundColor = remember(surfaceColor) {
        surfaceColor.copy(alpha = 0.78f)
    }

    Box(
        modifier = modifier
            .padding(horizontal = 20.dp, vertical = 18.dp)
            .fillMaxWidth()
            .height(70.dp)
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(26.dp)
            )
            .clip(RoundedCornerShape(26.dp))
            .hazeChild(state = hazeState) {
                backgroundColor = blurBackgroundColor
                blurRadius = 100.dp
                noiseFactor = 0.08f
            }
            .border(
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                ),
                shape = RoundedCornerShape(26.dp)
            )
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxSize()
        ) {
            BottomNavItems.forEach { tab ->
                val isSelected = selectedTab == tab
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onTabSelected(tab) },
                    icon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title
                        )
                    },
                    label = {
                        Text(
                            text = tab.title,
                            fontSize = 11.5.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF93C5FD),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.52f),
                        selectedTextColor = Color(0xFFE0F2FE),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.52f),
                        indicatorColor = Color(0xFF3B82F6).copy(alpha = 0.22f)
                    )
                )
            }
        }
    }
}
