# Rava

A fast, beautiful Android music player for local files, built around one
gesture: long-press a track and drag it into a category.

## Features

- **Local library** scanned from the device (MediaStore) with artwork, title,
  artist and duration.
- **Playback** with background support, a media notification and lock-screen
  controls (Media3 / ExoPlayer).
- **Categories** such as Chill, Drive, Workout, Focus, Sad and Party, each with
  its own color and icon. Add, rename, recolor or delete them.
- **Drag-to-categorize**: long-press lifts a track, the background blurs, the
  categories animate in, and dropping on a target assigns it with haptic
  feedback.
- **Reorderable queue**: drag upcoming tracks to decide exactly what plays next.
- **Now Playing** screen with large artwork, smooth progress and animated
  controls.
- **Metadata robustness**: missing tags fall back to readable names, Persian
  (RTL) titles and artists render correctly, and tracks without artwork get a
  generated cover derived from the track itself.

## Tech

Kotlin, Jetpack Compose (Material 3), Media3 / ExoPlayer, Room, Coil, MVVM with a
unidirectional state flow and a layered UI / Domain / Data structure.

## Build

Requirements: JDK 17+, Android SDK 35.

```bash
./gradlew :app:assembleDebug
```

Release builds take signing values from `RAVA_KEYSTORE_PATH`,
`RAVA_KEYSTORE_PASSWORD`, `RAVA_KEY_ALIAS` and `RAVA_KEY_PASSWORD`; tagged
builds are published as APK assets by GitHub Actions.

## Install

Download the latest APK from the [Releases](https://github.com/hzabbas/Rava/releases)
page and install it on an Android 8.0 (API 26) or newer device.

## Releasing

Push a tag such as `v0.2.0`; the Release workflow builds the signed APK and
publishes it as a release asset. The version name comes from the tag and the
version code from the workflow run number.
