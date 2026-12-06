# University Application

A modern, offline-first Android app for university students to manage their campus life — courses, weekly schedule, scores, attendance, and profile — in one place. Built with Jetpack Compose and Material 3.

## Overview

**Use case:** A student signs in once (onboarding/landing), then uses the app as their daily campus companion:
- See the campus at a glance (slider, daily motivation, GPA/credits/attendance summary, upcoming classes)
- Browse the course catalog, read details, and register/unregister (with offline-safe behavior)
- Check a weekly timetable and see which class is "in session now"
- Review subject scores and attendance history on a green/red calendar grid
- Manage profile and preferences (dark mode)

The app works fully offline: all academic data is stored locally in SQLite and seeded on first launch. Network images (Unsplash) load when connectivity is available and degrade gracefully to shimmer placeholders when the phone is offline — no crashes.

## Screenshots

| Home | Courses | Schedule |
|:---:|:---:|:---:|
| <img src="screenshots/home%20screen.jpg" width="250" alt="Home screen"/> | <img src="screenshots/courses%20screen.jpg" width="250" alt="Courses screen"/> | <img src="screenshots/schedules%20screen.jpg" width="250" alt="Schedule screen"/> |

| Scores | Attendance | Profile |
|:---:|:---:|:---:|
| <img src="screenshots/scores%20screen.jpg" width="250" alt="Scores screen"/> | <img src="screenshots/attendees%20screen.jpg" width="250" alt="Attendance screen"/> | <img src="screenshots/profile%20screen.jpg" width="250" alt="Profile screen"/> |

## Screens

| Screen | Purpose |
|---|---|
| **Landing** | Animated welcome screen with branding and "Get Started" onboarding |
| **Home / Dashboard** | Greeting + avatar, campus image slider, rotating quote card, animated GPA/credits/attendance stats, upcoming-classes list, quick actions |
| **Courses** | Search and filter (All / Registered / Available), course cards with seat availability, navigation to detail |
| **Course Detail (Enrollment)** | Hero image, full description, instructor card, room/seat info, register/unregister action (guarded when offline) |
| **Weekly Schedule** | Day picker, weekly hours summary, timeline of classes sorted by time, "In session now" indicator |
| **Scores & Attendance** | Per-course selector, overall grade and attendance summary, animated score bars, monthly calendar (green = present, red = absent, today outlined) |
| **Profile** | Student info, bio, academic/contact details, dark-mode toggle, refresh data, sign out |

## Architecture

The app follows a simple, pragmatic **MVVM** structure appropriate for a single-module Compose app:

```
UI (Compose Screens)
        │  observes StateFlow
        ▼
   AppViewModel  ── exposes UI state (student, courses, scores, attendance, online, dark mode)
        │
        ▼
UniversityRepository  ── reads/writes local data
        │
        ▼
SQLite (SQLiteOpenHelper) + SharedPreferences
```

### Layers

- **UI (`ui/screens`, `ui/components`, `ui/navigation`, `ui/theme`)**
  - Jetpack Compose + Material 3.
  - `AppNavGraph` owns navigation: a landing route and a main scaffold with a modern floating pill bottom bar (5 tabs) plus a detail route (`course/{courseId}`) with slide transitions.
  - Reusable components: offline banner, animated counters, press-scale interaction, network image with shimmer fallback.

- **State (`ui/AppViewModel.kt`)**
  - `AndroidViewModel` holding app state as `StateFlow`.
  - Loads student/courses/scores/attendance from the repository on a background coroutine.
  - Handles registration toggles, dark-mode preference (persisted via `SharedPreferences`), and onboarding state.
  - Monitors connectivity via `ConnectivityManager.NetworkCallback` and exposes `isOnline` so the UI can warn without blocking local features.

- **Data (`data/`)**
  - `Models.kt` — domain models (`Student`, `Course`, `ScoreItem`, `AttendanceRecord`, `AttendanceStatus`, `Quote`).
  - `SeedData.kt` — realistic sample data (Horizon International University, courses, scores, quotes, Unsplash images).
  - `UniversityRepository.kt` — single source of truth over a local SQLite database (`SQLiteOpenHelper`). Creates tables and seeds data on first run; generates a deterministic 12-week attendance history per course.

### Data flow (example: registration)

1. User taps **Register** on the Course Detail screen.
2. Screen calls `viewModel.toggleRegister(course)` (enabled only when online).
3. ViewModel updates the row in SQLite via `UniversityRepository`, then reloads courses on `Dispatchers.IO` and publishes fresh state.
4. Compose recomposes the Courses list and Detail screen from the updated `StateFlow`.

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3 (custom indigo/cyan theme, light & dark)
- **Navigation:** Navigation Compose (nested graph + bottom bar, animated transitions)
- **Architecture:** MVVM (`ViewModel` + `StateFlow`)
- **Local storage:** SQLite via `SQLiteOpenHelper` (seeded on first launch)
- **Images:** Coil (`AsyncImage`) with crossfade and offline-safe shimmer fallback
- **Async:** Kotlin Coroutines
- **Min SDK:** 24 · **Target/Compile SDK:** 36+

## Project structure

```
app/src/main/java/com/example/universityapp/
├── MainActivity.kt
├── data/
│   ├── Models.kt
│   ├── SeedData.kt
│   └── UniversityRepository.kt
└── ui/
    ├── AppViewModel.kt
    ├── CollectState.kt
    ├── components/Components.kt
    ├── navigation/AppNavGraph.kt
    ├── screens/
    │   ├── LandingScreen.kt
    │   ├── HomeScreen.kt
    │   ├── CoursesScreen.kt
    │   ├── CourseDetailScreen.kt
    │   ├── ScheduleScreen.kt
    │   ├── ScoresScreen.kt
    │   └── ProfileScreen.kt
    └── theme/ (Color.kt, Theme.kt, Type.kt)
```

## Offline behavior

- Courses, scores, attendance, and profile are read from the local SQLite database — available with no network.
- A connectivity watcher updates an `isOnline` state; an **offline banner** is shown on data screens.
- Registration is disabled while offline (with a clear message) to avoid inconsistent state; browsing remains fully functional.
- Remote images fail gracefully (shimmer placeholder) instead of crashing or leaving blank gaps.

## Build & run

```bash
./gradlew assembleDebug
```

Install the generated APK from `app/build/outputs/apk/debug/app-debug.apk` on a device or emulator (Android 7.0+).

## Notes

- Sample data (student, courses, scores, attendance) is seeded locally for demo purposes; no backend is required.
- Images are loaded from Unsplash and require internet access; the app remains usable without it.
- Dark mode can be toggled from the Profile screen and is applied across the whole app, including system bars.
