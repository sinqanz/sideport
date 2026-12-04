package dev.sideport

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.sideport.resources.Res
import dev.sideport.resources.logo
import dev.sideport.ui.App
import dev.sideport.ui.AppState
import dev.sideport.ui.Platform
import dev.sideport.ui.theme.SideportTheme
import org.jetbrains.compose.resources.painterResource
import java.awt.Color
import java.awt.Dimension

fun main() {
    if (Platform.isMac) {
        System.setProperty("apple.awt.application.appearance", "system")
        System.setProperty("apple.awt.application.name", "Sideport")
    }

    application {
        val windowState = rememberWindowState(
            size = DpSize(1320.dp, 880.dp),
            position = WindowPosition(Alignment.Center),
        )

        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = "Sideport",
            icon = painterResource(Res.drawable.logo),
        ) {
            val darkTheme = isSystemInDarkTheme()
            val scope = rememberCoroutineScope()
            val state = remember { AppState(scope) }

            LaunchedEffect(Unit) {
                window.minimumSize = Dimension(1060, 740)
                if (Platform.isMac) window.rootPane.putClientProperty("apple.awt.transparentTitleBar", true)
                state.start()
            }

            SideportTheme(darkTheme) {
                val background = MaterialTheme.colorScheme.surfaceContainer
                LaunchedEffect(background) { window.background = Color(background.toArgb()) }
                App(state)
            }
        }
    }
}
