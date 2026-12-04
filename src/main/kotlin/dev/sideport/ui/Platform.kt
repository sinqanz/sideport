package dev.sideport.ui

import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.URI
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.isDirectory

object Platform {

    private val os = System.getProperty("os.name").lowercase()
    val isMac = os.startsWith("mac")
    val isWindows = os.startsWith("windows")

    val screenshotsFolder: Path
        get() = Path(System.getProperty("user.home"), "Pictures", "Sideport")

    fun chooseFiles(title: String, extension: String? = null, multiple: Boolean = false): List<Path> {
        val dialog = FileDialog(null as Frame?, title, FileDialog.LOAD).apply {
            isMultipleMode = multiple
            if (extension != null) {
                setFilenameFilter { _, name -> name.endsWith(".$extension", ignoreCase = true) }
                if (isWindows) file = "*.$extension"
            }
        }
        dialog.isVisible = true
        return dialog.files.map { it.toPath() }
    }

    fun reveal(path: Path): Boolean {
        val command = when {
            isMac -> listOf("open", "-R", path.toString())
            isWindows -> listOf("explorer.exe", "/select,", path.toString())
            else -> listOf("xdg-open", (if (path.isDirectory()) path else path.parent).toString())
        }
        return runCatching { ProcessBuilder(command).start() }.isSuccess
    }

    fun browse(url: String): Boolean = runCatching {
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(URI(url))
        } else {
            ProcessBuilder("xdg-open", url).start()
        }
    }.isSuccess

    fun copy(text: String) {
        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
    }
}
