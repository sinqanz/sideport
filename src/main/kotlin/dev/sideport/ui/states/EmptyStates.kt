package dev.sideport.ui.states

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.sideport.adb.Device
import dev.sideport.adb.DeviceState
import dev.sideport.resources.Res
import dev.sideport.resources.ic_folder_open
import dev.sideport.resources.ic_info
import dev.sideport.resources.ic_lock
import dev.sideport.resources.ic_refresh
import dev.sideport.resources.ic_restart_alt
import dev.sideport.resources.ic_usb
import dev.sideport.resources.ic_warning
import dev.sideport.ui.Screen
import dev.sideport.ui.components.ButtonContent
import dev.sideport.ui.components.IconBadge
import dev.sideport.ui.components.SectionCard
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun EmptyState(
    icon: DrawableResource,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    steps: List<String> = emptyList(),
    actions: @Composable () -> Unit = {},
) {
    Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IconBadge(
                icon = icon,
                size = 72.dp,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 24.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )

            if (steps.isNotEmpty()) {
                SectionCard(Modifier.fillMaxWidth().padding(top = 24.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        steps.forEachIndexed { index, step -> Step(index + 1, step) }
                    }
                }
            }

            Row(
                modifier = Modifier.padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                actions()
            }
        }
    }
}

@Composable
private fun Step(number: Int, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary)
        }
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(top = 2.dp))
    }
}

@Composable
fun LoadingState(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CircularProgressIndicator()
            Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AdbMissingState(onChoose: () -> Unit, onRetry: () -> Unit) {
    EmptyState(
        icon = Res.drawable.ic_warning,
        title = "ADB isn't installed",
        message = "Sideport talks to your phone through Android platform-tools. " +
            "Install them, or point Sideport to an adb file you already have.",
        steps = listOf(
            "Download platform-tools from developer.android.com/tools/releases/platform-tools",
            "Unzip the folder and set ANDROID_HOME, or keep it in the default Android SDK location",
            "Come back here and try again",
        ),
    ) {
        OutlinedButton(onClick = onChoose, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
            ButtonContent(Res.drawable.ic_folder_open, "Choose adb")
        }
        Button(onClick = onRetry, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
            ButtonContent(Res.drawable.ic_refresh, "Try again")
        }
    }
}

@Composable
fun AdbFailedState(message: String, onRetry: () -> Unit) {
    EmptyState(icon = Res.drawable.ic_warning, title = "ADB didn't start", message = message) {
        Button(onClick = onRetry, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
            ButtonContent(Res.drawable.ic_refresh, "Try again")
        }
    }
}

@Composable
fun NoDeviceState(onRescan: () -> Unit) {
    EmptyState(
        icon = Res.drawable.ic_usb,
        title = "Connect your Android phone",
        message = "Plug it in with a USB cable. Sideport finds it on its own.",
        steps = listOf(
            "On the phone, open Settings › About phone and tap Build number seven times",
            "Open Settings › System › Developer options and turn on USB debugging",
            "Connect the cable and tap Allow when the phone asks",
        ),
    ) {
        OutlinedButton(onClick = onRescan, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
            ButtonContent(Res.drawable.ic_refresh, "Scan again")
        }
    }
}

@Composable
fun DeviceUnavailableState(device: Device, onRescan: () -> Unit) {
    val (icon, title, message) = when (device.state) {
        DeviceState.Unauthorized -> Triple(
            Res.drawable.ic_lock,
            "Allow USB debugging on ${device.name}",
            "Unlock the phone and tap Allow. Tick \"Always allow from this computer\" so you don't have to do this again.",
        )
        DeviceState.NoPermissions -> Triple(
            Res.drawable.ic_lock,
            "No access to ${device.name}",
            "Your system blocked the USB connection. On Linux, add a udev rule for Android devices and reconnect the cable.",
        )
        DeviceState.Offline -> Triple(
            Res.drawable.ic_warning,
            "${device.name} isn't responding",
            "Reconnect the cable, or turn USB debugging off and on again.",
        )
        else -> Triple(
            Res.drawable.ic_restart_alt,
            "${device.name} is in ${device.state.label.lowercase()} mode",
            "Restart the phone into Android to use Sideport.",
        )
    }
    EmptyState(icon = icon, title = title, message = message) {
        OutlinedButton(onClick = onRescan, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
            ButtonContent(Res.drawable.ic_refresh, "Scan again")
        }
    }
}

@Composable
fun ComingSoonState(screen: Screen) {
    EmptyState(
        icon = Res.drawable.ic_info,
        title = "${screen.title} is coming soon",
        message = "This part of Sideport isn't finished yet.",
    )
}
