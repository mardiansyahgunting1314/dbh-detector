package com.treemonitoring.ui.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.treemonitoring.data.dummy.DummyTrees
import com.treemonitoring.data.model.Tree
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ScanUiState {
    data object Idle : ScanUiState()
    data object Capturing : ScanUiState()
    data object Analyzing : ScanUiState()
    data class Result(val tree: Tree) : ScanUiState()
    data class Error(val message: String) : ScanUiState()
}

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
        viewModelScope.launch {
            kotlinx.coroutines.delay(1500)
            val mockResult = DummyTrees.list.random()
            _uiState.value = ScanUiState.Result(mockResult)
        }
    }

    fun reset() { _uiState.value = ScanUiState.Idle; _capturedImageUri.value = null }
}
