package com.example.habitflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitflow.model.*
import com.example.habitflow.ui.theme.*

@Composable
fun HabitEditorDialog(
    habit: Habit?,  // null = create a new habit
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, description: String) -> Unit
) {
    var name by remember(habit) { mutableStateOf(habit?.name ?: "") }
    // Old habits may have a category that is not in the list anymore: fall back to Personal.
    var category by remember(habit) {
        mutableStateOf(habit?.category?.takeIf { it in HABIT_CATEGORIES } ?: "Personal")
    }
    var description by remember(habit) { mutableStateOf(habit?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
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
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                CategoryDropdown(selected = category, onSelect = { category = it })
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= HABIT_DESCRIPTION_MAX) description = it },
                    label = { Text("Description (optional)") },
                    supportingText = { Text("${description.length}/$HABIT_DESCRIPTION_MAX") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(enabled = name.isNotBlank(), shape = RoundedCornerShape(12.dp), onClick = {
                onSave(name.trim(), category, description.trim())
            }) { Text(if (habit == null) "Add habit" else "Save changes", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text("Category") },
            leadingIcon = { Text(categoryEmoji(selected), fontSize = 18.sp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        ) {
            HABIT_CATEGORIES.forEach { option ->
                val isSelected = option == selected
                DropdownMenuItem(
                    text = {
                        Text(option, color = if (isSelected) Green else Ink,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                    },
                    leadingIcon = { Text(categoryEmoji(option), fontSize = 18.sp) },
                    trailingIcon = if (isSelected) { { Text("✓", color = Green, fontWeight = FontWeight.Bold) } } else null,
                    onClick = { onSelect(option); expanded = false },
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) PaleGreen else Color.Transparent)
                )
            }
        }
    }
}
