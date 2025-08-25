# AI Recipe Finder

A modern Android app that uses OpenAI's GPT-4 to generate recipes based on user queries, built with MVVM architecture and Jetpack Compose.

## Features

- **🎯 Recipe Search**: Search for recipes using natural language queries
- **📱 Modern UI**: Beautiful Material Design 3 interface with Jetpack Compose
- **🏗️ MVVM Architecture**: Clean separation of concerns with ViewModels and Repositories
- **📄 Recipe Details**: View detailed recipe information including ingredients and instructions
- **🔄 Navigation**: Smooth navigation between recipe list and detail views
- **⚡ Real-time**: Instant recipe generation using OpenAI's API

## Architecture

The app follows the MVVM (Model-View-ViewModel) architecture pattern:

- **Data Layer**: `RecipeRepository` and `OpenAiClient` for API communication
- **Domain Layer**: `Recipe` data models with JSON serialization
- **Presentation Layer**: `RecipeViewModel` and Compose UI components
- **Navigation**: Jetpack Navigation Compose for screen transitions

## Setup Instructions

### 1. Get an OpenAI API Key
1. Go to [OpenAI Platform](https://platform.openai.com/)
2. Sign up or log in to your account
3. Navigate to API Keys section
4. Create a new API key
5. Copy the API key

### 2. Configure the API Key
1. Open `gradle.properties` file in the root directory
2. Replace the placeholder with your actual OpenAI API key:
   ```
   OPENAI_API_KEY=sk-your-actual-api-key-here
   ```

### 3. Build and Run
1. Make sure you have Java JDK 11 or higher installed
2. Set JAVA_HOME environment variable
3. Run the app on an Android device or emulator

## How to Use

1. **Search for Recipes**: Enter a query like "chicken pasta" or "vegetarian curry"
2. **Browse Results**: View the list of 5 generated recipes with titles and descriptions
3. **Get More Options**: If you don't like the current recipes, tap "I don't like these - Show me different recipes" to generate 5 new recipes
4. **View Details**: Tap on any recipe to see full details including ingredients and instructions
5. **Navigate Back**: Use the back button to return to the recipe list

## Project Structure

```
app/src/main/java/com/example/ai_recipe_finder/
├── data/
│   ├── ai/OpenAiClient.kt          # OpenAI API client
│   ├── model/Recipe.kt             # Data models
│   └── repository/RecipeRepository.kt # Data repository
├── ui/
│   ├── navigation/RecipeNavigation.kt # Navigation setup
│   ├── screen/
│   │   ├── RecipeListScreen.kt     # Recipe list UI
│   │   └── RecipeDetailScreen.kt   # Recipe detail UI
│   └── viewmodel/RecipeViewModel.kt # ViewModel for state management
└── MainActivity.kt                 # Main activity with app setup
```

## Dependencies

- **Jetpack Compose**: Modern UI toolkit
- **Navigation Compose**: Navigation between screens
- **ViewModel**: State management and lifecycle awareness
- **Kotlinx Serialization**: JSON parsing
- **OkHttp**: HTTP client for API calls
- **Coroutines**: Asynchronous programming

## Troubleshooting

### Common Issues:

1. **"Please set your OpenAI API key"**
   - Make sure you've added your API key to `gradle.properties`
   - Rebuild the project after adding the key

2. **Network errors**
   - Check your internet connection
   - Verify the API key is valid
   - Check if you have sufficient API credits

3. **Build errors**
   - Ensure Java JDK is installed and JAVA_HOME is set
   - Clean and rebuild the project

## API Response Format

The app expects recipes in the following JSON format:
```json
{
  "recipes": [
    {
      "id": "unique-id",
      "title": "Recipe Title",
      "description": "Recipe description",
      "imageUrl": "optional-image-url",
      "servings": 4,
      "prepMinutes": 15,
      "cookMinutes": 30,
      "ingredients": [
        {
          "name": "Ingredient name",
          "amount": "2 cups"
        }
      ],
      "steps": [
        "Step 1 description",
        "Step 2 description"
      ]
    }
  ]
}
```
