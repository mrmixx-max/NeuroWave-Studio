//! Vol. 6 — Göttliche Klangsphären DSP-Engine (`DivineSphereEngineV6`).
//!
//! 48.000 Hz Stereo, 100 % prozedural, Zero-Allocation & Lock-Free im Render-Pfad.
//! Alle 36 Göttlichen Klangsphären sind in reiner Naturton-Stimmung (Just Intonation),
//! mit seidigen Vokal-Formanten, kathedralem Shimmer-FDN-Hall, Harfen-Resonanzen
//! und tibetischen Klangschalen konstruiert — warm, sakral, majestätisch und frei
//! von harschen oder dissonanten Artefakten.

use crate::spheres_v6_data::DivineSphereV6;
use std::f64::consts::TAU;

pub const SAMPLE_RATE: usize = 48_000;
pub const CHUNK_FRAMES: usize = 512;
pub const MIN_DB: f32 = -60.0;
pub const MAX_DB: f32 = 6.0;
const CROSSFADE_SECONDS: f32 = 1.5;
// Literal bewusst identisch zur Android-Fassung (DivineSpheresV6.kt), damit beide Plattformen dieselben Bits rechnen.
#[allow(clippy::approx_constant)]
const PHI: f64 = 1.618_033_988_749_895;

/// LFO-Startphasen (0, π/2, π, π/4). Literale bewusst identisch zur Android-Fassung.
#[allow(clippy::approx_constant)]
const LFO_START_PHASES: [f64; 4] = [0.0, 1.570_796_3, 3.141_592_6, 0.785_398_2];

#[inline]
fn db_to_linear(db: f32) -> f32 {
    if db <= MIN_DB + 0.001 {
        0.0
    } else {
        let clamped = db.clamp(MIN_DB, MAX_DB);
        10.0f32.powf(clamped / 20.0)
    }
}

/// Deterministischer Xorshift64-Zufallsgenerator ohne Allokation.
#[derive(Clone, Copy)]
pub struct FastRng {
    state: u64,
}

impl FastRng {
    pub fn new(seed: u64) -> Self {
        Self {
            state: if seed == 0 { 0x9E37_79B9_7F4A_7C15 } else { seed },
        }
    }

    #[inline]
    pub fn next_u64(&mut self) -> u64 {
        let mut x = self.state;
        x ^= x << 13;
        x ^= x >> 7;
        x ^= x << 17;
        self.state = x;
        x
    }

    #[inline]
    pub fn next_unipolar(&mut self) -> f32 {
        ((self.next_u64() >> 40) as f32) * (1.0 / 16_777_216.0)
    }

    #[inline]
    pub fn next_bipolar(&mut self) -> f32 {
        self.next_unipolar() * 2.0 - 1.0
    }
}

/// Klickfreier One-Pole-Smoother (~20 ms Zeitkonstante) mit exaktem Null-Snap.
#[derive(Clone, Copy)]
pub struct OnePoleSmoother {
    current: f32,
    target: f32,
    coeff: f32,
}

impl OnePoleSmoother {
    pub fn new(sample_rate: f32, time_ms: f32, initial: f32) -> Self {
        let tau = (time_ms * 0.001 * sample_rate).max(1.0);
        let coeff = 1.0 - (-1.0 / tau).exp();
        Self {
            current: initial,
            target: initial,
            coeff,
        }
    }

    #[inline]
    pub fn set_target(&mut self, target: f32) {
        self.target = target;
    }

    #[inline]
    #[allow(dead_code)]
    pub fn reset(&mut self, value: f32) {
        self.current = value;
        self.target = value;
    }

    #[inline]
    pub fn next(&mut self) -> f32 {
        self.current += (self.target - self.current) * self.coeff;
        if (self.target - self.current).abs() < 1e-6 {
            self.current = self.target;
        }
        self.current
    }
}

/// Direct-Form-II-Transposed Biquad-Filter (Zero-Allocation).
#[derive(Clone, Copy)]
pub struct BiquadFilter {
    b0: f32,
    b1: f32,
    b2: f32,
    a1: f32,
    a2: f32,
    z1: f32,
    z2: f32,
}

impl BiquadFilter {
    pub fn identity() -> Self {
        Self {
            b0: 1.0,
            b1: 0.0,
            b2: 0.0,
            a1: 0.0,
            a2: 0.0,
            z1: 0.0,
            z2: 0.0,
        }
    }

    pub fn lowpass(sr: f32, cutoff_hz: f32, q: f32) -> Self {
        let mut f = Self::identity();
        f.set_lowpass(sr, cutoff_hz, q);
        f
    }

    pub fn bandpass(sr: f32, center_hz: f32, q: f32) -> Self {
        let mut f = Self::identity();
        f.set_bandpass(sr, center_hz, q);
        f
    }

    pub fn peaking(sr: f32, center_hz: f32, q: f32, gain_db: f32) -> Self {
        let mut f = Self::identity();
        f.set_peaking(sr, center_hz, q, gain_db);
        f
    }

    pub fn set_lowpass(&mut self, sr: f32, cutoff_hz: f32, q: f32) {
        let fc = cutoff_hz.clamp(20.0, sr * 0.45);
        let w0 = std::f32::consts::TAU * fc / sr;
        let cos_w = w0.cos();
        let alpha = w0.sin() / (2.0 * q.max(0.1));
        let a0 = 1.0 + alpha;
        self.b0 = ((1.0 - cos_w) * 0.5) / a0;
        self.b1 = (1.0 - cos_w) / a0;
        self.b2 = self.b0;
        self.a1 = (-2.0 * cos_w) / a0;
        self.a2 = (1.0 - alpha) / a0;
    }

    pub fn set_bandpass(&mut self, sr: f32, center_hz: f32, q: f32) {
        let fc = center_hz.clamp(40.0, sr * 0.42);
        let w0 = std::f32::consts::TAU * fc / sr;
        let cos_w = w0.cos();
        let alpha = w0.sin() / (2.0 * q.max(0.25));
        let a0 = 1.0 + alpha;
        self.b0 = alpha / a0;
        self.b1 = 0.0;
        self.b2 = -alpha / a0;
        self.a1 = (-2.0 * cos_w) / a0;
        self.a2 = (1.0 - alpha) / a0;
    }

    pub fn set_peaking(&mut self, sr: f32, center_hz: f32, q: f32, gain_db: f32) {
        let fc = center_hz.clamp(20.0, sr * 0.45);
        let a = 10.0f32.powf(gain_db / 40.0);
        let w0 = std::f32::consts::TAU * fc / sr;
        let cos_w = w0.cos();
        let alpha = w0.sin() / (2.0 * q.max(0.1));
        let a0 = 1.0 + alpha / a;
        self.b0 = (1.0 + alpha * a) / a0;
        self.b1 = (-2.0 * cos_w) / a0;
        self.b2 = (1.0 - alpha * a) / a0;
        self.a1 = (-2.0 * cos_w) / a0;
        self.a2 = (1.0 - alpha / a) / a0;
    }

    #[inline]
    pub fn process(&mut self, x: f32) -> f32 {
        let y = self.b0 * x + self.z1;
        self.z1 = self.b1 * x - self.a1 * y + self.z2;
        self.z2 = self.b2 * x - self.a2 * y;
        y
    }

    pub fn reset(&mut self) {
        self.z1 = 0.0;
        self.z2 = 0.0;
    }
}

/// 18-Hz-DC-Blocker (1-Pol-Hochpass) gegen Sub-Drift.
#[derive(Clone, Copy)]
struct DcBlocker {
    x1: f32,
    y1: f32,
    r: f32,
}

impl DcBlocker {
    fn new(sr: f32) -> Self {
        let r = 1.0 - (std::f32::consts::TAU * 18.0 / sr).min(0.05);
        Self { x1: 0.0, y1: 0.0, r }
    }

    #[inline]
    fn process(&mut self, x: f32) -> f32 {
        let y = x - self.x1 + self.r * self.y1;
        self.x1 = x;
        self.y1 = y;
        y
    }

    #[allow(dead_code)]
    fn reset(&mut self) {
        self.x1 = 0.0;
        self.y1 = 0.0;
    }
}

/// 3 samtige Chor-Formant-Filter mit glattem Vokal-Morphing (U <-> O <-> A).
pub struct SacredFormantBank {
    sr: f32,
    f_l: [BiquadFilter; 3],
    f_r: [BiquadFilter; 3],
    last_morph: f32,
    update_counter: u32,
}

impl SacredFormantBank {
    pub fn new(sr: f32) -> Self {
        let mut bank = Self {
            sr,
            f_l: [BiquadFilter::identity(); 3],
            f_r: [BiquadFilter::identity(); 3],
            last_morph: -1.0,
            update_counter: 0,
        };
        bank.update_formants(0.0);
        bank
    }

    fn update_formants(&mut self, morph: f32) {
        let m = morph.clamp(0.0, 2.0);
        // 0 = U (320, 720, 2250), 1 = O (450, 850, 2450), 2 = A (700, 1150, 2600)
        let (c1, c2, c3) = if m <= 1.0 {
            (
                320.0 + (450.0 - 320.0) * m,
                720.0 + (850.0 - 720.0) * m,
                2250.0 + (2450.0 - 2250.0) * m,
            )
        } else {
            let t = m - 1.0;
            (
                450.0 + (700.0 - 450.0) * t,
                850.0 + (1150.0 - 850.0) * t,
                2450.0 + (2600.0 - 2450.0) * t,
            )
        };
        let freqs = [c1, c2, c3];
        let qs = [4.2, 5.0, 6.2];
        for i in 0..3 {
            self.f_l[i].set_bandpass(self.sr, freqs[i], qs[i]);
            self.f_r[i].set_bandpass(self.sr, freqs[i] * 1.008, qs[i]);
        }
        self.last_morph = m;
    }

    #[inline]
    pub fn process(&mut self, in_l: f32, in_r: f32, morph: f32) -> (f32, f32) {
        self.update_counter = self.update_counter.wrapping_add(1);
        if self.update_counter.is_multiple_of(64) && (morph - self.last_morph).abs() > 0.004 {
            self.update_formants(morph);
        }
        let ol = self.f_l[0].process(in_l) * 1.55
            + self.f_l[1].process(in_l) * 0.95
            + self.f_l[2].process(in_l) * 0.32;
        let or = self.f_r[0].process(in_r) * 1.55
            + self.f_r[1].process(in_r) * 0.95
            + self.f_r[2].process(in_r) * 0.32;
        (ol, or)
    }

    pub fn reset(&mut self) {
        for i in 0..3 {
            self.f_l[i].reset();
            self.f_r[i].reset();
        }
    }
}

/// 4-Kanal-Primzahl-Kathedral-FDN mit warmer Dämpfung und +1-Oktav-Shimmer-Tap.
pub struct CathedralShimmerFdn {
    lines: [Vec<f32>; 4],
    write_idx: [usize; 4],
    damp: [f32; 4],
    shimmer_read: [f32; 2],
    shimmer_lp: [f32; 2],
}

impl CathedralShimmerFdn {
    const PRIMES: [usize; 4] = [1511, 2131, 2909, 3677];

    pub fn new(sr: usize) -> Self {
        let scale = (sr as f64) / (SAMPLE_RATE as f64);
        let lens = [
            ((Self::PRIMES[0] as f64 * scale).round() as usize).max(256),
            ((Self::PRIMES[1] as f64 * scale).round() as usize).max(384),
            ((Self::PRIMES[2] as f64 * scale).round() as usize).max(512),
            ((Self::PRIMES[3] as f64 * scale).round() as usize).max(640),
        ];
        Self {
            lines: [
                vec![0.0; lens[0]],
                vec![0.0; lens[1]],
                vec![0.0; lens[2]],
                vec![0.0; lens[3]],
            ],
            write_idx: [0; 4],
            damp: [0.0; 4],
            shimmer_read: [0.0; 2],
            shimmer_lp: [0.0; 2],
        }
    }

    #[inline]
    pub fn process(
        &mut self,
        in_l: f32,
        in_r: f32,
        feedback: f32,
        damp_coeff: f32,
        shimmer_amount: f32,
    ) -> (f32, f32) {
        let fb = feedback.clamp(0.25, 0.88);
        let d = damp_coeff.clamp(0.08, 0.65);

        let mut rd = [0.0f32; 4];
        for (c, r) in rd.iter_mut().enumerate() {
            let idx = self.write_idx[c];
            let s = self.lines[c][idx];
            self.damp[c] += (s - self.damp[c]) * d;
            *r = self.damp[c];
        }

        // +1-Oktav-Shimmer-Tap via 2x-Lesezeiger mit weichem Dual-Window-Crossfade
        let mut shim_l = 0.0f32;
        let mut shim_r = 0.0f32;
        if shimmer_amount > 0.001 {
            for k in 0..2 {
                let c = k * 2;
                let len = self.lines[c].len();
                let len_f = len as f32;
                self.shimmer_read[k] += 2.0;
                if self.shimmer_read[k] >= len_f {
                    self.shimmer_read[k] -= len_f;
                }
                let p1 = self.shimmer_read[k];
                let p2 = (p1 + len_f * 0.5) % len_f;
                let i1 = p1 as usize;
                let i2 = p2 as usize;
                let f1 = p1 - i1 as f32;
                let f2 = p2 - i2 as f32;
                let s1 = self.lines[c][i1] * (1.0 - f1) + self.lines[c][(i1 + 1) % len] * f1;
                let s2 = self.lines[c][i2] * (1.0 - f2) + self.lines[c][(i2 + 1) % len] * f2;
                let w1 = (std::f32::consts::PI * (p1 / len_f)).sin();
                let w2 = (std::f32::consts::PI * (p2 / len_f)).sin();
                let raw = (s1 * w1 * w1 + s2 * w2 * w2) * 0.65;
                self.shimmer_lp[k] += (raw - self.shimmer_lp[k]) * 0.22;
                if k == 0 {
                    shim_l = self.shimmer_lp[k];
                } else {
                    shim_r = self.shimmer_lp[k];
                }
            }
        }

        // Orthogonale 4x4-Hadamard-Rückkopplungsmatrix
        let h0 = 0.5 * (rd[0] + rd[1] + rd[2] + rd[3]);
        let h1 = 0.5 * (rd[0] - rd[1] + rd[2] - rd[3]);
        let h2 = 0.5 * (rd[0] + rd[1] - rd[2] - rd[3]);
        let h3 = 0.5 * (rd[0] - rd[1] - rd[2] + rd[3]);

        let inject = [
            in_l + h0 * fb + shim_l * shimmer_amount * 0.42,
            in_r + h1 * fb + shim_r * shimmer_amount * 0.42,
            in_l * 0.7 + in_r * 0.3 + h2 * fb,
            in_r * 0.7 + in_l * 0.3 + h3 * fb,
        ];

        for (c, &inj) in inject.iter().enumerate() {
            let idx = self.write_idx[c];
            self.lines[c][idx] = inj.clamp(-2.5, 2.5);
            self.write_idx[c] = (idx + 1) % self.lines[c].len();
        }

        let out_l = (rd[0] + rd[2]) * 0.46 + shim_l * shimmer_amount * 0.55;
        let out_r = (rd[1] + rd[3]) * 0.46 + shim_r * shimmer_amount * 0.55;
        (out_l, out_r)
    }

    pub fn reset(&mut self) {
        for c in 0..4 {
            self.lines[c].fill(0.0);
            self.write_idx[c] = 0;
            self.damp[c] = 0.0;
        }
        self.shimmer_read = [0.0; 2];
        self.shimmer_lp = [0.0; 2];
    }
}

/// Weiche prozedurale Äther-Harfen-Resonanz (Karplus-Strong + harmonischer Ausklang).
pub struct CelestialPluck {
    sr: f32,
    lines: [Vec<f32>; 3],
    lens: [usize; 3],
    pos: [usize; 3],
    lp: [f32; 3],
    pan: [f32; 3],
    next_voice: usize,
}

impl CelestialPluck {
    const MAX_DELAY: usize = 1024;

    pub fn new(sr: f32) -> Self {
        Self {
            sr,
            lines: [
                vec![0.0; Self::MAX_DELAY],
                vec![0.0; Self::MAX_DELAY],
                vec![0.0; Self::MAX_DELAY],
            ],
            lens: [128; 3],
            pos: [0; 3],
            lp: [0.0; 3],
            pan: [0.35, 0.5, 0.65],
            next_voice: 0,
        }
    }

    pub fn trigger(&mut self, freq_hz: f32, amp: f32, pan: f32) {
        let v = self.next_voice;
        self.next_voice = (self.next_voice + 1) % 3;
        let period = ((self.sr / freq_hz.clamp(110.0, 2400.0)).round() as usize)
            .clamp(16, Self::MAX_DELAY - 1);
        self.lens[v] = period;
        self.pos[v] = 0;
        self.lp[v] = 0.0;
        self.pan[v] = pan.clamp(0.15, 0.85);
        // Samtiger Sinus-Burst statt hartem Klick — garantiert harfenweiche Transiente
        for i in 0..period {
            let ph = (i as f32) / (period as f32);
            let win = (std::f32::consts::PI * ph).sin();
            let exc = (std::f32::consts::TAU * ph).sin() * 0.78
                + (std::f32::consts::TAU * ph * 2.0).sin() * 0.22;
            self.lines[v][i] = exc * win * amp;
        }
    }

    #[inline]
    pub fn process(&mut self) -> (f32, f32) {
        let mut out_l = 0.0f32;
        let mut out_r = 0.0f32;
        for v in 0..3 {
            let len = self.lens[v];
            let p = self.pos[v];
            let p_next = (p + 1) % len;
            let s = 0.5 * (self.lines[v][p] + self.lines[v][p_next]);
            self.lp[v] = (self.lp[v] * 0.25 + s * 0.75) * 0.9982;
            self.lines[v][p] = self.lp[v];
            self.pos[v] = p_next;
            let pan = self.pan[v];
            out_l += self.lp[v] * (1.0 - pan);
            out_r += self.lp[v] * pan;
        }
        (out_l, out_r)
    }

    pub fn reset(&mut self) {
        for v in 0..3 {
            self.lines[v].fill(0.0);
            self.pos[v] = 0;
            self.lp[v] = 0.0;
        }
    }
}

/// Harmonischer tibetischer Klangschalen-Modal-Resonator (12 s Ausklang).
pub struct SingingBowlModal {
    sr: f64,
    base_hz: f64,
    phases_l: [f64; 4],
    phases_r: [f64; 4],
    age_sec: f64,
    active: bool,
    amp: f32,
}

impl SingingBowlModal {
    const RATIOS: [f64; 4] = [1.0, 2.0, 2.756, 4.0];
    const GAINS: [f32; 4] = [0.62, 0.24, 0.10, 0.04];
    const DECAYS: [f64; 4] = [0.18, 0.28, 0.42, 0.65];

    pub fn new(sr: f64) -> Self {
        Self {
            sr,
            base_hz: 213.0,
            phases_l: [0.0; 4],
            phases_r: [0.0; 4],
            age_sec: 12.0,
            active: false,
            amp: 0.0,
        }
    }

    pub fn strike(&mut self, base_hz: f64, amp: f32) {
        self.base_hz = base_hz.clamp(80.0, 1200.0);
        self.age_sec = 0.0;
        self.active = true;
        self.amp = amp;
    }

    #[inline]
    pub fn process(&mut self) -> (f32, f32) {
        if !self.active || self.age_sec > 14.0 {
            return (0.0, 0.0);
        }
        let inv_sr = 1.0 / self.sr;
        let atk = (self.age_sec / 0.085).min(1.0) as f32;
        let mut l = 0.0f32;
        let mut r = 0.0f32;
        for m in 0..4 {
            let f = self.base_hz * Self::RATIOS[m];
            let detune = 0.14 + m as f64 * 0.05;
            self.phases_l[m] += TAU * (f - detune) * inv_sr;
            self.phases_r[m] += TAU * (f + detune) * inv_sr;
            if self.phases_l[m] >= TAU {
                self.phases_l[m] -= TAU;
            }
            if self.phases_r[m] >= TAU {
                self.phases_r[m] -= TAU;
            }
            let env = (-self.age_sec * Self::DECAYS[m]).exp() as f32;
            l += (self.phases_l[m].sin() as f32) * Self::GAINS[m] * env;
            r += (self.phases_r[m].sin() as f32) * Self::GAINS[m] * env;
        }
        self.age_sec += inv_sr;
        (l * atk * self.amp, r * atk * self.amp)
    }

    pub fn reset(&mut self) {
        self.phases_l = [0.0; 4];
        self.phases_r = [0.0; 4];
        self.age_sec = 14.0;
        self.active = false;
    }
}

/// Vorallozierter Stimmen-Slot für eine aktive Göttliche Klangsphäre.
struct SphereVoice {
    sr: f64,
    inv_sr: f64,
    sphere: DivineSphereV6,
    phases_l: [f64; 8],
    phases_r: [f64; 8],
    lfo: [f64; 4],
    brown_l: f32,
    brown_r: f32,
    lp_l: BiquadFilter,
    lp_r: BiquadFilter,
    bp_l: BiquadFilter,
    bp_r: BiquadFilter,
    formants: SacredFormantBank,
    fdn: CathedralShimmerFdn,
    pluck: CelestialPluck,
    bowl: SingingBowlModal,
    rng: FastRng,
    event_timer: f64,
    step_idx: usize,
    filter_tick: u32,
}

impl SphereVoice {
    fn new(sr: usize, sphere: DivineSphereV6, seed: u64) -> Self {
        let srf = sr as f32;
        let mut v = Self {
            sr: sr as f64,
            inv_sr: 1.0 / (sr as f64),
            sphere,
            phases_l: [0.0; 8],
            phases_r: [0.0; 8],
            lfo: LFO_START_PHASES,
            brown_l: 0.0,
            brown_r: 0.0,
            lp_l: BiquadFilter::lowpass(srf, 700.0, 0.707),
            lp_r: BiquadFilter::lowpass(srf, 700.0, 0.707),
            bp_l: BiquadFilter::bandpass(srf, 528.0, 1.6),
            bp_r: BiquadFilter::bandpass(srf, 528.0, 1.6),
            formants: SacredFormantBank::new(srf),
            fdn: CathedralShimmerFdn::new(sr),
            pluck: CelestialPluck::new(srf),
            bowl: SingingBowlModal::new(sr as f64),
            rng: FastRng::new(seed),
            event_timer: 0.0,
            step_idx: 0,
            filter_tick: 0,
        };
        v.configure_for(sphere);
        v
    }

    fn configure_for(&mut self, sphere: DivineSphereV6) {
        self.sphere = sphere;
        self.phases_l = [0.0; 8];
        self.phases_r = [0.0; 8];
        self.lfo = LFO_START_PHASES;
        self.brown_l = 0.0;
        self.brown_r = 0.0;
        self.event_timer = 0.0;
        self.step_idx = 0;
        self.filter_tick = 0;
        self.formants.reset();
        self.fdn.reset();
        self.pluck.reset();
        self.bowl.reset();

        let srf = self.sr as f32;
        match sphere {
            DivineSphereV6::EISERNER_THRON_174 => {
                self.lp_l.set_lowpass(srf, 700.0, 0.72);
                self.lp_r.set_lowpass(srf, 700.0, 0.72);
            }
            DivineSphereV6::DIAMANT_BASTION_174 => {
                self.lp_l.set_lowpass(srf, 145.0, 0.707);
                self.lp_r.set_lowpass(srf, 145.0, 0.707);
            }
            DivineSphereV6::KOENIGSNACHT_DELTA_136 => {
                self.lp_l.set_lowpass(srf, 440.0, 0.707);
                self.lp_r.set_lowpass(srf, 440.0, 0.707);
            }
            DivineSphereV6::DIAMANT_LOGOS_741 => {
                self.bp_l.set_bandpass(srf, 480.0, 1.5);
                self.bp_r.set_bandpass(srf, 495.0, 1.5);
            }
            DivineSphereV6::MONOLITH_GLOCKEN_852 => {
                self.bowl.strike(213.0, 0.42);
            }
            DivineSphereV6::GENESIS_HARFE_639 => {
                self.pluck.trigger(319.5, 0.40, 0.42);
            }
            DivineSphereV6::FUELLE_TEMPEL_528 => {
                self.pluck.trigger(528.0, 0.32, 0.55);
            }
            DivineSphereV6::SCHWERT_DER_KLARHEIT_528 => {
                self.pluck.trigger(1056.0, 0.24, 0.50);
            }
            DivineSphereV6::AURORA_BOREALIS_528 => {
                self.bp_l.set_bandpass(srf, 720.0, 1.3);
                self.bp_r.set_bandpass(srf, 750.0, 1.3);
                self.pluck.trigger(1056.0, 0.24, 0.38);
            }
            DivineSphereV6::ATLANTIS_TIEFSEE_174 => {
                self.lp_l.set_lowpass(srf, 240.0, 0.72);
                self.lp_r.set_lowpass(srf, 240.0, 0.72);
            }
            DivineSphereV6::MOOSWALD_DAEMMERUNG_256 => {
                self.bp_l.set_bandpass(srf, 680.0, 1.2);
                self.bp_r.set_bandpass(srf, 720.0, 1.2);
                self.pluck.trigger(320.0, 0.28, 0.44);
            }
            DivineSphereV6::KRISTALL_GROTTE_639 => {
                self.bowl.strike(159.75, 0.36);
                self.pluck.trigger(639.0, 0.26, 0.58);
            }
            DivineSphereV6::LOTUS_TEICH_417 => {
                self.bowl.strike(208.5, 0.34);
                self.pluck.trigger(417.0, 0.28, 0.40);
            }
            DivineSphereV6::VULKAN_HERZ_174 => {
                self.lp_l.set_lowpass(srf, 210.0, 0.707);
                self.lp_r.set_lowpass(srf, 210.0, 0.707);
            }
            DivineSphereV6::AETHER_REGEN_741 => {
                self.bp_l.set_bandpass(srf, 1650.0, 0.9);
                self.bp_r.set_bandpass(srf, 1780.0, 0.9);
                self.pluck.trigger(741.0, 0.22, 0.35);
            }
            DivineSphereV6::ELYSIUM_HORIZONT_528 => {
                self.pluck.trigger(528.0, 0.30, 0.50);
            }
            _ => {
                self.lp_l.set_lowpass(srf, 2400.0, 0.707);
                self.lp_r.set_lowpass(srf, 2400.0, 0.707);
            }
        }
    }

    #[inline]
    fn osc_stereo(&mut self, idx: usize, freq_hz: f64, detune_hz: f64) -> (f32, f32) {
        self.phases_l[idx] += TAU * (freq_hz - detune_hz).max(12.0) * self.inv_sr;
        self.phases_r[idx] += TAU * (freq_hz + detune_hz).max(12.0) * self.inv_sr;
        if self.phases_l[idx] >= TAU {
            self.phases_l[idx] -= TAU;
        }
        if self.phases_r[idx] >= TAU {
            self.phases_r[idx] -= TAU;
        }
        (self.phases_l[idx].sin() as f32, self.phases_r[idx].sin() as f32)
    }

    #[inline]
    fn adv_lfo(&mut self, idx: usize, hz: f64) -> f32 {
        self.lfo[idx] += TAU * hz * self.inv_sr;
        if self.lfo[idx] >= TAU {
            self.lfo[idx] -= TAU;
        }
        self.lfo[idx].sin() as f32
    }

    #[inline]
    fn stack_harmonics(&mut self, freqs: &[f64], amps: &[f32], detune_base: f64) -> (f32, f32) {
        let mut l = 0.0f32;
        let mut r = 0.0f32;
        for (i, (&f, &a)) in freqs.iter().zip(amps.iter()).enumerate() {
            let d = detune_base * (1.0 + i as f64 * 0.16);
            let (sl, sr) = self.osc_stereo(i, f, d);
            l += sl * a;
            r += sr * a;
        }
        (l, r)
    }

    #[inline]
    fn next_brown(&mut self) -> (f32, f32) {
        let wl = self.rng.next_bipolar();
        let wr = self.rng.next_bipolar();
        self.brown_l = (self.brown_l * 0.992 + wl * 0.055).clamp(-1.0, 1.0);
        self.brown_r = (self.brown_r * 0.992 + wr * 0.055).clamp(-1.0, 1.0);
        (self.brown_l, self.brown_r)
    }

    #[inline]
    fn tick(&mut self) -> (f32, f32) {
        use DivineSphereV6 as S;
        self.event_timer += self.inv_sr;
        self.filter_tick = self.filter_tick.wrapping_add(1);

        match self.sphere {
            // === SÄULE I — ALLWISSENHEIT (1–6) ===
            S::ASTRAL_SCHACHBRETT_432 => {
                let b = 0.85 + 0.15 * self.adv_lfo(0, 0.024);
                let (dl, dr) = self.stack_harmonics(
                    &[54.0, 108.0, 216.0, 432.0, 648.0],
                    &[0.18, 0.28, 0.30, 0.20, 0.10],
                    0.16,
                );
                let (wl, wr) = self.fdn.process(dl * 0.55, dr * 0.55, 0.78, 0.24, 0.18);
                ((dl * 0.55 + wl * 0.52) * b, (dr * 0.55 + wr * 0.52) * b)
            }
            S::OMNISCIENCE_HALO_741 => {
                let halo_b = 0.82 + 0.18 * self.adv_lfo(0, 0.031);
                let (sub_l, sub_r) = self.osc_stereo(0, 92.625, 0.11);
                let (mid_l, mid_r) = self.osc_stereo(1, 185.25, 0.14);
                let (hi_l, hi_r) = self.osc_stereo(2, 741.0, 0.22);
                let (air_l, air_r) = self.osc_stereo(3, 1111.5, 0.26);
                let dl = sub_l * 0.38 + mid_l * 0.14 + hi_l * 0.22 * halo_b + air_l * 0.06;
                let dr = sub_r * 0.38 + mid_r * 0.14 + hi_r * 0.22 * halo_b + air_r * 0.06;
                let (wl, wr) = self.fdn.process(dl * 0.45, dr * 0.45, 0.74, 0.26, 0.14);
                (dl * 0.62 + wl * 0.42, dr * 0.62 + wr * 0.42)
            }
            S::DIAMANT_LOGOS_741 => {
                let breath = 0.5 + 0.5 * self.adv_lfo(0, 0.02);
                if self.filter_tick.is_multiple_of(64) {
                    let cf = 360.0 + breath * 540.0;
                    self.bp_l.set_bandpass(self.sr as f32, cf, 1.45);
                    self.bp_r.set_bandpass(self.sr as f32, cf * 1.03, 1.45);
                }
                let (dl, dr) = self.stack_harmonics(
                    &[92.625, 185.25, 370.5, 741.0],
                    &[0.18, 0.32, 0.28, 0.22],
                    0.18,
                );
                let fl = self.bp_l.process(dl);
                let fr = self.bp_r.process(dr);
                let (wl, wr) = self.fdn.process(fl * 0.6, fr * 0.6, 0.72, 0.30, 0.10);
                (dl * 0.40 + fl * 0.35 + wl * 0.40, dr * 0.40 + fr * 0.35 + wr * 0.40)
            }
            S::AKASHA_ARCHIV_528 => {
                // 6-Sekunden Glasharmonika-Swell (1/6 Hz)
                let swell = 0.52 + 0.48 * self.adv_lfo(0, 1.0 / 6.0);
                let (dl, dr) = self.stack_harmonics(
                    &[132.0, 264.0, 528.0, 792.0, 1056.0],
                    &[0.24, 0.32, 0.26, 0.11 * swell, 0.07 * swell],
                    0.15,
                );
                let (wl, wr) = self.fdn.process(dl * 0.55, dr * 0.55, 0.80, 0.22, 0.20);
                (dl * 0.52 + wl * 0.54, dr * 0.52 + wr * 0.54)
            }
            S::PARADOX_AETHER_417 => {
                // Ruhiger Shepard-Oktav-Drift über 4 Oktav-Lagen (36 s Zyklus)
                let (base_l, base_r) = self.stack_harmonics(
                    &[104.25, 208.5, 417.0],
                    &[0.26, 0.30, 0.18],
                    0.17,
                );
                let drift = (self.event_timer / 36.0).fract();
                let mut sh_l = 0.0f32;
                let mut sh_r = 0.0f32;
                for k in 0..4 {
                    let u = (drift + k as f64 * 0.25).fract();
                    let w = (std::f64::consts::PI * u).sin();
                    let amp = (w * w) as f32 * 0.13;
                    let f = 104.25 * 2.0f64.powf(u * 3.0);
                    let (sl, sr) = self.osc_stereo(3 + k, f, 0.14);
                    sh_l += sl * amp;
                    sh_r += sr * amp;
                }
                let (wl, wr) = self.fdn.process((base_l + sh_l) * 0.5, (base_r + sh_r) * 0.5, 0.82, 0.25, 0.16);
                ((base_l + sh_l) * 0.48 + wl * 0.56, (base_r + sh_r) * 0.48 + wr * 0.56)
            }
            S::ORAKEL_STERN_852 => {
                let morph = 0.5 + 0.5 * self.adv_lfo(0, 0.025); // U (0) -> O (1)
                let (dl, dr) = self.stack_harmonics(
                    &[106.5, 213.0, 426.0, 852.0],
                    &[0.26, 0.30, 0.24, 0.16],
                    0.19,
                );
                let (fl, fr) = self.formants.process(dl, dr, morph);
                let (wl, wr) = self.fdn.process(fl * 0.48, fr * 0.48, 0.78, 0.24, 0.22);
                (dl * 0.36 + fl * 0.34 + wl * 0.44, dr * 0.36 + fr * 0.34 + wr * 0.44)
            }

            // === SÄULE II — EISERNE SOUVERÄNITÄT (7–12) ===
            S::EISERNER_THRON_174 => {
                let b = 0.88 + 0.12 * self.adv_lfo(0, 0.019);
                let (dl, dr) = self.stack_harmonics(
                    &[43.5, 87.0, 174.0, 261.0, 348.0],
                    &[0.22, 0.34, 0.32, 0.18, 0.10],
                    0.15,
                );
                let fl = self.lp_l.process(dl);
                let fr = self.lp_r.process(dr);
                let (wl, wr) = self.fdn.process(fl * 0.45, fr * 0.45, 0.72, 0.18, 0.04);
                ((fl * 0.66 + wl * 0.42) * b, (fr * 0.66 + wr * 0.42) * b)
            }
            S::DIAMANT_BASTION_174 => {
                let (dl, dr) = self.stack_harmonics(
                    &[87.0, 174.0, 217.5, 348.0],
                    &[0.30, 0.32, 0.20, 0.10],
                    0.16,
                );
                let (bl, br) = self.next_brown();
                let sub_nl = self.lp_l.process(bl) * 0.28;
                let sub_nr = self.lp_r.process(br) * 0.28;
                let (wl, wr) = self.fdn.process(dl * 0.45, dr * 0.45, 0.70, 0.20, 0.06);
                (dl * 0.56 + sub_nl + wl * 0.38, dr * 0.56 + sub_nr + wr * 0.38)
            }
            S::NULLPUNKT_STILLE_963 => {
                let veil = 0.72 + 0.28 * self.adv_lfo(0, 0.016);
                let (s0l, s0r) = self.osc_stereo(0, 60.1875, 0.10);
                let (s1l, s1r) = self.osc_stereo(1, 120.375, 0.12);
                let (s2l, s2r) = self.osc_stereo(2, 963.0, 0.21);
                let dl = s0l * 0.42 + s1l * 0.20 + s2l * 0.15 * veil;
                let dr = s0r * 0.42 + s1r * 0.20 + s2r * 0.15 * veil;
                let (wl, wr) = self.fdn.process(dl * 0.42, dr * 0.42, 0.80, 0.24, 0.16);
                (dl * 0.56 + wl * 0.46, dr * 0.56 + wr * 0.46)
            }
            S::MAJESTAET_FEUER_396 => {
                let wow = 1.0 + 0.0022 * self.adv_lfo(0, 0.22) as f64;
                let (dl, dr) = self.stack_harmonics(
                    &[99.0 * wow, 198.0 * wow, 297.0 * wow, 396.0 * wow],
                    &[0.26, 0.34, 0.18, 0.20],
                    0.18,
                );
                let sat_l = (dl * 1.35).tanh() * 0.78;
                let sat_r = (dr * 1.35).tanh() * 0.78;
                let (wl, wr) = self.fdn.process(sat_l * 0.48, sat_r * 0.48, 0.74, 0.22, 0.08);
                (sat_l * 0.58 + wl * 0.44, sat_r * 0.58 + wr * 0.44)
            }
            S::KRONE_DER_EINSAMKEIT_136 => {
                let breath = 0.76 + 0.24 * self.adv_lfo(0, 0.018);
                let (dl, dr) = self.stack_harmonics(
                    &[68.05, 136.1, 204.15, 272.2],
                    &[0.30, 0.36, 0.20, 0.14],
                    0.14,
                );
                let (wl, wr) = self.fdn.process(dl * 0.50, dr * 0.50, 0.80, 0.20, 0.10);
                ((dl * 0.56 + wl * 0.48) * breath, (dr * 0.56 + wr * 0.48) * breath)
            }
            S::SCHWERT_DER_KLARHEIT_528 => {
                if self.event_timer >= 6.5 {
                    self.event_timer = 0.0;
                    let pan = 0.32 + self.rng.next_unipolar() * 0.36;
                    self.pluck.trigger(1056.0, 0.26, pan);
                }
                let (dl, dr) = self.stack_harmonics(&[132.0, 264.0, 528.0], &[0.18, 0.38, 0.30], 0.13);
                let (pl, pr) = self.pluck.process();
                let (wl, wr) = self.fdn.process((dl + pl) * 0.5, (dr + pr) * 0.5, 0.76, 0.26, 0.14);
                (dl * 0.54 + pl * 0.48 + wl * 0.44, dr * 0.54 + pr * 0.48 + wr * 0.44)
            }

            // === SÄULE III — GÖTTLICHES CHARISMA (13–18) ===
            S::IMPERIAL_SAMT_174 => {
                let b = 0.86 + 0.14 * self.adv_lfo(0, 0.022);
                // Reiner Dur-Add9-Akkord (0.5, 1, 5:4, 3:2, 9:4)
                let (dl, dr) = self.stack_harmonics(
                    &[87.0, 174.0, 217.5, 261.0, 391.5],
                    &[0.24, 0.30, 0.18, 0.18, 0.10],
                    0.26,
                );
                let (wl, wr) = self.fdn.process(dl * 0.52, dr * 0.52, 0.78, 0.22, 0.12);
                ((dl * 0.56 + wl * 0.48) * b, (dr * 0.56 + wr * 0.48) * b)
            }
            S::GOLDENER_CHOR_528 => {
                let morph = 1.0 + self.adv_lfo(0, 0.021); // 0..2: U <-> O <-> A
                let (dl, dr) = self.stack_harmonics(
                    &[132.0, 264.0, 264.20, 528.0, 528.20, 792.0],
                    &[0.18, 0.24, 0.20, 0.22, 0.16, 0.08],
                    0.20,
                );
                let (fl, fr) = self.formants.process(dl, dr, morph);
                let (wl, wr) = self.fdn.process(fl * 0.55, fr * 0.55, 0.80, 0.24, 0.18);
                (dl * 0.30 + fl * 0.42 + wl * 0.46, dr * 0.30 + fr * 0.42 + wr * 0.46)
            }
            S::SEELEN_SPIEGEL_852 => {
                let br_l = 0.78 + 0.22 * self.adv_lfo(0, 0.028);
                let br_r = 0.78 + 0.22 * self.adv_lfo(1, 0.028);
                let (dl, dr) = self.stack_harmonics(
                    &[106.5, 213.0, 426.0, 852.0],
                    &[0.20, 0.32, 0.28, 0.18],
                    0.17,
                );
                let (wl, wr) = self.fdn.process(dl * br_l * 0.5, dr * br_r * 0.5, 0.76, 0.26, 0.15);
                (dl * br_l * 0.54 + wl * 0.46, dr * br_r * 0.54 + wr * 0.46)
            }
            S::VENUS_DIPLOMATIE_639 => {
                let pan = 0.5 + 0.32 * self.adv_lfo(0, 0.06); // sanftes bilaterales 0,06-Hz-Wiegen
                let gl = (1.0 - pan).sqrt();
                let gr = pan.sqrt();
                let (dl, dr) = self.stack_harmonics(
                    &[159.75, 319.5, 479.25, 639.0],
                    &[0.26, 0.32, 0.18, 0.20],
                    0.16,
                );
                let (wl, wr) = self.fdn.process(dl * gl * 0.52, dr * gr * 0.52, 0.78, 0.24, 0.14);
                (dl * gl * 0.62 + wl * 0.46, dr * gr * 0.62 + wr * 0.46)
            }
            S::SZEPTER_MACHT_396 => {
                let (dl, dr) = self.stack_harmonics(
                    &[99.0, 198.0, 297.0, 396.0],
                    &[0.24, 0.38, 0.24, 0.14],
                    0.13,
                );
                let sl = (dl * 1.18).tanh() * 0.85;
                let sr = (dr * 1.18).tanh() * 0.85;
                let (wl, wr) = self.fdn.process(sl * 0.44, sr * 0.44, 0.72, 0.20, 0.06);
                (sl * 0.62 + wl * 0.40, sr * 0.62 + wr * 0.40)
            }
            S::AURA_SOLARIS_528 => {
                let glow = 0.84 + 0.16 * self.adv_lfo(0, 0.025);
                let (dl, dr) = self.stack_harmonics(
                    &[132.0, 264.0, 528.0, 792.0],
                    &[0.24, 0.32, 0.26, 0.14],
                    0.19,
                );
                let (wl, wr) = self.fdn.process(dl * 0.56, dr * 0.56, 0.82, 0.26, 0.26);
                ((dl * 0.50 + wl * 0.56) * glow, (dr * 0.50 + wr * 0.56) * glow)
            }

            // === SÄULE IV — REALITÄTS-ARCHITEKTUR (19–24) ===
            S::GOETTLICHE_BERUFUNG_963 => {
                let (dl, dr) = self.stack_harmonics(
                    &[120.375, 240.75, 481.5, 963.0],
                    &[0.26, 0.32, 0.24, 0.16],
                    0.18,
                );
                let (wl, wr) = self.fdn.process(dl * 0.56, dr * 0.56, 0.83, 0.26, 0.28);
                (dl * 0.48 + wl * 0.58, dr * 0.48 + wr * 0.58)
            }
            S::SCHOEPFER_LICHT_528 => {
                let bloom = 0.55 + 0.45 * self.adv_lfo(0, 0.02);
                // Reiner Just-Intonation Dur-Akkord: 264, 330 (5/4), 396 (3/2), 528 (2/1)
                let (dl, dr) = self.stack_harmonics(
                    &[132.0, 264.0, 330.0, 396.0, 528.0],
                    &[0.18, 0.28, 0.22 * bloom, 0.20 * bloom, 0.18],
                    0.17,
                );
                let (wl, wr) = self.fdn.process(dl * 0.54, dr * 0.54, 0.80, 0.24, 0.20);
                (dl * 0.52 + wl * 0.52, dr * 0.52 + wr * 0.52)
            }
            S::MATERIE_VERDICHTUNG_417 => {
                // Samtiges Warm-FM-Pad: Träger 208,5 Hz, Modulator 104,25 Hz, Index 0,18
                let (ml, mr) = self.osc_stereo(0, 104.25, 0.11);
                let (s0l, s0r) = self.osc_stereo(1, 104.25, 0.14);
                self.phases_l[2] += TAU * (208.5 - 0.15) * self.inv_sr;
                self.phases_r[2] += TAU * (208.5 + 0.15) * self.inv_sr;
                if self.phases_l[2] >= TAU { self.phases_l[2] -= TAU; }
                if self.phases_r[2] >= TAU { self.phases_r[2] -= TAU; }
                let fm_l = (self.phases_l[2] + (ml as f64) * 0.18).sin() as f32;
                let fm_r = (self.phases_r[2] + (mr as f64) * 0.18).sin() as f32;
                let (hi_l, hi_r) = self.osc_stereo(3, 417.0, 0.19);
                let dl = s0l * 0.26 + fm_l * 0.44 + hi_l * 0.16;
                let dr = s0r * 0.26 + fm_r * 0.44 + hi_r * 0.16;
                let (wl, wr) = self.fdn.process(dl * 0.50, dr * 0.50, 0.76, 0.22, 0.12);
                (dl * 0.56 + wl * 0.46, dr * 0.56 + wr * 0.46)
            }
            S::PHI_SYNCHRONIZITAET_414 => {
                let flow = 0.84 + 0.16 * self.adv_lfo(0, 0.026);
                let (dl, dr) = self.stack_harmonics(
                    &[128.0, 256.0, 256.0 * PHI, 256.0 * PHI * PHI],
                    &[0.24, 0.30, 0.24, 0.14],
                    0.18,
                );
                let (wl, wr) = self.fdn.process(dl * 0.54, dr * 0.54, 0.81, 0.25, 0.20);
                ((dl * 0.50 + wl * 0.54) * flow, (dr * 0.50 + wr * 0.54) * flow)
            }
            S::FUELLE_TEMPEL_528 => {
                const PENTA: [f32; 5] = [528.0, 594.0, 660.0, 792.0, 880.0];
                if self.event_timer >= 3.4 {
                    self.event_timer = 0.0;
                    let note = PENTA[self.step_idx % PENTA.len()];
                    self.step_idx = self.step_idx.wrapping_add(1);
                    let pan = 0.26 + self.rng.next_unipolar() * 0.48;
                    self.pluck.trigger(note, 0.30, pan);
                }
                let (dl, dr) = self.stack_harmonics(&[132.0, 264.0, 528.0], &[0.22, 0.34, 0.24], 0.16);
                let (pl, pr) = self.pluck.process();
                let (wl, wr) = self.fdn.process((dl + pl * 0.8) * 0.5, (dr + pr * 0.8) * 0.5, 0.84, 0.25, 0.20);
                (dl * 0.46 + pl * 0.42 + wl * 0.54, dr * 0.46 + pr * 0.42 + wr * 0.54)
            }
            S::GENESIS_HARFE_639 => {
                const HARP: [f32; 6] = [319.5, 359.4375, 399.375, 479.25, 532.5, 639.0];
                if self.event_timer >= 2.2 {
                    self.event_timer = 0.0;
                    let idx = (self.step_idx * 2 + (self.step_idx / 3)) % HARP.len();
                    self.step_idx = self.step_idx.wrapping_add(1);
                    let pan = 0.22 + self.rng.next_unipolar() * 0.56;
                    self.pluck.trigger(HARP[idx], 0.38, pan);
                }
                let (dl, dr) = self.stack_harmonics(&[159.75, 319.5], &[0.24, 0.28], 0.15);
                let (pl, pr) = self.pluck.process();
                let (wl, wr) = self.fdn.process((dl + pl) * 0.52, (dr + pr) * 0.52, 0.83, 0.26, 0.22);
                (dl * 0.40 + pl * 0.52 + wl * 0.54, dr * 0.40 + pr * 0.52 + wr * 0.54)
            }

            // === SÄULE V — BIOLOGISCHE UNSTERBLICHKEIT (25–30) ===
            S::ZELL_NEKTAR_285 => {
                let morph = 0.5 + 0.5 * self.adv_lfo(0, 0.022); // U -> O
                let (dl, dr) = self.stack_harmonics(
                    &[71.25, 142.5, 285.0, 427.5],
                    &[0.26, 0.34, 0.26, 0.12],
                    0.15,
                );
                let (fl, fr) = self.formants.process(dl, dr, morph);
                let (wl, wr) = self.fdn.process(fl * 0.50, fr * 0.50, 0.78, 0.22, 0.14);
                (dl * 0.42 + fl * 0.36 + wl * 0.44, dr * 0.42 + fr * 0.36 + wr * 0.44)
            }
            S::URKRAFT_VITAL_174 => {
                let pulse = 0.80 + 0.20 * self.adv_lfo(0, 0.04); // 0,04-Hz-Lebens-Puls
                let (dl, dr) = self.stack_harmonics(
                    &[87.0, 174.0, 261.0, 348.0],
                    &[0.32, 0.36, 0.20, 0.10],
                    0.17,
                );
                let (wl, wr) = self.fdn.process(dl * 0.46, dr * 0.46, 0.72, 0.20, 0.06);
                ((dl * 0.62 + wl * 0.40) * pulse, (dr * 0.62 + wr * 0.40) * pulse)
            }
            S::KOENIGSNACHT_DELTA_136 => {
                let b = 0.86 + 0.14 * self.adv_lfo(0, 0.015);
                let (dl, dr) = self.stack_harmonics(&[68.05, 136.1, 204.15], &[0.38, 0.42, 0.14], 0.12);
                let fl = self.lp_l.process(dl);
                let fr = self.lp_r.process(dr);
                let (wl, wr) = self.fdn.process(fl * 0.46, fr * 0.46, 0.78, 0.16, 0.0);
                ((fl * 0.62 + wl * 0.44) * b, (fr * 0.62 + wr * 0.44) * b)
            }
            S::GAIA_VAGUS_125 => {
                let surf = 0.35 + 0.65 * (0.5 + 0.5 * self.adv_lfo(0, 0.095));
                let (dl, dr) = self.stack_harmonics(&[62.64, 125.28, 250.56], &[0.30, 0.34, 0.18], 0.14);
                let (bl, br) = self.next_brown();
                let sl = self.lp_l.process(bl) * 0.22 * surf;
                let sr = self.lp_r.process(br) * 0.22 * surf;
                let (wl, wr) = self.fdn.process((dl + sl) * 0.48, (dr + sr) * 0.48, 0.76, 0.20, 0.08);
                (dl * 0.54 + sl + wl * 0.44, dr * 0.54 + sr + wr * 0.44)
            }
            S::PULSAR_REGENERATION_285 => {
                // 8-Sekunden-Swelling (0,125 Hz)
                let swell = 0.55 + 0.45 * self.adv_lfo(0, 0.125);
                let (dl, dr) = self.stack_harmonics(
                    &[142.5, 285.0, 427.5, 570.0],
                    &[0.28, 0.34, 0.22 * swell, 0.12 * swell],
                    0.16,
                );
                let (wl, wr) = self.fdn.process(dl * 0.52, dr * 0.52, 0.80, 0.24, 0.16);
                (dl * 0.52 + wl * 0.50, dr * 0.52 + wr * 0.50)
            }
            S::EWIGE_JUGEND_528 => {
                let sheen = 0.72 + 0.28 * self.adv_lfo(0, 0.03);
                let (dl, dr) = self.stack_harmonics(
                    &[132.0, 264.0, 528.0, 1056.0, 2112.0],
                    &[0.20, 0.34, 0.28, 0.09 * sheen, 0.04 * sheen],
                    0.16,
                );
                let (wl, wr) = self.fdn.process(dl * 0.52, dr * 0.52, 0.78, 0.30, 0.22);
                (dl * 0.54 + wl * 0.48, dr * 0.54 + wr * 0.48)
            }

            // === SÄULE VI — TRANSZENDENZ & HERMETIK (31–36) ===
            S::KRONEN_SINGULARITAET_963 => {
                let (dl, dr) = self.stack_harmonics(
                    &[120.375, 240.75, 481.5, 963.0],
                    &[0.24, 0.30, 0.24, 0.18],
                    0.20,
                );
                let (wl, wr) = self.fdn.process(dl * 0.55, dr * 0.55, 0.86, 0.25, 0.30);
                (dl * 0.44 + wl * 0.60, dr * 0.44 + wr * 0.60)
            }
            S::HERMETISCHE_LEERE_963 => {
                let aether = 0.70 + 0.30 * self.adv_lfo(0, 0.014);
                let (s0l, s0r) = self.osc_stereo(0, 60.1875, 0.10);
                let (s1l, s1r) = self.osc_stereo(1, 240.75, 0.12);
                let (s2l, s2r) = self.osc_stereo(2, 963.0, 0.18);
                let dl = s0l * 0.44 + s1l * 0.14 + s2l * 0.12 * aether;
                let dr = s0r * 0.44 + s1r * 0.14 + s2r * 0.12 * aether;
                let (wl, wr) = self.fdn.process(dl * 0.44, dr * 0.44, 0.84, 0.22, 0.18);
                (dl * 0.52 + wl * 0.50, dr * 0.52 + wr * 0.50)
            }
            S::KUNDALINI_STROM_963 => {
                let rise = 0.5 + 0.5 * self.adv_lfo(0, 0.024);
                let (dl, dr) = self.stack_harmonics(
                    &[136.1, 272.2, 481.5, 963.0],
                    &[
                        0.32 * (1.0 - 0.35 * rise),
                        0.28,
                        0.22 * (0.45 + 0.55 * rise),
                        0.16 * (0.25 + 0.75 * rise),
                    ],
                    0.18,
                );
                let (wl, wr) = self.fdn.process(dl * 0.55, dr * 0.55, 0.83, 0.25, 0.24);
                (dl * 0.48 + wl * 0.56, dr * 0.48 + wr * 0.56)
            }
            S::MONOLITH_GLOCKEN_852 => {
                const BOWLS: [f64; 3] = [213.0, 426.0, 284.0];
                if self.event_timer >= 9.2 {
                    self.event_timer = 0.0;
                    let f = BOWLS[self.step_idx % BOWLS.len()];
                    self.step_idx = self.step_idx.wrapping_add(1);
                    self.bowl.strike(f, 0.42);
                }
                let (fl_l, fl_r) = self.stack_harmonics(&[106.5, 213.0], &[0.24, 0.20], 0.13);
                let (bl, br) = self.bowl.process();
                let (wl, wr) = self.fdn.process((fl_l + bl) * 0.5, (fl_r + br) * 0.5, 0.82, 0.23, 0.14);
                (fl_l * 0.42 + bl * 0.56 + wl * 0.48, fl_r * 0.42 + br * 0.56 + wr * 0.48)
            }
            S::ASTRAL_TEMPEL_852 => {
                let mist_l = 0.82 + 0.18 * self.adv_lfo(0, 0.017);
                let mist_r = 0.82 + 0.18 * self.adv_lfo(1, 0.019);
                let (dl, dr) = self.stack_harmonics(
                    &[106.5, 213.0, 426.0, 852.0],
                    &[0.24, 0.30, 0.24, 0.16],
                    0.11,
                );
                let (wl, wr) = self.fdn.process(dl * mist_l * 0.52, dr * mist_r * 0.52, 0.85, 0.24, 0.20);
                (dl * mist_l * 0.46 + wl * 0.58, dr * mist_r * 0.46 + wr * 0.58)
            }
            S::EWIGE_ACHSE_136 => {
                let axis = 0.86 + 0.14 * self.adv_lfo(0, 0.012);
                let (dl, dr) = self.stack_harmonics(&[34.025, 68.05, 136.1, 204.15], &[0.20, 0.36, 0.34, 0.12], 0.11);
                let (wl, wr) = self.fdn.process(dl * 0.48, dr * 0.48, 0.82, 0.18, 0.06);
                ((dl * 0.56 + wl * 0.48) * axis, (dr * 0.56 + wr * 0.48) * axis)
            }
            S::SCHOPFER_KANAL_741 => {
                let breath = 0.5 + 0.5 * self.adv_lfo(0, 0.02);
                let (dl, dr) = self.stack_harmonics(&[185.25, 370.5, 741.0], &[0.18, 0.28, 0.30], 0.16);
                let (wl, wr) = self.fdn.process(dl * 0.55, dr * 0.55, 0.78, 0.24, 0.18);
                ((dl * 0.55 + wl * 0.52) * breath, (dr * 0.55 + wr * 0.52) * breath)
            }
            S::FULLE_RESONANZ_528 => {
                let swell = 0.6 + 0.4 * self.adv_lfo(0, 0.167);
                let (dl, dr) = self.stack_harmonics(&[132.0, 264.0, 528.0], &[0.20, 0.30, 0.35], 0.14);
                let (wl, wr) = self.fdn.process(dl * 0.50 * swell, dr * 0.50 * swell, 0.80, 0.22, 0.12);
                (dl * 0.60 + wl * 0.45, dr * 0.60 + wr * 0.45)
            }
            S::HEMISPHAEREN_KLANG_432 => {
                let b = 0.85 + 0.15 * self.adv_lfo(0, 0.024);
                let (dl, dr) = self.stack_harmonics(
                    &[54.0, 108.0, 216.0, 432.0, 648.0],
                    &[0.18, 0.28, 0.30, 0.20, 0.10],
                    0.16,
                );
                let (wl, wr) = self.fdn.process(dl * 0.55, dr * 0.55, 0.78, 0.24, 0.18);
                ((dl * 0.55 + wl * 0.52) * b, (dr * 0.55 + wr * 0.52) * b)
            }
            S::EREBUS_SCHATTEN_174 => {
                let pulse = 0.7 + 0.3 * self.adv_lfo(0, 0.04);
                let (dl, dr) = self.stack_harmonics(&[43.5, 87.0, 174.0, 261.0], &[0.25, 0.35, 0.30, 0.15], 0.12);
                let (wl, wr) = self.fdn.process(dl * 0.45, dr * 0.45, 0.85, 0.15, 0.08);
                ((dl * 0.50 + wl * 0.55) * pulse, (dr * 0.50 + wr * 0.55) * pulse)
            }

            // === SÄULE VII — FANTASTISCHE KLANGWELTEN (41–52) ===
            S::AURORA_BOREALIS_528 => {
                const AURORA_NOTES: [f32; 5] = [528.0, 660.0, 792.0, 1056.0, 1188.0];
                let sweep = 0.5 + 0.5 * self.adv_lfo(0, 0.019);
                let shimmer_breath = 0.78 + 0.22 * self.adv_lfo(1, 0.031);
                if (self.filter_tick & 63) == 0 {
                    let cf = 420.0 + sweep * 960.0;
                    self.bp_l.set_bandpass(self.sr as f32, cf, 1.35);
                    self.bp_r.set_bandpass(self.sr as f32, cf * 1.06, 1.35);
                }
                if self.event_timer >= 3.1 {
                    self.event_timer = 0.0;
                    let note = AURORA_NOTES[self.step_idx % AURORA_NOTES.len()];
                    self.step_idx = self.step_idx.wrapping_add(1);
                    let pan = 0.18 + self.rng.next_unipolar() * 0.64;
                    self.pluck.trigger(note, 0.25, pan);
                }
                let (dl, dr) = self.stack_harmonics(
                    &[132.0, 264.0, 396.0, 528.0, 792.0],
                    &[0.18, 0.28, 0.22 * shimmer_breath, 0.24, 0.12 * sweep],
                    0.19,
                );
                let (bl, br) = self.next_brown();
                let wind_l = self.bp_l.process(bl) * 0.18 * (0.55 + 0.45 * sweep);
                let wind_r = self.bp_r.process(br) * 0.18 * (0.55 + 0.45 * sweep);
                let (pl, pr) = self.pluck.process();
                let (wl, wr) = self.fdn.process(
                    (dl + wind_l + pl) * 0.50,
                    (dr + wind_r + pr) * 0.50,
                    0.86,
                    0.24,
                    0.28,
                );
                (
                    dl * 0.44 + wind_l + pl * 0.42 + wl * 0.58,
                    dr * 0.44 + wind_r + pr * 0.42 + wr * 0.58,
                )
            }
            S::ATLANTIS_TIEFSEE_174 => {
                let tide = 0.5 + 0.5 * self.adv_lfo(0, 0.028);
                let call_env = 0.25 + 0.75 * (0.5 + 0.5 * self.adv_lfo(1, 0.042));
                let whale_freq = 261.0 + 87.0 * (0.5 + 0.5 * self.adv_lfo(2, 0.041) as f64);
                if (self.filter_tick & 63) == 0 {
                    let lp_cut = 160.0 + tide * 180.0;
                    self.lp_l.set_lowpass(self.sr as f32, lp_cut, 0.72);
                    self.lp_r.set_lowpass(self.sr as f32, lp_cut * 1.04, 0.72);
                }
                let (base_l, base_r) = self.stack_harmonics(
                    &[43.5, 87.0, 174.0, 261.0],
                    &[0.24, 0.34, 0.28, 0.14],
                    0.14,
                );
                let (wh_l, wh_r) = self.osc_stereo(4, whale_freq, 0.22);
                let (fl, fr) = self.formants.process(
                    wh_l * 0.24 * call_env,
                    wh_r * 0.24 * call_env,
                    tide,
                );
                let (bl, br) = self.next_brown();
                let surf_l = self.lp_l.process(bl) * 0.32 * (0.6 + 0.4 * tide);
                let surf_r = self.lp_r.process(br) * 0.32 * (0.6 + 0.4 * tide);
                let (wl, wr) = self.fdn.process(
                    (base_l + fl + surf_l * 0.6) * 0.48,
                    (base_r + fr + surf_r * 0.6) * 0.48,
                    0.85,
                    0.36,
                    0.14,
                );
                (
                    base_l * 0.46 + surf_l + fl * 0.36 + wl * 0.52,
                    base_r * 0.46 + surf_r + fr * 0.36 + wr * 0.52,
                )
            }
            S::STERNENNEBEL_LYDIAN_432 => {
                let b1 = 0.62 + 0.38 * self.adv_lfo(0, 0.017);
                let b2 = 0.55 + 0.45 * self.adv_lfo(1, 0.0275);
                let b3 = 0.50 + 0.50 * self.adv_lfo(2, 0.044);
                let (dl, dr) = self.stack_harmonics(
                    &[108.0, 216.0, 270.0, 324.0, 432.0, 607.5],
                    &[0.22, 0.26 * b1, 0.20 * b2, 0.20 * b1, 0.18 * b3, 0.11 * b2],
                    0.18,
                );
                let (wl, wr) = self.fdn.process(dl * 0.52, dr * 0.52, 0.87, 0.22, 0.26);
                (dl * 0.46 + wl * 0.58, dr * 0.46 + wr * 0.58)
            }
            S::MOOSWALD_DAEMMERUNG_256 => {
                const FOREST_NOTES: [f32; 6] = [256.0, 288.0, 320.0, 384.0, 426.67, 512.0];
                let breeze = 0.5 + 0.5 * self.adv_lfo(0, 0.035);
                if (self.filter_tick & 63) == 0 {
                    let cf = 520.0 + breeze * 530.0;
                    self.bp_l.set_bandpass(self.sr as f32, cf, 1.2);
                    self.bp_r.set_bandpass(self.sr as f32, cf * 1.05, 1.2);
                }
                if self.event_timer >= 3.4 {
                    self.event_timer = 0.0;
                    let idx = (self.step_idx * 2 + (self.step_idx / 4)) % FOREST_NOTES.len();
                    self.step_idx = self.step_idx.wrapping_add(1);
                    let pan = 0.24 + self.rng.next_unipolar() * 0.52;
                    self.pluck.trigger(FOREST_NOTES[idx], 0.30, pan);
                }
                let (dl, dr) = self.stack_harmonics(
                    &[64.0, 128.0, 192.0, 256.0, 320.0],
                    &[0.20, 0.30, 0.24, 0.22, 0.12 * breeze],
                    0.15,
                );
                let (bl, br) = self.next_brown();
                let leaves_l = self.bp_l.process(bl) * 0.17 * (0.5 + 0.5 * breeze);
                let leaves_r = self.bp_r.process(br) * 0.17 * (0.5 + 0.5 * breeze);
                let (pl, pr) = self.pluck.process();
                let (wl, wr) = self.fdn.process(
                    (dl + leaves_l + pl) * 0.48,
                    (dr + leaves_r + pr) * 0.48,
                    0.82,
                    0.30,
                    0.14,
                );
                (
                    dl * 0.48 + leaves_l + pl * 0.44 + wl * 0.50,
                    dr * 0.48 + leaves_r + pr * 0.44 + wr * 0.50,
                )
            }
            S::KRISTALL_GROTTE_639 => {
                const GROTTO_NOTES: [f32; 5] = [319.5, 479.25, 639.0, 798.75, 958.5];
                const GROTTO_BOWLS: [f64; 3] = [159.75, 239.625, 319.5];
                if self.event_timer >= 2.8 {
                    self.event_timer = 0.0;
                    let note = GROTTO_NOTES[self.step_idx % GROTTO_NOTES.len()];
                    let pan = 0.20 + self.rng.next_unipolar() * 0.60;
                    self.pluck.trigger(note, 0.28, pan);
                    if self.step_idx % 3 == 0 {
                        let f = GROTTO_BOWLS[(self.step_idx / 3) % GROTTO_BOWLS.len()];
                        self.bowl.strike(f, 0.34);
                    }
                    self.step_idx = self.step_idx.wrapping_add(1);
                }
                let (dl, dr) = self.stack_harmonics(
                    &[159.75, 319.5, 479.25, 639.0],
                    &[0.22, 0.26, 0.18, 0.16],
                    0.16,
                );
                let (pl, pr) = self.pluck.process();
                let (bl, br) = self.bowl.process();
                let mix_l = dl * 0.44 + pl * 0.46 + bl * 0.54;
                let mix_r = dr * 0.44 + pr * 0.46 + br * 0.54;
                let (wl, wr) = self.fdn.process(mix_l * 0.58, mix_r * 0.58, 0.86, 0.24, 0.24);
                (mix_l * 0.54 + wl * 0.56, mix_r * 0.54 + wr * 0.56)
            }
            S::SERAPHIM_KATHE_963 => {
                let morph = 1.0 + self.adv_lfo(0, 0.016);
                let breath = 0.80 + 0.20 * self.adv_lfo(1, 0.023);
                let (dl, dr) = self.stack_harmonics(
                    &[120.375, 240.75, 300.9375, 361.125, 481.5, 963.0],
                    &[0.18, 0.24, 0.20, 0.20, 0.18, 0.11],
                    0.22,
                );
                let (fl, fr) = self.formants.process(dl, dr, morph);
                let (wl, wr) = self.fdn.process(
                    (dl * 0.35 + fl * 0.65) * 0.56,
                    (dr * 0.35 + fr * 0.65) * 0.56,
                    0.88,
                    0.22,
                    0.32,
                );
                (
                    (dl * 0.28 + fl * 0.40 + wl * 0.56) * breath,
                    (dr * 0.28 + fr * 0.40 + wr * 0.56) * breath,
                )
            }
            S::SOLAR_WIND_ORBIT_136 => {
                let orbit = 0.5 + 0.36 * self.adv_lfo(0, 0.021);
                let gl = (1.0 - orbit).sqrt();
                let gr = orbit.sqrt();
                let fm_idx = 0.10 + 0.18 * (0.5 + 0.5 * self.adv_lfo(1, 0.032) as f64);
                let (mod_l, mod_r) = self.osc_stereo(0, 136.1, 0.12);
                self.phases_l[1] += TAU * (272.2 - 0.16) * self.inv_sr;
                self.phases_r[1] += TAU * (272.2 + 0.16) * self.inv_sr;
                if self.phases_l[1] >= TAU {
                    self.phases_l[1] -= TAU;
                }
                if self.phases_r[1] >= TAU {
                    self.phases_r[1] -= TAU;
                }
                let fm_l = (self.phases_l[1] + (mod_l as f64) * fm_idx).sin() as f32;
                let fm_r = (self.phases_r[1] + (mod_r as f64) * fm_idx).sin() as f32;
                let (sub_l, sub_r) = self.osc_stereo(2, 68.05, 0.10);
                let (fifth_l, fifth_r) = self.osc_stereo(3, 204.15, 0.15);
                let dl = (sub_l * 0.28 + mod_l * 0.24 + fifth_l * 0.18 + fm_l * 0.30) * gl;
                let dr = (sub_r * 0.28 + mod_r * 0.24 + fifth_r * 0.18 + fm_r * 0.30) * gr;
                let (wl, wr) = self.fdn.process(dl * 0.55, dr * 0.55, 0.84, 0.24, 0.20);
                (dl * 0.58 + wl * 0.52, dr * 0.58 + wr * 0.52)
            }
            S::LOTUS_TEICH_417 => {
                const LOTUS_NOTES: [f32; 5] = [208.5, 234.56, 312.75, 417.0, 469.125];
                const LOTUS_BOWLS: [f64; 2] = [208.5, 312.75];
                let ripple = 0.82 + 0.18 * self.adv_lfo(0, 0.025);
                if self.event_timer >= 3.6 {
                    self.event_timer = 0.0;
                    let note = LOTUS_NOTES[(self.step_idx * 3) % LOTUS_NOTES.len()];
                    let pan = 0.25 + self.rng.next_unipolar() * 0.50;
                    self.pluck.trigger(note, 0.29, pan);
                    if self.step_idx % 3 == 0 {
                        let f = LOTUS_BOWLS[(self.step_idx / 3) % LOTUS_BOWLS.len()];
                        self.bowl.strike(f, 0.36);
                    }
                    self.step_idx = self.step_idx.wrapping_add(1);
                }
                let (dl, dr) = self.stack_harmonics(
                    &[104.25, 208.5, 312.75, 417.0],
                    &[0.22, 0.28, 0.18, 0.16],
                    0.14,
                );
                let (pl, pr) = self.pluck.process();
                let (bl, br) = self.bowl.process();
                let mix_l = dl * 0.44 * ripple + pl * 0.48 + bl * 0.52;
                let mix_r = dr * 0.44 * ripple + pr * 0.48 + br * 0.52;
                let (wl, wr) = self.fdn.process(mix_l * 0.52, mix_r * 0.52, 0.83, 0.26, 0.18);
                (mix_l * 0.54 + wl * 0.52, mix_r * 0.54 + wr * 0.52)
            }
            S::GALAXIS_SCHLEIER_852 => {
                let halo = 0.72 + 0.28 * self.adv_lfo(0, 0.018);
                let (base_l, base_r) = self.stack_harmonics(
                    &[53.25, 106.5, 213.0],
                    &[0.20, 0.28, 0.24],
                    0.15,
                );
                let drift = (self.event_timer / 48.0).fract();
                let mut sh_l = 0.0f32;
                let mut sh_r = 0.0f32;
                for k in 0..4 {
                    let u = (drift + k as f64 * 0.25).fract();
                    let w = (std::f64::consts::PI * u).sin();
                    let amp = (w * w) as f32 * 0.12;
                    let f = 106.5 * 2.0f64.powf(u * 3.0);
                    let (sl, sr) = self.osc_stereo(3 + k, f, 0.16);
                    sh_l += sl * amp;
                    sh_r += sr * amp;
                }
                let (st_l, st_r) = self.osc_stereo(7, 852.0, 0.24);
                let star_l = st_l * 0.11 * halo;
                let star_r = st_r * 0.11 * halo;
                let (wl, wr) = self.fdn.process(
                    (base_l + sh_l + star_l) * 0.50,
                    (base_r + sh_r + star_r) * 0.50,
                    0.87,
                    0.24,
                    0.26,
                );
                (
                    (base_l + sh_l + star_l) * 0.46 + wl * 0.58,
                    (base_r + sh_r + star_r) * 0.46 + wr * 0.58,
                )
            }
            S::VULKAN_HERZ_174 => {
                let heart = 0.76 + 0.24 * self.adv_lfo(0, 0.035);
                let (dl, dr) = self.stack_harmonics(
                    &[43.5, 87.0, 130.5, 174.0, 217.5],
                    &[0.26, 0.34, 0.22, 0.24, 0.12],
                    0.14,
                );
                let sat_l = (dl * 1.42).tanh() * 0.78;
                let sat_r = (dr * 1.42).tanh() * 0.78;
                let (bl, br) = self.next_brown();
                let rumble_l = self.lp_l.process(bl) * 0.28;
                let rumble_r = self.lp_r.process(br) * 0.28;
                let (wl, wr) = self.fdn.process(
                    (sat_l + rumble_l * 0.5) * 0.46,
                    (sat_r + rumble_r * 0.5) * 0.46,
                    0.78,
                    0.48,
                    0.06,
                );
                (
                    (sat_l * 0.56 + rumble_l + wl * 0.46) * heart,
                    (sat_r * 0.56 + rumble_r + wr * 0.46) * heart,
                )
            }
            S::AETHER_REGEN_741 => {
                const RAIN_NOTES: [f32; 6] = [370.5, 555.75, 741.0, 926.25, 1111.5, 1482.0];
                let rain_breath = 0.70 + 0.30 * self.adv_lfo(0, 0.033);
                if self.event_timer >= 1.9 {
                    self.event_timer = 0.0;
                    let note = RAIN_NOTES[(self.step_idx * 2 + 1) % RAIN_NOTES.len()];
                    self.step_idx = self.step_idx.wrapping_add(1);
                    let pan = 0.14 + self.rng.next_unipolar() * 0.72;
                    self.pluck.trigger(note, 0.22, pan);
                }
                let (dl, dr) = self.stack_harmonics(
                    &[92.625, 185.25, 370.5, 555.75, 741.0],
                    &[0.18, 0.26, 0.26, 0.14 * rain_breath, 0.18],
                    0.17,
                );
                let (bl, br) = self.next_brown();
                let rain_l = self.bp_l.process(self.rng.next_bipolar() * 0.32 + bl * 0.45) * 0.16 * rain_breath;
                let rain_r = self.bp_r.process(self.rng.next_bipolar() * 0.32 + br * 0.45) * 0.16 * rain_breath;
                let (pl, pr) = self.pluck.process();
                let (wl, wr) = self.fdn.process(
                    (dl + rain_l + pl) * 0.50,
                    (dr + rain_r + pr) * 0.50,
                    0.85,
                    0.22,
                    0.24,
                );
                (
                    dl * 0.46 + rain_l + pl * 0.42 + wl * 0.54,
                    dr * 0.46 + rain_r + pr * 0.42 + wr * 0.54,
                )
            }
            S::ELYSIUM_HORIZONT_528 => {
                const ELYSIUM_ARP: [f32; 6] = [264.0, 330.0, 396.0, 528.0, 594.0, 792.0];
                let bloom = 0.74 + 0.26 * self.adv_lfo(0, 0.020);
                let morph = 0.5 + 0.5 * self.adv_lfo(1, 0.017);
                if self.event_timer >= 2.4 {
                    self.event_timer = 0.0;
                    let note = ELYSIUM_ARP[self.step_idx % ELYSIUM_ARP.len()];
                    self.step_idx = self.step_idx.wrapping_add(1);
                    let pan = 0.20 + self.rng.next_unipolar() * 0.60;
                    self.pluck.trigger(note, 0.30, pan);
                }
                let (dl, dr) = self.stack_harmonics(
                    &[66.0, 132.0, 198.0, 264.0, 330.0, 528.0],
                    &[0.18, 0.24, 0.20, 0.24, 0.18 * bloom, 0.18],
                    0.20,
                );
                let (fl, fr) = self.formants.process(dl * 0.65, dr * 0.65, morph);
                let (pl, pr) = self.pluck.process();
                let sum_l = dl * 0.44 + fl * 0.32 + pl * 0.44;
                let sum_r = dr * 0.44 + fr * 0.32 + pr * 0.44;
                let (wl, wr) = self.fdn.process(sum_l * 0.56, sum_r * 0.56, 0.86, 0.24, 0.28);
                ((sum_l * 0.52 + wl * 0.56) * bloom, (sum_r * 0.52 + wr * 0.56) * bloom)
            }
        }
    }
}

/// Haupt-Engine für alle 52 Göttlichen & Fantastischen Klangsphären (48 kHz Stereo, Zero-Alloc).
pub struct DivineSphereEngineV6 {
    #[allow(dead_code)]
    sample_rate: usize,
    active_slot: usize,
    voices: [SphereVoice; 2],
    xfade_pos: usize,
    xfade_len: usize,
    gain_smoother: OnePoleSmoother,
    gain_db: f32,
    muted: bool,
    headroom_dip_l: BiquadFilter,
    headroom_dip_r: BiquadFilter,
    air_lp_l: BiquadFilter,
    air_lp_r: BiquadFilter,
    dc_l: DcBlocker,
    dc_r: DcBlocker,
}

impl DivineSphereEngineV6 {
    pub fn new() -> Self {
        Self::with_sample_rate(SAMPLE_RATE)
    }

    pub fn with_sample_rate(sample_rate: usize) -> Self {
        let sr = sample_rate.max(8_000);
        let srf = sr as f32;
        let xfade_len = ((CROSSFADE_SECONDS * srf).round() as usize).max(1);
        let init_db = -12.0f32;
        Self {
            sample_rate: sr,
            active_slot: 0,
            voices: [
                SphereVoice::new(sr, DivineSphereV6::ASTRAL_SCHACHBRETT_432, 0x5EED_0006_0001),
                SphereVoice::new(sr, DivineSphereV6::ASTRAL_SCHACHBRETT_432, 0x5EED_0006_0002),
            ],
            xfade_pos: xfade_len,
            xfade_len,
            gain_smoother: OnePoleSmoother::new(srf, 20.0, db_to_linear(init_db)),
            gain_db: init_db,
            muted: false,
            headroom_dip_l: BiquadFilter::peaking(srf, 250.0, 1.0, -3.0),
            headroom_dip_r: BiquadFilter::peaking(srf, 250.0, 1.0, -3.0),
            air_lp_l: BiquadFilter::lowpass(srf, 7200.0, 0.707),
            air_lp_r: BiquadFilter::lowpass(srf, 7200.0, 0.707),
            dc_l: DcBlocker::new(srf),
            dc_r: DcBlocker::new(srf),
        }
    }

    pub fn current(&self) -> DivineSphereV6 {
        self.voices[self.active_slot].sphere
    }

    pub fn set_sphere(&mut self, sphere: DivineSphereV6) {
        if self.voices[self.active_slot].sphere == sphere {
            return;
        }
        let next_slot = 1 - self.active_slot;
        self.voices[next_slot].configure_for(sphere);
        self.active_slot = next_slot;
        self.xfade_pos = 0;
    }

    pub fn set_ambient_db(&mut self, db: f32) {
        self.gain_db = db.clamp(MIN_DB, MAX_DB);
        self.refresh_gain_target();
    }

    pub fn set_ambient_muted(&mut self, muted: bool) {
        self.muted = muted;
        self.refresh_gain_target();
    }

    #[allow(dead_code)]
    pub fn set_muted(&mut self, muted: bool) {
        self.set_ambient_muted(muted);
    }

    fn refresh_gain_target(&mut self) {
        let lin = if self.muted { 0.0 } else { db_to_linear(self.gain_db) };
        self.gain_smoother.set_target(lin);
    }

    #[allow(dead_code)]
    pub fn reset(&mut self) {
        let cur = self.current();
        self.voices[0].configure_for(cur);
        self.voices[1].configure_for(cur);
        self.active_slot = 0;
        self.xfade_pos = self.xfade_len;
        self.headroom_dip_l.reset();
        self.headroom_dip_r.reset();
        self.air_lp_l.reset();
        self.air_lp_r.reset();
        self.dc_l.reset();
        self.dc_r.reset();
        self.refresh_gain_target();
    }

    /// Rendert `frames` Stereo-Samples (Zero-Allocation & Lock-Free).
    pub fn render(&mut self, out_l: &mut [f32], out_r: &mut [f32], frames: usize) {
        let n = frames.min(out_l.len()).min(out_r.len());
        let cur_idx = self.active_slot;
        let prev_idx = 1 - cur_idx;

        for i in 0..n {
            let (raw_l, raw_r) = if self.xfade_pos < self.xfade_len {
                let t = (self.xfade_pos as f32) / (self.xfade_len as f32);
                let ang = t * std::f32::consts::FRAC_PI_2;
                let g_in = ang.sin();
                let g_out = ang.cos();
                let (nl, nr) = self.voices[cur_idx].tick();
                let (ol, or) = self.voices[prev_idx].tick();
                self.xfade_pos += 1;
                (nl * g_in + ol * g_out, nr * g_in + or * g_out)
            } else {
                self.voices[cur_idx].tick()
            };

            // Master-Headroom: -3 dB Dip @ 250 Hz -> 18 Hz DC-Blocker -> 7,2 kHz Air-LP
            let dip_l = self.headroom_dip_l.process(raw_l);
            let dip_r = self.headroom_dip_r.process(raw_r);
            let dc_l = self.dc_l.process(dip_l);
            let dc_r = self.dc_r.process(dip_r);
            let air_l = self.air_lp_l.process(dc_l);
            let air_r = self.air_lp_r.process(dc_r);

            let gain = self.gain_smoother.next();
            if gain == 0.0 {
                out_l[i] = 0.0;
                out_r[i] = 0.0;
            } else {
                out_l[i] = (air_l * gain).tanh();
                out_r[i] = (air_r * gain).tanh();
            }
        }
    }

    #[allow(dead_code)]
    pub fn sample_rate(&self) -> usize {
        self.sample_rate
    }
}

impl Default for DivineSphereEngineV6 {
    fn default() -> Self {
        Self::new()
    }
}

/// Zero-Allocation Block-to-Sample-Adapter für `audio.rs` (sampleweiser Callback ohne Disjoint-Borrow).
pub struct DivineSphereSampleAdapter {
    engine: DivineSphereEngineV6,
    buf_l: [f32; CHUNK_FRAMES],
    buf_r: [f32; CHUNK_FRAMES],
    cursor: usize,
}

impl DivineSphereSampleAdapter {
    pub fn new() -> Self {
        Self::with_sample_rate(SAMPLE_RATE)
    }

    pub fn with_sample_rate(sample_rate: usize) -> Self {
        Self {
            engine: DivineSphereEngineV6::with_sample_rate(sample_rate),
            buf_l: [0.0; CHUNK_FRAMES],
            buf_r: [0.0; CHUNK_FRAMES],
            cursor: CHUNK_FRAMES,
        }
    }

    #[inline]
    pub fn next_sample(&mut self) -> (f32, f32) {
        if self.cursor >= CHUNK_FRAMES {
            self.engine.render(&mut self.buf_l, &mut self.buf_r, CHUNK_FRAMES);
            self.cursor = 0;
        }
        let l = self.buf_l[self.cursor];
        let r = self.buf_r[self.cursor];
        self.cursor += 1;
        (l, r)
    }

    pub fn set_sphere(&mut self, sphere: DivineSphereV6) {
        self.engine.set_sphere(sphere);
    }

    pub fn current(&self) -> DivineSphereV6 {
        self.engine.current()
    }

    pub fn set_gain_db(&mut self, db: f32) {
        self.engine.set_ambient_db(db);
    }

    pub fn set_muted(&mut self, muted: bool) {
        self.engine.set_ambient_muted(muted);
    }

    #[allow(dead_code)]
    pub fn reset(&mut self) {
        self.engine.reset();
        self.buf_l.fill(0.0);
        self.buf_r.fill(0.0);
        self.cursor = CHUNK_FRAMES;
    }
}

impl Default for DivineSphereSampleAdapter {
    fn default() -> Self {
        Self::new()
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn alle_52_goettlichen_sphaeren_definiert_und_eindeutig() {
        assert_eq!(DivineSphereV6::ALL.len(), 52);
        let mut topos: Vec<&str> = DivineSphereV6::ALL.iter().map(|s| s.topology()).collect();
        topos.sort_unstable();
        topos.dedup();
        assert_eq!(topos.len(), 52, "Alle 52 Topologien müssen eindeutig sein");
    }

    #[test]
    fn alle_52_sphaeren_stabil_endlich_und_kein_clipping() {
        for s in DivineSphereV6::ALL {
            let mut eng = DivineSphereEngineV6::new();
            eng.set_sphere(s);
            eng.set_ambient_db(-6.0);
            let mut l = [0.0f32; CHUNK_FRAMES];
            let mut r = [0.0f32; CHUNK_FRAMES];
            let mut peak = 0.0f32;
            let mut sum_sq = 0.0f64;
            let blocks = 8; // 4096 Samples
            for _ in 0..blocks {
                eng.render(&mut l, &mut r, CHUNK_FRAMES);
                for i in 0..CHUNK_FRAMES {
                    assert!(l[i].is_finite() && r[i].is_finite(), "{:?}: NaN/Inf", s);
                    peak = peak.max(l[i].abs()).max(r[i].abs());
                    sum_sq += (l[i] as f64) * (l[i] as f64);
                }
            }
            let rms = (sum_sq / (blocks * CHUNK_FRAMES) as f64).sqrt() as f32;
            assert!(peak <= 1.0, "{:?}: Peak {peak} > 1.0", s);
            assert!(rms > 0.0001, "{:?}: RMS {rms} zu klein", s);
        }
    }

    #[test]
    fn adapter_mute_und_minus_60db_sind_exakt_null() {
        let mut ad = DivineSphereSampleAdapter::new();
        ad.set_gain_db(0.0);
        ad.set_muted(true);
        for _ in 0..SAMPLE_RATE {
            let _ = ad.next_sample();
        }
        for _ in 0..CHUNK_FRAMES {
            let (l, r) = ad.next_sample();
            assert_eq!(l, 0.0);
            assert_eq!(r, 0.0);
        }

        ad.set_muted(false);
        ad.set_gain_db(MIN_DB);
        for _ in 0..SAMPLE_RATE {
            let _ = ad.next_sample();
        }
        for _ in 0..CHUNK_FRAMES {
            let (l, r) = ad.next_sample();
            assert_eq!(l, 0.0);
            assert_eq!(r, 0.0);
        }
    }

    #[test]
    fn adapter_blockgrenze_und_crossfade_klickfrei() {
        let mut ad = DivineSphereSampleAdapter::new();
        ad.set_gain_db(-6.0);
        let mut prev = (0.0f32, 0.0f32);
        for _ in 0..1024 {
            prev = ad.next_sample();
        }
        ad.set_sphere(DivineSphereV6::KRONEN_SINGULARITAET_963);
        let mut max_jump = 0.0f32;
        for _ in 0..4096 {
            let cur = ad.next_sample();
            max_jump = max_jump.max((cur.0 - prev.0).abs()).max((cur.1 - prev.1).abs());
            prev = cur;
        }
        assert!(max_jump < 0.15, "Klick beim Crossfade/Blockgrenze: {max_jump}");
    }
}
