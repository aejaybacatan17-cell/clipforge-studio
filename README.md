# ClipForge Studio

Offline video editor. Runs fully in the browser engine; projects are stored in IndexedDB.

## Run in a browser
Open `www/index.html` (use HTTPS or localhost for best media support).

## Build the Android APK (no Android Studio needed)
1. Create a GitHub repository and upload everything in this folder (keep the `.github` folder).
2. Open the Actions tab and run "Build APK" (it also runs on every push to main).
3. When it finishes, download the `clipforge-apk` artifact, unzip it, and install `app-debug.apk` on your phone (allow installs from unknown sources).

## Notes
- Export records in real time, so keep the app open until it finishes.
- On Android, finished videos open the share sheet so you can save to Files, Gallery or send them.
- The debug APK is for testing. A release build needs a signing key.
