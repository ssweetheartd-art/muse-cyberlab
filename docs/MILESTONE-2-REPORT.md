# Milestone 2 Report — Professional Dashboard & Navigation

**Status: COMPLETE** — CI run #18 (commit 962327a) green: shared tests,
desktop compile, Android SDK install, debug APK build all passed.

## What was built

### Navigation (shared, pure logic)
- `core/nav/Navigator.kt` — a UI-free navigation state machine:
  `Destination.Dashboard` / `Destination.Module(id)`, a back stack,
  `openModule()` (unknown ids rejected), `back()`, `home()`. Because it has
  no Compose dependency, the navigation rules are unit-tested directly and
  behave identically on Android and Desktop.

### Dashboard (shared Compose UI)
- `core/ui/CyberLabApp.kt` — app shell owning the Navigator; renders the
  dashboard or the open module.
- Dashboard: brand header, a **Device Capabilities panel** listing every
  probed domain (NFC, Bluetooth, Bluetooth LE, WiFi, USB Host, Infrared)
  with a REAL / SIMULATED / UNAVAILABLE chip and the probe's own detail
  line, a "X of Y hardware domains live" summary, and a two-column grid of
  all 11 laboratory modules with per-module state chips.
- `core/ui/ModuleScreen.kt` — each module's home screen: summary, live
  state chip, probe detail, and a plain statement that the lab itself is
  not built yet. No fake tools anywhere.
- `core/ui/Theme.kt` — the brand theme moved here unchanged from
  Milestone 1; the M1 placeholder screen (`CyberLabHome.kt`) was removed.

### Honest module states (shared logic)
- `core/model/ModuleStatus.kt` — classifies modules as HARDWARE (state
  mirrors the live probe), VIRTUAL (RFID, Sub-GHz, GPIO — always labelled
  SIMULATED), or SOFTWARE (File Manager, Terminal, Activity — no hardware
  chip). Pure functions, unit-tested.

### Real capability probes (platform code)
- **Android** `AndroidCapabilityProbe` — every answer comes from a live
  platform API on the actual device: `NfcAdapter` (present / radio off /
  ready), `BluetoothManager` adapter state, `FEATURE_BLUETOOTH_LE`,
  `FEATURE_WIFI`, `FEATURE_USB_HOST`, and `ConsumerIrManager.hasIrEmitter()`
  for the infrared question. Nothing is inferred from the model name.
- **Desktop** `DesktopCapabilityProbe` — all domains honestly UNAVAILABLE
  with reasons; the JDK has no standard NFC/BLE/IR APIs, and USB probing
  arrives with the USB/HAL milestones.

## Verification
- Local (this workspace): shared module, desktop app and the Android probe
  all compiled with the Kotlin 2.1.0 compiler (the probe against the real
  Android 35 `android.jar`); **10/10 unit tests pass** (4 Milestone 1 +
  6 new: navigation flow, unknown-module rejection, module-kind honesty,
  state mirroring, live-domain counting).
- CI (GitHub Actions, run #18): full Gradle verification — `:shared:desktopTest`,
  `:desktopApp:compileKotlinDesktop`, `:androidApp:assembleDebug` — SUCCESS.
- **Not yet done (stated plainly):** the app has not run on the TECNO
  CAMON 30. The probe code is compiled and reviewed, but physical-device
  behaviour (especially the IR emitter answer) is unverified until the APK
  is installed on the phone.

## Files
Added: `Navigator.kt`, `ModuleStatus.kt`, `CyberLabApp.kt`,
`ModuleScreen.kt`, `Theme.kt`, `NavigationTest.kt`,
`AndroidCapabilityProbe.kt`, `DesktopCapabilityProbe.kt`.
Modified: `MainActivity.kt`, desktop `Main.kt`.
Removed: `CyberLabHome.kt` (Milestone 1 placeholder).

## Next
Milestone 3 (proposed): **NFC Lab** — the first real hardware lab:
reader-mode tag detection, NDEF record parsing, tag details screen,
activity logging — read-only, per the brief's safety rules.
