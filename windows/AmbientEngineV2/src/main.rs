//! main.rs
//! ===========================================================================
//! AmbientEngineV2 - CLI fuer die Vol.-2-Engine.
//!
//! Live-Wiedergabe laeuft ueber cpal (unter Windows WASAPI), Export schreibt
//! eine 16-Bit-WAV-Datei mit einstellbarem Equal-Power-Loop-Crossfade.
//!
//! Beispiele:
//!   AmbientEngineV2 --list
//!   AmbientEngineV2 --world aurora --ambient-db -12
//!   AmbientEngineV2 --world kristall --ambient-db -16 --export out.wav --seconds 90
//!   AmbientEngineV2 --world nachtzug --export loop.wav --loop-crossfade 4
//!   AmbientEngineV2 --world abyss --entrainment 7.83 --ambient-db -18
//!
//! Waehrend der Wiedergabe lassen sich Pegel, Mute und Klangwelt **live** aus
//! der Konsole aendern. Die Steuerung laeuft ueber Atomics und ist damit
//! lock-frei - der Audio-Thread kann niemals blockieren.

use std::io::{BufRead, Write};

use cpal::traits::{DeviceTrait, HostTrait, StreamTrait};
use ambient_engine_v2::dsp_v2::{
    db_to_lin, AmbientEngine, AmbientWorld, EngineControls, CHUNK, MAX_DB, MIN_DB, SR,
};

// ===========================================================================
// Argumente
// ===========================================================================

struct Args {
    world: AmbientWorld,
    ambient_db: f32,
    export: Option<String>,
    seconds: f32,
    loop_crossfade: f32,
    play: bool,
    list: bool,
    /// Binauraler Schwebungstakt in Hz (0 = aus)
    entrainment_hz: f32,
    carrier_hz: f32,
    ent_gain: f32,
    master_gain: f32,
}

impl Default for Args {
    fn default() -> Self {
        Self {
            world: AmbientWorld::TiefseeAbyss,
            ambient_db: -14.0,
            export: None,
            seconds: 60.0,
            loop_crossfade: 4.0,
            play: false,
            list: false,
            entrainment_hz: 0.0,
            carrier_hz: 200.0,
            ent_gain: 0.0,
            master_gain: 1.0,
        }
    }
}

fn print_help() {
    println!("AmbientEngineV2 - Vol.-2-Expansion-Suite fuer NeuroWave Studio");
    println!();
    println!("  --world <name>          Klangwelt (siehe --list), Standard: tiefsee");
    println!("  --ambient-db <f>        Ambient-Pegel in dB, {MIN_DB} .. {MAX_DB}, Standard: -14");
    println!("  --entrainment <hz>      binauraler Schwebungstakt (0 = aus), Standard: 0");
    println!("  --carrier <hz>          Traegerfrequenz, Standard: 200");
    println!("  --ent-gain <f>          Pegel des Entrainment-Signals, 0..2, Standard: 0.35");
    println!("  --master <f>            Master-Pegel, 0..2, Standard: 1.0");
    println!("  --export <datei.wav>    16-Bit-WAV exportieren");
    println!("  --seconds <f>           Exportlaenge in Sekunden, Standard: 60");
    println!("  --loop-crossfade <f>    Loop-Crossfade in Sekunden, Standard: 4");
    println!("  --play                  zusaetzlich live abspielen");
    println!("  --list                  alle Klangwelten auflisten");
    println!("  --help                  diese Hilfe");
    println!();
    println!("Ohne --export wird live abgespielt. Beenden mit Strg+C.");
    println!();
    println!("Konstanten-Befehle waehrend der Wiedergabe:");
    println!("  +3 / -3        Pegel um 3 dB veraendern");
    println!("  m              Mute umschalten");
    println!("  w <name>       Klangwelt wechseln (1,5 s Crossfade)");
    println!("  q              beenden");
}

fn take(argv: &[String], i: &mut usize) -> Option<String> {
    *i += 1;
    argv.get(*i).cloned()
}

fn parse_args() -> Args {
    let mut a = Args::default();
    let argv: Vec<String> = std::env::args().skip(1).collect();
    let mut i = 0;

    while i < argv.len() {
        match argv[i].as_str() {
            "--world" | "-w" => {
                if let Some(v) = take(&argv, &mut i) {
                    match AmbientWorld::from_name(&v) {
                        Some(w) => a.world = w,
                        None => {
                            eprintln!("Unbekannte Klangwelt: {v}");
                            eprintln!("Verfuegbar: siehe --list");
                            std::process::exit(2);
                        }
                    }
                }
            }
            "--ambient-db" | "-d" => {
                if let Some(v) = take(&argv, &mut i) {
                    match v.parse() {
                        Ok(d) => a.ambient_db = d,
                        Err(_) => {
                            eprintln!("Ungueltiger dB-Wert: {v}");
                            std::process::exit(2);
                        }
                    }
                }
            }
            "--entrainment" | "-t" => {
                if let Some(v) = take(&argv, &mut i) {
                    a.entrainment_hz = v.parse().unwrap_or(0.0);
                }
            }
            "--carrier" => {
                if let Some(v) = take(&argv, &mut i) {
                    a.carrier_hz = v.parse().unwrap_or(200.0);
                }
            }
            "--ent-gain" => {
                if let Some(v) = take(&argv, &mut i) {
                    a.ent_gain = v.parse().unwrap_or(0.35);
                }
            }
            "--master" => {
                if let Some(v) = take(&argv, &mut i) {
                    a.master_gain = v.parse().unwrap_or(1.0);
                }
            }
            "--export" | "-e" => {
                if let Some(v) = take(&argv, &mut i) {
                    a.export = Some(v);
                }
            }
            "--seconds" | "-s" => {
                if let Some(v) = take(&argv, &mut i) {
                    a.seconds = v.parse().unwrap_or(60.0);
                }
            }
            "--loop-crossfade" | "-x" => {
                if let Some(v) = take(&argv, &mut i) {
                    a.loop_crossfade = v.parse().unwrap_or(4.0);
                }
            }
            "--play" | "-p" => a.play = true,
            "--list" | "-l" => a.list = true,
            "--help" | "-h" => {
                print_help();
                std::process::exit(0);
            }
            other => {
                eprintln!("Unbekanntes Argument: {other}");
                print_help();
                std::process::exit(2);
            }
        }
        i += 1;
    }

    a.ambient_db = a.ambient_db.clamp(MIN_DB, MAX_DB);
    if a.entrainment_hz < 0.0 {
        a.entrainment_hz = 0.0;
    }
    a
}

// ===========================================================================
// Binauraler Entrainment-Generator
// ===========================================================================

/// Erzeugt ein binaurales Signal: zwei Traeger, um die Schwebungsfrequenz
/// gegeneinander versetzt - links tiefer, rechts hoeher.
struct Entrainment {
    phase_l: f64,
    phase_r: f64,
    freq_l: f32,
    freq_r: f32,
    active: bool,
    sr: u32,
}

impl Entrainment {
    fn new(carrier_hz: f32, beat_hz: f32, sr: u32) -> Self {
        let active = beat_hz > 0.0;
        Self {
            phase_l: 0.0,
            phase_r: 0.0,
            freq_l: (carrier_hz - beat_hz / 2.0).max(1.0),
            freq_r: (carrier_hz + beat_hz / 2.0).max(1.0),
            active,
            sr,
        }
    }

    fn fill(&mut self, out_l: &mut [f32], out_r: &mut [f32]) {
        let sr = self.sr as f64;
        if !self.active {
            for i in 0..out_l.len() {
                out_l[i] = 0.0;
                out_r[i] = 0.0;
            }
            return;
        }
        for i in 0..out_l.len() {
            self.phase_l += self.freq_l as f64 / sr;
            self.phase_r += self.freq_r as f64 / sr;
            if self.phase_l >= 1.0 {
                self.phase_l -= 1.0;
            }
            if self.phase_r >= 1.0 {
                self.phase_r -= 1.0;
            }
            out_l[i] = (2.0 * std::f64::consts::PI * self.phase_l).sin() as f32 * 0.20;
            out_r[i] = (2.0 * std::f64::consts::PI * self.phase_r).sin() as f32 * 0.20;
        }
    }
}

// ===========================================================================
// Live-Wiedergabe (cpal / WASAPI)
// ===========================================================================

fn run_playback(
    controls: std::sync::Arc<EngineControls>,
    carrier_hz: f32,
    beat_hz: f32,
    ent_gain: f32,
    master_gain: f32,
) -> Result<(), String> {
    let host = cpal::default_host();
    let device = host
        .default_output_device()
        .ok_or_else(|| "Kein Ausgabegeraet gefunden".to_string())?;

    let supported = device
        .default_output_config()
        .map_err(|e| format!("Standardkonfiguration: {e}"))?;

    let device_rate = supported.sample_rate();
    if device_rate != SR {
        eprintln!("Hinweis: Geraet laeuft mit {device_rate} Hz, die Engine mit {SR} Hz.");
        eprintln!("         Die Wiedergabe klingt dadurch verstimmt.");
    }

    let sample_format = supported.sample_format();
    let config = supported.config();
    let channels = config.channels as usize;

    println!(
        "Wiedergabe: {} Hz, {} Kanal/Kanaele, {:?}",
        config.sample_rate, channels, sample_format
    );

    let mut engine = AmbientEngine::new(controls);
    let mut ent = Entrainment::new(carrier_hz, beat_hz, SR);

    // Puffer - einmalig allokiert
    let mut amb_l = vec![0.0f32; CHUNK];
    let mut amb_r = vec![0.0f32; CHUNK];
    let mut ent_l = vec![0.0f32; CHUNK];
    let mut ent_r = vec![0.0f32; CHUNK];
    let mut mix_l = vec![0.0f32; CHUNK];
    let mut mix_r = vec![0.0f32; CHUNK];

    let err_fn = |e| eprintln!("Audio-Fehler: {e}");

    // Vor dem Verschieben der Engine in die Callback-Closure: der Hauptthread
    // haelt nur die Atomics und steuert damit live.
    let ctl = std::sync::Arc::clone(&engine.controls());

    let stream = match sample_format {
        cpal::SampleFormat::F32 => device.build_output_stream(
            config,
            move |data: &mut [f32], _| {
                fill(
                    &mut engine, &mut ent, &mut amb_l, &mut amb_r, &mut ent_l, &mut ent_r,
                    &mut mix_l, &mut mix_r, ent_gain, master_gain, data, channels,
                );
            },
            err_fn,
            None,
        ),
        cpal::SampleFormat::I16 => device.build_output_stream(
            config,
            move |data: &mut [i16], _| {
                fill(
                    &mut engine, &mut ent, &mut amb_l, &mut amb_r, &mut ent_l, &mut ent_r,
                    &mut mix_l, &mut mix_r, ent_gain, master_gain, data, channels,
                );
            },
            err_fn,
            None,
        ),
        cpal::SampleFormat::U16 => device.build_output_stream(
            config,
            move |data: &mut [u16], _| {
                fill(
                    &mut engine, &mut ent, &mut amb_l, &mut amb_r, &mut ent_l, &mut ent_r,
                    &mut mix_l, &mut mix_r, ent_gain, master_gain, data, channels,
                );
            },
            err_fn,
            None,
        ),
        other => return Err(format!("Nicht unterstuetztes Sample-Format: {other:?}")),
    }
    .map_err(|e| format!("Stream-Aufbau: {e}"))?;

    stream.play().map_err(|e| format!("Stream-Start: {e}"))?;

    println!();
    println!("Laeuft. Befehle: +3 / -3  m  w <welt>  q");
    std::io::stdout().flush().ok();

    // Der Audio-Thread besitzt die Engine. Der Hauptthread haelt nur die
    // Atomics und kann Pegel, Mute und Welt jederzeit live setzen.
    let stdin = std::io::stdin();
    for line in stdin.lock().lines() {
        let line = match line {
            Ok(l) => l,
            Err(_) => break,
        };
        let cmd = line.trim().to_lowercase();
        if cmd.is_empty() {
            continue;
        }

        if cmd == "q" {
            println!("Beende.");
            break;
        } else if cmd == "m" {
            let now = !ctl.muted();
            ctl.set_muted(now);
            println!("Mute: {}", if now { "an (Stille)" } else { "aus" });
        } else if let Some(rest) = cmd.strip_prefix('w') {
            let name = rest.trim();
            match AmbientWorld::from_name(name) {
                Some(w) => {
                    ctl.set_world(w);
                    println!("Welt: {} (Crossfade 1,5 s)", w.label());
                }
                None => println!("Unbekannte Welt: {name}"),
            }
        } else if cmd.starts_with('+') || cmd.starts_with('-') {
            if let Ok(delta) = cmd.parse::<f32>() {
                let new_db = (ctl.ambient_db() + delta).clamp(MIN_DB, MAX_DB);
                ctl.set_ambient_db(new_db);
                println!("Ambient: {new_db:+.1} dB");
            }
        } else {
            println!("Unbekannter Befehl: {cmd}");
        }
        std::io::stdout().flush().ok();
    }

    drop(stream);
    println!("Aktuelle Welt war: {}", ctl.world().label());
    Ok(())
}

/// Fuehlt einen Ausgabepuffer und konvertiert ins Zielformat.
///
/// Nutzt bewusst `mix_with_entrainment`: Entrainment- und Ambient-Pegel bleiben
/// unabhaengig regelbar, die Mischung erfolgt erst im Master-Schritt.
#[allow(clippy::too_many_arguments)]
fn fill<T>(
    engine: &mut AmbientEngine,
    ent: &mut Entrainment,
    amb_l: &mut [f32],
    amb_r: &mut [f32],
    ent_l: &mut [f32],
    ent_r: &mut [f32],
    mix_l: &mut [f32],
    mix_r: &mut [f32],
    ent_gain: f32,
    master_gain: f32,
    data: &mut [T],
    channels: usize,
) where
    T: Copy + FromSampleF32,
{
    let frames = data.len() / channels.max(1);

    for start in (0..frames).step_by(CHUNK) {
        let n = (frames - start).min(CHUNK);

        ent.fill(&mut ent_l[..n], &mut ent_r[..n]);
        engine.mix_with_entrainment(
            &ent_l[..n],
            &ent_r[..n],
            ent_gain,
            master_gain,
            &mut mix_l[..n],
            &mut mix_r[..n],
        );

        // amb_l/amb_r bleiben als Arbeitspuffer der Engine erhalten - wir
        // brauchen sie hier nur fuer den Fall ohne Entrainment nicht erneut.
        let _ = (&amb_l, &amb_r);

        for i in 0..n {
            for c in 0..channels {
                let v = if c % 2 == 0 { mix_l[i] } else { mix_r[i] };
                data[(start + i) * channels + c] = T::from_f32_sample(v);
            }
        }
    }
}

trait FromSampleF32 {
    fn from_f32_sample(v: f32) -> Self;
}

impl FromSampleF32 for f32 {
    #[inline]
    fn from_f32_sample(v: f32) -> Self {
        v
    }
}

impl FromSampleF32 for i16 {
    #[inline]
    fn from_f32_sample(v: f32) -> Self {
        (v.clamp(-1.0, 1.0) * i16::MAX as f32) as i16
    }
}

impl FromSampleF32 for u16 {
    #[inline]
    fn from_f32_sample(v: f32) -> Self {
        ((v.clamp(-1.0, 1.0) * 0.5 + 0.5) * u16::MAX as f32) as u16
    }
}

// ===========================================================================
// Export mit Equal-Power-Loop-Crossfade
// ===========================================================================

fn export_wav(
    controls: std::sync::Arc<EngineControls>,
    path: &str,
    seconds: f32,
    crossfade_s: f32,
    carrier_hz: f32,
    beat_hz: f32,
    ent_gain: f32,
    master_gain: f32,
) -> Result<(), String> {
    let total = (seconds.max(1.0) * SR as f32) as usize;
    let xf = ((crossfade_s.max(0.0) * SR as f32) as usize).min(total / 2);

    // Zusaetzlich xf Frames rendern: das ist das Material, das natuerlich auf
    // das Loop-Ende folgen wuerde. Damit laesst sich der Uebergang Ende ->
    // Anfang ohne Pegel-Einbruch ueberblenden.
    let render_len = total + xf;

    let mut buf_l = vec![0.0f32; render_len];
    let mut buf_r = vec![0.0f32; render_len];

    let mut engine = AmbientEngine::new(controls);
    let mut ent = Entrainment::new(carrier_hz, beat_hz, SR);
    let mut ent_l = vec![0.0f32; CHUNK];
    let mut ent_r = vec![0.0f32; CHUNK];

    let mut pos = 0;
    while pos < render_len {
        let n = (render_len - pos).min(CHUNK);
        ent.fill(&mut ent_l[..n], &mut ent_r[..n]);
        engine.mix_with_entrainment(
            &ent_l[..n],
            &ent_r[..n],
            ent_gain,
            master_gain,
            &mut buf_l[pos..pos + n],
            &mut buf_r[pos..pos + n],
        );
        pos += n;
    }

    // Equal-Power-Crossfade: buf[total..total+xf] fliesst in buf[0..xf]
    if xf > 0 {
        for k in 0..xf {
            let w = k as f32 / xf as f32;
            let a = (w * std::f32::consts::PI / 2.0).sin();
            let b = (w * std::f32::consts::PI / 2.0).cos();
            let l = buf_l[total + k] * b + buf_l[k] * a;
            let r = buf_r[total + k] * b + buf_r[k] * a;
            buf_l[k] = l;
            buf_r[k] = r;
        }
    }

    let spec = hound::WavSpec {
        channels: 2,
        sample_rate: SR,
        bits_per_sample: 16,
        sample_format: hound::SampleFormat::Int,
    };

    let mut writer = hound::WavWriter::create(path, spec)
        .map_err(|e| format!("WAV anlegen: {e}"))?;

    for i in 0..total {
        let l = (buf_l[i].clamp(-1.0, 1.0) * i16::MAX as f32) as i16;
        let r = (buf_r[i].clamp(-1.0, 1.0) * i16::MAX as f32) as i16;
        writer.write_sample(l).map_err(|e| format!("WAV schreiben: {e}"))?;
        writer.write_sample(r).map_err(|e| format!("WAV schreiben: {e}"))?;
    }

    writer.finalize().map_err(|e| format!("WAV abschliessen: {e}"))?;

    // Kennzahlen zur Kontrolle
    let mut peak = 0.0f32;
    let mut sum = 0.0f64;
    for i in 0..total {
        let m = buf_l[i].abs().max(buf_r[i].abs());
        if m > peak {
            peak = m;
        }
        sum += (buf_l[i] as f64) * (buf_l[i] as f64);
    }
    let rms = (sum / total as f64).sqrt();

    println!(
        "Export: {path}  ({:.1} s, {total} Frames, {SR} Hz, 16 Bit Stereo)",
        total as f32 / SR as f32
    );
    println!(
        "  Crossfade: {:.1} s   Spitze: {peak:.3}   RMS: {rms:.4} ({:+.1} dB)",
        xf as f32 / SR as f32,
        if rms > 0.0 {
            20.0 * (rms as f32).log10()
        } else {
            -999.0
        }
    );

    Ok(())
}

// ===========================================================================
// main
// ===========================================================================

fn main() {
    let args = parse_args();

    if args.list {
        println!("Verfuegbare Klangwelten:");
        for w in AmbientWorld::ALL {
            let short = format!("{:?}", w).to_lowercase();
            println!("  {:<24} {}  ({short})", w.label(), w.label_en());
        }
        return;
    }

    println!(
        "Klangwelt: {}   Ambient: {:+.1} dB  ({:.3} linear)",
        args.world.label(),
        args.ambient_db,
        db_to_lin(args.ambient_db)
    );
    if args.entrainment_hz > 0.0 {
        println!(
            "Entrainment: {:.2} Hz Schwebung auf {:.1} Hz, Pegel {:.2}",
            args.entrainment_hz, args.carrier_hz, args.ent_gain
        );
    }

    let controls = EngineControls::new(args.ambient_db, args.world);

    if let Some(path) = &args.export {
        if let Err(e) = export_wav(
            std::sync::Arc::clone(&controls),
            path,
            args.seconds,
            args.loop_crossfade,
            args.carrier_hz,
            args.entrainment_hz,
            args.ent_gain,
            args.master_gain,
        ) {
            eprintln!("Export fehlgeschlagen: {e}");
            std::process::exit(1);
        }
    }

    let should_play = args.play || args.export.is_none();
    if should_play {
        if let Err(e) = run_playback(
            controls,
            args.carrier_hz,
            args.entrainment_hz,
            args.ent_gain,
            args.master_gain,
        ) {
            eprintln!("Wiedergabe fehlgeschlagen: {e}");
            std::process::exit(1);
        }
    }
}