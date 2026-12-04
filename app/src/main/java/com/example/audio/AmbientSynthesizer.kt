package com.example.audio

import com.example.model.AmbientLayers
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Real-time stereo procedural synthesizer for natural soundscapes and
 * original composed generative ambient music with algorithmic stereo delay/reverb.
 * Zero heap allocations inside processSample() for glitch-free 44.1 kHz playback.
 */
class AmbientSynthesizer(private val sampleRate: Int = 44100) {

    private val twoPi = 2.0 * PI
    private val invSr = 1.0 / sampleRate

    // Fast deterministic Xorshift PRNG (allocation-free)
    private var rngState: Long = 0x5DEECE66DL

    private fun nextWhite(): Double {
        var x = rngState
        x = x xor (x shl 13)
        x = x xor (x ushr 7)
        x = x xor (x shl 17)
        rngState = x
        return ((x ushr 11).toDouble() / (1L shl 53).toDouble()) * 2.0 - 1.0
    }

    // --- Paul Kellet 7-pole Pink Noise (Independent Stereo L & R) ---
    private val pinkL = DoubleArray(7)
    private val pinkR = DoubleArray(7)

    /// Naiver Sägezahn aus einer Phase im Bereich 0..2π (Ausgabe -1..1).
    /// Trägt das Analog-Pad der Blade-Runner-Fläche.
    private fun sawOsc(phase: Double): Double {
        val t = phase / twoPi
        return 2.0 * (t - kotlin.math.floor(t + 0.5))
    }

    private fun nextPink(state: DoubleArray): Double {
        val white = nextWhite()
        state[0] = 0.99886 * state[0] + white * 0.0555179
        state[1] = 0.99332 * state[1] + white * 0.0750759
        state[2] = 0.96900 * state[2] + white * 0.1538520
        state[3] = 0.86650 * state[3] + white * 0.3104856
        state[4] = 0.55000 * state[4] + white * 0.5329522
        state[5] = -0.7616 * state[5] - white * 0.0168980
        val out = (state[0] + state[1] + state[2] + state[3] + state[4] + state[5] + state[6] + white * 0.5362) * 0.11
        state[6] = white * 0.115926
        return out
    }

    // --- Warm Brown Noise (Stereo) ---
    private var brownL = 0.0
    private var brownR = 0.0
    private var brownDcL = 0.0
    private var brownDcR = 0.0

    // --- Ocean Surf Filter & LFO ---
    private var oceanPhase1 = 0.0
    private var oceanPhase2 = 1.7
    private var oceanLpL = 0.0
    private var oceanLpR = 0.0

    // --- Gentle Rain + Micro Droplets ---
    private var rainLpL = 0.0
    private var rainLpR = 0.0
    private var rainHpL = 0.0
    private var rainHpR = 0.0
    private var dropEnvL = 0.0
    private var dropEnvR = 0.0
    private var dropPhaseL = 0.0
    private var dropPhaseR = 0.0
    private var dropFreqL = 1800.0
    private var dropFreqR = 2400.0

    // --- Forest Wind (Dual Resonant State-Variable Bandpass Filters) ---
    private var windLfo1 = 0.0
    private var windLfo2 = 2.1
    private var windLowL = 0.0
    private var windBandL = 0.0
    private var windLowR = 0.0
    private var windBandR = 0.0

    // --- Warm Hearth / Campfire ---
    private var fireRumbleL = 0.0
    private var fireRumbleR = 0.0
    private var crackleEnvL = 0.0
    private var crackleEnvR = 0.0
    private var fireLfo = 0.0

    // --- Original Composed Music #1: Sphärenklang (Celestial Lydian Pad) ---
    // 4 chords x 5 voices (C2-G2-D3-E3-B3 -> F2-C3-G3-A3-E4 -> A2-E3-B3-C4-G4 -> G2-D3-A3-B3-E4)
    private val padChords = arrayOf(
        doubleArrayOf(65.41, 98.00, 146.83, 164.81, 246.94),
        doubleArrayOf(87.31, 130.81, 196.00, 220.00, 329.63),
        doubleArrayOf(110.00, 164.81, 246.94, 261.63, 392.00),
        doubleArrayOf(98.00, 146.83, 220.00, 246.94, 329.63)
    )
    private val padPhasesL = DoubleArray(5)
    private val padPhasesR = DoubleArray(5)
    private val padCurFreqs = doubleArrayOf(65.41, 98.00, 146.83, 164.81, 246.94)
    private var padChordTimer = 0.0
    private var padChordIndex = 0
    private var padBreathPhase = 0.0

    // --- Original Composed Music #2: Äther-Harfe (Pentatonic Meditative Harp) ---
    // C Major / A Minor Pentatonic ethereal notes
    private val harpScale = doubleArrayOf(
        261.63, 293.66, 329.63, 392.00, 440.00,
        523.25, 587.33, 659.25, 783.99, 880.00
    )
    private val harpMelodyPattern = intArrayOf(0, 2, 4, 5, 7, 4, 3, 5, 2, 6, 4, 8, 5, 3, 1, 4)
    private val maxHarpVoices = 4
    private val harpFreq = DoubleArray(maxHarpVoices)
    private val harpPhase = DoubleArray(maxHarpVoices)
    private val harpEnv = DoubleArray(maxHarpVoices)
    private val harpAge = DoubleArray(maxHarpVoices)
    private val harpPan = DoubleArray(maxHarpVoices)
    private var harpNextVoice = 0
    private var harpNoteTimer = 0.8
    private var harpStepIdx = 0

    // --- Original Composed Music #3: Tempel-Klangschalen (Tibetan Bowl Ensemble) ---
    private val bowlFundamentals = doubleArrayOf(136.1, 174.0, 204.15, 256.0, 285.0)
    private var bowlTimer = 1.5
    private var bowlIndex = 0
    private var bowlFundFreq = 136.1
    private var bowlEnv = 0.0
    private var bowlAge = 0.0
    private var bowlPhase1 = 0.0
    private var bowlPhase2 = 0.0
    private var bowlPhase3 = 0.0
    private var bowlShimmerPhase = 0.0
    private var bowlPan = 0.0

    // --- Original Composed Music #4: Tiefen-Drone (Carrier-Locked Harmonic Drone) ---
    private var dronePhaseRoot = 0.0
    private var dronePhaseFifth = 0.0
    private var dronePhaseSub = 0.0
    private var dronePhaseDetune = 0.0
    private var droneLfo = 0.0

    // --- Zusätzliche Drone-Klangwelten ---
    // 5) Deep Space Drone (zwei Subbass-Oszillatoren + Rausch-Sweep)
    private var spacePh1 = 0.0
    private var spacePh2 = 0.0
    private var spaceLpL = 0.0
    private var spaceLpR = 0.0
    // 6) Tibetan Monochord (gestrichene Saite)
    private val monPhases = DoubleArray(5)
    private var monBow = 0.0
    private var monLfo = 0.0
    // 7) Cathedral Organ (sechs Register + Tremolo)
    private val organRegs = doubleArrayOf(65.41, 130.81, 196.0, 261.63, 392.0, 523.25)
    private val organPhases = DoubleArray(6)
    private var organTrem = 0.0
    // 8) Deep Gong (inharmonische Teiltöne mit Langnachhall)
    private val gongMults = doubleArrayOf(1.0, 1.41, 2.09, 2.93, 4.11)
    private val gongPhases = DoubleArray(5)
    private var gongEnv = 0.0
    private var gongTimer = 6.0
    // 9) Choir Drone (vokalartige Partiale mit Vibrato)
    private val choirPhases = DoubleArray(5)
    private var choirVib = 0.0
    // 10) Crystal Shimmer (hohe Teiltöne, zufällige Amplitudenmodulation)
    private val crystalPartials = doubleArrayOf(1046.5, 1318.5, 1568.0, 2093.0, 2637.0, 3136.0)
    private val crystalPhases = DoubleArray(6)
    private val crystalAmp = DoubleArray(6)
    private var crystalTimer = 0.5

    // 11) Blade Runner / Cyberpunk (detunetes Analog-Pad + Filter-Sweep + Sub + Glocken)
    private val cpChords = arrayOf(
        doubleArrayOf(73.42, 146.83, 174.61, 220.00, 261.63, 329.63),
        doubleArrayOf(58.27, 116.54, 146.83, 174.61, 220.00, 261.63),
        doubleArrayOf(49.00, 98.00, 116.54, 146.83, 174.61, 220.00),
        doubleArrayOf(55.00, 110.00, 130.81, 164.81, 196.00, 246.94)
    )
    private val cpWeights = doubleArrayOf(0.30, 0.24, 0.18, 0.13, 0.09, 0.06)
    private val cpPhaseL = DoubleArray(6)
    private val cpPhaseR = DoubleArray(6)
    private val cpFreqs = doubleArrayOf(73.42, 146.83, 174.61, 220.00, 261.63, 329.63)
    private var cpLpL = 0.0
    private var cpLpR = 0.0
    private var cpLfo = 0.0
    private var cpTimer = 0.0
    private var cpIndex = 0
    private var cpSubPhase = 0.0
    private val cpBellNotes = doubleArrayOf(880.0, 1046.5, 1318.5, 1568.0, 2093.0)
    private val cpBellPhase = DoubleArray(3)
    private val cpBellEnv = DoubleArray(3)
    private val cpBellFreq = doubleArrayOf(1760.0, 1760.0, 1760.0)
    private val cpBellPan = doubleArrayOf(0.3, 0.6, 0.8)
    private var cpBellTimer = 1.5

    // --- Lush Stereo Algorithmic Ping-Pong Reverb / Delay Bus ---
    private val delayLenL = (sampleRate * 0.297).toInt()
    private val delayLenR = (sampleRate * 0.419).toInt()
    private val delayBufL = FloatArray(delayLenL)
    private val delayBufR = FloatArray(delayLenR)
    private var delayIdxL = 0
    private var delayIdxR = 0
    private var delayLpL = 0.0
    private var delayLpR = 0.0

    // Smoothed layer gains (click-free slider movement)
    private var smOcean = 0.0
    private var smRain = 0.0
    private var smWind = 0.0
    private var smFire = 0.0
    private var smPink = 0.0
    private var smBrown = 0.0
    private var smPad = 0.0
    private var smHarp = 0.0
    private var smBowls = 0.0
    private var smDrone = 0.0
    private var smSpace = 0.0
    private var smMonochord = 0.0
    private var smOrgan = 0.0
    private var smGong = 0.0
    private var smChoir = 0.0
    private var smCrystal = 0.0
    private var smCyberpunk = 0.0

    // Output holder (avoids Pair allocation)
    var outL: Double = 0.0
        private set
    var outR: Double = 0.0
        private set

    fun processSample(layers: AmbientLayers, carrierHz: Double) {
        val alpha = 0.0015
        smOcean += (layers.ocean - smOcean) * alpha
        smRain += (layers.rain - smRain) * alpha
        smWind += (layers.wind - smWind) * alpha
        smFire += (layers.fire - smFire) * alpha
        smPink += (layers.pinkNoise - smPink) * alpha
        smBrown += (layers.brownNoise - smBrown) * alpha
        smPad += (layers.celestialPad - smPad) * alpha
        smHarp += (layers.aetherHarp - smHarp) * alpha
        smBowls += (layers.templeBowls - smBowls) * alpha
        smDrone += (layers.harmonicDrone - smDrone) * alpha
        smSpace += (layers.spaceDrone - smSpace) * alpha
        smMonochord += (layers.monochord - smMonochord) * alpha
        smOrgan += (layers.cathedralOrgan - smOrgan) * alpha
        smGong += (layers.deepGong - smGong) * alpha
        smChoir += (layers.choirDrone - smChoir) * alpha
        smCrystal += (layers.crystal - smCrystal) * alpha
        smCyberpunk += (layers.cyberpunk - smCyberpunk) * alpha

        var dryL = 0.0
        var dryR = 0.0
        var wetSendL = 0.0
        var wetSendR = 0.0

        val needPink = smPink > 0.0005 || smOcean > 0.0005 || smRain > 0.0005 || smWind > 0.0005 || smFire > 0.0005
        val pL = if (needPink) nextPink(pinkL) else 0.0
        val pR = if (needPink) nextPink(pinkR) else 0.0

        // 1. Pink Noise (Studio-warm velvet)
        if (smPink > 0.0005) {
            dryL += pL * smPink * 0.42
            dryR += pR * smPink * 0.42
        }

        // 2. Brown Noise (Deep soothing Brownian noise)
        if (smBrown > 0.0005) {
            val wL = nextWhite()
            val wR = nextWhite()
            brownL = (brownL + 0.028 * wL) * 0.9965
            brownR = (brownR + 0.028 * wR) * 0.9965
            // Gentle DC blocker
            brownDcL += (brownL - brownDcL) * 0.0015
            brownDcR += (brownR - brownDcR) * 0.0015
            val bL = (brownL - brownDcL) * 1.9
            val bR = (brownR - brownDcR) * 1.9
            dryL += bL * smBrown * 0.55
            dryR += bR * smBrown * 0.55
        }

        // 3. Ocean Waves (Asymmetric dual-LFO rolling surf with stereo wash)
        if (smOcean > 0.0005) {
            oceanPhase1 += twoPi * 0.095 * invSr
            if (oceanPhase1 >= twoPi) oceanPhase1 -= twoPi
            oceanPhase2 += twoPi * 0.061 * invSr
            if (oceanPhase2 >= twoPi) oceanPhase2 -= twoPi

            val swell = 0.5 + 0.35 * sin(oceanPhase1) + 0.15 * sin(oceanPhase2)
            val shapedSwell = swell * swell // natural ocean crest envelope
            val cutoff = 0.015 + shapedSwell * 0.14
            oceanLpL += (pL - oceanLpL) * cutoff
            oceanLpR += (pR - oceanLpR) * (cutoff * 0.96)

            val stereoPan = 0.5 + 0.22 * sin(oceanPhase2 * 0.7)
            val gain = smOcean * (0.35 + shapedSwell * 0.95)
            dryL += oceanLpL * gain * (1.2 - stereoPan * 0.4)
            dryR += oceanLpR * gain * (0.8 + stereoPan * 0.4)
        }

        // 4. Gentle Night Rain (Filtered stereo drizzle + stochastic micro-droplets)
        if (smRain > 0.0005) {
            val wL = nextWhite()
            val wR = nextWhite()
            rainLpL += (wL - rainLpL) * 0.22
            rainLpR += (wR - rainLpR) * 0.22
            rainHpL += (rainLpL - rainHpL) * 0.035
            rainHpR += (rainLpR - rainHpR) * 0.035
            val bedL = (rainLpL - rainHpL) * 0.42 + pL * 0.22
            val bedR = (rainLpR - rainHpR) * 0.42 + pR * 0.22

            // Random raindrop triggers
            val rDrop = nextWhite()
            if (rDrop > 0.99915 && dropEnvL < 0.05) {
                dropEnvL = 0.28 + 0.25 * (rDrop - 0.99915) * 1000.0
                dropFreqL = 1400.0 + (nextWhite() + 1.0) * 1300.0
            } else if (rDrop < -0.99915 && dropEnvR < 0.05) {
                dropEnvR = 0.28 + 0.25 * (-0.99915 - rDrop) * 1000.0
                dropFreqR = 1400.0 + (nextWhite() + 1.0) * 1300.0
            }
            var dL = 0.0
            var dR = 0.0
            if (dropEnvL > 0.0005) {
                dropPhaseL += twoPi * dropFreqL * invSr
                dL = sin(dropPhaseL) * dropEnvL * 0.35
                dropEnvL *= 0.994
            }
            if (dropEnvR > 0.0005) {
                dropPhaseR += twoPi * dropFreqR * invSr
                dR = sin(dropPhaseR) * dropEnvR * 0.35
                dropEnvR *= 0.994
            }
            dryL += (bedL + dL) * smRain * 0.65
            dryR += (bedR + dR) * smRain * 0.65
            wetSendL += dL * smRain * 0.25
            wetSendR += dR * smRain * 0.25
        }

        // 5. Forest Wind (Dual sweeping resonant bandpass filters)
        if (smWind > 0.0005) {
            windLfo1 += twoPi * 0.075 * invSr
            if (windLfo1 >= twoPi) windLfo1 -= twoPi
            windLfo2 += twoPi * 0.115 * invSr
            if (windLfo2 >= twoPi) windLfo2 -= twoPi

            val fL = 0.025 + (0.5 + 0.5 * sin(windLfo1)) * 0.07
            val fR = 0.025 + (0.5 + 0.5 * sin(windLfo2)) * 0.07
            val q = 0.32
            val highL = pL - windLowL - q * windBandL
            windBandL += fL * highL
            windLowL += fL * windBandL

            val highR = pR - windLowR - q * windBandR
            windBandR += fR * highR
            windLowR += fR * windBandR

            val gustL = 0.45 + 0.55 * (0.5 + 0.5 * sin(windLfo1 * 0.6))
            val gustR = 0.45 + 0.55 * (0.5 + 0.5 * sin(windLfo2 * 0.6))
            dryL += windBandL * smWind * gustL * 0.65
            dryR += windBandR * smWind * gustR * 0.65
        }

        // 6. Warm Hearth / Campfire (Low rumble + organic crackles)
        if (smFire > 0.0005) {
            fireLfo += twoPi * 0.23 * invSr
            if (fireLfo >= twoPi) fireLfo -= twoPi
            fireRumbleL += (pL - fireRumbleL) * 0.028
            fireRumbleR += (pR - fireRumbleR) * 0.028

            val spark = nextWhite()
            if (spark > 0.99935) {
                crackleEnvL = 0.65
            } else if (spark < -0.99935) {
                crackleEnvR = 0.65
            }
            val crkL = if (crackleEnvL > 0.001) {
                val v = nextWhite() * crackleEnvL
                crackleEnvL *= 0.965
                v
            } else 0.0
            val crkR = if (crackleEnvR > 0.001) {
                val v = nextWhite() * crackleEnvR
                crackleEnvR *= 0.965
                v
            } else 0.0

            val flicker = 0.78 + 0.22 * sin(fireLfo)
            dryL += (fireRumbleL * 1.15 * flicker + crkL * 0.32) * smFire * 0.7
            dryR += (fireRumbleR * 1.15 * flicker + crkR * 0.32) * smFire * 0.7
        }

        // 7. ORIGINAL COMPOSED MUSIC #1: Sphärenklang (Celestial Lydian Pad)
        if (smPad > 0.0005) {
            padChordTimer += invSr
            if (padChordTimer >= 12.0) {
                padChordTimer = 0.0
                padChordIndex = (padChordIndex + 1) % padChords.size
            }
            padBreathPhase += twoPi * 0.08 * invSr
            if (padBreathPhase >= twoPi) padBreathPhase -= twoPi
            val breath = 0.78 + 0.22 * sin(padBreathPhase)

            val targetChord = padChords[padChordIndex]
            var sumL = 0.0
            var sumR = 0.0
            for (v in 0 until 5) {
                // Silky portamento chord glide over ~1.8s
                padCurFreqs[v] += (targetChord[v] - padCurFreqs[v]) * 0.000045
                val f = padCurFreqs[v]
                val detune = 0.22 + v * 0.08
                padPhasesL[v] += twoPi * (f - detune) * invSr
                padPhasesR[v] += twoPi * (f + detune) * invSr
                if (padPhasesL[v] >= twoPi) padPhasesL[v] -= twoPi
                if (padPhasesR[v] >= twoPi) padPhasesR[v] -= twoPi

                // Warm sine + soft 2nd harmonic sheen
                val wL = sin(padPhasesL[v]) * 0.85 + sin(padPhasesL[v] * 2.0) * 0.15
                val wR = sin(padPhasesR[v]) * 0.85 + sin(padPhasesR[v] * 2.0) * 0.15
                val weight = if (v == 0) 0.28 else 0.18
                sumL += wL * weight
                sumR += wR * weight
            }
            val pOutL = sumL * breath * smPad * 0.45
            val pOutR = sumR * breath * smPad * 0.45
            dryL += pOutL * 0.65
            dryR += pOutR * 0.65
            wetSendL += pOutL * 0.55
            wetSendR += pOutR * 0.55
        }

        // 8. ORIGINAL COMPOSED MUSIC #2: Äther-Harfe (Pentatonic Meditative Harp)
        if (smHarp > 0.0005) {
            harpNoteTimer -= invSr
            if (harpNoteTimer <= 0.0) {
                val noteIdx = harpMelodyPattern[harpStepIdx % harpMelodyPattern.size]
                harpStepIdx++
                val v = harpNextVoice
                harpNextVoice = (harpNextVoice + 1) % maxHarpVoices
                harpFreq[v] = harpScale[noteIdx]
                harpPhase[v] = 0.0
                harpEnv[v] = 1.0
                harpAge[v] = 0.0
                harpPan[v] = 0.25 + 0.5 * ((noteIdx.toDouble()) / (harpScale.size - 1))
                // Organic breathing spacing between 1.6s and 3.4s
                harpNoteTimer = 1.7 + (nextWhite() + 1.0) * 0.85
            }
            var hL = 0.0
            var hR = 0.0
            for (v in 0 until maxHarpVoices) {
                if (harpEnv[v] > 0.0008) {
                    harpAge[v] += invSr
                    val attack = if (harpAge[v] < 0.025) harpAge[v] / 0.025 else 1.0
                    harpPhase[v] += twoPi * harpFreq[v] * invSr
                    if (harpPhase[v] >= twoPi) harpPhase[v] -= twoPi
                    val sig = (sin(harpPhase[v]) * 0.78 + sin(harpPhase[v] * 2.0) * 0.17 + sin(harpPhase[v] * 3.0) * 0.05) *
                        attack * harpEnv[v]
                    harpEnv[v] *= 0.99993 // ~3.2s warm meditative decay
                    val panR = harpPan[v]
                    val panL = 1.0 - panR
                    hL += sig * panL
                    hR += sig * panR
                }
            }
            val outHarpL = hL * smHarp * 0.26
            val outHarpR = hR * smHarp * 0.26
            dryL += outHarpL * 0.55
            dryR += outHarpR * 0.55
            wetSendL += outHarpL * 0.75
            wetSendR += outHarpR * 0.75
        }

        // 9. ORIGINAL COMPOSED MUSIC #3: Tempel-Klangschalen (Tibetan Bowl Ensemble)
        if (smBowls > 0.0005) {
            bowlTimer -= invSr
            if (bowlTimer <= 0.0) {
                bowlFundFreq = bowlFundamentals[bowlIndex % bowlFundamentals.size]
                bowlIndex++
                bowlEnv = 1.0
                bowlAge = 0.0
                bowlPhase1 = 0.0
                bowlPhase2 = 0.0
                bowlPhase3 = 0.0
                bowlPan = 0.3 + 0.4 * ((bowlIndex % 3) / 2.0)
                bowlTimer = 8.5 + (nextWhite() + 1.0) * 2.5
            }
            if (bowlEnv > 0.0005) {
                bowlAge += invSr
                val attack = if (bowlAge < 0.09) bowlAge / 0.09 else 1.0
                bowlPhase1 += twoPi * bowlFundFreq * invSr
                bowlPhase2 += twoPi * (bowlFundFreq * 2.756) * invSr
                bowlPhase3 += twoPi * (bowlFundFreq * 5.404) * invSr
                bowlShimmerPhase += twoPi * 1.65 * invSr
                if (bowlPhase1 >= twoPi) bowlPhase1 -= twoPi
                if (bowlPhase2 >= twoPi) bowlPhase2 -= twoPi
                if (bowlPhase3 >= twoPi) bowlPhase3 -= twoPi
                if (bowlShimmerPhase >= twoPi) bowlShimmerPhase -= twoPi

                val shimmer = 0.85 + 0.15 * sin(bowlShimmerPhase)
                val overtoneDecay = exp(-bowlAge * 0.55)
                val bowlSig = (
                    sin(bowlPhase1) * 0.72 +
                        sin(bowlPhase2) * 0.22 * overtoneDecay +
                        sin(bowlPhase3) * 0.08 * overtoneDecay * overtoneDecay
                    ) * attack * bowlEnv * shimmer
                bowlEnv *= 0.999972 // ~8-9s long resonant ring

                val bOutL = bowlSig * (1.0 - bowlPan * 0.5) * smBowls * 0.32
                val bOutR = bowlSig * (0.5 + bowlPan * 0.5) * smBowls * 0.32
                dryL += bOutL * 0.65
                dryR += bOutR * 0.65
                wetSendL += bOutL * 0.65
                wetSendR += bOutR * 0.65
            }
        }

        // 10. ORIGINAL COMPOSED MUSIC #4: Tiefen-Drone (Harmonic Carrier-Locked Sub-Drone)
        if (smDrone > 0.0005) {
            // Lock root into comfortable warm bass/baritone octave derived from carrierHz
            var root = carrierHz
            while (root > 160.0) root *= 0.5
            while (root < 55.0) root *= 2.0

            droneLfo += twoPi * 0.055 * invSr
            if (droneLfo >= twoPi) droneLfo -= twoPi
            val swell = 0.82 + 0.18 * sin(droneLfo)

            dronePhaseSub += twoPi * (root * 0.5) * invSr
            dronePhaseRoot += twoPi * root * invSr
            dronePhaseDetune += twoPi * (root + 0.35) * invSr
            dronePhaseFifth += twoPi * (root * 1.498) * invSr
            if (dronePhaseSub >= twoPi) dronePhaseSub -= twoPi
            if (dronePhaseRoot >= twoPi) dronePhaseRoot -= twoPi
            if (dronePhaseDetune >= twoPi) dronePhaseDetune -= twoPi
            if (dronePhaseFifth >= twoPi) dronePhaseFifth -= twoPi

            val dL = (sin(dronePhaseSub) * 0.35 + sin(dronePhaseRoot) * 0.45 + sin(dronePhaseFifth) * 0.22) * swell
            val dR = (sin(dronePhaseSub) * 0.35 + sin(dronePhaseDetune) * 0.45 + sin(dronePhaseFifth) * 0.22) * swell
            val droneL = dL * smDrone * 0.34
            val droneR = dR * smDrone * 0.34
            dryL += droneL * 0.8
            dryR += droneR * 0.8
            wetSendL += droneL * 0.35
            wetSendR += droneR * 0.35
        }

        // 11. Deep Space Drone (Subbass + langsamer Rausch-Sweep)
        if (smSpace > 0.0005) {
            spacePh1 += twoPi * 36.71 * invSr
            spacePh2 += twoPi * 55.0 * invSr
            if (spacePh1 >= twoPi) spacePh1 -= twoPi
            if (spacePh2 >= twoPi) spacePh2 -= twoPi
            val sub = sin(spacePh1) + sin(spacePh2) * 0.55
            spaceLpL += (pL - spaceLpL) * 0.004
            spaceLpR += (pR - spaceLpR) * 0.004
            val sweep = (spaceLpL + spaceLpR) * 0.45
            val sL = (sub / 1.55 + sweep) * smSpace * 0.42
            val sR = (sub / 1.55 + sweep) * smSpace * 0.42
            dryL += sL * 0.85
            dryR += sR * 0.85
            wetSendL += sL * 0.30
            wetSendR += sR * 0.30
        }

        // 12. Tibetan Monochord (gestrichene Saite: Grundton + Obertöne + Bogen)
        if (smMonochord > 0.0005) {
            monLfo += twoPi * 0.18 * invSr
            if (monLfo >= twoPi) monLfo -= twoPi
            var s = 0.0
            for (i in 0 until 5) {
                val mult = (i + 1).toDouble()
                val det = 1.0 + 0.0018 * i
                monPhases[i] += twoPi * 65.41 * mult * det * invSr
                if (monPhases[i] >= twoPi) monPhases[i] -= twoPi
                s += sin(monPhases[i]) / mult
            }
            monBow += (pL - monBow) * 0.012
            val vib = 0.88 + 0.12 * sin(monLfo)
            val v = (s / 2.2) * vib + monBow * 0.5
            val vL = v * smMonochord * 0.40
            val vR = v * smMonochord * 0.40
            dryL += vL
            dryR += vR
            wetSendL += vL * 0.35
            wetSendR += vR * 0.35
        }

        // 13. Cathedral Organ (sechs Register mit Tremolo)
        if (smOrgan > 0.0005) {
            organTrem += twoPi * 0.22 * invSr
            if (organTrem >= twoPi) organTrem -= twoPi
            var s = 0.0
            for (i in 0 until 6) {
                organPhases[i] += twoPi * organRegs[i] * invSr
                if (organPhases[i] >= twoPi) organPhases[i] -= twoPi
                s += sin(organPhases[i]) / (1.4 + i)
            }
            val trem = 0.85 + 0.15 * sin(organTrem)
            val v = (s / 1.9) * trem * smOrgan * 0.46
            dryL += v * 0.7
            dryR += v * 0.7
            wetSendL += v * 0.6
            wetSendR += v * 0.6
        }

        // 14. Deep Gong (inharmonische Teiltöne mit langem Nachhall)
        if (smGong > 0.0005) {
            gongTimer -= invSr
            if (gongTimer <= 0.0) {
                gongEnv = 1.0
                gongTimer = 9.0 + (nextWhite() + 1.0) * 4.0
            }
            var s = 0.0
            for (i in 0 until 5) {
                gongPhases[i] += twoPi * (49.0 * gongMults[i]) * invSr
                if (gongPhases[i] >= twoPi) gongPhases[i] -= twoPi
                s += sin(gongPhases[i]) / (1.0 + i * 0.8)
            }
            gongEnv *= 0.99992
            val v = (s / 2.1) * (0.45 + 0.55 * gongEnv) * smGong * 0.46
            dryL += v * 0.75
            dryR += v * 0.75
            wetSendL += v * 0.55
            wetSendR += v * 0.55
        }

        // 15. Choir Drone (vokalartige Partiale mit Vibrato)
        if (smChoir > 0.0005) {
            choirVib += twoPi * 4.6 * invSr
            if (choirVib >= twoPi) choirVib -= twoPi
            var s = 0.0
            for (i in 0 until 5) {
                val mult = (i + 1).toDouble()
                val det = 1.0 + 0.0022 * (i - 2)
                choirPhases[i] += twoPi * 130.81 * mult * det * invSr
                if (choirPhases[i] >= twoPi) choirPhases[i] -= twoPi
                val w = when (i) {
                    0 -> 1.00
                    1 -> 1.25
                    2 -> 0.75
                    3 -> 0.40
                    else -> 0.22
                }
                s += sin(choirPhases[i]) * w
            }
            val vib = 1.0 + 0.004 * sin(choirVib)
            val v = (s / 3.6) * vib * smChoir * 0.40
            dryL += v * 0.7
            dryR += v * 0.7
            wetSendL += v * 0.65
            wetSendR += v * 0.65
        }

        // 16. Crystal Shimmer (hohe Teiltöne mit zufälliger Amplitudenmodulation)
        if (smCrystal > 0.0005) {
            crystalTimer -= invSr
            if (crystalTimer <= 0.0) {
                crystalTimer = 0.6 + (nextWhite() + 1.0) * 1.1
                val k = ((nextWhite() + 1.0) * 0.5 * 6.0).toInt().coerceIn(0, 5)
                crystalAmp[k] = 0.25 + (nextWhite() + 1.0) * 0.5 * 0.75
            }
            var s = 0.0
            for (i in 0 until 6) {
                crystalPhases[i] += twoPi * crystalPartials[i] * invSr
                if (crystalPhases[i] >= twoPi) crystalPhases[i] -= twoPi
                crystalAmp[i] *= 0.99985
                s += sin(crystalPhases[i]) * crystalAmp[i]
            }
            val v = (s / 2.4) * smCrystal * 0.30
            dryL += v * 0.75
            dryR += v * 0.75
            wetSendL += v * 0.85
            wetSendR += v * 0.85
        }

        // 17. Blade Runner / Cyberpunk (Analog-Pad + Filter-Sweep + Sub + Glocken)
        if (smCyberpunk > 0.0005) {
            cpTimer += invSr
            if (cpTimer >= 14.0) {
                cpTimer = 0.0
                cpIndex = (cpIndex + 1) % cpChords.size
            }
            val target = cpChords[cpIndex]

            var sL = 0.0
            var sR = 0.0
            for (v in 0 until 6) {
                cpFreqs[v] += (target[v] - cpFreqs[v]) * 0.00005
                val f = cpFreqs[v]
                val det = 0.6 + v * 0.22
                cpPhaseL[v] += twoPi * (f - det) * invSr
                cpPhaseR[v] += twoPi * (f + det) * invSr
                if (cpPhaseL[v] >= twoPi) cpPhaseL[v] -= twoPi
                if (cpPhaseR[v] >= twoPi) cpPhaseR[v] -= twoPi
                sL += sawOsc(cpPhaseL[v]) * cpWeights[v]
                sR += sawOsc(cpPhaseR[v]) * cpWeights[v]
            }

            cpLfo += twoPi * 0.045 * invSr
            if (cpLfo >= twoPi) cpLfo -= twoPi
            val sweep = 0.5 + 0.5 * sin(cpLfo)
            val cutoff = 0.0022 + 0.020 * sweep * sweep
            cpLpL += (sL - cpLpL) * cutoff
            cpLpR += (sR - cpLpR) * cutoff

            val root = target[0] * 0.5
            cpSubPhase += twoPi * root * invSr
            if (cpSubPhase >= twoPi) cpSubPhase -= twoPi
            val sub = sin(cpSubPhase) * (0.55 + 0.45 * sweep)

            cpBellTimer -= invSr
            if (cpBellTimer <= 0.0) {
                cpBellTimer = 2.5 + (nextWhite() + 1.0) * 2.5
                val k = ((nextWhite() + 1.0) * 0.5 * 3.0).toInt().coerceIn(0, 2)
                val n = ((nextWhite() + 1.0) * 0.5 * 5.0).toInt().coerceIn(0, 4)
                cpBellPhase[k] = 0.0
                cpBellEnv[k] = 1.0
                cpBellFreq[k] = cpBellNotes[n]
                cpBellPan[k] = (nextWhite() + 1.0) * 0.4
            }
            var bL = 0.0
            var bR = 0.0
            for (k in 0 until 3) {
                if (cpBellEnv[k] > 0.0005) {
                    cpBellPhase[k] += twoPi * cpBellFreq[k] * invSr
                    if (cpBellPhase[k] >= twoPi) cpBellPhase[k] -= twoPi
                    val bs = sin(cpBellPhase[k]) * cpBellEnv[k]
                    cpBellEnv[k] *= 0.99990
                    val p = cpBellPan[k]
                    bL += bs * (1.0 - p)
                    bR += bs * p
                }
            }

            val hiss = pL * 0.10 * (0.6 + 0.4 * sweep)
            val padL = cpLpL * 0.85 + sub * 0.30 + bL * 0.09 + hiss
            val padR = cpLpR * 0.85 + sub * 0.30 + bR * 0.09 + hiss * 0.9
            val outLv = padL * smCyberpunk
            val outRv = padR * smCyberpunk
            dryL += outLv * 0.85
            dryR += outRv * 0.85
            wetSendL += outLv * 0.45
            wetSendR += outRv * 0.45
        }

        // --- Stereo Ping-Pong Algorithmic Reverb / Delay Bus ---
        val tapL = delayBufL[delayIdxL].toDouble()
        val tapR = delayBufR[delayIdxR].toDouble()
        delayLpL += (tapL - delayLpL) * 0.32
        delayLpR += (tapR - delayLpR) * 0.32

        delayBufL[delayIdxL] = (wetSendL + delayLpR * 0.54).toFloat()
        delayBufR[delayIdxR] = (wetSendR + delayLpL * 0.54).toFloat()
        delayIdxL++
        if (delayIdxL >= delayLenL) delayIdxL = 0
        delayIdxR++
        if (delayIdxR >= delayLenR) delayIdxR = 0

        outL = dryL + delayLpL * 0.55
        outR = dryR + delayLpR * 0.55
    }
}
