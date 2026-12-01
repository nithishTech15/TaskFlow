package com.taskflow.ui.Entry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskflow.data.repository.UserRepository
import com.taskflow.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {

    val userState: StateFlow<User> = userRepository.observeUser()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = User(),
        )

    fun completeOnboarding() {
        viewModelScope.launch {
            userRepository.completeOnboarding()
        }
    }

    fun loginUser(name: String, email: String, password: String = "") {
        viewModelScope.launch {
            userRepository.loginOrRegister(name, email, password)
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
        }
    }
}
