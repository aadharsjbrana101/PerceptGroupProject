# Percept — Interactive Cognitive Experiment Application

A Kotlin & Jetpack Compose Android application offering four offline-first cognitive experiments: **Reaction Test**, **Memory Challenge**, **Focus Finder**, and **Pattern Recognition** — complete with onboarding/auth, difficulty tiers, local persistence, history filtering/comparison, and a performance analytics dashboard.

## Project Team (Group 4)
- **Aadhar SJB Rana**
- **Aman Man Shrestha**
- **Sashank Shilpakar**
- **Prashna Poudel**

## Tech Stack & Architecture
- **Language / UI**: Kotlin 2.3.0, Jetpack Compose (BOM `2025.12.00`), Material 3
- **Navigation**: Navigation Compose `2.8.9`
- **State Management**: MVVM (`ViewModel` + `StateFlow` / `collectAsStateWithLifecycle`)
- **Build**: AGP `9.5.3`, `minSdk 31`, `compileSdk / targetSdk 37`, Java 11
- **Persistence**: Offline-first `SharedPreferences` + JSON via `LocalStorageStore` (`AuthRepository` & `UserRepository` interfaces follow the clean Repository/ViewModel pattern taught in `C39A` so Firebase Auth & Realtime Database can be plugged in directly once `app/google-services.json` is added).

### Package Layout
```text
com.example.percept/
├── domain/       # ReactionScorer, MemoryChallengeGenerator, FocusFinderGenerator, PatternGenerator
├── model/        # AuthModels, DashboardModels, ExperimentModels (Catalog & Result), UserProfile, UserSettings
├── navigation/   # PerceptRoute, PerceptNavGraph
├── repository/   # AppContainer, AuthRepository, UserRepository, LocalStorageStore
├── ui/
│   ├── components/  # PerceptScaffold (background, top bar, bottom bar), PerceptCards, PerceptTextField
│   ├── screens/     # splash, auth, dashboard, experiments, results, history, analytics, profile, settings
│   └── theme/       # Color, Theme (OLED Dark / Deep Navy / High Contrast), Type
└── viewmodel/    # One ViewModel per screen / experiment flow
```

## Demo Credentials (Offline Mode)
- **Email**: `alex.chen@student.university.edu`
- **Password**: `Percept123!`
- Or tap **Quick Start** on the login screen for immediate offline guest access.
- Newly registered accounts are persisted locally with SHA-256 hashed passwords.

## 9-Week Sprint Summary & Backlog Coverage
Covers all **74 user stories (`US-001`–`US-074`)** and **20 use cases (`UC-01`–`UC-20`)** from the project planning workbook. Each sprint runs 1 week starting **Sunday, November 15, 2026** through **Saturday, January 16, 2027**:

| Week | Sprint Schedule | Branch | Sprint Focus | Key Deliverables | Story / Use Case Coverage |
|------|----------------|--------|--------------|------------------|---------------------------|
| 1 | Nov 15 – Nov 21, 2026 | `sprint-1-foundation-navigation` | Foundation & Navigation | Kotlin/Compose project setup, `PerceptNavGraph`, Splash/Login/Register/Forgot Password, Experiment Hub shell, `ExperimentResult` model | `US-001`–`US-010`, `UC-01`–`UC-03`, `UC-20` |
| 2 | Nov 22 – Nov 28, 2026 | `sprint-2-onboarding-profile` | Onboarding, Profile & Usability | Profile view/edit with validation, persistent local accounts (SHA-256 hashed), quick-start guest flow, reusable cards/buttons/templates, theme tokens | `US-001`–`US-020`, `UC-01` |
| 3 | Nov 29 – Dec 5, 2026 | `sprint-3-memory-challenge` | Memory Challenge | 3-round sequence observation/recall grid (3×3 → 4×4), hide-before-recall, Undo/Clear, randomized sequences, difficulty tiers, exact-match scoring | `US-021`–`US-030`, `UC-04`, `UC-05`, `UC-12` |
| 4 | Dec 6 – Dec 12, 2026 | `sprint-4-reaction-test` | Reaction Test | 5-trial visual stimulus test, variable randomized delay (1.0–4.2s), millisecond timing, false-start detection & penalty, fastest/average metrics, pause/resume | `US-031`–`US-038`, `UC-06`, `UC-07`, `UC-13` |
| 5 | Dec 13 – Dec 19, 2026 | `sprint-5-focus-finder` | Focus Finder | 3-round timed selective-attention grid (12/16/25 cells), clear target rule banner, randomized distractors, false-tap penalties, non-color-only labels (`C`/`P`/`T`/`A`) | `US-039`–`US-047`, `UC-08`, `UC-09`, `UC-12` |
| 6 | Dec 20 – Dec 26, 2026 | `sprint-6-pattern-recognition` | Pattern Recognition | 5-puzzle inductive reasoning generator (numeric steps, progressive, dual-rule, Fibonacci, shape cycles, symbol counts, symbol-number pairs), immediate rule feedback | `US-048`–`US-055`, `UC-10`, `UC-11`, `UC-12` |
| 7 | Dec 27, 2026 – Jan 2, 2027 | `sprint-7-results-history` | Results, History & Comparison | Immediate post-experiment results with trial breakdowns & score explanations, persistent History with module filters/sorting/delete confirmation, Latest vs Previous comparison | `US-056`–`US-068`, `UC-13`–`UC-17`, `UC-19` |
| 8 | Jan 3 – Jan 9, 2027 | `sprint-8-dashboard-analytics` | Performance Dashboard & Analytics | `PerformanceDashboardScreen` with time-range filter (7d / 30d / All), score progression line chart, per-module personal bests, strongest/recommended diagnostics, real streak & telemetry | `US-061`, `US-065`, `UC-15`, `UC-17` |
| 9 | Jan 10 – Jan 16, 2027 | `sprint-9-reliability-polish` | Reliability, Accessibility & Final Polish | Offline-first save error surfacing, `BackHandler` exit confirmations, rotation-safe game ViewModels, High Contrast / Deep Navy / OLED Dark theme wiring, accessibility labels, consecutive-day streak fix, fastest-latency reaction best fix, unit tests & docs | `US-069`–`US-074`, `UC-18`–`UC-20` |

## Optional Firebase Integration (Aligned with C39A)
The app currently runs **100% offline** with local persistence. To connect your team's Firebase project (`percept-4530a`):
1. Register package `com.example.percept` in Firebase Console and place your own `google-services.json` inside `app/`.
2. Add the Google Services plugin, `firebase-auth`, and `firebase-database` dependencies to `gradle/libs.versions.toml` and `app/build.gradle.kts`.
3. Add `FirebaseAuthRepository : AuthRepository` and `FirebaseUserRepository : UserRepository` implementations (mirroring `C39A`'s `UserRepoImpl`) and wire them in `AppContainer.kt`.

*(Note: `SettingsScreen` toggles for Session Reminders and Auto-Sync Telemetry store user preferences locally; background notifications and cloud sync require adding WorkManager / Firebase respectively.)*

## Build & Test
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

## Team Workflow & Documentation
- [TEAM_SETUP.md](TEAM_SETUP.md) — Git setup, Android Studio instructions, collaborator emails, and per-member task ideas
- [Percept_GitHub_Android_Studio_Guide.pdf](Percept_GitHub_Android_Studio_Guide.pdf) — Beginner-friendly PDF guide
- [docs/CONSULTATION_LOG.md](docs/CONSULTATION_LOG.md) — Weekly consultation notes, contributions, and repository reconciliation notes
