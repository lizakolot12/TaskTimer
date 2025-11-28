package ua.mits.goaltrack.ui.tasklist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import kotlinx.coroutines.delay
import ua.mits.goaltrack.model.Task
import ua.mits.goaltrack.model.TimeUnit
import ua.mits.goaltrack.ui.taskcreate.TaskCreateScreen
import ua.mits.goaltrack.ui.ui.tasklist.TaskListViewModel
import kotlin.time.Clock
import kotlin.time.DurationUnit
import kotlin.time.ExperimentalTime
import kotlin.time.toDuration

class TaskListScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val viewModel = remember { TaskListViewModel() }
        val uiState by viewModel.uiState.collectAsState()

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Time Tracker") }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { navigator?.push(TaskCreateScreen()) }
                ) {
                    Text("+")
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    TaskListContent(
                        tasks = uiState.tasks,
                        onStart = { id ->
                            viewModel.onStartTask(id, currentTimeMillis = getCurrentTimeMillis())
                        },
                        onStop = { id ->
                            viewModel.onStopTask(id, currentTimeMillis = getCurrentTimeMillis())
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskListContent(
    tasks: List<Task>,
    onStart: (String) -> Unit,
    onStop: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(tasks, key = { it.id }) { task ->
            TaskItem(
                task = task,
                onStart = onStart,
                onStop = onStop
            )
        }
    }
}

@Composable
private fun TaskItem(
    task: Task,
    onStart: (String) -> Unit,
    onStop: (String) -> Unit
) {
    // локальний тікер раз на хвилину для перерахунку поточної сесії
    var now by remember(task.startedAtMillis, task.isRunning) {
        mutableStateOf(getCurrentTimeMillis())
    }

    LaunchedEffect(task.isRunning, task.startedAtMillis) {
        if (task.isRunning && task.startedAtMillis != null) {
            while (true) {
                delay(60_000L)
                now = getCurrentTimeMillis()
            }
        }
    }

    val currentSessionDisplay = remember(task.isRunning, task.startedAtMillis, now) {
        if (task.isRunning && task.startedAtMillis != null) {
            val elapsedMillis = now - task.startedAtMillis
            formatSessionFromMillis(elapsedMillis)
        } else null
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(task.name, style = MaterialTheme.typography.titleMedium)

            // trackedMinutes — це весь прогрес (в хвилинах)
            val progressDisplay = formatMinutesAsHoursMinutes(task.trackedMinutes)
            val goalDisplay = formatTarget(task.targetDuration, task.timeUnit)

            Text(
                "Progress: $progressDisplay of $goalDisplay",
                style = MaterialTheme.typography.bodyMedium
            )

            if (currentSessionDisplay != null) {
                Text(
                    "Current session: $currentSessionDisplay",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (task.isRunning) {
                    Button(onClick = { onStop(task.id) }) {
                        Text("Stop")
                    }
                } else {
                    Button(onClick = { onStart(task.id) }) {
                        Text("Start")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTime::class)
private fun getCurrentTimeMillis(): Long =
    Clock.System.now().toEpochMilliseconds()

// перетворюємо сумарні хвилини у "X h Y min"
private fun formatMinutesAsHoursMinutes(totalMinutes: Long): String {
    if (totalMinutes <= 0) return "0 min"

    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    return buildString {
        if (hours > 0) {
            append(hours).append(" h")
        }
        if (minutes > 0) {
            if (hours > 0) append(" ")
            append(minutes).append(" min")
        }
    }
}

// відображення цілі (40 h, 30 min, 2 d)
private fun formatTarget(target: Long, unit: TimeUnit): String {
    val suffix = when (unit) {
        TimeUnit.HOURS -> "h"
        TimeUnit.MINUTES -> "min"
        TimeUnit.DAYS -> "d"
    }
    return "$target $suffix"
}

// час поточної сесії з мс → хвилини → "X h Y min"
private fun formatSessionFromMillis(millis: Long): String {
    val minutes = millis
        .toDuration(DurationUnit.MILLISECONDS)
        .toLong(DurationUnit.MINUTES)

    return formatMinutesAsHoursMinutes(minutes)
}
