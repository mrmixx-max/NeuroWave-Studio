package com.example.model

/**
 * Vol. 25 — Jubiläums-Edition (800-Meilenstein): Akustische Architektur, Seltene Naturwunder,
 * Zukunftslabore & Innere Alchemie (50 Programme):
 *   A. Akustische Architektur & Resonanzräume (7 — FOCUS 1, CREATIVITY 1, DEPTH 1, MEDITATION 1, GOETTLICH 1, ALCHEMIE 1, EQUILIBRIUM 1)
 *   B. Seltene Naturwunder & Atmosphärische Phänomene (8 — DIGITAL_DETOX 2, HEALTH 2, SLEEP 2, MOOD 1, ENERGY 1)
 *   C. Zukunftslabore, Paradox-Logik & Meisterschärfe (8 — FRONTIER 3, COGNITION 2, FOCUS 1, EXECUTIVE 1, SOVEREIGN 1)
 *   D. Sprachen, Erzählkunst & Tiefes Lernen (6 — LEARNING 3, CREATIVITY 1, FLOW 2)
 *   E. Leadership, Vitalkraft & Souveräne Präsenz (6 — LEADERSHIP 2, EXECUTIVE 1, ENERGY 2, HEALTH 1)
 *   F. Innere Alchemie, Psychotherapie & Energiebahnen (8 — THERAPIE 3, ALCHEMIE 2, CHAKRA 3)
 *   G. Stille Gipfel, Kathedralen & Jubiläums-Finals (7 — GOETTLICH 3, MEDITATION 1, DEPTH 1, MOOD 1, SLEEP 1)
 *
 * Alle 21 Kategorien erweitert — Meilenstein: 750 + 50 = 800 eingebaute Mehrphasen-Programme,
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_unique_v25.rs`.
 */
object UniqueMilestonesPresetsV25 {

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
        // A. AKUSTISCHE ARCHITEKTUR & RESONANZRÄUME — 7 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v25_uq_fluestergalerie_kuppel",
            name = "Flüstergalerie · Kuppel-Akustik",
            nameEn = "Whispering Gallery · Dome Acoustics",
            category = ProgramCategory.FOCUS,
            description = "Leise Gedanken tragen weit unter einem klaren Gewölbe: Diamant-Logos (741 Hz) fokussiert isochron bei 13,2, 15,8 und 12,4 Hz ohne scharfe Kanten.",
            descriptionEn = "Quiet thoughts carry far beneath a crisp vault: Diamond Logos (741 Hz) focuses isochronically at 13.2, 15.8 and 12.4 Hz without harsh edges.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v25_fg_1", "Kuppelrand lauschen", 5, 11.4f, 13.2f, 370.5f, 0.48f),
                stage("v25_fg_2", "Präziser Brennpunkt (15,8 Hz)", 13, 13.2f, 15.8f, 370.5f, 0.45f),
                stage("v25_fg_3", "Ruhiger Nachhall (12,4 Hz)", 6, 15.8f, 12.4f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v25_uq_amphitheater_epidaurus",
            name = "Amphitheater · Steinerne Klarheit",
            nameEn = "Amphitheater · Stone Clarity",
            category = ProgramCategory.CREATIVITY,
            description = "Für Rhetorik, Dramaturgie und lebendige Bildersprache: Genesis-Harfe (639 Hz) öffnet bilateral über 10,8, 7,6 und 11,6 Hz freien Sprachraum.",
            descriptionEn = "Built for rhetoric, dramaturgy and vivid imagery: Genesis Harp (639 Hz) opens expressive space bilaterally across 10.8, 7.6 and 11.6 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_ae_1", "Halbkreis öffnen", 5, 12.2f, 10.8f, 319.5f, 0.50f),
                stage("v25_ae_2", "Szenische Weite (7,6 Hz)", 10, 10.8f, 7.6f, 319.5f, 0.53f),
                stage("v25_ae_3", "Stimmiger Bogen (11,6 Hz)", 7, 7.6f, 11.6f, 319.5f, 0.49f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v25_uq_zisterne_basalt",
            name = "Basalt-Zisterne · Tiefes Echo",
            nameEn = "Basalt Cistern · Deep Echo",
            category = ProgramCategory.DEPTH,
            description = "Dunkle Gewölbekühle verlangsamt das Zeitgefühl: Erebus-Samt (174 Hz) senkt die Schwebung binaural auf 8, 5,0 und 3,5 Hz.",
            descriptionEn = "Cool vaulted stone slows the sense of time: Erebus Velvet (174 Hz) lowers the beat binaurally to 8, 5.0 and 3.5 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_zb_1", "Stufen hinabsteigen", 6, 10.4f, 8.0f, 174.0f, 0.54f),
                stage("v25_zb_2", "Säulen-Echo (5 Hz)", 11, 8.0f, 5.0f, 130.5f, 0.56f),
                stage("v25_zb_3", "Spiegelndes Wasser (3,5 Hz)", 10, 5.0f, 3.5f, 130.5f, 0.58f),
                stage("v25_zb_4", "Ruhiges Aufsteigen (7,83 Hz)", 5, 3.5f, 7.83f, 174.0f, 0.53f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v25_uq_klostergarten_kreuzgang",
            name = "Kreuzgang · Rhythmus der Schritte",
            nameEn = "Cloister Walk · Cadence of Steps",
            category = ProgramCategory.MEDITATION,
            description = "Gleichmäßiges inneres Gehen im Schatten alter Bögen: Monolith-Glocken (852 Hz) halten ruhige 9,2, 6,8 und 7,83 Hz.",
            descriptionEn = "Even inner walking beneath quiet stone arches: Monolith Bells (852 Hz) hold steady 9.2, 6.8 and 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_kk_1", "Gleichmaß finden", 5, 10.8f, 9.2f, 213.0f, 0.52f),
                stage("v25_kk_2", "Stille Wende (6,8 Hz)", 11, 9.2f, 6.8f, 213.0f, 0.54f),
                stage("v25_kk_3", "Klare Mitte (7,83 Hz)", 6, 6.8f, 7.83f, 213.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 34
        ),
        BrainwavePreset(
            id = "v25_uq_himmelsdom_saffran",
            name = "Kuppel aus Morgenrot · Lichteinfall",
            nameEn = "Dome of Dawn Light · Sunshaft",
            category = ProgramCategory.GOETTLICH,
            description = "Strahlende Ruhe wie erstes Licht auf hohem Kalkstein: Aura Solaris (528 Hz) verbindet binaural 9,4, 6,4 und 8,6 Hz.",
            descriptionEn = "Radiant calm like first light across tall limestone: Aura Solaris (528 Hz) links binaural 9.4, 6.4 and 8.6 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_hs_1", "Morgenöffnung (9,4 Hz)", 6, 11.2f, 9.4f, 264.0f, 0.52f),
                stage("v25_hs_2", "Lichtstrahl (6,4 Hz)", 10, 9.4f, 6.4f, 528.0f, 0.54f),
                stage("v25_hs_3", "Weite Andacht (7,83 Hz)", 8, 6.4f, 7.83f, 264.0f, 0.52f),
                stage("v25_hs_4", "Klarer Glanz (8,6 Hz)", 5, 7.83f, 8.6f, 264.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v25_uq_spiegelkabinett_echo",
            name = "Spiegelkabinett · Endlose Reflexion",
            nameEn = "Hall of Mirrors · Infinite Reflection",
            category = ProgramCategory.ALCHEMIE,
            description = "Vervielfachte Perspektiven in sicherer akustischer Balance: Seelen-Spiegel (852 Hz) kreist bilateral um 8,8, 5,8 und 9,6 Hz.",
            descriptionEn = "Multiplied perspectives held in safe acoustic balance: Soul Mirror (852 Hz) orbits bilaterally around 8.8, 5.8 and 9.6 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_sk_1", "Erstes Echo (8,8 Hz)", 5, 11.0f, 8.8f, 213.0f, 0.52f),
                stage("v25_sk_2", "Tiefe Spiegelung (5,8 Hz)", 10, 8.8f, 5.8f, 213.0f, 0.55f),
                stage("v25_sk_3", "Perspektiv-Wechsel (7,4 Hz)", 8, 5.8f, 7.4f, 426.0f, 0.52f),
                stage("v25_sk_4", "Heimkehr (9,6 Hz)", 5, 7.4f, 9.6f, 213.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v25_uq_waage_resonanzbruecke",
            name = "Hängebrücke · Sanftes Gleichgewicht",
            nameEn = "Suspension Bridge · Gentle Balance",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Dynamische Mitte trotz Bewegung: Phi-Kosmos (414 Hz) pendelt ruhig zwischen 9,6, 7,83 und 9,0 Hz.",
            descriptionEn = "Dynamic center even while in motion: Phi Cosmos (414 Hz) settles calmly between 9.6, 7.83 and 9.0 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_wr_1", "Schwingung dämpfen", 5, 11.8f, 9.6f, 207.0f, 0.52f),
                stage("v25_wr_2", "Ruhige Mitte (7,83 Hz)", 10, 9.6f, 7.83f, 207.0f, 0.54f),
                stage("v25_wr_3", "Federnder Stand (9 Hz)", 6, 7.83f, 9.0f, 207.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 23
        ),

        // =========================================================================
        // B. SELTENE NATURWUNDER & ATMOSPHÄRISCHE PHÄNOMENE — 8 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v25_uq_wolkenmeer_hochpass",
            name = "Wolkenmeer · Über dem Nebel",
            nameEn = "Cloud Sea · Above the Fog",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Schaltet den Lärm des Alltags aus wie ein stiller Berggipfel: Sternennebel Lydian (432 Hz) öffnet binaural bei 10,2, 8,0 und 9,4 Hz.",
            descriptionEn = "Mutes everyday noise like a silent mountain ridge: Lydian Nebula (432 Hz) opens binaurally at 10.2, 8.0 and 9.4 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_wm_1", "Nebel durchstoßen", 5, 12.6f, 10.2f, 216.0f, 0.50f),
                stage("v25_wm_2", "Stilles Meer aus Weiß (8 Hz)", 11, 10.2f, 8.0f, 216.0f, 0.54f),
                stage("v25_wm_3", "Klarer Horizont (9,4 Hz)", 6, 8.0f, 9.4f, 216.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v25_uq_schwarzer_strand_regen",
            name = "Schwarzer Lava-Strand · Feiner Niesel",
            nameEn = "Black Lava Beach · Fine Drizzle",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Erdender Kontrast gegen helle Bildschirme: Äther-Regen (741 Hz) wäscht bilateral über 10,8, 7,5 und 8,8 Hz visuelle Überreizung fort.",
            descriptionEn = "Grounding contrast to harsh screens: Aether Rain (741 Hz) clears visual overload bilaterally across 10.8, 7.5 and 8.8 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_sb_1", "Augen schließen (10,8 Hz)", 5, 12.8f, 10.8f, 370.5f, 0.52f),
                stage("v25_sb_2", "Kühler Regen (7,5 Hz)", 11, 10.8f, 7.5f, 185.25f, 0.55f),
                stage("v25_sb_3", "Klare Pause (8,8 Hz)", 6, 7.5f, 8.8f, 185.25f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v25_uq_thermalquelle_nebel",
            name = "Thermalquelle · Warmer Schwefeldampf",
            nameEn = "Thermal Spring · Warm Mineral Mist",
            category = ProgramCategory.HEALTH,
            description = "Löst tiefe Muskelspannung und beruhigt den Puls: Zell-Nektar (285 Hz) trägt binaural sanfte 8,4, 5,8 und 7,2 Hz.",
            descriptionEn = "Eases deep muscular tension and steadies the pulse: Cell Nectar (285 Hz) carries gentle binaural 8.4, 5.8 and 7.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_tq_1", "Ins warme Wasser (8,4 Hz)", 6, 10.6f, 8.4f, 285.0f, 0.54f),
                stage("v25_tq_2", "Tiefe Durchwärmung (5,8 Hz)", 12, 8.4f, 5.8f, 142.5f, 0.56f),
                stage("v25_tq_3", "Sanfte Erholung (7,2 Hz)", 6, 5.8f, 7.2f, 285.0f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 25
        ),
        BrainwavePreset(
            id = "v25_uq_bambushain_monsun",
            name = "Bambushain · Nach dem Monsun",
            nameEn = "Bamboo Grove · After the Monsoon",
            category = ProgramCategory.HEALTH,
            description = "Reiner Atem und ruhiges Nervensystem im satten Grün: Mooswald-Dämmerung (256 Hz) wiegt bilateral bei 9,4, 7,0 und 8,2 Hz.",
            descriptionEn = "Clear breath and calm nerves inside lush green air: Moss Forest Dusk (256 Hz) sways bilaterally at 9.4, 7.0 and 8.2 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_bm_1", "Blätterregen (9,4 Hz)", 5, 11.2f, 9.4f, 256.0f, 0.52f),
                stage("v25_bm_2", "Frischer Sauerstoff (7 Hz)", 11, 9.4f, 7.0f, 256.0f, 0.55f),
                stage("v25_bm_3", "Elastische Kraft (8,2 Hz)", 6, 7.0f, 8.2f, 256.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 44
        ),
        BrainwavePreset(
            id = "v25_uq_tiefsee_walgesang",
            name = "Ozeangraben · Langsame Strömung",
            nameEn = "Ocean Trench · Slow Current",
            category = ProgramCategory.SLEEP,
            description = "Getragener Nacht-Abstieg ohne plötzliche Wechsel: Atlantis-Tiefsee (174 Hz) senkt binaural von 6,4 über 3,6 bis auf tiefe 1,6 Hz.",
            descriptionEn = "Unbroken nocturnal descent with zero sudden shifts: Atlantis Abyss (174 Hz) lowers binaurally from 6.4 through 3.6 down to deep 1.6 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_tw_1", "Oberfläche lösen (6,4 Hz)", 7, 8.4f, 6.4f, 174.0f, 0.55f),
                stage("v25_tw_2", "Dunkles Blau (3,6 Hz)", 12, 6.4f, 3.6f, 130.5f, 0.58f),
                stage("v25_tw_3", "Tiefe Strömung (2,2 Hz)", 12, 3.6f, 2.2f, 130.5f, 0.60f),
                stage("v25_tw_4", "Nachtruhe (1,6 Hz)", 15, 2.2f, 1.6f, 130.5f, 0.60f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.32f,
            divineSphereIndex = 42
        ),
        BrainwavePreset(
            id = "v25_uq_schneefall_fjord",
            name = "Verschneiter Fjord · Wattierte Stille",
            nameEn = "Snowy Fjord · Muffled Silence",
            category = ProgramCategory.SLEEP,
            description = "Wie frisch gefallener Schnee, der jedes Geräusch schluckt: Königsnacht Delta (136 Hz) deckt sanft von 5,5 auf 1,3 Hz zu.",
            descriptionEn = "Like fresh snowfall hushing every echo: Royal Night Delta (136 Hz) blankets smoothly from 5.5 down to 1.3 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_sf_1", "Erste Flocken (5,5 Hz)", 8, 7.6f, 5.5f, 136.1f, 0.56f),
                stage("v25_sf_2", "Schnee-Dämmerung (3 Hz)", 14, 5.5f, 3.0f, 136.1f, 0.58f),
                stage("v25_sf_3", "Lautlose Nacht (1,3 Hz)", 18, 3.0f, 1.3f, 136.1f, 0.60f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.32f,
            divineSphereIndex = 27
        ),
        BrainwavePreset(
            id = "v25_uq_zitronenhain_suedhang",
            name = "Zitronenhain · Helle Mittagssonne",
            nameEn = "Lemon Grove · Bright Midday Sun",
            category = ProgramCategory.MOOD,
            description = "Frische, leichte Stimmung mit warmem Sonnenlicht: Elysium-Horizont (528 Hz) tanzt bilateral durch 11,2, 10,2 und 12,0 Hz.",
            descriptionEn = "Fresh, airy mood soaked in warm sunlight: Elysium Horizon (528 Hz) dances bilaterally through 11.2, 10.2 and 12.0 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_zh_1", "Licht tanken (11,2 Hz)", 5, 10.2f, 11.2f, 264.0f, 0.50f),
                stage("v25_zh_2", "Zitronenfrische (12 Hz)", 10, 11.2f, 12.0f, 528.0f, 0.48f),
                stage("v25_zh_3", "Leichtes Lächeln (10,2 Hz)", 5, 12.0f, 10.2f, 264.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 52
        ),
        BrainwavePreset(
            id = "v25_uq_geysir_morgendampf",
            name = "Geysir · Kraftvoller Morgenstoß",
            nameEn = "Geyser · Crisp Morning Surge",
            category = ProgramCategory.ENERGY,
            description = "Natürlicher Wachmacher ohne Nervosität: Urkraft Vital (174 Hz) steigert isochron von 13 auf kraftvolle 20,5 Hz.",
            descriptionEn = "Natural wake-up without jitter: Primal Vitality (174 Hz) climbs isochronically from 13 to vivid 20.5 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v25_gm_1", "Druck sammeln (13 Hz)", 5, 11.0f, 13.0f, 174.0f, 0.48f),
                stage("v25_gm_2", "Aufstieg (17 → 20,5 Hz)", 10, 17.0f, 20.5f, 348.0f, 0.42f),
                stage("v25_gm_3", "Klarer Tag (15,5 Hz)", 5, 20.5f, 15.5f, 174.0f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 26
        ),

        // =========================================================================
        // C. ZUKUNFTSLABORE, PARADOX-LOGIK & MEISTERSCHÄRFE — 8 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v25_uq_lichtgitter_quantenchip",
            name = "Lichtgitter · Optisches Rechnen",
            nameEn = "Light Lattice · Optical Computing",
            category = ProgramCategory.FRONTIER,
            description = "Kühle, hochauflösende Verknüpfung im Hybrid-Feld: Quasar (285 Hz) paart 15 Hz SMR-Beta mit einer glasklaren 40-Hz-Gamma-Spitze.",
            descriptionEn = "Cool, high-resolution binding in a hybrid field: Quasar (285 Hz) pairs 15 Hz SMR-beta with a glass-clear 40 Hz gamma crest.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v25_lq_1", "Gitter kalibrieren (14 Hz)", 5, 12.0f, 14.0f, 285.0f, 0.48f),
                stage("v25_lq_2", "Parallele Bahnen (16,5 Hz)", 9, 14.0f, 16.5f, 285.0f, 0.45f),
                stage("v25_lq_3", "Photonen-Synthese (40 Hz)", 8, 16.5f, 14.0f, 570.0f, 0.42f, gamma = true),
                stage("v25_lq_4", "Klare Ablage (11,8 Hz)", 5, 14.0f, 11.8f, 285.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.22f,
            droneSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v25_uq_hyperraum_faltung",
            name = "Hyperraum-Faltung · Kurzer Weg",
            nameEn = "Hyperspace Fold · Short Path",
            category = ProgramCategory.FRONTIER,
            description = "Springt von Detail-Ebene direkt zur Vogelperspektive: Hyperraum (417 Hz) schaltet hybrid über 12,8, 6,4 und 18 Hz.",
            descriptionEn = "Leaps directly from fine detail to bird's-eye view: Hyperspace (417 Hz) toggles hybrid waves across 12.8, 6.4 and 18 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v25_hf_1", "Koordinaten (12,8 Hz)", 5, 14.0f, 12.8f, 208.5f, 0.48f),
                stage("v25_hf_2", "Raum falten (6,4 Hz)", 8, 12.8f, 6.4f, 208.5f, 0.53f),
                stage("v25_hf_3", "Sprungpunkt (18 Hz)", 8, 6.4f, 18.0f, 417.0f, 0.44f),
                stage("v25_hf_4", "Ruhige Landung (11 Hz)", 5, 18.0f, 11.0f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 7
        ),
        BrainwavePreset(
            id = "v25_uq_paradoxon_maschine",
            name = "Zenon-Paradoxon · Feine Auflösung",
            nameEn = "Zeno Paradox · Fine Resolution",
            category = ProgramCategory.FRONTIER,
            description = "Halbiert Problemstellungen mühelos in immer klarere Schritte: Paradox-Äther (417 Hz) pulsiert isochron bei 13,5, 17,2 und 10,8 Hz.",
            descriptionEn = "Halves complex problems effortlessly into ever cleaner steps: Paradox Aether (417 Hz) pulses isochronically at 13.5, 17.2 and 10.8 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v25_pm_1", "Erste Teilung (13,5 Hz)", 5, 11.8f, 13.5f, 208.5f, 0.48f),
                stage("v25_pm_2", "Feinraster (17,2 Hz)", 11, 13.5f, 17.2f, 417.0f, 0.44f),
                stage("v25_pm_3", "Einheit sehen (10,8 Hz)", 6, 17.2f, 10.8f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 5
        ),
        BrainwavePreset(
            id = "v25_uq_beweis_architektur",
            name = "Beweis-Architektur · Stille Logik",
            nameEn = "Proof Architecture · Quiet Logic",
            category = ProgramCategory.COGNITION,
            description = "Für Mathematik, Systementwurf und lückenlose Argumente: Omniscience-Halo (741 Hz) trägt monaural ruhig über 14,2, 18,0 und 12,5 Hz.",
            descriptionEn = "Made for math, systems design and airtight arguments: Omniscience Halo (741 Hz) runs monaurally across 14.2, 18.0 and 12.5 Hz.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v25_ba_1", "Axiome ordnen (14,2 Hz)", 5, 12.0f, 14.2f, 370.5f, 0.48f),
                stage("v25_ba_2", "Logik-Kette (18 Hz)", 12, 14.2f, 18.0f, 370.5f, 0.44f),
                stage("v25_ba_3", "Gegenprobe (15,5 Hz)", 7, 18.0f, 15.5f, 370.5f, 0.46f),
                stage("v25_ba_4", "Klarer Schluss (12,5 Hz)", 5, 15.5f, 12.5f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v25_uq_synthese_oktave_40",
            name = "Gedanken-Oktave · 10 Hz + 40 Hz",
            nameEn = "Thought Octave · 10 Hz + 40 Hz",
            category = ProgramCategory.COGNITION,
            description = "Doppelter Blickwinkel aus Ruhe und höchster Schärfe: Neptun (741 Hz) verbindet 10 Hz Alpha mit einem feinen 40-Hz-Gamma-Oberton.",
            descriptionEn = "Dual lens of calm and razor acuity: Neptune (741 Hz) links 10 Hz alpha with a crisp 40 Hz gamma overtone.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v25_so_1", "Ruhe-Grundton (10 Hz)", 6, 12.0f, 10.0f, 370.5f, 0.50f),
                stage("v25_so_2", "Muster-Bindung (40 Hz)", 10, 10.0f, 12.5f, 741.0f, 0.42f, gamma = true),
                stage("v25_so_3", "Integrierte Einsicht (11 Hz)", 6, 12.5f, 11.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            droneSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v25_uq_laser_tunnel_code",
            name = "Laser-Korridor · Reines Ausführen",
            nameEn = "Laser Corridor · Pure Execution",
            category = ProgramCategory.FOCUS,
            description = "Null Ablenkung für lange Sprint-Blöcke: Diamant-Bastion (174 Hz) taktet isochron präzise bei 14,5, 16,8 und 13,5 Hz.",
            descriptionEn = "Zero distraction for long sprint blocks: Diamond Bastion (174 Hz) ticks isochronically at 14.5, 16.8 and 13.5 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v25_lc_1", "Rand ausblenden (14,5 Hz)", 5, 12.0f, 14.5f, 174.0f, 0.48f),
                stage("v25_lc_2", "Tiefer Korridor (16,8 Hz)", 16, 14.5f, 16.8f, 348.0f, 0.44f),
                stage("v25_lc_3", "Sauberer Abschluss (13,5 Hz)", 5, 16.8f, 13.5f, 174.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v25_uq_strategie_horizont_5y",
            name = "Fünf-Jahres-Horizont · Ruhiger Plan",
            nameEn = "Five-Year Horizon · Calm Plan",
            category = ProgramCategory.EXECUTIVE,
            description = "Weg vom Tagesgeschäft hin zu klaren Weichenstellungen: Astral-Schachbrett (432 Hz) führt binaural über 11,5, 15,2 und 10,8 Hz.",
            descriptionEn = "Steps back from daily noise into decisive long-range moves: Astral Chessboard (432 Hz) guides binaurally across 11.5, 15.2 and 10.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_sh_1", "Abstand gewinnen (11,5 Hz)", 6, 14.0f, 11.5f, 216.0f, 0.50f),
                stage("v25_sh_2", "Optionen abwägen (15,2 Hz)", 12, 11.5f, 15.2f, 432.0f, 0.46f),
                stage("v25_sh_3", "Klare Entscheidung (10,8 Hz)", 6, 15.2f, 10.8f, 216.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v25_uq_unerschuetterliche_mitte",
            name = "Fels in der Brandung · Stille Autorität",
            nameEn = "Rock in the Surf · Quiet Authority",
            category = ProgramCategory.SOVEREIGN,
            description = "Unbeeindruckte Klarheit mitten im Tumult: Eiserner Thron (174 Hz) ankert monaural bei 10,2, 8,2 und 11,0 Hz.",
            descriptionEn = "Unshaken clarity in the middle of turbulence: Iron Throne (174 Hz) anchors monaurally at 10.2, 8.2 and 11.0 Hz.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v25_um_1", "Körperschwere spüren", 6, 12.2f, 10.2f, 174.0f, 0.52f),
                stage("v25_um_2", "Tiefe Gelassenheit (8,2 Hz)", 11, 10.2f, 8.2f, 174.0f, 0.54f),
                stage("v25_um_3", "Ruhige Präsenz (11 Hz)", 6, 8.2f, 11.0f, 174.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 7
        ),

        // =========================================================================
        // D. SPRACHEN, ERZÄHLKUNST & TIEFES LERNEN — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v25_uq_gedaechtnis_zimmer",
            name = "Gedächtnispalast · Blaue Bibliothek",
            nameEn = "Memory Palace · Blue Library",
            category = ProgramCategory.LEARNING,
            description = "Räumliches Einprägen von Zahlen, Kapiteln und Reden: Akasha-Archiv (528 Hz) verbindet binaural 10,2, 7,83 und 11,5 Hz.",
            descriptionEn = "Spatial memorization for numbers, chapters and speeches: Akasha Archive (528 Hz) links binaural 10.2, 7.83 and 11.5 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_gz_1", "Räume öffnen (10,2 Hz)", 5, 12.0f, 10.2f, 264.0f, 0.50f),
                stage("v25_gz_2", "Bilder ablegen (7,83 Hz)", 12, 10.2f, 7.83f, 264.0f, 0.54f),
                stage("v25_gz_3", "Abruf-Kette (11,5 Hz)", 6, 7.83f, 11.5f, 528.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v25_uq_intonation_sprache",
            name = "Sprachfluss · Natürliche Betonung",
            nameEn = "Speech Flow · Natural Cadence",
            category = ProgramCategory.LEARNING,
            description = "Geschmeidiges Nachsprechen und flüssige Aussprache in Fremdsprachen: Lyra (639 Hz) schwingt bilateral durch 10,6, 8,6 und 12,0 Hz.",
            descriptionEn = "Fluid shadowing and natural pronunciation in foreign tongues: Lyra (639 Hz) swings bilaterally through 10.6, 8.6 and 12.0 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_is_1", "Ohr öffnen (10,6 Hz)", 5, 12.2f, 10.6f, 319.5f, 0.50f),
                stage("v25_is_2", "Melodie tragen (8,6 Hz)", 10, 10.6f, 8.6f, 319.5f, 0.52f),
                stage("v25_is_3", "Sicher sprechen (12 Hz)", 6, 8.6f, 12.0f, 319.5f, 0.49f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            droneSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v25_uq_pruefung_ueberblick",
            name = "Prüfungs-Überblick · Schnelles Sortieren",
            nameEn = "Exam Overview · Fast Sorting",
            category = ProgramCategory.LEARNING,
            description = "Verwandelt Stoffmengen in eine ruhige Gliederung: Hemisphären-Klang (432 Hz) verknüpft 12,5 Hz SMR mit einem präzisen 40-Hz-Anker.",
            descriptionEn = "Turns dense study material into calm structure: Hemisphere Sound (432 Hz) combines 12.5 Hz SMR with a crisp 40 Hz anchor.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v25_pu_1", "Ruhe schaffen (12,5 Hz)", 5, 14.5f, 12.5f, 216.0f, 0.50f),
                stage("v25_pu_2", "Kernpunkte verknüpfen (40 Hz)", 9, 12.5f, 15.0f, 432.0f, 0.44f, gamma = true),
                stage("v25_pu_3", "Souveräne Ordnung (11 Hz)", 6, 15.0f, 11.0f, 216.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 39
        ),
        BrainwavePreset(
            id = "v25_uq_erzaehl_lagerfeuer",
            name = "Erzählkunst am Feuer · Bilder weben",
            nameEn = "Fireside Storytelling · Weaving Images",
            category = ProgramCategory.CREATIVITY,
            description = "Lässt Figuren, Stimmen und Wendungen organisch wachsen: Sternenstaub (417 Hz) schaukelt bilateral über 9,8, 6,6 und 10,4 Hz.",
            descriptionEn = "Lets characters, voices and plot turns grow organically: Stardust (417 Hz) rocks bilaterally across 9.8, 6.6 and 10.4 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_el_1", "Funken schlagen (9,8 Hz)", 5, 11.6f, 9.8f, 208.5f, 0.52f),
                stage("v25_el_2", "Bildertiefe (6,6 Hz)", 11, 9.8f, 6.6f, 208.5f, 0.54f),
                stage("v25_el_3", "Textfluss (10,4 Hz)", 7, 6.6f, 10.4f, 417.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v25_uq_kalligraphie_fluss",
            name = "Tuschpinsel · Ein Zug, ein Atem",
            nameEn = "Ink Brush · One Stroke, One Breath",
            category = ProgramCategory.FLOW,
            description = "Fließende Hand-Präzision ohne Zögern: Lotus-Teich (417 Hz) hält geschmeidige 9,6, 8,4 und 10,2 Hz.",
            descriptionEn = "Fluid hand precision without hesitation: Lotus Pond (417 Hz) holds supple 9.6, 8.4 and 10.2 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_kf_1", "Pinsel tauchen (9,6 Hz)", 5, 11.2f, 9.6f, 208.5f, 0.52f),
                stage("v25_kf_2", "Ein ruhiger Zug (8,4 Hz)", 12, 9.6f, 8.4f, 208.5f, 0.52f),
                stage("v25_kf_3", "Leeres Weiß (10,2 Hz)", 5, 8.4f, 10.2f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v25_uq_segel_rueckenwind",
            name = "Rückenwind · Mühelose Fahrt",
            nameEn = "Tailwind · Effortless Sailing",
            category = ProgramCategory.FLOW,
            description = "Wenn Arbeit von allein trägt: Kristall-Grotte (639 Hz) gleitet binaural durch 11,4, 10,2 und 12,2 Hz.",
            descriptionEn = "When work carries itself forward: Crystal Grotto (639 Hz) glides binaurally through 11.4, 10.2 and 12.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_sr_1", "Segel setzen (11,4 Hz)", 5, 12.8f, 11.4f, 319.5f, 0.50f),
                stage("v25_sr_2", "Steter Wind (10,2 Hz)", 14, 11.4f, 10.2f, 319.5f, 0.50f),
                stage("v25_sr_3", "Klare Fahrt (12,2 Hz)", 6, 10.2f, 12.2f, 319.5f, 0.49f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 45
        ),

        // =========================================================================
        // E. LEADERSHIP, VITALKRAFT & SOUVERÄNE PRÄSENZ — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v25_uq_moderatoren_ruhe",
            name = "Bühnenrand · Warme Klarheit vor dem Auftritt",
            nameEn = "Stage Wing · Warm Clarity Before Speaking",
            category = ProgramCategory.LEADERSHIP,
            description = "Verwandelt Lampenfieber in wache Ausstrahlung: Venus-Diplomatie (639 Hz) beruhigt binaural über 12,4, 10,0 und 11,2 Hz.",
            descriptionEn = "Turns stage nerves into warm presence: Venus Diplomacy (639 Hz) steadies binaurally across 12.4, 10.0 and 11.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_mr_1", "Atem erden (12,4 Hz)", 5, 15.0f, 12.4f, 319.5f, 0.50f),
                stage("v25_mr_2", "Sichere Stimme (10 Hz)", 9, 12.4f, 10.0f, 319.5f, 0.52f),
                stage("v25_mr_3", "Offener Blick (11,2 Hz)", 5, 10.0f, 11.2f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v25_uq_brueckenbau_team",
            name = "Brückenbau · Gemeinsamer Takt",
            nameEn = "Bridge Building · Shared Tempo",
            category = ProgramCategory.LEADERSHIP,
            description = "Stimmt auf respektvolle Gespräche und tragfähige Kompromisse ein: Szepter der Macht (396 Hz) hält bilateral 10,8, 9,4 und 10,6 Hz.",
            descriptionEn = "Tunes the mind for respectful dialogue and lasting agreement: Scepter of Power (396 Hz) holds bilateral 10.8, 9.4 and 10.6 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_bt_1", "Spannung abbauen", 5, 13.0f, 10.8f, 198.0f, 0.50f),
                stage("v25_bt_2", "Zuhören (9,4 Hz)", 10, 10.8f, 9.4f, 198.0f, 0.52f),
                stage("v25_bt_3", "Klare Einigung (10,6 Hz)", 6, 9.4f, 10.6f, 198.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 17
        ),
        BrainwavePreset(
            id = "v25_uq_entscheidungs_sprint",
            name = "Schlussstrich · Klare Priorität",
            nameEn = "Clean Cut · Clear Priority",
            category = ProgramCategory.EXECUTIVE,
            description = "Beendet endloses Abwägen in 20 Minuten: Schwert der Klarheit (528 Hz) taktet isochron bei 14, 17,8 und 13,2 Hz.",
            descriptionEn = "Ends endless second-guessing in 20 minutes: Sword of Clarity (528 Hz) ticks isochronically at 14, 17.8 and 13.2 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v25_es_1", "Kriterien schärfen (14 Hz)", 5, 12.2f, 14.0f, 264.0f, 0.48f),
                stage("v25_es_2", "Auswahl treffen (17,8 Hz)", 10, 14.0f, 17.8f, 528.0f, 0.44f),
                stage("v25_es_3", "Ruhig vertreten (13,2 Hz)", 5, 17.8f, 13.2f, 264.0f, 0.49f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v25_uq_kaltstart_vitalitaet",
            name = "Morgenwind · Klare Belebung",
            nameEn = "Morning Wind · Crisp Activation",
            category = ProgramCategory.ENERGY,
            description = "Weckt wache Lebensenergie für den ersten großen Block: Pulsar-Regeneration (285 Hz) hebt isochron von 11,5 über 16,5 auf 19,2 Hz.",
            descriptionEn = "Wakes crisp vitality for the first big block: Pulsar Regeneration (285 Hz) rises isochronically from 11.5 through 16.5 to 19.2 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v25_kv_1", "Wach werden (11,5 → 14 Hz)", 5, 11.5f, 14.0f, 285.0f, 0.48f),
                stage("v25_kv_2", "Schwung (16,5 → 19,2 Hz)", 9, 16.5f, 19.2f, 285.0f, 0.43f),
                stage("v25_kv_3", "Stabile Energie (15,2 Hz)", 5, 19.2f, 15.2f, 285.0f, 0.47f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 29
        ),
        BrainwavePreset(
            id = "v25_uq_mittags_neustart",
            name = "Zweite Welle · Nachmittags-Auftrieb",
            nameEn = "Second Wave · Afternoon Lift",
            category = ProgramCategory.ENERGY,
            description = "Vertreibt Trägheit sanft ohne Übersteuerung: Majestät-Feuer (396 Hz) schiebt monaural von 10,8 auf klare 17,5 Hz.",
            descriptionEn = "Lifts afternoon heaviness without overdriving: Majesty Fire (396 Hz) rises monaurally from 10.8 to clean 17.5 Hz.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v25_mn_1", "Schwere abschütteln", 4, 10.8f, 13.8f, 198.0f, 0.48f),
                stage("v25_mn_2", "Frische Wachheit (17,5 Hz)", 10, 13.8f, 17.5f, 396.0f, 0.44f),
                stage("v25_mn_3", "Arbeitsfluss (14,5 Hz)", 5, 17.5f, 14.5f, 198.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 10
        ),
        BrainwavePreset(
            id = "v25_uq_atem_erholung_herz",
            name = "Ruhiger Puls · Sanfte Abend-Entlastung",
            nameEn = "Steady Pulse · Gentle Evening Relief",
            category = ProgramCategory.HEALTH,
            description = "Unterstützt bewusste Regeneration nach körperlicher Anstrengung: Ewige Jugend (528 Hz) gleitet binaural über 9,2, 6,8 und 7,83 Hz.",
            descriptionEn = "Supports mindful recovery after physical effort: Eternal Youth (528 Hz) glides binaurally across 9.2, 6.8 and 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_ae2_1", "Atem dehnen (9,2 Hz)", 5, 11.4f, 9.2f, 264.0f, 0.52f),
                stage("v25_ae2_2", "Körper-Ruhe (6,8 Hz)", 12, 9.2f, 6.8f, 264.0f, 0.55f),
                stage("v25_ae2_3", "Wohliges Gleichmaß (7,83 Hz)", 6, 6.8f, 7.83f, 264.0f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 30
        ),

        // =========================================================================
        // F. INNERE ALCHEMIE, PSYCHOTHERAPIE & ENERGIEBAHNEN — 8 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v25_uq_mitgefuehl_stimme",
            name = "Freundliche Stimme · Selbstmitgefühl",
            nameEn = "Kind Voice · Self-Compassion",
            category = ProgramCategory.THERAPIE,
            description = "Wohltuende Begleitung für sanfte innere Dialoge (kein Therapie-Ersatz): Fülle-Tempel (528 Hz) wiegt bilateral bei 9,4, 6,8 und 8,6 Hz.",
            descriptionEn = "Warm audio support for gentle inner dialogue (not a medical substitute): Abundance Temple (528 Hz) rocks bilaterally at 9.4, 6.8 and 8.6 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_ms_1", "Weicher ankommen (9,4 Hz)", 6, 11.2f, 9.4f, 264.0f, 0.52f),
                stage("v25_ms_2", "Herzraum halten (6,8 Hz)", 11, 9.4f, 6.8f, 264.0f, 0.55f),
                stage("v25_ms_3", "Freundlicher Blick (8,6 Hz)", 6, 6.8f, 8.6f, 264.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 23
        ),
        BrainwavePreset(
            id = "v25_uq_grenzen_sanft_setzen",
            name = "Gartentor · Klare Grenzen in Ruhe",
            nameEn = "Garden Gate · Calm Boundaries",
            category = ProgramCategory.THERAPIE,
            description = "Stärkt innere Abgrenzung ohne Härte (begleitende Klanghilfe): Materie-Verdichtung (417 Hz) stabilisiert binaural bei 10,2, 8,0 und 9,8 Hz.",
            descriptionEn = "Supports calm personal boundaries without harshness (audio aid): Matter Density (417 Hz) stabilizes binaurally at 10.2, 8.0 and 9.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_gs_1", "Eigenen Raum spüren", 6, 12.0f, 10.2f, 208.5f, 0.52f),
                stage("v25_gs_2", "Ruhiger Stand (8 Hz)", 11, 10.2f, 8.0f, 208.5f, 0.54f),
                stage("v25_gs_3", "Klare Grenze (9,8 Hz)", 6, 8.0f, 9.8f, 208.5f, 0.51f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 21
        ),
        BrainwavePreset(
            id = "v25_uq_sicherer_hafen_nebel",
            name = "Stiller Hafen · Nach dem Gewitter",
            nameEn = "Quiet Harbor · After the Storm",
            category = ProgramCategory.THERAPIE,
            description = "Sanftes Ausklingen nach aufwühlenden Tagen (begleitende Unterstützung): Nachtnebel (396 Hz) beruhigt binaural über 8,6, 5,8 und 7,4 Hz.",
            descriptionEn = "Gentle calming after turbulent days (supportive audio): Night Mist (396 Hz) settles binaurally across 8.6, 5.8 and 7.4 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_sh2_1", "Wellen abklingen (8,6 Hz)", 6, 10.8f, 8.6f, 198.0f, 0.54f),
                stage("v25_sh2_2", "Geborgener Grund (5,8 Hz)", 12, 8.6f, 5.8f, 198.0f, 0.56f),
                stage("v25_sh2_3", "Leises Durchatmen (7,4 Hz)", 6, 5.8f, 7.4f, 198.0f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 6
        ),
        BrainwavePreset(
            id = "v25_uq_traumtor_alchemie",
            name = "Traumtor aus Jade · Stille Schwelle",
            nameEn = "Jade Dream Gate · Quiet Threshold",
            category = ProgramCategory.ALCHEMIE,
            description = "Rein akustische Kontemplations-Emulation an der Schwelle zwischen Bild und Stille: Helios-Nacht (528 Hz) verbindet 5,2 Hz Theta mit sanftem 40-Hz-Funken.",
            descriptionEn = "Pure acoustic contemplation emulation at the threshold of image and silence: Helios Night (528 Hz) links 5.2 Hz theta with a soft 40 Hz spark.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v25_tj_1", "Schwelle betreten (8,8 Hz)", 6, 10.8f, 8.8f, 264.0f, 0.52f),
                stage("v25_tj_2", "Jade-Tiefe (5,2 Hz)", 10, 8.8f, 5.2f, 264.0f, 0.56f),
                stage("v25_tj_3", "Klarer Traumfunken (40 Hz)", 7, 5.2f, 7.4f, 528.0f, 0.44f, gamma = true),
                stage("v25_tj_4", "Sanfte Rückkehr (8,4 Hz)", 5, 7.4f, 8.4f, 264.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 10
        ),
        BrainwavePreset(
            id = "v25_uq_ereignishorizont_stille",
            name = "Ereignishorizont · Gedehnter Moment",
            nameEn = "Event Horizon · Stretched Moment",
            category = ProgramCategory.ALCHEMIE,
            description = "Tiefe, dunkle Klangschwere für weite Selbstbeobachtung: Event Horizon (396 Hz) senkt binaural von 8,2 auf stille 4,2 Hz.",
            descriptionEn = "Deep, dark acoustic gravity for wide self-observation: Event Horizon (396 Hz) descends binaurally from 8.2 to still 4.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_eh_1", "Rand berühren (8,2 Hz)", 6, 10.5f, 8.2f, 198.0f, 0.54f),
                stage("v25_eh_2", "Zeitdehnung (4,2 Hz)", 12, 8.2f, 4.2f, 198.0f, 0.57f),
                stage("v25_eh_3", "Wache Stille (6,8 Hz)", 6, 4.2f, 6.8f, 198.0f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 5
        ),
        BrainwavePreset(
            id = "v25_uq_wurzel_basis_trommel",
            name = "Basalt-Wurzel · Stabile Erde",
            nameEn = "Basalt Root · Steady Earth",
            category = ProgramCategory.CHAKRA,
            description = "Körpernahe Erdung für das Basis-Zentrum: Ewige Achse (136 Hz) trägt monaural ruhige 7,83, 6,2 und 8,2 Hz.",
            descriptionEn = "Bodily grounding for the root center: Eternal Axis (136 Hz) carries steady monaural 7.83, 6.2 and 8.2 Hz.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v25_bw_1", "Boden fühlen (7,83 Hz)", 6, 9.6f, 7.83f, 136.1f, 0.54f),
                stage("v25_bw_2", "Tiefe Verwurzelung (6,2 Hz)", 11, 7.83f, 6.2f, 136.1f, 0.56f),
                stage("v25_bw_3", "Ruhige Kraft (8,2 Hz)", 6, 6.2f, 8.2f, 136.1f, 0.53f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 36
        ),
        BrainwavePreset(
            id = "v25_uq_herz_lotos_kohaerenz",
            name = "Herz-Lotos · Offene Wärme",
            nameEn = "Heart Lotus · Open Warmth",
            category = ProgramCategory.CHAKRA,
            description = "Sanfte, balancierte Mitte für Mitgefühl und Weite: Fülle-Resonanz (528 Hz) breitet bilateral 9,8, 7,83 und 10,4 Hz aus.",
            descriptionEn = "Soft, balanced center for compassion and openness: Abundance Resonance (528 Hz) opens bilateral 9.8, 7.83 and 10.4 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_hl_1", "Brustkorb weiten (9,8 Hz)", 5, 11.4f, 9.8f, 264.0f, 0.52f),
                stage("v25_hl_2", "Goldene Mitte (7,83 Hz)", 12, 9.8f, 7.83f, 528.0f, 0.54f),
                stage("v25_hl_3", "Wache Güte (10,4 Hz)", 5, 7.83f, 10.4f, 264.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 38
        ),
        BrainwavePreset(
            id = "v25_uq_stirn_stern_orion",
            name = "Stirn-Stern · Klare Innenschau",
            nameEn = "Brow Star · Clear Insight",
            category = ProgramCategory.CHAKRA,
            description = "Ruhiger Blick für Intuition und feine Wahrnehmung: Orion (852 Hz) hebt binaural von 8,4 über 6,4 auf helle 9,6 Hz.",
            descriptionEn = "Quiet gaze for intuition and subtle perception: Orion (852 Hz) lifts binaurally from 8.4 through 6.4 to clear 9.6 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_ss_1", "Stirn klären (8,4 Hz)", 5, 10.6f, 8.4f, 213.0f, 0.52f),
                stage("v25_ss_2", "Sternenlicht (6,4 Hz)", 11, 8.4f, 6.4f, 426.0f, 0.54f),
                stage("v25_ss_3", "Klare Sicht (9,6 Hz)", 6, 6.4f, 9.6f, 213.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 17
        ),

        // =========================================================================
        // G. STILLE GIPFEL, KATHEDRALEN & JUBILÄUMS-FINALS — 7 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v25_uq_krone_der_achthundert",
            name = "Krone der Stille · Jubiläums-Harmonie 800",
            nameEn = "Crown of Stillness · Jubilee Harmony 800",
            category = ProgramCategory.GOETTLICH,
            description = "Zum 800-Programme-Meilenstein: Kronen-Singularität (963 Hz) vereint 9,6 Hz Alpha, 6,0 Hz Theta und einen leuchtenden 40-Hz-Gamma-Moment.",
            descriptionEn = "Marking the 800-program milestone: Crown Singularity (963 Hz) unites 9.6 Hz alpha, 6.0 Hz theta and a radiant 40 Hz gamma crest.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v25_ka_1", "Goldener Eintritt (9,6 Hz)", 6, 11.8f, 9.6f, 240.75f, 0.52f),
                stage("v25_ka_2", "Tiefe Weite (6 Hz)", 10, 9.6f, 6.0f, 240.75f, 0.54f),
                stage("v25_ka_3", "Krone des Lichts (40 Hz)", 8, 6.0f, 9.2f, 481.5f, 0.44f, gamma = true),
                stage("v25_ka_4", "Friedlicher Nachklang (8,5 Hz)", 6, 9.2f, 8.5f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 31
        ),
        BrainwavePreset(
            id = "v25_uq_orakel_stern_morgen",
            name = "Orakelstern · Stille Gewissheit",
            nameEn = "Oracle Star · Quiet Certainty",
            category = ProgramCategory.GOETTLICH,
            description = "Hohe, klare Kontemplation ohne Schwere: Orakel-Stern (852 Hz) öffnet binaural über 9,4, 6,6 und 8,2 Hz.",
            descriptionEn = "High, lucid contemplation without heaviness: Oracle Star (852 Hz) opens binaurally across 9.4, 6.6 and 8.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_os_1", "Lauschen (9,4 Hz)", 6, 11.0f, 9.4f, 213.0f, 0.52f),
                stage("v25_os_2", "Sternenfeld (6,6 Hz)", 11, 9.4f, 6.6f, 426.0f, 0.54f),
                stage("v25_os_3", "Klare Antwort (8,2 Hz)", 6, 6.6f, 8.2f, 213.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 6
        ),
        BrainwavePreset(
            id = "v25_uq_schoepfer_kanal_licht",
            name = "Quelllicht · Freier Schöpfungsstrom",
            nameEn = "Source Light · Open Creation Stream",
            category = ProgramCategory.GOETTLICH,
            description = "Für reine Inspiration und dankbare Größe: Schöpfer-Licht (528 Hz) strömt bilateral durch 10,4, 7,83 und 9,6 Hz.",
            descriptionEn = "Built for pure inspiration and grateful expanse: Creator Light (528 Hz) streams bilaterally through 10.4, 7.83 and 9.6 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_sl_1", "Öffnen (10,4 Hz)", 5, 12.0f, 10.4f, 264.0f, 0.52f),
                stage("v25_sl_2", "Strömendes Licht (7,83 Hz)", 12, 10.4f, 7.83f, 528.0f, 0.54f),
                stage("v25_sl_3", "Feste Freude (9,6 Hz)", 6, 7.83f, 9.6f, 264.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 20
        ),
        BrainwavePreset(
            id = "v25_uq_gipfel_ruhe_einsamkeit",
            name = "Schneegipfel · Stille über allem",
            nameEn = "Snow Summit · Stillness Above All",
            category = ProgramCategory.MEDITATION,
            description = "Klare, hochalpine Präsenz ohne Ablenkung: Krone der Einsamkeit (136 Hz) senkt binaural ruhig über 9,0, 5,8 und 7,83 Hz.",
            descriptionEn = "Crisp, high-alpine presence without distraction: Crown of Solitude (136 Hz) descends binaurally across 9.0, 5.8 and 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_gr_1", "Höhenluft (9 Hz)", 6, 10.8f, 9.0f, 136.1f, 0.52f),
                stage("v25_gr_2", "Klare Weite (5,8 Hz)", 12, 9.0f, 5.8f, 136.1f, 0.55f),
                stage("v25_gr_3", "Heimliche Wärme (7,83 Hz)", 6, 5.8f, 7.83f, 136.1f, 0.53f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v25_uq_galaxis_schleier_tiefe",
            name = "Galaxis-Schleier · Tiefe ohne Rand",
            nameEn = "Galaxy Veil · Edge-Free Depth",
            category = ProgramCategory.DEPTH,
            description = "Langsame kosmische Stille für erfahrene Hörer: Galaxis-Schleier (852 Hz) sinkt hybrid über 7,6, 4,0 und 2,6 Hz.",
            descriptionEn = "Slow cosmic silence for seasoned listeners: Galaxy Veil (852 Hz) descends in hybrid mode across 7.6, 4.0 and 2.6 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v25_gs2_1", "Schleier öffnen (7,6 Hz)", 6, 9.8f, 7.6f, 213.0f, 0.54f),
                stage("v25_gs2_2", "Raumlosigkeit (4 Hz)", 12, 7.6f, 4.0f, 213.0f, 0.57f),
                stage("v25_gs2_3", "Tiefe Stille (2,6 Hz)", 10, 4.0f, 2.6f, 213.0f, 0.59f),
                stage("v25_gs2_4", "Sanftes Zurück (7 Hz)", 5, 2.6f, 7.0f, 213.0f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.32f,
            divineSphereIndex = 49
        ),
        BrainwavePreset(
            id = "v25_uq_abendsonne_honig",
            name = "Abendsonne · Honigfarbenes Licht",
            nameEn = "Evening Sun · Honey-Tinted Light",
            category = ProgramCategory.MOOD,
            description = "Dankbarer Abschluss eines erfüllten Tages: Goldener Chor (528 Hz) wärmt bilateral über 10,4, 8,6 und 9,4 Hz.",
            descriptionEn = "Grateful close to a fulfilling day: Golden Choir (528 Hz) warms bilaterally across 10.4, 8.6 and 9.4 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v25_ah_1", "Tag abrunden (10,4 Hz)", 5, 11.8f, 10.4f, 264.0f, 0.52f),
                stage("v25_ah_2", "Goldene Zufriedenheit (8,6 Hz)", 11, 10.4f, 8.6f, 264.0f, 0.54f),
                stage("v25_ah_3", "Ruhiges Lächeln (9,4 Hz)", 5, 8.6f, 9.4f, 264.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v25_uq_om_abyss_nacht",
            name = "Om-Abyss · Tiefe Nacht-Verankerung",
            nameEn = "Om Abyss · Deep Night Anchor",
            category = ProgramCategory.SLEEP,
            description = "Schwereloses Einsinken auf tiefem Om-Träger: Om-Abyss (136 Hz) gleitet binaural über 5,8, 2,8 und 1,2 Hz in erholsame Stille.",
            descriptionEn = "Weightless drift atop a deep Om carrier: Om Abyss (136 Hz) glides binaurally across 5.8, 2.8 and 1.2 Hz into restorative stillness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v25_oa_1", "Schwere loslassen (5,8 Hz)", 8, 8.0f, 5.8f, 136.1f, 0.56f),
                stage("v25_oa_2", "Tiefe Mulde (2,8 Hz)", 14, 5.8f, 2.8f, 136.1f, 0.58f),
                stage("v25_oa_3", "Stiller Schlaf (1,2 Hz)", 18, 2.8f, 1.2f, 136.1f, 0.60f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.32f,
            droneSphereIndex = 21
        )
    )
}
