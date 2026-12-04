package dev.sideport.ui.overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.sideport.adb.AdbClient
import dev.sideport.adb.Device
import dev.sideport.adb.DeviceOverview
import dev.sideport.adb.OverviewLoader
import dev.sideport.adb.RebootTarget
import dev.sideport.adb.install
import dev.sideport.adb.openDeveloperOptions
import dev.sideport.adb.reboot
import dev.sideport.adb.screenshot
import dev.sideport.adb.setLayoutBounds
import dev.sideport.ui.Messages
import dev.sideport.ui.Platform
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.file.Path
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes

enum class OverviewAction { Screenshot, Install, Reboot, LayoutBounds, DeveloperOptions }

class OverviewModel(
    private val adb: AdbClient,
    val device: Device,
    private val scope: CoroutineScope,
    private val messages: Messages,
) {
    var overview by mutableStateOf<DeviceOverview?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var busy by mutableStateOf<OverviewAction?>(null)
        private set

    private val stamp = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")

    suspend fun load() {
        loading = true
        try {
            overview = OverviewLoader.load(adb, device.serial)
            error = null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "Could not read device information"
        } finally {
            loading = false
        }
    }

    fun refresh() {
        scope.launch { load() }
    }

    fun takeScreenshot() = perform(OverviewAction.Screenshot) {
        val bytes = adb.screenshot(device.serial)
        val file = withContext(Dispatchers.IO) {
            val folder = Platform.screenshotsFolder.createDirectories()
            val name = device.name.replace(Regex("[^A-Za-z0-9]+"), "-").trim('-')
            folder.resolve("${name}_${LocalDateTime.now().format(stamp)}.png").also { it.writeBytes(bytes) }
        }
        messages.show("Screenshot saved", action = "Show") { Platform.reveal(file) }
    }

    fun install(files: List<Path>) = perform(OverviewAction.Install) {
        var installed = 0
        files.forEach { file ->
            try {
                adb.install(device.serial, file)
                installed++
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                messages.show("Couldn't install ${file.fileName}: ${e.message}")
            }
        }
        when {
            installed == 1 && files.size == 1 -> messages.show("${files.first().fileName} installed")
            installed > 0 -> messages.show("Installed $installed of ${files.size} apps")
        }
        load()
    }

    fun reboot(target: RebootTarget) = perform(OverviewAction.Reboot) {
        adb.reboot(device.serial, target)
        messages.show("${device.name} is restarting")
    }

    fun toggleLayoutBounds() = perform(OverviewAction.LayoutBounds) {
        val enable = overview?.layoutBounds != true
        adb.setLayoutBounds(device.serial, enable)
        load()
        messages.show(if (enable) "Layout bounds on" else "Layout bounds off")
    }

    fun openDeveloperOptions() = perform(OverviewAction.DeveloperOptions) {
        adb.openDeveloperOptions(device.serial)
        messages.show("Opened developer options on ${device.name}")
    }

    private fun perform(action: OverviewAction, block: suspend () -> Unit) {
        if (busy != null) return
        scope.launch {
            busy = action
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                messages.show(e.message ?: "Something went wrong")
            } finally {
                busy = null
            }
        }
    }
}
