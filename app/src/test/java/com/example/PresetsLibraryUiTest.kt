package com.example

import android.app.Application
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.PresetPacksContent
import com.example.ui.screens.PresetsLibraryScreen
import com.example.ui.theme.NeuroWaveTheme
import com.example.viewmodel.NeuroWaveViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Prueft die Preset-Bibliothek auf einem 360-dp-Telefon — also genau der Breite,
 * auf der die drei Untermodus-Schalter zuvor abgeschnitten wurden.
 *
 * Laeuft mit Robolectric auf der JVM, ohne Emulator.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h1470dp-xhdpi")
class PresetsLibraryUiTest {

    @get:Rule
    val compose = createComposeRule()

    /**
     * Wartet, bis der Text dargestellt wird: abwechselnd Prüfung und Leerlauf der Test-Oberfläche.
     * Bewusst ohne `waitUntil` und ohne Thread.sleep: Unter Robolectric auf JDK 21 wirft das
     * Pollen mit Thread.sleep NoClassDefFoundError (jdk.internal.event.ThreadSleepEvent).
     * Nach 100 Runden schlägt die letzte Prüfung mit der üblichen Meldung fehl.
     */
    private fun waitUntilShownText(text: String, substring: Boolean = false) {
        repeat(100) {
            val angezeigt = runCatching {
                compose.onNodeWithText(text, substring = substring).assertIsDisplayed()
            }.isSuccess
            if (angezeigt) return
            compose.waitForIdle()
        }
        compose.onNodeWithText(text, substring = substring).assertIsDisplayed()
    }

    private fun waitUntilShownTag(tag: String) {
        repeat(100) {
            val angezeigt = runCatching { compose.onNodeWithTag(tag).assertIsDisplayed() }.isSuccess
            if (angezeigt) return
            compose.waitForIdle()
        }
        compose.onNodeWithTag(tag).assertIsDisplayed()
    }

    private fun viewModel() =
        NeuroWaveViewModel(ApplicationProvider.getApplicationContext<Application>())

    @Test
    fun `die drei Untermodus-Schalter sind auf 360 dp sichtbar und vollstaendig beschriftet`() {
        val model = viewModel()
        compose.setContent {
            NeuroWaveTheme {
                PresetsLibraryScreen(
                    uiState = model.uiState.value,
                    viewModel = model,
                    contentPadding = PaddingValues(0.dp)
                )
            }
        }

        // Alle drei Schalter muessen existieren. Bei abgeschnittenem Text
        // (Ellipsis) findet onNodeWithText den vollen String nicht mehr.
        // Kurze Beschriftungen: gemessen 72-80 dp gegen ~96 dp verfuegbar
        // bei 360 dp. Laengere Fassungen ("Programme (147)" = 107 dp) werden
        // abgeschnitten - genau der Fehler, der die Schalter unsichtbar machte.
        compose.waitForIdle()
        waitUntilShownText("Programme")
        compose.onNodeWithText("Programme").assertIsDisplayed()
        compose.waitForIdle()
        waitUntilShownText("LunarSight")
        compose.onNodeWithText("LunarSight").assertIsDisplayed()
        compose.waitForIdle()
        waitUntilShownText("Packs (38)")
        compose.onNodeWithText("Packs (38)").assertIsDisplayed()
    }

    @Test
    fun `der Packs-Schalter ist ueber sein Test-Tag erreichbar und anklickbar`() {
        val model = viewModel()
        compose.setContent {
            // Den StateFlow sammeln (wie NeuroWaveApp in der echten App) -
            // sonst kann die Oberflaeche nach dem Klick nicht neu zusammensetzen.
            val state by model.uiState.collectAsState()
            NeuroWaveTheme {
                PresetsLibraryScreen(
                    uiState = state,
                    viewModel = model,
                    contentPadding = PaddingValues(0.dp)
                )
            }
        }

        compose.waitForIdle()
        waitUntilShownTag("library_tab_packs")
        compose.onNodeWithTag("library_tab_packs").assertIsDisplayed().performClick()

        // Nach dem Wechsel muss der Kopfbereich die Packs ausweisen,
        // nicht mehr die Frequenzbibliothek.
        compose.waitForIdle()
        compose.onNodeWithText("Expansion Packs", substring = true).assertExists()
    }

    @Test
    fun `die Programmliste weist alle 189 Programme aus`() {
        val model = viewModel()
        compose.setContent {
            NeuroWaveTheme {
                PresetsLibraryScreen(
                    uiState = model.uiState.value,
                    viewModel = model,
                    contentPadding = PaddingValues(0.dp)
                )
            }
        }

        // Kopfbereich: 26 klassische + 157 Expansion Packs / Vol. 3–6
        compose.waitForIdle()
        waitUntilShownText("189 Mehrstufen-Programme")
        compose.onNodeWithText("189 Mehrstufen-Programme").assertIsDisplayed()
        // Erster Kategorie-Chip zaehlt ebenfalls alle Programme
        compose.waitForIdle()
        waitUntilShownText("Alle (189)")
        compose.onNodeWithText("Alle (189)").assertIsDisplayed()
    }

    @Test
    fun `der Packs-Inhalt listet alle 38 Presets`() {
        val model = viewModel()
        compose.setContent {
            NeuroWaveTheme { PresetPacksContent(model) }
        }

        compose.waitForIdle()
        waitUntilShownText("EXPANSION PACKS")
        compose.onNodeWithText("EXPANSION PACKS").assertIsDisplayed()
        compose.waitForIdle()
        waitUntilShownText("38 kuratierte", substring = true)
        compose.onNodeWithText("38 kuratierte", substring = true).assertIsDisplayed()
    }
}
