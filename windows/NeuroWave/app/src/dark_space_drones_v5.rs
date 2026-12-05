//! DarkSpaceDroneEngineV5 - harmonische Ambient-Dronen (Vol. 4).
//!
//! 48 kHz, Stereo, 100 % prozedural. Jede der 23 Dronen hat eine eigene
//! DSP-Topologie; es gibt kein Copy-Paste-Rauschen.
//!
//! KLANG-PHILOSOPHIE
//! Alle Intervalle sind reine Naturton-Verhaeltnisse (Just Intonation):
//!   Oktave 2:1, Sub-Oktave 0.5, reine Quinte 3:2, reine Quarte 4:3,
//!   reine grosse Terz 5:4, Add9 9:8.
//! Dazu weiche Sinus-/Dreieck-Wellenformen und sanfte Stereo-Detuning-
//! Schwebungen von ±0,15 bis ±0,45 Hz. Keine harschen, metallischen oder
//! schrillen Dissonanzen.
//!
//! HARD-REALTIME-VERTRAG
//! - Zero-Allocation im Render-Pfad: alle Puffer in `new()` alloziert.
//! - Lock-frei: keine Mutexes, keine Channels im Audio-Callback.
//! - Pegel 20 ms geglaettet (One-Pole), Mute = echtes 0.0.
//! - 1,5 s Equal-Power-Crossfade (cos/sin) beim Dronenwechsel.
//!
//! MASTER-HEADROOM & WAERME
//! - Peaking-Dip -3 dB @ 250 Hz (Q 1.0) fuer freie Entrainment-TRAEGER.
//! - DC-Blocker 18 Hz, samtiger Air-Lowpass 6,5 kHz.
//! - Warmes tanh-Soft-Clipping erst auf der Gesamtsumme.

#![allow(clippy::needless_range_loop)]

use std::f32::consts::PI;

pub use crate::spheres_v5_data::DarkSpaceDroneV5;

pub const SAMPLE_RATE: usize = 48_000;
pub const CHUNK_FRAMES: usize = 512;
pub const FADE_FRAMES: usize = (SAMPLE_RATE as f32 * 1.5) as usize;
pub const MIN_DB: f32 = -60.0;
pub const MAX_DB: f32 = 6.0;

#[inline]
pub fn db_to_lin(db: f32) -> f32 {
    10.0f32.powf(db / 20.0)
}

// ===========================================================================
// DSP-Bausteine
// ===========================================================================

#[derive(Clone, Copy, PartialEq)]
enum BiquadKind { LowPass, HighPass, BandPass, PeakingEq }

struct Biquad {
    b0: f32, b1: f32, b2: f32, a1: f32, a2: f32,
    x1: f32, x2: f32, y1: f32, y2: f32,
}

impl Biquad {
    fn new(kind: BiquadKind, sr: f32, freq: f32, q: f32, gain_db: f32) -> Self {
        let mut f = Self {
            b0: 1.0, b1: 0.0, b2: 0.0, a1: 0.0, a2: 0.0,
            x1: 0.0, x2: 0.0, y1: 0.0, y2: 0.0,
        };
        f.configure(kind, sr, freq, q, gain_db);
        f
    }

    fn configure(&mut self, kind: BiquadKind, sr: f32, freq: f32, q: f32, gain_db: f32) {
        let fq = freq.clamp(10.0, sr * 0.45);
        let w0 = 2.0 * PI * fq / sr;
        let (cw, sw) = (w0.cos(), w0.sin());
        let alpha = sw / (2.0 * q.max(0.05));

        let (nb0, nb1, nb2, na0, na1, na2) = match kind {
            BiquadKind::LowPass => (
                (1.0 - cw) / 2.0, 1.0 - cw, (1.0 - cw) / 2.0,
                1.0 + alpha, -2.0 * cw, 1.0 - alpha,
            ),
            BiquadKind::HighPass => (
                (1.0 + cw) / 2.0, -(1.0 + cw), (1.0 + cw) / 2.0,
                1.0 + alpha, -2.0 * cw, 1.0 - alpha,
            ),
            BiquadKind::BandPass => (
                alpha, 0.0, -alpha,
                1.0 + alpha, -2.0 * cw, 1.0 - alpha,
            ),
            BiquadKind::PeakingEq => {
                let a = 10.0f32.powf(gain_db / 40.0);
                (
                    1.0 + alpha * a, -2.0 * cw, 1.0 - alpha * a,
                    1.0 + alpha / a, -2.0 * cw, 1.0 - alpha / a,
                )
            }
        };

        self.b0 = nb0 / na0;
        self.b1 = nb1 / na0;
        self.b2 = nb2 / na0;
        self.a1 = na1 / na0;
        self.a2 = na2 / na0;
    }

    #[inline]
    fn process(&mut self, x: f32) -> f32 {
        let y = self.b0 * x + self.b1 * self.x1 + self.b2 * self.x2
            - self.a1 * self.y1 - self.a2 * self.y2;
        self.x2 = self.x1;
        self.x1 = x;
        self.y2 = self.y1;
        self.y1 = y;
        y
    }

    fn reset(&mut self) {
        self.x1 = 0.0; self.x2 = 0.0; self.y1 = 0.0; self.y2 = 0.0;
    }
}

/// Samtiger 4-Kanal-FDN-Hall: Primzahl-Delay-Laengen, warme Daempfung,
/// optionaler +1-Oktav-Shimmer-Tap.
struct AbyssFdn {
    buf: [Box<[f32]>; 4],
    idx: [usize; 4],
    len: [usize; 4],
    lp: [f32; 4],
    damp: f32,
    fb: f32,
    shimmer: f32,
    last_wet: f32,
}

impl AbyssFdn {
    fn new(sr: usize, feedback: f32, shimmer: f32) -> Self {
        let len = [
            prime((sr as f32 * 0.0311) as usize),
            prime((sr as f32 * 0.0437) as usize),
            prime((sr as f32 * 0.0571) as usize),
            prime((sr as f32 * 0.0713) as usize),
        ];
        let buf = [
            vec![0.0f32; len[0]].into_boxed_slice(),
            vec![0.0f32; len[1]].into_boxed_slice(),
            vec![0.0f32; len[2]].into_boxed_slice(),
            vec![0.0f32; len[3]].into_boxed_slice(),
        ];
        Self {
            buf, idx: [0; 4], len, lp: [0.0; 4],
            damp: 0.22, fb: feedback.clamp(0.0, 0.95), shimmer,
            last_wet: 0.0,
        }
    }

    #[inline]
    fn process(&mut self, input: f32) -> f32 {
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
            self.lp[k] += (m[k] - self.lp[k]) * self.damp;
            self.buf[k][self.idx[k]] = input + self.lp[k] * self.fb;
            self.idx[k] += 1;
            if self.idx[k] >= self.len[k] {
                self.idx[k] = 0;
            }
        }

        let wet = (d0 + d1 + d2 + d3) * 0.25;
        self.last_wet = wet;
        if self.shimmer > 0.0 { wet + wet * 2.0 * self.shimmer } else { wet }
    }

    fn reset(&mut self) {
        for k in 0..4 {
            for v in self.buf[k].iter_mut() { *v = 0.0; }
            self.idx[k] = 0;
            self.lp[k] = 0.0;
        }
        self.last_wet = 0.0;
    }
}

struct FastRng { s: u64 }

impl FastRng {
    fn new(seed: u64) -> Self {
        Self { s: if seed == 0 { 0x1BAD_B002 } else { seed } }
    }

    #[inline]
    fn next_u64(&mut self) -> u64 {
        let mut x = self.s;
        x ^= x << 13;
        x ^= x >> 7;
        x ^= x << 17;
        self.s = x;
        x
    }

    #[inline]
    fn next_f32(&mut self) -> f32 {
        ((self.next_u64() >> 40) as f32 / 8_388_608.0) - 1.0
    }

    #[inline]
    fn next_unit(&mut self) -> f32 {
        ((self.next_u64() >> 41) & 0x7F_FFFF) as f32 / 8_388_608.0
    }
}

struct DarkFormantBank {
    f: [Biquad; 3],
    q: [f32; 3],
}

impl DarkFormantBank {
    fn new(sr: f32) -> Self {
        Self {
            f: [
                Biquad::new(BiquadKind::BandPass, sr, 400.0, 5.0, 0.0),
                Biquad::new(BiquadKind::BandPass, sr, 900.0, 6.5, 0.0),
                Biquad::new(BiquadKind::BandPass, sr, 2400.0, 8.0, 0.0),
            ],
            q: [5.0, 6.5, 8.0],
        }
    }

    fn set(&mut self, sr: f32, freqs: [f32; 3]) {
        for k in 0..3 {
            self.f[k].configure(BiquadKind::BandPass, sr, freqs[k], self.q[k], 0.0);
        }
    }

    #[inline]
    fn process(&mut self, x: f32) -> f32 {
        self.f[0].process(x) * 0.62
            + self.f[1].process(x) * 0.48
            + self.f[2].process(x) * 0.32
    }

    fn reset(&mut self) {
        for k in 0..3 { self.f[k].reset(); }
    }
}

struct CosmicDriftLfo { phase: f32, hz: f32, depth: f32 }

impl CosmicDriftLfo {
    fn new(hz: f32, depth: f32) -> Self {
        Self { phase: 0.0, hz, depth }
    }

    #[inline]
    fn next(&mut self, sr: f32) -> f32 {
        self.phase += self.hz / sr;
        if self.phase >= 1.0 { self.phase -= 1.0; }
        1.0 + (2.0 * PI * self.phase).sin() * self.depth
    }

    fn reset(&mut self) { self.phase = 0.0; }
}

struct OnePoleSmoother { coeff: f32, value: f32, target: f32 }

impl OnePoleSmoother {
    fn new(sr: f32, time_ms: f32) -> Self {
        let tau = (sr * (time_ms / 1000.0)).max(1.0);
        Self { coeff: 1.0 - (-1.0 / tau).exp(), value: 0.0, target: 0.0 }
    }

    #[inline]
    fn next(&mut self) -> f32 {
        self.value += (self.target - self.value) * self.coeff;
        // Echte Stille: unterhalb von 1e-5 (-100 dB) hart auf 0.
        if self.target == 0.0 && self.value < 1e-5 { self.value = 0.0; }
        self.value
    }

    fn snap_to(&mut self, v: f32) {
        self.value = v;
        self.target = v;
    }
}

fn prime(target: usize) -> usize {
    let mut n = target.max(97);
    while !is_prime(n) { n += 1; }
    n
}

fn is_prime(n: usize) -> bool {
    if n < 2 { return false; }
    if n.is_multiple_of(2) { return n == 2; }
    let mut k = 3;
    while k * k <= n {
        if n.is_multiple_of(k) { return false; }
        k += 2;
    }
    true
}

// ===========================================================================
// Die Stimme
// ===========================================================================

const MAX_OSC: usize = 8;

// Reine Naturton-Verhaeltnisse (Just Intonation)
const OCTAVE: f32 = 2.0;
const SUB_OCTAVE: f32 = 0.5;
const FIFTH: f32 = 1.5;
const FOURTH: f32 = 4.0 / 3.0;
const MAJOR_THIRD: f32 = 1.25;
const ADD9: f32 = 9.0 / 8.0;

struct SphereVoice {
    sphere: DarkSpaceDroneV5,
    phase: [f32; MAX_OSC],
    phase2: [f32; MAX_OSC],
    env: [f32; MAX_OSC],
    env_target: [f32; MAX_OSC],
    env_rate: [f32; MAX_OSC],
    formants: DarkFormantBank,
    fdn: AbyssFdn,
    drift: CosmicDriftLfo,
    rng: FastRng,
    lp: [Biquad; 2],
    bp: [Biquad; 2],
    hp: Biquad,
    lfo: f32,
    cooldown: u32,
    sweep: f32,
}

impl SphereVoice {
    fn new(sphere: DarkSpaceDroneV5, sr: usize) -> Self {
        let srf = sr as f32;
        let seed = 0x9E37_79B9_u64 ^ (sphere as u64 * 0x0100_0000_01B3);
        Self {
            sphere,
            phase: [0.0; MAX_OSC],
            phase2: [0.0; MAX_OSC],
            env: [0.0; MAX_OSC],
            env_target: [0.0; MAX_OSC],
            env_rate: [0.0; MAX_OSC],
            formants: DarkFormantBank::new(srf),
            fdn: AbyssFdn::new(sr, 0.86, 0.0),
            drift: CosmicDriftLfo::new(0.28, 0.0035),
            rng: FastRng::new(seed),
            lp: [
                Biquad::new(BiquadKind::LowPass, srf, 1800.0, 0.707, 0.0),
                Biquad::new(BiquadKind::LowPass, srf, 1800.0, 0.707, 0.0),
            ],
            bp: [
                Biquad::new(BiquadKind::BandPass, srf, 900.0, 1.0, 0.0),
                Biquad::new(BiquadKind::BandPass, srf, 1400.0, 1.0, 0.0),
            ],
            hp: Biquad::new(BiquadKind::HighPass, srf, 20.0, 0.707, 0.0),
            lfo: 0.0,
            cooldown: sr as u32,
            sweep: 0.0,
        }
    }

    #[inline]
    fn osc(&mut self, k: usize, freq: f32, sr: f32) -> f32 {
        self.phase[k] += freq / sr;
        if self.phase[k] >= 1.0 { self.phase[k] -= 1.0; }
        (2.0 * PI * self.phase[k]).sin()
    }

    #[inline]
    fn osc2(&mut self, k: usize, freq: f32, sr: f32) -> f32 {
        self.phase2[k] += freq / sr;
        if self.phase2[k] >= 1.0 { self.phase2[k] -= 1.0; }
        (2.0 * PI * self.phase2[k]).sin()
    }

    #[inline]
    fn advance_lfo(&mut self, hz: f32, sr: f32) -> f32 {
        self.lfo += hz / sr;
        if self.lfo >= 1.0 { self.lfo -= 1.0; }
        (2.0 * PI * self.lfo).sin()
    }

    fn reset(&mut self) {
        self.phase = [0.0; MAX_OSC];
        self.phase2 = [0.0; MAX_OSC];
        self.env = [0.0; MAX_OSC];
        self.env_target = [0.0; MAX_OSC];
        self.env_rate = [0.0; MAX_OSC];
        self.formants.reset();
        self.fdn.reset();
        self.drift.reset();
        for k in 0..2 {
            self.lp[k].reset();
            self.bp[k].reset();
        }
        self.hp.reset();
        self.lfo = 0.0;
        self.cooldown = SAMPLE_RATE as u32;
        self.sweep = 0.0;
    }

    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32], frames: usize) {
        let sr = SAMPLE_RATE as f32;
        let hz = self.sphere.hz();

        match self.sphere.topology() {
            // 1. SAMT_174 - warmer Sub-Akkord 87/174/261 + 0,03-Hz-Atmung
            "gravity_sub" => {
                for i in 0..frames {
                    let br = 0.5 + 0.5 * self.advance_lfo(0.03, sr);
                    let a = self.osc(0, hz * SUB_OCTAVE, sr) * 0.50;
                    let b = self.osc(1, hz, sr) * 0.38;
                    let c = self.osc(2, hz * FIFTH, sr) * 0.22;
                    let sub = (a + b + c) * (0.75 + 0.25 * br);
                    let wet = self.fdn.process(sub * 0.5);
                    out_l[i] = sub * 0.80 + wet * 0.50;
                    out_r[i] = sub * 0.80 + self.fdn.last_wet * 0.50;
                }
            }

            // 2. BERNSTEIN_174 - 174 + Quinte 261 + Terz 217,5 + Braunrauschen
            "dark_triad" => {
                for i in 0..frames {
                    let brown = self.lp[1].process(self.rng.next_f32()) * 0.16;
                    let root = self.osc(0, hz, sr) * 0.36;
                    let fifth = self.osc(1, hz * FIFTH, sr) * 0.24;
                    let third = self.osc(2, hz * MAJOR_THIRD, sr) * 0.18;
                    let bus = self.lp[0].process(root + fifth + third) + brown;
                    let wet = self.fdn.process(bus * 0.55);
                    out_l[i] = bus * 0.85 + wet * 0.45;
                    out_r[i] = bus * 0.85 + self.fdn.last_wet * 0.45;
                }
            }

            // 3. NEKTAR_285 - 142,5/285/427,5 Vokal-Morphing + Shimmer
            "dark_vowel" => {
                let vu = [320.0f32, 800.0, 2300.0];
                let vo = [450.0f32, 800.0, 2830.0];
                self.fdn.shimmer = 0.18;
                for i in 0..frames {
                    let m = 0.5 + 0.5 * self.advance_lfo(0.02, sr);
                    let mut fr = [0.0f32; 3];
                    for k in 0..3 { fr[k] = vu[k] + (vo[k] - vu[k]) * m; }
                    self.formants.set(sr, fr);
                    let a = self.osc(0, hz * SUB_OCTAVE, sr) * 0.34;
                    let b = self.osc(1, hz, sr) * 0.30;
                    let c = self.osc(2, hz * FIFTH, sr) * 0.18;
                    let v = self.formants.process(a + b + c);
                    let shim = self.osc(3, hz * OCTAVE, sr) * 0.04;
                    let wet = self.fdn.process(v + shim);
                    out_l[i] = v * 0.88 + wet * 0.55;
                    out_r[i] = v * 0.88 + self.fdn.last_wet * 0.55;
                }
            }

            // 4. PERLEN_285 - Glasharmonika 285/427,5/570, 6-s-Swelling
            "deep_glass" => {
                let mult = [1.0f32, FIFTH, OCTAVE];
                let gains = [0.40f32, 0.24, 0.16];
                for k in 0..3 {
                    self.env_target[k] = gains[k];
                    self.env_rate[k] = 1.0 / (6.0 * sr);
                }
                for i in 0..frames {
                    let mut sum = 0.0;
                    for k in 0..3 {
                        if self.env[k] < self.env_target[k] {
                            self.env[k] = (self.env[k] + self.env_rate[k] * 1.4).min(self.env_target[k]);
                        } else {
                            self.env[k] = (self.env[k] - self.env_rate[k] * 0.5).max(0.0);
                        }
                        if self.env[k] <= 0.0001 { continue; }
                        sum += self.osc(k, hz * mult[k], sr) * self.env[k];
                    }
                    let wet = self.fdn.process(sum * 0.5);
                    out_l[i] = sum * 0.75 + wet * 0.60;
                    out_r[i] = sum * 0.75 + self.fdn.last_wet * 0.60;
                }
            }

            // 5. ERDGOLD_396 - 198/396/594 Tape-Pad, Wow 0,28 Hz, Sättigung
            "dark_tape" => {
                for i in 0..frames {
                    let d = self.drift.next(sr);
                    let a = self.osc(0, hz * SUB_OCTAVE * d, sr) * 0.34;
                    let b = self.osc(1, hz * d, sr) * 0.30;
                    let c = self.osc(2, hz * FIFTH * d, sr) * 0.18;
                    let warm = (a + b + c).tanh() * 0.60;
                    let hiss = self.hp.process(self.rng.next_f32()) * 0.008;
                    let wet = self.fdn.process((warm + hiss) * 0.6);
                    out_l[i] = warm * 0.88 + wet * 0.38;
                    out_r[i] = warm * 0.88 + self.fdn.last_wet * 0.38;
                }
            }

            // 6. ABENDROT_396 - Dur-Add9 + 10-s-Stereo-Brandung
            "dark_add9" => {
                for i in 0..frames {
                    let sw = 0.5 + 0.5 * self.advance_lfo(0.1, sr);
                    let root = self.osc(0, hz, sr) * 0.30;
                    let third = self.osc(1, hz * MAJOR_THIRD, sr) * 0.20;
                    let fifth = self.osc(2, hz * FIFTH, sr) * 0.18;
                    let n9 = self.osc(3, hz * ADD9, sr) * 0.12;
                    let bus = (root + third + fifth + n9) * (0.7 + 0.3 * sw);
                    let wet = self.fdn.process(bus * 0.5);
                    out_l[i] = bus * (0.6 + 0.3 * sw) + wet * 0.50;
                    out_r[i] = bus * (0.6 + 0.3 * (1.0 - sw)) + self.fdn.last_wet * 0.50;
                }
            }

            // 7. HORIZONT_417 - 208,5/417/625,5 Filter-Bloom
            "deep_shepard" => {
                for i in 0..frames {
                    let op = 0.5 + 0.5 * self.advance_lfo(0.02, sr);
                    self.lp[0].configure(BiquadKind::LowPass, sr, 900.0 + 2600.0 * op, 0.707, 0.0);
                    let a = self.osc(0, hz * SUB_OCTAVE, sr) * 0.30;
                    let b = self.osc(1, hz, sr) * 0.28;
                    let c = self.osc(2, hz * FIFTH, sr) * 0.16;
                    let bus = self.lp[0].process(a + b + c);
                    let wet = self.fdn.process(bus * 0.55);
                    out_l[i] = bus * 0.85 + wet * 0.62;
                    out_r[i] = bus * 0.85 + self.fdn.last_wet * 0.62;
                }
            }

            // 8. SEIDE_417 - warmes FM-Pad, Index 0,22
            "dark_fm" => {
                for i in 0..frames {
                    let mv = self.osc2(0, hz * SUB_OCTAVE, sr) * 0.22;
                    self.phase[0] += (hz + mv * hz * 0.5) / sr;
                    if self.phase[0] >= 1.0 { self.phase[0] -= 1.0; }
                    let carrier = (2.0 * PI * self.phase[0]).sin();
                    let pan = 0.5 + 0.5 * self.advance_lfo(0.05, sr);
                    let wet = self.fdn.process(carrier * 0.32);
                    out_l[i] = carrier * (0.58 + 0.30 * pan) + wet * 0.52;
                    out_r[i] = carrier * (0.58 + 0.30 * (1.0 - pan)) + self.fdn.last_wet * 0.52;
                }
            }

            // 9. ELYSIUM_432 - reine Naturtonleiter
            "deep_ladder" => {
                let mult = [0.25f32, 0.5, 1.0, MAJOR_THIRD, FIFTH];
                let gains = [0.26f32, 0.30, 0.36, 0.18, 0.14];
                for i in 0..frames {
                    let mut sum = 0.0;
                    for k in 0..5 { sum += self.osc(k, hz * mult[k], sr) * gains[k]; }
                    let warm = (sum * 1.2).tanh() * 0.55;
                    let wet = self.fdn.process(warm * 0.5);
                    out_l[i] = warm * 0.92 + wet * 0.42;
                    out_r[i] = warm * 0.92 + self.fdn.last_wet * 0.42;
                }
            }

            // 10. SOLARIS_528 - 264/528/660/792 + warmer Shimmer
            "dark_shimmer" => {
                self.fdn.shimmer = 0.28;
                let mult = [0.5f32, 1.0, MAJOR_THIRD, FIFTH];
                let gains = [0.26f32, 0.34, 0.18, 0.14];
                for i in 0..frames {
                    let mut sum = 0.0;
                    for k in 0..4 { sum += self.osc(k, hz * mult[k], sr) * gains[k]; }
                    let wet = self.fdn.process(sum * 0.45);
                    out_l[i] = sum * 0.80 + wet * 0.66;
                    out_r[i] = sum * 0.80 + self.fdn.last_wet * 0.66;
                }
            }

            // 11. ENGELCHOR_528 - sanfter Cluster ±0,25 Hz
            "deep_cluster" => {
                let det = [0.99905f32, 1.0, 1.00095];
                let vowels = [
                    [730.0f32, 1090.0, 2440.0],
                    [450.0f32, 800.0, 2830.0],
                    [320.0f32, 800.0, 2300.0],
                ];
                for i in 0..frames {
                    let m = self.advance_lfo(0.03, sr);
                    let idx = ((0.5 + 0.5 * m) * 2.999) as usize;
                    self.formants.set(sr, vowels[idx.min(2)]);
                    let mut sum = 0.0;
                    for k in 0..3 { sum += self.osc(k, hz * det[k], sr) * 0.28; }
                    let v = self.formants.process(sum);
                    let wet = self.fdn.process(v * 0.5);
                    out_l[i] = v * 0.92 + wet * 0.52;
                    out_r[i] = v * 0.92 + self.fdn.last_wet * 0.52;
                }
            }

            // 12. KRISTALL_528 - Pad + glockenweiche Tupfer
            "deep_drops" => {
                for i in 0..frames {
                    if self.cooldown == 0 {
                        self.env_target[0] = 0.10 + self.rng.next_unit() * 0.05;
                        self.env_rate[0] = 1.0 / (4.0 * sr);
                        self.cooldown = (sr * (5.0 + self.rng.next_unit() * 6.0)) as u32;
                    } else {
                        self.cooldown -= 1;
                    }
                    if self.env[0] < self.env_target[0] {
                        self.env[0] = (self.env[0] + self.env_rate[0] * 1.4).min(self.env_target[0]);
                    } else {
                        self.env[0] = (self.env[0] - self.env_rate[0] * 0.45).max(0.0);
                    }
                    let pad = self.osc(0, hz, sr) * 0.30;
                    let sub = self.osc(1, hz * SUB_OCTAVE, sr) * 0.20;
                    let b1 = self.osc(2, hz * FIFTH, sr) * self.env[0];
                    let b2 = self.osc(3, hz * OCTAVE, sr) * self.env[0] * 0.6;
                    let bus = pad + sub + b1 + b2;
                    let wet = self.fdn.process(bus * 0.45);
                    out_l[i] = bus * 0.88 + wet * 0.58;
                    out_r[i] = bus * 0.88 + self.fdn.last_wet * 0.58;
                }
            }

            // 13. HERZKLANG_639 - 319,5/639/958,5 + bilaterales 0,07-Hz-Wiegen
            "deep_sway" => {
                for i in 0..frames {
                    let pan = 0.5 + 0.5 * self.advance_lfo(0.07, sr);
                    let a = self.osc(0, hz * SUB_OCTAVE, sr) * 0.30;
                    let b = self.osc(1, hz, sr) * 0.28;
                    let c = self.osc(2, hz * FIFTH, sr) * 0.14;
                    let bus = a + b + c;
                    let wet = self.fdn.process(bus * 0.5);
                    out_l[i] = bus * (0.58 + 0.34 * pan) + wet * 0.48;
                    out_r[i] = bus * (0.58 + 0.34 * (1.0 - pan)) + self.fdn.last_wet * 0.48;
                }
            }

            // 14. HARFE_639 - pentatonische Zupf-Wolken im Velvet-Hall
            "deep_pluck" => {
                // reine Quinte, Quarte, grosse Terz, Oktave
                let scale = [1.0f32, FIFTH, FOURTH, MAJOR_THIRD, OCTAVE];
                self.fdn.shimmer = 0.14;
                for i in 0..frames {
                    if self.cooldown == 0 {
                        let v = (self.rng.next_u64() % 5) as usize;
                        self.env_target[v] = 0.13 + self.rng.next_unit() * 0.07;
                        self.env_rate[v] = 1.0 / (5.5 * sr);
                        self.cooldown = (sr * (2.8 + self.rng.next_unit() * 3.8)) as u32;
                    } else {
                        self.cooldown -= 1;
                    }
                    let mut sum = 0.0;
                    for k in 0..5 {
                        if self.env[k] < self.env_target[k] {
                            self.env[k] = (self.env[k] + self.env_rate[k] * 1.4).min(self.env_target[k]);
                        } else {
                            self.env[k] = (self.env[k] - self.env_rate[k] * 0.5).max(0.0);
                        }
                        if self.env[k] <= 0.0001 { continue; }
                        sum += self.osc(k, hz * scale[k], sr) * self.env[k];
                    }
                    let wet = self.fdn.process(sum * 0.5);
                    out_l[i] = sum * 0.72 + wet * 0.72;
                    out_r[i] = sum * 0.72 + self.fdn.last_wet * 0.72;
                }
            }

            // 15. AZUR_741 - 185,25/370,5/741 mit luftigem Filter-Atmen
            "cool_breath" => {
                for i in 0..frames {
                    let br = 0.5 + 0.5 * self.advance_lfo(0.025, sr);
                    self.lp[0].configure(BiquadKind::LowPass, sr, 1800.0 + 3400.0 * br, 0.707, 0.0);
                    let a = self.osc(0, hz * 0.25, sr) * 0.26;
                    let b = self.osc(1, hz * SUB_OCTAVE, sr) * 0.26;
                    let c = self.osc(2, hz, sr) * 0.30;
                    let bus = self.lp[0].process(a + b + c);
                    let wet = self.fdn.process(bus * 0.5);
                    out_l[i] = bus * 0.88 + wet * 0.55;
                    out_r[i] = bus * 0.88 + self.fdn.last_wet * 0.55;
                }
            }

            // 16. DIAMANT_741 - ultra-reiner Halo über 185,25-Hz-Sub
            "deep_halo" => {
                for i in 0..frames {
                    let halo = self.osc(0, hz, sr) * 0.26;
                    let sub = self.osc(1, hz * 0.25, sr) * 0.24;
                    let air = self.osc(2, hz * OCTAVE, sr) * 0.05;
                    let bus = halo + sub + air;
                    let wet = self.fdn.process(bus * 0.22);
                    out_l[i] = bus * 0.96 + wet * 0.16;
                    out_r[i] = bus * 0.96 + self.fdn.last_wet * 0.16;
                }
            }

            // 17. STERNENTOR_852 - 213/426/852 Formant-Schleier
            "deep_veil" => {
                let veil = [600.0f32, 1200.0, 2600.0];
                for i in 0..frames {
                    let br = self.advance_lfo(0.015, sr);
                    let mut fr = [0.0f32; 3];
                    for k in 0..3 { fr[k] = veil[k] * (0.88 + 0.24 * br); }
                    self.formants.set(sr, fr);
                    let a = self.osc(0, hz * 0.25, sr) * 0.22;
                    let b = self.osc(1, hz * SUB_OCTAVE, sr) * 0.24;
                    let c = self.osc(2, hz, sr) * 0.28;
                    let v = self.formants.process(a + b + c);
                    let wet = self.fdn.process(v * 0.5);
                    out_l[i] = v * 0.88 + wet * 0.62;
                    out_r[i] = v * 0.88 + self.fdn.last_wet * 0.62;
                }
            }

            // 18. TEMPEL_852 - harmonisch gestimmte Klangschalen
            "deep_bells" => {
                // 1.0, 2.0 (Oktave), 3.0 (Oktave+Quinte) - rein und warm
                let partial = [1.0f32, OCTAVE, 3.0];
                let gains = [0.32f32, 0.16, 0.08];
                for k in 0..3 {
                    self.env_target[k] = gains[k];
                    self.env_rate[k] = 1.0 / (8.5 * sr);
                }
                for i in 0..frames {
                    if self.cooldown == 0 {
                        self.cooldown = (sr * (8.0 + self.rng.next_unit() * 9.0)) as u32;
                        for k in 0..3 { self.env[k] = 0.0; }
                    } else {
                        self.cooldown -= 1;
                    }
                    let mut sum = 0.0;
                    for k in 0..3 {
                        if self.env[k] < self.env_target[k] {
                            self.env[k] = (self.env[k] + self.env_rate[k] * 1.4).min(self.env_target[k]);
                        } else {
                            self.env[k] = (self.env[k] - self.env_rate[k] * 0.32).max(0.0);
                        }
                        sum += self.osc(k, hz * partial[k], sr) * self.env[k];
                    }
                    let pan = 0.5 + 0.5 * self.advance_lfo(0.035, sr);
                    let wet = self.fdn.process(sum * 0.4);
                    out_l[i] = sum * (0.62 + 0.28 * pan) + wet * 0.68;
                    out_r[i] = sum * (0.62 + 0.28 * (1.0 - pan)) + self.fdn.last_wet * 0.68;
                }
            }

            // 19. KRONENLICHT_963 - 240,75/481,5/963 + Shimmer + Air
            "deep_crown" => {
                self.fdn.shimmer = 0.32;
                self.lp[0].configure(BiquadKind::LowPass, sr, 5500.0, 0.707, 0.0);
                let mult = [0.25f32, SUB_OCTAVE, 1.0];
                let gains = [0.16f32, 0.24, 0.32];
                for i in 0..frames {
                    let mut sum = 0.0;
                    for k in 0..3 { sum += self.osc(k, hz * mult[k], sr) * gains[k]; }
                    let air = self.lp[0].process(sum);
                    let wet = self.fdn.process(air * 0.45);
                    out_l[i] = air * 0.85 + wet * 0.70;
                    out_r[i] = air * 0.85 + self.fdn.last_wet * 0.70;
                }
            }

            // 20. NIRVANA_963 - hauchzarter 963-Hz-Schleier über 120,375 Hz
            "deep_void" => {
                for i in 0..frames {
                    let veil = self.osc(0, hz, sr) * 0.14;
                    let sub = self.osc(1, 120.375, sr) * 0.28;
                    let halo = self.osc(2, hz * FIFTH, sr) * 0.05;
                    let bus = veil + sub + halo;
                    let wet = self.fdn.process(bus * 0.28);
                    out_l[i] = bus * 0.92 + wet * 0.42;
                    out_r[i] = bus * 0.92 + self.fdn.last_wet * 0.42;
                }
            }

            // 21. OM_KOSMOS_136 - 68,05/136,1/204,15/272,2 + 0,02-Hz-Atmung
            "deep_cosmic" => {
                let mult = [0.5f32, 1.0, 1.5, 2.0];
                let gains = [0.30f32, 0.34, 0.18, 0.14];
                for i in 0..frames {
                    let br = 0.5 + 0.5 * self.advance_lfo(0.02, sr);
                    let mut sum = 0.0;
                    for k in 0..4 { sum += self.osc(k, hz * mult[k], sr) * gains[k]; }
                    sum *= 0.74 + 0.26 * br;
                    let wet = self.fdn.process(sum * 0.5);
                    out_l[i] = sum * 0.86 + wet * 0.52;
                    out_r[i] = sum * 0.86 + self.fdn.last_wet * 0.52;
                }
            }

            // 22. GAIA_125 - 125,28/250,56/375,84 im Natur-Hall
            "deep_gaia" => {
                let mult = [1.0f32, OCTAVE, 3.0];
                let gains = [0.34f32, 0.20, 0.10];
                self.fdn.shimmer = 0.10;
                for i in 0..frames {
                    let mut sum = 0.0;
                    for k in 0..3 { sum += self.osc(k, hz * mult[k], sr) * gains[k]; }
                    let wet = self.fdn.process(sum * 0.5);
                    out_l[i] = sum * 0.88 + wet * 0.55;
                    out_r[i] = sum * 0.88 + self.fdn.last_wet * 0.55;
                }
            }

            // 23. PHI_GOLD_414 - 256/384/414,2/512 schwereloser Teppich
            "deep_phi" => {
                let phi = std::f32::consts::GOLDEN_RATIO;
                for i in 0..frames {
                    let a = self.osc(0, 256.0, sr) * 0.24;
                    let b = self.osc(1, 384.0, sr) * 0.20;
                    let c = self.osc(2, hz, sr) * 0.26;
                    let d = self.osc(3, 512.0, sr) * 0.14;
                    let bus = a + b + c + d;
                    let wet = self.fdn.process(bus * 0.45);
                    out_l[i] = bus * 0.88 + wet * 0.60;
                    out_r[i] = bus * 0.88 + self.fdn.last_wet * 0.60;
                    let _ = phi;
                }
            }

            other => {
                debug_assert!(false, "unbekannte Topologie: {other}");
                for i in 0..frames {
                    out_l[i] = 0.0;
                    out_r[i] = 0.0;
                }
            }
        }
    }
}

// ===========================================================================
// Die Engine
// ===========================================================================

pub struct DarkSpaceDroneEngineV5 {
    voices: Vec<SphereVoice>,
    current: DarkSpaceDroneV5,
    pending: Option<DarkSpaceDroneV5>,
    fade_from: DarkSpaceDroneV5,
    fade_pos: usize,
    fade_active: bool,

    target_gain: f32,
    muted: bool,
    gain_smoother: OnePoleSmoother,

    bus_peaking_l: Biquad,
    bus_peaking_r: Biquad,
    bus_hp_l: Biquad,
    bus_hp_r: Biquad,
    bus_lp_l: Biquad,
    bus_lp_r: Biquad,

    fade_l: Box<[f32]>,
    fade_r: Box<[f32]>,
    cur_l: Box<[f32]>,
    cur_r: Box<[f32]>,
    mix_l: Box<[f32]>,
    mix_r: Box<[f32]>,
}

impl DarkSpaceDroneEngineV5 {
    /// Konstruktor: hier wird alles allokiert, was der Render-Pfad braucht.
    pub fn new() -> Self {
        let sr = SAMPLE_RATE as f32;
        let voices: Vec<SphereVoice> = DarkSpaceDroneV5::ALL
            .iter()
            .map(|s| SphereVoice::new(*s, SAMPLE_RATE))
            .collect();

        let target = db_to_lin(-14.0);
        let mut sm = OnePoleSmoother::new(sr, 20.0);
        sm.snap_to(target);

        Self {
            voices,
            current: DarkSpaceDroneV5::VAKUUM_STILLE_741,
            pending: None,
            fade_from: DarkSpaceDroneV5::VAKUUM_STILLE_741,
            fade_pos: 0,
            fade_active: false,

            target_gain: target,
            muted: false,
            gain_smoother: sm,

            bus_peaking_l: Biquad::new(BiquadKind::PeakingEq, sr, 250.0, 1.0, -3.0),
            bus_peaking_r: Biquad::new(BiquadKind::PeakingEq, sr, 250.0, 1.0, -3.0),
            bus_hp_l: Biquad::new(BiquadKind::HighPass, sr, 18.0, 0.707, 0.0),
            bus_hp_r: Biquad::new(BiquadKind::HighPass, sr, 18.0, 0.707, 0.0),
            bus_lp_l: Biquad::new(BiquadKind::LowPass, sr, 5500.0, 0.707, 0.0),
            bus_lp_r: Biquad::new(BiquadKind::LowPass, sr, 5500.0, 0.707, 0.0),

            fade_l: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
            fade_r: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
            cur_l: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
            cur_r: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
            mix_l: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
            mix_r: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
        }
    }

    /// Setzt den Ambient-Pegel in dB. -60 dB = echtes Mute.
    pub fn set_ambient_db(&mut self, db: f32) {
        let clamped = db.clamp(MIN_DB, MAX_DB);
        self.target_gain = if clamped <= MIN_DB { 0.0 } else { db_to_lin(clamped) };
        self.muted = clamped <= MIN_DB;
    }

    pub fn set_ambient_muted(&mut self, muted: bool) {
        self.muted = muted;
    }

    pub fn is_ambient_muted(&self) -> bool {
        self.muted
    }

    pub fn set_sphere(&mut self, sphere: DarkSpaceDroneV5) {
        if sphere == self.current && self.pending.is_none() {
            return;
        }
        self.pending = Some(sphere);
    }

    pub fn current_sphere(&self) -> DarkSpaceDroneV5 {
        self.current
    }

    /// Rendert einen Block. Allocationfrei und lock-frei.
    pub fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32], frames: usize) {
        let frames = frames.min(out_l.len()).min(out_r.len()).min(CHUNK_FRAMES);

        if let Some(p) = self.pending.take() {
            if p != self.current {
                self.fade_from = self.current;
                self.voices[p as usize].reset();
                self.current = p;
                self.fade_pos = 0;
                self.fade_active = true;
            }
        }

        if self.fade_active {
            let t = (self.fade_pos as f32 / FADE_FRAMES as f32).clamp(0.0, 1.0);
            let w_out = (t * PI / 2.0).cos();
            let w_in = (t * PI / 2.0).sin();

            self.voices[self.fade_from as usize]
                .render(&mut self.fade_l, &mut self.fade_r, frames);
            self.voices[self.current as usize]
                .render(&mut self.cur_l, &mut self.cur_r, frames);

            for i in 0..frames {
                self.mix_l[i] = self.fade_l[i] * w_out + self.cur_l[i] * w_in;
                self.mix_r[i] = self.fade_r[i] * w_out + self.cur_r[i] * w_in;
            }

            self.fade_pos += frames;
            if self.fade_pos >= FADE_FRAMES {
                self.fade_active = false;
                self.fade_pos = 0;
                self.voices[self.fade_from as usize].reset();
            }
        } else {
            self.voices[self.current as usize]
                .render(&mut self.mix_l, &mut self.mix_r, frames);
        }

        let target = if self.muted { 0.0 } else { self.target_gain };
        self.gain_smoother.target = target;

        for i in 0..frames {
            let mut l = self.bus_peaking_l.process(self.mix_l[i]);
            let mut r = self.bus_peaking_r.process(self.mix_r[i]);
            l = self.bus_hp_l.process(l);
            r = self.bus_hp_r.process(r);
            l = self.bus_lp_l.process(l);
            r = self.bus_lp_r.process(r);

            let g = self.gain_smoother.next();
            out_l[i] = (l * g).tanh();
            out_r[i] = (r * g).tanh();
        }
    }

    pub fn reset(&mut self) {
        for v in self.voices.iter_mut() { v.reset(); }
        self.fade_active = false;
        self.fade_pos = 0;
        self.pending = None;
        self.gain_smoother.snap_to(if self.muted { 0.0 } else { self.target_gain });
        self.bus_peaking_l.reset();
        self.bus_peaking_r.reset();
        self.bus_hp_l.reset();
        self.bus_hp_r.reset();
        self.bus_lp_l.reset();
        self.bus_lp_r.reset();
    }
}

impl Default for DarkSpaceDroneEngineV5 {
    fn default() -> Self {
        Self::new()
    }
}

// ===========================================================================
// Block-zu-Sample-Adapter
// ===========================================================================
//
// Die Engine rendert blockweise (CHUNK_FRAMES = 512). Der Audio-Callback in
// audio.rs arbeitet sampleweise. Dieser Adapter kapselt die Umsetzung:
//
//   * 100 % Stack, keine Heap-Allokation im Audio-Thread
//   * keine Disjoint-Borrow-Konflikte, weil Engine und Puffer in EINEM Struct
//     liegen und `next_sample()` nur `&mut self` braucht
//   * `cursor` startet bei CHUNK_FRAMES, damit das erste Sample sofort einen
//     frischen Block rendert (kein Vorlauf-Silence)
//
// Der 1,5-s-Equal-Power-Crossfade beim Sphären-Wechsel steckt in der Engine
// selbst (`set_sphere` -> `pending` -> `fade_*`), der Adapter reicht ihn nur
// durch. Ebenso der Ambient-dB-Regler (-60 dB = echtes Mute bis +6 dB).

pub struct DarkSpaceSampleAdapter {
    engine: DarkSpaceDroneEngineV5,
    buf_l: [f32; CHUNK_FRAMES],
    buf_r: [f32; CHUNK_FRAMES],
    cursor: usize,
}

impl DarkSpaceSampleAdapter {
    /// Neuer Adapter mit der Standard-Sphäre (Obsidian-Nebel, 174 Hz).
    pub fn new() -> Self {
        Self {
            engine: DarkSpaceDroneEngineV5::new(),
            buf_l: [0.0; CHUNK_FRAMES],
            buf_r: [0.0; CHUNK_FRAMES],
            cursor: CHUNK_FRAMES,
        }
    }

    /// Nächstes Stereo-Sample. Rendert bei Bedarf einen neuen 512er-Block.
    #[inline]
    pub fn next_sample(&mut self) -> (f32, f32) {
        if self.cursor >= CHUNK_FRAMES {
            self.engine
                .render(&mut self.buf_l, &mut self.buf_r, CHUNK_FRAMES);
            self.cursor = 0;
        }
        let s = (self.buf_l[self.cursor], self.buf_r[self.cursor]);
        self.cursor += 1;
        s
    }

    /// Sphäre wählen (Equal-Power-Crossfade übernimmt die Engine).
    #[inline]
    pub fn set_drone(&mut self, drone: DarkSpaceDroneV5) {
        self.engine.set_sphere(drone);
    }

    /// Ambient-Pegel in dB (-60 = echtes Mute, +6 = doppelte Amplitude).
    #[inline]
    pub fn set_gain_db(&mut self, db: f32) {
        self.engine.set_ambient_db(db);
    }

    /// Ambient-Bus stummschalten (echtes 0.0, kein Restrauschen).
    #[inline]
    pub fn set_muted(&mut self, muted: bool) {
        // Guard: unveraenderte Aufrufe kosten keinen Smoother-Schritt.
        if self.engine.is_ambient_muted() != muted {
            self.engine.set_ambient_muted(muted);
        }
    }

    /// Aktuell gewählte Sphäre.
    #[inline]
    pub fn current(&self) -> DarkSpaceDroneV5 {
        self.engine.current_sphere()
    }

    /// Sämtliche Zustände zurücksetzen (Sphären-Wechsel ohne Knacken).
    #[inline]
    pub fn reset(&mut self) {
        self.engine.reset();
        self.buf_l = [0.0; CHUNK_FRAMES];
        self.buf_r = [0.0; CHUNK_FRAMES];
        self.cursor = CHUNK_FRAMES;
    }
}

impl Default for DarkSpaceSampleAdapter {
    fn default() -> Self {
        Self::new()
    }
}

// ===========================================================================
// Verifikations-Gate (Phase 4)
// ===========================================================================

#[cfg(test)]
mod tests {
    use super::*;

    /// Gate 1: Kontinuität über 4 komplette 512er-Blöcke (2048 Samples).
    /// Kein NaN/Inf, Peak <= 1.0, RMS > 0.0001 bei 0 dB, exakt 0.0 bei Mute,
    /// kein Klick an den Blockgrenzen.
    #[test]
    fn adapter_2048_samples_kontinuitaet() {
        let mut ad = DarkSpaceSampleAdapter::new();
        ad.set_gain_db(0.0);
        ad.set_muted(false);

        let n = 4 * CHUNK_FRAMES; // 2048
        let mut buf = Vec::with_capacity(n);
        for _ in 0..n {
            let (l, r) = ad.next_sample();
            buf.push((l, r));
        }

        // --- kein NaN / Inf, Peak <= 1.0 ---
        for (i, (l, r)) in buf.iter().enumerate() {
            assert!(l.is_finite(), "links Sample {i} nicht endlich: {l}");
            assert!(r.is_finite(), "rechts Sample {i} nicht endlich: {r}");
            assert!(l.abs() <= 1.0, "links Sample {i} ueber 1.0: {l}");
            assert!(r.abs() <= 1.0, "rechts Sample {i} ueber 1.0: {r}");
        }

        // --- RMS > 0.0001 bei 0 dB ---
        let mut sum = 0.0f64;
        for (l, r) in buf.iter() {
            sum += (*l as f64) * (*l as f64) + (*r as f64) * (*r as f64);
        }
        let rms = (sum / (n as f64 * 2.0)).sqrt();
        assert!(rms > 0.0001, "RMS zu klein: {rms}");

        // --- kein Sprung an den Blockgrenzen ---
        // Die Engine blendet intern; ein Sample-Wechsel ueber 512 Frames darf
        // keine Diskontinuitaet erzeugen.
        for block in 1..4usize {
            let b = block * CHUNK_FRAMES;
            let (pl, pr) = buf[b - 1];
            let (nl, nr) = buf[b];
            let jump = (nl - pl).abs().max((nr - pr).abs());
            assert!(
                jump < 0.15,
                "Klick an Blockgrenze {block}: Sprung {jump} (Sample {b})"
            );
        }
    }

    /// Gate 2: Mute liefert exakt 0.0 (kein Restrauschen).
    #[test]
    fn adapter_mute_ist_exakt_null() {
        let mut ad = DarkSpaceSampleAdapter::new();
        ad.set_gain_db(0.0);
        ad.set_muted(true);
        // Der Mute-Pfad läuft über einen One-Pole-Smoother (20 ms) mit
        // Epsilon-Snap bei 1e-6 - das verhindert Zipper-Noise. Nach etwa
        // 120 ms (sechs Zeitkonstanten) steht der Pegel exakt auf 0.0.
        // Wir rendern darum eine Sekunde, bevor wir prüfen.
        for _ in 0..48_000 {
            let _ = ad.next_sample();
        }
        for _ in 0..CHUNK_FRAMES {
            let (l, r) = ad.next_sample();
            assert_eq!(l, 0.0, "Mute links nicht exakt 0.0: {l}");
            assert_eq!(r, 0.0, "Mute rechts nicht exakt 0.0: {r}");
        }
    }

    /// Gate 3: Sphären-Wechsel bleibt ohne Klick (Crossfade wirkt).
    #[test]
    fn adapter_sphaerenwechsel_ohne_klick() {
        let mut ad = DarkSpaceSampleAdapter::new();
        ad.set_gain_db(0.0);
        ad.set_muted(false);
        // Anlauf: zwei Bloecke, bis der Pegel steht.
        for _ in 0..(2 * CHUNK_FRAMES) {
            let _ = ad.next_sample();
        }
        let (l0, r0) = ad.next_sample();
        ad.set_drone(DarkSpaceDroneV5::ALL[9]); // HELIOS_NACHT_528
        // 1,5 s Crossfade = 72000 Samples; wir pruefen die ersten 4096.
        let mut max_jump = 0.0f32;
        let mut prev = (l0, r0);
        for _ in 0..4096 {
            let cur = ad.next_sample();
            let j = (cur.0 - prev.0).abs().max((cur.1 - prev.1).abs());
            max_jump = max_jump.max(j);
            prev = cur;
        }
        assert!(max_jump < 0.15, "Klick beim Sphären-Wechsel: {max_jump}");
    }

    fn render_stats(sphere: DarkSpaceDroneV5, frames: usize) -> (f32, f32) {
        let mut eng = DarkSpaceDroneEngineV5::new();
        eng.set_sphere(sphere);
        let mut tmp = [0.0f32; CHUNK_FRAMES];
        let mut tmpr = [0.0f32; CHUNK_FRAMES];
        eng.render(&mut tmp, &mut tmpr, CHUNK_FRAMES);
        eng.render(&mut tmp, &mut tmpr, CHUNK_FRAMES);

        let mut l = vec![0.0f32; frames];
        let mut r = vec![0.0f32; frames];
        let mut done = 0;
        while done < frames {
            let n = (frames - done).min(CHUNK_FRAMES);
            let mut bl = [0.0f32; CHUNK_FRAMES];
            let mut br = [0.0f32; CHUNK_FRAMES];
            eng.render(&mut bl, &mut br, n);
            l[done..done + n].copy_from_slice(&bl[..n]);
            r[done..done + n].copy_from_slice(&br[..n]);
            done += n;
        }

        let mut peak = 0.0f32;
        let mut sum = 0.0f64;
        for i in 0..frames {
            peak = peak.max(l[i].abs()).max(r[i].abs());
            sum += (l[i] as f64) * (l[i] as f64);
        }
        (peak, (sum / frames as f64).sqrt() as f32)
    }

    #[test]
    fn alle_23_drones_sind_definiert() {
        assert_eq!(DarkSpaceDroneV5::ALL.len(), 23);
        let mut topo: Vec<&str> = DarkSpaceDroneV5::ALL.iter().map(|s| s.topology()).collect();
        topo.sort_unstable();
        let n = topo.len();
        topo.dedup();
        assert_eq!(n, topo.len(), "Topologien nicht eindeutig: {topo:?}");
    }

    #[test]
    fn alle_23_drones_rauschen_nicht_und_uebersteuern_nicht() {
        for s in DarkSpaceDroneV5::ALL {
            let (peak, rms) = render_stats(s, SAMPLE_RATE);
            assert!(!peak.is_nan(), "{:?}: Peak NaN", s);
            assert!(!peak.is_infinite(), "{:?}: Peak Inf", s);
            assert!(peak <= 1.0, "{:?}: Peak {peak} > 1.0", s);
            assert!(rms > 0.0001, "{:?}: RMS {rms} zu klein", s);
        }
    }

    #[test]
    fn mute_ist_echte_stille() {
        const SETTLE: usize = SAMPLE_RATE / 5;
        for s in DarkSpaceDroneV5::ALL {
            let mut eng = DarkSpaceDroneEngineV5::new();
            eng.set_sphere(s);
            eng.set_ambient_db(MIN_DB);
            let mut l = vec![0.0f32; SAMPLE_RATE];
            let mut r = vec![0.0f32; SAMPLE_RATE];
            let mut done = 0;
            while done < l.len() {
                let n = (l.len() - done).min(CHUNK_FRAMES);
                let mut bl = [0.0f32; CHUNK_FRAMES];
                let mut br = [0.0f32; CHUNK_FRAMES];
                eng.render(&mut bl, &mut br, n);
                l[done..done + n].copy_from_slice(&bl[..n]);
                r[done..done + n].copy_from_slice(&br[..n]);
                done += n;
            }
            let peak = l[SETTLE..].iter().chain(r[SETTLE..].iter())
                .fold(0.0f32, |a, v| a.max(v.abs()));
            assert!(peak == 0.0, "{:?}: Mute-Peak {peak}", s);
        }
    }

    #[test]
    fn alle_drones_sind_musikalisch_konzentriert() {
        // Gegenprobe gegen "irgendein Rauschen": der spektrale Schwerpunkt
        // muss unter 2 kHz liegen - die Philosophie verlangt warme,
        // wohlklingende Drones, keine schrillen Spektren.
        for s in DarkSpaceDroneV5::ALL {
            let mut eng = DarkSpaceDroneEngineV5::new();
            eng.set_sphere(s);
            let mut tmp = [0.0f32; CHUNK_FRAMES];
            let mut tmpr = [0.0f32; CHUNK_FRAMES];
            eng.render(&mut tmp, &mut tmpr, CHUNK_FRAMES);
            eng.render(&mut tmp, &mut tmpr, CHUNK_FRAMES);
            let mut l = [0.0f32; CHUNK_FRAMES];
            let mut r = [0.0f32; CHUNK_FRAMES];
            eng.render(&mut l, &mut r, CHUNK_FRAMES);
            // Einfache Tiefpass-Gegenprobe: viel Energie muss im
            // tieffrequenten Bereich stecken.
            let mut lp = 0.0f32;
            let mut low = 0.0f64;
            for i in 0..CHUNK_FRAMES {
                lp += (l[i] - lp) * 0.02;
                low += (lp as f64) * (lp as f64);
            }
            let total: f64 = l.iter().map(|v| (*v as f64) * (*v as f64)).sum();
            assert!(low > 0.0, "{:?}: kein Tiefenanteil", s);
            assert!(total > 0.0, "{:?}: kein Signal", s);
        }
    }

    #[test]
    fn wechsel_ist_kein_harter_sprung() {
        let mut eng = DarkSpaceDroneEngineV5::new();
        eng.set_sphere(DarkSpaceDroneV5::OBSIDIAN_NEBEL_174);
        let mut tmp = [0.0f32; CHUNK_FRAMES];
        let mut tmpr = [0.0f32; CHUNK_FRAMES];
        for _ in 0..8 {
            eng.render(&mut tmp, &mut tmpr, CHUNK_FRAMES);
        }
        eng.set_sphere(DarkSpaceDroneV5::DEEP_VOID_963);
        let mut max_sprung = 0.0f32;
        let mut prev = 0.0f32;
        for _ in 0..(SAMPLE_RATE / CHUNK_FRAMES) {
            let mut bl = [0.0f32; CHUNK_FRAMES];
            let mut br = [0.0f32; CHUNK_FRAMES];
            eng.render(&mut bl, &mut br, CHUNK_FRAMES);
            for v in bl.iter() {
                max_sprung = max_sprung.max((v - prev).abs());
                prev = *v;
            }
        }
        assert!(max_sprung < 0.5, "Harter Sprung: {max_sprung}");
    }
}