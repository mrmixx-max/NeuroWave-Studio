package com.example.model

/**
 * Vol. 9 — Göttlich & Executive Meister-Erweiterung (16 neue Mehrphasen-Programme):
 *   A. Göttlich / Divine (8 kontemplative Kathedral-, Chor- & Naturton-Programme)
 *   B. Executive (8 Führungs-, Strategie-, Bühnen- & Reise-Programme)
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_imperial_v9.rs`.
 */
object DivineAndExecutivePresetsV9 {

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
        // A. GÖTTLICH / DIVINE — 8 NEUE KATHEDRAL- & NATURTON-PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v9_divine_cathedral_dawn",
            name = "Kathedralen-Morgendämmerung (432 Hz)",
            nameEn = "Cathedral Dawn Resonance (432 Hz)",
            category = ProgramCategory.GOETTLICH,
            description = "Erhabener Morgenbogen auf 432 Hz mit Kathedralen-Orgel und Kronen-Sphäre: führt von ruhigem Alpha über 7,83 Hz in strahlende 10,5-Hz-Klarheit.",
            descriptionEn = "An elevated morning arc on 432 Hz with cathedral organ and crown sphere: glides from calm alpha through 7.83 Hz into radiant 10.5 Hz clarity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v9_dv1_1", "Morgenlicht im Gewölbe", 8, 9.0f, 7.83f, 432f, 0.52f),
                stage("v9_dv1_2", "Goldene Stille", 14, 7.83f, 7.83f, 432f, 0.52f),
                stage("v9_dv1_3", "Strahlender Aufbruch", 8, 7.83f, 10.5f, 432f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 31
        ),
        BrainwavePreset(
            id = "v9_divine_golden_vespers",
            name = "Goldene Vesper & Abendstille (528 Hz)",
            nameEn = "Golden Vespers & Evening Stillness (528 Hz)",
            category = ProgramCategory.GOETTLICH,
            description = "Sanftes bilaterales Abendgebet der Klänge auf 528 Hz mit warmem Gold-Chor (10 → 6,0 → 4,5 Hz) für tiefe friedvolle Sammlung.",
            descriptionEn = "Gentle bilateral evening harmonies on 528 Hz with a warm golden choir (10 → 6.0 → 4.5 Hz) for deep, peaceful contemplation.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v9_dv2_1", "Abendglanz", 9, 10.0f, 7.5f, 528f, 0.52f),
                stage("v9_dv2_2", "Goldener Vesper-Chor", 16, 7.5f, 5.5f, 528f, 0.55f),
                stage("v9_dv2_3", "Stille Andacht", 10, 5.5f, 4.5f, 264f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v9_divine_celestial_overtones",
            name = "Sphären-Oberton-Kontemplation (639 Hz)",
            nameEn = "Celestial Overtone Contemplation (639 Hz)",
            category = ProgramCategory.GOETTLICH,
            description = "Reine Naturton-Harfe auf 639 Hz mit feinem Abstieg in 5,5 Hz Theta und harmonischer Rückkehr zu 8 Hz — ein weiter Klangraum für Herz und Ruhe.",
            descriptionEn = "Pure just-intonation harp on 639 Hz descending gently into 5.5 Hz theta and returning to 8 Hz — a spacious soundscape for calm reflection.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v9_dv3_1", "Harfen-Einstimmung", 7, 9.5f, 7.5f, 639f, 0.50f),
                stage("v9_dv3_2", "Reiner Oberton-Raum", 16, 7.5f, 5.5f, 319.5f, 0.54f),
                stage("v9_dv3_3", "Lichte Integration", 7, 5.5f, 8.2f, 639f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 20
        ),
        BrainwavePreset(
            id = "v9_divine_labyrinth_stillness",
            name = "Stille des Labyrinths (Epsilon 0,4 Hz)",
            nameEn = "Stillness of the Labyrinth (0.4 Hz Epsilon)",
            category = ProgramCategory.GOETTLICH,
            description = "45-Minuten-Tiefenkontemplation auf 136,1 Hz (Om-Ton) mit tibetischem Monochord bis hinab in die ruhige 0,4-Hz-Epsilon-Weite.",
            descriptionEn = "A 45-minute deep contemplation on 136.1 Hz (Om tone) with Tibetan monochord descending into serene 0.4 Hz epsilon spaciousness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v9_dv4_1", "Schwelle der Stille", 8, 7.83f, 4.0f, 136.1f, 0.54f),
                stage("v9_dv4_2", "Tiefer Abstieg", 12, 4.0f, 1.5f, 136.1f, 0.56f),
                stage("v9_dv4_3", "Epsilon-Zentrum", 17, 1.5f, 0.4f, 136.1f, 0.58f),
                stage("v9_dv4_4", "Sanftes Auftauchen", 8, 0.4f, 6.5f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 36
        ),
        BrainwavePreset(
            id = "v9_divine_crystal_sanctuary",
            name = "Kristall-Refugium & Klare Sammlung (741 Hz)",
            nameEn = "Crystal Sanctuary & Clear Gathering (741 Hz)",
            category = ProgramCategory.GOETTLICH,
            description = "Kühle, lichtdurchflutete 741-Hz-Klangarchitektur mit sanftem 40-Hz-Klarheits-Gipfel für geistige Ordnung und weite Konzentration.",
            descriptionEn = "Luminous 741 Hz crystal architecture with a gentle 40 Hz clarity crest for mental order and serene concentration.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v9_dv5_1", "Kristall-Klärung", 6, 11.0f, 8.0f, 370.5f, 0.50f),
                stage("v9_dv5_2", "Ruhiger Licht-Halo", 9, 8.0f, 7.5f, 741f, 0.50f),
                stage("v9_dv5_3", "40 Hz Klarheits-Spitze", 5, 40.0f, 40.0f, 741f, 0.45f, gamma = true),
                stage("v9_dv5_4", "Geordnete Stille", 5, 12.0f, 10.0f, 370.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v9_divine_solstice_choir",
            name = "Sonnenwende-Choral & Weite (528 Hz)",
            nameEn = "Solstice Choral & Expanse (528 Hz)",
            category = ProgramCategory.GOETTLICH,
            description = "Warme monaurale Klangkathedrale (10 → 6,8 → 9,2 Hz) mit Sonnen-Chor — entfaltet seine ganze Fülle auch frei im Raum ohne Kopfhörer.",
            descriptionEn = "A warm monaural sound cathedral (10 → 6.8 → 9.2 Hz) with solar choir — unfolds its full richness effortlessly without headphones.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v9_dv6_1", "Goldener Auftakt", 8, 10.0f, 8.2f, 528f, 0.52f),
                stage("v9_dv6_2", "Sonnenwende-Raum", 19, 8.2f, 6.8f, 264f, 0.55f),
                stage("v9_dv6_3", "Warme Fülle", 8, 6.8f, 9.2f, 528f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v9_divine_temple_bells_dusk",
            name = "Tempelglocken in der Dämmerung (852 Hz)",
            nameEn = "Temple Bells at Twilight (852 Hz)",
            category = ProgramCategory.GOETTLICH,
            description = "Lang ausklingende Tempel-Klangschalen auf 213/426/852 Hz mit ruhigem bilateralem 9,5 → 5,8 → 7,83 Hz Bogen.",
            descriptionEn = "Long-decaying temple singing bowls tuned to 213/426/852 Hz with a serene bilateral 9.5 → 5.8 → 7.83 Hz trajectory.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v9_dv7_1", "Erster Glockenklang", 7, 9.5f, 7.2f, 426f, 0.52f),
                stage("v9_dv7_2", "Dämmerungs-Weite", 16, 7.2f, 5.8f, 213f, 0.54f),
                stage("v9_dv7_3", "Schumann-Nachhall", 7, 5.8f, 7.83f, 426f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 33
        ),
        BrainwavePreset(
            id = "v9_divine_crown_horizon",
            name = "Kronen-Horizont & Tiefe Sammlung (963 Hz)",
            nameEn = "Crown Horizon & Deep Poise (963 Hz)",
            category = ProgramCategory.GOETTLICH,
            description = "40-Minuten-Meisterbogen von 10,5 Hz über Theta und ruhiges 1,8-Hz-Delta zurück zu geerdeten 7,83 Hz mit Sternen-Sphäre.",
            descriptionEn = "A 40-minute master arc gliding from 10.5 Hz through theta and serene 1.8 Hz delta back to grounded 7.83 Hz with starlight sphere.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v9_dv8_1", "Weiten-Öffnung", 8, 10.5f, 6.8f, 481.5f, 0.52f),
                stage("v9_dv8_2", "Tiefer Horizont", 14, 6.8f, 3.0f, 240.75f, 0.55f),
                stage("v9_dv8_3", "Stille Tiefe", 10, 3.0f, 1.8f, 120.375f, 0.58f),
                stage("v9_dv8_4", "Geerdete Rückkehr", 8, 1.8f, 7.83f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 35
        ),

        // =========================================================================
        // B. EXECUTIVE — 8 NEUE SPITZEN- & FÜHRUNGSPROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v9_exec_boardroom_briefing",
            name = "Vorstands-Briefing & Strategische Schärfe",
            nameEn = "Boardroom Briefing & Strategic Edge",
            category = ProgramCategory.EXECUTIVE,
            description = "25-Minuten-Vorbereitung für komplexe Vorlagen und Zahlen: steigert analytische Präzision sauber auf 19 Hz und stabilisiert ruhige 14-Hz-Souveränität.",
            descriptionEn = "A 25-minute prep for complex decks and metrics: elevates analytical sharpness cleanly to 19 Hz and anchors calm 14 Hz composure.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v9_ex1_1", "Fokus-Ausrichtung", 5, 11.0f, 15.0f, 300f, 0.48f),
                stage("v9_ex1_2", "Analytische Schärfe", 14, 15.0f, 19.0f, 340f, 0.45f),
                stage("v9_ex1_3", "Souveräne Klarheit", 6, 19.0f, 14.0f, 300f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.14f
        ),
        BrainwavePreset(
            id = "v9_exec_keynote_stage_presence",
            name = "Keynote-Präsenz & Bühnen-Ruhe",
            nameEn = "Keynote Presence & Stage Poise",
            category = ProgramCategory.EXECUTIVE,
            description = "20 Minuten vor Vortrag, Pitch oder Interview: löst Anspannung bei 10 Hz Alpha und baut ruhige, wache Ausstrahlung bei 14,5 Hz auf.",
            descriptionEn = "20 minutes before a talk, pitch or interview: eases tension at 10 Hz alpha and builds calm, alert stage presence at 14.5 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v9_ex2_1", "Atem & Stimme erden", 6, 13.5f, 10.0f, 256f, 0.52f),
                stage("v9_ex2_2", "Ruhige Ausstrahlung", 8, 10.0f, 12.5f, 288f, 0.50f),
                stage("v9_ex2_3", "Wache Bühnen-Präsenz", 6, 12.5f, 14.5f, 320f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.18f
        ),
        BrainwavePreset(
            id = "v9_exec_crisis_command_calm",
            name = "Ruhe im Sturm (Krisen-Klarheit)",
            nameEn = "Calm in the Storm (Crisis Clarity)",
            category = ProgramCategory.EXECUTIVE,
            description = "Schnelle 20-Minuten-Stabilisierung bei hohem Entscheidungsdruck: holt Stress-Beta auf ruhige 9,5 Hz herunter und festigt kühle 13-Hz-Übersicht.",
            descriptionEn = "Rapid 20-minute stabilization under high pressure: brings stress beta down to 9.5 Hz and locks in cool-headed 13 Hz command.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v9_ex3_1", "Druck abfangen", 6, 16.0f, 10.5f, 174f, 0.52f),
                stage("v9_ex3_2", "Kühler Überblick", 8, 10.5f, 9.5f, 174f, 0.54f),
                stage("v9_ex3_3", "Handlungsstärke", 6, 9.5f, 13.0f, 240f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 7
        ),
        BrainwavePreset(
            id = "v9_exec_high_stakes_negotiation",
            name = "Spitzen-Verhandlung & Souveräner Fokus",
            nameEn = "High-Stakes Negotiation & Poise",
            category = ProgramCategory.EXECUTIVE,
            description = "Kombiniert ruhiges Zuhören (10,5 Hz) mit wacher Geistesgegenwart (14,5 Hz) und harmonischer 639-Hz-Sphäre für konstruktive Abschlüsse.",
            descriptionEn = "Balances attentive listening (10.5 Hz) with sharp presence (14.5 Hz) and a harmonic 639 Hz sphere for poised negotiations.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v9_ex4_1", "Innere Ruhe", 8, 12.0f, 10.5f, 319.5f, 0.52f),
                stage("v9_ex4_2", "Wache Verhandlungs-Mitte", 14, 10.5f, 14.5f, 320f, 0.48f),
                stage("v9_ex4_3", "Ausgeglichene Klarheit", 8, 14.5f, 12.0f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v9_exec_quarterly_strategy",
            name = "Quartals-Strategie & System-Weitblick",
            nameEn = "Quarterly Strategy & Systems Vision",
            category = ProgramCategory.EXECUTIVE,
            description = "45-Minuten-Strategieblock mit klaren isochronen Pulsen: SMR-Struktur, fokussierte Analyse und ein 40-Hz-Synthese-Fenster fürs Gesamtbild.",
            descriptionEn = "A 45-minute strategy block with crisp isochronic pulses: SMR structure, deep analysis and a 40 Hz synthesis window for the big picture.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v9_ex5_1", "Bestandsaufnahme", 10, 12.0f, 14.5f, 288f, 0.48f),
                stage("v9_ex5_2", "Strategische Tiefe", 18, 14.5f, 16.5f, 320f, 0.46f),
                stage("v9_ex5_3", "40 Hz Gesamtbild", 9, 40.0f, 40.0f, 432f, 0.44f, gamma = true),
                stage("v9_ex5_4", "Prioritäten fixieren", 8, 16.0f, 13.5f, 300f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.14f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v9_exec_morning_cockpit",
            name = "Executive Morgen-Cockpit (15 Min)",
            nameEn = "Executive Morning Cockpit (15 Min)",
            category = ProgramCategory.EXECUTIVE,
            description = "Kompakter 15-Minuten-Tagesstart vor dem ersten Termin: hebt dich mit frischen isochronen Pulsen (9,5 → 18 Hz) direkt in klare Tatkraft.",
            descriptionEn = "A compact 15-minute launchpad before your first call: lifts you with crisp isochronic pulses (9.5 → 18 Hz) into clear drive.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v9_ex6_1", "Tagesfokus laden", 4, 9.5f, 13.5f, 288f, 0.48f),
                stage("v9_ex6_2", "Entscheidungs-Energie", 8, 13.5f, 18.0f, 340f, 0.45f),
                stage("v9_ex6_3", "Stabiler Start", 3, 18.0f, 15.0f, 320f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.16f
        ),
        BrainwavePreset(
            id = "v9_exec_travel_jetlag_reset",
            name = "Geschäftsreise- & Hotel-Reset",
            nameEn = "Business Travel & Hotel Reset",
            category = ProgramCategory.EXECUTIVE,
            description = "Monaurale Erholung nach Flug, Zug oder Messetag (12,5 → 6,5 → 10,5 Hz) mit sanftem Regen — funktioniert ideal ohne Kopfhörer im Hotelzimmer.",
            descriptionEn = "Monaural recovery after flights, trains or conference days (12.5 → 6.5 → 10.5 Hz) with soft rain — ideal without headphones in a hotel room.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v9_ex7_1", "Reise-Unruhe ablegen", 6, 12.5f, 8.5f, 210f, 0.54f),
                stage("v9_ex7_2", "Theta-Erholung", 12, 8.5f, 6.5f, 174f, 0.56f),
                stage("v9_ex7_3", "Frische Ankunft", 7, 6.5f, 10.5f, 256f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.24f
        ),
        BrainwavePreset(
            id = "v9_exec_evening_leadership_off",
            name = "Führungs-Feierabend & Mentales Abschalten",
            nameEn = "Executive Sign-Off & Mental Unwind",
            category = ProgramCategory.EXECUTIVE,
            description = "Zieht eine klare Grenze zwischen Verantwortung im Job und erholsamem Privatabend: bilaterales Abgleiten von 15 auf 6,2 Hz am Kaminfeuer.",
            descriptionEn = "Draws a clean boundary between leadership duty and personal rest: bilateral gliding from 15 down to 6.2 Hz beside a warm fire.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v9_ex8_1", "Verantwortung parken", 7, 15.0f, 10.0f, 220f, 0.54f),
                stage("v9_ex8_2", "Weicher Feierabend", 11, 10.0f, 7.2f, 192f, 0.56f),
                stage("v9_ex8_3", "Freier Kopf", 7, 7.2f, 6.2f, 174f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.26f
        )
    )
}
