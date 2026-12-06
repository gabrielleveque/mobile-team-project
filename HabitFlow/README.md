# HabitFlow — Kotlin Jetpack Compose frontend

This is an interactive **frontend prototype** for the HabitFlow university team project.

## Set up in Android Studio

1. Android Studio → **File → Open** → select this `HabitFlow_Frontend` folder.
2. Wait for the Gradle sync to finish.
3. Pick an emulator or a phone and press **Run ▶**.

The source lives in `app/src/main/java/com/example/habitflow/MainActivity.kt` (min SDK 26, compile/target SDK 37).

## Working in this prototype

- Login/register **demo interface** with the backend rules (username 3–50 chars, password 6–72 chars), no real auth yet
- Home screen with progress summary
- Mark/unmark today's habits
- Add, edit and delete habits (in memory)
- View habit streaks, 7-day completion bars and consistency percentage
- Profile shows the username, sign out of demo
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
