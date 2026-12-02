# Milestone 9 Report — RFID Lab (Educational)

**Status: COMPLETE** — CI run #83 (commit 9fae516) green: 48 unit tests,
desktop compile, Android SDK install, debug APK build all passed.

## What was built

A purely shared module — identical on Android and desktop, SIMULATED by
design and labelled so everywhere, because a phone has no 125 kHz or
UHF radio and this lab teaches rather than pretends to scan.

### Knowledge base (`core/rfid/RfidModels.kt`)
- **Five card families** — LF 125 kHz prox, HF 14443A, HF 14443B,
  HF 15693 vicinity, UHF EPC Gen2 — each with frequency, standards,
  range, an honest `phoneCanRead` verdict, and a note that explains the
  security reality (e.g. LF cards broadcast a fixed ID with no crypto).
- **MIFARE Classic 1K layout model** — 16 sectors × 4 blocks × 16 bytes;
  trailer/manufacturer detection, sector math, per-block role text, and
  the real data capacity (752 of 1024 bytes).
- **UID analyser** — parses hex input (spaces/colons allowed), accepts
  only true UID sizes (4/7/10 bytes), classifies the size, notes the
  NXP manufacturer byte, and for 4-byte UIDs computes the genuine BCC
  checksum (XOR of the UID bytes) the manufacturer block should carry.
  Invalid input is rejected, never analysed into fiction.
- **Four lessons** — UID ≠ authentication, the fall of Crypto1, access
  bits as a sector's rulebook, and frequency physics.

### Screen (`core/ui/RfidLabScreen.kt`)
Family cards, the working UID analyser (results logged to Activity as
SIMULATED with the explicit note "no card was read"), a tap-to-explore
sector map for the Classic 1K with a standing reminder that it shows
the chip's published layout — not a card read — and the lessons.

## Verification
- Local: **48/48 unit tests pass** (6 new: layout math, BCC against a
  hand-computed vector, 7/10-byte parsing, rejection of bad input,
  family honesty flags, simulated activity entries); all modules
  compile, Android controllers and desktop app included.
- CI run #83: full Gradle pipeline SUCCESS, APK built.
- Toolchain note: a VM replacement wiped the /tmp build caches again;
  they now live durably under `~/workspace/tools/caches/`.

## Files
Added: `core/rfid/RfidModels.kt`, `core/ui/RfidLabScreen.kt`,
`core/RfidModelsTest.kt`.
Modified: `core/ui/CyberLabApp.kt`, `MainActivity.kt`, desktop `Main.kt`.

## Next
Milestone 10 (proposed): **Terminal & File Manager** — the two real
software modules left in the brief. Terminal: a safe command
interpreter over the app's own data (`help`, `capabilities`,
`activity`, `device`, `clear`) — diagnostics only, no device shell.
File Manager: browse the app's storage, view the database file and
exports, and export the activity log as a shareable report file.
(Sub-GHz Lab — educational/simulated — is the alternative; GPIO Lab
after it would complete all eleven modules.)
