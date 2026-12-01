package com.taskflow.domain.ai

import com.taskflow.domain.model.Priority
import com.taskflow.domain.model.Task
import javax.inject.Inject
import javax.inject.Singleton

data class AiScheduleAnalysis(
    val score: Int = 88,
    val summaryText: String = "AI SLM Model: Optimal workflow detected.",
    val recommendation: String = "Focus on High Priority work tasks during peak morning hours.",
    val totalMinutes: Int = 120,
    val highPriorityCount: Int = 0,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
)

@Singleton
class AiTaskAnalyzerEngine @Inject constructor() {

    fun analyzeSchedule(tasks: List<Task>): AiScheduleAnalysis {
        val total = tasks.size
        if (total == 0) {
            return AiScheduleAnalysis(
                score = 100,
                summaryText = "SLM AI Status: Database ready for fresh task entry.",
                recommendation = "Tap + to add your first goal and let AI schedule it optimally.",
                totalMinutes = 0,
                highPriorityCount = 0,
                completedCount = 0,
                totalCount = 0,
            )
        }

        val completed = tasks.count { it.isCompleted }
        val highPriority = tasks.count { !it.isCompleted && it.priority == Priority.HIGH }
        val completionRate = (completed.toFloat() / total * 100).toInt()
        val score = (70 + (completionRate * 0.3)).toInt().coerceIn(60, 98)

        val summary = when {
            highPriority > 0 -> "SLM AI Model: $highPriority High Priority task(s) require immediate focus during peak morning energy hours."
            completionRate > 50 -> "SLM AI Model: Great progress! $completed of $total tasks completed today."
            else -> "SLM AI Model: $total task(s) pending. AI recommendation active for optimal execution."
        }

        val recommendation = when {
            highPriority > 0 -> "Complete High Priority items before 2:00 PM for 40% higher productivity."
            completed == total -> "All goals completed! Time to relax or plan for tomorrow."
            else -> "Group similar tasks together to minimize context switching."
        }

        val totalMins = tasks.filter { !it.isCompleted }.sumOf { it.estimatedMinutes }

        return AiScheduleAnalysis(
            score = score,
            summaryText = summary,
            recommendation = recommendation,
            totalMinutes = totalMins,
            highPriorityCount = highPriority,
            completedCount = completed,
            totalCount = total,
        )
    }

    fun autoScheduleTasks(tasks: List<Task>): List<Task> {
        val defaultTimeSlots = listOf(
            "09:00 AM", "10:30 AM", "01:30 PM", "03:00 PM", "04:30 PM", "06:00 PM"
        )
        val defaultTags = listOf(
            "⚡ AI Scheduled", "🧠 Focus Time", "🔥 High Impact", "🎯 Peak Energy", "💡 Smart Reminder"
        )

        val sorted = tasks.sortedWith(
            compareByDescending<Task> { it.priority == Priority.HIGH }
                .thenByDescending { it.priority == Priority.MEDIUM }
                .thenBy { it.createdAt }
        )

        return sorted.mapIndexed { index, task ->
            val slot = defaultTimeSlots.getOrElse(index % defaultTimeSlots.size) { "10:00 AM" }
            val tag = defaultTags.getOrElse(index % defaultTags.size) { "⚡ AI Scheduled" }
            val mins = when (task.priority) {
                Priority.HIGH -> 45
                Priority.MEDIUM -> 30
                Priority.LOW -> 20
            }
            task.copy(
                scheduledTime = slot,
                estimatedMinutes = mins,
                aiTag = tag,
            )
        }
    }

    fun generateSubtasks(taskTitle: String): List<String> {
        val lower = taskTitle.lowercase()
        return when {
            lower.contains("design") || lower.contains("ui") -> listOf(
                "Review UI wireframes & design tokens",
                "Prepare component checklist & typography",
                "Export asset specs & test responsiveness"
            )
            lower.contains("code") || lower.contains("api") || lower.contains("app") -> listOf(
                "Define data models & repository interfaces",
                "Implement Room database queries & Hilt modules",
                "Connect Compose UI & test ViewModel state"
            )
            lower.contains("report") || lower.contains("email") || lower.contains("review") -> listOf(
                "Gather key metrics & notes",
                "Draft concise executive summary",
                "Proofread & finalize send checklist"
            )
            else -> listOf(
                "Define key requirements & initial scope",
                "Execute primary action steps",
                "Review results and mark completed"
            )
        }
    }
}
