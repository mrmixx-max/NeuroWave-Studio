package com.example.model

/**
 * Sprache der Oberfläche und der Inhalte.
 *
 * Deutsch ist die Ausgangssprache, Englisch vollständig übersetzt. Die Wahl
 * liegt in den Einstellungen (DataStore) und überlebt den Neustart.
 *
 * Inhaltsdaten (Programme, Packs, Klangwelten, Methoden) tragen ihre beiden
 * Fassungen direkt im Datenmodell; Oberflächentexte kommen aus [com.example.model.Strings].
 */
enum class Lang(val code: String, val displayName: String) {
    DE("DE", "Deutsch"),
    EN("EN", "English");

    companion object {
        /** Alle Sprachen in Anzeigereihenfolge. */
        val ALL: List<Lang> = listOf(DE, EN)

        /** Wandelt einen gespeicherten Code um; fällt auf Deutsch zurück. */
        fun fromCode(code: String?): Lang =
            ALL.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DE
    }

    /** Die jeweils andere Sprache — für den Umschalter. */
    fun other(): Lang = if (this == DE) EN else DE

    val isEnglish: Boolean get() = this == EN
}
