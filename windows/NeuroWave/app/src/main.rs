//! NeuroWave Studio - Windows Edition
//! Praezisions-Generator fuer binaurale, isochrone und monaurale Gehirnwellen.

#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

mod app;
mod audio;
mod i18n;
mod model;
mod packs;
mod presets;
mod programs;
mod recorder;
mod theme;

fn main() -> eframe::Result<()> {
    let options = eframe::NativeOptions {
        viewport: egui::ViewportBuilder::default()
            .with_inner_size([1180.0, 820.0])
            .with_min_inner_size([940.0, 660.0])
            .with_title("NeuroWave Studio"),
        ..Default::default()
    };

    eframe::run_native(
        "NeuroWave Studio",
        options,
        Box::new(|cc| Ok(Box::new(app::NeuroWaveApp::new(cc)))),
    )
}
