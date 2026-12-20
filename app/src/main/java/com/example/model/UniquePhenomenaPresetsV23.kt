package com.example.model

/**
 * Vol. 23 — Akustische Mythen, Sinnestäuschungen, Raum-Phänomene & Seltene Meister-Übergänge (38 Programme):
 *   A. Akustische Sinnestäuschungen & Wahrnehmungs-Labore (7 — FRONTIER 2, CREATIVITY 1, DIGITAL_DETOX 1, FOCUS 1, EQUILIBRIUM 1, ALCHEMIE 1)
 *   B. Historische & Mythische Klang-Reisen (6 — DEPTH 1, MEDITATION 1, LEARNING 1, GOETTLICH 1, MOOD 1, FLOW 1)
 *   C. Extrem-Naturräume & Elementar-Welten (6 — ENERGY 1, DIGITAL_DETOX 1, HEALTH 2, SLEEP 2)
 *   D. Erfinder-Geist, Wissenschaft & Radikale Synthese (7 — COGNITION 2, FOCUS 1, CREATIVITY 1, LEARNING 1, FRONTIER 1, ENERGY 1)
 *   E. Seelische Alchemie, Tiefe & Herzens-Handwerk (6 — THERAPIE 2, ALCHEMIE 1, MOOD 1, CHAKRA 2)
 *   F. Kosmische Souveränität, Stille & Seltene Spitzenzustände (6 — GOETTLICH 2, SOVEREIGN 1, ALCHEMIE 1, DEPTH 1, MEDITATION 1)
 *
 * Meilenstein: 672 + 38 = 710 eingebaute Mehrphasen-Programme,
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_unique_v23.rs`.
 */
object UniquePhenomenaPresetsV23 {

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
        // A. AKUSTISCHE SINNESTÄUSCHUNGEN & WAHRNEHMUNGS-LABORE — 7 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v23_uq_phantom_tiefe_harmonik",
            name = "Phantom-Grundton · Das fehlende Fundament",
            nameEn = "Phantom Fundamental · Missing Bass Illusion",
            category = ProgramCategory.FRONTIER,
            description = "Inspiriert vom akustischen Residualton-Phänomen, bei dem das Gehirn selbst den tiefen Grundton ergänzt: Venus-Orbit (639 Hz) öffnet über 14, 9,5 und 5,8 Hz subtile Tiefen-Wahrnehmung.",
            descriptionEn = "Inspired by the missing-fundamental auditory illusion where the brain synthesizes deep bass itself: Venus Orbit (639 Hz) unfolds across 14, 9.5 and 5.8 Hz into subtle depth perception.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_pt_1", "Obertöne scharf stellen", 5, 14.0f, 11.2f, 319.5f, 0.50f),
                stage("v23_pt_2", "Residualton spüren (9,5 Hz)", 8, 11.2f, 9.5f, 319.5f, 0.52f),
                stage("v23_pt_3", "Innere Tiefe (5,8 Hz)", 10, 9.5f, 5.8f, 159.75f, 0.54f),
                stage("v23_pt_4", "Klarer Rückklang (10,5 Hz)", 5, 5.8f, 10.5f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 13
        ),
        BrainwavePreset(
            id = "v23_uq_tempo_tanz_polyrhythmus",
            name = "Polyrhythmus-Geist · 3 gegen 4 denken",
            nameEn = "Polyrhythmic Mind · Thinking in 3 Against 4",
            category = ProgramCategory.CREATIVITY,
            description = "Geschmeidige bilaterale Wellen für musikalische und kreative Beweglichkeit: Dunkle Äther-Harfe (639 Hz) wechselt spielerisch zwischen 12, 9, 13,5 und entspannten 8,5 Hz.",
            descriptionEn = "Fluid bilateral waves built for musical and creative agility: Dark Aether Harp (639 Hz) dances gracefully between 12, 9, 13.5 and relaxed 8.5 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v23_tt_1", "Dreiertakt (12 Hz)", 5, 12.0f, 9.0f, 319.5f, 0.50f),
                stage("v23_tt_2", "Vierteltakt (9 Hz)", 8, 9.0f, 13.5f, 319.5f, 0.48f),
                stage("v23_tt_3", "Verzahnung (13,5 Hz)", 8, 13.5f, 10.2f, 319.5f, 0.48f),
                stage("v23_tt_4", "Weiches Ausrollen (8,5 Hz)", 5, 10.2f, 8.5f, 159.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v23_uq_zeitkristall_pendel",
            name = "Zeitkristall-Pendel · Tiefe ↔ Funke",
            nameEn = "Time Crystal Pendulum · Depth ↔ Spark",
            category = ProgramCategory.FRONTIER,
            description = "Seltene Wechsel-Architektur aus scharfem Polwechsel: Dunkle Solaris (528 Hz) pendelt zweimal zwischen 18 Hz Schärfe und 6 Hz Ruhe, bevor ein 40-Hz-Blitz alles zusammenfügt.",
            descriptionEn = "A rare polarity-switching architecture: Dark Solaris (528 Hz) oscillates twice between 18 Hz precision and 6 Hz stillness before a 40 Hz spark unifies the field.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v23_zk_1", "Polwechsel I (18 → 6 Hz)", 6, 18.0f, 6.0f, 264f, 0.48f),
                stage("v23_zk_2", "Polwechsel II (6 → 18 Hz)", 6, 6.0f, 18.0f, 264f, 0.46f),
                stage("v23_zk_3", "Polwechsel III (18 → 6 Hz)", 6, 18.0f, 6.0f, 132f, 0.52f),
                stage("v23_zk_4", "Kristall-Synthese (40 Hz)", 7, 6.0f, 11.5f, 528f, 0.42f, gamma = true)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 10
        ),
        BrainwavePreset(
            id = "v23_uq_echokammer_stille",
            name = "Reflexionsfreier Raum · Nachhall löschen",
            nameEn = "Anechoic Chamber · Erasing the Echo",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Lässt geistige Echos von Chats, Feeds und Terminen abklingen: Orion-Äther (852 Hz) senkt mentale Unruhe von 12,5 über 8,2 in kristallklare 9,4 Hz Gegenwärtigkeit.",
            descriptionEn = "Lets lingering echoes of messages and noise fade completely: Orion Ether (852 Hz) settles mental clutter from 12.5 through 8.2 into clear 9.4 Hz presence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_ek_1", "Nachhall dämpfen", 5, 12.5f, 9.8f, 213f, 0.52f),
                stage("v23_ek_2", "Absoluter Nullhall (8,2 Hz)", 13, 9.8f, 8.2f, 213f, 0.54f),
                stage("v23_ek_3", "Reine Luft (9,4 Hz)", 5, 8.2f, 9.4f, 426f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 17
        ),
        BrainwavePreset(
            id = "v23_uq_optischer_horizont_fokus",
            name = "Panoramablick → Laserpunkt",
            nameEn = "Panoramic Gaze → Laser Point",
            category = ProgramCategory.FOCUS,
            description = "Zuerst die Weite wahrnehmen, dann messerscharf bündeln: Omniscience-Halo (741 Hz) führt isochron von weiten 11,0 Hz in gestochene 14,5 Hz Fokusschärfe und entspannt auf 12,0 Hz.",
            descriptionEn = "First widen perception, then converge sharply: Omniscience Halo (741 Hz) guides isochronic attention from open 11.0 Hz into razor-clean 14.5 Hz focus, resting at 12.0 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v23_oh_1", "Weitwinkel öffnen (11 Hz)", 5, 10.0f, 11.0f, 185.25f, 0.50f),
                stage("v23_oh_2", "Punkt-Fokus (14,5 Hz)", 15, 11.0f, 14.5f, 370.5f, 0.44f),
                stage("v23_oh_3", "Ruhige Schärfe (12 Hz)", 5, 14.5f, 12.0f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v23_uq_schwebende_stimmgabel",
            name = "Schwebende Stimmgabel · Symmetrie",
            nameEn = "Floating Tuning Fork · Symmetry",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Reine, zentrierte Balance wie ein angeschlagener Metallstab: Seelen-Spiegel (852 Hz) schwingt monaural exakt von 10,2 über 7,83 Hz Erdfrequenz zurück auf 10,2 Hz.",
            descriptionEn = "Pure centered poise like a struck tuning fork: Soul Mirror (852 Hz) arcs monaurally from 10.2 down to 7.83 Hz earth resonance and cleanly back to 10.2 Hz.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v23_ss_1", "Einschwingen (10,2 → 7,83 Hz)", 7, 10.2f, 7.83f, 213f, 0.50f),
                stage("v23_ss_2", "Ruhiger Kern (7,83 Hz)", 10, 7.83f, 7.83f, 213f, 0.52f),
                stage("v23_ss_3", "Ausschwingen (7,83 → 10,2 Hz)", 7, 7.83f, 10.2f, 213f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v23_uq_traum_geometrie_tessera",
            name = "Heilige Mosaike · Innere Geometrie",
            nameEn = "Sacred Mosaics · Inner Geometry",
            category = ProgramCategory.ALCHEMIE,
            description = "Lebendige Klang-Mandala-Schau hinter geschlossenen Augen: Orakel-Stern (852 Hz) gleitet in 4,8 Hz Bildtiefe mit feinem 40-Hz-Lichtimpuls für innere Musterklarheit.",
            descriptionEn = "Living acoustic mandalas behind closed eyes: Oracle Star (852 Hz) drifts into 4.8 Hz imagery depth with a subtle 40 Hz light pulse for pattern clarity.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v23_tg_1", "Flächen ordnen (9,5 Hz)", 5, 10.5f, 7.83f, 213f, 0.52f),
                stage("v23_tg_2", "Mosaik-Tiefe (4,8 Hz)", 11, 7.83f, 4.8f, 106.5f, 0.54f),
                stage("v23_tg_3", "Licht-Geometrie (40 Hz)", 7, 4.8f, 7.2f, 426f, 0.44f, gamma = true),
                stage("v23_tg_4", "Nachbild halten (8,8 Hz)", 5, 7.2f, 8.8f, 213f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 6
        ),

        // =========================================================================
        // B. HISTORISCHE & MYTHISCHE KLANG-REISEN — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v23_uq_delphi_orakel_nebel",
            name = "Tempel von Delphi · Eine stille Frage",
            nameEn = "Temple of Delphi · Holding One Question",
            category = ProgramCategory.DEPTH,
            description = "Lege eine einzige offene Frage in die Tiefe und lausche ohne Hast: Monolith-Glocken (852 Hz) trägt von 10,0 über 6,5 und 4,5 Hz bis in ruhige 8,8 Hz Antwortbereitschaft.",
            descriptionEn = "Place one open question into deep stillness and listen without forcing: Monolith Bells (852 Hz) moves from 10.0 through 6.5 and 4.5 Hz to calm 8.8 Hz receptivity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_do_1", "Frage formulieren", 5, 10.0f, 7.83f, 213f, 0.52f),
                stage("v23_do_2", "Tempelnebel (6,5 Hz)", 8, 7.83f, 6.5f, 213f, 0.54f),
                stage("v23_do_3", "Tiefe Antwortruhe (4,5 Hz)", 10, 6.5f, 4.5f, 106.5f, 0.56f),
                stage("v23_do_4", "Aufsteigen & hören (8,8 Hz)", 6, 4.5f, 8.8f, 213f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v23_uq_kyoto_moosgarten_morgen",
            name = "Moosgarten in Kyoto · Morgengrauen",
            nameEn = "Kyoto Moss Garden · First Light",
            category = ProgramCategory.MEDITATION,
            description = "Rechenlinien im weißen Kies, Tau auf altem Stein: Lotus-Teich (417 Hz) lässt den Atem weich von 9,5 über 7,0 in stille 8,4 Hz Gegenwärtigkeit fließen.",
            descriptionEn = "Raked lines in white gravel, dew on ancient stone: Moonlit Lotus Pond (417 Hz) eases breath from 9.5 through 7.0 into quiet 8.4 Hz presence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_km_1", "Schuhe ausziehen (9,5 Hz)", 5, 10.5f, 9.5f, 208.5f, 0.52f),
                stage("v23_km_2", "Tau auf Moos (7,0 Hz)", 14, 9.5f, 7.0f, 104.25f, 0.54f),
                stage("v23_km_3", "Stiller Morgen (8,4 Hz)", 6, 7.0f, 8.4f, 208.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v23_uq_alexandria_papyrus_lesen",
            name = "Lesesaal von Alexandria · Tiefes Lesen",
            nameEn = "Reading Hall of Alexandria · Deep Study",
            category = ProgramCategory.LEARNING,
            description = "Müheloses Eintauchen in lange Texte und komplexe Bücher: Akasha-Archiv (528 Hz) begleitet konzentriertes Lesen von 13,0 über 10,5 und 8,0 Hz Aufnahme bis 11,2 Hz Klarheit.",
            descriptionEn = "Effortless immersion in long texts and dense books: Akasha Archive (528 Hz) sustains reading flow from 13.0 through 10.5 and 8.0 Hz retention to 11.2 Hz clarity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_ap_1", "Seiten öffnen (13 Hz)", 5, 13.0f, 10.5f, 264f, 0.48f),
                stage("v23_ap_2", "Lesefluss (10,5 Hz)", 14, 10.5f, 8.8f, 264f, 0.50f),
                stage("v23_ap_3", "Speichertiefe (8,0 Hz)", 9, 8.8f, 8.0f, 264f, 0.52f),
                stage("v23_ap_4", "Zusammenfassen (11,2 Hz)", 5, 8.0f, 11.2f, 264f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v23_uq_pythagoras_monochord_saite",
            name = "Pythagoras · Intervalle der Sphären",
            nameEn = "Pythagoras · Harmonic Ratios of the Spheres",
            category = ProgramCategory.GOETTLICH,
            description = "Reine Träger-Intervalle in Ganzzahl-Verhältnissen (1:2, 2:3, 3:4): Kronen-Singularität (963 Hz) webt eine mathematisch reine Kathedrale von 10,0 bis 4,8 Hz.",
            descriptionEn = "Pure whole-number harmonic ratios (1:2, 2:3, 3:4): Crown Singularity (963 Hz) weaves a mathematically pure cathedral descending from 10.0 to 4.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_pm_1", "Oktave 1:2 (240,75 Hz)", 6, 10.0f, 8.0f, 240.75f, 0.52f),
                stage("v23_pm_2", "Quinte 2:3 (361,1 Hz)", 8, 8.0f, 6.0f, 361.1f, 0.52f),
                stage("v23_pm_3", "Quarte 3:4 (481,5 Hz)", 9, 6.0f, 4.8f, 481.5f, 0.54f),
                stage("v23_pm_4", "Einklang (240,75 Hz)", 6, 4.8f, 7.83f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 31
        ),
        BrainwavePreset(
            id = "v23_uq_nordische_halle_met",
            name = "Warme Winterhalle · Zuversicht & Kraft",
            nameEn = "Warm Winter Hall · Hearth & Cheer",
            category = ProgramCategory.MOOD,
            description = "Wie ein wärmendes Feuer an dunklen Tagen: Imperial-Samt (174 Hz) stärkt ruhige Heiterkeit und Geborgenheit von 9,2 über 11,0 in stabile 10,2 Hz Gelassenheit.",
            descriptionEn = "Like a sheltering fire on dark winter days: Imperial Velvet (174 Hz) fosters buoyant warmth and ease from 9.2 through 11.0 to steady 10.2 Hz contentment.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_nh_1", "Kälte abschütteln", 5, 9.2f, 10.4f, 174f, 0.50f),
                stage("v23_nh_2", "Helles Lachen (11,0 Hz)", 11, 10.4f, 11.0f, 174f, 0.50f),
                stage("v23_nh_3", "Ruhige Zuversicht", 6, 11.0f, 10.2f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 13
        ),
        BrainwavePreset(
            id = "v23_uq_seidenstrasse_karawane",
            name = "Seidenstraße · Gleichmäßiger Horizont-Flow",
            nameEn = "Silk Road · Steady Horizon Flow",
            category = ProgramCategory.FLOW,
            description = "Ein ruhiges, ausdauerndes Vorwärtsgleiten ohne Ermüdung: Goldener Kosmos (414,2 Hz) trägt bilateral im sanften Reisetakt von 11,5 über 8,8 und 9,6 auf 10,4 Hz.",
            descriptionEn = "A steady, tireless onward glide across open space: Golden Cosmos (414.2 Hz) carries bilateral momentum across 11.5, 8.8, 9.6 and 10.4 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v23_sk_1", "Aufbruch im Morgenrot", 5, 11.5f, 9.8f, 207.1f, 0.50f),
                stage("v23_sk_2", "Gleichschritt (8,8 Hz)", 10, 9.8f, 8.8f, 207.1f, 0.52f),
                stage("v23_sk_3", "Weite Dünen (9,6 Hz)", 10, 8.8f, 9.6f, 207.1f, 0.52f),
                stage("v23_sk_4", "Oase am Horizont", 5, 9.6f, 10.4f, 207.1f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 23
        ),

        // =========================================================================
        // C. EXTREM-NATURRÄUME & ELEMENTAR-WELTEN — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v23_uq_vulkan_kratersee_daemmerung",
            name = "Kratersee im Morgenlicht · Klare Energie",
            nameEn = "Crater Lake Dawn · Radiant Ignition",
            category = ProgramCategory.ENERGY,
            description = "Kraftvolle, geerdete Aktivierung ohne Nervosität: Majestät-Feuer (396 Hz) hebt isochron den Antrieb von ruhigen 10,0 über 15,5 bis auf wache 20,0 Hz.",
            descriptionEn = "Potent, grounded activation without jitter: Majesty Fire (396 Hz) builds steady isochronic drive from calm 10.0 through 15.5 up to bright 20.0 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v23_vk_1", "Wärme aufbauen (10 Hz)", 5, 10.0f, 13.5f, 198f, 0.48f),
                stage("v23_vk_2", "Aufsteigender Dampf", 8, 13.5f, 17.5f, 396f, 0.44f),
                stage("v23_vk_3", "Klare Spitze (20 Hz)", 7, 17.5f, 20.0f, 396f, 0.42f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 10
        ),
        BrainwavePreset(
            id = "v23_uq_salzwueste_spiegelung",
            name = "Salzwüste nach Regen · Himmel & Erde eins",
            nameEn = "Rain-Flooded Salt Flat · Mirror Horizon",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Wenn oben und unten im spiegelglatten Horizont verschmelzen: Galaxis-Schleier (852 Hz) löst Bildschirm-Enge von 12,0 über 7,83 in grenzenlose 9,0 Hz Weite.",
            descriptionEn = "Where sky and earth merge into a single mirror horizon: Galactic Veil (852 Hz) dissolves screen tunnel vision from 12.0 through 7.83 into boundless 9.0 Hz openness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_sw_1", "Horizont öffnet sich", 6, 12.0f, 9.2f, 213f, 0.52f),
                stage("v23_sw_2", "Spiegelung (7,83 Hz)", 13, 9.2f, 7.83f, 213f, 0.54f),
                stage("v23_sw_3", "Leichte Klarheit (9,0 Hz)", 5, 7.83f, 9.0f, 426f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 49
        ),
        BrainwavePreset(
            id = "v23_uq_monsun_veranda_nachmittag",
            name = "Monsun-Veranda · Kühler Atem-Reset",
            nameEn = "Monsoon Veranda · Cooling Breath Reset",
            category = ProgramCategory.HEALTH,
            description = "Entlastet überhitzte Gedanken und angespannte Schultern: Äther-Regen (741 Hz) senkt den Takt weich von 10,8 über 7,2 auf tief beruhigende 6,0 Hz.",
            descriptionEn = "Cools overheated thinking and releases tight shoulders: Aether Rain (741 Hz) softens tempo smoothly from 10.8 through 7.2 down to deeply soothing 6.0 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_mv_1", "Erster Windzug (10,8 Hz)", 5, 10.8f, 8.8f, 185.25f, 0.52f),
                stage("v23_mv_2", "Warmer Regen (7,2 Hz)", 12, 8.8f, 7.2f, 185.25f, 0.54f),
                stage("v23_mv_3", "Tiefe Abkühlung (6,0 Hz)", 8, 7.2f, 6.0f, 185.25f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v23_uq_korallen_nachtleuchten",
            name = "Nachtleuchten im Korallenriff · Schlafstrom",
            nameEn = "Bioluminescent Reef · Deep Night Drift",
            category = ProgramCategory.SLEEP,
            description = "Still treiben unter sanft schimmerndem Tiefseewasser: Atlantis-Tiefsee (174 Hz) führt über 4 lange Stufen sanft von 7,5 bis in erholsame 1,2 Hz Delta-Ruhe.",
            descriptionEn = "Floating quietly beneath softly glowing ocean water: Atlantis Abyss (174 Hz) eases down across 4 unhurried stages from 7.5 into restorative 1.2 Hz delta.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_kn_1", "Abtauchen im Blau", 7, 7.5f, 4.8f, 174f, 0.54f),
                stage("v23_kn_2", "Blaues Schimmern (3,0 Hz)", 12, 4.8f, 3.0f, 87f, 0.56f),
                stage("v23_kn_3", "Tiefsee-Schlaf (1,6 Hz)", 18, 3.0f, 1.6f, 87f, 0.58f),
                stage("v23_kn_4", "Ruhige Strömung (1,2 Hz)", 13, 1.6f, 1.2f, 87f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 42
        ),
        BrainwavePreset(
            id = "v23_uq_hochalpen_sternenwiese",
            name = "Hochalpen-Sternenwiese · Klarer Schlaf",
            nameEn = "Alpine Starlight Meadow · Crisp Sleep",
            category = ProgramCategory.SLEEP,
            description = "Unter offenem Berg-Firmament zur Ruhe kommen: Quasar-Tiefenlicht (285 Hz) dimmt das Nervensystem von 6,8 über 3,0 bis auf ruhige 1,0 Hz Nacht-Tiefe.",
            descriptionEn = "Settling beneath an open alpine night sky: Quasar Deep Light (285 Hz) dims the nervous system gently from 6.8 through 3.0 down to calm 1.0 Hz deep sleep.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_hs_1", "Kühle Stille (6,8 Hz)", 8, 6.8f, 4.2f, 142.5f, 0.54f),
                stage("v23_hs_2", "Sterne zählen (3,0 Hz)", 15, 4.2f, 3.0f, 142.5f, 0.56f),
                stage("v23_hs_3", "Tiefe Bergnacht (1,0 Hz)", 22, 3.0f, 1.0f, 71.25f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v23_uq_eukalyptus_nebel_morgen",
            name = "Eukalyptus-Nebel · Tief durchatmen",
            nameEn = "Eucalyptus Mist · Clear Morning Breath",
            category = ProgramCategory.HEALTH,
            description = "Öffnet den Brustkorb und klärt benebelte Sinne nach dem Aufstehen: Mooswald-Dämmerung (256 Hz) hebt ruhig von 8,5 über 10,2 in frische 12,0 Hz Vitalität.",
            descriptionEn = "Opens the chest and clears foggy senses on waking: Moss Forest Dawn (256 Hz) rises gently from 8.5 through 10.2 into fresh 12.0 Hz vitality.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_en_1", "Nebel einatmen (8,5 Hz)", 5, 8.5f, 9.6f, 128f, 0.52f),
                stage("v23_en_2", "Brustraum weiten (10,2 Hz)", 9, 9.6f, 10.2f, 256f, 0.50f),
                stage("v23_en_3", "Wache Frische (12,0 Hz)", 6, 10.2f, 12.0f, 256f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 44
        ),

        // =========================================================================
        // D. ERFINDER-GEIST, WISSENSCHAFT & RADIKALE SYNTHESE — 7 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v23_uq_gedankenexperiment_lichtstrahl",
            name = "Auf einem Lichtstrahl reiten · Gedankenexperiment",
            nameEn = "Riding a Light Beam · Thought Experiment",
            category = ProgramCategory.COGNITION,
            description = "Für radikale Perspektivwechsel in Physik, Strategie und Philosophie: Omniscience-Halo (741 Hz) vereint 6,0 Hz Bildraum mit hellem 40-Hz-Gamma-Durchbruch.",
            descriptionEn = "Built for bold mental leaps in physics, strategy and philosophy: Omniscience Halo (741 Hz) unites 6.0 Hz imagery with a bright 40 Hz gamma breakthrough.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v23_gl_1", "Annahme loslassen (11 Hz)", 5, 13.0f, 10.2f, 370.5f, 0.48f),
                stage("v23_gl_2", "Relativer Raum (6,0 Hz)", 9, 10.2f, 6.0f, 185.25f, 0.54f),
                stage("v23_gl_3", "Licht-Synthese (40 Hz)", 7, 6.0f, 15.0f, 741f, 0.42f, gamma = true),
                stage("v23_gl_4", "Formel klären (12,5 Hz)", 5, 15.0f, 12.5f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v23_uq_null_fehler_chirurgie_fokus",
            name = "Ruhige Hand · Mikro-Präzision (SMR)",
            nameEn = "Steady Hand · Micro-Precision (SMR)",
            category = ProgramCategory.FOCUS,
            description = "Für feinste Handarbeit, Uhrmacherei, Chirurgie oder hochpräzises Editieren: Diamant-Logos (741 Hz) verankert isochron einen ruhigen 13,5–15,0 Hz SMR-Korridor.",
            descriptionEn = "For delicate craftsmanship, micro-surgery or razor-precise editing: Diamond Logos (741 Hz) locks into a serene isochronic 13.5–15.0 Hz SMR corridor.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v23_nf_1", "Atmung glätten (12 Hz)", 5, 12.0f, 13.5f, 370.5f, 0.48f),
                stage("v23_nf_2", "Ruhige Hand (14,5 Hz)", 18, 13.5f, 15.0f, 370.5f, 0.44f),
                stage("v23_nf_3", "Lösen & prüfen (11,5 Hz)", 5, 15.0f, 11.5f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v23_uq_kartografie_unbekanntes",
            name = "Kartografie der weißen Flecken",
            nameEn = "Cartography of Uncharted Ideas",
            category = ProgramCategory.CREATIVITY,
            description = "Erkundet mutig neue Pfade jenseits von Vorlagen: Sternennebel Lydian (432 Hz) führt weich durch 10,8, 6,4 und 12,2 Hz für originelle Konzeptentwürfe.",
            descriptionEn = "Explores uncharted territory beyond templates: Nebula Lydian (432 Hz) navigates gracefully across 10.8, 6.4 and 12.2 Hz for bold original concepts.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_ku_1", "Alte Karten schließen", 5, 12.0f, 10.8f, 216f, 0.50f),
                stage("v23_ku_2", "Unbekannte Küsten (6,4 Hz)", 10, 10.8f, 6.4f, 216f, 0.54f),
                stage("v23_ku_3", "Neue Linien zeichnen (12,2 Hz)", 8, 6.4f, 12.2f, 216f, 0.48f),
                stage("v23_ku_4", "Kompass eichen (9,8 Hz)", 5, 12.2f, 9.8f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v23_uq_sokratischer_feuerstein",
            name = "Sokratisches Fragen · Schichten abtragen",
            nameEn = "Socratic Inquiry · Peeling Assumptions",
            category = ProgramCategory.COGNITION,
            description = "Trägt unbewusste Vorurteile Schicht für Schicht ab: Astral-Schachbrett (432 Hz) schärft monaural den ruhigen Blick von 14,5 über 9,5 zurück auf 12,8 Hz Klarheit.",
            descriptionEn = "Peels away unspoken assumptions layer by layer: Astral Chessboard (432 Hz) sharpens calm monaural scrutiny from 14.5 through 9.5 back to 12.8 Hz clarity.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v23_sf_1", "Erste Prüfung (14,5 Hz)", 6, 14.5f, 12.0f, 216f, 0.46f),
                stage("v23_sf_2", "Kernfrage halten (9,5 Hz)", 11, 12.0f, 9.5f, 216f, 0.50f),
                stage("v23_sf_3", "Klare Antwort (12,8 Hz)", 6, 9.5f, 12.8f, 216f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v23_uq_musiktheorie_oberton_kaskade",
            name = "Oberton-Kaskade · Gehörbildung & Klang",
            nameEn = "Overtone Cascade · Deep Ear Training",
            category = ProgramCategory.LEARNING,
            description = "Feines Zuhören für Musiker, Produzenten und Komponisten: Genesis-Harfe (639 Hz) öffnet über 4 aufsteigende Oberton-Träger die Wahrnehmung bei 8,0–10,6 Hz.",
            descriptionEn = "Refined listening for musicians, producers and composers: Genesis Harp (639 Hz) ascends across 4 harmonic carriers inside the attentive 8.0–10.6 Hz window.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_mo_1", "Grundton (159,75 Hz)", 5, 10.6f, 9.2f, 159.75f, 0.50f),
                stage("v23_mo_2", "Oktave (319,5 Hz)", 7, 9.2f, 8.0f, 319.5f, 0.52f),
                stage("v23_mo_3", "Quinte (479,25 Hz)", 7, 8.0f, 9.4f, 479.25f, 0.50f),
                stage("v23_mo_4", "Glanz (639 Hz)", 6, 9.4f, 10.6f, 639f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v23_uq_quanten_nebel_intuition",
            name = "Superposition · Alle Wege offenhalten",
            nameEn = "Superposition · Holding Every Path Open",
            category = ProgramCategory.FRONTIER,
            description = "Lässt mehrere Lösungen gleichzeitig schweben, ohne vorschnell zu entscheiden: Nachtnebel-Add9 (396 Hz) taucht auf 5,5 Hz und zündet einen feinen 40-Hz-Kollaps-Impuls.",
            descriptionEn = "Lets multiple solutions hover simultaneously without premature collapse: Night Nebula Add9 (396 Hz) rests at 5.5 Hz before a delicate 40 Hz clarity pulse.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v23_qn_1", "Entscheidungsdruck lösen", 5, 11.5f, 8.2f, 198f, 0.52f),
                stage("v23_qn_2", "Offene Welle (5,5 Hz)", 11, 8.2f, 5.5f, 198f, 0.54f),
                stage("v23_qn_3", "Klarheits-Impuls (40 Hz)", 6, 5.5f, 11.0f, 396f, 0.44f, gamma = true),
                stage("v23_qn_4", "Weite Wahl (9,8 Hz)", 5, 11.0f, 9.8f, 198f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 6
        ),
        BrainwavePreset(
            id = "v23_uq_nachtschicht_kinetik",
            name = "Ausdauer-Kinetik · Ruhige Spätschicht",
            nameEn = "Endurance Kinetics · Calm Late Shift",
            category = ProgramCategory.ENERGY,
            description = "Verlässliche Wachheit ohne Nervosität an langen Abenden: Szepter-Macht (396 Hz) hält isochron einen stabilen 14,0–17,5 Hz Arbeitspuls mit ruhigem Abschluss.",
            descriptionEn = "Dependable calm alertness during long evening sessions: Scepter Power (396 Hz) maintains a steady isochronic 14.0–17.5 Hz working pulse with an easy finish.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v23_nk_1", "Spät-Anlauf (14 Hz)", 5, 12.0f, 14.0f, 198f, 0.48f),
                stage("v23_nk_2", "Konstanter Antrieb (17,5 Hz)", 16, 14.0f, 17.5f, 396f, 0.44f),
                stage("v23_nk_3", "Sanft landen (11 Hz)", 5, 17.5f, 11.0f, 198f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 17
        ),

        // =========================================================================
        // E. SEELISCHE ALCHEMIE, TIEFE & HERZENS-HANDWERK — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v23_uq_mut_der_stille_grenze",
            name = "Freundliche Grenze · Ruhiges Nein",
            nameEn = "Kind Boundary · Steady No",
            category = ProgramCategory.THERAPIE,
            description = "Stärkt innere Klarheit beim Abgrenzen ohne Schuldgefühl: Venus-Diplomatie (639 Hz) balanciert bilateral zwischen 10,2, 7,83 und warmen 9,6 Hz.",
            descriptionEn = "Supports calm boundary-setting without guilt: Venus Diplomacy (639 Hz) balances bilaterally across 10.2, 7.83 and warm, steady 9.6 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v23_mg_1", "Körper spüren (10,2 Hz)", 5, 11.5f, 10.2f, 159.75f, 0.50f),
                stage("v23_mg_2", "Herzruhe (7,83 Hz)", 9, 10.2f, 7.83f, 159.75f, 0.52f),
                stage("v23_mg_3", "Klare Grenze (8,8 Hz)", 8, 7.83f, 8.8f, 319.5f, 0.50f),
                stage("v23_mg_4", "Warmer Stand (9,6 Hz)", 5, 8.8f, 9.6f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v23_uq_alchemie_schmerz_in_weisheit",
            name = "Blei in Licht · Stille Wandlung",
            nameEn = "Lead Into Light · Quiet Transmutation",
            category = ProgramCategory.ALCHEMIE,
            description = "Begleitet schwere Momente behutsam in weite Einsicht: Hermetische Leere (963 Hz) hält erst ruhige 4,5 Hz Tiefe und öffnet dann mit einem milden 40-Hz-Zeugenimpuls.",
            descriptionEn = "Holds heavy moments gently until quiet insight dawns: Hermetic Void (963 Hz) settles into calm 4.5 Hz stillness before opening a gentle 40 Hz witness pulse.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v23_as_1", "Raum halten (9,2 Hz)", 6, 10.0f, 7.2f, 240.75f, 0.52f),
                stage("v23_as_2", "Schwere da sein lassen", 11, 7.2f, 4.5f, 120.375f, 0.56f),
                stage("v23_as_3", "Zeugenlicht (40 Hz)", 6, 4.5f, 7.5f, 481.5f, 0.46f, gamma = true),
                stage("v23_as_4", "Stille Klarheit (8,6 Hz)", 6, 7.5f, 8.6f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 32
        ),
        BrainwavePreset(
            id = "v23_uq_kinderlachen_sommerwiese",
            name = "Sommerwiese · Unbeschwerte Spielfreude",
            nameEn = "Summer Meadow · Unforced Playfulness",
            category = ProgramCategory.MOOD,
            description = "Holt leichte Neugier und warmes Lachen zurück: Schöpfer-Licht (528 Hz) hebt den Puls sanft von 9,8 über strahlende 12,2 in entspannte 10,8 Hz.",
            descriptionEn = "Invites back effortless curiosity and a warm smile: Creator Light (528 Hz) lifts rhythm gently from 9.8 through radiant 12.2 to relaxed 10.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_ks_1", "Sonne im Gesicht", 5, 9.8f, 11.2f, 264f, 0.50f),
                stage("v23_ks_2", "Leichtigkeit (12,2 Hz)", 10, 11.2f, 12.2f, 528f, 0.48f),
                stage("v23_ks_3", "Zufriedene Wärme", 5, 12.2f, 10.8f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 20
        ),
        BrainwavePreset(
            id = "v23_uq_vergebung_warmer_regen",
            name = "Alten Groll lösen · Warme Vergebung",
            nameEn = "Releasing Old Grudge · Warm Forgiveness",
            category = ProgramCategory.THERAPIE,
            description = "Erleichtert die Brust von altem Festhalten: Zell-Nektar (285 Hz) umhüllt dich mit weichen Chor-Formanten von 9,6 über 6,0 und 5,0 Hz in friedliche 8,0 Hz.",
            descriptionEn = "Unburdens the chest from holding onto old knots: Cellular Nectar (285 Hz) cradles you in soft choir formants from 9.6 through 6.0 and 5.0 Hz to peaceful 8.0 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_vr_1", "Enge bemerken (9,6 Hz)", 5, 10.5f, 9.6f, 142.5f, 0.52f),
                stage("v23_vr_2", "Weich werden (6,0 Hz)", 9, 9.6f, 6.0f, 142.5f, 0.54f),
                stage("v23_vr_3", "Frieden wählen (5,0 Hz)", 9, 6.0f, 5.0f, 71.25f, 0.56f),
                stage("v23_vr_4", "Leichter atmen (8,0 Hz)", 6, 5.0f, 8.0f, 142.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 25
        ),
        BrainwavePreset(
            id = "v23_uq_wurzel_kupfer_erdung",
            name = "Kupfer-Wurzel · Feste Schwerkraft",
            nameEn = "Copper Root · Heavy Earth Grounding",
            category = ProgramCategory.CHAKRA,
            description = "Holt dich aus dem Kopf direkt in Füße, Beine und Becken zurück: Urkraft-Vital (174 Hz) senkt den Schwerpunkt satt von 8,5 über 5,8 in tragende 7,83 Hz.",
            descriptionEn = "Brings attention out of the head down into feet, legs and hips: Primal Vitality (174 Hz) anchors rich weight from 8.5 through 5.8 into steady 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_wk_1", "Sohlen spüren (8,5 Hz)", 5, 10.0f, 8.5f, 174f, 0.52f),
                stage("v23_wk_2", "Tiefe Erdung (5,8 Hz)", 12, 8.5f, 5.8f, 87f, 0.54f),
                stage("v23_wk_3", "Sicher stehen (7,83 Hz)", 6, 5.8f, 7.83f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 26
        ),
        BrainwavePreset(
            id = "v23_uq_stirn_indigo_hellsehklar",
            name = "Indigo-Stirnraum · Stille Schau",
            nameEn = "Indigo Brow Space · Clear Inner Sight",
            category = ProgramCategory.CHAKRA,
            description = "Kühle, ruhige Klarheit zwischen den Augenbrauen: Ewige Achse (136,1 Hz) führt von 9,6 über 6,4 und 4,8 Hz in unaufgeregte 8,2 Hz Intuition.",
            descriptionEn = "Cool, unhurried clarity behind the brow center: Eternal Axis (136.1 Hz) guides from 9.6 through 6.4 and 4.8 Hz into poised 8.2 Hz intuition.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_si_1", "Stirn entspannen (9,6 Hz)", 5, 10.8f, 9.6f, 136.1f, 0.52f),
                stage("v23_si_2", "Indigo-Ruhe (6,4 Hz)", 8, 9.6f, 6.4f, 136.1f, 0.54f),
                stage("v23_si_3", "Tiefe Schau (4,8 Hz)", 9, 6.4f, 4.8f, 68.05f, 0.56f),
                stage("v23_si_4", "Klarer Blick (8,2 Hz)", 5, 4.8f, 8.2f, 136.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 36
        ),

        // =========================================================================
        // F. KOSMISCHE SOUVERÄNITÄT, STILLE & SELTENE SPITZENZUSTÄNDE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v23_uq_kathedrale_goldener_regen",
            name = "Goldener Chor · Lichtregen im Dom",
            nameEn = "Golden Choir · Light Rain in the Nave",
            category = ProgramCategory.GOETTLICH,
            description = "Erhabener Trost und leuchtende Weite: Goldener Chor (528 Hz) lässt A-O-U-Formanten sanft von 9,4 über 6,2 bis in stille 4,5 Hz Ehrfurcht sinken.",
            descriptionEn = "Sublime solace and luminous openness: Golden Choir (528 Hz) lets A-O-U formants drift gently from 9.4 through 6.2 down into hushed 4.5 Hz awe.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_kg_1", "Kuppel-Echo (9,4 Hz)", 6, 10.2f, 8.0f, 264f, 0.52f),
                stage("v23_kg_2", "Goldener Gesang (6,2 Hz)", 9, 8.0f, 6.2f, 264f, 0.54f),
                stage("v23_kg_3", "Tiefe Andacht (4,5 Hz)", 10, 6.2f, 4.5f, 132f, 0.56f),
                stage("v23_kg_4", "Sanfter Glanz (8,0 Hz)", 6, 4.5f, 8.0f, 264f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v23_uq_ewiger_morgen_aurora",
            name = "Aurora-Erwachen · Polarlicht-Glanz",
            nameEn = "Aurora Awakening · Polar Dawn Sparkle",
            category = ProgramCategory.GOETTLICH,
            description = "Majestätischer Aufstieg aus stiller Nacht in funkelndes Licht: Aurora Borealis (528 Hz) hebt von 6,5 über 9,2 mit feinem 40-Hz-Polarlicht-Funken auf klare 12,0 Hz.",
            descriptionEn = "Majestic ascent from silent night into shimmering light: Aurora Borealis (528 Hz) rises from 6.5 through 9.2 with a delicate 40 Hz sparkle into clear 12.0 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v23_em_1", "Stille Polarnacht (6,5 Hz)", 6, 6.5f, 8.0f, 264f, 0.52f),
                stage("v23_em_2", "Erstes Grün (9,2 Hz)", 8, 8.0f, 9.2f, 264f, 0.50f),
                stage("v23_em_3", "Lichtvorhang (40 Hz)", 7, 9.2f, 11.5f, 528f, 0.44f, gamma = true),
                stage("v23_em_4", "Klare Dämmerung (12 Hz)", 5, 11.5f, 12.0f, 264f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v23_uq_schwarzer_diamant_ruhe",
            name = "Schwarzer Diamant · Unerschütterter Kern",
            nameEn = "Black Diamond · Immovable Core",
            category = ProgramCategory.SOVEREIGN,
            description = "Tiefe, kühle Festigkeit unter höchstem Druck: Diamant-Bastion (174 Hz) über Braunrauschen stabilisiert ruhige 10,5–8,8–10,8 Hz Führungsruhe.",
            descriptionEn = "Deep, cool solidity under peak pressure: Diamond Bastion (174 Hz) over brown noise stabilizes calm 10.5–8.8–10.8 Hz command composure.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_sd_1", "Lärm draußen lassen", 5, 12.5f, 10.5f, 174f, 0.50f),
                stage("v23_sd_2", "Fels im Sturm (8,8 Hz)", 13, 10.5f, 8.8f, 87f, 0.54f),
                stage("v23_sd_3", "Entschiedene Ruhe", 6, 8.8f, 10.8f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v23_uq_orion_nebel_zeitreise",
            name = "Orion-Chor · Drift durch Lichtjahre",
            nameEn = "Orion Choir · Drifting Across Light-Years",
            category = ProgramCategory.ALCHEMIE,
            description = "Verliert das kleine Tagesgefühl zugunsten weiter Gelassenheit: Kosmischer Chor (528 Hz) gleitet unendlich sanft von 9,0 über 5,2 und 3,4 Hz zurück auf 7,83 Hz.",
            descriptionEn = "Trades narrow daily urgency for vast perspective: Cosmic Choir (528 Hz) drifts infinitely softly from 9.0 through 5.2 and 3.4 Hz back to 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_on_1", "Atmosphäre verlassen", 6, 9.0f, 6.8f, 264f, 0.52f),
                stage("v23_on_2", "Sternenstaub (5,2 Hz)", 10, 6.8f, 5.2f, 132f, 0.54f),
                stage("v23_on_3", "Tiefraum (3,4 Hz)", 10, 5.2f, 3.4f, 132f, 0.56f),
                stage("v23_on_4", "Erde wiedersehen (7,83 Hz)", 6, 3.4f, 7.83f, 264f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v23_uq_tiefenarchiv_stiller_rat",
            name = "Stiller Rat · Innere Klarheit vor großen Wahlen",
            nameEn = "Quiet Counsel · Clarity Before Major Choices",
            category = ProgramCategory.DEPTH,
            description = "Wenn Listen und Tabellen nicht mehr weiterhelfen: Materie-Verdichtung (417 Hz) schafft körperliche Ruhe bei 9,4–6,8–9,2 Hz für stimmige Entscheidungen.",
            descriptionEn = "When spreadsheets reach their limit: Matter Condensation (417 Hz) fosters grounded bodily calm at 9.4–6.8–9.2 Hz for aligned life choices.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_ta_1", "Debatte pausieren (9,4 Hz)", 5, 11.2f, 9.4f, 208.5f, 0.52f),
                stage("v23_ta_2", "Körpergefühl befragen (6,8 Hz)", 12, 9.4f, 6.8f, 104.25f, 0.54f),
                stage("v23_ta_3", "Ruhiges Ja finden (9,2 Hz)", 6, 6.8f, 9.2f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 21
        ),
        BrainwavePreset(
            id = "v23_uq_unendliche_galaxie_stille",
            name = "Offenes Firmament · Stille ohne Rand",
            nameEn = "Open Firmament · Boundless Stillness",
            category = ProgramCategory.MEDITATION,
            description = "Der große stille Abschlussraum: Göttliche Berufung (963 Hz) löst Gedanken langsam von 9,0 über 5,5 und 2,8 Hz bis in kristallklare 0,9 Hz Weite.",
            descriptionEn = "The great quiet sanctuary: Divine Calling (963 Hz) gently dissolves thought from 9.0 through 5.5 and 2.8 Hz into crystal-clear 0.9 Hz boundlessness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v23_ug_1", "Himmel weiten (9,0 Hz)", 6, 9.0f, 6.8f, 240.75f, 0.52f),
                stage("v23_ug_2", "Gedankenlos (5,5 Hz)", 9, 6.8f, 5.5f, 120.375f, 0.54f),
                stage("v23_ug_3", "Randlose Tiefe (0,9 Hz)", 11, 5.5f, 0.9f, 60.18f, 0.58f),
                stage("v23_ug_4", "Dankbare Rückkehr (7,83 Hz)", 6, 0.9f, 7.83f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 19
        )
    )
}
