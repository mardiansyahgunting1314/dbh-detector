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
