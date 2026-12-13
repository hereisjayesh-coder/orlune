package com.orlune.app.feature.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orlune.app.core.domain.focus.FocusRoutine

@Composable
fun FocusRoutineControls(
    routines: List<FocusRoutine>, name: String, isEditing: Boolean, saving: Boolean,
    canSave: Boolean, message: String?, onNameChange: (String) -> Unit,
    onChoose: (FocusRoutine) -> Unit, onTemplate: (String, Int) -> Unit,
    onNew: () -> Unit, onSave: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Your focus routines", style = MaterialTheme.typography.titleMedium)
            Text("Choose a template or saved setup, then tap Start timer above. App blocking is optional; nothing starts automatically.", style = MaterialTheme.typography.bodySmall)
            if (routines.isEmpty()) Text("No saved routines yet.", style = MaterialTheme.typography.bodySmall)
            routines.forEach { routine ->
                OutlinedButton(onClick = { onChoose(routine) }, enabled = !saving, modifier = Modifier.fillMaxWidth()) {
                    Text("${routine.name} · ${routine.minutes} min · ${routine.packages.size} apps")
                }
            }
            Text("Start from an editable template", style = MaterialTheme.typography.labelLarge)
            for ((label, minutes) in listOf("SQL Study" to 25, "Work" to 50, "Sleep" to 480)) {
                TextButton(onClick = { onTemplate(label, minutes) }, enabled = !saving) { Text("$label · $minutes min") }
            }
            Text("Templates have no apps selected and leave notifications unchanged. Sleep is a focus preset, not an alarm or recurring bedtime schedule.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(
                value = name, onValueChange = onNameChange, enabled = !saving,
                label = { Text("Routine name") }, singleLine = true,
                supportingText = { Text("Up to 40 characters. Saves the duration, apps and notification choice below.") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onSave, enabled = canSave && !saving) {
                Text(if (saving) "Saving…" else if (isEditing) "Update routine" else "Save routine")
            }
            if (isEditing) TextButton(onClick = onNew, enabled = !saving) { Text("Save setup as a new routine") }
            if (message != null) Text(message, style = MaterialTheme.typography.bodySmall)
        }
    }
}
