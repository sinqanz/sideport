package dev.sideport.adb

enum class DeviceState(val label: String) {
    Online("Ready"),
    Offline("Offline"),
    Unauthorized("Unauthorized"),
    NoPermissions("No permission"),
    Recovery("Recovery"),
    Sideload("Sideload"),
    Bootloader("Bootloader"),
    Unknown("Unknown");

    companion object {
        fun of(token: String): DeviceState = when (token) {
            "device" -> Online
            "offline" -> Offline
            "unauthorized" -> Unauthorized
            "recovery" -> Recovery
            "sideload" -> Sideload
            "bootloader" -> Bootloader
            else -> Unknown
        }
    }
}

enum class Transport(val label: String) {
    Usb("USB"),
    Wifi("Wi-Fi"),
    Emulator("Emulator"),
}

data class Device(
    val serial: String,
    val state: DeviceState,
    val model: String? = null,
    val product: String? = null,
    val codename: String? = null,
) {
    val transport: Transport
        get() = when {
            serial.startsWith("emulator-") -> Transport.Emulator
            ':' in serial || "adb-tls-connect" in serial -> Transport.Wifi
            else -> Transport.Usb
        }

    val name: String
        get() = model?.replace('_', ' ') ?: serial

    val isOnline: Boolean
        get() = state == DeviceState.Online
}

object DeviceListParser {

    private val whitespace = Regex("\\s+")

    fun parse(output: String): List<Device> = output.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("List of devices") && !it.startsWith("*") }
        .mapNotNull(::parseLine)
        .toList()

    private fun parseLine(line: String): Device? {
        val tokens = line.split(whitespace)
        if (tokens.size < 2) return null

        val state = if (line.contains("no permissions")) DeviceState.NoPermissions else DeviceState.of(tokens[1])
        val attributes = tokens.drop(2).mapNotNull { token ->
            val separator = token.indexOf(':')
            if (separator > 0) token.substring(0, separator) to token.substring(separator + 1) else null
        }.toMap()

        return Device(
            serial = tokens[0],
            state = state,
            model = attributes["model"],
            product = attributes["product"],
            codename = attributes["device"],
        )
    }
}
