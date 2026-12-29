# Kharcha — Offline Expense Tracker (Android APK)

100% offline Android app built with **Kotlin + Jetpack Compose (Material 3)**.
Zero `INTERNET` permission — every record stays strictly in your phone's private internal storage (`expenses.json`).

## Features
- **Categories:** Fun, Need, Travel
- **Persistent Totals:** Grand total and category-wise totals recalculate automatically from saved data
- **Date Picker:** Defaults to today, editable or selectable via Android DatePicker
- **History & Filter:** Filter by category and delete mistakes easily

## How to Build the `.apk` (No Android Studio Needed)
1. Create a new GitHub repository and upload all files from this folder (including `.github/workflows/build-apk.yml`).
2. Go to the **Actions** tab on GitHub.
3. Click **Build Android APK** → it runs automatically on push (or click **Run workflow**).
4. Once green, download **`ExpenseTracker-debug-apk`** from **Artifacts**.
5. Extract the zip and install `app-debug.apk` on your Android phone.

## Or Build Locally
Open this folder in **Android Studio** → **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
