package ua.mits.goaltrack.model

import kotlinx.datetime.LocalDate

data class Task(
    val id: String,
    val name: String,
    val targetDuration: Long,      // так, як ввів користувач (40)
    val timeUnit: TimeUnit,        // одиниці цілі (HOURS / MINUTES / DAYS)
    val endDate: LocalDate? = null,
    val trackedMinutes: Long = 0L, // скільки вже реально відпрацьовано (в хвилинах)
    val isRunning: Boolean = false,
    val startedAtMillis: Long? = null
)