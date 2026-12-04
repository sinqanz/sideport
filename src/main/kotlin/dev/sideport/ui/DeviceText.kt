package dev.sideport.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.sideport.adb.Device
import dev.sideport.adb.DeviceState
import dev.sideport.adb.Transport
import dev.sideport.resources.Res
import dev.sideport.resources.ic_devices
import dev.sideport.resources.ic_usb
import dev.sideport.resources.ic_wifi
import org.jetbrains.compose.resources.DrawableResource

val Device.summary: String
    get() = "${transport.label} · $serial"

val Device.transportIcon: DrawableResource
    get() = when (transport) {
        Transport.Usb -> Res.drawable.ic_usb
        Transport.Wifi -> Res.drawable.ic_wifi
        Transport.Emulator -> Res.drawable.ic_devices
    }

@Composable
fun Device.stateColor(): Color = when (state) {
    DeviceState.Online -> MaterialTheme.colorScheme.primary
    DeviceState.Unauthorized, DeviceState.NoPermissions, DeviceState.Offline -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}
