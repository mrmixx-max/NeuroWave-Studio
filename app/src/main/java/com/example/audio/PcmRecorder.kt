package com.example.audio

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Aufnahmeformate fuer den Export.
 *
 * Hinweis zu MP3: Android bringt von Haus aus keinen MP3-*Encoder* mit
 * (MediaCodec kann MP3 nur dekodieren). Verlustbehaftet steht daher AAC im
 * M4A-Container zur Verfuegung - bei gleicher Bitrate qualitativ besser als
 * MP3. MP3 liesse sich nur durch Einbinden von LAME per NDK nachruesten.
 */
enum class RecordFormat(val ext: String) {
    WAV("wav"),
    M4A("m4a");

    fun label(): String = when (this) {
        WAV -> "WAV (16 Bit, verlustfrei)"
        M4A -> "M4A / AAC (192 kbit/s)"
    }

    fun labelEn(): String = when (this) {
        WAV -> "WAV (16-bit, lossless)"
        M4A -> "M4A / AAC (192 kbit/s)"
    }
}

/**
 * Stromende Aufnahme der fertig gemischten PCM-Ausgabe.
 *
 * Der Audio-Thread kopiert die Samples nur in einen vorab reservierten Puffer
 * und uebergibt ihn ueber eine Warteschlange an einen eigenen Schreiber-Thread.
 * Im Audio-Thread entstehen dadurch **keine Allokationen** und **keine
 * blockierende Datei-E/A** - die Wiedergabe bleibt glitchfrei.
 */
class PcmRecorder private constructor(
    val file: File,
    val format: RecordFormat,
    private val sampleRate: Int,
    private val channels: Int,
    private val chunkSamples: Int
) {
    private val running = AtomicBoolean(true)
    private val queue = ArrayBlockingQueue<ShortArray>(24)
    private val pool = ArrayBlockingQueue<ShortArray>(24)
    private val framesWritten = AtomicLong(0)
    private val droppedChunks = AtomicLong(0)

    @Volatile
    private var failure: String? = null

    private val worker: Thread = Thread({ writerLoop() }, "NeuroWave-Recorder").apply {
        isDaemon = true
        start()
    }

    init {
        repeat(24) { pool.offer(ShortArray(chunkSamples)) }
    }

    /** Vom Audio-Thread aufgerufen - niemals blockierend. */
    fun write(pcm: ShortArray, offset: Int, count: Int) {
        if (!running.get() || count > chunkSamples) return
        val buf = pool.poll()
        if (buf == null) {
            droppedChunks.incrementAndGet()
            return
        }
        System.arraycopy(pcm, offset, buf, 0, count)
        if (!queue.offer(buf)) {
            // Warteschlange voll: Puffer zurueckgeben, Chunk verwerfen
            pool.offer(buf)
            droppedChunks.incrementAndGet()
        }
    }

    /** Aufnahmedauer in Sekunden. */
    fun durationSeconds(): Double = framesWritten.get().toDouble() / sampleRate.toDouble()

    /** Anzahl verworfener Chunks (0 = fehlerfrei mitgeschrieben). */
    fun dropped(): Long = droppedChunks.get()

    fun error(): String? = failure

    /** Aufnahme beenden, Datei abschliessen und zurueckgeben. */
    fun stop(): File {
        running.set(false)
        worker.join(4000)
        return file
    }

    // ---------------------------------------------------------------- intern

    private fun writerLoop() {
        try {
            when (format) {
                RecordFormat.WAV -> writeWav()
                RecordFormat.M4A -> writeM4a()
            }
        } catch (t: Throwable) {
            failure = t.message ?: t.javaClass.simpleName
        }
    }

    private fun writeWav() {
        val header = wavHeader(0)
        BufferedOutputStream(FileOutputStream(file), 1 shl 16).use { out ->
            out.write(header)
            var dataBytes = 0L
            val bytes = ByteBuffer.allocate(chunkSamples * 2).order(ByteOrder.LITTLE_ENDIAN)
            while (running.get() || queue.isNotEmpty()) {
                val chunk = queue.poll(200, TimeUnit.MILLISECONDS) ?: continue
                bytes.clear()
                for (s in chunk) bytes.putShort(s)
                val n = chunk.size * 2
                out.write(bytes.array(), 0, n)
                dataBytes += n.toLong()
                framesWritten.addAndGet((chunk.size / channels).toLong())
                pool.offer(chunk)
            }
            out.flush()
            // Groessen im Header nachtragen
            patchWavHeader(header, dataBytes)
        }
    }

    private fun patchWavHeader(header: ByteArray, dataBytes: Long) {
        RandomAccessFile(file, "rw").use { raf ->
            raf.seek(0)
            raf.write(header)
            raf.seek(4)
            raf.write(intLe((36 + dataBytes).toInt()))
            raf.seek(40)
            raf.write(intLe(dataBytes.toInt()))
        }
    }

    private fun wavHeader(dataBytes: Long): ByteArray {
        val byteRate = sampleRate * channels * 2
        val blockAlign = channels * 2
        val h = ByteArray(44)
        val bb = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN)
        bb.put("RIFF".toByteArray(Charsets.US_ASCII))
        bb.putInt((36 + dataBytes).toInt())
        bb.put("WAVE".toByteArray(Charsets.US_ASCII))
        bb.put("fmt ".toByteArray(Charsets.US_ASCII))
        bb.putInt(16)
        bb.putShort(1)                                   // PCM
        bb.putShort(channels.toShort())
        bb.putInt(sampleRate)
        bb.putInt(byteRate)
        bb.putShort(blockAlign.toShort())
        bb.putShort(16)                                  // Bits pro Sample
        bb.put("data".toByteArray(Charsets.US_ASCII))
        bb.putInt(dataBytes.toInt())
        return h
    }

    private fun intLe(v: Int) = byteArrayOf(
        (v and 0xFF).toByte(),
        ((v shr 8) and 0xFF).toByte(),
        ((v shr 16) and 0xFF).toByte(),
        ((v shr 24) and 0xFF).toByte()
    )

    private fun writeM4a() {
        val mime = MediaFormat.MIMETYPE_AUDIO_AAC
        val fmt = MediaFormat.createAudioFormat(mime, sampleRate, channels).apply {
            setInteger(
                MediaFormat.KEY_AAC_PROFILE,
                MediaCodecInfo.CodecProfileLevel.AACObjectLC
            )
            setInteger(MediaFormat.KEY_BIT_RATE, 192_000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, chunkSamples * 2)
        }

        val codec = MediaCodec.createEncoderByType(mime)
        val muxer = MediaMuxer(file.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val info = MediaCodec.BufferInfo()
        val bytes = ByteBuffer.allocate(chunkSamples * 2).order(ByteOrder.LITTLE_ENDIAN)
        var trackIndex = -1
        var muxerStarted = false
        var ptsFrames = 0L

        try {
            codec.configure(fmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            while (running.get() || queue.isNotEmpty()) {
                val chunk = queue.poll(200, TimeUnit.MILLISECONDS)
                if (chunk != null) {
                    bytes.clear()
                    for (s in chunk) bytes.putShort(s)
                    val inIdx = codec.dequeueInputBuffer(20_000)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            inBuf.clear()
                            inBuf.put(bytes.array(), 0, chunk.size * 2)
                            val ptsUs = ptsFrames * 1_000_000L / sampleRate
                            codec.queueInputBuffer(inIdx, 0, chunk.size * 2, ptsUs, 0)
                            ptsFrames += (chunk.size / channels).toLong()
                            framesWritten.addAndGet((chunk.size / channels).toLong())
                        }
                    }
                    pool.offer(chunk)
                }

                // Ausgabe abholen
                while (true) {
                    val outIdx = codec.dequeueOutputBuffer(info, 0)
                    if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER) break
                    if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (!muxerStarted) {
                            trackIndex = muxer.addTrack(codec.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                        continue
                    }
                    if (outIdx < 0) continue
                    val outBuf = codec.getOutputBuffer(outIdx)
                    val isConfig =
                        info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
                    if (outBuf != null && !isConfig && info.size > 0 && muxerStarted) {
                        outBuf.position(info.offset)
                        outBuf.limit(info.offset + info.size)
                        muxer.writeSampleData(trackIndex, outBuf, info)
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                }
            }

            // End-of-Stream signalisieren und restliche Pakete abholen
            val eosIdx = codec.dequeueInputBuffer(20_000)
            if (eosIdx >= 0) {
                codec.queueInputBuffer(
                    eosIdx, 0, 0,
                    ptsFrames * 1_000_000L / sampleRate,
                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                )
            }
            var eos = false
            while (!eos) {
                val outIdx = codec.dequeueOutputBuffer(info, 20_000)
                if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (!muxerStarted) {
                        trackIndex = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                    continue
                }
                if (outIdx < 0) continue
                val outBuf = codec.getOutputBuffer(outIdx)
                val isConfig = info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
                if (outBuf != null && !isConfig && info.size > 0 && muxerStarted) {
                    outBuf.position(info.offset)
                    outBuf.limit(info.offset + info.size)
                    muxer.writeSampleData(trackIndex, outBuf, info)
                }
                if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) eos = true
                codec.releaseOutputBuffer(outIdx, false)
            }
        } finally {
            try {
                codec.stop()
            } catch (_: Throwable) {
            }
            try {
                codec.release()
            } catch (_: Throwable) {
            }
            if (muxerStarted) {
                try {
                    muxer.stop()
                } catch (_: Throwable) {
                }
            }
            try {
                muxer.release()
            } catch (_: Throwable) {
            }
        }
    }

    companion object {
        /** Standard-Ausgabeordner: /storage/emulated/0/Music/NeuroWave */
        fun defaultDir(): File =
            File(android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_MUSIC
            ), "NeuroWave")

        /**
         * Startet eine Aufnahme. [chunkSamples] ist die Anzahl der Shorts pro
         * Schreibaufruf (Frames x Kanalzahl), wie sie der Audio-Thread liefert.
         */
        fun start(
            dir: File,
            baseName: String,
            format: RecordFormat,
            sampleRate: Int,
            channels: Int,
            chunkSamples: Int
        ): PcmRecorder {
            if (!dir.exists()) dir.mkdirs()
            val file = uniqueFile(dir, baseName, format.ext)
            return PcmRecorder(file, format, sampleRate, channels, chunkSamples)
        }

        private fun uniqueFile(dir: File, base: String, ext: String): File {
            val stamp = java.text.SimpleDateFormat("yyyy-MM-dd HH-mm-ss", java.util.Locale.GERMANY)
                .format(java.util.Date())
            var f = File(dir, "$base $stamp.$ext")
            var n = 2
            while (f.exists()) {
                f = File(dir, "$base $stamp ($n).$ext")
                n++
            }
            return f
        }
    }
}
