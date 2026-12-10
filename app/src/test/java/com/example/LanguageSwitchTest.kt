package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.audio.BrainwavePresetsV2
import com.example.audio.ExecutiveLeadershipPresets
import com.example.audio.descriptionFor
import com.example.audio.labelFor
import com.example.audio.taglineFor
import com.example.audio.titleFor
import com.example.data.BuiltInBrainwavePrograms
import com.example.model.Lang
import com.example.model.ProgramCategory
import com.example.ui.LanguageSwitch
import com.example.ui.theme.NeuroWaveTheme
import com.example.viewmodel.NeuroWaveViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Sprachumschalter Deutsch/Englisch.
 *
 * Prüft drei Dinge: dass der Umschalter bedienbar ist, dass die Sprache im
 * Zustand wechselt — und dass die **Inhalte** wirklich übersetzt sind. Der
 * letzte Punkt ist der wichtige: ein Umschalter, der nur die Beschriftung
 * ändert, wäre wertlos.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp-xhdpi")
class LanguageSwitchTest {

    @get:Rule
    val compose = createComposeRule()

    private fun viewModel() =
        NeuroWaveViewModel(ApplicationProvider.getApplicationContext<Application>())

    // ---------- Umschalter in der Oberfläche ----------

    @Test
    fun `der Umschalter zeigt beide Sprachen und reagiert auf Tippen`() {
        var gewechselt = false
        compose.setContent {
            NeuroWaveTheme {
                LanguageSwitch(language = Lang.DE, onToggle = { gewechselt = true })
            }
        }

        compose.onNodeWithTag("language_switch").assertIsDisplayed()
        compose.onNodeWithText("DE").assertIsDisplayed()
        compose.onNodeWithText("EN").assertIsDisplayed()

        compose.onNodeWithTag("language_switch").performClick()
        assertTrue("Tippen hat keinen Wechsel ausgelöst", gewechselt)
    }

    // ---------- Zustand ----------

    @Test
    fun `das ViewModel startet auf Deutsch`() {
        assertEquals(Lang.DE, viewModel().uiState.value.language)
    }

    @Test
    fun `toggleLanguage wechselt hin und zurueck`() {
        val model = viewModel()
        model.toggleLanguage()
        assertEquals(Lang.EN, model.uiState.value.language)
        model.toggleLanguage()
        assertEquals(Lang.DE, model.uiState.value.language)
    }

    @Test
    fun `die Sprachwahl wird gemerkt`() {
        // fromCode muss beide Schreibweisen und Unbekanntes abfangen
        assertEquals(Lang.EN, Lang.fromCode("EN"))
        assertEquals(Lang.EN, Lang.fromCode("en"))
        assertEquals(Lang.DE, Lang.fromCode("DE"))
        assertEquals(Lang.DE, Lang.fromCode(null))
        assertEquals(Lang.DE, Lang.fromCode("klingonisch"))
    }

    // ---------- Inhalte: 87 Programme (64 + 23 aus Vol. 3) ----------

    @Test
    fun `alle 38 Packs haben einen eigenen englischen Titel`() {
        val alle = BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL
        assertEquals(38, alle.size)

        val ohne = alle.filter { it.titleFor(Lang.EN).isBlank() }.map { it.id }
        assertTrue("Ohne englischen Titel: $ohne", ohne.isEmpty())

        val leer = alle.filter { it.taglineFor(Lang.EN).isBlank() }.map { it.id }
        assertTrue("Ohne englischen Kurztext: $leer", leer.isEmpty())

        val beschr = alle.filter { it.descriptionFor(Lang.EN).isBlank() }.map { it.id }
        assertTrue("Ohne englische Beschreibung: $beschr", beschr.isEmpty())
    }

    @Test
    fun `englische und deutsche Titel unterscheiden sich in der Regel`() {
        val alle = BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL
        val gleich = alle.filter { it.titleFor(Lang.DE) == it.titleFor(Lang.EN) }.map { it.title }
        // Einzelne Lehnwörter ("Super-Learning") dürfen gleich bleiben,
        // die Mehrheit muss aber übersetzt sein.
        assertTrue(
            "Zu viele unübersetzte Titel: $gleich",
            gleich.size <= 5
        )
    }

    @Test
    fun `alle 26 klassischen Programme sind zweisprachig`() {
        val alle = BuiltInBrainwavePrograms.classic
        assertEquals(26, alle.size)

        val ohne = alle.filter { it.name(Lang.EN).isBlank() }.map { it.id }
        assertTrue("Ohne englischen Namen: $ohne", ohne.isEmpty())

        val gleich = alle.filter { it.name(Lang.DE) == it.name(Lang.EN) }
        assertTrue("Zu viele unübersetzte Programmnamen: ${gleich.map { it.name }}", gleich.size <= 3)
    }

    @Test
    fun `alle 17 Kategorien haben englische Beschriftungen`() {
        assertEquals(17, ProgramCategory.entries.size)
        for (k in ProgramCategory.entries) {
            assertTrue("${k.name}: englischer Name fehlt", k.label(Lang.EN).isNotBlank())
            assertTrue("${k.name}: englische Kurzform fehlt", k.short(Lang.EN).isNotBlank())
        }
        assertNotEquals(
            ProgramCategory.SLEEP.short(Lang.DE),
            ProgramCategory.SLEEP.short(Lang.EN)
        )
        assertNotEquals(
            ProgramCategory.HEALTH.short(Lang.DE),
            ProgramCategory.HEALTH.short(Lang.EN)
        )
    }

    @Test
    fun `Modi Wellenformen und Baender sind zweisprachig`() {
        for (m in com.example.model.EntrainmentMode.entries) {
            assertTrue(m.name(Lang.EN).isNotBlank())
            assertTrue(m.short(Lang.EN).isNotBlank())
            assertTrue(m.description(Lang.EN).isNotBlank())
            assertNotEquals(m.description(Lang.DE), m.description(Lang.EN))
        }
        for (w in com.example.model.CarrierWaveform.entries) {
            assertTrue(w.name(Lang.EN).isNotBlank())
            assertTrue(w.description(Lang.EN).isNotBlank())
            assertNotEquals(w.description(Lang.DE), w.description(Lang.EN))
        }
        for (b in com.example.model.BrainwaveBand.entries) {
            assertTrue(b.displayName.isNotBlank())
            assertTrue(b.range(Lang.EN).isNotBlank())
            assertTrue(b.effect(Lang.EN).isNotBlank())
            assertNotEquals(b.effect(Lang.DE), b.effect(Lang.EN))
        }
    }

    @Test
    fun `deutsch bleibt unveraendert`() {
        val preset = BrainwavePresetsV2.ALL.first()
        assertEquals(preset.title, preset.titleFor(Lang.DE))
        assertEquals(preset.tagline, preset.taglineFor(Lang.DE))
        val program = BuiltInBrainwavePrograms.classic.first()
        assertEquals(program.name, program.name(Lang.DE))
    }
}
