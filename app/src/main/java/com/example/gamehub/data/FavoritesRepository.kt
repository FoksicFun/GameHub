package com.example.gamehub.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")

class FavoritesRepository(private val context: Context) {

    private val FAVORITES_KEY = stringSetPreferencesKey("favorite_game_ids")
    fun getFavoriteIds(): Flow<Set<Int>> {
        return context.dataStore.data.map { preferences ->
            preferences[FAVORITES_KEY]
                ?.map { it.toInt() }
                ?.toSet()
                ?: emptySet()
        }
    }
    suspend fun saveFavoriteIds(ids: Set<Int>) {
        context.dataStore.edit { preferences ->
            preferences[FAVORITES_KEY] = ids.map { it.toString() }.toSet()
        }
    }
}