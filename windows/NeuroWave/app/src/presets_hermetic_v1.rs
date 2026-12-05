//! Sechs hermetische Presets als eingebaute Bibliotheksprogramme (Spezifikation „Hermetische Sechs“).
//! Generiert aus NeuroWave-Hermetische-Presets-v1.json; wertgleich zur Android-Fassung
//! (HermeticPresetsV1.kt). Nicht von Hand ändern, sondern aus der Quelle neu erzeugen.

use crate::model::{
    AmbientScene as A, BrainwavePreset, EntrainmentMode as M, FrequencyStage, ProgramCategory as C,
};

/// Die sechs hermetischen Presets in der Reihenfolge der Spezifikation.
pub fn hermetic_presets_v1() -> Vec<BrainwavePreset> {
    vec![
        BrainwavePreset {
            id: "hermetic_stille_des_akasha".to_string(),
            name: "Stille des Akasha".to_string(),
            name_en: "Stillness of Akasha".to_string(),
            category: C::Depth,
            description: "Gedankenleere und magischer Trancezustand, 40 Minuten, binaural. Bitte geschlossene Over-Ear-Kopfhörer ohne Active Noise Cancelling verwenden. Sphäre: Krone der Einsamkeit 136 (136,1 Hz). Ambient-Pegel: -14 dB. Haltung: „Ich bin der Mittelpunkt meines Körpers, ein ruhiger Punkt jenseits von Raum und Zeit.“ Ziel: tägliche Gedankenleere-Praxis und bewusstes Eintreten in das Akasha-Prinzip. Für sehr Geübte kann Phase 3 alternativ auf 0,5 Hz (Epsilon) gesenkt werden.".to_string(),
            description_en: "Thoughtless stillness and a magical trance state, 40 minutes, binaural. Please use closed over-ear headphones without active noise cancelling. Sphere: Crown of Solitude 136 (136.1 Hz). Recommended ambient level: -14 dB. Stance: “I am the centre of my body, a still point beyond space and time.” Goal: a daily practice of mental stillness and the conscious entry into the principle of Akasha. For advanced practitioners, phase 3 can alternatively be lowered to 0.5 Hz (epsilon).".to_string(),
            mode: M::Binaural,
            stages: vec![
                FrequencyStage::new("Reizreduktion & Brücke ins Unterbewusstsein", 10, 10.0, 10.0, 136.1, 0.5).en("Stimulus reduction & bridge into the subconscious"),
                FrequencyStage::new("Entkopplung des Alltagsbewusstseins", 12, 6.5, 4.0, 136.1, 0.5).en("Decoupling from everyday awareness"),
                FrequencyStage::new("Tiefe Akasha-Stille ohne Einschlafen", 12, 3.5, 3.5, 136.1, 0.5).en("Deep Akasha stillness without falling asleep"),
                FrequencyStage::new("Sanfte Schumann-Erdung & Rückkehr", 6, 7.83, 10.0, 136.1, 0.5).en("Gentle Schumann grounding & return"),
            ],
            ambient: A::Monochord,
            sphere_v5: 0,
            sphere_v6: 11,
        },
        BrainwavePreset {
            id: "hermetic_kosmische_sprache".to_string(),
            name: "Kosmische Sprache".to_string(),
            name_en: "Cosmic Language".to_string(),
            category: C::Meditation,
            description: "Quabbalistische Schöpfung und Laut-Meditation, 35 Minuten, kombiniert (binaurale Phasenverschiebung plus isochrone Pulse). Mit Kopfhörern hören. Sphäre: Diamant-Logos 741 (741 Hz). Ambient-Pegel: -14 dB. Haltung: „Der Laut ist keine akustische Schwingung, sondern eine schöpferische Ur-Vibration.“ Ziel: Arbeit mit quabbalistischen Formeln, Mantren und bewusster Realitätsgestaltung.".to_string(),
            description_en: "Qabbalistic creation and sound meditation, 35 minutes, combined (binaural phase shift plus isochronic pulses). Listen with headphones. Sphere: Diamond Logos 741 (741 Hz). Recommended ambient level: -14 dB. Stance: “The sound is not an acoustic vibration, but a creative primordial vibration.” Goal: working with Qabbalistic formulas, mantras and conscious shaping of reality.".to_string(),
            mode: M::Hybrid,
            stages: vec![
                FrequencyStage::new("Hemisphären-Synchronisation & Eintritt in die Meditation", 10, 10.0, 7.5, 264.0, 0.5).en("Hemisphere synchronisation & entry into meditation"),
                FrequencyStage::new("Innere Führung, Intuition & quabbalistische Laut-Imagination", 15, 5.5, 5.5, 264.0, 0.5).en("Inner guidance, intuition & Qabbalistic sound imagery"),
                FrequencyStage::new("Neuronale Kohärenz zwischen Kortex und Thalamus zur Versiegelung der Schöpfungsabsicht", 10, 40.0, 40.0, 264.0, 0.5).en("Neural coherence between cortex and thalamus to seal the creative intention"),
            ],
            ambient: A::Crystal,
            sphere_v5: 0,
            sphere_v6: 3,
        },
        BrainwavePreset {
            id: "hermetic_tetrapolarer_magnet".to_string(),
            name: "Tetrapolarer Magnet".to_string(),
            name_en: "Tetrapolar Magnet".to_string(),
            category: C::Equilibrium,
            description: "Elementare Balance und Erdung, 30 Minuten, bilateral 3D (weiches Wandern zwischen links und rechts). Mit Kopfhörern hören. Sphäre: Astral-Schachbrett 432 (432 Hz). Ambient-Pegel: -13 dB. Haltung: „Ordnung beginnt im Gleichgewicht der inneren Kräfte.“ Ziel: tägliche Elementeharmonisierung, Ausgleich nach intensiver Energiearbeit und Erdung bei innerer Unruhe.".to_string(),
            description_en: "Elemental balance and grounding, 30 minutes, bilateral 3D (a soft wandering between left and right). Listen with headphones. Sphere: Astral Chessboard 432 (432 Hz). Recommended ambient level: -13 dB. Stance: “Order begins in the balance of the inner forces.” Goal: daily elemental harmonisation, balance after intense energy work and grounding in inner restlessness.".to_string(),
            mode: M::Bilateral,
            stages: vec![
                FrequencyStage::new("Zentrierung, mentale Stabilität & Struktur (Erde)", 10, 12.0, 12.0, 216.0, 0.5).en("Centring, mental stability & structure (earth)"),
                FrequencyStage::new("Tiefe Erdung & Ausgleich polarer Spannungen (Wasser/Feuer)", 12, 7.83, 7.83, 216.0, 0.5).en("Deep grounding & balancing polar tensions (water/fire)"),
                FrequencyStage::new("Herz-Kohärenz, Entspannung & Integration von Körper und Geist (Luft)", 8, 10.5, 10.5, 216.0, 0.5).en("Heart coherence, relaxation & integration of body and mind (air)"),
            ],
            ambient: A::HarmonicDrone,
            sphere_v5: 0,
            sphere_v6: 1,
        },
        BrainwavePreset {
            id: "hermetic_lockerung_der_matrizen".to_string(),
            name: "Lockerung der Matrizen".to_string(),
            name_en: "Loosening of the Matrices".to_string(),
            category: C::Depth,
            description: "Mentale und astrale Projektion, 40 Minuten, binaural. Mit Kopfhörern hören. Sphäre: Paradox-Äther 417 (417 Hz). Ambient-Pegel: -14 dB. Haltung: „Der Körper ruht; das Bewusstsein tritt frei durch die Schwelle.“ Ziel: gezielte Übungen zur Bewusstseinsversetzung, Mentalreisen und luzide Schwellenzustände.".to_string(),
            description_en: "Mental and astral projection, 40 minutes, binaural. Listen with headphones. Sphere: Paradox Aether 417 (417 Hz). Recommended ambient level: -14 dB. Stance: “The body rests; consciousness passes freely through the threshold.” Goal: focused exercises for shifting consciousness, mental journeys and lucid threshold states.".to_string(),
            mode: M::Binaural,
            stages: vec![
                FrequencyStage::new("Sanftes Loslassen des physischen Körpergefühls & Einstieg in die Projektionsschwelle", 10, 10.0, 7.0, 208.5, 0.5).en("Gently letting go of the physical body sense & entry into the projection threshold"),
                FrequencyStage::new("Zentrum für mentale und astrale Projektion sowie lebendige innere Bilder", 15, 6.3, 6.3, 208.5, 0.5).en("Centre for mental and astral projection and vivid inner imagery"),
                FrequencyStage::new("Tiefe Entkopplung (Enkephalin-Bereich) bei wachem Geist", 10, 4.0, 4.0, 208.5, 0.5).en("Deep decoupling (enkephalin range) with a clear mind"),
                FrequencyStage::new("Sanfte Rückkehr & Re-Integration der Matrizen", 5, 8.5, 12.0, 208.5, 0.5).en("Gentle return & re-integration of the matrices"),
            ],
            ambient: A::SpaceDrone,
            sphere_v5: 0,
            sphere_v6: 5,
        },
        BrainwavePreset {
            id: "hermetic_theta_gamma_gnosis".to_string(),
            name: "Theta-Gamma-Gnosis".to_string(),
            name_en: "Theta-Gamma Gnosis".to_string(),
            category: C::Meditation,
            description: "Neurognostische Synchronisation, 45 Minuten, kombiniert (binaurale Phasenverschiebung plus isochrone Pulse). Mit Kopfhörern hören. Sphäre: Kronen-Singularität 963 (963 Hz). Ambient-Pegel: -13 dB. Haltung: „Nicht greifen, sondern empfangen – in der Kohärenz öffnet sich das Tor.“ Ziel: tiefe Invokationen, Sigillen-Aufladung und transformative Bewusstseinsarbeit.".to_string(),
            description_en: "Neurognostic synchronisation, 45 minutes, combined (binaural phase shift plus isochronic pulses). Listen with headphones. Sphere: Crown Singularity 963 (963 Hz). Recommended ambient level: -13 dB. Stance: “Do not grasp, but receive – in coherence the gate opens.” Goal: deep invocations, sigil charging and transformative work on consciousness.".to_string(),
            mode: M::Hybrid,
            stages: vec![
                FrequencyStage::new("Langsames Absinken vom fokussierten Low-Beta in den tiefen Theta-Zustand", 12, 14.0, 6.0, 240.75, 0.5).en("Slow descent from focused low beta into the deep theta state"),
                FrequencyStage::new("Symbolische Fokussierung & innere Aufladung", 15, 6.0, 6.0, 240.75, 0.5).en("Symbolic focus & inner charging"),
                FrequencyStage::new("Höhepunkt der Synchronisation (Kohärenz-Schleuse / Gnosis)", 10, 40.0, 40.0, 240.75, 0.5).en("Peak of synchronisation (coherence lock / gnosis)"),
                FrequencyStage::new("Erdung & Integration des Erlebten", 8, 10.0, 10.0, 240.75, 0.5).en("Grounding & integration of the experience"),
            ],
            ambient: A::CathedralOrgan,
            sphere_v5: 0,
            sphere_v6: 31,
        },
        BrainwavePreset {
            id: "hermetic_smaragden_alchemie".to_string(),
            name: "Smaragden-Alchemie".to_string(),
            name_en: "Emerald Alchemy".to_string(),
            category: C::Mood,
            description: "Wohlstands- und Transformations-Resonanz, 30 Minuten, monaural (auch ohne Kopfhörer nutzbar). Sphäre: Aura Solaris 528 (528 Hz). Ambient-Pegel: -13 dB. Haltung: „Fülle ist eine Ausrichtung, kein Kampf.“ Ziel: tägliche Manifestations-, Spiegel- und Fülle-Rituale.".to_string(),
            description_en: "Abundance and transformation resonance, 30 minutes, monaural (usable without headphones). Sphere: Aura Solaris 528 (528 Hz). Recommended ambient level: -13 dB. Stance: “Abundance is an alignment, not a struggle.” Goal: daily manifestation, mirror and abundance rituals.".to_string(),
            mode: M::Monaural,
            stages: vec![
                FrequencyStage::new("Stabilisierung im Hier und Jetzt", 10, 7.83, 7.83, 264.0, 0.5).en("Stabilisation in the here and now"),
                FrequencyStage::new("Maximale Suggestibilität für die Visualisierung des gewünschten Zustands", 12, 6.5, 6.5, 264.0, 0.5).en("Maximum suggestibility for visualising the desired state"),
                FrequencyStage::new("Entspannter Optimismus & Verankerung", 8, 10.5, 10.5, 264.0, 0.5).en("Relaxed optimism & anchoring"),
            ],
            ambient: A::CelestialPad,
            sphere_v5: 0,
            sphere_v6: 18,
        },
    ]
}
