package com.example.habitflow.ui.theme

import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF1F2633)
val Muted = Color(0xFF818997)
val CanvasColor = Color(0xFFF6F8F7)
val Green = Color(0xFF18A877)
val PaleGreen = Color(0xFFE1F5EB)
val Stroke = Color(0xFFE8ECEB)
val Purple = Color(0xFF8D78D6)
val Orange = Color(0xFFF3A65C)
val Blue = Color(0xFF5B9BD5)
val HabitColors = listOf(Green, Purple, Orange, Blue)

fun colorFor(index: Int) = HabitColors[index.coerceIn(0, HabitColors.lastIndex)]
