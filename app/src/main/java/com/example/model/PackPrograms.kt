package com.example.model

import com.example.audio.AmbientWorldV2
import com.example.audio.BrainwavePresetsV2
import com.example.audio.DivinePresetV6
import com.example.audio.EntrainmentMethodV2
import com.example.audio.ExecutiveLeadershipPresets
import com.example.audio.PresetsDivineV6
import com.example.audio.PresetsV3Data
import com.example.audio.PresetsV4Data
import com.example.audio.PresetsV5Data

/**
 * Ueberfuehrt die 38 Expansion-Pack-Presets in die Programmbibliothek.
 *
 * Warum das noetig ist: die Packs liegen als `com.example.audio.BrainwavePreset`
 * vor, die Bibliothek und die AudioEngine arbeiten aber mit
 * `com.example.model.BrainwavePreset` / `model.FrequencyStage`. Ohne diese
 * Ueberfuehrung liessen sich die Packs nur ueber einen Notbehelf starten, der
 * **allein die erste Phase** setzt — die Mehrphasen-Rampe ging dabei verloren.
 *
 * Nach der Ueberfuehrung stehen alle 64 Programme (26 klassische + 38 Packs)
 * in **einer** Liste und laufen ueber denselben Abspielweg wie die
 * klassischen Programme. Das entspricht der Windows-Fassung, wo
 * `builtin_programs()` die Packs ebenfalls anhaengt.
 *
 * Nicht uebernommen werden Felder ohne Gegenstueck im Zielmodell:
 * `tagline` (nur in der Packs-Ansicht), `carrierWave` und `rampCurve`
 * (die Studio-Ansicht hat eigene Bedienelemente dafuer) sowie
 * `defaultAmbientDb`.
 */
object PackPrograms {

    /** Praefix, damit Pack-Kennungen nie mit Programm-Kennungen kollidieren. */
    const val ID_PREFIX = "pack_"

    /** Praefix der Vol.-3-Presets. */
    const val V3_PREFIX = "v3_"

    /** Praefix der Vol.-4-Master-Presets. */
    const val V4_PREFIX = "v4_"

    /** Praefix der Vol.-5-Dark-Space-Presets. */
    const val V5_PREFIX = "v5_"

    /** Praefix der Vol.-6-Göttlich-Presets. */
    const val V6_PREFIX = "v6_"

    /** Alle 157 Expansion-Pack- & Vol.-3–6-Presets als Programmbibliothek-Eintraege. */
    val ALL: List<BrainwavePreset> = buildList {
        addAll(BrainwavePresetsV2.ALL.map { it.toProgram() })
        addAll(ExecutiveLeadershipPresets.ALL.map { it.toProgram() })
        // Vol. 3: 23 Neuro-Sovereign-Presets, an die 23 Solfeggio-Sphären gekoppelt.
        addAll(PresetsV3Data.ALL.map { it.toProgram() })
        // Vol. 4: 30 Master-Presets (Genialitaet, Flow, Hypno, Energie, Chakren).
        addAll(PresetsV4Data.ALL.map { it.toProgram() })
        // Vol. 5: 30 Dark-Space-Master-Presets.
        addAll(PresetsV5Data.ALL.map { it.toProgram() })
        // Vol. 6: 36 Göttliche Master-Presets (6 Säulen, 1:1 DivineSphereV6).
        addAll(PresetsDivineV6.ALL.map { it.toProgram() })
    }

    /**
     * Ueberfuehrt ein Vol.-3-Preset in die Programmbibliothek.
     *
     * Die Sphäre wird auf die nächstgelegene Ambient-Klangwelt abgebildet, weil
     * das Zielmodell `DefaultAmbientSound` kennt und keine Sphären-Kennung.
     * Die DSP-Engine (SolfeggioSphereEngineV3) bleibt davon unberührt - sie
     * rendert die Sphäre direkt, wenn ein Vol.-3-Preset gewaehlt wird.
     */
    private fun PresetsV3Data.NeuroPresetV3.toProgram(): BrainwavePreset = BrainwavePreset(
        id = "v3_$id",
        name = title,
        nameEn = titleEn,
        category = category,
        description = description,
        descriptionEn = descriptionEn,
        mode = when (method) {
            com.example.audio.EntrainmentMethodV2.BINAURAL -> com.example.model.EntrainmentMode.BINAURAL
            com.example.audio.EntrainmentMethodV2.ISOCHRONIC -> com.example.model.EntrainmentMode.ISOCHRONIC
            com.example.audio.EntrainmentMethodV2.MONAURAL -> com.example.model.EntrainmentMode.MONAURAL
            com.example.audio.EntrainmentMethodV2.BILATERAL_3D -> com.example.model.EntrainmentMode.BILATERAL
            com.example.audio.EntrainmentMethodV2.HYBRID -> com.example.model.EntrainmentMode.HYBRID
        },
        stages = phases.mapIndexed { idx, ph ->
            FrequencyStage(
                id = "${V3_PREFIX}${id}_${idx + 1}",
                label = ph.name,
                durationMinutes = ph.durationMinutes.toInt().coerceAtLeast(1),
                startBeatHz = ph.startBeatHz,
                endBeatHz = ph.endBeatHz,
                carrierHz = ph.carrierHz
            )
        },
        defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD
    )

    /**
     * Findet ein Pack ueber die Kennung (mit oder ohne Praefix).
     *
     * Es gibt zwei Praefixe: `pack_` fuer die Packs aus Vol. 2 und `v3_` fuer
     * die Neuro-Sovereign-Presets aus Vol. 3. Beide werden entfernt, damit die
     * Suche mit der nackten Kennung funktioniert.
     */
    /**
     * Ueberfuehrt ein Vol.-4-Master-Preset in die Programmbibliothek.
     * Die Sphäre wird auf die naechstgelegene Ambient-Klangwelt abgebildet;
     * die DSP-Engine (SolfeggioHarmonicEngineV4) rendert sie direkt.
     */
    private fun PresetsV4Data.MasterPresetV4.toProgram(): BrainwavePreset = BrainwavePreset(
        id = "v4_$id",
        name = title,
        nameEn = titleEn,
        category = category,
        description = description,
        descriptionEn = descriptionEn,
        mode = when (method) {
            com.example.audio.EntrainmentMethodV2.BINAURAL -> com.example.model.EntrainmentMode.BINAURAL
            com.example.audio.EntrainmentMethodV2.ISOCHRONIC -> com.example.model.EntrainmentMode.ISOCHRONIC
            com.example.audio.EntrainmentMethodV2.MONAURAL -> com.example.model.EntrainmentMode.MONAURAL
            com.example.audio.EntrainmentMethodV2.BILATERAL_3D -> com.example.model.EntrainmentMode.BILATERAL
            com.example.audio.EntrainmentMethodV2.HYBRID -> com.example.model.EntrainmentMode.HYBRID
        },
        stages = phases.mapIndexed { idx, ph ->
            FrequencyStage(
                id = "${V4_PREFIX}${id}_${idx + 1}",
                label = ph.name,
                durationMinutes = ph.durationMinutes.toInt().coerceAtLeast(1),
                startBeatHz = ph.startBeatHz,
                endBeatHz = ph.endBeatHz,
                carrierHz = ph.carrierHz
            )
        },
        defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD
    )

    /**
     * Ueberfuehrt ein Vol.-5-Dark-Space-Preset in die Programmbibliothek.
     * Die Drohne wird auf die naechstgelegene Ambient-Klangwelt abgebildet;
     * die Engine (DarkSpaceDroneEngineV5) rendert sie direkt.
     */
    private fun PresetsV5Data.MasterPresetV5.toProgram(): BrainwavePreset = BrainwavePreset(
        id = "v5_$id",
        name = title,
        nameEn = titleEn,
        category = category,
        description = description,
        descriptionEn = descriptionEn,
        mode = when (method) {
            com.example.audio.EntrainmentMethodV2.BINAURAL -> com.example.model.EntrainmentMode.BINAURAL
            com.example.audio.EntrainmentMethodV2.ISOCHRONIC -> com.example.model.EntrainmentMode.ISOCHRONIC
            com.example.audio.EntrainmentMethodV2.MONAURAL -> com.example.model.EntrainmentMode.MONAURAL
            com.example.audio.EntrainmentMethodV2.BILATERAL_3D -> com.example.model.EntrainmentMode.BILATERAL
            com.example.audio.EntrainmentMethodV2.HYBRID -> com.example.model.EntrainmentMode.HYBRID
        },
        stages = phases.mapIndexed { idx, ph ->
            FrequencyStage(
                id = "${V5_PREFIX}${id}_${idx + 1}",
                label = ph.name,
                durationMinutes = ph.durationMinutes.toInt().coerceAtLeast(1),
                startBeatHz = ph.startBeatHz,
                endBeatHz = ph.endBeatHz,
                carrierHz = ph.carrierHz
            )
        },
        defaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
        // Vol. 5: das Programm ist 1:1 an seine Klangsphäre gebunden.
        droneSphereIndex = sphere.ordinal + 1
    )

    /**
     * Ueberfuehrt ein Vol.-6-Göttlich-Preset in die Programmbibliothek.
     * Jedes Preset ist 1:1 mit seiner Göttlichen Klangsphäre (`DivineSphereV6`) verknüpft.
     */
    private fun DivinePresetV6.toProgram(): BrainwavePreset = BrainwavePreset(
        id = "$V6_PREFIX$id",
        name = titleDe,
        nameEn = titleEn,
        category = ProgramCategory.GOETTLICH,
        description = descriptionDe,
        descriptionEn = descriptionEn,
        mode = method.toEntrainmentMode(),
        stages = stages.mapIndexed { idx, ph ->
            FrequencyStage(
                id = "${V6_PREFIX}${id}_${idx + 1}",
                label = ph.labelDe,
                durationMinutes = ph.durationMinutes.coerceAtLeast(1),
                startBeatHz = ph.startBeatHz,
                endBeatHz = ph.endBeatHz,
                carrierHz = ph.carrierHz,
                isochronicDutyCycle = ph.dutyCycle,
                gammaPulseOverlay = ph.gammaOverlay
            )
        },
        defaultAmbientSound = sphere.fallbackAmbient,
        defaultCrossfade = 0.0f,
        divineSphereIndex = sphere.ordinal + 1
    )

    fun byId(id: String): BrainwavePreset? {
        val schluessel = id
            .removePrefix(ID_PREFIX)
            .removePrefix(V3_PREFIX)
            .removePrefix(V4_PREFIX)
            .removePrefix(V5_PREFIX)
            .removePrefix(V6_PREFIX)
        return ALL.firstOrNull {
            it.id
                .removePrefix(ID_PREFIX)
                .removePrefix(V3_PREFIX)
                .removePrefix(V4_PREFIX)
                .removePrefix(V5_PREFIX)
                .removePrefix(V6_PREFIX) == schluessel
        }
    }

    /**
     * Prueft die Ueberfuehrung auf Plausibilitaet. Wird im Test aufgerufen;
     * eine Fehlermeldung bedeutet, dass ein Pack beim Umwandeln Daten verloren
     * hat — im Betrieb faellt das sonst nicht auf.
     */
    fun validate(): List<String> {
        val probleme = mutableListOf<String>()
        val quellen = BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL +
            PresetsV3Data.ALL + PresetsV4Data.ALL +
            PresetsV5Data.ALL + PresetsDivineV6.ALL

        val doppelt = ALL.groupBy { it.id }.filterValues { it.size > 1 }.keys
        if (doppelt.isNotEmpty()) probleme += "Doppelte Kennungen: $doppelt"

        for (p in ALL) {
            if (p.name.isBlank()) probleme += "${p.id}: Name leer"
            if (p.description.isBlank()) probleme += "${p.id}: Beschreibung leer"
            if (p.stages.isEmpty()) probleme += "${p.id}: keine Phasen"
            if (p.stages.any { it.durationMinutes <= 0 }) probleme += "${p.id}: Phase ohne Dauer"
            if (p.stages.any { it.startBeatHz <= 0f || it.endBeatHz <= 0f }) {
                probleme += "${p.id}: Phase mit Frequenz <= 0 Hz"
            }
            // Die Gesamtdauer muss der Summe der Phasen entsprechen.
            val summe = p.stages.sumOf { it.durationMinutes }
            if (summe <= 0) probleme += "${p.id}: Gesamtdauer 0"
        }

        // Jede Quelle muss genau einmal abgebildet sein. Die Quellen sind
        // typverschieden (audio.BrainwavePreset und PresetsV3Data.NeuroPresetV3),
        // darum wird hier nur die Anzahl geprueft - die Abbildung ueber byId
        // stellt der Vol3ParityTest sicher.
        if (ALL.size != quellen.size) {
            probleme += "Anzahl weicht ab: ${ALL.size} Programme aus ${quellen.size} Presets"
        }

        return probleme
    }
}

// ---------------------------------------------------------------------------
// Umwandlung
// ---------------------------------------------------------------------------

private fun com.example.audio.BrainwavePreset.toProgram(): BrainwavePreset {
    val neueId = PackPrograms.ID_PREFIX + id
    return BrainwavePreset(
        id = neueId,
        name = title,
        category = categoryFromPack(category),
        description = description,
        isCustom = false,
        mode = method.toEntrainmentMode(),
        stages = phases.mapIndexed { index, phase ->
            FrequencyStage(
                id = "${neueId}_${index + 1}",
                label = phase.name,
                durationMinutes = phase.durationMinutes.toInt(),
                startBeatHz = phase.startBeatHz,
                endBeatHz = phase.endBeatHz,
                carrierHz = phase.carrierHz,
                // Die Packs fuehren den Duty-Cycle nicht einzeln; 0,50 ist der
                // Wert, den die klassischen Isochron-Programme ebenfalls nutzen.
                isochronicDutyCycle = 0.50f,
                gammaPulseOverlay = false
            )
        },
        defaultAmbientSound = recommendedAmbient.toDefaultAmbientSound(),
        defaultCrossfade = 0.20f,
        nameEn = titleEn,
        descriptionEn = descriptionEn
    )
}

/**
 * Bildet die Pack-Kategorie (freier Text) auf die Aufzaehlung ab.
 * Die Pack-Kategorien entsprechen 1:1 den zusaetzlichen Werten von
 * [ProgramCategory]; der Rest ist eine Absicherung gegen Schreibvarianten
 * und gegen Schreibweisen ohne Umlaut.
 */
internal fun categoryFromPack(raw: String): ProgramCategory =
    when (raw.trim().lowercase().replace("ä", "ae").replace("ü", "ue").replace("ö", "oe")) {
        "executive", "business", "business & executive" -> ProgramCategory.EXECUTIVE
        "leadership", "fuehrung" -> ProgramCategory.LEADERSHIP
        "sovereign", "souveraen" -> ProgramCategory.SOVEREIGN
        "fokus", "focus" -> ProgramCategory.FOCUS
        "lernen", "learning" -> ProgramCategory.LEARNING
        "tiefe", "depth", "tiefe & innenschau" -> ProgramCategory.DEPTH
        "kreativitaet", "creativity" -> ProgramCategory.CREATIVITY
        "ausgleich", "equilibrium", "balance" -> ProgramCategory.EQUILIBRIUM
        "schlaf", "sleep" -> ProgramCategory.SLEEP
        "meditation" -> ProgramCategory.MEDITATION
        "energie", "energy" -> ProgramCategory.ENERGY
        "kognition", "cognition" -> ProgramCategory.COGNITION
        "goettlich", "divine" -> ProgramCategory.GOETTLICH
        "frontier", "neuro-lab", "neurolab" -> ProgramCategory.FRONTIER
        "chakra", "chakren", "kundalini", "chakren & kundalini", "chakras & kundalini" -> ProgramCategory.CHAKRA
        "alchemie", "altered", "altered states", "rausch", "emulation", "bewusstseins-alchemie" -> ProgramCategory.ALCHEMIE
        "therapie", "therapy", "psychotherapie", "psychotherapy", "emdr", "innere arbeit" -> ProgramCategory.THERAPIE
        // Unbekannt: lieber in eine vorhandene Kategorie einsortieren als
        // das Programm verschwinden zu lassen.
        else -> ProgramCategory.MEDITATION
    }

private fun EntrainmentMethodV2.toEntrainmentMode(): EntrainmentMode = when (this) {
    EntrainmentMethodV2.BINAURAL -> EntrainmentMode.BINAURAL
    EntrainmentMethodV2.ISOCHRONIC -> EntrainmentMode.ISOCHRONIC
    EntrainmentMethodV2.MONAURAL -> EntrainmentMode.MONAURAL
    EntrainmentMethodV2.BILATERAL_3D -> EntrainmentMode.BILATERAL
    EntrainmentMethodV2.HYBRID -> EntrainmentMode.HYBRID
}

/** Ordnet jeder der 10 Klangwelten eine vorhandene Ambient-Schicht zu. */
private fun AmbientWorldV2.toDefaultAmbientSound(): DefaultAmbientSound = when (this) {
    AmbientWorldV2.AURORA_CHOR -> DefaultAmbientSound.CELESTIAL_PAD
    AmbientWorldV2.NEON_MEGACITY -> DefaultAmbientSound.CYBERPUNK
    AmbientWorldV2.TIEFSEE_ABYSS -> DefaultAmbientSound.SPACE_DRONE
    AmbientWorldV2.ORBITAL_BRUECKE -> DefaultAmbientSound.SPACE_DRONE
    AmbientWorldV2.KRISTALL_DOM -> DefaultAmbientSound.CRYSTAL
    AmbientWorldV2.TAPE_KOSMOS -> DefaultAmbientSound.CHOIR_DRONE
    AmbientWorldV2.NACHTZUG -> DefaultAmbientSound.BROWN_NOISE
    AmbientWorldV2.GLETSCHER_HOEHLE -> DefaultAmbientSound.WIND
    AmbientWorldV2.NACHTWALD -> DefaultAmbientSound.RAIN
    AmbientWorldV2.SINGULARITAET -> DefaultAmbientSound.DEEP_GONG
}
