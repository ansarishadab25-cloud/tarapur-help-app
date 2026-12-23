package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.ConnectionPool
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

internal class MissingGeminiApiKeyException(message: String) : IllegalStateException(message)

internal class GeminiRestException(
    val httpCode: Int,
    val apiStatus: String?,
    message: String
) : Exception(message)

internal class GeminiEmptyResponseException(
    message: String,
    val finishReason: String? = null
) : Exception(message)

data class GroundedWebSource(
    val title: String,
    val url: String,
    val domain: String,
    val isOfficialGovt: Boolean
)

data class GeminiGroundedResponse(
    val text: String,
    val sources: List<GroundedWebSource>,
    val searchQueries: List<String>,
    val usedGoogleSearch: Boolean
)

data class GeminiTtsAudio(
    val pcmBytes: ByteArray,
    val sampleRateHz: Int,
    val modelUsed: String
)

internal object GeminiRestClient {
    private const val TAG = "GeminiRestClient"
    private const val PREFS_NAME = "gemini_model_cache"
    private const val KEY_LAST_WORKING_MODEL = "last_working_model"
    private const val KEY_LAST_WORKING_TS = "last_working_ts"
    private const val KEY_LAST_WORKING_TTS_MODEL = "last_working_tts_model"
    private const val KEY_LAST_WORKING_TTS_TS = "last_working_tts_ts"
    private const val LAST_WORKING_TTL_MS = 24 * 60 * 60 * 1000L

    private const val BASE_MODELS_URL =
        "https://generativelanguage.googleapis.com/v1beta/models"
    private const val CONNECT_TIMEOUT_SEC = 4L
    private const val READ_TIMEOUT_SEC = 8L
    private const val GROUNDED_READ_TIMEOUT_SEC = 11L
    private const val DISCOVERY_TIMEOUT_SEC = 3L
    private const val JSON_REQUEST_TIMEOUT_MS = 14_000L
    private const val GROUNDED_REQUEST_TIMEOUT_MS = 18_000L
    private const val DEFAULT_MAX_OUTPUT_TOKENS = 1024
    private const val DISCOVERY_CACHE_TTL_MS = 15 * 60 * 1000L

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val sharedClient: OkHttpClient = OkHttpClient.Builder()
        .connectionPool(ConnectionPool(4, 2, TimeUnit.MINUTES))
        .connectTimeout(CONNECT_TIMEOUT_SEC, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SEC, TimeUnit.SECONDS)
        .writeTimeout(CONNECT_TIMEOUT_SEC, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val groundedClient: OkHttpClient = sharedClient.newBuilder()
        .readTimeout(GROUNDED_READ_TIMEOUT_SEC, TimeUnit.SECONDS)
        .build()

    private val discoveryClient: OkHttpClient = sharedClient.newBuilder()
        .connectTimeout(DISCOVERY_TIMEOUT_SEC, TimeUnit.SECONDS)
        .readTimeout(DISCOVERY_TIMEOUT_SEC, TimeUnit.SECONDS)
        .build()

    private const val TTS_READ_TIMEOUT_SEC = 10L
    private const val TTS_REQUEST_TIMEOUT_MS = 12_000L

    private val ttsClient: OkHttpClient = sharedClient.newBuilder()
        .readTimeout(TTS_READ_TIMEOUT_SEC, TimeUnit.SECONDS)
        .build()

    // Ordered from fastest widely-available Flash-Lite/Flash models to newer previews.
    private val DEFAULT_MODEL_CANDIDATES: List<String> = listOf(
        "gemini-2.5-flash-lite",
        "gemini-2.5-flash",
        "gemini-flash-lite-latest",
        "gemini-flash-latest",
        "gemini-3.5-flash-lite",
        "gemini-3.5-flash"
    )

    // Ordered from newest/fastest production Gemini TTS models to preview fallback.
    private val DEFAULT_TTS_MODEL_CANDIDATES: List<String> = listOf(
        "gemini-3.8-flash-lite-tts",
        "gemini-3.8-flash-tts",
        "gemini-2.5-flash-preview-tts",
        "gemini-2.5-pro-preview-tts"
    )

    private val TRANSIENT_HTTP_CODES = setOf(429, 500, 502, 503, 504)
    private val TRANSIENT_API_STATUSES = setOf(
        "UNAVAILABLE",
        "RESOURCE_EXHAUSTED",
        "INTERNAL",
        "DEADLINE_EXCEEDED"
    )

    private val EXCLUDED_DISCOVERY_TOKENS = listOf(
        "embedding",
        "imagen",
        "veo",
        "tts",
        "audio",
        "live",
        "robotics",
        "computer-use",
        "aqa",
        "bisection",
        "learnlm",
        "vision",
        "image"
    )

    @Volatile
    private var prefs: SharedPreferences? = null

    @Volatile
    private var lastWorkingModel: String? = null

    @Volatile
    private var lastWorkingTtsModel: String? = null

    @Volatile
    private var discoveredTtsModelsCache: List<String> = emptyList()

    @Volatile
    private var lastTtsDiscoveryTs: Long = 0L

    private val sessionUnavailableTtsModels: MutableSet<String> =
        java.util.Collections.synchronizedSet(mutableSetOf())

    @Volatile
    private var discoveredModelsCache: List<String> = emptyList()

    @Volatile
    private var lastDiscoveryTimestampMs: Long = 0L

    private val sessionUnavailableModels: MutableSet<String> =
        java.util.Collections.synchronizedSet(mutableSetOf())

    private val sessionNoJsonModeModels: MutableSet<String> =
        java.util.Collections.synchronizedSet(mutableSetOf())

    private val sessionNoThinkingConfigModels: MutableSet<String> =
        java.util.Collections.synchronizedSet(mutableSetOf())

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        val now = System.currentTimeMillis()
        val savedModel = sp.getString(KEY_LAST_WORKING_MODEL, null)?.trim()
        val savedTs = sp.getLong(KEY_LAST_WORKING_TS, 0L)
        if (!savedModel.isNullOrBlank() && (now - savedTs) < LAST_WORKING_TTL_MS) {
            lastWorkingModel = savedModel
        }
        val savedTtsModel = sp.getString(KEY_LAST_WORKING_TTS_MODEL, null)?.trim()
        val savedTtsTs = sp.getLong(KEY_LAST_WORKING_TTS_TS, 0L)
        if (!savedTtsModel.isNullOrBlank() && (now - savedTtsTs) < LAST_WORKING_TTL_MS) {
            lastWorkingTtsModel = savedTtsModel
        }
    }

    private fun recordWorkingTtsModel(model: String) {
        if (lastWorkingTtsModel == model) return
        lastWorkingTtsModel = model
        runCatching {
            prefs?.edit()
                ?.putString(KEY_LAST_WORKING_TTS_MODEL, model)
                ?.putLong(KEY_LAST_WORKING_TTS_TS, System.currentTimeMillis())
                ?.apply()
        }
    }

    private fun clearWorkingTtsModelIfMatches(model: String) {
        if (lastWorkingTtsModel != model) return
        lastWorkingTtsModel = null
        runCatching {
            prefs?.edit()?.remove(KEY_LAST_WORKING_TTS_MODEL)?.apply()
        }
    }

    private fun recordWorkingModel(model: String) {
        if (lastWorkingModel == model) return
        lastWorkingModel = model
        runCatching {
            prefs?.edit()
                ?.putString(KEY_LAST_WORKING_MODEL, model)
                ?.putLong(KEY_LAST_WORKING_TS, System.currentTimeMillis())
                ?.apply()
        }
    }

    private fun clearWorkingModelIfMatches(model: String) {
        if (lastWorkingModel != model) return
        lastWorkingModel = null
        runCatching {
            prefs?.edit()?.remove(KEY_LAST_WORKING_MODEL)?.apply()
        }
    }

    private fun readSafeApiKey(): String {
        return runCatching { (BuildConfig.GEMINI_API_KEY as? String).orEmpty().trim() }.getOrDefault("")
    }

    fun getConfiguredApiKeyOrNull(): String? {
        val key = readSafeApiKey()
        val lower = key.lowercase()
        val isPlaceholder = key.isBlank() ||
            lower == "null" ||
            lower == "gemini_api_key_default_value" ||
            lower.startsWith("your_") ||
            "placeholder" in lower ||
            "replace_me" in lower
        return if (isPlaceholder) null else key
    }

    fun hasConfiguredApiKey(): Boolean = getConfiguredApiKeyOrNull() != null

    private fun resolveApiKey(): String {
        return getConfiguredApiKeyOrNull()
            ?: throw MissingGeminiApiKeyException(
                "Gemini API Key set nahi hai — kripya AI Studio ke Secrets panel me GEMINI_API_KEY add karke app dobara build karein."
            )
    }

    private fun isTransientRestError(error: GeminiRestException): Boolean {
        if (error.httpCode in TRANSIENT_HTTP_CODES) return true
        if (error.apiStatus?.uppercase() in TRANSIENT_API_STATUSES) return true
        val msg = error.message.orEmpty().lowercase()
        return "high demand" in msg ||
            "overloaded" in msg ||
            "temporarily unavailable" in msg ||
            "try again later" in msg ||
            "quota" in msg ||
            "rate limit" in msg
    }

    private fun buildCandidateOrder(extraDiscovered: List<String> = emptyList()): List<String> {
        val ordered = LinkedHashSet<String>()
        lastWorkingModel?.let { cached ->
            if (cached !in sessionUnavailableModels) {
                ordered.add(cached)
            }
        }
        for (model in discoveredModelsCache) {
            if (model !in sessionUnavailableModels) ordered.add(model)
        }
        for (model in extraDiscovered) {
            if (model !in sessionUnavailableModels) ordered.add(model)
        }
        for (model in DEFAULT_MODEL_CANDIDATES) {
            if (model !in sessionUnavailableModels) ordered.add(model)
        }
        return ordered.toList()
    }

    private fun isApiKeyOrAuthError(error: GeminiRestException): Boolean {
        if (error.httpCode == 401 || error.httpCode == 403) return true
        val msg = error.message.orEmpty().lowercase()
        val status = error.apiStatus.orEmpty().uppercase()
        return status == "UNAUTHENTICATED" ||
            status == "PERMISSION_DENIED" ||
            "api key" in msg ||
            "api_key_invalid" in msg ||
            "invalid api key" in msg
    }

    private fun isJsonModeUnsupportedError(error: GeminiRestException): Boolean {
        if (error.httpCode != 400) return false
        val msg = error.message.orEmpty().lowercase()
        return "json mode" in msg ||
            "responsemimetype" in msg ||
            "response_mime_type" in msg ||
            "application/json" in msg ||
            "structured output" in msg
    }

    private fun isThinkingConfigUnsupportedError(error: GeminiRestException): Boolean {
        if (error.httpCode != 400) return false
        val msg = error.message.orEmpty().lowercase()
        return "thinking" in msg || "thinkingconfig" in msg || "thinking_budget" in msg || "thinkingbudget" in msg
    }

    private fun supportsZeroThinkingBudget(model: String): Boolean {
        val lower = model.lowercase()
        return ("flash" in lower || "lite" in lower) &&
            "pro" !in lower &&
            model !in sessionNoThinkingConfigModels
    }

    suspend fun generateJsonText(
        prompt: String,
        temperature: Double = 0.25,
        maxOutputTokens: Int = DEFAULT_MAX_OUTPUT_TOKENS
    ): String = withContext(Dispatchers.IO) {
        val apiKey = resolveApiKey()
        withTimeout(JSON_REQUEST_TIMEOUT_MS) {
            val triedInPass = mutableSetOf<String>()
            val busyModels = mutableListOf<String>()
            var lastTransientError: Throwable? = null
            var lastError: Throwable? = null
            var discoveryAttemptedThisCall = false

            // Pass 1: Walk cached working model + known fast flash models; discover live models on first miss.
            val queue = buildCandidateOrder().toMutableList()
            var index = 0
            while (index < queue.size) {
                val model = queue[index]
                index += 1
                if (model in triedInPass || model in sessionUnavailableModels) continue
                triedInPass.add(model)

                try {
                    val result = executeWithFallback(
                        model = model,
                        apiKey = apiKey,
                        prompt = prompt,
                        temperature = temperature,
                        maxOutputTokens = maxOutputTokens
                    )
                    recordWorkingModel(model)
                    return@withTimeout result
                } catch (e: CancellationException) {
                    throw e
                } catch (e: GeminiEmptyResponseException) {
                    lastError = e
                    busyModels.add(model)
                    clearWorkingModelIfMatches(model)
                    Log.w(TAG, "Empty/invalid response from $model (finishReason=${e.finishReason}): ${e.message}; rotating model.")
                    if (!discoveryAttemptedThisCall) {
                        discoveryAttemptedThisCall = true
                        discoverAndEnqueueLiveModels(apiKey, triedInPass, queue, index)
                    }
                    if (index < queue.size) {
                        delay(30L)
                    }
                } catch (e: GeminiRestException) {
                    lastError = e
                    if (isApiKeyOrAuthError(e)) {
                        throw e
                    }

                    val isModelMissing = e.httpCode == 404 ||
                        e.apiStatus.equals("NOT_FOUND", ignoreCase = true) ||
                        (e.httpCode == 400 && !isTransientRestError(e))

                    if (isModelMissing) {
                        sessionUnavailableModels.add(model)
                        clearWorkingModelIfMatches(model)
                        Log.w(TAG, "Model $model incompatible or unavailable (HTTP ${e.httpCode}); skipping.")
                    } else if (isTransientRestError(e)) {
                        lastTransientError = e
                        busyModels.add(model)
                        clearWorkingModelIfMatches(model)
                        Log.w(
                            TAG,
                            "Transient error (HTTP ${e.httpCode}, status=${e.apiStatus ?: "UNKNOWN"}) on $model; rotating model."
                        )
                    } else {
                        throw e
                    }

                    if (!discoveryAttemptedThisCall) {
                        discoveryAttemptedThisCall = true
                        discoverAndEnqueueLiveModels(apiKey, triedInPass, queue, index)
                    }

                    if (index < queue.size) {
                        delay(30L)
                    }
                } catch (e: SocketTimeoutException) {
                    lastError = e
                    lastTransientError = e
                    busyModels.add(model)
                    clearWorkingModelIfMatches(model)
                    Log.w(TAG, "Socket timeout on $model; rotating to next model.")
                    if (index < queue.size) {
                        delay(30L)
                    }
                }
            }

            // Pass 2: One quick retry on top busy model in case of brief spike.
            for (retryModel in busyModels.distinct().take(1)) {
                delay(200L)
                try {
                    val result = executeWithFallback(
                        model = retryModel,
                        apiKey = apiKey,
                        prompt = prompt,
                        temperature = temperature,
                        maxOutputTokens = maxOutputTokens
                    )
                    recordWorkingModel(retryModel)
                    return@withTimeout result
                } catch (e: CancellationException) {
                    throw e
                } catch (e: GeminiEmptyResponseException) {
                    lastError = e
                } catch (e: GeminiRestException) {
                    lastError = e
                    if (isApiKeyOrAuthError(e)) {
                        throw e
                    } else if (isTransientRestError(e)) {
                        lastTransientError = e
                    }
                } catch (e: SocketTimeoutException) {
                    lastError = e
                    lastTransientError = e
                }
            }

            val finalError = lastTransientError ?: lastError ?: IllegalStateException("AI server se jawab nahi mil paya.")
            Log.e(TAG, "All Gemini models failed for generateJsonText: ${finalError.message}")
            throw finalError
        }
    }

    /**
     * Calls Gemini REST API with real-time Google Search Grounding (`tools: [{"google_search": {}}]`)
     * so live Bihar Sarkari Bharti, Scholarship deadlines, Munger University notices, and Tarapur
     * news include verified web citations.
     */
    suspend fun generateGroundedText(
        prompt: String,
        temperature: Double = 0.25,
        maxOutputTokens: Int = 768
    ): GeminiGroundedResponse = withContext(Dispatchers.IO) {
        val apiKey = resolveApiKey()
        withTimeout(GROUNDED_REQUEST_TIMEOUT_MS) {
            val groundedQueue = LinkedHashSet<String>().apply {
                lastWorkingModel?.let { if (it !in sessionUnavailableModels) add(it) }
                listOf(
                    "gemini-2.5-flash",
                    "gemini-2.5-flash-lite",
                    "gemini-flash-latest",
                    "gemini-flash-lite-latest",
                    "gemini-3.5-flash"
                ).forEach { if (it !in sessionUnavailableModels) add(it) }
                discoveredModelsCache.forEach { if (it !in sessionUnavailableModels) add(it) }
            }.toMutableList()

            val tried = mutableSetOf<String>()
            var discoveryAttempted = false
            var lastError: Throwable? = null
            var index = 0
            while (index < groundedQueue.size) {
                val model = groundedQueue[index]
                index += 1
                if (model in tried || model in sessionUnavailableModels) continue
                tried.add(model)

                try {
                    val result = executeGroundedGenerateContent(
                        model = model,
                        apiKey = apiKey,
                        prompt = prompt,
                        temperature = temperature,
                        maxOutputTokens = maxOutputTokens,
                        enableGoogleSearch = true,
                        disableThinking = supportsZeroThinkingBudget(model)
                    )
                    recordWorkingModel(model)
                    return@withTimeout result
                } catch (e: CancellationException) {
                    throw e
                } catch (e: GeminiRestException) {
                    lastError = e
                    if (isApiKeyOrAuthError(e)) throw e
                    if (isThinkingConfigUnsupportedError(e)) {
                        sessionNoThinkingConfigModels.add(model)
                        try {
                            val result = executeGroundedGenerateContent(
                                model = model,
                                apiKey = apiKey,
                                prompt = prompt,
                                temperature = temperature,
                                maxOutputTokens = maxOutputTokens,
                                enableGoogleSearch = true,
                                disableThinking = false
                            )
                            recordWorkingModel(model)
                            return@withTimeout result
                        } catch (_: Exception) {
                            // Continue below
                        }
                    }
                    val isModelMissing = e.httpCode == 404 ||
                        e.apiStatus.equals("NOT_FOUND", ignoreCase = true)
                    if (isModelMissing) {
                        sessionUnavailableModels.add(model)
                        clearWorkingModelIfMatches(model)
                    }
                    Log.w(TAG, "Grounded search failed on $model (HTTP ${e.httpCode}): ${e.message}")
                    if (e.httpCode == 400 && !isThinkingConfigUnsupportedError(e)) {
                        try {
                            return@withTimeout executeGroundedGenerateContent(
                                model = model,
                                apiKey = apiKey,
                                prompt = prompt,
                                temperature = temperature,
                                maxOutputTokens = maxOutputTokens,
                                enableGoogleSearch = false,
                                disableThinking = false
                            )
                        } catch (_: Exception) {
                            // Continue to next model
                        }
                    }
                    if (!discoveryAttempted) {
                        discoveryAttempted = true
                        discoverAndEnqueueLiveModels(apiKey, tried, groundedQueue, index)
                    }
                    delay(40L)
                } catch (e: Exception) {
                    lastError = e
                    Log.w(TAG, "Grounded search error on $model: ${e.message}")
                    delay(40L)
                }
            }
            val finalError = lastError ?: IllegalStateException("Google Search Grounding se jawab nahi mil paya.")
            Log.e(TAG, "All Gemini models failed for generateGroundedText: ${finalError.message}")
            throw finalError
        }
    }

    private fun executeGroundedGenerateContent(
        model: String,
        apiKey: String,
        prompt: String,
        temperature: Double,
        maxOutputTokens: Int,
        enableGoogleSearch: Boolean,
        disableThinking: Boolean = false
    ): GeminiGroundedResponse {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val endpoint = "$BASE_MODELS_URL/$model:generateContent?key=$encodedKey"

        val safetySettings = JSONArray().apply {
            listOf(
                "HARM_CATEGORY_HARASSMENT",
                "HARM_CATEGORY_HATE_SPEECH",
                "HARM_CATEGORY_SEXUALLY_EXPLICIT",
                "HARM_CATEGORY_DANGEROUS_CONTENT"
            ).forEach { category ->
                put(
                    JSONObject().apply {
                        put("category", category)
                        put("threshold", "BLOCK_ONLY_HIGH")
                    }
                )
            }
        }

        val requestBodyJson = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put("text", prompt)
                        )
                    )
                )
            )
            if (enableGoogleSearch) {
                put(
                    "tools",
                    JSONArray().put(
                        JSONObject().put("google_search", JSONObject())
                    )
                )
            }
            put("safetySettings", safetySettings)
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", temperature)
                    put("maxOutputTokens", maxOutputTokens)
                    if (disableThinking) {
                        put("thinkingConfig", JSONObject().put("thinkingBudget", 0))
                    }
                }
            )
        }.toString()

        val request = Request.Builder()
            .url(endpoint)
            .post(requestBodyJson.toRequestBody(JSON_MEDIA_TYPE))
            .header("Accept", "application/json")
            .build()

        groundedClient.newCall(request).execute().use { response ->
            val statusCode = response.code
            val responseBody = response.body?.string().orEmpty()

            if (!response.isSuccessful) {
                val (apiStatus, apiMessage) = parseErrorDetails(responseBody)
                val safeMessage = apiMessage.replace(apiKey, "***")
                throw GeminiRestException(
                    httpCode = statusCode,
                    apiStatus = apiStatus,
                    message = safeMessage.ifBlank { "HTTP $statusCode" }
                )
            }

            val responseJson = JSONObject(responseBody)
            val candidates = responseJson.optJSONArray("candidates")
                ?: throw GeminiEmptyResponseException("AI response me candidates nahi mile.")
            if (candidates.length() == 0) {
                throw GeminiEmptyResponseException("AI se koi jawab nahi mila.")
            }

            val firstCandidate = candidates.optJSONObject(0)
            val parts = firstCandidate?.optJSONObject("content")?.optJSONArray("parts")
            val text = extractTextFromParts(parts).trim()
            if (text.isBlank()) {
                throw GeminiEmptyResponseException("AI se khali response mila.")
            }

            val groundingMeta = firstCandidate?.optJSONObject("groundingMetadata")
            val parsedSources = extractGroundedSources(groundingMeta)
            val queriesArray = groundingMeta?.optJSONArray("webSearchQueries")
            val searchQueries = buildList {
                if (queriesArray != null) {
                    for (i in 0 until queriesArray.length()) {
                        val q = queriesArray.optString(i, "").trim()
                        if (q.isNotBlank()) add(q)
                    }
                }
            }

            return GeminiGroundedResponse(
                text = text,
                sources = parsedSources,
                searchQueries = searchQueries,
                usedGoogleSearch = enableGoogleSearch && (parsedSources.isNotEmpty() || searchQueries.isNotEmpty())
            )
        }
    }

    private fun extractGroundedSources(groundingMeta: JSONObject?): List<GroundedWebSource> {
        if (groundingMeta == null) return emptyList()
        val chunks = groundingMeta.optJSONArray("groundingChunks") ?: return emptyList()
        val seenUrls = LinkedHashSet<String>()
        val results = mutableListOf<GroundedWebSource>()
        for (i in 0 until chunks.length()) {
            val web = chunks.optJSONObject(i)?.optJSONObject("web") ?: continue
            val uri = web.optString("uri", "").trim()
            val rawTitle = web.optString("title", "").trim()
            if (uri.isBlank()) continue
            val verified = OfficialDomainValidator.resolveStrictGroundedSource(
                rawUri = uri,
                rawTitle = rawTitle
            ) ?: continue
            if (!seenUrls.add(verified.url.lowercase())) continue
            results.add(verified)
        }
        return results.take(10)
    }

    private suspend fun discoverAndEnqueueLiveModels(
        apiKey: String,
        triedInPass: Set<String>,
        queue: MutableList<String>,
        insertIndex: Int
    ) {
        val liveModels = withContext(Dispatchers.IO) {
            discoverAvailableGenerateModels(apiKey)
        }
        if (liveModels.isNotEmpty()) {
            var cursor = insertIndex
            for (discovered in liveModels) {
                if (discovered !in triedInPass && discovered !in sessionUnavailableModels && discovered !in queue) {
                    queue.add(cursor, discovered)
                    cursor += 1
                }
            }
        }
    }

    private suspend fun executeWithFallback(
        model: String,
        apiKey: String,
        prompt: String,
        temperature: Double,
        maxOutputTokens: Int
    ): String {
        var useJsonMode = model !in sessionNoJsonModeModels
        var disableThinking = supportsZeroThinkingBudget(model)

        // Attempt 1: Preferred config (JSON mode + thinkingBudget=0 where supported)
        return try {
            runAndValidateJson(model, apiKey, prompt, temperature, maxOutputTokens, useJsonMode, disableThinking)
        } catch (e: GeminiRestException) {
            var shouldRetry = false
            if (disableThinking && isThinkingConfigUnsupportedError(e)) {
                sessionNoThinkingConfigModels.add(model)
                disableThinking = false
                shouldRetry = true
                Log.w(TAG, "Model $model rejected thinkingConfig; retrying without thinkingConfig.")
            }
            if (useJsonMode && isJsonModeUnsupportedError(e)) {
                sessionNoJsonModeModels.add(model)
                useJsonMode = false
                shouldRetry = true
                Log.w(TAG, "Model $model does not support JSON mode; retrying without responseMimeType.")
            }
            if (shouldRetry) {
                try {
                    runAndValidateJson(model, apiKey, prompt, temperature, maxOutputTokens, useJsonMode, disableThinking)
                } catch (e2: GeminiRestException) {
                    if (useJsonMode && isJsonModeUnsupportedError(e2)) {
                        sessionNoJsonModeModels.add(model)
                        runAndValidateJson(model, apiKey, prompt, temperature, maxOutputTokens, useJsonMimeType = false, disableThinking = disableThinking)
                    } else {
                        throw e2
                    }
                }
            } else {
                throw e
            }
        } catch (e: GeminiEmptyResponseException) {
            if (useJsonMode) {
                Log.w(TAG, "Model $model returned empty response in JSON mode; retrying in plain text mode.")
                runAndValidateJson(model, apiKey, prompt, temperature, maxOutputTokens, useJsonMimeType = false, disableThinking = disableThinking)
            } else {
                throw e
            }
        }
    }

    private suspend fun runAndValidateJson(
        model: String,
        apiKey: String,
        prompt: String,
        temperature: Double,
        maxOutputTokens: Int,
        useJsonMimeType: Boolean,
        disableThinking: Boolean
    ): String {
        val raw = withContext(Dispatchers.IO) {
            executeGenerateContent(
                model = model,
                apiKey = apiKey,
                prompt = prompt,
                temperature = temperature,
                maxOutputTokens = maxOutputTokens,
                useJsonMimeType = useJsonMimeType,
                disableThinking = disableThinking
            )
        }
        try {
            parseJsonObject(raw)
        } catch (_: Exception) {
            throw GeminiEmptyResponseException("AI response adhoora ya invalid JSON format me mila.")
        }
        return raw
    }

    private fun discoverAvailableGenerateModels(apiKey: String): List<String> {
        val now = System.currentTimeMillis()
        if (discoveredModelsCache.isNotEmpty() && (now - lastDiscoveryTimestampMs) < DISCOVERY_CACHE_TTL_MS) {
            return discoveredModelsCache
        }

        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val request = Request.Builder()
            .url("$BASE_MODELS_URL?pageSize=100&key=$encodedKey")
            .get()
            .header("Accept", "application/json")
            .build()

        return try {
            discoveryClient.newCall(request).execute().use { response ->
                val statusCode = response.code
                if (!response.isSuccessful) {
                    Log.w(TAG, "Model discovery HTTP $statusCode; continuing with default list.")
                    return emptyList()
                }
                val body = response.body?.string().orEmpty()
                val root = JSONObject(body)
                val modelsArray = root.optJSONArray("models") ?: return emptyList()
                val candidates = mutableListOf<String>()

                for (i in 0 until modelsArray.length()) {
                    val obj = modelsArray.optJSONObject(i) ?: continue
                    val fullName = obj.optString("name", "").trim()
                    val shortName = fullName.removePrefix("models/")
                    if (!shortName.startsWith("gemini-")) continue
                    val lower = shortName.lowercase()
                    if (EXCLUDED_DISCOVERY_TOKENS.any { it in lower }) continue

                    val methods = obj.optJSONArray("supportedGenerationMethods")
                    var supportsGenerate = false
                    if (methods != null) {
                        for (m in 0 until methods.length()) {
                            if (methods.optString(m) == "generateContent") {
                                supportsGenerate = true
                                break
                            }
                        }
                    }
                    if (supportsGenerate) {
                        candidates.add(shortName)
                    }
                }

                // Prioritize fastest stable flash-lite -> flash -> preview -> pro models
                val ranked = candidates.distinct().sortedWith(
                    compareBy<String> { name ->
                        val l = name.lowercase()
                        when {
                            "flash-lite" in l && "exp" !in l && "preview" !in l -> 0
                            "flash" in l && "lite" !in l && "exp" !in l && "preview" !in l -> 1
                            "flash-lite" in l && "exp" !in l -> 2
                            "flash" in l -> 3
                            "pro" in l && "exp" !in l -> 4
                            else -> 5
                        }
                    }.thenByDescending { it }
                )

                if (ranked.isNotEmpty()) {
                    discoveredModelsCache = ranked
                    lastDiscoveryTimestampMs = now
                    Log.i(TAG, "Discovered ${ranked.size} live Gemini models: ${ranked.take(6).joinToString()}")
                }
                ranked
            }
        } catch (e: Exception) {
            Log.w(TAG, "Model discovery skipped: ${e.message?.replace(apiKey, "***")}")
            emptyList()
        }
    }

    private fun executeGenerateContent(
        model: String,
        apiKey: String,
        prompt: String,
        temperature: Double,
        maxOutputTokens: Int = DEFAULT_MAX_OUTPUT_TOKENS,
        useJsonMimeType: Boolean = true,
        disableThinking: Boolean = false
    ): String {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val endpoint = "$BASE_MODELS_URL/$model:generateContent?key=$encodedKey"

        val safetySettings = JSONArray().apply {
            listOf(
                "HARM_CATEGORY_HARASSMENT",
                "HARM_CATEGORY_HATE_SPEECH",
                "HARM_CATEGORY_SEXUALLY_EXPLICIT",
                "HARM_CATEGORY_DANGEROUS_CONTENT"
            ).forEach { category ->
                put(
                    JSONObject().apply {
                        put("category", category)
                        put("threshold", "BLOCK_ONLY_HIGH")
                    }
                )
            }
        }

        val requestBodyJson = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put("text", prompt)
                        )
                    )
                )
            )
            put("safetySettings", safetySettings)
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", temperature)
                    put("maxOutputTokens", maxOutputTokens)
                    if (useJsonMimeType) {
                        put("responseMimeType", "application/json")
                    }
                    if (disableThinking) {
                        put("thinkingConfig", JSONObject().put("thinkingBudget", 0))
                    }
                }
            )
        }.toString()

        val request = Request.Builder()
            .url(endpoint)
            .post(requestBodyJson.toRequestBody(JSON_MEDIA_TYPE))
            .header("Accept", "application/json")
            .build()

        sharedClient.newCall(request).execute().use { response ->
            val statusCode = response.code
            val responseBody = response.body?.string().orEmpty()

            if (!response.isSuccessful) {
                val (apiStatus, apiMessage) = parseErrorDetails(responseBody)
                val safeMessage = apiMessage.replace(apiKey, "***")
                if (statusCode == 401 || statusCode == 403) {
                    Log.e(
                        TAG,
                        "Gemini REST API [$model] auth failed with HTTP $statusCode (status=${apiStatus ?: "UNKNOWN"}): $safeMessage"
                    )
                } else {
                    Log.w(
                        TAG,
                        "Gemini REST API [$model] returned HTTP $statusCode (status=${apiStatus ?: "UNKNOWN"}): $safeMessage"
                    )
                }
                throw GeminiRestException(
                    httpCode = statusCode,
                    apiStatus = apiStatus,
                    message = safeMessage.ifBlank { "HTTP $statusCode" }
                )
            }

            val responseJson = JSONObject(responseBody)
            val candidates = responseJson.optJSONArray("candidates")
                ?: throw GeminiEmptyResponseException("AI response me candidates nahi mile.")
            if (candidates.length() == 0) {
                val blockReason = responseJson.optJSONObject("promptFeedback")?.optString("blockReason", "")
                val detail = if (!blockReason.isNullOrBlank()) " ($blockReason)" else ""
                throw GeminiEmptyResponseException("AI se koi jawab nahi mila$detail.", finishReason = blockReason)
            }

            val firstCandidate = candidates.optJSONObject(0)
            val finishReason = firstCandidate?.optString("finishReason", "")?.takeIf { it.isNotBlank() }
            val parts = firstCandidate?.optJSONObject("content")?.optJSONArray("parts")
            val text = extractTextFromParts(parts).trim()
            if (text.isBlank()) {
                val reasonSuffix = if (finishReason != null) " [$finishReason]" else ""
                throw GeminiEmptyResponseException(
                    "AI se khali response mila$reasonSuffix. Kripya dubara prayas karein.",
                    finishReason = finishReason
                )
            }
            return text
        }
    }

    private fun extractTextFromParts(parts: JSONArray?): String {
        if (parts == null || parts.length() == 0) return ""
        val builder = StringBuilder()
        for (i in 0 until parts.length()) {
            val part = parts.optJSONObject(i) ?: continue
            if (part.optBoolean("thought", false)) continue
            val chunk = part.optString("text", "")
            if (chunk.isNotEmpty()) {
                builder.append(chunk)
            }
        }
        if (builder.isEmpty()) {
            // Fallback: scan all parts in case a model returned JSON inside a single part
            for (i in 0 until parts.length()) {
                val chunk = parts.optJSONObject(i)?.optString("text", "").orEmpty()
                if (chunk.contains("{") && chunk.contains("}")) {
                    return chunk
                }
            }
        }
        return builder.toString()
    }

    private fun parseErrorDetails(errorBody: String): Pair<String?, String> {
        if (errorBody.isBlank()) return null to ""
        return try {
            val root = JSONObject(errorBody)
            val errObj = root.optJSONObject("error")
            val status = errObj?.optString("status", "")?.takeIf { it.isNotBlank() }
            val message = errObj?.optString("message", "")?.takeIf { it.isNotBlank() }
                ?: errorBody.take(240)
            status to message
        } catch (_: Exception) {
            null to errorBody.take(240)
        }
    }

    /**
     * Synthesizes natural Hindi/Indian speech using Gemini TTS models via REST (`responseModalities: ["AUDIO"]`),
     * returning raw 16-bit mono PCM bytes + sample rate ready for Android AudioTrack playback.
     */
    suspend fun generateSpeechAudio(
        text: String,
        voiceName: String = "Kore"
    ): GeminiTtsAudio = withContext(Dispatchers.IO) {
        val apiKey = resolveApiKey()
        val trimmed = text.trim().take(650)
        if (trimmed.isBlank()) throw IllegalArgumentException("Empty TTS text")

        withTimeout(TTS_REQUEST_TIMEOUT_MS) {
            val queue = LinkedHashSet<String>().apply {
                lastWorkingTtsModel?.let { if (it !in sessionUnavailableTtsModels) add(it) }
                discoveredTtsModelsCache.forEach { if (it !in sessionUnavailableTtsModels) add(it) }
                DEFAULT_TTS_MODEL_CANDIDATES.forEach { if (it !in sessionUnavailableTtsModels) add(it) }
            }.toMutableList()

            val tried = mutableSetOf<String>()
            var discoveryAttempted = false
            var lastError: Throwable? = null
            var index = 0

            while (index < queue.size) {
                val model = queue[index]
                index += 1
                if (model in tried || model in sessionUnavailableTtsModels) continue
                tried.add(model)

                try {
                    val audio = executeTtsGenerateContent(model, apiKey, trimmed, voiceName)
                    recordWorkingTtsModel(model)
                    return@withTimeout audio
                } catch (e: CancellationException) {
                    throw e
                } catch (e: GeminiRestException) {
                    lastError = e
                    if (isApiKeyOrAuthError(e)) throw e
                    if (e.httpCode == 404 || e.apiStatus.equals("NOT_FOUND", ignoreCase = true) || e.httpCode == 400) {
                        sessionUnavailableTtsModels.add(model)
                        clearWorkingTtsModelIfMatches(model)
                    }
                    Log.w(TAG, "Gemini TTS failed on $model (HTTP ${e.httpCode}): ${e.message}")
                    if (!discoveryAttempted) {
                        discoveryAttempted = true
                        val liveTts = discoverAvailableTtsModels(apiKey)
                        var cursor = index
                        for (m in liveTts) {
                            if (m !in tried && m !in sessionUnavailableTtsModels && m !in queue) {
                                queue.add(cursor, m)
                                cursor += 1
                            }
                        }
                    }
                } catch (e: Throwable) {
                    lastError = e
                    Log.w(TAG, "Gemini TTS error on $model: ${e.message}")
                }
            }
            throw (lastError ?: IllegalStateException("No Gemini TTS model available."))
        }
    }

    private fun discoverAvailableTtsModels(apiKey: String): List<String> {
        val now = System.currentTimeMillis()
        if (discoveredTtsModelsCache.isNotEmpty() && (now - lastTtsDiscoveryTs) < DISCOVERY_CACHE_TTL_MS) {
            return discoveredTtsModelsCache
        }
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val request = Request.Builder()
            .url("$BASE_MODELS_URL?pageSize=100&key=$encodedKey")
            .get()
            .header("Accept", "application/json")
            .build()
        return try {
            discoveryClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val root = JSONObject(response.body?.string().orEmpty())
                val arr = root.optJSONArray("models") ?: return emptyList()
                val list = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val shortName = obj.optString("name", "").trim().removePrefix("models/")
                    val lower = shortName.lowercase()
                    if (!shortName.startsWith("gemini-") || "tts" !in lower) continue
                    val methods = obj.optJSONArray("supportedGenerationMethods") ?: continue
                    var canGen = false
                    for (m in 0 until methods.length()) {
                        if (methods.optString(m) == "generateContent") {
                            canGen = true
                            break
                        }
                    }
                    if (canGen) list.add(shortName)
                }
                val ranked = list.distinct().sortedWith(
                    compareBy<String> { name ->
                        val l = name.lowercase()
                        when {
                            "flash-lite" in l -> 0
                            "flash" in l -> 1
                            else -> 2
                        }
                    }.thenByDescending { it }
                )
                if (ranked.isNotEmpty()) {
                    discoveredTtsModelsCache = ranked
                    lastTtsDiscoveryTs = now
                    Log.i(TAG, "Discovered Gemini TTS models: ${ranked.joinToString()}")
                }
                ranked
            }
        } catch (e: Exception) {
            Log.w(TAG, "TTS model discovery skipped: ${e.message?.replace(apiKey, "***")}")
            emptyList()
        }
    }

    private fun executeTtsGenerateContent(
        model: String,
        apiKey: String,
        text: String,
        voiceName: String
    ): GeminiTtsAudio {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val endpoint = "$BASE_MODELS_URL/$model:generateContent?key=$encodedKey"
        val bodyJson = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", text))
                    )
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("responseModalities", JSONArray().put("AUDIO"))
                    put(
                        "speechConfig",
                        JSONObject().put(
                            "voiceConfig",
                            JSONObject().put(
                                "prebuiltVoiceConfig",
                                JSONObject().put("voiceName", voiceName)
                            )
                        )
                    )
                }
            )
        }.toString()

        val request = Request.Builder()
            .url(endpoint)
            .post(bodyJson.toRequestBody(JSON_MEDIA_TYPE))
            .header("Accept", "application/json")
            .build()

        ttsClient.newCall(request).execute().use { response ->
            val responseBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val (apiStatus, apiMessage) = parseErrorDetails(responseBody)
                throw GeminiRestException(
                    httpCode = response.code,
                    apiStatus = apiStatus,
                    message = apiMessage.replace(apiKey, "***").ifBlank { "HTTP ${response.code}" }
                )
            }
            val root = JSONObject(responseBody)
            val parts = root.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?: throw GeminiEmptyResponseException("TTS response me audio parts nahi mile.")

            for (i in 0 until parts.length()) {
                val inlineData = parts.optJSONObject(i)?.optJSONObject("inlineData") ?: continue
                val mime = inlineData.optString("mimeType", "")
                val b64 = inlineData.optString("data", "")
                if (b64.isNotBlank() && mime.startsWith("audio/", ignoreCase = true)) {
                    val rawBytes = Base64.decode(b64, Base64.DEFAULT)
                    val (pcm, rate) = extractPcmAndSampleRate(rawBytes, mime)
                    if (pcm.isNotEmpty()) {
                        return GeminiTtsAudio(
                            pcmBytes = pcm,
                            sampleRateHz = rate,
                            modelUsed = model
                        )
                    }
                }
            }
            throw GeminiEmptyResponseException("TTS response me playable PCM audio nahi mila.")
        }
    }

    private fun extractPcmAndSampleRate(rawBytes: ByteArray, mimeType: String): Pair<ByteArray, Int> {
        val parsedRate = Regex("rate=(\\d+)", RegexOption.IGNORE_CASE)
            .find(mimeType)?.groupValues?.getOrNull(1)?.toIntOrNull()
        // If wrapped in a standard RIFF/WAV container, parse sample rate from header and strip header bytes
        if (rawBytes.size > 44 &&
            rawBytes[0] == 'R'.code.toByte() &&
            rawBytes[1] == 'I'.code.toByte() &&
            rawBytes[2] == 'F'.code.toByte() &&
            rawBytes[3] == 'F'.code.toByte()
        ) {
            val wavRate = (rawBytes[24].toInt() and 0xFF) or
                ((rawBytes[25].toInt() and 0xFF) shl 8) or
                ((rawBytes[26].toInt() and 0xFF) shl 16) or
                ((rawBytes[27].toInt() and 0xFF) shl 24)
            // Find 'data' subchunk offset cleanly
            var dataStart = 44
            var pos = 12
            while (pos + 8 <= rawBytes.size) {
                val isData = rawBytes[pos] == 'd'.code.toByte() &&
                    rawBytes[pos + 1] == 'a'.code.toByte() &&
                    rawBytes[pos + 2] == 't'.code.toByte() &&
                    rawBytes[pos + 3] == 'a'.code.toByte()
                val chunkSize = (rawBytes[pos + 4].toInt() and 0xFF) or
                    ((rawBytes[pos + 5].toInt() and 0xFF) shl 8) or
                    ((rawBytes[pos + 6].toInt() and 0xFF) shl 16) or
                    ((rawBytes[pos + 7].toInt() and 0xFF) shl 24)
                if (isData) {
                    dataStart = (pos + 8).coerceAtMost(rawBytes.size)
                    break
                }
                if (chunkSize < 0) break
                pos += 8 + chunkSize
            }
            val safeRate = if (wavRate in 8_000..48_000) wavRate else (parsedRate ?: 24_000)
            return rawBytes.copyOfRange(dataStart, rawBytes.size) to safeRate
        }
        return rawBytes to (parsedRate ?: 24_000)
    }

    fun parseJsonObject(rawText: String): JSONObject {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        return try {
            JSONObject(cleaned)
        } catch (_: Exception) {
            val start = cleaned.indexOf('{')
            val end = cleaned.lastIndexOf('}')
            if (start >= 0 && end > start) {
                JSONObject(cleaned.substring(start, end + 1))
            } else {
                throw IllegalStateException("AI response valid JSON format me nahi mila.")
            }
        }
    }
}

internal fun formatAiErrorInHindi(error: Throwable): String {
    if (error is MissingGeminiApiKeyException) {
        return error.message
            ?: "Gemini API Key set nahi hai — kripya AI Studio Secrets panel me GEMINI_API_KEY add karein."
    }

    val apiKey = runCatching { (BuildConfig.GEMINI_API_KEY as? String).orEmpty().trim() }.getOrDefault("")
    fun redact(text: String): String =
        if (apiKey.isNotEmpty()) text.replace(apiKey, "***") else text

    val causes = generateSequence(error) { it.cause }.toList()
    val rawMessage = redact(
        causes.mapNotNull { it.message?.takeIf { msg -> msg.isNotBlank() } }
            .firstOrNull()
            ?: error.localizedMessage
            ?: error::class.java.simpleName
    )
    val lower = causes.joinToString(" | ") { "${it::class.java.simpleName}: ${it.message.orEmpty()}" }.lowercase()

    if (error is GeminiRestException) {
        return when {
            error.httpCode == 400 && ("api key" in lower || "api_key_invalid" in lower) ->
                "Gemini API Key invalid hai ($rawMessage) — kripya AI Studio Secrets panel me sahi GEMINI_API_KEY check karein."
            error.httpCode == 401 || error.httpCode == 403 ->
                "Gemini API permission error (HTTP ${error.httpCode}: $rawMessage) — kripya apna GEMINI_API_KEY aur Gemini API access check karein."
            error.httpCode == 503 || error.apiStatus.equals("UNAVAILABLE", ignoreCase = true) || "high demand" in lower || "overloaded" in lower ->
                "AI server par abhi zyada traffic hai (HTTP 503). Sabhi available Gemini models busy hain — kripya 5-10 second baad dubara koshish karein."
            error.httpCode == 429 || "resource_exhausted" in lower || "quota" in lower ->
                "AI service abhi busy / quota limit par hai ($rawMessage). Kripya thodi der baad dubara prayas karein."
            else ->
                "AI server error (HTTP ${error.httpCode}: $rawMessage) — kripya thodi der baad dubara try karein."
        }
    }

    return when {
        "timeout" in lower ->
            "AI response timeout ho gaya ($rawMessage). Kripya internet check karke dubara try karein."
        "unknownhost" in lower || "connect" in lower || "network" in lower || "unreachable" in lower || "ioexception" in lower ->
            "Internet connection nahi hai ya Gemini server se sampark nahi ho paya ($rawMessage). Kripya internet check karein."
        "quota" in lower || "429" in lower || "resource_exhausted" in lower ->
            "AI service abhi busy / quota limit par hai ($rawMessage). Kripya thodi der baad dubara prayas karein."
        "api key" in lower || "api_key_invalid" in lower ->
            "Gemini API Key invalid hai ($rawMessage) — kripya AI Studio Secrets panel me sahi GEMINI_API_KEY check karein."
        else ->
            "AI error ($rawMessage) — kripya internet check karke dubara koshish karein."
    }
}
