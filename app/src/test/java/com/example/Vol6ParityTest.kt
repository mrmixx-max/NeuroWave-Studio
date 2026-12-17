package com.example

import androidx.compose.ui.graphics.Color
import com.example.audio.DivineSphereEngineV6
import com.example.audio.DivineSphereSampleAdapterV6
import com.example.audio.DivineSphereV6
import com.example.audio.DivineSpheresV6Constants
import com.example.audio.PresetsDivineV6
import com.example.data.BuiltInBrainwavePrograms
import com.example.model.Lang
import com.example.model.PackPrograms
import com.example.model.ProgramCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Vol. 6 "Göttlich" / "Divine" — Vollständiges Paritäts- & DSP-Verifikations-Gate (Android/Kotlin).
 *
 * Prüft:
 * - Exakt 36 Göttliche Klangsphären (`DivineSphereV6`) und 36 Göttliche Presets (`PresetsDivineV6`)
 * - 6 Säulen à 6 Sphären & 6 Presets, 1:1 bijektive Kopplung
 * - Alle Topologien eindeutig, zweisprachige Texte (DE & EN) vollständig, Taglines <= 60 Zeichen
 * - `ProgramCategory.GOETTLICH` (DE "Göttlich", EN "Divine", Imperial Gold #F5C97B)
 * - Bibliothek wächst sauber von 147 auf 189 Programme (26 klassisch + 157 Packs/Vol. 3–6 + 6 hermetisch)
 * - `evaluatePhase` an t=0, t=mid, t=end
 * - Alle 36 Sphären in `DivineSphereEngineV6` liefern reines, wohlklingendes Signal (0 < RMS, Peak <= 1.0, kein NaN/Inf)
 * - -60 dB / Mute ergibt nach Einschwingen exakte 0.0-Stille
 * - Equal-Power-Crossfade beim Sphärenwechsel bleibt klickfrei, endlich und innerhalb [-1, 1]
 * - `DivineSphereSampleAdapterV6` ist sample-exakt identisch zu `DivineSphereEngineV6.render`
 */
class Vol6ParityTest {

    @Test
    fun `es gibt genau 52 Klang-Sphaeren in 7 Saeulen und 40 Goettliche Presets in 6 Saeulen`() {
        assertEquals(52, DivineSphereV6.ALL.size)
        assertEquals(52, DivineSphereV6.COUNT)
        assertEquals(40, PresetsDivineV6.ALL.size)
        for (pillar in 1..5) {
            assertEquals("Säule $pillar Sphären", 6, DivineSphereV6.ALL.count { it.pillar == pillar })
            assertEquals("Säule $pillar Presets", 6, PresetsDivineV6.ALL.count { it.pillar == pillar })
        }
        assertEquals("Säule 6 Sphären", 10, DivineSphereV6.ALL.count { it.pillar == 6 })
        assertEquals("Säule 6 Presets", 10, PresetsDivineV6.ALL.count { it.pillar == 6 })
        assertEquals("Säule 7 Fantastische Klangwelten", 12, DivineSphereV6.ALL.count { it.pillar == 7 })
    }

    @Test
    fun `1 zu 1 bijektive Paarung von 40 Presets mit 40 Sphaeren`() {
        val pairedSpheres = PresetsDivineV6.ALL.map { it.sphere }
        assertEquals("Jede Sphäre muss genau einmal gepaart sein", 40, pairedSpheres.toSet().size)
        for (i in 0 until 40) {
            assertEquals(
                "Preset #${i + 1} muss 1:1 mit Sphäre #${i + 1} gepaart sein",
                DivineSphereV6.ALL[i],
                PresetsDivineV6.ALL[i].sphere
            )
            assertEquals(
                "Säule muss übereinstimmen bei #${i + 1}",
                DivineSphereV6.ALL[i].pillar,
                PresetsDivineV6.ALL[i].pillar
            )
        }
    }

    @Test
    fun `jede der 52 Sphaeren hat eine eindeutige Topologie und zweisprachige Metadaten`() {
        val topologies = DivineSphereV6.ALL.map { it.topology }
        assertEquals("Doppelte Topologien in DivineSphereV6", 52, topologies.toSet().size)
        for (s in DivineSphereV6.ALL) {
            assertTrue("${s.name}: hz > 0", s.hz > 0f)
            assertTrue("${s.name}: labelDe", s.label(Lang.DE).isNotBlank())
            assertTrue("${s.name}: labelEn", s.label(Lang.EN).isNotBlank())
            assertTrue("${s.name}: characterDe", s.character(Lang.DE).isNotBlank())
            assertTrue("${s.name}: characterEn", s.character(Lang.EN).isNotBlank())
        }
    }

    @Test
    fun `Kategorie Goettlich hat exakte Labels und Imperial Gold Akzent`() {
        assertEquals("Göttlich", ProgramCategory.GOETTLICH.label(Lang.DE))
        assertEquals("Divine", ProgramCategory.GOETTLICH.label(Lang.EN))
        assertEquals("Göttlich", ProgramCategory.GOETTLICH.short(Lang.DE))
        assertEquals("Divine", ProgramCategory.GOETTLICH.short(Lang.EN))
        assertEquals(Color(0xFFF5C97B), ProgramCategory.GOETTLICH.accentColor)
    }

    @Test
    fun `alle 40 Presets haben gueltige Taglines, Beschreibungen und Phasensummen`() {
        val ids = PresetsDivineV6.ALL.map { it.id }
        assertEquals("Doppelte Preset-IDs", 40, ids.toSet().size)
        for (p in PresetsDivineV6.ALL) {
            assertTrue("${p.id}: titleDe leer", p.titleDe.isNotBlank())
            assertTrue("${p.id}: titleEn leer", p.titleEn.isNotBlank())
            assertTrue("${p.id}: descriptionDe leer", p.descriptionDe.isNotBlank())
            assertTrue("${p.id}: descriptionEn leer", p.descriptionEn.isNotBlank())
            assertTrue("${p.id}: taglineDe (${p.taglineDe.length}) > 60", p.taglineDe.length in 1..60)
            assertTrue("${p.id}: taglineEn (${p.taglineEn.length}) > 60", p.taglineEn.length in 1..60)
            assertTrue("${p.id}: keine Phasen", p.stages.isNotEmpty())
            assertEquals(p.stages.sumOf { it.durationMinutes }, p.totalMinutes)
            assertTrue("${p.id}: totalMinutes > 0", p.totalMinutes > 0)
            for (st in p.stages) {
                assertTrue("${p.id}: startBeatHz > 0", st.startBeatHz > 0f)
                assertTrue("${p.id}: endBeatHz > 0", st.endBeatHz > 0f)
                assertTrue("${p.id}: carrierHz in 40..963", st.carrierHz in 40f..963f)
                assertTrue("${p.id}: duration > 0", st.durationMinutes > 0)
            }
        }
        assertEquals(119, PresetsDivineV6.ALL.sumOf { it.stages.size })
    }

    @Test
    fun `alle 40 Goettlichen Presets sind in der 433-Programm-Bibliothek verankert`() {
        val allPrograms = BuiltInBrainwavePrograms.all
        assertEquals(433, allPrograms.size)
        assertEquals(161, PackPrograms.ALL.size)

        val divinePrograms = allPrograms.filter { it.category == ProgramCategory.GOETTLICH }
        assertEquals(49, divinePrograms.size)

        val byId = allPrograms.associateBy { it.id }
        for (p in PresetsDivineV6.ALL) {
            val prog = byId["v6_${p.id}"]
            assertTrue("Preset v6_${p.id} fehlt in Bibliothek", prog != null)
            assertEquals(ProgramCategory.GOETTLICH, prog!!.category)
            assertEquals(p.sphere.ordinal + 1, prog.divineSphereIndex)
            assertEquals(p.titleDe, prog.name(Lang.DE))
            assertEquals(p.titleEn, prog.name(Lang.EN))
        }
    }

    @Test
    fun `evaluatePhase liefert gueltige SmoothStep-Werte an Start, Mitte und Ende`() {
        for (p in PresetsDivineV6.ALL) {
            val total = p.totalSeconds
            val start = p.evaluatePhase(0f)
            val mid = p.evaluatePhase(total * 0.5f)
            val end = p.evaluatePhase(total)
            for (v in listOf(start.beatHz, start.carrierHz, mid.beatHz, mid.carrierHz, end.beatHz, end.carrierHz)) {
                assertTrue("${p.id}: nicht endlich oder <= 0 ($v)", v.isFinite() && v > 0f)
            }
            assertEquals("${p.id}: Start-Beat", p.stages.first().startBeatHz, start.beatHz, 1e-3f)
            assertEquals("${p.id}: End-Beat", p.stages.last().endBeatHz, end.beatHz, 1e-3f)
        }
    }

    @Test
    fun `alle 52 Klang-Sphaeren liefern ein sauberes Stereo-Signal ohne Clipping oder NaN`() {
        val sr = DivineSpheresV6Constants.SAMPLE_RATE
        val chunk = DivineSpheresV6Constants.CHUNK_FRAMES
        val bl = FloatArray(chunk)
        val br = FloatArray(chunk)

        for (sphere in DivineSphereV6.ALL) {
            val engine = DivineSphereEngineV6(sr)
            engine.setSphere(sphere)
            engine.setAmbientDb(-6.0f)
            // Kurzes Einschwingen (4 Blöcke)
            repeat(4) { engine.render(bl, br, chunk) }

            var peak = 0f
            var sumSqL = 0.0
            var sumSqR = 0.0
            var totalFrames = 0
            // 0.5 Sekunden (24.000 Frames) prüfen
            while (totalFrames < 24_000) {
                engine.render(bl, br, chunk)
                for (i in 0 until chunk) {
                    val l = bl[i]
                    val r = br[i]
                    assertFalse("${sphere.name}: NaN/Inf L", l.isNaN() || l.isInfinite())
                    assertFalse("${sphere.name}: NaN/Inf R", r.isNaN() || r.isInfinite())
                    peak = maxOf(peak, maxOf(abs(l), abs(r)))
                    sumSqL += l.toDouble() * l
                    sumSqR += r.toDouble() * r
                }
                totalFrames += chunk
            }
            val rmsL = sqrt(sumSqL / totalFrames).toFloat()
            val rmsR = sqrt(sumSqR / totalFrames).toFloat()
            assertTrue("${sphere.name}: Peak $peak > 1.0", peak <= 1.0f)
            assertTrue("${sphere.name}: RMS L $rmsL zu leise", rmsL > 0.0005f)
            assertTrue("${sphere.name}: RMS R $rmsR zu leise", rmsR > 0.0005f)
        }
    }

    @Test
    fun `Mute und Minus-60dB ergeben nach Einschwingen echte 0-0 Stille`() {
        val sr = DivineSpheresV6Constants.SAMPLE_RATE
        val chunk = DivineSpheresV6Constants.CHUNK_FRAMES
        val bl = FloatArray(chunk)
        val br = FloatArray(chunk)

        val engine = DivineSphereEngineV6(sr)
        engine.setSphere(DivineSphereV6.KRONEN_SINGULARITAET_963)
        engine.setAmbientDb(DivineSpheresV6Constants.MIN_DB)
        // 300 ms einschwingen lassen (> 15x 20ms Zeitkonstante)
        repeat(30) { engine.render(bl, br, chunk) }
        engine.render(bl, br, chunk)
        var peak = 0f
        for (i in 0 until chunk) {
            peak = maxOf(peak, maxOf(abs(bl[i]), abs(br[i])))
        }
        assertEquals("Bei -60 dB muss echte Stille anliegen", 0f, peak, 0f)

        // Auch explizites setAmbientMuted(true) liefert echte Stille
        engine.setAmbientDb(-6.0f)
        repeat(10) { engine.render(bl, br, chunk) }
        engine.setAmbientMuted(true)
        repeat(30) { engine.render(bl, br, chunk) }
        engine.render(bl, br, chunk)
        var mutePeak = 0f
        for (i in 0 until chunk) {
            mutePeak = maxOf(mutePeak, maxOf(abs(bl[i]), abs(br[i])))
        }
        assertEquals("Bei setAmbientMuted(true) muss echte Stille anliegen", 0f, mutePeak, 0f)
    }

    @Test
    fun `Equal-Power-Crossfade bei Sphaerenwechsel und SampleAdapter-Paritaet`() {
        val sr = DivineSpheresV6Constants.SAMPLE_RATE
        val engine = DivineSphereEngineV6(sr)
        val adapter = DivineSphereSampleAdapterV6(sr)

        engine.setSphere(DivineSphereV6.ASTRAL_SCHACHBRETT_432)
        adapter.setSphere(DivineSphereV6.ASTRAL_SCHACHBRETT_432)
        engine.setAmbientDb(-10f)
        adapter.setAmbientDb(-10f)

        // Wechsel zu einer zweiten Sphäre löst 1,5 s Equal-Power-Crossfade aus
        engine.setSphere(DivineSphereV6.GENESIS_HARFE_639)
        adapter.setSphere(DivineSphereV6.GENESIS_HARFE_639)

        val bl = FloatArray(DivineSpheresV6Constants.CHUNK_FRAMES)
        val br = FloatArray(DivineSpheresV6Constants.CHUNK_FRAMES)
        repeat(8) {
            engine.render(bl, br, DivineSpheresV6Constants.CHUNK_FRAMES)
            for (i in 0 until DivineSpheresV6Constants.CHUNK_FRAMES) {
                adapter.nextSample()
                assertEquals("Adapter L != Engine L", bl[i], adapter.outL, 1e-6f)
                assertEquals("Adapter R != Engine R", br[i], adapter.outR, 1e-6f)
                assertTrue("Crossfade L begrenzt", abs(bl[i]) <= 1.0f && bl[i].isFinite())
                assertTrue("Crossfade R begrenzt", abs(br[i]) <= 1.0f && br[i].isFinite())
            }
        }
        // Auch Crossfade zwischen zwei neuen Säule-VII-Klangwelten prüfen
        engine.setSphere(DivineSphereV6.AURORA_BOREALIS_528)
        adapter.setSphere(DivineSphereV6.AURORA_BOREALIS_528)
        repeat(4) {
            engine.render(bl, br, DivineSpheresV6Constants.CHUNK_FRAMES)
            for (i in 0 until DivineSpheresV6Constants.CHUNK_FRAMES) {
                adapter.nextSample()
                assertEquals("Pillar7 Adapter L != Engine L", bl[i], adapter.outL, 1e-6f)
                assertEquals("Pillar7 Adapter R != Engine R", br[i], adapter.outR, 1e-6f)
            }
        }
        engine.setSphere(DivineSphereV6.ELYSIUM_HORIZONT_528)
        adapter.setSphere(DivineSphereV6.ELYSIUM_HORIZONT_528)
        repeat(4) {
            engine.render(bl, br, DivineSpheresV6Constants.CHUNK_FRAMES)
            for (i in 0 until DivineSpheresV6Constants.CHUNK_FRAMES) {
                adapter.nextSample()
                assertEquals("Pillar7 Xfade Adapter L != Engine L", bl[i], adapter.outL, 1e-6f)
                assertEquals("Pillar7 Xfade Adapter R != Engine R", br[i], adapter.outR, 1e-6f)
                assertTrue("Pillar7 Crossfade L begrenzt", abs(bl[i]) <= 1.0f && bl[i].isFinite())
                assertTrue("Pillar7 Crossfade R begrenzt", abs(br[i]) <= 1.0f && br[i].isFinite())
            }
        }
    }
}
