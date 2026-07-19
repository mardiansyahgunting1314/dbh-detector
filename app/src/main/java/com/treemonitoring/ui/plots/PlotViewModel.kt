package com.treemonitoring.ui.plots

import androidx.lifecycle.ViewModel
import com.treemonitoring.data.dummy.DummyPlots
import com.treemonitoring.data.dummy.DummyTrees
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
