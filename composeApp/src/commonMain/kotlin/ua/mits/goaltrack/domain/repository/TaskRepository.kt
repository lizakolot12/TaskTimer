package ua.mits.goaltrack.domain.repository

import kotlinx.coroutines.flow.Flow
import ua.mits.goaltrack.domain.model.Task

interface TaskRepository {
    fun getTasksFlow(): Flow<List<Task>>
    suspend fun addTask(task: Task)
    suspend fun updateTask(task: Task)
}