//! NeuroWave Studio - Anwendungszustand und Benutzeroberflaeche.

use std::path::PathBuf;
use std::time::Instant;

use egui::{Color32, RichText};

use crate::audio::{AudioEngine, EngineParams, ScopeData, SCOPE_LEN, SPECTRUM_BINS};
use crate::model::*;
use crate::presets::lunar_presets;
use crate::programs::builtin_programs;
use crate::theme;

#[derive(Clone, Copy, PartialEq, Eq)]
pub enum Tab {
    Studio,
    Mixer,
    Presets,
    Editor,
    Timer,
}

impl Tab {
    const ALL: [(Tab, &'static str, &'static str); 5] = [
        (Tab::Studio, "\u{25CE}", "Studio"),
        (Tab::Mixer, "\u{2261}", "Mixer"),
        (Tab::Presets, "\u{2630}", "Presets"),
        (Tab::Editor, "\u{270E}", "Editor"),
        (Tab::Timer, "\u{25F7}", "Timer"),
    ];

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

    pub scope_frozen: bool,
    pub fade_gain: f32,
    pub bell_env: f32,
    pub bell_pending: bool,

    pub status: String,
    pub preset_group: String,
    pub program_filter: usize,

    last_tick: Instant,
    save_timer: f32,
    settings_path: PathBuf,
    frame_counter: u64,
}

impl NeuroWaveApp {
    pub fn new(cc: &eframe::CreationContext<'_>) -> Self {
        theme::apply(&cc.egui_ctx);

        let settings_path = config_dir().join("settings.json");
        let settings = std::fs::read_to_string(&settings_path)
            .ok()
            .and_then(|s| serde_json::from_str::<Settings>(&s).ok())
            .unwrap_or_default();

        let engine = AudioEngine::new();
        let status = match &engine.error {
            Some(e) => format!("Audio nicht verfuegbar: {e}"),
            None => format!("Audio bereit - {} @ {:.0} Hz", engine.device_name, engine.sample_rate),
        };

        let current_beat = settings.beat_hz;
        let current_carrier = settings.carrier_hz;
        let last_tab = settings.last_tab;

        Self {
            settings,
            engine,
            programs: builtin_programs(),
            presets: lunar_presets(),
            tab: Tab::from_index(last_tab),
            playing: false,
            elapsed: 0.0,
            stage_index: 0,
            active_program: None,
            active_stage_label: "Manuell".to_string(),
            current_beat,
            current_carrier,
            gamma_overlay: false,
            scope_frozen: false,
            fade_gain: 1.0,
            bell_env: 0.0,
            bell_pending: false,
            status,
            preset_group: "Alle".to_string(),
            program_filter: 99,
            last_tick: Instant::now(),
            save_timer: 0.0,
            settings_path,
            frame_counter: 0,
        }
    }

    // ------------------------------------------------------------------
    // Wiedergabe-Logik
    // ------------------------------------------------------------------

    fn total_program_seconds(&self) -> f32 {
        match self.active_program.as_ref().and_then(|id| self.programs.iter().find(|p| &p.id == id))
        {
            Some(p) => p.stages.iter().map(|s| s.minutes as f32 * 60.0).sum(),
            None => 0.0,
        }
    }

    fn tick(&mut self, ctx: &egui::Context) {
        let now = Instant::now();
        let dt = (now - self.last_tick).as_secs_f32().clamp(0.0, 0.25);
        self.last_tick = now;

        if self.playing {
            self.elapsed += dt;
        }

        // ---- Ziel-Frequenzen bestimmen ----
        let (mut target_beat, mut target_carrier, mut duty, mut stage_label, mut gamma) =
            (self.settings.beat_hz, self.settings.carrier_hz, self.settings.duty, "Manuell".to_string(), false);

        if let Some(p) = self
            .active_program
            .as_ref()
            .and_then(|id| self.programs.iter().find(|p| &p.id == id))
            .cloned()
        {
            let mode = p.mode;
            let stages = p.stages.clone();
            let mut acc = 0.0f32;
            let mut found = false;
            for (i, st) in stages.iter().enumerate() {
                let dur = st.minutes as f32 * 60.0;
                if self.elapsed < acc + dur || i == stages.len() - 1 {
                    let local = ((self.elapsed - acc) / dur.max(1.0)).clamp(0.0, 1.0);
                    target_beat = st.start_hz + (st.end_hz - st.start_hz) * local;
                    target_carrier = st.carrier_hz;
                    duty = st.duty;
                    gamma = st.gamma_overlay;
                    stage_label = format!("{} ({}/{})", st.label, i + 1, stages.len());
                    self.stage_index = i;
                    found = true;
                    break;
                }
                acc += dur;
            }
            if !found {
                self.stage_index = 0;
            }
            // Modus aus dem Programm uebernehmen
            self.settings.mode = mode;
            self.settings.duty = duty;
            self.gamma_overlay = gamma;
        }

        // Timer-Rampe (unabhaengig vom Programm)
        if self.settings.timer.ramp_enabled && self.active_program.is_none() {
            let total = self.settings.timer.duration_minutes.max(1) as f32 * 60.0;
            let local = (self.elapsed / total).clamp(0.0, 1.0);
            target_beat = self.settings.beat_hz
                + (self.settings.timer.ramp_target_hz - self.settings.beat_hz) * local;
        }

        // Weiche Annaeherung an Zielwerte (verhindert Sprünge)
        let k = (dt * 6.0).clamp(0.0, 1.0);
        self.current_beat += (target_beat - self.current_beat) * k;
        self.current_carrier += (target_carrier - self.current_carrier) * k;
        self.active_stage_label = stage_label;

        // ---- Fade-In / Fade-Out ----
        let fin = self.settings.timer.fade_in_seconds.max(1) as f32;
        let fout = self.settings.timer.fade_out_seconds.max(1) as f32;
        let mut gain = 1.0f32;
        if self.playing {
            if self.elapsed < fin {
                gain = (self.elapsed / fin).clamp(0.0, 1.0);
            }
            if !self.settings.timer.infinite {
                let total = self.settings.timer.duration_minutes.max(1) as f32 * 60.0;
                let remain = total - self.elapsed;
                if remain < fout {
                    gain = gain.min((remain / fout).clamp(0.0, 1.0));
                }
            }
        }
        self.fade_gain = gain;

        // ---- Session-Ende ----
        if self.playing && !self.settings.timer.infinite {
            let total = self.settings.timer.duration_minutes.max(1) as f32 * 60.0;
            if self.elapsed >= total {
                self.playing = false;
                self.elapsed = total;
                if self.settings.timer.end_bell {
                    self.bell_env = 1.0;
                    self.bell_pending = true;
                }
                self.status = "Session abgeschlossen".to_string();
                ctx.request_repaint();
            }
        }

        // Glocken-Huellkurve
        if self.bell_env > 0.0 {
            self.bell_env = (self.bell_env - dt * 1.1).max(0.0);
            ctx.request_repaint();
        }

        // ---- Parameter an die Engine ----
        let params = EngineParams {
            playing: self.playing,
            beat_hz: self.current_beat,
            carrier_hz: self.current_carrier,
            mode: self.settings.mode,
            waveform: self.settings.waveform,
            duty: self.settings.duty,
            gamma_overlay: self.gamma_overlay,
            ambient: self.settings.ambient,
            mixer: self.settings.mixer,
            gain: self.fade_gain,
            bell: self.bell_env,
        };
        self.engine.set_params(params);

        // ---- Autosave ----
        self.save_timer += dt;
        if self.save_timer > 5.0 {
            self.save_timer = 0.0;
            self.save_settings();
        }
    }

    fn save_settings(&mut self) {
        self.settings.last_tab = self.tab.index();
        self.settings.beat_hz = if self.active_program.is_none() {
            self.current_beat
        } else {
            self.settings.beat_hz
        };
        self.settings.carrier_hz = if self.active_program.is_none() {
            self.current_carrier
        } else {
            self.settings.carrier_hz
        };
        if let Some(dir) = self.settings_path.parent() {
            let _ = std::fs::create_dir_all(dir);
        }
        if let Ok(json) = serde_json::to_string_pretty(&self.settings) {
            let _ = std::fs::write(&self.settings_path, json);
        }
    }

    fn toggle_play(&mut self) {
        self.playing = !self.playing;
        if self.playing {
            if self.elapsed <= 0.001 {
                self.elapsed = 0.0;
            }
            self.status = "Wiedergabe laeuft".to_string();
        } else {
            self.status = "Pausiert".to_string();
        }
    }

    fn stop(&mut self) {
        self.playing = false;
        self.elapsed = 0.0;
        self.stage_index = 0;
        self.status = "Gestoppt".to_string();
    }

    fn load_program(&mut self, id: &str) {
        if let Some(p) = self.programs.iter().find(|p| p.id == id).cloned() {
            self.active_program = Some(p.id.clone());
            self.settings.mode = p.mode;
            self.settings.ambient = p.ambient.layers();
            self.settings.beat_hz = p.stages.first().map(|s| s.start_hz).unwrap_or(10.0);
            self.settings.carrier_hz = p.stages.first().map(|s| s.carrier_hz).unwrap_or(256.0);
            self.current_beat = self.settings.beat_hz;
            self.current_carrier = self.settings.carrier_hz;
            self.settings.timer.duration_minutes = p.total_minutes();
            self.elapsed = 0.0;
            self.stage_index = 0;
            self.status = format!("Programm geladen: {}", p.name);
        }
    }

    fn load_frequency_preset(&mut self, name: &str) {
        if let Some(f) = self.presets.iter().find(|p| p.name == name).cloned() {
            self.active_program = None;
            self.settings.beat_hz = f.beat_hz;
            self.settings.carrier_hz = f.carrier_hz;
            self.settings.mode = f.mode;
            self.current_beat = f.beat_hz;
            self.current_carrier = f.carrier_hz;
            self.settings.active_preset = Some(f.name.clone());
            self.elapsed = 0.0;
            self.status = format!("Frequenz geladen: {}", f.name);
        }
    }

    // ------------------------------------------------------------------
    // UI-Bausteine
    // ------------------------------------------------------------------

    fn header(&mut self, ui: &mut egui::Ui) {
        let band = BrainwaveBand::from_beat(self.current_beat);
        egui::Panel::top("header")
            .frame(
                egui::Frame::default()
                    .fill(theme::SURFACE)
                    .inner_margin(egui::Margin::symmetric(16, 10)),
            )
            .show(ui, |ui| {
                ui.horizontal(|ui| {
                    ui.label(RichText::new("\u{25C6}").color(theme::ACCENT).size(20.0));
                    ui.label(RichText::new("NEUROWAVE STUDIO").strong().size(16.0).color(theme::TEXT_PRIMARY));
                    ui.label(RichText::new("Windows Edition 1.0").size(11.0).color(theme::TEXT_MUTED));
                    ui.add_space(12.0);

                    let state = if self.playing { "LAEUFT" } else { "BEREIT" };
                    let sc = if self.playing { theme::VU_GREEN } else { theme::TEXT_MUTED };
                    ui.label(RichText::new(state).color(sc).strong().size(11.0));

                    ui.with_layout(egui::Layout::right_to_left(egui::Align::Center), |ui| {
                        let remain = if self.settings.timer.infinite {
                            "\u{221E}".to_string()
                        } else {
                            let total = self.settings.timer.duration_minutes.max(1) as f32 * 60.0;
                            let r = (total - self.elapsed).max(0.0);
                            format!("{:02}:{:02}", (r / 60.0) as u32, (r % 60.0) as u32)
                        };
                        ui.label(RichText::new(remain).monospace().color(band.accent()).size(13.0));
                        ui.label(RichText::new(format!("{:.2} Hz", self.current_beat)).monospace().color(band.accent()).size(13.0));
                        if let Some(id) = &self.active_program {
                            if let Some(p) = self.programs.iter().find(|p| &p.id == id) {
                                ui.label(RichText::new(&p.name).color(theme::TEXT_SECONDARY).size(12.0));
                            }
                        }
                    });
                });
            });
    }

    fn nav(&mut self, ui: &mut egui::Ui) {
        let band = BrainwaveBand::from_beat(self.current_beat);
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
                for (tab, icon, label) in Tab::ALL {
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
                    RichText::new("\u{25C6} Obsidian Acoustic Lab")
                        .size(10.0)
                        .color(theme::ACCENT),
                );
                ui.label(
                    RichText::new(format!("Beat    {:.2} Hz", self.current_beat))
                        .monospace()
                        .size(10.0)
                        .color(theme::TEXT_SECONDARY),
                );
                ui.label(
                    RichText::new(format!("Traeger {:.1} Hz", self.current_carrier))
                        .monospace()
                        .size(10.0)
                        .color(theme::TEXT_SECONDARY),
                );
                ui.add_space(8.0);
                ui.label(RichText::new(&self.status).size(9.5).color(theme::TEXT_MUTED));
            });
    }

    fn transport(&mut self, ui: &mut egui::Ui) {
        let band = BrainwaveBand::from_beat(self.current_beat);
        ui.horizontal(|ui| {
            let label = if self.playing { "\u{23F8}  Pause" } else { "\u{25B6}  Start" };
            let btn = egui::Button::new(RichText::new(label).strong().size(14.0).color(Color32::BLACK))
                .fill(band.accent())
                .min_size(egui::vec2(120.0, 36.0));
            if ui.add(btn).clicked() {
                self.toggle_play();
            }
            if ui
                .add(
                    egui::Button::new(RichText::new("\u{23F9}  Stopp").size(13.0))
                        .min_size(egui::vec2(96.0, 36.0)),
                )
                .clicked()
            {
                self.stop();
            }

            ui.add_space(14.0);
            ui.label(RichText::new(&self.active_stage_label).size(12.0).color(theme::TEXT_SECONDARY));

            // Direkt erreichbarer Lautstaerke-Regler
            ui.add_space(18.0);
            ui.label(RichText::new("Lautstaerke").size(12.0).color(theme::TEXT_SECONDARY));
            volume_slider(ui, &mut self.settings.mixer.master_volume, "");
            let mut muted =
                self.settings.mixer.tone_muted && self.settings.mixer.ambient_muted;
            if ui.checkbox(&mut muted, "Stumm").changed() {
                self.settings.mixer.tone_muted = muted;
                self.settings.mixer.ambient_muted = muted;
            }

            if self.settings.mode.requires_headphones() {
                ui.with_layout(egui::Layout::right_to_left(egui::Align::Center), |ui| {
                    ui.label(
                        RichText::new("\u{1F3A7} Stereo-Kopfhoerer empfohlen")
                            .size(11.0)
                            .color(theme::VU_AMBER),
                    );
                });
            }
        });
    }

    fn scope(&self, ui: &mut egui::Ui, scope: &ScopeData) {
        let band = BrainwaveBand::from_beat(self.current_beat);
        let desired = egui::vec2(ui.available_width().max(200.0), 190.0);
        let (rect, _resp) = ui.allocate_exact_size(desired, egui::Sense::hover());
        let painter = ui.painter_at(rect);

        painter.rect_filled(rect, egui::CornerRadius::same(8), theme::BASE);
        // Gitter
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
        // Mittellinie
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
                        egui::pos2(rect.left() + rect.width() * (i as f32 / (SCOPE_LEN - 1) as f32), map(v))
                    })
                    .collect();
                painter.add(egui::Shape::line(pts, egui::Stroke::new(2.0, band.accent())));
            }
            ScopeMode::DualStereo => {
                for (arr, col) in [(&scope.left, theme::TRACE_LEFT), (&scope.right, theme::TRACE_RIGHT)] {
                    let pts: Vec<egui::Pos2> = (0..SCOPE_LEN)
                        .map(|i| {
                            let idx = (scope.write_idx + i) % SCOPE_LEN;
                            egui::pos2(
                                rect.left() + rect.width() * (i as f32 / (SCOPE_LEN - 1) as f32),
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
                            rect.center().x + scope.left[idx].clamp(-1.0, 1.0) * rect.width() * 0.42,
                            map(scope.right[idx]),
                        )
                    })
                    .collect();
                painter.add(egui::Shape::line(pts, egui::Stroke::new(1.7, band.accent())));
            }
            ScopeMode::Spectrum => {
                let bw = rect.width() / SPECTRUM_BINS as f32;
                for b in 0..SPECTRUM_BINS {
                    let h = scope.spectrum[b].clamp(0.0, 1.0) * rect.height() * 0.9;
                    let x0 = rect.left() + b as f32 * bw + 2.0;
                    let x1 = x0 + bw - 4.0;
                    let y0 = rect.bottom() - 4.0;
                    let col = theme::ACCENT.lerp_to_gamma(band.accent(), b as f32 / SPECTRUM_BINS as f32);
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
            self.settings.scope_mode.name(),
            egui::FontId::proportional(11.0),
            theme::TEXT_MUTED,
        );
        painter.text(
            rect.right_top() + egui::vec2(-10.0, 8.0),
            egui::Align2::RIGHT_TOP,
            format!("{}  |  Peak {:.2}", band.name(), scope.peak),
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
            egui::Rect::from_min_size(rect.min + egui::vec2(1.0, 1.0), egui::vec2((w - 2.0).max(0.0), rect.height() - 2.0)),
            egui::CornerRadius::same(2),
            col,
        );
    }

    // ------------------------------------------------------------------
    // Screens
    // ------------------------------------------------------------------

    fn screen_studio(&mut self, ui: &mut egui::Ui, scope: &ScopeData) {
        let band = BrainwaveBand::from_beat(self.current_beat);

        theme::card(ui, theme::CARD, |ui| {
            ui.horizontal(|ui| {
                ui.label(RichText::new("AKTIVES BAND").size(10.0).color(theme::TEXT_MUTED));
                ui.add_space(6.0);
                ui.label(RichText::new(band.name()).strong().size(15.0).color(band.accent()));
                ui.label(RichText::new(band.range()).monospace().size(12.0).color(theme::TEXT_SECONDARY));
            });
            ui.label(RichText::new(band.effect()).size(12.0).color(theme::TEXT_SECONDARY));
            ui.add_space(4.0);
            ui.horizontal_wrapped(|ui| {
                for b in BrainwaveBand::ALL {
                    let (beat, carrier) = b.defaults();
                    if ui
                        .add(
                            egui::Button::new(RichText::new(b.name()).size(11.0).color(b.accent()))
                                .fill(if b == band { theme::CARD_ELEV } else { theme::SURFACE }),
                        )
                        .clicked()
                    {
                        self.active_program = None;
                        self.settings.beat_hz = beat;
                        self.settings.carrier_hz = carrier;
                        self.current_beat = beat;
                        self.current_carrier = carrier;
                        self.status = format!("Band {} aktiv", b.name());
                    }
                }
            });
        });

        ui.add_space(8.0);

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new("GENERATOR").size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(4.0);

            let mut beat = self.settings.beat_hz;
            let unbind = self.active_program.is_some();
            ui.add_enabled_ui(!unbind, |ui| {
                if ui
                    .add(
                        egui::Slider::new(&mut beat, 0.1..=100.0)
                            .logarithmic(true)
                            .text("Beat-Frequenz (Hz)"),
                    )
                    .changed()
                {
                    self.settings.beat_hz = beat;
                    self.current_beat = beat;
                    self.active_program = None;
                }
            });

            let mut carrier = self.settings.carrier_hz;
            ui.add_enabled_ui(!unbind, |ui| {
                if ui
                    .add(
                        egui::Slider::new(&mut carrier, 40.0..=963.0)
                            .logarithmic(true)
                            .text("Traegerfrequenz (Hz)"),
                    )
                    .changed()
                {
                    self.settings.carrier_hz = carrier;
                    self.current_carrier = carrier;
                }
            });

            ui.add_space(6.0);
            ui.horizontal(|ui| {
                ui.label(RichText::new("Methode").size(12.0).color(theme::TEXT_SECONDARY));

                // Schnellumschalter fuer die beiden Hauptverfahren (1 Klick)
                for m in [EntrainmentMode::Binaural, EntrainmentMode::Isochronic] {
                    let on = self.settings.mode == m;
                    let col = if on { band.accent() } else { theme::TEXT_SECONDARY };
                    if ui
                        .add(
                            egui::Button::new(RichText::new(m.short()).size(12.0).color(col))
                                .fill(if on { theme::CARD_ELEV } else { theme::SURFACE }),
                        )
                        .clicked()
                    {
                        self.settings.mode = m;
                        self.status = format!("Methode: {}", m.name());
                    }
                }

                // Vollstaendige Liste (Monaural, Bilateral, Kombiniert)
                egui::ComboBox::from_label("")
                    .selected_text(RichText::new(self.settings.mode.short()).size(12.0))
                    .show_ui(ui, |ui| {
                        for m in EntrainmentMode::ALL {
                            ui.selectable_value(&mut self.settings.mode, m, m.name());
                        }
                    });
                ui.add_space(10.0);
                ui.label(RichText::new("Welle").size(12.0).color(theme::TEXT_SECONDARY));
                egui::ComboBox::from_label("")
                    .selected_text(RichText::new(self.settings.waveform.name()).size(12.0))
                    .show_ui(ui, |ui| {
                        for w in CarrierWaveform::ALL {
                            ui.selectable_value(&mut self.settings.waveform, w, w.name());
                        }
                    });
            });
            ui.label(
                RichText::new(self.settings.mode.description())
                    .size(11.0)
                    .color(theme::TEXT_MUTED),
            );

            if matches!(self.settings.mode, EntrainmentMode::Isochronic | EntrainmentMode::Hybrid) {
                ui.add(
                    egui::Slider::new(&mut self.settings.duty, 0.2..=0.8)
                        .text("Duty-Cycle (Pulsbreite)"),
                );
            }

            ui.add_space(8.0);
            self.transport(ui);
        });

        ui.add_space(8.0);

        theme::card(ui, theme::CARD, |ui| {
            ui.horizontal(|ui| {
                ui.label(RichText::new("OSZILLOSKOP").size(10.0).color(theme::TEXT_MUTED));
                ui.with_layout(egui::Layout::right_to_left(egui::Align::Center), |ui| {
                    ui.label(
                        RichText::new(format!("{} Samples", SCOPE_LEN))
                            .monospace()
                            .size(10.0)
                            .color(theme::TEXT_MUTED),
                    );
                });
            });
            ui.add_space(2.0);
            ui.horizontal_wrapped(|ui| {
                for m in ScopeMode::ALL {
                    ui.selectable_value(&mut self.settings.scope_mode, m, m.name());
                }
            });
            ui.add_space(4.0);
            self.scope(ui, scope);
            ui.add_space(6.0);
            self.vu_meter(ui, scope);
        });
    }

    fn screen_mixer(&mut self, ui: &mut egui::Ui, _scope: &ScopeData) {
        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new("MISCHPULT").size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(4.0);
            volume_slider(ui, &mut self.settings.mixer.tone_volume, "Ton-Lautstaerke");
            volume_slider(ui, &mut self.settings.mixer.ambient_volume, "Ambient-Lautstaerke");
            volume_slider(ui, &mut self.settings.mixer.master_volume, "Master-Lautstaerke");
            ui.add(
                egui::Slider::new(&mut self.settings.mixer.crossfader, -1.0..=1.0)
                    .text("Crossfader (-1 Generator .. +1 Ambient)"),
            );
            ui.add(egui::Slider::new(&mut self.settings.mixer.balance, -1.0..=1.0).text("Stereo-Balance"));
            ui.add_space(4.0);
            ui.horizontal(|ui| {
                ui.checkbox(&mut self.settings.mixer.tone_muted, "Ton stumm");
                ui.checkbox(&mut self.settings.mixer.ambient_muted, "Ambient stumm");
            });
        });

        ui.add_space(8.0);

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new("AMBIENT-KLANGWELT").size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(4.0);
            ui.horizontal_wrapped(|ui| {
                for scene in AmbientScene::all() {
                    if ui
                        .add(
                            egui::Button::new(RichText::new(scene.label()).size(11.0))
                                .fill(theme::SURFACE),
                        )
                        .clicked()
                    {
                        self.settings.ambient = scene.layers();
                        self.status = format!("Ambient: {}", scene.label());
                    }
                }
            });
            ui.add_space(6.0);
            ui.separator();
            ui.label(RichText::new("Einzelne Layer").size(11.0).color(theme::TEXT_SECONDARY));
            ui.columns(2, |cols| {
                let a = &mut self.settings.ambient;
                cols[0].add(egui::Slider::new(&mut a.ocean, 0.0..=1.0).text("Ozean"));
                cols[0].add(egui::Slider::new(&mut a.rain, 0.0..=1.0).text("Regen"));
                cols[0].add(egui::Slider::new(&mut a.wind, 0.0..=1.0).text("Wind"));
                cols[0].add(egui::Slider::new(&mut a.fire, 0.0..=1.0).text("Feuer"));
                cols[0].add(egui::Slider::new(&mut a.pink, 0.0..=1.0).text("Rosa Rauschen"));
                cols[1].add(egui::Slider::new(&mut a.brown, 0.0..=1.0).text("Braunrauschen"));
                cols[1].add(egui::Slider::new(&mut a.pad, 0.0..=1.0).text("Sphaeren-Pad"));
                cols[1].add(egui::Slider::new(&mut a.harp, 0.0..=1.0).text("Aether-Harfe"));
                cols[1].add(egui::Slider::new(&mut a.bowls, 0.0..=1.0).text("Klangschalen"));
                cols[1].add(egui::Slider::new(&mut a.drone, 0.0..=1.0).text("Tiefen-Drone"));
            });
        });
    }

    fn screen_presets(&mut self, ui: &mut egui::Ui) {
        let mut groups: Vec<String> = self.presets.iter().map(|p| p.group.clone()).collect();
        groups.dedup();
        let mut uniq: Vec<String> = Vec::new();
        for g in groups {
            if !uniq.contains(&g) {
                uniq.push(g);
            }
        }

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new("LUNARSIGHT-FREQUENZBIBLIOTHEK").size(10.0).color(theme::TEXT_MUTED));
            ui.label(RichText::new(format!("{} kuratierte Frequenzen", self.presets.len())).size(12.0).color(theme::TEXT_SECONDARY));
            ui.add_space(4.0);
            ui.horizontal_wrapped(|ui| {
                if ui.selectable_label(self.preset_group == "Alle", "Alle").clicked() {
                    self.preset_group = "Alle".to_string();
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
        egui::ScrollArea::vertical()
            .auto_shrink([false, false])
            .show(ui, |ui| {
                for p in &self.presets {
                    if self.preset_group != "Alle" && p.group != self.preset_group {
                        continue;
                    }
                    let band = p.band();
                    theme::accent_card(ui, band.accent(), |ui| {
                        ui.horizontal(|ui| {
                            let sel = self.settings.active_preset.as_deref() == Some(p.name.as_str());
                            let title = RichText::new(&p.name).strong().size(13.0).color(if sel { band.accent() } else { theme::TEXT_PRIMARY });
                            if ui.button(title).clicked() {
                                clicked = Some(p.name.clone());
                            }
                            ui.with_layout(egui::Layout::right_to_left(egui::Align::Center), |ui| {
                                ui.label(RichText::new(format!("{:.2} Hz | {:.1} Hz", p.beat_hz, p.carrier_hz)).monospace().size(11.0).color(band.accent()));
                                ui.label(RichText::new(p.mode.short()).size(10.0).color(theme::TEXT_MUTED));
                            });
                        });
                        ui.label(RichText::new(&p.description).size(11.0).color(theme::TEXT_SECONDARY));
                    });
                    ui.add_space(4.0);
                }
            });

        if let Some(name) = clicked {
            self.load_frequency_preset(&name);
        }
    }

    fn screen_editor(&mut self, ui: &mut egui::Ui) {
        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new("PROGRAMM-STUDIO").size(10.0).color(theme::TEXT_MUTED));
            ui.label(
                RichText::new(format!(
                    "{} eingebaute Multi-Phasen-Programme - zur Wiedergabe anklicken",
                    self.programs.len()
                ))
                .size(12.0)
                .color(theme::TEXT_SECONDARY),
            );
            ui.add_space(4.0);
            ui.horizontal_wrapped(|ui| {
                if ui.selectable_label(self.program_filter == 99, "Alle").clicked() {
                    self.program_filter = 99;
                }
                for (i, c) in ProgramCategory::ALL.iter().enumerate() {
                    if ui.selectable_label(self.program_filter == i, c.short()).clicked() {
                        self.program_filter = i;
                    }
                }
            });
        });

        ui.add_space(6.0);

        let mut load: Option<String> = None;
        egui::ScrollArea::vertical()
            .auto_shrink([false, false])
            .show(ui, |ui| {
                for p in &self.programs {
                    if self.program_filter != 99
                        && p.category != ProgramCategory::ALL[self.program_filter]
                    {
                        continue;
                    }
                    let accent = p.category.accent();
                    theme::accent_card(ui, accent, |ui| {
                        ui.horizontal(|ui| {
                            let is_active = self.active_program.as_deref() == Some(p.id.as_str());
                            let title = RichText::new(&p.name)
                                .strong()
                                .size(13.0)
                                .color(if is_active { accent } else { theme::TEXT_PRIMARY });
                            if ui.button(title).clicked() {
                                load = Some(p.id.clone());
                            }
                            ui.with_layout(egui::Layout::right_to_left(egui::Align::Center), |ui| {
                                ui.label(
                                    RichText::new(format!(
                                        "{} Min | {} | {}",
                                        p.total_minutes(),
                                        p.frequency_summary(),
                                        p.mode.short()
                                    ))
                                    .monospace()
                                    .size(11.0)
                                    .color(accent),
                                );
                            });
                        });
                        ui.label(RichText::new(&p.description).size(11.0).color(theme::TEXT_SECONDARY));
                        ui.add_space(4.0);
                        egui::Grid::new(format!("grid_{}", p.id))
                            .num_columns(4)
                            .spacing([14.0, 3.0])
                            .show(ui, |ui| {
                                ui.label(RichText::new("PHASE").size(9.0).color(theme::TEXT_MUTED));
                                ui.label(RichText::new("DAUER").size(9.0).color(theme::TEXT_MUTED));
                                ui.label(RichText::new("FREQUENZ").size(9.0).color(theme::TEXT_MUTED));
                                ui.label(RichText::new("TRAEGER").size(9.0).color(theme::TEXT_MUTED));
                                ui.end_row();
                                for st in &p.stages {
                                    ui.label(RichText::new(&st.label).size(10.5).color(theme::TEXT_SECONDARY));
                                    ui.label(RichText::new(format!("{} min", st.minutes)).monospace().size(10.5).color(theme::TEXT_SECONDARY));
                                    ui.label(RichText::new(st.formatted()).monospace().size(10.5).color(accent));
                                    ui.label(RichText::new(format!("{:.1} Hz", st.carrier_hz)).monospace().size(10.5).color(theme::TEXT_SECONDARY));
                                    ui.end_row();
                                }
                            });
                    });
                    ui.add_space(4.0);
                }
            });

        if let Some(id) = load {
            self.load_program(&id);
        }
    }

    fn screen_timer(&mut self, ui: &mut egui::Ui, _scope: &ScopeData) {
        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new("SESSION-STEUERUNG").size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(4.0);
            ui.add_enabled_ui(!self.settings.timer.infinite, |ui| {
                ui.add(
                    egui::Slider::new(&mut self.settings.timer.duration_minutes, 1..=120)
                        .text("Sitzungsdauer (Minuten)"),
                );
            });
            ui.checkbox(&mut self.settings.timer.infinite, "Unendlich (bis manueller Stopp)");
            ui.separator();
            ui.add(egui::Slider::new(&mut self.settings.timer.fade_in_seconds, 0..=30).text("Einblenden (s)"));
            ui.add(egui::Slider::new(&mut self.settings.timer.fade_out_seconds, 0..=60).text("Ausblenden (s)"));
            ui.checkbox(&mut self.settings.timer.end_bell, "End-Glocke");
            ui.add_space(4.0);
            ui.checkbox(&mut self.settings.timer.ramp_enabled, "Frequenz-Rampe (nur im manuellen Modus)");
            ui.add_enabled_ui(self.settings.timer.ramp_enabled, |ui| {
                ui.add(
                    egui::Slider::new(&mut self.settings.timer.ramp_target_hz, 0.5..=100.0)
                        .logarithmic(true)
                        .text("Ziel-Beat-Frequenz (Hz)"),
                );
            });
        });

        ui.add_space(8.0);

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new("FORTSCHRITT").size(10.0).color(theme::TEXT_MUTED));
            ui.add_space(4.0);
            let total = self.settings.timer.duration_minutes.max(1) as f32 * 60.0;
            let frac = if self.settings.timer.infinite {
                0.0
            } else {
                (self.elapsed / total).clamp(0.0, 1.0)
            };
            ui.add(egui::ProgressBar::new(frac).text(if self.settings.timer.infinite {
                "Unendlich".to_string()
            } else {
                format!("{:02}:{:02} / {:02}:{:02}", (self.elapsed / 60.0) as u32, (self.elapsed % 60.0) as u32, (total / 60.0) as u32, (total % 60.0) as u32)
            }));
            ui.add_space(6.0);
            ui.horizontal(|ui| {
                ui.label(RichText::new(format!("Fade-Gain: {:.2}", self.fade_gain)).monospace().size(11.0).color(theme::TEXT_SECONDARY));
                ui.label(RichText::new(format!("Phase {} von {}", self.stage_index + 1, self.programs.iter().find(|p| Some(&p.id) == self.active_program.as_ref()).map(|p| p.stages.len()).unwrap_or(1))).monospace().size(11.0).color(theme::TEXT_SECONDARY));
            });
            ui.add_space(6.0);
            self.transport(ui);
        });

        ui.add_space(8.0);

        theme::card(ui, theme::CARD, |ui| {
            ui.label(RichText::new("SICHERHEITSHINWEIS").size(10.0).color(theme::VU_AMBER));
            ui.label(
                RichText::new(
                    "Nicht bei Epilepsie, Herzschrittmachern, in der Schwangerschaft oder bei akuten \
                     psychiatrischen Erkrankungen anwenden. Delta-, Theta- und Epsilon-Programme niemals \
                     im Strassenverkehr oder beim Bedienen von Maschinen hoeren. Leise hoeren - 60 % genuegen.",
                )
                .size(11.0)
                .color(theme::TEXT_SECONDARY),
            );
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
                write_idx: g.write_idx,
                rms_tone: g.rms_tone,
                rms_ambient: g.rms_ambient,
                beat_envelope: g.beat_envelope,
                peak: g.peak,
            })
            .unwrap_or_default();

        self.header(ui);
        self.nav(ui);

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

        // Regelmaessiges Neuzeichnen: haelt Oszilloskop fluessig und den Autosave
        // zuverlaessig (egui ist sonst rein ereignisgesteuert).
        if self.playing || self.bell_env > 0.0 {
            ctx.request_repaint_after(std::time::Duration::from_millis(33));
        } else {
            ctx.request_repaint_after(std::time::Duration::from_millis(250));
        }
    }

    fn on_exit(&mut self, _gl: Option<&eframe::glow::Context>) {
        self.save_settings();
    }
}

fn config_dir() -> PathBuf {
    let base = std::env::var("APPDATA").unwrap_or_else(|_| ".".to_string());
    PathBuf::from(base).join("NeuroWave Studio")
}
