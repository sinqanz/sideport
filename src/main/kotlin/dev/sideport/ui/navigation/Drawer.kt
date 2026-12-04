package dev.sideport.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import dev.sideport.adb.Device
import dev.sideport.resources.Res
import dev.sideport.resources.ic_check_circle
import dev.sideport.resources.ic_error
import dev.sideport.resources.ic_refresh
import dev.sideport.resources.ic_smartphone
import dev.sideport.resources.ic_unfold_more
import dev.sideport.resources.ic_warning
import dev.sideport.resources.wordmark
import dev.sideport.resources.wordmark_dark
import dev.sideport.ui.AdbStatus
import dev.sideport.ui.AppState
import dev.sideport.ui.Screen
import dev.sideport.ui.components.IconBadge
import dev.sideport.ui.stateColor
import dev.sideport.ui.summary
import dev.sideport.ui.theme.LocalDarkTheme
import dev.sideport.ui.transportIcon
import org.jetbrains.compose.resources.painterResource

private val deviceScreens = listOf(Screen.Overview, Screen.Apps, Screen.Files, Screen.Logcat, Screen.Shell)
private val toolScreens = listOf(Screen.Mirror, Screen.Pairing, Screen.Ports)

@Composable
fun Drawer(state: AppState, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 12.dp, vertical = 16.dp)) {
        Image(
            painter = painterResource(if (LocalDarkTheme.current) Res.drawable.wordmark_dark else Res.drawable.wordmark),
            contentDescription = "Sideport",
            modifier = Modifier.padding(start = 14.dp, top = 6.dp, bottom = 22.dp).height(36.dp),
        )

        DeviceSwitcher(state)
        Spacer(Modifier.height(16.dp))

        deviceScreens.forEach { DrawerItem(it, state) }

        Text(
            text = "Tools",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp),
        )
        toolScreens.forEach { DrawerItem(it, state) }

        Spacer(Modifier.weight(1f))
        AdbStatusLine(state.adbStatus)
        DrawerItem(Screen.Settings, state)
    }
}

@Composable
private fun DrawerItem(screen: Screen, state: AppState) {
    val selected = state.screen == screen
    NavigationDrawerItem(
        label = { Text(screen.title, style = MaterialTheme.typography.labelLarge) },
        icon = {
            Icon(
                painter = painterResource(if (selected) screen.selectedIcon else screen.icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        },
        selected = selected,
        onClick = { state.screen = screen },
        modifier = Modifier.height(44.dp),
        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent),
    )
}

@Composable
private fun DeviceSwitcher(state: AppState) {
    var expanded by remember { mutableStateOf(false) }
    val device = state.selectedDevice

    Box {
        Surface(
            onClick = { expanded = true },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconBadge(
                    icon = Res.drawable.ic_smartphone,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        text = device?.name ?: "No device",
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = device?.summary ?: "Connect a phone with USB",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    painter = painterResource(Res.drawable.ic_unfold_more),
                    contentDescription = "Switch device",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            offset = DpOffset(0.dp, 4.dp),
            modifier = Modifier.width(280.dp),
        ) {
            if (state.devices.isEmpty()) {
                Text(
                    text = "No devices found",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            state.devices.forEach { item ->
                DeviceMenuItem(item, selected = item.serial == state.selectedSerial) {
                    state.select(item)
                    expanded = false
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            DropdownMenuItem(
                text = { Text("Scan for devices") },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_refresh), contentDescription = null) },
                onClick = {
                    state.rescan()
                    expanded = false
                },
            )
        }
    }
}

@Composable
private fun DeviceMenuItem(device: Device, selected: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Column {
                Text(device.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = device.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        leadingIcon = { Icon(painterResource(device.transportIcon), contentDescription = null) },
        trailingIcon = {
            if (selected) {
                Icon(
                    painter = painterResource(Res.drawable.ic_check_circle),
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                )
            } else if (!device.isOnline) {
                Text(device.state.label, style = MaterialTheme.typography.labelSmall, color = device.stateColor())
            }
        },
        onClick = onClick,
    )
}

@Composable
private fun AdbStatusLine(status: AdbStatus) {
    val (icon, text, tint) = when (status) {
        is AdbStatus.Ready -> Triple(
            Res.drawable.ic_check_circle,
            if (status.version != null) "ADB ${status.version} is running" else "ADB is running",
            MaterialTheme.colorScheme.primary,
        )
        AdbStatus.Starting -> Triple(Res.drawable.ic_refresh, "Starting ADB…", MaterialTheme.colorScheme.onSurfaceVariant)
        AdbStatus.Missing -> Triple(Res.drawable.ic_warning, "ADB not found", MaterialTheme.colorScheme.error)
        is AdbStatus.Failed -> Triple(Res.drawable.ic_error, "ADB stopped", MaterialTheme.colorScheme.error)
    }
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
