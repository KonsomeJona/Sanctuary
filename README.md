# Sanctuary

**A second, private space on your Android phone, built on Android's own work profile.**

Apps you put in Sanctuary have their own accounts, data and settings. They cannot see your personal apps, photos or files, and your personal apps cannot see them. Lock the whole space, and hide or pause its apps, in one tap.

<p>
<img src="docs/screenshots/01-two-spaces.png" width="200"> <img src="docs/screenshots/05-home.png" width="200"> <img src="docs/screenshots/06-protections.png" width="200"> <img src="docs/screenshots/07-apps.png" width="200">
</p>

**Videos (French):** [presentation](https://www.youtube.com/watch?v=ptNJq82yxOc) · [tutorial](https://www.youtube.com/watch?v=IZOIv0LTehw) · [trailer](https://www.youtube.com/watch?v=T_6Ov39RY9k). The tutorial is also built into the app, in English and French (Home > Watch the video tutorial).

## Video tutorial

[![Sanctuary video tutorial: install and use your private space (French, 1 min 27 s)](docs/tutorial-video.png)](https://www.youtube.com/watch?v=IZOIv0LTehw)

Click the image to watch it on YouTube. The same tutorial is built into the app, in English and French: Home > Watch the video tutorial, or Help.

## Features

- **Real separation, enforced by Android.** Sanctuary creates and manages a work profile (it is its profile owner). Each profile has its own storage, encrypted with its own key, its own accounts and its own settings.
- **Lock in one tap.** Hide or pause every app in Sanctuary, then lock the profile. With a separate code, Android 9+ also evicts the profile's encryption key from memory.
- **Shortcuts everywhere.** Quick settings tile, long press on the app icon (Lock, Apps, Protections), an optional discreet notification, and automatic re-lock after a few minutes.
- **26 protections, each explained in plain language**, grouped in four themes: privacy (camera, location, screenshots, keyboards, accessibility services, smart suggestions, autofill...), sharing between the two spaces (copy and paste, sharing into Sanctuary, contacts, Bluetooth, printing), lock screen (notifications, widgets, trust agents...) and apps (installing, uninstalling, unknown sources, accounts, debugging). A recommended set applies in one tap. Protections that an Android version does not support are hidden.
- **Guided setup.** An animated walkthrough explains how a work profile works before anything is created. When Android refuses (another work profile exists, not enough storage, restricted device, unsupported phone), a dedicated screen says why and what to do.
- **Apps.** Install from the Play Store inside Sanctuary, copy an app already installed on the personal side, enable system apps, hide an app permanently.
- **Private by design.** No Internet permission, no ads, no analytics, no account. See [PRIVACY.md](PRIVACY.md).
- English and French. Android 7.0 (API 24) to Android 16.

Android allows only one work profile per phone: if an employer already manages one, Sanctuary cannot create its own.

## Screenshots

| Walkthrough | | | |
|---|---|---|---|
| <img src="docs/screenshots/01-two-spaces.png" width="180"> | <img src="docs/screenshots/02-how-it-works.png" width="180"> | <img src="docs/screenshots/03-why.png" width="180"> | <img src="docs/screenshots/04-lock.png" width="180"> |
| **Inside Sanctuary** | | | |
| <img src="docs/screenshots/05-home.png" width="180"> | <img src="docs/screenshots/06-protections.png" width="180"> | <img src="docs/screenshots/07-apps.png" width="180"> | <img src="docs/screenshots/08-settings.png" width="180"> |

## Download

- **GitHub Releases:** every tagged version publishes a signed APK in [Releases](../../releases).
- **Google Play:** `me.takohi.sanctuary`.
- **Test builds:** every push to `main` builds a debug APK, available as an artifact of the [CI workflow](../../actions/workflows/ci.yml).

## Build

Requirements: JDK 17 and the Android SDK (compile SDK 36).

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

A release build is signed only when these environment variables are set; otherwise it is produced unsigned. No key is stored in this repository.

| Variable | Meaning |
|---|---|
| `SANCTUARY_KEYSTORE` | path to the upload keystore (`.jks`) |
| `SANCTUARY_KEYSTORE_PASSWORD` | keystore password |
| `SANCTUARY_KEY_ALIAS` | key alias (default `upload`) |
| `SANCTUARY_KEY_PASSWORD` | key password (default: the keystore password) |

The version can be passed on the command line: `-PversionName=2.1.0 -PversionCode=20100`.

## Releasing

1. Push a tag `vMAJOR.MINOR.PATCH`, for example `git tag v2.0.1 && git push origin v2.0.1`.
2. The [Release workflow](.github/workflows/release.yml) runs the tests, builds the signed APK and AAB (version code `MAJOR*10000 + MINOR*100 + PATCH`), creates the GitHub release with the APK and its SHA-256, and uploads the AAB to the Google Play internal track when the `PLAY_SERVICE_ACCOUNT_JSON` secret is set.

Store listing texts and graphics live in [`fastlane/metadata/android`](fastlane/metadata/android).

## Project layout

```
app/src/main/java/com/takohi/sanctuary/
  core/        Vault (profile state, DevicePolicyManager access), preferences
  managers/    lock and unlock, code, notifications
  policy/      the catalogue of protections and how each one is read and applied
  database/    Room database of the apps inside Sanctuary
  receivers/   device admin receiver, quick settings tile, lock broadcast
  ui/          Compose screens: welcome walkthrough, home, apps, protections, settings, help
tools/sanct-strings.py   generates the English and French strings
```

## Credits

Application icon made by Freepik from Flaticon, licensed under CC BY 3.0.
