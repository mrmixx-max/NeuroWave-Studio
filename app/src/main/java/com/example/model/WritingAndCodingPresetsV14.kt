package com.example.model

/**
 * Vol. 14 — Schreiben & Programmieren (24 neue Mehrphasen-Programme):
 *   A. Schreiben, Autoren-Flow & Storytelling (12 Programme — Kategorie CREATIVITY)
 *   B. Programmieren, System-Architektur & Deep Coding (12 Programme — Kategorie FOCUS)
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_writing_coding_v14.rs`.
 */
object WritingAndCodingPresetsV14 {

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
        // A. SCHREIBEN, AUTOREN-FLOW & STORYTELLING — 12 PROGRAMME (CREATIVITY)
        // =========================================================================
        BrainwavePreset(
            id = "v14_write_blank_page_breaker",
            name = "Leere-Seite-Brecher · Erster Entwurf ohne Zensor",
            nameEn = "Blank-Page Breaker · Uncensored First Draft",
            category = ProgramCategory.CREATIVITY,
            description = "Schaltet den inneren Kritiker stumm: 7,83–9,5 Hz Theta-Alpha-Einstieg löst Schreibblockaden, danach trägt ein warmer 10,5-Hz-Alpha-Fluss den ersten Entwurf mühelos aufs Papier.",
            descriptionEn = "Silences the inner critic: a 7.83–9.5 Hz theta-alpha entry dissolves writer's block, then a warm 10.5 Hz alpha current carries your first draft effortlessly onto the page.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v14_bp_1", "Inneren Zensor lösen", 6, 7.83f, 9.5f, 256f, 0.52f),
                stage("v14_bp_2", "Ungefilterter Textfluss", 14, 10.0f, 11.0f, 256f, 0.50f),
                stage("v14_bp_3", "Momentum sichern", 5, 11.0f, 10.2f, 256f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 44
        ),
        BrainwavePreset(
            id = "v14_write_novel_worldbuilding",
            name = "Roman-Weltenbau & Tiefes Storytelling",
            nameEn = "Novel Worldbuilding & Deep Storytelling",
            category = ProgramCategory.CREATIVITY,
            description = "Für epische Kapitel, Weltenbau und lebendige Szenen: tiefes 6,5-Hz-Theta öffnet innere Bilder, bevor 8,5–10,5 Hz Alpha auf 432 Hz im Sternennebel-Hall den Erzählbogen trägt.",
            descriptionEn = "Crafted for immersive chapters, worldbuilding and vivid scenes: deep 6.5 Hz theta unlocks cinematic imagery before 8.5–10.5 Hz alpha on 432 Hz sustains narrative flow.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v14_nov_1", "Innere Welt öffnen", 10, 8.5f, 6.5f, 216f, 0.52f),
                stage("v14_nov_2", "Szenen-Kino (8,5 Hz)", 25, 6.8f, 9.5f, 432f, 0.50f),
                stage("v14_nov_3", "Kapitel-Anker", 10, 9.5f, 10.5f, 432f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v14_write_dialogue_voice",
            name = "Dialog-Feinschliff & Charakter-Stimmen",
            nameEn = "Dialogue Craft & Character Voices",
            category = ProgramCategory.CREATIVITY,
            description = "Schärft Sprachgefühl, Empathie und Timing: 10–12 Hz Alpha-SMR auf der 639-Hz-Herzresonanz lässt Figuren natürlich, pointiert und unverwechselbar sprechen.",
            descriptionEn = "Sharpens ear for rhythm, empathy and subtext: 10–12 Hz alpha-SMR on 639 Hz resonance helps characters speak naturally, vividly and with unmistakable voice.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v14_dlg_1", "Figuren-Empathie", 7, 9.5f, 10.5f, 319.5f, 0.50f),
                stage("v14_dlg_2", "Lebendiger Dialog-Takt", 16, 10.5f, 12.2f, 639f, 0.48f),
                stage("v14_dlg_3", "Sprachmelodie abrunden", 7, 12.2f, 10.0f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 45
        ),
        BrainwavePreset(
            id = "v14_write_essay_argument",
            name = "Essay, Sachbuch & Glasklare Argumentation",
            nameEn = "Essay, Non-Fiction & Crystal-Clear Argument",
            category = ProgramCategory.CREATIVITY,
            description = "Verbindet gedankliche Tiefe mit messerscharfer Struktur: 11 Hz These, 14,5–16 Hz klare Beweisführung auf 528 Hz unter dem Polarlicht-Hall und ruhige 12-Hz-Synthese.",
            descriptionEn = "Unites depth of thought with crisp structure: 11 Hz thesis framing, 14.5–16 Hz disciplined reasoning on 528 Hz under aurora shimmer, and a calm 12 Hz synthesis.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v14_ess_1", "These & Roter Faden", 8, 10.5f, 12.0f, 264f, 0.48f),
                stage("v14_ess_2", "Strukturierte Prosa (15 Hz)", 22, 13.5f, 15.8f, 528f, 0.45f),
                stage("v14_ess_3", "Pointe & Synthese", 10, 15.8f, 12.0f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v14_write_copywriting_hooks",
            name = "Copywriting, Hooks & Magnetische Sprache",
            nameEn = "Copywriting, Hooks & Magnetic Prose",
            category = ProgramCategory.CREATIVITY,
            description = "Für starke Headlines, Landingpages und Newsletter: 10,5 Hz Ideenfunke geht in energetische 16,5 Hz mit 40-Hz-Gamma-Impuls über — prägnant, rhythmisch, auf den Punkt.",
            descriptionEn = "Built for punchy headlines, landing pages and newsletters: a 10.5 Hz creative spark rises into crisp 16.5 Hz momentum with a 40 Hz gamma insight boost.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v14_cpy_1", "Winkel & Hook finden", 6, 10.5f, 12.5f, 370.5f, 0.48f),
                stage("v14_cpy_2", "Magnetische Sätze (40 Hz)", 13, 14.5f, 16.5f, 741f, 0.43f, gamma = true),
                stage("v14_cpy_3", "Rhythmus schärfen", 6, 16.5f, 13.0f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v14_write_poetry_lyricism",
            name = "Poesie, Metaphern & Sprach-Melodie",
            nameEn = "Poetry, Metaphor & Lyrical Cadence",
            category = ProgramCategory.CREATIVITY,
            description = "Weite assoziative Bildräume für Lyrik, Songtexte und literarische Prosa: sanftes 7,5 → 6,0-Hz-Theta am Mondlicht-Lotusteich, aufblühend in musikalische 8,8 Hz.",
            descriptionEn = "Opens rich associative imagery for poetry, lyrics and literary prose: gentle 7.5 to 6.0 Hz theta by the moonlit lotus pond blooming into lyrical 8.8 Hz cadence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v14_poe_1", "Stille & Bildraum", 8, 9.0f, 7.2f, 208.5f, 0.52f),
                stage("v14_poe_2", "Metaphern-Quelle (6 Hz)", 14, 7.2f, 6.0f, 417f, 0.52f),
                stage("v14_poe_3", "Klang & Versmaß", 8, 6.5f, 8.8f, 417f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v14_write_editing_linepolish",
            name = "Lektorat, Kürzen & Stil-Chirurgie",
            nameEn = "Line Editing, Tightening & Style Precision",
            category = ProgramCategory.CREATIVITY,
            description = "Glasklarer Korrekturblick ohne Betriebsblindheit: isochrone 14–17,5 Hz auf 528 Hz spüren Füllwörter, Brüche und schiefe Übergänge präzise auf.",
            descriptionEn = "Razor-sharp editorial focus without fatigue: isochronic 14–17.5 Hz on 528 Hz spots fluff, weak verbs and awkward transitions cleanly.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v14_ed_1", "Distanz zum Entwurf", 5, 12.0f, 14.5f, 264f, 0.48f),
                stage("v14_ed_2", "Stil-Chirurgie (17 Hz)", 20, 15.0f, 17.5f, 528f, 0.43f),
                stage("v14_ed_3", "Lesefluss-Prüfung", 5, 17.5f, 13.0f, 264f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v14_write_journal_clarity",
            name = "Morgen-Seiten & Klares Journaling (20 Min)",
            nameEn = "Morning Pages & Clear Journaling (20 Min)",
            category = ProgramCategory.CREATIVITY,
            description = "20 Minuten gedankliches Aufräumen am Morgen oder Abend: behagliche 9–11,5 Hz über warmem Vulkan-Herz-Fundament lassen Gedanken ungefiltert und klar aufs Papier fließen.",
            descriptionEn = "20 minutes of mental decluttering morning or evening: comforting 9–11.5 Hz over warm volcanic hearth depth lets honest thoughts flow cleanly onto the page.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v14_jrn_1", "Ankommen & Öffnen", 5, 8.8f, 9.8f, 174f, 0.52f),
                stage("v14_jrn_2", "Freies Schreiben", 10, 9.8f, 10.8f, 174f, 0.50f),
                stage("v14_jrn_3", "Klare Ausrichtung", 5, 10.8f, 11.8f, 261f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 50
        ),
        BrainwavePreset(
            id = "v14_write_screenplay_beats",
            name = "Drehbuch, Szenen-Bögen & Dramaturgie",
            nameEn = "Screenplay Beats, Pacing & Dramaturgy",
            category = ProgramCategory.CREATIVITY,
            description = "Für Film, Serie, Game-Narrative und Theater: 8,5 Hz visuelles Storyboard steigert sich zu straffen 13–15,5 Hz Szenen-Pacing im majestätischen Elysium-Orchesterhall.",
            descriptionEn = "Designed for film, series, game narratives and stage: 8.5 Hz visual storyboarding climbs into crisp 13–15.5 Hz scene pacing inside a grand Elysium orchestral hall.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v14_scr_1", "Visuelles Storyboard", 10, 9.5f, 8.5f, 264f, 0.50f),
                stage("v14_scr_2", "Szenen-Pacing (14 Hz)", 20, 12.0f, 15.5f, 528f, 0.46f),
                stage("v14_scr_3", "Spannungsbogen prüfen", 10, 15.5f, 10.5f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 52
        ),
        BrainwavePreset(
            id = "v14_write_technical_docs",
            name = "Technische Doku, Specs & Präzise Anleitungen",
            nameEn = "Technical Docs, Specs & Clear Guides",
            category = ProgramCategory.CREATIVITY,
            description = "Verwandelt komplexe Konzepte in kristallklare Dokumentation, RFCs und Handbücher: ruhiger 13–15,5-Hz-SMR-Takt auf 741 Hz hält Gliederung und Beispiele glasklar.",
            descriptionEn = "Turns complex systems into crystal-clear documentation, RFCs and guides: calm 13–15.5 Hz SMR cadence on 741 Hz keeps structure and examples effortless to follow.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v14_doc_1", "Struktur & Gliederung", 8, 11.5f, 13.5f, 370.5f, 0.48f),
                stage("v14_doc_2", "Präzise Formulierung", 20, 14.0f, 15.5f, 741f, 0.45f),
                stage("v14_doc_3", "Verständlichkeits-Check", 7, 15.5f, 12.5f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v14_write_sprint_1000words",
            name = "1.000-Wörter-Sprint · 30-Min-Flow-Takt",
            nameEn = "1,000-Word Sprint · 30-Min Writing Cadence",
            category = ProgramCategory.CREATIVITY,
            description = "Reiner Schreib-Schwung ohne Zurück-Taste: 4 Minuten Start-Rampe, 22 Minuten konstanter 13,5-Hz-Flow-Takt im Polarlicht-Regen und 4 Minuten sanftes Ausgleiten.",
            descriptionEn = "Pure forward writing momentum with no backspace: 4 minutes ramp-up, 22 minutes steady 13.5 Hz flow cadence under aurora shimmer, and 4 minutes smooth landing.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v14_spr_1", "Start-Beschleunigung", 4, 10.5f, 13.5f, 264f, 0.48f),
                stage("v14_spr_2", "1.000-Wörter-Flow", 22, 13.5f, 14.2f, 528f, 0.46f),
                stage("v14_spr_3", "Sanft landen", 4, 14.2f, 11.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v14_write_midnight_author",
            name = "Mitternachts-Autor · Tiefe Schreib-Trance (60 Min)",
            nameEn = "Midnight Author · Deep Writing Trance (60 Min)",
            category = ProgramCategory.CREATIVITY,
            description = "60-Minuten-Nachtsession ohne Überreizung: tiefe 174-Hz-Atlantis-Tiefsee und samtiges 8,0–10,2-Hz-Alpha halten dich stundenlang versunken und danach schlaffreundlich ruhig.",
            descriptionEn = "60-minute late-night writing immersion without overstimulation: deep 174 Hz Atlantis abyss and velvety 8.0–10.2 Hz alpha keep you absorbed yet sleep-friendly afterward.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v14_mid_1", "Nachtruhe eintauchen", 10, 10.5f, 9.0f, 174f, 0.52f),
                stage("v14_mid_2", "Samtige Schreib-Trance", 35, 9.0f, 8.2f, 174f, 0.52f),
                stage("v14_mid_3", "Szenen ausklingen lassen", 15, 8.2f, 7.5f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 42
        ),

        // =========================================================================
        // B. PROGRAMMIEREN, SYSTEM-ARCHITEKTUR & DEEP CODING — 12 PROGRAMME (FOCUS)
        // =========================================================================
        BrainwavePreset(
            id = "v14_code_deep_flow_90",
            name = "Deep-Coding-Tunnel · 90-Min-Ultradian-Flow",
            nameEn = "Deep Coding Tunnel · 90-Min Ultradian Flow",
            category = ProgramCategory.FOCUS,
            description = "Der komplette 90-Minuten-Entwicklungsblock im natürlichen Ultradian-Rhythmus: sanfter 10,5→14-Hz-Einstieg, 70 Minuten ermüdungsfreier SMR-Code-Tunnel im Äther-Regen und ruhiger Commit-Abschluss.",
            descriptionEn = "A complete 90-minute engineering block tuned to the ultradian cycle: smooth 10.5 to 14 Hz entry, 70 minutes of fatigue-free SMR code immersion in Aether Rain, and a clean commit wind-down.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v14_c90_1", "Kontext laden", 10, 10.5f, 14.0f, 370.5f, 0.48f),
                stage("v14_c90_2", "SMR-Code-Tunnel (14,5 Hz)", 35, 14.2f, 14.8f, 741f, 0.46f),
                stage("v14_c90_3", "Tiefer Umsetzungs-Flow", 35, 15.2f, 14.0f, 741f, 0.46f),
                stage("v14_c90_4", "Sauber committen", 10, 14.0f, 10.5f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v14_code_architecture_systems",
            name = "System-Architektur & Abstraktes Design",
            nameEn = "System Architecture & High-Level Design",
            category = ProgramCategory.FOCUS,
            description = "Hält große verteilte Systeme, Schnittstellen und Trade-offs mühelos im Arbeitsgedächtnis: 10,5 Hz Vogelperspektive, 14 Hz Modul-Klarheit und 16,5 Hz mit 40-Hz-Gamma-Synthese im Galaxis-Schleier.",
            descriptionEn = "Holds distributed systems, interfaces and trade-offs effortlessly in working memory: 10.5 Hz bird's-eye view, 14 Hz modular clarity and 16.5 Hz with 40 Hz gamma synthesis in Galactic Veil.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v14_arc_1", "Vogelperspektive (10,5 Hz)", 9, 10.5f, 12.0f, 213f, 0.50f),
                stage("v14_arc_2", "Schnittstellen & Datenfluss", 16, 13.5f, 15.0f, 426f, 0.46f),
                stage("v14_arc_3", "40-Hz-System-Synthese", 12, 15.5f, 16.5f, 852f, 0.44f, gamma = true),
                stage("v14_arc_4", "Gesamtbild prüfen", 8, 16.5f, 11.5f, 426f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 49
        ),
        BrainwavePreset(
            id = "v14_code_debugging_laser",
            name = "Bug-Jagd & Tiefen-Debugging (Laser-Logik)",
            nameEn = "Bug Hunt & Deep Debugging (Laser Logic)",
            category = ProgramCategory.FOCUS,
            description = "Kühler Kopf statt Frust bei hartnäckigen Bugs: 12 Hz beruhigen die Ungeduld, danach schärfen präzise 17,5 Hz auf 741 Hz die Mustererkennung für Stacktraces, Race Conditions und Edge-Cases.",
            descriptionEn = "Cool head instead of frustration on stubborn bugs: 12 Hz steadies patience, then crisp 17.5 Hz on 741 Hz sharpens pattern detection across stack traces, race conditions and edge cases.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v14_dbg_1", "Ruhe & Hypothese", 6, 11.5f, 13.5f, 370.5f, 0.48f),
                stage("v14_dbg_2", "Root-Cause-Laser (17,5 Hz)", 22, 15.5f, 17.5f, 741f, 0.42f),
                stage("v14_dbg_3", "Fix & Test verifizieren", 7, 17.5f, 13.5f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v14_code_algorithms_math",
            name = "Algorithmen, Datenstrukturen & Komplexität",
            nameEn = "Algorithms, Data Structures & Complexity",
            category = ProgramCategory.FOCUS,
            description = "Für Graphen, dynamische Programmierung, Beweise und Optimierung: 14 → 18,5 Hz Beta kombiniert mit 40-Hz-Gamma-Kohärenz im kristallklaren Omniscience-Halo.",
            descriptionEn = "Tailored for graphs, dynamic programming, proofs and optimization: 14 to 18.5 Hz beta paired with 40 Hz gamma coherence inside the ultra-clean Omniscience Halo.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v14_alg_1", "Problem zerlegen", 8, 12.5f, 15.0f, 370.5f, 0.46f),
                stage("v14_alg_2", "Formale Ableitung (40 Hz)", 27, 16.0f, 18.5f, 741f, 0.42f, gamma = true),
                stage("v14_alg_3", "Randfälle & Laufzeit", 10, 18.5f, 14.0f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v14_code_refactoring_zen",
            name = "Refactoring-Zen · Clean Code & Entflechtung",
            nameEn = "Refactoring Zen · Clean Code & Simplification",
            category = ProgramCategory.FOCUS,
            description = "Geduldiges, fehlerfreies Entwirren von Legacy-Code: gleichmäßige 13–14,5 Hz SMR über dem stillen Mondlicht-Lotusteich halten jeden kleinen Umbauschritt sicher und grün.",
            descriptionEn = "Patient, error-free untangling of legacy code: steady 13–14.5 Hz SMR over the tranquil Moonlit Lotus Pond keeps every incremental refactor calm and green.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v14_ref_1", "Bestandsaufnahme", 8, 11.0f, 13.0f, 208.5f, 0.50f),
                stage("v14_ref_2", "Clean-Code-Schrittfolge", 24, 13.0f, 14.5f, 417f, 0.48f),
                stage("v14_ref_3", "Test-Suite & Klarheit", 8, 14.5f, 12.0f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v14_code_frontend_ui_craft",
            name = "UI/UX-Engineering & Kreatives Frontend-Design",
            nameEn = "UI/UX Engineering & Creative Frontend Craft",
            category = ProgramCategory.FOCUS,
            description = "Verbindet ästhetisches Gespür mit pixelgenauer Umsetzung: 10,5 Hz Design-Intuition gleitet in 13,5–15 Hz sauberes Layout- und Komponenten-Engineering auf 432 Hz.",
            descriptionEn = "Bridges visual taste with pixel-accurate implementation: 10.5 Hz design intuition glides into 13.5–15 Hz crisp layout and component engineering on 432 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v14_ui_1", "Ästhetik & Proportion", 9, 10.2f, 11.5f, 216f, 0.50f),
                stage("v14_ui_2", "Komponenten-Handwerk", 22, 13.0f, 14.8f, 432f, 0.47f),
                stage("v14_ui_3", "Mikro-Details & Polish", 9, 14.8f, 12.5f, 432f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v14_code_review_pr_audit",
            name = "Code-Review, Security-Audit & PR-Präzision",
            nameEn = "Code Review, Security Audit & PR Precision",
            category = ProgramCategory.FOCUS,
            description = "Wacher, unbestechlicher Blick für Pull Requests, Sicherheitslücken und Datenflüsse: 25 Minuten klare isochrone 15–18 Hz ohne Ermüdung.",
            descriptionEn = "Vigilant, line-by-line attention for pull requests, security checks and invariants: 25 minutes of crisp isochronic 15–18 Hz alertness without mental drain.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v14_rev_1", "Diff-Überblick", 4, 13.0f, 15.5f, 264f, 0.46f),
                stage("v14_rev_2", "Tiefen-Audit (18 Hz)", 17, 16.0f, 18.0f, 528f, 0.42f),
                stage("v14_rev_3", "Konstruktives Feedback", 4, 18.0f, 13.5f, 264f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v14_code_night_hacker_synth",
            name = "Night-Coding · Cyberpunk-Konsole (60 Min)",
            nameEn = "Night Coding · Cyberpunk Console (60 Min)",
            category = ProgramCategory.FOCUS,
            description = "Atmosphärische Late-Night-Session im Blade-Runner-Synth-Regen: ruhiger 14–15-Hz-SMR-Tunnel hält dich konzentriert in der Konsole, ohne den Schlafrhythmus zu zerreißen.",
            descriptionEn = "Atmospheric late-night terminal session over Blade Runner rain synths: a steady 14–15 Hz SMR groove keeps you locked in without wrecking your sleep cycle.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v14_cyb_1", "Terminal hochfahren", 8, 11.5f, 14.0f, 216f, 0.48f),
                stage("v14_cyb_2", "Neon-Code-Tunnel (14,5 Hz)", 42, 14.2f, 15.0f, 432f, 0.46f),
                stage("v14_cyb_3", "Sanfter Night-Shutdown", 10, 14.5f, 10.0f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 0
        ),
        BrainwavePreset(
            id = "v14_code_rapid_prototype",
            name = "Rapid Prototyping & Hackathon-Sprint (45 Min)",
            nameEn = "Rapid Prototyping & Hackathon Sprint (45 Min)",
            category = ProgramCategory.FOCUS,
            description = "Von der Skizze zum lauffähigen Prototyp in 45 Minuten: dynamische 12 → 17,5 Hz mit 40-Hz-Gamma-Impulsen im kosmischen Sonnenwind-Orbit für hohe Umsetzungsgeschwindigkeit.",
            descriptionEn = "From rough idea to working prototype in 45 minutes: high-velocity 12 to 17.5 Hz with 40 Hz gamma sparks in Solar Wind Orbit for rapid creative execution.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v14_pro_1", "Architektur-Skizze", 8, 12.0f, 14.5f, 272.2f, 0.46f),
                stage("v14_pro_2", "Build-Sprint (17,5 Hz · 40 Hz)", 29, 15.5f, 17.5f, 544.4f, 0.42f, gamma = true),
                stage("v14_pro_3", "Demo-Finish", 8, 17.5f, 14.0f, 272.2f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 47
        ),
        BrainwavePreset(
            id = "v14_code_rust_types_compiler",
            name = "Typsystem, Compiler & Low-Level-Präzision",
            nameEn = "Type Systems, Compilers & Low-Level Precision",
            category = ProgramCategory.FOCUS,
            description = "Für Rust, C++, DSP, Lifetimes und systemnahe Architektur: unerschütterliche 15–16,5 Hz auf reinen 432-Hz-Naturton-Quinten im Astral-Schachbrett ohne geistige Anspannung.",
            descriptionEn = "Built for Rust, C++, DSP, lifetimes and systems work: rock-solid 15–16.5 Hz over pure 432 Hz just-intonation fifths in Astral Chessboard without cognitive tension.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v14_sys_1", "Invarianten setzen", 8, 12.5f, 15.0f, 216f, 0.48f),
                stage("v14_sys_2", "Präzisions-Synthese (16 Hz)", 34, 15.0f, 16.5f, 432f, 0.45f),
                stage("v14_sys_3", "Zero-Bug-Abnahme", 8, 16.5f, 13.0f, 216f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v14_code_ai_ml_research",
            name = "KI-Engineering, Prompts & Daten-Pipelines",
            nameEn = "AI Engineering, Prompts & Data Pipelines",
            category = ProgramCategory.FOCUS,
            description = "Für iteratives Experimentieren, Prompt-Design und ML-Auswertung: 11 Hz Hypothesen-Offenheit trifft auf 16,5 Hz + 40-Hz-Gamma-Musteranalyse unter dem Polarlicht-Hall.",
            descriptionEn = "Tailored for iterative experiments, prompt engineering and ML evaluation: 11 Hz open hypothesis framing meets 16.5 Hz + 40 Hz gamma pattern analysis under aurora shimmer.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v14_ai_1", "Hypothese & Prompt-Entwurf", 10, 10.8f, 12.5f, 264f, 0.48f),
                stage("v14_ai_2", "Pipeline & Eval (40 Hz)", 25, 14.5f, 16.5f, 528f, 0.44f, gamma = true),
                stage("v14_ai_3", "Erkenntnis-Synthese", 10, 16.5f, 12.5f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v14_code_shutdown_decompress",
            name = "Post-Coding-Reset · Kopf frei nach Feierabend (15 Min)",
            nameEn = "Post-Coding Reset · Mental Decompression (15 Min)",
            category = ProgramCategory.FOCUS,
            description = "Löst Bildschirm-Müdigkeit, kreisende Stacktraces und Beta-Übersteuerung nach langen Schreib- oder Coding-Tagen: sanfte Rampe von 14 Hz hinab auf 7,83 Hz Schumann-Ruhe im Mooswald.",
            descriptionEn = "Releases screen fatigue, lingering stack traces and beta overdrive after long writing or coding days: smooth glide from 14 Hz down to 7.83 Hz Schumann calm in Moss Forest.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v14_off_1", "Tabs im Kopf schließen", 4, 14.0f, 10.5f, 256f, 0.50f),
                stage("v14_off_2", "Mooswald-Entspannung", 7, 10.5f, 8.2f, 256f, 0.52f),
                stage("v14_off_3", "Schumann-Anker (7,83 Hz)", 4, 8.2f, 7.83f, 256f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 44
        )
    )
}
