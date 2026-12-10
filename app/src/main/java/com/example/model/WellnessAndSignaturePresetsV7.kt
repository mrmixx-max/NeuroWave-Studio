package com.example.model

/**
 * Vol. 7 — Gesundheit & Regeneration (14 Wellness-Programme) + 10 einzigartige
 * Signature-Programme über die bestehenden Kategorien (insgesamt 24 neue Programme).
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_wellness_v7.rs`.
 * Hinweis: Alle Gesundheits- und Regenerationsprogramme sind rein akustische
 * Entspannungs-, Atem-, Ruhe- und Achtsamkeitsbegleiter ohne medizinische Heilversprechen.
 */
object WellnessAndSignaturePresetsV7 {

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
        // A. GESUNDHEIT & REGENERATION (14 Programme — neue Rubrik HEALTH)
        // =========================================================================
        BrainwavePreset(
            id = "v7_health_vagus_calm",
            name = "Vagusnerv-Ruhe & Atemkohärenz",
            nameEn = "Vagus Nerve Calm & Breath Coherence",
            category = ProgramCategory.HEALTH,
            description = "Sanftes bilaterales Wiegen von 10 Hz auf 6 Hz Theta und 7,83 Hz Erdung — begleitet langsames Ausatmen und tiefe innere Ruhe.",
            descriptionEn = "Gentle bilateral rocking from 10 Hz down to 6 Hz theta and 7.83 Hz grounding — supports slow exhalations and deep inner calm.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v7_hc1_1", "Atem-Ankunft", 5, 10.0f, 8.0f, 174f, 0.55f),
                stage("v7_hc1_2", "Tiefe Vagus-Ruhe", 14, 8.0f, 6.0f, 125.28f, 0.55f),
                stage("v7_hc1_3", "Schumann-Balance", 6, 6.0f, 7.83f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.14f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v7_health_cellular_rest",
            name = "Zelluläre Tiefenruhe & Regeneration",
            nameEn = "Cellular Deep Rest & Recovery",
            category = ProgramCategory.HEALTH,
            description = "35-Minuten-Regenerationsbogen auf dem warmen 285-Hz-Träger hinab in 2 Hz Delta zur bewussten körperlichen Entlastung.",
            descriptionEn = "A 35-minute recovery arc on a warm 285 Hz carrier descending into 2 Hz delta for deep physical unloading and rest.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v7_hc2_1", "Sanftes Loslassen", 7, 8.5f, 5.5f, 285f, 0.52f),
                stage("v7_hc2_2", "Tiefen-Delta Ruhefeld", 20, 3.5f, 2.0f, 285f, 0.55f),
                stage("v7_hc2_3", "Sanfte Rückkehr", 8, 2.0f, 6.0f, 285f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.16f,
            divineSphereIndex = 25
        ),
        BrainwavePreset(
            id = "v7_health_muscle_release",
            name = "Muskel- & Nacken-Entspannung",
            nameEn = "Muscle & Neck Tension Release",
            category = ProgramCategory.HEALTH,
            description = "Weiche isochrone Pulse auf erdenden 174 Hz führen von 12 Hz in ruhige 4,5 Hz Theta — auch bequem ohne Kopfhörer.",
            descriptionEn = "Soft isochronic pulses on a grounding 174 Hz carrier glide from 12 Hz to calm 4.5 Hz theta — works comfortably without headphones.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v7_hc3_1", "Schultern lösen", 6, 12.0f, 7.5f, 174f, 0.58f),
                stage("v7_hc3_2", "Tiefe Körper-Entlastung", 13, 7.5f, 4.5f, 174f, 0.60f),
                stage("v7_hc3_3", "Wache Leichtigkeit", 6, 4.5f, 8.5f, 174f, 0.55f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.14f,
            divineSphereIndex = 26
        ),
        BrainwavePreset(
            id = "v7_health_evening_immune",
            name = "Abendliche Tiefenruhe & Erholung",
            nameEn = "Evening Deep Rest & Renewal",
            category = ProgramCategory.HEALTH,
            description = "40-Minuten-Abendritual auf 136,1 Hz (Om-Ton) von ruhigem Alpha bis 1,8 Hz Tiefen-Delta für erholsame Nachtruhe.",
            descriptionEn = "A 40-minute evening ritual on 136.1 Hz (Om tone) gliding from calm alpha to 1.8 Hz deep delta for restorative nightly rest.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v7_hc4_1", "Tag abstreifen", 10, 9.0f, 6.0f, 136.1f, 0.52f),
                stage("v7_hc4_2", "Theta-Übergang", 12, 6.0f, 3.2f, 136.1f, 0.55f),
                stage("v7_hc4_3", "Stille Nacht-Regeneration", 18, 3.2f, 1.8f, 136.1f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 27
        ),
        BrainwavePreset(
            id = "v7_health_circadian_reset",
            name = "Zirkadianer Morgen-Taktgeber",
            nameEn = "Circadian Morning Reset",
            category = ProgramCategory.HEALTH,
            description = "Sanfter morgendlicher Aufwach-Bogen von 8 Hz Alpha zu klaren 16,5 Hz Beta — ideal zum Start in den Tag bei Tageslicht.",
            descriptionEn = "A gentle morning wake-up curve from 8 Hz alpha to crisp 16.5 Hz beta — ideal alongside daylight to start your daily rhythm.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v7_hc5_1", "Morgen-Erwachen", 5, 8.0f, 10.5f, 256f, 0.50f),
                stage("v7_hc5_2", "Tagesrhythmus aktivieren", 10, 10.5f, 14.5f, 288f, 0.46f),
                stage("v7_hc5_3", "Klare Morgen-Wachheit", 5, 14.5f, 16.5f, 320f, 0.44f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.08f
        ),
        BrainwavePreset(
            id = "v7_health_post_workout",
            name = "Sport-Erholung & Nachbelastungs-Ruhe",
            nameEn = "Post-Workout Recovery Flow",
            category = ProgramCategory.HEALTH,
            description = "Monaurale Schwebung ohne Kopfhörerzwang: senkt den inneren Takt nach dem Training sanft von 10 Hz auf 3,2 Hz Delta und hebt frisch auf 9 Hz.",
            descriptionEn = "Monaural beat with no headphones required: gently lowers your post-exercise cadence from 10 Hz to 3.2 Hz delta, returning smoothly to 9 Hz.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v7_hc6_1", "Puls beruhigen", 6, 10.0f, 6.5f, 174f, 0.52f),
                stage("v7_hc6_2", "Tiefe Regenerationsphase", 16, 5.5f, 3.2f, 174f, 0.55f),
                stage("v7_hc6_3", "Frische Rückkehr", 8, 3.2f, 9.0f, 210f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.14f,
            divineSphereIndex = 26
        ),
        BrainwavePreset(
            id = "v7_health_eye_screen_relief",
            name = "Augen- & Bildschirm-Entlastung",
            nameEn = "Eye & Screen Fatigue Relief",
            category = ProgramCategory.HEALTH,
            description = "15-Minuten-Kurzauszeit mit geschlossenen Augen: weiches bilaterales Alpha-Gleiten (13 → 8 Hz) im warmen Regenrauschen.",
            descriptionEn = "A 15-minute eyes-closed break: soft bilateral alpha gliding (13 → 8 Hz) cradled in gentle summer rain.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v7_hc7_1", "Blick entspannen", 5, 13.0f, 9.5f, 210f, 0.52f),
                stage("v7_hc7_2", "Weiche Alpha-Stille", 10, 9.5f, 8.0f, 210f, 0.55f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.18f
        ),
        BrainwavePreset(
            id = "v7_health_hrv_breath",
            name = "Herz-Atem-Kohärenz (0,1 Hz Fluss)",
            nameEn = "Heart-Breath Coherence Flow",
            category = ProgramCategory.HEALTH,
            description = "Harmonischer 528-Hz-Träger mit ruhigem 10,2 → 7,83 → 10 Hz Alpha-Bogen — ideal für gleichmäßiges 5-Sekunden-Ein- und Ausatmen.",
            descriptionEn = "Harmonic 528 Hz carrier with a serene 10.2 → 7.83 → 10 Hz alpha arc — ideal for steady 5-second inhale and exhale cycles.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v7_hc8_1", "Atemrhythmus finden", 6, 10.2f, 9.0f, 528f, 0.50f),
                stage("v7_hc8_2", "Kohärente Mitte", 13, 9.0f, 7.83f, 528f, 0.50f),
                stage("v7_hc8_3", "Strahlende Balance", 6, 7.83f, 10.0f, 528f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.15f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v7_health_rest_digest",
            name = "Verdauungsruhe & Parasympathikus",
            nameEn = "Rest & Digest Calm Balance",
            category = ProgramCategory.HEALTH,
            description = "Warme monaurale Klangwelle (9,5 → 5,0 Hz) auf 174 Hz mit sanfter Meeresbrandung für ruhige Entspannung nach dem Essen.",
            descriptionEn = "Warm monaural wave (9.5 → 5.0 Hz) on 174 Hz with calm ocean surf to unwind comfortably after meals.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v7_hc9_1", "Ankommen im Bauchraum", 6, 9.5f, 6.2f, 174f, 0.54f),
                stage("v7_hc9_2", "Tiefe Ruhe-Balance", 13, 6.2f, 5.0f, 174f, 0.56f),
                stage("v7_hc9_3", "Sanftes Ausklingen", 6, 5.0f, 8.0f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.18f
        ),
        BrainwavePreset(
            id = "v7_health_soft_masking",
            name = "Sanfte Akustik-Maskierung & Stille",
            nameEn = "Gentle Acoustic Masking & Calm",
            category = ProgramCategory.HEALTH,
            description = "Samtiges Rosa Rauschen kombiniert mit sehr weichen 432-Hz-Wellen (10 → 7,83 Hz) für angenehme klangliche Umhüllung.",
            descriptionEn = "Velvety pink noise blended with ultra-soft 432 Hz waves (10 → 7.83 Hz) for gentle acoustic masking and quiet comfort.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v7_hc10_1", "Klangteppich öffnen", 8, 10.0f, 8.5f, 432f, 0.62f),
                stage("v7_hc10_2", "Gleichmäßige Erdung", 22, 8.5f, 7.83f, 432f, 0.64f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.22f
        ),
        BrainwavePreset(
            id = "v7_health_burnout_decompress",
            name = "Mentale Entlastung & Tiefen-Reset",
            nameEn = "Mental Decompression & Reset",
            category = ProgramCategory.HEALTH,
            description = "35-Minuten-Entschleunigung bei geistiger Überlastung: kombiniert binaurale Tiefe mit weichen Pulsen von 11 Hz bis 4 Hz Theta.",
            descriptionEn = "35-minute decompression for mental fatigue: blends binaural depth with soft pulses gliding from 11 Hz down to 4 Hz theta.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v7_hc11_1", "Druck abbauen", 8, 11.0f, 7.5f, 285f, 0.55f),
                stage("v7_hc11_2", "Tiefe Entlastung", 19, 6.5f, 4.0f, 285f, 0.58f),
                stage("v7_hc11_3", "Klare Erneuerung", 8, 4.0f, 9.5f, 285f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.16f,
            divineSphereIndex = 29
        ),
        BrainwavePreset(
            id = "v7_health_somatic_bodyscan",
            name = "Körper-Scan & Somatische Erdung",
            nameEn = "Body-Scan & Somatic Grounding",
            category = ProgramCategory.HEALTH,
            description = "Ruhiger bilateraler 30-Minuten-Bogen mit Tempel-Klangschalen (10,5 → 5,2 → 8,5 Hz) — ideal für achtsame Körperwahrnehmung.",
            descriptionEn = "A calm 30-minute bilateral arc with temple singing bowls (10.5 → 5.2 → 8.5 Hz) — tailored for mindful body-scan practice.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v7_hc12_1", "Kopf bis Schultern", 8, 10.5f, 7.5f, 136.1f, 0.52f),
                stage("v7_hc12_2", "Rücken & Körpermitte", 14, 7.0f, 5.2f, 136.1f, 0.55f),
                stage("v7_hc12_3", "Ganzheitliche Erdung", 8, 5.2f, 8.5f, 136.1f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.16f
        ),
        BrainwavePreset(
            id = "v7_health_midday_vitality",
            name = "Mittagspausen-Vitalität & Frische",
            nameEn = "Midday Vitality Recharge",
            category = ProgramCategory.HEALTH,
            description = "Kompakter 18-Minuten-Akku-Auflader für zwischendurch: kurzes Theta-Tanken (6 Hz) gefolgt von klarem 14,5-Hz-Aufstieg.",
            descriptionEn = "A compact 18-minute midday battery recharge: brief 6 Hz theta restoration followed by a crisp climb to 14.5 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v7_hc13_1", "Kurz-Entlastung", 4, 10.0f, 6.5f, 285f, 0.52f),
                stage("v7_hc13_2", "Theta-Energie-Tank", 8, 6.0f, 6.0f, 285f, 0.54f),
                stage("v7_hc13_3", "Frische Rückkehr", 6, 6.0f, 14.5f, 320f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.10f
        ),
        BrainwavePreset(
            id = "v7_health_longevity_40hz",
            name = "40-Hz-Klarheits- & Vitalitäts-Balance",
            nameEn = "40 Hz Clarity & Vitality Balance",
            category = ProgramCategory.HEALTH,
            description = "Sanfter Einstieg in ruhigem Alpha, gefolgt von sauberer 40-Hz-Gamma-Synchronisation auf 528 Hz und harmonischem Ausklang.",
            descriptionEn = "A calm alpha opening leading into clean 40 Hz gamma synchronization on 528 Hz and a balanced closing descent.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v7_hc14_1", "Alpha-Einstimmung", 6, 10.0f, 12.0f, 528f, 0.50f),
                stage("v7_hc14_2", "40 Hz Kohärenz-Feld", 18, 40.0f, 40.0f, 528f, 0.45f, gamma = true),
                stage("v7_hc14_3", "Harmonischer Ausklang", 6, 14.0f, 10.5f, 528f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.12f,
            divineSphereIndex = 30
        ),

        // =========================================================================
        // B. 10 EINZIGARTIGE SIGNATURE-PROGRAMME ÜBER BESTEHENDE KATEGORIEN
        // =========================================================================
        BrainwavePreset(
            id = "v7_sig_poly_architecture",
            name = "Polyrhythmischer Architektur-Fokus",
            nameEn = "Polyrhythmic Architecture Focus",
            category = ProgramCategory.FOCUS,
            description = "40-Minuten-Tiefenarbeits-Session für komplexe Systeme & Code: SMR-Fundament (14 Hz), Beta-Aufbau (18 Hz) und 40-Hz-Synthese-Gipfel.",
            descriptionEn = "A 40-minute deep-work session for complex systems & code: SMR foundation (14 Hz), beta climb (18 Hz) and a 40 Hz synthesis peak.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v7_s15_1", "Struktur-Anker (SMR)", 8, 14.0f, 14.0f, 320f, 0.48f),
                stage("v7_s15_2", "Analytischer Tiefgang", 16, 14.0f, 18.0f, 360f, 0.45f),
                stage("v7_s15_3", "40 Hz System-Synthese", 10, 40.0f, 40.0f, 432f, 0.44f, gamma = true),
                stage("v7_s15_4", "Sauberer Abschluss", 6, 18.0f, 14.0f, 320f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.06f
        ),
        BrainwavePreset(
            id = "v7_sig_synaesthesia_compose",
            name = "Synästhesie & Klang-Komposition",
            nameEn = "Synesthesia & Sound Composition",
            category = ProgramCategory.CREATIVITY,
            description = "Räumliches bilaterales Theta-Alpha-Schweben (9 → 6,4 → 10,5 Hz) mit pentatonischer Äther-Harfe für Musik, Schreiben und Design.",
            descriptionEn = "Spatial bilateral theta-alpha floating (9 → 6.4 → 10.5 Hz) with pentatonic aether harp for music, writing and design.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v7_s16_1", "Farben & Bilder öffnen", 8, 9.0f, 7.2f, 432f, 0.52f),
                stage("v7_s16_2", "Theta-Klangraum", 18, 6.4f, 6.4f, 528f, 0.54f),
                stage("v7_s16_3", "Gestaltende Klarheit", 9, 6.4f, 10.5f, 432f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.14f
        ),
        BrainwavePreset(
            id = "v7_sig_memory_consolidation",
            name = "Tiefen-Gedächtnis-Konsolidierung",
            nameEn = "Deep Memory Consolidation",
            category = ProgramCategory.LEARNING,
            description = "Kombiniert ruhige 7,83-Hz-Schumann-Verankerung mit kurzen 40-Hz-Gamma-Klarheitsfenstern zum nachhaltigen Festigen von Wissen.",
            descriptionEn = "Pairs steady 7.83 Hz Schumann anchoring with crisp 40 Hz gamma clarity windows for lasting knowledge consolidation.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v7_s17_1", "Aufnahme-Bereitschaft", 7, 10.0f, 7.83f, 256f, 0.50f),
                stage("v7_s17_2", "Schumann-Speicherfeld", 14, 7.83f, 7.83f, 528f, 0.52f),
                stage("v7_s17_3", "40 Hz Verknüpfung", 8, 40.0f, 40.0f, 528f, 0.45f, gamma = true),
                stage("v7_s17_4", "Ruhige Integration", 6, 12.0f, 10.0f, 256f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.10f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v7_sig_nasa_powernap_26",
            name = "26-Minuten-NASA-Präzisions-Nap",
            nameEn = "26-Minute NASA Precision Nap",
            category = ProgramCategory.SLEEP,
            description = "Exakt getakteter 26-Minuten-Kurzschlaf: sanftes Abtauchen bis 2,5 Hz ohne Schlaftrunkenheit und belebender 14-Hz-Aufstieg.",
            descriptionEn = "Precision-timed 26-minute power nap: smooth descent to 2.5 Hz without grogginess and a crisp 14 Hz wake-up ramp.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v7_s18_1", "Schnell-Entspannung", 5, 10.0f, 4.2f, 174f, 0.52f),
                stage("v7_s18_2", "Regenerativer Kurzschlaf", 15, 4.2f, 2.5f, 160f, 0.55f),
                stage("v7_s18_3", "Klares Erwachen", 6, 4.0f, 14.0f, 256f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.16f
        ),
        BrainwavePreset(
            id = "v7_sig_stoic_composure",
            name = "Stoische Gelassenheit unter Druck",
            nameEn = "Stoic Composure Under Pressure",
            category = ProgramCategory.SOVEREIGN,
            description = "Unerschütterliche Alpha-Mitte (12 → 8,5 → 10 Hz) für ruhige Entscheidungsstärke vor anspruchsvollen Gesprächen.",
            descriptionEn = "Unshakeable alpha poise (12 → 8.5 → 10 Hz) for calm, clear-headed decision-making ahead of demanding conversations.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v7_s19_1", "Distanz & Übersicht", 6, 12.0f, 8.5f, 174f, 0.50f),
                stage("v7_s19_2", "Unbewegte Mitte", 13, 8.5f, 9.5f, 210f, 0.50f),
                stage("v7_s19_3", "Souveräne Präsenz", 6, 9.5f, 10.0f, 256f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.12f,
            divineSphereIndex = 9
        ),
        BrainwavePreset(
            id = "v7_sig_strategic_360",
            name = "Strategischer Weitblick 360°",
            nameEn = "Strategic 360° Foresight",
            category = ProgramCategory.LEADERSHIP,
            description = "Verbindet ruhigen Überblick (11 Hz) mit klarem Fokus (15 Hz) und 38-Hz-Gamma-Synthese für langfristige Planung.",
            descriptionEn = "Connects calm perspective (11 Hz) with sharp focus (15 Hz) and 38 Hz gamma synthesis for long-horizon planning.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v7_s20_1", "Weitwinkel-Ruhe", 7, 11.0f, 11.0f, 320f, 0.50f),
                stage("v7_s20_2", "Szenario-Analyse", 12, 11.0f, 15.0f, 360f, 0.48f),
                stage("v7_s20_3", "38 Hz Gesamtbild", 10, 38.0f, 38.0f, 432f, 0.45f, gamma = true),
                stage("v7_s20_4", "Klarer Entschluss", 6, 15.0f, 12.0f, 320f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.10f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v7_sig_aurora_epsilon",
            name = "Nordlicht-Stille (Epsilon-Brücke)",
            nameEn = "Aurora Stillness (Epsilon Bridge)",
            category = ProgramCategory.DEPTH,
            description = "45-Minuten-Tiefenreise über Schumann (7,83 Hz) und Delta hinab in die ultra-langsame 0,45-Hz-Epsilon-Stille.",
            descriptionEn = "A 45-minute deep voyage through Schumann (7.83 Hz) and delta down into ultra-slow 0.45 Hz epsilon stillness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v7_s21_1", "Erdung & Weite", 8, 7.83f, 3.5f, 136.1f, 0.52f),
                stage("v7_s21_2", "Epsilon-Horizont", 27, 3.5f, 0.45f, 136.1f, 0.55f),
                stage("v7_s21_3", "Sanftes Auftauchen", 10, 0.45f, 6.0f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.18f,
            divineSphereIndex = 36
        ),
        BrainwavePreset(
            id = "v7_sig_golden_ratio_flow",
            name = "Goldener-Schnitt-Flow (Phi)",
            nameEn = "Golden Ratio Flow (Phi)",
            category = ProgramCategory.FLOW,
            description = "Auf dem Goldenen-Schnitt-Träger (414,2 Hz) trägt ein schwebender bilateraler 10,5–12,8-Hz-Rhythmus in mühelosen Arbeitsfluss.",
            descriptionEn = "Tuned to the golden-ratio carrier (414.2 Hz), a floating bilateral 10.5–12.8 Hz rhythm carries you into effortless flow.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v7_s22_1", "Eintauchen", 7, 10.5f, 12.8f, 414.2f, 0.50f),
                stage("v7_s22_2", "Müheloser Phi-Flow", 20, 12.8f, 11.2f, 414.2f, 0.50f),
                stage("v7_s22_3", "Weiches Ausgleiten", 8, 11.2f, 10.0f, 414.2f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.14f,
            divineSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v7_sig_sunrise_uplift",
            name = "Licht-Morgen-Stimmung",
            nameEn = "Morning Light Uplift",
            category = ProgramCategory.MOOD,
            description = "Freundliche monaurale 528-Hz-Wärme mit anhebendem 9,5 → 11,8 Hz Alpha-Bogen für Zuversicht und gute Stimmung — ganz ohne Kopfhörer.",
            descriptionEn = "Warm monaural 528 Hz resonance with an uplifting 9.5 → 11.8 Hz alpha arc for bright, calm positivity — no headphones needed.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v7_s23_1", "Warmes Öffnen", 6, 9.5f, 11.8f, 528f, 0.52f),
                stage("v7_s23_2", "Helle Ausgeglichenheit", 16, 11.8f, 10.5f, 528f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.14f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v7_sig_solar_catalyst",
            name = "Sonnenaufgangs-Katalysator",
            nameEn = "Sunrise Energy Catalyst",
            category = ProgramCategory.ENERGY,
            description = "20-Minuten-Antrieb ohne Koffein: klare isochrone Beta-Pulse (11 → 24 → 15 Hz) auf 396 Hz mit frischem Bergwind.",
            descriptionEn = "A 20-minute caffeine-free boost: crisp isochronic beta pulses (11 → 24 → 15 Hz) on 396 Hz with fresh mountain wind.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v7_s24_1", "Aktivierung", 5, 11.0f, 17.0f, 396f, 0.48f),
                stage("v7_s24_2", "Tatkraft-Peak", 10, 17.0f, 24.0f, 396f, 0.44f),
                stage("v7_s24_3", "Stabile Wachheit", 5, 24.0f, 15.0f, 396f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.08f
        )
    )
}
