package ua.mits.goaltrack.ui.ui.tasklist

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import ua.mits.goaltrack.core.BaseViewModel
import ua.mits.goaltrack.data.TaskRepository
import ua.mits.goaltrack.data.TaskRepositoryProvider
import ua.mits.goaltrack.model.TimeUnit
import kotlin.time.DurationUnit
import kotlin.time.toDuration

class TaskListViewModel(
    private val repository: TaskRepository = TaskRepositoryProvider.repository
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(TaskListUiState(isLoading = true))
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getTasksFlow().collectLatest { tasks ->
                _uiState.value = TaskListUiState(
                    tasks = tasks,
                    isLoading = false
                )
            }
        }
    }

    fun onStartTask(taskId: String, currentTimeMillis: Long) {
        val currentList = _uiState.value.tasks
        val task = currentList.find { it.id == taskId } ?: return
        if (task.isRunning) return

        val updated = task.copy(
            isRunning = true,
            startedAtMillis = currentTimeMillis
        )
        viewModelScope.launch {
            repository.updateTask(updated)
        }
    }

    fun onStopTask(taskId: String, currentTimeMillis: Long) {
        val currentList = _uiState.value.tasks
        val task = currentList.find { it.id == taskId } ?: return
        if (!task.isRunning || task.startedAtMillis == null) return

        val elapsedMillis = currentTimeMillis - task.startedAtMillis
        val minutesToAdd = millisToMinutes(elapsedMillis)

        val updated = task.copy(
            isRunning = false,
            startedAtMillis = null,
            trackedMinutes = task.trackedMinutes + minutesToAdd
        )
        viewModelScope.launch {
            repository.updateTask(updated)
        }
    }

    private fun millisToMinutes(millis: Long): Long {
        val duration = millis.toDuration(DurationUnit.MILLISECONDS)
        return duration.toLong(DurationUnit.MINUTES)
    }
}
