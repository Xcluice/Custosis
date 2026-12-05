package com.xcluice.custosis.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import com.xcluice.custosis.MainActivity
import com.xcluice.custosis.R
import com.xcluice.custosis.data.CountdownFormatter
import com.xcluice.custosis.data.CustosisPrefs
import com.xcluice.custosis.service.CountdownTickerService

class CountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
        CountdownTickerService.syncState(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        CountdownTickerService.syncState(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        CountdownTickerService.stop(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action == ACTION_REFRESH ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            updateAll(context)
            CountdownTickerService.syncState(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.xcluice.custosis.ACTION_REFRESH_WIDGETS"

        fun hasActiveWidgets(context: Context): Boolean {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, CountdownWidgetProvider::class.java))
            return ids.isNotEmpty()
        }

        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, CountdownWidgetProvider::class.java))
            if (ids.isEmpty()) return
            for (id in ids) {
                updateWidget(context, mgr, id)
            }
        }

        fun updateWidget(context: Context, mgr: AppWidgetManager, appWidgetId: Int) {
            val cfg = CustosisPrefs.getCountdown(context)
            val parts = CountdownFormatter.compute(cfg.targetMillis)
            val views = RemoteViews(context.packageName, R.layout.widget_countdown)

            val alphaInt = ((cfg.bgOpacity.coerceIn(0, 100) / 100f) * 255f).toInt()
            views.setInt(R.id.widget_bg_image, "setImageAlpha", alphaInt)

            val accentColor = if (cfg.accentChampagne) Color.parseColor("#D4B483") else Color.parseColor("#E4E4E7")
            views.setTextColor(R.id.tv_widget_headline, accentColor)

            if (cfg.headline.isBlank()) {
                views.setViewVisibility(R.id.tv_widget_headline, View.GONE)
            } else {
                views.setViewVisibility(R.id.tv_widget_headline, View.VISIBLE)
                views.setTextViewText(R.id.tv_widget_headline, cfg.headline.trim())
            }

            if (parts.isReached) {
                views.setTextViewText(R.id.tv_widget_days, "0")
                views.setTextViewText(
                    R.id.tv_widget_subtitle,
                    if (cfg.eventName.isNotBlank()) "${cfg.eventName.trim()} IS HERE" else "EVENT REACHED"
                )
            } else {
                views.setTextViewText(R.id.tv_widget_days, parts.days.toString())
                val eventLabel = cfg.eventName.trim().ifEmpty { "EVENT" }
                views.setTextViewText(R.id.tv_widget_subtitle, "DAYS LEFT UNTIL $eventLabel")
            }

            views.setTextViewText(R.id.tv_widget_hours, String.format("%02d", parts.hours))
            views.setTextViewText(R.id.tv_widget_minutes, String.format("%02d", parts.minutes))
            views.setTextViewText(R.id.tv_widget_seconds, String.format("%02d", parts.seconds))
            views.setViewVisibility(
                R.id.box_seconds,
                if (cfg.liveSeconds) View.VISIBLE else View.GONE
            )

            val dateTag = if (cfg.eventName.isNotBlank()) {
                "${parts.formattedDate} · ${cfg.eventName.trim()}"
            } else {
                parts.formattedDate
            }
            views.setTextViewText(R.id.tv_widget_date_tag, dateTag)

            if (cfg.quote.isBlank()) {
                views.setViewVisibility(R.id.tv_widget_quote, View.GONE)
            } else {
                views.setViewVisibility(R.id.tv_widget_quote, View.VISIBLE)
                views.setTextViewText(R.id.tv_widget_quote, cfg.quote.trim())
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                putExtra("open_tab", "countdown")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                101,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_countdown_root, pi)

            mgr.updateAppWidget(appWidgetId, views)
        }
    }
}
