# Habit Tracker API

Base URL: `http://localhost:8000`
(From the Android emulator use `http://10.0.2.2:8000`. On a real phone use your computer's local IP, e.g. `http://192.168.1.20:8000`.)

Interactive docs (Swagger): `http://localhost:8000/docs`

> **Status:** all endpoints below are implemented.

## Run it

```bash
docker compose up --build
```

A demo account is created at the first start: **`test` / `test123`**, with 7 habits and a history of
completions on the past days (streaks of 12, 7, 5 and 1 days, a broken streak, a new habit).
To reset it (dates are recomputed from today):

```bash
docker compose exec api python -m app.seed
```

## Authentication

Register, then log in to get a JWT. Send it on every protected request:

```
Authorization: Bearer <access_token>
```

Tokens last 7 days. Dates use the format `YYYY-MM-DD`.

## Endpoints

| Method | Path | Auth | Description |
|--------|------|:----:|-------------|
| GET | `/health` | No | Health check |
| POST | `/auth/register` | No | Create an account |
| POST | `/auth/login` | No | Get an access token |
| GET | `/auth/me` | Yes | Current user |
| GET | `/habits` | Yes | List my habits (with `completed_today`) |
| POST | `/habits` | Yes | Create a habit |
| GET | `/habits/{id}` | Yes | Get one habit |
| PUT | `/habits/{id}` | Yes | Update name/description/category |
| DELETE | `/habits/{id}` | Yes | Delete a habit and its history |
| POST | `/habits/{id}/complete` | Yes | Mark done (default: today) |
| DELETE | `/habits/{id}/complete?date=` | Yes | Undo a completion (default: today) |
| GET | `/habits/{id}/logs?start=&end=` | Yes | Completion dates, optional range |
| GET | `/habits/{id}/stats` | Yes | Streaks and total |

## Request / response examples

### POST `/auth/register` → 201
```json
// request
{ "username": "alice", "password": "secret1" }
// response
{ "id": 1, "username": "alice" }
```
Username 3-50 chars, password 6-72 chars. `409` if the username is taken.

### POST `/auth/login` → 200
```json
// request
{ "username": "alice", "password": "secret1" }
// response
{ "access_token": "eyJhbGciOi...", "token_type": "bearer" }
```
`401` if the credentials are wrong.

### POST `/habits` → 201
```json
// request
{ "name": "Read", "description": "20 pages before bed", "category": "Learning" }
// response
{
  "id": 1,
  "name": "Read",
  "description": "20 pages before bed",
  "category": "Learning",
  "created_at": "2026-12-01T01:10:26",
  "completed_today": false,
  "completed_dates": ["2026-11-29", "2026-11-30"]
}
```
Name 1-100 chars, description 0-500. `category` must be one of
`Personal` (default), `Health`, `Fitness`, `Learning`, `Mindfulness`, `Productivity`, `Social`, `Finance` (otherwise `422`).
`completed_dates` lists every day the habit was done (used by the app for streaks and stats).
`completed_today` uses the server's date: the app should rely on `completed_dates` and its own date instead.

### GET `/habits` → 200
Returns an array of the habit objects above.

### PUT `/habits/{id}` → 200
Send only the fields you want to change:
```json
{ "description": "30 pages" }
```

### DELETE `/habits/{id}` → 204
No body.

### POST `/habits/{id}/complete` → 201
The body is optional. Without it, today is used. Calling it twice for the same day is safe (no duplicate).
```json
// request (optional)
{ "date": "2026-11-30" }
// response
{ "id": 2, "date": "2026-11-30" }
```
`400` if the date is in the future.

### DELETE `/habits/{id}/complete?date=2026-11-30` → 204
`date` is optional (defaults to today). Does nothing (still `204`) if that day was not completed.

### GET `/habits/{id}/logs?start=2026-11-01&end=2026-11-30` → 200
```json
[ { "id": 3, "date": "2026-11-29" }, { "id": 2, "date": "2026-11-30" } ]
```

### GET `/habits/{id}/stats` → 200
```json
{ "current_streak": 3, "longest_streak": 5, "total_completions": 12 }
```
The current streak stays alive if you completed yesterday but not yet today.

## Errors

Errors always look like this:
```json
{ "detail": "Habit not found" }
```

| Code | Meaning |
|------|---------|
| 400 | Invalid value (e.g. future date) |
| 401 | Missing, invalid or expired token / wrong login |
| 404 | Habit not found (or belongs to another user) |
| 409 | Username already taken |
| 422 | Request body or parameters failed validation |

## Kotlin tip

Android blocks plain `http://` by default. For local development add to `AndroidManifest.xml`:

```xml
<application android:usesCleartextTraffic="true" ... >
```
Don't ship that in a production app; use HTTPS there.
