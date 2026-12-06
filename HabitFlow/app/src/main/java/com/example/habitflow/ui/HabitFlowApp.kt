package com.example.habitflow.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitflow.model.*
import com.example.habitflow.ui.components.*
import com.example.habitflow.ui.screens.*
import com.example.habitflow.ui.theme.*

@Composable
fun HabitFlowApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var currentTab by remember { mutableIntStateOf(0) }
    val habits = remember { mutableStateListOf<Habit>().apply { addAll(sampleHabits()) } }
    var editing by remember { mutableStateOf<Habit?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Habit?>(null) }

    val toggleToday: (Int) -> Unit = { id ->
        val index = habits.indexOfFirst { it.id == id }
        if (index != -1) {
            val h = habits[index]
            val today = dateKey()
            habits[index] = h.copy(completedDates = if (today in h.completedDates)
                h.completedDates - today else h.completedDates + today)
        }
    }

    if (!isLoggedIn) {
        LoginScreen(onContinue = { name ->
            username = name
            isLoggedIn = true
        })
        return
    }

    Scaffold(
        containerColor = CanvasColor,
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                listOf("⌂" to "Home", "▤" to "Habits", "▥" to "Insights", "◯" to "Profile")
                    .forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = currentTab == index,
                            onClick = { currentTab = index },
                            icon = { Text(item.first, fontSize = 23.sp, color = if (currentTab == index) Green else Muted) },
                            label = { Text(item.second, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Green, selectedTextColor = Green,
                                indicatorColor = PaleGreen, unselectedTextColor = Muted
                            )
                        )
                    }
            }
        },
        floatingActionButton = {
            if (currentTab == 0 || currentTab == 1) {
                FloatingActionButton(
                    onClick = { editing = null; showEditor = true },
                    containerColor = Green, contentColor = Color.White,
                    shape = RoundedCornerShape(18.dp)
                ) { Text("+", fontSize = 30.sp) }
            }
        }
    ) { padding ->
        when (currentTab) {
            0 -> HomeScreen(
                name = username, habits = habits, modifier = Modifier.padding(padding),
                onToggle = toggleToday,
                onSeeAll = { currentTab = 1 }
            )
            1 -> HabitsScreen(
                habits = habits, modifier = Modifier.padding(padding),
                onEdit = { editing = it; showEditor = true },
                onDelete = { deleteTarget = it },
                onToggle = toggleToday
            )
            2 -> InsightsScreen(habits, Modifier.padding(padding))
            else -> ProfileScreen(username, habits.size, Modifier.padding(padding),
                onSignOut = { isLoggedIn = false; currentTab = 0 })
        }
    }

    if (showEditor) {
        HabitEditorDialog(
            habit = editing,
            onDismiss = { showEditor = false },
            onSave = { name, category, description ->
                if (editing == null) {
                    // Temporary id: the backend will give the real one.
                    val newId = (habits.maxOfOrNull { it.id } ?: 0) + 1
                    habits.add(Habit(id = newId, name = name, category = category, description = description))
                } else {
                    val index = habits.indexOfFirst { it.id == editing!!.id }
                    if (index >= 0) habits[index] = habits[index].copy(
                        name = name, category = category, description = description
                    )
                }
                showEditor = false
            }
        )
    }
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete habit?") },
            text = { Text("${target.name} and its completion history will be removed from this demo.") },
            confirmButton = {
                TextButton(onClick = { habits.removeAll { it.id == target.id }; deleteTarget = null }) {
                    Text("Delete", color = ErrorRed)
                }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}
