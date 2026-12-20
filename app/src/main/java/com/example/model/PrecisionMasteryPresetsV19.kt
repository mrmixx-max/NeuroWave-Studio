package com.example.model

/**
 * Vol. 19 — Precision Craft, Law, Clinical, Sovereignty & Detox Suites (32 neue Mehrphasen-Programme):
 *   A. Recht, Forensik, Medizin & Diagnostik (6 — FOCUS 3, COGNITION 3)
 *   B. Souveränität, Diplomatie & Krisenführung (6 — SOVEREIGN 4, LEADERSHIP 2)
 *   C. Forschung, Tiefenanalyse & Strategie (6 — DEPTH 3, EXECUTIVE 3)
 *   D. Handwerk, Präzisions-Flow & Reiz-Detox (6 — FLOW 2, DIGITAL_DETOX 4)
 *   E. Energie & Balance (4 — ENERGY 2, EQUILIBRIUM 2)
 *   F. Gesundheit, Schlaf & Weiterbildung (4 — HEALTH 2, SLEEP 1, LEARNING 1)
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_precision_v19.rs`.
 */
object PrecisionMasteryPresetsV19 {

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
        // A. RECHT, FORENSIK, MEDIZIN & DIAGNOSTIK — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v19_px_forensik_spurensuche",
            name = "Forensische Beweisprüfung & Detailblick",
            nameEn = "Forensic Evidence Review & Detail Eye",
            category = ProgramCategory.FOCUS,
            description = "Für lückenlose Akten-, Log- und Spurenanalyse: klares, ruhiges 11,5 → 14,5 Hz SMR-Low-Beta über Diamant-Logos (741 Hz) schärft die Fehlererkennung ohne Hektik.",
            descriptionEn = "Built for exhaustive dossier, log, and trace review: calm, crisp 11.5 to 14.5 Hz SMR-low-beta atop Diamond Logos (741 Hz) sharpens anomaly detection without haste.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v19_fs_1", "Blick ruhig fokussieren", 6, 11.5f, 13.0f, 185.25f, 0.50f),
                stage("v19_fs_2", "Detail-Prüfung (14,5 Hz)", 22, 13.0f, 14.5f, 370.5f, 0.45f),
                stage("v19_fs_3", "Befund sauber sichern", 7, 14.5f, 12.0f, 185.25f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v19_px_radiologie_bildschau",
            name = "Diagnostische Bildbetrachtung & Kontrast",
            nameEn = "Diagnostic Image Scanning & Contrast",
            category = ProgramCategory.FOCUS,
            description = "Unterstützt konzentriertes Mustererkennen an hochauflösenden Monitoren: ausgewogenes 10,5 → 13,8 Hz Alpha-SMR auf Pulsar-Regeneration (285 Hz) schont die Augen.",
            descriptionEn = "Supports steady pattern recognition across high-resolution diagnostic screens: balanced 10.5 to 13.8 Hz alpha-SMR on Pulsar Regeneration (285 Hz) reduces visual strain.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_rb_1", "Sehfeld entspannen", 5, 10.5f, 12.2f, 142.5f, 0.50f),
                stage("v19_rb_2", "Muster-Scannen (13,8 Hz)", 20, 12.2f, 13.8f, 285f, 0.46f),
                stage("v19_rb_3", "Ergebnis abgleichen", 5, 13.8f, 12.0f, 142.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 29
        ),
        BrainwavePreset(
            id = "v19_px_schriftsatz_praezision",
            name = "Juristischer Schriftsatz & Logik-Schliff",
            nameEn = "Legal Brief Drafting & Precision Logic",
            category = ProgramCategory.FOCUS,
            description = "Fördert präzise Formulierung, saubere Subsumtion und lückenlose Argumentation: fokussiertes 12 → 14,8 Hz Beta mit Schwert der Klarheit (528 Hz).",
            descriptionEn = "Refines exact phrasing, structured legal reasoning, and airtight argumentation: focused 12 to 14.8 Hz low-beta paired with Sword of Clarity (528 Hz).",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v19_sp_1", "Gliederung ordnen", 7, 12.0f, 13.5f, 264f, 0.48f),
                stage("v19_sp_2", "Argumentations-Tiefe (14,8 Hz)", 24, 13.5f, 14.8f, 264f, 0.45f),
                stage("v19_sp_3", "Wortlaut schärfen", 9, 14.8f, 11.2f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v19_px_differential_diagnose",
            name = "Differenzialdiagnose & Hypothesen-Test",
            nameEn = "Differential Diagnosis & Synthesis",
            category = ProgramCategory.COGNITION,
            description = "Verbindet breite Einzelsymptome zu schlüssigen Hypothesen: 11 → 15,2 Hz mit dezenter 40-Hz-Gamma-Kopplung über dem klaren Omniscience-Halo (741 Hz).",
            descriptionEn = "Connects disparate findings into coherent clinical hypotheses: 11 to 15.2 Hz with gentle 40 Hz gamma coupling above the crisp Omniscience Halo (741 Hz).",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v19_dd_1", "Fakten breit erfassen", 6, 11.0f, 13.0f, 185.25f, 0.48f),
                stage("v19_dd_2", "Synthese-Kopplung (40 Hz)", 16, 13.0f, 15.2f, 370.5f, 0.44f, gamma = true),
                stage("v19_dd_3", "Prioritäten prüfen", 6, 15.2f, 11.5f, 185.25f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v19_px_epidemiologie_statistik",
            name = "Biostatistik & Kritische Studienlektüre",
            nameEn = "Biostatistics & Critical Study Appraisal",
            category = ProgramCategory.COGNITION,
            description = "Schärft den Blick für Methodik, Störfaktoren und Konfidenzintervalle: ruhige 12 → 16 Hz Beta-Kohärenz auf dem reinen Astral-Schachbrett (432 Hz).",
            descriptionEn = "Sharpens scrutiny for methodology, confounders, and confidence intervals: calm 12 to 16 Hz beta coherence resting on the pure Astral Chessboard (432 Hz).",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v19_es_1", "Studiendesign prüfen", 7, 12.0f, 14.0f, 216f, 0.48f),
                stage("v19_es_2", "Daten & Effekte (16 Hz)", 20, 14.0f, 16.0f, 432f, 0.44f),
                stage("v19_es_3", "Schlussfolgerung abrunden", 8, 16.0f, 11.5f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v19_px_ethik_dilemma_abwaegung",
            name = "Medizin- & KI-Ethik · Ruhige Abwägung",
            nameEn = "Bioethics & AI Governance Reflection",
            category = ProgramCategory.COGNITION,
            description = "Öffnet Raum für vielschichtige Verantwortung und faire Abwägung: Seelen-Spiegel (852 Hz) begleitet einen Bogen von 9,8 über 7,4 auf 10,8 Hz.",
            descriptionEn = "Creates room for nuanced responsibility and balanced judgment: Soul Mirror (852 Hz) guides a calm arc from 9.8 through 7.4 to 10.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_ed_1", "Perspektiven weiten", 7, 9.8f, 8.0f, 213f, 0.52f),
                stage("v19_ed_2", "Werte abwägen (7,4 Hz)", 15, 8.0f, 7.4f, 213f, 0.54f),
                stage("v19_ed_3", "Position klar fassen", 8, 7.4f, 10.8f, 213f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 15
        ),

        // =========================================================================
        // B. SOUVERÄNITÄT, DIPLOMATIE & KRISENFÜHRUNG — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v19_px_aufsichtsrat_mandat",
            name = "Aufsichtsrats-Präsenz & Souveränität",
            nameEn = "Boardroom Stewardship & Gravitas",
            category = ProgramCategory.SOVEREIGN,
            description = "Unaufgeregte Autorität vor kritischen Gremien: der tiefe Eiserne Thron (174 Hz) trägt ruhiges 11,5 → 13,2 → 10,5 Hz Alpha-SMR für klare, knappe Sätze.",
            descriptionEn = "Unflappable authority before demanding boards: monumental Iron Throne (174 Hz) underpins 11.5 to 13.2 to 10.5 Hz alpha-SMR for crisp, measured statements.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_am_1", "Standfestigkeit sammeln", 6, 11.5f, 12.2f, 87f, 0.52f),
                stage("v19_am_2", "Souveräner Fokus (13,2 Hz)", 12, 12.2f, 13.2f, 174f, 0.48f),
                stage("v19_am_3", "Gelassen auftreten", 6, 13.2f, 10.5f, 87f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 7
        ),
        BrainwavePreset(
            id = "v19_px_pressekonferenz_ruhe",
            name = "Pressekonferenz & Ruhige Schlagfertigkeit",
            nameEn = "Press Conference Composure & Poise",
            category = ProgramCategory.SOVEREIGN,
            description = "Hält Puls und Stimme unter Scheinwerferlicht stabil: Diamant-Bastion (174 Hz) mit 11 → 12,6 → 10,2 Hz erdet vor harten Rückfragen.",
            descriptionEn = "Keeps pulse and voice steady under media spotlights: Diamond Bastion (174 Hz) with 11 to 12.6 to 10.2 Hz anchors you ahead of tough questions.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_pk_1", "Druck abfließen lassen", 5, 11.0f, 9.8f, 87f, 0.52f),
                stage("v19_pk_2", "Wache Gelassenheit (12,6 Hz)", 10, 9.8f, 12.6f, 174f, 0.48f),
                stage("v19_pk_3", "Klare Präsenz halten", 5, 12.6f, 10.2f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v19_px_schiedsgericht_ruhe",
            name = "Schiedsgericht & Unbestechliches Urteil",
            nameEn = "Arbitration & Unbiased Judgment",
            category = ProgramCategory.SOVEREIGN,
            description = "Neutralität bei hohen Einsätzen: Szepter-Macht (396 Hz) stabilisiert mit 10,8 → 12 → 9,8 Hz eine ruhige, vorurteilsfreie Wahrnehmung.",
            descriptionEn = "Steady neutrality when the stakes run high: Scepter Power (396 Hz) holds 10.8 to 12 to 9.8 Hz to sustain calm, even-handed perception.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_sg_1", "Neutralität einnehmen", 6, 10.8f, 11.4f, 198f, 0.50f),
                stage("v19_sg_2", "Ruhiges Abwägen (12 Hz)", 14, 11.4f, 12.0f, 297f, 0.48f),
                stage("v19_sg_3", "Klares Urteil tragen", 6, 12.0f, 9.8f, 198f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 17
        ),
        BrainwavePreset(
            id = "v19_px_diplomatie_hochrangig",
            name = "Internationale Diplomatie & Brückenbau",
            nameEn = "High-Level Diplomacy & Bridge Building",
            category = ProgramCategory.SOVEREIGN,
            description = "Verbindet feste eigene Haltung mit feinem Gespür für Zwischentöne: bilaterale 10 → 11,8 → 9,6 Hz auf Venus-Diplomatie (639 Hz).",
            descriptionEn = "Pairs firm boundaries with fine sensitivity to subtext: bilateral 10 to 11.8 to 9.6 Hz riding on Venus Diplomacy (639 Hz).",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v19_dh_1", "Stimme & Atem senken", 6, 10.0f, 9.6f, 159.75f, 0.52f),
                stage("v19_dh_2", "Empathische Klarheit (11,8 Hz)", 14, 9.6f, 11.8f, 319.5f, 0.48f),
                stage("v19_dh_3", "Brücken öffnen", 6, 11.8f, 9.6f, 159.75f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v19_px_retrospektive_sicherheit",
            name = "Team-Retrospektive & Vertrauensklima",
            nameEn = "Team Retrospective & Open Trust",
            category = ProgramCategory.LEADERSHIP,
            description = "Bereitet auf ehrliches Lernen ohne Schuldzuweisung vor: Kristall-Grotte (639 Hz) und sanfte 9,5 → 10,8 → 10 Hz Alpha-Wärme öffnen konstruktiven Dialog.",
            descriptionEn = "Prepares leaders for blameless, candid reflection: Crystal Grotto (639 Hz) and warm 9.5 to 10.8 to 10 Hz alpha foster constructive dialogue.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_rs_1", "Anspannung ablegen", 5, 9.5f, 8.8f, 159.75f, 0.52f),
                stage("v19_rs_2", "Offenes Zuhören (10,8 Hz)", 12, 8.8f, 10.8f, 319.5f, 0.50f),
                stage("v19_rs_3", "Lernen bündeln", 5, 10.8f, 10.0f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 45
        ),
        BrainwavePreset(
            id = "v19_px_nachfolge_uebergabe",
            name = "Nachfolge- & Mandatsübergabe-Klarheit",
            nameEn = "Succession & Mandate Handover Clarity",
            category = ProgramCategory.LEADERSHIP,
            description = "Hilft, Verantwortung geordnet loszulassen oder souverän zu übernehmen: Imperial-Samt (174 Hz) mit 10,2 → 12,2 → 10 Hz für Weitblick und Würde.",
            descriptionEn = "Helps you release or accept responsibility with poise: Imperial Velvet (174 Hz) with 10.2 to 12.2 to 10 Hz supports foresight and steadiness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_nu_1", "Rückblick würdigen", 6, 10.2f, 9.2f, 87f, 0.52f),
                stage("v19_nu_2", "Schlüsselwissen ordnen", 13, 9.2f, 12.2f, 174f, 0.48f),
                stage("v19_nu_3", "Klar übergeben", 6, 12.2f, 10.0f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 13
        ),

        // =========================================================================
        // C. FORSCHUNG, TIEFENANALYSE & STRATEGIE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v19_px_erstprinzipien_tiefgang",
            name = "Erstprinzipien-Denkraum & Grundfragen",
            nameEn = "First-Principles Deep Thinking",
            category = ProgramCategory.DEPTH,
            description = "Entblättert Annahmen bis zum tragenden Kern: Akasha-Archiv (528 Hz) begleitet eine tiefe Schleife von 9,2 → 5,6 → 9,8 Hz für radikale Klarheit.",
            descriptionEn = "Strips assumptions back to their bedrock: Akasha Archive (528 Hz) guides a deep arc from 9.2 through 5.6 to 9.8 Hz for foundational clarity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_ep_1", "Gewohnheitsdenken lösen", 8, 9.2f, 6.8f, 132f, 0.52f),
                stage("v19_ep_2", "Grundfragen-Tiefe (5,6 Hz)", 18, 6.8f, 5.6f, 264f, 0.54f),
                stage("v19_ep_3", "Klare Struktur heben", 8, 5.6f, 9.8f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v19_px_systemtheorie_muster",
            name = "Systemtheorie & Rückkopplungs-Schleifen",
            nameEn = "Systems Thinking & Feedback Loops",
            category = ProgramCategory.DEPTH,
            description = "Macht komplexe Wechselwirkungen und Engpässe intuitiv erfassbar: Paradox-Äther (417 Hz) trägt fließende 10 → 6,4 → 10,5 Hz Theta-Alpha-Bewegung.",
            descriptionEn = "Makes tangled dependencies and bottlenecks easier to grasp: Paradox Aether (417 Hz) carries fluid 10 to 6.4 to 10.5 Hz theta-alpha insight.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v19_sm_1", "Zoom auf das Ganze", 7, 10.0f, 7.6f, 104.25f, 0.52f),
                stage("v19_sm_2", "Schleifen erkennen (6,4 Hz)", 16, 7.6f, 6.4f, 208.5f, 0.54f),
                stage("v19_sm_3", "Hebelpunkte notieren", 7, 6.4f, 10.5f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 5
        ),
        BrainwavePreset(
            id = "v19_px_strategische_stille",
            name = "Strategische Jahresklausur & Weitblick",
            nameEn = "Annual Strategy Retreat & Horizon",
            category = ProgramCategory.DEPTH,
            description = "Ausgedehnte Stille jenseits des Tagesgeschäfts: Krone der Einsamkeit (136,1 Hz) vertieft den Blick von 8,8 auf ruhige 5,2 Hz und kehrt klar zurück.",
            descriptionEn = "Unhurried stillness beyond daily noise: Crown of Solitude (136.1 Hz) widens perspective from 8.8 down to quiet 5.2 Hz before returning clear-eyed.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_st_1", "Tagesgeschäft verlassen", 9, 8.8f, 6.5f, 68.05f, 0.52f),
                stage("v19_st_2", "Horizont-Stille (5,2 Hz)", 22, 6.5f, 5.2f, 136.1f, 0.55f),
                stage("v19_st_3", "Leitlinien schärfen", 9, 5.2f, 9.5f, 136.1f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v19_px_quartals_review_fokus",
            name = "Quartalsreview & Kennzahlen-Klarheit",
            nameEn = "Quarterly Review & KPI Precision",
            category = ProgramCategory.EXECUTIVE,
            description = "Zügige, nüchterne Auswertung von Umsatz-, Ziel- und Abweichungsdaten: Aura Solaris (528 Hz) und 12 → 15 → 11,5 Hz Beta halten den Fokus hellwach.",
            descriptionEn = "Brisk, objective review of revenue, goals, and variance reports: Aura Solaris (528 Hz) with 12 to 15 to 11.5 Hz keeps analytical focus crisp.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v19_qr_1", "Datenbasis sichten", 6, 12.0f, 13.8f, 132f, 0.48f),
                stage("v19_qr_2", "Abweichungen prüfen (15 Hz)", 18, 13.8f, 15.0f, 264f, 0.44f),
                stage("v19_qr_3", "Maßnahmen festlegen", 6, 15.0f, 11.5f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v19_px_kapitalallokation_klar",
            name = "Kapitalallokation & Risiko-Disziplin",
            nameEn = "Capital Allocation & Risk Discipline",
            category = ProgramCategory.EXECUTIVE,
            description = "Kühlt Euphorie und Panik gleichermaßen ab: Majestät-Feuer (396 Hz) begleitet präzises 11,5 → 14,2 → 10,8 Hz für nüchterne Investitionsentscheidungen.",
            descriptionEn = "Tempers both euphoria and fear equally: Majesty Fire (396 Hz) guides steady 11.5 to 14.2 to 10.8 Hz for disciplined allocation decisions.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v19_ka_1", "Emotionen entkoppeln", 6, 11.5f, 12.5f, 198f, 0.50f),
                stage("v19_ka_2", "Szenario-Abwägung (14,2 Hz)", 18, 12.5f, 14.2f, 198f, 0.46f),
                stage("v19_ka_3", "Entscheidung verankern", 6, 14.2f, 10.8f, 198f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 10
        ),
        BrainwavePreset(
            id = "v19_px_stakeholder_allianz",
            name = "Stakeholder-Ausrichtung & Konsens",
            nameEn = "Stakeholder Alignment & Consensus",
            category = ProgramCategory.EXECUTIVE,
            description = "Hilft, widersprüchliche Interessen früh zu harmonisieren: Schöpfer-Licht (528 Hz) und ausgewogenes 10,5 → 12,5 → 10 Hz Alpha-SMR stärken Übersicht.",
            descriptionEn = "Helps reconcile competing priorities early: Creator Light (528 Hz) and balanced 10.5 to 12.5 to 10 Hz alpha-SMR reinforce clear oversight.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_sa_1", "Interessen abbilden", 6, 10.5f, 11.5f, 264f, 0.50f),
                stage("v19_sa_2", "Schnittmenge finden (12,5 Hz)", 13, 11.5f, 12.5f, 330f, 0.48f),
                stage("v19_sa_3", "Klaren Fahrplan senden", 6, 12.5f, 10.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 20
        ),

        // =========================================================================
        // D. HANDWERK, PRÄZISIONS-FLOW & REIZ-DETOX — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v19_px_uhrmacher_feinmotorik",
            name = "Feinmechanik & Ruhige Hände",
            nameEn = "Precision Craft & Steady Hands",
            category = ProgramCategory.FLOW,
            description = "Für Uhrmacherei, Modellbau, Laborpipetten oder Kalligrafie: der stille Lotus-Teich (417 Hz) stabilisiert bei 11,2 → 12,8 → 11,5 Hz ruhige Feinmotorik.",
            descriptionEn = "Tailored for watchmaking, model work, pipetting, or calligraphy: still Moonlit Lotus Pond (417 Hz) steadies fine motor control at 11.2 to 12.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_uf_1", "Hände & Atem beruhigen", 5, 11.2f, 12.0f, 208.5f, 0.50f),
                stage("v19_uf_2", "Präzisions-SMR (12,8 Hz)", 20, 12.0f, 12.8f, 208.5f, 0.48f),
                stage("v19_uf_3", "Abschluss sauber prüfen", 5, 12.8f, 11.5f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v19_px_prototyp_werkstatt",
            name = "Werkstatt-Flow & Prototypenbau",
            nameEn = "Workshop Flow & Rapid Prototyping",
            category = ProgramCategory.FLOW,
            description = "Verbindet taktile Materialarbeit mit praktischem Tüfteln: Materie-Verdichtung (417 Hz) hält über 10,8 → 13,5 → 11 Hz entspannte Schaffenskraft.",
            descriptionEn = "Unites hands-on fabrication with nimble problem solving: Matter Condensation (417 Hz) sustains tactile making across 10.8 to 13.5 to 11 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v19_pw_1", "Arbeitsplatz einnehmen", 5, 10.8f, 12.0f, 104.25f, 0.50f),
                stage("v19_pw_2", "Taktiler Flow (13,5 Hz)", 22, 12.0f, 13.5f, 208.5f, 0.46f),
                stage("v19_pw_3", "Nächsten Test vorbereiten", 6, 13.5f, 11.0f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 21
        ),
        BrainwavePreset(
            id = "v19_px_post_call_schirm_reset",
            name = "Videocall-Nachruhe & Reiz-Abbau",
            nameEn = "Post-Call Screen Unwind & Reset",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Löst digitale Überflutung nach langen Kamera-Meetings: Mooswald-Dämmerung (256 Hz) senkt von 11 auf ruhige 7,83 Hz Schumann-Resonanz.",
            descriptionEn = "Clears digital overload after back-to-back video calls: Moss Forest Dawn (256 Hz) eases attention from 11 down to grounding 7.83 Hz Schumann calm.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_pc_1", "Kamera-Druck abstreifen", 4, 11.0f, 8.8f, 128f, 0.52f),
                stage("v19_pc_2", "Schumann-Pause (7,83 Hz)", 8, 8.8f, 7.83f, 256f, 0.52f),
                stage("v19_pc_3", "Frisch zurückkehren", 3, 7.83f, 9.2f, 256f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 44
        ),
        BrainwavePreset(
            id = "v19_px_nachrichten_fasten_abend",
            name = "Nachrichten-Fasten am Feierabend",
            nameEn = "Evening News Fast & Decompression",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Schützt die Abendstunden vor Alarm-Feeds und Endlos-Scrollen: warmes Vulkan-Herz (174 Hz) führt sanft von 10 über 6,8 zu ruhigen 8 Hz.",
            descriptionEn = "Shields your evening from alert feeds and doomscrolling: warm Volcanic Hearth (174 Hz) gently guides you from 10 through 6.8 to calm 8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_nf_1", "Feeds bewusst schließen", 5, 10.0f, 8.0f, 87f, 0.54f),
                stage("v19_nf_2", "Wärme-Ruhe (6,8 Hz)", 12, 8.0f, 6.8f, 174f, 0.55f),
                stage("v19_nf_3", "Analog ankommen", 5, 6.8f, 8.0f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 50
        ),
        BrainwavePreset(
            id = "v19_px_analog_notizbuch_klarheit",
            name = "Analoges Notizbuch & Stilles Denken",
            nameEn = "Analog Notebook & Unplugged Clarity",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Ideal zum Schreiben auf Papier ohne Benachrichtigungen: Äther-Regen (741 Hz) begleitet ungestörte 9,8 → 8,2 → 9,6 Hz Alpha-Präsenz.",
            descriptionEn = "Ideal for pen-and-paper reflection free of notifications: Aether Rain (741 Hz) accompanies quiet 9.8 to 8.2 to 9.6 Hz alpha presence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_an_1", "Geräte beiseitelegen", 5, 9.8f, 8.6f, 185.25f, 0.52f),
                stage("v19_an_2", "Papier-Ruhe (8,2 Hz)", 15, 8.6f, 8.2f, 370.5f, 0.52f),
                stage("v19_an_3", "Gedanken schließen", 5, 8.2f, 9.6f, 185.25f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v19_px_wochenend_offline_anker",
            name = "Wochenend-Offline-Einstieg & Weite",
            nameEn = "Weekend Offline Transition & Space",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Setzt einen deutlichen Schnitt zwischen Arbeitswoche und Freizeit: Atlantis-Tiefsee (174 Hz) senkt von 9,5 über 7,2 auf weite 8,8 Hz Erholungsruhe.",
            descriptionEn = "Draws a clean boundary between the workweek and rest: Atlantis Abyss (174 Hz) eases tension from 9.5 through 7.2 to open 8.8 Hz ease.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v19_wo_1", "Woche ausklingen lassen", 6, 9.5f, 7.6f, 87f, 0.54f),
                stage("v19_wo_2", "Tiefsee-Weite (7,2 Hz)", 12, 7.6f, 7.2f, 174f, 0.54f),
                stage("v19_wo_3", "Freizeit begrüßen", 4, 7.2f, 8.8f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 42
        ),

        // =========================================================================
        // E. ENERGIE & BALANCE — 4 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v19_px_fruehdienst_wach_klar",
            name = "Frühdienst-Start · Wach ohne Koffeinspitze",
            nameEn = "Early-Shift Calm Ignition",
            category = ProgramCategory.ENERGY,
            description = "Sanfter, zügiger Start vor Morgendämmerung: Aurora Borealis (528 Hz) weckt von 9,5 zügig auf klare 16,5 → 14,2 Hz Wachheit ohne Nervosität.",
            descriptionEn = "Crisp, gentle ignition before dawn: Aurora Borealis (528 Hz) wakes attention cleanly from 9.5 to 16.5 and settles at poised 14.2 Hz alertness.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v19_fd_1", "Wach aufstehen (12 Hz)", 4, 9.5f, 13.0f, 264f, 0.48f),
                stage("v19_fd_2", "Klare Präsenz (16,5 Hz)", 8, 13.0f, 16.5f, 528f, 0.42f),
                stage("v19_fd_3", "Ruhiges Tempo halten", 4, 16.5f, 14.2f, 264f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v19_px_sprint_zwischen_meetings",
            name = "12-Min.-Energiebrücke zwischen Terminen",
            nameEn = "12-Min Between-Meetings Recharge",
            category = ProgramCategory.ENERGY,
            description = "Kompakter Reset für volle Kalendertage: Sternennebel Lydian (432 Hz) richtet den Geist in zwölf Minuten von 10 über 15,5 auf wache 13,5 Hz neu aus.",
            descriptionEn = "Compact recharge for packed calendars: Nebula Lydian (432 Hz) lifts and resets attention in twelve minutes from 10 to 15.5 and steady 13.5 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v19_sm2_1", "Vortermin loslassen", 3, 10.0f, 12.5f, 216f, 0.48f),
                stage("v19_sm2_2", "Frische Wachheit (15,5 Hz)", 6, 12.5f, 15.5f, 432f, 0.44f),
                stage("v19_sm2_3", "Klar starten", 3, 15.5f, 13.5f, 216f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v19_px_stimme_resonanz_aufwaermen",
            name = "Stimm- & Atemresonanz vor Auftritten",
            nameEn = "Vocal & Breath Resonance Prep",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Lockert Kiefer, Brustkorb und Stimmführung vor Vorträgen oder Moderation: Seraphim-Kathedrale (963 Hz) balanciert sanft 9,6 → 11,2 → 10,4 Hz.",
            descriptionEn = "Frees jaw, chest, and vocal projection before talks or hosting: Seraphim Cathedral (963 Hz) gently balances 9.6 to 11.2 to 10.4 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_vr_1", "Kiefer & Schultern lösen", 4, 9.6f, 10.2f, 240.75f, 0.52f),
                stage("v19_vr_2", "Atem-Weite (11,2 Hz)", 8, 10.2f, 11.2f, 481.5f, 0.50f),
                stage("v19_vr_3", "Tragfähige Ruhe", 4, 11.2f, 10.4f, 240.75f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 46
        ),
        BrainwavePreset(
            id = "v19_px_heimweg_rollenwechsel",
            name = "Rollenwechsel nach dem Dienst",
            nameEn = "Post-Shift Role Switch & Grounding",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Hilft Pflege-, Praxis- und Einsatzkräften, Verantwortung am Arbeitsplatz zu lassen: Gaia-Vagus (125,28 Hz) erdet sanft von 10,5 auf 7,83 → 9 Hz.",
            descriptionEn = "Helps clinicians and shift workers leave the job at work: Gaia Vagus (125.28 Hz) grounds attention from 10.5 down to 7.83 and steady 9 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v19_hr_1", "Dienst gedanklich schließen", 5, 10.5f, 8.4f, 125.28f, 0.52f),
                stage("v19_hr_2", "Erdung (7,83 Hz)", 9, 8.4f, 7.83f, 125.28f, 0.54f),
                stage("v19_hr_3", "Privat ankommen", 4, 7.83f, 9.0f, 250.56f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 28
        ),

        // =========================================================================
        // F. GESUNDHEIT, SCHLAF & WEITERBILDUNG — 4 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v19_px_tinnitus_maskierung_sanft",
            name = "Sanfte Hör-Entlastung & Maskierung",
            nameEn = "Gentle Auditory Soothing & Masking",
            category = ProgramCategory.HEALTH,
            description = "Wohltuend gedämpfte Klangdecke ohne scharfe Spitzen: Zell-Nektar (285 Hz) mit samtigen Vokal-Formanten und ruhigem 9,5 → 7,5 → 8,5 Hz Alpha-Theta.",
            descriptionEn = "Softly contoured sound blanket free of harsh peaks: Cellular Nectar (285 Hz) with velvety vowel formants and gentle 9.5 to 7.5 to 8.5 Hz calm.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_tm_1", "Ohr sanft umhüllen", 6, 9.5f, 8.0f, 142.5f, 0.54f),
                stage("v19_tm_2", "Weiche Ruhe (7,5 Hz)", 14, 8.0f, 7.5f, 285f, 0.55f),
                stage("v19_tm_3", "Entlastet ausklingen", 5, 7.5f, 8.5f, 142.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.34f,
            divineSphereIndex = 25
        ),
        BrainwavePreset(
            id = "v19_px_kopf_entlastung_kuehl",
            name = "Kühle Stirn & Spannungs-Entlastung",
            nameEn = "Tension Ease & Cool Quiet Relief",
            category = ProgramCategory.HEALTH,
            description = "Sanfter, weiter Klangraum für überreizte Kopftage: Galaxis-Schleier (852 Hz) senkt behutsam von 9,2 auf 6,2 Hz und hebt weich auf 7,83 Hz.",
            descriptionEn = "Spacious, cool sonic sanctuary for overstimulated heads: Galactic Veil (852 Hz) eases gently from 9.2 to 6.2 Hz before rising to soft 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_ke_1", "Stirn & Augen weiten", 6, 9.2f, 7.2f, 106.5f, 0.54f),
                stage("v19_ke_2", "Tiefe Kühlung (6,2 Hz)", 14, 7.2f, 6.2f, 213f, 0.55f),
                stage("v19_ke_3", "Leichte Klarheit", 5, 6.2f, 7.83f, 213f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.32f,
            divineSphereIndex = 49
        ),
        BrainwavePreset(
            id = "v19_px_bereitschaft_schnelleinschlaf",
            name = "Bereitschafts-Pause & Tiefes Einschlafen",
            nameEn = "On-Call Rapid Rest & Sleep Descent",
            category = ProgramCategory.SLEEP,
            description = "Nutzt kurze Ruhefenster in Bereitschaft oder Nachtschicht effektiv: Königsnacht-Delta (136,1 Hz) führt behutsam von 9,5 über 3,2 auf ruhige 1,8 Hz.",
            descriptionEn = "Makes short on-call or night-shift rest windows count: Royal Night Delta (136.1 Hz) guides you smoothly from 9.5 through 3.2 down to steady 1.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v19_bs_1", "Alarmspannung senken", 5, 9.5f, 4.8f, 136.1f, 0.54f),
                stage("v19_bs_2", "Rascher Abstieg (3,2 Hz)", 10, 4.8f, 2.6f, 68.05f, 0.55f),
                stage("v19_bs_3", "Erholsames Delta (1,8 Hz)", 15, 2.6f, 1.8f, 68.05f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.34f,
            divineSphereIndex = 27
        ),
        BrainwavePreset(
            id = "v19_px_weiterbildung_zertifikat",
            name = "Zertifikats-Lernblock & Aktiver Abruf",
            nameEn = "Certification Study & Active Recall",
            category = ProgramCategory.LEARNING,
            description = "Optimiert für berufliche Weiterbildung neben dem Job: Elysium-Horizont (528 Hz) verbindet 11,2 → 14,5 Hz mit 40-Hz-Gamma für langlebiges Fachwissen.",
            descriptionEn = "Tailored for upskilling alongside full-time work: Elysium Horizon (528 Hz) pairs 11.2 to 14.5 Hz with 40 Hz gamma to lock durable expertise.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v19_wz_1", "Stoff strukturieren", 6, 11.2f, 12.8f, 264f, 0.48f),
                stage("v19_wz_2", "Abruf & Vernetzung (40 Hz)", 18, 12.8f, 14.5f, 528f, 0.44f, gamma = true),
                stage("v19_wz_3", "Kernregeln sichern", 6, 14.5f, 11.0f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 52
        )
    )
}
