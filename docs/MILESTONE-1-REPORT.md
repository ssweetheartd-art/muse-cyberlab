# Milestone 1 Report — Repository Inspection & Project Architecture

**Project:** MUSE CyberLab — Explore. Analyze. Secure.
**Date:** 2026-12-02
**Status:** Complete, pending owner approval to proceed to Milestone 2.

## 1. Inspection findings

### GitHub
- GitHub is connected as **@ssweetheartd-art**.
- **No existing CyberLab repository exists**, and the account has no
  repositories the Muse GitHub App can reach. The app also cannot create
  repositories (GitHub returned 403 "Resource not accessible by
  integration"). The project therefore starts from a clean foundation,
  built locally and versioned with git from the first commit.
- **Owner step required (one minute):** create an empty repository named
  `muse-cyberlab` on github.com, then grant the Muse GitHub App access to
  it (GitHub Settings → Applications → Muse → repository access). After
  that, Lux pushes the foundation as the first commit and every later
  milestone lands as its own commit.

### Build environment (this workspace)
- Initially: no JDK, no Gradle, no Android SDK. Installed during this
  milestone: **OpenJDK 17.0.21** and **Gradle 8.10.2**; the official
  **Kotlin 2.1.0 compiler** was used for local verification.
- **Environment limitation, proven by experiment:** this sandbox intercepts
  JVM loopback (127.0.0.1) socket traffic — a Java client reading from a
  Java server on localhost receives injected bytes ("muse") instead of the
  server's data. The Gradle daemon protocol runs over exactly such a
  socket, so **Gradle cannot execute inside this workspace**. This is an
  environment restriction, not a project defect.
- Consequence, aligned with the brief ("cloud build services compile the
  application"): full Gradle builds run in **GitHub Actions**. The
  foundation ships `.github/workflows/build.yml`, which on every push:
  compiles and unit-tests the shared module, assembles the Android debug
  APK, compiles the desktop app, and uploads the APK as an artifact.
- The Android SDK is not installed locally; CI installs it. Physical
  testing on the TECNO CAMON 30 happens from Milestone 4 (NFC) onward,
  using APKs produced by CI. No physical testing is claimed in this
  milestone.

## 2. Architecture established

Kotlin Multiplatform + Compose Multiplatform, three modules:

- **shared/** — common core: product identity (`AppInfo`), the 11-module
  registry (`LabModules`), the capability model (`CapabilityReport` with
  hardware-present vs API-accessible kept separate, state derived as
  REAL / UNAVAILABLE), the hardware abstraction contract
  (`HardwareAdapter` with Real / Simulated / Unsupported implementations),
  the activity-entry model, and the shared Compose home/theme in the brand
  palette (deep black, charcoal, electric blue, teal, orange accents).
- **androidApp/** — standalone Android app, package `com.musecyberlab`,
  minSdk 26 / targetSdk 35. Manifest declares NFC, Bluetooth (incl. BLE
  scan/connect), location, network and internet permissions, with NFC,
  BLE and USB host marked `required=false` so the app installs on any
  device and degrades to simulator mode honestly.
- **desktopApp/** — Compose Desktop (JVM) app for Windows, MSI packaging
  configured via Compose native distributions.

Versions pinned in `gradle/libs.versions.toml`: Kotlin 2.1.0, Compose
Multiplatform 1.7.3, AGP 8.7.3, coroutines 1.9.0, Gradle 8.10.2, JDK 17.
The Gradle wrapper (jar + properties + launchers) is included so the
project builds with `./gradlew` on any normal machine.

## 3. Verification performed

- Shared core sources (models, HAL, identity) compiled with the official
  Kotlin 2.1.0 compiler: **zero errors**.
- Unit tests executed locally (JUnit 4): **4 tests, all passing** —
  module registry completeness (11 modules, numbered 1–11), a simulated /
  absent capability is never REAL, REAL requires both hardware presence
  and API access, product identity constants.
- Compose UI sources and the Android/Desktop Gradle builds are verified
  by the CI workflow on first push (see limitation above). They are NOT
  claimed as locally verified.

## 4. Files created (26)

Root: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`,
`gradle/libs.versions.toml`, `gradle/wrapper/*`, `gradlew`, `gradlew.bat`,
`.gitignore`, `README.md`, `.github/workflows/build.yml`.
Docs: `docs/ARCHITECTURE.md`, `docs/BUILDING.md`, this report.
Shared: build file + `AppInfo.kt`, `model/Capability.kt`,
`model/LabModule.kt`, `model/ActivityEntry.kt`, `hal/HardwareAdapter.kt`,
`ui/CyberLabHome.kt`, `FoundationTest.kt`.
Android: build file, `AndroidManifest.xml`, `MainActivity.kt`,
`res/values/strings.xml`, `proguard-rules.pro`.
Desktop: build file, `Main.kt`.

Local git history: foundation committed on `main`
("Milestone 1: project foundation…"), ready to push.

## 5. Limitations & honest notes

- No APK or MSI exists yet — Milestone 1 is architecture + foundation;
  release builds are Milestone 12, debug APKs arrive via CI from the
  first push.
- The launcher icon and splash screen are scheduled with the Milestone 2
  dashboard work (the brief's UI milestone); the manifest currently uses
  the platform default icon.
- SQLDelight is the chosen database (see ARCHITECTURE.md); it is wired in
  the storage milestone (M9 groundwork starts M3), not in M1, to keep the
  foundation minimal and verifiable.

## 6. Next milestone (on approval)

**Milestone 2 — Professional dashboard and navigation:** splash screen,
branded home dashboard with capability status cards (REAL / SIMULATED /
UNAVAILABLE), module navigation for all 11 labs, recent activity and
quick access — shared Compose UI running on Android and Windows.
