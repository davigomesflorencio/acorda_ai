<div align="center">
<img src="./screenshots/banner.png" alt="Acordaí - Smart alarm for Wear OS" style="width:100%;"/>
</div>

# Acordaí - Smart Alarm for Wear OS

[![Get it on Google Play](https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png)](https://play.google.com/store/apps/details?id=davi.android.alarmapp)

## Latest Updates (v1.5.4)

- **Material 3 Expressive Design**: Full overhaul using the latest Material Design standards for Wear OS, featuring rich components and adaptive layouts.
- **Material Navigation 3**: Implementation of the new type-safe navigation system for a smoother and more robust user experience.
- **Improved Alarm Scheduling**: Enhanced background stability using WorkManager and Room for reliable alarm triggers.
- **Sound Customization**: Support for selecting and previewing alarm ringtones directly on the watch.
- **Dedicated Settings Screen**: Quick access to application version, terms of use, and privacy policy.

## Description

**Acordaí** is a smart alarm application developed specifically for Wear OS devices. It focuses on providing a modern, fluid, and visually stunning experience directly on your smartwatch, leveraging the latest Android design and navigation standards.

This project serves as a practical demonstration of **Material 3 Expressive** and **Material Navigation 3**, ensuring an intuitive, accessible interface aligned with current Google guidelines for wearables. It combines real-world utility with a clean, modular code architecture.

## Key Features

- 🕒 **Intuitive Time Selection**: Fast and easy alarm setting optimized for circular screens.
- 📅 **Flexible Recurrence**: Set alarms for specific days of the week with visual indicators.
- 🎵 **Sound & Vibration**: Full control over alarm alerts, including ringtone selection and vibration toggles.
- 💤 **Smart Snooze**: Configurable snooze options (5 minutes, 3 times) to help you wake up at your own pace.
- 🎨 **Modern UI**: A stunning visual interface that follows the Material 3 Expressive guidelines.
- 🔒 **Privacy Focused**: No personal data collection, working entirely on-device.

## Tech Stack

<p align="left">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=Kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=android&logoColor=white">
  <img alt="Material 3" src="https://img.shields.io/badge/Material%203-007FFF?style=for-the-badge&logo=mui&logoColor=white">
  <img alt="Koin" src="https://img.shields.io/badge/Koin-FFD700?style=for-the-badge&logo=android&logoColor=black">
  <img alt="Room" src="https://img.shields.io/badge/Room-3DDC84?style=for-the-badge&logo=android&logoColor=white">
</p>

- **Language**: Kotlin + Kotlin Serialization (Type-safe navigation and data)
- **UI Framework**: Jetpack Compose for Wear OS (Material 3 Expressive)
- **Navigation**: Material Navigation 3 (State-of-the-art navigation library)
- **Dependency Injection**: Koin (Modular and lightweight DI)
- **Local Database**: Room (Persistent storage for alarms)
- **Alarm Scheduling**: AlarmManager (Exact alarms, rescheduled after a reboot)
- **Background Work**: WorkManager (Stop and snooze actions)
- **Build**: [Kotlin Toolchain](https://kotlin-toolchain.org/) (`./kotlin`, configured in `project.yaml` and `app/module.yaml`)
- **CI/CD**: GitHub Actions + fastlane (Google Play and Firebase App Distribution)

## Preview (v1.6.0)

<table align="center">
<tr>
  <td align="center"><img src="screenshots/v1.6.0/01-ringing.png" width="230" alt="Alarm ringing"/><br/><sub>Alarm ringing</sub></td>
  <td align="center"><img src="screenshots/v1.6.0/02-alarms.png" width="230" alt="Alarms"/><br/><sub>Alarms</sub></td>
  <td align="center"><img src="screenshots/v1.6.0/03-home.png" width="230" alt="Home"/><br/><sub>Home</sub></td>
</tr>
<tr>
  <td align="center"><img src="screenshots/v1.6.0/04-time.png" width="230" alt="Time"/><br/><sub>Time</sub></td>
  <td align="center"><img src="screenshots/v1.6.0/05-customize.png" width="230" alt="Customize"/><br/><sub>Customize</sub></td>
  <td align="center"><img src="screenshots/v1.6.0/06-days.png" width="230" alt="Repeat days"/><br/><sub>Repeat days</sub></td>
</tr>
<tr>
  <td align="center"><img src="screenshots/v1.6.0/07-ringtone.png" width="230" alt="Ringtone"/><br/><sub>Ringtone</sub></td>
  <td align="center"><img src="screenshots/v1.6.0/08-snooze.png" width="230" alt="Vibration and snooze"/><br/><sub>Vibration and snooze</sub></td>
  <td align="center"><img src="screenshots/v1.6.0/09-settings.png" width="230" alt="Settings"/><br/><sub>Settings</sub></td>
</tr>
</table>

## Architecture

Clean Architecture with MVVM. Dependencies point inward: `presentation` -> `domain` <- `data`.

| Layer | Package | Contents |
|-------|---------|----------|
| Presentation | `presentation` | Compose screens, navigation, `AddAlarmViewModel`, `AlarmsViewModel` |
| Domain | `domain` | Use cases (`Save`, `Update`, `Delete`, `Toggle`, `Snooze`, `GetAlarms`, `GetAlarmById`, `RescheduleAlarms`, `RescheduleRepeatingAlarm`), `AlarmRepository`, scheduler, notification, vibration and sound |
| Data | `data` | Room database, `AlarmDao`, `AlarmRepositoryImpl` |
| Android components | `receivers`, `worker` | `AlarmReceiver`, `RescheduleAlarmsReceiver`, `WorkerTriggerReceiver`, `AlarmWorker` |

Every use case, repository, view model, receiver and worker has unit tests.

## Project Structure

```
project.yaml          # Modules of the build
libs.versions.toml    # Version catalog ($libs.*)
kotlin, kotlin.bat    # Kotlin Toolchain wrapper
app/
  module.yaml         # android/app: dependencies, Compose, KSP (Room), signing
  src/                # Kotlin sources and AndroidManifest.xml
  res/                # Android resources
  test/               # Unit tests (JUnit + MockK + Robolectric)
  schemas/            # Room schemas
```

## Building the Project

The project is built with the [Kotlin Toolchain](https://kotlin-toolchain.org/) (Alpha), not Gradle. The `./kotlin` wrapper downloads everything it needs, including the JDK and the Android SDK (you must accept the licenses).

1. Clone the repository:
   ```bash
   git clone https://github.com/davigomesflorencio/acorda_ai.git
   cd acorda_ai
   ```
2. Start a Wear OS emulator or connect a watch.
3. Build and run:
   ```bash
   ./kotlin run
   ```

| Command | What it does |
|---------|--------------|
| `./kotlin build` | Compiles the app and builds a debug APK |
| `./kotlin test` | Runs the unit tests |
| `./kotlin build -m app -v release` | Builds the release APK (signed when `app/keystore.properties` exists) |
| `./kotlin package -m app` | Builds the release AAB |

### Signing

Create `app/keystore.properties` (git-ignored) to sign release builds:

```properties
storeFile=release.keystore
storePassword=...
keyAlias=...
keyPassword=...
```

`./kotlin tool generate-keystore --properties-file app/keystore.properties` creates a new keystore from that file.

### Releasing

Pushing a tag tests, builds and publishes the app ([workflow](.github/workflows/kotlin.yaml), [fastlane](fastlane/Fastfile)):

```bash
git switch master && git pull
git tag -a v1.6.0-beta -m "1.6.0 beta"
git push origin v1.6.0-beta
```

| Tag | Google Play (Wear OS tracks) | Firebase App Distribution | GitHub Release |
|-----|------------------------------|---------------------------|----------------|
| `v1.6.0-beta`, `v1.6.0-beta.2` | Internal testing | Yes | Pre-release |
| `v1.6.0` | Production, as a **draft** to publish by hand on the Play Console | Yes | Release |

The tag sets the version, so `app/module.yaml` does not need to change: `v1.6.0-beta` becomes version `1.6.0-beta` with `versionCode` `1060000`, and `v1.6.0` becomes `1060099`.

**Secrets**, in the `DEV` environment of the repository:

| Secret | Content |
|--------|---------|
| `KEYSTORE_FILE` | Upload keystore, in base64 |
| `KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD` | Keystore credentials |
| `PLAY_SERVICE_ACCOUNT_JSON` | JSON key of a service account with access to the app on the Play Console |
| `FIREBASE_SERVICE_ACCOUNT_JSON` | JSON key of a service account with the *Firebase App Distribution Admin* role |
| `FIREBASE_APP_ID` | Firebase id of the Android app (`1:...:android:...`) |

Optional variable: `FIREBASE_GROUPS`, the tester groups separated by commas. Without it nobody is notified.

**One-time setup**

1. On Google Cloud, enable the *Google Play Android Developer API*, create a service account and download its JSON key. The same account can serve Play and Firebase.
2. On the Play Console, in **Users and permissions**, invite the service account e-mail with permission to release this app to testing tracks and to production.
3. On Firebase, add an Android app with the package `davi.android.alarmapp`, turn on **App Distribution** and create the tester group. Give the service account the *Firebase App Distribution Admin* role.
4. Save the secrets:
   ```bash
   gh secret set PLAY_SERVICE_ACCOUNT_JSON --env DEV < play.json
   gh secret set FIREBASE_SERVICE_ACCOUNT_JSON --env DEV < firebase.json
   gh secret set FIREBASE_APP_ID --env DEV
   gh variable set FIREBASE_GROUPS --env DEV --body "testers"
   ```

The Firebase tester app does not run on watches: download the APK on a phone or computer and install it with `adb install`. Play and Firebase builds are signed with different keys, so uninstall one before installing the other, which deletes the alarms.

### Known limitations

- Debug and release builds share the same application id (no `.debug` suffix).
- The Compose UI tests (`SplashScreenTest`, `TermsOfUseTest`, `PrivacyPolicyTest`) are `@Ignore`d: the Toolchain does not generate AAR `R` classes for unit tests, and it has no instrumented tests support.
- Compose is pinned to 1.10.0 in `app/module.yaml` because newer versions need a `compileSdk` the Toolchain cannot express yet.

---

Developed by [Davi Gomes Florencio](https://github.com/davigomesflorencio)
