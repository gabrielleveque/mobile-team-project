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
fun InsightsScreen(habits: List<Habit>, modifier: Modifier = Modifier) {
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
