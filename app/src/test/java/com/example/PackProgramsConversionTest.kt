package com.example

import com.example.model.HermeticPresetsV1
import com.example.audio.BrainwavePresetsV2
import com.example.audio.ExecutiveLeadershipPresets
import com.example.audio.PresetsDivineV6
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
 * Prueft, dass die 157 Expansion Packs & Vol.-3–6-Presets sauber in die
 * Programmbibliothek ueberfuehrt werden — also dass die Telefon-App dieselben
 * **189 Programme** anbietet wie die Windows-Fassung (inkl. der sechs hermetischen Presets).
 */
class PackProgramsConversionTest {

    @Test
    fun `die Bibliothek enthaelt 800 Programme`() {
        assertEquals(800, BuiltInBrainwavePrograms.all.size)
    }

    @Test
    fun `alle Volumes zusammen ergeben 800`() {
        assertEquals(26, BuiltInBrainwavePrograms.classic.size)
        assertEquals(161, PackPrograms.ALL.size)
        assertEquals(6, HermeticPresetsV1.all.size)
        assertEquals(24, com.example.model.WellnessAndSignaturePresetsV7.all.size)
        assertEquals(32, com.example.model.EverydayMasteryPresetsV8.all.size)
        assertEquals(16, com.example.model.DivineAndExecutivePresetsV9.all.size)
        assertEquals(36, com.example.model.FrontierMasteryPresetsV10.all.size)
        assertEquals(24, com.example.model.CognitionAndIdeasPresetsV11.all.size)
        assertEquals(28, com.example.model.ChakraAndKundaliniPresetsV12.all.size)
        assertEquals(24, com.example.model.SchoolAndStudyPresetsV13.all.size)
        assertEquals(24, com.example.model.WritingAndCodingPresetsV14.all.size)
        assertEquals(32, com.example.model.MoodAndPremiumPresetsV15.all.size)
        assertEquals(36, com.example.model.AlteredAndTherapyPresetsV16.all.size)
        assertEquals(32, com.example.model.ProfessionalMasteryPresetsV17.all.size)
        assertEquals(32, com.example.model.SpecialistPresetsV18.all.size)
        assertEquals(32, com.example.model.PrecisionMasteryPresetsV19.all.size)
        assertEquals(35, com.example.model.EliteOperationsPresetsV20.all.size)
        assertEquals(36, com.example.model.UniqueExpeditionsPresetsV21.all.size)
        assertEquals(36, com.example.model.UniqueArchitecturesPresetsV22.all.size)
        assertEquals(38, com.example.model.UniquePhenomenaPresetsV23.all.size)
        assertEquals(40, com.example.model.UniqueWorldsPresetsV24.all.size)
        assertEquals(50, com.example.model.UniqueMilestonesPresetsV25.all.size)
        assertEquals(
            BuiltInBrainwavePrograms.classic.size +
                PackPrograms.ALL.size +
                HermeticPresetsV1.all.size +
                com.example.model.WellnessAndSignaturePresetsV7.all.size +
                com.example.model.EverydayMasteryPresetsV8.all.size +
                com.example.model.DivineAndExecutivePresetsV9.all.size +
                com.example.model.FrontierMasteryPresetsV10.all.size +
                com.example.model.CognitionAndIdeasPresetsV11.all.size +
                com.example.model.ChakraAndKundaliniPresetsV12.all.size +
                com.example.model.SchoolAndStudyPresetsV13.all.size +
                com.example.model.WritingAndCodingPresetsV14.all.size +
                com.example.model.MoodAndPremiumPresetsV15.all.size +
                com.example.model.AlteredAndTherapyPresetsV16.all.size +
                com.example.model.ProfessionalMasteryPresetsV17.all.size +
                com.example.model.SpecialistPresetsV18.all.size +
                com.example.model.PrecisionMasteryPresetsV19.all.size +
                com.example.model.EliteOperationsPresetsV20.all.size +
                com.example.model.UniqueExpeditionsPresetsV21.all.size +
                com.example.model.UniqueArchitecturesPresetsV22.all.size +
                com.example.model.UniquePhenomenaPresetsV23.all.size +
                com.example.model.UniqueWorldsPresetsV24.all.size +
                com.example.model.UniqueMilestonesPresetsV25.all.size,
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
            PresetsV5Data.ALL.sumOf { it.phases.size } +
            PresetsDivineV6.ALL.sumOf { it.stages.size }
        val zielPhasen = PackPrograms.ALL.sumOf { it.stages.size }
        assertEquals(467, quellPhasen)
        assertEquals(quellPhasen, zielPhasen)
    }

    @Test
    fun `die Gesamtdauer bleibt beim Umwandeln erhalten`() {
        val quelle = (BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL)
            .sumOf { preset -> preset.phases.sumOf { it.durationMinutes.toDouble() } } +
            PresetsV3Data.ALL.sumOf { p -> p.phases.sumOf { it.durationMinutes.toDouble() } } +
            PresetsV4Data.ALL.sumOf { p -> p.phases.sumOf { it.durationMinutes.toDouble() } } +
            PresetsV5Data.ALL.sumOf { p -> p.phases.sumOf { it.durationMinutes.toDouble() } } +
            PresetsDivineV6.ALL.sumOf { p -> p.stages.sumOf { it.durationMinutes.toDouble() } }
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
        // Die 8 Pack-/Vol.-Kategorien muessen ebenfalls vorkommen — sonst waere ein
        // Pack in die falsche Schublade gefallen.
        for (kategorie in listOf(
            ProgramCategory.HEALTH, ProgramCategory.DIGITAL_DETOX, ProgramCategory.LEADERSHIP,
            ProgramCategory.SOVEREIGN, ProgramCategory.FOCUS, ProgramCategory.LEARNING,
            ProgramCategory.DEPTH, ProgramCategory.CREATIVITY, ProgramCategory.EQUILIBRIUM,
            ProgramCategory.FLOW, ProgramCategory.GOETTLICH, ProgramCategory.FRONTIER,
            ProgramCategory.CHAKRA, ProgramCategory.ALCHEMIE, ProgramCategory.THERAPIE
        )) {
            assertTrue("Pack-Kategorie ohne Programme: $kategorie", kategorie in belegt)
        }
        assertEquals(21, ProgramCategory.entries.size)
    }

    @Test
    fun `kein Programm ist als eigenes Markiertes Custom-Programm getaggt`() {
        assertTrue(BuiltInBrainwavePrograms.all.none { it.isCustom })
    }
}
