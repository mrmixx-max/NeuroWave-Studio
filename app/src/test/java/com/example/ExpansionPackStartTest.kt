package com.example

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.audio.BrainwavePresetsV2
import com.example.audio.ExecutiveLeadershipPresets
import com.example.audio.titleFor
import com.example.model.PackPrograms
import com.example.model.Strings
import com.example.ui.screens.PresetPacksContent
import com.example.ui.theme.NeuroWaveTheme
import com.example.viewmodel.NeuroWaveViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Nagelt den Fehler fest, der die Expansion Packs stumm bleiben liess.
 *
 * Der Befund: die Pack-Ansicht setzte beim Uebernehmen nur Einzelwerte
 * (Methode, Traeger, Startschwebung) und wechselte in den Studio-Tab. Zwei
 * Dinge fehlten dadurch — alle Phasen nach der ersten gingen verloren, und
 * niemand loeste den Start aus. Ergebnis: Tippen auf ein Pack, und es war
 * nichts zu hoeren.
 *
 * Der erste Test prueft die Voraussetzung (jedes Pack hat einen Eintrag in der
 * Programmbibliothek und darin alle seine Phasen), der zweite den Weg durch die
 * Oberflaeche: Karte antippen, starten, und danach muss das Programm mit allen
 * Phasen im Zustand stehen — vorher stand dort `null`.
 *
 * Laeuft mit Robolectric auf der JVM, ohne Emulator.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h1470dp-xhdpi")
class ExpansionPackStartTest {

    @get:Rule
    val compose = createComposeRule()

    private val packs = BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL

    private fun viewModel() =
        NeuroWaveViewModel(ApplicationProvider.getApplicationContext<Application>())

    @Test
    fun `alle 38 Packs haben einen Bibliothekseintrag mit saemtlichen Phasen`() {
        assertEquals("Die Pack-Ansicht zeigt 38 Presets", 38, packs.size)

        for (preset in packs) {
            val program = PackPrograms.byId(preset.id)
            assertNotNull("Pack ohne Bibliothekseintrag: ${preset.id}", program)
            assertEquals(
                "Phasen verloren beim Uebernehmen: ${preset.id}",
                preset.phases.size,
                program!!.stages.size
            )
            assertEquals(
                "Gesamtdauer verloren: ${preset.id}",
                preset.phases.sumOf { it.durationMinutes.toDouble() },
                program.stages.sumOf { it.durationMinutes.toDouble() },
                0.01
            )
        }
    }

    @Test
    fun `ein Tippen auf ein Pack traegt alle Phasen ein und startet die Wiedergabe`() {
        val model = viewModel()
        val preset = BrainwavePresetsV2.ALL.first()
        val lang = model.uiState.value.language

        compose.setContent {
            NeuroWaveTheme { PresetPacksContent(model) }
        }
        compose.waitForIdle()

        // Karte antippen — oeffnet die Detailansicht.
        val karte = compose.onAllNodesWithText(preset.titleFor(lang))[0]
        karte.performClick()
        compose.waitForIdle()

        // Starten.
        compose.onNodeWithText(Strings.of(lang).packApply).performClick()
        compose.waitForIdle()

        val zustand = model.uiState.value
        val erwartet = PackPrograms.byId(preset.id)!!
        val programm = zustand.activeProgram
        assertNotNull(
            "Kein Programm uebernommen — die Wiedergabe bliebe stumm",
            programm
        )
        requireNotNull(programm)
        assertEquals("Falsches Programm uebernommen", erwartet.id, programm.id)
        assertEquals(
            "Nur ein Teil der Phasen uebernommen",
            preset.phases.size,
            programm.stages.size
        )
        assertEquals(
            "Startfrequenz der ersten Phase stimmt nicht",
            preset.phases.first().startBeatHz,
            zustand.beatHz,
            0.001f
        )
    }
}
