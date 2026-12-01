package com.taskflow.ui.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskflow.data.repository.TaskRepository
import com.taskflow.domain.ai.AiScheduleAnalysis
import com.taskflow.domain.ai.AiTaskAnalyzerEngine
import com.taskflow.domain.ai.TaskFlowLocalAiEngine
import com.taskflow.domain.model.Category
import com.taskflow.domain.model.Priority
import com.taskflow.domain.model.Task
import com.taskflow.notification.TaskAlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class TaskFilter(val label: String) {
    ALL("All"),
    TODAY("Today"),
    UPCOMING("Upcoming"),
    DONE("Done"),
}

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repository: TaskRepository,
    private val aiAnalyzerEngine: AiTaskAnalyzerEngine,
    private val localAiEngine: TaskFlowLocalAiEngine,
    private val alarmScheduler: TaskAlarmScheduler,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedFilter = MutableStateFlow(TaskFilter.ALL)
    val selectedFilter: StateFlow<TaskFilter> = _selectedFilter

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate

    val allTasks: StateFlow<List<Task>> = repository.observeTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val aiAnalysis: StateFlow<AiScheduleAnalysis> = allTasks
        .map { tasks -> aiAnalyzerEngine.analyzeSchedule(tasks) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AiScheduleAnalysis(),
        )

    val filteredTasks: StateFlow<List<Task>> = combine(
        allTasks,
        _searchQuery,
        _selectedFilter,
    ) { tasks, query, filter ->
        val today = LocalDate.now()
        tasks.filter { task ->
            val matchesQuery = query.isBlank() ||
                    task.title.contains(query, ignoreCase = true) ||
                    task.description.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                TaskFilter.ALL -> true
                TaskFilter.TODAY -> !task.isCompleted && (task.dueDate == null || task.dueDate == today)
                TaskFilter.UPCOMING -> !task.isCompleted && task.dueDate != null && task.dueDate.isAfter(today)
                TaskFilter.DONE -> task.isCompleted
            }

            matchesQuery && matchesFilter
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val tasks: StateFlow<List<Task>> = filteredTasks

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: TaskFilter) {
        _selectedFilter.value = filter
    }

    fun setSelectedDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun clearAllTasks() {
        viewModelScope.launch {
            repository.deleteAllTasks()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            repository.syncFromRemote()
        }
    }

    fun autoScheduleWithAi() {
        viewModelScope.launch {
            val current = allTasks.value
            if (current.isNotEmpty()) {
                val scheduled = aiAnalyzerEngine.autoScheduleTasks(current)
                scheduled.forEach { task ->
                    repository.saveTask(task)
                    alarmScheduler.scheduleAlarm(task)
                }
            }
        }
    }

    fun getTaskSubsteps(title: String): List<String> {
        return aiAnalyzerEngine.generateSubtasks(title)
    }

    fun parseAndCreateWithLocalAi(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            val parsedTask = localAiEngine.parsePromptToTask(prompt)
            val id = repository.saveTask(parsedTask)
            val savedTask = parsedTask.copy(id = id)
            alarmScheduler.scheduleAlarm(savedTask)
        }
    }

    fun addTask(
        title: String,
        description: String = "",
        priority: Priority = Priority.MEDIUM,
        category: Category = Category.PERSONAL,
        dueDate: LocalDate? = LocalDate.now(),
        scheduledTime: String = "10:00 AM",
    ) {
        viewModelScope.launch {
            val tag = when (priority) {
                Priority.HIGH -> "🔥 High Impact"
                Priority.MEDIUM -> "⚡ AI Scheduled"
                Priority.LOW -> "💡 Smart Reminder"
            }
            val newTask = Task(
                title = title.trim(),
                description = description.trim(),
                priority = priority,
                category = category,
                dueDate = dueDate,
                scheduledTime = scheduledTime,
                aiTag = tag,
            )
            val id = repository.saveTask(newTask)
            val savedTask = newTask.copy(id = id)
            alarmScheduler.scheduleAlarm(savedTask)
        }
    }

    fun toggleCompleted(task: Task, completed: Boolean) {
        viewModelScope.launch {
            repository.setCompleted(task, completed)
            if (completed) {
                alarmScheduler.cancelAlarm(task)
            } else {
                alarmScheduler.scheduleAlarm(task.copy(isCompleted = false))
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            alarmScheduler.cancelAlarm(task)
            repository.deleteTask(task)
        }
    }

    fun generateAiTasks(prompt: String) {
        parseAndCreateWithLocalAi(prompt)
    }
}
