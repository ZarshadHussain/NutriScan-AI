# NutriScan 🥗

**AI-powered food scanner for Android.** Take a photo of your meal and get instant nutrition insights: calories, protein, carbs, fats, and a healthy-eating tip.

![Platform](https://img.shields.io/badge/Platform-Android-green)
![Language](https://img.shields.io/badge/Language-Java-orange)
![Firebase](https://img.shields.io/badge/Backend-Firebase-yellow)
![AI](https://img.shields.io/badge/AI-Gemini-blue)

## Overview

NutriScan helps users track what they eat without manual data entry. The app first verifies on-device that the photo contains food (Google ML Kit), then sends it to Google Gemini for a detailed nutrition breakdown. Every scan can be saved to a personal history and summarized in a weekly dashboard.

## Features

- **Authentication:** Signup and login with Firebase Authentication
- **Food Scanning:** Capture a photo with the camera or pick one from the gallery
- **On-device Food Check:** ML Kit image labeling confirms the photo contains food, and works offline
- **AI Nutrition Analysis:** Gemini returns food name, serving size, calories, protein, carbs, fats and a health tip
- **Scan History:** Save scans to Firestore and delete them when needed
- **Weekly Dashboard:** Summary of your weekly nutrition with charts
- **Profile:** Manage your account and daily calorie goal

## Tech Stack

| Area | Technology |
|------|------------|
| Language | Java |
| IDE | Android Studio |
| Authentication | Firebase Authentication |
| Database | Cloud Firestore |
| AI Analysis | Google Gemini API |
| On-device ML | Google ML Kit (Image Labeling) |
| Networking | OkHttp |
| Charts | MPAndroidChart |
| Min SDK | 24 (Android 7.0) |

## Project Structure

```
app/src/main/java/com/example/nutriscan/
├── LoginActivity.java      # Email login
├── SignupActivity.java     # Account creation
├── HomeActivity.java       # Dashboard and navigation
├── ScanActivity.java       # Camera/gallery, ML Kit check, Gemini analysis
├── GeminiHelper.java       # Gemini API requests
├── HistoryActivity.java    # Saved scans list
├── HistoryAdapter.java     # RecyclerView adapter
├── ScanItem.java           # Scan data model
├── WeeklyActivity.java     # Weekly summary
└── ProfileActivity.java    # User profile
```

## Getting Started

### Prerequisites
- Android Studio (latest version)
- A Firebase project with Authentication (Email/Password) and Firestore enabled
- A Google Gemini API key from [Google AI Studio](https://aistudio.google.com/apikey)

### Setup

1. Clone the repository
   ```bash
   git clone https://github.com/ZarshadHussain/NutriScan-AI.git
   ```
2. Open the project in Android Studio
3. Download `google-services.json` from your Firebase console and place it in the `app/` folder
4. Add your Gemini API key to `local.properties` (this file is git-ignored):

GEMINI_API_KEY=your_key_here

5. Sync Gradle and run the app on an emulator or device

> **Note:** `google-services.json` and `local.properties` are intentionally excluded from the repository to keep secrets private.

## Screenshots

| Home | Scan | History |
|------|------|---------|
| ![Home](screenshots/home.png) | ![Scan](screenshots/scan.png) | ![History](screenshots/history.png) |

## Development Plan

| Day | Work |
|-----|------|
| 1 | Project setup and Signup |
| 2 | Login |
| 3 | Home screen |
| 4 | Food scan with Gemini AI |
| 5 | History |
| 6 | Weekly summary and Profile |
| 7 | Testing and polish |

5. Sync Gradle and run the app on an emulator or device

> **Note:** `google-services.json` and `local.properties` are intentionally excluded from the repository to keep secrets private.

## Screenshots

| Home | Scan | History |
|------|------|---------|
| ![Home](screenshots/home.png) | ![Scan](screenshots/scan.png) | ![History](screenshots/history.png) |

## Development Plan

| Day | Work |
|-----|------|
| 1 | Project setup and Signup |
| 2 | Login |
| 3 | Home screen |
| 4 | Food scan with Gemini AI |
| 5 | History |
| 6 | Weekly summary and Profile |
| 7 | Testing and polish |

## Author

**Zarshad Hussain**
GitHub: [@ZarshadHussain](https://github.com/ZarshadHussain)