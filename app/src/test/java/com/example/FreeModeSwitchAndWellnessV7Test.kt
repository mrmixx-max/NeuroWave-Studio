package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioEngine
import com.example.data.BuiltInBrainwavePrograms
import com.example.model.CarrierWaveform
import com.example.model.EntrainmentMode
import com.example.model.Lang
import com.example.model.LunarSightCatalog
import com.example.model.ProgramCategory
import com.example.model.WellnessAndSignaturePresetsV7
import com.example.viewmodel.NeuroWaveViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Verifies:
 * 1. Entrainment modes (Binaural, Isochronic, Monaural, Bilateral, Combined), waveform,
 *    softness, and duty cycle are freely switchable live at any time — including mid-program.
 * 2. "Keep my mode" (`lockUserMode`) preserves the user's chosen mode across preset loads.
 * 3. Resetting to program default restores the program's native mode cleanly.
 * 4. Vol. 7 Health & Vitality (14) + Signature (10) presets have complete DE/EN copy,
 *    valid stages, and 100% ID parity with the Windows Rust mirror (`presets_wellness_v7.rs`).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FreeModeSwitchAndWellnessV7Test {

    private fun createViewModel(): NeuroWaveViewModel =
        NeuroWaveViewModel(ApplicationProvider.getApplicationContext<Application>())

    @Test
    fun `live mode switch during active multi-stage program keeps program active and updates engine`() {
        val vm = createViewModel()
        val binauralProgram = WellnessAndSignaturePresetsV7.all
            .first { it.category == ProgramCategory.HEALTH && it.mode == EntrainmentMode.BINAURAL }

        vm.applyBrainwaveProgram(binauralProgram, autoPlay = false)
        assertEquals(binauralProgram.id, vm.uiState.value.activeProgram?.id)
        assertEquals(EntrainmentMode.BINAURAL, vm.uiState.value.mode)

        // Freely switch across ALL 5 modes mid-program without losing the active program
        for (mode in EntrainmentMode.entries) {
            vm.setEntrainmentMode(mode)
            assertEquals("Active program must remain intact on live switch to $mode", binauralProgram.id, vm.uiState.value.activeProgram?.id)
            assertEquals(mode, vm.uiState.value.mode)
            assertEquals(mode, AudioEngine.getParams().mode)
        }

        // Switch back to program default
        vm.resetModeToProgramDefault()
        assertEquals(EntrainmentMode.BINAURAL, vm.uiState.value.mode)
        assertEquals(EntrainmentMode.BINAURAL, AudioEngine.getParams().mode)
    }

    @Test
    fun `lockUserMode preserves user entrainment mode across program and frequency loads`() {
        val vm = createViewModel()
        vm.setEntrainmentMode(EntrainmentMode.ISOCHRONIC)
        vm.setLockUserMode(true)
        assertTrue(vm.uiState.value.lockUserMode)

        // Load a BINAURAL program -> mode must stay ISOCHRONIC
        val binauralProgram = WellnessAndSignaturePresetsV7.all
            .first { it.category == ProgramCategory.HEALTH && it.mode == EntrainmentMode.BINAURAL }
        vm.applyBrainwaveProgram(binauralProgram, autoPlay = false)
        assertEquals(EntrainmentMode.ISOCHRONIC, vm.uiState.value.mode)
        assertEquals(EntrainmentMode.ISOCHRONIC, AudioEngine.getParams().mode)

        // Load a BILATERAL program -> mode must still stay ISOCHRONIC
        val bilateralProgram = WellnessAndSignaturePresetsV7.all
            .first { it.category == ProgramCategory.HEALTH && it.mode == EntrainmentMode.BILATERAL }
        vm.applyBrainwaveProgram(bilateralProgram, autoPlay = false)
        assertEquals(EntrainmentMode.ISOCHRONIC, vm.uiState.value.mode)

        // Load a LunarSight single-frequency preset -> mode must still stay ISOCHRONIC
        val freqPreset = LunarSightCatalog.presets.first { it.recommendedMode != EntrainmentMode.ISOCHRONIC }
        vm.applySingleFrequencyPreset(freqPreset)
        assertEquals(EntrainmentMode.ISOCHRONIC, vm.uiState.value.mode)

        // Unlock -> loading a new program adopts its default mode again
        vm.setLockUserMode(false)
        assertFalse(vm.uiState.value.lockUserMode)
        vm.applyBrainwaveProgram(bilateralProgram, autoPlay = false)
        assertEquals(EntrainmentMode.BILATERAL, vm.uiState.value.mode)
    }

    @Test
    fun `waveform softness and live duty override update AudioEngine params cleanly`() {
        val vm = createViewModel()
        val isoProgram = WellnessAndSignaturePresetsV7.all
            .first { it.category == ProgramCategory.HEALTH && it.mode == EntrainmentMode.ISOCHRONIC }
        vm.applyBrainwaveProgram(isoProgram, autoPlay = false)
        assertFalse(AudioEngine.getParams().overrideStageDutyCycle)

        // Adjust duty cycle live during active program -> override flag turns on
        vm.setIsochronicDutyCycle(0.35f)
        assertTrue(AudioEngine.getParams().overrideStageDutyCycle)
        assertEquals(0.35f, AudioEngine.getParams().isochronicDutyCycle, 0.001f)

        // Adjust softness and waveform freely
        vm.setIsochronicSoftness(0.75f)
        assertEquals(0.75f, AudioEngine.getParams().isochronicSoftness, 0.001f)
        for (wf in CarrierWaveform.entries) {
            vm.setCarrierWaveform(wf)
            assertEquals(wf, AudioEngine.getParams().waveform)
        }
    }

    @Test
    fun `vol 7 presets have 14 health plus 10 signature complete bilingual data and valid stages`() {
        val health = WellnessAndSignaturePresetsV7.all.filter { it.category == ProgramCategory.HEALTH }
        val signature = WellnessAndSignaturePresetsV7.all.filter { it.category != ProgramCategory.HEALTH }
        assertEquals(24, WellnessAndSignaturePresetsV7.all.size)
        assertEquals(14, health.size)
        assertEquals(10, signature.size)

        val builtInIds = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in WellnessAndSignaturePresetsV7.all) {
            assertTrue("Missing from BuiltInBrainwavePrograms: ${preset.id}", preset.id in builtInIds)
            assertTrue("DE name blank: ${preset.id}", preset.name(Lang.DE).isNotBlank())
            assertTrue("EN name blank: ${preset.id}", preset.name(Lang.EN).isNotBlank())
            assertNotEquals("Name not translated: ${preset.id}", preset.name(Lang.DE), preset.name(Lang.EN))
            assertTrue("DE desc blank: ${preset.id}", preset.description(Lang.DE).isNotBlank())
            assertTrue("EN desc blank: ${preset.id}", preset.description(Lang.EN).isNotBlank())
            assertNotEquals("Desc not translated: ${preset.id}", preset.description(Lang.DE), preset.description(Lang.EN))
            assertTrue("Stages empty: ${preset.id}", preset.stages.isNotEmpty())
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
    fun `vol 7 Android and Windows Rust presets have 100 percent ID parity`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_wellness_v7.rs"),
            File("../windows/NeuroWave/app/src/presets_wellness_v7.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_wellness_v7.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = WellnessAndSignaturePresetsV7.all.map { it.id }

        assertEquals("Vol. 7 ID list mismatch between Android and Windows", kotlinIds, rustIds)
    }

    @Test
    fun `vol 8 presets have 32 bilingual programs across all 4 pillars and 100 percent Rust parity`() {
        val v8 = com.example.model.EverydayMasteryPresetsV8.all
        assertEquals(32, v8.size)
        assertEquals(8, v8.count { it.category == ProgramCategory.DIGITAL_DETOX })
        assertEquals(8, v8.count { it.category == ProgramCategory.LEARNING || it.category == ProgramCategory.FOCUS })
        assertEquals(8, v8.count { it.category == ProgramCategory.CREATIVITY || it.category == ProgramCategory.FLOW })
        assertEquals(8, v8.count { it.category == ProgramCategory.SLEEP })

        val builtInIds = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v8) {
            assertTrue("Missing from BuiltInBrainwavePrograms: ${preset.id}", preset.id in builtInIds)
            assertTrue("DE name blank: ${preset.id}", preset.name(Lang.DE).isNotBlank())
            assertTrue("EN name blank: ${preset.id}", preset.name(Lang.EN).isNotBlank())
            assertNotEquals("Name not translated: ${preset.id}", preset.name(Lang.DE), preset.name(Lang.EN))
            assertTrue("DE desc blank: ${preset.id}", preset.description(Lang.DE).isNotBlank())
            assertTrue("EN desc blank: ${preset.id}", preset.description(Lang.EN).isNotBlank())
            assertNotEquals("Desc not translated: ${preset.id}", preset.description(Lang.DE), preset.description(Lang.EN))
            assertTrue("Stages empty: ${preset.id}", preset.stages.isNotEmpty())
            for (st in preset.stages) {
                assertTrue("Duration <= 0 in ${preset.id}", st.durationMinutes > 0)
                assertTrue("Carrier out of bounds in ${preset.id}", st.carrierHz in 40f..963f)
                assertTrue("Start beat out of bounds in ${preset.id}", st.startBeatHz in 0.1f..100f)
                assertTrue("End beat out of bounds in ${preset.id}", st.endBeatHz in 0.1f..100f)
            }
        }

        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_mastery_v8.rs"),
            File("../windows/NeuroWave/app/src/presets_mastery_v8.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_mastery_v8.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = v8.map { it.id }

        assertEquals("Vol. 8 ID list mismatch between Android and Windows", kotlinIds, rustIds)
    }

    @Test
    fun `vol 9 presets have 8 Goettlich plus 8 Executive bilingual programs and 100 percent Rust parity`() {
        val v9 = com.example.model.DivineAndExecutivePresetsV9.all
        assertEquals(16, v9.size)
        assertEquals(8, v9.count { it.category == ProgramCategory.GOETTLICH })
        assertEquals(8, v9.count { it.category == ProgramCategory.EXECUTIVE })

        val builtInIds = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v9) {
            assertTrue("Missing from BuiltInBrainwavePrograms: ${preset.id}", preset.id in builtInIds)
            assertTrue("DE name blank: ${preset.id}", preset.name(Lang.DE).isNotBlank())
            assertTrue("EN name blank: ${preset.id}", preset.name(Lang.EN).isNotBlank())
            assertNotEquals("Name not translated: ${preset.id}", preset.name(Lang.DE), preset.name(Lang.EN))
            assertTrue("DE desc blank: ${preset.id}", preset.description(Lang.DE).isNotBlank())
            assertTrue("EN desc blank: ${preset.id}", preset.description(Lang.EN).isNotBlank())
            assertNotEquals("Desc not translated: ${preset.id}", preset.description(Lang.DE), preset.description(Lang.EN))
            assertTrue("Stages empty: ${preset.id}", preset.stages.isNotEmpty())
            assertTrue("Invalid divineSphereIndex in ${preset.id}", preset.divineSphereIndex in 0..36)
            if (preset.category == ProgramCategory.GOETTLICH) {
                assertTrue("Goettlich preset should pair a Divine Sphere: ${preset.id}", preset.divineSphereIndex in 1..36)
            }
            for (st in preset.stages) {
                assertTrue("Duration <= 0 in ${preset.id}", st.durationMinutes > 0)
                assertTrue("Carrier out of bounds in ${preset.id}", st.carrierHz in 40f..963f)
                assertTrue("Start beat out of bounds in ${preset.id}", st.startBeatHz in 0.1f..100f)
                assertTrue("End beat out of bounds in ${preset.id}", st.endBeatHz in 0.1f..100f)
                assertTrue("Stage label blank in ${preset.id}", st.label.isNotBlank())
            }
        }

        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_imperial_v9.rs"),
            File("../windows/NeuroWave/app/src/presets_imperial_v9.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_imperial_v9.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = v9.map { it.id }

        assertEquals("Vol. 9 ID list mismatch between Android and Windows", kotlinIds, rustIds)
    }

    @Test
    fun `vol 10 presets have 36 Frontier and specialist bilingual programs with 100 percent Rust parity`() {
        val v10 = com.example.model.FrontierMasteryPresetsV10.all
        assertEquals(36, v10.size)
        assertEquals(24, v10.count { it.category == ProgramCategory.FRONTIER })
        assertEquals(12, v10.count { it.category != ProgramCategory.FRONTIER })

        val builtInIds = BuiltInBrainwavePrograms.all.map { it.id }.toSet()
        for (preset in v10) {
            assertTrue("Missing from BuiltInBrainwavePrograms: ${preset.id}", preset.id in builtInIds)
            assertTrue("DE name blank: ${preset.id}", preset.name(Lang.DE).isNotBlank())
            assertTrue("EN name blank: ${preset.id}", preset.name(Lang.EN).isNotBlank())
            assertNotEquals("Name not translated: ${preset.id}", preset.name(Lang.DE), preset.name(Lang.EN))
            assertTrue("DE desc blank: ${preset.id}", preset.description(Lang.DE).isNotBlank())
            assertTrue("EN desc blank: ${preset.id}", preset.description(Lang.EN).isNotBlank())
            assertNotEquals("Desc not translated: ${preset.id}", preset.description(Lang.DE), preset.description(Lang.EN))
            assertTrue("Stages empty: ${preset.id}", preset.stages.isNotEmpty())
            assertTrue("Invalid divineSphereIndex in ${preset.id}", preset.divineSphereIndex in 0..40)
            assertTrue("Invalid droneSphereIndex in ${preset.id}", preset.droneSphereIndex in 0..23)
            for (st in preset.stages) {
                assertTrue("Duration <= 0 in ${preset.id}", st.durationMinutes > 0)
                assertTrue("Carrier out of bounds in ${preset.id}", st.carrierHz in 40f..963f)
                assertTrue("Start beat out of bounds in ${preset.id}", st.startBeatHz in 0.1f..100f)
                assertTrue("End beat out of bounds in ${preset.id}", st.endBeatHz in 0.1f..100f)
                assertTrue("Stage label blank in ${preset.id}", st.label.isNotBlank())
            }
        }

        val candidates = listOf(
            File("windows/NeuroWave/app/src/presets_frontier_v10.rs"),
            File("../windows/NeuroWave/app/src/presets_frontier_v10.rs")
        )
        val rustFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/presets_frontier_v10.rs", rustFile)

        val rustText = rustFile!!.readText()
        val rustIds = Regex("""id:\s*"([^"]+)"""").findAll(rustText).map { it.groupValues[1] }.toList()
        val kotlinIds = v10.map { it.id }

        assertEquals("Vol. 10 ID list mismatch between Android and Windows", kotlinIds, rustIds)
    }
}
