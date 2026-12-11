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
fun HabitFlowApp(vm: HabitFlowViewModel) {
    var currentTab by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<Habit?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Habit?>(null) }
    val habits = vm.habits

    if (!vm.isLoggedIn) {
        LoginScreen(
            serverUrl = vm.serverUrl,
            onServerUrlChange = { vm.serverUrl = it },
            loading = vm.loading,
            error = vm.error,
            onSubmit = { name, password, isRegister -> vm.submitAuth(name, password, isRegister) }
        )
        return
    }

    // Show backend errors as a snackbar.
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm.error) {
        vm.error?.let {
            snackbar.showSnackbar(it)
            vm.error = null
        }
    }

    Scaffold(
        containerColor = CanvasColor,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth().statusBarsPadding(), color = Green)
        },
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
                name = vm.username, habits = habits, modifier = Modifier.padding(padding),
                onToggle = { vm.toggleToday(it) },
                onSeeAll = { currentTab = 1 }
            )
            1 -> HabitsScreen(
                habits = habits, modifier = Modifier.padding(padding),
                onEdit = { editing = it; showEditor = true },
                onDelete = { deleteTarget = it },
                onToggle = { vm.toggleToday(it) }
            )
            2 -> InsightsScreen(habits, Modifier.padding(padding))
            else -> ProfileScreen(vm.username, habits, vm.serverUrl, Modifier.padding(padding),
                onRefresh = { vm.refresh() },
                onSignOut = { vm.signOut(); currentTab = 0 })
        }
    }

    if (showEditor) {
        HabitEditorDialog(
            habit = editing,
            onDismiss = { showEditor = false },
            onSave = { name, category, description ->
                vm.saveHabit(editing, name, category, description)
                showEditor = false
            }
        )
    }
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete habit?") },
            text = { Text("${target.name} and its completion history will be deleted.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteHabit(target); deleteTarget = null }) {
                    Text("Delete", color = ErrorRed)
                }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}
