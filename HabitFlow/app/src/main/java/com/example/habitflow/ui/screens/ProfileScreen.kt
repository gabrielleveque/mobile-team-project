package com.example.habitflow.ui.screens

import androidx.compose.foundation.background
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
import com.example.habitflow.ui.theme.*

@Composable
fun ProfileScreen(username: String, count: Int, modifier: Modifier = Modifier, onSignOut: () -> Unit) {
    Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
        Text("Profile", fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
            Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(62.dp).clip(CircleShape).background(PaleGreen), contentAlignment = Alignment.Center) {
                    Text(username.take(1).uppercase(), color = Green, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(15.dp))
                Column(Modifier.weight(1f)) {
                    Text(username, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("HabitFlow member", color = Muted, fontSize = 12.sp)
                }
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
}
