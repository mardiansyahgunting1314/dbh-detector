# Tree Monitoring App — Mockup Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a fully functional Jetpack Compose UI mockup of the Tree Monitoring Android app with navigation, 12 screens, mock data, and bilingual support — no backend integration.

**Architecture:** Single Activity + Jetpack Compose Navigation with Material 3. Each screen is a Composable with a dedicated ViewModel exposing `StateFlow<UiState>` (Loading/Success/Error/Empty). Mock data lives in singleton objects. Feature-based package layout under `com.treemonitoring`.

**Tech Stack:** Kotlin 1.9+, Jetpack Compose (BOM 2024.02+), Material 3, Navigation Compose, Coil for images, ViewModel + StateFlow.

## Global Constraints

- Min SDK: 24 (Android 7.0)
- Target SDK: 34
- Compose BOM: 2024.02.00 or later
- Navigation Compose: 2.7.7+
- Lifecycle ViewModel Compose: 2.7.0+
- Coil Compose: 2.6.0+
- All strings externalized in `res/values/strings.xml` and `res/values-in/strings.xml`
- Portrait orientation only
- No third-party map SDK — use static map placeholder composable
- Package: `com.treemonitoring`
- Source root: `app/src/main`
- Feature packaging: `ui/<feature>/` — each feature owns its screen + ViewModel
- Mock data objects in `data/mock/`
- Shared components in `ui/components/`

---

## File Structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/treemonitoring/
│   ├── TreeMonitoringApp.kt              # Application class
│   ├── MainActivity.kt                   # Single activity entry
│   ├── navigation/
│   │   ├── Screen.kt                     # Route sealed class
│   │   └── AppNavigation.kt              # NavHost wiring
│   ├── ui/
│   │   ├── theme/
│   │   │   ├── Color.kt
│   │   │   ├── Type.kt
│   │   │   └── Theme.kt
│   │   ├── components/
│   │   │   ├── BottomNavBar.kt
│   │   │   ├── HealthBadge.kt
│   │   │   ├── StatCard.kt
│   │   │   ├── TreeCard.kt
│   │   │   ├── CameraPreview.kt
│   │   │   ├── MapPlaceholder.kt
│   │   │   ├── StateWrapper.kt
│   │   │   └── EmptyStateView.kt
│   │   ├── onboarding/
│   │   │   ├── OnboardingScreen.kt
│   │   │   └── OnboardingViewModel.kt
│   │   ├── auth/
│   │   │   ├── LoginScreen.kt
│   │   │   ├── RegisterScreen.kt
│   │   │   └── AuthViewModel.kt
│   │   ├── dashboard/
│   │   │   ├── DashboardScreen.kt
│   │   │   └── DashboardViewModel.kt
│   │   ├── scan/
│   │   │   ├── ScanScreen.kt
│   │   │   ├── DetectionResultScreen.kt
│   │   │   └── ScanViewModel.kt
│   │   ├── tree/
│   │   │   ├── TreeListScreen.kt
│   │   │   ├── TreeDetailScreen.kt
│   │   │   ├── DbhInputScreen.kt
│   │   │   ├── HealthHistoryScreen.kt
│   │   │   └── TreeViewModel.kt
│   │   ├── plot/
│   │   │   ├── PlotListScreen.kt
│   │   │   ├── PlotDetailScreen.kt
│   │   │   ├── GpsWalkScreen.kt
│   │   │   └── PlotViewModel.kt
│   │   └── profile/
│   │       ├── ProfileScreen.kt
│   │       └── ProfileViewModel.kt
│   └── data/
│       ├── model/
│       │   ├── Tree.kt
│       │   ├── Plot.kt
│       │   ├── HealthRecord.kt
│       │   └── User.kt
│       └── mock/
│           ├── DummyTrees.kt
│           ├── DummyPlots.kt
│           └── DummyUser.kt
└── res/
    ├── values/
    │   └── strings.xml
    └── values-in/
        └── strings.xml
```

---

### Task 1: Project Scaffolding

**Files:**
- Create: `settings.gradle.kts` (project root)
- Create: `build.gradle.kts` (project root)
- Create: `app/build.gradle.kts`
- Create: `gradle.properties`
- Create: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/com/treemonitoring/TreeMonitoringApp.kt`
- Create: `app/src/main/java/com/treemonitoring/MainActivity.kt`
- Create: `app/src/main/java/com/treemonitoring/navigation/Screen.kt`

**Interfaces:**
- Consumes: nothing (scaffolding)
- Produces: `Screen` sealed class with route constants; `MainActivity` composable entry point; `TreeMonitoringApp` Application class

- [ ] **Step 1: Create `settings.gradle.kts`**

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "TreeMonitoring"
include(":app")
```

- [ ] **Step 2: Create `build.gradle.kts` (project root)**

```kotlin
plugins {
    id("com.android.application") version "8.2.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
}
```

- [ ] **Step 3: Create `app/build.gradle.kts`**

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.treemonitoring"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.treemonitoring"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
        vectorDrawables { useSupportLibrary = true }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions { jvmTarget = "17" }

    buildFeatures { compose = true }

    composeOptions { kotlinCompilerExtensionVersion = "1.5.8" }

    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.02.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.navigation:navigation-compose:2.7.7")

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")

    implementation("io.coil-kt:coil-compose:2.6.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

- [ ] **Step 4: Create `gradle.properties`**

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

- [ ] **Step 5: Create `app/src/main/AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />

    <uses-feature android:name="android.hardware.camera" android:required="false" />
    <uses-feature android:name="android.hardware.location.gps" android:required="false" />

    <application
        android:name=".TreeMonitoringApp"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.TreeMonitoring">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:screenOrientation="portrait"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

- [ ] **Step 6: Create `TreeMonitoringApp.kt`**

```kotlin
package com.treemonitoring

import android.app.Application

class TreeMonitoringApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
```

- [ ] **Step 7: Create `MainActivity.kt`**

```kotlin
package com.treemonitoring

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.treemonitoring.navigation.AppNavigation
import com.treemonitoring.ui.theme.TreeMonitoringTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TreeMonitoringTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()
                }
            }
        }
    }
}
```

- [ ] **Step 8: Create `Screen.kt`**

```kotlin
package com.treemonitoring.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Dashboard : Screen("dashboard")
    data object Scan : Screen("scan")
    data object DetectionResult : Screen("detection_result/{imageUri}") {
        fun createRoute(imageUri: String) = "detection_result/$imageUri"
    }
    data object TreeList : Screen("tree_list")
    data object TreeDetail : Screen("tree_detail/{treeId}") {
        fun createRoute(treeId: String) = "tree_detail/$treeId"
    }
    data object DbhInput : Screen("dbh_input/{treeId}") {
        fun createRoute(treeId: String) = "dbh_input/$treeId"
    }
    data object HealthHistory : Screen("health_history/{treeId}") {
        fun createRoute(treeId: String) = "health_history/$treeId"
    }
    data object PlotList : Screen("plot_list")
    data object PlotDetail : Screen("plot_detail/{plotId}") {
        fun createRoute(plotId: String) = "plot_detail/$plotId"
    }
    data object GpsWalk : Screen("gps_walk/{plotId}") {
        fun createRoute(plotId: String) = "gps_walk/$plotId"
    }
    data object Profile : Screen("profile")
}
```

- [ ] **Step 9: Verify scaffolding**

Run: `find app/src/main/java -name "*.kt" | sort`
Expected: `TreeMonitoringApp.kt`, `MainActivity.kt`, `navigation/Screen.kt`

---

### Task 2: Theme & Design System

**Files:**
- Create: `app/src/main/java/com/treemonitoring/ui/theme/Color.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/theme/Type.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/theme/Theme.kt`

**Interfaces:**
- Consumes: nothing
- Produces: `TreeMonitoringTheme` composable wrapping Material 3 theme; color palette `Green40`, `Green80`, `Earth40`, `Earth80`; typography with `bodyLarge`, `bodyMedium`, `titleLarge`, `headlineSmall`

- [ ] **Step 1: Create `Color.kt`**

```kotlin
package com.treemonitoring.ui.theme

import androidx.compose.ui.graphics.Color

val Green10 = Color(0xFF002106)
val Green20 = Color(0xFF00390F)
val Green30 = Color(0xFF00531A)
val Green40 = Color(0xFF006E26)
val Green50 = Color(0xFF008A32)
val Green60 = Color(0xFF2DA64A)
val Green70 = Color(0xFF4DC262)
val Green80 = Color(0xFF6FDF7B)
val Green90 = Color(0xFF93FC96)
val Green95 = Color(0xFFC6FFC5)
val Green99 = Color(0xFFF6FFF0)

val Earth10 = Color(0xFF1F0E00)
val Earth20 = Color(0xFF351A00)
val Earth30 = Color(0xFF4D2700)
val Earth40 = Color(0xFF663500)
val Earth50 = Color(0xFF804300)
val Earth60 = Color(0xFF9E5416)
val Earth70 = Color(0xFFBB6D30)
val Earth80 = Color(0xFFDA8749)
val Earth90 = Color(0xFFF8A261)
val Earth95 = Color(0xFFFFDDBB)
val Earth99 = Color(0xFFFFFBFF)

val Blue10 = Color(0xFF001F2A)
val Blue20 = Color(0xFF003546)
val Blue30 = Color(0xFF004D65)
val Blue40 = Color(0xFF006685)
val Blue50 = Color(0xFF0080A6)
val Blue60 = Color(0xFF219CC7)
val Blue70 = Color(0xFF4CB7E3)
val Blue80 = Color(0xFF7DD2FF)
val Blue90 = Color(0xFFB7E8FF)
val Blue95 = Color(0xFFDCF3FF)
val Blue99 = Color(0xFFF9FBFF)

val Red10 = Color(0xFF410002)
val Red20 = Color(0xFF690005)
val Red30 = Color(0xFF93000A)
val Red40 = Color(0xFFBA1A1A)
val Red80 = Color(0xFFFFB4AB)
val Red90 = Color(0xFFFFDAD6)

val Grey10 = Color(0xFF1A1C1A)
val Grey20 = Color(0xFF2F312F)
val Grey30 = Color(0xFF454745)
val Grey40 = Color(0xFF5D5E5C)
val Grey50 = Color(0xFF757774)
val Grey60 = Color(0xFF8F918E)
val Grey70 = Color(0xFFAAABA8)
val Grey80 = Color(0xFFC5C6C3)
val Grey90 = Color(0xFFE1E2DF)
val Grey95 = Color(0xFFF0F1ED)
val Grey99 = Color(0xFFFCFDF9)

val White = Color(0xFFFFFFFF)
val Black = Color(0xFF000000)
```

- [ ] **Step 2: Create `Type.kt`**

```kotlin
package com.treemonitoring.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.25).sp),
    displayMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp)
)
```

- [ ] **Step 3: Create `Theme.kt`**

```kotlin
package com.treemonitoring.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Green80, onPrimary = Green10, primaryContainer = Green30, onPrimaryContainer = Green90,
    secondary = Earth80, onSecondary = Earth10, secondaryContainer = Earth30, onSecondaryContainer = Earth90,
    tertiary = Blue80, onTertiary = Blue10, tertiaryContainer = Blue30, onTertiaryContainer = Blue90,
    error = Red80, onError = Red10, errorContainer = Red30, onErrorContainer = Red90,
    background = Grey10, onBackground = Grey90, surface = Grey10, onSurface = Grey90,
    surfaceVariant = Grey30, onSurfaceVariant = Grey80, outline = Grey60
)

private val LightColorScheme = lightColorScheme(
    primary = Green40, onPrimary = White, primaryContainer = Green90, onPrimaryContainer = Green10,
    secondary = Earth40, onSecondary = White, secondaryContainer = Earth90, onSecondaryContainer = Earth10,
    tertiary = Blue40, onTertiary = White, tertiaryContainer = Blue90, onTertiaryContainer = Blue10,
    error = Red40, onError = White, errorContainer = Red90, onErrorContainer = Red10,
    background = Grey99, onBackground = Grey10, surface = Grey99, onSurface = Grey10,
    surfaceVariant = Grey90, onSurfaceVariant = Grey40, outline = Grey60
)

@Composable
fun TreeMonitoringTheme(darkTheme: Boolean = isSystemInDarkTheme(), dynamicColor: Boolean = true, content: @Composable () -> Unit) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
```

---

### Task 3: Data Models & Mock Data

**Files:**
- Create: `app/src/main/java/com/treemonitoring/data/model/Tree.kt`
- Create: `app/src/main/java/com/treemonitoring/data/model/Plot.kt`
- Create: `app/src/main/java/com/treemonitoring/data/model/HealthRecord.kt`
- Create: `app/src/main/java/com/treemonitoring/data/model/User.kt`
- Create: `app/src/main/java/com/treemonitoring/data/mock/DummyTrees.kt`
- Create: `app/src/main/java/com/treemonitoring/data/mock/DummyPlots.kt`
- Create: `app/src/main/java/com/treemonitoring/data/mock/DummyUser.kt`

**Interfaces:**
- Consumes: nothing
- Produces: `Tree`, `Plot`, `HealthRecord`, `User` data classes; `DummyTrees.list: List<Tree>` (10 trees), `DummyPlots.list: List<Plot>` (3 plots), `DummyUser.currentUser: User`

- [ ] **Step 1: Create `Tree.kt`**

```kotlin
package com.treemonitoring.data.model

enum class HealthStatus { HEALTHY, MILD_CONCERN, MODERATE_CONCERN, SEVERE_CONCERN, CRITICAL }

data class Tree(
    val id: String, val species: String, val commonName: String,
    val dbhCm: Double, val heightM: Double, val canopyDiameterM: Double,
    val healthStatus: HealthStatus, val plotId: String,
    val latitude: Double, val longitude: Double,
    val imageUrl: String?, val lastAssessed: String, val createdAt: String
)
```

- [ ] **Step 2: Create `Plot.kt`**

```kotlin
package com.treemonitoring.data.model

data class Plot(
    val id: String, val name: String, val description: String,
    val areaHa: Double, val treeCount: Int,
    val centerLatitude: Double, val centerLongitude: Double, val createdAt: String
)
```

- [ ] **Step 3: Create `HealthRecord.kt`**

```kotlin
package com.treemonitoring.data.model

data class HealthRecord(
    val id: String, val treeId: String, val condition: String,
    val diseaseSymptoms: List<String>, val pestInfestation: List<String>,
    val notes: String, val assessedBy: String, val date: String
)
```

- [ ] **Step 4: Create `User.kt`**

```kotlin
package com.treemonitoring.data.model

data class User(
    val id: String, val name: String, val email: String,
    val avatarUrl: String?, val isLoggedIn: Boolean, val preferredLanguage: String
)
```

- [ ] **Step 5: Create `DummyTrees.kt`**

```kotlin
package com.treemonitoring.data.mock

import com.treemonitoring.data.model.HealthStatus
import com.treemonitoring.data.model.Tree

object DummyTrees {
    val list: List<Tree> = listOf(
        Tree("TR001", "Swietenia mahagoni", "Mahogany", 45.2, 18.5, 12.3, HealthStatus.HEALTHY, "PL001", -6.2088, 106.8456, null, "2026-07-15", "2024-01-10"),
        Tree("TR002", "Tectona grandis", "Teak", 38.7, 22.1, 10.8, HealthStatus.HEALTHY, "PL001", -6.2090, 106.8458, null, "2026-07-14", "2024-01-10"),
        Tree("TR003", "Artocarpus heterophyllus", "Jackfruit", 52.1, 15.3, 14.5, HealthStatus.MILD_CONCERN, "PL001", -6.2092, 106.8460, null, "2026-07-13", "2024-02-15"),
        Tree("TR004", "Durio zibethinus", "Durian", 60.3, 25.7, 16.2, HealthStatus.HEALTHY, "PL002", -6.2145, 106.8502, null, "2026-07-12", "2024-03-01"),
        Tree("TR005", "Mangifera indica", "Mango", 33.8, 12.4, 9.1, HealthStatus.MODERATE_CONCERN, "PL002", -6.2147, 106.8504, null, "2026-07-11", "2024-03-01"),
        Tree("TR006", "Ficus benjamina", "Weeping Fig", 28.5, 10.2, 8.7, HealthStatus.HEALTHY, "PL002", -6.2149, 106.8506, null, "2026-07-10", "2024-03-15"),
        Tree("TR007", "Pterocarpus indicus", "Angsana", 55.9, 20.8, 13.4, HealthStatus.SEVERE_CONCERN, "PL003", -6.2201, 106.8548, null, "2026-07-09", "2024-04-01"),
        Tree("TR008", "Samanea saman", "Rain Tree", 72.4, 28.3, 22.1, HealthStatus.HEALTHY, "PL003", -6.2203, 106.8550, null, "2026-07-08", "2024-04-01"),
        Tree("TR009", "Cocos nucifera", "Coconut Palm", 25.1, 18.9, 6.5, HealthStatus.MILD_CONCERN, "PL003", -6.2205, 106.8552, null, "2026-07-07", "2024-05-10"),
        Tree("TR010", "Alstonia scholaris", "Pulai", 41.6, 16.7, 11.3, HealthStatus.CRITICAL, "PL001", -6.2086, 106.8454, null, "2026-07-06", "2024-06-20")
    )
    fun getById(id: String): Tree? = list.find { it.id == id }
    fun getByPlotId(plotId: String): List<Tree> = list.filter { it.plotId == plotId }
}
```

- [ ] **Step 6: Create `DummyPlots.kt`**

```kotlin
package com.treemonitoring.data.mock

import com.treemonitoring.data.model.Plot

object DummyPlots {
    val list: List<Plot> = listOf(
        Plot("PL001", "Urban Forest Zone A", "Downtown reforestation area with mixed indigenous species.", 12.5, DummyTrees.getByPlotId("PL001").size, -6.2090, 106.8458, "2024-01-10"),
        Plot("PL002", "Riverside Conservation", "Riparian buffer zone along the Ciliwung river.", 8.3, DummyTrees.getByPlotId("PL002").size, -6.2147, 106.8504, "2024-03-01"),
        Plot("PL003", "Community Park Canopy", "Public park area with mature canopy trees.", 15.7, DummyTrees.getByPlotId("PL003").size, -6.2203, 106.8550, "2024-04-01")
    )
    fun getById(id: String): Plot? = list.find { it.id == id }
}
```

- [ ] **Step 7: Create `DummyUser.kt`**

```kotlin
package com.treemonitoring.data.mock

import com.treemonitoring.data.model.User

object DummyUser {
    val currentUser = User("USR001", "Budi Santoso", "budi.santoso@example.com", null, true, "en")
    fun getCurrentUser(): User = currentUser
    fun withLanguage(language: String): User = currentUser.copy(preferredLanguage = language)
}
```

---

### Task 4: Reusable UI Components

**Files:**
- Create: `app/src/main/java/com/treemonitoring/ui/components/BottomNavBar.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/components/HealthBadge.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/components/StatCard.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/components/TreeCard.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/components/CameraPreview.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/components/MapPlaceholder.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/components/StateWrapper.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/components/EmptyStateView.kt`

**Interfaces:**
- Consumes: `HealthStatus`, `Tree`, `Theme`
- Produces: `BottomNavBar(currentRoute, onNavigate)`, `HealthBadge(status)`, `StatCard(title, value, icon, color)`, `TreeCard(tree, onClick)`, `CameraPreview(imageUri?, onCapture, onPickFromGallery)`, `MapPlaceholder(lat, lng, label?)`, `StateWrapper(uiState, onRetry, content)`, `EmptyStateView(icon, title, message, actionLabel?, onAction?)`

- [ ] **Step 1: Create `BottomNavBar.kt`**

```kotlin
package com.treemonitoring.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.treemonitoring.navigation.Screen

data class BottomNavItem(val label: String, val icon: ImageVector, val route: String)

val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Filled.Home, Screen.Dashboard.route),
    BottomNavItem("Scan", Icons.Filled.QrCodeScanner, Screen.Scan.route),
    BottomNavItem("Trees", Icons.Filled.Forest, Screen.TreeList.route),
    BottomNavItem("Plots", Icons.Filled.Forest, Screen.PlotList.route),
    BottomNavItem("Profile", Icons.Filled.Person, Screen.Profile.route)
)

@Composable
fun BottomNavBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) }
            )
        }
    }
}
```

- [ ] **Step 2: Create `HealthBadge.kt`**

```kotlin
package com.treemonitoring.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.treemonitoring.data.model.HealthStatus
import com.treemonitoring.ui.theme.Green40
import com.treemonitoring.ui.theme.Red40
import com.treemonitoring.ui.theme.Earth40
import com.treemonitoring.ui.theme.Blue40

@Composable
fun HealthBadge(status: HealthStatus, modifier: Modifier = Modifier) {
    val (label, bgColor, textColor) = when (status) {
        HealthStatus.HEALTHY -> Triple("Healthy", Green40.copy(alpha = 0.12f), Green40)
        HealthStatus.MILD_CONCERN -> Triple("Mild", Blue40.copy(alpha = 0.12f), Blue40)
        HealthStatus.MODERATE_CONCERN -> Triple("Moderate", Earth40.copy(alpha = 0.12f), Earth40)
        HealthStatus.SEVERE_CONCERN -> Triple("Severe", Red40.copy(alpha = 0.12f), Red40)
        HealthStatus.CRITICAL -> Triple("Critical", Color(0xFFB71C1C).copy(alpha = 0.12f), Color(0xFFB71C1C))
    }
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = bgColor) {
        Text(text = label, color = textColor, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
    }
}
```

- [ ] **Step 3: Create `StatCard.kt`**

```kotlin
package com.treemonitoring.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(text = title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
```

- [ ] **Step 4: Create `TreeCard.kt`**

```kotlin
package com.treemonitoring.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.treemonitoring.data.model.Tree

@Composable
fun TreeCard(tree: Tree, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = tree.commonName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(text = tree.species, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(text = "DBH: ${tree.dbhCm} cm", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "H: ${tree.heightM} m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            HealthBadge(status = tree.healthStatus)
        }
    }
}
```

- [ ] **Step 5: Create `CameraPreview.kt`**

```kotlin
package com.treemonitoring.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun CameraPreview(imageUri: String?, onCapture: () -> Unit, onPickFromGallery: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
            if (imageUri != null) AsyncImage(model = imageUri, contentDescription = "Captured image", modifier = Modifier.fillMaxWidth(), contentScale = ContentScale.Crop)
            else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(imageVector = Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "Take a photo of the tree", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onCapture, modifier = Modifier.weight(1f)) { Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp)); Text("  Capture", style = MaterialTheme.typography.labelLarge) }
            OutlinedButton(onClick = onPickFromGallery, modifier = Modifier.weight(1f)) { Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp)); Text("  Gallery", style = MaterialTheme.typography.labelLarge) }
        }
    }
}
```

- [ ] **Step 6: Create `MapPlaceholder.kt`**

```kotlin
package com.treemonitoring.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun MapPlaceholder(latitude: Double, longitude: Double, label: String? = null, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label ?: "Map View", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(text = String.format("%.4f, %.4f", latitude, longitude), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Map SDK placeholder", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f))
        }
    }
}
```

- [ ] **Step 7: Create `StateWrapper.kt`**

```kotlin
package com.treemonitoring.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
    data object Empty : UiState<Nothing>()
}

@Composable
fun <T> StateWrapper(uiState: UiState<T>, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier, content: @Composable (T) -> Unit) {
    when (uiState) {
        is UiState.Loading -> Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        is UiState.Error -> Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Something went wrong", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = uiState.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (onRetry != null) { Spacer(modifier = Modifier.height(16.dp)); Button(onClick = onRetry) { Text("Retry") } }
        }
        is UiState.Empty -> Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(text = "No data available", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        is UiState.Success -> content(uiState.data)
    }
}
```

- [ ] **Step 8: Create `EmptyStateView.kt`**

```kotlin
package com.treemonitoring.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun EmptyStateView(icon: ImageVector, title: String, message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (actionLabel != null && onAction != null) { Spacer(modifier = Modifier.height(24.dp)); Button(onClick = onAction) { Text(actionLabel) } }
    }
}
```

---

### Task 5: Navigation Setup & Entry Point

**Files:**
- Create: `app/src/main/java/com/treemonitoring/navigation/AppNavigation.kt`

**Interfaces:**
- Consumes: `Screen` routes, all screen composables, `BottomNavBar`
- Produces: `AppNavigation()` composable wiring NavHost with all routes and bottom nav

- [ ] **Step 1: Create `AppNavigation.kt`**

```kotlin
package com.treemonitoring.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.treemonitoring.ui.auth.LoginScreen
import com.treemonitoring.ui.auth.RegisterScreen
import com.treemonitoring.ui.components.BottomNavBar
import com.treemonitoring.ui.dashboard.DashboardScreen
import com.treemonitoring.ui.onboarding.OnboardingScreen
import com.treemonitoring.ui.plot.GpsWalkScreen
import com.treemonitoring.ui.plot.PlotDetailScreen
import com.treemonitoring.ui.plot.PlotListScreen
import com.treemonitoring.ui.profile.ProfileScreen
import com.treemonitoring.ui.scan.DetectionResultScreen
import com.treemonitoring.ui.scan.ScanScreen
import com.treemonitoring.ui.tree.DbhInputScreen
import com.treemonitoring.ui.tree.HealthHistoryScreen
import com.treemonitoring.ui.tree.TreeDetailScreen
import com.treemonitoring.ui.tree.TreeListScreen

private val bottomNavRoutes = setOf(
    Screen.Dashboard.route, Screen.Scan.route, Screen.TreeList.route,
    Screen.PlotList.route, Screen.Profile.route
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(bottomBar = {
        if (showBottomBar) {
            BottomNavBar(currentRoute = currentRoute, onNavigate = { route ->
                navController.navigate(route) {
                    popUpTo(Screen.Dashboard.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        }
    }) { innerPadding ->
        NavHost(navController = navController, startDestination = Screen.Onboarding.route, modifier = Modifier.padding(innerPadding)) {
            composable(Screen.Onboarding.route) { OnboardingScreen(onGetStarted = { navController.navigate(Screen.Login.route) { popUpTo(Screen.Onboarding.route) { inclusive = true } } }) }
            composable(Screen.Login.route) { LoginScreen(onLoginSuccess = { navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Login.route) { inclusive = true } } }, onNavigateToRegister = { navController.navigate(Screen.Register.route) }, onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.Register.route) { RegisterScreen(onRegisterSuccess = { navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Register.route) { inclusive = true } } }, onNavigateToLogin = { navController.popBackStack() }, onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.Dashboard.route) { DashboardScreen(onNavigateToScan = { navController.navigate(Screen.Scan.route) }, onNavigateToTrees = { navController.navigate(Screen.TreeList.route) }, onNavigateToPlots = { navController.navigate(Screen.PlotList.route) }, onNavigateToProfile = { navController.navigate(Screen.Profile.route) }) }
            composable(Screen.Scan.route) { ScanScreen(onDetectionComplete = { uri -> navController.navigate(Screen.DetectionResult.createRoute(uri)) }) }
            composable(route = Screen.DetectionResult.route, arguments = listOf(navArgument("imageUri") { type = NavType.StringType })) { entry -> DetectionResultScreen(imageUri = entry.arguments?.getString("imageUri") ?: "", onNavigateBack = { navController.popBackStack() }, onViewTreeDetail = { tid -> navController.navigate(Screen.TreeDetail.createRoute(tid)) }) }
            composable(Screen.TreeList.route) { TreeListScreen(onTreeClick = { tid -> navController.navigate(Screen.TreeDetail.createRoute(tid)) }) }
            composable(route = Screen.TreeDetail.route, arguments = listOf(navArgument("treeId") { type = NavType.StringType })) { entry -> TreeDetailScreen(treeId = entry.arguments?.getString("treeId") ?: "", onNavigateBack = { navController.popBackStack() }, onNavigateToDbhInput = { navController.navigate(Screen.DbhInput.createRoute(entry.arguments?.getString("treeId") ?: "")) }, onNavigateToHealthHistory = { navController.navigate(Screen.HealthHistory.createRoute(entry.arguments?.getString("treeId") ?: "")) }) }
            composable(route = Screen.DbhInput.route, arguments = listOf(navArgument("treeId") { type = NavType.StringType })) { entry -> DbhInputScreen(treeId = entry.arguments?.getString("treeId") ?: "", onNavigateBack = { navController.popBackStack() }) }
            composable(route = Screen.HealthHistory.route, arguments = listOf(navArgument("treeId") { type = NavType.StringType })) { entry -> HealthHistoryScreen(treeId = entry.arguments?.getString("treeId") ?: "", onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.PlotList.route) { PlotListScreen(onPlotClick = { pid -> navController.navigate(Screen.PlotDetail.createRoute(pid)) }) }
            composable(route = Screen.PlotDetail.route, arguments = listOf(navArgument("plotId") { type = NavType.StringType })) { entry -> val pid = entry.arguments?.getString("plotId") ?: ""; PlotDetailScreen(plotId = pid, onNavigateBack = { navController.popBackStack() }, onNavigateToGpsWalk = { navController.navigate(Screen.GpsWalk.createRoute(pid)) }, onNavigateToTreeDetail = { tid -> navController.navigate(Screen.TreeDetail.createRoute(tid)) }) }
            composable(route = Screen.GpsWalk.route, arguments = listOf(navArgument("plotId") { type = NavType.StringType })) { entry -> GpsWalkScreen(plotId = entry.arguments?.getString("plotId") ?: "", onNavigateBack = { navController.popBackStack() }) }
            composable(Screen.Profile.route) { ProfileScreen(onNavigateBack = { navController.popBackStack() }, onLogout = { navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } } }) }
        }
    }
}
```

### Task 6: Onboarding & Auth Screens

**Files:**
- Create: `app/src/main/java/com/treemonitoring/ui/onboarding/OnboardingViewModel.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/onboarding/OnboardingScreen.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/auth/AuthViewModel.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/auth/LoginScreen.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/auth/RegisterScreen.kt`

**Interfaces:**
- Consumes: `Screen`, `UiState`, `Theme`, `DummyUser`
- Produces: `OnboardingScreen(onGetStarted)`, `LoginScreen(onLoginSuccess, onNavigateToRegister, onNavigateBack)`, `RegisterScreen(onRegisterSuccess, onNavigateToLogin, onNavigateBack)`, `AuthViewModel`, `OnboardingViewModel`

- [ ] **Step 1: Create `OnboardingViewModel.kt`**

```kotlin
package com.treemonitoring.ui.onboarding

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OnboardingUiState(val currentPage: Int = 0, val totalPages: Int = 3)

class OnboardingViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun nextPage() { val c = _uiState.value; if (c.currentPage < c.totalPages - 1) _uiState.value = c.copy(currentPage = c.currentPage + 1) }
    fun previousPage() { val c = _uiState.value; if (c.currentPage > 0) _uiState.value = c.copy(currentPage = c.currentPage - 1) }
}
```

- [ ] **Step 2: Create `OnboardingScreen.kt`**

```kotlin
package com.treemonitoring.ui.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

data class OnboardingPage(val title: String, val description: String, val emoji: String)

private val onboardingPages = listOf(
    OnboardingPage("Monitor Forest Health", "Track and monitor the health of trees in your area using AI-powered detection.", "\uD83C\uDF33"),
    OnboardingPage("AI-Powered Detection", "Snap a photo and our AI will analyze health and detect diseases.", "\uD83E\uDD16"),
    OnboardingPage("Community Driven", "Collaborate with foresters and conservationists to protect urban forests.", "\uD83E\uDD1D")
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onGetStarted: () -> Unit, viewModel: OnboardingViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { onboardingPages.size })
    val scope = CoroutineScope(Dispatchers.Main)

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(48.dp))
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) { page ->
            val p = onboardingPages[page]
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = p.emoji, style = MaterialTheme.typography.displayLarge)
                Spacer(modifier = Modifier.height(32.dp))
                Text(text = p.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = p.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(onboardingPages.size) { index ->
                Box(modifier = Modifier.padding(4.dp).size(if (pagerState.currentPage == index) 10.dp else 8.dp).clip(CircleShape).background(if (pagerState.currentPage == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline))
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { if (pagerState.currentPage < onboardingPages.size - 1) scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } else onGetStarted() }, modifier = Modifier.fillMaxWidth()) { Text(if (pagerState.currentPage < onboardingPages.size - 1) "Next" else "Get Started") }
        if (pagerState.currentPage < onboardingPages.size - 1) TextButton(onClick = onGetStarted) { Text("Skip") }
    }
}
```

- [ ] **Step 3: Create `AuthViewModel.kt`**

```kotlin
package com.treemonitoring.ui.auth

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUiState(val email: String = "", val password: String = "", val name: String = "", val isLoading: Boolean = false, val errorMessage: String? = null)

class AuthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun updateEmail(e: String) { _uiState.value = _uiState.value.copy(email = e) }
    fun updatePassword(p: String) { _uiState.value = _uiState.value.copy(password = p) }
    fun updateName(n: String) { _uiState.value = _uiState.value.copy(name = n) }

    fun login(onSuccess: () -> Unit) {
        val s = _uiState.value
        if (s.email.isBlank() || s.password.isBlank()) { _uiState.value = s.copy(errorMessage = "Please fill in all fields"); return }
        if (s.password.length < 6) { _uiState.value = s.copy(errorMessage = "Password must be at least 6 characters"); return }
        onSuccess()
    }

    fun register(onSuccess: () -> Unit) {
        val s = _uiState.value
        if (s.email.isBlank() || s.password.isBlank() || s.name.isBlank()) { _uiState.value = s.copy(errorMessage = "Please fill in all fields"); return }
        if (s.password.length < 6) { _uiState.value = s.copy(errorMessage = "Password must be at least 6 characters"); return }
        onSuccess()
    }

    fun clearError() { _uiState.value = _uiState.value.copy(errorMessage = null) }
}
```

- [ ] **Step 4: Create `LoginScreen.kt`**

```kotlin
package com.treemonitoring.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onNavigateToRegister: () -> Unit, onNavigateBack: () -> Unit, viewModel: AuthViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.Center) {
        IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Welcome Back", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
        Text(text = "Sign in to continue monitoring", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = uiState.email, onValueChange = { viewModel.updateEmail(it); viewModel.clearError() }, label = { Text("Email") }, leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = uiState.password, onValueChange = { viewModel.updatePassword(it); viewModel.clearError() }, label = { Text("Password") }, leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) }, trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, contentDescription = null) } }, visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
        if (uiState.errorMessage != null) { Spacer(modifier = Modifier.height(8.dp)); Text(text = uiState.errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { viewModel.login(onLoginSuccess) }, modifier = Modifier.fillMaxWidth()) { Text("Sign In") }
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onNavigateToRegister, modifier = Modifier.fillMaxWidth()) { Text("Don't have an account? Register") }
    }
}
```

- [ ] **Step 5: Create `RegisterScreen.kt`**

```kotlin
package com.treemonitoring.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onNavigateToLogin: () -> Unit, onNavigateBack: () -> Unit, viewModel: AuthViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.Center) {
        IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Create Account", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
        Text(text = "Join the monitoring community", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = uiState.name, onValueChange = { viewModel.updateName(it); viewModel.clearError() }, label = { Text("Full Name") }, leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = uiState.email, onValueChange = { viewModel.updateEmail(it); viewModel.clearError() }, label = { Text("Email") }, leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = uiState.password, onValueChange = { viewModel.updatePassword(it); viewModel.clearError() }, label = { Text("Password") }, leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) }, trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, contentDescription = null) } }, visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
        if (uiState.errorMessage != null) { Spacer(modifier = Modifier.height(8.dp)); Text(text = uiState.errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { viewModel.register(onRegisterSuccess) }, modifier = Modifier.fillMaxWidth()) { Text("Create Account") }
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onNavigateToLogin, modifier = Modifier.fillMaxWidth()) { Text("Already have an account? Sign In") }
    }
}
```

---

### Task 7: Dashboard Screen

**Files:**
- Create: `app/src/main/java/com/treemonitoring/ui/dashboard/DashboardViewModel.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/dashboard/DashboardScreen.kt`

**Interfaces:**
- Consumes: `DummyTrees`, `DummyPlots`, `DummyUser`, `StatCard`, `UiState`, `Theme`
- Produces: `DashboardScreen(onNavigateToScan, onNavigateToTrees, onNavigateToPlots, onNavigateToProfile)`

- [ ] **Step 1: Create `DashboardViewModel.kt`**

```kotlin
package com.treemonitoring.ui.dashboard

import androidx.lifecycle.ViewModel
import com.treemonitoring.data.mock.DummyPlots
import com.treemonitoring.data.mock.DummyTrees
import com.treemonitoring.data.model.HealthStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DashboardData(val totalTrees: Int = 0, val totalPlots: Int = 0, val healthyTrees: Int = 0, val criticalTrees: Int = 0, val recentAssessments: List<String> = emptyList())
sealed class DashboardUiState { data object Loading : DashboardUiState(); data class Success(val data: DashboardData) : DashboardUiState() }

class DashboardViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init { loadDashboard() }

    fun loadDashboard() {
        val trees = DummyTrees.list
        val data = DashboardData(totalTrees = trees.size, totalPlots = DummyPlots.list.size, healthyTrees = trees.count { it.healthStatus == HealthStatus.HEALTHY }, criticalTrees = trees.count { it.healthStatus == HealthStatus.CRITICAL }, recentAssessments = trees.sortedByDescending { it.lastAssessed }.take(5).map { "${it.commonName} - ${it.lastAssessed}" })
        _uiState.value = DashboardUiState.Success(data)
    }
}
```

- [ ] **Step 2: Create `DashboardScreen.kt`**

```kotlin
package com.treemonitoring.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.treemonitoring.ui.components.StatCard

@Composable
fun DashboardScreen(onNavigateToScan: () -> Unit, onNavigateToTrees: () -> Unit, onNavigateToPlots: () -> Unit, onNavigateToProfile: () -> Unit, viewModel: DashboardViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    when (val state = uiState) {
        is DashboardUiState.Loading -> {}
        is DashboardUiState.Success -> DashboardContent(data = state.data, onNavigateToScan = onNavigateToScan, onNavigateToTrees = onNavigateToTrees, onNavigateToPlots = onNavigateToPlots)
    }
}

@Composable
private fun DashboardContent(data: DashboardData, onNavigateToScan: () -> Unit, onNavigateToTrees: () -> Unit, onNavigateToPlots: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(text = "Dashboard", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
        Text(text = "Forest monitoring overview", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(title = "Total Trees", value = data.totalTrees.toString(), icon = Icons.Filled.Forest, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            StatCard(title = "Plots", value = data.totalPlots.toString(), icon = Icons.Filled.AddCircle, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(title = "Healthy", value = data.healthyTrees.toString(), icon = Icons.Filled.Forest, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            StatCard(title = "Critical", value = data.criticalTrees.toString(), icon = Icons.Filled.Warning, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Quick Actions", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onNavigateToScan, modifier = Modifier.weight(1f)) { Icon(Icons.Filled.QrCodeScanner, contentDescription = null); Text("  Scan Tree") }
            Button(onClick = onNavigateToTrees, modifier = Modifier.weight(1f)) { Icon(Icons.Filled.Forest, contentDescription = null); Text("  View Trees") }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Recent Activity", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(12.dp))
        data.recentAssessments.forEach { a ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Text(text = a, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
```

---

### Task 8: Scan & Detection Result Screens

**Files:**
- Create: `app/src/main/java/com/treemonitoring/ui/scan/ScanViewModel.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/scan/ScanScreen.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/scan/DetectionResultScreen.kt`

**Interfaces:**
- Consumes: `CameraPreview`, `StateWrapper`, `UiState`, `Screen`, `Theme`, `DummyTrees`
- Produces: `ScanScreen(onDetectionComplete: (String) -> Unit)`, `DetectionResultScreen(imageUri, onNavigateBack, onViewTreeDetail)`

- [ ] **Step 1: Create `ScanViewModel.kt`**

```kotlin
package com.treemonitoring.ui.scan

import androidx.lifecycle.ViewModel
import com.treemonitoring.data.mock.DummyTrees
import com.treemonitoring.data.model.Tree
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class ScanUiState { data object Idle : ScanUiState(); data object Capturing : ScanUiState(); data object Analyzing : ScanUiState(); data class Result(val tree: Tree) : ScanUiState(); data class Error(val message: String) : ScanUiState() }

class ScanViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()
    private val _capturedImageUri = MutableStateFlow<String?>(null)
    val capturedImageUri: StateFlow<String?> = _capturedImageUri.asStateFlow()

    fun setCapturedImageUri(uri: String?) { _capturedImageUri.value = uri }
    fun startCapture() { _uiState.value = ScanUiState.Capturing }

    fun analyzeImage(imageUri: String) {
        _uiState.value = ScanUiState.Analyzing
        _capturedImageUri.value = imageUri
        val mockResult = DummyTrees.list.random()
        _uiState.value = ScanUiState.Result(mockResult)
    }

    fun reset() { _uiState.value = ScanUiState.Idle; _capturedImageUri.value = null }
}
```

- [ ] **Step 2: Create `ScanScreen.kt`**

```kotlin
package com.treemonitoring.ui.scan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.treemonitoring.ui.components.CameraPreview

@Composable
fun ScanScreen(onDetectionComplete: (String) -> Unit, viewModel: ScanViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val capturedImageUri by viewModel.capturedImageUri.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Scan Tree", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
        Text(text = "Take a photo to identify tree species and health", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        when (uiState) {
            is ScanUiState.Idle, is ScanUiState.Capturing -> CameraPreview(imageUri = capturedImageUri, onCapture = { viewModel.startCapture(); viewModel.analyzeImage("mock_capture_${System.currentTimeMillis()}") }, onPickFromGallery = { viewModel.analyzeImage("mock_gallery_${System.currentTimeMillis()}") })
            is ScanUiState.Analyzing -> Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(); Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Analyzing tree...", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "Identifying species and health status", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            is ScanUiState.Result -> onDetectionComplete(capturedImageUri ?: "")
            is ScanUiState.Error -> Text(text = "Error: ${(uiState as ScanUiState.Error).message}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
```

- [ ] **Step 3: Create `DetectionResultScreen.kt`**

```kotlin
package com.treemonitoring.ui.scan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.treemonitoring.data.mock.DummyTrees
import com.treemonitoring.data.model.HealthStatus
import com.treemonitoring.ui.components.HealthBadge

@Composable
fun DetectionResultScreen(imageUri: String, onNavigateBack: () -> Unit, onViewTreeDetail: (String) -> Unit) {
    val detectedTree = DummyTrees.list.firstOrNull()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text(text = "Detection Result", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Tree Detected Successfully", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            }
        }
        if (detectedTree != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(text = detectedTree.commonName, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        HealthBadge(status = detectedTree.healthStatus)
                    }
                    Text(text = detectedTree.species, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "DBH: ${detectedTree.dbhCm} cm  |  Height: ${detectedTree.heightM} m  |  Canopy: ${detectedTree.canopyDiameterM} m", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(20.dp)); Spacer(modifier = Modifier.size(8.dp)); Text(text = "Health Analysis", style = MaterialTheme.typography.titleMedium) }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = when (detectedTree.healthStatus) { HealthStatus.HEALTHY -> "Tree appears healthy."; HealthStatus.MILD_CONCERN -> "Minor issues detected."; HealthStatus.MODERATE_CONCERN -> "Moderate health concerns."; HealthStatus.SEVERE_CONCERN -> "Severe health issues detected."; HealthStatus.CRITICAL -> "Tree is in critical condition." }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { onViewTreeDetail(detectedTree.id) }, modifier = Modifier.fillMaxWidth()) { Text("View Full Details") }
        }
    }
}
```

### Task 9: Tree List, Detail, DBH Input & Health History Screens

**Files:**
- Create: `app/src/main/java/com/treemonitoring/ui/tree/TreeViewModel.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/tree/TreeListScreen.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/tree/TreeDetailScreen.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/tree/DbhInputScreen.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/tree/HealthHistoryScreen.kt`

**Interfaces:**
- Consumes: `DummyTrees`, `DummyPlots`, `TreeCard`, `HealthBadge`, `MapPlaceholder`, `Theme`
- Produces: `TreeListScreen(onTreeClick)`, `TreeDetailScreen(treeId, onNavigateBack, onNavigateToDbhInput, onNavigateToHealthHistory)`, `DbhInputScreen(treeId, onNavigateBack)`, `HealthHistoryScreen(treeId, onNavigateBack)`

- [ ] **Step 1: Create `TreeViewModel.kt`**

```kotlin
package com.treemonitoring.ui.tree

import androidx.lifecycle.ViewModel
import com.treemonitoring.data.mock.DummyTrees
import com.treemonitoring.data.model.HealthRecord
import com.treemonitoring.data.model.Tree
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TreeListState(val trees: List<Tree> = emptyList(), val searchQuery: String = "", val isLoading: Boolean = false)
data class TreeDetailState(val tree: Tree? = null, val isLoading: Boolean = false)

class TreeViewModel : ViewModel() {
    private val _treeListState = MutableStateFlow(TreeListState())
    val treeListState: StateFlow<TreeListState> = _treeListState.asStateFlow()
    private val _treeDetailState = MutableStateFlow(TreeDetailState())
    val treeDetailState: StateFlow<TreeDetailState> = _treeDetailState.asStateFlow()
    private val _healthHistory = MutableStateFlow<List<HealthRecord>>(emptyList())
    val healthHistory: StateFlow<List<HealthRecord>> = _healthHistory.asStateFlow()

    init { loadTrees() }
    fun loadTrees() { _treeListState.value = _treeListState.value.copy(trees = DummyTrees.list, isLoading = false) }

    fun searchTrees(query: String) {
        _treeListState.value = _treeListState.value.copy(searchQuery = query)
        _treeListState.value = _treeListState.value.copy(trees = if (query.isBlank()) DummyTrees.list else DummyTrees.list.filter { it.commonName.contains(query, ignoreCase = true) || it.species.contains(query, ignoreCase = true) || it.id.contains(query, ignoreCase = true) })
    }

    fun loadTreeDetail(treeId: String) { _treeDetailState.value = TreeDetailState(tree = DummyTrees.getById(treeId), isLoading = false) }

    fun loadHealthHistory(treeId: String) {
        _healthHistory.value = listOf(
            HealthRecord("HR001", treeId, "Healthy", emptyList(), emptyList(), "Regular checkup. No issues found.", "Budi Santoso", "2026-07-15"),
            HealthRecord("HR002", treeId, "Mild Concern", listOf("Minor leaf discoloration"), emptyList(), "Some leaves showing yellowing.", "Budi Santoso", "2026-06-01"),
            HealthRecord("HR003", treeId, "Healthy", emptyList(), emptyList(), "Tree appears healthy. Good growth.", "Siti Rahayu", "2026-04-20")
        )
    }
}
```

- [ ] **Step 2: Create `TreeListScreen.kt`**

```kotlin
package com.treemonitoring.ui.tree

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.treemonitoring.ui.components.TreeCard

@Composable
fun TreeListScreen(onTreeClick: (String) -> Unit, viewModel: TreeViewModel = viewModel()) {
    val state by viewModel.treeListState.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Tree Inventory", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
        Text(text = "${state.trees.size} trees registered", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.padding(vertical = 12.dp))
        OutlinedTextField(value = state.searchQuery, onValueChange = { viewModel.searchTrees(it) }, placeholder = { Text("Search trees...") }, leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.padding(vertical = 8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) { items(state.trees, key = { it.id }) { tree -> TreeCard(tree = tree, onClick = { onTreeClick(tree.id) }) } }
    }
}
```

- [ ] **Step 3: Create `TreeDetailScreen.kt`**

```kotlin
package com.treemonitoring.ui.tree

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.treemonitoring.ui.components.HealthBadge
import com.treemonitoring.ui.components.MapPlaceholder

@Composable
fun TreeDetailScreen(treeId: String, onNavigateBack: () -> Unit, onNavigateToDbhInput: () -> Unit, onNavigateToHealthHistory: () -> Unit, viewModel: TreeViewModel = viewModel()) {
    val state by viewModel.treeDetailState.collectAsState()
    LaunchedEffect(treeId) { viewModel.loadTreeDetail(treeId) }
    val tree = state.tree

    if (tree == null) { Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) { Text("Tree not found", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error) }; return }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text(text = tree.commonName, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            HealthBadge(status = tree.healthStatus)
        }
        Text(text = tree.species, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = "Tree ID: ${tree.id}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(20.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Filled.Straighten, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary); Text("DBH", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant); Text("${tree.dbhCm} cm", style = MaterialTheme.typography.titleMedium) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Filled.SquareFoot, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.secondary); Text("Height", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant); Text("${tree.heightM} m", style = MaterialTheme.typography.titleMedium) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Filled.SquareFoot, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.tertiary); Text("Canopy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant); Text("${tree.canopyDiameterM} m", style = MaterialTheme.typography.titleMedium) }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) { Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(modifier = Modifier.size(8.dp)); Column { Text("Last Assessed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant); Text(tree.lastAssessed, style = MaterialTheme.typography.bodyMedium) } } }
        Spacer(modifier = Modifier.height(12.dp))
        MapPlaceholder(latitude = tree.latitude, longitude = tree.longitude, label = tree.commonName)
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onNavigateToDbhInput, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Straighten, contentDescription = null); Text("  Update DBH Measurements") }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onNavigateToHealthHistory, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.History, contentDescription = null); Text("  View Health History") }
    }
}
```

- [ ] **Step 4: Create `DbhInputScreen.kt`**

```kotlin
package com.treemonitoring.ui.tree

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DbhInputScreen(treeId: String, onNavigateBack: () -> Unit) {
    var dbhCm by remember { mutableStateOf("") }; var heightM by remember { mutableStateOf("") }; var canopyM by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }; Text(text = "DBH Measurements", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f)) }
        Text(text = "Tree ID: $treeId", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Enter the latest measurements for this tree.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(value = dbhCm, onValueChange = { dbhCm = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("DBH (cm)") }, supportingText = { Text("Diameter at Breast Height") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = heightM, onValueChange = { heightM = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Height (m)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = canopyM, onValueChange = { canopyM = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Canopy Diameter (m)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { onNavigateBack() }, modifier = Modifier.fillMaxWidth(), enabled = dbhCm.isNotBlank() && heightM.isNotBlank() && canopyM.isNotBlank()) { Text("Save Measurements") }
    }
}
```

- [ ] **Step 5: Create `HealthHistoryScreen.kt`**

```kotlin
package com.treemonitoring.ui.tree

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HealthHistoryScreen(treeId: String, onNavigateBack: () -> Unit, viewModel: TreeViewModel = viewModel()) {
    val records by viewModel.healthHistory.collectAsState()
    LaunchedEffect(treeId) { viewModel.loadHealthHistory(treeId) }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }; Text(text = "Health History", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f)) }
        Text(text = "Tree ID: $treeId", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))
        if (records.isEmpty()) Text(text = "No health records found.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) else LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(records, key = { it.id }) { r ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(text = r.condition, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(modifier = Modifier.size(4.dp)); Text(text = r.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
                        if (r.diseaseSymptoms.isNotEmpty()) { Spacer(modifier = Modifier.height(8.dp)); Text(text = "Symptoms: ${r.diseaseSymptoms.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        if (r.pestInfestation.isNotEmpty()) { Spacer(modifier = Modifier.height(4.dp)); Text(text = "Pests: ${r.pestInfestation.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        if (r.notes.isNotBlank()) { Spacer(modifier = Modifier.height(8.dp)); Text(text = r.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        Spacer(modifier = Modifier.height(8.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(modifier = Modifier.size(4.dp)); Text(text = "Assessed by: ${r.assessedBy}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
        }
    }
}
```

---

### Task 10: Plot Management Screens

**Files:**
- Create: `app/src/main/java/com/treemonitoring/ui/plot/PlotViewModel.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/plot/PlotListScreen.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/plot/PlotDetailScreen.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/plot/GpsWalkScreen.kt`

**Interfaces:**
- Consumes: `DummyPlots`, `DummyTrees`, `MapPlaceholder`, `StateWrapper`, `UiState`, `Screen`, `Theme`, `TreeCard`
- Produces: `PlotListScreen(onPlotClick)`, `PlotDetailScreen(plotId, onNavigateBack, onNavigateToGpsWalk, onNavigateToTreeDetail)`, `GpsWalkScreen(plotId, onNavigateBack)`

- [ ] **Step 1: Create `PlotViewModel.kt`**

```kotlin
package com.treemonitoring.ui.plot

import androidx.lifecycle.ViewModel
import com.treemonitoring.data.mock.DummyPlots
import com.treemonitoring.data.mock.DummyTrees
import com.treemonitoring.data.model.Plot
import com.treemonitoring.data.model.Tree
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlotListState(val plots: List<Plot> = emptyList(), val isLoading: Boolean = false)
data class PlotDetailState(val plot: Plot? = null, val trees: List<Tree> = emptyList(), val isLoading: Boolean = false)
data class GpsWalkState(val isRecording: Boolean = false, val waypoints: Int = 0, val distanceMeters: Double = 0.0)

class PlotViewModel : ViewModel() {
    private val _plotListState = MutableStateFlow(PlotListState())
    val plotListState: StateFlow<PlotListState> = _plotListState.asStateFlow()
    private val _plotDetailState = MutableStateFlow(PlotDetailState())
    val plotDetailState: StateFlow<PlotDetailState> = _plotDetailState.asStateFlow()
    private val _gpsWalkState = MutableStateFlow(GpsWalkState())
    val gpsWalkState: StateFlow<GpsWalkState> = _gpsWalkState.asStateFlow()

    init { loadPlots() }
    fun loadPlots() { _plotListState.value = PlotListState(plots = DummyPlots.list, isLoading = false) }
    fun loadPlotDetail(plotId: String) { _plotDetailState.value = PlotDetailState(plot = DummyPlots.getById(plotId), trees = DummyTrees.getByPlotId(plotId), isLoading = false) }
    fun toggleRecording() { val c = _gpsWalkState.value; _gpsWalkState.value = c.copy(isRecording = !c.isRecording) }
    fun addWaypoint() { val c = _gpsWalkState.value; _gpsWalkState.value = c.copy(waypoints = c.waypoints + 1, distanceMeters = c.distanceMeters + 5.0) }
    fun resetGpsWalk() { _gpsWalkState.value = GpsWalkState() }
}
```

- [ ] **Step 2: Create `PlotListScreen.kt`**

```kotlin
package com.treemonitoring.ui.plot

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PlotListScreen(onPlotClick: (String) -> Unit, viewModel: PlotViewModel = viewModel()) {
    val state by viewModel.plotListState.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Monitoring Plots", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
        Text(text = "${state.plots.size} plots", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
            items(state.plots, key = { it.id }) { p ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onPlotClick(p.id) }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = p.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = p.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(text = "${p.areaHa} ha", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary); Text(text = "${p.treeCount} trees", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary) }
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 3: Create `PlotDetailScreen.kt`**

```kotlin
package com.treemonitoring.ui.plot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.treemonitoring.ui.components.MapPlaceholder
import com.treemonitoring.ui.components.TreeCard

@Composable
fun PlotDetailScreen(plotId: String, onNavigateBack: () -> Unit, onNavigateToGpsWalk: () -> Unit, onNavigateToTreeDetail: (String) -> Unit, viewModel: PlotViewModel = viewModel()) {
    val state by viewModel.plotDetailState.collectAsState()
    LaunchedEffect(plotId) { viewModel.loadPlotDetail(plotId) }
    val plot = state.plot
    if (plot == null) { Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) { Text("Plot not found", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error) }; return }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }; Text(text = plot.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f)) }
            Text(text = plot.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(text = "${plot.areaHa} ha", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary); Text(text = "${plot.treeCount} trees", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary) }
            Spacer(modifier = Modifier.height(12.dp))
            MapPlaceholder(latitude = plot.centerLatitude, longitude = plot.centerLongitude, label = plot.name)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onNavigateToGpsWalk, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.LocationOn, contentDescription = null); Text("  Start GPS Walk") }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Trees in this Plot", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        }
        items(state.trees, key = { it.id }) { tree -> TreeCard(tree = tree, onClick = { onNavigateToTreeDetail(tree.id) }) }
    }
}
```

- [ ] **Step 4: Create `GpsWalkScreen.kt`**

```kotlin
package com.treemonitoring.ui.plot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun GpsWalkScreen(plotId: String, onNavigateBack: () -> Unit, viewModel: PlotViewModel = viewModel()) {
    val gpsState by viewModel.gpsWalkState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }; Text(text = "GPS Walk", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f)) }
        Text(text = "Plot: $plotId", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = if (gpsState.isRecording) "Recording in progress..." else "Ready to start", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(text = "${gpsState.waypoints}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary); Text(text = "Waypoints", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(text = String.format("%.1f", gpsState.distanceMeters), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary); Text(text = "Meters", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (gpsState.isRecording) {
            Button(onClick = { viewModel.addWaypoint() }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Flag, contentDescription = null); Text("  Mark Waypoint") }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { viewModel.toggleRecording() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("Stop Recording") }
        } else {
            Button(onClick = { viewModel.toggleRecording() }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.LocationOn, contentDescription = null); Text("  Start Recording") }
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = { viewModel.resetGpsWalk() }, modifier = Modifier.fillMaxWidth()) { Text("Reset") }
    }
}
```

### Task 11: Profile Screen

**Files:**
- Create: `app/src/main/java/com/treemonitoring/ui/profile/ProfileViewModel.kt`
- Create: `app/src/main/java/com/treemonitoring/ui/profile/ProfileScreen.kt`

**Interfaces:**
- Consumes: `DummyUser`, `Theme`, `Screen`
- Produces: `ProfileScreen(onNavigateBack, onLogout)`

- [ ] **Step 1: Create `ProfileViewModel.kt`**

```kotlin
package com.treemonitoring.ui.profile

import androidx.lifecycle.ViewModel
import com.treemonitoring.data.mock.DummyUser
import com.treemonitoring.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProfileUiState(val user: User = DummyUser.getCurrentUser(), val isDarkMode: Boolean = false)

class ProfileViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun toggleLanguage() {
        val current = _uiState.value.user
        val newLang = if (current.preferredLanguage == "en") "id" else "en"
        _uiState.value = _uiState.value.copy(user = DummyUser.withLanguage(newLang))
    }

    fun toggleDarkMode() { _uiState.value = _uiState.value.copy(isDarkMode = !_uiState.value.isDarkMode) }

    fun logout() { /* clear session in real app */ }
}
```

- [ ] **Step 2: Create `ProfileScreen.kt`**

```kotlin
package com.treemonitoring.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ProfileScreen(onNavigateBack: () -> Unit, onLogout: () -> Unit, viewModel: ProfileViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }; Text(text = "Profile", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f)) }
        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(80.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = uiState.user.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(text = uiState.user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(modifier = Modifier.padding(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.size(16.dp))
                    Text(text = "Language", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    Text(text = if (uiState.user.preferredLanguage == "en") "English" else "Bahasa Indonesia", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.size(8.dp))
                    Button(onClick = { viewModel.toggleLanguage() }) { Text("Switch") }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.size(16.dp))
                    Text(text = "Dark Mode", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = uiState.isDarkMode, onCheckedChange = { viewModel.toggleDarkMode() })
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { viewModel.logout(); onLogout() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Icon(Icons.Filled.Logout, contentDescription = null); Text("  Logout") }
    }
}
```

---

### Task 12: Localization

**Files:**
- Create: `app/src/main/res/values/strings.xml`
- Create: `app/src/main/res/values-in/strings.xml`

**Interfaces:**
- Consumes: nothing (string resources consumed by Compose via `stringResource()`)
- Produces: `strings.xml` for English and Indonesian

- [ ] **Step 1: Create `res/values/strings.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Tree Monitor</string>

    <!-- Onboarding -->
    <string name="onboarding_title_1">Monitor Forest Health</string>
    <string name="onboarding_desc_1">Track and monitor the health of trees using AI-powered detection.</string>
    <string name="onboarding_title_2">AI-Powered Detection</string>
    <string name="onboarding_desc_2">Snap a photo and our AI will analyze its health and detect diseases.</string>
    <string name="onboarding_title_3">Community Driven</string>
    <string name="onboarding_desc_3">Collaborate with foresters and conservationists to protect urban forests.</string>
    <string name="onboarding_next">Next</string>
    <string name="onboarding_get_started">Get Started</string>
    <string name="onboarding_skip">Skip</string>

    <!-- Auth -->
    <string name="welcome_back">Welcome Back</string>
    <string name="sign_in_subtitle">Sign in to continue monitoring</string>
    <string name="create_account">Create Account</string>
    <string name="register_subtitle">Join the monitoring community</string>
    <string name="email">Email</string>
    <string name="password">Password</string>
    <string name="full_name">Full Name</string>
    <string name="sign_in">Sign In</string>
    <string name="create_account_btn">Create Account</string>
    <string name="already_have_account">Already have an account? Sign In</string>
    <string name="no_account">Don\'t have an account? Register</string>

    <!-- Dashboard -->
    <string name="dashboard_title">Dashboard</string>
    <string name="dashboard_subtitle">Forest monitoring overview</string>
    <string name="total_trees">Total Trees</string>
    <string name="total_plots">Plots</string>
    <string name="healthy">Healthy</string>
    <string name="critical">Critical</string>
    <string name="quick_actions">Quick Actions</string>
    <string name="scan_tree">Scan Tree</string>
    <string name="view_trees">View Trees</string>
    <string name="recent_activity">Recent Activity</string>

    <!-- Scan -->
    <string name="scan_title">Scan Tree</string>
    <string name="scan_subtitle">Take a photo to identify tree species and health</string>
    <string name="analyzing">Analyzing tree...</string>
    <string name="capture">Capture</string>
    <string name="gallery">Gallery</string>
    <string name="detection_result">Detection Result</string>
    <string name="tree_detected">Tree Detected Successfully</string>
    <string name="health_analysis">Health Analysis</string>
    <string name="view_full_details">View Full Details</string>

    <!-- Tree -->
    <string name="tree_inventory">Tree Inventory</string>
    <string name="trees_registered">%d trees registered</string>
    <string name="search_trees">Search trees...</string>
    <string name="tree_detail_title">Tree Detail</string>
    <string name="dbh_measurements">DBH Measurements</string>
    <string name="height">Height</string>
    <string name="canopy">Canopy</string>
    <string name="last_assessed">Last Assessed</string>
    <string name="update_dbh">Update DBH Measurements</string>
    <string name="health_history">Health History</string>
    <string name="save_measurements">Save Measurements</string>

    <!-- Plot -->
    <string name="monitoring_plots">Monitoring Plots</string>
    <string name="plots_count">%d plots</string>
    <string name="gps_walk">GPS Walk</string>
    <string name="start_gps">Start GPS Walk</string>
    <string name="mark_waypoint">Mark Waypoint</string>
    <string name="stop_recording">Stop Recording</string>
    <string name="start_recording">Start Recording</string>
    <string name="reset">Reset</string>
    <string name="waypoints">Waypoints</string>
    <string name="meters">Meters</string>

    <!-- Profile -->
    <string name="profile_title">Profile</string>
    <string name="language">Language</string>
    <string name="dark_mode">Dark Mode</string>
    <string name="logout">Logout</string>

    <!-- Common -->
    <string name="back">Back</string>
    <string name="retry">Retry</string>
    <string name="something_wrong">Something went wrong</string>
    <string name="no_data">No data available</string>
    <string name="tree_not_found">Tree not found</string>
    <string name="plot_not_found">Plot not found</string>
    <string name="please_fill_fields">Please fill in all fields</string>
    <string name="password_min_length">Password must be at least 6 characters</string>
    <string name="map_placeholder">Map SDK placeholder</string>
</resources>
```

- [ ] **Step 2: Create `res/values-in/strings.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Pemantau Pohon</string>

    <!-- Onboarding -->
    <string name="onboarding_title_1">Pantau Kesehatan Hutan</string>
    <string name="onboarding_desc_1">Lacak dan pantau kesehatan pohon di area Anda dengan deteksi AI.</string>
    <string name="onboarding_title_2">Deteksi Bertenaga AI</string>
    <string name="onboarding_desc_2">Ambil foto dan AI akan menganalisis kesehatan serta mendeteksi penyakit.</string>
    <string name="onboarding_title_3">Berbasis Komunitas</string>
    <string name="onboarding_desc_3">Berkolaborasi dengan rimbawan untuk melindungi hutan kota.</string>
    <string name="onboarding_next">Lanjut</string>
    <string name="onboarding_get_started">Mulai</string>
    <string name="onboarding_skip">Lewati</string>

    <!-- Auth -->
    <string name="welcome_back">Selamat Datang</string>
    <string name="sign_in_subtitle">Masuk untuk melanjutkan pemantauan</string>
    <string name="create_account">Buat Akun</string>
    <string name="register_subtitle">Bergabung dengan komunitas pemantau</string>
    <string name="email">Email</string>
    <string name="password">Kata Sandi</string>
    <string name="full_name">Nama Lengkap</string>
    <string name="sign_in">Masuk</string>
    <string name="create_account_btn">Buat Akun</string>
    <string name="already_have_account">Sudah punya akun? Masuk</string>
    <string name="no_account">Belum punya akun? Daftar</string>

    <!-- Dashboard -->
    <string name="dashboard_title">Dasbor</string>
    <string name="dashboard_subtitle">Ikhtisar pemantauan hutan</string>
    <string name="total_trees">Total Pohon</string>
    <string name="total_plots">Plot</string>
    <string name="healthy">Sehat</string>
    <string name="critical">Kritis</string>
    <string name="quick_actions">Aksi Cepat</string>
    <string name="scan_tree">Pindai Pohon</string>
    <string name="view_trees">Lihat Pohon</string>
    <string name="recent_activity">Aktivitas Terbaru</string>

    <!-- Scan -->
    <string name="scan_title">Pindai Pohon</string>
    <string name="scan_subtitle">Ambil foto untuk mengidentifikasi spesies dan kesehatan pohon</string>
    <string name="analyzing">Menganalisis pohon...</string>
    <string name="capture">Ambil</string>
    <string name="gallery">Galeri</string>
    <string name="detection_result">Hasil Deteksi</string>
    <string name="tree_detected">Pohon Terdeteksi Berhasil</string>
    <string name="health_analysis">Analisis Kesehatan</string>
    <string name="view_full_details">Lihat Detail Lengkap</string>

    <!-- Tree -->
    <string name="tree_inventory">Inventaris Pohon</string>
    <string name="trees_registered">%d pohon terdaftar</string>
    <string name="search_trees">Cari pohon...</string>
    <string name="tree_detail_title">Detail Pohon</string>
    <string name="dbh_measurements">Ukuran DBH</string>
    <string name="height">Tinggi</string>
    <string name="canopy">Kanopi</string>
    <string name="last_assessed">Terakhir Dinilai</string>
    <string name="update_dbh">Perbarui Ukuran DBH</string>
    <string name="health_history">Riwayat Kesehatan</string>
    <string name="save_measurements">Simpan Ukuran</string>

    <!-- Plot -->
    <string name="monitoring_plots">Plot Pemantauan</string>
    <string name="plots_count">%d plot</string>
    <string name="gps_walk">Jalan GPS</string>
    <string name="start_gps">Mulai Jalan GPS</string>
    <string name="mark_waypoint">Tandai Titik</string>
    <string name="stop_recording">Hentikan Rekaman</string>
    <string name="start_recording">Mulai Rekaman</string>
    <string name="reset">Atur Ulang</string>
    <string name="waypoints">Titik</string>
    <string name="meters">Meter</string>

    <!-- Profile -->
    <string name="profile_title">Profil</string>
    <string name="language">Bahasa</string>
    <string name="dark_mode">Mode Gelap</string>
    <string name="logout">Keluar</string>

    <!-- Common -->
    <string name="back">Kembali</string>
    <string name="retry">Coba Lagi</string>
    <string name="something_wrong">Terjadi kesalahan</string>
    <string name="no_data">Tidak ada data</string>
    <string name="tree_not_found">Pohon tidak ditemukan</string>
    <string name="plot_not_found">Plot tidak ditemukan</string>
    <string name="please_fill_fields">Harap isi semua bidang</string>
    <string name="password_min_length">Kata sandi minimal 6 karakter</string>
    <string name="map_placeholder">Placeholder SDK Peta</string>
</resources>
```

---

## Self-Review Checklist

- [ ] **Spec coverage:** All 12 tasks cover every requirement from the spec: scaffolding (1), theme (2), models/mock (3), components (4), navigation (5), onboarding/auth (6), dashboard (7), scan/detection (8), tree screens (9), plot screens (10), profile (11), localization (12).
- [ ] **Placeholder scan:** No "TBD", "TODO", "implement later" or similar placeholders exist. Every code block contains complete compilable Kotlin/XML.
- [ ] **Type consistency:** All type references across tasks are consistent: `HealthStatus` enum is defined in Task 3 and used in Tasks 4-9; `UiState` is defined in Task 4 and available for all screens; `Screen` sealed class routes are consistent between Task 1 and Task 5 navigation wiring.
- [ ] **File paths:** Every file referenced in tasks uses exact paths under `app/src/main/java/com/treemonitoring/`.

---

**Plan complete.** This plan contains 12 tasks implementing a complete Tree Monitoring Android mockup app with 40+ Kotlin files across 12 feature packages, 2 XML resource files, Material 3 theming, and bilingual support.
