# Milestone 7 Report — USB Lab (Enumeration + Permission Handshake)

**Status: COMPLETE** — CI run #56 (commit 343928a) green: 40 unit tests,
desktop compile, Android SDK install, debug APK build all passed.

## What was built

### Shared USB models (pure Kotlin, unit-tested)
- `core/usb/UsbModels.kt` — `UsbDeviceInfo` / `UsbInterfaceInfo`
  (descriptors as reported; withheld fields stay null), `displayName`
  fallback chain, `effectiveClass` (device class, falling back to the
  first interface for composite devices), `formatUsbId` (padded
  uppercase hex), `usbClassName` (USB-IF class table; unknown codes are
  labelled "Unknown class", never invented), `UsbVendorNames` (a small
  set of well-known vendor IDs including the serial-bridge chips on
  ESP32/Arduino boards: Espressif, Silicon Labs CP210x, QinHeng CH340,
  FTDI), and `ActivityEntry` conversion.

### USB Lab screen (shared Compose UI)
- `core/ui/UsbLabScreen.kt` — USB host capability chip, honest
  unsupported panel when the phone lacks host mode, refresh control,
  an empty state that explains OTG and names what dev boards look like,
  and one card per device: names, VID/PID with vendor, maker, class,
  serial when available, every interface with its class and endpoint
  count, and the permission state with a Request button when needed.
  Handshake results are reported on screen, granted or denied.

### Android controller (platform code)
- `AndroidUsbController` — enumerates `UsbManager.deviceList`, maps
  descriptors defensively (serial/manufacturer strings can throw
  `SecurityException` without permission — caught, left null), refreshes
  live on attach/detach broadcasts, and runs the permission handshake
  with a `FLAG_MUTABLE` PendingIntent (required on Android 12+).
  The receiver is unregistered in `MainActivity.onDestroy`.
- **Enumeration only, by construction:** the controller never opens a
  `UsbDeviceConnection` and transfers nothing. Permission granted means
  "may open later" — a later milestone decides what opening is for.

## Verification
- Local: shared module, desktop app, and all Android sources compiled
  (Android 35 `android.jar`); **40/40 unit tests pass** (5 new: ID
  formatting, class names incl. unknown, vendor names incl. dev-board
  chips, composite-class fallback, activity entries).
- CI run #56: full Gradle pipeline SUCCESS, including the APK build.
- **Not yet done (stated plainly):** no physical USB device has been
  enumerated. Host support, enumeration, and the handshake are compiled
  and reviewed, not device-tested — the CAMON 30 + an OTG adapter and
  any USB device will settle it.

## Files
Added: `core/usb/UsbModels.kt`, `core/ui/UsbLabScreen.kt`,
`core/UsbModelsTest.kt`, `AndroidUsbController.kt`.
Modified: `core/ui/CyberLabApp.kt`, `MainActivity.kt`.

## Next
Milestone 8 (proposed): **Activity & Storage** — SQLite (SQLDelight)
persistence for the whole app. Every lab already produces
`ActivityEntry` records (NFC scans, BLE sessions, network snapshots, IR
sends, USB devices); this milestone stores them for real, wires each
Android controller to record into one app-wide log, and builds the
Activity & Reports screen (history with module filter, REAL/SIMULATED
badges, clear history). It completes the data spine the brief asked
for. (RFID Lab — virtual/educational — is the alternative.)
