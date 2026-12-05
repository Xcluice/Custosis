package com.xcluice.custosis.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CountdownParts(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isReached: Boolean,
    val formattedDate: String
)

object CountdownFormatter {
    fun compute(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): CountdownParts {
        val diff = targetMillis - nowMillis
        val dateStr = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(targetMillis))
        if (diff <= 0L) {
            return CountdownParts(0, 0, 0, 0, true, dateStr)
        }
        val totalSeconds = diff / 1000L
        val days = totalSeconds / 86400L
        val hours = (totalSeconds % 86400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return CountdownParts(days, hours, minutes, seconds, false, dateStr)
    }
}
