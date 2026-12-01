package com.taskflow.domain.ai

import com.taskflow.domain.model.Category
import com.taskflow.domain.model.Priority
import com.taskflow.domain.model.Task
import java.time.LocalDate
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskFlowLocalAiEngine @Inject constructor() {

    fun parsePromptToTask(prompt: String): Task {
        val text = prompt.trim()
        val lower = text.lowercase(Locale.ROOT)

        // 1. Priority Detection
        val priority = when {
            lower.contains("urgent") || lower.contains("high") || lower.contains("asap") || lower.contains("critical") -> Priority.HIGH
            lower.contains("low") || lower.contains("minor") -> Priority.LOW
            else -> Priority.MEDIUM
        }

        // 2. Category Detection
        val category = when {
            lower.contains("work") || lower.contains("meeting") || lower.contains("project") || lower.contains("office") -> Category.WORK
            lower.contains("study") || lower.contains("learn") || lower.contains("read") || lower.contains("exam") -> Category.STUDY
            lower.contains("health") || lower.contains("gym") || lower.contains("doctor") || lower.contains("workout") -> Category.HEALTH
            lower.contains("shop") || lower.contains("buy") || lower.contains("store") || lower.contains("groceries") -> Category.SHOPPING
            else -> Category.PERSONAL
        }

        // 3. Date & Deadline Parsing
        val today = LocalDate.now()
        val dueDate = when {
            lower.contains("tomorrow") -> today.plusDays(1)
            lower.contains("next week") -> today.plusDays(7)
            lower.contains("friday") -> today.plusDays(3)
            else -> today
        }

        // 4. Time Parsing
        val scheduledTime = when {
            lower.contains("9am") || lower.contains("9:00 am") || lower.contains("morning") -> "09:00 AM"
            lower.contains("10am") || lower.contains("10:00 am") -> "10:00 AM"
            lower.contains("11am") || lower.contains("11:00 am") -> "11:00 AM"
            lower.contains("1pm") || lower.contains("1:00 pm") -> "01:00 PM"
            lower.contains("2pm") || lower.contains("2:00 pm") || lower.contains("afternoon") -> "02:00 PM"
            lower.contains("3pm") || lower.contains("3:00 pm") -> "03:00 PM"
            lower.contains("4pm") || lower.contains("4:00 pm") -> "04:00 PM"
            lower.contains("5pm") || lower.contains("5:00 pm") || lower.contains("evening") -> "05:00 PM"
            lower.contains("8pm") || lower.contains("8:00 pm") || lower.contains("night") -> "08:00 PM"
            else -> if (priority == Priority.HIGH) "09:30 AM" else "02:00 PM"
        }

        val cleanedTitle = text
            .replace(Regex("(?i)\\b(tomorrow|today|next week|urgent|high priority|low priority|at \\d+pm|at \\d+am)\\b"), "")
            .trim()
            .ifBlank { text }
            .replaceFirstChar { it.uppercaseChar() }

        return Task(
            title = cleanedTitle,
            description = "AI Local Model Parsed Goal • ${category.label}",
            priority = priority,
            category = category,
            dueDate = dueDate,
            scheduledTime = scheduledTime,
            aiTag = "🤖 Embedded Local Model",
        )
    }
}
