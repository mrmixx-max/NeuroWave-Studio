package com.example.model

/**
 * Vol. 18 — Advanced Studio, Lab, Advisory & Clinical Specialists (32 neue Mehrphasen-Programme):
 *   A. Audio, Film, Design & Fotografie (6 — FLOW 3, CREATIVITY 3)
 *   B. Engineering, Science & Security Labs (6 — FOCUS 3, COGNITION 3)
 *   C. Advisory, Diplomatie & Medien (6 — EXECUTIVE 3, LEADERSHIP 3)
 *   D. Mobilität, Augen-Pause & Körper-Reset (6 — ENERGY 2, EQUILIBRIUM 2, HEALTH 2)
 *   E. Praxis, Coaching & Abgrenzung (4 — THERAPIE 4)
 *   F. Reiseschlaf & Fachtransfer (4 — SLEEP 2, LEARNING 2)
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_specialist_v18.rs`.
 */
object SpecialistPresetsV18 {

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
        // A. AUDIO, FILM, DESIGN & FOTOGRAFIE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v18_sp_mastering_ohren_reset",
            name = "Audio-Mastering & Hör-Kalibrierung",
            nameEn = "Audio Mastering & Ear Calibration",
            category = ProgramCategory.FLOW,
            description = "Entlastet ermüdete Ohren und schärft räumliches Auflösungsvermögen: reine 432-Hz-Naturton-Ruhe (Astral-Schachbrett) mit sanften 9,5 → 12,8 Hz Alpha-SMR-Wellen für feinste Transienten und Balance.",
            descriptionEn = "Refreshes fatigued ears and refines spatial perception: pure 432 Hz just-intonation balance (Astral Chessboard) with smooth 9.5 to 12.8 Hz alpha-SMR for crisp transient judgment.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_mr_1", "Gehör-Ermüdung lösen", 6, 12.0f, 9.5f, 216f, 0.52f),
                stage("v18_mr_2", "Räumliches Hören (11,5 Hz)", 11, 9.5f, 11.5f, 432f, 0.48f),
                stage("v18_mr_3", "Präzise Referenz-Ruhe", 5, 11.5f, 12.8f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.NONE,
            defaultCrossfade = 0.08f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v18_sp_color_grading_blick",
            name = "Color Grading & Farbwahrnehmung",
            nameEn = "Color Grading & Visual Nuance",
            category = ProgramCategory.FLOW,
            description = "Für lange Sessions an kalibrierten Monitoren: ruhiges, klares 11 → 13,5 Hz Alpha-SMR unter sanftem Polarlicht (528 Hz) erhält feinste Kontrast- und Hautton-Sensibilität.",
            descriptionEn = "Tailored for long sessions at calibrated grading monitors: steady 11 to 13.5 Hz alpha-SMR beneath subtle Aurora Borealis (528 Hz) preserves delicate contrast and skin-tone judgment.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_cg_1", "Blick beruhigen", 6, 12.5f, 11.0f, 264f, 0.50f),
                stage("v18_cg_2", "Farb-Präzision (12,8 Hz)", 16, 11.0f, 13.0f, 528f, 0.48f),
                stage("v18_cg_3", "Neutrale Kontrolle", 6, 13.0f, 12.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v18_sp_regie_schnitt_rhythmus",
            name = "Filmschnitt, Timing & Dramaturgie-Flow",
            nameEn = "Film Editing, Pacing & Narrative Flow",
            category = ProgramCategory.FLOW,
            description = "Verbindet taktsicheres Pacing mit emotionaler Intuition: bilaterale 10 → 13,5 Hz über dem Akasha-Archiv (528 Hz) hält Schnittgefühl und Spannungsbogen mühelos im Fluss.",
            descriptionEn = "Merges rhythmic timing with emotional intuition: bilateral 10 to 13.5 Hz atop Akasha Archive (528 Hz) keeps cuts, pacing and story arc effortlessly in flow.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v18_rs_1", "Rohmaterial sichten", 7, 11.5f, 10.0f, 264f, 0.50f),
                stage("v18_rs_2", "Schnitt-Rhythmus (12,5 Hz)", 20, 10.0f, 13.5f, 528f, 0.47f),
                stage("v18_rs_3", "Gesamtbogen prüfen", 8, 13.5f, 11.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v18_sp_komposition_melodie_theta",
            name = "Musik-Komposition & Melodische Intuition",
            nameEn = "Music Composition & Melodic Intuition",
            category = ProgramCategory.CREATIVITY,
            description = "Öffnet Raum für frische Harmonien und Motive: schwebender Sternennebel Lydian (432 Hz) trägt dich von 9,5 Hz Alpha tief in offenes 6,8-Hz-Theta und zurück in klare Notation.",
            descriptionEn = "Opens fresh space for harmonies and motifs: floating Nebula Lydian (432 Hz) carries you from 9.5 Hz alpha into open 6.8 Hz theta and back to crisp arrangement clarity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_km_1", "Innere Stille öffnen", 6, 9.5f, 7.5f, 216f, 0.50f),
                stage("v18_km_2", "Melodie-Quell (6,8 Hz)", 18, 7.5f, 6.8f, 432f, 0.48f),
                stage("v18_km_3", "Arrangement-Klarheit", 8, 6.8f, 10.8f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v18_sp_architektur_raumgefuehl",
            name = "Raumgestaltung & Licht-Konzeption",
            nameEn = "Spatial Design & Lighting Concept",
            category = ProgramCategory.CREATIVITY,
            description = "Stärkt räumliche Vorstellungskraft für Architektur und Interior: Phi-Synchronizität (414,2 Hz) begleitet bilaterale 8 → 11,5 Hz Alpha-Theta-Integration.",
            descriptionEn = "Sharpens spatial visualization for architecture and interiors: golden-ratio Phi Synchronicity (414.2 Hz) guides bilateral 8 to 11.5 Hz alpha-theta synthesis.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v18_ar_1", "Proportionen spüren", 7, 10.0f, 8.0f, 207.1f, 0.50f),
                stage("v18_ar_2", "Raum-Vision (9,2 Hz)", 16, 8.0f, 9.8f, 414.2f, 0.48f),
                stage("v18_ar_3", "Planungs-Schärfe", 7, 9.8f, 11.5f, 207.1f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v18_sp_fotografie_blickwinkel",
            name = "Visuelle Komposition & Fotografen-Auge",
            nameEn = "Visual Composition & Photographer's Eye",
            category = ProgramCategory.CREATIVITY,
            description = "Verfeinert Präsenz für Licht, Bildaufbau und den richtigen Augenblick: ruhiges Alpha (8,8 → 11 Hz) am Lotus-Teich (417 Hz) lässt Bildideen mühelos entstehen.",
            descriptionEn = "Refines awareness for light, framing and decisive moments: steady alpha (8.8 to 11 Hz) beside Moonlit Lotus Pond (417 Hz) unlocks calm visual perception.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_fb_1", "Sehen entschleunigen", 5, 10.5f, 8.8f, 208.5f, 0.50f),
                stage("v18_fb_2", "Bildraum-Ruhe (9,5 Hz)", 14, 8.8f, 9.8f, 417f, 0.48f),
                stage("v18_fb_3", "Wache Selektion", 6, 9.8f, 11.0f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 48
        ),

        // =========================================================================
        // B. ENGINEERING, SCIENCE & SECURITY LABS — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v18_sp_cyber_incident_analyse",
            name = "Security-Analyse & Forensik-Schärfe",
            nameEn = "Security Analysis & Forensics Precision",
            category = ProgramCategory.FOCUS,
            description = "Kühle, hochkonzentrierte Mustererkennung bei Logs und Anomalien: präzise isochrone 13,5 → 16,5 Hz Beta-Pulse mit 40-Hz-Gamma-Overlay auf Diamant-Logos (741 Hz).",
            descriptionEn = "Cool, high-precision pattern detection across logs and anomalies: crisp isochronic 13.5 to 16.5 Hz beta pulses with 40 Hz gamma shimmer on Diamond Logos (741 Hz).",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v18_ci_1", "Lage erfassen", 6, 12.5f, 14.0f, 370.5f, 0.46f),
                stage("v18_ci_2", "Forensik-Fokus (40 Hz)", 22, 14.0f, 16.5f, 741f, 0.42f, gamma = true),
                stage("v18_ci_3", "Saubere Verifikation", 7, 16.5f, 12.8f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v18_sp_mathe_beweisfuehrung",
            name = "Mathematische Beweisführung & Strenge",
            nameEn = "Mathematical Proof & Formal Rigor",
            category = ProgramCategory.COGNITION,
            description = "Für tiefe Abstraktion und mehrstufige Ableitungen: ruhige 12,5 → 15,5 Hz mit 40-Hz-Gamma-Bindung über dem Astral-Schachbrett (432 Hz) fördert lückenlose Logik.",
            descriptionEn = "Built for deep abstraction and multi-step derivations: calm 12.5 to 15.5 Hz with 40 Hz gamma binding over Astral Chessboard (432 Hz) nurtures airtight logic.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v18_mb_1", "Annahmen schärfen", 7, 11.0f, 13.0f, 216f, 0.48f),
                stage("v18_mb_2", "Beweis-Kette (40 Hz)", 25, 13.0f, 15.5f, 432f, 0.44f, gamma = true),
                stage("v18_mb_3", "Rückprüfung", 8, 15.5f, 12.0f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v18_sp_hardware_labor_praezision",
            name = "Elektronik- & Labor-Präzision",
            nameEn = "Electronics & Lab Bench Precision",
            category = ProgramCategory.FOCUS,
            description = "Ruhige Hände und akkurate Messprotokolle: konstantes Monaural-SMR (12,5–14 Hz) über dem kühlen Schwert der Klarheit (528 Hz) minimiert Flüchtigkeitsfehler.",
            descriptionEn = "Steady hands and meticulous lab protocols: balanced monaural SMR (12.5 to 14 Hz) over Sword of Clarity (528 Hz) minimizes slips and oversight errors.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v18_hl_1", "Feinmotorik eichen", 5, 11.5f, 12.8f, 264f, 0.50f),
                stage("v18_hl_2", "Labor-Plateau (13,8 Hz)", 20, 12.8f, 14.0f, 264f, 0.48f),
                stage("v18_hl_3", "Messwerte sichern", 5, 14.0f, 11.8f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v18_sp_ki_modell_evaluation",
            name = "ML-Evaluierung & Hypothesen-Test",
            nameEn = "ML Evaluation & Hypothesis Testing",
            category = ProgramCategory.COGNITION,
            description = "Strukturiertes Denken über Metriken, Ablationsstudien und Fehlerfälle: Omniscience-Halo (741 Hz) mit ruhigem 13 → 15,2 Hz Beta-Plateau und klarem 40-Hz-Akzent.",
            descriptionEn = "Structured reasoning across metrics, ablations and edge cases: Omniscience Halo (741 Hz) paired with a smooth 13 to 15.2 Hz beta plateau and crisp 40 Hz lift.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v18_km_e1", "Metriken ordnen", 6, 11.8f, 13.5f, 370.5f, 0.48f),
                stage("v18_km_e2", "Fehleranalyse (40 Hz)", 21, 13.5f, 15.2f, 741f, 0.44f, gamma = true),
                stage("v18_km_e3", "Nächster Versuch", 8, 15.2f, 12.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v18_sp_technische_doku_klar",
            name = "Technische Spezifikation & Klarheit",
            nameEn = "Technical Specs & Clear Documentation",
            category = ProgramCategory.FOCUS,
            description = "Verwandelt komplexe Konzepte in eindeutige Sprache: ruhiges 12 → 13,8 Hz Alpha-SMR im kühlen Äther-Regen (741 Hz) sorgt für klare Gliederung ohne Ermüdung.",
            descriptionEn = "Translates dense architecture into unmistakable prose: poised 12 to 13.8 Hz alpha-SMR in crisp Aether Rain (741 Hz) supports clean structure without fatigue.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_td_1", "Gliederung klären", 5, 11.0f, 12.2f, 370.5f, 0.50f),
                stage("v18_td_2", "Präzisions-Schreiben", 20, 12.2f, 13.8f, 370.5f, 0.48f),
                stage("v18_td_3", "Lesbarkeits-Check", 5, 13.8f, 11.5f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v18_sp_system_debugging_ruhig",
            name = "Tiefe Fehlersuche & Logik-Geduld",
            nameEn = "Deep Debugging & Patient Logic",
            category = ProgramCategory.COGNITION,
            description = "Löst tunnelartiges Festsitzen bei hartnäckigen Bugs: kurze 9,2-Hz-Weitsicht-Phase, dann konzentriertes 13,5–15 Hz Aufspüren über der Diamant-Bastion (174 Hz).",
            descriptionEn = "Breaks tunnel vision on stubborn bugs: opens with a 9.2 Hz perspective step before settling into patient 13.5 to 15 Hz root-cause tracing on Diamond Bastion (174 Hz).",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v18_sd_1", "Tunnel lösen (9,2 Hz)", 6, 12.5f, 9.2f, 174f, 0.50f),
                stage("v18_sd_2", "Ursachen-Spur (14,5 Hz)", 20, 9.2f, 14.5f, 174f, 0.46f),
                stage("v18_sd_3", "Fix absichern", 6, 14.5f, 12.0f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 8
        ),

        // =========================================================================
        // C. ADVISORY, DIPLOMATIE & MEDIEN — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v18_sp_investoren_qa_souveraen",
            name = "Investoren-Q&A & Schlagfertigkeit",
            nameEn = "Investor Q&A & Sharp Composure",
            category = ProgramCategory.EXECUTIVE,
            description = "Bereitet souverän auf kritische Rückfragen vor: 10,5 → 14,5 Hz SMR-Beta mit kurzem 40-Hz-Wachheitsimpuls auf Aura Solaris (528 Hz) verbindet Ruhe mit präziser Antwortkraft.",
            descriptionEn = "Prepares you smoothly for probing investor questions: 10.5 to 14.5 Hz SMR-beta accented with a 40 Hz clarity spark on Aura Solaris (528 Hz) blends calm with crisp recall.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v18_iq_1", "Nervosität abbauen", 5, 13.0f, 10.5f, 264f, 0.50f),
                stage("v18_iq_2", "Scharfe Präsenz (14,5 Hz)", 10, 10.5f, 14.5f, 528f, 0.44f, gamma = true),
                stage("v18_iq_3", "Souveräne Haltung", 5, 14.5f, 12.5f, 264f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v18_sp_ma_due_diligence",
            name = "Due Diligence & Strategisches Abwägen",
            nameEn = "Due Diligence & Strategic Judgment",
            category = ProgramCategory.EXECUTIVE,
            description = "Langatmige Konzentration für Verträge, Risiken und Bewertungen: Imperial-Samt (174 Hz) und stabiles Monaural-Beta (12,5–14,5 Hz) ohne emotionale Übersteuerung.",
            descriptionEn = "Sustained composure across deals, risks and valuations: Imperial Velvet (174 Hz) paired with steady monaural beta (12.5 to 14.5 Hz) keeps judgment crisp and neutral.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v18_dd_1", "Neutralität herstellen", 6, 11.5f, 12.5f, 174f, 0.50f),
                stage("v18_dd_2", "Tiefen-Prüfung (14,2 Hz)", 26, 12.5f, 14.5f, 174f, 0.48f),
                stage("v18_dd_3", "Gesamturteil", 8, 14.5f, 11.8f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 13
        ),
        BrainwavePreset(
            id = "v18_sp_interview_podcast_pr",
            name = "Medien-Interview & Ruhige Präsenz",
            nameEn = "Media Interview & Calm Authority",
            category = ProgramCategory.EXECUTIVE,
            description = "18 Minuten vor Kamera oder Mikrofon: warme 639-Hz-Stimmresonanz (Venus-Diplomatie) mit lockeren 10 → 12,8 Hz für klare Sätze und sympathische Autorität.",
            descriptionEn = "Eighteen minutes before camera or mic: warm 639 Hz vocal resonance (Venus Diplomacy) with easy 10 to 12.8 Hz poise for concise phrasing and grounded authority.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v18_ip_1", "Stimme & Kiefer lösen", 5, 12.0f, 10.0f, 319.5f, 0.50f),
                stage("v18_ip_2", "Warm & präsent (11,5 Hz)", 8, 10.0f, 11.8f, 319.5f, 0.48f),
                stage("v18_ip_3", "On-Air-Bereitschaft", 5, 11.8f, 12.8f, 319.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v18_sp_mediation_konfliktloesung",
            name = "Mediation & Neutrale Konfliktlösung",
            nameEn = "Mediation & Neutral Conflict Resolution",
            category = ProgramCategory.LEADERSHIP,
            description = "Hält dich als vermittelnde Person allparteilich und ruhig: bilaterale 9,2 → 10,8 Hz Alpha-Schwingung über Genesis-Harfe (639 Hz) stärkt besonnene Klarheit.",
            descriptionEn = "Supports balanced, non-reactive mediation: bilateral 9.2 to 10.8 Hz alpha over Genesis Harp (639 Hz) steadies tone, fairness and composed listening.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v18_mk_1", "Parteilichkeit loslassen", 6, 11.5f, 9.2f, 319.5f, 0.52f),
                stage("v18_mk_2", "Neutrale Weite (10 Hz)", 14, 9.2f, 10.2f, 319.5f, 0.50f),
                stage("v18_mk_3", "Lösungsorientiert (11 Hz)", 6, 10.2f, 11.0f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v18_sp_mentoring_tiefes_zuhoeren",
            name = "Executive Mentoring & Tiefes Zuhören",
            nameEn = "Executive Mentoring & Deep Listening",
            category = ProgramCategory.LEADERSHIP,
            description = "Schaltet inneren Lärm vor Coaching- und Mentoring-Gesprächen ab: 9,8 → 8,5 → 10,5 Hz Alpha im Fülle-Tempel (528 Hz) schafft Raum für kluge Fragen.",
            descriptionEn = "Quiets inner chatter before coaching or mentoring talks: 9.8 to 8.5 to 10.5 Hz alpha inside Temple of Abundance (528 Hz) creates space for sharp, generous questions.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_mz_1", "Eigene Agenda parken", 6, 11.5f, 9.8f, 264f, 0.50f),
                stage("v18_mz_2", "Offenes Zuhören (8,5 Hz)", 12, 9.8f, 8.5f, 264f, 0.52f),
                stage("v18_mz_3", "Klare Impulse (10,5 Hz)", 6, 8.5f, 10.5f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 23
        ),
        BrainwavePreset(
            id = "v18_sp_change_kommunikation",
            name = "Change-Kommunikation & Vertrauensaufbau",
            nameEn = "Change Leadership & Trust Building",
            category = ProgramCategory.LEADERSHIP,
            description = "Verbindet ruhige Entschlossenheit mit menschlicher Wärme bei großen Umbrüchen: Szepter-Macht (396 Hz) und ausgewogene 10 → 12,5 Hz Alpha-SMR-Führung.",
            descriptionEn = "Blends steady resolve with human warmth through major transitions: Scepter Power (396 Hz) paired with poised 10 to 12.5 Hz alpha-SMR stability.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v18_ck_1", "Stabilität im eigenen Kern", 6, 11.5f, 10.0f, 198f, 0.50f),
                stage("v18_ck_2", "Klarheit & Zuversicht", 13, 10.0f, 11.8f, 198f, 0.48f),
                stage("v18_ck_3", "Ruhiger Aufbruch (12,5 Hz)", 6, 11.8f, 12.5f, 198f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 17
        ),

        // =========================================================================
        // D. MOBILITÄT, AUGEN-PAUSE & KÖRPER-RESET — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v18_sp_cockpit_checkliste_smr",
            name = "Checklisten-Wachheit & Ruhige Übersicht",
            nameEn = "Checklist Alertness & Calm Oversight",
            category = ProgramCategory.ENERGY,
            description = "Präzise, unaufgeregte Betriebsbereitschaft vor verantwortungsvollen Aufgaben (Vorbereitung — nicht während des Führens von Fahrzeugen nutzen): 12 → 15,5 Hz SMR-Beta.",
            descriptionEn = "Crisp, calm readiness before demanding operations (for prep only — never while driving or operating machinery): steady 12 to 15.5 Hz SMR-beta clarity.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v18_cc_1", "Wachheit sammeln", 5, 11.0f, 13.0f, 264f, 0.46f),
                stage("v18_cc_2", "Klare Übersicht (15,5 Hz)", 10, 13.0f, 15.5f, 528f, 0.44f),
                stage("v18_cc_3", "Ruhiger Start", 5, 15.5f, 13.5f, 264f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v18_sp_morgen_kaltstart_klar",
            name = "Früher Arbeitsstart · Sofort wach ohne Hektik",
            nameEn = "Early Shift Launch · Crisp Alertness",
            category = ProgramCategory.ENERGY,
            description = "Sanfter, aber entschlossener Antrieb für frühe Starts: klettert in 18 Minuten von 9,5 auf 17 Hz Beta über dem strahlenden Elysium-Horizont (528 Hz).",
            descriptionEn = "Smooth yet decisive ignition for early mornings: climbs across 18 minutes from 9.5 to 17 Hz beta above luminous Elysium Horizon (528 Hz).",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v18_mk_s1", "Anlaufen (9,5 → 12,5 Hz)", 5, 9.5f, 12.5f, 264f, 0.48f),
                stage("v18_mk_s2", "Frische Wachheit (17 Hz)", 9, 12.5f, 17.0f, 528f, 0.44f),
                stage("v18_mk_s3", "Tatkraft halten", 4, 17.0f, 14.2f, 528f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 52
        ),
        BrainwavePreset(
            id = "v18_sp_bildschirm_augen_erholung",
            name = "Augen- & Bildschirm-Entlastung (20 Min)",
            nameEn = "Eye & Screen Fatigue Relief (20 Min)",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Zum Schließen der Augen mitten im Bürotag: weicher Mooswald (256 Hz) und ruhige 11 → 7,83 Hz Alpha-Schumann-Welle entspannen Stirn, Fokus-Muskulatur und Sehzentrum.",
            descriptionEn = "Made for a midday eyes-closed break: soft Moss Forest Dawn (256 Hz) and calm 11 to 7.83 Hz alpha-Schumann wave relax brow, visual cortex and strained focus.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_ba_1", "Blick loslassen", 5, 11.0f, 8.8f, 128f, 0.52f),
                stage("v18_ba_2", "Grüne Ruhe (7,83 Hz)", 10, 8.8f, 7.83f, 128f, 0.52f),
                stage("v18_ba_3", "Frischer Blick zurück", 5, 7.83f, 10.5f, 256f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 44
        ),
        BrainwavePreset(
            id = "v18_sp_pendler_kopf_frei",
            name = "Pendler-Neustart zwischen Terminen",
            nameEn = "Commuter Reset Between Appointments",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Reinigende Pause im Zug oder Wartebereich: isochrone 12 → 7,83 → 11 Hz auf Sommernacht-Regen (Äther-Regen 741 Hz) klappen den vorherigen Termin mental zu.",
            descriptionEn = "Clearing pause on the train or between meetings: isochronic 12 to 7.83 to 11 Hz atop Aether Rain (741 Hz) closes the previous chapter cleanly.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v18_pk_1", "Altlast ablegen", 5, 12.0f, 8.5f, 370.5f, 0.50f),
                stage("v18_pk_2", "Kurze Stille (7,83 Hz)", 8, 8.5f, 7.83f, 370.5f, 0.52f),
                stage("v18_pk_3", "Bereit für das Nächste", 5, 7.83f, 11.0f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v18_sp_immun_ruhe_regeneration",
            name = "Tiefe Immun- & Zellruhe (35 Min)",
            nameEn = "Deep Restorative Quiet (35 Min)",
            category = ProgramCategory.HEALTH,
            description = "Sanfte Tiefen-Erholung für erschöpfte Tage: samtige Zell-Nektar-Formanten (285 Hz) tragen dich langsam von 9,5 Hz bis auf ruhige 2,8 Hz Delta-Theta-Regeneration.",
            descriptionEn = "Gentle restorative stillness for drained days: velvety Cellular Nectar formants (285 Hz) glide slowly from 9.5 Hz down to deep 2.8 Hz delta-theta rest.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_ir_1", "Erschöpfung ablegen", 7, 9.5f, 5.5f, 142.5f, 0.54f),
                stage("v18_ir_2", "Zell-Ruhe (2,8 Hz)", 20, 5.5f, 2.8f, 142.5f, 0.56f),
                stage("v18_ir_3", "Sanfte Wiederkehr", 8, 2.8f, 7.83f, 142.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 25
        ),
        BrainwavePreset(
            id = "v18_sp_nacken_schulter_loesung",
            name = "Sitz- & Haltungs-Entspannung (22 Min)",
            nameEn = "Neck & Shoulder Unwind (22 Min)",
            category = ProgramCategory.HEALTH,
            description = "Wohltuender Kontrast zu langen Schreibtischstunden: warme Erdkern-Tiefe (Vulkan-Herz 174 Hz) mit langsamen 10 → 6 Hz Alpha-Theta-Wellen löst gefühlte Schwere.",
            descriptionEn = "Welcome relief after long desk hours: warm earth-core depth (Volcanic Hearth 174 Hz) with slow 10 to 6 Hz alpha-theta eases held muscular tension.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v18_ns_1", "Schultern senken", 6, 10.0f, 7.83f, 174f, 0.52f),
                stage("v18_ns_2", "Tiefe Wärme (6 Hz)", 11, 7.83f, 6.0f, 174f, 0.54f),
                stage("v18_ns_3", "Aufrecht zurückkehren", 5, 6.0f, 9.5f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 50
        ),

        // =========================================================================
        // E. PRAXIS, COACHING & ABGRENZUNG — 4 PROGRAMME (THERAPIE)
        // =========================================================================
        BrainwavePreset(
            id = "v18_sp_therapeut_supervision_reset",
            name = "Therapeuten-Reset zwischen Sitzungen (15 Min)",
            nameEn = "Clinician Reset Between Sessions (15 Min)",
            category = ProgramCategory.THERAPIE,
            description = "Kompakter Hygiene-Reset für helfende Berufe: spült emotionale Resonanz aus dem vorherigen Gespräch sanft ab (10 → 7,2 → 10 Hz) auf Gaia-Vagus (125,28 Hz).",
            descriptionEn = "A compact hygiene reset for helping professionals: gently clears emotional residue from the prior session (10 to 7.2 to 10 Hz) atop Gaia Vagus (125.28 Hz).",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v18_tr_1", "Abgeben & Ausatmen", 4, 10.0f, 7.83f, 125.28f, 0.52f),
                stage("v18_tr_2", "Neutrale Mitte (7,2 Hz)", 7, 7.83f, 7.2f, 125.28f, 0.52f),
                stage("v18_tr_3", "Klar für die nächste Person", 4, 7.2f, 10.0f, 125.28f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v18_sp_coaching_pruefung_erdung",
            name = "Empathische Präsenz & Abgrenzung",
            nameEn = "Empathic Presence & Healthy Boundaries",
            category = ProgramCategory.THERAPIE,
            description = "Unterstützt warmes Dasein ohne Verschmelzung: bodenständiges 174-Hz-Fundament (Diamant-Bastion) mit ruhigem 9,5 → 10,8 Hz Alpha-Schutzraum. Kein Therapieersatz.",
            descriptionEn = "Supports warm presence without emotional overwhelm: grounded 174 Hz foundation (Diamond Bastion) with calm 9.5 to 10.8 Hz alpha boundaries. Not medical care.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_ep_1", "Eigene Grenze spüren", 5, 11.0f, 9.5f, 174f, 0.52f),
                stage("v18_ep_2", "Ruhige Offenheit (9,8 Hz)", 10, 9.5f, 9.8f, 174f, 0.50f),
                stage("v18_ep_3", "Klarer Halt (10,8 Hz)", 5, 9.8f, 10.8f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v18_sp_atem_resilienz_4_6",
            name = "4-6-Atem-Taktung & Stress-Puffer",
            nameEn = "4-6 Breath Pacing & Stress Buffer",
            category = ProgramCategory.THERAPIE,
            description = "Begleitet verlängertes Ausatmen (4 s ein, 6 s aus) mit samtiger Kristall-Grotte (639 Hz) und 10 → 7,83 Hz Alpha für unmittelbare Entlastung.",
            descriptionEn = "Accompanies extended exhales (4s in, 6s out) with warm Crystal Grotto (639 Hz) and 10 to 7.83 Hz alpha for immediate calm buffering.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v18_ar_t1", "Atem verlängern", 5, 10.0f, 8.2f, 319.5f, 0.52f),
                stage("v18_ar_t2", "Resilienz-Ruhe (7,83 Hz)", 10, 8.2f, 7.83f, 319.5f, 0.52f),
                stage("v18_ar_t3", "Ruhig mitnehmen", 5, 7.83f, 9.5f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 45
        ),
        BrainwavePreset(
            id = "v18_sp_entscheidungs_muendigkeit",
            name = "Innere Stimmigkeit & Werte-Klärung",
            nameEn = "Inner Alignment & Values Clarification",
            category = ProgramCategory.THERAPIE,
            description = "Schafft Stille für wichtige Lebens- und Berufsentscheidungen: Monolith-Glocken (852 Hz) und sanfte 9,5 → 5,8 → 9,2 Hz Theta-Alpha-Reflexion.",
            descriptionEn = "Creates quiet clarity for major life and career choices: Monolith Bells (852 Hz) with gentle 9.5 to 5.8 to 9.2 Hz theta-alpha reflection.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_em_1", "Außenstimmen dämpfen", 6, 9.5f, 7.0f, 213f, 0.52f),
                stage("v18_em_2", "Werte-Tiefe (5,8 Hz)", 13, 7.0f, 5.8f, 213f, 0.54f),
                stage("v18_em_3", "Klare Entscheidung (9,2 Hz)", 6, 5.8f, 9.2f, 213f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 34
        ),

        // =========================================================================
        // F. REISESCHLAF & FACHTRANSFER — 4 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v18_sp_vorpruefung_einschlaf",
            name = "Ruhige Nacht vor wichtigen Terminen",
            nameEn = "Calm Night Before Big Days",
            category = ProgramCategory.SLEEP,
            description = "Nimmt Leistungsdruck aus dem Abend: bremst innere Checklisten sanft von 10,5 Hz über 4,5 Hz Theta auf tiefen, sicheren 1,8-Hz-Delta-Schlaf in Königsnacht (136,1 Hz).",
            descriptionEn = "Releases performance pressure at bedtime: eases mental checklists gently from 10.5 Hz through 4.5 Hz theta into deep, reassuring 1.8 Hz delta sleep (Royal Night 136.1 Hz).",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_ve_1", "Morgen loslassen", 7, 10.5f, 5.5f, 136.1f, 0.54f),
                stage("v18_ve_2", "Sanfter Abstieg (3 Hz)", 12, 5.5f, 2.8f, 68.05f, 0.55f),
                stage("v18_ve_3", "Ruhige Nacht (1,8 Hz)", 16, 2.8f, 1.8f, 68.05f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 27
        ),
        BrainwavePreset(
            id = "v18_sp_hotel_fremder_ort_schlaf",
            name = "Hotel- & Reiseschlaf · Vertrauter Klangkokon",
            nameEn = "Hotel & Travel Sleep · Familiar Cocoon",
            category = ProgramCategory.SLEEP,
            description = "Maskiert ungewohnte Flur- und Stadtgeräusche unterwegs: sanfte Tiefsee-Brandung (Atlantis 174 Hz) führt von 9,5 Hz zuverlässig in ruhiges 1,5-Hz-Delta.",
            descriptionEn = "Masks unfamiliar hallway and city noise on the road: gentle abyssal surf (Atlantis 174 Hz) carries you smoothly from 9.5 Hz down into steady 1.5 Hz delta.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v18_hs_1", "Fremde Geräusche ausblenden", 8, 9.5f, 4.8f, 174f, 0.54f),
                stage("v18_hs_2", "Tiefsee-Ruhe (2,5 Hz)", 14, 4.8f, 2.2f, 87f, 0.55f),
                stage("v18_hs_3", "Geschützter Schlaf (1,5 Hz)", 18, 2.2f, 1.5f, 87f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.32f,
            divineSphereIndex = 42
        ),
        BrainwavePreset(
            id = "v18_sp_fachliteratur_schnelllesen",
            name = "Fachliteratur & Tiefes Textverständnis",
            nameEn = "Technical Reading & Deep Comprehension",
            category = ProgramCategory.LEARNING,
            description = "Fördert ruhige Lesegeschwindigkeit und das Behalten komplexer Fachtexte: ausgewogenes 10,8 → 13,5 Hz Alpha-SMR auf Pulsar-Regeneration (285 Hz).",
            descriptionEn = "Supports brisk, absorbed reading and strong retention of dense papers: balanced 10.8 to 13.5 Hz alpha-SMR atop Pulsar Regeneration (285 Hz).",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v18_fl_1", "Leserhythmus finden", 5, 10.0f, 11.2f, 142.5f, 0.50f),
                stage("v18_fl_2", "Aufnahme-Plateau (13,5 Hz)", 19, 11.2f, 13.5f, 285f, 0.46f),
                stage("v18_fl_3", "Kernpunkte verankern", 6, 13.5f, 10.5f, 142.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 29
        ),
        BrainwavePreset(
            id = "v18_sp_fallstudien_transfer",
            name = "Fallstudien-Analyse & Wissenstransfer",
            nameEn = "Case Study Analysis & Knowledge Transfer",
            category = ProgramCategory.LEARNING,
            description = "Verknüpft Theorie mit eigener Praxis: hybride 11,5 → 14,5 Hz mit 40-Hz-Gamma-Kopplung auf dem Astral-Schachbrett (432 Hz) stärkt übertragbares Verständnis.",
            descriptionEn = "Connects theory straight to real-world judgment: hybrid 11.5 to 14.5 Hz with 40 Hz gamma coupling on Astral Chessboard (432 Hz) cements transferable mastery.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v18_ft_1", "Fakten strukturiert erfassen", 8, 11.5f, 13.0f, 216f, 0.48f),
                stage("v18_ft_2", "Transfer-Verknüpfung (40 Hz)", 19, 13.0f, 14.8f, 432f, 0.44f, gamma = true),
                stage("v18_ft_3", "Leitprinzipien sichern", 8, 14.8f, 11.0f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 1
        )
    )
}
