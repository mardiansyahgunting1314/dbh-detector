package com.treemonitoring.ui.auth

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUiState(val email: String = "", val password: String = "", val name: String = "", val isLoading: Boolean = false, val errorMessage: String? = null)

class AuthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun updateEmail(e: String) { _uiState.value = _uiState.value.copy(email = e) }
    fun updatePassword(p: String) { _uiState.value = _uiState.value.copy(password = p) }
    fun updateName(n: String) { _uiState.value = _uiState.value.copy(name = n) }

    fun login(onSuccess: () -> Unit) {
        val s = _uiState.value
        if (s.email.isBlank() || s.password.isBlank()) { _uiState.value = s.copy(errorMessage = "Please fill in all fields"); return }
        if (s.password.length < 6) { _uiState.value = s.copy(errorMessage = "Password must be at least 6 characters"); return }
        onSuccess()
    }

    fun register(onSuccess: () -> Unit) {
        val s = _uiState.value
        if (s.email.isBlank() || s.password.isBlank() || s.name.isBlank()) { _uiState.value = s.copy(errorMessage = "Please fill in all fields"); return }
        if (s.password.length < 6) { _uiState.value = s.copy(errorMessage = "Password must be at least 6 characters"); return }
        onSuccess()
    }

    fun clearError() { _uiState.value = _uiState.value.copy(errorMessage = null) }
}
