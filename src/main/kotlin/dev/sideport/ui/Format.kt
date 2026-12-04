package dev.sideport.ui

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration

object Format {

    private val units = listOf("B", "KB", "MB", "GB", "TB")
    private val patchFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    fun bytes(value: Long): String {
        val (amount, unit) = scale(value, value)
        return "$amount $unit"
    }

    fun scale(value: Long, reference: Long): Pair<String, String> {
        var index = 0
        var divisor = 1.0
        while (reference / divisor >= 1000 && index < units.lastIndex) {
            divisor *= 1000
            index++
        }
        val amount = value / divisor
        val text = when {
            index == 0 -> value.toString()
            amount >= 100 -> String.format(Locale.US, "%.0f", amount)
            else -> String.format(Locale.US, "%.1f", amount)
        }
        return text to units[index]
    }

    fun uptime(duration: Duration): String = duration.toComponents { days, hours, minutes, _, _ ->
        when {
            days > 0 -> "$days d $hours h $minutes min"
            hours > 0 -> "$hours h $minutes min"
            else -> "$minutes min"
        }
    }

    fun date(value: String?): String? {
        if (value == null) return null
        return runCatching { LocalDate.parse(value).format(patchFormat) }.getOrDefault(value)
    }

    fun temperature(celsius: Double): String = String.format(Locale.US, "%.1f °C", celsius)
}
