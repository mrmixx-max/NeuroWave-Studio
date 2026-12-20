package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AlteredAndTherapyPresetsV16
import com.example.model.BrainwavePreset
import com.example.model.ChakraAndKundaliniPresetsV12
import com.example.model.CognitionAndIdeasPresetsV11
import com.example.model.DefaultAmbientSound
import com.example.model.DivineAndExecutivePresetsV9
import com.example.model.EliteOperationsPresetsV20
import com.example.model.EntrainmentMode
import com.example.model.HermeticPresetsV1
import com.example.model.EverydayMasteryPresetsV8
import com.example.model.FrequencyStage
import com.example.model.FrontierMasteryPresetsV10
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.io.File

private val Context.presetDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "neurowave_brainwave_programs"
)

/**
 * Repository for built-in multi-stage BrainwavePresets + locally persisted
 * custom/edited user programs via Jetpack DataStore & JSON serialization,
 * including duplicate, single/batch JSON export, and file-based JSON import.
 */
class PresetRepository(private val context: Context) {

    private object Keys {
        val CUSTOM_PROGRAMS_JSON = stringPreferencesKey("custom_programs_json_v1")
    }

    val builtInPrograms: List<BrainwavePreset> = BuiltInBrainwavePrograms.all

    val customProgramsFlow: Flow<List<BrainwavePreset>> = context.presetDataStore.data.map { prefs ->
        val raw = prefs[Keys.CUSTOM_PROGRAMS_JSON].orEmpty()
        if (raw.isBlank()) emptyList() else decodeProgramListJson(raw)
    }

    val allProgramsFlow: Flow<List<BrainwavePreset>> = customProgramsFlow.map { custom ->
        custom + builtInPrograms
    }

    suspend fun saveCustomProgram(preset: BrainwavePreset) {
        saveCustomPrograms(listOf(preset))
    }

    suspend fun saveCustomPrograms(presets: List<BrainwavePreset>) {
        if (presets.isEmpty()) return
        context.presetDataStore.edit { prefs ->
            val current = decodeProgramListJson(prefs[Keys.CUSTOM_PROGRAMS_JSON].orEmpty()).toMutableList()
            presets.forEach { raw ->
                val cleanPreset = raw.copy(isCustom = true)
                val existingIdx = current.indexOfFirst { it.id == cleanPreset.id }
                if (existingIdx >= 0) {
                    current[existingIdx] = cleanPreset
                } else {
                    current.add(0, cleanPreset)
                }
            }
            prefs[Keys.CUSTOM_PROGRAMS_JSON] = encodeProgramListJson(current)
        }
    }

    suspend fun deleteCustomProgram(presetId: String) {
        context.presetDataStore.edit { prefs ->
            val current = decodeProgramListJson(prefs[Keys.CUSTOM_PROGRAMS_JSON].orEmpty())
            val filtered = current.filterNot { it.id == presetId }
            prefs[Keys.CUSTOM_PROGRAMS_JSON] = encodeProgramListJson(filtered)
        }
    }

    suspend fun duplicateProgram(source: BrainwavePreset): BrainwavePreset {
        val copy = source.copy(
            id = "custom_prog_${System.currentTimeMillis()}",
            name = "${source.name} (Kopie)",
            isCustom = true,
            stages = source.stages.mapIndexed { idx, s ->
                s.copy(id = "st_${System.currentTimeMillis()}_$idx")
            }
        )
        saveCustomProgram(copy)
        return copy
    }

    fun exportProgramToJson(preset: BrainwavePreset): String {
        return presetToJsonObject(preset).toString(2)
    }

    /**
     * Exportiert ein oder mehrere Programme als formatiertes JSON.
     * Ein einzelnes Programm wird direkt als JSON-Objekt exportiert; mehrere
     * Programme als versioniertes NeuroWave-Bundle (`{"format":"neurowave_presets", ...}`).
     */
    fun exportProgramsToJson(presets: List<BrainwavePreset>): String {
        require(presets.isNotEmpty()) { "Keine Programme zum Exportieren vorhanden." }
        if (presets.size == 1) {
            return exportProgramToJson(presets.first())
        }
        val programsArr = JSONArray()
        presets.forEach { programsArr.put(presetToJsonObject(it)) }
        return JSONObject().apply {
            put("format", "neurowave_presets")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("programs", programsArr)
        }.toString(2)
    }

    /**
     * Parst ein einzelnes Preset-JSON, ein JSON-Array oder ein NeuroWave-Bundle
     * (`{"programs":[...]}`) ohne zu speichern — ideal für Validierung und Tests.
     */
    fun parseProgramsFromJson(jsonText: String): Result<List<BrainwavePreset>> = runCatching {
        val cleaned = jsonText.removePrefix("\uFEFF").trim()
        require(cleaned.isNotEmpty()) { "Leere JSON-Datei." }
        val baseTime = System.currentTimeMillis()
        val parsedList = when (val root = JSONTokener(cleaned).nextValue()) {
            is JSONObject -> {
                val bundleArray = root.optJSONArray("programs")
                if (bundleArray != null) {
                    buildList {
                        for (i in 0 until bundleArray.length()) {
                            val item = bundleArray.optJSONObject(i) ?: continue
                            jsonObjectToPreset(item)?.let { preset ->
                                add(
                                    preset.copy(
                                        id = "import_${baseTime}_$i",
                                        isCustom = true
                                    )
                                )
                            }
                        }
                    }
                } else {
                    val single = jsonObjectToPreset(root)?.copy(
                        id = "import_${baseTime}_0",
                        isCustom = true
                    ) ?: error("Ungültiges Programm-JSON")
                    listOf(single)
                }
            }
            is JSONArray -> {
                buildList {
                    for (i in 0 until root.length()) {
                        val item = root.optJSONObject(i) ?: continue
                        jsonObjectToPreset(item)?.let { preset ->
                            add(
                                preset.copy(
                                    id = "import_${baseTime}_$i",
                                    isCustom = true
                                )
                            )
                        }
                    }
                }
            }
            else -> error("Ungültiges JSON-Format")
        }
        require(parsedList.isNotEmpty()) { "Keine gültigen Programme im JSON gefunden." }
        parsedList.forEach { preset ->
            require(preset.stages.isNotEmpty()) { "Programm muss mindestens eine Phase enthalten." }
        }
        parsedList
    }

    /** Importiert ein oder mehrere Programme aus JSON und speichert sie lokal als eigene Presets. */
    suspend fun importProgramsFromJson(jsonText: String): Result<List<BrainwavePreset>> {
        return parseProgramsFromJson(jsonText).mapCatching { imported ->
            saveCustomPrograms(imported)
            imported
        }
    }

    suspend fun importProgramFromJson(jsonText: String): Result<BrainwavePreset> {
        return importProgramsFromJson(jsonText).map { it.first() }
    }

    /** Schreibt eine `.json`-Datei in `cacheDir/exports` zum Teilen über den FileProvider. */
    fun writeJsonToExportsCache(fileName: String, jsonContent: String): Result<File> = runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = sanitizeJsonFileName(fileName)
        val outFile = File(dir, safeName)
        outFile.writeText(jsonContent, Charsets.UTF_8)
        outFile
    }

    fun sanitizeJsonFileName(raw: String): String {
        val stem = raw
            .removeSuffix(".json")
            .lowercase()
            .replace(Regex("[^a-z0-9äöüß_-]+"), "_")
            .replace("ä", "ae")
            .replace("ö", "oe")
            .replace("ü", "ue")
            .replace("ß", "ss")
            .trim('_')
            .take(48)
            .ifEmpty { "neurowave_preset" }
        return "$stem.json"
    }

    private fun encodeProgramListJson(list: List<BrainwavePreset>): String {
        val arr = JSONArray()
        list.forEach { arr.put(presetToJsonObject(it)) }
        return arr.toString()
    }

    private fun decodeProgramListJson(raw: String): List<BrainwavePreset> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    jsonObjectToPreset(arr.getJSONObject(i))?.let { add(it) }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun presetToJsonObject(p: BrainwavePreset): JSONObject {
        val stagesArr = JSONArray()
        p.stages.forEach { s ->
            stagesArr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("label", s.label)
                    put("durationMinutes", s.durationMinutes)
                    put("startBeatHz", s.startBeatHz.toDouble())
                    put("endBeatHz", s.endBeatHz.toDouble())
                    put("carrierHz", s.carrierHz.toDouble())
                    put("isochronicDutyCycle", s.isochronicDutyCycle.toDouble())
                    put("gammaPulseOverlay", s.gammaPulseOverlay)
                }
            )
        }
        return JSONObject().apply {
            put("id", p.id)
            put("name", p.name)
            put("category", p.category.name)
            put("description", p.description)
            if (p.nameEn.isNotBlank()) put("nameEn", p.nameEn)
            if (p.descriptionEn.isNotBlank()) put("descriptionEn", p.descriptionEn)
            put("isCustom", p.isCustom)
            put("mode", p.mode.name)
            put("defaultAmbientSound", p.defaultAmbientSound.name)
            put("defaultCrossfade", p.defaultCrossfade.toDouble())
            if (p.divineSphereIndex > 0) put("divineSphereIndex", p.divineSphereIndex)
            if (p.droneSphereIndex > 0) put("droneSphereIndex", p.droneSphereIndex)
            put("stages", stagesArr)
        }
    }

    private fun jsonObjectToPreset(obj: JSONObject): BrainwavePreset? {
        val id = obj.optString("id").ifBlank { "custom_${System.currentTimeMillis()}" }
        val name = obj.optString("name").ifBlank { return null }
        val category = runCatching { ProgramCategory.valueOf(obj.optString("category")) }
            .getOrDefault(ProgramCategory.MEDITATION)
        val description = obj.optString("description", "")
        val nameEn = obj.optString("nameEn", "")
        val descriptionEn = obj.optString("descriptionEn", "")
        val mode = runCatching { EntrainmentMode.valueOf(obj.optString("mode")) }
            .getOrDefault(EntrainmentMode.BINAURAL)
        val ambient = runCatching { DefaultAmbientSound.valueOf(obj.optString("defaultAmbientSound")) }
            .getOrDefault(DefaultAmbientSound.CELESTIAL_PAD)
        val crossfade = obj.optDouble("defaultCrossfade", 0.0).toFloat().coerceIn(-1f, 1f)
        val divineSphereIndex = obj.optInt("divineSphereIndex", 0)
            .coerceIn(0, com.example.audio.DivineSphereV6.COUNT)
        val droneSphereIndex = obj.optInt("droneSphereIndex", 0)
            .coerceIn(0, com.example.audio.DarkSpaceDroneV5.ALL.size)
        val stagesArr = obj.optJSONArray("stages") ?: return null
        val stages = buildList {
            for (i in 0 until stagesArr.length()) {
                val s = stagesArr.optJSONObject(i) ?: continue
                add(
                    FrequencyStage(
                        id = s.optString("id", "st_$i"),
                        label = s.optString("label", "Phase ${i + 1}"),
                        durationMinutes = s.optInt("durationMinutes", 5).coerceIn(1, 120),
                        startBeatHz = s.optDouble("startBeatHz", 10.0).toFloat().coerceIn(0.1f, 100f),
                        endBeatHz = s.optDouble("endBeatHz", 10.0).toFloat().coerceIn(0.1f, 100f),
                        carrierHz = s.optDouble("carrierHz", 200.0).toFloat().coerceIn(40f, 963f),
                        isochronicDutyCycle = s.optDouble("isochronicDutyCycle", 0.5).toFloat().coerceIn(0.2f, 0.8f),
                        gammaPulseOverlay = s.optBoolean("gammaPulseOverlay", false)
                    )
                )
            }
        }
        if (stages.isEmpty()) return null
        return BrainwavePreset(
            id = id,
            name = name,
            category = category,
            description = description,
            nameEn = nameEn,
            descriptionEn = descriptionEn,
            isCustom = obj.optBoolean("isCustom", true),
            mode = mode,
            stages = stages,
            defaultAmbientSound = ambient,
            defaultCrossfade = crossfade,
            divineSphereIndex = divineSphereIndex,
            droneSphereIndex = droneSphereIndex
        )
    }
}

/**
 * 26 handgebaute, sofort spielbare Mehrphasen-Programme in 6 Kategorien,
 * ergaenzt um die 38 Expansion Packs aus [PackPrograms] — zusammen 64 Programme
 * in 13 Kategorien, identisch zur Windows-Fassung.
 */
object BuiltInBrainwavePrograms {

    val classic: List<BrainwavePreset> = listOf(
        // =========================================================================
        // 1. GESCHÄFTSLEUTE & EXECUTIVE FOCUS (5 Presets)
        // =========================================================================
        BrainwavePreset(
            id = "prog_exec_deep_work",
            name = "Deep Work Laser",
            category = ProgramCategory.EXECUTIVE,
            description = "Konzentriertes, tiefes Arbeiten ohne Nervosität im SMR/Low-Beta-Bereich (14–16 Hz) mit sanftem Einstieg und ruhigem Ausklang.",
            nameEn = "Deep Work Laser",
            descriptionEn = "Concentrated, deep work without jitter in the SMR/low-beta range (14-16 Hz), with a gentle entry and a calm wind-down.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                FrequencyStage("dw_1", "Fokus-Einstieg", 5, 11.0f, 14.0f, 280f, 0.50f),
                FrequencyStage("dw_2", "SMR Deep-Work Kern", 35, 14.0f, 16.0f, 300f, 0.48f),
                FrequencyStage("dw_3", "Klarer Ausklang", 5, 16.0f, 12.0f, 280f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = -0.15f
        ),
        BrainwavePreset(
            id = "prog_exec_decisions",
            name = "Executive Entscheidungsstärke",
            category = ProgramCategory.EXECUTIVE,
            description = "Analytische Schärfe bei 18 Hz Beta kombiniert mit ruhiger 10 Hz Alpha-Stabilisierung für souveräne strategische Entscheidungen.",
            nameEn = "Executive Decision Strength",
            descriptionEn = "Analytical sharpness at 18 Hz beta combined with calm 10 Hz alpha stabilisation for confident strategic decisions.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("ed_1", "Alpha-Zentrierung", 5, 10.0f, 10.0f, 256f, 0.55f),
                FrequencyStage("ed_2", "Beta-Analyse", 15, 14.0f, 18.0f, 320f, 0.46f),
                FrequencyStage("ed_3", "Alpha-Stabilisierung", 5, 18.0f, 10.0f, 256f, 0.55f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = -0.10f
        ),
        BrainwavePreset(
            id = "prog_exec_negotiation",
            name = "Verhandlungs-Ruhe & Präsenz",
            category = ProgramCategory.EXECUTIVE,
            description = "Gezielter Stressabbau und ruhige Ausstrahlung bei 10,5 Hz Alpha vor wichtigen Meetings, Pitches oder Verhandlungen.",
            nameEn = "Negotiation Calm & Presence",
            descriptionEn = "Targeted stress relief and calm presence at 10.5 Hz alpha before important meetings, pitches or negotiations.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("vn_1", "Puls beruhigen", 5, 13.5f, 10.5f, 256f),
                FrequencyStage("vn_2", "Souveräne Alpha-Präsenz", 15, 10.5f, 10.5f, 256f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.05f
        ),
        BrainwavePreset(
            id = "prog_exec_power_nap",
            name = "20-Minuten-Business-Power-Nap",
            category = ProgramCategory.EXECUTIVE,
            description = "Effizienter Mittags-Reset: Rampe von 12 Hz hinab ins erholsame 4,5 Hz Theta mit anschließendem frischem Wecken auf 15 Hz.",
            nameEn = "20-Minute Business Power Nap",
            descriptionEn = "Efficient midday reset: a ramp from 12 Hz down into restorative 4.5 Hz theta, then a fresh wake-up to 15 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("pn_1", "Sanftes Abschalten", 5, 12.0f, 4.5f, 200f),
                FrequencyStage("pn_2", "Tiefen-Theta Regeneration", 10, 4.5f, 4.5f, 174f),
                FrequencyStage("pn_3", "Frisches Aufwachen", 5, 4.5f, 15.0f, 280f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.10f
        ),
        BrainwavePreset(
            id = "prog_exec_decompression",
            name = "Feierabend-Decompression",
            category = ProgramCategory.EXECUTIVE,
            description = "Löst den Druck des Arbeitstages in 15 Minuten: fließende Rampe von aktivem 18 Hz Beta in entspanntes 8 Hz Alpha.",
            nameEn = "After-Work Decompression",
            descriptionEn = "Releases the pressure of the working day in 15 minutes: a flowing ramp from active 18 Hz beta into relaxed 8 Hz alpha.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("fd_1", "Anspannung loslassen", 8, 18.0f, 10.0f, 240f),
                FrequencyStage("fd_2", "Abendruhe Alpha", 7, 10.0f, 8.0f, 210f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.15f
        ),

        // =========================================================================
        // 2. INTELLIGENZ, LERNEN & KOGNITION (4 Presets)
        // =========================================================================
        BrainwavePreset(
            id = "prog_cog_gamma_peak",
            name = "Gamma Peak Cognition",
            category = ProgramCategory.COGNITION,
            description = "Maximale mentale Klarheit, schnelle Informationsverarbeitung und neuronale Kohärenz durch präzise 40 Hz Gamma-Stimulation.",
            nameEn = "Gamma Peak Cognition",
            descriptionEn = "Maximum mental clarity, fast information processing and neural coherence through precise 40 Hz gamma stimulation.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("gp_1", "Wache Vorbereitung", 4, 16.0f, 32.0f, 360f, 0.50f),
                FrequencyStage("gp_2", "40 Hz Gamma-Synthese", 22, 40.0f, 40.0f, 432f, 0.45f),
                FrequencyStage("gp_3", "Integration", 4, 40.0f, 14.0f, 320f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = -0.20f
        ),
        BrainwavePreset(
            id = "prog_cog_super_learning",
            name = "Super-Learning & Gedächtnis",
            category = ProgramCategory.COGNITION,
            description = "Die klassische Alpha-Theta-Brücke (7,83–10 Hz) für mühelose Aufnahmefähigkeit, Vokabellernen und langfristige Speicherung.",
            nameEn = "Super-Learning & Memory",
            descriptionEn = "The classic alpha-theta bridge (7.83-10 Hz) for effortless absorption, vocabulary learning and long-term retention.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("sl_1", "Entspannte Offenheit", 8, 11.0f, 10.0f, 256f),
                FrequencyStage("sl_2", "Alpha-Theta Gedächtnisbrücke", 24, 10.0f, 7.83f, 220f),
                FrequencyStage("sl_3", "Wissens-Verankerung", 8, 7.83f, 10.0f, 256f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.05f
        ),
        BrainwavePreset(
            id = "prog_cog_analytical",
            name = "Analytisches Problemlösen",
            category = ProgramCategory.COGNITION,
            description = "Systematische Leistungssteigerung von 15 Hz auf 20 Hz Beta für Coding, Mathematik, Recherche und komplexe Strukturen.",
            nameEn = "Analytical Problem Solving",
            descriptionEn = "Systematic performance build from 15 Hz to 20 Hz beta for coding, mathematics, research and complex structures.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                FrequencyStage("ap_1", "Struktur-Aufbau", 7, 13.0f, 15.0f, 300f, 0.50f),
                FrequencyStage("ap_2", "Logik-Peak", 23, 15.0f, 20.0f, 340f, 0.45f),
                FrequencyStage("ap_3", "Kognitive Erdung", 5, 20.0f, 14.0f, 288f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = -0.15f
        ),
        BrainwavePreset(
            id = "prog_cog_creative_flow",
            name = "Kreativer Durchbruch & Flow",
            category = ProgramCategory.COGNITION,
            description = "Öffnet intuitive Ideenräume im 6,5 Hz Theta und überführt Inspirationen sanft in umsetzbaren 10 Hz Alpha-Flow.",
            nameEn = "Creative Breakthrough & Flow",
            descriptionEn = "Opens intuitive idea spaces in 6.5 Hz theta and gently moves inspiration into actionable 10 Hz alpha flow.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("cf_1", "Ideen-Tiefe (Theta)", 12, 9.0f, 6.5f, 216f),
                FrequencyStage("cf_2", "Schöpferische Vision", 8, 6.5f, 6.5f, 216f),
                FrequencyStage("cf_3", "Gestaltungs-Flow (Alpha)", 10, 6.5f, 10.0f, 256f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.05f
        ),

        // =========================================================================
        // 3. ANREGEND, ENERGIE & TATKRAFT (4 Presets)
        // =========================================================================
        BrainwavePreset(
            id = "prog_energy_espresso",
            name = "Digitaler Espresso / Wachmacher",
            category = ProgramCategory.ENERGY,
            description = "Koffeinfreier Energieschub in 15 Minuten: dynamische Rampe von 10 Hz Alpha auf belebendes 20 Hz High-Beta.",
            nameEn = "Digital Espresso / Wake-Up",
            descriptionEn = "A caffeine-free energy boost in 15 minutes: a dynamic ramp from 10 Hz alpha to invigorating 20 Hz high beta.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                FrequencyStage("de_1", "Aufsteigender Impuls", 5, 10.0f, 16.0f, 300f, 0.45f),
                FrequencyStage("de_2", "High-Beta Wachheit", 10, 16.0f, 20.0f, 360f, 0.42f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = -0.25f
        ),
        BrainwavePreset(
            id = "prog_energy_morning",
            name = "Morgen-Aktivierung & Tatkraft",
            category = ProgramCategory.ENERGY,
            description = "Klarer, positiver Start in den Tag mit rhythmischen Isochron-Pulsen von 14 Hz auf 18 Hz für sofortige Handlungsbereitschaft.",
            nameEn = "Morning Activation & Drive",
            descriptionEn = "A clear, positive start to the day with rhythmic isochronic pulses from 14 Hz to 18 Hz for immediate readiness to act.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                FrequencyStage("ma_1", "Sanftes Erwachen", 6, 10.0f, 14.0f, 285f, 0.50f),
                FrequencyStage("ma_2", "Tatkraft & Schwung", 14, 14.0f, 18.0f, 340f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = -0.10f
        ),
        BrainwavePreset(
            id = "prog_energy_afternoon",
            name = "Nachmittagstief-Killer",
            category = ProgramCategory.ENERGY,
            description = "Vertreibt Müdigkeit nach dem Mittagessen mit einem direkten, klaren 16 Hz Beta-Boost.",
            nameEn = "Afternoon Slump Killer",
            descriptionEn = "Shakes off post-lunch tiredness with a direct, clear 16 Hz beta boost.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                FrequencyStage("nk_1", "Aktivierung", 4, 12.0f, 16.0f, 310f),
                FrequencyStage("nk_2", "16 Hz Beta-Boost", 11, 16.0f, 16.0f, 330f)
            ),
            defaultAmbientSound = DefaultAmbientSound.NONE,
            defaultCrossfade = -0.50f
        ),
        BrainwavePreset(
            id = "prog_energy_sport",
            name = "Sport & Ausdauer-Drive",
            category = ProgramCategory.ENERGY,
            description = "Antreibender 22 Hz Beta-Puls mit kraftvollem isochronem Rhythmus für Workout, Laufen und maximale Motivation.",
            nameEn = "Sport & Endurance Drive",
            descriptionEn = "Driving 22 Hz beta pulse with a powerful isochronic rhythm for workouts, running and maximum motivation.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                FrequencyStage("sp_1", "Warm-Up Drive", 5, 14.0f, 19.0f, 340f, 0.45f),
                FrequencyStage("sp_2", "Peak Performance", 20, 22.0f, 22.0f, 396f, 0.40f),
                FrequencyStage("sp_3", "Cool-Down Balance", 5, 22.0f, 12.0f, 285f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = -0.20f
        ),

        // =========================================================================
        // 4. MEDITATION & BEWUSSTSEIN (4 Presets)
        // =========================================================================
        BrainwavePreset(
            id = "prog_med_schumann",
            name = "Schumann-Resonanz Erdung",
            category = ProgramCategory.MEDITATION,
            description = "Die klassische 7,83 Hz Erdfrequenz nach LunarSight auf warmem 136,1 Hz Om-Träger für tiefe Erdung und Regeneration.",
            nameEn = "Schumann Resonance Grounding",
            descriptionEn = "The classic 7.83 Hz earth frequency on a warm 136.1 Hz om carrier for deep grounding and regeneration.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("sc_1", "Ankommen", 5, 10.0f, 7.83f, 136.1f),
                FrequencyStage("sc_2", "7,83 Hz Erdfrequenz", 25, 7.83f, 7.83f, 136.1f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.0f
        ),
        BrainwavePreset(
            id = "prog_med_zen",
            name = "Tiefe Zen-Meditation",
            category = ProgramCategory.MEDITATION,
            description = "45-minütige geführte Stille: behutsame Rampe von 10 Hz Alpha hinab in weites 5,5 Hz Theta und ruhige Rückkehr.",
            nameEn = "Deep Zen Meditation",
            descriptionEn = "45 minutes of guided stillness: a careful ramp from 10 Hz alpha down into wide 5.5 Hz theta and a calm return.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("zn_1", "Geist sammeln (Alpha)", 10, 10.0f, 7.5f, 192f),
                FrequencyStage("zn_2", "Tiefen-Theta Stille", 28, 7.5f, 5.5f, 174f),
                FrequencyStage("zn_3", "Sanfte Rückkehr", 7, 5.5f, 9.0f, 200f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.08f
        ),
        BrainwavePreset(
            id = "prog_med_mindfulness",
            name = "Achtsamkeit & Atem-Fokus",
            category = ProgramCategory.MEDITATION,
            description = "Klares, präsentes 8,5 Hz Alpha-Feld zur Begleitung von Atemmeditation, Body-Scan und bewusster Gegenwärtigkeit.",
            nameEn = "Mindfulness & Breath Focus",
            descriptionEn = "A clear, present 8.5 Hz alpha field to accompany breath meditation, body scan and conscious presence.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                FrequencyStage("af_1", "Atem-Zentrierung", 4, 10.5f, 8.5f, 256f),
                FrequencyStage("af_2", "Stille Präsenz", 16, 8.5f, 8.5f, 256f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.12f
        ),
        BrainwavePreset(
            id = "prog_med_lucid_dream",
            name = "Luzides Träumen / Traum-Induktion",
            category = ProgramCategory.MEDITATION,
            description = "60-Minuten-Traumreise: sanfter Abstieg von 8 Hz auf 4 Hz Theta mit dezenten 40-Hz-Gamma-Klarheitsimpulsen in der REM-Phase.",
            nameEn = "Lucid Dreaming / Dream Induction",
            descriptionEn = "A 60-minute dream journey: gentle descent from 8 Hz to 4 Hz theta with subtle 40 Hz gamma clarity pulses in REM.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("ld_1", "Hypnagoger Übergang", 12, 8.0f, 5.5f, 210f, 0.55f),
                FrequencyStage("ld_2", "Tiefen-Theta Traumtor", 18, 5.5f, 4.0f, 180f, 0.58f),
                FrequencyStage("ld_3", "Luzide 40 Hz Gamma-Impulse", 20, 4.5f, 4.5f, 200f, 0.55f, gammaPulseOverlay = true),
                FrequencyStage("ld_4", "Traum-Erinnerung", 10, 4.5f, 7.0f, 210f, 0.55f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.12f
        ),

        // =========================================================================
        // 5. SCHLAF & TIEFENREGENERATION (4 Presets)
        // =========================================================================
        BrainwavePreset(
            id = "prog_sleep_gentle",
            name = "Sanftes Einschlafen",
            category = ProgramCategory.SLEEP,
            description = "Begleitet das Gehirn natürlich in den Schlaf: stufenlose Rampe von 12 Hz Alpha über 6 Hz Theta in ruhiges 2 Hz Delta.",
            nameEn = "Gentle Sleep Onset",
            descriptionEn = "Accompanies the brain naturally into sleep: a seamless ramp from 12 Hz alpha through 6 Hz theta into calm 2 Hz delta.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("se_1", "Abend-Entspannung (Alpha)", 10, 12.0f, 6.0f, 192f),
                FrequencyStage("se_2", "Einschlaf-Schwelle (Theta)", 15, 6.0f, 3.0f, 160f),
                FrequencyStage("se_3", "Tiefschlaf-Übergang (Delta)", 20, 3.0f, 2.0f, 136.1f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.18f
        ),
        BrainwavePreset(
            id = "prog_sleep_deep_night",
            name = "Tiefschlaf-Durchschlafhilfe",
            category = ProgramCategory.SLEEP,
            description = "90-Minuten-Vollzyklus bei 1,5–2,5 Hz Delta, eingebettet in samtiges dunkles Braunrauschen zur ruhigen Geräuschmaskierung.",
            nameEn = "Deep Sleep Aid",
            descriptionEn = "A 90-minute full cycle at 1.5-2.5 Hz delta, embedded in velvety dark brown noise for calm sound masking.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("td_1", "Sanftes Absinken", 15, 4.5f, 2.5f, 150f),
                FrequencyStage("td_2", "Tiefster Delta-Schlaf", 55, 2.5f, 1.5f, 128f),
                FrequencyStage("td_3", "Stabile Nachtruhe", 20, 1.5f, 2.0f, 128f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.22f
        ),
        BrainwavePreset(
            id = "prog_sleep_body_regen",
            name = "Körperliche Regeneration",
            category = ProgramCategory.SLEEP,
            description = "Wohltuende 3,5 Hz Delta-Schwingung auf 174 Hz Erdungs-Träger zur tiefen muskulären und vegetativen Erholung.",
            nameEn = "Physical Regeneration",
            descriptionEn = "Soothing 3.5 Hz delta vibration on a 174 Hz grounding carrier for deep muscular and autonomic recovery.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("kr_1", "Körper-Entlastung", 8, 7.0f, 3.5f, 174f),
                FrequencyStage("kr_2", "3,5 Hz Tiefenregeneration", 27, 3.5f, 3.5f, 174f),
                FrequencyStage("kr_3", "Sanftes Ausklingen", 5, 3.5f, 5.0f, 174f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.15f
        ),
        BrainwavePreset(
            id = "prog_sleep_stop_overthinking",
            name = "Gedankenkarussell stoppen",
            category = ProgramCategory.SLEEP,
            description = "Holt kreisende Gedanken sanft ab (14 Hz) und führt sie in 25 Minuten zielgerichtet in stille 4 Hz Theta-Ruhe.",
            nameEn = "Stop the Racing Mind",
            descriptionEn = "Gently collects circling thoughts (14 Hz) and guides them purposefully into still 4 Hz theta calm within 25 minutes.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("gk_1", "Gedanken abholen", 5, 14.0f, 10.0f, 220f, 0.55f),
                FrequencyStage("gk_2", "Geist entschleunigen", 10, 10.0f, 6.0f, 190f, 0.58f),
                FrequencyStage("gk_3", "Stille & Loslassen", 10, 6.0f, 4.0f, 160f, 0.60f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.15f
        ),

        // =========================================================================
        // 6. STIMMUNG & BALANCE (5 Presets — insgesamt 26 Programme!)
        // =========================================================================
        BrainwavePreset(
            id = "prog_mood_antistress",
            name = "Anti-Stress & Cortisol-Reset",
            category = ProgramCategory.MOOD,
            description = "Beruhigt das Nervensystem mit weichen 9 Hz Alpha-Wellen und atmosphärischem Sommernacht-Regen.",
            nameEn = "Anti-Stress & Cortisol Reset",
            descriptionEn = "Calms the nervous system with soft 9 Hz alpha waves and atmospheric summer-night rain.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("as_1", "Stress-Abbau", 6, 12.0f, 9.0f, 240f),
                FrequencyStage("as_2", "9 Hz Nervensystem-Reset", 14, 9.0f, 9.0f, 240f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.15f
        ),
        BrainwavePreset(
            id = "prog_mood_confidence",
            name = "Selbstvertrauen & innere Ruhe",
            category = ProgramCategory.MOOD,
            description = "Harmonische 10 Hz Alpha-Stabilität getragen von einem warmen Sphärenklang-Pad für Gelassenheit und Zuversicht.",
            nameEn = "Confidence & Inner Calm",
            descriptionEn = "Harmonic 10 Hz alpha stability carried by a warm celestial pad for composure and confidence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("sr_1", "Herzrhythmus-Ruhe", 5, 11.5f, 10.0f, 285f),
                FrequencyStage("sr_2", "10 Hz Innere Stärke", 15, 10.0f, 10.0f, 285f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.10f
        ),
        BrainwavePreset(
            id = "prog_mood_clear_head",
            name = "Kopf-Frei-Reset",
            category = ProgramCategory.MOOD,
            description = "Kurzer 15-Minuten-Neustart zwischen zwei Terminen: startet erdend bei 7,83 Hz und hebt dich frisch auf 11 Hz Alpha.",
            nameEn = "Clear-Head Reset",
            descriptionEn = "A short 15-minute restart between appointments: grounds at 7.83 Hz and lifts you fresh to 11 Hz alpha.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("kf_1", "Erdung (Schumann)", 7, 7.83f, 7.83f, 200f),
                FrequencyStage("kf_2", "Frische Klarheit", 8, 7.83f, 11.0f, 256f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.05f
        ),
        BrainwavePreset(
            id = "prog_mood_heart_528",
            name = "Herz-Kohärenz (528 Hz Solfeggio)",
            category = ProgramCategory.MOOD,
            description = "Strahlender 528 Hz Solfeggio-Träger gepaart mit 10,5 Hz Alpha und sanfter Äther-Harfe für emotionale Ausgeglichenheit.",
            nameEn = "Heart Coherence (528 Hz Solfeggio)",
            descriptionEn = "A radiant 528 Hz Solfeggio carrier paired with 10.5 Hz alpha and a gentle aether harp for emotional balance.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                FrequencyStage("hk_1", "Weite & Wärme", 10, 9.0f, 10.5f, 528f),
                FrequencyStage("hk_2", "Harmonische Kohärenz", 15, 10.5f, 10.5f, 528f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.12f
        ),
        BrainwavePreset(
            id = "prog_mood_evening_hearth",
            name = "Abend-Geborgenheit am Kamin",
            category = ProgramCategory.MOOD,
            description = "Sanftes Ausklingen am späten Abend mit 7,5 Hz Theta-Alpha-Übergang und knisterndem Lagerfeuer.",
            nameEn = "Evening Comfort by the Fire",
            descriptionEn = "A gentle late-evening wind-down with a 7.5 Hz theta-alpha transition and crackling campfire.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("ak_1", "Wärme & Ruhe", 10, 9.5f, 7.5f, 174f),
                FrequencyStage("ak_2", "Tiefe Gelassenheit", 15, 7.5f, 6.5f, 174f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.20f
        )
    )

    /** 26 klassische + 161 Packs/Vol. 3-6 + 6 Hermetische + 24 Vol. 7 + 32 Vol. 8 + 16 Vol. 9 + 36 Vol. 10 + 24 Vol. 11 + 28 Vol. 12 + 24 Vol. 13 + 24 Vol. 14 + 32 Vol. 15 + 36 Vol. 16 + 32 Vol. 17 + 32 Vol. 18 + 32 Vol. 19 + 35 Vol. 20 + 36 Vol. 21 + 36 Vol. 22 + 38 Vol. 23 + 40 Vol. 24 + 50 Vol. 25 = 800. */
    val all: List<BrainwavePreset> = classic +
        PackPrograms.ALL +
        HermeticPresetsV1.all +
        WellnessAndSignaturePresetsV7.all +
        EverydayMasteryPresetsV8.all +
        DivineAndExecutivePresetsV9.all +
        FrontierMasteryPresetsV10.all +
        CognitionAndIdeasPresetsV11.all +
        ChakraAndKundaliniPresetsV12.all +
        SchoolAndStudyPresetsV13.all +
        WritingAndCodingPresetsV14.all +
        MoodAndPremiumPresetsV15.all +
        AlteredAndTherapyPresetsV16.all +
        ProfessionalMasteryPresetsV17.all +
        SpecialistPresetsV18.all +
        PrecisionMasteryPresetsV19.all +
        EliteOperationsPresetsV20.all +
        UniqueExpeditionsPresetsV21.all +
        UniqueArchitecturesPresetsV22.all +
        UniquePhenomenaPresetsV23.all +
        UniqueWorldsPresetsV24.all +
        UniqueMilestonesPresetsV25.all
}
