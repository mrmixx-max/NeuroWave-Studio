package com.example.model

/**
 * Vol. 15 — Gute Laune & Premium-Suites (32 neue Mehrphasen-Programme):
 *   A. Gute Laune, Lebensfreude & Glücks-Neurochemie (16 Programme — Kategorie MOOD)
 *   B. Premium Signature Boosters (16 Programme — ENERGY 4, FLOW 4, HEALTH 4, EQUILIBRIUM 2, EXECUTIVE 2)
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_mood_premium_v15.rs`.
 */
object MoodAndPremiumPresetsV15 {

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
        // A. GUTE LAUNE, LEBENSFREUDE & GLÜCKS-NEUROCHEMIE — 16 PROGRAMME (MOOD)
        // =========================================================================
        BrainwavePreset(
            id = "v15_mood_gute_laune_sofort",
            name = "Gute Laune Sofort · Sonniges Alpha-Gamma",
            nameEn = "Instant Good Mood · Sunny Alpha-Gamma",
            category = ProgramCategory.MOOD,
            description = "Der schnelle Stimmungs-Umschwung: 8,5 → 10,5 Hz Alpha löst Schwere im Kopf, bevor 12 Hz mit sanftem 40-Hz-Gamma-Glanz auf 528 Hz am Elysium-Horizont spürbare Leichtigkeit schenkt.",
            descriptionEn = "A fast mood lift: 8.5 to 10.5 Hz alpha clears mental heaviness before bright 12 Hz with a gentle 40 Hz gamma shimmer on 528 Hz across Elysium Horizon brings effortless cheer.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_gls_1", "Aufhellendes Alpha-Tor", 5, 8.5f, 10.5f, 264f, 0.50f),
                stage("v15_gls_2", "Sonniger Glücks-Peak (40 Hz)", 10, 10.5f, 12.2f, 528f, 0.46f, gamma = true),
                stage("v15_gls_3", "Heiterer Ausklang", 5, 12.2f, 10.8f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 52
        ),
        BrainwavePreset(
            id = "v15_mood_dopamin_morgensonne",
            name = "Dopamin-Morgensonne · Fröhlicher Tagesstart",
            nameEn = "Dopamine Morning Sun · Joyful Daybreak",
            category = ProgramCategory.MOOD,
            description = "Weckt Vorfreude und positive Antriebskraft ohne Hektik: ansteigende 9 → 14,5 Hz auf der strahlenden 528-Hz-Solaris-Sphäre holen innere Sonne in den Morgen.",
            descriptionEn = "Awakens anticipation and upbeat drive without jitter: a rising 9 to 14.5 Hz curve over the radiant 528 Hz Solaris sphere fills your morning with inner sunlight.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v15_dms_1", "Sanftes Erwachen", 5, 9.0f, 11.5f, 264f, 0.50f),
                stage("v15_dms_2", "Dopamin-Aufwind (14,5 Hz)", 10, 11.5f, 14.5f, 528f, 0.45f),
                stage("v15_dms_3", "Wache Vorfreude", 5, 14.5f, 12.0f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v15_mood_serotonin_herzenswaerme",
            name = "Serotonin-Herzenswärme · Lächeln von innen",
            nameEn = "Serotonin Heart Warmth · Inner Smile",
            category = ProgramCategory.MOOD,
            description = "Nährt tiefe Zufriedenheit und emotionale Geborgenheit: 7,83 → 10,8 Hz Alpha auf der 639-Hz-Herzresonanz wiegt Anspannung sanft in wohlige Gelassenheit.",
            descriptionEn = "Nurtures deep contentment and emotional warmth: 7.83 to 10.8 Hz alpha on 639 Hz heart resonance gently cradles tension into relaxed well-being.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v15_shw_1", "Schumann-Geborgenheit", 6, 7.83f, 9.8f, 319.5f, 0.52f),
                stage("v15_shw_2", "Herz-Wärme (10,5 Hz)", 13, 9.8f, 10.8f, 639f, 0.50f),
                stage("v15_shw_3", "Stilles Lächeln", 6, 10.8f, 10.0f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v15_mood_endorphin_leichtigkeit",
            name = "Endorphin-Leichtigkeit & Beschwingter Flow",
            nameEn = "Endorphin Lightness & Buoyant Flow",
            category = ProgramCategory.MOOD,
            description = "Wie ein unbeschwerter Spaziergang im Frühsommer: bilaterale 10 → 13,5 Hz über reinen 528-Hz-Dur-Harmonien bringen Schwung, Taktgefühl und innere Weite.",
            descriptionEn = "Feels like a carefree walk in early summer: bilateral 10 to 13.5 Hz waves above pure 528 Hz major harmonies invite bounce, rhythm and spacious ease.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v15_el_1", "Schultern fallen lassen", 5, 10.0f, 12.0f, 264f, 0.50f),
                stage("v15_el_2", "Beschwingter Dur-Fluss", 12, 12.0f, 13.5f, 528f, 0.47f),
                stage("v15_el_3", "Federnder Ausklang", 5, 13.5f, 11.0f, 528f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 20
        ),
        BrainwavePreset(
            id = "v15_mood_winterblues_lichttherapie",
            name = "Winterblues-Lichtdusche · Stimmungs-Aufheller",
            nameEn = "Winter Blues Light Shower · Mood Brightener",
            category = ProgramCategory.MOOD,
            description = "Für graue Tage und trübe Nachmittage: klares 11,5–14 Hz SMR-Beta mit 40-Hz-Gamma-Funke unter glitzerndem Polarlicht (528 Hz) hebt den inneren Horizont.",
            descriptionEn = "Crafted for grey days and sluggish afternoons: crisp 11.5–14 Hz SMR-beta with a 40 Hz gamma sparkle beneath shimmering Aurora Borealis (528 Hz) lifts the inner sky.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_wbl_1", "Grauschleier lösen", 6, 9.5f, 11.5f, 264f, 0.48f),
                stage("v15_wbl_2", "Polarlicht-Aufhellung (40 Hz)", 13, 11.5f, 14.0f, 528f, 0.45f, gamma = true),
                stage("v15_wbl_3", "Helle Stabilität", 6, 14.0f, 11.5f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v15_mood_dankbarkeit_fuelle",
            name = "Dankbarkeit, Fülle & Weites Herz",
            nameEn = "Gratitude, Abundance & Open Heart",
            category = ProgramCategory.MOOD,
            description = "Öffnet den Blick für das Gute im Leben: ruhige 8,5 → 10,5 Hz Alpha auf 528 Hz im Fülle-Tempel lassen Wertschätzung, Ruhe und warme Zuversicht wachsen.",
            descriptionEn = "Opens your perception to what is already rich and good: steady 8.5 to 10.5 Hz alpha on 528 Hz inside Temple of Abundance deepens appreciation and quiet confidence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v15_df_1", "Herzraum weiten", 6, 8.5f, 10.0f, 264f, 0.52f),
                stage("v15_df_2", "Dankbarkeits-Resonanz", 14, 10.0f, 10.5f, 528f, 0.50f),
                stage("v15_df_3", "Reiche Gelassenheit", 5, 10.5f, 9.5f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 23
        ),
        BrainwavePreset(
            id = "v15_mood_soziale_ausstrahlung",
            name = "Magnetisches Lächeln & Soziale Ausstrahlung",
            nameEn = "Magnetic Smile & Social Radiance",
            category = ProgramCategory.MOOD,
            description = "Ideal vor Treffen, Dates oder Feiern: bilaterale 11,5–13 Hz Alpha-SMR-Schwingung mit samtiger Äther-Harfe auf 639 Hz stimmt locker, herzlich und gesprächig.",
            descriptionEn = "Ideal before gatherings, dates or celebrations: bilateral 11.5–13 Hz alpha-SMR resonance with velvety aether harp on 639 Hz tunes you warm, playful and approachable.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v15_sa_1", "Innere Lockerheit", 5, 10.0f, 11.5f, 319.5f, 0.50f),
                stage("v15_sa_2", "Herz-Offenheit (12,5 Hz)", 10, 11.5f, 13.0f, 639f, 0.48f),
                stage("v15_sa_3", "Warme Präsenz", 5, 13.0f, 11.5f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v15_mood_optimismus_anker",
            name = "Sonniger Optimismus & Zuversicht-Anker",
            nameEn = "Sunny Optimism & Confidence Anchor",
            category = ProgramCategory.MOOD,
            description = "Verankert konstruktive Gelassenheit und Vorfreude: goldener 528-Hz-Chor begleitet 10,5–12,5 Hz Alpha-SMR für den klaren Blick nach vorn.",
            descriptionEn = "Anchors constructive calm and bright anticipation: golden 528 Hz choir accompanies 10.5–12.5 Hz alpha-SMR for a resilient, forward-looking mindset.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_oa_1", "Blick heben", 6, 9.5f, 11.0f, 264f, 0.50f),
                stage("v15_oa_2", "Goldene Zuversicht", 12, 11.0f, 12.5f, 528f, 0.47f),
                stage("v15_oa_3", "Stabiler Optimismus", 6, 12.5f, 10.5f, 528f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v15_mood_sorgenfrei_geloestheit",
            name = "Sorgenfreiheit & Schwere-Loslassen",
            nameEn = "Carefree Release & Letting Go of Worry",
            category = ProgramCategory.MOOD,
            description = "Unterbricht Grübelschleifen sanft: gleitet von 11 Hz über beruhigende 7,83 Hz Schumann-Resonanz auf 432 Hz Sternennebel und hebt danach weich auf unbeschwerte 10 Hz.",
            descriptionEn = "Gently interrupts worry loops: glides down from 11 Hz to calming 7.83 Hz Schumann resonance over 432 Hz Nebula and rises softly into carefree 10 Hz clarity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v15_sg_1", "Grübeln ausklinken", 6, 11.0f, 8.5f, 216f, 0.52f),
                stage("v15_sg_2", "Weite Gelöstheit (7,83 Hz)", 13, 8.5f, 7.83f, 432f, 0.52f),
                stage("v15_sg_3", "Leichtes Aufatmen", 6, 7.83f, 10.0f, 432f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v15_mood_spielerische_lebenslust",
            name = "Spielerische Lebenslust & Kreativer Schwung",
            nameEn = "Playful Zest for Life & Creative Bounce",
            category = ProgramCategory.MOOD,
            description = "Weckt Neugier, Witz und Spielfreude: perlende Klangschalen in der 639-Hz-Kristallgrotte tragen lebendige 12 → 15 Hz mit einem Spritzer 40-Hz-Gamma.",
            descriptionEn = "Sparks curiosity, wit and playful vitality: sparkling singing bowls in the 639 Hz crystal grotto carry lively 12 to 15 Hz waves with a dash of 40 Hz gamma.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v15_spl_1", "Neugier wecken", 5, 10.0f, 12.0f, 319.5f, 0.48f),
                stage("v15_spl_2", "Spielfreude (40 Hz Funken)", 10, 12.0f, 15.0f, 639f, 0.45f, gamma = true),
                stage("v15_spl_3", "Heiteres Nachklingen", 5, 15.0f, 11.5f, 319.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 45
        ),
        BrainwavePreset(
            id = "v15_mood_feierabend_glueck",
            name = "Feierabend-Glück & Goldene Abendruhe",
            nameEn = "After-Work Bliss & Golden Evening Ease",
            category = ProgramCategory.MOOD,
            description = "Schaltet den Arbeitstag warm ab und lässt den Abend leuchten: sanft absteigende 13 → 8,2 Hz Alpha-Brücke am 417-Hz-Lotusteich für heiteres Ankommen.",
            descriptionEn = "Warmly closes the workday and lets your evening glow: smooth descending 13 to 8.2 Hz alpha bridge by the 417 Hz lotus pond for cheerful unwinding.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v15_fg_1", "Arbeitstag abstreifen", 5, 13.0f, 10.0f, 208.5f, 0.50f),
                stage("v15_fg_2", "Goldene Abendruhe", 12, 10.0f, 8.2f, 417f, 0.52f),
                stage("v15_fg_3", "Zufriedenes Ankommen", 5, 8.2f, 9.0f, 417f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v15_mood_musikalische_euphorie",
            name = "Harmonische Euphorie & Klang-Freude",
            nameEn = "Harmonic Euphoria & Sonic Joy",
            category = ProgramCategory.MOOD,
            description = "Für reine Freude am Klang und gehobene Stimmung: symmetrische 528-Hz-Orchesterflächen treffen auf schwingendes 11,5–14 Hz Alpha-SMR mit 40-Hz-Gamma-Gipfel.",
            descriptionEn = "Pure delight in harmony and elevated spirit: lush 528 Hz orchestral pads meet buoyant 11.5–14 Hz alpha-SMR topped by a 40 Hz gamma crest.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_me_1", "Klangkörper öffnen", 6, 9.5f, 11.5f, 264f, 0.48f),
                stage("v15_me_2", "Euphorische Harmonie (40 Hz)", 13, 11.5f, 14.0f, 528f, 0.45f, gamma = true),
                stage("v15_me_3", "Warmes Leuchten", 6, 14.0f, 10.5f, 528f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 52
        ),
        BrainwavePreset(
            id = "v15_mood_selbstliebe_annahme",
            name = "Herzliche Selbstannahme & Sanfte Güte",
            nameEn = "Warm Self-Acceptance & Gentle Kindness",
            category = ProgramCategory.MOOD,
            description = "Löst inneren Druck und Perfektionismus: liebevolle 639-Hz-Schwebungen bei 9,8–10,5 Hz Alpha nähren Freundlichkeit zu sich selbst.",
            descriptionEn = "Dissolves self-criticism and pressure: tender 639 Hz harmonics at 9.8–10.5 Hz alpha cultivate genuine warmth and kindness toward yourself.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v15_sla_1", "Inneren Druck lösen", 6, 8.5f, 9.8f, 319.5f, 0.52f),
                stage("v15_sla_2", "Herzensgüte (10,2 Hz)", 12, 9.8f, 10.5f, 639f, 0.50f),
                stage("v15_sla_3", "Frieden mit sich", 6, 10.5f, 9.5f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v15_mood_humor_perspektive",
            name = "Humor, Leichtmut & Frischer Perspektivwechsel",
            nameEn = "Humor, Lightness & Fresh Perspective Shift",
            category = ProgramCategory.MOOD,
            description = "Bringt Abstand zu Kleinigkeiten und erfrischt den Geist wie ein warmer Sommerregen: bilaterale 12–14,2 Hz auf 741 Hz klarem Äther-Regen.",
            descriptionEn = "Brings healthy distance from minor annoyances and refreshes your spirit like warm summer rain: bilateral 12–14.2 Hz on 741 Hz Aether Rain.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v15_hp_1", "Schwere abschütteln", 4, 10.5f, 12.0f, 370.5f, 0.48f),
                stage("v15_hp_2", "Heiterer Weitblick", 10, 12.0f, 14.2f, 741f, 0.46f),
                stage("v15_hp_3", "Beschwingte Klarheit", 4, 14.2f, 11.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v15_mood_wochenend_freiheit",
            name = "Wochenend-Freiheitsgefühl & Tiefes Durchatmen",
            nameEn = "Weekend Freedom & Deep Exhale",
            category = ProgramCategory.MOOD,
            description = "Sofortiges Urlaubs- und Freiheitsgefühl im Waldlicht: 10,5 → 7,83 Hz im Mooswald lösen Zeitdruck und schenken weites, zufriedenes Durchatmen.",
            descriptionEn = "Instant weekend and forest-air freedom: 10.5 to 7.83 Hz in Moss Forest melt time pressure into an unhurried, content exhale.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v15_wf_1", "Uhr vergessen", 6, 10.5f, 8.5f, 256f, 0.52f),
                stage("v15_wf_2", "Mooswald-Freiheit (7,83 Hz)", 13, 8.5f, 7.83f, 256f, 0.52f),
                stage("v15_wf_3", "Heitere Ruhe", 6, 7.83f, 9.5f, 256f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 44
        ),
        BrainwavePreset(
            id = "v15_mood_strahlende_lebensfreude",
            name = "Strahlende Lebensfreude · 40-Hz-Glücks-Kohärenz",
            nameEn = "Radiant Joy · 40 Hz Bliss Coherence",
            category = ProgramCategory.MOOD,
            description = "Premium-Vierphasen-Reise zu tiefer, wacher Glückskohärenz: vom warmen Alpha-Anker über 12,5-Hz-Herzfülle in reine 40-Hz-Gamma-Freude unter der Seraphim-Kathedrale.",
            descriptionEn = "A flagship four-stage journey into luminous joy coherence: from a warm alpha anchor through 12.5 Hz heart fullness into pure 40 Hz gamma radiance under Seraphim Cathedral.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_sl_1", "Herzraum erhellen", 5, 9.0f, 10.5f, 264f, 0.50f),
                stage("v15_sl_2", "Aufsteigende Freude", 8, 10.5f, 12.5f, 528f, 0.48f),
                stage("v15_sl_3", "40-Hz-Glücks-Kohärenz", 11, 12.5f, 40.0f, 963f, 0.43f, gamma = true),
                stage("v15_sl_4", "Dankbares Nachglühen", 6, 40.0f, 11.0f, 528f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 46
        ),

        // =========================================================================
        // B. PREMIUM SIGNATURE BOOSTERS — 16 PROGRAMME (ENERGY / FLOW / HEALTH / EQ / EXEC)
        // =========================================================================
        BrainwavePreset(
            id = "v15_energy_morgen_vitalitaet",
            name = "Morgen-Vitalität · Natürlicher Kaffee-Ersatz",
            nameEn = "Morning Vitality · Natural Coffee Replacement",
            category = ProgramCategory.ENERGY,
            description = "Saubere Morgen-Aktivierung ohne Koffein-Tief: zündet von 10 Hz in wache 16–18 Hz Beta mit präzisem 40-Hz-Gamma-Antrieb auf 528 Hz.",
            descriptionEn = "Clean morning activation without caffeine crashes: climbs from 10 Hz into crisp 16–18 Hz beta with precision 40 Hz gamma drive on 528 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v15_emv_1", "Kreislauf wecken", 4, 10.0f, 13.5f, 264f, 0.46f),
                stage("v15_emv_2", "Wache Beta-Zündung (40 Hz)", 12, 14.5f, 18.0f, 528f, 0.42f, gamma = true),
                stage("v15_emv_3", "Stabile Tageskraft", 4, 18.0f, 14.0f, 528f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v15_energy_nachmittags_kick",
            name = "Nachmittags-Kick · Null-Crash-Aufwind",
            nameEn = "Afternoon Lift · Zero-Crash Surge",
            category = ProgramCategory.ENERGY,
            description = "Beendet das Nachmittagstief in 18 Minuten: frische 14–19 Hz isochrone Pulse mit 741-Hz-Äther-Regen geben sofort neue Klarheit und Tatkraft.",
            descriptionEn = "Clears the afternoon slump in 18 minutes: brisk 14–19 Hz isochronic pulses paired with 741 Hz Aether Rain restore crisp alertness and momentum.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v15_enk_1", "Müdigkeit abschütteln", 4, 11.5f, 14.5f, 370.5f, 0.45f),
                stage("v15_enk_2", "Frischer Beta-Aufwind", 10, 14.5f, 19.0f, 741f, 0.42f, gamma = true),
                stage("v15_enk_3", "Sauberer Fokus-Takt", 4, 19.0f, 14.5f, 370.5f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v15_energy_bewegung_schwung",
            name = "Sport, Puls & Endorphin-Schwung",
            nameEn = "Movement, Pulse & Endorphin Drive",
            category = ProgramCategory.ENERGY,
            description = "Für Training, Laufen oder aktives Dehnen: dynamische 15–21 Hz Beta-Pulse über warmer 174-Hz-Urkraft stärken Rhythmusgefühl, Ausdauer und Freude an Bewegung.",
            descriptionEn = "For workouts, running or dynamic mobility: energetic 15–21 Hz beta pulses over warm 174 Hz Primal Vitality amplify rhythm, stamina and movement joy.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_ebs_1", "Warm-up & Rhythmus", 5, 12.0f, 15.0f, 174f, 0.46f),
                stage("v15_ebs_2", "Ausdauer-Peak (20 Hz)", 15, 16.0f, 21.0f, 348f, 0.42f, gamma = true),
                stage("v15_ebs_3", "Endorphin-Cool-down", 5, 21.0f, 11.5f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 26
        ),
        BrainwavePreset(
            id = "v15_energy_tatendrang_sauber",
            name = "Klarer Tatendrang & Mühelose Umsetzung",
            nameEn = "Clean Drive & Effortless Action",
            category = ProgramCategory.ENERGY,
            description = "Verwandelt Aufschieberitis in freudige Umsetzung: 13 Hz Aufwärm-SMR steigt in entschlossene 17 Hz auf 417 Hz Materie-Verdichtung — kraftvoll und geerdet.",
            descriptionEn = "Turns procrastination into joyful execution: 13 Hz warm-up SMR rises into decisive 17 Hz over 417 Hz Matter Condensation — energetic yet grounded.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_ets_1", "Startschwelle senken", 5, 11.0f, 13.5f, 208.5f, 0.48f),
                stage("v15_ets_2", "Umsetzungs-Schub (17 Hz)", 15, 14.0f, 17.5f, 417f, 0.44f),
                stage("v15_ets_3", "Zufriedener Abschluss", 5, 17.5f, 13.0f, 417f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 21
        ),
        BrainwavePreset(
            id = "v15_flow_muheloser_tagesflow",
            name = "Müheloser Tagesflow · Gleichgewicht & Schwung",
            nameEn = "Effortless Daily Flow · Poise & Momentum",
            category = ProgramCategory.FLOW,
            description = "Die goldene Mitte aus Ruhe und Produktivität: bilaterales 10,5–13,5 Hz Alpha-SMR auf Phi-Synchronizität (414,2 Hz) hält dich stundenlang im weichen Fluss.",
            descriptionEn = "The sweet spot between calm and productivity: bilateral 10.5–13.5 Hz alpha-SMR on Phi Synchronicity (414.2 Hz) keeps you effortlessly in motion for hours.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v15_fmt_1", "Einschwingen", 6, 9.5f, 11.0f, 207.1f, 0.50f),
                stage("v15_fmt_2", "Phi-Tagesflow (12,5 Hz)", 22, 11.0f, 13.5f, 414.2f, 0.48f),
                stage("v15_fmt_3", "Sanfte Übergabe", 7, 13.5f, 11.0f, 414.2f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v15_flow_aesthetik_genuss",
            name = "Ästhetischer Genuss-Flow · Design & Kunst",
            nameEn = "Aesthetic Savouring Flow · Design & Art",
            category = ProgramCategory.FLOW,
            description = "Für genussvolles Gestalten, Kochen, Musizieren oder Fotografieren: 8,5–10,8 Hz Alpha auf 432 Hz Sternennebel verfeinert Wahrnehmung und Harmoniegefühl.",
            descriptionEn = "Crafted for joyful creating, cooking, music or photography: 8.5–10.8 Hz alpha over 432 Hz Nebula sharpens aesthetic sensitivity and effortless presence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v15_fag_1", "Sinne verfeinern", 7, 9.0f, 8.5f, 216f, 0.52f),
                stage("v15_fag_2", "Lydischer Schöpferfluss", 18, 8.5f, 10.8f, 432f, 0.50f),
                stage("v15_fag_3", "Schönheit nachspüren", 5, 10.8f, 10.0f, 432f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v15_flow_rhythmische_produktivitaet",
            name = "Rhythmische Produktivität · Takt ohne Hetze",
            nameEn = "Rhythmic Productivity · Cadence Without Rush",
            category = ProgramCategory.FLOW,
            description = "Konzentriert abarbeiten mit leichter Hand: konstante 13–14,5 Hz SMR-Wellen unter 528 Hz Ewige Jugend verbinden hohes Tempo mit innerer Ruhe.",
            descriptionEn = "Work through your tasks with a light touch: steady 13–14.5 Hz SMR waves under 528 Hz Eternal Youth unite brisk output with serene poise.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_frp_1", "Takt finden", 5, 11.0f, 13.0f, 264f, 0.48f),
                stage("v15_frp_2", "SMR-Takt ohne Hetze", 25, 13.0f, 14.5f, 528f, 0.46f),
                stage("v15_frp_3", "Sauberes Ausrollen", 5, 14.5f, 11.5f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 30
        ),
        BrainwavePreset(
            id = "v15_flow_gipfelleistung_leicht",
            name = "Heitere Gipfelleistung · Spielen auf Topniveau",
            nameEn = "Cheerful Peak Performance · Playful Mastery",
            category = ProgramCategory.FLOW,
            description = "Wenn Bestleistung sich wie Spielen anfühlt: 11 Hz Alpha steigt in schimmernde 15,5 Hz + 40-Hz-Gamma-Kohärenz am Elysium-Horizont — wach, frei, brillant.",
            descriptionEn = "When peak performance feels like effortless play: 11 Hz alpha glides into luminous 15.5 Hz + 40 Hz gamma coherence over Elysium Horizon.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_fgl_1", "Heitere Sammlung", 6, 10.0f, 11.5f, 264f, 0.48f),
                stage("v15_fgl_2", "Topniveau-Flow (40 Hz)", 22, 13.5f, 15.5f, 528f, 0.44f, gamma = true),
                stage("v15_fgl_3", "Leichtes Ausklingen", 7, 15.5f, 11.5f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 52
        ),
        BrainwavePreset(
            id = "v15_health_vagus_wohlgefuehl",
            name = "Vagus-Wohlgefühl & Parasympathisches Lächeln",
            nameEn = "Vagus Comfort & Parasympathetic Smile",
            category = ProgramCategory.HEALTH,
            description = "Aktiviert gezielt Ruhe- und Verdauungsnerv (Vagus): sanfte 125,28-Hz-Gaia-Brandung mit absteigendem 9,5 → 6,8 Hz sorgt für spürbares inneres Aufatmen.",
            descriptionEn = "Targets parasympathetic vagus tone: gentle 125.28 Hz Gaia surf with descending 9.5 to 6.8 Hz entrainment brings warm physical ease and calm breathing.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v15_hvw_1", "Atem verlangsamen", 7, 10.0f, 8.2f, 125.28f, 0.52f),
                stage("v15_hvw_2", "Vagus-Wohlgefühl (6,8 Hz)", 15, 8.2f, 6.8f, 250.56f, 0.52f),
                stage("v15_hvw_3", "Wache Gelöstheit", 6, 6.8f, 9.0f, 125.28f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v15_health_sonniges_immunsystem",
            name = "Sonnige Zellvitalität & Immun-Harmonie",
            nameEn = "Sunny Cellular Vitality & Immune Harmony",
            category = ProgramCategory.HEALTH,
            description = "Verbindet fröhliche Leichtigkeit mit tiefer Regeneration: 285 Hz Zell-Nektar schwingt bei 8,5–10,5 Hz Alpha und 40-Hz-Vital-Gamma-Obertönen.",
            descriptionEn = "Unites cheerful calm with deep cellular renewal: 285 Hz Cellular Nectar resonates at 8.5–10.5 Hz alpha paired with subtle 40 Hz vitality harmonics.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_hsi_1", "Zellen einstimmen", 6, 9.5f, 8.5f, 142.5f, 0.52f),
                stage("v15_hsi_2", "Vital-Harmonie (285 Hz)", 16, 8.5f, 10.5f, 285f, 0.48f, gamma = true),
                stage("v15_hsi_3", "Frische Erneuerung", 6, 10.5f, 10.0f, 285f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 25
        ),
        BrainwavePreset(
            id = "v15_health_atem_leichtigkeit",
            name = "Freies Durchatmen & Brustkorb-Weite",
            nameEn = "Free Breathing & Open Chest Ease",
            category = ProgramCategory.HEALTH,
            description = "Löst Enge im Brustraum und lädt zu tiefen Atemzügen ein: bilaterales 7,83–10 Hz Wiegen auf 285 Hz Pulsar-Regeneration weitet Zwerchfell und Gemüt.",
            descriptionEn = "Eases chest tightness and invites deep, unhurried breaths: bilateral 7.83–10 Hz cradling on 285 Hz Pulsar Regeneration relaxes diaphragm and mood.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v15_hal_1", "Brustkorb weiten", 6, 10.0f, 8.5f, 142.5f, 0.52f),
                stage("v15_hal_2", "Ruhiger Atemzyklus", 12, 8.5f, 7.83f, 285f, 0.52f),
                stage("v15_hal_3", "Leichte Aufhellung", 6, 7.83f, 10.0f, 285f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 29
        ),
        BrainwavePreset(
            id = "v15_health_schmerz_entlastung",
            name = "Sanfte Entlastungs-Ruhe & Muskel-Weichheit",
            nameEn = "Soothing Relief Calm & Muscular Softness",
            category = ProgramCategory.HEALTH,
            description = "Wohltuende Tiefenwärme für verspannte Schultern, Nacken und Rücken: 174 Hz Vulkan-Herz-Wärme führt von 8,5 Hz weich in 3,5–5,5 Hz Delta-Theta-Entlastung.",
            descriptionEn = "Comforting deep warmth for tense shoulders, neck and back: 174 Hz Volcanic Hearth carries you from 8.5 Hz softly down into 3.5–5.5 Hz delta-theta release.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v15_hse_1", "Wärme einströmen lassen", 6, 9.5f, 7.0f, 174f, 0.52f),
                stage("v15_hse_2", "Tiefe Muskel-Weichheit", 16, 7.0f, 3.8f, 174f, 0.54f),
                stage("v15_hse_3", "Sanfte Rückkehr", 6, 3.8f, 8.0f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 50
        ),
        BrainwavePreset(
            id = "v15_eq_innere_sonne_erdung",
            name = "Innere Sonne & Ruhige Erdung",
            nameEn = "Inner Sun & Calm Grounding",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Vereint warme Bodenhaftung mit sonniger Leichtigkeit: startet bei 7,83 Hz Erdung auf 136,1 Hz Om und blüht in 10,5 Hz Aura Solaris auf.",
            descriptionEn = "Unites warm groundedness with sunny buoyancy: starts at 7.83 Hz earth resonance on 136.1 Hz Om and blooms into radiant 10.5 Hz Aura Solaris.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v15_eqs_1", "Ruhige Erdung (7,83 Hz)", 7, 9.0f, 7.83f, 136.1f, 0.52f),
                stage("v15_eqs_2", "Innere Sonne (10,5 Hz)", 12, 7.83f, 10.5f, 528f, 0.50f),
                stage("v15_eqs_3", "Ausgeglichenes Strahlen", 6, 10.5f, 10.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v15_eq_emotionale_zentrierung",
            name = "Emotionale Zentrierung im Alltag",
            nameEn = "Everyday Emotional Centring",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Holt dich nach Trubel oder Stress rasch in eine heitere Mitte zurück: bilaterales 12 → 9,5 Hz über Andromeda-432-Raumklang schenkt Ruhe und Überblick.",
            descriptionEn = "Brings you swiftly back to a cheerful center after commotion or stress: bilateral 12 to 9.5 Hz over Andromeda 432 space resonance restores calm balance.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v15_eqz_1", "Reize absetzen", 5, 12.0f, 10.0f, 216f, 0.50f),
                stage("v15_eqz_2", "Andromeda-Mitte (9,5 Hz)", 10, 10.0f, 9.5f, 432f, 0.50f),
                stage("v15_eqz_3", "Klare Ausgeglichenheit", 5, 9.5f, 10.5f, 432f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.24f,
            droneSphereIndex = 9
        ),
        BrainwavePreset(
            id = "v15_exec_souveraene_leichtigkeit",
            name = "Souveräne Leichtigkeit vor dem Auftritt",
            nameEn = "Poised Ease Before Stepping On Stage",
            category = ProgramCategory.EXECUTIVE,
            description = "Nimmt Lampenfieber und ersetzt es durch freundliche, wache Souveränität: 10 Hz Alpha-Wärme geht in präzise 13,5 Hz SMR über — präsent, gewinnend, entspannt.",
            descriptionEn = "Transforms stage nerves into warm, alert poise: 10 Hz alpha calm rises into crisp 13.5 Hz SMR presence — grounded, engaging and relaxed.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_esl_1", "Puls beruhigen (10 Hz)", 5, 12.0f, 10.0f, 264f, 0.50f),
                stage("v15_esl_2", "Souveräne SMR-Präsenz", 10, 10.5f, 13.5f, 528f, 0.46f),
                stage("v15_esl_3", "Lächelnd auftreten", 5, 13.5f, 12.0f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v15_exec_gewinner_praesenz",
            name = "Heitere Sieger-Präsenz & Charisma-Fokus",
            nameEn = "Cheerful Winner's Presence & Charisma Focus",
            category = ProgramCategory.EXECUTIVE,
            description = "Verbindet strategische Schärfe mit ansteckender positiver Ausstrahlung: 11 Hz Herz-Klarheit trifft 15 Hz + 40-Hz-Gamma-Fokus auf 528 Hz Goldener Chor.",
            descriptionEn = "Pairs strategic clarity with infectious positive presence: 11 Hz calm openness meets 15 Hz + 40 Hz gamma focus over 528 Hz Golden Choir.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v15_egp_1", "Innere Größe spüren", 6, 10.0f, 11.5f, 264f, 0.48f),
                stage("v15_egp_2", "Charisma & Schärfe (40 Hz)", 13, 12.5f, 15.5f, 528f, 0.44f, gamma = true),
                stage("v15_egp_3", "Gewinnende Ruhe", 6, 15.5f, 12.0f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 14
        )
    )
}
