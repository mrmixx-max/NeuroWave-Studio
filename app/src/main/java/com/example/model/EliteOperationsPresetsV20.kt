package com.example.model

/**
 * Vol. 20 — Elite Operations, Science, Arts, Governance & Contemplation (35 neue Mehrphasen-Programme):
 *   A. Luftfahrt, Schifffahrt, Leitstellen & Einsatzleitung (6 — FOCUS 2, SOVEREIGN 1, THERAPIE 1, ENERGY 1, LEADERSHIP 1)
 *   B. Quant, Ingenieurwesen, Klima & Biotechnologie (6 — COGNITION 2, FLOW 2, FOCUS 1, LEARNING 1)
 *   C. Verlags-, Bühnen-, Architektur- & Kulturprofis (5 — CREATIVITY 3, DEPTH 1, COGNITION 1)
 *   D. Gründung, Governance, Verhandlung & Ethik (6 — EXECUTIVE 3, SOVEREIGN 1, ENERGY 1, LEADERSHIP 1)
 *   E. Stille, Achtsamkeit, Kontemplation & Tiefenreflexion (6 — MEDITATION 4, DEPTH 2)
 *   F. Gesundheit, Digital-Detox, Balance & Schlaf (6 — HEALTH 2, DIGITAL_DETOX 2, EQUILIBRIUM 1, SLEEP 1)
 *
 * Meilenstein: 565 + 35 = 600 eingebaute Mehrphasen-Programme,
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_elite_v20.rs`.
 */
object EliteOperationsPresetsV20 {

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
        // A. LUFTFAHRT, SCHIFFFAHRT, LEITSTELLEN & EINSATZLEITUNG — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v20_el_fluglotse_sektorwechsel",
            name = "Flugverkehrskontrolle & Sektor-Übersicht",
            nameEn = "Air Traffic Sector Awareness",
            category = ProgramCategory.FOCUS,
            description = "Kühl-klare Situationswahrnehmung für anspruchsvolle Überwachungs- und Koordinationsblöcke: 11,5 → 13,8 → 12 Hz SMR-Beta über Diamant-Logos (741 Hz).",
            descriptionEn = "Cool, crisp situational awareness for demanding monitoring and coordination shifts: 11.5 to 13.8 to 12 Hz SMR-beta above Diamond Logos (741 Hz).",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v20_fl_1", "Sektor-Lage erfassen", 5, 11.5f, 12.6f, 185.25f, 0.48f),
                stage("v20_fl_2", "Präzisions-Wachheit (13,8 Hz)", 18, 12.6f, 13.8f, 370.5f, 0.45f),
                stage("v20_fl_3", "Übergabe stabil halten", 5, 13.8f, 12.0f, 185.25f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v20_el_seefahrt_nachtwache",
            name = "Brückenwache & Nachtnavigation",
            nameEn = "Bridge Watch & Night Navigation",
            category = ProgramCategory.FOCUS,
            description = "Gleichmäßige, blendfreie Konzentration in langen Nacht- und Kontrollwachen: Atlantis-Tiefsee (174 Hz) hält sanfte 10,8 → 13 → 11,4 Hz ohne Überreizung.",
            descriptionEn = "Even, gentle vigilance across long night and control watches: Atlantis Abyss (174 Hz) holds steady 10.8 to 13 to 11.4 Hz without overstimulation.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_sn_1", "Dunkelblick einstimmen", 6, 10.8f, 12.0f, 87f, 0.52f),
                stage("v20_sn_2", "Ruhige Wachsamkeit (13 Hz)", 22, 12.0f, 13.0f, 174f, 0.48f),
                stage("v20_sn_3", "Wachwechsel abrunden", 6, 13.0f, 11.4f, 87f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 42
        ),
        BrainwavePreset(
            id = "v20_el_leitstelle_krisenruhe",
            name = "Leitstelle & Einsatztaktische Ruhe",
            nameEn = "Dispatch & Incident Command Calm",
            category = ProgramCategory.SOVEREIGN,
            description = "Hält Stimme, Priorisierung und Lagebild auch bei Zeitdruck unangreifbar ruhig: Eiserner Thron (174 Hz) trägt 11,2 → 12,8 → 10,5 Hz Alpha-SMR.",
            descriptionEn = "Keeps voice, triage, and situational judgment steady under urgent pressure: Iron Throne (174 Hz) carries 11.2 to 12.8 to 10.5 Hz alpha-SMR.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_lk_1", "Puls ruhig ordnen", 5, 11.2f, 11.8f, 87f, 0.52f),
                stage("v20_lk_2", "Klare Taktik (12,8 Hz)", 14, 11.8f, 12.8f, 174f, 0.48f),
                stage("v20_lk_3", "Souverän halten", 5, 12.8f, 10.5f, 87f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 7
        ),
        BrainwavePreset(
            id = "v20_el_rettung_debriefing",
            name = "Einsatz-Nachbesprechung & Entlastung",
            nameEn = "First-Responder Debrief & Ease",
            category = ProgramCategory.THERAPIE,
            description = "Unterstützt das bewusste Aussteigen nach intensiven Einsätzen: Kristall-Grotte (639 Hz) und bilaterale 9,6 → 6,8 → 9 Hz lösen innere Restanspannung.",
            descriptionEn = "Supports gentle decompression after demanding emergency calls: Crystal Grotto (639 Hz) with bilateral 9.6 to 6.8 to 9 Hz eases residual tension.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v20_rd_1", "Alarmmodus beenden", 6, 9.6f, 7.6f, 159.75f, 0.52f),
                stage("v20_rd_2", "Sicheres Ablegen (6,8 Hz)", 12, 7.6f, 6.8f, 319.5f, 0.54f),
                stage("v20_rd_3", "Stabil zurückkehren", 6, 6.8f, 9.0f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 45
        ),
        BrainwavePreset(
            id = "v20_el_nachtschicht_energie",
            name = "Nachtschicht-Klarheit ohne Überdrehen",
            nameEn = "Night-Shift Steady Alertness",
            category = ProgramCategory.ENERGY,
            description = "Schließt das nächtliche Leistungstief zwischen zwei und vier Uhr sauber ab: Aurora Borealis (528 Hz) weckt klar auf 15,8 Hz und pendelt bei 13,5 Hz ein.",
            descriptionEn = "Bridges the late-night dip between 2 and 4 a.m. smoothly: Aurora Borealis (528 Hz) lifts cleanly to 15.8 Hz before settling at steady 13.5 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v20_ne_1", "Müdigkeit abschütteln", 4, 10.0f, 13.0f, 264f, 0.48f),
                stage("v20_ne_2", "Klare Wachheit (15,8 Hz)", 10, 13.0f, 15.8f, 528f, 0.43f),
                stage("v20_ne_3", "Stabile Schichtkraft", 4, 15.8f, 13.5f, 264f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 41
        ),
        BrainwavePreset(
            id = "v20_el_crew_briefing_ruhe",
            name = "Crew-Briefing & Klare Rollenverteilung",
            nameEn = "Crew Briefing & Role Clarity",
            category = ProgramCategory.LEADERSHIP,
            description = "Führt zu ruhigen, eindeutigen Ansagen im Team: Imperial-Samt (174 Hz) stärkt über 10,5 → 12,2 → 10,2 Hz sicheres Auftreten und klares Zuhören.",
            descriptionEn = "Prepares calm, unambiguous team briefings: Imperial Velvet (174 Hz) reinforces poised direction and attentive listening across 10.5 to 12.2 to 10.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_cb_1", "Kernbotschaft sammeln", 5, 10.5f, 11.4f, 87f, 0.50f),
                stage("v20_cb_2", "Sichere Präsenz (12,2 Hz)", 10, 11.4f, 12.2f, 174f, 0.48f),
                stage("v20_cb_3", "Offener Rückkanal", 5, 12.2f, 10.2f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 13
        ),

        // =========================================================================
        // B. QUANT, INGENIEURWESEN, KLIMA & BIOTECHNOLOGIE — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v20_el_quant_risikomodell",
            name = "Stochastik & Quantitative Modellierung",
            nameEn = "Stochastic & Quantitative Modeling",
            category = ProgramCategory.COGNITION,
            description = "Schärft mehrstufiges Rechnen, Verteilungen und Modell-Intuition: Astral-Schachbrett (432 Hz) verbindet 12 → 15,8 Hz mit 40-Hz-Gamma-Kopplung.",
            descriptionEn = "Sharpens multi-step probability reasoning and model intuition: Astral Chessboard (432 Hz) pairs 12 to 15.8 Hz with 40 Hz gamma coupling.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v20_qr_1", "Annahmen sauber legen", 7, 12.0f, 13.8f, 216f, 0.48f),
                stage("v20_qr_2", "Struktur-Kopplung (40 Hz)", 20, 13.8f, 15.8f, 432f, 0.44f, gamma = true),
                stage("v20_qr_3", "Ergebnisse gegenprüfen", 8, 15.8f, 11.8f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v20_el_biotech_lab_pipettieren",
            name = "Molekularbiologie & Zellkultur-Ruhe",
            nameEn = "Biotech & Cell-Culture Flow",
            category = ProgramCategory.FLOW,
            description = "Für ruhige, reproduzierbare Laborserien unter der Werkbank: sanfter Zell-Nektar (285 Hz) hält 11 → 12,6 → 11,2 Hz gleichmäßig und fokussiert.",
            descriptionEn = "Crafted for steady, repeatable bench work inside laminar flow hoods: gentle Cellular Nectar (285 Hz) sustains 11 to 12.6 to 11.2 Hz poise.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_bl_1", "Protokoll ruhig setzen", 5, 11.0f, 11.8f, 142.5f, 0.50f),
                stage("v20_bl_2", "Präzisions-Fluss (12,6 Hz)", 22, 11.8f, 12.6f, 285f, 0.48f),
                stage("v20_bl_3", "Proben sauber dokumentieren", 5, 12.6f, 11.2f, 142.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 25
        ),
        BrainwavePreset(
            id = "v20_el_klima_energiesystem",
            name = "Energiesystem- & Netzsimulation",
            nameEn = "Grid & Energy Systems Analysis",
            category = ProgramCategory.COGNITION,
            description = "Für gekoppelte Lastfluss-, Speicher- und Klimamodelle: Pulsar-Regeneration (285 Hz) unterstützt dauerhaft klare 11,5 → 14,8 → 11,8 Hz.",
            descriptionEn = "Built for coupled load-flow, storage, and climate simulations: Pulsar Regeneration (285 Hz) sustains clear 11.5 to 14.8 to 11.8 Hz analysis.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v20_ke_1", "Parameter überblicken", 6, 11.5f, 13.0f, 142.5f, 0.48f),
                stage("v20_ke_2", "Modell-Prüfung (14,8 Hz)", 20, 13.0f, 14.8f, 285f, 0.45f),
                stage("v20_ke_3", "Szenarien bündeln", 6, 14.8f, 11.8f, 142.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 29
        ),
        BrainwavePreset(
            id = "v20_el_cad_konstruktion",
            name = "CAD-Konstruktion & Toleranzprüfung",
            nameEn = "CAD Engineering & Tolerance Check",
            category = ProgramCategory.FOCUS,
            description = "Räumliches Konstruieren ohne Hektik: Schwert der Klarheit (528 Hz) mit 11,8 → 14,5 → 11,5 Hz stärkt Maßhaltigkeit und Detaildisziplin.",
            descriptionEn = "Spatial design without visual fatigue: Sword of Clarity (528 Hz) with 11.8 to 14.5 to 11.5 Hz reinforces dimensional accuracy and precision.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_cc_1", "Baugruppe erfassen", 6, 11.8f, 13.2f, 264f, 0.48f),
                stage("v20_cc_2", "Konstruktions-Fokus (14,5 Hz)", 24, 13.2f, 14.5f, 528f, 0.45f),
                stage("v20_cc_3", "Toleranzen abnehmen", 6, 14.5f, 11.5f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v20_el_patent_recherche",
            name = "Patentrecherche & Stand der Technik",
            nameEn = "Patent Search & Prior-Art Mastery",
            category = ProgramCategory.LEARNING,
            description = "Für strukturiertes Sichten zahlreicher Schutzrechts- und Fachquellen: Akasha-Archiv (528 Hz) hält ruhige 11 → 13,8 → 11,2 Hz Aufnahmefähigkeit.",
            descriptionEn = "Designed for thorough review of patent claims and prior-art literature: Akasha Archive (528 Hz) keeps calm 11 to 13.8 to 11.2 Hz retention.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v20_pr_1", "Suchbaum schärfen", 6, 11.0f, 12.2f, 132f, 0.50f),
                stage("v20_pr_2", "Quellenvergleich (13,8 Hz)", 20, 12.2f, 13.8f, 264f, 0.46f),
                stage("v20_pr_3", "Abgrenzung sichern", 6, 13.8f, 11.2f, 132f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v20_el_robotik_feinabstimmung",
            name = "Robotik- & Sensor-Kalibrierung",
            nameEn = "Robotics & Sensor Calibration",
            category = ProgramCategory.FLOW,
            description = "Geduldige Feinabstimmung von Regelkreisen, Aktoren und Latenz: Materie-Verdichtung (417 Hz) trägt präzisen 11,2 → 13,2 → 11 Hz Flow.",
            descriptionEn = "Patient tuning of control loops, actuators, and latency: Matter Condensation (417 Hz) carries steady 11.2 to 13.2 to 11 Hz engineering flow.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v20_rf_1", "Messkette ruhig prüfen", 6, 11.2f, 12.2f, 104.25f, 0.50f),
                stage("v20_rf_2", "Regelkreis-Flow (13,2 Hz)", 20, 12.2f, 13.2f, 208.5f, 0.46f),
                stage("v20_rf_3", "Laufzeit dokumentieren", 6, 13.2f, 11.0f, 208.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 21
        ),

        // =========================================================================
        // C. VERLAGS-, BÜHNEN-, ARCHITEKTUR- & KULTURPROFIS — 5 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v20_el_lektorat_stilgefuehl",
            name = "Fachlektorat & Feiner Sprachrhythmus",
            nameEn = "Copyediting & Prose Rhythm",
            category = ProgramCategory.CREATIVITY,
            description = "Macht Holperstellen, Wiederholungen und Zwischentöne sofort spürbar: Genesis-Harfe (639 Hz) und 10,2 → 11,8 → 10 Hz tragen flüssiges Textgefühl.",
            descriptionEn = "Surfaces clumsy pacing, echoes, and nuance effortlessly: Genesis Harp (639 Hz) and 10.2 to 11.8 to 10 Hz sustain musical prose awareness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_ls_1", "Lese-Ohr öffnen", 5, 10.2f, 10.8f, 159.75f, 0.50f),
                stage("v20_ls_2", "Stil-Fluss (11,8 Hz)", 18, 10.8f, 11.8f, 319.5f, 0.48f),
                stage("v20_ls_3", "Endglättung prüfen", 5, 11.8f, 10.0f, 159.75f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v20_el_buehne_dirigat_praesenz",
            name = "Dirigat, Bühne & Innere Klangvorstellung",
            nameEn = "Conducting & Inner Audition",
            category = ProgramCategory.CREATIVITY,
            description = "Für Partiturstudium, Chorleitung und Bühnenregie: Goldener Chor (528 Hz) begleitet einen weiten Bogen von 9,8 über 7,4 auf präsente 10,6 Hz.",
            descriptionEn = "Built for score study, choral direction, and stage blocking: Golden Choir (528 Hz) guides an expressive arc from 9.8 through 7.4 to vivid 10.6 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_bd_1", "Atem & Puls weiten", 6, 9.8f, 8.2f, 132f, 0.52f),
                stage("v20_bd_2", "Inneres Hören (7,4 Hz)", 16, 8.2f, 7.4f, 264f, 0.54f),
                stage("v20_bd_3", "Auftakt-Präsenz", 6, 7.4f, 10.6f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v20_el_stadtplanung_weitblick",
            name = "Stadtplanung & Langfrist-Räume",
            nameEn = "Urban Planning & Long Horizons",
            category = ProgramCategory.DEPTH,
            description = "Denkt Architektur, Mobilität und Lebensqualität über Jahrzehnte zusammen: Sternennebel Lydian (432 Hz) öffnet 9,4 → 6,0 → 10,0 Hz Weitblick.",
            descriptionEn = "Thinks architecture, transit, and civic life across decades: Nebula Lydian (432 Hz) opens 9.4 through 6.0 to clear 10.0 Hz spatial vision.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v20_sp_1", "Maßstab erweitern", 7, 9.4f, 7.2f, 108f, 0.52f),
                stage("v20_sp_2", "Raum-Intuition (6,0 Hz)", 16, 7.2f, 6.0f, 216f, 0.54f),
                stage("v20_sp_3", "Leitbild schärfen", 7, 6.0f, 10.0f, 216f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 43
        ),
        BrainwavePreset(
            id = "v20_el_uebersetzer_simultandolmetschen",
            name = "Konferenzdolmetschen & Sprach-Präzision",
            nameEn = "Simultaneous Interpreting Agility",
            category = ProgramCategory.COGNITION,
            description = "Synchronisiert Hören, Abrufen und Sprechen in hoher Dichte: Omniscience-Halo (741 Hz) koppelt 11,8 → 15,0 Hz mit klarer 40-Hz-Gamma-Präsenz.",
            descriptionEn = "Synchronizes listening, recall, and delivery under intense speed: Omniscience Halo (741 Hz) couples 11.8 to 15.0 Hz with crisp 40 Hz gamma.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v20_us_1", "Sprachschaltkreis wecken", 5, 11.8f, 13.5f, 185.25f, 0.48f),
                stage("v20_us_2", "Simultan-Kopplung (40 Hz)", 16, 13.5f, 15.0f, 370.5f, 0.44f, gamma = true),
                stage("v20_us_3", "Kopf klar nachführen", 5, 15.0f, 11.5f, 185.25f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v20_el_ausstellung_kuratieren",
            name = "Kuratieren & Ausstellungs-Dramaturgie",
            nameEn = "Exhibition Curation & Narrative Arc",
            category = ProgramCategory.CREATIVITY,
            description = "Verbindet Werke, Lichtführung und Erzählbogen zu einem stimmigen Ganzen: Elysium-Horizont (528 Hz) mit 9,6 → 7,0 → 10,4 Hz Alpha-Theta.",
            descriptionEn = "Weaves works, lighting, and narrative pacing into one cohesive room: Elysium Horizon (528 Hz) with flowing 9.6 to 7.0 to 10.4 Hz alpha-theta.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_ak_1", "Blick frei öffnen", 6, 9.6f, 7.8f, 132f, 0.52f),
                stage("v20_ak_2", "Dramaturgie-Tiefe (7,0 Hz)", 15, 7.8f, 7.0f, 264f, 0.54f),
                stage("v20_ak_3", "Raumfolge abstimmen", 6, 7.0f, 10.4f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 52
        ),

        // =========================================================================
        // D. GRÜNDUNG, GOVERNANCE, VERHANDLUNG & ETHIK — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v20_el_gruender_fokus_resilienz",
            name = "Gründer-Resilienz & Fokus-Schutz",
            nameEn = "Founder Resilience & Focus Shield",
            category = ProgramCategory.EXECUTIVE,
            description = "Trennt Wesentliches von hundert dringenden Kleinigkeiten: Majestät-Feuer (396 Hz) erdet bei 11 → 13,4 → 10,6 Hz für entschlossene Prioritäten.",
            descriptionEn = "Separates the vital few from a hundred urgent distractions: Majesty Fire (396 Hz) steadies 11 to 13.4 to 10.6 Hz for decisive prioritization.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v20_gf_1", "Störlärm ausblenden", 5, 11.0f, 12.0f, 198f, 0.50f),
                stage("v20_gf_2", "Klare Priorität (13,4 Hz)", 16, 12.0f, 13.4f, 198f, 0.46f),
                stage("v20_gf_3", "Mit Ruhe umsetzen", 5, 13.4f, 10.6f, 198f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 10
        ),
        BrainwavePreset(
            id = "v20_el_compliance_hinweisgeber",
            name = "Compliance & Ruhige Sachaufklärung",
            nameEn = "Compliance & Calm Investigation",
            category = ProgramCategory.SOVEREIGN,
            description = "Wahrt objektive Distanz in sensiblen Prüfungs- und Governance-Fällen: Diamant-Bastion (174 Hz) stabilisiert bei ruhigen 10,8 → 12,6 → 10,0 Hz.",
            descriptionEn = "Preserves steady objectivity in sensitive audits and governance inquiries: Diamond Bastion (174 Hz) anchors 10.8 to 12.6 to 10.0 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_ch_1", "Sachliche Distanz halten", 6, 10.8f, 11.8f, 87f, 0.52f),
                stage("v20_ch_2", "Lückenlose Prüfung (12,6 Hz)", 14, 11.8f, 12.6f, 174f, 0.48f),
                stage("v20_ch_3", "Unbestechlicher Abschluss", 6, 12.6f, 10.0f, 87f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v20_el_tarif_verhandlung",
            name = "Tarif- & Rahmenverhandlung · Langem Atem",
            nameEn = "Framework Negotiation & Staying Power",
            category = ProgramCategory.EXECUTIVE,
            description = "Für mehrstündige Verhandlungsrunden auf Augenhöhe: Venus-Diplomatie (639 Hz) und bilaterale 11 → 12,8 → 10,2 Hz bewahren Geduld und Klarheit.",
            descriptionEn = "Supports long negotiation rounds with mutual respect: Venus Diplomacy (639 Hz) with bilateral 11 to 12.8 to 10.2 Hz preserves patience and firmness.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v20_tv_1", "Kühlen Kopf wahren", 6, 11.0f, 10.4f, 159.75f, 0.52f),
                stage("v20_tv_2", "Ausdauernder Fokus (12,8 Hz)", 15, 10.4f, 12.8f, 319.5f, 0.48f),
                stage("v20_tv_3", "Vertragsklarheit sichern", 6, 12.8f, 10.2f, 159.75f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v20_el_produkt_launch_nacht",
            name = "Launch-Tag · Ruhiger Tatkraft-Schub",
            nameEn = "Launch-Day Steady Drive",
            category = ProgramCategory.ENERGY,
            description = "Bündelt Lampenfieber in geordnete Energie für große Releases und Premieren: Aura Solaris (528 Hz) steigert sauber von 10,5 auf 16 → 13,8 Hz.",
            descriptionEn = "Channels launch-day adrenaline into poised execution for major releases: Aura Solaris (528 Hz) climbs cleanly from 10.5 to 16 and settles at 13.8 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v20_pl_1", "Nervosität bündeln", 4, 10.5f, 13.2f, 132f, 0.48f),
                stage("v20_pl_2", "Tatendrang (16 Hz)", 9, 13.2f, 16.0f, 264f, 0.43f),
                stage("v20_pl_3", "Sauber durchsteuern", 5, 16.0f, 13.8f, 264f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v20_el_kulturwandel_fuehrung",
            name = "Kulturwandel & Ruhige Vorbildwirkung",
            nameEn = "Culture Change & Calm Modeling",
            category = ProgramCategory.LEADERSHIP,
            description = "Stärkt Geduld, Konsistenz und klare Kommunikation in langen Umbauten: Schöpfer-Licht (528 Hz) und 10 → 11,6 → 9,8 Hz halten den eigenen Kurs stabil.",
            descriptionEn = "Reinforces patience, consistency, and steady signaling during multi-year change: Creator Light (528 Hz) holds poised 10 to 11.6 to 9.8 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_kw_1", "Ruhe nach außen strahlen", 6, 10.0f, 10.8f, 264f, 0.50f),
                stage("v20_kw_2", "Haltung verankern (11,6 Hz)", 12, 10.8f, 11.6f, 330f, 0.48f),
                stage("v20_kw_3", "Nächste Schritte klären", 6, 11.6f, 9.8f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 20
        ),
        BrainwavePreset(
            id = "v20_el_stiftung_langfrist",
            name = "Stiftungsarbeit & Generationenblick",
            nameEn = "Endowment & Generational Focus",
            category = ProgramCategory.EXECUTIVE,
            description = "Für langfristige Verantwortung über Jahrzehnte: Szepter-Macht (396 Hz) begleitet ruhige 10,2 → 12,4 → 9,8 Hz für beständige Entscheidungen.",
            descriptionEn = "Tailored for stewardship spanning generations: Scepter Power (396 Hz) guides steady 10.2 to 12.4 to 9.8 Hz for enduring decisions.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_sl_1", "Kurzfrist-Lärm senken", 6, 10.2f, 11.0f, 198f, 0.50f),
                stage("v20_sl_2", "Langfrist-Klarheit (12,4 Hz)", 14, 11.0f, 12.4f, 297f, 0.48f),
                stage("v20_sl_3", "Verantwortung tragen", 6, 12.4f, 9.8f, 198f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 17
        ),

        // =========================================================================
        // E. STILLE, ACHTSAMKEIT, KONTEMPLATION & TIEFENREFLEXION — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v20_el_vipassana_beobachter",
            name = "Vipassana-Klarheit & Körper-Beobachter",
            nameEn = "Vipassana Clarity & Body Scan",
            category = ProgramCategory.MEDITATION,
            description = "Unterstützt ruhige, urteilsfreie Wahrnehmung von Atem und Empfindung: Monolith-Glocken (852 Hz) führen sanft von 9,5 über 6,5 auf 8,2 Hz.",
            descriptionEn = "Supports quiet, non-judgmental observation of breath and sensation: Monolith Bells (852 Hz) guide gently from 9.5 through 6.5 to 8.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_vb_1", "Aufmerksamkeit sammeln", 7, 9.5f, 7.6f, 213f, 0.52f),
                stage("v20_vb_2", "Stille Schau (6,5 Hz)", 16, 7.6f, 6.5f, 213f, 0.54f),
                stage("v20_vb_3", "Wach verweilen", 7, 6.5f, 8.2f, 213f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 34
        ),
        BrainwavePreset(
            id = "v20_el_zazen_atemzaehlen",
            name = "Zazen-Stille & Schlichtes Atemzählen",
            nameEn = "Zazen Stillness & Breath Counting",
            category = ProgramCategory.MEDITATION,
            description = "Klare, schlichte Sitzpraxis ohne Überbau: der stille Lotus-Teich (417 Hz) trägt 9 → 5,8 → 7,83 Hz für unverstellte Gegenwärtigkeit.",
            descriptionEn = "Simple, unadorned sitting practice: Moonlit Lotus Pond (417 Hz) carries 9 to 5.8 to 7.83 Hz for grounded, quiet presence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_za_1", "Haltung aufrecht ruhen", 6, 9.0f, 7.0f, 104.25f, 0.54f),
                stage("v20_za_2", "Einfache Stille (5,8 Hz)", 18, 7.0f, 5.8f, 208.5f, 0.55f),
                stage("v20_za_3", "Klar abschließen", 6, 5.8f, 7.83f, 208.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 48
        ),
        BrainwavePreset(
            id = "v20_el_nicht_reaktivitaet",
            name = "Ruhiger Beobachter mitten im Trubel",
            nameEn = "Non-Reactive Calm Amid Noise",
            category = ProgramCategory.MEDITATION,
            description = "Stärkt den winzigen Raum zwischen Reiz und Antwort: Nullpunkt-Stille (963 Hz) balanciert klar von 9,8 über 7,0 auf offene 8,8 Hz.",
            descriptionEn = "Widens the quiet pause between stimulus and response: Zero-Point Stillness (963 Hz) steadies 9.8 through 7.0 to open 8.8 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v20_nr_1", "Reizdruck dämpfen", 5, 9.8f, 8.0f, 120.375f, 0.52f),
                stage("v20_nr_2", "Innerer Anker (7,0 Hz)", 12, 8.0f, 7.0f, 240.75f, 0.54f),
                stage("v20_nr_3", "Souverän antworten", 5, 7.0f, 8.8f, 240.75f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 9
        ),
        BrainwavePreset(
            id = "v20_el_morgen_dankbarkeit_praxis",
            name = "Morgen-Ausrichtung & Ruhige Haltung",
            nameEn = "Morning Intention & Grounded Posture",
            category = ProgramCategory.MEDITATION,
            description = "Sammelt Fokus und Haltung vor dem ersten Griff zum Smartphone: Fülle-Resonanz (528 Hz) hebt sanft von 9,2 über 7,83 auf wache 10,2 Hz.",
            descriptionEn = "Sets calm focus and intention before reaching for any screen: Abundance Resonance (528 Hz) rises gently from 9.2 through 7.83 to bright 10.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_md_1", "Tief ankommen", 4, 9.2f, 7.83f, 132f, 0.52f),
                stage("v20_md_2", "Dankbare Weite (7,83 Hz)", 8, 7.83f, 8.6f, 264f, 0.52f),
                stage("v20_md_3", "Klar in den Tag", 4, 8.6f, 10.2f, 264f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 38
        ),
        BrainwavePreset(
            id = "v20_el_kontemplative_lesung",
            name = "Kontemplatives Lesen & Langer Nachhall",
            nameEn = "Contemplative Reading & Still Echo",
            category = ProgramCategory.DEPTH,
            description = "Für Philosophie, Dichtung und tiefe Essays ohne Leistungsdruck: Seelen-Spiegel (852 Hz) begleitet ruhige 9 → 6,2 → 8,8 Hz Alpha-Theta.",
            descriptionEn = "Built for philosophy, poetry, and reflective essays without haste: Soul Mirror (852 Hz) guides calm 9 to 6.2 to 8.8 Hz alpha-theta.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_kl_1", "Lesetempo entschleunigen", 6, 9.0f, 7.4f, 213f, 0.52f),
                stage("v20_kl_2", "Nachhall-Tiefe (6,2 Hz)", 16, 7.4f, 6.2f, 213f, 0.54f),
                stage("v20_kl_3", "Essenz mitnehmen", 6, 6.2f, 8.8f, 213f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v20_el_schweige_abend_einstieg",
            name = "Stiller Abend & Gedanken-Abschluss",
            nameEn = "Silent Evening Closure",
            category = ProgramCategory.DEPTH,
            description = "Legt offene Schleifen des Tages würdevoll ab: Krone der Einsamkeit (136,1 Hz) vertieft sanft von 9,2 auf 5,5 Hz und ruht bei 7,83 Hz.",
            descriptionEn = "Closes the day's open loops gracefully: Crown of Solitude (136.1 Hz) eases gently from 9.2 down to 5.5 Hz and rests at 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_sa_1", "Tag geordnet ablegen", 6, 9.2f, 6.8f, 68.05f, 0.54f),
                stage("v20_sa_2", "Abend-Stille (5,5 Hz)", 14, 6.8f, 5.5f, 136.1f, 0.55f),
                stage("v20_sa_3", "Friedlicher Ausklang", 5, 5.5f, 7.83f, 136.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 11
        ),

        // =========================================================================
        // F. GESUNDHEIT, DIGITAL-DETOX, BALANCE & SCHLAF — 6 PROGRAMME
        // =========================================================================
        BrainwavePreset(
            id = "v20_el_ruecken_pause_mikro",
            name = "Haltungs-Pause & Wirbelsäulen-Ruhe",
            nameEn = "Posture Reset & Spine Relief",
            category = ProgramCategory.HEALTH,
            description = "Kurze Entlastung für Rücken und Atem nach langem Sitzen: Urkraft-Vital (174 Hz) senkt von 9,8 über 7,83 auf sanft erfrischte 9,2 Hz.",
            descriptionEn = "Restorative break for spine and breath after hours seated: Primal Vitality (174 Hz) settles from 9.8 through 7.83 to refreshed 9.2 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_rp_1", "Schultern & Kiefer lösen", 4, 9.8f, 8.4f, 87f, 0.52f),
                stage("v20_rp_2", "Tiefe Aufrichtung (7,83 Hz)", 9, 8.4f, 7.83f, 174f, 0.54f),
                stage("v20_rp_3", "Locker zurückkehren", 4, 7.83f, 9.2f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 26
        ),
        BrainwavePreset(
            id = "v20_el_vagus_schluck_sanft",
            name = "Sanfte Vagus-Pflege am Mittag",
            nameEn = "Midday Gentle Vagus Tone",
            category = ProgramCategory.HEALTH,
            description = "Nährt ruhigen Ruhenerv ohne Müdigkeitsschwere: Gaia-Vagus (125,28 Hz) mit Ozeanbrandung und warmem 9,2 → 6,6 → 8 Hz Rhythmus.",
            descriptionEn = "Nurtures parasympathetic tone without afternoon grogginess: Gaia Vagus (125.28 Hz) with gentle surf and a warm 9.2 to 6.6 to 8 Hz rhythm.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v20_vs_1", "Ausatmen verlängern", 5, 9.2f, 7.4f, 125.28f, 0.54f),
                stage("v20_vs_2", "Ruhenerv nähren (6,6 Hz)", 10, 7.4f, 6.6f, 125.28f, 0.55f),
                stage("v20_vs_3", "Warm weitergehen", 4, 6.6f, 8.0f, 250.56f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.32f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v20_el_reizminderung_grossraum",
            name = "Großraumbüro-Abschirmung & Ruhe",
            nameEn = "Open-Office Sensory Shield",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Weicher Klangkokon gegen Gespräche, Benachrichtigungen und Tastaturhektik: Mooswald-Dämmerung (256 Hz) hält 10,2 → 8,0 → 9,4 Hz Gelassenheit.",
            descriptionEn = "Soft acoustic shelter against chatter, alerts, and open-floor bustle: Moss Forest Dawn (256 Hz) holds calm 10.2 to 8.0 to 9.4 Hz focus.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_rg_1", "Umgebung abdämpfen", 5, 10.2f, 8.6f, 128f, 0.52f),
                stage("v20_rg_2", "Geschützte Ruhe (8,0 Hz)", 14, 8.6f, 8.0f, 256f, 0.52f),
                stage("v20_rg_3", "Klar zurückfinden", 5, 8.0f, 9.4f, 256f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.32f,
            divineSphereIndex = 44
        ),
        BrainwavePreset(
            id = "v20_el_pendelzug_offline_pause",
            name = "Bahnfahrt ohne Bildschirm · Blick aus dem Fenster",
            nameEn = "Screen-Free Train Ride Unwind",
            category = ProgramCategory.DIGITAL_DETOX,
            description = "Macht tägliche Zug- und Fahrzeiten wieder zur stillen Denk- und Erholungsinsel: Äther-Regen (741 Hz) und ruhige 9,6 → 7,5 → 8,8 Hz.",
            descriptionEn = "Turns daily train rides back into a quiet pocket of rest: Aether Rain (741 Hz) paired with gentle 9.6 to 7.5 to 8.8 Hz alpha-theta.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_pz_1", "Telefon in die Tasche", 5, 9.6f, 8.0f, 185.25f, 0.52f),
                stage("v20_pz_2", "Vorbeiziehende Ruhe (7,5 Hz)", 15, 8.0f, 7.5f, 370.5f, 0.54f),
                stage("v20_pz_3", "Ausgeruht ankommen", 5, 7.5f, 8.8f, 185.25f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 51
        ),
        BrainwavePreset(
            id = "v20_el_zeitzone_ankunft_balance",
            name = "Ankunft nach Fernreise & Erdung",
            nameEn = "Long-Haul Arrival Grounding",
            category = ProgramCategory.EQUILIBRIUM,
            description = "Bringt Körpergefühl und innere Uhr nach Langstreckenflügen zurück ins Gleichgewicht: Vulkan-Herz (174 Hz) führt ruhig 9,8 → 7,83 → 9,5 Hz.",
            descriptionEn = "Brings body and inner clock back to earth after long-haul flights: Volcanic Hearth (174 Hz) steadies 9.8 through 7.83 to calm 9.5 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v20_za2_1", "Reisetempo bremsen", 6, 9.8f, 8.2f, 87f, 0.54f),
                stage("v20_za2_2", "Boden fassen (7,83 Hz)", 12, 8.2f, 7.83f, 174f, 0.54f),
                stage("v20_za2_3", "Klar im neuen Tag", 5, 7.83f, 9.5f, 174f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 50
        ),
        BrainwavePreset(
            id = "v20_el_sonntagabend_schlaf_sicher",
            name = "Sonntagabend-Ruhe & Sanfter Wochenstart",
            nameEn = "Sunday-Night Calm Sleep Descent",
            category = ProgramCategory.SLEEP,
            description = "Löst Wochenstart-Grübeln zuverlässig auf: Königsnacht-Delta (136,1 Hz) trägt warm von 9,4 über 3,5 in tiefen, ruhigen 1,8-Hz-Schlaf.",
            descriptionEn = "Gently dissolves Sunday-night rumination: Royal Night Delta (136.1 Hz) guides you smoothly from 9.4 through 3.5 into steady 1.8 Hz sleep.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v20_ss_1", "Montag zur Ruhe legen", 7, 9.4f, 5.0f, 136.1f, 0.54f),
                stage("v20_ss_2", "Tiefer Sinkflug (3,5 Hz)", 12, 5.0f, 2.8f, 68.05f, 0.55f),
                stage("v20_ss_3", "Geborgenes Delta (1,8 Hz)", 18, 2.8f, 1.8f, 68.05f, 0.56f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.34f,
            divineSphereIndex = 27
        )
    )
}
