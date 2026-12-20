package com.example.model

/**
 * Vol. 22 — Ungehörte Welten, Traum-Logik, Zeit-Instrumente & Seltene Bewusstseins-Räume (36 Programme):
 *   A. Akustische Wunderkammern & Unmögliche Orte (6 — DEPTH 1, DIGITAL_DETOX 1, EQUILIBRIUM 1, HEALTH 1, GOETTLICH 1, ENERGY 1)
 *   B. Zeit-Instrumente, Zahlencodes & Harmonische Paradoxe (6 — COGNITION 1, GOETTLICH 1, FRONTIER 2, FLOW 1, MEDITATION 1)
 *   C. Traum-Logik, Hypnagogie & Nacht-Kosmologie (6 — CREATIVITY 1, SLEEP 2, ALCHEMIE 2, DEPTH 1)
 *   D. Kunst, Sprache & Ungewöhnliche Denk-Modi (6 — FOCUS 1, CREATIVITY 2, LEARNING 2, COGNITION 1)
 *   E. Seelen-Handwerk, Stille & Innere Wandlung (6 — THERAPIE 2, MOOD 2, CHAKRA 1, ALCHEMIE 1)
 *   F. Kosmische Architektur, Souveränität & Stiller Geist (6 — CHAKRA 1, DIGITAL_DETOX 1, GOETTLICH 1, SOVEREIGN 1, ENERGY 1, FRONTIER 1)
 *
 * Meilenstein: 636 + 36 = 672 eingebaute Mehrphasen-Programme,
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_unique_v22.rs`.
 */
object UniqueArchitecturesPresetsV22 {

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
        // A. AKUSTISCHE WUNDERKAMMERN & UNMÖGLICHE ORTE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v22_uq_sanduhr_wuestentempel",
            name = "Sanduhr im Wüstentempel",
            nameEn = "Hourglass in the Desert Temple",
            category = ProgramCategory.DEPTH,
            description = "Ein klangliches Zeitgefäß: über den Astral-Tempel (852 Hz) rieseln Gedanken von 12 über 7,83 und 4,5 bis in stille 0,8 Hz hinab, bevor eine ruhige Rückkehr den Raum wieder öffnet.",
            descriptionEn = "A sonic vessel of time: through Astral Temple (852 Hz), thoughts sift down from 12 through 7.83 and 4.5 to quiet 0.8 Hz before a calm return reopens the room.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_sw_1", "Erstes Rieseln (7,83 Hz)", 6, 12.0f, 7.83f, 213f, 0.52f),
                stage("v22_sw_2", "Halbe Tiefe (4,5 Hz)", 9, 7.83f, 4.5f, 213f, 0.54f),
                stage("v22_sw_3", "Stiller Grund (0,8 Hz)", 10, 4.5f, 0.8f, 106.5f, 0.56f),
                stage("v22_sw_4", "Sanduhr wenden (7,83 Hz)", 5, 0.8f, 7.83f, 213f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 35
        ),
        BrainwavePreset(
            id = "v22_uq_unterirdischer_marmorsee",
            name = "Unterirdischer Marmorsee",
            nameEn = "Subterranean Marble Lake",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Vollständige Abschirmung von Bildschirmen und Reizflut: Kristall-Grotte (639 Hz) glättet die Wahrnehmung auf einen spiegelstillen 7,4 Hz Alpha-Theta-See.",
            descriptionEn = "Complete shelter from screens and noise: Crystal Grotto (639 Hz) smooths perception into a mirror-still 7.4 Hz alpha-theta lake.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_um_1", "Stufen hinab ins Kühle", 6, 13.0f, 9.2f, 319.5f, 0.52f),
                stage("v22_um_2", "Spiegelstille (7,4 Hz)", 14, 9.2f, 7.4f, 159.75f, 0.54f),
                stage("v22_um_3", "Klare Rückkehr (9,5 Hz)", 5, 7.4f, 9.5f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 45
        ),
        BrainwavePreset(
            id = "v22_uq_leuchtturm_sturmflut",
            name = "Leuchtturm in der Sturmflut",
            nameEn = "Lighthouse in the Storm Tide",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Unerschütterlicher innerer Ruhepunkt inmitten bewegter Wellen: Atlantis-Tiefsee (174 Hz) führt bilateral zwischen ruhigem Horizont (10 Hz) und tiefer Zentrierung (7,83 Hz).",
            descriptionEn = "An unshakable inner anchor amid shifting tides: Atlantis Abyss (174 Hz) weaves bilaterally between a calm horizon (10 Hz) and grounded stillness (7.83 Hz).",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v22_ls_1", "Turm betreten", 5, 13.5f, 10.0f, 174f, 0.50f),
                stage("v22_ls_2", "Rotierendes Licht (7,83 Hz)", 10, 10.0f, 7.83f, 87f, 0.52f),
                stage("v22_ls_3", "Sturm beobachten (8,8 Hz)", 8, 7.83f, 8.8f, 174f, 0.52f),
                stage("v22_ls_4", "Fester Stand (10,2 Hz)", 5, 8.8f, 10.2f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 42
        ),
        BrainwavePreset(
            id = "v22_uq_bamboo_regenpavillon",
            name = "Bambus-Regenpavillon",
            nameEn = "Bamboo Rain Pavilion",
            category = ProgramCategory.HEALTH,
            description = "Regenerative Ruhe für Vagusnerv und Atmung: Lotus-Teich (417 Hz) lässt den Puls weich von 10,5 auf 6,2 Hz sinken und stabilisiert die Erholung.",
            descriptionEn = "Restorative calm for breath and vagal tone: Moonlit Lotus Pond (417 Hz) softens pace from 10.5 to 6.2 Hz and stabilizes deep recovery.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_br_1", "Tropfen auf Bambus", 6, 10.5f, 8.0f, 208.5f, 0.52f),
                stage("v22_br_2", "Weicher Atem (6,2 Hz)", 14, 8.0f, 6.2f, 104.25f, 0.54f),
                stage("v22_br_3", "Frische Ausgeglichenheit", 5, 6.2f, 8.5f, 208.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v22_uq_bernstein_sternenhalle",
            name = "Bernstein-Sternenhalle",
            nameEn = "Amber Starlight Vault",
            category = ProgramCategory.GOETTLICH,
            description = "Ein warmer, lydischer Klangraum aus goldenem Licht: Sternennebel Lydian (432 Hz) öffnet eine erhabene 4-Phasen-Spannungsweite von 10 über 6,0 und 4,2 Hz mit feiner 40-Hz-Krönung.",
            descriptionEn = "A warm Lydian acoustic vault bathed in golden light: Nebula Lydian (432 Hz) unfolds across 10, 6.0 and 4.2 Hz with a delicate 40 Hz crown shimmer.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v22_bs_1", "Bernstein-Tor (10 Hz)", 6, 10.0f, 7.83f, 216f, 0.50f),
                stage("v22_bs_2", "Lydische Kuppel (6,0 Hz)", 10, 7.83f, 6.0f, 216f, 0.54f),
                stage("v22_bs_3", "Sternenglanz (40 Hz)", 7, 4.2f, 4.2f, 432f, 0.44f, gamma = true),
                stage("v22_bs_4", "Nachhall der Stille", 6, 4.2f, 8.6f, 216f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v22_uq_lavahoehle_erdschlag",
            name = "Erdwärme-Höhle · Tiefer Antrieb",
            nameEn = "Geothermal Cavern · Earth Pulse",
            category = ProgramCategory.ENERGY,
            description = "Ruhige, kraftvolle Energie aus der Tiefe ohne Hektik: Vulkan-Herz (174 Hz) steigert den isochronen Takt organisch von 9 auf 18,5 Hz Tatkraft.",
            descriptionEn = "Calm, potent energy rising from deep earth without jitter: Volcanic Hearth (174 Hz) builds an organic isochronic drive from 9 to 18.5 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v22_lh_1", "Glut wecken", 5, 9.0f, 12.5f, 174f, 0.48f),
                stage("v22_lh_2", "Rhythmischer Schub", 12, 12.5f, 18.5f, 261f, 0.44f),
                stage("v22_lh_3", "Warme Präsenz", 5, 18.5f, 14.0f, 174f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 50
        ),

        // =========================================================================
        // B. ZEIT-INSTRUMENTE, ZAHLENCODES & HARMONISCHE PARADOXE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v22_uq_primzahl_takt_11_7_5_3",
            name = "Primzahl-Stufenleiter (17 → 13 → 7 → 11 Hz)",
            nameEn = "Prime Number Ladder (17 → 13 → 7 → 11 Hz)",
            category = ProgramCategory.COGNITION,
            description = "Ungewöhnliche, nicht-lineare Taktfolge aus Primzahlen: Diamant-Logos (741 Hz) schärft Mustererkennung von 17 über 13 in intuitive 7 Hz Tiefe und ankert klar bei 11 Hz.",
            descriptionEn = "An uncommon non-linear sequence of prime frequencies: Diamond Logos (741 Hz) sharpens pattern recognition from 17 through 13 into intuitive 7 Hz, anchoring cleanly at 11 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v22_pz_1", "Schärfe (17 Hz)", 6, 17.0f, 17.0f, 370.5f, 0.44f),
                stage("v22_pz_2", "Verbindung (13 Hz)", 7, 17.0f, 13.0f, 370.5f, 0.46f),
                stage("v22_pz_3", "Tiefe Einsicht (7 Hz)", 8, 13.0f, 7.0f, 185.25f, 0.52f),
                stage("v22_pz_4", "Klare Synthese (11 Hz)", 6, 7.0f, 11.0f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v22_uq_goldene_kadenz_phi",
            name = "Goldene Kadenz · Phi-Abstieg",
            nameEn = "Golden Cadence · Phi Descent",
            category = ProgramCategory.GOETTLICH,
            description = "Jede Stufe folgt exakt dem Goldenen Schnitt (16,18 → 10,0 → 6,18 → 3,82 Hz): Phi-Synchronizität (414,2 Hz) formt eine natürlich harmonische Abwärts-Spirale.",
            descriptionEn = "Every stage honors the golden ratio (16.18 → 10.0 → 6.18 → 3.82 Hz): Phi Synchronicity (414.2 Hz) shapes an effortlessly harmonic downward spiral.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_gk_1", "Phi-Auftakt (16,18 Hz)", 5, 16.18f, 10.0f, 414.2f, 0.48f),
                stage("v22_gk_2", "Goldene Mitte (10,0 Hz)", 7, 10.0f, 6.18f, 256f, 0.50f),
                stage("v22_gk_3", "Phi-Theta (6,18 Hz)", 9, 6.18f, 3.82f, 207.1f, 0.54f),
                stage("v22_gk_4", "Sanfte Öffnung (7,83 Hz)", 6, 3.82f, 7.83f, 256f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v22_uq_zeitreise_gegenstrom",
            name = "Gegenstrom-Aufstieg · Shepard-Bogen",
            nameEn = "Counter-Current Ascent · Shepard Arc",
            category = ProgramCategory.FRONTIER,
            description = "Ein seltenes Experiment: statt abzusteigen, hebt Hyperraum-Drift (417 Hz) das Bewusstsein aus 4,0 Hz Theta über 9,0 und 16,0 Hz bis in funkelnde 40 Hz Gamma-Wachheit.",
            descriptionEn = "A rare inverted arc: instead of descending, Hyperspace Drift (417 Hz) lifts awareness from 4.0 Hz theta through 9.0 and 16.0 Hz into luminous 40 Hz gamma clarity.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v22_zg_1", "Start in der Tiefe (4 Hz)", 6, 4.0f, 6.5f, 104.25f, 0.54f),
                stage("v22_zg_2", "Auftrieb (9 Hz)", 7, 6.5f, 11.0f, 208.5f, 0.50f),
                stage("v22_zg_3", "Beschleunigung (40 Hz)", 8, 16.0f, 40.0f, 417f, 0.42f, gamma = true),
                stage("v22_zg_4", "Klares Schweben (14 Hz)", 5, 40.0f, 14.0f, 208.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 7
        ),
        BrainwavePreset(
            id = "v22_uq_unendliche_treppe_alpha",
            name = "Unendliche Alpha-Schleife · Escher-Klang",
            nameEn = "Endless Alpha Loop · Escher Sound",
            category = ProgramCategory.FLOW,
            description = "Inspiriert von Escher-Treppen: Paradox-Äther (417 Hz) gleitet bilateral in sanfter Endlos-Schleife zwischen 10,5 und 8,5 Hz für zeitloses Schaffen.",
            descriptionEn = "Inspired by Escher staircases: Paradox Aether (417 Hz) glides bilaterally in a smooth loop between 10.5 and 8.5 Hz for timeless flow.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v22_ut_1", "Aufstieg zur Schleife", 6, 10.5f, 8.5f, 208.5f, 0.50f),
                stage("v22_ut_2", "Rückkehr ohne Ende", 12, 8.5f, 10.5f, 208.5f, 0.50f),
                stage("v22_ut_3", "Nahtloser Ausklang", 6, 10.5f, 9.2f, 208.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 5
        ),
        BrainwavePreset(
            id = "v22_uq_stille_zwischen_herzschlaegen",
            name = "Die Stille zwischen zwei Schlägen",
            nameEn = "The Silence Between Two Beats",
            category = ProgramCategory.MEDITATION,
            description = "Schult feinste Achtsamkeit für die winzige Pause nach dem Ausatmen: Nullpunkt-Stille (963 Hz) führt von 8,0 über 5,5 in glasklare 1,0 Hz Gegenwärtigkeit.",
            descriptionEn = "Cultivates delicate awareness of the quiet pause after exhaling: Zero-Point Stillness (963 Hz) guides attention from 8.0 through 5.5 into lucid 1.0 Hz presence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_sh_1", "Atem bemerken (8,0 Hz)", 5, 10.2f, 8.0f, 240.75f, 0.52f),
                stage("v22_sh_2", "Weite Pause (5,5 Hz)", 8, 8.0f, 5.5f, 120.375f, 0.54f),
                stage("v22_sh_3", "Nullpunkt (1,0 Hz)", 9, 5.5f, 1.0f, 60.18f, 0.56f),
                stage("v22_sh_4", "Still zurück (7,83 Hz)", 5, 1.0f, 7.83f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 9
        ),
        BrainwavePreset(
            id = "v22_uq_spiegelsymmetrie_oktave",
            name = "Palindrom-Bogen (16 → 8 → 4 → 8 → 16 Hz)",
            nameEn = "Palindrome Arc (16 → 8 → 4 → 8 → 16 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Perfekte akustische Spiegelsymmetrie in 4 Stufen: Andromeda-Kammerton (432 Hz) halbiert monaural exakt zweimal nach unten und verdoppelt spiegelbildlich wieder zurück.",
            descriptionEn = "Exact acoustic mirror symmetry in 4 stages: Andromeda Concert Pitch (432 Hz) halves monaurally twice downward and doubles symmetrically back upward.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v22_sp_1", "Halbierung I (16 → 8 Hz)", 6, 16.0f, 8.0f, 216f, 0.48f),
                stage("v22_sp_2", "Halbierung II (8 → 4 Hz)", 7, 8.0f, 4.0f, 108f, 0.54f),
                stage("v22_sp_3", "Spiegelung I (4 → 8 Hz)", 7, 4.0f, 8.0f, 216f, 0.52f),
                stage("v22_sp_4", "Spiegelung II (8 → 16 Hz)", 6, 8.0f, 16.0f, 432f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.25f,
            droneSphereIndex = 9
        ),

        // =========================================================================
        // C. TRAUM-LOGIK, HYPNAGOGIE & NACHT-KOSMOLOGIE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v22_uq_salvador_wecker_hypnagog",
            name = "Mikro-Schlaf der Surrealisten",
            nameEn = "Surrealist Micro-Nap · Key Drop",
            category = ProgramCategory.CREATIVITY,
            description = "Angelehnt an die berühmte Schlüsselfall-Technik im Halbschlaf: Pulsar-Wiege (285 Hz) taucht kurz auf 3,8 Hz hypnagoge Bilder und weckt sanft auf 10,5 Hz Ideen-Klarheit.",
            descriptionEn = "Inspired by the famous surrealist key-drop micro-nap: Pulsar Cradle (285 Hz) dips briefly into 3.8 Hz hypnagogic imagery and lifts gently to 10.5 Hz clarity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_ms_1", "Augen schließen (11 Hz)", 4, 11.0f, 7.2f, 285f, 0.52f),
                stage("v22_ms_2", "Traum-Schwelle (5,5 Hz)", 6, 7.2f, 5.5f, 142.5f, 0.54f),
                stage("v22_ms_3", "Schlüsselmoment (3,8 Hz)", 5, 5.5f, 3.8f, 142.5f, 0.56f),
                stage("v22_ms_4", "Skizze festhalten (10,5 Hz)", 5, 3.8f, 10.5f, 285f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v22_uq_mondkrater_ruhe_delta",
            name = "Luftloser Mondkrater · Stilles Delta",
            nameEn = "Airless Lunar Crater · Silent Delta",
            category = ProgramCategory.SLEEP,
            description = "Absolute Stille ohne Wind und Echo: Samt-Vakuum (963 Hz) trägt dich behutsam von 6,5 über 3,5 und 1,2 Hz hinab in gewichtslose 0,7 Hz Tiefenruhe.",
            descriptionEn = "Complete stillness without wind or echo: Velvet Void (963 Hz) carries you smoothly from 6.5 through 3.5 and 1.2 Hz into weightless 0.7 Hz deep rest.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_mk_1", "Schwerkraft abgeben", 8, 6.5f, 3.5f, 120.375f, 0.54f),
                stage("v22_mk_2", "Schatten des Kraters", 14, 3.5f, 1.2f, 60.18f, 0.56f),
                stage("v22_mk_3", "Lautlose Tiefe (0,7 Hz)", 18, 1.2f, 0.7f, 60.18f, 0.58f),
                stage("v22_mk_4", "Sanfte Nacht-Drift", 10, 0.7f, 1.1f, 60.18f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.32f,
            droneSphereIndex = 20
        ),
        BrainwavePreset(
            id = "v22_uq_kometenritt_luzid",
            name = "Kometenschweif · Luzide Reise",
            nameEn = "Comet Tail · Lucid Passage",
            category = ProgramCategory.ALCHEMIE,
            description = "Ein silberner Nachtflug zwischen Traum und Bewusstsein: Kometen-Schweif (528 Hz) sinkt ins tiefe Theta und entzündet dezente 40-Hz-Klarheitsfunken.",
            descriptionEn = "A silver night flight between dreaming and waking: Comet Tail (528 Hz) glides into deep theta while kindling gentle 40 Hz clarity sparks.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v22_kr_1", "Abheben in die Nacht", 6, 9.8f, 6.4f, 264f, 0.52f),
                stage("v22_kr_2", "Schwebender Schweif (4,5 Hz)", 10, 6.4f, 4.5f, 132f, 0.54f),
                stage("v22_kr_3", "Luzider Funken (40 Hz)", 9, 4.8f, 4.8f, 264f, 0.44f, gamma = true),
                stage("v22_kr_4", "Weiches Landen (7,83 Hz)", 6, 4.8f, 7.83f, 264f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v22_uq_nordlicht_wiegenlied",
            name = "Nordlicht-Wiegenlied · Samt-Nacht",
            nameEn = "Northern Lights Lullaby · Velvet Night",
            category = ProgramCategory.SLEEP,
            description = "Tiefwarmer Monochord-Kokon für müheloses Einschlafen: Erebus-Samt (174 Hz) glättet den Abend sanft von 7,0 über 3,2 in geborgene 1,4 Hz.",
            descriptionEn = "A deeply warm monochord cocoon for effortless sleep onset: Erebus Velvet (174 Hz) softens the evening from 7.0 through 3.2 into sheltering 1.4 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_nw_1", "Abendhimmel dämpfen", 8, 7.0f, 3.2f, 174f, 0.54f),
                stage("v22_nw_2", "Samt-Schlaf (1,4 Hz)", 22, 3.2f, 1.4f, 87f, 0.58f),
                stage("v22_nw_3", "Tiefe Geborgenheit", 15, 1.4f, 1.0f, 87f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v22_uq_schlaflabor_erinnerung",
            name = "Traum-Brücke am frühen Morgen",
            nameEn = "Early-Morning Dream Recall Bridge",
            category = ProgramCategory.DEPTH,
            description = "Direkt nach dem Aufwachen Bilder aus der Traumwelt sammeln: Neptun-Klarheit (741 Hz) hebt dich sanft von 4,2 über 7,5 in ruhige 10,2 Hz Erinnerungs-Präsenz.",
            descriptionEn = "Gently gather images from dreaming right after waking: Neptune Clarity (741 Hz) lifts you smoothly from 4.2 through 7.5 to calm 10.2 Hz recall presence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_sl_1", "Bilder halten (4,2 Hz)", 5, 4.2f, 5.4f, 185.25f, 0.54f),
                stage("v22_sl_2", "Fäden verknüpfen (7,5 Hz)", 7, 5.4f, 7.5f, 185.25f, 0.52f),
                stage("v22_sl_3", "Notiz-Klarheit (10,2 Hz)", 5, 7.5f, 10.2f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.25f,
            droneSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v22_uq_schatten_theater_rem",
            name = "Mythisches Schattentheater",
            nameEn = "Mythic Shadow Theater",
            category = ProgramCategory.ALCHEMIE,
            description = "Archetypische Innenschau im warmen Sub-Klang: Obsidian-Nebel (174 Hz) führt über tiefes 4,6 Hz Theta zu einem kurzen 40-Hz-Bedeutungslicht und erdendem Abschluss.",
            descriptionEn = "Archetypal inner exploration wrapped in warm sub-bass: Obsidian Nebula (174 Hz) journeys through 4.6 Hz theta to a brief 40 Hz meaning-spark and grounded return.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v22_st_1", "Vorhang hebt sich", 6, 9.2f, 6.2f, 174f, 0.52f),
                stage("v22_st_2", "Schatten-Theta (4,6 Hz)", 11, 6.2f, 4.6f, 87f, 0.56f),
                stage("v22_st_3", "Symbol-Licht (40 Hz)", 6, 4.6f, 6.8f, 174f, 0.46f, gamma = true),
                stage("v22_st_4", "Ruhiges Nachspüren", 6, 6.8f, 8.2f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 1
        ),

        // =========================================================================
        // D. KUNST, SPRACHE & UNGEWÖHNLICHE DENK-MODI — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v22_uq_kalligraphie_einer_strich",
            name = "Ein einziger Pinselstrich · Enso",
            nameEn = "Single Brushstroke · Enso Focus",
            category = ProgramCategory.FOCUS,
            description = "Präzision ohne Verkrampfung: Schwert der Klarheit (528 Hz) bündelt die Aufmerksamkeit isochron bei ruhigen 11,5–13,5 Hz wie ein atmender Tusche-Kreis.",
            descriptionEn = "Precision without tension: Sword of Clarity (528 Hz) gathers isochronic attention at calm 11.5–13.5 Hz like a single breathing ink circle.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v22_ke_1", "Pinsel tauchen (11,5 Hz)", 5, 11.5f, 12.8f, 264f, 0.48f),
                stage("v22_ke_2", "Ungeteilter Zug (13,5 Hz)", 14, 12.8f, 13.5f, 264f, 0.46f),
                stage("v22_ke_3", "Tinte ruht (10,0 Hz)", 5, 13.5f, 10.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v22_uq_kontrapunkt_polyphonie",
            name = "Kontrapunkt · Zwei Stimmen denken",
            nameEn = "Counterpoint · Thinking in Two Voices",
            category = ProgramCategory.CREATIVITY,
            description = "Trainiert gleichzeitiges Hören zweier Handlungsstränge: Mooswald-Dämmerung (256 Hz) pendelt bilateral sanft zwischen 9,5, 7,5 und 11,8 Hz für musikalische Polyphonie.",
            descriptionEn = "Trains simultaneous awareness of two interwoven threads: Moss Forest Dawn (256 Hz) weaves bilaterally between 9.5, 7.5 and 11.8 Hz for polyphonic creativity.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v22_kp_1", "Erste Stimme (9,5 Hz)", 5, 11.0f, 9.5f, 192f, 0.50f),
                stage("v22_kp_2", "Zweite Stimme (7,5 Hz)", 8, 9.5f, 7.5f, 256f, 0.52f),
                stage("v22_kp_3", "Harmonische Fuge (11,8 Hz)", 9, 7.5f, 11.8f, 256f, 0.48f),
                stage("v22_kp_4", "Auflösung (9,2 Hz)", 5, 11.8f, 9.2f, 192f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 44
        ),
        BrainwavePreset(
            id = "v22_uq_haiku_destillation",
            name = "Haiku-Destillation · Essenz finden",
            nameEn = "Haiku Distillation · Finding Essence",
            category = ProgramCategory.CREATIVITY,
            description = "Streicht alles Überflüssige bis nur der klare Kern bleibt: Fülle-Tempel (528 Hz) führt von 10,8 über feines 7,0 Hz Alpha-Theta in ruhige Wortklarheit.",
            descriptionEn = "Pares away excess until only the luminous core remains: Temple of Abundance (528 Hz) moves from 10.8 through delicate 7.0 Hz alpha-theta into crisp simplicity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_hk_1", "Raum freimachen", 5, 10.8f, 8.6f, 264f, 0.50f),
                stage("v22_hk_2", "Siebzehn Silben (7,0 Hz)", 11, 8.6f, 7.0f, 264f, 0.52f),
                stage("v22_hk_3", "Klare Form (9,8 Hz)", 5, 7.0f, 9.8f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 23
        ),
        BrainwavePreset(
            id = "v22_uq_fremdsprache_lautmelodie",
            name = "Sprachmelodie & Intonation fühlen",
            nameEn = "Language Melody & Cadence Absorption",
            category = ProgramCategory.LEARNING,
            description = "Öffnet das Ohr für Klangfarbe, Betonung und Rhythmus neuer Sprachen: Genesis-Harfe (639 Hz) schwingt bilateral im aufnahmefähigen 7,83–10,5 Hz Fenster.",
            descriptionEn = "Opens the ear to timbre, stress and rhythm of new languages: Genesis Harp (639 Hz) swings bilaterally inside the receptive 7.83–10.5 Hz window.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v22_fl_1", "Ohr öffnen (10,5 Hz)", 6, 12.0f, 10.5f, 319.5f, 0.50f),
                stage("v22_fl_2", "Klangfluss (7,83 Hz)", 14, 10.5f, 7.83f, 319.5f, 0.52f),
                stage("v22_fl_3", "Nachsprechen-Klarheit", 6, 7.83f, 10.2f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v22_uq_gedanken_alchemie_paradox",
            name = "Zwei Gegensätze zugleich denken",
            nameEn = "Holding Two Opposites · Paradox Mind",
            category = ProgramCategory.COGNITION,
            description = "Löst Entweder-oder-Blockaden auf: Astral-Schachbrett (432 Hz) verbindet tiefes 6,2 Hz Theta mit hellem 40 Hz Gamma-Brückenschlag für dialektische Einsichten.",
            descriptionEn = "Dissolves either-or deadlocks: Astral Chessboard (432 Hz) bridges deep 6.2 Hz theta with bright 40 Hz gamma synthesis for dialectical insight.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v22_ga_1", "These & Gegenthese", 6, 12.0f, 9.2f, 216f, 0.48f),
                stage("v22_ga_2", "Schwebender Raum (6,2 Hz)", 9, 9.2f, 6.2f, 216f, 0.54f),
                stage("v22_ga_3", "Synthese-Puls (40 Hz)", 7, 6.2f, 13.5f, 432f, 0.42f, gamma = true),
                stage("v22_ga_4", "Klarer Standpunkt", 5, 13.5f, 10.5f, 216f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v22_uq_notizbuch_da_vinci",
            name = "Polymath-Notizbuch · Analogien weben",
            nameEn = "Polymath Notebook · Weaving Analogies",
            category = ProgramCategory.LEARNING,
            description = "Verbindet Naturbeobachtung, Skizze und Technik: Akasha-Archiv (528 Hz) pendelt weich zwischen 11,5 Hz Neugier, 7,2 Hz Bildertraum und 13,0 Hz Struktur.",
            descriptionEn = "Connects nature, sketching and mechanics: Akasha Archive (528 Hz) moves fluidly between 11.5 Hz curiosity, 7.2 Hz imagery and 13.0 Hz structure.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_nd_1", "Staunen wecken (11,5 Hz)", 5, 13.0f, 11.5f, 264f, 0.50f),
                stage("v22_nd_2", "Muster sehen (7,2 Hz)", 10, 11.5f, 7.2f, 264f, 0.52f),
                stage("v22_nd_3", "Skizze ordnen (13,0 Hz)", 8, 7.2f, 13.0f, 264f, 0.48f),
                stage("v22_nd_4", "Wissen verankern", 5, 13.0f, 9.8f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 4
        ),

        // =========================================================================
        // E. SEELEN-HANDWERK, STILLE & INNERE WANDLUNG — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v22_uq_wabi_sabi_unperfekt",
            name = "Wabi-Sabi · Sanfte Annahme",
            nameEn = "Wabi-Sabi · Gentle Acceptance",
            category = ProgramCategory.THERAPIE,
            description = "Nimmt Druck aus dem Perfektionismus: Gaia-Vagus (125,28 Hz) senkt Anspannung sanft von 10,2 über 6,8 in versöhnliche 8,2 Hz Erdung.",
            descriptionEn = "Lifts pressure from perfectionism: Gaia Vagus (125.28 Hz) eases tension from 10.2 through 6.8 into warm, forgiving 8.2 Hz grounding.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_ws_1", "Strenge lösen", 6, 10.2f, 7.83f, 125.28f, 0.52f),
                stage("v22_ws_2", "Milde Weite (6,8 Hz)", 13, 7.83f, 6.8f, 125.28f, 0.54f),
                stage("v22_ws_3", "Friedliche Präsenz", 6, 6.8f, 8.2f, 125.28f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v22_uq_dankbarkeit_goldstaub",
            name = "Warme Dankbarkeit · Abendleuchten",
            nameEn = "Warm Gratitude · Evening Glow",
            category = ProgramCategory.MOOD,
            description = "Hellt den Blick behutsam auf ohne Überdrehtheit: Elysium-Horizont (528 Hz) wiegt bilateral zwischen 9,5, 11,2 und ruhigen 10,0 Hz Zufriedenheit.",
            descriptionEn = "Gently brightens the heart without rushing: Elysium Horizon (528 Hz) cradles bilateral warmth across 9.5, 11.2 and calm 10.0 Hz contentment.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v22_dg_1", "Tag würdigen (9,5 Hz)", 5, 9.5f, 10.5f, 264f, 0.50f),
                stage("v22_dg_2", "Lichtfülle (11,2 Hz)", 10, 10.5f, 11.2f, 264f, 0.50f),
                stage("v22_dg_3", "Ruhige Freude (10,0 Hz)", 6, 11.2f, 10.0f, 264f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 52
        ),
        BrainwavePreset(
            id = "v22_uq_neubeginn_schneeschmelze",
            name = "Schneeschmelze · Klarer Neubeginn",
            nameEn = "Spring Thaw · Fresh Beginning",
            category = ProgramCategory.MOOD,
            description = "Wie erster Sonnenschein nach langem Winter: Äther-Regen (741 Hz) wäscht Schwere ab und hebt die Stimmung sanft von 8,5 über 11,5 auf helle 13,2 Hz.",
            descriptionEn = "Like first sunlight after a long winter: Aether Rain (741 Hz) rinses away heaviness and lifts mood smoothly from 8.5 through 11.5 to bright 13.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_ns_1", "Schwere abtauen", 6, 8.5f, 10.4f, 185.25f, 0.50f),
                stage("v22_ns_2", "Klare Luft (11,5 Hz)", 9, 10.4f, 11.5f, 370.5f, 0.48f),
                stage("v22_ns_3", "Leichter Aufbruch (13,2 Hz)", 6, 11.5f, 13.2f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v22_uq_atemschale_klang_resonanz",
            name = "Resonanz-Schale · Brust bis Krone",
            nameEn = "Resonant Bowl · Heart to Crown",
            category = ProgramCategory.CHAKRA,
            description = "Langsam aufsteigende Körper-Resonanz: Monolith-Glocken (852 Hz) wandert über 4 Träger-Oktaven von 106,5 bis 426 Hz bei ruhigen 7,83–6,0–8,4 Hz.",
            descriptionEn = "Slowly ascending somatic resonance: Monolith Bells (852 Hz) rises across 4 harmonic octaves from 106.5 to 426 Hz at serene 7.83–6.0–8.4 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_ar_1", "Becken & Boden (106,5 Hz)", 6, 9.0f, 7.83f, 106.5f, 0.52f),
                stage("v22_ar_2", "Herzraum (213 Hz)", 8, 7.83f, 6.0f, 213f, 0.54f),
                stage("v22_ar_3", "Stirn & Krone (426 Hz)", 8, 6.0f, 7.2f, 426f, 0.52f),
                stage("v22_ar_4", "Gesamte Hülle (8,4 Hz)", 6, 7.2f, 8.4f, 213f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 34
        ),
        BrainwavePreset(
            id = "v22_uq_stiller_abschied_loslassen",
            name = "Ehrendes Loslassen · Neues Kapitel",
            nameEn = "Honoring What Ended · Turning the Page",
            category = ProgramCategory.THERAPIE,
            description = "Würdigt Vergangenes und öffnet ruhigen Boden für Neues: Schumann-Nacht (125,28 Hz) begleitet sanft von 9,6 über 5,2 in tragende 7,83 Hz Stabilität.",
            descriptionEn = "Honors what has closed while making quiet room for what comes next: Schumann Night (125.28 Hz) guides gently from 9.6 through 5.2 to steady 7.83 Hz ground.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_sa_1", "Innehalten & danken", 6, 9.6f, 7.4f, 125.28f, 0.52f),
                stage("v22_sa_2", "Trauer halten (5,2 Hz)", 11, 7.4f, 5.2f, 62.64f, 0.56f),
                stage("v22_sa_3", "Raum öffnen (6,4 Hz)", 7, 5.2f, 6.4f, 125.28f, 0.54f),
                stage("v22_sa_4", "Fest stehen (7,83 Hz)", 6, 6.4f, 7.83f, 125.28f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v22_uq_sonnenfinsternis_wandlung",
            name = "Sonnenfinsternis · Totale Wandlung",
            nameEn = "Total Solar Eclipse · Corona Return",
            category = ProgramCategory.ALCHEMIE,
            description = "Erlebt den kurzen Augenblick völliger Stille vor dem Wiederleuchten: Kronen-Singularität (963 Hz) taucht ab in 4,2 Hz Totalität und öffnet sich mit 40 Hz Korona-Schimmer.",
            descriptionEn = "Tastes the hush of totality before radiant return: Crown Singularity (963 Hz) descends into 4.2 Hz eclipse stillness and opens with a 40 Hz corona glow.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v22_sf_1", "Abnehmendes Licht", 6, 10.5f, 6.8f, 240.75f, 0.52f),
                stage("v22_sf_2", "Totalität (4,2 Hz)", 10, 6.8f, 4.2f, 120.375f, 0.56f),
                stage("v22_sf_3", "Korona-Funken (40 Hz)", 7, 4.2f, 8.0f, 481.5f, 0.44f, gamma = true),
                stage("v22_sf_4", "Helles Wiederleuchten", 6, 8.0f, 10.0f, 240.75f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.30f,
            droneSphereIndex = 19
        ),

        // =========================================================================
        // F. KOSMISCHE ARCHITEKTUR, SOUVERÄNITÄT & STILLER GEIST — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v22_uq_sternenstaub_atem_reiki",
            name = "Sternenstaub-Wärme · Feinstoff-Fluss",
            nameEn = "Stardust Warmth · Subtle Breath Flow",
            category = ProgramCategory.CHAKRA,
            description = "Schwereloses Strömen durch Schultern, Hände und Herz: Sternenstaub-FM (417 Hz) gleitet sanft von 9,0 über 6,5 in ausgeglichene 7,83 Hz Harmonie.",
            descriptionEn = "Weightless warmth drifting through shoulders, hands and heart: Stardust FM (417 Hz) glides softly from 9.0 through 6.5 into balanced 7.83 Hz harmony.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_sr_1", "Hände spüren (9,0 Hz)", 6, 9.0f, 7.6f, 208.5f, 0.52f),
                stage("v22_sr_2", "Feinstoff-Welle (6,5 Hz)", 12, 7.6f, 6.5f, 208.5f, 0.54f),
                stage("v22_sr_3", "Sanfte Erdung (7,83 Hz)", 6, 6.5f, 7.83f, 208.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v22_uq_eispalast_stille_luft",
            name = "Kristall-Luft · Reiz-Fasten im Eispalast",
            nameEn = "Crystal Air · Quiet Reset Chamber",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Klärt den Kopf wie ein tiefer Atemzug eiskalter Bergluft: Vakuum-Stille (741 Hz) wischt Benachrichtigungs-Nebel von 13,5 über 8,8 in glasklare 10,0 Hz.",
            descriptionEn = "Clears the mind like a deep breath of crisp alpine air: Vacuum Silence (741 Hz) sweeps away notification fog from 13.5 through 8.8 into clear 10.0 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_ep_1", "Lärm abschneiden", 5, 13.5f, 10.2f, 370.5f, 0.50f),
                stage("v22_ep_2", "Glasklare Ruhe (8,8 Hz)", 12, 10.2f, 8.8f, 185.25f, 0.52f),
                stage("v22_ep_3", "Frische Weite (10,0 Hz)", 5, 8.8f, 10.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v22_uq_kathedrale_der_ruhe",
            name = "Seraphim-Kathedrale · Sechs Stimmen Stille",
            nameEn = "Seraphim Cathedral · Six-Voice Stillness",
            category = ProgramCategory.GOETTLICH,
            description = "Himmlischer Chor-Klangraum zum einfachen Da-Sein: Seraphim-Kathedrale (963 Hz) trägt dich behutsam von 8,5 über 5,5 und 4,0 Hz in helle 8,0 Hz Ehrfurcht.",
            descriptionEn = "A celestial six-voice choir built simply for being present: Seraphim Cathedral (963 Hz) bears you gently from 8.5 through 5.5 and 4.0 Hz into luminous 8.0 Hz awe.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_kd_1", "Gewölbe öffnet sich", 6, 8.5f, 6.8f, 240.75f, 0.52f),
                stage("v22_kd_2", "Chor-Stille (5,5 Hz)", 9, 6.8f, 5.5f, 240.75f, 0.54f),
                stage("v22_kd_3", "Schwereloser Bogen (4,0 Hz)", 9, 5.5f, 4.0f, 120.375f, 0.56f),
                stage("v22_kd_4", "Licht-Ausklang (8,0 Hz)", 6, 4.0f, 8.0f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 46
        ),
        BrainwavePreset(
            id = "v22_uq_leere_hand_souveraen",
            name = "Die leere Hand · Souveränität ohne Zwang",
            nameEn = "The Empty Hand · Unforced Sovereignty",
            category = ProgramCategory.SOVEREIGN,
            description = "Ruhige Autorität durch Loslassen statt Festhalten: Krone der Einsamkeit (136,1 Hz) verankert klare 9,8–8,2–10,4 Hz Gelassenheit auf tiefem Om-Monochord.",
            descriptionEn = "Quiet authority born from openness rather than tension: Crown of Solitude (136.1 Hz) anchors steady 9.8–8.2–10.4 Hz composure on a primordial Om monochord.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_lh_s1", "Haltung sammeln (9,8 Hz)", 6, 11.5f, 9.8f, 136.1f, 0.52f),
                stage("v22_lh_s2", "Unerschütterlich (8,2 Hz)", 13, 9.8f, 8.2f, 136.1f, 0.54f),
                stage("v22_lh_s3", "Klare Präsenz (10,4 Hz)", 6, 8.2f, 10.4f, 136.1f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v22_uq_polar_sonnenaufgang",
            name = "Polar-Sonnenaufgang · Klares Erwachen",
            nameEn = "Arctic Sunrise · Crisp Ignition",
            category = ProgramCategory.ENERGY,
            description = "Stufenloser Aufgang ohne Adrenalin-Sprung: Sonnenwind-Orbit (136,1 Hz) zündet isochron von 8,0 über 14,0 auf klare 19,0 Hz Morgen-Wachheit.",
            descriptionEn = "A steady sunrise without an adrenaline spike: Solar Wind Orbit (136.1 Hz) ignites isochronic clarity from 8.0 through 14.0 to crisp 19.0 Hz morning alertness.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v22_ps_1", "Erstes Dämmerlicht (8 Hz)", 5, 8.0f, 11.5f, 136.1f, 0.50f),
                stage("v22_ps_2", "Horizont glüht (14 Hz)", 8, 11.5f, 14.0f, 272.2f, 0.46f),
                stage("v22_ps_3", "Klare Tatkraft (19 Hz)", 7, 14.0f, 19.0f, 272.2f, 0.44f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 47
        ),
        BrainwavePreset(
            id = "v22_uq_omega_horizont_02",
            name = "Omega-Horizont · 0,2 Hz Epsilon-Tiefe",
            nameEn = "Omega Horizon · 0.2 Hz Epsilon Drift",
            category = ProgramCategory.FRONTIER,
            description = "Für geübte Klang-Reisende: Om-Urklang (136,1 Hz) senkt den Takt über 4 feine Stufen bis in ultra-tiefe 0,2 Hz Epsilon-Weite und kehrt behutsam auf 7,83 Hz zurück.",
            descriptionEn = "Crafted for experienced sonic explorers: Om Primordial (136.1 Hz) lowers pulse across 4 gentle stages into ultra-deep 0.2 Hz epsilon stillness before returning to 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v22_oh_1", "Abschied vom Lärm (6,5 Hz)", 6, 9.5f, 6.5f, 136.1f, 0.52f),
                stage("v22_oh_2", "Delta-Schwelle (2,5 Hz)", 9, 6.5f, 2.5f, 68.05f, 0.56f),
                stage("v22_oh_3", "Epsilon-Horizont (0,2 Hz)", 11, 2.5f, 0.2f, 68.05f, 0.58f),
                stage("v22_oh_4", "Erden & öffnen (7,83 Hz)", 6, 0.2f, 7.83f, 136.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.32f,
            droneSphereIndex = 21
        )
    )
}
