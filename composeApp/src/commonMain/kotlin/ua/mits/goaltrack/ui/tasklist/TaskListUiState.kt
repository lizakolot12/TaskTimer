package ua.mits.goaltrack.ui.ui.tasklist

import ua.mits.goaltrack.model.Task

data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false
)