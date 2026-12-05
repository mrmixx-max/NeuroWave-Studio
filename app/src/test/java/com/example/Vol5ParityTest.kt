package com.example

import com.example.audio.DarkSpaceDroneEngineV5
import com.example.audio.DarkSpaceDroneV5
import com.example.audio.DarkSpaceSampleAdapterV5
import com.example.audio.PresetsV5Data
import com.example.data.BuiltInBrainwavePrograms
import com.example.model.PackPrograms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

/** Vol. 5 - Verifikations-Gate fuer die Android-Seite. */
class Vol5ParityTest {

    @Test
    fun `es gibt genau 23 Drones und 30 Presets`() {
        assertEquals(23, DarkSpaceDroneV5.ALL.size)
        assertEquals(30, PresetsV5Data.ALL.size)
    }

    @Test
    fun `jede Topologie ist eindeutig`() {
        val t = DarkSpaceDroneV5.ALL.map { it.topology }
        assertEquals("doppelte Topologien", t.size, t.toSet().size)
    }

    @Test
    fun `die Phasensummen ergeben die Gesamtdauer`() {
        for (p in PresetsV5Data.ALL) {
            val s = p.phases.sumOf { it.durationMinutes.toDouble() }.toFloat()
            assertEquals("${p.id}: Phasensumme", p.totalMinutes, s, 0.001f)
            assertTrue("${p.id}: keine Dauer", s > 0f)
        }
    }

    @Test
    fun `keine Tagline ist laenger als 60 Zeichen`() {
        for (p in PresetsV5Data.ALL) {
            assertTrue("${p.id}: ${p.tagline.length}", p.tagline.length <= 60)
            assertTrue("${p.id}: ${p.taglineEn.length}", p.taglineEn.length <= 60)
        }
    }

    @Test
    fun `alle 30 Presets stehen in der Bibliothek`() {
        val ids = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (p in PresetsV5Data.ALL) assertTrue("${p.id} fehlt", "v5_${p.id}" in ids)
        assertEquals(157, PackPrograms.ALL.size)
        assertEquals(189, BuiltInBrainwavePrograms.all.size)
    }

    @Test
    fun `evaluatePhase an drei Zeitpunkten`() {
        for (p in PresetsV5Data.ALL) {
            val t = p.totalSeconds
            val a = p.evaluatePhase(0f)
            val b = p.evaluatePhase(t * 0.5f)
            val c = p.evaluatePhase(t)
            for (v in listOf(a.beatHz, a.carrierHz, b.beatHz, b.carrierHz, c.beatHz, c.carrierHz)) {
                assertTrue("${p.id}: $v", v.isFinite() && v > 0f)
            }
            assertEquals(p.phases.first().startBeatHz, a.beatHz, 1e-3f)
            assertEquals(p.phases.last().endBeatHz, c.beatHz, 1e-3f)
        }
    }

    @Test
    fun `alle 23 Drones liefern ein dunkles Signal ohne Uebersteuerung`() {
        for (d in DarkSpaceDroneV5.ALL) {
            val e = DarkSpaceDroneEngineV5()
            e.setSphere(d)
            val tmp = FloatArray(DarkSpaceDroneEngineV5.CHUNK_FRAMES)
            val tmp2 = FloatArray(DarkSpaceDroneEngineV5.CHUNK_FRAMES)
            e.render(tmp, tmp2, DarkSpaceDroneEngineV5.CHUNK_FRAMES)
            e.render(tmp, tmp2, DarkSpaceDroneEngineV5.CHUNK_FRAMES)

            val l = FloatArray(48_000)
            val r = FloatArray(48_000)
            var done = 0
            while (done < l.size) {
                val n = minOf(l.size - done, DarkSpaceDroneEngineV5.CHUNK_FRAMES)
                val bl = FloatArray(DarkSpaceDroneEngineV5.CHUNK_FRAMES)
                val br = FloatArray(DarkSpaceDroneEngineV5.CHUNK_FRAMES)
                e.render(bl, br, n)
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
            val rms = sqrt(sum / l.size).toFloat()
            assertFalse("${d.id}: NaN", peak.isNaN())
            assertTrue("${d.id}: Peak $peak > 1.0", peak <= 1.0f)
            assertTrue("${d.id}: RMS $rms zu klein", rms > 0.0001f)
        }
    }

    @Test
    fun `Mute ist nach dem Einschwingen echte Stille`() {
        val settle = 48_000 / 5
        for (d in DarkSpaceDroneV5.ALL) {
            val e = DarkSpaceDroneEngineV5()
            e.setSphere(d)
            e.setAmbientDb(DarkSpaceDroneEngineV5.MIN_DB)
            val l = FloatArray(48_000)
            val r = FloatArray(48_000)
            var done = 0
            while (done < l.size) {
                val n = minOf(l.size - done, DarkSpaceDroneEngineV5.CHUNK_FRAMES)
                val bl = FloatArray(DarkSpaceDroneEngineV5.CHUNK_FRAMES)
                val br = FloatArray(DarkSpaceDroneEngineV5.CHUNK_FRAMES)
                e.render(bl, br, n)
                System.arraycopy(bl, 0, l, done, n)
                System.arraycopy(br, 0, r, done, n)
                done += n
            }
            var peak = 0f
            for (i in settle until l.size) peak = maxOf(peak, maxOf(abs(l[i]), abs(r[i])))
            assertEquals("${d.id}: Mute-Peak $peak", 0f, peak, 0f)
        }
    }

    @Test
    fun `jedes Vol-5-Programm traegt seine Klangsphaere`() {
        val programme = BuiltInBrainwavePrograms.all.filter { it.id.startsWith(PackPrograms.V5_PREFIX) }
        assertEquals("Vol.-5-Programme in der Bibliothek", 30, programme.size)
        for (p in programme) {
            assertTrue(
                "${p.id}: Sphaerenindex fehlt",
                p.droneSphereIndex in 1..DarkSpaceDroneV5.ALL.size
            )
        }
        // 1:1 gegen die Datenquelle
        for (preset in PresetsV5Data.ALL) {
            val programm = programme.firstOrNull { it.id == PackPrograms.V5_PREFIX + preset.id }
                ?: error("${preset.id}: nicht in der Bibliothek")
            assertEquals(
                "${preset.id}: Sphaerenindex",
                preset.sphere.ordinal + 1,
                programm.droneSphereIndex
            )
        }
    }

    @Test
    fun `der Sample-Adapter liefert fuer jede Sphaere ein Signal`() {
        val adapter = DarkSpaceSampleAdapterV5(48_000)
        for (sphere in DarkSpaceDroneV5.ALL) {
            adapter.setSphere(sphere)
            adapter.setAmbientMuted(false)
            adapter.setAmbientDb(0f)
            var summe = 0.0
            var endlich = true
            repeat(96_000) {
                adapter.nextSample()
                summe += abs(adapter.outL.toDouble())
                if (!adapter.outL.isFinite() || !adapter.outR.isFinite()) endlich = false
            }
            assertTrue("${sphere.id}: Zugriff auf die Sphaere", adapter.currentSphere == sphere)
            assertTrue("${sphere.id}: kein Signal", summe > 1e-6)
            assertTrue("${sphere.id}: kein endliches Signal", endlich)
        }
    }
}
