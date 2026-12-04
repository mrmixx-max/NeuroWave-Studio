package com.example

import com.example.audio.BrainwavePresetsV2
import com.example.audio.ExecutiveLeadershipPresets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * Invarianten der 38 Expansion-Pack-Presets.
 *
 * Diese Daten werden zwischen Kotlin und Rust gespiegelt (siehe
 * `windows/AmbientWaveV2/src/presets_v2.rs`). Ein Tippfehler in einer
 * Frequenz oder Dauer faellt im Betrieb kaum auf — hier sofort.
 */
class ExpansionPacksDataTest {

    private val vol2 = BrainwavePresetsV2.ALL
    private val exec = ExecutiveLeadershipPresets.ALL
    private val alle = vol2 + exec

    @Test
    fun `Vol 2 enthaelt 15 Presets`() {
        assertEquals(15, vol2.size)
    }

    @Test
    fun `Executive-Pack enthaelt 23 Presets`() {
        assertEquals(23, exec.size)
    }

    @Test
    fun `zusammen 38 Presets`() {
        assertEquals(38, alle.size)
    }

    @Test
    fun `Executive-Pack ist in 12 Business, 8 Leadership, 3 Sovereign geteilt`() {
        assertEquals(12, ExecutiveLeadershipPresets.BUSINESS.size)
        assertEquals(8, ExecutiveLeadershipPresets.LEADERSHIP.size)
        assertEquals(3, ExecutiveLeadershipPresets.SOVEREIGN.size)
    }

    @Test
    fun `alle IDs sind eindeutig`() {
        val doppelt = alle.groupBy { it.id }.filterValues { it.size > 1 }.keys
        assertTrue("Doppelte IDs: $doppelt", doppelt.isEmpty())
    }

    @Test
    fun `kein Preset hat einen leeren Titel oder eine leere Beschreibung`() {
        val leer = alle.filter { it.title.isBlank() || it.description.isBlank() }.map { it.id }
        assertTrue("Leere Felder bei: $leer", leer.isEmpty())
    }

    @Test
    fun `jedes Preset hat eine Tagline mit hoechstens 60 Zeichen`() {
        val zuLang = alle.filter { it.tagline.length > 60 }.map { "${it.id} (${it.tagline.length})" }
        assertTrue("Zu lange Taglines: $zuLang", zuLang.isEmpty())
        val fehlend = alle.filter { it.tagline.isBlank() }.map { it.id }
        assertTrue("Fehlende Taglines: $fehlend", fehlend.isEmpty())
    }

    @Test
    fun `jedes Preset hat mindestens eine Phase`() {
        val leer = alle.filter { it.phases.isEmpty() }.map { it.id }
        assertTrue("Ohne Phasen: $leer", leer.isEmpty())
    }

    @Test
    fun `die Phasensumme stimmt mit totalMinutes ueberein`() {
        val fehler = alle.filter {
            abs(it.phases.sumOf { p -> p.durationMinutes.toDouble() } - it.totalMinutes) >= 0.01
        }.map { it.id }
        assertTrue("Phasensumme weicht ab bei: $fehler", fehler.isEmpty())
    }

    @Test
    fun `alle Frequenzen liegen im hoerbaren und sinnvollen Bereich`() {
        val fehler = mutableListOf<String>()
        for (p in alle) {
            for (ph in p.phases) {
                if (ph.startBeatHz <= 0f || ph.endBeatHz <= 0f) fehler += "${p.id}/${ph.name}: <= 0 Hz"
                if (ph.startBeatHz > 60f || ph.endBeatHz > 60f) fehler += "${p.id}/${ph.name}: Beat > 60 Hz"
                if (ph.carrierHz < 20f || ph.carrierHz > 1000f) fehler += "${p.id}/${ph.name}: Traeger ${ph.carrierHz} Hz"
                if (ph.durationMinutes <= 0f) fehler += "${p.id}/${ph.name}: Dauer <= 0"
                if (ph.name.isBlank()) fehler += "${p.id}: Phasenname leer"
            }
        }
        assertTrue(fehler.joinToString("\n"), fehler.isEmpty())
    }

    @Test
    fun `jedes Preset hat eine Kategorie`() {
        val fehlend = alle.filter { it.category.isBlank() }.map { it.id }
        assertTrue("Ohne Kategorie: $fehlend", fehlend.isEmpty())
    }

    @Test
    fun `die eingebaute Validierung meldet keine Fehler`() {
        assertEquals(emptyList<String>(), BrainwavePresetsV2.validate())
        assertEquals(emptyList<String>(), ExecutiveLeadershipPresets.validate())
    }

    @Test
    fun `byId findet jedes Preset wieder`() {
        for (p in alle) {
            assertEquals(p.id, BrainwavePresetsV2.byId(p.id)?.id ?: ExecutiveLeadershipPresets.byId(p.id)?.id)
        }
    }
}
