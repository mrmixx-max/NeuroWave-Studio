package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

/**
 * NeuroWaveWidgetProvider — ein 1x1 Widget mit drei Schnellzugriff-Knöpfen
 * auf die drei zuletzt gespielten Sitzungen.
 *
 * RemoteViews kann nicht direkt adaptiv rendern; darum bauen wir das Layout
 * in onAppWidgetOptionsChanged neu, basierend auf minWidth/minHeight:
 *   - 1 Zelle  -> nur die erste Sitzung
 *   - 2 Zellen -> zwei Sitzungen
 *   - 3+       -> alle drei
 */
class NeuroWaveWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            val options = appWidgetManager.getAppWidgetOptions(widgetId)
            appWidgetManager.updateAppWidget(widgetId, buildRemoteViews(context, options))
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context, newOptions))
    }

    private fun buildRemoteViews(context: Context, options: android.os.Bundle): RemoteViews {
        val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
        val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
        val cellCount = cellCount(minWidth, minHeight)

        val views = RemoteViews(context.packageName, R.layout.widget_quick_sessions)
        views.removeAllViews(R.id.widget_sessions)

        val entries = WidgetStateStore.get(context).readEntries().take(cellCount)
        if (entries.isEmpty()) {
            val tv = RemoteViews(context.packageName, R.layout.widget_empty)
            tv.setTextViewText(R.id.widget_empty_text, context.getString(R.string.widget_empty))
            views.addView(R.id.widget_sessions, tv)
            return views
        }

        entries.forEach { (id, label) ->
            val row = RemoteViews(context.packageName, R.layout.widget_quick_session_button)
            row.setTextViewText(R.id.widget_session_button, label)
            val intent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_MAIN
                putExtra(WidgetStateStore.EXTRA_PROGRAM_ID, id)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(
                context, id.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            row.setOnClickPendingIntent(R.id.widget_session_button, pending)
            views.addView(R.id.widget_sessions, row)
        }
        return views
    }

    private fun cellCount(minWidth: Int, minHeight: Int): Int = when {
        minWidth >= 220 || minHeight >= 220 -> 3
        minWidth >= 140 || minHeight >= 140 -> 2
        else -> 1
    }
}