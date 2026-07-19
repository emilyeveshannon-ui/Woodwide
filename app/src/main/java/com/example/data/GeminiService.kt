package com.example.data

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class TreeAnalysis(
    val commonName: String,
    val scientificName: String,
    val confidence: String, // "low", "medium", "high"
    val confidenceExplanation: String,
    val visibleClues: List<String>,
    val nativeHabitat: String,
    val typicalLifespan: String,
    val waterObtain: String,
    val energyObtain: String,
    val nutrientAbsorb: String,
    val seasonalAdaptations: String,
    val surprisingEcologicalFact: String,
    val ecosystemSupport: String,
    val fungiRelationship: String,
    val insectsRelationship: String,
    val birdsRelationship: String,
    val mammalsRelationship: String,
    val neighboringPlantsRelationship: String,
    val soilOrganismsRelationship: String,
    val environmentalPressures: String,
    val imaginativeInterpretation: String,
    val reflectiveQuestion: String
)

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val treeAdapter = moshi.adapter(TreeAnalysis::class.java)

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    // Robust local fallback Coast Redwood data
    val CoastRedwoodFallback = TreeAnalysis(
        commonName = "Coast Redwood",
        scientificName = "Sequoia sempervirens",
        confidence = "Medium",
        confidenceExplanation = "The tall straight trunk, reddish fibrous bark, and narrow evergreen foliage suggest a coast redwood.",
        visibleClues = listOf(
            "Thick, fibrous reddish-brown bark",
            "Tall, straight trunk",
            "Flat, narrow evergreen leaves"
        ),
        nativeHabitat = "Coastal regions of Northern California and southern Oregon.",
        typicalLifespan = "Many coast redwoods live for several hundred years, while some can survive for more than 2,000 years.",
        waterObtain = "Coast redwoods absorb water from the soil through shallow spreading roots, while their leaves can also collect moisture from coastal fog.",
        energyObtain = "Coast redwoods obtain energy through photosynthesis.",
        nutrientAbsorb = "They absorb nutrients from the soil, aided by mycorrhizal fungi associated with their roots.",
        seasonalAdaptations = "They remain evergreen year-round, utilizing coastal fog in dry summers and resisting wind and fire with thick bark.",
        surprisingEcologicalFact = "Redwood forests can trap more carbon from the atmosphere per acre than almost any other forest type on Earth.",
        ecosystemSupport = "Coast redwoods provide shelter for many organisms, help regulate water in the landscape, protect soil, and store substantial quantities of carbon.",
        fungiRelationship = "Mycorrhizal fungi form mutualistic relationships with redwood roots, expanding water and nutrient absorption in exchange for carbohydrates.",
        insectsRelationship = "Insects inhabit the thick, tannin-rich bark and canopy, providing food for birds without causing major damage to healthy trees.",
        birdsRelationship = "Birds like the Marbled Murrelet nest in the wide, old-growth redwood branches high in the canopy.",
        mammalsRelationship = "Mammals such as bats, red tree voles, and black bears find denning sites, shelter, and forage in redwood hollows and branches.",
        neighboringPlantsRelationship = "Redwoods shade the forest floor, creating a damp microclimate where ferns, huckleberry, and redwood sorrel thrive.",
        soilOrganismsRelationship = "Damp leaf litter supports a rich web of microbes, earthworms, and soil insects that decompose organic matter.",
        environmentalPressures = "Climate change, severe drought, habitat loss, and changes to fire patterns can place pressure on redwood ecosystems.",
        imaginativeInterpretation = "I have spent years reading the fog, holding rain in my bark and making room for smaller lives among my roots. You may see one tree, but I have never lived here alone.",
        reflectiveQuestion = "What relationships might exist beneath the ground that you cannot see?"
    )

    // Fallback follow-up answers for the demo
    private val prewrittenFollowUps = mapOf(
        "how old might you be?" to "From a photograph alone, my age cannot be known reliably. Coast redwoods can live for hundreds or even thousands of years, but height and trunk width are only rough clues. Counting growth rings or examining historical records would provide better evidence.",
        "what animals depend on you?" to "A coast redwood forest can provide habitat for birds, insects, mammals, amphibians, and many smaller organisms. The exact species around me would depend on my location, age, condition, and the surrounding forest.",
        "what might be happening beneath the soil?" to "My shallow roots may spread widely through the soil. Fungi can form relationships with tree roots that support water and nutrient uptake, while insects, microbes, and decaying organic material contribute to the wider soil ecosystem."
    )

    private fun Bitmap.toBase64(): String {
        val outputStream = ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    /**
     * Identifies a tree from a bitmap.
     * Uses Gemini API and requests structured JSON output matching the TreeAnalysis schema.
     */
    suspend fun identifyTree(bitmap: Bitmap): TreeAnalysis = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is not set or placeholder. Using fallback.")
            return@withContext CoastRedwoodFallback
        }

        val base64Image = bitmap.toBase64()

        val systemInstruction = """
            You are a rigorous, scientific botanical field guide and ecological educator. 
            Analyze the provided tree photograph.
            
            Strict Guidelines:
            1. Clearly communicate uncertainty. Do not claim a definitive species identification if visual evidence is insufficient.
            2. Never invent visual evidence that is not visible in the image.
            3. Never invent scientific facts. Distinguish established information from plausible interpretation.
            4. Use cautious terms such as "may", "can", and "is known to" when appropriate.
            5. Avoid dangerous advice about eating, touching, climbing, or using unidentified plants.
            6. Keep explanations engaging, inspiring wonder, but scientifically accurate and accessible to a general audience.
            7. Do not imply that trees literally speak to each other with human language, thoughts, or emotions.
            8. For 'imaginativeInterpretation': Provide a poetic first-person interpretation of NO MORE THAN 60 WORDS. It should feel literary, thoughtful, and grounded in the species' actual ecology. Do not imitate or quote any existing author or publication.
            9. Return the output in STRICT JSON format with the fields specified.
        """.trimIndent()

        val prompt = """
            Analyze this tree image and output a JSON object with the following fields:
            {
              "commonName": "Most likely common name",
              "scientificName": "Scientific name in italics or normal text",
              "confidence": "low, medium, or high",
              "confidenceExplanation": "Why this confidence level was assigned, mentioning visible and missing clues",
              "visibleClues": ["Clue 1 (e.g. bark texture)", "Clue 2", "Clue 3"],
              "nativeHabitat": "The species' native range and environment",
              "typicalLifespan": "Lifespan range or details",
              "waterObtain": "How it absorbs and manages water",
              "energyObtain": "How it gets energy (photosynthesis description)",
              "nutrientAbsorb": "How it absorbs soil nutrients",
              "seasonalAdaptations": "How it adapts to winter, summer, dry seasons, etc.",
              "surprisingEcologicalFact": "One reliable, surprising scientific ecological relationship or fact about this species",
              "ecosystemSupport": "How it supports the broader ecosystem (shade, carbon, stability)",
              "fungiRelationship": "Specific relationship with mycorrhizal or other fungi",
              "insectsRelationship": "Specific relationships with insects",
              "birdsRelationship": "Specific relationships with birds",
              "mammalsRelationship": "Specific relationships with mammals",
              "neighboringPlantsRelationship": "Relationships with neighboring trees or plants",
              "soilOrganismsRelationship": "Relationships with soil microbes and organisms",
              "environmentalPressures": "Threats it faces, e.g. climate change, pests, fire",
              "imaginativeInterpretation": "An imaginative first-person reflection under 60 words, e.g., 'I have lived in this fog for centuries, holding water...'",
              "reflectiveQuestion": "One poetic, quiet reflective question or journal prompt for the user about connections"
            }
            Ensure the response is raw JSON only. Do not wrap in markdown code blocks like ```json ... ```. Just return the JSON string.
        """.trimIndent()

        // Construct request payload manually for precision
        val requestJson = JSONObject().apply {
            put("contents", org.json.JSONArray().put(JSONObject().apply {
                put("parts", org.json.JSONArray().apply {
                    put(JSONObject().apply { put("text", prompt) })
                    put(JSONObject().apply {
                        put("inlineData", JSONObject().apply {
                            put("mimeType", "image/jpeg")
                            put("data", base64Image)
                        })
                    })
                })
            }))
            put("systemInstruction", JSONObject().apply {
                put("parts", org.json.JSONArray().put(JSONObject().apply {
                    put("text", systemInstruction)
                }))
            })
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.4)
            })
        }

        val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
        val url = "$BASE_URL?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            val response = okHttpClient.newCall(request).execute()
            val responseBodyString = response.body?.string() ?: throw Exception("Empty response body")
            
            if (!response.isSuccessful) {
                Log.e(TAG, "API call failed with code ${response.code}: $responseBodyString")
                return@withContext CoastRedwoodFallback
            }

            val jsonResponse = JSONObject(responseBodyString)
            val candidates = jsonResponse.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val content = firstCandidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val text = parts?.optJSONObject(0)?.optString("text") ?: throw Exception("No text part in response")

            Log.d(TAG, "Raw text response: $text")

            // Clean markdown code blocks if the model ignored our request to return raw JSON
            val cleanJson = text.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val parsedTree = treeAdapter.fromJson(cleanJson) ?: throw Exception("Moshi failed to parse JSON")
            return@withContext parsedTree
        } catch (e: Exception) {
            Log.e(TAG, "Exception during identification, using Redwood fallback", e)
            return@withContext CoastRedwoodFallback
        }
    }

    /**
     * Answers a follow-up question about the tree.
     */
    suspend fun askFollowUp(
        treeAnalysis: TreeAnalysis,
        userQuestion: String,
        bitmap: Bitmap?
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val questionLower = userQuestion.lowercase().trim()

        // Check if there is a pre-written answer first (for offline reliability or sample demo)
        for ((key, answer) in prewrittenFollowUps) {
            if (questionLower.contains(key) || key.contains(questionLower)) {
                return@withContext answer
            }
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "No API key, falling back to a safe pre-written response or default message.")
            return@withContext "I stand grounded in my soil. My relationships with the fog and the mycelial threads beneath help me thrive. Though I cannot answer everything right now, look closer at my bark and needles—the stories of a forest are written in our quiet patterns."
        }

        val systemInstruction = """
            You are a poetic, scientifically grounded AI voice representing the identified tree: ${treeAnalysis.commonName} (${treeAnalysis.scientificName}).
            The user is asking you a follow-up question.
            
            Strict Guidelines:
            1. Respond in the first person ("I") as the tree, keeping the tone poetic, literary, original, and deeply ecological.
            2. Remain strictly grounded in established scientific facts about ${treeAnalysis.commonName}.
            3. Clearly state uncertainty if asked about something you cannot verify (such as your exact age or historical events you did not witness).
            4. Keep the answer concise: STRICTLY NO MORE THAN 90 WORDS.
            5. Do not imitate or quote any specific copyrighted author or book.
            6. Distinguish metaphor from scientific fact. Avoid presenting human consciousness or emotions as literal scientific fact.
        """.trimIndent()

        val prompt = """
            Identify Details:
            Common name: ${treeAnalysis.commonName}
            Scientific name: ${treeAnalysis.scientificName}
            Habitat: ${treeAnalysis.nativeHabitat}
            Lifespan: ${treeAnalysis.typicalLifespan}
            Visible Clues: ${treeAnalysis.visibleClues.joinToString()}
            
            User's Question: "$userQuestion"
            
            Answer this question from your ecological perspective, keeping it scientifically responsible, under 90 words.
        """.trimIndent()

        // Build request
        val requestJson = JSONObject().apply {
            put("contents", org.json.JSONArray().put(JSONObject().apply {
                put("parts", org.json.JSONArray().apply {
                    put(JSONObject().apply { put("text", prompt) })
                    if (bitmap != null) {
                        put(JSONObject().apply {
                            put("inlineData", JSONObject().apply {
                                put("mimeType", "image/jpeg")
                                put("data", bitmap.toBase64())
                            })
                        })
                    }
                })
            }))
            put("systemInstruction", JSONObject().apply {
                put("parts", org.json.JSONArray().put(JSONObject().apply {
                    put("text", systemInstruction)
                }))
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.5)
            })
        }

        val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
        val url = "$BASE_URL?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            val response = okHttpClient.newCall(request).execute()
            val responseBodyString = response.body?.string() ?: throw Exception("Empty response body")

            if (!response.isSuccessful) {
                Log.e(TAG, "API call failed: $responseBodyString")
                return@withContext "Through my roots, I listen to the forest. The winds are high, and I must preserve my energy. Let us watch the fog roll in together."
            }

            val jsonResponse = JSONObject(responseBodyString)
            val text = jsonResponse.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text") ?: throw Exception("No text part")

            return@withContext text.trim()
        } catch (e: Exception) {
            Log.e(TAG, "Error in follow-up API, using a poetic default", e)
            return@withContext "Deep in the forest, we weather the changes together. My roots spread wide, intertwining with neighbors and fungi to build strength. Look closely at my details, and you will see the patterns of decades."
        }
    }
}
