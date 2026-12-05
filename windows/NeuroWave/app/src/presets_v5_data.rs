//! DIE 30 ALLERGENIALSTEN MASTER-PRESETS (Vol. 5).
//! AUS EINER QUELLE ERZEUGT (tools/gen_v5.py).

#![allow(clippy::needless_range_loop)]

use crate::model::{EntrainmentMode, FrequencyStage, ProgramCategory, RampCurve};
use crate::spheres_v5_data::DarkSpaceDroneV5;

#[allow(dead_code)]  // tagline/carrier/ambient_db: Anzeige & Parity
pub struct MasterPresetV5 {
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
    pub sphere: DarkSpaceDroneV5,
    pub ambient_db: f32,
    pub stages: Vec<FrequencyStage>,
}

impl MasterPresetV5 {
#[allow(dead_code)]  // Parity-API: von cargo test genutzt
    pub fn total_minutes(&self) -> u32 {
        self.stages.iter().map(|s| s.minutes).sum()
    }
}

pub fn master_presets_v5() -> Vec<MasterPresetV5> {
    vec![
    MasterPresetV5 {
        id: "souveraenitaet",
        title: "Souveränität & Unerschütterlichkeit",
        title_en: "Sovereignty & Unshakeability",
        tagline: "SMR-Schild, stoische Ruhe, Präsenz",
        tagline_en: "SMR shield, stoic calm, presence",
        category: ProgramCategory::Sovereign,
        description: "Zwölf Minuten SMR-Schild, acht Minuten stoische Ruhe, fünf Minuten Präsenz. Für Momente, in denen nichts und niemand dich aus der Mitte bringt.",
        description_en: "Twelve minutes of SMR shield, eight minutes of stoic calm, five minutes of presence. For moments when nothing and no one pulls you out of the centre.",
        method: EntrainmentMode::Monaural,
        carrier_hz: 180f32,
        sphere: DarkSpaceDroneV5::OBSIDIAN_NEBEL_174,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("SMR-Schild", 12, 14f32, 12.0f32, 180f32, 0.5)
                .en("SMR shield").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Stoische Ruhe", 8, 12.0f32, 9.5f32, 180f32, 0.5)
                .en("Stoic calm").curve(RampCurve::Linear),
            FrequencyStage::new("Präsenz", 5, 9.5f32, 13f32, 180f32, 0.5)
                .en("Presence").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "souveraene_fuehrung",
        title: "Souveräne Führungskraft / Leadership-Allrounder",
        title_en: "Sovereign Leadership / All-Rounder",
        tagline: "Überblick, Autorität, Entschluss",
        tagline_en: "Overview, authority, resolve",
        category: ProgramCategory::Leadership,
        description: "Sieben Minuten Alpha-Überblick, acht Minuten klare Autorität, fünf Minuten Entschlusskraft. Der Allrounder vor jeder Führungsaufgabe.",
        description_en: "Seven minutes of alpha overview, eight minutes of clear authority, five minutes of resolve. The all-rounder before any leadership task.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 210f32,
        sphere: DarkSpaceDroneV5::EREBUS_SAMT_174,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Alpha-Überblick", 7, 15f32, 10.5f32, 210f32, 0.5)
                .en("Alpha overview").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Klare Autorität", 8, 10.5f32, 14.5f32, 210f32, 0.5)
                .en("Clear authority").curve(RampCurve::Linear),
            FrequencyStage::new("Entschlusskraft", 5, 14.5f32, 18f32, 210f32, 0.5)
                .en("Resolve").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "confidence",
        title: "Confidence & Selbstvertrauen",
        title_en: "Confidence & Self-Trust",
        tagline: "Innere Sicherheit, Präsenz, Ausstrahlung",
        tagline_en: "Inner safety, presence, radiance",
        category: ProgramCategory::Sovereign,
        description: "Acht Minuten innere Sicherheit, acht Minuten kraftvolle Präsenz, vier Minuten Ausstrahlung. Zwanzig Minuten, die den Rücken aufrichten.",
        description_en: "Eight minutes of inner safety, eight minutes of powerful presence, four minutes of radiance. Twenty minutes that straighten the back.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 220f32,
        sphere: DarkSpaceDroneV5::EVENT_HORIZON_396,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Innere Sicherheit", 8, 12f32, 10.0f32, 220f32, 0.5)
                .en("Inner safety").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Kraftvolle Präsenz", 8, 10.0f32, 15f32, 220f32, 0.5)
                .en("Powerful presence").curve(RampCurve::Linear),
            FrequencyStage::new("Ausstrahlung", 4, 15f32, 18f32, 220f32, 0.5)
                .en("Radiance").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "resilienz",
        title: "Resilienz & Druck-Immunität",
        title_en: "Resilience & Pressure Immunity",
        tagline: "SMR-Stabilität, Erdung, Tatkraft",
        tagline_en: "SMR stability, grounding, drive",
        category: ProgramCategory::Equilibrium,
        description: "Vierzehn Minuten SMR-Stabilität, sechs Minuten Schumann-Erdung, fünf Minuten Tatkraft. Wenn der Druck steigt und du ruhig bleiben willst.",
        description_en: "Fourteen minutes of SMR stability, six minutes of Schumann grounding, five minutes of drive. For when pressure rises and you want to stay calm.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 198f32,
        sphere: DarkSpaceDroneV5::GAIA_NACHT_125,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("SMR-Stabilität", 14, 16f32, 12.5f32, 198f32, 0.5)
                .en("SMR stability").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Schumann-Erdung", 6, 12.5f32, 7.83f32, 198f32, 0.5)
                .en("Schumann grounding").curve(RampCurve::Linear),
            FrequencyStage::new("Tatkraft", 5, 7.83f32, 13.5f32, 198f32, 0.5)
                .en("Drive").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "patience",
        title: "Patience / Stoische Geduld",
        title_en: "Patience / Stoic Patience",
        tagline: "Tiefe Gelassenheit, ruhige Wachheit",
        tagline_en: "Deep serenity, calm alertness",
        category: ProgramCategory::Depth,
        description: "Achtzehn Minuten tiefe Gelassenheit, sieben Minuten ruhige Wachheit. Für das Wartenkönnen, das in einer lauten Welt selten geworden ist.",
        description_en: "Eighteen minutes of deep serenity, seven minutes of calm alertness. For the ability to wait, which has become rare in a loud world.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 174f32,
        sphere: DarkSpaceDroneV5::OM_ABYSS_136,
        ambient_db: -12.0f32,
        stages: vec![
            FrequencyStage::new("Tiefe Gelassenheit", 18, 13f32, 8.8f32, 174f32, 0.5)
                .en("Deep serenity").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Ruhige Wachheit", 7, 8.8f32, 10.5f32, 174f32, 0.5)
                .en("Calm alertness").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "weisheit",
        title: "Weisheit & Strategischer Weitblick",
        title_en: "Wisdom & Strategic Foresight",
        tagline: "Perspektive, Synthese, Ruhe",
        tagline_en: "Perspective, synthesis, calm",
        category: ProgramCategory::Sovereign,
        description: "Achtzehn Minuten Tiefen-Perspektive, sieben Minuten Synthese-Klarheit, zehn Minuten Ruhe. Für Entscheidungen, die weit über den Tag hinausreichen.",
        description_en: "Eighteen minutes of deep perspective, seven minutes of synthesis clarity, ten minutes of calm. For decisions that reach far beyond the day.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 216f32,
        sphere: DarkSpaceDroneV5::ANDROMEDA_432,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Tiefen-Perspektive", 18, 11f32, 7.2f32, 216f32, 0.5)
                .en("Deep perspective").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Synthese-Klarheit", 7, 7.2f32, 40f32, 216f32, 0.5)
                .en("Synthesis clarity").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Ruhe", 10, 40f32, 10f32, 216f32, 0.5)
                .en("Calm").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "wissenschaft",
        title: "Wissenschaftlichkeit & Empirische Präzision",
        title_en: "Scientific Rigour & Empirical Precision",
        tagline: "Low-Beta-Logik, Verifikation",
        tagline_en: "Low beta logic, verification",
        category: ProgramCategory::Focus,
        description: "Fünfundzwanzig Minuten Low-Beta-Logik, zehn Minuten Muster-Verifikation, fünf Minuten Ruhe. Für Arbeit, die Belege braucht statt Meinungen.",
        description_en: "Twenty-five minutes of low beta logic, ten minutes of pattern verification, five minutes of calm. For work that needs evidence rather than opinion.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 240f32,
        sphere: DarkSpaceDroneV5::NEPTUN_741,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("Low-Beta-Logik", 25, 12f32, 15.5f32, 240f32, 0.5)
                .en("Low beta logic").curve(RampCurve::Linear),
            FrequencyStage::new("Muster-Verifikation", 10, 15.5f32, 40f32, 240f32, 0.5)
                .en("Pattern verification").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Ruhe", 5, 40f32, 14f32, 240f32, 0.5)
                .en("Calm").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "forschung",
        title: "Forschungsdrang & Entdeckergeist",
        title_en: "Research Drive & Spirit of Discovery",
        tagline: "Neugier, Recherche, Durchbruch",
        tagline_en: "Curiosity, research, breakthrough",
        category: ProgramCategory::Learning,
        description: "Zwölf Minuten Neugier-Theta, fünfzehn Minuten Recherche-Fokus, acht Minuten Durchbruch. Für das Offene, das noch niemand gesehen hat.",
        description_en: "Twelve minutes of curiosity theta, fifteen minutes of research focus, eight minutes of breakthrough. For the open question no one has seen yet.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 220f32,
        sphere: DarkSpaceDroneV5::HYPERRAUM_417,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Neugier-Theta", 12, 10f32, 7.5f32, 220f32, 0.5)
                .en("Curiosity theta").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Recherche-Fokus", 15, 7.5f32, 18f32, 220f32, 0.5)
                .en("Research focus").curve(RampCurve::Linear),
            FrequencyStage::new("Durchbruch", 8, 18f32, 40f32, 220f32, 0.5)
                .en("Breakthrough").with_gamma().curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "produktivitaet",
        title: "Produktivität & Deep Execution",
        title_en: "Productivity & Deep Execution",
        tagline: "Beta-Tunnel, 35 Minuten",
        tagline_en: "Beta tunnel, 35 minutes",
        category: ProgramCategory::Focus,
        description: "Fünfunddreißig Minuten Beta-Tunnel, zehn Minuten SMR-Ausklang. Kein Auf und Ab — nur ein ruhiger, tiefer Gang durch die Arbeit.",
        description_en: "Thirty-five minutes of beta tunnel, ten minutes of SMR wind-down. No ups and downs — just a calm, deep gear through the work.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 240f32,
        sphere: DarkSpaceDroneV5::VAKUUM_STILLE_741,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("Beta-Tunnel", 35, 12f32, 16.5f32, 240f32, 0.5)
                .en("Beta tunnel").curve(RampCurve::Linear),
            FrequencyStage::new("SMR-Ausklang", 10, 16.5f32, 14f32, 240f32, 0.5)
                .en("SMR wind-down").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "universal_flow",
        title: "Flow aller Art / Universal-Flow",
        title_en: "Flow of All Kinds / Universal Flow",
        tagline: "Alpha-Theta-Kante, 35 Minuten",
        tagline_en: "Alpha-theta edge, 35 minutes",
        category: ProgramCategory::Flow,
        description: "Fünfunddreißig Minuten auf der Alpha-Theta-Kante, zehn Minuten Rückkehr. Für Leistung, die sich nicht anstrengt.",
        description_en: "Thirty-five minutes on the alpha-theta edge, ten minutes of return. For performance that does not strain.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 256f32,
        sphere: DarkSpaceDroneV5::PHI_KOSMOS_414,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Alpha-Theta-Kante", 35, 12f32, 8.8f32, 256f32, 0.5)
                .en("Alpha-theta edge").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Rückkehr", 10, 8.8f32, 12.5f32, 256f32, 0.5)
                .en("Return").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "minimalismus",
        title: "Minimalismus & Geistige Klarheit",
        title_en: "Minimalism & Mental Clarity",
        tagline: "Reiz-Reduktion, pure Stille",
        tagline_en: "Stimulus reduction, pure silence",
        category: ProgramCategory::Depth,
        description: "Fünfzehn Minuten Reiz-Reduktion, zehn Minuten pure Stille. Wenn zu viel da ist und du weniger brauchst.",
        description_en: "Fifteen minutes of stimulus reduction, ten minutes of pure silence. For when there is too much and you need less.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 216f32,
        sphere: DarkSpaceDroneV5::DEEP_VOID_963,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Reiz-Reduktion", 15, 14f32, 10.0f32, 216f32, 0.5)
                .en("Stimulus reduction").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Pure Stille", 10, 10.0f32, 7.83f32, 216f32, 0.5)
                .en("Pure silence").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "ordnung",
        title: "Sauberkeit & Innere Ordnung",
        title_en: "Clarity & Inner Order",
        tagline: "SMR-Struktur, Umsetzung",
        tagline_en: "SMR structure, execution",
        category: ProgramCategory::Focus,
        description: "Achtzehn Minuten SMR-Struktur, sieben Minuten Umsetzungs-Klarheit. Für das Aufräumen, das im Kopf beginnt.",
        description_en: "Eighteen minutes of SMR structure, seven minutes of execution clarity. For the tidying that begins in the head.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 200f32,
        sphere: DarkSpaceDroneV5::KOMET_528,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("SMR-Struktur", 18, 11f32, 14.0f32, 200f32, 0.5)
                .en("SMR structure").curve(RampCurve::Linear),
            FrequencyStage::new("Umsetzungs-Klarheit", 7, 14.0f32, 16f32, 200f32, 0.5)
                .en("Execution clarity").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "wohlstand",
        title: "Wohlstand & Fülle-Resonanz",
        title_en: "Prosperity & Abundance Resonance",
        tagline: "Fülle öffnet, Umsetzung, Chancen",
        tagline_en: "Abundance opens, execution, chances",
        category: ProgramCategory::Sovereign,
        description: "Fünfzehn Minuten Fülle-Öffnung, zehn Minuten Umsetzungs-Fokus, fünf Minuten Chancen-Radar. Der klassische Aufbau für ein Vorhaben.",
        description_en: "Fifteen minutes of abundance opening, ten minutes of execution focus, five minutes of chance radar. The classic build for an undertaking.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 264f32,
        sphere: DarkSpaceDroneV5::HELIOS_NACHT_528,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Fülle-Öffnung", 15, 10f32, 7.83f32, 264f32, 0.5)
                .en("Abundance opening").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Umsetzungs-Fokus", 10, 7.83f32, 14f32, 264f32, 0.5)
                .en("Execution focus").curve(RampCurve::Linear),
            FrequencyStage::new("Chancen-Radar", 5, 14f32, 40f32, 264f32, 0.5)
                .en("Chance radar").with_gamma().curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "fortschritt",
        title: "Fortschritt & Wachstumsmindset",
        title_en: "Progress & Growth Mindset",
        tagline: "SMR, Momentum, Upgrade",
        tagline_en: "SMR, momentum, upgrade",
        category: ProgramCategory::Energy,
        description: "Zehn Minuten SMR, zwölf Minuten Momentum, acht Minuten Upgrade-Peak. Für den Sprung, der noch nicht da ist.",
        description_en: "Ten minutes of SMR, twelve minutes of momentum, eight minutes of upgrade peak. For the leap that has not happened yet.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 208.5f32,
        sphere: DarkSpaceDroneV5::STERNENSTAUB_417,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("SMR", 10, 11f32, 14f32, 208.5f32, 0.5)
                .en("SMR").curve(RampCurve::Linear),
            FrequencyStage::new("Momentum", 12, 14f32, 18f32, 208.5f32, 0.5)
                .en("Momentum").curve(RampCurve::Linear),
            FrequencyStage::new("Upgrade-Peak", 8, 18f32, 40f32, 208.5f32, 0.5)
                .en("Upgrade peak").with_gamma().curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "superstimmung",
        title: "Superstimmung & Dopamin-Lift",
        title_en: "Super Mood & Dopamine Lift",
        tagline: "Euphorie-Alpha, frische Energie",
        tagline_en: "Euphoric alpha, fresh energy",
        category: ProgramCategory::Mood,
        description: "Zehn Minuten Euphorie-Alpha, zehn Minuten frische Energie. Zwanzig Minuten, die einen Tag drehen.",
        description_en: "Ten minutes of euphoric alpha, ten minutes of fresh energy. Twenty minutes that turn a day.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 264f32,
        sphere: DarkSpaceDroneV5::NACHTNEBEL_396,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Euphorie-Alpha", 10, 10f32, 10.5f32, 264f32, 0.5)
                .en("Euphoric alpha").curve(RampCurve::Linear),
            FrequencyStage::new("Frische Energie", 10, 10.5f32, 15f32, 264f32, 0.5)
                .en("Fresh energy").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "glueckseligkeit",
        title: "Glückseligkeit / Bliss-Kohärenz",
        title_en: "Bliss / Bliss Coherence",
        tagline: "Tiefe Bliss-Welle, 12 Minuten",
        tagline_en: "Deep bliss wave, 12 minutes",
        category: ProgramCategory::Mood,
        description: "Zwölf Minuten 7,83 Hz, zwölf Minuten tiefe Bliss-Welle, sechs Minuten Rückkehr. Für den Zustand, in dem nichts fehlt.",
        description_en: "Twelve minutes of 7.83 Hz, twelve minutes of deep bliss wave, six minutes of return. For the state in which nothing is missing.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 264f32,
        sphere: DarkSpaceDroneV5::CHOR_DER_TIEFE_528,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Öffnung", 12, 10f32, 7.83f32, 264f32, 0.5)
                .en("Opening").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Tiefe Bliss-Welle", 12, 7.83f32, 6.0f32, 264f32, 0.5)
                .en("Deep bliss wave").curve(RampCurve::Linear),
            FrequencyStage::new("Rückkehr", 6, 6.0f32, 10f32, 264f32, 0.5)
                .en("Return").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "vitalitaet",
        title: "Lust am Leben & Pure Vitalität",
        title_en: "Joy of Life & Pure Vitality",
        tagline: "Lebensfreude, Tatendrang",
        tagline_en: "Joy of life, drive",
        category: ProgramCategory::Energy,
        description: "Zehn Minuten Lebensfreude, zehn Minuten Tatendrang, fünf Minuten Ruhe. Für den Tag, der noch vor dir liegt.",
        description_en: "Ten minutes of joy of life, ten minutes of drive, five minutes of calm. For the day still ahead of you.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 216f32,
        sphere: DarkSpaceDroneV5::PULSAR_285,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Lebensfreude", 10, 10f32, 12f32, 216f32, 0.5)
                .en("Joy of life").curve(RampCurve::Linear),
            FrequencyStage::new("Tatendrang", 10, 12f32, 16f32, 216f32, 0.5)
                .en("Drive").curve(RampCurve::Linear),
            FrequencyStage::new("Ruhe", 5, 16f32, 14f32, 216f32, 0.5)
                .en("Calm").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "liebesglueck",
        title: "Liebesglück & Herz-Magnetismus",
        title_en: "Love & Heart Magnetism",
        tagline: "Herz öffnet, tiefe Verbundenheit",
        tagline_en: "Heart opens, deep connection",
        category: ProgramCategory::Equilibrium,
        description: "Fünfzehn Minuten Herz-Öffnung, fünfzehn Minuten tiefe Verbundenheit. Für Nähe, die nicht drängt.",
        description_en: "Fifteen minutes of heart opening, fifteen minutes of deep connection. For closeness that does not push.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 319.5f32,
        sphere: DarkSpaceDroneV5::VENUS_ORBIT_639,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Herz-Öffnung", 15, 11f32, 10.0f32, 319.5f32, 0.5)
                .en("Heart opening").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Tiefe Verbundenheit", 15, 10.0f32, 7.83f32, 319.5f32, 0.5)
                .en("Deep connection").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "testosteron",
        title: "Testosteron-Vitalität & Antrieb",
        title_en: "Vitality & Drive",
        tagline: "Beta-Aktivierung, High-Beta-Power",
        tagline_en: "Beta activation, high beta power",
        category: ProgramCategory::Energy,
        description: "Acht Minuten Beta-Aktivierung, zwölf Minuten High-Beta-Power, fünf Minuten stabile Dominanz. Klar und antriebsstark.",
        description_en: "Eight minutes of beta activation, twelve minutes of high beta power, five minutes of stable dominance. Clear and driven.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 198f32,
        sphere: DarkSpaceDroneV5::EREBUS_SAMT_174,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Beta-Aktivierung", 8, 12f32, 16f32, 198f32, 0.5)
                .en("Beta activation").curve(RampCurve::Linear),
            FrequencyStage::new("High-Beta-Power", 12, 16f32, 20f32, 198f32, 0.5)
                .en("High beta power").curve(RampCurve::Linear),
            FrequencyStage::new("Stabile Dominanz", 5, 20f32, 14f32, 198f32, 0.5)
                .en("Stable dominance").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "hgh_delta",
        title: "Wachstumshormon-Tiefschlaf / HGH-Delta",
        title_en: "Deep Sleep / HGH Delta",
        tagline: "Kein Aufwach-Ramp, 55 Minuten",
        tagline_en: "No wake ramp, 55 minutes",
        category: ProgramCategory::Sleep,
        description: "Fünf Minuten Alpha, zehn Minuten Theta, fünfzehn Minuten Delta, fünfundzwanzig Minuten Tief-Delta. Kein Aufwachen am Ende.",
        description_en: "Five minutes of alpha, ten minutes of theta, fifteen minutes of delta, twenty-five minutes of deep delta. No waking at the end.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 136.1f32,
        sphere: DarkSpaceDroneV5::OBSIDIAN_NEBEL_174,
        ambient_db: -10.0f32,
        stages: vec![
            FrequencyStage::new("Alpha", 5, 10f32, 10f32, 136.1f32, 0.5)
                .en("Alpha").curve(RampCurve::Linear),
            FrequencyStage::new("Theta", 10, 10f32, 5.0f32, 136.1f32, 0.5)
                .en("Theta").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Delta", 15, 5.0f32, 2.0f32, 136.1f32, 0.5)
                .en("Delta").curve(RampCurve::Linear),
            FrequencyStage::new("Tief-Delta", 25, 2.0f32, 1.05f32, 136.1f32, 0.5)
                .en("Deep delta").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "tiefen_meditation",
        title: "Tiefen-Meditation & Kosmische Stille",
        title_en: "Deep Meditation & Cosmic Silence",
        tagline: "Theta, Tief-Theta, Rückkehr",
        tagline_en: "Theta, deep theta, return",
        category: ProgramCategory::Depth,
        description: "Fünfzehn Minuten Theta, zwanzig Minuten Tief-Theta, fünf Minuten Rückkehr. Für den Raum hinter den Gedanken.",
        description_en: "Fifteen minutes of theta, twenty minutes of deep theta, five minutes of return. For the space behind thoughts.",
        method: EntrainmentMode::Monaural,
        carrier_hz: 136.1f32,
        sphere: DarkSpaceDroneV5::ORION_852,
        ambient_db: -12.0f32,
        stages: vec![
            FrequencyStage::new("Theta", 15, 10f32, 6.0f32, 136.1f32, 0.5)
                .en("Theta").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Tief-Theta", 20, 6.0f32, 4.0f32, 136.1f32, 0.5)
                .en("Deep theta").curve(RampCurve::Linear),
            FrequencyStage::new("Rückkehr", 5, 4.0f32, 8f32, 136.1f32, 0.5)
                .en("Return").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "autosuggestion_v5",
        title: "Autosuggestion & Unterbewusstseins-Code",
        title_en: "Autosuggestion & Subconscious Code",
        tagline: "Suggestibilität, Verankerung",
        tagline_en: "Suggestibility, anchoring",
        category: ProgramCategory::Depth,
        description: "Zweiundzwanzig Minuten maximale Suggestibilität, acht Minuten Verankerung. Für die Arbeit mit dem eigenen Code.",
        description_en: "Twenty-two minutes of maximum suggestibility, eight minutes of anchoring. For work with your own code.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 174f32,
        sphere: DarkSpaceDroneV5::QUASAR_285,
        ambient_db: -12.0f32,
        stages: vec![
            FrequencyStage::new("Max. Suggestibilität", 22, 10f32, 6.5f32, 174f32, 0.5)
                .en("Max suggestibility").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Verankerung", 8, 6.5f32, 10f32, 174f32, 0.5)
                .en("Anchoring").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "kreativer_herz_flow",
        title: "Kreativer Herz-Flow / Künstler-Trance",
        title_en: "Creative Heart Flow / Artist Trance",
        tagline: "Alpha-Theta-Brücke, 32 Minuten",
        tagline_en: "Alpha-theta bridge, 32 minutes",
        category: ProgramCategory::Creativity,
        description: "Zweiunddreißig Minuten Alpha-Theta-Brücke, acht Minuten Rückkehr. Für das, was aus dem Herzen kommt.",
        description_en: "Thirty-two minutes of alpha-theta bridge, eight minutes of return. For what comes from the heart.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 319.5f32,
        sphere: DarkSpaceDroneV5::LYRA_639,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Alpha-Theta-Brücke", 32, 11f32, 7.5f32, 319.5f32, 0.5)
                .en("Alpha-theta bridge").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Rückkehr", 8, 7.5f32, 10.5f32, 319.5f32, 0.5)
                .en("Return").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "kronen_meditation",
        title: "Kronen-Meditation / Absolute Transzendenz",
        title_en: "Crown Meditation / Absolute Transcendence",
        tagline: "Theta, Gamma, Stille",
        tagline_en: "Theta, gamma, silence",
        category: ProgramCategory::Depth,
        description: "Achtzehn Minuten Theta, zwölf Minuten Gamma-Kohärenz, fünfzehn Minuten Stille. Der höchste Punkt der Reihe.",
        description_en: "Eighteen minutes of theta, twelve minutes of gamma coherence, fifteen minutes of silence. The highest point in the series.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 240.75f32,
        sphere: DarkSpaceDroneV5::SINGULARITAET_963,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Theta", 18, 10f32, 5.5f32, 240.75f32, 0.5)
                .en("Theta").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Gamma-Kohärenz", 12, 5.5f32, 40f32, 240.75f32, 0.5)
                .en("Gamma coherence").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Stille", 15, 40f32, 3.5f32, 240.75f32, 0.5)
                .en("Silence").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "manifestation",
        title: "Manifestation & Realitäts-Fokus",
        title_en: "Manifestation & Reality Focus",
        tagline: "Anker, Visualisierung, Versiegelung",
        tagline_en: "Anchor, visualisation, sealing",
        category: ProgramCategory::Sovereign,
        description: "Zwölf Minuten Schumann-Anker, fünfzehn Minuten Theta-Visualisierung, acht Minuten Gamma-Versiegelung.",
        description_en: "Twelve minutes of Schumann anchor, fifteen minutes of theta visualisation, eight minutes of gamma sealing.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 264f32,
        sphere: DarkSpaceDroneV5::HELIOS_NACHT_528,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Schumann-Anker", 12, 10f32, 7.83f32, 264f32, 0.5)
                .en("Schumann anchor").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Theta-Visualisierung", 15, 7.83f32, 5.5f32, 264f32, 0.5)
                .en("Theta visualisation").curve(RampCurve::Linear),
            FrequencyStage::new("Gamma-Versiegelung", 8, 5.5f32, 40f32, 264f32, 0.5)
                .en("Gamma sealing").with_gamma().curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "materialisierung",
        title: "Materialisierung & Umsetzungs-Kraft",
        title_en: "Materialisation & Execution Power",
        tagline: "Bauplan, Verdichtung, Tatkraft",
        tagline_en: "Blueprint, densification, drive",
        category: ProgramCategory::Sovereign,
        description: "Vierzehn Minuten Bauplan-Theta, zehn Minuten SMR-Verdichtung, sechs Minuten Tatkraft. Vom Gedanken zur Sache.",
        description_en: "Fourteen minutes of blueprint theta, ten minutes of SMR densification, six minutes of drive. From thought to thing.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 208.5f32,
        sphere: DarkSpaceDroneV5::EVENT_HORIZON_396,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Bauplan-Theta", 14, 11f32, 6.3f32, 208.5f32, 0.5)
                .en("Blueprint theta").curve(RampCurve::SmoothStep),
            FrequencyStage::new("SMR-Verdichtung", 10, 6.3f32, 14f32, 208.5f32, 0.5)
                .en("SMR densification").curve(RampCurve::Linear),
            FrequencyStage::new("Tatkraft", 6, 14f32, 18f32, 208.5f32, 0.5)
                .en("Drive").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "wunschverwirklichung",
        title: "Wunschverwirklichung & Ziel-Magnetismus",
        title_en: "Wish Fulfilment & Goal Magnetism",
        tagline: "Brücke, Alpha-Vertrauen",
        tagline_en: "Bridge, alpha trust",
        category: ProgramCategory::Sovereign,
        description: "Achtzehn Minuten Unterbewusstseins-Brücke, zwölf Minuten Alpha-Vertrauen. Für das, was du wirklich willst.",
        description_en: "Eighteen minutes of subconscious bridge, twelve minutes of alpha trust. For what you really want.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 216f32,
        sphere: DarkSpaceDroneV5::CHOR_DER_TIEFE_528,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Unterbewusstseins-Brücke", 18, 10f32, 6.8f32, 216f32, 0.5)
                .en("Subconscious bridge").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Alpha-Vertrauen", 12, 6.8f32, 10.5f32, 216f32, 0.5)
                .en("Alpha trust").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV5 {
        id: "zell_verjuengung",
        title: "Zell-Verjüngung & Regenerations-Code",
        title_en: "Cell Rejuvenation & Regeneration Code",
        tagline: "Theta-Reset, Tiefen-Delta, Erwachen",
        tagline_en: "Theta reset, deep delta, awakening",
        category: ProgramCategory::Sleep,
        description: "Fünfzehn Minuten Theta-Reset, fünfundzwanzig Minuten Tiefen-Delta-Regeneration, fünf Minuten Vital-Erwachen.",
        description_en: "Fifteen minutes of theta reset, twenty-five minutes of deep delta regeneration, five minutes of vital awakening.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 142.5f32,
        sphere: DarkSpaceDroneV5::QUASAR_285,
        ambient_db: -11.0f32,
        stages: vec![
            FrequencyStage::new("Theta-Reset", 15, 10f32, 4.5f32, 142.5f32, 0.5)
                .en("Theta reset").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Tiefen-Delta", 25, 4.5f32, 1.8f32, 142.5f32, 0.5)
                .en("Deep delta").curve(RampCurve::Linear),
            FrequencyStage::new("Vital-Erwachen", 5, 1.8f32, 7.83f32, 142.5f32, 0.5)
                .en("Vital awakening").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "eidetisches_gedaechtnis",
        title: "Fotographisches Gedächtnis / Eidetic Recall",
        title_en: "Photographic Memory / Eidetic Recall",
        tagline: "Aufnahme, Speicherung, Abruf",
        tagline_en: "Intake, storage, recall",
        category: ProgramCategory::Learning,
        description: "Vierzehn Minuten Hippocampus-Aufnahme, vierzehn Minuten visuelle Gamma-Speicherung, sieben Minuten Abruf-SMR.",
        description_en: "Fourteen minutes of hippocampal intake, fourteen minutes of visual gamma storage, seven minutes of recall SMR.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 256f32,
        sphere: DarkSpaceDroneV5::VAKUUM_STILLE_741,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("Hippocampus-Aufnahme", 14, 11f32, 7.83f32, 256f32, 0.5)
                .en("Hippocampal intake").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Gamma-Speicherung", 14, 7.83f32, 40f32, 256f32, 0.5)
                .en("Gamma storage").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Abruf-SMR", 7, 40f32, 13.5f32, 256f32, 0.5)
                .en("Recall SMR").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV5 {
        id: "tiefen_durchdringung",
        title: "Verstehen aller Art / Tiefen-Durchdringung",
        title_en: "Understanding of All Kinds / Deep Comprehension",
        tagline: "Überblick, Koppelung, Aha",
        tagline_en: "Overview, coupling, aha",
        category: ProgramCategory::Cognition,
        description: "Zwölf Minuten Alpha-Überblick, vierzehn Minuten Tiefen-Koppelung, vierzehn Minuten Aha-Synthese.",
        description_en: "Twelve minutes of alpha overview, fourteen minutes of deep coupling, fourteen minutes of aha synthesis.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 240f32,
        sphere: DarkSpaceDroneV5::ANDROMEDA_432,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Alpha-Überblick", 12, 12f32, 8.5f32, 240f32, 0.5)
                .en("Alpha overview").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Tiefen-Koppelung", 14, 8.5f32, 6.0f32, 240f32, 0.5)
                .en("Deep coupling").curve(RampCurve::Linear),
            FrequencyStage::new("Aha-Synthese", 14, 6.0f32, 40f32, 240f32, 0.5)
                .en("Aha synthesis").with_gamma().curve(RampCurve::Linear),
        ],
    },
    ]
}

#[allow(dead_code)]  // Parity-API: von cargo test genutzt
pub struct BeatCarrier {
    pub beat_hz: f32,
    pub carrier_hz: f32,
}

#[allow(dead_code)]  // Parity-API: von cargo test genutzt
pub fn evaluate_phase(p: &MasterPresetV5, elapsed_sec: f32) -> BeatCarrier {
    let ph = &p.stages;
    if elapsed_sec <= 0.0 {
        let f = &ph[0];
        return BeatCarrier { beat_hz: f.start_hz, carrier_hz: f.carrier_hz };
    }
    let mut acc = 0.0f32;
    for s in ph.iter() {
        let dur = s.minutes as f32 * 60.0;
        if elapsed_sec < acc + dur {
            let t = if dur <= 0.0 { 1.0 } else { (elapsed_sec - acc) / dur };
            let k = s.ramp_curve.shape(t);
            return BeatCarrier {
                beat_hz: s.start_hz + (s.end_hz - s.start_hz) * k,
                carrier_hz: s.carrier_hz,
            };
        }
        acc += dur;
    }
    let l = &ph[ph.len() - 1];
    BeatCarrier { beat_hz: l.end_hz, carrier_hz: l.carrier_hz }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn genau_30_presets() {
        assert_eq!(master_presets_v5().len(), 30);
    }

    #[test]
    fn alle_phasen_summen() {
        for p in master_presets_v5() {
            let s: u32 = p.stages.iter().map(|x| x.minutes).sum();
            assert_eq!(s, p.total_minutes(), "{}: Phasensumme", p.id);
            assert!(s > 0);
        }
    }

    #[test]
    fn evaluate_phase_drei_zeitpunkte() {
        for p in master_presets_v5() {
            let t = p.total_minutes() as f32 * 60.0;
            let a = evaluate_phase(&p, 0.0);
            let b = evaluate_phase(&p, t * 0.5);
            let c = evaluate_phase(&p, t);
            for v in [a.beat_hz, a.carrier_hz, b.beat_hz, b.carrier_hz, c.beat_hz, c.carrier_hz] {
                assert!(v.is_finite(), "{}: NaN", p.id);
                assert!(v > 0.0, "{}: {v} <= 0", p.id);
            }
            assert!((a.beat_hz - p.stages[0].start_hz).abs() < 1e-3);
            let l = p.stages.last().unwrap();
            assert!((c.beat_hz - l.end_hz).abs() < 1e-3);
        }
    }

    #[test]
    fn drones_gekoppelt_und_vollstaendig() {
        // Die Missionsvorgabe koppelt 22 der 23 Drones an ein Preset;
        // MONOLITH_852 ist in der Bibliothek vorhanden, aber keinem Preset
        // zugeordnet. Der Test sichert beides: die Kopplung der 22 UND die
        // Vollstaendigkeit der Bibliothek (23).
        let mut u: Vec<&str> = master_presets_v5().iter().map(|p| p.sphere.topology()).collect();
        u.sort_unstable();
        u.dedup();
        assert_eq!(u.len(), 22, "nur {} Topologien gekoppelt", u.len());
        assert_eq!(DarkSpaceDroneV5::ALL.len(), 23, "Bibliothek unvollstaendig");
    }

    #[test]
    fn taglines_kurz() {
        for p in master_presets_v5() {
            assert!(p.tagline.len() <= 60, "{}", p.id);
            assert!(p.tagline_en.len() <= 60, "{}", p.id);
        }
    }
}
