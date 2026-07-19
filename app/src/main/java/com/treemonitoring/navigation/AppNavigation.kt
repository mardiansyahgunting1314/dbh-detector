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
