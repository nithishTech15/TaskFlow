package com.taskflow.data.repository

import com.taskflow.data.local.UserDao
import com.taskflow.data.local.UserEntity
import com.taskflow.data.local.toDomain
import com.taskflow.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultUserRepository @Inject constructor(
    private val userDao: UserDao,
) : UserRepository {

    override fun observeUser(): Flow<User> =
        userDao.observeLatestUser().map { entity ->
            entity?.toDomain() ?: User()
        }

    override suspend fun loginOrRegister(name: String, email: String, password: String): User {
        val trimmedEmail = email.trim()
        val trimmedName = name.trim()

        userDao.logoutAllUsers()

        // 1. Check if user with this email already exists
        val existingUserByEmail = if (trimmedEmail.isNotBlank()) userDao.getByEmail(trimmedEmail) else null

        // 2. Or check if there is an existing blank user created during onboarding
        val blankUser = userDao.getBlankUser() ?: userDao.getLatestUser()?.takeIf { it.email.isBlank() }

        val userToSave = when {
            existingUserByEmail != null -> {
                existingUserByEmail.copy(
                    name = trimmedName.ifBlank { existingUserByEmail.name },
                    passwordHash = password.ifBlank { existingUserByEmail.passwordHash },
                    isLoggedIn = true,
                    hasCompletedOnboarding = true,
                )
            }
            blankUser != null -> {
                blankUser.copy(
                    name = trimmedName,
                    email = trimmedEmail,
                    passwordHash = password,
                    isLoggedIn = true,
                    hasCompletedOnboarding = true,
                )
            }
            else -> {
                UserEntity(
                    name = trimmedName,
                    email = trimmedEmail,
                    passwordHash = password,
                    isLoggedIn = true,
                    hasCompletedOnboarding = true,
                )
            }
        }

        val id = userDao.insert(userToSave)
        val finalUser = userToSave.copy(id = id)

        // Clean up any remaining blank duplicate records
        userDao.deleteBlankUsersExcept(id)

        return finalUser.toDomain()
    }

    override suspend fun completeOnboarding() {
        val latest = userDao.getLatestUser()
        if (latest != null) {
            userDao.update(latest.copy(hasCompletedOnboarding = true))
        } else {
            userDao.insert(
                UserEntity(
                    name = "",
                    email = "",
                    hasCompletedOnboarding = true,
                    isLoggedIn = false,
                )
            )
        }
    }

    override suspend fun logout() {
        userDao.logoutAllUsers()
    }
}
