<div align="center">

<img src="docs/flappy-header.svg" alt="Flappy Bird Native Android Animated Header" width="100%" />

<br /><br />

<img src="app/src/main/assets/flappy/flappybird.gif" alt="Animated Flappy Bird Sprite" width="76" />

# Flappy Bird (Native Android)

**A pure, 60+ FPS offline Flappy Bird arcade game built natively with Kotlin, Java, Jetpack Compose, and a hardware-accelerated Android Canvas — zero WebView, zero bloat, and zero frame-drop lag.**

[![Platform](https://img.shields.io/badge/Platform-Android%205.0%2B%20(API%2021%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](app/build.gradle)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](app/src/main/java/com/apexhighway/game/boom/MainActivity.kt)
[![Engine](https://img.shields.io/badge/Renderer-60%2B%20FPS%20Canvas-FACC15?style=for-the-badge)](app/src/main/java/com/apexhighway/game/boom/engine/FlappyRenderer.kt)
[![Offline](https://img.shields.io/badge/Mode-100%25%20Offline-10B981?style=for-the-badge)](#features)
[![License: MIT](https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge)](LICENSE)

</div>

---

## Visual Preview (JPG · Animated GIF · SVG)

<div align="center">

### Gameplay Showcase (`docs/flappy-banner.jpg`)
<img src="docs/flappy-banner.jpg" alt="Flappy Bird Gameplay Banner" width="100%" />

<br /><br />

### Live Flight Loop (`docs/flappy-demo.gif`) & App Icon (`ic_launcher_art.png`)

| Live Gameplay Preview (GIF) | Animated Bird Wing Cycle (GIF) | Adaptive Launcher Icon (PNG) |
| :---: | :---: | :---: |
| <img src="docs/flappy-demo.gif" alt="Flappy Bird Animated Gameplay Preview" width="220" /> | <img src="app/src/main/assets/flappy/flappybird.gif" alt="Flappy Bird Flap GIF" width="96" /> | <img src="app/src/main/res/drawable-nodpi/ic_launcher_art.png" alt="Flappy Bird Launcher Icon" width="96" /> |

</div>

---

## Features & Physics Calibration

Calibrated directly to the reference `flappy-bird-master` 60 Hz simulation using frame-independent `dt` integration (`withFrameNanos`):

- **Zero-Latency Tap Input** — Fullscreen pointer detector (`awaitFirstDown(requireUnconsumed = true)`) layered beneath interactive HUD controls so tapping **Pause** never triggers an accidental wing flap.
- **Crisp Arcade Physics** — Upward tap impulse (`-0.58 * groundY * sqrt(gravityMult)`), smooth gravity (`2.25 * groundY * gravityMult`), velocity-coupled pitch tilt (`-25°` upward snap to `+76°` dive), and bounded consecutive pipe heights.
- **Forgiving Rounded Hitbox Collision** — Swept ellipse-vs-AABB intersection (`rx = 0.34 * birdWidth`, `ry = 0.35 * birdHeight`) prevents unfair transparent-pixel hits, followed by a white impact flash, screen shake, and dying ground tumble.
- **3 Difficulty Modes**:
  - **Chill** (`WIDE GAP`): `0.88x` scroll speed, `29.0%` opening gap, `0.90x` gravity.
  - **Classic** (`ARCADE`): `1.00x` scroll speed, `25.0%` (`1/4` height) classic gap, smooth gentle pipe oscillation at `20+` points.
  - **Pro** (`TIGHT • MOVING`): `1.15x` scroll speed, `21.2%` gap, `1.08x` gravity, and moving pipe gaps after pipe `4`.
- **Dynamic Day-to-Night Sky Cycle** — Automatically transitions from **Daylight Sky** (`0–14`) to **Golden Sunset** (`15–29`) and **Starlit Night** with twinkling stars (`30+`).
- **Classic Scorecard & Medals** — Earns **Bronze (`10+`)**, **Silver (`20+`)**, **Gold (`30+`)**, and **Platinum (`50+`)** medals with persistent **Best Score** tracking.
- **Lag-Free Background Audio** — All WAV cues (`sfx_wing.wav`, `sfx_point.wav`, `sfx_hit.wav`, `sfx_die.wav`, `sfx_swooshing.wav`), `bgm_mario.mp3` (`MediaPlayer.prepareAsync()`), and crash haptics run on a dedicated daemon worker thread (`FlappyAudioWorker`).

---

## Bundled Game Sprites & Audio

<div align="center">

| Asset | Preview | Role |
| :--- | :---: | :--- |
| **Bird Flap Frames** (`flappybird0..3.png`) | <img src="app/src/main/assets/flappy/flappybird0.png" width="44" /> <img src="app/src/main/assets/flappy/flappybird1.png" width="44" /> <img src="app/src/main/assets/flappy/flappybird2.png" width="44" /> <img src="app/src/main/assets/flappy/flappybird3.png" width="44" /> | 4-frame wing flap animation (`17:12` ratio) |
| **Sky Backdrop** (`flappybirdbg.png`) | <img src="app/src/main/assets/flappy/flappybirdbg.png" width="54" /> | Seamless horizontal parallax city skyline |
| **Top & Bottom Pipes** (`toppipe.png` / `bottompipe.png`) | <img src="app/src/main/assets/flappy/toppipe.png" height="72" /> <img src="app/src/main/assets/flappy/bottompipe.png" height="72" /> | Paired green pipe obstacles (`1:8` aspect ratio) |

</div>

Audio files in `app/src/main/assets/flappy/`: `sfx_wing.wav`, `sfx_point.wav`, `sfx_hit.wav`, `sfx_die.wav`, `sfx_swooshing.wav`, and `bgm_mario.mp3`.

---

## Architecture Diagram (Animated SVG)

<div align="center">
<img src="docs/architecture.svg" alt="Flappy Bird Native Android MVVM and Canvas Architecture" width="100%" />
</div>

---

## Application Structure

```text
.
├── app/
│   ├── build.gradle                                         # AGP 8 / SDK 34 / Compose BOM (zero bloat libs)
│   └── src/main/
│       ├── AndroidManifest.xml                              # Portrait lock, hardwareAccelerated=true, VIBRATE
│       ├── assets/flappy/                                   # 8 PNG/GIF sprites + 6 WAV/MP3 audio assets
│       ├── java/com/apexhighway/game/boom/
│       │   ├── MainActivity.kt                              # Edge-to-edge Compose host & VSync frame loop
│       │   ├── assets/
│       │   │   └── GameAssetCache.java                      # Off-thread ARGB_8888 sprite pre-decoder
│       │   ├── audio/
│       │   │   └── SoundEngine.java                         # Worker-thread SoundPool, async MediaPlayer, haptics
│       │   ├── data/
│       │   │   └── GamePreferences.kt                       # SharedPreferences store (flappy_bird_native_v1)
│       │   ├── engine/
│       │   │   ├── FlappyEngine.kt                          # Zero-allocation physics, object pools & AI attract
│       │   │   └── FlappyRenderer.kt                        # 7-pass GPU Canvas renderer
│       │   ├── model/
│       │   │   └── GameModels.kt                            # Domain enums, HUD/Summary models & sprite catalog
│       │   └── ui/
│       │       ├── GameViewModel.kt                         # StateFlow state holder & diff-checked HUD loop
│       │       ├── components/MotorsportComponents.kt       # chamferShape, ApexPanel, RacingStripeBar
│       │       ├── screens/HomeScreen.kt                    # Title card, Best Score, difficulty & quick audio
│       │       ├── screens/GameOverlayScreens.kt            # GameHudOverlay, PauseOverlay, GameOverOverlay
│       │       └── theme/Theme.kt                           # M3 dark ColorScheme, bundled TTF Typography
│       └── res/
│           ├── drawable/ & drawable-nodpi/                  # Adaptive launcher icon foreground/background
│           ├── font/                                        # chakra_petch.ttf, rajdhani.ttf, plus_jakarta_sans.ttf
│           ├── mipmap-*/                                    # Legacy + round launcher icons (mdpi..xxxhdpi)
│           └── values/                                      # strings.xml ("Flappy Bird"), colors.xml, themes.xml
├── docs/
│   ├── flappy-header.svg                                    # Animated vector title banner
│   ├── flappy-banner.jpg                                    # Wide gameplay hero banner JPG
│   ├── flappy-demo.gif                                      # 24-frame animated gameplay GIF
│   └── architecture.svg                                     # Animated system architecture diagram
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew / gradlew.bat
├── LICENSE
└── README.md
```

---

## Code Models & Data Architecture

### 1. Domain Models (`GameModels.kt`)

| Type | Kind | Fields / Values | Purpose |
| :--- | :--- | :--- | :--- |
| `ScreenRoute` | `enum` | `HOME`, `PLAYING`, `PAUSED`, `GAME_OVER` | State machine driving top-level Compose screen overlays |
| `Difficulty` | `enum` | `EASY` (`Chill`), `NORMAL` (`Classic`), `HARD` (`Pro`) | Controls `speedMult`, `gapRatio`, and `gravityMult` |
| `FlappyMedal` | `enum` | `NONE` (`<10`), `BRONZE` (`10+`), `SILVER` (`20+`), `GOLD` (`30+`), `PLATINUM` (`50+`) | Classic scorecard medal resolved via `forScore(score)` |
| `SkyStage` | `data class` | `name: String`, `tintColor: Int`, `showStars: Boolean` | Sky tint & starfield phases (`Daylight`, `Sunset`, `Starlit Night`) |
| `HudSnapshot` | `data class` | `score`, `waitingFirstFlap`, `isDying`, `skyBanner` | Diff-checked UI state preventing unnecessary Compose recompositions |
| `RunSummary` | `data class` | `score: Int`, `medal: FlappyMedal`, `isNewBest: Boolean` | Final scorecard payload emitted when a run finishes |
| `GameCatalog` | `object` | `birdFrames`, `skyStages`, `allSpriteAssetPaths()` | Central registry for sprites and sky transitions |

### 2. Persistence Model (`GamePreferences.kt`)

`PlayerProgress` is persisted synchronously/asynchronously via `SharedPreferences` (`"flappy_bird_native_v1"`):

```kotlin
data class PlayerProgress(
    val bestScore: Int = 0,
    val totalRuns: Int = 0,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)
```

### 3. Simulation Engine & Object Pools (`FlappyEngine.kt`)

To guarantee **zero GC pauses** during gameplay, `FlappyEngine` pre-allocates fixed object arrays at initialization:

| Pool | Capacity | Pooled Class | Attributes Tracked |
| :--- | :---: | :--- | :--- |
| `pipePool` | `12` | `PipePair` | `active`, `x`, `baseGapCenterY`, `gapCenterY`, `gapHeight`, `oscAmp`, `oscPhase`, `oscSpeed`, `passed` |
| `particlePool` | `64` | `Particle` | `active`, `x`, `y`, `vx`, `vy`, `life`, `maxLife`, `size`, `color` |
| `cloudPool` | `6` | `CloudProp` | `x`, `y`, `scale`, `speedMult` |
| `starPool` | `36` | `StarDot` | `xNorm`, `yNorm`, `size`, `phase` |

**Lifecycle States Inside `FlappyEngine`**:
1. **Attract Mode (`!isPlaying`)**: Gentle AI pilot automatically steers the bird through scrolling pipes behind `HomeScreen`.
2. **Ready Hover (`isPlaying && waitingFirstFlap`)**: Bird bobs sinusoidally until the player's first screen tap, which spawns the first pipe and applies the opening flap impulse.
3. **Active Flight (`isPlaying && !waitingFirstFlap && !isDying`)**: Executes gravity integration, ceiling clamp, pipe movement/oscillation, point detection, and swept ellipse collision.
4. **Dying Tumble (`isDying`)**: Plays impact flash + `sfx_hit.wav` + `sfx_die.wav` and rotates the bird nose-down to `90°` until reaching `groundY`, then returns `RunSummary`.

### 4. Rendering & Audio Pipeline

- **`FlappyRenderer.kt`**: Draws in 7 deterministic passes (`flappybirdbg.png` parallax -> dusk/night sky tint & twinkling stars -> drifting clouds -> `toppipe.png` & `bottompipe.png` -> scrolling striped ground -> feather particles -> rotated 4-frame bird sprite -> crash flash) with zero object allocations inside `draw()`.
- **`GameViewModel.kt`**: Holds `StateFlow` UI states (`assetsReady`, `progress`, `route`, `hud`, `lastSummary`) and increments `frameTick` (`mutableLongStateOf`) read strictly inside `Canvas {}` so the Compose tree never recomposes at 60 FPS.
- **`SoundEngine.java`**: Uses `ExecutorService` (`FlappyAudioWorker`) for `SoundPool` WAV preloading, `MediaPlayer.prepareAsync()` for looping `bgm_mario.mp3`, and off-thread `Vibrator` pulses.

---

## App Configuration & Building

| Property | Value |
| :--- | :--- |
| **App Name** | `Flappy Bird` |
| **Package Name (`applicationId`)** | `com.apexhighway.game.boom` |
| **Minimum SDK** | Android 5.0 (API 21) |
| **Target / Compile SDK** | Android 14 (API 34) |
| **Main Entry Activity** | `app/src/main/java/com/apexhighway/game/boom/MainActivity.kt` |

```bash
# Build debug APK
./gradlew assembleDebug
```

Output path: `app/build/outputs/apk/debug/app-debug.apk`

---

## License

Licensed under the **MIT License** — see [LICENSE](LICENSE) for full details.
