# Milestone 11 Report — Sub-GHz & GPIO Labs

**Status: COMPLETE** — CI run #101 (commit 8a2b387) green: 58 unit
tests, desktop compile, Android SDK install, debug APK build all
passed. **All eleven modules from the original brief are now built.**

## What was built

### Sub-GHz Lab (`core/subghz/SubGhzModels.kt`, `core/ui/SubGhzLabScreen.kt`)
Educational by necessity and by the brief: no phone radio covers
these bands, so nothing is received or transmitted, ever.
- The four working bands (315 / 433.92 / 868 / 915 MHz) with regions,
  typical devices, and field notes — each showing **computed physics**:
  wavelength from c/f and the quarter-wave antenna length (17.3 cm at
  433.92 MHz), calculated in code, not hard-coded.
- Modulations taught plainly: OOK/ASK, FSK/GFSK, LoRa chirp spread
  spectrum.
- Lessons: fixed vs rolling codes (and why replay is both wrong and
  futile against rolling codes), why a phone is deaf here, antenna
  scaling, and regional transmit rules. A "road to real hardware" card
  explains the CC1101 adapter path through the HAL.

### GPIO Lab (`core/gpio/GpioModels.kt`, `core/ui/GpioLabScreen.kt`)
A virtual 8-pin board whose behaviour model is the real one:
- Modes INPUT / INPUT_PULLUP / OUTPUT; outputs drive HIGH/LOW with a
  demo LED; inputs read a user-controlled "wire" (HIGH / LOW /
  disconnected).
- **Floating is modelled, not hidden**: a plain input with nothing
  wired reads FLOATING, a pull-up input reads HIGH until wired LOW —
  exactly the behaviour the lessons explain (floating pins, current
  limits, logic thresholds, and the ESP32 path where this same model
  will drive physical pins through the HAL).
- A per-pin **Blink** simulation (600 ms toggle) for output pins.

## Verification
- Local: **58/58 unit tests pass** (4 new: wavelength/antenna maths,
  output drive + LED, input/pull-up/floating semantics, mode-change
  level preservation); all modules compile.
- CI run #101: full Gradle pipeline SUCCESS, APK built.
- **Not yet done (stated plainly):** the virtual board is a software
  model — no physical GPIO exists yet, and nothing in the app has run
  on the CAMON 30.

## Files
Added: `core/subghz/SubGhzModels.kt`, `core/gpio/GpioModels.kt`,
`core/ui/SubGhzLabScreen.kt`, `core/ui/GpioLabScreen.kt`,
`core/SubGhzAndGpioTest.kt`.
Modified: `core/ui/CyberLabApp.kt`.

## Programme status
All 11 brief modules are real screens: NFC, RFID, Sub-GHz, Infrared,
Bluetooth, WiFi & Network, USB, GPIO, File Manager, Terminal, and
Activity & Reports — with five hardware labs driven by real Android
APIs, a persistent activity log, and honest REAL / SIMULATED /
UNAVAILABLE states throughout. The one verification that remains is
the one no CI can do: **installing the debug APK on the TECNO CAMON 30
and testing each lab against real hardware** (NFC tag, BLE devices,
the IR emitter question, a USB device over OTG, on-device database
persistence). That is the recommended next milestone.
