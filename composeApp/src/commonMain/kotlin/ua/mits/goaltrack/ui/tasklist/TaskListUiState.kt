package ua.mits.goaltrack.ui.tasklist

import ua.mits.goaltrack.domain.model.Task

data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false
)