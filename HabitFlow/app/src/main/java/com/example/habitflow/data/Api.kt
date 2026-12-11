package com.example.habitflow.data

import com.example.habitflow.model.Habit
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDateTime

class ApiException(val code: Int, message: String) : Exception(message)

// Very small HTTP client for the FastAPI backend (see backend/API.md).
// Blocking calls: always call these from Dispatchers.IO.
object Api {
    var baseUrl = "http://127.0.0.1:8000"
    var token: String? = null

    private fun request(method: String, path: String, body: JSONObject? = null): String {
        val conn = URL(baseUrl.trim().trimEnd('/') + path).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 5000
        conn.readTimeout = 5000
        token?.let { conn.setRequestProperty("Authorization", "Bearer $it") }
        if (body != null) {
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
        }
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (code !in 200..299) throw ApiException(code, errorMessage(code, text))
            return text
        } finally {
            conn.disconnect()
        }
    }

    // FastAPI errors: {"detail": "text"} or {"detail": [{"msg": "..."}]} for 422.
    private fun errorMessage(code: Int, text: String): String = try {
        when (val detail = JSONObject(text).opt("detail")) {
            is String -> detail
            is JSONArray -> detail.getJSONObject(0).optString("msg", "Invalid data")
            else -> "Server error ($code)"
        }
    } catch (e: Exception) {
        "Server error ($code)"
    }

    // ---------- Auth ----------
    fun register(username: String, password: String) {
        request("POST", "/auth/register", JSONObject().put("username", username).put("password", password))
    }

    fun login(username: String, password: String): String {
        val json = JSONObject(request("POST", "/auth/login",
            JSONObject().put("username", username).put("password", password)))
        return json.getString("access_token")
    }

    fun me(): String = JSONObject(request("GET", "/auth/me")).getString("username")

    // ---------- Habits ----------
    fun listHabits(): List<Habit> {
        val array = JSONArray(request("GET", "/habits"))
        return (0 until array.length()).map { parseHabit(array.getJSONObject(it)) }
    }

    fun createHabit(name: String, category: String, description: String): Habit =
        parseHabit(JSONObject(request("POST", "/habits", habitJson(name, category, description))))

    fun updateHabit(id: Int, name: String, category: String, description: String): Habit =
        parseHabit(JSONObject(request("PUT", "/habits/$id", habitJson(name, category, description))))

    fun deleteHabit(id: Int) {
        request("DELETE", "/habits/$id")
    }

    // The phone sends its own date, so "today" is the user's day, not the server's.
    fun complete(id: Int, date: String) {
        request("POST", "/habits/$id/complete", JSONObject().put("date", date))
    }

    fun uncomplete(id: Int, date: String) {
        request("DELETE", "/habits/$id/complete?date=$date")
    }

    private fun habitJson(name: String, category: String, description: String) =
        JSONObject().put("name", name).put("category", category).put("description", description)

    private fun parseHabit(json: JSONObject): Habit {
        val dates = json.optJSONArray("completed_dates") ?: JSONArray()
        return Habit(
            id = json.getInt("id"),
            name = json.getString("name"),
            category = json.optString("category", "Personal"),
            description = json.optString("description", ""),
            // "2026-12-11T03:26:56.644502" -> keep "2026-12-11T03:26:56"
            createdAt = runCatching { LocalDateTime.parse(json.getString("created_at").take(19)) }
                .getOrDefault(LocalDateTime.now()),
            completedDates = (0 until dates.length()).map { dates.getString(it) }.toSet()
        )
    }
}
