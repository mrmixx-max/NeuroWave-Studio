//! Lokalisierung: Deutsch / Englisch.
//!
//! Alle sichtbaren Oberflaechentexte liegen in `UI_DE` / `UI_EN`.
//! Inhaltsdaten (Programme, Presets, Baender, Modi) tragen ihre
//! Uebersetzungen direkt in den jeweiligen Modulen.

use serde::{Deserialize, Serialize};

#[derive(Clone, Copy, PartialEq, Eq, Serialize, Deserialize, Debug)]
#[derive(Default)]
pub enum Lang {
    #[default]
    De,
    En,
}



impl Lang {
    pub const ALL: [Lang; 2] = [Lang::De, Lang::En];

    pub fn code(self) -> &'static str {
        match self {
            Lang::De => "DE",
            Lang::En => "EN",
        }
    }

    pub fn name(self) -> &'static str {
        match self {
            Lang::De => "Deutsch",
            Lang::En => "English",
        }
    }

    pub fn ui(self) -> &'static Ui {
        match self {
            Lang::De => &UI_DE,
            Lang::En => &UI_EN,
        }
    }
}

pub struct Ui {
    // ---- Kopfzeile ----
    pub edition: &'static str,
    pub state_ready: &'static str,
    pub state_running: &'static str,

    // ---- Seitenleiste ----
    pub nav_studio: &'static str,
    pub nav_mixer: &'static str,
    pub nav_presets: &'static str,
    pub nav_editor: &'static str,
    pub nav_timer: &'static str,
    pub brand_lab: &'static str,
    pub label_beat: &'static str,
    pub label_carrier: &'static str,

    // ---- Statusmeldungen ----
    pub st_audio_ready: &'static str,
    pub st_audio_error: &'static str,
    pub st_playing: &'static str,
    pub st_paused: &'static str,
    pub st_stopped: &'static str,
    pub st_session_done: &'static str,
    pub st_program_loaded: &'static str,
    pub st_freq_loaded: &'static str,
    pub st_band_active: &'static str,
    pub st_ambient: &'static str,
    pub st_method: &'static str,

    // ---- Studio ----
    pub active_band: &'static str,
    pub generator: &'static str,
    pub beat_freq: &'static str,
    pub carrier_freq: &'static str,
    pub method: &'static str,
    pub waveform: &'static str,
    pub duty_cycle: &'static str,
    pub btn_start: &'static str,
    pub btn_pause: &'static str,
    pub btn_stop: &'static str,
    pub volume: &'static str,
    pub mute: &'static str,
    pub manual: &'static str,
    pub headphones_recommended: &'static str,
    pub no_headphones: &'static str,
    pub oscilloscope: &'static str,
    pub samples: &'static str,
    pub peak: &'static str,

    // ---- Mixer ----
    pub mixing_console: &'static str,
    pub tone_volume: &'static str,
    pub ambient_volume: &'static str,
    pub master_volume: &'static str,
    pub crossfader: &'static str,
    pub balance: &'static str,
    pub tone_muted: &'static str,
    pub ambient_muted: &'static str,
    pub ambient_world: &'static str,
    pub single_layers: &'static str,
    pub layer_ocean: &'static str,
    pub layer_rain: &'static str,
    pub layer_wind: &'static str,
    pub layer_fire: &'static str,
    pub layer_pink: &'static str,
    pub layer_brown: &'static str,
    pub layer_pad: &'static str,
    pub layer_harp: &'static str,
    pub layer_bowls: &'static str,
    pub layer_drone: &'static str,
    pub layer_space: &'static str,
    pub layer_monochord: &'static str,
    pub layer_organ: &'static str,
    pub layer_gong: &'static str,
    pub layer_choir: &'static str,
    pub layer_crystal: &'static str,
    pub layer_cyberpunk: &'static str,
    /// Sphere-Picker (Vol. 5)
    pub sphere_title: &'static str,
    pub sphere_off: &'static str,
    pub sphere_hint: &'static str,
    /// Göttliche Klangsphären (Vol. 6)
    pub sphere_v6_title: &'static str,
    pub sphere_v6_hint: &'static str,

    // ---- Presets ----
    pub library_title: &'static str,
    pub library_sub: &'static str,
    pub all: &'static str,

    // ---- Editor ----
    pub program_studio: &'static str,
    pub program_studio_sub: &'static str,
    pub view_programs: &'static str,
    pub view_frequencies: &'static str,
    pub program_studio_title: &'static str,
    pub col_phase: &'static str,
    pub col_duration: &'static str,
    pub col_frequency: &'static str,
    pub col_carrier: &'static str,
    pub min_short: &'static str,

    // ---- Timer ----
    pub session_control: &'static str,
    pub duration_minutes: &'static str,
    pub infinite: &'static str,
    pub fade_in: &'static str,
    pub fade_out: &'static str,
    pub end_bell: &'static str,
    pub ramp: &'static str,
    pub ramp_target: &'static str,
    pub progress: &'static str,
    pub fade_gain: &'static str,
    pub phase_of: &'static str,
    pub safety_title: &'static str,
    pub safety_text: &'static str,

    // ---- Export / Aufnahme ----
    pub export_title: &'static str,
    pub export_format: &'static str,
    pub export_folder: &'static str,
    pub export_start: &'static str,
    pub export_stop: &'static str,
    pub export_running: &'static str,
    pub export_saved: &'static str,
    pub export_open: &'static str,
    pub export_hint: &'static str,
}

pub static UI_DE: Ui = Ui {
    edition: "Windows Edition 1.0",
    state_ready: "BEREIT",
    state_running: "LAEUFT",

    nav_studio: "Studio",
    nav_mixer: "Mixer",
    nav_presets: "Presets",
    nav_editor: "Editor",
    nav_timer: "Timer",
    brand_lab: "Obsidian Acoustic Lab",
    label_beat: "Beat",
    label_carrier: "Traeger",

    st_audio_ready: "Audio bereit",
    st_audio_error: "Audio nicht verfuegbar",
    st_playing: "Wiedergabe laeuft",
    st_paused: "Pausiert",
    st_stopped: "Gestoppt",
    st_session_done: "Session abgeschlossen",
    st_program_loaded: "Programm geladen",
    st_freq_loaded: "Frequenz geladen",
    st_band_active: "Band aktiv",
    st_ambient: "Ambient",
    st_method: "Methode",

    active_band: "AKTIVES BAND",
    generator: "GENERATOR",
    beat_freq: "Beat-Frequenz (Hz)",
    carrier_freq: "Traegerfrequenz (Hz)",
    method: "Methode",
    waveform: "Welle",
    duty_cycle: "Duty-Cycle (Pulsbreite)",
    
    btn_start: "\u{25B6}  Start",
    btn_pause: "\u{23F8}  Pause",
    btn_stop: "\u{23F9}  Stopp",
    volume: "Lautstaerke",
    mute: "Stumm",
    manual: "Manuell",
    headphones_recommended: "\u{1F3A7} Stereo-Kopfhoerer empfohlen",
    no_headphones: "\u{1F3A7} Funktioniert auch ohne Kopfhoerer",
    oscilloscope: "OSZILLOSKOP",
    samples: "Samples",
    peak: "Spitze",

    mixing_console: "MISCHPULT",
    tone_volume: "Ton-Lautstaerke",
    ambient_volume: "Ambient-Lautstaerke",
    master_volume: "Master-Lautstaerke",
    crossfader: "Crossfader (-1 Generator .. +1 Ambient)",
    balance: "Stereo-Balance",
    tone_muted: "Ton stumm",
    ambient_muted: "Ambient stumm",
    ambient_world: "AMBIENT-KLANGWELT",
    single_layers: "Einzelne Layer",
    layer_ocean: "Ozean",
    layer_rain: "Regen",
    layer_wind: "Wind",
    layer_fire: "Feuer",
    layer_pink: "Rosa Rauschen",
    layer_brown: "Braunrauschen",
    layer_pad: "Sphaeren-Pad",
    layer_harp: "Aether-Harfe",
    layer_bowls: "Klangschalen",
    layer_drone: "Tiefen-Drone",
    layer_space: "Weltraum",
    layer_monochord: "Monochord",
    layer_organ: "Orgel",
    layer_gong: "Gong",
    layer_choir: "Chor",
    layer_crystal: "Kristall",
    layer_cyberpunk: "Cyberpunk",
    sphere_title: "DARK-SPACE-SPHÄREN (VOL. 5)",
    sphere_off: "Aus",
    sphere_hint: "Eigener Bus, unabhängig von den Klangwelten oben.",
    sphere_v6_title: "GÖTTLICHE KLANGSPHÄREN (VOL. 6 · IMPERIAL GOLD)",
    sphere_v6_hint: "36 sakral-kosmische Naturton-Sphären mit Kathedral-Shimmer & 1,5-s-Crossfade.",

    library_title: "LUNARSIGHT-FREQUENZBIBLIOTHEK",
    library_sub: "kuratierte Frequenzen",
    all: "Alle",

    program_studio: "PROGRAMM-STUDIO",
    program_studio_sub: "eingebaute Multi-Phasen-Programme - zur Wiedergabe anklicken",
    view_programs: "Programme",
    view_frequencies: "Frequenzen",
    program_studio_title: "PROGRAMMBIBLIOTHEK",
    col_phase: "PHASE",
    col_duration: "DAUER",
    col_frequency: "FREQUENZ",
    col_carrier: "TRAEGER",
    min_short: "Min",
    

    session_control: "SESSION-STEUERUNG",
    duration_minutes: "Sitzungsdauer (Minuten)",
    infinite: "Unendlich (bis manueller Stopp)",
    fade_in: "Einblenden (s)",
    fade_out: "Ausblenden (s)",
    end_bell: "End-Glocke",
    ramp: "Frequenz-Rampe (nur im manuellen Modus)",
    ramp_target: "Ziel-Beat-Frequenz (Hz)",
    progress: "FORTSCHRITT",
    fade_gain: "Fade-Gain",
    phase_of: "Phase",
    safety_title: "SICHERHEITSHINWEIS",
    safety_text: "Nicht bei Epilepsie, Herzschrittmachern, in der Schwangerschaft oder bei akuten psychiatrischen Erkrankungen anwenden. Delta-, Theta- und Epsilon-Programme niemals im Strassenverkehr oder beim Bedienen von Maschinen hoeren. Leise hoeren - 60 % genuegen.",

    export_title: "AUFNAHME / EXPORT",
    export_format: "Format",
    export_folder: "Zielordner",
    export_start: "\u{23FA}  Aufnahme starten",
    export_stop: "\u{23F9}  Aufnahme stoppen",
    export_running: "Aufnahme laeuft",
    export_saved: "Gespeichert",
    export_open: "Ordner oeffnen",
    export_hint: "Die Aufnahme erfasst exakt das, was du hoerst - inklusive Ambient und Lautstaerke. WAV ist verlustfrei (16 Bit), MP3 spart Platz (192 kbit/s).",
};

pub static UI_EN: Ui = Ui {
    edition: "Windows Edition 1.0",
    state_ready: "READY",
    state_running: "RUNNING",

    nav_studio: "Studio",
    nav_mixer: "Mixer",
    nav_presets: "Presets",
    nav_editor: "Editor",
    nav_timer: "Timer",
    brand_lab: "Obsidian Acoustic Lab",
    label_beat: "Beat",
    label_carrier: "Carrier",

    st_audio_ready: "Audio ready",
    st_audio_error: "Audio unavailable",
    st_playing: "Playing",
    st_paused: "Paused",
    st_stopped: "Stopped",
    st_session_done: "Session complete",
    st_program_loaded: "Program loaded",
    st_freq_loaded: "Frequency loaded",
    st_band_active: "Band active",
    st_ambient: "Ambience",
    st_method: "Method",

    active_band: "ACTIVE BAND",
    generator: "GENERATOR",
    beat_freq: "Beat frequency (Hz)",
    carrier_freq: "Carrier frequency (Hz)",
    method: "Method",
    waveform: "Waveform",
    duty_cycle: "Duty cycle (pulse width)",
    
    btn_start: "\u{25B6}  Start",
    btn_pause: "\u{23F8}  Pause",
    btn_stop: "\u{23F9}  Stop",
    volume: "Volume",
    mute: "Mute",
    manual: "Manual",
    headphones_recommended: "\u{1F3A7} Stereo headphones recommended",
    no_headphones: "\u{1F3A7} Works without headphones too",
    oscilloscope: "OSCILLOSCOPE",
    samples: "samples",
    peak: "Peak",

    mixing_console: "MIXER",
    tone_volume: "Tone volume",
    ambient_volume: "Ambience volume",
    master_volume: "Master volume",
    crossfader: "Crossfader (-1 generator .. +1 ambience)",
    balance: "Stereo balance",
    tone_muted: "Mute tone",
    ambient_muted: "Mute ambience",
    ambient_world: "AMBIENT SOUNDSCAPES",
    single_layers: "Individual layers",
    layer_ocean: "Ocean",
    layer_rain: "Rain",
    layer_wind: "Wind",
    layer_fire: "Fire",
    layer_pink: "Pink noise",
    layer_brown: "Brown noise",
    layer_pad: "Celestial pad",
    layer_harp: "Aether harp",
    layer_bowls: "Singing bowls",
    layer_drone: "Deep drone",
    layer_space: "Deep space",
    layer_monochord: "Monochord",
    layer_organ: "Organ",
    layer_gong: "Gong",
    layer_choir: "Choir",
    layer_crystal: "Crystal",
    layer_cyberpunk: "Cyberpunk",
    sphere_title: "DARK SPACE SPHERES (VOL. 5)",
    sphere_off: "Off",
    sphere_hint: "Independent bus, separate from the soundscapes above.",
    sphere_v6_title: "DIVINE SOUND SPHERES (VOL. 6 · IMPERIAL GOLD)",
    sphere_v6_hint: "36 sacred just-intonation spheres with cathedral shimmer & 1.5 s crossfade.",

    library_title: "LUNARSIGHT FREQUENCY LIBRARY",
    library_sub: "curated frequencies",
    all: "All",

    program_studio: "PROGRAM STUDIO",
    program_studio_sub: "built-in multi-stage programs - click to play",
    view_programs: "Programs",
    view_frequencies: "Frequencies",
    program_studio_title: "PROGRAM LIBRARY",
    col_phase: "PHASE",
    col_duration: "DURATION",
    col_frequency: "FREQUENCY",
    col_carrier: "CARRIER",
    min_short: "min",
    

    session_control: "SESSION CONTROL",
    duration_minutes: "Session duration (minutes)",
    infinite: "Endless (until manual stop)",
    fade_in: "Fade in (s)",
    fade_out: "Fade out (s)",
    end_bell: "End bell",
    ramp: "Frequency ramp (manual mode only)",
    ramp_target: "Target beat frequency (Hz)",
    progress: "PROGRESS",
    fade_gain: "Fade gain",
    phase_of: "Phase",
    safety_title: "SAFETY NOTICE",
    safety_text: "Do not use if you have epilepsy or other seizure disorders, an implanted pacemaker or defibrillator, if you are pregnant, or if you have an acute psychiatric condition. Never play delta, theta or epsilon programs while driving or operating machinery. Keep the volume low - 60 % is plenty.",

    export_title: "RECORDING / EXPORT",
    export_format: "Format",
    export_folder: "Output folder",
    export_start: "\u{23FA}  Start recording",
    export_stop: "\u{23F9}  Stop recording",
    export_running: "Recording",
    export_saved: "Saved",
    export_open: "Open folder",
    export_hint: "The recording captures exactly what you hear - including ambience and volume. WAV is lossless (16-bit), MP3 saves space (192 kbit/s).",
};
