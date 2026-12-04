package com.example.audio

import com.example.model.Lang

/**
 * Sprachabhängige Anzeige der Expansion-Pack-Daten.
 *
 * Die Presets tragen beide Fassungen direkt im Datenmodell ([BrainwavePreset]
 * mit `titleEn`, `taglineEn`, `descriptionEn`). Diese Erweiterungen wählen die
 * passende aus und fallen auf Deutsch zurück, wenn eine Übersetzung fehlt —
 * so verschwindet nie ein Titel, nur weil er noch nicht übertragen wurde.
 *
 * **Namensgebung:** Alle Funktionen enden auf `For`, weil `title`, `tagline`,
 * `description` und `label` bereits als Eigenschaft bzw. Methode existieren.
 * Ein `preset.title(lang)` würde Kotlin als Eigenschaftszugriff mit Aufruf
 * lesen und scheitern.
 */

/** Titel in der gewählten Sprache. */
fun BrainwavePreset.titleFor(lang: Lang): String =
    if (lang.isEnglish && titleEn.isNotBlank()) titleEn else title

/** Kurztext in der gewählten Sprache. */
fun BrainwavePreset.taglineFor(lang: Lang): String =
    if (lang.isEnglish && taglineEn.isNotBlank()) taglineEn else tagline

/** Beschreibung in der gewählten Sprache. */
fun BrainwavePreset.descriptionFor(lang: Lang): String =
    if (lang.isEnglish && descriptionEn.isNotBlank()) descriptionEn else description

/** Methode in der gewählten Sprache. */
fun EntrainmentMethodV2.labelFor(lang: Lang): String = label(lang.isEnglish)

/** Trägerwelle in der gewählten Sprache. */
fun CarrierWaveV2.labelFor(lang: Lang): String = label(lang.isEnglish)

/** Klangwelt in der gewählten Sprache. */
fun AmbientWorldV2.labelFor(lang: Lang): String = label(lang.isEnglish)
