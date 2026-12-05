package com.example.widget

/**
 * Reine Layout-Mathematik des Widgets, ohne Android-Abhängigkeiten und damit testbar.
 *
 * Android misst Widgets in Zellen: eine Zelle ist rund 70 dp breit, ein Widget mit n Zellen
 * misst ungefähr 70·n − 30 dp.
 */
object WidgetLayoutMath {

    /** Mehr Sitzungen als drei passen auf keinen sinnvollen Homescreen-Ausschnitt. */
    const val MAX_SESSIONS = 3

    /** Zellen für eine Ausdehnung in dp; mindestens 1, höchstens [MAX_SESSIONS]. */
    fun cellsFor(dp: Int): Int = ((dp + 30) / 70).coerceIn(1, MAX_SESSIONS)

    /**
     * Breites Layout (Knöpfe nebeneinander), wenn die Breite mindestens der Höhe entspricht.
     * Sonst stehen die Knöpfe untereinander.
     */
    fun isWide(minWidthDp: Int, minHeightDp: Int): Boolean = minWidthDp >= minHeightDp

    /** Sichtbare Sitzungen: Zellen entlang der Richtung, in der die Knöpfe liegen. */
    fun slotsFor(minWidthDp: Int, minHeightDp: Int): Int =
        if (isWide(minWidthDp, minHeightDp)) cellsFor(minWidthDp) else cellsFor(minHeightDp)
}
