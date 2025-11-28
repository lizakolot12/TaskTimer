package ua.mits.goaltrack.ui.taskcreate

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import ua.mits.goaltrack.core.BaseViewModel
import ua.mits.goaltrack.data.TaskRepository
import ua.mits.goaltrack.data.TaskRepositoryProvider
import ua.mits.goaltrack.model.Task
import ua.mits.goaltrack.model.TimeUnit
import ua.mits.goaltrack.ui.ui.taskcreate.TaskCreateUiState
import kotlin.random.Random

class TaskCreateViewModel(
    private val repository: TaskRepository = TaskRepositoryProvider.repository
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(TaskCreateUiState())
    val uiState: StateFlow<TaskCreateUiState> = _uiState.asStateFlow()

    fun onNameChange(newName: String) {
        _uiState.value = _uiState.value.copy(name = newName, nameError = null)
    }

    fun onDurationChange(newDuration: String) {
        _uiState.value = _uiState.value.copy(durationText = newDuration, durationError = null)
    }

    fun onTimeUnitChange(newUnit: TimeUnit) {
        _uiState.value = _uiState.value.copy(timeUnit = newUnit)
    }

    fun onEndDateChange(newEndDate: LocalDate?) {
        _uiState.value = _uiState.value.copy(endDate = newEndDate)
    }

    fun onSaveClick() {
        val state = _uiState.value
        var hasError = false

        if (state.name.isBlank()) {
            hasError = true
            _uiState.value = _uiState.value.copy(nameError = "Name cannot be empty")
        }

        val duration = state.durationText.toLongOrNull()
        if (duration == null || duration <= 0) {
            hasError = true
            _uiState.value = _uiState.value.copy(durationError = "Duration must be > 0")
        }

        if (hasError || duration == null) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)

            val task = Task(
                id = generateId(),
                name = state.name.trim(),
                targetDuration = duration,
                timeUnit = state.timeUnit,
                endDate = state.endDate
            )

            repository.addTask(task)

            _uiState.value = _uiState.value.copy(
                isSaving = false,
                isSaved = true
            )
        }
    }

    private fun generateId(): String =
        Random.nextBytes(16).joinToString("")
}
