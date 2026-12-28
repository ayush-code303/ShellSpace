package com.shellspace.desktop.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import com.shellspace.desktop.ui.theme.ShellSpaceSwitchCheckedThumb
import com.shellspace.desktop.ui.theme.ShellSpaceSwitchCheckedTrack
import com.shellspace.desktop.ui.theme.ShellSpaceSwitchUncheckedBorder
import com.shellspace.desktop.ui.theme.ShellSpaceSwitchUncheckedThumb
import com.shellspace.desktop.ui.theme.ShellSpaceSwitchUncheckedTrack

@Composable
fun ShellSpaceSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val colors = if (isDark) {
        SwitchDefaults.colors(
            checkedThumbColor = ShellSpaceSwitchCheckedThumb,
            checkedTrackColor = ShellSpaceSwitchCheckedTrack,
            checkedBorderColor = ShellSpaceSwitchCheckedTrack,
            uncheckedThumbColor = ShellSpaceSwitchUncheckedThumb,
            uncheckedTrackColor = ShellSpaceSwitchUncheckedTrack,
            uncheckedBorderColor = ShellSpaceSwitchUncheckedBorder,
        )
    } else {
        SwitchDefaults.colors(
            checkedTrackColor = MaterialTheme.colorScheme.secondary,
            checkedThumbColor = MaterialTheme.colorScheme.onSecondary
        )
    }

    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = colors,
        enabled = enabled,
        modifier = modifier
    )
}
