package com.example.model

/**
 * Vol. 12 — Chakren, Nadis & Kundalini Mastery (28 neue Mehrphasen-Programme):
 *   A. Die 7 Haupt-Chakren, Transpersonal-Chakren & Kosmische Oktave (12 Programme — Kategorie CHAKRA)
 *   B. Kundalini, Nadis, Granthis, Kriya & Erdende Integration (16 Programme — Kategorie CHAKRA)
 *
 * 100 % paritätisch mit `windows/NeuroWave/app/src/presets_chakra_kundalini_v12.rs`.
 */
object ChakraAndKundaliniPresetsV12 {

    val all: List<BrainwavePreset> = listOf(
        // =========================================================================
        // A. CHAKREN & KOSMISCHE OKTAVE — 12 PROGRAMME (CHAKRA)
        // =========================================================================
        BrainwavePreset(
            id = "v12_chakra_muladhara_root",
            name = "Muladhara · Wurzelchakra-Erdung (194,18 / 396 Hz)",
            nameEn = "Muladhara · Root Chakra Grounding (194.18 / 396 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Verbindet den Erdentag-Ton (194,18 Hz) und 396 Hz mit ruhigem 7,83-Hz-Schumann-Anker und tiefem 4,5-Hz-Theta für spürbare Standfestigkeit, Urvertrauen und geerdete Ruhe.",
            descriptionEn = "Pairs the Earth-day tone (194.18 Hz) and 396 Hz with a steady 7.83 Hz Schumann anchor and 4.5 Hz theta for grounded stability, rooted poise and quiet trust.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("v12_mul_1", "Ankommen & Erdung", 6, 10.0f, 7.83f, 194.18f, 0.52f),
                FrequencyStage("v12_mul_2", "Wurzel-Tiefe (396 Hz)", 14, 7.83f, 4.5f, 396f, 0.54f),
                FrequencyStage("v12_mul_3", "Stabile Basis", 8, 4.5f, 7.83f, 194.18f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 26
        ),
        BrainwavePreset(
            id = "v12_chakra_svadhisthana_sacral",
            name = "Svadhisthana · Sakralchakra-Fluss (210,42 / 417 Hz)",
            nameEn = "Svadhisthana · Sacral Chakra Flow (210.42 / 417 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Sanfte bilaterale Ozeanwellen auf dem Synodischen Mondton (210,42 Hz) und 417 Hz öffnen emotionalen Fluss, schöpferische Wärme und entspannte Beweglichkeit bei 6,5 Hz.",
            descriptionEn = "Soft bilateral ocean waves tuned to the synodic moon (210.42 Hz) and 417 Hz invite emotional fluidity, creative warmth and relaxed ease around 6.5 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                FrequencyStage("v12_sva_1", "Weiches Loslassen", 6, 10.5f, 8.2f, 210.42f, 0.52f),
                FrequencyStage("v12_sva_2", "Fließende Quelle (417 Hz)", 14, 8.2f, 6.5f, 417f, 0.50f),
                FrequencyStage("v12_sva_3", "Warme Harmonie", 6, 6.5f, 8.5f, 210.42f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.25f,
            divineSphereIndex = 21
        ),
        BrainwavePreset(
            id = "v12_chakra_manipura_solar",
            name = "Manipura · Solarplexus-Sonnenkraft (126,22 / 528 Hz)",
            nameEn = "Manipura · Solar Plexus Sun Power (126.22 / 528 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Klare isochrone Sonnen-Impulse auf 252,44 Hz (Oktave des Sonnentons 126,22 Hz) und 528 Hz wecken bei 14,5 Hz innere Ausstrahlung, Mut und ruhige Selbstwirksamkeit.",
            descriptionEn = "Crisp isochronic solar pulses on 252.44 Hz (octave of the 126.22 Hz sun tone) and 528 Hz awaken radiant composure, inner drive and clear confidence at 14.5 Hz.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                FrequencyStage("v12_man_1", "Zentrum sammeln", 5, 10.0f, 12.0f, 252.44f, 0.48f),
                FrequencyStage("v12_man_2", "Sonnenfeuer (528 Hz)", 14, 12.0f, 14.5f, 528f, 0.44f),
                FrequencyStage("v12_man_3", "Strahlende Gelassenheit", 6, 14.5f, 11.5f, 252.44f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 18
        ),
        BrainwavePreset(
            id = "v12_chakra_anahata_heart",
            name = "Anahata · Herzchakra-Kohärenz (136,1 / 639 Hz)",
            nameEn = "Anahata · Heart Chakra Coherence (136.1 / 639 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Der klassische OM-Jahreston (136,1 Hz) verschmilzt mit 639 Hz und Äther-Harfe zu einer weiten Herzraum-Meditation über 7,83 Hz bis in stille 6,39-Hz-Verbundenheit.",
            descriptionEn = "The classic OM earth-year tone (136.1 Hz) blends with 639 Hz and aether harp for a spacious heart-centered meditation gliding from 7.83 Hz into serene 6.39 Hz openness.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("v12_ana_1", "Brustraum weiten", 6, 10.5f, 7.83f, 136.1f, 0.52f),
                FrequencyStage("v12_ana_2", "Herz-Resonanz (639 Hz)", 16, 7.83f, 6.39f, 639f, 0.52f),
                FrequencyStage("v12_ana_3", "Stilles Mitgefühl", 8, 6.39f, 10.0f, 272.2f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v12_chakra_vishuddha_throat",
            name = "Vishuddha · Halschakra-Klarheit (141,27 / 741 Hz)",
            nameEn = "Vishuddha · Throat Chakra Clarity (141.27 / 741 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Merkur-Oktave (282,54 Hz) und kristalline 741-Hz-Obertöne schaffen bei 13,5 Hz bis 9,6 Hz einen klaren Resonanzraum für authentischen Ausdruck, freies Sprechen und Zuhören.",
            descriptionEn = "Mercury octave (282.54 Hz) and crystalline 741 Hz overtones open a lucid acoustic space between 13.5 Hz and 9.6 Hz for authentic expression, clear voice and deep listening.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                FrequencyStage("v12_vis_1", "Raum für Klang", 5, 11.0f, 13.5f, 282.54f, 0.48f),
                FrequencyStage("v12_vis_2", "Kristall-Stimme (741 Hz)", 14, 13.5f, 11.0f, 741f, 0.46f),
                FrequencyStage("v12_vis_3", "Offene Klarheit", 6, 11.0f, 9.6f, 282.54f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 3
        ),
        BrainwavePreset(
            id = "v12_chakra_ajna_third_eye",
            name = "Ajna · Stirnchakra & Innere Schau (221,23 / 852 Hz)",
            nameEn = "Ajna · Third Eye & Inner Vision (221.23 / 852 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Kombiniert den Venuston (221,23 Hz) und 852 Hz mit tiefem 6-Hz-Indigo-Theta und einem feinen 40-Hz-Klarheits-Fenster für ruhige Intuition und innere Bildkraft.",
            descriptionEn = "Combines the Venus tone (221.23 Hz) and 852 Hz with calm 6 Hz indigo theta and a delicate 40 Hz clarity window for serene intuition and clear inner imagery.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("v12_ajn_1", "Blick nach innen", 6, 9.5f, 6.5f, 221.23f, 0.50f),
                FrequencyStage("v12_ajn_2", "Indigo-Weite (852 Hz)", 12, 6.5f, 6.0f, 852f, 0.48f),
                FrequencyStage("v12_ajn_3", "40-Hz-Einsichtsfenster", 8, 6.0f, 6.0f, 426f, 0.44f, gammaPulseOverlay = true),
                FrequencyStage("v12_ajn_4", "Ruhige Rückkehr", 6, 6.0f, 7.83f, 221.23f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 34
        ),
        BrainwavePreset(
            id = "v12_chakra_sahasrara_crown",
            name = "Sahasrara · Kronenchakra-Lotus (172,06 / 963 Hz)",
            nameEn = "Sahasrara · Crown Chakra Lotus (172.06 / 963 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Platonisches Jahr (172,06 Hz) und leuchtende 963 Hz tragen das Bewusstsein sanft über 4,2 Hz bis in 0,4-Hz-Epsilon-Stille und schließen geerdet bei 7,83 Hz.",
            descriptionEn = "Platonic year (172.06 Hz) and luminous 963 Hz carry awareness gently through 4.2 Hz into 0.4 Hz epsilon stillness, closing with a grounded 7.83 Hz return.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("v12_sah_1", "Stille Öffnung", 6, 8.5f, 5.5f, 172.06f, 0.52f),
                FrequencyStage("v12_sah_2", "Tausendblättriger Lotus", 12, 5.5f, 4.2f, 963f, 0.50f),
                FrequencyStage("v12_sah_3", "Epsilon-Krone (0,4 Hz)", 10, 0.4f, 0.4f, 481.5f, 0.55f),
                FrequencyStage("v12_sah_4", "Sanfte Erdung", 6, 4.5f, 7.83f, 172.06f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CATHEDRAL_ORGAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 31
        ),
        BrainwavePreset(
            id = "v12_chakra_earth_star_vasundhara",
            name = "Erdstern-Chakra · Tiefenwurzel (68,05 / 174 Hz)",
            nameEn = "Earth Star Chakra · Deep Anchor (68.05 / 174 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Besonders erdende Sitzung unterhalb des Wurzelchakras mit warmen 174-Hz- und 136,1-Hz-Tiefenwellen bis 2,8 Hz — wohltuend bei innerer Unruhe oder nach langer Kopfarbeit.",
            descriptionEn = "Deeply grounding sub-root session with warm 174 Hz and 136.1 Hz low-register tones descending to 2.8 Hz — soothing after heavy mental work or restlessness.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                FrequencyStage("v12_ear_1", "Gewicht spüren", 6, 8.5f, 5.5f, 174f, 0.54f),
                FrequencyStage("v12_ear_2", "Erdstern-Tiefe", 14, 5.5f, 2.8f, 136.1f, 0.56f),
                FrequencyStage("v12_ear_3", "Ruhige Standfestigkeit", 6, 2.8f, 6.8f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.BROWN_NOISE,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v12_chakra_high_heart_thymus",
            name = "Hohes Herz · Thymus-Brücke (528 / 639 Hz)",
            nameEn = "Higher Heart · Thymus Bridge (528 / 639 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Verbindet Herz- und Halschakra über sanftes 3D-Wiegen auf 528 Hz und 639 Hz bei 6,8 Hz für liebevolle Sprache, innere Weite und friedliche Präsenz.",
            descriptionEn = "Bridges heart and throat centers with a soft 3D cradle on 528 Hz and 639 Hz at 6.8 Hz for compassionate expression, inner spaciousness and peaceful presence.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                FrequencyStage("v12_hht_1", "Sanfte Öffnung", 6, 10.0f, 7.83f, 528f, 0.52f),
                FrequencyStage("v12_hht_2", "Türkis-Brücke (639 Hz)", 14, 7.83f, 6.8f, 639f, 0.50f),
                FrequencyStage("v12_hht_3", "Friedliche Präsenz", 6, 6.8f, 10.2f, 528f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 24
        ),
        BrainwavePreset(
            id = "v12_chakra_bindu_visarga",
            name = "Bindu Visarga · Mondpunkt-Stille (210,42 / 852 Hz)",
            nameEn = "Bindu Visarga · Lunar Point Stillness (210.42 / 852 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Kontemplative Sitzung für den stillen Punkt am Hinterkopf: gleitet auf 210,42 Hz und 852 Hz über 4,8 Hz in kristalline 0,5-Hz-Ruhe und kehrt sanft zu 7,5 Hz zurück.",
            descriptionEn = "Contemplative session honoring the serene lunar point at the back of the crown: glides on 210.42 Hz and 852 Hz through 4.8 Hz into 0.5 Hz quietude before returning to 7.5 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("v12_bin_1", "Stiller Sammlungspunkt", 6, 8.5f, 5.5f, 210.42f, 0.52f),
                FrequencyStage("v12_bin_2", "Mondpunkt-Theta", 12, 5.5f, 4.8f, 852f, 0.50f),
                FrequencyStage("v12_bin_3", "Nektar-Stille (0,5 Hz)", 8, 0.5f, 0.5f, 426f, 0.54f),
                FrequencyStage("v12_bin_4", "Klarer Nachklang", 6, 4.8f, 7.5f, 210.42f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.SPACE_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 35
        ),
        BrainwavePreset(
            id = "v12_chakra_soul_star_transpersonal",
            name = "Seelenstern-Chakra · Äther-Halo (432 / 963 Hz)",
            nameEn = "Soul Star Chakra · Ethereal Halo (432 / 963 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Weitet das meditierende Gewahrsein über die Krone hinaus auf 432 Hz und 963 Hz mit 5,2-Hz-Theta, leisem 40-Hz-Oberton-Halo und sanfter Schumann-Verankerung.",
            descriptionEn = "Expands meditative awareness above the crown on 432 Hz and 963 Hz with 5.2 Hz theta, a gossamer 40 Hz overtone halo and gentle Schumann grounding.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("v12_sst_1", "Kronen-Übergang", 6, 9.0f, 6.0f, 432f, 0.50f),
                FrequencyStage("v12_sst_2", "Äther-Halo (963 Hz)", 14, 5.2f, 5.2f, 963f, 0.46f, gammaPulseOverlay = true),
                FrequencyStage("v12_sst_3", "Geerdete Integration", 8, 5.2f, 7.83f, 216f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 19
        ),
        BrainwavePreset(
            id = "v12_chakra_cosmic_octave_7_ascent",
            name = "7-Chakren-Kosmische-Oktave (Cousto-Aufstieg)",
            nameEn = "7-Chakra Cosmic Octave (Cousto Ascent)",
            category = ProgramCategory.CHAKRA,
            description = "Authentischer 7-Phasen-Aufstieg durch alle sieben Planeten-Oktaven nach Hans Cousto (194,18 → 210,42 → 126,22 → 136,10 → 141,27 → 221,23 → 172,06 Hz) auf Tibetischem Monochord.",
            descriptionEn = "Authentic 7-stage ascent through all seven Cosmic Octave chakra tones by Hans Cousto (194.18 to 210.42 to 126.22 to 136.10 to 141.27 to 221.23 to 172.06 Hz) over Tibetan monochord.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("v12_co_1", "1 · Muladhara (194,18 Hz)", 4, 7.83f, 7.83f, 194.18f, 0.52f),
                FrequencyStage("v12_co_2", "2 · Svadhisthana (210,42 Hz)", 4, 7.83f, 7.0f, 210.42f, 0.52f),
                FrequencyStage("v12_co_3", "3 · Manipura (126,22 Hz)", 4, 7.0f, 9.5f, 126.22f, 0.50f),
                FrequencyStage("v12_co_4", "4 · Anahata (136,10 Hz)", 4, 9.5f, 7.83f, 136.10f, 0.50f),
                FrequencyStage("v12_co_5", "5 · Vishuddha (141,27 Hz)", 4, 7.83f, 10.5f, 141.27f, 0.50f),
                FrequencyStage("v12_co_6", "6 · Ajna (221,23 Hz)", 4, 10.5f, 6.0f, 221.23f, 0.50f),
                FrequencyStage("v12_co_7", "7 · Sahasrara (172,06 Hz)", 4, 6.0f, 7.83f, 172.06f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 33
        ),

        // =========================================================================
        // B. KUNDALINI, NADIS, GRANTHIS & ERDUNG — 16 PROGRAMME (CHAKRA)
        // =========================================================================
        BrainwavePreset(
            id = "v12_kundalini_ida_lunar_cool",
            name = "Ida Nadi · Mondkanal & Kühle Ruhe",
            nameEn = "Ida Nadi · Lunar Channel & Cooling Calm",
            category = ProgramCategory.CHAKRA,
            description = "Beruhigt den linken, kühlenden Mondkanal (Ida) über 210,42 Hz und sanfte bilaterale Ozeanwellen von 9,5 Hz bis in friedliche 5,5-Hz-Entspannung.",
            descriptionEn = "Soothes the cooling left lunar channel (Ida) on 210.42 Hz with gentle bilateral ocean swells drifting from 9.5 Hz into serene 5.5 Hz calm.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                FrequencyStage("v12_ida_1", "Kühlender Ausatem", 6, 9.5f, 7.5f, 210.42f, 0.52f),
                FrequencyStage("v12_ida_2", "Mondfluss-Tiefe", 14, 7.5f, 5.5f, 210.42f, 0.54f),
                FrequencyStage("v12_ida_3", "Ruhige Balance", 6, 5.5f, 7.83f, 136.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 15
        ),
        BrainwavePreset(
            id = "v12_kundalini_pingala_solar_vital",
            name = "Pingala Nadi · Sonnenkanal & Klare Lebenskraft",
            nameEn = "Pingala Nadi · Solar Channel & Crisp Vitality",
            category = ProgramCategory.CHAKRA,
            description = "Aktiviert den rechten, wärmenden Sonnenkanal (Pingala) mit präzisen isochronen Impulsen auf 252,44 Hz und 396 Hz für wache Klarheit und ausgeglichene Tatkraft.",
            descriptionEn = "Enlivens the warming right solar channel (Pingala) with crisp isochronic pulses on 252.44 Hz and 396 Hz for alert clarity and poised vitality.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                FrequencyStage("v12_pin_1", "Sonnenwärme wecken", 5, 10.5f, 13.0f, 252.44f, 0.48f),
                FrequencyStage("v12_pin_2", "Pingala-Vitalstrom", 12, 13.0f, 15.5f, 396f, 0.44f),
                FrequencyStage("v12_pin_3", "Ausbalancierte Wachheit", 6, 15.5f, 12.0f, 252.44f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.FIRE,
            defaultCrossfade = 0.22f,
            divineSphereIndex = 10
        ),
        BrainwavePreset(
            id = "v12_kundalini_sushumna_central_axis",
            name = "Sushumna Nadi · Öffnung der Zentralachse",
            nameEn = "Sushumna Nadi · Central Axis Alignment",
            category = ProgramCategory.CHAKRA,
            description = "Führt Ida und Pingala in die stille Mittelachse der Wirbelsäule: steigt harmonisch von 136,1 Hz über 432 Hz bis 963 Hz mit 5,2-Hz-Theta und 40-Hz-Kohärenz.",
            descriptionEn = "Harmonizes Ida and Pingala into the quiet central spinal axis, ascending from 136.1 Hz through 432 Hz to 963 Hz with 5.2 Hz theta and 40 Hz coherence.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("v12_sus_1", "Achse zentrieren", 6, 9.5f, 7.83f, 136.1f, 0.52f),
                FrequencyStage("v12_sus_2", "Mittlerer Kanal (432 Hz)", 12, 7.83f, 5.2f, 432f, 0.48f),
                FrequencyStage("v12_sus_3", "Sushumna-Licht (963 Hz)", 10, 5.2f, 5.2f, 963f, 0.44f, gammaPulseOverlay = true),
                FrequencyStage("v12_sus_4", "Geerdete Stille", 7, 5.2f, 7.83f, 136.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.HARMONIC_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 33
        ),
        BrainwavePreset(
            id = "v12_kundalini_nadi_shodhana_pulse",
            name = "Nadi Shodhana · Wechselatem-Taktgeber",
            nameEn = "Nadi Shodhana · Alternate-Nostril Pacer",
            category = ProgramCategory.CHAKRA,
            description = "Begleitet das yogische Wechselatmen mit einer weichen bilateralen Links-Rechts-Welle auf 136,1 Hz und 432 Hz für ruhige Hemisphären-Harmonie bei 7,83 Hz.",
            descriptionEn = "Accompanies yogic alternate-nostril breathing with a smooth bilateral left-right sway on 136.1 Hz and 432 Hz for calm hemispheric harmony around 7.83 Hz.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                FrequencyStage("v12_nsh_1", "Atemrhythmus finden", 5, 10.0f, 8.5f, 136.1f, 0.52f),
                FrequencyStage("v12_nsh_2", "Wechselatem-Balance", 15, 8.5f, 7.83f, 432f, 0.50f),
                FrequencyStage("v12_nsh_3", "Freie Mitte", 5, 7.83f, 9.0f, 136.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 39
        ),
        BrainwavePreset(
            id = "v12_kundalini_gentle_serpent_rise",
            name = "Sanfter Kundalini-Aufstieg (7-Stufen-Welle)",
            nameEn = "Gentle Kundalini Ascent (7-Stage Wave)",
            category = ProgramCategory.CHAKRA,
            description = "Achtsamer, schrittweiser Solfeggio-Aufstieg über alle sieben Energiezentren von 174 Hz bis 963 Hz und abschließende Erdung auf 136,1 Hz — ruhig, getragen und niemals überfordernd.",
            descriptionEn = "Mindful, gradual Solfeggio wave ascending across all seven centers from 174 Hz to 963 Hz and concluding with calm 136.1 Hz grounding — smooth, supportive and never overwhelming.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("v12_gsr_1", "Basis-Erdung (174 Hz)", 5, 7.83f, 6.5f, 174f, 0.52f),
                FrequencyStage("v12_gsr_2", "Wurzel & Sakral (396 Hz)", 5, 6.5f, 6.0f, 396f, 0.52f),
                FrequencyStage("v12_gsr_3", "Mitte & Sonne (528 Hz)", 5, 6.0f, 7.83f, 528f, 0.50f),
                FrequencyStage("v12_gsr_4", "Herz & Stimme (639 Hz)", 5, 7.83f, 6.8f, 639f, 0.50f),
                FrequencyStage("v12_gsr_5", "Stirn-Klarheit (852 Hz)", 5, 6.8f, 5.5f, 852f, 0.50f),
                FrequencyStage("v12_gsr_6", "Kronen-Weite (963 Hz)", 5, 5.5f, 4.5f, 963f, 0.52f),
                FrequencyStage("v12_gsr_7", "Erdender Abschluss (136,1 Hz)", 5, 4.5f, 7.83f, 136.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 33
        ),
        BrainwavePreset(
            id = "v12_kundalini_microcosmic_orbit",
            name = "Kleiner Energiekreislauf (Mikrokosmischer Orbit)",
            nameEn = "Microcosmic Orbit Circulation",
            category = ProgramCategory.CHAKRA,
            description = "Begleitet das kreisende Spüren entlang von Rücken- und Vorderlinie: steigt sanft auf 272,2 Hz zur Krone, ruht im 5,5-Hz-Scheitelpunkt und sinkt warm in den Bauchraum zurück.",
            descriptionEn = "Guides continuous circulation up the spine and down the front meridian: ascends gently on 272.2 Hz to the crown, pauses at 5.5 Hz and settles warmly into the lower belly.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                FrequencyStage("v12_mco_1", "Unteres Dantian sammeln", 6, 9.5f, 7.5f, 136.1f, 0.52f),
                FrequencyStage("v12_mco_2", "Rückenlinie Aufstieg", 10, 7.5f, 6.0f, 272.2f, 0.50f),
                FrequencyStage("v12_mco_3", "Scheitel-Wende (432 Hz)", 8, 6.0f, 5.5f, 432f, 0.50f),
                FrequencyStage("v12_mco_4", "Vorderlinie & Speicher", 8, 5.5f, 7.83f, 136.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 36
        ),
        BrainwavePreset(
            id = "v12_kundalini_brahma_granthi_release",
            name = "Brahma Granthi · Wurzel-Knoten Sanft Lösen",
            nameEn = "Brahma Granthi · Soft Root-Knot Release",
            category = ProgramCategory.CHAKRA,
            description = "Widmet sich dem ersten yogischen Knoten im Becken- und Wurzelbereich mit tiefem 396-Hz- und 174-Hz-Klangteppich bei 5,5 Hz zum geduldigen Loslassen von Festhalten.",
            descriptionEn = "Honors the first yogic knot in the root and pelvic region with a warm 396 Hz and 174 Hz sonic tapestry at 5.5 Hz for patient release of inner tension.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                FrequencyStage("v12_bgr_1", "Beckenraum entspannen", 6, 10.0f, 7.5f, 396f, 0.52f),
                FrequencyStage("v12_bgr_2", "Tiefes Loslassen (174 Hz)", 14, 7.5f, 5.5f, 174f, 0.54f),
                FrequencyStage("v12_bgr_3", "Geerdete Freiheit", 6, 5.5f, 7.83f, 194.18f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.DEEP_GONG,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 26
        ),
        BrainwavePreset(
            id = "v12_kundalini_vishnu_granthi_heart",
            name = "Vishnu Granthi · Herz-Knoten in Weite Öffnen",
            nameEn = "Vishnu Granthi · Opening the Heart Knot",
            category = ProgramCategory.CHAKRA,
            description = "Begleitet das weiche Lösen emotionaler Enge am zweiten Knoten im Herzbereich mit 528 Hz, 639 Hz und schwebender Äther-Harfe bei 6,0 Hz Theta.",
            descriptionEn = "Supports gentle softening of emotional guardedness at the second heart-center knot with 528 Hz, 639 Hz and floating aether harp around 6.0 Hz theta.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("v12_vgr_1", "Herzraum weich werden", 6, 9.5f, 7.5f, 528f, 0.52f),
                FrequencyStage("v12_vgr_2", "Weite & Hingabe (639 Hz)", 14, 7.5f, 6.0f, 639f, 0.52f),
                FrequencyStage("v12_vgr_3", "Offene Wärme", 6, 6.0f, 10.0f, 528f, 0.50f)
            ),
            defaultAmbientSound = DefaultAmbientSound.AETHER_HARP,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 16
        ),
        BrainwavePreset(
            id = "v12_kundalini_rudra_granthi_crown",
            name = "Rudra Granthi · Stirn-Knoten & Stille Klarheit",
            nameEn = "Rudra Granthi · Brow-Knot & Clear Stillness",
            category = ProgramCategory.CHAKRA,
            description = "Beruhigt mentales Festhalten am dritten yogischen Knoten zwischen den Brauen mit 852 Hz, 963 Hz, tiefem 4,5-Hz-Theta und kristallinem 40-Hz-Klarheits-Schimmer.",
            descriptionEn = "Quiets mental over-grasping at the third yogic knot at the brow with 852 Hz, 963 Hz, deep 4.5 Hz theta and a crystalline 40 Hz clarity shimmer.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("v12_rgr_1", "Gedanken-Stille", 6, 8.5f, 5.5f, 852f, 0.50f),
                FrequencyStage("v12_rgr_2", "Offene Transparenz", 12, 5.5f, 4.5f, 963f, 0.46f, gammaPulseOverlay = true),
                FrequencyStage("v12_rgr_3", "Klare Rückkehr", 7, 4.5f, 7.83f, 221.23f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CRYSTAL,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 32
        ),
        BrainwavePreset(
            id = "v12_kundalini_shakti_gamma_bliss",
            name = "Kundalini Shakti · Theta-Gamma-Kohärenz (5,5 × 40 Hz)",
            nameEn = "Kundalini Shakti · Theta-Gamma Coherence (5.5 × 40 Hz)",
            category = ProgramCategory.CHAKRA,
            description = "Verbindet hingebungsvolles 5,5-Hz-Theta mit leuchtendem 40-Hz-Gamma-Oberton auf 528 Hz und 963 Hz im Goldenen Chor und landet sanft bei 7,83 Hz.",
            descriptionEn = "Unites devotional 5.5 Hz theta with a luminous 40 Hz gamma overtone on 528 Hz and 963 Hz inside the Golden Choir, landing gently at 7.83 Hz.",
            mode = EntrainmentMode.HYBRID,
            stages = listOf(
                FrequencyStage("v12_shk_1", "Hingabe öffnen", 6, 9.5f, 6.5f, 528f, 0.50f),
                FrequencyStage("v12_shk_2", "Shakti 5,5×40 Hz Kohärenz", 16, 5.5f, 5.5f, 963f, 0.44f, gammaPulseOverlay = true),
                FrequencyStage("v12_shk_3", "Dankbare Erdung", 8, 5.5f, 7.83f, 264f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CHOIR_DRONE,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 14
        ),
        BrainwavePreset(
            id = "v12_kundalini_prana_breath_wave",
            name = "Prana-Atemwelle · 5-Elemente-Vitalisierung",
            nameEn = "Prana Breath Wave · Five-Elements Vitalization",
            category = ProgramCategory.CHAKRA,
            description = "Luftige, belebende Begleitung für Pranayama-Praxis: isochrone Alpha-SMR-Wellen (10 → 12,5 → 8,5 Hz) auf 528 Hz und sanftem Bergwind für frische Lebendigkeit.",
            descriptionEn = "Airy, uplifting accompaniment for pranayama practice: isochronic alpha-SMR waves (10 to 12.5 to 8.5 Hz) on 528 Hz and mountain wind for refreshed vitality.",
            mode = EntrainmentMode.ISOCHRONIC,
            stages = listOf(
                FrequencyStage("v12_pra_1", "Atem vertiefen", 5, 10.0f, 11.5f, 264f, 0.48f),
                FrequencyStage("v12_pra_2", "Prana-Aufbau (528 Hz)", 12, 11.5f, 12.5f, 528f, 0.46f),
                FrequencyStage("v12_pra_3", "Ruhiges Nachspüren", 6, 12.5f, 8.5f, 264f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.WIND,
            defaultCrossfade = 0.24f,
            divineSphereIndex = 20
        ),
        BrainwavePreset(
            id = "v12_kundalini_mula_bandha_anchor",
            name = "Mula-Bandha · Erdende Becken-Verankerung",
            nameEn = "Mula Bandha · Grounding Pelvic Anchor",
            category = ProgramCategory.CHAKRA,
            description = "Bewusste Erdungs-Sitzung, um nach intensiver Meditation oder Atemarbeit wieder voll im Körper anzukommen: warme 174 Hz und 136,1 Hz im Regen bis 4,0 Hz und 7,83 Hz.",
            descriptionEn = "Dedicated grounding session to settle fully back into the body after deep meditation or breathwork: warm 174 Hz and 136.1 Hz in soft rain through 4.0 Hz to 7.83 Hz.",
            mode = EntrainmentMode.MONAURAL,
            stages = listOf(
                FrequencyStage("v12_mba_1", "Energie absenken", 6, 8.5f, 5.5f, 174f, 0.54f),
                FrequencyStage("v12_mba_2", "Tiefe Körper-Verankerung", 10, 5.5f, 4.0f, 136.1f, 0.54f),
                FrequencyStage("v12_mba_3", "Wache Erdung", 6, 4.0f, 7.83f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.RAIN,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 28
        ),
        BrainwavePreset(
            id = "v12_kundalini_kriya_spinal_breath",
            name = "Kriya-Wirbelsäulen-Meditation (Spinal Breath)",
            nameEn = "Kriya Spinal Breath Meditation",
            category = ProgramCategory.CHAKRA,
            description = "Klassische stille Wirbelsäulen-Konzentration auf reinen OM-Oktaven (136,1 → 272,2 → 544,4 Hz) und Monochord — führt geordnet von 9 Hz über 5,8 Hz bis 4,5 Hz.",
            descriptionEn = "Classic tranquil spinal focus tuned to pure OM octaves (136.1 to 272.2 to 544.4 Hz) over monochord — moving gracefully from 9 Hz through 5.8 Hz to 4.5 Hz.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("v12_kry_1", "Wirbelsäule spüren", 6, 9.0f, 7.0f, 136.1f, 0.52f),
                FrequencyStage("v12_kry_2", "Stiller Atemkanal", 12, 7.0f, 5.8f, 272.2f, 0.50f),
                FrequencyStage("v12_kry_3", "Kriya-Versenkung", 10, 5.8f, 4.5f, 544.4f, 0.50f),
                FrequencyStage("v12_kry_4", "Klarer Rückweg", 6, 4.5f, 7.83f, 136.1f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.MONOCHORD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 11
        ),
        BrainwavePreset(
            id = "v12_kundalini_nadayoga_inner_sound",
            name = "Nada Yoga · Innerer Klang & Anahata-Stille",
            nameEn = "Nada Yoga · Inner Sound & Unstruck Stillness",
            category = ProgramCategory.CHAKRA,
            description = "Feines Lauschen auf die Stille zwischen den Tönen: modale Tempel-Klangschalen auf 432 Hz und 852 Hz gleiten bis in 0,45-Hz-Epsilon-Ruhe für tiefe kontemplative Präsenz.",
            descriptionEn = "Subtle listening to the silence between tones: modal temple singing bowls on 432 Hz and 852 Hz glide into 0.45 Hz epsilon hush for deep contemplative presence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("v12_nad_1", "Lauschen öffnen", 6, 8.8f, 6.2f, 432f, 0.52f),
                FrequencyStage("v12_nad_2", "Feiner Obertonraum", 12, 6.2f, 5.0f, 852f, 0.50f),
                FrequencyStage("v12_nad_3", "Anahata-Stille (0,45 Hz)", 10, 0.45f, 0.45f, 432f, 0.55f),
                FrequencyStage("v12_nad_4", "Ruhiges Ausklingen", 6, 5.0f, 7.5f, 216f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.TEMPLE_BOWLS,
            defaultCrossfade = 0.28f,
            divineSphereIndex = 34
        ),
        BrainwavePreset(
            id = "v12_kundalini_golden_torus_field",
            name = "Goldenes Torus-Feld · Ganzkörper-Harmonisierung",
            nameEn = "Golden Torus Field · Full-Body Harmonization",
            category = ProgramCategory.CHAKRA,
            description = "Verbindet Wurzel und Krone in einem schwebenden bilateralen 3D-Klangfeld auf dem Goldenen Schnitt (414,2 Hz) und 528 Hz bei 7,83 Hz und 6,18 Hz für ganzheitliche Balance.",
            descriptionEn = "Unites root and crown inside a floating 3D bilateral field tuned to the golden ratio (414.2 Hz) and 528 Hz at 7.83 Hz and 6.18 Hz for whole-body equilibrium.",
            mode = EntrainmentMode.BILATERAL,
            stages = listOf(
                FrequencyStage("v12_tor_1", "Feld aufspannen", 6, 10.5f, 7.83f, 414.2f, 0.50f),
                FrequencyStage("v12_tor_2", "Phi-Torus-Fluss (6,18 Hz)", 14, 7.83f, 6.18f, 528f, 0.50f),
                FrequencyStage("v12_tor_3", "Harmonischer Ausklang", 8, 6.18f, 10.0f, 414.2f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
            defaultCrossfade = 0.26f,
            divineSphereIndex = 22
        ),
        BrainwavePreset(
            id = "v12_kundalini_cool_down_integration",
            name = "Kundalini-Integration · Sanftes Abkühlen & Erden",
            nameEn = "Kundalini Integration · Gentle Cool-Down & Grounding",
            category = ProgramCategory.CHAKRA,
            description = "Sanfter, ausgleichender Ausklang nach intensiven Chakra-, Yoga- oder Kundalini-Sitzungen: kühle Meeresbrandung auf 125,28 Hz und 174 Hz führt beruhigend zurück in den Alltag.",
            descriptionEn = "Soothing, balancing cool-down after intensive chakra, yoga or kundalini sessions: calm ocean surf on 125.28 Hz and 174 Hz eases you smoothly back into grounded daily presence.",
            mode = EntrainmentMode.BINAURAL,
            stages = listOf(
                FrequencyStage("v12_cdi_1", "Wellen glätten", 6, 7.83f, 6.0f, 174f, 0.54f),
                FrequencyStage("v12_cdi_2", "Samtige Ruhe (125,28 Hz)", 10, 6.0f, 4.5f, 125.28f, 0.54f),
                FrequencyStage("v12_cdi_3", "Alltags-Präsenz", 6, 4.5f, 10.0f, 174f, 0.52f)
            ),
            defaultAmbientSound = DefaultAmbientSound.OCEAN,
            defaultCrossfade = 0.30f,
            divineSphereIndex = 28
        )
    )
}
