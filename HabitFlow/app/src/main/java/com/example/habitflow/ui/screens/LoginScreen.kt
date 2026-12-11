package com.example.habitflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitflow.model.*
import com.example.habitflow.ui.DEFAULT_SERVER_URL
import com.example.habitflow.ui.theme.*

@Composable
fun LoginScreen(
    serverUrl: String,
    onServerUrlChange: (String) -> Unit,
    loading: Boolean,
    error: String?,
    onSubmit: (username: String, password: String, isRegister: Boolean) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }

    // Register: the backend rules must be respected.
    // Sign in: we only check that both fields are filled.
    val canSubmit = !loading && if (isRegister) {
        isUsernameValid(username) && isPasswordValid(password)
    } else {
        username.isNotEmpty() && password.isNotEmpty()
    }

    Column(
        modifier = Modifier.fillMaxSize().background(CanvasColor).imePadding()
            .verticalScroll(rememberScrollState()).padding(30.dp),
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
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = ErrorRed, fontSize = 13.sp, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { onSubmit(username.trim(), password, isRegister) },
            enabled = canSubmit,
            modifier = Modifier.fillMaxWidth().height(55.dp),
            shape = RoundedCornerShape(15.dp)
        ) {
            if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(if (isRegister) "Create account" else "Sign in", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = { isRegister = !isRegister }) {
            Text(if (isRegister) "Already have an account? Sign in" else "New here? Create an account")
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = { showServerDialog = true }) {
            Text("⚙  Server settings", fontSize = 12.sp, color = Muted)
        }
    }

    if (showServerDialog) {
        ServerDialog(
            current = serverUrl,
            onDismiss = { showServerDialog = false },
            onSave = { onServerUrlChange(it); showServerDialog = false }
        )
    }
}

// Backend address. Default http://127.0.0.1:8000 (emulator / USB phone with adb reverse).
@Composable
private fun ServerDialog(current: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var url by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Server settings", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Server address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text("Emulator or USB phone: http://127.0.0.1:8000\nPhone on Wi-Fi: http://<computer IP>:8000", fontSize = 12.sp, color = Muted)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(url.trim()) }) { Text("Save") } },
        dismissButton = {
            TextButton(onClick = { url = DEFAULT_SERVER_URL }) { Text("Reset") }
        }
    )
}
