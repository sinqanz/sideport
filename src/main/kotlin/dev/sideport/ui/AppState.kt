package dev.sideport.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.sideport.adb.AdbClient
import dev.sideport.adb.AdbLocator
import dev.sideport.adb.Device
import dev.sideport.resources.Res
import dev.sideport.resources.ic_apps
import dev.sideport.resources.ic_apps_filled
import dev.sideport.resources.ic_article
import dev.sideport.resources.ic_article_filled
import dev.sideport.resources.ic_cast
import dev.sideport.resources.ic_cast_filled
import dev.sideport.resources.ic_dashboard
import dev.sideport.resources.ic_dashboard_filled
import dev.sideport.resources.ic_folder
import dev.sideport.resources.ic_folder_filled
import dev.sideport.resources.ic_settings
import dev.sideport.resources.ic_settings_filled
import dev.sideport.resources.ic_swap_horiz
import dev.sideport.resources.ic_swap_horiz_filled
import dev.sideport.resources.ic_terminal
import dev.sideport.resources.ic_terminal_filled
import dev.sideport.resources.ic_wifi
import dev.sideport.resources.ic_wifi_filled
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import java.nio.file.Path
import kotlin.time.Duration.Companion.seconds

enum class Screen(val title: String, val icon: DrawableResource, val selectedIcon: DrawableResource) {
    Overview("Overview", Res.drawable.ic_dashboard, Res.drawable.ic_dashboard_filled),
    Apps("Apps", Res.drawable.ic_apps, Res.drawable.ic_apps_filled),
    Files("Files", Res.drawable.ic_folder, Res.drawable.ic_folder_filled),
    Logcat("Logcat", Res.drawable.ic_article, Res.drawable.ic_article_filled),
    Shell("Shell", Res.drawable.ic_terminal, Res.drawable.ic_terminal_filled),
    Mirror("Screen mirror", Res.drawable.ic_cast, Res.drawable.ic_cast_filled),
    Pairing("Wireless pairing", Res.drawable.ic_wifi, Res.drawable.ic_wifi_filled),
    Ports("Port forwarding", Res.drawable.ic_swap_horiz, Res.drawable.ic_swap_horiz_filled),
    Settings("Settings", Res.drawable.ic_settings, Res.drawable.ic_settings_filled),
}

sealed interface AdbStatus {
    data object Starting : AdbStatus
    data object Missing : AdbStatus
    data class Ready(val version: String?) : AdbStatus
    data class Failed(val message: String) : AdbStatus
}

class Messages(private val scope: CoroutineScope) {

    val host = SnackbarHostState()

    fun show(text: String, action: String? = null, onAction: () -> Unit = {}) {
        scope.launch {
            val result = host.showSnackbar(
                message = text,
                actionLabel = action,
                withDismissAction = action == null,
                duration = if (action == null) SnackbarDuration.Short else SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) onAction()
        }
    }
}

class AppState(private val scope: CoroutineScope) {

    val messages = Messages(scope)

    var adbStatus by mutableStateOf<AdbStatus>(AdbStatus.Starting)
        private set
    var adb by mutableStateOf<AdbClient?>(null)
        private set
    var devices by mutableStateOf<List<Device>>(emptyList())
        private set
    var selectedSerial by mutableStateOf<String?>(null)
        private set
    var screen by mutableStateOf(Screen.Overview)

    val selectedDevice: Device?
        get() = devices.firstOrNull { it.serial == selectedSerial }

    private var monitor: Job? = null

    fun start(executable: Path? = null) {
        monitor?.cancel()
        monitor = scope.launch {
            adbStatus = AdbStatus.Starting
            val path = executable ?: AdbLocator.find()
            if (path == null) {
                adb = null
                adbStatus = AdbStatus.Missing
                return@launch
            }

            val client = AdbClient(path)
            if (!client.startServer()) {
                adb = null
                adbStatus = AdbStatus.Failed("The adb server at $path did not start.")
                return@launch
            }

            adb = client
            adbStatus = AdbStatus.Ready(client.version())

            var first = true
            while (isActive) {
                runCatching { client.devices() }.onSuccess { update(it, announce = !first) }
                first = false
                delay(2.seconds)
            }
        }
    }

    fun select(device: Device) {
        selectedSerial = device.serial
    }

    fun rescan() {
        val client = adb ?: return
        scope.launch {
            runCatching { client.devices() }.onSuccess { update(it, announce = true) }
        }
    }

    private fun update(list: List<Device>, announce: Boolean) {
        val before = devices.associateBy { it.serial }
        devices = list

        if (announce) {
            list.filter { it.serial !in before }.forEach { messages.show("${it.name} connected") }
            before.values.filter { old -> list.none { it.serial == old.serial } }
                .forEach { messages.show("${it.name} disconnected") }
        }

        if (list.none { it.serial == selectedSerial }) {
            selectedSerial = (list.firstOrNull { it.isOnline } ?: list.firstOrNull())?.serial
        }
    }
}
