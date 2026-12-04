//! executive_leadership_presets.rs
//! ===========================================================================
//! Executive-, Leadership- & Sovereign-Expansion-Pack.
//!
//! 23 hochspezialisierte Mehrphasen-Presets:
//!  - 1–12  Business & Executive (`BUSINESS`)
//!  - 13–20 Leadership (`LEADERSHIP`)
//!  - 21–23 Sovereign (`SOVEREIGN`)
//!
//! Gegenstueck zu `ExecutiveLeadershipPresets.kt` (Android/Kotlin). Saemtliche
//! Zahlen, IDs, Titel, Taglines und Kurven sind **wortgleich** gespiegelt;
//! ein programmatischer Vergleich der Phasentabellen liegt in den Tests.
//!
//! Nutzt exakt das bestehende Datenmodell aus [`crate::presets_v2`]:
//! [`EntrainmentMethodV2`], [`CarrierWaveV2`], [`RampCurveV2`], [`PresetPhase`],
//! [`BrainwavePreset`] und [`crate::dsp_v2::AmbientWorld`].

use crate::dsp_v2::AmbientWorld;
use crate::presets_v2::{
    BrainwavePreset, CarrierWaveV2, EntrainmentMethodV2, PresetPhase, RampCurveV2,
};

const fn ph(
    name: &'static str,
    duration_minutes: f32,
    start_beat_hz: f32,
    end_beat_hz: f32,
    carrier_hz: f32,
    ramp_curve: RampCurveV2,
) -> PresetPhase {
    PresetPhase {
        name,
        duration_minutes,
        start_beat_hz,
        end_beat_hz,
        carrier_hz,
        ramp_curve,
    }
}

// ===========================================================================
// TEIL 1 — Business & Executive (1–12)
// ===========================================================================

// --- 1. C-Level Morning Ignition — 15 Min, Isochron ------------------------
const P_C_LEVEL_MORNING: [PresetPhase; 3] = [
    ph("SMR-Aufbau", 5.0, 8.0, 14.0, 220.0, RampCurveV2::Linear),
    ph("Beta-Anstieg", 7.0, 14.0, 18.0, 220.0, RampCurveV2::Linear),
    ph("Wachheits-Peak", 3.0, 18.0, 22.0, 220.0, RampCurveV2::SmoothStep),
];

pub const C_LEVEL_MORNING: BrainwavePreset = BrainwavePreset {
    id: "c_level_morning",
    title: "C-Level Morning Ignition",
    tagline: "Vom SMR in den Wachheits-Peak — in 15 Minuten",
    category: "Executive",
    description: "Der Start in den Fuehrungstag: erst SMR-Anker, dann Beta, dann ein kurzer 22-Hz-Wachheits-Peak. Drei Stufen, jede mit eigener Traegerfrequenz-Stabilitaet.",
    method: EntrainmentMethodV2::Isochronic,
    carrier_wave: CarrierWaveV2::Triangle,
    total_minutes: 15.0,
    recommended_ambient: AmbientWorld::KristallDom,
    default_ambient_db: -16.0,
    phases: &P_C_LEVEL_MORNING,
};

// --- 2. Verhandlungs-Souveraenitaet — 15 Min, Isochron ---------------------
const P_VERHANDLUNGS_SOUVERAENITAET: [PresetPhase; 3] = [
    ph("Beta-Auftakt", 2.0, 15.0, 15.0, 210.0, RampCurveV2::Linear),
    ph("Alpha-Ruhe", 8.0, 15.0, 10.5, 210.0, RampCurveV2::SmoothStep),
    ph("SMR-Praesenz", 5.0, 10.5, 13.5, 210.0, RampCurveV2::SmoothStep),
];

pub const VERHANDLUNGS_SOUVERAENITAET: BrainwavePreset = BrainwavePreset {
    id: "verhandlungs_souveraenitaet",
    title: "Verhandlungs-Souveränität",
    tagline: "Erst Ruhe, dann Präsenz: ruhig verhandeln",
    category: "Executive",
    description: "Kurz Beta als Auftakt, dann bewusst ins Alpha absenken und aus der Ruhe in SMR-Praesenz zurueckkehren. Fuer Gespraeche, in denen Ruhe staerker wirkt als Tempo.",
    method: EntrainmentMethodV2::Isochronic,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 15.0,
    recommended_ambient: AmbientWorld::OrbitalBruecke,
    default_ambient_db: -15.0,
    phases: &P_VERHANDLUNGS_SOUVERAENITAET,
};

// --- 3. Deep-Strategy & Zahlen-Sprint — 45 Min, Hybrid ---------------------
const P_DEEP_STRATEGY: [PresetPhase; 3] = [
    ph("Low-Beta", 20.0, 12.0, 16.5, 240.0, RampCurveV2::Linear),
    ph("Gamma-Peak", 15.0, 16.5, 40.0, 240.0, RampCurveV2::SmoothStep),
    ph("SMR-Ausklang", 10.0, 40.0, 14.0, 240.0, RampCurveV2::SmoothStep),
];

pub const DEEP_STRATEGY: BrainwavePreset = BrainwavePreset {
    id: "deep_strategy",
    title: "Deep-Strategy & Zahlen-Sprint",
    tagline: "Low-Beta, Gamma-Peak, SMR — 45 Min Tiefe",
    category: "Executive",
    description: "Lange Low-Beta-Strecke fuer Zahlenarbeit, dann ein 15-minuetiger 40-Hz-Gamma-Peak fuer die Synthese, danach SMR-Ausklang. Das Arbeitstier unter den Presets.",
    method: EntrainmentMethodV2::Hybrid,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 45.0,
    recommended_ambient: AmbientWorld::NeonMegacity,
    default_ambient_db: -16.0,
    phases: &P_DEEP_STRATEGY,
};

// --- 4. Pitch- & Keynote-Zuendung — 12 Min, Bilateral 3D -------------------
const P_PITCH_KEYNOTE: [PresetPhase; 2] = [
    ph("Alpha-Einstieg", 4.0, 16.0, 11.0, 256.0, RampCurveV2::SmoothStep),
    ph("Beta-Zuendung", 8.0, 11.0, 18.0, 256.0, RampCurveV2::Exponential),
];

pub const PITCH_KEYNOTE: BrainwavePreset = BrainwavePreset {
    id: "pitch_keynote",
    title: "Pitch- & Keynote-Zündung",
    tagline: "Alpha rein, Beta raus: Bühne in 12 Minuten",
    category: "Executive",
    description: "Vier Minuten Alpha zum Sammeln, dann acht Minuten Beta-Zuendung mit aufgesetztem 38-Hz-Gamma-Impuls. Fuer den Auftritt, bei dem die ersten zwei Saetze entscheiden.",
    method: EntrainmentMethodV2::Bilateral3D,
    carrier_wave: CarrierWaveV2::Triangle,
    total_minutes: 12.0,
    recommended_ambient: AmbientWorld::KristallDom,
    default_ambient_db: -17.0,
    phases: &P_PITCH_KEYNOTE,
};

// --- 5. Krisen-Kaelte / Druck-Immunitaet — 15 Min, Monaural ----------------
const P_KRISEN_KAELTE: [PresetPhase; 3] = [
    ph("Anker-Absenkung", 2.0, 18.0, 13.0, 180.0, RampCurveV2::SmoothStep),
    ph("SMR-Anker konstant", 10.0, 13.0, 13.0, 180.0, RampCurveV2::Linear),
    ph("Stabilisierung", 3.0, 13.0, 14.0, 180.0, RampCurveV2::Linear),
];

pub const KRISEN_KAELTE: BrainwavePreset = BrainwavePreset {
    id: "krisen_kaelte",
    title: "Krisen-Kälte / Druck-Immunität",
    tagline: "Druck kommt an, du bleibst ruhig",
    category: "Executive",
    description: "Aus dem Stress-Beta schnell in den 13-Hz-SMR-Anker und dort zwoelf Minuten halten, dann leicht anheben auf 14 Hz. Monaural, damit es auch im offenen Raum ohne Kopfhoerer traegt.",
    method: EntrainmentMethodV2::Monaural,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 15.0,
    recommended_ambient: AmbientWorld::GletscherHoehle,
    default_ambient_db: -15.0,
    phases: &P_KRISEN_KAELTE,
};

// --- 6. Post-Lunch-Fokus-Boost — 20 Min, Isochron --------------------------
const P_POST_LUNCH_FOKUS: [PresetPhase; 3] = [
    ph("Low-Beta", 8.0, 10.0, 15.0, 230.0, RampCurveV2::Linear),
    ph("Beta-Anhebung", 9.0, 15.0, 19.0, 230.0, RampCurveV2::SmoothStep),
    ph("SMR-Stabilisierung", 3.0, 19.0, 14.0, 230.0, RampCurveV2::SmoothStep),
];

pub const POST_LUNCH_FOKUS: BrainwavePreset = BrainwavePreset {
    id: "post_lunch_fokus",
    title: "Post-Lunch-Fokus-Boost",
    tagline: "Durchs Mittagstief ohne Kaffee",
    category: "Executive",
    description: "Gegen das Nachmittagstief: Low-Beta anheben, kurz auf 19 Hz gehen und mit drei Minuten SMR sauber auslaufen, statt ueberdreht zu enden.",
    method: EntrainmentMethodV2::Isochronic,
    carrier_wave: CarrierWaveV2::SoftSaw,
    total_minutes: 20.0,
    recommended_ambient: AmbientWorld::NeonMegacity,
    default_ambient_db: -15.0,
    phases: &P_POST_LUNCH_FOKUS,
};

// --- 7. Boardroom-Vision / Querdenker-Flow — 30 Min, Binaural --------------
const P_BOARDROOM_VISION: [PresetPhase; 3] = [
    ph("Theta-Assoziation", 15.0, 11.0, 6.5, 192.0, RampCurveV2::SmoothStep),
    ph("Gamma-Synthese", 8.0, 6.5, 40.0, 192.0, RampCurveV2::Exponential),
    ph("Alpha-Klarheit", 7.0, 40.0, 12.0, 192.0, RampCurveV2::SmoothStep),
];

pub const BOARDROOM_VISION: BrainwavePreset = BrainwavePreset {
    id: "boardroom_vision",
    title: "Boardroom-Vision / Querdenker-Flow",
    tagline: "Theta-Assoziation trifft Gamma-Synthese",
    category: "Executive",
    description: "Fuenfzehn Minuten Theta fuer ungewoehnliche Verknuepfungen, dann ein Gamma-Block, in dem das Material zusammenschiebt, und Alpha-Klarheit fuer die Praesentation.",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 30.0,
    recommended_ambient: AmbientWorld::TapeKosmos,
    default_ambient_db: -13.0,
    phases: &P_BOARDROOM_VISION,
};

// --- 8. Schwieriges Gespraech / Fuehrungs-Klarheit — 15 Min, Bilateral 3D --
const P_SCHWIERIGES_GESPRAECH: [PresetPhase; 2] = [
    ph("Empathie & Ruhe", 10.0, 14.0, 9.5, 174.0, RampCurveV2::SmoothStep),
    ph("Klare Autoritaet", 5.0, 9.5, 12.5, 174.0, RampCurveV2::SmoothStep),
];

pub const SCHWIERIGES_GESPRAECH: BrainwavePreset = BrainwavePreset {
    id: "schwieriges_gespraech",
    title: "Schwieriges Gespräch / Führungs-Klarheit",
    tagline: "Empathie und Autorität im selben Ton",
    category: "Executive",
    description: "Zehn Minuten Alpha-Empathie, damit du hoerst statt zu argumentieren, dann fuenf Minuten 12,5 Hz fuer klare, ruhige Autoritaet im selben Gespraech.",
    method: EntrainmentMethodV2::Bilateral3D,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 15.0,
    recommended_ambient: AmbientWorld::AuroraChor,
    default_ambient_db: -14.0,
    phases: &P_SCHWIERIGES_GESPRAECH,
};

// --- 9. CEO-Powernap ohne Kater — 20 Min, Hybrid ---------------------------
const P_CEO_POWERNAP: [PresetPhase; 3] = [
    ph("Theta-Regeneration", 13.0, 11.0, 4.5, 160.0, RampCurveV2::SmoothStep),
    ph("Aufwach-Rampe", 4.0, 4.5, 16.0, 160.0, RampCurveV2::Exponential),
    ph("Stabilisierung", 3.0, 16.0, 14.0, 160.0, RampCurveV2::Linear),
];

pub const CEO_POWERNAP: BrainwavePreset = BrainwavePreset {
    id: "ceo_powernap",
    title: "CEO-Powernap ohne Kater",
    tagline: "20 Minuten Schlaf, kein Kater danach",
    category: "Executive",
    description: "Dreizehn Minuten Theta-Regeneration, dann ein zuegiger Aufwach-Ramp auf 16 Hz und drei Minuten Stabilisierung auf 14 Hz. Endet wach und ansprechbar, nicht benommen.",
    method: EntrainmentMethodV2::Hybrid,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 20.0,
    recommended_ambient: AmbientWorld::Nachtzug,
    default_ambient_db: -11.0,
    phases: &P_CEO_POWERNAP,
};

// --- 10. Jetlag- & Langstrecken-Reset — 30 Min, Binaural -------------------
const P_JETLAG_RESET: [PresetPhase; 3] = [
    ph("Schumann-Erdung", 12.0, 10.0, 7.83, 136.1, RampCurveV2::SmoothStep),
    ph("Kurz-Regeneration", 10.0, 7.83, 5.5, 136.1, RampCurveV2::Linear),
    ph("Beta-Aktivierung", 8.0, 5.5, 15.0, 136.1, RampCurveV2::Exponential),
];

pub const JETLAG_RESET: BrainwavePreset = BrainwavePreset {
    id: "jetlag_reset",
    title: "Jetlag- & Langstrecken-Reset",
    tagline: "Schumann-Erdung gegen Jetlag-Trägheit",
    category: "Executive",
    description: "Erst auf die Erdresonanz 7,83 Hz erden, dann kurz auf 5,5 Hz regenerieren und mit einem exponentiellen Beta-Ramp auf 15 Hz wieder verfuegbar sein.",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 30.0,
    recommended_ambient: AmbientWorld::TiefseeAbyss,
    default_ambient_db: -12.0,
    phases: &P_JETLAG_RESET,
};

// --- 11. Feierabend-Cut / Cortisol-Abschaltung — 20 Min, Bilateral 3D ------
const P_FEIERABEND_CUT: [PresetPhase; 2] = [
    ph("Buerobeta nach Alpha", 8.0, 18.0, 10.0, 174.0, RampCurveV2::SmoothStep),
    ph("Tief-Entspannung", 12.0, 10.0, 6.2, 174.0, RampCurveV2::Linear),
];

pub const FEIERABEND_CUT: BrainwavePreset = BrainwavePreset {
    id: "feierabend_cut",
    title: "Feierabend-Cut / Cortisol-Abschaltung",
    tagline: "Cortisol runter, kein Aufwach-Ramp",
    category: "Executive",
    description: "Vom Buerobeta ueber Alpha in 6,2 Hz Tief-Entspannung — bewusst ohne Aufwach-Ramp, weil dieser Abend nicht mehr produktiv werden soll.",
    method: EntrainmentMethodV2::Bilateral3D,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 20.0,
    recommended_ambient: AmbientWorld::Nachtwald,
    default_ambient_db: -12.0,
    phases: &P_FEIERABEND_CUT,
};

// --- 12. Executive Deep-Sleep Recovery — 50 Min, Binaural ------------------
const P_EXECUTIVE_DEEP_SLEEP: [PresetPhase; 4] = [
    ph("Alpha", 5.0, 10.0, 10.0, 128.0, RampCurveV2::Linear),
    ph("Theta", 10.0, 10.0, 5.5, 128.0, RampCurveV2::SmoothStep),
    ph("Delta", 15.0, 5.5, 2.2, 128.0, RampCurveV2::SmoothStep),
    ph("Tief-Delta", 20.0, 2.2, 1.0, 128.0, RampCurveV2::Linear),
];

pub const EXECUTIVE_DEEP_SLEEP: BrainwavePreset = BrainwavePreset {
    id: "executive_deep_sleep",
    title: "Executive Deep-Sleep Recovery",
    tagline: "Von Alpha bis Tief-Delta in 50 Minuten",
    category: "Executive",
    description: "Fuenfzig Minuten stufenweiser Abstieg bis 1,0 Hz Tief-Delta, ohne Aufwach-Ramp. Fuer die Nacht nach einem langen Fuehrungstag.",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 50.0,
    recommended_ambient: AmbientWorld::TiefseeAbyss,
    default_ambient_db: -10.0,
    phases: &P_EXECUTIVE_DEEP_SLEEP,
};

// ===========================================================================
// TEIL 2 — Leadership (13–20)
// ===========================================================================

// --- 13. Empathische Fuehrung — 15 Min, Binaural --------------------------
const P_EMPATHISCHE_FUEHRUNG: [PresetPhase; 2] = [
    ph("Alpha-Offenheit", 10.0, 12.0, 9.0, 174.0, RampCurveV2::SmoothStep),
    ph("Wache Empathie", 5.0, 9.0, 10.5, 174.0, RampCurveV2::SmoothStep),
];

pub const EMPATHISCHE_FUEHRUNG: BrainwavePreset = BrainwavePreset {
    id: "empathische_fuehrung",
    title: "Empathische Führung / Aktives Zuhören",
    tagline: "Zuhören, ohne sich zu verlieren",
    category: "Leadership",
    description: "Zehn Minuten Alpha-Offenheit fuer echtes Zuhoeren, dann fuenf Minuten 10,5 Hz, damit die Wachheit dabei nicht kippt.",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 15.0,
    recommended_ambient: AmbientWorld::AuroraChor,
    default_ambient_db: -14.0,
    phases: &P_EMPATHISCHE_FUEHRUNG,
};

// --- 14. Konflikt-Mediation — 15 Min, Bilateral 3D ------------------------
const P_KONFLIKT_MEDIATION: [PresetPhase; 2] = [
    ph("Tiefe Alpha-Ruhe", 9.0, 15.0, 8.5, 180.0, RampCurveV2::SmoothStep),
    ph("Klare Neutralitaet", 6.0, 8.5, 11.5, 180.0, RampCurveV2::SmoothStep),
];

pub const KONFLIKT_MEDIATION: BrainwavePreset = BrainwavePreset {
    id: "konflikt_mediation",
    title: "Konflikt-Mediation / Deeskalation",
    tagline: "Erst deeskalieren, dann neutral bleiben",
    category: "Leadership",
    description: "Neun Minuten tiefe Alpha-Ruhe zum Herunterholen, dann sechs Minuten 11,5 Hz fuer eine Neutralitaet, die nicht kalt wirkt.",
    method: EntrainmentMethodV2::Bilateral3D,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 15.0,
    recommended_ambient: AmbientWorld::TiefseeAbyss,
    default_ambient_db: -14.0,
    phases: &P_KONFLIKT_MEDIATION,
};

// --- 15. Anti-Decision-Fatigue — 20 Min, Hybrid ---------------------------
const P_ANTI_DECISION_FATIGUE: [PresetPhase; 3] = [
    ph("Mental-Reset", 7.0, 16.0, 10.0, 220.0, RampCurveV2::SmoothStep),
    ph("SMR-Stabilitaet", 8.0, 10.0, 14.5, 220.0, RampCurveV2::Linear),
    ph("Gamma-Klarheits-Impuls", 5.0, 14.5, 40.0, 220.0, RampCurveV2::Exponential),
];

pub const ANTI_DECISION_FATIGUE: BrainwavePreset = BrainwavePreset {
    id: "anti_decision_fatigue",
    title: "Anti-Decision-Fatigue / Entscheidungs-Reset",
    tagline: "Raus aus der Entscheidungsmüdigkeit",
    category: "Leadership",
    description: "Erst ein harter Mental-Reset auf 10 Hz, dann SMR-Stabilitaet und am Ende ein kurzer 40-Hz-Impuls fuer die letzte offene Entscheidung.",
    method: EntrainmentMethodV2::Hybrid,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 20.0,
    recommended_ambient: AmbientWorld::OrbitalBruecke,
    default_ambient_db: -15.0,
    phases: &P_ANTI_DECISION_FATIGUE,
};

// --- 16. Townhall- & Team-Charisma — 12 Min, Isochron ---------------------
const P_TOWNHALL_CHARISMA: [PresetPhase; 3] = [
    ph("Alpha-Basis", 3.0, 11.0, 11.0, 240.0, RampCurveV2::Linear),
    ph("Beta-Energie", 5.0, 11.0, 15.0, 240.0, RampCurveV2::Linear),
    ph("Souveraene Ausstrahlung", 4.0, 15.0, 18.0, 240.0, RampCurveV2::SmoothStep),
];

pub const TOWNHALL_CHARISMA: BrainwavePreset = BrainwavePreset {
    id: "townhall_charisma",
    title: "Townhall- & Team-Charisma",
    tagline: "Drei Stufen zur souveränen Bühne",
    category: "Leadership",
    description: "Drei Minuten Alpha als Basis, fuenf Minuten Beta-Energie, vier Minuten 18 Hz fuer souveraene Ausstrahlung vor vollem Saal.",
    method: EntrainmentMethodV2::Isochronic,
    carrier_wave: CarrierWaveV2::Triangle,
    total_minutes: 12.0,
    recommended_ambient: AmbientWorld::KristallDom,
    default_ambient_db: -16.0,
    phases: &P_TOWNHALL_CHARISMA,
};

// --- 17. Loslassen & Delegieren — 20 Min, Monaural ------------------------
const P_LOSLASSEN_DELEGIEREN: [PresetPhase; 2] = [
    ph("Alpha-Weite", 10.0, 16.0, 9.5, 136.1, RampCurveV2::SmoothStep),
    ph("Schumann-Erdung", 10.0, 9.5, 7.83, 136.1, RampCurveV2::Linear),
];

pub const LOSLASSEN_DELEGIEREN: BrainwavePreset = BrainwavePreset {
    id: "loslassen_delegieren",
    title: "Loslassen & Delegieren",
    tagline: "Kontrolle abgeben und weitermachen",
    category: "Leadership",
    description: "Vom Kontroll-Beta in Alpha-Weite und schliesslich auf die Erdresonanz 7,83 Hz. Fuer den Moment, in dem Abgeben schwerer faellt als selbst machen.",
    method: EntrainmentMethodV2::Monaural,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 20.0,
    recommended_ambient: AmbientWorld::Nachtwald,
    default_ambient_db: -12.0,
    phases: &P_LOSLASSEN_DELEGIEREN,
};

// --- 18. Change-Management-Resilienz — 25 Min, Hybrid ---------------------
const P_CHANGE_RESILIENZ: [PresetPhase; 3] = [
    ph("SMR-Stabilitaet", 12.0, 14.0, 12.5, 192.0, RampCurveV2::SmoothStep),
    ph("Gelassenheit", 7.0, 12.5, 10.0, 192.0, RampCurveV2::Linear),
    ph("Ruhige Tatkraft", 6.0, 10.0, 13.5, 192.0, RampCurveV2::SmoothStep),
];

pub const CHANGE_RESILIENZ: BrainwavePreset = BrainwavePreset {
    id: "change_resilienz",
    title: "Change-Management-Resilienz",
    tagline: "Wandel tragen, ohne zu kippen",
    category: "Leadership",
    description: "Zwoelf Minuten SMR-Stabilitaet als Fundament, sieben Minuten Gelassenheit, sechs Minuten ruhige Tatkraft — fuer Veraenderungen, die sich ueber Monate ziehen.",
    method: EntrainmentMethodV2::Hybrid,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 25.0,
    recommended_ambient: AmbientWorld::GletscherHoehle,
    default_ambient_db: -15.0,
    phases: &P_CHANGE_RESILIENZ,
};

// --- 19. Mitarbeiter-Coaching & Menschenkenntnis — 25 Min, Binaural -------
const P_COACHING_MENSCHENKENNTNIS: [PresetPhase; 2] = [
    ph("Theta-Intuition", 14.0, 11.0, 7.2, 210.0, RampCurveV2::SmoothStep),
    ph("Alpha-Dialog", 11.0, 7.2, 10.5, 210.0, RampCurveV2::SmoothStep),
];

pub const COACHING_MENSCHENKENNTNIS: BrainwavePreset = BrainwavePreset {
    id: "coaching_menschenkenntnis",
    title: "Mitarbeiter-Coaching & Menschenkenntnis",
    tagline: "Intuition öffnen, Dialog halten",
    category: "Leadership",
    description: "Vierzehn Minuten Theta fuer Intuition und Zwischentoene, dann elf Minuten Alpha-Dialog, damit daraus ein Gespraech wird und keine Deutung.",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 25.0,
    recommended_ambient: AmbientWorld::TapeKosmos,
    default_ambient_db: -13.0,
    phases: &P_COACHING_MENSCHENKENNTNIS,
};

// --- 20. Fuehrungs-Regeneration / Burnout-Schutz — 30 Min, Binaural -------
const P_BURNOUT_SCHUTZ: [PresetPhase; 3] = [
    ph("Theta", 10.0, 12.0, 7.5, 144.0, RampCurveV2::SmoothStep),
    ph("Grenz-Delta", 14.0, 7.5, 3.5, 144.0, RampCurveV2::Linear),
    ph("Sanfte Rueckkehr", 6.0, 3.5, 8.5, 144.0, RampCurveV2::SmoothStep),
];

pub const BURNOUT_SCHUTZ: BrainwavePreset = BrainwavePreset {
    id: "burnout_schutz",
    title: "Führungs-Regeneration / Burnout-Schutz",
    tagline: "Regeneration, bevor die Grenze kommt",
    category: "Leadership",
    description: "Zehn Minuten Theta, vierzehn Minuten Grenz-Delta bei 3,5 Hz und sechs Minuten sanfte Rueckkehr auf 8,5 Hz. Tiefe Erholung mit kontrolliertem Ausstieg.",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 30.0,
    recommended_ambient: AmbientWorld::Nachtzug,
    default_ambient_db: -11.0,
    phases: &P_BURNOUT_SCHUTZ,
};

// ===========================================================================
// TEIL 3 — Sovereign (21–23)
// ===========================================================================

// --- 21. Eiserner Thron / Absolute Entschlusskraft — 20 Min, Isochron -----
const P_EISERNER_THRON: [PresetPhase; 3] = [
    ph("SMR-Fokus", 4.0, 14.0, 14.0, 220.0, RampCurveV2::Linear),
    ph("High-Beta-Durchsetzung", 11.0, 14.0, 19.0, 220.0, RampCurveV2::SmoothStep),
    ph("Eiskalte Klarheit", 5.0, 19.0, 15.0, 220.0, RampCurveV2::SmoothStep),
];

pub const EISERNER_THRON: BrainwavePreset = BrainwavePreset {
    id: "eiserner_thron",
    title: "Eiserner Thron / Absolute Entschlusskraft",
    tagline: "Entschluss, Durchsetzung, eiskalte Klarheit",
    category: "Sovereign",
    description: "Vier Minuten SMR-Fokus, elf Minuten 19 Hz Durchsetzungskraft, fuenf Minuten 15 Hz eiskalte Klarheit. Fuer Entscheidungen, die niemand fuer dich treffen wird.",
    method: EntrainmentMethodV2::Isochronic,
    carrier_wave: CarrierWaveV2::SoftSaw,
    total_minutes: 20.0,
    recommended_ambient: AmbientWorld::OrbitalBruecke,
    default_ambient_db: -15.0,
    phases: &P_EISERNER_THRON,
};

// --- 22. Machiavelli-Schachbrett / Grossstrategie — 40 Min, Hybrid --------
const P_MACHIAVELLI: [PresetPhase; 4] = [
    ph("Alpha-Ueberblick", 8.0, 10.5, 10.5, 256.0, RampCurveV2::Linear),
    ph("Theta-Mustererkennung", 12.0, 10.5, 7.5, 256.0, RampCurveV2::SmoothStep),
    ph("Gamma-Synthese", 12.0, 7.5, 40.0, 256.0, RampCurveV2::Exponential),
    ph("SMR-Fixierung", 8.0, 40.0, 14.0, 256.0, RampCurveV2::SmoothStep),
];

pub const MACHIAVELLI: BrainwavePreset = BrainwavePreset {
    id: "machiavelli",
    title: "Machiavelli-Schachbrett / Großstrategie",
    tagline: "Alpha, Theta, Gamma: Großstrategie",
    category: "Sovereign",
    description: "Acht Minuten Alpha-Ueberblick, zwoelf Minuten Theta fuer Mustererkennung, zwoelf Minuten Gamma-Synthese und acht Minuten SMR-Fixierung. Vier Ebenen, ein Bild.",
    method: EntrainmentMethodV2::Hybrid,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 40.0,
    recommended_ambient: AmbientWorld::Singularitaet,
    default_ambient_db: -14.0,
    phases: &P_MACHIAVELLI,
};

// --- 23. Souveraene Einsamkeit / Stoische Immunitaet — 25 Min, Monaural ---
const P_SOUVERAENE_EINSAMKEIT: [PresetPhase; 3] = [
    ph("SMR-Schild", 10.0, 15.0, 12.0, 160.0, RampCurveV2::SmoothStep),
    ph("Stoische Gelassenheit", 10.0, 12.0, 8.5, 160.0, RampCurveV2::Linear),
    ph("Unerschuetterliche Praesenz", 5.0, 8.5, 11.0, 160.0, RampCurveV2::SmoothStep),
];

pub const SOUVERAENE_EINSAMKEIT: BrainwavePreset = BrainwavePreset {
    id: "souveraene_einsamkeit",
    title: "Souveräne Einsamkeit / Stoische Immunität",
    tagline: "Stoisches Schild gegen äußere Störungen",
    category: "Sovereign",
    description: "Zwoelf Hz als SMR-Schild, dann 8,5 Hz tiefe stoische Gelassenheit, am Ende 11 Hz unerschuetterliche Praesenz. Monaural, damit das Schild auch ohne Kopfhoerer steht.",
    method: EntrainmentMethodV2::Monaural,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 25.0,
    recommended_ambient: AmbientWorld::GletscherHoehle,
    default_ambient_db: -13.0,
    phases: &P_SOUVERAENE_EINSAMKEIT,
};

// ===========================================================================
// Sammlungen
// ===========================================================================

/// Die 12 Business- & Executive-Presets (1–12).
pub const BUSINESS: [BrainwavePreset; 12] = [
    C_LEVEL_MORNING,
    VERHANDLUNGS_SOUVERAENITAET,
    DEEP_STRATEGY,
    PITCH_KEYNOTE,
    KRISEN_KAELTE,
    POST_LUNCH_FOKUS,
    BOARDROOM_VISION,
    SCHWIERIGES_GESPRAECH,
    CEO_POWERNAP,
    JETLAG_RESET,
    FEIERABEND_CUT,
    EXECUTIVE_DEEP_SLEEP,
];

/// Die 8 Leadership-Presets (13–20).
pub const LEADERSHIP: [BrainwavePreset; 8] = [
    EMPATHISCHE_FUEHRUNG,
    KONFLIKT_MEDIATION,
    ANTI_DECISION_FATIGUE,
    TOWNHALL_CHARISMA,
    LOSLASSEN_DELEGIEREN,
    CHANGE_RESILIENZ,
    COACHING_MENSCHENKENNTNIS,
    BURNOUT_SCHUTZ,
];

/// Die 3 Sovereign-Presets (21–23).
pub const SOVEREIGN: [BrainwavePreset; 3] = [EISERNER_THRON, MACHIAVELLI, SOUVERAENE_EINSAMKEIT];

/// Alle 23 Presets in Anzeigereihenfolge.
pub const ALL: [BrainwavePreset; 23] = [
    C_LEVEL_MORNING,
    VERHANDLUNGS_SOUVERAENITAET,
    DEEP_STRATEGY,
    PITCH_KEYNOTE,
    KRISEN_KAELTE,
    POST_LUNCH_FOKUS,
    BOARDROOM_VISION,
    SCHWIERIGES_GESPRAECH,
    CEO_POWERNAP,
    JETLAG_RESET,
    FEIERABEND_CUT,
    EXECUTIVE_DEEP_SLEEP,
    EMPATHISCHE_FUEHRUNG,
    KONFLIKT_MEDIATION,
    ANTI_DECISION_FATIGUE,
    TOWNHALL_CHARISMA,
    LOSLASSEN_DELEGIEREN,
    CHANGE_RESILIENZ,
    COACHING_MENSCHENKENNTNIS,
    BURNOUT_SCHUTZ,
    EISERNER_THRON,
    MACHIAVELLI,
    SOUVERAENE_EINSAMKEIT,
];

pub fn by_id(id: &str) -> Option<&'static BrainwavePreset> {
    ALL.iter().find(|p| p.id == id)
}

pub fn by_category(category: &str) -> Vec<&'static BrainwavePreset> {
    ALL.iter().filter(|p| p.category == category).collect()
}

// ===========================================================================
// Tests
// ===========================================================================

#[cfg(test)]
mod tests {
    use super::*;
    use crate::dsp_v2::{MAX_DB, MIN_DB};

    #[test]
    fn counts_are_12_8_3_and_23() {
        assert_eq!(BUSINESS.len(), 12);
        assert_eq!(LEADERSHIP.len(), 8);
        assert_eq!(SOVEREIGN.len(), 3);
        assert_eq!(ALL.len(), 23);
    }

    #[test]
    fn ids_are_unique() {
        let mut seen = std::collections::HashSet::new();
        for p in ALL.iter() {
            assert!(seen.insert(p.id), "Doppelte ID: {}", p.id);
        }
        assert_eq!(seen.len(), 23);
    }

    #[test]
    fn phase_durations_match_total() {
        for p in ALL.iter() {
            let sum: f32 = p.phases.iter().map(|x| x.duration_minutes).sum();
            assert!(
                (sum - p.total_minutes).abs() < 0.01,
                "{}: Phasensumme {sum} != totalMinuten {}",
                p.id,
                p.total_minutes
            );
        }
    }

    /// Jede Phasengrenze muss stetig sein - sonst springt die Frequenz hoerbar.
    #[test]
    fn phases_are_continuous() {
        for p in ALL.iter() {
            for w in p.phases.windows(2) {
                assert!(
                    (w[0].end_beat_hz - w[1].start_beat_hz).abs() < 1e-3,
                    "{}: Sprung von '{}' ({:.3}) nach '{}' ({:.3})",
                    p.id,
                    w[0].name,
                    w[0].end_beat_hz,
                    w[1].name,
                    w[1].start_beat_hz
                );
            }
        }
    }

    #[test]
    fn taglines_are_present_and_short() {
        for p in ALL.iter() {
            assert!(!p.tagline.is_empty(), "{}: tagline fehlt", p.id);
            assert!(
                p.tagline.chars().count() <= 60,
                "{}: tagline {} Zeichen",
                p.id,
                p.tagline.chars().count()
            );
        }
    }

    #[test]
    fn evaluator_hits_phase_boundaries() {
        for p in ALL.iter() {
            let (b, c) = p.evaluate_phase(0.0);
            assert!((b - p.phases[0].start_beat_hz).abs() < 1e-3);
            assert!((c - p.phases[0].carrier_hz).abs() < 1e-3);

            let mut acc = 0.0f32;
            for phase in p.phases.iter() {
                acc += phase.duration_seconds();
                let (b, _) = p.evaluate_phase(acc - 1e-3);
                assert!(
                    (b - phase.end_beat_hz).abs() < 0.05,
                    "{} nach '{}': {b:.3} statt {:.3}",
                    p.id,
                    phase.name,
                    phase.end_beat_hz
                );
            }

            let (b, c) = p.evaluate_phase(p.total_seconds() + 60.0);
            let last = p.phases.last().unwrap();
            assert!((b - last.end_beat_hz).abs() < 1e-3);
            assert!((c - last.carrier_hz).abs() < 1e-3);
        }
    }

    #[test]
    fn carrier_is_constant_within_a_preset() {
        // Laut Vorgabe hat jedes Preset genau eine Traegerfrequenz.
        for p in ALL.iter() {
            let first = p.phases[0].carrier_hz;
            for phase in p.phases.iter() {
                assert!(
                    (phase.carrier_hz - first).abs() < 1e-6,
                    "{}: Traeger wechselt von {first} auf {}",
                    p.id,
                    phase.carrier_hz
                );
            }
        }
    }

    #[test]
    fn ambient_db_is_in_range_and_worlds_exist() {
        for p in ALL.iter() {
            assert!(
                p.default_ambient_db >= MIN_DB && p.default_ambient_db <= MAX_DB,
                "{}: Pegel ausserhalb des Bereichs",
                p.id
            );
            assert!(
                AmbientWorld::ALL.contains(&p.recommended_ambient),
                "{} verweist auf unbekannte Welt",
                p.id
            );
        }
    }

    #[test]
    fn categories_are_the_three_declared() {
        for p in ALL.iter() {
            assert!(
                matches!(p.category, "Executive" | "Leadership" | "Sovereign"),
                "{}: unbekannte Kategorie '{}'",
                p.id,
                p.category
            );
        }
        assert_eq!(by_category("Executive").len(), 12);
        assert_eq!(by_category("Leadership").len(), 8);
        assert_eq!(by_category("Sovereign").len(), 3);
    }

    #[test]
    fn by_id_finds_every_preset() {
        for p in ALL.iter() {
            assert!(by_id(p.id).is_some(), "{} nicht auffindbar", p.id);
        }
        assert!(by_id("gibt_es_nicht").is_none());
    }
}