package com.taskflow.domain.model

import java.time.LocalDate

/**
 * UI/domain representation of a task with AI scheduling and indicator properties.
 */
data class Task(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val category: Category = Category.PERSONAL,
    val dueDate: LocalDate? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val remoteId: Long? = null,
    val scheduledTime: String = "10:00 AM",
    val estimatedMinutes: Int = 30,
    val aiTag: String = "⚡ AI Scheduled",
) {
    val isNew: Boolean get() = id == 0L

    fun isOverdue(today: LocalDate): Boolean =
        !isCompleted && dueDate != null && dueDate.isBefore(today)

    fun isDueOn(date: LocalDate): Boolean = !isCompleted && dueDate == date
}

/** Declared in ascending order of importance so natural enum ordering can be used for sorting. */
enum class Priority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
}

enum class Category(val label: String, val emoji: String) {
    PERSONAL("Personal", "🏠"),
    WORK("Work", "💼"),
    STUDY("Study", "📚"),
    HEALTH("Health", "💪"),
    SHOPPING("Shopping", "🛒"),
}
