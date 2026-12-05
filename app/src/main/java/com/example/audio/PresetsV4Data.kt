package com.example.audio

import com.example.model.Lang
import com.example.model.ProgramCategory

/**
 * DIE 30 ALLERGENIALSTEN PRESETS (Vol. 4).
 *
 * AUS EINER QUELLE ERZEUGT (tools/gen_v4.py). Datenidentisch mit
 * `presets_v4_data.rs`.
 */
object PresetsV4Data {

    data class MasterPresetV4(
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
        val sphere: SolfeggioSphereV4,
        val ambientDb: Float,
        val phases: List<PresetPhase>
    ) {
        val totalMinutes: Float get() = phases.sumOf { it.durationMinutes.toDouble() }.toFloat()
        val totalSeconds: Float get() = totalMinutes * 60f

        fun title(lang: Lang): String = if (lang.isEnglish) titleEn else title
        fun tagline(lang: Lang): String = if (lang.isEnglish) taglineEn else tagline
        fun description(lang: Lang): String = if (lang.isEnglish) descriptionEn else description

        fun phaseIndexAt(elapsedSec: Float): Int {
            if (elapsedSec <= 0f) return 0
            var acc = 0f
            for (i in phases.indices) {
                acc += phases[i].durationSeconds
                if (elapsedSec < acc) return i
            }
            return phases.size - 1
        }

        /** Frequenzlage - identisch zu `evaluate_phase` in Rust. */
        fun evaluatePhase(elapsedSec: Float): BeatCarrier {
            if (elapsedSec <= 0f) {
                val f = phases.first()
                return BeatCarrier(f.startBeatHz, f.carrierHz)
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

    val ALL: List<MasterPresetV4> = listOf(
        MasterPresetV4(
            id = "induktive_intelligenz",
            title = "Induktive Intelligenz / Muster-Synthese",
            titleEn = "Inductive Intelligence / Pattern Synthesis",
            tagline = "Muster offen, Gamma synthetisiert",
            taglineEn = "Patterns open, gamma synthesises",
            category = ProgramCategory.COGNITION,
            description = "Zehn Minuten auf der Schumann-Frequenz öffnen den Blick für Muster, fünfzehn Minuten 40-Hz-Gamma bauen die Synthese, zehn Minuten SMR verankern sie. Für Denken, das Verbindungen sieht.",
            descriptionEn = "Ten minutes on the Schumann frequency open the eye for patterns, fifteen minutes of 40 Hz gamma build the synthesis, ten minutes of SMR anchor it. For thinking that sees connections.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 256f,
            sphere = SolfeggioSphereV4.DIAMANT_741,
            ambientDb = -15.0f,
            phases = listOf(
                p("Muster-Öffnung", "Pattern opening", 10f, 10f, 7.83f, 256f,
                    RampCurveV2.SMOOTH_STEP),
                p("Gamma-Synthese", "Gamma synthesis", 15f, 40f, 40f, 256f,
                    RampCurveV2.LINEAR),
                p("SMR-Anker", "SMR anchor", 10f, 40f, 14f, 256f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "deduktive_logik",
            title = "Deduktive Logik / Messerscharfe Analyse",
            titleEn = "Deductive Logic / Razor-Sharp Analysis",
            tagline = "Low-Beta hält die Klinge scharf",
            taglineEn = "Low beta keeps the blade sharp",
            category = ProgramCategory.COGNITION,
            description = "Fünfundzwanzig Minuten konstantes Low-Beta um 16,5 Hz — der Bereich ruhiger, stetiger Analyse. Fünf Minuten 19 Hz schärfen nach, fünf Minuten 14 Hz lassen die Klinge ruhen.",
            descriptionEn = "Twenty-five minutes of constant low beta around 16.5 Hz — the range of calm, steady analysis. Five minutes of 19 Hz sharpen, five minutes of 14 Hz let the blade rest.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 240f,
            sphere = SolfeggioSphereV4.AZUR_741,
            ambientDb = -15.0f,
            phases = listOf(
                p("Low-Beta-Konstante", "Constant low beta", 25f, 12f, 16.5f, 240f,
                    RampCurveV2.LINEAR),
                p("Präzisions-Spitze", "Precision peak", 5f, 16.5f, 19f, 240f,
                    RampCurveV2.LINEAR),
                p("Ausklang", "Wind-down", 5f, 19f, 14f, 240f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "kombinationstalent",
            title = "Kombinationstalent / Vernetztes Denken",
            titleEn = "Combination Talent / Networked Thinking",
            tagline = "Alpha-Brücke, Gamma verbindet",
            taglineEn = "Alpha bridge, gamma connects",
            category = ProgramCategory.COGNITION,
            description = "Zehn Minuten Alpha als Brücke, vierzehn Minuten 40-Hz-Gamma für die Vernetzung beider Hemisphären, sechs Minuten SMR zum Festhalten. Für Denken in Netzen statt in Reihen.",
            descriptionEn = "Ten minutes of alpha as a bridge, fourteen minutes of 40 Hz gamma to network both hemispheres, six minutes of SMR to hold it. For thinking in nets rather than rows.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 216f,
            sphere = SolfeggioSphereV4.ELYSIUM_432,
            ambientDb = -14.0f,
            phases = listOf(
                p("Alpha-Brücke", "Alpha bridge", 10f, 11f, 8.5f, 216f,
                    RampCurveV2.SMOOTH_STEP),
                p("Cross-Gamma", "Cross gamma", 14f, 40f, 40f, 216f,
                    RampCurveV2.LINEAR),
                p("Festhalten", "Holding", 6f, 40f, 12f, 216f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "lateral_durchbruch",
            title = "Thinking Out of the Box / Lateral-Durchbruch",
            titleEn = "Thinking Out of the Box / Lateral Breakthrough",
            tagline = "Theta assoziiert, Gamma öffnet",
            taglineEn = "Theta associates, gamma opens",
            category = ProgramCategory.CREATIVITY,
            description = "Sechzehn Minuten Theta zum freien Assoziieren, sieben Minuten 38-Hz-Aha-Gamma, sieben Minuten Rückkehr. Wenn die gewohnte Ordnung nicht mehr weiterhilft.",
            descriptionEn = "Sixteen minutes of theta for free association, seven minutes of 38 Hz aha-gamma, seven minutes of return. For when the familiar order no longer helps.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 208.5f,
            sphere = SolfeggioSphereV4.HORIZONT_417,
            ambientDb = -13.0f,
            phases = listOf(
                p("Theta-Assoziation", "Theta association", 16f, 10f, 6.0f, 208.5f,
                    RampCurveV2.SMOOTH_STEP),
                p("Aha-Gamma", "Aha gamma", 7f, 38f, 38f, 208.5f,
                    RampCurveV2.LINEAR),
                p("Rückkehr", "Return", 7f, 38f, 10f, 208.5f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "brainstorming_explosion",
            title = "Brainstorming-Explosion",
            titleEn = "Brainstorming Explosion",
            tagline = "Ideen-Flut, dann Struktur",
            taglineEn = "Flood of ideas, then structure",
            category = ProgramCategory.CREATIVITY,
            description = "Zwölf Minuten 7,5 Hz Ideen-Flut, acht Minuten Beta zur Strukturierung, fünf Minuten 40-Hz-Peak. Die Reihenfolge ist wichtig: erst sammeln, dann ordnen.",
            descriptionEn = "Twelve minutes of 7.5 Hz flood of ideas, eight minutes of beta to structure, five minutes of 40 Hz peak. The order matters: collect first, then order.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 220f,
            sphere = SolfeggioSphereV4.SEIDE_417,
            ambientDb = -14.0f,
            phases = listOf(
                p("Ideen-Flut", "Idea flood", 12f, 11f, 7.5f, 220f,
                    RampCurveV2.SMOOTH_STEP),
                p("Strukturierung", "Structuring", 8f, 7.5f, 16f, 220f,
                    RampCurveV2.LINEAR),
                p("Peak", "Peak", 5f, 16f, 40f, 220f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV4(
            id = "genialitaets_peak",
            title = "Genialitäts-Peak / 40-Hz-Kohärenz",
            titleEn = "Genius Peak / 40 Hz Coherence",
            tagline = "SMR öffnet, Gamma trägt 20 Min",
            taglineEn = "SMR opens, gamma carries 20 min",
            category = ProgramCategory.COGNITION,
            description = "Fünf Minuten SMR, zwanzig Minuten volle 40-Hz-Gamma-Kohärenz, fünf Minuten Integration. Die klarste Gamma-Sitzung der Reihe — kurz und verdichtet.",
            descriptionEn = "Five minutes of SMR, twenty minutes of full 40 Hz gamma coherence, five minutes of integration. The clearest gamma session in the series — short and condensed.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 256f,
            sphere = SolfeggioSphereV4.SOLARIS_528,
            ambientDb = -15.0f,
            phases = listOf(
                p("SMR-Öffnung", "SMR opening", 5f, 12f, 14f, 256f,
                    RampCurveV2.LINEAR),
                p("Voll-Gamma", "Full gamma", 20f, 40f, 40f, 256f,
                    RampCurveV2.LINEAR),
                p("Integration", "Integration", 5f, 40f, 12f, 256f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "ultra_gedaechtnis",
            title = "Ultra-Gedächtnis & Langzeit-Anker",
            titleEn = "Ultra Memory & Long-Term Anchor",
            tagline = "Hippocampus-Theta, dann festigen",
            taglineEn = "Hippocampal theta, then consolidate",
            category = ProgramCategory.LEARNING,
            description = "Achtzehn Minuten 7,83 Hz Hippocampus-Theta, zwölf Minuten 12 Hz Konsolidierung, fünf Minuten 14 Hz. Für Lernen, das über die Prüfung hinaus hält.",
            descriptionEn = "Eighteen minutes of 7.83 Hz hippocampal theta, twelve minutes of 12 Hz consolidation, five minutes of 14 Hz. For learning that lasts beyond the exam.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 216f,
            sphere = SolfeggioSphereV4.GAIA_125,
            ambientDb = -14.0f,
            phases = listOf(
                p("Hippocampus-Theta", "Hippocampal theta", 18f, 10f, 7.83f, 216f,
                    RampCurveV2.SMOOTH_STEP),
                p("Konsolidierung", "Consolidation", 12f, 7.83f, 12f, 216f,
                    RampCurveV2.LINEAR),
                p("Festigen", "Securing", 5f, 12f, 14f, 216f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "lesefluss",
            title = "Lesefluss / Speed-Reading-Tunnel",
            titleEn = "Reading Flow / Speed Reading Tunnel",
            tagline = "Konstantes SMR, ruhiger Tunnel",
            taglineEn = "Constant SMR, calm tunnel",
            category = ProgramCategory.LEARNING,
            description = "Fünfunddreißig Minuten 14,5 Hz — ein ruhiger, gleichmäßiger Tunnel ohne Dramaturgie. Fünf Minuten 12 Hz zum Ausstieg. Für Lesen mit Tempo und Behaltenswert.",
            descriptionEn = "Thirty-five minutes of 14.5 Hz — a calm, even tunnel without dramaturgy. Five minutes of 12 Hz to exit. For reading with pace and retention.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 200f,
            sphere = SolfeggioSphereV4.KRISTALL_528,
            ambientDb = -15.0f,
            phases = listOf(
                p("SMR-Lesefluss", "SMR reading flow", 35f, 11f, 14.5f, 200f,
                    RampCurveV2.LINEAR),
                p("Ausstieg", "Exit", 5f, 14.5f, 12f, 200f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "schreibfluss",
            title = "Schreibfluss / Autoren-Trance",
            titleEn = "Writing Flow / Author Trance",
            tagline = "Alpha-Theta-Grenze, 42 Minuten",
            taglineEn = "Alpha-theta border, 42 minutes",
            category = ProgramCategory.CREATIVITY,
            description = "Zweiundvierzig Minuten auf 9,2 Hz, genau an der Alpha-Theta-Grenze. Acht Minuten Rückkehr. Die Sitzung, in der Sätze sich von selbst schreiben.",
            descriptionEn = "Forty-two minutes on 9.2 Hz, exactly at the alpha-theta border. Eight minutes of return. The session in which sentences write themselves.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 192f,
            sphere = SolfeggioSphereV4.HARFE_639,
            ambientDb = -13.0f,
            phases = listOf(
                p("Alpha-Schreibflow", "Alpha writing flow", 42f, 11f, 9.2f, 192f,
                    RampCurveV2.SMOOTH_STEP),
                p("Rückkehr", "Return", 8f, 9.2f, 11f, 192f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "universal_flow",
            title = "Universal-Flow / Mühelose Spitzenleistung",
            titleEn = "Universal Flow / Effortless Peak Performance",
            tagline = "Alpha-Theta-Kante, 35 Minuten",
            taglineEn = "Alpha-theta edge, 35 minutes",
            category = ProgramCategory.FLOW,
            description = "Fünfunddreißig Minuten auf 8,8 Hz, der Kante zwischen Alpha und Theta. Zehn Minuten 13 Hz zum Herausgehen. Für Leistung, die sich nicht anstrengt.",
            descriptionEn = "Thirty-five minutes on 8.8 Hz, the edge between alpha and theta. Ten minutes of 13 Hz to step out. For performance that does not strain.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 256f,
            sphere = SolfeggioSphereV4.PHI_GOLD_414,
            ambientDb = -13.0f,
            phases = listOf(
                p("Alpha-Theta-Kante", "Alpha-theta edge", 35f, 12f, 8.8f, 256f,
                    RampCurveV2.SMOOTH_STEP),
                p("Herausgehen", "Stepping out", 10f, 8.8f, 13f, 256f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "adhs_fokus_anker",
            title = "ADHS-Fokus-Anker / Ruhige Klarheit",
            titleEn = "ADHD Focus Anchor / Calm Clarity",
            tagline = "SMR 30 Minuten stabilisieren",
            taglineEn = "SMR stabilising for 30 minutes",
            category = ProgramCategory.FOCUS,
            description = "Dreißig Minuten 13,5 Hz SMR-Stabilisierung, fünf Minuten 12 Hz. Monaural, also auch ohne Kopfhörer wirksam. Ruhige Klarheit ohne Antrieb.",
            descriptionEn = "Thirty minutes of 13.5 Hz SMR stabilisation, five minutes of 12 Hz. Monaural, so it works without headphones. Calm clarity without drive.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierHz = 180f,
            sphere = SolfeggioSphereV4.ELYSIUM_432,
            ambientDb = -13.0f,
            phases = listOf(
                p("SMR-Stabilisierung", "SMR stabilisation", 30f, 10f, 13.5f, 180f,
                    RampCurveV2.LINEAR),
                p("Nachklang", "Afterglow", 5f, 13.5f, 12f, 180f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "aktivitaet_ztuendung",
            title = "Aktivität & Tatkraft-Zündung",
            titleEn = "Activation & Drive Ignition",
            tagline = "Hoch-Beta-Antrieb, 11 Minuten",
            taglineEn = "High beta drive, 11 minutes",
            category = ProgramCategory.ENERGY,
            description = "Fünf Minuten 15 Hz, elf Minuten 20 Hz High-Beta-Antrieb, vier Minuten 16 Hz. Kurz, klar und antriebsstark — für den Start in einen fordernden Tag.",
            descriptionEn = "Five minutes of 15 Hz, eleven minutes of 20 Hz high beta drive, four minutes of 16 Hz. Short, clear and driven — for the start into a demanding day.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 230f,
            sphere = SolfeggioSphereV4.ERDGOLD_396,
            ambientDb = -15.0f,
            phases = listOf(
                p("Hochfahren", "Spinning up", 5f, 10f, 15f, 230f,
                    RampCurveV2.LINEAR),
                p("High-Beta-Antrieb", "High beta drive", 11f, 20f, 20f, 230f,
                    RampCurveV2.LINEAR),
                p("Ausklang", "Wind-down", 4f, 20f, 16f, 230f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "rhetorik_souveraenitaet",
            title = "Redetalent & Rhetorik-Souveränität",
            titleEn = "Speaking Talent & Rhetorical Sovereignty",
            tagline = "Stimmruhe, dann Wortgewandtheit",
            taglineEn = "Vocal calm, then eloquence",
            category = ProgramCategory.LEADERSHIP,
            description = "Fünf Minuten 10,5 Hz Stimmruhe, zehn Minuten 16 Hz Wortgewandtheit mit 38-Hz-Impuls. Fünfzehn Minuten vor dem Auftritt oder dem Gespräch, das zählt.",
            descriptionEn = "Five minutes of 10.5 Hz vocal calm, ten minutes of 16 Hz eloquence with a 38 Hz impulse. Fifteen minutes before the appearance or the conversation that counts.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 210f,
            sphere = SolfeggioSphereV4.HERZKLANG_639,
            ambientDb = -15.0f,
            phases = listOf(
                p("Stimmruhe", "Vocal calm", 5f, 14f, 10.5f, 210f,
                    RampCurveV2.SMOOTH_STEP),
                p("Wortgewandtheit", "Eloquence", 10f, 16f, 16f, 210f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV4(
            id = "durchsetzungskraft",
            title = "Durchsetzungskraft & Alpha-Präsenz",
            titleEn = "Assertiveness & Alpha Presence",
            tagline = "SMR, Entschluss, eiskalte Ruhe",
            taglineEn = "SMR, resolve, ice-cold calm",
            category = ProgramCategory.LEADERSHIP,
            description = "Vier Minuten 13 Hz SMR, elf Minuten 18,5 Hz Entschlusskraft, fünf Minuten 14 Hz eiskalte Souveränität. Für Momente, in denen Klarheit zählt.",
            descriptionEn = "Four minutes of 13 Hz SMR, eleven minutes of 18.5 Hz resolve, five minutes of 14 Hz ice-cold sovereignty. For moments when clarity counts.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 220f,
            sphere = SolfeggioSphereV4.BERNSTEIN_174,
            ambientDb = -15.0f,
            phases = listOf(
                p("SMR", "SMR", 4f, 13f, 13f, 220f,
                    RampCurveV2.LINEAR),
                p("Entschlusskraft", "Resolve", 11f, 18.5f, 18.5f, 220f,
                    RampCurveV2.LINEAR),
                p("Eiskalte Souveränität", "Ice-cold sovereignty", 5f, 18.5f, 14f, 220f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "sozialer_erfolg",
            title = "Sozialer Erfolg & Magnetisches Charisma",
            titleEn = "Social Success & Magnetic Charisma",
            tagline = "Wärme öffnet, Präsenz hält",
            taglineEn = "Warmth opens, presence holds",
            category = ProgramCategory.LEADERSHIP,
            description = "Zehn Minuten 10,2 Hz entspannte Wärme, zehn Minuten 13,5 Hz wache Präsenz. Die Balance, die Menschen zugänglich macht, ohne beliebig zu werden.",
            descriptionEn = "Ten minutes of 10.2 Hz relaxed warmth, ten minutes of 13.5 Hz alert presence. The balance that makes people accessible without becoming arbitrary.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 216f,
            sphere = SolfeggioSphereV4.ENGELCHOR_528,
            ambientDb = -14.0f,
            phases = listOf(
                p("Entspannte Wärme", "Relaxed warmth", 10f, 12f, 10.2f, 216f,
                    RampCurveV2.SMOOTH_STEP),
                p("Wache Präsenz", "Alert presence", 10f, 10.2f, 13.5f, 216f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV4(
            id = "erfolg_fu-elle",
            title = "Erfolg aller Art / Fülle-Mindset",
            titleEn = "Success of All Kinds / Abundance Mindset",
            tagline = "Unterbewusstsein öffnet, Klarheit folgt",
            taglineEn = "Subconscious opens, clarity follows",
            category = ProgramCategory.SOVEREIGN,
            description = "Fünfzehn Minuten 7,83 Hz Unterbewusstseins-Öffnung, zehn Minuten 14 Hz Tatkraft, fünf Minuten 40 Hz Klarheit. Der klassische Aufbau für ein Vorhaben.",
            descriptionEn = "Fifteen minutes of 7.83 Hz subconscious opening, ten minutes of 14 Hz drive, five minutes of 40 Hz clarity. The classic build for an undertaking.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 264f,
            sphere = SolfeggioSphereV4.SOLARIS_528,
            ambientDb = -13.0f,
            phases = listOf(
                p("Unterbewusstsein öffnet", "Subconscious opens", 15f, 10f, 7.83f, 264f,
                    RampCurveV2.SMOOTH_STEP),
                p("Tatkraft", "Drive", 10f, 7.83f, 14f, 264f,
                    RampCurveV2.LINEAR),
                p("Klarheit", "Clarity", 5f, 14f, 40f, 264f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV4(
            id = "gute_laune",
            title = "Gute Laune & Serotonin-Lift",
            titleEn = "Good Mood & Serotonin Lift",
            tagline = "Euphorie-Alpha, dann Leichtigkeit",
            taglineEn = "Euphoric alpha, then lightness",
            category = ProgramCategory.MOOD,
            description = "Zehn Minuten 10,0 Hz Euphorie-Alpha, zehn Minuten 14 Hz frische Leichtigkeit. Zwanzig Minuten, die einen Tag drehen können.",
            descriptionEn = "Ten minutes of 10.0 Hz euphoric alpha, ten minutes of 14 Hz fresh lightness. Twenty minutes that can turn a day around.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 264f,
            sphere = SolfeggioSphereV4.ABENDROT_396,
            ambientDb = -13.0f,
            phases = listOf(
                p("Euphorie-Alpha", "Euphoric alpha", 10f, 10f, 10.0f, 264f,
                    RampCurveV2.LINEAR),
                p("Frische Leichtigkeit", "Fresh lightness", 10f, 10.0f, 14f, 264f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV4(
            id = "intuition_radar",
            title = "Intuition & Bauchgefühl-Radar",
            titleEn = "Intuition & Gut Feeling Radar",
            tagline = "Tiefen-Intuition, bewusste Übersetzung",
            taglineEn = "Deep intuition, conscious translation",
            category = ProgramCategory.DEPTH,
            description = "Zwanzig Minuten 6,3 Hz Tiefen-Intuition, zehn Minuten 9,0 Hz bewusste Übersetzung. Für Entscheidungen, bei denen das Bauchgefühl mehr weiß.",
            descriptionEn = "Twenty minutes of 6.3 Hz deep intuition, ten minutes of 9.0 Hz conscious translation. For decisions where gut feeling knows more.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 213f,
            sphere = SolfeggioSphereV4.STERNENTOR_852,
            ambientDb = -13.0f,
            phases = listOf(
                p("Tiefen-Intuition", "Deep intuition", 20f, 10f, 6.3f, 213f,
                    RampCurveV2.SMOOTH_STEP),
                p("Bewusste Übersetzung", "Conscious translation", 10f, 6.3f, 9.0f, 213f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "hypnopower",
            title = "Hypnopower / Tiefe Trance-Induktion",
            titleEn = "Hypno Power / Deep Trance Induction",
            tagline = "Theta wird zu Somnambulismus",
            taglineEn = "Theta becomes somnambulism",
            category = ProgramCategory.DEPTH,
            description = "Acht Minuten 7,0 Hz, zweiundzwanzig Minuten 4,5 Hz Somnambulismus-Theta, fünf Minuten 8 Hz Rückkehr. Die klassische Trance-Induktion.",
            descriptionEn = "Eight minutes of 7.0 Hz, twenty-two minutes of 4.5 Hz somnambulistic theta, five minutes of 8 Hz return. The classic trance induction.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 174f,
            sphere = SolfeggioSphereV4.SAMT_174,
            ambientDb = -12.0f,
            phases = listOf(
                p("Induktion", "Induction", 8f, 11f, 7.0f, 174f,
                    RampCurveV2.SMOOTH_STEP),
                p("Somnambulismus-Theta", "Somnambulistic theta", 22f, 7.0f, 4.5f, 174f,
                    RampCurveV2.LINEAR),
                p("Rückkehr", "Return", 5f, 4.5f, 8f, 174f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "autosuggestion",
            title = "Autosuggestion & Glaubenssatz-Anker",
            titleEn = "Autosuggestion & Belief Anchor",
            tagline = "Suggestibilität öffnen, versiegeln",
            taglineEn = "Open suggestibility, seal it",
            category = ProgramCategory.DEPTH,
            description = "Zwanzig Minuten 6,5 Hz maximale Suggestibilität, fünf Minuten 10 Hz Versiegelung. Für die Arbeit mit Glaubenssätzen.",
            descriptionEn = "Twenty minutes of 6.5 Hz maximum suggestibility, five minutes of 10 Hz sealing. For work with beliefs.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierHz = 198f,
            sphere = SolfeggioSphereV4.NEKTAR_285,
            ambientDb = -12.0f,
            phases = listOf(
                p("Max. Suggestibilität", "Max suggestibility", 20f, 10f, 6.5f, 198f,
                    RampCurveV2.SMOOTH_STEP),
                p("Versiegelung", "Sealing", 5f, 6.5f, 10f, 198f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "switchwords",
            title = "Switchwords-Resonanz / Trigger-Fokus",
            titleEn = "Switchword Resonance / Trigger Focus",
            tagline = "Unterbewusste Schnittstelle",
            taglineEn = "Subconscious interface",
            category = ProgramCategory.DEPTH,
            description = "Fünfzehn Minuten 7,5 Hz unterbewusste Schnittstelle, fünf Minuten 12 Hz Aktivierung. Kurz und triggernd.",
            descriptionEn = "Fifteen minutes of 7.5 Hz subconscious interface, five minutes of 12 Hz activation. Short and triggering.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 213f,
            sphere = SolfeggioSphereV4.TEMPEL_852,
            ambientDb = -13.0f,
            phases = listOf(
                p("Unterbewusste Schnittstelle", "Subconscious interface", 15f, 11f, 7.5f, 213f,
                    RampCurveV2.SMOOTH_STEP),
                p("Aktivierung", "Activation", 5f, 7.5f, 12f, 213f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV4(
            id = "tiefen_programmierung",
            title = "Tiefen-Programmierung vor dem Schlaf",
            titleEn = "Deep Programming Before Sleep",
            tagline = "Theta, dann Delta ohne Aufwachen",
            taglineEn = "Theta, then delta without waking",
            category = ProgramCategory.SLEEP,
            description = "Achtzehn Minuten 5,5 Hz Theta, zweiundzwanzig Minuten 2,5 Hz Delta. Kein Aufwach-Ramp — die Sitzung ist zum Schlafen gedacht.",
            descriptionEn = "Eighteen minutes of 5.5 Hz theta, twenty-two minutes of 2.5 Hz delta. No wake-up ramp — the session is meant for sleep.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 136.1f,
            sphere = SolfeggioSphereV4.NIRVANA_963,
            ambientDb = -11.0f,
            phases = listOf(
                p("Theta", "Theta", 18f, 10f, 5.5f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
                p("Delta", "Delta", 22f, 5.5f, 2.5f, 136.1f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV4(
            id = "sexxxxkraft",
            title = "Sexkraft & Sakrale Vitalität",
            titleEn = "Vital Force & Sacral Energy",
            tagline = "Sinnliche Präsenz, tiefe Energie",
            taglineEn = "Sensual presence, deep energy",
            category = ProgramCategory.ENERGY,
            description = "Zehn Minuten 8,0 Hz sinnliche Präsenz, zehn Minuten 6,5 Hz tiefe Körper-Energie, fünf Minuten 12 Hz Vitalität.",
            descriptionEn = "Ten minutes of 8.0 Hz sensual presence, ten minutes of 6.5 Hz deep body energy, five minutes of 12 Hz vitality.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 208.5f,
            sphere = SolfeggioSphereV4.ABENDROT_396,
            ambientDb = -13.0f,
            phases = listOf(
                p("Sinnliche Präsenz", "Sensual presence", 10f, 11f, 8.0f, 208.5f,
                    RampCurveV2.SMOOTH_STEP),
                p("Tiefe Körper-Energie", "Deep body energy", 10f, 8.0f, 6.5f, 208.5f,
                    RampCurveV2.LINEAR),
                p("Vitalität", "Vitality", 5f, 6.5f, 12f, 208.5f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "kundalini",
            title = "Kundalini-Erweckung / Aufsteigender Strom",
            titleEn = "Kundalini Awakening / Rising Current",
            tagline = "Von der Wurzel bis zur Krone",
            taglineEn = "From root to crown",
            category = ProgramCategory.ENERGY,
            description = "Acht Minuten Wurzel, zehn Minuten Sakral/Solar, zehn Minuten Herz, acht Minuten Kronen-Durchbruch, vier Minuten Erdung. Der volle Aufstieg.",
            descriptionEn = "Eight minutes root, ten minutes sacral/solar, ten minutes heart, eight minutes crown breakthrough, four minutes grounding. The full ascent.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 136.1f,
            sphere = SolfeggioSphereV4.KRONENLICHT_963,
            ambientDb = -13.0f,
            phases = listOf(
                p("Wurzel", "Root", 8f, 7.83f, 7.83f, 136.1f,
                    RampCurveV2.LINEAR),
                p("Sakral/Solar", "Sacral/solar", 10f, 7.83f, 6.0f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
                p("Herz", "Heart", 10f, 6.0f, 10.5f, 136.1f,
                    RampCurveV2.LINEAR),
                p("Kronen-Durchbruch", "Crown breakthrough", 8f, 10.5f, 40f, 136.1f,
                    RampCurveV2.LINEAR),
                p("Erdung", "Grounding", 4f, 40f, 10f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "sieben_chakren",
            title = "7-Chakren-Vollharmonisierung",
            titleEn = "Seven Chakra Harmonisation",
            tagline = "Sieben Phasen, steigende Träger",
            taglineEn = "Seven phases, rising carriers",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Exakt sieben Phasen à fünf Minuten, jede auf einem anderen Solfeggio-Träger: Wurzel, Sakral, Solarplexus, Herz, Hals, Stirn, Krone. Der Klassiker.",
            descriptionEn = "Exactly seven phases of five minutes each, each on a different Solfeggio carrier: root, sacral, solar plexus, heart, throat, brow, crown. The classic.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 198f,
            sphere = SolfeggioSphereV4.ELYSIUM_432,
            ambientDb = -13.0f,
            phases = listOf(
                p("Wurzel", "Root", 5f, 7.83f, 7.83f, 198f,
                    RampCurveV2.LINEAR),
                p("Sakral", "Sacral", 5f, 7.0f, 7.0f, 208.5f,
                    RampCurveV2.LINEAR),
                p("Solarplexus", "Solar plexus", 5f, 10.0f, 10.0f, 264f,
                    RampCurveV2.LINEAR),
                p("Herz", "Heart", 5f, 10.5f, 10.5f, 319.5f,
                    RampCurveV2.LINEAR),
                p("Hals", "Throat", 5f, 12.0f, 12.0f, 185.25f,
                    RampCurveV2.LINEAR),
                p("Stirn", "Brow", 5f, 6.5f, 6.5f, 213f,
                    RampCurveV2.LINEAR),
                p("Krone", "Crown", 5f, 40f, 40f, 240.75f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV4(
            id = "wurzel_urvertrauen",
            title = "Wurzel- & Urvertrauens-Kraft",
            titleEn = "Root & Primal Trust",
            tagline = "Schumann erdet, Delta trägt",
            taglineEn = "Schumann grounds, delta carries",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Fünfzehn Minuten 7,83 Hz Schumann, zehn Minuten 4,5 Hz tiefe Erdung. Monaural, ohne Kopfhörer wirksam.",
            descriptionEn = "Fifteen minutes of 7.83 Hz Schumann, ten minutes of 4.5 Hz deep grounding. Monaural, works without headphones.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierHz = 174f,
            sphere = SolfeggioSphereV4.SAMT_174,
            ambientDb = -12.0f,
            phases = listOf(
                p("Schumann", "Schumann", 15f, 10f, 7.83f, 174f,
                    RampCurveV2.SMOOTH_STEP),
                p("Tiefe Erdung", "Deep grounding", 10f, 7.83f, 4.5f, 174f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV4(
            id = "solarplexus_wille",
            title = "Solarplexus-Willenskraft",
            titleEn = "Solar Plexus Willpower",
            tagline = "SMR, innere Stärke, Klarheit",
            taglineEn = "SMR, inner strength, clarity",
            category = ProgramCategory.ENERGY,
            description = "Acht Minuten 14 Hz SMR, acht Minuten 17 Hz innere Stärke, vier Minuten 13 Hz. Kurz und kraftvoll.",
            descriptionEn = "Eight minutes of 14 Hz SMR, eight minutes of 17 Hz inner strength, four minutes of 13 Hz. Short and powerful.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 264f,
            sphere = SolfeggioSphereV4.PERLEN_285,
            ambientDb = -14.0f,
            phases = listOf(
                p("SMR", "SMR", 8f, 11f, 14f, 264f,
                    RampCurveV2.LINEAR),
                p("Innere Stärke", "Inner strength", 8f, 14f, 17f, 264f,
                    RampCurveV2.LINEAR),
                p("Ausklang", "Wind-down", 4f, 17f, 13f, 264f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "herz_kohaerenz",
            title = "Herz-Kohärenz & Ausstrahlung",
            titleEn = "Heart Coherence & Radiance",
            tagline = "Alpha öffnet, Herz-Harmonie",
            taglineEn = "Alpha opens, heart harmony",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Zwölf Minuten 10,0 Hz Alpha, dreizehn Minuten 7,83 Hz Herz-Harmonie. Für Ausstrahlung, die von innen kommt.",
            descriptionEn = "Twelve minutes of 10.0 Hz alpha, thirteen minutes of 7.83 Hz heart harmony. For radiance that comes from within.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 319.5f,
            sphere = SolfeggioSphereV4.HERZKLANG_639,
            ambientDb = -13.0f,
            phases = listOf(
                p("Alpha öffnet", "Alpha opens", 12f, 11f, 10.0f, 319.5f,
                    RampCurveV2.SMOOTH_STEP),
                p("Herz-Harmonie", "Heart harmony", 13f, 10.0f, 7.83f, 319.5f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV4(
            id = "drittes_auge",
            title = "Drittes-Auge-Klarheit",
            titleEn = "Third Eye Clarity",
            tagline = "Theta öffnet, Alpha integriert",
            taglineEn = "Theta opens, alpha integrates",
            category = ProgramCategory.DEPTH,
            description = "Zwanzig Minuten 6,0 Hz Theta, zehn Minuten 8,5 Hz Alpha-Integration. Für klare innere Bilder.",
            descriptionEn = "Twenty minutes of 6.0 Hz theta, ten minutes of 8.5 Hz alpha integration. For clear inner images.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 213f,
            sphere = SolfeggioSphereV4.STERNENTOR_852,
            ambientDb = -13.0f,
            phases = listOf(
                p("Theta öffnet", "Theta opens", 20f, 10f, 6.0f, 213f,
                    RampCurveV2.SMOOTH_STEP),
                p("Alpha-Integration", "Alpha integration", 10f, 6.0f, 8.5f, 213f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV4(
            id = "reine_lebensenergie",
            title = "Reine Lebensenergie / Chi- & Prana-Aufladung",
            titleEn = "Pure Life Energy / Chi & Prana Charge",
            tagline = "Aufladen, Vital-Fluss, Frische",
            taglineEn = "Charging, vital flow, freshness",
            category = ProgramCategory.ENERGY,
            description = "Zehn Minuten 7,83 Hz Aufladung, zehn Minuten 14 Hz Vital-Fluss, fünf Minuten 18 Hz Frische. Der aktive Abschluss.",
            descriptionEn = "Ten minutes of 7.83 Hz charging, ten minutes of 14 Hz vital flow, five minutes of 18 Hz freshness. The active close.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 136.1f,
            sphere = SolfeggioSphereV4.OM_KOSMOS_136,
            ambientDb = -13.0f,
            phases = listOf(
                p("Aufladung", "Charging", 10f, 10f, 7.83f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
                p("Vital-Fluss", "Vital flow", 10f, 7.83f, 14f, 136.1f,
                    RampCurveV2.LINEAR),
                p("Frische", "Freshness", 5f, 14f, 18f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
    )

    fun byId(id: String): MasterPresetV4? = ALL.firstOrNull { it.id == id }

    fun countsByCategory(): Map<ProgramCategory, Int> =
        ALL.groupingBy { it.category }.eachCount()
}
