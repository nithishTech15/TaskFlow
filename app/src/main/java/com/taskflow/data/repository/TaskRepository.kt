package com.taskflow.data.repository

import com.taskflow.domain.model.Task
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for tasks. Room is the source of truth (offline-first);
 * the network only feeds data into the database.
 */
interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>

    suspend fun getTask(id: Long): Task?

    /** Inserts a new task (id == 0) or updates an existing one. Returns the task id. */
    suspend fun saveTask(task: Task): Long

    suspend fun setCompleted(task: Task, completed: Boolean)

    suspend fun deleteTask(task: Task)

    /** Re-inserts a previously deleted task keeping its original id (used for undo). */
    suspend fun restoreTask(task: Task)

    suspend fun clearCompleted(): Int

    suspend fun deleteAllTasks()

    /** Imports tasks from the remote API. Returns the number of newly added tasks. */
    suspend fun syncFromRemote(): Result<Int>
}
