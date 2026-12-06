package com.example.habitflow.model

import java.time.LocalDate
import java.time.LocalDateTime

// Same fields as the backend's habit (see backend/API.md), plus `category`
// which the backend does not have yet.
data class Habit(
    val id: Int,
    val name: String,                      // 1 to 100 characters
    val category: String,                  // not in the backend yet
    val description: String = "",          // 0 to 500 characters
    val createdAt: LocalDateTime = LocalDateTime.now(),
    // Days the habit was done ("2026-12-07"). The backend keeps these separately
    // (GET /habits/{id}/logs), but the screens need them for streaks and stats.
    val completedDates: Set<String> = emptySet()
)

// Same limits as the backend, so the app never sends something it will refuse.
const val HABIT_NAME_MAX = 100
const val HABIT_DESCRIPTION_MAX = 500

fun dateKey(date: LocalDate = LocalDate.now()) = date.toString()

fun sampleHabits(): List<Habit> {
    val today = LocalDate.now()
    fun history(vararg daysAgo: Long) = daysAgo.map { today.minusDays(it).toString() }.toSet()
    fun createdDaysAgo(days: Long) = LocalDateTime.now().minusDays(days)
    return listOf(
        Habit(1, "Read 20 minutes", "Learning", "Before going to bed", createdDaysAgo(10), history(0, 1, 2, 3, 4)),
        Habit(2, "Drink 8 glasses", "Health", "", createdDaysAgo(8), history(0, 1, 3, 4)),
        Habit(3, "Morning workout", "Fitness", "Push-ups and stretching", createdDaysAgo(6), history(1, 2, 4)),
        Habit(4, "Meditate", "Mindfulness", "", createdDaysAgo(4), history(0, 2, 3))
    )
}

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
