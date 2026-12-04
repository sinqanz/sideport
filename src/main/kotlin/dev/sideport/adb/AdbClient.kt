package dev.sideport.adb

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class CommandResult(
    val exitCode: Int,
    val output: ByteArray,
    val error: String,
    val timedOut: Boolean,
) {
    val text: String get() = output.decodeToString()
    val isSuccess: Boolean get() = exitCode == 0 && !timedOut

    fun message(): String = error.trim().ifEmpty { text.trim() }.lines().lastOrNull { it.isNotBlank() }.orEmpty()
}

class AdbException(message: String) : Exception(message)

class AdbClient(val executable: Path) {

    suspend fun run(vararg args: String, timeout: Duration = 20.seconds): CommandResult =
        run(args.toList(), timeout)

    suspend fun run(args: List<String>, timeout: Duration = 20.seconds): CommandResult = withContext(Dispatchers.IO) {
        val process = ProcessBuilder(listOf(executable.toString()) + args).start()
        process.outputStream.close()

        coroutineScope {
            val output = async(Dispatchers.IO) { process.inputStream.use { it.readBytes() } }
            val error = async(Dispatchers.IO) { process.errorStream.use { it.readBytes().decodeToString() } }

            val exited = try {
                runInterruptible { process.waitFor(timeout.inWholeMilliseconds, TimeUnit.MILLISECONDS) }
            } catch (e: CancellationException) {
                process.destroyForcibly()
                throw e
            }
            if (!exited) process.destroyForcibly()

            CommandResult(
                exitCode = if (exited) process.exitValue() else -1,
                output = output.await(),
                error = error.await(),
                timedOut = !exited,
            )
        }
    }

    suspend fun shell(serial: String, command: String, timeout: Duration = 20.seconds): String {
        val result = run(listOf("-s", serial, "shell", command), timeout)
        if (result.timedOut) throw AdbException("Timed out running \"$command\"")
        if (result.exitCode != 0 && result.output.isEmpty()) throw AdbException(result.message())
        return result.text
    }

    suspend fun startServer(): Boolean = run("start-server", timeout = 30.seconds).isSuccess

    suspend fun version(): String? {
        val result = run("version")
        if (!result.isSuccess) return null
        val lines = result.text.lines()
        return lines.firstOrNull { it.startsWith("Version ") }?.removePrefix("Version ")?.substringBefore('-')
            ?: lines.firstOrNull()?.substringAfterLast(' ')
    }

    suspend fun devices(): List<Device> {
        val result = run("devices", "-l")
        if (!result.isSuccess) throw AdbException(result.message().ifEmpty { "adb devices failed" })
        return DeviceListParser.parse(result.text)
    }
}
