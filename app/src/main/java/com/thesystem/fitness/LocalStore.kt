package com.thesystem.fitness

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("the_system_local", Context.MODE_PRIVATE)
    var xp: Int
        get() = prefs.getInt("xp", 0)
        set(value) { prefs.edit().putInt("xp", value.coerceAtLeast(0)).apply() }
    var completedSessions: Int
        get() = prefs.getInt("sessions", 0)
        set(value) { prefs.edit().putInt("sessions", value.coerceAtLeast(0)).apply() }
    var displayName: String
        get() = prefs.getString("name", "HUNTER") ?: "HUNTER"
        set(value) { prefs.edit().putString("name", value).apply() }
    var heightCm: String
        get() = prefs.getString("height", "") ?: ""
        set(value) { prefs.edit().putString("height", value).apply() }
    var weightKg: String
        get() = prefs.getString("weight", "") ?: ""
        set(value) { prefs.edit().putString("weight", value).apply() }
    var age: String
        get() = prefs.getString("age", "") ?: ""
        set(value) { prefs.edit().putString("age", value).apply() }
    var waistCm: String
        get() = prefs.getString("waist", "") ?: ""
        set(value) { prefs.edit().putString("waist", value).apply() }
    var chestCm: String
        get() = prefs.getString("chest", "") ?: ""
        set(value) { prefs.edit().putString("chest", value).apply() }
    var armCm: String
        get() = prefs.getString("arm", "") ?: ""
        set(value) { prefs.edit().putString("arm", value).apply() }
    var thighCm: String
        get() = prefs.getString("thigh", "") ?: ""
        set(value) { prefs.edit().putString("thigh", value).apply() }
    var photoPath: String
        get() = prefs.getString("photo", "") ?: ""
        set(value) { prefs.edit().putString("photo", value).apply() }
    var measurementHistory: JSONArray
        get() = try { JSONArray(prefs.getString("measurement_history", "[]")) } catch (_: Exception) { JSONArray() }
        set(value) { prefs.edit().putString("measurement_history", value.toString()).apply() }
    var photoPaths: Set<String>
        get() = prefs.getStringSet("photo_paths", emptySet())?.toSet() ?: emptySet()
        set(value) { prefs.edit().putStringSet("photo_paths", value).apply() }
    fun addMeasurementSnapshot() {
        val snapshot = JSONObject()
            .put("date", java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()))
            .put("weightKg", weightKg).put("waistCm", waistCm).put("chestCm", chestCm)
            .put("armCm", armCm).put("thighCm", thighCm)
        val all = measurementHistory
        all.put(snapshot)
        measurementHistory = all
    }
    var baseline: String
        get() = prefs.getString("baseline", "Not assessed") ?: "Not assessed"
        set(value) { prefs.edit().putString("baseline", value).apply() }
    var lastWorkout: String
        get() = prefs.getString("last_workout", "No sessions yet") ?: "No sessions yet"
        set(value) { prefs.edit().putString("last_workout", value).apply() }
    var history: JSONArray
        get() = try { JSONArray(prefs.getString("history", "[]")) } catch (_: Exception) { JSONArray() }
        set(value) { prefs.edit().putString("history", value.toString()).apply() }
    var unlocked: Set<String>
        get() = prefs.getStringSet("unlocked", setOf("Rookie"))?.toSet() ?: setOf("Rookie")
        set(value) { prefs.edit().putStringSet("unlocked", value).apply() }

    fun recordSession(workout: Workout, completedIds: Set<String>, total: Int, date: String) {
        val done = completedIds.size
        val earned = if (done <= 0) 0 else 10 + (done * 5) + if (done == total) 20 else 0
        xp += earned
        completedSessions += 1
        lastWorkout = "${workout.name} · $date"
        val h = history
        h.put(JSONObject().put("workout", workout.id).put("name", workout.name).put("date", date).put("done", done).put("total", total).put("xp", earned).put("completedIds", JSONArray(completedIds.toList())))
        history = h
        val badges = unlocked.toMutableSet()
        if (completedSessions >= 1) badges.add("First Blood")
        if (completedSessions >= 3) badges.add("Consistency I")
        if (completedSessions >= 10) badges.add("Consistency II")
        if (xp >= 500) badges.add("Rising Hunter")
        unlocked = badges
    }

    fun successfulCompletions(exerciseId: String): Int {
        var count = 0
        val h = history
        for (i in (h.length() - 1 downTo 0)) {
            val session = h.optJSONObject(i) ?: continue
            val ids = session.optJSONArray("completedIds") ?: continue
            if ((0 until ids.length()).any { ids.optString(it) == exerciseId }) count++
        }
        return count
    }

    fun exportJson(): String {
        val root = JSONObject()
            .put("app", "THE SYSTEM")
            .put("version", 1)
            .put("name", displayName)
            .put("xp", xp)
            .put("completedSessions", completedSessions)
            .put("heightCm", heightCm)
            .put("weightKg", weightKg)
            .put("age", age)
            .put("waistCm", waistCm)
            .put("chestCm", chestCm)
            .put("armCm", armCm)
            .put("thighCm", thighCm)
            .put("lastWorkout", lastWorkout)
            .put("baseline", baseline)
            .put("measurementHistory", measurementHistory)
            .put("history", history)
            .put("unlocked", JSONArray(unlocked.toList()))
        return root.toString(2)
    }
}
