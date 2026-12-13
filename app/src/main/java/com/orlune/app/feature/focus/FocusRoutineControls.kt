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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orlune.app.core.domain.focus.FocusRoutine
import com.orlune.app.core.domain.focus.FocusDefaults

@Composable
fun FocusRoutineControls(
    routines: List<FocusRoutine>, name: String, isEditing: Boolean, saving: Boolean,
    canSave: Boolean, message: String?, onNameChange: (String) -> Unit,
    onChoose: (FocusRoutine) -> Unit, onTemplate: (String, Int) -> Unit,
    onNew: () -> Unit, onSave: () -> Unit
) {
    var editExpanded by rememberSaveable { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Quick choices", style = MaterialTheme.typography.titleMedium)
            routines.forEach { routine ->
                OutlinedButton(onClick = { onChoose(routine) }, enabled = !saving, modifier = Modifier.fillMaxWidth()) {
                    Text("${routine.name} · ${routine.minutes} min · ${routine.packages.size} apps")
                }
            }
            for ((label, minutes) in FocusDefaults.templates) {
                TextButton(onClick = { onTemplate(label, minutes) }, enabled = !saving) { Text("$label · $minutes min") }
            }
            TextButton(onClick = { editExpanded = !editExpanded }) { Text(if (editExpanded) "Hide saved setup options" else "Save or edit a setup") }
            if (editExpanded) {
            OutlinedTextField(
                value = name, onValueChange = onNameChange, enabled = !saving,
                label = { Text("Routine name") }, singleLine = true,
                supportingText = { Text("Name your setup (up to 40 characters).") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onSave, enabled = canSave && !saving) {
                Text(if (saving) "Saving…" else if (isEditing) "Update routine" else "Save routine")
            }
            if (isEditing) TextButton(onClick = onNew, enabled = !saving) { Text("Save setup as a new routine") }
            }
            if (message != null) Text(message, style = MaterialTheme.typography.bodySmall)
        }
    }
}
