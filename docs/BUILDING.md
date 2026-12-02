# Building MUSE CyberLab

## Requirements

- JDK 17
- Android SDK (platform 35, build-tools 35) for Android builds
- Gradle is provided by the project wrapper (`./gradlew`)

## Commands

```bash
# Shared module: compile + unit tests (JVM target)
./gradlew :shared:desktopTest

# Android debug APK
./gradlew :androidApp:assembleDebug
# → androidApp/build/outputs/apk/debug/androidApp-debug.apk

# Android release (signing configured at the release milestone)
./gradlew :androidApp:assembleRelease

# Windows desktop: run locally
./gradlew :desktopApp:run

# Windows MSI distribution
./gradlew :desktopApp:packageMsi
# → desktopApp/build/compose/binaries/main/msi/
```

## Notes

- The apps are standalone: once built, the APK and MSI install and run
  without Muse, GitHub or any account.
- The Gradle wrapper jar is not stored in git; regenerate it once with
  `gradle wrapper --gradle-version 8.10.2` using any Gradle 8.10.2
  install, or use a system Gradle directly. CI uses setup-gradle.
- Physical NFC/BLE testing requires a real device (primary target:
  TECNO CAMON 30). Emulators exercise the simulator paths only.
