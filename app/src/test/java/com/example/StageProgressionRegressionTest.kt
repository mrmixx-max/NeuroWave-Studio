package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioEngine
import com.example.audio.DarkSpaceDroneV5
import com.example.audio.DivineSphereV6
import com.example.data.BuiltInBrainwavePrograms
import com.example.viewmodel.NeuroWaveViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Regression test verifying that NO built-in program gets trapped endlessly on stage 1:
 * - All 433 built-in programs are multi-stage (>= 2 stages) with positive durations and unique stage IDs.
 * - Loading any program after enabling manual infinite mode clears `isInfinite` in both UI state and AudioEngine.
 * - Switching from Program A to Program B updates AudioEngine status cleanly to Program B's stage 0.
 * - Windows `app.rs` `load_program` resets `infinite = false` and `ramp_enabled = false`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StageProgressionRegressionTest {

    @Test
    fun `all 433 built-in programs have multiple valid stages and unique stage IDs`() {
        val programs = BuiltInBrainwavePrograms.all
        assertEquals(433, programs.size)
        for (p in programs) {
            assertTrue("Program ${p.id} has fewer than 2 stages (${p.stages.size})", p.stages.size >= 2)
            val stageIds = p.stages.map { it.id }
            assertEquals("Duplicate stage IDs in ${p.id}: $stageIds", stageIds.size, stageIds.toSet().size)
            assertTrue("divineSphereIndex out of range in ${p.id}", p.divineSphereIndex in 0..DivineSphereV6.COUNT)
            assertTrue("droneSphereIndex out of range in ${p.id}", p.droneSphereIndex in 0..DarkSpaceDroneV5.ALL.size)
            for (st in p.stages) {
                assertTrue("Stage ${st.id} in ${p.id} has duration <= 0", st.durationMinutes > 0)
                assertTrue("Stage ${st.id} in ${p.id} has startBeatHz out of bounds", st.startBeatHz in 0.1f..100f)
                assertTrue("Stage ${st.id} in ${p.id} has endBeatHz out of bounds", st.endBeatHz in 0.1f..100f)
                assertTrue("Stage ${st.id} in ${p.id} has carrierHz out of bounds", st.carrierHz in 40f..963f)
            }
        }
    }

    @Test
    fun `applying multi-stage program clears infinite mode and initializes AudioEngine to stage 0`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = NeuroWaveViewModel(app)

        // Enable endless manual mode first (regression trigger)
        vm.setTimerDuration(minutes = 30, infinite = true)
        assertTrue(vm.uiState.value.timerConfig.isInfinite)
        assertTrue(AudioEngine.status.value.isInfinite)

        val moodProgram = BuiltInBrainwavePrograms.all.first { it.id == "v15_mood_strahlende_lebensfreude" }
        vm.applyBrainwaveProgram(moodProgram, autoPlay = false, navigateToStudio = true)

        val state = vm.uiState.value
        val status = AudioEngine.status.value
        assertFalse("Timer isInfinite must be cleared after loading a program", state.timerConfig.isInfinite)
        assertFalse("AudioEngine status.isInfinite must be false for multi-stage program", status.isInfinite)
        assertEquals(moodProgram.id, state.activeProgram?.id)
        assertEquals(moodProgram.stages.size, status.totalStages)
        assertEquals(moodProgram.totalDurationMinutes * 60L, status.totalDurationSeconds)
        assertEquals(moodProgram.totalDurationMinutes * 60L, status.remainingSeconds)
        assertEquals(0, status.activeStageIndex)
        assertEquals(moodProgram.stages.first().label, status.activeStageLabel)
        assertEquals(moodProgram.stages.first().startBeatHz, status.activeBeatHz, 0.01f)
        assertEquals(moodProgram.stages.first().carrierHz, status.activeCarrierHz, 0.01f)
    }

    @Test
    fun `switching directly between programs updates AudioEngine stage telemetry immediately`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = NeuroWaveViewModel(app)

        val progA = BuiltInBrainwavePrograms.all.first { it.id == "v15_mood_gute_laune_sofort" }
        val progB = BuiltInBrainwavePrograms.all.first { it.id == "v15_mood_strahlende_lebensfreude" }

        vm.applyBrainwaveProgram(progA, autoPlay = false)
        assertEquals(progA.stages.size, AudioEngine.status.value.totalStages)
        assertEquals(progA.stages.first().label, AudioEngine.status.value.activeStageLabel)

        vm.applyBrainwaveProgram(progB, autoPlay = false)
        val statusB = AudioEngine.status.value
        assertEquals(progB.stages.size, statusB.totalStages)
        assertEquals(progB.totalDurationMinutes * 60L, statusB.totalDurationSeconds)
        assertEquals(progB.stages.first().label, statusB.activeStageLabel)
        assertEquals(0, statusB.activeStageIndex)
        assertFalse(statusB.isInfinite)
    }

    @Test
    fun `windows load_program clears timer infinite and ramp_enabled flags`() {
        val candidates = listOf(
            File("windows/NeuroWave/app/src/app.rs"),
            File("../windows/NeuroWave/app/src/app.rs")
        )
        val rustApp = candidates.firstOrNull { it.exists() }
        assertNotNull("Could not locate windows/NeuroWave/app/src/app.rs", rustApp)
        val text = rustApp!!.readText()
        val loadBlock = text.substringAfter("fn load_program(&mut self, id: &str)")
            .substringBefore("fn load_frequency_preset")
        assertTrue(
            "Windows load_program must reset self.settings.timer.infinite = false",
            loadBlock.contains("self.settings.timer.infinite = false;")
        )
        assertTrue(
            "Windows load_program must reset self.settings.timer.ramp_enabled = false",
            loadBlock.contains("self.settings.timer.ramp_enabled = false;")
        )
    }
}
