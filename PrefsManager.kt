package com.personal.focusguard.data

import android.content.Context
import android.content.SharedPreferences

data class StudySchedule(
    val id: String,
    val title: String,
    val timeRange: String,
    val enabled: Boolean
)

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("focus_guard_prefs", Context.MODE_PRIVATE)

    // Shorts & Reels Blocker toggles
    var blockYtShorts: Boolean
        get() = prefs.getBoolean("block_yt_shorts", true)
        set(value) = prefs.edit().putBoolean("block_yt_shorts", value).apply()

    var blockIgReels: Boolean
        get() = prefs.getBoolean("block_ig_reels", true)
        set(value) = prefs.edit().putBoolean("block_ig_reels", value).apply()

    var blockFbReels: Boolean
        get() = prefs.getBoolean("block_fb_reels", false)
        set(value) = prefs.edit().putBoolean("block_fb_reels", value).apply()

    var blockSnapSpotlight: Boolean
        get() = prefs.getBoolean("block_snap_spotlight", false)
        set(value) = prefs.edit().putBoolean("block_snap_spotlight", value).apply()

    // Strict Mode
    var strictModeEnabled: Boolean
        get() = prefs.getBoolean("strict_mode", false)
        set(value) = prefs.edit().putBoolean("strict_mode", value).apply()

    // App Limits (minutes per day, 0 = no limit)
    var igLimitMinutes: Int
        get() = prefs.getInt("limit_instagram", 60)
        set(value) = prefs.edit().putInt("limit_instagram", value).apply()

    var ytLimitMinutes: Int
        get() = prefs.getInt("limit_youtube", 60)
        set(value) = prefs.edit().putInt("limit_youtube", value).apply()

    // Focus Stats
    var dailyGoalMinutes: Int
        get() = prefs.getInt("daily_goal_minutes", 240) // 4 hours default
        set(value) = prefs.edit().putInt("daily_goal_minutes", value).apply()

    var todayFocusedMinutes: Int
        get() = prefs.getInt("today_focused_minutes", 0)
        set(value) = prefs.edit().putInt("today_focused_minutes", value).apply()

    var totalFocusedMinutes: Int
        get() = prefs.getInt("total_focused_minutes", 0)
        set(value) = prefs.edit().putInt("total_focused_minutes", value).apply()

    var currentStreak: Int
        get() = prefs.getInt("current_streak", 1)
        set(value) = prefs.edit().putInt("current_streak", value).apply()

    // Schedule toggles
    fun isScheduleEnabled(id: String, default: Boolean = false): Boolean =
        prefs.getBoolean("schedule_$id", default)

    fun setScheduleEnabled(id: String, enabled: Boolean) {
        prefs.edit().putBoolean("schedule_$id", enabled).apply()
    }

    fun getDefaultSchedules(): List<StudySchedule> = listOf(
        StudySchedule("morning", "Morning Study", "06:00 AM - 09:00 AM", isScheduleEnabled("morning", true)),
        StudySchedule("afternoon", "Afternoon Focus", "02:00 PM - 04:00 PM", isScheduleEnabled("afternoon", false)),
        StudySchedule("evening", "Evening Revision", "06:30 PM - 08:30 PM", isScheduleEnabled("evening", true)),
        StudySchedule("night", "Night Deep Work", "09:30 PM - 11:00 PM", isScheduleEnabled("night", false))
    )
}
