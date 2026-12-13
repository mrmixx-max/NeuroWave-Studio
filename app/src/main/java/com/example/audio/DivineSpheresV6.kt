package com.example.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Vol. 6 — Göttliche Klangsphären DSP-Engine ([DivineSphereEngineV6]).
 *
 * 100 % mathematische und strukturelle Parität mit Rust `divine_spheres_v6.rs`.
 * 48.000 Hz Stereo (auch für 44.100 Hz konfigurierbar), 100 % prozedural,
 * Zero-Allocation & Lock-Free im Render-Pfad.
 *
 * Alle 36 Göttlichen Klangsphären basieren auf reinen Naturton-Intervallen
 * (Just Intonation), seidigen Chor-Formanten ([SacredFormantBank]),
 * kathedralem 4-Kanal-Shimmer-FDN ([CathedralShimmerFdn]), prozeduralen
 * Äther-Harfen ([CelestialPluck]) und tibetischen Klangschalen ([SingingBowlModal]).
 */
object DivineSpheresV6Constants {
    const val SAMPLE_RATE: Int = 48_000
    const val CHUNK_FRAMES: Int = 512
    const val MIN_DB: Float = -60.0f
    const val MAX_DB: Float = 6.0f
    const val CROSSFADE_SECONDS: Float = 1.5f
    const val TWO_PI: Double = 2.0 * PI
    const val PHI: Double = 1.618033988749895

    fun dbToLinear(db: Float): Float {
        if (db <= MIN_DB + 0.001f) return 0f
        val clamped = db.coerceIn(MIN_DB, MAX_DB)
        return 10.0f.pow(clamped / 20.0f)
    }
}

/** Deterministischer Xorshift64-Zufallsgenerator ohne Heap-Allokation. */
class FastRngV6(seed: Long) {
    private var state: Long = if (seed == 0L) -0x61c8864680b583ebL else seed

    fun nextLong(): Long {
        var x = state
        x = x xor (x shl 13)
        x = x xor (x ushr 7)
        x = x xor (x shl 17)
        state = x
        return x
    }

    fun nextUnipolar(): Float = ((nextLong() ushr 40).toFloat()) * (1.0f / 16_777_216.0f)

    fun nextBipolar(): Float = nextUnipolar() * 2.0f - 1.0f
}

/** Klickfreier One-Pole-Smoother (~20 ms) mit exaktem Null-Snap bei < 1e-6. */
class OnePoleSmootherV6(sampleRate: Float, timeMs: Float, initial: Float) {
    private var current: Float = initial
    private var target: Float = initial
    private val coeff: Float = 1.0f - exp(-1.0f / (timeMs * 0.001f * sampleRate).coerceAtLeast(1.0f))

    fun setTarget(value: Float) {
        target = value
    }

    fun reset(value: Float) {
        current = value
        target = value
    }

    fun next(): Float {
        current += (target - current) * coeff
        if (abs(target - current) < 1e-6f) {
            current = target
        }
        return current
    }
}

/** Direct-Form-II-Transposed Biquad-Filter (Zero-Allocation). */
class BiquadFilterV6 {
    private var b0 = 1.0f
    private var b1 = 0.0f
    private var b2 = 0.0f
    private var a1 = 0.0f
    private var a2 = 0.0f
    private var z1 = 0.0f
    private var z2 = 0.0f

    fun setLowpass(sr: Float, cutoffHz: Float, q: Float) {
        val fc = cutoffHz.coerceIn(20f, sr * 0.45f)
        val w0 = (2.0 * PI * fc / sr).toFloat()
        val cosW = cos(w0)
        val alpha = sin(w0) / (2.0f * q.coerceAtLeast(0.1f))
        val a0 = 1.0f + alpha
        b0 = ((1.0f - cosW) * 0.5f) / a0
        b1 = (1.0f - cosW) / a0
        b2 = b0
        a1 = (-2.0f * cosW) / a0
        a2 = (1.0f - alpha) / a0
    }

    fun setBandpass(sr: Float, centerHz: Float, q: Float) {
        val fc = centerHz.coerceIn(40f, sr * 0.42f)
        val w0 = (2.0 * PI * fc / sr).toFloat()
        val cosW = cos(w0)
        val alpha = sin(w0) / (2.0f * q.coerceAtLeast(0.25f))
        val a0 = 1.0f + alpha
        b0 = alpha / a0
        b1 = 0.0f
        b2 = -alpha / a0
        a1 = (-2.0f * cosW) / a0
        a2 = (1.0f - alpha) / a0
    }

    fun setPeaking(sr: Float, centerHz: Float, q: Float, gainDb: Float) {
        val fc = centerHz.coerceIn(20f, sr * 0.45f)
        val a = 10.0f.pow(gainDb / 40.0f)
        val w0 = (2.0 * PI * fc / sr).toFloat()
        val cosW = cos(w0)
        val alpha = sin(w0) / (2.0f * q.coerceAtLeast(0.1f))
        val a0 = 1.0f + alpha / a
        b0 = (1.0f + alpha * a) / a0
        b1 = (-2.0f * cosW) / a0
        b2 = (1.0f - alpha * a) / a0
        a1 = (-2.0f * cosW) / a0
        a2 = (1.0f - alpha / a) / a0
    }

    fun process(x: Float): Float {
        val y = b0 * x + z1
        z1 = b1 * x - a1 * y + z2
        z2 = b2 * x - a2 * y
        return y
    }

    fun reset() {
        z1 = 0f
        z2 = 0f
    }
}

private class DcBlockerV6(sr: Float) {
    private val r: Float = 1.0f - min((2.0 * PI * 18.0 / sr).toFloat(), 0.05f)
    private var x1 = 0.0f
    private var y1 = 0.0f

    fun process(x: Float): Float {
        val y = x - x1 + r * y1
        x1 = x
        y1 = y
        return y
    }

    fun reset() {
        x1 = 0f
        y1 = 0f
    }
}

/** 3 samtige Chor-Formant-Filter mit weichem Vokal-Morphing (U <-> O <-> A). */
class SacredFormantBank(private val sr: Float) {
    private val fL = Array(3) { BiquadFilterV6() }
    private val fR = Array(3) { BiquadFilterV6() }
    private var lastMorph = -1f
    private var tick = 0
    var outL = 0f
        private set
    var outR = 0f
        private set

    init {
        updateFormants(0f)
    }

    private fun updateFormants(morph: Float) {
        val m = morph.coerceIn(0f, 2f)
        val c1: Float
        val c2: Float
        val c3: Float
        if (m <= 1f) {
            c1 = 320f + (450f - 320f) * m
            c2 = 720f + (850f - 720f) * m
            c3 = 2250f + (2450f - 2250f) * m
        } else {
            val t = m - 1f
            c1 = 450f + (700f - 450f) * t
            c2 = 850f + (1150f - 850f) * t
            c3 = 2450f + (2600f - 2450f) * t
        }
        fL[0].setBandpass(sr, c1, 4.2f)
        fL[1].setBandpass(sr, c2, 5.0f)
        fL[2].setBandpass(sr, c3, 6.2f)
        fR[0].setBandpass(sr, c1 * 1.008f, 4.2f)
        fR[1].setBandpass(sr, c2 * 1.008f, 5.0f)
        fR[2].setBandpass(sr, c3 * 1.008f, 6.2f)
        lastMorph = m
    }

    fun process(inL: Float, inR: Float, morph: Float) {
        tick++
        if ((tick and 63) == 0 && abs(morph - lastMorph) > 0.004f) {
            updateFormants(morph)
        }
        outL = fL[0].process(inL) * 1.55f + fL[1].process(inL) * 0.95f + fL[2].process(inL) * 0.32f
        outR = fR[0].process(inR) * 1.55f + fR[1].process(inR) * 0.95f + fR[2].process(inR) * 0.32f
    }

    fun reset() {
        for (i in 0..2) {
            fL[i].reset()
            fR[i].reset()
        }
    }
}

/** 4-Kanal-Primzahl-Kathedral-FDN mit warmer Dämpfung und +1-Oktav-Shimmer-Tap. */
class CathedralShimmerFdn(sr: Int) {
    private val lines: Array<FloatArray>
    private val writeIdx = IntArray(4)
    private val damp = FloatArray(4)
    private val rd = FloatArray(4)
    private val shimmerRead = FloatArray(2)
    private val shimmerLp = FloatArray(2)
    var outL = 0f
        private set
    var outR = 0f
        private set

    init {
        val scale = sr.toDouble() / DivineSpheresV6Constants.SAMPLE_RATE.toDouble()
        val primes = intArrayOf(1511, 2131, 2909, 3677)
        val mins = intArrayOf(256, 384, 512, 640)
        lines = Array(4) { c ->
            val len = max((primes[c] * scale).roundToInt(), mins[c])
            FloatArray(len)
        }
    }

    fun process(inL: Float, inR: Float, feedback: Float, dampCoeff: Float, shimmerAmount: Float) {
        val fb = feedback.coerceIn(0.25f, 0.88f)
        val d = dampCoeff.coerceIn(0.08f, 0.65f)

        for (c in 0..3) {
            val s = lines[c][writeIdx[c]]
            damp[c] += (s - damp[c]) * d
            rd[c] = damp[c]
        }

        var shimL = 0f
        var shimR = 0f
        if (shimmerAmount > 0.001f) {
            for (k in 0..1) {
                val c = k * 2
                val buf = lines[c]
                val len = buf.size
                val lenF = len.toFloat()
                shimmerRead[k] += 2.0f
                if (shimmerRead[k] >= lenF) shimmerRead[k] -= lenF
                val p1 = shimmerRead[k]
                var p2 = p1 + lenF * 0.5f
                if (p2 >= lenF) p2 -= lenF
                val i1 = p1.toInt()
                val i2 = p2.toInt()
                val f1 = p1 - i1
                val f2 = p2 - i2
                val s1 = buf[i1] * (1f - f1) + buf[(i1 + 1) % len] * f1
                val s2 = buf[i2] * (1f - f2) + buf[(i2 + 1) % len] * f2
                val w1 = sin(PI * (p1 / lenF)).toFloat()
                val w2 = sin(PI * (p2 / lenF)).toFloat()
                val raw = (s1 * w1 * w1 + s2 * w2 * w2) * 0.65f
                shimmerLp[k] += (raw - shimmerLp[k]) * 0.22f
                if (k == 0) shimL = shimmerLp[k] else shimR = shimmerLp[k]
            }
        }

        val h0 = 0.5f * (rd[0] + rd[1] + rd[2] + rd[3])
        val h1 = 0.5f * (rd[0] - rd[1] + rd[2] - rd[3])
        val h2 = 0.5f * (rd[0] + rd[1] - rd[2] - rd[3])
        val h3 = 0.5f * (rd[0] - rd[1] - rd[2] + rd[3])

        writeLine(0, (inL + h0 * fb + shimL * shimmerAmount * 0.42f).coerceIn(-2.5f, 2.5f))
        writeLine(1, (inR + h1 * fb + shimR * shimmerAmount * 0.42f).coerceIn(-2.5f, 2.5f))
        writeLine(2, (inL * 0.7f + inR * 0.3f + h2 * fb).coerceIn(-2.5f, 2.5f))
        writeLine(3, (inR * 0.7f + inL * 0.3f + h3 * fb).coerceIn(-2.5f, 2.5f))

        outL = (rd[0] + rd[2]) * 0.46f + shimL * shimmerAmount * 0.55f
        outR = (rd[1] + rd[3]) * 0.46f + shimR * shimmerAmount * 0.55f
    }

    private fun writeLine(c: Int, value: Float) {
        val buf = lines[c]
        val idx = writeIdx[c]
        buf[idx] = value
        writeIdx[c] = if (idx + 1 >= buf.size) 0 else idx + 1
    }

    fun reset() {
        for (c in 0..3) {
            lines[c].fill(0f)
            writeIdx[c] = 0
            damp[c] = 0f
        }
        shimmerRead.fill(0f)
        shimmerLp.fill(0f)
    }
}

/** Weiche Karplus-Strong / Äther-Harfen-Resonanz (3 Stimmen, Zero-Alloc). */
class CelestialPluck(private val sr: Float) {
    private val maxDelay = 1024
    private val lines = Array(3) { FloatArray(maxDelay) }
    private val lens = IntArray(3) { 128 }
    private val pos = IntArray(3)
    private val lp = FloatArray(3)
    private val pan = floatArrayOf(0.35f, 0.5f, 0.65f)
    private var nextVoice = 0
    var outL = 0f
        private set
    var outR = 0f
        private set

    fun trigger(freqHz: Float, amp: Float, panPos: Float) {
        val v = nextVoice
        nextVoice = (nextVoice + 1) % 3
        val period = (sr / freqHz.coerceIn(110f, 2400f)).roundToInt().coerceIn(16, maxDelay - 1)
        lens[v] = period
        pos[v] = 0
        lp[v] = 0f
        pan[v] = panPos.coerceIn(0.15f, 0.85f)
        val buf = lines[v]
        for (i in 0 until period) {
            val ph = i.toFloat() / period.toFloat()
            val win = sin(PI * ph).toFloat()
            val exc = sin(2.0 * PI * ph).toFloat() * 0.78f + sin(4.0 * PI * ph).toFloat() * 0.22f
            buf[i] = exc * win * amp
        }
    }

    fun process() {
        var l = 0f
        var r = 0f
        for (v in 0..2) {
            val len = lens[v]
            val p = pos[v]
            val pNext = if (p + 1 >= len) 0 else p + 1
            val buf = lines[v]
            val s = 0.5f * (buf[p] + buf[pNext])
            val filt = (lp[v] * 0.25f + s * 0.75f) * 0.9982f
            lp[v] = filt
            buf[p] = filt
            pos[v] = pNext
            val pv = pan[v]
            l += filt * (1f - pv)
            r += filt * pv
        }
        outL = l
        outR = r
    }

    fun reset() {
        for (v in 0..2) {
            lines[v].fill(0f)
            pos[v] = 0
            lp[v] = 0f
        }
    }
}

/** Tibetische Klangschalen-Moden (12 s Ausklang, Zero-Alloc). */
class SingingBowlModal(private val sr: Double) {
    private val ratios = doubleArrayOf(1.0, 2.0, 2.756, 4.0)
    private val gains = floatArrayOf(0.62f, 0.24f, 0.10f, 0.04f)
    private val decays = doubleArrayOf(0.18, 0.28, 0.42, 0.65)
    private val phasesL = DoubleArray(4)
    private val phasesR = DoubleArray(4)
    private var baseHz = 213.0
    private var ageSec = 14.0
    private var active = false
    private var amp = 0f
    var outL = 0f
        private set
    var outR = 0f
        private set

    fun strike(hz: Double, amplitude: Float) {
        baseHz = hz.coerceIn(80.0, 1200.0)
        ageSec = 0.0
        active = true
        amp = amplitude
    }

    fun process() {
        if (!active || ageSec > 14.0) {
            outL = 0f
            outR = 0f
            return
        }
        val invSr = 1.0 / sr
        val atk = min(ageSec / 0.085, 1.0).toFloat()
        var l = 0f
        var r = 0f
        for (m in 0..3) {
            val f = baseHz * ratios[m]
            val det = 0.14 + m * 0.05
            phasesL[m] += DivineSpheresV6Constants.TWO_PI * (f - det) * invSr
            phasesR[m] += DivineSpheresV6Constants.TWO_PI * (f + det) * invSr
            if (phasesL[m] >= DivineSpheresV6Constants.TWO_PI) phasesL[m] -= DivineSpheresV6Constants.TWO_PI
            if (phasesR[m] >= DivineSpheresV6Constants.TWO_PI) phasesR[m] -= DivineSpheresV6Constants.TWO_PI
            val env = exp(-ageSec * decays[m]).toFloat()
            l += sin(phasesL[m]).toFloat() * gains[m] * env
            r += sin(phasesR[m]).toFloat() * gains[m] * env
        }
        ageSec += invSr
        outL = l * atk * amp
        outR = r * atk * amp
    }

    fun reset() {
        phasesL.fill(0.0)
        phasesR.fill(0.0)
        ageSec = 14.0
        active = false
        outL = 0f
        outR = 0f
    }
}

private class SphereVoiceV6(private val srInt: Int, initSphere: DivineSphereV6, seed: Long) {
    private val sr = srInt.toDouble()
    private val srf = srInt.toFloat()
    private val invSr = 1.0 / sr
    var sphere: DivineSphereV6 = initSphere
        private set

    private val phasesL = DoubleArray(8)
    private val phasesR = DoubleArray(8)
    private val lfo = doubleArrayOf(0.0, 1.5707963, 3.1415926, 0.7853982)
    private var brownL = 0f
    private var brownR = 0f
    private val lpL = BiquadFilterV6()
    private val lpR = BiquadFilterV6()
    private val bpL = BiquadFilterV6()
    private val bpR = BiquadFilterV6()
    private val formants = SacredFormantBank(srf)
    private val fdn = CathedralShimmerFdn(srInt)
    private val pluck = CelestialPluck(srf)
    private val bowl = SingingBowlModal(sr)
    private val rng = FastRngV6(seed)
    private var eventTimer = 0.0
    private var stepIdx = 0
    private var filterTick = 0

    // Pre-allocated scratch arrays (zero allocation in audio loop)
    private val pentaNotes = floatArrayOf(528f, 594f, 660f, 792f, 880f)
    private val harpNotes = floatArrayOf(319.5f, 359.4375f, 399.375f, 479.25f, 532.5f, 639f)
    private val bowlFreqs = doubleArrayOf(213.0, 426.0, 284.0)
    private val auroraNotes = floatArrayOf(1056f, 1188f, 1320f, 1584f, 792f)
    private val forestNotes = floatArrayOf(256f, 288f, 320f, 384f, 426.67f, 512f)
    private val grottoNotes = floatArrayOf(639f, 798.75f, 958.5f, 1278f, 479.25f)
    private val grottoBowls = doubleArrayOf(159.75, 239.625, 319.5)
    private val lotusNotes = floatArrayOf(417f, 469.125f, 521.25f, 625.5f, 703.69f)
    private val lotusBowls = doubleArrayOf(208.5, 156.375, 312.75)
    private val rainNotes = floatArrayOf(741f, 833.625f, 926.25f, 1111.5f, 1482f)
    private val elysiumArp = floatArrayOf(264f, 330f, 396f, 528f, 660f, 792f)

    private var oscOutL = 0f
    private var oscOutR = 0f
    var outL = 0f
        private set
    var outR = 0f
        private set

    init {
        configureFor(initSphere)
    }

    fun configureFor(target: DivineSphereV6) {
        sphere = target
        phasesL.fill(0.0)
        phasesR.fill(0.0)
        lfo[0] = 0.0; lfo[1] = 1.5707963; lfo[2] = 3.1415926; lfo[3] = 0.7853982
        brownL = 0f
        brownR = 0f
        eventTimer = 0.0
        stepIdx = 0
        filterTick = 0
        formants.reset()
        fdn.reset()
        pluck.reset()
        bowl.reset()
        lpL.reset()
        lpR.reset()
        bpL.reset()
        bpR.reset()

        when (target) {
            DivineSphereV6.EISERNER_THRON_174 -> {
                lpL.setLowpass(srf, 700f, 0.72f)
                lpR.setLowpass(srf, 700f, 0.72f)
            }
            DivineSphereV6.DIAMANT_BASTION_174 -> {
                lpL.setLowpass(srf, 145f, 0.707f)
                lpR.setLowpass(srf, 145f, 0.707f)
            }
            DivineSphereV6.KOENIGSNACHT_DELTA_136 -> {
                lpL.setLowpass(srf, 440f, 0.707f)
                lpR.setLowpass(srf, 440f, 0.707f)
            }
            DivineSphereV6.DIAMANT_LOGOS_741 -> {
                bpL.setBandpass(srf, 480f, 1.5f)
                bpR.setBandpass(srf, 495f, 1.5f)
            }
            DivineSphereV6.MONOLITH_GLOCKEN_852 -> bowl.strike(213.0, 0.42f)
            DivineSphereV6.GENESIS_HARFE_639 -> pluck.trigger(319.5f, 0.40f, 0.42f)
            DivineSphereV6.FUELLE_TEMPEL_528 -> pluck.trigger(528f, 0.32f, 0.55f)
            DivineSphereV6.SCHWERT_DER_KLARHEIT_528 -> pluck.trigger(1056f, 0.24f, 0.50f)
            DivineSphereV6.AURORA_BOREALIS_528 -> {
                bpL.setBandpass(srf, 720f, 1.3f)
                bpR.setBandpass(srf, 750f, 1.3f)
                pluck.trigger(1056f, 0.24f, 0.38f)
            }
            DivineSphereV6.ATLANTIS_TIEFSEE_174 -> {
                lpL.setLowpass(srf, 240f, 0.72f)
                lpR.setLowpass(srf, 240f, 0.72f)
            }
            DivineSphereV6.MOOSWALD_DAEMMERUNG_256 -> {
                bpL.setBandpass(srf, 680f, 1.2f)
                bpR.setBandpass(srf, 720f, 1.2f)
                pluck.trigger(320f, 0.28f, 0.44f)
            }
            DivineSphereV6.KRISTALL_GROTTE_639 -> {
                bowl.strike(159.75, 0.36f)
                pluck.trigger(639f, 0.26f, 0.58f)
            }
            DivineSphereV6.LOTUS_TEICH_417 -> {
                bowl.strike(208.5, 0.34f)
                pluck.trigger(417f, 0.28f, 0.40f)
            }
            DivineSphereV6.VULKAN_HERZ_174 -> {
                lpL.setLowpass(srf, 210f, 0.707f)
                lpR.setLowpass(srf, 210f, 0.707f)
            }
            DivineSphereV6.AETHER_REGEN_741 -> {
                bpL.setBandpass(srf, 1650f, 0.9f)
                bpR.setBandpass(srf, 1780f, 0.9f)
                pluck.trigger(741f, 0.22f, 0.35f)
            }
            DivineSphereV6.ELYSIUM_HORIZONT_528 -> {
                pluck.trigger(528f, 0.30f, 0.50f)
            }
            else -> {
                lpL.setLowpass(srf, 2400f, 0.707f)
                lpR.setLowpass(srf, 2400f, 0.707f)
            }
        }
    }

    private fun oscStereo(idx: Int, freqHz: Double, detuneHz: Double) {
        val fl = max(freqHz - detuneHz, 12.0)
        val fr = max(freqHz + detuneHz, 12.0)
        var pl = phasesL[idx] + DivineSpheresV6Constants.TWO_PI * fl * invSr
        var pr = phasesR[idx] + DivineSpheresV6Constants.TWO_PI * fr * invSr
        if (pl >= DivineSpheresV6Constants.TWO_PI) pl -= DivineSpheresV6Constants.TWO_PI
        if (pr >= DivineSpheresV6Constants.TWO_PI) pr -= DivineSpheresV6Constants.TWO_PI
        phasesL[idx] = pl
        phasesR[idx] = pr
        oscOutL = sin(pl).toFloat()
        oscOutR = sin(pr).toFloat()
    }

    private fun advLfo(idx: Int, hz: Double): Float {
        var p = lfo[idx] + DivineSpheresV6Constants.TWO_PI * hz * invSr
        if (p >= DivineSpheresV6Constants.TWO_PI) p -= DivineSpheresV6Constants.TWO_PI
        lfo[idx] = p
        return sin(p).toFloat()
    }

    private fun nextBrown() {
        brownL = (brownL * 0.992f + rng.nextBipolar() * 0.055f).coerceIn(-1f, 1f)
        brownR = (brownR * 0.992f + rng.nextBipolar() * 0.055f).coerceIn(-1f, 1f)
    }

    private var stackL = 0f
    private var stackR = 0f

    private fun stack2(f0: Double, a0: Float, f1: Double, a1: Float, det: Double) {
        oscStereo(0, f0, det); var l = oscOutL * a0; var r = oscOutR * a0
        oscStereo(1, f1, det * 1.16); l += oscOutL * a1; r += oscOutR * a1
        stackL = l; stackR = r
    }

    private fun stack3(f0: Double, a0: Float, f1: Double, a1: Float, f2: Double, a2: Float, det: Double) {
        stack2(f0, a0, f1, a1, det)
        oscStereo(2, f2, det * 1.32); stackL += oscOutL * a2; stackR += oscOutR * a2
    }

    private fun stack4(
        f0: Double, a0: Float, f1: Double, a1: Float,
        f2: Double, a2: Float, f3: Double, a3: Float, det: Double
    ) {
        stack3(f0, a0, f1, a1, f2, a2, det)
        oscStereo(3, f3, det * 1.48); stackL += oscOutL * a3; stackR += oscOutR * a3
    }

    private fun stack5(
        f0: Double, a0: Float, f1: Double, a1: Float, f2: Double, a2: Float,
        f3: Double, a3: Float, f4: Double, a4: Float, det: Double
    ) {
        stack4(f0, a0, f1, a1, f2, a2, f3, a3, det)
        oscStereo(4, f4, det * 1.64); stackL += oscOutL * a4; stackR += oscOutR * a4
    }

    private fun stack6(
        f0: Double, a0: Float, f1: Double, a1: Float, f2: Double, a2: Float,
        f3: Double, a3: Float, f4: Double, a4: Float, f5: Double, a5: Float, det: Double
    ) {
        stack5(f0, a0, f1, a1, f2, a2, f3, a3, f4, a4, det)
        oscStereo(5, f5, det * 1.80); stackL += oscOutL * a5; stackR += oscOutR * a5
    }

    fun tick() {
        eventTimer += invSr
        filterTick++

        when (sphere) {
            // === SÄULE I ===
            DivineSphereV6.ASTRAL_SCHACHBRETT_432 -> {
                val b = 0.85f + 0.15f * advLfo(0, 0.024)
                stack5(54.0, 0.18f, 108.0, 0.28f, 216.0, 0.30f, 432.0, 0.20f, 648.0, 0.10f, 0.16)
                fdn.process(stackL * 0.55f, stackR * 0.55f, 0.78f, 0.24f, 0.18f)
                outL = (stackL * 0.55f + fdn.outL * 0.52f) * b
                outR = (stackR * 0.55f + fdn.outR * 0.52f) * b
            }
            DivineSphereV6.OMNISCIENCE_HALO_741 -> {
                val haloB = 0.82f + 0.18f * advLfo(0, 0.031)
                oscStereo(0, 92.625, 0.11); var dl = oscOutL * 0.38f; var dr = oscOutR * 0.38f
                oscStereo(1, 185.25, 0.14); dl += oscOutL * 0.14f; dr += oscOutR * 0.14f
                oscStereo(2, 741.0, 0.22); dl += oscOutL * 0.22f * haloB; dr += oscOutR * 0.22f * haloB
                oscStereo(3, 1111.5, 0.26); dl += oscOutL * 0.06f; dr += oscOutR * 0.06f
                fdn.process(dl * 0.45f, dr * 0.45f, 0.74f, 0.26f, 0.14f)
                outL = dl * 0.62f + fdn.outL * 0.42f
                outR = dr * 0.62f + fdn.outR * 0.42f
            }
            DivineSphereV6.DIAMANT_LOGOS_741 -> {
                val breath = 0.5f + 0.5f * advLfo(0, 0.02)
                if ((filterTick and 63) == 0) {
                    val cf = 360f + breath * 540f
                    bpL.setBandpass(srf, cf, 1.45f)
                    bpR.setBandpass(srf, cf * 1.03f, 1.45f)
                }
                stack4(92.625, 0.18f, 185.25, 0.32f, 370.5, 0.28f, 741.0, 0.22f, 0.18)
                val fl = bpL.process(stackL)
                val fr = bpR.process(stackR)
                fdn.process(fl * 0.6f, fr * 0.6f, 0.72f, 0.30f, 0.10f)
                outL = stackL * 0.40f + fl * 0.35f + fdn.outL * 0.40f
                outR = stackR * 0.40f + fr * 0.35f + fdn.outR * 0.40f
            }
            DivineSphereV6.AKASHA_ARCHIV_528 -> {
                val swell = 0.52f + 0.48f * advLfo(0, 1.0 / 6.0)
                stack5(132.0, 0.24f, 264.0, 0.32f, 528.0, 0.26f, 792.0, 0.11f * swell, 1056.0, 0.07f * swell, 0.15)
                fdn.process(stackL * 0.55f, stackR * 0.55f, 0.80f, 0.22f, 0.20f)
                outL = stackL * 0.52f + fdn.outL * 0.54f
                outR = stackR * 0.52f + fdn.outR * 0.54f
            }
            DivineSphereV6.PARADOX_AETHER_417 -> {
                stack3(104.25, 0.26f, 208.5, 0.30f, 417.0, 0.18f, 0.17)
                val baseL = stackL
                val baseR = stackR
                val drift = (eventTimer / 36.0) % 1.0
                var shL = 0f
                var shR = 0f
                for (k in 0..3) {
                    val u = (drift + k * 0.25) % 1.0
                    val w = sin(PI * u)
                    val amp = (w * w).toFloat() * 0.13f
                    val f = 104.25 * 2.0.pow(u * 3.0)
                    oscStereo(3 + k, f, 0.14)
                    shL += oscOutL * amp
                    shR += oscOutR * amp
                }
                fdn.process((baseL + shL) * 0.5f, (baseR + shR) * 0.5f, 0.82f, 0.25f, 0.16f)
                outL = (baseL + shL) * 0.48f + fdn.outL * 0.56f
                outR = (baseR + shR) * 0.48f + fdn.outR * 0.56f
            }
            DivineSphereV6.ORAKEL_STERN_852 -> {
                val morph = 0.5f + 0.5f * advLfo(0, 0.025)
                stack4(106.5, 0.26f, 213.0, 0.30f, 426.0, 0.24f, 852.0, 0.16f, 0.19)
                formants.process(stackL, stackR, morph)
                fdn.process(formants.outL * 0.48f, formants.outR * 0.48f, 0.78f, 0.24f, 0.22f)
                outL = stackL * 0.36f + formants.outL * 0.34f + fdn.outL * 0.44f
                outR = stackR * 0.36f + formants.outR * 0.34f + fdn.outR * 0.44f
            }

            // === SÄULE II ===
            DivineSphereV6.EISERNER_THRON_174 -> {
                val b = 0.88f + 0.12f * advLfo(0, 0.019)
                stack5(43.5, 0.22f, 87.0, 0.34f, 174.0, 0.32f, 261.0, 0.18f, 348.0, 0.10f, 0.15)
                val fl = lpL.process(stackL)
                val fr = lpR.process(stackR)
                fdn.process(fl * 0.45f, fr * 0.45f, 0.72f, 0.18f, 0.04f)
                outL = (fl * 0.66f + fdn.outL * 0.42f) * b
                outR = (fr * 0.66f + fdn.outR * 0.42f) * b
            }
            DivineSphereV6.DIAMANT_BASTION_174 -> {
                stack4(87.0, 0.30f, 174.0, 0.32f, 217.5, 0.20f, 348.0, 0.10f, 0.16)
                nextBrown()
                val subNl = lpL.process(brownL) * 0.28f
                val subNr = lpR.process(brownR) * 0.28f
                fdn.process(stackL * 0.45f, stackR * 0.45f, 0.70f, 0.20f, 0.06f)
                outL = stackL * 0.56f + subNl + fdn.outL * 0.38f
                outR = stackR * 0.56f + subNr + fdn.outR * 0.38f
            }
            DivineSphereV6.NULLPUNKT_STILLE_963 -> {
                val veil = 0.72f + 0.28f * advLfo(0, 0.016)
                oscStereo(0, 60.1875, 0.10); var dl = oscOutL * 0.42f; var dr = oscOutR * 0.42f
                oscStereo(1, 120.375, 0.12); dl += oscOutL * 0.20f; dr += oscOutR * 0.20f
                oscStereo(2, 963.0, 0.21); dl += oscOutL * 0.15f * veil; dr += oscOutR * 0.15f * veil
                fdn.process(dl * 0.42f, dr * 0.42f, 0.80f, 0.24f, 0.16f)
                outL = dl * 0.56f + fdn.outL * 0.46f
                outR = dr * 0.56f + fdn.outR * 0.46f
            }
            DivineSphereV6.MAJESTAET_FEUER_396 -> {
                val wow = 1.0 + 0.0022 * advLfo(0, 0.22).toDouble()
                stack4(99.0 * wow, 0.26f, 198.0 * wow, 0.34f, 297.0 * wow, 0.18f, 396.0 * wow, 0.20f, 0.18)
                val satL = tanh((stackL * 1.35f).toDouble()).toFloat() * 0.78f
                val satR = tanh((stackR * 1.35f).toDouble()).toFloat() * 0.78f
                fdn.process(satL * 0.48f, satR * 0.48f, 0.74f, 0.22f, 0.08f)
                outL = satL * 0.58f + fdn.outL * 0.44f
                outR = satR * 0.58f + fdn.outR * 0.44f
            }
            DivineSphereV6.KRONE_DER_EINSAMKEIT_136 -> {
                val breath = 0.76f + 0.24f * advLfo(0, 0.018)
                stack4(68.05, 0.30f, 136.1, 0.36f, 204.15, 0.20f, 272.2, 0.14f, 0.14)
                fdn.process(stackL * 0.50f, stackR * 0.50f, 0.80f, 0.20f, 0.10f)
                outL = (stackL * 0.56f + fdn.outL * 0.48f) * breath
                outR = (stackR * 0.56f + fdn.outR * 0.48f) * breath
            }
            DivineSphereV6.SCHWERT_DER_KLARHEIT_528 -> {
                if (eventTimer >= 6.5) {
                    eventTimer = 0.0
                    pluck.trigger(1056f, 0.26f, 0.32f + rng.nextUnipolar() * 0.36f)
                }
                stack3(132.0, 0.18f, 264.0, 0.38f, 528.0, 0.30f, 0.13)
                pluck.process()
                fdn.process((stackL + pluck.outL) * 0.5f, (stackR + pluck.outR) * 0.5f, 0.76f, 0.26f, 0.14f)
                outL = stackL * 0.54f + pluck.outL * 0.48f + fdn.outL * 0.44f
                outR = stackR * 0.54f + pluck.outR * 0.48f + fdn.outR * 0.44f
            }

            // === SÄULE III ===
            DivineSphereV6.IMPERIAL_SAMT_174 -> {
                val b = 0.86f + 0.14f * advLfo(0, 0.022)
                stack5(87.0, 0.24f, 174.0, 0.30f, 217.5, 0.18f, 261.0, 0.18f, 391.5, 0.10f, 0.26)
                fdn.process(stackL * 0.52f, stackR * 0.52f, 0.78f, 0.22f, 0.12f)
                outL = (stackL * 0.56f + fdn.outL * 0.48f) * b
                outR = (stackR * 0.56f + fdn.outR * 0.48f) * b
            }
            DivineSphereV6.GOLDENER_CHOR_528 -> {
                val morph = 1.0f + advLfo(0, 0.021)
                stack6(132.0, 0.18f, 264.0, 0.24f, 264.20, 0.20f, 528.0, 0.22f, 528.20, 0.16f, 792.0, 0.08f, 0.20)
                formants.process(stackL, stackR, morph)
                fdn.process(formants.outL * 0.55f, formants.outR * 0.55f, 0.80f, 0.24f, 0.18f)
                outL = stackL * 0.30f + formants.outL * 0.42f + fdn.outL * 0.46f
                outR = stackR * 0.30f + formants.outR * 0.42f + fdn.outR * 0.46f
            }
            DivineSphereV6.SEELEN_SPIEGEL_852 -> {
                val brL = 0.78f + 0.22f * advLfo(0, 0.028)
                val brR = 0.78f + 0.22f * advLfo(1, 0.028)
                stack4(106.5, 0.20f, 213.0, 0.32f, 426.0, 0.28f, 852.0, 0.18f, 0.17)
                fdn.process(stackL * brL * 0.5f, stackR * brR * 0.5f, 0.76f, 0.26f, 0.15f)
                outL = stackL * brL * 0.54f + fdn.outL * 0.46f
                outR = stackR * brR * 0.54f + fdn.outR * 0.46f
            }
            DivineSphereV6.VENUS_DIPLOMATIE_639 -> {
                val pan = 0.5f + 0.32f * advLfo(0, 0.06)
                val gl = sqrt(1f - pan)
                val gr = sqrt(pan)
                stack4(159.75, 0.26f, 319.5, 0.32f, 479.25, 0.18f, 639.0, 0.20f, 0.16)
                fdn.process(stackL * gl * 0.52f, stackR * gr * 0.52f, 0.78f, 0.24f, 0.14f)
                outL = stackL * gl * 0.62f + fdn.outL * 0.46f
                outR = stackR * gr * 0.62f + fdn.outR * 0.46f
            }
            DivineSphereV6.SZEPTER_MACHT_396 -> {
                stack4(99.0, 0.24f, 198.0, 0.38f, 297.0, 0.24f, 396.0, 0.14f, 0.13)
                val sl = tanh((stackL * 1.18f).toDouble()).toFloat() * 0.85f
                val srVal = tanh((stackR * 1.18f).toDouble()).toFloat() * 0.85f
                fdn.process(sl * 0.44f, srVal * 0.44f, 0.72f, 0.20f, 0.06f)
                outL = sl * 0.62f + fdn.outL * 0.40f
                outR = srVal * 0.62f + fdn.outR * 0.40f
            }
            DivineSphereV6.AURA_SOLARIS_528 -> {
                val glow = 0.84f + 0.16f * advLfo(0, 0.025)
                stack4(132.0, 0.24f, 264.0, 0.32f, 528.0, 0.26f, 792.0, 0.14f, 0.19)
                fdn.process(stackL * 0.56f, stackR * 0.56f, 0.82f, 0.26f, 0.26f)
                outL = (stackL * 0.50f + fdn.outL * 0.56f) * glow
                outR = (stackR * 0.50f + fdn.outR * 0.56f) * glow
            }

            // === SÄULE IV ===
            DivineSphereV6.GOETTLICHE_BERUFUNG_963 -> {
                stack4(120.375, 0.26f, 240.75, 0.32f, 481.5, 0.24f, 963.0, 0.16f, 0.18)
                fdn.process(stackL * 0.56f, stackR * 0.56f, 0.83f, 0.26f, 0.28f)
                outL = stackL * 0.48f + fdn.outL * 0.58f
                outR = stackR * 0.48f + fdn.outR * 0.58f
            }
            DivineSphereV6.SCHOEPFER_LICHT_528 -> {
                val bloom = 0.55f + 0.45f * advLfo(0, 0.02)
                stack5(132.0, 0.18f, 264.0, 0.28f, 330.0, 0.22f * bloom, 396.0, 0.20f * bloom, 528.0, 0.18f, 0.17)
                fdn.process(stackL * 0.54f, stackR * 0.54f, 0.80f, 0.24f, 0.20f)
                outL = stackL * 0.52f + fdn.outL * 0.52f
                outR = stackR * 0.52f + fdn.outR * 0.52f
            }
            DivineSphereV6.MATERIE_VERDICHTUNG_417 -> {
                oscStereo(0, 104.25, 0.11); val ml = oscOutL; val mr = oscOutR
                oscStereo(1, 104.25, 0.14); val s0l = oscOutL; val s0r = oscOutR
                phasesL[2] += DivineSpheresV6Constants.TWO_PI * (208.5 - 0.15) * invSr
                phasesR[2] += DivineSpheresV6Constants.TWO_PI * (208.5 + 0.15) * invSr
                if (phasesL[2] >= DivineSpheresV6Constants.TWO_PI) phasesL[2] -= DivineSpheresV6Constants.TWO_PI
                if (phasesR[2] >= DivineSpheresV6Constants.TWO_PI) phasesR[2] -= DivineSpheresV6Constants.TWO_PI
                val fmL = sin(phasesL[2] + ml * 0.18).toFloat()
                val fmR = sin(phasesR[2] + mr * 0.18).toFloat()
                oscStereo(3, 417.0, 0.19)
                val dl = s0l * 0.26f + fmL * 0.44f + oscOutL * 0.16f
                val dr = s0r * 0.26f + fmR * 0.44f + oscOutR * 0.16f
                fdn.process(dl * 0.50f, dr * 0.50f, 0.76f, 0.22f, 0.12f)
                outL = dl * 0.56f + fdn.outL * 0.46f
                outR = dr * 0.56f + fdn.outR * 0.46f
            }
            DivineSphereV6.PHI_SYNCHRONIZITAET_414 -> {
                val flow = 0.84f + 0.16f * advLfo(0, 0.026)
                val phi = DivineSpheresV6Constants.PHI
                stack4(128.0, 0.24f, 256.0, 0.30f, 256.0 * phi, 0.24f, 256.0 * phi * phi, 0.14f, 0.18)
                fdn.process(stackL * 0.54f, stackR * 0.54f, 0.81f, 0.25f, 0.20f)
                outL = (stackL * 0.50f + fdn.outL * 0.54f) * flow
                outR = (stackR * 0.50f + fdn.outR * 0.54f) * flow
            }
            DivineSphereV6.FUELLE_TEMPEL_528 -> {
                if (eventTimer >= 3.4) {
                    eventTimer = 0.0
                    val note = pentaNotes[stepIdx % pentaNotes.size]
                    stepIdx++
                    pluck.trigger(note, 0.30f, 0.26f + rng.nextUnipolar() * 0.48f)
                }
                stack3(132.0, 0.22f, 264.0, 0.34f, 528.0, 0.24f, 0.16)
                pluck.process()
                fdn.process((stackL + pluck.outL * 0.8f) * 0.5f, (stackR + pluck.outR * 0.8f) * 0.5f, 0.84f, 0.25f, 0.20f)
                outL = stackL * 0.46f + pluck.outL * 0.42f + fdn.outL * 0.54f
                outR = stackR * 0.46f + pluck.outR * 0.42f + fdn.outR * 0.54f
            }
            DivineSphereV6.GENESIS_HARFE_639 -> {
                if (eventTimer >= 2.2) {
                    eventTimer = 0.0
                    val idx = (stepIdx * 2 + (stepIdx / 3)) % harpNotes.size
                    stepIdx++
                    pluck.trigger(harpNotes[idx], 0.38f, 0.22f + rng.nextUnipolar() * 0.56f)
                }
                stack2(159.75, 0.24f, 319.5, 0.28f, 0.15)
                pluck.process()
                fdn.process((stackL + pluck.outL) * 0.52f, (stackR + pluck.outR) * 0.52f, 0.83f, 0.26f, 0.22f)
                outL = stackL * 0.40f + pluck.outL * 0.52f + fdn.outL * 0.54f
                outR = stackR * 0.40f + pluck.outR * 0.52f + fdn.outR * 0.54f
            }

            // === SÄULE V ===
            DivineSphereV6.ZELL_NEKTAR_285 -> {
                val morph = 0.5f + 0.5f * advLfo(0, 0.022)
                stack4(71.25, 0.26f, 142.5, 0.34f, 285.0, 0.26f, 427.5, 0.12f, 0.15)
                formants.process(stackL, stackR, morph)
                fdn.process(formants.outL * 0.50f, formants.outR * 0.50f, 0.78f, 0.22f, 0.14f)
                outL = stackL * 0.42f + formants.outL * 0.36f + fdn.outL * 0.44f
                outR = stackR * 0.42f + formants.outR * 0.36f + fdn.outR * 0.44f
            }
            DivineSphereV6.URKRAFT_VITAL_174 -> {
                val pulse = 0.80f + 0.20f * advLfo(0, 0.04)
                stack4(87.0, 0.32f, 174.0, 0.36f, 261.0, 0.20f, 348.0, 0.10f, 0.17)
                fdn.process(stackL * 0.46f, stackR * 0.46f, 0.72f, 0.20f, 0.06f)
                outL = (stackL * 0.62f + fdn.outL * 0.40f) * pulse
                outR = (stackR * 0.62f + fdn.outR * 0.40f) * pulse
            }
            DivineSphereV6.KOENIGSNACHT_DELTA_136 -> {
                val b = 0.86f + 0.14f * advLfo(0, 0.015)
                stack3(68.05, 0.38f, 136.1, 0.42f, 204.15, 0.14f, 0.12)
                val fl = lpL.process(stackL)
                val fr = lpR.process(stackR)
                fdn.process(fl * 0.46f, fr * 0.46f, 0.78f, 0.16f, 0.0f)
                outL = (fl * 0.62f + fdn.outL * 0.44f) * b
                outR = (fr * 0.62f + fdn.outR * 0.44f) * b
            }
            DivineSphereV6.GAIA_VAGUS_125 -> {
                val surf = 0.35f + 0.65f * (0.5f + 0.5f * advLfo(0, 0.095))
                stack3(62.64, 0.30f, 125.28, 0.34f, 250.56, 0.18f, 0.14)
                nextBrown()
                val sl = lpL.process(brownL) * 0.22f * surf
                val srVal = lpR.process(brownR) * 0.22f * surf
                fdn.process((stackL + sl) * 0.48f, (stackR + srVal) * 0.48f, 0.76f, 0.20f, 0.08f)
                outL = stackL * 0.54f + sl + fdn.outL * 0.44f
                outR = stackR * 0.54f + srVal + fdn.outR * 0.44f
            }
            DivineSphereV6.PULSAR_REGENERATION_285 -> {
                val swell = 0.55f + 0.45f * advLfo(0, 0.125)
                stack4(142.5, 0.28f, 285.0, 0.34f, 427.5, 0.22f * swell, 570.0, 0.12f * swell, 0.16)
                fdn.process(stackL * 0.52f, stackR * 0.52f, 0.80f, 0.24f, 0.16f)
                outL = stackL * 0.52f + fdn.outL * 0.50f
                outR = stackR * 0.52f + fdn.outR * 0.50f
            }
            DivineSphereV6.EWIGE_JUGEND_528 -> {
                val sheen = 0.72f + 0.28f * advLfo(0, 0.03)
                stack5(132.0, 0.20f, 264.0, 0.34f, 528.0, 0.28f, 1056.0, 0.09f * sheen, 2112.0, 0.04f * sheen, 0.16)
                fdn.process(stackL * 0.52f, stackR * 0.52f, 0.78f, 0.30f, 0.22f)
                outL = stackL * 0.54f + fdn.outL * 0.48f
                outR = stackR * 0.54f + fdn.outR * 0.48f
            }

            // === SÄULE VI ===
            DivineSphereV6.KRONEN_SINGULARITAET_963 -> {
                stack4(120.375, 0.24f, 240.75, 0.30f, 481.5, 0.24f, 963.0, 0.18f, 0.20)
                fdn.process(stackL * 0.55f, stackR * 0.55f, 0.86f, 0.25f, 0.30f)
                outL = stackL * 0.44f + fdn.outL * 0.60f
                outR = stackR * 0.44f + fdn.outR * 0.60f
            }
            DivineSphereV6.HERMETISCHE_LEERE_963 -> {
                val aether = 0.70f + 0.30f * advLfo(0, 0.014)
                oscStereo(0, 60.1875, 0.10); var dl = oscOutL * 0.44f; var dr = oscOutR * 0.44f
                oscStereo(1, 240.75, 0.12); dl += oscOutL * 0.14f; dr += oscOutR * 0.14f
                oscStereo(2, 963.0, 0.18); dl += oscOutL * 0.12f * aether; dr += oscOutR * 0.12f * aether
                fdn.process(dl * 0.44f, dr * 0.44f, 0.84f, 0.22f, 0.18f)
                outL = dl * 0.52f + fdn.outL * 0.50f
                outR = dr * 0.52f + fdn.outR * 0.50f
            }
            DivineSphereV6.KUNDALINI_STROM_963 -> {
                val rise = 0.5f + 0.5f * advLfo(0, 0.024)
                stack4(
                    136.1, 0.32f * (1f - 0.35f * rise),
                    272.2, 0.28f,
                    481.5, 0.22f * (0.45f + 0.55f * rise),
                    963.0, 0.16f * (0.25f + 0.75f * rise),
                    0.18
                )
                fdn.process(stackL * 0.55f, stackR * 0.55f, 0.83f, 0.25f, 0.24f)
                outL = stackL * 0.48f + fdn.outL * 0.56f
                outR = stackR * 0.48f + fdn.outR * 0.56f
            }
            DivineSphereV6.MONOLITH_GLOCKEN_852 -> {
                if (eventTimer >= 9.2) {
                    eventTimer = 0.0
                    bowl.strike(bowlFreqs[stepIdx % bowlFreqs.size], 0.42f)
                    stepIdx++
                }
                stack2(106.5, 0.24f, 213.0, 0.20f, 0.13)
                bowl.process()
                fdn.process((stackL + bowl.outL) * 0.5f, (stackR + bowl.outR) * 0.5f, 0.82f, 0.23f, 0.14f)
                outL = stackL * 0.42f + bowl.outL * 0.56f + fdn.outL * 0.48f
                outR = stackR * 0.42f + bowl.outR * 0.56f + fdn.outR * 0.48f
            }
            DivineSphereV6.ASTRAL_TEMPEL_852 -> {
                val mistL = 0.82f + 0.18f * advLfo(0, 0.017)
                val mistR = 0.82f + 0.18f * advLfo(1, 0.019)
                stack4(106.5, 0.24f, 213.0, 0.30f, 426.0, 0.24f, 852.0, 0.16f, 0.11)
                fdn.process(stackL * mistL * 0.52f, stackR * mistR * 0.52f, 0.85f, 0.24f, 0.20f)
                outL = stackL * mistL * 0.46f + fdn.outL * 0.58f
                outR = stackR * mistR * 0.46f + fdn.outR * 0.58f
            }
            DivineSphereV6.EWIGE_ACHSE_136 -> {
                val axis = 0.86f + 0.14f * advLfo(0, 0.012)
                stack4(34.025, 0.20f, 68.05, 0.36f, 136.1, 0.34f, 204.15, 0.12f, 0.11)
                fdn.process(stackL * 0.48f, stackR * 0.48f, 0.82f, 0.18f, 0.06f)
                outL = (stackL * 0.56f + fdn.outL * 0.48f) * axis
                outR = (stackR * 0.56f + fdn.outR * 0.48f) * axis
            }
            DivineSphereV6.SCHOPFER_KANAL_741 -> {
                val breath = 0.5f + 0.5f * advLfo(0, 0.02)
                if ((filterTick and 63) == 0) {
                    val cf = 360f + breath * 540f
                    bpL.setBandpass(srf, cf, 1.45f)
                    bpR.setBandpass(srf, cf * 1.03f, 1.45f)
                }
                stack5(185.25, 0.18f, 370.5, 0.28f, 741.0, 0.30f, 0.0, 0.0f, 0.0, 0.0f, 0.16)
                fdn.process(stackL * 0.55f, stackR * 0.55f, 0.78f, 0.24f, 0.18f)
                outL = (stackL * 0.55f + fdn.outL * 0.52f) * breath
                outR = (stackR * 0.55f + fdn.outR * 0.52f) * breath
            }
            DivineSphereV6.FULLE_RESONANZ_528 -> {
                val swell = 0.6f + 0.4f * advLfo(0, 0.167)
                stack5(132.0, 0.20f * swell, 264.0, 0.30f * swell, 528.0, 0.35f * swell, 0.0, 0.0f, 0.0, 0.0f, 0.14)
                fdn.process(stackL * 0.50f, stackR * 0.50f, 0.80f, 0.22f, 0.12f)
                outL = stackL * 0.60f + fdn.outL * 0.45f
                outR = stackR * 0.60f + fdn.outR * 0.45f
            }
            DivineSphereV6.HEMISPHAEREN_KLANG_432 -> {
                val b = 0.85f + 0.15f * advLfo(0, 0.024)
                stack5(54.0, 0.18f, 108.0, 0.28f, 216.0, 0.30f, 432.0, 0.20f, 648.0, 0.10f, 0.16)
                fdn.process(stackL * 0.55f, stackR * 0.55f, 0.78f, 0.24f, 0.18f)
                outL = (stackL * 0.55f + fdn.outL * 0.52f) * b
                outR = (stackR * 0.55f + fdn.outR * 0.52f) * b
            }
            DivineSphereV6.EREBUS_SCHATTEN_174 -> {
                val pulse = 0.7f + 0.3f * advLfo(0, 0.04)
                stack4(43.5, 0.25f, 87.0, 0.35f, 174.0, 0.30f, 261.0, 0.15f, 0.12)
                fdn.process(stackL * 0.45f, stackR * 0.45f, 0.85f, 0.15f, 0.08f)
                outL = (stackL * 0.50f + fdn.outL * 0.55f) * pulse
                outR = (stackR * 0.50f + fdn.outR * 0.55f) * pulse
            }

            // === SÄULE VII — FANTASTISCHE KLANGWELTEN (41–52) ===
            DivineSphereV6.AURORA_BOREALIS_528 -> {
                val sweep = 0.5f + 0.5f * advLfo(0, 0.019)
                val shimmerBreath = 0.78f + 0.22f * advLfo(1, 0.031)
                if ((filterTick and 63) == 0) {
                    val cf = 420f + sweep * 960f
                    bpL.setBandpass(srf, cf, 1.35f)
                    bpR.setBandpass(srf, cf * 1.06f, 1.35f)
                }
                if (eventTimer >= 3.1) {
                    eventTimer = 0.0
                    val note = auroraNotes[stepIdx % auroraNotes.size]
                    stepIdx++
                    pluck.trigger(note, 0.25f, 0.18f + rng.nextUnipolar() * 0.64f)
                }
                stack5(132.0, 0.18f, 264.0, 0.28f, 396.0, 0.22f * shimmerBreath, 528.0, 0.24f, 792.0, 0.12f * sweep, 0.19)
                nextBrown()
                val windL = bpL.process(brownL) * 0.18f * (0.55f + 0.45f * sweep)
                val windR = bpR.process(brownR) * 0.18f * (0.55f + 0.45f * sweep)
                pluck.process()
                fdn.process((stackL + windL + pluck.outL) * 0.50f, (stackR + windR + pluck.outR) * 0.50f, 0.86f, 0.24f, 0.28f)
                outL = stackL * 0.44f + windL + pluck.outL * 0.42f + fdn.outL * 0.58f
                outR = stackR * 0.44f + windR + pluck.outR * 0.42f + fdn.outR * 0.58f
            }
            DivineSphereV6.ATLANTIS_TIEFSEE_174 -> {
                val tide = 0.5f + 0.5f * advLfo(0, 0.028)
                val callEnv = 0.25f + 0.75f * (0.5f + 0.5f * advLfo(1, 0.042))
                val whaleFreq = 261.0 + 87.0 * (0.5 + 0.5 * advLfo(2, 0.041).toDouble())
                if ((filterTick and 63) == 0) {
                    val lpCut = 160f + tide * 180f
                    lpL.setLowpass(srf, lpCut, 0.72f)
                    lpR.setLowpass(srf, lpCut * 1.04f, 0.72f)
                }
                stack4(43.5, 0.24f, 87.0, 0.34f, 174.0, 0.28f, 261.0, 0.14f, 0.14)
                val baseL = stackL
                val baseR = stackR
                oscStereo(4, whaleFreq, 0.22)
                formants.process(oscOutL * 0.24f * callEnv, oscOutR * 0.24f * callEnv, tide)
                nextBrown()
                val surfL = lpL.process(brownL) * 0.32f * (0.6f + 0.4f * tide)
                val surfR = lpR.process(brownR) * 0.32f * (0.6f + 0.4f * tide)
                fdn.process((baseL + formants.outL + surfL * 0.6f) * 0.48f, (baseR + formants.outR + surfR * 0.6f) * 0.48f, 0.85f, 0.36f, 0.14f)
                outL = baseL * 0.46f + surfL + formants.outL * 0.36f + fdn.outL * 0.52f
                outR = baseR * 0.46f + surfR + formants.outR * 0.36f + fdn.outR * 0.52f
            }
            DivineSphereV6.STERNENNEBEL_LYDIAN_432 -> {
                val b1 = 0.62f + 0.38f * advLfo(0, 0.017)
                val b2 = 0.55f + 0.45f * advLfo(1, 0.0275)
                val b3 = 0.50f + 0.50f * advLfo(2, 0.044)
                // Pure Just-Intonation Lydian Maj7#11: 108, 216, 270 (5:4), 324 (3:2), 432 (2:1), 607.5 (#11)
                stack6(108.0, 0.22f, 216.0, 0.26f * b1, 270.0, 0.20f * b2, 324.0, 0.20f * b1, 432.0, 0.18f * b3, 607.5, 0.11f * b2, 0.18)
                fdn.process(stackL * 0.52f, stackR * 0.52f, 0.87f, 0.22f, 0.26f)
                outL = stackL * 0.46f + fdn.outL * 0.58f
                outR = stackR * 0.46f + fdn.outR * 0.58f
            }
            DivineSphereV6.MOOSWALD_DAEMMERUNG_256 -> {
                val breeze = 0.5f + 0.5f * advLfo(0, 0.035)
                if ((filterTick and 63) == 0) {
                    val cf = 520f + breeze * 530f
                    bpL.setBandpass(srf, cf, 1.2f)
                    bpR.setBandpass(srf, cf * 1.05f, 1.2f)
                }
                if (eventTimer >= 3.4) {
                    eventTimer = 0.0
                    val note = forestNotes[(stepIdx * 2 + (stepIdx / 4)) % forestNotes.size]
                    stepIdx++
                    pluck.trigger(note, 0.30f, 0.24f + rng.nextUnipolar() * 0.52f)
                }
                stack5(64.0, 0.20f, 128.0, 0.30f, 192.0, 0.24f, 256.0, 0.22f, 320.0, 0.12f * breeze, 0.15)
                nextBrown()
                val leavesL = bpL.process(brownL) * 0.17f * (0.5f + 0.5f * breeze)
                val leavesR = bpR.process(brownR) * 0.17f * (0.5f + 0.5f * breeze)
                pluck.process()
                fdn.process((stackL + leavesL + pluck.outL) * 0.48f, (stackR + leavesR + pluck.outR) * 0.48f, 0.82f, 0.30f, 0.14f)
                outL = stackL * 0.48f + leavesL + pluck.outL * 0.44f + fdn.outL * 0.50f
                outR = stackR * 0.48f + leavesR + pluck.outR * 0.44f + fdn.outR * 0.50f
            }
            DivineSphereV6.KRISTALL_GROTTE_639 -> {
                if (eventTimer >= 2.8) {
                    eventTimer = 0.0
                    val note = grottoNotes[stepIdx % grottoNotes.size]
                    pluck.trigger(note, 0.28f, 0.20f + rng.nextUnipolar() * 0.60f)
                    if (stepIdx % 3 == 0) {
                        bowl.strike(grottoBowls[(stepIdx / 3) % grottoBowls.size], 0.34f)
                    }
                    stepIdx++
                }
                stack4(159.75, 0.22f, 319.5, 0.26f, 479.25, 0.18f, 639.0, 0.16f, 0.16)
                pluck.process()
                bowl.process()
                val mixL = stackL * 0.44f + pluck.outL * 0.46f + bowl.outL * 0.54f
                val mixR = stackR * 0.44f + pluck.outR * 0.46f + bowl.outR * 0.54f
                fdn.process(mixL * 0.58f, mixR * 0.58f, 0.86f, 0.24f, 0.24f)
                outL = mixL * 0.54f + fdn.outL * 0.56f
                outR = mixR * 0.54f + fdn.outR * 0.56f
            }
            DivineSphereV6.SERAPHIM_KATHE_963 -> {
                val morph = 1.0f + advLfo(0, 0.016)
                val breath = 0.80f + 0.20f * advLfo(1, 0.023)
                stack6(120.375, 0.18f, 240.75, 0.24f, 300.9375, 0.20f, 361.125, 0.20f, 481.5, 0.18f, 963.0, 0.11f, 0.22)
                formants.process(stackL, stackR, morph)
                fdn.process((stackL * 0.35f + formants.outL * 0.65f) * 0.56f, (stackR * 0.35f + formants.outR * 0.65f) * 0.56f, 0.88f, 0.22f, 0.32f)
                outL = (stackL * 0.28f + formants.outL * 0.40f + fdn.outL * 0.56f) * breath
                outR = (stackR * 0.28f + formants.outR * 0.40f + fdn.outR * 0.56f) * breath
            }
            DivineSphereV6.SOLAR_WIND_ORBIT_136 -> {
                val orbit = 0.5f + 0.36f * advLfo(0, 0.021)
                val gl = sqrt(1f - orbit)
                val gr = sqrt(orbit)
                val fmIdx = 0.10 + 0.18 * (0.5 + 0.5 * advLfo(1, 0.032).toDouble())
                oscStereo(0, 136.1, 0.12); val modL = oscOutL; val modR = oscOutR
                phasesL[1] += DivineSpheresV6Constants.TWO_PI * (272.2 - 0.16) * invSr
                phasesR[1] += DivineSpheresV6Constants.TWO_PI * (272.2 + 0.16) * invSr
                if (phasesL[1] >= DivineSpheresV6Constants.TWO_PI) phasesL[1] -= DivineSpheresV6Constants.TWO_PI
                if (phasesR[1] >= DivineSpheresV6Constants.TWO_PI) phasesR[1] -= DivineSpheresV6Constants.TWO_PI
                val fmL = sin(phasesL[1] + modL * fmIdx).toFloat()
                val fmR = sin(phasesR[1] + modR * fmIdx).toFloat()
                oscStereo(2, 68.05, 0.10); val subL = oscOutL; val subR = oscOutR
                oscStereo(3, 204.15, 0.15); val fifthL = oscOutL; val fifthR = oscOutR
                val dl = (subL * 0.28f + modL * 0.24f + fifthL * 0.18f + fmL * 0.30f) * gl
                val dr = (subR * 0.28f + modR * 0.24f + fifthR * 0.18f + fmR * 0.30f) * gr
                fdn.process(dl * 0.55f, dr * 0.55f, 0.84f, 0.24f, 0.20f)
                outL = dl * 0.58f + fdn.outL * 0.52f
                outR = dr * 0.58f + fdn.outR * 0.52f
            }
            DivineSphereV6.LOTUS_TEICH_417 -> {
                val ripple = 0.82f + 0.18f * advLfo(0, 0.025)
                if (eventTimer >= 3.6) {
                    eventTimer = 0.0
                    val note = lotusNotes[(stepIdx * 3) % lotusNotes.size]
                    pluck.trigger(note, 0.29f, 0.25f + rng.nextUnipolar() * 0.50f)
                    if (stepIdx % 3 == 0) {
                        bowl.strike(lotusBowls[(stepIdx / 3) % lotusBowls.size], 0.36f)
                    }
                    stepIdx++
                }
                stack4(104.25, 0.22f, 208.5, 0.28f, 312.75, 0.18f, 417.0, 0.16f, 0.14)
                pluck.process()
                bowl.process()
                val mixL = stackL * 0.44f * ripple + pluck.outL * 0.48f + bowl.outL * 0.52f
                val mixR = stackR * 0.44f * ripple + pluck.outR * 0.48f + bowl.outR * 0.52f
                fdn.process(mixL * 0.52f, mixR * 0.52f, 0.83f, 0.26f, 0.18f)
                outL = mixL * 0.54f + fdn.outL * 0.52f
                outR = mixR * 0.54f + fdn.outR * 0.52f
            }
            DivineSphereV6.GALAXIS_SCHLEIER_852 -> {
                val halo = 0.72f + 0.28f * advLfo(0, 0.018)
                stack3(53.25, 0.20f, 106.5, 0.28f, 213.0, 0.24f, 0.15)
                val baseL = stackL
                val baseR = stackR
                val drift = (eventTimer / 48.0) % 1.0
                var shL = 0f
                var shR = 0f
                for (k in 0..3) {
                    val u = (drift + k * 0.25) % 1.0
                    val w = sin(PI * u)
                    val amp = (w * w).toFloat() * 0.12f
                    val f = 106.5 * 2.0.pow(u * 3.0)
                    oscStereo(3 + k, f, 0.16)
                    shL += oscOutL * amp
                    shR += oscOutR * amp
                }
                oscStereo(7, 852.0, 0.24)
                val starL = oscOutL * 0.11f * halo
                val starR = oscOutR * 0.11f * halo
                fdn.process((baseL + shL + starL) * 0.50f, (baseR + shR + starR) * 0.50f, 0.87f, 0.24f, 0.26f)
                outL = (baseL + shL + starL) * 0.46f + fdn.outL * 0.58f
                outR = (baseR + shR + starR) * 0.46f + fdn.outR * 0.58f
            }
            DivineSphereV6.VULKAN_HERZ_174 -> {
                val heart = 0.76f + 0.24f * advLfo(0, 0.035)
                stack5(43.5, 0.26f, 87.0, 0.34f, 130.5, 0.22f, 174.0, 0.24f, 217.5, 0.12f, 0.14)
                val satL = tanh((stackL * 1.42f).toDouble()).toFloat() * 0.78f
                val satR = tanh((stackR * 1.42f).toDouble()).toFloat() * 0.78f
                nextBrown()
                val rumbleL = lpL.process(brownL) * 0.28f
                val rumbleR = lpR.process(brownR) * 0.28f
                fdn.process((satL + rumbleL * 0.5f) * 0.46f, (satR + rumbleR * 0.5f) * 0.46f, 0.78f, 0.48f, 0.06f)
                outL = (satL * 0.56f + rumbleL + fdn.outL * 0.46f) * heart
                outR = (satR * 0.56f + rumbleR + fdn.outR * 0.46f) * heart
            }
            DivineSphereV6.AETHER_REGEN_741 -> {
                val rainBreath = 0.70f + 0.30f * advLfo(0, 0.033)
                if (eventTimer >= 1.9) {
                    eventTimer = 0.0
                    val note = rainNotes[(stepIdx * 2 + 1) % rainNotes.size]
                    stepIdx++
                    pluck.trigger(note, 0.22f, 0.14f + rng.nextUnipolar() * 0.72f)
                }
                stack5(92.625, 0.18f, 185.25, 0.26f, 370.5, 0.26f, 555.75, 0.14f * rainBreath, 741.0, 0.18f, 0.17)
                nextBrown()
                val rainL = bpL.process(rng.nextBipolar() * 0.32f + brownL * 0.45f) * 0.16f * rainBreath
                val rainR = bpR.process(rng.nextBipolar() * 0.32f + brownR * 0.45f) * 0.16f * rainBreath
                pluck.process()
                fdn.process((stackL + rainL + pluck.outL) * 0.50f, (stackR + rainR + pluck.outR) * 0.50f, 0.85f, 0.22f, 0.24f)
                outL = stackL * 0.46f + rainL + pluck.outL * 0.42f + fdn.outL * 0.54f
                outR = stackR * 0.46f + rainR + pluck.outR * 0.42f + fdn.outR * 0.54f
            }
            DivineSphereV6.ELYSIUM_HORIZONT_528 -> {
                val bloom = 0.74f + 0.26f * advLfo(0, 0.020)
                val morph = 0.5f + 0.5f * advLfo(1, 0.017)
                if (eventTimer >= 2.4) {
                    eventTimer = 0.0
                    val note = elysiumArp[stepIdx % elysiumArp.size]
                    stepIdx++
                    pluck.trigger(note, 0.30f, 0.20f + rng.nextUnipolar() * 0.60f)
                }
                // Grand Just-Intonation Major-Add9 orchestral pad: 66, 132, 198, 264, 330, 528 Hz
                stack6(66.0, 0.18f, 132.0, 0.24f, 198.0, 0.20f, 264.0, 0.24f, 330.0, 0.18f * bloom, 528.0, 0.18f, 0.20)
                formants.process(stackL * 0.65f, stackR * 0.65f, morph)
                pluck.process()
                val sumL = stackL * 0.44f + formants.outL * 0.32f + pluck.outL * 0.44f
                val sumR = stackR * 0.44f + formants.outR * 0.32f + pluck.outR * 0.44f
                fdn.process(sumL * 0.56f, sumR * 0.56f, 0.86f, 0.24f, 0.28f)
                outL = (sumL * 0.52f + fdn.outL * 0.56f) * bloom
                outR = (sumR * 0.52f + fdn.outR * 0.56f) * bloom
            }
        }
    }
}

/**
 * Haupt-Engine für alle 36 Göttlichen Klangsphären (48 kHz Stereo Standard, Zero-Allocation).
 */
class DivineSphereEngineV6(
    val sampleRate: Int = DivineSpheresV6Constants.SAMPLE_RATE
) {
    private val sr = sampleRate.coerceAtLeast(8_000)
    private val srf = sr.toFloat()
    private val xfadeLen = (DivineSpheresV6Constants.CROSSFADE_SECONDS * srf).roundToInt().coerceAtLeast(1)
    private var activeSlot = 0
    private val voices = arrayOf(
        SphereVoiceV6(sr, DivineSphereV6.ASTRAL_SCHACHBRETT_432, 0x5EED00060001L),
        SphereVoiceV6(sr, DivineSphereV6.ASTRAL_SCHACHBRETT_432, 0x5EED00060002L)
    )
    private var xfadePos = xfadeLen
    private var gainDb = -12.0f
    private var muted = false
    private val gainSmoother = OnePoleSmootherV6(srf, 20.0f, DivineSpheresV6Constants.dbToLinear(gainDb))
    private val headroomDipL = BiquadFilterV6().apply { setPeaking(srf, 250f, 1.0f, -3.0f) }
    private val headroomDipR = BiquadFilterV6().apply { setPeaking(srf, 250f, 1.0f, -3.0f) }
    private val airLpL = BiquadFilterV6().apply { setLowpass(srf, 7200f, 0.707f) }
    private val airLpR = BiquadFilterV6().apply { setLowpass(srf, 7200f, 0.707f) }
    private val dcL = DcBlockerV6(srf)
    private val dcR = DcBlockerV6(srf)

    val currentSphere: DivineSphereV6 get() = voices[activeSlot].sphere

    fun setSphere(sphere: DivineSphereV6) {
        if (voices[activeSlot].sphere == sphere) return
        val nextSlot = 1 - activeSlot
        voices[nextSlot].configureFor(sphere)
        activeSlot = nextSlot
        xfadePos = 0
    }

    fun setAmbientDb(db: Float) {
        gainDb = db.coerceIn(DivineSpheresV6Constants.MIN_DB, DivineSpheresV6Constants.MAX_DB)
        refreshGain()
    }

    fun setAmbientMuted(isMuted: Boolean) {
        muted = isMuted
        refreshGain()
    }

    private fun refreshGain() {
        val lin = if (muted) 0f else DivineSpheresV6Constants.dbToLinear(gainDb)
        gainSmoother.setTarget(lin)
    }

    fun reset() {
        val cur = currentSphere
        voices[0].configureFor(cur)
        voices[1].configureFor(cur)
        activeSlot = 0
        xfadePos = xfadeLen
        headroomDipL.reset()
        headroomDipR.reset()
        airLpL.reset()
        airLpR.reset()
        dcL.reset()
        dcR.reset()
        refreshGain()
    }

    /** Rendert [frames] Stereo-Samples ohne Heap-Allokation. */
    fun render(outL: FloatArray, outR: FloatArray, frames: Int = min(outL.size, outR.size)) {
        val n = min(frames, min(outL.size, outR.size))
        val curIdx = activeSlot
        val prevIdx = 1 - curIdx
        val curVoice = voices[curIdx]
        val prevVoice = voices[prevIdx]

        for (i in 0 until n) {
            val rawL: Float
            val rawR: Float
            if (xfadePos < xfadeLen) {
                val t = xfadePos.toFloat() / xfadeLen.toFloat()
                val ang = t * (PI.toFloat() * 0.5f)
                val gIn = sin(ang)
                val gOut = cos(ang)
                curVoice.tick()
                prevVoice.tick()
                xfadePos++
                rawL = curVoice.outL * gIn + prevVoice.outL * gOut
                rawR = curVoice.outR * gIn + prevVoice.outR * gOut
            } else {
                curVoice.tick()
                rawL = curVoice.outL
                rawR = curVoice.outR
            }

            val dipL = headroomDipL.process(rawL)
            val dipR = headroomDipR.process(rawR)
            val dL = dcL.process(dipL)
            val dR = dcR.process(dipR)
            val aL = airLpL.process(dL)
            val aR = airLpR.process(dR)

            val g = gainSmoother.next()
            if (g == 0f) {
                outL[i] = 0f
                outR[i] = 0f
            } else {
                outL[i] = tanh((aL * g).toDouble()).toFloat()
                outR[i] = tanh((aR * g).toDouble()).toFloat()
            }
        }
    }
}

/** Zero-Allocation Block-zu-Sample-Adapter für [AudioEngine] (Android Echtzeit-Thread). */
class DivineSphereSampleAdapterV6(
    sampleRate: Int = DivineSpheresV6Constants.SAMPLE_RATE
) {
    private val engine = DivineSphereEngineV6(sampleRate)
    private val bufL = FloatArray(DivineSpheresV6Constants.CHUNK_FRAMES)
    private val bufR = FloatArray(DivineSpheresV6Constants.CHUNK_FRAMES)
    private var cursor = DivineSpheresV6Constants.CHUNK_FRAMES

    var outL: Float = 0f
        private set
    var outR: Float = 0f
        private set

    val currentSphere: DivineSphereV6 get() = engine.currentSphere

    fun setSphere(sphere: DivineSphereV6) = engine.setSphere(sphere)
    fun setAmbientDb(db: Float) = engine.setAmbientDb(db)
    fun setAmbientMuted(muted: Boolean) = engine.setAmbientMuted(muted)

    fun nextSample() {
        if (cursor >= DivineSpheresV6Constants.CHUNK_FRAMES) {
            engine.render(bufL, bufR, DivineSpheresV6Constants.CHUNK_FRAMES)
            cursor = 0
        }
        outL = bufL[cursor]
        outR = bufR[cursor]
        cursor++
    }

    fun reset() {
        engine.reset()
        bufL.fill(0f)
        bufR.fill(0f)
        cursor = DivineSpheresV6Constants.CHUNK_FRAMES
        outL = 0f
        outR = 0f
    }
}
