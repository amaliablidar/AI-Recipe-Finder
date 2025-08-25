package com.example.ai_recipe_finder.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ai_recipe_finder.data.model.Recipe
import com.example.ai_recipe_finder.ui.screen.FavoritesScreen
import com.example.ai_recipe_finder.ui.screen.RecipeDetailScreen
import com.example.ai_recipe_finder.ui.screen.RecipeListScreen
import com.example.ai_recipe_finder.ui.screen.UnfavoriteDialog
import com.example.ai_recipe_finder.ui.viewmodel.RecipeUiState

sealed class Screen(val route: String) {
    object RecipeList : Screen("recipe_list")
    object Favorites : Screen("favorites")
    object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun createRoute(recipeId: String) = "recipe_detail/$recipeId"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeNavigation(
    uiState: RecipeUiState,
    onSearchRecipes: (String) -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    onBackClick: () -> Unit,
    onGenerateNewRecipes: () -> Unit,
    onFavoriteToggle: (Recipe) -> Unit,
    onUnfavorite: (Recipe) -> Unit,
    onTabSelected: (Int) -> Unit,
    selectedRecipe: Recipe?,
    navController: NavHostController = rememberNavController()
) {
    var showUnfavoriteDialog by remember { mutableStateOf<Recipe?>(null) }
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Recipes") },
                    label = { Text("Recipes") },
                    selected = uiState.selectedTab == 0,
                    onClick = {
                        onTabSelected(0)
                        navController.navigate(Screen.RecipeList.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                    label = { Text("Favorites") },
                    selected = uiState.selectedTab == 1,
                    onClick = {
                        onTabSelected(1)
                        navController.navigate(Screen.Favorites.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.RecipeList.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.RecipeList.route) {
                RecipeListScreen(
                    uiState = uiState,
                    onSearchRecipes = onSearchRecipes,
                    onRecipeClick = { recipe ->
                        onRecipeClick(recipe)
                        navController.navigate(Screen.RecipeDetail.createRoute(recipe.id))
                    },
                    onGenerateNewRecipes = onGenerateNewRecipes,
                    onFavoriteToggle = onFavoriteToggle
                )
            }
            
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    favorites = uiState.favorites,
                    onRecipeClick = { recipe ->
                        onRecipeClick(recipe)
                        navController.navigate(Screen.RecipeDetail.createRoute(recipe.id))
                    },
                    onUnfavorite = { recipe ->
                        showUnfavoriteDialog = recipe
                    }
                )
            }
            
            composable(Screen.RecipeDetail.route) {
                selectedRecipe?.let { recipe ->
                    RecipeDetailScreen(
                        recipe = recipe,
                        isFavorite = uiState.favoriteStatus[recipe.id] ?: false,
                        onBackClick = {
                            onBackClick()
                            navController.popBackStack()
                        },
                        onFavoriteToggle = onFavoriteToggle
                    )
                }
            }
        }
    }
    
    // Unfavorite confirmation dialog
    showUnfavoriteDialog?.let { recipe ->
        UnfavoriteDialog(
            recipe = recipe,
            onConfirm = {
                onUnfavorite(recipe)
                showUnfavoriteDialog = null
            },
            onDismiss = {
                showUnfavoriteDialog = null
            }
        )
    }
}
