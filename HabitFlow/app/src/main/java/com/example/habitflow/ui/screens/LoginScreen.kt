package com.example.habitflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitflow.model.*
import com.example.habitflow.ui.theme.*

@Composable
fun LoginScreen(onContinue: (username: String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }

    // Register: the backend rules must be respected.
    // Sign in: we only check that both fields are filled.
    val canSubmit = if (isRegister) {
        isUsernameValid(username) && isPasswordValid(password)
    } else {
        username.isNotEmpty() && password.isNotEmpty()
    }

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
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            isError = isRegister && username.isNotEmpty() && !isUsernameValid(username),
            supportingText = if (isRegister) {
                { Text("$USERNAME_MIN to $USERNAME_MAX characters") }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = isRegister && password.isNotEmpty() && !isPasswordValid(password),
            supportingText = if (isRegister) {
                { Text("$PASSWORD_MIN to $PASSWORD_MAX characters") }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { onContinue(username) },
            enabled = canSubmit,
            modifier = Modifier.fillMaxWidth().height(55.dp),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text(if (isRegister) "Create account" else "Sign in", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = { isRegister = !isRegister }) {
            Text(if (isRegister) "Already have an account? Sign in" else "New here? Create an account")
        }
        Spacer(Modifier.height(10.dp))
        Text("Frontend preview only · no real authentication yet", fontSize = 12.sp, color = Muted, textAlign = TextAlign.Center)
    }
}
