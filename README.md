<div align="center">

<img src="docs/tictactoe-header.svg" alt="Tic Tac Toe Native Android Animated Header" width="100%" />

<br /><br />

<img src="docs/icon-classic.png" alt="Tic Tac Toe Classic App Icon" width="96" />

# Tic Tac Toe (Native Android)

**A modern, tactile, 100% offline Tic Tac Toe arena built natively with Kotlin, Jetpack Compose, Material Design 3, and a custom SoundPool WAV audio engine.**

[![Platform](https://img.shields.io/badge/Platform-Android%205.0%2B%20(API%2021%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](app/build.gradle)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](app/src/main/java/com/tictac/toe/boomdevboomdev/MainActivity.kt)
[![Package](https://img.shields.io/badge/Package-com.tictac.toe.boomdevboomdev-EF476F?style=for-the-badge)](app/build.gradle)
[![Offline](https://img.shields.io/badge/Mode-100%25%20Offline-10B981?style=for-the-badge)](#features)
[![License: MIT](https://img.shields.io/badge/License-MIT-FFB703?style=for-the-badge)](LICENSE)

</div>

---

## Visual Preview (SVG · PNG · Animated GIF)

<div align="center">

### Tabletop Showcase (`docs/tictactoe-banner.png`)
<img src="docs/tictactoe-banner.png" alt="Tic Tac Toe Tabletop Banner" width="100%" />

<br /><br />

### Live Match Preview (GIF) & Classic Adaptive Icon (PNG)

| Animated Gameplay Loop (`docs/tictactoe-demo.gif`) | Classic Launcher Icon (`docs/icon-classic.png`) |
| :---: | :---: |
| <img src="docs/tictactoe-demo.gif" alt="Tic Tac Toe Animated Gameplay GIF" width="240" /> | <img src="docs/icon-classic.png" alt="Tic Tac Toe Classic Launcher Icon" width="136" /> |

</div>

---

## Features

- **Two Game Modes**:
  - **vs AI** — Play as `X` or `O` (tap **Be X / Be O** anytime) against 4 distinct AI levels: **Casual**, **Tactician**, **Grandmaster** (Alpha-Beta Minimax), and **Adaptive** (scales dynamically with your win streak).
  - **2 Players (Pass & Play)** — Local multiplayer with customizable player names and automatic alternating first-turn rotation.
- **Infinity 3-Piece Mode**:
  - Each player keeps at most 3 marks on the `3×3` board. Placing a 4th mark automatically removes your oldest mark (highlighted with a pulsing **FADING** badge), eliminating stalemates forever!
- **Expanded Grid Variants**:
  - Switch seamlessly between **3×3 Classic** (3-in-a-row), **4×4** (4-in-a-row), and **5×5** (4-in-a-row) tactical grids.
- **Blitz Turn Timer**:
  - Optional **Off**, **5s**, or **10s** per-turn countdown timer displayed directly on the active player's scoreboard card.
- **Smart Hint & Full Undo**:
  - **Hint** computes the strongest tactical move with Minimax and highlights the recommended cell.
  - **Undo** cleanly reverses moves — including restoring vanished marks in Infinity mode.
- **4 Hand-Crafted Board Themes**:
  - Switch live between **Classic Slate**, **Warm Ivory**, **Midnight Neon**, and **Walnut Club**, paired with bundled **Outfit**, **Plus Jakarta Sans**, and **JetBrains Mono** fonts.
- **Custom Synthesized WAV Sound Effects & Haptics**:
  - 10 bespoke PCM WAV audio cues (`sfx_place_x.wav`, `sfx_place_o.wav`, `sfx_win.wav`, `sfx_lose.wav`, `sfx_draw.wav`, `sfx_vanish.wav`, `sfx_undo.wav`, `sfx_hint.wav`, `sfx_tap.wav`, `sfx_new_round.wav`) played via `SoundPool` on a dedicated daemon worker thread.
- **Career Stats & Match History**:
  - Persistent win/loss/draw records, AI record, best win streak, and the last 15 matches saved locally via `SharedPreferences`.

---

## Architecture Diagram (Animated SVG)

<div align="center">
<img src="docs/architecture.svg" alt="Tic Tac Toe MVVM Architecture Diagram" width="100%" />
</div>

---

## Project Structure

```text
.
├── app/
│   ├── build.gradle                                              # Namespace & applicationId: com.tictac.toe.boomdevboomdev
│   └── src/main/
│       ├── AndroidManifest.xml                                   # Adaptive orientation, VIBRATE permission
│       ├── assets/audio/                                         # 10 custom PCM WAV sound effects
│       ├── java/com/tictac/toe/boomdevboomdev/
│       │   ├── MainActivity.kt                                   # Edge-to-edge Compose host
│       │   ├── audio/TicTacToeSoundEngine.kt                     # SoundPool WAV playback & haptics
│       │   ├── data/TicTacToePreferences.kt                      # Settings, themes, stats & match history
│       │   ├── engine/TicTacToeEngine.kt                         # Classic, Infinity, 3x3/4x4/5x5 & Minimax AI
│       │   ├── model/GameModels.kt                               # Immutable domain & UI state models
│       │   └── ui/
│       │       ├── GameViewModel.kt                              # StateFlow controller, AI loop, blitz timer
│       │       ├── components/GameBoard.kt                       # Animated Canvas X/O strokes & win strike
│       │       ├── components/ScoreAndControls.kt                # Top bar, scoreboard, mode chips & actions
│       │       ├── screens/TicTacToeScreen.kt                    # Adaptive portrait/landscape game layout
│       │       ├── screens/GameModals.kt                         # Stats, Settings & How-to-Play sheets
│       │       └── theme/Theme.kt                                # 4 M3 color palettes & bundled TTF typography
│       └── res/
│           ├── drawable/                                         # Classic adaptive icon & showcase banner
│           ├── font/                                             # outfit.ttf, plus_jakarta_sans.ttf, jetbrains_mono.ttf
│           ├── mipmap-*/                                         # Classic square & round launcher icons (mdpi..xxxhdpi)
│           └── values/                                           # strings.xml ("Tic Tac Toe"), colors.xml, themes.xml
├── docs/
│   ├── tictactoe-header.svg                                      # Animated SVG title banner
│   ├── tictactoe-banner.png                                      # Showcase PNG banner
│   ├── tictactoe-demo.gif                                        # Animated gameplay GIF
│   ├── icon-classic.png                                          # Classic app icon PNG preview
│   └── architecture.svg                                          # Animated MVVM architecture SVG
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew / gradlew.bat
├── LICENSE
└── README.md
```

---

## Building

```bash
./gradlew assembleDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`

---

## License

Licensed under the **MIT License** — see [LICENSE](LICENSE) for details.
