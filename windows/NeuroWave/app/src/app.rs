//! NeuroWave Studio - Anwendungszustand und Benutzeroberflaeche (DE/EN).

use std::path::PathBuf;
use std::time::Instant;

use egui::{Color32, RichText};

use crate::audio::{AudioEngine, EngineParams, ScopeData, ENV_LEN, SCOPE_LEN, SPECTRUM_BINS};
use crate::dark_space_drones_v5::DarkSpaceDroneV5;
use crate::editor::{self, EditorAction, EditorView, ProgramEditorState};
use crate::i18n::{Lang, Ui};
use crate::model::*;
use crate::presets::lunar_presets;
use crate::programs::builtin_programs;
use crate::recorder::{Format, Recorder};
use crate::spheres_v6_data::DivineSphereV6;
use crate::theme;

#[derive(Clone, Copy, PartialEq, Eq)]
pub enum Tab {
    Studio,
    Mixer,
    Presets,
    Editor,
    Timer,
}

/// Was der Bereich "Presets" gerade zeigt.
///
/// Vorher zeigte dieser Bereich ausschliesslich die LunarSight-Frequenzen -
/// die 64 Programme waren nur ueber den Editor erreichbar. Das war der Grund,
/// warum die Bibliothek unvollstaendig wirkte.
#[derive(Clone, Copy, PartialEq, Eq)]
pub enum PresetView {
    Programs,
    Frequencies,
}

impl Tab {
    pub fn index(self) -> u8 {
        match self {
            Tab::Studio => 0,
            Tab::Mixer => 1,
            Tab::Presets => 2,
            Tab::Editor => 3,
            Tab::Timer => 4,
        }
    }

    pub fn from_index(i: u8) -> Tab {
        match i {
            1 => Tab::Mixer,
            2 => Tab::Presets,
            3 => Tab::Editor,
            4 => Tab::Timer,
            _ => Tab::Studio,
        }
    }
}

/// Lautstaerke-Regler mit dB-Kennlinie (gehoerrichtig statt linear).
/// Der Zustand bleibt linear (0..1) gespeichert, der Regler arbeitet in dB.
fn volume_slider(ui: &mut egui::Ui, gain: &mut f32, label: &str) -> egui::Response {
    let mut db = gain_to_db(*gain);
    let r = ui.add(
        egui::Slider::new(&mut db, -60.0..=6.0)
            .text(label)
            .suffix(" dB")
            .fixed_decimals(1),
    );
    if r.changed() {
        *gain = db_to_gain(db);
    }
    r
}

pub struct NeuroWaveApp {
    pub settings: Settings,
    pub engine: AudioEngine,
    pub programs: Vec<BrainwavePreset>,
    pub presets: Vec<FrequencyPreset>,
    pub tab: Tab,

    pub playing: bool,
    pub elapsed: f32,
    pub stage_index: usize,
    pub active_program: Option<String>,
    pub active_stage_label: String,
    pub current_beat: f32,
    pub current_carrier: f32,
    pub gamma_overlay: bool,

    pub fade_gain: f32,
    pub bell_env: f32,
    pub bell_pending: bool,

    pub status: String,
    pub preset_group: String,
    pub program_filter: usize,
    pub program_search: String,
    pub manual_duty_override: bool,
    /// Säulen-Filter für die 52 Vol.-6-/Säule-VII-Klangsphären (0 = Alle, 1..=7 = Säule).
    pub sphere_v6_pillar: u8,
    /// Umschalter im Presets-Bereich: Programme oder Frequenzen.
    pub preset_view: PresetView,

    pub recorder: Option<Recorder>,
    pub rec_format: Format,
    pub rec_dir: PathBuf,
    pub rec_status: String,

    pub editor: ProgramEditorState,
    custom_programs: Vec<BrainwavePreset>,
    custom_programs_path: PathBuf,

    last_tick: Instant,
    save_timer: f32,
    settings_path: PathBuf,
    frame_counter: u64,
    relabel_status: bool,
}

impl NeuroWaveApp {
    pub fn new(cc: &eframe::CreationContext<'_>) -> Self {
        theme::apply(&cc.egui_ctx);

        let settings_path = config_dir().join("settings.json");
        let settings = std::fs::read_to_string(&settings_path)
            .ok()
            .and_then(|s| serde_json::from_str::<Settings>(&s).ok())
            .unwrap_or_default();

        let custom_programs_path = config_dir().join("custom_programs.json");
        let custom_programs = editor::load_custom_programs(&custom_programs_path);
        let mut programs = builtin_programs();
        programs.extend(custom_programs.iter().cloned());

        let engine = AudioEngine::new();
        let t = settings.lang.ui();
        let status = match &engine.error {
            Some(e) => format!("{}: {e}", t.st_audio_error),
            None => format!(
                "{} - {} @ {:.0} Hz",
                t.st_audio_ready, engine.device_name, engine.sample_rate
            ),
        };

        let current_beat = settings.beat_hz;
        let current_carrier = settings.carrier_hz;
        let last_tab = settings.last_tab;

        Self {
            settings,
            engine,
            programs,
            presets: lunar_presets(),
            tab: Tab::from_index(last_tab),
            playing: false,
            elapsed: 0.0,
            stage_index: 0,
            active_program: None,
            active_stage_label: String::new(),
            current_beat,
            current_carrier,
            gamma_overlay: false,
            fade_gain: 1.0,
            bell_env: 0.0,
            bell_pending: false,
            status,
            preset_group: String::new(),
            program_filter: 99,
            program_search: String::new(),
            manual_duty_override: false,
            sphere_v6_pillar: 0,
            preset_view: PresetView::Programs,
            recorder: None,
            rec_format: Format::Wav,
            rec_dir: crate::recorder::default_dir(),
            rec_status: String::new(),
            editor: ProgramEditorState::default(),
            custom_programs,
            custom_programs_path,
            last_tick: Instant::now(),
            save_timer: 0.0,
            settings_path,
            frame_counter: 0,
            relabel_status: false,
        }
    }

    #[inline]
    fn lang(&self) -> Lang {
        self.settings.lang
    }

    #[inline]
    fn tr(&self) -> &'static Ui {
        self.settings.lang.ui()
    }

    // ------------------------------------------------------------------
    // Wiedergabe-Logik
    // ------------------------------------------------------------------

    fn session_total(&self) -> f32 {
        self.settings.timer.duration_minutes.max(1) as f32 * 60.0
    }

    fn tick(&mut self, ctx: &egui::Context) {
        let now = Instant::now();
        let dt = (now - self.last_tick).as_secs_f32().clamp(0.0, 0.25);
        self.last_tick = now;

        if self.playing {
            self.elapsed += dt;
        }

        let lang = self.settings.lang;
        let t = lang.ui();

        let (mut target_beat, mut target_carrier, mut stage_label, mut gamma) = (
            self.settings.beat_hz,
            self.settings.carrier_hz,
            t.manual.to_string(),
            false,
        );

        if let Some(p) = self
            .active_program
            .as_ref()
            .and_then(|id| self.programs.iter().find(|p| &p.id == id))
            .cloned()
        {
            // WICHTIG: self.settings.mode wird hier NICHT ueberschrieben, damit
            // Binaural / Isochron / Monaural / Bilateral / Kombiniert jederzeit
            // frei live waehrend eines laufenden Programms umgeschaltet werden koennen!
            let stages = p.stages.clone();
            let mut acc = 0.0f32;
            for (i, st) in stages.iter().enumerate() {
                let dur = st.minutes.max(1) as f32 * 60.0;
                if self.elapsed < acc + dur || i == stages.len() - 1 {
                    let local = ((self.elapsed - acc) / dur.max(1.0)).clamp(0.0, 1.0);
                    let shaped = st.ramp_curve.shape(local);
                    target_beat = st.start_hz + (st.end_hz - st.start_hz) * shaped;
                    target_carrier = st.carrier_hz;
                    gamma = st.gamma_overlay;
                    stage_label = format!("{} ({}/{})", st.label(lang), i + 1, stages.len());
                    if self.stage_index != i {
                        self.stage_index = i;
                        if !self.manual_duty_override {
                            self.settings.duty = st.duty;
                        }
                    }
                    break;
                }
                acc += dur;
            }
            self.gamma_overlay = gamma;
        } else if self.settings.timer.ramp_enabled {
            let total = self.session_total();
            let local = (self.elapsed / total).clamp(0.0, 1.0);
            target_beat = self.settings.beat_hz
                + (self.settings.timer.ramp_target_hz - self.settings.beat_hz) * local;
        }

        let k = (dt * 6.0).clamp(0.0, 1.0);
        self.current_beat += (target_beat - self.current_beat) * k;
        self.current_carrier += (target_carrier - self.current_carrier) * k;
        self.active_stage_label = stage_label;

        // ---- Fade-In / Fade-Out ----
        let fin = self.settings.timer.fade_in_seconds.max(1) as f32;
        let fout = self.settings.timer.fade_out_seconds.max(1) as f32;
        let mut gain = 1.0f32;
        if self.playing {
            // Direkt nach dem Start (elapsed == 0) sofort volle Lautstärke,
            // kein stummer Fade-In-Anfang mehr.
            if self.elapsed <= 0.0 {
                gain = 1.0;
            } else if self.elapsed < fin {
                gain = (self.elapsed / fin).clamp(0.0, 1.0);
            }
            if !self.settings.timer.infinite {
                let remain = self.session_total() - self.elapsed;
                if remain < fout {
                    gain = gain.min((remain / fout).clamp(0.0, 1.0));
                }
            }
        }
        self.fade_gain = gain;

        // ---- Session-Ende ----
        if self.playing && !self.settings.timer.infinite && self.elapsed >= self.session_total() {
            self.playing = false;
            self.elapsed = self.session_total();
            if self.settings.timer.end_bell {
                self.bell_env = 1.0;
                self.bell_pending = true;
            }
            self.status = t.st_session_done.to_string();
            ctx.request_repaint();
        }

        if self.bell_env > 0.0 {
            self.bell_env = (self.bell_env - dt * 1.1).max(0.0);
            ctx.request_repaint();
        }

        if self.relabel_status {
            self.relabel_status = false;
            let ts = self.settings.lang.ui();
            self.status = if self.playing {
                ts.st_playing.to_string()
            } else if self.elapsed <= 0.0 {
                ts.st_stopped.to_string()
            } else {
                ts.st_paused.to_string()
            };
        }

        let params = EngineParams {
            playing: self.playing,
            beat_hz: self.current_beat,
            carrier_hz: self.current_carrier,
            mode: self.settings.mode,
            waveform: self.settings.waveform,
            duty: self.settings.duty,
            softness: self.settings.softness,
            gamma_overlay: self.gamma_overlay,
            ambient: self.settings.ambient,
            mixer: self.settings.mixer,
            gain: self.fade_gain,
            bell: self.bell_env,
            recording: self.recorder.is_some(),
        };
        self.engine.set_params(params);

        // Aufnahmepuffer in die Datei schreiben
        if self.recorder.is_some() {
            let chunk = self.engine.drain_recording();
            if let Some(rec) = self.recorder.as_mut() {
                rec.write(&chunk);
            }
        }

        self.save_timer += dt;
        if self.save_timer > 5.0 {
            self.save_timer = 0.0;
            self.save_settings();
        }
    }

    fn save_settings(&mut self) {
        self.settings.last_tab = self.tab.index();
        if self.active_program.is_none() {
            self.settings.beat_hz = self.current_beat;
            self.settings.carrier_hz = self.current_carrier;
        }
        if let Some(dir) = self.settings_path.parent() {
            let _ = std::fs::create_dir_all(dir);
        }
        if let Ok(json) = serde_json::to_string_pretty(&self.settings) {
            let _ = std::fs::write(&self.settings_path, json);
        }
    }

    /// Wiedergabe starten/pausieren. Nach einer abgelaufenen Session wird
    /// `elapsed` zurueckgesetzt - sonst meldet der naechste Tick sofort
    /// wieder "Session abgeschlossen" und ein Neustart ist unmoeglich.
    fn toggle_play(&mut self) {
        if self.playing {
            self.playing = false;
            self.editor.preview_active = false;
            self.gamma_overlay = false;
            self.status = self.tr().st_paused.to_string();
            return;
        }

        if !self.settings.timer.infinite {
            let total = self.session_total();
            if self.elapsed >= total - 0.05 {
                self.elapsed = 0.0;
                self.stage_index = 0;
                self.bell_env = 0.0;
                self.bell_pending = false;
            }
        }

        self.playing = true;
        self.status = self.tr().st_playing.to_string();
    }

    fn stop(&mut self) {
        self.playing = false;
        self.editor.preview_active = false;
        self.gamma_overlay = false;
        self.elapsed = 0.0;
        self.stage_index = 0;
        self.bell_env = 0.0;
        self.status = self.tr().st_stopped.to_string();
    }

    fn is_custom_program(&self, id: &str) -> bool {
        self.custom_programs.iter().any(|p| p.id == id)
    }

    fn upsert_custom_program(&mut self, preset: BrainwavePreset) {
        if let Some(pos) = self.custom_programs.iter().position(|p| p.id == preset.id) {
            self.custom_programs[pos] = preset.clone();
        } else {
            self.custom_programs.push(preset.clone());
        }
        if let Some(pos) = self.programs.iter().position(|p| p.id == preset.id) {
            self.programs[pos] = preset;
        } else {
            self.programs.push(preset);
        }
        editor::save_custom_programs(&self.custom_programs_path, &self.custom_programs);
    }

    fn delete_custom_program(&mut self, id: &str) {
        self.custom_programs.retain(|p| p.id != id);
        self.programs.retain(|p| p.id != id);
        if self.active_program.as_deref() == Some(id) {
            self.active_program = None;
        }
        if self.editor.draft.editing_id.as_deref() == Some(id) {
            self.editor.draft.editing_id = None;
        }
        editor::save_custom_programs(&self.custom_programs_path, &self.custom_programs);
        self.status = if self.lang() == Lang::En {
            "Custom program deleted".to_string()
        } else {
            "Eigenes Programm geloescht".to_string()
        };
    }

    fn apply_editor_preview(&mut self, start_if_stopped: bool) {
        let idx = self
            .editor
            .draft
            .selected_stage
            .min(self.editor.draft.stages.len().saturating_sub(1));
        let Some(st) = self.editor.draft.stages.get(idx).cloned() else {
            return;
        };
        let d = &self.editor.draft;
        self.active_program = None;
        self.manual_duty_override = false;
        self.settings.beat_hz = st.start_hz.clamp(0.1, 100.0);
        self.settings.carrier_hz = st.carrier_hz.clamp(40.0, 963.0);
        self.current_beat = self.settings.beat_hz;
        self.current_carrier = self.settings.carrier_hz;
        self.settings.mode = d.mode;
        self.settings.duty = st.duty.clamp(0.2, 0.8);
        self.gamma_overlay = st.gamma_overlay;
        self.settings.ambient = d.ambient.layers();
        self.settings.ambient.sphere_v5 = d.sphere_v5;
        self.settings.ambient.sphere_v6 = d.sphere_v6;
        self.active_stage_label = st.label.clone();
        self.editor.preview_active = true;
        self.status = if self.lang() == Lang::En {
            format!("Preview: {}", st.label)
        } else {
            format!("Vorschau: {}", st.label)
        };
        if start_if_stopped && !self.playing {
            self.playing = true;
        }
    }

    fn load_program(&mut self, id: &str) {
        if let Some(p) = self.programs.iter().find(|p| p.id == id).cloned() {
            self.editor.preview_active = false;
            self.active_program = Some(p.id.clone());
            if !self.settings.lock_user_mode {
                self.settings.mode = p.mode;
            }
            self.manual_duty_override = false;
            self.settings.duty = p.stages.first().map(|s| s.duty).unwrap_or(0.5);
            self.settings.ambient = p.ambient.layers();
            self.settings.ambient.sphere_v5 = p.sphere_v5;
            self.settings.ambient.sphere_v6 = p.sphere_v6;
            self.settings.beat_hz = p.stages.first().map(|s| s.start_hz).unwrap_or(10.0);
            self.settings.carrier_hz = p.stages.first().map(|s| s.carrier_hz).unwrap_or(256.0);
            self.current_beat = self.settings.beat_hz;
            self.current_carrier = self.settings.carrier_hz;
            self.settings.timer.duration_minutes = p.total_minutes();
            self.settings.timer.infinite = false;
            self.settings.timer.ramp_enabled = false;
            self.elapsed = 0.0;
            self.stage_index = 0;
            self.bell_env = 0.0;
            let name = p.name(self.lang()).to_string();
            self.status = format!("{}: {}", self.tr().st_program_loaded, name);
            // Automatisch starten, sobald ein Preset geladen wird (sofern nicht schon laufend)
            if !self.playing {
                self.toggle_play();
            }
        }
    }

    fn load_frequency_preset(&mut self, name: &str) {
        let lang = self.lang();
        if let Some(f) = self.presets.iter().find(|p| p.name == name).cloned() {
            self.editor.preview_active = false;
            self.gamma_overlay = false;
            self.active_program = None;
            self.manual_duty_override = false;
            self.settings.beat_hz = f.beat_hz;
            self.settings.carrier_hz = f.carrier_hz;
            if !self.settings.lock_user_mode {
                self.settings.mode = f.mode;
            }
            self.current_beat = f.beat_hz;
            self.current_carrier = f.carrier_hz;
            self.settings.active_preset = Some(f.name.clone());
            self.elapsed = 0.0;
            self.stage_index = 0;
            self.bell_env = 0.0;
            self.status = format!("{}: {}", self.tr().st_freq_loaded, f.name(lang));
        }
    }

    /// Band-Schnellstart: setzt ein laufendes Programm zurueck und startet sauber.
    fn apply_band(&mut self, b: BrainwaveBand) {
        let (beat, carrier) = b.defaults();
        self.active_program = None;
        self.settings.beat_hz = beat;
        self.settings.carrier_hz = carrier;
        self.current_beat = beat;
        self.current_carrier = carrier;
        self.elapsed = 0.0;
        self.stage_index = 0;
        self.bell_env = 0.0;
        self.status = format!("{}: {}", self.tr().st_band_active, b.name());
    }

    /// Aufnahme starten oder beenden.
    fn toggle_recording(&mut self) {
        if let Some(rec) = self.recorder.take() {
            let t = self.tr();
            match rec.finish() {
                Ok(p) => {
                    self.rec_status = format!("{}: {}", t.export_saved, p.display());
                    self.status = self.rec_status.clone();
                }
                Err(e) => self.rec_status = format!("Fehler: {e}"),
            }
            return;
        }

        let sr = self.engine.sample_rate.max(8000.0) as u32;
        let t = self.tr();
        match Recorder::start(&self.rec_dir, "NeuroWave", self.rec_format, sr, 2) {
            Ok(r) => {
                self.rec_status.clear();
                self.recorder = Some(r);
                if !self.playing {
                    self.toggle_play();
                }
                self.status = format!("{}: {}", t.export_running, self.rec_format.code());
            }
            Err(e) => self.rec_status = format!("Fehler: {e}"),
        }
    }

    // ------------------------------------------------------------------
    // UI-Bausteine
    // ------------------------------------------------------------------

    fn header(&mut self, ui: &mut egui::Ui) {
        let lang = self.lang();
        let band = BrainwaveBand::from_beat(self.current_beat);
        let t = lang.ui();

        egui::Panel::top("header")
            .frame(
                egui::Frame::default()
                    .fill(theme::SURFACE)
                    .inner_margin(egui::Margin::symmetric(16, 10)),
            )
            .show(ui, |ui| {
                ui.horizontal(|ui| {
                    ui.label(RichText::new("\u{25C6}").color(theme::ACCENT).size(20.0));
                    ui.label(
                        RichText::new("NEUROWAVE STUDIO")
                            .strong()
                            .size(16.0)
                            .color(theme::TEXT_PRIMARY),
                    );
                    ui.label(RichText::new(t.edition).size(11.0).color(theme::TEXT_MUTED));
                    ui.add_space(10.0);

                    let (state, sc) = if self.playing {
                        (t.state_running, theme::VU_GREEN)
                    } else {
                        (t.state_ready, theme::TEXT_MUTED)
                    };
                    ui.label(RichText::new(state).color(sc).strong().size(11.0));

                    // Audio-Fehler sichtbar machen (is_ok)
                    if !self.engine.is_ok() {
                        ui.label(
                            RichText::new("\u{26A0}").color(theme::VU_AMBER).size(13.0),
                        )
                        .on_hover_text(
                            self.engine
                                .error
                                .as_deref()
                                .unwrap_or("Audio-Geraet nicht verfuegbar"),
                        );
                    }

                    ui.add_space(12.0);
                    for l in Lang::ALL {
                        let on = self.settings.lang == l;
                        if ui
                            .add(
                                egui::Button::new(
                                    RichText::new(l.code()).size(11.0).color(if on {
                                        theme::ACCENT
                                    } else {
                                        theme::TEXT_MUTED
                                    }),
                                )
                                .fill(if on { theme::CARD_ELEV } else { theme::SURFACE })
                                .min_size(egui::vec2(34.0, 22.0)),
                            )
                            .on_hover_text(l.name())
                            .clicked()
                            && !on
                        {
                            self.settings.lang = l;
                            self.relabel_status = true;
                            self.save_settings();
                        }
                    }

                    ui.with_layout(egui::Layout::right_to_left(egui::Align::Center), |ui| {
                        let remain = if self.settings.timer.infinite {
                            "\u{221E}".to_string()
                        } else {
                            let r = (self.session_total() - self.elapsed).max(0.0);
                            format!("{:02}:{:02}", (r / 60.0) as u32, (r % 60.0) as u32)
                        };
                        ui.label(
                            RichText::new(remain)
                                .monospace()
                                .color(band.accent())
                                .size(13.0),
                        );
                        ui.label(
                            RichText::new(format!("{:.2} Hz", self.current_beat))
                                .monospace()
                                .color(band.accent())
                                .size(13.0),
                        );
                        if let Some(id) = &self.active_program {
                            if let Some(p) = self.programs.iter().find(|p| &p.id == id) {
                                ui.label(
                                    RichText::new(p.name(lang))
                                        .color(theme::TEXT_SECONDARY)
                                        .size(12.0),
                                );
                            }
                        }
                    });
                });
            });
    }

    fn nav(&mut self, ui: &mut egui::Ui) {
        let lang = self.lang();
        let band = BrainwaveBand::from_beat(self.current_beat);
        let t = lang.ui();
        let entries = [
            (Tab::Studio, "\u{25CE}", t.nav_studio),
            (Tab::Mixer, "\u{2261}", t.nav_mixer),
            (Tab::Presets, "\u{2630}", t.nav_presets),
            (Tab::Editor, "\u{270E}", t.nav_editor),
            (Tab::Timer, "\u{25F7}", t.nav_timer),
        ];

        egui::Panel::left("nav")
            .exact_size(150.0)
            .resizable(false)
            .frame(
                egui::Frame::default()
                    .fill(theme::SURFACE)
                    .inner_margin(egui::Margin::same(10)),
            )
            .show(ui, |ui| {
                ui.add_space(4.0);
                for (tab, icon, label) in entries {
                    let selected = self.tab == tab;
                    let col = if selected { band.accent() } else { theme::TEXT_MUTED };
                    let text = format!("{icon}   {label}");
                    let r = ui.add_sized(
                        [130.0, 34.0],
                        egui::Button::new(RichText::new(text).color(col).size(13.0))
                            .fill(if selected { theme::CARD_ELEV } else { theme::SURFACE }),
                    );
                    if r.clicked() {
                        self.tab = tab;
                    }
                    ui.add_space(2.0);
                }

                ui.add_space(12.0);
                ui.separator();
                ui.add_space(6.0);
                ui.label(
                    RichText::new(format!("\u{25C6} {}", t.brand_lab))
                        .size(10.0)
                        .color(theme::ACCENT),
                );
                ui.label(
                    RichText::new(format!("{:<8}{:>7.2} Hz", t.label_beat, self.current_beat))
                        .monospace()
                        .size(10.0)
                        .color(theme::TEXT_SECONDARY),
                );
                ui.label(
                    RichText::new(format!(
                        "{:<8}{:>7.1} Hz",
                        t.label_carrier, self.current_carrier
                    ))
                    .monospace()
                    .size(10.0)
                    .color(theme::TEXT_SECONDARY),
                );
                ui.add_space(8.0);
                ui.label(RichText::new(&self.status).size(9.5).color(theme::TEXT_MUTED));
            });
    }

    fn transport(&mut self, ui: &mut egui::Ui) {
        let lang = self.lang();
        let band = BrainwaveBand::from_beat(self.current_beat);
        let t = lang.ui();

        ui.horizontal(|ui| {
            let label = if self.playing { t.btn_pause } else { t.btn_start };
            let btn =
                egui::Button::new(RichText::new(label).strong().size(14.0).color(Color32::BLACK))
                    .fill(band.accent())
                    .min_size(egui::vec2(120.0, 36.0));
            if ui.add(btn).clicked() {
                self.toggle_play();
            }
            if ui
                .add(
                    egui::Button::new(RichText::new(t.btn_stop).size(13.0))
                        .min_size(egui::vec2(96.0, 36.0)),
                )
                .clicked()
            {
                self.stop();
            }

            ui.add_space(14.0);
            ui.label(
                RichText::new(&self.active_stage_label)
                    .size(12.0)
                    .color(theme::TEXT_SECONDARY),
            );

            ui.add_space(18.0);
            ui.label(RichText::new(t.volume).size(12.0).color(theme::TEXT_SECONDARY));
            volume_slider(ui, &mut self.settings.mixer.master_volume, "");
            let mut muted = self.settings.mixer.tone_muted && self.settings.mixer.ambient_muted;
            if ui.checkbox(&mut muted, t.mute).changed() {
                self.settings.mixer.tone_muted = muted;
                self.settings.mixer.ambient_muted = muted;
            }

            let hint = if self.settings.mode.requires_headphones() {
                t.headphones_recommended
            } else {
                t.no_headphones
            };
            let hint_color = if self.settings.mode.requires_headphones() {
                theme::VU_AMBER
            } else {
                theme::VU_GREEN
            };
            ui.add_space(2.0);
            ui.label(
                RichText::new(hint)
                    .size(11.0)
                    .color(hint_color),
            );
        });
    }

    fn scope(&self, ui: &mut egui::Ui, scope: &ScopeData) {
        let lang = self.lang();
        let band = BrainwaveBand::from_beat(self.current_beat);
        let t = lang.ui();

        let desired = egui::vec2(ui.available_width().max(200.0), 190.0);
        let (rect, _resp) = ui.allocate_exact_size(desired, egui::Sense::hover());
        let painter = ui.painter_at(rect);

        painter.rect_filled(rect, egui::CornerRadius::same(8), theme::BASE);
        let grid = theme::BORDER.gamma_multiply(0.7);
        for i in 0..=8 {
            let x = rect.left() + rect.width() * (i as f32 / 8.0);
            painter.line_segment(
                [egui::pos2(x, rect.top()), egui::pos2(x, rect.bottom())],
                egui::Stroke::new(1.0, grid),
            );
        }
        for i in 0..=4 {
            let y = rect.top() + rect.height() * (i as f32 / 4.0);
            painter.line_segment(
                [egui::pos2(rect.left(), y), egui::pos2(rect.right(), y)],
                egui::Stroke::new(1.0, grid),
            );
        }
        let mid = rect.center().y;
        painter.line_segment(
            [egui::pos2(rect.left(), mid), egui::pos2(rect.right(), mid)],
            egui::Stroke::new(1.0, theme::BORDER),
        );

        let map = |v: f32| mid - v.clamp(-1.0, 1.0) * (rect.height() * 0.42);

        match self.settings.scope_mode {
            ScopeMode::Superposition => {
                let pts: Vec<egui::Pos2> = (0..SCOPE_LEN)
                    .map(|i| {
                        let idx = (scope.write_idx + i) % SCOPE_LEN;
                        let v = (scope.left[idx] + scope.right[idx]) * 0.5;
                        egui::pos2(
                            rect.left() + rect.width() * (i as f32 / (SCOPE_LEN - 1) as f32),
                            map(v),
                        )
                    })
                    .collect();
                painter.add(egui::Shape::line(pts, egui::Stroke::new(2.0, band.accent())));
            }
            ScopeMode::DualStereo => {
                for (arr, col) in [
                    (&scope.left, theme::TRACE_LEFT),
                    (&scope.right, theme::TRACE_RIGHT),
                ] {
                    let pts: Vec<egui::Pos2> = (0..SCOPE_LEN)
                        .map(|i| {
                            let idx = (scope.write_idx + i) % SCOPE_LEN;
                            egui::pos2(
                                rect.left()
                                    + rect.width() * (i as f32 / (SCOPE_LEN - 1) as f32),
                                map(arr[idx]),
                            )
                        })
                        .collect();
                    painter.add(egui::Shape::line(pts, egui::Stroke::new(1.7, col)));
                }
            }
            ScopeMode::Lissajous => {
                let pts: Vec<egui::Pos2> = (0..SCOPE_LEN)
                    .map(|i| {
                        let idx = (scope.write_idx + i) % SCOPE_LEN;
                        egui::pos2(
                            rect.center().x
                                + scope.left[idx].clamp(-1.0, 1.0) * rect.width() * 0.42,
                            map(scope.right[idx]),
                        )
                    })
                    .collect();
                painter.add(egui::Shape::line(pts, egui::Stroke::new(1.7, band.accent())));
            }
            ScopeMode::Envelope => {
                // Rund eine Sekunde: macht Beat-Schwebung und isochrone
                // Pulse sichtbar, die im 5-ms-Fenster unsichtbar bleiben.
                let base = rect.bottom() - 6.0;
                let pts: Vec<egui::Pos2> = (0..ENV_LEN)
                    .map(|i| {
                        let idx = (scope.env_idx + i) % ENV_LEN;
                        let v = scope.env[idx].clamp(0.0, 1.0);
                        egui::pos2(
                            rect.left()
                                + rect.width() * (i as f32 / (ENV_LEN - 1) as f32),
                            base - v * rect.height() * 0.86,
                        )
                    })
                    .collect();
                painter.add(egui::Shape::line(
                    pts,
                    egui::Stroke::new(2.0, band.accent()),
                ));
                painter.line_segment(
                    [egui::pos2(rect.left(), base), egui::pos2(rect.right(), base)],
                    egui::Stroke::new(1.0, theme::BORDER),
                );
            }
            ScopeMode::Spectrum => {
                let bw = rect.width() / SPECTRUM_BINS as f32;
                for b in 0..SPECTRUM_BINS {
                    let h = scope.spectrum[b].clamp(0.0, 1.0) * rect.height() * 0.9;
                    let x0 = rect.left() + b as f32 * bw + 2.0;
                    let x1 = x0 + bw - 4.0;
                    let y0 = rect.bottom() - 4.0;
                    let col = theme::ACCENT
                        .lerp_to_gamma(band.accent(), b as f32 / SPECTRUM_BINS as f32);
                    painter.rect_filled(
                        egui::Rect::from_min_max(egui::pos2(x0, y0 - h), egui::pos2(x1, y0)),
                        egui::CornerRadius::same(2),
                        col,
                    );
                }
            }
        }

        painter.text(
            rect.left_top() + egui::vec2(10.0, 8.0),
            egui::Align2::LEFT_TOP,
            self.settings.scope_mode.name(lang),
            egui::FontId::proportional(11.0),
            theme::TEXT_MUTED,
        );
        painter.text(
            rect.right_top() + egui::vec2(-10.0, 8.0),
            egui::Align2::RIGHT_TOP,
            format!("{}  |  {} {:.2}", band.name(), t.peak, scope.peak),
            egui::FontId::monospace(11.0),
            band.accent(),
        );
    }

    fn vu_meter(&self, ui: &mut egui::Ui, scope: &ScopeData) {
        let (rect, _) = ui.allocate_exact_size(
            egui::vec2(ui.available_width().max(120.0), 14.0),
            egui::Sense::hover(),
        );
        let painter = ui.painter_at(rect);
        painter.rect_filled(rect, egui::CornerRadius::same(3), theme::BASE);
        let lvl = scope.rms_tone.max(scope.rms_ambient).clamp(0.0, 1.0).sqrt();
        let col = if lvl > 0.85 {
            theme::VU_RED
        } else if lvl > 0.6 {
            theme::VU_AMBER
        } else {
            theme::VU_GREEN
        };
        let w = rect.width() * lvl;
        painter.rect_filled(
            egui::Rect::from_min_size(
                rect.min + egui::vec2(1.0, 1.0),
                egui::vec2((w - 2.0).max(0.0), rect.height() - 2.0),
            ),
            egui::CornerRadius::same(2),
            col,
        );
    }

    // ------------------------------------------------------------------
    // Screens
    // ------------------------------------------------------------------

    fn screen_studio(&mut self, ui: &mut egui::Ui, scope: &ScopeData) {
        let lang = self.lang();
        let band = BrainwaveBand::from_beat(self.current_beat);
        let t = lang.ui();

        theme::card(ui, theme::CARD, |ui| {
            ui.horizontal(|ui| {
                ui.label(RichText::new(t.active_band).size(10.0).color(theme::TEXT_MUTED));
                ui.add_space(6.0);
                ui.label(
                    RichText::new(band.name())
                        .strong()
                        .size(15.0)
                        .color(band.accent()),
                );
                ui.label(
                    RichText::new(band.range(lang))
                        .monospace()
                        .size(12.0)
                        .color(theme::TEXT_SECONDARY),
                );
            });
            ui.label(
                RichText::new(band.effect(lang))
                    .size(12.0)
                    .color(theme::TEXT_SECONDARY),
            );
            ui.add_space(4.0);
            ui.horizontal_wrapped(|ui| {
                for b in BrainwaveBand::ALL {
                    if ui
                        .add(
                            egui::Button::new(RichText::new(b.name()).size(11.0).color(b.accent()))
                                .fill(if b == band { theme::CARD_ELEV } else { theme::SURFACE }),
                        )
                        .clicked()
                    {
                        self.apply_band(b);
                    }
                }
            });
        });

        ui.add_space(8.0);

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new(t.generator).size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(4.0);

            // Aktives Programm-Banner mit direktem Ausstieg in den manuellen Modus
            let active_prog_info = self
                .active_program
                .as_ref()
                .and_then(|id| self.programs.iter().find(|p| &p.id == id))
                .map(|p| (p.name(lang).to_string(), p.mode, p.category.accent()));
            if let Some((prog_name, prog_default_mode, prog_accent)) = active_prog_info {
                ui.horizontal_wrapped(|ui| {
                    ui.label(
                        RichText::new(format!("{}: {}", t.active_program_label, prog_name))
                            .strong()
                            .size(11.5)
                            .color(prog_accent),
                    );
                    if self.settings.mode != prog_default_mode {
                        ui.label(
                            RichText::new(format!("({})", t.live_override))
                                .size(10.5)
                                .color(band.accent()),
                        );
                        if ui
                            .small_button(format!(
                                "{}: {}",
                                t.reset_mode_default,
                                prog_default_mode.short(lang)
                            ))
                            .clicked()
                        {
                            self.settings.mode = prog_default_mode;
                            self.manual_duty_override = false;
                            self.status = format!("{}: {}", t.st_method, prog_default_mode.name(lang));
                        }
                    }
                    if ui.small_button(t.exit_program).clicked() {
                        self.active_program = None;
                        self.manual_duty_override = false;
                        self.settings.beat_hz = self.current_beat;
                        self.settings.carrier_hz = self.current_carrier;
                    }
                });
                ui.add_space(4.0);
            }

            // Beat- und Traegerfrequenz jederzeit frei anpassbar (uebernimmt sofort live)
            let mut beat = if self.active_program.is_some() {
                self.current_beat
            } else {
                self.settings.beat_hz
            };
            if ui
                .add(
                    egui::Slider::new(&mut beat, 0.1..=100.0)
                        .logarithmic(true)
                        .text(t.beat_freq),
                )
                .changed()
            {
                self.settings.beat_hz = beat;
                self.current_beat = beat;
                self.active_program = None;
            }

            let mut carrier = if self.active_program.is_some() {
                self.current_carrier
            } else {
                self.settings.carrier_hz
            };
            if ui
                .add(
                    egui::Slider::new(&mut carrier, 40.0..=963.0)
                        .logarithmic(true)
                        .text(t.carrier_freq),
                )
                .changed()
            {
                self.settings.carrier_hz = carrier;
                self.current_carrier = carrier;
                self.active_program = None;
            }

            ui.add_space(6.0);

            // Methode: alle fuenf jederzeit frei live umschaltbar + "Modus behalten"-Schalter
            ui.horizontal_wrapped(|ui| {
                ui.label(RichText::new(t.method).size(12.0).color(theme::TEXT_SECONDARY));
                ui.add_space(10.0);
                ui.checkbox(&mut self.settings.lock_user_mode, t.keep_mode)
                    .on_hover_text(t.keep_mode_hint);
            });
            ui.horizontal_wrapped(|ui| {
                for m in EntrainmentMode::ALL {
                    let on = self.settings.mode == m;
                    let col = if on { Color32::BLACK } else { theme::TEXT_SECONDARY };
                    let fill = if on { band.accent() } else { theme::SURFACE };
                    let stroke = egui::Stroke::new(
                        1.0,
                        if on { band.accent() } else { theme::BORDER },
                    );
                    if ui
                        .add(
                            egui::Button::new(RichText::new(m.short(lang)).size(12.0).color(col))
                                .fill(fill)
                                .stroke(stroke),
                        )
                        .clicked()
                    {
                        self.settings.mode = m;
                        self.status = format!("{}: {}", t.st_method, m.name(lang));
                    }
                }
            });

            ui.add_space(6.0);

            // Trägerwelle: alle vier direkt anklickbar
            ui.label(RichText::new(t.waveform).size(12.0).color(theme::TEXT_SECONDARY));
            ui.horizontal_wrapped(|ui| {
                for w in CarrierWaveform::ALL {
                    let on = self.settings.waveform == w;
                    let col = if on { Color32::BLACK } else { theme::TEXT_SECONDARY };
                    let fill = if on { band.accent() } else { theme::SURFACE };
                    let stroke = egui::Stroke::new(
                        1.0,
                        if on { band.accent() } else { theme::BORDER },
                    );
                    if ui
                        .add(
                            egui::Button::new(RichText::new(w.name(lang)).size(12.0).color(col))
                                .fill(fill)
                                .stroke(stroke),
                        )
                        .clicked()
                    {
                        self.settings.waveform = w;
                        self.status = format!("{}: {}", t.waveform, w.name(lang));
                    }
                }
            });
            ui.label(
                RichText::new(self.settings.waveform.description(lang))
                    .size(11.0)
                    .color(theme::TEXT_MUTED),
            );
            ui.label(
                RichText::new(self.settings.mode.description(lang))
                    .size(11.0)
                    .color(theme::TEXT_MUTED),
            );

            if matches!(
                self.settings.mode,
                EntrainmentMode::Isochronic | EntrainmentMode::Hybrid
            ) {
                ui.add(
                    egui::Slider::new(&mut self.settings.softness, 0.0..=1.0).text(t.softness),
                );
                if ui
                    .add(egui::Slider::new(&mut self.settings.duty, 0.2..=0.8).text(t.duty_cycle))
                    .changed()
                {
                    self.manual_duty_override = true;
                }
            }

            ui.add_space(8.0);
            self.transport(ui);
        });

        ui.add_space(8.0);

        theme::card(ui, theme::CARD, |ui| {
            ui.horizontal(|ui| {
                ui.label(RichText::new(t.oscilloscope).size(10.0).color(theme::TEXT_MUTED));
                ui.with_layout(egui::Layout::right_to_left(egui::Align::Center), |ui| {
                    ui.label(
                        RichText::new(format!("{} {}", SCOPE_LEN, t.samples))
                            .monospace()
                            .size(10.0)
                            .color(theme::TEXT_MUTED),
                    );
                });
            });
            ui.add_space(2.0);
            ui.horizontal_wrapped(|ui| {
                for m in ScopeMode::ALL {
                    ui.selectable_value(&mut self.settings.scope_mode, m, m.name(lang));
                }
            });
            ui.add_space(4.0);
            self.scope(ui, scope);
            ui.add_space(6.0);
            self.vu_meter(ui, scope);
        });
    }

    fn screen_mixer(&mut self, ui: &mut egui::Ui, _scope: &ScopeData) {
        let lang = self.lang();
        let band = BrainwaveBand::from_beat(self.current_beat);
        let t = lang.ui();

        // Schnell-Umschalter fuer die Stimulations-Methode direkt im Mixer
        theme::card(ui, theme::CARD, |ui| {
            ui.horizontal_wrapped(|ui| {
                ui.label(RichText::new(t.method).size(10.5).strong().color(band.accent()));
                for m in EntrainmentMode::ALL {
                    let on = self.settings.mode == m;
                    let col = if on { Color32::BLACK } else { theme::TEXT_SECONDARY };
                    let fill = if on { band.accent() } else { theme::SURFACE };
                    if ui
                        .add(egui::Button::new(RichText::new(m.short(lang)).size(11.0).color(col)).fill(fill))
                        .clicked()
                    {
                        self.settings.mode = m;
                        self.status = format!("{}: {}", t.st_method, m.name(lang));
                    }
                }
                ui.checkbox(&mut self.settings.lock_user_mode, t.keep_mode)
                    .on_hover_text(t.keep_mode_hint);
            });
        });

        ui.add_space(8.0);

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new(t.mixing_console).size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(4.0);
            volume_slider(ui, &mut self.settings.mixer.tone_volume, t.tone_volume);
            volume_slider(ui, &mut self.settings.mixer.ambient_volume, t.ambient_volume);
            volume_slider(ui, &mut self.settings.mixer.master_volume, t.master_volume);
            ui.add(
                egui::Slider::new(&mut self.settings.mixer.crossfader, -1.0..=1.0).text(t.crossfader),
            );
            ui.add(egui::Slider::new(&mut self.settings.mixer.balance, -1.0..=1.0).text(t.balance));
            ui.add_space(4.0);
            ui.horizontal(|ui| {
                ui.checkbox(&mut self.settings.mixer.tone_muted, t.tone_muted);
                ui.checkbox(&mut self.settings.mixer.ambient_muted, t.ambient_muted);
            });
        });

        ui.add_space(8.0);

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new(t.ambient_world).size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(4.0);
            let mut picked: Option<AmbientScene> = None;
            ui.horizontal_wrapped(|ui| {
                for scene in AmbientScene::all() {
                    if ui
                        .add(
                            egui::Button::new(RichText::new(scene.label(lang)).size(11.0))
                                .fill(theme::SURFACE),
                        )
                        .clicked()
                    {
                        picked = Some(scene);
                    }
                }
            });
            if let Some(s) = picked {
                self.settings.ambient = s.layers();
                self.status = format!("{}: {}", t.st_ambient, s.label(lang));
            }

            ui.add_space(6.0);
            ui.separator();
            ui.label(
                RichText::new(t.single_layers)
                    .size(11.0)
                    .color(theme::TEXT_SECONDARY),
            );
            ui.columns(2, |cols| {
                let a = &mut self.settings.ambient;
                cols[0].add(egui::Slider::new(&mut a.ocean, 0.0..=1.0).text(t.layer_ocean));
                cols[0].add(egui::Slider::new(&mut a.rain, 0.0..=1.0).text(t.layer_rain));
                cols[0].add(egui::Slider::new(&mut a.wind, 0.0..=1.0).text(t.layer_wind));
                cols[0].add(egui::Slider::new(&mut a.fire, 0.0..=1.0).text(t.layer_fire));
                cols[0].add(egui::Slider::new(&mut a.pink, 0.0..=1.0).text(t.layer_pink));
                cols[0].add(egui::Slider::new(&mut a.brown, 0.0..=1.0).text(t.layer_brown));
                cols[0].add(egui::Slider::new(&mut a.pad, 0.0..=1.0).text(t.layer_pad));
                cols[0].add(egui::Slider::new(&mut a.harp, 0.0..=1.0).text(t.layer_harp));
                cols[0].add(egui::Slider::new(&mut a.bowls, 0.0..=1.0).text(t.layer_bowls));

                cols[1].add(egui::Slider::new(&mut a.drone, 0.0..=1.0).text(t.layer_drone));
                cols[1].add(egui::Slider::new(&mut a.space, 0.0..=1.0).text(t.layer_space));
                cols[1].add(egui::Slider::new(&mut a.monochord, 0.0..=1.0).text(t.layer_monochord));
                cols[1].add(egui::Slider::new(&mut a.organ, 0.0..=1.0).text(t.layer_organ));
                cols[1].add(egui::Slider::new(&mut a.gong, 0.0..=1.0).text(t.layer_gong));
                cols[1].add(egui::Slider::new(&mut a.choir, 0.0..=1.0).text(t.layer_choir));
                cols[1].add(egui::Slider::new(&mut a.crystal, 0.0..=1.0).text(t.layer_crystal));
                cols[1].add(egui::Slider::new(&mut a.cyberpunk, 0.0..=1.0).text(t.layer_cyberpunk));
            });

            // ---- Vol.-5-Sphären-Picker ----
            // 23 Dark Space Drones, lokalisiert (DE/EN) mit Grundfrequenz.
            // Der Wert in `sphere_v5` ist 1-basiert: 0 = aus, 1..=23 = ALL[i-1].
            ui.add_space(6.0);
            ui.separator();
            ui.label(
                RichText::new(t.sphere_title)
                    .size(11.0)
                    .color(theme::TEXT_SECONDARY),
            );
            let mut sphere_pick: Option<u8> = None;
            ui.horizontal_wrapped(|ui| {
                if ui
                    .add(
                        egui::Button::new(RichText::new(t.sphere_off).size(11.0))
                            .fill(theme::SURFACE),
                    )
                    .clicked()
                {
                    sphere_pick = Some(0);
                }
                for (i, d) in DarkSpaceDroneV5::ALL.iter().enumerate() {
                    let label = format!("{} · {:.1} Hz", d.label(lang == Lang::En), d.hz());
                    if ui
                        .add(egui::Button::new(RichText::new(label).size(11.0)).fill(theme::SURFACE))
                        .clicked()
                    {
                        sphere_pick = Some((i + 1) as u8);
                    }
                }
            });
            if let Some(v) = sphere_pick {
                self.settings.ambient.sphere_v5 = v;
                if v > 0 {
                    self.settings.ambient.sphere_v6 = 0;
                }
                self.status = if v == 0 {
                    format!("{}: {}", t.st_ambient, t.sphere_off)
                } else {
                    let d = DarkSpaceDroneV5::ALL[(v - 1) as usize];
                    format!("{}: {} · {:.1} Hz", t.st_ambient, d.label(lang == Lang::En), d.hz())
                };
            }
            ui.label(
                RichText::new(t.sphere_hint)
                    .size(10.0)
                    .color(theme::TEXT_MUTED),
            );

            // ---- Vol.-6- & Säule-VII-Klangsphären-Picker (Imperial Gold #F5C97B & Aurora Cyan #7CE8FF) ----
            ui.add_space(8.0);
            ui.separator();
            let gold = Color32::from_rgb(0xF5, 0xC9, 0x7B);
            let aurora = Color32::from_rgb(0x7C, 0xE8, 0xFF);
            ui.label(
                RichText::new(t.sphere_v6_title)
                    .size(11.0)
                    .strong()
                    .color(gold),
            );
            // Säulen-Schnellfilter (Alle + ★ VII + I..VI)
            let en = lang == Lang::En;
            let pillar_prefix = if en { "Pillar" } else { "Säule" };
            ui.horizontal_wrapped(|ui| {
                let pillars: [(u8, &str); 8] = [
                    (0, t.all),
                    (7, "\u{2605} VII"),
                    (1, "I"),
                    (2, "II"),
                    (3, "III"),
                    (4, "IV"),
                    (5, "V"),
                    (6, "VI"),
                ];
                for (pid, roman) in pillars {
                    let sel = self.sphere_v6_pillar == pid;
                    let accent = if pid == 7 { aurora } else { gold };
                    let text = if pid == 0 {
                        roman.to_string()
                    } else {
                        format!("{pillar_prefix} {roman}")
                    };
                    if ui
                        .add(
                            egui::Button::new(
                                RichText::new(text)
                                    .size(10.5)
                                    .color(if sel {
                                        accent
                                    } else if pid == 7 {
                                        aurora.gamma_multiply(0.85)
                                    } else {
                                        theme::TEXT_MUTED
                                    }),
                            )
                            .fill(if sel {
                                accent.gamma_multiply(0.20)
                            } else {
                                theme::SURFACE
                            }),
                        )
                        .clicked()
                    {
                        self.sphere_v6_pillar = pid;
                    }
                }
            });
            ui.add_space(4.0);
            let mut sphere_v6_pick: Option<u8> = None;
            let active_v6 = self.settings.ambient.sphere_v6;
            ui.horizontal_wrapped(|ui| {
                if ui
                    .add(
                        egui::Button::new(RichText::new(t.sphere_off).size(11.0))
                            .fill(if active_v6 == 0 { gold.gamma_multiply(0.22) } else { theme::SURFACE }),
                    )
                    .clicked()
                {
                    sphere_v6_pick = Some(0);
                }
                for (i, d) in DivineSphereV6::ALL.iter().enumerate() {
                    if self.sphere_v6_pillar != 0 && d.pillar() != self.sphere_v6_pillar {
                        continue;
                    }
                    let is_sel = active_v6 == (i + 1) as u8;
                    let is_p7 = d.pillar() == 7;
                    let accent = if is_p7 { aurora } else { gold };
                    let label = format!("{} · {:.1} Hz", d.label(en), d.hz());
                    let txt = RichText::new(label)
                        .size(11.0)
                        .color(if is_sel { accent } else { theme::TEXT_PRIMARY });
                    if ui
                        .add(
                            egui::Button::new(txt).fill(if is_sel {
                                if is_p7 {
                                    Color32::from_rgb(0x13, 0x26, 0x30)
                                } else {
                                    Color32::from_rgb(0x2B, 0x24, 0x16)
                                }
                            } else {
                                theme::SURFACE
                            }),
                        )
                        .clicked()
                    {
                        sphere_v6_pick = Some((i + 1) as u8);
                    }
                }
            });
            if let Some(v) = sphere_v6_pick {
                self.settings.ambient.sphere_v6 = v;
                if v > 0 {
                    self.settings.ambient.sphere_v5 = 0;
                }
                self.status = if v == 0 {
                    format!("{}: {}", t.st_ambient, t.sphere_off)
                } else {
                    let d = DivineSphereV6::ALL[(v - 1) as usize];
                    format!("{}: {} · {:.1} Hz", t.st_ambient, d.label(en), d.hz())
                };
            }
            let active_char = if self.settings.ambient.sphere_v6 > 0 {
                let idx = ((self.settings.ambient.sphere_v6 - 1) as usize).min(DivineSphereV6::COUNT - 1);
                DivineSphereV6::ALL[idx].character(en)
            } else {
                t.sphere_v6_hint
            };
            ui.label(
                RichText::new(active_char)
                    .size(10.0)
                    .color(if self.settings.ambient.sphere_v6 > 0 {
                        theme::TEXT_PRIMARY
                    } else {
                        theme::TEXT_MUTED
                    }),
            );
        });
    }

    fn screen_presets(&mut self, ui: &mut egui::Ui) {
        let lang = self.lang();
        let t = lang.ui();

        // Umschalter: Programme (64) oder Frequenzen (35).
        // Vorher zeigte dieser Bereich nur die Frequenzen - die Programme
        // waren ausschliesslich ueber den Editor erreichbar.
        theme::card(ui, theme::CARD, |ui| {
            ui.horizontal_wrapped(|ui| {
                if ui
                    .selectable_label(
                        self.preset_view == PresetView::Programs,
                        format!("{} ({})", t.view_programs, self.programs.len()),
                    )
                    .clicked()
                {
                    self.preset_view = PresetView::Programs;
                }
                if ui
                    .selectable_label(
                        self.preset_view == PresetView::Frequencies,
                        format!("{} ({})", t.view_frequencies, self.presets.len()),
                    )
                    .clicked()
                {
                    self.preset_view = PresetView::Frequencies;
                }
            });
        });

        ui.add_space(6.0);

        match self.preset_view {
            PresetView::Programs => self.draw_program_list(ui),
            PresetView::Frequencies => self.draw_frequency_list(ui),
        }
    }

    /// LunarSight-Frequenzbibliothek mit Gruppenfilter.
    fn draw_frequency_list(&mut self, ui: &mut egui::Ui) {
        let lang = self.lang();
        let t = lang.ui();
    let mut uniq: Vec<String> = Vec::new();
    for p in &self.presets {
        let g = p.group(lang).to_string();
        if !uniq.contains(&g) {
            uniq.push(g);
        }
    }
    if self.preset_group.is_empty() {
        self.preset_group = t.all.to_string();
    }

    theme::card(ui, theme::CARD, |ui| {
        ui.label(RichText::new(t.library_title).size(10.0).color(theme::TEXT_MUTED));
        ui.label(
            RichText::new(format!("{} {}", self.presets.len(), t.library_sub))
                .size(12.0)
                .color(theme::TEXT_SECONDARY),
        );
        ui.add_space(4.0);
        ui.horizontal_wrapped(|ui| {
            let all = t.all;
            if ui
                .selectable_label(self.preset_group == all, all)
                .clicked()
            {
                self.preset_group = all.to_string();
            }
            for g in &uniq {
                if ui.selectable_label(&self.preset_group == g, g).clicked() {
                    self.preset_group = g.clone();
                }
            }
        });
    });

    ui.add_space(6.0);

    let mut clicked: Option<String> = None;
    let filter = self.preset_group.clone();
    let all = t.all;
    egui::ScrollArea::vertical()
        .auto_shrink([false, false])
        .show(ui, |ui| {
            for p in &self.presets {
                if filter != all && p.group(lang) != filter {
                    continue;
                }
                let band = p.band();
                theme::accent_card(ui, band.accent(), |ui| {
                    ui.horizontal(|ui| {
                        let sel =
                            self.settings.active_preset.as_deref() == Some(p.name.as_str());
                        let title =
                            RichText::new(p.name(lang)).strong().size(13.0).color(if sel {
                                band.accent()
                            } else {
                                theme::TEXT_PRIMARY
                            });
                        if ui.button(title).clicked() {
                            clicked = Some(p.name.clone());
                        }
                        ui.with_layout(
                            egui::Layout::right_to_left(egui::Align::Center),
                            |ui| {
                                ui.label(
                                    RichText::new(format!(
                                        "{:.2} Hz | {:.1} Hz",
                                        p.beat_hz, p.carrier_hz
                                    ))
                                    .monospace()
                                    .size(11.0)
                                    .color(band.accent()),
                                );
                                ui.label(
                                    RichText::new(p.mode.short(lang))
                                        .size(10.0)
                                        .color(theme::TEXT_MUTED),
                                );
                            },
                        );
                    });
                    ui.label(
                        RichText::new(p.description(lang))
                            .size(11.0)
                            .color(theme::TEXT_SECONDARY),
                    );
                });
                ui.add_space(4.0);
            }
        });

    if let Some(name) = clicked {
        self.load_frequency_preset(&name);
    }
    }

    fn screen_editor(&mut self, ui: &mut egui::Ui) {
        let lang = self.lang();
        let en = lang == Lang::En;

        ui.horizontal(|ui| {
            let builder_lbl = if en { "✎ Program Builder" } else { "✎ Programm-Editor" };
            let lib_lbl = if en {
                format!("📚 All Programs ({})", self.programs.len())
            } else {
                format!("📚 Alle Programme ({})", self.programs.len())
            };
            if ui
                .selectable_label(self.editor.view == EditorView::Builder, RichText::new(builder_lbl).strong())
                .clicked()
            {
                self.editor.view = EditorView::Builder;
            }
            if ui
                .selectable_label(self.editor.view == EditorView::Library, RichText::new(lib_lbl).strong())
                .clicked()
            {
                self.editor.view = EditorView::Library;
            }
        });
        ui.add_space(6.0);

        match self.editor.view {
            EditorView::Builder => {
                let action = editor::draw_program_builder(ui, &mut self.editor, lang, self.playing);
                match action {
                    EditorAction::None => {}
                    EditorAction::TogglePreview => {
                        if self.editor.preview_active && self.playing {
                            self.playing = false;
                            self.editor.preview_active = false;
                            self.gamma_overlay = false;
                            self.status = self.tr().st_paused.to_string();
                        } else {
                            self.apply_editor_preview(true);
                        }
                    }
                    EditorAction::SyncLivePreview => {
                        self.apply_editor_preview(false);
                    }
                    EditorAction::Save { and_play, as_copy } => {
                        let preset = self.editor.draft.to_preset(as_copy, lang);
                        let saved_id = preset.id.clone();
                        let saved_name = preset.name.clone();
                        self.upsert_custom_program(preset);
                        self.editor.draft.editing_id = Some(saved_id.clone());
                        self.editor.preview_active = false;
                        self.status = if en {
                            format!("Program \"{saved_name}\" saved")
                        } else {
                            format!("Programm \"{saved_name}\" gespeichert")
                        };
                        if and_play {
                            self.load_program(&saved_id);
                            self.tab = Tab::Studio;
                        }
                    }
                    EditorAction::ImportPresets(list) => {
                        for p in list {
                            self.upsert_custom_program(p);
                        }
                    }
                }
            }
            EditorView::Library => {
                self.draw_program_list(ui);
            }
        }
    }

    /// Liste aller eingebauten und eigenen Programme mit Suchfeld, Kategorie-Filter & Bearbeiten-Button.
    fn draw_program_list(&mut self, ui: &mut egui::Ui) {
        let lang = self.lang();
        let en = lang == Lang::En;
        let t = lang.ui();

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new(t.program_studio_title).size(10.0).color(theme::TEXT_MUTED));
            ui.label(
                RichText::new(format!("{} {}", self.programs.len(), t.program_studio_sub))
                    .size(12.0)
                    .color(theme::TEXT_SECONDARY),
            );
            ui.add_space(4.0);
            ui.horizontal(|ui| {
                ui.add(
                    egui::TextEdit::singleline(&mut self.program_search)
                        .hint_text(t.search_programs)
                        .desired_width(340.0),
                );
                if !self.program_search.is_empty() && ui.small_button("×").clicked() {
                    self.program_search.clear();
                }
            });
            ui.add_space(4.0);
            ui.horizontal_wrapped(|ui| {
                if ui
                    .selectable_label(self.program_filter == 99, format!("{} ({})", t.all, self.programs.len()))
                    .clicked()
                {
                    self.program_filter = 99;
                }
                for (i, c) in ProgramCategory::ALL.iter().enumerate() {
                    let count = self.programs.iter().filter(|p| p.category == *c).count();
                    if ui
                        .selectable_label(self.program_filter == i, format!("{} ({})", c.short(lang), count))
                        .clicked()
                    {
                        self.program_filter = i;
                    }
                }
            });
        });

        ui.add_space(6.0);

        let query = self.program_search.trim().to_lowercase();
        let mut load: Option<String> = None;
        let mut do_toggle: Option<String> = None;
        let mut edit_id: Option<String> = None;
        let mut delete_id: Option<String> = None;
        egui::ScrollArea::vertical()
            .auto_shrink([false, false])
            .show(ui, |ui| {
                for p in &self.programs {
                    if self.program_filter != 99
                        && p.category != ProgramCategory::ALL[self.program_filter]
                    {
                        continue;
                    }
                    if !query.is_empty() {
                        let hay_match = p.name.to_lowercase().contains(&query)
                            || p.name_en.to_lowercase().contains(&query)
                            || p.description.to_lowercase().contains(&query)
                            || p.description_en.to_lowercase().contains(&query)
                            || p.category.short(lang).to_lowercase().contains(&query)
                            || p.frequency_summary(lang).to_lowercase().contains(&query);
                        if !hay_match {
                            continue;
                        }
                    }
                    let accent = p.category.accent();
                    let is_custom = self.custom_programs.iter().any(|c| c.id == p.id);
                    theme::accent_card(ui, accent, |ui| {
                        ui.horizontal(|ui| {
                            let is_active = self.active_program.as_deref() == Some(p.id.as_str());
                            let title = RichText::new(p.name(lang))
                                .strong()
                                .size(13.0)
                                .color(if is_active { accent } else { theme::TEXT_PRIMARY });
                            if ui.button(title).clicked() {
                                load = Some(p.id.clone());
                            }
                            // Direkter Play-Button neben jedem Preset: laedt und startet sofort
                            let already_playing_this = self.playing
                                && self.active_program.as_deref() == Some(p.id.as_str());
                            let play_label = if already_playing_this { "⏸ Pause" } else { "▶ Start" };
                            let play_btn = egui::Button::new(
                                RichText::new(play_label)
                                    .size(13.0)
                                    .color(if already_playing_this { Color32::ORANGE } else { accent }),
                            )
                            .min_size(egui::vec2(70.0, 32.0));
                            if ui.add(play_btn).clicked() {
                                if already_playing_this {
                                    do_toggle = Some(p.id.clone());
                                } else {
                                    load = Some(p.id.clone());
                                }
                            }
                            let edit_lbl = if en { "✎ Edit" } else { "✎ Bearbeiten" };
                            if ui.small_button(edit_lbl).clicked() {
                                edit_id = Some(p.id.clone());
                            }
                            if is_custom && ui.small_button("🗑").clicked() {
                                delete_id = Some(p.id.clone());
                            }
                            ui.with_layout(
                                egui::Layout::right_to_left(egui::Align::Center),
                                |ui| {
                                    ui.label(
                                        RichText::new(format!(
                                            "{} {} | {} | {}",
                                            p.total_minutes(),
                                            t.min_short,
                                            p.frequency_summary(lang),
                                            p.mode.short(lang)
                                        ))
                                        .monospace()
                                        .size(11.0)
                                        .color(accent),
                                    );
                                },
                            );
                        });
                        ui.label(
                            RichText::new(p.description(lang))
                                .size(11.0)
                                .color(theme::TEXT_SECONDARY),
                        );
                        ui.add_space(4.0);
                        egui::Grid::new(format!("grid_{}", p.id))
                            .num_columns(4)
                            .spacing([14.0, 3.0])
                            .show(ui, |ui| {
                                ui.label(
                                    RichText::new(t.col_phase).size(9.0).color(theme::TEXT_MUTED),
                                );
                                ui.label(
                                    RichText::new(t.col_duration)
                                        .size(9.0)
                                        .color(theme::TEXT_MUTED),
                                );
                                ui.label(
                                    RichText::new(t.col_frequency)
                                        .size(9.0)
                                        .color(theme::TEXT_MUTED),
                                );
                                ui.label(
                                    RichText::new(t.col_carrier).size(9.0).color(theme::TEXT_MUTED),
                                );
                                ui.end_row();
                                for st in &p.stages {
                                    ui.label(
                                        RichText::new(st.label(lang))
                                            .size(10.5)
                                            .color(theme::TEXT_SECONDARY),
                                    );
                                    ui.label(
                                        RichText::new(format!("{} {}", st.minutes, t.min_short))
                                            .monospace()
                                            .size(10.5)
                                            .color(theme::TEXT_SECONDARY),
                                    );
                                    ui.label(
                                        RichText::new(st.formatted(lang))
                                            .monospace()
                                            .size(10.5)
                                            .color(accent),
                                    );
                                    ui.label(
                                        RichText::new(format!("{:.1} Hz", st.carrier_hz))
                                            .monospace()
                                            .size(10.5)
                                            .color(theme::TEXT_SECONDARY),
                                    );
                                    ui.end_row();
                                }
                            });
                    });
                    ui.add_space(4.0);
                }
            });

        if let Some(_id) = do_toggle {
            self.toggle_play();
        }

        if let Some(id) = load {
            self.load_program(&id);
        }

        if let Some(id) = edit_id {
            if let Some(p) = self.programs.iter().find(|p| p.id == id).cloned() {
                let is_custom = self.is_custom_program(&id);
                self.editor.load_preset(&p, is_custom, lang);
                self.tab = Tab::Editor;
            }
        }

        if let Some(id) = delete_id {
            self.delete_custom_program(&id);
        }
    }
    fn screen_timer(&mut self, ui: &mut egui::Ui, _scope: &ScopeData) {
        let t = self.tr();

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new(t.session_control).size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(4.0);
            ui.add_enabled_ui(!self.settings.timer.infinite, |ui| {
                ui.add(
                    egui::Slider::new(&mut self.settings.timer.duration_minutes, 1..=120)
                        .text(t.duration_minutes),
                );
            });
            if ui.checkbox(&mut self.settings.timer.infinite, t.infinite).changed()
                && self.settings.timer.infinite
            {
                self.active_program = None;
            }
            ui.separator();
            ui.add(
                egui::Slider::new(&mut self.settings.timer.fade_in_seconds, 0..=30).text(t.fade_in),
            );
            ui.add(
                egui::Slider::new(&mut self.settings.timer.fade_out_seconds, 0..=60)
                    .text(t.fade_out),
            );
            ui.checkbox(&mut self.settings.timer.end_bell, t.end_bell);
            ui.add_space(4.0);
            ui.checkbox(&mut self.settings.timer.ramp_enabled, t.ramp);
            ui.add_enabled_ui(self.settings.timer.ramp_enabled, |ui| {
                ui.add(
                    egui::Slider::new(&mut self.settings.timer.ramp_target_hz, 0.5..=100.0)
                        .logarithmic(true)
                        .text(t.ramp_target),
                );
            });
        });

        ui.add_space(8.0);

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new(t.progress).size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(4.0);
            let total = self.session_total();
            let frac = if self.settings.timer.infinite {
                0.0
            } else {
                (self.elapsed / total).clamp(0.0, 1.0)
            };
            ui.add(egui::ProgressBar::new(frac).text(if self.settings.timer.infinite {
                "\u{221E}".to_string()
            } else {
                format!(
                    "{:02}:{:02} / {:02}:{:02}",
                    (self.elapsed / 60.0) as u32,
                    (self.elapsed % 60.0) as u32,
                    (total / 60.0) as u32,
                    (total % 60.0) as u32
                )
            }));
            ui.add_space(6.0);
            let stages = self
                .active_program
                .as_ref()
                .and_then(|id| self.programs.iter().find(|p| &p.id == id))
                .map(|p| p.stages.len())
                .unwrap_or(1);
            ui.horizontal(|ui| {
                ui.label(
                    RichText::new(format!("{}: {:.2}", t.fade_gain, self.fade_gain))
                        .monospace()
                        .size(11.0)
                        .color(theme::TEXT_SECONDARY),
                );
                ui.label(
                    RichText::new(format!("{} {} / {}", t.phase_of, self.stage_index + 1, stages))
                        .monospace()
                        .size(11.0)
                        .color(theme::TEXT_SECONDARY),
                );
            });
            ui.add_space(6.0);
            self.transport(ui);
        });

        ui.add_space(8.0);

        // ---------------- Aufnahme / Export ----------------
        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new(t.export_title).size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(6.0);

            let recording = self.recorder.is_some();

            ui.horizontal(|ui| {
                ui.label(RichText::new(t.export_format).size(12.0).color(theme::TEXT_SECONDARY));
                ui.add_enabled_ui(!recording, |ui| {
                    for f in Format::ALL {
                        if ui
                            .selectable_label(self.rec_format == f, f.code())
                            .clicked()
                        {
                            self.rec_format = f;
                        }
                    }
                });

                ui.add_space(16.0);
                let label = if recording { t.export_stop } else { t.export_start };
                let col = if recording { theme::VU_RED } else { theme::VU_GREEN };
                if ui
                    .add(
                        egui::Button::new(
                            RichText::new(label).strong().size(12.5).color(Color32::BLACK),
                        )
                        .fill(col)
                        .min_size(egui::vec2(190.0, 30.0)),
                    )
                    .clicked()
                {
                    self.toggle_recording();
                }
            });

            ui.add_space(6.0);
            ui.label(RichText::new(t.export_folder).size(11.0).color(theme::TEXT_SECONDARY));
            ui.horizontal(|ui| {
                let mut s = self.rec_dir.to_string_lossy().to_string();
                ui.add_enabled_ui(!recording, |ui| {
                    if ui
                        .add(egui::TextEdit::singleline(&mut s).desired_width(400.0))
                        .changed()
                    {
                        self.rec_dir = PathBuf::from(s);
                    }
                });
                if ui.button(t.export_open).clicked() {
                    let _ = std::fs::create_dir_all(&self.rec_dir);
                    let _ = std::process::Command::new("explorer")
                        .arg(self.rec_dir.as_os_str())
                        .spawn();
                }
            });

            ui.add_space(6.0);
            if recording {
                let dur = self
                    .recorder
                    .as_ref()
                    .map(|r| r.duration_secs())
                    .unwrap_or(0.0);
                let err = self.recorder.as_ref().and_then(|r| r.error());
                ui.label(
                    RichText::new(format!(
                        "\u{25CF} {}   {:02}:{:02}",
                        t.export_running,
                        (dur / 60.0) as u32,
                        (dur % 60.0) as u32
                    ))
                    .monospace()
                    .size(13.0)
                    .color(theme::VU_RED),
                );
                if let Some(e) = err {
                    ui.label(RichText::new(e).size(11.0).color(theme::VU_RED));
                }
            } else if !self.rec_status.is_empty() {
                ui.label(
                    RichText::new(&self.rec_status)
                        .size(11.0)
                        .color(theme::VU_GREEN),
                );
            } else {
                ui.label(
                    RichText::new(t.export_hint)
                        .size(10.5)
                        .color(theme::TEXT_MUTED),
                );
            }
        });

        ui.add_space(8.0);
    }

    /// Sicherheitshinweis als feste untere Leiste - kann nie abgeschnitten werden.
    fn safety_bar(&mut self, ui: &mut egui::Ui) {
        let t = self.tr();
        egui::Panel::bottom("safety_bar")
            .frame(
                egui::Frame::default()
                    .fill(theme::CARD)
                    .inner_margin(egui::Margin::symmetric(14, 7)),
            )
            .show(ui, |ui| {
                ui.horizontal_wrapped(|ui| {
                    ui.spacing_mut().item_spacing.x = 6.0;
                    ui.label(RichText::new("\u{26A0}").size(13.0).color(theme::VU_AMBER));
                    ui.label(
                        RichText::new(t.safety_title)
                            .size(10.0)
                            .strong()
                            .color(theme::VU_AMBER),
                    );
                    ui.label(
                        RichText::new(t.safety_text)
                            .size(11.0)
                            .color(theme::TEXT_SECONDARY),
                    );
                });
            });
    }
}

impl eframe::App for NeuroWaveApp {
    fn ui(&mut self, ui: &mut egui::Ui, _frame: &mut eframe::Frame) {
        self.frame_counter += 1;
        let ctx = ui.ctx().clone();
        self.tick(&ctx);

        let scope = self
            .engine
            .scope
            .lock()
            .map(|g| ScopeData {
                left: g.left,
                right: g.right,
                spectrum: g.spectrum,
                env: g.env,
                env_idx: g.env_idx,
                write_idx: g.write_idx,
                rms_tone: g.rms_tone,
                rms_ambient: g.rms_ambient,
                beat_envelope: g.beat_envelope,
                peak: g.peak,
            })
            .unwrap_or_default();

        self.header(ui);
        self.nav(ui);
        self.safety_bar(ui);

        egui::CentralPanel::default()
            .frame(
                egui::Frame::default()
                    .fill(theme::BASE)
                    .inner_margin(egui::Margin::same(14)),
            )
            .show(ui, |ui| {
                egui::ScrollArea::vertical()
                    .auto_shrink([false, false])
                    .show(ui, |ui| match self.tab {
                        Tab::Studio => self.screen_studio(ui, &scope),
                        Tab::Mixer => self.screen_mixer(ui, &scope),
                        Tab::Presets => self.screen_presets(ui),
                        Tab::Editor => self.screen_editor(ui),
                        Tab::Timer => self.screen_timer(ui, &scope),
                    });
            });

        if self.playing || self.bell_env > 0.0 {
            ctx.request_repaint_after(std::time::Duration::from_millis(33));
        } else if self.recorder.is_some() {
            ctx.request_repaint_after(std::time::Duration::from_millis(60));
        } else {
            ctx.request_repaint_after(std::time::Duration::from_millis(250));
        }
    }

    fn on_exit(&mut self, _gl: Option<&eframe::glow::Context>) {
        self.engine.shutdown();
        self.save_settings();
    }
}

fn config_dir() -> PathBuf {
    let base = std::env::var("APPDATA").unwrap_or_else(|_| ".".to_string());
    PathBuf::from(base).join("NeuroWave Studio")
}
