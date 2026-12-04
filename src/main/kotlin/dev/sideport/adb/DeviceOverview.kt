package dev.sideport.adb

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

enum class BatteryStatus(val label: String) {
    Unknown("Unknown"),
    Charging("Charging"),
    Discharging("On battery"),
    NotCharging("Not charging"),
    Full("Full");

    companion object {
        fun of(code: Int?): BatteryStatus = when (code) {
            2 -> Charging
            3 -> Discharging
            4 -> NotCharging
            5 -> Full
            else -> Unknown
        }
    }
}

enum class PowerSource(val label: String) {
    Ac("AC"),
    Usb("USB"),
    Wireless("wireless charger"),
    Dock("dock"),
}

data class BatteryInfo(
    val level: Int,
    val status: BatteryStatus,
    val source: PowerSource?,
    val temperature: Double?,
)

data class StorageInfo(val totalBytes: Long, val usedBytes: Long, val availableBytes: Long) {
    val usedFraction: Float get() = if (totalBytes > 0) usedBytes.toFloat() / totalBytes else 0f
}

data class MemoryInfo(val totalBytes: Long, val availableBytes: Long) {
    val usedBytes: Long get() = totalBytes - availableBytes
    val usedFraction: Float get() = if (totalBytes > 0) usedBytes.toFloat() / totalBytes else 0f
}

data class DisplayInfo(val width: Int, val height: Int, val density: Int?)

data class DeviceOverview(
    val properties: Map<String, String>,
    val battery: BatteryInfo?,
    val storage: StorageInfo?,
    val memory: MemoryInfo?,
    val display: DisplayInfo?,
    val wifiAddress: String?,
    val uptime: Duration?,
    val kernel: String?,
    val packageCount: Int?,
) {
    fun prop(key: String): String? = properties[key]?.takeIf { it.isNotBlank() }

    val manufacturer: String? get() = prop("ro.product.manufacturer")
    val model: String? get() = prop("ro.product.model")
    val brand: String? get() = prop("ro.product.brand")
    val codename: String? get() = prop("ro.product.device")
    val androidVersion: String? get() = prop("ro.build.version.release")
    val sdk: String? get() = prop("ro.build.version.sdk")
    val buildId: String? get() = prop("ro.build.id")
    val buildType: String? get() = prop("ro.build.type")
    val securityPatch: String? get() = prop("ro.build.version.security_patch")
    val abi: String? get() = prop("ro.product.cpu.abi")
    val encryption: String? get() = prop("ro.crypto.type")
    val layoutBounds: Boolean get() = prop("debug.layout") == "true"

    val bootloaderLocked: Boolean?
        get() = when (prop("ro.boot.flash.locked")) {
            "1" -> true
            "0" -> false
            else -> when (prop("ro.boot.verifiedbootstate")) {
                "green" -> true
                "orange" -> false
                else -> null
            }
        }
}

object OverviewLoader {

    private const val MARKER = "@@sideport:"

    private val sections = linkedMapOf(
        "props" to "getprop",
        "battery" to "dumpsys battery",
        "storage" to "df -k /data",
        "memory" to "cat /proc/meminfo",
        "uptime" to "cat /proc/uptime",
        "display" to "wm size; wm density",
        "network" to "ip -f inet addr show wlan0",
        "kernel" to "uname -r",
        "packages" to "pm list packages | wc -l",
    )

    private val script = sections.entries.joinToString("; ") { (key, command) ->
        "echo '$MARKER$key'; { $command; } 2>/dev/null"
    }

    suspend fun load(adb: AdbClient, serial: String): DeviceOverview =
        parse(adb.shell(serial, script, timeout = 30.seconds))

    fun parse(output: String): DeviceOverview {
        val parts = split(output)
        fun part(key: String) = parts[key].orEmpty()

        return DeviceOverview(
            properties = OverviewParsers.properties(part("props")),
            battery = OverviewParsers.battery(part("battery")),
            storage = OverviewParsers.storage(part("storage")),
            memory = OverviewParsers.memory(part("memory")),
            display = OverviewParsers.display(part("display")),
            wifiAddress = OverviewParsers.ipv4(part("network")),
            uptime = OverviewParsers.uptime(part("uptime")),
            kernel = part("kernel").trim().ifEmpty { null },
            packageCount = part("packages").trim().toIntOrNull(),
        )
    }

    fun split(output: String): Map<String, String> {
        val parts = linkedMapOf<String, StringBuilder>()
        var current: StringBuilder? = null
        output.lineSequence().map { it.trimEnd('\r') }.forEach { line ->
            if (line.startsWith(MARKER)) {
                current = StringBuilder().also { parts[line.removePrefix(MARKER).trim()] = it }
            } else {
                current?.appendLine(line)
            }
        }
        return parts.mapValues { it.value.toString() }
    }
}

object OverviewParsers {

    private val propLine = Regex("""^\[(.+?)]: \[(.*)]$""")
    private val whitespace = Regex("\\s+")
    private val physicalSize = Regex("""Physical size: (\d+)x(\d+)""")
    private val physicalDensity = Regex("""Physical density: (\d+)""")
    private val inet = Regex("""inet (\d{1,3}(?:\.\d{1,3}){3})""")

    fun properties(text: String): Map<String, String> = text.lineSequence()
        .mapNotNull { propLine.matchEntire(it.trim()) }
        .associate { it.groupValues[1] to it.groupValues[2] }

    fun battery(text: String): BatteryInfo? {
        val values = keyValues(text)
        val level = values["level"]?.toIntOrNull() ?: return null
        val scale = values["scale"]?.toIntOrNull()?.takeIf { it > 0 } ?: 100
        val source = when {
            values["AC powered"] == "true" -> PowerSource.Ac
            values["USB powered"] == "true" -> PowerSource.Usb
            values["Wireless powered"] == "true" -> PowerSource.Wireless
            values["Dock powered"] == "true" -> PowerSource.Dock
            else -> null
        }
        return BatteryInfo(
            level = (level * 100 / scale).coerceIn(0, 100),
            status = BatteryStatus.of(values["status"]?.toIntOrNull()),
            source = source,
            temperature = values["temperature"]?.toIntOrNull()?.let { it / 10.0 },
        )
    }

    fun storage(text: String): StorageInfo? {
        val rows = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (rows.size < 2) return null
        val numbers = rows.drop(1).joinToString(" ").split(whitespace).mapNotNull { it.toLongOrNull() }
        if (numbers.size < 3) return null
        val (total, used, available) = numbers
        return StorageInfo(total * 1024, used * 1024, available * 1024)
    }

    fun memory(text: String): MemoryInfo? {
        val values = keyValues(text).mapValues { it.value.substringBefore(' ').toLongOrNull() }
        val total = values["MemTotal"] ?: return null
        val available = values["MemAvailable"] ?: values["MemFree"] ?: return null
        return MemoryInfo(total * 1024, available * 1024)
    }

    fun display(text: String): DisplayInfo? {
        val size = physicalSize.find(text) ?: return null
        return DisplayInfo(
            width = size.groupValues[1].toInt(),
            height = size.groupValues[2].toInt(),
            density = physicalDensity.find(text)?.groupValues?.get(1)?.toIntOrNull(),
        )
    }

    fun uptime(text: String): Duration? = text.trim().substringBefore(' ').toDoubleOrNull()?.seconds

    fun ipv4(text: String): String? = inet.find(text)?.groupValues?.get(1)

    private fun keyValues(text: String): Map<String, String> = text.lineSequence()
        .mapNotNull { line ->
            val separator = line.indexOf(':')
            if (separator > 0) line.substring(0, separator).trim() to line.substring(separator + 1).trim() else null
        }
        .toMap()
}
