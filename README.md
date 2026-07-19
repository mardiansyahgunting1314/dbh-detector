# Tree Monitoring

A native Android application built with Kotlin and Jetpack Compose that empowers farmers and field extension officers to monitor trees, identify plant species, assess plant health, record DBH measurements, and measure land plots using GPS walk.

> **Note:** This is a UI mockup phase. Backend integration is handled separately.

---

## Features

- **Plant Detection** — Identify plant species and assess health status via camera capture or gallery images
- **DBH Measurement** — Manually record diameter at breast height for large trees
- **Land Plotting** — Measure land plots using GPS walk recording with automatic area calculation
- **Health History** — Track health checkups and DBH records over time
- **Bilingual** — Supports both Bahasa Indonesia and English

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
| Onboarding | 2-page intro with feature highlights |
| Login / Register | Auth with role selection (Farmer / Extension Officer) |
| Dashboard | Stats overview, quick actions, recent activity |
| Scan Plant | Camera/gallery capture with detection result |
| My Trees | List of saved trees with health badges |
| Tree Detail | Info, health status, and history timeline |
| DBH Input | Manual diameter/circumference entry |
| My Plots | List of measured plots |
| Plot Detail | Plot info, mini map, associated trees |
| GPS Walk | Record plot perimeter with GPS |
| Profile | User info, language toggle, theme toggle |

---

## Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34

### Setup

1. Clone the repository
   ```bash
   git clone https://github.com/your-username/tree-monitoring.git
   ```

2. Open the project in Android Studio

3. Sync Gradle and run on emulator or device

---

## Localization

The app supports two languages:

- **Indonesian** (`id`) — default
- **English** (`en`)

Toggle language in Profile → Settings.

---

## Design Specification

Detailed design documentation is available at:
[`docs/superpowers/specs/2026-07-19-tree-monitoring-app-design.md`](docs/superpowers/specs/2026-07-19-tree-monitoring-app-design.md)

---

## Contributing

This project is currently in the mockup phase. Design feedback and UI suggestions are welcome.

---

## License

[MIT](LICENSE)
