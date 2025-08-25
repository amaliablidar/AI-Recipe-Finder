package com.example.ai_recipe_finder.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai_recipe_finder.data.model.Recipe
import com.example.ai_recipe_finder.data.repository.FavoritesRepository
import com.example.ai_recipe_finder.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RecipeUiState(
    val recipes: List<Recipe> = emptyList(),
    val favorites: List<Recipe> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedTab: Int = 0,
    val favoriteStatus: Map<String, Boolean> = emptyMap()
)

class RecipeViewModel(
    private val repository: RecipeRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(RecipeUiState())
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()
    
    init {
        loadFavorites()
    }
    
    fun searchRecipes(query: String) {
        if (query.isBlank()) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                searchQuery = query
            )
            
            try {
                val recipes = repository.searchRecipes(query)
                _uiState.value = _uiState.value.copy(
                    recipes = recipes,
                    isLoading = false
                )
                updateFavoriteStatus(recipes)
            } catch (e: Exception) {
                val errorMessage = when {
                    e.message?.contains("503") == true -> 
                        "OpenAI service is temporarily unavailable. Please try again in a moment."
                    e.message?.contains("429") == true -> 
                        "Rate limit exceeded. Please wait a moment before trying again."
                    e.message?.contains("network") == true || 
                    e.message?.contains("connect") == true -> 
                        "Network connection issue. Please check your internet connection and try again."
                    else -> e.message ?: "An unexpected error occurred. Please try again."
                }
                
                _uiState.value = _uiState.value.copy(
                    error = errorMessage,
                    isLoading = false
                )
            }
        }
    }
    
    fun addToFavorites(recipe: Recipe) {
        viewModelScope.launch {
            favoritesRepository.addToFavorites(recipe)
            loadFavorites()
            updateFavoriteStatus(_uiState.value.recipes)
        }
    }
    
    fun removeFromFavorites(recipeId: String) {
        viewModelScope.launch {
            favoritesRepository.removeFromFavorites(recipeId)
            loadFavorites()
            updateFavoriteStatus(_uiState.value.recipes)
        }
    }
    
    fun setSelectedTab(tabIndex: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tabIndex)
    }
    
    fun handleFavoriteToggle(recipe: Recipe) {
        viewModelScope.launch {
            val isCurrentlyFavorite = favoritesRepository.isFavorite(recipe.id)
            if (isCurrentlyFavorite) {
                removeFromFavorites(recipe.id)
            } else {
                addToFavorites(recipe)
            }
        }
    }
    
    private fun loadFavorites() {
        viewModelScope.launch {
            val favorites = favoritesRepository.getFavorites()
            _uiState.value = _uiState.value.copy(favorites = favorites)
        }
    }
    
    private suspend fun updateFavoriteStatus(recipes: List<Recipe>) {
        val favoriteStatus = mutableMapOf<String, Boolean>()
        recipes.forEach { recipe ->
            favoriteStatus[recipe.id] = favoritesRepository.isFavorite(recipe.id)
        }
        _uiState.value = _uiState.value.copy(favoriteStatus = favoriteStatus)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun clearRecipes() {
        _uiState.value = _uiState.value.copy(recipes = emptyList())
    }
    
    fun generateNewRecipes() {
        val currentQuery = _uiState.value.searchQuery
        if (currentQuery.isNotBlank()) {
            searchRecipes(currentQuery)
        }
    }
}
