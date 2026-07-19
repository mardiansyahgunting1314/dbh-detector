package com.treemonitoring.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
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
import com.treemonitoring.ui.plots.GpsWalkScreen
import com.treemonitoring.ui.plots.PlotDetailScreen
import com.treemonitoring.ui.plots.PlotListScreen
import com.treemonitoring.ui.profile.ProfileScreen
import com.treemonitoring.ui.scan.DetectionResultScreen
import com.treemonitoring.ui.scan.ScanScreen
import com.treemonitoring.ui.trees.DbhInputScreen
import com.treemonitoring.ui.trees.HealthHistoryScreen
import com.treemonitoring.ui.trees.TreeDetailScreen
import com.treemonitoring.ui.trees.TreeListScreen

private val bottomNavRoutes = setOf(
    Screen.Dashboard.route,
    Screen.TreeList.route,
    Screen.PlotList.route
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Onboarding.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onGetStarted = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onRegisterClick = {
                        navController.navigate(Screen.Register.route)
                    },
                    onGuestClick = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    },
                    onBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onScanClick = { navController.navigate(Screen.Scan.route) },
                    onDbhClick = { /* TODO: Navigate to DBH */ },
                    onNewPlotClick = { navController.navigate(Screen.GpsWalk.route) },
                    onProfileClick = { navController.navigate(Screen.Profile.route) }
                )
            }

            composable(Screen.Scan.route) {
                ScanScreen(
                    onDetectionComplete = { treeId ->
                        navController.navigate(Screen.DetectionResult.createRoute(treeId)) {
                            popUpTo(Screen.Scan.route) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.DetectionResult.route,
                arguments = listOf(navArgument("treeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val treeId = backStackEntry.arguments?.getString("treeId") ?: ""
                DetectionResultScreen(
                    treeId = treeId,
                    onSave = {
                        navController.navigate(Screen.TreeList.route) {
                            popUpTo(Screen.Dashboard.route)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.TreeList.route) {
                TreeListScreen(
                    onTreeClick = { treeId ->
                        navController.navigate(Screen.TreeDetail.createRoute(treeId))
                    },
                    onScanClick = { navController.navigate(Screen.Scan.route) }
                )
            }

            composable(
                route = Screen.TreeDetail.route,
                arguments = listOf(navArgument("treeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val treeId = backStackEntry.arguments?.getString("treeId") ?: ""
                TreeDetailScreen(
                    treeId = treeId,
                    onDbhClick = {
                        navController.navigate(Screen.DbhInput.createRoute(treeId))
                    },
                    onHealthHistoryClick = {
                        navController.navigate(Screen.HealthHistory.createRoute(treeId))
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.DbhInput.route,
                arguments = listOf(navArgument("treeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val treeId = backStackEntry.arguments?.getString("treeId") ?: ""
                DbhInputScreen(
                    treeId = treeId,
                    onSaved = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.HealthHistory.route,
                arguments = listOf(navArgument("treeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val treeId = backStackEntry.arguments?.getString("treeId") ?: ""
                HealthHistoryScreen(
                    treeId = treeId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.PlotList.route) {
                PlotListScreen(
                    onPlotClick = { plotId ->
                        navController.navigate(Screen.PlotDetail.createRoute(plotId))
                    },
                    onNewPlotClick = { navController.navigate(Screen.GpsWalk.route) }
                )
            }

            composable(
                route = Screen.PlotDetail.route,
                arguments = listOf(navArgument("plotId") { type = NavType.StringType })
            ) { backStackEntry ->
                val plotId = backStackEntry.arguments?.getString("plotId") ?: ""
                PlotDetailScreen(
                    plotId = plotId,
                    onTreeClick = { treeId ->
                        navController.navigate(Screen.TreeDetail.createRoute(treeId))
                    },
                    onRemeasure = { navController.navigate(Screen.GpsWalk.route) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.GpsWalk.route) {
                GpsWalkScreen(
                    onSaved = {
                        navController.navigate(Screen.PlotList.route) {
                            popUpTo(Screen.Dashboard.route)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
