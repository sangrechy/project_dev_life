# Dev Life — LeetCode, GitHub & Notes Android Hub

[![Latest Release](https://img.shields.io/github/v/release/sangrechy/project_dev_life?style=for-the-badge&logo=github)](https://github.com/sangrechy/project_dev_life/releases/latest)
[![Platform](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/sangrechy/project_dev_life)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://github.com/sangrechy/project_dev_life)

A native Android developer hub and home-screen widget suite built with **Kotlin**, **Jetpack Compose**, **RemoteViews**, and **WorkManager** — combining live **LeetCode & GitHub telemetry**, an **Offline Problem Bank**, a **GitHub-backed Notes Vault (`res/`)**, and **customizable glassmorphic home-screen widgets**.

---

## 📸 Screenshots

<p align="center">
  <img src="docs/screenshots/01_home.png" alt="Home Dashboard" width="19%" />
  <img src="docs/screenshots/02_problems.png" alt="Offline Problem Bank" width="19%" />
  <img src="docs/screenshots/03_notes.png" alt="Notes Vault" width="19%" />
  <img src="docs/screenshots/04_widgets.png" alt="Widget Gallery" width="19%" />
  <img src="docs/screenshots/05_settings.png" alt="Settings & Repositories" width="19%" />
</p>

| Home Dashboard | Offline Problem Bank | Notes Vault (`res/`) | Widget Gallery (`x*2` / `x*3`) | Separate Repo Settings |
| :---: | :---: | :---: | :---: | :---: |
| Live LeetCode & GitHub gauges, 12-month heatmaps & topic cloud | Offline problems with per-problem notes & GitHub sync | Subject flashcards & full `.md` / `.pdf` / `.docx` file manager | Height-locked circle widgets, heatmaps & edge-to-edge positioning | Common GitHub username with separate Problems & Notes repos/tokens |

*(All 5 screenshots are uniform `1080 × 2400` captures.)*

---

## 📥 Download & Install

- **GitHub Releases**: [Releases · sangrechy/project_dev_life](https://github.com/sangrechy/project_dev_life/releases)
- **Latest Pre-built APK in Repo**: [`release/dev-life-v2.1.3.apk`](release/dev-life-v2.1.3.apk)

---

## ✨ Features

- **Home Insights (LeetCode & GitHub)**:
  - **LeetCode 3/4 Circular Gauge**: Total solved count with Easy / Medium / Hard proportional arcs, 12-month swipeable submission heatmap, and Skills & Topics cloud.
  - **GitHub Activity Radar & Heatmap**: 4-quadrant spider chart (Commits, PRs, Issues, Reviews) and emerald 52-week contribution heatmap.

- **Offline Problem Bank**:
  - Browse, search, filter, and cache LeetCode problems offline with per-problem notes and GitHub repository backup/sync.

- **Notes Vault (`res/` Hierarchical File Manager)**:
  - Syncs directly with a dedicated Notes GitHub repository (rooted at `res/`).
  - Top-level subject folders display as **Subject Flashcards**; tap to navigate full folder hierarchies with breadcrumbs and search.
  - **Read + Edit**: Built-in dark Markdown reader & editor with GitHub push, native in-app PDF renderer, DOCX text preview, image viewer, file upload, and external open via `FileProvider`.

- **Customizable Home-Screen Widgets & Wallpaper Studio**:
  - Height-locked **`x*2`** and **`x*3`** LeetCode & GitHub Circle widgets (horizontal-only resize so expanding width never shifts height), edge-to-edge D-pad/drag positioning, individual/combined heatmaps, and custom/preset glassmorphic wallpapers.

- **Clean Account & Token Separation**:
  - One shared **GitHub username** in Settings with separate repository and Personal Access Token (PAT) fields for **Problems** and **Notes**.

---

## 🛠️ Building From Source

### Prerequisites
- Android Studio Ladybug / Meerkat or Android SDK (API 36)
- Java 17+

### Command Line
```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build Release APK
./gradlew assembleRelease

# Install Debug APK on connected device / emulator
./gradlew installDebug
```
