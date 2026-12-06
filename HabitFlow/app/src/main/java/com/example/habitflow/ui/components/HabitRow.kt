package com.example.habitflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitflow.model.*
import com.example.habitflow.ui.theme.*
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HabitRow(
    habit: Habit,
    checked: Boolean,
    onClick: () -> Unit,
    showCreatedAt: Boolean = false,
    actions: (@Composable () -> Unit)? = null
) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            // First letter of the habit name
            Box(Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)).background(PaleGreen),
                contentAlignment = Alignment.Center) {
                Text(habit.name.take(1).uppercase(), color = Green, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(habit.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (habit.description.isNotBlank()) {
                    Text(habit.description, color = Ink, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(habit.category + " · " + streakFor(habit) + " day streak 🔥", color = Muted, fontSize = 11.sp)
                if (showCreatedAt) {
                    val since = habit.createdAt.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH))
                    Text("Since $since", color = Muted, fontSize = 11.sp)
                }
            }
            if (actions != null) { actions() } else {
                Checkbox(checked = checked, onCheckedChange = { onClick() }, colors = CheckboxDefaults.colors(checkedColor = Green))
            }
        }
    }
}
