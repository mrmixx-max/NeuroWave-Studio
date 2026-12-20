package com.example.model

/**
 * Vol. 21 — Einzigartige Klang-Expeditionen, Synästhesie & Seltene Bewusstseins-Architekturen (36 Programme):
 *   A. Synästhesie, Zeitwahrnehmung & Traum-Architekturen (6 — FRONTIER 2, CREATIVITY 1, DEPTH 1, ALCHEMIE 2)
 *   B. Goldener Schnitt, Epsilon-Stille & Kosmische Geometrie (6 — GOETTLICH 3, FRONTIER 2, MEDITATION 1)
 *   C. Paradoxes Denken, Einfallsketten & Erfindergeist (6 — COGNITION 2, FOCUS 1, CREATIVITY 2, LEARNING 1)
 *   D. Natur-Welten, Elementar-Räume & Akustische Expeditionen (6 — DIGITAL_DETOX 2, HEALTH 1, EQUILIBRIUM 1, ENERGY 1, FLOW 1)
 *   E. Seltene Innere Zustände & Seelische Alchemie (6 — THERAPIE 1, ALCHEMIE 1, DEPTH 1, MOOD 2, CHAKRA 1)
 *   F. Nacht-Kosmologie, Tiefschlaf & Souveräne Stille (6 — SLEEP 2, ENERGY 1, GOETTLICH 1, SOVEREIGN 1, CHAKRA 1)
 *
 * Meilenstein: 600 + 36 = 636 eingebaute Mehrphasen-Programme,
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_unique_v21.rs`.
 */
object UniqueExpeditionsPresetsV21 {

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
        // A. SYNÄSTHESIE, ZEITWAHRNEHMUNG & TRAUM-ARCHITEKTUREN — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v21_uq_zeitdehnung_zeitlupe",
            name = "Zeitlupe & Innere Zeitdehnung",
            nameEn = "Slow-Motion & Time Dilation Drift",
            category = ProgramCategory.FRONTIER,
            description = "Eine 4-stufige Dekompression des Zeitempfindens: über den dunklen Ereignishorizont (396 Hz) verlangsamt sich der Puls von 12 über 7,83 und 4,2 Hz bis in schwebende 0,4 Hz Epsilon-Weite.",
            descriptionEn = "A 4-stage unfolding of perceived time: riding Event Horizon (396 Hz), tempo eases from 12 through 7.83 and 4.2 Hz down into floating 0.4 Hz epsilon stillness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_zd_1", "Takt abbremsen (7,83 Hz)", 6, 12.0f, 7.83f, 198f, 0.52f),
                stage("v21_zd_2", "Gedehnte Dämmerung (4,2 Hz)", 9, 7.83f, 4.2f, 198f, 0.54f),
                stage("v21_zd_3", "Tiefe Zeitlupe (0,4 Hz)", 11, 4.2f, 0.4f, 99f, 0.56f),
                stage("v21_zd_4", "Sanfte Rückkehr (7,83 Hz)", 6, 0.4f, 7.83f, 198f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 5
        ),
        BrainwavePreset(
            id = "v21_uq_syn_farbenhoeren",
            name = "Synästhesie · Klangfarben sehen",
            nameEn = "Synesthesia · Hearing in Color",
            category = ProgramCategory.CREATIVITY,
            description = "Ein seltenes Kopplungsspiel aus tiefer Bildvorstellung und hellem Oberton-Funke: Aurora Borealis (528 Hz) pendelt von 10,8 in 6,8 Hz Theta, blitzt kurz mit 40 Hz Gamma auf und landet in offener Klarheit.",
            descriptionEn = "A rare blend of vivid imagery and crystalline overtones: Aurora Borealis (528 Hz) dips from 10.8 into 6.8 Hz theta, sparks briefly with 40 Hz gamma, and lands in open clarity.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v21_sf_1", "Blick hinter den Lidern", 5, 10.8f, 8.2f, 264f, 0.50f),
                stage("v21_sf_2", "Farben-Theta (6,8 Hz)", 10, 8.2f, 6.8f, 264f, 0.54f),
                stage("v21_sf_3", "Prisma-Funke (40 Hz)", 6, 6.8f, 14.0f, 528f, 0.42f, gamma = true),
                stage("v21_sf_4", "Nachglühen (9,6 Hz)", 6, 14.0f, 9.6f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v21_uq_schwebender_bibliothekssaal",
            name = "Die unendliche Bibliothek · Echo der Ideen",
            nameEn = "The Infinite Library · Echo of Ideas",
            category = ProgramCategory.DEPTH,
            description = "Für ruhige Streifzüge durch eigene Erinnerungen, Bücher und Lebensfragen: das zeitlose Akasha-Archiv (528 Hz) trägt eine samtige Schleife von 9,5 über 5,4 zurück zu 8,8 Hz.",
            descriptionEn = "Made for unhurried wandering across memories, books, and big questions: timeless Akasha Archive (528 Hz) carries a velvety arc from 9.5 through 5.4 back to 8.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_sb_1", "Halle betreten", 6, 9.5f, 7.2f, 132f, 0.52f),
                stage("v21_sb_2", "Stilles Archiv (5,4 Hz)", 16, 7.2f, 5.4f, 264f, 0.55f),
                stage("v21_sb_3", "Gedanken mitnehmen", 6, 5.4f, 8.8f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v21_uq_palimpsest_erinnerung",
            name = "Palimpsest · Erinnerungen neu weben",
            nameEn = "Memory Palimpsest · Reweaving Stories",
            category = ProgramCategory.ALCHEMIE,
            description = "Schwebender Shepard-Drift (Hyperraum 417 Hz) begleitet vier behutsame Phasen von 10,2 über den Goldenen Schnitt (6,18 Hz) und 4,8 Hz bis zu klarem Neubeginn.",
            descriptionEn = "Levitating Shepard drift (Hyperspace Drift 417 Hz) guides four gentle layers from 10.2 through golden-ratio 6.18 Hz and 4.8 Hz into fresh perspective.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v21_pe_1", "Alte Schichten lösen", 6, 10.2f, 7.4f, 104.25f, 0.52f),
                stage("v21_pe_2", "Phi-Schwelle (6,18 Hz)", 9, 7.4f, 6.18f, 208.5f, 0.54f),
                stage("v21_pe_3", "Tiefe Umschichtung (4,8 Hz)", 10, 6.18f, 4.8f, 208.5f, 0.55f),
                stage("v21_pe_4", "Klare Neuschrift (9,4 Hz)", 6, 4.8f, 9.4f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 7
        ),
        BrainwavePreset(
            id = "v21_uq_nachtzug_transkontinental",
            name = "Transkontinentaler Nachtzug im Regen",
            nameEn = "Transcontinental Night Train in Rain",
            category = ProgramCategory.ALCHEMIE,
            description = "Poetische Abend-Reise ohne Ziel: Kometen-Schweif (528 Hz) verschmilzt mit feinem Sommerregen und gleitet über vier Stufen von 9,8 bis in warme 2,2 Hz Halbschlaf-Tiefe.",
            descriptionEn = "Poetic night journey with no destination: Comet Tail (528 Hz) merges with soft rain and glides across four stages from 9.8 into warm 2.2 Hz twilight drift.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v21_nt_1", "Bahnsteig zurücklassen", 5, 9.8f, 7.6f, 132f, 0.52f),
                stage("v21_nt_2", "Fensterlichter (6,4 Hz)", 10, 7.6f, 6.4f, 264f, 0.54f),
                stage("v21_nt_3", "Schlafwagen-Wiege (3,6 Hz)", 12, 6.4f, 3.6f, 132f, 0.55f),
                stage("v21_nt_4", "Tiefe Nachtfahrt (2,2 Hz)", 12, 3.6f, 2.2f, 132f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.34f,
            droneSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v21_uq_luzide_architektur",
            name = "Luzide Traum-Architektur · Realitäts-Anker",
            nameEn = "Lucid Architecture · Awareness Anchor",
            category = ProgramCategory.FRONTIER,
            description = "Klassisches WBTB-Design mit seltenem Gamma-Wecksignal: Orion-Äther (852 Hz) senkt in 4,5 Hz REM-Nähe, setzt ein sanftes 38-Hz-Bewusstseinsfenster und ruht in 5,5 Hz Traumklarheit.",
            descriptionEn = "Precision WBTB architecture with a subtle awareness pulse: Orion Ether (852 Hz) descends to 4.5 Hz REM border, opens a soft 38 Hz lucidity window, and holds 5.5 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v21_la_1", "Körper schlafen lassen", 7, 7.5f, 5.2f, 213f, 0.54f),
                stage("v21_la_2", "REM-Schwelle (4,5 Hz)", 10, 5.2f, 4.5f, 213f, 0.55f),
                stage("v21_la_3", "Luzides Fenster (38 Hz)", 4, 4.5f, 6.2f, 426f, 0.44f, gamma = true),
                stage("v21_la_4", "Wach träumen (5,5 Hz)", 12, 6.2f, 5.5f, 213f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 17
        ),

        // =========================================================================
        // B. GOLDENER SCHNITT, EPSILON-STILLE & KOSMISCHE GEOMETRIE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v21_uq_fibonacci_spirale",
            name = "Fibonacci-Spirale (13 → 8 → 5 → 3 Hz)",
            nameEn = "Fibonacci Spiral (13 → 8 → 5 → 3 Hz)",
            category = ProgramCategory.GOETTLICH,
            description = "Jede Stufe folgt exakt den Fibonacci-Zahlen in Frequenz und Proportion: Goldener Kosmos (414,2 Hz) führt wie eine musikalische Schnecke von wacher 13 Hz bis in zeitlose 3 Hz.",
            descriptionEn = "Each stage steps strictly through Fibonacci frequencies and proportions: Golden Cosmos (414.2 Hz) spirals musically from alert 13 Hz down into timeless 3 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_fb_1", "Oktave 13 → 8 Hz", 5, 13.0f, 8.0f, 207.1f, 0.50f),
                stage("v21_fb_2", "Übergang 8 → 5 Hz", 8, 8.0f, 5.0f, 207.1f, 0.52f),
                stage("v21_fb_3", "Tiefe 5 → 3 Hz", 13, 5.0f, 3.0f, 103.55f, 0.55f),
                stage("v21_fb_4", "Goldener Rückklang (8 Hz)", 5, 3.0f, 8.0f, 207.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 23
        ),
        BrainwavePreset(
            id = "v21_uq_epsilon_nullpunkt_03",
            name = "Tiefster Epsilon-Nullpunkt (0,3 Hz)",
            nameEn = "Deep Epsilon Zero-Point (0.3 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Extrem seltene Ultra-Tiefwellen-Reise für geübte Meditierende: Samt-Vakuum (963 Hz) trägt einen behutsamen Abstieg bis 0,3 Hz — nur ein Herzschlag alle drei Sekunden.",
            descriptionEn = "Rare ultra-low-frequency immersion for seasoned contemplatives: Velvet Void (963 Hz) carries a gentle descent all the way to 0.3 Hz — one wave every three seconds.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_ep_1", "Schumann-Abstieg (3,2 Hz)", 6, 7.83f, 3.2f, 120.375f, 0.54f),
                stage("v21_ep_2", "Delta-Schwelle (0,8 Hz)", 9, 3.2f, 0.8f, 120.375f, 0.55f),
                stage("v21_ep_3", "Epsilon-Stille (0,3 Hz)", 14, 0.8f, 0.3f, 60.1875f, 0.56f),
                stage("v21_ep_4", "Weiches Auftauchen (6,5 Hz)", 6, 0.3f, 6.5f, 120.375f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.32f,
            droneSphereIndex = 20
        ),
        BrainwavePreset(
            id = "v21_uq_schumann_oktaven_leiter",
            name = "Schumann-Oberton-Leiter (7,83 → 31,3 Hz)",
            nameEn = "Schumann Harmonic Ladder (7.83 → 31.3 Hz)",
            category = ProgramCategory.GOETTLICH,
            description = "Klettert durch die ersten vier Erd-Resonanzen (7,83 / 15,66 / 23,49 / 31,32 Hz) über der tiefen Schumann-Nacht (125,28 Hz) — von erdender Ruhe bis leuchtender Klarheit.",
            descriptionEn = "Ascends the first four Earth-cavity harmonics (7.83 / 15.66 / 23.49 / 31.32 Hz) atop Schumann Night (125.28 Hz) — rising from grounded calm to radiant clarity.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v21_sl_1", "Grundton (7,83 Hz)", 6, 7.83f, 7.83f, 125.28f, 0.52f),
                stage("v21_sl_2", "2. Harmonische (15,66 Hz)", 6, 7.83f, 15.66f, 125.28f, 0.48f),
                stage("v21_sl_3", "3. Harmonische (23,49 Hz)", 6, 15.66f, 23.49f, 250.56f, 0.44f),
                stage("v21_sl_4", "4. Harmonische (31,32 Hz)", 6, 23.49f, 31.32f, 250.56f, 0.42f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.24f,
            droneSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v21_uq_platonischer_dodekaeder",
            name = "Platonischer Klang-Dodekaeder",
            nameEn = "Platonic Sound Dodecahedron",
            category = ProgramCategory.GOETTLICH,
            description = "Symmetrische Spiegelung um 6 Hz: Phi-Synchronizität (414,2 Hz) öffnet einen reinen 12 → 6 → 10,8 Hz Resonanzraum für geometrische Stille und Weitblick.",
            descriptionEn = "Symmetrical reflection hinged around 6 Hz: Phi Synchronicity (414.2 Hz) opens a luminous 12 to 6 to 10.8 Hz chamber tuned for geometric stillness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_pd_1", "Seitenflächen öffnen", 6, 12.0f, 8.2f, 207.1f, 0.50f),
                stage("v21_pd_2", "Zentrum-Symmetrie (6 Hz)", 14, 8.2f, 6.0f, 414.2f, 0.52f),
                stage("v21_pd_3", "Kristalline Klarheit (10,8 Hz)", 6, 6.0f, 10.8f, 207.1f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v21_uq_om_monolith_urklang",
            name = "Urklang-Monolith im All",
            nameEn = "Primordial Om Monolith",
            category = ProgramCategory.MEDITATION,
            description = "Gewichtslose Kontemplation rund um das kosmische Om (136,1 Hz): eine 4-phasige Senkung von 10 über 6,18 und 3,4 Hz bis zur fast stillstehenden 0,5-Hz-Glockenweite.",
            descriptionEn = "Weightless contemplation centered on primordial Om (136.1 Hz): a four-phase descent from 10 through 6.18 and 3.4 Hz to nearly motionless 0.5 Hz stillness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_om_1", "Stimme im All (6,18 Hz)", 6, 10.0f, 6.18f, 136.1f, 0.52f),
                stage("v21_om_2", "Tiefe Resonanz (3,4 Hz)", 9, 6.18f, 3.4f, 68.05f, 0.55f),
                stage("v21_om_3", "Monolith-Stille (0,5 Hz)", 12, 3.4f, 0.5f, 68.05f, 0.56f),
                stage("v21_om_4", "Ruhiger Atem (7,83 Hz)", 5, 0.5f, 7.83f, 136.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 21
        ),
        BrainwavePreset(
            id = "v21_uq_sternwarte_zenit",
            name = "Sternwarte unter dem Polar-Zenit",
            nameEn = "Observatory Beneath the Polar Zenith",
            category = ProgramCategory.FRONTIER,
            description = "Für staunende, glasklare Erkenntnis unter offenem Nachthimmel: Andromeda-Kammerton (432 Hz) verbindet ruhiges 7,4 Hz Staunen mit einem weiten 40-Hz-Gamma-Ausblick.",
            descriptionEn = "Built for awe-filled, crystal perception under open night skies: Andromeda Concert Pitch (432 Hz) links serene 7.4 Hz wonder with a luminous 40 Hz gamma vista.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v21_sz_1", "Kuppel öffnen (11,2 Hz)", 5, 11.2f, 8.6f, 216f, 0.50f),
                stage("v21_sz_2", "Nachthimmel-Weite (7,4 Hz)", 12, 8.6f, 7.4f, 216f, 0.52f),
                stage("v21_sz_3", "Sternen-Synthese (40 Hz)", 8, 7.4f, 14.0f, 432f, 0.44f, gamma = true)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 9
        ),

        // =========================================================================
        // C. PARADOXES DENKEN, EINFALLSKETTEN & ERFINDERGEIST — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v21_uq_aha_pendel_theta_gamma",
            name = "Das Heureka-Pendel (Theta ↔ Gamma)",
            nameEn = "The Eureka Pendulum (Theta ↔ Gamma)",
            category = ProgramCategory.COGNITION,
            description = "Ungewöhnliche Doppelschwingung für hartnäckige Denkrätsel: wechselt gezielt zwischen 6,2 Hz Inkubation und scharfer 40-Hz-Gamma-Zündung über dem Omniscience-Halo (741 Hz).",
            descriptionEn = "Distinctive double-oscillation for stubborn puzzles: alternates deliberately between 6.2 Hz incubation and crisp 40 Hz gamma ignition above Omniscience Halo (741 Hz).",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v21_hp_1", "Problem einweichen (6,2 Hz)", 7, 10.5f, 6.2f, 185.25f, 0.52f),
                stage("v21_hp_2", "Erster Gamma-Blitz (40 Hz)", 5, 6.2f, 15.0f, 370.5f, 0.43f, gamma = true),
                stage("v21_hp_3", "Zweite Tiefe (6,2 Hz)", 7, 15.0f, 6.2f, 185.25f, 0.54f),
                stage("v21_hp_4", "Durchbruch bündeln (13,5 Hz)", 6, 6.2f, 13.5f, 370.5f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v21_uq_spiegelwelt_perspektive",
            name = "Spiegelwelt · Alle Annahmen umkehren",
            nameEn = "Mirror World · Invert Every Assumption",
            category = ProgramCategory.COGNITION,
            description = "Speziell fürs Gegen-den-Strich-Denken: Paradox-Äther (417 Hz) lässt Gedanken über 11 → 6,8 → 14,2 Hz die Seiten tauschen und verborgene blinde Flecken aufspüren.",
            descriptionEn = "Crafted for contrarian inversion thinking: Paradox Aether (417 Hz) swings smoothly from 11 through 6.8 to 14.2 Hz to expose hidden blind spots.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v21_sw_1", "Gewohnheit spiegeln", 6, 11.0f, 8.0f, 104.25f, 0.52f),
                stage("v21_sw_2", "Umkehr-Raum (6,8 Hz)", 12, 8.0f, 6.8f, 208.5f, 0.54f),
                stage("v21_sw_3", "Neue Regel prüfen (14,2 Hz)", 8, 6.8f, 14.2f, 208.5f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 5
        ),
        BrainwavePreset(
            id = "v21_uq_schach_blinde_vorstellung",
            name = "Blindschach & Inneres Vorstellungsbrett",
            nameEn = "Blindfold Chess & Mental Board",
            category = ProgramCategory.FOCUS,
            description = "Schärft räumliches Arbeitsgedächtnis und Vorausdenken ohne Papier: das reine Astral-Schachbrett (432 Hz) trägt ruhige 11,8 → 14,6 → 10,5 Hz.",
            descriptionEn = "Sharpens spatial working memory and multi-move foresight without paper: pure Astral Chessboard (432 Hz) sustains steady 11.8 to 14.6 to 10.5 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v21_sc_1", "Brett scharf stellen", 5, 11.8f, 13.0f, 216f, 0.48f),
                stage("v21_sc_2", "Varianten-Tiefe (14,6 Hz)", 18, 13.0f, 14.6f, 432f, 0.44f),
                stage("v21_sc_3", "Stellung ruhig sichern", 5, 14.6f, 10.5f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v21_uq_musikalische_fraktale",
            name = "Fraktale Improvisation & Äther-Harfe",
            nameEn = "Fractal Improvisation & Dark Harp",
            category = ProgramCategory.CREATIVITY,
            description = "Für spontanes Komponieren, Malen oder freie Musterfindung: Dunkle Äther-Harfe (639 Hz) atmet in vier leichten Wellen zwischen 10,4, 7,2, 11,6 und 9,4 Hz.",
            descriptionEn = "Built for spontaneous composing, painting, or visual sketching: Dark Aether Harp (639 Hz) breathes in four gentle waves across 10.4, 7.2, 11.6, and 9.4 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v21_mf_1", "Erste Linie werfen", 5, 10.4f, 8.2f, 159.75f, 0.50f),
                stage("v21_mf_2", "Motiv-Echo (7,2 Hz)", 9, 8.2f, 7.2f, 319.5f, 0.52f),
                stage("v21_mf_3", "Variation weiten (11,6 Hz)", 9, 7.2f, 11.6f, 319.5f, 0.48f),
                stage("v21_mf_4", "Form runden (9,4 Hz)", 5, 11.6f, 9.4f, 159.75f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v21_uq_erfinder_nachtwerkstatt",
            name = "Nachtwerkstatt der unmöglichen Ideen",
            nameEn = "Midnight Atelier of Impossible Ideas",
            category = ProgramCategory.CREATIVITY,
            description = "Wenn der Tag still ist, werden gewagte Entwürfe möglich: Sternenstaub-FM (417 Hz) senkt zunächst tief in 5,8 Hz Phantasie und schärft dann präzise auf 14,5 Hz.",
            descriptionEn = "When the world goes quiet, bold concepts finally surface: Stardust FM (417 Hz) dips into 5.8 Hz imagination before crystallizing sharp at 14.5 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v21_en_1", "Innere Zensur abschalten", 5, 11.0f, 7.5f, 104.25f, 0.52f),
                stage("v21_en_2", "Wilde Entwürfe (5,8 Hz)", 11, 7.5f, 5.8f, 208.5f, 0.54f),
                stage("v21_en_3", "Bauplan schärfen (14,5 Hz)", 9, 5.8f, 14.5f, 208.5f, 0.45f),
                stage("v21_en_4", "Skizze schließen (10,2 Hz)", 5, 14.5f, 10.2f, 104.25f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v21_uq_sprachen_poesie_traeumen",
            name = "Denken in einer neuen Sprache",
            nameEn = "Dreaming in a New Language",
            category = ProgramCategory.LEARNING,
            description = "Löst das Übersetzen im Kopf auf: Genesis-Harfe (639 Hz) gleitet weich in 7,4 Hz Klangmelodie und festigt freies Sprachgefühl bei 12,2 Hz.",
            descriptionEn = "Dissolves word-by-word translation in your head: Genesis Harp (639 Hz) melts into 7.4 Hz cadence before anchoring effortless fluency at 12.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_sp_1", "Klangfarbe aufnehmen", 5, 10.6f, 8.2f, 159.75f, 0.50f),
                stage("v21_sp_2", "Sprachmelodie (7,4 Hz)", 14, 8.2f, 7.4f, 319.5f, 0.52f),
                stage("v21_sp_3", "Freies Sprechen (12,2 Hz)", 7, 7.4f, 12.2f, 319.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 24
        ),

        // =========================================================================
        // D. NATUR-WELTEN, ELEMENTAR-RÄUME & AKUSTISCHE EXPEDITIONEN — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v21_uq_polarmeer_eiskristall",
            name = "Polarmeer & Treibende Eisschollen",
            nameEn = "Arctic Sea & Drifting Ice Floes",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Klare, kühle Weite zum sofortigen Kopfreinigen: Neptun-Klarheit (741 Hz) wäscht Bildschirmrauschen mit ruhigen 10 → 7,2 → 8,8 Hz hinweg.",
            descriptionEn = "Cool, expansive air for instant mental rinsing: Neptune Clarity (741 Hz) clears screen haze with steady 10 to 7.2 to 8.8 Hz waves.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_pm_1", "Reizhitze abkühlen", 5, 10.0f, 8.0f, 185.25f, 0.52f),
                stage("v21_pm_2", "Polar-Stille (7,2 Hz)", 14, 8.0f, 7.2f, 370.5f, 0.54f),
                stage("v21_pm_3", "Kristallklar öffnen", 5, 7.2f, 8.8f, 185.25f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.32f,
            droneSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v21_uq_regenwald_daemmerung_chor",
            name = "Nebelwald · Erstes Morgenlicht",
            nameEn = "Cloud Forest · First Light",
            category = ProgramCategory.HEALTH,
            description = "Erweckt Körper und Sinne sanft wie Tau auf Farnen: Mooswald-Dämmerung (256 Hz) atmet weich von 9,6 über 6,8 in frische 9,2 Hz Vitalität.",
            descriptionEn = "Wakes body and senses gently like dew on ferns: Moss Forest Dawn (256 Hz) breathes smoothly from 9.6 through 6.8 to fresh 9.2 Hz vitality.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_rw_1", "Morgennebel einatmen", 5, 9.6f, 7.4f, 128f, 0.54f),
                stage("v21_rw_2", "Moos-Tiefe (6,8 Hz)", 13, 7.4f, 6.8f, 256f, 0.54f),
                stage("v21_rw_3", "Frisches Tageslicht", 5, 6.8f, 9.2f, 256f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.32f,
            divineSphereIndex = 44
        ),
        BrainwavePreset(
            id = "v21_uq_wuestennacht_stille",
            name = "Wüstennacht · Absolute Horizont-Stille",
            nameEn = "Desert Night · Absolute Horizon",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Minimalistischer als alles Alltägliche: Vakuum-Stille (741 Hz) nimmt vier Stufen lang jedes Echo fort bis auf stille 3,8 Hz und kehrt ruhig bei 7,83 Hz ein.",
            descriptionEn = "More minimalist than everyday silence: Vacuum Silence (741 Hz) peels away every echo across four stages to 3.8 Hz, resting gently at 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_wn_1", "Lärm hinter den Dünen", 5, 9.4f, 7.2f, 185.25f, 0.52f),
                stage("v21_wn_2", "Sternenweite (6,0 Hz)", 9, 7.2f, 6.0f, 370.5f, 0.54f),
                stage("v21_wn_3", "Sandstille (3,8 Hz)", 10, 6.0f, 3.8f, 185.25f, 0.56f),
                stage("v21_wn_4", "Nachtluft (7,83 Hz)", 5, 3.8f, 7.83f, 185.25f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.NONE,
            defaultCrossfade = 0.14f,
            droneSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v21_uq_glasharmonika_gletscher",
            name = "Gletscherhalle & Glasharmonika",
            nameEn = "Glacier Hall & Glass Harmonica",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Schwerelose Glasklänge auf Pulsar-Wiege (285 Hz): richtet überhitzte Gedanken sanft auf ruhige 10,2 → 7,83 → 9,6 Hz Mitte aus.",
            descriptionEn = "Weightless glass resonance on Pulsar Cradle (285 Hz): cools overheated thoughts smoothly into poised 10.2 to 7.83 to 9.6 Hz equilibrium.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_gh_1", "Glasraum betreten", 5, 10.2f, 8.6f, 142.5f, 0.52f),
                stage("v21_gh_2", "Kühle Mitte (7,83 Hz)", 12, 8.6f, 7.83f, 285f, 0.54f),
                stage("v21_gh_3", "Ausgeglichen strahlen", 5, 7.83f, 9.6f, 285f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v21_uq_feuerberg_schmiede_energie",
            name = "Vulkan-Schmiede · Urfeuer-Antrieb",
            nameEn = "Volcanic Forge · Primal Ignition",
            category = ProgramCategory.ENERGY,
            description = "Kraftvolle, warme Zündung statt kalter Hektik: Vulkan-Herz (174 Hz) schmiedet über vier Stufen von 9 über 14 und 18,5 Hz satte, zentrierte 13,8 Hz Tatkraft.",
            descriptionEn = "Warm, grounded power instead of jittery rush: Volcanic Hearth (174 Hz) forges four rising waves from 9 through 14 and 18.5 Hz into steady 13.8 Hz drive.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v21_fs_1", "Glut wecken (14 Hz)", 4, 9.0f, 14.0f, 87f, 0.48f),
                stage("v21_fs_2", "Hochofen (18,5 Hz)", 6, 14.0f, 18.5f, 174f, 0.42f),
                stage("v21_fs_3", "Form schlagen (16 Hz)", 5, 18.5f, 16.0f, 174f, 0.44f),
                stage("v21_fs_4", "Feste Kraft (13,8 Hz)", 4, 16.0f, 13.8f, 174f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 50
        ),
        BrainwavePreset(
            id = "v21_uq_korallenriff_unterwasser",
            name = "Schwereloses Korallenriff · Strömungs-Flow",
            nameEn = "Weightless Coral Reef · Current Flow",
            category = ProgramCategory.FLOW,
            description = "Tänzerische Leichtigkeit ohne Anstrengung: Venus-Orbit (639 Hz) trägt gleitende 10,4 → 8,6 → 11,2 Hz wie ein sanfter Auftrieb im klaren Wasser.",
            descriptionEn = "Buoyant ease without friction: Venus Orbit (639 Hz) carries gliding 10.4 to 8.6 to 11.2 Hz like gentle lift through crystal water.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v21_kr_1", "Abtauchen in Leichtigkeit", 5, 10.4f, 9.0f, 159.75f, 0.50f),
                stage("v21_kr_2", "Strömungs-Wiege (8,6 Hz)", 14, 9.0f, 8.6f, 319.5f, 0.50f),
                stage("v21_kr_3", "Heiterer Flow (11,2 Hz)", 6, 8.6f, 11.2f, 319.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 13
        ),

        // =========================================================================
        // E. SELTENE INNERE ZUSTÄNDE & SEELISCHE ALCHEMIE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v21_uq_kintsugi_goldnaht",
            name = "Kintsugi · Brüche mit Gold veredeln",
            nameEn = "Kintsugi · Mending Cracks in Gold",
            category = ProgramCategory.THERAPIE,
            description = "Sanfte Begleitung für Selbstannahme nach Rückschlägen: Lotus-Teich (417 Hz) führt behutsam über vier Stufen von 9,5 über 6,2 und 7,83 zurück in ruhige 9,4 Hz Stärke.",
            descriptionEn = "Tender space for self-acceptance after setbacks: Moonlit Lotus Pond (417 Hz) walks gently through 9.5, 6.2, and 7.83 into quiet 9.4 Hz wholeness.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v21_kg_1", "Risse würdevoll ansehen", 6, 9.5f, 7.2f, 104.25f, 0.52f),
                stage("v21_kg_2", "Goldnaht-Tiefe (6,2 Hz)", 10, 7.2f, 6.2f, 208.5f, 0.55f),
                stage("v21_kg_3", "Halt spüren (7,83 Hz)", 8, 6.2f, 7.83f, 208.5f, 0.54f),
                stage("v21_kg_4", "Gestärkt weitergehen", 5, 7.83f, 9.4f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v21_uq_ego_weitung_horizont",
            name = "Panorama-Bewusstsein · Grenzen weiten",
            nameEn = "Panoramic Awareness · Softening Edges",
            category = ProgramCategory.ALCHEMIE,
            description = "Kosmischer Chor (528 Hz) verwandelt enge Gedankenkreise in weites Panorama: vier behutsame Phasen von 9,8 über 5,6 und 4,2 bis in warme 8,5 Hz Offenheit.",
            descriptionEn = "Cosmic Choir (528 Hz) dissolves narrow loops into vast panorama: four gentle phases from 9.8 through 5.6 and 4.2 into warm 8.5 Hz openness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_ew_1", "Enge lockern (7,2 Hz)", 6, 9.8f, 7.2f, 132f, 0.52f),
                stage("v21_ew_2", "Weite Ebene (5,6 Hz)", 10, 7.2f, 5.6f, 264f, 0.55f),
                stage("v21_ew_3", "Grenzenlos ruhen (4,2 Hz)", 10, 5.6f, 4.2f, 132f, 0.56f),
                stage("v21_ew_4", "Klar landen (8,5 Hz)", 6, 4.2f, 8.5f, 264f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v21_uq_zeitzeuge_ahnenspur",
            name = "Stiller Dialog mit dem künftigen Selbst",
            nameEn = "Quiet Letter to Your Future Self",
            category = ProgramCategory.DEPTH,
            description = "Ein Raum voller Klarheit für große Wendepunkte: Seelen-Spiegel (852 Hz) senkt den Blick in 5,8 Hz Innenschau und hebt ihn gelassen auf 9,6 Hz.",
            descriptionEn = "Intimate clarity for turning points in life: Soul Mirror (852 Hz) draws attention down into 5.8 Hz reflection before rising calmly to 9.6 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_za_1", "Eile abstreifen", 6, 9.2f, 7.0f, 213f, 0.52f),
                stage("v21_za_2", "Zukunfts-Stimme (5,8 Hz)", 14, 7.0f, 5.8f, 213f, 0.54f),
                stage("v21_za_3", "Klare Entscheidung (9,6 Hz)", 6, 5.8f, 9.6f, 213f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v21_uq_heiterkeit_schwerelos",
            name = "Unbedingte Leichtigkeit & Stilles Lachen",
            nameEn = "Weightless Unspoken Joy",
            category = ProgramCategory.MOOD,
            description = "Leuchtende Dur-Add9-Harfen (Elysium-Horizont 528 Hz) und federnde 9,6 → 12,4 → 10,8 Hz Alpha-Freude — wie ein goldener Nachmittag ohne Pflichten.",
            descriptionEn = "Luminous major-add9 harps (Elysium Horizon 528 Hz) with buoyant 9.6 to 12.4 to 10.8 Hz alpha lift — like a golden afternoon free of errands.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v21_hs_1", "Stirn aufhellen", 4, 9.6f, 11.2f, 132f, 0.50f),
                stage("v21_hs_2", "Leichtigkeit (12,4 Hz)", 10, 11.2f, 12.4f, 264f, 0.48f),
                stage("v21_hs_3", "Heiteres Nachleuchten", 5, 12.4f, 10.8f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 52
        ),
        BrainwavePreset(
            id = "v21_uq_melancholie_veredeln",
            name = "Süße Melancholie in Ruhe verwandeln",
            nameEn = "Alchemy of Gentle Melancholy",
            category = ProgramCategory.MOOD,
            description = "Drängt traurige Stimmungen nicht weg, sondern gibt ihnen Würde und Wärme: Nachtnebel-Add9 (396 Hz) begleitet vier ruhige Schritte von 9 über 5,9 in getragene 9,8 Hz.",
            descriptionEn = "Honors tender sadness instead of forcing cheer: Night Nebula Add9 (396 Hz) holds four warm steps from 9 through 5.9 into serene 9.8 Hz stillness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_mv_1", "Stimmung willkommen heißen", 5, 9.0f, 7.2f, 198f, 0.54f),
                stage("v21_mv_2", "Warme Tiefe (5,9 Hz)", 10, 7.2f, 5.9f, 198f, 0.55f),
                stage("v21_mv_3", "Milde Klärung (7,83 Hz)", 8, 5.9f, 7.83f, 198f, 0.54f),
                stage("v21_mv_4", "Ruhig weitergehen", 5, 7.83f, 9.8f, 198f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 6
        ),
        BrainwavePreset(
            id = "v21_uq_prana_stille_flamme",
            name = "Unbewegte Kerzenflamme (Trataka)",
            nameEn = "Still Candle Flame (Trataka)",
            category = ProgramCategory.CHAKRA,
            description = "Für einpunktige Schau auf eine Kerze oder einen gedachten Lichtpunkt: Kundalini-Strom (963 Hz) beruhigt von 10 über 6,8 in samtige 8,4 Hz Präsenz.",
            descriptionEn = "Tailored for single-pointed gazing at a flame or inner light: Kundalini Current (963 Hz) stills attention from 10 through 6.8 to velvety 8.4 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_pf_1", "Blick ruhig sammeln", 5, 10.0f, 8.0f, 120.375f, 0.52f),
                stage("v21_pf_2", "Innere Flamme (6,8 Hz)", 14, 8.0f, 6.8f, 240.75f, 0.54f),
                stage("v21_pf_3", "Leuchtende Ruhe (8,4 Hz)", 6, 6.8f, 8.4f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 33
        ),

        // =========================================================================
        // F. NACHT-KOSMOLOGIE, TIEFSCHLAF & SOUVERÄNE STILLE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v21_uq_tiefsee_graben_delta",
            name = "Marianengraben · Schwereloses Delta",
            nameEn = "Mariana Trench · Weightless Delta",
            category = ProgramCategory.SLEEP,
            description = "Tiefstes Gravitations-Fundament für ungestörten Nachtschlaf: Obsidian-Nebel (174 Hz) führt über vier behutsame Stufen von 8,5 bis in ruhige 0,9 Hz.",
            descriptionEn = "Deepest gravitational anchor for unbroken rest: Obsidian Nebula (174 Hz) glides gently across four nocturnal layers from 8.5 down to serene 0.9 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_tg_1", "Oberfläche verlassen (4,2 Hz)", 6, 8.5f, 4.2f, 87f, 0.54f),
                stage("v21_tg_2", "Dämmerzone (2,1 Hz)", 10, 4.2f, 2.1f, 87f, 0.55f),
                stage("v21_tg_3", "Tiefsee-Ruhe (0,9 Hz)", 16, 2.1f, 0.9f, 43.5f, 0.56f),
                stage("v21_tg_4", "Geborgener Schlaf (1,2 Hz)", 10, 0.9f, 1.2f, 43.5f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.34f,
            droneSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v21_uq_schwarzes_loch_wiege",
            name = "Ereignishorizont · Dunkle Schlafwiege",
            nameEn = "Dark Cradle · Midnight Delta Drift",
            category = ProgramCategory.SLEEP,
            description = "Samtige Moll-Stille gegen rasende Nachtgedanken: Erebus-Samt (174 Hz) bremst sanft über 8,8, 4,8 und 2,4 Hz in tiefe 1,2-Hz-Geborgenheit.",
            descriptionEn = "Velvety nocturnal hush against racing thoughts: Erebus Velvet (174 Hz) eases softly through 8.8, 4.8, and 2.4 Hz into reassuring 1.2 Hz delta.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_sl2_1", "Stimmen dimmen (4,8 Hz)", 6, 8.8f, 4.8f, 87f, 0.54f),
                stage("v21_sl2_2", "Samt-Sinkflug (2,4 Hz)", 11, 4.8f, 2.4f, 87f, 0.55f),
                stage("v21_sl2_3", "Dunkle Wiege (1,2 Hz)", 16, 2.4f, 1.2f, 43.5f, 0.56f),
                stage("v21_sl2_4", "Ruhiges Halten (1,5 Hz)", 10, 1.2f, 1.5f, 43.5f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.34f,
            droneSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v21_uq_quasar_morgengrauen",
            name = "Quasar-Aufgang · Kristall-Erwachen",
            nameEn = "Quasar Dawn · Crystalline Wakeup",
            category = ProgramCategory.ENERGY,
            description = "Wie ein klarer Sternenaufgang über dem Horizont: Quasar-Tiefenlicht (285 Hz) hebt sanft aber entschlossen von 7,83 über 13,5 in wache 17,5 Hz.",
            descriptionEn = "Like first starlight breaking clear over the horizon: Quasar Deep Light (285 Hz) lifts cleanly from 7.83 through 13.5 to bright 17.5 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v21_qd_1", "Morgenluft (10,5 Hz)", 4, 7.83f, 11.2f, 142.5f, 0.48f),
                stage("v21_qd_2", "Licht-Aufgang (13,5 Hz)", 6, 11.2f, 14.2f, 285f, 0.45f),
                stage("v21_qd_3", "Kristall-Wachheit (17,5 Hz)", 6, 14.2f, 17.5f, 285f, 0.42f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            droneSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v21_uq_kathedralen_nachtorgel",
            name = "Kathedrale um Mitternacht · Orgel-Atem",
            nameEn = "Midnight Cathedral · Organ Breath",
            category = ProgramCategory.GOETTLICH,
            description = "Majestätische Andacht ohne Worte: der sechsstimmige Engel-Chor der Seraphim-Kathedrale (963 Hz) atmet über 9,2 → 5,2 → 7,83 Hz tiefen Frieden.",
            descriptionEn = "Wordless midnight majesty: the six-voice choir of Seraphim Cathedral (963 Hz) breathes deep sanctuary across 9.2 to 5.2 to 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_ko_1", "Gewölbe spüren", 6, 9.2f, 6.8f, 240.75f, 0.54f),
                stage("v21_ko_2", "Mitternachts-Andacht (5,2 Hz)", 15, 6.8f, 5.2f, 240.75f, 0.55f),
                stage("v21_ko_3", "Stiller Segen (7,83 Hz)", 6, 5.2f, 7.83f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 46
        ),
        BrainwavePreset(
            id = "v21_uq_einsamer_koenig_stille",
            name = "Souveräne Einsamkeit · Unerschüttert",
            nameEn = "Sovereign Solitude · Unshaken",
            category = ProgramCategory.SOVEREIGN,
            description = "Allein mit sich selbst in vollkommener Ruhe: Krone der Einsamkeit (136,1 Hz) trägt eine schlichte, unerschütterliche Achse von 10,4 → 7,83 → 10 Hz.",
            descriptionEn = "At complete ease in your own company: Crown of Solitude (136.1 Hz) sustains a quiet, unshaken axis from 10.4 through 7.83 to 10 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v21_ek_1", "Alle Rollen ablegen", 6, 10.4f, 8.6f, 68.05f, 0.52f),
                stage("v21_ek_2", "Unerschütterte Achse (7,83 Hz)", 14, 8.6f, 7.83f, 136.1f, 0.54f),
                stage("v21_ek_3", "Klar zurück in die Welt", 5, 7.83f, 10.0f, 136.1f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v21_uq_sternentor_kohaerenz",
            name = "Sieben-Sterne-Kohärenzbrücke",
            nameEn = "Seven-Star Coherence Bridge",
            category = ProgramCategory.CHAKRA,
            description = "Seltene Aufstiegs-Sinfonie über Kronen-Singularität (963 Hz): erdet bei 7,83 Hz, harmonisiert bei 10,5 Hz, vertieft in 6,4 Hz und krönt mit heller 40-Hz-Gamma-Kopplung.",
            descriptionEn = "Rare ascending symphony on Crown Singularity (963 Hz): grounds at 7.83 Hz, opens at 10.5 Hz, deepens to 6.4 Hz, and crowns with bright 40 Hz gamma.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v21_sk_1", "Erd-Anker (7,83 Hz)", 6, 7.83f, 7.83f, 120.375f, 0.52f),
                stage("v21_sk_2", "Herz-Weite (10,5 Hz)", 8, 7.83f, 10.5f, 240.75f, 0.50f),
                stage("v21_sk_3", "Stirn-Stille (6,4 Hz)", 8, 10.5f, 6.4f, 240.75f, 0.54f),
                stage("v21_sk_4", "Kronen-Synthese (40 Hz)", 7, 6.4f, 14.0f, 481.5f, 0.44f, gamma = true)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 19
        )
    )
}
