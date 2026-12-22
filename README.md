# SAJ Visit Tracker — MVP source project

This is a starter Android Studio project plus an offline web dashboard.

## What is included
- Android foreground GPS tracking service.
- Automatic mode toggle: starts tracking when enabled and attempts to resume after device reboot.
- Manual Start/Stop controls remain available.
- Local SQLite storage on the phone.
- Location samples with timestamp, latitude, longitude and accuracy.
- Export location history as JSON.
- Offline web dashboard that imports the JSON and produces visit summaries, CSV (Excel-compatible) and printable PDF.

## Important limitations
- This is an MVP starter, not a Play Store-ready production release.
- Android background location permissions and battery settings vary by device. The app must be granted location permissions and allowed to run in the background.
- Automatic mode records GPS samples continuously while enabled (not just during office hours). Manual mode records only between Start and Stop. The current MVP records GPS samples. The dashboard groups nearby samples into approximate stops; it does not know whether a stop was a customer visit, lunch, traffic, or personal activity. You can edit/label visits in a future version.
- The web dashboard is offline and reads an exported JSON file. Phone-only storage means there is no live web sync.
- Location tracking can consume battery. Use it only when appropriate and keep tracking visible through the Android foreground-service notification.

## Build Android app
1. Install Android Studio (current stable) and Android SDK.
2. Open the `android` folder in Android Studio.
3. Let Gradle sync.
4. Connect an Android phone with USB debugging enabled.
5. Run the `app` configuration.
6. Grant location permissions. Start tracking from the app. Keep the persistent notification visible.
7. Use **Export JSON** to save a backup.

## Use the web dashboard
1. Open `web/index.html` in Chrome/Edge.
2. Click **Import JSON** and choose the exported file.
3. Choose a date range and export CSV or print/save as PDF.

## Privacy
The app stores samples in its local SQLite database. No server or cloud upload is implemented.

## Automatic mode behavior
Turn **Automatic Tracking ON** inside the app. It starts a visible foreground location service and stores GPS points locally. It attempts to resume after a device reboot if automatic mode remains enabled. Turn it OFF to stop automatic tracking. Android 11+ may require granting background location separately in system settings; device battery managers can still restrict background operation. This MVP does not promise uninterrupted tracking on every phone.

## Build APK using only an Android phone (GitHub Actions)
1. In Chrome on your phone, open https://github.com and create a free account or sign in.
2. Create a new **public** repository named `SAJ-Visit-Tracker` (public is needed only for the simplest free Actions setup; you can use private if your account has Actions minutes).
3. Upload the contents of this project ZIP to the repository, keeping the `.github` folder and its `workflows/build-apk.yml` file in the repository root.
4. Open the repository's **Actions** tab. Select **Build SAJ Visit Tracker APK** and tap **Run workflow** (or wait for the push build).
5. When the run finishes with a green check, open the run, scroll to **Artifacts**, and download `SAJ-Visit-Tracker-debug-apk`.
6. Extract the artifact ZIP on your phone and tap `app-debug.apk` to install. Android may ask you to allow installs from that browser/file manager.

Do not share repository credentials. A debug APK is suitable for personal testing, not Play Store publishing.
