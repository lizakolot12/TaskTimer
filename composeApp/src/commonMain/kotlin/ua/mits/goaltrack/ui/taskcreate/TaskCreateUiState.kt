package ua.mits.goaltrack.ui.taskcreate

import kotlinx.datetime.LocalDate
import ua.mits.goaltrack.domain.model.TimeUnit

data class TaskCreateUiState(
    val name: String = "",
    val durationText: String = "",
    val timeUnit: TimeUnit = TimeUnit.HOURS,
    val endDate: LocalDate? = null,
    val nameError: String? = null,
    val durationError: String? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)