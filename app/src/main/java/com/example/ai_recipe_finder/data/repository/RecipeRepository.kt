package com.example.ai_recipe_finder.data.repository

import com.example.ai_recipe_finder.data.ai.OpenAiClient
import com.example.ai_recipe_finder.data.model.Recipe
import com.example.ai_recipe_finder.data.model.RecipeResponse
import kotlinx.serialization.json.Json

class RecipeRepository(private val openAiClient: OpenAiClient) {
    
    private val json = Json { ignoreUnknownKeys = true }
    
    suspend fun searchRecipes(query: String, maxCount: Int = 5): List<Recipe> {
        try {
            val jsonResponse = openAiClient.fetchRecipesJson(query, maxCount)
            val recipeResponse = json.decodeFromString<RecipeResponse>(jsonResponse)
            return recipeResponse.recipes
        } catch (e: Exception) {
            throw Exception("Failed to parse recipes: ${e.message}")
        }
    }
}
