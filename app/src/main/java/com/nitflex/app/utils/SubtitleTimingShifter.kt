package com.nitflex.app.utils

import java.io.File

/**
 * Shifts every timestamp in an SRT or WebVTT subtitle file by a fixed offset, writing the result
 * to a new file in [SubtitleStorage]. Used to apply the per-title timing offset
 * ([SubtitleTimingStore]) chosen by the user in the player.
 *
 * The file is read and written as ISO-8859-1 (Latin-1), a lossless 1:1 byte<->char mapping, so
 * the original bytes are preserved exactly whatever the subtitle's real text encoding is — only
 * the timestamps (always ASCII) are rewritten. The original file's extension is kept so
 * [String.toSubtitleMimeType] still resolves the right mime type.
 */
object SubtitleTimingShifter {

    // Matches SRT ("00:01:02,500") and WebVTT ("00:01:02.500" or "01:02.500") timestamps.
    // Hours are optional (WebVTT allows MM:SS.mmm); the matched separator (',' or '.') is kept.
    private val TIMESTAMP = Regex("""(?:(\d+):)?(\d{1,2}):(\d{2})([,.])(\d{3})""")

    /**
     * Returns a new subtitle file with all timestamps shifted by [offsetMs], or [original] itself
     * when [offsetMs] is 0 or the file can't be read. Timestamps are clamped to >= 0.
     */
    fun shift(original: File, offsetMs: Int): File {
        if (offsetMs == 0) return original

        val content = runCatching { original.readText(Charsets.ISO_8859_1) }.getOrNull()
            ?: return original

        val shifted = TIMESTAMP.replace(content) { match ->
            val (hours, minutes, seconds, separator, millis) = match.destructured
            val totalMs =
                (hours.ifEmpty { "0" }.toLong() * 3_600_000L) +
                    (minutes.toLong() * 60_000L) +
                    (seconds.toLong() * 1_000L) +
                    millis.toLong() +
                    offsetMs.toLong()
            val clamped = totalMs.coerceAtLeast(0L)

            val h = clamped / 3_600_000L
            val m = (clamped % 3_600_000L) / 60_000L
            val s = (clamped % 60_000L) / 1_000L
            val ms = clamped % 1_000L
            "%02d:%02d:%02d%s%03d".format(h, m, s, separator, ms)
        }

        return runCatching {
            SubtitleStorage.newFile(original.name).apply {
                writeText(shifted, Charsets.ISO_8859_1)
            }
        }.getOrDefault(original)
    }
}
