//! Datenmodelle für NeuroWave Studio (Windows-Port der Android-App).

use egui::Color32;
use serde::{Deserialize, Serialize};

// ---------------------------------------------------------------------------
// Frequenzbänder
// ---------------------------------------------------------------------------

#[derive(Clone, Copy, PartialEq, Eq, Serialize, Deserialize, Debug)]
pub enum BrainwaveBand {
    Epsilon,
    Delta,
    Theta,
    Alpha,
    Beta,
    Gamma,
}

impl BrainwaveBand {
    pub const ALL: [BrainwaveBand; 6] = [
        BrainwaveBand::Epsilon,
        BrainwaveBand::Delta,
        BrainwaveBand::Theta,
        BrainwaveBand::Alpha,
        BrainwaveBand::Beta,
        BrainwaveBand::Gamma,
    ];

    pub fn name(self) -> &'static str {
        match self {
            BrainwaveBand::Epsilon => "Epsilon",
            BrainwaveBand::Delta => "Delta",
            BrainwaveBand::Theta => "Theta",
            BrainwaveBand::Alpha => "Alpha",
            BrainwaveBand::Beta => "Beta",
            BrainwaveBand::Gamma => "Gamma",
        }
    }

    pub fn range(self) -> &'static str {
        match self {
            BrainwaveBand::Epsilon => "0,1 - 0,5 Hz",
            BrainwaveBand::Delta => "0,5 - 4,0 Hz",
            BrainwaveBand::Theta => "4,0 - 8,0 Hz",
            BrainwaveBand::Alpha => "8,0 - 13,0 Hz",
            BrainwaveBand::Beta => "13,0 - 30,0 Hz",
            BrainwaveBand::Gamma => "30,0 - 100 Hz",
        }
    }

    pub fn effect(self) -> &'static str {
        match self {
            BrainwaveBand::Epsilon => "Tiefe Stille, ekstatische Meditation & Bewusstseinsweite",
            BrainwaveBand::Delta => "Tiefschlaf, koerperliche Regeneration & Tiefenentspannung",
            BrainwaveBand::Theta => "Tiefe Meditation, Intuition, Kreativitaet & Traumzustand",
            BrainwaveBand::Alpha => "Wache Entspannung, Stressabbau, Flow & Lernbereitschaft",
            BrainwaveBand::Beta => "Analytischer Fokus, Wachheit, Konzentration & Energie",
            BrainwaveBand::Gamma => "Hoechstleistung, kognitive Synthese & neuronale Kohaerenz",
        }
    }

    pub fn accent(self) -> Color32 {
        match self {
            BrainwaveBand::Epsilon => Color32::from_rgb(0xA9, 0x70, 0xFF),
            BrainwaveBand::Delta => Color32::from_rgb(0x5E, 0x8B, 0xFF),
            BrainwaveBand::Theta => Color32::from_rgb(0x1E, 0xE3, 0xCF),
            BrainwaveBand::Alpha => Color32::from_rgb(0x3E, 0xF0, 0x8B),
            BrainwaveBand::Beta => Color32::from_rgb(0xFF, 0xB8, 0x4D),
            BrainwaveBand::Gamma => Color32::from_rgb(0xFF, 0x5E, 0x99),
        }
    }

    pub fn from_beat(hz: f32) -> Self {
        if hz < 0.5 {
            BrainwaveBand::Epsilon
        } else if hz < 4.0 {
            BrainwaveBand::Delta
        } else if hz < 8.0 {
            BrainwaveBand::Theta
        } else if hz < 13.0 {
            BrainwaveBand::Alpha
        } else if hz < 30.0 {
            BrainwaveBand::Beta
        } else {
            BrainwaveBand::Gamma
        }
    }

    /// Standard-Referenzwerte (Beat, Träger) für einen Band-Schnellstart.
    pub fn defaults(self) -> (f32, f32) {
        match self {
            BrainwaveBand::Epsilon => (0.3, 136.1),
            BrainwaveBand::Delta => (2.5, 174.0),
            BrainwaveBand::Theta => (6.3, 210.0),
            BrainwaveBand::Alpha => (10.0, 256.0),
            BrainwaveBand::Beta => (18.0, 320.0),
            BrainwaveBand::Gamma => (40.0, 432.0),
        }
    }
}

// ---------------------------------------------------------------------------
// Entrainment-Methoden
// ---------------------------------------------------------------------------

#[derive(Clone, Copy, PartialEq, Eq, Serialize, Deserialize, Debug)]
pub enum EntrainmentMode {
    Binaural,
    Isochronic,
    Monaural,
    Bilateral,
    Hybrid,
}

impl EntrainmentMode {
    pub const ALL: [EntrainmentMode; 5] = [
        EntrainmentMode::Binaural,
        EntrainmentMode::Isochronic,
        EntrainmentMode::Monaural,
        EntrainmentMode::Bilateral,
        EntrainmentMode::Hybrid,
    ];

    pub fn name(self) -> &'static str {
        match self {
            EntrainmentMode::Binaural => "Binaurale Beats",
            EntrainmentMode::Isochronic => "Isochrone Toene",
            EntrainmentMode::Monaural => "Monaurale Beats",
            EntrainmentMode::Bilateral => "Bilateral 3D-Pan",
            EntrainmentMode::Hybrid => "Kombiniert (Binaural + Isochron)",
        }
    }

    pub fn short(self) -> &'static str {
        match self {
            EntrainmentMode::Binaural => "Binaural",
            EntrainmentMode::Isochronic => "Isochron",
            EntrainmentMode::Monaural => "Monaural",
            EntrainmentMode::Bilateral => "Bilateral",
            EntrainmentMode::Hybrid => "Kombiniert",
        }
    }

    pub fn description(self) -> &'static str {
        match self {
            EntrainmentMode::Binaural => {
                "Zwei leicht versetzte Frequenzen (L & R) erzeugen eine sanfte mentale Schwebung im Gehirn."
            }
            EntrainmentMode::Isochronic => {
                "Praezise rhythmische Amplituden-Pulse in der Zielfrequenz - auch ohne Kopfhoerer wirksam."
            }
            EntrainmentMode::Monaural => {
                "Beide Sinuswellen werden akustisch auf beiden Kanaelen ueberlagert fuer eine klare physische Schwebung."
            }
            EntrainmentMode::Bilateral => {
                "Sanfte raeumliche Links-Rechts-Bewegung im Rhythmus der Gehirnwellenfrequenz fuer tiefe Balance."
            }
            EntrainmentMode::Hybrid => {
                "Kombiniert binaurale Phasenverschiebung mit sanften isochronen Pulsen fuer maximale Tiefenwirkung."
            }
        }
    }

    pub fn requires_headphones(self) -> bool {
        matches!(
            self,
            EntrainmentMode::Binaural | EntrainmentMode::Bilateral | EntrainmentMode::Hybrid
        )
    }

    pub fn from_name(s: &str) -> Self {
        match s {
            "Isochron" | "Isochronic" => EntrainmentMode::Isochronic,
            "Monaural" => EntrainmentMode::Monaural,
            "Bilateral" => EntrainmentMode::Bilateral,
            "Kombiniert" | "Hybrid" => EntrainmentMode::Hybrid,
            _ => EntrainmentMode::Binaural,
        }
    }
}

// ---------------------------------------------------------------------------
// Trägerwellen
// ---------------------------------------------------------------------------

#[derive(Clone, Copy, PartialEq, Eq, Serialize, Deserialize, Debug)]
pub enum CarrierWaveform {
    Sine,
    WarmSine,
    Triangle,
    SingingBowl,
}

impl CarrierWaveform {
    pub const ALL: [CarrierWaveform; 4] = [
        CarrierWaveform::Sine,
        CarrierWaveform::WarmSine,
        CarrierWaveform::Triangle,
        CarrierWaveform::SingingBowl,
    ];

    pub fn name(self) -> &'static str {
        match self {
            CarrierWaveform::Sine => "Reiner Sinus",
            CarrierWaveform::WarmSine => "Warm-Sinus",
            CarrierWaveform::Triangle => "Weiches Dreieck",
            CarrierWaveform::SingingBowl => "Klangschale",
        }
    }

    pub fn description(self) -> &'static str {
        match self {
            CarrierWaveform::Sine => "Kristallklar ohne Obertoene",
            CarrierWaveform::WarmSine => "Sanfte analoge Oberton-Waerme",
            CarrierWaveform::Triangle => "Sanfte ungerade Harmonische",
            CarrierWaveform::SingingBowl => "Tibetische Oberton-Teiltonen",
        }
    }
}

// ---------------------------------------------------------------------------
// Oszilloskop-Modi
// ---------------------------------------------------------------------------

#[derive(Clone, Copy, PartialEq, Eq, Serialize, Deserialize, Debug)]
pub enum ScopeMode {
    Superposition,
    DualStereo,
    Lissajous,
    Spectrum,
}

impl ScopeMode {
    pub const ALL: [ScopeMode; 4] = [
        ScopeMode::Superposition,
        ScopeMode::DualStereo,
        ScopeMode::Lissajous,
        ScopeMode::Spectrum,
    ];
    pub fn name(self) -> &'static str {
        match self {
            ScopeMode::Superposition => "Frequenz-Ueberlagerung",
            ScopeMode::DualStereo => "Dual L/R Audio",
            ScopeMode::Lissajous => "Lissajous X-Y",
            ScopeMode::Spectrum => "Spektrum & Aura",
        }
    }
}

// ---------------------------------------------------------------------------
// Programme
// ---------------------------------------------------------------------------

#[derive(Clone, Copy, PartialEq, Eq, Serialize, Deserialize, Debug)]
pub enum ProgramCategory {
    Executive,
    Cognition,
    Energy,
    Meditation,
    Sleep,
    Mood,
}

impl ProgramCategory {
    pub const ALL: [ProgramCategory; 6] = [
        ProgramCategory::Executive,
        ProgramCategory::Cognition,
        ProgramCategory::Energy,
        ProgramCategory::Meditation,
        ProgramCategory::Sleep,
        ProgramCategory::Mood,
    ];

    pub fn label(self) -> &'static str {
        match self {
            ProgramCategory::Executive => "Geschaeftsleute & Executive Focus",
            ProgramCategory::Cognition => "Intelligenz, Lernen & Kognition",
            ProgramCategory::Energy => "Anregend, Energie & Tatkraft",
            ProgramCategory::Meditation => "Meditation & Bewusstsein",
            ProgramCategory::Sleep => "Schlaf & Tiefenregeneration",
            ProgramCategory::Mood => "Stimmung & Balance",
        }
    }

    pub fn short(self) -> &'static str {
        match self {
            ProgramCategory::Executive => "Executive",
            ProgramCategory::Cognition => "Kognition",
            ProgramCategory::Energy => "Energie",
            ProgramCategory::Meditation => "Meditation",
            ProgramCategory::Sleep => "Schlaf",
            ProgramCategory::Mood => "Balance",
        }
    }

    pub fn accent(self) -> Color32 {
        match self {
            ProgramCategory::Executive => Color32::from_rgb(0xFF, 0xB8, 0x4D),
            ProgramCategory::Cognition => Color32::from_rgb(0xFF, 0x5E, 0x99),
            ProgramCategory::Energy => Color32::from_rgb(0xFF, 0x8C, 0x42),
            ProgramCategory::Meditation => Color32::from_rgb(0x1E, 0xE3, 0xCF),
            ProgramCategory::Sleep => Color32::from_rgb(0x5E, 0x8B, 0xFF),
            ProgramCategory::Mood => Color32::from_rgb(0x3E, 0xF0, 0x8B),
        }
    }
}

#[derive(Clone, Serialize, Deserialize, Debug, PartialEq)]
pub struct FrequencyStage {
    pub label: String,
    pub minutes: u32,
    pub start_hz: f32,
    pub end_hz: f32,
    pub carrier_hz: f32,
    pub duty: f32,
    pub gamma_overlay: bool,
}

impl FrequencyStage {
    pub fn new(
        label: &str,
        minutes: u32,
        start_hz: f32,
        end_hz: f32,
        carrier_hz: f32,
        duty: f32,
    ) -> Self {
        Self {
            label: label.to_string(),
            minutes,
            start_hz,
            end_hz,
            carrier_hz,
            duty,
            gamma_overlay: false,
        }
    }

    pub fn with_gamma(mut self) -> Self {
        self.gamma_overlay = true;
        self
    }

    pub fn is_ramp(&self) -> bool {
        (self.start_hz - self.end_hz).abs() >= 0.05
    }

    pub fn formatted(&self) -> String {
        if self.is_ramp() {
            format!("{:.1} \u{2192} {:.1} Hz", self.start_hz, self.end_hz)
        } else {
            format!("{:.2} Hz", self.start_hz)
        }
    }
}

#[derive(Clone, Serialize, Deserialize, Debug, PartialEq)]
pub struct BrainwavePreset {
    pub id: String,
    pub name: String,
    pub category: ProgramCategory,
    pub description: String,
    pub mode: EntrainmentMode,
    pub stages: Vec<FrequencyStage>,
    pub ambient: AmbientScene,
}

impl BrainwavePreset {
    pub fn total_minutes(&self) -> u32 {
        self.stages.iter().map(|s| s.minutes).sum::<u32>().max(1)
    }

    pub fn frequency_summary(&self) -> String {
        match (self.stages.first(), self.stages.last()) {
            (Some(a), Some(b)) => {
                if self.stages.len() >= 2 && (a.start_hz - b.end_hz).abs() >= 0.5 {
                    format!("{:.1} \u{2192} {:.1} Hz", a.start_hz, b.end_hz)
                } else if self.stages.len() == 1 {
                    a.formatted()
                } else {
                    let mn = self
                        .stages
                        .iter()
                        .map(|s| s.start_hz.min(s.end_hz))
                        .fold(f32::MAX, f32::min);
                    let mx = self
                        .stages
                        .iter()
                        .map(|s| s.start_hz.max(s.end_hz))
                        .fold(f32::MIN, f32::max);
                    format!("{:.1}-{:.1} Hz", mn, mx)
                }
            }
            _ => "-".to_string(),
        }
    }
}

// ---------------------------------------------------------------------------
// Ambient
// ---------------------------------------------------------------------------

#[derive(Clone, Copy, PartialEq, Eq, Serialize, Deserialize, Debug)]
pub enum AmbientScene {
    None,
    Ocean,
    Rain,
    Wind,
    Fire,
    PinkNoise,
    BrownNoise,
    CelestialPad,
    AetherHarp,
    TempleBowls,
    HarmonicDrone,
}

impl AmbientScene {
    pub const NATURE: [AmbientScene; 6] = [
        AmbientScene::Ocean,
        AmbientScene::Rain,
        AmbientScene::Wind,
        AmbientScene::Fire,
        AmbientScene::PinkNoise,
        AmbientScene::BrownNoise,
    ];
    pub const MUSIC: [AmbientScene; 4] = [
        AmbientScene::CelestialPad,
        AmbientScene::AetherHarp,
        AmbientScene::TempleBowls,
        AmbientScene::HarmonicDrone,
    ];

    pub fn label(self) -> &'static str {
        match self {
            AmbientScene::None => "Kein Ambient (Pur)",
            AmbientScene::Ocean => "Ozeanbrandung",
            AmbientScene::Rain => "Sommernacht-Regen",
            AmbientScene::Wind => "Bergwind & Wald",
            AmbientScene::Fire => "Knisterndes Lagerfeuer",
            AmbientScene::PinkNoise => "Rosa Rauschen",
            AmbientScene::BrownNoise => "Dunkles Braunrauschen",
            AmbientScene::CelestialPad => "Sphaerenklang (Ambient-Pad)",
            AmbientScene::AetherHarp => "Aether-Harfe",
            AmbientScene::TempleBowls => "Tempel-Klangschalen",
            AmbientScene::HarmonicDrone => "Generativer Tiefen-Drone",
        }
    }

    pub fn all() -> Vec<AmbientScene> {
        let mut v = vec![AmbientScene::None];
        v.extend_from_slice(&Self::NATURE);
        v.extend_from_slice(&Self::MUSIC);
        v
    }

    pub fn from_name(s: &str) -> Self {
        let mut all = AmbientScene::all();
        all.push(AmbientScene::None);
        for a in all {
            if a.label() == s {
                return a;
            }
        }
        AmbientScene::None
    }

    pub fn layers(self) -> AmbientLayers {
        let mut l = AmbientLayers::silent();
        match self {
            AmbientScene::None => {}
            AmbientScene::Ocean => {
                l.ocean = 0.62;
                l.pad = 0.25;
                l.bowls = 0.10;
            }
            AmbientScene::Rain => {
                l.rain = 0.65;
                l.brown = 0.18;
                l.pad = 0.15;
            }
            AmbientScene::Wind => {
                l.wind = 0.58;
                l.bowls = 0.22;
                l.pad = 0.18;
            }
            AmbientScene::Fire => {
                l.fire = 0.64;
                l.drone = 0.26;
            }
            AmbientScene::PinkNoise => {
                l.pink = 0.52;
                l.pad = 0.22;
            }
            AmbientScene::BrownNoise => {
                l.brown = 0.68;
                l.drone = 0.18;
            }
            AmbientScene::CelestialPad => {
                l.pad = 0.65;
                l.harp = 0.22;
                l.ocean = 0.12;
            }
            AmbientScene::AetherHarp => {
                l.harp = 0.58;
                l.pad = 0.32;
                l.bowls = 0.12;
            }
            AmbientScene::TempleBowls => {
                l.bowls = 0.62;
                l.drone = 0.32;
                l.wind = 0.18;
            }
            AmbientScene::HarmonicDrone => {
                l.drone = 0.62;
                l.pad = 0.28;
                l.brown = 0.16;
            }
        }
        l
    }
}

#[derive(Clone, Copy, Serialize, Deserialize, Debug, PartialEq)]
pub struct AmbientLayers {
    pub ocean: f32,
    pub rain: f32,
    pub wind: f32,
    pub fire: f32,
    pub pink: f32,
    pub brown: f32,
    pub pad: f32,
    pub harp: f32,
    pub bowls: f32,
    pub drone: f32,
}

impl Default for AmbientLayers {
    fn default() -> Self {
        Self {
            ocean: 0.25,
            rain: 0.0,
            wind: 0.0,
            fire: 0.0,
            pink: 0.0,
            brown: 0.0,
            pad: 0.35,
            harp: 0.0,
            bowls: 0.15,
            drone: 0.0,
        }
    }
}

impl AmbientLayers {
    pub fn silent() -> Self {
        Self {
            ocean: 0.0,
            rain: 0.0,
            wind: 0.0,
            fire: 0.0,
            pink: 0.0,
            brown: 0.0,
            pad: 0.0,
            harp: 0.0,
            bowls: 0.0,
            drone: 0.0,
        }
    }
    pub fn has_sound(&self) -> bool {
        let v = [
            self.ocean, self.rain, self.wind, self.fire, self.pink, self.brown, self.pad,
            self.harp, self.bowls, self.drone,
        ];
        v.iter().any(|x| *x > 0.005)
    }
}

// ---------------------------------------------------------------------------
// Mixer & Timer
// ---------------------------------------------------------------------------

#[derive(Clone, Copy, Serialize, Deserialize, Debug, PartialEq)]
pub struct MixerState {
    pub tone_volume: f32,
    pub ambient_volume: f32,
    /// -1.0 = 100 % Generator, 0.0 = 50/50, +1.0 = 100 % Ambient
    pub crossfader: f32,
    pub master_volume: f32,
    pub balance: f32,
    pub tone_muted: bool,
    pub ambient_muted: bool,
}

impl Default for MixerState {
    fn default() -> Self {
        Self {
            tone_volume: 0.72,
            ambient_volume: 0.68,
            crossfader: 0.0,
            master_volume: 0.85,
            balance: 0.0,
            tone_muted: false,
            ambient_muted: false,
        }
    }
}

#[derive(Clone, Copy, Serialize, Deserialize, Debug, PartialEq)]
pub struct TimerConfig {
    pub duration_minutes: u32,
    pub infinite: bool,
    pub fade_in_seconds: u32,
    pub fade_out_seconds: u32,
    pub end_bell: bool,
    pub ramp_enabled: bool,
    pub ramp_target_hz: f32,
}

impl Default for TimerConfig {
    fn default() -> Self {
        Self {
            duration_minutes: 30,
            infinite: false,
            fade_in_seconds: 5,
            fade_out_seconds: 10,
            end_bell: true,
            ramp_enabled: false,
            ramp_target_hz: 4.5,
        }
    }
}

// ---------------------------------------------------------------------------
// Einzel-Frequenz-Presets (LunarSight)
// ---------------------------------------------------------------------------

#[derive(Clone, Serialize, Deserialize, Debug, PartialEq)]
pub struct FrequencyPreset {
    pub name: String,
    pub beat_hz: f32,
    pub carrier_hz: f32,
    pub mode: EntrainmentMode,
    pub description: String,
    pub group: String,
}

impl FrequencyPreset {
    pub fn new(name: &str, beat_hz: f32, carrier_hz: f32, mode: EntrainmentMode, group: &str, description: &str) -> Self {
        Self {
            name: name.to_string(),
            beat_hz,
            carrier_hz,
            mode,
            description: description.to_string(),
            group: group.to_string(),
        }
    }
    pub fn band(&self) -> BrainwaveBand {
        BrainwaveBand::from_beat(self.beat_hz)
    }
}

// ---------------------------------------------------------------------------
// Persistenter App-Zustand
// ---------------------------------------------------------------------------

#[derive(Clone, Serialize, Deserialize, Debug)]
#[serde(default)]
pub struct Settings {
    pub beat_hz: f32,
    pub carrier_hz: f32,
    pub mode: EntrainmentMode,
    pub waveform: CarrierWaveform,
    pub scope_mode: ScopeMode,
    pub duty: f32,
    pub ambient: AmbientLayers,
    pub mixer: MixerState,
    pub timer: TimerConfig,
    pub crossfade_seconds: f32,
    pub active_preset: Option<String>,
    pub favorites: Vec<String>,
    /// Zuletzt aktiver Bereich (0 = Studio, 1 = Mixer, 2 = Presets, 3 = Editor, 4 = Timer)
    pub last_tab: u8,
}

impl Default for Settings {
    fn default() -> Self {
        Self {
            beat_hz: 10.0,
            carrier_hz: 256.0,
            mode: EntrainmentMode::Binaural,
            waveform: CarrierWaveform::Sine,
            scope_mode: ScopeMode::Superposition,
            duty: 0.5,
            ambient: AmbientLayers::default(),
            mixer: MixerState::default(),
            timer: TimerConfig::default(),
            crossfade_seconds: 0.0,
            active_preset: None,
            favorites: Vec::new(),
            last_tab: 0,
        }
    }
}

/// Verstaerkung (linear 0..1) in Dezibel umrechnen.
/// Untergrenze -60 dB entspricht Stille.
pub fn gain_to_db(gain: f32) -> f32 {
    if gain <= 0.0005 {
        -60.0
    } else {
        (20.0 * gain.log10()).clamp(-60.0, 12.0)
    }
}

/// Dezibel zurueck in lineare Verstaerkung.
pub fn db_to_gain(db: f32) -> f32 {
    if db <= -59.5 {
        0.0
    } else {
        10f32.powf(db / 20.0)
    }
}
