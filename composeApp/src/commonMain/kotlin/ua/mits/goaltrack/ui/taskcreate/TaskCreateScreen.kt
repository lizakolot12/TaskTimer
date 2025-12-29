package ua.mits.goaltrack.ui.taskcreate

import ua.mits.goaltrack.domain.model.TimeUnit

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import org.koin.compose.koinInject
import ua.mits.goaltrack.ui.taskcreate.TaskCreateUiState

class TaskCreateScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val viewModel: TaskCreateViewModel = koinInject()
        val uiState by viewModel.uiState.collectAsState()

        // якщо успішно збережено — повертаємось на список
        LaunchedEffect(uiState.isSaved) {
            if (uiState.isSaved) {
                navigator?.pop()
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("New Task") }
                )
            }
        ) { padding ->
            TaskCreateContent(
                modifier = Modifier.padding(padding),
                uiState = uiState,
                onNameChange = viewModel::onNameChange,
                onDurationChange = viewModel::onDurationChange,
                onTimeUnitChange = viewModel::onTimeUnitChange,
                onSaveClick = viewModel::onSaveClick
            )
        }
    }
}

@Composable
private fun TaskCreateContent(
    modifier: Modifier = Modifier,
    uiState: TaskCreateUiState,
    onNameChange: (String) -> Unit,
    onDurationChange: (String) -> Unit,
    onTimeUnitChange: (TimeUnit) -> Unit,
    onSaveClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            label = { Text("Task name") },
            isError = uiState.nameError != null,
            modifier = Modifier.fillMaxWidth()
        )
        if (uiState.nameError != null) {
            Text(
                text = uiState.nameError,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        OutlinedTextField(
            value = uiState.durationText,
            onValueChange = onDurationChange,
            label = { Text("Target duration") },
            isError = uiState.durationError != null,
            modifier = Modifier.fillMaxWidth()
        )
        if (uiState.durationError != null) {
            Text(
                text = uiState.durationError,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        TimeUnitSelector(
            selected = uiState.timeUnit,
            onSelected = onTimeUnitChange
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onSaveClick,
            enabled = !uiState.isSaving &&
                    uiState.name.isNotBlank() &&
                    uiState.durationText.toLongOrNull()?.let { it > 0 } == true,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Save")
        }
    }
}

@Composable
private fun TimeUnitSelector(
    selected: TimeUnit,
    onSelected: (TimeUnit) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(
                when (selected) {
                    TimeUnit.HOURS -> "Hours"
                    TimeUnit.MINUTES -> "Minutes"
                    TimeUnit.DAYS -> "Days"
                }
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Hours") },
                onClick = {
                    onSelected(TimeUnit.HOURS)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("Minutes") },
                onClick = {
                    onSelected(TimeUnit.MINUTES)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("Days") },
                onClick = {
                    onSelected(TimeUnit.DAYS)
                    expanded = false
                }
            )
        }
    }
}
