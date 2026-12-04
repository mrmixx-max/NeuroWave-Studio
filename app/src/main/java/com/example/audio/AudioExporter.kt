package com.example.audio

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File

/**
 * Veroeffentlicht eine fertige Aufnahme im oeffentlichen Musik-Ordner.
 *
 * Ab Android 10 laeuft das ueber MediaStore und braucht **keine**
 * Berechtigung. Auf aelteren Geraeten wird direkt in
 * `Music/NeuroWave` geschrieben (dafuer greift WRITE_EXTERNAL_STORAGE mit
 * maxSdkVersion=28 aus dem Manifest). Schlaegt beides fehl, landet die Datei
 * im app-eigenen Verzeichnis, das immer beschreibbar ist.
 */
object AudioExporter {

    /** Zwischenordner fuer laufende Aufnahmen - immer ohne Berechtigung nutzbar. */
    fun workDir(context: Context): File =
        File(context.cacheDir, "rec").apply { mkdirs() }

    /**
     * Verschiebt [source] in die oeffentliche Musikbibliothek und liefert den
     * fuer den Nutzer sichtbaren Pfad zurueck.
     */
    fun publish(context: Context, source: File, format: RecordFormat): String {
        if (!source.exists()) return source.absolutePath
        val mime = if (format == RecordFormat.WAV) "audio/wav" else "audio/mp4"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { return publishViaMediaStore(context, source, mime) }
        }
        return publishToPublicDir(context, source)
    }

    private fun publishViaMediaStore(context: Context, source: File, mime: String): String {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, source.name)
            put(MediaStore.Audio.Media.MIME_TYPE, mime)
            put(
                MediaStore.Audio.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_MUSIC}/NeuroWave"
            )
            put(MediaStore.Audio.Media.IS_PENDING, 1)
        }

        val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
            ?: return publishToPublicDir(context, source)

        resolver.openOutputStream(uri)?.use { out ->
            source.inputStream().use { input -> input.copyTo(out, 1 shl 16) }
        } ?: return publishToPublicDir(context, source)

        values.clear()
        values.put(MediaStore.Audio.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)

        source.delete()
        return "Music/NeuroWave/${source.name}"
    }

    private fun publishToPublicDir(context: Context, source: File): String {
        val dir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
            "NeuroWave"
        )
        runCatching {
            dir.mkdirs()
            val dest = File(dir, source.name)
            source.inputStream().use { input ->
                dest.outputStream().use { out -> input.copyTo(out, 1 shl 16) }
            }
            source.delete()
            return dest.absolutePath
        }
        // Letzter Ausweg: app-eigener Ordner (immer beschreibbar)
        return runCatching {
            val priv = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), source.name)
            priv.parentFile?.mkdirs()
            source.inputStream().use { input ->
                priv.outputStream().use { out -> input.copyTo(out, 1 shl 16) }
            }
            source.delete()
            priv.absolutePath
        }.getOrElse { source.absolutePath }
    }

    /** Lesbare Groesse, z. B. "12,4 MB". */
    fun readableSize(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(java.util.Locale.GERMANY, "%.1f kB", kb)
        return String.format(java.util.Locale.GERMANY, "%.1f MB", kb / 1024.0)
    }
}
