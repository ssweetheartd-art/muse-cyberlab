# Milestone 8 Report — Activity & Storage (SQLDelight)

**Status: COMPLETE** — CI run #76 (commit b775fc9) green on the first
attempt: SQLDelight code generation, 42 unit tests, desktop compile,
Android SDK install, debug APK build all passed.

## What was built

### Persistence (SQLDelight 2.0.2 + SQLite)
- `shared/src/commonMain/sqldelight/com/musecyberlab/db/Activity.sq` —
  one `activity` table (id, timestamp, module, title, detail, simulated
  flag) with insert / select-all / select-by-module / count / delete-all
  queries. The database assigns ids; nothing is faked client-side.
- `core/data/ActivityRepository.kt` — the single app-wide log:
  record, read all, read by module, count, clear; generated rows are
  mapped to the shared `ActivityEntry` model, with the simulated flag
  preserved exactly.
- Drivers per platform behind a `DatabaseDriverFactory`:
  Android = `AndroidSqliteDriver` (real on-device file `cyberlab.db`);
  Desktop = `JdbcSqliteDriver` on `~/.musecyberlab/cyberlab.db`, with
  first-run schema creation detected via `sqlite_master` rather than
  assumed.

### Recording wired into every lab
Each Android controller now takes an activity sink provided by
`MainActivity` (which owns the repository and the screen state):
- **NFC** — every tag read is recorded.
- **Bluetooth** — a scan session with results is recorded when it stops.
- **Network** — each diagnostics run (connection snapshot + checks) is
  recorded once, not on every refresh.
- **Infrared** — every send result is recorded, transmitted, simulated
  and failed alike, with the simulated flag set correctly.
- **USB** — device attachments and permission grant/deny outcomes are
  recorded.
The desktop build creates its repository too and shows stored history.

### Activity & Reports screen (shared Compose UI)
- `core/ui/ActivityScreen.kt` — newest-first history read from SQLite,
  REAL / SIMULATED badge on every entry, module name and formatted
  local timestamp, filter chips (All + whichever modules have entries),
  a clear-history action, and honest empty states. Filter logic is a
  pure function with its own unit tests (`ActivityFilter.kt`).

## Verification
- Local: **42/42 unit tests pass**; all modules compile. Because Gradle
  cannot run in this sandbox, the data layer was additionally verified
  functionally: the repository and desktop driver factory were compiled
  against a faithful local stub of the SQLDelight-generated API and run
  against a real SQLite database through the real JDBC driver —
  recording, ordering, simulated-flag mapping, DB-assigned ids, module
  filtering, persistence across instances (existing-schema detection),
  and clearing all passed. The API signatures used were confirmed
  against the published SQLDelight 2.0.2 runtime itself.
- CI run #76: full Gradle pipeline SUCCESS, including real SQLDelight
  code generation and the APK build.
- **Not yet done (stated plainly):** persistence on the physical CAMON
  30 is compiled and logic-tested, not device-tested — like every
  milestone so far, an on-device run remains the outstanding check.

## Files
Added: `Activity.sq`, `core/data/ActivityRepository.kt`,
`core/data/ActivityFilter.kt`, `core/data/TimeFormat.kt`,
`core/data/PlatformDatabase.kt` (androidMain + desktopMain),
`core/ui/ActivityScreen.kt`, `core/ActivityFilterTest.kt`.
Modified: version catalog, root + shared build files,
`core/ui/CyberLabApp.kt`, `MainActivity.kt`, all five Android lab
controllers, desktop `Main.kt`.

## Next
Milestone 9 (proposed): **RFID Lab** — the educational/virtual lab from
the brief: card technology explorer (125 kHz vs 13.56 MHz families,
UID structure, MIFARE memory maps as diagrams and data), fully and
honestly labelled SIMULATED, building on the real NFC Lab rather than
imitating it. (Terminal + File Manager — the safe local-diagnostics
pair — is the alternative.) After that, one module remains from the
original eleven before the on-device testing pass.
