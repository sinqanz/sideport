package dev.sideport.adb

import java.nio.file.Path
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

enum class RebootTarget(val argument: String?, val label: String) {
    System(null, "system"),
    Recovery("recovery", "recovery"),
    Bootloader("bootloader", "bootloader"),
}

suspend fun AdbClient.screenshot(serial: String): ByteArray {
    val result = run(listOf("-s", serial, "exec-out", "screencap", "-p"), timeout = 30.seconds)
    if (!result.isSuccess || result.output.isEmpty()) {
        throw AdbException(result.message().ifEmpty { "The device did not return a screenshot" })
    }
    return result.output
}

suspend fun AdbClient.install(serial: String, apk: Path) {
    val result = run(listOf("-s", serial, "install", "-r", apk.toString()), timeout = 5.minutes)
    val log = result.text + "\n" + result.error
    if (!result.isSuccess || "Success" !in log) {
        val reason = log.lines().firstOrNull { "Failure" in it }?.trim()
            ?: result.message().ifEmpty { "Installation failed" }
        throw AdbException(reason)
    }
}

suspend fun AdbClient.reboot(serial: String, target: RebootTarget) {
    val result = run(listOfNotNull("-s", serial, "reboot", target.argument), timeout = 30.seconds)
    if (!result.isSuccess) throw AdbException(result.message().ifEmpty { "Reboot failed" })
}

suspend fun AdbClient.setLayoutBounds(serial: String, enabled: Boolean) {
    shell(serial, "setprop debug.layout $enabled; service call activity 1599295570 > /dev/null")
}

suspend fun AdbClient.openDeveloperOptions(serial: String) {
    shell(serial, "am start -a android.settings.APPLICATION_DEVELOPMENT_SETTINGS")
}
