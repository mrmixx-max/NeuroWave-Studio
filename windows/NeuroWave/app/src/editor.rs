//! Interaktiver Mehrphasen-Programm-Editor (Programm-Studio) fuer NeuroWave Studio Windows.
//!
//! Bietet volle Paritaet zum Android-Programm-Studio:
//! - Voller Frequenzbereich 0,1 - 100 Hz (Epsilon bis Hyper-Gamma) & 40 - 963 Hz Traeger
//! - Interaktive logarithmische Frequenzkurve (Klick waehlt Phase direkt)
//! - Schnellstart-Vorlagen, Rueckgaengig-Verlauf, Phase duplizieren, Uebergaenge glaetten
//! - Live-Vorschau inkl. 40-Hz-Gamma-Overlay, Vol.-5-Dronen & Vol.-6-Goettlichen Sphaeren
//! - Speichern (persistent in custom_programs.json), Als Kopie speichern, JSON-Import/Export

use std::path::Path;
use std::time::{SystemTime, UNIX_EPOCH};

use egui::{Color32, RichText};

use crate::dark_space_drones_v5::DarkSpaceDroneV5;
use crate::i18n::Lang;
use crate::model::{
    AmbientScene, BrainwaveBand, BrainwavePreset, EntrainmentMode, FrequencyStage, ProgramCategory,
};
use crate::spheres_v6_data::DivineSphereV6;
use crate::theme;

#[derive(Clone, Copy, PartialEq, Eq)]
pub enum EditorView {
    Builder,
    Library,
}

#[derive(Clone, Copy, PartialEq, Eq)]
pub enum EditorTemplate {
    FocusArc,
    DeepSleep,
    AlphaTheta,
    GammaClarity,
    Blank,
}

impl EditorTemplate {
    pub const ALL: [EditorTemplate; 5] = [
        EditorTemplate::FocusArc,
        EditorTemplate::DeepSleep,
        EditorTemplate::AlphaTheta,
        EditorTemplate::GammaClarity,
        EditorTemplate::Blank,
    ];

    pub fn label(self, lang: Lang) -> &'static str {
        match (self, lang) {
            (EditorTemplate::FocusArc, Lang::De) => "Fokus-Bogen",
            (EditorTemplate::FocusArc, Lang::En) => "Focus Arc",
            (EditorTemplate::DeepSleep, Lang::De) => "Tiefschlaf",
            (EditorTemplate::DeepSleep, Lang::En) => "Deep Sleep",
            (EditorTemplate::AlphaTheta, Lang::De) => "Alpha-Theta",
            (EditorTemplate::AlphaTheta, Lang::En) => "Alpha-Theta",
            (EditorTemplate::GammaClarity, Lang::De) => "40 Hz Klarheit",
            (EditorTemplate::GammaClarity, Lang::En) => "40 Hz Clarity",
            (EditorTemplate::Blank, Lang::De) => "Leer (1 Phase)",
            (EditorTemplate::Blank, Lang::En) => "Blank (1 Stage)",
        }
    }

    pub fn create_draft(self, lang: Lang) -> EditorDraft {
        let en = lang == Lang::En;
        match self {
            EditorTemplate::FocusArc => EditorDraft {
                editing_id: None,
                name: if en { "Deep Focus Arc" } else { "Fokus-Bogen" }.to_string(),
                description: if en {
                    "Smooth ramp into SMR/low-beta focus with a calm alpha wind-down."
                } else {
                    "Sanfter Einstieg in den SMR-/Low-Beta-Fokus mit ruhigem Alpha-Ausklang."
                }
                .to_string(),
                category: ProgramCategory::Executive,
                mode: EntrainmentMode::Isochronic,
                ambient: AmbientScene::PinkNoise,
                sphere_v5: 0,
                sphere_v6: 0,
                stages: vec![
                    FrequencyStage::new(if en { "Warm-Up" } else { "Einstieg" }, 5, 10.5, 14.0, 256.0, 0.50),
                    FrequencyStage::new(if en { "SMR Laser Focus" } else { "SMR Laser-Fokus" }, 25, 14.0, 16.0, 288.0, 0.48),
                    FrequencyStage::new(if en { "Calm Wind-Down" } else { "Ruhiger Ausklang" }, 5, 16.0, 10.5, 256.0, 0.52),
                ],
                selected_stage: 0,
            },
            EditorTemplate::DeepSleep => EditorDraft {
                editing_id: None,
                name: if en { "Deep Sleep Descent" } else { "Tiefschlaf-Abstieg" }.to_string(),
                description: if en {
                    "Progressive glide from evening alpha into restorative delta sleep."
                } else {
                    "Sanfter Abstieg vom Abend-Alpha bis in den regenerativen Delta-Tiefschlaf."
                }
                .to_string(),
                category: ProgramCategory::Sleep,
                mode: EntrainmentMode::Binaural,
                ambient: AmbientScene::BrownNoise,
                sphere_v5: 0,
                sphere_v6: 0,
                stages: vec![
                    FrequencyStage::new(if en { "Evening Unwind" } else { "Abendruhe" }, 8, 10.0, 6.0, 174.0, 0.50),
                    FrequencyStage::new(if en { "Theta Drift" } else { "Theta-Gleiten" }, 12, 6.0, 2.5, 136.1, 0.50),
                    FrequencyStage::new(if en { "Deep Delta Hold" } else { "Tiefschlaf-Delta" }, 25, 2.5, 1.2, 128.0, 0.50),
                ],
                selected_stage: 0,
            },
            EditorTemplate::AlphaTheta => EditorDraft {
                editing_id: None,
                name: if en { "Alpha-Theta Meditation" } else { "Alpha-Theta-Meditation" }.to_string(),
                description: if en {
                    "Balanced Schumann & theta bridge for calm insight and emotional clarity."
                } else {
                    "Ausgewogene Schumann- und Theta-Bruecke fuer innere Ruhe und tiefe Klarheit."
                }
                .to_string(),
                category: ProgramCategory::Meditation,
                mode: EntrainmentMode::Binaural,
                ambient: AmbientScene::CelestialPad,
                sphere_v5: 0,
                sphere_v6: 0,
                stages: vec![
                    FrequencyStage::new(if en { "Arrival & Breath" } else { "Ankommen & Atem" }, 5, 12.0, 7.83, 256.0, 0.50),
                    FrequencyStage::new(if en { "Schumann Bridge" } else { "Schumann-Bruecke" }, 10, 7.83, 5.5, 216.0, 0.50),
                    FrequencyStage::new(if en { "Deep Stillness" } else { "Tiefe Stille" }, 10, 5.5, 5.5, 192.0, 0.50),
                    FrequencyStage::new(if en { "Gentle Return" } else { "Sanfte Rueckkehr" }, 5, 5.5, 10.5, 256.0, 0.50),
                ],
                selected_stage: 0,
            },
            EditorTemplate::GammaClarity => EditorDraft {
                editing_id: None,
                name: if en { "40 Hz Gamma Clarity" } else { "40-Hz-Gamma-Klarheit" }.to_string(),
                description: if en {
                    "Alpha centering rising into crisp 40 Hz gamma coherence on Solfeggio carriers."
                } else {
                    "Alpha-Zentrierung mit Aufstieg in klare 40-Hz-Gamma-Kohaerenz auf Solfeggio-Traegern."
                }
                .to_string(),
                category: ProgramCategory::Cognition,
                mode: EntrainmentMode::Hybrid,
                ambient: AmbientScene::Crystal,
                sphere_v5: 0,
                sphere_v6: 0,
                stages: vec![
                    FrequencyStage::new(if en { "Centering" } else { "Zentrierung" }, 4, 10.0, 18.0, 432.0, 0.50),
                    FrequencyStage::new(if en { "40 Hz Peak" } else { "40-Hz-Gipfel" }, 16, 40.0, 40.0, 528.0, 0.45).with_gamma(),
                    FrequencyStage::new(if en { "Integration" } else { "Integration" }, 5, 40.0, 12.0, 432.0, 0.50),
                ],
                selected_stage: 0,
            },
            EditorTemplate::Blank => EditorDraft {
                editing_id: None,
                name: if en { "New Program" } else { "Neues Programm" }.to_string(),
                description: String::new(),
                category: ProgramCategory::Meditation,
                mode: EntrainmentMode::Binaural,
                ambient: AmbientScene::None,
                sphere_v5: 0,
                sphere_v6: 0,
                stages: vec![FrequencyStage::new(
                    if en { "Stage 1" } else { "Phase 1" },
                    10,
                    10.0,
                    10.0,
                    256.0,
                    0.50,
                )],
                selected_stage: 0,
            },
        }
    }
}

#[derive(Clone, PartialEq)]
pub struct EditorDraft {
    pub editing_id: Option<String>,
    pub name: String,
    pub description: String,
    pub category: ProgramCategory,
    pub mode: EntrainmentMode,
    pub ambient: AmbientScene,
    pub sphere_v5: u8,
    pub sphere_v6: u8,
    pub stages: Vec<FrequencyStage>,
    pub selected_stage: usize,
}

impl Default for EditorDraft {
    fn default() -> Self {
        EditorTemplate::AlphaTheta.create_draft(Lang::De)
    }
}

impl EditorDraft {
    pub fn total_minutes(&self) -> u32 {
        self.stages.iter().map(|s| s.minutes.max(1)).sum::<u32>().max(1)
    }

    pub fn from_preset(preset: &BrainwavePreset, is_custom: bool, lang: Lang) -> Self {
        let base_name = preset.name(lang);
        let name = if is_custom {
            preset.name.clone()
        } else if lang == Lang::En {
            format!("{base_name} (Custom)")
        } else {
            format!("{base_name} (Eigene Version)")
        };
        let description = if is_custom {
            preset.description.clone()
        } else {
            preset.description(lang).to_string()
        };
        Self {
            editing_id: if is_custom { Some(preset.id.clone()) } else { None },
            name,
            description,
            category: preset.category,
            mode: preset.mode,
            ambient: preset.ambient,
            sphere_v5: preset.sphere_v5.min(DarkSpaceDroneV5::ALL.len() as u8),
            sphere_v6: preset.sphere_v6.min(DivineSphereV6::ALL.len() as u8),
            stages: if preset.stages.is_empty() {
                vec![FrequencyStage::new("Phase 1", 10, 10.0, 10.0, 256.0, 0.5)]
            } else {
                preset.stages.clone()
            },
            selected_stage: 0,
        }
    }

    pub fn to_preset(&self, force_new_id: bool, lang: Lang) -> BrainwavePreset {
        let total = self.total_minutes();
        let id = if force_new_id || self.editing_id.is_none() {
            let millis = SystemTime::now()
                .duration_since(UNIX_EPOCH)
                .map(|d| d.as_millis())
                .unwrap_or(0);
            format!("custom_prog_{millis}")
        } else {
            self.editing_id.clone().unwrap_or_else(|| "custom_prog_1".to_string())
        };
        let trimmed_name = self.name.trim();
        let name = if trimmed_name.is_empty() {
            if lang == Lang::En {
                format!("Custom Program ({total} min)")
            } else {
                format!("Eigenes Programm ({total} Min)")
            }
        } else {
            trimmed_name.to_string()
        };
        let trimmed_desc = self.description.trim();
        let desc = if trimmed_desc.is_empty() {
            if lang == Lang::En {
                format!("Custom {}-stage program ({total} min).", self.stages.len())
            } else {
                format!("Selbst erstelltes {}-Phasen-Programm ({total} Min).", self.stages.len())
            }
        } else {
            trimmed_desc.to_string()
        };
        let stages = self
            .stages
            .iter()
            .map(|st| {
                let mut c = st.clone();
                c.minutes = c.minutes.clamp(1, 120);
                c.start_hz = c.start_hz.clamp(0.1, 100.0);
                c.end_hz = c.end_hz.clamp(0.1, 100.0);
                c.carrier_hz = c.carrier_hz.clamp(40.0, 963.0);
                c.duty = c.duty.clamp(0.2, 0.8);
                if c.label_en.is_empty() {
                    c.label_en = c.label.clone();
                }
                c
            })
            .collect();
        BrainwavePreset {
            id,
            name: name.clone(),
            name_en: name,
            category: self.category,
            description: desc.clone(),
            description_en: desc,
            mode: self.mode,
            stages,
            ambient: self.ambient,
            sphere_v5: self.sphere_v5.min(DarkSpaceDroneV5::ALL.len() as u8),
            sphere_v6: self.sphere_v6.min(DivineSphereV6::ALL.len() as u8),
        }
    }
}

pub struct ProgramEditorState {
    pub view: EditorView,
    pub draft: EditorDraft,
    pub undo_stack: Vec<EditorDraft>,
    pub preview_active: bool,
    pub show_json_panel: bool,
    pub json_buffer: String,
    pub json_feedback: String,
}

impl Default for ProgramEditorState {
    fn default() -> Self {
        Self {
            view: EditorView::Builder,
            draft: EditorDraft::default(),
            undo_stack: Vec::new(),
            preview_active: false,
            show_json_panel: false,
            json_buffer: String::new(),
            json_feedback: String::new(),
        }
    }
}

impl ProgramEditorState {
    pub fn push_undo(&mut self) {
        if self.undo_stack.last() == Some(&self.draft) {
            return;
        }
        self.undo_stack.push(self.draft.clone());
        if self.undo_stack.len() > 25 {
            self.undo_stack.remove(0);
        }
    }

    pub fn undo(&mut self) -> bool {
        if let Some(prev) = self.undo_stack.pop() {
            self.draft = prev;
            true
        } else {
            false
        }
    }

    pub fn load_preset(&mut self, preset: &BrainwavePreset, is_custom: bool, lang: Lang) {
        self.undo_stack.clear();
        self.draft = EditorDraft::from_preset(preset, is_custom, lang);
        self.preview_active = false;
        self.view = EditorView::Builder;
    }
}

/// Speichert benutzerdefinierte Programme persistent als JSON.
pub fn save_custom_programs(path: &Path, custom_programs: &[BrainwavePreset]) {
    if let Some(dir) = path.parent() {
        let _ = std::fs::create_dir_all(dir);
    }
    if let Ok(json) = serde_json::to_string_pretty(custom_programs) {
        let _ = std::fs::write(path, json);
    }
}

/// Laedt gespeicherte benutzerdefinierte Programme aus JSON (fehlerresistent).
pub fn load_custom_programs(path: &Path) -> Vec<BrainwavePreset> {
    std::fs::read_to_string(path)
        .ok()
        .and_then(|s| serde_json::from_str::<Vec<BrainwavePreset>>(&s).ok())
        .unwrap_or_default()
}

pub enum EditorAction {
    None,
    TogglePreview,
    SyncLivePreview,
    Save { and_play: bool, as_copy: bool },
    ImportPresets(Vec<BrainwavePreset>),
}

const BEAT_QUICK: [(&str, f32); 8] = [
    ("ε 0.3", 0.3),
    ("Δ 2.5", 2.5),
    ("θ 6.0", 6.0),
    ("7.83", 7.83),
    ("α 10", 10.0),
    ("SMR 14", 14.0),
    ("β 18", 18.0),
    ("γ 40", 40.0),
];

const CARRIER_QUICK: [(&str, f32); 10] = [
    ("136.1", 136.1),
    ("174", 174.0),
    ("256", 256.0),
    ("396", 396.0),
    ("432", 432.0),
    ("528", 528.0),
    ("639", 639.0),
    ("741", 741.0),
    ("852", 852.0),
    ("963", 963.0),
];

const DURATION_QUICK: [u32; 5] = [5, 10, 15, 20, 30];

fn all_ambient_scenes() -> Vec<AmbientScene> {
    let mut out = Vec::with_capacity(18);
    out.push(AmbientScene::None);
    out.extend_from_slice(&AmbientScene::NATURE);
    out.extend_from_slice(&AmbientScene::MUSIC);
    out.extend_from_slice(&AmbientScene::DRONES);
    out
}

/// Zeichnet die interaktive logarithmische Frequenzkurve (0,1 - 100 Hz).
/// Klick auf ein Segment waehlt die entsprechende Phase aus.
pub fn draw_frequency_curve(
    ui: &mut egui::Ui,
    stages: &[FrequencyStage],
    selected_stage: &mut usize,
    lang: Lang,
) -> bool {
    let en = lang == Lang::En;
    let total_min = stages.iter().map(|s| s.minutes.max(1)).sum::<u32>().max(1) as f32;
    let mut changed = false;

    theme::card(ui, theme::BASE, |ui| {
        ui.horizontal(|ui| {
            let header = if en {
                format!("FREQUENCY CURVE · {} STAGES · {:.0} MIN", stages.len(), total_min)
            } else {
                format!("FREQUENZVERLAUF · {} PHASEN · {:.0} MIN", stages.len(), total_min)
            };
            ui.label(RichText::new(header).monospace().size(10.5).color(theme::TEXT_SECONDARY));
            ui.with_layout(egui::Layout::right_to_left(egui::Align::Center), |ui| {
                for (sym, band) in [
                    ("γ", BrainwaveBand::Gamma),
                    ("β", BrainwaveBand::Beta),
                    ("α", BrainwaveBand::Alpha),
                    ("θ", BrainwaveBand::Theta),
                    ("Δ", BrainwaveBand::Delta),
                    ("ε", BrainwaveBand::Epsilon),
                ] {
                    ui.label(RichText::new(sym).monospace().size(10.5).color(band.accent()));
                }
            });
        });

        let desired = egui::vec2(ui.available_width().max(240.0), 156.0);
        let (rect, resp) = ui.allocate_exact_size(desired, egui::Sense::click());
        let painter = ui.painter_at(rect);
        painter.rect_filled(rect, egui::CornerRadius::same(8), Color32::from_rgb(0x04, 0x08, 0x12));

        if resp.clicked() {
            if let Some(pos) = resp.interact_pointer_pos() {
                let norm_x = ((pos.x - rect.left()) / rect.width().max(1.0)).clamp(0.0, 1.0);
                let tap_min = norm_x * total_min;
                let mut cursor = 0.0f32;
                for (idx, st) in stages.iter().enumerate() {
                    let dur = st.minutes.max(1) as f32;
                    if tap_min <= cursor + dur || idx + 1 == stages.len() {
                        if *selected_stage != idx {
                            *selected_stage = idx;
                            changed = true;
                        }
                        break;
                    }
                    cursor += dur;
                }
            }
        }

        let top_pad = 10.0;
        let bot_pad = 12.0;
        let usable_h = (rect.height() - top_pad - bot_pad).max(1.0);
        let min_log = 0.1f32.ln();
        let max_log = 100.0f32.ln();
        let hz_to_y = |hz: f32| -> f32 {
            let clamped = hz.clamp(0.1, 100.0);
            let norm = ((clamped.ln() - min_log) / (max_log - min_log)).clamp(0.0, 1.0);
            rect.top() + top_pad + usable_h * (1.0 - norm)
        };

        // 1. Farbcodierte Gehirnwellen-Baender (Epsilon .. Gamma)
        let zones = [
            (0.1f32, 0.5f32, BrainwaveBand::Epsilon.accent()),
            (0.5, 4.0, BrainwaveBand::Delta.accent()),
            (4.0, 8.0, BrainwaveBand::Theta.accent()),
            (8.0, 13.0, BrainwaveBand::Alpha.accent()),
            (13.0, 30.0, BrainwaveBand::Beta.accent()),
            (30.0, 100.0, BrainwaveBand::Gamma.accent()),
        ];
        for (lo, hi, col) in zones {
            let y_top = hz_to_y(hi);
            let y_bot = hz_to_y(lo);
            let band_rect = egui::Rect::from_min_max(
                egui::pos2(rect.left(), y_top),
                egui::pos2(rect.right(), y_bot.max(y_top + 1.0)),
            );
            painter.rect_filled(band_rect, egui::CornerRadius::ZERO, col.gamma_multiply(0.08));
            painter.line_segment(
                [egui::pos2(rect.left(), y_top), egui::pos2(rect.right(), y_top)],
                egui::Stroke::new(0.8, col.gamma_multiply(0.22)),
            );
        }

        // 2. Phasen-Spalten & Selektions-Highlight
        let mut cursor = 0.0f32;
        for (idx, st) in stages.iter().enumerate() {
            let dur = st.minutes.max(1) as f32;
            let x0 = rect.left() + (cursor / total_min) * rect.width();
            let x1 = rect.left() + ((cursor + dur) / total_min) * rect.width();
            let band_col = BrainwaveBand::from_beat((st.start_hz + st.end_hz) * 0.5).accent();
            if idx == *selected_stage {
                let sel_rect = egui::Rect::from_min_max(
                    egui::pos2(x0, rect.top()),
                    egui::pos2(x1.max(x0 + 2.0), rect.bottom()),
                );
                painter.rect_filled(sel_rect, egui::CornerRadius::ZERO, band_col.gamma_multiply(0.16));
                painter.line_segment(
                    [egui::pos2(x0, rect.top() + 2.0), egui::pos2(x1, rect.top() + 2.0)],
                    egui::Stroke::new(3.0, band_col),
                );
            }
            if idx > 0 {
                painter.line_segment(
                    [egui::pos2(x0, rect.top()), egui::pos2(x0, rect.bottom())],
                    egui::Stroke::new(1.0, theme::BORDER),
                );
            }
            cursor += dur;
        }

        // 3. Frequenzverlauf + Knotenpunkte + 40-Hz-Gamma-Indikator
        cursor = 0.0;
        let mut prev_end: Option<egui::Pos2> = None;
        for (idx, st) in stages.iter().enumerate() {
            let dur = st.minutes.max(1) as f32;
            let x0 = rect.left() + (cursor / total_min) * rect.width();
            let x1 = rect.left() + ((cursor + dur) / total_min) * rect.width();
            let y0 = hz_to_y(st.start_hz);
            let y1 = hz_to_y(st.end_hz);
            let p0 = egui::pos2(x0, y0);
            let p1 = egui::pos2(x1, y1);
            let band_col = BrainwaveBand::from_beat((st.start_hz + st.end_hz) * 0.5).accent();
            let is_sel = idx == *selected_stage;

            if let Some(prev) = prev_end {
                painter.line_segment([prev, p0], egui::Stroke::new(1.2, Color32::from_white_alpha(95)));
            }
            painter.line_segment(
                [p0, p1],
                egui::Stroke::new(if is_sel { 8.0 } else { 5.5 }, band_col.gamma_multiply(0.28)),
            );
            painter.line_segment(
                [p0, p1],
                egui::Stroke::new(if is_sel { 3.0 } else { 2.4 }, band_col),
            );
            painter.line_segment(
                [p0, p1],
                egui::Stroke::new(1.0, Color32::from_white_alpha(165)),
            );

            if st.gamma_overlay {
                let yg = hz_to_y(40.0);
                painter.line_segment(
                    [egui::pos2(x0 + 2.0, yg), egui::pos2((x1 - 2.0).max(x0 + 2.0), yg)],
                    egui::Stroke::new(1.6, BrainwaveBand::Gamma.accent().gamma_multiply(0.75)),
                );
            }

            painter.circle_filled(p0, 4.0, theme::BASE);
            painter.circle_filled(p0, 2.6, band_col);
            if idx + 1 == stages.len() {
                painter.circle_filled(p1, 4.0, theme::BASE);
                painter.circle_filled(p1, 2.6, band_col);
            }
            prev_end = Some(p1);
            cursor += dur;
        }

        ui.horizontal(|ui| {
            ui.label(RichText::new("0 min").monospace().size(9.5).color(theme::TEXT_MUTED));
            ui.with_layout(egui::Layout::centered_and_justified(egui::Direction::LeftToRight), |ui| {
                let hint = if en {
                    "Click any stage on the curve to select it"
                } else {
                    "Klicke eine Phase in der Kurve an, um sie direkt zu bearbeiten"
                };
                ui.label(RichText::new(hint).size(9.5).color(theme::TEXT_SECONDARY));
            });
            ui.label(
                RichText::new(format!("{:.0} min", total_min))
                    .monospace()
                    .size(9.5)
                    .color(theme::TEXT_MUTED),
            );
        });
    });

    changed
}

/// Rendert den vollstaendigen Mehrphasen-Editor und gibt eine optionale Aktion an NeuroWaveApp zurueck.
pub fn draw_program_builder(
    ui: &mut egui::Ui,
    state: &mut ProgramEditorState,
    lang: Lang,
    is_playing: bool,
) -> EditorAction {
    let en = lang == Lang::En;
    let mut action = EditorAction::None;
    let mut live_param_changed = false;

    if state.draft.stages.is_empty() {
        state.draft.stages.push(FrequencyStage::new(
            if en { "Stage 1" } else { "Phase 1" },
            10,
            10.0,
            10.0,
            256.0,
            0.50,
        ));
    }
    if state.draft.selected_stage >= state.draft.stages.len() {
        state.draft.selected_stage = state.draft.stages.len() - 1;
    }

    let is_editing_existing = state.draft.editing_id.is_some();
    let is_preview_playing = state.preview_active && is_playing;

    // 1. Kopfzeile mit Status-Badge, Vorlagen & Aktionen
    theme::card(ui, theme::CARD, |ui| {
        ui.horizontal_wrapped(|ui| {
            let badge = if is_editing_existing {
                if en { "EDITING" } else { "BEARBEITUNG" }
            } else if en {
                "NEW DRAFT"
            } else {
                "NEUER ENTWURF"
            };
            let badge_col = if is_editing_existing {
                theme::TRACE_RIGHT
            } else {
                theme::ACCENT
            };
            ui.label(
                RichText::new(format!("PROGRAM STUDIO · {badge}"))
                    .monospace()
                    .size(10.5)
                    .strong()
                    .color(badge_col),
            );
            ui.separator();

            let undo_label = if en { "↩ Undo" } else { "↩ Rueckgaengig" };
            if ui
                .add_enabled(!state.undo_stack.is_empty(), egui::Button::new(undo_label))
                .clicked()
            {
                if state.undo() {
                    live_param_changed = true;
                }
            }

            let json_label = if en { "{ } JSON Import / Export" } else { "{ } JSON Import / Export" };
            if ui.selectable_label(state.show_json_panel, json_label).clicked() {
                state.show_json_panel = !state.show_json_panel;
                if state.show_json_panel {
                    let preset = state.draft.to_preset(false, lang);
                    state.json_buffer = serde_json::to_string_pretty(&preset).unwrap_or_default();
                    state.json_feedback.clear();
                }
            }

            let reset_label = if en { "↺ Reset" } else { "↺ Zuruecksetzen" };
            if ui.button(reset_label).clicked() {
                state.push_undo();
                state.draft = EditorTemplate::AlphaTheta.create_draft(lang);
                live_param_changed = true;
            }
        });

        ui.add_space(6.0);
        ui.horizontal_wrapped(|ui| {
            ui.label(
                RichText::new(if en { "Templates:" } else { "Vorlagen:" })
                    .size(11.0)
                    .color(theme::TEXT_MUTED),
            );
            for tpl in EditorTemplate::ALL {
                if ui.small_button(tpl.label(lang)).clicked() {
                    state.push_undo();
                    state.draft = tpl.create_draft(lang);
                    live_param_changed = true;
                }
            }
        });
    });

    // Optionales JSON-Import-/Export-Panel
    if state.show_json_panel {
        ui.add_space(6.0);
        theme::card(ui, theme::CARD_ELEV, |ui| {
            ui.horizontal(|ui| {
                ui.label(
                    RichText::new(if en { "JSON TRANSFER (COPY OR PASTE)" } else { "JSON-TRANSFER (KOPIEREN ODER EINFUEGEN)" })
                        .size(10.5)
                        .strong()
                        .color(theme::ACCENT),
                );
                if ui.small_button(if en { "Export current draft" } else { "Entwurf als JSON" }).clicked() {
                    let preset = state.draft.to_preset(false, lang);
                    state.json_buffer = serde_json::to_string_pretty(&preset).unwrap_or_default();
                    ui.ctx().copy_text(state.json_buffer.clone());
                    state.json_feedback = if en {
                        "JSON copied to clipboard.".to_string()
                    } else {
                        "JSON in die Zwischenablage kopiert.".to_string()
                    };
                }
                if ui.small_button(if en { "Import JSON" } else { "JSON importieren" }).clicked() {
                    let raw = state.json_buffer.trim();
                    let parsed: Result<Vec<BrainwavePreset>, _> = if raw.starts_with('[') {
                        serde_json::from_str(raw)
                    } else {
                        serde_json::from_str::<BrainwavePreset>(raw).map(|p| vec![p])
                    };
                    match parsed {
                        Ok(list) if !list.is_empty() => {
                            if list.len() == 1 {
                                state.load_preset(&list[0], true, lang);
                            }
                            state.json_feedback = if en {
                                format!("Imported {} program(s).", list.len())
                            } else {
                                format!("{} Programm(e) importiert.", list.len())
                            };
                            action = EditorAction::ImportPresets(list);
                        }
                        _ => {
                            state.json_feedback = if en {
                                "Invalid JSON format.".to_string()
                            } else {
                                "Ungueltiges JSON-Format.".to_string()
                            };
                        }
                    }
                }
            });
            ui.add(
                egui::TextEdit::multiline(&mut state.json_buffer)
                    .desired_rows(5)
                    .desired_width(f32::INFINITY)
                    .code_editor(),
            );
            if !state.json_feedback.is_empty() {
                ui.label(RichText::new(&state.json_feedback).size(11.0).color(theme::ACCENT));
            }
        });
    }

    ui.add_space(6.0);

    // 2. Interaktive Frequenzkurve
    if draw_frequency_curve(ui, &state.draft.stages, &mut state.draft.selected_stage, lang) {
        live_param_changed = true;
    }

    ui.add_space(8.0);

    // 3. Zweispaltiges Studio-Layout: Links Timeline + Metadaten, Rechts Phasen-Inspektor
    egui::ScrollArea::vertical()
        .auto_shrink([false, false])
        .show(ui, |ui| {
            ui.columns(2, |cols| {
                // === LINKE SPALTE: STUFEN-TIMELINE & PROGRAMM-DETAILS ===
                theme::card(&mut cols[0], theme::CARD, |ui| {
                    ui.horizontal_wrapped(|ui| {
                        let title = if en {
                            format!(
                                "STAGE TIMELINE ({} stages · {} min)",
                                state.draft.stages.len(),
                                state.draft.total_minutes()
                            )
                        } else {
                            format!(
                                "STUFEN-TIMELINE ({} Phasen · {} Min)",
                                state.draft.stages.len(),
                                state.draft.total_minutes()
                            )
                        };
                        ui.label(RichText::new(title).size(10.5).strong().color(theme::ACCENT));
                        if state.draft.stages.len() >= 2
                            && ui
                                .small_button(if en { "✦ Smooth transitions" } else { "✦ Uebergaenge glaetten" })
                                .clicked()
                        {
                            state.push_undo();
                            for i in 1..state.draft.stages.len() {
                                let prev_end = state.draft.stages[i - 1].end_hz;
                                state.draft.stages[i].start_hz = prev_end;
                            }
                            live_param_changed = true;
                        }
                        if ui
                            .small_button(if en { "+ Add stage" } else { "+ Phase" })
                            .clicked()
                        {
                            state.push_undo();
                            let prev = state.draft.stages.last().cloned();
                            let start_hz = prev.as_ref().map(|p| p.end_hz).unwrap_or(10.0);
                            let carrier = prev.as_ref().map(|p| p.carrier_hz).unwrap_or(256.0);
                            let duty = prev.as_ref().map(|p| p.duty).unwrap_or(0.50);
                            let idx = state.draft.stages.len() + 1;
                            let lbl = if en {
                                format!("Stage {idx}")
                            } else {
                                format!("Phase {idx}")
                            };
                            state.draft.stages.push(FrequencyStage::new(&lbl, 10, start_hz, start_hz, carrier, duty));
                            state.draft.selected_stage = state.draft.stages.len() - 1;
                            live_param_changed = true;
                        }
                    });

                    ui.add_space(6.0);

                    let mut select_idx: Option<usize> = None;
                    let mut dup_idx: Option<usize> = None;
                    let mut move_op: Option<(usize, isize)> = None;
                    let mut del_idx: Option<usize> = None;
                    let stage_count = state.draft.stages.len();

                    for (idx, st) in state.draft.stages.iter().enumerate() {
                        let is_sel = idx == state.draft.selected_stage;
                        let band = BrainwaveBand::from_beat((st.start_hz + st.end_hz) * 0.5);
                        let accent = band.accent();
                        theme::accent_card(ui, if is_sel { accent } else { theme::BORDER }, |ui| {
                            ui.horizontal(|ui| {
                                let label_txt = format!("{}. {}", idx + 1, st.label);
                                if ui
                                    .selectable_label(
                                        is_sel,
                                        RichText::new(label_txt)
                                            .strong()
                                            .color(if is_sel { accent } else { theme::TEXT_PRIMARY }),
                                    )
                                    .clicked()
                                {
                                    select_idx = Some(idx);
                                }
                                if st.gamma_overlay {
                                    ui.label(
                                        RichText::new("+40γ")
                                            .monospace()
                                            .size(10.0)
                                            .color(BrainwaveBand::Gamma.accent()),
                                    );
                                }
                                ui.with_layout(egui::Layout::right_to_left(egui::Align::Center), |ui| {
                                    if stage_count > 1 && ui.small_button("🗑").clicked() {
                                        del_idx = Some(idx);
                                    }
                                    if idx + 1 < stage_count && ui.small_button("↓").clicked() {
                                        move_op = Some((idx, 1));
                                    }
                                    if idx > 0 && ui.small_button("↑").clicked() {
                                        move_op = Some((idx, -1));
                                    }
                                    if ui.small_button("⧉").clicked() {
                                        dup_idx = Some(idx);
                                    }
                                });
                            });
                            ui.label(
                                RichText::new(format!(
                                    "{} min · {} · {:.1} Hz",
                                    st.minutes,
                                    st.formatted(lang),
                                    st.carrier_hz
                                ))
                                .monospace()
                                .size(10.5)
                                .color(theme::TEXT_SECONDARY),
                            );
                        });
                        ui.add_space(4.0);
                    }

                    if let Some(i) = select_idx {
                        state.draft.selected_stage = i;
                        live_param_changed = true;
                    }
                    if let Some(i) = dup_idx {
                        state.push_undo();
                        let mut copy = state.draft.stages[i].clone();
                        copy.label = format!("{}{}", copy.label, if en { " (Copy)" } else { " (Kopie)" });
                        copy.label_en = copy.label.clone();
                        state.draft.stages.insert(i + 1, copy);
                        state.draft.selected_stage = i + 1;
                        live_param_changed = true;
                    }
                    if let Some((i, delta)) = move_op {
                        let target = (i as isize + delta) as usize;
                        if target < state.draft.stages.len() {
                            state.push_undo();
                            state.draft.stages.swap(i, target);
                            state.draft.selected_stage = target;
                            live_param_changed = true;
                        }
                    }
                    if let Some(i) = del_idx {
                        if state.draft.stages.len() > 1 {
                            state.push_undo();
                            state.draft.stages.remove(i);
                            if state.draft.selected_stage >= state.draft.stages.len() {
                                state.draft.selected_stage = state.draft.stages.len() - 1;
                            }
                            live_param_changed = true;
                        }
                    }
                });

                cols[0].add_space(8.0);

                // PROGRAMM-DETAILS & KLANGWELT
                theme::card(&mut cols[0], theme::CARD, |ui| {
                    ui.label(
                        RichText::new(if en { "PROGRAM DETAILS & SOUNDSCAPE" } else { "PROGRAMM-DETAILS & KLANGWELT" })
                            .size(10.5)
                            .strong()
                            .color(theme::ACCENT),
                    );
                    ui.add_space(4.0);

                    ui.label(RichText::new(if en { "Program name" } else { "Programmname" }).size(11.0).color(theme::TEXT_SECONDARY));
                    ui.add(egui::TextEdit::singleline(&mut state.draft.name).desired_width(f32::INFINITY));

                    ui.add_space(4.0);
                    ui.label(RichText::new(if en { "Description" } else { "Kurzbeschreibung" }).size(11.0).color(theme::TEXT_SECONDARY));
                    ui.add(
                        egui::TextEdit::multiline(&mut state.draft.description)
                            .desired_rows(2)
                            .desired_width(f32::INFINITY),
                    );

                    ui.add_space(6.0);
                    egui::ComboBox::from_label(if en { "Category" } else { "Kategorie" })
                        .selected_text(state.draft.category.short(lang))
                        .show_ui(ui, |ui| {
                            for c in ProgramCategory::ALL {
                                ui.selectable_value(&mut state.draft.category, c, c.short(lang));
                            }
                        });

                    ui.add_space(4.0);
                    ui.label(RichText::new(if en { "Entrainment mode" } else { "Stimulations-Modus" }).size(11.0).color(theme::TEXT_SECONDARY));
                    ui.horizontal_wrapped(|ui| {
                        for m in EntrainmentMode::ALL {
                            if ui.selectable_label(state.draft.mode == m, m.short(lang)).clicked() {
                                state.push_undo();
                                state.draft.mode = m;
                                live_param_changed = true;
                            }
                        }
                    });

                    ui.add_space(6.0);
                    egui::ComboBox::from_label(if en { "Default Ambient" } else { "Standard-Ambient" })
                        .selected_text(state.draft.ambient.label(lang))
                        .show_ui(ui, |ui| {
                            for amb in all_ambient_scenes() {
                                if ui
                                    .selectable_label(
                                        state.draft.ambient == amb && state.draft.sphere_v5 == 0 && state.draft.sphere_v6 == 0,
                                        amb.label(lang),
                                    )
                                    .clicked()
                                {
                                    state.push_undo();
                                    state.draft.ambient = amb;
                                    state.draft.sphere_v5 = 0;
                                    state.draft.sphere_v6 = 0;
                                    live_param_changed = true;
                                }
                            }
                        });

                    // Vol. 6 Divine Sphere Picker (0..=40)
                    let v6_text = if state.draft.sphere_v6 == 0 {
                        if en { "None (default ambient)".to_string() } else { "Keine (Standard-Ambient)".to_string() }
                    } else {
                        let sp = DivineSphereV6::ALL[(state.draft.sphere_v6 - 1) as usize];
                        format!("#{} · {} ({:.0} Hz)", state.draft.sphere_v6, sp.label(en), sp.hz())
                    };
                    egui::ComboBox::from_label(if en { "Divine Sphere (Vol. 6)" } else { "Goettliche Sphaere (Vol. 6)" })
                        .selected_text(v6_text)
                        .show_ui(ui, |ui| {
                            if ui
                                .selectable_label(
                                    state.draft.sphere_v6 == 0,
                                    if en { "None" } else { "Keine" },
                                )
                                .clicked()
                            {
                                state.push_undo();
                                state.draft.sphere_v6 = 0;
                                live_param_changed = true;
                            }
                            for (i, sp) in DivineSphereV6::ALL.iter().enumerate() {
                                let id = (i + 1) as u8;
                                let txt = format!("#{id} · {} ({:.0} Hz)", sp.label(en), sp.hz());
                                if ui.selectable_label(state.draft.sphere_v6 == id, txt).clicked() {
                                    state.push_undo();
                                    state.draft.sphere_v6 = id;
                                    state.draft.sphere_v5 = 0;
                                    live_param_changed = true;
                                }
                            }
                        });

                    // Vol. 5 Dark Space Drone Picker (0..=23)
                    let v5_text = if state.draft.sphere_v5 == 0 {
                        if en { "None (default ambient)".to_string() } else { "Keine (Standard-Ambient)".to_string() }
                    } else {
                        let dr = DarkSpaceDroneV5::ALL[(state.draft.sphere_v5 - 1) as usize];
                        format!("#{} · {} ({:.1} Hz)", state.draft.sphere_v5, dr.label(en), dr.hz())
                    };
                    egui::ComboBox::from_label(if en { "Dark Space Drone (Vol. 5)" } else { "Dark Space Drone (Vol. 5)" })
                        .selected_text(v5_text)
                        .show_ui(ui, |ui| {
                            if ui
                                .selectable_label(
                                    state.draft.sphere_v5 == 0,
                                    if en { "None" } else { "Keine" },
                                )
                                .clicked()
                            {
                                state.push_undo();
                                state.draft.sphere_v5 = 0;
                                live_param_changed = true;
                            }
                            for (i, dr) in DarkSpaceDroneV5::ALL.iter().enumerate() {
                                let id = (i + 1) as u8;
                                let txt = format!("#{id} · {} ({:.1} Hz)", dr.label(en), dr.hz());
                                if ui.selectable_label(state.draft.sphere_v5 == id, txt).clicked() {
                                    state.push_undo();
                                    state.draft.sphere_v5 = id;
                                    state.draft.sphere_v6 = 0;
                                    live_param_changed = true;
                                }
                            }
                        });
                });

                // === RECHTE SPALTE: PHASEN-INSPEKTOR & SPEICHERN ===
                let sel_idx = state.draft.selected_stage;
                let st_band = BrainwaveBand::from_beat(
                    (state.draft.stages[sel_idx].start_hz + state.draft.stages[sel_idx].end_hz) * 0.5,
                );
                let accent = st_band.accent();

                theme::accent_card(&mut cols[1], accent, |ui| {
                    ui.horizontal(|ui| {
                        let heading = if en {
                            format!("EDIT STAGE {} · {}", sel_idx + 1, st_band.name())
                        } else {
                            format!("PHASE {} BEARBEITEN · {}", sel_idx + 1, st_band.name())
                        };
                        ui.label(RichText::new(heading).size(11.0).strong().color(accent));
                        ui.with_layout(egui::Layout::right_to_left(egui::Align::Center), |ui| {
                            let preview_txt = if is_preview_playing {
                                if en { "■ Stop preview" } else { "■ Vorschau stoppen" }
                            } else if en {
                                "▶ Live preview"
                            } else {
                                "▶ Live-Vorschau"
                            };
                            let btn_col = if is_preview_playing { theme::VU_RED } else { accent };
                            if ui
                                .add(egui::Button::new(RichText::new(preview_txt).strong().color(btn_col)))
                                .clicked()
                            {
                                action = EditorAction::TogglePreview;
                            }
                        });
                    });

                    ui.add_space(6.0);
                    let st = &mut state.draft.stages[sel_idx];

                    ui.label(RichText::new(if en { "Stage name" } else { "Phasen-Name" }).size(11.0).color(theme::TEXT_SECONDARY));
                    if ui.add(egui::TextEdit::singleline(&mut st.label).desired_width(f32::INFINITY)).changed() {
                        st.label_en = st.label.clone();
                    }

                    ui.add_space(6.0);
                    if ui
                        .add(
                            egui::Slider::new(&mut st.minutes, 1..=60)
                                .text(if en { "Duration (min)" } else { "Dauer (Min)" }),
                        )
                        .changed()
                    {
                        live_param_changed = true;
                    }
                    ui.horizontal_wrapped(|ui| {
                        for m in DURATION_QUICK {
                            if ui.selectable_label(st.minutes == m, format!("{m}m")).clicked() {
                                st.minutes = m;
                                live_param_changed = true;
                            }
                        }
                    });

                    ui.add_space(8.0);
                    if ui
                        .add(
                            egui::Slider::new(&mut st.start_hz, 0.1..=100.0)
                                .logarithmic(true)
                                .fixed_decimals(2)
                                .suffix(" Hz")
                                .text(if en { "Start frequency" } else { "Start-Frequenz" }),
                        )
                        .changed()
                    {
                        live_param_changed = true;
                    }
                    ui.horizontal_wrapped(|ui| {
                        for (lbl, hz) in BEAT_QUICK {
                            let near = (st.start_hz - hz).abs() < 0.12;
                            if ui.selectable_label(near, lbl).clicked() {
                                st.start_hz = hz;
                                live_param_changed = true;
                            }
                        }
                    });

                    ui.add_space(8.0);
                    ui.horizontal(|ui| {
                        if ui
                            .add(
                                egui::Slider::new(&mut st.end_hz, 0.1..=100.0)
                                    .logarithmic(true)
                                    .fixed_decimals(2)
                                    .suffix(" Hz")
                                    .text(if en { "Target frequency" } else { "Ziel-Frequenz (Rampe)" }),
                            )
                            .changed()
                        {
                            live_param_changed = true;
                        }
                        if ui
                            .small_button(if en { "= Start" } else { "= Start" })
                            .clicked()
                        {
                            st.end_hz = st.start_hz;
                            live_param_changed = true;
                        }
                    });
                    ui.horizontal_wrapped(|ui| {
                        for (lbl, hz) in BEAT_QUICK {
                            let near = (st.end_hz - hz).abs() < 0.12;
                            if ui.selectable_label(near, lbl).clicked() {
                                st.end_hz = hz;
                                live_param_changed = true;
                            }
                        }
                    });

                    ui.add_space(8.0);
                    if ui
                        .add(
                            egui::Slider::new(&mut st.carrier_hz, 40.0..=963.0)
                                .fixed_decimals(1)
                                .suffix(" Hz")
                                .text(if en { "Carrier frequency" } else { "Traegerfrequenz (Carrier)" }),
                        )
                        .changed()
                    {
                        live_param_changed = true;
                    }
                    ui.horizontal_wrapped(|ui| {
                        for (lbl, hz) in CARRIER_QUICK {
                            let near = (st.carrier_hz - hz).abs() < 0.5;
                            if ui.selectable_label(near, lbl).clicked() {
                                st.carrier_hz = hz;
                                live_param_changed = true;
                            }
                        }
                    });

                    ui.add_space(8.0);
                    let mut duty_pct = st.duty * 100.0;
                    if ui
                        .add(
                            egui::Slider::new(&mut duty_pct, 20.0..=80.0)
                                .fixed_decimals(0)
                                .suffix(" %")
                                .text(if en { "Isochronic duty cycle" } else { "Isochron Tastverhaeltnis" }),
                        )
                        .changed()
                    {
                        st.duty = (duty_pct / 100.0).clamp(0.2, 0.8);
                        live_param_changed = true;
                    }

                    ui.add_space(4.0);
                    let gamma_label = if en {
                        "Gentle 40 Hz gamma pulse overlay"
                    } else {
                        "Sanfte 40-Hz-Gamma-Impulse (Overlay)"
                    };
                    if ui.checkbox(&mut st.gamma_overlay, gamma_label).changed() {
                        live_param_changed = true;
                    }
                });

                cols[1].add_space(8.0);

                // SPEICHERN / ALS KOPIE / SPEICHERN & STARTEN
                theme::card(&mut cols[1], theme::CARD, |ui| {
                    ui.horizontal_wrapped(|ui| {
                        if ui
                            .add(
                                egui::Button::new(
                                    RichText::new(if en { "💾 Save" } else { "💾 Speichern" })
                                        .strong()
                                        .color(theme::TEXT_PRIMARY),
                                )
                                .min_size(egui::vec2(115.0, 38.0)),
                            )
                            .clicked()
                        {
                            action = EditorAction::Save {
                                and_play: false,
                                as_copy: false,
                            };
                        }

                        if is_editing_existing
                            && ui
                                .add(
                                    egui::Button::new(
                                        RichText::new(if en { "⧉ Save as copy" } else { "⧉ Als Kopie" })
                                            .color(theme::TRACE_RIGHT),
                                    )
                                    .min_size(egui::vec2(115.0, 38.0)),
                                )
                                .clicked()
                        {
                            action = EditorAction::Save {
                                and_play: false,
                                as_copy: true,
                            };
                        }

                        if ui
                            .add(
                                egui::Button::new(
                                    RichText::new(if en { "▶ Save & Start" } else { "▶ Speichern & Starten" })
                                        .strong()
                                        .color(theme::BASE),
                                )
                                .fill(theme::ACCENT)
                                .min_size(egui::vec2(160.0, 38.0)),
                            )
                            .clicked()
                        {
                            action = EditorAction::Save {
                                and_play: true,
                                as_copy: false,
                            };
                        }
                    });
                });
            });
        });

    if matches!(action, EditorAction::None) && live_param_changed && is_preview_playing {
        action = EditorAction::SyncLivePreview;
    }

    action
}
