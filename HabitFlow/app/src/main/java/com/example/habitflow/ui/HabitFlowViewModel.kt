package com.example.habitflow.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitflow.data.Api
import com.example.habitflow.data.ApiException
import com.example.habitflow.model.Habit
import com.example.habitflow.model.dateKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// 127.0.0.1 works on the emulator and on a USB phone thanks to `adb reverse tcp:8000 tcp:8000`
// (done automatically at each build, see app/build.gradle.kts).
const val DEFAULT_SERVER_URL = "http://127.0.0.1:8000"

// Holds the app state (survives screen rotation) and talks to the backend.
class HabitFlowViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("habitflow", Context.MODE_PRIVATE)

    var serverUrl by mutableStateOf(prefs.getString("server_url", DEFAULT_SERVER_URL)!!)
    var username by mutableStateOf(prefs.getString("username", "")!!)
        private set
    var isLoggedIn by mutableStateOf(false)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
    val habits = mutableStateListOf<Habit>()

    init {
        Api.baseUrl = serverUrl
        Api.token = prefs.getString("token", null)
        if (Api.token != null) {
            isLoggedIn = true   // stay signed in between launches
            refresh()
        }
    }

    private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) { block() }

    // Runs a backend call and turns any failure into a message for the UI.
    private fun call(block: suspend () -> Unit) = viewModelScope.launch {
        loading = true
        error = null
        try {
            block()
        } catch (e: ApiException) {
            if (e.code == 401 && isLoggedIn) {
                signOut()
                error = "Session expired, please sign in again"
            } else {
                error = e.message
            }
        } catch (e: Exception) {
            Log.e("HabitFlow", "Request to ${Api.baseUrl} failed", e)
            error = "Cannot reach the server at ${Api.baseUrl} (${e.javaClass.simpleName})"
        } finally {
            loading = false
        }
    }

    fun submitAuth(name: String, password: String, isRegister: Boolean) = call {
        Api.baseUrl = serverUrl.trim()
        prefs.edit { putString("server_url", Api.baseUrl) }
        if (isRegister) io { Api.register(name, password) }
        val token = io { Api.login(name, password) }
        Api.token = token
        username = name
        prefs.edit { putString("token", token); putString("username", name) }
        habits.clear()
        habits.addAll(io { Api.listHabits() })
        isLoggedIn = true
    }

    fun refresh() = call {
        val list = io { Api.listHabits() }
        habits.clear()
        habits.addAll(list)
    }

    fun signOut() {
        Api.token = null
        prefs.edit { remove("token") }
        habits.clear()
        isLoggedIn = false
    }

    fun saveHabit(editing: Habit?, name: String, category: String, description: String) = call {
        if (editing == null) {
            habits.add(io { Api.createHabit(name, category, description) })
        } else {
            val updated = io { Api.updateHabit(editing.id, name, category, description) }
            val index = habits.indexOfFirst { it.id == editing.id }
            if (index >= 0) habits[index] = updated
        }
    }

    fun deleteHabit(habit: Habit) = call {
        io { Api.deleteHabit(habit.id) }
        habits.removeAll { it.id == habit.id }
    }

    fun toggleToday(id: Int) = call {
        val index = habits.indexOfFirst { it.id == id }
        if (index == -1) return@call
        val habit = habits[index]
        val today = dateKey()
        if (today in habit.completedDates) {
            io { Api.uncomplete(id, today) }
            habits[index] = habit.copy(completedDates = habit.completedDates - today)
        } else {
            io { Api.complete(id, today) }
            habits[index] = habit.copy(completedDates = habit.completedDates + today)
        }
    }
}
