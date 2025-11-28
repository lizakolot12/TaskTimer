package ua.mits.goaltrack.data

object TaskRepositoryProvider {
    val repository: TaskRepository = InMemoryTaskRepository()
}