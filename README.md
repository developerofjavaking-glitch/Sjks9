# Apex Highway — Android Studio project

A native Android shell (Java) that runs your TypeScript/React game offline inside a WebView.

```
ApexHighwayAndroid/
├── app/                      Android app (Java)
│   └── src/main/
│       ├── java/com/noman/apexhighway/MainActivity.java
│       ├── assets/           <- the BUILT game (index.html, JS, images, audio, fonts)
│       └── res/              icons, theme, strings
├── web-game/                 <- your full TypeScript game source (Vite + React)
├── update-game.sh / .bat     rebuild game and copy into app/assets
├── build.gradle, settings.gradle, gradlew ...
```

## Run it (first time)

1. Install **Android Studio** (Koala or newer). Open this folder with **File > Open**.
2. Let Gradle sync (it downloads Gradle 8.7 and the Android SDK 34 pieces if missing).
3. Plug in a phone with USB debugging, or create an emulator, then press **Run**.

## Build an APK

- **Debug APK (for testing):** `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
  File: `app/build/outputs/apk/debug/app-debug.apk`
- **Release APK / AAB (for Play Store):** `Build > Generate Signed Bundle / APK`, create a keystore
  once and keep it safe — you need the same keystore for every future update.
- Command line: `./gradlew assembleDebug` (needs `ANDROID_HOME` set).

## Change the game, then update the app

Edit code in `web-game/src`, then run `./update-game.sh` (Windows: `update-game.bat`).
It type-checks, builds, and copies the result into `app/src/main/assets`. Press Run again.
Needs Node.js 18+.

To test the game quickly in a desktop browser while editing: `cd web-game && npm install && npm run dev`
and open http://localhost:3000.

## How it works

- `MainActivity` serves the files in `assets/` through `WebViewAssetLoader` at
  `https://appassets.androidplatform.net/`. Using a real https origin (instead of `file://`)
  makes `localStorage` saves, Web Audio and absolute paths like `/road.jpg` work reliably.
- Fonts are bundled (`@fontsource`), so the game works with no internet at all.
- Fullscreen immersive mode, notch support, portrait lock, screen stays on.
- The game pauses automatically when you leave the app (WebView `onPause`).
- Back button: first press pauses the race, a second press within 2 seconds exits.
- Save data (best score, coins, XP, settings) lives in the WebView's localStorage. It is wiped if
  the user clears app data or uninstalls.

## Useful tweaks

| What | Where |
| :--- | :--- |
| App name | `app/src/main/res/values/strings.xml` |
| Package name | `applicationId` and `namespace` in `app/build.gradle` (then rename the Java package folder) |
| Allow landscape | remove `android:screenOrientation="portrait"` in `AndroidManifest.xml` |
| Icon | replace PNGs in `res/mipmap-*` and `res/drawable-nodpi/ic_launcher_foreground.png` |
| Version for updates | `versionCode` / `versionName` in `app/build.gradle` |

## Known limits

- Not built or run on a device by the author of this zip (no Android SDK was available), so do a first
  test on your phone. The web assets were tested offline in a browser: no external requests, fonts and
  images load.
- Performance depends on the phone's WebView (Chrome engine). Keep "Android System WebView" updated.
