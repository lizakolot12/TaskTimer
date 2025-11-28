package ua.mits.goaltrack.data

import kotlinx.coroutines.flow.Flow
import ua.mits.goaltrack.model.Task

interface TaskRepository {
    fun getTasksFlow(): Flow<List<Task>>
    suspend fun addTask(task: Task)
    suspend fun updateTask(task: Task)
}