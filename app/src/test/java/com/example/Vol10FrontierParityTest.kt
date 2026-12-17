package com.example

import com.example.audio.DivineSphereV6
import com.example.audio.DarkSpaceDroneV5
import com.example.data.BuiltInBrainwavePrograms
import com.example.model.ChakraAndKundaliniPresetsV12
import com.example.model.CognitionAndIdeasPresetsV11
import com.example.model.DivineAndExecutivePresetsV9
import com.example.model.EverydayMasteryPresetsV8
import com.example.model.FrontierMasteryPresetsV10
import com.example.model.HermeticPresetsV1
import com.example.model.Lang
import com.example.model.MoodAndPremiumPresetsV15
import com.example.model.PackPrograms
import com.example.model.ProgramCategory
import com.example.model.SchoolAndStudyPresetsV13
import com.example.model.WritingAndCodingPresetsV14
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
        assertEquals(433, builtInIds.size)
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
    fun `vol 11 has 24 unique bilingual presets for intelligence and new ideas`() {
        val v11 = CognitionAndIdeasPresetsV11.all
        assertEquals(24, v11.size)
        assertEquals(12, v11.count { it.category == ProgramCategory.COGNITION })
        assertEquals(12, v11.count { it.category == ProgramCategory.CREATIVITY })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v11) {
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
    fun `vol 11 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_cognition_ideas_v11.rs"),
            File("../windows/NeuroWave/app/src/presets_cognition_ideas_v11.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_cognition_ideas_v11.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = CognitionAndIdeasPresetsV11.all.map { it.id }

        assertEquals("Vol. 11 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = CognitionAndIdeasPresetsV11.all.sumOf { it.stages.size }
        assertEquals("Vol. 11 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 12 has 28 unique bilingual presets for chakras and kundalini`() {
        val v12 = ChakraAndKundaliniPresetsV12.all
        assertEquals(28, v12.size)
        assertEquals(28, v12.count { it.category == ProgramCategory.CHAKRA })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v12) {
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
    fun `vol 12 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_chakra_kundalini_v12.rs"),
            File("../windows/NeuroWave/app/src/presets_chakra_kundalini_v12.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_chakra_kundalini_v12.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = ChakraAndKundaliniPresetsV12.all.map { it.id }

        assertEquals("Vol. 12 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = ChakraAndKundaliniPresetsV12.all.sumOf { it.stages.size }
        assertEquals("Vol. 12 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 13 has 24 unique bilingual presets for school and university study`() {
        val v13 = SchoolAndStudyPresetsV13.all
        assertEquals(24, v13.size)
        assertEquals(24, v13.count { it.category == ProgramCategory.LEARNING })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v13) {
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
    fun `vol 13 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_school_study_v13.rs"),
            File("../windows/NeuroWave/app/src/presets_school_study_v13.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_school_study_v13.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = SchoolAndStudyPresetsV13.all.map { it.id }

        assertEquals("Vol. 13 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = SchoolAndStudyPresetsV13.all.sumOf { it.stages.size }
        assertEquals("Vol. 13 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 14 has 24 unique bilingual presets for writing and programming`() {
        val v14 = WritingAndCodingPresetsV14.all
        assertEquals(24, v14.size)
        assertEquals(12, v14.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(12, v14.count { it.category == ProgramCategory.FOCUS })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v14) {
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
    fun `vol 14 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_writing_coding_v14.rs"),
            File("../windows/NeuroWave/app/src/presets_writing_coding_v14.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_writing_coding_v14.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = WritingAndCodingPresetsV14.all.map { it.id }

        assertEquals("Vol. 14 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = WritingAndCodingPresetsV14.all.sumOf { it.stages.size }
        assertEquals("Vol. 14 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 15 has 32 unique bilingual presets for good mood and premium suites`() {
        val v15 = MoodAndPremiumPresetsV15.all
        assertEquals(32, v15.size)
        assertEquals(16, v15.count { it.category == ProgramCategory.MOOD })
        assertEquals(4, v15.count { it.category == ProgramCategory.ENERGY })
        assertEquals(4, v15.count { it.category == ProgramCategory.FLOW })
        assertEquals(4, v15.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, v15.count { it.category == ProgramCategory.EQUILIBRIUM })
        assertEquals(2, v15.count { it.category == ProgramCategory.EXECUTIVE })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v15) {
            assertTrue("Missing from BuiltInBrainwavePrograms: ${preset.id}", preset.id in builtInSet)
            assertTrue("DE name blank: ${preset.id}", preset.name(Lang.DE).isNotBlank())
            assertTrue("EN name blank: ${preset.id}", preset.name(Lang.EN).isNotBlank())
            assertNotEquals("Name identical in DE/EN: ${preset.id}", preset.name(Lang.DE), preset.name(Lang.EN))
            assertTrue("DE desc blank: ${preset.id}", preset.description(Lang.DE).isNotBlank())
            assertTrue("EN desc blank: ${preset.id}", preset.description(Lang.EN).isNotBlank())
            assertNotEquals("Desc identical in DE/EN: ${preset.id}", preset.description(Lang.DE), preset.description(Lang.EN))
            assertTrue("Stages >= 3 expected: ${preset.id}", preset.stages.size >= 3)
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
    fun `vol 15 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_mood_premium_v15.rs"),
            File("../windows/NeuroWave/app/src/presets_mood_premium_v15.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_mood_premium_v15.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = MoodAndPremiumPresetsV15.all.map { it.id }

        assertEquals("Vol. 15 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = MoodAndPremiumPresetsV15.all.sumOf { it.stages.size }
        assertEquals("Vol. 15 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `all 19 categories are populated and sum cleanly to 433`() {
        assertEquals(19, ProgramCategory.entries.size)
        val byCat = BuiltInBrainwavePrograms.all.groupingBy { it.category }.eachCount()
        assertEquals(19, byCat.size)
        assertEquals(24, byCat[ProgramCategory.FRONTIER])
        assertEquals(28, byCat[ProgramCategory.CHAKRA])
        assertEquals(20, byCat[ProgramCategory.HEALTH])
        assertEquals(8, byCat[ProgramCategory.DIGITAL_DETOX])
        assertEquals(49, byCat[ProgramCategory.GOETTLICH])
        assertEquals(27, byCat[ProgramCategory.EXECUTIVE])
        assertTrue("COGNITION should include Vol. 11 (+12)", (byCat[ProgramCategory.COGNITION] ?: 0) >= 16)
        assertTrue("CREATIVITY should include Vol. 11 (+12) & Vol. 14 (+12)", (byCat[ProgramCategory.CREATIVITY] ?: 0) >= 32)
        assertTrue("FOCUS should include Vol. 14 (+12)", (byCat[ProgramCategory.FOCUS] ?: 0) >= 24)
        assertTrue("LEARNING should include Vol. 13 (+24)", (byCat[ProgramCategory.LEARNING] ?: 0) >= 35)
        assertTrue("MOOD should include Vol. 15 (+16)", (byCat[ProgramCategory.MOOD] ?: 0) >= 21)
        assertEquals(
            26 + PackPrograms.ALL.size + HermeticPresetsV1.all.size +
                WellnessAndSignaturePresetsV7.all.size + EverydayMasteryPresetsV8.all.size +
                DivineAndExecutivePresetsV9.all.size + FrontierMasteryPresetsV10.all.size +
                CognitionAndIdeasPresetsV11.all.size + ChakraAndKundaliniPresetsV12.all.size +
                SchoolAndStudyPresetsV13.all.size + WritingAndCodingPresetsV14.all.size +
                MoodAndPremiumPresetsV15.all.size,
            byCat.values.sum()
        )
        assertEquals(433, byCat.values.sum())
    }
}
