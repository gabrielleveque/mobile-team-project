# HabitFlow — Kotlin Jetpack Compose frontend

This is an interactive **frontend prototype** for the HabitFlow university team project.

## Set up in Android Studio

1. Open Android Studio → **New Project** → **Empty Activity** (Jetpack Compose).
2. Project name: `HabitFlow`; package name: `com.example.habitflow`.
3. Choose **Minimum SDK 26** or higher (the code uses `java.time.LocalDate`).
4. Replace `app/src/main/java/com/example/habitflow/MainActivity.kt` with the included `MainActivity.kt`.
5. Ensure the generated app module has Compose Material 3 and Activity Compose dependencies (the standard Empty Activity Compose template includes these).
6. Sync Gradle and run on your emulator/Android phone.

## Working in this prototype

- Login/register **demo interface** (enters app locally, no real auth)
- Home screen with progress summary
- Mark/unmark today's habits
- Add, edit and delete habits (in memory)
- View habit streaks, 7-day completion bars and consistency percentage
- Edit profile display name and sign out of demo
- Material 3 navigation and theme

## Not implemented yet

- Firebase real account creation/login and user-specific data access
- Room or Firestore persistence (data resets when app process restarts)
- Notifications/reminders
- Real account management/server validation

## Core logic for future backend integration

Keep the UI composables, but replace the in-memory `mutableStateListOf` with a ViewModel exposing state from a Room repository. Associate each stored habit and completion with the authenticated user's UID; ensure database access is isolated per user. Streak and weekly progress calculations are already written in Kotlin.

## Notes

Designed for a standard Kotlin + Jetpack Compose + Material3 Empty Activity project. No external paid API is needed for this frontend. The supplied source is not an APK.
