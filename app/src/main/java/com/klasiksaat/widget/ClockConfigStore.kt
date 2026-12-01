package com.klasiksaat.widget

import android.content.Context
import android.graphics.Color

enum class DialStyle { SWISS, ROMAN, BAUHAUS, BATON }

data class ClockPrefs(
    val dialStyle: DialStyle = DialStyle.SWISS,
    val bgAlphaPercent: Int = 0,
    val bgTintColor: Int = Color.parseColor("#000F172A"),
    val bezelWidthDp: Float = 1.5f,
    val bezelAlphaPercent: Int = 50,
    val markerColor: Int = Color.parseColor("#FFFFFFFF"),
    val cardinalColor: Int = Color.parseColor("#FF3B82F6"),
    val handColor: Int = Color.parseColor("#FFFFFFFF"),
    val secondHandColor: Int = Color.parseColor("#FFDC2626"),
    val secondHandWidthDp: Float = 2.5f,
    val smoothSweep: Boolean = true,
    val showNumbers: Boolean = true,
    val showDate: Boolean = true,
    val textShadow: Boolean = true,
    val unlockEnabled: Boolean = true,
    val unlockMethod: String = "clock_pattern",
    val patternHour: Int = 1,
    val patternMinute: Int = 25,
    val secretStartHour: Int = 10,
    val secretEndHour: Int = 11
)

object ClockConfigStore {
    private const val PREFS_NAME = "klasik_saat_prefs"

    fun load(context: Context): ClockPrefs {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val styleName = sp.getString("dial_style", "SWISS") ?: "SWISS"
        return ClockPrefs(
            dialStyle = runCatching { DialStyle.valueOf(styleName) }.getOrDefault(DialStyle.SWISS),
            bgAlphaPercent = sp.getInt("bg_alpha", 0),
            bezelWidthDp = sp.getFloat("bezel_width", 1.5f),
            bezelAlphaPercent = sp.getInt("bezel_alpha", 50),
            smoothSweep = sp.getBoolean("smooth_sweep", true),
            showNumbers = sp.getBoolean("show_numbers", true),
            showDate = sp.getBoolean("show_date", true),
            textShadow = sp.getBoolean("text_shadow", true),
            unlockEnabled = sp.getBoolean("unlock_enabled", true),
            unlockMethod = sp.getString("unlock_method", "clock_pattern") ?: "clock_pattern",
            patternHour = sp.getInt("pattern_hour", 1),
            patternMinute = sp.getInt("pattern_minute", 25),
            secretStartHour = sp.getInt("secret_start_hour", 10),
            secretEndHour = sp.getInt("secret_end_hour", 11)
        )
    }

    fun save(context: Context, prefs: ClockPrefs) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().apply {
            putString("dial_style", prefs.dialStyle.name)
            putInt("bg_alpha", prefs.bgAlphaPercent)
            putFloat("bezel_width", prefs.bezelWidthDp)
            putInt("bezel_alpha", prefs.bezelAlphaPercent)
            putBoolean("smooth_sweep", prefs.smoothSweep)
            putBoolean("show_numbers", prefs.showNumbers)
            putBoolean("show_date", prefs.showDate)
            putBoolean("text_shadow", prefs.textShadow)
            putBoolean("unlock_enabled", prefs.unlockEnabled)
            putString("unlock_method", prefs.unlockMethod)
            putInt("pattern_hour", prefs.patternHour)
            putInt("pattern_minute", prefs.patternMinute)
            putInt("secret_start_hour", prefs.secretStartHour)
            putInt("secret_end_hour", prefs.secretEndHour)
            apply()
        }
    }
}
