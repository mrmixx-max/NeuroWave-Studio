package com.example.model

/**
 * Vol. 11 — Intelligenz, Klarheit & Neue Gedanken (24 neue Mehrphasen-Programme):
 *   A. Intelligenz, Logik & Kognitive Klarheit (12 Programme — Kategorie COGNITION)
 *   B. Neue Gedanken, Geistesblitze & Originelle Ideen (12 Programme — Kategorie CREATIVITY)
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_cognition_ideas_v11.rs`.
 */
object CognitionAndIdeasPresetsV11 {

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
        // A. INTELLIGENZ, LOGIK & KOGNITIVE KLARHEIT — 12 PROGRAMME (COGNITION)
        // =========================================================================
        BrainwavePreset(
            id = "v11_cog_first_principles_razor",
            name = "First-Principles-Denken & Logik-Schärfe",
            nameEn = "First-Principles Thinking & Logic Razor",
            category = ProgramCategory.COGNITION,
            description = "Zerlegt komplexe Probleme bis auf den klaren Kern: führt von 12 Hz über fokussierte 16,5 Hz in ein kristallines 40-Hz-Synthese-Fenster auf 741 Hz und sichert das Ergebnis bei 13,5 Hz.",
            descriptionEn = "Strips complex problems down to their clear foundation: moves from 12 Hz through focused 16.5 Hz into a crystalline 40 Hz synthesis window on 741 Hz, sealing cleanly at 13.5 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v11_c1_1", "Annahmen klären", 6, 12.0f, 14.5f, 370.5f, 0.48f),
                stage("v11_c1_2", "Logik-Tiefe", 12, 14.5f, 16.5f, 370.5f, 0.44f),
                stage("v11_c1_3", "40-Hz-Kern-Synthese", 10, 40.0f, 40.0f, 741.0f, 0.40f, gamma = true),
                stage("v11_c1_4", "SMR-Verankerung", 6, 16.0f, 13.5f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.16f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v11_cog_working_memory_matrix",
            name = "Arbeitsgedächtnis-Matrix (6 Hz × 40 Hz)",
            nameEn = "Working Memory Matrix (6 Hz × 40 Hz)",
            category = ProgramCategory.COGNITION,
            description = "Koppelt ruhiges 6-Hz-Theta mit einem feinen 40-Hz-Gamma-Overlay über Rosa Rauschen und der 741-Hz-Halo-Sphäre — ideal für komplexe Mehrschritt-Aufgaben mit vielen Variablen.",
            descriptionEn = "Couples steady 6 Hz theta with a crisp 40 Hz gamma overlay over pink noise and the 741 Hz Halo sphere — tailored for multi-step reasoning with many moving parts.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v11_c2_1", "Geistige Bühne öffnen", 6, 11.0f, 7.5f, 370.5f, 0.50f),
                stage("v11_c2_2", "6×40 Hz Gedächtnis-Raster", 16, 6.0f, 6.0f, 741.0f, 0.42f, gamma = true),
                stage("v11_c2_3", "Klare Abrufbarkeit", 8, 12.0f, 14.0f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.16f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v11_cog_mathematical_abstraction",
            name = "Mathematische Abstraktion & Beweis-Tiefe",
            nameEn = "Mathematical Abstraction & Proof Depth",
            category = ProgramCategory.COGNITION,
            description = "40-Minuten-Strukturblock ohne Kopfhörer mit straffem 38-%-Isochron-Puls über Neptun-Klarheit (Vol. 5) — hält abstrakte Beweise, Modelle und Algorithmen gestochen scharf.",
            descriptionEn = "A 40-minute speaker-friendly structure block with a crisp 38% isochronic pulse over Neptune Clarity (Vol. 5) — keeps proofs, models and algorithms razor-sharp.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v11_c3_1", "Struktur-Einstieg", 7, 12.5f, 15.0f, 296.0f, 0.44f),
                stage("v11_c3_2", "Abstraktions-Plateau", 18, 15.0f, 17.5f, 340.0f, 0.38f),
                stage("v11_c3_3", "Beweis-Präzision", 9, 17.5f, 19.0f, 370.5f, 0.38f),
                stage("v11_c3_4", "Ruhige Sicherung", 6, 16.0f, 13.0f, 296.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.18f,
            droneSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v11_cog_pattern_recognition_radar",
            name = "Mustererkennung & System-Radar (38 Hz)",
            nameEn = "Pattern Recognition & Systems Radar (38 Hz)",
            category = ProgramCategory.COGNITION,
            description = "Verbindet weites 7,83-Hz-Übersichts-Hören mit einem klaren 38-Hz-Gamma-Fenster über dem 432-Hz-Astral-Schachbrett — macht verborgene Zusammenhänge und Muster leichter greifbar.",
            descriptionEn = "Links wide 7.83 Hz overview listening with a clear 38 Hz gamma window over the 432 Hz Astral Chessboard — brings hidden relationships and systemic patterns into focus.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v11_c4_1", "Überblick weiten", 8, 10.5f, 7.83f, 216.0f, 0.52f),
                stage("v11_c4_2", "38-Hz-Muster-Bindung", 12, 38.0f, 38.0f, 432.0f, 0.44f, gamma = true),
                stage("v11_c4_3", "System-Einordnung", 12, 14.0f, 12.5f, 324.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v11_cog_mental_speed_sprint",
            name = "Denkgeschwindigkeit & Wachheits-Sprint (15 Min)",
            nameEn = "Mental Speed & Alertness Sprint (15 Min)",
            category = ProgramCategory.COGNITION,
            description = "Kompakter 15-Minuten-Impuls vor Prüfungen, Tests oder kniffligen Analysen: zügige isochrone Rampe von 12 auf 21 Hz für wache Auffassungsgabe ohne Überdrehen.",
            descriptionEn = "A compact 15-minute primer before exams, quizzes or crisp analysis: brisk isochronic ramp from 12 to 21 Hz for swift comprehension without jitter.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v11_c5_1", "Wach-Zündung", 4, 12.0f, 16.0f, 300.0f, 0.46f),
                stage("v11_c5_2", "Schnelles Erfassen", 7, 16.0f, 21.0f, 360.0f, 0.40f),
                stage("v11_c5_3", "Stabile Schärfe", 4, 21.0f, 15.5f, 320.0f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.16f
        ),
        BrainwavePreset(
            id = "v11_cog_philosophical_depth_dialectic",
            name = "Philosophische Tiefe & Klare Dialektik",
            nameEn = "Philosophical Depth & Clear Dialectic",
            category = ProgramCategory.COGNITION,
            description = "38 Minuten ruhige Denktiefe auf 417 Hz Paradox-Äther und Monochord: führt von 11 Hz über 6,8 Hz kontemplatives Theta zurück in klare 12-Hz-Urteilskraft für große Fragestellungen.",
            descriptionEn = "38 minutes of unhurried inquiry on 417 Hz Paradox Aether and monochord: travels from 11 Hz through 6.8 Hz contemplative theta back to crisp 12 Hz judgment for big questions.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v11_c6_1", "These & Ruhe", 8, 11.0f, 8.5f, 417.0f, 0.52f),
                stage("v11_c6_2", "Antithese & Tiefe", 14, 8.5f, 6.8f, 208.5f, 0.54f),
                stage("v11_c6_3", "Klare Synthese", 10, 6.8f, 10.5f, 417.0f, 0.50f),
                stage("v11_c6_4", "Präziser Abschluss", 6, 10.5f, 12.0f, 417.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 5
        ),
        BrainwavePreset(
            id = "v11_cog_memory_palace_architect",
            name = "Gedächtnispalast & Langzeit-Verankerung",
            nameEn = "Memory Palace & Long-Term Encoding",
            category = ProgramCategory.COGNITION,
            description = "Bilaterale 3D-Raumbewegung auf 528 Hz mit Akasha-Archiv und Äther-Harfe: unterstützt bildhaftes Loci-Lernen bei 7,5 Hz und festigt Erinnerungsanker mit einem 40-Hz-Impuls.",
            descriptionEn = "Bilateral 3D spatial motion on 528 Hz with Akasha Archive and aether harp: supports vivid method-of-loci encoding at 7.5 Hz and seals memory anchors with a 40 Hz pulse.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v11_c7_1", "Raumkarte aufbauen", 7, 10.5f, 8.5f, 264.0f, 0.52f),
                stage("v11_c7_2", "Bildhafte Loci-Tiefe", 14, 8.5f, 7.5f, 264.0f, 0.54f),
                stage("v11_c7_3", "40-Hz-Speicher-Anker", 7, 40.0f, 40.0f, 528.0f, 0.44f, gamma = true),
                stage("v11_c7_4", "Ruhige Festigung", 7, 11.5f, 10.0f, 264.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v11_cog_critical_analysis_filter",
            name = "Kritisches Denken & Argumentations-Präzision",
            nameEn = "Critical Analysis & Argument Precision",
            category = ProgramCategory.COGNITION,
            description = "Klare monaurale Struktur (11,5 → 15,5 → 14,0 Hz) mit Rosa Rauschen ohne Kopfhörer — fördert sachliches Prüfen von Daten, Quellen und logischen Fehlschlüssen.",
            descriptionEn = "Clean monaural structure (11.5 → 15.5 → 14.0 Hz) with pink noise and no headphones needed — supports sober evaluation of evidence, sources and logical structure.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v11_c8_1", "Sachliche Distanz", 6, 11.5f, 13.5f, 288.0f, 0.50f),
                stage("v11_c8_2", "Prüf-Fokus 15,5 Hz", 14, 13.5f, 15.5f, 320.0f, 0.46f),
                stage("v11_c8_3", "Klare Urteils-Mitte", 8, 15.5f, 14.0f, 288.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.18f
        ),
        BrainwavePreset(
            id = "v11_cog_language_acquisition_flow",
            name = "Sprachen- & Vokabel-Aufnahme (Alpha-SMR)",
            nameEn = "Language & Vocabulary Absorption (Alpha-SMR)",
            category = ProgramCategory.COGNITION,
            description = "Kombiniert entspannte 10,2-Hz-Aufnahmebereitschaft im sanften Regen mit 13,8-Hz-SMR-Sprachmuster-Festigung auf 528 Hz — ideal für Fremdsprachen, Fachbegriffe und Hörverständnis.",
            descriptionEn = "Combines relaxed 10.2 Hz receptivity in soft rain with 13.8 Hz SMR pattern consolidation on 528 Hz — ideal for foreign languages, terminology and active listening.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v11_c9_1", "Offenes Sprach-Alpha", 12, 11.0f, 10.2f, 264.0f, 0.52f),
                stage("v11_c9_2", "Muster-Festigung 13,8 Hz", 12, 10.2f, 13.8f, 528.0f, 0.48f),
                stage("v11_c9_3", "Ruhiger Nachklang", 6, 13.8f, 10.5f, 264.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v11_cog_spatial_geometry_mind",
            name = "Raumvorstellung & 3D-Geometrie-Geist",
            nameEn = "Spatial Geometry & 3D Mind",
            category = ProgramCategory.COGNITION,
            description = "Räumliches 3D-Bilateral-Entrainment über Cyberpunk-Fläche und Hyperraum-Drift (Vol. 5) mit 40-Hz-Raumbindung — gemacht für Architektur, CAD, 3D-Modellierung und Raumdenken.",
            descriptionEn = "Spatial 3D bilateral entrainment over cyberpunk pads and Hyperspace Drift (Vol. 5) with 40 Hz spatial binding — crafted for architecture, CAD, 3D modeling and visual geometry.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v11_c10_1", "3D-Achsen aufspannen", 7, 11.5f, 9.0f, 288.0f, 0.50f),
                stage("v11_c10_2", "Geometrie-Fluss", 11, 9.0f, 13.5f, 417.0f, 0.48f),
                stage("v11_c10_3", "40-Hz-Raumbindung", 8, 40.0f, 40.0f, 432.0f, 0.42f, gamma = true),
                stage("v11_c10_4", "Präzise Übersicht", 6, 14.0f, 12.0f, 288.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.20f,
            droneSphereIndex = 7
        ),
        BrainwavePreset(
            id = "v11_cog_chess_tactics_horizon",
            name = "Schach- & Strategie-Horizont (5 Züge voraus)",
            nameEn = "Chess & Tactical Horizon (5 Moves Ahead)",
            category = ProgramCategory.COGNITION,
            description = "Tiefenruhiger 36-Minuten-Rechenblock über Vakuum-Stille (Vol. 5): verbindet felsenfestes 13,5-Hz-SMR mit scharfer 17,5-Hz-Varianten-Berechnung ohne Hektik.",
            descriptionEn = "A calm 36-minute calculation block over Vacuum Silence (Vol. 5): pairs steady 13.5 Hz SMR poise with sharp 17.5 Hz variation calculation without rushing.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v11_c11_1", "Brett-Ruhe 13,5 Hz", 8, 12.0f, 13.5f, 288.0f, 0.44f),
                stage("v11_c11_2", "Varianten-Tiefe 17,5 Hz", 18, 13.5f, 17.5f, 340.0f, 0.40f),
                stage("v11_c11_3", "Kühle Kontrolle", 10, 17.5f, 13.5f, 288.0f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.18f,
            droneSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v11_cog_deep_synthesis_40hz_dome",
            name = "40-Hz-Erkenntnis-Kuppel (Wissens-Integration)",
            nameEn = "40 Hz Insight Dome (Knowledge Integration)",
            category = ProgramCategory.COGNITION,
            description = "Der ideale Abschluss langer Lern- oder Forschungstage: führt über ruhige 8 Hz Alpha in 12 Minuten kristalline 40-Hz-Synthese über dem 741-Hz-Schöpfer-Kanal und verankert bei 10 Hz.",
            descriptionEn = "The ideal capstone to long study or research days: glides through serene 8 Hz alpha into 12 minutes of crystalline 40 Hz synthesis over the 741 Hz Creator Channel and anchors at 10 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v11_c12_1", "Wissen sammeln", 10, 11.5f, 8.0f, 370.5f, 0.52f),
                stage("v11_c12_2", "40-Hz-Erkenntnis-Kuppel", 14, 40.0f, 40.0f, 741.0f, 0.40f, gamma = true),
                stage("v11_c12_3", "Klare Ordnung", 10, 14.0f, 10.0f, 370.5f, 0.50f),
                stage("v11_c12_4", "Nachhaltige Ruhe", 6, 10.0f, 8.5f, 370.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 37
        ),

        // =========================================================================
        // B. NEUE GEDANKEN, GEISTESBLITZE & ORIGINELLE IDEEN — 12 PROGRAMME (CREATIVITY)
        // =========================================================================
        BrainwavePreset(
            id = "v11_idea_blank_page_ignition",
            name = "Weißes-Blatt-Zündung & Erste Idee (18 Min)",
            nameEn = "Blank-Page Ignition & First Spark (18 Min)",
            category = ProgramCategory.CREATIVITY,
            description = "Bricht die Startblockade vor dem leeren Dokument in 18 Minuten ohne Kopfhörer: senkt Perfektionismus-Druck auf 7,5 Hz und hebt dich mit frischer 12,5-Hz-Lust ins Machen.",
            descriptionEn = "Breaks blank-page friction in 18 minutes without headphones: eases perfectionism down to 7.5 Hz and lifts you into effortless 12.5 Hz creative momentum.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v11_i1_1", "Druck loslassen", 5, 13.0f, 9.0f, 256.0f, 0.50f),
                stage("v11_i1_2", "Erster Ideen-Funke", 8, 9.0f, 7.5f, 220.0f, 0.52f),
                stage("v11_i1_3", "Sofort losschreiben", 5, 7.5f, 12.5f, 288.0f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.20f
        ),
        BrainwavePreset(
            id = "v11_idea_eureka_shower_theta",
            name = "Heureka-Effekt · Der Geistesblitz (6,2 → 40 Hz)",
            nameEn = "Eureka Effect · The Aha Spark (6.2 → 40 Hz)",
            category = ProgramCategory.CREATIVITY,
            description = "Bildet den klassischen Geistesblitz-Moment akustisch nach: entspannte 6,2-Hz-Theta-Inkubation im Regen über Phi-Synchronizität, gekrönt von einem klaren 40-Hz-Aha-Funke.",
            descriptionEn = "Models the classic sudden-insight arc acoustically: relaxed 6.2 Hz theta incubation in gentle rain over Phi Synchronicity, crowned by a crisp 40 Hz aha spark.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v11_i2_1", "Abstand gewinnen", 6, 10.5f, 8.0f, 256.0f, 0.52f),
                stage("v11_i2_2", "Theta-Inkubation 6,2 Hz", 12, 8.0f, 6.2f, 207.1f, 0.54f),
                stage("v11_i2_3", "40-Hz-Heureka-Funke", 6, 40.0f, 40.0f, 414.2f, 0.42f, gamma = true),
                stage("v11_i2_4", "Idee festhalten", 6, 12.0f, 11.0f, 256.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v11_idea_lateral_thinking_spark",
            name = "Querdenken & Ungewöhnliche Perspektiven",
            nameEn = "Lateral Thinking & Fresh Perspectives",
            category = ProgramCategory.CREATIVITY,
            description = "Räumliches 3D-Bilateral-Pendel auf 417 Hz Paradox-Äther und Äther-Harfe: verlässt gewohnte Gedankenbahnen bei 6,0 Hz Theta und öffnet überraschende Blickwinkel bei 10,5 Hz.",
            descriptionEn = "Spatial 3D bilateral oscillation on 417 Hz Paradox Aether and aether harp: steps outside routine thought tracks at 6.0 Hz theta and opens surprising angles at 10.5 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v11_i3_1", "Denkpfade lockern", 7, 11.0f, 8.2f, 417.0f, 0.52f),
                stage("v11_i3_2", "Seitwärts-Sprung 6,0 Hz", 13, 8.2f, 6.0f, 208.5f, 0.54f),
                stage("v11_i3_3", "Neue Perspektive", 8, 6.0f, 10.5f, 417.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 5
        ),
        BrainwavePreset(
            id = "v11_idea_inventor_patent_workshop",
            name = "Erfinder-Werkstatt & Prototyp-Geist",
            nameEn = "Inventor's Workshop & Prototype Mind",
            category = ProgramCategory.CREATIVITY,
            description = "42-Minuten-Innovationsbogen über Cyberpunk-Fläche und Kometen-Schweif (Vol. 5): verbindet freies 6,5-Hz-Erfinden mit 16-Hz-Machbarkeitsprüfung und 40-Hz-Konzept-Synthese.",
            descriptionEn = "A 42-minute innovation arc over cyberpunk pads and Comet Tail (Vol. 5): bridges free 6.5 Hz inventing with 16 Hz engineering feasibility and 40 Hz concept synthesis.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v11_i4_1", "Freies Erfinden", 12, 10.0f, 6.5f, 264.0f, 0.52f),
                stage("v11_i4_2", "Konzept-Verdichtung", 12, 6.5f, 14.5f, 320.0f, 0.48f),
                stage("v11_i4_3", "40-Hz-Durchbruch", 10, 40.0f, 40.0f, 528.0f, 0.40f, gamma = true),
                stage("v11_i4_4", "Prototyp-Plan", 8, 16.0f, 13.5f, 320.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.20f,
            droneSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v11_idea_divergent_brainstorm_storm",
            name = "Divergentes Brainstorming · 100-Ideen-Fluss",
            nameEn = "Divergent Brainstorming · 100-Idea Stream",
            category = ProgramCategory.CREATIVITY,
            description = "Lockerer Monaural-Klangraum ohne Kopfhörer (9,8 → 7,83 → 11,5 Hz) über 528-Hz-Schöpfer-Licht — fördert schnelles, unzensiertes Sammeln vieler origineller Ansätze.",
            descriptionEn = "An airy speaker-friendly monaural field (9.8 → 7.83 → 11.5 Hz) over 528 Hz Creator Light — encourages rapid, uninhibited generation of fresh angles and concepts.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v11_i5_1", "Assoziations-Start", 6, 11.0f, 9.8f, 264.0f, 0.50f),
                stage("v11_i5_2", "Freier Ideen-Strom", 12, 9.8f, 7.83f, 528.0f, 0.52f),
                stage("v11_i5_3", "Auswahl & Schärfung", 7, 7.83f, 11.5f, 264.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 20
        ),
        BrainwavePreset(
            id = "v11_idea_paradigm_shift_horizon",
            name = "Paradigmenwechsel & Zukunfts-Weitblick",
            nameEn = "Paradigm Shift & Future Horizon",
            category = ProgramCategory.CREATIVITY,
            description = "38-Minuten-Horizontreise über Weltraum-Drohne und 852-Hz-Orakel-Stern: senkt tief in 5,8 Hz Theta für große, unkonventionelle Zukunfts-Entwürfe und klare 11-Hz-Rückkehr.",
            descriptionEn = "A 38-minute horizon voyage over deep space drone and 852 Hz Oracle Star: descends to 5.8 Hz theta for bold, unconventional future models and returns clearly at 11 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v11_i6_1", "Alte Grenzen verlassen", 9, 10.5f, 7.5f, 426.0f, 0.52f),
                stage("v11_i6_2", "Weites Zukunfts-Theta", 16, 7.5f, 5.8f, 213.0f, 0.56f),
                stage("v11_i6_3", "Neues Weltbild ordnen", 7, 5.8f, 9.5f, 426.0f, 0.52f),
                stage("v11_i6_4", "Klarer Horizont", 6, 9.5f, 11.5f, 426.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 6
        ),
        BrainwavePreset(
            id = "v11_idea_metaphor_poetry_stream",
            name = "Metaphern-, Schreib- & Sprachfluss",
            nameEn = "Metaphor, Writing & Language Stream",
            category = ProgramCategory.CREATIVITY,
            description = "Warmes Kaminfeuer und 639-Hz-Genesis-Harfe im sanften bilateralen 8,8 → 6,8 → 9,5-Hz-Bogen — öffnet lebendige Sprache, treffende Bilder und natürlichen Schreibfluss.",
            descriptionEn = "Warm campfire and 639 Hz Genesis Harp in a gentle bilateral 8.8 → 6.8 → 9.5 Hz arc — unlocks vivid imagery, fresh metaphors and natural writing cadence.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v11_i7_1", "Sprach-Rhythmus finden", 8, 10.0f, 8.8f, 319.5f, 0.52f),
                stage("v11_i7_2", "Bilder- & Metaphern-Raum", 16, 8.8f, 6.8f, 319.5f, 0.54f),
                stage("v11_i7_3", "Fließendes Formulieren", 8, 6.8f, 9.5f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v11_idea_serendipity_connector",
            name = "Serendipität · Unerwartete Verbindungen",
            nameEn = "Serendipity · Unexpected Connections",
            category = ProgramCategory.CREATIVITY,
            description = "Verknüpft zwei scheinbar getrennte Themenwelten: weites 7,2-Hz-Theta über dem 528-Hz-Fülle-Tempel trifft einen kristallinen 38-Hz-Verbindungs-Moment und 11-Hz-Klarheit.",
            descriptionEn = "Bridges two seemingly unrelated domains: open 7.2 Hz theta over the 528 Hz Temple of Abundance meets a crystalline 38 Hz binding moment and bright 11 Hz clarity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v11_i8_1", "Offenes Feld", 8, 10.5f, 7.83f, 264.0f, 0.52f),
                stage("v11_i8_2", "Freie Querverbindung", 12, 7.83f, 7.2f, 264.0f, 0.54f),
                stage("v11_i8_3", "38-Hz-Verknüpfung", 7, 38.0f, 38.0f, 528.0f, 0.44f, gamma = true),
                stage("v11_i8_4", "Klarer Gedanke", 7, 11.5f, 10.5f, 264.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 23
        ),
        BrainwavePreset(
            id = "v11_idea_midnight_epiphany_studio",
            name = "Mitternachts-Geistesblitz · Stilles Studio",
            nameEn = "Midnight Epiphany · Quiet Studio",
            category = ProgramCategory.CREATIVITY,
            description = "Samtige nächtliche Ideen-Session über Blade-Runner-Pad und Sternenstaub-FM (Vol. 5): führt entspannt in 6,4-Hz-Nacht-Kreativität ohne die innere Ruhe zu stören.",
            descriptionEn = "A velvety late-night ideation session over Blade Runner pads and Stardust FM (Vol. 5): glides smoothly into 6.4 Hz nocturnal creativity while keeping the mind serene.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v11_i9_1", "Nachtruhe im Studio", 8, 9.8f, 7.8f, 208.5f, 0.54f),
                stage("v11_i9_2", "Mitternachts-Flow 6,4 Hz", 18, 7.8f, 6.4f, 208.5f, 0.56f),
                stage("v11_i9_3", "Sanfte Notizen", 10, 6.4f, 9.2f, 256.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.24f,
            droneSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v11_idea_childlike_curiosity_reset",
            name = "Frischer Anfänger-Geist (Beginner's Mind)",
            nameEn = "Fresh Beginner's Mind & Curiosity Reset",
            category = ProgramCategory.CREATIVITY,
            description = "Streift eingefahrene Denkroutinen ab: monaurales Aufatmen über Ozeanbrandung und 528-Hz-Fülle-Resonanz (9,5 → 7,83 → 11 Hz) öffnet einen neugierigen, unverbrauchten Blick.",
            descriptionEn = "Sheds stale mental habits: monaural breathing over ocean surf and 528 Hz Abundance Resonance (9.5 → 7.83 → 11 Hz) restores a curious, unclouded perspective.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v11_i10_1", "Routinen abstreifen", 6, 11.0f, 9.5f, 264.0f, 0.52f),
                stage("v11_i10_2", "Offene Neugier 7,83 Hz", 11, 9.5f, 7.83f, 528.0f, 0.54f),
                stage("v11_i10_3", "Frischer Blick 11 Hz", 7, 7.83f, 11.0f, 264.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 38
        ),
        BrainwavePreset(
            id = "v11_idea_problem_incubator_alpha",
            name = "Problem-Inkubator · Lösung reifen lassen",
            nameEn = "Problem Incubator · Let Answers Surface",
            category = ProgramCategory.CREATIVITY,
            description = "Für knifflige Fragen, bei denen reines Grübeln feststeckt: bilaterale Klangschalen über Monolith-Glocken (852 Hz) lassen die Lösung bei 6,5 → 8,0 Hz mühelos aufsteigen.",
            descriptionEn = "For thorny questions where brute-force thinking stalls: bilateral singing bowls over Monolith Bells (852 Hz) let answers surface effortlessly across 6.5 → 8.0 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v11_i11_1", "Frage ablegen", 7, 10.5f, 8.2f, 426.0f, 0.52f),
                stage("v11_i11_2", "Stille Inkubation", 14, 8.2f, 6.5f, 213.0f, 0.54f),
                stage("v11_i11_3", "Aufsteigende Klarheit", 9, 6.5f, 9.5f, 426.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 34
        ),
        BrainwavePreset(
            id = "v11_idea_visionary_blueprint_forge",
            name = "Visionäre Blaupause · Von der Idee zum Plan",
            nameEn = "Visionary Blueprint · From Idea to Plan",
            category = ProgramCategory.CREATIVITY,
            description = "Vollendet den gesamten Schöpfungsbogen in 40 Minuten: weite 6,5-Hz-Vision, kristalline 40-Hz-Verdichtung über 417-Hz-Materie-Verdichtung und konkrete 15-Hz-Umsetzungs-Klarheit.",
            descriptionEn = "Completes the full creative arc in 40 minutes: expansive 6.5 Hz vision, crystalline 40 Hz synthesis over 417 Hz Matter Condensation, and crisp 15 Hz execution clarity.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v11_i12_1", "Freie Vision 6,5 Hz", 11, 10.0f, 6.5f, 208.5f, 0.52f),
                stage("v11_i12_2", "40-Hz-Ideen-Verdichtung", 10, 40.0f, 40.0f, 417.0f, 0.42f, gamma = true),
                stage("v11_i12_3", "Konkrete Blaupause", 11, 13.0f, 15.5f, 320.0f, 0.46f),
                stage("v11_i12_4", "Klare nächste Schritte", 8, 15.5f, 13.0f, 288.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 21
        )
    )
}
