package com.example.habitflow.model

import java.time.LocalDate
import java.time.LocalDateTime

// Same fields as the backend's habit (see backend/API.md).
data class Habit(
    val id: Int,
    val name: String,                      // 1 to 100 characters
    val category: String,                  // one of HABIT_CATEGORIES
    val description: String = "",          // 0 to 500 characters
    val createdAt: LocalDateTime = LocalDateTime.now(),
    // Days the habit was done ("2026-12-07"), sent by the backend in `completed_dates`.
    val completedDates: Set<String> = emptySet()
)

// Same limits as the backend, so the app never sends something it will refuse.
const val HABIT_NAME_MAX = 100
const val HABIT_DESCRIPTION_MAX = 500

// The only categories allowed (same list as the backend: backend/app/schemas.py, Category).
val HABIT_CATEGORIES = listOf(
    "Personal", "Health", "Fitness", "Learning",
    "Mindfulness", "Productivity", "Social", "Finance"
)

fun categoryEmoji(category: String) = when (category) {
    "Health" -> "💧"
    "Fitness" -> "💪"
    "Learning" -> "📚"
    "Mindfulness" -> "🧘"
    "Productivity" -> "✅"
    "Social" -> "💬"
    "Finance" -> "💰"
    else -> "✨"
}

fun dateKey(date: LocalDate = LocalDate.now()) = date.toString()

fun streakFor(habit: Habit): Int {
    var day = LocalDate.now()
    if (dateKey(day) !in habit.completedDates) day = day.minusDays(1)
    var count = 0
    while (dateKey(day) in habit.completedDates) {
        count++
        day = day.minusDays(1)
    }
    return count
}
