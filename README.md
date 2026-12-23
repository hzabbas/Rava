# Rava

A fast, beautiful Android music player for local files, wrapped in a
glassmorphism interface and built around one gesture: long-press a track and
drag it into a category.

## Features

- **Local library** scanned from MediaStore *and* a direct file walk, so music
  that was never indexed by the system still appears. Includes search, play
  all / shuffle, pull-to-refresh and a rescan action.
- **Playback** with background support, a media notification and lock-screen
  controls (Media3 / ExoPlayer), shuffle and repeat.
- **Categories** such as Chill, Drive, Workout, Focus, Sad and Party, each with
  its own color and icon. Add, rename, recolor or delete them.
- **Drag-to-categorize**: long-press lifts a track, the background blurs, the
  categories animate in, and dropping on a target assigns it with haptic
  feedback.
- **Reorderable queue**: drag upcoming tracks to decide exactly what plays next.
- **Now Playing** with large artwork, smooth scrubbing and glass controls.
- **Quick actions per track**: a bottom sheet to file a track into a category or
  delete it from the device in one tap.
- **Metadata robustness**: missing tags fall back to readable names, Persian
  (RTL) titles and artists render correctly, and tracks without artwork get a
  generated cover derived from the track itself.

## Design

Dark-first glassmorphism: translucent surfaces with hairline borders and
specular highlights over an animated aurora backdrop, spring-based motion and a
floating glass navigation bar and mini player.

## Tech

Kotlin, Jetpack Compose (Material 3), Media3 / ExoPlayer, Room, Coil, MVVM with a
unidirectional state flow and a layered UI / Domain / Data structure, all wired
through one app-scoped view model.

## Build

Requirements: JDK 17+, Android SDK 35.

```bash
./gradlew :app:assembleDebug
```

Release builds take signing values from `RAVA_KEYSTORE_PATH`,
`RAVA_KEYSTORE_PASSWORD`, `RAVA_KEY_ALIAS` and `RAVA_KEY_PASSWORD`; tagged
builds produce per-ABI APKs plus a universal APK, published by GitHub Actions.

## Install

Download the APK matching your device from the
[Releases](https://github.com/hzabbas/Rava/releases) page (or the universal
APK) and install it on an Android 8.0 (API 26) or newer device.

## Releasing

Push a tag such as `v1.1.0`; the Release workflow builds the signed APKs and
publishes them as release assets. The version name comes from the tag and the
version code from the workflow run number.
