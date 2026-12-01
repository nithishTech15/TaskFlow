package com.taskflow.ui.home.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskflow.domain.model.Category
import com.taskflow.domain.model.Priority
import com.taskflow.ui.theme.AccentIndigo
import com.taskflow.ui.theme.DarkCardBorder
import com.taskflow.ui.theme.DarkCardSurface
import com.taskflow.ui.theme.DarkInputBg
import com.taskflow.ui.theme.DarkTextSecondary
import com.taskflow.ui.theme.SplashSubtitleColor
import java.time.LocalDate

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        description: String,
        priority: Priority,
        category: Category,
        dueDate: LocalDate,
        scheduledTime: String,
    ) -> Unit,
    onLocalAiParse: (prompt: String) -> Unit = {},
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var aiPrompt by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(Priority.MEDIUM) }
    var selectedCategory by remember { mutableStateOf(Category.PERSONAL) }
    var selectedDateOption by remember { mutableStateOf("Today") }
    var selectedTime by remember { mutableStateOf("10:00 AM") }

    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCardSurface,
        modifier = Modifier.border(1.dp, DarkCardBorder, RoundedCornerShape(28.dp)),
        title = {
            Text(
                text = "New Task & Local AI Scheduler",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Natural Language Local SLM Input
                OutlinedTextField(
                    value = aiPrompt,
                    onValueChange = { aiPrompt = it },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AccentIndigo,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Local AI Prompt (Auto-Parse)", color = SplashSubtitleColor)
                        }
                    },
                    placeholder = { Text("e.g. Meeting tomorrow at 3pm urgent work", color = DarkTextSecondary) },
                    singleLine = true,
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

                if (aiPrompt.isNotBlank()) {
                    Button(
                        onClick = {
                            onLocalAiParse(aiPrompt)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                        modifier = Modifier.fillMaxWidth().height(38.dp),
                    ) {
                        Text("🤖 Parse & Add with Embedded AI Model", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title", color = SplashSubtitleColor) },
                    singleLine = true,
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

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)", color = SplashSubtitleColor) },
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

                Text(
                    text = "Deadline Date",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SplashSubtitleColor,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Today", "Tomorrow", "Next Week")) { dateOpt ->
                        val isSelected = dateOpt == selectedDateOption
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedDateOption = dateOpt },
                            label = { Text(dateOpt) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentIndigo,
                                selectedLabelColor = Color.White,
                                containerColor = DarkInputBg,
                                labelColor = SplashSubtitleColor,
                            ),
                        )
                    }
                }

                Text(
                    text = "Alarm Scheduled Time",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SplashSubtitleColor,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("09:00 AM", "10:00 AM", "02:00 PM", "04:30 PM", "08:00 PM")) { timeOpt ->
                        val isSelected = timeOpt == selectedTime
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedTime = timeOpt },
                            label = { Text(timeOpt) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentIndigo,
                                selectedLabelColor = Color.White,
                                containerColor = DarkInputBg,
                                labelColor = SplashSubtitleColor,
                            ),
                        )
                    }
                }

                Text(
                    text = "Priority",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SplashSubtitleColor,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Priority.entries.toTypedArray()) { priority ->
                        val isSelected = priority == selectedPriority
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedPriority = priority },
                            label = { Text(priority.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentIndigo,
                                selectedLabelColor = Color.White,
                                containerColor = DarkInputBg,
                                labelColor = SplashSubtitleColor,
                            ),
                        )
                    }
                }

                Text(
                    text = "Category",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SplashSubtitleColor,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Category.entries.toTypedArray()) { category ->
                        val isSelected = category == selectedCategory
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = { Text("${category.emoji} ${category.label}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentIndigo,
                                selectedLabelColor = Color.White,
                                containerColor = DarkInputBg,
                                labelColor = SplashSubtitleColor,
                            ),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val computedDate = when (selectedDateOption) {
                            "Tomorrow" -> LocalDate.now().plusDays(1)
                            "Next Week" -> LocalDate.now().plusDays(7)
                            else -> LocalDate.now()
                        }
                        onConfirm(
                            title.trim(),
                            description.trim(),
                            selectedPriority,
                            selectedCategory,
                            computedDate,
                            selectedTime,
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
            ) {
                Text("Save & Set Alarm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SplashSubtitleColor)
            }
        },
    )
}
