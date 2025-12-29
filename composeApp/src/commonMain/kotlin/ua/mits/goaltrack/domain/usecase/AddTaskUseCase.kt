package ua.mits.goaltrack.domain.usecase

import ua.mits.goaltrack.domain.model.Task
import ua.mits.goaltrack.domain.repository.TaskRepository

class AddTaskUseCase(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task) = repository.addTask(task)
}