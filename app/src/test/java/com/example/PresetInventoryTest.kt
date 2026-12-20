package com.example

import com.example.model.AlteredAndTherapyPresetsV16
import com.example.model.ChakraAndKundaliniPresetsV12
import com.example.model.CognitionAndIdeasPresetsV11
import com.example.model.DivineAndExecutivePresetsV9
import com.example.model.EliteOperationsPresetsV20
import com.example.model.EverydayMasteryPresetsV8
import com.example.model.FrontierMasteryPresetsV10
import com.example.model.HermeticPresetsV1
import com.example.model.MoodAndPremiumPresetsV15
import com.example.model.ProgramCategory
import com.example.model.SchoolAndStudyPresetsV13
import com.example.model.WritingAndCodingPresetsV14
import com.example.model.WellnessAndSignaturePresetsV7
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.audio.BrainwavePresetsV2
import com.example.audio.ExecutiveLeadershipPresets
import com.example.audio.PresetsDivineV6
import com.example.audio.PresetsV3Data
import com.example.audio.PresetsV4Data
import com.example.audio.PresetsV5Data
import com.example.data.BuiltInBrainwavePrograms
import com.example.model.PackPrograms
import com.example.model.PrecisionMasteryPresetsV19
import com.example.model.ProfessionalMasteryPresetsV17
import com.example.model.SpecialistPresetsV18
import com.example.model.UniqueExpeditionsPresetsV21
import com.example.model.UniqueArchitecturesPresetsV22
import com.example.model.UniquePhenomenaPresetsV23
import com.example.model.UniqueWorldsPresetsV24
import com.example.model.UniqueMilestonesPresetsV25
import com.example.model.LunarSightCatalog
import com.example.viewmodel.NeuroWaveViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Zählt nach, was jeder Bereich der App wirklich anbietet.
 *
 * Anlass: der Verdacht, es fehlten Presets. Tatsächlich wirbt der
 * LunarSight-Explorer mit „35+ Einzelfrequenzen" — das ist ein **anderer**
 * Bereich als die Programmbibliothek, und 35 ist dort die richtige Zahl.
 * Dieser Test hält die Zahlen beider Bereiche fest, damit sie nicht
 * verwechselt werden und damit ein späterer Rückgang auffällt.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PresetInventoryTest {

    @Test
    fun `die Bibliothek fuehrt alle 800 Programme`() {
        assertEquals(800, BuiltInBrainwavePrograms.all.size)
        assertEquals(26, BuiltInBrainwavePrograms.classic.size)
        assertEquals(161, PackPrograms.ALL.size)
        assertEquals(6, HermeticPresetsV1.all.size)
        assertEquals(24, WellnessAndSignaturePresetsV7.all.size)
        assertEquals(14, WellnessAndSignaturePresetsV7.all.count { it.category == ProgramCategory.HEALTH })
        assertEquals(10, WellnessAndSignaturePresetsV7.all.count { it.category != ProgramCategory.HEALTH })
        assertEquals(32, EverydayMasteryPresetsV8.all.size)
        assertEquals(8, EverydayMasteryPresetsV8.all.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(16, DivineAndExecutivePresetsV9.all.size)
        assertEquals(8, DivineAndExecutivePresetsV9.all.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(8, DivineAndExecutivePresetsV9.all.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(36, FrontierMasteryPresetsV10.all.size)
        assertEquals(24, FrontierMasteryPresetsV10.all.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(24, CognitionAndIdeasPresetsV11.all.size)
        assertEquals(12, CognitionAndIdeasPresetsV11.all.count { it.category == ProgramCategory.COGNITION })
        assertEquals(12, CognitionAndIdeasPresetsV11.all.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(28, ChakraAndKundaliniPresetsV12.all.size)
        assertEquals(28, ChakraAndKundaliniPresetsV12.all.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(24, SchoolAndStudyPresetsV13.all.size)
        assertEquals(24, SchoolAndStudyPresetsV13.all.count { it.category == ProgramCategory.LEARNING })
        assertEquals(24, WritingAndCodingPresetsV14.all.size)
        assertEquals(12, WritingAndCodingPresetsV14.all.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(12, WritingAndCodingPresetsV14.all.count { it.category == ProgramCategory.FOCUS })
        assertEquals(32, MoodAndPremiumPresetsV15.all.size)
        assertEquals(16, MoodAndPremiumPresetsV15.all.count { it.category == ProgramCategory.MOOD })
        assertEquals(36, AlteredAndTherapyPresetsV16.all.size)
        assertEquals(18, AlteredAndTherapyPresetsV16.all.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(18, AlteredAndTherapyPresetsV16.all.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(32, ProfessionalMasteryPresetsV17.all.size)
        assertEquals(6, ProfessionalMasteryPresetsV17.all.count { it.category == ProgramCategory.FOCUS })
        assertEquals(32, SpecialistPresetsV18.all.size)
        assertEquals(4, SpecialistPresetsV18.all.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(3, SpecialistPresetsV18.all.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(2, SpecialistPresetsV18.all.count { it.category == ProgramCategory.HEALTH })
        assertEquals(32, PrecisionMasteryPresetsV19.all.size)
        assertEquals(4, PrecisionMasteryPresetsV19.all.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(4, PrecisionMasteryPresetsV19.all.count { it.category == ProgramCategory.SOVEREIGN })
        assertEquals(3, PrecisionMasteryPresetsV19.all.count { it.category == ProgramCategory.DEPTH })
        assertEquals(3, PrecisionMasteryPresetsV19.all.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(2, PrecisionMasteryPresetsV19.all.count { it.category == ProgramCategory.HEALTH })
        assertEquals(35, EliteOperationsPresetsV20.all.size)
        assertEquals(4, EliteOperationsPresetsV20.all.count { it.category == ProgramCategory.MEDITATION })
        assertEquals(3, EliteOperationsPresetsV20.all.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(2, EliteOperationsPresetsV20.all.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, EliteOperationsPresetsV20.all.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(1, EliteOperationsPresetsV20.all.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(36, UniqueExpeditionsPresetsV21.all.size)
        assertEquals(4, UniqueExpeditionsPresetsV21.all.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(4, UniqueExpeditionsPresetsV21.all.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(3, UniqueExpeditionsPresetsV21.all.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(2, UniqueExpeditionsPresetsV21.all.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(1, UniqueExpeditionsPresetsV21.all.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, UniqueExpeditionsPresetsV21.all.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(1, UniqueExpeditionsPresetsV21.all.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(36, UniqueArchitecturesPresetsV22.all.size)
        assertEquals(3, UniqueArchitecturesPresetsV22.all.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(3, UniqueArchitecturesPresetsV22.all.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(3, UniqueArchitecturesPresetsV22.all.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(2, UniqueArchitecturesPresetsV22.all.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(1, UniqueArchitecturesPresetsV22.all.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, UniqueArchitecturesPresetsV22.all.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(2, UniqueArchitecturesPresetsV22.all.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(38, UniquePhenomenaPresetsV23.all.size)
        assertEquals(3, UniquePhenomenaPresetsV23.all.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(3, UniquePhenomenaPresetsV23.all.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(3, UniquePhenomenaPresetsV23.all.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(2, UniquePhenomenaPresetsV23.all.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(2, UniquePhenomenaPresetsV23.all.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, UniquePhenomenaPresetsV23.all.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(2, UniquePhenomenaPresetsV23.all.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(40, UniqueWorldsPresetsV24.all.size)
        assertEquals(3, UniqueWorldsPresetsV24.all.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(3, UniqueWorldsPresetsV24.all.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(3, UniqueWorldsPresetsV24.all.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(2, UniqueWorldsPresetsV24.all.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(2, UniqueWorldsPresetsV24.all.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, UniqueWorldsPresetsV24.all.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(2, UniqueWorldsPresetsV24.all.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(1, UniqueWorldsPresetsV24.all.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(50, UniqueMilestonesPresetsV25.all.size)
        assertEquals(3, UniqueMilestonesPresetsV25.all.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(4, UniqueMilestonesPresetsV25.all.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(3, UniqueMilestonesPresetsV25.all.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(3, UniqueMilestonesPresetsV25.all.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(3, UniqueMilestonesPresetsV25.all.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, UniqueMilestonesPresetsV25.all.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(3, UniqueMilestonesPresetsV25.all.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(2, UniqueMilestonesPresetsV25.all.count { it.category == ProgramCategory.EXECUTIVE })
        // Die Aggregation muss die Summe sein, nicht nur ein Teil
        assertEquals(
            BuiltInBrainwavePrograms.classic.size +
                PackPrograms.ALL.size +
                HermeticPresetsV1.all.size +
                WellnessAndSignaturePresetsV7.all.size +
                EverydayMasteryPresetsV8.all.size +
                DivineAndExecutivePresetsV9.all.size +
                FrontierMasteryPresetsV10.all.size +
                CognitionAndIdeasPresetsV11.all.size +
                ChakraAndKundaliniPresetsV12.all.size +
                SchoolAndStudyPresetsV13.all.size +
                WritingAndCodingPresetsV14.all.size +
                MoodAndPremiumPresetsV15.all.size +
                AlteredAndTherapyPresetsV16.all.size +
                ProfessionalMasteryPresetsV17.all.size +
                SpecialistPresetsV18.all.size +
                PrecisionMasteryPresetsV19.all.size +
                EliteOperationsPresetsV20.all.size +
                UniqueExpeditionsPresetsV21.all.size +
                UniqueArchitecturesPresetsV22.all.size +
                UniquePhenomenaPresetsV23.all.size +
                UniqueWorldsPresetsV24.all.size +
                UniqueMilestonesPresetsV25.all.size,
            BuiltInBrainwavePrograms.all.size
        )
    }

    @Test
    fun `die 161 Packs umfassen Vol 2 bis Vol 6`() {
        assertEquals(15, BrainwavePresetsV2.ALL.size)
        assertEquals(23, ExecutiveLeadershipPresets.ALL.size)
        assertEquals(
            161,
            BrainwavePresetsV2.ALL.size + ExecutiveLeadershipPresets.ALL.size +
                PresetsV3Data.ALL.size + PresetsV4Data.ALL.size +
                PresetsV5Data.ALL.size + PresetsDivineV6.ALL.size
        )
    }

    @Test
    fun `kein Programm geht in der Abbildung verloren`() {
        val klassischeIds = (BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL).map { it.id }
        val volIds = PresetsV3Data.ALL.map { it.id } + PresetsV4Data.ALL.map { it.id } +
            PresetsV5Data.ALL.map { it.id } + PresetsDivineV6.ALL.map { it.id }
        val fehlend = (klassischeIds + volIds).filter { PackPrograms.byId(it) == null }
        assertEquals("Packs ohne Programm-Abbildung: $fehlend", emptyList<String>(), fehlend)
        assertEquals(161, klassischeIds.size + volIds.size)
        assertEquals(161, PackPrograms.ALL.size)
    }

    @Test
    fun `die 213 Programme haben eindeutige Kennungen`() {
        val alle = BuiltInBrainwavePrograms.all
        val ids = alle.map { it.id }
        assertEquals("Doppelte Kennungen", alle.size, ids.toSet().size)
    }

    @Test
    fun `der LunarSight-Explorer fuehrt 35 Einzelfrequenzen`() {
        // Das ist die Zahl, die als "35" in der Oberflaeche steht -
        // Frequenzen, nicht Presets.
        assertEquals(35, LunarSightCatalog.presets.size)
    }

    @Test
    fun `Frequenzen und Presets sind zwei getrennte Bereiche`() {
        // Die 35 Frequenzen sind keine Programme und tauchen dort nicht auf
        val programIds = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        val freqIds = LunarSightCatalog.presets.map { it.id }.toSet()
        val gemeinsam = programIds intersect freqIds
        assertTrue("Frequenz-Kennungen tauchen als Programme auf: $gemeinsam", gemeinsam.isEmpty())
    }

    @Test
    fun `die 21 Kategorien sind alle belegt`() {
        val kategorien = BuiltInBrainwavePrograms.all.map { it.category }.toSet()
        assertEquals("Nicht alle Kategorien haben Programme", 21, kategorien.size)
        assertTrue("Rubrik Gesundheit fehlt", ProgramCategory.HEALTH in kategorien)
        assertTrue("Rubrik Digital Detox fehlt", ProgramCategory.DIGITAL_DETOX in kategorien)
        assertTrue("Rubrik Frontier fehlt", ProgramCategory.FRONTIER in kategorien)
        assertTrue("Rubrik Chakren & Kundalini fehlt", ProgramCategory.CHAKRA in kategorien)
        assertTrue("Rubrik Bewusstseins-Alchemie fehlt", ProgramCategory.ALCHEMIE in kategorien)
        assertTrue("Rubrik Psychotherapie fehlt", ProgramCategory.THERAPIE in kategorien)
    }

    @Test
    fun `das ViewModel liefert alle 800 an die Oberflaeche`() {
        // Der eigentliche Beweis: nicht was im Code steht, sondern was
        // die Bibliothek tatsächlich zu sehen bekommt.
        val model = NeuroWaveViewModel(
            ApplicationProvider.getApplicationContext<android.app.Application>()
        )
        val zustand = model.uiState.value
        assertEquals(
            "Die Bibliothek zeigt nicht alle Programme",
            800, zustand.allPrograms.size
        )
        assertEquals(
            "Der Filter 'Alle' zeigt nicht alle Programme",
            800, zustand.filteredPrograms.size
        )
    }

    @Test
    fun `jede der 21 Kategorien hat mindestens ein Programm`() {
        val jeKategorie = BuiltInBrainwavePrograms.all.groupingBy { it.category }.eachCount()
        assertEquals(21, jeKategorie.size)
        assertEquals(38, jeKategorie[ProgramCategory.HEALTH])
        assertEquals(24, jeKategorie[ProgramCategory.DIGITAL_DETOX])
        assertEquals(66, jeKategorie[ProgramCategory.GOETTLICH])
        assertEquals(42, jeKategorie[ProgramCategory.EXECUTIVE])
        assertEquals(40, jeKategorie[ProgramCategory.FRONTIER])
        assertEquals(39, jeKategorie[ProgramCategory.CHAKRA])
        assertEquals(33, jeKategorie[ProgramCategory.ALCHEMIE])
        assertEquals(33, jeKategorie[ProgramCategory.THERAPIE])
        val leer = jeKategorie.filterValues { it == 0 }
        assertTrue("Leere Kategorien: $leer", leer.isEmpty())
        // Und die Summe muss wieder 800 ergeben
        assertEquals(800, jeKategorie.values.sum())
    }
}