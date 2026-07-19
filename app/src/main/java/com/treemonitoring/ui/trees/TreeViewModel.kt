package com.treemonitoring.ui.trees

import androidx.lifecycle.ViewModel
import com.treemonitoring.data.dummy.DummyTrees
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
