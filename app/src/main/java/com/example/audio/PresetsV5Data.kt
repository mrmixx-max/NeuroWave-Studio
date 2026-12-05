package com.example.audio

import com.example.model.Lang
import com.example.model.ProgramCategory

/** DIE 30 ALLERGENIALSTEN MASTER-PRESETS (Vol. 5). */
object PresetsV5Data {

    data class MasterPresetV5(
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
        val sphere: DarkSpaceDroneV5,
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
            val l = phases.last()
            return BeatCarrier(l.endBeatHz, l.carrierHz)
        }

        fun beatAt(e: Float): Float = evaluatePhase(e).beatHz
        fun carrierAt(e: Float): Float = evaluatePhase(e).carrierHz
        fun remainingSec(e: Float): Float = (totalSeconds - e).coerceAtLeast(0f)
        fun progress(e: Float): Float =
            if (totalSeconds <= 0f) 1f else (e / totalSeconds).coerceIn(0f, 1f)
    }

    private fun p(name: String, nameEn: String, min: Float, start: Float,
                  end: Float, carrier: Float, curve: RampCurveV2) =
        PresetPhase(name, min, start, end, carrier, curve)

    val ALL: List<MasterPresetV5> = listOf(
        MasterPresetV5(
            id = "souveraenitaet",
            title = "Souveränität & Unerschütterlichkeit",
            titleEn = "Sovereignty & Unshakeability",
            tagline = "SMR-Schild, stoische Ruhe, Präsenz",
            taglineEn = "SMR shield, stoic calm, presence",
            category = ProgramCategory.SOVEREIGN,
            description = "Zwölf Minuten SMR-Schild, acht Minuten stoische Ruhe, fünf Minuten Präsenz. Für Momente, in denen nichts und niemand dich aus der Mitte bringt.",
            descriptionEn = "Twelve minutes of SMR shield, eight minutes of stoic calm, five minutes of presence. For moments when nothing and no one pulls you out of the centre.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierHz = 180f,
            sphere = DarkSpaceDroneV5.OBSIDIAN_NEBEL_174,
            ambientDb = -13.0f,
            phases = listOf(
                p("SMR-Schild", "SMR shield", 12f, 14f, 12.0f, 180f,
                    RampCurveV2.SMOOTH_STEP),
                p("Stoische Ruhe", "Stoic calm", 8f, 12.0f, 9.5f, 180f,
                    RampCurveV2.LINEAR),
                p("Präsenz", "Presence", 5f, 9.5f, 13f, 180f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "souveraene_fuehrung",
            title = "Souveräne Führungskraft / Leadership-Allrounder",
            titleEn = "Sovereign Leadership / All-Rounder",
            tagline = "Überblick, Autorität, Entschluss",
            taglineEn = "Overview, authority, resolve",
            category = ProgramCategory.LEADERSHIP,
            description = "Sieben Minuten Alpha-Überblick, acht Minuten klare Autorität, fünf Minuten Entschlusskraft. Der Allrounder vor jeder Führungsaufgabe.",
            descriptionEn = "Seven minutes of alpha overview, eight minutes of clear authority, five minutes of resolve. The all-rounder before any leadership task.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 210f,
            sphere = DarkSpaceDroneV5.EREBUS_SAMT_174,
            ambientDb = -14.0f,
            phases = listOf(
                p("Alpha-Überblick", "Alpha overview", 7f, 15f, 10.5f, 210f,
                    RampCurveV2.SMOOTH_STEP),
                p("Klare Autorität", "Clear authority", 8f, 10.5f, 14.5f, 210f,
                    RampCurveV2.LINEAR),
                p("Entschlusskraft", "Resolve", 5f, 14.5f, 18f, 210f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "confidence",
            title = "Confidence & Selbstvertrauen",
            titleEn = "Confidence & Self-Trust",
            tagline = "Innere Sicherheit, Präsenz, Ausstrahlung",
            taglineEn = "Inner safety, presence, radiance",
            category = ProgramCategory.SOVEREIGN,
            description = "Acht Minuten innere Sicherheit, acht Minuten kraftvolle Präsenz, vier Minuten Ausstrahlung. Zwanzig Minuten, die den Rücken aufrichten.",
            descriptionEn = "Eight minutes of inner safety, eight minutes of powerful presence, four minutes of radiance. Twenty minutes that straighten the back.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 220f,
            sphere = DarkSpaceDroneV5.EVENT_HORIZON_396,
            ambientDb = -14.0f,
            phases = listOf(
                p("Innere Sicherheit", "Inner safety", 8f, 12f, 10.0f, 220f,
                    RampCurveV2.SMOOTH_STEP),
                p("Kraftvolle Präsenz", "Powerful presence", 8f, 10.0f, 15f, 220f,
                    RampCurveV2.LINEAR),
                p("Ausstrahlung", "Radiance", 4f, 15f, 18f, 220f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "resilienz",
            title = "Resilienz & Druck-Immunität",
            titleEn = "Resilience & Pressure Immunity",
            tagline = "SMR-Stabilität, Erdung, Tatkraft",
            taglineEn = "SMR stability, grounding, drive",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Vierzehn Minuten SMR-Stabilität, sechs Minuten Schumann-Erdung, fünf Minuten Tatkraft. Wenn der Druck steigt und du ruhig bleiben willst.",
            descriptionEn = "Fourteen minutes of SMR stability, six minutes of Schumann grounding, five minutes of drive. For when pressure rises and you want to stay calm.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 198f,
            sphere = DarkSpaceDroneV5.GAIA_NACHT_125,
            ambientDb = -13.0f,
            phases = listOf(
                p("SMR-Stabilität", "SMR stability", 14f, 16f, 12.5f, 198f,
                    RampCurveV2.SMOOTH_STEP),
                p("Schumann-Erdung", "Schumann grounding", 6f, 12.5f, 7.83f, 198f,
                    RampCurveV2.LINEAR),
                p("Tatkraft", "Drive", 5f, 7.83f, 13.5f, 198f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "patience",
            title = "Patience / Stoische Geduld",
            titleEn = "Patience / Stoic Patience",
            tagline = "Tiefe Gelassenheit, ruhige Wachheit",
            taglineEn = "Deep serenity, calm alertness",
            category = ProgramCategory.DEPTH,
            description = "Achtzehn Minuten tiefe Gelassenheit, sieben Minuten ruhige Wachheit. Für das Wartenkönnen, das in einer lauten Welt selten geworden ist.",
            descriptionEn = "Eighteen minutes of deep serenity, seven minutes of calm alertness. For the ability to wait, which has become rare in a loud world.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 174f,
            sphere = DarkSpaceDroneV5.OM_ABYSS_136,
            ambientDb = -12.0f,
            phases = listOf(
                p("Tiefe Gelassenheit", "Deep serenity", 18f, 13f, 8.8f, 174f,
                    RampCurveV2.SMOOTH_STEP),
                p("Ruhige Wachheit", "Calm alertness", 7f, 8.8f, 10.5f, 174f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "weisheit",
            title = "Weisheit & Strategischer Weitblick",
            titleEn = "Wisdom & Strategic Foresight",
            tagline = "Perspektive, Synthese, Ruhe",
            taglineEn = "Perspective, synthesis, calm",
            category = ProgramCategory.SOVEREIGN,
            description = "Achtzehn Minuten Tiefen-Perspektive, sieben Minuten Synthese-Klarheit, zehn Minuten Ruhe. Für Entscheidungen, die weit über den Tag hinausreichen.",
            descriptionEn = "Eighteen minutes of deep perspective, seven minutes of synthesis clarity, ten minutes of calm. For decisions that reach far beyond the day.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 216f,
            sphere = DarkSpaceDroneV5.ANDROMEDA_432,
            ambientDb = -13.0f,
            phases = listOf(
                p("Tiefen-Perspektive", "Deep perspective", 18f, 11f, 7.2f, 216f,
                    RampCurveV2.SMOOTH_STEP),
                p("Synthese-Klarheit", "Synthesis clarity", 7f, 7.2f, 40f, 216f,
                    RampCurveV2.LINEAR),
                p("Ruhe", "Calm", 10f, 40f, 10f, 216f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "wissenschaft",
            title = "Wissenschaftlichkeit & Empirische Präzision",
            titleEn = "Scientific Rigour & Empirical Precision",
            tagline = "Low-Beta-Logik, Verifikation",
            taglineEn = "Low beta logic, verification",
            category = ProgramCategory.FOCUS,
            description = "Fünfundzwanzig Minuten Low-Beta-Logik, zehn Minuten Muster-Verifikation, fünf Minuten Ruhe. Für Arbeit, die Belege braucht statt Meinungen.",
            descriptionEn = "Twenty-five minutes of low beta logic, ten minutes of pattern verification, five minutes of calm. For work that needs evidence rather than opinion.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 240f,
            sphere = DarkSpaceDroneV5.NEPTUN_741,
            ambientDb = -15.0f,
            phases = listOf(
                p("Low-Beta-Logik", "Low beta logic", 25f, 12f, 15.5f, 240f,
                    RampCurveV2.LINEAR),
                p("Muster-Verifikation", "Pattern verification", 10f, 15.5f, 40f, 240f,
                    RampCurveV2.LINEAR),
                p("Ruhe", "Calm", 5f, 40f, 14f, 240f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "forschung",
            title = "Forschungsdrang & Entdeckergeist",
            titleEn = "Research Drive & Spirit of Discovery",
            tagline = "Neugier, Recherche, Durchbruch",
            taglineEn = "Curiosity, research, breakthrough",
            category = ProgramCategory.LEARNING,
            description = "Zwölf Minuten Neugier-Theta, fünfzehn Minuten Recherche-Fokus, acht Minuten Durchbruch. Für das Offene, das noch niemand gesehen hat.",
            descriptionEn = "Twelve minutes of curiosity theta, fifteen minutes of research focus, eight minutes of breakthrough. For the open question no one has seen yet.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 220f,
            sphere = DarkSpaceDroneV5.HYPERRAUM_417,
            ambientDb = -14.0f,
            phases = listOf(
                p("Neugier-Theta", "Curiosity theta", 12f, 10f, 7.5f, 220f,
                    RampCurveV2.SMOOTH_STEP),
                p("Recherche-Fokus", "Research focus", 15f, 7.5f, 18f, 220f,
                    RampCurveV2.LINEAR),
                p("Durchbruch", "Breakthrough", 8f, 18f, 40f, 220f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "produktivitaet",
            title = "Produktivität & Deep Execution",
            titleEn = "Productivity & Deep Execution",
            tagline = "Beta-Tunnel, 35 Minuten",
            taglineEn = "Beta tunnel, 35 minutes",
            category = ProgramCategory.FOCUS,
            description = "Fünfunddreißig Minuten Beta-Tunnel, zehn Minuten SMR-Ausklang. Kein Auf und Ab — nur ein ruhiger, tiefer Gang durch die Arbeit.",
            descriptionEn = "Thirty-five minutes of beta tunnel, ten minutes of SMR wind-down. No ups and downs — just a calm, deep gear through the work.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 240f,
            sphere = DarkSpaceDroneV5.VAKUUM_STILLE_741,
            ambientDb = -15.0f,
            phases = listOf(
                p("Beta-Tunnel", "Beta tunnel", 35f, 12f, 16.5f, 240f,
                    RampCurveV2.LINEAR),
                p("SMR-Ausklang", "SMR wind-down", 10f, 16.5f, 14f, 240f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "universal_flow",
            title = "Flow aller Art / Universal-Flow",
            titleEn = "Flow of All Kinds / Universal Flow",
            tagline = "Alpha-Theta-Kante, 35 Minuten",
            taglineEn = "Alpha-theta edge, 35 minutes",
            category = ProgramCategory.FLOW,
            description = "Fünfunddreißig Minuten auf der Alpha-Theta-Kante, zehn Minuten Rückkehr. Für Leistung, die sich nicht anstrengt.",
            descriptionEn = "Thirty-five minutes on the alpha-theta edge, ten minutes of return. For performance that does not strain.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 256f,
            sphere = DarkSpaceDroneV5.PHI_KOSMOS_414,
            ambientDb = -13.0f,
            phases = listOf(
                p("Alpha-Theta-Kante", "Alpha-theta edge", 35f, 12f, 8.8f, 256f,
                    RampCurveV2.SMOOTH_STEP),
                p("Rückkehr", "Return", 10f, 8.8f, 12.5f, 256f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "minimalismus",
            title = "Minimalismus & Geistige Klarheit",
            titleEn = "Minimalism & Mental Clarity",
            tagline = "Reiz-Reduktion, pure Stille",
            taglineEn = "Stimulus reduction, pure silence",
            category = ProgramCategory.DEPTH,
            description = "Fünfzehn Minuten Reiz-Reduktion, zehn Minuten pure Stille. Wenn zu viel da ist und du weniger brauchst.",
            descriptionEn = "Fifteen minutes of stimulus reduction, ten minutes of pure silence. For when there is too much and you need less.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 216f,
            sphere = DarkSpaceDroneV5.DEEP_VOID_963,
            ambientDb = -14.0f,
            phases = listOf(
                p("Reiz-Reduktion", "Stimulus reduction", 15f, 14f, 10.0f, 216f,
                    RampCurveV2.SMOOTH_STEP),
                p("Pure Stille", "Pure silence", 10f, 10.0f, 7.83f, 216f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "ordnung",
            title = "Sauberkeit & Innere Ordnung",
            titleEn = "Clarity & Inner Order",
            tagline = "SMR-Struktur, Umsetzung",
            taglineEn = "SMR structure, execution",
            category = ProgramCategory.FOCUS,
            description = "Achtzehn Minuten SMR-Struktur, sieben Minuten Umsetzungs-Klarheit. Für das Aufräumen, das im Kopf beginnt.",
            descriptionEn = "Eighteen minutes of SMR structure, seven minutes of execution clarity. For the tidying that begins in the head.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 200f,
            sphere = DarkSpaceDroneV5.KOMET_528,
            ambientDb = -15.0f,
            phases = listOf(
                p("SMR-Struktur", "SMR structure", 18f, 11f, 14.0f, 200f,
                    RampCurveV2.LINEAR),
                p("Umsetzungs-Klarheit", "Execution clarity", 7f, 14.0f, 16f, 200f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "wohlstand",
            title = "Wohlstand & Fülle-Resonanz",
            titleEn = "Prosperity & Abundance Resonance",
            tagline = "Fülle öffnet, Umsetzung, Chancen",
            taglineEn = "Abundance opens, execution, chances",
            category = ProgramCategory.SOVEREIGN,
            description = "Fünfzehn Minuten Fülle-Öffnung, zehn Minuten Umsetzungs-Fokus, fünf Minuten Chancen-Radar. Der klassische Aufbau für ein Vorhaben.",
            descriptionEn = "Fifteen minutes of abundance opening, ten minutes of execution focus, five minutes of chance radar. The classic build for an undertaking.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 264f,
            sphere = DarkSpaceDroneV5.HELIOS_NACHT_528,
            ambientDb = -13.0f,
            phases = listOf(
                p("Fülle-Öffnung", "Abundance opening", 15f, 10f, 7.83f, 264f,
                    RampCurveV2.SMOOTH_STEP),
                p("Umsetzungs-Fokus", "Execution focus", 10f, 7.83f, 14f, 264f,
                    RampCurveV2.LINEAR),
                p("Chancen-Radar", "Chance radar", 5f, 14f, 40f, 264f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "fortschritt",
            title = "Fortschritt & Wachstumsmindset",
            titleEn = "Progress & Growth Mindset",
            tagline = "SMR, Momentum, Upgrade",
            taglineEn = "SMR, momentum, upgrade",
            category = ProgramCategory.ENERGY,
            description = "Zehn Minuten SMR, zwölf Minuten Momentum, acht Minuten Upgrade-Peak. Für den Sprung, der noch nicht da ist.",
            descriptionEn = "Ten minutes of SMR, twelve minutes of momentum, eight minutes of upgrade peak. For the leap that has not happened yet.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 208.5f,
            sphere = DarkSpaceDroneV5.STERNENSTAUB_417,
            ambientDb = -14.0f,
            phases = listOf(
                p("SMR", "SMR", 10f, 11f, 14f, 208.5f,
                    RampCurveV2.LINEAR),
                p("Momentum", "Momentum", 12f, 14f, 18f, 208.5f,
                    RampCurveV2.LINEAR),
                p("Upgrade-Peak", "Upgrade peak", 8f, 18f, 40f, 208.5f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "superstimmung",
            title = "Superstimmung & Dopamin-Lift",
            titleEn = "Super Mood & Dopamine Lift",
            tagline = "Euphorie-Alpha, frische Energie",
            taglineEn = "Euphoric alpha, fresh energy",
            category = ProgramCategory.MOOD,
            description = "Zehn Minuten Euphorie-Alpha, zehn Minuten frische Energie. Zwanzig Minuten, die einen Tag drehen.",
            descriptionEn = "Ten minutes of euphoric alpha, ten minutes of fresh energy. Twenty minutes that turn a day.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 264f,
            sphere = DarkSpaceDroneV5.NACHTNEBEL_396,
            ambientDb = -13.0f,
            phases = listOf(
                p("Euphorie-Alpha", "Euphoric alpha", 10f, 10f, 10.5f, 264f,
                    RampCurveV2.LINEAR),
                p("Frische Energie", "Fresh energy", 10f, 10.5f, 15f, 264f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "glueckseligkeit",
            title = "Glückseligkeit / Bliss-Kohärenz",
            titleEn = "Bliss / Bliss Coherence",
            tagline = "Tiefe Bliss-Welle, 12 Minuten",
            taglineEn = "Deep bliss wave, 12 minutes",
            category = ProgramCategory.MOOD,
            description = "Zwölf Minuten 7,83 Hz, zwölf Minuten tiefe Bliss-Welle, sechs Minuten Rückkehr. Für den Zustand, in dem nichts fehlt.",
            descriptionEn = "Twelve minutes of 7.83 Hz, twelve minutes of deep bliss wave, six minutes of return. For the state in which nothing is missing.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 264f,
            sphere = DarkSpaceDroneV5.CHOR_DER_TIEFE_528,
            ambientDb = -13.0f,
            phases = listOf(
                p("Öffnung", "Opening", 12f, 10f, 7.83f, 264f,
                    RampCurveV2.SMOOTH_STEP),
                p("Tiefe Bliss-Welle", "Deep bliss wave", 12f, 7.83f, 6.0f, 264f,
                    RampCurveV2.LINEAR),
                p("Rückkehr", "Return", 6f, 6.0f, 10f, 264f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "vitalitaet",
            title = "Lust am Leben & Pure Vitalität",
            titleEn = "Joy of Life & Pure Vitality",
            tagline = "Lebensfreude, Tatendrang",
            taglineEn = "Joy of life, drive",
            category = ProgramCategory.ENERGY,
            description = "Zehn Minuten Lebensfreude, zehn Minuten Tatendrang, fünf Minuten Ruhe. Für den Tag, der noch vor dir liegt.",
            descriptionEn = "Ten minutes of joy of life, ten minutes of drive, five minutes of calm. For the day still ahead of you.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 216f,
            sphere = DarkSpaceDroneV5.PULSAR_285,
            ambientDb = -14.0f,
            phases = listOf(
                p("Lebensfreude", "Joy of life", 10f, 10f, 12f, 216f,
                    RampCurveV2.LINEAR),
                p("Tatendrang", "Drive", 10f, 12f, 16f, 216f,
                    RampCurveV2.LINEAR),
                p("Ruhe", "Calm", 5f, 16f, 14f, 216f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "liebesglueck",
            title = "Liebesglück & Herz-Magnetismus",
            titleEn = "Love & Heart Magnetism",
            tagline = "Herz öffnet, tiefe Verbundenheit",
            taglineEn = "Heart opens, deep connection",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Fünfzehn Minuten Herz-Öffnung, fünfzehn Minuten tiefe Verbundenheit. Für Nähe, die nicht drängt.",
            descriptionEn = "Fifteen minutes of heart opening, fifteen minutes of deep connection. For closeness that does not push.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 319.5f,
            sphere = DarkSpaceDroneV5.VENUS_ORBIT_639,
            ambientDb = -13.0f,
            phases = listOf(
                p("Herz-Öffnung", "Heart opening", 15f, 11f, 10.0f, 319.5f,
                    RampCurveV2.SMOOTH_STEP),
                p("Tiefe Verbundenheit", "Deep connection", 15f, 10.0f, 7.83f, 319.5f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "testosteron",
            title = "Testosteron-Vitalität & Antrieb",
            titleEn = "Vitality & Drive",
            tagline = "Beta-Aktivierung, High-Beta-Power",
            taglineEn = "Beta activation, high beta power",
            category = ProgramCategory.ENERGY,
            description = "Acht Minuten Beta-Aktivierung, zwölf Minuten High-Beta-Power, fünf Minuten stabile Dominanz. Klar und antriebsstark.",
            descriptionEn = "Eight minutes of beta activation, twelve minutes of high beta power, five minutes of stable dominance. Clear and driven.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierHz = 198f,
            sphere = DarkSpaceDroneV5.EREBUS_SAMT_174,
            ambientDb = -14.0f,
            phases = listOf(
                p("Beta-Aktivierung", "Beta activation", 8f, 12f, 16f, 198f,
                    RampCurveV2.LINEAR),
                p("High-Beta-Power", "High beta power", 12f, 16f, 20f, 198f,
                    RampCurveV2.LINEAR),
                p("Stabile Dominanz", "Stable dominance", 5f, 20f, 14f, 198f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "hgh_delta",
            title = "Wachstumshormon-Tiefschlaf / HGH-Delta",
            titleEn = "Deep Sleep / HGH Delta",
            tagline = "Kein Aufwach-Ramp, 55 Minuten",
            taglineEn = "No wake ramp, 55 minutes",
            category = ProgramCategory.SLEEP,
            description = "Fünf Minuten Alpha, zehn Minuten Theta, fünfzehn Minuten Delta, fünfundzwanzig Minuten Tief-Delta. Kein Aufwachen am Ende.",
            descriptionEn = "Five minutes of alpha, ten minutes of theta, fifteen minutes of delta, twenty-five minutes of deep delta. No waking at the end.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 136.1f,
            sphere = DarkSpaceDroneV5.OBSIDIAN_NEBEL_174,
            ambientDb = -10.0f,
            phases = listOf(
                p("Alpha", "Alpha", 5f, 10f, 10f, 136.1f,
                    RampCurveV2.LINEAR),
                p("Theta", "Theta", 10f, 10f, 5.0f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
                p("Delta", "Delta", 15f, 5.0f, 2.0f, 136.1f,
                    RampCurveV2.LINEAR),
                p("Tief-Delta", "Deep delta", 25f, 2.0f, 1.05f, 136.1f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "tiefen_meditation",
            title = "Tiefen-Meditation & Kosmische Stille",
            titleEn = "Deep Meditation & Cosmic Silence",
            tagline = "Theta, Tief-Theta, Rückkehr",
            taglineEn = "Theta, deep theta, return",
            category = ProgramCategory.DEPTH,
            description = "Fünfzehn Minuten Theta, zwanzig Minuten Tief-Theta, fünf Minuten Rückkehr. Für den Raum hinter den Gedanken.",
            descriptionEn = "Fifteen minutes of theta, twenty minutes of deep theta, five minutes of return. For the space behind thoughts.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierHz = 136.1f,
            sphere = DarkSpaceDroneV5.ORION_852,
            ambientDb = -12.0f,
            phases = listOf(
                p("Theta", "Theta", 15f, 10f, 6.0f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
                p("Tief-Theta", "Deep theta", 20f, 6.0f, 4.0f, 136.1f,
                    RampCurveV2.LINEAR),
                p("Rückkehr", "Return", 5f, 4.0f, 8f, 136.1f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "autosuggestion_v5",
            title = "Autosuggestion & Unterbewusstseins-Code",
            titleEn = "Autosuggestion & Subconscious Code",
            tagline = "Suggestibilität, Verankerung",
            taglineEn = "Suggestibility, anchoring",
            category = ProgramCategory.DEPTH,
            description = "Zweiundzwanzig Minuten maximale Suggestibilität, acht Minuten Verankerung. Für die Arbeit mit dem eigenen Code.",
            descriptionEn = "Twenty-two minutes of maximum suggestibility, eight minutes of anchoring. For work with your own code.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 174f,
            sphere = DarkSpaceDroneV5.QUASAR_285,
            ambientDb = -12.0f,
            phases = listOf(
                p("Max. Suggestibilität", "Max suggestibility", 22f, 10f, 6.5f, 174f,
                    RampCurveV2.SMOOTH_STEP),
                p("Verankerung", "Anchoring", 8f, 6.5f, 10f, 174f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "kreativer_herz_flow",
            title = "Kreativer Herz-Flow / Künstler-Trance",
            titleEn = "Creative Heart Flow / Artist Trance",
            tagline = "Alpha-Theta-Brücke, 32 Minuten",
            taglineEn = "Alpha-theta bridge, 32 minutes",
            category = ProgramCategory.CREATIVITY,
            description = "Zweiunddreißig Minuten Alpha-Theta-Brücke, acht Minuten Rückkehr. Für das, was aus dem Herzen kommt.",
            descriptionEn = "Thirty-two minutes of alpha-theta bridge, eight minutes of return. For what comes from the heart.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 319.5f,
            sphere = DarkSpaceDroneV5.LYRA_639,
            ambientDb = -13.0f,
            phases = listOf(
                p("Alpha-Theta-Brücke", "Alpha-theta bridge", 32f, 11f, 7.5f, 319.5f,
                    RampCurveV2.SMOOTH_STEP),
                p("Rückkehr", "Return", 8f, 7.5f, 10.5f, 319.5f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "kronen_meditation",
            title = "Kronen-Meditation / Absolute Transzendenz",
            titleEn = "Crown Meditation / Absolute Transcendence",
            tagline = "Theta, Gamma, Stille",
            taglineEn = "Theta, gamma, silence",
            category = ProgramCategory.DEPTH,
            description = "Achtzehn Minuten Theta, zwölf Minuten Gamma-Kohärenz, fünfzehn Minuten Stille. Der höchste Punkt der Reihe.",
            descriptionEn = "Eighteen minutes of theta, twelve minutes of gamma coherence, fifteen minutes of silence. The highest point in the series.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 240.75f,
            sphere = DarkSpaceDroneV5.SINGULARITAET_963,
            ambientDb = -13.0f,
            phases = listOf(
                p("Theta", "Theta", 18f, 10f, 5.5f, 240.75f,
                    RampCurveV2.SMOOTH_STEP),
                p("Gamma-Kohärenz", "Gamma coherence", 12f, 5.5f, 40f, 240.75f,
                    RampCurveV2.LINEAR),
                p("Stille", "Silence", 15f, 40f, 3.5f, 240.75f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "manifestation",
            title = "Manifestation & Realitäts-Fokus",
            titleEn = "Manifestation & Reality Focus",
            tagline = "Anker, Visualisierung, Versiegelung",
            taglineEn = "Anchor, visualisation, sealing",
            category = ProgramCategory.SOVEREIGN,
            description = "Zwölf Minuten Schumann-Anker, fünfzehn Minuten Theta-Visualisierung, acht Minuten Gamma-Versiegelung.",
            descriptionEn = "Twelve minutes of Schumann anchor, fifteen minutes of theta visualisation, eight minutes of gamma sealing.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 264f,
            sphere = DarkSpaceDroneV5.HELIOS_NACHT_528,
            ambientDb = -13.0f,
            phases = listOf(
                p("Schumann-Anker", "Schumann anchor", 12f, 10f, 7.83f, 264f,
                    RampCurveV2.SMOOTH_STEP),
                p("Theta-Visualisierung", "Theta visualisation", 15f, 7.83f, 5.5f, 264f,
                    RampCurveV2.LINEAR),
                p("Gamma-Versiegelung", "Gamma sealing", 8f, 5.5f, 40f, 264f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "materialisierung",
            title = "Materialisierung & Umsetzungs-Kraft",
            titleEn = "Materialisation & Execution Power",
            tagline = "Bauplan, Verdichtung, Tatkraft",
            taglineEn = "Blueprint, densification, drive",
            category = ProgramCategory.SOVEREIGN,
            description = "Vierzehn Minuten Bauplan-Theta, zehn Minuten SMR-Verdichtung, sechs Minuten Tatkraft. Vom Gedanken zur Sache.",
            descriptionEn = "Fourteen minutes of blueprint theta, ten minutes of SMR densification, six minutes of drive. From thought to thing.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierHz = 208.5f,
            sphere = DarkSpaceDroneV5.EVENT_HORIZON_396,
            ambientDb = -13.0f,
            phases = listOf(
                p("Bauplan-Theta", "Blueprint theta", 14f, 11f, 6.3f, 208.5f,
                    RampCurveV2.SMOOTH_STEP),
                p("SMR-Verdichtung", "SMR densification", 10f, 6.3f, 14f, 208.5f,
                    RampCurveV2.LINEAR),
                p("Tatkraft", "Drive", 6f, 14f, 18f, 208.5f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "wunschverwirklichung",
            title = "Wunschverwirklichung & Ziel-Magnetismus",
            titleEn = "Wish Fulfilment & Goal Magnetism",
            tagline = "Brücke, Alpha-Vertrauen",
            taglineEn = "Bridge, alpha trust",
            category = ProgramCategory.SOVEREIGN,
            description = "Achtzehn Minuten Unterbewusstseins-Brücke, zwölf Minuten Alpha-Vertrauen. Für das, was du wirklich willst.",
            descriptionEn = "Eighteen minutes of subconscious bridge, twelve minutes of alpha trust. For what you really want.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 216f,
            sphere = DarkSpaceDroneV5.CHOR_DER_TIEFE_528,
            ambientDb = -13.0f,
            phases = listOf(
                p("Unterbewusstseins-Brücke", "Subconscious bridge", 18f, 10f, 6.8f, 216f,
                    RampCurveV2.SMOOTH_STEP),
                p("Alpha-Vertrauen", "Alpha trust", 12f, 6.8f, 10.5f, 216f,
                    RampCurveV2.LINEAR),
            )
        ),
        MasterPresetV5(
            id = "zell_verjuengung",
            title = "Zell-Verjüngung & Regenerations-Code",
            titleEn = "Cell Rejuvenation & Regeneration Code",
            tagline = "Theta-Reset, Tiefen-Delta, Erwachen",
            taglineEn = "Theta reset, deep delta, awakening",
            category = ProgramCategory.SLEEP,
            description = "Fünfzehn Minuten Theta-Reset, fünfundzwanzig Minuten Tiefen-Delta-Regeneration, fünf Minuten Vital-Erwachen.",
            descriptionEn = "Fifteen minutes of theta reset, twenty-five minutes of deep delta regeneration, five minutes of vital awakening.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierHz = 142.5f,
            sphere = DarkSpaceDroneV5.QUASAR_285,
            ambientDb = -11.0f,
            phases = listOf(
                p("Theta-Reset", "Theta reset", 15f, 10f, 4.5f, 142.5f,
                    RampCurveV2.SMOOTH_STEP),
                p("Tiefen-Delta", "Deep delta", 25f, 4.5f, 1.8f, 142.5f,
                    RampCurveV2.LINEAR),
                p("Vital-Erwachen", "Vital awakening", 5f, 1.8f, 7.83f, 142.5f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "eidetisches_gedaechtnis",
            title = "Fotographisches Gedächtnis / Eidetic Recall",
            titleEn = "Photographic Memory / Eidetic Recall",
            tagline = "Aufnahme, Speicherung, Abruf",
            taglineEn = "Intake, storage, recall",
            category = ProgramCategory.LEARNING,
            description = "Vierzehn Minuten Hippocampus-Aufnahme, vierzehn Minuten visuelle Gamma-Speicherung, sieben Minuten Abruf-SMR.",
            descriptionEn = "Fourteen minutes of hippocampal intake, fourteen minutes of visual gamma storage, seven minutes of recall SMR.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 256f,
            sphere = DarkSpaceDroneV5.VAKUUM_STILLE_741,
            ambientDb = -15.0f,
            phases = listOf(
                p("Hippocampus-Aufnahme", "Hippocampal intake", 14f, 11f, 7.83f, 256f,
                    RampCurveV2.SMOOTH_STEP),
                p("Gamma-Speicherung", "Gamma storage", 14f, 7.83f, 40f, 256f,
                    RampCurveV2.LINEAR),
                p("Abruf-SMR", "Recall SMR", 7f, 40f, 13.5f, 256f,
                    RampCurveV2.SMOOTH_STEP),
            )
        ),
        MasterPresetV5(
            id = "tiefen_durchdringung",
            title = "Verstehen aller Art / Tiefen-Durchdringung",
            titleEn = "Understanding of All Kinds / Deep Comprehension",
            tagline = "Überblick, Koppelung, Aha",
            taglineEn = "Overview, coupling, aha",
            category = ProgramCategory.COGNITION,
            description = "Zwölf Minuten Alpha-Überblick, vierzehn Minuten Tiefen-Koppelung, vierzehn Minuten Aha-Synthese.",
            descriptionEn = "Twelve minutes of alpha overview, fourteen minutes of deep coupling, fourteen minutes of aha synthesis.",
            method = EntrainmentMethodV2.HYBRID,
            carrierHz = 240f,
            sphere = DarkSpaceDroneV5.ANDROMEDA_432,
            ambientDb = -14.0f,
            phases = listOf(
                p("Alpha-Überblick", "Alpha overview", 12f, 12f, 8.5f, 240f,
                    RampCurveV2.SMOOTH_STEP),
                p("Tiefen-Koppelung", "Deep coupling", 14f, 8.5f, 6.0f, 240f,
                    RampCurveV2.LINEAR),
                p("Aha-Synthese", "Aha synthesis", 14f, 6.0f, 40f, 240f,
                    RampCurveV2.LINEAR),
            )
        ),
    )

    fun byId(id: String): MasterPresetV5? = ALL.firstOrNull { it.id == id }
}
