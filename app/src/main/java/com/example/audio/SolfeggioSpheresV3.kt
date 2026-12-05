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
 * SolfeggioSphereEngineV3
 * ===========================================================================
 * Prozedurale Ambient-Sphaeren (Vol. 3) fuer NeuroWave Studio.
 *
 * Gegenstueck zu `src/solfeggio_spheres_v3.rs` (Rust). DSP-Formeln und
 * Parameter sind wortgleich gespiegelt, damit Android und Desktop exakt
 * dasselbe Signal erzeugen.
 *
 * - 48.000 Hz, Stereo, 100 % prozedural, keine externen Samples
 * - 23 Sphaeren mit je eigener DSP-Topologie
 * - Zero-Allocation im Render-Pfad: alle Puffer einmalig im Konstruktor
 * - Lock-frei: keine Synchronisation im Audio-Thread
 * - Pegel-Glaettung 20 ms gegen Zipper-Noise, Mute = echtes 0.0
 * - 1,5 s Equal-Power-Crossfade (cos/sin) beim Sphaerenwechsel
 * - Headroom-Bus: Peaking -3 dB @ 250 Hz (Q 1.0), DC-Blocker 18 Hz,
 *   Air-Lowpass 7,5 kHz, weiches tanh-Soft-Clipping auf der Gesamtsumme
 */
class SolfeggioSphereEngineV3(
    private val sampleRate: Int = SAMPLE_RATE
) {

    companion object {
        const val SAMPLE_RATE = 48_000
        const val CHUNK_FRAMES = 512
        const val FADE_FRAMES = (SAMPLE_RATE * 1.5f).toInt()
        const val MIN_DB = -60f
        const val MAX_DB = 6f

        /** dB -> linearer Pegel. */
        fun dbToLin(db: Float): Float = 10f.pow(db / 20f)

        /** Anzahl Oszillatoren pro Stimme. */
        private const val MAX_OSC = 8

        /** 2*PI als Float - PI selbst ist Double und wuerde jeden Ausdruck vergroessern. */
        private const val TWO_PI = (2.0 * PI).toFloat()

        /** PI/2 als Float. */
        private const val HALF_PI = PI.toFloat() / 2f
    }

    // =======================================================================
    // DSP-Bausteine
    // =======================================================================

    /** Biquad nach dem RBJ-Cookbook. Allokationsfrei. */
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

    /**
     * 4-Kanal-FDN-Hall mit Primzahl-Delay-Laengen, Daempfungs-LP und
     * optionalem +1-Oktav-Shimmer-Tap.
     */
    class FdnReverb(sr: Int, feedback: Float, var shimmer: Float = 0f) {
        private val len: IntArray
        private val buf: Array<FloatArray>
        private val idx = IntArray(4)
        private val lp = FloatArray(4)
        private val damp = 0.42f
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

            // Hadamard-artige 4x4-Mischung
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

    /** Xorshift64 - schnell, allocationfrei. */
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

        /** Gleichverteilt in [-1, 1). */
        fun nextFloat(): Float = ((nextU64() shr 40).toInt() / 8_388_608f) - 1f

        /** Gleichverteilt in [0, 1). */
        fun nextUnit(): Float = ((nextU64() shr 41).toInt() and 0x7FFFFF) / 8_388_608f
    }

    /** Bandpass-Filterbank mit drei parallelen Resonanzen (Vokalformanten). */
    class FormantBank(sr: Float) {
        private val f = Array(3) { Biquad(sr) }
        private val q = floatArrayOf(7f, 9f, 11f)

        init {
            set(sr, floatArrayOf(400f, 900f, 2400f))
        }

        fun set(sr: Float, freqs: FloatArray) {
            for (k in 0 until 3) f[k].configure(Biquad.Kind.BAND_PASS, freqs[k], q[k], 0f)
        }

        fun process(x: Float): Float =
            f[0].process(x) * 0.60f + f[1].process(x) * 0.45f + f[2].process(x) * 0.30f

        fun reset() {
            for (k in 0 until 3) f[k].reset()
        }
    }

    /** Tape-Wow/Flutter-LFO. */
    class TapeDrift(
        private var wowHz: Float,
        private var flutterHz: Float,
        private val wowDepth: Float,
        private val flutterDepth: Float
    ) {
        private var wowPhase = 0f
        private var flutterPhase = 0f

        /** Multiplikator fuer die Abtastrate (1.0 = unverzerrt). */
        fun next(sr: Float): Float {
            wowPhase += wowHz / sr
            if (wowPhase >= 1f) wowPhase -= 1f
            flutterPhase += flutterHz / sr
            if (flutterPhase >= 1f) flutterPhase -= 1f

            val wow = sin(TWO_PI * wowPhase) * wowDepth
            val fl = sin(TWO_PI * flutterPhase) * flutterDepth
            return 1f + wow + fl
        }

        fun reset() {
            wowPhase = 0f
            flutterPhase = 0f
        }
    }

    /** One-Pole-Glaettung gegen Zipper-Noise. */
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
            // Echte Stille: ein One-Pole erreicht 0 nie exakt. Unterhalb von
            // 1e-5 (-100 dB) wird hart auf 0 gesetzt - sonst bliebe bei Mute
            // ein Restrauschen. Die Schwelle greift vor dem Ende der
            // 20-ms-Glaettung, bleibt also klickfrei.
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

    private class SphereVoice(val sphere: SolfeggioSphereV3, sr: Int) {
        private val srf = sr.toFloat()
        private val phase = FloatArray(MAX_OSC)
        private val phase2 = FloatArray(MAX_OSC)
        private val env = FloatArray(MAX_OSC)
        private val envTarget = FloatArray(MAX_OSC)
        private val envRate = FloatArray(MAX_OSC)

        private val formants = FormantBank(srf)
        val fdn = FdnReverb(sr, 0.88f)
        private val drift = TapeDrift(0.32f, 4.9f, 0.0042f, 0.0011f)
        private val rng = FastRng(0x9E3779B9L xor (sphere.ordinal.toLong() * 0x100000001B3L))

        private val lp = Array(2) { Biquad(srf) }
        private val bp = Array(2) { Biquad(srf) }
        private val hp = Biquad(srf)

        private var lfo = 0f
        private var cooldown = sr
        private var sweep = 0f

        init {
            lp[0].configure(Biquad.Kind.LOW_PASS, 3000f, 0.707f, 0f)
            lp[1].configure(Biquad.Kind.LOW_PASS, 3000f, 0.707f, 0f)
            bp[0].configure(Biquad.Kind.BAND_PASS, 900f, 1.2f, 0f)
            bp[1].configure(Biquad.Kind.BAND_PASS, 1400f, 1.2f, 0f)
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

        /** Weiche Saege (bandbegrenzt angenaehert) aus der Phase. */
        private fun softSaw(k: Int): Float {
            val p = phase[k] - floor(phase[k])
            val saw = 2f * p - 1f
            return saw - (saw * saw * saw) / 3f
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

        /** Rendert EINE Sphaere - jede Topologie hat ihren eigenen Zweig. */
        fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
            val hz = sphere.hz

            when (sphere.topology) {
                // 1. OBSIDIAN_174
                "sub_harmonic" -> {
                    for (i in 0 until frames) {
                        val press = advanceLfo(0.03f)
                        val a = osc(0, hz * 0.5f) * 0.55f
                        val b = osc(1, hz) * 0.40f
                        val sub = (a + b) * (0.72f + 0.28f * press)
                        val wet = fdn.process(sub * 0.5f)
                        outL[i] = sub * 0.75f + wet * 0.55f
                        outR[i] = sub * 0.75f + fdn.lastWet * 0.55f
                    }
                }

                // 2. BASALT_174
                "comb_brown" -> {
                    var comb = 0f
                    for (i in 0 until frames) {
                        val n = rng.nextFloat()
                        comb = lp[0].process(n * 0.6f + comb * 0.62f)
                        val root = osc(0, hz) * 0.42f
                        val fifth = osc(1, hz * 1.5f) * 0.26f
                        val brown = lp[1].process(comb) * 0.30f
                        val bus = root + fifth + brown
                        val wet = fdn.process(bus * 0.6f)
                        outL[i] = bus * 0.8f + wet * 0.42f
                        outR[i] = bus * 0.8f + fdn.lastWet * 0.42f
                    }
                }

                // 3. ZELLMATRIX_285
                "formant_morph" -> {
                    val fu = floatArrayOf(320f, 800f, 2300f)
                    val fo = floatArrayOf(450f, 800f, 2830f)
                    val freqs = FloatArray(3)
                    for (i in 0 until frames) {
                        val m = 0.5f + 0.5f * advanceLfo(0.02f)
                        for (k in 0 until 3) freqs[k] = fu[k] + (fo[k] - fu[k]) * m
                        formants.set(srf, freqs)
                        val a = osc(0, hz) * 0.45f
                        val b = osc(1, hz * 0.5f) * 0.30f
                        val v = formants.process(a + b)
                        val shim = osc(2, hz * 4.0f) * 0.05f
                        val wet = fdn.process(v + shim)
                        outL[i] = v * 0.85f + wet * 0.60f
                        outR[i] = v * 0.85f + fdn.lastWet * 0.60f
                    }
                }

                // 4. QUARZ_285
                "glass_harmonica" -> {
                    val mult = floatArrayOf(1f, 2f, 3f)
                    val gains = floatArrayOf(0.42f, 0.22f, 0.12f)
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
                                env[k] = maxOf(0f, env[k] - envRate[k] * 0.55f)
                            }
                            if (env[k] <= 0.0001f) continue
                            sum += osc(k, hz * mult[k]) * env[k]
                        }
                        val wet = fdn.process(sum * 0.5f)
                        outL[i] = sum * 0.7f + wet * 0.65f
                        outR[i] = sum * 0.7f + fdn.lastWet * 0.65f
                    }
                }

                // 5. ERDBEFREIUNG_396
                "tape_drone" -> {
                    for (i in 0 until frames) {
                        val d = drift.next(srf)
                        val a = osc(0, hz * d) * 0.40f
                        val b = osc(1, hz * 0.5f * d) * 0.32f
                        val sat = tanh((a + b) * 1.6f) * 0.62f
                        val hiss = hp.process(rng.nextFloat()) * 0.010f
                        val wet = fdn.process((sat + hiss) * 0.7f)
                        outL[i] = sat * 0.85f + wet * 0.35f
                        outR[i] = sat * 0.85f + fdn.lastWet * 0.35f
                    }
                }

                // 6. KATHARSIS_396
                "resonant_noise" -> {
                    for (i in 0 until frames) {
                        val n = rng.nextFloat()
                        val sw = 0.5f + 0.5f * advanceLfo(0.05f)
                        bp[0].configure(Biquad.Kind.BAND_PASS, 500f + 500f * sw, 3f, 0f)
                        bp[1].configure(Biquad.Kind.BAND_PASS, 1400f - 700f * sw, 3f, 0f)
                        val r1 = bp[0].process(n) * 0.55f
                        val r2 = bp[1].process(n) * 0.45f
                        val tone = osc(0, hz) * 0.20f
                        val bus = r1 + r2 + tone
                        val wet = fdn.process(bus * 0.6f)
                        outL[i] = bus * 0.8f + wet * 0.50f
                        outR[i] = bus * 0.8f + fdn.lastWet * 0.50f
                    }
                }

                // 7. WANDEL_417
                "shepard_drift" -> {
                    val layers = 6
                    val w = FloatArray(layers)
                    for (i in 0 until frames) {
                        sweep += 1f / (24f * srf)
                        if (sweep >= 1f) sweep -= 1f
                        val center = (layers - 1) * 0.5f
                        var norm = 0f
                        for (k in 0 until layers) {
                            var d = (k - sweep) - center
                            while (d > layers / 2f) d -= layers
                            while (d < -layers / 2f) d += layers
                            val ww = exp(-(d * d) / (2f * 1.15f * 1.15f))
                            w[k] = ww
                            norm += ww
                        }
                        var sum = 0f
                        if (norm > 1e-6f) {
                            for (k in 0 until layers) {
                                val f = hz * 0.5f * 2f.pow(k - sweep)
                                sum += osc(k, f) * (w[k] / norm)
                            }
                        }
                        val wet = fdn.process(sum * 0.35f)
                        outL[i] = sum * 0.55f + wet * 0.85f
                        outR[i] = sum * 0.55f + fdn.lastWet * 0.85f
                    }
                }

                // 8. KINETIK_417
                "fm_pad" -> {
                    for (i in 0 until frames) {
                        val modv = osc2(0, hz * 0.5f) * 0.35f
                        phase[0] += (hz + modv * hz * 0.5f) / srf
                        if (phase[0] >= 1f) phase[0] -= 1f
                        val carrier = sin(TWO_PI * phase[0])
                        val pan = 0.5f + 0.5f * advanceLfo(0.06f)
                        val wet = fdn.process(carrier * 0.35f)
                        outL[i] = carrier * (0.55f + 0.35f * pan) + wet * 0.55f
                        outR[i] = carrier * (0.55f + 0.35f * (1f - pan)) + fdn.lastWet * 0.55f
                    }
                }

                // 9. KOSMOS_432
                "harmonic_series" -> {
                    val mult = floatArrayOf(0.25f, 0.5f, 1f, 1.5f)
                    val gains = floatArrayOf(0.30f, 0.34f, 0.42f, 0.20f)
                    for (i in 0 until frames) {
                        var sum = 0f
                        for (k in 0 until 4) sum += osc(k, hz * mult[k]) * gains[k]
                        val warm = tanh(sum * 1.3f) * 0.55f
                        val wet = fdn.process(warm * 0.5f)
                        outL[i] = warm * 0.9f + wet * 0.40f
                        outR[i] = warm * 0.9f + fdn.lastWet * 0.40f
                    }
                }

                // 10. SOLARIS_528
                "shimmer_fdn" -> {
                    fdn.shimmer = 0.30f
                    val mult = floatArrayOf(1f, 0.5f, 1.5f)
                    val gains = floatArrayOf(0.40f, 0.26f, 0.16f)
                    for (i in 0 until frames) {
                        var sum = 0f
                        for (k in 0 until 3) sum += osc(k, hz * mult[k]) * gains[k]
                        val wet = fdn.process(sum * 0.45f)
                        outL[i] = sum * 0.75f + wet * 0.70f
                        outR[i] = sum * 0.75f + fdn.lastWet * 0.70f
                    }
                }

                // 11. SMARAGD_528
                "detune_cluster" -> {
                    val det = floatArrayOf(0.9993f, 1.0f, 1.0007f)
                    val vowels = arrayOf(
                        floatArrayOf(730f, 1090f, 2440f),
                        floatArrayOf(530f, 1840f, 2480f),
                        floatArrayOf(320f, 800f, 2300f)
                    )
                    for (i in 0 until frames) {
                        val morph = advanceLfo(0.035f)
                        val idx = ((0.5f + 0.5f * morph) * 2.999f).toInt().coerceIn(0, 2)
                        formants.set(srf, vowels[idx])
                        var sum = 0f
                        for (k in 0 until 3) sum += osc(k, hz * det[k]) * 0.30f
                        val v = formants.process(sum)
                        val wet = fdn.process(v * 0.5f)
                        outL[i] = v * 0.9f + wet * 0.55f
                        outR[i] = v * 0.9f + fdn.lastWet * 0.55f
                    }
                }

                // 12. LICHTVEKTOR_528
                "stereo_detune" -> {
                    for (i in 0 until frames) {
                        if (cooldown == 0) {
                            envTarget[0] = 0.10f + rng.nextUnit() * 0.06f
                            envRate[0] = 1f / (3f * srf)
                            cooldown = (srf * (4f + rng.nextUnit() * 5f)).toInt()
                        } else {
                            cooldown--
                        }
                        if (env[0] < envTarget[0]) {
                            env[0] = minOf(env[0] + envRate[0] * 1.5f, envTarget[0])
                        } else {
                            env[0] = maxOf(0f, env[0] - envRate[0] * 0.5f)
                        }
                        val l = osc(0, hz)
                        val r = osc(1, hz * 1.00076f)
                        val ping = osc(2, hz * 2.0f) * env[0]
                        val wet = fdn.process((l + r) * 0.25f + ping * 0.4f)
                        outL[i] = l * 0.55f + ping * 0.5f + wet * 0.60f
                        outR[i] = r * 0.55f + ping * 0.5f + fdn.lastWet * 0.60f
                    }
                }

                // 13. RESONANZ_639
                "bilateral_pendulum" -> {
                    for (i in 0 until frames) {
                        val pan = 0.5f + 0.5f * advanceLfo(0.08f)
                        val a = osc(0, hz) * 0.38f
                        val b = osc(1, hz * 0.5f) * 0.30f
                        val pad = osc(2, hz * 1.25f) * 0.14f
                        val bus = a + b + pad
                        val wet = fdn.process(bus * 0.5f)
                        outL[i] = bus * (0.55f + 0.40f * pan) + wet * 0.45f
                        outR[i] = bus * (0.55f + 0.40f * (1f - pan)) + fdn.lastWet * 0.45f
                    }
                }

                // 14. HARMONIE_639
                "karplus_cloud" -> {
                    val scale = floatArrayOf(1f, 1.25f, 1.5f, 2f)
                    for (i in 0 until frames) {
                        if (cooldown == 0) {
                            val v = (rng.nextU64() and 3L).toInt()
                            envTarget[v] = 0.14f + rng.nextUnit() * 0.08f
                            envRate[v] = 1f / (5f * srf)
                            cooldown = (srf * (2.5f + rng.nextUnit() * 3.5f)).toInt()
                        } else {
                            cooldown--
                        }
                        var sum = 0f
                        for (k in 0 until 4) {
                            if (env[k] < envTarget[k]) {
                                env[k] = minOf(env[k] + envRate[k] * 1.4f, envTarget[k])
                            } else {
                                env[k] = maxOf(0f, env[k] - envRate[k] * 0.55f)
                            }
                            if (env[k] <= 0.0001f) continue
                            val s = osc(k, hz * scale[k])
                            sum += (s + phase2[k] * 0.5f) * env[k]
                            phase2[k] += (s - phase2[k]) * 0.25f
                        }
                        val wet = fdn.process(sum * 0.5f)
                        outL[i] = sum * 0.7f + wet * 0.75f
                        outR[i] = sum * 0.7f + fdn.lastWet * 0.75f
                    }
                }

                // 15. PRISMA_741
                "resonant_sweep" -> {
                    for (i in 0 until frames) {
                        val sw = 0.5f + 0.5f * advanceLfo(0.07f)
                        bp[0].configure(Biquad.Kind.BAND_PASS, 800f + 1600f * sw, 6f, 0f)
                        val a = osc(0, hz) * 0.34f
                        val b = osc(1, hz * 0.5f) * 0.24f
                        val sweepOut = bp[0].process(a + b) * 0.55f
                        val ice = osc(2, hz * 3.0f) * 0.05f
                        val wet = fdn.process(sweepOut + ice)
                        outL[i] = a + b + wet * 0.65f
                        outR[i] = a + b + fdn.lastWet * 0.65f
                    }
                }

                // 16. VAKUUM_741
                "pure_sine" -> {
                    for (i in 0 until frames) {
                        val pure = osc(0, hz) * 0.42f
                        val anchor = osc(1, hz * 0.25f) * 0.22f
                        val bus = pure + anchor
                        val wet = fdn.process(bus * 0.25f)
                        outL[i] = bus * 0.95f + wet * 0.18f
                        outR[i] = bus * 0.95f + fdn.lastWet * 0.18f
                    }
                }

                // 17. AETHER_852
                "formant_breath" -> {
                    val veil = floatArrayOf(600f, 1200f, 2600f)
                    val freqs = FloatArray(3)
                    for (i in 0 until frames) {
                        val breath = advanceLfo(0.015f)
                        for (k in 0 until 3) freqs[k] = veil[k] * (0.85f + 0.30f * breath)
                        formants.set(srf, freqs)
                        val a = osc(0, hz) * 0.34f
                        val b = osc(1, hz * 0.5f) * 0.24f
                        val c = osc(2, hz * 0.25f) * 0.16f
                        val v = formants.process(a + b + c)
                        val wet = fdn.process(v * 0.5f)
                        outL[i] = v * 0.85f + wet * 0.65f
                        outR[i] = v * 0.85f + fdn.lastWet * 0.65f
                    }
                }

                // 18. ASTRAL_852
                "singing_bowl" -> {
                    val partial = floatArrayOf(1f, 2.76f, 5.40f)
                    val gains = floatArrayOf(0.34f, 0.16f, 0.07f)
                    for (k in 0 until 3) {
                        envTarget[k] = gains[k]
                        envRate[k] = 1f / (8f * srf)
                    }
                    for (i in 0 until frames) {
                        if (cooldown == 0) {
                            cooldown = (srf * (7f + rng.nextUnit() * 8f)).toInt()
                            for (k in 0 until 3) env[k] = 0f
                        } else {
                            cooldown--
                        }
                        var sum = 0f
                        for (k in 0 until 3) {
                            if (env[k] < envTarget[k]) {
                                env[k] = minOf(env[k] + envRate[k] * 1.4f, envTarget[k])
                            } else {
                                env[k] = maxOf(0f, env[k] - envRate[k] * 0.35f)
                            }
                            sum += osc(k, hz * partial[k]) * env[k]
                        }
                        val pan = 0.5f + 0.5f * advanceLfo(0.04f)
                        val wet = fdn.process(sum * 0.4f)
                        outL[i] = sum * (0.6f + 0.3f * pan) + wet * 0.70f
                        outR[i] = sum * (0.6f + 0.3f * (1f - pan)) + fdn.lastWet * 0.70f
                    }
                }

                // 19. SINGULARITAET_963
                "cathedral_shimmer" -> {
                    fdn.shimmer = 0.35f
                    lp[0].configure(Biquad.Kind.LOW_PASS, 7500f, 0.707f, 0f)
                    val mult = floatArrayOf(1f, 0.5f, 0.25f)
                    val gains = floatArrayOf(0.36f, 0.24f, 0.14f)
                    for (i in 0 until frames) {
                        var sum = 0f
                        for (k in 0 until 3) sum += osc(k, hz * mult[k]) * gains[k]
                        val air = lp[0].process(sum)
                        val wet = fdn.process(air * 0.45f)
                        outL[i] = air * 0.8f + wet * 0.75f
                        outR[i] = air * 0.8f + fdn.lastWet * 0.75f
                    }
                }

                // 20. PLATIN_963
                "sub_halo" -> {
                    for (i in 0 until frames) {
                        val halo = osc(0, hz) * 0.16f
                        val sub = osc(1, 120.375f) * 0.30f
                        val shimmer = osc(2, hz * 1.5f) * 0.06f
                        val bus = halo + sub + shimmer
                        val wet = fdn.process(bus * 0.3f)
                        outL[i] = bus * 0.9f + wet * 0.45f
                        outR[i] = bus * 0.9f + fdn.lastWet * 0.45f
                    }
                }

                // 21. OM_136
                "cosmic_sub" -> {
                    val mult = floatArrayOf(0.5f, 1f, 2f)
                    val gains = floatArrayOf(0.34f, 0.40f, 0.18f)
                    for (i in 0 until frames) {
                        val breath = 0.5f + 0.5f * advanceLfo(0.02f)
                        var sum = 0f
                        for (k in 0 until 3) sum += osc(k, hz * mult[k]) * gains[k]
                        sum *= 0.70f + 0.30f * breath
                        val wet = fdn.process(sum * 0.5f)
                        outL[i] = sum * 0.85f + wet * 0.55f
                        outR[i] = sum * 0.85f + fdn.lastWet * 0.55f
                    }
                }

                // 22. SCHUMANN_125
                "schumann_harmonics" -> {
                    val mult = floatArrayOf(1f, 2f, 4f)
                    val gains = floatArrayOf(0.40f, 0.22f, 0.10f)
                    fdn.shimmer = 0.12f
                    for (i in 0 until frames) {
                        var sum = 0f
                        for (k in 0 until 3) sum += osc(k, hz * mult[k]) * gains[k]
                        val wet = fdn.process(sum * 0.5f)
                        outL[i] = sum * 0.8f + wet * 0.60f
                        outR[i] = sum * 0.8f + fdn.lastWet * 0.60f
                    }
                }

                // 23. PHI_414
                "phi_cloud" -> {
                    val phi = 1.618034f
                    for (i in 0 until frames) {
                        val a = osc(0, hz) * 0.34f
                        val b = osc(1, hz * phi) * 0.22f
                        val c = osc(2, 256f) * 0.16f
                        val bus = a + b + c
                        val wet = fdn.process(bus * 0.45f)
                        outL[i] = bus * 0.85f + wet * 0.65f
                        outR[i] = bus * 0.85f + fdn.lastWet * 0.65f
                    }
                }

                else -> {
                    // Tritt nie auf: der Generator erzeugt nur bekannte Topologien.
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
        SolfeggioSphereV3.ALL.map { SphereVoice(it, sampleRate) }

    private var current: SolfeggioSphereV3 = SolfeggioSphereV3.VAKUUM_741
    private var pending: SolfeggioSphereV3? = null
    private var fadeFrom: SolfeggioSphereV3 = SolfeggioSphereV3.VAKUUM_741
    private var fadePos = 0
    private var fadeActive = false

    private var targetGain: Float = dbToLin(-14f)
    private var muted = false
    private val gainSmoother = OnePoleSmoother(sampleRate.toFloat(), 20f)

    // Headroom-Bus
    private val busPeakingL = Biquad(sampleRate.toFloat())
    private val busPeakingR = Biquad(sampleRate.toFloat())
    private val busHpL = Biquad(sampleRate.toFloat())
    private val busHpR = Biquad(sampleRate.toFloat())
    private val busLpL = Biquad(sampleRate.toFloat())
    private val busLpR = Biquad(sampleRate.toFloat())

    // Puffer - einmalig, nie wieder allokiert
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
        busLpL.configure(Biquad.Kind.LOW_PASS, 7500f, 0.707f, 0f)
        busLpR.configure(Biquad.Kind.LOW_PASS, 7500f, 0.707f, 0f)
        gainSmoother.snapTo(targetGain)
    }

    // =======================================================================
    // Oeffentliche API
    // =======================================================================

    /** Setzt den Ambient-Pegel in dB. -60 dB = echtes Mute (0.0). */
    fun setAmbientDb(db: Float) {
        val clamped = db.coerceIn(MIN_DB, MAX_DB)
        targetGain = if (clamped <= MIN_DB) 0f else dbToLin(clamped)
        muted = clamped <= MIN_DB
    }

    fun setAmbientMuted(isMuted: Boolean) {
        muted = isMuted
    }

    fun isAmbientMuted(): Boolean = muted

    fun setSphere(sphere: SolfeggioSphereV3) {
        if (sphere == current && pending == null) return
        pending = sphere
    }

    fun currentSphere(): SolfeggioSphereV3 = current

    /**
     * Rendert einen Block. Allocationfrei und lock-frei.
     * `frames` wird auf CHUNK_FRAMES begrenzt.
     */
    fun render(outL: FloatArray, outR: FloatArray, frames: Int) {
        val n = frames.coerceAtMost(CHUNK_FRAMES).coerceAtMost(outL.size).coerceAtMost(outR.size)

        // --- Sphaerenwechsel abholen ---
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

        // --- Sphaere rendern, ggf. mit Crossfade ---
        if (fadeActive) {
            val t = (fadePos.toFloat() / FADE_FRAMES).coerceIn(0f, 1f)
            val wOut = cos(t * HALF_PI)
            val wIn = sin(t * HALF_PI)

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

        // --- Headroom-Bus + Pegel + Soft-Clipping ---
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

    /** Setzt alle Stimmen und den Pegel zurueck. */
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