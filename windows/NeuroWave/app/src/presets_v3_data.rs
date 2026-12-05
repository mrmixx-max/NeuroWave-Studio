//! DIE 23 NEURO-SOVEREIGN PRESETS (Vol. 3).
//!
//! AUS EINER QUELLE ERZEUGT (tools/gen_v3.py). Datenidentisch mit
//! `PresetsV3Data.kt`; aendern nur dort.

#![allow(dead_code)]

#![allow(clippy::needless_range_loop)]

use crate::model::{EntrainmentMode, FrequencyStage, ProgramCategory, RampCurve};
use crate::spheres_v3_data::SolfeggioSphereV3;

/// Ein Vol.-3-Preset mit Sphären-Kopplung und eigenem Startpegel.
pub struct NeuroPresetV3 {
    pub id: &'static str,
    pub title: &'static str,
    pub title_en: &'static str,
    pub tagline: &'static str,
    pub tagline_en: &'static str,
    pub category: ProgramCategory,
    pub description: &'static str,
    pub description_en: &'static str,
    pub method: EntrainmentMode,
    pub carrier_hz: f32,
    pub sphere: SolfeggioSphereV3,
    pub ambient_db: f32,
    pub stages: Vec<FrequencyStage>,
}

impl NeuroPresetV3 {
    pub fn total_minutes(&self) -> u32 {
        self.stages.iter().map(|s| s.minutes).sum()
    }
}

/// Alle 23 Presets.
pub fn neuro_presets_v3() -> Vec<NeuroPresetV3> {
    vec![
    NeuroPresetV3 {
        id: "neuro_plastizitaet_40",
        title: "Neuro-Plastizität 40 Hz",
        title_en: "Neuroplasticity 40 Hz",
        tagline: "SMR öffnet, Gamma synchronisiert",
        tagline_en: "SMR opens, gamma synchronises",
        category: ProgramCategory::Cognition,
        description: "Fünf Minuten SMR zum Ankommen, zwanzig Minuten 40-Hz-Gamma-Synchronisation als Kern, fünf Minuten Integration. Die klassische Sitzung für neuronale Plastizität.",
        description_en: "Five minutes of SMR to arrive, twenty minutes of 40 Hz gamma synchronisation as the core, five minutes of integration. The classic session for neural plasticity.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 256f32,
        sphere: SolfeggioSphereV3::VAKUUM_741,
        ambient_db: -16.0f32,
        stages: vec![
            FrequencyStage::new("Ankommen", 5, 10f32, 14f32, 256f32, 0.5)
                .en("Arriving").curve(RampCurve::Linear),
            FrequencyStage::new("Gamma-Synchronisation", 20, 40f32, 40f32, 256f32, 0.5)
                .en("Gamma synchronisation").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Integration", 5, 40f32, 12f32, 256f32, 0.5)
                .en("Integration").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "hyper_synthese",
        title: "Hyper-Synthese / Architektur-Denken",
        title_en: "Hyper Synthesis / Architecture Thinking",
        tagline: "Beta trägt, High-Gamma baut",
        tagline_en: "Beta carries, high gamma builds",
        category: ProgramCategory::Cognition,
        description: "Von ruhigem Beta über zwanzig Minuten High-Gamma bei 42 Hz zurück in den sensomotorischen Rhythmus. Für Entwürfe, die Struktur brauchen.",
        description_en: "From calm beta through twenty minutes of high gamma at 42 Hz back into the sensorimotor rhythm. For designs that need structure.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 240f32,
        sphere: SolfeggioSphereV3::SOLARIS_528,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("Grundierung", 15, 12f32, 16f32, 240f32, 0.5)
                .en("Grounding").curve(RampCurve::Linear),
            FrequencyStage::new("High-Gamma", 20, 42f32, 42f32, 240f32, 0.5)
                .en("High gamma").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("SMR-Rückkehr", 10, 42f32, 13.5f32, 240f32, 0.5)
                .en("SMR return").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "arbeitsgedaechtnis_turbo",
        title: "Arbeitsgedächtnis-Turbo",
        title_en: "Working Memory Turbo",
        tagline: "Beta hoch, Gamma-Impuls, Klarheit",
        tagline_en: "Beta up, gamma impulse, clarity",
        category: ProgramCategory::Cognition,
        description: "Zehn Minuten Beta zum Aufladen, zehn Minuten 38-Hz-Gamma-Impuls für die Spitzenlast, fünf Minuten Beruhigung. Kurz und wirksam.",
        description_en: "Ten minutes of beta to charge up, ten minutes of 38 Hz gamma impulse for peak load, five minutes of calm. Short and effective.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 220f32,
        sphere: SolfeggioSphereV3::LICHTVEKTOR_528,
        ambient_db: -16.0f32,
        stages: vec![
            FrequencyStage::new("Aufladen", 10, 12f32, 18f32, 220f32, 0.5)
                .en("Charging").curve(RampCurve::Linear),
            FrequencyStage::new("Gamma-Impuls", 10, 38f32, 38f32, 220f32, 0.5)
                .en("Gamma impulse").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Beruhigen", 5, 38f32, 15f32, 220f32, 0.5)
                .en("Settling").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "mathematische_stille",
        title: "Mathematische Stille / Code-Tunnel",
        title_en: "Mathematical Silence / Code Tunnel",
        tagline: "Konstantes SMR, kaum Ablenkung",
        tagline_en: "Steady SMR, almost no distraction",
        category: ProgramCategory::Focus,
        description: "Fünfundvierzig Minuten nahezu konstante 14,5 Hz. Kein Auf und Ab, keine Dramaturgie — nur ein ruhiger, weiter Tunnel für Arbeit, die Tiefe verlangt.",
        description_en: "Forty-five minutes of almost constant 14.5 Hz. No ups and downs, no dramaturgy — just a calm, wide tunnel for work that demands depth.",
        method: EntrainmentMode::Monaural,
        carrier_hz: 216f32,
        sphere: SolfeggioSphereV3::KOSMOS_432,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Eintauchen", 5, 11f32, 14.5f32, 216f32, 0.5)
                .en("Diving in").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Tunnel", 40, 14.5f32, 14.5f32, 216f32, 0.5)
                .en("Tunnel").curve(RampCurve::Linear),
            FrequencyStage::new("Auftauchen", 5, 14.5f32, 12f32, 216f32, 0.5)
                .en("Surfacing").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "schnell_lese_flow",
        title: "Schnell-Lese- & Aufnahme-Flow",
        title_en: "Speed Reading & Intake Flow",
        tagline: "Alpha öffnet, Schumann erdet",
        tagline_en: "Alpha opens, Schumann grounds",
        category: ProgramCategory::Learning,
        description: "Fünfzehn Minuten Alpha zum Öffnen, fünfzehn Minuten auf der Schumann-Frequenz zur Erdung, fünf Minuten zurück. Für Lesen mit Behaltenswert.",
        description_en: "Fifteen minutes of alpha to open, fifteen minutes on the Schumann frequency to ground, five minutes back. For reading that sticks.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 200f32,
        sphere: SolfeggioSphereV3::SCHUMANN_125,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Öffnen", 15, 12f32, 9.5f32, 200f32, 0.5)
                .en("Opening").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Schumann-Erdung", 15, 7.83f32, 7.83f32, 200f32, 0.5)
                .en("Schumann grounding").curve(RampCurve::Linear),
            FrequencyStage::new("Zurück", 5, 7.83f32, 13f32, 200f32, 0.5)
                .en("Back").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "praezisions_audit",
        title: "Präzisions-Audit / Fehler-Radar",
        title_en: "Precision Audit / Error Radar",
        tagline: "Low-Beta für den Blick fürs Detail",
        tagline_en: "Low beta for the eye for detail",
        category: ProgramCategory::Focus,
        description: "Fünfundzwanzig Minuten Low-Beta um 16,5 Hz — der Bereich, in dem Fehler sichtbar werden, ohne dass der Blick hektisch wird. Danach fünf Minuten Ausklang.",
        description_en: "Twenty-five minutes of low beta around 16.5 Hz — the range where mistakes become visible without the eye turning hectic. Then five minutes of wind-down.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 240f32,
        sphere: SolfeggioSphereV3::PRISMA_741,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("Einschwingen", 5, 14f32, 16.5f32, 240f32, 0.5)
                .en("Settling in").curve(RampCurve::Linear),
            FrequencyStage::new("Scan", 20, 16.5f32, 16.5f32, 240f32, 0.5)
                .en("Scan").curve(RampCurve::Linear),
            FrequencyStage::new("Ausklang", 5, 16.5f32, 14f32, 240f32, 0.5)
                .en("Wind-down").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "goldener_schnitt_flow",
        title: "Goldener-Schnitt-Flow",
        title_en: "Golden Ratio Flow",
        tagline: "Alpha im Phi-Verhältnis getragen",
        tagline_en: "Alpha carried in phi ratio",
        category: ProgramCategory::Creativity,
        description: "Zweiunddreißig Minuten Alpha-Flow auf der Goldenen-Schnitt-Sphäre, acht Minuten Rückkehr. Eine Sitzung ohne Kanten, für Arbeit, die sich selbst trägt.",
        description_en: "Thirty-two minutes of alpha flow on the golden ratio sphere, eight minutes of return. A session without edges, for work that carries itself.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 256f32,
        sphere: SolfeggioSphereV3::PHI_414,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Einatmen", 8, 11f32, 8.8f32, 256f32, 0.5)
                .en("Inhaling").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Phi-Flow", 24, 8.8f32, 8.8f32, 256f32, 0.5)
                .en("Phi flow").curve(RampCurve::Linear),
            FrequencyStage::new("Ausatmen", 8, 8.8f32, 11f32, 256f32, 0.5)
                .en("Exhaling").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "theta_inkubator",
        title: "Theta-Inkubator / Durchbruch",
        title_en: "Theta Incubator / Breakthrough",
        tagline: "Theta reifen lassen, Gamma ernten",
        tagline_en: "Let theta ripen, harvest gamma",
        category: ProgramCategory::Creativity,
        description: "Zweiundzwanzig Minuten Theta zum Reifenlassen eines Problems, sechs Minuten 40-Hz-Gamma für den Einfall, sieben Minuten zum Festhalten.",
        description_en: "Twenty-two minutes of theta to let a problem ripen, six minutes of 40 Hz gamma for the idea, seven minutes to hold it.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 192f32,
        sphere: SolfeggioSphereV3::KINETIK_417,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Reifen", 22, 10f32, 5.8f32, 192f32, 0.5)
                .en("Ripening").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Aha-Gamma", 6, 40f32, 40f32, 192f32, 0.5)
                .en("Aha gamma").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Festhalten", 7, 40f32, 10f32, 192f32, 0.5)
                .en("Holding").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "kompositions_trance",
        title: "Kompositions- & Schreib-Trance",
        title_en: "Composition & Writing Trance",
        tagline: "An der Alpha-Theta-Grenze bleiben",
        tagline_en: "Stay at the alpha-theta border",
        category: ProgramCategory::Creativity,
        description: "Achtunddreißig Minuten genau an der Grenze zwischen Alpha und Theta — dem Zustand, in dem Sätze sich von selbst schreiben. Sieben Minuten Rückkehr.",
        description_en: "Thirty-eight minutes exactly at the border between alpha and theta — the state in which sentences write themselves. Seven minutes of return.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 174f32,
        sphere: SolfeggioSphereV3::HARMONIE_639,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Grenze", 38, 11f32, 7.5f32, 174f32, 0.5)
                .en("Border").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Rückkehr", 7, 7.5f32, 10.5f32, 174f32, 0.5)
                .en("Return").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "paradigmen_wechsel",
        title: "Paradigmen-Wechsel / Querdenken",
        title_en: "Paradigm Shift / Lateral Thinking",
        tagline: "Theta löst, SMR fixiert neu",
        tagline_en: "Theta loosens, SMR fixes anew",
        category: ProgramCategory::Creativity,
        description: "Achtzehn Minuten Theta zum Auflösen der alten Ordnung, zwölf Minuten SMR, um die neue zu halten. Für Momente, in denen das Bisherige nicht mehr trägt.",
        description_en: "Eighteen minutes of theta to dissolve the old order, twelve minutes of SMR to hold the new one. For moments when the previous no longer carries.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 208.5f32,
        sphere: SolfeggioSphereV3::WANDEL_417,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Auflösen", 18, 12f32, 6.5f32, 208.5f32, 0.5)
                .en("Dissolving").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Fixieren", 12, 6.5f32, 14f32, 208.5f32, 0.5)
                .en("Fixing").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "aesthetische_synaeasthesie",
        title: "Ästhetische Synästhesie",
        title_en: "Aesthetic Synaesthesia",
        tagline: "Theta öffnet, Farben werden hörbar",
        tagline_en: "Theta opens, colours become audible",
        category: ProgramCategory::Creativity,
        description: "Zwanzig Minuten Theta auf dem Smaragd-Chor, zehn Minuten Alpha zum Verankern. Für Gestalter, die nicht in Worten denken.",
        description_en: "Twenty minutes of theta on the emerald choir, ten minutes of alpha to anchor. For designers who do not think in words.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 216f32,
        sphere: SolfeggioSphereV3::SMARAGD_528,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Öffnen", 20, 10f32, 6.2f32, 216f32, 0.5)
                .en("Opening").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Verankern", 10, 6.2f32, 9.5f32, 216f32, 0.5)
                .en("Anchoring").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "stimm_resonanz",
        title: "Stimm- & Sprach-Resonanz",
        title_en: "Voice & Speech Resonance",
        tagline: "Präsenz im Körper verankern",
        tagline_en: "Anchor presence in the body",
        category: ProgramCategory::Leadership,
        description: "Zwölf Minuten SMR zum Zentrieren, acht Minuten Präsenz im Stimmbereich. Kurz, vor dem Auftritt oder dem Gespräch, das zählt.",
        description_en: "Twelve minutes of SMR to centre, eight minutes of presence in the vocal range. Short, before the appearance or the conversation that counts.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 210f32,
        sphere: SolfeggioSphereV3::RESONANZ_639,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("Zentrieren", 12, 10f32, 13.5f32, 210f32, 0.5)
                .en("Centring").curve(RampCurve::Linear),
            FrequencyStage::new("Präsenz", 8, 13.5f32, 16f32, 210f32, 0.5)
                .en("Presence").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "somatische_ruhe",
        title: "Somatische Schmerz- & Spannungs-Ruhe",
        title_en: "Somatic Pain & Tension Ease",
        tagline: "Tiefe Theta-Delta-Ruhe im Fundament",
        tagline_en: "Deep theta-delta rest in the foundation",
        category: ProgramCategory::Equilibrium,
        description: "Fünfzehn Minuten tiefes Theta, zwanzig Minuten Delta. Auf dem Obsidian-Fundament, das den Körper trägt, ohne zu drängen.",
        description_en: "Fifteen minutes of deep theta, twenty minutes of delta. On the obsidian foundation that carries the body without pushing.",
        method: EntrainmentMode::Monaural,
        carrier_hz: 174f32,
        sphere: SolfeggioSphereV3::OBSIDIAN_174,
        ambient_db: -11.0f32,
        stages: vec![
            FrequencyStage::new("Entlasten", 15, 10f32, 4.0f32, 174f32, 0.5)
                .en("Releasing").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Ruhen", 20, 4.0f32, 2.0f32, 174f32, 0.5)
                .en("Resting").curve(RampCurve::Linear),
        ],
    },
    NeuroPresetV3 {
        id: "zell_regeneration",
        title: "Zell-Regeneration & Tiefen-Erholung",
        title_en: "Cell Regeneration & Deep Recovery",
        tagline: "Delta zieht in die Tiefe",
        tagline_en: "Delta draws into the depth",
        category: ProgramCategory::Sleep,
        description: "Zwanzig Minuten Delta, fünfundzwanzig Minuten Tief-Delta. Die längste Ruhe der Vol. 3, gedacht für die Nacht oder den freien Tag.",
        description_en: "Twenty minutes of delta, twenty-five minutes of deep delta. The longest rest in Vol. 3, meant for the night or the free day.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 142.5f32,
        sphere: SolfeggioSphereV3::ZELLMATRIX_285,
        ambient_db: -12.0f32,
        stages: vec![
            FrequencyStage::new("Absenken", 20, 9f32, 3.5f32, 142.5f32, 0.5)
                .en("Lowering").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Tiefen-Delta", 25, 3.5f32, 1.5f32, 142.5f32, 0.5)
                .en("Deep delta").curve(RampCurve::Linear),
        ],
    },
    NeuroPresetV3 {
        id: "mikro_regeneration",
        title: "Mikro-Regeneration / 18-Min-Reboot",
        title_en: "Micro Regeneration / 18 Min Reboot",
        tagline: "Kurz raus, klar zurück",
        tagline_en: "Briefly out, clearly back",
        category: ProgramCategory::Equilibrium,
        description: "Zwölf Minuten Theta, sechs Minuten Aufwach-Rampe. Achtzehn Minuten, die einen ganzen Nachmittag umdrehen können.",
        description_en: "Twelve minutes of theta, six minutes of wake-up ramp. Eighteen minutes that can turn a whole afternoon around.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 160f32,
        sphere: SolfeggioSphereV3::QUARZ_285,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Theta", 12, 11f32, 4.8f32, 160f32, 0.5)
                .en("Theta").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Aufwachen", 6, 4.8f32, 15f32, 160f32, 0.5)
                .en("Waking").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "cortisol_katharsis",
        title: "Cortisol-Katharsis / Druck-Ablass",
        title_en: "Cortisol Catharsis / Pressure Release",
        tagline: "Druck raus, langsam",
        tagline_en: "Pressure out, slowly",
        category: ProgramCategory::Equilibrium,
        description: "Zehn Minuten Alpha zum Öffnen, fünfzehn Minuten Theta zum Ausleiten. Auf der Katharsis-Sphäre, die den Druck nicht bekämpft, sondern abführt.",
        description_en: "Ten minutes of alpha to open, fifteen minutes of theta to drain. On the catharsis sphere that does not fight pressure but leads it away.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 198f32,
        sphere: SolfeggioSphereV3::KATHARSIS_396,
        ambient_db: -12.0f32,
        stages: vec![
            FrequencyStage::new("Öffnen", 10, 16f32, 9.0f32, 198f32, 0.5)
                .en("Opening").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Ausleiten", 15, 9.0f32, 5.5f32, 198f32, 0.5)
                .en("Draining").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "erdungs_anker",
        title: "Erdungs-Anker / Nervensystem-Reset",
        title_en: "Grounding Anchor / Nervous System Reset",
        tagline: "Schumann-Frequenz trägt 24 Minuten",
        tagline_en: "Schumann frequency carries 24 minutes",
        category: ProgramCategory::Depth,
        description: "Vierundzwanzig Minuten auf 7,83 Hz, danach sechs Minuten zurück. Wenn der Tag zu schnell war und das Nervensystem nach unten muss.",
        description_en: "Twenty-four minutes on 7.83 Hz, then six minutes back. For when the day was too fast and the nervous system needs to come down.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 136.1f32,
        sphere: SolfeggioSphereV3::ERDBEFREIUNG_396,
        ambient_db: -12.0f32,
        stages: vec![
            FrequencyStage::new("Ankommen", 6, 12f32, 7.83f32, 136.1f32, 0.5)
                .en("Arriving").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Erdung", 18, 7.83f32, 7.83f32, 136.1f32, 0.5)
                .en("Grounding").curve(RampCurve::Linear),
            FrequencyStage::new("Zurück", 6, 7.83f32, 10f32, 136.1f32, 0.5)
                .en("Back").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "basalt_tiefschlaf",
        title: "Basalt-Tiefschlaf",
        title_en: "Basalt Deep Sleep",
        tagline: "Sechzig Minuten bis in die Stille",
        tagline_en: "Sixty minutes into the silence",
        category: ProgramCategory::Sleep,
        description: "Zwölf Minuten Theta, achtzehn Minuten Delta, dreißig Minuten Tief-Delta. Kein Aufwachen am Ende — die Sitzung ist zum Schlafen gedacht.",
        description_en: "Twelve minutes of theta, eighteen minutes of delta, thirty minutes of deep delta. No waking at the end — the session is meant for sleep.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 136.1f32,
        sphere: SolfeggioSphereV3::BASALT_174,
        ambient_db: -10.0f32,
        stages: vec![
            FrequencyStage::new("Einschlafen", 12, 9f32, 4.5f32, 136.1f32, 0.5)
                .en("Falling asleep").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Delta", 18, 4.5f32, 2.0f32, 136.1f32, 0.5)
                .en("Delta").curve(RampCurve::Linear),
            FrequencyStage::new("Tief-Delta", 30, 2.0f32, 0.9f32, 136.1f32, 0.5)
                .en("Deep delta").curve(RampCurve::Linear),
        ],
    },
    NeuroPresetV3 {
        id: "hermetische_stille",
        title: "Hermetische Stille / Gedanken-Stopp",
        title_en: "Hermetic Silence / Thought Stop",
        tagline: "Theta wird zu Stille",
        tagline_en: "Theta becomes silence",
        category: ProgramCategory::Depth,
        description: "Fünfzehn Minuten Theta, zwanzig Minuten tiefes Theta. Auf dem Om-Kern, der nicht denkt, sondern trägt. Für Momente mit zu vielen Gedanken.",
        description_en: "Fifteen minutes of theta, twenty minutes of deep theta. On the Om core that does not think but carries. For moments with too many thoughts.",
        method: EntrainmentMode::Monaural,
        carrier_hz: 136.1f32,
        sphere: SolfeggioSphereV3::OM_136,
        ambient_db: -12.0f32,
        stages: vec![
            FrequencyStage::new("Leiser", 15, 11f32, 6.0f32, 136.1f32, 0.5)
                .en("Quieter").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Stille", 20, 6.0f32, 4.2f32, 136.1f32, 0.5)
                .en("Silence").curve(RampCurve::Linear),
        ],
    },
    NeuroPresetV3 {
        id: "drittes_auge_fokus",
        title: "Drittes-Auge-Fokus / Tiefen-Intuition",
        title_en: "Third Eye Focus / Deep Intuition",
        tagline: "Theta öffnet den inneren Raum",
        tagline_en: "Theta opens the inner space",
        category: ProgramCategory::Depth,
        description: "Fünfundzwanzig Minuten Theta, zehn Minuten Alpha. Die Aether-Sphäre atmet mit, damit die Aufmerksamkeit nicht greift, sondern schaut.",
        description_en: "Twenty-five minutes of theta, ten minutes of alpha. The ether sphere breathes along, so attention does not grasp but looks.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 213f32,
        sphere: SolfeggioSphereV3::AETHER_852,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Innerer Raum", 25, 10f32, 6.3f32, 213f32, 0.5)
                .en("Inner space").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Alpha-Rückkehr", 10, 6.3f32, 8.5f32, 213f32, 0.5)
                .en("Alpha return").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "astrale_schwelle",
        title: "Astrale Schwelle / Hypnagogia-Pro",
        title_en: "Astral Threshold / Hypnagogia Pro",
        tagline: "An der Schwelle bleiben, nicht fallen",
        tagline_en: "Stay at the threshold, do not fall",
        category: ProgramCategory::Depth,
        description: "Fünfzehn Minuten Theta, zwanzig Minuten Grenz-Delta, zehn Minuten Wach-Theta. Die schwierigste Balance der Vol. 3: tief, aber wach.",
        description_en: "Fifteen minutes of theta, twenty minutes of threshold delta, ten minutes of waking theta. The hardest balance in Vol. 3: deep, but awake.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 180f32,
        sphere: SolfeggioSphereV3::ASTRAL_852,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Schwelle", 15, 10f32, 5.2f32, 180f32, 0.5)
                .en("Threshold").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Grenz-Delta", 20, 5.2f32, 3.6f32, 180f32, 0.5)
                .en("Threshold delta").curve(RampCurve::Linear),
            FrequencyStage::new("Wach-Theta", 10, 3.6f32, 6.5f32, 180f32, 0.5)
                .en("Waking theta").curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "kronen_kohaerenz",
        title: "Kronen-Kohärenz / Lambda-Brücke",
        title_en: "Crown Coherence / Lambda Bridge",
        tagline: "Schumann öffnet, Gamma verbindet",
        tagline_en: "Schumann opens, gamma connects",
        category: ProgramCategory::Sovereign,
        description: "Zehn Minuten Schumann, zwölf Minuten 40-Hz-Gamma-Kohärenz, acht Minuten Rückkehr. Die höchste und zugleich geerdetste Sitzung der Reihe.",
        description_en: "Ten minutes of Schumann, twelve minutes of 40 Hz gamma coherence, eight minutes of return. The highest and at the same time most grounded session in the series.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 240.75f32,
        sphere: SolfeggioSphereV3::SINGULARITAET_963,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Öffnen", 10, 10f32, 7.83f32, 240.75f32, 0.5)
                .en("Opening").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Gamma-Kohärenz", 12, 7.83f32, 40f32, 240.75f32, 0.5)
                .en("Gamma coherence").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Rückkehr", 8, 40f32, 8f32, 240.75f32, 0.5)
                .en("Return").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    NeuroPresetV3 {
        id: "platin_epsilon",
        title: "Platin-Epsilon / Absolute Tiefe",
        title_en: "Platinum Epsilon / Absolute Depth",
        tagline: "Fünfzig Minuten unter allem",
        tagline_en: "Fifty minutes beneath everything",
        category: ProgramCategory::Depth,
        description: "Fünfzehn Minuten Delta, fünfunddreißig Minuten Epsilon. Die tiefste Sitzung der Vol. 3 — nichts soll hier gearbeitet werden.",
        description_en: "Fifteen minutes of delta, thirty-five minutes of epsilon. The deepest session in Vol. 3 — nothing is meant to be worked on here.",
        method: EntrainmentMode::Monaural,
        carrier_hz: 120.375f32,
        sphere: SolfeggioSphereV3::PLATIN_963,
        ambient_db: -11.0f32,
        stages: vec![
            FrequencyStage::new("Loslassen", 15, 8f32, 3.0f32, 120.375f32, 0.5)
                .en("Letting go").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Epsilon", 35, 3.0f32, 0.5f32, 120.375f32, 0.5)
                .en("Epsilon").curve(RampCurve::Linear),
        ],
    },
    ]
}

/// Ergebnis einer Auswertung: Schwebung und Traegerfrequenz.
pub struct BeatCarrier {
    pub beat_hz: f32,
    pub carrier_hz: f32,
}

/// Frequenzlage zum Zeitpunkt `elapsed_sec`.
///
/// Vor dem Start gilt der Anfang der ersten Phase, nach dem Ende das Ende
/// der letzten Phase. Innerhalb einer Phase wird nach der Rampenkurve
/// interpoliert - wortgleich zur Kotlin-Fassung `evaluatePhase`.
pub fn evaluate_phase(preset: &NeuroPresetV3, elapsed_sec: f32) -> BeatCarrier {
    let phases = &preset.stages;
    if elapsed_sec <= 0.0 {
        let p = &phases[0];
        return BeatCarrier { beat_hz: p.start_hz, carrier_hz: p.carrier_hz };
    }
    let mut acc = 0.0f32;
    for p in phases.iter() {
        let dur = p.minutes as f32 * 60.0;
        if elapsed_sec < acc + dur {
            let t = if dur <= 0.0 { 1.0 } else { (elapsed_sec - acc) / dur };
            let k = p.ramp_curve.shape(t);
            return BeatCarrier {
                beat_hz: p.start_hz + (p.end_hz - p.start_hz) * k,
                carrier_hz: p.carrier_hz,
            };
        }
        acc += dur;
    }
    let last = &phases[phases.len() - 1];
    BeatCarrier { beat_hz: last.end_hz, carrier_hz: last.carrier_hz }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn genau_23_presets() {
        assert_eq!(neuro_presets_v3().len(), 23);
    }

    #[test]
    fn alle_phasen_summen_zur_gesamtdauer() {
        for p in neuro_presets_v3() {
            let sum: u32 = p.stages.iter().map(|s| s.minutes).sum();
            assert_eq!(sum, p.total_minutes(), "{}: Phasensumme weicht ab", p.id);
            assert!(sum > 0, "{}: keine Dauer", p.id);
        }
    }

    #[test]
    fn evaluate_phase_an_drei_zeitpunkten() {
        for p in neuro_presets_v3() {
            let total = p.total_minutes() as f32 * 60.0;
            let a = evaluate_phase(&p, 0.0);
            let b = evaluate_phase(&p, total * 0.5);
            let c = evaluate_phase(&p, total);
            for v in [a.beat_hz, a.carrier_hz, b.beat_hz, b.carrier_hz, c.beat_hz, c.carrier_hz] {
                assert!(v.is_finite(), "{}: NaN/Inf", p.id);
                assert!(v > 0.0, "{}: Frequenz {v} <= 0", p.id);
            }
            assert!((a.beat_hz - p.stages[0].start_hz).abs() < 1e-3, "{}: Startwert", p.id);
            let last = p.stages.last().unwrap();
            assert!((c.beat_hz - last.end_hz).abs() < 1e-3, "{}: Endwert", p.id);
        }
    }

    #[test]
    fn alle_23_sphaeren_sind_gekoppelt() {
        let mut used: Vec<&str> = neuro_presets_v3()
            .iter()
            .map(|p| p.sphere.topology())
            .collect();
        used.sort_unstable();
        used.dedup();
        assert_eq!(used.len(), 23, "nur {} Topologien gekoppelt", used.len());
    }
}
