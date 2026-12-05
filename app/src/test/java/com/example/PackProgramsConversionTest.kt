package com.example

import com.example.audio.BrainwavePresetsV2
import com.example.audio.ExecutiveLeadershipPresets
import com.example.audio.PresetsV3Data
import com.example.audio.PresetsV4Data
import com.example.audio.PresetsV5Data
import com.example.data.BuiltInBrainwavePrograms
import com.example.model.PackPrograms
import com.example.model.ProgramCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Prueft, dass die 121 Expansion Packs sauber in die Programmbibliothek
 * ueberfuehrt werden — also dass die Telefon-App dieselben **147 Programme**
 * anbietet wie die Windows-Fassung.
 */
class PackProgramsConversionTest {

    @Test
    fun `die Bibliothek enthaelt 147 Programme`() {
        assertEquals(147, BuiltInBrainwavePrograms.all.size)
    }

    @Test
    fun `26 klassische plus 121 Packs ergeben 147`() {
        assertEquals(26, BuiltInBrainwavePrograms.classic.size)
        assertEquals(121, PackPrograms.ALL.size)
        assertEquals(
            BuiltInBrainwavePrograms.classic.size + PackPrograms.ALL.size,
            BuiltInBrainwavePrograms.all.size
        )
    }

    @Test
    fun `die Ueberfuehrung meldet keine Probleme`() {
        assertEquals(emptyList<String>(), PackPrograms.validate())
    }

    @Test
    fun `keine Kennung kommt doppelt vor`() {
        val alle = BuiltInBrainwavePrograms.all.map { it.id }
        assertEquals(alle.size, alle.toSet().size)
    }

    @Test
    fun `jedes Pack ist ueber seine Kennung auffindbar`() {
        for (preset in BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL) {
            val gefunden = PackPrograms.byId(preset.id)
            assertNotNull("Nicht gefunden: ${preset.id}", gefunden)
            assertEquals(preset.title, gefunden!!.name)
        }
    }

    @Test
    fun `die Phasenzahl bleibt beim Umwandeln erhalten`() {
        val quellPhasen = (BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL)
            .sumOf { it.phases.size } + PresetsV3Data.ALL.sumOf { it.phases.size } +
            PresetsV4Data.ALL.sumOf { it.phases.size } +
            PresetsV5Data.ALL.sumOf { it.phases.size }
        val zielPhasen = PackPrograms.ALL.sumOf { it.stages.size }
        assertEquals(348, quellPhasen)
        assertEquals(quellPhasen, zielPhasen)
    }

    @Test
    fun `die Gesamtdauer bleibt beim Umwandeln erhalten`() {
        val quelle = (BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL)
            .sumOf { preset -> preset.phases.sumOf { it.durationMinutes.toDouble() } } +
        PresetsV3Data.ALL.sumOf { p -> p.phases.sumOf { it.durationMinutes.toDouble() } } +
            PresetsV4Data.ALL.sumOf { p -> p.phases.sumOf { it.durationMinutes.toDouble() } } +
            PresetsV5Data.ALL.sumOf { p -> p.phases.sumOf { it.durationMinutes.toDouble() } }
        val ziel = PackPrograms.ALL.sumOf { p -> p.stages.sumOf { it.durationMinutes.toDouble() } }
        assertEquals(quelle, ziel, 0.01)
    }

    @Test
    fun `jede Umwandlung behaelt Beschreibung und Phasennamen`() {
        for (preset in BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL) {
            val program = PackPrograms.byId(preset.id)!!
            assertEquals("Beschreibung verloren: ${preset.id}", preset.description, program.description)
            assertEquals(
                "Phasennamen verloren: ${preset.id}",
                preset.phases.map { it.name },
                program.stages.map { it.label }
            )
            assertEquals(
                "Startfrequenzen verloren: ${preset.id}",
                preset.phases.map { it.startBeatHz },
                program.stages.map { it.startBeatHz }
            )
            assertEquals(
                "Endfrequenzen verloren: ${preset.id}",
                preset.phases.map { it.endBeatHz },
                program.stages.map { it.endBeatHz }
            )
        }
    }

    @Test
    fun `alle 14 Kategorien sind belegt oder bewusst leer`() {
        // Die 6 Grundkategorien muessen durch die klassischen Programme belegt sein.
        val belegt = BuiltInBrainwavePrograms.all.map { it.category }.toSet()
        for (kategorie in listOf(
            ProgramCategory.EXECUTIVE, ProgramCategory.COGNITION, ProgramCategory.ENERGY,
            ProgramCategory.MEDITATION, ProgramCategory.SLEEP, ProgramCategory.MOOD
        )) {
            assertTrue("Kategorie ohne Programme: $kategorie", kategorie in belegt)
        }
        // Die 7 Pack-Kategorien muessen ebenfalls vorkommen — sonst waere ein
        // Pack in die falsche Schublade gefallen.
        for (kategorie in listOf(
            ProgramCategory.LEADERSHIP, ProgramCategory.SOVEREIGN, ProgramCategory.FOCUS,
            ProgramCategory.LEARNING, ProgramCategory.DEPTH, ProgramCategory.CREATIVITY,
            ProgramCategory.EQUILIBRIUM
        )) {
            assertTrue("Pack-Kategorie ohne Programme: $kategorie", kategorie in belegt)
        }
        assertEquals(14, ProgramCategory.entries.size)
    }

    @Test
    fun `kein Programm ist als eigenes Markiertes Custom-Programm getaggt`() {
        assertTrue(BuiltInBrainwavePrograms.all.none { it.isCustom })
    }
}
