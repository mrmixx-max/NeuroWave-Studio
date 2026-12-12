package com.example.model

/**
 * Vol. 13 — Schule, Studium & Prüfungs-Exzellenz (24 neue Mehrphasen-Programme):
 *   A. Schule, Hausaufgaben & Fächer-Meisterschaft (12 Programme — Kategorie LEARNING)
 *   B. Studium, Klausurenphase & Wissenschaftliches Arbeiten (12 Programme — Kategorie LEARNING)
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_school_study_v13.rs`.
 */
object SchoolAndStudyPresetsV13 {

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
        // A. SCHULE, HAUSAUFGABEN & FÄCHER-MEISTERSCHAFT — 12 PROGRAMME (LEARNING)
        // =========================================================================
        BrainwavePreset(
            id = "v13_edu_homework_starter_25",
            name = "Hausaufgaben-Start · 25-Min-Prokrastinations-Killer",
            nameEn = "Homework Kickstart · 25-Min Anti-Procrastination",
            category = ProgramCategory.LEARNING,
            description = "Überwindet den inneren Widerstand beim Anfangen: sanfter 10-Hz-Einstieg im Sommerregen, dann 15 Minuten klarer SMR/Low-Beta-Takt (14,5–16 Hz) zum zügigen Durchziehen der Aufgaben.",
            descriptionEn = "Overcomes initial resistance to getting started: gentle 10 Hz rain entry followed by 15 minutes of crisp SMR/low-beta cadence (14.5–16 Hz) to finish assignments smoothly.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v13_hw_1", "Widerstand lösen", 5, 10.0f, 13.5f, 264f, 0.50f),
                stage("v13_hw_2", "Aufgaben-Flow (15 Hz)", 15, 14.5f, 16.0f, 528f, 0.45f),
                stage("v13_hw_3", "Sauber abschließen", 5, 16.0f, 12.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v13_edu_class_focus_morning",
            name = "Morgen-Wachheit vor Schule & Vorlesung",
            nameEn = "Morning Alertness Before Class & Lecture",
            category = ProgramCategory.LEARNING,
            description = "15-Minuten-Wachmacher für den Weg zur Schule oder vor der 8-Uhr-Vorlesung: klare isochrone Rampe von 11 auf 16,5 Hz über frischem Bergwind ohne Unruhe.",
            descriptionEn = "15-minute morning primer for the commute or before an 8 a.m. lecture: crisp isochronic climb from 11 to 16.5 Hz over fresh mountain breeze without jitters.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v13_morn_1", "Sanft aufwachen", 4, 11.0f, 14.0f, 264f, 0.48f),
                stage("v13_morn_2", "Wache Aufnahmebereitschaft", 7, 14.0f, 16.5f, 528f, 0.44f),
                stage("v13_morn_3", "Ruhiger Klassen-Fokus", 4, 16.5f, 14.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v13_edu_math_formula_drill",
            name = "Mathe- & Formel-Training (Struktur-Fokus)",
            nameEn = "Math & Formula Practice (Structured Focus)",
            category = ProgramCategory.LEARNING,
            description = "Für Rechenaufgaben, Algebra, Geometrie und Analysis: ruhiger 15–18-Hz-Fokus auf 741 Hz über gleichmäßigem Rosa Rauschen hält Rechenwege sauber und fehlerfrei.",
            descriptionEn = "Built for problem sets, algebra, geometry and calculus: steady 15–18 Hz focus on 741 Hz over pink noise keeps multi-step derivations crisp and accurate.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v13_math_1", "Rechen-Einstieg", 6, 12.0f, 15.0f, 370.5f, 0.48f),
                stage("v13_math_2", "Formel-Präzision (18 Hz)", 18, 15.0f, 18.0f, 741f, 0.43f),
                stage("v13_math_3", "Kontrolle & Abgleich", 6, 18.0f, 13.5f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v13_edu_essay_writing_flow",
            name = "Aufsatz, Deutsch & Textanalyse im Fluss",
            nameEn = "Essay Writing & Text Analysis Flow",
            category = ProgramCategory.LEARNING,
            description = "Verbindet sprachliche Kreativität bei 10,5 Hz Alpha mit klarer Gliederung bei 13,5 Hz auf 432 Hz — ideal für Erörterungen, Interpretationen und flüssiges Formulieren.",
            descriptionEn = "Blends expressive phrasing at 10.5 Hz alpha with clear outlining at 13.5 Hz on 432 Hz — tailored for essays, literary analysis and smooth writing flow.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v13_ess_1", "Ideen & Gliederung", 8, 10.5f, 10.5f, 216f, 0.52f),
                stage("v13_ess_2", "Flüssiges Schreiben", 16, 11.5f, 13.5f, 432f, 0.48f),
                stage("v13_ess_3", "Stil-Feinschliff", 6, 13.5f, 11.0f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v13_edu_vocab_spaced_recall",
            name = "Vokabel-Karten & Spaced Repetition (20 Min)",
            nameEn = "Flashcards & Spaced Repetition (20 Min)",
            category = ProgramCategory.LEARNING,
            description = "20-Minuten-Takt für Karteikarten und Abfrage-Apps: offene 10-Hz-Aufnahme, aktiver 14-Hz-Abruf und ein kurzer 40-Hz-Synthese-Anker auf 528 Hz.",
            descriptionEn = "20-minute cadence for flashcards and spaced-repetition apps: receptive 10 Hz intake, active 14 Hz recall and a crisp 40 Hz consolidation anchor on 528 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v13_voc_1", "Aufnahmefenster", 5, 10.0f, 10.5f, 264f, 0.50f),
                stage("v13_voc_2", "Aktiver Abruf (14 Hz)", 10, 12.5f, 14.5f, 528f, 0.46f),
                stage("v13_voc_3", "40-Hz-Verankerung", 5, 14.0f, 12.0f, 528f, 0.44f, gamma = true)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v13_edu_foreign_language_immersion",
            name = "Fremdsprachen-Hörverstehen & Sprachgefühl",
            nameEn = "Foreign Language Listening & Fluency",
            category = ProgramCategory.LEARNING,
            description = "Weiches bilaterales 3D-Hörfeld (9,5–12 Hz) auf 432 Hz und ruhiger Meeresbrandung für fremdsprachige Texte, Hörübungen, Dialoge und natürliches Grammatikgefühl.",
            descriptionEn = "Smooth bilateral 3D field (9.5–12 Hz) on 432 Hz with calm ocean surf for foreign-language reading, listening drills, shadowing and natural grammar intuition.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v13_lng_1", "Sprach-Ohr öffnen", 6, 9.5f, 10.5f, 216f, 0.52f),
                stage("v13_lng_2", "Intuitive Sprach-Immersion", 16, 10.5f, 12.0f, 432f, 0.50f),
                stage("v13_lng_3", "Sicheres Festigen", 6, 12.0f, 10.0f, 216f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 39
        ),
        BrainwavePreset(
            id = "v13_edu_science_bio_chem_physics",
            name = "MINT-Fächer · Physik, Chemie & Biologie",
            nameEn = "STEM Subjects · Physics, Chemistry & Biology",
            category = ProgramCategory.LEARNING,
            description = "35-Minuten-Verständnisbogen für naturwissenschaftliche Zusammenhänge: verbindet ruhiges 12-Hz-Lesen mit 16-Hz-Analyse und einem 40-Hz-Vernetzungs-Block auf 741 Hz.",
            descriptionEn = "35-minute comprehension arc for natural sciences: links calm 12 Hz reading with 16 Hz analysis and a 40 Hz conceptual-linking phase on 741 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v13_sci_1", "Grundlagen erfassen", 7, 11.5f, 13.5f, 370.5f, 0.50f),
                stage("v13_sci_2", "System-Analyse (16 Hz)", 14, 14.0f, 16.5f, 741f, 0.45f),
                stage("v13_sci_3", "40-Hz-Vernetzung", 8, 16.0f, 16.0f, 741f, 0.42f, gamma = true),
                stage("v13_sci_4", "Klarer Überblick", 6, 15.0f, 13.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v13_edu_history_timeline_story",
            name = "Geschichte, Politik & Zusammenhänge merken",
            nameEn = "History, Civics & Connected Timelines",
            category = ProgramCategory.LEARNING,
            description = "Warmes Kaminfeuer und Goldener-Schnitt-Klang (414,2 Hz) bei 9–13 Hz verwandeln Jahreszahlen, Epochen und politische Ursachen in lebendige, leicht merkbare Zusammenhänge.",
            descriptionEn = "Warm crackling fire and golden-ratio resonance (414.2 Hz) at 9–13 Hz help weave dates, eras and historical causes into vivid, memorable narratives.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v13_his_1", "Epochen-Kontext", 8, 9.0f, 10.5f, 207.1f, 0.52f),
                stage("v13_his_2", "Zusammenhänge verknüpfen", 14, 10.5f, 13.0f, 414.2f, 0.50f),
                stage("v13_his_3", "Zeitstrahl sichern", 6, 13.0f, 10.5f, 207.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v13_edu_reading_comprehension",
            name = "Konzentriertes Lesen & Textverständnis",
            nameEn = "Deep Reading & Comprehension",
            category = ProgramCategory.LEARNING,
            description = "Ruhiger Schutzmantel aus warmem Braunrauschen und monauralem 12–13,5-Hz-SMR: blendet Umgebungsgeräusche beim Lesen langer Kapitel, Skripte und Fachbücher sanft aus.",
            descriptionEn = "Warm brown-noise acoustic shield with monaural 12–13.5 Hz SMR rhythm that gently masks distractions while reading long chapters, scripts and textbooks.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v13_read_1", "Leseruhe finden", 6, 10.5f, 12.0f, 174f, 0.52f),
                stage("v13_read_2", "Tiefes Textverständnis", 22, 12.0f, 13.5f, 261f, 0.50f),
                stage("v13_read_3", "Gelesenes nachklingen", 5, 13.5f, 10.5f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v13_edu_presentation_confidence",
            name = "Referat & Mündliche Prüfung · Lampenfieber-Ruhe",
            nameEn = "Presentation & Oral Exam · Calm Confidence",
            category = ProgramCategory.LEARNING,
            description = "16-Minuten-Vorbereitung vor Vorträgen oder mündlichen Prüfungen: beruhigt Herzklopfen bilateral bei 8,5 Hz und baut eine ruhige, klare Sprech-Präsenz bei 12,5 Hz auf.",
            descriptionEn = "16-minute pre-talk steadier before presentations or oral exams: calms butterflies bilaterally at 8.5 Hz and builds poised vocal presence at 12.5 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v13_pres_1", "Puls & Atem beruhigen", 6, 11.0f, 8.5f, 319.5f, 0.52f),
                stage("v13_pres_2", "Souveräne Klarheit", 6, 8.5f, 12.5f, 639f, 0.50f),
                stage("v13_pres_3", "Wache Gelassenheit", 4, 12.5f, 13.0f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v13_edu_music_art_practice",
            name = "Musik-Üben, Kunst & Kreativ-Fächer",
            nameEn = "Music Practice, Art & Creative Subjects",
            category = ProgramCategory.LEARNING,
            description = "Fließende Alpha-Theta-Balance (9,5 → 7,83 → 11 Hz) mit sanfter Äther-Harfe auf 639 Hz — fördert ruhige Hand-Auge-Koordination beim Üben, Zeichnen und Gestalten.",
            descriptionEn = "Fluid alpha-theta balance (9.5 to 7.83 to 11 Hz) with gentle aether harp on 639 Hz — supports calm motor-sensory flow during instrument drills, sketching and design.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v13_art_1", "Feinmotorik entspannen", 6, 10.5f, 9.0f, 319.5f, 0.52f),
                stage("v13_art_2", "Kreativer Übe-Flow", 14, 9.0f, 7.83f, 639f, 0.50f),
                stage("v13_art_3", "Präziser Abschluss", 6, 7.83f, 11.0f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v13_edu_after_school_reset",
            name = "Nach-der-Schule-Reset · Kopf freimachen (15 Min)",
            nameEn = "After-School Reset · Clear Mental Fatigue (15 Min)",
            category = ProgramCategory.LEARNING,
            description = "Kurze Erholungspause nach dem Unterricht oder langen Vorlesungen: entlastet den vollen Kopf über 6,5-Hz-Theta im Waldwind und bringt frische 11,5-Hz-Klarheit für den Nachmittag.",
            descriptionEn = "Short mental refresh after school or long lectures: clears cognitive overload in 6.5 Hz theta with forest breeze and lifts back to crisp 11.5 Hz afternoon clarity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v13_rst_1", "Eindrücke loslassen", 5, 11.0f, 7.83f, 250.56f, 0.52f),
                stage("v13_rst_2", "Kurze Tiefen-Entlastung", 6, 7.83f, 6.5f, 125.28f, 0.54f),
                stage("v13_rst_3", "Frischer Neustart", 4, 6.5f, 11.5f, 250.56f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 28
        ),

        // =========================================================================
        // B. STUDIUM, KLAUSURENPHASE & WISSENSCHAFT — 12 PROGRAMME (LEARNING)
        // =========================================================================
        BrainwavePreset(
            id = "v13_uni_lecture_notes_synthesis",
            name = "Vorlesung Nachbereiten & Skript-Synthese",
            nameEn = "Lecture Review & Notes Synthesis",
            category = ProgramCategory.LEARNING,
            description = "30-Minuten-Strukturblock nach der Vorlesung: ordnet Mitschriften und Folien bei 14 Hz, verknüpft Kernthesen mit einem 40-Hz-Synthese-Impuls und schließt klar bei 12 Hz.",
            descriptionEn = "30-minute post-lecture consolidation block: organizes slides and notes at 14 Hz, links core concepts with a 40 Hz synthesis window and seals cleanly at 12 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v13_lec_1", "Mitschriften ordnen", 10, 12.0f, 14.0f, 370.5f, 0.48f),
                stage("v13_lec_2", "Kernthesen-Synthese", 12, 14.5f, 15.5f, 741f, 0.44f, gamma = true),
                stage("v13_lec_3", "Zusammenfassung sichern", 8, 15.0f, 12.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v13_uni_thesis_bachelor_master",
            name = "Bachelor-, Masterarbeit & Hausarbeit (50 Min)",
            nameEn = "Bachelor, Master Thesis & Term Paper (50 Min)",
            category = ProgramCategory.LEARNING,
            description = "Ermüdungsfreier 50-Minuten-Schreibblock für wissenschaftliche Arbeiten: monaurale 14-Hz-SMR-Ausdauer im sanften Regen hält Argumentation, Zitate und roten Faden konsistent.",
            descriptionEn = "Fatigue-free 50-minute academic writing session: steady monaural 14 Hz SMR cadence in soft rain keeps argumentation, citations and structure cohesive.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v13_ths_1", "Einstieg ins Kapitel", 8, 11.0f, 13.5f, 264f, 0.50f),
                stage("v13_ths_2", "Wissenschaftlicher Schreibfluss", 34, 13.5f, 14.8f, 528f, 0.48f),
                stage("v13_ths_3", "Quellen & Feinschliff", 8, 14.8f, 12.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v13_uni_literature_research_scan",
            name = "Literaturrecherche, Papers & Quellen-Scan",
            nameEn = "Literature Review, Papers & Source Scanning",
            category = ProgramCategory.LEARNING,
            description = "Klare isochrone Wachheit bei 15–17,5 Hz auf kristallinen 741 Hz zum zügigen Sichten von Fachartikeln, Abstracts, Studien und Literaturverzeichnissen.",
            descriptionEn = "Crisp isochronic alertness at 15–17.5 Hz on crystalline 741 Hz for brisk scanning of academic papers, abstracts, studies and reference lists.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v13_lit_1", "Fokus schärfen", 5, 12.5f, 15.0f, 370.5f, 0.48f),
                stage("v13_lit_2", "Paper- & Quellen-Scan", 18, 15.0f, 17.5f, 741f, 0.44f),
                stage("v13_lit_3", "Exzerpte sichern", 7, 17.5f, 13.5f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 37
        ),
        BrainwavePreset(
            id = "v13_uni_abitur_exam_marathon",
            name = "Abitur- & Klausuren-Marathon (60 Min Ausdauer)",
            nameEn = "Finals & Abitur Exam Marathon (60-Min Endurance)",
            category = ProgramCategory.LEARNING,
            description = "Ausdauer-Protokoll für intensive Prüfungsphasen: zwei klare 22-Minuten-Lernblöcke (14,5–16 Hz) getrennt durch ein kurzes 6-Minuten-Alpha-Durchatmen (9,5 Hz) gegen mentale Erschöpfung.",
            descriptionEn = "Endurance protocol for intensive exam weeks: two crisp 22-minute study blocks (14.5–16 Hz) separated by a 6-minute 9.5 Hz alpha breather to prevent mental burnout.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v13_mar_1", "Warm-up & Plan", 5, 11.0f, 14.0f, 174f, 0.50f),
                stage("v13_mar_2", "Lernblock I (15,5 Hz)", 22, 14.5f, 16.0f, 348f, 0.45f),
                stage("v13_mar_3", "Alpha-Mikropause (9,5 Hz)", 6, 15.0f, 9.5f, 174f, 0.54f),
                stage("v13_mar_4", "Lernblock II (15,5 Hz)", 22, 13.5f, 16.0f, 348f, 0.45f),
                stage("v13_mar_5", "Ruhige Sicherung", 5, 15.0f, 12.0f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 7
        ),
        BrainwavePreset(
            id = "v13_uni_law_medicine_memorize",
            name = "Jura, Medizin & Fakten-Fundament (Loci-Tiefe)",
            nameEn = "Law, Medicine & Heavy Fact Mastery (Loci Depth)",
            category = ProgramCategory.LEARNING,
            description = "Speziell für dichte Fachbegriffe, Paragraphen, Anatomie und Prüfungsschemata: tiefes 7,83-Hz-Einprägen, 40-Hz-Struktur-Bindung auf 528 Hz und ruhiger 13,5-Hz-Abruf.",
            descriptionEn = "Crafted for dense terminology, statutes, anatomy and exam frameworks: deep 7.83 Hz encoding, 40 Hz structural binding on 528 Hz and steady 13.5 Hz recall.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v13_med_1", "Tiefe Aufnahme (7,83 Hz)", 10, 10.5f, 7.83f, 264f, 0.52f),
                stage("v13_med_2", "40-Hz-Fakten-Bindung", 12, 7.83f, 10.0f, 528f, 0.44f, gamma = true),
                stage("v13_med_3", "Strukturierter Abruf", 10, 12.5f, 14.0f, 264f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v13_uni_cs_algorithms_lab",
            name = "Informatik, Algorithmen & Debugging-Tunnel",
            nameEn = "Computer Science, Algorithms & Debugging Tunnel",
            category = ProgramCategory.LEARNING,
            description = "45-Minuten-Tiefentunnel für Übungsblätter, Datenstrukturen und Code-Projekte: präzise isochrone 15–18-Hz-Pulse über Cyberpunk-Fläche mit 40-Hz-Review-Phase.",
            descriptionEn = "45-minute deep tunnel for algorithms, data structures and coding assignments: crisp isochronic 15–18 Hz pulses over cyberpunk pad with a 40 Hz debug-review phase.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v13_cs_1", "Kontext laden", 6, 12.0f, 15.0f, 370.5f, 0.48f),
                stage("v13_cs_2", "Algorithmen-Tiefe (17,5 Hz)", 24, 15.0f, 17.5f, 741f, 0.42f),
                stage("v13_cs_3", "40-Hz-Trace & Review", 9, 17.5f, 16.0f, 741f, 0.42f, gamma = true),
                stage("v13_cs_4", "Sauberer Abschluss", 6, 16.0f, 13.5f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v13_uni_statistics_data_clarity",
            name = "Statistik, BWL & Daten-Auswertung",
            nameEn = "Statistics, Economics & Quantitative Analysis",
            category = ProgramCategory.LEARNING,
            description = "Gleichmäßige monaurale 15,5-Hz-Konzentration über Rosa Rauschen und 528 Hz für Statistik, Ökonometrie, Bilanzierung, Tabellen und empirische Auswertungen.",
            descriptionEn = "Steady monaural 15.5 Hz precision over pink noise and 528 Hz for statistics, econometrics, accounting, spreadsheets and empirical data analysis.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v13_sta_1", "Zahlen-Ordnung", 6, 12.0f, 14.5f, 264f, 0.50f),
                stage("v13_sta_2", "Quantitative Präzision", 20, 14.5f, 16.0f, 528f, 0.46f),
                stage("v13_sta_3", "Ergebnisse prüfen", 6, 16.0f, 13.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 38
        ),
        BrainwavePreset(
            id = "v13_uni_library_focus_bubble",
            name = "Bibliotheks-Schutzblase · Störungsfrei Lernen",
            nameEn = "Library Focus Bubble · Distraction-Free Study",
            category = ProgramCategory.LEARNING,
            description = "Akustischer Ruhe-Kokon für Bibliothek, Hörsaal-Foyer oder WG: tiefes Braunrauschen und stabiles 13,5-Hz-SMR blenden Stimmengewirr zuverlässig aus.",
            descriptionEn = "Acoustic focus cocoon for libraries, campus lounges or shared flats: warm brown noise paired with steady 13.5 Hz SMR gently shields out surrounding chatter.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v13_lib_1", "Geräusche ausblenden", 5, 11.0f, 13.0f, 174f, 0.52f),
                stage("v13_lib_2", "Ruhige Lernblase (13,5 Hz)", 30, 13.0f, 14.0f, 261f, 0.50f),
                stage("v13_lib_3", "Sanftes Auftauchen", 5, 14.0f, 11.5f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v13_uni_exam_eve_calm_lock",
            name = "Abend vor der Prüfung · Gelerntes Sanft Festigen",
            nameEn = "Night Before the Exam · Gentle Memory Lock",
            category = ProgramCategory.LEARNING,
            description = "Stoppt abendliches Grübeln vor der Klausur: gleitet in sanfter Meeresbrandung über 7,83 Hz und 4,5 Hz bis in erholsames 2,5-Hz-Delta für ruhigen Schlaf vor dem Prüfungstag.",
            descriptionEn = "Quiets pre-exam evening overthinking: glides in calm ocean surf through 7.83 Hz and 4.5 Hz down to restful 2.5 Hz delta for restorative sleep before exam day.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v13_eve_1", "Lernstoff abschließen", 7, 10.0f, 7.83f, 272.2f, 0.52f),
                stage("v13_eve_2", "Ruhige Konsolidierung", 10, 7.83f, 4.5f, 136.1f, 0.54f),
                stage("v13_eve_3", "Erholsame Nachtruhe", 13, 4.5f, 2.5f, 136.1f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 27
        ),
        BrainwavePreset(
            id = "v13_uni_exam_morning_prime",
            name = "Prüfungsmorgen · 12-Min-Klarheits-Aktivierung",
            nameEn = "Exam Morning · 12-Min Clarity Activation",
            category = ProgramCategory.LEARNING,
            description = "Kompakter 12-Minuten-Start direkt vor dem Prüfungsraum: ruhige 10,5-Hz-Sammlung, klare 14,5-Hz-Abrufbereitschaft auf 528 Hz und gelassene 13-Hz-Stabilität.",
            descriptionEn = "Compact 12-minute primer right before stepping into the exam room: calm 10.5 Hz centering, crisp 14.5 Hz recall readiness on 528 Hz and composed 13 Hz steadiness.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v13_em_1", "Ruhig sammeln", 4, 10.5f, 12.0f, 264f, 0.50f),
                stage("v13_em_2", "Klare Abrufbereitschaft", 5, 12.0f, 14.5f, 528f, 0.46f),
                stage("v13_em_3", "Sichere Gelassenheit", 3, 14.5f, 13.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v13_uni_colloquium_defense_poise",
            name = "Kolloquium, Verteidigung & Seminar-Souveränität",
            nameEn = "Thesis Defense, Colloquium & Seminar Poise",
            category = ProgramCategory.LEARNING,
            description = "Bereitet auf Rückfragen in Verteidigungen, Kolloquien und Seminaren vor: bilaterale Ruhe bei 10 Hz kombiniert mit schlagfertiger 15-Hz-Klarheit auf warmen 174/261 Hz.",
            descriptionEn = "Prepares you for tough Q&A in thesis defenses, colloquiums and seminars: bilateral 10 Hz composure paired with agile 15 Hz clarity on warm 174/261 Hz tones.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v13_col_1", "Innere Standfestigkeit", 6, 11.0f, 10.0f, 174f, 0.52f),
                stage("v13_col_2", "Wache Argumentations-Schärfe", 8, 10.0f, 15.0f, 261f, 0.48f),
                stage("v13_col_3", "Souveräne Ruhe", 6, 15.0f, 12.0f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 13
        ),
        BrainwavePreset(
            id = "v13_uni_study_break_recharge",
            name = "Lernpausen-Power-Recharge (10 Min Theta-Reset)",
            nameEn = "Study Break Power Recharge (10-Min Theta Reset)",
            category = ProgramCategory.LEARNING,
            description = "Optimal zwischen zwei Lernblöcken: kurzes Eintauchen in 6,5-Hz-Theta mit Tempel-Klangschalen auf 285 Hz gibt dem Gedächtnis Raum und hebt wach auf 12,5 Hz zurück.",
            descriptionEn = "Ideal between study blocks: a brief dip into 6.5 Hz theta with temple singing bowls on 285 Hz gives memory breathing room before rising cleanly to 12.5 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v13_brk_1", "Augen schließen & lösen", 3, 11.0f, 7.5f, 285f, 0.52f),
                stage("v13_brk_2", "Theta-Kurzregeneration", 4, 7.5f, 6.5f, 285f, 0.54f),
                stage("v13_brk_3", "Wach zurück zum Schreibtisch", 3, 6.5f, 12.5f, 285f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 29
        )
    )
}
