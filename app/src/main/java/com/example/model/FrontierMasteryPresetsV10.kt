package com.example.model

/**
 * Vol. 10 — Neuro-Lab & Frontier Mastery (36 hochfortschrittliche Mehrphasen-Programme):
 *   A. Neuro-Lab & Frontier (24 Pionier-Programme in 4 Säulen — Flaggschiff-Rubrik FRONTIER)
 *   B. Fortschrittliche Spezial-Protokolle (12 Programme über Kognition, Lernen, Fokus, Flow,
 *      Kreativität, Schlaf, Gesundheit, Souveränität & Göttlich)
 *
 * Nutzt die volle Dual-Engine-Architektur von NeuroWave Studio:
 *   - Theta-Gamma- & Alpha-Gamma-Cross-Frequency-Coupling (40-Hz-Gamma-Overlay)
 *   - Goldener-Schnitt-Kaskaden (φ = 1,618) & Fibonacci-Träger-Harmonien
 *   - 90-Minuten-Ultradischer Vollzyklus (BRAC) & NASA-Power-Nap-Aufwachkurve
 *   - 0,1-Hz-Atem-/Kohärenz-Resonanz & Slow-Wave-0,8-Hz-Tiefschlaf-Stabilisierung
 *   - Gezielte Kopplung mit Vol.-5-Dark-Space-Drones, Vol.-6-Göttlichen Sphären & Cyberpunk-Flächen
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_frontier_v10.rs`.
 */
object FrontierMasteryPresetsV10 {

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
        // A. NEURO-LAB & FRONTIER — 12 PIONIER-PROGRAMME (NEUE RUBRIK FRONTIER)
        // =========================================================================
        BrainwavePreset(
            id = "v10_front_theta_gamma_coupling",
            name = "Theta-Gamma-Kopplung (6 Hz × 40 Hz)",
            nameEn = "Theta-Gamma Cross-Coupling (6 Hz × 40 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Koppelt weites 6-Hz-Theta direkt mit präzisen 40-Hz-Gamma-Pulsen über der 741-Hz-Halo-Sphäre — eine akustische Architektur für Mustererkennung und tiefe Arbeitsgedächtnis-Kohärenz.",
            descriptionEn = "Couples spacious 6 Hz theta directly with crisp 40 Hz gamma pulses over the 741 Hz Halo sphere — an acoustic architecture for pattern binding and deep working-memory coherence.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v10_f1_1", "Alpha-Einkopplung", 6, 11.0f, 8.0f, 370.5f, 0.50f),
                stage("v10_f1_2", "Theta-Trägerfeld", 10, 8.0f, 6.0f, 370.5f, 0.48f),
                stage("v10_f1_3", "6×40 Hz Cross-Coupling", 14, 6.0f, 6.0f, 741.0f, 0.40f, gamma = true),
                stage("v10_f1_4", "SMR-Konsolidierung", 6, 12.0f, 14.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.16f,
            divineSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v10_front_golden_phi_cascade",
            name = "Goldener-Schnitt-Kaskade (φ 1,618)",
            nameEn = "Golden Ratio Cascade (φ 1.618)",
            category = ProgramCategory.FRONTIER,
            description = "Fibonacci-Trägerleiter (144 → 233 → 377 → 610 Hz) im Goldenen Verhältnis mit Phi-Synchronizitäts-Sphäre — ein schwereloser, mathematisch reiner Klangbogen für Flow und Überblick.",
            descriptionEn = "A Fibonacci carrier ladder (144 → 233 → 377 → 610 Hz) tuned to the golden ratio with the Phi Synchronicity sphere — a weightless, mathematically pure arc for flow and perspective.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v10_f2_1", "Fundament 144 Hz", 7, 10.5f, 8.5f, 144.0f, 0.52f),
                stage("v10_f2_2", "Phi-Brücke 233 Hz", 10, 8.5f, 7.83f, 233.0f, 0.50f),
                stage("v10_f2_3", "Resonanz-Gipfel 377 Hz", 11, 7.83f, 12.66f, 377.0f, 0.48f),
                stage("v10_f2_4", "Licht-Krone 610 Hz", 7, 12.66f, 10.0f, 610.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v10_front_ultradian_90_master",
            name = "90-Min-Ultradischer Meisterzyklus (BRAC)",
            nameEn = "90-Min Ultradian Master Cycle (BRAC)",
            category = ProgramCategory.FRONTIER,
            description = "Folgt exakt dem biologischen 90-Minuten-Leistungs-und-Erholungs-Rhythmus: sanfter Fokus-Aufbau, 35 Minuten Tiefenarbeit, 40-Hz-Synthese und ein eingebauter 15-Minuten-Reset-Trog.",
            descriptionEn = "Follows the biological 90-minute Basic Rest-Activity Cycle: smooth focus ramp, 35 minutes of deep work, a 40 Hz synthesis peak, and a built-in 15-minute restorative trough.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v10_f3_1", "Ultradischer Einstieg", 10, 10.5f, 14.0f, 288.0f, 0.50f),
                stage("v10_f3_2", "Tiefenarbeits-Plateau", 35, 14.0f, 16.5f, 320.0f, 0.46f),
                stage("v10_f3_3", "40-Hz-Synthese-Gipfel", 15, 40.0f, 40.0f, 432.0f, 0.42f, gamma = true),
                stage("v10_f3_4", "Ultradischer Erholungs-Trog", 20, 10.0f, 6.5f, 216.0f, 0.56f),
                stage("v10_f3_5", "Frischer Neustart", 10, 6.5f, 12.5f, 288.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.14f
        ),
        BrainwavePreset(
            id = "v10_front_stochastic_alpha_resonance",
            name = "Stochastische Alpha-Resonanz (10,2 Hz)",
            nameEn = "Stochastic Alpha Resonance (10.2 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Kombiniert feines Rosa-Rauschen mit asymmetrischen 38-%-Isochron-Pulsen rund um die 10,2-Hz-Alpha-Spitze — verstärkt klare Kontraste ohne Kopfhörer und schont das Gehör.",
            descriptionEn = "Pairs velvet pink noise with asymmetric 38% isochronic pulses around the 10.2 Hz alpha peak — sharpens clear focus without headphones while remaining effortless on the ears.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v10_f4_1", "Rausch-Kalibrierung", 5, 12.0f, 10.2f, 256.0f, 0.42f),
                stage("v10_f4_2", "Stochastische 10,2-Hz-Mitte", 18, 10.2f, 10.2f, 256.0f, 0.38f),
                stage("v10_f4_3", "Wache Übernahme", 7, 10.2f, 13.5f, 288.0f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.24f
        ),
        BrainwavePreset(
            id = "v10_front_hemispheric_phase_weave",
            name = "Hemisphären-Phasenweberei (3D Bilateral)",
            nameEn = "Hemispheric Phase Weave (3D Bilateral)",
            category = ProgramCategory.FRONTIER,
            description = "Räumliches 3D-Bilateral-Pendel auf 432 Hz über der Hemisphären-Klang-Sphäre: webt ruhig von 13 Hz SMR hinab zu 4,5 Hz Theta und zurück in wache 11-Hz-Balance.",
            descriptionEn = "Spatial 3D bilateral oscillation on 432 Hz over the Hemispheric Sound sphere: weaves smoothly from 13 Hz SMR down to 4.5 Hz theta and back into bright 11 Hz equilibrium.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v10_f5_1", "Bilaterale Zentrierung", 6, 13.0f, 9.5f, 432.0f, 0.50f),
                stage("v10_f5_2", "Schumann-Webung", 10, 9.5f, 7.83f, 216.0f, 0.52f),
                stage("v10_f5_3", "Tiefes Theta-Gewebe", 10, 7.83f, 4.5f, 216.0f, 0.54f),
                stage("v10_f5_4", "Harmonisierte Rückkehr", 6, 4.5f, 11.0f, 432.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 39
        ),
        BrainwavePreset(
            id = "v10_front_cyberpunk_neural_sprint",
            name = "Neon-Cyberpunk Neuro-Sprint (40 Hz)",
            nameEn = "Neon Cyberpunk Neural Sprint (40 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Atmosphärische Blade-Runner-Fläche vereint mit messerscharfem Hybrid-Entrainment (16 → 21 → 40 Hz Gamma-Overlay) für nächtliche Architektur, Code und Zukunftsdesign.",
            descriptionEn = "Atmospheric Blade Runner synth pads fused with razor-sharp hybrid entrainment (16 → 21 → 40 Hz gamma overlay) for late-night architecture, coding and future design.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v10_f6_1", "Neon-Zündung", 6, 13.0f, 16.5f, 320.0f, 0.46f),
                stage("v10_f6_2", "Hyper-Fokus-Korridor", 16, 16.5f, 20.5f, 360.0f, 0.42f),
                stage("v10_f6_3", "40-Hz-Neural-Burst", 10, 40.0f, 40.0f, 432.0f, 0.38f, gamma = true),
                stage("v10_f6_4", "Cool-Down im Regen", 6, 16.0f, 11.5f, 288.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.20f
        ),
        BrainwavePreset(
            id = "v10_front_subhz_coherence_01",
            name = "0,1-Hz-Atem- & Kohärenz-Resonanz",
            nameEn = "0.1 Hz Breath & Coherence Resonance",
            category = ProgramCategory.FRONTIER,
            description = "Synchronisiert den inneren Takt auf 0,10 Hz (exakt 6 ruhige Atemzüge pro Minute) mit Ozeanbrandung und Gaia-Vagus-Sphäre — tiefe vegetative Ruhe bei wachem Geist.",
            descriptionEn = "Synchronizes your inner cadence to 0.10 Hz (exactly 6 slow breaths per minute) with ocean surf and the Gaia Vagus sphere — deep autonomic stillness with a clear mind.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v10_f7_1", "Atem-Verlangsamung", 6, 9.0f, 7.83f, 125.28f, 0.54f),
                stage("v10_f7_2", "0,1-Hz-Kohärenz-Takt", 14, 0.12f, 0.10f, 125.28f, 0.56f),
                stage("v10_f7_3", "Schumann-Integration", 6, 7.83f, 9.5f, 250.56f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v10_front_harmonic_octave_ladder",
            name = "Reine Naturton-Oktav-Leiter (108→432 Hz)",
            nameEn = "Just-Intonation Octave Ladder (108→432 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Monaurale Oktav-Kaskade über vier exakte 2:1-Stufen (108 → 216 → 432 → 216 Hz) auf tibetischem Monochord und Astral-Schachbrett — kristallklar ohne Kopfhörer.",
            descriptionEn = "Monaural octave cascade climbing exact 2:1 steps (108 → 216 → 432 → 216 Hz) atop Tibetan monochord and Astral Chessboard — crystal-clear even without headphones.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v10_f8_1", "Tiefe Oktave 108 Hz", 8, 8.0f, 6.0f, 108.0f, 0.54f),
                stage("v10_f8_2", "Herz-Oktave 216 Hz", 10, 6.0f, 7.83f, 216.0f, 0.52f),
                stage("v10_f8_3", "Licht-Oktave 432 Hz", 10, 7.83f, 10.5f, 432.0f, 0.50f),
                stage("v10_f8_4", "Geerdete Mitte 216 Hz", 7, 10.5f, 8.0f, 216.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v10_front_hypnagogic_micro_portal",
            name = "Hypnagoges Mikro-Portal (Edison-Schwelle)",
            nameEn = "Hypnagogic Micro-Portal (Edison Threshold)",
            category = ProgramCategory.FRONTIER,
            description = "Führt gezielt an die fruchtbare 4,2-Hz-Halbschlaf-Schwelle zwischen Wachen und Traum und weckt nach dem Ideen-Fenster mit einer klaren 13-Hz-Rampe zum sofortigen Notieren.",
            descriptionEn = "Guides you precisely to the fertile 4.2 Hz hypnagogic threshold between waking and dream, then lifts you cleanly back to 13 Hz so insights can be captured immediately.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v10_f9_1", "Alpha-Abgleiten", 6, 10.5f, 7.0f, 264.0f, 0.52f),
                stage("v10_f9_2", "Edison-Schwelle", 12, 7.0f, 4.2f, 174.0f, 0.56f),
                stage("v10_f9_3", "Schwebender Funke", 6, 4.2f, 5.5f, 210.0f, 0.54f),
                stage("v10_f9_4", "Klarer Notiz-Aufstieg", 4, 5.5f, 13.0f, 320.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.24f,
            droneSphereIndex = 12
        ),
        BrainwavePreset(
            id = "v10_front_dark_matter_deep_focus",
            name = "Dunkle Materie · Null-Ablenkungs-Kammer",
            nameEn = "Dark Matter · Zero-Distraction Chamber",
            category = ProgramCategory.FRONTIER,
            description = "Hüllt den Arbeitsplatz in den akustisch stillen Vakuum-Drone (Vol. 5) mit straffem 15,5-Hz-Isochron-Lock und 40-Hz-Durchbruchs-Fenster für maximale Konzentration.",
            descriptionEn = "Wraps your workspace in the acoustic Vacuum Silence drone (Vol. 5) with a crisp 15.5 Hz isochronic lock and a 40 Hz breakthrough window for uncompromising focus.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v10_f10_1", "Kammer-Versiegelung", 6, 12.0f, 15.5f, 296.0f, 0.44f),
                stage("v10_f10_2", "Null-Ablenkungs-Lock", 20, 15.5f, 16.5f, 320.0f, 0.40f),
                stage("v10_f10_3", "40-Hz-Durchbruch", 8, 40.0f, 40.0f, 370.5f, 0.38f, gamma = true),
                stage("v10_f10_4", "Ruhiger Abschluss", 6, 16.0f, 12.0f, 288.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.18f,
            droneSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v10_front_polyphasic_20min_recharger",
            name = "20-Min-Power-Nap-Architekt (NASA-Kurve)",
            nameEn = "20-Min Power Nap Architect (NASA Curve)",
            category = ProgramCategory.FRONTIER,
            description = "Exakt 20 Minuten ohne Schlaftrunkenheit: taucht zügig über 5,5 Hz kurz in erholsames 2,5-Hz-Delta ein und hebt dich in den letzten 4 Minuten wach auf 14,5 Hz zurück.",
            descriptionEn = "Exactly 20 minutes with zero grogginess: dips swiftly through 5.5 Hz into restorative 2.5 Hz delta, then lifts you smoothly back to alert 14.5 Hz in the final 4 minutes.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v10_f11_1", "Schnelles Abschalten", 4, 10.5f, 5.5f, 174.0f, 0.54f),
                stage("v10_f11_2", "Kurze Delta-Tiefe", 8, 5.5f, 2.5f, 136.1f, 0.56f),
                stage("v10_f11_3", "Sanftes Heben", 4, 2.5f, 8.5f, 210.0f, 0.52f),
                stage("v10_f11_4", "Wache Rückkehr", 4, 8.5f, 14.5f, 288.0f, 0.46f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.24f,
            droneSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v10_front_quantum_zero_drift",
            name = "Nullpunkt-Phasendrift (0,25 Hz Epsilon)",
            nameEn = "Zero-Point Phase Drift (0.25 Hz Epsilon)",
            category = ProgramCategory.FRONTIER,
            description = "40-Minuten-Tiefenreise über tiefem Gong und Samt-Vakuum (Vol. 5) bis in ultralangsame 0,25-Hz-Epsilon-Schwebungen — für weite Stille jenseits des Zeitgefühls.",
            descriptionEn = "A 40-minute deep voyage over deep gong and Velvet Void (Vol. 5) down to ultra-slow 0.25 Hz epsilon waves — spacious stillness beyond clock time.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v10_f12_1", "Horizont verlassen", 8, 8.0f, 4.0f, 136.1f, 0.56f),
                stage("v10_f12_2", "Tiefer Phasen-Sinkflug", 10, 4.0f, 1.0f, 120.375f, 0.58f),
                stage("v10_f12_3", "0,25-Hz-Nullpunkt", 14, 1.0f, 0.25f, 120.375f, 0.60f),
                stage("v10_f12_4", "Sanfte Erdung", 8, 0.25f, 7.83f, 174.0f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 20
        ),
        BrainwavePreset(
            id = "v10_front_schumann_harmonic_staircase",
            name = "Schumann-Oberton-Treppe (7,83 → 33,8 Hz)",
            nameEn = "Schumann Harmonic Staircase (7.83 → 33.8 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Durchschreitet die exakten natürlichen Schumann-Resonanz-Moden der Erde (7,83 → 14,3 → 20,8 → 33,8 Hz) über Meeresbrandung und Gaia-Vagus-Sphäre — von ruhiger Erdung bis wacher Klarheit.",
            descriptionEn = "Climbs Earth's exact natural Schumann resonance harmonics (7.83 → 14.3 → 20.8 → 33.8 Hz) over ocean surf and the Gaia Vagus sphere — rising from calm grounding into bright clarity.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v10_f13_1", "1. Mode · 7,83 Hz Erdung", 9, 7.83f, 7.83f, 125.28f, 0.54f),
                stage("v10_f13_2", "2. Mode · 14,3 Hz Stabilität", 9, 7.83f, 14.3f, 250.56f, 0.50f),
                stage("v10_f13_3", "3. & 5. Mode · 20,8 → 33,8 Hz", 10, 20.8f, 33.8f, 250.56f, 0.46f),
                stage("v10_f13_4", "Geerdete Rückkehr 7,83 Hz", 8, 14.3f, 7.83f, 125.28f, 0.54f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v10_front_pythagorean_fifth_lattice",
            name = "Pythagoreisches Quinten-Gitter (3:2 Spirale)",
            nameEn = "Pythagorean Fifth Lattice (3:2 Spiral)",
            category = ProgramCategory.FRONTIER,
            description = "Reine 3:2-Quinten-Träger-Spirale (128 → 192 → 288 → 432 Hz) im kristallklaren Monaural-Modus über Monochord und Astral-Schachbrett — reine akustische Geometrie auch ohne Kopfhörer.",
            descriptionEn = "A pure 3:2 Pythagorean fifth carrier spiral (128 → 192 → 288 → 432 Hz) in crystal-clear monaural mode over monochord and Astral Chessboard — pure acoustic geometry without headphones.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v10_f14_1", "Grundton 128 Hz", 8, 9.0f, 7.5f, 128.0f, 0.52f),
                stage("v10_f14_2", "Erste Quinte 192 Hz", 8, 7.5f, 9.0f, 192.0f, 0.50f),
                stage("v10_f14_3", "Zweite Quinte 288 Hz", 8, 9.0f, 10.8f, 288.0f, 0.50f),
                stage("v10_f14_4", "Dritte Quinte 432 Hz", 8, 10.8f, 8.0f, 432.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 1
        ),
        BrainwavePreset(
            id = "v10_front_gamma_binding_40_80_dual",
            name = "Dual-Gamma-Synthese (40 → 60 → 40 Hz)",
            nameEn = "Dual-Gamma Synthesis (40 → 60 → 40 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Hochauflösende Hybrid-Architektur auf 741 Hz mit kristalliner Diamant-Logos-Sphäre: steigert von 40 Hz in ein präzises 60-Hz-High-Gamma-Fenster und landet ruhig bei 14 Hz SMR.",
            descriptionEn = "High-resolution hybrid architecture on 741 Hz with the Diamond Logos sphere: ascends from 40 Hz into a crisp 60 Hz high-gamma crest and lands cleanly at 14 Hz SMR.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v10_f15_1", "Präzisions-Aufwärmung", 5, 13.5f, 18.0f, 370.5f, 0.46f),
                stage("v10_f15_2", "40-Hz-Kohärenz-Lock", 9, 40.0f, 40.0f, 741.0f, 0.40f, gamma = true),
                stage("v10_f15_3", "60-Hz-Synthese-Gipfel", 8, 40.0f, 60.0f, 741.0f, 0.36f, gamma = true),
                stage("v10_f15_4", "Klare SMR-Landung", 6, 18.0f, 14.0f, 370.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.16f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v10_front_box_breathing_16s_cadence",
            name = "4-4-4-4 Box-Breathing-Takt (16-Sek-Zyklus)",
            nameEn = "4-4-4-4 Box Breathing Cadence (16s Cycle)",
            category = ProgramCategory.FRONTIER,
            description = "Räumliches 3D-Bilateral-Pendel im 0,125-Hz-Halbzyklus (symmetrischer 16-Sekunden-Atemtakt) über Bergwind und 136,1-Hz-Om-Sphäre für sofortige innere Ruhe.",
            descriptionEn = "Spatial 3D bilateral pacing on a 0.125 Hz half-cycle (symmetric 16-second box-breathing cadence) over mountain wind and the 136.1 Hz Om sphere for poised calm.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v10_f16_1", "Atem-Sammlung", 5, 10.5f, 7.83f, 174.0f, 0.54f),
                stage("v10_f16_2", "16-Sek-Box-Takt (0,125 Hz)", 12, 0.125f, 0.125f, 174.0f, 0.56f),
                stage("v10_f16_3", "Klare Präsenz", 5, 7.83f, 10.5f, 261.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v10_front_alpha_theta_crossover_bridge",
            name = "Alpha-Theta-Crossover-Brücke (8,0 Hz)",
            nameEn = "Alpha-Theta Crossover Bridge (8.0 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Schwebt exakt entlang der kreativen 8,0-Hz-Grenze zwischen wachem Alpha und tiefem Theta — getragen von Äther-Harfe und 528-Hz-Akasha-Archiv für tiefe Einsichten.",
            descriptionEn = "Hovers precisely along the creative 8.0 Hz boundary between awake alpha and deep theta — carried by aether harp and the 528 Hz Akasha Archive for deep reflection.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v10_f17_1", "Alpha-Abstieg", 8, 10.5f, 8.2f, 528.0f, 0.52f),
                stage("v10_f17_2", "8,0-Hz-Crossover-Schwelle", 14, 8.2f, 7.4f, 264.0f, 0.54f),
                stage("v10_f17_3", "Brücken-Integration", 10, 7.4f, 8.0f, 264.0f, 0.52f),
                stage("v10_f17_4", "Lichte Rückkehr", 6, 8.0f, 10.0f, 528.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v10_front_dual_task_switching_agility",
            name = "Kognitive Schalt-Agilität (Alpha ↔ Beta)",
            nameEn = "Cognitive Gear-Shifting (Alpha ↔ Beta)",
            category = ProgramCategory.FRONTIER,
            description = "5-Phasen-Wechseltraining mit klaren isochronen Pulsen ohne Kopfhörer: trainiert den mühelosen Wechsel zwischen entspanntem Weitblick (10 Hz) und scharfer Analyse (18 Hz).",
            descriptionEn = "A 5-stage alternating protocol with crisp isochronic pulses without headphones: trains effortless shifting between calm overview (10 Hz) and sharp analysis (18 Hz).",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v10_f18_1", "Weitblick · 10 Hz Alpha", 5, 10.0f, 10.0f, 256.0f, 0.48f),
                stage("v10_f18_2", "Analyse-Schub · 18 Hz Beta", 5, 10.0f, 18.0f, 340.0f, 0.42f),
                stage("v10_f18_3", "Kurz-Reset · 10 Hz Alpha", 5, 18.0f, 10.0f, 256.0f, 0.50f),
                stage("v10_f18_4", "Präzisions-Gipfel · 18 Hz", 5, 10.0f, 18.0f, 340.0f, 0.40f),
                stage("v10_f18_5", "Ausbalancierte 13-Hz-Mitte", 5, 18.0f, 13.0f, 288.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.18f
        ),
        BrainwavePreset(
            id = "v10_front_event_horizon_sensory_float",
            name = "Ereignishorizont · Schwereloses Floating",
            nameEn = "Event Horizon · Weightless Sensory Float",
            category = ProgramCategory.FRONTIER,
            description = "45-Minuten-Floating-Tank für die Ohren: ultralangsame bilaterale 3D-Drift von 9,5 bis 3,2 Hz Delta über dem Ereignishorizont-Drone (Vol. 5) für vollständiges Loslassen.",
            descriptionEn = "A 45-minute acoustic float tank: ultra-slow bilateral 3D drift from 9.5 down to 3.2 Hz delta over the Event Horizon drone (Vol. 5) for effortless decompression.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v10_f19_1", "Schwerkraft abwerfen", 9, 9.5f, 7.0f, 198.0f, 0.54f),
                stage("v10_f19_2", "Schwereloses Theta", 14, 7.0f, 4.5f, 198.0f, 0.56f),
                stage("v10_f19_3", "Floating-Delta 3,2 Hz", 14, 4.5f, 3.2f, 136.1f, 0.58f),
                stage("v10_f19_4", "Sanftes Auftauchen", 8, 3.2f, 8.5f, 198.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 5
        ),
        BrainwavePreset(
            id = "v10_front_smr_calm_precision_135",
            name = "SMR-Präzisions-Anker (13,5 Hz Ruhe)",
            nameEn = "SMR Precision Anchor (13.5 Hz Calm)",
            category = ProgramCategory.FRONTIER,
            description = "Felsenfester 13,5-Hz-Sensomotorik-Rhythmus mit schmalem 36-%-Isochron-Puls über Neptun-Klarheit (Vol. 5) — ruhige Hand, null Nervosität bei Schach, Feinmotorik und Engineering.",
            descriptionEn = "Rock-steady 13.5 Hz sensorimotor rhythm with a narrow 36% isochronic pulse over Neptune Clarity (Vol. 5) — steady hands and zero jitter for chess, precision craft and engineering.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v10_f20_1", "Ruhige Zentrierung", 5, 11.0f, 13.5f, 288.0f, 0.44f),
                stage("v10_f20_2", "13,5-Hz-Präzisions-Lock", 20, 13.5f, 13.5f, 320.0f, 0.36f),
                stage("v10_f20_3", "Gelassener Ausklang", 5, 13.5f, 11.5f, 288.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.18f,
            droneSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v10_front_biphasic_siesta_35_arc",
            name = "35-Min-Biphasischer Siesta-Bogen",
            nameEn = "35-Min Biphasic Siesta Arc",
            category = ProgramCategory.FRONTIER,
            description = "Durchkomponierter Nachmittags-Reset im Monaural-Modus (auch über Lautsprecher): sanfter Regen und Pulsar-Wiege (Vol. 5) führen in 3,5 Hz Erholung und klar wach auf 13,5 Hz zurück.",
            descriptionEn = "A complete afternoon reset in monaural mode (speaker-friendly): soft rain and Pulsar Cradle (Vol. 5) guide you into 3.5 Hz restoration and cleanly back up to alert 13.5 Hz.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v10_f21_1", "Nachmittags-Pause", 6, 10.5f, 6.0f, 210.0f, 0.54f),
                stage("v10_f21_2", "Erholungs-Tiefe 3,5 Hz", 15, 6.0f, 3.5f, 174.0f, 0.56f),
                stage("v10_f21_3", "Sanfter Aufstieg", 8, 3.5f, 9.0f, 210.0f, 0.52f),
                stage("v10_f21_4", "Frischer Nachmittag", 6, 9.0f, 13.5f, 288.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.24f,
            droneSphereIndex = 4
        ),
        BrainwavePreset(
            id = "v10_front_prime_ratio_resonance",
            name = "Primzahl-Träger-Resonanz (197→311→467 Hz)",
            nameEn = "Prime-Ratio Carrier Resonance (197→311→467 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Nicht-periodische Primzahl-Träger (197, 311, 467, 251 Hz) über Monolith-Glocken (Vol. 5) verhindern akustische Gewöhnung und halten die Aufmerksamkeit langfristig glasklar.",
            descriptionEn = "Non-repeating prime-number carriers (197, 311, 467, 251 Hz) over Monolith Bells (Vol. 5) prevent auditory habituation and keep perception crisp across long sessions.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v10_f22_1", "Primzahl 197 Hz · Einstieg", 7, 11.0f, 13.5f, 197.0f, 0.50f),
                stage("v10_f22_2", "Primzahl 311 Hz · Fokus", 9, 13.5f, 15.5f, 311.0f, 0.48f),
                stage("v10_f22_3", "Primzahl 467 Hz · Spitze", 9, 15.5f, 17.5f, 467.0f, 0.46f),
                stage("v10_f22_4", "Primzahl 251 Hz · Balance", 7, 17.5f, 12.0f, 251.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.20f,
            droneSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v10_front_cyber_synth_night_lab",
            name = "Cyber-Synth Nachtlabor · Tiefen-Architektur",
            nameEn = "Cyber-Synth Night Lab · Deep Architecture",
            category = ProgramCategory.FRONTIER,
            description = "48-Minuten-Nachtlabor aus Blade-Runner-Fläche und Hyperraum-Drift (Vol. 5): verbindet ruhiges 15,5-Hz-Bauen mit einem 40-Hz-Durchbruchs-Block und weichem 9,5-Hz-Ausklang.",
            descriptionEn = "A 48-minute night lab fusing Blade Runner synth pads with Hyperspace Drift (Vol. 5): pairs steady 15.5 Hz building with a 40 Hz breakthrough block and a soft 9.5 Hz wind-down.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v10_f23_1", "Labor-Start", 8, 12.0f, 15.5f, 300.0f, 0.48f),
                stage("v10_f23_2", "Hyperraum-Architektur", 20, 15.5f, 16.5f, 340.0f, 0.44f),
                stage("v10_f23_3", "40-Hz-Synthese-Labor", 12, 40.0f, 40.0f, 417.0f, 0.40f, gamma = true),
                stage("v10_f23_4", "Nacht-Ausklang", 8, 14.0f, 9.5f, 208.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.22f,
            droneSphereIndex = 7
        ),
        BrainwavePreset(
            id = "v10_front_omega_epsilon_gamma_bridge",
            name = "Epsilon-Gamma-Brücke (0,35 Hz ↔ 40 Hz)",
            nameEn = "Epsilon-Gamma Bridge (0.35 Hz ↔ 40 Hz)",
            category = ProgramCategory.FRONTIER,
            description = "Die Krönung des Neuro-Labs über der Kronen-Singularität (963 Hz): taucht erst in ultratiefe 0,35-Hz-Epsilon-Stille, zündet direkt daraus 40-Hz-Gamma-Klarheit und landet bei 7,83 Hz.",
            descriptionEn = "The crowning signature of the Neuro-Lab over Crown Singularity (963 Hz): descends into ultra-still 0.35 Hz epsilon depth, illuminates 40 Hz gamma clarity straight from stillness, and settles at 7.83 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v10_f24_1", "Stiller Abstieg", 10, 9.0f, 3.0f, 240.75f, 0.54f),
                stage("v10_f24_2", "0,35-Hz-Epsilon-Tiefe", 14, 3.0f, 0.35f, 120.375f, 0.58f),
                stage("v10_f24_3", "40-Hz-Lichtbrücke", 10, 40.0f, 40.0f, 481.5f, 0.44f, gamma = true),
                stage("v10_f24_4", "Schumann-Anker 7,83 Hz", 8, 10.0f, 7.83f, 240.75f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 31
        ),

        // =========================================================================
        // B. FORTSCHRITTLICHE SPEZIAL-PROTOKOLLE ÜBER SCHLÜSSEL-KATEGORIEN (12)
        // =========================================================================
        BrainwavePreset(
            id = "v10_spec_polymath_synthesis",
            name = "Polymath-Quervernetzung (Theta → 40 Hz)",
            nameEn = "Polymath Cross-Synthesis (Theta → 40 Hz)",
            category = ProgramCategory.COGNITION,
            description = "Verbindet weites assoziatives Theta (6,5 Hz) mit kristalliner 40-Hz-Gamma-Synthese auf 741 Hz — ideal, um Wissen aus völlig verschiedenen Disziplinen zu verknüpfen.",
            descriptionEn = "Bridges expansive associative theta (6.5 Hz) with crystalline 40 Hz gamma synthesis on 741 Hz — crafted to connect ideas across distinct disciplines.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v10_s1_1", "Weitwinkel-Öffnung", 8, 11.0f, 6.5f, 370.5f, 0.50f),
                stage("v10_s1_2", "Assoziative Tiefe", 10, 6.5f, 7.2f, 370.5f, 0.50f),
                stage("v10_s1_3", "40-Hz-Quervernetzung", 10, 40.0f, 40.0f, 741.0f, 0.40f, gamma = true),
                stage("v10_s1_4", "Struktur-Speicherung", 7, 14.0f, 12.5f, 370.5f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.16f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v10_spec_speed_reading_smr",
            name = "Tiefenlesen & Blickfluss (14,2 Hz SMR)",
            nameEn = "Deep Reading & Visual Flow (14.2 Hz SMR)",
            category = ProgramCategory.LEARNING,
            description = "Beruhigt das innere Abschweifen bei genau 14,2 Hz SMR mit sanftem Rosa-Rauschen — für schnelles, nachhaltiges Erfassen anspruchsvoller Fachbücher und Dokumente.",
            descriptionEn = "Quiets mental drift right at 14.2 Hz SMR with soft pink noise — engineered for rapid, high-retention reading of dense books and technical papers.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v10_s2_1", "Blick-Fokussierung", 5, 11.5f, 14.2f, 288.0f, 0.46f),
                stage("v10_s2_2", "SMR-Lesefluss", 22, 14.2f, 14.2f, 300.0f, 0.42f),
                stage("v10_s2_3", "Gedächtnis-Nachklang", 5, 14.2f, 10.5f, 256.0f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.PINK_NOISE,
            defaultCrossfade = 0.18f
        ),
        BrainwavePreset(
            id = "v10_spec_architect_deep_code",
            name = "System-Architekt & Deep-Code (60 Min)",
            nameEn = "Systems Architect & Deep Code (60 Min)",
            category = ProgramCategory.FOCUS,
            description = "60-Minuten-Marathon für Software-Architektur, Mathematik und Engineering: Neptun-Klarheit (Vol. 5) über Cyberpunk-Pads mit 16-Hz-Tiefenarbeit und 40-Hz-Review-Block.",
            descriptionEn = "A 60-minute marathon for software architecture, math and engineering: Neptune Clarity (Vol. 5) over cyberpunk pads with 16 Hz deep work and a 40 Hz review crest.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v10_s3_1", "Kontext laden", 8, 12.0f, 15.0f, 300.0f, 0.46f),
                stage("v10_s3_2", "Deep-Code-Tunnel", 32, 15.0f, 17.0f, 340.0f, 0.42f),
                stage("v10_s3_3", "40-Hz-System-Review", 12, 40.0f, 40.0f, 432.0f, 0.38f, gamma = true),
                stage("v10_s3_4", "Sauberer Abschluss", 8, 16.0f, 12.5f, 288.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.18f,
            droneSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v10_spec_athletic_flow_ignition",
            name = "Athletik- & Reaktions-Flow (Pre-Game)",
            nameEn = "Athletic & Reaction Flow (Pre-Game)",
            category = ProgramCategory.FLOW,
            description = "18-Minuten-Aktivierung vor Sport, E-Sport oder Wettkampf: verknüpft ruhige 11-Hz-Körperkontrolle mit zügiger 18-Hz-Wachheit und kurzem 40-Hz-Reaktions-Impuls.",
            descriptionEn = "An 18-minute pre-game primer for sport, esports or competition: pairs poised 11 Hz motor calm with brisk 18 Hz readiness and a sharp 40 Hz reaction pulse.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v10_s4_1", "Körper-Zentrierung", 5, 11.0f, 13.0f, 220.0f, 0.48f),
                stage("v10_s4_2", "Wachheits-Rampe", 8, 13.0f, 18.5f, 320.0f, 0.44f),
                stage("v10_s4_3", "40-Hz-Reaktions-Zündung", 5, 40.0f, 40.0f, 384.0f, 0.38f, gamma = true)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.16f,
            divineSphereIndex = 26
        ),
        BrainwavePreset(
            id = "v10_spec_cinematic_story_forge",
            name = "Film- & Weltenbau-Schmiede (Theta-Alpha)",
            nameEn = "Cinematic Worldbuilding Forge (Theta-Alpha)",
            category = ProgramCategory.CREATIVITY,
            description = "Weites bilaterales 3D-Klangkino aus Cyberpunk-Pad und Sternenstaub-FM (Vol. 5): öffnet bei 6,2 Hz lebendige Bildwelten für Drehbuch, Roman, Konzeptkunst und Game-Design.",
            descriptionEn = "Expansive bilateral 3D sonic cinema blending cyberpunk pads and Stardust FM (Vol. 5): unlocks vivid imagery at 6.2 Hz for screenwriting, fiction, concept art and game design.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v10_s5_1", "Szene öffnen", 7, 10.5f, 8.0f, 256.0f, 0.52f),
                stage("v10_s5_2", "Bildwelten-Theta", 16, 8.0f, 6.2f, 208.5f, 0.54f),
                stage("v10_s5_3", "Handlungs-Bogen", 9, 6.2f, 9.5f, 256.0f, 0.50f),
                stage("v10_s5_4", "Klarer Entwurf", 6, 9.5f, 12.0f, 288.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CYBERPUNK,
            defaultCrossfade = 0.24f,
            droneSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v10_spec_music_ear_precision",
            name = "Klang- & Kompositions-Gehör (432/528 Hz)",
            nameEn = "Composer & Acoustic Ear Precision (432/528 Hz)",
            category = ProgramCategory.CREATIVITY,
            description = "Reine Naturton-Harfe und Genesis-Sphäre in klarem Monaural-Modus (10 → 7,83 → 11,5 Hz) — schärft das Gespür für Timing, Obertöne und Raumtiefe vor Studio-Sessions.",
            descriptionEn = "Pure just-intonation harp and Genesis sphere in clean monaural mode (10 → 7.83 → 11.5 Hz) — attunes your ear to timing, overtones and spatial depth before studio sessions.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v10_s6_1", "Gehör-Ruhe 432 Hz", 7, 10.5f, 8.5f, 432.0f, 0.50f),
                stage("v10_s6_2", "Melodie-Raum 528 Hz", 14, 8.5f, 7.83f, 528.0f, 0.52f),
                stage("v10_s6_3", "Studio-Präsenz 319,5 Hz", 7, 7.83f, 11.5f, 319.5f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v10_spec_lucid_rem_architect",
            name = "Klarer Traum- & REM-Architekt (4,5 → 40 Hz)",
            nameEn = "Lucid Dream & REM Architect (4.5 → 40 Hz)",
            category = ProgramCategory.SLEEP,
            description = "50-Minuten-Abendprogramm unter Orion-Äther (Vol. 5): senkt sanft in 4,5 Hz Traum-Theta ab und setzt ein hauchzartes 40-Hz-Klarheits-Fenster für bewusste Traum-Wahrnehmung.",
            descriptionEn = "A 50-minute evening program under Orion Ether (Vol. 5): glides smoothly into 4.5 Hz dream theta with a delicate 40 Hz clarity window to support lucid dream awareness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v10_s7_1", "Abend-Sinkflug", 10, 9.5f, 6.0f, 213.0f, 0.54f),
                stage("v10_s7_2", "REM-Theta-Feld", 20, 6.0f, 4.5f, 174.0f, 0.56f),
                stage("v10_s7_3", "Zarter 40-Hz-Klarheits-Impuls", 6, 4.5f, 4.5f, 213.0f, 0.52f, gamma = true),
                stage("v10_s7_4", "Tiefes Traum-Gleiten", 14, 4.5f, 2.2f, 136.1f, 0.58f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.26f,
            droneSphereIndex = 17
        ),
        BrainwavePreset(
            id = "v10_spec_slow_wave_08_vault",
            name = "0,8-Hz-Tiefschlaf-Tresor (Slow-Wave-Lock)",
            nameEn = "0.8 Hz Deep Sleep Vault (Slow-Wave Lock)",
            category = ProgramCategory.SLEEP,
            description = "Ultratiefer, samtiger Monaural-Abstieg über Braunrauschen und Erebus-Samt (Vol. 5) direkt in ruhige 0,8-Hz-Slow-Wave-Stabilität — ideal auch über Lautsprecher am Bett.",
            descriptionEn = "Ultra-deep velvety monaural descent over brown noise and Erebus Velvet (Vol. 5) into steady 0.8 Hz slow-wave stillness — ideal even on bedside speakers without headphones.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                stage("v10_s8_1", "Tageslast ablegen", 8, 8.5f, 4.5f, 174.0f, 0.56f),
                stage("v10_s8_2", "Delta-Schleuse", 12, 4.5f, 1.5f, 136.1f, 0.58f),
                stage("v10_s8_3", "0,8-Hz-Slow-Wave-Tresor", 25, 1.5f, 0.8f, 108.0f, 0.60f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.28f,
            droneSphereIndex = 2
        ),
        BrainwavePreset(
            id = "v10_spec_vagus_cardio_coherence",
            name = "Herz-Atem-Vagus-Resonanz (0,12 Hz)",
            nameEn = "Heart-Breath-Vagus Resonance (0.12 Hz)",
            category = ProgramCategory.HEALTH,
            description = "Sanftes bilaterales Abendritual für ruhigen Atem- und Herzrhythmus: pendelt behutsam in 0,12-Hz-Resonanz über Meeresbrandung und 125,28-Hz-Gaia-Sphäre.",
            descriptionEn = "A gentle bilateral evening ritual for calm breath and steady rhythm: glides into 0.12 Hz coherence over ocean surf and the 125.28 Hz Gaia sphere.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                stage("v10_s9_1", "Schultern & Atem lösen", 6, 10.0f, 7.83f, 174.0f, 0.54f),
                stage("v10_s9_2", "0,12-Hz-Atem-Wiege", 14, 0.15f, 0.12f, 125.28f, 0.56f),
                stage("v10_s9_3", "Warme Erdung", 6, 7.83f, 8.5f, 174.0f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v10_spec_acoustic_micro_pause",
            name = "10-Min-Akustik-Mikropause (Büro & Alltag)",
            nameEn = "10-Min Acoustic Micro-Pause (Office & Desk)",
            category = ProgramCategory.HEALTH,
            description = "Präzise 10-Minuten-Regeneration zwischen zwei Terminen ohne Kopfhörer: senkt Reizspannung auf 8,5 Hz Alpha im Sommerregen und hebt dich erfrischt auf 12,5 Hz zurück.",
            descriptionEn = "A crisp 10-minute reset between meetings without headphones: softens tension to 8.5 Hz alpha in summer rain, then brings you back refreshed at 12.5 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                stage("v10_s10_1", "Reiz-Abfall", 3, 15.0f, 9.5f, 256.0f, 0.48f),
                stage("v10_s10_2", "Alpha-Atempause", 4, 9.5f, 8.5f, 220.0f, 0.52f),
                stage("v10_s10_3", "Frischer Übergang", 3, 8.5f, 12.5f, 288.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.22f
        ),
        BrainwavePreset(
            id = "v10_spec_sovereign_radar_quiet",
            name = "Souveräner Weitblick & Reiz-Filter",
            nameEn = "Sovereign Perspective & Noise Filter",
            category = ProgramCategory.SOVEREIGN,
            description = "Schafft ruhigen inneren Abstand in lauten Phasen: kombiniert geerdete 7,83-Hz-Schumann-Stabilität mit präziser 13,5-Hz-SMR-Übersicht über der Diamant-Bastion (174 Hz).",
            descriptionEn = "Builds calm inner distance in noisy moments: blends grounded 7.83 Hz Schumann steadiness with crisp 13.5 Hz SMR perspective over the Diamond Bastion (174 Hz).",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                stage("v10_s11_1", "Störgeräusche ausblenden", 7, 15.0f, 10.0f, 174.0f, 0.50f),
                stage("v10_s11_2", "Schumann-Fundament", 12, 10.0f, 7.83f, 174.0f, 0.52f),
                stage("v10_s11_3", "Souveräne SMR-Übersicht", 9, 7.83f, 13.5f, 261.0f, 0.48f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.20f,
            divineSphereIndex = 8
        ),
        BrainwavePreset(
            id = "v10_spec_celestial_omega_cathedral",
            name = "Omega-Kathedrale & Sternen-Liturgie (963 Hz)",
            nameEn = "Omega Cathedral & Starlight Liturgy (963 Hz)",
            category = ProgramCategory.GOETTLICH,
            description = "45-Minuten-Klangkathedrale mit Orgel und Schöpfer-Kanal-Sphäre (741 Hz): gleitet tief in 5,2 Hz Theta, kulminiert im leuchtenden 40-Hz-Lichtgipfel und landet friedvoll bei 7,83 Hz.",
            descriptionEn = "A 45-minute sonic cathedral with organ and Creator Channel sphere (741 Hz): descends into 5.2 Hz theta, crests in a luminous 40 Hz clarity peak, and settles peacefully at 7.83 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                stage("v10_s12_1", "Portal der Kathedrale", 9, 10.0f, 7.0f, 481.5f, 0.52f),
                stage("v10_s12_2", "Sternen-Liturgie", 16, 7.0f, 5.2f, 240.75f, 0.54f),
                stage("v10_s12_3", "40-Hz-Omega-Licht", 10, 40.0f, 40.0f, 741.0f, 0.46f, gamma = true),
                stage("v10_s12_4", "Friedvoller Nachklang", 10, 10.0f, 7.83f, 481.5f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 37
        )
    )
}
