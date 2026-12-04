//! Die 26 eingebauten Multi-Phasen-Programme (deutsch + englisch).

use crate::model::{
    AmbientScene, BrainwavePreset, EntrainmentMode, FrequencyStage, ProgramCategory,
};

fn st(label: &str, label_en: &str, min: u32, s: f32, e: f32, c: f32, duty: f32, gamma: bool) -> FrequencyStage {
    let st = FrequencyStage::new(label, min, s, e, c, duty).en(label_en);
    if gamma { st.with_gamma() } else { st }
}

#[allow(clippy::too_many_arguments)]
fn p(
    id: &str,
    name: &str,
    name_en: &str,
    category: ProgramCategory,
    mode: EntrainmentMode,
    ambient: AmbientScene,
    description: &str,
    description_en: &str,
    stages: Vec<FrequencyStage>,
) -> BrainwavePreset {
    BrainwavePreset {
        id: id.to_string(),
        name: name.to_string(),
        name_en: name_en.to_string(),
        category,
        description: description.to_string(),
        description_en: description_en.to_string(),
        mode,
        stages,
        ambient,
    }
}

use AmbientScene as A;
use EntrainmentMode as M;
use ProgramCategory as C;

pub fn builtin_programs() -> Vec<BrainwavePreset> {
    let mut v = vec![
        // ---------------------------------------------------------------
        p(
            "prog_deep_work_laser",
            "Deep Work Laser",
            "Deep Work Laser",
            C::Executive,
            M::Isochronic,
            A::PinkNoise,
            "Konzentriertes, tiefes Arbeiten ohne Nervositaet im SMR/Low-Beta-Bereich (14-16 Hz) mit sanftem Einstieg und ruhigem Ausklang.",
            "Concentrated, deep work without jitter in the SMR/low-beta range (14-16 Hz), with a gentle entry and a calm wind-down.",
            vec![
                st("Fokus-Einstieg", "Focus entry", 5, 11.0, 14.0, 280.0, 0.5, false),
                st("SMR Deep-Work Kern", "SMR deep-work core", 35, 14.0, 16.0, 300.0, 0.48, false),
                st("Klarer Ausklang", "Clear wind-down", 5, 16.0, 12.0, 280.0, 0.52, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_executive_decision_strength",
            "Executive Entscheidungsstaerke",
            "Executive Decision Strength",
            C::Executive,
            M::Hybrid,
            A::CelestialPad,
            "Analytische Schaerfe bei 18 Hz Beta kombiniert mit ruhiger 10 Hz Alpha-Stabilisierung fuer souveraene strategische Entscheidungen.",
            "Analytical sharpness at 18 Hz beta combined with calm 10 Hz alpha stabilisation for confident strategic decisions.",
            vec![
                st("Alpha-Zentrierung", "Alpha centring", 5, 10.0, 10.0, 256.0, 0.55, false),
                st("Beta-Analyse", "Beta analysis", 15, 14.0, 18.0, 320.0, 0.46, false),
                st("Alpha-Stabilisierung", "Alpha stabilisation", 5, 18.0, 10.0, 256.0, 0.55, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_negotiation_calm_and_presence",
            "Verhandlungs-Ruhe & Praesenz",
            "Negotiation Calm & Presence",
            C::Executive,
            M::Binaural,
            A::Ocean,
            "Gezielter Stressabbau und ruhige Ausstrahlung bei 10,5 Hz Alpha vor wichtigen Meetings, Pitches oder Verhandlungen.",
            "Targeted stress relief and calm presence at 10.5 Hz alpha before important meetings, pitches or negotiations.",
            vec![
                st("Puls beruhigen", "Calming the pulse", 5, 13.5, 10.5, 256.0, 0.5, false),
                st("Souveraene Alpha-Praesenz", "Confident alpha presence", 15, 10.5, 10.5, 256.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_20_minute_business_power_nap",
            "20-Minuten-Business-Power-Nap",
            "20-Minute Business Power Nap",
            C::Executive,
            M::Binaural,
            A::Rain,
            "Effizienter Mittags-Reset: Rampe von 12 Hz hinab ins erholsame 4,5 Hz Theta mit anschliessendem frischem Wecken auf 15 Hz.",
            "Efficient midday reset: a ramp from 12 Hz down into restorative 4.5 Hz theta, then a fresh wake-up to 15 Hz.",
            vec![
                st("Sanftes Abschalten", "Gentle shutdown", 5, 12.0, 4.5, 200.0, 0.5, false),
                st("Tiefen-Theta Regeneration", "Deep theta regeneration", 10, 4.5, 4.5, 174.0, 0.5, false),
                st("Frisches Aufwachen", "Fresh awakening", 5, 4.5, 15.0, 280.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_after_work_decompression",
            "Feierabend-Decompression",
            "After-Work Decompression",
            C::Executive,
            M::Binaural,
            A::Fire,
            "Loest den Druck des Arbeitstages in 15 Minuten: fliessende Rampe von aktivem 18 Hz Beta in entspanntes 8 Hz Alpha.",
            "Releases the pressure of the working day in 15 minutes: a flowing ramp from active 18 Hz beta into relaxed 8 Hz alpha.",
            vec![
                st("Anspannung loslassen", "Release tension", 8, 18.0, 10.0, 240.0, 0.5, false),
                st("Abendruhe Alpha", "Evening calm alpha", 7, 10.0, 8.0, 210.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_gamma_peak_cognition",
            "Gamma Peak Cognition",
            "Gamma Peak Cognition",
            C::Cognition,
            M::Hybrid,
            A::PinkNoise,
            "Maximale mentale Klarheit, schnelle Informationsverarbeitung und neuronale Kohaerenz durch praezise 40 Hz Gamma-Stimulation.",
            "Maximum mental clarity, fast information processing and neural coherence through precise 40 Hz gamma stimulation.",
            vec![
                st("Wache Vorbereitung", "Alert preparation", 4, 16.0, 32.0, 360.0, 0.5, false),
                st("40 Hz Gamma-Synthese", "40 Hz gamma synthesis", 22, 40.0, 40.0, 432.0, 0.45, false),
                st("Integration", "Integration", 4, 40.0, 14.0, 320.0, 0.52, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_super_learning_and_memory",
            "Super-Learning & Gedaechtnis",
            "Super-Learning & Memory",
            C::Cognition,
            M::Binaural,
            A::AetherHarp,
            "Die klassische Alpha-Theta-Bruecke (7,83-10 Hz) fuer muehelose Aufnahmefaehigkeit, Vokabellernen und langfristige Speicherung.",
            "The classic alpha-theta bridge (7.83-10 Hz) for effortless absorption, vocabulary learning and long-term retention.",
            vec![
                st("Entspannte Offenheit", "Relaxed openness", 8, 11.0, 10.0, 256.0, 0.5, false),
                st("Alpha-Theta Gedaechtnisbruecke", "Alpha-theta memory bridge", 24, 10.0, 7.83, 220.0, 0.5, false),
                st("Wissens-Verankerung", "Knowledge anchoring", 8, 7.83, 10.0, 256.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_analytical_problem_solving",
            "Analytisches Problemloesen",
            "Analytical Problem Solving",
            C::Cognition,
            M::Isochronic,
            A::CelestialPad,
            "Systematische Leistungssteigerung von 15 Hz auf 20 Hz Beta fuer Coding, Mathematik, Recherche und komplexe Strukturen.",
            "Systematic performance build from 15 Hz to 20 Hz beta for coding, mathematics, research and complex structures.",
            vec![
                st("Struktur-Aufbau", "Building structure", 7, 13.0, 15.0, 300.0, 0.5, false),
                st("Logik-Peak", "Logic peak", 23, 15.0, 20.0, 340.0, 0.45, false),
                st("Kognitive Erdung", "Cognitive grounding", 5, 20.0, 14.0, 288.0, 0.52, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_creative_breakthrough_and_flow",
            "Kreativer Durchbruch & Flow",
            "Creative Breakthrough & Flow",
            C::Cognition,
            M::Binaural,
            A::AetherHarp,
            "Oeffnet intuitive Ideenraeume im 6,5 Hz Theta und ueberfuehrt Inspirationen sanft in umsetzbaren 10 Hz Alpha-Flow.",
            "Opens intuitive idea spaces in 6.5 Hz theta and gently moves inspiration into actionable 10 Hz alpha flow.",
            vec![
                st("Ideen-Tiefe (Theta)", "Idea depth (theta)", 12, 9.0, 6.5, 216.0, 0.5, false),
                st("Schoepferische Vision", "Creative vision", 8, 6.5, 6.5, 216.0, 0.5, false),
                st("Gestaltungs-Flow (Alpha)", "Creative flow (alpha)", 10, 6.5, 10.0, 256.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_digital_espresso___wake_up",
            "Digitaler Espresso / Wachmacher",
            "Digital Espresso / Wake-Up",
            C::Energy,
            M::Isochronic,
            A::PinkNoise,
            "Koffeinfreier Energieschub in 15 Minuten: dynamische Rampe von 10 Hz Alpha auf belebendes 20 Hz High-Beta.",
            "A caffeine-free energy boost in 15 minutes: a dynamic ramp from 10 Hz alpha to invigorating 20 Hz high beta.",
            vec![
                st("Aufsteigender Impuls", "Rising impulse", 5, 10.0, 16.0, 300.0, 0.45, false),
                st("High-Beta Wachheit", "High-beta alertness", 10, 16.0, 20.0, 360.0, 0.42, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_morning_activation_and_drive",
            "Morgen-Aktivierung & Tatkraft",
            "Morning Activation & Drive",
            C::Energy,
            M::Isochronic,
            A::Wind,
            "Klarer, positiver Start in den Tag mit rhythmischen Isochron-Pulsen von 14 Hz auf 18 Hz fuer sofortige Handlungsbereitschaft.",
            "A clear, positive start to the day with rhythmic isochronic pulses from 14 Hz to 18 Hz for immediate readiness to act.",
            vec![
                st("Sanftes Erwachen", "Gentle awakening", 6, 10.0, 14.0, 285.0, 0.5, false),
                st("Tatkraft & Schwung", "Drive & momentum", 14, 14.0, 18.0, 340.0, 0.46, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_afternoon_slump_killer",
            "Nachmittagstief-Killer",
            "Afternoon Slump Killer",
            C::Energy,
            M::Monaural,
            A::None,
            "Vertreibt Muedigkeit nach dem Mittagessen mit einem direkten, klaren 16 Hz Beta-Boost.",
            "Shakes off post-lunch tiredness with a direct, clear 16 Hz beta boost.",
            vec![
                st("Aktivierung", "Activation", 4, 12.0, 16.0, 310.0, 0.5, false),
                st("16 Hz Beta-Boost", "16 Hz beta boost", 11, 16.0, 16.0, 330.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_sport_and_endurance_drive",
            "Sport & Ausdauer-Drive",
            "Sport & Endurance Drive",
            C::Energy,
            M::Isochronic,
            A::HarmonicDrone,
            "Antreibender 22 Hz Beta-Puls mit kraftvollem isochronem Rhythmus fuer Workout, Laufen und maximale Motivation.",
            "Driving 22 Hz beta pulse with a powerful isochronic rhythm for workouts, running and maximum motivation.",
            vec![
                st("Warm-Up Drive", "Warm-up drive", 5, 14.0, 19.0, 340.0, 0.45, false),
                st("Peak Performance", "Peak performance", 20, 22.0, 22.0, 396.0, 0.4, false),
                st("Cool-Down Balance", "Cool-down balance", 5, 22.0, 12.0, 285.0, 0.52, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_schumann_resonance_grounding",
            "Schumann-Resonanz Erdung",
            "Schumann Resonance Grounding",
            C::Meditation,
            M::Binaural,
            A::TempleBowls,
            "Die klassische 7,83 Hz Erdfrequenz nach LunarSight auf warmem 136,1 Hz Om-Traeger fuer tiefe Erdung und Regeneration.",
            "The classic 7.83 Hz earth frequency on a warm 136.1 Hz om carrier for deep grounding and regeneration.",
            vec![
                st("Ankommen", "Arriving", 5, 10.0, 7.83, 136.1, 0.5, false),
                st("7,83 Hz Erdfrequenz", "7.83 Hz earth frequency", 25, 7.83, 7.83, 136.1, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_deep_zen_meditation",
            "Tiefe Zen-Meditation",
            "Deep Zen Meditation",
            C::Meditation,
            M::Binaural,
            A::TempleBowls,
            "45-minuetige gefuehrte Stille: behutsame Rampe von 10 Hz Alpha hinab in weites 5,5 Hz Theta und ruhige Rueckkehr.",
            "45 minutes of guided stillness: a careful ramp from 10 Hz alpha down into wide 5.5 Hz theta and a calm return.",
            vec![
                st("Geist sammeln (Alpha)", "Gathering the mind (alpha)", 10, 10.0, 7.5, 192.0, 0.5, false),
                st("Tiefen-Theta Stille", "Deep theta stillness", 28, 7.5, 5.5, 174.0, 0.5, false),
                st("Sanfte Rueckkehr", "Gentle return", 7, 5.5, 9.0, 200.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_mindfulness_and_breath_focus",
            "Achtsamkeit & Atem-Fokus",
            "Mindfulness & Breath Focus",
            C::Meditation,
            M::Bilateral,
            A::Ocean,
            "Klares, praesentes 8,5 Hz Alpha-Feld zur Begleitung von Atemmeditation, Body-Scan und bewusster Gegenwaertigkeit.",
            "A clear, present 8.5 Hz alpha field to accompany breath meditation, body scan and conscious presence.",
            vec![
                st("Atem-Zentrierung", "Breath centring", 4, 10.5, 8.5, 256.0, 0.5, false),
                st("Stille Praesenz", "Silent presence", 16, 8.5, 8.5, 256.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_lucid_dreaming___dream_induction",
            "Luzides Traeumen / Traum-Induktion",
            "Lucid Dreaming / Dream Induction",
            C::Meditation,
            M::Hybrid,
            A::CelestialPad,
            "60-Minuten-Traumreise: sanfter Abstieg von 8 Hz auf 4 Hz Theta mit dezenten 40-Hz-Gamma-Klarheitsimpulsen in der REM-Phase.",
            "A 60-minute dream journey: gentle descent from 8 Hz to 4 Hz theta with subtle 40 Hz gamma clarity pulses in REM.",
            vec![
                st("Hypnagoger Uebergang", "Hypnagogic transition", 12, 8.0, 5.5, 210.0, 0.55, false),
                st("Tiefen-Theta Traumtor", "Deep theta dream gate", 18, 5.5, 4.0, 180.0, 0.58, false),
                st("Luzide 40 Hz Gamma-Impulse", "Lucid 40 Hz gamma pulses", 20, 4.5, 4.5, 200.0, 0.55, true),
                st("Traum-Erinnerung", "Dream recall", 10, 4.5, 7.0, 210.0, 0.55, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_gentle_sleep_onset",
            "Sanftes Einschlafen",
            "Gentle Sleep Onset",
            C::Sleep,
            M::Binaural,
            A::Ocean,
            "Begleitet das Gehirn natuerlich in den Schlaf: stufenlose Rampe von 12 Hz Alpha ueber 6 Hz Theta in ruhiges 2 Hz Delta.",
            "Accompanies the brain naturally into sleep: a seamless ramp from 12 Hz alpha through 6 Hz theta into calm 2 Hz delta.",
            vec![
                st("Abend-Entspannung (Alpha)", "Evening relaxation (alpha)", 10, 12.0, 6.0, 192.0, 0.5, false),
                st("Einschlaf-Schwelle (Theta)", "Sleep onset (theta)", 15, 6.0, 3.0, 160.0, 0.5, false),
                st("Tiefschlaf-Uebergang (Delta)", "Deep sleep transition (delta)", 20, 3.0, 2.0, 136.1, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_deep_sleep_aid",
            "Tiefschlaf-Durchschlafhilfe",
            "Deep Sleep Aid",
            C::Sleep,
            M::Binaural,
            A::BrownNoise,
            "90-Minuten-Vollzyklus bei 1,5-2,5 Hz Delta, eingebettet in samtiges dunkles Braunrauschen zur ruhigen Geraeuschmaskierung.",
            "A 90-minute full cycle at 1.5-2.5 Hz delta, embedded in velvety dark brown noise for calm sound masking.",
            vec![
                st("Sanftes Absinken", "Gentle descent", 15, 4.5, 2.5, 150.0, 0.5, false),
                st("Tiefster Delta-Schlaf", "Deepest delta sleep", 55, 2.5, 1.5, 128.0, 0.5, false),
                st("Stabile Nachtruhe", "Stable night rest", 20, 1.5, 2.0, 128.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_physical_regeneration",
            "Koerperliche Regeneration",
            "Physical Regeneration",
            C::Sleep,
            M::Binaural,
            A::HarmonicDrone,
            "Wohltuende 3,5 Hz Delta-Schwingung auf 174 Hz Erdungs-Traeger zur tiefen muskularen und vegetativen Erholung.",
            "Soothing 3.5 Hz delta vibration on a 174 Hz grounding carrier for deep muscular and autonomic recovery.",
            vec![
                st("Koerper-Entlastung", "Physical release", 8, 7.0, 3.5, 174.0, 0.5, false),
                st("3,5 Hz Tiefenregeneration", "3.5 Hz deep regeneration", 27, 3.5, 3.5, 174.0, 0.5, false),
                st("Sanftes Ausklingen", "Gentle fade-out", 5, 3.5, 5.0, 174.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_stop_the_racing_mind",
            "Gedankenkarussell stoppen",
            "Stop the Racing Mind",
            C::Sleep,
            M::Hybrid,
            A::Rain,
            "Holt kreisende Gedanken sanft ab (14 Hz) und fuehrt sie in 25 Minuten zielgerichtet in stille 4 Hz Theta-Ruhe.",
            "Gently collects circling thoughts (14 Hz) and guides them purposefully into still 4 Hz theta calm within 25 minutes.",
            vec![
                st("Gedanken abholen", "Collecting thoughts", 5, 14.0, 10.0, 220.0, 0.55, false),
                st("Geist entschleunigen", "Slowing the mind", 10, 10.0, 6.0, 190.0, 0.58, false),
                st("Stille & Loslassen", "Stillness & letting go", 10, 6.0, 4.0, 160.0, 0.6, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_anti_stress_and_cortisol_reset",
            "Anti-Stress & Cortisol-Reset",
            "Anti-Stress & Cortisol Reset",
            C::Mood,
            M::Binaural,
            A::Rain,
            "Beruhigt das Nervensystem mit weichen 9 Hz Alpha-Wellen und atmosphaerischem Sommernacht-Regen.",
            "Calms the nervous system with soft 9 Hz alpha waves and atmospheric summer-night rain.",
            vec![
                st("Stress-Abbau", "Stress relief", 6, 12.0, 9.0, 240.0, 0.5, false),
                st("9 Hz Nervensystem-Reset", "9 Hz nervous system reset", 14, 9.0, 9.0, 240.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_confidence_and_inner_calm",
            "Selbstvertrauen & innere Ruhe",
            "Confidence & Inner Calm",
            C::Mood,
            M::Binaural,
            A::CelestialPad,
            "Harmonische 10 Hz Alpha-Stabilitaet getragen von einem warmen Sphaerenklang-Pad fuer Gelassenheit und Zuversicht.",
            "Harmonic 10 Hz alpha stability carried by a warm celestial pad for composure and confidence.",
            vec![
                st("Herzrhythmus-Ruhe", "Heart rhythm calm", 5, 11.5, 10.0, 285.0, 0.5, false),
                st("10 Hz Innere Staerke", "10 Hz inner strength", 15, 10.0, 10.0, 285.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_clear_head_reset",
            "Kopf-Frei-Reset",
            "Clear-Head Reset",
            C::Mood,
            M::Binaural,
            A::Wind,
            "Kurzer 15-Minuten-Neustart zwischen zwei Terminen: startet erdend bei 7,83 Hz und hebt dich frisch auf 11 Hz Alpha.",
            "A short 15-minute restart between appointments: grounds at 7.83 Hz and lifts you fresh to 11 Hz alpha.",
            vec![
                st("Erdung (Schumann)", "Grounding (Schumann)", 7, 7.83, 7.83, 200.0, 0.5, false),
                st("Frische Klarheit", "Fresh clarity", 8, 7.83, 11.0, 256.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_heart_coherence_528_hz_solfeggio",
            "Herz-Kohaerenz (528 Hz Solfeggio)",
            "Heart Coherence (528 Hz Solfeggio)",
            C::Mood,
            M::Bilateral,
            A::AetherHarp,
            "Strahlender 528 Hz Solfeggio-Traeger gepaart mit 10,5 Hz Alpha und sanfter Aether-Harfe fuer emotionale Ausgeglichenheit.",
            "A radiant 528 Hz Solfeggio carrier paired with 10.5 Hz alpha and a gentle aether harp for emotional balance.",
            vec![
                st("Weite & Waerme", "Spaciousness & warmth", 10, 9.0, 10.5, 528.0, 0.5, false),
                st("Harmonische Kohaerenz", "Harmonic coherence", 15, 10.5, 10.5, 528.0, 0.5, false),
            ],
        ),
        // ---------------------------------------------------------------
        p(
            "prog_evening_comfort_by_the_fire",
            "Abend-Geborgenheit am Kamin",
            "Evening Comfort by the Fire",
            C::Mood,
            M::Binaural,
            A::Fire,
            "Sanftes Ausklingen am spaeten Abend mit 7,5 Hz Theta-Alpha-Uebergang und knisterndem Lagerfeuer.",
            "A gentle late-evening wind-down with a 7.5 Hz theta-alpha transition and crackling campfire.",
            vec![
                st("Waerme & Ruhe", "Warmth & calm", 10, 9.5, 7.5, 174.0, 0.5, false),
                st("Tiefe Gelassenheit", "Deep serenity", 15, 7.5, 6.5, 174.0, 0.5, false),
            ],
        ),
    ];

    // 38 kuratierte Presets aus den Expansion Packs (Vol. 2 + Executive,
    // Leadership, Sovereign) anhängen - identische Daten wie in der
    // Android-Fassung.
    v.extend(crate::packs::expansion_packs());

    v
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::collections::HashSet;

    /// Die App muss genau 64 Programme ausliefern: 26 klassische + 38 Packs.
    /// Entspricht der Android-Fassung (BuiltInBrainwavePrograms.all).
    #[test]
    fn genau_64_programme() {
        let alle = builtin_programs();
        let ids: HashSet<_> = alle.iter().map(|p| p.id.clone()).collect();
        assert_eq!(
            ids.len(),
            alle.len(),
            "doppelte Kennungen in builtin_programs()"
        );
        assert_eq!(alle.len(), 64, "erwartet 64 Programme, gefunden {}", alle.len());
    }

    /// 26 klassische Programme plus 38 Expansion Packs.
    #[test]
    fn aufteilung_26_plus_38() {
        let packs = crate::packs::expansion_packs();
        assert_eq!(packs.len(), 38, "Expansion Packs");
        assert_eq!(
            builtin_programs().len() - packs.len(),
            26,
            "klassische Programme"
        );
    }

    /// Jedes Programm muss abspielbar sein: Phasen, Name und englischer Name.
    #[test]
    fn alle_programme_sind_vollstaendig() {
        let mut fehler = Vec::new();
        for p in builtin_programs() {
            if p.stages.is_empty() {
                fehler.push(format!("{}: keine Phasen", p.id));
            }
            if p.name.is_empty() {
                fehler.push(format!("{}: kein Name", p.id));
            }
            if p.name_en.is_empty() {
                fehler.push(format!("{}: kein englischer Name", p.id));
            }
            for st in &p.stages {
                if st.minutes == 0 {
                    fehler.push(format!("{}: Phase ohne Dauer", p.id));
                }
            }
        }
        assert!(fehler.is_empty(), "{:#?}", fehler);
    }
}
