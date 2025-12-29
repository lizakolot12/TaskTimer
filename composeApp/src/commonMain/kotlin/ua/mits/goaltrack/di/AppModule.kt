package ua.mits.goaltrack.di

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ua.mits.goaltrack.data.InMemoryTaskRepository
import ua.mits.goaltrack.domain.repository.TaskRepository
import ua.mits.goaltrack.domain.usecase.AddTaskUseCase
import ua.mits.goaltrack.domain.usecase.GetTasksUseCase
import ua.mits.goaltrack.domain.usecase.UpdateTaskUseCase
import ua.mits.goaltrack.ui.taskcreate.TaskCreateViewModel
import ua.mits.goaltrack.ui.tasklist.TaskListViewModel

val appModule = module {
    // Data layer
    single<TaskRepository> { InMemoryTaskRepository() }

    // Domain layer - Use cases
    singleOf(::GetTasksUseCase)
    singleOf(::AddTaskUseCase)
    singleOf(::UpdateTaskUseCase)

    // Presentation layer - ViewModels
    singleOf(::TaskListViewModel)
    singleOf(::TaskCreateViewModel)
}