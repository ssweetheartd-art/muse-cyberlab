# MUSE CyberLab — Architecture

**Explore. Analyze. Secure.**

A professional cybersecurity education, device diagnostics and hardware
analysis toolkit for Android and Windows. Inspired by the modular philosophy
of modular hardware toolkits, with its own identity and implementation.

## Design principles

1. **Standalone product.** The finished apps install and run independently.
   No Muse runtime, browser session or GitHub connection is needed to use
   them. Muse is only the development environment; GitHub is only the
   source repository.
2. **Honest hardware states.** Every capability and adapter reports one of
   REAL / SIMULATED / UNAVAILABLE. A simulated device is never presented as
   physically connected.
3. **Software-first.** The software-only edition is fully usable: real phone
   hardware (NFC, BLE, USB host, network) where the platform exposes it,
   labelled simulators everywhere else.
4. **Authorized use only.** Read-only NFC in v1; no cloning, no credential
   extraction, no jamming, no intrusion tooling. See the brief's §12 list —
   it is a hard boundary, enforced in code review for every module.

## Module layout

```
muse-cyberlab/
├── shared/       Kotlin Multiplatform library: domain models, HAL contracts,
│                 module registry, shared Compose UI, business logic.
│                 Targets: Android + JVM ("desktop").
├── androidApp/   Standalone Android application (package com.musecyberlab).
│                 Platform services (NFC reader mode, BLE, USB host) live
│                 here and in shared/androidMain, behind HAL interfaces.
└── desktopApp/   Windows desktop application (Compose Desktop, JVM).
                  Ships MSI via Compose native distributions.
```

## Layering (per module)

- **UI** — Compose screens, shared where the platform allows.
- **Business logic** — shared Kotlin: scan session state, report building,
  capability evaluation.
- **Platform services** — Android APIs / Windows-JVM APIs behind interfaces.
- **HAL** — `HardwareAdapter` contract with Real / Simulated / Unsupported
  implementations per domain (NFC, BLE, USB, IR; future ESP32-S3, CC1101,
  PN532 adapters plug in here).
- **Storage** — SQLite via SQLDelight (wired in the storage milestone):
  scan history, settings, reports, virtual profiles, activity log.
- **Security** — runtime permissions per module, user-initiated scans only,
  no raw hardware identifiers stored beyond what a report needs, export and
  delete controls in the File Manager.

## Capability detection

At startup the app probes each domain and records a `CapabilityReport`:
hardware present? API accessible? The dashboard renders REAL / SIMULATED /
UNAVAILABLE from these reports — never from the phone model name. Primary
test device: TECNO CAMON 30; nothing about it is assumed.

## Versions (Milestone 1 foundation)

- Kotlin 2.1.0 · Compose Multiplatform 1.7.3 · AGP 8.7.3
- Gradle 8.10.2 (wrapper) · JDK 17
- Android: compileSdk 35, targetSdk 35, minSdk 26
- Coroutines 1.9.0

## Milestone map

M1 foundation (this document) → M2 dashboard & navigation → M3 capability
detection & device manager → M4 real NFC → M5 Bluetooth & network →
M6 USB & infrared → M7 RFID & Sub-GHz simulators → M8 GPIO & adapter
framework → M9 files, activity & reports → M10 platform integration →
M11 testing & security review → M12 release builds (signed APK/AAB, MSI).
