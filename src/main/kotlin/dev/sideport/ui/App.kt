package dev.sideport.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sideport.ui.navigation.Drawer
import dev.sideport.ui.overview.OverviewScreen
import dev.sideport.ui.settings.SettingsScreen
import dev.sideport.ui.states.AdbFailedState
import dev.sideport.ui.states.AdbMissingState
import dev.sideport.ui.states.ComingSoonState
import dev.sideport.ui.states.DeviceUnavailableState
import dev.sideport.ui.states.LoadingState
import dev.sideport.ui.states.NoDeviceState

@Composable
fun App(state: AppState) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Box(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxSize()) {
                Drawer(state, Modifier.width(280.dp).fillMaxHeight())
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(top = 8.dp, end = 8.dp, bottom = 8.dp),
                ) {
                    Content(state)
                }
            }
            SnackbarHost(
                hostState = state.messages.host,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
            )
        }
    }
}

@Composable
private fun Content(state: AppState) {
    val status = state.adbStatus
    val adb = state.adb
    val device = state.selectedDevice

    when {
        state.screen == Screen.Settings -> SettingsScreen(state)
        status is AdbStatus.Missing -> AdbMissingState(
            onChoose = { Platform.chooseFiles("Choose the adb program").firstOrNull()?.let(state::start) },
            onRetry = { state.start() },
        )
        status is AdbStatus.Failed -> AdbFailedState(status.message, onRetry = { state.start() })
        adb == null -> LoadingState("Starting ADB…")
        device == null -> NoDeviceState(onRescan = state::rescan)
        !device.isOnline -> DeviceUnavailableState(device, onRescan = state::rescan)
        else -> key(device.serial) {
            when (state.screen) {
                Screen.Overview -> OverviewScreen(state, adb, device)
                else -> ComingSoonState(state.screen)
            }
        }
    }
}
