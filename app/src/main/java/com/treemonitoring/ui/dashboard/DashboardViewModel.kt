package com.treemonitoring.ui.dashboard

import androidx.lifecycle.ViewModel
import com.treemonitoring.data.dummy.DummyPlots
import com.treemonitoring.data.dummy.DummyTrees
import com.treemonitoring.data.model.HealthStatus
import com.treemonitoring.ui.components.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DashboardData(
    val totalTrees: Int = 0,
    val totalPlots: Int = 0,
    val healthyTrees: Int = 0,
    val criticalTrees: Int = 0,
    val recentAssessments: List<String> = emptyList()
)

class DashboardViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<DashboardData>>(UiState.Loading)
    val uiState: StateFlow<UiState<DashboardData>> = _uiState.asStateFlow()

    init { loadDashboard() }

    fun loadDashboard() {
        val trees = DummyTrees.list
        val data = DashboardData(
            totalTrees = trees.size,
            totalPlots = DummyPlots.list.size,
            healthyTrees = trees.count { it.healthStatus == HealthStatus.HEALTHY },
            criticalTrees = trees.count { it.healthStatus == HealthStatus.CRITICAL },
            recentAssessments = trees.sortedByDescending { it.lastAssessed }
                .take(5)
                .map { "${it.commonName} - ${it.lastAssessed}" }
        )
        _uiState.value = UiState.Success(data)
    }
}
