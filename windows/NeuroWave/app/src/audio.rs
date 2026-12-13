//! Echtzeit-Audio-Engine: cpal-Ausgabestream + DSP-Synthese.
//!
//! Erzeugt binaurale, isochrone, monaurale, bilaterale und kombinierte
//! Traegersignale sowie prozedurale Ambient-Klangwelten.

use std::sync::{Arc, Mutex};

use cpal::traits::{DeviceTrait, HostTrait, StreamTrait};

use crate::dark_space_drones_v5::{DarkSpaceDroneV5, DarkSpaceSampleAdapter, MIN_DB as DRONE_MIN_DB};
use crate::divine_spheres_v6::{DivineSphereSampleAdapter, MIN_DB as DIVINE_MIN_DB};
use crate::model::{AmbientLayers, CarrierWaveform, EntrainmentMode, MixerState};
use crate::spheres_v6_data::DivineSphereV6;

const TAU: f32 = std::f32::consts::TAU;

// ---------------------------------------------------------------------------
// Parameter (vom UI-Thread gesetzt)
// ---------------------------------------------------------------------------

#[derive(Clone, Debug)]
pub struct EngineParams {
    pub playing: bool,
    pub beat_hz: f32,
    pub carrier_hz: f32,
    pub mode: EntrainmentMode,
    pub waveform: CarrierWaveform,
    pub duty: f32,
    pub softness: f32,
    pub gamma_overlay: bool,
    pub ambient: AmbientLayers,
    pub mixer: MixerState,
    /// Zusaetzlicher Gesamtverstaerkungsfaktor (Fade-In/Out, 0..1)
    pub gain: f32,
    /// Amplitude der End-Glocke (0..1, vom UI-Thread gehuellt)
    pub bell: f32,
    /// Ausgabe zusaetzlich in den Aufnahmepuffer schreiben
    pub recording: bool,
}

impl Default for EngineParams {
    fn default() -> Self {
        Self {
            playing: false,
            beat_hz: 10.0,
            carrier_hz: 256.0,
            mode: EntrainmentMode::Binaural,
            waveform: CarrierWaveform::Sine,
            duty: 0.5,
            softness: 0.45,
            gamma_overlay: false,
            ambient: AmbientLayers::default(),
            mixer: MixerState::default(),
            gain: 1.0,
            bell: 0.0,
            recording: false,
        }
    }
}

// ---------------------------------------------------------------------------
// Oszilloskop-Daten (vom UI-Thread gelesen)
// ---------------------------------------------------------------------------

pub const SCOPE_LEN: usize = 256;
pub const SPECTRUM_BINS: usize = 28;
/// Anzahl Stuetzstellen der Hüllkurve. Bei 48 kHz entspricht das rund einer
/// Sekunde - genug, um Beat und isochrone Pulse sichtbar zu machen.
pub const ENV_LEN: usize = 256;

pub struct ScopeData {
    pub left: [f32; SCOPE_LEN],
    pub right: [f32; SCOPE_LEN],
    pub spectrum: [f32; SPECTRUM_BINS],
    /// Hüllkurve über rund eine Sekunde (Spitzenwert pro Block)
    pub env: [f32; ENV_LEN],
    pub env_idx: usize,
    pub write_idx: usize,
    pub rms_tone: f32,
    pub rms_ambient: f32,
    pub beat_envelope: f32,
    pub peak: f32,
}

impl Default for ScopeData {
    fn default() -> Self {
        Self {
            left: [0.0; SCOPE_LEN],
            right: [0.0; SCOPE_LEN],
            spectrum: [0.0; SPECTRUM_BINS],
            env: [0.0; ENV_LEN],
            env_idx: 0,
            write_idx: 0,
            rms_tone: 0.0,
            rms_ambient: 0.0,
            beat_envelope: 0.0,
            peak: 0.0,
        }
    }
}

// ---------------------------------------------------------------------------
// Synthese-Zustand (gehoert dem Audio-Thread)
// ---------------------------------------------------------------------------

struct Synth {
    sr: f32,
    phase_l: f32,
    phase_r: f32,
    phase_iso: f32,
    phase_gamma: f32,
    /// Eigener Phasenakkumulator fuer den zweiten Monoton. Frueher wurde die
    /// Phase als freq*zeit gerechnet - das verliert nach einigen Minuten
    /// Genauigkeit und erzeugt Knistern.
    phase_mono2: f32,
    t: f64,

    // Huellkurven-Erfassung (Spitzenwert je Block)
    env_acc: f32,
    env_count: usize,
    env_step: usize,

    // Rauschen
    rng: u32,
    pink: [f32; 7],
    brown: f32,
    lp_state: f32,

    // Ambient-Modulation
    lfo1: f32,
    lfo2: f32,
    fire_env: f32,

    // Generierte Musik (Pad / Harfe / Klangschalen / Drone)
    pad_phases: [f32; 6],
    harp_env: f32,
    harp_phase: f32,
    harp_freq: f32,
    harp_next: f32,
    bowl_env: f32,
    bowl_phase: f32,
    bowl_freq: f32,
    bowl_next: f32,
    drone_phases: [f32; 4],

    // Scope-Akkumulator
    scope_acc: usize,
    rms_tone_acc: f32,
    rms_amb_acc: f32,

    // End-Glocke
    bell_phase: f32,

    // ---- Zusaetzliche Drone-Klangwelten ----
    /// Weltraum-Drohne: zwei Subbass-Oszillatoren
    space_phases: [f32; 2],
    /// Monochord: Grundton + 4 Obertöne, plus Bogen-Rauschen
    mon_phases: [f32; 5],
    mon_bow: f32,
    /// Orgel: sechs Register
    organ_phases: [f32; 6],
    organ_lfo: f32,
    /// Gong: fünf inharmonische Teiltöne mit Huellkurve
    gong_phases: [f32; 5],
    gong_env: f32,
    gong_next: f32,
    /// Chor: fünf vokalartige Partiale mit Vibrato
    choir_phases: [f32; 5],
    choir_lfo: f32,
    /// Kristall: sechs hohe Teiltöne mit zufaelliger Amplitudenmodulation
    crystal_phases: [f32; 6],
    crystal_amp: [f32; 6],
    crystal_next: f32,

    // ---- Blade Runner / Cyberpunk ----
    /// Zwei detunete Sägezahn-Oszillatoren je Stimme (L/R getrennt)
    cp_phase_l: [f32; 6],
    cp_phase_r: [f32; 6],
    cp_freqs: [f32; 6],
    /// Ein-Pol-Tiefpass (Filter-Sweep)
    cp_lp_l: f32,
    cp_lp_r: f32,
    cp_lfo: f32,
    cp_timer: f32,
    cp_index: usize,
    cp_sub_phase: f32,
    cp_bell_phase: [f32; 3],
    cp_bell_env: [f32; 3],
    cp_bell_freq: [f32; 3],
    cp_bell_pan: [f32; 3],
    cp_bell_timer: f32,

    /// Vol.-5-Sphären-Adapter (blockbasiert, sampleweise ausgelesen).
    sphere: DarkSpaceSampleAdapter,
    /// Vol.-6-Göttliche-Sphären-Adapter (48 kHz / Device-SR, Zero-Alloc).
    sphere_v6: DivineSphereSampleAdapter,

    // Sanftes Umschalten von Modus, Wellenform, Duty-Cycle & Puls-Weichheit (click-frei)
    last_mode: EntrainmentMode,
    last_waveform: CarrierWaveform,
    mode_switch_fade: f32,
    last_tone_l: f32,
    last_tone_r: f32,
    sm_duty: f32,
    sm_softness: f32,
}

/// Naiver Sägezahn aus einer Phase im Bereich 0..TAU, Ausgabe -1..1.
/// Wird für das Analog-Pad der Blade-Runner-Fläche verwendet.
#[inline]
fn saw_osc(phase: f32) -> f32 {
    let t = phase * (1.0 / TAU);
    2.0 * (t - (t + 0.5).floor())
}

/// Ein-Pol-Tiefpass-Hilfe (nur zur Dokumentation, wird inline verwendet).
#[allow(dead_code)]
#[inline]
fn one_pole(state: &mut f32, input: f32, coeff: f32) -> f32 {
    *state += (input - *state) * coeff;
    *state
}

impl Synth {
    fn new(sr: f32) -> Self {
        Self {
            sr,
            phase_l: 0.0,
            phase_r: 0.0,
            phase_iso: 0.0,
            phase_gamma: 0.0,
            t: 0.0,
            rng: 0x1234_5678,
            pink: [0.0; 7],
            brown: 0.0,
            lp_state: 0.0,
            lfo1: 0.0,
            lfo2: 0.0,
            fire_env: 0.0,
            pad_phases: [0.0; 6],
            harp_env: 0.0,
            harp_phase: 0.0,
            harp_freq: 440.0,
            harp_next: 1.5,
            bowl_env: 0.0,
            bowl_phase: 0.0,
            bowl_freq: 220.0,
            bowl_next: 4.0,
            drone_phases: [0.0; 4],
            scope_acc: 0,
            phase_mono2: 0.0,
            env_acc: 0.0,
            env_count: 0,
            env_step: ((sr as usize) / ENV_LEN).max(1),
            rms_tone_acc: 0.0,
            rms_amb_acc: 0.0,
            bell_phase: 0.0,
            space_phases: [0.0; 2],
            mon_phases: [0.0; 5],
            mon_bow: 0.0,
            organ_phases: [0.0; 6],
            organ_lfo: 0.0,
            gong_phases: [0.0; 5],
            gong_env: 0.0,
            gong_next: 6.0,
            choir_phases: [0.0; 5],
            choir_lfo: 0.0,
            crystal_phases: [0.0; 6],
            crystal_amp: [0.0; 6],
            crystal_next: 0.5,
            cp_phase_l: [0.0; 6],
            cp_phase_r: [0.0; 6],
            cp_freqs: [73.42, 146.83, 174.61, 220.0, 261.63, 329.63],
            cp_lp_l: 0.0,
            cp_lp_r: 0.0,
            cp_lfo: 0.0,
            cp_timer: 0.0,
            cp_index: 0,
            cp_sub_phase: 0.0,
            cp_bell_phase: [0.0; 3],
            cp_bell_env: [0.0; 3],
            cp_bell_freq: [1760.0; 3],
            cp_bell_pan: [0.3, 0.6, 0.8],
            cp_bell_timer: 1.5,
            sphere: DarkSpaceSampleAdapter::new(),
            sphere_v6: DivineSphereSampleAdapter::with_sample_rate(sr.round() as usize),
            last_mode: EntrainmentMode::Binaural,
            last_waveform: CarrierWaveform::Sine,
            mode_switch_fade: 1.0,
            last_tone_l: 0.0,
            last_tone_r: 0.0,
            sm_duty: 0.5,
            sm_softness: 0.45,
        }
    }

    #[inline]
    fn rand_f32(&mut self) -> f32 {
        // xorshift32 -> [-1, 1)
        let mut x = self.rng;
        x ^= x << 13;
        x ^= x >> 17;
        x ^= x << 5;
        self.rng = x;
        (x as f32 / u32::MAX as f32) * 2.0 - 1.0
    }

    #[inline]
    fn rand_unit(&mut self) -> f32 {
        (self.rand_f32() + 1.0) * 0.5
    }

    #[inline]
    fn white(&mut self) -> f32 {
        self.rand_f32()
    }

    /// Paul Kellett pink-noise filter
    #[inline]
    fn pink_noise(&mut self) -> f32 {
        let w = self.rand_f32();
        self.pink[0] = 0.99886 * self.pink[0] + w * 0.0555179;
        self.pink[1] = 0.99332 * self.pink[1] + w * 0.0750759;
        self.pink[2] = 0.969 * self.pink[2] + w * 0.153852;
        self.pink[3] = 0.86650 * self.pink[3] + w * 0.3104856;
        self.pink[4] = 0.55000 * self.pink[4] + w * 0.5329522;
        self.pink[5] = -0.7616 * self.pink[5] - w * 0.0168980;
        let out = self.pink[0]
            + self.pink[1]
            + self.pink[2]
            + self.pink[3]
            + self.pink[4]
            + self.pink[5]
            + self.pink[6]
            + w * 0.5362;
        self.pink[6] = w * 0.115926;
        (out * 0.11).clamp(-1.0, 1.0)
    }

    #[inline]
    fn brown_noise(&mut self) -> f32 {
        let w = self.rand_f32();
        self.brown = (self.brown + 0.02 * w) * 0.998;
        (self.brown * 3.5).clamp(-1.0, 1.0)
    }

    /// Traegerwelle
    #[inline]
    fn wave(&mut self, phase: f32, wf: CarrierWaveform) -> f32 {
        match wf {
            CarrierWaveform::Sine => phase.sin(),
            CarrierWaveform::WarmSine => {
                (phase.sin() + 0.18 * (2.0 * phase).sin()) / 1.18
            }
            CarrierWaveform::Triangle => {
                // Dreieck aus Phase
                let p = phase.rem_euclid(TAU) / TAU;
                if p < 0.5 { 4.0 * p - 1.0 } else { 3.0 - 4.0 * p }
            }
            CarrierWaveform::SingingBowl => {
                let a = phase.sin();
                let b = 0.32 * (2.76 * phase).sin();
                let c = 0.16 * (5.40 * phase).sin();
                let d = 0.08 * (8.93 * phase).sin();
                (a + b + c + d) / 1.56
            }
        }
    }

    /// Sanfter isochroner Puls (click-frei) mit einstellbarer Weichheit & Duty-Cycle.
    #[inline]
    fn iso_envelope(phase: f32, softness: f32, duty: f32) -> f32 {
        let p = phase.rem_euclid(TAU) / TAU;
        let duty = duty.clamp(0.2, 0.8);
        let soft = softness.clamp(0.0, 1.0);
        let ramp = (0.04 + soft * 0.42).min(duty.min(1.0 - duty) * 0.9);
        if p < ramp {
            let u = p / ramp.max(0.001);
            0.5 - 0.5 * (std::f32::consts::PI * u).cos()
        } else if p < duty - ramp {
            1.0
        } else if p < duty {
            let u = (duty - p) / ramp.max(0.001);
            0.5 - 0.5 * (std::f32::consts::PI * u).cos()
        } else {
            0.0
        }
    }

    fn render(&mut self, p: &EngineParams) -> (f32, f32) {
        let dt = 1.0 / self.sr;
        let beat = p.beat_hz.clamp(0.05, 120.0);
        let carrier = p.carrier_hz.clamp(30.0, 1000.0);

        if p.mode != self.last_mode || p.waveform != self.last_waveform {
            self.last_mode = p.mode;
            self.last_waveform = p.waveform;
            self.mode_switch_fade = 0.0;
        }
        self.sm_duty += (p.duty.clamp(0.2, 0.8) - self.sm_duty) * 0.0014;
        self.sm_softness += (p.softness.clamp(0.0, 1.0) - self.sm_softness) * 0.0014;

        // ---- Kanal-Frequenzen je Modus ----
        let (f_l, f_r) = match p.mode {
            EntrainmentMode::Binaural | EntrainmentMode::Hybrid => {
                (carrier - beat * 0.5, carrier + beat * 0.5)
            }
            _ => (carrier, carrier),
        };
        let f_mono2 = carrier + beat; // zweiter Ton fuer monaurale Schwebung

        self.phase_l += TAU * f_l * dt;
        self.phase_r += TAU * f_r * dt;
        self.phase_iso += TAU * beat * dt;
        self.phase_gamma += TAU * 40.0 * dt;
        if self.phase_l > TAU * 1024.0 {
            self.phase_l -= TAU * 1024.0;
        }
        if self.phase_r > TAU * 1024.0 {
            self.phase_r -= TAU * 1024.0;
        }
        if self.phase_iso > TAU * 1024.0 {
            self.phase_iso -= TAU * 1024.0;
        }
        if self.phase_gamma > TAU * 1024.0 {
            self.phase_gamma -= TAU * 1024.0;
        }

        let wl = self.wave(self.phase_l, p.waveform);
        let wr = self.wave(self.phase_r, p.waveform);
        // Zweiter Monoton mit eigenem Phasenakkumulator (statt freq*zeit -
        // das verliert nach einigen Minuten Genauigkeit und knistert)
        self.phase_mono2 += TAU * f_mono2 * dt;
        if self.phase_mono2 > TAU * 1024.0 {
            self.phase_mono2 -= TAU * 1024.0;
        }
        let w_mono2 = self.wave(self.phase_mono2, p.waveform);

        let iso_env = Synth::iso_envelope(self.phase_iso, self.sm_softness, self.sm_duty);
        let hybrid_env = Synth::iso_envelope(self.phase_iso, self.sm_softness.max(0.5), self.sm_duty);
        let bilateral = 0.5 + 0.5 * (self.phase_iso).sin();

        let (mut t_l, mut t_r) = match p.mode {
            EntrainmentMode::Binaural => (wl, wr),
            EntrainmentMode::Isochronic => (wl * iso_env, wr * iso_env),
            EntrainmentMode::Monaural => {
                let m = (wl * 0.65 + w_mono2 * 0.65) * 0.8;
                (m, m)
            }
            EntrainmentMode::Bilateral => {
                let mono = wl;
                (mono * (0.25 + 0.75 * bilateral), mono * (0.25 + 0.75 * (1.0 - bilateral)))
            }
            EntrainmentMode::Hybrid => {
                let l = wl * (0.45 + 0.55 * hybrid_env);
                let r = wr * (0.45 + 0.55 * hybrid_env);
                (l, r)
            }
        };

        // Click-freier ~15 ms Uebergang bei Live-Wechsel von Modus oder Wellenform
        if self.mode_switch_fade < 1.0 {
            self.mode_switch_fade = (self.mode_switch_fade + 0.0014).min(1.0);
            let b = self.mode_switch_fade;
            t_l = self.last_tone_l * (1.0 - b) + t_l * b;
            t_r = self.last_tone_r * (1.0 - b) + t_r * b;
        }
        self.last_tone_l = t_l;
        self.last_tone_r = t_r;

        // Dezentes 40-Hz-Gamma-Overlay
        if p.gamma_overlay {
            let g = 0.88 + 0.12 * (0.5 + 0.5 * self.phase_gamma.sin());
            t_l *= g;
            t_r *= g;
        }

        // Spitzenbegrenzung des Traegersignals
        t_l = (t_l * 0.55).clamp(-1.0, 1.0);
        t_r = (t_r * 0.55).clamp(-1.0, 1.0);

        // ---- End-Glocke ----
        if p.bell > 0.001 {
            self.bell_phase += TAU * 660.0 * dt;
            if self.bell_phase > TAU * 1024.0 {
                self.bell_phase -= TAU * 1024.0;
            }
            let b = (self.bell_phase.sin() + 0.5 * (2.0 * self.bell_phase).sin())
                * 0.35
                * p.bell;
            t_l = (t_l + b).clamp(-1.0, 1.0);
            t_r = (t_r + b).clamp(-1.0, 1.0);
        }

        // ---- Ambient ----
        let a = &p.ambient;
        self.lfo1 += TAU * 0.085 * dt;
        self.lfo2 += TAU * 0.135 * dt;
        self.t += dt as f64;

        let mut amb_l = 0.0f32;
        let mut amb_r = 0.0f32;

        if a.has_sound() {
            let swell = 0.55 + 0.45 * self.lfo1.sin();
            let swirl = 0.5 + 0.5 * self.lfo2.sin();

            if a.ocean > 0.0 {
                let n = self.brown_noise();
                let v = n * (0.45 + 0.55 * swell);
                amb_l += v * a.ocean;
                amb_r += v * a.ocean * (0.85 + 0.3 * swirl);
            }
            if a.rain > 0.0 {
                let w = self.white();
                // Hochpass fuer Regen-Charakter
                self.lp_state += 0.08 * (w - self.lp_state);
                let hp = w - self.lp_state;
                amb_l += hp * 0.55 * a.rain;
                amb_r += hp * 0.55 * a.rain * (0.9 + 0.2 * swirl);
            }
            if a.wind > 0.0 {
                let pn = self.pink_noise();
                let v = pn * (0.4 + 0.6 * swell);
                amb_l += v * a.wind;
                amb_r += v * a.wind * (0.8 + 0.4 * (1.0 - swirl));
            }
            if a.fire > 0.0 {
                let bn = self.brown_noise();
                // Knisterndes Feuer: zufaellige kurze Impulse
                if self.rand_unit() < 0.0016 {
                    self.fire_env = 1.0;
                }
                self.fire_env *= 0.995;
                let crackle = self.white() * self.fire_env * 0.8;
                let v = bn * 0.45 + crackle;
                amb_l += v * a.fire;
                amb_r += v * a.fire * (0.9 + 0.2 * swirl);
            }
            if a.pink > 0.0 {
                let v = self.pink_noise();
                amb_l += v * a.pink;
                amb_r += v * a.pink;
            }
            if a.brown > 0.0 {
                let v = self.brown_noise();
                amb_l += v * a.brown;
                amb_r += v * a.brown;
            }
            if a.pad > 0.0 {
                // Sphaerenklang: langsam driftende Dur-Flaeche
                let roots = [110.0f32, 164.81, 220.0, 277.18, 329.63, 440.0];
                let mut s = 0.0;
                for (i, f) in roots.iter().enumerate() {
                    let det = 1.0 + 0.0015 * ((i as f32) + 1.0);
                    self.pad_phases[i] += TAU * f * det * dt;
                    if self.pad_phases[i] > TAU * 1024.0 {
                        self.pad_phases[i] -= TAU * 1024.0;
                    }
                    s += self.pad_phases[i].sin() * (1.0 / (1.0 + i as f32));
                }
                let v = (s / 2.4) * (0.6 + 0.4 * swell);
                amb_l += v * a.pad;
                amb_r += v * a.pad * (0.92 + 0.16 * swirl);
            }
            if a.harp > 0.0 {
                self.harp_next -= dt;
                if self.harp_next <= 0.0 {
                    let scale = [
                        440.0f32, 493.88, 554.37, 659.25, 739.99, 880.0, 987.77, 1108.73,
                    ];
                    let idx = ((self.rand_unit() * scale.len() as f32) as usize)
                        .min(scale.len() - 1);
                    self.harp_freq = scale[idx];
                    self.harp_env = 1.0;
                    self.harp_next = 0.9 + self.rand_unit() * 2.6;
                }
                self.harp_phase += TAU * self.harp_freq * dt;
                if self.harp_phase > TAU * 1024.0 {
                    self.harp_phase -= TAU * 1024.0;
                }
                let v = self.harp_phase.sin() * self.harp_env;
                self.harp_env *= 0.9994;
                amb_l += v * 0.5 * a.harp;
                amb_r += v * 0.5 * a.harp * (0.7 + 0.6 * swirl);
            }
            if a.bowls > 0.0 {
                self.bowl_next -= dt;
                if self.bowl_next <= 0.0 {
                    let notes = [136.1f32, 174.0, 210.0, 256.0, 288.0];
                    let idx =
                        ((self.rand_unit() * notes.len() as f32) as usize).min(notes.len() - 1);
                    self.bowl_freq = notes[idx];
                    self.bowl_env = 1.0;
                    self.bowl_next = 3.5 + self.rand_unit() * 5.0;
                }
                self.bowl_phase += TAU * self.bowl_freq * dt;
                if self.bowl_phase > TAU * 1024.0 {
                    self.bowl_phase -= TAU * 1024.0;
                }
                let bell = self.bowl_phase.sin()
                    + 0.35 * (2.71 * self.bowl_phase).sin()
                    + 0.12 * (5.13 * self.bowl_phase).sin();
                let v = (bell / 1.47) * self.bowl_env;
                self.bowl_env *= 0.99982;
                amb_l += v * 0.55 * a.bowls;
                amb_r += v * 0.55 * a.bowls;
            }
            if a.drone > 0.0 {
                let ds = [55.0f32, 82.41, 110.0, 164.81];
                let mut s = 0.0;
                for (i, f) in ds.iter().enumerate() {
                    let det = 1.0 + 0.0012 * ((i as f32) + 1.0);
                    self.drone_phases[i] += TAU * f * det * dt;
                    if self.drone_phases[i] > TAU * 1024.0 {
                        self.drone_phases[i] -= TAU * 1024.0;
                    }
                    s += self.drone_phases[i].sin() * (1.0 / (1.0 + i as f32 * 0.7));
                }
                let v = (s / 1.45) * (0.75 + 0.25 * swell);
                amb_l += v * a.drone;
                amb_r += v * a.drone;
            }

            // ---------------- Zusaetzliche Drone-Klangwelten ----------------

            // Weltraum-Drohne: zwei Subbass-Sinuse + langsamer Rausch-Sweep
            if a.space > 0.0 {
                let sub = [36.71f32, 55.0];
                let mut s = 0.0;
                for (i, f) in sub.iter().enumerate() {
                    self.space_phases[i] += TAU * f * dt;
                    if self.space_phases[i] > TAU * 1024.0 {
                        self.space_phases[i] -= TAU * 1024.0;
                    }
                    s += self.space_phases[i].sin() * if i == 0 { 1.0 } else { 0.55 };
                }
                let sweep = self.pink_noise() * 0.16 * (0.4 + 0.6 * swell);
                let v = s / 1.55 + sweep;
                amb_l += v * a.space;
                amb_r += v * a.space;
            }

            // Monochord: gestrichene Saite (Grundton + Obertoene + Bogen-Rauschen)
            if a.monochord > 0.0 {
                let base = 65.41f32;
                let mut s = 0.0;
                for i in 0..5usize {
                    let mult = (i as f32) + 1.0;
                    let det = 1.0 + 0.0018 * (i as f32);
                    self.mon_phases[i] += TAU * base * mult * det * dt;
                    if self.mon_phases[i] > TAU * 1024.0 {
                        self.mon_phases[i] -= TAU * 1024.0;
                    }
                    s += self.mon_phases[i].sin() / mult;
                }
                self.mon_bow += 0.012 * (self.pink_noise() - self.mon_bow);
                let vib = 0.88 + 0.12 * self.lfo2.sin();
                let v = (s / 2.2) * vib + self.mon_bow * 0.5;
                amb_l += v * a.monochord;
                amb_r += v * a.monochord * (0.95 + 0.10 * swirl);
            }

            // Kathedralen-Orgel: sechs Register mit Tremolo
            if a.organ > 0.0 {
                let regs = [65.41f32, 130.81, 196.0, 261.63, 392.0, 523.25];
                let mut s = 0.0;
                for (i, f) in regs.iter().enumerate() {
                    self.organ_phases[i] += TAU * f * dt;
                    if self.organ_phases[i] > TAU * 1024.0 {
                        self.organ_phases[i] -= TAU * 1024.0;
                    }
                    s += self.organ_phases[i].sin() * (1.0 / (1.4 + i as f32));
                }
                self.organ_lfo += TAU * 0.22 * dt;
                let trem = 0.85 + 0.15 * self.organ_lfo.sin();
                let v = (s / 1.9) * trem;
                amb_l += v * a.organ;
                amb_r += v * a.organ;
            }

            // Tiefer Gong: inharmonische Teiltonen mit langem Nachhall
            if a.gong > 0.0 {
                self.gong_next -= dt;
                if self.gong_next <= 0.0 {
                    self.gong_env = 1.0;
                    self.gong_next = 9.0 + self.rand_unit() * 8.0;
                }
                let mults = [1.0f32, 1.41, 2.09, 2.93, 4.11];
                let mut s = 0.0;
                for (i, m) in mults.iter().enumerate() {
                    let f = 49.0 * m;
                    self.gong_phases[i] += TAU * f * dt;
                    if self.gong_phases[i] > TAU * 1024.0 {
                        self.gong_phases[i] -= TAU * 1024.0;
                    }
                    s += self.gong_phases[i].sin() * (1.0 / (1.0 + i as f32 * 0.8));
                }
                self.gong_env *= 0.99992;
                let v = (s / 2.1) * (0.45 + 0.55 * self.gong_env);
                amb_l += v * a.gong;
                amb_r += v * a.gong;
            }

            // Chor-Drone: vokalartige Partiale mit Vibrato
            if a.choir > 0.0 {
                let base = 130.81f32;
                let mut s = 0.0;
                for i in 0..5usize {
                    let mult = (i as f32) + 1.0;
                    let det = 1.0 + 0.0022 * ((i as f32) - 2.0);
                    self.choir_phases[i] += TAU * base * mult * det * dt;
                    if self.choir_phases[i] > TAU * 1024.0 {
                        self.choir_phases[i] -= TAU * 1024.0;
                    }
                    let w = match i {
                        0 => 1.00,
                        1 => 1.25,
                        2 => 0.75,
                        3 => 0.40,
                        _ => 0.22,
                    };
                    s += self.choir_phases[i].sin() * w;
                }
                self.choir_lfo += TAU * 4.6 * dt;
                let vib = 1.0 + 0.004 * self.choir_lfo.sin();
                let v = (s / 3.6) * vib * (0.8 + 0.2 * swell);
                amb_l += v * a.choir;
                amb_r += v * a.choir * (0.92 + 0.16 * swirl);
            }

            // Kristall-Klang: hohe Teiltonen mit zufaelliger Amplitudenmodulation
            if a.crystal > 0.0 {
                let parts = [1046.5f32, 1318.5, 1568.0, 2093.0, 2637.0, 3136.0];
                self.crystal_next -= dt;
                if self.crystal_next <= 0.0 {
                    self.crystal_next = 0.6 + self.rand_unit() * 2.2;
                    let k = ((self.rand_unit() * 6.0) as usize).min(5);
                    self.crystal_amp[k] = 0.25 + self.rand_unit() * 0.75;
                }
                let mut s = 0.0;
                for (i, f) in parts.iter().enumerate() {
                    self.crystal_phases[i] += TAU * f * dt;
                    if self.crystal_phases[i] > TAU * 1024.0 {
                        self.crystal_phases[i] -= TAU * 1024.0;
                    }
                    self.crystal_amp[i] *= 0.99985;
                    s += self.crystal_phases[i].sin() * self.crystal_amp[i];
                }
                let v = (s / 2.4) * (0.7 + 0.3 * swirl);
                amb_l += v * a.crystal;
                amb_r += v * a.crystal * (0.85 + 0.30 * (1.0 - swirl));
            }

            // Blade Runner / Cyberpunk: detunetes Analog-Pad, langsamer
            // Filter-Sweep, Subbass, seltene Glocken, Regen-/Stadthauch
            if a.cyberpunk > 0.0 {
                // Vangelis-Mollfärbung: Dm9 - Bbmaj7 - Gm9 - Am7
                const CHORDS: [[f32; 6]; 4] = [
                    [73.42, 146.83, 174.61, 220.00, 261.63, 329.63],
                    [58.27, 116.54, 146.83, 174.61, 220.00, 261.63],
                    [49.00, 98.00, 116.54, 146.83, 174.61, 220.00],
                    [55.00, 110.00, 130.81, 164.81, 196.00, 246.94],
                ];
                const W: [f32; 6] = [0.30, 0.24, 0.18, 0.13, 0.09, 0.06];

                self.cp_timer += dt;
                if self.cp_timer >= 14.0 {
                    self.cp_timer = 0.0;
                    self.cp_index = (self.cp_index + 1) % 4;
                }
                let target = CHORDS[self.cp_index];

                let mut s_l = 0.0;
                let mut s_r = 0.0;
                for v in 0..6 {
                    // weiches Portamento zwischen den Akkorden
                    self.cp_freqs[v] += (target[v] - self.cp_freqs[v]) * 0.00005;
                    let f = self.cp_freqs[v];
                    let det = 0.6 + (v as f32) * 0.22;
                    self.cp_phase_l[v] += TAU * (f - det) * dt;
                    self.cp_phase_r[v] += TAU * (f + det) * dt;
                    if self.cp_phase_l[v] > TAU * 4096.0 {
                        self.cp_phase_l[v] -= TAU * 4096.0;
                    }
                    if self.cp_phase_r[v] > TAU * 4096.0 {
                        self.cp_phase_r[v] -= TAU * 4096.0;
                    }
                    s_l += saw_osc(self.cp_phase_l[v]) * W[v];
                    s_r += saw_osc(self.cp_phase_r[v]) * W[v];
                }

                // langsamer Filter-Sweep (Atmosphäre)
                self.cp_lfo += TAU * 0.045 * dt;
                let sweep = 0.5 + 0.5 * self.cp_lfo.sin();
                let cutoff = 0.0022 + 0.020 * sweep * sweep;
                self.cp_lp_l += (s_l - self.cp_lp_l) * cutoff;
                self.cp_lp_r += (s_r - self.cp_lp_r) * cutoff;

                // Subbass auf der Akkordwurzel
                let root = target[0] * 0.5;
                self.cp_sub_phase += TAU * root * dt;
                if self.cp_sub_phase > TAU * 1024.0 {
                    self.cp_sub_phase -= TAU * 1024.0;
                }
                let sub = self.cp_sub_phase.sin() * (0.55 + 0.45 * sweep);

                // seltene, lang nachklingende Glocken
                self.cp_bell_timer -= dt;
                if self.cp_bell_timer <= 0.0 {
                    const NOTES: [f32; 5] = [880.0, 1046.5, 1318.5, 1568.0, 2093.0];
                    self.cp_bell_timer = 2.5 + self.rand_unit() * 5.0;
                    let k = ((self.rand_unit() * 3.0) as usize).min(2);
                    let n = ((self.rand_unit() * 5.0) as usize).min(4);
                    self.cp_bell_phase[k] = 0.0;
                    self.cp_bell_env[k] = 1.0;
                    self.cp_bell_freq[k] = NOTES[n];
                    self.cp_bell_pan[k] = (self.rand_unit() + 1.0) * 0.4;
                }
                let mut b_l = 0.0;
                let mut b_r = 0.0;
                for k in 0..3 {
                    if self.cp_bell_env[k] > 0.0005 {
                        self.cp_bell_phase[k] += TAU * self.cp_bell_freq[k] * dt;
                        if self.cp_bell_phase[k] > TAU * 4096.0 {
                            self.cp_bell_phase[k] -= TAU * 4096.0;
                        }
                        let e = self.cp_bell_env[k];
                        let bs = self.cp_bell_phase[k].sin() * e;
                        self.cp_bell_env[k] *= 0.99990;
                        let p = self.cp_bell_pan[k];
                        b_l += bs * (1.0 - p);
                        b_r += bs * p;
                    }
                }

                // Regen-/Stadthauch
                let hiss = self.pink_noise() * 0.10 * (0.6 + 0.4 * sweep);

                let pad_l = self.cp_lp_l * 0.85 + sub * 0.30 + b_l * 0.09 + hiss;
                let pad_r = self.cp_lp_r * 0.85 + sub * 0.30 + b_r * 0.09 + hiss * 0.9;
                amb_l += pad_l * a.cyberpunk;
                amb_r += pad_r * a.cyberpunk;
            }
        }

        // ---- Vol.-5-Sphäre (eigener Bus, unabhaengig vom Ambient-Bus) ----
        // `sphere_v5` ist 1-basiert (0 = aus). Der Adapter rendert blockweise
        // und liefert sampleweise; der 1,5-s-Crossfade steckt in der Engine.
        if a.sphere_v5 > 0 {
            // Die Engine weiss selbst, welche Sphäre läuft; `current()`
            // macht einen eigenen Indexzähler überflüssig.
            if (self.sphere.current() as u8) + 1 != a.sphere_v5 {
                let idx = (a.sphere_v5 - 1).min(22) as usize;
                self.sphere.set_drone(DarkSpaceDroneV5::ALL[idx]);
            }
            let (sl, sr) = self.sphere.next_sample();
            amb_l += sl;
            amb_r += sr;
        } else if self.sphere.current() != DarkSpaceDroneV5::OBSIDIAN_NEBEL_174 {
            // Aus: Adapter stilllegen, damit beim Einschalten ein frischer
            // Block ohne Altlast startet.
            self.sphere.set_muted(true);
        }
        if a.sphere_v5 > 0 {
            self.sphere.set_muted(p.mixer.ambient_muted);
            // Der Regler ist linear (0..1), die Engine erwartet jedoch Dezibel.
            // Vorher stand hier der lineare Wert direkt; dadurch lief die Sphäre
            // mit rund +0,7 dB statt mit dem Pegel des Reglers (etwa 15 dB zu
            // laut). Die Umrechnung entspricht der der Vol.-6-Sphäre darunter.
            let vol = p.mixer.ambient_volume.clamp(0.0, 1.0);
            let db = if vol <= 0.001 {
                DRONE_MIN_DB
            } else {
                (20.0 * vol.log10()).clamp(DRONE_MIN_DB, 0.0)
            };
            self.sphere.set_gain_db(db);
        }

        // ---- Vol.-6-Göttliche-Sphäre (Zero-Allocation Block-to-Sample-Adapter) ----
        // `sphere_v6` ist 1-basiert (0 = aus, 1..=52 = DivineSphereV6::ALL[i-1]).
        if a.sphere_v6 > 0 {
            if (self.sphere_v6.current() as u8) + 1 != a.sphere_v6 {
                let idx = (a.sphere_v6 - 1).min((DivineSphereV6::COUNT - 1) as u8) as usize;
                self.sphere_v6.set_sphere(DivineSphereV6::ALL[idx]);
            }
            self.sphere_v6.set_muted(p.mixer.ambient_muted);
            let vol = p.mixer.ambient_volume.clamp(0.0, 1.0);
            let db = if vol <= 0.001 {
                DIVINE_MIN_DB
            } else {
                (20.0 * vol.log10()).clamp(DIVINE_MIN_DB, 0.0)
            };
            self.sphere_v6.set_gain_db(db);
            let (sl, sr) = self.sphere_v6.next_sample();
            amb_l += sl;
            amb_r += sr;
        } else {
            self.sphere_v6.set_muted(true);
        }

        // ---- Mixer: Equal-Power-Crossfader ----
        let m = &p.mixer;
        let theta = (m.crossfader.clamp(-1.0, 1.0) + 1.0) * 0.5 * (std::f32::consts::PI * 0.5);
        let cf_tone = theta.cos();
        let cf_amb = theta.sin();

        let tone_gain = if m.tone_muted { 0.0 } else { m.tone_volume * cf_tone };
        let amb_gain = if m.ambient_muted {
            0.0
        } else {
            m.ambient_volume * cf_amb
        };

        let master = m.master_volume * p.gain;

        // Stereo-Balance
        let bal = m.balance.clamp(-1.0, 1.0);
        let (bl, br) = if bal < 0.0 {
            (1.0, 1.0 + bal)
        } else {
            (1.0 - bal, 1.0)
        };

        let tone_l = t_l * tone_gain;
        let tone_r = t_r * tone_gain;
        let out_l = (tone_l + amb_l * amb_gain) * master * bl;
        let out_r = (tone_r + amb_r * amb_gain) * master * br;

        // Weiche Saettigung statt harter Begrenzung
        let out_l = out_l.clamp(-3.0, 3.0);
        let out_r = out_r.clamp(-3.0, 3.0);

        // Scope-Akkumulation
        let tone_energy = (t_l * t_l + t_r * t_r) * 0.5;
        let amb_energy = (amb_l * amb_l + amb_r * amb_r) * 0.5;
        self.rms_tone_acc += tone_energy * tone_gain * tone_gain;
        self.rms_amb_acc += amb_energy * amb_gain * amb_gain;
        self.scope_acc += 1;

        (out_l, out_r)
    }
}

// ---------------------------------------------------------------------------
// Engine
// ---------------------------------------------------------------------------

pub struct AudioEngine {
    pub params: Arc<Mutex<EngineParams>>,
    pub scope: Arc<Mutex<ScopeData>>,
    /// Von der Audio-Engine gefuellter Aufnahmepuffer (interleaved Stereo).
    pub record_buf: Arc<Mutex<Vec<f32>>>,
    pub sample_rate: f32,
    pub device_name: String,
    pub error: Option<String>,
    _stream: Option<cpal::Stream>,
}

impl AudioEngine {
    pub fn new() -> Self {
        let params = Arc::new(Mutex::new(EngineParams::default()));
        let scope = Arc::new(Mutex::new(ScopeData::default()));
        let record_buf = Arc::new(Mutex::new(Vec::<f32>::new()));

        match Self::start(params.clone(), scope.clone(), record_buf.clone()) {
            Ok((stream, sr, name)) => Self {
                params,
                scope,
                record_buf,
                sample_rate: sr,
                device_name: name,
                error: None,
                _stream: Some(stream),
            },
            Err(e) => Self {
                params,
                scope,
                record_buf,
                sample_rate: 48000.0,
                device_name: "-".to_string(),
                error: Some(e),
                _stream: None,
            },
        }
    }

    /// Aufnahmepuffer leeren und den Inhalt zurueckgeben (UI-Thread).
    pub fn drain_recording(&self) -> Vec<f32> {
        match self.record_buf.lock() {
            Ok(mut g) => std::mem::take(&mut *g),
            Err(_) => Vec::new(),
        }
    }

    fn start(
        params: Arc<Mutex<EngineParams>>,
        scope: Arc<Mutex<ScopeData>>,
        record_buf: Arc<Mutex<Vec<f32>>>,
    ) -> Result<(cpal::Stream, f32, String), String> {
        let host = cpal::default_host();
        let device = host
            .default_output_device()
            .ok_or_else(|| "Kein Standard-Ausgabegeraet gefunden".to_string())?;
        let name = device
            .description()
            .map(|d| d.name().to_string())
            .unwrap_or_else(|_| "Unbekanntes Geraet".to_string());

        let supported = device
            .default_output_config()
            .map_err(|e| format!("Ausgabekonfiguration nicht verfuegbar: {e}"))?;

        let sample_format = supported.sample_format();
        let sr = supported.sample_rate() as f32;
        let channels = supported.channels() as usize;
        let config: cpal::StreamConfig = supported.into();

        let err_fn = |e| eprintln!("[audio] Stream-Fehler: {e}");

        macro_rules! build {
            ($t:ty, $conv:expr) => {{
                let params = params.clone();
                let scope = scope.clone();
                let record_buf = record_buf.clone();
                let mut synth = Synth::new(sr);
                let conv = $conv;
                device
                    .build_output_stream(
                        config,
                        move |data: &mut [$t], _: &cpal::OutputCallbackInfo| {
                            let p = match params.try_lock() {
                                Ok(g) => g.clone(),
                                Err(_) => {
                                    for s in data.iter_mut() {
                                        *s = conv(0.0f32);
                                    }
                                    return;
                                }
                            };
                            let frames = data.len() / channels;
                            let mut scoped = match scope.try_lock() {
                                Ok(g) => Some(g),
                                Err(_) => None,
                            };
                            let mut rec = match record_buf.try_lock() {
                                Ok(g) => Some(g),
                                Err(_) => None,
                            };
                            let rec_cap = (sr as usize) * 2 * 120;
                            let mut peak = 0.0f32;

                            for i in 0..frames {
                                let (mut l, mut r) = if p.playing {
                                    synth.render(&p)
                                } else {
                                    // Ruhe: Adapter stilllegen, damit ein
                                    // Neustart ohne Altlast beginnt (Puffer-
                                    // Rest und Crossfade-Stand werden verworfen).
                                    synth.sphere.reset();
                                    (0.0, 0.0)
                                };
                                // Weiche Saettigung
                                l = (l * 0.9).tanh();
                                r = (r * 0.9).tanh();

                                peak = peak.max(l.abs()).max(r.abs());

                                // Hüllkurve: Spitzenwert je Block in den Ring
                                synth.env_acc = synth.env_acc.max(l.abs()).max(r.abs());
                                synth.env_count += 1;
                                if synth.env_count >= synth.env_step {
                                    synth.env_count = 0;
                                    if let Some(sc) = scoped.as_mut() {
                                        let ei = sc.env_idx % ENV_LEN;
                                        sc.env[ei] = synth.env_acc;
                                        sc.env_idx = sc.env_idx.wrapping_add(1);
                                    }
                                    synth.env_acc = 0.0;
                                }

                                // Aufnahme (interleaved Stereo); Puffer deckeln,
                                // damit ein stockender UI-Thread keinen RAM frisst
                                if p.recording {
                                    if let Some(rb) = rec.as_mut() {
                                        if rb.len() < rec_cap {
                                            rb.push(l);
                                            rb.push(r);
                                        }
                                    }
                                }

                                let base = i * channels;
                                if channels == 1 {
                                    data[base] = conv((l + r) * 0.5);
                                } else {
                                    data[base] = conv(l);
                                    data[base + 1] = conv(r);
                                    for c in 2..channels {
                                        data[base + c] = conv((l + r) * 0.5);
                                    }
                                }

                                // Scope alle N Frames aktualisieren
                                if let Some(sc) = scoped.as_mut() {
                                    if synth.scope_acc >= 1 {
                                        synth.scope_acc = 0;
                                        let idx = sc.write_idx % SCOPE_LEN;
                                        sc.left[idx] = l;
                                        sc.right[idx] = r;
                                        sc.write_idx = sc.write_idx.wrapping_add(1);
                                    }
                                }
                            }

                            if let Some(sc) = scoped.as_mut() {
                                // Spektrum aus aktuellem Fenster grob ableiten
                                let mut bins = [0.0f32; SPECTRUM_BINS];
                                for b in 0..SPECTRUM_BINS {
                                    let mut acc = 0.0;
                                    let step = SCOPE_LEN / SPECTRUM_BINS;
                                    for k in 0..step {
                                        let i = (b * step + k) % SCOPE_LEN;
                                        acc += sc.left[i].abs() + sc.right[i].abs();
                                    }
                                    bins[b] = acc / (step as f32 * 2.0);
                                }
                                // Zeitliche Glaettung
                                for b in 0..SPECTRUM_BINS {
                                    sc.spectrum[b] = sc.spectrum[b] * 0.82 + bins[b] * 0.18;
                                }
                                sc.rms_tone = sc.rms_tone * 0.85 + synth.rms_tone_acc.min(1.0) * 0.15;
                                sc.rms_ambient =
                                    sc.rms_ambient * 0.85 + synth.rms_amb_acc.min(1.0) * 0.15;
                                sc.peak = peak;
                                synth.rms_tone_acc = 0.0;
                                synth.rms_amb_acc = 0.0;
                            }
                        },
                        err_fn,
                        None,
                    )
                    .map_err(|e| format!("Stream-Aufbau fehlgeschlagen: {e}"))?
            }};
        }

        let stream = match sample_format {
            cpal::SampleFormat::F32 => build!(f32, |x: f32| x),
            cpal::SampleFormat::I16 => build!(i16, |x: f32| (x * i16::MAX as f32) as i16),
            cpal::SampleFormat::U16 => build!(u16, |x: f32| {
                ((x * 0.5 + 0.5) * u16::MAX as f32) as u16
            }),
            cpal::SampleFormat::I32 => build!(i32, |x: f32| (x * i32::MAX as f32) as i32),
            cpal::SampleFormat::F64 => build!(f64, |x: f32| x as f64),
            other => return Err(format!("Nicht unterstuetztes Sample-Format: {other:?}")),
        };

        stream
            .play()
            .map_err(|e| format!("Stream-Start fehlgeschlagen: {e}"))?;

        Ok((stream, sr, name))
    }

    pub fn set_params(&self, p: EngineParams) {
        if let Ok(mut g) = self.params.lock() {
            *g = p;
        }
    }

    pub fn is_ok(&self) -> bool {
        self.error.is_none()
    }

    /// Schliesst den Audio-Stream sauber, bevor die App beendet wird.
    /// Vermeidet haengende Streams, die Treiber/Bluesscreen-Probleme verursachen koennten.
    pub fn shutdown(&mut self) {
        if let Some(stream) = self._stream.take() {
            // cpal::Stream wird durch Drop geschlossen, take() enthaelt das Eigentum.
            drop(stream);
        }
    }
}
