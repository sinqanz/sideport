package dev.sideport.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sideport.resources.Res
import dev.sideport.resources.ic_chevron_right
import dev.sideport.resources.ic_folder_open
import dev.sideport.resources.logo
import dev.sideport.resources.logo_dark
import dev.sideport.ui.AdbStatus
import dev.sideport.ui.AppState
import dev.sideport.ui.Platform
import dev.sideport.ui.components.ButtonContent
import dev.sideport.ui.components.ScreenHeader
import dev.sideport.ui.components.SectionCard
import dev.sideport.ui.components.SectionTitle
import dev.sideport.ui.theme.LocalCodeFont
import dev.sideport.ui.theme.LocalDarkTheme
import org.jetbrains.compose.resources.painterResource

private val version: String = System.getProperty("sideport.version") ?: "development build"

@Composable
fun SettingsScreen(state: AppState) {
    var opened by remember { mutableStateOf<Notice?>(null) }
    val scroll = rememberScrollState()

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Settings", subtitle = "About Sideport and the software it's built with")

        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AboutCard(Modifier.widthIn(max = 880.dp).fillMaxWidth())
                AdbCard(state, Modifier.widthIn(max = 880.dp).fillMaxWidth())
                LicensesCard(onOpen = { opened = it }, modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth())
            }
            VerticalScrollbar(
                adapter = rememberScrollbarAdapter(scroll),
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(4.dp),
            )
        }
    }

    opened?.let { LicenseDialog(it, onDismiss = { opened = null }) }
}

@Composable
private fun AboutCard(modifier: Modifier) {
    SectionCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Image(
                painter = painterResource(if (LocalDarkTheme.current) Res.drawable.logo_dark else Res.drawable.logo),
                contentDescription = null,
                modifier = Modifier.size(64.dp),
            )
            Column {
                Text("Sideport", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Version $version",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = "Manage Android phones, tablets and emulators from your computer.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = "Android is a trademark of Google LLC. Sideport is an independent project " +
                "and isn't affiliated with or endorsed by Google.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun AdbCard(state: AppState, modifier: Modifier) {
    val status = state.adbStatus
    val path = state.adb?.executable?.toString()

    SectionCard(modifier) {
        SectionTitle("ADB")
        Text(
            text = when (status) {
                is AdbStatus.Ready -> if (status.version != null) "Using platform-tools ${status.version} from" else "Using adb from"
                AdbStatus.Starting -> "Looking for adb…"
                AdbStatus.Missing -> "No adb program was found on this computer."
                is AdbStatus.Failed -> status.message
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (path != null) {
            Text(
                text = path,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = LocalCodeFont.current,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        OutlinedButton(
            onClick = { Platform.chooseFiles("Choose the adb program").firstOrNull()?.let(state::start) },
            contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
            modifier = Modifier.padding(top = 16.dp),
        ) {
            ButtonContent(Res.drawable.ic_folder_open, "Use a different adb")
        }
    }
}

@Composable
private fun LicensesCard(onOpen: (Notice) -> Unit, modifier: Modifier) {
    SectionCard(modifier) {
        SectionTitle("Open-source licenses")
        Text(
            text = "Sideport is built with these projects. Thank you to everyone who works on them.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
        )
        notices.forEachIndexed { index, notice ->
            Surface(
                onClick = { onOpen(notice) },
                shape = MaterialTheme.shapes.medium,
                color = Color.Transparent,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(notice.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${notice.owner} · ${notice.license}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        painter = painterResource(Res.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (index < notices.lastIndex) {
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun LicenseDialog(notice: Notice, onDismiss: () -> Unit) {
    val text by produceState(initialValue = "", notice) {
        value = notice.file?.let { Res.readBytes(it).decodeToString() }
            ?: "The Java runtime that comes with the Sideport installers keeps its license files " +
            "in the legal folder of the runtime. You can also read them at ${notice.url}."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(notice.name) },
        text = {
            Column {
                Text(
                    text = "${notice.owner}\n${notice.license}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val scroll = rememberScrollState()
                Box(Modifier.padding(top = 16.dp).heightIn(max = 360.dp).verticalScroll(scroll)) {
                    Text(text, style = MaterialTheme.typography.bodySmall, fontFamily = LocalCodeFont.current)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = { TextButton(onClick = { Platform.browse(notice.url) }) { Text("Visit website") } },
        modifier = Modifier.widthIn(max = 640.dp),
    )
}
