package com.nitflex.app.utils

import com.nitflex.app.NitflexApp
import java.io.File

/**
 * Persistent storage for downloaded subtitle files.
 *
 * Subtitles used to be written with [File.createTempFile], which on Android lands in the app
 * **cache** directory. The app clears the whole cache on memory pressure
 * ([com.nitflex.app.NitflexApp.onTrimMemory] -> [CacheUtils.clearAppCache]) and when it grows
 * past a threshold, so a subtitle could be deleted mid-playback. media3 then re-reads the
 * sidecar file on a seek and fails with "No such file or directory".
 *
 * Writing to [android.content.Context.getFilesDir] instead keeps subtitles out of everything
 * that clears the cache, so they survive for the whole playback session. The directory is
 * emptied once at startup (see [init]) so files from previous sessions don't accumulate.
 */
object SubtitleStorage {

    private const val DIR_NAME = "subtitles"

    // Resolved lazily from the application context, so it is always files/subtitles and never
    // the cache dir — even if init() was never called.
    private val dir: File by lazy {
        File(NitflexApp.instance.filesDir, DIR_NAME).apply { mkdirs() }
    }

    /** Clears last session's subtitle files. Safe to call once at app startup. */
    fun init() {
        runCatching { dir.listFiles()?.forEach { it.delete() } }
    }

    /** Deletes all stored subtitle files right now (used by the manual cache-clear screen). */
    fun clearAll() = init()

    /** Total size in bytes of the stored subtitle files. */
    fun dirSize(): Long = runCatching {
        dir.listFiles()?.sumOf { if (it.isFile) it.length() else 0L } ?: 0L
    }.getOrDefault(0L)

    /**
     * A fresh, uniquely-named file for a subtitle. The original name is kept (sanitised) so the
     * extension survives for mime-type detection.
     */
    fun newFile(name: String?): File {
        dir.mkdirs()
        val safe = name
            ?.substringAfterLast('/')
            ?.substringAfterLast('\\')
            ?.takeIf { it.isNotBlank() }
            ?: "subtitle"
        return File(dir, "${System.nanoTime()}-$safe")
    }
}
