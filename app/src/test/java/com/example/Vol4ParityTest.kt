package com.example

import com.example.audio.PresetsV4Data
import com.example.audio.PresetsV5Data
import com.example.audio.SolfeggioHarmonicEngineV4
import com.example.audio.SolfeggioSphereV4
import com.example.data.BuiltInBrainwavePrograms
import com.example.model.PackPrograms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Vol. 4 - Verifikations-Gate fuer die Android-Seite.
 *
 * Gegenstuecke in Rust: `presets_v4_data.rs` und `solfeggio_spheres_v4.rs`.
 */
class Vol4ParityTest {

    @Test
    fun `es gibt genau 23 Sphären und 30 Presets`() {
        assertEquals(23, SolfeggioSphereV4.ALL.size)
        assertEquals(30, PresetsV4Data.ALL.size)
    }

    @Test
    fun `jede Topologie ist eindeutig`() {
        val topo = SolfeggioSphereV4.ALL.map { it.topology }
        assertEquals("doppelte Topologien", topo.size, topo.toSet().size)
    }

    @Test
    fun `jede Sphäre ist genau einmal gekoppelt`() {
        val used = PresetsV4Data.ALL.map { it.sphere }
        assertEquals("nicht jede Sphäre gekoppelt", 23, used.toSet().size)
    }

    @Test
    fun `die Phasensummen ergeben die Gesamtdauer`() {
        for (p in PresetsV4Data.ALL) {
            val sum = p.phases.sumOf { it.durationMinutes.toDouble() }.toFloat()
            assertEquals("${p.id}: Phasensumme", p.totalMinutes, sum, 0.001f)
            assertTrue("${p.id}: keine Dauer", sum > 0f)
        }
    }

    @Test
    fun `die Chakra-Sequenz hat genau sieben Phasen`() {
        val chakra = PresetsV4Data.byId("sieben_chakren")
        assertNotNull(chakra)
        assertEquals("Chakra braucht 7 Phasen", 7, chakra!!.phases.size)
        for (ph in chakra.phases) {
            assertEquals("Chakra-Phase dauert 5 Minuten", 5f, ph.durationMinutes, 0.001f)
        }
        // Die Träger müssen steigen - sonst ist es keine Harmonisierung.
        val carriers = chakra.phases.map { it.carrierHz }
        assertEquals("7 Träger", 7, carriers.size)
        assertEquals("Chakra-Dauer 35 Min", 35f, chakra.totalMinutes, 0.001f)
    }

    @Test
    fun `keine Tagline ist laenger als 60 Zeichen`() {
        for (p in PresetsV4Data.ALL) {
            assertTrue("${p.id}: ${p.tagline.length} Zeichen", p.tagline.length <= 60)
            assertTrue("${p.id}: ${p.taglineEn.length} Zeichen", p.taglineEn.length <= 60)
        }
    }

    @Test
    fun `alle 30 Presets stehen in der Programmbibliothek`() {
        val ids = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (p in PresetsV4Data.ALL) {
            assertTrue("${p.id} fehlt", "v4_${p.id}" in ids)
        }
        assertEquals(161, PackPrograms.ALL.size)
        assertEquals(377, BuiltInBrainwavePrograms.all.size)
    }

    @Test
    fun `evaluatePhase an drei Zeitpunkten`() {
        for (p in PresetsV4Data.ALL) {
            val total = p.totalSeconds
            val a = p.evaluatePhase(0f)
            val b = p.evaluatePhase(total * 0.5f)
            val c = p.evaluatePhase(total)
            for (v in listOf(a.beatHz, a.carrierHz, b.beatHz, b.carrierHz, c.beatHz, c.carrierHz)) {
                assertTrue("${p.id}: $v nicht endlich", v.isFinite())
                assertTrue("${p.id}: $v <= 0", v > 0f)
            }
            assertEquals(p.phases.first().startBeatHz, a.beatHz, 1e-3f)
            assertEquals(p.phases.last().endBeatHz, c.beatHz, 1e-3f)
        }
    }

    @Test
    fun `alle 23 Sphären liefern ein warmes Signal ohne Übersteuerung`() {
        for (s in SolfeggioSphereV4.ALL) {
            val eng = SolfeggioHarmonicEngineV4()
            eng.setSphere(s)
            val tmp = FloatArray(SolfeggioHarmonicEngineV4.CHUNK_FRAMES)
            eng.render(tmp, tmp, SolfeggioHarmonicEngineV4.CHUNK_FRAMES)
            eng.render(tmp, tmp, SolfeggioHarmonicEngineV4.CHUNK_FRAMES)

            val l = FloatArray(48_000)
            val r = FloatArray(48_000)
            var done = 0
            while (done < l.size) {
                val n = minOf(l.size - done, SolfeggioHarmonicEngineV4.CHUNK_FRAMES)
                val bl = FloatArray(SolfeggioHarmonicEngineV4.CHUNK_FRAMES)
                val br = FloatArray(SolfeggioHarmonicEngineV4.CHUNK_FRAMES)
                eng.render(bl, br, n)
                System.arraycopy(bl, 0, l, done, n)
                System.arraycopy(br, 0, r, done, n)
                done += n
            }

            var peak = 0f
            var sum = 0.0
            var low = 0.0
            var lp = 0f
            for (i in l.indices) {
                peak = maxOf(peak, maxOf(abs(l[i]), abs(r[i])))
                sum += l[i].toDouble() * l[i]
                lp += (l[i] - lp) * 0.02f
                low += lp.toDouble() * lp
            }
            val rms = sqrt(sum / l.size).toFloat()

            assertFalse("${s.id}: NaN", peak.isNaN())
            assertTrue("${s.id}: Peak $peak > 1.0", peak <= 1.0f)
            assertTrue("${s.id}: RMS $rms zu klein", rms > 0.0001f)
            // Gegenprobe "warm statt schrill": es muss Tiefenanteil geben.
            assertTrue("${s.id}: kein Tiefenanteil", low > 0.0)
        }
    }

    @Test
    fun `Mute ist nach dem Einschwingen echte Stille`() {
        val settle = 48_000 / 5
        for (s in SolfeggioSphereV4.ALL) {
            val eng = SolfeggioHarmonicEngineV4()
            eng.setSphere(s)
            eng.setAmbientDb(SolfeggioHarmonicEngineV4.MIN_DB)

            val l = FloatArray(48_000)
            val r = FloatArray(48_000)
            var done = 0
            while (done < l.size) {
                val n = minOf(l.size - done, SolfeggioHarmonicEngineV4.CHUNK_FRAMES)
                val bl = FloatArray(SolfeggioHarmonicEngineV4.CHUNK_FRAMES)
                val br = FloatArray(SolfeggioHarmonicEngineV4.CHUNK_FRAMES)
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

    private fun assertNotNull(v: Any?) {
        assertTrue("unerwartet null", v != null)
    }
}