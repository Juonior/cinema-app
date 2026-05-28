package com.example.cinema_app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.favoritesDataStore: DataStore<Preferences> by preferencesDataStore(name = "cinepass_favorites")

/** Stores favorite movie ids locally in a Preferences DataStore. */
class FavoritesLocalDataSource(private val context: Context) {

    private val key = stringSetPreferencesKey("movie_ids")

    val favoriteIds: Flow<Set<String>> = context.favoritesDataStore.data.map { it[key] ?: emptySet() }

    suspend fun toggle(movieId: String) {
        context.favoritesDataStore.edit { prefs ->
            val current = prefs[key]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(movieId)) current.remove(movieId)
            prefs[key] = current
        }
    }
}
