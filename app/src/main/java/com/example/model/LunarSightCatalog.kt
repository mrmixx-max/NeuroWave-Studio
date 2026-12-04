package com.example.model

/**
 * Curated Brainwave, Schumann & Solfeggio Frequency Reference Catalog
 * inspired by Michael Triggs' Brainwave Frequency Listing (lunarsight.com/freq.htm).
 */
object LunarSightCatalog {

    val solfeggioCarriers: List<Pair<Float, String>> = listOf(
        136.1f to "136,1 Hz Om",
        174f to "174 Hz Erdung",
        256f to "256 Hz C4",
        285f to "285 Hz Vitalität",
        396f to "396 Hz Befreiung",
        417f to "417 Hz Wandel",
        432f to "432 Hz Naturton",
        528f to "528 Hz Harmonie",
        639f to "639 Hz Verbindung",
        741f to "741 Hz Klarheit",
        852f to "852 Hz Intuition",
        963f to "963 Hz Krone"
    )

    val presets: List<FrequencyPreset> = listOf(
        // EPSILON (< 0.5 Hz)
        FrequencyPreset(
            id = "ls_0_3",
            name = "Epsilon Tiefen-Stille",
            beatHz = 0.3f,
            recommendedCarrierHz = 136.1f,
            band = BrainwaveBand.EPSILON,
            category = PresetCategory.EPSILON,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Ekstatische Meditation",
            description = "Ultra-langsame Gehirnwellen unter 0,5 Hz — laut LunarSight verbunden mit außergewöhnlichen Bewusstseinszuständen, tiefer yogischer Stille und geistiger Klarheit.",
            sourceRef = "LunarSight · Epsilon"
        ),
        FrequencyPreset(
            id = "ls_0_5",
            name = "Tiefe Entspannung & Linderung",
            beatHz = 0.5f,
            recommendedCarrierHz = 174f,
            band = BrainwaveBand.DELTA,
            category = PresetCategory.DELTA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Tiefenruhe",
            description = "Übergang von Epsilon zu Delta (0,5 Hz): tief entspannend, begleitend bei Kopfschmerzen und Verspannungen, ideal für ruhige Abend-Sessions.",
            sourceRef = "LunarSight · 0,5 Hz"
        ),

        // DELTA (0.5 - 4.0 Hz)
        FrequencyPreset(
            id = "ls_1_05",
            name = "Vitalität & Regeneration",
            beatHz = 1.05f,
            recommendedCarrierHz = 174f,
            band = BrainwaveBand.DELTA,
            category = PresetCategory.DELTA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Erholung",
            description = "Klassische LunarSight-Frequenz (1,05 Hz), assoziiert mit nächtlicher Erholung, tiefer körperlicher Regeneration und erholsamer Schlafqualität.",
            sourceRef = "LunarSight · 1,05 Hz"
        ),
        FrequencyPreset(
            id = "ls_1_5",
            name = "Delta Tiefschlaf-Basis",
            beatHz = 1.5f,
            recommendedCarrierHz = 150f,
            band = BrainwaveBand.DELTA,
            category = PresetCategory.DELTA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Traumloser Schlaf",
            description = "Sanfte 1,5 Hz Delta-Wellen für tiefen, traumlosen Schlaf und ruhige Entlastung nach geistig fordernden Tagen.",
            sourceRef = "LunarSight · 1,5 Hz"
        ),
        FrequencyPreset(
            id = "ls_2_5",
            name = "Tiefschlaf & Beruhigung",
            beatHz = 2.5f,
            recommendedCarrierHz = 174f,
            band = BrainwaveBand.DELTA,
            category = PresetCategory.DELTA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Schlafhilfe",
            description = "2,5 Hz unterstützt das Loslassen von innerer Unruhe und fördert sanftes Einschlafen sowie tiefe körperliche Entspannung.",
            sourceRef = "LunarSight · 2,5 Hz"
        ),
        FrequencyPreset(
            id = "ls_3_4",
            name = "Erholsamer Nachtschlaf",
            beatHz = 3.4f,
            recommendedCarrierHz = 180f,
            band = BrainwaveBand.DELTA,
            category = PresetCategory.DELTA,
            recommendedMode = EntrainmentMode.HYBRID,
            shortTag = "Durchschlafen",
            description = "3,4 Hz bildet die klassische LunarSight-Einschlaf-Frequenz nahe der Delta-Theta-Grenze für ruhige, tiefe Nachtruhe.",
            sourceRef = "LunarSight · 3,4 Hz"
        ),

        // THETA (4.0 - 8.0 Hz)
        FrequencyPreset(
            id = "ls_4_5",
            name = "Schamanisches Bewusstsein",
            beatHz = 4.5f,
            recommendedCarrierHz = 136.1f,
            band = BrainwaveBand.THETA,
            category = PresetCategory.THETA,
            recommendedMode = EntrainmentMode.ISOCHRONIC,
            shortTag = "Trance & Trommel",
            description = "4,5 Hz entspricht dem klassischen rhythmischen Trommel-Puls traditioneller Meditation — öffnet tiefe innere Bilderwelten.",
            sourceRef = "LunarSight · 4,5 Hz"
        ),
        FrequencyPreset(
            id = "ls_4_9",
            name = "Tiefe Introspektion",
            beatHz = 4.9f,
            recommendedCarrierHz = 192f,
            band = BrainwaveBand.THETA,
            category = PresetCategory.THETA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Innenschau",
            description = "4,9 Hz induziert tiefe Entspannung, nach innen gerichtete Achtsamkeit und sanften Übergang in meditative Stille.",
            sourceRef = "LunarSight · 4,9 Hz"
        ),
        FrequencyPreset(
            id = "ls_5_5",
            name = "Innere Führung & Intuition",
            beatHz = 5.5f,
            recommendedCarrierHz = 216f,
            band = BrainwaveBand.THETA,
            category = PresetCategory.THETA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Intuition",
            description = "5,5 Hz fördert nach LunarSight den Zugang zu Intuition, kreativer Eingebung und klaren inneren Erkenntnissen.",
            sourceRef = "LunarSight · 5,5 Hz"
        ),
        FrequencyPreset(
            id = "ls_6_3",
            name = "Gedächtnis & Beschleunigtes Lernen",
            beatHz = 6.3f,
            recommendedCarrierHz = 220f,
            band = BrainwaveBand.THETA,
            category = PresetCategory.THETA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Lernen & Bilder",
            description = "6,3 Hz unterstützt emotionale Integration, bildhaftes Vorstellungsvermögen und vertiefte Gedächtnisverarbeitung.",
            sourceRef = "LunarSight · 6,3 Hz"
        ),
        FrequencyPreset(
            id = "ls_7_5",
            name = "Kreative Problemlösung",
            beatHz = 7.5f,
            recommendedCarrierHz = 240f,
            band = BrainwaveBand.THETA,
            category = PresetCategory.THETA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Kreativität",
            description = "7,5 Hz an der Theta-Alpha-Schwelle: ideal für künstlerische Ideen, freies Assoziieren und entspannte Inspiration.",
            sourceRef = "LunarSight · 7,5 Hz"
        ),

        // SCHUMANN RESONANCES
        FrequencyPreset(
            id = "ls_7_83",
            name = "Schumann-Resonanz (Erdfrequenz)",
            beatHz = 7.83f,
            recommendedCarrierHz = 200f,
            band = BrainwaveBand.THETA,
            category = PresetCategory.SCHUMANN,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Erdung & Balance",
            description = "7,83 Hz — die fundamentale elektromagnetische Resonanz der Erde. Laut LunarSight erdend, stressausgleichend und belebend wie ein Tag in der Natur.",
            sourceRef = "LunarSight · Schumann I"
        ),
        FrequencyPreset(
            id = "ls_14_1",
            name = "Schumann II · Erd-Oberton",
            beatHz = 14.1f,
            recommendedCarrierHz = 282f,
            band = BrainwaveBand.BETA,
            category = PresetCategory.SCHUMANN,
            recommendedMode = EntrainmentMode.ISOCHRONIC,
            shortTag = "Wache Erdung",
            description = "14,1 Hz (zweite Schumann-Harmonische): fördert ruhige Wachheit, Präsenz und ausdauernde mentale Klarheit ohne Hektik.",
            sourceRef = "LunarSight · Schumann II"
        ),
        FrequencyPreset(
            id = "ls_20_3",
            name = "Schumann III · Energie-Resonanz",
            beatHz = 20.3f,
            recommendedCarrierHz = 320f,
            band = BrainwaveBand.BETA,
            category = PresetCategory.SCHUMANN,
            recommendedMode = EntrainmentMode.ISOCHRONIC,
            shortTag = "Vitalisierung",
            description = "20,3 Hz (dritte Schumann-Harmonische): aktivierend gegen Müdigkeit und hilfreich für fokussiertes Arbeiten.",
            sourceRef = "LunarSight · Schumann III"
        ),
        FrequencyPreset(
            id = "ls_33_0",
            name = "Schumann V · Pyramiden-Resonanz",
            beatHz = 33.0f,
            recommendedCarrierHz = 396f,
            band = BrainwaveBand.GAMMA,
            category = PresetCategory.SCHUMANN,
            recommendedMode = EntrainmentMode.HYBRID,
            shortTag = "Höhere Klarheit",
            description = "33,0 Hz (fünfte Schumann-Harmonische / hohe Bewusstseinsfrequenz): strahlend klar für wache, präsente Meditation.",
            sourceRef = "LunarSight · Schumann V"
        ),

        // ALPHA (8.0 - 13.0 Hz)
        FrequencyPreset(
            id = "ls_8_22",
            name = "Kreativität & Ausdruck",
            beatHz = 8.22f,
            recommendedCarrierHz = 256f,
            band = BrainwaveBand.ALPHA,
            category = PresetCategory.ALPHA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Kreativer Flow",
            description = "8,22 Hz am unteren Alpha-Rand: sanfte Brücke zwischen bildhafter Theta-Kreativität und wachem Ausdruck.",
            sourceRef = "LunarSight · 8,22 Hz"
        ),
        FrequencyPreset(
            id = "ls_9_41",
            name = "Harmonische Ruhe",
            beatHz = 9.41f,
            recommendedCarrierHz = 264f,
            band = BrainwaveBand.ALPHA,
            category = PresetCategory.ALPHA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Gelassenheit",
            description = "9,41 Hz zentriert den Geist im angenehmen Alpha-Leerlauf — ideal zum Abschalten nach der Arbeit.",
            sourceRef = "LunarSight · 9,41 Hz"
        ),
        FrequencyPreset(
            id = "ls_10_0",
            name = "Alpha Kern-Entspannung",
            beatHz = 10.0f,
            recommendedCarrierHz = 256f,
            band = BrainwaveBand.ALPHA,
            category = PresetCategory.ALPHA,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Stressabbau & Flow",
            description = "10,0 Hz — die zentrale Alpha-Frequenz des entspannten, aber wachen Gehirns. Unterstützt Körper-Geist-Integration, klare Ruhe und positive Stimmung.",
            sourceRef = "LunarSight · 10,0 Hz"
        ),
        FrequencyPreset(
            id = "ls_10_5",
            name = "Geist-Körper-Harmonie",
            beatHz = 10.5f,
            recommendedCarrierHz = 285f,
            band = BrainwaveBand.ALPHA,
            category = PresetCategory.ALPHA,
            recommendedMode = EntrainmentMode.BILATERAL,
            shortTag = "Ausgleich",
            description = "10,5 Hz verbindet ruhige Achtsamkeit mit ausgeglichener Wachheit — hervorragend mit sanftem Bilateral-Panning.",
            sourceRef = "LunarSight · 10,5 Hz"
        ),
        FrequencyPreset(
            id = "ls_12_0",
            name = "Zentrierung & Mentale Stabilität",
            beatHz = 12.0f,
            recommendedCarrierHz = 288f,
            band = BrainwaveBand.ALPHA,
            category = PresetCategory.ALPHA,
            recommendedMode = EntrainmentMode.ISOCHRONIC,
            shortTag = "Klarheit & Ruhe",
            description = "12,0 Hz an der Grenze zu Low-Beta (SMR): zentriert, ordnet Gedanken und schafft ruhige geistige Präsenz.",
            sourceRef = "LunarSight · 12,0 Hz"
        ),

        // BETA (13.0 - 30.0 Hz)
        FrequencyPreset(
            id = "ls_14_0",
            name = "SMR Entspannter Fokus",
            beatHz = 14.0f,
            recommendedCarrierHz = 300f,
            band = BrainwaveBand.BETA,
            category = PresetCategory.BETA,
            recommendedMode = EntrainmentMode.ISOCHRONIC,
            shortTag = "SMR Aufmerksamkeit",
            description = "14,0 Hz Sensomotorischer Rhythmus (Low Beta): ruhige, stabile Aufmerksamkeit ohne Nervosität — ideal zum Lesen und Studieren.",
            sourceRef = "LunarSight · SMR 14 Hz"
        ),
        FrequencyPreset(
            id = "ls_15_4",
            name = "Konzentriertes Denken",
            beatHz = 15.4f,
            recommendedCarrierHz = 320f,
            band = BrainwaveBand.BETA,
            category = PresetCategory.BETA,
            recommendedMode = EntrainmentMode.ISOCHRONIC,
            shortTag = "Fokus",
            description = "15,4 Hz aktiviert klare äußere Aufmerksamkeit und strukturiertes analytisches Arbeiten.",
            sourceRef = "LunarSight · 15,4 Hz"
        ),
        FrequencyPreset(
            id = "ls_18_0",
            name = "Beta Aktivierung & Wachheit",
            beatHz = 18.0f,
            recommendedCarrierHz = 340f,
            band = BrainwaveBand.BETA,
            category = PresetCategory.BETA,
            recommendedMode = EntrainmentMode.MONAURAL,
            shortTag = "Analytik",
            description = "18,0 Hz Mid-Beta: schärft Urteilskraft, logisches Denken und geistige Reaktionsschnelligkeit.",
            sourceRef = "LunarSight · 18,0 Hz"
        ),
        FrequencyPreset(
            id = "ls_20_0",
            name = "Energie-Boost gegen Müdigkeit",
            beatHz = 20.0f,
            recommendedCarrierHz = 360f,
            band = BrainwaveBand.BETA,
            category = PresetCategory.BETA,
            recommendedMode = EntrainmentMode.ISOCHRONIC,
            shortTag = "Energie",
            description = "20,0 Hz belebt den Geist bei Nachmittagstiefs und fördert wache Ausdauer bei komplexen Aufgaben.",
            sourceRef = "LunarSight · 20,0 Hz"
        ),

        // GAMMA (30+ Hz)
        FrequencyPreset(
            id = "ls_40_0",
            name = "40 Hz Gamma Höchstleistung",
            beatHz = 40.0f,
            recommendedCarrierHz = 432f,
            band = BrainwaveBand.GAMMA,
            category = PresetCategory.GAMMA,
            recommendedMode = EntrainmentMode.ISOCHRONIC,
            shortTag = "Kognitive Synthese",
            description = "40,0 Hz — die bekannteste Gamma-Frequenz auf LunarSight und in der Neurowissenschaft: unterstützt komplexe Informationsverarbeitung, Problemlösung und hohe neuronale Synchronität.",
            sourceRef = "LunarSight · 40 Hz Gamma"
        ),
        FrequencyPreset(
            id = "ls_55_0",
            name = "Tantrische Energie & Präsenz",
            beatHz = 55.0f,
            recommendedCarrierHz = 440f,
            band = BrainwaveBand.GAMMA,
            category = PresetCategory.GAMMA,
            recommendedMode = EntrainmentMode.HYBRID,
            shortTag = "Hohe Präsenz",
            description = "55,0 Hz Hoch-Gamma: auf LunarSight mit intensiver yogischer Bewusstheit und dynamischer geistiger Klarheit verknüpft.",
            sourceRef = "LunarSight · 55 Hz"
        ),
        FrequencyPreset(
            id = "ls_70_0",
            name = "Gamma Kristall-Klarheit",
            beatHz = 70.0f,
            recommendedCarrierHz = 528f,
            band = BrainwaveBand.GAMMA,
            category = PresetCategory.GAMMA,
            recommendedMode = EntrainmentMode.ISOCHRONIC,
            shortTag = "Ultra-Fokus",
            description = "70,0 Hz hohe Gamma-Schwingung für intensive, kurze Fokus-Sprints und wache Geistesgegenwart.",
            sourceRef = "LunarSight · 70 Hz"
        ),

        // SOLFEGGIO & PLANETARY HARMONIC CARRIERS
        FrequencyPreset(
            id = "solf_136_1",
            name = "136,1 Hz · Kosmisches Om (Erdenjahr)",
            beatHz = 7.83f,
            recommendedCarrierHz = 136.1f,
            band = BrainwaveBand.THETA,
            category = PresetCategory.SOLFEGGIO,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "Om-Träger + 7,83 Hz",
            description = "Klassischer 136,1 Hz Om-Trägerton (32. Oktave des Erdenjahres) kombiniert mit 7,83 Hz Schumann-Schwebung für tiefe Meditation.",
            sourceRef = "Solfeggio · Om"
        ),
        FrequencyPreset(
            id = "solf_174",
            name = "174 Hz · Fundament & Geborgenheit",
            beatHz = 3.0f,
            recommendedCarrierHz = 174f,
            band = BrainwaveBand.DELTA,
            category = PresetCategory.SOLFEGGIO,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "174 Hz + 3 Hz Delta",
            description = "Tiefster Solfeggio-Trägerton (174 Hz) mit sanfter 3 Hz Delta-Schwebung für maximale körperliche Ruhe und Loslassen.",
            sourceRef = "Solfeggio · 174 Hz"
        ),
        FrequencyPreset(
            id = "solf_396",
            name = "396 Hz · Befreiung & Leichtigkeit",
            beatHz = 6.0f,
            recommendedCarrierHz = 396f,
            band = BrainwaveBand.THETA,
            category = PresetCategory.SOLFEGGIO,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "396 Hz + 6 Hz Theta",
            description = "Solfeggio 396 Hz kombiniert mit 6 Hz Theta-Schwebung zum Lösen emotionaler Anspannung.",
            sourceRef = "Solfeggio · 396 Hz"
        ),
        FrequencyPreset(
            id = "solf_432",
            name = "432 Hz · Naturton-Harmonie",
            beatHz = 10.0f,
            recommendedCarrierHz = 432f,
            band = BrainwaveBand.ALPHA,
            category = PresetCategory.SOLFEGGIO,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "432 Hz + 10 Hz Alpha",
            description = "Warmer 432 Hz Kammerton gepaart mit 10 Hz Alpha-Wellen für harmonische Entspannung und klaren Geist.",
            sourceRef = "Harmonik · 432 Hz"
        ),
        FrequencyPreset(
            id = "solf_528",
            name = "528 Hz · Transformation & Herzklang",
            beatHz = 7.83f,
            recommendedCarrierHz = 528f,
            band = BrainwaveBand.THETA,
            category = PresetCategory.SOLFEGGIO,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "528 Hz + 7,83 Hz",
            description = "Die berühmte 528 Hz Solfeggio-Frequenz in Resonanz mit 7,83 Hz Schumann-Schwebung — strahlend, klar und harmonisierend.",
            sourceRef = "Solfeggio · 528 Hz"
        ),
        FrequencyPreset(
            id = "solf_639",
            name = "639 Hz · Verbindung & Empathie",
            beatHz = 8.5f,
            recommendedCarrierHz = 639f,
            band = BrainwaveBand.ALPHA,
            category = PresetCategory.SOLFEGGIO,
            recommendedMode = EntrainmentMode.BILATERAL,
            shortTag = "639 Hz + 8,5 Hz Alpha",
            description = "Solfeggio 639 Hz mit sanftem 8,5 Hz Alpha-Entrainment für Ausgeglichenheit und innere Verbundenheit.",
            sourceRef = "Solfeggio · 639 Hz"
        ),
        FrequencyPreset(
            id = "solf_852",
            name = "852 Hz · Intuition & Wachheit",
            beatHz = 6.5f,
            recommendedCarrierHz = 852f,
            band = BrainwaveBand.THETA,
            category = PresetCategory.SOLFEGGIO,
            recommendedMode = EntrainmentMode.BINAURAL,
            shortTag = "852 Hz + 6,5 Hz Theta",
            description = "Kristallklarer 852 Hz Solfeggio-Träger mit 6,5 Hz Theta-Wellen für stille Kontemplation und tiefe Einsicht.",
            sourceRef = "Solfeggio · 852 Hz"
        ),
        FrequencyPreset(
            id = "solf_963",
            name = "963 Hz · Reine Stille & Weite",
            beatHz = 40.0f,
            recommendedCarrierHz = 963f,
            band = BrainwaveBand.GAMMA,
            category = PresetCategory.SOLFEGGIO,
            recommendedMode = EntrainmentMode.HYBRID,
            shortTag = "963 Hz + 40 Hz Gamma",
            description = "Höchste Solfeggio-Frequenz (963 Hz) gepaart mit 40 Hz Gamma-Puls für lichtvolle, hochwache Meditation.",
            sourceRef = "Solfeggio · 963 Hz"
        )
    )

    val ambientScenes: List<AmbientScenePreset> = listOf(
        AmbientScenePreset(
            id = "scene_deep_ocean",
            name = "Tiefsee & Sphären",
            subtitle = "Ozeanbrandung · Sphärenklang · Sanfte Klangschalen",
            layers = AmbientLayers(
                ocean = 0.55f,
                celestialPad = 0.45f,
                templeBowls = 0.22f,
                brownNoise = 0.12f
            ),
            crossfader = 0.0f
        ),
        AmbientScenePreset(
            id = "scene_night_rain",
            name = "Sommernacht-Regen",
            subtitle = "Sanfter Regen · Äther-Harfe · Warmes Braunes Rauschen",
            layers = AmbientLayers(
                rain = 0.60f,
                aetherHarp = 0.40f,
                brownNoise = 0.20f,
                wind = 0.15f
            ),
            crossfader = 0.05f
        ),
        AmbientScenePreset(
            id = "scene_temple",
            name = "Kloster im Nebel",
            subtitle = "Tempel-Klangschalen · Bergwind · Tiefen-Drone",
            layers = AmbientLayers(
                wind = 0.35f,
                templeBowls = 0.55f,
                harmonicDrone = 0.45f,
                celestialPad = 0.25f
            ),
            crossfader = 0.0f
        ),
        AmbientScenePreset(
            id = "scene_hearth",
            name = "Kamin & Sternenruhe",
            subtitle = "Lagerfeuer · Tiefen-Drone · Sanftes Rosa Rauschen",
            layers = AmbientLayers(
                fire = 0.58f,
                harmonicDrone = 0.35f,
                pinkNoise = 0.18f,
                aetherHarp = 0.20f
            ),
            crossfader = 0.10f
        ),
        AmbientScenePreset(
            id = "scene_pure_focus",
            name = "Kosmischer Fokus",
            subtitle = "Rosa Rauschen · Sphärenklang · Äther-Harfe",
            layers = AmbientLayers(
                pinkNoise = 0.35f,
                celestialPad = 0.40f,
                aetherHarp = 0.32f
            ),
            crossfader = -0.10f
        ),
        AmbientScenePreset(
            id = "scene_pure_tone",
            name = "Pur (Ohne Ambient)",
            subtitle = "Reines Frequenzsignal ohne Hintergrundmaskierung",
            layers = AmbientLayers(
                ocean = 0f, rain = 0f, wind = 0f, fire = 0f,
                pinkNoise = 0f, brownNoise = 0f, celestialPad = 0f,
                aetherHarp = 0f, templeBowls = 0f, harmonicDrone = 0f
            ),
            crossfader = -0.8f
        )
    )
}
