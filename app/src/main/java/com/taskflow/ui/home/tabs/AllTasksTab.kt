package com.taskflow.ui.home.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taskflow.domain.model.Priority
import com.taskflow.domain.model.Task
import com.taskflow.ui.task.TaskFilter
import com.taskflow.ui.task.TaskViewModel
import com.taskflow.ui.theme.AccentCyan
import com.taskflow.ui.theme.AccentIndigo
import com.taskflow.ui.theme.DarkBgBase
import com.taskflow.ui.theme.DarkCardBorder
import com.taskflow.ui.theme.DarkCardSurface
import com.taskflow.ui.theme.DarkInputBg
import com.taskflow.ui.theme.DarkTextSecondary
import com.taskflow.ui.theme.SplashSubtitleColor

@Composable
fun AllTasksTab(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier,
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val tasks by viewModel.filteredTasks.collectAsStateWithLifecycle()
    var selectedTaskForBreakdown by remember { mutableStateOf<Task?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBgBase)
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "All tasks",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar matching Dark Splash Theme
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Search tasks", color = DarkTextSecondary) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = DarkTextSecondary,
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentIndigo,
                unfocusedBorderColor = DarkCardBorder,
                focusedContainerColor = DarkCardSurface,
                unfocusedContainerColor = DarkCardSurface,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Filter Chips (All, Today, Upcoming, Done)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(TaskFilter.entries.toTypedArray()) { filter ->
                val isSelected = filter == selectedFilter
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setFilter(filter) },
                    label = {
                        Text(
                            text = filter.label,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentIndigo,
                        selectedLabelColor = Color.White,
                        containerColor = DarkInputBg,
                        labelColor = SplashSubtitleColor,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = DarkCardBorder,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Task Cards List
        if (tasks.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 60.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "No tasks found",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkTextSecondary,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskCardItem(
                        task = task,
                        onToggleComplete = { completed -> viewModel.toggleCompleted(task, completed) },
                        onDelete = { viewModel.deleteTask(task) },
                        onAiAnalyze = { selectedTaskForBreakdown = task },
                    )
                }
            }
        }
    }

    // AI Breakdown Dialog powered by SLM Engine
    selectedTaskForBreakdown?.let { task ->
        val substeps = viewModel.getTaskSubsteps(task.title)
        AlertDialog(
            onDismissRequest = { selectedTaskForBreakdown = null },
            containerColor = DarkCardSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AccentIndigo,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SLM AI Task Breakdown", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Goal: ${task.title}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                    Text(
                        text = "AI Sub-Steps:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = SplashSubtitleColor,
                    )
                    substeps.forEachIndexed { index, step ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkInputBg,
                            modifier = Modifier.fillMaxWidth().border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp)),
                        ) {
                            Text(
                                text = "${index + 1}. $step",
                                fontSize = 13.sp,
                                color = Color.White,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedTaskForBreakdown = null },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                ) {
                    Text("Done")
                }
            },
        )
    }
}

@Composable
fun TaskCardItem(
    task: Task,
    onToggleComplete: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onAiAnalyze: () -> Unit = {},
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = onToggleComplete,
                    colors = CheckboxDefaults.colors(
                        checkedColor = AccentIndigo,
                        uncheckedColor = DarkTextSecondary,
                    ),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (task.isCompleted) DarkTextSecondary else Color.White,
                    )
                    if (task.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = task.description,
                            fontSize = 13.sp,
                            color = SplashSubtitleColor,
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Task",
                        tint = Color(0xFFFCA5A5),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Task Indicators Row (Category, Priority, Scheduled Time, AI Tag)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Category Indicator Badge
                TaskBadge(
                    text = "${task.category.emoji} ${task.category.label}",
                    bg = DarkInputBg,
                    textColor = SplashSubtitleColor,
                )

                // Priority Badge
                val (pColor, pText) = when (task.priority) {
                    Priority.HIGH -> Color(0xFFF87171) to "High"
                    Priority.MEDIUM -> AccentIndigo to "Medium"
                    Priority.LOW -> DarkTextSecondary to "Low"
                }
                TaskBadge(
                    text = pText,
                    bg = pColor.copy(alpha = 0.20f),
                    textColor = pColor,
                )

                // Scheduled Time Badge
                TaskBadge(
                    text = "⏰ ${task.scheduledTime}",
                    bg = Color(0xFF78350F),
                    textColor = Color(0xFFFDE68A),
                )

                Spacer(modifier = Modifier.weight(1f))

                // SLM AI Analyze Action Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkInputBg)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp))
                        .clickable(onClick = onAiAnalyze)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "AI Steps",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskBadge(
    text: String,
    bg: Color,
    textColor: Color,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
