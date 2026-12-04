//! Farbpalette & egui-Styling ("Deep Obsidian Acoustic Lab").

use egui::Color32;

pub const BASE: Color32 = Color32::from_rgb(0x06, 0x09, 0x12);
pub const SURFACE: Color32 = Color32::from_rgb(0x0C, 0x12, 0x20);
pub const CARD: Color32 = Color32::from_rgb(0x12, 0x1A, 0x2D);
pub const CARD_ELEV: Color32 = Color32::from_rgb(0x18, 0x23, 0x3B);
pub const BORDER: Color32 = Color32::from_rgb(0x24, 0x32, 0x4D);

pub const TEXT_PRIMARY: Color32 = Color32::from_rgb(0xF1, 0xF5, 0xFD);
pub const TEXT_SECONDARY: Color32 = Color32::from_rgb(0x9E, 0xB0, 0xCC);
pub const TEXT_MUTED: Color32 = Color32::from_rgb(0x63, 0x76, 0x96);

/// Slider-Schienen (deutlich abgesetzt von der Kartenfarbe)
pub const RAIL: Color32 = Color32::from_rgb(0x1E, 0x2A, 0x44);
pub const RAIL_HOVER: Color32 = Color32::from_rgb(0x27, 0x37, 0x58);

pub const ACCENT: Color32 = Color32::from_rgb(0x1E, 0xE3, 0xCF);
pub const TRACE_LEFT: Color32 = Color32::from_rgb(0x26, 0xE8, 0xFF);
pub const TRACE_RIGHT: Color32 = Color32::from_rgb(0x9B, 0x7B, 0xFF);
pub const VU_GREEN: Color32 = Color32::from_rgb(0x2E, 0xE8, 0x8A);
pub const VU_AMBER: Color32 = Color32::from_rgb(0xFF, 0xC1, 0x45);
pub const VU_RED: Color32 = Color32::from_rgb(0xFF, 0x57, 0x77);

pub fn apply(ctx: &egui::Context) {
    install_fonts(ctx);

    ctx.all_styles_mut(|style| {
        style.visuals = egui::Visuals::dark();
        style.visuals.panel_fill = BASE;
        // Popup-/Dropdown-Flaechen deutlich abheben, sonst verschwinden sie
        // vor dem Kartenhintergrund und wirken wie "oeffnet nicht"
        style.visuals.window_fill = CARD_ELEV;
        style.visuals.window_stroke = egui::Stroke::new(1.5, ACCENT);
        style.visuals.extreme_bg_color = BASE;
        style.visuals.faint_bg_color = CARD;
        style.visuals.override_text_color = None;
        style.visuals.selection.bg_fill = ACCENT.gamma_multiply(0.35);
        style.visuals.selection.stroke = egui::Stroke::new(1.0, ACCENT);

        let w = &mut style.visuals.widgets;
        // Sichtbare Slider-Schienen & Rahmen (sonst verschwinden sie auf der Kartenfarbe)
        w.noninteractive.bg_fill = CARD;
        w.noninteractive.bg_stroke = egui::Stroke::new(1.0, BORDER);
        w.noninteractive.fg_stroke = egui::Stroke::new(1.0, TEXT_SECONDARY);
        w.inactive.bg_fill = RAIL;
        w.inactive.weak_bg_fill = CARD;
        w.inactive.bg_stroke = egui::Stroke::new(1.0, BORDER);
        w.inactive.fg_stroke = egui::Stroke::new(1.5, ACCENT);
        w.hovered.bg_fill = RAIL_HOVER;
        w.hovered.weak_bg_fill = CARD_ELEV;
        w.hovered.bg_stroke = egui::Stroke::new(1.0, ACCENT);
        w.hovered.fg_stroke = egui::Stroke::new(1.8, ACCENT);
        w.active.bg_fill = ACCENT.gamma_multiply(0.55);
        w.active.weak_bg_fill = CARD_ELEV;
        w.active.bg_stroke = egui::Stroke::new(1.0, ACCENT);
        w.active.fg_stroke = egui::Stroke::new(1.8, TEXT_PRIMARY);
        w.open.bg_fill = CARD_ELEV;
        w.open.bg_stroke = egui::Stroke::new(1.0, ACCENT);

        style.spacing.item_spacing = egui::vec2(8.0, 8.0);
        style.spacing.button_padding = egui::vec2(10.0, 6.0);
        style.spacing.slider_width = 220.0;
        style.spacing.interact_size.y = 22.0;
    });
    ctx.set_theme(egui::ThemePreference::Dark);
}

/// Bindet die Windows-Systemschriften ein. Ohne den Symbol-/Emoji-Fallback
/// stellt egui Zeichen wie `▶ ⏸ ⏹ ◆ ◎ ≡ ☰ ✎ ◷` als leere Kaestchen dar.
pub fn install_fonts(ctx: &egui::Context) {
    let mut fonts = egui::FontDefinitions::default();

    let system: [(&str, &str); 4] = [
        ("segoeui", "C:/Windows/Fonts/segoeui.ttf"),
        ("seguisym", "C:/Windows/Fonts/seguisym.ttf"),
        ("seguiemj", "C:/Windows/Fonts/seguiemj.ttf"),
        ("consola", "C:/Windows/Fonts/consola.ttf"),
    ];

    let mut loaded: Vec<&str> = Vec::new();
    for (name, path) in system {
        if let Ok(bytes) = std::fs::read(path) {
            fonts.font_data.insert(
                name.to_owned(),
                std::sync::Arc::new(egui::FontData::from_owned(bytes)),
            );
            loaded.push(name);
        }
    }

    // Proportional: Segoe UI zuerst, dann egui-Standards, dann Symbol-/Emoji-Fallbacks
    let prop = fonts
        .families
        .entry(egui::FontFamily::Proportional)
        .or_default();
    let mut new_prop: Vec<String> = Vec::new();
    if loaded.contains(&"segoeui") {
        new_prop.push("segoeui".to_owned());
    }
    new_prop.extend(prop.iter().cloned());
    for fb in ["seguisym", "seguiemj"] {
        if loaded.contains(&fb) {
            new_prop.push(fb.to_owned());
        }
    }
    *prop = new_prop;

    // Monospace: Consolas zuerst
    let mono = fonts
        .families
        .entry(egui::FontFamily::Monospace)
        .or_default();
    let mut new_mono: Vec<String> = Vec::new();
    if loaded.contains(&"consola") {
        new_mono.push("consola".to_owned());
    }
    new_mono.extend(mono.iter().cloned());
    *mono = new_mono;

    ctx.set_fonts(fonts);
}

/// Hintergrund-Karte zeichnen und Inhalt darin platzieren.
pub fn card<R>(ui: &mut egui::Ui, fill: Color32, add: impl FnOnce(&mut egui::Ui) -> R) -> R {
    let frame = egui::Frame::default()
        .fill(fill)
        .stroke(egui::Stroke::new(1.0, BORDER))
        .inner_margin(egui::Margin::same(12))
        .corner_radius(egui::CornerRadius::same(10));
    frame.show(ui, |ui| add(ui)).inner
}

pub fn accent_card<R>(
    ui: &mut egui::Ui,
    accent: Color32,
    add: impl FnOnce(&mut egui::Ui) -> R,
) -> R {
    let frame = egui::Frame::default()
        .fill(CARD)
        .stroke(egui::Stroke::new(1.0, accent.gamma_multiply(0.55)))
        .inner_margin(egui::Margin::same(12))
        .corner_radius(egui::CornerRadius::same(10));
    frame.show(ui, |ui| add(ui)).inner
}
