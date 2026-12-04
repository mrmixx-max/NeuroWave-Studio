//! preset_walkthrough.rs
//! ===========================================================================
//! Kleines Pruefwerkzeug: laeuft alle 23 Executive-/Leadership-/Sovereign-
//! Presets durch den echten, kompilierten [evaluate_phase]-Evaluator und gibt
//! Frequenzlage an ausgezeichneten Zeitpunkten aus.
//!
//!   cargo run --release --example preset_walkthrough
//!
//! Damit laesst sich pruefen, ob die Presets ihre versprochenen Bereiche
//! tatsaechlich erreichen und ob an den Phasengrenzen Spruenge auftreten.

use ambient_engine_v2::executive_leadership_presets::{by_category, ALL};
use ambient_engine_v2::presets_v2::{BrainwavePreset, RampCurveV2};

fn curve_name(c: RampCurveV2) -> &'static str {
    match c {
        RampCurveV2::Linear => "linear",
        RampCurveV2::SmoothStep => "smooth",
        RampCurveV2::Exponential => "exp",
    }
}

fn walk(p: &BrainwavePreset) {
    let total = p.total_seconds();

    // Extremwerte aus der Kurve selbst (nicht aus den Phasendaten)
    let mut lo = f32::MAX;
    let mut hi = f32::MIN;
    let steps = 4000;
    for i in 0..=steps {
        let t = total * i as f32 / steps as f32;
        let b = p.beat_at(t);
        if b < lo {
            lo = b;
        }
        if b > hi {
            hi = b;
        }
    }

    // Groesster Sprung zwischen zwei benachbarten Abtastpunkten (1 s Abstand)
    let mut max_jump = 0.0f32;
    let mut prev = p.beat_at(0.0);
    let mut t = 1.0f32;
    while t <= total {
        let b = p.beat_at(t);
        let d = (b - prev).abs();
        if d > max_jump {
            max_jump = d;
        }
        prev = b;
        t += 1.0;
    }

    println!(
        "{:<24} {:>3.0} Min  {:<11} Beat {:>5.2}..{:<5.2} Hz  Traeger {:>6.1} Hz  max. Sprung/s {:.3}  {}",
        p.id,
        p.total_minutes,
        p.method.label(),
        lo,
        hi,
        p.phases[0].carrier_hz,
        max_jump,
        p.tagline
    );

    // Phasenuebersicht
    for (i, phase) in p.phases.iter().enumerate() {
        println!(
            "      {}. {:<26} {:>5.1} Min  {:>5.2} -> {:<5.2} Hz  {}",
            i + 1,
            phase.name,
            phase.duration_minutes,
            phase.start_beat_hz,
            phase.end_beat_hz,
            curve_name(phase.ramp_curve)
        );
    }
}

fn main() {
    for (title, list) in [
        ("BUSINESS & EXECUTIVE", by_category("Executive")),
        ("LEADERSHIP", by_category("Leadership")),
        ("SOVEREIGN", by_category("Sovereign")),
    ] {
        println!("\n=== {title} ({} Presets) ===", list.len());
        for p in list {
            walk(p);
        }
    }

    println!("\n=== Zusammenfassung ===");
    println!("Presets gesamt: {}", ALL.len());
    let phases: usize = ALL.iter().map(|p| p.phases.len()).sum();
    println!("Phasen gesamt:  {phases}");
    let minutes: f32 = ALL.iter().map(|p| p.total_minutes).sum();
    println!("Gesamtdauer:    {minutes:.0} Minuten ueber alle Presets");
}