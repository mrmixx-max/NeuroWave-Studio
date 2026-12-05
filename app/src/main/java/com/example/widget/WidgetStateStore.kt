package com.example.widget

import android.content.Context
import android.content.SharedPreferences
import com.example.model.Lang

/**
 * WidgetStateStore — synchrones SharedPreferences-Gedächtnis für das Home-Screen-Widget.
 *
 * Der AppWidgetProvider läuft auf dem Main-Thread, DataStore ist asynchron. Darum schreibt
 * der ViewModel die zuletzt gestarteten Sitzungen (ID und Name in beiden Sprachen) sowie die
 * aktuelle App-Sprache hier hinein; der Provider liest synchron.
 */
class WidgetStateStore private constructor(appContext: Context) {

    private val appContextRef: Context = appContext

    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Eine gespielte Sitzung mit Namen in beiden Sprachen. */
    data class Entry(val id: String, val nameDe: String, val nameEn: String) {
        fun nameFor(languageTag: String): String = if (languageTag == LANG_EN) nameEn else nameDe
    }

    /** Fügt eine Sitzung an die Spitze; behält höchstens [MAX_ENTRIES]. */
    fun recordSession(id: String, nameDe: String, nameEn: String) {
        val entries = readEntries().toMutableList()
        entries.removeAll { it.id == id }
        entries.add(0, Entry(id, nameDe, nameEn.ifBlank { nameDe }))
        while (entries.size > MAX_ENTRIES) entries.removeAt(entries.size - 1)
        prefs.edit()
            .putString(KEY_IDS, entries.joinToString(SEP) { it.id })
            .putString(KEY_NAMES_DE, entries.joinToString(SEP) { it.nameDe })
            .putString(KEY_NAMES_EN, entries.joinToString(SEP) { it.nameEn })
            .apply()
        refreshWidgets(appContextRef)
    }

    /** Gespeicherte Sitzungen, neueste zuerst. */
    fun readEntries(): List<Entry> {
        val ids = prefs.getString(KEY_IDS, null).orEmpty()
        if (ids.isEmpty()) return emptyList()
        val namesDe = prefs.getString(KEY_NAMES_DE, null).orEmpty().split(SEP)
        val namesEn = prefs.getString(KEY_NAMES_EN, null).orEmpty().split(SEP)
        return ids.split(SEP).mapIndexed { i, id ->
            val de = namesDe.getOrNull(i)?.takeIf { it.isNotEmpty() } ?: id
            Entry(id, de, namesEn.getOrNull(i)?.takeIf { it.isNotEmpty() } ?: de)
        }
    }

    /** Sprachcode der App: "de" oder "en". */
    fun languageTag(): String = prefs.getString(KEY_LANG, LANG_DE) ?: LANG_DE

    /** Übernimmt die App-Sprache. Neu gezeichnet wird nur, wenn sich der Wert ändert. */
    fun setLanguage(lang: Lang) {
        val tag = lang.code.lowercase()
        if (languageTag() == tag) return
        prefs.edit().putString(KEY_LANG, tag).apply()
        refreshWidgets(appContextRef)
    }

    fun clear() = prefs.edit().clear().apply()

    companion object {
        private const val PREFS_NAME = "neuro_wave_widget_state"
        // Eigene Schlüssel für das zweisprachige Format; das alte Format von 1.0.11 wird nicht gelesen.
        private const val KEY_IDS = "recent_ids_v2"
        private const val KEY_NAMES_DE = "recent_names_de_v2"
        private const val KEY_NAMES_EN = "recent_names_en_v2"
        private const val KEY_LANG = "lang"
        private const val LANG_DE = "de"
        private const val LANG_EN = "en"
        /** Unit Separator: kommt in Programmnamen nicht vor. */
        private const val SEP = "\u001F"
        const val MAX_ENTRIES = 6

        /** Intent-Extra, mit dem das Widget eine Sitzung direkt startet. */
        const val EXTRA_PROGRAM_ID = "com.example.EXTRA_PROGRAM_ID"

        @Volatile private var instance: WidgetStateStore? = null

        fun get(context: Context): WidgetStateStore =
            instance ?: synchronized(this) {
                instance ?: WidgetStateStore(context.applicationContext).also { instance = it }
            }

        /** Alle Widget-Instanzen neu zeichnen. */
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
