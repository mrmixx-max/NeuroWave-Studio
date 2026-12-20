//! NeuroWave Studio - Windows Edition
//! Praezisions-Generator fuer binaurale, isochrone und monaurale Gehirnwellen.

#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

mod app;
mod audio;
mod dark_space_drones_v5;
mod divine_spheres_v6;
mod editor;
mod i18n;
mod model;
mod packs;
mod presets;
mod presets_altered_therapy_v16;
mod presets_chakra_kundalini_v12;
mod presets_cognition_ideas_v11;
mod presets_divine_v6;
mod presets_elite_v20;
mod presets_frontier_v10;
mod presets_hermetic_v1;
mod presets_imperial_v9;
mod presets_mastery_v8;
mod presets_mood_premium_v15;
mod presets_precision_v19;
mod presets_professional_v17;
mod presets_school_study_v13;
mod presets_specialist_v18;
mod presets_unique_v21;
mod presets_unique_v22;
mod presets_unique_v23;
mod presets_unique_v24;
mod presets_unique_v25;
mod presets_v3_data;
mod presets_v4_data;
mod presets_v5_data;
mod presets_wellness_v7;
mod presets_writing_coding_v14;
mod programs;
mod recorder;
mod solfeggio_spheres_v3;
mod solfeggio_spheres_v4;
mod spheres_v3_data;
mod spheres_v4_data;
pub mod spheres_v5_data;
pub mod spheres_v6_data;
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
