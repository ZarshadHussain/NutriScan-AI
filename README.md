# NutriScan 🥗

NutriScan is an Android app that scans food using the camera and shows
nutrition information using Google Gemini AI.

## Features
- Signup and Login (Firebase Authentication)
- Scan food with camera and get AI nutrition analysis (Gemini)
- Scan history with delete option
- Weekly nutrition summary
- User profile
- Food image verification using Google ML Kit image labeling

## Tech Stack
- Java, Android Studio
- Firebase Authentication
- Google Gemini API
- Google ML Kit (Image Labeling)
## Setup
1. Clone the repository
2. Add your own `google-services.json` in the `app/` folder
3. Add your Gemini API key in `local.properties`:
   `GEMINI_API_KEY=your_key_here`
4. Sync Gradle and run the app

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
Zarshad Hussain