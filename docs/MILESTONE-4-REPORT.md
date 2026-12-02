# Milestone 4 Report — Bluetooth Lab (BLE Discovery)

**Status: COMPLETE** — CI run #34 (commit ea084d5) green: 24 unit tests,
desktop compile, Android SDK install, debug APK build all passed.

## What was built

### Shared BLE logic (pure Kotlin, unit-tested)
- `core/ble/BleModels.kt`:
  - `BleDevice` — address identity, advertised name, RSSI, service UUIDs,
    manufacturer-data presence, connectable flag, first/last seen, seen
    count; converts to `ActivityEntry` for the future Activity module.
  - `BleDeviceRegistry` — merges advertisements by address (fresh RSSI,
    name and services win; counts accumulate), sorts strongest-first,
    prunes devices unseen for 30 s, and produces a scan-session entry.
  - `signalLabel()` — Very strong / Strong / Fair / Weak RSSI bands.
  - `BleServiceNames` — resolves Bluetooth SIG 16-bit service UUIDs from
    full base-UUID strings (Heart Rate, Battery, Device Information,
    HID, etc.). Unknown UUIDs are shown raw — never given invented names.
  - `BleUiState` — Unavailable / RadioOff / PermissionRequired /
    PermissionDenied / ScanFailed / Active(scanning).

### Bluetooth Lab screen (shared Compose UI)
- `core/ui/BluetoothLabScreen.kt` — BLE state chip and probe detail,
  plain-language state panels, a real permission-request button,
  Start/Stop scan controls, and one card per discovered device (name,
  address, RSSI + signal label, seen count, connectable flag, advertised
  services by name, manufacturer-data note). Renders only scanner data.
- `CyberLabApp` routes `bluetooth` to this screen and accepts the BLE
  state, device list, and three action callbacks from the platform.

### Android scanner (platform code)
- `AndroidBleController` — `BluetoothLeScanner` in low-latency mode;
  every `ScanResult` feeds the shared registry (advertised name from the
  scan record, so no `BLUETOOTH_CONNECT` is needed for discovery).
  System scan-failure codes are mapped to plain-language messages.
  Scanning stops when the app pauses.
- **Discovery only, enforced by construction:** the controller contains
  no connect, pairing, or GATT calls. Connections to user-chosen devices
  remain a deliberate future step.
- Permission flow in `MainActivity` via the Activity Result API:
  Android 12+ requests `BLUETOOTH_SCAN`; Android 11 and below requests
  `ACCESS_FINE_LOCATION` (required by those versions for BLE results).
- Manifest refinements: `BLUETOOTH_SCAN` now carries
  `usesPermissionFlags="neverForLocation"` (scan results are never used
  to derive location), and `ACCESS_FINE_LOCATION` is capped at
  `maxSdkVersion 30`.

## Verification
- Local: shared module, desktop app, and all Android sources (probe, NFC
  controller, BLE controller) compiled — Android code against the real
  Android 35 `android.jar`; **24/24 unit tests pass** (6 new: signal
  bands, service-name resolution incl. the unknown-UUID rule, registry
  merge, strongest-first sort, 30 s pruning, session entries).
- CI run #34: full Gradle pipeline SUCCESS, including the APK build with
  the permission launcher wired into `MainActivity`.
- **Not yet done (stated plainly):** no real BLE scan has been run. The
  scanner is compiled and reviewed, not device-tested — the first
  physical check happens when the APK is on the CAMON 30 with Bluetooth
  devices nearby.

## Files
Added: `core/ble/BleModels.kt`, `core/ui/BluetoothLabScreen.kt`,
`core/BleRegistryTest.kt`, `AndroidBleController.kt`.
Modified: `core/ui/CyberLabApp.kt`, `MainActivity.kt`,
`AndroidManifest.xml`.

## Next
Milestone 5 (proposed): **WiFi & Network Lab** — local diagnostics only:
connection details (IP, gateway, DNS, link speed via ConnectivityManager),
gateway reachability (ping), and DNS resolution checks. No port scanning,
no probing of other people's devices. (Infrared Lab remains the
alternative.)
