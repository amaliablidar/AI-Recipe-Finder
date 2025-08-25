package com.example.ai_recipe_finder.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.ai_recipe_finder.data.model.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class FavoritesRepository(context: Context) {
    
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        "favorites_prefs",
        Context.MODE_PRIVATE
    )
    
    private val json = Json { ignoreUnknownKeys = true }
    
    suspend fun getFavorites(): List<Recipe> = withContext(Dispatchers.IO) {
        val favoritesJson = sharedPreferences.getString("favorites", "[]")
        try {
            json.decodeFromString<List<Recipe>>(favoritesJson ?: "[]")
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun addToFavorites(recipe: Recipe) = withContext(Dispatchers.IO) {
        val currentFavorites = getFavorites().toMutableList()
        if (!currentFavorites.any { it.id == recipe.id }) {
            currentFavorites.add(recipe)
            saveFavorites(currentFavorites)
        }
    }
    
    suspend fun removeFromFavorites(recipeId: String) = withContext(Dispatchers.IO) {
        val currentFavorites = getFavorites().toMutableList()
        currentFavorites.removeAll { it.id == recipeId }
        saveFavorites(currentFavorites)
    }
    
    suspend fun isFavorite(recipeId: String): Boolean = withContext(Dispatchers.IO) {
        getFavorites().any { it.id == recipeId }
    }
    
    private fun saveFavorites(favorites: List<Recipe>) {
        val favoritesJson = json.encodeToString(favorites)
        sharedPreferences.edit().putString("favorites", favoritesJson).apply()
    }
}
