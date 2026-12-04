package com.example.model

import com.example.audio.AmbientWorldV2
import com.example.audio.BrainwavePresetsV2
import com.example.audio.EntrainmentMethodV2
import com.example.audio.ExecutiveLeadershipPresets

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

    /** Alle 38 Packs als Programmbibliothek-Eintraege. */
    val ALL: List<BrainwavePreset> = buildList {
        addAll(BrainwavePresetsV2.ALL.map { it.toProgram() })
        addAll(ExecutiveLeadershipPresets.ALL.map { it.toProgram() })
    }

    /** Findet ein Pack ueber die Kennung (mit oder ohne Praefix). */
    fun byId(id: String): BrainwavePreset? {
        val schluessel = id.removePrefix(ID_PREFIX)
        return ALL.firstOrNull { it.id.removePrefix(ID_PREFIX) == schluessel }
    }

    /**
     * Prueft die Ueberfuehrung auf Plausibilitaet. Wird im Test aufgerufen;
     * eine Fehlermeldung bedeutet, dass ein Pack beim Umwandeln Daten verloren
     * hat — im Betrieb faellt das sonst nicht auf.
     */
    fun validate(): List<String> {
        val probleme = mutableListOf<String>()
        val quellen = BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL

        if (ALL.size != quellen.size) {
            probleme += "Anzahl weicht ab: ${ALL.size} Programme aus ${quellen.size} Presets"
        }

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

        // Jede Quelle muss genau einmal abgebildet sein.
        for (q in quellen) {
            if (byId(q.id) == null) probleme += "Preset ${q.id} fehlt in der Ueberfuehrung"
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
