package com.nororoutine.batu.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

val DAY_INT_TO_STRING = mapOf(
    1 to "Pzt",
    2 to "Sal",
    3 to "Çar",
    4 to "Per",
    5 to "Cum",
    6 to "Cmt",
    7 to "Paz"
)

val DAY_STRING_TO_INT = mapOf(
    "Pzt" to 1,
    "Sal" to 2,
    "Çar" to 3,
    "Per" to 4,
    "Cum" to 5,
    "Cmt" to 6,
    "Paz" to 7
)

@IgnoreExtraProperties
data class Routine(
    val id: String = "",
    val name: String = "",
    val category: String = "Zihin",
    val imageId: String = "meditasyon_calm",
    val startTime: String = "08:00",
    val endTime: String? = null,
    val isSingleTime: Boolean = true,
    val days: List<String> = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"),
    val notificationEnabled: Boolean = true,
    val createdAt: Timestamp? = null,
    val orderIndex: Int = 0,
    val subtasks: List<String> = emptyList(),
    /**
     * New weekly schedule format: day number (1..7) -> "HH:mm" or "HH:mm|HH:mm".
     * An empty map means this is a legacy routine and its old days/time fields are used.
     */
    val weeklySchedules: Map<String, String> = emptyMap()
) {
    // Computed properties for Compose UI compatibility
    val illustrationId: String get() = imageId.ifEmpty { "meditasyon_calm" }
    val isRange: Boolean get() = !isSingleTime
    private fun scheduleParts(day: Int): Pair<String, String?>? {
        val encoded = weeklySchedules[day.toString()] ?: return null
        val parts = encoded.split("|", limit = 2)
        return (parts.firstOrNull()?.takeIf { it.isNotBlank() } ?: "08:00") to parts.getOrNull(1)?.takeIf { it.isNotBlank() }
    }

    val time: String
        get() = if (isSingleTime || endTime.isNullOrBlank()) startTime else "$startTime – $endTime"

    val daysIntSet: Set<Int>
        get() = if (weeklySchedules.isNotEmpty()) {
            weeklySchedules.keys.mapNotNull { it.toIntOrNull()?.takeIf { day -> day in 1..7 } }.toSet()
        } else {
            days.mapNotNull { DAY_STRING_TO_INT[it] }.toSet()
        }

    fun forDay(day: Int): Routine {
        val scheduled = scheduleParts(day) ?: return this
        val dayStart = scheduled.first
        val dayEnd = scheduled.second
        return copy(
            startTime = dayStart,
            endTime = dayEnd,
            isSingleTime = dayEnd == null,
            days = listOfNotNull(DAY_INT_TO_STRING[day])
        )
    }

    fun scheduleValue(day: Int): String? = weeklySchedules[day.toString()]

    fun withSchedule(day: Int, start: String, end: String?): Routine {
        val updated = if (weeklySchedules.isNotEmpty()) {
            weeklySchedules.toMutableMap()
        } else {
            days.mapNotNull { DAY_STRING_TO_INT[it] }.associate { it.toString() to timeEncoding() }.toMutableMap()
        }
        updated[day.toString()] = if (end.isNullOrBlank()) start else "$start|$end"
        return copy(
            weeklySchedules = updated,
            days = updated.keys.mapNotNull { key -> key.toIntOrNull()?.let { DAY_INT_TO_STRING[it] } },
            startTime = start,
            endTime = end,
            isSingleTime = end.isNullOrBlank()
        )
    }

    fun withoutSchedule(day: Int): Routine {
        val updated = if (weeklySchedules.isNotEmpty()) {
            weeklySchedules.toMutableMap()
        } else {
            days.mapNotNull { DAY_STRING_TO_INT[it] }.associate { it.toString() to timeEncoding() }.toMutableMap()
        }.apply { remove(day.toString()) }
        return copy(
            weeklySchedules = updated,
            days = updated.keys.mapNotNull { key -> key.toIntOrNull()?.let { DAY_INT_TO_STRING[it] } }
        )
    }

    private fun timeEncoding(): String = if (isRange && !endTime.isNullOrBlank()) "$startTime|$endTime" else startTime
    val timeToMinutes: Int
        get() {
            val clean = (if (startTime.isNotBlank()) startTime else time).trim()
            return try {
                val firstTime = clean.split("–", "-", " ").first().trim()
                val parts = firstTime.split(":")
                val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
                val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
                h * 60 + m
            } catch (e: Exception) {
                0
            }
        }
    val durationMinutes: Int
        get() {
            if (!isRange || endTime.isNullOrBlank()) return 0
            return try {
                val startParts = startTime.split(":")
                val endParts = endTime.split(":")
                val sM = (startParts.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (startParts.getOrNull(1)?.toIntOrNull() ?: 0)
                val eM = (endParts.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (endParts.getOrNull(1)?.toIntOrNull() ?: 0)
                (eM - sM).coerceAtLeast(0)
            } catch (e: Exception) {
                0
            }
        }
}

enum class RoutineStatus {
    UPCOMING,
    ACTIVE,
    DONE,
    EMPTY,
    MISSED
}

@IgnoreExtraProperties
data class RoutineLog(
    val id: String = "",
    val routineId: String = "",
    val date: String = "", // yyyy-MM-dd
    val status: String = "done", // done / missed / skipped
    val note: String = "",
    val completedAt: Timestamp? = null,
    val completedSubtasks: List<String> = emptyList(),
    val focusDurationSeconds: Int = 0,
    val focusSessionNotes: List<String> = emptyList()
) {
    // Computed UI helper properties
    val dateString: String get() = date
    val isDone: Boolean get() = status == "done"
    val updatedAt: Long get() = completedAt?.toDate()?.time ?: System.currentTimeMillis()
}

@IgnoreExtraProperties
data class CategoryItem(
    val id: String = "",
    val name: String = "",
    val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class SettingsData(
    val notificationsEnabled: Boolean = true,
    val reminderMinutes: Int = 5,
    val theme: String = "dark",
    val lastSync: Timestamp? = null
)

@IgnoreExtraProperties
data class UserStats(
    val todayCompleted: Int = 0,
    val todayTotal: Int = 0,
    val todayPercent: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val weeklyCompleted: Int = 0,
    val weeklyTotal: Int = 0,
    val weeklyPercent: Int = 0,
    val monthlyCompleted: Int = 0,
    val monthlyTotal: Int = 0,
    val monthlyPercent: Int = 0,
    val yearlyCompleted: Int = 0,
    val yearlyTotal: Int = 0,
    val yearlyPercent: Int = 0,
    val lastUpdated: Timestamp? = null
)
