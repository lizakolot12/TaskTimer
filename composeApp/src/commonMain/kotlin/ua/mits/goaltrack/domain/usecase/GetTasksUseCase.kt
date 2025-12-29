package ua.mits.goaltrack.domain.usecase

import kotlinx.coroutines.flow.Flow
import ua.mits.goaltrack.domain.model.Task
import ua.mits.goaltrack.domain.repository.TaskRepository

class GetTasksUseCase(
    private val repository: TaskRepository
) {
    operator fun invoke(): Flow<List<Task>> = repository.getTasksFlow()
}