package com.example.habitflow.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.habitflow.model.*

@Composable
fun HabitEditorDialog(
    habit: Habit?,  // null = create a new habit
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, description: String) -> Unit
) {
    var name by remember(habit) { mutableStateOf(habit?.name ?: "") }
    var category by remember(habit) { mutableStateOf(habit?.category ?: "Personal") }
    var description by remember(habit) { mutableStateOf(habit?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (habit == null) "New habit" else "Edit habit", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    // Never accept more characters than the backend allows.
                    onValueChange = { if (it.length <= HABIT_NAME_MAX) name = it },
                    label = { Text("Habit name") },
                    placeholder = { Text("e.g. Read 20 minutes") },
                    supportingText = { Text("${name.length}/$HABIT_NAME_MAX") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= HABIT_DESCRIPTION_MAX) description = it },
                    label = { Text("Description (optional)") },
                    supportingText = { Text("${description.length}/$HABIT_DESCRIPTION_MAX") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = {
                onSave(name.trim(), category.trim().ifBlank { "Personal" }, description.trim())
            }) { Text(if (habit == null) "Add habit" else "Save changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
