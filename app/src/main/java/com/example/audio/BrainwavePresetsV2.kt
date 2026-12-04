package com.example.audio

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow

/**
 * BrainwavePresetsV2
 * ===========================================================================
 * All-in-One-Expansion-Suite (Vol. 2) - 15 mehrphasige Brainwave-Presets.
 *
 * Gegenstueck zu `src/presets_v2.rs` (Rust). Datenmodell und Rampen-Evaluator
 * sind wortgleich gespiegelt, damit Android und Desktop exakt dieselbe
 * Frequenzkurve fahren.
 *
 * Jedes Preset besteht aus mehreren [PresetPhase]n. [BrainwavePreset.evaluatePhase]
 * berechnet zu einem beliebigen Zeitpunkt die aktuelle Schwebungs- und
 * Traegerfrequenz - inklusive der gewaehlten Rampenkurve.
 */

// ===========================================================================
// Aufzaehlungen
// ===========================================================================

/** Entrainment-Methode. */
enum class EntrainmentMethodV2(val displayName: String, val displayNameEn: String) {
    BINAURAL("Binaural", "Binaural"),
    ISOCHRONIC("Isochron", "Isochronic"),
    MONAURAL("Monaural", "Monaural"),
    BILATERAL_3D("Bilateral 3D", "Bilateral 3D"),
    HYBRID("Hybrid", "Hybrid");

    fun label(useEnglish: Boolean): String = if (useEnglish) displayNameEn else displayName
}

/** Traegerwellenform. */
enum class CarrierWaveV2(val displayName: String, val displayNameEn: String) {
    SINE("Sinus", "Sine"),
    TRIANGLE("Dreieck", "Triangle"),
    SOFT_SAW("Sanfte Saege", "Soft saw"),
    HARMONIC_WARM("Harmonisch warm", "Harmonic warm");

    fun label(useEnglish: Boolean): String = if (useEnglish) displayNameEn else displayName
}

/** Kurve, mit der eine Phase von Start- zu Endfrequenz gleitet. */
enum class RampCurveV2 {
    /** Gleichmaessiger Anstieg. */
    LINEAR,

    /** Weich anlaufend und auslaufend (3t^2 - 2t^3). */
    SMOOTH_STEP,

    /** Traege anlaufend, dann stark zunehmend. */
    EXPONENTIAL;

    /**
     * Bildet die normierte Zeit `t` (0..1) auf den Kurvenwert (0..1) ab.
     */
    fun shape(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return when (this) {
            LINEAR -> x
            SMOOTH_STEP -> x * x * (3f - 2f * x)
            EXPONENTIAL -> {
                // (e^x - 1) / (e - 1) : bei 0 -> 0, bei 1 -> 1
                val e = 2.7182817f
                (e.pow(x) - 1f) / (e - 1f)
            }
        }
    }
}

// ===========================================================================
// Datenmodell
// ===========================================================================

/**
 * Eine Phase eines Presets.
 *
 * @param name Anzeigename der Phase
 * @param durationMinutes Dauer in Minuten
 * @param startBeatHz Schwebungsfrequenz am Phasenanfang
 * @param endBeatHz Schwebungsfrequenz am Phasenende
 * @param carrierHz Traegerfrequenz waehrend dieser Phase
 * @param rampCurve Kurve des Frequenzverlaufs
 */
data class PresetPhase(
    val name: String,
    val durationMinutes: Float,
    val startBeatHz: Float,
    val endBeatHz: Float,
    val carrierHz: Float,
    val rampCurve: RampCurveV2
) {
    val durationSeconds: Float get() = durationMinutes * 60f
}

/** Ergebnis einer Auswertung: aktuelle Schwebung und Traegerfrequenz. */
data class BeatCarrier(
    val beatHz: Float,
    val carrierHz: Float
)

/**
 * Ein vollstaendiges mehrphasiges Brainwave-Preset.
 */
data class BrainwavePreset(
    val id: String,
    val title: String,
    /** Prägnanter deutscher Kurztext für UI-Karten (max. 60 Zeichen). */
    val tagline: String = "",
    /** Englischer Kurztext für UI-Karten (max. 60 Zeichen). */
    val taglineEn: String = "",
    val category: String,
    val description: String,
    /** Englischer Titel für Karten und Listen. */
    val titleEn: String = "",
    /** Englische Beschreibung. */
    val descriptionEn: String = "",
    val method: EntrainmentMethodV2,
    val carrierWave: CarrierWaveV2,
    val totalMinutes: Float,
    val recommendedAmbient: AmbientWorldV2,
    val defaultAmbientDb: Float,
    val phases: List<PresetPhase>
) {
    init {
        require(phases.isNotEmpty()) { "Preset $id hat keine Phasen" }
        val sum = phases.sumOf { it.durationMinutes.toDouble() }.toFloat()
        require(abs(sum - totalMinutes) < 0.01f) {
            "Preset $id: Phasensumme $sum Min weicht von totalMinutes $totalMinutes ab"
        }
        require(tagline.length <= 60) {
            "Preset $id: tagline ist ${tagline.length} Zeichen lang (max. 60)"
        }
    }

    /** Gesamtdauer in Sekunden. */
    val totalSeconds: Float get() = totalMinutes * 60f

    /** Index der aktuell laufenden Phase (-1 vor dem Start, phases.size nach dem Ende). */
    fun phaseIndexAt(elapsedSec: Float): Int {
        if (elapsedSec <= 0f) return 0
        var acc = 0f
        for (i in phases.indices) {
            acc += phases[i].durationSeconds
            if (elapsedSec < acc) return i
        }
        return phases.size - 1
    }

    /**
     * Berechnet die Frequenzlage zum Zeitpunkt `elapsedSec`.
     *
     * Vor dem Start gilt der Anfang der ersten Phase, nach dem Ende das Ende der
     * letzten Phase. Innerhalb einer Phase wird zwischen Start- und Endwert nach
     * der jeweiligen [RampCurveV2] interpoliert.
     */
    fun evaluatePhase(elapsedSec: Float): BeatCarrier {
        if (elapsedSec <= 0f) {
            val p = phases.first()
            return BeatCarrier(p.startBeatHz, p.carrierHz)
        }
        var acc = 0f
        for (p in phases) {
            val dur = p.durationSeconds
            if (elapsedSec < acc + dur) {
                val t = if (dur <= 0f) 1f else (elapsedSec - acc) / dur
                val k = p.rampCurve.shape(t)
                return BeatCarrier(
                    p.startBeatHz + (p.endBeatHz - p.startBeatHz) * k,
                    p.carrierHz
                )
            }
            acc += dur
        }
        val last = phases.last()
        return BeatCarrier(last.endBeatHz, last.carrierHz)
    }

    /** Nur die Schwebungsfrequenz. */
    fun beatAt(elapsedSec: Float): Float = evaluatePhase(elapsedSec).beatHz

    /** Nur die Traegerfrequenz. */
    fun carrierAt(elapsedSec: Float): Float = evaluatePhase(elapsedSec).carrierHz

    /** Restzeit in Sekunden. */
    fun remainingSec(elapsedSec: Float): Float =
        (totalSeconds - elapsedSec).coerceAtLeast(0f)

    /** Fortschritt 0..1. */
    fun progress(elapsedSec: Float): Float =
        if (totalSeconds <= 0f) 1f else (elapsedSec / totalSeconds).coerceIn(0f, 1f)
}

// ===========================================================================
// Die 15 Presets
// ===========================================================================

object BrainwavePresetsV2 {

    private fun p(
        name: String,
        min: Float,
        start: Float,
        end: Float,
        carrier: Float,
        curve: RampCurveV2
    ) = PresetPhase(name, min, start, end, carrier, curve)

    // -----------------------------------------------------------------------
    // 1. Hyper-Coding Sprint - 45 Min, Hybrid
    // -----------------------------------------------------------------------
    val HYPER_CODING = BrainwavePreset(
        id = "hyper_coding",
        title = "Hyper-Coding Sprint",
        tagline = "Vom Beta in den Gamma-Peak und zurück",
        titleEn = "Hyper-Coding Sprint",
        taglineEn = "From beta into the gamma peak and back",
        descriptionEn = "From relaxed beta into a 40 Hz gamma peak and back to SMR calm. For long, concentrated build sessions.",
        category = "Fokus",
        description = "Vom entspannten Beta in einen 40-Hz-Gamma-Peak und zurueck in " +
            "die SMR-Beruhigung. Fuer lange, konzentrierte Bau-Sitzungen.",
        method = EntrainmentMethodV2.HYBRID,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 45f,
        recommendedAmbient = AmbientWorldV2.ORBITAL_BRUECKE,
        defaultAmbientDb = -14f,
        phases = listOf(
            p("Aufwaermen", 5f, 12f, 18f, 200f, RampCurveV2.LINEAR),
            p("Beta-Plateau", 8f, 18f, 18f, 200f, RampCurveV2.LINEAR),
            p("Gamma-Rampe", 15f, 18f, 40f, 200f, RampCurveV2.SMOOTH_STEP),
            p("Gamma-Plateau", 7f, 40f, 40f, 200f, RampCurveV2.LINEAR),
            p("SMR-Ausklang", 10f, 40f, 14f, 200f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 2. Laser-Analyse - 30 Min, Isochron
    // -----------------------------------------------------------------------
    val LASER_ANALYSE = BrainwavePreset(
        id = "laser_analyse",
        title = "Laser-Analyse",
        tagline = "Konstantes Low-Beta für Detailarbeit",
        titleEn = "Laser Analysis",
        taglineEn = "Steady low beta for detail work",
        descriptionEn = "Steady low beta around 16 Hz. Ideal for detail work, code review and analytical reading.",
        category = "Fokus",
        description = "Konstantes Low-Beta um 16 Hz. Ideal fuer Detailarbeit, " +
            "Code-Review und analytisches Lesen.",
        method = EntrainmentMethodV2.ISOCHRONIC,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 30f,
        recommendedAmbient = AmbientWorldV2.NEON_MEGACITY,
        defaultAmbientDb = -16f,
        phases = listOf(
            p("Einschwingen", 4f, 14f, 16.5f, 240f, RampCurveV2.LINEAR),
            p("Low-Beta-Plateau", 20f, 16.5f, 16.5f, 240f, RampCurveV2.LINEAR),
            p("Ausklang", 6f, 16.5f, 14f, 240f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 3. ADHS-Anker / SMR - 35 Min, Monaural
    // -----------------------------------------------------------------------
    val ADHS_ANKER = BrainwavePreset(
        id = "adhs_anker",
        title = "ADHS-Anker / SMR",
        tagline = "Sanft in den sensomotorischen Rhythmus",
        titleEn = "ADHD Anchor / SMR",
        taglineEn = "A gentle build into the sensorimotor rhythm",
        descriptionEn = "A gentle build into the sensorimotor rhythm (12-15 Hz). Monaural, so it works without headphones.",
        category = "Fokus",
        description = "Sanfter Aufbau in den sensomotorischen Rhythmus (12-15 Hz). " +
            "Monaural, also auch ohne Kopfhoerer wirksam.",
        method = EntrainmentMethodV2.MONAURAL,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 35f,
        recommendedAmbient = AmbientWorldV2.ORBITAL_BRUECKE,
        defaultAmbientDb = -12f,
        phases = listOf(
            p("Anker setzen", 5f, 10f, 12f, 180f, RampCurveV2.LINEAR),
            p("SMR-Rampe", 8f, 12f, 13.5f, 180f, RampCurveV2.SMOOTH_STEP),
            p("SMR-Plateau", 15f, 13.5f, 13.5f, 180f, RampCurveV2.LINEAR),
            p("Rueckfuehrung", 7f, 13.5f, 10.5f, 180f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 4. 40-Hz-Gamma-Zuendung - 20 Min, Hybrid
    // -----------------------------------------------------------------------
    val GAMMA_ZUENDUNG = BrainwavePreset(
        id = "gamma_zuendung",
        title = "40-Hz-Gamma-Zuendung",
        tagline = "Kurzer Gamma-Reiz mit Alpha-Abstieg",
        titleEn = "40 Hz Gamma Ignition",
        taglineEn = "A short gamma burst with an alpha descent",
        descriptionEn = "A short, strong gamma pulse followed by an alpha descent. For a quick mental reset.",
        category = "Fokus",
        description = "Kurzer, kraeftiger Gamma-Reiz mit anschliessendem Alpha-Abstieg. " +
            "Fuer einen schnellen mentalen Frischkick.",
        method = EntrainmentMethodV2.HYBRID,
        carrierWave = CarrierWaveV2.TRIANGLE,
        totalMinutes = 20f,
        recommendedAmbient = AmbientWorldV2.KRISTALL_DOM,
        defaultAmbientDb = -18f,
        phases = listOf(
            p("Anlauf", 3f, 12f, 20f, 256f, RampCurveV2.LINEAR),
            p("Zuendung", 4f, 20f, 40f, 256f, RampCurveV2.EXPONENTIAL),
            p("Gamma-Plateau", 8f, 40f, 40f, 256f, RampCurveV2.LINEAR),
            p("Alpha-Abstieg", 5f, 40f, 10f, 256f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 5. Super-Learning - 40 Min, Binaural
    // -----------------------------------------------------------------------
    val SUPER_LEARNING = BrainwavePreset(
        id = "super_learning",
        title = "Super-Learning",
        tagline = "Alpha, Schumann-Tiefe, zurück ins Alpha",
        titleEn = "Super-Learning",
        taglineEn = "Alpha, Schumann depth, back to alpha",
        descriptionEn = "Alpha, then the Schumann frequency 7.83 Hz for deep intake, then back to alpha. A classic for absorbing material.",
        category = "Lernen",
        description = "Alpha, dann die Schumann-Frequenz 7,83 Hz fuer tiefe Aufnahme, " +
            "dann zurueck ins Alpha. Klassiker fuer Stoffaneignung.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 40f,
        recommendedAmbient = AmbientWorldV2.AURORA_CHOR,
        defaultAmbientDb = -15f,
        phases = listOf(
            p("Alpha-Start", 8f, 10f, 10f, 216f, RampCurveV2.LINEAR),
            p("Schumann-Uebergang", 6f, 10f, 7.83f, 216f, RampCurveV2.SMOOTH_STEP),
            p("Schumann-Plateau", 14f, 7.83f, 7.83f, 216f, RampCurveV2.LINEAR),
            p("Beta-Rueckkehr", 7f, 7.83f, 12f, 216f, RampCurveV2.SMOOTH_STEP),
            p("Abschluss", 5f, 12f, 12f, 216f, RampCurveV2.LINEAR)
        )
    )

    // -----------------------------------------------------------------------
    // 6. Pruefungs-Recall - 25 Min, Isochron
    // -----------------------------------------------------------------------
    val PRUEFUNGS_RECALL = BrainwavePreset(
        id = "pruefungs_recall",
        title = "Pruefungs-Recall",
        tagline = "Stufenweise hoch bis 20 Hz Beta",
        titleEn = "Exam Recall",
        taglineEn = "Step by step up to 20 Hz beta",
        descriptionEn = "A stepwise climb through beta up to 20 Hz. For recalling what you have learned under time pressure.",
        category = "Lernen",
        description = "Stufenweiser Anstieg ueber Beta bis 20 Hz. Fuer das Abrufen " +
            "von Gelerntem unter Zeitdruck.",
        method = EntrainmentMethodV2.ISOCHRONIC,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 25f,
        recommendedAmbient = AmbientWorldV2.GLETSCHER_HOEHLE,
        defaultAmbientDb = -16f,
        phases = listOf(
            p("Einstieg", 4f, 10f, 12f, 220f, RampCurveV2.LINEAR),
            p("Anheben", 6f, 12f, 15f, 220f, RampCurveV2.SMOOTH_STEP),
            p("Beta-Plateau", 8f, 15f, 15f, 220f, RampCurveV2.LINEAR),
            p("Hochfahren", 4f, 15f, 20f, 220f, RampCurveV2.SMOOTH_STEP),
            p("Peak-Plateau", 3f, 20f, 20f, 220f, RampCurveV2.LINEAR)
        )
    )

    // -----------------------------------------------------------------------
    // 7. Theta-Durchbruch - 35 Min, Binaural
    // -----------------------------------------------------------------------
    val THETA_DURCHBRUCH = BrainwavePreset(
        id = "theta_durchbruch",
        title = "Theta-Durchbruch",
        tagline = "Bis 4,5 Hz Tief-Theta und zurück",
        titleEn = "Theta Breakthrough",
        taglineEn = "Down to 4.5 Hz deep theta and back",
        descriptionEn = "Descending to 4.5 Hz deep theta, then returning to alpha. For creative and intuitive access.",
        category = "Tiefe",
        description = "Absenken bis 4,5 Hz Tief-Theta, dann Rueckkehr ins Alpha. " +
            "Fuer kreative und intuitive Zugaenge.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.SOFT_SAW,
        totalMinutes = 35f,
        recommendedAmbient = AmbientWorldV2.TAPE_KOSMOS,
        defaultAmbientDb = -12f,
        phases = listOf(
            p("Alpha-Absenken", 6f, 10f, 6f, 174f, RampCurveV2.SMOOTH_STEP),
            p("Theta-Gleiten", 7f, 6f, 4.5f, 174f, RampCurveV2.LINEAR),
            p("Tief-Theta-Plateau", 12f, 4.5f, 4.5f, 174f, RampCurveV2.LINEAR),
            p("Alpha-Rueckkehr", 10f, 4.5f, 8.5f, 174f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 8. Bilateraler Schreib-Flow - 50 Min, Bilateral 3D
    // -----------------------------------------------------------------------
    val SCHREIB_FLOW = BrainwavePreset(
        id = "schreib_flow",
        title = "Bilateraler Schreib-Flow",
        tagline = "Langer Alpha-Flow fürs Schreiben",
        titleEn = "Bilateral Writing Flow",
        taglineEn = "A long alpha flow for writing",
        descriptionEn = "A long alpha flow around 9.5 Hz with bilateral 3D guidance. For hours of writing without fatigue.",
        category = "Kreativitaet",
        description = "Langer Alpha-Flow um 9,5 Hz mit bilateraler 3D-Fuehrung. " +
            "Fuer stundenlanges Schreiben ohne Ermuedung.",
        method = EntrainmentMethodV2.BILATERAL_3D,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 50f,
        recommendedAmbient = AmbientWorldV2.NEON_MEGACITY,
        defaultAmbientDb = -14f,
        phases = listOf(
            p("Eintritt", 6f, 11f, 10.5f, 192f, RampCurveV2.LINEAR),
            p("Flow-Absenken", 10f, 10.5f, 9.5f, 192f, RampCurveV2.SMOOTH_STEP),
            p("Flow-Plateau", 28f, 9.5f, 9.5f, 192f, RampCurveV2.LINEAR),
            p("Ausklang", 6f, 9.5f, 11f, 192f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 9. Kosmische Synaesthesie - 30 Min, Hybrid
    // -----------------------------------------------------------------------
    val KOSMISCHE_SYNAESTHESIE = BrainwavePreset(
        id = "kosmische_synaesthesie",
        title = "Kosmische Synaesthesie",
        tagline = "Theta-Grundlage mit Gamma-Overlay",
        titleEn = "Cosmic Synaesthesia",
        taglineEn = "A theta foundation with a gamma overlay",
        descriptionEn = "A theta foundation with a 40 Hz gamma overlay phase. Carried by the Shepard illusion.",
        category = "Tiefe",
        description = "Theta-Grundlage mit einer 40-Hz-Gamma-Overlay-Phase. " +
            "Klanglich getragen von der Shepard-Illusion.",
        method = EntrainmentMethodV2.HYBRID,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 30f,
        recommendedAmbient = AmbientWorldV2.SINGULARITAET,
        defaultAmbientDb = -13f,
        phases = listOf(
            p("Einstieg", 5f, 8f, 7f, 288f, RampCurveV2.LINEAR),
            p("Theta-Gleiten", 6f, 7f, 5.5f, 288f, RampCurveV2.SMOOTH_STEP),
            p("Theta-Plateau", 9f, 5.5f, 5.5f, 288f, RampCurveV2.LINEAR),
            p("Gamma-Overlay 40 Hz", 6f, 5.5f, 40f, 288f, RampCurveV2.EXPONENTIAL),
            p("Rueckfall", 4f, 40f, 8f, 288f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 10. Tiefschlaf-Abstieg - 60 Min, Binaural
    // -----------------------------------------------------------------------
    val TIEFSCHLAF = BrainwavePreset(
        id = "tiefschlaf",
        title = "Tiefschlaf-Abstieg",
        tagline = "Eine Stunde Abstieg bis 1,2 Hz",
        titleEn = "Deep Sleep Descent",
        taglineEn = "One hour of descent to 1.2 Hz",
        descriptionEn = "One hour of gradual descent from alpha through theta and delta to 1.2 Hz. For falling asleep.",
        category = "Schlaf",
        description = "Eine Stunde gleitender Abstieg von Alpha ueber Theta und Delta " +
            "bis 1,2 Hz. Fuer das Einschlafen.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 60f,
        recommendedAmbient = AmbientWorldV2.NACHTZUG,
        defaultAmbientDb = -10f,
        phases = listOf(
            p("Einschlafen", 8f, 10f, 7f, 136.1f, RampCurveV2.SMOOTH_STEP),
            p("Theta", 8f, 7f, 5f, 136.1f, RampCurveV2.LINEAR),
            p("Delta-Einstieg", 10f, 5f, 2.5f, 136.1f, RampCurveV2.SMOOTH_STEP),
            p("Delta-Plateau", 24f, 2.5f, 2.5f, 136.1f, RampCurveV2.LINEAR),
            p("Tief-Delta", 10f, 2.5f, 1.2f, 136.1f, RampCurveV2.LINEAR)
        )
    )

    // -----------------------------------------------------------------------
    // 11. Epsilon-Koma-Reset - 45 Min, Monaural
    // -----------------------------------------------------------------------
    val EPSILON_RESET = BrainwavePreset(
        id = "epsilon_reset",
        title = "Epsilon-Koma-Reset",
        tagline = "Sehr tiefer Abstieg bis 0,4 Hz",
        titleEn = "Epsilon Coma Reset",
        taglineEn = "A very deep descent to 0.4 Hz",
        descriptionEn = "A very deep descent to 0.4 Hz epsilon. For experienced users only; monaural, so no headphones needed.",
        category = "Schlaf",
        description = "Sehr tiefer Abstieg bis 0,4 Hz Epsilon. Nur fuer erfahrene " +
            "Anwender; monaural, damit kein Kopfhoerer noetig ist.",
        method = EntrainmentMethodV2.MONAURAL,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 45f,
        recommendedAmbient = AmbientWorldV2.TIEFSEE_ABYSS,
        defaultAmbientDb = -11f,
        phases = listOf(
            p("Absenken", 8f, 6f, 4f, 110f, RampCurveV2.SMOOTH_STEP),
            p("Theta zu Delta", 10f, 4f, 2f, 110f, RampCurveV2.LINEAR),
            p("Epsilon-Einstieg", 12f, 2f, 0.4f, 110f, RampCurveV2.EXPONENTIAL),
            p("Epsilon-Plateau", 15f, 0.4f, 0.4f, 110f, RampCurveV2.LINEAR)
        )
    )

    // -----------------------------------------------------------------------
    // 12. 20-Minuten-Powernap - 20 Min, Hybrid
    // -----------------------------------------------------------------------
    val POWERNAP = BrainwavePreset(
        id = "powernap",
        title = "20-Minuten-Powernap",
        tagline = "Kurzer Theta-Schlaf, wach aufwachen",
        titleEn = "20-Minute Power Nap",
        taglineEn = "Short theta sleep, wake up clear",
        descriptionEn = "A short theta nap with a gentle wake-up ramp to 15 Hz. You end up awake rather than groggy.",
        category = "Schlaf",
        description = "Kurzer Theta-Schlaf mit sanftem Aufwach-Ramp auf 15 Hz. " +
            "Endet wach statt benommen.",
        method = EntrainmentMethodV2.HYBRID,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 20f,
        recommendedAmbient = AmbientWorldV2.NACHTWALD,
        defaultAmbientDb = -12f,
        phases = listOf(
            p("Einschlafen", 4f, 10f, 4.5f, 160f, RampCurveV2.SMOOTH_STEP),
            p("Theta-Schlaf", 12f, 4.5f, 4.5f, 160f, RampCurveV2.LINEAR),
            p("Aufwach-Rampe", 4f, 4.5f, 15f, 160f, RampCurveV2.EXPONENTIAL)
        )
    )

    // -----------------------------------------------------------------------
    // 13. Schumann-Erdung - 30 Min, Binaural
    // -----------------------------------------------------------------------
    val SCHUMANN_ERDUNG = BrainwavePreset(
        id = "schumann_erdung",
        title = "Schumann-Erdung",
        tagline = "Langes Plateau auf 7,83 Hz",
        titleEn = "Schumann Grounding",
        taglineEn = "A long plateau at 7.83 Hz",
        descriptionEn = "A long plateau on the earth resonance 7.83 Hz. For winding down after loud days.",
        category = "Ausgleich",
        description = "Langes Plateau auf der Erdresonanz 7,83 Hz. Zum Herunterkommen " +
            "nach lauten Tagen.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 30f,
        recommendedAmbient = AmbientWorldV2.NACHTWALD,
        defaultAmbientDb = -12f,
        phases = listOf(
            p("Uebergang", 5f, 11f, 7.83f, 136.1f, RampCurveV2.SMOOTH_STEP),
            p("Schumann-Plateau", 22f, 7.83f, 7.83f, 136.1f, RampCurveV2.LINEAR),
            p("Rueckkehr", 3f, 7.83f, 10f, 136.1f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 14. Vagus-Reset - 25 Min, Bilateral 3D
    // -----------------------------------------------------------------------
    val VAGUS_RESET = BrainwavePreset(
        id = "vagus_reset",
        title = "Vagus-Reset",
        tagline = "Absenken in ruhiges Theta",
        titleEn = "Vagus Reset",
        taglineEn = "Descending into calm theta",
        descriptionEn = "Descending into calm theta around 6.3 Hz. For nervous relief and recovery.",
        category = "Ausgleich",
        description = "Absenken in ruhiges Theta um 6,3 Hz. Fuer nervliche Entlastung " +
            "und Erholung.",
        method = EntrainmentMethodV2.BILATERAL_3D,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 25f,
        recommendedAmbient = AmbientWorldV2.TIEFSEE_ABYSS,
        defaultAmbientDb = -13f,
        phases = listOf(
            p("Beruhigung", 6f, 12f, 8.2f, 174f, RampCurveV2.SMOOTH_STEP),
            p("Absenken", 7f, 8.2f, 6.3f, 174f, RampCurveV2.LINEAR),
            p("Theta-Plateau", 8f, 6.3f, 6.3f, 174f, RampCurveV2.LINEAR),
            p("Ausklang", 4f, 6.3f, 9f, 174f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 15. Luzide Schwelle - 40 Min, Binaural
    // -----------------------------------------------------------------------
    val LUZIDE_SCHWELLE = BrainwavePreset(
        id = "luzide_schwelle",
        title = "Luzide Schwelle",
        tagline = "Bis an die hypnagoge Schwelle",
        titleEn = "Lucid Threshold",
        taglineEn = "Right up to the hypnagogic threshold",
        descriptionEn = "Sinking to the hypnagogic threshold (3.8 Hz) and returning to waking theta. For lucid states of awareness.",
        category = "Tiefe",
        description = "Absinken bis an die hypnagoge Schwelle (3,8 Hz) und Rueckkehr " +
            "in waches Theta. Fuer luzide Bewusstseinszustaende.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 40f,
        recommendedAmbient = AmbientWorldV2.AURORA_CHOR,
        defaultAmbientDb = -14f,
        phases = listOf(
            p("Vorbereitung", 6f, 10f, 7f, 144f, RampCurveV2.LINEAR),
            p("Theta-Uebergang", 7f, 7f, 5.5f, 144f, RampCurveV2.SMOOTH_STEP),
            p("Hypnagoge Senke", 10f, 5.5f, 3.8f, 144f, RampCurveV2.LINEAR),
            p("Luzide Schwelle", 7f, 3.8f, 3.8f, 144f, RampCurveV2.LINEAR),
            p("Wach-Theta", 10f, 3.8f, 6.5f, 144f, RampCurveV2.SMOOTH_STEP)
        )
    )

    /** Alle 15 Presets in Anzeigereihenfolge. */
    val ALL: List<BrainwavePreset> = listOf(
        HYPER_CODING,
        LASER_ANALYSE,
        ADHS_ANKER,
        GAMMA_ZUENDUNG,
        SUPER_LEARNING,
        PRUEFUNGS_RECALL,
        THETA_DURCHBRUCH,
        SCHREIB_FLOW,
        KOSMISCHE_SYNAESTHESIE,
        TIEFSCHLAF,
        EPSILON_RESET,
        POWERNAP,
        SCHUMANN_ERDUNG,
        VAGUS_RESET,
        LUZIDE_SCHWELLE
    )

    fun byId(id: String): BrainwavePreset? = ALL.firstOrNull { it.id == id }

    /** Check: keine doppelten IDs, Phasensummen stimmen (siehe init von BrainwavePreset). */
    fun validate(): List<String> {
        val errors = mutableListOf<String>()
        val seen = HashSet<String>()
        for (pr in ALL) {
            if (!seen.add(pr.id)) errors += "Doppelte ID: ${pr.id}"
            val sum = pr.phases.sumOf { it.durationMinutes.toDouble() }.toFloat()
            if (abs(sum - pr.totalMinutes) > 0.01f) {
                errors += "${pr.id}: Summe $sum != ${pr.totalMinutes}"
            }
        }
        return errors
    }
}