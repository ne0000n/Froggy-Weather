# Froggy Weather — Ессентуки

Android home-screen weather widget using the Google Weather Frog square image set.

## What it does
- Widget intended for a 4×3 home-screen area (launcher sizing may vary).
- Fixed location: Essentuki, Russia (44.0444, 42.8606).
- Current temperature and weather description from Open-Meteo.
- Imports Google Weather Frog square scenes during GitHub Actions build.
- Refreshes on first widget placement and approximately every two hours.

## Build APK without Android Studio
1. Upload all files from this project into the root of your GitHub repository `ne0000n/Froggy-Weather`.
2. Open the repository's **Actions** tab.
3. Enable workflows if GitHub asks.
4. Choose **Build Froggy Weather APK** → **Run workflow**.
5. When complete, open the run and download artifact `Froggy-Weather-debug`.
6. Extract the ZIP and install `app-debug.apk` on the phone.
7. Add widget: long-press home screen → Widgets → Froggy Weather.

## Important
The upstream image collection is a community-maintained archive of Google Weather Frog assets, not an official Google SDK. The app is an independent project and is not affiliated with Google. The current import script deliberately excludes separate foreground/midground/background layers and uses complete square scenes only. If upstream folder layout or filenames change, the GitHub Actions asset-import step may need adjustment.

Weather data: Open-Meteo (no API key). The widget uses approximate city-centre coordinates for Essentuki.
