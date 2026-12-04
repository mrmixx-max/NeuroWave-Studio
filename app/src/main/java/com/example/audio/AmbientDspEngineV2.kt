package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * AmbientDspEngineV2
 * ===========================================================================
 * All-in-One-Expansion-Suite (Vol. 2) fuer NeuroWave Studio.
 *
 * - 48.000 Hz, Stereo, Float (PCM_FLOAT) ueber Android AudioTrack
 * - 10 prozedurale High-End-Ambient-Klangwelten (Formant-, Modal-, Tape-,
 *   Doppler-, Comb- und FDN-Hall-Synthese) - ohne externe Audiodateien
 * - Voellig unabhaengiger Ambient-Bus: dB-Regelung -60 .. +6 dB, lineare
 *   Gain-Methode 0.0 .. 2.0, Mute, alles klickfrei ueber One-Pole-Smoothing
 *   (20 ms Zeitkonstante) gegen Zipper-Noise
 * - Zero-Allocation und lock-frei in der Render-Schleife: jeder Puffer wird
 *   einmalig bei der Konstruktion allokiert
 * - Equal-Power-Crossfade (1,5 s) beim Wechsel der Klangwelt
 * - Headroom-Bus: Peaking-Dip -3 dB @ 250 Hz (Q 1.0), DC-Blocker 18 Hz,
 *   Air-Low-Pass 7 kHz, weiches Soft-Clipping via tanh
 *
 * Der Entrainment-Bus (Binaural/Isochron) ist komplett getrennt. Diese Engine
 * erzeugt ausschliesslich den Ambient-Anteil; die Mischung erfolgt ueber
 * [mixWithEntrainment] oder ausserhalb der Engine.
 */
class AmbientDspEngineV2 {

    companion object {
        const val SAMPLE_RATE = 48000
        const val CHUNK_FRAMES = 512
        const val FADE_SECONDS = 1.5f
        const val MIN_DB = -60f
        const val MAX_DB = 6f

        private const val FADE_FRAMES = (SAMPLE_RATE * 1.5f).toInt()

        /** dB -> linearer Pegel. */
        fun dbToLin(db: Float): Float = 10f.pow(db / 20f)

        /** Linearer Pegel -> dB. */
        fun linToDb(g: Float): Float = if (g <= 0f) MIN_DB else 20f * log10(g)
    }

    // -----------------------------------------------------------------------
    // Laufzeit-Status
    // -----------------------------------------------------------------------

    @Volatile private var running = false
    private var thread: Thread? = null
    private var track: AudioTrack? = null

    @Volatile var isPlaying: Boolean = false
        private set

    @Volatile var lastError: String? = null
        private set

    // -----------------------------------------------------------------------
    // Pegel-Steuerung - unabhaengiger Ambient-Bus
    // -----------------------------------------------------------------------

    /** Ziel-Verstaerkung linear. Der Audio-Thread glaettet sie. */
    @Volatile private var targetGainLin: Float = dbToLin(-14f)

    /** Stumm-Schalter. Bei true ist der Zielpegel 0.0 - echtes Nullsignal. */
    @Volatile private var muted: Boolean = false

    /** Aktueller Zielpegel in dB (nur fuer die Anzeige). */
    @Volatile var ambientDb: Float = -14f
        private set

    // -----------------------------------------------------------------------
    // Welt-Verwaltung
    // -----------------------------------------------------------------------

    @Volatile private var currentWorld: AmbientWorldV2 = AmbientWorldV2.TIEFSEE_ABYSS
    @Volatile private var pendingWorld: AmbientWorldV2? = null

    /** Eine Stimme je Welt - alle einmalig allokiert. */
    private val worlds: Map<AmbientWorldV2, WorldVoice> = mapOf(
        AmbientWorldV2.AURORA_CHOR to AuroraChorWorld(SAMPLE_RATE),
        AmbientWorldV2.NEON_MEGACITY to NeonMegacityWorld(SAMPLE_RATE),
        AmbientWorldV2.TIEFSEE_ABYSS to TiefseeAbyssWorld(SAMPLE_RATE),
        AmbientWorldV2.ORBITAL_BRUECKE to OrbitalBrueckeWorld(SAMPLE_RATE),
        AmbientWorldV2.KRISTALL_DOM to KristallDomWorld(SAMPLE_RATE),
        AmbientWorldV2.TAPE_KOSMOS to TapeKosmosWorld(SAMPLE_RATE),
        AmbientWorldV2.NACHTZUG to NachtzugWorld(SAMPLE_RATE),
        AmbientWorldV2.GLETSCHER_HOEHLE to GletscherHoehleWorld(SAMPLE_RATE),
        AmbientWorldV2.NACHTWALD to NachtwaldWorld(SAMPLE_RATE),
        AmbientWorldV2.SINGULARITAET to SingularitaetWorld(SAMPLE_RATE)
    )

    // Headroom-Bus
    private val busPeakingL = BiquadFilter(SAMPLE_RATE)
    private val busPeakingR = BiquadFilter(SAMPLE_RATE)
    private val busHpL = BiquadFilter(SAMPLE_RATE)
    private val busHpR = BiquadFilter(SAMPLE_RATE)
    private val busLpL = BiquadFilter(SAMPLE_RATE)
    private val busLpR = BiquadFilter(SAMPLE_RATE)

    private val gainSmoother = OnePoleSmoother(SAMPLE_RATE, 20f)

    // Puffer - einmalig, nie wieder allokiert
    private val fadeL = FloatArray(CHUNK_FRAMES)
    private val fadeR = FloatArray(CHUNK_FRAMES)
    private val curL = FloatArray(CHUNK_FRAMES)
    private val curR = FloatArray(CHUNK_FRAMES)
    private val outMixL = FloatArray(CHUNK_FRAMES)
    private val outMixR = FloatArray(CHUNK_FRAMES)
    private val interleaved = FloatArray(CHUNK_FRAMES * 2)

    // Crossfade-Zustand (ausschliesslich im Audio-Thread)
    private var fadePos = 0
    private var fadeActive = false
    private var fadeFrom: AmbientWorldV2 = AmbientWorldV2.TIEFSEE_ABYSS

    init {
        busPeakingL.configure(BiquadFilter.Kind.PEAKING_EQ, 250f, 1.0f, -3f)
        busPeakingR.configure(BiquadFilter.Kind.PEAKING_EQ, 250f, 1.0f, -3f)

        busHpL.configure(BiquadFilter.Kind.HIGH_PASS, 18f, 0.707f, 0f)
        busHpR.configure(BiquadFilter.Kind.HIGH_PASS, 18f, 0.707f, 0f)

        busLpL.configure(BiquadFilter.Kind.LOW_PASS, 7000f, 0.707f, 0f)
        busLpR.configure(BiquadFilter.Kind.LOW_PASS, 7000f, 0.707f, 0f)

        gainSmoother.snapTo(targetGainLin)
    }

    // =======================================================================
    // Oeffentliche Pegel-API
    // =======================================================================

    /**
     * Setzt den Ambient-Pegel in dB. Werte bis herab zu -60 dB schalten sauber
     * auf 0.0 - echte Stille, kein Restrauschen.
     */
    fun setAmbientDb(db: Float) {
        val clamped = db.coerceIn(MIN_DB, MAX_DB)
        ambientDb = clamped
        targetGainLin = if (clamped <= MIN_DB) 0f else dbToLin(clamped)
        muted = clamped <= MIN_DB
    }

    /**
     * Lineare Gain-Methode: 0.0 = Stille, 1.0 = Einheitsverstaerkung,
     * 2.0 = doppelte Verstaerkung (+6 dB).
     */
    fun setAmbientGain(linear: Float) {
        val g = linear.coerceIn(0f, 2f)
        targetGainLin = g
        ambientDb = if (g <= 0f) MIN_DB else linToDb(g)
        muted = g <= 0f
    }

    /** Stumm-Schalter - unabhaengig von der zuletzt gesetzten Lautstaerke. */
    fun setAmbientMuted(isMuted: Boolean) {
        muted = isMuted
    }

    fun isAmbientMuted(): Boolean = muted

    /** Zielpegel in dB fuer die Anzeige. */
    fun ambientDbForUi(): Float = ambientDb

    // =======================================================================
    // Welt-Wechsel mit Equal-Power-Crossfade
    // =======================================================================

    fun setWorld(world: AmbientWorldV2) {
        if (world == currentWorld && pendingWorld == null) return
        pendingWorld = world
    }

    fun currentWorld(): AmbientWorldV2 = currentWorld

    // =======================================================================
    // Lebenszyklus
    // =======================================================================

    fun start() {
        if (running) return
        lastError = null
        running = true
        thread = Thread({ audioLoop() }, "AmbientDspEngineV2").apply {
            priority = Thread.MAX_PRIORITY
            start()
        }
    }

    fun stop() {
        running = false
        isPlaying = false
        thread?.join(600)
        thread = null
        track?.let { t ->
            try {
                t.stop()
            } catch (_: Throwable) {
            }
            try {
                t.release()
            } catch (_: Throwable) {
            }
        }
        track = null
    }

    // =======================================================================
    // Audio-Thread
    // =======================================================================

    private fun audioLoop() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
        } catch (_: Throwable) {
        }

        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_FLOAT
        ).coerceAtLeast(CHUNK_FRAMES * 2 * 8)

        val audioTrack: AudioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (t: Throwable) {
            lastError = "AudioTrack: ${t.message}"
            running = false
            isPlaying = false
            return
        }

        track = audioTrack
        audioTrack.play()
        isPlaying = true

        worlds[currentWorld]?.reset()
        gainSmoother.snapTo(if (muted) 0f else targetGainLin)

        try {
            while (running) {
                // --- Weltwechsel abholen ---
                val pend = pendingWorld
                if (pend != null) {
                    pendingWorld = null
                    if (pend != currentWorld) {
                        fadeFrom = currentWorld
                        worlds[pend]?.reset()
                        currentWorld = pend
                        fadePos = 0
                        fadeActive = true
                    }
                }

                // --- Ambient rendern (ggf. mit Crossfade) ---
                if (fadeActive) {
                    val t = (fadePos.toFloat() / FADE_FRAMES).coerceIn(0f, 1f)
                    val wOut = cos(t * (PI.toFloat() / 2f))   // alte Welt
                    val wIn = sin(t * (PI.toFloat() / 2f))    // neue Welt

                    worlds[fadeFrom]?.render(fadeL, fadeR, CHUNK_FRAMES)
                    worlds[currentWorld]?.render(curL, curR, CHUNK_FRAMES)

                    for (i in 0 until CHUNK_FRAMES) {
                        outMixL[i] = fadeL[i] * wOut + curL[i] * wIn
                        outMixR[i] = fadeR[i] * wOut + curR[i] * wIn
                    }

                    fadePos += CHUNK_FRAMES
                    if (fadePos >= FADE_FRAMES) {
                        fadeActive = false
                        fadePos = 0
                        worlds[fadeFrom]?.reset()
                    }
                } else {
                    worlds[currentWorld]?.render(outMixL, outMixR, CHUNK_FRAMES)
                }

                // --- Headroom-Bus + Pegel + Soft-Clipping ---
                val target = if (muted) 0f else targetGainLin

                for (i in 0 until CHUNK_FRAMES) {
                    var l = outMixL[i]
                    var r = outMixR[i]

                    l = busPeakingL.process(l)
                    r = busPeakingR.process(r)
                    l = busHpL.process(l)
                    r = busHpR.process(r)
                    l = busLpL.process(l)
                    r = busLpR.process(r)

                    gainSmoother.target = target
                    val g = gainSmoother.next()

                    l = tanh(l * g)
                    r = tanh(r * g)

                    interleaved[i * 2] = l
                    interleaved[i * 2 + 1] = r
                }

                audioTrack.write(
                    interleaved,
                    0,
                    CHUNK_FRAMES * 2,
                    AudioTrack.WRITE_BLOCKING
                )
            }
        } catch (_: Throwable) {
            // Thread-Ende durch stop() ist kein Fehler
        } finally {
            isPlaying = false
            try {
                audioTrack.stop()
            } catch (_: Throwable) {
            }
            try {
                audioTrack.release()
            } catch (_: Throwable) {
            }
            track = null
        }
    }

    // =======================================================================
    // Render-Schnittstelle fuer einen vorgeschalteten Entrainment-Bus
    // =======================================================================

    /**
     * Rendert den Ambient-Anteil inklusive Headroom-Bus UND aktueller
     * Ambient-Verstaerkung in die uebergebenen Puffer. Keine Allokation, keine
     * Locks.
     */
    fun renderAmbientBuffer(outL: FloatArray, outR: FloatArray, frames: Int) {
        worlds[currentWorld]?.render(outL, outR, frames)

        val target = if (muted) 0f else targetGainLin
        gainSmoother.target = target

        for (i in 0 until frames) {
            var l = busPeakingL.process(outL[i])
            var r = busPeakingR.process(outR[i])
            l = busHpL.process(l)
            r = busHpR.process(r)
            l = busLpL.process(l)
            r = busLpR.process(r)

            val g = gainSmoother.next()
            outL[i] = tanh(l * g)
            outR[i] = tanh(r * g)
        }
    }

    /**
     * Mischt Entrainment und Ambient vollstaendig getrennt und wendet den
     * Master-Pegel an. Entrainment- und Ambient-Pegel bleiben unabhaengig.
     *
     * @param entrainmentGain linearer Pegel des Entrainment-Signals (0.0 .. 2.0)
     * @param masterGain linearer Master-Pegel (0.0 .. 2.0)
     */
    fun mixWithEntrainment(
        entrainmentL: FloatArray,
        entrainmentR: FloatArray,
        entrainmentGain: Float,
        masterGain: Float,
        outL: FloatArray,
        outR: FloatArray,
        frames: Int
    ) {
        renderAmbientBuffer(outL, outR, frames)

        val eg = entrainmentGain.coerceIn(0f, 2f)
        val mg = masterGain.coerceIn(0f, 2f)

        for (i in 0 until frames) {
            outL[i] = tanh((entrainmentL[i] * eg + outL[i]) * mg)
            outR[i] = tanh((entrainmentR[i] * eg + outR[i]) * mg)
        }
    }
}

// ===========================================================================
// Die zehn Klangwelten
// ===========================================================================

enum class AmbientWorldV2(val displayName: String, val displayNameEn: String) {
    AURORA_CHOR("Aurora-Chor", "Aurora Choir"),
    NEON_MEGACITY("Neon-Megacity", "Neon Megacity"),
    TIEFSEE_ABYSS("Tiefsee-Abyss", "Deep Sea Abyss"),
    ORBITAL_BRUECKE("Orbital-Bruecke", "Orbital Bridge"),
    KRISTALL_DOM("Kristall-Dom", "Crystal Cathedral"),
    TAPE_KOSMOS("Analog-Tape-Kosmos", "Analog Tape Cosmos"),
    NACHTZUG("Nachtzug-Schlafwagen", "Night Train Sleeper"),
    GLETSCHER_HOEHLE("Gletscher-Hoehle", "Glacier Cave"),
    NACHTWALD("Nachtwald-Biotop", "Night Forest Biotope"),
    SINGULARITAET("Gravitations-Horizont", "Gravity Horizon");

    fun label(useEnglish: Boolean): String = if (useEnglish) displayNameEn else displayName
}

/** Basis jeder Klangwelt. Render ist allocationfrei und lock-frei. */
abstract class WorldVoice(protected val sr: Int) {
    abstract fun render(outL: FloatArray, outR: FloatArray, frames: Int)
    open fun reset() {}
}

// ===========================================================================
// 1. Aurora-Chor - Formant-Synthese
// ===========================================================================

/**
 * C-Moll9/Add9-Oszillatorbank, gefiltert durch drei parallele Resonanz-
 * Bandpaesse (Vokalformanten). Ein 0,025-Hz-LFO morpht zwischen U, O und A.
 */
class AuroraChorWorld(sr: Int) : WorldVoice(sr) {

    private companion object {
        val CHORD = floatArrayOf(
            130.81f, 155.56f, 196.00f, 233.08f,
            293.66f, 311.13f, 392.00f
        )
        val DETUNE = floatArrayOf(0.997f, 1.003f, 0.999f, 1.001f, 0.998f, 1.002f, 1.0f)
        val VOICE_GAIN = floatArrayOf(0.90f, 0.70f, 0.80f, 0.60f, 0.50f, 0.45f, 0.40f)

        val FORMANT_U = floatArrayOf(320f, 800f, 2300f)
        val FORMANT_O = floatArrayOf(450f, 800f, 2830f)
        val FORMANT_A = floatArrayOf(730f, 1090f, 2440f)
        val FORMANT_Q = floatArrayOf(7f, 9f, 11f)
    }

    private val phases = DoubleArray(CHORD.size)
    private val formants = Array(3) { BiquadFilter(sr) }
    private var lfoPhase = 0.0
    private val fdn = FdnReverb(sr, 0.88f)

    init {
        applyFormants(0f)
    }

    private fun applyFormants(morph: Float) {
        for (i in 0 until 3) {
            val u = FORMANT_U[i]
            val o = FORMANT_O[i]
            val a = FORMANT_A[i]
            val f = if (morph < 0.5f) lerp(u, o, morph * 2f) else lerp(o, a, (morph - 0.5f) * 2f)
            formants[i].configure(BiquadFilter.Kind.BAND_PASS, f, FORMANT_Q[i], 0f)
        }
    }

    override fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        lfoPhase += (frames.toDouble() * 0.025) / sr
        if (lfoPhase >= 1.0) lfoPhase -= 1.0
        val morph = 0.5f + 0.5f * sin(2.0 * PI * lfoPhase).toFloat()
        applyFormants(morph)

        for (i in 0 until frames) {
            var sum = 0f
            for (v in CHORD.indices) {
                phases[v] += (CHORD[v] * DETUNE[v]).toDouble() / sr
                if (phases[v] >= 1.0) phases[v] -= 1.0
                sum += sin(2.0 * PI * phases[v]).toFloat() * VOICE_GAIN[v]
            }
            sum *= 0.16f

            var f = 0f
            for (k in 0 until 3) f += formants[k].process(sum) * (0.60f - 0.15f * k)

            val wet = fdn.process(f)
            val dry = f * 0.62f
            outL[i] = dry + wet * 0.55f
            outR[i] = dry + fdn.lastWet * 0.55f
        }
    }

    override fun reset() {
        java.util.Arrays.fill(phases, 0.0)
        lfoPhase = 0.0
        fdn.reset()
        for (b in formants) b.reset()
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}

// ===========================================================================
// 2. Neon-Megacity - Stadtbrummen, Regen, Doppler-Flyby
// ===========================================================================

class NeonMegacityWorld(sr: Int) : WorldVoice(sr) {

    private val rng = FastRng(0x4E454F4E)
    private var hum50a = 0.0
    private var hum50b = 0.0
    private var hum100a = 0.0
    private var hum100b = 0.0

    private val rainBpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.BAND_PASS, 3800f, 0.9f, 0f)
    }
    private val rainBpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.BAND_PASS, 4200f, 0.9f, 0f)
    }
    private val rainHpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.HIGH_PASS, 2200f, 0.707f, 0f)
    }
    private val rainHpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.HIGH_PASS, 2400f, 0.707f, 0f)
    }
    private val rumbleLp = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 160f, 0.707f, 0f)
    }
    private val fdn = FdnReverb(sr, 0.80f)

    private var flybyCooldown = sr * 6
    private var flybyActive = false
    private var flybyPos = 0f
    private var flybyPhase = 0.0
    private var flybyLen = sr * 3

    override fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        for (i in 0 until frames) {
            hum50a += 50.0 / sr
            hum50b += 50.3 / sr
            hum100a += 100.0 / sr
            hum100b += 100.7 / sr
            if (hum50a >= 1.0) hum50a -= 1.0
            if (hum50b >= 1.0) hum50b -= 1.0
            if (hum100a >= 1.0) hum100a -= 1.0
            if (hum100b >= 1.0) hum100b -= 1.0

            val hum = (
                sin(2.0 * PI * hum50a).toFloat() * 0.50f +
                    sin(2.0 * PI * hum50b).toFloat() * 0.45f +
                    sin(2.0 * PI * hum100a).toFloat() * 0.18f +
                    sin(2.0 * PI * hum100b).toFloat() * 0.14f
                ) * 0.22f

            val nL = rng.nextFloat()
            val nR = rng.nextFloat()

            val rainL = rainHpL.process(rainBpL.process(nL)) * 0.055f
            val rainR = rainHpR.process(rainBpR.process(nR)) * 0.055f

            val rumble = rumbleLp.process(nL * 0.5f + nR * 0.5f) * 0.35f

            var flyL = 0f
            var flyR = 0f
            if (!flybyActive) {
                flybyCooldown--
                if (flybyCooldown <= 0) {
                    flybyActive = true
                    flybyPos = 0f
                    flybyPhase = 0.0
                    flybyLen = (sr * (2.6f + rng.nextUnipolar() * 1.8f)).toInt()
                    flybyCooldown = (sr * (9f + rng.nextUnipolar() * 9f)).toInt()
                }
            }
            if (flybyActive) {
                flybyPos += 1f / flybyLen.toFloat()
                if (flybyPos >= 1f) {
                    flybyActive = false
                } else {
                    val bend = 1.35f - 0.55f * flybyPos
                    flybyPhase += (430.0 * bend) / sr
                    if (flybyPhase >= 1.0) flybyPhase -= 1.0
                    val env = sin(PI.toFloat() * flybyPos)
                    val s = sin(2.0 * PI * flybyPhase).toFloat() * env * env * 0.055f
                    flyL = s * (1f - flybyPos)
                    flyR = s * flybyPos
                }
            }

            val busL = hum + rainL + rumble * 0.7f + flyL
            val busR = hum + rainR + rumble * 0.7f + flyR

            val wet = fdn.process((busL + busR) * 0.5f)
            outL[i] = busL * 0.85f + wet * 0.35f
            outR[i] = busR * 0.85f + fdn.lastWet * 0.35f
        }
    }

    override fun reset() {
        flybyActive = false
        flybyCooldown = sr * 6
        fdn.reset()
    }
}

// ===========================================================================
// 3. Tiefsee-Abyss
// ===========================================================================

class TiefseeAbyssWorld(sr: Int) : WorldVoice(sr) {

    private val rng = FastRng(0x41425953)
    private val flowLpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 180f, 0.8f, 0f)
    }
    private val flowLpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 180f, 0.8f, 0f)
    }
    private val fdn = FdnReverb(sr, 0.92f)

    private var breathPhase = 0.0
    private var subPhase = 0.0

    private var glideCooldown = sr * 14
    private var glideActive = false
    private var glidePos = 0f
    private var glidePhase = 0.0
    private var glideLen = sr * 5

    override fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        for (i in 0 until frames) {
            val flowL = flowLpL.process(rng.nextFloat()) * 0.42f
            val flowR = flowLpR.process(rng.nextFloat()) * 0.42f

            breathPhase += 0.08 / sr
            if (breathPhase >= 1.0) breathPhase -= 1.0
            val breath = 0.5f + 0.5f * sin(2.0 * PI * breathPhase).toFloat()

            subPhase += (58.0 + 4.0 * breath) / sr
            if (subPhase >= 1.0) subPhase -= 1.0
            val sub = sin(2.0 * PI * subPhase).toFloat() * 0.18f * (0.45f + 0.55f * breath)

            var glide = 0f
            if (!glideActive) {
                glideCooldown--
                if (glideCooldown <= 0) {
                    glideActive = true
                    glidePos = 0f
                    glidePhase = 0.0
                    glideLen = (sr * (4.5f + rng.nextUnipolar() * 2.5f)).toInt()
                    glideCooldown = (sr * (18f + rng.nextUnipolar() * 12f)).toInt()
                }
            }
            if (glideActive) {
                glidePos += 1f / glideLen.toFloat()
                if (glidePos >= 1f) {
                    glideActive = false
                } else {
                    val f = 420f - 140f * glidePos
                    glidePhase += f / sr
                    if (glidePhase >= 1.0) glidePhase -= 1.0
                    val env = sin(PI.toFloat() * glidePos)
                    glide = sin(2.0 * PI * glidePhase).toFloat() * env * env * 0.10f
                }
            }

            val busL = flowL + sub + glide
            val busR = flowR + sub + glide * 0.96f

            val wet = fdn.process((busL + busR) * 0.5f)
            outL[i] = busL * 0.9f + wet * 0.5f
            outR[i] = busR * 0.9f + fdn.lastWet * 0.5f
        }
    }

    override fun reset() {
        glideActive = false
        glideCooldown = sr * 14
        fdn.reset()
    }
}

// ===========================================================================
// 4. Orbital-Bruecke - Warp-Kern-Sub-Drone
// ===========================================================================

class OrbitalBrueckeWorld(sr: Int) : WorldVoice(sr) {

    private val rng = FastRng(0x4F524249)
    private val phases = DoubleArray(3)
    private val freq = floatArrayOf(40f, 60f, 80f)
    private var beatPhase = 0.0

    private val airBpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.BAND_PASS, 700f, 0.6f, 0f)
    }
    private val airBpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.BAND_PASS, 900f, 0.6f, 0f)
    }
    private val airHpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.HIGH_PASS, 350f, 0.707f, 0f)
    }
    private val airHpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.HIGH_PASS, 350f, 0.707f, 0f)
    }
    private val airLpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 1200f, 0.707f, 0f)
    }
    private val airLpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 1200f, 0.707f, 0f)
    }
    private val fdn = FdnReverb(sr, 0.86f)

    override fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        for (i in 0 until frames) {
            beatPhase += 0.15 / sr
            if (beatPhase >= 1.0) beatPhase -= 1.0
            val beat = 0.5f + 0.5f * sin(2.0 * PI * beatPhase).toFloat()

            var sub = 0f
            for (k in 0 until 3) {
                phases[k] += freq[k].toDouble() / sr
                if (phases[k] >= 1.0) phases[k] -= 1.0
                sub += sin(2.0 * PI * phases[k]).toFloat() * (0.55f - 0.12f * k)
            }
            sub *= 0.20f * (0.75f + 0.25f * beat)

            val aL = airLpL.process(airHpL.process(airBpL.process(rng.nextFloat()))) * 0.035f
            val aR = airLpR.process(airHpR.process(airBpR.process(rng.nextFloat()))) * 0.035f

            val busL = sub + aL
            val busR = sub + aR

            val wet = fdn.process((busL + busR) * 0.5f)
            outL[i] = busL + wet * 0.42f
            outR[i] = busR + fdn.lastWet * 0.42f
        }
    }

    override fun reset() {
        java.util.Arrays.fill(phases, 0.0)
        fdn.reset()
    }
}

// ===========================================================================
// 5. Kristall-Dom - gestrichene Glasharmonika
// ===========================================================================

class KristallDomWorld(sr: Int) : WorldVoice(sr) {

    private companion object {
        val SCALE = floatArrayOf(
            261.63f, 293.66f, 329.63f, 369.99f,
            391.99f, 440.00f, 493.88f
        )
    }

    private val phases = DoubleArray(SCALE.size)
    private val env = FloatArray(SCALE.size)
    private val envTarget = FloatArray(SCALE.size)
    private val envRate = FloatArray(SCALE.size)
    private val rng = FastRng(0x4B524953)
    private var eventCooldown = sr
    private val fdn = FdnReverb(sr, 0.93f)

    override fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        for (i in 0 until frames) {
            if (eventCooldown-- <= 0) {
                val v = rng.nextInt(SCALE.size)
                val dur = 4f + rng.nextUnipolar() * 3f
                envTarget[v] = 0.16f + rng.nextUnipolar() * 0.10f
                envRate[v] = 1f / (dur * sr)
                eventCooldown = (sr * (3.5f + rng.nextUnipolar() * 4.5f)).toInt()
            }

            var sum = 0f
            for (v in SCALE.indices) {
                if (env[v] < envTarget[v]) {
                    env[v] = min(envTarget[v], env[v] + envRate[v] * 1.4f)
                } else {
                    env[v] = max(0f, env[v] - envRate[v] * 0.55f)
                }
                if (env[v] <= 0.0001f) continue

                phases[v] += SCALE[v].toDouble() / sr
                if (phases[v] >= 1.0) phases[v] -= 1.0

                val s = sin(2.0 * PI * phases[v]).toFloat()
                val s2 = sin(4.0 * PI * phases[v]).toFloat() * 0.18f
                sum += (s + s2) * env[v]
            }
            sum *= 0.55f

            val wet = fdn.process(sum)
            outL[i] = sum * 0.55f + wet * 0.75f
            outR[i] = sum * 0.55f + fdn.lastWet * 0.75f
        }
    }

    override fun reset() {
        java.util.Arrays.fill(phases, 0.0)
        java.util.Arrays.fill(env, 0f)
        java.util.Arrays.fill(envTarget, 0f)
        eventCooldown = sr
        fdn.reset()
    }
}

// ===========================================================================
// 6. Analog-Tape-Kosmos
// ===========================================================================

class TapeKosmosWorld(sr: Int) : WorldVoice(sr) {

    private companion object {
        val CHORD = floatArrayOf(
            87.31f, 110.00f, 130.81f, 164.81f,
            146.83f, 174.61f, 220.00f, 261.63f, 329.63f
        )
        val GAIN = floatArrayOf(
            0.55f, 0.45f, 0.40f, 0.35f,
            0.30f, 0.28f, 0.24f, 0.20f, 0.18f
        )
    }

    private val phases = DoubleArray(CHORD.size)
    private var wowPhase = 0.0
    private var flutterPhase = 0.0
    private val rng = FastRng(0x54415045)

    private val hissLp = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 6200f, 0.707f, 0f)
    }
    private val hissHp = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.HIGH_PASS, 1200f, 0.707f, 0f)
    }
    private val warmLpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 3400f, 0.6f, 0f)
    }
    private val warmLpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 3400f, 0.6f, 0f)
    }
    private val fdn = FdnReverb(sr, 0.86f)

    override fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        for (i in 0 until frames) {
            wowPhase += 0.35 / sr
            flutterPhase += 5.2 / sr
            if (wowPhase >= 1.0) wowPhase -= 1.0
            if (flutterPhase >= 1.0) flutterPhase -= 1.0

            val wow = sin(2.0 * PI * wowPhase).toFloat() * 0.0042f
            val flutter = sin(2.0 * PI * flutterPhase).toFloat() * 0.0011f
            val detune = 1f + wow + flutter

            var sum = 0f
            for (v in CHORD.indices) {
                phases[v] += (CHORD[v] * detune).toDouble() / sr
                if (phases[v] >= 1.0) phases[v] -= 1.0
                sum += triangleFromPhase(phases[v]) * GAIN[v]
            }
            sum *= 0.13f

            // Bandsattigung
            var l = tanh(sum * 1.6f) * 0.62f
            var r = tanh(sum * 1.6f) * 0.62f

            l = warmLpL.process(l)
            r = warmLpR.process(r)

            val hiss = hissLp.process(hissHp.process(rng.nextFloat())) * 0.012f
            l += hiss
            r += hiss * 0.93f

            val wet = fdn.process((l + r) * 0.5f)
            outL[i] = l + wet * 0.30f
            outR[i] = r + fdn.lastWet * 0.30f
        }
    }

    override fun reset() {
        java.util.Arrays.fill(phases, 0.0)
        wowPhase = 0.0
        flutterPhase = 0.0
        fdn.reset()
    }
}

// ===========================================================================
// 7. Nachtzug-Schlafwagen
// ===========================================================================

class NachtzugWorld(sr: Int) : WorldVoice(sr) {

    private val rng = FastRng(0x5A555A5A)
    private val rumbleLpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 140f, 0.75f, 0f)
    }
    private val rumbleLpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 135f, 0.75f, 0f)
    }
    private val windBpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.BAND_PASS, 480f, 0.5f, 0f)
    }
    private val windBpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.BAND_PASS, 560f, 0.5f, 0f)
    }
    private val clackLp = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 120f, 0.9f, 0f)
    }
    private val fdn = FdnReverb(sr, 0.76f)

    private var clackCooldown = sr
    private var clackEnv = 0f

    override fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        for (i in 0 until frames) {
            val nL = rng.nextFloat()
            val nR = rng.nextFloat()

            val rumL = rumbleLpL.process(nL) * 0.50f
            val rumR = rumbleLpR.process(nR) * 0.50f

            val windL = windBpL.process(nL) * 0.055f
            val windR = windBpR.process(nR) * 0.055f

            if (clackCooldown-- <= 0) {
                clackEnv = 0.42f
                clackCooldown = (sr * (1.05f + rng.nextUnipolar() * 0.35f)).toInt()
            }
            var clack = 0f
            if (clackEnv > 0.0001f) {
                clack = clackLp.process(rng.nextFloat() * clackEnv) * 0.85f
                clackEnv *= 0.9988f
            }

            val busL = rumL + windL + clack
            val busR = rumR + windR + clack * 0.94f

            val wet = fdn.process((busL + busR) * 0.5f)
            outL[i] = busL + wet * 0.22f
            outR[i] = busR + fdn.lastWet * 0.22f
        }
    }

    override fun reset() {
        clackCooldown = sr
        clackEnv = 0f
        fdn.reset()
    }
}

// ===========================================================================
// 8. Gletscher-Hoehle - Comb-Filter-Polarwind
// ===========================================================================

class GletscherHoehleWorld(sr: Int) : WorldVoice(sr) {

    private val rng = FastRng(0x474C4554)

    private val combLen = 977
    private val combBuf = FloatArray(combLen)
    private var combIdx = 0
    private val combFb = 0.62f

    private val windLpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 1400f, 0.6f, 0f)
    }
    private val windLpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 1400f, 0.6f, 0f)
    }
    private val windBpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.BAND_PASS, 900f, 0.7f, 0f)
    }
    private val windBpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.BAND_PASS, 1050f, 0.7f, 0f)
    }
    private val fdn = FdnReverb(sr, 0.92f)

    private var subPhase = 0.0
    private var subMod = 0.0

    private var pingCooldown = sr * 4
    private var pingEnv = 0f
    private var pingPhase = 0.0
    private var pingFreq = 1800f

    override fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        for (i in 0 until frames) {
            val comb = combBuf[combIdx]
            val fresh = rng.nextFloat() * 0.4f + comb * combFb
            combBuf[combIdx] = fresh
            combIdx++
            if (combIdx >= combLen) combIdx = 0

            val windL = windBpL.process(windLpL.process(fresh)) * 0.32f
            val windR = windBpR.process(windLpR.process(fresh)) * 0.30f

            subMod += 0.045 / sr
            if (subMod >= 1.0) subMod -= 1.0
            val subAmp = 0.5f + 0.5f * sin(2.0 * PI * subMod).toFloat()

            subPhase += (44.0 + 5.0 * subAmp) / sr
            if (subPhase >= 1.0) subPhase -= 1.0
            val sub = sin(2.0 * PI * subPhase).toFloat() * 0.16f * subAmp

            if (pingCooldown-- <= 0) {
                pingEnv = 0.12f + rng.nextUnipolar() * 0.08f
                pingPhase = 0.0
                pingFreq = 1500f + rng.nextUnipolar() * 1400f
                pingCooldown = (sr * (6f + rng.nextUnipolar() * 9f)).toInt()
            }
            var ping = 0f
            if (pingEnv > 0.0001f) {
                val mod = sin(2.0 * PI * pingPhase * 1.41).toFloat() * 2.4f
                pingPhase += (pingFreq + mod * 40f).toDouble() / sr
                if (pingPhase >= 1.0) pingPhase -= 1.0
                ping = sin(2.0 * PI * pingPhase).toFloat() * pingEnv
                pingEnv *= 0.9993f
            }

            val busL = windL + sub + ping
            val busR = windR + sub + ping * 0.9f

            val wet = fdn.process((busL + busR) * 0.5f)
            outL[i] = busL + wet * 0.55f
            outR[i] = busR + fdn.lastWet * 0.55f
        }
    }

    override fun reset() {
        java.util.Arrays.fill(combBuf, 0f)
        combIdx = 0
        pingEnv = 0f
        pingCooldown = sr * 4
        fdn.reset()
    }
}

// ===========================================================================
// 9. Nachtwald-Biotop
// ===========================================================================

class NachtwaldWorld(sr: Int) : WorldVoice(sr) {

    private val rng = FastRng(0x4E414348)

    private val leafBpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.BAND_PASS, 2400f, 0.8f, 0f)
    }
    private val leafBpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.BAND_PASS, 2800f, 0.8f, 0f)
    }
    private val leafLpL = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 5200f, 0.707f, 0f)
    }
    private val leafLpR = BiquadFilter(sr).apply {
        configure(BiquadFilter.Kind.LOW_PASS, 5200f, 0.707f, 0f)
    }
    private val fdn = FdnReverb(sr, 0.86f)

    private var rustlePhase = 0.0

    private var cricketPhase = 0.0
    private var cricketPhase2 = 0.0
    private var cricketAm = 0.0

    private var dropCooldown = sr * 7
    private var dropEnv = 0f
    private var dropPhase = 0.0
    private var dropFreq = 900f

    override fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        for (i in 0 until frames) {
            rustlePhase += 0.3 / sr
            if (rustlePhase >= 1.0) rustlePhase -= 1.0
            val rustle = 0.6f + 0.4f * sin(2.0 * PI * rustlePhase).toFloat()

            val leafL = leafLpL.process(leafBpL.process(rng.nextFloat())) * 0.075f * rustle
            val leafR = leafLpR.process(leafBpR.process(rng.nextFloat())) * 0.075f * rustle

            cricketPhase += 4200.0 / sr
            cricketPhase2 += 4180.0 / sr
            if (cricketPhase >= 1.0) cricketPhase -= 1.0
            if (cricketPhase2 >= 1.0) cricketPhase2 -= 1.0

            cricketAm += 23.0 / sr
            if (cricketAm >= 1.0) cricketAm -= 1.0

            val am = 0.5f + 0.5f * sin(2.0 * PI * cricketAm).toFloat()
            val fm = sin(4.0 * PI * cricketPhase2).toFloat() * 0.6f
            val cricket = (
                sin(2.0 * PI * cricketPhase + fm).toFloat() +
                    sin(2.0 * PI * cricketPhase2).toFloat() * 0.5f
                ) * am * 0.0065f

            if (dropCooldown-- <= 0) {
                dropEnv = 0.10f
                dropPhase = 0.0
                dropFreq = 700f + rng.nextUnipolar() * 500f
                dropCooldown = (sr * (9f + rng.nextUnipolar() * 12f)).toInt()
            }
            var drop = 0f
            if (dropEnv > 0.0001f) {
                dropPhase += dropFreq.toDouble() / sr
                if (dropPhase >= 1.0) dropPhase -= 1.0
                dropFreq *= 0.99993f
                drop = sin(2.0 * PI * dropPhase).toFloat() * dropEnv
                dropEnv *= 0.9986f
            }

            val busL = leafL + cricket + drop
            val busR = leafR + cricket * 0.94f + drop * 0.88f

            val wet = fdn.process((busL + busR) * 0.5f)
            outL[i] = busL + wet * 0.45f
            outR[i] = busR + fdn.lastWet * 0.45f
        }
    }

    override fun reset() {
        dropEnv = 0f
        dropCooldown = sr * 7
        fdn.reset()
    }
}

// ===========================================================================
// 10. Gravitations-Horizont - Shepard-Oktav-Illusion
// ===========================================================================

class SingularitaetWorld(sr: Int) : WorldVoice(sr) {

    private companion object {
        const val LAYERS = 6
        const val BASE_HZ = 55f
        const val SWEEP_HZ = 1f / 24f
    }

    private val phases = DoubleArray(LAYERS)
    private val weights = FloatArray(LAYERS)
    private var sweep = 0.0
    private val fdn = FdnReverb(sr, 0.95f)

    init {
        updateWeights(0f)
    }

    /**
     * Glockenfoermige Gewichtung ueber die Oktav-Ebenen - zirkulaer, damit
     * beim Oktavsprung kein Pegelknick entsteht.
     */
    private fun updateWeights(s: Float) {
        val center = (LAYERS - 1) * 0.5f
        var norm = 0f
        for (k in 0 until LAYERS) {
            var d = (k + s) - center
            while (d > LAYERS / 2f) d -= LAYERS
            while (d < -LAYERS / 2f) d += LAYERS
            val w = exp(-(d * d) / (2f * 1.15f * 1.15f))
            weights[k] = w
            norm += w
        }
        if (norm > 1e-6f) {
            for (k in 0 until LAYERS) weights[k] /= norm
        }
    }

    override fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        sweep += (frames.toFloat() * SWEEP_HZ) / sr
        if (sweep >= 1.0) sweep -= 1.0
        updateWeights(sweep.toFloat())

        for (i in 0 until frames) {
            var sum = 0f
            for (k in 0 until LAYERS) {
                val f = BASE_HZ * Math.pow(2.0, (k + sweep)).toFloat()
                phases[k] += f.toDouble() / sr
                if (phases[k] >= 1.0) phases[k] -= 1.0
                sum += sin(2.0 * PI * phases[k]).toFloat() * weights[k]
            }
            sum *= 0.30f

            val wet = fdn.process(sum)
            outL[i] = sum * 0.42f + wet * 0.85f
            outR[i] = sum * 0.42f + fdn.lastWet * 0.85f
        }
    }

    override fun reset() {
        java.util.Arrays.fill(phases, 0.0)
        sweep = 0.0
        fdn.reset()
    }
}

// ===========================================================================
// Wiederverwendbare DSP-Bausteine
// ===========================================================================

/** Xorshift32 - schnell, ohne Allokation. */
class FastRng(seed: Int) {

    private var s: Int = if (seed == 0) 0x1BADB002.toInt() else seed

    fun nextInt(): Int {
        var x = s
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        s = x
        return x
    }

    fun nextInt(bound: Int): Int = (nextInt() ushr 1) % bound

    /** Gleichverteilt in [-1, 1). */
    fun nextFloat(): Float = (nextInt() shr 8) / 8388608f

    /** Gleichverteilt in [0, 1). */
    fun nextUnipolar(): Float = ((nextInt() ushr 8) and 0x7FFFFF) / 8388608f
}

/**
 * Biquad-Filter nach dem RBJ-Cookbook.
 * Unterstuetzt Low-Pass, High-Pass, Band-Pass und Peaking-EQ.
 */
class BiquadFilter(private val sampleRate: Int) {

    enum class Kind { LOW_PASS, HIGH_PASS, BAND_PASS, PEAKING_EQ }

    private var b0 = 1f
    private var b1 = 0f
    private var b2 = 0f
    private var a1 = 0f
    private var a2 = 0f

    private var x1 = 0f
    private var x2 = 0f
    private var y1 = 0f
    private var y2 = 0f

    fun configure(kind: Kind, frequency: Float, q: Float, peakGainDb: Float) {
        val f = frequency.coerceIn(10f, sampleRate * 0.45f)
        val w0 = 2.0 * PI * f / sampleRate
        val cosw0 = cos(w0)
        val sinw0 = sin(w0)
        val alpha = sinw0 / (2.0 * q.coerceAtLeast(0.05f))

        var nb0 = 0.0
        var nb1 = 0.0
        var nb2 = 0.0
        var na0 = 1.0
        var na1 = 0.0
        var na2 = 0.0

        when (kind) {
            Kind.LOW_PASS -> {
                nb0 = (1.0 - cosw0) / 2.0
                nb1 = 1.0 - cosw0
                nb2 = (1.0 - cosw0) / 2.0
                na0 = 1.0 + alpha
                na1 = -2.0 * cosw0
                na2 = 1.0 - alpha
            }

            Kind.HIGH_PASS -> {
                nb0 = (1.0 + cosw0) / 2.0
                nb1 = -(1.0 + cosw0)
                nb2 = (1.0 + cosw0) / 2.0
                na0 = 1.0 + alpha
                na1 = -2.0 * cosw0
                na2 = 1.0 - alpha
            }

            Kind.BAND_PASS -> {
                nb0 = alpha
                nb1 = 0.0
                nb2 = -alpha
                na0 = 1.0 + alpha
                na1 = -2.0 * cosw0
                na2 = 1.0 - alpha
            }

            Kind.PEAKING_EQ -> {
                val a = 10.0.pow(peakGainDb / 40.0)
                nb0 = 1.0 + alpha * a
                nb1 = -2.0 * cosw0
                nb2 = 1.0 - alpha * a
                na0 = 1.0 + alpha / a
                na1 = -2.0 * cosw0
                na2 = 1.0 - alpha / a
            }
        }

        b0 = (nb0 / na0).toFloat()
        b1 = (nb1 / na0).toFloat()
        b2 = (nb2 / na0).toFloat()
        a1 = (na1 / na0).toFloat()
        a2 = (na2 / na0).toFloat()
    }

    fun process(x: Float): Float {
        val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = x
        y2 = y1
        y1 = y
        return y
    }

    fun reset() {
        x1 = 0f
        x2 = 0f
        y1 = 0f
        y2 = 0f
    }
}

/**
 * 4-Kanal-Feedback-Delay-Network (FDN) fuer einen Hall mit
 * Primzahl-Delay-Laengen und eingebettetem Daempfungs-Low-Pass.
 */
class FdnReverb(sampleRate: Int, feedback: Float) {

    private val len0: Int
    private val len1: Int
    private val len2: Int
    private val len3: Int

    private val buf0: FloatArray
    private val buf1: FloatArray
    private val buf2: FloatArray
    private val buf3: FloatArray

    private var i0 = 0
    private var i1 = 0
    private var i2 = 0
    private var i3 = 0

    private val damp = 0.42f
    private val fb = feedback.coerceIn(0f, 0.95f)

    private val lp0 = DcLp()
    private val lp1 = DcLp()
    private val lp2 = DcLp()
    private val lp3 = DcLp()

    /** Zuletzt berechneter Wet-Anteil - fuer den zweiten Kanal. */
    @Volatile
    var lastWet: Float = 0f
        private set

    init {
        len0 = prime((sampleRate * 0.0311f).toInt())
        len1 = prime((sampleRate * 0.0437f).toInt())
        len2 = prime((sampleRate * 0.0571f).toInt())
        len3 = prime((sampleRate * 0.0713f).toInt())

        buf0 = FloatArray(len0)
        buf1 = FloatArray(len1)
        buf2 = FloatArray(len2)
        buf3 = FloatArray(len3)
    }

    fun process(input: Float): Float {
        val d0 = buf0[i0]
        val d1 = buf1[i1]
        val d2 = buf2[i2]
        val d3 = buf3[i3]

        // Hadamard-artige 4x4-Mischung, einheitlich skaliert
        val m0 = 0.5f * (d0 + d1 + d2 + d3)
        val m1 = 0.5f * (d0 - d1 + d2 - d3)
        val m2 = 0.5f * (d0 + d1 - d2 - d3)
        val m3 = 0.5f * (d0 - d1 - d2 + d3)

        buf0[i0] = input + lp0.process(m0) * fb
        buf1[i1] = input + lp1.process(m1) * fb
        buf2[i2] = input + lp2.process(m2) * fb
        buf3[i3] = input + lp3.process(m3) * fb

        i0++
        if (i0 >= len0) i0 = 0
        i1++
        if (i1 >= len1) i1 = 0
        i2++
        if (i2 >= len2) i2 = 0
        i3++
        if (i3 >= len3) i3 = 0

        val wet = (d0 + d1 + d2 + d3) * 0.25f
        lastWet = wet
        return wet
    }

    fun reset() {
        java.util.Arrays.fill(buf0, 0f)
        java.util.Arrays.fill(buf1, 0f)
        java.util.Arrays.fill(buf2, 0f)
        java.util.Arrays.fill(buf3, 0f)
        i0 = 0
        i1 = 0
        i2 = 0
        i3 = 0
        lp0.reset()
        lp1.reset()
        lp2.reset()
        lp3.reset()
        lastWet = 0f
    }

    /** Daempfungs-Tiefpass erster Ordnung. */
    private inner class DcLp {
        private var z = 0f

        fun process(x: Float): Float {
            z += (x - z) * damp
            return z
        }

        fun reset() {
            z = 0f
        }
    }

    private fun prime(target: Int): Int {
        var n = target.coerceAtLeast(97)
        while (!isPrime(n)) n++
        return n
    }

    private fun isPrime(n: Int): Boolean {
        if (n < 2) return false
        if (n % 2 == 0) return n == 2
        var k = 3
        while (k * k <= n) {
            if (n % k == 0) return false
            k += 2
        }
        return true
    }
}

/**
 * One-Pole-Glaettung fuer Pegel und Parameter - gegen Zipper-Noise.
 */
class OnePoleSmoother(sampleRate: Int, timeMs: Float) {

    private val coeff: Float = run {
        val tauSamples = (sampleRate * (timeMs / 1000f)).coerceAtLeast(1f)
        1f - exp(-1f / tauSamples)
    }

    var value: Float = 0f
        private set

    var target: Float = 0f

    fun next(): Float {
        value += (target - value) * coeff
        return value
    }

    fun snapTo(v: Float) {
        value = v
        target = v
    }
}

/** Dreieckswelle aus der Phasenlage 0..1. */
internal fun triangleFromPhase(phase: Double): Float {
    val p = phase - floor(phase)
    return (4.0 * abs(p - 0.5) - 1.0).toFloat()
}