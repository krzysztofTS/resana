package com.example.resana.model

/**
 * Represents the current authentication state of the user.
 */
data class UserSession(
    val isAuthenticated: Boolean = false,
    val username: String? = null
)
