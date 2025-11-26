package com.example.showcase.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")

@Singleton
class FavoritesStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val favoritesKey = stringPreferencesKey("favorite_ids")

    val favoriteIds: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            val favoriteString = preferences[favoritesKey] ?: ""
            if (favoriteString.isBlank()) {
                emptySet()
            } else {
                favoriteString.split(",").toSet()
            }
        }

    suspend fun addFavorite(itemId: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[favoritesKey] ?: ""
            val favoriteSet = if (currentFavorites.isBlank()) {
                setOf(itemId)
            } else {
                currentFavorites.split(",").toSet() + itemId
            }
            preferences[favoritesKey] = favoriteSet.joinToString(",")
        }
    }

    suspend fun removeFavorite(itemId: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[favoritesKey] ?: ""
            if (currentFavorites.isNotBlank()) {
                val favoriteSet = currentFavorites.split(",").toSet() - itemId
                preferences[favoritesKey] = favoriteSet.joinToString(",")
            }
        }
    }

    suspend fun toggleFavorite(itemId: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[favoritesKey] ?: ""
            val favoriteSet = if (currentFavorites.isBlank()) {
                emptySet()
            } else {
                currentFavorites.split(",").toSet()
            }
            
            val newFavoriteSet = if (itemId in favoriteSet) {
                favoriteSet - itemId
            } else {
                favoriteSet + itemId
            }
            
            preferences[favoritesKey] = newFavoriteSet.joinToString(",")
        }
    }
}



