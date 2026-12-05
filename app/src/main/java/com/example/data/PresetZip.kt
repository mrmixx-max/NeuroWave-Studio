package com.example.data

import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Batch-Export als ZIP: jedes Programm wird als eigene JSON-Datei abgelegt.
 * Ohne Android-Abhängigkeiten, daher direkt auf dem JVM testbar.
 */
object PresetZip {

    private const val MAX_NAME_LENGTH = 48
    private val unsafeRuns = Regex("[^\\p{L}\\p{N}-]+")

    /**
     * Dateiname im ZIP: laufende Nummer (macht die Namen eindeutig) plus bereinigter Programmname.
     * Beispiel: Index 0, "Fokus: Tief/Klar" ergibt "01_Fokus_Tief_Klar.json".
     */
    fun entryNameFor(index: Int, programName: String): String {
        val safe = programName
            .replace(unsafeRuns, "_")
            .trim('_')
            .take(MAX_NAME_LENGTH)
            .ifBlank { "programm" }
        return "%02d_%s.json".format(index + 1, safe)
    }

    /** Schreibt die Einträge (Dateiname, JSON-Inhalt) als ZIP nach [out] und schließt den Stream. */
    fun write(out: OutputStream, entries: List<Pair<String, String>>) {
        ZipOutputStream(out).use { zip ->
            entries.forEach { (name, json) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(json.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
    }
}
