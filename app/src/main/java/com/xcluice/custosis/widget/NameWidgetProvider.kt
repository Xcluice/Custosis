package com.xcluice.custosis.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import com.xcluice.custosis.MainActivity
import com.xcluice.custosis.R
import com.xcluice.custosis.data.CustosisPrefs

class NameWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action == CountdownWidgetProvider.ACTION_REFRESH ||
            action == Intent.ACTION_BOOT_COMPLETED
        ) {
            updateAll(context)
        }
    }

    companion object {
        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, NameWidgetProvider::class.java))
            if (ids.isEmpty()) return
            for (id in ids) {
                updateWidget(context, mgr, id)
            }
        }

        fun updateWidget(context: Context, mgr: AppWidgetManager, appWidgetId: Int) {
            val cfg = CustosisPrefs.getName(context)
            val layoutId = when (cfg.fontStyle) {
                "serif" -> R.layout.widget_name_serif
                "mono" -> R.layout.widget_name_mono
                "light" -> R.layout.widget_name_light
                else -> R.layout.widget_name_sans
            }
            val views = RemoteViews(context.packageName, layoutId)

            val alphaInt = ((cfg.bgOpacity.coerceIn(0, 100) / 100f) * 255f).toInt()
            views.setInt(R.id.widget_name_bg, "setImageAlpha", alphaInt)

            views.setTextViewText(R.id.tv_widget_name, cfg.name.ifBlank { "Custosis" })
            views.setTextViewTextSize(
                R.id.tv_widget_name,
                TypedValue.COMPLEX_UNIT_SP,
                cfg.fontSizeSp.toFloat()
            )

            val gravity = when (cfg.alignment) {
                "left" -> Gravity.START or Gravity.CENTER_VERTICAL
                "right" -> Gravity.END or Gravity.CENTER_VERTICAL
                else -> Gravity.CENTER
            }
            views.setInt(R.id.tv_widget_name, "setGravity", gravity)
            views.setInt(R.id.tv_widget_name_sub, "setGravity", gravity)

            if (cfg.subtitle.isBlank()) {
                views.setViewVisibility(R.id.tv_widget_name_sub, View.GONE)
            } else {
                views.setViewVisibility(R.id.tv_widget_name_sub, View.VISIBLE)
                views.setTextViewText(R.id.tv_widget_name_sub, cfg.subtitle.trim())
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                putExtra("open_tab", "name")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                102,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_name_root, pi)

            mgr.updateAppWidget(appWidgetId, views)
        }
    }
}
