//! Die 26 eingebauten Multi-Phasen-Programme (deutsch + englisch).

use crate::model::{
    AmbientScene, BrainwavePreset, EntrainmentMode, FrequencyStage, ProgramCategory,
};

#[allow(clippy::too_many_arguments)]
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
        sphere_v5: 0,
        sphere_v6: 0,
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

    // Vol. 3: 23 Neuro-Sovereign-Presets, an die 23 Solfeggio-Sphären gekoppelt.
    // Die Sphäre wird auf die nächste Ambient-Klangwelt abgebildet, weil das
    // Zielmodell `AmbientScene` kennt und keine Sphären-Kennung. Die DSP-Engine
    // (SolfeggioSphereEngineV3) rendert die Sphäre direkt, wenn ein Vol.-3-Preset
    // gewählt wird - die Bibliothek zeigt hier nur die Klangfarbe.
    v.extend(
        crate::presets_v3_data::neuro_presets_v3()
            .into_iter()
            .map(|p| BrainwavePreset {
                id: format!("v3_{}", p.id),
                name: p.title.to_string(),
                name_en: p.title_en.to_string(),
                category: p.category,
                description: p.description.to_string(),
                description_en: p.description_en.to_string(),
                mode: p.method,
                stages: p.stages,
                ambient: sphere_to_scene(p.sphere),
                sphere_v5: 0,
                sphere_v6: 0,
            }),
    );


    // Vol. 4: 30 Master-Presets (Genialitaet, Flow, Hypno, Energie, Chakren).
    v.extend(
        crate::presets_v4_data::master_presets_v4()
            .into_iter()
            .map(|p| BrainwavePreset {
                id: format!("v4_{}", p.id),
                name: p.title.to_string(),
                name_en: p.title_en.to_string(),
                category: p.category,
                description: p.description.to_string(),
                description_en: p.description_en.to_string(),
                mode: p.method,
                stages: p.stages,
                ambient: v4_sphere_to_scene(p.sphere),
                sphere_v5: 0,
                sphere_v6: 0,
            }),
    );


    // Vol. 5: 30 Dark-Space-Master-Presets.
    v.extend(
        crate::presets_v5_data::master_presets_v5()
            .into_iter()
            .map(|p| BrainwavePreset {
                id: format!("v5_{}", p.id),
                name: p.title.to_string(),
                name_en: p.title_en.to_string(),
                category: p.category,
                description: p.description.to_string(),
                description_en: p.description_en.to_string(),
                mode: p.method,
                stages: p.stages,
                ambient: v5_drone_to_scene(p.sphere),
                sphere_v5: (p.sphere as u8) + 1,
                sphere_v6: 0,
            }),
    );

    // Vol. 6: 36 Göttliche Mehrphasen-Presets (Kategorie Göttlich, 1:1 gekoppelt mit DivineSphereV6).
    v.extend(
        crate::presets_divine_v6::divine_presets_v6()
            .into_iter()
            .map(|p| BrainwavePreset {
                id: format!("v6_{}", p.id),
                name: p.title.to_string(),
                name_en: p.title_en.to_string(),
                category: p.category,
                description: p.description.to_string(),
                description_en: p.description_en.to_string(),
                mode: p.method,
                stages: p.stages,
                ambient: v6_sphere_to_scene(p.sphere),
                sphere_v5: 0,
                sphere_v6: (p.sphere as u8) + 1,
            }),
    );
    v.extend(crate::presets_hermetic_v1::hermetic_presets_v1());
    v.extend(crate::presets_wellness_v7::wellness_and_signature_presets_v7());
    v.extend(crate::presets_mastery_v8::everyday_mastery_presets_v8());
    v.extend(crate::presets_imperial_v9::divine_and_executive_presets_v9());
    v.extend(crate::presets_frontier_v10::frontier_mastery_presets_v10());
    v.extend(crate::presets_cognition_ideas_v11::cognition_and_ideas_presets_v11());
    v.extend(crate::presets_chakra_kundalini_v12::chakra_and_kundalini_presets_v12());
    v.extend(crate::presets_school_study_v13::school_and_study_presets_v13());
    v.extend(crate::presets_writing_coding_v14::writing_and_coding_presets_v14());
    v.extend(crate::presets_mood_premium_v15::mood_and_premium_presets_v15());
    v.extend(crate::presets_altered_therapy_v16::altered_and_therapy_presets_v16());
    v.extend(crate::presets_professional_v17::professional_mastery_presets_v17());
    v.extend(crate::presets_specialist_v18::specialist_presets_v18());
    v.extend(crate::presets_precision_v19::precision_mastery_presets_v19());
    v.extend(crate::presets_elite_v20::elite_operations_presets_v20());
    v.extend(crate::presets_unique_v21::unique_expeditions_presets_v21());
    v.extend(crate::presets_unique_v22::unique_architectures_presets_v22());
    v.extend(crate::presets_unique_v23::unique_phenomena_presets_v23());
    v.extend(crate::presets_unique_v24::unique_worlds_presets_v24());
    v.extend(crate::presets_unique_v25::unique_milestones_presets_v25());

    v
}

/// Bildet eine Vol.-3-Sphäre auf die nächste Ambient-Klangwelt ab.
fn sphere_to_scene(s: crate::spheres_v3_data::SolfeggioSphereV3) -> crate::model::AmbientScene {
    use crate::model::AmbientScene as A;
    use crate::spheres_v3_data::SolfeggioSphereV3 as S;
    match s {
        S::OBSIDIAN_174 => A::DeepGong,
        S::BASALT_174 => A::Monochord,
        S::ZELLMATRIX_285 => A::CelestialPad,
        S::QUARZ_285 => A::Crystal,
        S::ERDBEFREIUNG_396 => A::Choir,
        S::KATHARSIS_396 => A::Wind,
        S::WANDEL_417 => A::SpaceDrone,
        S::KINETIK_417 => A::CelestialPad,
        S::KOSMOS_432 => A::HarmonicDrone,
        S::SOLARIS_528 => A::Crystal,
        S::SMARAGD_528 => A::Choir,
        S::LICHTVEKTOR_528 => A::Crystal,
        S::RESONANZ_639 => A::CelestialPad,
        S::HARMONIE_639 => A::AetherHarp,
        S::PRISMA_741 => A::Crystal,
        S::VAKUUM_741 => A::SpaceDrone,
        S::AETHER_852 => A::AetherHarp,
        S::ASTRAL_852 => A::TempleBowls,
        S::SINGULARITAET_963 => A::CathedralOrgan,
        S::PLATIN_963 => A::DeepGong,
        S::OM_136 => A::Monochord,
        S::SCHUMANN_125 => A::HarmonicDrone,
        S::PHI_414 => A::CelestialPad,
    }
}

/// Bildet eine Vol.-4-Sphäre auf die nächste Ambient-Klangwelt ab.
fn v4_sphere_to_scene(s: crate::spheres_v4_data::SolfeggioSphereV4) -> crate::model::AmbientScene {
    use crate::model::AmbientScene as A;
    use crate::spheres_v4_data::SolfeggioSphereV4 as S;
    match s {
        S::SAMT_174 => A::DeepGong,
        S::BERNSTEIN_174 => A::Monochord,
        S::NEKTAR_285 => A::CelestialPad,
        S::PERLEN_285 => A::Crystal,
        S::ERDGOLD_396 => A::Choir,
        S::ABENDROT_396 => A::PinkNoise,
        S::HORIZONT_417 => A::SpaceDrone,
        S::SEIDE_417 => A::CelestialPad,
        S::ELYSIUM_432 => A::HarmonicDrone,
        S::SOLARIS_528 => A::Crystal,
        S::ENGELCHOR_528 => A::Choir,
        S::KRISTALL_528 => A::Crystal,
        S::HERZKLANG_639 => A::CelestialPad,
        S::HARFE_639 => A::AetherHarp,
        S::AZUR_741 => A::Crystal,
        S::DIAMANT_741 => A::SpaceDrone,
        S::STERNENTOR_852 => A::AetherHarp,
        S::TEMPEL_852 => A::TempleBowls,
        S::KRONENLICHT_963 => A::CathedralOrgan,
        S::NIRVANA_963 => A::DeepGong,
        S::OM_KOSMOS_136 => A::Monochord,
        S::GAIA_125 => A::HarmonicDrone,
        S::PHI_GOLD_414 => A::CelestialPad,
    }
}

/// Bildet eine Vol.-5-Drohne auf die nächste Ambient-Klangwelt ab.
fn v5_drone_to_scene(s: crate::spheres_v5_data::DarkSpaceDroneV5) -> crate::model::AmbientScene {
    use crate::model::AmbientScene as A;
    use crate::spheres_v5_data::DarkSpaceDroneV5 as D;
    match s {
        D::OBSIDIAN_NEBEL_174 => A::DeepGong,
        D::EREBUS_SAMT_174 => A::Monochord,
        D::QUASAR_285 => A::SpaceDrone,
        D::PULSAR_285 => A::Crystal,
        D::EVENT_HORIZON_396 => A::Choir,
        D::NACHTNEBEL_396 => A::PinkNoise,
        D::HYPERRAUM_417 => A::SpaceDrone,
        D::STERNENSTAUB_417 => A::CelestialPad,
        D::ANDROMEDA_432 => A::HarmonicDrone,
        D::HELIOS_NACHT_528 => A::Crystal,
        D::CHOR_DER_TIEFE_528 => A::Choir,
        D::KOMET_528 => A::Crystal,
        D::VENUS_ORBIT_639 => A::CelestialPad,
        D::LYRA_639 => A::AetherHarp,
        D::NEPTUN_741 => A::Crystal,
        D::VAKUUM_STILLE_741 => A::SpaceDrone,
        D::ORION_852 => A::AetherHarp,
        D::MONOLITH_852 => A::TempleBowls,
        D::SINGULARITAET_963 => A::CathedralOrgan,
        D::DEEP_VOID_963 => A::DeepGong,
        D::OM_ABYSS_136 => A::Monochord,
        D::GAIA_NACHT_125 => A::HarmonicDrone,
        D::PHI_KOSMOS_414 => A::CelestialPad,
    }
}

/// Bildet eine Vol.-6-Göttliche-Sphäre auf die nächste Ambient-Klangwelt ab.
fn v6_sphere_to_scene(s: crate::spheres_v6_data::DivineSphereV6) -> crate::model::AmbientScene {
    use crate::model::AmbientScene as A;
    use crate::spheres_v6_data::DivineSphereV6 as S;
    match s {
        S::ASTRAL_SCHACHBRETT_432 | S::MAJESTAET_FEUER_396 | S::MATERIE_VERDICHTUNG_417
        | S::KUNDALINI_STROM_963 | S::HEMISPHAEREN_KLANG_432 => A::HarmonicDrone,
        S::OMNISCIENCE_HALO_741 | S::SEELEN_SPIEGEL_852 | S::VENUS_DIPLOMATIE_639
        | S::AURA_SOLARIS_528 | S::SCHOEPFER_LICHT_528 | S::PHI_SYNCHRONIZITAET_414
        | S::PULSAR_REGENERATION_285 => A::CelestialPad,
        S::DIAMANT_LOGOS_741 | S::AKASHA_ARCHIV_528 | S::SCHWERT_DER_KLARHEIT_528
        | S::EWIGE_JUGEND_528 | S::SCHOPFER_KANAL_741 | S::FULLE_RESONANZ_528 => A::Crystal,
        S::PARADOX_AETHER_417 | S::NULLPUNKT_STILLE_963 | S::HERMETISCHE_LEERE_963
        | S::ASTRAL_TEMPEL_852 => A::SpaceDrone,
        S::ORAKEL_STERN_852 | S::GOLDENER_CHOR_528 | S::ZELL_NEKTAR_285 => A::Choir,
        S::EISERNER_THRON_174 | S::URKRAFT_VITAL_174 | S::EWIGE_ACHSE_136
        | S::EREBUS_SCHATTEN_174 => A::DeepGong,
        S::DIAMANT_BASTION_174 | S::KOENIGSNACHT_DELTA_136 => A::BrownNoise,
        S::KRONE_DER_EINSAMKEIT_136 => A::Monochord,
        S::IMPERIAL_SAMT_174 | S::SZEPTER_MACHT_396 | S::GOETTLICHE_BERUFUNG_963
        | S::KRONEN_SINGULARITAET_963 => A::CathedralOrgan,
        S::FUELLE_TEMPEL_528 | S::GENESIS_HARFE_639 => A::AetherHarp,
        S::GAIA_VAGUS_125 | S::ATLANTIS_TIEFSEE_174 => A::Ocean,
        S::MONOLITH_GLOCKEN_852 | S::KRISTALL_GROTTE_639 => A::TempleBowls,
        S::AURORA_BOREALIS_528 => A::Crystal,
        S::STERNENNEBEL_LYDIAN_432 | S::ELYSIUM_HORIZONT_528 => A::CelestialPad,
        S::MOOSWALD_DAEMMERUNG_256 => A::Wind,
        S::SERAPHIM_KATHE_963 => A::Choir,
        S::SOLAR_WIND_ORBIT_136 | S::GALAXIS_SCHLEIER_852 => A::SpaceDrone,
        S::LOTUS_TEICH_417 => A::AetherHarp,
        S::VULKAN_HERZ_174 => A::Fire,
        S::AETHER_REGEN_741 => A::Rain,
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::collections::HashSet;

    /// Die App muss genau 800 Programme ausliefern: 26 + 38 + 23 + 30 + 30 + 40 + 6 + 24 + 32 + 16 + 36 + 24 + 28 + 24 + 24 + 32 + 36 + 32 + 32 + 32 + 35 + 36 + 36 + 38 + 40 + 50.
    /// Entspricht der Android-Fassung (BuiltInBrainwavePrograms.all).
    #[test]
    fn genau_800_programme() {
        let alle = builtin_programs();
        let ids: HashSet<_> = alle.iter().map(|p| p.id.clone()).collect();
        assert_eq!(
            ids.len(),
            alle.len(),
            "doppelte Kennungen in builtin_programs()"
        );
        assert_eq!(alle.len(), 800, "erwartet 800 Programme, gefunden {}", alle.len());
    }

    /// 26 klassische + 38 Expansion Packs + 23 Vol. 3 + 30 Vol. 4 + 30 Vol. 5 + 40 Vol. 6 + 6 Hermetische + 24 Vol. 7 + 32 Vol. 8 + 16 Vol. 9 + 36 Vol. 10 + 24 Vol. 11 + 28 Vol. 12 + 24 Vol. 13 + 24 Vol. 14 + 32 Vol. 15 + 36 Vol. 16 + 32 Vol. 17 + 32 Vol. 18 + 32 Vol. 19 + 35 Vol. 20 + 36 Vol. 21 + 36 Vol. 22 + 38 Vol. 23 + 40 Vol. 24 + 50 Vol. 25.
    #[test]
    fn aufteilung_alle_volumes_bis_v25() {
        let packs = crate::packs::expansion_packs();
        assert_eq!(packs.len(), 38, "Expansion Packs");
        let v3 = crate::presets_v3_data::neuro_presets_v3();
        assert_eq!(v3.len(), 23, "Vol. 3");
        let v4 = crate::presets_v4_data::master_presets_v4();
        assert_eq!(v4.len(), 30, "Vol. 4");
        let v5 = crate::presets_v5_data::master_presets_v5();
        assert_eq!(v5.len(), 30, "Vol. 5");
        let v6 = crate::presets_divine_v6::divine_presets_v6();
        assert_eq!(v6.len(), 40, "Vol. 6");
        let hermetic = crate::presets_hermetic_v1::hermetic_presets_v1();
        assert_eq!(hermetic.len(), 6, "Hermetische Sechs");
        let v7 = crate::presets_wellness_v7::wellness_and_signature_presets_v7();
        assert_eq!(v7.len(), 24, "Vol. 7 Gesundheit & Signature");
        assert_eq!(
            v7.iter().filter(|p| p.category == ProgramCategory::Health).count(),
            14,
            "Vol. 7 Gesundheit"
        );
        let v8 = crate::presets_mastery_v8::everyday_mastery_presets_v8();
        assert_eq!(v8.len(), 32, "Vol. 8 Alltag & Meister-Kollektionen");
        assert_eq!(
            v8.iter().filter(|p| p.category == ProgramCategory::DigitalDetox).count(),
            8,
            "Vol. 8 Digital Detox"
        );
        let v9 = crate::presets_imperial_v9::divine_and_executive_presets_v9();
        assert_eq!(v9.len(), 16, "Vol. 9 Göttlich & Executive");
        assert_eq!(
            v9.iter().filter(|p| p.category == ProgramCategory::Goettlich).count(),
            8,
            "Vol. 9 Göttlich"
        );
        assert_eq!(
            v9.iter().filter(|p| p.category == ProgramCategory::Executive).count(),
            8,
            "Vol. 9 Executive"
        );
        let v10 = crate::presets_frontier_v10::frontier_mastery_presets_v10();
        assert_eq!(v10.len(), 36, "Vol. 10 Neuro-Lab & Frontier Mastery");
        assert_eq!(
            v10.iter().filter(|p| p.category == ProgramCategory::Frontier).count(),
            24,
            "Vol. 10 Frontier"
        );
        let v11 = crate::presets_cognition_ideas_v11::cognition_and_ideas_presets_v11();
        assert_eq!(v11.len(), 24, "Vol. 11 Intelligenz & Neue Gedanken");
        assert_eq!(
            v11.iter().filter(|p| p.category == ProgramCategory::Cognition).count(),
            12,
            "Vol. 11 Intelligenz / Cognition"
        );
        assert_eq!(
            v11.iter().filter(|p| p.category == ProgramCategory::Creativity).count(),
            12,
            "Vol. 11 Neue Gedanken / Creativity"
        );
        let v12 = crate::presets_chakra_kundalini_v12::chakra_and_kundalini_presets_v12();
        assert_eq!(v12.len(), 28, "Vol. 12 Chakren & Kundalini");
        assert_eq!(
            v12.iter().filter(|p| p.category == ProgramCategory::Chakra).count(),
            28,
            "Vol. 12 Chakra-Kategorie"
        );
        let v13 = crate::presets_school_study_v13::school_and_study_presets_v13();
        assert_eq!(v13.len(), 24, "Vol. 13 Schule & Studium");
        assert_eq!(
            v13.iter().filter(|p| p.category == ProgramCategory::Learning).count(),
            24,
            "Vol. 13 Lernen / Learning"
        );
        let v14 = crate::presets_writing_coding_v14::writing_and_coding_presets_v14();
        assert_eq!(v14.len(), 24, "Vol. 14 Schreiben & Programmieren");
        assert_eq!(
            v14.iter().filter(|p| p.category == ProgramCategory::Creativity).count(),
            12,
            "Vol. 14 Schreiben / Creativity"
        );
        assert_eq!(
            v14.iter().filter(|p| p.category == ProgramCategory::Focus).count(),
            12,
            "Vol. 14 Programmieren / Focus"
        );
        let v15 = crate::presets_mood_premium_v15::mood_and_premium_presets_v15();
        assert_eq!(v15.len(), 32, "Vol. 15 Gute Laune & Premium-Suites");
        assert_eq!(
            v15.iter().filter(|p| p.category == ProgramCategory::Mood).count(),
            16,
            "Vol. 15 Gute Laune / Mood"
        );
        let v16 = crate::presets_altered_therapy_v16::altered_and_therapy_presets_v16();
        assert_eq!(v16.len(), 36, "Vol. 16 Bewusstseins-Alchemie & Psychotherapie");
        assert_eq!(
            v16.iter().filter(|p| p.category == ProgramCategory::AlteredStates).count(),
            18,
            "Vol. 16 AlteredStates"
        );
        assert_eq!(
            v16.iter().filter(|p| p.category == ProgramCategory::Therapy).count(),
            18,
            "Vol. 16 Therapy"
        );
        let v17 = crate::presets_professional_v17::professional_mastery_presets_v17();
        assert_eq!(v17.len(), 32, "Vol. 17 Professional Mastery & Precision Suites");
        assert_eq!(
            v17.iter().filter(|p| p.category == ProgramCategory::Focus).count(),
            6,
            "Vol. 17 Focus"
        );
        let v18 = crate::presets_specialist_v18::specialist_presets_v18();
        assert_eq!(v18.len(), 32, "Vol. 18 Advanced Studio, Lab, Advisory & Clinical Specialists");
        assert_eq!(
            v18.iter().filter(|p| p.category == ProgramCategory::Therapy).count(),
            4,
            "Vol. 18 Therapy"
        );
        assert_eq!(
            v18.iter().filter(|p| p.category == ProgramCategory::Executive).count(),
            3,
            "Vol. 18 Executive"
        );
        assert_eq!(
            v18.iter().filter(|p| p.category == ProgramCategory::Health).count(),
            2,
            "Vol. 18 Health"
        );
        let v19 = crate::presets_precision_v19::precision_mastery_presets_v19();
        assert_eq!(v19.len(), 32, "Vol. 19 Precision Craft, Law, Clinical, Sovereignty & Detox Suites");
        assert_eq!(
            v19.iter().filter(|p| p.category == ProgramCategory::DigitalDetox).count(),
            4,
            "Vol. 19 DigitalDetox"
        );
        assert_eq!(
            v19.iter().filter(|p| p.category == ProgramCategory::Sovereign).count(),
            4,
            "Vol. 19 Sovereign"
        );
        assert_eq!(
            v19.iter().filter(|p| p.category == ProgramCategory::Depth).count(),
            3,
            "Vol. 19 Depth"
        );
        assert_eq!(
            v19.iter().filter(|p| p.category == ProgramCategory::Executive).count(),
            3,
            "Vol. 19 Executive"
        );
        assert_eq!(
            v19.iter().filter(|p| p.category == ProgramCategory::Health).count(),
            2,
            "Vol. 19 Health"
        );
        let v20 = crate::presets_elite_v20::elite_operations_presets_v20();
        assert_eq!(v20.len(), 35, "Vol. 20 Elite Operations, Science, Arts, Governance & Contemplation");
        assert_eq!(
            v20.iter().filter(|p| p.category == ProgramCategory::Meditation).count(),
            4,
            "Vol. 20 Meditation"
        );
        assert_eq!(
            v20.iter().filter(|p| p.category == ProgramCategory::Executive).count(),
            3,
            "Vol. 20 Executive"
        );
        assert_eq!(
            v20.iter().filter(|p| p.category == ProgramCategory::Health).count(),
            2,
            "Vol. 20 Health"
        );
        assert_eq!(
            v20.iter().filter(|p| p.category == ProgramCategory::DigitalDetox).count(),
            2,
            "Vol. 20 DigitalDetox"
        );
        assert_eq!(
            v20.iter().filter(|p| p.category == ProgramCategory::Therapy).count(),
            1,
            "Vol. 20 Therapy"
        );
        let v21 = crate::presets_unique_v21::unique_expeditions_presets_v21();
        assert_eq!(v21.len(), 36, "Vol. 21 Unique Expeditions, Synesthesia & Rare Architectures");
        assert_eq!(
            v21.iter().filter(|p| p.category == ProgramCategory::Frontier).count(),
            4,
            "Vol. 21 Frontier"
        );
        assert_eq!(
            v21.iter().filter(|p| p.category == ProgramCategory::Goettlich).count(),
            4,
            "Vol. 21 Goettlich"
        );
        assert_eq!(
            v21.iter().filter(|p| p.category == ProgramCategory::AlteredStates).count(),
            3,
            "Vol. 21 AlteredStates"
        );
        assert_eq!(
            v21.iter().filter(|p| p.category == ProgramCategory::Chakra).count(),
            2,
            "Vol. 21 Chakra"
        );
        assert_eq!(
            v21.iter().filter(|p| p.category == ProgramCategory::Health).count(),
            1,
            "Vol. 21 Health"
        );
        assert_eq!(
            v21.iter().filter(|p| p.category == ProgramCategory::DigitalDetox).count(),
            2,
            "Vol. 21 DigitalDetox"
        );
        assert_eq!(
            v21.iter().filter(|p| p.category == ProgramCategory::Therapy).count(),
            1,
            "Vol. 21 Therapy"
        );
        let v22 = crate::presets_unique_v22::unique_architectures_presets_v22();
        assert_eq!(v22.len(), 36, "Vol. 22 Unheard Worlds, Dream Logic, Time Instruments & Rare Spaces");
        assert_eq!(
            v22.iter().filter(|p| p.category == ProgramCategory::Frontier).count(),
            3,
            "Vol. 22 Frontier"
        );
        assert_eq!(
            v22.iter().filter(|p| p.category == ProgramCategory::Goettlich).count(),
            3,
            "Vol. 22 Goettlich"
        );
        assert_eq!(
            v22.iter().filter(|p| p.category == ProgramCategory::AlteredStates).count(),
            3,
            "Vol. 22 AlteredStates"
        );
        assert_eq!(
            v22.iter().filter(|p| p.category == ProgramCategory::Chakra).count(),
            2,
            "Vol. 22 Chakra"
        );
        assert_eq!(
            v22.iter().filter(|p| p.category == ProgramCategory::Health).count(),
            1,
            "Vol. 22 Health"
        );
        assert_eq!(
            v22.iter().filter(|p| p.category == ProgramCategory::DigitalDetox).count(),
            2,
            "Vol. 22 DigitalDetox"
        );
        assert_eq!(
            v22.iter().filter(|p| p.category == ProgramCategory::Therapy).count(),
            2,
            "Vol. 22 Therapy"
        );
        let v23 = crate::presets_unique_v23::unique_phenomena_presets_v23();
        assert_eq!(v23.len(), 38, "Vol. 23 Acoustic Myths, Illusions & Rare Transitions");
        assert_eq!(
            v23.iter().filter(|p| p.category == ProgramCategory::Frontier).count(),
            3,
            "Vol. 23 Frontier"
        );
        assert_eq!(
            v23.iter().filter(|p| p.category == ProgramCategory::Goettlich).count(),
            3,
            "Vol. 23 Goettlich"
        );
        assert_eq!(
            v23.iter().filter(|p| p.category == ProgramCategory::AlteredStates).count(),
            3,
            "Vol. 23 AlteredStates"
        );
        assert_eq!(
            v23.iter().filter(|p| p.category == ProgramCategory::Chakra).count(),
            2,
            "Vol. 23 Chakra"
        );
        assert_eq!(
            v23.iter().filter(|p| p.category == ProgramCategory::Health).count(),
            2,
            "Vol. 23 Health"
        );
        assert_eq!(
            v23.iter().filter(|p| p.category == ProgramCategory::DigitalDetox).count(),
            2,
            "Vol. 23 DigitalDetox"
        );
        assert_eq!(
            v23.iter().filter(|p| p.category == ProgramCategory::Therapy).count(),
            2,
            "Vol. 23 Therapy"
        );
        let v24 = crate::presets_unique_v24::unique_worlds_presets_v24();
        assert_eq!(v24.len(), 40, "Vol. 24 Forgotten Workshops, Celestial Mechanics & Abyss Choirs");
        assert_eq!(
            v24.iter().filter(|p| p.category == ProgramCategory::Frontier).count(),
            3,
            "Vol. 24 Frontier"
        );
        assert_eq!(
            v24.iter().filter(|p| p.category == ProgramCategory::Goettlich).count(),
            3,
            "Vol. 24 Goettlich"
        );
        assert_eq!(
            v24.iter().filter(|p| p.category == ProgramCategory::AlteredStates).count(),
            3,
            "Vol. 24 AlteredStates"
        );
        assert_eq!(
            v24.iter().filter(|p| p.category == ProgramCategory::Chakra).count(),
            2,
            "Vol. 24 Chakra"
        );
        assert_eq!(
            v24.iter().filter(|p| p.category == ProgramCategory::Health).count(),
            2,
            "Vol. 24 Health"
        );
        assert_eq!(
            v24.iter().filter(|p| p.category == ProgramCategory::DigitalDetox).count(),
            2,
            "Vol. 24 DigitalDetox"
        );
        assert_eq!(
            v24.iter().filter(|p| p.category == ProgramCategory::Therapy).count(),
            2,
            "Vol. 24 Therapy"
        );
        assert_eq!(
            v24.iter().filter(|p| p.category == ProgramCategory::Executive).count(),
            1,
            "Vol. 24 Executive"
        );
        let v25 = crate::presets_unique_v25::unique_milestones_presets_v25();
        assert_eq!(v25.len(), 50, "Vol. 25 Jubilee Edition 800");
        assert_eq!(
            v25.iter().filter(|p| p.category == ProgramCategory::Frontier).count(),
            3,
            "Vol. 25 Frontier"
        );
        assert_eq!(
            v25.iter().filter(|p| p.category == ProgramCategory::Goettlich).count(),
            4,
            "Vol. 25 Goettlich"
        );
        assert_eq!(
            v25.iter().filter(|p| p.category == ProgramCategory::AlteredStates).count(),
            3,
            "Vol. 25 AlteredStates"
        );
        assert_eq!(
            v25.iter().filter(|p| p.category == ProgramCategory::Chakra).count(),
            3,
            "Vol. 25 Chakra"
        );
        assert_eq!(
            v25.iter().filter(|p| p.category == ProgramCategory::Health).count(),
            3,
            "Vol. 25 Health"
        );
        assert_eq!(
            v25.iter().filter(|p| p.category == ProgramCategory::DigitalDetox).count(),
            2,
            "Vol. 25 DigitalDetox"
        );
        assert_eq!(
            v25.iter().filter(|p| p.category == ProgramCategory::Therapy).count(),
            3,
            "Vol. 25 Therapy"
        );
        assert_eq!(
            v25.iter().filter(|p| p.category == ProgramCategory::Executive).count(),
            2,
            "Vol. 25 Executive"
        );
        assert_eq!(
            builtin_programs().len()
                - packs.len()
                - v3.len()
                - v4.len()
                - v5.len()
                - v6.len()
                - hermetic.len()
                - v7.len()
                - v8.len()
                - v9.len()
                - v10.len()
                - v11.len()
                - v12.len()
                - v13.len()
                - v14.len()
                - v15.len()
                - v16.len()
                - v17.len()
                - v18.len()
                - v19.len()
                - v20.len()
                - v21.len()
                - v22.len()
                - v23.len()
                - v24.len()
                - v25.len(),
            26,
            "klassische Programme"
        );
    }

    /// Die sechs hermetischen Presets: Kennung, Dauer, Sphäre, Phasenzahl und englische Texte.
    #[test]
    fn hermetische_sechs_sind_eingebaut_und_vollstaendig() {
        let herm: Vec<BrainwavePreset> = builtin_programs()
            .into_iter()
            .filter(|p| p.id.starts_with("hermetic_"))
            .collect();
        assert_eq!(herm.len(), 6, "hermetische Presets");
        let erwartet = [
            ("hermetic_stille_des_akasha", 40u32, 11u8, 4usize),
            ("hermetic_kosmische_sprache", 35, 3, 3),
            ("hermetic_tetrapolarer_magnet", 30, 1, 3),
            ("hermetic_lockerung_der_matrizen", 40, 5, 4),
            ("hermetic_theta_gamma_gnosis", 45, 31, 4),
            ("hermetic_smaragden_alchemie", 30, 18, 3),
        ];
        for (p, (id, minuten, sphaere, phasen)) in herm.iter().zip(erwartet.iter()) {
            assert_eq!(p.id, *id);
            let summe: u32 = p.stages.iter().map(|s| s.minutes).sum();
            assert_eq!(summe, *minuten, "Dauer bei {}", p.id);
            assert_eq!(p.sphere_v6, *sphaere, "Sphäre bei {}", p.id);
            assert_eq!(p.stages.len(), *phasen, "Phasenzahl bei {}", p.id);
            assert!(
                !p.name_en.is_empty() && !p.description_en.is_empty(),
                "englischer Text fehlt bei {}",
                p.id
            );
            assert!(
                p.stages.iter().all(|s| !s.label_en.is_empty()),
                "englisches Phasenlabel fehlt bei {}",
                p.id
            );
        }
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
