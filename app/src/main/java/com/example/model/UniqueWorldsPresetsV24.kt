package com.example.model

/**
 * Vol. 24 — Vergessene Werkstätten, Himmelsmechanik, Tiefsee-Chöre & Kinetische Stille (40 Programme):
 *   A. Vergessene Werkstätten & Feinmechanik (7 — FOCUS 2, CREATIVITY 1, LEARNING 1, EXECUTIVE 1, FLOW 1, COGNITION 1)
 *   B. Himmelsmechanik & Kosmische Uhrwerke (7 — EQUILIBRIUM 1, DEPTH 1, ENERGY 2, FRONTIER 1, CREATIVITY 1, MEDITATION 1)
 *   C. Tiefsee-Chöre, Eishöhlen & Stille Biome (7 — DEPTH 1, DIGITAL_DETOX 2, HEALTH 2, SLEEP 2)
 *   D. Kognitive Paradoxien & Geistes-Labore (6 — LEARNING 1, COGNITION 1, FRONTIER 2, LEADERSHIP 1, SOVEREIGN 1)
 *   E. Seelische Feinabstimmung, Klang-Chöre & Innere Heilung (7 — THERAPIE 2, ALCHEMIE 3, CHAKRA 2)
 *   F. Kinetische Stille, Lebensfreude & Seltene Kathedralen (6 — MOOD 2, GOETTLICH 3, MEDITATION 1)
 *
 * Alle 21 Kategorien erweitert — Meilenstein: 710 + 40 = 750 eingebaute Mehrphasen-Programme,
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_unique_v24.rs`.
 */
object UniqueWorldsPresetsV24 {

    private fun stage(
        id: String,
        label: String,
        minutes: Int,
        startHz: Float,
        endHz: Float,
        carrierHz: Float,
        duty: Float = 0.50f,
        gamma: Boolean = false
    ) = FrequencyStage(
        id = id,
        label = label,
        durationMinutes = minutes,
        startBeatHz = startHz,
        endBeatHz = endHz,
        carrierHz = carrierHz,
        isochronicDutyCycle = duty,
        gammaPulseOverlay = gamma
    )

    val all: List<BrainwavePreset> = listOf(
        // =========================================================================
        // A. VERGESSENE WERKSTÄTTEN & FEINMECHANIK — 7 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v24_uq_astrolabium_messing",
            name = "Astrolabium aus Messing · Himmelszirkel",
            nameEn = "Brass Astrolabe · Celestial Compass",
            category = ProgramCategory.FOCUS,
            description = "Präzisionsfokus wie beim Kalibrieren alter Sternscheiben: Diamant-Logos (741 Hz) führt isochron über 13,5, 16,2 und 14,8 Hz zu ruhiger, messerscharfer Geometrie im Geist.",
            descriptionEn = "Precision focus like calibrating antique star discs: Diamond Logos (741 Hz) moves isochronically across 13.5, 16.2 and 14.8 Hz into calm, razor-sharp mental geometry.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v24_am_1", "Sternscheibe richten", 5, 11.5f, 13.5f, 370.5f, 0.48f),
                stage("v24_am_2", "Winkel vermessen (16,2 Hz)", 12, 13.5f, 16.2f, 370.5f, 0.45f),
                stage("v24_am_3", "Horizont prüfen (14,8 Hz)", 8, 16.2f, 14.8f, 370.5f, 0.47f),
                stage("v24_am_4", "Klare Peilung (12 Hz)", 5, 14.8f, 12.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v24_uq_glasschmelze_venedig",
            name = "Glasbläserei von Murano · Flüssiges Licht",
            nameEn = "Murano Glass Furnace · Liquid Light",
            category = ProgramCategory.CREATIVITY,
            description = "Formendes Denken zwischen Hitze und Transparenz: Vulkan-Herz (174 Hz) schwingt bilateral über 11, 7,5 und 10,8 Hz für sinnliches Design, Bildhauerei und freie Formen.",
            descriptionEn = "Sculptural thinking between heat and clarity: Volcano Heart (174 Hz) pans bilaterally across 11, 7.5 and 10.8 Hz for tactile design, sculpture and free form.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v24_gv_1", "Ofenglut spüren", 5, 12.5f, 11.0f, 174.0f, 0.52f),
                stage("v24_gv_2", "Drehende Form (7,5 Hz)", 10, 11.0f, 7.5f, 174.0f, 0.54f),
                stage("v24_gv_3", "Klares Blasen (9,6 Hz)", 8, 7.5f, 9.6f, 261.0f, 0.50f),
                stage("v24_gv_4", "Kühlofen-Ruhe (10,8 Hz)", 5, 9.6f, 10.8f, 261.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 50
        ),
        BrainwavePreset(
            id = "v24_uq_scriptorium_tinte",
            name = "Scriptorium bei Kerzenschein · Ruhige Feder",
            nameEn = "Candlelit Scriptorium · Steady Quill",
            category = ProgramCategory.LEARNING,
            description = "Vertieftes Lesen, Exzerpieren und Einprägen ohne Hektik: Akasha-Archiv (528 Hz) legt 10,2 bis 7,83 Hz als stillen Teppich unter Texte, Quellen und Sprachen.",
            descriptionEn = "Deep reading, excerpting and memorization without haste: Akasha Archive (528 Hz) lays 10.2 down to 7.83 Hz like a quiet carpet beneath texts, sources and languages.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_st_1", "Pergament öffnen", 5, 12.0f, 10.2f, 264.0f, 0.52f),
                stage("v24_st_2", "Langsames Lesen (9 Hz)", 11, 10.2f, 9.0f, 264.0f, 0.54f),
                stage("v24_st_3", "Tiefe Abschrift (7,83 Hz)", 9, 9.0f, 7.83f, 264.0f, 0.54f),
                stage("v24_st_4", "Versiegeln (10,5 Hz)", 5, 7.83f, 10.5f, 264.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v24_uq_uhrmacher_hemmmung",
            name = "Ankerhemmung · Präzises Uhrwerk",
            nameEn = "Escapement · Precision Clockwork",
            category = ProgramCategory.EXECUTIVE,
            description = "Taktgenaues Entscheiden ohne Überdrehen: Schwert der Klarheit (528 Hz) taktet isochron bei 14,5, 17,5 und 13,0 Hz für Budgets, Zeitpläne und nüchterne Prioritäten.",
            descriptionEn = "Measured decision-making without overheating: Sword of Clarity (528 Hz) ticks isochronically at 14.5, 17.5 and 13.0 Hz for budgets, schedules and crisp priorities.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v24_uh_1", "Unruh zentrieren", 5, 12.0f, 14.5f, 264.0f, 0.48f),
                stage("v24_uh_2", "Feintakt-Entscheidung (17,5 Hz)", 12, 14.5f, 17.5f, 264.0f, 0.44f),
                stage("v24_uh_3", "Souveräne Ruhe (13 Hz)", 6, 17.5f, 13.0f, 264.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v24_uq_geigenbau_fichtenholz",
            name = "Geigenbau · Fichtenholz-Resonanz",
            nameEn = "Violin Maker's Spruce · Resonance Craft",
            category = ProgramCategory.FLOW,
            description = "Feinfühlige Hand-Auge-Abstimmung beim Hobeln, Zeichnen oder Musizieren: Genesis-Harfe (639 Hz) gleitet bilateral in ruhigen 9,2 bis 10,8 Hz Flow.",
            descriptionEn = "Delicate hand-eye attunement for carving, drawing or playing music: Genesis Harp (639 Hz) glides bilaterally into a calm 9.2 to 10.8 Hz flow.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v24_gf_1", "Maserung lesen", 5, 11.8f, 9.2f, 319.5f, 0.52f),
                stage("v24_gf_2", "Feine Resonanz (9,2 Hz)", 12, 9.2f, 10.2f, 319.5f, 0.50f),
                stage("v24_gf_3", "Stimmiger Ausklang (10,8 Hz)", 6, 10.2f, 10.8f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v24_uq_cartograph_seekarte",
            name = "Seekarten-Atelier · Tiefe & Kurs",
            nameEn = "Nautical Chart Atelier · Depth & Course",
            category = ProgramCategory.COGNITION,
            description = "Räumliches Gesamtdenken für komplexe Landkarten im Kopf: Astral-Schachbrett (432 Hz) verbindet 12,8, 16,8 und 9,6 Hz zu klarem Überblick.",
            descriptionEn = "Spatial systems thinking for complex mental maps: Astral Chessboard (432 Hz) links 12.8, 16.8 and 9.6 Hz into crisp overview.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v24_cs_1", "Kompass einrichten", 5, 11.0f, 12.8f, 216.0f, 0.50f),
                stage("v24_cs_2", "Tiefenlinien berechnen (16,8 Hz)", 10, 12.8f, 16.8f, 432.0f, 0.45f),
                stage("v24_cs_3", "Routen vergleichen (11,5 Hz)", 8, 16.8f, 11.5f, 216.0f, 0.48f),
                stage("v24_cs_4", "Klarer Kurs (9,6 Hz)", 5, 11.5f, 9.6f, 216.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v24_uq_buchdruck_bleisatz",
            name = "Bleisatz & Handpresse · Feste Ordnung",
            nameEn = "Lead Type & Hand Press · Solid Order",
            category = ProgramCategory.FOCUS,
            description = "Haptische Strenge für Korrekturlesen, Tabellen und strukturiertes Abarbeiten: Diamant-Bastion (174 Hz) treibt monaural ruhig durch 13, 15,5 und 12 Hz.",
            descriptionEn = "Tactile rigor for proofreading, tables and structured execution: Diamond Bastion (174 Hz) drives monaurally through 13, 15.5 and 12 Hz.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v24_bb_1", "Zeilen setzen (13 Hz)", 6, 11.5f, 13.0f, 174.0f, 0.50f),
                stage("v24_bb_2", "Sauberer Abdruck (15,5 Hz)", 14, 13.0f, 15.5f, 174.0f, 0.48f),
                stage("v24_bb_3", "Seitenruhe (12 Hz)", 5, 15.5f, 12.0f, 174.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 8
        ),

        // =========================================================================
        // B. HIMMELSMECHANIK & KOSMISCHE UHRWERKE — 7 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v24_uq_lagrange_gleichgewicht",
            name = "Lagrange-Punkt · Schwerkraft-Ruhe",
            nameEn = "Lagrange Point · Gravity Calm",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Der stille Gleichgewichtspunkt zwischen zwei Bahnen: Vakuum-Stille (741 Hz) senkt Unruhe auf sanfte 8,8, 7,83 und 9,2 Hz für neutrale Mitte.",
            descriptionEn = "The quiet balance point between two orbits: Vacuum Stillness (741 Hz) softens restlessness into gentle 8.8, 7.83 and 9.2 Hz centered neutrality.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_lg_1", "Kräfte ausgleichen", 5, 12.2f, 8.8f, 370.5f, 0.52f),
                stage("v24_lg_2", "Schwerelos verweilen (7,83 Hz)", 10, 8.8f, 7.83f, 185.25f, 0.54f),
                stage("v24_lg_3", "Feine Achse (8,4 Hz)", 8, 7.83f, 8.4f, 185.25f, 0.54f),
                stage("v24_lg_4", "Ruhiger Rückkehrpunkt (9,2 Hz)", 5, 8.4f, 9.2f, 370.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v24_uq_jupiter_sturmband",
            name = "Großer Roter Fleck · Zyklon-Tiefe",
            nameEn = "Great Red Spot · Cyclone Depth",
            category = ProgramCategory.DEPTH,
            description = "Uralte, träge Massen in ruhigem Drehstrom: Obsidian-Nebel (174 Hz) führt hybrid über 8,5, 5,2 und 3,4 Hz in majestätische innere Stille.",
            descriptionEn = "Ancient, slow masses in calm rotation: Obsidian Nebula (174 Hz) guides hybrid waves across 8.5, 5.2 and 3.4 Hz into majestic inner stillness.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v24_js_1", "Sturmrand betreten", 6, 10.0f, 8.5f, 174.0f, 0.54f),
                stage("v24_js_2", "Tiefe Rotation (5,2 Hz)", 11, 8.5f, 5.2f, 136.1f, 0.56f),
                stage("v24_js_3", "Stilles Auge (3,4 Hz)", 10, 5.2f, 3.4f, 136.1f, 0.58f),
                stage("v24_js_4", "Auftauchen (7,83 Hz)", 5, 3.4f, 7.83f, 174.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v24_uq_sonnenkorona_plasma",
            name = "Sonnenkorona · Plasma-Aufstieg",
            nameEn = "Solar Corona · Plasma Rise",
            category = ProgramCategory.ENERGY,
            description = "Warmer, klarer Schwung statt nervöser Hektik: Solar-Wind-Orbit (136 Hz) beschleunigt isochron von 12 über 18,5 bis auf strahlende 21 Hz.",
            descriptionEn = "Warm, lucid momentum without jitter: Solar Wind Orbit (136 Hz) accelerates isochronically from 12 through 18.5 up to bright 21 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v24_sp_1", "Korona erwärmen (12 → 16 Hz)", 5, 12.0f, 16.0f, 272.2f, 0.46f),
                stage("v24_sp_2", "Plasma-Schub (18,5 → 21 Hz)", 10, 18.5f, 21.0f, 272.2f, 0.42f),
                stage("v24_sp_3", "Klare Bahn halten (16 Hz)", 5, 21.0f, 16.0f, 272.2f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 47
        ),
        BrainwavePreset(
            id = "v24_uq_kometenschweif_eiskristall",
            name = "Kometenschweif · Eis & Licht",
            nameEn = "Comet Tail · Ice & Light",
            category = ProgramCategory.FRONTIER,
            description = "Kontrast zwischen kalter Klarheit und plötzlichem Leuchtspur-Moment: Komet (528 Hz) kombiniert 11,5 und 6,8 Hz Theta mit einem feinen 40-Hz-Gamma-Schweif.",
            descriptionEn = "Contrast between icy clarity and a sudden luminous trail: Comet (528 Hz) combines 11.5 and 6.8 Hz theta with a delicate 40 Hz gamma tail.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v24_ke_1", "Kälte-Fokus (11,5 Hz)", 5, 13.5f, 11.5f, 264.0f, 0.48f),
                stage("v24_ke_2", "Bahn-Stille (6,8 Hz)", 8, 11.5f, 6.8f, 264.0f, 0.52f),
                stage("v24_ke_3", "Lichtschweif (40 Hz)", 7, 6.8f, 9.5f, 528.0f, 0.44f, gamma = true),
                stage("v24_ke_4", "Klarer Orbit (12 Hz)", 5, 9.5f, 12.0f, 264.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.25f,
            droneSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v24_uq_doppelstern_tanz",
            name = "Doppelstern-Walzer · Zwei Ideen vereinen",
            nameEn = "Binary Star Waltz · Merging Two Ideas",
            category = ProgramCategory.CREATIVITY,
            description = "Zwei gegensätzliche Konzepte umkreisen einander, bis ein drittes entsteht: Andromeda (432 Hz) pendelt bilateral über 10,8, 7,2 und 12,4 Hz.",
            descriptionEn = "Two opposing concepts orbit each other until a third emerges: Andromeda (432 Hz) rocks bilaterally across 10.8, 7.2 and 12.4 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v24_dt_1", "Zwei Pole spüren", 5, 12.0f, 10.8f, 216.0f, 0.50f),
                stage("v24_dt_2", "Gemeinsamer Schwerpunkt (7,2 Hz)", 9, 10.8f, 7.2f, 216.0f, 0.52f),
                stage("v24_dt_3", "Bahnwechsel (12,4 Hz)", 8, 7.2f, 12.4f, 432.0f, 0.48f),
                stage("v24_dt_4", "Synthese-Glanz (9,8 Hz)", 5, 12.4f, 9.8f, 216.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 9
        ),
        BrainwavePreset(
            id = "v24_uq_saturnringe_kassini",
            name = "Cassini-Teilung · Ring-Resonanz",
            nameEn = "Cassini Division · Ring Resonance",
            category = ProgramCategory.MEDITATION,
            description = "Meditation in der schmalen Lücke zwischen zwei Gedanken: Monolith (852 Hz) öffnet binaural über 9,5, 6,2 und 4,8 Hz lautlose Weite.",
            descriptionEn = "Meditation inside the narrow gap between two thoughts: Monolith (852 Hz) opens binaural spaciousness across 9.5, 6.2 and 4.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_sr_1", "Äußerer Ring (9,5 Hz)", 6, 11.0f, 9.5f, 213.0f, 0.52f),
                stage("v24_sr_2", "Die schmale Lücke (6,2 Hz)", 10, 9.5f, 6.2f, 213.0f, 0.54f),
                stage("v24_sr_3", "Tiefe Pause (4,8 Hz)", 9, 6.2f, 4.8f, 213.0f, 0.56f),
                stage("v24_sr_4", "Leises Zurückkehren (8,5 Hz)", 5, 4.8f, 8.5f, 213.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v24_uq_perihel_sonnennaehe",
            name = "Perihel · Moment der höchsten Nähe",
            nameEn = "Perihelion · Closest Approach",
            category = ProgramCategory.ENERGY,
            description = "Für den Start großer Vorhaben mit klarer Beschleunigung: Aura Solaris (528 Hz) hebt die Kurve isochron von 13 über 19,5 Hz auf mutige Wachheit.",
            descriptionEn = "Built to launch major undertakings with clean acceleration: Aura Solaris (528 Hz) lifts the curve isochronically from 13 to 19.5 Hz courageous alertness.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v24_ps_1", "Anlauf (13 → 15,5 Hz)", 5, 13.0f, 15.5f, 264.0f, 0.46f),
                stage("v24_ps_2", "Sonnennähe (19,5 Hz)", 11, 15.5f, 19.5f, 528.0f, 0.42f),
                stage("v24_ps_3", "Zielstabilität (15 Hz)", 5, 19.5f, 15.0f, 264.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 18
        ),

        // =========================================================================
        // C. TIEFSEE-CHÖRE, EISHÖHLEN & STILLE BIOME — 7 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v24_uq_mariana_thermokline",
            name = "Thermokline · 1.000 Meter Tiefe",
            nameEn = "Thermocline · 1,000 Meters Deep",
            category = ProgramCategory.DEPTH,
            description = "Wo warmes Licht auf stilles, kaltes Tiefenwasser trifft: Atlantis-Tiefsee (174 Hz) gleitet über 8, 4,5 und 2,8 Hz lautlos hinab.",
            descriptionEn = "Where warm light meets silent, cold deep water: Atlantis Abyss (174 Hz) glides noiselessly down through 8, 4.5 and 2.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_mt_1", "Oberfläche verlassen", 6, 10.2f, 8.0f, 174.0f, 0.54f),
                stage("v24_mt_2", "Sprungschicht (4,5 Hz)", 10, 8.0f, 4.5f, 130.5f, 0.56f),
                stage("v24_mt_3", "Schwarzes Blau (2,8 Hz)", 10, 4.5f, 2.8f, 130.5f, 0.58f),
                stage("v24_mt_4", "Sanftes Auftauchen (7 Hz)", 6, 2.8f, 7.0f, 174.0f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 42
        ),
        BrainwavePreset(
            id = "v24_uq_gletschermuehle_azur",
            name = "Gletschermühle · Azurblaues Wasser",
            nameEn = "Glacier Moulin · Azure Water",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Wäscht digitale Reizüberflutung mit klarem Schmelzwasser ab: Äther-Regen (741 Hz) spült bilateral über 11,5, 8,2 und 9,4 Hz den Kopf frei.",
            descriptionEn = "Washes away digital overstimulation with crisp meltwater: Aether Rain (741 Hz) rinses the mind clear bilaterally across 11.5, 8.2 and 9.4 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v24_gm_1", "Reize abspülen", 5, 13.5f, 11.5f, 370.5f, 0.50f),
                stage("v24_gm_2", "Eisklare Ruhe (8,2 Hz)", 11, 11.5f, 8.2f, 185.25f, 0.54f),
                stage("v24_gm_3", "Frischer Blick (9,4 Hz)", 6, 8.2f, 9.4f, 370.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v24_uq_salzwueste_spiegel",
            name = "Salzwüste · Himmel am Boden",
            nameEn = "Salt Flat · Sky on the Ground",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Endloser Horizont ohne Benachrichtigungen und Kanten: Aurora Borealis (528 Hz) dehnt den Raum binaural bei 10, 7,83 und 9,0 Hz.",
            descriptionEn = "Endless horizon free of alerts and edges: Aurora Borealis (528 Hz) expands space binaurally at 10, 7.83 and 9.0 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_sw_1", "Horizont öffnen", 5, 12.0f, 10.0f, 264.0f, 0.52f),
                stage("v24_sw_2", "Spiegelstille (7,83 Hz)", 12, 10.0f, 7.83f, 264.0f, 0.54f),
                stage("v24_sw_3", "Weite Klarheit (9 Hz)", 5, 7.83f, 9.0f, 264.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v24_uq_kelpwald_atem",
            name = "Kelpwald · Atem der Strömung",
            nameEn = "Kelp Forest · Tide's Breath",
            category = ProgramCategory.HEALTH,
            description = "Sanfte, schaukelnde Vagus-Entspannung wie im grünen Licht der Meeresströmung: Gaia-Vagus (125 Hz) wiegt bilateral bei 9, 6,5 und 7,83 Hz.",
            descriptionEn = "Soft swaying vagus relaxation like green light beneath the ocean tide: Gaia Vagus (125 Hz) rocks bilaterally at 9, 6.5 and 7.83 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v24_kw_1", "Atem angleichen", 5, 10.5f, 9.0f, 125.0f, 0.54f),
                stage("v24_kw_2", "Grüne Dünung (6,5 Hz)", 10, 9.0f, 6.5f, 125.0f, 0.56f),
                stage("v24_kw_3", "Erdende Tiefe (5,8 Hz)", 8, 6.5f, 5.8f, 125.0f, 0.56f),
                stage("v24_kw_4", "Ruhiges Schweben (7,83 Hz)", 5, 5.8f, 7.83f, 125.0f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v24_uq_nordlicht_vorhang",
            name = "Polarnacht · Stiller Vorhang",
            nameEn = "Polar Night · Silent Curtain",
            category = ProgramCategory.SLEEP,
            description = "Langsames Einsinken unter samtigem Nachthimmel: Gaia-Nacht (125 Hz) trägt binaural über 7, 4,2, 2,4 und 1,4 Hz tief in den erholsamen Schlaf.",
            descriptionEn = "Slow drifting beneath a velvet polar sky: Gaia Night (125 Hz) carries binaural waves across 7, 4.2, 2.4 and 1.4 Hz into restorative sleep.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_nv_1", "Dämmerlicht (7 Hz)", 6, 8.8f, 7.0f, 125.0f, 0.54f),
                stage("v24_nv_2", "Leises Gleiten (4,2 Hz)", 10, 7.0f, 4.2f, 125.0f, 0.56f),
                stage("v24_nv_3", "Tiefe Nacht (2,4 Hz)", 14, 4.2f, 2.4f, 125.0f, 0.58f),
                stage("v24_nv_4", "Tiefschlaf-Ruhe (1,4 Hz)", 16, 2.4f, 1.4f, 125.0f, 0.60f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.32f,
            droneSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v24_uq_karsthoehle_tropfen",
            name = "Tropfsteinhöhle · Jahrtausend-Puls",
            nameEn = "Limestone Cavern · Millennial Drop",
            category = ProgramCategory.SLEEP,
            description = "Abgeschirmte Stille wie tief im Gestein: Erebus-Samt (174 Hz) reduziert Gedankenrauschen binaural über 5,8, 3,2 und 1,8 Hz.",
            descriptionEn = "Sheltered stillness like deep inside stone: Erebus Velvet (174 Hz) quiets mental noise binaurally across 5.8, 3.2 and 1.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_kh_1", "Gesteinsstille (5,8 Hz)", 8, 7.6f, 5.8f, 174.0f, 0.56f),
                stage("v24_kh_2", "Gedehnte Zeit (3,2 Hz)", 14, 5.8f, 3.2f, 136.1f, 0.58f),
                stage("v24_kh_3", "Tiefe Bergruhe (1,8 Hz)", 18, 3.2f, 1.8f, 136.1f, 0.60f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v24_uq_nebelmoor_daemmerung",
            name = "Hochmoor im Silbernebel · Sanfte Erholung",
            nameEn = "Moorland in Silver Mist · Soft Recovery",
            category = ProgramCategory.HEALTH,
            description = "Entlastet angespannte Schultern und ermüdete Augen nach langen Tagen: Mooswald-Dämmerung (256 Hz) hält weiche 8,5, 7,2 und 8,8 Hz.",
            descriptionEn = "Eases tight shoulders and tired eyes after long days: Moss Forest Dusk (256 Hz) holds gentle 8.5, 7.2 and 8.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_nm_1", "Schultern senken (8,5 Hz)", 6, 10.8f, 8.5f, 256.0f, 0.54f),
                stage("v24_nm_2", "Weiche Regenerationsruhe (7,2 Hz)", 12, 8.5f, 7.2f, 256.0f, 0.56f),
                stage("v24_nm_3", "Frische Rückkehr (8,8 Hz)", 6, 7.2f, 8.8f, 256.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 44
        ),

        // =========================================================================
        // D. KOGNITIVE PARADOXIEN & GEISTES-LABORE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v24_uq_palimpsest_gedaechtnis",
            name = "Palimpsest · Schichten übereinander lesen",
            nameEn = "Palimpsest · Reading in Layers",
            category = ProgramCategory.LEARNING,
            description = "Verbindet altes Vorwissen mit neuen Fakten in klaren Ebenen: Hemisphären-Klang (432 Hz) verknüpft 10,8 Hz Alpha mit einem feinen 40-Hz-Gamma-Abruf.",
            descriptionEn = "Weaves prior knowledge with new facts in clean layers: Hemisphere Sound (432 Hz) links 10.8 Hz alpha with a crisp 40 Hz gamma retrieval pass.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v24_pg_1", "Untere Schicht öffnen", 5, 12.2f, 10.8f, 216.0f, 0.50f),
                stage("v24_pg_2", "Muster erkennen (8,2 Hz)", 9, 10.8f, 8.2f, 216.0f, 0.52f),
                stage("v24_pg_3", "Querverbindung (40 Hz)", 7, 8.2f, 12.5f, 432.0f, 0.44f, gamma = true),
                stage("v24_pg_4", "Klar verankern (11 Hz)", 5, 12.5f, 11.0f, 216.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 39
        ),
        BrainwavePreset(
            id = "v24_uq_spiegel_symmetrie_beta",
            name = "Spiegel-Symmetrie · Hemisphären-Brücke",
            nameEn = "Mirror Symmetry · Hemisphere Bridge",
            category = ProgramCategory.COGNITION,
            description = "Gleichgewicht zwischen Intuition und Logik: Omniscience-Halo (741 Hz) führt bilateral über 11, 15,2 und 13 Hz zu symmetrischem Durchblick.",
            descriptionEn = "Balance between intuition and logic: Omniscience Halo (741 Hz) moves bilaterally across 11, 15.2 and 13 Hz into symmetrical insight.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v24_ss_1", "Beide Seiten wecken", 5, 10.0f, 11.0f, 370.5f, 0.50f),
                stage("v24_ss_2", "Logik & Bild koppeln (15,2 Hz)", 11, 11.0f, 15.2f, 370.5f, 0.46f),
                stage("v24_ss_3", "Feinabstimmung (13 Hz)", 7, 15.2f, 13.0f, 370.5f, 0.48f),
                stage("v24_ss_4", "Ruhige Übersicht (10,2 Hz)", 5, 13.0f, 10.2f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v24_uq_fremde_sprache_fenster",
            name = "Sprachfenster · Klang vor Sinn",
            nameEn = "Language Window · Sound Before Sense",
            category = ProgramCategory.FRONTIER,
            description = "Öffnet das Ohr für Sprachmelodie, Tonfall und neue Idiome: Venus-Diplomatie (639 Hz) verbindet 9,4 Hz Alpha-Theta mit sanften 40-Hz-Lernblitzen.",
            descriptionEn = "Opens the ear to speech melody, cadence and new idioms: Venus Diplomacy (639 Hz) links 9.4 Hz alpha-theta with soft 40 Hz learning flashes.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v24_fs_1", "Gehör öffnen (10,5 Hz)", 5, 12.0f, 10.5f, 319.5f, 0.50f),
                stage("v24_fs_2", "Sprachmelodie (7,4 Hz)", 8, 10.5f, 7.4f, 319.5f, 0.52f),
                stage("v24_fs_3", "Muster-Funken (40 Hz)", 7, 7.4f, 10.8f, 639.0f, 0.44f, gamma = true),
                stage("v24_fs_4", "Natürlicher Fluss (9,4 Hz)", 5, 10.8f, 9.4f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v24_uq_schwarzer_schwan_blick",
            name = "Schwarzer Schwan · Musterbruch erkennen",
            nameEn = "Black Swan · Spotting the Pattern Break",
            category = ProgramCategory.FRONTIER,
            description = "Verlässt eingefahrene Annahmen mit kühlem Sensor: Pulsar (285 Hz) schaltet isochron von 13 auf präzise 19,2 und wieder ruhige 11,5 Hz.",
            descriptionEn = "Steps outside habitual assumptions with cool awareness: Pulsar (285 Hz) shifts isochronically from 13 to sharp 19.2 and back to calm 11.5 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v24_sb_1", "Annahmen lockern (13 Hz)", 5, 14.5f, 13.0f, 285.0f, 0.48f),
                stage("v24_sb_2", "Anomalie-Scanner (19,2 Hz)", 11, 13.0f, 19.2f, 285.0f, 0.42f),
                stage("v24_sb_3", "Nüchterne Konsequenz (11,5 Hz)", 6, 19.2f, 11.5f, 285.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.22f,
            droneSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v24_uq_stille_konferenz_klarheit",
            name = "Rat der Stille · Weitblick vor dem Wort",
            nameEn = "Council of Quiet · Foresight Before Speech",
            category = ProgramCategory.LEADERSHIP,
            description = "Präsenz, Ruhe und klares Zuhören vor heiklen Gesprächen: Szepter der Macht (396 Hz) stabilisiert binaural bei 11,2, 9,8 und 10,6 Hz.",
            descriptionEn = "Presence, poise and clear listening before delicate talks: Scepter of Power (396 Hz) stabilizes binaurally at 11.2, 9.8 and 10.6 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_sk_1", "Puls beruhigen", 5, 13.5f, 11.2f, 198.0f, 0.50f),
                stage("v24_sk_2", "Ruhiges Zuhören (9,8 Hz)", 11, 11.2f, 9.8f, 198.0f, 0.52f),
                stage("v24_sk_3", "Klare Stimme (10,6 Hz)", 6, 9.8f, 10.6f, 198.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 17
        ),
        BrainwavePreset(
            id = "v24_uq_kintsugi_synthese",
            name = "Goldfuge · Kintsugi des Geistes",
            nameEn = "Golden Seam · Kintsugi of the Mind",
            category = ProgramCategory.SOVEREIGN,
            description = "Aus Rückschlägen Stärke und neue Form bauen: Phi-Synchronizität (414 Hz) verbindet 9,2, 6,4 und 11,8 Hz zu ruhiger Souveränität.",
            descriptionEn = "Shaping setbacks into strength and new form: Phi Synchronicity (414 Hz) links 9.2, 6.4 and 11.8 Hz into grounded sovereignty.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v24_ks_1", "Bruchlinie annehmen", 6, 11.5f, 9.2f, 207.0f, 0.52f),
                stage("v24_ks_2", "Tiefe Sammlung (6,4 Hz)", 10, 9.2f, 6.4f, 207.0f, 0.54f),
                stage("v24_ks_3", "Goldene Naht (9,6 Hz)", 8, 6.4f, 9.6f, 414.0f, 0.50f),
                stage("v24_ks_4", "Gefestigter Stand (11,8 Hz)", 5, 9.6f, 11.8f, 207.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 22
        ),

        // =========================================================================
        // E. SEELISCHE FEINABSTIMMUNG, KLANG-CHÖRE & INNERE HEILUNG — 7 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v24_uq_klangbruecke_verzeihung",
            name = "Holzbrücke über klares Wasser · Loslassen",
            nameEn = "Timber Bridge Over Clear Water · Release",
            category = ProgramCategory.THERAPIE,
            description = "Begleitet sanfte emotionale Entlastung nach Verletzungen (kein Therapie-Ersatz): Lotus-Teich (417 Hz) trägt bilateral durch 9,2, 6,2 und 8,6 Hz.",
            descriptionEn = "Accompanies gentle emotional easing after hurt (not a medical substitute): Lotus Pond (417 Hz) carries bilateral waves through 9.2, 6.2 and 8.6 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v24_kv_1", "Ufer betreten (9,2 Hz)", 6, 11.0f, 9.2f, 208.5f, 0.52f),
                stage("v24_kv_2", "Schwere ablegen (6,2 Hz)", 10, 9.2f, 6.2f, 208.5f, 0.55f),
                stage("v24_kv_3", "Klares Fließen (7,4 Hz)", 8, 6.2f, 7.4f, 208.5f, 0.54f),
                stage("v24_kv_4", "Leichter Schritt (8,6 Hz)", 5, 7.4f, 8.6f, 208.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v24_uq_sicherer_anker_atem",
            name = "Innerer Leuchtturm · Sturmruhe",
            nameEn = "Inner Lighthouse · Calm in the Storm",
            category = ProgramCategory.THERAPIE,
            description = "Erdender Schutzraum bei innerer Anspannung (begleitende Klanghilfe): Imperial-Samt (174 Hz) hält warme 8,8, 6,8 und 8,0 Hz.",
            descriptionEn = "Grounding shelter during inner tension (supportive audio aid): Imperial Velvet (174 Hz) holds warm 8.8, 6.8 and 8.0 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_sa_1", "Festen Boden spüren", 6, 11.2f, 8.8f, 174.0f, 0.54f),
                stage("v24_sa_2", "Warme Sicherheit (6,8 Hz)", 12, 8.8f, 6.8f, 174.0f, 0.56f),
                stage("v24_sa_3", "Stabile Präsenz (8 Hz)", 6, 6.8f, 8.0f, 174.0f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 13
        ),
        BrainwavePreset(
            id = "v24_uq_bernstein_traum_alchemie",
            name = "Bernstein-Kammer · Verlangsamte Zeit",
            nameEn = "Amber Chamber · Slowed Time",
            category = ProgramCategory.ALCHEMIE,
            description = "Rein akustische Kontemplations-Emulation voller Tiefe und Chor-Wärme: Chor der Tiefe (528 Hz) legt 5,6 Hz Theta unter einen goldenen 40-Hz-Funken.",
            descriptionEn = "Pure acoustic contemplation emulation filled with depth and choral warmth: Choir of Depth (528 Hz) nests 5.6 Hz theta beneath a golden 40 Hz spark.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v24_bt_1", "Goldener Vorraum (9,5 Hz)", 6, 11.5f, 9.5f, 264.0f, 0.52f),
                stage("v24_bt_2", "Zeit dehnen (5,6 Hz)", 10, 9.5f, 5.6f, 264.0f, 0.56f),
                stage("v24_bt_3", "Bernstein-Licht (40 Hz)", 7, 5.6f, 7.8f, 528.0f, 0.45f, gamma = true),
                stage("v24_bt_4", "Sanftes Auftauchen (8,8 Hz)", 5, 7.8f, 8.8f, 264.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v24_uq_obsidian_spiegel_schatten",
            name = "Obsidian-Spiegel · Klare Tiefe",
            nameEn = "Obsidian Mirror · Clear Depth",
            category = ProgramCategory.ALCHEMIE,
            description = "Ruhiges, unerschrockenes Hinschauen in die eigene Tiefe: Erebus-Schatten (174 Hz) senkt die Schwebung binaural auf 7,5, 4,9 und 8,2 Hz.",
            descriptionEn = "Quiet, fearless looking into one's own depths: Erebus Shadow (174 Hz) lowers the beat binaurally to 7.5, 4.9 and 8.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_os_1", "Oberfläche glätten", 6, 10.2f, 7.5f, 174.0f, 0.54f),
                stage("v24_os_2", "Spiegeltiefe (4,9 Hz)", 11, 7.5f, 4.9f, 130.5f, 0.56f),
                stage("v24_os_3", "Annahme (6,2 Hz)", 8, 4.9f, 6.2f, 174.0f, 0.54f),
                stage("v24_os_4", "Klarer Blick (8,2 Hz)", 5, 6.2f, 8.2f, 174.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 40
        ),
        BrainwavePreset(
            id = "v24_uq_weihrauch_echo_alchemie",
            name = "Weihrauch-Echo · Schwebender Raum",
            nameEn = "Incense Echo · Floating Space",
            category = ProgramCategory.ALCHEMIE,
            description = "Raumöffnende Orgel-Obertöne für stille Vision und Weite: Astral-Tempel (852 Hz) wandert bilateral durch 9, 5,8 und 7,83 Hz.",
            descriptionEn = "Space-opening organ overtones for quiet vision and breadth: Astral Temple (852 Hz) moves bilaterally through 9, 5.8 and 7.83 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v24_we_1", "Gewölbe öffnen (9 Hz)", 6, 11.0f, 9.0f, 213.0f, 0.52f),
                stage("v24_we_2", "Aufsteigender Rauch (5,8 Hz)", 10, 9.0f, 5.8f, 213.0f, 0.55f),
                stage("v24_we_3", "Schwebende Mitte (6,6 Hz)", 8, 5.8f, 6.6f, 213.0f, 0.54f),
                stage("v24_we_4", "Erdung (7,83 Hz)", 5, 6.6f, 7.83f, 213.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 35
        ),
        BrainwavePreset(
            id = "v24_uq_surya_nadi_feuer",
            name = "Sonnennadi · Klare Stirnwärme",
            nameEn = "Solar Nadi · Clear Brow Warmth",
            category = ProgramCategory.CHAKRA,
            description = "Aktivierende Energie-Achse für klare Präsenz und Tatkraft: Kundalini-Strom (963 Hz) hebt isochron über 10, 13,5 und 11,8 Hz.",
            descriptionEn = "Activating energy axis for clear presence and vitality: Kundalini Current (963 Hz) lifts isochronically across 10, 13.5 and 11.8 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v24_sn_1", "Atem erhellen (10 Hz)", 5, 8.8f, 10.0f, 240.75f, 0.50f),
                stage("v24_sn_2", "Sonnenkanal öffnen (13,5 Hz)", 10, 10.0f, 13.5f, 481.5f, 0.46f),
                stage("v24_sn_3", "Klare Ausstrahlung (11,8 Hz)", 6, 13.5f, 11.8f, 240.75f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 33
        ),
        BrainwavePreset(
            id = "v24_uq_chandra_nadi_silber",
            name = "Mondnadi · Silberner Fluss",
            nameEn = "Lunar Nadi · Silver Stream",
            category = ProgramCategory.CHAKRA,
            description = "Kühlender, beruhigender Energie-Ausgleich für den Abend: Lyra (639 Hz) senkt binaural von 9,8 über 6,8 auf samtige 7,83 Hz.",
            descriptionEn = "Cooling, soothing energy balance for the evening: Lyra (639 Hz) lowers binaurally from 9.8 through 6.8 to velvety 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_cn_1", "Hitze beruhigen (9,8 Hz)", 6, 11.6f, 9.8f, 319.5f, 0.52f),
                stage("v24_cn_2", "Silberner Atem (6,8 Hz)", 11, 9.8f, 6.8f, 159.75f, 0.55f),
                stage("v24_cn_3", "Kühle Harmonie (7,83 Hz)", 6, 6.8f, 7.83f, 159.75f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 14
        ),

        // =========================================================================
        // F. KINETISCHE STILLE, LEBENSFREUDE & SELTENE KATHEDRALEN — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v24_uq_sonnenuhr_sommer",
            name = "Sonnenuhr im Lavendelgarten · Leichte Freude",
            nameEn = "Sundial in the Lavender Garden · Light Joy",
            category = ProgramCategory.MOOD,
            description = "Unbeschwerte Gelassenheit wie ein langer Sommernachmittag: Elysium-Horizont (528 Hz) fächelt bilateral durch 10,8, 9,8 und 11,4 Hz.",
            descriptionEn = "Carefree serenity like a long summer afternoon: Elysium Horizon (528 Hz) breezes bilaterally through 10.8, 9.8 and 11.4 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v24_sl_1", "Wärme einatmen (10,8 Hz)", 5, 12.0f, 10.8f, 264.0f, 0.50f),
                stage("v24_sl_2", "Sommerleichtigkeit (9,8 Hz)", 10, 10.8f, 9.8f, 264.0f, 0.52f),
                stage("v24_sl_3", "Freundlicher Glanz (11,4 Hz)", 5, 9.8f, 11.4f, 528.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 52
        ),
        BrainwavePreset(
            id = "v24_uq_morgenmarkt_kardamom",
            name = "Morgenmarkt · Kardamom & Licht",
            nameEn = "Morning Market · Cardamom & Light",
            category = ProgramCategory.MOOD,
            description = "Lebendige Zuversicht für einen bunten Start in den Tag: Fülle-Tempel (528 Hz) federt isochron über 11,5, 14,0 und 12,2 Hz.",
            descriptionEn = "Lively optimism for a bright start to the day: Abundance Temple (528 Hz) bounces isochronically across 11.5, 14.0 and 12.2 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v24_mk_1", "Duft & Licht (11,5 Hz)", 5, 10.0f, 11.5f, 264.0f, 0.48f),
                stage("v24_mk_2", "Wache Lebensfreude (14 Hz)", 10, 11.5f, 14.0f, 528.0f, 0.46f),
                stage("v24_mk_3", "Lächelnder Schwung (12,2 Hz)", 5, 14.0f, 12.2f, 264.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 23
        ),
        BrainwavePreset(
            id = "v24_uq_kathedrale_stille_963",
            name = "Kathedrale aus Glaslicht · Hohe Präsenz",
            nameEn = "Cathedral of Glass Light · High Presence",
            category = ProgramCategory.GOETTLICH,
            description = "Strahlende Ehrfurcht und geistige Weite im 963-Hz-Feld: Seraphim-Kathedrale (963 Hz) verbindet 7,2 Hz Theta mit einem schimmernden 40-Hz-Gamma-Gewölbe.",
            descriptionEn = "Radiant awe and spacious mind in the 963 Hz field: Seraphim Cathedral (963 Hz) links 7.2 Hz theta with a shimmering 40 Hz gamma vault.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v24_kg_1", "Hohes Portal (10,2 Hz)", 6, 12.0f, 10.2f, 240.75f, 0.52f),
                stage("v24_kg_2", "Gebündeltes Licht (7,2 Hz)", 9, 10.2f, 7.2f, 240.75f, 0.54f),
                stage("v24_kg_3", "Glaskuppel (40 Hz)", 8, 7.2f, 9.6f, 481.5f, 0.44f, gamma = true),
                stage("v24_kg_4", "Stille Andacht (8,4 Hz)", 6, 9.6f, 8.4f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 46
        ),
        BrainwavePreset(
            id = "v24_uq_goldenes_tor_morgen",
            name = "Goldenes Tor · Ewiger Aufgang",
            nameEn = "Golden Gate · Eternal Dawn",
            category = ProgramCategory.GOETTLICH,
            description = "Warme Dankbarkeit und offener Himmel: Goldener Chor (528 Hz) breitet binaural über 9,6, 6,8, 8,2 und 10,8 Hz weites Vertrauen aus.",
            descriptionEn = "Warm gratitude and an open sky: Golden Choir (528 Hz) unfolds wide trust binaurally across 9.6, 6.8, 8.2 and 10.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_gt_1", "Morgenchor (9,6 Hz)", 6, 11.2f, 9.6f, 264.0f, 0.52f),
                stage("v24_gt_2", "Tiefe Dankbarkeit (6,8 Hz)", 10, 9.6f, 6.8f, 264.0f, 0.54f),
                stage("v24_gt_3", "Goldene Weite (8,2 Hz)", 8, 6.8f, 8.2f, 528.0f, 0.52f),
                stage("v24_gt_4", "Offener Tag (10,8 Hz)", 6, 8.2f, 10.8f, 264.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v24_uq_stille_bibliothek_engel",
            name = "Himmelsbibliothek · Flüsterndes Licht",
            nameEn = "Celestial Library · Whispering Light",
            category = ProgramCategory.GOETTLICH,
            description = "Kontemplative Klarheit wie in einem Saal voller Sternenbücher: Sternennebel Lydian (432 Hz) führt binaural durch 9,2, 6,4 und 8,8 Hz.",
            descriptionEn = "Contemplative clarity like a hall of starlit books: Lydian Nebula (432 Hz) guides binaurally through 9.2, 6.4 and 8.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_hb_1", "Stiller Lesesaal (9,2 Hz)", 6, 10.8f, 9.2f, 216.0f, 0.52f),
                stage("v24_hb_2", "Offene Intuition (6,4 Hz)", 10, 9.2f, 6.4f, 216.0f, 0.54f),
                stage("v24_hb_3", "Licht-Synthese (7,83 Hz)", 8, 6.4f, 7.83f, 432.0f, 0.52f),
                stage("v24_hb_4", "Sanft schließen (8,8 Hz)", 5, 7.83f, 8.8f, 216.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v24_uq_teezeremonie_stille",
            name = "Teezeremonie · Ein ruhiger Atemzug",
            nameEn = "Tea Ceremony · One Quiet Breath",
            category = ProgramCategory.MEDITATION,
            description = "Kleine, kostbare Pause in höchster Aufmerksamkeit: Nullpunkt-Stille (963 Hz) lädt binaural bei 8,6, 6,6 und 7,83 Hz zum ganz gegenwärtigen Augenblick.",
            descriptionEn = "A small, precious pause in full awareness: Zero-Point Stillness (963 Hz) invites the present moment binaurally at 8.6, 6.6 and 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v24_tz_1", "Schale wärmen (8,6 Hz)", 5, 10.2f, 8.6f, 240.75f, 0.52f),
                stage("v24_tz_2", "Dampf & Stille (6,6 Hz)", 10, 8.6f, 6.6f, 240.75f, 0.54f),
                stage("v24_tz_3", "Gegenwärtige Klarheit (7,83 Hz)", 5, 6.6f, 7.83f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 9
        )
    )
}
