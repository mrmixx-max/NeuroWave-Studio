//! Aufnahme der Ausgabe in WAV oder MP3.
//!
//! Die Engine liefert die fertig gemischten Stereosamples; dieses Modul
//! schreibt sie streamend auf die Platte (kein Puffer im RAM).

use std::fs::File;
use std::io::{BufWriter, Write};
use std::path::{Path, PathBuf};

#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub enum Format {
    Wav,
    Mp3,
}

impl Format {
    pub const ALL: [Format; 2] = [Format::Wav, Format::Mp3];

    pub fn ext(self) -> &'static str {
        match self {
            Format::Wav => "wav",
            Format::Mp3 => "mp3",
        }
    }

    pub fn code(self) -> &'static str {
        match self {
            Format::Wav => "WAV",
            Format::Mp3 => "MP3",
        }
    }
}

enum Sink {
    Wav(Box<hound::WavWriter<BufWriter<File>>>),
    Mp3 {
        enc: Box<mp3lame_encoder::Encoder>,
        file: BufWriter<File>,
        buf: Vec<u8>,
    },
}

pub struct Recorder {
    sink: Sink,
    pub path: PathBuf,
    pub frames: u64,
    pub sample_rate: u32,
    pub channels: u16,
    write_error: Option<String>,
}

impl Recorder {
    pub fn start(
        dir: &Path,
        base_name: &str,
        format: Format,
        sample_rate: u32,
        channels: u16,
    ) -> Result<Self, String> {
        std::fs::create_dir_all(dir).map_err(|e| format!("Ordner: {e}"))?;
        let channels = channels.max(1);
        let sample_rate = sample_rate.max(8000);
        let path = unique_path(dir, base_name, format.ext());

        let sink = match format {
            Format::Wav => {
                let spec = hound::WavSpec {
                    channels,
                    sample_rate,
                    bits_per_sample: 16,
                    sample_format: hound::SampleFormat::Int,
                };
                let w = hound::WavWriter::create(&path, spec)
                    .map_err(|e| format!("WAV-Datei: {e}"))?;
                Sink::Wav(Box::new(w))
            }
            Format::Mp3 => {
                use mp3lame_encoder::{Bitrate, Builder, Mode, Quality};
                let mut b = Builder::new().ok_or_else(|| "LAME-Initialisierung fehlgeschlagen".to_string())?;
                b.set_num_channels(channels as u8).map_err(|e| format!("{e:?}"))?;
                b.set_sample_rate(sample_rate).map_err(|e| format!("{e:?}"))?;
                b.set_brate(Bitrate::Kbps192).map_err(|e| format!("{e:?}"))?;
                b.set_quality(Quality::Best).map_err(|e| format!("{e:?}"))?;
                b.set_mode(if channels >= 2 { Mode::Stereo } else { Mode::Mono })
                    .map_err(|e| format!("{e:?}"))?;
                let enc = b.build().map_err(|e| format!("{e:?}"))?;
                let file = BufWriter::new(File::create(&path).map_err(|e| format!("Datei: {e}"))?);
                Sink::Mp3 {
                    enc: Box::new(enc),
                    file,
                    buf: Vec::with_capacity(16384),
                }
            }
        };

        Ok(Self {
            sink,
            path,
            frames: 0,
            sample_rate,
            channels,
            write_error: None,
        })
    }

    /// Interleaved Stereo-Samples schreiben.
    pub fn write(&mut self, interleaved: &[f32]) {
        if interleaved.is_empty() || self.write_error.is_some() {
            return;
        }
        match &mut self.sink {
            Sink::Wav(w) => {
                for s in interleaved {
                    let v = (s.clamp(-1.0, 1.0) * i16::MAX as f32) as i16;
                    if let Err(e) = w.write_sample(v) {
                        self.write_error = Some(format!("{e}"));
                        return;
                    }
                }
            }
            Sink::Mp3 { enc, file, buf } => {
                buf.clear();
                if let Err(e) = enc.encode_to_vec(mp3lame_encoder::InterleavedPcm(interleaved), buf) {
                    self.write_error = Some(format!("{e:?}"));
                    return;
                }
                if let Err(e) = file.write_all(buf) {
                    self.write_error = Some(format!("{e}"));
                    return;
                }
            }
        }
        self.frames += (interleaved.len() / self.channels.max(1) as usize) as u64;
    }

    pub fn duration_secs(&self) -> f64 {
        self.frames as f64 / self.sample_rate.max(1) as f64
    }

    pub fn error(&self) -> Option<&str> {
        self.write_error.as_deref()
    }

    /// Datei abschliessen (Header/Flush) und den Pfad zurueckgeben.
    pub fn finish(self) -> Result<PathBuf, String> {
        let path = self.path.clone();
        if let Some(e) = self.write_error {
            return Err(e);
        }
        match self.sink {
            Sink::Wav(w) => w.finalize().map_err(|e| format!("{e}"))?,
            Sink::Mp3 {
                mut enc,
                mut file,
                mut buf,
            } => {
                buf.clear();
                let _ = enc.flush_to_vec::<mp3lame_encoder::FlushNoGap>(&mut buf);
                file.write_all(&buf).map_err(|e| format!("{e}"))?;
                file.flush().map_err(|e| format!("{e}"))?;
            }
        }
        Ok(path)
    }
}

/// Kollisionsfreier Dateiname: `NeuroWave 2026-12-04 14-30-05.wav`
fn unique_path(dir: &Path, base: &str, ext: &str) -> PathBuf {
    let stamp = time_stamp();
    let mut p = dir.join(format!("{base} {stamp}.{ext}"));
    let mut n = 2;
    while p.exists() {
        p = dir.join(format!("{base} {stamp} ({n}).{ext}"));
        n += 1;
    }
    p
}

fn time_stamp() -> String {
    // Ohne Chrono: Systemzeit in UTC-Bestandteile zerlegen
    let secs = std::time::SystemTime::now()
        .duration_since(std::time::UNIX_EPOCH)
        .map(|d| d.as_secs())
        .unwrap_or(0) as i64;
    let days = secs.div_euclid(86_400);
    let tod = secs.rem_euclid(86_400);
    let (h, mi, s) = (tod / 3600, (tod % 3600) / 60, tod % 60);

    // Zivile Datumsrechnung (Howard Hinnant)
    let z = days + 719_468;
    let era = if z >= 0 { z } else { z - 146_096 } / 146_097;
    let doe = z - era * 146_097;
    let yoe = (doe - doe / 1460 + doe / 36_524 - doe / 146_096) / 365;
    let y = yoe + era * 400;
    let doy = doe - (365 * yoe + yoe / 4 - yoe / 100);
    let mp = (5 * doy + 2) / 153;
    let d = doy - (153 * mp + 2) / 5 + 1;
    let m = if mp < 10 { mp + 3 } else { mp - 9 };
    let y = if m <= 2 { y + 1 } else { y };

    format!("{y:04}-{m:02}-{d:02} {h:02}-{mi:02}-{s:02}")
}

/// Standard-Ausgabeordner: `%USERPROFILE%\Music\NeuroWave`
pub fn default_dir() -> PathBuf {
    let home = std::env::var("USERPROFILE").unwrap_or_else(|_| ".".to_string());
    PathBuf::from(home).join("Music").join("NeuroWave")
}
