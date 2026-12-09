# TERRAIN — Offline GPS Trail & P2P Radar Prototype (Jetpack Compose)

A production-ready, single-file runnable **Jetpack Compose** UI prototype for an Outdoor Navigation, Trail Hiking, and Offline GPS Tracking application built with a **Minimalist Dark Tactical** aesthetic and pure Compose motion primitives (`androidx.compose.animation.*`, `Canvas`, `graphicsLayer`, `pointerInput`, `PathMeasure`).

Zero external third-party UI libraries — compiles and runs out of the box.

## Design System — Minimalist Dark Tactical

| Token | Hex | Role |
|---|---|---|
| **AMOLED Obsidian** | `#090B0A` | Base AMOLED background |
| **Elevated Dark Slate** | `#131715` | Floating glassmorphic HUD pills & cards |
| **Hairline Border** | `#242B28` | Structural 1dp tactical borders |
| **Crisp Off-White** | `#F2F5F3` | Primary typography |
| **Muted Sage** | `#8A9690` | Secondary labels & metadata |
| **Safety Orange** | `#FF5500` | Active GPX trails, actions & scrubbing |
| **Electric Pine Green** | `#00E676` | Elevation peaks, offline lock & BLE/P2P active status |

- **Typography**: Clean Sans-Serif headers paired with `FontFamily.Monospace` + `fontFeatureSettings = "tnum"` (tabular numerals) across all live telemetry readouts (`MDPL`, `KM`, pace, coordinates, range) to prevent horizontal jitter during updates.
- **Glassmorphic HUDs**: Translucent dark slate containers (`16.dp`–`24.dp` corners) with subtle vertical gradient fills and hairline borders.

## Core Screens & Motion Architecture

All UI screens, state simulation, and reusable composables live in one self-contained file: [`app/src/main/java/com/terrain/app/MainActivity.kt`](app/src/main/java/com/terrain/app/MainActivity.kt).

1. **Floating Bottom Navigation Pill (`FloatingBottomNavPill`)**
   - Spring-animated sliding pill indicator (`animateDpAsState` + `Spring.DampingRatioMediumBouncy`) switching seamlessly across **MAPS**, **HUD**, and **RADAR** with custom pure-Canvas tactical vector icons.
2. **Explore / Offline Maps (`ExploreOfflineMapsScreen`)**
   - Curated Indonesian alpine & volcano routes (Mt. Rinjani – Sembalun Route, Mt. Gede – Putri Trail, Mt. Semeru – Ranu Kumbolo, Mt. Prau – Patak Banteng, Mt. Kerinci – Kersik Tuo) with category filtering, difficulty badges, and mini elevation ridge previews.
   - **Morphing Offline Download Button (`OfflineMapDownloadButton`)**: smooth transition from download icon → animated circular progress ring (`animateFloatAsState` + percentage) → spring-popped Electric Pine Green checkmark.
3. **Active Trail HUD (`ActiveTrailHudScreen`)**
   - **Simulated Dark Topographic Map Canvas (`TopographicMapCanvas`)**: procedural multi-peak organic contour rings, UTM grid hairlines, interactive pan + spring recenter, glowing Safety Orange GPX route extracted dynamically via `PathMeasure`, summit/waypoint markers, and a pulsing directional user location beacon.
   - **Floating Top Telemetry Pill**: live Altitude (`MDPL`), GPS accuracy, offline lock indicator, coordinates/bearing strip, and **Live Hike Mode** simulator toggle.
   - **Interactive Elevation Profile Sparkline (`InteractiveElevationChart`)**: self-drawing custom Canvas area chart on launch; supports drag/tap scrubbing across the ridge with `LocalHapticFeedback` notches and rolling `AnimatedContent` tabular digits.
   - **Tactile Slide-to-Pause & Hold-to-Stop Control (`TactileHoldButton`)**: physics-based spring slide track for pause/resume paired with a pocket-safe long-press stop button featuring spring compression (`Animatable`) and a glowing radial progress ring.
4. **P2P Offline Radar (`OfflineRadarScreen` & `OfflineRadarCanvas`)**
   - Custom Canvas concentric sonar radar powered by `rememberInfiniteTransition` (3 staggered expanding sonar rings + 360° rotating sweep gradient + compass bezel).
   - Spring-animated interactive group member blips (`Budi`, `Sari`, `Raka`) that flare as the sweep passes, drift live in Live Hike Mode, and expand into detailed telemetry cards with an interactive `PING BEACON` wave burst.

## Reusable Composables

- `TerrainTheme`
- `TopographicMapCanvas`
- `InteractiveElevationChart`
- `OfflineRadarCanvas`
- `TactileHoldButton`
- `OfflineMapDownloadButton`
- `FloatingBottomNavPill`
- `RollingTelemetryNumber`

## Build & Run

### Option A — Build Full Project (Android Studio / CLI)

Requirements: JDK 17+ and Android SDK 36 (or Android Studio Narwhal / Ladybug+).

```bash
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

Install directly onto a connected Android device/emulator:

```bash
./gradlew installDebug
```

### Option B — Single-File Drop-In

Copy [`app/src/main/java/com/terrain/app/MainActivity.kt`](app/src/main/java/com/terrain/app/MainActivity.kt) directly into any Jetpack Compose Material 3 project (only standard `androidx.compose.*` and `androidx.activity:activity-compose` are used).
