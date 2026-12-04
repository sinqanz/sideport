package dev.sideport.adb

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeviceListParserTest {

    @Test
    fun `parses usb wifi and emulator devices`() {
        val output = """
            List of devices attached
            R5CT1A2B3C4D           device usb:1-1 product:husky model:Pixel_8_Pro device:husky transport_id:1
            192.168.1.42:5555      device product:tangorpro model:Pixel_Tablet device:tangorpro transport_id:3
            emulator-5554          offline transport_id:2

        """.trimIndent()

        val devices = DeviceListParser.parse(output)

        assertEquals(3, devices.size)
        assertEquals("Pixel 8 Pro", devices[0].name)
        assertEquals(Transport.Usb, devices[0].transport)
        assertEquals(DeviceState.Online, devices[0].state)
        assertEquals("husky", devices[0].codename)
        assertEquals(Transport.Wifi, devices[1].transport)
        assertEquals(Transport.Emulator, devices[2].transport)
        assertEquals(DeviceState.Offline, devices[2].state)
        assertEquals("emulator-5554", devices[2].name)
    }

    @Test
    fun `recognises unauthorized and permission problems`() {
        val output = """
            List of devices attached
            * daemon not running; starting now at tcp:5037
            * daemon started successfully
            0A1B2C3D               unauthorized usb:1-2 transport_id:4
            0E0F1A2B               no permissions (missing udev rules? user is in the plugdev group); see [http://developer.android.com/tools/device.html] usb:1-3
        """.trimIndent()

        val devices = DeviceListParser.parse(output)

        assertEquals(listOf(DeviceState.Unauthorized, DeviceState.NoPermissions), devices.map { it.state })
        assertTrue(devices.none { it.isOnline })
    }

    @Test
    fun `returns nothing for an empty list`() {
        assertTrue(DeviceListParser.parse("List of devices attached\n\n").isEmpty())
    }
}
