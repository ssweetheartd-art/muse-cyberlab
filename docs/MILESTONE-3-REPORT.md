# Milestone 3 Report — NFC Lab (Read-Only)

**Status: COMPLETE** — CI run #26 (commit 22b8994) green: 18 unit tests,
desktop compile, Android SDK install, debug APK build all passed.

## What was built

### Shared NFC logic (pure Kotlin, unit-tested)
- `core/nfc/NdefDecoder.kt` — all NDEF interpretation lives here:
  hex formatting, tag type labels from technology lists, **RTD Text**
  decoding (UTF-8 and UTF-16, with language code), **RTD URI** decoding
  (full NFC Forum prefix table 0x00–0x23), and record classification
  (TEXT / URI / MIME / SMART POSTER / OTHER) into plain-language views.
- `core/nfc/NfcModels.kt` — `NfcTagInfo`, `NdefRecordView`, `NfcScan`
  (with conversion to `ActivityEntry` for the future Activity module),
  the `NfcUiState` state model (Unavailable / RadioOff / Waiting /
  TagFound / ReadError), and `NfcScanLog` (session history, newest first).

### NFC Lab screen (shared Compose UI)
- `core/ui/NfcLabScreen.kt` — live NFC state chip and probe detail,
  distinct plain-language panels for each state, a scan card (tag type,
  UID, technologies, every decoded record), and the session scan list.
  It renders only what the platform reader supplies — no simulated tags.
- `CyberLabApp` routes the `nfc` module to this screen; other modules
  keep their Milestone 2 home screens. Platforms without a reader pass
  the honest `Unavailable` default.

### Android reader (platform code)
- `AndroidNfcController` — `NfcAdapter.enableReaderMode` while the app
  is in the foreground (started in `onResume`, stopped in `onPause`).
  On tag discovery it builds the tag model, reads NDEF via
  `cachedNdefMessage` / a connect-read-close cycle, and hands raw records
  to the shared decoder. Non-NDEF and unformatted tags get honest notes.
- **Read-only, enforced by construction:** the controller calls no write,
  format, or authentication API (`writeNdefMessage`, `format`,
  `authenticate` are never referenced). A tag that would need formatting
  is reported, never formatted.

## Verification
- Local: shared module, desktop app, Android probe and NFC controller all
  compiled (Android code against the real Android 35 `android.jar`);
  **18/18 unit tests pass** (8 new: hex, text UTF-8/UTF-16, malformed
  payloads, URI prefixes, record classification, type labels, scan log).
- CI run #26: full Gradle pipeline SUCCESS, including the APK build with
  the new controller wired into `MainActivity`.
- **Not yet done (stated plainly):** no physical tag has been scanned.
  Reader behaviour on the TECNO CAMON 30 is compiled and reviewed, not
  device-tested; that needs the APK installed on the phone with a real
  tag — a good first check whenever a build is sideloaded.

## Files
Added: `core/nfc/NfcModels.kt`, `core/nfc/NdefDecoder.kt`,
`core/ui/NfcLabScreen.kt`, `core/NfcDecoderTest.kt`,
`AndroidNfcController.kt`.
Modified: `core/ui/CyberLabApp.kt`, `MainActivity.kt`.

## Next
Milestone 4 (proposed): **Bluetooth Lab** — real BLE discovery with
RSSI and advertised services, device detail view, runtime permission
flow, scan logging. (Infrared Lab is the alternative: it would build on
the probe's emitter detection with protocol education and simulation.)
