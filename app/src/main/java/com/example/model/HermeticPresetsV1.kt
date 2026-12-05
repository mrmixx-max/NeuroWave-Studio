package com.example.model

/**
 * Sechs hermetische Presets als eingebaute Bibliotheksprogramme (Spezifikation „Hermetische Sechs“).
 * Generiert aus NeuroWave-Hermetische-Presets-v1.json. Die Rust-Fassung presets_hermetic_v1.rs
 * wird aus derselben Quelle erzeugt und ist wertgleich.
 */
object HermeticPresetsV1 {
    val all: List<BrainwavePreset> = listOf(
        BrainwavePreset(
            id = "hermetic_stille_des_akasha",
            name = "Stille des Akasha",
            category = ProgramCategory.DEPTH,
            description = "Gedankenleere und magischer Trancezustand, 40 Minuten, binaural. Bitte geschlossene Over-Ear-Kopfhörer ohne Active Noise Cancelling verwenden. Sphäre: Krone der Einsamkeit 136 (136,1 Hz). Ambient-Pegel: -14 dB. Haltung: „Ich bin der Mittelpunkt meines Körpers, ein ruhiger Punkt jenseits von Raum und Zeit.“ Ziel: tägliche Gedankenleere-Praxis und bewusstes Eintreten in das Akasha-Prinzip. Für sehr Geübte kann Phase 3 alternativ auf 0,5 Hz (Epsilon) gesenkt werden.",
            nameEn = "Stillness of Akasha",
            descriptionEn = "Thoughtless stillness and a magical trance state, 40 minutes, binaural. Please use closed over-ear headphones without active noise cancelling. Sphere: Crown of Solitude 136 (136.1 Hz). Recommended ambient level: -14 dB. Stance: “I am the centre of my body, a still point beyond space and time.” Goal: a daily practice of mental stillness and the conscious entry into the principle of Akasha. For advanced practitioners, phase 3 can alternatively be lowered to 0.5 Hz (epsilon).",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("stille_des_akasha_1", "Reizreduktion & Brücke ins Unterbewusstsein", 10, 10.0f, 10.0f, 136.1f, 0.5f),
                FrequencyStage("stille_des_akasha_2", "Entkopplung des Alltagsbewusstseins", 12, 6.5f, 4.0f, 136.1f, 0.5f),
                FrequencyStage("stille_des_akasha_3", "Tiefe Akasha-Stille ohne Einschlafen", 12, 3.5f, 3.5f, 136.1f, 0.5f),
                FrequencyStage("stille_des_akasha_4", "Sanfte Schumann-Erdung & Rückkehr", 6, 7.83f, 10.0f, 136.1f, 0.5f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.0f,
            divineSphereIndex = 11
        ),
        BrainwavePreset(
            id = "hermetic_kosmische_sprache",
            name = "Kosmische Sprache",
            category = ProgramCategory.MEDITATION,
            description = "Quabbalistische Schöpfung und Laut-Meditation, 35 Minuten, kombiniert (binaurale Phasenverschiebung plus isochrone Pulse). Mit Kopfhörern hören. Sphäre: Diamant-Logos 741 (741 Hz). Ambient-Pegel: -14 dB. Haltung: „Der Laut ist keine akustische Schwingung, sondern eine schöpferische Ur-Vibration.“ Ziel: Arbeit mit quabbalistischen Formeln, Mantren und bewusster Realitätsgestaltung.",
            nameEn = "Cosmic Language",
            descriptionEn = "Qabbalistic creation and sound meditation, 35 minutes, combined (binaural phase shift plus isochronic pulses). Listen with headphones. Sphere: Diamond Logos 741 (741 Hz). Recommended ambient level: -14 dB. Stance: “The sound is not an acoustic vibration, but a creative primordial vibration.” Goal: working with Qabbalistic formulas, mantras and conscious shaping of reality.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("kosmische_sprache_1", "Hemisphären-Synchronisation & Eintritt in die Meditation", 10, 10.0f, 7.5f, 264.0f, 0.5f),
                FrequencyStage("kosmische_sprache_2", "Innere Führung, Intuition & quabbalistische Laut-Imagination", 15, 5.5f, 5.5f, 264.0f, 0.5f),
                FrequencyStage("kosmische_sprache_3", "Neuronale Kohärenz zwischen Kortex und Thalamus zur Versiegelung der Schöpfungsabsicht", 10, 40.0f, 40.0f, 264.0f, 0.5f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.0f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "hermetic_tetrapolarer_magnet",
            name = "Tetrapolarer Magnet",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Elementare Balance und Erdung, 30 Minuten, bilateral 3D (weiches Wandern zwischen links und rechts). Mit Kopfhörern hören. Sphäre: Astral-Schachbrett 432 (432 Hz). Ambient-Pegel: -13 dB. Haltung: „Ordnung beginnt im Gleichgewicht der inneren Kräfte.“ Ziel: tägliche Elementeharmonisierung, Ausgleich nach intensiver Energiearbeit und Erdung bei innerer Unruhe.",
            nameEn = "Tetrapolar Magnet",
            descriptionEn = "Elemental balance and grounding, 30 minutes, bilateral 3D (a soft wandering between left and right). Listen with headphones. Sphere: Astral Chessboard 432 (432 Hz). Recommended ambient level: -13 dB. Stance: “Order begins in the balance of the inner forces.” Goal: daily elemental harmonisation, balance after intense energy work and grounding in inner restlessness.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                FrequencyStage("tetrapolarer_magnet_1", "Zentrierung, mentale Stabilität & Struktur (Erde)", 10, 12.0f, 12.0f, 216.0f, 0.5f),
                FrequencyStage("tetrapolarer_magnet_2", "Tiefe Erdung & Ausgleich polarer Spannungen (Wasser/Feuer)", 12, 7.83f, 7.83f, 216.0f, 0.5f),
                FrequencyStage("tetrapolarer_magnet_3", "Herz-Kohärenz, Entspannung & Integration von Körper und Geist (Luft)", 8, 10.5f, 10.5f, 216.0f, 0.5f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.0f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "hermetic_lockerung_der_matrizen",
            name = "Lockerung der Matrizen",
            category = ProgramCategory.DEPTH,
            description = "Mentale und astrale Projektion, 40 Minuten, binaural. Mit Kopfhörern hören. Sphäre: Paradox-Äther 417 (417 Hz). Ambient-Pegel: -14 dB. Haltung: „Der Körper ruht; das Bewusstsein tritt frei durch die Schwelle.“ Ziel: gezielte Übungen zur Bewusstseinsversetzung, Mentalreisen und luzide Schwellenzustände.",
            nameEn = "Loosening of the Matrices",
            descriptionEn = "Mental and astral projection, 40 minutes, binaural. Listen with headphones. Sphere: Paradox Aether 417 (417 Hz). Recommended ambient level: -14 dB. Stance: “The body rests; consciousness passes freely through the threshold.” Goal: focused exercises for shifting consciousness, mental journeys and lucid threshold states.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("lockerung_der_matrizen_1", "Sanftes Loslassen des physischen Körpergefühls & Einstieg in die Projektionsschwelle", 10, 10.0f, 7.0f, 208.5f, 0.5f),
                FrequencyStage("lockerung_der_matrizen_2", "Zentrum für mentale und astrale Projektion sowie lebendige innere Bilder", 15, 6.3f, 6.3f, 208.5f, 0.5f),
                FrequencyStage("lockerung_der_matrizen_3", "Tiefe Entkopplung (Enkephalin-Bereich) bei wachem Geist", 10, 4.0f, 4.0f, 208.5f, 0.5f),
                FrequencyStage("lockerung_der_matrizen_4", "Sanfte Rückkehr & Re-Integration der Matrizen", 5, 8.5f, 12.0f, 208.5f, 0.5f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.0f,
            divineSphereIndex = 5
        ),
        BrainwavePreset(
            id = "hermetic_theta_gamma_gnosis",
            name = "Theta-Gamma-Gnosis",
            category = ProgramCategory.MEDITATION,
            description = "Neurognostische Synchronisation, 45 Minuten, kombiniert (binaurale Phasenverschiebung plus isochrone Pulse). Mit Kopfhörern hören. Sphäre: Kronen-Singularität 963 (963 Hz). Ambient-Pegel: -13 dB. Haltung: „Nicht greifen, sondern empfangen – in der Kohärenz öffnet sich das Tor.“ Ziel: tiefe Invokationen, Sigillen-Aufladung und transformative Bewusstseinsarbeit.",
            nameEn = "Theta-Gamma Gnosis",
            descriptionEn = "Neurognostic synchronisation, 45 minutes, combined (binaural phase shift plus isochronic pulses). Listen with headphones. Sphere: Crown Singularity 963 (963 Hz). Recommended ambient level: -13 dB. Stance: “Do not grasp, but receive – in coherence the gate opens.” Goal: deep invocations, sigil charging and transformative work on consciousness.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("theta_gamma_gnosis_1", "Langsames Absinken vom fokussierten Low-Beta in den tiefen Theta-Zustand", 12, 14.0f, 6.0f, 240.75f, 0.5f),
                FrequencyStage("theta_gamma_gnosis_2", "Symbolische Fokussierung & innere Aufladung", 15, 6.0f, 6.0f, 240.75f, 0.5f),
                FrequencyStage("theta_gamma_gnosis_3", "Höhepunkt der Synchronisation (Kohärenz-Schleuse / Gnosis)", 10, 40.0f, 40.0f, 240.75f, 0.5f),
                FrequencyStage("theta_gamma_gnosis_4", "Erdung & Integration des Erlebten", 8, 10.0f, 10.0f, 240.75f, 0.5f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.0f,
            divineSphereIndex = 31
        ),
        BrainwavePreset(
            id = "hermetic_smaragden_alchemie",
            name = "Smaragden-Alchemie",
            category = ProgramCategory.MOOD,
            description = "Wohlstands- und Transformations-Resonanz, 30 Minuten, monaural (auch ohne Kopfhörer nutzbar). Sphäre: Aura Solaris 528 (528 Hz). Ambient-Pegel: -13 dB. Haltung: „Fülle ist eine Ausrichtung, kein Kampf.“ Ziel: tägliche Manifestations-, Spiegel- und Fülle-Rituale.",
            nameEn = "Emerald Alchemy",
            descriptionEn = "Abundance and transformation resonance, 30 minutes, monaural (usable without headphones). Sphere: Aura Solaris 528 (528 Hz). Recommended ambient level: -13 dB. Stance: “Abundance is an alignment, not a struggle.” Goal: daily manifestation, mirror and abundance rituals.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                FrequencyStage("smaragden_alchemie_1", "Stabilisierung im Hier und Jetzt", 10, 7.83f, 7.83f, 264.0f, 0.5f),
                FrequencyStage("smaragden_alchemie_2", "Maximale Suggestibilität für die Visualisierung des gewünschten Zustands", 12, 6.5f, 6.5f, 264.0f, 0.5f),
                FrequencyStage("smaragden_alchemie_3", "Entspannter Optimismus & Verankerung", 8, 10.5f, 10.5f, 264.0f, 0.5f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.0f,
            divineSphereIndex = 18
        )
    )
}
