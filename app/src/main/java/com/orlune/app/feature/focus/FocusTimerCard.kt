package com.orlune.app.feature.focus

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orlune.app.core.domain.focus.FocusTimer
import com.orlune.app.ui.components.FocusDurationPicker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun FocusTimerCard(timer: FocusTimer?, minutesText: String, onMinutesChange: (String) -> Unit,
    onStart: suspend (Int) -> Unit, onClear: suspend () -> Unit) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(timer) {
        now = System.currentTimeMillis()
        while (timer != null && timer.remainingSeconds(now) > 0) {
            delay(1000); now = System.currentTimeMillis()
        }
    }
    val seconds = timer?.remainingSeconds(now)
    fun perform(action: suspend () -> Unit, success: String) {
        if (busy) return
        busy = true
        scope.launch {
            try { action(); message = success }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { message = "Could not save the timer. Please try again." }
            finally { busy = false }
        }
    }
    Card {
        Column(Modifier.padding(16.dp)) {
            Text("Focus timer", style = MaterialTheme.typography.titleLarge)
            Text("Make time for one thing. Start a timer without permissions or blocking other apps.")
            if (timer == null) {
                FocusDurationPicker(minutesText = minutesText, onMinutesChange = onMinutesChange)
                val minutes = minutesText.toIntOrNull()
                Button(enabled = !busy && minutes != null && minutes in 1..1440,
                    onClick = { minutes?.let { perform({ onStart(it) }, "Timer started. You can leave this screen and return.") } }) {
                    Text("Start timer")
                }
            } else {
                Text(if (seconds == 0L) "Time is up" else "${seconds!! / 60}:${(seconds % 60).toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.headlineLarge)
                Text(if (seconds == 0L) "Your planned time has elapsed. Take a break or start again."
                    else "Timer running. Apps and notifications are unchanged.")
                OutlinedButton(enabled = !busy, onClick = {
                    perform(onClear, if (seconds == 0L) "Timer cleared. Ready for another session." else "Timer cancelled. No completion was recorded.")
                }) { Text(if (seconds == 0L) "Done" else "Cancel timer") }
            }
            Text("Saved locally and restored when you return. No background alarm or sound; changing the device clock changes the countdown.",
                style = MaterialTheme.typography.bodySmall)
            message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
