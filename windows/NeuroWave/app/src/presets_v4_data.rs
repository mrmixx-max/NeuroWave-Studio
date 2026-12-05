//! DIE 30 ALLERGENIALSTEN PRESETS (Vol. 4).
//!
//! AUS EINER QUELLE ERZEUGT (tools/gen_v4.py). Datenidentisch mit
//! `PresetsV4Data.kt`.

#![allow(dead_code)]

#![allow(clippy::needless_range_loop)]

use crate::model::{EntrainmentMode, FrequencyStage, ProgramCategory, RampCurve};
use crate::spheres_v4_data::SolfeggioSphereV4;

pub struct MasterPresetV4 {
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
    pub sphere: SolfeggioSphereV4,
    pub ambient_db: f32,
    pub stages: Vec<FrequencyStage>,
}

impl MasterPresetV4 {
    pub fn total_minutes(&self) -> u32 {
        self.stages.iter().map(|s| s.minutes).sum()
    }
}

pub fn master_presets_v4() -> Vec<MasterPresetV4> {
    vec![
    MasterPresetV4 {
        id: "induktive_intelligenz",
        title: "Induktive Intelligenz / Muster-Synthese",
        title_en: "Inductive Intelligence / Pattern Synthesis",
        tagline: "Muster offen, Gamma synthetisiert",
        tagline_en: "Patterns open, gamma synthesises",
        category: ProgramCategory::Cognition,
        description: "Zehn Minuten auf der Schumann-Frequenz öffnen den Blick für Muster, fünfzehn Minuten 40-Hz-Gamma bauen die Synthese, zehn Minuten SMR verankern sie. Für Denken, das Verbindungen sieht.",
        description_en: "Ten minutes on the Schumann frequency open the eye for patterns, fifteen minutes of 40 Hz gamma build the synthesis, ten minutes of SMR anchor it. For thinking that sees connections.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 256f32,
        sphere: SolfeggioSphereV4::DIAMANT_741,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("Muster-Öffnung", 10, 10f32, 7.83f32, 256f32, 0.5)
                .en("Pattern opening").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Gamma-Synthese", 15, 40f32, 40f32, 256f32, 0.5)
                .en("Gamma synthesis").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("SMR-Anker", 10, 40f32, 14f32, 256f32, 0.5)
                .en("SMR anchor").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "deduktive_logik",
        title: "Deduktive Logik / Messerscharfe Analyse",
        title_en: "Deductive Logic / Razor-Sharp Analysis",
        tagline: "Low-Beta hält die Klinge scharf",
        tagline_en: "Low beta keeps the blade sharp",
        category: ProgramCategory::Cognition,
        description: "Fünfundzwanzig Minuten konstantes Low-Beta um 16,5 Hz — der Bereich ruhiger, stetiger Analyse. Fünf Minuten 19 Hz schärfen nach, fünf Minuten 14 Hz lassen die Klinge ruhen.",
        description_en: "Twenty-five minutes of constant low beta around 16.5 Hz — the range of calm, steady analysis. Five minutes of 19 Hz sharpen, five minutes of 14 Hz let the blade rest.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 240f32,
        sphere: SolfeggioSphereV4::AZUR_741,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("Low-Beta-Konstante", 25, 12f32, 16.5f32, 240f32, 0.5)
                .en("Constant low beta").curve(RampCurve::Linear),
            FrequencyStage::new("Präzisions-Spitze", 5, 16.5f32, 19f32, 240f32, 0.5)
                .en("Precision peak").curve(RampCurve::Linear),
            FrequencyStage::new("Ausklang", 5, 19f32, 14f32, 240f32, 0.5)
                .en("Wind-down").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "kombinationstalent",
        title: "Kombinationstalent / Vernetztes Denken",
        title_en: "Combination Talent / Networked Thinking",
        tagline: "Alpha-Brücke, Gamma verbindet",
        tagline_en: "Alpha bridge, gamma connects",
        category: ProgramCategory::Cognition,
        description: "Zehn Minuten Alpha als Brücke, vierzehn Minuten 40-Hz-Gamma für die Vernetzung beider Hemisphären, sechs Minuten SMR zum Festhalten. Für Denken in Netzen statt in Reihen.",
        description_en: "Ten minutes of alpha as a bridge, fourteen minutes of 40 Hz gamma to network both hemispheres, six minutes of SMR to hold it. For thinking in nets rather than rows.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 216f32,
        sphere: SolfeggioSphereV4::ELYSIUM_432,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Alpha-Brücke", 10, 11f32, 8.5f32, 216f32, 0.5)
                .en("Alpha bridge").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Cross-Gamma", 14, 40f32, 40f32, 216f32, 0.5)
                .en("Cross gamma").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Festhalten", 6, 40f32, 12f32, 216f32, 0.5)
                .en("Holding").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "lateral_durchbruch",
        title: "Thinking Out of the Box / Lateral-Durchbruch",
        title_en: "Thinking Out of the Box / Lateral Breakthrough",
        tagline: "Theta assoziiert, Gamma öffnet",
        tagline_en: "Theta associates, gamma opens",
        category: ProgramCategory::Creativity,
        description: "Sechzehn Minuten Theta zum freien Assoziieren, sieben Minuten 38-Hz-Aha-Gamma, sieben Minuten Rückkehr. Wenn die gewohnte Ordnung nicht mehr weiterhilft.",
        description_en: "Sixteen minutes of theta for free association, seven minutes of 38 Hz aha-gamma, seven minutes of return. For when the familiar order no longer helps.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 208.5f32,
        sphere: SolfeggioSphereV4::HORIZONT_417,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Theta-Assoziation", 16, 10f32, 6.0f32, 208.5f32, 0.5)
                .en("Theta association").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Aha-Gamma", 7, 38f32, 38f32, 208.5f32, 0.5)
                .en("Aha gamma").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Rückkehr", 7, 38f32, 10f32, 208.5f32, 0.5)
                .en("Return").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "brainstorming_explosion",
        title: "Brainstorming-Explosion",
        title_en: "Brainstorming Explosion",
        tagline: "Ideen-Flut, dann Struktur",
        tagline_en: "Flood of ideas, then structure",
        category: ProgramCategory::Creativity,
        description: "Zwölf Minuten 7,5 Hz Ideen-Flut, acht Minuten Beta zur Strukturierung, fünf Minuten 40-Hz-Peak. Die Reihenfolge ist wichtig: erst sammeln, dann ordnen.",
        description_en: "Twelve minutes of 7.5 Hz flood of ideas, eight minutes of beta to structure, five minutes of 40 Hz peak. The order matters: collect first, then order.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 220f32,
        sphere: SolfeggioSphereV4::SEIDE_417,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Ideen-Flut", 12, 11f32, 7.5f32, 220f32, 0.5)
                .en("Idea flood").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Strukturierung", 8, 7.5f32, 16f32, 220f32, 0.5)
                .en("Structuring").curve(RampCurve::Linear),
            FrequencyStage::new("Peak", 5, 16f32, 40f32, 220f32, 0.5)
                .en("Peak").with_gamma().curve(RampCurve::Linear),
        ],
    },
    MasterPresetV4 {
        id: "genialitaets_peak",
        title: "Genialitäts-Peak / 40-Hz-Kohärenz",
        title_en: "Genius Peak / 40 Hz Coherence",
        tagline: "SMR öffnet, Gamma trägt 20 Min",
        tagline_en: "SMR opens, gamma carries 20 min",
        category: ProgramCategory::Cognition,
        description: "Fünf Minuten SMR, zwanzig Minuten volle 40-Hz-Gamma-Kohärenz, fünf Minuten Integration. Die klarste Gamma-Sitzung der Reihe — kurz und verdichtet.",
        description_en: "Five minutes of SMR, twenty minutes of full 40 Hz gamma coherence, five minutes of integration. The clearest gamma session in the series — short and condensed.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 256f32,
        sphere: SolfeggioSphereV4::SOLARIS_528,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("SMR-Öffnung", 5, 12f32, 14f32, 256f32, 0.5)
                .en("SMR opening").curve(RampCurve::Linear),
            FrequencyStage::new("Voll-Gamma", 20, 40f32, 40f32, 256f32, 0.5)
                .en("Full gamma").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Integration", 5, 40f32, 12f32, 256f32, 0.5)
                .en("Integration").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "ultra_gedaechtnis",
        title: "Ultra-Gedächtnis & Langzeit-Anker",
        title_en: "Ultra Memory & Long-Term Anchor",
        tagline: "Hippocampus-Theta, dann festigen",
        tagline_en: "Hippocampal theta, then consolidate",
        category: ProgramCategory::Learning,
        description: "Achtzehn Minuten 7,83 Hz Hippocampus-Theta, zwölf Minuten 12 Hz Konsolidierung, fünf Minuten 14 Hz. Für Lernen, das über die Prüfung hinaus hält.",
        description_en: "Eighteen minutes of 7.83 Hz hippocampal theta, twelve minutes of 12 Hz consolidation, five minutes of 14 Hz. For learning that lasts beyond the exam.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 216f32,
        sphere: SolfeggioSphereV4::GAIA_125,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Hippocampus-Theta", 18, 10f32, 7.83f32, 216f32, 0.5)
                .en("Hippocampal theta").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Konsolidierung", 12, 7.83f32, 12f32, 216f32, 0.5)
                .en("Consolidation").curve(RampCurve::Linear),
            FrequencyStage::new("Festigen", 5, 12f32, 14f32, 216f32, 0.5)
                .en("Securing").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "lesefluss",
        title: "Lesefluss / Speed-Reading-Tunnel",
        title_en: "Reading Flow / Speed Reading Tunnel",
        tagline: "Konstantes SMR, ruhiger Tunnel",
        tagline_en: "Constant SMR, calm tunnel",
        category: ProgramCategory::Learning,
        description: "Fünfunddreißig Minuten 14,5 Hz — ein ruhiger, gleichmäßiger Tunnel ohne Dramaturgie. Fünf Minuten 12 Hz zum Ausstieg. Für Lesen mit Tempo und Behaltenswert.",
        description_en: "Thirty-five minutes of 14.5 Hz — a calm, even tunnel without dramaturgy. Five minutes of 12 Hz to exit. For reading with pace and retention.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 200f32,
        sphere: SolfeggioSphereV4::KRISTALL_528,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("SMR-Lesefluss", 35, 11f32, 14.5f32, 200f32, 0.5)
                .en("SMR reading flow").curve(RampCurve::Linear),
            FrequencyStage::new("Ausstieg", 5, 14.5f32, 12f32, 200f32, 0.5)
                .en("Exit").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "schreibfluss",
        title: "Schreibfluss / Autoren-Trance",
        title_en: "Writing Flow / Author Trance",
        tagline: "Alpha-Theta-Grenze, 42 Minuten",
        tagline_en: "Alpha-theta border, 42 minutes",
        category: ProgramCategory::Creativity,
        description: "Zweiundvierzig Minuten auf 9,2 Hz, genau an der Alpha-Theta-Grenze. Acht Minuten Rückkehr. Die Sitzung, in der Sätze sich von selbst schreiben.",
        description_en: "Forty-two minutes on 9.2 Hz, exactly at the alpha-theta border. Eight minutes of return. The session in which sentences write themselves.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 192f32,
        sphere: SolfeggioSphereV4::HARFE_639,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Alpha-Schreibflow", 42, 11f32, 9.2f32, 192f32, 0.5)
                .en("Alpha writing flow").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Rückkehr", 8, 9.2f32, 11f32, 192f32, 0.5)
                .en("Return").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "universal_flow",
        title: "Universal-Flow / Mühelose Spitzenleistung",
        title_en: "Universal Flow / Effortless Peak Performance",
        tagline: "Alpha-Theta-Kante, 35 Minuten",
        tagline_en: "Alpha-theta edge, 35 minutes",
        category: ProgramCategory::Flow,
        description: "Fünfunddreißig Minuten auf 8,8 Hz, der Kante zwischen Alpha und Theta. Zehn Minuten 13 Hz zum Herausgehen. Für Leistung, die sich nicht anstrengt.",
        description_en: "Thirty-five minutes on 8.8 Hz, the edge between alpha and theta. Ten minutes of 13 Hz to step out. For performance that does not strain.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 256f32,
        sphere: SolfeggioSphereV4::PHI_GOLD_414,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Alpha-Theta-Kante", 35, 12f32, 8.8f32, 256f32, 0.5)
                .en("Alpha-theta edge").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Herausgehen", 10, 8.8f32, 13f32, 256f32, 0.5)
                .en("Stepping out").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "adhs_fokus_anker",
        title: "ADHS-Fokus-Anker / Ruhige Klarheit",
        title_en: "ADHD Focus Anchor / Calm Clarity",
        tagline: "SMR 30 Minuten stabilisieren",
        tagline_en: "SMR stabilising for 30 minutes",
        category: ProgramCategory::Focus,
        description: "Dreißig Minuten 13,5 Hz SMR-Stabilisierung, fünf Minuten 12 Hz. Monaural, also auch ohne Kopfhörer wirksam. Ruhige Klarheit ohne Antrieb.",
        description_en: "Thirty minutes of 13.5 Hz SMR stabilisation, five minutes of 12 Hz. Monaural, so it works without headphones. Calm clarity without drive.",
        method: EntrainmentMode::Monaural,
        carrier_hz: 180f32,
        sphere: SolfeggioSphereV4::ELYSIUM_432,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("SMR-Stabilisierung", 30, 10f32, 13.5f32, 180f32, 0.5)
                .en("SMR stabilisation").curve(RampCurve::Linear),
            FrequencyStage::new("Nachklang", 5, 13.5f32, 12f32, 180f32, 0.5)
                .en("Afterglow").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "aktivitaet_ztuendung",
        title: "Aktivität & Tatkraft-Zündung",
        title_en: "Activation & Drive Ignition",
        tagline: "Hoch-Beta-Antrieb, 11 Minuten",
        tagline_en: "High beta drive, 11 minutes",
        category: ProgramCategory::Energy,
        description: "Fünf Minuten 15 Hz, elf Minuten 20 Hz High-Beta-Antrieb, vier Minuten 16 Hz. Kurz, klar und antriebsstark — für den Start in einen fordernden Tag.",
        description_en: "Five minutes of 15 Hz, eleven minutes of 20 Hz high beta drive, four minutes of 16 Hz. Short, clear and driven — for the start into a demanding day.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 230f32,
        sphere: SolfeggioSphereV4::ERDGOLD_396,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("Hochfahren", 5, 10f32, 15f32, 230f32, 0.5)
                .en("Spinning up").curve(RampCurve::Linear),
            FrequencyStage::new("High-Beta-Antrieb", 11, 20f32, 20f32, 230f32, 0.5)
                .en("High beta drive").curve(RampCurve::Linear),
            FrequencyStage::new("Ausklang", 4, 20f32, 16f32, 230f32, 0.5)
                .en("Wind-down").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "rhetorik_souveraenitaet",
        title: "Redetalent & Rhetorik-Souveränität",
        title_en: "Speaking Talent & Rhetorical Sovereignty",
        tagline: "Stimmruhe, dann Wortgewandtheit",
        tagline_en: "Vocal calm, then eloquence",
        category: ProgramCategory::Leadership,
        description: "Fünf Minuten 10,5 Hz Stimmruhe, zehn Minuten 16 Hz Wortgewandtheit mit 38-Hz-Impuls. Fünfzehn Minuten vor dem Auftritt oder dem Gespräch, das zählt.",
        description_en: "Five minutes of 10.5 Hz vocal calm, ten minutes of 16 Hz eloquence with a 38 Hz impulse. Fifteen minutes before the appearance or the conversation that counts.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 210f32,
        sphere: SolfeggioSphereV4::HERZKLANG_639,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("Stimmruhe", 5, 14f32, 10.5f32, 210f32, 0.5)
                .en("Vocal calm").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Wortgewandtheit", 10, 16f32, 16f32, 210f32, 0.5)
                .en("Eloquence").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV4 {
        id: "durchsetzungskraft",
        title: "Durchsetzungskraft & Alpha-Präsenz",
        title_en: "Assertiveness & Alpha Presence",
        tagline: "SMR, Entschluss, eiskalte Ruhe",
        tagline_en: "SMR, resolve, ice-cold calm",
        category: ProgramCategory::Leadership,
        description: "Vier Minuten 13 Hz SMR, elf Minuten 18,5 Hz Entschlusskraft, fünf Minuten 14 Hz eiskalte Souveränität. Für Momente, in denen Klarheit zählt.",
        description_en: "Four minutes of 13 Hz SMR, eleven minutes of 18.5 Hz resolve, five minutes of 14 Hz ice-cold sovereignty. For moments when clarity counts.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 220f32,
        sphere: SolfeggioSphereV4::BERNSTEIN_174,
        ambient_db: -15.0f32,
        stages: vec![
            FrequencyStage::new("SMR", 4, 13f32, 13f32, 220f32, 0.5)
                .en("SMR").curve(RampCurve::Linear),
            FrequencyStage::new("Entschlusskraft", 11, 18.5f32, 18.5f32, 220f32, 0.5)
                .en("Resolve").curve(RampCurve::Linear),
            FrequencyStage::new("Eiskalte Souveränität", 5, 18.5f32, 14f32, 220f32, 0.5)
                .en("Ice-cold sovereignty").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "sozialer_erfolg",
        title: "Sozialer Erfolg & Magnetisches Charisma",
        title_en: "Social Success & Magnetic Charisma",
        tagline: "Wärme öffnet, Präsenz hält",
        tagline_en: "Warmth opens, presence holds",
        category: ProgramCategory::Leadership,
        description: "Zehn Minuten 10,2 Hz entspannte Wärme, zehn Minuten 13,5 Hz wache Präsenz. Die Balance, die Menschen zugänglich macht, ohne beliebig zu werden.",
        description_en: "Ten minutes of 10.2 Hz relaxed warmth, ten minutes of 13.5 Hz alert presence. The balance that makes people accessible without becoming arbitrary.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 216f32,
        sphere: SolfeggioSphereV4::ENGELCHOR_528,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("Entspannte Wärme", 10, 12f32, 10.2f32, 216f32, 0.5)
                .en("Relaxed warmth").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Wache Präsenz", 10, 10.2f32, 13.5f32, 216f32, 0.5)
                .en("Alert presence").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV4 {
        id: "erfolg_fu-elle",
        title: "Erfolg aller Art / Fülle-Mindset",
        title_en: "Success of All Kinds / Abundance Mindset",
        tagline: "Unterbewusstsein öffnet, Klarheit folgt",
        tagline_en: "Subconscious opens, clarity follows",
        category: ProgramCategory::Sovereign,
        description: "Fünfzehn Minuten 7,83 Hz Unterbewusstseins-Öffnung, zehn Minuten 14 Hz Tatkraft, fünf Minuten 40 Hz Klarheit. Der klassische Aufbau für ein Vorhaben.",
        description_en: "Fifteen minutes of 7.83 Hz subconscious opening, ten minutes of 14 Hz drive, five minutes of 40 Hz clarity. The classic build for an undertaking.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 264f32,
        sphere: SolfeggioSphereV4::SOLARIS_528,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Unterbewusstsein öffnet", 15, 10f32, 7.83f32, 264f32, 0.5)
                .en("Subconscious opens").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Tatkraft", 10, 7.83f32, 14f32, 264f32, 0.5)
                .en("Drive").curve(RampCurve::Linear),
            FrequencyStage::new("Klarheit", 5, 14f32, 40f32, 264f32, 0.5)
                .en("Clarity").with_gamma().curve(RampCurve::Linear),
        ],
    },
    MasterPresetV4 {
        id: "gute_laune",
        title: "Gute Laune & Serotonin-Lift",
        title_en: "Good Mood & Serotonin Lift",
        tagline: "Euphorie-Alpha, dann Leichtigkeit",
        tagline_en: "Euphoric alpha, then lightness",
        category: ProgramCategory::Mood,
        description: "Zehn Minuten 10,0 Hz Euphorie-Alpha, zehn Minuten 14 Hz frische Leichtigkeit. Zwanzig Minuten, die einen Tag drehen können.",
        description_en: "Ten minutes of 10.0 Hz euphoric alpha, ten minutes of 14 Hz fresh lightness. Twenty minutes that can turn a day around.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 264f32,
        sphere: SolfeggioSphereV4::ABENDROT_396,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Euphorie-Alpha", 10, 10f32, 10.0f32, 264f32, 0.5)
                .en("Euphoric alpha").curve(RampCurve::Linear),
            FrequencyStage::new("Frische Leichtigkeit", 10, 10.0f32, 14f32, 264f32, 0.5)
                .en("Fresh lightness").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV4 {
        id: "intuition_radar",
        title: "Intuition & Bauchgefühl-Radar",
        title_en: "Intuition & Gut Feeling Radar",
        tagline: "Tiefen-Intuition, bewusste Übersetzung",
        tagline_en: "Deep intuition, conscious translation",
        category: ProgramCategory::Depth,
        description: "Zwanzig Minuten 6,3 Hz Tiefen-Intuition, zehn Minuten 9,0 Hz bewusste Übersetzung. Für Entscheidungen, bei denen das Bauchgefühl mehr weiß.",
        description_en: "Twenty minutes of 6.3 Hz deep intuition, ten minutes of 9.0 Hz conscious translation. For decisions where gut feeling knows more.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 213f32,
        sphere: SolfeggioSphereV4::STERNENTOR_852,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Tiefen-Intuition", 20, 10f32, 6.3f32, 213f32, 0.5)
                .en("Deep intuition").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Bewusste Übersetzung", 10, 6.3f32, 9.0f32, 213f32, 0.5)
                .en("Conscious translation").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "hypnopower",
        title: "Hypnopower / Tiefe Trance-Induktion",
        title_en: "Hypno Power / Deep Trance Induction",
        tagline: "Theta wird zu Somnambulismus",
        tagline_en: "Theta becomes somnambulism",
        category: ProgramCategory::Depth,
        description: "Acht Minuten 7,0 Hz, zweiundzwanzig Minuten 4,5 Hz Somnambulismus-Theta, fünf Minuten 8 Hz Rückkehr. Die klassische Trance-Induktion.",
        description_en: "Eight minutes of 7.0 Hz, twenty-two minutes of 4.5 Hz somnambulistic theta, five minutes of 8 Hz return. The classic trance induction.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 174f32,
        sphere: SolfeggioSphereV4::SAMT_174,
        ambient_db: -12.0f32,
        stages: vec![
            FrequencyStage::new("Induktion", 8, 11f32, 7.0f32, 174f32, 0.5)
                .en("Induction").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Somnambulismus-Theta", 22, 7.0f32, 4.5f32, 174f32, 0.5)
                .en("Somnambulistic theta").curve(RampCurve::Linear),
            FrequencyStage::new("Rückkehr", 5, 4.5f32, 8f32, 174f32, 0.5)
                .en("Return").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "autosuggestion",
        title: "Autosuggestion & Glaubenssatz-Anker",
        title_en: "Autosuggestion & Belief Anchor",
        tagline: "Suggestibilität öffnen, versiegeln",
        tagline_en: "Open suggestibility, seal it",
        category: ProgramCategory::Depth,
        description: "Zwanzig Minuten 6,5 Hz maximale Suggestibilität, fünf Minuten 10 Hz Versiegelung. Für die Arbeit mit Glaubenssätzen.",
        description_en: "Twenty minutes of 6.5 Hz maximum suggestibility, five minutes of 10 Hz sealing. For work with beliefs.",
        method: EntrainmentMode::Monaural,
        carrier_hz: 198f32,
        sphere: SolfeggioSphereV4::NEKTAR_285,
        ambient_db: -12.0f32,
        stages: vec![
            FrequencyStage::new("Max. Suggestibilität", 20, 10f32, 6.5f32, 198f32, 0.5)
                .en("Max suggestibility").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Versiegelung", 5, 6.5f32, 10f32, 198f32, 0.5)
                .en("Sealing").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "switchwords",
        title: "Switchwords-Resonanz / Trigger-Fokus",
        title_en: "Switchword Resonance / Trigger Focus",
        tagline: "Unterbewusste Schnittstelle",
        tagline_en: "Subconscious interface",
        category: ProgramCategory::Depth,
        description: "Fünfzehn Minuten 7,5 Hz unterbewusste Schnittstelle, fünf Minuten 12 Hz Aktivierung. Kurz und triggernd.",
        description_en: "Fifteen minutes of 7.5 Hz subconscious interface, five minutes of 12 Hz activation. Short and triggering.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 213f32,
        sphere: SolfeggioSphereV4::TEMPEL_852,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Unterbewusste Schnittstelle", 15, 11f32, 7.5f32, 213f32, 0.5)
                .en("Subconscious interface").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Aktivierung", 5, 7.5f32, 12f32, 213f32, 0.5)
                .en("Activation").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV4 {
        id: "tiefen_programmierung",
        title: "Tiefen-Programmierung vor dem Schlaf",
        title_en: "Deep Programming Before Sleep",
        tagline: "Theta, dann Delta ohne Aufwachen",
        tagline_en: "Theta, then delta without waking",
        category: ProgramCategory::Sleep,
        description: "Achtzehn Minuten 5,5 Hz Theta, zweiundzwanzig Minuten 2,5 Hz Delta. Kein Aufwach-Ramp — die Sitzung ist zum Schlafen gedacht.",
        description_en: "Eighteen minutes of 5.5 Hz theta, twenty-two minutes of 2.5 Hz delta. No wake-up ramp — the session is meant for sleep.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 136.1f32,
        sphere: SolfeggioSphereV4::NIRVANA_963,
        ambient_db: -11.0f32,
        stages: vec![
            FrequencyStage::new("Theta", 18, 10f32, 5.5f32, 136.1f32, 0.5)
                .en("Theta").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Delta", 22, 5.5f32, 2.5f32, 136.1f32, 0.5)
                .en("Delta").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV4 {
        id: "sexxxxkraft",
        title: "Sexkraft & Sakrale Vitalität",
        title_en: "Vital Force & Sacral Energy",
        tagline: "Sinnliche Präsenz, tiefe Energie",
        tagline_en: "Sensual presence, deep energy",
        category: ProgramCategory::Energy,
        description: "Zehn Minuten 8,0 Hz sinnliche Präsenz, zehn Minuten 6,5 Hz tiefe Körper-Energie, fünf Minuten 12 Hz Vitalität.",
        description_en: "Ten minutes of 8.0 Hz sensual presence, ten minutes of 6.5 Hz deep body energy, five minutes of 12 Hz vitality.",
        method: EntrainmentMode::Bilateral,
        carrier_hz: 208.5f32,
        sphere: SolfeggioSphereV4::ABENDROT_396,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Sinnliche Präsenz", 10, 11f32, 8.0f32, 208.5f32, 0.5)
                .en("Sensual presence").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Tiefe Körper-Energie", 10, 8.0f32, 6.5f32, 208.5f32, 0.5)
                .en("Deep body energy").curve(RampCurve::Linear),
            FrequencyStage::new("Vitalität", 5, 6.5f32, 12f32, 208.5f32, 0.5)
                .en("Vitality").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "kundalini",
        title: "Kundalini-Erweckung / Aufsteigender Strom",
        title_en: "Kundalini Awakening / Rising Current",
        tagline: "Von der Wurzel bis zur Krone",
        tagline_en: "From root to crown",
        category: ProgramCategory::Energy,
        description: "Acht Minuten Wurzel, zehn Minuten Sakral/Solar, zehn Minuten Herz, acht Minuten Kronen-Durchbruch, vier Minuten Erdung. Der volle Aufstieg.",
        description_en: "Eight minutes root, ten minutes sacral/solar, ten minutes heart, eight minutes crown breakthrough, four minutes grounding. The full ascent.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 136.1f32,
        sphere: SolfeggioSphereV4::KRONENLICHT_963,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Wurzel", 8, 7.83f32, 7.83f32, 136.1f32, 0.5)
                .en("Root").curve(RampCurve::Linear),
            FrequencyStage::new("Sakral/Solar", 10, 7.83f32, 6.0f32, 136.1f32, 0.5)
                .en("Sacral/solar").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Herz", 10, 6.0f32, 10.5f32, 136.1f32, 0.5)
                .en("Heart").curve(RampCurve::Linear),
            FrequencyStage::new("Kronen-Durchbruch", 8, 10.5f32, 40f32, 136.1f32, 0.5)
                .en("Crown breakthrough").with_gamma().curve(RampCurve::Linear),
            FrequencyStage::new("Erdung", 4, 40f32, 10f32, 136.1f32, 0.5)
                .en("Grounding").with_gamma().curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "sieben_chakren",
        title: "7-Chakren-Vollharmonisierung",
        title_en: "Seven Chakra Harmonisation",
        tagline: "Sieben Phasen, steigende Träger",
        tagline_en: "Seven phases, rising carriers",
        category: ProgramCategory::Equilibrium,
        description: "Exakt sieben Phasen à fünf Minuten, jede auf einem anderen Solfeggio-Träger: Wurzel, Sakral, Solarplexus, Herz, Hals, Stirn, Krone. Der Klassiker.",
        description_en: "Exactly seven phases of five minutes each, each on a different Solfeggio carrier: root, sacral, solar plexus, heart, throat, brow, crown. The classic.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 198f32,
        sphere: SolfeggioSphereV4::ELYSIUM_432,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Wurzel", 5, 7.83f32, 7.83f32, 198f32, 0.5)
                .en("Root").curve(RampCurve::Linear),
            FrequencyStage::new("Sakral", 5, 7.0f32, 7.0f32, 208.5f32, 0.5)
                .en("Sacral").curve(RampCurve::Linear),
            FrequencyStage::new("Solarplexus", 5, 10.0f32, 10.0f32, 264f32, 0.5)
                .en("Solar plexus").curve(RampCurve::Linear),
            FrequencyStage::new("Herz", 5, 10.5f32, 10.5f32, 319.5f32, 0.5)
                .en("Heart").curve(RampCurve::Linear),
            FrequencyStage::new("Hals", 5, 12.0f32, 12.0f32, 185.25f32, 0.5)
                .en("Throat").curve(RampCurve::Linear),
            FrequencyStage::new("Stirn", 5, 6.5f32, 6.5f32, 213f32, 0.5)
                .en("Brow").curve(RampCurve::Linear),
            FrequencyStage::new("Krone", 5, 40f32, 40f32, 240.75f32, 0.5)
                .en("Crown").with_gamma().curve(RampCurve::Linear),
        ],
    },
    MasterPresetV4 {
        id: "wurzel_urvertrauen",
        title: "Wurzel- & Urvertrauens-Kraft",
        title_en: "Root & Primal Trust",
        tagline: "Schumann erdet, Delta trägt",
        tagline_en: "Schumann grounds, delta carries",
        category: ProgramCategory::Equilibrium,
        description: "Fünfzehn Minuten 7,83 Hz Schumann, zehn Minuten 4,5 Hz tiefe Erdung. Monaural, ohne Kopfhörer wirksam.",
        description_en: "Fifteen minutes of 7.83 Hz Schumann, ten minutes of 4.5 Hz deep grounding. Monaural, works without headphones.",
        method: EntrainmentMode::Monaural,
        carrier_hz: 174f32,
        sphere: SolfeggioSphereV4::SAMT_174,
        ambient_db: -12.0f32,
        stages: vec![
            FrequencyStage::new("Schumann", 15, 10f32, 7.83f32, 174f32, 0.5)
                .en("Schumann").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Tiefe Erdung", 10, 7.83f32, 4.5f32, 174f32, 0.5)
                .en("Deep grounding").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV4 {
        id: "solarplexus_wille",
        title: "Solarplexus-Willenskraft",
        title_en: "Solar Plexus Willpower",
        tagline: "SMR, innere Stärke, Klarheit",
        tagline_en: "SMR, inner strength, clarity",
        category: ProgramCategory::Energy,
        description: "Acht Minuten 14 Hz SMR, acht Minuten 17 Hz innere Stärke, vier Minuten 13 Hz. Kurz und kraftvoll.",
        description_en: "Eight minutes of 14 Hz SMR, eight minutes of 17 Hz inner strength, four minutes of 13 Hz. Short and powerful.",
        method: EntrainmentMode::Isochronic,
        carrier_hz: 264f32,
        sphere: SolfeggioSphereV4::PERLEN_285,
        ambient_db: -14.0f32,
        stages: vec![
            FrequencyStage::new("SMR", 8, 11f32, 14f32, 264f32, 0.5)
                .en("SMR").curve(RampCurve::Linear),
            FrequencyStage::new("Innere Stärke", 8, 14f32, 17f32, 264f32, 0.5)
                .en("Inner strength").curve(RampCurve::Linear),
            FrequencyStage::new("Ausklang", 4, 17f32, 13f32, 264f32, 0.5)
                .en("Wind-down").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "herz_kohaerenz",
        title: "Herz-Kohärenz & Ausstrahlung",
        title_en: "Heart Coherence & Radiance",
        tagline: "Alpha öffnet, Herz-Harmonie",
        tagline_en: "Alpha opens, heart harmony",
        category: ProgramCategory::Equilibrium,
        description: "Zwölf Minuten 10,0 Hz Alpha, dreizehn Minuten 7,83 Hz Herz-Harmonie. Für Ausstrahlung, die von innen kommt.",
        description_en: "Twelve minutes of 10.0 Hz alpha, thirteen minutes of 7.83 Hz heart harmony. For radiance that comes from within.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 319.5f32,
        sphere: SolfeggioSphereV4::HERZKLANG_639,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Alpha öffnet", 12, 11f32, 10.0f32, 319.5f32, 0.5)
                .en("Alpha opens").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Herz-Harmonie", 13, 10.0f32, 7.83f32, 319.5f32, 0.5)
                .en("Heart harmony").curve(RampCurve::Linear),
        ],
    },
    MasterPresetV4 {
        id: "drittes_auge",
        title: "Drittes-Auge-Klarheit",
        title_en: "Third Eye Clarity",
        tagline: "Theta öffnet, Alpha integriert",
        tagline_en: "Theta opens, alpha integrates",
        category: ProgramCategory::Depth,
        description: "Zwanzig Minuten 6,0 Hz Theta, zehn Minuten 8,5 Hz Alpha-Integration. Für klare innere Bilder.",
        description_en: "Twenty minutes of 6.0 Hz theta, ten minutes of 8.5 Hz alpha integration. For clear inner images.",
        method: EntrainmentMode::Binaural,
        carrier_hz: 213f32,
        sphere: SolfeggioSphereV4::STERNENTOR_852,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Theta öffnet", 20, 10f32, 6.0f32, 213f32, 0.5)
                .en("Theta opens").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Alpha-Integration", 10, 6.0f32, 8.5f32, 213f32, 0.5)
                .en("Alpha integration").curve(RampCurve::SmoothStep),
        ],
    },
    MasterPresetV4 {
        id: "reine_lebensenergie",
        title: "Reine Lebensenergie / Chi- & Prana-Aufladung",
        title_en: "Pure Life Energy / Chi & Prana Charge",
        tagline: "Aufladen, Vital-Fluss, Frische",
        tagline_en: "Charging, vital flow, freshness",
        category: ProgramCategory::Energy,
        description: "Zehn Minuten 7,83 Hz Aufladung, zehn Minuten 14 Hz Vital-Fluss, fünf Minuten 18 Hz Frische. Der aktive Abschluss.",
        description_en: "Ten minutes of 7.83 Hz charging, ten minutes of 14 Hz vital flow, five minutes of 18 Hz freshness. The active close.",
        method: EntrainmentMode::Hybrid,
        carrier_hz: 136.1f32,
        sphere: SolfeggioSphereV4::OM_KOSMOS_136,
        ambient_db: -13.0f32,
        stages: vec![
            FrequencyStage::new("Aufladung", 10, 10f32, 7.83f32, 136.1f32, 0.5)
                .en("Charging").curve(RampCurve::SmoothStep),
            FrequencyStage::new("Vital-Fluss", 10, 7.83f32, 14f32, 136.1f32, 0.5)
                .en("Vital flow").curve(RampCurve::Linear),
            FrequencyStage::new("Frische", 5, 14f32, 18f32, 136.1f32, 0.5)
                .en("Freshness").curve(RampCurve::SmoothStep),
        ],
    },
    ]
}

pub struct BeatCarrier {
    pub beat_hz: f32,
    pub carrier_hz: f32,
}

/// Frequenzlage zum Zeitpunkt `elapsed_sec` - wortgleich zu `evaluatePhase`.
pub fn evaluate_phase(p: &MasterPresetV4, elapsed_sec: f32) -> BeatCarrier {
    let phases = &p.stages;
    if elapsed_sec <= 0.0 {
        let f = &phases[0];
        return BeatCarrier { beat_hz: f.start_hz, carrier_hz: f.carrier_hz };
    }
    let mut acc = 0.0f32;
    for st in phases.iter() {
        let dur = st.minutes as f32 * 60.0;
        if elapsed_sec < acc + dur {
            let t = if dur <= 0.0 { 1.0 } else { (elapsed_sec - acc) / dur };
            let k = st.ramp_curve.shape(t);
            return BeatCarrier {
                beat_hz: st.start_hz + (st.end_hz - st.start_hz) * k,
                carrier_hz: st.carrier_hz,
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
    fn genau_30_presets() {
        assert_eq!(master_presets_v4().len(), 30);
    }

    #[test]
    fn alle_phasen_summen_zur_gesamtdauer() {
        for p in master_presets_v4() {
            let sum: u32 = p.stages.iter().map(|s| s.minutes).sum();
            assert_eq!(sum, p.total_minutes(), "{}: Phasensumme", p.id);
            assert!(sum > 0, "{}: keine Dauer", p.id);
        }
    }

    #[test]
    fn evaluate_phase_an_drei_zeitpunkten() {
        for p in master_presets_v4() {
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
    fn die_sieben_chakren_haben_sieben_phasen() {
        let chakra = master_presets_v4()
            .into_iter()
            .find(|p| p.id == "sieben_chakren")
            .expect("Chakra-Preset fehlt");
        assert_eq!(chakra.stages.len(), 7, "Chakra-Sequenz braucht 7 Phasen");
        for s in &chakra.stages {
            assert_eq!(s.minutes, 5, "Chakra-Phase dauert 5 Minuten");
        }
    }

    #[test]
    fn alle_23_sphaeren_sind_gekoppelt() {
        let mut used: Vec<&str> = master_presets_v4()
            .iter()
            .map(|p| p.sphere.topology())
            .collect();
        used.sort_unstable();
        used.dedup();
        assert_eq!(used.len(), 23, "nur {} Topologien gekoppelt", used.len());
    }

    #[test]
    fn alle_taglines_kurz_genug() {
        for p in master_presets_v4() {
            assert!(p.tagline.len() <= 60, "{}: tagline {} Zeichen", p.id, p.tagline.len());
            assert!(p.tagline_en.len() <= 60, "{}: tagline_en {} Zeichen", p.id, p.tagline_en.len());
        }
    }
}
