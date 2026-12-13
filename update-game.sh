#!/usr/bin/env bash
# Rebuilds the TypeScript game in ./web-game and copies it into the Android assets.
# Run this every time you change the game code, then rebuild the app in Android Studio.
set -euo pipefail
cd "$(dirname "$0")/web-game"
[ -d node_modules ] || npm install
npm run lint
npm run build
DEST="../app/src/main/assets"
rm -rf "$DEST"
mkdir -p "$DEST"
cp -r dist/. "$DEST"/
rm -f "$DEST/og-preview.jpg"   # web-only share image, not needed in the app
echo "Game copied to app/src/main/assets. Now press Run in Android Studio."
