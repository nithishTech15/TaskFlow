package com.taskflow.ui.home.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
fun ProjectsTab(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier,
) {
    var showAiDialog by remember { mutableStateOf(false) }
    var aiPromptInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBgBase)
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Projects",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ProjectProgressCard(
                    title = "Work",
                    taskCountText = "8 tasks",
                    progress = 0.62f,
                    percentageText = "62% complete",
                )
            }
            item {
                ProjectProgressCard(
                    title = "Learning Mobile Dev",
                    taskCountText = "5 tasks",
                    progress = 0.40f,
                    percentageText = "40% complete",
                )
            }
            item {
                ProjectProgressCard(
                    title = "Personal",
                    taskCountText = "3 tasks",
                    progress = 0.90f,
                    percentageText = "90% complete",
                )
            }

            // AI Banner Card matching Dark Splash Theme
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Create with AI",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan,
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Describe a goal and I will build a project with tasks and deadlines.",
                            fontSize = 14.sp,
                            color = SplashSubtitleColor,
                            lineHeight = 20.sp,
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { showAiDialog = true },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentIndigo,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(
                                text = "Try it",
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }

    // AI Creation Dialog
    if (showAiDialog) {
        AlertDialog(
            onDismissRequest = { showAiDialog = false },
            containerColor = DarkCardSurface,
            title = { Text("Describe your goal", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = aiPromptInput,
                    onValueChange = { aiPromptInput = it },
                    placeholder = { Text("e.g. Build an Android app by Friday", color = DarkTextSecondary) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentIndigo,
                        unfocusedBorderColor = DarkCardBorder,
                        focusedContainerColor = DarkInputBg,
                        unfocusedContainerColor = DarkInputBg,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (aiPromptInput.isNotBlank()) {
                            viewModel.generateAiTasks(aiPromptInput)
                            aiPromptInput = ""
                            showAiDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                ) {
                    Text("Generate Tasks")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiDialog = false }) {
                    Text("Cancel", color = SplashSubtitleColor)
                }
            },
        )
    }
}

@Composable
fun ProjectProgressCard(
    title: String,
    taskCountText: String,
    progress: Float,
    percentageText: String,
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
            modifier = Modifier.padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = taskCountText,
                    fontSize = 13.sp,
                    color = DarkTextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = AccentIndigo,
                trackColor = DarkInputBg,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = percentageText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = SplashSubtitleColor,
            )
        }
    }
}
