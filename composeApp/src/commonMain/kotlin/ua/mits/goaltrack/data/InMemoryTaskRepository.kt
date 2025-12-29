package ua.mits.goaltrack.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ua.mits.goaltrack.domain.model.Task
import ua.mits.goaltrack.domain.repository.TaskRepository

class InMemoryTaskRepository : TaskRepository {

    private val mutex = Mutex()
    private val tasksFlow = MutableStateFlow<List<Task>>(emptyList())

    override fun getTasksFlow(): Flow<List<Task>> = tasksFlow.asStateFlow()

    override suspend fun addTask(task: Task) {
        mutex.withLock {
            tasksFlow.value += task
        }
    }

    override suspend fun updateTask(task: Task) {
        mutex.withLock {
            tasksFlow.value = tasksFlow.value.map { existing ->
                if (existing.id == task.id) task else existing
            }
        }
    }
}
