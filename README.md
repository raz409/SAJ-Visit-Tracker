# SAJ Visit Tracker

Repository-ready Android Studio project and offline web dashboard.

## Android APK build (GitHub Actions)
1. Keep this repository structure intact at the repository root.
2. Open the Actions tab and run **Build SAJ Visit Tracker APK** (or push to `main`).
3. Open the successful run and download the `SAJ-Visit-Tracker-debug-apk` artifact.
4. Extract the artifact ZIP and install `app-debug.apk` on the Android phone.

## Android project
The Android Gradle project is at the repository root. The `app/` module contains the application source.
Requires JDK 17, Android Gradle Plugin 8.7.3, Kotlin Android plugin 2.0.21, and Gradle 8.9.

## Web dashboard
Open `web/index.html` in a browser. Import a JSON export from the Android app to review approximate stops and export CSV or print to PDF.

## Privacy and limitations
GPS samples are stored locally in the app's SQLite database. No cloud upload or live web sync is implemented. Stop detection is approximate and must be reviewed before use in official reporting. Background tracking depends on Android permissions and device battery-management settings.
