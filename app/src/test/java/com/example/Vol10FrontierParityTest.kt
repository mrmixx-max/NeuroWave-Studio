package com.example

import com.example.audio.DivineSphereV6
import com.example.audio.DarkSpaceDroneV5
import com.example.data.BuiltInBrainwavePrograms
import com.example.model.DivineAndExecutivePresetsV9
import com.example.model.EverydayMasteryPresetsV8
import com.example.model.FrontierMasteryPresetsV10
import com.example.model.HermeticPresetsV1
import com.example.model.Lang
import com.example.model.PackPrograms
import com.example.model.ProgramCategory
import com.example.model.WellnessAndSignaturePresetsV7
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Pure JVM parity verification for Vol. 10 Neuro-Lab & Frontier Mastery
 * and full 289-program / 18-category Android ↔ Windows Rust parity.
 */
class Vol10FrontierParityTest {

    @Test
    fun `vol 10 has 36 unique bilingual presets across Frontier and specialist categories`() {
        val v10 = FrontierMasteryPresetsV10.all
        assertEquals(36, v10.size)
        assertEquals(24, v10.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(12, v10.count { it.category != ProgramCategory.FRONTIER })

        val builtInIds = BuiltInBrainwavePrograms.all.map { it.id }
        assertEquals(301, builtInIds.size)
        assertEquals("Duplicate IDs detected in BuiltInBrainwavePrograms", builtInIds.size, builtInIds.toSet().size)

        val builtInSet = builtInIds.toSet()
        for (preset in v10) {
            assertTrue("Missing from BuiltInBrainwavePrograms: ${preset.id}", preset.id in builtInSet)
            assertTrue("DE name blank: ${preset.id}", preset.name(Lang.DE).isNotBlank())
            assertTrue("EN name blank: ${preset.id}", preset.name(Lang.EN).isNotBlank())
            assertNotEquals("Name identical in DE/EN: ${preset.id}", preset.name(Lang.DE), preset.name(Lang.EN))
            assertTrue("DE desc blank: ${preset.id}", preset.description(Lang.DE).isNotBlank())
            assertTrue("EN desc blank: ${preset.id}", preset.description(Lang.EN).isNotBlank())
            assertNotEquals("Desc identical in DE/EN: ${preset.id}", preset.description(Lang.DE), preset.description(Lang.EN))
            assertTrue("Stages empty: ${preset.id}", preset.stages.isNotEmpty())
            assertTrue("divineSphereIndex out of range: ${preset.id}", preset.divineSphereIndex in 0..DivineSphereV6.COUNT)
            assertTrue("droneSphereIndex out of range: ${preset.id}", preset.droneSphereIndex in 0..DarkSpaceDroneV5.ALL.size)
            for (st in preset.stages) {
                assertTrue("Duration <= 0 in ${preset.id}", st.durationMinutes > 0)
                assertTrue("Carrier out of bounds in ${preset.id}", st.carrierHz in 40f..963f)
                assertTrue("Start beat out of bounds in ${preset.id}", st.startBeatHz in 0.1f..100f)
                assertTrue("End beat out of bounds in ${preset.id}", st.endBeatHz in 0.1f..100f)
                assertTrue("Stage label blank in ${preset.id}", st.label.isNotBlank())
            }
        }
    }

    @Test
    fun `vol 10 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_frontier_v10.rs"),
            File("../windows/NeuroWave/app/src/presets_frontier_v10.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_frontier_v10.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = FrontierMasteryPresetsV10.all.map { it.id }

        assertEquals("Vol. 10 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = FrontierMasteryPresetsV10.all.sumOf { it.stages.size }
        assertEquals("Vol. 10 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `all 18 categories are populated and sum cleanly to 301`() {
        assertEquals(18, ProgramCategory.entries.size)
        val byCat = BuiltInBrainwavePrograms.all.groupingBy { it.category }.eachCount()
        assertEquals(18, byCat.size)
        assertEquals(24, byCat[ProgramCategory.FRONTIER])
        assertEquals(16, byCat[ProgramCategory.HEALTH])
        assertEquals(8, byCat[ProgramCategory.DIGITAL_DETOX])
        assertEquals(49, byCat[ProgramCategory.GOETTLICH])
        assertEquals(25, byCat[ProgramCategory.EXECUTIVE])
        assertEquals(
            26 + PackPrograms.ALL.size + HermeticPresetsV1.all.size +
                WellnessAndSignaturePresetsV7.all.size + EverydayMasteryPresetsV8.all.size +
                DivineAndExecutivePresetsV9.all.size + FrontierMasteryPresetsV10.all.size,
            byCat.values.sum()
        )
        assertEquals(301, byCat.values.sum())
    }
}
