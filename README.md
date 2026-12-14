# Pin Drop

Minimalist native Android precision arcade game built with Kotlin, Jetpack Compose, and a custom 60+ FPS Canvas engine with dual **Light Minimal** and **Dark Premium** themes.

## Dual Theme System

- **Light Minimal**: `#F7FAF9` background, `#FFFFFF` surfaces, `#E5EFED` geometric borders, `#203D3A` wheel core, `#65CFC5` Aqua Splash pins, `#38B99E` success, `#E77777` failure.
- **Dark Premium**: `#071819` deep teal background, `#102526` surfaces, `#23403F` borders, `#E7F7F4` wheel core with controlled radial lighting, `#65CFC5` Aqua Splash pins, `#FF727A` failure.
- **System Default**: Automatically follows Android appearance with instant cross-faded transitions via DataStore, including visual preview cards in Settings and a quick switcher in the in-game Pause overlay.

## Architecture

- `core/design/` — Centralized dual-theme `Color.kt`, `Type.kt` (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`), `Shape.kt`, and animated `Theme.kt`.
- `core/game/` — Pure Kotlin `PinDropEngine` (frame-independent angular physics, 2D circle-circle collision detection, rotation patterns, particle simulation) and `LevelGenerator` (120 progressive levels + challenge stages).
- `core/common/` — `AudioEngine` (real-time PCM audio synthesis for SFX and ambient drone) and `HapticEngine` (intensity-scaled tactile waveforms).
- `domain/` — Immutable state models (`LevelConfig`, `GameSnapshot`, `PlayerProgress`, `UserSettings`), repository interface, and use cases.
- `data/` — Jetpack `DataStore` Preferences persistence for unlocked levels, completed stages, best scores, attempt counts, and theme/audio/haptic settings.
- `feature/` — `splash`, `menu` (with unlocked level selector), `gameplay` (`WheelCanvas` + low-latency touch launch), `results`, and `settings`.

## Build & Test Instructions

### Run Unit & Robolectric Compose UI Tests
```bash
./gradlew :app:testDebugUnitTest
```

### Build Debug APK
```bash
./gradlew :app:assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

### Build Release APK / Bundle
Ensure signing environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) are configured, then run:
```bash
./gradlew :app:assembleRelease
```
