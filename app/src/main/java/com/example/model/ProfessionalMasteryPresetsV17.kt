package com.example.model

/**
 * Vol. 17 — Professional Mastery & Precision Suites (32 neue Mehrphasen-Programme):
 *   A. Deep Work, Systemarchitektur & Analyse (6 — FOCUS)
 *   B. Executive, Verhandlung & Bühne (6 — EXECUTIVE 3, LEADERSHIP 3)
 *   C. Feinmotorik, Wettkampf & Energie (6 — FLOW 3, ENERGY 3)
 *   D. Regeneration, HRV & Schlaf-Architektur (6 — HEALTH 3, SLEEP 3)
 *   E. Strategie, Design, Lernen & Arbeits-Ausgleich (8 — COGNITION 2, CREATIVITY 2, LEARNING 2, EQUILIBRIUM 2)
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_professional_v17.rs`.
 */
object ProfessionalMasteryPresetsV17 {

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
        // A. DEEP WORK, SYSTEMARCHITEKTUR & ANALYSE — 6 PROGRAMME (FOCUS)
        // =========================================================================
        BrainwavePreset(
            id = "v17_pro_architekt_systemdesign",
            name = "Systemarchitektur & Komplexitäts-Synthese",
            nameEn = "System Architecture & Complexity Synthesis",
            category = ProgramCategory.FOCUS,
            description = "Für anspruchsvolle Architektur- und Engineering-Entscheidungen: 12 → 14,5 Hz SMR-Beta schafft ruhige Übersicht, bevor ein gezielter 40-Hz-Gamma-Syntheseblock auf Diamant-Logos (741 Hz) Gesamtzusammenhänge schärft.",
            descriptionEn = "Built for high-stakes architecture and systems engineering: 12 to 14.5 Hz SMR-beta anchors calm overview before a focused 40 Hz gamma synthesis block on Diamond Logos (741 Hz) locks structural clarity.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v17_as_1", "Problemraum ordnen", 7, 11.5f, 13.5f, 370.5f, 0.48f),
                stage("v17_as_2", "Struktur-Fokus (14,5 Hz)", 18, 13.5f, 14.5f, 370.5f, 0.46f),
                stage("v17_as_3", "Synthese-Peak (40 Hz)", 12, 14.5f, 16.0f, 741f, 0.44f, gamma = true),
                stage("v17_as_4", "Sauberer Abschluss", 8, 16.0f, 11.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v17_pro_finanzanalyse_risiko",
            name = "Finanzmodellierung & Risiko-Präzision",
            nameEn = "Financial Modeling & Risk Precision",
            category = ProgramCategory.FOCUS,
            description = "Fehlerarme Konzentration für Kennzahlen, Bilanzen und Szenarien: ruhiges, stabiles 13,5–15 Hz Beta auf Omniscience-Halo (741 Hz) reduziert kognitive Drift ohne innere Nervosität.",
            descriptionEn = "Low-error concentration for numbers, ledgers and risk scenarios: steady 13.5 to 15 Hz beta atop Omniscience Halo (741 Hz) curtails mental drift without jittery tension.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v17_fr_1", "Zahlen-Einstieg", 6, 12.0f, 13.5f, 370.5f, 0.48f),
                stage("v17_fr_2", "Präzisions-Plateau (14,8 Hz)", 26, 13.5f, 15.0f, 741f, 0.45f),
                stage("v17_fr_3", "Gegenprüfung (12,5 Hz)", 8, 15.0f, 12.5f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v17_pro_recht_vertragspruefung",
            name = "Vertragsprüfung & Juristische Schärfe",
            nameEn = "Contract Review & Legal Precision",
            category = ProgramCategory.FOCUS,
            description = "Für präzises Lesen langer Klauseln und Gutachten: gleichmäßiges Monaural-Beta (13 → 15,5 Hz) über dem ruhigen Schwert der Klarheit (528 Hz) hält Wachheit und Detailgenauigkeit konstant hoch.",
            descriptionEn = "Designed for close reading of dense clauses and legal briefs: even monaural beta (13 to 15.5 Hz) over Sword of Clarity (528 Hz) sustains calm vigilance and sharp attention to detail.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v17_rv_1", "Text-Fokus aufbauen", 5, 11.5f, 13.0f, 264f, 0.50f),
                stage("v17_rv_2", "Klausel-Analyse (15,5 Hz)", 23, 13.0f, 15.5f, 264f, 0.48f),
                stage("v17_rv_3", "Abschließende Einordnung", 7, 15.5f, 12.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v17_pro_daten_forschung_sprint",
            name = "Datenanalyse & Wissenschaftlicher Fokus",
            nameEn = "Data Analysis & Research Focus",
            category = ProgramCategory.FOCUS,
            description = "Kombiniert disziplinierte Mustererkennung mit wacher Neugier: hybride 13 → 16,5 Hz mit sanftem 40-Hz-Gamma-Overlay auf dem Astral-Schachbrett (432 Hz) unterstützt komplexe Auswertungen.",
            descriptionEn = "Pairs disciplined pattern recognition with alert curiosity: hybrid 13 to 16.5 Hz with gentle 40 Hz gamma shimmer on Astral Chessboard (432 Hz) elevates rigorous analysis.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v17_df_1", "Hypothesen schärfen", 6, 11.0f, 13.5f, 216f, 0.48f),
                stage("v17_df_2", "Tiefe Analyse (16,5 Hz)", 26, 13.5f, 16.5f, 432f, 0.44f, gamma = true),
                stage("v17_df_3", "Ergebnisse dokumentieren", 8, 16.5f, 11.5f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v17_pro_qualitaetssicherung_audit",
            name = "Audit, Review & Null-Fehler-Fokus",
            nameEn = "Audit, Review & Zero-Defect Focus",
            category = ProgramCategory.FOCUS,
            description = "Ruhiges, ermüdungsfreies 12,5–14 Hz SMR-Band für Code-Reviews, Lektorat und Qualitätskontrolle über kühlem Äther-Regen (741 Hz) — findet Unstimmigkeiten zuverlässig.",
            descriptionEn = "Calm, fatigue-resistant 12.5 to 14 Hz SMR band crafted for code reviews, proofreading and QA audits above crisp Aether Rain (741 Hz) — spots subtle inconsistencies with ease.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v17_qa_1", "Aufmerksamkeit eichen", 5, 11.0f, 12.5f, 370.5f, 0.50f),
                stage("v17_qa_2", "Fein-Inspektion (13,8 Hz)", 20, 12.5f, 14.0f, 370.5f, 0.48f),
                stage("v17_qa_3", "Übersichts-Check", 5, 14.0f, 11.5f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v17_pro_ultradian_90_block",
            name = "Ultradianer 90-Minuten-Meisterblock",
            nameEn = "Ultradian 90-Minute Mastery Block",
            category = ProgramCategory.FOCUS,
            description = "Orientiert am natürlichen 90-Minuten-Leistungszyklus: behutsamer Einstieg (12 Hz), langes Deep-Work-Plateau (14,5 Hz), kurzer 40-Hz-Durchbruch-Gipfel und 15 Minuten aktive Regeneration bei 9 Hz.",
            descriptionEn = "Modeled on the body's natural 90-minute ultradian cycle: measured ramp-in (12 Hz), deep-work cruise (14.5 Hz), crisp 40 Hz breakthrough crest, and 15 minutes of active 9 Hz recovery.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v17_u90_1", "Eintauchen (10 → 14 Hz)", 12, 10.0f, 14.0f, 264f, 0.48f),
                stage("v17_u90_2", "Kern-Tiefenarbeit (14,5 Hz)", 43, 14.0f, 14.8f, 528f, 0.46f),
                stage("v17_u90_3", "Synthese-Gipfel (40 Hz)", 20, 14.8f, 16.0f, 741f, 0.44f, gamma = true),
                stage("v17_u90_4", "Ultradiane Erholung (9 Hz)", 15, 16.0f, 9.0f, 264f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 18
        ),

        // =========================================================================
        // B. EXECUTIVE, VERHANDLUNG & BÜHNE — 6 PROGRAMME (EXECUTIVE 3, LEADERSHIP 3)
        // =========================================================================
        BrainwavePreset(
            id = "v17_pro_vorstand_briefing_prep",
            name = "Vorstands-Briefing & Strategische Ruhe",
            nameEn = "Board Briefing & Strategic Composure",
            category = ProgramCategory.EXECUTIVE,
            description = "20 Minuten vor dem entscheidenden Termin: glättet Unruhe auf ruhiges 10,5 Hz Alpha und hebt souverän in wache 14 Hz Präsenz über Imperial-Samt (174 Hz).",
            descriptionEn = "Twenty minutes before a pivotal briefing: settles tension at calm 10.5 Hz alpha before lifting smoothly into poised 14 Hz readiness over Imperial Velvet (174 Hz).",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v17_vb_1", "Puls beruhigen", 5, 14.0f, 10.5f, 174f, 0.50f),
                stage("v17_vb_2", "Strategische Klarheit (12 Hz)", 9, 10.5f, 12.2f, 174f, 0.48f),
                stage("v17_vb_3", "Souveräne Bereitschaft", 6, 12.2f, 14.0f, 174f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 13
        ),
        BrainwavePreset(
            id = "v17_pro_verhandlung_pokermiene",
            name = "Hochstakes-Verhandlung & Souveräne Ruhe",
            nameEn = "High-Stakes Negotiation & Poised Calm",
            category = ProgramCategory.EXECUTIVE,
            description = "Hält Stimme, Mimik und Urteilskraft ruhig unter Druck: erdendes 174-Hz-Fundament (Diamant-Bastion) mit stabilem 10–12,5 Hz Alpha-SMR gegen impulsive Reaktionen.",
            descriptionEn = "Steadies voice, posture and judgment under pressure: a grounding 174 Hz foundation (Diamond Bastion) paired with balanced 10 to 12.5 Hz alpha-SMR to resist reactive decisions.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v17_vp_1", "Bodenhaftung sichern", 6, 12.5f, 10.0f, 174f, 0.52f),
                stage("v17_vp_2", "Kühler Überblick (11 Hz)", 13, 10.0f, 11.2f, 174f, 0.50f),
                stage("v17_vp_3", "Präzise Präsenz", 6, 11.2f, 12.5f, 174f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v17_pro_krisenstab_entscheidung",
            name = "Krisenentscheidung & Kühler Kopf",
            nameEn = "Crisis Decision & Cool Head",
            category = ProgramCategory.EXECUTIVE,
            description = "Kompakter 18-Minuten-Reset im Ausnahmezustand: holt Adrenalin von 18 Hz geordnet auf 11 Hz herunter und verankert klare, sachliche Entscheidungskraft (14 Hz) auf Szepter-Macht (396 Hz).",
            descriptionEn = "A compact 18-minute reset under pressure: channels adrenaline cleanly down from 18 Hz to 11 Hz before locking crisp, objective 14 Hz decision clarity on Scepter Power (396 Hz).",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v17_ke_1", "Druck abbauen (18 → 11 Hz)", 5, 18.0f, 11.0f, 198f, 0.50f),
                stage("v17_ke_2", "Lage klar sortieren", 8, 11.0f, 12.5f, 198f, 0.48f),
                stage("v17_ke_3", "Entschlossene Ruhe (14 Hz)", 5, 12.5f, 14.0f, 198f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 17
        ),
        BrainwavePreset(
            id = "v17_pro_keynote_buehnenpraesenz",
            name = "Keynote-Auftritt & Magnetische Präsenz",
            nameEn = "Keynote Stage & Magnetic Presence",
            category = ProgramCategory.LEADERSHIP,
            description = "Verwandelt Lampenfieber in fokussierte Ausstrahlung: 10,5 → 13,5 Hz SMR-Alpha mit feinem 40-Hz-Wachheits-Impuls auf der strahlenden Aura Solaris (528 Hz).",
            descriptionEn = "Transforms stage nerves into commanding radiance: 10.5 to 13.5 Hz SMR-alpha lifted by a crisp 40 Hz alertness accent on luminous Aura Solaris (528 Hz).",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v17_kb_1", "Atem & Stimme erden", 5, 12.0f, 10.5f, 264f, 0.50f),
                stage("v17_kb_2", "Strahlende Ruhe (12,5 Hz)", 9, 10.5f, 12.5f, 528f, 0.46f),
                stage("v17_kb_3", "Bühnen-Zündung (40 Hz)", 6, 12.5f, 14.2f, 528f, 0.44f, gamma = true)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v17_pro_feedback_gespraech_klar",
            name = "Schwierige Führungsgespräche & Klarheit",
            nameEn = "Tough Leadership Talks & Clarity",
            category = ProgramCategory.LEADERSHIP,
            description = "Verbindet Empathie mit klarer Grenze: bilaterale 9,5 → 11,5 Hz über der 639-Hz-Venus-Diplomatie stimmt auf ruhiges Zuhören und präzise Aussagen ein.",
            descriptionEn = "Unites genuine empathy with firm boundaries: bilateral 9.5 to 11.5 Hz on 639 Hz Venus Diplomacy tunes you for attentive listening and steady, clear communication.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v17_fg_1", "Ego-Spannung senken", 6, 12.0f, 9.5f, 319.5f, 0.50f),
                stage("v17_fg_2", "Klar & wohlwollend (10,8 Hz)", 10, 9.5f, 10.8f, 319.5f, 0.50f),
                stage("v17_fg_3", "Ruhige Gesprächsführung", 6, 10.8f, 11.8f, 319.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v17_pro_team_alignment_vision",
            name = "Team-Moderation & Strategische Weitsicht",
            nameEn = "Team Facilitation & Strategic Vision",
            category = ProgramCategory.LEADERSHIP,
            description = "Für Workshops, Offsites und Jahresplanungen: harmonische Phi-Synchronizität (414,2 Hz) mit 10 → 12,8 Hz Alpha-SMR stärkt ruhige Souveränität und Überblick.",
            descriptionEn = "Crafted for workshops, offsites and annual planning: golden-ratio Phi Synchronicity (414.2 Hz) paired with 10 to 12.8 Hz alpha-SMR elevates poised facilitation and vision.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v17_tv_1", "Raum öffnen", 6, 11.0f, 10.0f, 207.1f, 0.50f),
                stage("v17_tv_2", "Weitblick-Kohärenz (11,5 Hz)", 13, 10.0f, 11.5f, 414.2f, 0.48f),
                stage("v17_tv_3", "Richtung bündeln", 6, 11.5f, 12.8f, 207.1f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 22
        ),

        // =========================================================================
        // C. FEINMOTORIK, WETTKAMPF & ENERGIE — 6 PROGRAMME (FLOW 3, ENERGY 3)
        // =========================================================================
        BrainwavePreset(
            id = "v17_pro_chirurgische_handruhe",
            name = "Chirurgische Feinmotorik & SMR-Ruhe",
            nameEn = "Surgical Precision & SMR Stillness",
            category = ProgramCategory.FLOW,
            description = "Trainiert das klassische sensomotorische Band (12,5–14 Hz SMR) für absolut ruhige Hände, geduldige Präzision und blendfreie Aufmerksamkeit über Kristall-Klarheit (528 Hz).",
            descriptionEn = "Targets the classic sensorimotor rhythm (12.5 to 14 Hz SMR) for rock-steady hands, patient precision and unshakeable focus over crystalline 528 Hz tones.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v17_ch_1", "Motorische Ruhe (12,5 Hz)", 6, 11.0f, 12.5f, 264f, 0.50f),
                stage("v17_ch_2", "SMR-Meisterzone (13,5 Hz)", 14, 12.5f, 13.8f, 264f, 0.48f),
                stage("v17_ch_3", "Präziser Abschluss", 5, 13.8f, 12.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v17_pro_esport_reaktions_gamma",
            name = "Reaktions-Präzision & Peripherer Fokus",
            nameEn = "Reaction Precision & Peripheral Flow",
            category = ProgramCategory.FLOW,
            description = "Scharfe Wahrnehmung ohne Verkrampfung: 13 → 18 Hz Beta kombiniert mit kurzem 40-Hz-Gamma-Overlay auf Diamant-Logos (741 Hz) für schnelles Reagieren und weiten Blick.",
            descriptionEn = "Razor perception without tension: 13 to 18 Hz beta fused with crisp 40 Hz gamma shimmer on Diamond Logos (741 Hz) supports lightning reactions and wide spatial awareness.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v17_es_1", "Wach & locker", 4, 12.0f, 14.5f, 370.5f, 0.46f),
                stage("v17_es_2", "Reaktions-Flow (18 Hz + 40 Hz)", 12, 14.5f, 18.0f, 741f, 0.42f, gamma = true),
                stage("v17_es_3", "Stabile Nachspannung", 4, 18.0f, 13.5f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v17_pro_buehne_musik_intonation",
            name = "Musiker-Intonation & Virtuoser Flow",
            nameEn = "Musician Intonation & Virtuoso Flow",
            category = ProgramCategory.FLOW,
            description = "Feines Gehör und mühelose Technik: reine Naturton-Harmonik (Astral-Schachbrett 432 Hz) und bilaterale 8,5 → 11 Hz Alpha-Theta-Integration tragen Üben und Spiel.",
            descriptionEn = "Refined ear and effortless technique: pure just-intonation harmony (Astral Chessboard 432 Hz) paired with bilateral 8.5 to 11 Hz alpha-theta supports deliberate practice.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v17_mi_1", "Gehör öffnen (432 Hz)", 6, 10.5f, 8.5f, 216f, 0.50f),
                stage("v17_mi_2", "Virtuoser Klangfluss", 18, 8.5f, 10.8f, 432f, 0.48f),
                stage("v17_mi_3", "Wache Ausdruckskraft", 6, 10.8f, 11.5f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v17_pro_wettkampf_aktivierung",
            name = "Pre-Competition Zündung & Tatkraft",
            nameEn = "Pre-Competition Ignition & Drive",
            category = ProgramCategory.ENERGY,
            description = "16 Minuten vor Training oder Wettkampf: klare isochrone Beschleunigung von 12 auf 19 Hz Beta auf Urkraft-Vital (174 Hz) weckt Fokus, Spannung und Vorfreude.",
            descriptionEn = "Sixteen minutes before training or competition: crisp isochronic acceleration from 12 to 19 Hz beta over Primal Vitality (174 Hz) sparks readiness, drive and focus.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v17_wa_1", "Körper wecken", 4, 12.0f, 15.0f, 174f, 0.44f),
                stage("v17_wa_2", "Wettkampf-Peak (19 Hz)", 9, 15.0f, 19.0f, 174f, 0.40f),
                stage("v17_wa_3", "Konzentrierter Start", 3, 19.0f, 15.5f, 174f, 0.45f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 26
        ),
        BrainwavePreset(
            id = "v17_pro_jetlag_tageslicht_sync",
            name = "Jetlag-Reset & Zirkadianer Aufwind",
            nameEn = "Jetlag Reset & Circadian Lift",
            category = ProgramCategory.ENERGY,
            description = "Hilft nach Langstreckenflügen beim Ankommen in der neuen Zeitzone: ansteigende 8,5 → 15,5 Hz Beta-Rampe unter strahlendem Polarlicht (528 Hz) fördert wache Tages-Synchronisation.",
            descriptionEn = "Supports adaptation after long-haul travel: a rising 8.5 to 15.5 Hz morning-style ramp beneath radiant Aurora Borealis (528 Hz) promotes crisp daytime alertness.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v17_jl_1", "Schwere abschütteln", 6, 8.5f, 11.5f, 264f, 0.48f),
                stage("v17_jl_2", "Tageslicht-Rampe (15,5 Hz)", 12, 11.5f, 15.5f, 528f, 0.44f),
                stage("v17_jl_3", "Wache Ankunft", 6, 15.5f, 12.8f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v17_pro_nachmittag_klarheit_20",
            name = "20-Minuten-Power-Neustart ohne Kaffee",
            nameEn = "20-Minute Caffeine-Free Power Reboot",
            category = ProgramCategory.ENERGY,
            description = "Gegen das Nachmittagstief: kurze 9-Hz-Erholung zum Durchatmen, gefolgt von einem frischen 14–16,5 Hz Aufschwung über dem Elysium-Horizont (528 Hz).",
            descriptionEn = "Beats the afternoon slump cleanly: a brief 9 Hz breathing trough followed by a crisp 14 to 16.5 Hz lift across Elysium Horizon (528 Hz) restores bright stamina.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v17_nk_1", "Kurz entspannen (9 Hz)", 5, 11.5f, 9.0f, 264f, 0.50f),
                stage("v17_nk_2", "Klarer Aufschwung (16,5 Hz)", 10, 9.0f, 16.5f, 528f, 0.44f),
                stage("v17_nk_3", "Frische Arbeitsruhe", 5, 16.5f, 13.5f, 528f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 52
        ),

        // =========================================================================
        // D. REGENERATION, HRV & SCHLAF-ARCHITEKTUR — 6 PROGRAMME (HEALTH 3, SLEEP 3)
        // =========================================================================
        BrainwavePreset(
            id = "v17_pro_nsdr_tiefenerholung_22",
            name = "NSDR-Tiefenregeneration (Non-Sleep Deep Rest)",
            nameEn = "NSDR Deep Rest Protocol (22 Min)",
            category = ProgramCategory.HEALTH,
            description = "Führt Körper und Aufmerksamkeit zügig in ruhige 4,5–5,5 Hz Theta-Erholung ohne wegzuschlafen und holt dich danach erfrischt auf 10 Hz zurück — auf Pulsar-Regeneration (285 Hz).",
            descriptionEn = "Guides body and attention swiftly into restorative 4.5 to 5.5 Hz theta stillness without drifting asleep, then lifts you refreshed to 10 Hz over Pulsar Regeneration (285 Hz).",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v17_ns_1", "Schnelles Absinken", 5, 10.0f, 6.2f, 142.5f, 0.52f),
                stage("v17_ns_2", "NSDR-Plateau (4,8 Hz)", 12, 6.2f, 4.8f, 142.5f, 0.54f),
                stage("v17_ns_3", "Erfrischte Rückkehr", 5, 4.8f, 10.0f, 285f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 29
        ),
        BrainwavePreset(
            id = "v17_pro_hrv_kohaerenz_01hz",
            name = "HRV-Kohärenz & Herz-Hirn-Synchronisation",
            nameEn = "HRV Coherence & Heart-Brain Sync",
            category = ProgramCategory.HEALTH,
            description = "Ruhiges 7,83–10 Hz Alpha-Fenster auf der Schumann-Vagus-Sphäre (125,28 Hz) begleitet langsames, gleichmäßiges Ein- und Ausatmen (ca. 6 Atemzüge/Min).",
            descriptionEn = "Serene 7.83 to 10 Hz alpha window atop Gaia Vagus (125.28 Hz Schumann resonance) pairs smoothly with paced breathing (~6 breaths/min) for balanced ease.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v17_hrv_1", "Atem angleichen", 5, 10.5f, 8.2f, 125.28f, 0.52f),
                stage("v17_hrv_2", "Kohärenz-Zone (7,83 Hz)", 14, 8.2f, 7.83f, 125.28f, 0.52f),
                stage("v17_hrv_3", "Ruhige Vitalität", 5, 7.83f, 9.8f, 125.28f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v17_pro_burnout_praevention_vagus",
            name = "Burnout-Prävention & Vegetativer Reset",
            nameEn = "Burnout Prevention & Autonomic Reset",
            category = ProgramCategory.HEALTH,
            description = "Tiefe Entlastung nach chronischer Daueranspannung: sinkt sanft von 10,5 Hz über 6,5 Hz auf ruhige 3,8 Hz Delta-Theta-Regeneration in Zell-Nektar (285 Hz).",
            descriptionEn = "Deep relief after prolonged high-pressure weeks: eases gently from 10.5 Hz through 6.5 Hz into restorative 3.8 Hz delta-theta comfort inside Cellular Nectar (285 Hz).",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v17_bp_1", "Daueralarm lösen", 7, 10.5f, 6.8f, 142.5f, 0.52f),
                stage("v17_bp_2", "Nervensystem auftanken", 16, 6.8f, 3.8f, 142.5f, 0.55f),
                stage("v17_bp_3", "Ruhiges Ankommen", 7, 3.8f, 7.83f, 142.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 25
        ),
        BrainwavePreset(
            id = "v17_pro_schichtdienst_einschlaf",
            name = "Schichtdienst-Abstieg & Schnelle Ruhe",
            nameEn = "Shift-Work Descent & Fast Rest",
            category = ProgramCategory.SLEEP,
            description = "Wenn der Kopf nach Spät- oder Nachtschicht noch läuft: maskierendes Braunrauschen und tiefer Königsnacht-Samt (136,1 Hz) bremsen von 11 Hz zügig auf ruhige 1,8 Hz Delta.",
            descriptionEn = "When your mind is still racing after late or night shifts: masking brown noise and Royal Night velvet (136.1 Hz) brake cleanly from 11 Hz down into quiet 1.8 Hz delta.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v17_sd_1", "Tageslicht & Lärm abblenden", 6, 11.0f, 5.5f, 136.1f, 0.54f),
                stage("v17_sd_2", "Übergang in Ruhe (2,8 Hz)", 10, 5.5f, 2.8f, 68.05f, 0.55f),
                stage("v17_sd_3", "Tiefer Schutzschlaf (1,8 Hz)", 14, 2.8f, 1.8f, 68.05f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 27
        ),
        BrainwavePreset(
            id = "v17_pro_tiefschlaf_architektur_75",
            name = "Tiefschlaf-Architektur · 75-Minuten-Zyklus",
            nameEn = "Deep Sleep Architecture · 75-Min Cycle",
            category = ProgramCategory.SLEEP,
            description = "Vollständige akustische Schlafkurve: Alpha-Abstieg (10 → 5 Hz), Theta-Schwelle (5 → 2,2 Hz), langes 1,2-Hz-Delta-Plateau in Atlantis-Tiefsee (174 Hz) und weiches REM-Ausgleiten (4,5 Hz).",
            descriptionEn = "Full acoustic sleep-cycle architecture: alpha descent (10 to 5 Hz), theta gateway (5 to 2.2 Hz), extended 1.2 Hz delta floor in Atlantis Abyss (174 Hz), and gentle 4.5 Hz REM drift.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v17_ta_1", "Abend-Absenkung", 10, 10.0f, 5.0f, 174f, 0.54f),
                stage("v17_ta_2", "Theta-Schleuse", 15, 5.0f, 2.2f, 87f, 0.55f),
                stage("v17_ta_3", "Delta-Kern (1,2 Hz)", 35, 2.2f, 1.2f, 87f, 0.56f),
                stage("v17_ta_4", "Sanfte REM-Brücke", 15, 1.2f, 4.5f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.32f,
            divineSphereIndex = 42
        ),
        BrainwavePreset(
            id = "v17_pro_powernap_delta_theta_20",
            name = "Präzisions-Powernap · Frisch in 20 Min",
            nameEn = "Precision Power Nap · Fresh in 20 Min",
            category = ProgramCategory.SLEEP,
            description = "Erholt ohne Schlaftrunkenheit: taucht zügig auf leichte 4,2-Hz-Theta-Tiefe hinab, hält 9 Minuten pure Pause im Mooswald (256 Hz) und weckt sanft auf 12 Hz Beta.",
            descriptionEn = "Restores energy without grogginess: dips smoothly into light 4.2 Hz theta rest, holds 9 minutes of quiet stillness in Moss Forest Dawn (256 Hz), and wakes gently at 12 Hz beta.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v17_pn_1", "Schnelles Eintauchen", 5, 10.0f, 4.2f, 128f, 0.52f),
                stage("v17_pn_2", "Leichte Nap-Tiefe (4,2 Hz)", 9, 4.2f, 3.8f, 128f, 0.54f),
                stage("v17_pn_3", "Klares Aufwecken (12 Hz)", 6, 3.8f, 12.0f, 256f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 44
        ),

        // =========================================================================
        // E. STRATEGIE, DESIGN, LERNEN & AUSGLEICH — 8 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v17_pro_szenario_planung_chess",
            name = "Strategische Szenario-Planung & Weitblick",
            nameEn = "Strategic Scenario Planning & Foresight",
            category = ProgramCategory.COGNITION,
            description = "Für mehrzügiges Denken und Abwägen: ruhiges 10,5 → 14,5 Hz Alpha-SMR kombiniert mit präzisen 40-Hz-Gamma-Sequenzen auf dem Astral-Schachbrett (432 Hz).",
            descriptionEn = "Crafted for multi-move thinking and weighing trade-offs: poised 10.5 to 14.5 Hz alpha-SMR fused with crisp 40 Hz gamma intervals on Astral Chessboard (432 Hz).",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v17_sp_1", "Gesamtbild erfassen", 8, 10.5f, 12.5f, 216f, 0.50f),
                stage("v17_sp_2", "Varianten-Synthese (40 Hz)", 19, 12.5f, 14.8f, 432f, 0.44f, gamma = true),
                stage("v17_sp_3", "Prioritäten klären", 8, 14.8f, 12.0f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v17_pro_problem_dekomposition",
            name = "Komplexe Problem-Dekomposition (40 Hz)",
            nameEn = "Complex Problem Decomposition (40 Hz)",
            category = ProgramCategory.COGNITION,
            description = "Zerlegt verfahrene Aufgaben in klare Teilprobleme: präzise isochrone 13 → 16 Hz Beta-Schritte mit 40-Hz-Gamma-Kopplung auf Diamant-Logos (741 Hz).",
            descriptionEn = "Breaks knotted challenges into crisp sub-problems: structured isochronic 13 to 16 Hz beta steps paired with 40 Hz gamma coupling on Diamond Logos (741 Hz).",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v17_pd_1", "Rauschen ausblenden", 6, 11.5f, 13.0f, 370.5f, 0.48f),
                stage("v17_pd_2", "Analyse & Schnitt (40 Hz)", 18, 13.0f, 16.0f, 741f, 0.44f, gamma = true),
                stage("v17_pd_3", "Lösungspfad sichern", 6, 16.0f, 12.5f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v17_pro_produktdesign_konzept",
            name = "Produktdesign & Ästhetische Synthese",
            nameEn = "Product Design & Aesthetic Synthesis",
            category = ProgramCategory.CREATIVITY,
            description = "Verbindet Formgefühl mit Nutzbarkeit: schwebende Lydian-Harmonien (Sternennebel 432 Hz) begleiten 7,83 → 11,2 Hz Alpha-Theta für stimmige Konzepte und UI-Ideen.",
            descriptionEn = "Blends aesthetic sensitivity with usability clarity: floating Lydian harmonies (Nebula Lydian 432 Hz) guide 7.83 to 11.2 Hz alpha-theta for cohesive product concepts.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v17_pk_1", "Konzept-Weite (7,83 Hz)", 7, 10.0f, 7.83f, 216f, 0.50f),
                stage("v17_pk_2", "Form & Funktion (9,8 Hz)", 18, 7.83f, 9.8f, 432f, 0.48f),
                stage("v17_pk_3", "Feinschliff (11,2 Hz)", 7, 9.8f, 11.2f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v17_pro_storytelling_dramaturgie",
            name = "Storytelling, Pitch & Dramaturgie",
            nameEn = "Storytelling, Pitch & Narrative Arc",
            category = ProgramCategory.CREATIVITY,
            description = "Findet den roten Faden mit emotionaler Wucht: Akasha-Archiv (528 Hz) und 8,2 → 12 Hz Alpha-Übergang bringen lebendige Bilder und präzise Pointen hervor.",
            descriptionEn = "Shapes an unforgettable narrative arc: Akasha Archive (528 Hz) and an 8.2 to 12 Hz alpha rise unite vivid imagery with tight, persuasive structure.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v17_st_1", "Bilder fließen lassen", 6, 9.8f, 8.2f, 264f, 0.50f),
                stage("v17_st_2", "Dramaturgie bauen (10,2 Hz)", 15, 8.2f, 10.2f, 528f, 0.48f),
                stage("v17_st_3", "Pointen schärfen (12 Hz)", 7, 10.2f, 12.0f, 264f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v17_pro_sprachen_intonation_theta",
            name = "Sprach-Immersion & Auditives Gedächtnis",
            nameEn = "Language Immersion & Auditory Memory",
            category = ProgramCategory.LEARNING,
            description = "Optimale Aufnahmebereitschaft für Vokabeln, Aussprache und Hörverstehen: offenes 7,5 → 10,8 Hz Alpha-Theta auf 639 Hz Genesis-Harfe mit ruhigem Stereo-Fluss.",
            descriptionEn = "Prime receptivity for vocabulary, pronunciation and listening flow: open 7.5 to 10.8 Hz alpha-theta over 639 Hz Genesis Harp in gentle stereo movement.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v17_si_1", "Ohr öffnen", 6, 10.0f, 7.5f, 319.5f, 0.50f),
                stage("v17_si_2", "Tiefe Sprachaufnahme", 18, 7.5f, 9.2f, 319.5f, 0.50f),
                stage("v17_si_3", "Aktives Erinnern", 6, 9.2f, 10.8f, 319.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v17_pro_fachpruefung_konsolidierung",
            name = "Fachprüfung & Langzeit-Konsolidierung",
            nameEn = "Board Exam & Long-Term Consolidation",
            category = ProgramCategory.LEARNING,
            description = "Verbindet klares Durcharbeiten (13 Hz) mit kurzer Theta-Gedächtniskonsolidierung (6,8 Hz) und wacher 40-Hz-Abrufschärfe über dem Fülle-Tempel (528 Hz).",
            descriptionEn = "Pairs structured intake (13 Hz) with a brief theta consolidation trough (6.8 Hz) and crisp 40 Hz recall sharpness over Temple of Abundance (528 Hz).",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v17_fk_1", "Strukturierte Aufnahme", 12, 11.5f, 13.0f, 264f, 0.48f),
                stage("v17_fk_2", "Gedächtnis-Pause (6,8 Hz)", 8, 13.0f, 6.8f, 264f, 0.52f),
                stage("v17_fk_3", "Abruf-Schärfe (40 Hz)", 10, 6.8f, 13.5f, 528f, 0.44f, gamma = true),
                stage("v17_fk_4", "Ruhige Zuversicht", 5, 13.5f, 10.5f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 23
        ),
        BrainwavePreset(
            id = "v17_pro_feierabend_trennung_ritual",
            name = "Beruf-Privat-Umschalt-Ritual (18 Min)",
            nameEn = "Work-to-Home Transition Ritual (18 Min)",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Zieht eine klare, wohltuende Grenze nach dem Arbeitstag: führt aus aktivem 14,5 Hz Beta sanft über Schumann (7,83 Hz) in entspannte 9-Hz-Abendpräsenz am Lotus-Teich (417 Hz).",
            descriptionEn = "Draws a clean, restorative boundary at day's end: guides alert 14.5 Hz beta smoothly through Schumann (7.83 Hz) into calm 9 Hz evening presence beside Moonlit Lotus Pond (417 Hz).",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v17_bt_1", "Arbeit mental schließen", 5, 14.5f, 10.2f, 208.5f, 0.50f),
                stage("v17_bt_2", "Übergang (7,83 Hz)", 8, 10.2f, 7.83f, 208.5f, 0.52f),
                stage("v17_bt_3", "Freier Abend (9 Hz)", 5, 7.83f, 9.0f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v17_pro_meeting_marathon_entlastung",
            name = "Entlastung nach Meeting-Marathons",
            nameEn = "Post-Meeting Marathon Recovery",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Entspannt Stimme, Ohren und Aufmerksamkeit nach stundenlangen Calls: beruhigender Sommernacht-Regen und 12 → 7,5 Hz Alpha-Theta auf der warmen Kristall-Grotte (639 Hz).",
            descriptionEn = "Unwinds voice, ears and attention after back-to-back calls: soothing summer-night rain and 12 to 7.5 Hz alpha-theta inside warm Crystal Grotto (639 Hz).",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v17_mm_1", "Stimmen-Lärm abspülen", 6, 12.0f, 8.8f, 319.5f, 0.52f),
                stage("v17_mm_2", "Reiz-Ausgleich (7,5 Hz)", 11, 8.8f, 7.5f, 319.5f, 0.52f),
                stage("v17_mm_3", "Klarer Neustart (9,8 Hz)", 5, 7.5f, 9.8f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 45
        )
    )
}
