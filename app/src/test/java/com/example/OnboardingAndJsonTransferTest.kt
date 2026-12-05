package com.example

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.PresetRepository
import com.example.model.BrainwavePreset
import com.example.model.DefaultAmbientSound
import com.example.model.EntrainmentMode
import com.example.model.FrequencyStage
import com.example.model.OscilloscopeMode
import com.example.model.ProgramCategory
import com.example.ui.components.OnboardingGuideOverlay
import com.example.ui.theme.NeuroWaveTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.NeuroWaveViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Verifies the interactive Onboarding Guide Overlay (Oscilloscope + Audio Mixer)
 * and file-based JSON export/import serialization for custom BrainwavePresets.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h780dp-xhdpi")
class OnboardingAndJsonTransferTest {

    @get:Rule
    val compose = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    private fun samplePreset(name: String, sphere: Int = 0): BrainwavePreset = BrainwavePreset(
        id = "custom_test_${name.lowercase().replace(" ", "_")}",
        name = name,
        category = ProgramCategory.MEDITATION,
        description = "Testprogramm für JSON-Transfer",
        isCustom = true,
        mode = EntrainmentMode.HYBRID,
        stages = listOf(
            FrequencyStage("st_1", "Einstieg", 5, 12.0f, 7.83f, 200f, 0.50f, false),
            FrequencyStage("st_2", "Kernphase", 15, 7.83f, 5.5f, 174f, 0.45f, true)
        ),
        defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
        defaultCrossfade = 0.25f,
        divineSphereIndex = sphere
    )

    @Test
    fun `onboarding guide navigates steps and synchronizes studio and mixer tabs`() {
        val vm = NeuroWaveViewModel(appContext())
        vm.openOnboardingGuide(0)

        compose.setContent {
            val state by vm.uiState.collectAsState()
            NeuroWaveTheme {
                OnboardingGuideOverlay(uiState = state, viewModel = vm)
            }
        }

        // Step 0: Welcome on Studio tab
        compose.onNodeWithTag("onboarding_overlay").assertIsDisplayed()
        assertEquals(0, vm.uiState.value.onboardingStep)
        assertEquals(AppTab.STUDIO, vm.uiState.value.selectedTab)

        // Advance to Step 1: Live Oscilloscope (still Studio tab) + test interactive mode switch
        compose.onNodeWithTag("onboarding_next_button").performClick()
        compose.waitForIdle()
        assertEquals(1, vm.uiState.value.onboardingStep)
        assertEquals(AppTab.STUDIO, vm.uiState.value.selectedTab)
        compose.onNodeWithTag("onboarding_scope_mode_lissajous").performClick()
        assertEquals(OscilloscopeMode.LISSAJOUS, vm.uiState.value.oscilloscopeConfig.mode)

        // Advance to Step 2: Audio Mixer (switches automatically to MIXER tab) + test live mute toggle
        compose.onNodeWithTag("onboarding_next_button").performClick()
        compose.waitForIdle()
        assertEquals(2, vm.uiState.value.onboardingStep)
        assertEquals(AppTab.MIXER, vm.uiState.value.selectedTab)
        assertFalse(vm.uiState.value.mixer.toneMuted)
        compose.onNodeWithTag("onboarding_mute_track_a").performClick()
        assertTrue(vm.uiState.value.mixer.toneMuted)

        // Advance to Step 3: Crossfader (MIXER tab)
        compose.onNodeWithTag("onboarding_next_button").performClick()
        compose.waitForIdle()
        assertEquals(3, vm.uiState.value.onboardingStep)
        assertEquals(AppTab.MIXER, vm.uiState.value.selectedTab)
        compose.onNodeWithTag("onboarding_crossfader_slider").assertIsDisplayed()

        // Advance to Step 4: Finish step and complete guide
        compose.onNodeWithTag("onboarding_next_button").performClick()
        compose.waitForIdle()
        assertEquals(4, vm.uiState.value.onboardingStep)
        compose.onNodeWithTag("onboarding_finish_button").performClick()
        compose.waitForIdle()

        assertFalse(vm.uiState.value.showOnboardingGuide)
        assertTrue(vm.uiState.value.onboardingCompleted)
    }

    @Test
    fun `single preset json export and parse roundtrip preserves all fields including divine sphere`() {
        val repo = PresetRepository(appContext())
        val original = samplePreset("Astral Test Session", sphere = 14)

        val json = repo.exportProgramToJson(original)
        val parsed = repo.parseProgramsFromJson(json).getOrThrow()

        assertEquals(1, parsed.size)
        val restored = parsed.first()
        assertEquals(original.name, restored.name)
        assertEquals(original.category, restored.category)
        assertEquals(original.mode, restored.mode)
        assertEquals(original.defaultAmbientSound, restored.defaultAmbientSound)
        assertEquals(original.defaultCrossfade, restored.defaultCrossfade, 0.001f)
        assertEquals(14, restored.divineSphereIndex)
        assertEquals(2, restored.stages.size)
        assertTrue(restored.isCustom)
        assertTrue(restored.stages[1].gammaPulseOverlay)
    }

    @Test
    fun `multi preset json bundle export and parse roundtrip handles arrays and bundles`() {
        val repo = PresetRepository(appContext())
        val list = listOf(
            samplePreset("Morgen Fokus", sphere = 0),
            samplePreset("Abend Stille", sphere = 27)
        )

        val bundleJson = repo.exportProgramsToJson(list)
        assertTrue(bundleJson.contains("\"neurowave_presets\""))

        val parsed = repo.parseProgramsFromJson(bundleJson).getOrThrow()
        assertEquals(2, parsed.size)
        assertEquals("Morgen Fokus", parsed[0].name)
        assertEquals("Abend Stille", parsed[1].name)
        assertEquals(27, parsed[1].divineSphereIndex)
    }

    @Test
    fun `malformed json fails gracefully and cache json file export writes readable utf8 file`() {
        val repo = PresetRepository(appContext())
        assertTrue(repo.parseProgramsFromJson("{not valid json").isFailure)
        assertTrue(repo.parseProgramsFromJson("").isFailure)

        val original = samplePreset("Äther Fokus 40Hz")
        val json = repo.exportProgramToJson(original)
        val file = repo.writeJsonToExportsCache(original.name, json).getOrThrow()

        assertTrue(file.exists())
        assertTrue(file.name.endsWith(".json"))
        assertEquals(json, file.readText(Charsets.UTF_8))
    }
}
