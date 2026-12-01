package com.taskflow.data.repository

import com.taskflow.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun observeUser(): Flow<User>
    suspend fun loginOrRegister(name: String, email: String, password: String): User
    suspend fun completeOnboarding()
    suspend fun logout()
}
