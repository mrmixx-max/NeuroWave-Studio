package com.example

import com.example.audio.PresetsV3Data
import com.example.audio.PresetsV4Data
import com.example.audio.PresetsV5Data
import com.example.data.BuiltInBrainwavePrograms
import com.example.audio.SolfeggioSphereEngineV3
import com.example.audio.SolfeggioSphereV3
import com.example.model.PackPrograms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Vol. 3 - Verifikations-Gate fuer die Android-Seite.
 *
 * Die Mission verlangt "100% MATHEMATICAL & DATA PARITY" mit der Rust-Fassung.
 * Diese Tests nageln die Daten und das DSP-Verhalten fest. Die Gegenstuecke in
 * Rust stehen in `presets_v3_data.rs` und `solfeggio_spheres_v3.rs`.
 */
class Vol3ParityTest {

    // -----------------------------------------------------------------------
    // Daten
    // -----------------------------------------------------------------------

    @Test
    fun `es gibt genau 23 Sphären und 23 Presets`() {
        assertEquals(23, SolfeggioSphereV3.ALL.size)
        assertEquals(23, PresetsV3Data.ALL.size)
    }

    @Test
    fun `jede Topologie ist eindeutig`() {
        val topo = SolfeggioSphereV3.ALL.map { it.topology }
        assertEquals("doppelte Topologien", topo.size, topo.toSet().size)
    }

    @Test
    fun `jede Sphäre ist genau einmal gekoppelt`() {
        val used = PresetsV3Data.ALL.map { it.sphere }
        assertEquals("nicht jede Sphäre gekoppelt", 23, used.toSet().size)
    }

    @Test
    fun `die Phasensummen ergeben die Gesamtdauer`() {
        for (p in PresetsV3Data.ALL) {
            val sum = p.phases.sumOf { it.durationMinutes.toDouble() }.toFloat()
            assertEquals("${p.id}: Phasensumme", p.totalMinutes, sum, 0.001f)
            assertTrue("${p.id}: keine Dauer", sum > 0f)
        }
    }

    @Test
    fun `keine Tagline ist laenger als 60 Zeichen`() {
        for (p in PresetsV3Data.ALL) {
            assertTrue("${p.id}: ${p.tagline.length} Zeichen", p.tagline.length <= 60)
            assertTrue("${p.id}: ${p.taglineEn.length} Zeichen", p.taglineEn.length <= 60)
        }
    }

    @Test
    fun `alle 23 Presets stehen in der Programmbibliothek`() {
        val ids = PackPrograms.ALL.map { it.id }.toSet()
        for (p in PresetsV3Data.ALL) {
            assertTrue("${p.id} fehlt in der Bibliothek", "v3_${p.id}" in ids)
        }
        // PackPrograms.ALL fasst die Packs + Vol. 3–6 (15 + 23 + 23 + 30 + 30 + 36 = 157).
        // Die Bibliothek BuiltInBrainwavePrograms.all ergaenzt die 26 klassischen
        // Programme dazu -> 189.
        assertEquals(157, PackPrograms.ALL.size)
        assertEquals(189, BuiltInBrainwavePrograms.all.size)
    }

    // -----------------------------------------------------------------------
    // evaluatePhase - identisch zur Rust-Fassung
    // -----------------------------------------------------------------------

    @Test
    fun `evaluatePhase an drei Zeitpunkten`() {
        for (p in PresetsV3Data.ALL) {
            val total = p.totalSeconds
            val a = p.evaluatePhase(0f)
            val b = p.evaluatePhase(total * 0.5f)
            val c = p.evaluatePhase(total)

            for (v in listOf(a.beatHz, a.carrierHz, b.beatHz, b.carrierHz, c.beatHz, c.carrierHz)) {
                assertTrue("${p.id}: $v ist nicht endlich", v.isFinite())
                assertTrue("${p.id}: $v <= 0", v > 0f)
            }

            // Bei t=0 gilt der Anfang der ersten Phase.
            assertEquals(p.phases.first().startBeatHz, a.beatHz, 1e-3f)
            // Nach dem Ende gilt das Ende der letzten Phase.
            assertEquals(p.phases.last().endBeatHz, c.beatHz, 1e-3f)
        }
    }

    @Test
    fun `evaluatePhase ist monoton innerhalb einer Rampe`() {
        val p = PresetsV3Data.ALL.first { pr -> pr.phases.any { it.startBeatHz != it.endBeatHz } }
        val rampe = p.phases.first { it.startBeatHz != it.endBeatHz }
        val startIdx = p.phases.indexOf(rampe)
        val t0 = p.phases.take(startIdx).sumOf { it.durationMinutes.toDouble() }.toFloat() * 60f
        val t1 = t0 + rampe.durationSeconds

        var prev = p.evaluatePhase(t0).beatHz
        val steigend = rampe.endBeatHz > rampe.startBeatHz
        var i = 1
        while (i <= 20) {
            val t = t0 + (t1 - t0) * i / 20f
            val cur = p.evaluatePhase(t).beatHz
            if (steigend) assertTrue("nicht monoton steigend: $prev -> $cur", cur >= prev - 1e-4f)
            else assertTrue("nicht monoton fallend: $prev -> $cur", cur <= prev + 1e-4f)
            prev = cur
            i++
        }
    }

    // -----------------------------------------------------------------------
    // DSP
    // -----------------------------------------------------------------------

    @Test
    fun `alle 23 Sphären liefern ein Signal ohne Übersteuerung`() {
        for (s in SolfeggioSphereV3.ALL) {
            val eng = SolfeggioSphereEngineV3()
            eng.setSphere(s)
            // Crossfade einmal durchlaufen lassen, dann die Sphäre allein messen.
            val tmp = FloatArray(SolfeggioSphereEngineV3.CHUNK_FRAMES)
            eng.render(tmp, tmp, SolfeggioSphereEngineV3.CHUNK_FRAMES)
            eng.render(tmp, tmp, SolfeggioSphereEngineV3.CHUNK_FRAMES)

            val l = FloatArray(48_000)
            val r = FloatArray(48_000)
            var done = 0
            while (done < l.size) {
                val n = minOf(l.size - done, SolfeggioSphereEngineV3.CHUNK_FRAMES)
                val bl = FloatArray(SolfeggioSphereEngineV3.CHUNK_FRAMES)
                val br = FloatArray(SolfeggioSphereEngineV3.CHUNK_FRAMES)
                eng.render(bl, br, n)
                System.arraycopy(bl, 0, l, done, n)
                System.arraycopy(br, 0, r, done, n)
                done += n
            }

            var peak = 0f
            var sum = 0.0
            for (i in l.indices) {
                peak = maxOf(peak, maxOf(abs(l[i]), abs(r[i])))
                sum += l[i].toDouble() * l[i]
            }
            val rms = kotlin.math.sqrt(sum / l.size).toFloat()

            assertFalse("${s.id}: NaN", peak.isNaN())
            assertTrue("${s.id}: Peak $peak > 1.0", peak <= 1.0f)
            assertTrue("${s.id}: RMS $rms zu klein", rms > 0.0001f)
        }
    }

    @Test
    fun `Mute ist nach dem Einschwingen echte Stille`() {
        val settle = 48_000 / 5 // 200 ms
        for (s in SolfeggioSphereV3.ALL) {
            val eng = SolfeggioSphereEngineV3()
            eng.setSphere(s)
            eng.setAmbientDb(SolfeggioSphereEngineV3.MIN_DB)

            val l = FloatArray(48_000)
            val r = FloatArray(48_000)
            var done = 0
            while (done < l.size) {
                val n = minOf(l.size - done, SolfeggioSphereEngineV3.CHUNK_FRAMES)
                val bl = FloatArray(SolfeggioSphereEngineV3.CHUNK_FRAMES)
                val br = FloatArray(SolfeggioSphereEngineV3.CHUNK_FRAMES)
                eng.render(bl, br, n)
                System.arraycopy(bl, 0, l, done, n)
                System.arraycopy(br, 0, r, done, n)
                done += n
            }

            var peak = 0f
            for (i in settle until l.size) peak = maxOf(peak, maxOf(abs(l[i]), abs(r[i])))
            assertEquals("${s.id}: Mute-Peak $peak", 0f, peak, 0f)
        }
    }

    private fun abs(v: Float): Float = kotlin.math.abs(v)
}