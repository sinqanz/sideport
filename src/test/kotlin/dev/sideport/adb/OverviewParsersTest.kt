package dev.sideport.adb

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class OverviewParsersTest {

    @Test
    fun `reads getprop output`() {
        val props = OverviewParsers.properties(
            """
            [ro.build.version.release]: [16]
            [ro.product.model]: [Pixel 8 Pro]
            [persist.sys.empty]: []
            """.trimIndent(),
        )

        assertEquals("16", props["ro.build.version.release"])
        assertEquals("Pixel 8 Pro", props["ro.product.model"])
        assertEquals("", props["persist.sys.empty"])
    }

    @Test
    fun `reads battery state`() {
        val battery = OverviewParsers.battery(
            """
            Current Battery Service state:
              AC powered: false
              USB powered: true
              Wireless powered: false
              status: 2
              health: 2
              present: true
              level: 82
              scale: 100
              temperature: 314
              technology: Li-ion
            """.trimIndent(),
        )!!

        assertEquals(82, battery.level)
        assertEquals(BatteryStatus.Charging, battery.status)
        assertEquals(PowerSource.Usb, battery.source)
        assertEquals(31.4, battery.temperature)
    }

    @Test
    fun `reads storage when the filesystem name wraps`() {
        val storage = OverviewParsers.storage(
            """
            Filesystem            1K-blocks     Used Available Use% Mounted on
            /dev/block/dm-48
                                  115236864 94082012  21023452  82% /data
            """.trimIndent(),
        )!!

        assertEquals(115236864L * 1024, storage.totalBytes)
        assertEquals(94082012L * 1024, storage.usedBytes)
        assertEquals(21023452L * 1024, storage.availableBytes)
    }

    @Test
    fun `reads memory, display, address and uptime`() {
        val memory = OverviewParsers.memory("MemTotal:       11823456 kB\nMemFree:          412340 kB\nMemAvailable:    4823344 kB\n")!!
        assertEquals(11823456L * 1024, memory.totalBytes)
        assertEquals(4823344L * 1024, memory.availableBytes)

        val display = OverviewParsers.display("Physical size: 1344x2992\nPhysical density: 480\nOverride density: 420\n")!!
        assertEquals(1344, display.width)
        assertEquals(2992, display.height)
        assertEquals(480, display.density)

        val address = OverviewParsers.ipv4(
            "47: wlan0: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500\n" +
                "    inet 192.168.1.37/24 brd 192.168.1.255 scope global wlan0\n",
        )
        assertEquals("192.168.1.37", address)

        assertEquals(4.hours + 18.minutes, OverviewParsers.uptime("15480.00 52011.32\n"))
    }

    @Test
    fun `missing sections stay empty`() {
        assertNull(OverviewParsers.battery(""))
        assertNull(OverviewParsers.storage(""))
        assertNull(OverviewParsers.display("Physical density: 480"))
        assertNull(OverviewParsers.ipv4("Device \"wlan0\" does not exist."))
    }

    @Test
    fun `splits a combined shell response into sections`() {
        val output = "@@sideport:props\n[ro.product.model]: [Pixel 8 Pro]\n@@sideport:uptime\n60.0 120.0\n@@sideport:packages\n214\n"

        val overview = OverviewLoader.parse(output)

        assertEquals("Pixel 8 Pro", overview.model)
        assertEquals(1.minutes, overview.uptime)
        assertEquals(214, overview.packageCount)
        assertNull(overview.battery)
    }
}
