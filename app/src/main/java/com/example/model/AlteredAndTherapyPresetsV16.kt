package com.example.model

/**
 * Vol. 16 — Bewusstseins-Alchemie & Psychotherapie-Begleitung (36 neue Mehrphasen-Programme):
 *   A. Bewusstseins-Alchemie & rein akustische Emulation (18 Programme — Kategorie ALCHEMIE)
 *   B. Psychotherapie & Innere Arbeit (18 Programme — Kategorie THERAPIE)
 *
 * Hinweis: Alle Alchemie-Presets sind rein akustische, substanzfreie Klang-Emulationen.
 * Alle Therapie-Presets sind begleitende Entspannungs- und Reflexionshilfen und
 * ersetzen keine ärztliche oder psychotherapeutische Behandlung.
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_altered_therapy_v16.rs`.
 */
object AlteredAndTherapyPresetsV16 {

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
        // A. BEWUSSTSEINS-ALCHEMIE & REIN AKUSTISCHE EMULATION — 18 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v16_alt_lucid_kaleidoskop",
            name = "Luzides Kaleidoskop · Psychedelik-Resonanz",
            nameEn = "Lucid Kaleidoscope · Psychedelic Resonance",
            category = ProgramCategory.ALCHEMIE,
            description = "Rein akustische Emulation ohne Substanzen: gleitet aus wachem Alpha (10,5 Hz) in weites 5,5-Hz-Theta, entzündet feine 40-Hz-Gamma-Spitzen über dem Astral-Schachbrett (432 Hz) und holt dich geerdet bei 7,83 Hz zurück.",
            descriptionEn = "Purely acoustic, substance-free emulation: glides from alert alpha (10.5 Hz) into expansive 5.5 Hz theta, sparks delicate 40 Hz gamma shimmer across Astral Chessboard (432 Hz), and grounds you gently at 7.83 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v16_lk_1", "Auftakt & Sinnesöffnung", 6, 10.5f, 7.5f, 216f, 0.50f),
                stage("v16_lk_2", "Theta-Kaleidoskop (5,5 Hz)", 12, 7.5f, 5.5f, 432f, 0.48f),
                stage("v16_lk_3", "40-Hz-Prisma-Peak", 10, 5.5f, 6.8f, 432f, 0.45f, gamma = true),
                stage("v16_lk_4", "Schumann-Rückkehr", 7, 6.8f, 7.83f, 216f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v16_alt_aether_dissoziation",
            name = "Äther-Dissoziation · Schwereloser Raum (K-Stil)",
            nameEn = "Aether Dissociation · Weightless Drift (K-Style)",
            category = ProgramCategory.ALCHEMIE,
            description = "Rein akustische Tiefen-Emulation: sinkt samtig von 8,2 Hz Alpha über 3,2 Hz bis auf schwerelose 1,6-Hz-Delta-Stille unter der Hermetischen Leere (963 Hz) — für das Gefühl weiter, zeitloser Raumauflösung.",
            descriptionEn = "Purely acoustic deep emulation: descends softly from 8.2 Hz alpha through 3.2 Hz down to weightless 1.6 Hz delta stillness beneath Hermetic Void (963 Hz) for expansive, timeless spaciousness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_ad_1", "Schwerkraft lösen", 7, 8.2f, 4.5f, 240.75f, 0.52f),
                stage("v16_ad_2", "Äther-Übergang (3,2 Hz)", 10, 4.5f, 2.2f, 120.375f, 0.54f),
                stage("v16_ad_3", "Schwereloses Plateau (1,6 Hz)", 13, 2.2f, 1.6f, 120.375f, 0.55f),
                stage("v16_ad_4", "Sanfte Wiederkehr", 8, 1.6f, 7.83f, 240.75f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 32
        ),
        BrainwavePreset(
            id = "v16_alt_serotonin_empathogen",
            name = "Herz-Ekstase & Empathie-Welle (M-Stil)",
            nameEn = "Heart Ecstasy & Empathy Wave (M-Style)",
            category = ProgramCategory.ALCHEMIE,
            description = "Substanzfreie Klang-Emulation für offene Herzenswärme: bilaterale 9,5 → 11,8 Hz mit 40-Hz-Glanz über der 639-Hz-Venus-Diplomatie lädt zu tiefer Verbundenheit, Musikgenuss und strahlender Gelöstheit ein.",
            descriptionEn = "Substance-free acoustic emulation for warm emotional openness: bilateral 9.5 to 11.8 Hz with a gentle 40 Hz sparkle on 639 Hz Venus Diplomacy invites deep connection, musical bliss and relaxed radiance.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v16_se_1", "Brustraum weiten", 6, 9.5f, 10.8f, 319.5f, 0.50f),
                stage("v16_se_2", "Empathie-Resonanz (11,8 Hz)", 14, 10.8f, 11.8f, 639f, 0.46f, gamma = true),
                stage("v16_se_3", "Warmer Herz-Nachklang", 8, 11.8f, 9.2f, 319.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v16_alt_goldener_dmt_dome",
            name = "Fraktale Kathedrale · Gipfel-Trance (D-Stil)",
            nameEn = "Fractal Cathedral · Peak Trance (D-Style)",
            category = ProgramCategory.ALCHEMIE,
            description = "Intensive, rein akustische Kurzreise: rasanter Abstieg von 11 auf 4,8 Hz Theta, gekrönt von schimmerndem 40-Hz-Gamma-Chor in der Seraphim-Kathedrale (963 Hz) und sanfter Rückführung ins Wachbewusstsein.",
            descriptionEn = "An intense, purely acoustic short voyage: descends swiftly from 11 to 4.8 Hz theta, crowned by shimmering 40 Hz gamma choir inside Seraphim Cathedral (963 Hz), returning serenely to clarity.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v16_gd_1", "Tor-Beschleunigung", 4, 11.0f, 6.2f, 240.75f, 0.46f),
                stage("v16_gd_2", "Fraktaler Dom (4,8 Hz + 40 Hz)", 9, 6.2f, 4.8f, 481.5f, 0.42f, gamma = true),
                stage("v16_gd_3", "Goldene Stille", 5, 4.8f, 6.5f, 240.75f, 0.50f),
                stage("v16_gd_4", "Klarer Anker", 4, 6.5f, 10.0f, 240.75f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 46
        ),
        BrainwavePreset(
            id = "v16_alt_gruene_gelassenheit",
            name = "Samt-Entschleunigung · Kräuter-Ruhe (C-Stil)",
            nameEn = "Velvet Slowdown · Herbal Calm (C-Style)",
            category = ProgramCategory.ALCHEMIE,
            description = "Rein akustische Entschleunigungs-Emulation: weiche 10,8 → 6,8 Hz Alpha-Theta-Drift im mystischen Mooswald (256 Hz) verlangsamt die Gedanken spürbar, intensiviert Klänge und entspannt die Muskulatur.",
            descriptionEn = "Purely acoustic deceleration emulation: silky 10.8 to 6.8 Hz alpha-theta drift inside Moss Forest Dawn (256 Hz) slows racing thoughts, deepens sound perception, and melts muscular tension.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_gg_1", "Ausatmen & Weichwerden", 6, 10.8f, 8.8f, 128f, 0.52f),
                stage("v16_gg_2", "Samtige Zeitdehnung (7,2 Hz)", 14, 8.8f, 6.8f, 256f, 0.54f),
                stage("v16_gg_3", "Tiefer Genuss-Ausklang", 8, 6.8f, 7.83f, 128f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 44
        ),
        BrainwavePreset(
            id = "v16_alt_urwald_vision_reisen",
            name = "Tiefwald-Zeremonie · Archetypen-Reise (A-Stil)",
            nameEn = "Deep Forest Ceremony · Archetypal Voyage (A-Style)",
            category = ProgramCategory.ALCHEMIE,
            description = "45-Minuten-Klangzeremonie ohne Substanzen: monaurale 9,5 → 3,2 Hz über dem tiefen Om-Urklang (136,1 Hz) öffnen einen weiten, langsamen Raum für innere Bilder, Symbolik und stille Einsicht.",
            descriptionEn = "A 45-minute substance-free sonic ceremony: monaural 9.5 to 3.2 Hz atop primordial Om (136.1 Hz) opens a vast, unhurried space for inner imagery, symbolism, and quiet insight.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v16_uv_1", "Ruf & Erdung", 8, 9.5f, 6.2f, 136.1f, 0.52f),
                stage("v16_uv_2", "Archetypen-Tiefe (4,0 Hz)", 16, 6.2f, 3.8f, 136.1f, 0.54f),
                stage("v16_uv_3", "Urklang-Kern (3,2 Hz)", 12, 3.8f, 3.2f, 136.1f, 0.55f),
                stage("v16_uv_4", "Integration bei 7,83 Hz", 9, 3.2f, 7.83f, 136.1f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v16_alt_waldgeist_einsicht",
            name = "Sporen-Perspektive · Natur-Verbundenheit (P-Stil)",
            nameEn = "Spore Perspective · Nature Unity (P-Style)",
            category = ProgramCategory.ALCHEMIE,
            description = "Rein akustische Kontemplations-Emulation: bilaterale 9,8 → 5,2 Hz über dem Fülle-Tempel (528 Hz) mit Äther-Harfe fördern kindliches Staunen, weiches Perspektivwechseln und stille Naturverbundenheit.",
            descriptionEn = "Purely acoustic contemplation emulation: bilateral 9.8 to 5.2 Hz across Temple of Abundance (528 Hz) with aether harp encourages quiet wonder, fresh perspective, and deep felt connection to nature.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v16_we_1", "Stille im Laub", 7, 9.8f, 7.0f, 264f, 0.50f),
                stage("v16_we_2", "Myzel-Horizont (5,2 Hz)", 16, 7.0f, 5.2f, 528f, 0.48f),
                stage("v16_we_3", "Wache Dankbarkeit", 7, 5.2f, 8.5f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 23
        ),
        BrainwavePreset(
            id = "v16_alt_espresso_overdrive",
            name = "Nootropika-Espresso · Wachheits-Schub",
            nameEn = "Nootropic Espresso · Wakefulness Surge",
            category = ProgramCategory.ALCHEMIE,
            description = "Koffein-Emulation ganz ohne Koffein: knackige isochrone Impulse fahren in 15 Minuten von 12 auf 18,5 Hz Beta hoch auf 528 Hz (Schwert der Klarheit) — sofortige Frische für den Kopf.",
            descriptionEn = "Caffeine-style ignition with zero stimulants: crisp isochronic pulses climb from 12 to 18.5 Hz beta over 15 minutes on 528 Hz (Sword of Clarity) for instant crisp wakefulness.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v16_eo_1", "Wach-Zündung", 4, 12.0f, 15.5f, 264f, 0.44f),
                stage("v16_eo_2", "Espresso-Peak (18,5 Hz)", 8, 15.5f, 18.5f, 528f, 0.40f),
                stage("v16_eo_3", "Klare Betriebstemperatur", 3, 18.5f, 15.0f, 528f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v16_alt_laserklarer_sprint",
            name = "Hyper-Dopamin-Sprint · Scharfer Tunnel",
            nameEn = "Hyper-Dopamine Sprint · Razor Tunnel",
            category = ProgramCategory.ALCHEMIE,
            description = "Substanzfreie Fokus-Emulation für maximale Durchschlagskraft: 14 → 22 Hz Beta mit 40-Hz-Gamma-Overlay über dem kühlen Diamant-Logos (741 Hz) bündelt jede Aufmerksamkeit auf ein einziges Ziel.",
            descriptionEn = "Substance-free focus emulation built for maximum momentum: 14 to 22 Hz beta layered with 40 Hz gamma shimmer on crisp Diamond Logos (741 Hz) locks attention onto one single target.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v16_ls_1", "Tunnel aufbauen", 4, 14.0f, 18.0f, 370.5f, 0.44f),
                stage("v16_ls_2", "Laser-Peak (22 Hz + 40 Hz)", 12, 18.0f, 22.0f, 741f, 0.40f, gamma = true),
                stage("v16_ls_3", "Saubere Landung", 4, 22.0f, 12.5f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v16_alt_seiden_beta_fokus",
            name = "Stiller Monolith · Glatter Nootrop-Fokus",
            nameEn = "Silent Monolith · Smooth Nootropic Focus",
            category = ProgramCategory.ALCHEMIE,
            description = "Rein akustische Ausdauer-Emulation (Nootrop-Stil): ruhiges, vibrationsfreies 13,5 → 15,5 Hz SMR-Beta auf 741 Hz Omniscience-Halo hält dich 40 Minuten messerscharf ohne Überdrehung.",
            descriptionEn = "Purely acoustic endurance emulation (nootropic style): smooth, jitter-free 13.5 to 15.5 Hz SMR-beta on 741 Hz Omniscience Halo keeps you razor-clear for 40 minutes without overstimulation.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v16_sb_1", "Einklinken (13,5 Hz)", 6, 11.5f, 13.5f, 370.5f, 0.48f),
                stage("v16_sb_2", "Glattes Plateau (15 Hz)", 26, 13.5f, 15.5f, 741f, 0.46f),
                stage("v16_sb_3", "Sanftes Ausfedern", 8, 15.5f, 11.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v16_alt_absinth_gruene_fee",
            name = "Grüne Muse · Bohème-Träumerei (Absinth-Stil)",
            nameEn = "Green Muse · Bohemian Reverie (Absinthe-Style)",
            category = ProgramCategory.ALCHEMIE,
            description = "Poetische, substanzfreie Klangfantasie: sanft wogender Shepard-Drift (Paradox-Äther 417 Hz) paart bilaterale 7,2 → 5,8 Hz Theta-Alpha-Schwebungen für surreale Bilder, Musikideen und Tagträume.",
            descriptionEn = "A poetic, substance-free sonic fantasy: gently levitating Shepard drift (Paradox Aether 417 Hz) pairs bilateral 7.2 to 5.8 Hz alpha-theta waves for surreal imagery, musical ideas and daydreaming.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v16_gf_1", "Samt-Schleier", 6, 10.0f, 7.2f, 208.5f, 0.50f),
                stage("v16_gf_2", "Surreale Muse (5,8 Hz)", 16, 7.2f, 5.8f, 417f, 0.48f),
                stage("v16_gf_3", "Skizzen-Klarheit", 6, 5.8f, 9.2f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 5
        ),
        BrainwavePreset(
            id = "v16_alt_opaleszentes_traumland",
            name = "Mohn-Wiege · Warme Schwerelosigkeit",
            nameEn = "Poppy Cradle · Warm Weightlessness",
            category = ProgramCategory.ALCHEMIE,
            description = "Rein akustische Tiefenwärme ohne Substanzen: analog gefilterter 174-Hz-Sub-Drone (Eiserner Thron) trägt dich von 8,5 Hz weich hinab in wohlige 2,8-Hz-Delta-Geborgenheit.",
            descriptionEn = "Purely acoustic deep warmth with zero substances: an analog-filtered 174 Hz sub-drone (Iron Throne) carries you softly from 8.5 Hz down into comforting 2.8 Hz delta stillness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_ot_1", "Warme Hülle", 7, 8.5f, 4.8f, 174f, 0.54f),
                stage("v16_ot_2", "Samt-Tiefe (2,8 Hz)", 18, 4.8f, 2.8f, 87f, 0.56f),
                stage("v16_ot_3", "Sanftes Auftauchen", 7, 2.8f, 5.5f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 7
        ),
        BrainwavePreset(
            id = "v16_alt_champagner_sprudel",
            name = "Euphorie-Perlen · Geselliger Auftrieb",
            nameEn = "Euphoria Bubbles · Social Lift",
            category = ProgramCategory.ALCHEMIE,
            description = "Die spritzige, alkoholfreie Party-Emulation: lebendige 10,5 → 13,8 Hz Alpha-SMR-Wellen mit hellem 40-Hz-Glanz am Elysium-Horizont (528 Hz) stimmen locker, leicht und bestens gelaunt.",
            descriptionEn = "A sparkling, alcohol-free social emulation: buoyant 10.5 to 13.8 Hz alpha-SMR waves with bright 40 Hz shimmer along Elysium Horizon (528 Hz) tune you upbeat, loose and radiant.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v16_cs_1", "Anstoßen & Lächeln", 5, 10.5f, 12.2f, 264f, 0.48f),
                stage("v16_cs_2", "Prickelnde Euphorie (13,8 Hz)", 10, 12.2f, 13.8f, 528f, 0.44f, gamma = true),
                stage("v16_cs_3", "Goldene Leichtigkeit", 5, 13.8f, 10.5f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 52
        ),
        BrainwavePreset(
            id = "v16_alt_sternentor_hypersprung",
            name = "Kosmischer Zeitdehner · Hypnagoges Portal",
            nameEn = "Cosmic Time-Dilator · Hypnagogic Portal",
            category = ProgramCategory.ALCHEMIE,
            description = "Rein akustische Bewusstseinsreise durch Galaxis-Schleier (852 Hz): sinkt von 9 Hz auf 3,5 Hz Theta, setzt einen kurzen 40-Hz-Lichtimpuls und verankert sich tief bei 1,8 Hz Delta.",
            descriptionEn = "A purely acoustic consciousness voyage through Galactic Veil (852 Hz): drifts from 9 Hz to 3.5 Hz theta, flashes a brief 40 Hz light pulse, and rests deep at 1.8 Hz delta.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v16_sh_1", "Horizont-Annäherung", 7, 9.0f, 3.5f, 213f, 0.50f),
                stage("v16_sh_2", "40-Hz-Sternenblitz", 6, 3.5f, 4.2f, 426f, 0.44f, gamma = true),
                stage("v16_sh_3", "Zeitlose Weite (1,8 Hz)", 12, 4.2f, 1.8f, 106.5f, 0.54f),
                stage("v16_sh_4", "Rückkehr zur Erde", 7, 1.8f, 7.83f, 213f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 49
        ),
        BrainwavePreset(
            id = "v16_alt_lachgas_schwebeflug",
            name = "Schwereloser Impuls · Kurz-Dissoziation (N₂O-Stil)",
            nameEn = "Weightless Impulse · Brief Float (N2O-Style)",
            category = ProgramCategory.ALCHEMIE,
            description = "15-Minuten-Klangexperiment ohne Substanzen: rasches bilaterales Wechselspiel von 14 Hz auf 4,5 Hz und zurück über Aurora Borealis (528 Hz) erzeugt einen schimmernden, luftigen Schwebe-Effekt.",
            descriptionEn = "A 15-minute substance-free sonic experiment: rapid bilateral oscillation from 14 Hz down to 4.5 Hz and back above Aurora Borealis (528 Hz) paints a shimmering, airy floating sensation.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v16_lsf_1", "Aufstieg & Flimmern", 4, 10.0f, 14.0f, 264f, 0.46f),
                stage("v16_lsf_2", "Luftiger Fall (4,5 Hz)", 6, 14.0f, 4.5f, 528f, 0.48f),
                stage("v16_lsf_3", "Klares Aufwachen", 5, 4.5f, 9.8f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v16_alt_schamanen_rauch",
            name = "Trommel-Trance · Schamanischer Flug",
            nameEn = "Drum Trance · Shamanic Flight",
            category = ProgramCategory.ALCHEMIE,
            description = "Inspiriert vom klassischen 4,5-Hz-Auditory-Driving: präzise isochrone Pulse auf den Monolith-Glocken (852 Hz) führen dich sicher in eine tiefe, rhythmische Wachtrance und verankert zurück.",
            descriptionEn = "Inspired by classic 4.5 Hz auditory driving: crisp isochronic pulses atop Monolith Bells (852 Hz) carry you steadily into deep rhythmic waking trance and ground you smoothly home.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v16_sr_1", "Rhythmus aufnehmen", 6, 9.0f, 4.5f, 213f, 0.45f),
                stage("v16_sr_2", "4,5-Hz-Trance-Plateau", 18, 4.5f, 4.2f, 213f, 0.42f),
                stage("v16_sr_3", "Rückruf (7,83 Hz)", 6, 4.2f, 7.83f, 213f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 34
        ),
        BrainwavePreset(
            id = "v16_alt_synesthesie_prisma",
            name = "Synästhesie-Prisma · Farben hören",
            nameEn = "Synesthesia Prism · Hear the Colors",
            category = ProgramCategory.ALCHEMIE,
            description = "Lydische Maj7#11-Harmonik (Sternennebel 432 Hz) verschmilzt mit 6,8-Hz-Theta und 38-Hz-Gamma-Kopplung zu einer rein akustischen Wahrnehmungsreise voller innerer Lichtfarben.",
            descriptionEn = "Lydian Maj7#11 harmony (Nebula Lydian 432 Hz) fuses with 6.8 Hz theta and 38 Hz gamma binding for a purely acoustic perceptual journey bathed in luminous inner color.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v16_sp_1", "Prisma öffnen", 6, 10.0f, 6.8f, 216f, 0.48f),
                stage("v16_sp_2", "Farben-Verschmelzung (38 Hz)", 14, 6.8f, 7.2f, 432f, 0.45f, gamma = true),
                stage("v16_sp_3", "Stilles Nachleuchten", 6, 7.2f, 9.5f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v16_alt_digitale_stille_narkose",
            name = "Null-Schwerkraft-Kokon · Sensorische Pause",
            nameEn = "Zero-Gravity Cocoon · Sensory Pause",
            category = ProgramCategory.ALCHEMIE,
            description = "Wie ein stilles Floating-Tank-Bad ganz ohne Wasser: binauraler Abstieg von 7 Hz über 2,4 Hz bis auf ruhige 1,1 Hz Delta in der versunkenen Atlantis-Tiefsee (174 Hz).",
            descriptionEn = "Feels like a quiet sensory-deprivation float tank without water: binaural descent from 7 Hz through 2.4 Hz into serene 1.1 Hz delta inside Atlantis Abyss (174 Hz).",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_dsn_1", "Außenwelt abblenden", 7, 7.0f, 3.2f, 174f, 0.54f),
                stage("v16_dsn_2", "Tiefsee-Schwebe (2,4 Hz)", 12, 3.2f, 1.5f, 87f, 0.55f),
                stage("v16_dsn_3", "Null-Schwerkraft (1,1 Hz)", 14, 1.5f, 1.1f, 87f, 0.56f),
                stage("v16_dsn_4", "Sanftes Auftauchen", 7, 1.1f, 4.5f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.32f,
            divineSphereIndex = 42
        ),

        // =========================================================================
        // B. PSYCHOTHERAPIE & INNERE ARBEIT — 18 PROGRAMME (THERAPIE)
        // =========================================================================
        BrainwavePreset(
            id = "v16_th_emdr_bilateral_anker",
            name = "EMDR-Bilaterale Begleitung · Sanfte Verarbeitung",
            nameEn = "EMDR Bilateral Companion · Gentle Processing",
            category = ProgramCategory.THERAPIE,
            description = "Ruhiges, gleichmäßiges Links-Rechts-Panning (7,5 → 8,5 Hz Alpha-Theta) auf der warmen 639-Hz-Herzbasis zur selbstbegleitenden Regulation. Ersetzt keine psychotherapeutische Behandlung.",
            descriptionEn = "Steady, gentle left-right panning (7.5 to 8.5 Hz alpha-theta) over warm 639 Hz heart resonance for calm self-regulation. Does not replace professional psychotherapy.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v16_emdr_1", "Ankommen & Sicherheit", 5, 10.0f, 8.0f, 319.5f, 0.52f),
                stage("v16_emdr_2", "Bilaterale Verarbeitung", 15, 8.0f, 7.5f, 319.5f, 0.50f),
                stage("v16_emdr_3", "Positive Verankerung", 7, 7.5f, 9.8f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v16_th_sicherer_ort_imagination",
            name = "Sicherer Innerer Ort · Geborgene Imagination",
            nameEn = "Safe Inner Place · Sheltering Imagery",
            category = ProgramCategory.THERAPIE,
            description = "Ressourcenorientierte Audio-Begleitung zum inneren Kraftort: sanfte 9,5 → 6,8 Hz Alpha-Theta im stillen Mooswald (256 Hz) schaffen Raum für Schutz, Ruhe und Vertrauen.",
            descriptionEn = "Resource-oriented audio guidance for inner refuge imagery: calm 9.5 to 6.8 Hz alpha-theta amid quiet Moss Forest Dawn (256 Hz) builds felt safety, ease and trust.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_so_1", "Atmen & Ankommen", 6, 9.5f, 7.83f, 128f, 0.52f),
                stage("v16_so_2", "Innerer Schutzraum (6,8 Hz)", 14, 7.83f, 6.8f, 256f, 0.52f),
                stage("v16_so_3", "Geborgene Rückkehr", 5, 6.8f, 9.0f, 128f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 44
        ),
        BrainwavePreset(
            id = "v16_th_vagus_regulation_polyvagal",
            name = "Polyvagale Beruhigung · Ventraler Vagus",
            nameEn = "Polyvagal Soothing · Ventral Vagus",
            category = ProgramCategory.THERAPIE,
            description = "Führt ein alarmiertes Nervensystem behutsam aus Kampf-oder-Flucht: 11 → 5,5 Hz über Gaia-Vagus (125,28 Hz Schumann-Basis) mit sanftem Meeresrauschen lädt in den sicheren Ruhemodus ein.",
            descriptionEn = "Gently guides an activated nervous system out of fight-or-flight: 11 to 5.5 Hz atop Gaia Vagus (125.28 Hz Schumann base) with soft surf invites calm, connected safety.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_vr_1", "Alarm senken (11 → 7,83 Hz)", 6, 11.0f, 7.83f, 125.28f, 0.52f),
                stage("v16_vr_2", "Vagus-Entlastung (5,5 Hz)", 14, 7.83f, 5.5f, 125.28f, 0.54f),
                stage("v16_vr_3", "Stabile Präsenz (8,2 Hz)", 6, 5.5f, 8.2f, 125.28f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v16_th_panik_akut_erdung",
            name = "Akut-Erdung bei Unruhe & Herzklopfen (15 Min)",
            nameEn = "Acute Grounding for Restlessness (15 Min)",
            category = ProgramCategory.THERAPIE,
            description = "Schnelle Hilfe zur Selbstberuhigung: klare isochrone Taktung ohne Kopfhörerpflicht bremst innere Hektik von 15 Hz ruhig auf erdende 7,83 Hz über Vulkan-Herz (174 Hz). Kein Notfall- oder Arztersatz.",
            descriptionEn = "Fast self-soothing cadence: clear isochronic pacing requiring no headphones decelerates agitation calmly from 15 Hz down to grounding 7.83 Hz over Volcanic Hearth (174 Hz). Not medical care.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v16_pa_1", "Auffangen & Verlangsamen", 4, 15.0f, 10.5f, 174f, 0.50f),
                stage("v16_pa_2", "Fester Boden (7,83 Hz)", 7, 10.5f, 7.83f, 174f, 0.52f),
                stage("v16_pa_3", "Ruhiger Atem", 4, 7.83f, 9.0f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 50
        ),
        BrainwavePreset(
            id = "v16_th_kognitive_defusion_act",
            name = "Kognitive Defusion (ACT) · Abstand zu Gedanken",
            nameEn = "Cognitive Defusion (ACT) · Thought Distance",
            category = ProgramCategory.THERAPIE,
            description = "Unterstützt die Beobachter-Perspektive: ruhige 11,5 → 8,5 Hz Alpha im klaren Lotus-Teich (417 Hz) lassen belastende Gedanken wie Wolken vorüberziehen, ohne an ihnen festzuhalten.",
            descriptionEn = "Supports calm observer awareness: steady 11.5 to 8.5 Hz alpha beside Moonlit Lotus Pond (417 Hz) lets heavy thoughts drift past like clouds instead of hooking your mind.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_kd_1", "Aus der Schleife treten", 6, 11.5f, 9.2f, 208.5f, 0.50f),
                stage("v16_kd_2", "Beobachter-Raum (8,5 Hz)", 12, 9.2f, 8.5f, 208.5f, 0.52f),
                stage("v16_kd_3", "Offene Klarheit", 6, 8.5f, 9.8f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v16_th_inneres_kind_trost",
            name = "Inneres Kind · Sanfte Fürsorge & Wärme",
            nameEn = "Inner Child · Gentle Care & Warmth",
            category = ProgramCategory.THERAPIE,
            description = "Ein schützender Klangraum für gefühlvolle Selbstreflexion: bilaterale 9 → 5,4 Hz Alpha-Theta in der Kristall-Grotte (639 Hz) tragen Sanftheit, Trost und annehmende Wärme.",
            descriptionEn = "A sheltering sound space for tender self-reflection: bilateral 9 to 5.4 Hz alpha-theta inside Crystal Grotto (639 Hz) carry gentleness, comfort and accepting warmth.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v16_ik_1", "Sanftes Öffnen", 6, 9.0f, 7.0f, 319.5f, 0.52f),
                stage("v16_ik_2", "Trost & Gehalten-Sein (5,4 Hz)", 16, 7.0f, 5.4f, 319.5f, 0.54f),
                stage("v16_ik_3", "Wärme mitnehmen", 6, 5.4f, 8.5f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 45
        ),
        BrainwavePreset(
            id = "v16_th_schattenarbeit_integration",
            name = "Schattenarbeit & Tiefen-Integration (Jung-Stil)",
            nameEn = "Shadow Work & Deep Integration (Jungian)",
            category = ProgramCategory.THERAPIE,
            description = "Tiefes, erdendes Monauralspektrum (10 → 3,8 Hz) auf der Ewigen Achse (136,1 Hz) für ehrliche Innenschau, Journaling und behutsame Integration ungeliebter Anteile.",
            descriptionEn = "Deep, grounding monaural spectrum (10 to 3.8 Hz) on Eternal Axis (136.1 Hz) supporting honest introspection, journaling, and patient integration of hidden facets.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v16_sw_1", "Ehrlicher Einstieg", 7, 10.0f, 6.0f, 136.1f, 0.52f),
                stage("v16_sw_2", "Tiefe Annahme (3,8 Hz)", 18, 6.0f, 3.8f, 136.1f, 0.54f),
                stage("v16_sw_3", "Integration & Halt (7,83 Hz)", 9, 3.8f, 7.83f, 136.1f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 36
        ),
        BrainwavePreset(
            id = "v16_th_selbstmitgefuehl_cft",
            name = "Selbstmitgefühl (CFT) · Kritiker besänftigen",
            nameEn = "Self-Compassion (CFT) · Soften the Critic",
            category = ProgramCategory.THERAPIE,
            description = "Warmer Goldener Chor (528 Hz) und beruhigende 10 → 8,0 Hz Alpha-Wellen aktivieren das innere Fürsorge-System und schenken eine freundliche Stimme gegen harte Selbstkritik.",
            descriptionEn = "Warm Golden Choir (528 Hz) paired with soothing 10 to 8.0 Hz alpha waves supports your inner soothing system and cultivates a kinder voice against harsh self-criticism.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_sm_1", "Härte loslassen", 6, 10.0f, 8.6f, 264f, 0.52f),
                stage("v16_sm_2", "Fürsorge-Feld (8,0 Hz)", 14, 8.6f, 8.0f, 264f, 0.52f),
                stage("v16_sm_3", "Freundliche Stabilität", 5, 8.0f, 9.2f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v16_th_gruebelstopp_mct",
            name = "Grübelstopp & Ruminations-Reset (MCT)",
            nameEn = "Stop Rumination · Mind Reset (MCT)",
            category = ProgramCategory.THERAPIE,
            description = "Unterbricht zähe Gedankenschleifen: klare isochrone 13 → 7,83 Hz im erfrischenden Äther-Regen (741 Hz) holen die Aufmerksamkeit aus dem Kopf zurück ins gegenwärtige Erleben.",
            descriptionEn = "Interrupts sticky mental loops: crisp isochronic 13 to 7.83 Hz inside refreshing Aether Rain (741 Hz) gently guides attention out of rumination and back to the present moment.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v16_gs_1", "Schleife bemerken", 5, 13.0f, 10.2f, 370.5f, 0.48f),
                stage("v16_gs_2", "Gedankenstrom klären", 10, 10.2f, 7.83f, 370.5f, 0.50f),
                stage("v16_gs_3", "Frisch im Jetzt (10,5 Hz)", 5, 7.83f, 10.5f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v16_th_angst_exposition_stabil",
            name = "Ruhiger Begleiter für Konfrontation & Mut",
            nameEn = "Steady Companion for Exposure & Courage",
            category = ProgramCategory.THERAPIE,
            description = "Hält dich verlässlich im Toleranzfenster: bodenständiges Monaural-Alpha (11 → 9,5 → 10,8 Hz) auf der Diamant-Bastion (174 Hz) stärkt innere Standfestigkeit vor oder nach fordernden Schritten.",
            descriptionEn = "Helps keep you grounded within your window of tolerance: steady monaural alpha (11 to 9.5 to 10.8 Hz) on Diamond Bastion (174 Hz) reinforces composure before or after courageous steps.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v16_ae_1", "Körper stabilisieren", 5, 11.0f, 9.5f, 174f, 0.52f),
                stage("v16_ae_2", "Standfestes Alpha (9,5 Hz)", 10, 9.5f, 9.5f, 174f, 0.50f),
                stage("v16_ae_3", "Ruhiger Tatmut (10,8 Hz)", 5, 9.5f, 10.8f, 174f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v16_th_somatic_koerperscan",
            name = "Somatic Experiencing · Sanfter Körperscan",
            nameEn = "Somatic Experiencing · Gentle Body Scan",
            category = ProgramCategory.THERAPIE,
            description = "Langsames, körperfreundliches Pacing von 9,5 auf 5,2 Hz über Atlantis-Tiefsee (174 Hz) fördert sichere Innenwahrnehmung, feine Spannungsentladung und ruhigen Atemfluss.",
            descriptionEn = "Slow, body-kind pacing from 9.5 to 5.2 Hz across Atlantis Abyss (174 Hz) nurtures safe interoceptive awareness, gradual tension discharge, and unhurried breathing.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_sk_1", "Füße & Atem spüren", 7, 9.5f, 7.2f, 174f, 0.52f),
                stage("v16_sk_2", "Tiefe Körperruhe (5,2 Hz)", 16, 7.2f, 5.2f, 174f, 0.54f),
                stage("v16_sk_3", "Sanfte Orientierung", 6, 5.2f, 8.0f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 42
        ),
        BrainwavePreset(
            id = "v16_th_trauer_halteraum",
            name = "Stiller Halteraum für Trauer & Abschied",
            nameEn = "Quiet Holding Space for Grief & Farewell",
            category = ProgramCategory.THERAPIE,
            description = "Ohne Druck zur Besserung: samtiger Zell-Nektar (285 Hz) und langsame 8,5 → 3,6 Hz Theta-Delta-Töne geben schweren Gefühlen einen geschützten, würdevollen Raum zum Dasein.",
            descriptionEn = "Zero pressure to rush healing: velvety Cellular Nectar (285 Hz) and slow 8.5 to 3.6 Hz theta-delta tones hold heavy feelings inside a dignified, gentle acoustic sanctuary.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_tr_1", "Alles darf da sein", 7, 8.5f, 5.5f, 142.5f, 0.54f),
                stage("v16_tr_2", "Stiller Halteraum (3,6 Hz)", 18, 5.5f, 3.6f, 142.5f, 0.55f),
                stage("v16_tr_3", "Behutsamer Übergang", 7, 3.6f, 6.8f, 142.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 25
        ),
        BrainwavePreset(
            id = "v16_th_suchtdruck_wellenreiten",
            name = "Urge Surfing · Impulswellen ziehen lassen",
            nameEn = "Urge Surfing · Riding the Wave",
            category = ProgramCategory.THERAPIE,
            description = "Unterstützt das bewusste Aushalten von Suchtdruck und Impulsen: hybride 12 → 7,83 Hz auf dem stabilen 396-Hz-Anker (Majestät-Feuer) begleiten dich ruhig durch den Wellenkamm bis zur Entspannung.",
            descriptionEn = "Supports mindful riding of cravings and strong urges: hybrid 12 to 7.83 Hz on the steady 396 Hz anchor (Majesty Fire) carry you evenly over the crest until the wave settles.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v16_us_1", "Welle erkennen (12 → 9 Hz)", 5, 12.0f, 9.0f, 198f, 0.48f),
                stage("v16_us_2", "Ruhig auf dem Kamm (7,83 Hz)", 11, 9.0f, 7.83f, 198f, 0.50f),
                stage("v16_us_3", "Klarheit nach der Welle", 5, 7.83f, 10.2f, 198f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 10
        ),
        BrainwavePreset(
            id = "v16_th_selbstwert_neucodierung",
            name = "Selbstwert-Stärkung & Innere Aufrichtung",
            nameEn = "Self-Worth Strength & Inner Uprightness",
            category = ProgramCategory.THERAPIE,
            description = "Fördert ruhige Würde und positive Selbstüberzeugung: bilaterale 10 → 11,5 Hz auf der goldenen Aura Solaris (528 Hz) festigen das Gefühl, genug zu sein und klar für sich einzustehen.",
            descriptionEn = "Cultivates quiet dignity and grounded self-belief: bilateral 10 to 11.5 Hz bathed in golden Aura Solaris (528 Hz) reinforces the felt truth of being enough and standing tall.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v16_sn_1", "Schultern aufrichten", 5, 10.0f, 10.6f, 264f, 0.50f),
                stage("v16_sn_2", "Selbstwert-Resonanz (11,5 Hz)", 13, 10.6f, 11.5f, 528f, 0.48f),
                stage("v16_sn_3", "Ruhige Sicherheit", 6, 11.5f, 10.2f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v16_th_beziehungs_heilung_herz",
            name = "Bindung & Vertrauen · Nachklang nach Konflikten",
            nameEn = "Attachment & Trust · Post-Conflict Calm",
            category = ProgramCategory.THERAPIE,
            description = "Reguliert Verletzung und Enge nach schwierigen Gesprächen: sanfte Genesis-Harfe (639 Hz) und bilaterale 10,5 → 7,5 Hz helfen dem Herzfeld, wieder weich und gesprächsfähig zu werden.",
            descriptionEn = "Softens hurt and tightness after difficult conversations: gentle Genesis Harp (639 Hz) and bilateral 10.5 to 7.5 Hz help your heart space reopen calmly for dialogue.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v16_bh_1", "Anspannung abfließen lassen", 6, 10.5f, 8.2f, 319.5f, 0.52f),
                stage("v16_bh_2", "Vertrauens-Frequenz (7,5 Hz)", 12, 8.2f, 7.5f, 319.5f, 0.52f),
                stage("v16_bh_3", "Offene Gelassenheit", 6, 7.5f, 9.5f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v16_th_schlaf_traum_integration",
            name = "Alptraum-Beruhigung & Wiedereinschlaf-Hilfe",
            nameEn = "Nightmare Soothing & Safe Return to Sleep",
            category = ProgramCategory.THERAPIE,
            description = "Speziell für unruhige Nächte: tiefpassgefilterter Samt-Kokon (Königsnacht-Delta 136,1 Hz) führt behutsam von 8 Hz Alpha in sichere, ruhige 1,5-Hz-Delta-Geborgenheit.",
            descriptionEn = "Designed for unsettled nights: a lowpass velvet cocoon (Royal Night Delta 136.1 Hz) guides you gently from 8 Hz alpha back into safe, restorative 1.5 Hz delta rest.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_sti_1", "Sicherheit spüren (8 Hz)", 6, 8.0f, 4.2f, 136.1f, 0.54f),
                stage("v16_sti_2", "Beruhigendes Theta-Delta", 12, 4.2f, 2.2f, 68.05f, 0.55f),
                stage("v16_sti_3", "Tiefer Schutzschlaf (1,5 Hz)", 17, 2.2f, 1.5f, 68.05f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 27
        ),
        BrainwavePreset(
            id = "v16_th_tiefenentspannung_pmr",
            name = "Progressive Entspannung · Tiefe Loslass-Kurve",
            nameEn = "Progressive Relaxation · Deep Release Curve",
            category = ProgramCategory.THERAPIE,
            description = "Ideal als Klangteppich für PMR oder Autogenes Training: gleichmäßige monaurale Rampe (11 → 5,8 Hz) auf Pulsar-Regeneration (285 Hz) unterstützt das Loslassen von Kopf bis Fuß.",
            descriptionEn = "Ideal companion bed for progressive muscle relaxation or autogenic training: steady monaural ramp (11 to 5.8 Hz) on Pulsar Regeneration (285 Hz) aids head-to-toe release.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v16_pmr_1", "Anspannung wahrnehmen", 6, 11.0f, 8.2f, 142.5f, 0.52f),
                stage("v16_pmr_2", "Muskuläre Schwere (5,8 Hz)", 14, 8.2f, 5.8f, 142.5f, 0.54f),
                stage("v16_pmr_3", "Ruhig zurücknehmen", 5, 5.8f, 7.83f, 142.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 29
        ),
        BrainwavePreset(
            id = "v16_th_integration_nach_sitzung",
            name = "Nachklang nach der Therapiestunde (Integration)",
            nameEn = "Post-Therapy Session Integration",
            category = ProgramCategory.THERAPIE,
            description = "Schenkt dem Gehirn nach intensiven Gesprächen Zeit zum Ordnen: seidiges Lydian-Pad (Sternennebel 432 Hz) und sanfte 9 → 4,8 → 8,2 Hz fördern emotionale Konsolidierung und Klarheit.",
            descriptionEn = "Gives your mind quiet time to settle after intense conversations: silky Lydian pad (Nebula Lydian 432 Hz) with soft 9 to 4.8 to 8.2 Hz waves aids emotional consolidation and clarity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v16_ins_1", "Eindrücke sacken lassen", 6, 9.0f, 6.0f, 216f, 0.52f),
                stage("v16_ins_2", "Stille Integration (4,8 Hz)", 14, 6.0f, 4.8f, 216f, 0.54f),
                stage("v16_ins_3", "Gefasst in den Tag", 6, 4.8f, 8.2f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 43
        )
    )
}
