package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngine
import com.example.audio.AudioEngineService
import com.example.audio.AudioExporter
import com.example.audio.DarkSpaceDroneV5
import com.example.audio.DivineSphereV6
import com.example.audio.RecordFormat
import com.example.audio.DspParams
import com.example.audio.EnginePlaybackStatus
import com.example.data.PreferencesRepository
import com.example.data.PresetRepository
import com.example.data.PresetZip
import com.example.widget.WidgetStateStore
import java.io.File
import java.io.FileOutputStream
import com.example.model.AmbientLayers
import com.example.model.AmbientScenePreset
import com.example.model.BrainwaveBand
import com.example.model.BrainwavePreset
import com.example.model.CarrierWaveform
import com.example.model.Lang
import com.example.model.DefaultAmbientSound
import com.example.model.EntrainmentMode
import com.example.model.FrequencyPreset
import com.example.model.FrequencyStage
import com.example.model.LunarSightCatalog
import com.example.model.MixerState
import com.example.model.OscilloscopeConfig
import com.example.model.OscilloscopeMode
import com.example.model.OscilloscopeSnapshot
import com.example.model.PresetCategory
import com.example.model.ProgramCategory
import com.example.model.SessionTimerConfig
import com.example.model.Strings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab {
    STUDIO, MIXER, PRESETS, EDITOR, TIMER
}

enum class LibrarySubMode {
    PROGRAMS, EXPLORER, PACKS
}

enum class EditorTemplate(val labelDe: String, val labelEn: String) {
    FOCUS_ARC("Fokus-Bogen", "Focus Arc"),
    DEEP_SLEEP("Tiefschlaf", "Deep Sleep"),
    ALPHA_THETA("Alpha-Theta", "Alpha-Theta"),
    GAMMA_CLARITY("40 Hz Klarheit", "40 Hz Clarity"),
    BLANK("Leer (1 Phase)", "Blank (1 Stage)");

    fun label(lang: Lang): String = if (lang.isEnglish) labelEn else labelDe

    fun createDraft(lang: Lang): ProgramEditorDraft {
        val en = lang.isEnglish
        val ts = System.currentTimeMillis()
        return when (this) {
            FOCUS_ARC -> ProgramEditorDraft(
                name = if (en) "Deep Focus Arc" else "Fokus-Bogen",
                category = ProgramCategory.EXECUTIVE,
                description = if (en) "Smooth ramp into SMR/low-beta focus with a calm alpha wind-down."
                else "Sanfter Einstieg in den SMR-/Low-Beta-Fokus mit ruhigem Alpha-Ausklang.",
                mode = EntrainmentMode.ISOCHRONIC,
                defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
                defaultCrossfade = -0.15f,
                stages = listOf(
                    FrequencyStage("tpl_${ts}_1", if (en) "Warm-Up" else "Einstieg", 5, 10.5f, 14.0f, 256f, 0.50f),
                    FrequencyStage("tpl_${ts}_2", if (en) "SMR Laser Focus" else "SMR Laser-Fokus", 25, 14.0f, 16.0f, 288f, 0.48f),
                    FrequencyStage("tpl_${ts}_3", if (en) "Calm Integration" else "Ruhiger Ausklang", 5, 16.0f, 10.5f, 256f, 0.52f)
                )
            )
            DEEP_SLEEP -> ProgramEditorDraft(
                name = if (en) "Deep Sleep Descent" else "Tiefschlaf-Abstieg",
                category = ProgramCategory.SLEEP,
                description = if (en) "Progressive glide from evening alpha into restorative delta sleep."
                else "Sanfter Abstieg vom Abend-Alpha bis in den regenerativen Delta-Tiefschlaf.",
                mode = EntrainmentMode.BINAURAL,
                defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
                defaultCrossfade = 0.15f,
                stages = listOf(
                    FrequencyStage("tpl_${ts}_1", if (en) "Evening Unwind" else "Abendruhe", 8, 10.0f, 6.0f, 174f, 0.50f),
                    FrequencyStage("tpl_${ts}_2", if (en) "Theta Drift" else "Theta-Gleiten", 12, 6.0f, 2.5f, 136.1f, 0.50f),
                    FrequencyStage("tpl_${ts}_3", if (en) "Deep Delta Hold" else "Tiefschlaf-Delta", 25, 2.5f, 1.2f, 128f, 0.50f)
                )
            )
            ALPHA_THETA -> ProgramEditorDraft(
                name = if (en) "Alpha-Theta Meditation" else "Alpha-Theta-Meditation",
                category = ProgramCategory.MEDITATION,
                description = if (en) "Balanced Schumann & theta bridge for calm insight and emotional clarity."
                else "Ausgewogene Schumann- und Theta-Brücke für innere Ruhe und tiefe Klarheit.",
                mode = EntrainmentMode.BINAURAL,
                defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
                defaultCrossfade = 0.05f,
                stages = listOf(
                    FrequencyStage("tpl_${ts}_1", if (en) "Arrival & Breath" else "Ankommen & Atem", 5, 12.0f, 7.83f, 256f, 0.50f),
                    FrequencyStage("tpl_${ts}_2", if (en) "Schumann Bridge" else "Schumann-Brücke", 10, 7.83f, 5.5f, 216f, 0.50f),
                    FrequencyStage("tpl_${ts}_3", if (en) "Deep Stillness" else "Tiefe Stille", 10, 5.5f, 5.5f, 192f, 0.50f),
                    FrequencyStage("tpl_${ts}_4", if (en) "Gentle Return" else "Sanfte Rückkehr", 5, 5.5f, 10.5f, 256f, 0.50f)
                )
            )
            GAMMA_CLARITY -> ProgramEditorDraft(
                name = if (en) "40 Hz Gamma Clarity" else "40-Hz-Gamma-Klarheit",
                category = ProgramCategory.COGNITION,
                description = if (en) "Alpha centering rising into crisp 40 Hz gamma coherence with Solfeggio carriers."
                else "Alpha-Zentrierung mit Aufstieg in klare 40-Hz-Gamma-Kohärenz auf Solfeggio-Trägern.",
                mode = EntrainmentMode.HYBRID,
                defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
                defaultCrossfade = -0.10f,
                stages = listOf(
                    FrequencyStage("tpl_${ts}_1", if (en) "Centering" else "Zentrierung", 4, 10.0f, 18.0f, 432f, 0.50f),
                    FrequencyStage("tpl_${ts}_2", if (en) "40 Hz Peak" else "40-Hz-Gipfel", 16, 40.0f, 40.0f, 528f, 0.45f, gammaPulseOverlay = true),
                    FrequencyStage("tpl_${ts}_3", if (en) "Integration" else "Integration", 5, 40.0f, 12.0f, 432f, 0.50f)
                )
            )
            BLANK -> ProgramEditorDraft(
                name = if (en) "New Program" else "Neues Programm",
                category = ProgramCategory.MEDITATION,
                description = "",
                mode = EntrainmentMode.BINAURAL,
                defaultAmbientSound = DefaultAmbientSound.NONE,
                defaultCrossfade = 0.0f,
                stages = listOf(
                    FrequencyStage("tpl_${ts}_1", if (en) "Stage 1" else "Phase 1", 10, 10.0f, 10.0f, 256f, 0.50f)
                )
            )
        }
    }
}

data class ProgramEditorDraft(
    val editingId: String? = null,
    val name: String = "Mein Fokus-Programm",
    val category: ProgramCategory = ProgramCategory.MEDITATION,
    val description: String = "Sanfte mehrstufige Session mit stufenloser Frequenzrampe.",
    val mode: EntrainmentMode = EntrainmentMode.BINAURAL,
    val defaultAmbientSound: DefaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
    val defaultCrossfade: Float = 0.0f,
    val divineSphereIndex: Int = 0,
    val droneSphereIndex: Int = 0,
    val stages: List<FrequencyStage> = listOf(
        FrequencyStage("draft_1", "Ankommen & Ruhe", 5, 14.0f, 8.0f, 220f, 0.50f),
        FrequencyStage("draft_2", "Tiefen-Theta Kern", 20, 6.0f, 6.0f, 192f, 0.50f),
        FrequencyStage("draft_3", "Sanftes Aufwachen", 5, 6.0f, 14.0f, 256f, 0.50f)
    ),
    val selectedStageIndex: Int = 0
) {
    val totalMinutes: Int get() = stages.sumOf { it.durationMinutes }.coerceAtLeast(1)
    val selectedStage: FrequencyStage? get() = stages.getOrNull(selectedStageIndex)

    fun toBrainwavePreset(
        idOverride: String? = null,
        strings: Strings = Strings.DE
    ): BrainwavePreset {
        val resolvedId = idOverride ?: editingId ?: "custom_prog_${System.currentTimeMillis()}"
        return BrainwavePreset(
            id = resolvedId,
            name = name.trim().ifEmpty { strings.editorDefaultProgramName(totalMinutes) },
            category = category,
            description = description.trim().ifEmpty {
                strings.editorDefaultProgramDesc(stages.size, totalMinutes)
            },
            isCustom = true,
            mode = mode,
            stages = stages,
            defaultAmbientSound = defaultAmbientSound,
            defaultCrossfade = defaultCrossfade.coerceIn(-1f, 1f),
            divineSphereIndex = divineSphereIndex.coerceIn(0, DivineSphereV6.COUNT),
            droneSphereIndex = droneSphereIndex.coerceIn(0, DarkSpaceDroneV5.ALL.size)
        )
    }
}

data class NeuroWaveUiState(
    val selectedTab: AppTab = AppTab.STUDIO,
    val librarySubMode: LibrarySubMode = LibrarySubMode.PROGRAMS,
    val language: Lang = Lang.DE,
    val carrierHz: Float = 200f,
    val beatHz: Float = 7.83f,
    val mode: EntrainmentMode = EntrainmentMode.BINAURAL,
    val lockUserMode: Boolean = false,
    val waveform: CarrierWaveform = CarrierWaveform.SINE,
    val isochronicSoftness: Float = 0.45f,
    val isochronicDutyCycle: Float = 0.50f,
    val manualDutyOverride: Boolean = false,
    val manualGammaOverlay: Boolean = false,
    val ambientLayers: AmbientLayers = AmbientLayers(),
    val activeSceneId: String? = "scene_deep_ocean",
    val mixer: MixerState = MixerState(),
    val timerConfig: SessionTimerConfig = SessionTimerConfig(),
    val oscilloscopeConfig: OscilloscopeConfig = OscilloscopeConfig(),
    val activePresetName: String = "Schumann-Resonanz (Erdfrequenz)",
    val activeProgram: BrainwavePreset? = null,
    // Program Library (25+ multi-stage presets + custom)
    val programSearchQuery: String = "",
    val selectedProgramCategory: ProgramCategory? = null, // null = Alle
    val showOnlyCustomPrograms: Boolean = false,
    val allPrograms: List<BrainwavePreset> = emptyList(),
    // LunarSight Explorer (single frequencies)
    val explorerSearchQuery: String = "",
    val selectedExplorerCategory: PresetCategory = PresetCategory.ALL,
    val favoriteIds: Set<String> = setOf("ls_7_83", "ls_10_0", "ls_40_0", "ls_2_5"),
    val customSinglePresets: List<FrequencyPreset> = emptyList(),
    // Program Studio Editor
    val editorDraft: ProgramEditorDraft = ProgramEditorDraft(),
    val isEditorPreviewActive: Boolean = false,
    val editorCanUndo: Boolean = false,
    // Interactive Onboarding Guide Overlay
    val showOnboardingGuide: Boolean = false,
    val onboardingStep: Int = 0,
    val onboardingCompleted: Boolean = true,
    val snackbarMessage: String? = null
) {
    val activeBand: BrainwaveBand get() = BrainwaveBand.fromBeatHz(beatHz)

    val filteredPrograms: List<BrainwavePreset>
        get() {
            val q = programSearchQuery.trim().lowercase()
            return allPrograms.filter { p ->
                val customOk = !showOnlyCustomPrograms || p.isCustom
                val catOk = selectedProgramCategory == null || p.category == selectedProgramCategory
                val queryOk = q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.nameEn.lowercase().contains(q) ||
                    p.description.lowercase().contains(q) ||
                    p.descriptionEn.lowercase().contains(q) ||
                    p.category.displayName.lowercase().contains(q) ||
                    p.category.displayNameEn.lowercase().contains(q) ||
                    p.frequencySummary.lowercase().contains(q)
                customOk && catOk && queryOk
            }
        }

    val filteredExplorerPresets: List<FrequencyPreset>
        get() {
            val q = explorerSearchQuery.trim().lowercase()
            val list = customSinglePresets + LunarSightCatalog.presets
            return list.filter { preset ->
                val catMatch = when (selectedExplorerCategory) {
                    PresetCategory.ALL -> true
                    PresetCategory.FAVORITES -> preset.id in favoriteIds
                    PresetCategory.CUSTOM -> preset.isCustom
                    else -> preset.category == selectedExplorerCategory ||
                        (selectedExplorerCategory.name == preset.band.name)
                }
                val queryMatch = q.isEmpty() ||
                    preset.name.lowercase().contains(q) ||
                    preset.description.lowercase().contains(q) ||
                    preset.shortTag.lowercase().contains(q) ||
                    preset.beatHz.toString().contains(q) ||
                    preset.recommendedCarrierHz.toInt().toString().contains(q)
                catMatch && queryMatch
            }
        }
}

class NeuroWaveViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val ONBOARDING_STEP_COUNT = 5
    }

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val presetRepo = PresetRepository(application.applicationContext)
    private var launchedViaDeepLink = false

    private val _uiState = MutableStateFlow(
        NeuroWaveUiState(allPrograms = presetRepo.builtInPrograms)
    )
    val uiState: StateFlow<NeuroWaveUiState> = _uiState.asStateFlow()

    val playbackStatus: StateFlow<EnginePlaybackStatus> = AudioEngine.status
    val oscilloscopeSnapshot: StateFlow<OscilloscopeSnapshot> = AudioEngine.oscilloscope

    // --- Aufnahme / Export der Ausgabe (WAV bzw. M4A/AAC) ---

    /** Laufende Aufnahme (null = keine). */
    data class RecordingUi(
        val format: RecordFormat,
        val startedAtMs: Long = android.os.SystemClock.elapsedRealtime()
    ) {
        fun elapsedSeconds(): Long =
            (android.os.SystemClock.elapsedRealtime() - startedAtMs) / 1000L
    }

    private val _recording = MutableStateFlow<RecordingUi?>(null)
    val recording: StateFlow<RecordingUi?> = _recording.asStateFlow()

    private val _lastExport = MutableStateFlow<String?>(null)
    val lastExport: StateFlow<String?> = _lastExport.asStateFlow()

    private val _exportError = MutableStateFlow<String?>(null)
    val exportError: StateFlow<String?> = _exportError.asStateFlow()

    /** Startet die Aufnahme der hörbaren Ausgabe. Startet bei Bedarf die Wiedergabe. */
    fun startExport(format: RecordFormat) {
        if (AudioEngine.isRecording) return
        val ctx = getApplication<Application>()
        _exportError.value = null
        _lastExport.value = null
        runCatching {
            if (!playbackStatus.value.isPlaying) {
                AudioEngineService.startPlayback(ctx)
            }
            AudioEngine.startRecording(AudioExporter.workDir(ctx), format)
        }.onSuccess {
            _recording.value = RecordingUi(format)
        }.onFailure {
            _exportError.value = it.message ?: it.javaClass.simpleName
        }
    }

    /** Beendet die Aufnahme und veröffentlicht die Datei in der Musikbibliothek. */
    fun stopExport() {
        val st = _recording.value ?: return
        _recording.value = null
        val ctx = getApplication<Application>()
        val rec = AudioEngine.stopRecording()
        if (rec == null) {
            _exportError.value = "Keine Aufnahme aktiv"
            return
        }
        runCatching { AudioExporter.publish(ctx, rec.file, st.format) }
            .onSuccess { _lastExport.value = it }
            .onFailure { _exportError.value = it.message ?: it.javaClass.simpleName }
    }

    fun clearExportMessage() {
        _lastExport.value = null
        _exportError.value = null
    }

    private var saveJob: Job? = null
    private val editorUndoStack = ArrayDeque<ProgramEditorDraft>()

    init {
        viewModelScope.launch {
            val initial = prefsRepo.preferencesFlow.first()
            val mode = runCatching { EntrainmentMode.valueOf(initial.modeName) }
                .getOrDefault(EntrainmentMode.BINAURAL)
            val waveform = runCatching { CarrierWaveform.valueOf(initial.waveformName) }
                .getOrDefault(CarrierWaveform.SINE)
            var restoredIdleState = false
            _uiState.update { state ->
                val shouldAutoShowGuide = !initial.onboardingCompleted && !launchedViaDeepLink
                val alreadyActive = state.activeProgram != null || launchedViaDeepLink
                restoredIdleState = !alreadyActive
                if (alreadyActive) {
                    state.copy(
                        favoriteIds = initial.favoriteIds,
                        customSinglePresets = initial.customPresets,
                        language = Lang.fromCode(initial.languageName),
                        onboardingCompleted = initial.onboardingCompleted,
                        lockUserMode = initial.lockUserMode,
                        showOnboardingGuide = if (shouldAutoShowGuide) true else state.showOnboardingGuide,
                        onboardingStep = if (shouldAutoShowGuide) 0 else state.onboardingStep
                    )
                } else {
                    state.copy(
                        beatHz = initial.beatHz.coerceIn(0.1f, 100f),
                        carrierHz = initial.carrierHz.coerceIn(40f, 963f),
                        mode = mode,
                        lockUserMode = initial.lockUserMode,
                        waveform = waveform,
                        isochronicSoftness = initial.isochronicSoftness.coerceIn(0f, 1f),
                        isochronicDutyCycle = initial.isochronicDutyCycle.coerceIn(0.2f, 0.8f),
                        mixer = state.mixer.copy(
                            toneVolume = initial.toneVolume.coerceIn(0f, 1f),
                            ambientVolume = initial.ambientVolume.coerceIn(0f, 1f),
                            crossfader = initial.crossfader.coerceIn(-1f, 1f)
                        ),
                        timerConfig = state.timerConfig.copy(
                            durationMinutes = initial.timerMinutes.coerceIn(1, 180)
                        ),
                        favoriteIds = initial.favoriteIds,
                        customSinglePresets = initial.customPresets,
                        language = Lang.fromCode(initial.languageName),
                        onboardingCompleted = initial.onboardingCompleted,
                        showOnboardingGuide = if (shouldAutoShowGuide) true else state.showOnboardingGuide,
                        onboardingStep = if (shouldAutoShowGuide) 0 else state.onboardingStep
                    )
                }
            }
            if (restoredIdleState) {
                pushToEngine()
            }

            launch {
                prefsRepo.preferencesFlow.collect { prefs ->
                    _uiState.update {
                        it.copy(
                            favoriteIds = prefs.favoriteIds,
                            customSinglePresets = prefs.customPresets,
                            language = Lang.fromCode(prefs.languageName),
                            onboardingCompleted = prefs.onboardingCompleted,
                            lockUserMode = prefs.lockUserMode
                        )
                    }
                    WidgetStateStore.get(getApplication()).setLanguage(Lang.fromCode(prefs.languageName))
                }
            }

            launch {
                presetRepo.allProgramsFlow.collect { programs ->
                    _uiState.update { it.copy(allPrograms = programs) }
                }
            }
        }
    }

    // --- Interaktiver Onboarding-Guide (Oszilloskop & Audio-Mixer) ---

    private fun tabForOnboardingStep(step: Int): AppTab = when (step) {
        0, 1 -> AppTab.STUDIO
        else -> AppTab.MIXER
    }

    fun openOnboardingGuide(startStep: Int = 0) {
        val clamped = startStep.coerceIn(0, ONBOARDING_STEP_COUNT - 1)
        _uiState.update {
            it.copy(
                showOnboardingGuide = true,
                onboardingStep = clamped,
                selectedTab = tabForOnboardingStep(clamped)
            )
        }
    }

    fun setOnboardingStep(step: Int) {
        val clamped = step.coerceIn(0, ONBOARDING_STEP_COUNT - 1)
        _uiState.update {
            it.copy(
                onboardingStep = clamped,
                selectedTab = tabForOnboardingStep(clamped)
            )
        }
    }

    fun nextOnboardingStep() {
        val current = _uiState.value.onboardingStep
        if (current >= ONBOARDING_STEP_COUNT - 1) {
            dismissOnboardingGuide(markCompleted = true)
        } else {
            setOnboardingStep(current + 1)
        }
    }

    fun previousOnboardingStep() {
        val current = _uiState.value.onboardingStep
        if (current > 0) {
            setOnboardingStep(current - 1)
        }
    }

    fun dismissOnboardingGuide(markCompleted: Boolean = true) {
        _uiState.update {
            it.copy(
                showOnboardingGuide = false,
                onboardingCompleted = if (markCompleted) true else it.onboardingCompleted
            )
        }
        if (markCompleted) {
            viewModelScope.launch { prefsRepo.setOnboardingCompleted(true) }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    /**
     * Wechselt die Anzeigesprache und speichert sie dauerhaft.
     *
     * Die Sprache wirkt auf Oberflächentexte ([com.example.model.Strings]) und auf
     * Inhaltsdaten (Programmnamen, Pack-Titel, Klangwelten), die beide Fassungen
     * direkt im Datenmodell tragen.
     */
    fun setLanguage(lang: Lang) {
        _uiState.update { it.copy(language = lang) }
        viewModelScope.launch { prefsRepo.saveLanguage(lang) }
    }

    /** Wechselt zwischen Deutsch und Englisch. */
    fun toggleLanguage() {
        setLanguage(_uiState.value.language.other())
    }

    fun setLibrarySubMode(subMode: LibrarySubMode) {
        _uiState.update { it.copy(librarySubMode = subMode) }
    }

    fun togglePlayback() {
        val ctx = getApplication<Application>().applicationContext
        if (playbackStatus.value.isPlaying) {
            AudioEngineService.pausePlayback(ctx)
            _uiState.update { it.copy(isEditorPreviewActive = false, manualGammaOverlay = false) }
        } else {
            pushToEngine()
            AudioEngineService.startPlayback(ctx)
        }
    }

    /**
     * Setzt die Wiedergabe in Gang, wenn sie steht. Fuer Wege, die einen bereits
     * gesetzten Zustand nur hoerbar machen sollen (Rueckfallpfad der Expansion
     * Packs, falls ein Pack keinen Bibliothekseintrag hat). Laeuft die Wiedergabe
     * schon, bleibt sie unberuehrt.
     */
    fun startPlaybackIfStopped() {
        if (playbackStatus.value.isPlaying) return
        val ctx = getApplication<Application>().applicationContext
        pushToEngine()
        AudioEngineService.startPlayback(ctx)
    }

    fun stopAndResetSession() {
        val ctx = getApplication<Application>().applicationContext
        AudioEngineService.stopPlayback(ctx)
        _uiState.update { it.copy(isEditorPreviewActive = false, manualGammaOverlay = false) }
    }

    fun resetTimerOnly() {
        AudioEngine.resetTimer()
    }

    // --- Manual Studio Frequency Controls (exits multi-stage program mode cleanly) ---
    fun setBeatHz(hz: Float) {
        val clamped = ((hz.coerceIn(0.1f, 100f) * 100f).toInt() / 100f)
        _uiState.update {
            it.copy(
                beatHz = clamped,
                activeProgram = null,
                activePresetName = "Individuell (${BrainwaveBand.fromBeatHz(clamped).displayName})"
            )
        }
        pushToEngine()
        scheduleSave()
    }

    fun nudgeBeatHz(delta: Float) = setBeatHz(_uiState.value.beatHz + delta)

    fun setCarrierHz(hz: Float) {
        val clamped = ((hz.coerceIn(40f, 963f) * 10f).toInt() / 10f)
        _uiState.update { it.copy(carrierHz = clamped, activeProgram = null) }
        pushToEngine()
        scheduleSave()
    }

    fun nudgeCarrierHz(delta: Float) = setCarrierHz(_uiState.value.carrierHz + delta)

    fun selectBand(band: BrainwaveBand) {
        _uiState.update {
            it.copy(
                beatHz = band.defaultBeatHz,
                carrierHz = band.defaultCarrierHz,
                activeProgram = null,
                activePresetName = "${band.displayName}-Band (${band.rangeLabel})"
            )
        }
        pushToEngine()
        scheduleSave()
    }

    fun setEntrainmentMode(mode: EntrainmentMode) {
        _uiState.update { it.copy(mode = mode) }
        pushToEngine()
        scheduleSave()
    }

    fun setLockUserMode(locked: Boolean) {
        _uiState.update { it.copy(lockUserMode = locked) }
        viewModelScope.launch { prefsRepo.setLockUserMode(locked) }
    }

    fun toggleLockUserMode() {
        setLockUserMode(!_uiState.value.lockUserMode)
    }

    fun resetModeToProgramDefault() {
        val defaultMode = _uiState.value.activeProgram?.mode ?: return
        _uiState.update { it.copy(mode = defaultMode, manualDutyOverride = false) }
        pushToEngine()
        scheduleSave()
    }

    fun setCarrierWaveform(waveform: CarrierWaveform) {
        _uiState.update { it.copy(waveform = waveform) }
        pushToEngine()
        scheduleSave()
    }

    fun setIsochronicSoftness(value: Float) {
        _uiState.update { it.copy(isochronicSoftness = value.coerceIn(0f, 1f)) }
        pushToEngine()
        scheduleSave()
    }

    fun setIsochronicDutyCycle(value: Float) {
        _uiState.update {
            it.copy(
                isochronicDutyCycle = value.coerceIn(0.2f, 0.8f),
                manualDutyOverride = true
            )
        }
        pushToEngine()
        scheduleSave()
    }

    fun clearActiveProgram() {
        _uiState.update {
            it.copy(
                activeProgram = null,
                manualDutyOverride = false,
                activePresetName = "Individuell (${it.activeBand.displayName})"
            )
        }
        pushToEngine()
    }

    // --- Audio Mixing Console (direct lock-free thread-safe gain updates) ---
    fun setToneVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _uiState.update { it.copy(mixer = it.mixer.copy(toneVolume = clamped, toneMuted = false)) }
        AudioEngine.setToneVolume(clamped)
        scheduleSave()
    }

    fun setAmbientVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _uiState.update { it.copy(mixer = it.mixer.copy(ambientVolume = clamped, ambientMuted = false)) }
        AudioEngine.setAmbientVolume(clamped)
        scheduleSave()
    }

    fun setCrossfader(value: Float) {
        val snapped = if (kotlin.math.abs(value) < 0.035f) 0f else value.coerceIn(-1f, 1f)
        _uiState.update { it.copy(mixer = it.mixer.copy(crossfader = snapped)) }
        AudioEngine.setCrossfader(snapped)
        scheduleSave()
    }

    fun setMasterVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _uiState.update { it.copy(mixer = it.mixer.copy(masterVolume = clamped)) }
        AudioEngine.setMasterVolume(clamped)
    }

    fun setStereoBalance(balance: Float) {
        val snapped = if (kotlin.math.abs(balance) < 0.04f) 0f else balance.coerceIn(-1f, 1f)
        _uiState.update { it.copy(mixer = it.mixer.copy(stereoBalance = snapped)) }
        AudioEngine.setStereoBalance(snapped)
    }

    fun toggleToneMute() {
        val next = !_uiState.value.mixer.toneMuted
        _uiState.update { it.copy(mixer = it.mixer.copy(toneMuted = next)) }
        AudioEngine.setToneMuted(next)
    }

    fun toggleAmbientMute() {
        val next = !_uiState.value.mixer.ambientMuted
        _uiState.update { it.copy(mixer = it.mixer.copy(ambientMuted = next)) }
        AudioEngine.setAmbientMuted(next)
    }

    // --- Ambient Soundscape Layers ---
    fun updateAmbientLayers(transform: (AmbientLayers) -> AmbientLayers) {
        _uiState.update {
            it.copy(
                ambientLayers = transform(it.ambientLayers),
                activeSceneId = null
            )
        }
        pushToEngine()
    }

    /** Wählt eine der 23 Dark Space Drones (Vol. 5) aus (0 = Aus, 1..23). */
    fun setDroneSphere(oneBasedIndex: Int) {
        val clamped = oneBasedIndex.coerceIn(0, DarkSpaceDroneV5.ALL.size)
        _uiState.update { state ->
            state.copy(
                ambientLayers = state.ambientLayers.copy(droneSphereIndex = clamped),
                activeSceneId = null,
                mixer = if (clamped > 0) state.mixer.copy(ambientMuted = false) else state.mixer
            )
        }
        pushToEngine()
    }

    /** Wählt eine der 36 Göttlichen Klangsphären (Vol. 6) aus (0 = Aus, 1..36). */
    fun setDivineSphere(oneBasedIndex: Int) {
        val clamped = oneBasedIndex.coerceIn(0, DivineSphereV6.COUNT)
        _uiState.update { state ->
            state.copy(
                ambientLayers = state.ambientLayers.copy(divineSphereIndex = clamped),
                activeSceneId = null,
                mixer = if (clamped > 0) state.mixer.copy(ambientMuted = false) else state.mixer
            )
        }
        pushToEngine()
    }

    fun applyAmbientScene(scene: AmbientScenePreset) {
        _uiState.update {
            it.copy(
                ambientLayers = scene.layers,
                activeSceneId = scene.id,
                mixer = it.mixer.copy(
                    crossfader = scene.crossfader,
                    ambientMuted = false
                )
            )
        }
        pushToEngine()
        scheduleSave()
    }

    // --- Oscilloscope Controls ---
    fun setOscilloscopeMode(mode: OscilloscopeMode) {
        _uiState.update { it.copy(oscilloscopeConfig = it.oscilloscopeConfig.copy(mode = mode)) }
    }

    fun cycleOscilloscopeZoom() {
        val next = when (_uiState.value.oscilloscopeConfig.timebaseZoom) {
            0.5f -> 1.0f
            1.0f -> 2.0f
            2.0f -> 4.0f
            else -> 0.5f
        }
        _uiState.update { it.copy(oscilloscopeConfig = it.oscilloscopeConfig.copy(timebaseZoom = next)) }
    }

    fun toggleScopeTrace(trace: String) {
        _uiState.update { state ->
            val cfg = state.oscilloscopeConfig
            val updated = when (trace) {
                "L" -> cfg.copy(showLeftWave = !cfg.showLeftWave)
                "R" -> cfg.copy(showRightWave = !cfg.showRightWave)
                "SUM" -> cfg.copy(showSumWave = !cfg.showSumWave)
                "ENV" -> cfg.copy(showEnvelope = !cfg.showEnvelope)
                "FREEZE" -> cfg.copy(frozen = !cfg.frozen)
                else -> cfg
            }
            state.copy(oscilloscopeConfig = updated)
        }
    }

    // --- Timer & Session Journey Config ---
    fun setTimerDuration(minutes: Int, infinite: Boolean = false) {
        _uiState.update {
            it.copy(
                activeProgram = if (infinite) null else it.activeProgram,
                timerConfig = it.timerConfig.copy(
                    durationMinutes = minutes.coerceIn(1, 180),
                    isInfinite = infinite
                )
            )
        }
        pushToEngine()
        if (!playbackStatus.value.isPlaying) {
            AudioEngine.resetTimer()
        }
        scheduleSave()
    }

    fun setFadeInSeconds(seconds: Int) {
        _uiState.update { it.copy(timerConfig = it.timerConfig.copy(fadeInSeconds = seconds)) }
        pushToEngine()
    }

    fun setFadeOutSeconds(seconds: Int) {
        _uiState.update { it.copy(timerConfig = it.timerConfig.copy(fadeOutSeconds = seconds)) }
        pushToEngine()
    }

    fun toggleEndBell(enabled: Boolean) {
        _uiState.update { it.copy(timerConfig = it.timerConfig.copy(endBellEnabled = enabled)) }
        pushToEngine()
    }

    fun toggleKeepScreenOn(enabled: Boolean) {
        _uiState.update { it.copy(timerConfig = it.timerConfig.copy(keepScreenOn = enabled)) }
    }

    fun toggleFrequencyRamp(enabled: Boolean) {
        _uiState.update { it.copy(timerConfig = it.timerConfig.copy(rampEnabled = enabled)) }
        pushToEngine()
    }

    fun setRampTargetBeatHz(hz: Float) {
        val clamped = ((hz.coerceIn(0.1f, 100f) * 100f).toInt() / 100f)
        _uiState.update { it.copy(timerConfig = it.timerConfig.copy(rampTargetBeatHz = clamped)) }
        pushToEngine()
    }

    // --- Multi-Stage BrainwavePreset Library Actions ---
    fun setProgramSearchQuery(query: String) {
        _uiState.update { it.copy(programSearchQuery = query) }
    }

    fun selectProgramCategory(category: ProgramCategory?, onlyCustom: Boolean = false) {
        _uiState.update {
            it.copy(
                selectedProgramCategory = category,
                showOnlyCustomPrograms = onlyCustom
            )
        }
    }

    /**
     * Loads a complete multi-stage BrainwavePreset directly into the DSP Engine,
     * Oscilloscope, Audio Mixing Console (ambient + crossfader), and Session Timer!
     */
    /** Widget-Deep-Link: startet die Sitzung direkt. */
    fun launchProgramById(id: String) {
        launchedViaDeepLink = true
        // Eigene Programme kommen asynchron aus DataStore: auf die vollständige Liste warten.
        viewModelScope.launch {
            val program = presetRepo.allProgramsFlow.first().find { it.id == id } ?: return@launch
            applyBrainwaveProgram(program)
        }
    }

    /**
     * Batch-Export: alle eigenen Programme als ZIP, eine JSON-Datei je Programm, nach
     * cacheDir/exports. Läuft auf Dispatchers.IO; liefert die Datei oder einen Fehler,
     * etwa wenn keine eigenen Programme vorhanden sind.
     */
    suspend fun exportOwnProgramsAsZip(): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val own = presetRepo.customProgramsFlow.first()
            check(own.isNotEmpty()) { "Keine eigenen Programme vorhanden" }
            val dir = File(getApplication<Application>().cacheDir, "exports").apply { mkdirs() }
            val zip = File(dir, "neuro-wave-presets.zip")
            val entries = own.mapIndexed { index, program ->
                PresetZip.entryNameFor(index, program.name) to presetRepo.exportProgramToJson(program)
            }
            FileOutputStream(zip).use { PresetZip.write(it, entries) }
            zip
        }
    }

    fun applyBrainwaveProgram(program: BrainwavePreset, autoPlay: Boolean = true, navigateToStudio: Boolean = true) {
            val context = getApplication<Application>()
            WidgetStateStore.get(context).recordSession(program.id, program.name, program.nameEn)
            val firstStage = program.stages.firstOrNull()
        val isSleep = program.category == ProgramCategory.SLEEP
        _uiState.update { state ->
            val effectiveMode = if (state.lockUserMode) state.mode else program.mode
            state.copy(
                activeProgram = program,
                activePresetName = program.name(state.language),
                beatHz = firstStage?.startBeatHz ?: state.beatHz,
                carrierHz = firstStage?.carrierHz ?: state.carrierHz,
                mode = effectiveMode,
                isochronicDutyCycle = firstStage?.isochronicDutyCycle ?: state.isochronicDutyCycle,
                manualDutyOverride = false,
                manualGammaOverlay = false,
                isEditorPreviewActive = false,
                ambientLayers = if (program.divineSphereIndex in 1..DivineSphereV6.COUNT) {
                    AmbientLayers(
                        ocean = 0f,
                        celestialPad = 0f,
                        templeBowls = 0f,
                        divineSphereIndex = program.divineSphereIndex
                    )
                } else if (program.droneSphereIndex in 1..DarkSpaceDroneV5.ALL.size) {
                    AmbientLayers(
                        ocean = 0f,
                        celestialPad = 0f,
                        templeBowls = 0f,
                        droneSphereIndex = program.droneSphereIndex
                    )
                } else {
                    program.defaultAmbientSound.toAmbientLayers()
                },
                activeSceneId = null,
                mixer = state.mixer.copy(
                    crossfader = program.defaultCrossfade,
                    toneMuted = false,
                    ambientMuted = program.divineSphereIndex == 0 &&
                        program.droneSphereIndex == 0 &&
                        program.defaultAmbientSound == DefaultAmbientSound.NONE
                ),
                timerConfig = state.timerConfig.copy(
                    durationMinutes = program.totalDurationMinutes,
                    isInfinite = false,
                    fadeInSeconds = 5,
                    fadeOutSeconds = 10,
                    endBellEnabled = !isSleep,
                    rampEnabled = false
                ),
                selectedTab = if (navigateToStudio) AppTab.STUDIO else state.selectedTab,
                snackbarMessage = "Programm „${program.name}“ geladen (${program.totalDurationMinutes} Min)"
            )
        }
        pushToEngine()
        AudioEngine.resetTimer()
        scheduleSave()
        if (autoPlay) {
            val ctx = getApplication<Application>().applicationContext
            AudioEngineService.startPlayback(ctx)
        }
    }

    fun duplicateProgramIntoEditor(program: BrainwavePreset) {
        viewModelScope.launch {
            val copy = presetRepo.duplicateProgram(program)
            loadProgramIntoEditor(copy)
            _uiState.update { it.copy(snackbarMessage = "Kopie „${copy.name}“ im Editor geöffnet") }
        }
    }

    fun loadProgramIntoEditor(program: BrainwavePreset) {
        editorUndoStack.clear()
        _uiState.update { state ->
            val s = Strings.of(state.language)
            val baseName = program.name(state.language)
            val baseDesc = program.description(state.language)
            state.copy(
                selectedTab = AppTab.EDITOR,
                isEditorPreviewActive = false,
                editorCanUndo = false,
                editorDraft = ProgramEditorDraft(
                    editingId = if (program.isCustom) program.id else null,
                    name = if (program.isCustom) program.name else s.editorCustomVersionName(baseName),
                    category = program.category,
                    description = if (program.isCustom) program.description else baseDesc,
                    mode = program.mode,
                    defaultAmbientSound = program.defaultAmbientSound,
                    defaultCrossfade = program.defaultCrossfade,
                    divineSphereIndex = program.divineSphereIndex.coerceIn(0, DivineSphereV6.COUNT),
                    droneSphereIndex = program.droneSphereIndex.coerceIn(0, DarkSpaceDroneV5.ALL.size),
                    stages = program.stages.mapIndexed { idx, st ->
                        st.copy(id = "edit_${System.currentTimeMillis()}_$idx")
                    },
                    selectedStageIndex = 0
                )
            )
        }
    }

    fun deleteCustomProgram(programId: String) {
        viewModelScope.launch {
            presetRepo.deleteCustomProgram(programId)
            _uiState.update { state ->
                val msg = if (state.language.isEnglish) "Custom program deleted" else "Eigenes Programm gelöscht"
                state.copy(
                    activeProgram = if (state.activeProgram?.id == programId) null else state.activeProgram,
                    editorDraft = if (state.editorDraft.editingId == programId) {
                        state.editorDraft.copy(editingId = null)
                    } else state.editorDraft,
                    snackbarMessage = msg
                )
            }
        }
    }

    fun exportProgramJson(program: BrainwavePreset): String = presetRepo.exportProgramToJson(program)

    fun exportCustomProgramsJson(): String? {
        val custom = _uiState.value.allPrograms.filter { it.isCustom }
        if (custom.isEmpty()) return null
        return presetRepo.exportProgramsToJson(custom)
    }

    fun suggestedJsonFileName(program: BrainwavePreset? = null): String {
        val raw = program?.name ?: "neurowave_eigene_presets"
        return presetRepo.sanitizeJsonFileName(raw)
    }

    fun suggestedDraftJsonFileName(): String {
        val raw = _uiState.value.editorDraft.name.trim().ifEmpty { "neurowave_programm" }
        return presetRepo.sanitizeJsonFileName(raw)
    }

    fun exportCurrentDraftJson(): String {
        val state = _uiState.value
        val preset = state.editorDraft.toBrainwavePreset(strings = Strings.of(state.language))
        return presetRepo.exportProgramToJson(preset)
    }

    /** Schreibt ein einzelnes Preset als UTF-8-.json-Datei über den System-Dateimanager (SAF). */
    fun exportProgramToUri(program: BrainwavePreset, uri: Uri) {
        writeJsonToUri(uri, exportProgramJson(program))
    }

    /** Schreibt den aktuellen Editor-Entwurf als .json-Datei über den System-Dateimanager (SAF). */
    fun exportCurrentDraftToUri(uri: Uri) {
        writeJsonToUri(uri, exportCurrentDraftJson())
    }

    /** Schreibt alle selbst erstellten Presets als .json-Bundle über den System-Dateimanager (SAF). */
    fun exportCustomProgramsToUri(uri: Uri) {
        val s = Strings.of(_uiState.value.language)
        val json = exportCustomProgramsJson()
        if (json == null) {
            _uiState.update { it.copy(snackbarMessage = s.jsonNoOwnToExport) }
            return
        }
        writeJsonToUri(uri, json)
    }

    private fun writeJsonToUri(uri: Uri, jsonContent: String) {
        val s = Strings.of(_uiState.value.language)
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val resolver = getApplication<Application>().contentResolver
                    val out = resolver.openOutputStream(uri)
                        ?: error("Ausgabedatei konnte nicht geöffnet werden")
                    out.use { stream ->
                        stream.write(jsonContent.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    }
                }
            }
            result.onSuccess {
                _uiState.update { it.copy(snackbarMessage = s.jsonSavedFileSuccess) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(snackbarMessage = "${s.jsonFileErrorPrefix}: ${err.message ?: err.javaClass.simpleName}")
                }
            }
        }
    }

    /** Erzeugt eine temporäre .json-Datei im FileProvider-Cache zum direkten Teilen. */
    fun createShareableJsonFile(program: BrainwavePreset): Result<File> {
        return presetRepo.writeJsonToExportsCache(
            fileName = suggestedJsonFileName(program),
            jsonContent = exportProgramJson(program)
        )
    }

    /** Erzeugt eine temporäre .json-Datei für den aktuellen Editor-Entwurf zum Teilen. */
    fun createShareableCurrentDraftJsonFile(): Result<File> {
        return presetRepo.writeJsonToExportsCache(
            fileName = suggestedDraftJsonFileName(),
            jsonContent = exportCurrentDraftJson()
        )
    }

    /** Erzeugt eine temporäre .json-Bundle-Datei aller eigenen Presets zum Teilen. */
    fun createShareableCustomPresetsJsonFile(): Result<File> {
        val json = exportCustomProgramsJson()
            ?: return Result.failure(IllegalStateException(Strings.of(_uiState.value.language).jsonNoOwnToExport))
        return presetRepo.writeJsonToExportsCache(
            fileName = "neurowave_eigene_presets.json",
            jsonContent = json
        )
    }

    /** Liest eine .json-Datei über den Android-Dateimanager (SAF) und importiert alle enthaltenen Presets. */
    fun importProgramsFromUri(uri: Uri, loadSingleIntoEditor: Boolean = false) {
        val s = Strings.of(_uiState.value.language)
        viewModelScope.launch {
            val textResult = withContext(Dispatchers.IO) {
                runCatching {
                    val resolver = getApplication<Application>().contentResolver
                    val input = resolver.openInputStream(uri)
                        ?: error("Datei konnte nicht gelesen werden")
                    input.bufferedReader(Charsets.UTF_8).use { it.readText() }
                }
            }
            textResult.onFailure { err ->
                _uiState.update {
                    it.copy(snackbarMessage = "${s.jsonFileErrorPrefix}: ${err.message ?: err.javaClass.simpleName}")
                }
                return@launch
            }
            val jsonText = textResult.getOrThrow()
            val importResult = presetRepo.importProgramsFromJson(jsonText)
            importResult.onSuccess { imported ->
                if (loadSingleIntoEditor && imported.size == 1) {
                    loadProgramIntoEditor(imported.first())
                }
                _uiState.update {
                    it.copy(
                        snackbarMessage = s.jsonImportedSummary(imported.size, imported.first().name)
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(snackbarMessage = "${s.jsonFileErrorPrefix}: ${err.message ?: "Ungültiges JSON"}")
                }
            }
        }
    }

    fun importProgramFromJson(jsonText: String) {
        val s = Strings.of(_uiState.value.language)
        viewModelScope.launch {
            val res = presetRepo.importProgramsFromJson(jsonText)
            res.onSuccess { imported ->
                if (imported.size == 1) {
                    loadProgramIntoEditor(imported.first())
                }
                _uiState.update {
                    it.copy(snackbarMessage = s.jsonImportedSummary(imported.size, imported.first().name))
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(snackbarMessage = "${s.jsonFileErrorPrefix}: ${err.message ?: "Ungültiges JSON"}")
                }
            }
        }
    }

    // --- Programm-Studio Editor Mutations ---
    private fun pushEditorUndoSnapshot(previous: ProgramEditorDraft) {
        if (editorUndoStack.lastOrNull() == previous) return
        editorUndoStack.addLast(previous)
        while (editorUndoStack.size > 25) editorUndoStack.removeFirst()
    }

    private fun buildEditorAmbientLayers(draft: ProgramEditorDraft): AmbientLayers =
        when {
            draft.divineSphereIndex in 1..DivineSphereV6.COUNT -> AmbientLayers(
                ocean = 0f,
                celestialPad = 0f,
                templeBowls = 0f,
                divineSphereIndex = draft.divineSphereIndex
            )
            draft.droneSphereIndex in 1..DarkSpaceDroneV5.ALL.size -> AmbientLayers(
                ocean = 0f,
                celestialPad = 0f,
                templeBowls = 0f,
                droneSphereIndex = draft.droneSphereIndex
            )
            else -> draft.defaultAmbientSound.toAmbientLayers()
        }

    private fun syncLiveEditorPreviewIfActive() {
        val state = _uiState.value
        if (!state.isEditorPreviewActive || !playbackStatus.value.isPlaying) return
        val d = state.editorDraft
        val stage = d.selectedStage ?: return
        val s = Strings.of(state.language)
        _uiState.update { cur ->
            cur.copy(
                activeProgram = null,
                activePresetName = s.editorPreviewLabel(stage.label),
                beatHz = stage.startBeatHz.coerceIn(0.1f, 100f),
                carrierHz = stage.carrierHz.coerceIn(40f, 963f),
                mode = d.mode,
                isochronicDutyCycle = stage.isochronicDutyCycle.coerceIn(0.2f, 0.8f),
                manualGammaOverlay = stage.gammaPulseOverlay,
                ambientLayers = buildEditorAmbientLayers(d),
                mixer = cur.mixer.copy(
                    crossfader = d.defaultCrossfade.coerceIn(-1f, 1f),
                    toneMuted = false,
                    ambientMuted = d.divineSphereIndex == 0 &&
                        d.droneSphereIndex == 0 &&
                        d.defaultAmbientSound == DefaultAmbientSound.NONE
                )
            )
        }
        pushToEngine()
    }

    fun updateEditorDraft(
        recordUndo: Boolean = false,
        transform: (ProgramEditorDraft) -> ProgramEditorDraft
    ) {
        _uiState.update { state ->
            val updated = transform(state.editorDraft)
            if (updated == state.editorDraft) return@update state
            if (recordUndo) pushEditorUndoSnapshot(state.editorDraft)
            state.copy(
                editorDraft = updated,
                editorCanUndo = editorUndoStack.isNotEmpty()
            )
        }
        syncLiveEditorPreviewIfActive()
    }

    fun undoEditorChange() {
        val previous = editorUndoStack.removeLastOrNull() ?: return
        _uiState.update { state ->
            val s = Strings.of(state.language)
            state.copy(
                editorDraft = previous,
                editorCanUndo = editorUndoStack.isNotEmpty(),
                snackbarMessage = s.editorUndoneNotice()
            )
        }
        syncLiveEditorPreviewIfActive()
    }

    fun resetEditorDraft() {
        _uiState.update { state ->
            pushEditorUndoSnapshot(state.editorDraft)
            state.copy(
                editorDraft = EditorTemplate.ALPHA_THETA.createDraft(state.language),
                editorCanUndo = editorUndoStack.isNotEmpty()
            )
        }
        syncLiveEditorPreviewIfActive()
    }

    fun applyEditorTemplate(template: EditorTemplate) {
        _uiState.update { state ->
            pushEditorUndoSnapshot(state.editorDraft)
            val s = Strings.of(state.language)
            state.copy(
                editorDraft = template.createDraft(state.language),
                editorCanUndo = editorUndoStack.isNotEmpty(),
                snackbarMessage = s.editorTemplateAppliedNotice(template.label(state.language))
            )
        }
        syncLiveEditorPreviewIfActive()
    }

    fun addEditorStage() {
        _uiState.update { state ->
            val d = state.editorDraft
            pushEditorUndoSnapshot(d)
            val s = Strings.of(state.language)
            val prev = d.stages.lastOrNull()
            val startHz = prev?.endBeatHz ?: 10.0f
            val newStage = FrequencyStage(
                id = "st_${System.currentTimeMillis()}",
                label = "${s.editorPhase} ${d.stages.size + 1}",
                durationMinutes = 10,
                startBeatHz = startHz,
                endBeatHz = startHz,
                carrierHz = prev?.carrierHz ?: 256f,
                isochronicDutyCycle = prev?.isochronicDutyCycle ?: 0.50f
            )
            val updatedList = d.stages + newStage
            state.copy(
                editorDraft = d.copy(
                    stages = updatedList,
                    selectedStageIndex = updatedList.lastIndex
                ),
                editorCanUndo = editorUndoStack.isNotEmpty()
            )
        }
        syncLiveEditorPreviewIfActive()
    }

    fun duplicateEditorStage(index: Int) {
        _uiState.update { state ->
            val d = state.editorDraft
            if (index !in d.stages.indices) return@update state
            pushEditorUndoSnapshot(d)
            val src = d.stages[index]
            val suffix = if (state.language.isEnglish) " (Copy)" else " (Kopie)"
            val copy = src.copy(
                id = "st_${System.currentTimeMillis()}_dup",
                label = src.label.removeSuffix(suffix) + suffix
            )
            val mutable = d.stages.toMutableList()
            val insertAt = index + 1
            mutable.add(insertAt, copy)
            state.copy(
                editorDraft = d.copy(stages = mutable, selectedStageIndex = insertAt),
                editorCanUndo = editorUndoStack.isNotEmpty()
            )
        }
        syncLiveEditorPreviewIfActive()
    }

    fun smoothLinkEditorStages() {
        _uiState.update { state ->
            val d = state.editorDraft
            if (d.stages.size < 2) return@update state
            pushEditorUndoSnapshot(d)
            val s = Strings.of(state.language)
            val linked = d.stages.mapIndexed { idx, st ->
                if (idx == 0) st else st.copy(startBeatHz = d.stages[idx - 1].endBeatHz)
            }
            state.copy(
                editorDraft = d.copy(stages = linked),
                editorCanUndo = editorUndoStack.isNotEmpty(),
                snackbarMessage = s.editorSmoothedNotice()
            )
        }
        syncLiveEditorPreviewIfActive()
    }

    fun updateEditorStage(
        index: Int,
        recordUndo: Boolean = false,
        transform: (FrequencyStage) -> FrequencyStage
    ) {
        _uiState.update { state ->
            val d = state.editorDraft
            if (index !in d.stages.indices) return@update state
            val updatedStage = transform(d.stages[index])
            if (updatedStage == d.stages[index]) return@update state
            if (recordUndo) pushEditorUndoSnapshot(d)
            val mutable = d.stages.toMutableList()
            mutable[index] = updatedStage
            state.copy(
                editorDraft = d.copy(stages = mutable),
                editorCanUndo = editorUndoStack.isNotEmpty()
            )
        }
        syncLiveEditorPreviewIfActive()
    }

    fun moveEditorStage(index: Int, delta: Int) {
        _uiState.update { state ->
            val d = state.editorDraft
            val target = index + delta
            if (index !in d.stages.indices || target !in d.stages.indices) return@update state
            pushEditorUndoSnapshot(d)
            val mutable = d.stages.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(target, item)
            state.copy(
                editorDraft = d.copy(stages = mutable, selectedStageIndex = target),
                editorCanUndo = editorUndoStack.isNotEmpty()
            )
        }
        syncLiveEditorPreviewIfActive()
    }

    fun deleteEditorStage(index: Int) {
        _uiState.update { state ->
            val d = state.editorDraft
            if (d.stages.size <= 1 || index !in d.stages.indices) return@update state
            pushEditorUndoSnapshot(d)
            val mutable = d.stages.toMutableList()
            mutable.removeAt(index)
            val nextIdx = index.coerceAtMost(mutable.lastIndex)
            state.copy(
                editorDraft = d.copy(stages = mutable, selectedStageIndex = nextIdx),
                editorCanUndo = editorUndoStack.isNotEmpty()
            )
        }
        syncLiveEditorPreviewIfActive()
    }

    /**
     * Live audio & oscilloscope preview of the currently selected stage in the Editor!
     * Toggles stop if already previewing, and reflects 40 Hz gamma overlay + Vol. 5/6 spheres.
     */
    fun previewSelectedEditorStage() {
        val ctx = getApplication<Application>().applicationContext
        val currentState = _uiState.value
        if (currentState.isEditorPreviewActive && playbackStatus.value.isPlaying) {
            AudioEngineService.pausePlayback(ctx)
            _uiState.update { it.copy(isEditorPreviewActive = false, manualGammaOverlay = false) }
            return
        }
        val d = currentState.editorDraft
        val stage = d.selectedStage ?: return
        val s = Strings.of(currentState.language)
        _uiState.update { state ->
            state.copy(
                activeProgram = null,
                isEditorPreviewActive = true,
                activePresetName = s.editorPreviewLabel(stage.label),
                beatHz = stage.startBeatHz.coerceIn(0.1f, 100f),
                carrierHz = stage.carrierHz.coerceIn(40f, 963f),
                mode = d.mode,
                isochronicDutyCycle = stage.isochronicDutyCycle.coerceIn(0.2f, 0.8f),
                manualGammaOverlay = stage.gammaPulseOverlay,
                ambientLayers = buildEditorAmbientLayers(d),
                mixer = state.mixer.copy(
                    crossfader = d.defaultCrossfade.coerceIn(-1f, 1f),
                    toneMuted = false,
                    ambientMuted = d.divineSphereIndex == 0 &&
                        d.droneSphereIndex == 0 &&
                        d.defaultAmbientSound == DefaultAmbientSound.NONE
                )
            )
        }
        pushToEngine()
        AudioEngineService.startPlayback(ctx)
    }

    fun saveEditorProgram(andPlay: Boolean, asNewCopy: Boolean = false) {
        val state = _uiState.value
        val d = state.editorDraft
        if (d.stages.isEmpty()) return
        val s = Strings.of(state.language)
        val newId = if (asNewCopy) "custom_prog_${System.currentTimeMillis()}" else null
        val preset = d.toBrainwavePreset(idOverride = newId, strings = s)
        viewModelScope.launch {
            presetRepo.saveCustomProgram(preset)
            _uiState.update { cur ->
                cur.copy(
                    editorDraft = cur.editorDraft.copy(editingId = preset.id),
                    isEditorPreviewActive = false,
                    snackbarMessage = s.editorSavedNotice(preset.name)
                )
            }
            if (andPlay) {
                applyBrainwaveProgram(preset, autoPlay = true, navigateToStudio = true)
            }
        }
    }

    // --- LunarSight Explorer Single-Frequency Controls ---
    fun setExplorerSearchQuery(query: String) {
        _uiState.update { it.copy(explorerSearchQuery = query) }
    }

    fun setExplorerCategory(category: PresetCategory) {
        _uiState.update { it.copy(selectedExplorerCategory = category) }
    }

    fun applySingleFrequencyPreset(preset: FrequencyPreset, autoPlay: Boolean = true) {
        _uiState.update {
            it.copy(
                activeProgram = null,
                isEditorPreviewActive = false,
                manualDutyOverride = false,
                manualGammaOverlay = false,
                beatHz = preset.beatHz,
                carrierHz = preset.recommendedCarrierHz,
                mode = if (it.lockUserMode) it.mode else preset.recommendedMode,
                activePresetName = preset.name,
                selectedTab = AppTab.STUDIO
            )
        }
        pushToEngine()
        scheduleSave()
        if (autoPlay && !playbackStatus.value.isPlaying) {
            val ctx = getApplication<Application>().applicationContext
            AudioEngineService.startPlayback(ctx)
        }
    }

    fun toggleFavorite(presetId: String) {
        viewModelScope.launch { prefsRepo.toggleFavorite(presetId) }
    }

    fun saveCurrentAsSinglePreset(name: String, description: String) {
        val s = _uiState.value
        val trimmedName = name.trim().ifEmpty { "Mein Preset ${s.beatHz} Hz" }
        val trimmedDesc = description.trim().ifEmpty {
            "Individuelle Einstellung: ${s.beatHz} Hz ${s.mode.shortName} auf ${s.carrierHz} Hz Träger."
        }
        val preset = FrequencyPreset(
            id = "custom_${System.currentTimeMillis()}",
            name = trimmedName,
            beatHz = s.beatHz,
            recommendedCarrierHz = s.carrierHz,
            band = s.activeBand,
            category = PresetCategory.CUSTOM,
            recommendedMode = s.mode,
            shortTag = "Eigenes Preset",
            description = trimmedDesc,
            sourceRef = "Eigene Auswahl",
            isCustom = true
        )
        viewModelScope.launch { prefsRepo.saveCustomPreset(preset) }
    }

    fun deleteCustomSinglePreset(presetId: String) {
        viewModelScope.launch { prefsRepo.deleteCustomPreset(presetId) }
    }

    private fun pushToEngine() {
        val s = _uiState.value
        AudioEngine.updateParams(
            DspParams(
                carrierHz = s.carrierHz,
                beatHz = s.beatHz,
                mode = s.mode,
                waveform = s.waveform,
                isochronicSoftness = s.isochronicSoftness,
                isochronicDutyCycle = s.isochronicDutyCycle,
                overrideStageDutyCycle = s.manualDutyOverride,
                manualGammaOverlay = s.manualGammaOverlay,
                ambientLayers = s.ambientLayers,
                mixer = s.mixer,
                timerConfig = s.timerConfig,
                activeStages = s.activeProgram?.stages.orEmpty(),
                activeProgramName = s.activeProgram?.name(s.language),
                isEnglish = s.language.isEnglish
            )
        )
    }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(450)
            val s = _uiState.value
            prefsRepo.saveSessionSettings(
                beatHz = s.beatHz,
                carrierHz = s.carrierHz,
                mode = s.mode,
                waveform = s.waveform,
                isochronicSoftness = s.isochronicSoftness,
                isochronicDutyCycle = s.isochronicDutyCycle,
                toneVolume = s.mixer.toneVolume,
                ambientVolume = s.mixer.ambientVolume,
                crossfader = s.mixer.crossfader,
                timerMinutes = s.timerConfig.durationMinutes
            )
        }
    }
}
