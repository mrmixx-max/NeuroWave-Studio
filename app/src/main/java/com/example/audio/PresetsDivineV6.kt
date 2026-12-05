package com.example.audio

import com.example.model.Lang

data class DivineStageV6(
    val labelDe: String,
    val labelEn: String,
    val durationMinutes: Int,
    val startBeatHz: Float,
    val endBeatHz: Float,
    val carrierHz: Float,
    val dutyCycle: Float = 0.50f,
    val gammaOverlay: Boolean = false
) {
    fun label(lang: Lang): String = if (lang.isEnglish) labelEn else labelDe
}

data class DivinePhaseEvaluationV6(
    val phaseIndex: Int,
    val beatHz: Float,
    val carrierHz: Float,
    val progress: Float
)

data class DivinePresetV6(
    val id: String,
    val pillar: Int,
    val titleDe: String,
    val titleEn: String,
    val taglineDe: String,
    val taglineEn: String,
    val descriptionDe: String,
    val descriptionEn: String,
    val method: EntrainmentMethodV2,
    val carrierWave: CarrierWaveV2,
    val sphere: DivineSphereV6,
    val ambientDb: Float,
    val stages: List<DivineStageV6>
) {
    val totalMinutes: Int get() = stages.sumOf { it.durationMinutes }
    val totalSeconds: Float get() = totalMinutes * 60f

    fun title(lang: Lang): String = if (lang.isEnglish) titleEn else titleDe
    fun tagline(lang: Lang): String = if (lang.isEnglish) taglineEn else taglineDe
    fun description(lang: Lang): String = if (lang.isEnglish) descriptionEn else descriptionDe

    fun evaluatePhase(elapsedSec: Float): DivinePhaseEvaluationV6 {
        val clamped = elapsedSec.coerceAtLeast(0f)
        var cursor = 0f
        for (idx in stages.indices) {
            val st = stages[idx]
            val dur = st.durationMinutes.coerceAtLeast(1) * 60f
            if (clamped < cursor + dur || idx == stages.lastIndex) {
                val local = (clamped - cursor).coerceIn(0f, dur)
                val t = (local / dur).coerceIn(0f, 1f)
                val smooth = t * t * (3f - 2f * t)
                val beat = st.startBeatHz + (st.endBeatHz - st.startBeatHz) * smooth
                return DivinePhaseEvaluationV6(
                    phaseIndex = idx,
                    beatHz = beat,
                    carrierHz = st.carrierHz,
                    progress = t
                )
            }
            cursor += dur
        }
        val last = stages.last()
        return DivinePhaseEvaluationV6(
            phaseIndex = stages.lastIndex,
            beatHz = last.endBeatHz,
            carrierHz = last.carrierHz,
            progress = 1f
        )
    }
}

/**
 * Vol. 6 — Die 36 Göttlichen Mehrphasen-Presets (6 Säulen à 6 Programme).
 * Generiert aus `tools/gen_v6.py` — 100 % Parität mit Rust `presets_divine_v6.rs`.
 */
object PresetsDivineV6 {
    const val CATEGORY_DE = "Göttlich"
    const val CATEGORY_EN = "Divine"
    const val ACCENT_HEX = 0xFFF5C97BL
    const val TOTAL_STAGES = 119

    val ALL: List<DivinePresetV6> = listOf(
        DivinePresetV6(
            id = "goettliche_grossstrategie",
            pillar = 1,
            titleDe = "Göttliche Großstrategie / 10-Züge-Weitblick",
            titleEn = "Divine Grand Strategy / Ten-Move Foresight",
            taglineDe = "Theta-Weitblick in 40-Hz-Gamma-Synthese und SMR-Klarheit",
            taglineEn = "Theta foresight into 40 Hz gamma synthesis and SMR clarity",
            descriptionDe = "Entkoppelt den Geist vom taktischen Rauschen, öffnet im Alpha-Theta-Korridor den zehn Züge tiefen Horizont, verdichtet komplexe Kausalketten bei 40 Hz Gamma und verankert den Masterplan in ruhiger SMR-Souveränität.",
            descriptionEn = "Detaches the mind from tactical noise, opens a ten-move horizon in the alpha-theta corridor, crystallizes causal chains at 40 Hz gamma, and anchors the grand design in calm SMR sovereignty.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.ASTRAL_SCHACHBRETT_432,
            ambientDb = -14.0f,
            stages = listOf(
                DivineStageV6("Horizont-Öffnung", "Horizon Opening", 10, 11.0f, 7.5f, 256.0f, 0.5f, false),
                DivineStageV6("40-Hz-Strategie-Synthese", "40 Hz Strategic Synthesis", 20, 40.0f, 40.0f, 256.0f, 0.5f, false),
                DivineStageV6("SMR-Verankerung", "SMR Anchoring", 15, 14.5f, 14.5f, 256.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "allwissende_mustersynthese",
            pillar = 1,
            titleDe = "Allwissende Muster-Synthese / Omniscience",
            titleEn = "Omniscient Pattern Synthesis / Omniscience",
            taglineDe = "Tiefe Theta-Aufnahme trifft 42-Hz-Hoch-Gamma-Integration",
            taglineEn = "Deep theta reception meets 42 Hz high-gamma integration",
            descriptionDe = "Führt das Bewusstsein sanft auf 6,5 Hz herab, um entfernte Wissensinseln frei zu verbinden, zündet dann einen kristallklaren 42-Hz-Gamma-Fokus über dem 741-Hz-Halo und schließt in geordneter Alpha-Übersicht.",
            descriptionEn = "Guides awareness softly down to 6.5 Hz to bridge distant domains of knowledge, ignites a crystal-clear 42 Hz gamma peak above the 741 Hz halo, and settles into ordered alpha overview.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.OMNISCIENCE_HALO_741,
            ambientDb = -15.0f,
            stages = listOf(
                DivineStageV6("Theta-Muster-Feld", "Theta Pattern Field", 12, 10.0f, 6.5f, 240.0f, 0.5f, false),
                DivineStageV6("42-Hz-Omniscience-Peak", "42 Hz Omniscience Peak", 18, 42.0f, 42.0f, 240.0f, 0.5f, false),
                DivineStageV6("Alpha-Kristallisation", "Alpha Crystallization", 10, 12.0f, 12.0f, 240.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "hyper_logik_durchdringen",
            pillar = 1,
            titleDe = "Hyper-Logik & Absolutes Durchdringen",
            titleEn = "Hyper-Logic & Absolute Penetration",
            taglineDe = "Isochrone Beta-Präzision mit 40-Hz-Durchbruchs-Kern",
            taglineEn = "Isochronic beta precision with a 40 Hz breakthrough core",
            descriptionDe = "Schärft analytische Trennschärfe ohne Hektik: ein sauberer isochroner Anstieg auf 16,5 Hz trägt tiefes strukturelles Denken, ein 40-Hz-Gamma-Gipfel durchschlägt den Knoten, 14 Hz sichern kühle Präzision.",
            descriptionEn = "Sharpens analytical clarity without agitation: a clean isochronic ascent to 16.5 Hz powers structural reasoning, a 40 Hz gamma crest slices through complexity, and 14 Hz locks in cool precision.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierWave = CarrierWaveV2.TRIANGLE,
            sphere = DivineSphereV6.DIAMANT_LOGOS_741,
            ambientDb = -15.0f,
            stages = listOf(
                DivineStageV6("Analytischer Aufstieg", "Analytical Ascent", 22, 12.0f, 16.5f, 240.0f, 0.48f, false),
                DivineStageV6("40-Hz-Logos-Schnitt", "40 Hz Logos Cut", 8, 40.0f, 40.0f, 240.0f, 0.46f, false),
                DivineStageV6("Diamant-Stabilisierung", "Diamond Stabilization", 5, 14.0f, 14.0f, 240.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "eidetisches_imperiums_gedaechtnis",
            pillar = 1,
            titleDe = "Eidetisches Imperiums-Gedächtnis / Total Recall",
            titleEn = "Eidetic Empire Memory / Total Recall",
            taglineDe = "Schumann-Aufnahme, 40-Hz-Konsolidierung, SMR-Abruf",
            taglineEn = "Schumann encoding, 40 Hz consolidation, SMR recall",
            descriptionDe = "Verbindet die aufnahmebereite 7,83-Hz-Schumann-Brücke mit einer 15-minütigen 40-Hz-Gamma-Konsolidierung für hochauflösende Gedächtnisspuren und stabilisiert den klaren Abruf bei 13,5 Hz.",
            descriptionEn = "Pairs the receptive 7.83 Hz Schumann bridge with a 15-minute 40 Hz gamma consolidation phase for high-resolution memory traces, then stabilizes crisp recall at 13.5 Hz.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.AKASHA_ARCHIV_528,
            ambientDb = -15.0f,
            stages = listOf(
                DivineStageV6("Schumann-Aufnahme", "Schumann Encoding", 12, 10.0f, 7.83f, 256.0f, 0.5f, false),
                DivineStageV6("40-Hz-Konsolidierung", "40 Hz Consolidation", 15, 40.0f, 40.0f, 256.0f, 0.5f, false),
                DivineStageV6("SMR-Abruf-Anker", "SMR Recall Anchor", 8, 13.5f, 13.5f, 256.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "paradox_aufloesung",
            pillar = 1,
            titleDe = "Paradox-Auflösung / Jenseits der Dualität",
            titleEn = "Paradox Resolution / Beyond Duality",
            taglineDe = "Tiefes 6-Hz-Theta trifft 38-Hz-Synthese auf 417 Hz",
            taglineEn = "Deep 6 Hz theta meets 38 Hz synthesis on 417 Hz",
            descriptionDe = "Löst festgefahrene Entweder-Oder-Konflikte auf: 15 Minuten gleiten in weites 6-Hz-Theta jenseits starrer Denkmuster, 38 Hz binden Gegensätze zur höheren Synthese, 10 Hz Alpha tragen die Lösung heim.",
            descriptionEn = "Dissolves rigid either-or deadlocks: 15 minutes glide into spacious 6 Hz theta beyond fixed habits, 38 Hz binds opposites into a higher synthesis, and 10 Hz alpha brings the insight home.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.PARADOX_AETHER_417,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Dualitäts-Lösung", "Dissolving Duality", 15, 11.0f, 6.0f, 208.5f, 0.5f, false),
                DivineStageV6("38-Hz-Synthese-Funke", "38 Hz Synthesis Spark", 8, 38.0f, 38.0f, 208.5f, 0.5f, false),
                DivineStageV6("Alpha-Integration", "Alpha Integration", 7, 10.0f, 10.0f, 208.5f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "prophetische_voraussicht",
            pillar = 1,
            titleDe = "Prophetische Voraussicht / Zeitlinien-Radar",
            titleEn = "Prophetic Foresight / Timeline Radar",
            taglineDe = "Tiefes 5,8-Hz-Orakel-Theta mit klarem Alpha-Aufstieg",
            taglineEn = "Deep 5.8 Hz oracle theta with a clear alpha ascent",
            descriptionDe = "Schult das subtile Gespür für kommende Wendepunkte und schwache Signale: zwanzig ruhige Minuten bis 5,8 Hz Theta öffnen das innere Radar, 8,5 Hz und 12 Hz übersetzen Ahnungen in glasklare Urteilskraft.",
            descriptionEn = "Attunes subtle perception to emerging turning points and weak signals: twenty serene minutes down to 5.8 Hz theta open the inner radar, while 8.5 Hz and 12 Hz translate intuition into clear judgment.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.ORAKEL_STERN_852,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Zeitlinien-Abstieg", "Timeline Descent", 20, 10.0f, 5.8f, 213.0f, 0.5f, false),
                DivineStageV6("Alpha-Übersetzung", "Alpha Translation", 10, 8.5f, 8.5f, 213.0f, 0.5f, false),
                DivineStageV6("Klare Rückkehr", "Clear Return", 5, 12.0f, 12.0f, 213.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "absoluter_wille",
            pillar = 2,
            titleDe = "Absoluter Wille / Unbeugsame Entschlusskraft",
            titleEn = "Absolute Will / Unyielding Resolve",
            taglineDe = "Isochrone 19,5-Hz-Entschlusskraft über dem 174-Hz-Thron",
            taglineEn = "Isochronic 19.5 Hz resolve atop the 174 Hz Iron Throne",
            descriptionDe = "Zentriert zerstreute Energie in einen einzigen, unbeugsamen Vektor: nach kurzem 14-Hz-Sammeln treibt ein kraftvoller 19,5-Hz-Beta-Puls auf 220 Hz SoftSaw volle Tatkraft an und schließt bei 15 Hz ruhig ab.",
            descriptionEn = "Focuses scattered energy into one unyielding vector: after brief 14 Hz alignment, a decisive 19.5 Hz beta pulse on 220 Hz SoftSaw ignites pure execution and seals cleanly at 15 Hz.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierWave = CarrierWaveV2.SOFT_SAW,
            sphere = DivineSphereV6.EISERNER_THRON_174,
            ambientDb = -15.0f,
            stages = listOf(
                DivineStageV6("Sammlung der Kraft", "Gathering Force", 5, 14.0f, 14.0f, 220.0f, 0.48f, false),
                DivineStageV6("Unbeugsamer Beta-Vektor", "Unyielding Beta Vector", 14, 19.5f, 19.5f, 220.0f, 0.46f, false),
                DivineStageV6("Souveräne Haltung", "Sovereign Poise", 6, 15.0f, 15.0f, 220.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "unzerstoerbare_resilienz",
            pillar = 2,
            titleDe = "Unzerstörbare Resilienz / Diamant-Geist",
            titleEn = "Indestructible Resilience / Diamond Mind",
            taglineDe = "Monaurale Krisenfestigkeit: 12,5 Hz → 7,83 Hz → 13,5 Hz",
            taglineEn = "Monaural crisis fortitude: 12.5 Hz to 7.83 Hz to 13.5 Hz",
            descriptionDe = "Schmiedet unerschütterliche Nervenstärke unter höchstem Druck: monaurale Entspannung führt aus 16 Hz in 12,5 Hz Kontrolle, erdet das Nervensystem tief bei 7,83 Hz und richtet den Diamant-Geist bei 13,5 Hz neu auf.",
            descriptionEn = "Forges unshakable poise under maximum pressure: monaural regulation glides from 16 Hz to 12.5 Hz composure, grounds the nervous system at 7.83 Hz, and restores diamond readiness at 13.5 Hz.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.DIAMANT_BASTION_174,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Druck-Neutralisation", "Pressure Neutralization", 16, 16.0f, 12.5f, 180.0f, 0.5f, false),
                DivineStageV6("Schumann-Bastion", "Schumann Bastion", 8, 7.83f, 7.83f, 180.0f, 0.5f, false),
                DivineStageV6("Diamant-Aufrichtung", "Diamond Restoration", 6, 13.5f, 13.5f, 180.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "emotionaler_nullpunkt",
            pillar = 2,
            titleDe = "Emotionaler Nullpunkt / Stoische Unantastbarkeit",
            titleEn = "Emotional Zero Point / Stoic Invulnerability",
            taglineDe = "Monaurale 8,5-Hz-Ruhe im 963-Hz-Sternen-Schleier",
            taglineEn = "Monaural 8.5 Hz stillness beneath the 963 Hz star veil",
            descriptionDe = "Löst reaktive Hitze in Sekunden auf und verankert stoische Gelassenheit: über 10 Hz gleitet der Geist in den kristallinen 8,5-Hz-Nullpunkt, aus dem jede Antwort mit kühler Würde bei 12 Hz entsteht.",
            descriptionEn = "Dissolves reactive heat and anchors stoic composure: descending through 10 Hz into the crystalline 8.5 Hz zero point, every response emerges with cool dignity at 12 Hz.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.NULLPUNKT_STILLE_963,
            ambientDb = -14.0f,
            stages = listOf(
                DivineStageV6("Reiz-Entkopplung", "Stimulus Detachment", 8, 15.0f, 10.0f, 174.0f, 0.5f, false),
                DivineStageV6("Stoischer Nullpunkt", "Stoic Zero Point", 12, 8.5f, 8.5f, 174.0f, 0.5f, false),
                DivineStageV6("Würdevolle Klarheit", "Dignified Clarity", 5, 12.0f, 12.0f, 174.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "furcht_vernichtung",
            pillar = 2,
            titleDe = "Furcht-Vernichtung / Furchtlose Majestät",
            titleEn = "Fear Annihilation / Fearless Majesty",
            taglineDe = "Bilaterale 3D-Lösung (9 Hz) in 16-Hz-Mut und Souveränität",
            taglineEn = "Bilateral 3D release (9 Hz) into 16 Hz courage and poise",
            descriptionDe = "Nutzt bilaterale 3D-Hemisphären-Balance auf warmem 198-Hz-Träger: löst Blockaden bei 9 Hz Alpha, wandelt Spannung im 16-Hz-Beta-Feuer in furchtlose Entschlossenheit und versiegelt ruhige Stärke bei 14 Hz.",
            descriptionEn = "Uses bilateral 3D hemispheric balance on a warm 198 Hz carrier: releases hesitation at 9 Hz alpha, transforms tension into fearless resolve at 16 Hz beta, and seals steady strength at 14 Hz.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.MAJESTAET_FEUER_396,
            ambientDb = -14.0f,
            stages = listOf(
                DivineStageV6("Blockaden-Schmelze", "Dissolving Hesitation", 8, 14.0f, 9.0f, 198.0f, 0.5f, false),
                DivineStageV6("Majestätischer Mut", "Majestic Courage", 8, 16.0f, 16.0f, 198.0f, 0.5f, false),
                DivineStageV6("Ruhige Herrschaft", "Calm Mastery", 4, 14.0f, 14.0f, 198.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "einsamkeit_der_krone",
            pillar = 2,
            titleDe = "Einsamkeit der Krone / Autarke Vollkommenheit",
            titleEn = "Solitude of the Crown / Sovereign Self-Sufficiency",
            taglineDe = "Tiefer 136,1-Hz-Om-Urklang für innere Unabhängigkeit",
            taglineEn = "Deep 136.1 Hz Om resonance for unshakable self-sufficiency",
            descriptionDe = "Für Entscheider an der Spitze, die Verantwortung allein tragen: sanfte binaurale Vertiefung auf 8,2 Hz und 6,5 Hz Theta löst äußeren Bestätigungsdruck und weckt stille, vollkommen autarke Stärke bei 11 Hz.",
            descriptionEn = "Crafted for leaders who carry ultimate responsibility: gentle binaural descent through 8.2 Hz to 6.5 Hz theta dissolves external validation pressure and awakens quiet, self-sufficient strength at 11 Hz.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.KRONE_DER_EINSAMKEIT_136,
            ambientDb = -12.0f,
            stages = listOf(
                DivineStageV6("Rückkehr zur Mitte", "Return to Center", 16, 12.0f, 8.2f, 136.1f, 0.5f, false),
                DivineStageV6("Autarke Tiefe", "Self-Sufficient Depth", 9, 6.5f, 6.5f, 136.1f, 0.5f, false),
                DivineStageV6("Stille Souveränität", "Quiet Sovereignty", 5, 11.0f, 11.0f, 136.1f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "blitz_entscheidung",
            pillar = 2,
            titleDe = "Blitz-Entscheidung / Souveräner Schnitt",
            titleEn = "Lightning Decision / Sovereign Cut",
            taglineDe = "15-Minuten-Sprint: 15 Hz → 40 Hz Gamma → 14 Hz Schnitt",
            taglineEn = "15-minute sprint: 15 Hz to 40 Hz gamma to 14 Hz clarity",
            descriptionDe = "Wenn Sekunden zählen: in nur 15 Minuten hebt der isochrone 220-Hz-Dreieckspuls den Geist über 15 Hz in einen 6-minütigen 40-Hz-Gamma-Blitz für den kompromisslos klaren Entschluss, gefolgt von ruhiger Exekution.",
            descriptionEn = "When every second counts: in 15 minutes the isochronic 220 Hz triangle pulse lifts the mind through 15 Hz into a 6-minute 40 Hz gamma strike for an unmistakable cut, ending in calm execution.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierWave = CarrierWaveV2.TRIANGLE,
            sphere = DivineSphereV6.SCHWERT_DER_KLARHEIT_528,
            ambientDb = -15.0f,
            stages = listOf(
                DivineStageV6("Fokus-Zündung", "Focus Ignition", 5, 12.0f, 15.0f, 220.0f, 0.48f, false),
                DivineStageV6("40-Hz-Entscheidungs-Blitz", "40 Hz Decision Strike", 6, 40.0f, 40.0f, 220.0f, 0.46f, false),
                DivineStageV6("Klare Ausführung", "Clear Execution", 4, 14.0f, 14.0f, 220.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "imperiale_praesenz",
            pillar = 3,
            titleDe = "Imperiale Präsenz / Raum-Dominanz",
            titleEn = "Imperial Presence / Room Dominance",
            taglineDe = "Von 10,5-Hz-Gravitas über 14,5 Hz in magnetische 17 Hz",
            taglineEn = "From 10.5 Hz gravitas via 14.5 Hz to magnetic 17 Hz",
            descriptionDe = "Erzeugt spürbare, ruhige Gravitas noch vor dem ersten Wort: bilaterale 3D-Weite auf 210 Hz senkt Nervosität auf 10,5 Hz, baut souveräne SMR-Präsenz auf und hebt die Ausstrahlung in wache 17-Hz-Führungsenergie.",
            descriptionEn = "Cultivates unmistakable calm gravitas before a single word is spoken: bilateral 3D width on 210 Hz eases tension to 10.5 Hz, builds steady SMR presence, and elevates radiance into alert 17 Hz command.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.IMPERIAL_SAMT_174,
            ambientDb = -14.0f,
            stages = listOf(
                DivineStageV6("Gravitas-Erdung", "Gravitas Grounding", 6, 12.0f, 10.5f, 210.0f, 0.5f, false),
                DivineStageV6("Raum-Präsenz", "Room Presence", 10, 14.5f, 14.5f, 210.0f, 0.5f, false),
                DivineStageV6("Magnetische Ausstrahlung", "Magnetic Radiance", 4, 17.0f, 17.0f, 210.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "hypnotische_rhetorik",
            pillar = 3,
            titleDe = "Hypnotische Rhetorik / Stimme des Schicksals",
            titleEn = "Hypnotic Rhetoric / Voice of Destiny",
            taglineDe = "16-Hz-Sprachfluss + 38-Hz-Gamma-Funke im Goldenen Chor",
            taglineEn = "16 Hz verbal flow + 38 Hz gamma spark in the Golden Choir",
            descriptionDe = "Synchronisiert Sprachmelodie, Timing und geistige Schlagfertigkeit: 10 Hz lösen Stimmdruck, die Kernphase kombiniert 16 Hz Beta mit feinen Hoch-Gamma-Impulsen (38–40 Hz) für zwingende Eloquenz, 13 Hz verankern Souveränität.",
            descriptionEn = "Synchronizes cadence, timing, and verbal agility: 10 Hz frees vocal tension, the core merges 16 Hz beta with subtle high-gamma sparks (38-40 Hz) for compelling eloquence, and 13 Hz seals poise.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierWave = CarrierWaveV2.TRIANGLE,
            sphere = DivineSphereV6.GOLDENER_CHOR_528,
            ambientDb = -15.0f,
            stages = listOf(
                DivineStageV6("Stimm-Freiheit", "Vocal Freedom", 6, 14.0f, 10.0f, 216.0f, 0.5f, false),
                DivineStageV6("Eloquenz 16 Hz + 38 Hz", "Eloquence 16 Hz + 38 Hz", 10, 16.0f, 16.0f, 216.0f, 0.5f, true),
                DivineStageV6("Klangvolle Haltung", "Resonant Poise", 4, 13.0f, 13.0f, 216.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "seelen_roentgen",
            pillar = 3,
            titleDe = "Seelen-Röntgen / Menschenkenntnis & Durchschauen",
            titleEn = "Soul X-Ray / Human Insight & Discernment",
            taglineDe = "7-Hz-Empathie-Resonanz trifft 11,5-Hz-Beobachtungs-Schärfe",
            taglineEn = "7 Hz empathic resonance meets 11.5 Hz observational acuity",
            descriptionDe = "Verfeinert das Lesen von Mikroausdrücken, Zwischentönen und wahren Motiven: 14 Minuten binaurales Gleiten bis 7 Hz öffnen spiegelnde Wahrnehmung, elf Minuten bei 11,5 Hz Alpha übersetzen Eindrücke in kühle Menschenkenntnis.",
            descriptionEn = "Refines perception of micro-expressions, subtext, and true motives: 14 minutes of binaural descent to 7 Hz open mirroring awareness, while 11 minutes at 11.5 Hz alpha crystallize keen discernment.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.SEELEN_SPIEGEL_852,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Spiegel-Wahrnehmung", "Mirror Perception", 14, 11.0f, 7.0f, 213.0f, 0.5f, false),
                DivineStageV6("Klare Menschenkenntnis", "Keen Discernment", 11, 11.5f, 11.5f, 213.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "diplomatische_alchemie",
            pillar = 3,
            titleDe = "Diplomatische Alchemie / Gegner zu Verbündeten",
            titleEn = "Diplomatic Alchemy / Rivals into Allies",
            taglineDe = "639-Hz-Herzresonanz mit 9,5-Hz-Ruhe und 12,5-Hz-Verhandlung",
            taglineEn = "639 Hz heart resonance with 9.5 Hz calm and 12.5 Hz poise",
            descriptionDe = "Verwandelt Konfrontation in konstruktive Allianz: die warme 319,5/639-Hz-Venus-Sphäre beruhigt Verteidigungsreflexe bei 9,5 Hz Alpha und öffnet in 12,5 Hz jene ruhige Verbindlichkeit, die Brücken baut.",
            descriptionEn = "Transforms friction into strategic alliance: the warm 319.5/639 Hz Venus sphere quiets defensive reflexes at 9.5 Hz alpha and unlocks the composed warmth at 12.5 Hz that wins trust.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.VENUS_DIPLOMATIE_639,
            ambientDb = -14.0f,
            stages = listOf(
                DivineStageV6("Entspannung & Offenheit", "De-escalation & Openness", 12, 13.0f, 9.5f, 319.5f, 0.5f, false),
                DivineStageV6("Allianz-Präsenz", "Alliance Presence", 8, 12.5f, 12.5f, 319.5f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "befehls_autoritaet",
            pillar = 3,
            titleDe = "Befehls-Autorität / Unwidersprochene Führung",
            titleEn = "Command Authority / Unquestioned Leadership",
            taglineDe = "15-Minuten-Aktivierung: 13 Hz → 18 Hz Beta → 14 Hz",
            taglineEn = "15-minute activation: 13 Hz to 18 Hz beta to 14 Hz",
            descriptionDe = "Kompakte 15-Minuten-Fokussierung vor wegweisenden Ansprachen und Entscheidungen: isochrone 18-Hz-Beta-Schärfe über dem unerschütterlichen 198/297-Hz-Szepter-Pad verleiht natürliche, ruhige Befehlsautorität.",
            descriptionEn = "Compact 15-minute priming before pivotal briefings and commands: isochronic 18 Hz beta clarity over the unshakable 198/297 Hz Scepter pad instills natural, composed authority.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierWave = CarrierWaveV2.SOFT_SAW,
            sphere = DivineSphereV6.SZEPTER_MACHT_396,
            ambientDb = -15.0f,
            stages = listOf(
                DivineStageV6("Zentrierung", "Centering", 4, 13.0f, 13.0f, 220.0f, 0.48f, false),
                DivineStageV6("Führungs-Impuls", "Command Impulse", 8, 18.0f, 18.0f, 220.0f, 0.46f, false),
                DivineStageV6("Ruhige Autorität", "Calm Authority", 3, 14.0f, 14.0f, 220.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "aura_der_unausweichlichkeit",
            pillar = 3,
            titleDe = "Aura der Unausweichlichkeit / Magnetischer Erfolg",
            titleEn = "Aura of Inevitability / Magnetic Success",
            taglineDe = "7,83-Hz-Kohärenz in 14-Hz-Ruhe und 40-Hz-Strahlkraft",
            taglineEn = "7.83 Hz coherence into 14 Hz poise and 40 Hz radiance",
            descriptionDe = "Verbindet innere Selbstverständlichkeit mit leuchtender Tatkraft: zehn Minuten Schumann-Erdung lösen Zweifel, zehn Minuten 14 Hz SMR festigen souveräne Ruhe, fünf Minuten 40 Hz Gamma krönen die Aura Solaris.",
            descriptionEn = "Unites quiet inevitability with luminous momentum: ten minutes of Schumann grounding clear doubt, ten minutes of 14 Hz SMR anchor poise, and five minutes of 40 Hz gamma crown Aura Solaris.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.AURA_SOLARIS_528,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Schumann-Selbstverständnis", "Schumann Conviction", 10, 10.0f, 7.83f, 264.0f, 0.5f, false),
                DivineStageV6("SMR-Magnetismus", "SMR Magnetism", 10, 14.0f, 14.0f, 264.0f, 0.5f, false),
                DivineStageV6("40-Hz-Solaris-Krone", "40 Hz Solaris Crown", 5, 40.0f, 40.0f, 264.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "goettliche_mission",
            pillar = 4,
            titleDe = "Göttliche Mission / Bestimmung & Berufung",
            titleEn = "Divine Mission / Purpose & Calling",
            taglineDe = "6,5-Hz-Berufungs-Theta, 40-Hz-Vision, 12-Hz-Ausrichtung",
            taglineEn = "6.5 Hz calling theta, 40 Hz vision, 12 Hz alignment",
            descriptionDe = "Bringt Lebenswerk und innere Berufung auf eine einzige Achse: im 963-Hz-Kathedral-Shimmer vertieft sich die Frage bei 6,5 Hz Theta, 40 Hz Gamma erhellen das Lebensziel, 12 Hz richten den Alltag danach aus.",
            descriptionEn = "Aligns life's work and deepest calling on a single axis: within 963 Hz cathedral shimmer, 6.5 Hz theta deepens inquiry, 40 Hz gamma illuminates purpose, and 12 Hz orders daily direction.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.GOETTLICHE_BERUFUNG_963,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Ruf der Tiefe", "Call of the Deep", 15, 10.0f, 6.5f, 240.75f, 0.5f, false),
                DivineStageV6("40-Hz-Lebens-Vision", "40 Hz Life Vision", 10, 40.0f, 40.0f, 240.75f, 0.5f, false),
                DivineStageV6("Souveräne Ausrichtung", "Sovereign Alignment", 10, 12.0f, 12.0f, 240.75f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "realitaets_architektur",
            pillar = 4,
            titleDe = "Realitäts-Architektur / Souveräne Manifestation",
            titleEn = "Reality Architecture / Sovereign Manifestation",
            taglineDe = "Schumann → 5,2-Hz-Blaupause → 40-Hz-Schöpfungs-Siegel",
            taglineEn = "Schumann to 5.2 Hz blueprint to 40 Hz creation seal",
            descriptionDe = "Das dreistufige Architektur-Protokoll im 528-Hz-Dur-Licht: 7,83 Hz öffnen das Feld, siebzehn Minuten tiefes 5,2-Hz-Theta zeichnen die innere Blaupause mit sinnlicher Klarheit, 40 Hz Gamma versiegeln die Absicht.",
            descriptionEn = "The three-stage architecture protocol in 528 Hz major light: 7.83 Hz opens the field, seventeen minutes of deep 5.2 Hz theta draft the inner blueprint in vivid detail, and 40 Hz gamma seals intent.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.SCHOEPFER_LICHT_528,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Feld-Öffnung", "Opening the Field", 10, 10.0f, 7.83f, 264.0f, 0.5f, false),
                DivineStageV6("5,2-Hz-Blaupause", "5.2 Hz Blueprint", 17, 5.2f, 5.2f, 264.0f, 0.5f, false),
                DivineStageV6("40-Hz-Siegel", "40 Hz Seal", 8, 40.0f, 40.0f, 264.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "materialisierungs_engine",
            pillar = 4,
            titleDe = "Materialisierungs-Engine / Vom Geist in Materie",
            titleEn = "Materialization Engine / From Spirit to Matter",
            taglineDe = "6,3-Hz-Idee über 14 Hz Struktur in 18,5-Hz-Umsetzung",
            taglineEn = "6.3 Hz concept via 14 Hz structure into 18.5 Hz execution",
            descriptionDe = "Überbrückt die Kluft zwischen Vision und greifbarem Ergebnis: 6,3 Hz formen das innere Bild, 14 Hz SMR übersetzen es in belastbare Schritte, 18,5 Hz Beta zünden unmittelbare, kraftvolle Umsetzung.",
            descriptionEn = "Bridges the gap between vision and tangible form: 6.3 Hz shapes the inner model, 14 Hz SMR translates it into actionable steps, and 18.5 Hz beta ignites immediate, decisive execution.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.MATERIE_VERDICHTUNG_417,
            ambientDb = -14.0f,
            stages = listOf(
                DivineStageV6("Geistige Formung", "Mental Shaping", 12, 11.0f, 6.3f, 208.5f, 0.5f, false),
                DivineStageV6("Struktur-Verdichtung", "Structural Condensation", 10, 14.0f, 14.0f, 208.5f, 0.5f, false),
                DivineStageV6("18,5-Hz-Umsetzung", "18.5 Hz Execution", 8, 18.5f, 18.5f, 208.5f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "synchronizitaets_magnet",
            pillar = 4,
            titleDe = "Synchronizitäts-Magnet / Kosmisches Timing",
            titleEn = "Synchronicity Magnet / Cosmic Timing",
            taglineDe = "Goldener-Schnitt-Sphäre mit 7,83 Hz → 10,5 Hz Flow",
            taglineEn = "Golden-ratio sphere with 7.83 Hz to 10.5 Hz flow",
            descriptionDe = "Stimmt innere Taktung und äußere Gelegenheiten harmonisch aufeinander ab: achtzehn Minuten binaurales Einschwingen auf 7,83 Hz im Phi-Spektrum lösen Erzwingen, 10,5 Hz Alpha schärfen das Gespür für den rechten Moment.",
            descriptionEn = "Tunes inner cadence to outer opportunity: eighteen minutes of binaural settling to 7.83 Hz within the Phi spectrum dissolve forcing, while 10.5 Hz alpha heightens awareness of exact timing.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.PHI_SYNCHRONIZITAET_414,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Phi-Einschwingen", "Phi Attunement", 18, 10.0f, 7.83f, 256.0f, 0.5f, false),
                DivineStageV6("Timing-Kohärenz", "Timing Coherence", 12, 10.5f, 10.5f, 256.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "imperiums_wohlstand",
            pillar = 4,
            titleDe = "Imperiums-Wohlstand / Grenzenlose Fülle",
            titleEn = "Empire Prosperity / Boundless Abundance",
            taglineDe = "6,8-Hz-Fülle-Bewusstsein → 14 Hz Strategie → 40 Hz",
            taglineEn = "6.8 Hz abundance mindset to 14 Hz strategy to 40 Hz",
            descriptionDe = "Ersetzt Mangel-Reflexe durch ruhiges Wertschöpfungs-Denken: 6,8 Hz Theta weiten den inneren Maßstab im goldenen 528-Hz-Tempel, 14 Hz klären wirtschaftliche Architektur, 40 Hz verbinden Chancen zu realem Wachstum.",
            descriptionEn = "Replaces scarcity reflexes with calm value-creation thinking: 6.8 Hz theta expands inner scale in the golden 528 Hz temple, 14 Hz clarifies economic design, and 40 Hz links opportunities into real growth.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.FUELLE_TEMPEL_528,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Weite der Fülle", "Expanse of Abundance", 14, 10.0f, 6.8f, 264.0f, 0.5f, false),
                DivineStageV6("Wertschöpfungs-Klarheit", "Value-Creation Clarity", 10, 14.0f, 14.0f, 264.0f, 0.5f, false),
                DivineStageV6("40-Hz-Chancen-Synthese", "40 Hz Opportunity Synthesis", 6, 40.0f, 40.0f, 264.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "schoepfer_genesis",
            pillar = 4,
            titleDe = "Schöpfer-Genesis / Erschaffung neuer Welten",
            titleEn = "Creator Genesis / Forging New Worlds",
            taglineDe = "22 Min 7,5-Hz-Schöpfungs-Flow + 40-Hz-Inspiration auf 639 Hz",
            taglineEn = "22 min 7.5 Hz creative flow + 40 Hz spark on 639 Hz",
            descriptionDe = "Für Künstler, Gründer und Architekten bahnbrechender Werke: 22 Minuten schwebender 7,5-Hz-Flow getragen von der prozeduralen Genesis-Harfe, gekrönt von zehn Minuten 40-Hz-Durchbruch und acht Minuten 11-Hz-Formgebung.",
            descriptionEn = "For creators, founders, and architects of original worlds: 22 minutes of levitating 7.5 Hz flow on the procedural Genesis Harp, crowned by ten minutes of 40 Hz breakthrough and eight minutes of 11 Hz shaping.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.GENESIS_HARFE_639,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Genesis-Flow", "Genesis Flow", 22, 11.0f, 7.5f, 319.5f, 0.5f, false),
                DivineStageV6("40-Hz-Schöpfungs-Funke", "40 Hz Genesis Spark", 10, 40.0f, 40.0f, 319.5f, 0.5f, false),
                DivineStageV6("Formgebung", "Shaping the Form", 8, 11.0f, 11.0f, 319.5f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "zellulaere_verjuengung",
            pillar = 5,
            titleDe = "Zelluläre Verjüngung / Biologischer Reset",
            titleEn = "Cellular Rejuvenation / Biological Reset",
            taglineDe = "285-Hz-Nektar-Sphäre mit 25 Min 1,8-Hz-Delta-Tiefenruhe",
            taglineEn = "285 Hz nectar sphere with 25 min 1.8 Hz delta restoration",
            descriptionDe = "Schenkt dem Organismus tiefste parasympathische Regeneration im Wach-Ruhezustand: sanfter Abstieg bis 4,5 Hz Theta, 25 Minuten heilsame 1,8-Hz-Delta-Stille über 285-Hz-Vokal-Formanten und sanftes Auftauchen bei 7,83 Hz.",
            descriptionEn = "Grants the body profound parasympathetic restoration: gentle descent to 4.5 Hz theta, 25 minutes of restorative 1.8 Hz delta stillness over 285 Hz vocal formants, and a serene rise to 7.83 Hz.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.ZELL_NEKTAR_285,
            ambientDb = -11.0f,
            stages = listOf(
                DivineStageV6("Tiefen-Entlastung", "Deep Release", 15, 10.0f, 4.5f, 142.5f, 0.5f, false),
                DivineStageV6("1,8-Hz-Delta-Nektar", "1.8 Hz Delta Nectar", 25, 1.8f, 1.8f, 142.5f, 0.5f, false),
                DivineStageV6("Schumann-Erwachen", "Schumann Awakening", 5, 7.83f, 7.83f, 142.5f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "imperiale_vitalitaet",
            pillar = 5,
            titleDe = "Imperiale Vitalität / Testosteron & Ur-Antrieb",
            titleEn = "Imperial Vitality / Primal Drive & Vigor",
            taglineDe = "Isochrone 20,5-Hz-Kraftwelle auf 174-Hz-Urkraft-Teppich",
            taglineEn = "Isochronic 20.5 Hz vitality wave on 174 Hz primal drone",
            descriptionDe = "Weckt kompromisslose körperliche Präsenz und Trainings- oder Tages-Antrieb: der 198-Hz-SoftSaw-Puls steigt zügig auf 16 Hz, entfesselt dreizehn Minuten energiegeladene 20,5 Hz Beta und erdet die Kraft bei 14,5 Hz.",
            descriptionEn = "Awakens commanding physical vigor and training drive: the 198 Hz SoftSaw pulse climbs swiftly to 16 Hz, unleashes thirteen minutes of charged 20.5 Hz beta vigor, and grounds power at 14.5 Hz.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierWave = CarrierWaveV2.SOFT_SAW,
            sphere = DivineSphereV6.URKRAFT_VITAL_174,
            ambientDb = -14.0f,
            stages = listOf(
                DivineStageV6("Vital-Aktivierung", "Vital Activation", 7, 12.0f, 16.0f, 198.0f, 0.48f, false),
                DivineStageV6("20,5-Hz-Urkraft-Peak", "20.5 Hz Primal Peak", 13, 20.5f, 20.5f, 198.0f, 0.46f, false),
                DivineStageV6("Kontrollierte Stärke", "Controlled Strength", 5, 14.5f, 14.5f, 198.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "hgh_tiefschlaf",
            pillar = 5,
            titleDe = "HGH-Tiefschlaf / Königliche Nacht-Regeneration",
            titleEn = "HGH Deep Sleep / Royal Night Regeneration",
            taglineDe = "60 Min 4-Stufen-Abstieg bis 1,05 Hz im 136,1-Hz-Samt-Kokon",
            taglineEn = "60 min 4-stage descent to 1.05 Hz in a 136.1 Hz cocoon",
            descriptionDe = "Geleitet den Geist behutsam in tiefsten, traumlosen Erholungsschlaf: von 10 Hz Alpha über 5 Hz Theta und 2 Hz Delta bis in dreißig Minuten samtige 1,05-Hz-Tiefstfrequenz unter warmem 450-Hz-Tiefpass.",
            descriptionEn = "Escorts the mind smoothly into profound, restorative deep sleep: descending from 10 Hz alpha via 5 Hz theta and 2 Hz delta into thirty minutes of velvety 1.05 Hz slow-wave stillness under a warm 450 Hz lowpass.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.KOENIGSNACHT_DELTA_136,
            ambientDb = -10.0f,
            stages = listOf(
                DivineStageV6("Abend-Ruhe", "Evening Calm", 5, 10.0f, 10.0f, 136.1f, 0.5f, false),
                DivineStageV6("Theta-Übergang", "Theta Transition", 10, 5.0f, 5.0f, 136.1f, 0.5f, false),
                DivineStageV6("Delta-Tor", "Delta Gateway", 15, 2.0f, 2.0f, 136.1f, 0.5f, false),
                DivineStageV6("Königsnacht 1,05 Hz", "Royal Night 1.05 Hz", 30, 1.05f, 1.05f, 136.1f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "nervensystem_meisterschaft",
            pillar = 5,
            titleDe = "Nervensystem-Meisterschaft / Vagus-Souveränität",
            titleEn = "Nervous System Mastery / Vagal Sovereignty",
            taglineDe = "Bilaterale 3D-Regulation auf 125,28-Hz-Schumann-Brandung",
            taglineEn = "Bilateral 3D regulation over 125.28 Hz Schumann surf",
            descriptionDe = "Schaltet ein überdrehtes Nervensystem sanft in souveräne Vagus-Ruhe um: bilaterale 3D-Schwebungen gleiten auf 8,5 Hz und 6,2 Hz über Gaia-Brandung und schließen in balancierter 10-Hz-Kohärenz.",
            descriptionEn = "Smoothly shifts an overtaxed nervous system into sovereign vagal calm: bilateral 3D modulation glides to 8.5 Hz and 6.2 Hz over Gaia surf and closes in balanced 10 Hz coherence.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.GAIA_VAGUS_125,
            ambientDb = -12.0f,
            stages = listOf(
                DivineStageV6("Vagus-Entspannung", "Vagal Downshift", 12, 14.0f, 8.5f, 174.0f, 0.5f, false),
                DivineStageV6("Parasympathische Tiefe", "Parasympathetic Depth", 8, 6.2f, 6.2f, 174.0f, 0.5f, false),
                DivineStageV6("Kohärente Balance", "Coherent Balance", 5, 10.0f, 10.0f, 174.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "schmerz_muedigkeits_transzendenz",
            pillar = 5,
            titleDe = "Schmerz- & Müdigkeits-Transzendenz",
            titleEn = "Pain & Fatigue Transcendence",
            taglineDe = "Monaurale 4-Hz-Entlastung gefolgt von 14-Hz-Erfrischung",
            taglineEn = "Monaural 4 Hz deep relief followed by 14 Hz renewal",
            descriptionDe = "Entlastet erschöpfte Sinne und angespannte Wahrnehmung: achtzehn Minuten monaurales Absinken auf 4 Hz im schwebenden 285-Hz-Pulsar-Swell schaffen Abstand, zwölf Minuten 14 Hz SMR schenken frische Wachheit.",
            descriptionEn = "Relieves exhausted senses and physical strain: eighteen minutes of monaural descent to 4 Hz inside the levitating 285 Hz Pulsar swell create restorative distance, followed by twelve minutes of crisp 14 Hz renewal.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.PULSAR_REGENERATION_285,
            ambientDb = -12.0f,
            stages = listOf(
                DivineStageV6("Tiefen-Entlastung 4 Hz", "4 Hz Deep Relief", 18, 12.0f, 4.0f, 174.0f, 0.5f, false),
                DivineStageV6("14-Hz-Erfrischung", "14 Hz Renewal", 12, 14.0f, 14.0f, 174.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "zeitlose_klarheit_longevity",
            pillar = 5,
            titleDe = "Zeitlose Klarheit / Neuro-Longevity 40 Hz",
            titleEn = "Timeless Clarity / Neuro-Longevity 40 Hz",
            taglineDe = "20 Min reine 40-Hz-Gamma-Pflege im kristallinen 528-Hz-Halo",
            taglineEn = "20 min pure 40 Hz gamma care in a crystalline 528 Hz halo",
            descriptionDe = "Das tägliche 30-Minuten-Pflegeprotokoll für geistige Frische und neuronale Kohärenz: sanftes Aufwärmen auf 14 Hz, zwanzig Minuten reine 40-Hz-Gamma-Synchronisation über 256 Hz und erholsames Ausklingen bei 10 Hz Alpha.",
            descriptionEn = "The daily 30-minute ritual for enduring mental clarity and neural coherence: gentle warm-up to 14 Hz, twenty minutes of pure 40 Hz gamma synchronization on 256 Hz, and graceful alpha integration at 10 Hz.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.EWIGE_JUGEND_528,
            ambientDb = -15.0f,
            stages = listOf(
                DivineStageV6("Sanfte Einstimmung", "Gentle Priming", 5, 10.0f, 14.0f, 256.0f, 0.5f, false),
                DivineStageV6("40-Hz-Longevity-Kern", "40 Hz Longevity Core", 20, 40.0f, 40.0f, 256.0f, 0.5f, false),
                DivineStageV6("Alpha-Ausklingen", "Alpha Integration", 5, 10.0f, 10.0f, 256.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "kronen_kohaerenz",
            pillar = 6,
            titleDe = "Kronen-Kohärenz / Göttlicher Kanal",
            titleEn = "Crown Coherence / Divine Channel",
            taglineDe = "6-Hz-Stille in 40-Hz-Kronen-Licht über 963-Hz-Shimmer",
            taglineEn = "6 Hz stillness into 40 Hz crown light over 963 Hz shimmer",
            descriptionDe = "Öffnet den weiten kathedralen Raum kontemplativer Klarheit: zwölf Minuten Sinken auf 6 Hz Theta, fünfzehn Minuten leuchtende 40-Hz-Gamma-Kohärenz in der Kronen-Singularität und geerdete Rückkehr auf 7,83 Hz.",
            descriptionEn = "Opens the vast cathedral space of contemplative clarity: twelve minutes descending to 6 Hz theta, fifteen minutes of luminous 40 Hz gamma coherence in Crown Singularity, and grounded return at 7.83 Hz.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.KRONEN_SINGULARITAET_963,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Öffnung zur Stille", "Opening to Stillness", 12, 10.0f, 6.0f, 240.75f, 0.5f, false),
                DivineStageV6("40-Hz-Kronen-Licht", "40 Hz Crown Light", 15, 40.0f, 40.0f, 240.75f, 0.5f, false),
                DivineStageV6("Schumann-Erdung", "Schumann Grounding", 8, 7.83f, 7.83f, 240.75f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "hermetische_stille",
            pillar = 6,
            titleDe = "Hermetische Stille / Absoluter Gedanken-Stopp",
            titleEn = "Hermetic Stillness / Absolute Thought Cessation",
            taglineDe = "Monaurale 4-Hz-Leere über dem 60,18/963-Hz-Ruhepol",
            taglineEn = "Monaural 4 Hz void above the 60.18/963 Hz stillness pole",
            descriptionDe = "Bringt den inneren Monolog zu glasklarer Stille: monaurale Wellen auf 136,1 Hz führen über 6 Hz in achtzehn Minuten schwerelose 4-Hz-Theta-Grenze, getragen vom hauchzarten Äther der Hermetischen Leere.",
            descriptionEn = "Quiets the inner monologue into mirror-like stillness: monaural waves on 136.1 Hz descend through 6 Hz into eighteen minutes of weightless 4 Hz theta threshold, held by the gossamer Hermetic Void.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.HERMETISCHE_LEERE_963,
            ambientDb = -12.0f,
            stages = listOf(
                DivineStageV6("Verstummen", "Quieting the Mind", 12, 11.0f, 6.0f, 136.1f, 0.5f, false),
                DivineStageV6("4-Hz-Hermetische-Leere", "4 Hz Hermetic Void", 18, 4.0f, 4.0f, 136.1f, 0.5f, false),
                DivineStageV6("Sanfte Wiederkehr", "Gentle Return", 5, 8.0f, 8.0f, 136.1f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "kundalini_souveraenitaet",
            pillar = 6,
            titleDe = "Kundalini-Souveränität / Aufsteigende Macht",
            titleEn = "Kundalini Sovereignty / Ascending Power",
            taglineDe = "5-Stufen-Aufstieg: 7,83 → 6 → 10,5 → 40 → 10 Hz",
            taglineEn = "5-stage ascent: 7.83 to 6 to 10.5 to 40 to 10 Hz",
            descriptionDe = "Fünfstufige Aufstiegs-Architektur entlang des aufsteigenden Naturton-Spektrums (136,1 bis 963 Hz): von der Erdung bei 7,83 Hz über 6 Hz Tiefe und 10,5 Hz Herz-Öffnung in den 40-Hz-Gipfel, harmonisch integriert bei 10 Hz.",
            descriptionEn = "Five-stage ascent along the rising natural overtone spectrum (136.1 to 963 Hz): from 7.83 Hz grounding through 6 Hz depth and 10.5 Hz expansion to the 40 Hz summit, gracefully integrated at 10 Hz.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.KUNDALINI_STROM_963,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Wurzel-Erdung", "Root Grounding", 8, 7.83f, 7.83f, 136.1f, 0.5f, false),
                DivineStageV6("Sakral-Tiefe", "Sacral Depth", 8, 6.0f, 6.0f, 136.1f, 0.5f, false),
                DivineStageV6("Herz-Weitung", "Heart Expansion", 8, 10.5f, 10.5f, 136.1f, 0.5f, false),
                DivineStageV6("40-Hz-Kronen-Strom", "40 Hz Crown Current", 10, 40.0f, 40.0f, 136.1f, 0.5f, false),
                DivineStageV6("Goldene Integration", "Golden Integration", 6, 10.0f, 10.0f, 136.1f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "akasha_intuition",
            pillar = 6,
            titleDe = "Akasha-Intuition / Wissen ohne Umweg",
            titleEn = "Akasha Intuition / Direct Knowing",
            taglineDe = "5,5-Hz-Theta im 12-Sekunden-Klang der Monolith-Glocken",
            taglineEn = "5.5 Hz theta in the 12-second resonance of Monolith Bells",
            descriptionDe = "Eröffnet unmittelbares, ganzheitliches Begreifen jenseits linearer Grübelei: zweiundzwanzig Minuten binaurale Vertiefung auf 5,5 Hz Theta, begleitet von prozeduralen tibetischen Klangschalen, münden in wache 8,5-Hz-Klarheit.",
            descriptionEn = "Opens immediate, holistic comprehension beyond linear rumination: twenty-two minutes of binaural descent to 5.5 Hz theta accompanied by procedural Tibetan singing bowls flow into lucid 8.5 Hz clarity.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.MONOLITH_GLOCKEN_852,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Glocken-Versenkung", "Bell Immersion", 22, 10.0f, 5.5f, 213.0f, 0.5f, false),
                DivineStageV6("Intuitive Klarheit", "Intuitive Clarity", 13, 8.5f, 8.5f, 213.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "astrale_architektur",
            pillar = 6,
            titleDe = "Astrale Architektur / Luzide Steuerung",
            titleEn = "Astral Architecture / Lucid Navigation",
            taglineDe = "45 Min luzide Reise: 5,2 → 3,6 → 6,8 Hz im Astral-Tempel",
            taglineEn = "45 min lucid journey: 5.2 Hz to 3.6 Hz to 6.8 Hz temple",
            descriptionDe = "Führt das wache Bewusstsein tief an die Traumgrenze ohne Schlafverlust: über 5,2 Hz gleitet die Sitzung zwanzig Minuten in die plastische 3,6-Hz-Tiefe des Astral-Tempels und hält luzide Erinnerung bei 6,8 Hz fest.",
            descriptionEn = "Guides lucid awareness to the threshold of dreaming without losing witness clarity: through 5.2 Hz into twenty minutes of vivid 3.6 Hz depth in the Astral Temple, sealing lucid recall at 6.8 Hz.",
            method = EntrainmentMethodV2.BINAURAL,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.ASTRAL_TEMPEL_852,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Schwelle des Tempels", "Temple Threshold", 15, 10.0f, 5.2f, 180.0f, 0.5f, false),
                DivineStageV6("3,6-Hz-Astral-Tiefe", "3.6 Hz Astral Depth", 20, 3.6f, 3.6f, 180.0f, 0.5f, false),
                DivineStageV6("Luzide Bewahrung", "Lucid Retention", 10, 6.8f, 6.8f, 180.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "die_ewige_achse",
            pillar = 6,
            titleDe = "Die Ewige Achse / Epsilon-Einheit",
            titleEn = "The Eternal Axis / Epsilon Unity",
            taglineDe = "50 Min Kontemplation bis 0,5 Hz Epsilon auf 136,1 Hz",
            taglineEn = "50 min contemplation to 0.5 Hz Epsilon on 136.1 Hz",
            descriptionDe = "Die Krönung von Vol. 6: fünfzehn Minuten monauraler Abstieg auf 3 Hz Delta öffnen das Tor zu dreißig Minuten zeitloser 0,5-Hz-Epsilon-Einheit auf der kosmischen Tiefen-Achse, sanft abgeschlossen bei 7,83 Hz.",
            descriptionEn = "The crown jewel of Vol. 6: fifteen minutes of monaural descent to 3 Hz delta unlock thirty minutes of timeless 0.5 Hz Epsilon unity on the cosmic deep axis, closing serenely at 7.83 Hz.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.EWIGE_ACHSE_136,
            ambientDb = -11.0f,
            stages = listOf(
                DivineStageV6("Tor der Ewigkeit", "Gate of Eternity", 15, 8.0f, 3.0f, 120.375f, 0.5f, false),
                DivineStageV6("0,5-Hz-Epsilon-Einheit", "0.5 Hz Epsilon Unity", 30, 0.5f, 0.5f, 120.375f, 0.5f, false),
                DivineStageV6("Rückkehr zur Erde", "Return to Earth", 5, 7.83f, 7.83f, 120.375f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "diamant_logos_resonanz",
            pillar = 6,
            titleDe = "Diamant-Logos-Resonanz / Göttlicher Kanal",
            titleEn = "Diamond-Logos Resonance / Divine Channel",
            taglineDe = "Tiefe 6-Hz-Stille in 40-Hz-Kronen-Licht über 741-Hz-Shimmer",
            taglineEn = "Deep 6 Hz stillness to 40 Hz crown light",
            descriptionDe = "Öffnet den weiten kathedralen Raum kontemplativer Klarheit: zwölf Minuten Sinken auf 6 Hz Theta, fünfzehn Minuten leuchtende 40-Hz-Gamma-Kohärenz im Diamant-Logos und geerdete Rückkehr auf 7,83 Hz.",
            descriptionEn = "Opens the vast cathedral space of contemplative clarity: twelve minutes descending to 6 Hz theta, fifteen minutes of luminous 40 Hz gamma coherence in Diamond Logos, and grounded return at 7.83 Hz.",
            method = EntrainmentMethodV2.HYBRID,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.SCHOPFER_KANAL_741,
            ambientDb = -14.0f,
            stages = listOf(
                DivineStageV6("Öffnung zur Stille", "Opening to Stillness", 8, 10.5f, 10.5f, 741.0f, 0.5f, false),
                DivineStageV6("Theta-Abstieg", "Theta Descent", 15, 5.5f, 5.5f, 741.0f, 0.5f, false),
                DivineStageV6("40-Hz-Kronen-Licht", "40 Hz Crown Light", 10, 40.0f, 40.0f, 741.0f, 0.5f, true),
                DivineStageV6("Schumann-Erdung", "Schumann Grounding", 7, 7.83f, 10.0f, 741.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "aura_solaris_alchemie",
            pillar = 6,
            titleDe = "Aura-Solaris-Alchemie / Fülle-Ausrichtung",
            titleEn = "Aura-Solaris Alchemy / Abundance Alignment",
            taglineDe = "Monaurale 7,83-Hz-Erdung über 528-Hz-Schöpfer-Licht",
            taglineEn = "Monaural 7.83 Hz grounding over 528 Hz creator light",
            descriptionDe = "Bringt Lebenswerk und innere Berufung auf eine einzige Achse: im 528-Hz-Aura-Solaris-Shimmer vertieft sich die Frage bei 6,5 Hz Theta, 14 Hz richten den Alltag danach aus.",
            descriptionEn = "Aligns life's work and deepest calling on a single axis: within 528 Hz Aura Solaris shimmer, 6.5 Hz theta deepens inquiry, 14 Hz orders daily direction.",
            method = EntrainmentMethodV2.MONAURAL,
            carrierWave = CarrierWaveV2.SINE,
            sphere = DivineSphereV6.FULLE_RESONANZ_528,
            ambientDb = -13.0f,
            stages = listOf(
                DivineStageV6("Schumann-Anker", "Schumann Anchor", 10, 7.83f, 7.83f, 528.0f, 0.5f, false),
                DivineStageV6("Theta-Suggestibilität", "Theta Suggestibility", 12, 6.5f, 6.5f, 528.0f, 0.5f, false),
                DivineStageV6("Alpha-Verankerung", "Alpha Anchoring", 8, 10.5f, 10.5f, 528.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "andromeda_kammer",
            pillar = 6,
            titleDe = "Andromeda-Kammer / Hemisphären-Harmonie",
            titleEn = "Andromeda Chamber / Hemispheric Harmony",
            taglineDe = "Bilaterale 3D-Balance auf 432-Hz-Astral-Schachbrett",
            taglineEn = "Bilateral 3D balance on 432 Hz Astral Chessboard",
            descriptionDe = "Erzeugt spürbare, ruhige Gravitas noch vor dem ersten Wort: bilaterale 3D-Weite auf 432 Hz senkt Nervosität auf 13 Hz, baut souveräne Präsenz auf und hebt die Ausstrahlung in wache Führungenergie.",
            descriptionEn = "Cultivates unmistakable calm gravitas before a single word is spoken: bilateral 3D width on 432 Hz eases tension to 13 Hz, builds steady presence, and elevates radiance into alert command.",
            method = EntrainmentMethodV2.BILATERAL_3D,
            carrierWave = CarrierWaveV2.HARMONIC_WARM,
            sphere = DivineSphereV6.HEMISPHAEREN_KLANG_432,
            ambientDb = -14.0f,
            stages = listOf(
                DivineStageV6("SMR-Zentrierung", "SMR Centering", 10, 13.0f, 13.0f, 432.0f, 0.5f, false),
                DivineStageV6("Theta-Schwelle", "Theta Threshold", 12, 4.0f, 4.0f, 432.0f, 0.5f, false),
                DivineStageV6("Alpha-Integration", "Alpha Integration", 8, 10.5f, 10.5f, 432.0f, 0.5f, false)
            )
        ),
        DivinePresetV6(
            id = "obsidian_nebel_schlaf",
            pillar = 6,
            titleDe = "Obsidian-Nebel-Schlaf / Erebus-Regeneration",
            titleEn = "Obsidian-Nebula Sleep / Erebus Regeneration",
            taglineDe = "Isochroner 1,5-Hz-Delta-Abstieg auf 174-Hz-Eisernen Thron",
            taglineEn = "Isochronic 1.5 Hz delta descent on 174 Hz Iron Throne",
            descriptionDe = "Geleitet den Geist behutsam in tiefsten, traumlosen Erholungsschlaf: von 10 Hz Alpha über 1,5 Hz Delta bis in zwölf Minuten samtige 0,3-Hz-Tiefstfrequenz unter warmem 174-Hz-Drone.",
            descriptionEn = "Escorts the mind smoothly into profound, restorative deep sleep: descending from 10 Hz alpha via 1.5 Hz delta into twelve minutes of velvety 0.3 Hz slow-wave stillness under a warm 174 Hz drone.",
            method = EntrainmentMethodV2.ISOCHRONIC,
            carrierWave = CarrierWaveV2.TRIANGLE,
            sphere = DivineSphereV6.EREBUS_SCHATTEN_174,
            ambientDb = -14.0f,
            stages = listOf(
                DivineStageV6("Alpha-Einstieg", "Alpha Entry", 8, 10.0f, 10.0f, 174.0f, 0.5f, false),
                DivineStageV6("Delta-Abstieg", "Delta Descent", 20, 1.5f, 1.5f, 174.0f, 0.5f, false),
                DivineStageV6("Epsilon-Stille", "Epsilon Stillness", 12, 0.3f, 0.3f, 174.0f, 0.5f, false)
            )
        )
    )

    fun byId(id: String): DivinePresetV6? = ALL.firstOrNull { it.id == id }
}
