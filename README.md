# New ShareC

**Connect. Scan. Share.**

New ShareC is an Android connectivity toolkit with a focus on nearby file sharing and practical local-device tools.

## Current release candidate

`0.1.0 — Installable debug beta`

### Implemented in this build

- Native Jetpack Compose animated intro based on the supplied NewShareC → NFC concept.
- Arabic and English resources with RTL layout support.
- Dark, Light, and System appearance settings.
- Nearby Connections peer-to-peer discovery and connection.
- Connection requests require user acceptance; compare the verification digits on both devices before accepting.
- Select and send one or more files to the connected device.
- Received files are saved under `Downloads/New ShareC` on Android 10+.
- NFC Reader Mode for public NDEF text and URI records.
- QR and barcode scanning using Google Code Scanner.
- Bluetooth status check and shortcuts to Android Bluetooth and Wi-Fi settings.
- Infrared hardware availability detection.

### Not yet implemented

- Infrared remote-control transmission and customizable remote profiles.
- Advanced Wi-Fi/network diagnostics.
- A browsable local file library and transfer history.
- Folder transfer and background/resumable transfers.
- NFC writing or support for protected access/payment credentials. Protected credentials are intentionally out of scope.

This is an early beta. The project has passed the GitHub Actions debug APK build, but device-to-device transfer, NFC reading, and scanning still need hands-on testing across physical devices.

## Brand intro

The intro is implemented in native Jetpack Compose:
1. The full `NewShareC` wordmark appears.
2. `ewShare` fades and contracts away, leaving `N` and `C`.
3. A turquoise `F` drops between them to form `NFC`.
4. Soft signal rings pulse behind the mark.
5. The tagline and product description appear.

It plays on first launch and can be replayed from Settings.

## Development stack

- Kotlin and Jetpack Compose + Material 3
- Android Gradle Plugin `9.5.0`
- Gradle `9.6.0`
- Android compile SDK `36`, minimum SDK `26`
- Google Nearby Connections
- Google Code Scanner
- Android NFC Reader Mode

## Build

Open this folder in Android Studio with JDK 17 and Android SDK Platform 36 installed.

This repository does not bundle the Gradle Wrapper JAR. On Windows, run the included helper from the project root to download the official Gradle distribution, verify its SHA-256 checksum, and generate the wrapper files:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\setup-gradle-wrapper.ps1
```

Then sync the project in Android Studio.

To build with Gradle 9.6.0 installed:

```bash
gradle --no-daemon assembleDebug
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

GitHub Actions builds the debug APK on pushes and pull requests to `main`, and uploads it as the `New-ShareC-debug-apk` workflow artifact.

## Safety and platform behavior

New ShareC does not silently enable radios or connect to unknown devices. Nearby transfers require explicit connection acceptance and matching verification digits. NFC support reads public NDEF text/URI content only; protected access and payment credentials are not copied.
