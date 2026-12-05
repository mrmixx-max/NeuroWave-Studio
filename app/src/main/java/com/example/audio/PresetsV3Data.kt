package com.example.audio

import com.example.model.Lang
import com.example.model.ProgramCategory

/**
 * DIE 23 NEURO-SOVEREIGN PRESETS (Vol. 3).
 *
 * AUS EINER QUELLE ERZEUGT (tools/gen_v3.py). Datenidentisch mit
 * `presets_v3_data.rs`.
 */
object PresetsV3Data {

    /** Ein Vol.-3-Preset: mehrphasig, an eine Sphäre gekoppelt, mit Startpegel. */
    data class NeuroPresetV3(
        val id: String,
        val title: String,
        val titleEn: String,
        val tagline: String,
        val taglineEn: String,
        val category: ProgramCategory,
        val description: String,
        val descriptionEn: String,
        val method: EntrainmentMethodV2,
        val carrierHz: Float,
        val sphere: SolfeggioSphereV3,
        val ambientDb: Float,
        val phases: List<PresetPhase>
    ) {
        val totalMinutes: Float get() = phases.sumOf { it.durationMinutes.toDouble() }.toFloat()
        val totalSeconds: Float get() = totalMinutes * 60f

        fun title(lang: Lang): String = if (lang.isEnglish) titleEn else title
        fun tagline(lang: Lang): String = if (lang.isEnglish) taglineEn else tagline
        fun description(lang: Lang): String = if (lang.isEnglish) descriptionEn else description

        /** Index der laufenden Phase. */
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
         * Frequenzlage zum Zeitpunkt elapsedSec - identisch zur Rust-Fassung
         * `evaluate_phase`.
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

        fun beatAt(elapsedSec: Float): Float = evaluatePhase(elapsedSec).beatHz
        fun carrierAt(elapsedSec: Float): Float = evaluatePhase(elapsedSec).carrierHz
        fun remainingSec(elapsedSec: Float): Float = (totalSeconds - elapsedSec).coerceAtLeast(0f)
        fun progress(elapsedSec: Float): Float =
            if (totalSeconds <= 0f) 1f else (elapsedSec / totalSeconds).coerceIn(0f, 1f)
    }

    private fun p(
        name: String, nameEn: String, min: Float, start: Float, end: Float,
        carrier: Float, curve: RampCurveV2
    ) = PresetPhase(name, min, start, end, carrier, curve)

    /** Alle 23 Presets in Reihenfolge. */
    val ALL: List<NeuroPresetV3> = listOf(
        NeuroPresetV3(
            id = "neuro_plastizitaet_40",
            title = "Neuro-Plastizität 40 Hz",
            titleEn = "Neuroplasticity 40 Hz",
            tagline = "SMR öffnet, Gamma synchronisiert",
            taglineEn = "SMR opens, gamma synchronises",
            category = ProgramCategory.COGNITION,
            description = "Fünf Minuten SMR zum Ankommen, zwanzig Minuten 40-Hz-Gamma-Synchronisation als Kern, fünf Minuten Integration. Die klassische Sitzung für neuronale Plastizität.",
            descriptionEn = "Five minutes of SMR to arrive, twenty minutes of 40 Hz gamma synchronisation as the core, five minutes of integration. The classic session for neural plasticity.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 256f,
            sphere = SolfeggioSphereV3.VAKUUM_741,
            ambientDb = -16.0f,
            phases = listOf(
                p("Ankommen", "Arriving", 5f, 10f, 14f, 256f,
                    RampCurveV2.LINEAR),
                p("Gamma-Synchronisation", "Gamma synchronisation", 20f, 40f, 40f, 256f,
                    RampCurveV2.LINEAR),
                p("Integration", "Integration", 5f, 40f, 12f, 256f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "hyper_synthese",
            title = "Hyper-Synthese / Architektur-Denken",
            titleEn = "Hyper Synthesis / Architecture Thinking",
            tagline = "Beta trägt, High-Gamma baut",
            taglineEn = "Beta carries, high gamma builds",
            category = ProgramCategory.COGNITION,
            description = "Von ruhigem Beta über zwanzig Minuten High-Gamma bei 42 Hz zurück in den sensomotorischen Rhythmus. Für Entwürfe, die Struktur brauchen.",
            descriptionEn = "From calm beta through twenty minutes of high gamma at 42 Hz back into the sensorimotor rhythm. For designs that need structure.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 240f,
            sphere = SolfeggioSphereV3.SOLARIS_528,
            ambientDb = -15.0f,
            phases = listOf(
                p("Grundierung", "Grounding", 15f, 12f, 16f, 240f,
                    RampCurveV2.LINEAR),
                p("High-Gamma", "High gamma", 20f, 42f, 42f, 240f,
                    RampCurveV2.LINEAR),
                p("SMR-Rückkehr", "SMR return", 10f, 42f, 13.5f, 240f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "arbeitsgedaechtnis_turbo",
            title = "Arbeitsgedächtnis-Turbo",
            titleEn = "Working Memory Turbo",
            tagline = "Beta hoch, Gamma-Impuls, Klarheit",
            taglineEn = "Beta up, gamma impulse, clarity",
            category = ProgramCategory.COGNITION,
            description = "Zehn Minuten Beta zum Aufladen, zehn Minuten 38-Hz-Gamma-Impuls für die Spitzenlast, fünf Minuten Beruhigung. Kurz und wirksam.",
            descriptionEn = "Ten minutes of beta to charge up, ten minutes of 38 Hz gamma impulse for peak load, five minutes of calm. Short and effective.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 220f,
            sphere = SolfeggioSphereV3.LICHTVEKTOR_528,
            ambientDb = -16.0f,
            phases = listOf(
                p("Aufladen", "Charging", 10f, 12f, 18f, 220f,
                    RampCurveV2.LINEAR),
                p("Gamma-Impuls", "Gamma impulse", 10f, 38f, 38f, 220f,
                    RampCurveV2.LINEAR),
                p("Beruhigen", "Settling", 5f, 38f, 15f, 220f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "mathematische_stille",
            title = "Mathematische Stille / Code-Tunnel",
            titleEn = "Mathematical Silence / Code Tunnel",
            tagline = "Konstantes SMR, kaum Ablenkung",
            taglineEn = "Steady SMR, almost no distraction",
            category = ProgramCategory.FOCUS,
            description = "Fünfundvierzig Minuten nahezu konstante 14,5 Hz. Kein Auf und Ab, keine Dramaturgie — nur ein ruhiger, weiter Tunnel für Arbeit, die Tiefe verlangt.",
            descriptionEn = "Forty-five minutes of almost constant 14.5 Hz. No ups and downs, no dramaturgy — just a calm, wide tunnel for work that demands depth.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierHz = 216f,
            sphere = SolfeggioSphereV3.KOSMOS_432,
            ambientDb = -14.0f,
            phases = listOf(
                p("Eintauchen", "Diving in", 5f, 11f, 14.5f, 216f,
                    RampCurveV2.SMOOTH_STEP),
                p("Tunnel", "Tunnel", 40f, 14.5f, 14.5f, 216f,
                    RampCurveV2.LINEAR),
                p("Auftauchen", "Surfacing", 5f, 14.5f, 12f, 216f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "schnell_lese_flow",
            title = "Schnell-Lese- & Aufnahme-Flow",
            titleEn = "Speed Reading & Intake Flow",
            tagline = "Alpha öffnet, Schumann erdet",
            taglineEn = "Alpha opens, Schumann grounds",
            category = ProgramCategory.LEARNING,
            description = "Fünfzehn Minuten Alpha zum Öffnen, fünfzehn Minuten auf der Schumann-Frequenz zur Erdung, fünf Minuten zurück. Für Lesen mit Behaltenswert.",
            descriptionEn = "Fifteen minutes of alpha to open, fifteen minutes on the Schumann frequency to ground, five minutes back. For reading that sticks.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 200f,
            sphere = SolfeggioSphereV3.SCHUMANN_125,
            ambientDb = -14.0f,
            phases = listOf(
                p("Öffnen", "Opening", 15f, 12f, 9.5f, 200f,
                    RampCurveV2.SMOOTH_STEP),
                p("Schumann-Erdung", "Schumann grounding", 15f, 7.83f, 7.83f, 200f,
                    RampCurveV2.LINEAR),
                p("Zurück", "Back", 5f, 7.83f, 13f, 200f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "praezisions_audit",
            title = "Präzisions-Audit / Fehler-Radar",
            titleEn = "Precision Audit / Error Radar",
            tagline = "Low-Beta für den Blick fürs Detail",
            taglineEn = "Low beta for the eye for detail",
            category = ProgramCategory.FOCUS,
            description = "Fünfundzwanzig Minuten Low-Beta um 16,5 Hz — der Bereich, in dem Fehler sichtbar werden, ohne dass der Blick hektisch wird. Danach fünf Minuten Ausklang.",
            descriptionEn = "Twenty-five minutes of low beta around 16.5 Hz — the range where mistakes become visible without the eye turning hectic. Then five minutes of wind-down.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 240f,
            sphere = SolfeggioSphereV3.PRISMA_741,
            ambientDb = -15.0f,
            phases = listOf(
                p("Einschwingen", "Settling in", 5f, 14f, 16.5f, 240f,
                    RampCurveV2.LINEAR),
                p("Scan", "Scan", 20f, 16.5f, 16.5f, 240f,
                    RampCurveV2.LINEAR),
                p("Ausklang", "Wind-down", 5f, 16.5f, 14f, 240f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "goldener_schnitt_flow",
            title = "Goldener-Schnitt-Flow",
            titleEn = "Golden Ratio Flow",
            tagline = "Alpha im Phi-Verhältnis getragen",
            taglineEn = "Alpha carried in phi ratio",
            category = ProgramCategory.CREATIVITY,
            description = "Zweiunddreißig Minuten Alpha-Flow auf der Goldenen-Schnitt-Sphäre, acht Minuten Rückkehr. Eine Sitzung ohne Kanten, für Arbeit, die sich selbst trägt.",
            descriptionEn = "Thirty-two minutes of alpha flow on the golden ratio sphere, eight minutes of return. A session without edges, for work that carries itself.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 256f,
            sphere = SolfeggioSphereV3.PHI_414,
            ambientDb = -13.0f,
            phases = listOf(
                p("Einatmen", "Inhaling", 8f, 11f, 8.8f, 256f,
                    RampCurveV2.SMOOTH_STEP),
                p("Phi-Flow", "Phi flow", 24f, 8.8f, 8.8f, 256f,
                    RampCurveV2.LINEAR),
                p("Ausatmen", "Exhaling", 8f, 8.8f, 11f, 256f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "theta_inkubator",
            title = "Theta-Inkubator / Durchbruch",
            titleEn = "Theta Incubator / Breakthrough",
            tagline = "Theta reifen lassen, Gamma ernten",
            taglineEn = "Let theta ripen, harvest gamma",
            category = ProgramCategory.CREATIVITY,
            description = "Zweiundzwanzig Minuten Theta zum Reifenlassen eines Problems, sechs Minuten 40-Hz-Gamma für den Einfall, sieben Minuten zum Festhalten.",
            descriptionEn = "Twenty-two minutes of theta to let a problem ripen, six minutes of 40 Hz gamma for the idea, seven minutes to hold it.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 192f,
            sphere = SolfeggioSphereV3.KINETIK_417,
            ambientDb = -13.0f,
            phases = listOf(
                p("Reifen", "Ripening", 22f, 10f, 5.8f, 192f,
                    RampCurveV2.SMOOTH_STEP),
                p("Aha-Gamma", "Aha gamma", 6f, 40f, 40f, 192f,
                    RampCurveV2.LINEAR),
                p("Festhalten", "Holding", 7f, 40f, 10f, 192f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "kompositions_trance",
            title = "Kompositions- & Schreib-Trance",
            titleEn = "Composition & Writing Trance",
            tagline = "An der Alpha-Theta-Grenze bleiben",
            taglineEn = "Stay at the alpha-theta border",
            category = ProgramCategory.CREATIVITY,
            description = "Achtunddreißig Minuten genau an der Grenze zwischen Alpha und Theta — dem Zustand, in dem Sätze sich von selbst schreiben. Sieben Minuten Rückkehr.",
            descriptionEn = "Thirty-eight minutes exactly at the border between alpha and theta — the state in which sentences write themselves. Seven minutes of return.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 174f,
            sphere = SolfeggioSphereV3.HARMONIE_639,
            ambientDb = -13.0f,
            phases = listOf(
                p("Grenze", "Border", 38f, 11f, 7.5f, 174f,
                    RampCurveV2.SMOOTH_STEP),
                p("Rückkehr", "Return", 7f, 7.5f, 10.5f, 174f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "paradigmen_wechsel",
            title = "Paradigmen-Wechsel / Querdenken",
            titleEn = "Paradigm Shift / Lateral Thinking",
            tagline = "Theta löst, SMR fixiert neu",
            taglineEn = "Theta loosens, SMR fixes anew",
            category = ProgramCategory.CREATIVITY,
            description = "Achtzehn Minuten Theta zum Auflösen der alten Ordnung, zwölf Minuten SMR, um die neue zu halten. Für Momente, in denen das Bisherige nicht mehr trägt.",
            descriptionEn = "Eighteen minutes of theta to dissolve the old order, twelve minutes of SMR to hold the new one. For moments when the previous no longer carries.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 208.5f,
            sphere = SolfeggioSphereV3.WANDEL_417,
            ambientDb = -14.0f,
            phases = listOf(
                p("Auflösen", "Dissolving", 18f, 12f, 6.5f, 208.5f,
                    RampCurveV2.SMOOTH_STEP),
                p("Fixieren", "Fixing", 12f, 6.5f, 14f, 208.5f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "aesthetische_synaeasthesie",
            title = "Ästhetische Synästhesie",
            titleEn = "Aesthetic Synaesthesia",
            tagline = "Theta öffnet, Farben werden hörbar",
            taglineEn = "Theta opens, colours become audible",
            category = ProgramCategory.CREATIVITY,
            description = "Zwanzig Minuten Theta auf dem Smaragd-Chor, zehn Minuten Alpha zum Verankern. Für Gestalter, die nicht in Worten denken.",
            descriptionEn = "Twenty minutes of theta on the emerald choir, ten minutes of alpha to anchor. For designers who do not think in words.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 216f,
            sphere = SolfeggioSphereV3.SMARAGD_528,
            ambientDb = -13.0f,
            phases = listOf(
                p("Öffnen", "Opening", 20f, 10f, 6.2f, 216f,
                    RampCurveV2.SMOOTH_STEP),
                p("Verankern", "Anchoring", 10f, 6.2f, 9.5f, 216f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "stimm_resonanz",
            title = "Stimm- & Sprach-Resonanz",
            titleEn = "Voice & Speech Resonance",
            tagline = "Präsenz im Körper verankern",
            taglineEn = "Anchor presence in the body",
            category = ProgramCategory.LEADERSHIP,
            description = "Zwölf Minuten SMR zum Zentrieren, acht Minuten Präsenz im Stimmbereich. Kurz, vor dem Auftritt oder dem Gespräch, das zählt.",
            descriptionEn = "Twelve minutes of SMR to centre, eight minutes of presence in the vocal range. Short, before the appearance or the conversation that counts.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 210f,
            sphere = SolfeggioSphereV3.RESONANZ_639,
            ambientDb = -15.0f,
            phases = listOf(
                p("Zentrieren", "Centring", 12f, 10f, 13.5f, 210f,
                    RampCurveV2.LINEAR),
                p("Präsenz", "Presence", 8f, 13.5f, 16f, 210f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "somatische_ruhe",
            title = "Somatische Schmerz- & Spannungs-Ruhe",
            titleEn = "Somatic Pain & Tension Ease",
            tagline = "Tiefe Theta-Delta-Ruhe im Fundament",
            taglineEn = "Deep theta-delta rest in the foundation",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Fünfzehn Minuten tiefes Theta, zwanzig Minuten Delta. Auf dem Obsidian-Fundament, das den Körper trägt, ohne zu drängen.",
            descriptionEn = "Fifteen minutes of deep theta, twenty minutes of delta. On the obsidian foundation that carries the body without pushing.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierHz = 174f,
            sphere = SolfeggioSphereV3.OBSIDIAN_174,
            ambientDb = -11.0f,
            phases = listOf(
                p("Entlasten", "Releasing", 15f, 10f, 4.0f, 174f,
                    RampCurveV2.SMOOTH_STEP),
                p("Ruhen", "Resting", 20f, 4.0f, 2.0f, 174f,
                    RampCurveV2.LINEAR),
            )
        ),
        NeuroPresetV3(
            id = "zell_regeneration",
            title = "Zell-Regeneration & Tiefen-Erholung",
            titleEn = "Cell Regeneration & Deep Recovery",
            tagline = "Delta zieht in die Tiefe",
            taglineEn = "Delta draws into the depth",
            category = ProgramCategory.SLEEP,
            description = "Zwanzig Minuten Delta, fünfundzwanzig Minuten Tief-Delta. Die längste Ruhe der Vol. 3, gedacht für die Nacht oder den freien Tag.",
            descriptionEn = "Twenty minutes of delta, twenty-five minutes of deep delta. The longest rest in Vol. 3, meant for the night or the free day.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 142.5f,
            sphere = SolfeggioSphereV3.ZELLMATRIX_285,
            ambientDb = -12.0f,
            phases = listOf(
                p("Absenken", "Lowering", 20f, 9f, 3.5f, 142.5f,
                    RampCurveV2.SMOOTH_STEP),
                p("Tiefen-Delta", "Deep delta", 25f, 3.5f, 1.5f, 142.5f,
                    RampCurveV2.LINEAR),
            )
        ),
        NeuroPresetV3(
            id = "mikro_regeneration",
            title = "Mikro-Regeneration / 18-Min-Reboot",
            titleEn = "Micro Regeneration / 18 Min Reboot",
            tagline = "Kurz raus, klar zurück",
            taglineEn = "Briefly out, clearly back",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Zwölf Minuten Theta, sechs Minuten Aufwach-Rampe. Achtzehn Minuten, die einen ganzen Nachmittag umdrehen können.",
            descriptionEn = "Twelve minutes of theta, six minutes of wake-up ramp. Eighteen minutes that can turn a whole afternoon around.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 160f,
            sphere = SolfeggioSphereV3.QUARZ_285,
            ambientDb = -13.0f,
            phases = listOf(
                p("Theta", "Theta", 12f, 11f, 4.8f, 160f,
                    RampCurveV2.SMOOTH_STEP),
                p("Aufwachen", "Waking", 6f, 4.8f, 15f, 160f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "cortisol_katharsis",
            title = "Cortisol-Katharsis / Druck-Ablass",
            titleEn = "Cortisol Catharsis / Pressure Release",
            tagline = "Druck raus, langsam",
            taglineEn = "Pressure out, slowly",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Zehn Minuten Alpha zum Öffnen, fünfzehn Minuten Theta zum Ausleiten. Auf der Katharsis-Sphäre, die den Druck nicht bekämpft, sondern abführt.",
            descriptionEn = "Ten minutes of alpha to open, fifteen minutes of theta to drain. On the catharsis sphere that does not fight pressure but leads it away.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 198f,
            sphere = SolfeggioSphereV3.KATHARSIS_396,
            ambientDb = -12.0f,
            phases = listOf(
                p("Öffnen", "Opening", 10f, 16f, 9.0f, 198f,
                    RampCurveV2.SMOOTH_STEP),
                p("Ausleiten", "Draining", 15f, 9.0f, 5.5f, 198f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "erdungs_anker",
            title = "Erdungs-Anker / Nervensystem-Reset",
            titleEn = "Grounding Anchor / Nervous System Reset",
            tagline = "Schumann-Frequenz trägt 24 Minuten",
            taglineEn = "Schumann frequency carries 24 minutes",
            category = ProgramCategory.DEPTH,
            description = "Vierundzwanzig Minuten auf 7,83 Hz, danach sechs Minuten zurück. Wenn der Tag zu schnell war und das Nervensystem nach unten muss.",
            descriptionEn = "Twenty-four minutes on 7.83 Hz, then six minutes back. For when the day was too fast and the nervous system needs to come down.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 136.1f,
            sphere = SolfeggioSphereV3.ERDBEFREIUNG_396,
            ambientDb = -12.0f,
            phases = listOf(
                p("Ankommen", "Arriving", 6f, 12f, 7.83f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
                p("Erdung", "Grounding", 18f, 7.83f, 7.83f, 136.1f,
                    RampCurveV2.LINEAR),
                p("Zurück", "Back", 6f, 7.83f, 10f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "basalt_tiefschlaf",
            title = "Basalt-Tiefschlaf",
            titleEn = "Basalt Deep Sleep",
            tagline = "Sechzig Minuten bis in die Stille",
            taglineEn = "Sixty minutes into the silence",
            category = ProgramCategory.SLEEP,
            description = "Zwölf Minuten Theta, achtzehn Minuten Delta, dreißig Minuten Tief-Delta. Kein Aufwachen am Ende — die Sitzung ist zum Schlafen gedacht.",
            descriptionEn = "Twelve minutes of theta, eighteen minutes of delta, thirty minutes of deep delta. No waking at the end — the session is meant for sleep.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 136.1f,
            sphere = SolfeggioSphereV3.BASALT_174,
            ambientDb = -10.0f,
            phases = listOf(
                p("Einschlafen", "Falling asleep", 12f, 9f, 4.5f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
                p("Delta", "Delta", 18f, 4.5f, 2.0f, 136.1f,
                    RampCurveV2.LINEAR),
                p("Tief-Delta", "Deep delta", 30f, 2.0f, 0.9f, 136.1f,
                    RampCurveV2.LINEAR),
            )
        ),
        NeuroPresetV3(
            id = "hermetische_stille",
            title = "Hermetische Stille / Gedanken-Stopp",
            titleEn = "Hermetic Silence / Thought Stop",
            tagline = "Theta wird zu Stille",
            taglineEn = "Theta becomes silence",
            category = ProgramCategory.DEPTH,
            description = "Fünfzehn Minuten Theta, zwanzig Minuten tiefes Theta. Auf dem Om-Kern, der nicht denkt, sondern trägt. Für Momente mit zu vielen Gedanken.",
            descriptionEn = "Fifteen minutes of theta, twenty minutes of deep theta. On the Om core that does not think but carries. For moments with too many thoughts.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierHz = 136.1f,
            sphere = SolfeggioSphereV3.OM_136,
            ambientDb = -12.0f,
            phases = listOf(
                p("Leiser", "Quieter", 15f, 11f, 6.0f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
                p("Stille", "Silence", 20f, 6.0f, 4.2f, 136.1f,
                    RampCurveV2.LINEAR),
            )
        ),
        NeuroPresetV3(
            id = "drittes_auge_fokus",
            title = "Drittes-Auge-Fokus / Tiefen-Intuition",
            titleEn = "Third Eye Focus / Deep Intuition",
            tagline = "Theta öffnet den inneren Raum",
            taglineEn = "Theta opens the inner space",
            category = ProgramCategory.DEPTH,
            description = "Fünfundzwanzig Minuten Theta, zehn Minuten Alpha. Die Aether-Sphäre atmet mit, damit die Aufmerksamkeit nicht greift, sondern schaut.",
            descriptionEn = "Twenty-five minutes of theta, ten minutes of alpha. The ether sphere breathes along, so attention does not grasp but looks.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 213f,
            sphere = SolfeggioSphereV3.AETHER_852,
            ambientDb = -13.0f,
            phases = listOf(
                p("Innerer Raum", "Inner space", 25f, 10f, 6.3f, 213f,
                    RampCurveV2.SMOOTH_STEP),
                p("Alpha-Rückkehr", "Alpha return", 10f, 6.3f, 8.5f, 213f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "astrale_schwelle",
            title = "Astrale Schwelle / Hypnagogia-Pro",
            titleEn = "Astral Threshold / Hypnagogia Pro",
            tagline = "An der Schwelle bleiben, nicht fallen",
            taglineEn = "Stay at the threshold, do not fall",
            category = ProgramCategory.DEPTH,
            description = "Fünfzehn Minuten Theta, zwanzig Minuten Grenz-Delta, zehn Minuten Wach-Theta. Die schwierigste Balance der Vol. 3: tief, aber wach.",
            descriptionEn = "Fifteen minutes of theta, twenty minutes of threshold delta, ten minutes of waking theta. The hardest balance in Vol. 3: deep, but awake.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 180f,
            sphere = SolfeggioSphereV3.ASTRAL_852,
            ambientDb = -13.0f,
            phases = listOf(
                p("Schwelle", "Threshold", 15f, 10f, 5.2f, 180f,
                    RampCurveV2.SMOOTH_STEP),
                p("Grenz-Delta", "Threshold delta", 20f, 5.2f, 3.6f, 180f,
                    RampCurveV2.LINEAR),
                p("Wach-Theta", "Waking theta", 10f, 3.6f, 6.5f, 180f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "kronen_kohaerenz",
            title = "Kronen-Kohärenz / Lambda-Brücke",
            titleEn = "Crown Coherence / Lambda Bridge",
            tagline = "Schumann öffnet, Gamma verbindet",
            taglineEn = "Schumann opens, gamma connects",
            category = ProgramCategory.SOVEREIGN,
            description = "Zehn Minuten Schumann, zwölf Minuten 40-Hz-Gamma-Kohärenz, acht Minuten Rückkehr. Die höchste und zugleich geerdetste Sitzung der Reihe.",
            descriptionEn = "Ten minutes of Schumann, twelve minutes of 40 Hz gamma coherence, eight minutes of return. The highest and at the same time most grounded session in the series.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 240.75f,
            sphere = SolfeggioSphereV3.SINGULARITAET_963,
            ambientDb = -14.0f,
            phases = listOf(
                p("Öffnen", "Opening", 10f, 10f, 7.83f, 240.75f,
                    RampCurveV2.SMOOTH_STEP),
                p("Gamma-Kohärenz", "Gamma coherence", 12f, 7.83f, 40f, 240.75f,
                    RampCurveV2.LINEAR),
                p("Rückkehr", "Return", 8f, 40f, 8f, 240.75f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        NeuroPresetV3(
            id = "platin_epsilon",
            title = "Platin-Epsilon / Absolute Tiefe",
            titleEn = "Platinum Epsilon / Absolute Depth",
            tagline = "Fünfzig Minuten unter allem",
            taglineEn = "Fifty minutes beneath everything",
            category = ProgramCategory.DEPTH,
            description = "Fünfzehn Minuten Delta, fünfunddreißig Minuten Epsilon. Die tiefste Sitzung der Vol. 3 — nichts soll hier gearbeitet werden.",
            descriptionEn = "Fifteen minutes of delta, thirty-five minutes of epsilon. The deepest session in Vol. 3 — nothing is meant to be worked on here.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierHz = 120.375f,
            sphere = SolfeggioSphereV3.PLATIN_963,
            ambientDb = -11.0f,
            phases = listOf(
                p("Loslassen", "Letting go", 15f, 8f, 3.0f, 120.375f,
                    RampCurveV2.SMOOTH_STEP),
                p("Epsilon", "Epsilon", 35f, 3.0f, 0.5f, 120.375f,
                    RampCurveV2.LINEAR),
            )
        ),
    )

    fun byId(id: String): NeuroPresetV3? = ALL.firstOrNull { it.id == id }

    /** Anzahl je Kategorie - fuer Tests und UI-Zaehler. */
    fun countsByCategory(): Map<ProgramCategory, Int> =
        ALL.groupingBy { it.category }.eachCount()
}
