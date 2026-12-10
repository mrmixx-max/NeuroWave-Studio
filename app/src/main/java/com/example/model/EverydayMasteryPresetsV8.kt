package com.example.model

/**
 * Vol. 8 — Die 4 Alltag- & Meister-Kollektionen (32 einzigartige Mehrphasen-Programme):
 *   A. Digital Detox & Reiz-Pause (8 Programme — neue Rubrik DIGITAL_DETOX)
 *   B. Studium & Tiefenfokus (8 Programme — LEARNING & FOCUS)
 *   C. Kreativität & Klang-Flow (8 Programme — CREATIVITY & FLOW)
 *   D. Abendroutine & Schlafhygiene (8 Programme — SLEEP)
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_mastery_v8.rs`.
 */
object EverydayMasteryPresetsV8 {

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
        // A. DIGITAL DETOX & REIZ-PAUSE (8 Programme — neue Rubrik DIGITAL_DETOX)
        // =========================================================================
        BrainwavePreset(
            id = "v8_detox_screen_decompression",
            name = "Bildschirm-Auszeit & Reiz-Abbau",
            nameEn = "Screen-Off Decompression",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "20-Minuten-Entlastung nach langen Bildschirmstunden: gleitet sanft von unruhigem 16-Hz-Beta in klaren 9-Hz-Alpha-Raum.",
            descriptionEn = "A 20-minute unwind after long screen hours: glides gently from busy 16 Hz beta into clear 9 Hz alpha space.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v8_dd1_1", "Reize ausblenden", 5, 16.0f, 11.5f, 220f, 0.54f),
                stage("v8_dd1_2", "Weicher Alpha-Horizont", 10, 11.5f, 9.0f, 192f, 0.56f),
                stage("v8_dd1_3", "Klare Ruhe", 5, 9.0f, 10.0f, 210f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.25f
        ),
        BrainwavePreset(
            id = "v8_detox_notification_silence",
            name = "Stille ohne Benachrichtigungen",
            nameEn = "Notification Silence Reset",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Löst den ständigen Ping-Reflex durch ruhige monaurale 10 → 7,83 Hz Erdung und warmen Sommerregen — ganz ohne Kopfhörer.",
            descriptionEn = "Softens the constant notification reflex with calm monaural 10 → 7.83 Hz grounding and warm summer rain — no headphones needed.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v8_dd2_1", "Flugmodus im Kopf", 6, 12.0f, 9.5f, 174f, 0.54f),
                stage("v8_dd2_2", "Schumann-Stille", 14, 9.5f, 7.83f, 174f, 0.56f),
                stage("v8_dd2_3", "Präsenz im Jetzt", 5, 7.83f, 9.0f, 192f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.28f
        ),
        BrainwavePreset(
            id = "v8_detox_dopamine_baseline",
            name = "Reiz-Fasten & Ruhige Grundlinie",
            nameEn = "Overstimulation Baseline Reset",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "30-Minuten-Reset nach Social-Media- oder News-Überflutung: senkt innere Unruhe auf 6,5 Hz Theta und stabilisiert klare 10,5 Hz.",
            descriptionEn = "A 30-minute reset after heavy feeds or news overload: lowers mental restlessness to 6.5 Hz theta and steadies calm 10.5 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v8_dd3_1", "Tempo herausnehmen", 7, 14.0f, 9.5f, 210f, 0.52f),
                stage("v8_dd3_2", "Reizfreie Weite", 15, 9.5f, 6.5f, 174f, 0.55f),
                stage("v8_dd3_3", "Ruhige Grundlinie", 8, 6.5f, 10.5f, 256f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.22f
        ),
        BrainwavePreset(
            id = "v8_detox_analog_reading",
            name = "Analoge Lese-Insel (Papier & Ruhe)",
            nameEn = "Analog Reading Sanctuary",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Unaufdringliche isochrone 10,5–12,5 Hz Hintergrund-Balance mit knisterndem Kamin für vertieftes Lesen echter Bücher.",
            descriptionEn = "Unobtrusive isochronic 10.5–12.5 Hz background balance with crackling hearth fire for absorbed, distraction-free book reading.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v8_dd4_1", "Seiten-Ruhe", 6, 12.5f, 10.8f, 256f, 0.58f),
                stage("v8_dd4_2", "Vertieftes Lesen", 24, 10.8f, 11.2f, 256f, 0.60f),
                stage("v8_dd4_3", "Nachklang", 5, 11.2f, 10.0f, 240f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.30f
        ),
        BrainwavePreset(
            id = "v8_detox_unplugged_walk",
            name = "Offline-Spaziergang & Weitblick",
            nameEn = "Unplugged Walk & Open Horizon",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Leichtes bilaterales Alpha-Schreiten (10 → 8,5 → 11 Hz) mit Bergwind für bewusste Pausen fernab vom Schreibtisch.",
            descriptionEn = "Breezy bilateral alpha pacing (10 → 8.5 → 11 Hz) with mountain wind for mindful breaks away from the desk.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v8_dd5_1", "Blick heben", 5, 11.5f, 9.8f, 288f, 0.50f),
                stage("v8_dd5_2", "Offener Horizont", 15, 9.8f, 8.5f, 256f, 0.52f),
                stage("v8_dd5_3", "Frischer Kopf", 5, 8.5f, 11.0f, 288f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.24f
        ),
        BrainwavePreset(
            id = "v8_detox_info_overload_clear",
            name = "Kopf frei nach Info-Flut",
            nameEn = "Information Overload Clear-Out",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Kombiniert sanfte binaurale Tiefe mit Rosa Rauschen von 15 Hz bis 7 Hz — ideal nach vollen Meeting- und E-Mail-Tagen.",
            descriptionEn = "Pairs gentle binaural depth with pink noise gliding from 15 Hz to 7 Hz — ideal after packed meeting and inbox days.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v8_dd6_1", "Gedanken-Stau lösen", 6, 15.0f, 10.0f, 240f, 0.54f),
                stage("v8_dd6_2", "Leerer Schreibtisch", 12, 10.0f, 7.0f, 192f, 0.56f),
                stage("v8_dd6_3", "Klare Übersicht", 7, 7.0f, 10.5f, 256f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.25f
        ),
        BrainwavePreset(
            id = "v8_detox_sunday_offline",
            name = "Sonntags-Stille & Entschleunigung",
            nameEn = "Sunday Slow-Down Sanctuary",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "40-Minuten-Klangraum mit Tempel-Klangschalen (9 → 5,8 → 8,5 Hz) für einen ruhigen, entschleunigten Tag ohne Hektik.",
            descriptionEn = "A 40-minute sanctuary with temple singing bowls (9 → 5.8 → 8.5 Hz) for an unhurried, peaceful offline day.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v8_dd7_1", "Langsam ankommen", 10, 9.5f, 7.5f, 174f, 0.52f),
                stage("v8_dd7_2", "Zeitlose Ruhe", 20, 7.5f, 5.8f, 136.1f, 0.55f),
                stage("v8_dd7_3", "Sanfte Gegenwart", 10, 5.8f, 8.5f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v8_detox_evening_bluelight",
            name = "Abend-Abschalten (Handy weg)",
            nameEn = "Evening Phone-Down Transition",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "15-Minuten-Brücke vom letzten Bildschirmblick in den analogen Feierabend: weiche monaurale 11 → 6,8 Hz Wärme.",
            descriptionEn = "A 15-minute bridge from your last screen glance into an analog evening: soft monaural 11 → 6.8 Hz warmth.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v8_dd8_1", "Display schließen", 5, 11.0f, 8.5f, 174f, 0.56f),
                stage("v8_dd8_2", "Ruhiger Abend-Übergang", 10, 8.5f, 6.8f, 174f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.24f
        ),

        // =========================================================================
        // B. STUDIUM & TIEFENFOKUS (8 Programme — LEARNING & FOCUS)
        // =========================================================================
        BrainwavePreset(
            id = "v8_study_pomodoro_50_10",
            name = "Pomodoro 50/10 Deep-Study-Zyklus",
            nameEn = "Pomodoro 50/10 Deep Study Cycle",
            category = ProgramCategory.FOCUS,
            description = "Kompletter 60-Minuten-Lernblock: 50 Minuten ruhiger SMR/Beta-Fokus (14–16 Hz) gefolgt von einer eingebauten 10-Minuten-Alpha-Pause.",
            descriptionEn = "A complete 60-minute study block: 50 minutes of steady SMR/beta focus (14–16 Hz) followed by a built-in 10-minute alpha break.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v8_st1_1", "Fokus-Start", 5, 11.5f, 14.5f, 288f, 0.48f),
                stage("v8_st1_2", "50-Min Deep Study", 45, 14.5f, 16.0f, 320f, 0.46f),
                stage("v8_st1_3", "10-Min Alpha-Erholung", 10, 16.0f, 9.5f, 256f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.14f
        ),
        BrainwavePreset(
            id = "v8_study_active_recall",
            name = "Active Recall & Karteikarten-Sprint",
            nameEn = "Active Recall & Flashcard Sprint",
            category = ProgramCategory.LEARNING,
            description = "25-Minuten-Lern-Sprint für Vokabeln, Fakten und Abfragen: 13–17 Hz Wachheit mit klarem 40-Hz-Synthese-Block.",
            descriptionEn = "A 25-minute sprint for flashcards, vocabulary and active recall: 13–17 Hz alertness with a clean 40 Hz binding block.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v8_st2_1", "Abruf-Bereitschaft", 5, 11.0f, 14.0f, 320f, 0.48f),
                stage("v8_st2_2", "Aktives Abrufen", 12, 14.0f, 17.0f, 360f, 0.46f),
                stage("v8_st2_3", "40 Hz Verankerung", 5, 40.0f, 40.0f, 432f, 0.44f, gamma = true),
                stage("v8_st2_4", "Ruhiges Festigen", 3, 14.0f, 10.5f, 288f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.12f
        ),
        BrainwavePreset(
            id = "v8_study_math_logic_lab",
            name = "Mathematik, Code & Logik-Labor",
            nameEn = "Math, Code & Logic Lab",
            category = ProgramCategory.FOCUS,
            description = "Stabile 15–19 Hz Beta-Präzision ohne Hektik für analytisches Problemlösen, Beweise und saubere Architektur.",
            descriptionEn = "Steady 15–19 Hz beta precision without jitter for analytical problem-solving, proofs and clean engineering.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v8_st3_1", "Struktur aufbauen", 6, 13.0f, 15.5f, 320f, 0.48f),
                stage("v8_st3_2", "Präzise Logik-Phase", 28, 15.5f, 19.0f, 360f, 0.45f),
                stage("v8_st3_3", "Klare Überprüfung", 6, 19.0f, 14.0f, 320f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.16f
        ),
        BrainwavePreset(
            id = "v8_study_language_ear",
            name = "Sprach-Immersion & Hör-Fluss",
            nameEn = "Language Immersion & Ear Flow",
            category = ProgramCategory.LEARNING,
            description = "Aufnahmebereites 9,5–12 Hz Alpha-SMR-Band auf 432 Hz — optimal beim Lesen, Hören und Verinnerlichen neuer Sprachen.",
            descriptionEn = "Receptive 9.5–12 Hz alpha-SMR band on 432 Hz — tailored for reading, listening and internalizing new languages.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v8_st4_1", "Ohr öffnen", 6, 11.0f, 9.5f, 432f, 0.50f),
                stage("v8_st4_2", "Sprachfluss-Aufnahme", 18, 9.5f, 11.5f, 432f, 0.50f),
                stage("v8_st4_3", "Wortschatz-Integration", 6, 11.5f, 10.0f, 432f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.18f
        ),
        BrainwavePreset(
            id = "v8_study_exam_calm",
            name = "Prüfungs-Ruhe & Klarer Abruf",
            nameEn = "Exam Calm & Clear Recall",
            category = ProgramCategory.LEARNING,
            description = "18-Minuten-Vorbereitung vor Klausuren oder Präsentationen: beruhigt Lampenfieber bei 10 Hz und hebt sanft auf klare 14,5 Hz.",
            descriptionEn = "An 18-minute prep before exams or talks: settles nerves at 10 Hz alpha and lifts gently into crisp 14.5 Hz clarity.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v8_st5_1", "Nervosität beruhigen", 6, 14.0f, 9.5f, 256f, 0.52f),
                stage("v8_st5_2", "Sicheres Abruf-Feld", 8, 9.5f, 13.5f, 288f, 0.50f),
                stage("v8_st5_3", "Klare Präsenz", 4, 13.5f, 14.5f, 320f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.20f
        ),
        BrainwavePreset(
            id = "v8_study_reading_immersion",
            name = "Fachliteratur & Lese-Tiefgang",
            nameEn = "Deep Reading & Text Comprehension",
            category = ProgramCategory.LEARNING,
            description = "Ruhige monaurale 12–13,8 Hz SMR-Stabilität mit sanftem Regen — verhindert Abschweifen bei dichten Fachtexten.",
            descriptionEn = "Steady monaural 12–13.8 Hz SMR stability with gentle rain — keeps attention anchored through dense study texts.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v8_st6_1", "Einstieg in den Text", 6, 11.0f, 12.8f, 256f, 0.52f),
                stage("v8_st6_2", "Störungsfreies Verstehen", 24, 12.8f, 13.8f, 280f, 0.50f),
                stage("v8_st6_3", "Zusammenfassen", 5, 13.8f, 11.0f, 256f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.22f
        ),
        BrainwavePreset(
            id = "v8_study_research_marathon",
            name = "Abschlussarbeit & Forschungs-Marathon",
            nameEn = "Thesis & Research Marathon",
            category = ProgramCategory.FOCUS,
            description = "50-Minuten-Ausdauer-Architektur mit sanftem SMR-Plateau (14 Hz), fokussiertem Schreib-Kern (16,5 Hz) und klarem Ausklang.",
            descriptionEn = "A 50-minute endurance arc with a steady SMR plateau (14 Hz), focused writing core (16.5 Hz) and clean cool-down.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v8_st7_1", "Gedanken ordnen", 8, 11.5f, 14.0f, 288f, 0.50f),
                stage("v8_st7_2", "Tiefer Schreib-Fluss", 24, 14.0f, 16.5f, 320f, 0.46f),
                stage("v8_st7_3", "Feinschliff & Struktur", 12, 16.5f, 14.5f, 300f, 0.48f),
                stage("v8_st7_4", "Ruhiger Abschluss", 6, 14.5f, 11.0f, 256f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.15f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v8_study_micro_sprint_15",
            name = "15-Minuten-Sofort-Fokus (Micro-Sprint)",
            nameEn = "15-Minute Instant Focus Micro-Sprint",
            category = ProgramCategory.FOCUS,
            description = "Kompakter Einstieg gegen Aufschieberitis: zügige isochrone Aktivierung von 11 auf 17,5 Hz für sofortiges Loslegen.",
            descriptionEn = "A compact cure for procrastination: crisp isochronic activation from 11 to 17.5 Hz to get moving immediately.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v8_st8_1", "Sofort-Start", 3, 11.0f, 15.0f, 320f, 0.46f),
                stage("v8_st8_2", "10-Min Vollfokus", 10, 15.0f, 17.5f, 360f, 0.44f),
                stage("v8_st8_3", "Sauberer Stopp", 2, 17.5f, 13.0f, 300f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.14f
        ),

        // =========================================================================
        // C. KREATIVITÄT & KLANG-FLOW (8 Programme — CREATIVITY & FLOW)
        // =========================================================================
        BrainwavePreset(
            id = "v8_create_freewriting_spark",
            name = "Freies Schreiben & Story-Funke",
            nameEn = "Freewriting & Story Spark",
            category = ProgramCategory.CREATIVITY,
            description = "Löst den inneren Kritiker an der Alpha-Theta-Grenze (9,5 → 7,2 → 10,5 Hz) für mühelose Texte und lebendige Szenen.",
            descriptionEn = "Quiets the inner critic along the alpha-theta border (9.5 → 7.2 → 10.5 Hz) for effortless prose and vivid scenes.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v8_cr1_1", "Leeres Blatt öffnen", 6, 11.0f, 8.8f, 256f, 0.50f),
                stage("v8_cr1_2", "Erzählfluss (Alpha-Theta)", 18, 8.8f, 7.2f, 288f, 0.52f),
                stage("v8_cr1_3", "Worte formen", 6, 7.2f, 10.5f, 256f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.20f
        ),
        BrainwavePreset(
            id = "v8_create_visual_design",
            name = "Visuelles Design & Formen-Fluss",
            nameEn = "Visual Design & Aesthetic Flow",
            category = ProgramCategory.CREATIVITY,
            description = "Bilaterales Schweben auf 432 Hz (10,5 → 7,83 → 11,5 Hz) für räumliche Vorstellungskraft, Typografie, Fotografie und UI-Design.",
            descriptionEn = "Bilateral floating on 432 Hz (10.5 → 7.83 → 11.5 Hz) for spatial imagination, typography, photography and visual craft.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v8_cr2_1", "Blick schärfen", 7, 11.5f, 9.2f, 432f, 0.50f),
                stage("v8_cr2_2", "Bildraum-Flow", 20, 9.2f, 7.83f, 432f, 0.52f),
                stage("v8_cr2_3", "Detail-Ausarbeitung", 8, 7.83f, 11.5f, 432f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f
        ),
        BrainwavePreset(
            id = "v8_create_songwriting_ear",
            name = "Songwriting & Melodie-Gehör",
            nameEn = "Songwriting & Melodic Ear",
            category = ProgramCategory.CREATIVITY,
            description = "Harmonischer 528-Hz-Klangboden mit fließendem 8,5 → 6,2 → 10 Hz Bogen — weckt Melodien, Grooves und Klangfarben.",
            descriptionEn = "Harmonic 528 Hz resonance with a fluid 8.5 → 6.2 → 10 Hz arc — invites fresh melodies, grooves and tonal colors.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v8_cr3_1", "Klang-Empfang", 6, 10.0f, 8.2f, 528f, 0.50f),
                stage("v8_cr3_2", "Melodie-Raum", 16, 8.2f, 6.2f, 528f, 0.52f),
                stage("v8_cr3_3", "Arrangement-Klarheit", 8, 6.2f, 10.5f, 528f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 17
        ),
        BrainwavePreset(
            id = "v8_create_divergent_brainstorm",
            name = "Divergentes Brainstorming & Perspektivwechsel",
            nameEn = "Divergent Brainstorm Horizon",
            category = ProgramCategory.CREATIVITY,
            description = "Verbindet weites 6,8-Hz-Assoziations-Theta mit einem 38-Hz-Gamma-Impuls zum Verknüpfen ungewöhnlicher Ideen.",
            descriptionEn = "Pairs expansive 6.8 Hz associative theta with a crisp 38 Hz gamma window to connect unexpected ideas.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v8_cr4_1", "Denkmuster lockern", 6, 11.0f, 8.0f, 396f, 0.52f),
                stage("v8_cr4_2", "Freie Assoziation", 12, 8.0f, 6.8f, 417f, 0.54f),
                stage("v8_cr4_3", "38 Hz Ideen-Synthese", 6, 38.0f, 38.0f, 432f, 0.45f, gamma = true),
                stage("v8_cr4_4", "Konzepte festhalten", 6, 12.0f, 11.0f, 320f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.16f
        ),
        BrainwavePreset(
            id = "v8_create_sketchbook_tactile",
            name = "Skizzenbuch, Zeichnen & Handwerk",
            nameEn = "Sketchbook & Tactile Craft",
            category = ProgramCategory.CREATIVITY,
            description = "Warme monaurale 9,8–8,2 Hz Alpha-Welle ohne Kopfhörerpflicht — ideal beim Zeichnen, Malen, Modellieren oder Basteln.",
            descriptionEn = "Warm monaural 9.8–8.2 Hz alpha wave with no headphones needed — ideal for sketching, painting or hands-on craft.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v8_cr5_1", "Hand & Auge synchron", 7, 10.5f, 9.2f, 256f, 0.54f),
                stage("v8_cr5_2", "Versunkenes Gestalten", 23, 9.2f, 8.2f, 256f, 0.56f),
                stage("v8_cr5_3", "Werk betrachten", 5, 8.2f, 10.0f, 256f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.26f
        ),
        BrainwavePreset(
            id = "v8_flow_improv_playful",
            name = "Improvisation & Spielerischer Flow",
            nameEn = "Improvisation & Playful Flow",
            category = ProgramCategory.FLOW,
            description = "Lebendige bilaterale 10,5 → 12,2 → 9,8 Hz Balance — hält dich locker, reaktionsschnell und im spielerischen Moment.",
            descriptionEn = "Lively bilateral 10.5 → 12.2 → 9.8 Hz balance — keeps you loose, responsive and immersed in playful flow.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v8_fl1_1", "Auflockern", 5, 10.5f, 11.8f, 320f, 0.50f),
                stage("v8_fl1_2", "Spielerischer Fluss", 15, 11.8f, 12.2f, 340f, 0.48f),
                stage("v8_fl1_3", "Sanftes Auspendeln", 5, 12.2f, 9.8f, 288f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.20f
        ),
        BrainwavePreset(
            id = "v8_flow_latenight_studio",
            name = "Nacht-Atelier & Ruhiger Schaffens-Flow",
            nameEn = "Late-Night Studio Atmosphere",
            category = ProgramCategory.FLOW,
            description = "Sanfte 40-Minuten-Nachtsession (10 → 8,8 → 10,2 Hz) mit Sommerregen — produktiv am Abend ohne Überdrehen vor dem Schlaf.",
            descriptionEn = "A smooth 40-minute night session (10 → 8.8 → 10.2 Hz) with summer rain — productive at night without over-revving before sleep.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v8_fl2_1", "Nachtruhe-Fokus", 8, 10.8f, 9.4f, 210f, 0.52f),
                stage("v8_fl2_2", "Tiefes Atelier-Gleiten", 24, 9.4f, 8.8f, 192f, 0.54f),
                stage("v8_fl2_3", "Sanftes Abschließen", 8, 8.8f, 7.83f, 174f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.24f
        ),
        BrainwavePreset(
            id = "v8_flow_deep_craft_groove",
            name = "Meister-Handwerk & Dauer-Flow (45 Min)",
            nameEn = "Deep Craftsmanship Groove (45 Min)",
            category = ProgramCategory.FLOW,
            description = "Gleichmäßiger isochroner 11,5–13,2 Hz Tunnel-Flow für stundenfreies, konzentriertes Schaffen an anspruchsvollen Projekten.",
            descriptionEn = "Steady isochronic 11.5–13.2 Hz tunnel flow for effortless, absorbed execution on demanding creative projects.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v8_fl3_1", "Rhythmus finden", 7, 10.5f, 12.2f, 288f, 0.50f),
                stage("v8_fl3_2", "Müheloser Schaffens-Groove", 30, 12.2f, 13.2f, 300f, 0.48f),
                stage("v8_fl3_3", "Ruhiges Landen", 8, 13.2f, 10.0f, 256f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 22
        ),

        // =========================================================================
        // D. ABENDROUTINE & SCHLAFHYGIENE (8 Programme — SLEEP)
        // =========================================================================
        BrainwavePreset(
            id = "v8_sleep_30min_winddown",
            name = "30-Minuten-Abendroutine (Sanftes Runterfahren)",
            nameEn = "30-Minute Evening Wind-Down",
            category = ProgramCategory.SLEEP,
            description = "Strukturierter 30-Minuten-Übergang vom Feierabend zur Bettgehzeit: gleichmäßiges Abgleiten von 10,5 Hz bis 3,5 Hz Delta.",
            descriptionEn = "A structured 30-minute transition from evening into bedtime: smooth stepping down from 10.5 Hz to 3.5 Hz delta.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v8_sl1_1", "Abend-Ruhe einleiten", 10, 10.5f, 7.8f, 192f, 0.54f),
                stage("v8_sl1_2", "Theta-Dämmerung", 10, 7.8f, 5.0f, 174f, 0.56f),
                stage("v8_sl1_3", "Schlafbereites Delta", 10, 5.0f, 3.5f, 152f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.28f
        ),
        BrainwavePreset(
            id = "v8_sleep_racing_thoughts",
            name = "Gedankenkarussell beruhigen",
            nameEn = "Quiet Racing Thoughts",
            category = ProgramCategory.SLEEP,
            description = "Sanftes bilaterales Wiegen (12 → 6,0 → 2,8 Hz) lenkt grübelnde Gedanken sanft aus dem Kopf in ruhige Müdigkeit.",
            descriptionEn = "Gentle bilateral rocking (12 → 6.0 → 2.8 Hz) softly guides looping thoughts into quiet drowsiness.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v8_sl2_1", "Gedanken abholen", 6, 12.0f, 8.2f, 174f, 0.54f),
                stage("v8_sl2_2", "Grübeln loslassen", 12, 8.2f, 5.2f, 160f, 0.56f),
                stage("v8_sl2_3", "Stilles Einsinken", 12, 5.2f, 2.8f, 136.1f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.30f
        ),
        BrainwavePreset(
            id = "v8_sleep_dusk_tea_ritual",
            name = "Dämmerungs-Tee & Buch-Ritual",
            nameEn = "Warm Dusk Tea & Book Ritual",
            category = ProgramCategory.SLEEP,
            description = "Gemütliche monaurale 9,5 → 6,5 Hz Wärme mit Lagerfeuer — perfekt für die letzte ruhige Stunde vor dem Lichtausmachen.",
            descriptionEn = "Cozy monaural 9.5 → 6.5 Hz warmth with campfire crackle — perfect for the quiet final hour before lights out.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v8_sl3_1", "Abendwärme", 10, 9.5f, 8.0f, 174f, 0.56f),
                stage("v8_sl3_2", "Ruhige Bettschwere", 15, 8.0f, 6.5f, 164f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.32f
        ),
        BrainwavePreset(
            id = "v8_sleep_breath_478",
            name = "4-7-8 Atem-Ruhe vor dem Einschlafen",
            nameEn = "4-7-8 Pre-Sleep Breath Calm",
            category = ProgramCategory.SLEEP,
            description = "20-Minuten-Atembegleitung mit weichen isochronen Pulsen (8,5 → 4,0 → 2,2 Hz) auf 136,1 Hz — auch leise über Lautsprecher.",
            descriptionEn = "20-minute breathing companion with soft isochronic pulses (8.5 → 4.0 → 2.2 Hz) on 136.1 Hz — works softly over speakers too.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v8_sl4_1", "Langes Ausatmen", 6, 8.5f, 6.0f, 136.1f, 0.62f),
                stage("v8_sl4_2", "Tiefe Atem-Stille", 8, 6.0f, 3.8f, 136.1f, 0.64f),
                stage("v8_sl4_3", "Hinübergleiten", 6, 3.8f, 2.2f, 136.1f, 0.65f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.28f
        ),
        BrainwavePreset(
            id = "v8_sleep_delta_cradle_45",
            name = "45-Minuten-Tiefschlaf-Wiege (Delta)",
            nameEn = "45-Minute Deep Delta Night Cradle",
            category = ProgramCategory.SLEEP,
            description = "Langer, tiefwarmer Schlafbogen mit dunklem Braunrauschen bis hinab auf ruhige 1,4 Hz Delta für ungestörtes Durchschlafen.",
            descriptionEn = "A long, deeply warm sleep arc with dark brown noise descending to serene 1.4 Hz delta for uninterrupted rest.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v8_sl5_1", "Sanftes Loslassen", 10, 7.5f, 4.5f, 160f, 0.54f),
                stage("v8_sl5_2", "Tiefer Übergang", 15, 4.5f, 2.2f, 136.1f, 0.56f),
                stage("v8_sl5_3", "Stille Delta-Wiege", 20, 2.2f, 1.4f, 128f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 27
        ),
        BrainwavePreset(
            id = "v8_sleep_midnight_return",
            name = "Zurück in den Schlaf (Nacht-Reset)",
            nameEn = "Midnight Return to Sleep",
            category = ProgramCategory.SLEEP,
            description = "Wenn man nachts um 3 Uhr aufwacht: sanfter, reizfreier Wiedereinstieg ohne helles Spektrum (6,5 → 2,0 Hz) in 25 Minuten.",
            descriptionEn = "For 3 AM wake-ups: a soft, low-stimulus re-entry (6.5 → 2.0 Hz) in 25 minutes with zero bright frequencies.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v8_sl6_1", "Wachheit beruhigen", 7, 6.5f, 4.0f, 136.1f, 0.56f),
                stage("v8_sl6_2", "Wieder einschlafen", 18, 4.0f, 2.0f, 128f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.34f
        ),
        BrainwavePreset(
            id = "v8_sleep_rain_window",
            name = "Regen am Fenster — Schlaf-Refugium",
            nameEn = "Rain on the Window Sleep Sanctuary",
            category = ProgramCategory.SLEEP,
            description = "Geborgener Sommernacht-Regen kombiniert mit samtigen Hybrid-Wellen von 8 Hz bis 1,8 Hz für wohliges Einschlafen.",
            descriptionEn = "Cozy summer night rain paired with velvety hybrid waves gliding from 8 Hz to 1.8 Hz for comforting sleep onset.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v8_sl7_1", "Geborgen einkuscheln", 10, 8.0f, 5.0f, 174f, 0.56f),
                stage("v8_sl7_2", "Sanftes Eindösen", 12, 5.0f, 2.8f, 152f, 0.58f),
                stage("v8_sl7_3", "Tiefe Regennacht", 18, 2.8f, 1.8f, 136.1f, 0.60f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.32f
        ),
        BrainwavePreset(
            id = "v8_sleep_sunday_early_reset",
            name = "Sonntagabend-Schlaf-Reset (Wochenstart)",
            nameEn = "Sunday Night Early-Sleep Reset",
            category = ProgramCategory.SLEEP,
            description = "Hilft gegen Sonntags-Unruhe vor der neuen Woche: löst Gedanken an Montag bei 9 → 4,5 → 1,6 Hz in warmem Tiefen-Drone.",
            descriptionEn = "Eases Sunday-night restlessness before a new week: settles Monday thoughts at 9 → 4.5 → 1.6 Hz in a warm deep drone.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v8_sl8_1", "Woche in Frieden lassen", 8, 9.0f, 6.2f, 174f, 0.54f),
                stage("v8_sl8_2", "Tiefe Zuversicht", 12, 6.2f, 3.6f, 152f, 0.56f),
                stage("v8_sl8_3", "Erholsamer Nachtschlaf", 15, 3.6f, 1.6f, 136.1f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 12
        )
    )
}
