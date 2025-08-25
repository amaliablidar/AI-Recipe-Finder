package com.example.ai_recipe_finder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai_recipe_finder.data.ai.OpenAiClient
import com.example.ai_recipe_finder.data.model.Recipe
import com.example.ai_recipe_finder.data.repository.FavoritesRepository
import com.example.ai_recipe_finder.data.repository.RecipeRepository
import com.example.ai_recipe_finder.ui.navigation.RecipeNavigation
import com.example.ai_recipe_finder.ui.theme.AIRecipeFinderTheme
import com.example.ai_recipe_finder.ui.viewmodel.RecipeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIRecipeFinderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RecipeApp()
                }
            }
        }
    }
}

@Composable
fun RecipeApp() {
    // Dependency injection
    val context = LocalContext.current
    val apiKey = BuildConfig.OPENAI_API_KEY
    val openAiClient = remember { OpenAiClient(apiKey) }
    val repository = remember { RecipeRepository(openAiClient) }
    val favoritesRepository = remember { FavoritesRepository(context) }
    
    // ViewModel
    val viewModel: RecipeViewModel = viewModel { 
        RecipeViewModel(repository, favoritesRepository) 
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // Navigation state
    var selectedRecipe by remember { mutableStateOf<Recipe?>(null) }
    
    RecipeNavigation(
        uiState = uiState,
        onSearchRecipes = { query -> viewModel.searchRecipes(query) },
        onRecipeClick = { recipe -> selectedRecipe = recipe },
        onBackClick = { selectedRecipe = null },
        onGenerateNewRecipes = { viewModel.generateNewRecipes() },
        onFavoriteToggle = { recipe -> viewModel.handleFavoriteToggle(recipe) },
        onUnfavorite = { recipe -> viewModel.removeFromFavorites(recipe.id) },
        onTabSelected = { tabIndex -> viewModel.setSelectedTab(tabIndex) },
        selectedRecipe = selectedRecipe
    )
}