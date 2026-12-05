package com.example

import com.example.data.PresetZip
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Test

class PresetZipTest {

    @Test
    fun dateinamenSindNummeriertUndBereinigt() {
        assertEquals("01_Fokus_Tief_Klar.json", PresetZip.entryNameFor(0, "Fokus: Tief/Klar"))
        assertEquals("10_programm.json", PresetZip.entryNameFor(9, "   "))
    }

    @Test
    fun langeNamenWerdenGekuerzt() {
        assertEquals("01_" + "a".repeat(48) + ".json", PresetZip.entryNameFor(0, "a".repeat(60)))
    }

    @Test
    fun jedesProgrammWirdEinEintragImZip() {
        val entries = listOf(
            "01_Eins.json" to """{"id":"a"}""",
            "02_Zwei.json" to """{"id":"b"}"""
        )
        val buffer = ByteArrayOutputStream()
        PresetZip.write(buffer, entries)

        val read = mutableListOf<Pair<String, String>>()
        ZipInputStream(ByteArrayInputStream(buffer.toByteArray())).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                read += entry.name to zip.readBytes().toString(Charsets.UTF_8)
            }
        }
        assertEquals(entries, read)
    }
}
