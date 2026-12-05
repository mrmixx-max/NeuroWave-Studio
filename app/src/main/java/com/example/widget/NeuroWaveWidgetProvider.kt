package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import java.util.Locale

/**
 * NeuroWaveWidgetProvider — Schnellzugriff auf die zuletzt gespielten Sitzungen.
 *
 * Die Knopfzahl folgt der Widget-Größe (siehe [WidgetLayoutMath]):
 *   - breit (Breite ≥ Höhe): Knöpfe nebeneinander, 1×1 eine, 2×1 zwei, 3×1 drei Sitzungen
 *   - hoch: Knöpfe untereinander, 1×2 zwei, 1×3 drei Sitzungen
 * Beschriftung und Leertext folgen der Sprache der App, nicht der Systemsprache.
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
        newOptions: Bundle
    ) {
        appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context, newOptions))
    }

    private fun buildRemoteViews(context: Context, options: Bundle): RemoteViews {
        val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
        val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
        val wide = WidgetLayoutMath.isWide(minWidth, minHeight)
        val slots = WidgetLayoutMath.slotsFor(minWidth, minHeight)

        val store = WidgetStateStore.get(context)
        val lang = store.languageTag()
        val localized = localizedContext(context, lang)

        val container = if (wide) R.layout.widget_quick_sessions_row else R.layout.widget_quick_sessions
        val views = RemoteViews(context.packageName, container)
        views.removeAllViews(R.id.widget_sessions)

        val entries = store.readEntries().take(slots)
        if (entries.isEmpty()) {
            val empty = RemoteViews(context.packageName, R.layout.widget_empty)
            empty.setTextViewText(R.id.widget_empty_text, localized.getString(R.string.widget_empty))
            views.addView(R.id.widget_sessions, empty)
            return views
        }

        val buttonLayout =
            if (wide) R.layout.widget_session_button_row else R.layout.widget_quick_session_button
        entries.forEach { entry ->
            val button = RemoteViews(context.packageName, buttonLayout)
            button.setTextViewText(R.id.widget_session_button, entry.nameFor(lang))
            val intent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_MAIN
                putExtra(WidgetStateStore.EXTRA_PROGRAM_ID, entry.id)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(
                context, entry.id.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            button.setOnClickPendingIntent(R.id.widget_session_button, pending)
            views.addView(R.id.widget_sessions, button)
        }
        return views
    }

    /** Kontext in der Sprache der App, damit Widget-Texte und App übereinstimmen. */
    private fun localizedContext(context: Context, languageTag: String): Context {
        val config = Configuration(context.resources.configuration)
        config.setLocale(Locale.forLanguageTag(languageTag))
        return context.createConfigurationContext(config)
    }
}
