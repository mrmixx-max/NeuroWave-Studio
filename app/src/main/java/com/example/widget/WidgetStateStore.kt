package com.example.widget

import android.content.Context
import android.content.SharedPreferences

/**
 * WidgetStateStore — ein leichtes, synchrones SharedPreferences-Gedaechtnis
 * fuer die sechs zuletzt gespielten Sitzungen.
 *
 * Der AppWidgetProvider laeuft auf dem Main-Thread; DataStore ist asynchron.
 * Darum schreibt der ViewModel die zuletzt gespielten IDs zusaetzlich hier
 * hinein, und der Widget-Provider liest sie synchron.
 */
class WidgetStateStore private constructor(appContext: Context) {

    private val appContextRef: Context = appContext

    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Fuegt eine Sitzung an die Spitze; behaelt hoechstens [MAX_ENTRIES]. */
    fun recordSession(id: String, label: String) {
        val entries = readEntries().toMutableList()
        entries.removeAll { it.first == id }
        entries.add(0, id to label)
        while (entries.size > MAX_ENTRIES) entries.removeAt(entries.size - 1)
        prefs.edit()
            .putString(KEY_IDS, entries.joinToString(SEP) { it.first })
            .putString(KEY_LABELS, entries.joinToString(SEP) { it.second })
            .apply()
        refreshWidgets(appContextRef)
    }

    fun readEntries(): List<Pair<String, String>> {
        val ids = prefs.getString(KEY_IDS, "") ?: ""
        val labels = prefs.getString(KEY_LABELS, "") ?: ""
        if (ids.isBlank()) return emptyList()
        val idList = ids.split(SEP)
        val labelList = labels.split(SEP)
        return idList.mapIndexed { i, id -> id to (labelList.getOrNull(i) ?: id) }
    }

    fun clear() = prefs.edit().clear().apply()

    companion object {
        private const val PREFS_NAME = "neuro_wave_widget_state"
        private const val KEY_IDS = "recent_ids"
        private const val KEY_LABELS = "recent_labels"
        private const val SEP = "|"
        const val MAX_ENTRIES = 6

        /** Intent-Extra, mit dem das Widget eine Sitzung direkt startet. */
        const val EXTRA_PROGRAM_ID = "com.example.EXTRA_PROGRAM_ID"

        @Volatile private var instance: WidgetStateStore? = null

        fun get(context: Context): WidgetStateStore =
            instance ?: synchronized(this) {
                instance ?: WidgetStateStore(context.applicationContext).also { instance = it }
            }

        /** Alle Widget-Instanzen neu zeichnen, nachdem sich die Liste aenderte. */
        fun refreshWidgets(context: Context) {
            val mgr = android.appwidget.AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(
                android.content.ComponentName(context, NeuroWaveWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            val intent = android.content.Intent(context, NeuroWaveWidgetProvider::class.java)
                .apply { action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE }
                .putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            context.sendBroadcast(intent)
        }
    }
}