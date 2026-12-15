package com.nitflex.app.utils

import android.content.Context
import androidx.core.content.edit
import com.nitflex.app.NitflexApp

/**
 * Manual, user-curated "Finished" list for My List.
 *
 * Unlike the watchlist/continue-watching rows (which are derived from the database), the
 * Finished row is explicitly managed by the user via the long-press menu ("Add to Finished"
 * / "Remove from Finished"). Membership is stored in SharedPreferences — one [Set] of entries
 * per provider (keyed by the provider name) — so it survives app restarts without a Room
 * schema migration. Each entry is formatted "movie:<id>" or "tvshow:<id>".
 */
object FinishedStore {

    private const val PREFS_NAME = "finished_items"

    private val prefs by lazy {
        NitflexApp.instance.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun movieEntry(id: String): String = "movie:$id"

    fun tvShowEntry(id: String): String = "tvshow:$id"

    /** All Finished entries for the given provider. */
    fun entries(provider: String): Set<String> =
        prefs.getStringSet(provider, emptySet())?.toSet() ?: emptySet()

    fun contains(provider: String, entry: String): Boolean =
        entries(provider).contains(entry)

    fun add(provider: String, entry: String) {
        // getStringSet's returned set must not be mutated in place; work on a copy.
        val updated = entries(provider).toMutableSet().apply { add(entry) }
        prefs.edit { putStringSet(provider, updated) }
    }

    fun remove(provider: String, entry: String) {
        val updated = entries(provider).toMutableSet().apply { remove(entry) }
        prefs.edit { putStringSet(provider, updated) }
    }
}
