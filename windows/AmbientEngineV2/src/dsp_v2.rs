//! dsp_v2.rs
//! ===========================================================================
//! All-in-One-Expansion-Suite (Vol. 2) - Rust-Engine fuer NeuroWave Studio.
//!
//! Gegenstueck zu `AmbientDspEngineV2.kt` (Android/Kotlin) mit identischer
//! Signalverarbeitung:
//!
//! - 48.000 Hz, Stereo, f32
//! - 10 prozedurale High-End-Ambient-Klangwelten (Formant-, Modal-, Tape-,
//!   Doppler-, Comb- und FDN-Hall-Synthese) - ohne externe Audiodateien
//! - Voellig unabhaengiger Ambient-Bus, **lock-frei** ueber `AtomicU32`
//!   (dB als f32-Bits) und `AtomicBool` (Mute)
//! - Klickfreies One-Pole-Smoothing mit 20 ms Zeitkonstante
//! - Equal-Power-Crossfade (1,5 s) beim Wechsel der Klangwelt
//! - Headroom-Bus: Peaking-Dip -3 dB @ 250 Hz (Q 1.0), DC-Blocker 18 Hz,
//!   Air-Low-Pass 7 kHz, weiches Soft-Clipping via tanh
//!
//! Zero-Allocation in der Render-Schleife: alle Puffer werden einmalig bei der
//! Konstruktion allokiert. Die Steuerung laeuft ausschliesslich ueber Atomics,
//! damit der Audio-Thread niemals blockieren kann.

use std::f32::consts::PI;
use std::sync::atomic::{AtomicBool, AtomicU32, Ordering};
use std::sync::Arc;

pub const SR: u32 = 48_000;
pub const CHUNK: usize = 512;
pub const FADE_SECONDS: f32 = 1.5;
pub const MIN_DB: f32 = -60.0;
pub const MAX_DB: f32 = 6.0;

const FADE_FRAMES: usize = (SR as f32 * FADE_SECONDS) as usize;

/// Pegel-Ausgleich je Klangwelt, damit alle zehn gleich laut erscheinen.
///
/// Die Werte stammen aus einer Messung der Roh-RMS und des Roh-Spitzenwerts
/// jeder Welt. Ziel-RMS ist rund 0.10 (etwa -20 dB); wo der Spitzenwert das
/// nicht zulaesst (Wald, Gravitation), ist der Faktor spitzenbegrenzt, damit
/// nichts in die Saettigung laeuft.
const WORLD_NORM: [f32; 10] = [
    15.5, // Aurora-Chor   - drei Formant-Bandpaesse daempfen stark
    1.05, // Neon-Megacity
    1.35, // Tiefsee-Abyss
    0.89, // Orbital-Bruecke
    1.58, // Kristall-Dom
    1.64, // Tape-Kosmos
    4.85, // Nachtzug      - Tiefpass < 140 Hz nimmt viel Energie
    1.27, // Gletscher-Hoehle
    4.70, // Nachtwald     - spitzenbegrenzt (Wassertropfen)
    0.59, // Gravitation   - spitzenbegrenzt (Shepard summiert sich)
];

#[inline]
pub fn db_to_lin(db: f32) -> f32 {
    10f32.powf(db / 20.0)
}

#[inline]
pub fn lin_to_db(g: f32) -> f32 {
    if g <= 0.0 {
        MIN_DB
    } else {
        20.0 * g.log10()
    }
}

#[inline]
fn soft_clip(x: f32) -> f32 {
    x.tanh()
}

// ===========================================================================
// Zufall
// ===========================================================================

pub struct FastRng {
    s: u32,
}

impl FastRng {
    pub fn new(seed: u32) -> Self {
        Self {
            s: if seed == 0 { 0x1BAD_B002 } else { seed },
        }
    }

    #[inline]
    pub fn next_u32(&mut self) -> u32 {
        let mut x = self.s;
        x ^= x << 13;
        x ^= x >> 17;
        x ^= x << 5;
        self.s = x;
        x
    }

    #[inline]
    pub fn next_f32(&mut self) -> f32 {
        ((self.next_u32() as i32) >> 8) as f32 / 8_388_608.0
    }

    #[inline]
    pub fn next_uni(&mut self) -> f32 {
        ((self.next_u32() >> 8) & 0x7F_FFFF) as f32 / 8_388_608.0
    }

    #[inline]
    pub fn next_index(&mut self, bound: usize) -> usize {
        if bound == 0 {
            0
        } else {
            (self.next_u32() >> 1) as usize % bound
        }
    }
}

// ===========================================================================
// Biquad-Filter (RBJ-Cookbook)
// ===========================================================================

#[derive(Clone, Copy, PartialEq, Eq)]
pub enum BiquadKind {
    LowPass,
    HighPass,
    BandPass,
    PeakingEq,
}

pub struct Biquad {
    b0: f32,
    b1: f32,
    b2: f32,
    a1: f32,
    a2: f32,
    x1: f32,
    x2: f32,
    y1: f32,
    y2: f32,
    sr: f32,
}

impl Biquad {
    pub fn new(sample_rate: u32) -> Self {
        Self {
            b0: 1.0,
            b1: 0.0,
            b2: 0.0,
            a1: 0.0,
            a2: 0.0,
            x1: 0.0,
            x2: 0.0,
            y1: 0.0,
            y2: 0.0,
            sr: sample_rate as f32,
        }
    }

    pub fn configure(&mut self, kind: BiquadKind, frequency: f32, q: f32, peak_gain_db: f32) {
        let f = frequency.clamp(10.0, self.sr * 0.45);
        let w0 = 2.0 * PI * f / self.sr;
        let cosw0 = w0.cos();
        let sinw0 = w0.sin();
        let alpha = sinw0 / (2.0 * q.max(0.05));

        let (n0, n1, n2, d0, d1, d2) = match kind {
            BiquadKind::LowPass => (
                (1.0 - cosw0) / 2.0,
                1.0 - cosw0,
                (1.0 - cosw0) / 2.0,
                1.0 + alpha,
                -2.0 * cosw0,
                1.0 - alpha,
            ),
            BiquadKind::HighPass => (
                (1.0 + cosw0) / 2.0,
                -(1.0 + cosw0),
                (1.0 + cosw0) / 2.0,
                1.0 + alpha,
                -2.0 * cosw0,
                1.0 - alpha,
            ),
            BiquadKind::BandPass => (
                alpha,
                0.0,
                -alpha,
                1.0 + alpha,
                -2.0 * cosw0,
                1.0 - alpha,
            ),
            BiquadKind::PeakingEq => {
                let a = 10f32.powf(peak_gain_db / 40.0);
                (
                    1.0 + alpha * a,
                    -2.0 * cosw0,
                    1.0 - alpha * a,
                    1.0 + alpha / a,
                    -2.0 * cosw0,
                    1.0 - alpha / a,
                )
            }
        };

        self.b0 = n0 / d0;
        self.b1 = n1 / d0;
        self.b2 = n2 / d0;
        self.a1 = d1 / d0;
        self.a2 = d2 / d0;
    }

    #[inline]
    pub fn process(&mut self, x: f32) -> f32 {
        let y = self.b0 * x + self.b1 * self.x1 + self.b2 * self.x2
            - self.a1 * self.y1
            - self.a2 * self.y2;
        self.x2 = self.x1;
        self.x1 = x;
        self.y2 = self.y1;
        self.y1 = y;
        y
    }

    pub fn reset(&mut self) {
        self.x1 = 0.0;
        self.x2 = 0.0;
        self.y1 = 0.0;
        self.y2 = 0.0;
    }
}

// ===========================================================================
// FDN-Hall
// ===========================================================================

pub struct FdnReverb {
    buf: [Vec<f32>; 4],
    idx: [usize; 4],
    len: [usize; 4],
    z: [f32; 4],
    fb: f32,
    damp: f32,
    last_wet: f32,
}

impl FdnReverb {
    pub fn new(sample_rate: u32, feedback: f32) -> Self {
        let target = [
            (sample_rate as f32 * 0.0311) as usize,
            (sample_rate as f32 * 0.0437) as usize,
            (sample_rate as f32 * 0.0571) as usize,
            (sample_rate as f32 * 0.0713) as usize,
        ];

        let mut len = [0usize; 4];
        let mut buf: [Vec<f32>; 4] = [Vec::new(), Vec::new(), Vec::new(), Vec::new()];

        for k in 0..4 {
            let n = next_prime(target[k].max(97));
            len[k] = n;
            buf[k] = vec![0.0f32; n];
        }

        Self {
            buf,
            idx: [0; 4],
            len,
            z: [0.0; 4],
            fb: feedback.clamp(0.0, 0.95),
            damp: 0.42,
            last_wet: 0.0,
        }
    }

    #[inline]
    pub fn process(&mut self, input: f32) -> f32 {
        let d0 = self.buf[0][self.idx[0]];
        let d1 = self.buf[1][self.idx[1]];
        let d2 = self.buf[2][self.idx[2]];
        let d3 = self.buf[3][self.idx[3]];

        let m = [
            0.5 * (d0 + d1 + d2 + d3),
            0.5 * (d0 - d1 + d2 - d3),
            0.5 * (d0 + d1 - d2 - d3),
            0.5 * (d0 - d1 - d2 + d3),
        ];

        for k in 0..4 {
            self.z[k] += (m[k] - self.z[k]) * self.damp;
            self.buf[k][self.idx[k]] = input + self.z[k] * self.fb;
            self.idx[k] += 1;
            if self.idx[k] >= self.len[k] {
                self.idx[k] = 0;
            }
        }

        let wet = (d0 + d1 + d2 + d3) * 0.25;
        self.last_wet = wet;
        wet
    }

    #[inline]
    pub fn last_wet(&self) -> f32 {
        self.last_wet
    }

    pub fn reset(&mut self) {
        for k in 0..4 {
            for v in self.buf[k].iter_mut() {
                *v = 0.0;
            }
            self.idx[k] = 0;
            self.z[k] = 0.0;
        }
        self.last_wet = 0.0;
    }
}

fn next_prime(n: usize) -> usize {
    let mut k = n.max(97);
    loop {
        if is_prime(k) {
            return k;
        }
        k += 1;
    }
}

fn is_prime(n: usize) -> bool {
    if n < 2 {
        return false;
    }
    if n % 2 == 0 {
        return n == 2;
    }
    let mut k = 3;
    while k * k <= n {
        if n % k == 0 {
            return false;
        }
        k += 2;
    }
    true
}

// ===========================================================================
// One-Pole-Glaettung
// ===========================================================================

pub struct OnePoleSmoother {
    coeff: f32,
    value: f32,
    pub target: f32,
}

impl OnePoleSmoother {
    pub fn new(sample_rate: u32, time_ms: f32) -> Self {
        let tau = (sample_rate as f32 * (time_ms / 1000.0)).max(1.0);
        Self {
            coeff: 1.0 - (-1.0 / tau).exp(),
            value: 0.0,
            target: 0.0,
        }
    }

    #[inline]
    pub fn next(&mut self) -> f32 {
        self.value += (self.target - self.value) * self.coeff;
        self.value
    }

    pub fn snap_to(&mut self, v: f32) {
        self.value = v;
        self.target = v;
    }
}

// ===========================================================================
// Klangwelten
// ===========================================================================

#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub enum AmbientWorld {
    AuroraChor,
    NeonMegacity,
    TiefseeAbyss,
    OrbitalBruecke,
    KristallDom,
    TapeKosmos,
    Nachtzug,
    GletscherHoehle,
    Nachtwald,
    Singularitaet,
}

impl AmbientWorld {
    pub const ALL: [AmbientWorld; 10] = [
        AmbientWorld::AuroraChor,
        AmbientWorld::NeonMegacity,
        AmbientWorld::TiefseeAbyss,
        AmbientWorld::OrbitalBruecke,
        AmbientWorld::KristallDom,
        AmbientWorld::TapeKosmos,
        AmbientWorld::Nachtzug,
        AmbientWorld::GletscherHoehle,
        AmbientWorld::Nachtwald,
        AmbientWorld::Singularitaet,
    ];

    pub fn index(self) -> u32 {
        match self {
            AmbientWorld::AuroraChor => 0,
            AmbientWorld::NeonMegacity => 1,
            AmbientWorld::TiefseeAbyss => 2,
            AmbientWorld::OrbitalBruecke => 3,
            AmbientWorld::KristallDom => 4,
            AmbientWorld::TapeKosmos => 5,
            AmbientWorld::Nachtzug => 6,
            AmbientWorld::GletscherHoehle => 7,
            AmbientWorld::Nachtwald => 8,
            AmbientWorld::Singularitaet => 9,
        }
    }

    pub fn from_index(i: u32) -> AmbientWorld {
        match i {
            0 => AmbientWorld::AuroraChor,
            1 => AmbientWorld::NeonMegacity,
            2 => AmbientWorld::TiefseeAbyss,
            3 => AmbientWorld::OrbitalBruecke,
            4 => AmbientWorld::KristallDom,
            5 => AmbientWorld::TapeKosmos,
            6 => AmbientWorld::Nachtzug,
            7 => AmbientWorld::GletscherHoehle,
            8 => AmbientWorld::Nachtwald,
            _ => AmbientWorld::Singularitaet,
        }
    }

    pub fn label(self) -> &'static str {
        match self {
            AmbientWorld::AuroraChor => "Aurora-Chor",
            AmbientWorld::NeonMegacity => "Neon-Megacity",
            AmbientWorld::TiefseeAbyss => "Tiefsee-Abyss",
            AmbientWorld::OrbitalBruecke => "Orbital-Bruecke",
            AmbientWorld::KristallDom => "Kristall-Dom",
            AmbientWorld::TapeKosmos => "Analog-Tape-Kosmos",
            AmbientWorld::Nachtzug => "Nachtzug-Schlafwagen",
            AmbientWorld::GletscherHoehle => "Gletscher-Hoehle",
            AmbientWorld::Nachtwald => "Nachtwald-Biotop",
            AmbientWorld::Singularitaet => "Gravitations-Horizont",
        }
    }

    pub fn label_en(self) -> &'static str {
        match self {
            AmbientWorld::AuroraChor => "Aurora Choir",
            AmbientWorld::NeonMegacity => "Neon Megacity",
            AmbientWorld::TiefseeAbyss => "Deep Sea Abyss",
            AmbientWorld::OrbitalBruecke => "Orbital Bridge",
            AmbientWorld::KristallDom => "Crystal Cathedral",
            AmbientWorld::TapeKosmos => "Analog Tape Cosmos",
            AmbientWorld::Nachtzug => "Night Train Sleeper",
            AmbientWorld::GletscherHoehle => "Glacier Cave",
            AmbientWorld::Nachtwald => "Night Forest Biotope",
            AmbientWorld::Singularitaet => "Gravity Horizon",
        }
    }

    pub fn from_name(s: &str) -> Option<AmbientWorld> {
        let key = s.to_lowercase().replace(['_', ' '], "-");
        for w in AmbientWorld::ALL {
            if w.label().to_lowercase() == key
                || w.label_en().to_lowercase() == key
                || format!("{:?}", w).to_lowercase() == key
            {
                return Some(w);
            }
        }
        // Kurzformen
        match key.as_str() {
            "aurora" => Some(AmbientWorld::AuroraChor),
            "neon" | "megacity" => Some(AmbientWorld::NeonMegacity),
            "abyss" | "tiefsee" => Some(AmbientWorld::TiefseeAbyss),
            "orbital" => Some(AmbientWorld::OrbitalBruecke),
            "kristall" | "dom" => Some(AmbientWorld::KristallDom),
            "tape" | "kosmos" => Some(AmbientWorld::TapeKosmos),
            "nachtzug" | "zug" => Some(AmbientWorld::Nachtzug),
            "gletscher" => Some(AmbientWorld::GletscherHoehle),
            "nachtwald" | "wald" => Some(AmbientWorld::Nachtwald),
            "singular" | "shepard" => Some(AmbientWorld::Singularitaet),
            _ => None,
        }
    }
}

/// Basis jeder Klangwelt. Render ist allocationfrei und lock-frei.
pub trait World: Send {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]);
    fn reset(&mut self);
}

// ===========================================================================
// 1. Aurora-Chor - Formant-Synthese
// ===========================================================================

const AC_CHORD: [f32; 7] = [130.81, 155.56, 196.00, 233.08, 293.66, 311.13, 392.00];
const AC_DETUNE: [f32; 7] = [0.997, 1.003, 0.999, 1.001, 0.998, 1.002, 1.0];
const AC_GAIN: [f32; 7] = [0.90, 0.70, 0.80, 0.60, 0.50, 0.45, 0.40];
const FORMANT_U: [f32; 3] = [320.0, 800.0, 2300.0];
const FORMANT_O: [f32; 3] = [450.0, 800.0, 2830.0];
const FORMANT_A: [f32; 3] = [730.0, 1090.0, 2440.0];
const FORMANT_Q: [f32; 3] = [7.0, 9.0, 11.0];

pub struct AuroraChorWorld {
    phases: [f64; 7],
    formants: [Biquad; 3],
    lfo_phase: f64,
    fdn: FdnReverb,
    sr: u32,
}

impl AuroraChorWorld {
    pub fn new(sr: u32) -> Self {
        let mut w = Self {
            phases: [0.0; 7],
            formants: [Biquad::new(sr), Biquad::new(sr), Biquad::new(sr)],
            lfo_phase: 0.0,
            fdn: FdnReverb::new(sr, 0.88),
            sr,
        };
        w.apply_formants(0.0);
        w
    }

    fn lerp(a: f32, b: f32, t: f32) -> f32 {
        a + (b - a) * t
    }

    fn apply_formants(&mut self, morph: f32) {
        for i in 0..3 {
            let f = if morph < 0.5 {
                Self::lerp(FORMANT_U[i], FORMANT_O[i], morph * 2.0)
            } else {
                Self::lerp(FORMANT_O[i], FORMANT_A[i], (morph - 0.5) * 2.0)
            };
            self.formants[i].configure(BiquadKind::BandPass, f, FORMANT_Q[i], 0.0);
        }
    }
}

impl World for AuroraChorWorld {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let frames = out_l.len();
        self.lfo_phase += (frames as f64 * 0.025) / self.sr as f64;
        if self.lfo_phase >= 1.0 {
            self.lfo_phase -= 1.0;
        }
        let morph = 0.5 + 0.5 * (2.0 * PI * self.lfo_phase as f32).sin();
        self.apply_formants(morph);

        for i in 0..frames {
            let mut sum = 0.0f32;
            for v in 0..7 {
                self.phases[v] += (AC_CHORD[v] * AC_DETUNE[v]) as f64 / self.sr as f64;
                if self.phases[v] >= 1.0 {
                    self.phases[v] -= 1.0;
                }
                sum += (2.0 * PI * self.phases[v] as f32).sin() * AC_GAIN[v];
            }
            sum *= 0.16;

            let mut f = 0.0f32;
            for k in 0..3 {
                f += self.formants[k].process(sum) * (0.60 - 0.15 * k as f32);
            }

            let wet = self.fdn.process(f);
            let dry = f * 0.62;
            out_l[i] = dry + wet * 0.55;
            out_r[i] = dry + self.fdn.last_wet() * 0.55;
        }
    }

    fn reset(&mut self) {
        self.phases = [0.0; 7];
        self.lfo_phase = 0.0;
        self.fdn.reset();
        for b in self.formants.iter_mut() {
            b.reset();
        }
    }
}

// ===========================================================================
// 2. Neon-Megacity
// ===========================================================================

pub struct NeonMegacityWorld {
    rng: FastRng,
    hum50a: f64,
    hum50b: f64,
    hum100a: f64,
    hum100b: f64,
    rain_bp_l: Biquad,
    rain_bp_r: Biquad,
    rain_hp_l: Biquad,
    rain_hp_r: Biquad,
    rumble_lp: Biquad,
    fdn: FdnReverb,
    flyby_cd: i64,
    flyby_active: bool,
    flyby_pos: f32,
    flyby_phase: f64,
    flyby_len: i64,
    sr: u32,
}

impl NeonMegacityWorld {
    pub fn new(sr: u32) -> Self {
        let mut rain_bp_l = Biquad::new(sr);
        rain_bp_l.configure(BiquadKind::BandPass, 3800.0, 0.9, 0.0);
        let mut rain_bp_r = Biquad::new(sr);
        rain_bp_r.configure(BiquadKind::BandPass, 4200.0, 0.9, 0.0);
        let mut rain_hp_l = Biquad::new(sr);
        rain_hp_l.configure(BiquadKind::HighPass, 2200.0, 0.707, 0.0);
        let mut rain_hp_r = Biquad::new(sr);
        rain_hp_r.configure(BiquadKind::HighPass, 2400.0, 0.707, 0.0);
        let mut rumble_lp = Biquad::new(sr);
        rumble_lp.configure(BiquadKind::LowPass, 160.0, 0.707, 0.0);

        Self {
            rng: FastRng::new(0x4E45_4F4E),
            hum50a: 0.0,
            hum50b: 0.0,
            hum100a: 0.0,
            hum100b: 0.0,
            rain_bp_l,
            rain_bp_r,
            rain_hp_l,
            rain_hp_r,
            rumble_lp,
            fdn: FdnReverb::new(sr, 0.80),
            flyby_cd: sr as i64 * 6,
            flyby_active: false,
            flyby_pos: 0.0,
            flyby_phase: 0.0,
            flyby_len: sr as i64 * 3,
            sr,
        }
    }
}

impl World for NeonMegacityWorld {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let sr = self.sr as f64;
        for i in 0..out_l.len() {
            self.hum50a += 50.0 / sr;
            self.hum50b += 50.3 / sr;
            self.hum100a += 100.0 / sr;
            self.hum100b += 100.7 / sr;
            if self.hum50a >= 1.0 {
                self.hum50a -= 1.0;
            }
            if self.hum50b >= 1.0 {
                self.hum50b -= 1.0;
            }
            if self.hum100a >= 1.0 {
                self.hum100a -= 1.0;
            }
            if self.hum100b >= 1.0 {
                self.hum100b -= 1.0;
            }

            let hum = ((2.0 * PI * self.hum50a as f32).sin() * 0.50
                + (2.0 * PI * self.hum50b as f32).sin() * 0.45
                + (2.0 * PI * self.hum100a as f32).sin() * 0.18
                + (2.0 * PI * self.hum100b as f32).sin() * 0.14)
                * 0.22;

            let n_l = self.rng.next_f32();
            let n_r = self.rng.next_f32();

            let rain_l = self.rain_hp_l.process(self.rain_bp_l.process(n_l)) * 0.055;
            let rain_r = self.rain_hp_r.process(self.rain_bp_r.process(n_r)) * 0.055;

            let rumble = self.rumble_lp.process(n_l * 0.5 + n_r * 0.5) * 0.35;

            let mut fly_l = 0.0f32;
            let mut fly_r = 0.0f32;
            if !self.flyby_active {
                self.flyby_cd -= 1;
                if self.flyby_cd <= 0 {
                    self.flyby_active = true;
                    self.flyby_pos = 0.0;
                    self.flyby_phase = 0.0;
                    self.flyby_len = (sr * (2.6 + self.rng.next_uni() as f64 * 1.8)) as i64;
                    self.flyby_cd = (sr * (9.0 + self.rng.next_uni() as f64 * 9.0)) as i64;
                }
            }
            if self.flyby_active {
                self.flyby_pos += 1.0 / self.flyby_len as f32;
                if self.flyby_pos >= 1.0 {
                    self.flyby_active = false;
                } else {
                    let bend = 1.35 - 0.55 * self.flyby_pos;
                    self.flyby_phase += (430.0 * bend as f64) / sr;
                    if self.flyby_phase >= 1.0 {
                        self.flyby_phase -= 1.0;
                    }
                    let env = (PI * self.flyby_pos).sin();
                    let s = (2.0 * PI * self.flyby_phase as f32).sin() * env * env * 0.055;
                    fly_l = s * (1.0 - self.flyby_pos);
                    fly_r = s * self.flyby_pos;
                }
            }

            let bus_l = hum + rain_l + rumble * 0.7 + fly_l;
            let bus_r = hum + rain_r + rumble * 0.7 + fly_r;

            let wet = self.fdn.process((bus_l + bus_r) * 0.5);
            out_l[i] = bus_l * 0.85 + wet * 0.35;
            out_r[i] = bus_r * 0.85 + self.fdn.last_wet() * 0.35;
        }
    }

    fn reset(&mut self) {
        self.flyby_active = false;
        self.flyby_cd = self.sr as i64 * 6;
        self.fdn.reset();
    }
}

// ===========================================================================
// 3. Tiefsee-Abyss
// ===========================================================================

pub struct TiefseeAbyssWorld {
    rng: FastRng,
    flow_lp_l: Biquad,
    flow_lp_r: Biquad,
    fdn: FdnReverb,
    breath_phase: f64,
    sub_phase: f64,
    glide_cd: i64,
    glide_active: bool,
    glide_pos: f32,
    glide_phase: f64,
    glide_len: i64,
    sr: u32,
}

impl TiefseeAbyssWorld {
    pub fn new(sr: u32) -> Self {
        let mut flow_lp_l = Biquad::new(sr);
        flow_lp_l.configure(BiquadKind::LowPass, 180.0, 0.8, 0.0);
        let mut flow_lp_r = Biquad::new(sr);
        flow_lp_r.configure(BiquadKind::LowPass, 180.0, 0.8, 0.0);

        Self {
            rng: FastRng::new(0x4142_5953),
            flow_lp_l,
            flow_lp_r,
            fdn: FdnReverb::new(sr, 0.92),
            breath_phase: 0.0,
            sub_phase: 0.0,
            glide_cd: sr as i64 * 14,
            glide_active: false,
            glide_pos: 0.0,
            glide_phase: 0.0,
            glide_len: sr as i64 * 5,
            sr,
        }
    }
}

impl World for TiefseeAbyssWorld {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let sr = self.sr as f64;
        for i in 0..out_l.len() {
            let flow_l = self.flow_lp_l.process(self.rng.next_f32()) * 0.42;
            let flow_r = self.flow_lp_r.process(self.rng.next_f32()) * 0.42;

            self.breath_phase += 0.08 / sr;
            if self.breath_phase >= 1.0 {
                self.breath_phase -= 1.0;
            }
            let breath = 0.5 + 0.5 * (2.0 * PI * self.breath_phase as f32).sin();

            self.sub_phase += (58.0 + 4.0 * breath as f64) / sr;
            if self.sub_phase >= 1.0 {
                self.sub_phase -= 1.0;
            }
            let sub = (2.0 * PI * self.sub_phase as f32).sin() * 0.18 * (0.45 + 0.55 * breath);

            let mut glide = 0.0f32;
            if !self.glide_active {
                self.glide_cd -= 1;
                if self.glide_cd <= 0 {
                    self.glide_active = true;
                    self.glide_pos = 0.0;
                    self.glide_phase = 0.0;
                    self.glide_len = (sr * (4.5 + self.rng.next_uni() as f64 * 2.5)) as i64;
                    self.glide_cd = (sr * (18.0 + self.rng.next_uni() as f64 * 12.0)) as i64;
                }
            }
            if self.glide_active {
                self.glide_pos += 1.0 / self.glide_len as f32;
                if self.glide_pos >= 1.0 {
                    self.glide_active = false;
                } else {
                    let f = 420.0 - 140.0 * self.glide_pos;
                    self.glide_phase += f as f64 / sr;
                    if self.glide_phase >= 1.0 {
                        self.glide_phase -= 1.0;
                    }
                    let env = (PI * self.glide_pos).sin();
                    glide = (2.0 * PI * self.glide_phase as f32).sin() * env * env * 0.10;
                }
            }

            let bus_l = flow_l + sub + glide;
            let bus_r = flow_r + sub + glide * 0.96;

            let wet = self.fdn.process((bus_l + bus_r) * 0.5);
            out_l[i] = bus_l * 0.9 + wet * 0.5;
            out_r[i] = bus_r * 0.9 + self.fdn.last_wet() * 0.5;
        }
    }

    fn reset(&mut self) {
        self.glide_active = false;
        self.glide_cd = self.sr as i64 * 14;
        self.fdn.reset();
    }
}

// ===========================================================================
// 4. Orbital-Bruecke
// ===========================================================================

pub struct OrbitalBrueckeWorld {
    rng: FastRng,
    phases: [f64; 3],
    beat_phase: f64,
    air_bp_l: Biquad,
    air_bp_r: Biquad,
    air_hp_l: Biquad,
    air_hp_r: Biquad,
    air_lp_l: Biquad,
    air_lp_r: Biquad,
    fdn: FdnReverb,
    sr: u32,
}

impl OrbitalBrueckeWorld {
    pub fn new(sr: u32) -> Self {
        let mut air_bp_l = Biquad::new(sr);
        air_bp_l.configure(BiquadKind::BandPass, 700.0, 0.6, 0.0);
        let mut air_bp_r = Biquad::new(sr);
        air_bp_r.configure(BiquadKind::BandPass, 900.0, 0.6, 0.0);
        let mut air_hp_l = Biquad::new(sr);
        air_hp_l.configure(BiquadKind::HighPass, 350.0, 0.707, 0.0);
        let mut air_hp_r = Biquad::new(sr);
        air_hp_r.configure(BiquadKind::HighPass, 350.0, 0.707, 0.0);
        let mut air_lp_l = Biquad::new(sr);
        air_lp_l.configure(BiquadKind::LowPass, 1200.0, 0.707, 0.0);
        let mut air_lp_r = Biquad::new(sr);
        air_lp_r.configure(BiquadKind::LowPass, 1200.0, 0.707, 0.0);

        Self {
            rng: FastRng::new(0x4F52_4249),
            phases: [0.0; 3],
            beat_phase: 0.0,
            air_bp_l,
            air_bp_r,
            air_hp_l,
            air_hp_r,
            air_lp_l,
            air_lp_r,
            fdn: FdnReverb::new(sr, 0.86),
            sr,
        }
    }
}

impl World for OrbitalBrueckeWorld {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let sr = self.sr as f64;
        let freq = [40.0f64, 60.0, 80.0];
        for i in 0..out_l.len() {
            self.beat_phase += 0.15 / sr;
            if self.beat_phase >= 1.0 {
                self.beat_phase -= 1.0;
            }
            let beat = 0.5 + 0.5 * (2.0 * PI * self.beat_phase as f32).sin();

            let mut sub = 0.0f32;
            for k in 0..3 {
                self.phases[k] += freq[k] / sr;
                if self.phases[k] >= 1.0 {
                    self.phases[k] -= 1.0;
                }
                sub += (2.0 * PI * self.phases[k] as f32).sin() * (0.55 - 0.12 * k as f32);
            }
            sub *= 0.20 * (0.75 + 0.25 * beat);

            let a_l = self
                .air_lp_l
                .process(self.air_hp_l.process(self.air_bp_l.process(self.rng.next_f32())))
                * 0.035;
            let a_r = self
                .air_lp_r
                .process(self.air_hp_r.process(self.air_bp_r.process(self.rng.next_f32())))
                * 0.035;

            let bus_l = sub + a_l;
            let bus_r = sub + a_r;

            let wet = self.fdn.process((bus_l + bus_r) * 0.5);
            out_l[i] = bus_l + wet * 0.42;
            out_r[i] = bus_r + self.fdn.last_wet() * 0.42;
        }
    }

    fn reset(&mut self) {
        self.phases = [0.0; 3];
        self.fdn.reset();
    }
}

// ===========================================================================
// 5. Kristall-Dom
// ===========================================================================

const KD_SCALE: [f32; 7] = [261.63, 293.66, 329.63, 369.99, 391.99, 440.00, 493.88];

pub struct KristallDomWorld {
    phases: [f64; 7],
    env: [f32; 7],
    env_target: [f32; 7],
    env_rate: [f32; 7],
    rng: FastRng,
    event_cd: i64,
    fdn: FdnReverb,
    sr: u32,
}

impl KristallDomWorld {
    pub fn new(sr: u32) -> Self {
        Self {
            phases: [0.0; 7],
            env: [0.0; 7],
            env_target: [0.0; 7],
            env_rate: [0.0; 7],
            rng: FastRng::new(0x4B52_4953),
            event_cd: sr as i64,
            fdn: FdnReverb::new(sr, 0.93),
            sr,
        }
    }
}

impl World for KristallDomWorld {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let sr = self.sr as f32;
        for i in 0..out_l.len() {
            if self.event_cd > 0 {
                self.event_cd -= 1;
            }
            if self.event_cd == 0 {
                let v = self.rng.next_index(7);
                let dur = 4.0 + self.rng.next_uni() * 3.0;
                self.env_target[v] = 0.16 + self.rng.next_uni() * 0.10;
                self.env_rate[v] = 1.0 / (dur * sr);
                self.event_cd = (sr * (3.5 + self.rng.next_uni() * 4.5)) as i64;
            }

            let mut sum = 0.0f32;
            for v in 0..7 {
                if self.env[v] < self.env_target[v] {
                    self.env[v] = (self.env[v] + self.env_rate[v] * 1.4).min(self.env_target[v]);
                } else {
                    self.env[v] = (self.env[v] - self.env_rate[v] * 0.55).max(0.0);
                }
                if self.env[v] <= 0.0001 {
                    continue;
                }
                self.phases[v] += KD_SCALE[v] as f64 / self.sr as f64;
                if self.phases[v] >= 1.0 {
                    self.phases[v] -= 1.0;
                }
                let p = self.phases[v] as f32;
                let s = (2.0 * PI * p).sin();
                let s2 = (4.0 * PI * p).sin() * 0.18;
                sum += (s + s2) * self.env[v];
            }
            sum *= 0.55;

            let wet = self.fdn.process(sum);
            out_l[i] = sum * 0.55 + wet * 0.75;
            out_r[i] = sum * 0.55 + self.fdn.last_wet() * 0.75;
        }
    }

    fn reset(&mut self) {
        self.phases = [0.0; 7];
        self.env = [0.0; 7];
        self.env_target = [0.0; 7];
        self.event_cd = self.sr as i64;
        self.fdn.reset();
    }
}

// ===========================================================================
// 6. Analog-Tape-Kosmos
// ===========================================================================

const TK_CHORD: [f32; 9] = [
    87.31, 110.00, 130.81, 164.81, 146.83, 174.61, 220.00, 261.63, 329.63,
];
const TK_GAIN: [f32; 9] = [0.55, 0.45, 0.40, 0.35, 0.30, 0.28, 0.24, 0.20, 0.18];

fn triangle_from_phase(phase: f64) -> f32 {
    let p = phase - phase.floor();
    (4.0 * (p - 0.5).abs() - 1.0) as f32
}

pub struct TapeKosmosWorld {
    phases: [f64; 9],
    wow_phase: f64,
    flutter_phase: f64,
    rng: FastRng,
    hiss_lp: Biquad,
    hiss_hp: Biquad,
    warm_lp_l: Biquad,
    warm_lp_r: Biquad,
    fdn: FdnReverb,
    sr: u32,
}

impl TapeKosmosWorld {
    pub fn new(sr: u32) -> Self {
        let mut hiss_lp = Biquad::new(sr);
        hiss_lp.configure(BiquadKind::LowPass, 6200.0, 0.707, 0.0);
        let mut hiss_hp = Biquad::new(sr);
        hiss_hp.configure(BiquadKind::HighPass, 1200.0, 0.707, 0.0);
        let mut warm_lp_l = Biquad::new(sr);
        warm_lp_l.configure(BiquadKind::LowPass, 3400.0, 0.6, 0.0);
        let mut warm_lp_r = Biquad::new(sr);
        warm_lp_r.configure(BiquadKind::LowPass, 3400.0, 0.6, 0.0);

        Self {
            phases: [0.0; 9],
            wow_phase: 0.0,
            flutter_phase: 0.0,
            rng: FastRng::new(0x5441_5045),
            hiss_lp,
            hiss_hp,
            warm_lp_l,
            warm_lp_r,
            fdn: FdnReverb::new(sr, 0.86),
            sr,
        }
    }
}

impl World for TapeKosmosWorld {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let sr = self.sr as f64;
        for i in 0..out_l.len() {
            self.wow_phase += 0.35 / sr;
            self.flutter_phase += 5.2 / sr;
            if self.wow_phase >= 1.0 {
                self.wow_phase -= 1.0;
            }
            if self.flutter_phase >= 1.0 {
                self.flutter_phase -= 1.0;
            }

            let wow = (2.0 * PI * self.wow_phase as f32).sin() * 0.0042;
            let flutter = (2.0 * PI * self.flutter_phase as f32).sin() * 0.0011;
            let detune = 1.0 + wow + flutter;

            let mut sum = 0.0f32;
            for v in 0..9 {
                self.phases[v] += (TK_CHORD[v] * detune) as f64 / sr;
                if self.phases[v] >= 1.0 {
                    self.phases[v] -= 1.0;
                }
                sum += triangle_from_phase(self.phases[v]) * TK_GAIN[v];
            }
            sum *= 0.13;

            let sat = (sum * 1.6).tanh() * 0.62;
            let mut l = self.warm_lp_l.process(sat);
            let mut r = self.warm_lp_r.process(sat);

            let hiss = self.hiss_lp.process(self.hiss_hp.process(self.rng.next_f32())) * 0.012;
            l += hiss;
            r += hiss * 0.93;

            let wet = self.fdn.process((l + r) * 0.5);
            out_l[i] = l + wet * 0.30;
            out_r[i] = r + self.fdn.last_wet() * 0.30;
        }
    }

    fn reset(&mut self) {
        self.phases = [0.0; 9];
        self.wow_phase = 0.0;
        self.flutter_phase = 0.0;
        self.fdn.reset();
    }
}

// ===========================================================================
// 7. Nachtzug-Schlafwagen
// ===========================================================================

pub struct NachtzugWorld {
    rng: FastRng,
    rumble_lp_l: Biquad,
    rumble_lp_r: Biquad,
    wind_bp_l: Biquad,
    wind_bp_r: Biquad,
    clack_lp: Biquad,
    fdn: FdnReverb,
    clack_cd: i64,
    clack_env: f32,
    sr: u32,
}

impl NachtzugWorld {
    pub fn new(sr: u32) -> Self {
        let mut rumble_lp_l = Biquad::new(sr);
        rumble_lp_l.configure(BiquadKind::LowPass, 140.0, 0.75, 0.0);
        let mut rumble_lp_r = Biquad::new(sr);
        rumble_lp_r.configure(BiquadKind::LowPass, 135.0, 0.75, 0.0);
        let mut wind_bp_l = Biquad::new(sr);
        wind_bp_l.configure(BiquadKind::BandPass, 480.0, 0.5, 0.0);
        let mut wind_bp_r = Biquad::new(sr);
        wind_bp_r.configure(BiquadKind::BandPass, 560.0, 0.5, 0.0);
        let mut clack_lp = Biquad::new(sr);
        clack_lp.configure(BiquadKind::LowPass, 120.0, 0.9, 0.0);

        Self {
            rng: FastRng::new(0x5A55_5A5A),
            rumble_lp_l,
            rumble_lp_r,
            wind_bp_l,
            wind_bp_r,
            clack_lp,
            fdn: FdnReverb::new(sr, 0.76),
            clack_cd: sr as i64,
            clack_env: 0.0,
            sr,
        }
    }
}

impl World for NachtzugWorld {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let sr = self.sr as f32;
        for i in 0..out_l.len() {
            let n_l = self.rng.next_f32();
            let n_r = self.rng.next_f32();

            let rum_l = self.rumble_lp_l.process(n_l) * 0.50;
            let rum_r = self.rumble_lp_r.process(n_r) * 0.50;

            let wind_l = self.wind_bp_l.process(n_l) * 0.055;
            let wind_r = self.wind_bp_r.process(n_r) * 0.055;

            if self.clack_cd > 0 {
                self.clack_cd -= 1;
            }
            if self.clack_cd == 0 {
                self.clack_env = 0.42;
                self.clack_cd = (sr * (1.05 + self.rng.next_uni() * 0.35)) as i64;
            }
            let mut clack = 0.0f32;
            if self.clack_env > 0.0001 {
                clack = self.clack_lp.process(self.rng.next_f32() * self.clack_env) * 0.85;
                self.clack_env *= 0.9988;
            }

            let bus_l = rum_l + wind_l + clack;
            let bus_r = rum_r + wind_r + clack * 0.94;

            let wet = self.fdn.process((bus_l + bus_r) * 0.5);
            out_l[i] = bus_l + wet * 0.22;
            out_r[i] = bus_r + self.fdn.last_wet() * 0.22;
        }
    }

    fn reset(&mut self) {
        self.clack_cd = self.sr as i64;
        self.clack_env = 0.0;
        self.fdn.reset();
    }
}

// ===========================================================================
// 8. Gletscher-Hoehle
// ===========================================================================

const COMB_LEN: usize = 977;

pub struct GletscherHoehleWorld {
    rng: FastRng,
    comb_buf: Vec<f32>,
    comb_idx: usize,
    comb_fb: f32,
    wind_lp_l: Biquad,
    wind_lp_r: Biquad,
    wind_bp_l: Biquad,
    wind_bp_r: Biquad,
    fdn: FdnReverb,
    sub_phase: f64,
    sub_mod: f64,
    ping_cd: i64,
    ping_env: f32,
    ping_phase: f64,
    ping_freq: f32,
    sr: u32,
}

impl GletscherHoehleWorld {
    pub fn new(sr: u32) -> Self {
        let mut wind_lp_l = Biquad::new(sr);
        wind_lp_l.configure(BiquadKind::LowPass, 1400.0, 0.6, 0.0);
        let mut wind_lp_r = Biquad::new(sr);
        wind_lp_r.configure(BiquadKind::LowPass, 1400.0, 0.6, 0.0);
        let mut wind_bp_l = Biquad::new(sr);
        wind_bp_l.configure(BiquadKind::BandPass, 900.0, 0.7, 0.0);
        let mut wind_bp_r = Biquad::new(sr);
        wind_bp_r.configure(BiquadKind::BandPass, 1050.0, 0.7, 0.0);

        Self {
            rng: FastRng::new(0x474C_4554),
            comb_buf: vec![0.0; COMB_LEN],
            comb_idx: 0,
            comb_fb: 0.62,
            wind_lp_l,
            wind_lp_r,
            wind_bp_l,
            wind_bp_r,
            fdn: FdnReverb::new(sr, 0.92),
            sub_phase: 0.0,
            sub_mod: 0.0,
            ping_cd: sr as i64 * 4,
            ping_env: 0.0,
            ping_phase: 0.0,
            ping_freq: 1800.0,
            sr,
        }
    }
}

impl World for GletscherHoehleWorld {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let sr = self.sr as f64;
        for i in 0..out_l.len() {
            let comb = self.comb_buf[self.comb_idx];
            let fresh = self.rng.next_f32() * 0.4 + comb * self.comb_fb;
            self.comb_buf[self.comb_idx] = fresh;
            self.comb_idx += 1;
            if self.comb_idx >= COMB_LEN {
                self.comb_idx = 0;
            }

            let wind_l = self.wind_bp_l.process(self.wind_lp_l.process(fresh)) * 0.32;
            let wind_r = self.wind_bp_r.process(self.wind_lp_r.process(fresh)) * 0.30;

            self.sub_mod += 0.045 / sr;
            if self.sub_mod >= 1.0 {
                self.sub_mod -= 1.0;
            }
            let sub_amp = 0.5 + 0.5 * (2.0 * PI * self.sub_mod as f32).sin();

            self.sub_phase += (44.0 + 5.0 * sub_amp as f64) / sr;
            if self.sub_phase >= 1.0 {
                self.sub_phase -= 1.0;
            }
            let sub = (2.0 * PI * self.sub_phase as f32).sin() * 0.16 * sub_amp;

            if self.ping_cd > 0 {
                self.ping_cd -= 1;
            }
            if self.ping_cd == 0 {
                self.ping_env = 0.12 + self.rng.next_uni() * 0.08;
                self.ping_phase = 0.0;
                self.ping_freq = 1500.0 + self.rng.next_uni() * 1400.0;
                self.ping_cd = (sr * (6.0 + self.rng.next_uni() as f64 * 9.0)) as i64;
            }
            let mut ping = 0.0f32;
            if self.ping_env > 0.0001 {
                let m = (2.0 * PI * self.ping_phase as f32 * 1.41).sin() * 2.4;
                self.ping_phase += (self.ping_freq + m * 40.0) as f64 / sr;
                if self.ping_phase >= 1.0 {
                    self.ping_phase -= 1.0;
                }
                ping = (2.0 * PI * self.ping_phase as f32).sin() * self.ping_env;
                self.ping_env *= 0.9993;
            }

            let bus_l = wind_l + sub + ping;
            let bus_r = wind_r + sub + ping * 0.9;

            let wet = self.fdn.process((bus_l + bus_r) * 0.5);
            out_l[i] = bus_l + wet * 0.55;
            out_r[i] = bus_r + self.fdn.last_wet() * 0.55;
        }
    }

    fn reset(&mut self) {
        for v in self.comb_buf.iter_mut() {
            *v = 0.0;
        }
        self.comb_idx = 0;
        self.ping_env = 0.0;
        self.ping_cd = self.sr as i64 * 4;
        self.fdn.reset();
    }
}

// ===========================================================================
// 9. Nachtwald-Biotop
// ===========================================================================

pub struct NachtwaldWorld {
    rng: FastRng,
    leaf_bp_l: Biquad,
    leaf_bp_r: Biquad,
    leaf_lp_l: Biquad,
    leaf_lp_r: Biquad,
    fdn: FdnReverb,
    rustle_phase: f64,
    cricket_phase: f64,
    cricket_phase2: f64,
    cricket_am: f64,
    drop_cd: i64,
    drop_env: f32,
    drop_phase: f64,
    drop_freq: f32,
    sr: u32,
}

impl NachtwaldWorld {
    pub fn new(sr: u32) -> Self {
        let mut leaf_bp_l = Biquad::new(sr);
        leaf_bp_l.configure(BiquadKind::BandPass, 2400.0, 0.8, 0.0);
        let mut leaf_bp_r = Biquad::new(sr);
        leaf_bp_r.configure(BiquadKind::BandPass, 2800.0, 0.8, 0.0);
        let mut leaf_lp_l = Biquad::new(sr);
        leaf_lp_l.configure(BiquadKind::LowPass, 5200.0, 0.707, 0.0);
        let mut leaf_lp_r = Biquad::new(sr);
        leaf_lp_r.configure(BiquadKind::LowPass, 5200.0, 0.707, 0.0);

        Self {
            rng: FastRng::new(0x4E41_4348),
            leaf_bp_l,
            leaf_bp_r,
            leaf_lp_l,
            leaf_lp_r,
            fdn: FdnReverb::new(sr, 0.86),
            rustle_phase: 0.0,
            cricket_phase: 0.0,
            cricket_phase2: 0.0,
            cricket_am: 0.0,
            drop_cd: sr as i64 * 7,
            drop_env: 0.0,
            drop_phase: 0.0,
            drop_freq: 900.0,
            sr,
        }
    }
}

impl World for NachtwaldWorld {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let sr = self.sr as f64;
        for i in 0..out_l.len() {
            self.rustle_phase += 0.3 / sr;
            if self.rustle_phase >= 1.0 {
                self.rustle_phase -= 1.0;
            }
            let rustle = 0.6 + 0.4 * (2.0 * PI * self.rustle_phase as f32).sin();

            let leaf_l = self.leaf_lp_l.process(self.leaf_bp_l.process(self.rng.next_f32()))
                * 0.075
                * rustle;
            let leaf_r = self.leaf_lp_r.process(self.leaf_bp_r.process(self.rng.next_f32()))
                * 0.075
                * rustle;

            self.cricket_phase += 4200.0 / sr;
            self.cricket_phase2 += 4180.0 / sr;
            if self.cricket_phase >= 1.0 {
                self.cricket_phase -= 1.0;
            }
            if self.cricket_phase2 >= 1.0 {
                self.cricket_phase2 -= 1.0;
            }
            self.cricket_am += 23.0 / sr;
            if self.cricket_am >= 1.0 {
                self.cricket_am -= 1.0;
            }

            let am = 0.5 + 0.5 * (2.0 * PI * self.cricket_am as f32).sin();
            let fm = (4.0 * PI * self.cricket_phase2 as f32).sin() * 0.6;
            let cricket = ((2.0 * PI * self.cricket_phase as f32 + fm).sin()
                + (2.0 * PI * self.cricket_phase2 as f32).sin() * 0.5)
                * am
                * 0.0065;

            if self.drop_cd > 0 {
                self.drop_cd -= 1;
            }
            if self.drop_cd == 0 {
                self.drop_env = 0.10;
                self.drop_phase = 0.0;
                self.drop_freq = 700.0 + self.rng.next_uni() * 500.0;
                self.drop_cd = (sr * (9.0 + self.rng.next_uni() as f64 * 12.0)) as i64;
            }
            let mut drop = 0.0f32;
            if self.drop_env > 0.0001 {
                self.drop_phase += self.drop_freq as f64 / sr;
                if self.drop_phase >= 1.0 {
                    self.drop_phase -= 1.0;
                }
                self.drop_freq *= 0.99993;
                drop = (2.0 * PI * self.drop_phase as f32).sin() * self.drop_env;
                self.drop_env *= 0.9986;
            }

            let bus_l = leaf_l + cricket + drop;
            let bus_r = leaf_r + cricket * 0.94 + drop * 0.88;

            let wet = self.fdn.process((bus_l + bus_r) * 0.5);
            out_l[i] = bus_l + wet * 0.45;
            out_r[i] = bus_r + self.fdn.last_wet() * 0.45;
        }
    }

    fn reset(&mut self) {
        self.drop_env = 0.0;
        self.drop_cd = self.sr as i64 * 7;
        self.fdn.reset();
    }
}

// ===========================================================================
// 10. Gravitations-Horizont - Shepard-Oktav-Illusion
// ===========================================================================

const SH_LAYERS: usize = 6;
const SH_BASE_HZ: f32 = 55.0;
const SH_SWEEP_HZ: f32 = 1.0 / 24.0;

pub struct SingularitaetWorld {
    phases: [f64; SH_LAYERS],
    weights: [f32; SH_LAYERS],
    sweep: f32,
    fdn: FdnReverb,
    sr: u32,
}

impl SingularitaetWorld {
    pub fn new(sr: u32) -> Self {
        let mut w = Self {
            phases: [0.0; SH_LAYERS],
            weights: [0.0; SH_LAYERS],
            sweep: 0.0,
            fdn: FdnReverb::new(sr, 0.95),
            sr,
        };
        w.update_weights(0.0);
        w
    }

    fn update_weights(&mut self, s: f32) {
        let center = (SH_LAYERS - 1) as f32 * 0.5;
        let mut norm = 0.0f32;
        for k in 0..SH_LAYERS {
            let mut d = (k as f32 + s) - center;
            while d > SH_LAYERS as f32 / 2.0 {
                d -= SH_LAYERS as f32;
            }
            while d < -(SH_LAYERS as f32) / 2.0 {
                d += SH_LAYERS as f32;
            }
            let w = (-(d * d) / (2.0 * 1.15 * 1.15)).exp();
            self.weights[k] = w;
            norm += w;
        }
        if norm > 1e-6 {
            for k in 0..SH_LAYERS {
                self.weights[k] /= norm;
            }
        }
    }
}

impl World for SingularitaetWorld {
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let frames = out_l.len();
        self.sweep += (frames as f32 * SH_SWEEP_HZ) / self.sr as f32;
        if self.sweep >= 1.0 {
            self.sweep -= 1.0;
        }
        self.update_weights(self.sweep);

        for i in 0..frames {
            let mut sum = 0.0f32;
            for k in 0..SH_LAYERS {
                let f = SH_BASE_HZ * 2.0f32.powf(k as f32 + self.sweep);
                self.phases[k] += f as f64 / self.sr as f64;
                if self.phases[k] >= 1.0 {
                    self.phases[k] -= 1.0;
                }
                sum += (2.0 * PI * self.phases[k] as f32).sin() * self.weights[k];
            }
            sum *= 0.30;

            let wet = self.fdn.process(sum);
            out_l[i] = sum * 0.42 + wet * 0.85;
            out_r[i] = sum * 0.42 + self.fdn.last_wet() * 0.85;
        }
    }

    fn reset(&mut self) {
        self.phases = [0.0; SH_LAYERS];
        self.sweep = 0.0;
        self.fdn.reset();
    }
}

// ===========================================================================
// Steuerung - lock-frei ueber Atomics
// ===========================================================================

pub struct EngineControls {
    ambient_db_bits: AtomicU32,
    muted: AtomicBool,
    world: AtomicU32,
}

impl EngineControls {
    pub fn new(ambient_db: f32, world: AmbientWorld) -> Arc<Self> {
        Arc::new(Self {
            ambient_db_bits: AtomicU32::new(ambient_db.clamp(MIN_DB, MAX_DB).to_bits()),
            muted: AtomicBool::new(false),
            world: AtomicU32::new(world.index()),
        })
    }

    pub fn set_ambient_db(&self, db: f32) {
        let clamped = db.clamp(MIN_DB, MAX_DB);
        self.ambient_db_bits.store(clamped.to_bits(), Ordering::Relaxed);
        self.muted.store(clamped <= MIN_DB, Ordering::Relaxed);
    }

    pub fn ambient_db(&self) -> f32 {
        f32::from_bits(self.ambient_db_bits.load(Ordering::Relaxed))
    }

    pub fn set_ambient_gain(&self, linear: f32) {
        let g = linear.clamp(0.0, 2.0);
        let db = if g <= 0.0 { MIN_DB } else { lin_to_db(g) };
        self.ambient_db_bits.store(db.to_bits(), Ordering::Relaxed);
        self.muted.store(g <= 0.0, Ordering::Relaxed);
    }

    pub fn set_muted(&self, m: bool) {
        self.muted.store(m, Ordering::Relaxed);
    }

    pub fn muted(&self) -> bool {
        self.muted.load(Ordering::Relaxed)
    }

    pub fn set_world(&self, w: AmbientWorld) {
        self.world.store(w.index(), Ordering::Relaxed);
    }

    pub fn world(&self) -> AmbientWorld {
        AmbientWorld::from_index(self.world.load(Ordering::Relaxed))
    }

    /// Linearer Zielpegel unter Beruecksichtigung von Mute und -60-dB-Grenze.
    pub fn target_gain_lin(&self) -> f32 {
        if self.muted() {
            return 0.0;
        }
        let db = self.ambient_db();
        if db <= MIN_DB {
            0.0
        } else {
            db_to_lin(db)
        }
    }
}

// ===========================================================================
// Engine
// ===========================================================================

pub struct AmbientEngine {
    controls: Arc<EngineControls>,
    worlds: Vec<Box<dyn World>>,
    bus_peaking_l: Biquad,
    bus_peaking_r: Biquad,
    bus_hp_l: Biquad,
    bus_hp_r: Biquad,
    bus_lp_l: Biquad,
    bus_lp_r: Biquad,
    gain_smoother: OnePoleSmoother,
    fade_l: Vec<f32>,
    fade_r: Vec<f32>,
    cur_l: Vec<f32>,
    cur_r: Vec<f32>,
    fade_pos: usize,
    fade_active: bool,
    fade_from: usize,
    current: usize,
}

impl AmbientEngine {
    pub fn new(controls: Arc<EngineControls>) -> Self {
        let mut bus_peaking_l = Biquad::new(SR);
        bus_peaking_l.configure(BiquadKind::PeakingEq, 250.0, 1.0, -3.0);
        let mut bus_peaking_r = Biquad::new(SR);
        bus_peaking_r.configure(BiquadKind::PeakingEq, 250.0, 1.0, -3.0);
        let mut bus_hp_l = Biquad::new(SR);
        bus_hp_l.configure(BiquadKind::HighPass, 18.0, 0.707, 0.0);
        let mut bus_hp_r = Biquad::new(SR);
        bus_hp_r.configure(BiquadKind::HighPass, 18.0, 0.707, 0.0);
        let mut bus_lp_l = Biquad::new(SR);
        bus_lp_l.configure(BiquadKind::LowPass, 7000.0, 0.707, 0.0);
        let mut bus_lp_r = Biquad::new(SR);
        bus_lp_r.configure(BiquadKind::LowPass, 7000.0, 0.707, 0.0);

        let mut gain_smoother = OnePoleSmoother::new(SR, 20.0);
        gain_smoother.snap_to(controls.target_gain_lin());

        let worlds: Vec<Box<dyn World>> = vec![
            Box::new(AuroraChorWorld::new(SR)),
            Box::new(NeonMegacityWorld::new(SR)),
            Box::new(TiefseeAbyssWorld::new(SR)),
            Box::new(OrbitalBrueckeWorld::new(SR)),
            Box::new(KristallDomWorld::new(SR)),
            Box::new(TapeKosmosWorld::new(SR)),
            Box::new(NachtzugWorld::new(SR)),
            Box::new(GletscherHoehleWorld::new(SR)),
            Box::new(NachtwaldWorld::new(SR)),
            Box::new(SingularitaetWorld::new(SR)),
        ];

        let current = controls.world().index() as usize;

        Self {
            controls,
            worlds,
            bus_peaking_l,
            bus_peaking_r,
            bus_hp_l,
            bus_hp_r,
            bus_lp_l,
            bus_lp_r,
            gain_smoother,
            fade_l: vec![0.0; CHUNK],
            fade_r: vec![0.0; CHUNK],
            cur_l: vec![0.0; CHUNK],
            cur_r: vec![0.0; CHUNK],
            fade_pos: 0,
            fade_active: false,
            fade_from: current,
            current,
        }
    }

    pub fn controls(&self) -> Arc<EngineControls> {
        Arc::clone(&self.controls)
    }

    pub fn current_world(&self) -> AmbientWorld {
        AmbientWorld::from_index(self.current as u32)
    }

    /// Rendert einen Block. `out_l`/`out_r` muessen gleich lang sein.
    /// Allokationsfrei und ohne Locks.
    pub fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let frames = out_l.len().min(out_r.len()).min(CHUNK);
        if frames == 0 {
            return;
        }

        // --- Weltwechsel abholen ---
        let requested = self.controls.world().index() as usize;
        if requested != self.current {
            self.fade_from = self.current;
            self.current = requested;
            self.worlds[self.current].reset();
            self.fade_pos = 0;
            self.fade_active = true;
        }

        // --- Ambient rendern ---
        let norm_from = WORLD_NORM[self.fade_from];
        let norm_cur = WORLD_NORM[self.current];

        if self.fade_active {
            let t = (self.fade_pos as f32 / FADE_FRAMES as f32).clamp(0.0, 1.0);
            let w_old = (t * PI / 2.0).cos();
            let w_new = (t * PI / 2.0).sin();

            self.worlds[self.fade_from]
                .render(&mut self.fade_l[..frames], &mut self.fade_r[..frames]);
            self.worlds[self.current]
                .render(&mut self.cur_l[..frames], &mut self.cur_r[..frames]);

            for i in 0..frames {
                out_l[i] = self.fade_l[i] * norm_from * w_old + self.cur_l[i] * norm_cur * w_new;
                out_r[i] = self.fade_r[i] * norm_from * w_old + self.cur_r[i] * norm_cur * w_new;
            }

            self.fade_pos += frames;
            if self.fade_pos >= FADE_FRAMES {
                self.fade_active = false;
                self.fade_pos = 0;
                let from = self.fade_from;
                self.worlds[from].reset();
            }
        } else {
            self.worlds[self.current]
                .render(&mut self.fade_l[..frames], &mut self.fade_r[..frames]);
            for i in 0..frames {
                out_l[i] = self.fade_l[i] * norm_cur;
                out_r[i] = self.fade_r[i] * norm_cur;
            }
        }

        // --- Headroom-Bus, Pegel, Soft-Clipping ---
        let target = self.controls.target_gain_lin();
        for i in 0..frames {
            let mut l = out_l[i];
            let mut r = out_r[i];

            l = self.bus_peaking_l.process(l);
            r = self.bus_peaking_r.process(r);
            l = self.bus_hp_l.process(l);
            r = self.bus_hp_r.process(r);
            l = self.bus_lp_l.process(l);
            r = self.bus_lp_r.process(r);

            self.gain_smoother.target = target;
            let g = self.gain_smoother.next();

            out_l[i] = soft_clip(l * g);
            out_r[i] = soft_clip(r * g);
        }
    }

    /// Mischt Entrainment und Ambient vollstaendig getrennt und wendet den
    /// Master-Pegel an. Ambient wird intern gerendert, Entrainment kommt von
    /// aussen. Entrainment- und Ambient-Pegel bleiben unabhaengig.
    pub fn mix_with_entrainment(
        &mut self,
        ent_l: &[f32],
        ent_r: &[f32],
        ent_gain: f32,
        master_gain: f32,
        out_l: &mut [f32],
        out_r: &mut [f32],
    ) {
        self.render(out_l, out_r);

        let eg = ent_gain.clamp(0.0, 2.0);
        let mg = master_gain.clamp(0.0, 2.0);
        let n = out_l.len().min(ent_l.len()).min(ent_r.len());

        for i in 0..n {
            out_l[i] = soft_clip((ent_l[i] * eg + out_l[i]) * mg);
            out_r[i] = soft_clip((ent_r[i] * eg + out_r[i]) * mg);
        }
    }

    /// Rendert den reinen Ambient-Anteil (bereits mit Headroom-Bus und Pegel).
    pub fn render_ambient_buffer(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        self.render(out_l, out_r);
    }
}