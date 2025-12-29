package ua.mits.goaltrack.domain.model

import kotlinx.datetime.LocalDate

data class Task(
    val id: String,
    val name: String,
    val targetDuration: Long,
    val timeUnit: TimeUnit,
    val endDate: LocalDate? = null,
    val trackedMinutes: Long = 0L,
    val isRunning: Boolean = false,
    val startedAtMillis: Long? = null
)