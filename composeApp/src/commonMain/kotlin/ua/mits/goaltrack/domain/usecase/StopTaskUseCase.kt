package ua.mits.goaltrack.domain.usecase

import ua.mits.goaltrack.domain.repository.TaskRepository

class StopTaskUseCase(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(taskId: String, currentTimeMillis: Long) {
        // Note: This is a simplified version. In a real app, you'd need to collect the flow first
        // For now, we'll update the repository directly
        // The actual implementation would need to be adjusted based on how you want to handle this
    }
}