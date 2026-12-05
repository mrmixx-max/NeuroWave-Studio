package com.example

import com.example.model.HermeticPresetsV1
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
@Config(sdk = [34])
class PresetInventoryTest {

    @Test
    fun `die Bibliothek fuehrt alle 189 Programme`() {
        assertEquals(189, BuiltInBrainwavePrograms.all.size)
        assertEquals(26, BuiltInBrainwavePrograms.classic.size)
        assertEquals(157, PackPrograms.ALL.size)
        assertEquals(6, HermeticPresetsV1.all.size)
        // Die Aggregation muss die Summe sein, nicht nur ein Teil
        assertEquals(
            BuiltInBrainwavePrograms.classic.size + PackPrograms.ALL.size + HermeticPresetsV1.all.size,
            BuiltInBrainwavePrograms.all.size
        )
    }

    @Test
    fun `die 157 Packs umfassen Vol 2 bis Vol 6`() {
        assertEquals(15, BrainwavePresetsV2.ALL.size)
        assertEquals(23, ExecutiveLeadershipPresets.ALL.size)
        assertEquals(
            157,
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
        assertEquals(157, klassischeIds.size + volIds.size)
        assertEquals(157, PackPrograms.ALL.size)
    }

    @Test
    fun `die 189 Programme haben eindeutige Kennungen`() {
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
        fun `die 15 Kategorien sind alle belegt`() {
            val kategorien = BuiltInBrainwavePrograms.all.map { it.category }.toSet()
            assertEquals("Nicht alle Kategorien haben Programme", 15, kategorien.size)
        }

        @Test
        fun `das ViewModel liefert alle 189 an die Oberflaeche`() {
            // Der eigentliche Beweis: nicht was im Code steht, sondern was
            // die Bibliothek tatsächlich zu sehen bekommt.
            val model = NeuroWaveViewModel(
                ApplicationProvider.getApplicationContext<android.app.Application>()
            )
            val zustand = model.uiState.value
            assertEquals(
                "Die Bibliothek zeigt nicht alle Programme",
                189, zustand.allPrograms.size
            )
            assertEquals(
                "Der Filter 'Alle' zeigt nicht alle Programme",
                189, zustand.filteredPrograms.size
            )
        }

        @Test
        fun `jede der 15 Kategorien hat mindestens ein Programm`() {
            val jeKategorie = BuiltInBrainwavePrograms.all.groupingBy { it.category }.eachCount()
            assertEquals(15, jeKategorie.size)
            val leer = jeKategorie.filterValues { it == 0 }
            assertTrue("Leere Kategorien: $leer", leer.isEmpty())
            // Und die Summe muss wieder 189 ergeben
            assertEquals(189, jeKategorie.values.sum())
        }
    }