package ua.mits.goaltrack

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import cafe.adriel.voyager.navigator.CurrentScreen
import cafe.adriel.voyager.navigator.Navigator
import org.jetbrains.compose.ui.tooling.preview.Preview
import ua.mits.goaltrack.ui.tasklist.TaskListScreen

@Composable
@Preview
fun App() {
    MaterialTheme {
        Surface {
            Navigator(TaskListScreen()) {
                CurrentScreen()
            }
        }
    }
}