package com.example.gamehub.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object FavoritesManager {
    var favoriteGameIds by mutableStateOf<Set<Int>>(emptySet())
        private set

    private var repository: FavoritesRepository? = null
    private var scope: CoroutineScope? = null

    fun init(repository: FavoritesRepository, scope: CoroutineScope) {
        this.repository = repository
        this.scope = scope

        scope.launch {
            repository.getFavoriteIds().collect { ids ->
                favoriteGameIds = ids
            }
        }
    }

    fun isFavorite(gameId: Int): Boolean {
        return favoriteGameIds.contains(gameId)
    }

    fun toggleFavorite(gameId: Int) {
        favoriteGameIds = if (isFavorite(gameId)) {
            favoriteGameIds - gameId
        } else {
            favoriteGameIds + gameId
        }
        saveToDataStore()
    }

    fun addToFavorite(gameId: Int) {
        if (!isFavorite(gameId)) {
            favoriteGameIds = favoriteGameIds + gameId
            saveToDataStore()
        }
    }

    fun removeFromFavorite(gameId: Int) {
        favoriteGameIds = favoriteGameIds - gameId
        saveToDataStore()
    }

    fun getFavoriteGames(): List<Game> {
        return GameRepository.games.filter { it.id in favoriteGameIds }
    }

    private fun saveToDataStore() {
        scope?.launch {
            repository?.saveFavoriteIds(favoriteGameIds)
        }
    }
}