package com.treemonitoring.data.model

data class User(
    val id: String, val name: String, val email: String,
    val avatarUrl: String?, val isLoggedIn: Boolean, val preferredLanguage: String
)
