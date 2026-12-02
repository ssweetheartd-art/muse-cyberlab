# Milestone 10 Report — Terminal & File Manager

**Status: COMPLETE** — CI run #94 (commit 423213f) green: 54 unit tests,
desktop compile, Android SDK install, debug APK build all passed.

## What was built

### Terminal (`core/term/TerminalEngine.kt`, `core/ui/TerminalScreen.kt`)
A safe command interpreter over the app's own data — deliberately not a
shell. It recognises a fixed command set and nothing else:
- `help`, `capabilities` (the live probe, as text), `modules`,
  `activity [n]` (flagged REAL/SIMULATED), `device` (platform facts:
  on Android — manufacturer, model, device, Android version, API
  level; on desktop — OS and Java), `about`, `clear`.
- Unknown input is refused with a pointer to `help`. The opening
  banner states plainly that this is not a device shell and that
  commands only read the app's own data. The engine is pure and fully
  unit-tested; it executes nothing.

### File Manager (`core/files/FileModels.kt`, `core/ui/FileManagerScreen.kt`)
Scoped strictly to the app's own storage, by design:
- Android controller lists the app's internal files directory and its
  databases directory (where `cyberlab.db` lives); desktop lists
  `~/.musecyberlab`. Real sizes (recursive for folders) and timestamps.
  No storage permission is requested and shared storage is never
  touched — the screen says so.
- **Export activity report**: the shared, unit-tested report builder
  renders the full activity log (counts of real vs simulated entries,
  per-entry flags, the honesty footer) and the platform controller
  writes it to `exports/activity-report.txt`.

## Verification
- Local: **54/54 unit tests pass** (6 new: terminal help/capabilities/
  activity/device/unknown behaviour, size formatting, report builder
  counts and labels); all modules compile, Android controllers and
  desktop app included.
- CI run #94: full Gradle pipeline SUCCESS, APK built.
- **Not yet done (stated plainly):** the file listing and export are
  compiled and logic-tested, not yet exercised on the physical device.

## Files
Added: `core/term/TerminalEngine.kt`, `core/files/FileModels.kt`,
`core/ui/TerminalScreen.kt`, `core/ui/FileManagerScreen.kt`,
`core/TerminalAndFilesTest.kt`, `AndroidFileController.kt`,
`DesktopFileController.kt`.
Modified: `core/ui/CyberLabApp.kt`, `MainActivity.kt`, desktop `Main.kt`.

## Next
Milestone 11 (proposed): **Sub-GHz & GPIO Labs** — the final two
modules from the brief, both educational/simulated by necessity:
Sub-GHz (the 433/868/915 MHz bands, common protocols, why a phone can
neither receive nor transmit them, and what a CC1101-class adapter
would add via the HAL) and GPIO (a virtual pin-board: pin states,
HIGH/LOW, pull-ups, a blinking-LED simulation, honestly labelled, as
the software half of the future ESP32 path). Completing M11 makes all
eleven modules real screens — after which the remaining milestone is
the one that matters most: installing the APK on the CAMON 30 and
testing every lab against real hardware.
