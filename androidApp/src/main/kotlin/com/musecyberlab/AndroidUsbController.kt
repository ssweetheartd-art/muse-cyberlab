package com.musecyberlab

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.usb.UsbDeviceInfo
import com.musecyberlab.core.usb.UsbInterfaceInfo

/**
 * Android USB host controller — enumeration and identification only.
 *
 * Lists attached devices from [UsbManager.deviceList], maps their
 * descriptors into shared models, refreshes live on attach/detach
 * broadcasts, and runs Android's per-device permission handshake when
 * the user asks. It never opens a device connection and never transfers
 * data — that boundary is deliberate for this milestone.
 */
class AndroidUsbController(
    private val context: Context,
    private val onActivity: (ActivityEntry) -> Unit = {}
) {

    private val manager: UsbManager? =
        context.getSystemService(Context.USB_SERVICE) as? UsbManager

    val hostSupported: Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)

    val devices = mutableStateListOf<UsbDeviceInfo>()

    var permissionEvent by mutableStateOf<String?>(null)
        private set

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
            when (intent.action) {
                ACTION_USB_PERMISSION -> {
                    val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                    val device: UsbDevice? = intent.usbDeviceExtra()
                    val name = device?.productName ?: device?.deviceName ?: "the device"
                    permissionEvent = if (granted) {
                        "Permission granted for $name."
                    } else {
                        "Permission denied for $name — the device stays closed to this app."
                    }
                    onActivity(
                        ActivityEntry(
                            id = 0L,
                            timestampMillis = System.currentTimeMillis(),
                            moduleId = "usb",
                            title = if (granted) "USB permission granted" else "USB permission denied",
                            detail = name
                        )
                    )
                    refresh()
                }
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    intent.usbDeviceExtra()?.let { device ->
                        val usb = manager
                        onActivity(
                            mapDevice(device, usb?.hasPermission(device) ?: false)
                                .toActivityEntry(0L, System.currentTimeMillis())
                        )
                    }
                    refresh()
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> refresh()
            }
        }
    }

    init {
        val filter = IntentFilter().apply {
            addAction(ACTION_USB_PERMISSION)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        refresh()
    }

    fun close() {
        try {
            context.unregisterReceiver(receiver)
        } catch (e: Exception) {
            // Already unregistered.
        }
    }

    fun refresh() {
        val usb = manager ?: return
        val mapped = usb.deviceList.values
            .map { mapDevice(it, usb.hasPermission(it)) }
            .sortedBy { it.displayName }
        devices.clear()
        devices.addAll(mapped)
    }

    fun requestPermission(deviceName: String) {
        val usb = manager ?: return
        val device = usb.deviceList[deviceName] ?: run {
            permissionEvent = "That device is no longer attached."
            refresh()
            return
        }
        val intent = Intent(ACTION_USB_PERMISSION).apply {
            setPackage(context.packageName)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        val pending = PendingIntent.getBroadcast(context, 0, intent, flags)
        usb.requestPermission(device, pending)
    }

    private fun mapDevice(device: UsbDevice, hasPermission: Boolean): UsbDeviceInfo {
        val interfaces = (0 until device.interfaceCount).map { i ->
            val iface = device.getInterface(i)
            UsbInterfaceInfo(
                id = iface.id,
                interfaceClass = iface.interfaceClass,
                interfaceSubclass = iface.interfaceSubclass,
                interfaceProtocol = iface.interfaceProtocol,
                endpointCount = iface.endpointCount,
                name = try {
                    iface.name
                } catch (e: Exception) {
                    null
                }
            )
        }
        return UsbDeviceInfo(
            deviceName = device.deviceName,
            vendorId = device.vendorId,
            productId = device.productId,
            deviceClass = device.deviceClass,
            deviceSubclass = device.deviceSubclass,
            deviceProtocol = device.deviceProtocol,
            manufacturerName = safeString { device.manufacturerName },
            productName = safeString { device.productName },
            serialNumber = safeString { device.serialNumber },
            interfaces = interfaces,
            hasPermission = hasPermission
        )
    }

    /** Descriptor strings can throw SecurityException without permission. */
    private fun safeString(block: () -> String?): String? = try {
        block()
    } catch (e: Exception) {
        null
    }

    @Suppress("DEPRECATION")
    private fun Intent.usbDeviceExtra(): UsbDevice? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
        } else {
            getParcelableExtra(UsbManager.EXTRA_DEVICE) as? UsbDevice
        }

    companion object {
        const val ACTION_USB_PERMISSION = "com.musecyberlab.USB_PERMISSION"
    }
}
