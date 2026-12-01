package com.taskflow.data.repository

import com.taskflow.data.local.TaskDao
import com.taskflow.data.local.TaskEntity
import com.taskflow.data.local.toDomain
import com.taskflow.data.local.toEntity
import com.taskflow.data.remote.TaskApiService
import com.taskflow.domain.model.Category
import com.taskflow.domain.model.Priority
import com.taskflow.domain.model.Task
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultTaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val apiService: TaskApiService,
) : TaskRepository {

    override fun observeTasks(): Flow<List<Task>> =
        taskDao.observeAll().map { entities -> entities.map(TaskEntity::toDomain) }

    override suspend fun getTask(id: Long): Task? = taskDao.getById(id)?.toDomain()

    override suspend fun saveTask(task: Task): Long =
        if (task.isNew) {
            taskDao.insert(task.toEntity())
        } else {
            taskDao.update(task.toEntity())
            task.id
        }

    override suspend fun setCompleted(task: Task, completed: Boolean) {
        taskDao.setCompleted(
            id = task.id,
            completed = completed,
            completedAt = if (completed) System.currentTimeMillis() else null,
        )
    }

    override suspend fun deleteTask(task: Task) = taskDao.delete(task.toEntity())

    override suspend fun restoreTask(task: Task) {
        taskDao.insert(task.toEntity())
    }

    override suspend fun clearCompleted(): Int = taskDao.deleteCompleted()

    override suspend fun deleteAllTasks() {
        taskDao.deleteAll()
    }

    override suspend fun syncFromRemote(): Result<Int> = try {
        val today = LocalDate.now()
        val now = System.currentTimeMillis()
        val entities = apiService.getTodos()
            .filter { it.id != null && !it.title.isNullOrBlank() }
            .mapIndexed { index, dto ->
                val remoteId = requireNotNull(dto.id)
                val completed = dto.completed == true
                TaskEntity(
                    title = dto.title.orEmpty().replaceFirstChar(Char::uppercaseChar),
                    description = "Synced from TaskFlow Cloud",
                    isCompleted = completed,
                    // The demo API has no priority/category/due date, so derive stable values from the id.
                    priority = Priority.entries[(remoteId % Priority.entries.size).toInt()],
                    category = Category.entries[(remoteId % Category.entries.size).toInt()],
                    dueDate = if (completed) null else today.plusDays((index % 6 - 1).toLong()).toEpochDay(),
                    createdAt = now - index * 60_000L,
                    completedAt = if (completed) now - index * 3_600_000L * 12 else null,
                    remoteId = remoteId,
                )
            }
        val inserted = taskDao.insertAllIgnoringConflicts(entities).count { it != -1L }
        Result.success(inserted)
    } catch (e: CancellationException) {
        throw e // never swallow coroutine cancellation
    } catch (e: Exception) {
        Result.failure(e)
    }
}
