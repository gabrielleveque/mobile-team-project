package com.example.habitflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Ink = Color(0xFF1F2633)
private val Muted = Color(0xFF818997)
private val CanvasColor = Color(0xFFF6F8F7)
private val Green = Color(0xFF18A877)
private val PaleGreen = Color(0xFFE1F5EB)
private val Stroke = Color(0xFFE8ECEB)
private val Purple = Color(0xFF8D78D6)
private val Orange = Color(0xFFF3A65C)
private val Blue = Color(0xFF5B9BD5)
private val HabitColors = listOf(Green, Purple, Orange, Blue)
private val HabitEmoji = listOf("📚", "💧", "🏃", "🧘", "✍️", "🌿", "💪", "☀️")

data class Habit(
    val id: Int,
    val name: String,
    val category: String,
    val emoji: String,
    val colorIndex: Int,
    val completedDates: Set<String> = emptySet()
)

private fun colorFor(index: Int) = HabitColors[index.coerceIn(0, HabitColors.lastIndex)]
private fun dateKey(date: LocalDate = LocalDate.now()) = date.toString()
private fun sampleHabits(): List<Habit> {
    val today = LocalDate.now()
    fun history(vararg daysAgo: Long) = daysAgo.map { today.minusDays(it).toString() }.toSet()
    return listOf(
        Habit(1, "Read 20 minutes", "Learning", "📚", 0, history(0, 1, 2, 3, 4)),
        Habit(2, "Drink 8 glasses", "Health", "💧", 3, history(0, 1, 3, 4)),
        Habit(3, "Morning workout", "Fitness", "🏃", 2, history(1, 2, 4)),
        Habit(4, "Meditate", "Mindfulness", "🧘", 1, history(0, 2, 3))
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Green, onPrimary = Color.White, background = CanvasColor,
                    surface = Color.White, onSurface = Ink
                )
            ) { HabitFlowApp() }
        }
    }
}

@Composable
private fun HabitFlowApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("Alex") }
    var currentTab by remember { mutableIntStateOf(0) }
    val habits = remember { mutableStateListOf<Habit>().apply { addAll(sampleHabits()) } }
    var editing by remember { mutableStateOf<Habit?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Habit?>(null) }

    if (!isLoggedIn) {
        LoginScreen(onContinue = { name ->
            displayName = name.ifBlank { "Alex" }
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
                name = displayName, habits = habits, modifier = Modifier.padding(padding),
                onToggle = { id ->
                    val index = habits.indexOfFirst { it.id == id }
                    if (index != -1) {
                        val h = habits[index]
                        val today = dateKey()
                        habits[index] = h.copy(completedDates = if (today in h.completedDates)
                            h.completedDates - today else h.completedDates + today)
                    }
                },
                onSeeAll = { currentTab = 1 }
            )
            1 -> HabitsScreen(
                habits = habits, modifier = Modifier.padding(padding),
                onEdit = { editing = it; showEditor = true },
                onDelete = { deleteTarget = it },
                onToggle = { id ->
                    val index = habits.indexOfFirst { it.id == id }
                    if (index != -1) {
                        val h = habits[index]
                        val today = dateKey()
                        habits[index] = h.copy(completedDates = if (today in h.completedDates)
                            h.completedDates - today else h.completedDates + today)
                    }
                }
            )
            2 -> InsightsScreen(habits, Modifier.padding(padding))
            else -> ProfileScreen(displayName, habits.size, Modifier.padding(padding),
                onSignOut = { isLoggedIn = false; currentTab = 0 },
                onNameChange = { displayName = it })
        }
    }

    if (showEditor) {
        HabitEditorDialog(
            habit = editing,
            onDismiss = { showEditor = false },
            onSave = { title, category, emoji, color ->
                if (editing == null) {
                    habits.add(Habit((habits.maxOfOrNull { it.id } ?: 0) + 1, title, category, emoji, color))
                } else {
                    val index = habits.indexOfFirst { it.id == editing!!.id }
                    if (index >= 0) habits[index] = habits[index].copy(
                        name = title, category = category, emoji = emoji, colorIndex = color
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
                    Text("Delete", color = Color(0xFFCC4752))
                }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun LoginScreen(onContinue: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().background(CanvasColor).padding(30.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(76.dp).clip(RoundedCornerShape(24.dp)).background(PaleGreen), contentAlignment = Alignment.Center) {
            Text("✓", color = Green, fontSize = 45.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))
        Text("HabitFlow", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text("Small steps. Big changes.", color = Muted, fontSize = 15.sp)
        Spacer(Modifier.height(45.dp))
        Text(if (isRegister) "Create your account" else "Welcome back", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(value = name, onValueChange = { name = it },
            label = { Text("Name or email") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = password, onValueChange = { password = it },
            label = { Text("Password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(20.dp))
        Button(onClick = { onContinue(name.substringBefore("@").ifBlank { "Alex" }) },
            modifier = Modifier.fillMaxWidth().height(55.dp), shape = RoundedCornerShape(15.dp)) {
            Text(if (isRegister) "Create demo account" else "Enter HabitFlow demo", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = { isRegister = !isRegister }) {
            Text(if (isRegister) "Already have an account? Sign in" else "New here? Create an account")
        }
        Spacer(Modifier.height(10.dp))
        Text("Frontend preview only · no real authentication yet", fontSize = 12.sp, color = Muted, textAlign = TextAlign.Center)
    }
}

@Composable
private fun HomeScreen(name: String, habits: List<Habit>, modifier: Modifier = Modifier,
                       onToggle: (Int) -> Unit, onSeeAll: () -> Unit) {
    val today = LocalDate.now()
    val completed = habits.count { dateKey() in it.completedDates }
    val progress = if (habits.isEmpty()) 0f else completed.toFloat() / habits.size
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(today.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.ENGLISH)), color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Hello, $name 👋", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Text("Let's make today count.", color = Muted, fontSize = 14.sp)
                }
                Box(Modifier.size(47.dp).clip(CircleShape).background(PaleGreen), contentAlignment = Alignment.Center) {
                    Text(name.take(1).uppercase(), color = Green, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Green), shape = RoundedCornerShape(25.dp)) {
                Column(Modifier.padding(22.dp)) {
                    Text("TODAY'S PROGRESS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = .8f))
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("$completed of ${habits.size} habits", fontSize = 25.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(if (progress == 1f && habits.isNotEmpty()) "Perfect day! Keep it up 🎉" else "You're building momentum!", fontSize = 13.sp, color = Color.White.copy(alpha = .85f))
                        }
                        Text("${(progress * 100).toInt()}%", fontSize = 29.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(20.dp))
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                        color = Color.White, trackColor = Color.White.copy(alpha = .25f))
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Today's habits", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                TextButton(onClick = onSeeAll) { Text("See all") }
            }
        }
        if (habits.isEmpty()) item { EmptyState("No habits yet", "Tap + to create your first habit.") }
        items(habits, key = { it.id }) { habit ->
            HabitRow(habit = habit, checked = dateKey() in habit.completedDates, onClick = { onToggle(habit.id) })
        }
        item {
            Spacer(Modifier.height(5.dp))
            Card(colors = CardDefaults.cardColors(containerColor = PaleGreen), shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("✨", fontSize = 29.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Consistency beats perfection", fontWeight = FontWeight.Bold, color = Ink)
                        Text("A little progress every day adds up.", color = Muted, fontSize = 12.sp)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(55.dp)) }
    }
}

@Composable
private fun HabitRow(habit: Habit, checked: Boolean, onClick: () -> Unit, actions: (@Composable () -> Unit)? = null) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)).background(colorFor(habit.colorIndex).copy(alpha = .13f)),
                contentAlignment = Alignment.Center) { Text(habit.emoji, fontSize = 26.sp) }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(habit.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(habit.category + " · " + streakFor(habit).toString() + " day streak 🔥", color = Muted, fontSize = 11.sp)
            }
            if (actions != null) { actions() } else {
                Checkbox(checked = checked, onCheckedChange = { onClick() }, colors = CheckboxDefaults.colors(checkedColor = Green))
            }
        }
    }
}

private fun streakFor(habit: Habit): Int {
    var day = LocalDate.now()
    if (dateKey(day) !in habit.completedDates) day = day.minusDays(1)
    var count = 0
    while (dateKey(day) in habit.completedDates) {
        count++
        day = day.minusDays(1)
    }
    return count
}

@Composable
private fun HabitsScreen(habits: List<Habit>, modifier: Modifier = Modifier,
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
            HabitRow(habit, dateKey() in habit.completedDates, onClick = { onToggle(habit.id) }, actions = {
                TextButton(onClick = { onEdit(habit) }, contentPadding = PaddingValues(horizontal = 5.dp)) { Text("Edit", fontSize = 12.sp) }
                TextButton(onClick = { onDelete(habit) }, contentPadding = PaddingValues(horizontal = 5.dp)) {
                    Text("Delete", fontSize = 12.sp, color = Color(0xFFCD6770))
                }
            })
        }
        item { Text("Tap a habit card to check it off for today.", color = Muted, fontSize = 12.sp) }
        item { Spacer(Modifier.height(65.dp)) }
    }
}

@Composable
private fun InsightsScreen(habits: List<Habit>, modifier: Modifier = Modifier) {
    val today = LocalDate.now()
    val lastSeven = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val done7 = lastSeven.sumOf { day -> habits.count { dateKey(day) in it.completedDates } }
    val possible7 = habits.size * 7
    val rate = if (possible7 == 0) 0 else (done7 * 100 / possible7)
    val longest = habits.maxOfOrNull { streakFor(it) } ?: 0
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(22.dp), verticalArrangement = Arrangement.spacedBy(19.dp)) {
        item {
            Text("Your insights", fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("See how far you've come", color = Muted)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InsightCard("$rate%", "7-day consistency", "📈", Modifier.weight(1f))
                InsightCard("$longest", "Best active streak", "🔥", Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text("This week", fontSize = 19.sp, color = Ink, fontWeight = FontWeight.Bold)
                    Text("Habits completed each day", fontSize = 12.sp, color = Muted)
                    Spacer(Modifier.height(25.dp))
                    Row(Modifier.fillMaxWidth().height(165.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                        lastSeven.forEach { day ->
                            val number = habits.count { dateKey(day) in it.completedDates }
                            val fraction = if (habits.isEmpty()) 0f else number.toFloat() / habits.size
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f).fillMaxHeight()) {
                                Text("$number", fontSize = 11.sp, color = Muted)
                                Spacer(Modifier.height(5.dp))
                                Box(Modifier.width(24.dp).height((105 * fraction.coerceAtLeast(.04f)).dp)
                                    .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                    .background(if (day == today) Green else PaleGreen))
                                Spacer(Modifier.height(9.dp))
                                Text(day.format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)).take(2), fontSize = 11.sp, color = Muted)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("Habit breakdown", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        if (habits.isEmpty()) item { EmptyState("No statistics yet", "Create a habit to see your progress.") }
        items(habits, key = { it.id }) { habit ->
            val finished = lastSeven.count { dateKey(it) in habit.completedDates }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(17.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(habit.emoji, fontSize = 23.sp)
                        Spacer(Modifier.width(9.dp))
                        Text(habit.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text("$finished/7", color = Muted, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(11.dp))
                    LinearProgressIndicator(progress = { finished / 7f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = colorFor(habit.colorIndex), trackColor = Stroke)
                }
            }
        }
        item { Spacer(Modifier.height(25.dp)) }
    }
}

@Composable
private fun InsightCard(value: String, label: String, emoji: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(17.dp)) {
            Text(emoji, fontSize = 25.sp)
            Spacer(Modifier.height(10.dp))
            Text(value, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text(label, fontSize = 12.sp, color = Muted)
        }
    }
}

@Composable
private fun ProfileScreen(name: String, count: Int, modifier: Modifier = Modifier, onSignOut: () -> Unit,
                          onNameChange: (String) -> Unit) {
    var showNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(name) { mutableStateOf(name) }
    Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
        Text("Profile", fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
            Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(62.dp).clip(CircleShape).background(PaleGreen), contentAlignment = Alignment.Center) {
                    Text(name.take(1).uppercase(), color = Green, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(15.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("HabitFlow member", color = Muted, fontSize = 12.sp)
                }
                TextButton(onClick = { draftName = name; showNameDialog = true }) { Text("Edit") }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(19.dp)) {
                Text("Your journey", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(9.dp))
                Text("$count habits in your routine", color = Muted)
                Text("Keep showing up, one day at a time.", color = Muted, fontSize = 12.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = PaleGreen), shape = RoundedCornerShape(18.dp)) {
            Text("☁  Demo mode: habit data is stored only in memory and will reset when the app process restarts. Connect Room and Firebase for the final project.",
                modifier = Modifier.padding(17.dp), fontSize = 13.sp, color = Ink)
        }
        OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
            Text("Sign out of demo")
        }
    }
    if (showNameDialog) {
        AlertDialog(onDismissRequest = { showNameDialog = false }, title = { Text("Edit display name") },
            text = { OutlinedTextField(value = draftName, onValueChange = { draftName = it }, singleLine = true, label = { Text("Name") }) },
            confirmButton = { TextButton(onClick = { if (draftName.isNotBlank()) onNameChange(draftName.trim()); showNameDialog = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showNameDialog = false }) { Text("Cancel") } })
    }
}

@Composable
private fun HabitEditorDialog(habit: Habit?, onDismiss: () -> Unit,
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

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 38.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🌱", fontSize = 42.sp)
        Spacer(Modifier.height(10.dp))
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(subtitle, color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}
