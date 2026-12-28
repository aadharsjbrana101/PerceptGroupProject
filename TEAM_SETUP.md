# Percept — Team Setup & Android Studio Guide

Step-by-step instructions for pulling **PerceptGroupProject**, opening it in Android Studio (Kotlin / Jetpack Compose), running it locally, and pushing your own commits to GitHub.

---

## 1. Prerequisites

- **Git** installed (`git --version`)
- **Android Studio** (latest stable — needed for AGP `9.5.3` / Gradle `9.6.0` / Kotlin `2.3.0`)
- **Android SDK Platform 37** (`compileSdk 37`, `targetSdk 37`, `minSdk 31` / Android 12+)
- **Collaborator access** on [`aadharsjbrana101/PerceptGroupProject`](https://github.com/aadharsjbrana101/PerceptGroupProject) (already accepted by `amanmanshrestha710-star`, `SASHANK1010`, and `Prashna1`)

---

## 2. Clone (Pull) the Project

### Option A — Terminal (Recommended)

```bash
git clone https://github.com/aadharsjbrana101/PerceptGroupProject.git
cd PerceptGroupProject
```

### Option B — Directly inside Android Studio

1. Open Android Studio.
2. From the Welcome screen, click **Get from VCS** (or **File → New → Project from Version Control...**).
3. Set **Repository URL** to:
   ```text
   https://github.com/aadharsjbrana101/PerceptGroupProject.git
   ```
4. Choose a local folder (avoid syncing build folders inside OneDrive/iCloud if possible) and click **Clone**.
5. Sign in with your GitHub account if prompted.

---

## 3. Configure Your Git Identity (One-Time Per Repo)

Run this **inside the `PerceptGroupProject` folder** so GitHub links every commit you make to your own profile and the repository's **Insights → Contributors** tab:

| Teammate | `user.name` | `user.email` (GitHub noreply) |
|---|---|---|
| **Aadhar SJB Rana** | `Aadhar SJB Rana` | `aadharsjbrana@gmail.com` *(or your GitHub noreply email)* |
| **Aman Man Shrestha** | `Aman Man Shrestha` | `241899644+amanmanshrestha710-star@users.noreply.github.com` |
| **Sashank Shilpakar** | `Sashank Shilpakar` | `212868780+SASHANK1010@users.noreply.github.com` |
| **Prashna Poudel** | `Prashna Poudel` | `225325963+Prashna1@users.noreply.github.com` |

Example (replace with your row above):

```bash
git config user.name "Aman Man Shrestha"
git config user.email "241899644+amanmanshrestha710-star@users.noreply.github.com"
```

Verify it saved properly:

```bash
git config user.name
git config user.email
```

---

## 4. Open & Sync in Android Studio

1. Click **Open** in Android Studio and select the cloned `PerceptGroupProject` root folder (the folder containing `settings.gradle.kts` and `app/`).
2. Trust the project when prompted.
3. Let **Gradle Sync** finish (first sync downloads Gradle `9.6.0` and project dependencies — make sure you have internet access).
   - Android Studio automatically generates `local.properties` pointing to your local Android SDK. **Do not commit `local.properties`.**
4. If prompted about a missing SDK, open **Tools → SDK Manager** and install:
   - **Android API 37** under **SDK Platforms**
   - Latest **Android SDK Build-Tools** and **Platform-Tools** under **SDK Tools**
5. If Gradle complains about the JDK version, open **File → Settings → Build, Execution, Deployment → Build Tools → Gradle** (on macOS: **Android Studio → Settings...**) and select Android Studio's bundled JDK (the project targets Java 11 bytecode compatibility via `compileOptions`).

---

## 5. Build, Test & Run

### Run Unit Tests & Build from Terminal

Windows (PowerShell / CMD):
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

macOS / Linux:
```bash
./gradlew testDebugUnitTest assembleDebug
```

### Run on an Emulator or Physical Device

1. Open **Tools → Device Manager** and create/start an emulator running **API 31 (Android 12) or higher** (or connect a USB device with Developer Options + USB Debugging enabled).
2. Select the `app` run configuration in the top toolbar and click **Run** (▶).
3. Sign in offline using either:
   - **Demo Email:** `alex.chen@student.university.edu`
   - **Demo Password:** `Percept123!`
   - Or tap **Quick Start** for immediate guest access.

---

## 6. How to Pull Future Updates & Push Changes

### Pull Future Updates Inside Android Studio (GUI)

1. Click the current branch name in Android Studio (top-left or bottom-right toolbar) and make sure you are on **`main`**.
2. Click **Git → Update Project...** (shortcut: `Ctrl+T` on Windows / `Cmd+T` on Mac).
3. Keep the default merge option and click **OK**.
4. Click **Sync Project with Gradle Files** (elephant icon) if dependencies changed.

### Commit & Push Inside Android Studio (GUI)

1. Click the branch name → **+ New Branch** → name it e.g. `feat/your-task-name` → **Create**.
2. Make your edits and run the app/tests.
3. Open the **Commit** tool window (`Alt+0` on Windows / `Cmd+0` on Mac).
4. Check **only** your intended files (leave `.idea/`, `.kotlin/`, and `local.properties` **unchecked**).
5. Enter a clear commit message and click **Commit and Push...** → **Push**.

### Terminal Workflow (Alternative)

Always start from the latest `main`:

```bash
# 1. Pull latest changes
git checkout main
git pull origin main

# 2. Create a feature branch for your task
git checkout -b feat/your-task-name

# 3. Make your changes and verify tests pass
# Windows:
.\gradlew.bat testDebugUnitTest
# macOS / Linux:
./gradlew testDebugUnitTest

# 4. Stage ONLY your project files (avoid .idea/ and .kotlin/)
git status
git add path/to/changed/files

# 5. Commit & push your branch
git commit -m "Describe what you changed"
git push -u origin feat/your-task-name
```

Then on GitHub:
1. Open a **Pull Request** from `feat/your-task-name` into `main`.
2. After review/checks, merge using **Create a merge commit** or **Rebase and merge** (avoid **Squash and merge** if you want every individual commit preserved in the **Insights → Contributors** graph).
3. Pull `main` again before starting your next task:
   ```bash
   git checkout main
   git pull origin main
   ```

---

## 7. Quick Task Ideas & Copy-Paste Commit Examples

After you finish editing the file(s) for a task, you can copy-paste the matching commands below (or paste just the commit message into Android Studio's **Commit** box):

### Aman Man Shrestha (`amanmanshrestha710-star`)

```bash
# Start branch
git checkout main && git pull origin main
git checkout -b test/experiment-viewmodels

# Commit 1
git add app/src/test/java/com/example/percept/ReactionTestViewModelTest.kt
git commit -m "Add ReactionTestViewModel unit tests for false starts and timing"

# Commit 2
git add app/src/test/java/com/example/percept/MemoryChallengeViewModelTest.kt
git commit -m "Add MemoryChallengeViewModel unit tests for undo, clear, and rounds"

# Commit 3
git add app/src/test/java/com/example/percept/FocusAndPatternViewModelTest.kt
git commit -m "Add unit tests for FocusFinder and PatternRecognition ViewModels"

# Commit 4
git add app/src/test/java/com/example/percept/ExperimentEnginesTest.kt
git commit -m "Expand boundary-case coverage in ExperimentEnginesTest"

# Push branch
git push -u origin test/experiment-viewmodels
```

### Sashank Shilpakar (`SASHANK1010`)

```bash
# Start branch
git checkout main && git pull origin main
git checkout -b test/history-analytics-ci

# Commit 1
git add app/src/test/java/com/example/percept/HistoryViewModelTest.kt
git commit -m "Add HistoryViewModel unit tests for filtering, sorting, and deletion"

# Commit 2
git add app/src/test/java/com/example/percept/PerformanceViewModelTest.kt
git commit -m "Add PerformanceViewModel unit tests for ranges, streaks, and bests"

# Commit 3
git add app/src/test/java/com/example/percept/PerceptRepositoryTest.kt
git commit -m "Add repository edge-case tests for empty storage and auth errors"

# Commit 4
git add .github/workflows/android.yml
git commit -m "Add GitHub Actions CI workflow to run debug unit tests on PRs"

# Push branch
git push -u origin test/history-analytics-ci
```

### Prashna Poudel (`Prashna1`)

```bash
# Start branch
git checkout main && git pull origin main
git checkout -b chore/ui-strings-hygiene

# Commit 1
git add .gitignore
git commit -m "Ignore .kotlin cache directory in git status"

# Commit 2
git add app/src/main/res/values/strings.xml app/src/main/java/com/example/percept/ui/screens/
git commit -m "Extract hardcoded auth and experiment labels into strings.xml"

# Commit 3
git add app/src/androidTest/java/com/example/percept/ExampleInstrumentedTest.kt
git commit -m "Add Compose accessibility and UI smoke checks"

# Commit 4
git add README.md
git commit -m "Link TEAM_SETUP.md and PDF guide from README Contributing section"

# Push branch
git push -u origin chore/ui-strings-hygiene
```

> **Tip:** Commit messages should clearly describe *what* changed and *why* — e.g. `"Fix streak reset when user skips a day"` instead of `"update"` or `"fix"`.

---

## 8. Common Issues & Fixes

| Issue | Fix |
|---|---|
| `SDK location not found` | Open the project once in Android Studio so it creates `local.properties` automatically, or set `sdk.dir=<path-to-Android-Sdk>` in `local.properties`. |
| `Could not find com.android.application:9.5.3` or Gradle sync fails | Update Android Studio to the latest stable version and click **File → Sync Project with Gradle Files**. |
| `git push` fails with authentication error | Sign in via GitHub Desktop, VS Code, or a Git Credential Manager / Personal Access Token (`repo` scope). |
| `.idea/` or `.kotlin/` shows up in `git status` | Do not stage them (`git add` only the files you intentionally edited). Add `.kotlin/` to `.gitignore` once merged. |
| Commits don't appear under your name on GitHub | Run `git config user.email` and confirm it matches the exact verified or noreply email shown in Section 3. |
