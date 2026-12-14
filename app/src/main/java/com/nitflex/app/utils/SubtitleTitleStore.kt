package com.nitflex.app.utils

import android.content.Context
import androidx.core.content.edit
import com.nitflex.app.NitflexApp
import com.nitflex.app.models.Video

/**
 * Persistent, per-title override for the title used when searching subtitle sources.
 *
 * Some titles (special characters, localized/anime names) don't match OpenSubtitles / SubDL,
 * so the user can set a custom search title on the movie/show page. It is keyed by the
 * movie or show id and saved to SharedPreferences, so it survives app restarts and is shared
 * between the detail page (where it's set) and the player (where it's used).
 */
object SubtitleTitleStore {

    private const val PREFS_NAME = "subtitle_search_titles"

    private val prefs by lazy {
        NitflexApp.instance.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun keyFor(videoType: Video.Type): String = when (videoType) {
        is Video.Type.Movie -> keyForMovie(videoType.id)
        is Video.Type.Episode -> keyForTvShow(videoType.tvShow.id)
    }

    fun keyForMovie(id: String): String = "movie:$id"

    fun keyForTvShow(id: String): String = "tvshow:$id"

    /** The saved custom title for this key, or null if the user hasn't set one. */
    fun get(key: String): String? =
        prefs.getString(key, null)?.trim()?.takeIf { it.isNotBlank() }

    fun set(key: String, title: String) {
        val clean = title.trim()
        if (clean.isBlank()) {
            clear(key)
        } else {
            prefs.edit { putString(key, clean) }
        }
    }

    fun clear(key: String) {
        prefs.edit { remove(key) }
    }

    /** All keys with a saved override (used by the cache-clear by-title picker). */
    fun allKeys(): Set<String> = prefs.all.keys.toSet()

    fun clearAll() {
        prefs.edit { clear() }
    }
}
