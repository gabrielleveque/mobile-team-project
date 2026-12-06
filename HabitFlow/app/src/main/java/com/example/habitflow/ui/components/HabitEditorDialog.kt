package com.example.habitflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitflow.model.*
import com.example.habitflow.ui.theme.*

@Composable
fun HabitEditorDialog(habit: Habit?, onDismiss: () -> Unit,
                              onSave: (String, String, String, Int) -> Unit) {
    var name by remember(habit) { mutableStateOf(habit?.name ?: "") }
    var category by remember(habit) { mutableStateOf(habit?.category ?: "Personal") }
    var emoji by remember(habit) { mutableStateOf(habit?.emoji ?: "🌿") }
    var colorIndex by remember(habit) { mutableIntStateOf(habit?.colorIndex ?: 0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (habit == null) "New habit" else "Edit habit", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Habit name") },
                    placeholder = { Text("e.g. Read 20 minutes") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Choose an icon", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    HabitEmoji.forEach { option ->
                        Box(Modifier.weight(1f).size(34.dp).clip(RoundedCornerShape(8.dp))
                            .background(if (emoji == option) PaleGreen else CanvasColor)
                            .clickable { emoji = option }, contentAlignment = Alignment.Center) { Text(option, fontSize = 18.sp) }
                    }
                }
                Text("Choose a color", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HabitColors.forEachIndexed { index, color ->
                        Box(Modifier.size(if (colorIndex == index) 35.dp else 29.dp)
                            .clip(CircleShape).background(color).clickable { colorIndex = index },
                            contentAlignment = Alignment.Center) {
                            if (index == colorIndex) Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text("Daily repetition · reminders can be added with backend integration.", fontSize = 11.sp, color = Muted)
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = {
                onSave(name.trim(), category.trim().ifBlank { "Personal" }, emoji, colorIndex)
            }) { Text(if (habit == null) "Add habit" else "Save changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
