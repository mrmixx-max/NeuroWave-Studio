package com.example

import com.example.model.Lang
import com.example.model.Strings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Wacht darüber, dass die Text-Tabelle vollständig und wirklich zweisprachig ist.
 *
 * Geprüft wird über Reflexion: Jedes Textfeld wird automatisch erfasst, auch
 * die, die es zum Zeitpunkt dieses Tests noch gar nicht gab. Wer ein Feld
 * hinzufügt und die englische Fassung vergisst, bekommt hier einen roten Test —
 * das ist der Sinn der Sache.
 */
class StringsCompletenessTest {

    /**
     * Felder, die in beiden Sprachen gleich lauten **dürfen**. Enthält nur
     * Wörter, die im Englischen identisch sind; alles andere muss sich
     * unterscheiden, sonst wurde es nicht übersetzt.
     */
    private val gleichErlaubt = setOf(
        // Navigation und Bereiche — im Englischen identisch
        "navStudio", "navMixer", "navPresets", "navEditor", "navTimer",
        "studioTimerLabel", "statusPhase",

        // Fachbegriffe, die im Englischen gleich lauten
        "mixerEqualPower", "mixerMaster", "ambientLabel", "packAmbient",
        "packsKicker", "packsTitleSuffix", "unitHz",
        "scopeLive", "scopeHold", "scopeLiveShort",

        // Eigenname der Frequenz-Datenbank
        "tabLunarSight", "tabPacks",

        // Absichtlich zweisprachig: der Umschalter erklaert sich selbst
        "languageSwitchDescription"
    )

    private fun textFelder(): List<java.lang.reflect.Field> =
        Strings.DE.javaClass.declaredFields
            .filter {
                it.type == String::class.java &&
                    !it.name.startsWith("$") &&
                    it.name != "isEnglish"
            }
            .onEach { it.isAccessible = true }

    private fun wert(f: java.lang.reflect.Field, s: Strings): String =
        (f.get(s) as String).trim()

    @Test
    fun `die Tabelle hat ordentlich viele Texte`() {
        val n = textFelder().size
        // Die Oberfläche umfasst vier Bereiche plus Rahmen und Einheiten.
        // Bei zu wenigen Feldern wurde offensichtlich etwas vergessen.
        assertTrue("Nur $n Textfelder - zu wenig für vier Bereiche", n >= 150)
    }

    @Test
    fun `kein Text ist leer`() {
        val leer = textFelder().filter { wert(it, Strings.DE).isEmpty() || wert(it, Strings.EN).isEmpty() }
        assertTrue("Leere Felder: ${leer.map { it.name }}", leer.isEmpty())
    }

    @Test
    fun `alle Texte sind wirklich uebersetzt`() {
        val unuebersetzt = textFelder()
            .filter { it.name !in gleichErlaubt }
            .filter { wert(it, Strings.DE) == wert(it, Strings.EN) }
            .map { it.name }
        assertTrue(
            "Feld(er) in DE und EN identisch - übersetzt? $unuebersetzt",
            unuebersetzt.isEmpty()
        )
    }

    @Test
    fun `die Auswahlfunktion liefert die richtige Fassung`() {
        assertEquals(Strings.DE, Strings.of(Lang.DE))
        assertEquals(Strings.EN, Strings.of(Lang.EN))
    }

    @Test
    fun `das Sprachflag stimmt mit der Fassung ueberein`() {
        assertTrue(!Strings.DE.isEnglish)
        assertTrue(Strings.EN.isEnglish)
    }

    @Test
    fun `deutsche Texte enthalten keine englischen Platzhalter`() {
        // Stichproben aus jedem Bereich
        assertEquals("Gehirnwellen-Studio", Strings.DE.appSubtitle)
        assertEquals("PRESET-BIBLIOTHEK", Strings.DE.libraryKicker)
        assertEquals("KLANGFARBE / WELLENFORM", Strings.DE.studioWaveSection)
        assertEquals("AUDIO-MISCHKONSOLE", Strings.DE.mixerKicker)
        assertEquals("Ozeanbrandung", Strings.DE.oceanName)
        assertEquals("PROGRAMM-STUDIO", Strings.DE.editorKicker)
        assertEquals("MEDITATIONS-TIMER", Strings.DE.timerKicker)
    }

    @Test
    fun `englische Texte sind englisch`() {
        assertEquals("Brainwave Studio", Strings.EN.appSubtitle)
        assertEquals("PRESET LIBRARY", Strings.EN.libraryKicker)
        assertEquals("TONE / WAVEFORM", Strings.EN.studioWaveSection)
        assertEquals("AUDIO MIXING CONSOLE", Strings.EN.mixerKicker)
        assertEquals("Ocean surf", Strings.EN.oceanName)
        assertEquals("PROGRAM STUDIO", Strings.EN.editorKicker)
        assertEquals("MEDITATION TIMER", Strings.EN.timerKicker)
    }

    @Test
    fun `Saetze mit Zahlen werden in beiden Sprachen gebildet`() {
        assertEquals("38 kuratierte Mehrphasen-Presets — 9 Kategorien", Strings.DE.packsHeader(38, 9))
        assertEquals("38 curated multi-phase presets — 9 categories", Strings.EN.packsHeader(38, 9))

        assertEquals("4 Phasen · Gesamt 40 Min", Strings.DE.stageCount(40, 4))
        assertEquals("4 stages · 40 min total", Strings.EN.stageCount(40, 4))

        assertEquals("10 Min · 8→12 Hz · Träger 200 Hz", Strings.DE.stageRow(10, "8→12 Hz", 200))
        assertEquals("10 min · 8→12 Hz · carrier 200 Hz", Strings.EN.stageRow(10, "8→12 Hz", 200))

        assertEquals("40 Min · 4 Phasen", Strings.DE.programRuntime(40, 4))
        assertEquals("40 min · 4 stages", Strings.EN.programRuntime(40, 4))
    }

    @Test
    fun `keine deutschen Umlaute in der englischen Fassung`() {
        val verdacht = textFelder()
            .filter { Regex("[äöüÄÖÜß]").containsMatchIn(wert(it, Strings.EN)) }
            .map { "${it.name} = ${wert(it, Strings.EN)}" }
        assertTrue("Umlaute in der EN-Fassung: $verdacht", verdacht.isEmpty())
    }

    @Test
    fun `die Fassungen unterscheiden sich in der Laenge nicht verdaechtig`() {
        // Grobe Plausibilitaet: eine leere oder abgeschnittene Fassung faellt auf
        val auffaellig = textFelder().filter {
            val de = wert(it, Strings.DE).length
            val en = wert(it, Strings.EN).length
            de > 12 && en < de / 4
        }.map { it.name }
        assertTrue("Verdächtig kurze EN-Texte: $auffaellig", auffaellig.isEmpty())
    }

    @Test
    fun `die erlaubten Gleichheiten sind wirklich gleich`() {
        // Sonst waere die Ausnahmeliste eine Hintertuer fuer vergessene Texte
        val falsch = gleichErlaubt.mapNotNull { name ->
            val f = textFelder().firstOrNull { it.name == name } ?: return@mapNotNull "$name fehlt"
            if (wert(f, Strings.DE) != wert(f, Strings.EN)) "$name ist doch uebersetzt" else null
        }
        assertTrue("Ausnahmeliste stimmt nicht: $falsch", falsch.isEmpty())
    }

    @Test
    fun `die Ausnahmeliste ist nicht zu gross`() {
        val n = textFelder().size
        assertTrue(
            "Ausnahmen (${gleichErlaubt.size}) gegenueber Feldern ($n) zu viele",
            gleichErlaubt.size < n / 5
        )
    }

    @Test
    fun `das Zahlenformat folgt der Sprache`() {
        // Deutsch: Komma als Dezimaltrenner. Englisch: Punkt.
        assertEquals("7,83 Hz", String.format(Strings.DE.locale, "%.2f Hz", 7.83f))
        assertEquals("7.83 Hz", String.format(Strings.EN.locale, "%.2f Hz", 7.83f))

        assertEquals("40,5 Min", String.format(Strings.DE.locale, "%.1f Min", 40.5f))
        assertEquals("40.5 min", String.format(Strings.EN.locale, "%.1f min", 40.5f))
    }

    @Test
        fun `die Umschalter-Beschriftungen passen auf ein schmales Telefon`() {
            // Gemessen mit plus_jakarta_sans bei 14 sp:
            //   "Programme"   80 dp   "LunarSight" 70 dp   "Packs (38)" 68 dp
            // Verfuegbar bei 360 dp Breite: rund 96 dp je Umschalter.
            // "Programme (64)" waere 107 dp und "LunarSight (35)" 98 dp -
            // beide werden abgeschnitten. Genau das hat die Schalter schon
            // einmal unsichtbar gemacht, daher hier die harte Grenze.
            val grenze = 12
            val zu_lang = listOf(
                "tabPrograms" to Strings.DE.tabPrograms,
                "tabLunarSight" to Strings.DE.tabLunarSight,
                "tabPacks" to Strings.DE.tabPacks,
                "tabPrograms/EN" to Strings.EN.tabPrograms,
                "tabLunarSight/EN" to Strings.EN.tabLunarSight,
                "tabPacks/EN" to Strings.EN.tabPacks
            ).filter { (_, text) -> text.length > grenze }

            assertTrue(
                "Zu lange Umschalter-Beschriftung (max $grenze Zeichen): $zu_lang",
                zu_lang.isEmpty()
            )
        }

        @Test
        fun `Feldnamen sind sprechend`() {
        // Feldnamen duerfen nicht mit einem Grossbuchstaben beginnen oder
        // Unterstriche enthalten - das waere ein Zeichen fuer ein Versehen.
        val komisch = textFelder().map { it.name }.filter { it.contains("_") || it[0].isUpperCase() }
        assertTrue("Unübliche Feldnamen: $komisch", komisch.isEmpty())
        assertNotEquals(0, textFelder().size)
    }
}
