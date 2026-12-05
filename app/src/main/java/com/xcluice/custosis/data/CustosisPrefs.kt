package com.xcluice.custosis.data

import android.content.Context
import java.util.Calendar

data class CountdownConfig(
    val eventName: String,
    val headline: String,
    val targetMillis: Long,
    val quote: String,
    val bgOpacity: Int,
    val liveSeconds: Boolean,
    val accentChampagne: Boolean
)

data class NameConfig(
    val name: String,
    val subtitle: String,
    val fontStyle: String,
    val alignment: String,
    val fontSizeSp: Int,
    val bgOpacity: Int
)

object CustosisPrefs {
    private const val PREF_NAME = "custosis_prefs"

    private const val KEY_EVENT_NAME = "event_name"
    private const val KEY_HEADLINE = "headline"
    private const val KEY_TARGET_MILLIS = "target_millis"
    private const val KEY_QUOTE = "quote"
    private const val KEY_CD_OPACITY = "cd_opacity"
    private const val KEY_LIVE_SECONDS = "live_seconds"
    private const val KEY_ACCENT_CHAMPAGNE = "accent_champagne"

    private const val KEY_CUSTOM_NAME = "custom_name"
    private const val KEY_CUSTOM_SUB = "custom_sub"
    private const val KEY_NAME_FONT = "name_font"
    private const val KEY_NAME_ALIGN = "name_align"
    private const val KEY_NAME_SIZE = "name_size"
    private const val KEY_NAME_OPACITY = "name_opacity"

    private fun defaultTargetMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(2028, Calendar.MAY, 7, 14, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getCountdown(context: Context): CountdownConfig {
        val p = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return CountdownConfig(
            eventName = p.getString(KEY_EVENT_NAME, "NEET 2028") ?: "NEET 2028",
            headline = p.getString(KEY_HEADLINE, "YOUR AIIMS DELHI DREAM STARTS HERE")
                ?: "YOUR AIIMS DELHI DREAM STARTS HERE",
            targetMillis = p.getLong(KEY_TARGET_MILLIS, defaultTargetMillis()),
            quote = p.getString(KEY_QUOTE, "One day closer. One step stronger.") ?: "",
            bgOpacity = p.getInt(KEY_CD_OPACITY, 92),
            liveSeconds = p.getBoolean(KEY_LIVE_SECONDS, true),
            accentChampagne = p.getBoolean(KEY_ACCENT_CHAMPAGNE, true)
        )
    }

    fun saveCountdown(context: Context, cfg: CountdownConfig) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_EVENT_NAME, cfg.eventName)
            .putString(KEY_HEADLINE, cfg.headline)
            .putLong(KEY_TARGET_MILLIS, cfg.targetMillis)
            .putString(KEY_QUOTE, cfg.quote)
            .putInt(KEY_CD_OPACITY, cfg.bgOpacity.coerceIn(0, 100))
            .putBoolean(KEY_LIVE_SECONDS, cfg.liveSeconds)
            .putBoolean(KEY_ACCENT_CHAMPAGNE, cfg.accentChampagne)
            .apply()
    }

    fun getName(context: Context): NameConfig {
        val p = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return NameConfig(
            name = p.getString(KEY_CUSTOM_NAME, "Momin") ?: "Momin",
            subtitle = p.getString(KEY_CUSTOM_SUB, "STAY FOCUSED") ?: "",
            fontStyle = p.getString(KEY_NAME_FONT, "sans") ?: "sans",
            alignment = p.getString(KEY_NAME_ALIGN, "center") ?: "center",
            fontSizeSp = p.getInt(KEY_NAME_SIZE, 28),
            bgOpacity = p.getInt(KEY_NAME_OPACITY, 0)
        )
    }

    fun saveName(context: Context, cfg: NameConfig) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_CUSTOM_NAME, cfg.name)
            .putString(KEY_CUSTOM_SUB, cfg.subtitle)
            .putString(KEY_NAME_FONT, cfg.fontStyle)
            .putString(KEY_NAME_ALIGN, cfg.alignment)
            .putInt(KEY_NAME_SIZE, cfg.fontSizeSp.coerceIn(14, 44))
            .putInt(KEY_NAME_OPACITY, cfg.bgOpacity.coerceIn(0, 100))
            .apply()
    }
}
