# Sonora — 120 Hz Frosted-Glass Android Album Recommender

Native **Kotlin + Jetpack Compose** Android app engineered for **locked 120 Hz, zero-stutter glassmorphism** on the Samsung Galaxy S23 (Snapdragon 8 Gen 2, Android 14+).

## How to Get the Installable `.apk`

### Option A: Zero-Install Cloud Build (GitHub Actions — ~3 mins)
1. Create a new GitHub repository and upload this folder (keep `.github/workflows/build-apk.yml`).
2. Open the **Actions** tab → click **Build Sonora Android APK** → **Run workflow**.
3. When finished, download **Sonora-debug-apk** from the Artifacts section directly on your Galaxy S23 and install it.

### Option B: Build Locally in Android Studio
1. Open this folder in **Android Studio Ladybug / Meerkat+**.
2. Wait for Gradle Sync, then click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
3. Copy `app/build/outputs/apk/debug/app-debug.apk` (or build a `release` APK for maximum R8 + 120 Hz performance) to your S23.

## Optional: Connect Your Real Spotify Developer App
1. Go to https://developer.spotify.com/dashboard and create an app.
2. Add Redirect URI: `sonora://callback`
3. Paste your Client ID into `SpotifyConfig.CLIENT_ID` in `app/src/main/java/com/sonora/app/data/SpotifyAuthManager.kt` (or leave blank to use the built-in Demo Link right away).

## 120 Hz Zero-Stutter Optimizations Included
- **Display Mode Lock (`MainActivity.kt`)**: Requests the highest refresh rate (120 Hz) supported by the S23 display.
- **GPU-Accelerated Blur (`Haze` on API 31+ `RenderEffect`)**: Real frosted glass rendered on the Adreno 740 GPU without CPU bitmap blitting.
- **Compose Stability (`@Immutable` models + keyed `LazyColumn`)**: Prevents unnecessary recompositions during fast 120 Hz flings.
- **Coil Async Image Pipeline**: Memory + disk caching with hardware bitmaps enabled.
- **Shared-Element Transitions**: Compose `SharedTransitionLayout` smoothly morphs album covers into the IMDb/Letterboxd-style info page.
