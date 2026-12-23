# New ShareC

**Connect. Scan. Share.**

New ShareC is an Android connectivity toolkit concept that brings nearby file sharing and practical connection utilities together in one app.

## Current status

`0.1.0 — Foundation`

Included in this first build:
- Animated brand intro: `NewShareC` resolves into `NFC`.
- First-launch intro with a replay option in Settings.
- English and Arabic app resources, including RTL support.
- Dark, Light, and System theme preferences.
- A starter dashboard for the planned tools.
- Android CI workflow that builds a debug APK.

Not implemented yet:
- Actual Nearby Connections file transfers.
- NFC tag reader/writer.
- Bluetooth discovery.
- Wi-Fi information tools.
- Infrared control.
- QR and barcode scanning.
- Local library and export/import.

## Brand intro

The intro follows the supplied creative reference:
1. The complete `NewShareC` wordmark appears letter by letter.
2. `ewShare` fades, contracts, and disappears.
3. The teal `F` drops from above and settles between `N` and `C`.
4. The result reads `NFC`.
5. Teal signal rings pulse behind the mark.
6. The tagline and product description appear.

The animation is implemented in native Jetpack Compose, not as a prerecorded video. It plays on the first app launch and can be replayed from Settings.

## Development stack

- Kotlin with Android Gradle Plugin built-in Kotlin support
- Jetpack Compose + Material 3
- AppCompat per-app language settings
- SharedPreferences for this small foundation-stage preferences set
- Minimum Android API: 26

## Build

Open this folder in a recent Android Studio version with JDK 17 and Android SDK Platform 37 installed.

This source archive intentionally does not bundle the Gradle Wrapper JAR. On Windows, run the included PowerShell helper once from the project root to download the official Gradle distribution, verify its SHA-256 checksum, and generate the wrapper files:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\setup-gradle-wrapper.ps1
```

Then reopen/sync the project in Android Studio.

The project uses:
- Android Gradle Plugin `9.5.0`
- Gradle `9.6.0`
- Compose BOM `2026.09.00`
- Kotlin Compose compiler plugin `2.5.0`

Sync Gradle, then run the `app` configuration on an Android device or emulator.

To build from a terminal with Gradle 9.6.0 installed:

```bash
gradle --no-daemon assembleDebug
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Repository

Suggested public repository name: `NewShareC`

## Safety and platform behavior

Hardware capabilities are detected per device in later modules. The app will not silently turn on radios, connect to unknown devices, or transfer files without user-visible consent. Sharing will use Android-supported nearby communication APIs and explicit pairing/acceptance.
