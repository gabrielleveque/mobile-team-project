package com.example.habitflow.ui.components

import androidx.compose.foundation.BorderStroke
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
    actions: (@Composable () -> Unit)? = null   // extra buttons shown after the checkbox
) {
    val streak = streakFor(habit)
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() },
        // Done today: light green card so progress is visible at a glance.
        colors = CardDefaults.cardColors(containerColor = if (checked) DoneTint else Color.White),
        border = if (checked) BorderStroke(1.dp, Green.copy(alpha = .3f)) else null,
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            // Emoji of the habit's category
            Box(Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)).background(PaleGreen),
                contentAlignment = Alignment.Center) {
                Text(categoryEmoji(habit.category), fontSize = 24.sp)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(habit.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (habit.description.isNotBlank()) {
                    Text(habit.description, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryChip(habit.category)
                    Spacer(Modifier.width(8.dp))
                    if (streak > 0) {
                        Text("🔥 $streak-day streak", color = Flame, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("No streak yet", color = Muted, fontSize = 11.sp)
                    }
                }
                if (showCreatedAt) {
                    val since = habit.createdAt.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH))
                    Text("Since $since", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Checkbox(checked = checked, onCheckedChange = { onClick() }, colors = CheckboxDefaults.colors(checkedColor = Green))
            actions?.invoke()
        }
    }
}

@Composable
fun CategoryChip(category: String) {
    Text(
        category,
        color = Green, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(PaleGreen)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}
