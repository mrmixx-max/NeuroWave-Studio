//! ambient-engine-v2
//! ===========================================================================
//! All-in-One-Expansion-Suite (Vol. 2) fuer NeuroWave Studio.
//!
//! Diese Crate wird zweifach genutzt:
//!   1. als **Bibliothek** - [`dsp_v2`] stellt die Engine samt aller zehn
//!      Klangwelten, DSP-Bausteinen und der lock-freien Pegel-API bereit
//!   2. als **Kommandozeilenwerkzeug** (`AmbientEngineV2`) - Live-Wiedergabe
//!      ueber cpal/WASAPI und 16-Bit-WAV-Export mit Loop-Crossfade
//!
//! Beispiel (Bibliothek):
//! ```no_run
//! use ambient_engine_v2::dsp_v2::{AmbientEngine, AmbientWorld, EngineControls};
//! use std::sync::Arc;
//!
//! let controls = EngineControls::new(-14.0, AmbientWorld::AuroraChor);
//! let mut engine = AmbientEngine::new(Arc::clone(&controls));
//!
//! // Externe Steuerung - lock-frei, jederzeit aus einem anderen Thread:
//! controls.set_ambient_db(-8.0);
//! controls.set_muted(false);
//! controls.set_world(AmbientWorld::KristallDom);
//!
//! let mut l = [0.0f32; 512];
//! let mut r = [0.0f32; 512];
//! engine.render(&mut l, &mut r);
//! ```

pub mod dsp_v2;
pub mod executive_leadership_presets;
pub mod presets_v2;

pub use dsp_v2::{
    db_to_lin, lin_to_db, AmbientEngine, AmbientWorld, EngineControls, World, CHUNK, MAX_DB,
    MIN_DB, SR,
};
pub use presets_v2::{
    BrainwavePreset, CarrierWaveV2, EntrainmentMethodV2, PresetPhase, RampCurveV2,
};