# Tree Monitoring App — Design Specification

**Date:** 2026-07-19
**Status:** Draft
**Platform:** Native Android (Kotlin + Jetpack Compose)
**Target Users:** Individual farmers & field extension officers
**Backend:** Separate (not in scope)

---

## 1. Overview

A native Android application that helps farmers and field officers monitor trees and agricultural land. The app focuses on three core capabilities: plant identification & health detection, manual DBH (Diameter at Breast Height) recording, and GPS-based land plot measurement. This version delivers a fully mocked UI with dummy data — backend integration is deferred.

---

## 2. Architecture

### 2.1 Pattern
- **Single Activity** architecture with Jetpack Compose Navigation.
- Each screen is a Composable function with its own ViewModel.
- ViewModels expose UI state via `StateFlow` using sealed classes: `Loading`, `Success`, `Error`, `Empty`.

### 2.2 Tech Stack
| Layer | Technology |
|-------|-----------|
| UI | Jetpack Compose + Material 3 |
| Navigation | Compose Navigation (NavHost) |
| State Management | ViewModel + StateFlow |
| Image Loading | Coil (for mocked remote/local resources) |
| Map (mock) | Static map composable (placeholder) |
| DI | Manual (no Hilt/Koin for MVP) |

### 2.3 Project Structure
```
app/src/main/java/com/treemonitoring/
├── MainActivity.kt
├── navigation/
│   └── AppNavigation.kt
├── ui/
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   ├── components/          # Reusable composables
│   │   ├── BottomNavBar.kt
│   │   ├── TreeCard.kt
│   │   ├── HealthBadge.kt
│   │   ├── StatCard.kt
│   │   ├── CameraPreview.kt
│   │   └── MapPlaceholder.kt
│   ├── onboarding/
│   │   ├── OnboardingScreen.kt
│   │   └── OnboardingViewModel.kt
│   ├── auth/
│   │   ├── LoginScreen.kt
│   │   ├── RegisterScreen.kt
│   │   └── AuthViewModel.kt
│   ├── dashboard/
│   │   ├── DashboardScreen.kt
│   │   └── DashboardViewModel.kt
│   ├── scan/
│   │   ├── ScanScreen.kt
│   │   ├── DetectionResultScreen.kt
│   │   └── ScanViewModel.kt
│   ├── trees/
│   │   ├── TreeListScreen.kt
│   │   ├── TreeDetailScreen.kt
│   │   ├── DbhInputScreen.kt
│   │   ├── HealthHistoryScreen.kt
│   │   └── TreeViewModel.kt
│   ├── plots/
│   │   ├── PlotListScreen.kt
│   │   ├── PlotDetailScreen.kt
│   │   ├── GpsWalkScreen.kt
│   │   └── PlotViewModel.kt
│   └── profile/
│       ├── ProfileScreen.kt
│       └── ProfileViewModel.kt
└── data/
    └── dummy/
        ├── DummyTrees.kt
        ├── DummyPlots.kt
        └── DummyUser.kt
```

---

## 3. Navigation & Screen Map

### 3.1 Bottom Navigation Tabs (3 tabs)
| Tab | Label | Icon | Screens |
|-----|-------|------|---------|
| 1 | Dashboard | `🏠` | Dashboard home |
| 2 | My Trees | `🌳` | Tree list → Detail → DBH / Health history |
| 3 | My Plots | `📍` | Plot list → Detail → GPS Walk |

### 3.2 Standalone Screens (outside tab nav)
| Screen | Trigger |
|--------|---------|
| Onboarding | First launch only |
| Login / Register | Not authenticated |
| Scan New Tree | FAB / quick action |
| Detection Result | After scan completes |
| Profile / Settings | Dashboard header icon |

### 3.3 Navigation Routes
```
/onboarding
/auth/login
/auth/register
/dashboard
/trees
/trees/{treeId}
/trees/{treeId}/dbh
/trees/{treeId}/health-history
/scan
/scan/result/{treeId}
/plots
/plots/{plotId}
/plots/new/gps-walk
/profile
```

---

## 4. Screen Specifications

### 4.1 Onboarding (2 pages)
- Swipeable horizontal pager with dot indicators
- Page 1: Illustration + "Identify plants and monitor their health"
- Page 2: Illustration + "Measure your land plots with GPS"
- CTA: "Get Started" button
- Skip button in top-right

### 4.2 Login / Register
- **Login:** Email/Phone field, Password field, "Login" button, "Continue as Guest" link, "Register" link
- **Register:** Name, Email/Phone, Password, Role selector (Farmer / Extension Officer), "Register" button
- States: Loading (button spinner), Error (snackbar validation), Success (navigate to dashboard)

### 4.3 Dashboard
- **Header:** Greeting + user name + role badge
- **Stats row (3 cards):** Total Trees, Total Plots, Needs Attention (count)
- **Quick actions grid (2×2):** Scan New, Record DBH, New Plot, Reports
- **Recent activity feed:** List of last 5 actions (scan, DBH record, plot measurement)
- **Empty state:** Illustration + "No trees yet. Start by scanning your first plant!"

### 4.4 Scan Plant
- Full-screen camera preview (mock with static overlay)
- Bottom controls: Capture button (center), Gallery button (left), Flash toggle (right)
- Gallery: System photo picker mock (button only — opens placeholder)
- **Loading state:** Scanning animation overlay + "Analyzing..." text
- **Error state:** "Could not detect plant. Try again." + retry button

### 4.5 Detection Result
- Large photo with overlay: Species name + confidence % badge
- Health status: Healthy ✅ / Fair ⚠️ / Stressed ❌ with color coding
- Scientific name + brief characteristics
- "Save to Collection" CTA
- Bottom sheet: select existing plot or "Create New Plot"
- States: Saving (progress), Saved (success snackbar), Error

### 4.6 Tree List
- Search bar (filter by name/species)
- Filter chips: All, Healthy, Fair, Stressed
- Card list: thumbnail, name, species, health badge (color-coded dot)
- FAB: quick scan
- **Empty state:** "No saved trees" + scan button

### 4.7 Tree Detail
- Header image with name overlay
- Tab row: **Info** | **Health** | **History**
- **Info tab:** Species, height (m), age, plot location, planted date
- **Health tab:** Status badge, recommendation text (e.g., "Needs more water", "Apply fertilizer")
- **History tab:** Timeline — each entry: date, type (checkup / DBH), result
- Actions: "Record DBH" button, "Scan Health" button

### 4.8 DBH Input (Manual)
- Reference illustration: tree with breast-height line (1.3m) annotation
- Input method: Diameter (cm) numeric field + optional circumference field
- Auto-conversion: circumference → diameter (d = C / π)
- Validation: range 1–500 cm, required
- "Save Measurement" button
- States: Saving, Success, Error

### 4.9 Health History
- Timeline list: date-stamped entries
- Each entry: checkup date, health status badge, notes
- Empty state: "No health records yet"

### 4.10 Plot List
- List cards: plot name, area (m² / ha), tree count
- Overflow menu: Edit, Delete
- FAB: "New Plot"
- **Empty state:** "No plots yet. Measure your first land plot!"

### 4.11 Plot Detail
- Header: plot name, area, created date
- Mini map mockup: polygon overlay (static placeholder)
- Tree list within this plot
- Actions: "Add Tree", "Remeasure Plot"
- **Empty tree state:** "No trees in this plot"

### 4.12 GPS Walk (New Plot)
- **Pre-recording:** Map placeholder showing user location, "Start Recording" button, countdown 3-2-1
- **Recording:** Timer, distance walked, number of GPS points, "Stop" button, live polyline on map
- **Post-recording:** Preview polygon with calculated area, name field, "Save Plot" button
- States: Idle → Recording → Preview → Saved

### 4.13 Profile
- Avatar, name, role
- Stats: total trees, total plots, trees saved
- Settings: Language toggle (Indonesia / English), Theme toggle (Light / Dark)
- About section: version, description

---

## 5. Mock Data Layer

All data lives in `data/dummy/` as Kotlin object singletons:

| File | Contents |
|------|----------|
| `DummyTrees.kt` | 10+ trees (teak, albizia, avocado, mango, etc.) with varied health statuses, DBH values, health history entries |
| `DummyPlots.kt` | 3 plots with names, areas, GPS point arrays, associated tree IDs |
| `DummyUser.kt` | Default user profile (name, role, preferences) |

Each model includes ID-based cross-references (trees reference plot IDs, health records reference tree IDs, etc.) so the UI appears fully functional.

---

## 6. Design System

### 6.1 Colors (Material 3)
| Token | Light | Dark |
|-------|-------|------|
| Primary | Green (#2E7D32) | Light Green (#81C784) |
| Secondary | Amber (#FF8F00) | Amber (#FFD54F) |
| Error | Red (#D32F2F) | Red (#EF5350) |
| Health: Healthy | Green (#4CAF50) | — |
| Health: Fair | Orange (#FF9800) | — |
| Health: Stressed | Red (#F44336) | — |

### 6.2 Typography
- Font: Inter (default system sans-serif fallback)
- Scale: Material 3 type scale (display, headline, title, body, label)

### 6.3 Components (Reusable)
- `BottomNavBar` — 3 tabs with icons + labels
- `TreeCard` — Thumbnail, name, species, health dot
- `HealthBadge` — Colored chip (Healthy/Fair/Stressed)
- `StatCard` — Numeric stat with label + icon
- `CameraPreview` — Mock camera viewfinder frame
- `MapPlaceholder` — Static map with optional polygon overlay
- `StateWrapper` — Generic Loading/Error/Empty wrapper

---

## 7. Out of Scope (Backend)
- Real camera integration (mock preview only)
- GPS location services (mock coordinates)
- Cloud sync, authentication API
- Push notifications
- Offline data persistence (Room/SQLite)
- Real image analysis / ML inference

---

## 8. Constraints & Assumptions
- API 24+ (Android 7.0) minimum SDK
- Portrait orientation only (optimized for field use)
- Bahasa Indonesia and English languages supported
- All strings externalized in `strings.xml` for localization
- No third-party map SDK (Google Maps / OSM) — static composable mock
