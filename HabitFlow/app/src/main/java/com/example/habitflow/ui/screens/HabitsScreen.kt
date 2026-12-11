package com.example.habitflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitflow.model.*
import com.example.habitflow.ui.components.*
import com.example.habitflow.ui.theme.*

@Composable
fun HabitsScreen(habits: List<Habit>, modifier: Modifier = Modifier,
                         onEdit: (Habit) -> Unit, onDelete: (Habit) -> Unit, onToggle: (Int) -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("My habits", fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("Manage your routines and daily goals", color = Muted)
            Spacer(Modifier.height(8.dp))
            Text("${habits.size} active habits", color = Green, fontWeight = FontWeight.SemiBold)
        }
        if (habits.isEmpty()) item { EmptyState("Nothing here yet", "Tap + to add a new habit.") }
        items(habits, key = { it.id }) { habit ->
            HabitRow(habit, dateKey() in habit.completedDates, onClick = { onToggle(habit.id) }, showCreatedAt = true, actions = {
                HabitMenu(onEdit = { onEdit(habit) }, onDelete = { onDelete(habit) })
            })
        }
        item { Text("Tap a habit card to check it off for today.", color = Muted, fontSize = 12.sp) }
        item { Spacer(Modifier.height(65.dp)) }
    }
}

@Composable
private fun HabitMenu(onEdit: () -> Unit, onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }, modifier = Modifier.size(32.dp)) {
            Text("⋮", fontSize = 22.sp, color = Muted, fontWeight = FontWeight.Bold)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false },
            shape = RoundedCornerShape(14.dp), containerColor = Color.White) {
            DropdownMenuItem(text = { Text("✎   Edit") }, onClick = { open = false; onEdit() })
            DropdownMenuItem(text = { Text("🗑   Delete", color = ErrorRed) }, onClick = { open = false; onDelete() })
        }
    }
}
