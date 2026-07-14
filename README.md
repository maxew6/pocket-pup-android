# Pocket Pup 🐕

Pocket Pup is a production-grade Android application featuring a digital pet dog that lives as an interactive overlay on top of your phone screen. The pet reacts to your phone's battery percentage and allows for various interactions.

## Features
- **Interactive Overlay:** A small animated dog that appears over other applications.
- **Battery Reactions:** The dog's emotions and behavior change based on your device's battery level.
- **Interactions:** Feed, greet, walk, run, or put your pet to sleep.
- **Persistence:** Remembers your pet's name, settings, and last position.
- **Notifications:** Alerts you when your pet is getting tired due to low battery.

## Architecture
This project follows **Clean Architecture** principles with a focus on testability and separation of concerns:
- **Domain Layer:** Core business logic, state machine, and repository interfaces (framework-independent).
- **Data Layer:** Repository implementations, battery monitoring, and DataStore persistence.
- **Overlay Layer:** Foreground service and WindowManager logic for the interactive pet.
- **Feature Layer:** Jetpack Compose UI for the main application and settings.

## Technology Stack
- **Kotlin** & **Coroutines/StateFlow**
- **Jetpack Compose** for UI
- **Hilt** for Dependency Injection
- **DataStore Preferences** for persistence
- **Foreground Service** & **WindowManager** for the overlay
- **GitHub Actions** for CI/CD and APK generation

## Permissions
- `SYSTEM_ALERT_WINDOW`: Required to display the pet overlay over other applications.
- `FOREGROUND_SERVICE`: Required to keep the pet active while the app is in the background.
- `POST_NOTIFICATIONS`: Required to send low-battery alerts (Android 13+).

## Getting Started
1. Clone the repository.
2. Open in Android Studio (Iguana or newer recommended).
3. Build and run the `app` module on an emulator or physical device.
4. Grant the requested overlay and notification permissions.
5. Tap "Start Pet" to bring your Pocket Pup to life!

## Testing
Run unit tests via Gradle:
```bash
./gradlew testDebugUnitTest
```

## CI/CD
GitHub Actions is configured to automatically lint, test, and build a debug APK on every push to the `main` branch. The APK can be downloaded from the "Actions" tab in the GitHub repository.

---
Developed with the **Elite Software Orchestrator** skill for Manus.
