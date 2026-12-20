package com.example

import com.example.audio.DivineSphereV6
import com.example.audio.DarkSpaceDroneV5
import com.example.data.BuiltInBrainwavePrograms
import com.example.model.AlteredAndTherapyPresetsV16
import com.example.model.ChakraAndKundaliniPresetsV12
import com.example.model.CognitionAndIdeasPresetsV11
import com.example.model.DivineAndExecutivePresetsV9
import com.example.model.EliteOperationsPresetsV20
import com.example.model.EverydayMasteryPresetsV8
import com.example.model.FrontierMasteryPresetsV10
import com.example.model.HermeticPresetsV1
import com.example.model.Lang
import com.example.model.MoodAndPremiumPresetsV15
import com.example.model.PackPrograms
import com.example.model.PrecisionMasteryPresetsV19
import com.example.model.ProfessionalMasteryPresetsV17
import com.example.model.ProgramCategory
import com.example.model.SchoolAndStudyPresetsV13
import com.example.model.SpecialistPresetsV18
import com.example.model.UniqueExpeditionsPresetsV21
import com.example.model.UniqueArchitecturesPresetsV22
import com.example.model.UniquePhenomenaPresetsV23
import com.example.model.UniqueWorldsPresetsV24
import com.example.model.UniqueMilestonesPresetsV25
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
        assertEquals(800, builtInIds.size)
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
    fun `vol 16 has 36 unique bilingual presets for altered states and psychotherapy`() {
        val v16 = AlteredAndTherapyPresetsV16.all
        assertEquals(36, v16.size)
        assertEquals(18, v16.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(18, v16.count { it.category == ProgramCategory.THERAPIE })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v16) {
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
    fun `vol 16 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_altered_therapy_v16.rs"),
            File("../windows/NeuroWave/app/src/presets_altered_therapy_v16.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_altered_therapy_v16.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = AlteredAndTherapyPresetsV16.all.map { it.id }

        assertEquals("Vol. 16 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = AlteredAndTherapyPresetsV16.all.sumOf { it.stages.size }
        assertEquals("Vol. 16 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 17 has 32 unique bilingual professional mastery presets`() {
        val v17 = ProfessionalMasteryPresetsV17.all
        assertEquals(32, v17.size)
        assertEquals(6, v17.count { it.category == ProgramCategory.FOCUS })
        assertEquals(3, v17.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(3, v17.count { it.category == ProgramCategory.LEADERSHIP })
        assertEquals(3, v17.count { it.category == ProgramCategory.FLOW })
        assertEquals(3, v17.count { it.category == ProgramCategory.ENERGY })
        assertEquals(3, v17.count { it.category == ProgramCategory.HEALTH })
        assertEquals(3, v17.count { it.category == ProgramCategory.SLEEP })
        assertEquals(2, v17.count { it.category == ProgramCategory.COGNITION })
        assertEquals(2, v17.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(2, v17.count { it.category == ProgramCategory.LEARNING })
        assertEquals(2, v17.count { it.category == ProgramCategory.EQUILIBRIUM })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v17) {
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
    fun `vol 17 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_professional_v17.rs"),
            File("../windows/NeuroWave/app/src/presets_professional_v17.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_professional_v17.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = ProfessionalMasteryPresetsV17.all.map { it.id }

        assertEquals("Vol. 17 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = ProfessionalMasteryPresetsV17.all.sumOf { it.stages.size }
        assertEquals("Vol. 17 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 18 has 32 unique bilingual specialist presets`() {
        val v18 = SpecialistPresetsV18.all
        assertEquals(32, v18.size)
        assertEquals(3, v18.count { it.category == ProgramCategory.FLOW })
        assertEquals(3, v18.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(3, v18.count { it.category == ProgramCategory.FOCUS })
        assertEquals(3, v18.count { it.category == ProgramCategory.COGNITION })
        assertEquals(3, v18.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(3, v18.count { it.category == ProgramCategory.LEADERSHIP })
        assertEquals(2, v18.count { it.category == ProgramCategory.ENERGY })
        assertEquals(2, v18.count { it.category == ProgramCategory.EQUILIBRIUM })
        assertEquals(2, v18.count { it.category == ProgramCategory.HEALTH })
        assertEquals(4, v18.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(2, v18.count { it.category == ProgramCategory.SLEEP })
        assertEquals(2, v18.count { it.category == ProgramCategory.LEARNING })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v18) {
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
    fun `vol 18 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_specialist_v18.rs"),
            File("../windows/NeuroWave/app/src/presets_specialist_v18.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_specialist_v18.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = SpecialistPresetsV18.all.map { it.id }

        assertEquals("Vol. 18 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = SpecialistPresetsV18.all.sumOf { it.stages.size }
        assertEquals("Vol. 18 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 19 has 32 unique bilingual precision mastery presets`() {
        val v19 = PrecisionMasteryPresetsV19.all
        assertEquals(32, v19.size)
        assertEquals(3, v19.count { it.category == ProgramCategory.FOCUS })
        assertEquals(3, v19.count { it.category == ProgramCategory.COGNITION })
        assertEquals(4, v19.count { it.category == ProgramCategory.SOVEREIGN })
        assertEquals(2, v19.count { it.category == ProgramCategory.LEADERSHIP })
        assertEquals(3, v19.count { it.category == ProgramCategory.DEPTH })
        assertEquals(3, v19.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(2, v19.count { it.category == ProgramCategory.FLOW })
        assertEquals(4, v19.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(2, v19.count { it.category == ProgramCategory.ENERGY })
        assertEquals(2, v19.count { it.category == ProgramCategory.EQUILIBRIUM })
        assertEquals(2, v19.count { it.category == ProgramCategory.HEALTH })
        assertEquals(1, v19.count { it.category == ProgramCategory.SLEEP })
        assertEquals(1, v19.count { it.category == ProgramCategory.LEARNING })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v19) {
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
    fun `vol 19 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_precision_v19.rs"),
            File("../windows/NeuroWave/app/src/presets_precision_v19.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_precision_v19.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = PrecisionMasteryPresetsV19.all.map { it.id }

        assertEquals("Vol. 19 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = PrecisionMasteryPresetsV19.all.sumOf { it.stages.size }
        assertEquals("Vol. 19 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 20 has 35 unique bilingual elite operations presets`() {
        val v20 = EliteOperationsPresetsV20.all
        assertEquals(35, v20.size)
        assertEquals(3, v20.count { it.category == ProgramCategory.FOCUS })
        assertEquals(2, v20.count { it.category == ProgramCategory.SOVEREIGN })
        assertEquals(1, v20.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(2, v20.count { it.category == ProgramCategory.ENERGY })
        assertEquals(2, v20.count { it.category == ProgramCategory.LEADERSHIP })
        assertEquals(3, v20.count { it.category == ProgramCategory.COGNITION })
        assertEquals(2, v20.count { it.category == ProgramCategory.FLOW })
        assertEquals(1, v20.count { it.category == ProgramCategory.LEARNING })
        assertEquals(3, v20.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(3, v20.count { it.category == ProgramCategory.DEPTH })
        assertEquals(3, v20.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(4, v20.count { it.category == ProgramCategory.MEDITATION })
        assertEquals(2, v20.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, v20.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(1, v20.count { it.category == ProgramCategory.EQUILIBRIUM })
        assertEquals(1, v20.count { it.category == ProgramCategory.SLEEP })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v20) {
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
    fun `vol 20 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_elite_v20.rs"),
            File("../windows/NeuroWave/app/src/presets_elite_v20.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_elite_v20.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = EliteOperationsPresetsV20.all.map { it.id }

        assertEquals("Vol. 20 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = EliteOperationsPresetsV20.all.sumOf { it.stages.size }
        assertEquals("Vol. 20 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 21 has 36 unique bilingual expedition presets`() {
        val v21 = UniqueExpeditionsPresetsV21.all
        assertEquals(36, v21.size)
        assertEquals(4, v21.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(4, v21.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(3, v21.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(1, v21.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(2, v21.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(1, v21.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, v21.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(3, v21.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(2, v21.count { it.category == ProgramCategory.DEPTH })
        assertEquals(1, v21.count { it.category == ProgramCategory.MEDITATION })
        assertEquals(2, v21.count { it.category == ProgramCategory.COGNITION })
        assertEquals(1, v21.count { it.category == ProgramCategory.FOCUS })
        assertEquals(1, v21.count { it.category == ProgramCategory.LEARNING })
        assertEquals(1, v21.count { it.category == ProgramCategory.EQUILIBRIUM })
        assertEquals(2, v21.count { it.category == ProgramCategory.ENERGY })
        assertEquals(1, v21.count { it.category == ProgramCategory.FLOW })
        assertEquals(2, v21.count { it.category == ProgramCategory.MOOD })
        assertEquals(2, v21.count { it.category == ProgramCategory.SLEEP })
        assertEquals(1, v21.count { it.category == ProgramCategory.SOVEREIGN })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v21) {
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
            assertTrue("At least one sphere should be assigned: ${preset.id}", preset.divineSphereIndex > 0 || preset.droneSphereIndex > 0)
            assertTrue("Only one sphere should be active at a time: ${preset.id}", !(preset.divineSphereIndex > 0 && preset.droneSphereIndex > 0))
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
    fun `vol 21 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_unique_v21.rs"),
            File("../windows/NeuroWave/app/src/presets_unique_v21.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_unique_v21.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = UniqueExpeditionsPresetsV21.all.map { it.id }

        assertEquals("Vol. 21 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = UniqueExpeditionsPresetsV21.all.sumOf { it.stages.size }
        assertEquals("Vol. 21 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 22 has 36 unique bilingual architectural presets`() {
        val v22 = UniqueArchitecturesPresetsV22.all
        assertEquals(36, v22.size)
        assertEquals(3, v22.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(3, v22.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(3, v22.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(2, v22.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(2, v22.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(1, v22.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, v22.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(3, v22.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(2, v22.count { it.category == ProgramCategory.DEPTH })
        assertEquals(1, v22.count { it.category == ProgramCategory.MEDITATION })
        assertEquals(2, v22.count { it.category == ProgramCategory.COGNITION })
        assertEquals(1, v22.count { it.category == ProgramCategory.FOCUS })
        assertEquals(2, v22.count { it.category == ProgramCategory.LEARNING })
        assertEquals(1, v22.count { it.category == ProgramCategory.EQUILIBRIUM })
        assertEquals(2, v22.count { it.category == ProgramCategory.ENERGY })
        assertEquals(1, v22.count { it.category == ProgramCategory.FLOW })
        assertEquals(2, v22.count { it.category == ProgramCategory.MOOD })
        assertEquals(2, v22.count { it.category == ProgramCategory.SLEEP })
        assertEquals(1, v22.count { it.category == ProgramCategory.SOVEREIGN })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v22) {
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
            assertTrue("At least one sphere should be assigned: ${preset.id}", preset.divineSphereIndex > 0 || preset.droneSphereIndex > 0)
            assertTrue("Only one sphere should be active at a time: ${preset.id}", !(preset.divineSphereIndex > 0 && preset.droneSphereIndex > 0))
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
    fun `vol 22 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_unique_v22.rs"),
            File("../windows/NeuroWave/app/src/presets_unique_v22.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_unique_v22.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = UniqueArchitecturesPresetsV22.all.map { it.id }

        assertEquals("Vol. 22 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = UniqueArchitecturesPresetsV22.all.sumOf { it.stages.size }
        assertEquals("Vol. 22 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 23 has 38 unique bilingual phenomena presets`() {
        val v23 = UniquePhenomenaPresetsV23.all
        assertEquals(38, v23.size)
        assertEquals(3, v23.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(3, v23.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(3, v23.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(2, v23.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(2, v23.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(2, v23.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, v23.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(2, v23.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(2, v23.count { it.category == ProgramCategory.DEPTH })
        assertEquals(2, v23.count { it.category == ProgramCategory.MEDITATION })
        assertEquals(2, v23.count { it.category == ProgramCategory.COGNITION })
        assertEquals(2, v23.count { it.category == ProgramCategory.FOCUS })
        assertEquals(2, v23.count { it.category == ProgramCategory.LEARNING })
        assertEquals(1, v23.count { it.category == ProgramCategory.EQUILIBRIUM })
        assertEquals(2, v23.count { it.category == ProgramCategory.ENERGY })
        assertEquals(1, v23.count { it.category == ProgramCategory.FLOW })
        assertEquals(2, v23.count { it.category == ProgramCategory.MOOD })
        assertEquals(2, v23.count { it.category == ProgramCategory.SLEEP })
        assertEquals(1, v23.count { it.category == ProgramCategory.SOVEREIGN })

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v23) {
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
            assertTrue("At least one sphere should be assigned: ${preset.id}", preset.divineSphereIndex > 0 || preset.droneSphereIndex > 0)
            assertTrue("Only one sphere should be active at a time: ${preset.id}", !(preset.divineSphereIndex > 0 && preset.droneSphereIndex > 0))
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
    fun `vol 23 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_unique_v23.rs"),
            File("../windows/NeuroWave/app/src/presets_unique_v23.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_unique_v23.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = UniquePhenomenaPresetsV23.all.map { it.id }

        assertEquals("Vol. 23 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = UniquePhenomenaPresetsV23.all.sumOf { it.stages.size }
        assertEquals("Vol. 23 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 24 has 40 unique bilingual worlds presets across all 21 categories`() {
        val v24 = UniqueWorldsPresetsV24.all
        assertEquals(40, v24.size)
        assertEquals(3, v24.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(3, v24.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(3, v24.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(2, v24.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(2, v24.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(2, v24.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, v24.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(1, v24.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(1, v24.count { it.category == ProgramCategory.LEADERSHIP })
        assertEquals(1, v24.count { it.category == ProgramCategory.SOVEREIGN })
        assertEquals(2, v24.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(2, v24.count { it.category == ProgramCategory.FOCUS })
        assertEquals(2, v24.count { it.category == ProgramCategory.LEARNING })
        assertEquals(2, v24.count { it.category == ProgramCategory.COGNITION })
        assertEquals(1, v24.count { it.category == ProgramCategory.FLOW })
        assertEquals(1, v24.count { it.category == ProgramCategory.EQUILIBRIUM })
        assertEquals(2, v24.count { it.category == ProgramCategory.DEPTH })
        assertEquals(2, v24.count { it.category == ProgramCategory.ENERGY })
        assertEquals(2, v24.count { it.category == ProgramCategory.MEDITATION })
        assertEquals(2, v24.count { it.category == ProgramCategory.SLEEP })
        assertEquals(2, v24.count { it.category == ProgramCategory.MOOD })
        assertEquals(21, v24.map { it.category }.toSet().size)

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v24) {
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
            assertTrue("At least one sphere should be assigned: ${preset.id}", preset.divineSphereIndex > 0 || preset.droneSphereIndex > 0)
            assertTrue("Only one sphere should be active at a time: ${preset.id}", !(preset.divineSphereIndex > 0 && preset.droneSphereIndex > 0))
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
    fun `vol 24 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_unique_v24.rs"),
            File("../windows/NeuroWave/app/src/presets_unique_v24.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_unique_v24.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = UniqueWorldsPresetsV24.all.map { it.id }

        assertEquals("Vol. 24 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = UniqueWorldsPresetsV24.all.sumOf { it.stages.size }
        assertEquals("Vol. 24 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `vol 25 has 50 unique bilingual milestone presets across all 21 categories`() {
        val v25 = UniqueMilestonesPresetsV25.all
        assertEquals(50, v25.size)
        assertEquals(3, v25.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(4, v25.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(3, v25.count { it.category == ProgramCategory.ALCHEMIE })
        assertEquals(3, v25.count { it.category == ProgramCategory.THERAPIE })
        assertEquals(3, v25.count { it.category == ProgramCategory.CHAKRA })
        assertEquals(3, v25.count { it.category == ProgramCategory.HEALTH })
        assertEquals(2, v25.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(2, v25.count { it.category == ProgramCategory.EXECUTIVE })
        assertEquals(2, v25.count { it.category == ProgramCategory.LEADERSHIP })
        assertEquals(1, v25.count { it.category == ProgramCategory.SOVEREIGN })
        assertEquals(2, v25.count { it.category == ProgramCategory.CREATIVITY })
        assertEquals(2, v25.count { it.category == ProgramCategory.FOCUS })
        assertEquals(3, v25.count { it.category == ProgramCategory.LEARNING })
        assertEquals(2, v25.count { it.category == ProgramCategory.COGNITION })
        assertEquals(2, v25.count { it.category == ProgramCategory.FLOW })
        assertEquals(1, v25.count { it.category == ProgramCategory.EQUILIBRIUM })
        assertEquals(2, v25.count { it.category == ProgramCategory.DEPTH })
        assertEquals(3, v25.count { it.category == ProgramCategory.ENERGY })
        assertEquals(2, v25.count { it.category == ProgramCategory.MEDITATION })
        assertEquals(3, v25.count { it.category == ProgramCategory.SLEEP })
        assertEquals(2, v25.count { it.category == ProgramCategory.MOOD })
        assertEquals(21, v25.map { it.category }.toSet().size)

        val builtInSet = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v25) {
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
            assertTrue("At least one sphere should be assigned: ${preset.id}", preset.divineSphereIndex > 0 || preset.droneSphereIndex > 0)
            assertTrue("Only one sphere should be active at a time: ${preset.id}", !(preset.divineSphereIndex > 0 && preset.droneSphereIndex > 0))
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
    fun `vol 25 Android and Windows Rust presets have 100 percent ID and stage-count parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_unique_v25.rs"),
            File("../windows/NeuroWave/app/src/presets_unique_v25.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_unique_v25.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = UniqueMilestonesPresetsV25.all.map { it.id }

        assertEquals("Vol. 25 ID list mismatch between Android and Windows", kotlinIds, rustIds)

        val rustStageCount = Regex("""S::new\(""").findAll(rustText).count()
        val kotlinStageCount = UniqueMilestonesPresetsV25.all.sumOf { it.stages.size }
        assertEquals("Vol. 25 stage count mismatch between Android and Windows", kotlinStageCount, rustStageCount)
    }

    @Test
    fun `all 21 categories are populated and sum cleanly to 800`() {
        assertEquals(21, ProgramCategory.entries.size)
        val byCat = BuiltInBrainwavePrograms.all.groupingBy { it.category }.eachCount()
        assertEquals(21, byCat.size)
        assertEquals(40, byCat[ProgramCategory.FRONTIER])
        assertEquals(39, byCat[ProgramCategory.CHAKRA])
        assertEquals(33, byCat[ProgramCategory.ALCHEMIE])
        assertEquals(33, byCat[ProgramCategory.THERAPIE])
        assertEquals(38, byCat[ProgramCategory.HEALTH])
        assertEquals(24, byCat[ProgramCategory.DIGITAL_DETOX])
        assertEquals(66, byCat[ProgramCategory.GOETTLICH])
        assertEquals(42, byCat[ProgramCategory.EXECUTIVE])
        assertTrue("COGNITION should include Vol. 11..25 (+2 in Vol. 25)", (byCat[ProgramCategory.COGNITION] ?: 0) >= 37)
        assertTrue("CREATIVITY should include Vol. 11..25 (+2 in Vol. 25)", (byCat[ProgramCategory.CREATIVITY] ?: 0) >= 52)
        assertTrue("FOCUS should include Vol. 14..25 (+2 in Vol. 25)", (byCat[ProgramCategory.FOCUS] ?: 0) >= 47)
        assertTrue("LEARNING should include Vol. 13..25 (+3 in Vol. 25)", (byCat[ProgramCategory.LEARNING] ?: 0) >= 51)
        assertTrue("MOOD should include Vol. 15..25 (+2 in Vol. 25)", (byCat[ProgramCategory.MOOD] ?: 0) >= 31)
        assertEquals(
            26 + PackPrograms.ALL.size + HermeticPresetsV1.all.size +
                WellnessAndSignaturePresetsV7.all.size + EverydayMasteryPresetsV8.all.size +
                DivineAndExecutivePresetsV9.all.size + FrontierMasteryPresetsV10.all.size +
                CognitionAndIdeasPresetsV11.all.size + ChakraAndKundaliniPresetsV12.all.size +
                SchoolAndStudyPresetsV13.all.size + WritingAndCodingPresetsV14.all.size +
                MoodAndPremiumPresetsV15.all.size + AlteredAndTherapyPresetsV16.all.size +
                ProfessionalMasteryPresetsV17.all.size + SpecialistPresetsV18.all.size +
                PrecisionMasteryPresetsV19.all.size + EliteOperationsPresetsV20.all.size +
                UniqueExpeditionsPresetsV21.all.size + UniqueArchitecturesPresetsV22.all.size +
                UniquePhenomenaPresetsV23.all.size + UniqueWorldsPresetsV24.all.size +
                UniqueMilestonesPresetsV25.all.size,
            byCat.values.sum()
        )
        assertEquals(800, byCat.values.sum())
    }
}
