<div align="center">

<img src="app/src/main/assets/game-logo.png" alt="Apex Highway Logo" width="220" />

# Apex Highway

**High-speed offline Android arcade highway racer — dodge dense traffic, grab animated power-ups, unlock custom supercars, and chase new high scores.**

[![Platform](https://img.shields.io/badge/Platform-Android%205.0%2B%20(API%2021%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](app/build.gradle)
[![Package](https://img.shields.io/badge/Package-com.apexhighway.game.boom-0EA5E9?style=for-the-badge)](app/build.gradle)
[![Offline](https://img.shields.io/badge/Mode-100%25%20Offline-8B5CF6?style=for-the-badge)](#features)
[![License: MIT](https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge)](LICENSE)

<br />

<img src="app/src/main/assets/star-coin.gif" alt="Star Coin" width="48" />
<img src="app/src/main/assets/powerups/nitro.gif" alt="Nitro Boost" width="48" />
<img src="app/src/main/assets/powerups/shield.gif" alt="Energy Shield" width="48" />
<img src="app/src/main/assets/powerups/magnet.gif" alt="Coin Magnet" width="48" />
<img src="app/src/main/assets/powerups/double.gif" alt="Double Points" width="48" />
<img src="app/src/main/assets/powerups/slow.gif" alt="Slow Motion" width="48" />

</div>

---

## Overview

**Apex Highway** (`com.apexhighway.game.boom`) is a **100% native Android arcade highway racer** built with **Kotlin, Java, Jetpack Compose, and a hardware-accelerated 60+ FPS Canvas engine** (zero WebView). All sprites, vector vehicles, animated GIFs, custom fonts, and native audio assets live locally inside `app/src/main/assets/` and `res/font/`.

### Highlights

- **Smooth 60+ FPS Native Engine** — Pre-cached SVG/PNG/GIF bitmaps in memory, zero-allocation entity pools, and VSync-locked rendering for lag-free gameplay.
- **100% Offline Architecture** — Bundled vehicle SVGs, animated GIFs, custom fonts, `SoundPool` SFX, and `MediaPlayer` engine audio (`opening.wav`, `carsound.mp3`, `collect.wav`, `carhit.mp3`).
- **Immersive Fullscreen Gameplay** — Edge-to-edge layout with display cutout support, portrait lock, keep-screen-on, and haptic crash feedback (`VIBRATE`).
- **Persistent Local Progress** — Saves best score, coins, XP, unlocked cars, paint finishes, awards, and steering settings in `SharedPreferences`.
- **Smart Lifecycle & Back Controls** — Auto-pauses race and audio when backgrounded; pressing Back pauses the race or navigates cleanly back to the Home menu.

---

## Animated Power-Ups & Collectibles

Pick up dynamic power-ups on the highway to survive traffic surges and multiply your score:

<div align="center">

| Collectible / Power-Up | Animation | Effect |
| :---: | :---: | :--- |
| **Star Coin** | <img src="app/src/main/assets/star-coin.gif" alt="Star Coin" width="56" /> | Collect coins to unlock new garage vehicles and upgrades |
| **Nitro Boost** | <img src="app/src/main/assets/powerups/nitro.gif" alt="Nitro" width="56" /> | Blasts forward at hyper-speed with invulnerable surge |
| **Energy Shield** | <img src="app/src/main/assets/powerups/shield.gif" alt="Shield" width="56" /> | Absorbs an incoming collision without ending your run |
| **Coin Magnet** | <img src="app/src/main/assets/powerups/magnet.gif" alt="Magnet" width="56" /> | Automatically pulls nearby Star Coins toward your lane |
| **2x Multiplier** | <img src="app/src/main/assets/powerups/double.gif" alt="Double Score" width="56" /> | Doubles all points earned while active |
| **Slow Motion** | <img src="app/src/main/assets/powerups/slow.gif" alt="Slow Motion" width="56" /> | Slows down oncoming traffic for razor-sharp weaving |

</div>

---

## Animated Achievements & Awards

Unlock all **11 animated award badges** across runs, weather conditions, and milestones:

<div align="center">

| First Run | New Best | Score 100+ | Score 300+ | 1000m Distance | Level 5 |
| :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="app/src/main/assets/awards/first.gif" alt="First Run" width="64" /> | <img src="app/src/main/assets/awards/new-best.gif" alt="New Best" width="64" /> | <img src="app/src/main/assets/awards/s100.gif" alt="Score 100" width="64" /> | <img src="app/src/main/assets/awards/s300.gif" alt="Score 300" width="64" /> | <img src="app/src/main/assets/awards/d1000.gif" alt="1000m Distance" width="64" /> | <img src="app/src/main/assets/awards/lvl5.gif" alt="Level 5" width="64" /> |

| 10 Coins | 30 Coins | Smash 5 | All Power-Ups | Rain Master |
| :---: | :---: | :---: | :---: | :---: |
| <img src="app/src/main/assets/awards/c10.gif" alt="10 Coins" width="64" /> | <img src="app/src/main/assets/awards/c30.gif" alt="30 Coins" width="64" /> | <img src="app/src/main/assets/awards/smash5.gif" alt="Smash 5" width="64" /> | <img src="app/src/main/assets/awards/allpu.gif" alt="All Power-Ups" width="64" /> | <img src="app/src/main/assets/awards/rain.gif" alt="Rain Weather" width="64" /> |

</div>

---

## Garage Fleet (Playable Cars)

Choose from **7 distinct player vehicles** crafted in crisp SVG artwork:

<div align="center">

| Apex GT | Drift RX | F1 Apex | Gullwing | LMP Proto | Muscle V8 | Volt EV |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="app/src/main/assets/vehicles/player-apex-gt.svg" alt="Apex GT" width="54" /> | <img src="app/src/main/assets/vehicles/player-drift-rx.svg" alt="Drift RX" width="54" /> | <img src="app/src/main/assets/vehicles/player-f1-apex.svg" alt="F1 Apex" width="54" /> | <img src="app/src/main/assets/vehicles/player-gullwing.svg" alt="Gullwing" width="54" /> | <img src="app/src/main/assets/vehicles/player-lmp-proto.svg" alt="LMP Proto" width="54" /> | <img src="app/src/main/assets/vehicles/player-muscle-v8.svg" alt="Muscle V8" width="54" /> | <img src="app/src/main/assets/vehicles/player-volt-ev.svg" alt="Volt EV" width="54" /> |

</div>

---

## Highway Traffic & Obstacles

Weave past **32 unique traffic vehicles** (24 crisp SVG vehicles + 8 PNG classics) — from superbikes and pace cars to fire engines, fuel tankers, and stretch limos:

<div align="center">

| Superbike | City Taxi | Cobalt GT | Crimson Coupe | Emerald Tuner | Sunset Muscle | Violet Roadster |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="app/src/main/assets/vehicles/ob-superbike.svg" alt="Superbike" width="46" /> | <img src="app/src/main/assets/vehicles/ob-city-taxi.svg" alt="City Taxi" width="46" /> | <img src="app/src/main/assets/vehicles/ob-cobalt-gt.svg" alt="Cobalt GT" width="46" /> | <img src="app/src/main/assets/vehicles/ob-crimson-coupe.svg" alt="Crimson Coupe" width="46" /> | <img src="app/src/main/assets/vehicles/ob-emerald-tuner.svg" alt="Emerald Tuner" width="46" /> | <img src="app/src/main/assets/vehicles/ob-sunset-muscle.svg" alt="Sunset Muscle" width="46" /> | <img src="app/src/main/assets/vehicles/ob-violet-roadster.svg" alt="Violet Roadster" width="46" /> |

| Titanium Sedan | Charcoal SUV | Highway Patrol | Ambulance | Armored Van | Box Truck | Hazard Truck |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="app/src/main/assets/vehicles/ob-titanium-sedan.svg" alt="Titanium Sedan" width="46" /> | <img src="app/src/main/assets/vehicles/ob-charcoal-suv.svg" alt="Charcoal SUV" width="46" /> | <img src="app/src/main/assets/vehicles/ob-highway-patrol.svg" alt="Highway Patrol" width="46" /> | <img src="app/src/main/assets/vehicles/ob-ambulance.svg" alt="Ambulance" width="46" /> | <img src="app/src/main/assets/vehicles/ob-armored-van.svg" alt="Armored Van" width="46" /> | <img src="app/src/main/assets/vehicles/ob-box-truck.svg" alt="Box Truck" width="46" /> | <img src="app/src/main/assets/vehicles/ob-hazard-truck.svg" alt="Hazard Truck" width="46" /> |

| Fire Engine | School Bus | Fuel Tanker | Tow Truck | Rally Hatch | Cyber Pickup | VIP Limo |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="app/src/main/assets/vehicles/ob-fire-engine.svg" alt="Fire Engine" width="46" /> | <img src="app/src/main/assets/vehicles/ob-school-bus.svg" alt="School Bus" width="46" /> | <img src="app/src/main/assets/vehicles/ob-tanker-truck.svg" alt="Fuel Tanker" width="46" /> | <img src="app/src/main/assets/vehicles/ob-tow-truck.svg" alt="Flatbed Tow Truck" width="46" /> | <img src="app/src/main/assets/vehicles/ob-rally-hatch.svg" alt="Rally Hatch" width="46" /> | <img src="app/src/main/assets/vehicles/ob-cyber-pickup.svg" alt="Cyber Pickup" width="46" /> | <img src="app/src/main/assets/vehicles/ob-limo-stretch.svg" alt="VIP Stretch Limo" width="46" /> |

| Ice Cream Van | Midnight Wagon | Track Pace Car |
| :---: | :---: | :---: |
| <img src="app/src/main/assets/vehicles/ob-ice-cream-van.svg" alt="Ice Cream Van" width="46" /> | <img src="app/src/main/assets/vehicles/ob-drift-wagon.svg" alt="Midnight Wagon" width="46" /> | <img src="app/src/main/assets/vehicles/ob-formula-safety.svg" alt="Track Pace Car" width="46" /> |

</div>

---

## App Icon & Details

<div align="center">
<img src="app/src/main/res/drawable-nodpi/ic_launcher_foreground.png" alt="Apex Highway App Icon" width="110" />
</div>

| Property | Value |
| :--- | :--- |
| **App Name** | `Apex Highway` |
| **Package Name (`applicationId`)** | `com.apexhighway.game.boom` |
| **Minimum SDK** | Android 5.0 (API 21) |
| **Target / Compile SDK** | Android 14 (API 34) |
| **Main Activity** | `app/src/main/java/com/apexhighway/game/boom/MainActivity.kt` |

---

## Project Structure

```text
.
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/
│       │   ├── awards/*.gif                # 11 animated achievement badges
│       │   ├── powerups/*.gif              # 5 animated power-up sprites
│       │   ├── vehicles/*.svg              # 7 player cars + 24 obstacle vehicles
│       │   └── *.mp3 / *.wav / *.png / *.jpg / *.gif  # Audio, logo, road, coins & obstacles
│       ├── java/com/apexhighway/game/boom/
│       │   ├── MainActivity.kt             # Edge-to-edge Compose host & VSync frame loop
│       │   ├── assets/GameAssetCache.java  # Background SVG/PNG/GIF frame pre-decoder
│       │   ├── audio/SoundEngine.java      # Low-latency SoundPool + MediaPlayer + haptics
│       │   ├── data/GamePreferences.kt     # Persistent local progression & settings
│       │   ├── engine/HighwayEngine.kt     # Zero-allocation physics, biomes & spawners
│       │   ├── engine/HighwayRenderer.kt   # Hardware-accelerated Canvas renderer
│       │   ├── model/GameModels.kt         # 8 cars, 10 paints, 22 obstacles, 8 biomes, 10 awards
│       │   └── ui/                         # Jetpack Compose HUD, Garage, Awards & Settings
│       └── res/                            # Adaptive icons, bundled fonts, colors, strings, themes
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew / gradlew.bat
└── LICENSE
```

---

## Building & Running

### Android Studio
1. Open the project root in **Android Studio** (Koala or newer).
2. Allow Gradle sync to complete.
3. Connect an Android device or launch an emulator and click **Run**.

### Command Line
```bash
./gradlew assembleDebug
```
The debug APK is output to:
`app/build/outputs/apk/debug/app-debug.apk`

For release builds (`APK` / `AAB`), configure your own signing key in `app/build.gradle` or use **Build > Generate Signed Bundle / APK** in Android Studio.

---

## License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for the full text.
