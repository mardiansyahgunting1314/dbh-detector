package com.treemonitoring.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.treemonitoring.R
import com.treemonitoring.Settings

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val settings = Settings(LocalContext.current)
    val start = remember { if (settings.introSeen) "trees" else "intro" }
    // A string to show once on the list, or 0.
    var message by rememberSaveable { mutableStateOf(0) }
    // Never pops the last screen, which would leave an empty one.
    val back: () -> Unit = { if (nav.previousBackStackEntry != null) nav.popBackStack() }

    NavHost(nav, start) {
        composable("intro") {
            IntroScreen(onStart = {
                settings.introSeen = true
                nav.navigate("trees") { popUpTo("intro") { inclusive = true } }
            })
        }
        composable("trees") {
            TreeListScreen(
                message, onMessageShown = { message = 0 },
                onMeasure = { nav.navigate("measure") },
                onTree = { nav.navigate("tree/$it") },
                onData = { nav.navigate("data") },
                onAbout = { nav.navigate("about") }
            )
        }
        composable("measure") {
            MeasureScreen(onSaved = { message = R.string.saved; back() }, onBack = back)
        }
        composable("tree/{id}", listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            TreeScreen(
                entry.arguments?.getLong("id") ?: 0,
                onDeleted = { message = R.string.deleted; back() }, onBack = back
            )
        }
        composable("data") { DataScreen(onReset = { message = R.string.reset_done; back() }, onBack = back) }
        composable("about") { AboutScreen(onBack = back) }
    }
}
