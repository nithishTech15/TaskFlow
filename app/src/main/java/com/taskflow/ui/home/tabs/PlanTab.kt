package com.taskflow.ui.home.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taskflow.domain.model.Priority
import com.taskflow.ui.task.TaskViewModel
import com.taskflow.ui.theme.AccentCyan
import com.taskflow.ui.theme.AccentIndigo
import com.taskflow.ui.theme.DarkBgBase
import com.taskflow.ui.theme.DarkCardBorder
import com.taskflow.ui.theme.DarkCardSurface
import com.taskflow.ui.theme.DarkInputBg
import com.taskflow.ui.theme.DarkTextSecondary
import com.taskflow.ui.theme.SplashSubtitleColor
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun PlanTab(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier,
) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val allTasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val aiAnalysis by viewModel.aiAnalysis.collectAsStateWithLifecycle()

    val dateTasks = allTasks.filter {
        it.dueDate == null || it.dueDate == selectedDate
    }

    val monthYearText = selectedDate.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBgBase)
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Month Year Header & AI scheduled pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = monthYearText,
                    fontSize = 12.sp,
                    color = SplashSubtitleColor,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "Plan",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkCardSurface,
                modifier = Modifier.border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "AI scheduled",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentCyan,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SLM AI Schedule Analysis Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = AccentIndigo,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SLM AI Model Schedule Analysis",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentIndigo,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AccentIndigo,
                    ) {
                        Text(
                            text = "${aiAnalysis.score}% Score",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = aiAnalysis.summaryText,
                    fontSize = 13.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "💡 ${aiAnalysis.recommendation}",
                    fontSize = 12.sp,
                    color = SplashSubtitleColor,
                )

                if (allTasks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.autoScheduleWithAi() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentIndigo,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier.height(38.dp),
                    ) {
                        Text(
                            text = "Auto-Schedule with SLM AI",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Calendar Strip (Horizontal Days)
        val startDate = selectedDate.minusDays(selectedDate.dayOfWeek.value.toLong() - 1)
        val daysOfWeek = (0..6).map { startDate.plusDays(it.toLong()) }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            items(daysOfWeek) { date ->
                val isSelected = date == selectedDate
                Column(
                    modifier = Modifier
                        .width(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) AccentIndigo else Color.Transparent)
                        .border(if (isSelected) 0.dp else 1.dp, if (isSelected) Color.Transparent else DarkCardBorder, RoundedCornerShape(16.dp))
                        .clickable { viewModel.setSelectedDate(date) }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                        fontSize = 12.sp,
                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else SplashSubtitleColor,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = date.dayOfMonth.toString(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (dateTasks.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 60.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "No tasks planned for this day",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkTextSecondary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap + at the bottom to add a new task",
                    fontSize = 13.sp,
                    color = DarkTextSecondary,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(dateTasks, key = { it.id }) { task ->
                    val isHigh = task.priority == Priority.HIGH
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = task.scheduledTime,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SplashSubtitleColor,
                            modifier = Modifier.width(72.dp),
                        )

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp)),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isHigh) AccentIndigo else DarkCardSurface,
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = task.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isHigh) Color.White.copy(alpha = 0.2f) else DarkInputBg,
                                    ) {
                                        Text(
                                            text = task.aiTag,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isHigh) Color.White else AccentCyan,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${task.category.emoji} ${task.category.label} • ${task.priority.label} Priority (${task.estimatedMinutes} min)",
                                    fontSize = 12.sp,
                                    color = if (isHigh) Color.White.copy(alpha = 0.85f) else SplashSubtitleColor,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
