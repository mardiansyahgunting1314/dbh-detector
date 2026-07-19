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
