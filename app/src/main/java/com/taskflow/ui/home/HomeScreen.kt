package com.taskflow.ui.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskflow.domain.model.User
import com.taskflow.ui.home.components.AddTaskDialog
import com.taskflow.ui.home.tabs.AllTasksTab
import com.taskflow.ui.home.tabs.PlanTab
import com.taskflow.ui.home.tabs.ProfileTab
import com.taskflow.ui.home.tabs.ProjectsTab
import com.taskflow.ui.task.TaskViewModel
import com.taskflow.ui.theme.AccentIndigo
import com.taskflow.ui.theme.DarkBgBase
import com.taskflow.ui.theme.DarkCardBorder
import com.taskflow.ui.theme.DarkCardSurface
import com.taskflow.ui.theme.DarkInputBg
import com.taskflow.ui.theme.DarkTextSecondary

enum class HomeTab(
    val title: String,
    val icon: ImageVector,
) {
    TODAY("Today", Icons.Rounded.CheckCircleOutline),
    PLAN("Plan", Icons.Rounded.CalendarToday),
    PROJECTS("AI", Icons.Rounded.AutoAwesome),
    PROFILE("Insights", Icons.Rounded.Person),
}

@Composable
fun HomeScreen(
    taskViewModel: TaskViewModel,
    user: User,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableStateOf(HomeTab.TODAY) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBgBase,
        bottomBar = {
            NavigationBar(
                containerColor = DarkCardSurface,
                tonalElevation = 8.dp,
                modifier = Modifier.border(1.dp, DarkCardBorder),
            ) {
                HomeTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AccentIndigo,
                            selectedTextColor = AccentIndigo,
                            indicatorColor = DarkInputBg,
                            unselectedIconColor = DarkTextSecondary,
                            unselectedTextColor = DarkTextSecondary,
                        ),
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab != HomeTab.PROFILE) {
                FloatingActionButton(
                    onClick = { showAddTaskDialog = true },
                    shape = CircleShape,
                    containerColor = AccentIndigo,
                    contentColor = Color.White,
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Task",
                    )
                }
            }
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBgBase)
                .padding(paddingValues),
        ) {
            Crossfade(
                targetState = selectedTab,
                animationSpec = tween(durationMillis = 300),
                label = "HomeTabTransition",
            ) { tab ->
                when (tab) {
                    HomeTab.TODAY -> AllTasksTab(viewModel = taskViewModel)
                    HomeTab.PLAN -> PlanTab(viewModel = taskViewModel)
                    HomeTab.PROJECTS -> ProjectsTab(viewModel = taskViewModel)
                    HomeTab.PROFILE -> ProfileTab(user = user, onLogout = onLogout)
                }
            }
        }
    }

    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { title, description, priority, category, dueDate, scheduledTime ->
                taskViewModel.addTask(
                    title = title,
                    description = description,
                    priority = priority,
                    category = category,
                    dueDate = dueDate,
                    scheduledTime = scheduledTime,
                )
                showAddTaskDialog = false
            },
            onLocalAiParse = { prompt ->
                taskViewModel.parseAndCreateWithLocalAi(prompt)
                showAddTaskDialog = false
            },
        )
    }
}
