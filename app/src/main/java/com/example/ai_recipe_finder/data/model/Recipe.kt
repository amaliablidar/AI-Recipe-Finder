package com.example.ai_recipe_finder.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Recipe(
    val id: String,
    val title: String,
    val description: String? = null,
    val imageUrl: String? = null,
    val servings: Int? = null,
    val prepMinutes: Int? = null,
    val cookMinutes: Int? = null,
    val ingredients: List<Ingredient>,
    val steps: List<String>
)

@Serializable
data class Ingredient(
    val name: String,
    val amount: String? = null
)

@Serializable
data class RecipeResponse(
    val recipes: List<Recipe>
)
