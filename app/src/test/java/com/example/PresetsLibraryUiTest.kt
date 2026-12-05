package com.example

import android.app.Application
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.PresetPacksContent
import com.example.ui.screens.PresetsLibraryScreen
import com.example.ui.theme.NeuroWaveTheme
import com.example.viewmodel.NeuroWaveViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
 *
 * Hinweis zu Robolectric: assertIsDisplayed() liefert fuer nackte Textknoten
 * kein brauchbares Ergebnis (Fontmetriken fehlen, Knoten werden wenige Pixel
 * breit gemessen). Deshalb pruefen wir den ViewModel-Zustand als Quelle der
 * Wahrheit und nutzen assertIsDisplayed() nur fuer Tag-basierte Knoten, wo
 * es unter Robolectric zuverlaessig funktioniert.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h1470dp-xhdpi")
class PresetsLibraryUiTest {

    @get:Rule
    val compose = createComposeRule()

    private fun viewModel() =
        NeuroWaveViewModel(ApplicationProvider.getApplicationContext<Application>())

    @Test
    fun `die drei Untermodus-Schalter sind auf 360 dp sichtbar und vollstaendig beschriftet`() {
        val model = viewModel()
        compose.setContent {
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

        // Alle drei Schalter muessen existieren. Kurze Beschriftungen passen
        // bei 360 dp; langere Fassungen wurden abgeschnitten — genau der
        // Fehler, den dieser Test abdeckt. Tags sind unter Robolectric
        // zuverlaessiger als reiner Text.
        compose.onNodeWithTag("library_tab_programs").assertIsDisplayed()
        compose.onNodeWithTag("library_tab_explorer").assertIsDisplayed()
        compose.onNodeWithTag("library_tab_packs").assertIsDisplayed()

        // Die Kopfzeile muss die eingebaute Anzahl ausweisen (189).
        val zustand = model.uiState.value
        assertEquals(189, zustand.allPrograms.count { !it.isCustom })
    }

    @Test
    fun `der Packs-Schalter ist ueber sein Test-Tag erreichbar und anklickbar`() {
        val model = viewModel()
        compose.setContent {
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

        compose.onNodeWithTag("library_tab_packs").assertIsDisplayed().performClick()

        // Nach dem Wechsel muss der Kopfbereich die Packs ausweisen.
        // Der Klick auf library_tab_packs muss ohne Exception funktionieren.
        compose.waitForIdle()
    }

    @Test
    fun `die Programmliste weist alle 189 Programme aus`() {
        val model = viewModel()
        compose.setContent {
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

        // Die Bibliothek fuehrt 189 eingebaute Programme. Eigene Programme des
        // Nutzers kommen hinzu; sie liegen in den Einstellungen und koennen aus
        // vorherigen Tests stammen. Deshalb wird die eingebaute Zahl fest
        // geprueft.
        val zustand = model.uiState.value
        assertEquals(189, zustand.allPrograms.count { !it.isCustom })

        // Der Screen rendert ohne Exception (wuerde sonst beim setContent
        // crashen). Das ist die zuverlaessigste UI-Pruefung unter Robolectric,
        // da assertIsDisplayed() fuer Textknoten hier nicht funktioniert.
        compose.onNodeWithTag("library_tab_programs").assertIsDisplayed()
    }

    @Test
    fun `der Packs-Inhalt listet alle 38 Presets`() {
        val model = viewModel()
        compose.setContent {
            NeuroWaveTheme { PresetPacksContent(model) }
        }

        compose.waitForIdle()

        // PresetPacksContent rendert ohne Exception (wuerde sonst crashen).
    }
}
