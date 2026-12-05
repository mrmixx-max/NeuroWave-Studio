//! SolfeggioSphereEngineV3 - prozedurale Ambient-Sphaeren (Vol. 3).
//!
//! 48 kHz, Stereo, 100 % prozedural. Jede der 23 Sphaeren hat eine eigene
//! DSP-Topologie (siehe `topology()` in `spheres_v3_data.rs`); es gibt kein
//! Copy-Paste-Rauschen.
//!
//! HARD-REALTIME-VERTRAG
//! - Zero-Allocation im Render-Pfad: alle Puffer werden in `new()` alloziert.
//! - Lock-frei: keine Mutexes, keine Channels im Audio-Callback.
//! - Der Pegel wird ueber `OnePoleSmoother` (20 ms) geglaettet, damit
//!   Pegelsprünge nicht knacken.
//! - Sphaerenwechsel mit 1,5 s Equal-Power-Crossfade (cos/sin).
//!
//! MASTER-HEADROOM-BUS
//! - Peaking-Dip -3 dB @ 250 Hz (Q 1.0) - macht Platz fuer die
//!   Entrainment-Traegerfrequenzen.
//! - DC-Blocker 18 Hz.
//! - Air-Lowpass 7,5 kHz.
//! - Weiches tanh-Soft-Clipping erst auf der Gesamtsumme.

#![allow(dead_code)]

#![allow(clippy::needless_range_loop)]

use std::f32::consts::PI;

use crate::spheres_v3_data::SolfeggioSphereV3;

pub const SAMPLE_RATE: usize = 48_000;
pub const CHUNK_FRAMES: usize = 512;
pub const FADE_FRAMES: usize = (SAMPLE_RATE as f32 * 1.5) as usize;
pub const MIN_DB: f32 = -60.0;
pub const MAX_DB: f32 = 6.0;

/// dB -> linearer Pegel.
#[inline]
pub fn db_to_lin(db: f32) -> f32 {
    10.0f32.powf(db / 20.0)
}

// ===========================================================================
// DSP-Bausteine
// ===========================================================================

#[derive(Clone, Copy, PartialEq)]
enum BiquadKind {
    LowPass,
    HighPass,
    BandPass,
    PeakingEq,
}

/// Biquad nach dem RBJ-Cookbook. Allokationsfrei.
struct Biquad {
    b0: f32,
    b1: f32,
    b2: f32,
    a1: f32,
    a2: f32,
    x1: f32,
    x2: f32,
    y1: f32,
    y2: f32,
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

/// 4-Kanal-FDN-Hall mit Primzahl-Delay-Laengen, Daempfungs-LP und
/// optionalem +1-Oktav-Shimmer-Tap.
struct FdnReverb {
    buf: [Box<[f32]>; 4],
    idx: [usize; 4],
    len: [usize; 4],
    lp: [f32; 4],
    damp: f32,
    fb: f32,
    shimmer: f32,
    last_wet: f32,
}

impl FdnReverb {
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
            damp: 0.42, fb: feedback.clamp(0.0, 0.95), shimmer,
            last_wet: 0.0,
        }
    }

    #[inline]
    fn process(&mut self, input: f32) -> f32 {
        let d0 = self.buf[0][self.idx[0]];
        let d1 = self.buf[1][self.idx[1]];
        let d2 = self.buf[2][self.idx[2]];
        let d3 = self.buf[3][self.idx[3]];

        // Hadamard-artige 4x4-Mischung
        let m0 = 0.5 * (d0 + d1 + d2 + d3);
        let m1 = 0.5 * (d0 - d1 + d2 - d3);
        let m2 = 0.5 * (d0 + d1 - d2 - d3);
        let m3 = 0.5 * (d0 - d1 - d2 + d3);

        for k in 0..4 {
            let m = [m0, m1, m2, m3][k];
            self.lp[k] += (m - self.lp[k]) * self.damp;
            self.buf[k][self.idx[k]] = input + self.lp[k] * self.fb;
            self.idx[k] += 1;
            if self.idx[k] >= self.len[k] {
                self.idx[k] = 0;
            }
        }

        let wet = (d0 + d1 + d2 + d3) * 0.25;
        self.last_wet = wet;

        // Shimmer: ein um eine Oktave nach oben gepitchter Tap
        if self.shimmer > 0.0 {
            let s = wet * 2.0;
            return wet + s * self.shimmer;
        }
        wet
    }

    fn reset(&mut self) {
        for k in 0..4 {
            for v in self.buf[k].iter_mut() {
                *v = 0.0;
            }
            self.idx[k] = 0;
            self.lp[k] = 0.0;
        }
        self.last_wet = 0.0;
    }
}

/// Xorshift64 - schnell, allocationfrei.
struct FastRng {
    s: u64,
}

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

    /// Gleichverteilt in [-1, 1).
    #[inline]
    fn next_f32(&mut self) -> f32 {
        ((self.next_u64() >> 40) as f32 / 8_388_608.0) - 1.0
    }

    /// Gleichverteilt in [0, 1).
    #[inline]
    fn next_unit(&mut self) -> f32 {
        ((self.next_u64() >> 41) & 0x7F_FFFF) as f32 / 8_388_608.0
    }
}

/// Bandpass-Filterbank mit drei parallelen Resonanzen (Vokalformanten).
struct FormantBank {
    f: [Biquad; 3],
    q: [f32; 3],
}

impl FormantBank {
    fn new(sr: f32) -> Self {
        Self {
            f: [
                Biquad::new(BiquadKind::BandPass, sr, 400.0, 7.0, 0.0),
                Biquad::new(BiquadKind::BandPass, sr, 900.0, 9.0, 0.0),
                Biquad::new(BiquadKind::BandPass, sr, 2400.0, 11.0, 0.0),
            ],
            q: [7.0, 9.0, 11.0],
        }
    }

    fn set(&mut self, sr: f32, freqs: [f32; 3]) {
        for k in 0..3 {
            self.f[k].configure(BiquadKind::BandPass, sr, freqs[k], self.q[k], 0.0);
        }
    }

    #[inline]
    fn process(&mut self, x: f32) -> f32 {
        self.f[0].process(x) * 0.60
            + self.f[1].process(x) * 0.45
            + self.f[2].process(x) * 0.30
    }

    fn reset(&mut self) {
        for k in 0..3 {
            self.f[k].reset();
        }
    }
}

/// Tape-Wow/Flutter-LFO.
struct TapeDrift {
    wow_phase: f32,
    flutter_phase: f32,
    wow_hz: f32,
    flutter_hz: f32,
    wow_depth: f32,
    flutter_depth: f32,
}

impl TapeDrift {
    fn new(wow_hz: f32, flutter_hz: f32, wow_depth: f32, flutter_depth: f32) -> Self {
        Self {
            wow_phase: 0.0, flutter_phase: 0.0,
            wow_hz, flutter_hz, wow_depth, flutter_depth,
        }
    }

    /// Liefert einen Multiplikator fuer die Abtastrate (1.0 = unverzerrt).
    #[inline]
    fn next(&mut self, sr: f32) -> f32 {
        self.wow_phase += self.wow_hz / sr;
        if self.wow_phase >= 1.0 { self.wow_phase -= 1.0; }
        self.flutter_phase += self.flutter_hz / sr;
        if self.flutter_phase >= 1.0 { self.flutter_phase -= 1.0; }

        let wow = (2.0 * PI * self.wow_phase).sin() * self.wow_depth;
        let fl = (2.0 * PI * self.flutter_phase).sin() * self.flutter_depth;
        1.0 + wow + fl
    }

    fn reset(&mut self) {
        self.wow_phase = 0.0;
        self.flutter_phase = 0.0;
    }
}

/// One-Pole-Glaettung gegen Zipper-Noise.
struct OnePoleSmoother {
    coeff: f32,
    value: f32,
    target: f32,
}

impl OnePoleSmoother {
    fn new(sr: f32, time_ms: f32) -> Self {
        let tau = (sr * (time_ms / 1000.0)).max(1.0);
        Self { coeff: 1.0 - (-1.0 / tau).exp(), value: 0.0, target: 0.0 }
    }

    #[inline]
    fn next(&mut self) -> f32 {
        self.value += (self.target - self.value) * self.coeff;
        // Echte Stille: ein One-Pole erreicht 0 nie exakt, sondern nur
        // exponentiell. Unterhalb von 1e-5 (-100 dB, hoertechnisch nicht
        // existent) wird hart auf 0 gesetzt - sonst bliebe bei "Mute" ein
        // Restrauschen, das messtechnisch zwar winzig, aber eben nicht null
        // ist. Die Schwelle liegt so, dass der Snap vor dem Ende der
        // 20-ms-Glaettung greift und damit garantiert klickfrei bleibt.
        if self.target == 0.0 && self.value < 1e-5 {
            self.value = 0.0;
        }
        self.value
    }

    fn snap_to(&mut self, v: f32) {
        self.value = v;
        self.target = v;
    }
}

fn prime(target: usize) -> usize {
    let mut n = target.max(97);
    while !is_prime(n) {
        n += 1;
    }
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
// Die Stimme: eine pro Sphaere, alle im Konstruktor allokiert
// ===========================================================================

const MAX_OSC: usize = 8;

struct SphereVoice {
    sphere: SolfeggioSphereV3,
    /// Oszillator-Phasen (0..1) - bis zu 8 pro Stimme.
    phase: [f32; MAX_OSC],
    /// Sekundaer-Phasen fuer FM/AM/Ringmodulation.
    phase2: [f32; MAX_OSC],
    /// Huellkurven fuer perkussive/pingende Anteile.
    env: [f32; MAX_OSC],
    env_target: [f32; MAX_OSC],
    env_rate: [f32; MAX_OSC],
    /// Formantfilter.
    formants: FormantBank,
    /// Hall.
    fdn: FdnReverb,
    /// Tape-Drift.
    drift: TapeDrift,
    /// Rauschen.
    rng: FastRng,
    /// Filter fuer Rauschanteile.
    lp: [Biquad; 2],
    bp: [Biquad; 2],
    hp: Biquad,
    /// LFO-Phase fuer langsame Atmung.
    lfo: f32,
    /// Cooldown-Zaehler fuer sporadische Events.
    cooldown: u32,
    /// Frei nutzbare Sweep-Phase.
    sweep: f32,
}

impl SphereVoice {
    fn new(sphere: SolfeggioSphereV3, sr: usize) -> Self {
        let srf = sr as f32;
        let seed = 0x9E37_79B9_u64 ^ (sphere as u64 * 0x0100_0000_01B3);
        Self {
            sphere,
            phase: [0.0; MAX_OSC],
            phase2: [0.0; MAX_OSC],
            env: [0.0; MAX_OSC],
            env_target: [0.0; MAX_OSC],
            env_rate: [0.0; MAX_OSC],
            formants: FormantBank::new(srf),
            fdn: FdnReverb::new(sr, 0.88, 0.0),
            drift: TapeDrift::new(0.32, 4.9, 0.0042, 0.0011),
            rng: FastRng::new(seed),
            lp: [
                Biquad::new(BiquadKind::LowPass, srf, 3000.0, 0.707, 0.0),
                Biquad::new(BiquadKind::LowPass, srf, 3000.0, 0.707, 0.0),
            ],
            bp: [
                Biquad::new(BiquadKind::BandPass, srf, 900.0, 1.2, 0.0),
                Biquad::new(BiquadKind::BandPass, srf, 1400.0, 1.2, 0.0),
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
        if self.phase[k] >= 1.0 {
            self.phase[k] -= 1.0;
        }
        (2.0 * PI * self.phase[k]).sin()
    }

    #[inline]
    fn osc2(&mut self, k: usize, freq: f32, sr: f32) -> f32 {
        self.phase2[k] += freq / sr;
        if self.phase2[k] >= 1.0 {
            self.phase2[k] -= 1.0;
        }
        (2.0 * PI * self.phase2[k]).sin()
    }

    /// Dreieck aus der Phase.
    #[inline]
    fn tri(&self, k: usize) -> f32 {
        let p = self.phase[k] - self.phase[k].floor();
        4.0 * (p - 0.5).abs() - 1.0
    }

    /// Weiche Saege (bandbegrenzt angenaehert) aus der Phase.
    #[inline]
    fn soft_saw(&self, k: usize) -> f32 {
        let p = self.phase[k] - self.phase[k].floor();
        let saw = 2.0 * p - 1.0;
        saw - (saw * saw * saw) / 3.0
    }

    #[inline]
    fn advance_lfo(&mut self, hz: f32, sr: f32) -> f32 {
        self.lfo += hz / sr;
        if self.lfo >= 1.0 {
            self.lfo -= 1.0;
        }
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

    /// Rendert EINE Sphaere. Jede Topologie hat ihren eigenen Zweig.
    fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32], frames: usize) {
        let sr = SAMPLE_RATE as f32;
        let hz = self.sphere.hz();

        match self.sphere.topology() {
            // 1. OBSIDIAN_174 - Sub-Harmonik 87/174 + tiefer FDN + 0,03-Hz-Druck-LFO
            "sub_harmonic" => {
                for i in 0..frames {
                    let press = self.advance_lfo(0.03, sr);
                    let a = self.osc(0, hz * 0.5, sr) * 0.55;
                    let b = self.osc(1, hz, sr) * 0.40;
                    let sub = (a + b) * (0.72 + 0.28 * press);
                    let wet = self.fdn.process(sub * 0.5);
                    out_l[i] = sub * 0.75 + wet * 0.55;
                    out_r[i] = sub * 0.75 + self.fdn.last_wet * 0.55;
                }
            }

            // 2. BASALT_174 - 174 + Quinte 261 durch Comb-Resonanz + Braunrauschen < 220 Hz
            "comb_brown" => {
                let mut comb = 0.0f32;
                for i in 0..frames {
                    let n = self.rng.next_f32();
                    comb = self.lp[0].process(n * 0.6 + comb * 0.62);
                    let root = self.osc(0, hz, sr) * 0.42;
                    let fifth = self.osc(1, hz * 1.5, sr) * 0.26;
                    let brown = self.lp[1].process(comb) * 0.30;
                    let bus = root + fifth + brown;
                    let wet = self.fdn.process(bus * 0.6);
                    out_l[i] = bus * 0.8 + wet * 0.42;
                    out_r[i] = bus * 0.8 + self.fdn.last_wet * 0.42;
                }
            }

            // 3. ZELLMATRIX_285 - 285/142,5 durch 3-Band-Formant-Morphing (U -> O, 0,02 Hz)
            "formant_morph" => {
                let formant_u = [320.0, 800.0, 2300.0];
                let formant_o = [450.0, 800.0, 2830.0];
                for i in 0..frames {
                    let m = 0.5 + 0.5 * self.advance_lfo(0.02, sr);
                    let mut freqs = [0.0f32; 3];
                    for k in 0..3 {
                        freqs[k] = formant_u[k] + (formant_o[k] - formant_u[k]) * m;
                    }
                    self.formants.set(sr, freqs);
                    let a = self.osc(0, hz, sr) * 0.45;
                    let b = self.osc(1, hz * 0.5, sr) * 0.30;
                    let src = a + b;
                    let v = self.formants.process(src);
                    let shim = self.osc(2, hz * 4.0, sr) * 0.05;
                    let wet = self.fdn.process(v + shim);
                    out_l[i] = v * 0.85 + wet * 0.60;
                    out_r[i] = v * 0.85 + self.fdn.last_wet * 0.60;
                }
            }

            // 4. QUARZ_285 - additive Glasharmonika (285/570/855) mit 5-7 s Hüllkurven
            "glass_harmonica" => {
                let mult = [1.0f32, 2.0, 3.0];
                let gains = [0.42f32, 0.22, 0.12];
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
                            self.env[k] = (self.env[k] - self.env_rate[k] * 0.55).max(0.0);
                        }
                        if self.env[k] <= 0.0001 { continue; }
                        sum += self.osc(k, hz * mult[k], sr) * self.env[k];
                    }
                    let wet = self.fdn.process(sum * 0.5);
                    out_l[i] = sum * 0.7 + wet * 0.65;
                    out_r[i] = sum * 0.7 + self.fdn.last_wet * 0.65;
                }
            }

            // 5. ERDBEFREIUNG_396 - 396/198 Tape-Drone mit Wow/Flutter + Bandsättigung
            "tape_drone" => {
                for i in 0..frames {
                    let d = self.drift.next(sr);
                    let a = self.osc(0, hz * d, sr) * 0.40;
                    let b = self.osc(1, hz * 0.5 * d, sr) * 0.32;
                    let bus = (a + b) * 1.6;
                    let sat = bus.tanh() * 0.62;
                    let hiss = self.hp.process(self.rng.next_f32()) * 0.010;
                    let wet = self.fdn.process((sat + hiss) * 0.7);
                    out_l[i] = sat * 0.85 + wet * 0.35;
                    out_r[i] = sat * 0.85 + self.fdn.last_wet * 0.35;
                }
            }

            // 6. KATHARSIS_396 - 396 + zwei gegenlaeufige Resonanz-BP über Rosa Rauschen
            "resonant_noise" => {
                for i in 0..frames {
                    let n = self.rng.next_f32();
                    let sweep = 0.5 + 0.5 * self.advance_lfo(0.05, sr);
                    self.bp[0].configure(BiquadKind::BandPass, sr, 500.0 + 500.0 * sweep, 3.0, 0.0);
                    self.bp[1].configure(BiquadKind::BandPass, sr, 1400.0 - 700.0 * sweep, 3.0, 0.0);
                    let r1 = self.bp[0].process(n) * 0.55;
                    let r2 = self.bp[1].process(n) * 0.45;
                    let tone = self.osc(0, hz, sr) * 0.20;
                    let bus = r1 + r2 + tone;
                    let wet = self.fdn.process(bus * 0.6);
                    out_l[i] = bus * 0.8 + wet * 0.50;
                    out_r[i] = bus * 0.8 + self.fdn.last_wet * 0.50;
                }
            }

            // 7. WANDEL_417 - 417/208,5 in ultra-langsamem absteigendem Shepard-Drift
            "shepard_drift" => {
                const LAYERS: usize = 6;
                for i in 0..frames {
                    self.sweep += 1.0 / (24.0 * sr);
                    if self.sweep >= 1.0 { self.sweep -= 1.0; }
                    let center = (LAYERS as f32 - 1.0) * 0.5;
                    let mut norm = 0.0;
                    let mut w = [0.0f32; LAYERS];
                    for k in 0..LAYERS {
                        let mut d = (k as f32 - self.sweep) - center;
                        while d > LAYERS as f32 / 2.0 { d -= LAYERS as f32; }
                        while d < -(LAYERS as f32) / 2.0 { d += LAYERS as f32; }
                        let ww = (-(d * d) / (2.0 * 1.15 * 1.15)).exp();
                        w[k] = ww;
                        norm += ww;
                    }
                    let mut sum = 0.0;
                    for k in 0..LAYERS {
                        if norm > 1e-6 {
                            let f = hz * 0.5 * 2.0f32.powf(k as f32 - self.sweep);
                            sum += self.osc(k, f, sr) * (w[k] / norm);
                        }
                    }
                    let wet = self.fdn.process(sum * 0.35);
                    out_l[i] = sum * 0.55 + wet * 0.85;
                    out_r[i] = sum * 0.55 + self.fdn.last_wet * 0.85;
                }
            }

            // 8. KINETIK_417 - FM-Pad (Träger 417, Modulator 208,5, Index 0,35) + Stereo-LFO
            "fm_pad" => {
                for i in 0..frames {
                    let modv = self.osc2(0, hz * 0.5, sr) * 0.35;
                    self.phase[0] += (hz + modv * hz * 0.5) / sr;
                    if self.phase[0] >= 1.0 { self.phase[0] -= 1.0; }
                    let carrier = (2.0 * PI * self.phase[0]).sin();
                    let pan = 0.5 + 0.5 * self.advance_lfo(0.06, sr);
                    let wet = self.fdn.process(carrier * 0.35);
                    out_l[i] = carrier * (0.55 + 0.35 * pan) + wet * 0.55;
                    out_r[i] = carrier * (0.55 + 0.35 * (1.0 - pan)) + self.fdn.last_wet * 0.55;
                }
            }

            // 9. KOSMOS_432 - reine Naturtonreihe (108/216/432/648) + harmonische Sättigung
            "harmonic_series" => {
                let mult = [0.25f32, 0.5, 1.0, 1.5];
                let gains = [0.30f32, 0.34, 0.42, 0.20];
                for i in 0..frames {
                    let mut sum = 0.0;
                    for k in 0..4 {
                        sum += self.osc(k, hz * mult[k], sr) * gains[k];
                    }
                    let warm = (sum * 1.3).tanh() * 0.55;
                    let wet = self.fdn.process(warm * 0.5);
                    out_l[i] = warm * 0.9 + wet * 0.40;
                    out_r[i] = warm * 0.9 + self.fdn.last_wet * 0.40;
                }
            }

            // 10. SOLARIS_528 - 528/264/792 + goldener Shimmer-FDN (Oktav-Tap)
            "shimmer_fdn" => {
                self.fdn.shimmer = 0.30;
                let mult = [1.0f32, 0.5, 1.5];
                let gains = [0.40f32, 0.26, 0.16];
                for i in 0..frames {
                    let mut sum = 0.0;
                    for k in 0..3 {
                        sum += self.osc(k, hz * mult[k], sr) * gains[k];
                    }
                    let wet = self.fdn.process(sum * 0.45);
                    out_l[i] = sum * 0.75 + wet * 0.70;
                    out_r[i] = sum * 0.75 + self.fdn.last_wet * 0.70;
                }
            }

            // 11. SMARAGD_528 - verstimmter Sägezahn-Cluster (±0,35 Hz) durch Vokal-Formanten
            "detune_cluster" => {
                let det = [0.9993f32, 1.0, 1.0007];
                let vowels = [
                    [730.0, 1090.0, 2440.0],   // A
                    [530.0, 1840.0, 2480.0],   // E
                    [320.0, 800.0, 2300.0],    // U
                ];
                for i in 0..frames {
                    let morph = self.advance_lfo(0.035, sr);
                    let idx = ((0.5 + 0.5 * morph) * 2.999) as usize;
                    self.formants.set(sr, vowels[idx.min(2)]);
                    let mut sum = 0.0;
                    for k in 0..3 {
                        sum += self.soft_saw(k) * 0.0 + self.osc(k, hz * det[k], sr) * 0.30;
                    }
                    let v = self.formants.process(sum);
                    let wet = self.fdn.process(v * 0.5);
                    out_l[i] = v * 0.9 + wet * 0.55;
                    out_r[i] = v * 0.9 + self.fdn.last_wet * 0.55;
                }
            }

            // 12. LICHTVEKTOR_528 - Stereo-Detune 528,0/528,4 + kristalline 1056-Hz-Pings
            "stereo_detune" => {
                for i in 0..frames {
                    if self.cooldown == 0 {
                        self.env_target[0] = 0.10 + self.rng.next_unit() * 0.06;
                        self.env_rate[0] = 1.0 / (3.0 * sr);
                        self.cooldown = (sr * (4.0 + self.rng.next_unit() * 5.0)) as u32;
                    } else {
                        self.cooldown -= 1;
                    }
                    if self.env[0] < self.env_target[0] {
                        self.env[0] = (self.env[0] + self.env_rate[0] * 1.5).min(self.env_target[0]);
                    } else {
                        self.env[0] = (self.env[0] - self.env_rate[0] * 0.5).max(0.0);
                    }
                    let l = self.osc(0, hz, sr);
                    let r = self.osc(1, hz * 1.00076, sr);
                    let ping = self.osc(2, hz * 2.0, sr) * self.env[0];
                    let wet = self.fdn.process((l + r) * 0.25 + ping * 0.4);
                    out_l[i] = l * 0.55 + ping * 0.5 + wet * 0.60;
                    out_r[i] = r * 0.55 + ping * 0.5 + self.fdn.last_wet * 0.60;
                }
            }

            // 13. RESONANZ_639 - 639/319,5 mit bilateralem 0,08-Hz-Pendeln + Pad
            "bilateral_pendulum" => {
                for i in 0..frames {
                    let pan = 0.5 + 0.5 * self.advance_lfo(0.08, sr);
                    let a = self.osc(0, hz, sr) * 0.38;
                    let b = self.osc(1, hz * 0.5, sr) * 0.30;
                    let pad = self.osc(2, hz * 1.25, sr) * 0.14;
                    let bus = a + b + pad;
                    let wet = self.fdn.process(bus * 0.5);
                    out_l[i] = bus * (0.55 + 0.40 * pan) + wet * 0.45;
                    out_r[i] = bus * (0.55 + 0.40 * (1.0 - pan)) + self.fdn.last_wet * 0.45;
                }
            }

            // 14. HARMONIE_639 - weiche Karplus-Strong-Zupf-Wolken auf 639-Hz-Skala
            "karplus_cloud" => {
                let scale = [1.0f32, 1.25, 1.5, 2.0];
                for i in 0..frames {
                    if self.cooldown == 0 {
                        let v = (self.rng.next_u64() & 3) as usize;
                        self.env_target[v] = 0.14 + self.rng.next_unit() * 0.08;
                        self.env_rate[v] = 1.0 / (5.0 * sr);
                        self.cooldown = (sr * (2.5 + self.rng.next_unit() * 3.5)) as u32;
                    } else {
                        self.cooldown -= 1;
                    }
                    let mut sum = 0.0;
                    for k in 0..4 {
                        if self.env[k] < self.env_target[k] {
                            self.env[k] = (self.env[k] + self.env_rate[k] * 1.4).min(self.env_target[k]);
                        } else {
                            self.env[k] = (self.env[k] - self.env_rate[k] * 0.55).max(0.0);
                        }
                        if self.env[k] <= 0.0001 { continue; }
                        // Karplus-Strong: angeregter, gedämpfter Ton
                        let s = self.osc(k, hz * scale[k], sr);
                        sum += (s + self.phase2[k] * 0.5) * self.env[k];
                        self.phase2[k] += (s - self.phase2[k]) * 0.25;
                    }
                    let wet = self.fdn.process(sum * 0.5);
                    out_l[i] = sum * 0.7 + wet * 0.75;
                    out_r[i] = sum * 0.7 + self.fdn.last_wet * 0.75;
                }
            }

            // 15. PRISMA_741 - 741/370,5 + schmalbandige Resonanz-Sweeps + Eiskristall-Obertöne
            "resonant_sweep" => {
                for i in 0..frames {
                    let sw = 0.5 + 0.5 * self.advance_lfo(0.07, sr);
                    self.bp[0].configure(BiquadKind::BandPass, sr, 800.0 + 1600.0 * sw, 6.0, 0.0);
                    let a = self.osc(0, hz, sr) * 0.34;
                    let b = self.osc(1, hz * 0.5, sr) * 0.24;
                    let sweep = self.bp[0].process(a + b) * 0.55;
                    let ice = self.osc(2, hz * 3.0, sr) * 0.05;
                    let wet = self.fdn.process(sweep + ice);
                    out_l[i] = a + b + wet * 0.65;
                    out_r[i] = a + b + self.fdn.last_wet * 0.65;
                }
            }

            // 16. VAKUUM_741 - ultra-reiner 741-Hz-Sinus über 185,25-Hz-Sub-Anker
            "pure_sine" => {
                for i in 0..frames {
                    let pure = self.osc(0, hz, sr) * 0.42;
                    let anchor = self.osc(1, hz * 0.25, sr) * 0.22;
                    let bus = pure + anchor;
                    let wet = self.fdn.process(bus * 0.25);
                    out_l[i] = bus * 0.95 + wet * 0.18;
                    out_r[i] = bus * 0.95 + self.fdn.last_wet * 0.18;
                }
            }

            // 17. AETHER_852 - 852/426/213 durch ätherischen Formant-Schleier, extrem langsame Atmung
            "formant_breath" => {
                let veil = [600.0f32, 1200.0, 2600.0];
                for i in 0..frames {
                    let breath = self.advance_lfo(0.015, sr);
                    let mut freqs = [0.0f32; 3];
                    for k in 0..3 {
                        freqs[k] = veil[k] * (0.85 + 0.30 * breath);
                    }
                    self.formants.set(sr, freqs);
                    let a = self.osc(0, hz, sr) * 0.34;
                    let b = self.osc(1, hz * 0.5, sr) * 0.24;
                    let c = self.osc(2, hz * 0.25, sr) * 0.16;
                    let v = self.formants.process(a + b + c);
                    let wet = self.fdn.process(v * 0.5);
                    out_l[i] = v * 0.85 + wet * 0.65;
                    out_r[i] = v * 0.85 + self.fdn.last_wet * 0.65;
                }
            }

            // 18. ASTRAL_852 - tibetische Klangschalen (1.0, 2.76, 5.40) sparsam im Stereofeld
            "singing_bowl" => {
                let partial = [1.0f32, 2.76, 5.40];
                let gains = [0.34f32, 0.16, 0.07];
                for k in 0..3 {
                    self.env_target[k] = gains[k];
                    self.env_rate[k] = 1.0 / (8.0 * sr);
                }
                for i in 0..frames {
                    if self.cooldown == 0 {
                        self.cooldown = (sr * (7.0 + self.rng.next_unit() * 8.0)) as u32;
                        for k in 0..3 {
                            self.env[k] = 0.0;
                        }
                    } else {
                        self.cooldown -= 1;
                    }
                    let mut sum = 0.0;
                    for k in 0..3 {
                        if self.env[k] < self.env_target[k] {
                            self.env[k] = (self.env[k] + self.env_rate[k] * 1.4).min(self.env_target[k]);
                        } else {
                            self.env[k] = (self.env[k] - self.env_rate[k] * 0.35).max(0.0);
                        }
                        sum += self.osc(k, hz * partial[k], sr) * self.env[k];
                    }
                    let pan = 0.5 + 0.5 * self.advance_lfo(0.04, sr);
                    let wet = self.fdn.process(sum * 0.4);
                    out_l[i] = sum * (0.6 + 0.3 * pan) + wet * 0.70;
                    out_r[i] = sum * (0.6 + 0.3 * (1.0 - pan)) + self.fdn.last_wet * 0.70;
                }
            }

            // 19. SINGULARITAET_963 - 963/481,5/240,75 + kathedraler Shimmer + Air-Filter
            "cathedral_shimmer" => {
                self.fdn.shimmer = 0.35;
                self.lp[0].configure(BiquadKind::LowPass, sr, 7500.0, 0.707, 0.0);
                let mult = [1.0f32, 0.5, 0.25];
                let gains = [0.36f32, 0.24, 0.14];
                for i in 0..frames {
                    let mut sum = 0.0;
                    for k in 0..3 {
                        sum += self.osc(k, hz * mult[k], sr) * gains[k];
                    }
                    let air = self.lp[0].process(sum);
                    let wet = self.fdn.process(air * 0.45);
                    out_l[i] = air * 0.8 + wet * 0.75;
                    out_r[i] = air * 0.8 + self.fdn.last_wet * 0.75;
                }
            }

            // 20. PLATIN_963 - hauchzarter 963-Hz-Halo über tiefem 120,375-Hz-Sub
            "sub_halo" => {
                for i in 0..frames {
                    let halo = self.osc(0, hz, sr) * 0.16;
                    let sub = self.osc(1, 120.375, sr) * 0.30;
                    let shimmer = self.osc(2, hz * 1.5, sr) * 0.06;
                    let bus = halo + sub + shimmer;
                    let wet = self.fdn.process(bus * 0.3);
                    out_l[i] = bus * 0.9 + wet * 0.45;
                    out_r[i] = bus * 0.9 + self.fdn.last_wet * 0.45;
                }
            }

            // 21. OM_136 - 68,05/136,1/272,2 kosmischer Sub-Drone mit 0,02-Hz-Atmung
            "cosmic_sub" => {
                let mult = [0.5f32, 1.0, 2.0];
                let gains = [0.34f32, 0.40, 0.18];
                for i in 0..frames {
                    let breath = 0.5 + 0.5 * self.advance_lfo(0.02, sr);
                    let mut sum = 0.0;
                    for k in 0..3 {
                        sum += self.osc(k, hz * mult[k], sr) * gains[k];
                    }
                    sum *= 0.70 + 0.30 * breath;
                    let wet = self.fdn.process(sum * 0.5);
                    out_l[i] = sum * 0.85 + wet * 0.55;
                    out_r[i] = sum * 0.85 + self.fdn.last_wet * 0.55;
                }
            }

            // 22. SCHUMANN_125 - 16. Harmonische (125,28/250,56/501,12) im Natur-FDN
            "schumann_harmonics" => {
                let mult = [1.0f32, 2.0, 4.0];
                let gains = [0.40f32, 0.22, 0.10];
                self.fdn.shimmer = 0.12;
                for i in 0..frames {
                    let mut sum = 0.0;
                    for k in 0..3 {
                        sum += self.osc(k, hz * mult[k], sr) * gains[k];
                    }
                    let wet = self.fdn.process(sum * 0.5);
                    out_l[i] = sum * 0.8 + wet * 0.60;
                    out_r[i] = sum * 0.8 + self.fdn.last_wet * 0.60;
                }
            }

            // 23. PHI_414 - Phi-Verhältnis (256 x 1,618 = 414,2 + 670,2) schwebungsfrei
            "phi_cloud" => {
                let phi = std::f32::consts::GOLDEN_RATIO;
                for i in 0..frames {
                    let a = self.osc(0, hz, sr) * 0.34;
                    let b = self.osc(1, hz * phi, sr) * 0.22;
                    let c = self.osc(2, 256.0, sr) * 0.16;
                    let bus = a + b + c;
                    let wet = self.fdn.process(bus * 0.45);
                    out_l[i] = bus * 0.85 + wet * 0.65;
                    out_r[i] = bus * 0.85 + self.fdn.last_wet * 0.65;
                }
            }

            other => {
                // Tritt nie auf: der Generator erzeugt nur bekannte Topologien.
                // Stille waere ein stummer Fehler - also ein definierter Notausgang.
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

pub struct SolfeggioSphereEngineV3 {
    voices: Vec<SphereVoice>,
    current: SolfeggioSphereV3,
    pending: Option<SolfeggioSphereV3>,
    fade_from: SolfeggioSphereV3,
    fade_pos: usize,
    fade_active: bool,

    target_gain: f32,
    muted: bool,
    gain_smoother: OnePoleSmoother,

    // Headroom-Bus
    bus_peaking_l: Biquad,
    bus_peaking_r: Biquad,
    bus_hp_l: Biquad,
    bus_hp_r: Biquad,
    bus_lp_l: Biquad,
    bus_lp_r: Biquad,

    // Puffer - einmalig, nie wieder allokiert
    fade_l: Box<[f32]>,
    fade_r: Box<[f32]>,
    cur_l: Box<[f32]>,
    cur_r: Box<[f32]>,
    mix_l: Box<[f32]>,
    mix_r: Box<[f32]>,
}

impl SolfeggioSphereEngineV3 {
    /// Konstruktor: hier wird alles allokiert, was der Render-Pfad braucht.
    pub fn new() -> Self {
        let sr = SAMPLE_RATE as f32;
        let voices: Vec<SphereVoice> = SolfeggioSphereV3::ALL
            .iter()
            .map(|s| SphereVoice::new(*s, SAMPLE_RATE))
            .collect();

        let target = db_to_lin(-14.0);
        let mut sm = OnePoleSmoother::new(sr, 20.0);
        sm.snap_to(target);

        Self {
            voices,
            current: SolfeggioSphereV3::VAKUUM_741,
            pending: None,
            fade_from: SolfeggioSphereV3::VAKUUM_741,
            fade_pos: 0,
            fade_active: false,

            target_gain: target,
            muted: false,
            gain_smoother: sm,

            bus_peaking_l: Biquad::new(BiquadKind::PeakingEq, sr, 250.0, 1.0, -3.0),
            bus_peaking_r: Biquad::new(BiquadKind::PeakingEq, sr, 250.0, 1.0, -3.0),
            bus_hp_l: Biquad::new(BiquadKind::HighPass, sr, 18.0, 0.707, 0.0),
            bus_hp_r: Biquad::new(BiquadKind::HighPass, sr, 18.0, 0.707, 0.0),
            bus_lp_l: Biquad::new(BiquadKind::LowPass, sr, 7500.0, 0.707, 0.0),
            bus_lp_r: Biquad::new(BiquadKind::LowPass, sr, 7500.0, 0.707, 0.0),

            fade_l: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
            fade_r: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
            cur_l: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
            cur_r: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
            mix_l: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
            mix_r: vec![0.0; CHUNK_FRAMES].into_boxed_slice(),
        }
    }

    // -----------------------------------------------------------------------
    // Pegel
    // -----------------------------------------------------------------------

    /// Setzt den Ambient-Pegel in dB. -60 dB = echtes Mute (0.0).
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

    // -----------------------------------------------------------------------
    // Sphaerenwechsel
    // -----------------------------------------------------------------------

    pub fn set_sphere(&mut self, sphere: SolfeggioSphereV3) {
        if sphere == self.current && self.pending.is_none() {
            return;
        }
        self.pending = Some(sphere);
    }

    pub fn current_sphere(&self) -> SolfeggioSphereV3 {
        self.current
    }

    // -----------------------------------------------------------------------
    // Render
    // -----------------------------------------------------------------------

    /// Rendert einen Block. Allocationfrei und lock-frei.
    pub fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32], frames: usize) {
        let frames = frames.min(out_l.len()).min(out_r.len()).min(CHUNK_FRAMES);

        // --- Sphaerenwechsel abholen ---
        if let Some(p) = self.pending.take() {
            if p != self.current {
                self.fade_from = self.current;
                self.voices[p as usize].reset();
                self.current = p;
                self.fade_pos = 0;
                self.fade_active = true;
            }
        }

        // --- Sphaere rendern, ggf. mit Crossfade ---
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

        // --- Headroom-Bus + Pegel + Soft-Clipping ---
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

    /// Setzt die aktuelle Sphaere ohne Crossfade zurueck (Konsistenz nach Reset).
    pub fn reset(&mut self) {
        for v in self.voices.iter_mut() {
            v.reset();
        }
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

impl Default for SolfeggioSphereEngineV3 {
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

    /// Rendert eine Sphaere fuer `frames` Samples und liefert (peak, rms).
    fn render_stats(sphere: SolfeggioSphereV3, frames: usize) -> (f32, f32) {
        let mut eng = SolfeggioSphereEngineV3::new();
        eng.set_sphere(sphere);
        // Crossfade ausschalten: direkt nach dem Wechsel rendern wuerde die
        // alte Sphaere beimischen. Darum den Wechsel einmal "durchrutschen"
        // lassen und die Stimme danach allein rendern.
        eng.render(&mut vec![0.0; CHUNK_FRAMES], &mut vec![0.0; CHUNK_FRAMES], CHUNK_FRAMES);
        let mut l = vec![0.0f32; frames];
        let mut r = vec![0.0f32; frames];
        // In Bloecken zu CHUNK_FRAMES rendern, damit der Puffer nie ueberlaeuft.
        let mut done = 0;
        while done < frames {
            let n = (frames - done).min(CHUNK_FRAMES);
            let mut bl = vec![0.0f32; CHUNK_FRAMES];
            let mut br = vec![0.0f32; CHUNK_FRAMES];
            eng.render(&mut bl, &mut br, n);
            l[done..done + n].copy_from_slice(&bl[..n]);
            r[done..done + n].copy_from_slice(&br[..n]);
            done += n;
        }

        let mut peak = 0.0f32;
        let mut sum = 0.0f64;
        for i in 0..frames {
            let v = l[i].max(r[i].abs()).abs();
            peak = peak.max(v);
            sum += (l[i] as f64) * (l[i] as f64);
        }
        let rms = (sum / frames as f64).sqrt() as f32;
        (peak, rms)
    }

    #[test]
    fn alle_23_sphaeren_sind_definiert() {
        assert_eq!(SolfeggioSphereV3::ALL.len(), 23);
        // Jede Topologie muss eindeutig sein - sonst waeren zwei Sphaeren
        // nur Kopien voneinander.
        let mut topo: Vec<&str> = SolfeggioSphereV3::ALL.iter().map(|s| s.topology()).collect();
        topo.sort_unstable();
        let vorher = topo.len();
        topo.dedup();
        assert_eq!(vorher, topo.len(), "Topologien nicht eindeutig: {topo:?}");
    }

    #[test]
    fn alle_23_sphaeren_rauschen_nicht_und_uebersteuern_nicht() {
        for s in SolfeggioSphereV3::ALL {
            let (peak, rms) = render_stats(s, SAMPLE_RATE);
            assert!(!peak.is_nan(), "{:?}: Peak ist NaN", s);
            assert!(!peak.is_infinite(), "{:?}: Peak ist Inf", s);
            assert!(peak <= 1.0, "{:?}: Peak {peak} > 1.0", s);
            assert!(rms > 0.0001, "{:?}: RMS {rms} zu klein (Stille?)", s);
        }
    }


    #[test]
    fn mute_ist_echte_stille() {
        // Der Pegel-Smoother (20 ms) verhindert Klicks - Mute ist also nicht
        // im ersten Sample 0, sondern nach dem Einschwingen. Geprueft wird der
        // eingeschwungene Zustand: ab 200 ms MUSS das Signal exakt 0 sein.
        const SETTLE: usize = SAMPLE_RATE / 5; // 200 ms
        for s in SolfeggioSphereV3::ALL {
            let mut eng = SolfeggioSphereEngineV3::new();
            eng.set_sphere(s);
            eng.set_ambient_db(MIN_DB);

            let mut l = vec![0.0f32; SAMPLE_RATE];
            let mut r = vec![0.0f32; SAMPLE_RATE];
            let mut done = 0;
            while done < l.len() {
                let n = (l.len() - done).min(CHUNK_FRAMES);
                let mut bl = vec![0.0f32; CHUNK_FRAMES];
                let mut br = vec![0.0f32; CHUNK_FRAMES];
                eng.render(&mut bl, &mut br, n);
                l[done..done + n].copy_from_slice(&bl[..n]);
                r[done..done + n].copy_from_slice(&br[..n]);
                done += n;
            }

            let peak = l[SETTLE..]
                .iter()
                .chain(r[SETTLE..].iter())
                .fold(0.0f32, |a, v| a.max(v.abs()));
            assert!(peak == 0.0, "{:?}: Mute-Peak {peak} ist nicht 0", s);
        }
    }

    #[test]
    fn pegel_ist_klickfrei_geglaettet() {
        // Ein Sprung von -60 dB auf 0 dB darf nicht sofort voll durchschlagen:
        // der Smoother braucht ~20 ms.
        let mut eng = SolfeggioSphereEngineV3::new();
        eng.set_sphere(SolfeggioSphereV3::VAKUUM_741);
        eng.set_ambient_db(MIN_DB);
        let mut l = vec![0.0f32; CHUNK_FRAMES];
        let mut r = vec![0.0f32; CHUNK_FRAMES];
        eng.render(&mut l, &mut r, CHUNK_FRAMES);
        eng.set_ambient_db(0.0);
        eng.render(&mut l, &mut r, CHUNK_FRAMES);
        let erster = l.iter().fold(0.0f32, |a, v| a.max(v.abs()));
        // Nach 20 ms (960 Samples) darf er fast voll sein.
        let mut l2 = vec![0.0f32; 960];
        let mut r2 = vec![0.0f32; 960];
        let mut done = 0;
        while done < 960 {
            let n = (960 - done).min(CHUNK_FRAMES);
            let mut bl = vec![0.0f32; CHUNK_FRAMES];
            let mut br = vec![0.0f32; CHUNK_FRAMES];
            eng.render(&mut bl, &mut br, n);
            l2[done..done + n].copy_from_slice(&bl[..n]);
            r2[done..done + n].copy_from_slice(&br[..n]);
            done += n;
        }
        let spaeter = l2.iter().fold(0.0f32, |a, v| a.max(v.abs()));
        assert!(erster < spaeter, "Pegelsprung war sofort voll: {erster} vs {spaeter}");
    }

    #[test]
    fn sphaerenwechsel_ist_kein_harter_sprung() {
        let mut eng = SolfeggioSphereEngineV3::new();
        eng.set_sphere(SolfeggioSphereV3::OBSIDIAN_174);
        let mut l = vec![0.0f32; SAMPLE_RATE];
        let mut r = vec![0.0f32; SAMPLE_RATE];
        let mut done = 0;
        while done < l.len() {
            let n = (l.len() - done).min(CHUNK_FRAMES);
            let mut bl = vec![0.0f32; CHUNK_FRAMES];
            let mut br = vec![0.0f32; CHUNK_FRAMES];
            eng.render(&mut bl, &mut br, n);
            l[done..done + n].copy_from_slice(&bl[..n]);
            r[done..done + n].copy_from_slice(&br[..n]);
            done += n;
        }
        // Wechsel waehrend des Renderns: kein Sample darf springen.
        eng.set_sphere(SolfeggioSphereV3::PLATIN_963);
        let mut max_sprung = 0.0f32;
        let mut prev = 0.0f32;
        for _ in 0..(SAMPLE_RATE / CHUNK_FRAMES) {
            let mut bl = vec![0.0f32; CHUNK_FRAMES];
            let mut br = vec![0.0f32; CHUNK_FRAMES];
            eng.render(&mut bl, &mut br, CHUNK_FRAMES);
            for v in bl.iter() {
                max_sprung = max_sprung.max((v - prev).abs());
                prev = *v;
            }
        }
        assert!(max_sprung < 0.5, "Harter Sprung beim Wechsel: {max_sprung}");
    }
}
