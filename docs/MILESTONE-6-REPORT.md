# Milestone 6 Report — Infrared Lab

**Status: COMPLETE** — CI run #49 (commit 7f9b1db) green: 35 unit tests,
desktop compile, Android SDK install, debug APK build all passed.

## What was built

### Shared IR encoders (pure Kotlin, heavily tested)
- `core/ir/IrEncoders.kt`:
  - **NEC** (38 kHz): 9 ms/4.5 ms header, address + inverse, command +
    inverse, LSB-first, final mark; plus **extended NEC** (16-bit
    address) and the **repeat frame**.
  - **Samsung** (38 kHz): 4.5 ms/4.5 ms header, address sent twice,
    command + inverse.
  - **RC5** (36 kHz, Philips): true Manchester coding, MSB-first,
    14-bit frames. The leading half-bit is line idle in RC5; as real
    transmitters do, the encoder omits it so patterns start with a mark
    and are directly usable by `ConsumerIrManager` (24,003 µs total).
  - `IrFrame` (protocol, carrier, pattern, description) and
    `IrSendResult` — Transmitted / Simulated / Failed, kept distinct
    all the way into the activity-entry model (`simulated` flag set
    correctly for each).

### Infrared Lab screen (shared Compose UI)
- `core/ui/InfraredLabScreen.kt` — IR capability chip, an emitter
  status banner that states plainly whether transmissions are real or
  this is simulation mode, protocol picker with a one-line education
  note per protocol, address/command steppers (hex), a live frame card
  (exact description, carrier, duration count, total ms — computed from
  the same encoder the transmitter uses), and a Transmit/Simulate
  button whose label follows reality. Results are reported as
  Transmitted / Simulated only / Failed with the reason.

### Android controller (platform code)
- `AndroidIrController` — `ConsumerIrManager.hasIrEmitter()` drives
  the mode; supported carrier ranges are read from the emitter itself
  and checked before every send; `transmit()` exceptions become honest
  Failed results. With no emitter, `transmit()` returns Simulated and
  sends nothing.
- Manifest: `TRANSMIT_IR` permission added (normal permission, no
  runtime prompt).

## Verification
- Local: shared module, desktop app, and all Android sources compiled
  (Android 35 `android.jar`); **35/35 unit tests pass** (7 new: NEC
  structure and exact 67,980 µs timing, NEC/extended/Samsung byte
  round-trips through a test decoder, repeat frame, RC5 constant timing
  and a hand-computed known frame, result labelling).
- CI run #49: full Gradle pipeline SUCCESS, including the APK build.
- **Not yet done (stated plainly):** whether the CAMON 30 has an
  emitter, and whether a transmission actually lands on a real device,
  can only be known on the phone. The probe and this lab are ready to
  answer it the moment the APK is installed.

## Files
Added: `core/ir/IrEncoders.kt`, `core/ui/InfraredLabScreen.kt`,
`core/IrEncoderTest.kt`, `AndroidIrController.kt`.
Modified: `core/ui/CyberLabApp.kt`, `MainActivity.kt`,
`AndroidManifest.xml`.

## Next
Milestone 7 (proposed): **USB Lab** — real USB host enumeration via
UsbManager (vendor/product IDs, device class, interfaces), device
detail, and the Android USB permission handshake for a device the user
chooses. Enumeration and permission only — no data transfers yet.
(Activity & Storage — SQLite persistence for every lab's log — is the
alternative.)
