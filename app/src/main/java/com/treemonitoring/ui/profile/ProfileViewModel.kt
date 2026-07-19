package com.treemonitoring.ui.profile

import androidx.lifecycle.ViewModel
import com.treemonitoring.data.dummy.DummyPlots
import com.treemonitoring.data.dummy.DummyTrees
import com.treemonitoring.data.dummy.DummyUser
import com.treemonitoring.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProfileState(
    val user: User = DummyUser.currentUser,
    val totalTrees: Int = DummyTrees.list.size,
    val totalPlots: Int = DummyPlots.list.size,
    val isDarkTheme: Boolean = false
)

class ProfileViewModel : ViewModel() {
    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    fun toggleLanguage() {
        val newLang = if (_state.value.user.preferredLanguage == "en") "id" else "en"
        _state.value = _state.value.copy(user = DummyUser.withLanguage(newLang))
    }

    fun toggleTheme() {
        _state.value = _state.value.copy(isDarkTheme = !_state.value.isDarkTheme)
    }
}
