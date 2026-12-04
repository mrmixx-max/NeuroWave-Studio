//! Die 26 eingebauten Multi-Phasen-Programme (1:1 aus der Android-App uebernommen).

use crate::model::{
    AmbientScene, BrainwavePreset, EntrainmentMode, FrequencyStage, ProgramCategory,
};

fn st(label: &str, min: u32, s: f32, e: f32, c: f32, duty: f32) -> FrequencyStage {
    FrequencyStage::new(label, min, s, e, c, duty)
}

fn p(
    id: &str,
    name: &str,
    category: ProgramCategory,
    mode: EntrainmentMode,
    ambient: AmbientScene,
    description: &str,
    stages: Vec<FrequencyStage>,
) -> BrainwavePreset {
    BrainwavePreset {
        id: id.to_string(),
        name: name.to_string(),
        category,
        description: description.to_string(),
        mode,
        stages,
        ambient,
    }
}

use AmbientScene as A;
use EntrainmentMode as M;
use ProgramCategory as C;

pub fn builtin_programs() -> Vec<BrainwavePreset> {
    vec![
        // ================================================================
        // 1. EXECUTIVE FOCUS (5)
        // ================================================================
        p(
            "prog_exec_deep_work",
            "Deep Work Laser",
            C::Executive,
            M::Isochronic,
            A::PinkNoise,
            "Konzentriertes, tiefes Arbeiten ohne Nervositaet im SMR/Low-Beta-Bereich (14-16 Hz) mit sanftem Einstieg und ruhigem Ausklang.",
            vec![
                st("Fokus-Einstieg", 5, 11.0, 14.0, 280.0, 0.50),
                st("SMR Deep-Work Kern", 35, 14.0, 16.0, 300.0, 0.48),
                st("Klarer Ausklang", 5, 16.0, 12.0, 280.0, 0.52),
            ],
        ),
        p(
            "prog_exec_decisions",
            "Executive Entscheidungsstaerke",
            C::Executive,
            M::Hybrid,
            A::CelestialPad,
            "Analytische Schaerfe bei 18 Hz Beta kombiniert mit ruhiger 10 Hz Alpha-Stabilisierung fuer souveraene strategische Entscheidungen.",
            vec![
                st("Alpha-Zentrierung", 5, 10.0, 10.0, 256.0, 0.55),
                st("Beta-Analyse", 15, 14.0, 18.0, 320.0, 0.46),
                st("Alpha-Stabilisierung", 5, 18.0, 10.0, 256.0, 0.55),
            ],
        ),
        p(
            "prog_exec_negotiation",
            "Verhandlungs-Ruhe & Praesenz",
            C::Executive,
            M::Binaural,
            A::Ocean,
            "Gezielter Stressabbau und ruhige Ausstrahlung bei 10,5 Hz Alpha vor wichtigen Meetings, Pitches oder Verhandlungen.",
            vec![
                st("Puls beruhigen", 5, 13.5, 10.5, 256.0, 0.50),
                st("Souveraene Alpha-Praesenz", 15, 10.5, 10.5, 256.0, 0.50),
            ],
        ),
        p(
            "prog_exec_power_nap",
            "20-Minuten-Business-Power-Nap",
            C::Executive,
            M::Binaural,
            A::Rain,
            "Effizienter Mittags-Reset: Rampe von 12 Hz hinab ins erholsame 4,5 Hz Theta mit anschliessendem frischem Wecken auf 15 Hz.",
            vec![
                st("Sanftes Abschalten", 5, 12.0, 4.5, 200.0, 0.50),
                st("Tiefen-Theta Regeneration", 10, 4.5, 4.5, 174.0, 0.50),
                st("Frisches Aufwachen", 5, 4.5, 15.0, 280.0, 0.50),
            ],
        ),
        p(
            "prog_exec_decompression",
            "Feierabend-Decompression",
            C::Executive,
            M::Binaural,
            A::Fire,
            "Loest den Druck des Arbeitstages in 15 Minuten: fliessende Rampe von aktivem 18 Hz Beta in entspanntes 8 Hz Alpha.",
            vec![
                st("Anspannung loslassen", 8, 18.0, 10.0, 240.0, 0.50),
                st("Abendruhe Alpha", 7, 10.0, 8.0, 210.0, 0.50),
            ],
        ),
        // ================================================================
        // 2. KOGNITION (4)
        // ================================================================
        p(
            "prog_cog_gamma_peak",
            "Gamma Peak Cognition",
            C::Cognition,
            M::Hybrid,
            A::PinkNoise,
            "Maximale mentale Klarheit, schnelle Informationsverarbeitung und neuronale Kohaerenz durch praezise 40 Hz Gamma-Stimulation.",
            vec![
                st("Wache Vorbereitung", 4, 16.0, 32.0, 360.0, 0.50),
                st("40 Hz Gamma-Synthese", 22, 40.0, 40.0, 432.0, 0.45),
                st("Integration", 4, 40.0, 14.0, 320.0, 0.52),
            ],
        ),
        p(
            "prog_cog_super_learning",
            "Super-Learning & Gedaechtnis",
            C::Cognition,
            M::Binaural,
            A::AetherHarp,
            "Die klassische Alpha-Theta-Bruecke (7,83-10 Hz) fuer muehelose Aufnahmefaehigkeit, Vokabellernen und langfristige Speicherung.",
            vec![
                st("Entspannte Offenheit", 8, 11.0, 10.0, 256.0, 0.50),
                st("Alpha-Theta Gedaechtnisbruecke", 24, 10.0, 7.83, 220.0, 0.50),
                st("Wissens-Verankerung", 8, 7.83, 10.0, 256.0, 0.50),
            ],
        ),
        p(
            "prog_cog_analytical",
            "Analytisches Problemloesen",
            C::Cognition,
            M::Isochronic,
            A::CelestialPad,
            "Systematische Leistungssteigerung von 15 Hz auf 20 Hz Beta fuer Coding, Mathematik, Recherche und komplexe Strukturen.",
            vec![
                st("Struktur-Aufbau", 7, 13.0, 15.0, 300.0, 0.50),
                st("Logik-Peak", 23, 15.0, 20.0, 340.0, 0.45),
                st("Kognitive Erdung", 5, 20.0, 14.0, 288.0, 0.52),
            ],
        ),
        p(
            "prog_cog_creative_flow",
            "Kreativer Durchbruch & Flow",
            C::Cognition,
            M::Binaural,
            A::AetherHarp,
            "Oeffnet intuitive Ideenraeume im 6,5 Hz Theta und ueberfuehrt Inspirationen sanft in umsetzbaren 10 Hz Alpha-Flow.",
            vec![
                st("Ideen-Tiefe (Theta)", 12, 9.0, 6.5, 216.0, 0.50),
                st("Schoepferische Vision", 8, 6.5, 6.5, 216.0, 0.50),
                st("Gestaltungs-Flow (Alpha)", 10, 6.5, 10.0, 256.0, 0.50),
            ],
        ),
        // ================================================================
        // 3. ENERGIE (4)
        // ================================================================
        p(
            "prog_energy_espresso",
            "Digitaler Espresso / Wachmacher",
            C::Energy,
            M::Isochronic,
            A::PinkNoise,
            "Koffeinfreier Energieschub in 15 Minuten: dynamische Rampe von 10 Hz Alpha auf belebendes 20 Hz High-Beta.",
            vec![
                st("Aufsteigender Impuls", 5, 10.0, 16.0, 300.0, 0.45),
                st("High-Beta Wachheit", 10, 16.0, 20.0, 360.0, 0.42),
            ],
        ),
        p(
            "prog_energy_morning",
            "Morgen-Aktivierung & Tatkraft",
            C::Energy,
            M::Isochronic,
            A::Wind,
            "Klarer, positiver Start in den Tag mit rhythmischen Isochron-Pulsen von 14 Hz auf 18 Hz fuer sofortige Handlungsbereitschaft.",
            vec![
                st("Sanftes Erwachen", 6, 10.0, 14.0, 285.0, 0.50),
                st("Tatkraft & Schwung", 14, 14.0, 18.0, 340.0, 0.46),
            ],
        ),
        p(
            "prog_energy_afternoon",
            "Nachmittagstief-Killer",
            C::Energy,
            M::Monaural,
            A::None,
            "Vertreibt Muedigkeit nach dem Mittagessen mit einem direkten, klaren 16 Hz Beta-Boost.",
            vec![
                st("Aktivierung", 4, 12.0, 16.0, 310.0, 0.50),
                st("16 Hz Beta-Boost", 11, 16.0, 16.0, 330.0, 0.50),
            ],
        ),
        p(
            "prog_energy_sport",
            "Sport & Ausdauer-Drive",
            C::Energy,
            M::Isochronic,
            A::HarmonicDrone,
            "Antreibender 22 Hz Beta-Puls mit kraftvollem isochronem Rhythmus fuer Workout, Laufen und maximale Motivation.",
            vec![
                st("Warm-Up Drive", 5, 14.0, 19.0, 340.0, 0.45),
                st("Peak Performance", 20, 22.0, 22.0, 396.0, 0.40),
                st("Cool-Down Balance", 5, 22.0, 12.0, 285.0, 0.52),
            ],
        ),
        // ================================================================
        // 4. MEDITATION (4)
        // ================================================================
        p(
            "prog_med_schumann",
            "Schumann-Resonanz Erdung",
            C::Meditation,
            M::Binaural,
            A::TempleBowls,
            "Die klassische 7,83 Hz Erdfrequenz nach LunarSight auf warmem 136,1 Hz Om-Traeger fuer tiefe Erdung und Regeneration.",
            vec![
                st("Ankommen", 5, 10.0, 7.83, 136.1, 0.50),
                st("7,83 Hz Erdfrequenz", 25, 7.83, 7.83, 136.1, 0.50),
            ],
        ),
        p(
            "prog_med_zen",
            "Tiefe Zen-Meditation",
            C::Meditation,
            M::Binaural,
            A::TempleBowls,
            "45-minuetige gefuehrte Stille: behutsame Rampe von 10 Hz Alpha hinab in weites 5,5 Hz Theta und ruhige Rueckkehr.",
            vec![
                st("Geist sammeln (Alpha)", 10, 10.0, 7.5, 192.0, 0.50),
                st("Tiefen-Theta Stille", 28, 7.5, 5.5, 174.0, 0.50),
                st("Sanfte Rueckkehr", 7, 5.5, 9.0, 200.0, 0.50),
            ],
        ),
        p(
            "prog_med_mindfulness",
            "Achtsamkeit & Atem-Fokus",
            C::Meditation,
            M::Bilateral,
            A::Ocean,
            "Klares, praesentes 8,5 Hz Alpha-Feld zur Begleitung von Atemmeditation, Body-Scan und bewusster Gegenwaertigkeit.",
            vec![
                st("Atem-Zentrierung", 4, 10.5, 8.5, 256.0, 0.50),
                st("Stille Praesenz", 16, 8.5, 8.5, 256.0, 0.50),
            ],
        ),
        p(
            "prog_med_lucid_dream",
            "Luzides Traeumen / Traum-Induktion",
            C::Meditation,
            M::Hybrid,
            A::CelestialPad,
            "60-Minuten-Traumreise: sanfter Abstieg von 8 Hz auf 4 Hz Theta mit dezenten 40-Hz-Gamma-Klarheitsimpulsen in der REM-Phase.",
            vec![
                st("Hypnagoger Uebergang", 12, 8.0, 5.5, 210.0, 0.55),
                st("Tiefen-Theta Traumtor", 18, 5.5, 4.0, 180.0, 0.58),
                st("Luzide 40 Hz Gamma-Impulse", 20, 4.5, 4.5, 200.0, 0.55).with_gamma(),
                st("Traum-Erinnerung", 10, 4.5, 7.0, 210.0, 0.55),
            ],
        ),
        // ================================================================
        // 5. SCHLAF (4)
        // ================================================================
        p(
            "prog_sleep_gentle",
            "Sanftes Einschlafen",
            C::Sleep,
            M::Binaural,
            A::Ocean,
            "Begleitet das Gehirn natuerlich in den Schlaf: stufenlose Rampe von 12 Hz Alpha ueber 6 Hz Theta in ruhiges 2 Hz Delta.",
            vec![
                st("Abend-Entspannung (Alpha)", 10, 12.0, 6.0, 192.0, 0.50),
                st("Einschlaf-Schwelle (Theta)", 15, 6.0, 3.0, 160.0, 0.50),
                st("Tiefschlaf-Uebergang (Delta)", 20, 3.0, 2.0, 136.1, 0.50),
            ],
        ),
        p(
            "prog_sleep_deep_night",
            "Tiefschlaf-Durchschlafhilfe",
            C::Sleep,
            M::Binaural,
            A::BrownNoise,
            "90-Minuten-Vollzyklus bei 1,5-2,5 Hz Delta, eingebettet in samtiges dunkles Braunrauschen zur ruhigen Geraeuschmaskierung.",
            vec![
                st("Sanftes Absinken", 15, 4.5, 2.5, 150.0, 0.50),
                st("Tiefster Delta-Schlaf", 55, 2.5, 1.5, 128.0, 0.50),
                st("Stabile Nachtruhe", 20, 1.5, 2.0, 128.0, 0.50),
            ],
        ),
        p(
            "prog_sleep_body_regen",
            "Koerperliche Regeneration",
            C::Sleep,
            M::Binaural,
            A::HarmonicDrone,
            "Wohltuende 3,5 Hz Delta-Schwingung auf 174 Hz Erdungs-Traeger zur tiefen muskularen und vegetativen Erholung.",
            vec![
                st("Koerper-Entlastung", 8, 7.0, 3.5, 174.0, 0.50),
                st("3,5 Hz Tiefenregeneration", 27, 3.5, 3.5, 174.0, 0.50),
                st("Sanftes Ausklingen", 5, 3.5, 5.0, 174.0, 0.50),
            ],
        ),
        p(
            "prog_sleep_stop_overthinking",
            "Gedankenkarussell stoppen",
            C::Sleep,
            M::Hybrid,
            A::Rain,
            "Holt kreisende Gedanken sanft ab (14 Hz) und fuehrt sie in 25 Minuten zielgerichtet in stille 4 Hz Theta-Ruhe.",
            vec![
                st("Gedanken abholen", 5, 14.0, 10.0, 220.0, 0.55),
                st("Geist entschleunigen", 10, 10.0, 6.0, 190.0, 0.58),
                st("Stille & Loslassen", 10, 6.0, 4.0, 160.0, 0.60),
            ],
        ),
        // ================================================================
        // 6. STIMMUNG & BALANCE (5)
        // ================================================================
        p(
            "prog_mood_antistress",
            "Anti-Stress & Cortisol-Reset",
            C::Mood,
            M::Binaural,
            A::Rain,
            "Beruhigt das Nervensystem mit weichen 9 Hz Alpha-Wellen und atmosphaerischem Sommernacht-Regen.",
            vec![
                st("Stress-Abbau", 6, 12.0, 9.0, 240.0, 0.50),
                st("9 Hz Nervensystem-Reset", 14, 9.0, 9.0, 240.0, 0.50),
            ],
        ),
        p(
            "prog_mood_confidence",
            "Selbstvertrauen & innere Ruhe",
            C::Mood,
            M::Binaural,
            A::CelestialPad,
            "Harmonische 10 Hz Alpha-Stabilitaet getragen von einem warmen Sphaerenklang-Pad fuer Gelassenheit und Zuversicht.",
            vec![
                st("Herzrhythmus-Ruhe", 5, 11.5, 10.0, 285.0, 0.50),
                st("10 Hz Innere Staerke", 15, 10.0, 10.0, 285.0, 0.50),
            ],
        ),
        p(
            "prog_mood_clear_head",
            "Kopf-Frei-Reset",
            C::Mood,
            M::Binaural,
            A::Wind,
            "Kurzer 15-Minuten-Neustart zwischen zwei Terminen: startet erdend bei 7,83 Hz und hebt dich frisch auf 11 Hz Alpha.",
            vec![
                st("Erdung (Schumann)", 7, 7.83, 7.83, 200.0, 0.50),
                st("Frische Klarheit", 8, 7.83, 11.0, 256.0, 0.50),
            ],
        ),
        p(
            "prog_mood_heart_528",
            "Herz-Kohaerenz (528 Hz Solfeggio)",
            C::Mood,
            M::Bilateral,
            A::AetherHarp,
            "Strahlender 528 Hz Solfeggio-Traeger gepaart mit 10,5 Hz Alpha und sanfter Aether-Harfe fuer emotionale Ausgeglichenheit.",
            vec![
                st("Weite & Waerme", 10, 9.0, 10.5, 528.0, 0.50),
                st("Harmonische Kohaerenz", 15, 10.5, 10.5, 528.0, 0.50),
            ],
        ),
        p(
            "prog_mood_evening_hearth",
            "Abend-Geborgenheit am Kamin",
            C::Mood,
            M::Binaural,
            A::Fire,
            "Sanftes Ausklingen am spaeten Abend mit 7,5 Hz Theta-Alpha-Uebergang und knisterndem Lagerfeuer.",
            vec![
                st("Waerme & Ruhe", 10, 9.5, 7.5, 174.0, 0.50),
                st("Tiefe Gelassenheit", 15, 7.5, 6.5, 174.0, 0.50),
            ],
        ),
    ]
}
