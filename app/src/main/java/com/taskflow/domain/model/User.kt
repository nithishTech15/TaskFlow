package com.taskflow.domain.model

/**
 * Domain representation of a registered/logged-in user.
 */
data class User(
    val id: Long = 0L,
    val name: String = "",
    val email: String = "",
    val isLoggedIn: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
)
