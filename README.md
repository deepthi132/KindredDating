# Kindred — Native Android Dating App

[![Android CI & Auto-Update APK](https://github.com/deepthi132/KindredDating/actions/workflows/android-ci.yml/badge.svg)](https://github.com/deepthi132/KindredDating/actions/workflows/android-ci.yml)

A modern native Android dating app built with **Kotlin**, **Jetpack Compose**, and **Material 3**.

## Download Latest APK
Every push to `main` automatically runs unit tests, builds a fresh debug APK, and updates the rolling **`latest`** GitHub Release:

- **Direct download (no unzipping):** [app-debug.apk](https://github.com/deepthi132/KindredDating/releases/latest/download/app-debug.apk)
- **All CI runs & test reports:** [GitHub Actions](https://github.com/deepthi132/KindredDating/actions)

## Auto-Push & Update APK Flow
Use the helper script to commit, push to `main`, and trigger an automatic APK rebuild:

```bash
# Commit & push (CI runs tests + updates the latest APK release)
./scripts/push-and-update-apk.sh "Describe your change"

# Run local unit tests before pushing
./scripts/push-and-update-apk.sh --check "Describe your change"
```

## Features
- **Discover Swipe Deck** — Drag-and-swipe cards with spring physics, live `LIKE` / `NOPE` / `SUPER LIKE` stamps, tap left/right photo cycling, rewind/undo, and Super Like counter.
- **Profile Detail Sheet** — Full bio, key facts, shared interest highlights, conversation prompts, and quick actions.
- **Match Celebration Overlay** — Animated dual-avatar match reveal with pulsing heart, canvas confetti, and quick icebreakers.
- **Matches & Chat** — Searchable conversations, unread badge on bottom navigation, icebreaker chips, typing indicator, and contextual simulated replies.
- **Discovery Filters & Preferences** — Age range slider, max distance slider, looking-for filter chips, verified-only toggle, editable profile with completion meter, dark mode toggle, pause discovery, and deck/data reset.
- **Local Persistence** — Swipes, matches, messages, filters, theme, and profile edits persist via `SharedPreferences` + `kotlinx.serialization`.

## Tech Stack
- Kotlin `2.0.21` & Android Gradle Plugin `8.6.1`
- Jetpack Compose (BOM `2024.12.01`) & Material 3
- Navigation Compose `2.8.5`
- `kotlinx.serialization` JSON persistence
- Min SDK `24` (Android 7.0) · Target SDK `35` (Android 15)

## Build & Test Locally
```bash
# Run unit tests
gradle testDebugUnitTest

# Build debug APK
gradle assembleDebug
```
The built APK will be at `app/build/outputs/apk/debug/app-debug.apk`.
