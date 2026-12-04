package dev.sideport.ui.overview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import dev.sideport.adb.AdbClient
import dev.sideport.adb.BatteryStatus
import dev.sideport.adb.Device
import dev.sideport.adb.DeviceOverview
import dev.sideport.adb.RebootTarget
import dev.sideport.adb.Transport
import dev.sideport.resources.Res
import dev.sideport.resources.ic_arrow_drop_down
import dev.sideport.resources.ic_battery_charging_full
import dev.sideport.resources.ic_battery_full
import dev.sideport.resources.ic_build
import dev.sideport.resources.ic_content_copy
import dev.sideport.resources.ic_crop_free
import dev.sideport.resources.ic_developer_board
import dev.sideport.resources.ic_developer_mode
import dev.sideport.resources.ic_folder_open
import dev.sideport.resources.ic_hard_drive
import dev.sideport.resources.ic_install_mobile
import dev.sideport.resources.ic_memory
import dev.sideport.resources.ic_photo_camera
import dev.sideport.resources.ic_refresh
import dev.sideport.resources.ic_restart_alt
import dev.sideport.resources.ic_smartphone
import dev.sideport.resources.ic_terminal
import dev.sideport.resources.ic_warning
import dev.sideport.resources.ic_wifi
import dev.sideport.resources.ic_wifi_off
import dev.sideport.ui.AppState
import dev.sideport.ui.Format
import dev.sideport.ui.Platform
import dev.sideport.ui.Screen
import dev.sideport.ui.components.ButtonContent
import dev.sideport.ui.components.IconBadge
import dev.sideport.ui.components.ScreenHeader
import dev.sideport.ui.components.SectionCard
import dev.sideport.ui.components.SectionTitle
import dev.sideport.ui.components.TooltipIconButton
import dev.sideport.ui.stateColor
import dev.sideport.ui.states.EmptyState
import dev.sideport.ui.states.LoadingState
import dev.sideport.ui.summary
import dev.sideport.ui.theme.Mint
import dev.sideport.ui.transportIcon
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.io.path.createDirectories
import kotlin.time.Duration.Companion.seconds

@Composable
fun OverviewScreen(state: AppState, adb: AdbClient, device: Device) {
    val scope = rememberCoroutineScope()
    val model = remember(device.serial) { OverviewModel(adb, device, scope, state.messages) }
    var pendingReboot by remember { mutableStateOf<RebootTarget?>(null) }

    LaunchedEffect(model) {
        while (true) {
            model.load()
            delay(15.seconds)
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Overview", subtitle = subtitle(device, model.overview)) {
            TooltipIconButton(
                icon = Res.drawable.ic_refresh,
                label = "Refresh",
                onClick = model::refresh,
                busy = model.loading && model.overview != null,
            )
            OutlinedButton(
                onClick = model::takeScreenshot,
                enabled = model.busy == null,
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
            ) {
                ButtonContent(Res.drawable.ic_photo_camera, "Screenshot", busy = model.busy == OverviewAction.Screenshot)
            }
            Button(
                onClick = {
                    val files = Platform.chooseFiles("Choose APK files", extension = "apk", multiple = true)
                    if (files.isNotEmpty()) model.install(files)
                },
                enabled = model.busy == null,
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
            ) {
                ButtonContent(Res.drawable.ic_install_mobile, "Install APK", busy = model.busy == OverviewAction.Install)
            }
        }

        val overview = model.overview
        val error = model.error
        when {
            overview != null -> OverviewContent(state, model, overview, onReboot = { pendingReboot = it })
            error != null -> EmptyState(
                icon = Res.drawable.ic_warning,
                title = "Couldn't read ${device.name}",
                message = error,
            ) {
                Button(onClick = model::refresh, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
                    ButtonContent(Res.drawable.ic_refresh, "Try again")
                }
            }
            else -> LoadingState("Reading ${device.name}…")
        }
    }

    pendingReboot?.let { target ->
        RebootDialog(
            device = device,
            target = target,
            onConfirm = {
                model.reboot(target)
                pendingReboot = null
            },
            onDismiss = { pendingReboot = null },
        )
    }
}

private fun subtitle(device: Device, overview: DeviceOverview?): String {
    val android = overview?.androidVersion ?: return device.name
    return "${overview.model ?: device.name} · Android $android"
}

@Composable
private fun OverviewContent(
    state: AppState,
    model: OverviewModel,
    overview: DeviceOverview,
    onReboot: (RebootTarget) -> Unit,
) {
    val scroll = rememberScrollState()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 900.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Split(
                wide = wide,
                first = { DeviceCard(model.device, overview, { state.screen = Screen.Shell }, onReboot, it) },
                second = { DevicesCard(state, it) },
            )
            Stats(model.device, overview, wide)
            Split(
                wide = wide,
                first = { AboutCard(state, overview, wide, it) },
                second = { QuickActionsCard(model, overview, onReboot, it) },
            )
        }

        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(scroll),
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(4.dp),
        )
    }
}

@Composable
private fun Split(
    wide: Boolean,
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
) {
    if (wide) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            first(Modifier.weight(2f).fillMaxHeight())
            second(Modifier.weight(1f).fillMaxHeight())
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            first(Modifier.fillMaxWidth())
            second(Modifier.fillMaxWidth())
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeviceCard(
    device: Device,
    overview: DeviceOverview,
    onOpenShell: () -> Unit,
    onReboot: (RebootTarget) -> Unit,
    modifier: Modifier,
) {
    val connection = when (device.transport) {
        Transport.Usb -> "Connected with USB"
        Transport.Wifi -> "Connected over Wi-Fi"
        Transport.Emulator -> "Emulator"
    }
    val identity = listOfNotNull(
        overview.manufacturer?.replaceFirstChar(Char::uppercase),
        overview.codename,
        device.serial,
    ).joinToString(" · ")

    SectionCard(modifier) {
        Row(
            modifier = Modifier.fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            IconBadge(
                icon = Res.drawable.ic_smartphone,
                size = 88.dp,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        painter = painterResource(device.transportIcon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(connection, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Text(
                    text = overview.model ?: device.name,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    text = identity,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    overview.androidVersion?.let { InfoChip("Android $it") }
                    overview.sdk?.let { InfoChip("API $it") }
                    overview.abi?.let { InfoChip(it) }
                    overview.buildType?.takeIf { it != "user" }?.let { InfoChip(it) }
                }
                Row(
                    modifier = Modifier.padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(onClick = onOpenShell, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
                        ButtonContent(Res.drawable.ic_terminal, "Open shell")
                    }
                    RebootMenu(onReboot)
                }
            }
        }
    }
}

@Composable
private fun InfoChip(text: String) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun RebootMenu(onReboot: (RebootTarget) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
            ButtonContent(Res.drawable.ic_restart_alt, "Restart")
            Icon(painterResource(Res.drawable.ic_arrow_drop_down), contentDescription = null, modifier = Modifier.size(20.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, offset = DpOffset(0.dp, 4.dp)) {
            RebootTarget.entries.forEach { target ->
                DropdownMenuItem(
                    text = { Text(rebootLabel(target)) },
                    leadingIcon = { Icon(painterResource(rebootIcon(target)), contentDescription = null) },
                    onClick = {
                        expanded = false
                        onReboot(target)
                    },
                )
            }
        }
    }
}

private fun rebootLabel(target: RebootTarget) = when (target) {
    RebootTarget.System -> "Restart"
    RebootTarget.Recovery -> "Restart to recovery"
    RebootTarget.Bootloader -> "Restart to bootloader"
}

private fun rebootIcon(target: RebootTarget) = when (target) {
    RebootTarget.System -> Res.drawable.ic_restart_alt
    RebootTarget.Recovery -> Res.drawable.ic_build
    RebootTarget.Bootloader -> Res.drawable.ic_developer_board
}

@Composable
private fun DevicesCard(state: AppState, modifier: Modifier) {
    SectionCard(modifier) {
        SectionTitle("Devices") {
            TooltipIconButton(Res.drawable.ic_refresh, "Scan for devices", state::rescan)
        }
        Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            state.devices.forEach { device ->
                val selected = device.serial == state.selectedSerial
                Surface(
                    onClick = { state.select(device) },
                    shape = MaterialTheme.shapes.medium,
                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            painter = painterResource(device.transportIcon),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(Modifier.weight(1f)) {
                            Text(device.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = device.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (!device.isOnline) {
                            Text(device.state.label, style = MaterialTheme.typography.labelMedium, color = device.stateColor())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Stats(device: Device, overview: DeviceOverview, wide: Boolean) {
    val cards: List<@Composable (Modifier) -> Unit> = listOf(
        { BatteryCard(overview, it) },
        { StorageCard(overview, it) },
        { MemoryCard(overview, it) },
        { NetworkCard(device, overview, it) },
    )
    val rows = if (wide) listOf(cards) else cards.chunked(2)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                row.forEach { card -> card(Modifier.weight(1f).fillMaxHeight()) }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    icon: DrawableResource,
    value: AnnotatedString,
    supporting: String,
    modifier: Modifier,
    progress: Float? = null,
    warning: Boolean = false,
) {
    SectionCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBadge(icon, size = 36.dp)
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(value, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 16.dp))
        if (progress != null) {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = if (warning) MaterialTheme.colorScheme.error else Mint,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
        }
        Text(
            text = supporting,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}

@Composable
private fun amount(value: Long, total: Long): AnnotatedString {
    val (used, _) = Format.scale(value, total)
    val (all, unit) = Format.scale(total, total)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val small = MaterialTheme.typography.bodyLarge
    return buildAnnotatedString {
        append("$used $unit")
        withStyle(SpanStyle(color = muted, fontSize = small.fontSize)) { append(" of $all $unit") }
    }
}

@Composable
private fun BatteryCard(overview: DeviceOverview, modifier: Modifier) {
    val battery = overview.battery
    if (battery == null) {
        StatCard("Battery", Res.drawable.ic_battery_full, AnnotatedString("—"), "Not reported", modifier)
        return
    }
    val charging = battery.status == BatteryStatus.Charging
    val status = if (charging && battery.source != null) "Charging over ${battery.source.label}" else battery.status.label
    StatCard(
        title = "Battery",
        icon = if (charging) Res.drawable.ic_battery_charging_full else Res.drawable.ic_battery_full,
        value = AnnotatedString("${battery.level}%"),
        supporting = listOfNotNull(status, battery.temperature?.let(Format::temperature)).joinToString(" · "),
        progress = battery.level / 100f,
        warning = battery.level <= 15 && !charging,
        modifier = modifier,
    )
}

@Composable
private fun StorageCard(overview: DeviceOverview, modifier: Modifier) {
    val storage = overview.storage
    if (storage == null) {
        StatCard("Storage", Res.drawable.ic_hard_drive, AnnotatedString("—"), "Not reported", modifier)
        return
    }
    StatCard(
        title = "Storage",
        icon = Res.drawable.ic_hard_drive,
        value = amount(storage.usedBytes, storage.totalBytes),
        supporting = listOfNotNull(
            "${Format.bytes(storage.availableBytes)} free",
            overview.packageCount?.let { "$it apps" },
        ).joinToString(" · "),
        progress = storage.usedFraction,
        warning = storage.usedFraction > 0.9f,
        modifier = modifier,
    )
}

@Composable
private fun MemoryCard(overview: DeviceOverview, modifier: Modifier) {
    val memory = overview.memory
    if (memory == null) {
        StatCard("Memory", Res.drawable.ic_memory, AnnotatedString("—"), "Not reported", modifier)
        return
    }
    StatCard(
        title = "Memory",
        icon = Res.drawable.ic_memory,
        value = amount(memory.usedBytes, memory.totalBytes),
        supporting = "${Format.bytes(memory.availableBytes)} available",
        progress = memory.usedFraction,
        modifier = modifier,
    )
}

@Composable
private fun NetworkCard(device: Device, overview: DeviceOverview, modifier: Modifier) {
    val address = overview.wifiAddress
    val adb = if (device.transport == Transport.Wifi) "ADB over Wi-Fi" else "ADB over ${device.transport.label}"
    StatCard(
        title = "Network",
        icon = if (address != null) Res.drawable.ic_wifi else Res.drawable.ic_wifi_off,
        value = AnnotatedString(if (address != null) "Wi-Fi" else "Offline"),
        supporting = listOfNotNull(address, adb).joinToString(" · "),
        modifier = modifier,
    )
}

private fun aboutRows(overview: DeviceOverview): List<Pair<String, String>> = listOfNotNull(
    overview.manufacturer?.let { "Manufacturer" to it.replaceFirstChar(Char::uppercase) },
    overview.model?.let { "Model" to it },
    overview.androidVersion?.let { "Android version" to listOfNotNull(it, overview.sdk?.let { sdk -> "API $sdk" }).joinToString(" · ") },
    overview.buildId?.let { "Build number" to it },
    Format.date(overview.securityPatch)?.let { "Security update" to it },
    overview.display?.let { "Screen" to "${it.width} × ${it.height}" },
    overview.display?.density?.let { "Density" to "$it dpi" },
    overview.kernel?.let { "Kernel" to it },
    overview.abi?.let { "Processor" to it },
    overview.bootloaderLocked?.let { "Bootloader" to if (it) "Locked" else "Unlocked" },
    overview.uptime?.let { "Up time" to Format.uptime(it) },
    overview.encryption?.let {
        "Encryption" to when (it) {
            "file" -> "File-based"
            "block" -> "Full disk"
            else -> it.replaceFirstChar(Char::uppercase)
        }
    },
)

@Composable
private fun AboutCard(state: AppState, overview: DeviceOverview, wide: Boolean, modifier: Modifier) {
    val rows = aboutRows(overview)
    val columns = if (wide) rows.chunked((rows.size + 1) / 2) else listOf(rows)

    SectionCard(modifier) {
        SectionTitle("About this device") {
            TextButton(
                onClick = {
                    Platform.copy(rows.joinToString("\n") { (label, value) -> "$label: $value" })
                    state.messages.show("Copied to clipboard")
                },
                contentPadding = ButtonDefaults.TextButtonWithIconContentPadding,
            ) {
                ButtonContent(Res.drawable.ic_content_copy, "Copy")
            }
        }
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            columns.forEach { column ->
                Column(Modifier.weight(1f)) {
                    column.forEachIndexed { index, (label, value) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.End,
                            )
                        }
                        if (index < column.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionsCard(
    model: OverviewModel,
    overview: DeviceOverview,
    onReboot: (RebootTarget) -> Unit,
    modifier: Modifier,
) {
    SectionCard(modifier) {
        SectionTitle("Quick actions", Modifier.padding(bottom = 8.dp))
        ActionRow(Res.drawable.ic_build, "Restart to recovery", onClick = { onReboot(RebootTarget.Recovery) })
        ActionRow(Res.drawable.ic_developer_board, "Restart to bootloader", onClick = { onReboot(RebootTarget.Bootloader) })
        ActionRow(
            icon = Res.drawable.ic_crop_free,
            label = "Show layout bounds",
            enabled = model.busy == null,
            onClick = model::toggleLayoutBounds,
        ) {
            Switch(
                checked = overview.layoutBounds,
                onCheckedChange = { model.toggleLayoutBounds() },
                enabled = model.busy == null,
            )
        }
        ActionRow(
            icon = Res.drawable.ic_developer_mode,
            label = "Open developer options",
            enabled = model.busy == null,
            onClick = model::openDeveloperOptions,
        )
        ActionRow(
            icon = Res.drawable.ic_folder_open,
            label = "Open screenshots folder",
            onClick = { Platform.reveal(Platform.screenshotsFolder.createDirectories()) },
        )
    }
}

@Composable
private fun ActionRow(
    icon: DrawableResource,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    trailing: @Composable () -> Unit = {},
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            trailing()
        }
    }
}

@Composable
private fun RebootDialog(device: Device, target: RebootTarget, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val (title, message) = when (target) {
        RebootTarget.System -> "Restart ${device.name}?" to "The phone disconnects for a moment while it restarts."
        RebootTarget.Recovery ->
            "Restart to recovery?" to "${device.name} starts in recovery mode. Use the phone's buttons to get back to Android."
        RebootTarget.Bootloader ->
            "Restart to bootloader?" to "${device.name} starts in the bootloader. ADB isn't available until Android starts again."
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(rebootIcon(target)), contentDescription = null) },
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Restart") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
