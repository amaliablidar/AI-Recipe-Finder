// data/ai/OpenAiClient.kt
package com.example.ai_recipe_finder.data.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor

private const val OPENAI_BASE_URL = "https://api.openai.com/v1/chat/completions"
private val JSON_MEDIA = "application/json".toMediaType()

class OpenAiClient(private val apiKey: String) {

    private val json = Json { ignoreUnknownKeys = true }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(java.time.Duration.ofSeconds(20))  // default 10s → 20s
        .readTimeout(java.time.Duration.ofSeconds(75))     // default 10s → 75s
        .writeTimeout(java.time.Duration.ofSeconds(60))    // default 10s → 60s
        .callTimeout(java.time.Duration.ofSeconds(90))     // total call budget
        .retryOnConnectionFailure(true)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .addInterceptor { chain ->
            android.util.Log.d("OpenAiClient", "Using API key prefix: ${apiKey.take(8)}..., length=${apiKey.length}")
            chain.proceed(chain.request().newBuilder()
                .header("Accept", "application/json")
                .build())
        }
        .build()


    /**
     * Calls OpenAI Chat Completions with JSON Schema response_format and
     * returns the generated JSON string (the model's message content).
     */
    suspend fun fetchRecipesJson(userQuery: String, maxCount: Int = 5): String =
        withContext(Dispatchers.IO) {
            var lastException: Exception? = null
            val maxRetries = 3
            
            repeat(maxRetries) { attempt ->
                try {
                    // JSON Schema for expected output
                    val schema = """
                    {
                      "type": "object",
                      "properties": {
                        "recipes": {
                          "type": "array",
                          "items": {
                            "type": "object",
                            "properties": {
                              "id": { "type": "string" },
                              "title": { "type": "string" },
                              "description": { "type": "string" },
                              "imageUrl": { "type": "string" },
                              "servings": { "type": "integer" },
                              "prepMinutes": { "type": "integer" },
                              "cookMinutes": { "type": "integer" },
                              "ingredients": {
                                "type": "array",
                                "items": {
                                  "type": "object",
                                  "properties": {
                                    "name": { "type": "string" },
                                    "amount": { "type": "string" }
                                  },
                                  "required": ["name"]
                                }
                              },
                              "steps": { "type": "array", "items": { "type": "string" } }
                            },
                            "required": ["id","title","ingredients","steps"]
                          }
                        }
                      },
                      "required": ["recipes"]
                    }
                    """.trimIndent()

                    val sys = """
                        You are a concise recipe generator. Prefer common ingredients and metric units.
                        Return up to $maxCount diverse, cookable recipes. Keep summaries short.
                        Output ONLY JSON that conforms to the schema.
                    """.trimIndent()

                    // Chat Completions body with the correct response_format shape
                    val body = """
                    {
                      "model": "gpt-4o-mini",
                      "temperature": 0.6,
                      "max_tokens": 2000,
                      "response_format": {
                        "type": "json_schema",
                        "json_schema": {
                          "name": "RecipeList",
                          "schema": $schema
                        }
                      },
                      "messages": [
                        { "role": "system", "content": ${json.encodeToString(sys)} },
                        { "role": "user",   "content": ${json.encodeToString(userQuery)} }
                      ]
                    }
                    """.trimIndent().toRequestBody(JSON_MEDIA)

                    val req = Request.Builder()
                        .url(OPENAI_BASE_URL)
                        .addHeader("Authorization", "Bearer $apiKey")
                        .addHeader("Content-Type", "application/json")
                        .post(body)
                        .build()

                    client.newCall(req).execute().use { resp ->
                        val responseText = resp.body?.string().orEmpty()
                        
                        when {
                            resp.isSuccessful -> {
                                // Parse Chat Completions shape: choices[0].message.content
                                val root = json.parseToJsonElement(responseText).jsonObject
                                val content = root["choices"]?.jsonArray
                                    ?.firstOrNull()?.jsonObject
                                    ?.get("message")?.jsonObject
                                    ?.get("content")?.jsonPrimitive?.content

                                return@withContext content ?: throw Exception("No content in response. Raw: $responseText")
                            }
                            
                            resp.code == 503 -> {
                                lastException = Exception("OpenAI service temporarily unavailable (HTTP 503). Please try again in a moment.")
                                if (attempt < maxRetries - 1) {
                                    // Wait before retrying (exponential backoff)
                                    kotlinx.coroutines.delay((1000L * (attempt + 1)))
                                    return@repeat
                                }
                            }
                            
                            resp.code == 429 -> {
                                lastException = Exception("Rate limit exceeded. Please wait a moment before trying again.")
                                if (attempt < maxRetries - 1) {
                                    // Wait longer for rate limits
                                    kotlinx.coroutines.delay((2000L * (attempt + 1)))
                                    return@repeat
                                }
                            }
                            
                            else -> {
                                lastException = Exception("OpenAI HTTP ${resp.code}: $responseText")
                                if (attempt < maxRetries - 1) {
                                    kotlinx.coroutines.delay(1000L)
                                    return@repeat
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    lastException = e
                    if (attempt < maxRetries - 1) {
                        // Wait before retrying
                        kotlinx.coroutines.delay(1000L)
                        return@repeat
                    }
                }
            }
            
            throw lastException ?: Exception("Unknown error occurred after $maxRetries attempts")
        }
}
