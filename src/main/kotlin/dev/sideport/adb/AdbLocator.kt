package dev.sideport.adb

import java.io.File
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.isExecutable
import kotlin.io.path.isRegularFile

object AdbLocator {

    private val os = System.getProperty("os.name").lowercase()
    private val isWindows = os.startsWith("windows")
    private val isMac = os.startsWith("mac")
    private val executable = if (isWindows) "adb.exe" else "adb"

    fun find(): Path? = candidates().firstOrNull { it.isRegularFile() && it.isExecutable() }

    private fun candidates(): List<Path> = buildList {
        listOf("ANDROID_HOME", "ANDROID_SDK_ROOT").forEach { variable ->
            System.getenv(variable)?.takeIf { it.isNotBlank() }?.let { add(Path(it, "platform-tools", executable)) }
        }

        System.getenv("PATH")
            ?.split(File.pathSeparator)
            ?.filter { it.isNotBlank() }
            ?.forEach { add(Path(it, executable)) }

        val home = System.getProperty("user.home")
        when {
            isMac -> {
                add(Path(home, "Library", "Android", "sdk", "platform-tools", executable))
                add(Path("/opt/homebrew/bin", executable))
                add(Path("/usr/local/bin", executable))
            }
            isWindows -> {
                System.getenv("LOCALAPPDATA")?.let { add(Path(it, "Android", "Sdk", "platform-tools", executable)) }
            }
            else -> {
                add(Path(home, "Android", "Sdk", "platform-tools", executable))
                add(Path("/usr/bin", executable))
            }
        }
    }
}
