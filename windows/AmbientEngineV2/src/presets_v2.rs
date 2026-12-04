//! presets_v2.rs
//! ===========================================================================
//! All-in-One-Expansion-Suite (Vol. 2) - 15 mehrphasige Brainwave-Presets.
//!
//! Gegenstueck zu `BrainwavePresetsV2.kt` (Android/Kotlin). Datenmodell und
//! Rampen-Evaluator sind wortgleich gespiegelt, damit Android und Desktop
//! exakt dieselbe Frequenzkurve fahren.
//!
//! [BrainwavePreset::evaluate_phase] berechnet zu einem beliebigen Zeitpunkt
//! die aktuelle Schwebungs- und Traegerfrequenz - inklusive der gewaehlten
//! Rampenkurve.

use crate::dsp_v2::AmbientWorld;

// ===========================================================================
// Aufzaehlungen
// ===========================================================================

#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub enum EntrainmentMethodV2 {
    Binaural,
    Isochronic,
    Monaural,
    Bilateral3D,
    Hybrid,
}

impl EntrainmentMethodV2 {
    pub fn label(self) -> &'static str {
        match self {
            Self::Binaural => "Binaural",
            Self::Isochronic => "Isochron",
            Self::Monaural => "Monaural",
            Self::Bilateral3D => "Bilateral 3D",
            Self::Hybrid => "Hybrid",
        }
    }

    pub fn label_en(self) -> &'static str {
        match self {
            Self::Binaural => "Binaural",
            Self::Isochronic => "Isochronic",
            Self::Monaural => "Monaural",
            Self::Bilateral3D => "Bilateral 3D",
            Self::Hybrid => "Hybrid",
        }
    }
}

#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub enum CarrierWaveV2 {
    Sine,
    Triangle,
    SoftSaw,
    HarmonicWarm,
}

impl CarrierWaveV2 {
    pub fn label(self) -> &'static str {
        match self {
            Self::Sine => "Sinus",
            Self::Triangle => "Dreieck",
            Self::SoftSaw => "Sanfte Saege",
            Self::HarmonicWarm => "Harmonisch warm",
        }
    }

    pub fn label_en(self) -> &'static str {
        match self {
            Self::Sine => "Sine",
            Self::Triangle => "Triangle",
            Self::SoftSaw => "Soft saw",
            Self::HarmonicWarm => "Harmonic warm",
        }
    }
}

/// Kurve, mit der eine Phase von Start- zu Endfrequenz gleitet.
#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub enum RampCurveV2 {
    /// Gleichmaessiger Anstieg.
    Linear,
    /// Weich anlaufend und auslaufend (3t^2 - 2t^3).
    SmoothStep,
    /// Traege anlaufend, dann stark zunehmend.
    Exponential,
}

impl RampCurveV2 {
    /// Bildet die normierte Zeit `t` (0..1) auf den Kurvenwert (0..1) ab.
    #[inline]
    pub fn shape(self, t: f32) -> f32 {
        let x = t.clamp(0.0, 1.0);
        match self {
            Self::Linear => x,
            Self::SmoothStep => x * x * (3.0 - 2.0 * x),
            Self::Exponential => {
                const E: f32 = 2.718_281_7;
                (E.powf(x) - 1.0) / (E - 1.0)
            }
        }
    }
}

// ===========================================================================
// Datenmodell
// ===========================================================================

#[derive(Clone, Copy, Debug)]
pub struct PresetPhase {
    pub name: &'static str,
    pub duration_minutes: f32,
    pub start_beat_hz: f32,
    pub end_beat_hz: f32,
    pub carrier_hz: f32,
    pub ramp_curve: RampCurveV2,
}

impl PresetPhase {
    #[inline]
    pub fn duration_seconds(&self) -> f32 {
        self.duration_minutes * 60.0
    }
}

#[derive(Clone, Copy, Debug)]
pub struct BrainwavePreset {
    pub id: &'static str,
    pub title: &'static str,
    /// Praegnanter deutscher Kurztext fuer UI-Karten (max. 60 Zeichen).
    pub tagline: &'static str,
    pub category: &'static str,
    pub description: &'static str,
    pub method: EntrainmentMethodV2,
    pub carrier_wave: CarrierWaveV2,
    pub total_minutes: f32,
    pub recommended_ambient: AmbientWorld,
    pub default_ambient_db: f32,
    pub phases: &'static [PresetPhase],
}

impl BrainwavePreset {
    #[inline]
    pub fn total_seconds(&self) -> f32 {
        self.total_minutes * 60.0
    }

    /// Index der aktuell laufenden Phase. Liegt bei 0 vor dem Start und beim
    /// letzten Index nach dem Ende (geklemmt).
    pub fn phase_index_at(&self, elapsed_sec: f32) -> usize {
        if elapsed_sec <= 0.0 || self.phases.is_empty() {
            return 0;
        }
        let mut acc = 0.0f32;
        for (i, p) in self.phases.iter().enumerate() {
            acc += p.duration_seconds();
            if elapsed_sec < acc {
                return i;
            }
        }
        self.phases.len().saturating_sub(1)
    }

    /// Berechnet `(beat_hz, carrier_hz)` zum Zeitpunkt `elapsed_sec`.
    ///
    /// Vor dem Start gilt der Anfang der ersten Phase, nach dem Ende das Ende
    /// der letzten. Innerhalb einer Phase wird nach der jeweiligen
    /// [RampCurveV2] zwischen Start- und Endwert interpoliert.
    pub fn evaluate_phase(&self, elapsed_sec: f32) -> (f32, f32) {
        let Some(first) = self.phases.first() else {
            return (0.0, 0.0);
        };

        if elapsed_sec <= 0.0 {
            return (first.start_beat_hz, first.carrier_hz);
        }

        let mut acc = 0.0f32;
        for p in self.phases {
            let dur = p.duration_seconds();
            if elapsed_sec < acc + dur {
                let t = if dur <= 0.0 {
                    1.0
                } else {
                    (elapsed_sec - acc) / dur
                };
                let k = p.ramp_curve.shape(t);
                return (
                    p.start_beat_hz + (p.end_beat_hz - p.start_beat_hz) * k,
                    p.carrier_hz,
                );
            }
            acc += dur;
        }

        let last = *self.phases.last().unwrap();
        (last.end_beat_hz, last.carrier_hz)
    }

    #[inline]
    pub fn beat_at(&self, elapsed_sec: f32) -> f32 {
        self.evaluate_phase(elapsed_sec).0
    }

    #[inline]
    pub fn carrier_at(&self, elapsed_sec: f32) -> f32 {
        self.evaluate_phase(elapsed_sec).1
    }

    #[inline]
    pub fn remaining_sec(&self, elapsed_sec: f32) -> f32 {
        (self.total_seconds() - elapsed_sec).max(0.0)
    }

    #[inline]
    pub fn progress(&self, elapsed_sec: f32) -> f32 {
        let total = self.total_seconds();
        if total <= 0.0 {
            1.0
        } else {
            (elapsed_sec / total).clamp(0.0, 1.0)
        }
    }
}

// ===========================================================================
// Phasentabellen
// ===========================================================================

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

// --- 1. Hyper-Coding Sprint - 45 Min, Hybrid --------------------------------
const P_HYPER_CODING: [PresetPhase; 5] = [
    ph("Aufwaermen", 5.0, 12.0, 18.0, 200.0, RampCurveV2::Linear),
    ph("Beta-Plateau", 8.0, 18.0, 18.0, 200.0, RampCurveV2::Linear),
    ph("Gamma-Rampe", 15.0, 18.0, 40.0, 200.0, RampCurveV2::SmoothStep),
    ph("Gamma-Plateau", 7.0, 40.0, 40.0, 200.0, RampCurveV2::Linear),
    ph("SMR-Ausklang", 10.0, 40.0, 14.0, 200.0, RampCurveV2::SmoothStep),
];

// --- 2. Laser-Analyse - 30 Min, Isochron -----------------------------------
const P_LASER_ANALYSE: [PresetPhase; 3] = [
    ph("Einschwingen", 4.0, 14.0, 16.5, 240.0, RampCurveV2::Linear),
    ph("Low-Beta-Plateau", 20.0, 16.5, 16.5, 240.0, RampCurveV2::Linear),
    ph("Ausklang", 6.0, 16.5, 14.0, 240.0, RampCurveV2::SmoothStep),
];

// --- 3. ADHS-Anker / SMR - 35 Min, Monaural --------------------------------
const P_ADHS_ANKER: [PresetPhase; 4] = [
    ph("Anker setzen", 5.0, 10.0, 12.0, 180.0, RampCurveV2::Linear),
    ph("SMR-Rampe", 8.0, 12.0, 13.5, 180.0, RampCurveV2::SmoothStep),
    ph("SMR-Plateau", 15.0, 13.5, 13.5, 180.0, RampCurveV2::Linear),
    ph("Rueckfuehrung", 7.0, 13.5, 10.5, 180.0, RampCurveV2::SmoothStep),
];

// --- 4. 40-Hz-Gamma-Zuendung - 20 Min, Hybrid ------------------------------
const P_GAMMA_ZUENDUNG: [PresetPhase; 4] = [
    ph("Anlauf", 3.0, 12.0, 20.0, 256.0, RampCurveV2::Linear),
    ph("Zuendung", 4.0, 20.0, 40.0, 256.0, RampCurveV2::Exponential),
    ph("Gamma-Plateau", 8.0, 40.0, 40.0, 256.0, RampCurveV2::Linear),
    ph("Alpha-Abstieg", 5.0, 40.0, 10.0, 256.0, RampCurveV2::SmoothStep),
];

// --- 5. Super-Learning - 40 Min, Binaural ----------------------------------
const P_SUPER_LEARNING: [PresetPhase; 5] = [
    ph("Alpha-Start", 8.0, 10.0, 10.0, 216.0, RampCurveV2::Linear),
    ph("Schumann-Uebergang", 6.0, 10.0, 7.83, 216.0, RampCurveV2::SmoothStep),
    ph("Schumann-Plateau", 14.0, 7.83, 7.83, 216.0, RampCurveV2::Linear),
    ph("Beta-Rueckkehr", 7.0, 7.83, 12.0, 216.0, RampCurveV2::SmoothStep),
    ph("Abschluss", 5.0, 12.0, 12.0, 216.0, RampCurveV2::Linear),
];

// --- 6. Pruefungs-Recall - 25 Min, Isochron --------------------------------
const P_PRUEFUNGS_RECALL: [PresetPhase; 5] = [
    ph("Einstieg", 4.0, 10.0, 12.0, 220.0, RampCurveV2::Linear),
    ph("Anheben", 6.0, 12.0, 15.0, 220.0, RampCurveV2::SmoothStep),
    ph("Beta-Plateau", 8.0, 15.0, 15.0, 220.0, RampCurveV2::Linear),
    ph("Hochfahren", 4.0, 15.0, 20.0, 220.0, RampCurveV2::SmoothStep),
    ph("Peak-Plateau", 3.0, 20.0, 20.0, 220.0, RampCurveV2::Linear),
];

// --- 7. Theta-Durchbruch - 35 Min, Binaural --------------------------------
const P_THETA_DURCHBRUCH: [PresetPhase; 4] = [
    ph("Alpha-Absenken", 6.0, 10.0, 6.0, 174.0, RampCurveV2::SmoothStep),
    ph("Theta-Gleiten", 7.0, 6.0, 4.5, 174.0, RampCurveV2::Linear),
    ph("Tief-Theta-Plateau", 12.0, 4.5, 4.5, 174.0, RampCurveV2::Linear),
    ph("Alpha-Rueckkehr", 10.0, 4.5, 8.5, 174.0, RampCurveV2::SmoothStep),
];

// --- 8. Bilateraler Schreib-Flow - 50 Min, Bilateral 3D --------------------
const P_SCHREIB_FLOW: [PresetPhase; 4] = [
    ph("Eintritt", 6.0, 11.0, 10.5, 192.0, RampCurveV2::Linear),
    ph("Flow-Absenken", 10.0, 10.5, 9.5, 192.0, RampCurveV2::SmoothStep),
    ph("Flow-Plateau", 28.0, 9.5, 9.5, 192.0, RampCurveV2::Linear),
    ph("Ausklang", 6.0, 9.5, 11.0, 192.0, RampCurveV2::SmoothStep),
];

// --- 9. Kosmische Synaesthesie - 30 Min, Hybrid -----------------------------
const P_KOSMISCHE_SYNAESTHESIE: [PresetPhase; 5] = [
    ph("Einstieg", 5.0, 8.0, 7.0, 288.0, RampCurveV2::Linear),
    ph("Theta-Gleiten", 6.0, 7.0, 5.5, 288.0, RampCurveV2::SmoothStep),
    ph("Theta-Plateau", 9.0, 5.5, 5.5, 288.0, RampCurveV2::Linear),
    ph("Gamma-Overlay 40 Hz", 6.0, 5.5, 40.0, 288.0, RampCurveV2::Exponential),
    ph("Rueckfall", 4.0, 40.0, 8.0, 288.0, RampCurveV2::SmoothStep),
];

// --- 10. Tiefschlaf-Abstieg - 60 Min, Binaural -----------------------------
const P_TIEFSCHLAF: [PresetPhase; 5] = [
    ph("Einschlafen", 8.0, 10.0, 7.0, 136.1, RampCurveV2::SmoothStep),
    ph("Theta", 8.0, 7.0, 5.0, 136.1, RampCurveV2::Linear),
    ph("Delta-Einstieg", 10.0, 5.0, 2.5, 136.1, RampCurveV2::SmoothStep),
    ph("Delta-Plateau", 24.0, 2.5, 2.5, 136.1, RampCurveV2::Linear),
    ph("Tief-Delta", 10.0, 2.5, 1.2, 136.1, RampCurveV2::Linear),
];

// --- 11. Epsilon-Koma-Reset - 45 Min, Monaural -----------------------------
const P_EPSILON_RESET: [PresetPhase; 4] = [
    ph("Absenken", 8.0, 6.0, 4.0, 110.0, RampCurveV2::SmoothStep),
    ph("Theta zu Delta", 10.0, 4.0, 2.0, 110.0, RampCurveV2::Linear),
    ph("Epsilon-Einstieg", 12.0, 2.0, 0.4, 110.0, RampCurveV2::Exponential),
    ph("Epsilon-Plateau", 15.0, 0.4, 0.4, 110.0, RampCurveV2::Linear),
];

// --- 12. 20-Minuten-Powernap - 20 Min, Hybrid ------------------------------
const P_POWERNAP: [PresetPhase; 3] = [
    ph("Einschlafen", 4.0, 10.0, 4.5, 160.0, RampCurveV2::SmoothStep),
    ph("Theta-Schlaf", 12.0, 4.5, 4.5, 160.0, RampCurveV2::Linear),
    ph("Aufwach-Rampe", 4.0, 4.5, 15.0, 160.0, RampCurveV2::Exponential),
];

// --- 13. Schumann-Erdung - 30 Min, Binaural --------------------------------
const P_SCHUMANN_ERDUNG: [PresetPhase; 3] = [
    ph("Uebergang", 5.0, 11.0, 7.83, 136.1, RampCurveV2::SmoothStep),
    ph("Schumann-Plateau", 22.0, 7.83, 7.83, 136.1, RampCurveV2::Linear),
    ph("Rueckkehr", 3.0, 7.83, 10.0, 136.1, RampCurveV2::SmoothStep),
];

// --- 14. Vagus-Reset - 25 Min, Bilateral 3D --------------------------------
const P_VAGUS_RESET: [PresetPhase; 4] = [
    ph("Beruhigung", 6.0, 12.0, 8.2, 174.0, RampCurveV2::SmoothStep),
    ph("Absenken", 7.0, 8.2, 6.3, 174.0, RampCurveV2::Linear),
    ph("Theta-Plateau", 8.0, 6.3, 6.3, 174.0, RampCurveV2::Linear),
    ph("Ausklang", 4.0, 6.3, 9.0, 174.0, RampCurveV2::SmoothStep),
];

// --- 15. Luzide Schwelle - 40 Min, Binaural --------------------------------
const P_LUZIDE_SCHWELLE: [PresetPhase; 5] = [
    ph("Vorbereitung", 6.0, 10.0, 7.0, 144.0, RampCurveV2::Linear),
    ph("Theta-Uebergang", 7.0, 7.0, 5.5, 144.0, RampCurveV2::SmoothStep),
    ph("Hypnagoge Senke", 10.0, 5.5, 3.8, 144.0, RampCurveV2::Linear),
    ph("Luzide Schwelle", 7.0, 3.8, 3.8, 144.0, RampCurveV2::Linear),
    ph("Wach-Theta", 10.0, 3.8, 6.5, 144.0, RampCurveV2::SmoothStep),
];

// ===========================================================================
// Die 15 Presets
// ===========================================================================

pub const HYPER_CODING: BrainwavePreset = BrainwavePreset {
    id: "hyper_coding",
    title: "Hyper-Coding Sprint",
    category: "Fokus",
    description: "Vom entspannten Beta in einen 40-Hz-Gamma-Peak und zurueck in die SMR-Beruhigung. Fuer lange, konzentrierte Bau-Sitzungen.",
    tagline: "Vom Beta in den Gamma-Peak und zurück",
    method: EntrainmentMethodV2::Hybrid,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 45.0,
    recommended_ambient: AmbientWorld::OrbitalBruecke,
    default_ambient_db: -14.0,
    phases: &P_HYPER_CODING,
};

pub const LASER_ANALYSE: BrainwavePreset = BrainwavePreset {
    id: "laser_analyse",
    title: "Laser-Analyse",
    category: "Fokus",
    description: "Konstantes Low-Beta um 16 Hz. Ideal fuer Detailarbeit, Code-Review und analytisches Lesen.",
    tagline: "Konstantes Low-Beta für Detailarbeit",
    method: EntrainmentMethodV2::Isochronic,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 30.0,
    recommended_ambient: AmbientWorld::NeonMegacity,
    default_ambient_db: -16.0,
    phases: &P_LASER_ANALYSE,
};

pub const ADHS_ANKER: BrainwavePreset = BrainwavePreset {
    id: "adhs_anker",
    title: "ADHS-Anker / SMR",
    category: "Fokus",
    description: "Sanfter Aufbau in den sensomotorischen Rhythmus (12-15 Hz). Monaural, also auch ohne Kopfhoerer wirksam.",
    tagline: "Sanft in den sensomotorischen Rhythmus",
    method: EntrainmentMethodV2::Monaural,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 35.0,
    recommended_ambient: AmbientWorld::OrbitalBruecke,
    default_ambient_db: -12.0,
    phases: &P_ADHS_ANKER,
};

pub const GAMMA_ZUENDUNG: BrainwavePreset = BrainwavePreset {
    id: "gamma_zuendung",
    title: "40-Hz-Gamma-Zuendung",
    category: "Fokus",
    description: "Kurzer, kraeftiger Gamma-Reiz mit anschliessendem Alpha-Abstieg. Fuer einen schnellen mentalen Frischkick.",
    tagline: "Kurzer Gamma-Reiz mit Alpha-Abstieg",
    method: EntrainmentMethodV2::Hybrid,
    carrier_wave: CarrierWaveV2::Triangle,
    total_minutes: 20.0,
    recommended_ambient: AmbientWorld::KristallDom,
    default_ambient_db: -18.0,
    phases: &P_GAMMA_ZUENDUNG,
};

pub const SUPER_LEARNING: BrainwavePreset = BrainwavePreset {
    id: "super_learning",
    title: "Super-Learning",
    category: "Lernen",
    description: "Alpha, dann die Schumann-Frequenz 7,83 Hz fuer tiefe Aufnahme, dann zurueck ins Alpha. Klassiker fuer Stoffaneignung.",
    tagline: "Alpha, Schumann-Tiefe, zurück ins Alpha",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 40.0,
    recommended_ambient: AmbientWorld::AuroraChor,
    default_ambient_db: -15.0,
    phases: &P_SUPER_LEARNING,
};

pub const PRUEFUNGS_RECALL: BrainwavePreset = BrainwavePreset {
    id: "pruefungs_recall",
    title: "Pruefungs-Recall",
    category: "Lernen",
    description: "Stufenweiser Anstieg ueber Beta bis 20 Hz. Fuer das Abrufen von Gelerntem unter Zeitdruck.",
    tagline: "Stufenweise hoch bis 20 Hz Beta",
    method: EntrainmentMethodV2::Isochronic,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 25.0,
    recommended_ambient: AmbientWorld::GletscherHoehle,
    default_ambient_db: -16.0,
    phases: &P_PRUEFUNGS_RECALL,
};

pub const THETA_DURCHBRUCH: BrainwavePreset = BrainwavePreset {
    id: "theta_durchbruch",
    title: "Theta-Durchbruch",
    category: "Tiefe",
    description: "Absenken bis 4,5 Hz Tief-Theta, dann Rueckkehr ins Alpha. Fuer kreative und intuitive Zugaenge.",
    tagline: "Bis 4,5 Hz Tief-Theta und zurück",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::SoftSaw,
    total_minutes: 35.0,
    recommended_ambient: AmbientWorld::TapeKosmos,
    default_ambient_db: -12.0,
    phases: &P_THETA_DURCHBRUCH,
};

pub const SCHREIB_FLOW: BrainwavePreset = BrainwavePreset {
    id: "schreib_flow",
    title: "Bilateraler Schreib-Flow",
    category: "Kreativitaet",
    description: "Langer Alpha-Flow um 9,5 Hz mit bilateraler 3D-Fuehrung. Fuer stundenlanges Schreiben ohne Ermuedung.",
    tagline: "Langer Alpha-Flow fürs Schreiben",
    method: EntrainmentMethodV2::Bilateral3D,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 50.0,
    recommended_ambient: AmbientWorld::NeonMegacity,
    default_ambient_db: -14.0,
    phases: &P_SCHREIB_FLOW,
};

pub const KOSMISCHE_SYNAESTHESIE: BrainwavePreset = BrainwavePreset {
    id: "kosmische_synaesthesie",
    title: "Kosmische Synaesthesie",
    category: "Tiefe",
    description: "Theta-Grundlage mit einer 40-Hz-Gamma-Overlay-Phase. Klanglich getragen von der Shepard-Illusion.",
    tagline: "Theta-Grundlage mit Gamma-Overlay",
    method: EntrainmentMethodV2::Hybrid,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 30.0,
    recommended_ambient: AmbientWorld::Singularitaet,
    default_ambient_db: -13.0,
    phases: &P_KOSMISCHE_SYNAESTHESIE,
};

pub const TIEFSCHLAF: BrainwavePreset = BrainwavePreset {
    id: "tiefschlaf",
    title: "Tiefschlaf-Abstieg",
    category: "Schlaf",
    description: "Eine Stunde gleitender Abstieg von Alpha ueber Theta und Delta bis 1,2 Hz. Fuer das Einschlafen.",
    tagline: "Eine Stunde Abstieg bis 1,2 Hz",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 60.0,
    recommended_ambient: AmbientWorld::Nachtzug,
    default_ambient_db: -10.0,
    phases: &P_TIEFSCHLAF,
};

pub const EPSILON_RESET: BrainwavePreset = BrainwavePreset {
    id: "epsilon_reset",
    title: "Epsilon-Koma-Reset",
    category: "Schlaf",
    description: "Sehr tiefer Abstieg bis 0,4 Hz Epsilon. Nur fuer erfahrene Anwender; monaural, damit kein Kopfhoerer noetig ist.",
    tagline: "Sehr tiefer Abstieg bis 0,4 Hz",
    method: EntrainmentMethodV2::Monaural,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 45.0,
    recommended_ambient: AmbientWorld::TiefseeAbyss,
    default_ambient_db: -11.0,
    phases: &P_EPSILON_RESET,
};

pub const POWERNAP: BrainwavePreset = BrainwavePreset {
    id: "powernap",
    title: "20-Minuten-Powernap",
    category: "Schlaf",
    description: "Kurzer Theta-Schlaf mit sanftem Aufwach-Ramp auf 15 Hz. Endet wach statt benommen.",
    tagline: "Kurzer Theta-Schlaf, wach aufwachen",
    method: EntrainmentMethodV2::Hybrid,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 20.0,
    recommended_ambient: AmbientWorld::Nachtwald,
    default_ambient_db: -12.0,
    phases: &P_POWERNAP,
};

pub const SCHUMANN_ERDUNG: BrainwavePreset = BrainwavePreset {
    id: "schumann_erdung",
    title: "Schumann-Erdung",
    category: "Ausgleich",
    description: "Langes Plateau auf der Erdresonanz 7,83 Hz. Zum Herunterkommen nach lauten Tagen.",
    tagline: "Langes Plateau auf 7,83 Hz",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::Sine,
    total_minutes: 30.0,
    recommended_ambient: AmbientWorld::Nachtwald,
    default_ambient_db: -12.0,
    phases: &P_SCHUMANN_ERDUNG,
};

pub const VAGUS_RESET: BrainwavePreset = BrainwavePreset {
    id: "vagus_reset",
    title: "Vagus-Reset",
    category: "Ausgleich",
    description: "Absenken in ruhiges Theta um 6,3 Hz. Fuer nervliche Entlastung und Erholung.",
    tagline: "Absenken in ruhiges Theta",
    method: EntrainmentMethodV2::Bilateral3D,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 25.0,
    recommended_ambient: AmbientWorld::TiefseeAbyss,
    default_ambient_db: -13.0,
    phases: &P_VAGUS_RESET,
};

pub const LUZIDE_SCHWELLE: BrainwavePreset = BrainwavePreset {
    id: "luzide_schwelle",
    title: "Luzide Schwelle",
    category: "Tiefe",
    description: "Absinken bis an die hypnagoge Schwelle (3,8 Hz) und Rueckkehr in waches Theta. Fuer luzide Bewusstseinszustaende.",
    tagline: "Bis an die hypnagoge Schwelle",
    method: EntrainmentMethodV2::Binaural,
    carrier_wave: CarrierWaveV2::HarmonicWarm,
    total_minutes: 40.0,
    recommended_ambient: AmbientWorld::AuroraChor,
    default_ambient_db: -14.0,
    phases: &P_LUZIDE_SCHWELLE,
};

/// Alle 15 Presets in Anzeigereihenfolge.
pub const ALL: [BrainwavePreset; 15] = [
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
    LUZIDE_SCHWELLE,
];

pub fn by_id(id: &str) -> Option<&'static BrainwavePreset> {
    ALL.iter().find(|p| p.id == id)
}

// ===========================================================================
// Tests
// ===========================================================================

#[cfg(test)]
mod tests {
    use super::*;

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

    #[test]
    fn ids_are_unique() {
        let mut seen = std::collections::HashSet::new();
        for p in ALL.iter() {
            assert!(seen.insert(p.id), "Doppelte ID: {}", p.id);
        }
        assert_eq!(seen.len(), 15);
    }

    /// An jeder Phasengrenze muss der Endwert der einen Phase dem Startwert der
    /// naechsten entsprechen - sonst springt die Frequenz hoerbar.
    #[test]
    fn phases_are_continuous() {
        for p in ALL.iter() {
            for w in p.phases.windows(2) {
                let (_, _) = (w[0], w[1]);
                assert!(
                    (w[0].end_beat_hz - w[1].start_beat_hz).abs() < 1e-3,
                    "{}: Sprung von '{}' nach '{}' ({:.3} -> {:.3} Hz)",
                    p.id,
                    w[0].name,
                    w[1].name,
                    w[0].end_beat_hz,
                    w[1].start_beat_hz
                );
            }
        }
    }

    #[test]
    fn evaluator_hits_phase_boundaries() {
        for p in ALL.iter() {
            // Start
            let (b, c) = p.evaluate_phase(0.0);
            assert!((b - p.phases[0].start_beat_hz).abs() < 1e-3);
            assert!((c - p.phases[0].carrier_hz).abs() < 1e-3);

            // Ende jeder Phase: Wert muss dem Endwert dieser Phase entsprechen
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

            // Nach dem Ende: letzter Endwert bleibt stehen
            let (b, c) = p.evaluate_phase(p.total_seconds() + 60.0);
            let last = p.phases.last().unwrap();
            assert!((b - last.end_beat_hz).abs() < 1e-3);
            assert!((c - last.carrier_hz).abs() < 1e-3);
        }
    }

    #[test]
    fn ramp_curves_span_zero_to_one() {
        for curve in [
            RampCurveV2::Linear,
            RampCurveV2::SmoothStep,
            RampCurveV2::Exponential,
        ] {
            assert!(curve.shape(0.0).abs() < 1e-6, "{curve:?} bei 0");
            assert!((curve.shape(1.0) - 1.0).abs() < 1e-6, "{curve:?} bei 1");
            // monoton steigend
            let mut prev = -1.0;
            for i in 0..=100 {
                let v = curve.shape(i as f32 / 100.0);
                assert!(v >= prev - 1e-6, "{curve:?} nicht monoton bei {i}");
                prev = v;
            }
        }
    }

    #[test]
    fn smoothstep_is_midpoint_symmetric() {
        // SmoothStep(0.5) = 0.5, und die Kurve ist punktsymmetrisch
        assert!((RampCurveV2::SmoothStep.shape(0.5) - 0.5).abs() < 1e-5);
        let a = RampCurveV2::SmoothStep.shape(0.25);
        let b = RampCurveV2::SmoothStep.shape(0.75);
        assert!((a + b - 1.0).abs() < 1e-5);
    }

    #[test]
    fn exponential_is_below_linear() {
        // Exponential laeuft traege an -> liegt unter der Geraden
        for i in 1..100 {
            let t = i as f32 / 100.0;
            assert!(RampCurveV2::Exponential.shape(t) < t + 1e-6);
        }
    }

    #[test]
    fn progress_and_remaining_are_sane() {
        for p in ALL.iter() {
            assert!((p.progress(0.0)).abs() < 1e-6);
            assert!((p.progress(p.total_seconds()) - 1.0).abs() < 1e-5);
            assert!((p.remaining_sec(p.total_seconds())).abs() < 1e-3);
            assert!((p.remaining_sec(0.0) - p.total_seconds()).abs() < 1e-3);
        }
    }

    #[test]
    fn all_presets_reference_a_valid_world() {
        for p in ALL.iter() {
            assert!(
                AmbientWorld::ALL.contains(&p.recommended_ambient),
                "{} verweist auf unbekannte Welt",
                p.id
            );
            assert!(
                p.default_ambient_db >= crate::dsp_v2::MIN_DB
                    && p.default_ambient_db <= crate::dsp_v2::MAX_DB,
                "{}: Pegel ausserhalb des Bereichs",
                p.id
            );
        }
    }
}