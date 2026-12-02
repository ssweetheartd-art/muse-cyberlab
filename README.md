# MUSE CyberLab

**Explore. Analyze. Secure.**

Professional cross-platform cybersecurity education, device diagnostics and
hardware analysis toolkit for **Android** and **Windows**, built with Kotlin
Multiplatform and Compose Multiplatform.

MUSE CyberLab is a standalone product: install it, open it, use it — no
development tools required at runtime.

## Laboratories

NFC Lab (real, read-only) · RFID Lab (virtual) · Sub-GHz Lab (virtual) ·
Infrared Lab · Bluetooth LE Lab (real) · WiFi & Network Lab · USB Lab ·
GPIO Lab (virtual) · File Manager · Terminal · Activity & Reports

Every hardware feature reports honestly as **REAL**, **SIMULATED** or
**UNAVAILABLE** on the device it runs on.

## Project layout

| Module | Purpose |
|---|---|
| `shared/` | Kotlin Multiplatform core: models, HAL, module registry, shared UI |
| `androidApp/` | Standalone Android app — package `com.musecyberlab` |
| `desktopApp/` | Windows desktop app (Compose Desktop, MSI distribution) |

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) and
[docs/BUILDING.md](docs/BUILDING.md).

## Safety scope

Education and diagnostics only. No access-card cloning, credential
extraction, signal jamming, rolling-code bypass, brute forcing or
unauthorized network intrusion — by design, not by omission.

## Status

Milestone 1 — foundation. See the milestone reports in `docs/`.
