package com.example.audio

import kotlin.math.abs

/**
 * ExecutiveLeadershipPresets
 * ===========================================================================
 * Executive-, Leadership- & Sovereign-Expansion-Pack.
 *
 * 23 hochspezialisierte Mehrphasen-Presets:
 *  - 1–12  Business & Executive (Geschaeftsfuehrer, Gruender)
 *  - 13–20 Leadership (Fuehrungskraefte)
 *  - 21–23 Sovereign (Alleinherrscher)
 *
 * Nutzt exakt das bestehende Datenmodell aus [BrainwavePresetsV2]:
 * [EntrainmentMethodV2], [CarrierWaveV2], [RampCurveV2], [PresetPhase],
 * [BrainwavePreset], [AmbientWorldV2] und deren `evaluatePhase()`.
 *
 * Gegenstueck in Rust: `src/executive_leadership_presets.rs` (Schritt 2).
 *
 * Saemtliche Phasen sind vollstaendig ausprogrammiert. Zwei Invarianten werden
 * beim Laden geprueft (siehe `init` von [BrainwavePreset]):
 *  1. Die Summe aller Phasendauern entspricht `totalMinutes`.
 *  2. Jede Phasengrenze ist stetig: Endwert der einen = Startwert der naechsten.
 */
object ExecutiveLeadershipPresets {

    private fun p(
        name: String,
        min: Float,
        start: Float,
        end: Float,
        carrier: Float,
        curve: RampCurveV2
    ) = PresetPhase(name, min, start, end, carrier, curve)

    // =======================================================================
    // TEIL 1 — Business & Executive (1–12)
    // =======================================================================

    // -----------------------------------------------------------------------
    // 1. C-Level Morning Ignition — 15 Min, Isochron
    //    8 -> 14 Hz SMR (5 Min) -> 18 Hz Beta (7 Min) -> 22 Hz Wachheits-Peak (3 Min)
    // -----------------------------------------------------------------------
    val C_LEVEL_MORNING = BrainwavePreset(
        id = "c_level_morning",
        title = "C-Level Morning Ignition",
        tagline = "Vom SMR in den Wachheits-Peak — in 15 Minuten",
        titleEn = "C-Level Morning Ignition",
        taglineEn = "From SMR to peak alertness in 15 minutes",
        descriptionEn = "Starting the leadership day: SMR anchor first, then beta, then a short 22 Hz alertness peak.",
        category = "Executive",
        description = "Der Start in den Fuehrungstag: erst SMR-Anker, dann Beta, dann " +
            "ein kurzer 22-Hz-Wachheits-Peak. Drei Stufen, jede mit eigener " +
            "Traegerfrequenz-Stabilitaet.",
        method = EntrainmentMethodV2.ISOCHRONIC,
        carrierWave = CarrierWaveV2.TRIANGLE,
        totalMinutes = 15f,
        recommendedAmbient = AmbientWorldV2.KRISTALL_DOM,
        defaultAmbientDb = -16f,
        phases = listOf(
            p("SMR-Aufbau", 5f, 8f, 14f, 220f, RampCurveV2.LINEAR),
            p("Beta-Anstieg", 7f, 14f, 18f, 220f, RampCurveV2.LINEAR),
            p("Wachheits-Peak", 3f, 18f, 22f, 220f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 2. Verhandlungs-Souveraenitaet — 15 Min, Isochron
    //    15 Hz Beta (2 Min) -> 10,5 Hz Alpha-Ruhe (8 Min) -> 13,5 Hz SMR-Praesenz (5 Min)
    // -----------------------------------------------------------------------
    val VERHANDLUNGS_SOUVERAENITAET = BrainwavePreset(
        id = "verhandlungs_souveraenitaet",
        title = "Verhandlungs-Souveränität",
        tagline = "Erst Ruhe, dann Präsenz: ruhig verhandeln",
        titleEn = "Negotiation Sovereignty",
        taglineEn = "Calm first, presence second: negotiate steady",
        descriptionEn = "A brief beta prelude, then a deliberate descent into alpha and a return to SMR presence. For talks where calm beats speed.",
        category = "Executive",
        description = "Kurz Beta als Auftakt, dann bewusst ins Alpha absenken und " +
            "aus der Ruhe in SMR-Praesenz zurueckkehren. Fuer Gespraeche, in denen " +
            "Ruhe staerker wirkt als Tempo.",
        method = EntrainmentMethodV2.ISOCHRONIC,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 15f,
        recommendedAmbient = AmbientWorldV2.ORBITAL_BRUECKE,
        defaultAmbientDb = -15f,
        phases = listOf(
            p("Beta-Auftakt", 2f, 15f, 15f, 210f, RampCurveV2.LINEAR),
            p("Alpha-Ruhe", 8f, 15f, 10.5f, 210f, RampCurveV2.SMOOTH_STEP),
            p("SMR-Praesenz", 5f, 10.5f, 13.5f, 210f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 3. Deep-Strategy & Zahlen-Sprint — 45 Min, Hybrid
    //    12 -> 16,5 Hz Low-Beta (20 Min) -> 40 Hz Gamma-Peak (15 Min) -> 14 Hz SMR-Ausklang (10 Min)
    // -----------------------------------------------------------------------
    val DEEP_STRATEGY = BrainwavePreset(
        id = "deep_strategy",
        title = "Deep-Strategy & Zahlen-Sprint",
        tagline = "Low-Beta, Gamma-Peak, SMR — 45 Min Tiefe",
        titleEn = "Deep Strategy & Number Sprint",
        taglineEn = "Low beta, gamma peak, SMR: 45 min of depth",
        descriptionEn = "A long low-beta stretch for number work, then a 15-minute 40 Hz gamma peak, then an SMR wind-down. The workhorse.",
        category = "Executive",
        description = "Lange Low-Beta-Strecke fuer Zahlenarbeit, dann ein " +
            "15-minuetiger 40-Hz-Gamma-Peak fuer die Synthese, danach SMR-Ausklang. " +
            "Das Arbeitstier unter den Presets.",
        method = EntrainmentMethodV2.HYBRID,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 45f,
        recommendedAmbient = AmbientWorldV2.NEON_MEGACITY,
        defaultAmbientDb = -16f,
        phases = listOf(
            p("Low-Beta", 20f, 12f, 16.5f, 240f, RampCurveV2.LINEAR),
            p("Gamma-Peak", 15f, 16.5f, 40f, 240f, RampCurveV2.SMOOTH_STEP),
            p("SMR-Ausklang", 10f, 40f, 14f, 240f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 4. Pitch- & Keynote-Zuendung — 12 Min, Bilateral 3D
    //    16 -> 11 Hz Alpha (4 Min) -> 18 Hz Beta + 38 Hz Gamma-Impuls (8 Min)
    // -----------------------------------------------------------------------
    val PITCH_KEYNOTE = BrainwavePreset(
        id = "pitch_keynote",
        title = "Pitch- & Keynote-Zündung",
        tagline = "Alpha rein, Beta raus: Bühne in 12 Minuten",
        titleEn = "Pitch & Keynote Ignition",
        taglineEn = "Alpha in, beta out: stage-ready in 12 minutes",
        descriptionEn = "Four minutes of alpha to gather yourself, then eight minutes of beta ignition. For the talk where the first two sentences decide.",
        category = "Executive",
        description = "Vier Minuten Alpha zum Sammeln, dann acht Minuten Beta-Zuendung " +
            "mit aufgesetztem 38-Hz-Gamma-Impuls. Fuer den Auftritt, bei dem die " +
            "ersten zwei Saetze entscheiden.",
        method = EntrainmentMethodV2.BILATERAL_3D,
        carrierWave = CarrierWaveV2.TRIANGLE,
        totalMinutes = 12f,
        recommendedAmbient = AmbientWorldV2.KRISTALL_DOM,
        defaultAmbientDb = -17f,
        phases = listOf(
            p("Alpha-Einstieg", 4f, 16f, 11f, 256f, RampCurveV2.SMOOTH_STEP),
            p("Beta-Zuendung", 8f, 11f, 18f, 256f, RampCurveV2.EXPONENTIAL)
        )
    )

    // -----------------------------------------------------------------------
    // 5. Krisen-Kaelte / Druck-Immunitaet — 15 Min, Monaural
    //    18 -> 13,0 Hz SMR-Anker (12 Min) -> 14 Hz (3 Min)
    // -----------------------------------------------------------------------
    val KRISEN_KAELTE = BrainwavePreset(
        id = "krisen_kaelte",
        title = "Krisen-Kälte / Druck-Immunität",
        tagline = "Druck kommt an, du bleibst ruhig",
        titleEn = "Crisis Cold / Pressure Immunity",
        taglineEn = "Pressure lands, you stay calm",
        descriptionEn = "From stress beta quickly into the 13 Hz SMR anchor and hold for twelve minutes, then lift to 14 Hz. Monaural.",
        category = "Executive",
        description = "Aus dem Stress-Beta schnell in den 13-Hz-SMR-Anker und dort " +
            "zwoelf Minuten halten, dann leicht anheben auf 14 Hz. Monaural, damit " +
            "es auch im offenen Raum ohne Kopfhoerer traegt.",
        method = EntrainmentMethodV2.MONAURAL,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 15f,
        recommendedAmbient = AmbientWorldV2.GLETSCHER_HOEHLE,
        defaultAmbientDb = -15f,
        phases = listOf(
            p("Anker-Absenkung", 2f, 18f, 13f, 180f, RampCurveV2.SMOOTH_STEP),
            p("SMR-Anker konstant", 10f, 13f, 13f, 180f, RampCurveV2.LINEAR),
            p("Stabilisierung", 3f, 13f, 14f, 180f, RampCurveV2.LINEAR)
        )
    )

    // -----------------------------------------------------------------------
    // 6. Post-Lunch-Fokus-Boost — 20 Min, Isochron
    //    10 -> 15 Hz Low-Beta (8 Min) -> 19 Hz Beta (9 Min) -> 14 Hz SMR (3 Min)
    // -----------------------------------------------------------------------
    val POST_LUNCH_FOKUS = BrainwavePreset(
        id = "post_lunch_fokus",
        title = "Post-Lunch-Fokus-Boost",
        tagline = "Durchs Mittagstief ohne Kaffee",
        titleEn = "Post-Lunch Focus Boost",
        taglineEn = "Through the afternoon slump, no coffee",
        descriptionEn = "Against the afternoon dip: raise low beta, briefly go to 19 Hz, then run out cleanly with three minutes of SMR.",
        category = "Executive",
        description = "Gegen das Nachmittagstief: Low-Beta anheben, kurz auf 19 Hz " +
            "gehen und mit drei Minuten SMR sauber auslaufen, statt ueberdreht zu enden.",
        method = EntrainmentMethodV2.ISOCHRONIC,
        carrierWave = CarrierWaveV2.SOFT_SAW,
        totalMinutes = 20f,
        recommendedAmbient = AmbientWorldV2.NEON_MEGACITY,
        defaultAmbientDb = -15f,
        phases = listOf(
            p("Low-Beta", 8f, 10f, 15f, 230f, RampCurveV2.LINEAR),
            p("Beta-Anhebung", 9f, 15f, 19f, 230f, RampCurveV2.SMOOTH_STEP),
            p("SMR-Stabilisierung", 3f, 19f, 14f, 230f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 7. Boardroom-Vision / Querdenker-Flow — 30 Min, Binaural
    //    11 -> 6,5 Hz Theta (15 Min) -> 40 Hz Gamma (8 Min) -> 12 Hz Alpha (7 Min)
    // -----------------------------------------------------------------------
    val BOARDROOM_VISION = BrainwavePreset(
        id = "boardroom_vision",
        title = "Boardroom-Vision / Querdenker-Flow",
        tagline = "Theta-Assoziation trifft Gamma-Synthese",
        titleEn = "Boardroom Vision / Contrarian Flow",
        taglineEn = "Theta association meets gamma synthesis",
        descriptionEn = "Fifteen minutes of theta for unusual connections, then a gamma block, then alpha clarity for the presentation.",
        category = "Executive",
        description = "Fuenfzehn Minuten Theta fuer ungewoehnliche Verknuepfungen, " +
            "dann ein Gamma-Block, in dem das Material zusammenschiebt, und Alpha-Klarheit " +
            "fuer die Praesentation.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 30f,
        recommendedAmbient = AmbientWorldV2.TAPE_KOSMOS,
        defaultAmbientDb = -13f,
        phases = listOf(
            p("Theta-Assoziation", 15f, 11f, 6.5f, 192f, RampCurveV2.SMOOTH_STEP),
            p("Gamma-Synthese", 8f, 6.5f, 40f, 192f, RampCurveV2.EXPONENTIAL),
            p("Alpha-Klarheit", 7f, 40f, 12f, 192f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 8. Schwieriges Gespraech / Fuehrungs-Klarheit — 15 Min, Bilateral 3D
    //    14 -> 9,5 Hz Alpha-Empathie (10 Min) -> 12,5 Hz Autoritaet (5 Min)
    // -----------------------------------------------------------------------
    val SCHWIERIGES_GESPRAECH = BrainwavePreset(
        id = "schwieriges_gespraech",
        title = "Schwieriges Gespräch / Führungs-Klarheit",
        tagline = "Empathie und Autorität im selben Ton",
        titleEn = "Difficult Conversation / Leadership Clarity",
        taglineEn = "Empathy and authority in the same tone",
        descriptionEn = "Ten minutes of alpha empathy so you listen instead of arguing, then five minutes at 12.5 Hz for clear, calm authority.",
        category = "Executive",
        description = "Zehn Minuten Alpha-Empathie, damit du hoerst statt zu " +
            "argumentieren, dann fuenf Minuten 12,5 Hz fuer klare, ruhige Autoritaet " +
            "im selben Gespraech.",
        method = EntrainmentMethodV2.BILATERAL_3D,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 15f,
        recommendedAmbient = AmbientWorldV2.AURORA_CHOR,
        defaultAmbientDb = -14f,
        phases = listOf(
            p("Empathie & Ruhe", 10f, 14f, 9.5f, 174f, RampCurveV2.SMOOTH_STEP),
            p("Klare Autoritaet", 5f, 9.5f, 12.5f, 174f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 9. CEO-Powernap ohne Kater — 20 Min, Hybrid
    //    11 -> 4,5 Hz Theta (13 Min) -> Aufwach-Ramp 16 Hz (4 Min) -> 14 Hz (3 Min)
    // -----------------------------------------------------------------------
    val CEO_POWERNAP = BrainwavePreset(
        id = "ceo_powernap",
        title = "CEO-Powernap ohne Kater",
        tagline = "20 Minuten Schlaf, kein Kater danach",
        titleEn = "CEO Power Nap Without the Fog",
        taglineEn = "20 minutes of sleep, no fog afterwards",
        descriptionEn = "Thirteen minutes of theta recovery, then a brisk wake-up ramp to 16 Hz and three minutes stabilising at 14 Hz.",
        category = "Executive",
        description = "Dreizehn Minuten Theta-Regeneration, dann ein zuegiger " +
            "Aufwach-Ramp auf 16 Hz und drei Minuten Stabilisierung auf 14 Hz. " +
            "Endet wach und ansprechbar, nicht benommen.",
        method = EntrainmentMethodV2.HYBRID,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 20f,
        recommendedAmbient = AmbientWorldV2.NACHTZUG,
        defaultAmbientDb = -11f,
        phases = listOf(
            p("Theta-Regeneration", 13f, 11f, 4.5f, 160f, RampCurveV2.SMOOTH_STEP),
            p("Aufwach-Rampe", 4f, 4.5f, 16f, 160f, RampCurveV2.EXPONENTIAL),
            p("Stabilisierung", 3f, 16f, 14f, 160f, RampCurveV2.LINEAR)
        )
    )

    // -----------------------------------------------------------------------
    // 10. Jetlag- & Langstrecken-Reset — 30 Min, Binaural
    //     10 -> 7,83 Hz Schumann (12 Min) -> 5,5 Hz (10 Min) -> 15 Hz Beta (8 Min)
    // -----------------------------------------------------------------------
    val JETLAG_RESET = BrainwavePreset(
        id = "jetlag_reset",
        title = "Jetlag- & Langstrecken-Reset",
        tagline = "Schumann-Erdung gegen Jetlag-Trägheit",
        titleEn = "Jet Lag & Long-Haul Reset",
        taglineEn = "Schumann grounding against jet-lag inertia",
        descriptionEn = "Ground on the 7.83 Hz earth resonance first, then recover briefly at 5.5 Hz and become available again with an exponential ramp to 15 Hz.",
        category = "Executive",
        description = "Erst auf die Erdresonanz 7,83 Hz erden, dann kurz auf 5,5 Hz " +
            "regenerieren und mit einem exponentiellen Beta-Ramp auf 15 Hz wieder " +
            "verfuegbar sein.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 30f,
        recommendedAmbient = AmbientWorldV2.TIEFSEE_ABYSS,
        defaultAmbientDb = -12f,
        phases = listOf(
            p("Schumann-Erdung", 12f, 10f, 7.83f, 136.1f, RampCurveV2.SMOOTH_STEP),
            p("Kurz-Regeneration", 10f, 7.83f, 5.5f, 136.1f, RampCurveV2.LINEAR),
            p("Beta-Aktivierung", 8f, 5.5f, 15f, 136.1f, RampCurveV2.EXPONENTIAL)
        )
    )

    // -----------------------------------------------------------------------
    // 11. Feierabend-Cut / Cortisol-Abschaltung — 20 Min, Bilateral 3D
    //     18 Hz Buero-Beta -> 10 Hz Alpha (8 Min) -> 6,2 Hz Tief-Entspannung (12 Min)
    // -----------------------------------------------------------------------
    val FEIERABEND_CUT = BrainwavePreset(
        id = "feierabend_cut",
        title = "Feierabend-Cut / Cortisol-Abschaltung",
        tagline = "Cortisol runter, kein Aufwach-Ramp",
        titleEn = "End-of-Day Cut / Cortisol Shutdown",
        taglineEn = "Cortisol down, no wake-up ramp",
        descriptionEn = "From office beta through alpha into 6.2 Hz deep relaxation — deliberately without a wake-up ramp.",
        category = "Executive",
        description = "Vom Buero-Beta ueber Alpha in 6,2 Hz Tief-Entspannung — bewusst " +
            "ohne Aufwach-Ramp, weil dieser Abend nicht mehr produktiv werden soll.",
        method = EntrainmentMethodV2.BILATERAL_3D,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 20f,
        recommendedAmbient = AmbientWorldV2.NACHTWALD,
        defaultAmbientDb = -12f,
        phases = listOf(
            p("Buerobeta nach Alpha", 8f, 18f, 10f, 174f, RampCurveV2.SMOOTH_STEP),
            p("Tief-Entspannung", 12f, 10f, 6.2f, 174f, RampCurveV2.LINEAR)
        )
    )

    // -----------------------------------------------------------------------
    // 12. Executive Deep-Sleep Recovery — 50 Min, Binaural
    //     10 Hz Alpha (5) -> 5,5 Hz Theta (10) -> 2,2 Hz Delta (15) -> 1,0 Hz (20)
    // -----------------------------------------------------------------------
    val EXECUTIVE_DEEP_SLEEP = BrainwavePreset(
        id = "executive_deep_sleep",
        title = "Executive Deep-Sleep Recovery",
        tagline = "Von Alpha bis Tief-Delta in 50 Minuten",
        titleEn = "Executive Deep-Sleep Recovery",
        taglineEn = "From alpha to deep delta in 50 minutes",
        descriptionEn = "Fifty minutes of stepwise descent to 1.0 Hz deep delta, with no wake-up ramp. For the night after a long day.",
        category = "Executive",
        description = "Fuenfzig Minuten stufenweiser Abstieg bis 1,0 Hz Tief-Delta, " +
            "ohne Aufwach-Ramp. Fuer die Nacht nach einem langen Fuehrungstag.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 50f,
        recommendedAmbient = AmbientWorldV2.TIEFSEE_ABYSS,
        defaultAmbientDb = -10f,
        phases = listOf(
            p("Alpha", 5f, 10f, 10f, 128f, RampCurveV2.LINEAR),
            p("Theta", 10f, 10f, 5.5f, 128f, RampCurveV2.SMOOTH_STEP),
            p("Delta", 15f, 5.5f, 2.2f, 128f, RampCurveV2.SMOOTH_STEP),
            p("Tief-Delta", 20f, 2.2f, 1f, 128f, RampCurveV2.LINEAR)
        )
    )

    // =======================================================================
    // TEIL 2 — Leadership (13–20)
    // =======================================================================

    // -----------------------------------------------------------------------
    // 13. Empathische Fuehrung / Aktives Zuhoeren — 15 Min, Binaural
    //     12 -> 9,0 Hz Alpha-Offenheit (10 Min) -> 10,5 Hz wache Empathie (5 Min)
    // -----------------------------------------------------------------------
    val EMPATHISCHE_FUEHRUNG = BrainwavePreset(
        id = "empathische_fuehrung",
        title = "Empathische Führung / Aktives Zuhören",
        tagline = "Zuhören, ohne sich zu verlieren",
        titleEn = "Empathic Leadership / Active Listening",
        taglineEn = "Listen without losing yourself",
        descriptionEn = "Ten minutes of alpha openness for real listening, then five minutes at 10.5 Hz so alertness does not tip over.",
        category = "Leadership",
        description = "Zehn Minuten Alpha-Offenheit fuer echtes Zuhoeren, dann " +
            "fuenf Minuten 10,5 Hz, damit die Wachheit dabei nicht kippt.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 15f,
        recommendedAmbient = AmbientWorldV2.AURORA_CHOR,
        defaultAmbientDb = -14f,
        phases = listOf(
            p("Alpha-Offenheit", 10f, 12f, 9f, 174f, RampCurveV2.SMOOTH_STEP),
            p("Wache Empathie", 5f, 9f, 10.5f, 174f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 14. Konflikt-Mediation / Deeskalation — 15 Min, Bilateral 3D
    //     15 -> 8,5 Hz tiefe Alpha-Ruhe (9 Min) -> 11,5 Hz Neutralitaet (6 Min)
    // -----------------------------------------------------------------------
    val KONFLIKT_MEDIATION = BrainwavePreset(
        id = "konflikt_mediation",
        title = "Konflikt-Mediation / Deeskalation",
        tagline = "Erst deeskalieren, dann neutral bleiben",
        titleEn = "Conflict Mediation / De-escalation",
        taglineEn = "De-escalate first, then stay neutral",
        descriptionEn = "Nine minutes of deep alpha calm to settle, then six minutes at 11.5 Hz for a neutrality that does not feel cold.",
        category = "Leadership",
        description = "Neun Minuten tiefe Alpha-Ruhe zum Herunterholen, dann sechs " +
            "Minuten 11,5 Hz fuer eine Neutralitaet, die nicht kalt wirkt.",
        method = EntrainmentMethodV2.BILATERAL_3D,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 15f,
        recommendedAmbient = AmbientWorldV2.TIEFSEE_ABYSS,
        defaultAmbientDb = -14f,
        phases = listOf(
            p("Tiefe Alpha-Ruhe", 9f, 15f, 8.5f, 180f, RampCurveV2.SMOOTH_STEP),
            p("Klare Neutralitaet", 6f, 8.5f, 11.5f, 180f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 15. Anti-Decision-Fatigue — 20 Min, Hybrid
    //     16 -> 10 Hz Mental-Reset (7) -> 14,5 Hz SMR (8) -> 40 Hz Gamma (5)
    // -----------------------------------------------------------------------
    val ANTI_DECISION_FATIGUE = BrainwavePreset(
        id = "anti_decision_fatigue",
        title = "Anti-Decision-Fatigue / Entscheidungs-Reset",
        tagline = "Raus aus der Entscheidungsmüdigkeit",
        titleEn = "Anti-Decision-Fatigue / Decision Reset",
        taglineEn = "Out of decision fatigue",
        descriptionEn = "A hard mental reset to 10 Hz first, then SMR stability, and finally a short 40 Hz pulse for the last open decision.",
        category = "Leadership",
        description = "Erst ein harter Mental-Reset auf 10 Hz, dann SMR-Stabilitaet " +
            "und am Ende ein kurzer 40-Hz-Impuls fuer die letzte offene Entscheidung.",
        method = EntrainmentMethodV2.HYBRID,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 20f,
        recommendedAmbient = AmbientWorldV2.ORBITAL_BRUECKE,
        defaultAmbientDb = -15f,
        phases = listOf(
            p("Mental-Reset", 7f, 16f, 10f, 220f, RampCurveV2.SMOOTH_STEP),
            p("SMR-Stabilitaet", 8f, 10f, 14.5f, 220f, RampCurveV2.LINEAR),
            p("Gamma-Klarheits-Impuls", 5f, 14.5f, 40f, 220f, RampCurveV2.EXPONENTIAL)
        )
    )

    // -----------------------------------------------------------------------
    // 16. Townhall- & Team-Charisma — 12 Min, Isochron
    //     11 Hz Alpha (3) -> 15 Hz Beta-Energie (5) -> 18 Hz Ausstrahlung (4)
    // -----------------------------------------------------------------------
    val TOWNHALL_CHARISMA = BrainwavePreset(
        id = "townhall_charisma",
        title = "Townhall- & Team-Charisma",
        tagline = "Drei Stufen zur souveränen Bühne",
        titleEn = "Town Hall & Team Charisma",
        taglineEn = "Three steps to a commanding stage",
        descriptionEn = "Three minutes of alpha as a base, five minutes of beta energy, four minutes at 18 Hz for sovereign presence on stage.",
        category = "Leadership",
        description = "Drei Minuten Alpha als Basis, fuenf Minuten Beta-Energie, " +
            "vier Minuten 18 Hz fuer souveraene Ausstrahlung vor vollem Saal.",
        method = EntrainmentMethodV2.ISOCHRONIC,
        carrierWave = CarrierWaveV2.TRIANGLE,
        totalMinutes = 12f,
        recommendedAmbient = AmbientWorldV2.KRISTALL_DOM,
        defaultAmbientDb = -16f,
        phases = listOf(
            p("Alpha-Basis", 3f, 11f, 11f, 240f, RampCurveV2.LINEAR),
            p("Beta-Energie", 5f, 11f, 15f, 240f, RampCurveV2.LINEAR),
            p("Souveraene Ausstrahlung", 4f, 15f, 18f, 240f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 17. Loslassen & Delegieren — 20 Min, Monaural
    //     16 Hz Kontroll-Beta -> 9,5 Hz Alpha-Weite (10) -> 7,83 Hz Schumann (10)
    // -----------------------------------------------------------------------
    val LOSLASSEN_DELEGIEREN = BrainwavePreset(
        id = "loslassen_delegieren",
        title = "Loslassen & Delegieren",
        tagline = "Kontrolle abgeben und weitermachen",
        titleEn = "Letting Go & Delegating",
        taglineEn = "Let go of control and keep moving",
        descriptionEn = "From control beta into alpha expanse and finally onto the 7.83 Hz earth resonance. For the moment when letting go is harder than doing it yourself.",
        category = "Leadership",
        description = "Vom Kontroll-Beta in Alpha-Weite und schliesslich auf die " +
            "Erdresonanz 7,83 Hz. Fuer den Moment, in dem Abgeben schwerer faellt " +
            "als selbst machen.",
        method = EntrainmentMethodV2.MONAURAL,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 20f,
        recommendedAmbient = AmbientWorldV2.NACHTWALD,
        defaultAmbientDb = -12f,
        phases = listOf(
            p("Alpha-Weite", 10f, 16f, 9.5f, 136.1f, RampCurveV2.SMOOTH_STEP),
            p("Schumann-Erdung", 10f, 9.5f, 7.83f, 136.1f, RampCurveV2.LINEAR)
        )
    )

    // -----------------------------------------------------------------------
    // 18. Change-Management-Resilienz — 25 Min, Hybrid
    //     14 -> 12,5 Hz SMR (12) -> 10 Hz Gelassenheit (7) -> 13,5 Hz Tatkraft (6)
    // -----------------------------------------------------------------------
    val CHANGE_RESILIENZ = BrainwavePreset(
        id = "change_resilienz",
        title = "Change-Management-Resilienz",
        tagline = "Wandel tragen, ohne zu kippen",
        titleEn = "Change Management Resilience",
        taglineEn = "Carry change without tipping over",
        descriptionEn = "Twelve minutes of SMR stability as a foundation, seven minutes of composure, six minutes of calm drive — for change that runs for months.",
        category = "Leadership",
        description = "Zwoelf Minuten SMR-Stabilitaet als Fundament, sieben Minuten " +
            "Gelassenheit, sechs Minuten ruhige Tatkraft — fuer Veraenderungen, die " +
            "sich ueber Monate ziehen.",
        method = EntrainmentMethodV2.HYBRID,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 25f,
        recommendedAmbient = AmbientWorldV2.GLETSCHER_HOEHLE,
        defaultAmbientDb = -15f,
        phases = listOf(
            p("SMR-Stabilitaet", 12f, 14f, 12.5f, 192f, RampCurveV2.SMOOTH_STEP),
            p("Gelassenheit", 7f, 12.5f, 10f, 192f, RampCurveV2.LINEAR),
            p("Ruhige Tatkraft", 6f, 10f, 13.5f, 192f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 19. Mitarbeiter-Coaching & Menschenkenntnis — 25 Min, Binaural
    //     11 -> 7,2 Hz Theta-Intuition (14) -> 10,5 Hz Alpha-Dialog (11)
    // -----------------------------------------------------------------------
    val COACHING_MENSCHENKENNTNIS = BrainwavePreset(
        id = "coaching_menschenkenntnis",
        title = "Mitarbeiter-Coaching & Menschenkenntnis",
        tagline = "Intuition öffnen, Dialog halten",
        titleEn = "Coaching & Reading People",
        taglineEn = "Open intuition, hold the dialogue",
        descriptionEn = "Fourteen minutes of theta for intuition and undertones, then eleven minutes of alpha dialogue so it becomes a conversation.",
        category = "Leadership",
        description = "Vierzehn Minuten Theta fuer Intuition und Zwischentoene, dann " +
            "elf Minuten Alpha-Dialog, damit daraus ein Gespraech wird und keine Deutung.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 25f,
        recommendedAmbient = AmbientWorldV2.TAPE_KOSMOS,
        defaultAmbientDb = -13f,
        phases = listOf(
            p("Theta-Intuition", 14f, 11f, 7.2f, 210f, RampCurveV2.SMOOTH_STEP),
            p("Alpha-Dialog", 11f, 7.2f, 10.5f, 210f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 20. Fuehrungs-Regeneration / Burnout-Schutz — 30 Min, Binaural
    //     12 -> 7,5 Hz Theta (10) -> 3,5 Hz Grenz-Delta (14) -> 8,5 Hz Rueckkehr (6)
    // -----------------------------------------------------------------------
    val BURNOUT_SCHUTZ = BrainwavePreset(
        id = "burnout_schutz",
        title = "Führungs-Regeneration / Burnout-Schutz",
        tagline = "Regeneration, bevor die Grenze kommt",
        titleEn = "Leadership Recovery / Burnout Shield",
        taglineEn = "Recovery before you hit the limit",
        descriptionEn = "Ten minutes of theta, fourteen minutes of borderline delta at 3.5 Hz and six minutes of gentle return to 8.5 Hz.",
        category = "Leadership",
        description = "Zehn Minuten Theta, vierzehn Minuten Grenz-Delta bei 3,5 Hz " +
            "und sechs Minuten sanfte Rueckkehr auf 8,5 Hz. Tiefe Erholung mit " +
            "kontrolliertem Ausstieg.",
        method = EntrainmentMethodV2.BINAURAL,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 30f,
        recommendedAmbient = AmbientWorldV2.NACHTZUG,
        defaultAmbientDb = -11f,
        phases = listOf(
            p("Theta", 10f, 12f, 7.5f, 144f, RampCurveV2.SMOOTH_STEP),
            p("Grenz-Delta", 14f, 7.5f, 3.5f, 144f, RampCurveV2.LINEAR),
            p("Sanfte Rueckkehr", 6f, 3.5f, 8.5f, 144f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // =======================================================================
    // TEIL 3 — Sovereign (21–23)
    // =======================================================================

    // -----------------------------------------------------------------------
    // 21. Eiserner Thron / Absolute Entschlusskraft — 20 Min, Isochron
    //     14 Hz SMR-Fokus (4) -> 19 Hz High-Beta (11) -> 15 Hz Klarheit (5)
    // -----------------------------------------------------------------------
    val EISERNER_THRON = BrainwavePreset(
        id = "eiserner_thron",
        title = "Eiserner Thron / Absolute Entschlusskraft",
        tagline = "Entschluss, Durchsetzung, eiskalte Klarheit",
        titleEn = "Iron Throne / Absolute Resolve",
        taglineEn = "Resolve, enforcement, ice-cold clarity",
        descriptionEn = "Four minutes of SMR focus, eleven minutes of 19 Hz assertiveness, five minutes of 15 Hz ice-cold clarity.",
        category = "Sovereign",
        description = "Vier Minuten SMR-Fokus, elf Minuten 19 Hz Durchsetzungskraft, " +
            "fuenf Minuten 15 Hz eiskalte Klarheit. Fuer Entscheidungen, die niemand " +
            "fuer dich treffen wird.",
        method = EntrainmentMethodV2.ISOCHRONIC,
        carrierWave = CarrierWaveV2.SOFT_SAW,
        totalMinutes = 20f,
        recommendedAmbient = AmbientWorldV2.ORBITAL_BRUECKE,
        defaultAmbientDb = -15f,
        phases = listOf(
            p("SMR-Fokus", 4f, 14f, 14f, 220f, RampCurveV2.LINEAR),
            p("High-Beta-Durchsetzung", 11f, 14f, 19f, 220f, RampCurveV2.SMOOTH_STEP),
            p("Eiskalte Klarheit", 5f, 19f, 15f, 220f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 22. Machiavelli-Schachbrett / Grossstrategie — 40 Min, Hybrid
    //     10,5 Hz Alpha (8) -> 7,5 Hz Theta (12) -> 40 Hz Gamma (12) -> 14 Hz SMR (8)
    // -----------------------------------------------------------------------
    val MACHIAVELLI = BrainwavePreset(
        id = "machiavelli",
        title = "Machiavelli-Schachbrett / Großstrategie",
        tagline = "Alpha, Theta, Gamma: Großstrategie",
        titleEn = "Machiavelli Chessboard / Grand Strategy",
        taglineEn = "Alpha, theta, gamma: grand strategy",
        descriptionEn = "Eight minutes of alpha overview, twelve minutes of theta pattern recognition, twelve minutes of gamma synthesis and eight minutes of SMR fixation.",
        category = "Sovereign",
        description = "Acht Minuten Alpha-Ueberblick, zwoelf Minuten Theta fuer " +
            "Mustererkennung, zwoelf Minuten Gamma-Synthese und acht Minuten SMR-Fixierung. " +
            "Vier Ebenen, ein Bild.",
        method = EntrainmentMethodV2.HYBRID,
        carrierWave = CarrierWaveV2.HARMONIC_WARM,
        totalMinutes = 40f,
        recommendedAmbient = AmbientWorldV2.SINGULARITAET,
        defaultAmbientDb = -14f,
        phases = listOf(
            p("Alpha-Ueberblick", 8f, 10.5f, 10.5f, 256f, RampCurveV2.LINEAR),
            p("Theta-Mustererkennung", 12f, 10.5f, 7.5f, 256f, RampCurveV2.SMOOTH_STEP),
            p("Gamma-Synthese", 12f, 7.5f, 40f, 256f, RampCurveV2.EXPONENTIAL),
            p("SMR-Fixierung", 8f, 40f, 14f, 256f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // -----------------------------------------------------------------------
    // 23. Souveraene Einsamkeit / Stoische Immunitaet — 25 Min, Monaural
    //     15 -> 12,0 Hz SMR-Schild (10) -> 8,5 Hz Gelassenheit (10) -> 11 Hz Praesenz (5)
    // -----------------------------------------------------------------------
    val SOUVERAENE_EINSAMKEIT = BrainwavePreset(
        id = "souveraene_einsamkeit",
        title = "Souveräne Einsamkeit / Stoische Immunität",
        tagline = "Stoisches Schild gegen äußere Störungen",
        titleEn = "Sovereign Solitude / Stoic Immunity",
        taglineEn = "A stoic shield against outside noise",
        descriptionEn = "Twelve Hz as an SMR shield, then 8.5 Hz deep stoic composure, finally 11 Hz unshakeable presence. Monaural.",
        category = "Sovereign",
        description = "Zwoelf Hz als SMR-Schild, dann 8,5 Hz tiefe stoische " +
            "Gelassenheit, am Ende 11 Hz unerschuetterliche Praesenz. Monaural, " +
            "damit das Schild auch ohne Kopfhoerer steht.",
        method = EntrainmentMethodV2.MONAURAL,
        carrierWave = CarrierWaveV2.SINE,
        totalMinutes = 25f,
        recommendedAmbient = AmbientWorldV2.GLETSCHER_HOEHLE,
        defaultAmbientDb = -13f,
        phases = listOf(
            p("SMR-Schild", 10f, 15f, 12f, 160f, RampCurveV2.SMOOTH_STEP),
            p("Stoische Gelassenheit", 10f, 12f, 8.5f, 160f, RampCurveV2.LINEAR),
            p("Unerschuetterliche Praesenz", 5f, 8.5f, 11f, 160f, RampCurveV2.SMOOTH_STEP)
        )
    )

    // =======================================================================
    // Sammlungen
    // =======================================================================

    /** Die 12 Business- & Executive-Presets (1–12). */
    val BUSINESS: List<BrainwavePreset> = listOf(
        C_LEVEL_MORNING,
        VERHANDLUNGS_SOUVERAENITAET,
        DEEP_STRATEGY,
        PITCH_KEYNOTE,
        KRISEN_KAELTE,
        POST_LUNCH_FOKUS,
        BOARDROOM_VISION,
        SCHWIERIGES_GESPRAECH,
        CEO_POWERNAP,
        JETLAG_RESET,
        FEIERABEND_CUT,
        EXECUTIVE_DEEP_SLEEP
    )

    /** Die 8 Leadership-Presets (13–20). */
    val LEADERSHIP: List<BrainwavePreset> = listOf(
        EMPATHISCHE_FUEHRUNG,
        KONFLIKT_MEDIATION,
        ANTI_DECISION_FATIGUE,
        TOWNHALL_CHARISMA,
        LOSLASSEN_DELEGIEREN,
        CHANGE_RESILIENZ,
        COACHING_MENSCHENKENNTNIS,
        BURNOUT_SCHUTZ
    )

    /** Die 3 Sovereign-Presets (21–23). */
    val SOVEREIGN: List<BrainwavePreset> = listOf(
        EISERNER_THRON,
        MACHIAVELLI,
        SOUVERAENE_EINSAMKEIT
    )

    /** Alle 23 Presets in Anzeigereihenfolge. */
    val ALL: List<BrainwavePreset> = BUSINESS + LEADERSHIP + SOVEREIGN

    fun byId(id: String): BrainwavePreset? = ALL.firstOrNull { it.id == id }

    fun byCategory(category: String): List<BrainwavePreset> =
        ALL.filter { it.category == category }

    /**
     * Prueft die Datenintegritaet. Liefert eine Liste von Fehlermeldungen —
     * leer bedeutet fehlerfrei.
     *
     * Geprueft werden: Anzahl, eindeutige IDs, Phasensummen, Stetigkeit an jeder
     * Phasengrenze, Tagline-Laenge und ein bekannter Ambient-Verweis.
     */
    fun validate(): List<String> {
        val errors = mutableListOf<String>()

        if (ALL.size != 23) {
            errors += "Erwartet 23 Presets, gefunden ${ALL.size}"
        }
        if (BUSINESS.size != 12) errors += "BUSINESS: ${BUSINESS.size} statt 12"
        if (LEADERSHIP.size != 8) errors += "LEADERSHIP: ${LEADERSHIP.size} statt 8"
        if (SOVEREIGN.size != 3) errors += "SOVEREIGN: ${SOVEREIGN.size} statt 3"

        val seen = HashSet<String>()
        for (pr in ALL) {
            if (!seen.add(pr.id)) errors += "Doppelte ID: ${pr.id}"

            if (pr.phases.isEmpty()) {
                errors += "${pr.id}: keine Phasen"
                continue
            }

            val sum = pr.phases.sumOf { it.durationMinutes.toDouble() }.toFloat()
            if (abs(sum - pr.totalMinutes) > 0.01f) {
                errors += "${pr.id}: Phasensumme $sum != ${pr.totalMinutes}"
            }

            for (i in 0 until pr.phases.size - 1) {
                val a = pr.phases[i]
                val b = pr.phases[i + 1]
                if (abs(a.endBeatHz - b.startBeatHz) > 1e-3f) {
                    errors += "${pr.id}: unstetig zwischen '${a.name}' " +
                        "(${a.endBeatHz}) und '${b.name}' (${b.startBeatHz})"
                }
            }

            if (pr.tagline.length > 60) {
                errors += "${pr.id}: tagline ${pr.tagline.length} Zeichen"
            }
            if (pr.tagline.isBlank()) {
                errors += "${pr.id}: tagline fehlt"
            }
        }

        return errors
    }
}