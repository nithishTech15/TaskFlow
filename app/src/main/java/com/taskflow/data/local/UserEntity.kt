package com.taskflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.taskflow.domain.model.User

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val email: String,
    val passwordHash: String = "",
    val isLoggedIn: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

fun UserEntity.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    isLoggedIn = isLoggedIn,
    hasCompletedOnboarding = hasCompletedOnboarding,
)

fun User.toEntity(passwordHash: String = ""): UserEntity = UserEntity(
    id = id,
    name = name,
    email = email,
    passwordHash = passwordHash,
    isLoggedIn = isLoggedIn,
    hasCompletedOnboarding = hasCompletedOnboarding,
)
