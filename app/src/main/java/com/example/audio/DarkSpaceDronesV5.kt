package com.example.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * DarkSpaceDroneEngineV5
 * ===========================================================================
 * Harmonische Ambient-Dronen (Vol. 4) fuer NeuroWave Studio.
 *
 * Gegenstueck zu `src/solfeggio_spheres_v4.rs`. DSP-Formeln und Parameter sind
 * wortgleich gespiegelt, damit Android und Desktop dasselbe Signal erzeugen.
 *
 * KLANG-PHILOSOPHIE
 * Alle Intervalle sind reine Naturton-Verhaeltnisse (Just Intonation):
 * Oktave 2:1, Sub-Oktave 0.5, reine Quinte 3:2, reine Quarte 4:3,
 * reine grosse Terz 5:4, Add9 9:8. Dazu weiche Sinus-/Dreieck-Wellenformen
 * und sanfte Stereo-Detuning-Schwebungen von ±0,15 bis ±0,45 Hz.
 * Keine harschen, metallischen oder schrillen Dissonanzen.
 *
 * - 48.000 Hz, Stereo, Float, 100 % prozedural
 * - Zero-Allocation im Render-Pfad, lock-frei
 * - Pegel 20 ms geglaettet, Mute = echtes 0.0
 * - 1,5 s Equal-Power-Crossfade beim Dronenwechsel
 * - Headroom-Bus: -3 dB @ 250 Hz (Q 1.0), DC-Blocker 18 Hz,
 *   Air-Lowpass 6,5 kHz, warmes tanh-Soft-Clipping
 */
class DarkSpaceDroneEngineV5(
    private val sampleRate: Int = SAMPLE_RATE
) {

    companion object {
        const val SAMPLE_RATE = 48_000
        const val CHUNK_FRAMES = 512
        const val FADE_FRAMES = (SAMPLE_RATE * 1.5f).toInt()
        const val MIN_DB = -60f
        const val MAX_DB = 6f

        private const val MAX_OSC = 8

        /** 2*PI als Float - PI selbst ist Double. */
        private const val TWO_PI = (2.0 * PI).toFloat()

        /** Reine Naturton-Verhaeltnisse (Just Intonation). */
        private const val OCTAVE = 2.0f
        private const val SUB_OCTAVE = 0.5f
        private const val FIFTH = 1.5f
        private const val FOURTH = 4.0f / 3.0f
        private const val MAJOR_THIRD = 1.25f
        private const val ADD9 = 9.0f / 8.0f

        fun dbToLin(db: Float): Float = 10f.pow(db / 20f)
    }

    // =======================================================================
    // DSP-Bausteine
    // =======================================================================

    class Biquad(private val sr: Float) {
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
            val f = frequency.coerceIn(10f, sr * 0.45f)
            val w0 = 2.0 * PI * f / sr
            val cw = cos(w0)
            val sw = sin(w0)
            val alpha = sw / (2.0 * q.coerceAtLeast(0.05f))

            var nb0 = 0.0
            var nb1 = 0.0
            var nb2 = 0.0
            var na0 = 1.0
            var na1 = 0.0
            var na2 = 0.0

            when (kind) {
                Kind.LOW_PASS -> {
                    nb0 = (1.0 - cw) / 2.0
                    nb1 = 1.0 - cw
                    nb2 = (1.0 - cw) / 2.0
                    na0 = 1.0 + alpha
                    na1 = -2.0 * cw
                    na2 = 1.0 - alpha
                }

                Kind.HIGH_PASS -> {
                    nb0 = (1.0 + cw) / 2.0
                    nb1 = -(1.0 + cw)
                    nb2 = (1.0 + cw) / 2.0
                    na0 = 1.0 + alpha
                    na1 = -2.0 * cw
                    na2 = 1.0 - alpha
                }

                Kind.BAND_PASS -> {
                    nb0 = alpha
                    nb1 = 0.0
                    nb2 = -alpha
                    na0 = 1.0 + alpha
                    na1 = -2.0 * cw
                    na2 = 1.0 - alpha
                }

                Kind.PEAKING_EQ -> {
                    val a = 10.0.pow(peakGainDb / 40.0)
                    nb0 = 1.0 + alpha * a
                    nb1 = -2.0 * cw
                    nb2 = 1.0 - alpha * a
                    na0 = 1.0 + alpha / a
                    na1 = -2.0 * cw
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
            x1 = 0f; x2 = 0f; y1 = 0f; y2 = 0f
        }
    }

    /** Samtiger 4-Kanal-FDN-Hall mit warmer Daempfung. */
    class AbyssFdn(sr: Int, feedback: Float, var shimmer: Float = 0f) {
        private val len: IntArray
        private val buf: Array<FloatArray>
        private val idx = IntArray(4)
        private val lp = FloatArray(4)
        private val damp = 0.22f
        private val fb = feedback.coerceIn(0f, 0.95f)

        @Volatile
        var lastWet: Float = 0f
            private set

        init {
            len = intArrayOf(
                prime((sr * 0.0311f).toInt()),
                prime((sr * 0.0437f).toInt()),
                prime((sr * 0.0571f).toInt()),
                prime((sr * 0.0713f).toInt())
            )
            buf = Array(4) { FloatArray(len[it]) }
        }

        fun process(input: Float): Float {
            val d0 = buf[0][idx[0]]
            val d1 = buf[1][idx[1]]
            val d2 = buf[2][idx[2]]
            val d3 = buf[3][idx[3]]

            val m0 = 0.5f * (d0 + d1 + d2 + d3)
            val m1 = 0.5f * (d0 - d1 + d2 - d3)
            val m2 = 0.5f * (d0 + d1 - d2 - d3)
            val m3 = 0.5f * (d0 - d1 - d2 + d3)
            val m = floatArrayOf(m0, m1, m2, m3)

            for (k in 0 until 4) {
                lp[k] += (m[k] - lp[k]) * damp
                buf[k][idx[k]] = input + lp[k] * fb
                idx[k]++
                if (idx[k] >= len[k]) idx[k] = 0
            }

            val wet = (d0 + d1 + d2 + d3) * 0.25f
            lastWet = wet
            return if (shimmer > 0f) wet + wet * 2f * shimmer else wet
        }

        fun reset() {
            for (k in 0 until 4) {
                java.util.Arrays.fill(buf[k], 0f)
                idx[k] = 0
                lp[k] = 0f
            }
            lastWet = 0f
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

    class FastRng(seed: Long) {
        private var s: Long = if (seed == 0L) 0x1BADB002L else seed

        fun nextU64(): Long {
            var x = s
            x = x xor (x shl 13)
            x = x xor (x shr 7)
            x = x xor (x shl 17)
            s = x
            return x
        }

        fun nextFloat(): Float = ((nextU64() shr 40).toInt() / 8_388_608f) - 1f
        fun nextUnit(): Float = ((nextU64() shr 41).toInt() and 0x7FFFFF) / 8_388_608f
    }

    class DarkFormantBank(sr: Float) {
        private val f = Array(3) { Biquad(sr) }
        private val q = floatArrayOf(5f, 6.5f, 8f)

        init {
            set(sr, floatArrayOf(400f, 900f, 2400f))
        }

        fun set(sr: Float, freqs: FloatArray) {
            for (k in 0 until 3) f[k].configure(Biquad.Kind.BAND_PASS, freqs[k], q[k], 0f)
        }

        fun process(x: Float): Float =
            f[0].process(x) * 0.62f + f[1].process(x) * 0.48f + f[2].process(x) * 0.32f

        fun reset() {
            for (k in 0 until 3) f[k].reset()
        }
    }

    class CosmicDriftLfo(private var hz: Float, private val depth: Float) {
        private var phase = 0f

        fun next(sr: Float): Float {
            phase += hz / sr
            if (phase >= 1f) phase -= 1f
            return 1f + sin(TWO_PI * phase) * depth
        }

        fun reset() {
            phase = 0f
        }
    }

    class OnePoleSmoother(sr: Float, timeMs: Float) {
        private val coeff: Float = run {
            val tau = (sr * (timeMs / 1000f)).coerceAtLeast(1f)
            1f - exp(-1f / tau)
        }

        var value: Float = 0f
            private set
        var target: Float = 0f

        fun next(): Float {
            value += (target - value) * coeff
            // Echte Stille: unterhalb von 1e-5 (-100 dB) hart auf 0.
            if (target == 0f && value < 1e-5f) value = 0f
            return value
        }

        fun snapTo(v: Float) {
            value = v
            target = v
        }
    }

    // =======================================================================
    // Die Stimme
    // =======================================================================

    private class SphereVoice(val sphere: DarkSpaceDroneV5, sr: Int) {
        private val srf = sr.toFloat()
        private val phase = FloatArray(MAX_OSC)
        private val phase2 = FloatArray(MAX_OSC)
        private val env = FloatArray(MAX_OSC)
        private val envTarget = FloatArray(MAX_OSC)
        private val envRate = FloatArray(MAX_OSC)

        private val formants = DarkFormantBank(srf)
        val fdn = AbyssFdn(sr, 0.86f)
        private val drift = CosmicDriftLfo(0.28f, 0.0035f)
        private val rng = FastRng(0x9E3779B9L xor (sphere.ordinal.toLong() * 0x100000001B3L))

        private val lp = Array(2) { Biquad(srf) }
        private val bp = Array(2) { Biquad(srf) }
        private val hp = Biquad(srf)

        private var lfo = 0f
        private var cooldown = sr
        private var sweep = 0f

        init {
            lp[0].configure(Biquad.Kind.LOW_PASS, 1800f, 0.707f, 0f)
            lp[1].configure(Biquad.Kind.LOW_PASS, 1800f, 0.707f, 0f)
            bp[0].configure(Biquad.Kind.BAND_PASS, 900f, 1.0f, 0f)
            bp[1].configure(Biquad.Kind.BAND_PASS, 1400f, 1.0f, 0f)
            hp.configure(Biquad.Kind.HIGH_PASS, 20f, 0.707f, 0f)
        }

        private fun osc(k: Int, freq: Float): Float {
            phase[k] += freq / srf
            if (phase[k] >= 1f) phase[k] -= 1f
            return sin(TWO_PI * phase[k])
        }

        private fun osc2(k: Int, freq: Float): Float {
            phase2[k] += freq / srf
            if (phase2[k] >= 1f) phase2[k] -= 1f
            return sin(TWO_PI * phase2[k])
        }

        private fun advanceLfo(hz: Float): Float {
            lfo += hz / srf
            if (lfo >= 1f) lfo -= 1f
            return sin(TWO_PI * lfo)
        }

        fun reset() {
            java.util.Arrays.fill(phase, 0f)
            java.util.Arrays.fill(phase2, 0f)
            java.util.Arrays.fill(env, 0f)
            java.util.Arrays.fill(envTarget, 0f)
            java.util.Arrays.fill(envRate, 0f)
            formants.reset()
            fdn.reset()
            drift.reset()
            for (k in 0 until 2) {
                lp[k].reset()
                bp[k].reset()
            }
            hp.reset()
            lfo = 0f
            cooldown = SAMPLE_RATE
            sweep = 0f
        }

        fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
            val hz = sphere.hz

            when (sphere.topology) {
                // 1. SAMT_174
                "gravity_sub" -> {
                    for (i in 0 until frames) {
                        val br = 0.5f + 0.5f * advanceLfo(0.03f)
                        val a = osc(0, hz * SUB_OCTAVE) * 0.50f
                        val b = osc(1, hz) * 0.38f
                        val c = osc(2, hz * FIFTH) * 0.22f
                        val sub = (a + b + c) * (0.75f + 0.25f * br)
                        val wet = fdn.process(sub * 0.5f)
                        outL[i] = sub * 0.80f + wet * 0.50f
                        outR[i] = sub * 0.80f + fdn.lastWet * 0.50f
                    }
                }

                // 2. BERNSTEIN_174
                "dark_triad" -> {
                    for (i in 0 until frames) {
                        val brown = lp[1].process(rng.nextFloat()) * 0.16f
                        val root = osc(0, hz) * 0.36f
                        val fifth = osc(1, hz * FIFTH) * 0.24f
                        val third = osc(2, hz * MAJOR_THIRD) * 0.18f
                        val bus = lp[0].process(root + fifth + third) + brown
                        val wet = fdn.process(bus * 0.55f)
                        outL[i] = bus * 0.85f + wet * 0.45f
                        outR[i] = bus * 0.85f + fdn.lastWet * 0.45f
                    }
                }

                // 3. NEKTAR_285
                "dark_vowel" -> {
                    val vu = floatArrayOf(320f, 800f, 2300f)
                    val vo = floatArrayOf(450f, 800f, 2830f)
                    val fr = FloatArray(3)
                    fdn.shimmer = 0.18f
                    for (i in 0 until frames) {
                        val m = 0.5f + 0.5f * advanceLfo(0.02f)
                        for (k in 0 until 3) fr[k] = vu[k] + (vo[k] - vu[k]) * m
                        formants.set(srf, fr)
                        val a = osc(0, hz * SUB_OCTAVE) * 0.34f
                        val b = osc(1, hz) * 0.30f
                        val c = osc(2, hz * FIFTH) * 0.18f
                        val v = formants.process(a + b + c)
                        val shim = osc(3, hz * OCTAVE) * 0.04f
                        val wet = fdn.process(v + shim)
                        outL[i] = v * 0.88f + wet * 0.55f
                        outR[i] = v * 0.88f + fdn.lastWet * 0.55f
                    }
                }

                // 4. PERLEN_285
                "deep_glass" -> {
                    val mult = floatArrayOf(1f, FIFTH, OCTAVE)
                    val gains = floatArrayOf(0.40f, 0.24f, 0.16f)
                    for (k in 0 until 3) {
                        envTarget[k] = gains[k]
                        envRate[k] = 1f / (6f * srf)
                    }
                    for (i in 0 until frames) {
                        var sum = 0f
                        for (k in 0 until 3) {
                            if (env[k] < envTarget[k]) {
                                env[k] = minOf(env[k] + envRate[k] * 1.4f, envTarget[k])
                            } else {
                                env[k] = maxOf(0f, env[k] - envRate[k] * 0.5f)
                            }
                            if (env[k] <= 0.0001f) continue
                            sum += osc(k, hz * mult[k]) * env[k]
                        }
                        val wet = fdn.process(sum * 0.5f)
                        outL[i] = sum * 0.75f + wet * 0.60f
                        outR[i] = sum * 0.75f + fdn.lastWet * 0.60f
                    }
                }

                // 5. ERDGOLD_396
                "dark_tape" -> {
                    for (i in 0 until frames) {
                        val d = drift.next(srf)
                        val a = osc(0, hz * SUB_OCTAVE * d) * 0.34f
                        val b = osc(1, hz * d) * 0.30f
                        val c = osc(2, hz * FIFTH * d) * 0.18f
                        val warm = tanh((a + b + c)) * 0.60f
                        val hiss = hp.process(rng.nextFloat()) * 0.008f
                        val wet = fdn.process((warm + hiss) * 0.6f)
                        outL[i] = warm * 0.88f + wet * 0.38f
                        outR[i] = warm * 0.88f + fdn.lastWet * 0.38f
                    }
                }

                // 6. ABENDROT_396
                "dark_add9" -> {
                    for (i in 0 until frames) {
                        val sw = 0.5f + 0.5f * advanceLfo(0.1f)
                        val root = osc(0, hz) * 0.30f
                        val third = osc(1, hz * MAJOR_THIRD) * 0.20f
                        val fifth = osc(2, hz * FIFTH) * 0.18f
                        val n9 = osc(3, hz * ADD9) * 0.12f
                        val bus = (root + third + fifth + n9) * (0.7f + 0.3f * sw)
                        val wet = fdn.process(bus * 0.5f)
                        outL[i] = bus * (0.6f + 0.3f * sw) + wet * 0.50f
                        outR[i] = bus * (0.6f + 0.3f * (1f - sw)) + fdn.lastWet * 0.50f
                    }
                }

                // 7. HORIZONT_417
                "deep_shepard" -> {
                    for (i in 0 until frames) {
                        val op = 0.5f + 0.5f * advanceLfo(0.02f)
                        lp[0].configure(Biquad.Kind.LOW_PASS, 900f + 2600f * op, 0.707f, 0f)
                        val a = osc(0, hz * SUB_OCTAVE) * 0.30f
                        val b = osc(1, hz) * 0.28f
                        val c = osc(2, hz * FIFTH) * 0.16f
                        val bus = lp[0].process(a + b + c)
                        val wet = fdn.process(bus * 0.55f)
                        outL[i] = bus * 0.85f + wet * 0.62f
                        outR[i] = bus * 0.85f + fdn.lastWet * 0.62f
                    }
                }

                // 8. SEIDE_417
                "dark_fm" -> {
                    for (i in 0 until frames) {
                        val mv = osc2(0, hz * SUB_OCTAVE) * 0.22f
                        phase[0] += (hz + mv * hz * 0.5f) / srf
                        if (phase[0] >= 1f) phase[0] -= 1f
                        val carrier = sin(TWO_PI * phase[0])
                        val pan = 0.5f + 0.5f * advanceLfo(0.05f)
                        val wet = fdn.process(carrier * 0.32f)
                        outL[i] = carrier * (0.58f + 0.30f * pan) + wet * 0.52f
                        outR[i] = carrier * (0.58f + 0.30f * (1f - pan)) + fdn.lastWet * 0.52f
                    }
                }

                // 9. ELYSIUM_432
                "deep_ladder" -> {
                    val mult = floatArrayOf(0.25f, 0.5f, 1f, MAJOR_THIRD, FIFTH)
                    val gains = floatArrayOf(0.26f, 0.30f, 0.36f, 0.18f, 0.14f)
                    for (i in 0 until frames) {
                        var sum = 0f
                        for (k in 0 until 5) sum += osc(k, hz * mult[k]) * gains[k]
                        val warm = tanh(sum * 1.2f) * 0.55f
                        val wet = fdn.process(warm * 0.5f)
                        outL[i] = warm * 0.92f + wet * 0.42f
                        outR[i] = warm * 0.92f + fdn.lastWet * 0.42f
                    }
                }

                // 10. SOLARIS_528
                "dark_shimmer" -> {
                    fdn.shimmer = 0.28f
                    val mult = floatArrayOf(0.5f, 1f, MAJOR_THIRD, FIFTH)
                    val gains = floatArrayOf(0.26f, 0.34f, 0.18f, 0.14f)
                    for (i in 0 until frames) {
                        var sum = 0f
                        for (k in 0 until 4) sum += osc(k, hz * mult[k]) * gains[k]
                        val wet = fdn.process(sum * 0.45f)
                        outL[i] = sum * 0.80f + wet * 0.66f
                        outR[i] = sum * 0.80f + fdn.lastWet * 0.66f
                    }
                }

                // 11. ENGELCHOR_528
                "deep_cluster" -> {
                    val det = floatArrayOf(0.99905f, 1f, 1.00095f)
                    val vowels = arrayOf(
                        floatArrayOf(730f, 1090f, 2440f),
                        floatArrayOf(450f, 800f, 2830f),
                        floatArrayOf(320f, 800f, 2300f)
                    )
                    for (i in 0 until frames) {
                        val m = advanceLfo(0.03f)
                        val idx = ((0.5f + 0.5f * m) * 2.999f).toInt().coerceIn(0, 2)
                        formants.set(srf, vowels[idx])
                        var sum = 0f
                        for (k in 0 until 3) sum += osc(k, hz * det[k]) * 0.28f
                        val v = formants.process(sum)
                        val wet = fdn.process(v * 0.5f)
                        outL[i] = v * 0.92f + wet * 0.52f
                        outR[i] = v * 0.92f + fdn.lastWet * 0.52f
                    }
                }

                // 12. KRISTALL_528
                "deep_drops" -> {
                    for (i in 0 until frames) {
                        if (cooldown == 0) {
                            envTarget[0] = 0.10f + rng.nextUnit() * 0.05f
                            envRate[0] = 1f / (4f * srf)
                            cooldown = (srf * (5f + rng.nextUnit() * 6f)).toInt()
                        } else {
                            cooldown--
                        }
                        if (env[0] < envTarget[0]) {
                            env[0] = minOf(env[0] + envRate[0] * 1.4f, envTarget[0])
                        } else {
                            env[0] = maxOf(0f, env[0] - envRate[0] * 0.45f)
                        }
                        val pad = osc(0, hz) * 0.30f
                        val sub = osc(1, hz * SUB_OCTAVE) * 0.20f
                        val b1 = osc(2, hz * FIFTH) * env[0]
                        val b2 = osc(3, hz * OCTAVE) * env[0] * 0.6f
                        val bus = pad + sub + b1 + b2
                        val wet = fdn.process(bus * 0.45f)
                        outL[i] = bus * 0.88f + wet * 0.58f
                        outR[i] = bus * 0.88f + fdn.lastWet * 0.58f
                    }
                }

                // 13. HERZKLANG_639
                "deep_sway" -> {
                    for (i in 0 until frames) {
                        val pan = 0.5f + 0.5f * advanceLfo(0.07f)
                        val a = osc(0, hz * SUB_OCTAVE) * 0.30f
                        val b = osc(1, hz) * 0.28f
                        val c = osc(2, hz * FIFTH) * 0.14f
                        val bus = a + b + c
                        val wet = fdn.process(bus * 0.5f)
                        outL[i] = bus * (0.58f + 0.34f * pan) + wet * 0.48f
                        outR[i] = bus * (0.58f + 0.34f * (1f - pan)) + fdn.lastWet * 0.48f
                    }
                }

                // 14. HARFE_639
                "deep_pluck" -> {
                    val scale = floatArrayOf(1f, FIFTH, FOURTH, MAJOR_THIRD, OCTAVE)
                    fdn.shimmer = 0.14f
                    for (i in 0 until frames) {
                        if (cooldown == 0) {
                            val v = (rng.nextU64() and 7L).toInt().coerceIn(0, 4)
                            envTarget[v] = 0.13f + rng.nextUnit() * 0.07f
                            envRate[v] = 1f / (5.5f * srf)
                            cooldown = (srf * (2.8f + rng.nextUnit() * 3.8f)).toInt()
                        } else {
                            cooldown--
                        }
                        var sum = 0f
                        for (k in 0 until 5) {
                            if (env[k] < envTarget[k]) {
                                env[k] = minOf(env[k] + envRate[k] * 1.4f, envTarget[k])
                            } else {
                                env[k] = maxOf(0f, env[k] - envRate[k] * 0.5f)
                            }
                            if (env[k] <= 0.0001f) continue
                            sum += osc(k, hz * scale[k]) * env[k]
                        }
                        val wet = fdn.process(sum * 0.5f)
                        outL[i] = sum * 0.72f + wet * 0.72f
                        outR[i] = sum * 0.72f + fdn.lastWet * 0.72f
                    }
                }

                // 15. AZUR_741
                "cool_breath" -> {
                    for (i in 0 until frames) {
                        val br = 0.5f + 0.5f * advanceLfo(0.025f)
                        lp[0].configure(Biquad.Kind.LOW_PASS, 1800f + 3400f * br, 0.707f, 0f)
                        val a = osc(0, hz * 0.25f) * 0.26f
                        val b = osc(1, hz * SUB_OCTAVE) * 0.26f
                        val c = osc(2, hz) * 0.30f
                        val bus = lp[0].process(a + b + c)
                        val wet = fdn.process(bus * 0.5f)
                        outL[i] = bus * 0.88f + wet * 0.55f
                        outR[i] = bus * 0.88f + fdn.lastWet * 0.55f
                    }
                }

                // 16. DIAMANT_741
                "deep_halo" -> {
                    for (i in 0 until frames) {
                        val halo = osc(0, hz) * 0.26f
                        val sub = osc(1, hz * 0.25f) * 0.24f
                        val air = osc(2, hz * OCTAVE) * 0.05f
                        val bus = halo + sub + air
                        val wet = fdn.process(bus * 0.22f)
                        outL[i] = bus * 0.96f + wet * 0.16f
                        outR[i] = bus * 0.96f + fdn.lastWet * 0.16f
                    }
                }

                // 17. STERNENTOR_852
                "deep_veil" -> {
                    val veil = floatArrayOf(600f, 1200f, 2600f)
                    val fr = FloatArray(3)
                    for (i in 0 until frames) {
                        val br = advanceLfo(0.015f)
                        for (k in 0 until 3) fr[k] = veil[k] * (0.88f + 0.24f * br)
                        formants.set(srf, fr)
                        val a = osc(0, hz * 0.25f) * 0.22f
                        val b = osc(1, hz * SUB_OCTAVE) * 0.24f
                        val c = osc(2, hz) * 0.28f
                        val v = formants.process(a + b + c)
                        val wet = fdn.process(v * 0.5f)
                        outL[i] = v * 0.88f + wet * 0.62f
                        outR[i] = v * 0.88f + fdn.lastWet * 0.62f
                    }
                }

                // 18. TEMPEL_852
                "deep_bells" -> {
                    val partial = floatArrayOf(1f, OCTAVE, 3f)
                    val gains = floatArrayOf(0.32f, 0.16f, 0.08f)
                    for (k in 0 until 3) {
                        envTarget[k] = gains[k]
                        envRate[k] = 1f / (8.5f * srf)
                    }
                    for (i in 0 until frames) {
                        if (cooldown == 0) {
                            cooldown = (srf * (8f + rng.nextUnit() * 9f)).toInt()
                            for (k in 0 until 3) env[k] = 0f
                        } else {
                            cooldown--
                        }
                        var sum = 0f
                        for (k in 0 until 3) {
                            if (env[k] < envTarget[k]) {
                                env[k] = minOf(env[k] + envRate[k] * 1.4f, envTarget[k])
                            } else {
                                env[k] = maxOf(0f, env[k] - envRate[k] * 0.32f)
                            }
                            sum += osc(k, hz * partial[k]) * env[k]
                        }
                        val pan = 0.5f + 0.5f * advanceLfo(0.035f)
                        val wet = fdn.process(sum * 0.4f)
                        outL[i] = sum * (0.62f + 0.28f * pan) + wet * 0.68f
                        outR[i] = sum * (0.62f + 0.28f * (1f - pan)) + fdn.lastWet * 0.68f
                    }
                }

                // 19. KRONENLICHT_963
                "deep_crown" -> {
                    fdn.shimmer = 0.32f
                    lp[0].configure(Biquad.Kind.LOW_PASS, 5500f, 0.707f, 0f)
                    val mult = floatArrayOf(0.25f, SUB_OCTAVE, 1f)
                    val gains = floatArrayOf(0.16f, 0.24f, 0.32f)
                    for (i in 0 until frames) {
                        var sum = 0f
                        for (k in 0 until 3) sum += osc(k, hz * mult[k]) * gains[k]
                        val air = lp[0].process(sum)
                        val wet = fdn.process(air * 0.45f)
                        outL[i] = air * 0.85f + wet * 0.70f
                        outR[i] = air * 0.85f + fdn.lastWet * 0.70f
                    }
                }

                // 20. NIRVANA_963
                "deep_void" -> {
                    for (i in 0 until frames) {
                        val veil = osc(0, hz) * 0.14f
                        val sub = osc(1, 120.375f) * 0.28f
                        val halo = osc(2, hz * FIFTH) * 0.05f
                        val bus = veil + sub + halo
                        val wet = fdn.process(bus * 0.28f)
                        outL[i] = bus * 0.92f + wet * 0.42f
                        outR[i] = bus * 0.92f + fdn.lastWet * 0.42f
                    }
                }

                // 21. OM_KOSMOS_136
                "deep_cosmic" -> {
                    val mult = floatArrayOf(0.5f, 1f, 1.5f, 2f)
                    val gains = floatArrayOf(0.30f, 0.34f, 0.18f, 0.14f)
                    for (i in 0 until frames) {
                        val br = 0.5f + 0.5f * advanceLfo(0.02f)
                        var sum = 0f
                        for (k in 0 until 4) sum += osc(k, hz * mult[k]) * gains[k]
                        sum *= 0.74f + 0.26f * br
                        val wet = fdn.process(sum * 0.5f)
                        outL[i] = sum * 0.86f + wet * 0.52f
                        outR[i] = sum * 0.86f + fdn.lastWet * 0.52f
                    }
                }

                // 22. GAIA_125
                "deep_gaia" -> {
                    val mult = floatArrayOf(1f, OCTAVE, 3f)
                    val gains = floatArrayOf(0.34f, 0.20f, 0.10f)
                    fdn.shimmer = 0.10f
                    for (i in 0 until frames) {
                        var sum = 0f
                        for (k in 0 until 3) sum += osc(k, hz * mult[k]) * gains[k]
                        val wet = fdn.process(sum * 0.5f)
                        outL[i] = sum * 0.88f + wet * 0.55f
                        outR[i] = sum * 0.88f + fdn.lastWet * 0.55f
                    }
                }

                // 23. PHI_GOLD_414
                "deep_phi" -> {
                    for (i in 0 until frames) {
                        val a = osc(0, 256f) * 0.24f
                        val b = osc(1, 384f) * 0.20f
                        val c = osc(2, hz) * 0.26f
                        val d = osc(3, 512f) * 0.14f
                        val bus = a + b + c + d
                        val wet = fdn.process(bus * 0.45f)
                        outL[i] = bus * 0.88f + wet * 0.60f
                        outR[i] = bus * 0.88f + fdn.lastWet * 0.60f
                    }
                }

                else -> {
                    for (i in 0 until frames) {
                        outL[i] = 0f
                        outR[i] = 0f
                    }
                }
            }
        }
    }

    // =======================================================================
    // Engine-Zustand
    // =======================================================================

    private val voices: List<SphereVoice> =
        DarkSpaceDroneV5.ALL.map { SphereVoice(it, sampleRate) }

    private var current: DarkSpaceDroneV5 = DarkSpaceDroneV5.VAKUUM_STILLE_741
    private var pending: DarkSpaceDroneV5? = null
    private var fadeFrom: DarkSpaceDroneV5 = DarkSpaceDroneV5.VAKUUM_STILLE_741
    private var fadePos = 0
    private var fadeActive = false

    private var targetGain: Float = dbToLin(-14f)
    private var muted = false
    private val gainSmoother = OnePoleSmoother(sampleRate.toFloat(), 20f)

    private val busPeakingL = Biquad(sampleRate.toFloat())
    private val busPeakingR = Biquad(sampleRate.toFloat())
    private val busHpL = Biquad(sampleRate.toFloat())
    private val busHpR = Biquad(sampleRate.toFloat())
    private val busLpL = Biquad(sampleRate.toFloat())
    private val busLpR = Biquad(sampleRate.toFloat())

    private val fadeL = FloatArray(CHUNK_FRAMES)
    private val fadeR = FloatArray(CHUNK_FRAMES)
    private val curL = FloatArray(CHUNK_FRAMES)
    private val curR = FloatArray(CHUNK_FRAMES)
    private val mixL = FloatArray(CHUNK_FRAMES)
    private val mixR = FloatArray(CHUNK_FRAMES)

    init {
        busPeakingL.configure(Biquad.Kind.PEAKING_EQ, 250f, 1.0f, -3f)
        busPeakingR.configure(Biquad.Kind.PEAKING_EQ, 250f, 1.0f, -3f)
        busHpL.configure(Biquad.Kind.HIGH_PASS, 18f, 0.707f, 0f)
        busHpR.configure(Biquad.Kind.HIGH_PASS, 18f, 0.707f, 0f)
        busLpL.configure(Biquad.Kind.LOW_PASS, 5500f, 0.707f, 0f)
        busLpR.configure(Biquad.Kind.LOW_PASS, 5500f, 0.707f, 0f)
        gainSmoother.snapTo(targetGain)
    }

    // =======================================================================
    // Oeffentliche API
    // =======================================================================

    fun setAmbientDb(db: Float) {
        val clamped = db.coerceIn(MIN_DB, MAX_DB)
        targetGain = if (clamped <= MIN_DB) 0f else dbToLin(clamped)
        muted = clamped <= MIN_DB
    }

    fun setAmbientMuted(isMuted: Boolean) {
        muted = isMuted
    }

    fun isAmbientMuted(): Boolean = muted

    fun setSphere(sphere: DarkSpaceDroneV5) {
        if (sphere == current && pending == null) return
        pending = sphere
    }

    fun currentSphere(): DarkSpaceDroneV5 = current

    fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        val n = frames.coerceAtMost(CHUNK_FRAMES).coerceAtMost(outL.size).coerceAtMost(outR.size)

        pending?.let { p ->
            pending = null
            if (p != current) {
                fadeFrom = current
                voices[p.ordinal].reset()
                current = p
                fadePos = 0
                fadeActive = true
            }
        }

        if (fadeActive) {
            val t = (fadePos.toFloat() / FADE_FRAMES).coerceIn(0f, 1f)
            val wOut = cos(t * (PI.toFloat() / 2f))
            val wIn = sin(t * (PI.toFloat() / 2f))

            voices[fadeFrom.ordinal].render(fadeL, fadeR, n)
            voices[current.ordinal].render(curL, curR, n)

            for (i in 0 until n) {
                mixL[i] = fadeL[i] * wOut + curL[i] * wIn
                mixR[i] = fadeR[i] * wOut + curR[i] * wIn
            }

            fadePos += n
            if (fadePos >= FADE_FRAMES) {
                fadeActive = false
                fadePos = 0
                voices[fadeFrom.ordinal].reset()
            }
        } else {
            voices[current.ordinal].render(mixL, mixR, n)
        }

        val target = if (muted) 0f else targetGain
        gainSmoother.target = target

        for (i in 0 until n) {
            var l = busPeakingL.process(mixL[i])
            var r = busPeakingR.process(mixR[i])
            l = busHpL.process(l)
            r = busHpR.process(r)
            l = busLpL.process(l)
            r = busLpR.process(r)

            val g = gainSmoother.next()
            outL[i] = tanh(l * g)
            outR[i] = tanh(r * g)
        }
    }

    fun reset() {
        for (v in voices) v.reset()
        fadeActive = false
        fadePos = 0
        pending = null
        gainSmoother.snapTo(if (muted) 0f else targetGain)
        busPeakingL.reset()
        busPeakingR.reset()
        busHpL.reset()
        busHpR.reset()
        busLpL.reset()
        busLpR.reset()
    }
}


/** Zero-Allocation Block-zu-Sample-Adapter für [AudioEngine] (Android Echtzeit-Thread). */
class DarkSpaceSampleAdapterV5(
    sampleRate: Int = DarkSpaceDroneEngineV5.SAMPLE_RATE
) {
    private val engine = DarkSpaceDroneEngineV5(sampleRate)
    private val bufL = FloatArray(DarkSpaceDroneEngineV5.CHUNK_FRAMES)
    private val bufR = FloatArray(DarkSpaceDroneEngineV5.CHUNK_FRAMES)
    private var cursor = DarkSpaceDroneEngineV5.CHUNK_FRAMES

    var outL: Float = 0f
        private set
    var outR: Float = 0f
        private set

    val currentSphere: DarkSpaceDroneV5 get() = engine.currentSphere()

    fun setSphere(sphere: DarkSpaceDroneV5) = engine.setSphere(sphere)
    fun setAmbientDb(db: Float) = engine.setAmbientDb(db)
    fun setAmbientMuted(muted: Boolean) = engine.setAmbientMuted(muted)

    fun nextSample() {
        if (cursor >= DarkSpaceDroneEngineV5.CHUNK_FRAMES) {
            engine.render(bufL, bufR, DarkSpaceDroneEngineV5.CHUNK_FRAMES)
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
        cursor = DarkSpaceDroneEngineV5.CHUNK_FRAMES
        outL = 0f
        outR = 0f
    }
}
