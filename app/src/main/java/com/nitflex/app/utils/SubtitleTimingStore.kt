package com.nitflex.app.utils

import android.content.Context
import androidx.core.content.edit
import com.nitflex.app.NitflexApp
import com.nitflex.app.models.Video

/**
 * Persistent, per-title subtitle timing offset (in milliseconds).
 *
 * Downloaded/local subtitles are often slightly early or late. The user can nudge the timing
 * from the player's subtitle settings; the chosen offset is saved per movie/show so the same
 * title doesn't have to be re-adjusted next time. Mirrors [SubtitleTitleStore]'s key scheme
 * ("movie:$id" / "tvshow:$id") but uses its own SharedPreferences file.
 *
 * A positive offset shifts subtitles later (they appear further into the video); a negative
 * offset shifts them earlier.
 */
object SubtitleTimingStore {

    private const val PREFS_NAME = "subtitle_timing_offsets"

    /** Hard bounds for the stored offset so a bad value can't make a subtitle unusable. */
    const val MAX_OFFSET_MS = 20_000
    const val MIN_OFFSET_MS = -20_000

    private val prefs by lazy {
        NitflexApp.instance.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun keyFor(videoType: Video.Type): String = when (videoType) {
        is Video.Type.Movie -> keyForMovie(videoType.id)
        is Video.Type.Episode -> keyForTvShow(videoType.tvShow.id)
    }

    fun keyForMovie(id: String): String = "movie:$id"

    fun keyForTvShow(id: String): String = "tvshow:$id"

    /** The saved offset in ms for this key, or 0 when none is set. */
    fun get(key: String): Int = prefs.getInt(key, 0).coerceIn(MIN_OFFSET_MS, MAX_OFFSET_MS)

    fun set(key: String, offsetMs: Int) {
        val clamped = offsetMs.coerceIn(MIN_OFFSET_MS, MAX_OFFSET_MS)
        if (clamped == 0) {
            clear(key)
        } else {
            prefs.edit { putInt(key, clamped) }
        }
    }

    fun clear(key: String) {
        prefs.edit { remove(key) }
    }

    /** All keys with a saved offset (used by the cache-clear by-title picker). */
    fun allKeys(): Set<String> = prefs.all.keys.toSet()

    fun clearAll() {
        prefs.edit { clear() }
    }
}
