package com.example

import com.example.audio.DarkSpaceDroneV5
import com.example.audio.DivineSphereV6
import com.example.model.DefaultAmbientSound
import com.example.model.EntrainmentMode
import com.example.model.FrequencyStage
import com.example.model.Lang
import com.example.model.ProgramCategory
import com.example.model.Strings
import com.example.viewmodel.EditorTemplate
import com.example.viewmodel.ProgramEditorDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM unit tests for the upgraded Program Editor draft model, templates,
 * full frequency bounds (0.1–100 Hz beat, 40–963 Hz carrier), and Vol. 5/6 sphere preservation.
 */
class EditorLogicTest {

    @Test
    fun draftPreservesFullFrequencyRangeAndVol5Vol6Spheres() {
        val draft = ProgramEditorDraft(
            editingId = "custom_test_1",
            name = "Epsilon-to-HyperGamma 963",
            category = ProgramCategory.MEDITATION,
            description = "Full spectrum custom test program.",
            mode = EntrainmentMode.HYBRID,
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = -0.25f,
            divineSphereIndex = DivineSphereV6.COUNT, // 40th sphere!
            droneSphereIndex = DarkSpaceDroneV5.ALL.size, // 23rd drone!
            stages = listOf(
                FrequencyStage("s1", "Epsilon Deep", 10, 0.1f, 0.4f, 40f, 0.50f, gammaPulseOverlay = false),
                FrequencyStage("s2", "Hyper-Gamma 963", 15, 40.0f, 100.0f, 963f, 0.42f, gammaPulseOverlay = true)
            )
        )

        val preset = draft.toBrainwavePreset(strings = Strings.EN)
        assertEquals("custom_test_1", preset.id)
        assertEquals(DivineSphereV6.COUNT, preset.divineSphereIndex)
        assertEquals(DarkSpaceDroneV5.ALL.size, preset.droneSphereIndex)
        assertEquals(2, preset.stages.size)
        assertEquals(0.1f, preset.stages[0].startBeatHz, 0.001f)
        assertEquals(40f, preset.stages[0].carrierHz, 0.001f)
        assertEquals(100.0f, preset.stages[1].endBeatHz, 0.001f)
        assertEquals(963f, preset.stages[1].carrierHz, 0.001f)
        assertTrue(preset.stages[1].gammaPulseOverlay)

        // Save-as-copy overrides the id while preserving every parameter
        val copy = draft.toBrainwavePreset(idOverride = "custom_copy_2", strings = Strings.DE)
        assertEquals("custom_copy_2", copy.id)
        assertEquals(DivineSphereV6.COUNT, copy.divineSphereIndex)
        assertEquals(DarkSpaceDroneV5.ALL.size, copy.droneSphereIndex)
    }

    @Test
    fun allEditorTemplatesProduceValidBilingualDrafts() {
        for (lang in listOf(Lang.DE, Lang.EN)) {
            for (tpl in EditorTemplate.entries) {
                assertTrue("Template label blank for $tpl/$lang", tpl.label(lang).isNotBlank())
                val d = tpl.createDraft(lang)
                assertTrue("Draft name blank for $tpl/$lang", d.name.isNotBlank())
                assertTrue("Draft has no stages for $tpl/$lang", d.stages.isNotEmpty())
                d.stages.forEach { st ->
                    assertTrue(st.startBeatHz in 0.1f..100f)
                    assertTrue(st.endBeatHz in 0.1f..100f)
                    assertTrue(st.carrierHz in 40f..963f)
                    assertTrue(st.durationMinutes in 1..120)
                }
            }
        }
    }

    @Test
    fun defaultAmbientSoundHasEnglishAndGermanLabels() {
        DefaultAmbientSound.entries.forEach { amb ->
            assertTrue(amb.displayName.isNotBlank())
            assertTrue(amb.displayNameEn.isNotBlank())
        }
    }
}
