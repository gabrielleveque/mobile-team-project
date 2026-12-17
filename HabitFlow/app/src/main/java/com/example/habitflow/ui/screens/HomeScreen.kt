package com.example.habitflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.habitflow.ui.components.*
import com.example.habitflow.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(name: String, habits: List<Habit>, modifier: Modifier = Modifier,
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
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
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
