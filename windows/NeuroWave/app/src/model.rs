//! Datenmodelle für NeuroWave Studio (Windows-Port der Android-App).

use egui::Color32;
use serde::{Deserialize, Serialize};

use crate::i18n::Lang;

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

    pub fn range(self, lang: Lang) -> &'static str {
        match lang {
            Lang::De => match self {
                BrainwaveBand::Epsilon => "0,1 - 0,5 Hz",
                BrainwaveBand::Delta => "0,5 - 4,0 Hz",
                BrainwaveBand::Theta => "4,0 - 8,0 Hz",
                BrainwaveBand::Alpha => "8,0 - 13,0 Hz",
                BrainwaveBand::Beta => "13,0 - 30,0 Hz",
                BrainwaveBand::Gamma => "30,0 - 100 Hz",
            },
            Lang::En => match self {
                BrainwaveBand::Epsilon => "0.1 - 0.5 Hz",
                BrainwaveBand::Delta => "0.5 - 4.0 Hz",
                BrainwaveBand::Theta => "4.0 - 8.0 Hz",
                BrainwaveBand::Alpha => "8.0 - 13.0 Hz",
                BrainwaveBand::Beta => "13.0 - 30.0 Hz",
                BrainwaveBand::Gamma => "30.0 - 100 Hz",
            },
        }
    }

    pub fn effect(self, lang: Lang) -> &'static str {
        match lang {
            Lang::De => match self {
                BrainwaveBand::Epsilon => "Tiefe Stille, ekstatische Meditation & Bewusstseinsweite",
                BrainwaveBand::Delta => "Tiefschlaf, koerperliche Regeneration & Tiefenentspannung",
                BrainwaveBand::Theta => "Tiefe Meditation, Intuition, Kreativitaet & Traumzustand",
                BrainwaveBand::Alpha => "Wache Entspannung, Stressabbau, Flow & Lernbereitschaft",
                BrainwaveBand::Beta => "Analytischer Fokus, Wachheit, Konzentration & Energie",
                BrainwaveBand::Gamma => "Hoechstleistung, kognitive Synthese & neuronale Kohaerenz",
            },
            Lang::En => match self {
                BrainwaveBand::Epsilon => "Deep stillness, ecstatic meditation & expansive awareness",
                BrainwaveBand::Delta => "Deep sleep, physical recovery & profound relaxation",
                BrainwaveBand::Theta => "Deep meditation, intuition, creativity & dream states",
                BrainwaveBand::Alpha => "Relaxed alertness, stress relief, flow & readiness to learn",
                BrainwaveBand::Beta => "Analytical focus, alertness, concentration & energy",
                BrainwaveBand::Gamma => "Peak performance, cognitive binding & neural coherence",
            },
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

    pub fn name(self, lang: Lang) -> &'static str {
        match lang {
            Lang::De => match self {
                EntrainmentMode::Binaural => "Binaurale Beats",
                EntrainmentMode::Isochronic => "Isochrone Toene",
                EntrainmentMode::Monaural => "Monaurale Beats",
                EntrainmentMode::Bilateral => "Bilateral 3D-Pan",
                EntrainmentMode::Hybrid => "Kombiniert (Binaural + Isochron)",
            },
            Lang::En => match self {
                EntrainmentMode::Binaural => "Binaural beats",
                EntrainmentMode::Isochronic => "Isochronic tones",
                EntrainmentMode::Monaural => "Monaural beats",
                EntrainmentMode::Bilateral => "Bilateral 3D pan",
                EntrainmentMode::Hybrid => "Hybrid (binaural + isochronic)",
            },
        }
    }

    pub fn short(self, lang: Lang) -> &'static str {
        match lang {
            Lang::De => match self {
                EntrainmentMode::Binaural => "Binaural",
                EntrainmentMode::Isochronic => "Isochron",
                EntrainmentMode::Monaural => "Monaural",
                EntrainmentMode::Bilateral => "Bilateral",
                EntrainmentMode::Hybrid => "Kombiniert",
            },
            Lang::En => match self {
                EntrainmentMode::Binaural => "Binaural",
                EntrainmentMode::Isochronic => "Isochronic",
                EntrainmentMode::Monaural => "Monaural",
                EntrainmentMode::Bilateral => "Bilateral",
                EntrainmentMode::Hybrid => "Hybrid",
            },
        }
    }

    pub fn description(self, lang: Lang) -> &'static str {
        match lang {
            Lang::De => match self {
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
            },
            Lang::En => match self {
                EntrainmentMode::Binaural => {
                    "Two slightly detuned frequencies (L & R) create a gentle mental beat inside the brain."
                }
                EntrainmentMode::Isochronic => {
                    "Precise rhythmic amplitude pulses at the target frequency - effective even without headphones."
                }
                EntrainmentMode::Monaural => {
                    "Both sine waves are physically mixed on both channels for a clearly audible beat."
                }
                EntrainmentMode::Bilateral => {
                    "Gentle spatial left-right movement at the brainwave frequency for deep balance."
                }
                EntrainmentMode::Hybrid => {
                    "Combines binaural phase offset with gentle isochronic pulses for maximum depth."
                }
            },
        }
    }

    pub fn requires_headphones(self) -> bool {
        matches!(
            self,
            EntrainmentMode::Binaural | EntrainmentMode::Bilateral | EntrainmentMode::Hybrid
        )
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

    pub fn name(self, lang: Lang) -> &'static str {
        match lang {
            Lang::De => match self {
                CarrierWaveform::Sine => "Reiner Sinus",
                CarrierWaveform::WarmSine => "Warm-Sinus",
                CarrierWaveform::Triangle => "Weiches Dreieck",
                CarrierWaveform::SingingBowl => "Klangschale",
            },
            Lang::En => match self {
                CarrierWaveform::Sine => "Pure sine",
                CarrierWaveform::WarmSine => "Warm sine",
                CarrierWaveform::Triangle => "Soft triangle",
                CarrierWaveform::SingingBowl => "Singing bowl",
            },
        }
    }

    pub fn description(self, lang: Lang) -> &'static str {
        match lang {
            Lang::De => match self {
                CarrierWaveform::Sine => "Kristallklar ohne Obertoene",
                CarrierWaveform::WarmSine => "Sanfte analoge Oberton-Waerme",
                CarrierWaveform::Triangle => "Sanfte ungerade Harmonische",
                CarrierWaveform::SingingBowl => "Tibetische Oberton-Teiltonen",
            },
            Lang::En => match self {
                CarrierWaveform::Sine => "Crystal clear, no overtones",
                CarrierWaveform::WarmSine => "Gentle analogue overtone warmth",
                CarrierWaveform::Triangle => "Soft odd harmonics",
                CarrierWaveform::SingingBowl => "Tibetan inharmonic partials",
            },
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
    /// Hüllkurve über rund eine Sekunde — macht Beat und isochrone Pulse sichtbar
    Envelope,
}

impl ScopeMode {
    pub const ALL: [ScopeMode; 5] = [
        ScopeMode::Superposition,
        ScopeMode::Envelope,
        ScopeMode::DualStereo,
        ScopeMode::Lissajous,
        ScopeMode::Spectrum,
    ];
    pub fn name(self, lang: Lang) -> &'static str {
        match lang {
            Lang::De => match self {
                ScopeMode::Superposition => "Frequenz-Ueberlagerung",
                ScopeMode::DualStereo => "Dual L/R Audio",
                ScopeMode::Lissajous => "Lissajous X-Y",
                ScopeMode::Spectrum => "Spektrum & Aura",
                ScopeMode::Envelope => "Hüllkurve 1 s",
            },
            Lang::En => match self {
                ScopeMode::Superposition => "Superposition",
                ScopeMode::DualStereo => "Dual L/R audio",
                ScopeMode::Lissajous => "Lissajous X-Y",
                ScopeMode::Spectrum => "Spectrum & aura",
                ScopeMode::Envelope => "Envelope 1 s",
            },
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
    /// Gesundheit & Regeneration (Vol. 7 — Vitalität & Balance).
    Health,
    /// Digital Detox & Reiz-Pause (Vol. 8 — Abstand von Bildschirm- & Alltagshektik).
    DigitalDetox,
    // --- Expansion Packs (Vol. 2 + Executive/Leadership/Sovereign) ---
    Leadership,
    Sovereign,
    Focus,
    Learning,
    Depth,
    Creativity,
    Equilibrium,
    /// Flow & mühelose Spitzenleistung (Vol. 4).
    Flow,
    /// Göttlich & Alleinherrscher (Vol. 6 — Imperial Gold).
    Goettlich,
    /// Neuro-Lab & Frontier (Vol. 10 — Fortschrittlichste Neuroakustik).
    Frontier,
    /// Chakren & Kundalini (Vol. 12 — 7 Haupt-Chakren, Nadis & Energie-Balance).
    Chakra,
    /// Bewusstseins-Alchemie & rein akustische Emulation (Vol. 16).
    AlteredStates,
    /// Psychotherapie & Innere Arbeit — begleitende akustische Unterstützung (Vol. 16).
    Therapy,
}

impl ProgramCategory {
    pub const ALL: [ProgramCategory; 21] = [
        ProgramCategory::Executive,
        ProgramCategory::Cognition,
        ProgramCategory::Energy,
        ProgramCategory::Meditation,
        ProgramCategory::Sleep,
        ProgramCategory::Mood,
        ProgramCategory::Health,
        ProgramCategory::DigitalDetox,
        ProgramCategory::Leadership,
        ProgramCategory::Sovereign,
        ProgramCategory::Focus,
        ProgramCategory::Learning,
        ProgramCategory::Depth,
        ProgramCategory::Creativity,
        ProgramCategory::Equilibrium,
        ProgramCategory::Flow,
        ProgramCategory::Goettlich,
        ProgramCategory::Frontier,
        ProgramCategory::Chakra,
        ProgramCategory::AlteredStates,
        ProgramCategory::Therapy,
    ];

    pub fn short(self, lang: Lang) -> &'static str {
        match lang {
            Lang::De => match self {
                ProgramCategory::Executive => "Executive",
                ProgramCategory::Cognition => "Kognition",
                ProgramCategory::Energy => "Energie",
                ProgramCategory::Meditation => "Meditation",
                ProgramCategory::Sleep => "Schlaf",
                ProgramCategory::Mood => "Balance",
                ProgramCategory::Health => "Gesundheit",
                ProgramCategory::DigitalDetox => "Digital Detox",
                ProgramCategory::Leadership => "Leadership",
                ProgramCategory::Sovereign => "Souverän",
                ProgramCategory::Focus => "Fokus",
                ProgramCategory::Learning => "Lernen",
                ProgramCategory::Depth => "Tiefe",
                ProgramCategory::Creativity => "Kreativität",
                ProgramCategory::Equilibrium => "Ausgleich",
                ProgramCategory::Flow => "Flow",
                ProgramCategory::Goettlich => "Göttlich",
                ProgramCategory::Frontier => "Frontier",
                ProgramCategory::Chakra => "Chakren",
                ProgramCategory::AlteredStates => "Alchemie",
                ProgramCategory::Therapy => "Therapie",
            },
            Lang::En => match self {
                ProgramCategory::Executive => "Executive",
                ProgramCategory::Cognition => "Cognition",
                ProgramCategory::Energy => "Energy",
                ProgramCategory::Meditation => "Meditation",
                ProgramCategory::Sleep => "Sleep",
                ProgramCategory::Mood => "Balance",
                ProgramCategory::Health => "Health",
                ProgramCategory::DigitalDetox => "Digital Detox",
                ProgramCategory::Leadership => "Leadership",
                ProgramCategory::Sovereign => "Sovereign",
                ProgramCategory::Focus => "Focus",
                ProgramCategory::Learning => "Learning",
                ProgramCategory::Depth => "Depth",
                ProgramCategory::Creativity => "Creativity",
                ProgramCategory::Equilibrium => "Equilibrium",
                ProgramCategory::Flow => "Flow",
                ProgramCategory::Goettlich => "Divine",
                ProgramCategory::Frontier => "Frontier",
                ProgramCategory::Chakra => "Chakras",
                ProgramCategory::AlteredStates => "Altered",
                ProgramCategory::Therapy => "Therapy",
            },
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
            ProgramCategory::Health => Color32::from_rgb(0x22, 0xD3, 0xA6),
            ProgramCategory::DigitalDetox => Color32::from_rgb(0x38, 0xBD, 0xF8),
            ProgramCategory::Leadership => Color32::from_rgb(0x3E, 0xF0, 0x8B),
            ProgramCategory::Sovereign => Color32::from_rgb(0xA9, 0x70, 0xFF),
            ProgramCategory::Focus => Color32::from_rgb(0xFF, 0x5E, 0x99),
            ProgramCategory::Learning => Color32::from_rgb(0x5E, 0x8B, 0xFF),
            ProgramCategory::Depth => Color32::from_rgb(0x1E, 0xE3, 0xCF),
            ProgramCategory::Creativity => Color32::from_rgb(0xFF, 0x8C, 0x42),
            ProgramCategory::Equilibrium => Color32::from_rgb(0x3E, 0xF0, 0x8B),
            ProgramCategory::Flow => Color32::from_rgb(0x2E, 0xD4, 0x7A),
            ProgramCategory::Goettlich => Color32::from_rgb(0xF5, 0xC9, 0x7B),
            ProgramCategory::Frontier => Color32::from_rgb(0x00, 0xE5, 0xFF),
            ProgramCategory::Chakra => Color32::from_rgb(0xE0, 0x56, 0xFD),
            ProgramCategory::AlteredStates => Color32::from_rgb(0xC0, 0x84, 0xFC),
            ProgramCategory::Therapy => Color32::from_rgb(0x2D, 0xD4, 0xBF),
        }
    }
}

#[derive(Clone, Serialize, Deserialize, Debug, PartialEq)]
pub struct FrequencyStage {
    pub label: String,
    #[serde(default)]
    pub label_en: String,
    pub minutes: u32,
    pub start_hz: f32,
    pub end_hz: f32,
    pub carrier_hz: f32,
    pub duty: f32,
    pub gamma_overlay: bool,
    /// Rampenkurve dieser Phase. Additiv fuer Vol. 3 ergaenzt; bestehende
    /// Presets ohne dieses Feld fallen auf `Linear` zurueck.
    #[serde(default)]
    pub ramp_curve: RampCurve,
}

/// Kurve, mit der eine Phase von Start- zu Endfrequenz gleitet.
/// Wortgleich zu `RampCurveV2` in Kotlin.
#[derive(Clone, Copy, PartialEq, Eq, Debug, Default, serde::Serialize, serde::Deserialize)]
pub enum RampCurve {
    #[default]
    Linear,
    SmoothStep,
    Exponential,
}

impl RampCurve {
    /// Bildet die normierte Zeit `t` (0..1) auf den Kurvenwert (0..1) ab.
    pub fn shape(self, t: f32) -> f32 {
        let x = t.clamp(0.0, 1.0);
        match self {
            RampCurve::Linear => x,
            RampCurve::SmoothStep => x * x * (3.0 - 2.0 * x),
            RampCurve::Exponential => {
                ((2.718_281_7f32).powf(x) - 1.0) / (2.718_281_7 - 1.0)
            }
        }
    }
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
            label_en: label.to_string(),
            minutes,
            start_hz,
            end_hz,
            carrier_hz,
            duty,
            gamma_overlay: false,
            ramp_curve: RampCurve::Linear,
        }
    }

    /// Englische Bezeichnung setzen (Builder).
    pub fn en(mut self, label_en: &str) -> Self {
        self.label_en = label_en.to_string();
        self
    }

    pub fn label(&self, lang: Lang) -> &str {
        match lang {
            Lang::De => &self.label,
            Lang::En => {
                if self.label_en.is_empty() {
                    &self.label
                } else {
                    &self.label_en
                }
            }
        }
    }

    pub fn with_gamma(mut self) -> Self {
        self.gamma_overlay = true;
        self
    }

    /// Setzt die Rampenkurve dieser Phase (Vol. 3).
    pub fn curve(mut self, c: RampCurve) -> Self {
        self.ramp_curve = c;
        self
    }

    pub fn is_ramp(&self) -> bool {
        (self.start_hz - self.end_hz).abs() >= 0.05
    }

    /// Frequenzangabe mit länderspezifischem Dezimaltrenner.
    pub fn formatted(&self, lang: Lang) -> String {
        let dec = |v: f32, p: usize| -> String {
            let s = format!("{:.*}", p, v);
            if lang == Lang::De {
                s.replace('.', ",")
            } else {
                s
            }
        };
        if self.is_ramp() {
            format!(
                "{} \u{2192} {} Hz",
                dec(self.start_hz, 1),
                dec(self.end_hz, 1)
            )
        } else {
            format!("{} Hz", dec(self.start_hz, 2))
        }
    }
}

#[derive(Clone, Serialize, Deserialize, Debug, PartialEq)]
pub struct BrainwavePreset {
    pub id: String,
    pub name: String,
    #[serde(default)]
    pub name_en: String,
    pub category: ProgramCategory,
    pub description: String,
    #[serde(default)]
    pub description_en: String,
    pub mode: EntrainmentMode,
    pub stages: Vec<FrequencyStage>,
    pub ambient: AmbientScene,
    /// Vol.-5-Standard-Sphäre (0 = keine, 1..=23 = ALL[i-1]).
    /// Wird beim Laden des Presets gesetzt, im Picker aber jederzeit
    /// manuell überschreibbar.
    #[serde(default)]
    pub sphere_v5: u8,
    /// Vol.-6-Göttliche-Sphäre (0 = keine, 1..=36 = DivineSphereV6::ALL[i-1]).
    #[serde(default)]
    pub sphere_v6: u8,
}

impl BrainwavePreset {
    pub fn name(&self, lang: Lang) -> &str {
        match lang {
            Lang::De => &self.name,
            Lang::En => {
                if self.name_en.is_empty() {
                    &self.name
                } else {
                    &self.name_en
                }
            }
        }
    }

    pub fn description(&self, lang: Lang) -> &str {
        match lang {
            Lang::De => &self.description,
            Lang::En => {
                if self.description_en.is_empty() {
                    &self.description
                } else {
                    &self.description_en
                }
            }
        }
    }

    pub fn total_minutes(&self) -> u32 {
        self.stages.iter().map(|s| s.minutes.max(1)).sum::<u32>().max(1)
    }

    pub fn frequency_summary(&self, lang: Lang) -> String {
        let dec = |v: f32, p: usize| -> String {
            let s = format!("{:.*}", p, v);
            if lang == Lang::De {
                s.replace('.', ",")
            } else {
                s
            }
        };
        match (self.stages.first(), self.stages.last()) {
            (Some(a), Some(b)) => {
                if self.stages.len() >= 2 && (a.start_hz - b.end_hz).abs() >= 0.5 {
                    format!("{} \u{2192} {} Hz", dec(a.start_hz, 1), dec(b.end_hz, 1))
                } else if self.stages.len() == 1 {
                    a.formatted(lang)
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
                    format!("{}-{} Hz", dec(mn, 1), dec(mx, 1))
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
    // ---- Zusaetzliche Drone-Klangwelten ----
    SpaceDrone,
    Monochord,
    CathedralOrgan,
    DeepGong,
    Choir,
    Crystal,
    /// Blade Runner / Cyberpunk
    Cyberpunk,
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
    /// Sieben zusätzliche, durchgehende Drone-Klangwelten.
    pub const DRONES: [AmbientScene; 7] = [
        AmbientScene::SpaceDrone,
        AmbientScene::Monochord,
        AmbientScene::CathedralOrgan,
        AmbientScene::DeepGong,
        AmbientScene::Choir,
        AmbientScene::Crystal,
        AmbientScene::Cyberpunk,
    ];

    pub fn label(self, lang: Lang) -> &'static str {
        match lang {
            Lang::De => match self {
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
                AmbientScene::SpaceDrone => "Weltraum-Drohne",
                AmbientScene::Monochord => "Tibetisches Monochord",
                AmbientScene::CathedralOrgan => "Kathedralen-Orgel",
                AmbientScene::DeepGong => "Tiefer Gong",
                AmbientScene::Choir => "Chor-Drone",
                AmbientScene::Crystal => "Kristall-Klang",
                AmbientScene::Cyberpunk => "Blade-Runner-Fläche",
            },
            Lang::En => match self {
                AmbientScene::None => "No ambience (pure)",
                AmbientScene::Ocean => "Ocean surf",
                AmbientScene::Rain => "Summer night rain",
                AmbientScene::Wind => "Mountain wind & forest",
                AmbientScene::Fire => "Crackling campfire",
                AmbientScene::PinkNoise => "Pink noise",
                AmbientScene::BrownNoise => "Dark brown noise",
                AmbientScene::CelestialPad => "Celestial pad",
                AmbientScene::AetherHarp => "Aether harp",
                AmbientScene::TempleBowls => "Temple singing bowls",
                AmbientScene::HarmonicDrone => "Generative deep drone",
                AmbientScene::SpaceDrone => "Deep space drone",
                AmbientScene::Monochord => "Tibetan monochord",
                AmbientScene::CathedralOrgan => "Cathedral organ",
                AmbientScene::DeepGong => "Deep gong",
                AmbientScene::Choir => "Choir drone",
                AmbientScene::Crystal => "Crystal shimmer",
                AmbientScene::Cyberpunk => "Blade Runner pad",
            },
        }
    }

    pub fn all() -> Vec<AmbientScene> {
        let mut v = vec![AmbientScene::None];
        v.extend_from_slice(&Self::NATURE);
        v.extend_from_slice(&Self::MUSIC);
        v.extend_from_slice(&Self::DRONES);
        v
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
            // ---- Zusaetzliche Drone-Klangwelten ----
            AmbientScene::SpaceDrone => {
                l.space = 0.72;
                l.drone = 0.30;
                l.crystal = 0.10;
            }
            AmbientScene::Monochord => {
                l.monochord = 0.68;
                l.drone = 0.24;
                l.gong = 0.14;
            }
            AmbientScene::CathedralOrgan => {
                l.organ = 0.66;
                l.choir = 0.24;
                l.crystal = 0.12;
            }
            AmbientScene::DeepGong => {
                l.gong = 0.64;
                l.drone = 0.28;
                l.space = 0.22;
            }
            AmbientScene::Choir => {
                l.choir = 0.64;
                l.pad = 0.30;
                l.crystal = 0.16;
            }
            AmbientScene::Crystal => {
                l.crystal = 0.58;
                l.choir = 0.26;
                l.pad = 0.24;
            }
            AmbientScene::Cyberpunk => {
                l.cyberpunk = 0.80;
                l.rain = 0.20;
                l.drone = 0.22;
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
    // ---- Zusaetzliche Drone-Klangwelten ----
    /// Tiefe Weltraum-Drohne (Subbass + langsamer Rausch-Sweep)
    pub space: f32,
    /// Tibetisches Monochord (gestrichene Saite)
    pub monochord: f32,
    /// Kathedralen-Orgel (additive Register mit Tremolo)
    pub organ: f32,
    /// Tiefer Gong (inharmonischer Langnachhall)
    pub gong: f32,
    /// Chor-Drone (vokalartige Formanten)
    pub choir: f32,
    /// Kristall-Klang (hohe schimmernde Teiltonen)
    pub crystal: f32,
    /// Blade-Runner-/Cyberpunk-Fläche (detunetes Analog-Pad, Filter-Sweep,
    /// Subbass, Glocken, Regen)
    pub cyberpunk: f32,
    /// Vol.-5-Sphäre: 0 = aus, 1..=23 = Index in `DarkSpaceDroneV5::ALL` + 1.
    /// Unabhaengig von den obigen Klangwelten regelbar.
    #[serde(default)]
    pub sphere_v5: u8,
    /// Vol.-6-Göttliche-Sphäre: 0 = aus, 1..=36 = Index in `DivineSphereV6::ALL` + 1.
    #[serde(default)]
    pub sphere_v6: u8,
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
            space: 0.0,
            monochord: 0.0,
            organ: 0.0,
            gong: 0.0,
            choir: 0.0,
            crystal: 0.0,
            cyberpunk: 0.0,
            sphere_v5: 0,
            sphere_v6: 0,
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
            space: 0.0,
            monochord: 0.0,
            organ: 0.0,
            gong: 0.0,
            choir: 0.0,
            crystal: 0.0,
            cyberpunk: 0.0,
            sphere_v5: 0,
            sphere_v6: 0,
        }
    }
    pub fn has_sound(&self) -> bool {
        let v = [
            self.ocean, self.rain, self.wind, self.fire, self.pink, self.brown, self.pad,
            self.harp, self.bowls, self.drone, self.space, self.monochord, self.organ,
            self.gong, self.choir, self.crystal, self.cyberpunk,
        ];
        v.iter().any(|x| *x > 0.005) || self.sphere_v5 > 0 || self.sphere_v6 > 0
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
    #[serde(default)]
    pub name_en: String,
    pub beat_hz: f32,
    pub carrier_hz: f32,
    pub mode: EntrainmentMode,
    pub description: String,
    #[serde(default)]
    pub description_en: String,
    pub group: String,
    #[serde(default)]
    pub group_en: String,
}

impl FrequencyPreset {
    pub fn new(name: &str, beat_hz: f32, carrier_hz: f32, mode: EntrainmentMode, group: &str, description: &str) -> Self {
        Self {
            name: name.to_string(),
            name_en: String::new(),
            beat_hz,
            carrier_hz,
            mode,
            description: description.to_string(),
            description_en: String::new(),
            group: group.to_string(),
            group_en: String::new(),
        }
    }

    pub fn name(&self, lang: Lang) -> &str {
        match lang {
            Lang::De => &self.name,
            Lang::En => {
                if self.name_en.is_empty() {
                    &self.name
                } else {
                    &self.name_en
                }
            }
        }
    }

    pub fn description(&self, lang: Lang) -> &str {
        match lang {
            Lang::De => &self.description,
            Lang::En => {
                if self.description_en.is_empty() {
                    &self.description
                } else {
                    &self.description_en
                }
            }
        }
    }

    pub fn group(&self, lang: Lang) -> &str {
        match lang {
            Lang::De => &self.group,
            Lang::En => {
                if self.group_en.is_empty() {
                    &self.group
                } else {
                    &self.group_en
                }
            }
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
    pub softness: f32,
    /// Wenn aktiv, bleibt der gewaehlte Stimulations-Modus (z. B. Isochron) auch beim Laden neuer Presets erhalten.
    pub lock_user_mode: bool,
    pub ambient: AmbientLayers,
    pub mixer: MixerState,
    pub timer: TimerConfig,
    pub crossfade_seconds: f32,
    pub active_preset: Option<String>,
    pub favorites: Vec<String>,
    /// Zuletzt aktiver Bereich (0 = Studio, 1 = Mixer, 2 = Presets, 3 = Editor, 4 = Timer)
    pub last_tab: u8,
    /// Oberflaechensprache
    pub lang: Lang,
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
            softness: 0.45,
            lock_user_mode: false,
            ambient: AmbientLayers::default(),
            mixer: MixerState::default(),
            timer: TimerConfig::default(),
            crossfade_seconds: 0.0,
            active_preset: None,
            favorites: Vec::new(),
            last_tab: 0,
            lang: Lang::De,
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
