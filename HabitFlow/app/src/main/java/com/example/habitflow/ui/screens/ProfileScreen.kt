package com.example.habitflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

@Composable
fun ProfileScreen(username: String, habits: List<Habit>, serverUrl: String, modifier: Modifier = Modifier,
                  onRefresh: () -> Unit, onSignOut: () -> Unit) {
    val doneToday = habits.count { dateKey() in it.completedDates }
    val bestStreak = habits.maxOfOrNull { streakFor(it) } ?: 0
    val checkIns = habits.sumOf { it.completedDates.size }
    val favorite = habits.groupingBy { it.category }.eachCount().maxByOrNull { it.value }?.key

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Text("Profile", fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, color = Ink)

        // Header, same style as the "Today's progress" card of the home screen
        Card(colors = CardDefaults.cardColors(containerColor = Green), shape = RoundedCornerShape(25.dp)) {
            Row(Modifier.fillMaxWidth().padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                    Text(username.take(1).uppercase(), color = Green, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(username, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (favorite != null) "${categoryEmoji(favorite)} Mostly $favorite" else "HabitFlow member",
                        color = Color.White.copy(alpha = .85f), fontSize = 13.sp
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("📋", "${habits.size}", "Habits", Modifier.weight(1f))
            StatTile("✅", "$doneToday/${habits.size}", "Done today", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("🔥", "$bestStreak", "Best active streak", Modifier.weight(1f))
            StatTile("⭐", "$checkIns", "Total check-ins", Modifier.weight(1f))
        }

        // Account / sync
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
            Column {
                SettingsRow("🌐", "Synced with server", serverUrl, onClick = null)
                HorizontalDivider(color = Stroke, modifier = Modifier.padding(horizontal = 18.dp))
                SettingsRow("↻", "Sync now", "Reload your habits", onClick = onRefresh)
            }
        }

        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ErrorRed.copy(alpha = .5f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
        ) {
            Text("Sign out", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun StatTile(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 20.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text(label, fontSize = 12.sp, color = Muted)
        }
    }
}

@Composable
private fun SettingsRow(icon: String, title: String, subtitle: String, onClick: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(PaleGreen), contentAlignment = Alignment.Center) {
            Text(icon, color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 15.sp)
            Text(subtitle, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (onClick != null) Text("›", color = Muted, fontSize = 22.sp)
    }
}
