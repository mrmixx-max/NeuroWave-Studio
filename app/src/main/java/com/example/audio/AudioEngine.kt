package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import com.example.model.AmbientLayers
import com.example.model.CarrierWaveform
import com.example.model.EntrainmentMode
import com.example.model.FrequencyStage
import com.example.model.MixerState
import com.example.model.OscilloscopeSnapshot
import com.example.model.SessionTimerConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Immutable parameter bundle for the real-time DSP synthesis thread.
 */
data class DspParams(
    val carrierHz: Float = 200f,
    val beatHz: Float = 7.83f,
    val mode: EntrainmentMode = EntrainmentMode.BINAURAL,
    val waveform: CarrierWaveform = CarrierWaveform.SINE,
    val isochronicSoftness: Float = 0.45f,
    val isochronicDutyCycle: Float = 0.5f,
    /** When true, user-adjusted duty cycle overrides the stage default live during multi-stage playback. */
    val overrideStageDutyCycle: Boolean = false,
    /** Optional 40 Hz gamma overlay for single-stage / editor live preview mode. */
    val manualGammaOverlay: Boolean = false,
    val ambientLayers: AmbientLayers = AmbientLayers(),
    val mixer: MixerState = MixerState(),
    val timerConfig: SessionTimerConfig = SessionTimerConfig(),
    /** Optional multi-stage BrainwavePreset program stages for automatic real-time ramping. */
    val activeStages: List<FrequencyStage> = emptyList(),
    val activeProgramName: String? = null,
    /**
     * Sprache fuer Texte, die ausserhalb der Compose-Oberflaeche entstehen —
     * vor allem die Medienbenachrichtigung des Vordergrunddienstes. Die
     * Oberflaeche selbst liest die Sprache aus dem Zustand, nicht von hier.
     */
    val isEnglish: Boolean = false
)

/**
 * Live playback & multi-stage timer telemetry published to the UI and ForegroundService.
 */
data class EnginePlaybackStatus(
    val isPlaying: Boolean = false,
    val remainingSeconds: Long = 30L * 60L,
    val elapsedSeconds: Long = 0L,
    val totalDurationSeconds: Long = 30L * 60L,
    val isInfinite: Boolean = false,
    val activeBeatHz: Float = 7.83f,
    val activeCarrierHz: Float = 200f,
    val sessionCompleted: Boolean = false,
    val activeStageIndex: Int = 0,
    val totalStages: Int = 0,
    val activeStageLabel: String = "",
    val activeStageRemainingSeconds: Long = 0L
)

/**
 * High-precision 44.1 kHz 16-bit Stereo PCM AudioEngine built on Android [AudioTrack].
 *
 * Handles:
 * - Dual-oscillator generation for Binaural, Isochronous, Monaural, Bilateral & Combined (Hybrid) modes
 * - Real-time stereo mixing with the procedural AmbientSynthesizer (6 nature soundscapes + 4 composed music engines)
 * - Lock-free, thread-safe volume controls (AtomicInteger IEEE-754 float bits & AtomicBoolean mutes)
 * - Smooth Equal-Power (cos/sin) A/B crossfading with per-sample slew-rate limiting (zero clicks/zipper noise)
 * - Multi-stage BrainwavePreset automatic frequency ramping, fade-in/fade-out, end gong, and live oscilloscope telemetry
 */
object AudioEngine {

    private const val SAMPLE_RATE = 44100
    private const val TWO_PI = 2.0 * PI
    private const val INV_SR = 1.0 / SAMPLE_RATE
    private const val CHUNK_FRAMES = 512
    private const val SCOPE_SIZE = 256
    private const val SPECTRUM_BINS = 28
    /** Stützstellen der Hüllkurve — bei 44,1 kHz rund eine Sekunde */
    private const val ENV_LEN = 256

    // Atomic parameter snapshot for lock-free audio thread reads
    private val paramsRef = AtomicReference(DspParams())

    // Dedicated lock-free thread-safe gain & crossfader atomics (IEEE-754 raw float bits)
    private val toneVolumeBits = AtomicInteger(0.72f.toRawBits())
    private val ambientVolumeBits = AtomicInteger(0.68f.toRawBits())
    private val crossfaderBits = AtomicInteger(0.0f.toRawBits())
    private val masterVolumeBits = AtomicInteger(0.85f.toRawBits())
    private val stereoBalanceBits = AtomicInteger(0.0f.toRawBits())
    private val toneMutedFlag = AtomicBoolean(false)
    private val ambientMutedFlag = AtomicBoolean(false)

    // Lifecycle synchronization flags
    private val running = AtomicBoolean(false)
    private val pauseRequested = AtomicBoolean(false)
    private val lifecycleLock = Any()

    // --- Aufnahme / Export (WAV bzw. M4A/AAC) ---
    @Volatile
    var recorder: PcmRecorder? = null
        private set

    val isRecording: Boolean get() = recorder != null

    /**
     * Startet eine Aufnahme der fertig gemischten Ausgabe.
     * Ohne Wirkung, wenn bereits eine Aufnahme laeuft.
     */
    fun startRecording(dir: java.io.File, format: RecordFormat): PcmRecorder {
        recorder?.let { return it }
        val rec = PcmRecorder.start(
            dir, "NeuroWave", format,
            SAMPLE_RATE, 2, CHUNK_FRAMES * 2
        )
        recorder = rec
        return rec
    }

    /** Beendet die Aufnahme und gibt den Recorder (mit fertiger Datei) zurueck. */
    fun stopRecording(): PcmRecorder? {
        val r = recorder ?: return null
        recorder = null
        r.stop()
        return r
    }

    @Volatile
    private var audioThread: Thread? = null

    @Volatile
    private var sessionElapsedSec: Double = 0.0

    private var endBellRemainingSec: Double = 0.0
    private var endBellPhase1 = 0.0
    private var endBellPhase2 = 0.0
    private var endBellPhase3 = 0.0
    private var endBellAge = 0.0

    private val _status = MutableStateFlow(EnginePlaybackStatus())
    val status: StateFlow<EnginePlaybackStatus> = _status.asStateFlow()

    private val _oscilloscope = MutableStateFlow(OscilloscopeSnapshot())
    val oscilloscope: StateFlow<OscilloscopeSnapshot> = _oscilloscope.asStateFlow()

    @Volatile
    var onSessionFinishedCallback: (() -> Unit)? = null

    // --- Thread-Safe Direct Volume & Crossfader Controls ---

    fun setToneVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        toneVolumeBits.set(clamped.toRawBits())
        toneMutedFlag.set(false)
        paramsRef.updateAndGet { it.copy(mixer = it.mixer.copy(toneVolume = clamped, toneMuted = false)) }
    }

    fun setAmbientVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        ambientVolumeBits.set(clamped.toRawBits())
        ambientMutedFlag.set(false)
        paramsRef.updateAndGet { it.copy(mixer = it.mixer.copy(ambientVolume = clamped, ambientMuted = false)) }
    }

    /**
     * Thread-safe Equal-Power Crossfader position:
     * -1.0f = 100% Brainwave Oscillator (Track A)
     *  0.0f = 50/50 Harmonic Equal-Power Blend
     * +1.0f = 100% Ambient Soundscape (Track B)
     */
    fun setCrossfader(position: Float) {
        val clamped = position.coerceIn(-1f, 1f)
        crossfaderBits.set(clamped.toRawBits())
        paramsRef.updateAndGet { it.copy(mixer = it.mixer.copy(crossfader = clamped)) }
    }

    fun setMasterVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        masterVolumeBits.set(clamped.toRawBits())
        paramsRef.updateAndGet { it.copy(mixer = it.mixer.copy(masterVolume = clamped)) }
    }

    fun setStereoBalance(balance: Float) {
        val clamped = balance.coerceIn(-1f, 1f)
        stereoBalanceBits.set(clamped.toRawBits())
        paramsRef.updateAndGet { it.copy(mixer = it.mixer.copy(stereoBalance = clamped)) }
    }

    fun setToneMuted(muted: Boolean) {
        toneMutedFlag.set(muted)
        paramsRef.updateAndGet { it.copy(mixer = it.mixer.copy(toneMuted = muted)) }
    }

    fun setAmbientMuted(muted: Boolean) {
        ambientMutedFlag.set(muted)
        paramsRef.updateAndGet { it.copy(mixer = it.mixer.copy(ambientMuted = muted)) }
    }

    fun setEntrainmentMode(mode: EntrainmentMode) {
        paramsRef.updateAndGet { it.copy(mode = mode) }
    }

    fun setFrequencies(carrierHz: Float, beatHz: Float) {
        val c = carrierHz.coerceIn(40f, 963f)
        val b = beatHz.coerceIn(0.1f, 100f)
        paramsRef.updateAndGet { it.copy(carrierHz = c, beatHz = b) }
        if (!running.get()) {
            _status.value = _status.value.copy(activeCarrierHz = c, activeBeatHz = b)
            _oscilloscope.value = _oscilloscope.value.copy(activeCarrierHz = c, activeBeatHz = b)
        }
    }

    fun updateParams(newParams: DspParams) {
        // Sync dedicated lock-free gain atomics atomically
        toneVolumeBits.set(newParams.mixer.toneVolume.coerceIn(0f, 1f).toRawBits())
        ambientVolumeBits.set(newParams.mixer.ambientVolume.coerceIn(0f, 1f).toRawBits())
        crossfaderBits.set(newParams.mixer.crossfader.coerceIn(-1f, 1f).toRawBits())
        masterVolumeBits.set(newParams.mixer.masterVolume.coerceIn(0f, 1f).toRawBits())
        stereoBalanceBits.set(newParams.mixer.stereoBalance.coerceIn(-1f, 1f).toRawBits())
        toneMutedFlag.set(newParams.mixer.toneMuted)
        ambientMutedFlag.set(newParams.mixer.ambientMuted)

        val old = paramsRef.getAndSet(newParams)
        val totalSec = computeTotalSeconds(newParams)
        val stagesChanged = old.activeStages != newParams.activeStages
        val durationChanged = old.timerConfig.durationMinutes != newParams.timerConfig.durationMinutes
        if (!running.get() || stagesChanged) {
            if (stagesChanged) {
                sessionElapsedSec = 0.0
            }
            val resetRemaining = if (stagesChanged || durationChanged || sessionElapsedSec == 0.0) {
                totalSec
            } else {
                (totalSec - sessionElapsedSec.toLong()).coerceAtLeast(0L)
            }
            val firstStage = newParams.activeStages.firstOrNull()
            val previewBeat = firstStage?.startBeatHz ?: newParams.beatHz
            val previewCarrier = firstStage?.carrierHz ?: newParams.carrierHz
            _status.value = _status.value.copy(
                elapsedSeconds = if (stagesChanged) 0L else _status.value.elapsedSeconds,
                remainingSeconds = resetRemaining,
                totalDurationSeconds = totalSec,
                isInfinite = newParams.timerConfig.isInfinite && newParams.activeStages.isEmpty(),
                sessionCompleted = if (stagesChanged) false else _status.value.sessionCompleted,
                activeBeatHz = previewBeat,
                activeCarrierHz = previewCarrier,
                activeStageIndex = 0,
                totalStages = newParams.activeStages.size,
                activeStageLabel = firstStage?.label.orEmpty(),
                activeStageRemainingSeconds = (firstStage?.durationMinutes?.coerceAtLeast(1)?.toLong() ?: 0L) * 60L
            )
            _oscilloscope.value = _oscilloscope.value.copy(
                activeBeatHz = previewBeat,
                activeCarrierHz = previewCarrier
            )
        }
    }

    fun getParams(): DspParams = paramsRef.get()

    fun resetTimer() {
        sessionElapsedSec = 0.0
        val p = paramsRef.get()
        val total = computeTotalSeconds(p)
        val firstStage = p.activeStages.firstOrNull()
        val firstBeat = firstStage?.startBeatHz ?: p.beatHz
        val firstCarrier = firstStage?.carrierHz ?: p.carrierHz
        _status.value = _status.value.copy(
            elapsedSeconds = 0L,
            remainingSeconds = total,
            totalDurationSeconds = total,
            isInfinite = p.timerConfig.isInfinite && p.activeStages.isEmpty(),
            activeBeatHz = firstBeat,
            activeCarrierHz = firstCarrier,
            sessionCompleted = false,
            activeStageIndex = 0,
            totalStages = p.activeStages.size,
            activeStageLabel = firstStage?.label.orEmpty(),
            activeStageRemainingSeconds = (firstStage?.durationMinutes?.coerceAtLeast(1)?.toLong() ?: 0L) * 60L
        )
        _oscilloscope.value = _oscilloscope.value.copy(
            activeBeatHz = firstBeat,
            activeCarrierHz = firstCarrier
        )
    }

    fun start() {
        synchronized(lifecycleLock) {
            if (running.getAndSet(true)) return
            pauseRequested.set(false)
            val p = paramsRef.get()
            val totalSec = computeTotalSeconds(p)
            val isInf = p.timerConfig.isInfinite && p.activeStages.isEmpty()
            if (!isInf && sessionElapsedSec >= totalSec) {
                sessionElapsedSec = 0.0
            }
            endBellRemainingSec = 0.0
            endBellAge = 0.0

            _status.value = _status.value.copy(
                isPlaying = true,
                sessionCompleted = false,
                totalDurationSeconds = totalSec,
                isInfinite = isInf,
                totalStages = p.activeStages.size
            )

            audioThread = Thread(::runAudioLoop, "NeuroWave-AudioEngine").apply {
                priority = Thread.MAX_PRIORITY
                start()
            }
        }
    }

    fun pause() {
        if (!running.get()) return
        pauseRequested.set(true)
    }

    fun stopAndReset() {
        synchronized(lifecycleLock) {
            running.set(false)
            pauseRequested.set(false)
            try {
                audioThread?.join(250)
            } catch (_: InterruptedException) {
            }
            audioThread = null
            resetTimer()
            _status.value = _status.value.copy(isPlaying = false)
            _oscilloscope.value = _oscilloscope.value.copy(
                isPlaying = false,
                toneRmsL = 0f,
                toneRmsR = 0f,
                ambientRmsL = 0f,
                ambientRmsR = 0f
            )
        }
    }

    private fun computeTotalSeconds(p: DspParams): Long {
        return if (p.activeStages.isNotEmpty()) {
            p.activeStages.sumOf { it.durationMinutes.coerceAtLeast(1) }.toLong() * 60L
        } else {
            p.timerConfig.durationMinutes.coerceAtLeast(1).toLong() * 60L
        }
    }

    private data class StageResolution(
        val index: Int,
        val label: String,
        val beatHz: Double,
        val carrierHz: Double,
        val dutyCycle: Double,
        val gammaOverlay: Boolean,
        val stageRemainingSec: Long
    )

    private fun resolveActiveStage(stages: List<FrequencyStage>, elapsedSec: Double): StageResolution {
        var cursor = 0.0
        for (idx in stages.indices) {
            val st = stages[idx]
            val dur = st.durationMinutes.coerceAtLeast(1) * 60.0
            if (elapsedSec < cursor + dur || idx == stages.lastIndex) {
                val localElapsed = (elapsedSec - cursor).coerceIn(0.0, dur)
                val progress = (localElapsed / dur).coerceIn(0.0, 1.0)
                val beat = st.startBeatHz + (st.endBeatHz - st.startBeatHz) * progress
                return StageResolution(
                    index = idx,
                    label = st.label,
                    beatHz = beat,
                    carrierHz = st.carrierHz.toDouble(),
                    dutyCycle = st.isochronicDutyCycle.toDouble(),
                    gammaOverlay = st.gammaPulseOverlay,
                    stageRemainingSec = (dur - localElapsed).toLong().coerceAtLeast(0L)
                )
            }
            cursor += dur
        }
        val fallback = stages.last()
        return StageResolution(
            index = stages.lastIndex,
            label = fallback.label,
            beatHz = fallback.endBeatHz.toDouble(),
            carrierHz = fallback.carrierHz.toDouble(),
            dutyCycle = fallback.isochronicDutyCycle.toDouble(),
            gammaOverlay = fallback.gammaPulseOverlay,
            stageRemainingSec = 0L
        )
    }

    private fun runAudioLoop() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
        } catch (_: Throwable) {
        }

        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(CHUNK_FRAMES * 8)

        val audioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Throwable) {
            running.set(false)
            _status.value = _status.value.copy(isPlaying = false)
            return
        }

        val pcmBuffer = ShortArray(CHUNK_FRAMES * 2)
        val rawScopeL = FloatArray(CHUNK_FRAMES)
                val rawScopeR = FloatArray(CHUNK_FRAMES)

                // Hüllkurve über rund eine Sekunde (Spitzenwert je Block)
                val envRing = FloatArray(ENV_LEN)
                var envRingIdx = 0
                var envAcc = 0.0
                var envCount = 0
                val envStep = (SAMPLE_RATE / ENV_LEN).coerceAtLeast(1)
        val ambientPlayer = AmbientSynthesizer(SAMPLE_RATE)
        val divineSpherePlayer = DivineSphereSampleAdapterV6(SAMPLE_RATE)
        divineSpherePlayer.setAmbientMuted(true)
        val droneSpherePlayer = DarkSpaceSampleAdapterV5(SAMPLE_RATE)
        droneSpherePlayer.setAmbientMuted(true)

        // Dual phase-continuous oscillator accumulators (Oscillator L & Oscillator R)
        var oscPhaseL = 0.0
        var oscPhaseR = 0.0
        var beatPhase = 0.0
        var gammaPulsePhase = 0.0
        var gammaSlowGate = 0.0
        var totalTimeSec = 0.0

        val initP = paramsRef.get()
        val initFirstStage = initP.activeStages.firstOrNull()
        var smCarrier = (initFirstStage?.carrierHz ?: initP.carrierHz).toDouble()
        var smBeat = (initFirstStage?.startBeatHz ?: initP.beatHz).toDouble()
        var smDuty = (initFirstStage?.isochronicDutyCycle ?: initP.isochronicDutyCycle).toDouble()
        var smToneVol = Float.fromBits(toneVolumeBits.get()).toDouble()
        var smAmbientVol = Float.fromBits(ambientVolumeBits.get()).toDouble()
        var smCrossfader = Float.fromBits(crossfaderBits.get()).toDouble()
        var smMasterVol = Float.fromBits(masterVolumeBits.get()).toDouble()
        var smBalance = Float.fromBits(stereoBalanceBits.get()).toDouble()
        var smSoftness = initP.isochronicSoftness.toDouble()
        var lastMode = initP.mode
        var lastWaveform = initP.waveform
        var modeSwitchFade = 1.0
        var lastToneL = 0.0
        var lastToneR = 0.0
        var pauseFade = 1.0
        var uiThrottleCounter = 0

        try {
            audioTrack.play()

            while (running.get()) {
                val p = paramsRef.get()
                if (p.mode != lastMode || p.waveform != lastWaveform) {
                    lastMode = p.mode
                    lastWaveform = p.waveform
                    modeSwitchFade = 0.0
                }
                val timer = p.timerConfig
                val hasStages = p.activeStages.isNotEmpty()
                val isInf = timer.isInfinite && !hasStages
                val totalSec = computeTotalSeconds(p).toDouble()

                // Lock-free atomic volume & crossfader reads
                val targetToneVol = if (toneMutedFlag.get()) 0.0 else Float.fromBits(toneVolumeBits.get()).toDouble()
                val targetAmbVol = if (ambientMutedFlag.get()) 0.0 else Float.fromBits(ambientVolumeBits.get()).toDouble()
                val targetCross = Float.fromBits(crossfaderBits.get()).toDouble()
                val targetMaster = Float.fromBits(masterVolumeBits.get()).toDouble()
                val targetBalance = Float.fromBits(stereoBalanceBits.get()).toDouble()

                // Resolve active multi-stage frequency ramp or manual studio controls
                val stageRes = if (hasStages) {
                    resolveActiveStage(p.activeStages, sessionElapsedSec)
                } else {
                    val manualBeat = if (timer.rampEnabled && !isInf && totalSec > 0.0) {
                        val progress = (sessionElapsedSec / totalSec).coerceIn(0.0, 1.0)
                        p.beatHz + (timer.rampTargetBeatHz - p.beatHz) * progress
                    } else {
                        p.beatHz.toDouble()
                    }
                    StageResolution(
                        index = 0,
                        label = "",
                        beatHz = manualBeat,
                        carrierHz = p.carrierHz.toDouble(),
                        dutyCycle = p.isochronicDutyCycle.toDouble(),
                        gammaOverlay = p.manualGammaOverlay,
                        stageRemainingSec = 0L
                    )
                }

                // Vol. 6 Göttliche Klangsphären (Zero-Allocation Echtzeit-Adapter)
                val activeDivineSphere = DivineSphereV6.fromOneBased(p.ambientLayers.divineSphereIndex)
                if (activeDivineSphere != null) {
                    divineSpherePlayer.setSphere(activeDivineSphere)
                    val ambMuted = ambientMutedFlag.get()
                    val ambLin = Float.fromBits(ambientVolumeBits.get())
                    val ambDb = if (ambMuted || ambLin <= 0.001f) {
                        DivineSpheresV6Constants.MIN_DB
                    } else {
                        (20.0 * log10(ambLin.toDouble())).toFloat()
                            .coerceIn(DivineSpheresV6Constants.MIN_DB, 0.0f)
                    }
                    divineSpherePlayer.setAmbientMuted(ambMuted)
                    divineSpherePlayer.setAmbientDb(ambDb)
                } else {
                    divineSpherePlayer.setAmbientMuted(true)
                }
                // Vol. 5 Dark Space Drones (Zero-Allocation Echtzeit-Adapter).
                // Gleiches Muster wie Vol. 6: der Regler ist linear, die Engine
                // erwartet Dezibel.
                val activeDroneSphere = DarkSpaceDroneV5.fromOneBased(p.ambientLayers.droneSphereIndex)
                if (activeDroneSphere != null) {
                    droneSpherePlayer.setSphere(activeDroneSphere)
                    val droneMuted = ambientMutedFlag.get()
                    val droneLin = Float.fromBits(ambientVolumeBits.get())
                    val droneDb = if (droneMuted || droneLin <= 0.001f) {
                        DarkSpaceDroneEngineV5.MIN_DB
                    } else {
                        (20.0 * log10(droneLin.toDouble())).toFloat()
                            .coerceIn(DarkSpaceDroneEngineV5.MIN_DB, 0.0f)
                    }
                    droneSpherePlayer.setAmbientMuted(droneMuted)
                    droneSpherePlayer.setAmbientDb(droneDb)
                } else {
                    droneSpherePlayer.setAmbientMuted(true)
                }

                var sumToneSqL = 0.0
                var sumToneSqR = 0.0
                var sumAmbSqL = 0.0
                var sumAmbSqR = 0.0
                var latestBeatEnv = 0.5

                val effectiveTargetDuty = if (p.overrideStageDutyCycle) {
                    p.isochronicDutyCycle.toDouble()
                } else {
                    stageRes.dutyCycle
                }
                val targetSoftness = p.isochronicSoftness.toDouble()

                for (i in 0 until CHUNK_FRAMES) {
                    // Exponential slew-rate smoothing prevents clicks during live slider/crossfader tweaks
                    smCarrier += (stageRes.carrierHz - smCarrier) * 0.0014
                    smBeat += (stageRes.beatHz - smBeat) * 0.0014
                    smDuty += (effectiveTargetDuty - smDuty) * 0.0014
                    smSoftness += (targetSoftness - smSoftness) * 0.0014
                    smToneVol += (targetToneVol - smToneVol) * 0.0022
                    smAmbientVol += (targetAmbVol - smAmbientVol) * 0.0022
                    smCrossfader += (targetCross - smCrossfader) * 0.0022
                    smMasterVol += (targetMaster - smMasterVol) * 0.0022
                    smBalance += (targetBalance - smBalance) * 0.0022

                    // Smooth Fade-In / Fade-Out & Pause Envelope
                    val fadeInSec = timer.fadeInSeconds.coerceAtLeast(1).toDouble()
                    val fadeOutSec = timer.fadeOutSeconds.coerceAtLeast(1).toDouble()
                    val fadeInGain = (sessionElapsedSec / fadeInSec).coerceIn(0.0, 1.0)
                    val fadeOutGain = if (!isInf) {
                        val rem = (totalSec - sessionElapsedSec).coerceAtLeast(0.0)
                        (rem / fadeOutSec).coerceIn(0.0, 1.0)
                    } else 1.0

                    if (pauseRequested.get()) {
                        pauseFade = (pauseFade - 0.0008).coerceAtLeast(0.0)
                    } else if (pauseFade < 1.0) {
                        pauseFade = (pauseFade + 0.0008).coerceAtMost(1.0)
                    }
                    val sessionGain = fadeInGain * fadeOutGain * pauseFade

                    // Equal-Power Crossfader Law (normalized so 0.0 center = 1.0 full harmonic blend)
                    val normCross = ((smCrossfader + 1.0) * 0.5).coerceIn(0.0, 1.0)
                    val angle = normCross * (PI * 0.5)
                    val crossGainA = cos(angle) * 1.41421356
                    val crossGainB = sin(angle) * 1.41421356

                    // --- TRACK A: Dual-Oscillator Brainwave Generator ---
                    val freqL = (smCarrier - smBeat * 0.5).coerceAtLeast(20.0)
                    val freqR = (smCarrier + smBeat * 0.5).coerceAtLeast(20.0)

                    beatPhase += TWO_PI * smBeat * INV_SR
                    if (beatPhase >= TWO_PI) beatPhase -= TWO_PI

                    var toneL = 0.0
                    var toneR = 0.0

                    when (p.mode) {
                        EntrainmentMode.BINAURAL -> {
                            oscPhaseL += TWO_PI * freqL * INV_SR
                            oscPhaseR += TWO_PI * freqR * INV_SR
                            toneL = sampleWaveform(oscPhaseL, p.waveform)
                            toneR = sampleWaveform(oscPhaseR, p.waveform)
                            latestBeatEnv = 0.5 + 0.5 * cos(beatPhase)
                        }

                        EntrainmentMode.ISOCHRONIC -> {
                            oscPhaseL += TWO_PI * smCarrier * INV_SR
                            val env = computeIsochronicEnvelope(
                                beatPhase,
                                smSoftness,
                                smDuty
                            )
                            val carrierVal = sampleWaveform(oscPhaseL, p.waveform) * env
                            toneL = carrierVal
                            toneR = carrierVal
                            latestBeatEnv = env
                        }

                        EntrainmentMode.MONAURAL -> {
                            oscPhaseL += TWO_PI * freqL * INV_SR
                            oscPhaseR += TWO_PI * freqR * INV_SR
                            val summed = 0.5 * (
                                sampleWaveform(oscPhaseL, p.waveform) +
                                    sampleWaveform(oscPhaseR, p.waveform)
                                )
                            toneL = summed
                            toneR = summed
                            latestBeatEnv = abs(cos(beatPhase * 0.5))
                        }

                        EntrainmentMode.BILATERAL -> {
                            oscPhaseL += TWO_PI * smCarrier * INV_SR
                            oscPhaseR += TWO_PI * (smCarrier * 1.5) * INV_SR
                            val wave = sampleWaveform(oscPhaseL, p.waveform) * 0.88 +
                                sampleWaveform(oscPhaseR, CarrierWaveform.SINE) * 0.12
                            val pan = 0.5 + 0.45 * sin(beatPhase)
                            toneL = wave * sqrt(1.0 - pan)
                            toneR = wave * sqrt(pan)
                            latestBeatEnv = pan
                        }

                        EntrainmentMode.HYBRID -> {
                            oscPhaseL += TWO_PI * freqL * INV_SR
                            oscPhaseR += TWO_PI * freqR * INV_SR
                            val isoEnv = 0.35 + 0.65 * computeIsochronicEnvelope(
                                beatPhase,
                                smSoftness.coerceAtLeast(0.5),
                                smDuty
                            )
                            toneL = sampleWaveform(oscPhaseL, p.waveform) * isoEnv
                            toneR = sampleWaveform(oscPhaseR, p.waveform) * isoEnv
                            latestBeatEnv = isoEnv
                        }
                    }

                    // Click-free 16 ms crossfade blend whenever mode or waveform switches live
                    if (modeSwitchFade < 1.0) {
                        modeSwitchFade = (modeSwitchFade + 0.0014).coerceAtMost(1.0)
                        val blend = modeSwitchFade
                        toneL = lastToneL * (1.0 - blend) + toneL * blend
                        toneR = lastToneR * (1.0 - blend) + toneR * blend
                    }
                    lastToneL = toneL
                    lastToneR = toneR

                    // Optional periodic 40 Hz Gamma lucidity impulse overlay
                    if (stageRes.gammaOverlay) {
                        gammaSlowGate += TWO_PI * 0.04 * INV_SR
                        if (gammaSlowGate >= TWO_PI) gammaSlowGate -= TWO_PI
                        val gate = (sin(gammaSlowGate) - 0.65).coerceAtLeast(0.0) / 0.35
                        if (gate > 0.001) {
                            gammaPulsePhase += TWO_PI * 40.0 * INV_SR
                            if (gammaPulsePhase >= TWO_PI) gammaPulsePhase -= TWO_PI
                            val gMod = 0.85 + 0.15 * sin(gammaPulsePhase)
                            val mixMod = 1.0 - gate * 0.35 + gate * 0.35 * gMod
                            toneL *= mixMod
                            toneR *= mixMod
                        }
                    }

                    if (oscPhaseL >= TWO_PI) oscPhaseL -= TWO_PI
                    if (oscPhaseR >= TWO_PI) oscPhaseR -= TWO_PI

                    val scaledToneL = toneL * smToneVol * crossGainA * 0.42 * sessionGain
                    val scaledToneR = toneR * smToneVol * crossGainA * 0.42 * sessionGain

                    // --- TRACK B: Stereo Ambient Soundscape & Composed Music Player ---
                    ambientPlayer.processSample(p.ambientLayers, smCarrier)
                    var scaledAmbL = ambientPlayer.outL * smAmbientVol * crossGainB * 0.72 * sessionGain
                    var scaledAmbR = ambientPlayer.outR * smAmbientVol * crossGainB * 0.72 * sessionGain
                    if (activeDivineSphere != null) {
                        divineSpherePlayer.nextSample()
                        scaledAmbL += divineSpherePlayer.outL.toDouble() * crossGainB * 0.85 * sessionGain
                        scaledAmbR += divineSpherePlayer.outR.toDouble() * crossGainB * 0.85 * sessionGain
                    }
                    if (activeDroneSphere != null) {
                        droneSpherePlayer.nextSample()
                        scaledAmbL += droneSpherePlayer.outL.toDouble() * crossGainB * 0.85 * sessionGain
                        scaledAmbR += droneSpherePlayer.outR.toDouble() * crossGainB * 0.85 * sessionGain
                    }

                    // Optional Meditation Completion Bell (Tibetan Bowl Resonance)
                    var bellSample = 0.0
                    if (endBellRemainingSec > 0.0) {
                        endBellAge += INV_SR
                        endBellRemainingSec -= INV_SR
                        val atk = (endBellAge / 0.04).coerceIn(0.0, 1.0)
                        val dec = exp(-endBellAge * 0.55)
                        endBellPhase1 += TWO_PI * 256.0 * INV_SR
                        endBellPhase2 += TWO_PI * (256.0 * 2.756) * INV_SR
                        endBellPhase3 += TWO_PI * (256.0 * 5.404) * INV_SR
                        bellSample = (
                            sin(endBellPhase1) * 0.70 +
                                sin(endBellPhase2) * 0.22 * dec +
                                sin(endBellPhase3) * 0.08 * dec * dec
                            ) * atk * dec * 0.45 * smMasterVol
                    }

                    // Stereo balance & soft hyperbolic tangent limiter (prevents clipping)
                    val balL = (1.0 - smBalance).coerceIn(0.0, 1.0)
                    val balR = (1.0 + smBalance).coerceIn(0.0, 1.0)
                    val mixL = tanh(((scaledToneL + scaledAmbL) * smMasterVol + bellSample) * balL)
                    val mixR = tanh(((scaledToneR + scaledAmbR) * smMasterVol + bellSample) * balR)

                    rawScopeL[i] = mixL.toFloat()
                                        rawScopeR[i] = mixR.toFloat()

                                        // Hüllkurve: Spitzenwert je Block in den Ring
                                        val mag = maxOf(abs(mixL), abs(mixR))
                                        if (mag > envAcc) envAcc = mag
                                        envCount++
                                        if (envCount >= envStep) {
                                            envRing[envRingIdx] = envAcc.toFloat()
                                            envRingIdx = (envRingIdx + 1) % ENV_LEN
                                            envAcc = 0.0
                                            envCount = 0
                                        }

                    sumToneSqL += scaledToneL * scaledToneL
                    sumToneSqR += scaledToneR * scaledToneR
                    sumAmbSqL += scaledAmbL * scaledAmbL
                    sumAmbSqR += scaledAmbR * scaledAmbR

                    pcmBuffer[i * 2] = (mixL * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
                    pcmBuffer[i * 2 + 1] = (mixR * 32767.0).toInt().coerceIn(-32768, 32767).toShort()

                    totalTimeSec += INV_SR
                    if (!pauseRequested.get() && endBellRemainingSec <= 0.0) {
                        sessionElapsedSec += INV_SR
                    }
                }

                audioTrack.write(pcmBuffer, 0, pcmBuffer.size)

                // Aufnahme mitschreiben (nicht blockierend, eigener Thread)
                recorder?.write(pcmBuffer, 0, pcmBuffer.size)

                // Graceful click-free pause completion
                if (pauseRequested.get() && pauseFade <= 0.001) {
                    running.set(false)
                    pauseRequested.set(false)
                    _status.value = _status.value.copy(isPlaying = false)
                    _oscilloscope.value = _oscilloscope.value.copy(
                        isPlaying = false,
                        toneRmsL = 0f,
                        toneRmsR = 0f,
                        ambientRmsL = 0f,
                        ambientRmsR = 0f
                    )
                    break
                }

                // Session / Program Completion Check
                if (!isInf && sessionElapsedSec >= totalSec) {
                    if (timer.endBellEnabled && endBellRemainingSec <= 0.0 && endBellAge == 0.0) {
                        endBellRemainingSec = 5.5
                        endBellAge = 0.0
                        endBellPhase1 = 0.0
                        endBellPhase2 = 0.0
                        endBellPhase3 = 0.0
                    } else if (!timer.endBellEnabled || endBellRemainingSec <= 0.0) {
                        running.set(false)
                        endBellAge = 0.0
                        sessionElapsedSec = 0.0
                        _status.value = _status.value.copy(
                            isPlaying = false,
                            remainingSeconds = 0L,
                            elapsedSeconds = totalSec.toLong(),
                            sessionCompleted = true
                        )
                        _oscilloscope.value = _oscilloscope.value.copy(
                            isPlaying = false,
                            toneRmsL = 0f,
                            toneRmsR = 0f,
                            ambientRmsL = 0f,
                            ambientRmsR = 0f
                        )
                        onSessionFinishedCallback?.invoke()
                        break
                    }
                }

                // Publish oscilloscope, spectrum, and stereo VU meter telemetry
                uiThrottleCounter++
                if (uiThrottleCounter >= 2) {
                    uiThrottleCounter = 0
                    val scopeOutL = FloatArray(SCOPE_SIZE)
                    val scopeOutR = FloatArray(SCOPE_SIZE)
                    var trig = 0
                    for (k in 1 until (CHUNK_FRAMES - SCOPE_SIZE)) {
                        if (rawScopeL[k - 1] <= 0f && rawScopeL[k] > 0f) {
                            trig = k
                            break
                        }
                    }
                    for (k in 0 until SCOPE_SIZE) {
                        scopeOutL[k] = rawScopeL[trig + k]
                        scopeOutR[k] = rawScopeR[trig + k]
                    }

                    val bins = computeQuickSpectrum(rawScopeL, rawScopeR, smCarrier.toFloat(), smBeat.toFloat())
                    val tRmsL = (sqrt(sumToneSqL / CHUNK_FRAMES) * 2.4).toFloat().coerceIn(0f, 1f)
                    val tRmsR = (sqrt(sumToneSqR / CHUNK_FRAMES) * 2.4).toFloat().coerceIn(0f, 1f)
                    val aRmsL = (sqrt(sumAmbSqL / CHUNK_FRAMES) * 2.8).toFloat().coerceIn(0f, 1f)
                    val aRmsR = (sqrt(sumAmbSqR / CHUNK_FRAMES) * 2.8).toFloat().coerceIn(0f, 1f)

                    _oscilloscope.value = OscilloscopeSnapshot(
                        leftSamples = scopeOutL,
                        rightSamples = scopeOutR,
                        spectrumBins = bins,
                        envelope = envRing.copyOf(),
                        envelopeIdx = envRingIdx,
                        toneRmsL = tRmsL,
                        toneRmsR = tRmsR,
                        ambientRmsL = aRmsL,
                        ambientRmsR = aRmsR,
                        activeBeatHz = smBeat.toFloat(),
                        activeCarrierHz = smCarrier.toFloat(),
                        phaseTimeSec = totalTimeSec,
                        beatEnvelope = latestBeatEnv.toFloat(),
                        isPlaying = true
                    )

                    val remSec = if (isInf) 0L else (totalSec - sessionElapsedSec).toLong().coerceAtLeast(0L)
                    _status.value = EnginePlaybackStatus(
                        isPlaying = true,
                        remainingSeconds = remSec,
                        elapsedSeconds = sessionElapsedSec.toLong(),
                        totalDurationSeconds = totalSec.toLong(),
                        isInfinite = isInf,
                        activeBeatHz = smBeat.toFloat(),
                        activeCarrierHz = smCarrier.toFloat(),
                        sessionCompleted = false,
                        activeStageIndex = stageRes.index,
                        totalStages = p.activeStages.size,
                        activeStageLabel = stageRes.label,
                        activeStageRemainingSeconds = stageRes.stageRemainingSec
                    )
                }
            }
        } catch (_: Throwable) {
        } finally {
            try {
                audioTrack.stop()
                audioTrack.release()
            } catch (_: Throwable) {
            }
            running.set(false)
        }
    }

    private fun sampleWaveform(phase: Double, waveform: CarrierWaveform): Double = when (waveform) {
        CarrierWaveform.SINE -> sin(phase)
        CarrierWaveform.WARM_SINE -> sin(phase) * 0.84 + sin(phase * 2.0) * 0.12 + sin(phase * 3.0) * 0.04
        CarrierWaveform.TRIANGLE -> {
            val norm = (phase / TWO_PI) % 1.0
            val t = if (norm < 0.0) norm + 1.0 else norm
            val tri = 4.0 * abs(t - 0.5) - 1.0
            tri * 0.7 + sin(phase) * 0.3
        }
        CarrierWaveform.SINGING_BOWL -> {
            sin(phase) * 0.72 + sin(phase * 2.756) * 0.20 + sin(phase * 5.404) * 0.08
        }
    }

    private fun computeIsochronicEnvelope(beatPhase: Double, softness: Double, duty: Double): Double {
        val norm = (beatPhase / TWO_PI) % 1.0
        val dutyClamped = duty.coerceIn(0.2, 0.8)
        val ramp = (0.04 + softness * 0.42).coerceAtMost(min(dutyClamped, 1.0 - dutyClamped) * 0.9)
        return when {
            norm < ramp -> {
                val u = norm / ramp
                0.5 - 0.5 * cos(PI * u)
            }
            norm < dutyClamped - ramp -> 1.0
            norm < dutyClamped -> {
                val u = (dutyClamped - norm) / ramp
                0.5 - 0.5 * cos(PI * u)
            }
            else -> 0.0
        }
    }

    private fun computeQuickSpectrum(
        bufL: FloatArray,
        bufR: FloatArray,
        carrierHz: Float,
        beatHz: Float
    ): FloatArray {
        val bins = FloatArray(SPECTRUM_BINS)
        val n = 128
        for (b in 0 until SPECTRUM_BINS) {
            val frac = b.toDouble() / (SPECTRUM_BINS - 1)
            val freq = 55.0 * (75.0).pow(frac)
            val omega = TWO_PI * freq / SAMPLE_RATE
            val coeff = 2.0 * cos(omega)
            var s1 = 0.0
            var s2 = 0.0
            for (k in 0 until n) {
                val x = (bufL[k] + bufR[k]) * 0.5
                val s0 = x + coeff * s1 - s2
                s2 = s1
                s1 = s0
            }
            val power = (s1 * s1 + s2 * s2 - coeff * s1 * s2).coerceAtLeast(0.0)
            var mag = (sqrt(power) / (n * 0.35)).toFloat().coerceIn(0f, 1f)
            if (abs(freq - carrierHz) < freq * 0.12) {
                mag = (mag * 1.15f + 0.06f * abs(cos(beatHz * 0.1f))).coerceIn(0f, 1f)
            }
            bins[b] = mag
        }
        return bins
    }
}
