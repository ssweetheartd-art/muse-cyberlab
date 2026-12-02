# Milestone 5 Report — WiFi & Network Lab (Local Diagnostics)

**Status: COMPLETE** — CI run #41 (commit e9a1fa7) green: 28 unit tests,
desktop compile, Android SDK install, debug APK build all passed.

## What was built

### Shared network models (pure Kotlin, unit-tested)
- `core/net/NetModels.kt` — `NetworkInfo` (transport label, IP
  addresses, gateway, DNS servers, WiFi SSID/link speed/RSSI, validated
  and metered flags; converts to `ActivityEntry`), `PingResult`,
  `DnsResult`, plain-language verdict builders (`describePing`,
  `describeDns`), `cleanSsid` (Android's quoted / "<unknown ssid>"
  handling), and the `NetUiState` model.

### WiFi & Network Lab screen (shared Compose UI)
- `core/ui/NetworkLabScreen.kt` — WiFi capability chip, a connection
  card showing only values the system actually reported, a Run checks
  button with a plain statement of exactly what the checks contact, and
  result cards for the gateway ping and DNS resolution.
- `CyberLabApp` routes `network` to this screen with the live state,
  check results, and run callback supplied by the platform.

### Android controller (platform code)
- `AndroidNetworkController` — reads the active network via
  `ConnectivityManager`: transports and capabilities (validated,
  metered) and `LinkProperties` (link addresses, default-route gateway,
  DNS servers); WiFi details via `WifiManager` when on WiFi. A default
  network callback refreshes the screen when the connection changes.
- Checks run on a background thread: one `InetAddress.isReachable`
  against the device's **own gateway** (2 s timeout), and one
  `getAllByName("dns.google")` through the configured DNS, both timed.
- **Local by construction:** no scanning, no port probing, no contact
  with any other host — the only addresses touched are the gateway the
  system itself assigned and the DNS lookup above.

## Verification
- Local: shared module, desktop app, and all Android sources compiled
  (Android code against the real Android 35 `android.jar`);
  **28/28 unit tests pass** (4 new: SSID cleaning, ping verdicts, DNS
  verdicts, activity-entry building).
- CI run #41: full Gradle pipeline SUCCESS, including the APK build.
- **Not yet done (stated plainly):** the lab has not run on a real
  network from the CAMON 30. Values, the gateway ping, and the DNS check
  are compiled and logic-tested, not device-tested.

## Files
Added: `core/net/NetModels.kt`, `core/ui/NetworkLabScreen.kt`,
`core/NetworkModelsTest.kt`, `AndroidNetworkController.kt`.
Modified: `core/ui/CyberLabApp.kt`, `MainActivity.kt`.

## Next
Milestone 6 (proposed): **Infrared Lab** — finally answers the CAMON 30
IR question in action. Pure-logic infrared protocol encoders (NEC and
friends: address/command → mark/space timing patterns, fully tested);
on a phone with a real emitter, a working transmitter for a standard
test pattern via `ConsumerIrManager`; on hardware without one, the
encodings are visualised as clearly-labelled simulation — never
presented as transmission. (USB Lab is the alternative.)
