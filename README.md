# Tree Monitoring

An Android UI prototype, built with Kotlin and Jetpack Compose, for an app that helps farmers and field officers monitor trees and land plots.

> **Status: UI mockup.** Every screen runs on dummy data. There is no backend, no plant-recognition model and no real GPS measurement yet.

---

## What the prototype shows

- **Plant scan flow**: capture, analysing and result screens. The result is a random entry from the dummy tree list.
- **Tree records**: tree list, tree detail, DBH input and health history screens
- **Plot records**: plot list and detail, plus a GPS walk screen that adds a fixed 5 m per waypoint
- **Account flow**: onboarding, login, registration and profile screens

---

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Kotlin |
| UI Toolkit | Jetpack Compose + Material 3 |
| Architecture | Single Activity + Navigation Compose |
| State Management | ViewModel + StateFlow |
| Image Loading | Coil |
| Min SDK | Android 7.0 (API 24) |

---

## Project Structure

```
app/src/main/java/com/treemonitoring/
├── MainActivity.kt
├── navigation/          # Navigation routes and NavHost setup
├── ui/
│   ├── theme/           # Colors, typography, theme (light/dark)
│   ├── components/      # Reusable composables (BottomNavBar, TreeCard, etc.)
│   ├── onboarding/      # Onboarding screens
│   ├── auth/            # Login and registration
│   ├── dashboard/       # Main dashboard screen
│   ├── scan/            # Camera scan and detection results
│   ├── trees/           # Tree list, detail, DBH input, health history
│   ├── plots/           # Plot list, detail, GPS walk
│   └── profile/         # User profile and settings
└── data/
    └── dummy/           # Mock data for UI prototyping
```

---

## Screens

| Screen | Description |
|--------|-------------|
| Onboarding | 3-page intro with feature highlights |
| Login / Register | Mock sign-in and account creation forms |
| Dashboard | Stats overview, quick actions, recent activity |
| Scan Plant | Scan flow with a mock detection result |
| My Trees | List of saved trees with health badges |
| Tree Detail | Info, health status, and history timeline |
| DBH Input | Manual diameter/circumference entry |
| My Plots | List of measured plots |
| Plot Detail | Plot info, mini map, associated trees |
| GPS Walk | Simulated plot perimeter recording |
| Profile | User info; language and theme switches (not wired to the app yet) |

---

## Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34

### Setup

1. Clone the repository
   ```bash
   git clone https://github.com/mardiansyahgunting1314/tree-monitoring.git
   ```

2. Open the project in Android Studio

3. Sync Gradle and run on emulator or device

---

## Localization

String resources exist for English (`values/`) and Indonesian (`values-in/`), but the screens still use hardcoded English text, so the language switch has no visible effect yet.

---

## Design Specification

Detailed design documentation is available at:
[`docs/superpowers/specs/2026-07-19-tree-monitoring-app-design.md`](docs/superpowers/specs/2026-07-19-tree-monitoring-app-design.md)

---

## Contributing

This project is currently in the mockup phase. Design feedback and UI suggestions are welcome.
