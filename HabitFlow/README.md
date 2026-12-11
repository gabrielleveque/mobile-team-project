# HabitFlow — Android app (Kotlin, Jetpack Compose)

Android client of the HabitFlow backend (`../backend`, FastAPI).

## Run the demo

1. Start the backend (from `backend/`):
   ```bash
   docker compose up --build
   ```
   Check http://localhost:8000/health returns `{"status":"ok"}`.
2. Open this `HabitFlow` folder in Android Studio and press **Run ▶**.
3. On the login screen, tap **⚙ Server settings** (bottom) to set the backend address:
   - Android emulator: `http://10.0.2.2:8000` (default)
   - Real phone on the same Wi-Fi: `http://<computer IP>:8000` (macOS: `ipconfig getifaddr en0`)
   - Real phone by USB: run `adb reverse tcp:8000 tcp:8000`, then use `http://127.0.0.1:8000`
4. Sign in with the demo account **`test` / `test123`** (habits with streaks already filled in),
   or create your own account. The session is kept between launches.
   Reset the demo account: `docker compose exec api python -m app.seed` (in `backend/`).

## What works

- Register / sign in / sign out with the backend (JWT)
- Create, edit (name, category from a fixed list, description) and delete habits
- Check / uncheck today's habits (the phone's date is sent to the server)
- Streaks, 7-day progress and consistency (computed from `completed_dates`)
- Errors from the server are shown (wrong password, username taken, server unreachable)

## Code map

- `data/Api.kt`: small HTTP client (HttpURLConnection + org.json, no extra library)
- `ui/HabitFlowViewModel.kt`: app state + calls to the backend, token kept in SharedPreferences
- `ui/screens/*`, `ui/components/*`: Compose screens
- `model/`: `Habit`, validation rules shared with the backend
