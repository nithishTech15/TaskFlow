package com.taskflow.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.taskflow.domain.model.Category
import com.taskflow.domain.model.Priority
import com.taskflow.domain.model.Task
import java.time.LocalDate

@Entity(
    tableName = "tasks",
    // remoteId is unique so re-syncing never creates duplicate rows (SQLite allows many NULLs).
    indices = [Index(value = ["remoteId"], unique = true)],
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val category: Category = Category.PERSONAL,
    /** Due date stored as epoch day (timezone independent). */
    val dueDate: Long? = null,
    val createdAt: Long,
    val completedAt: Long? = null,
    val remoteId: Long? = null,
)

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    priority = priority,
    category = category,
    dueDate = dueDate?.let(LocalDate::ofEpochDay),
    isCompleted = isCompleted,
    createdAt = createdAt,
    completedAt = completedAt,
    remoteId = remoteId,
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    priority = priority,
    category = category,
    dueDate = dueDate?.toEpochDay(),
    createdAt = createdAt,
    completedAt = completedAt,
    remoteId = remoteId,
)
