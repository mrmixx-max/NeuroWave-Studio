package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.audio.DivineSphereV6
import com.example.data.PresetRepository
import com.example.model.BrainwavePreset
import com.example.model.DefaultAmbientSound
import com.example.model.EntrainmentMode
import com.example.model.HermeticPresetsV1
import com.example.model.ProgramCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Prüft das Import-Bundle der sechs hermetischen Presets gegen den echten Android-Parser
 * (org.json über Robolectric). Die Sollwerte stammen aus der Spezifikation. Ein stiller
 * Fallback des Parsers (unbekannter Enum-Name, Wertebegrenzung) fällt hier auf.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HermeticPresetImportTest {

    private data class Phase(val minutes: Int, val startHz: Float, val endHz: Float)

    private data class Expect(
        val name: String,
        val totalMinutes: Int,
        val mode: EntrainmentMode,
        val category: ProgramCategory,
        val ambient: DefaultAmbientSound,
        val sphere: DivineSphereV6,
        val carrierHz: Float,
        val phases: List<Phase>,
    )

    private val expected = listOf(
        Expect(
            "Stille des Akasha", 40, EntrainmentMode.BINAURAL, ProgramCategory.DEPTH,
            DefaultAmbientSound.MONOCHORD, DivineSphereV6.KRONE_DER_EINSAMKEIT_136, 136.1f,
            listOf(Phase(10, 10f, 10f), Phase(12, 6.5f, 4.0f), Phase(12, 3.5f, 3.5f), Phase(6, 7.83f, 10f)),
        ),
        Expect(
            "Kosmische Sprache", 35, EntrainmentMode.HYBRID, ProgramCategory.MEDITATION,
            DefaultAmbientSound.CRYSTAL, DivineSphereV6.DIAMANT_LOGOS_741, 264f,
            listOf(Phase(10, 10f, 7.5f), Phase(15, 5.5f, 5.5f), Phase(10, 40f, 40f)),
        ),
        Expect(
            "Tetrapolarer Magnet", 30, EntrainmentMode.BILATERAL, ProgramCategory.EQUILIBRIUM,
            DefaultAmbientSound.HARMONIC_DRONE, DivineSphereV6.ASTRAL_SCHACHBRETT_432, 216f,
            listOf(Phase(10, 12f, 12f), Phase(12, 7.83f, 7.83f), Phase(8, 10.5f, 10.5f)),
        ),
        Expect(
            "Lockerung der Matrizen", 40, EntrainmentMode.BINAURAL, ProgramCategory.DEPTH,
            DefaultAmbientSound.SPACE_DRONE, DivineSphereV6.PARADOX_AETHER_417, 208.5f,
            listOf(Phase(10, 10f, 7f), Phase(15, 6.3f, 6.3f), Phase(10, 4f, 4f), Phase(5, 8.5f, 12f)),
        ),
        Expect(
            "Theta-Gamma-Gnosis", 45, EntrainmentMode.HYBRID, ProgramCategory.MEDITATION,
            DefaultAmbientSound.CATHEDRAL_ORGAN, DivineSphereV6.KRONEN_SINGULARITAET_963, 240.75f,
            listOf(Phase(12, 14f, 6f), Phase(15, 6f, 6f), Phase(10, 40f, 40f), Phase(8, 10f, 10f)),
        ),
        Expect(
            "Smaragden-Alchemie", 30, EntrainmentMode.MONAURAL, ProgramCategory.MOOD,
            DefaultAmbientSound.CELESTIAL_PAD, DivineSphereV6.AURA_SOLARIS_528, 264f,
            listOf(Phase(10, 7.83f, 7.83f), Phase(12, 6.5f, 6.5f), Phase(8, 10.5f, 10.5f)),
        ),
    )

    private fun bundleText(): String =
        javaClass.getResourceAsStream("/hermetic_presets_v1.json")!!
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

    private fun repo(): PresetRepository = PresetRepository(ApplicationProvider.getApplicationContext())

    @Test
    fun bundleLiefertSechsProgrammeMitSpezifikationsWerten() {
        val parsed = repo().parseProgramsFromJson(bundleText()).getOrThrow()
        assertEquals(expected.size, parsed.size)
        expected.zip(parsed).forEach { (e, p) -> assertProgram(e, p) }
    }

    @Test
    fun jedesProgrammAlsEinzelobjektParsbar() {
        val programs = JSONObject(bundleText()).getJSONArray("programs")
        val repo = repo()
        assertEquals(expected.size, programs.length())
        for (i in 0 until programs.length()) {
            val single = repo.parseProgramsFromJson(programs.getJSONObject(i).toString()).getOrThrow()
            assertEquals(1, single.size)
            assertProgram(expected[i], single.first())
        }
    }

    @Test
    fun importSpeichertAlleSechsAlsEigeneProgramme() {
        val repo = repo()
        val imported = runBlocking { repo.importProgramsFromJson(bundleText()) }.getOrThrow()
        assertEquals(expected.size, imported.size)
        assertTrue(imported.all { it.isCustom })

        // Aufraeumen ist hier Pflicht, nicht Hoeflichkeit: die importierten
        // Programme liegen in den Einstellungen des Testgeraets und bleiben dort
        // fuer alle folgenden Testklassen derselben JVM liegen. Die Bibliothek
        // zeigte danach 195 statt 193 Programme, und die Layout-Pruefungen auf
        // 360 dp schlugen fehl, sobald der Zaehler in den Kopfzeilen auftauchte.
        runBlocking { imported.forEach { repo.deleteCustomProgram(it.id) } }
        val rest = runBlocking { repo.customProgramsFlow.first() }
        assertEquals("Import-Test hat eigene Programme hinterlassen", 0, rest.size)
    }

    @Test
    fun eingebauteHermetischenPresetsStimmenMitDemBundleUeberein() {
        val bundle = repo().parseProgramsFromJson(bundleText()).getOrThrow()
        val eingebaut = HermeticPresetsV1.all
        assertEquals(bundle.size, eingebaut.size)
        bundle.zip(eingebaut).forEach { (b, e) ->
            assertEquals("Name", b.name, e.name)
            assertEquals("EN-Name bei ${b.name}", b.nameEn, e.nameEn)
            assertEquals("Beschreibung bei ${b.name}", b.description, e.description)
            assertEquals("EN-Beschreibung bei ${b.name}", b.descriptionEn, e.descriptionEn)
            assertEquals("Kategorie bei ${b.name}", b.category, e.category)
            assertEquals("Modus bei ${b.name}", b.mode, e.mode)
            assertEquals("Klangwelt bei ${b.name}", b.defaultAmbientSound, e.defaultAmbientSound)
            assertEquals("Sphäre bei ${b.name}", b.divineSphereIndex, e.divineSphereIndex)
            assertEquals("Phasenzahl bei ${b.name}", b.stages.size, e.stages.size)
            b.stages.zip(e.stages).forEach { (bs, es) ->
                assertEquals("Phasenname bei ${b.name}", bs.label, es.label)
                assertEquals("Minuten bei ${b.name}", bs.durationMinutes, es.durationMinutes)
                assertEquals("Start-Hz bei ${b.name}", bs.startBeatHz, es.startBeatHz, 0.0001f)
                assertEquals("End-Hz bei ${b.name}", bs.endBeatHz, es.endBeatHz, 0.0001f)
                assertEquals("Träger bei ${b.name}", bs.carrierHz, es.carrierHz, 0.0001f)
                assertEquals("Tastgrad bei ${b.name}", bs.isochronicDutyCycle, es.isochronicDutyCycle, 0.0001f)
            }
        }
    }

    private fun assertProgram(e: Expect, p: BrainwavePreset) {
        assertEquals(e.name, p.name)
        assertTrue("EN-Name fehlt bei ${e.name}", p.nameEn.isNotBlank())
        assertTrue("EN-Beschreibung fehlt bei ${e.name}", p.descriptionEn.isNotBlank())
        assertEquals("Dauer bei ${e.name}", e.totalMinutes, p.totalDurationMinutes)
        assertEquals("Modus bei ${e.name}", e.mode, p.mode)
        assertEquals("Kategorie bei ${e.name}", e.category, p.category)
        assertEquals("Klangwelt bei ${e.name}", e.ambient, p.defaultAmbientSound)
        assertEquals("Sphäre bei ${e.name}", e.sphere, DivineSphereV6.values()[p.divineSphereIndex - 1])
        assertEquals("Phasenzahl bei ${e.name}", e.phases.size, p.stages.size)
        e.phases.zip(p.stages).forEach { (ph, st) ->
            assertEquals("Minuten bei ${e.name}", ph.minutes, st.durationMinutes)
            assertEquals("Start-Hz bei ${e.name}", ph.startHz, st.startBeatHz, 0.0001f)
            assertEquals("End-Hz bei ${e.name}", ph.endHz, st.endBeatHz, 0.0001f)
            assertEquals("Träger bei ${e.name}", e.carrierHz, st.carrierHz, 0.0001f)
            assertEquals("Tastgrad bei ${e.name}", 0.5f, st.isochronicDutyCycle, 0.0001f)
            assertEquals("Gamma-Overlay bei ${e.name}", false, st.gammaPulseOverlay)
        }
    }
}
