package com.treemonitoring.data.dummy

import com.treemonitoring.data.model.User

object DummyUser {
    val currentUser = User("USR001", "Budi Santoso", "budi.santoso@example.com", null, true, "en")
    fun getCurrentUser(): User = currentUser
    fun withLanguage(language: String): User = currentUser.copy(preferredLanguage = language)
}
