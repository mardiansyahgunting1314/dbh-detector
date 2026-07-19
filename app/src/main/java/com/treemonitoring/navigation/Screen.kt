package com.treemonitoring.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("auth/login")
    data object Register : Screen("auth/register")
    data object Dashboard : Screen("dashboard")
    data object Scan : Screen("scan")
    data object DetectionResult : Screen("scan/result/{treeId}") {
        fun createRoute(treeId: String) = "scan/result/$treeId"
    }
    data object TreeList : Screen("trees")
    data object TreeDetail : Screen("trees/{treeId}") {
        fun createRoute(treeId: String) = "trees/$treeId"
    }
    data object DbhInput : Screen("trees/{treeId}/dbh") {
        fun createRoute(treeId: String) = "trees/$treeId/dbh"
    }
    data object HealthHistory : Screen("trees/{treeId}/health-history") {
        fun createRoute(treeId: String) = "trees/$treeId/health-history"
    }
    data object PlotList : Screen("plots")
    data object PlotDetail : Screen("plots/{plotId}") {
        fun createRoute(plotId: String) = "plots/$plotId"
    }
    data object GpsWalk : Screen("plots/new/gps-walk")
    data object Profile : Screen("profile")
}
