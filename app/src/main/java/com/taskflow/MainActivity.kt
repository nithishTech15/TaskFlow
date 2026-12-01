package com.taskflow

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taskflow.ui.Entry.AuthViewModel
import com.taskflow.ui.Entry.LoginScreen
import com.taskflow.ui.Entry.OnboardingScreen
import com.taskflow.ui.Entry.TaskFlowSplashScreen
import com.taskflow.ui.home.HomeScreen
import com.taskflow.ui.task.TaskViewModel
import com.taskflow.ui.theme.TaskFlowTheme
import dagger.hilt.android.AndroidEntryPoint

enum class ScreenState {
    SPLASH,
    ONBOARDING,
    LOGIN,
    MAIN_TASK
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val taskViewModel: TaskViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            var showSplash by rememberSaveable { mutableStateOf(true) }
            val user by authViewModel.userState.collectAsStateWithLifecycle()
            val isDarkTheme = isSystemInDarkTheme()

            // Compute current screen state
            val currentScreenState = when {
                showSplash -> ScreenState.SPLASH
                !user.hasCompletedOnboarding -> ScreenState.ONBOARDING
                !user.isLoggedIn -> ScreenState.LOGIN
                else -> ScreenState.MAIN_TASK
            }

            LaunchedEffect(currentScreenState, isDarkTheme) {
                val useDarkBars = currentScreenState == ScreenState.SPLASH || isDarkTheme
                val barStyle = if (useDarkBars) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
            }

            TaskFlowTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Crossfade(
                        targetState = currentScreenState,
                        animationSpec = tween(durationMillis = 450),
                        label = "ScreenStateTransition",
                    ) { screen ->
                        when (screen) {
                            ScreenState.SPLASH -> {
                                TaskFlowSplashScreen(
                                    onSplashFinished = { showSplash = false },
                                )
                            }
                            ScreenState.ONBOARDING -> {
                                OnboardingScreen(
                                    onSkip = { authViewModel.completeOnboarding() },
                                    onComplete = { authViewModel.completeOnboarding() },
                                )
                            }
                            ScreenState.LOGIN -> {
                                LoginScreen(
                                    onLoginSuccess = { name, email, password ->
                                        authViewModel.loginUser(name, email, password)
                                    },
                                )
                            }
                            ScreenState.MAIN_TASK -> {
                                HomeScreen(
                                    taskViewModel = taskViewModel,
                                    user = user,
                                    onLogout = { authViewModel.logout() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
