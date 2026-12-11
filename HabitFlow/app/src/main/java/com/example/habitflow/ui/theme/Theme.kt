package com.example.habitflow.ui.theme

import androidx.compose.foundation.background
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

@Composable
fun HabitFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green, onPrimary = Color.White, background = CanvasColor,
            surface = Color.White, onSurface = Ink,
            // Dialogs and menus: white like the cards (Material's default is lavender).
            surfaceContainerLow = Color.White, surfaceContainer = Color.White,
            surfaceContainerHigh = Color.White
        ),
        content = content
    )
}
