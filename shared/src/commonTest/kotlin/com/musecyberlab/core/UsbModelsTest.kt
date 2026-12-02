package com.musecyberlab.core

import com.musecyberlab.core.usb.UsbDeviceInfo
import com.musecyberlab.core.usb.UsbInterfaceInfo
import com.musecyberlab.core.usb.UsbVendorNames
import com.musecyberlab.core.usb.formatUsbId
import com.musecyberlab.core.usb.usbClassName
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UsbModelsTest {

    @Test
    fun idFormattingIsPaddedUppercaseHex() {
        assertEquals("0x1A86", formatUsbId(0x1A86))
        assertEquals("0x0403", formatUsbId(0x403))
        assertEquals("0x0000", formatUsbId(0))
        assertEquals("0xFFFF", formatUsbId(0xFFFF))
    }

    @Test
    fun classNamesCoverKnownAndUnknown() {
        assertEquals("Mass Storage", usbClassName(0x08))
        assertEquals("Human Interface Device (HID)", usbClassName(0x03))
        assertEquals("Vendor Specific", usbClassName(0xFF))
        assertEquals("Defined at interface level", usbClassName(0x00))
        assertTrue(usbClassName(0x42).startsWith("Unknown class"))
    }

    @Test
    fun vendorNamesIncludeDevBoardChips() {
        assertEquals("Espressif", UsbVendorNames.nameFor(0x303A))
        assertEquals("Silicon Labs (CP210x)", UsbVendorNames.nameFor(0x10C4))
        assertEquals("QinHeng (CH340)", UsbVendorNames.nameFor(0x1A86))
        assertEquals("FTDI", UsbVendorNames.nameFor(0x0403))
        assertNull(UsbVendorNames.nameFor(0x7777))
    }

    @Test
    fun effectiveClassFallsBackToInterface() {
        val composite = UsbDeviceInfo(
            deviceName = "/dev/bus/usb/001/002",
            vendorId = 0x046D,
            productId = 0xC52B,
            deviceClass = 0,
            deviceSubclass = 0,
            deviceProtocol = 0,
            productName = "USB Receiver",
            interfaces = listOf(
                UsbInterfaceInfo(0, 0x03, 1, 1, 1),
                UsbInterfaceInfo(1, 0x03, 1, 2, 1)
            )
        )
        assertEquals(0x03, composite.effectiveClass)
        assertEquals("USB Receiver", composite.displayName)

        val storage = composite.copy(deviceClass = 0x08, interfaces = emptyList())
        assertEquals(0x08, storage.effectiveClass)
    }

    @Test
    fun activityEntrySummarisesDevice() {
        val device = UsbDeviceInfo(
            deviceName = "/dev/bus/usb/001/003",
            vendorId = 0x303A,
            productId = 0x1001,
            deviceClass = 0x02,
            deviceSubclass = 0,
            deviceProtocol = 0,
            productName = "ESP32-S3",
            interfaces = listOf(UsbInterfaceInfo(0, 0x02, 2, 0, 1))
        )
        val entry = device.toActivityEntry(5L, 99L)
        assertEquals("usb", entry.moduleId)
        assertTrue(entry.detail.contains("0x303A"))
        assertTrue(entry.detail.contains("Communications"))
    }
}
