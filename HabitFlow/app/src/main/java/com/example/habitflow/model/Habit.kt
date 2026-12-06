package com.example.habitflow.model

import java.time.LocalDate

val HabitEmoji = listOf("📚", "💧", "🏃", "🧘", "✍️", "🌿", "💪", "☀️")

data class Habit(
    val id: Int,
    val name: String,
    val category: String,
    val emoji: String,
    val colorIndex: Int,
    val completedDates: Set<String> = emptySet()
)

fun dateKey(date: LocalDate = LocalDate.now()) = date.toString()
fun sampleHabits(): List<Habit> {
    val today = LocalDate.now()
    fun history(vararg daysAgo: Long) = daysAgo.map { today.minusDays(it).toString() }.toSet()
    return listOf(
        Habit(1, "Read 20 minutes", "Learning", "📚", 0, history(0, 1, 2, 3, 4)),
        Habit(2, "Drink 8 glasses", "Health", "💧", 3, history(0, 1, 3, 4)),
        Habit(3, "Morning workout", "Fitness", "🏃", 2, history(1, 2, 4)),
        Habit(4, "Meditate", "Mindfulness", "🧘", 1, history(0, 2, 3))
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
