package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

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

internal object GeminiRestClient {
    private const val TAG = "GeminiRestClient"
    private const val BASE_MODELS_URL =
        "https://generativelanguage.googleapis.com/v1beta/models"
    private const val CONNECT_TIMEOUT_MS = 6_000
    private const val READ_TIMEOUT_MS = 12_000
    private const val DISCOVERY_TIMEOUT_MS = 4_000
    private const val REQUEST_TIMEOUT_MS = 28_000L
    private const val DEFAULT_MAX_OUTPUT_TOKENS = 2048
    private const val DISCOVERY_CACHE_TTL_MS = 10 * 60 * 1000L

    // Ordered from fastest low-latency Gemini models to fallback flash models.
    private val DEFAULT_MODEL_CANDIDATES: List<String> = listOf(
        "gemini-3.5-flash-lite",
        "gemini-3.5-flash",
        "gemini-flash-lite-latest",
        "gemini-flash-latest",
        "gemini-3-flash-preview"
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
    private var lastWorkingModel: String? = null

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
        return "2.5-flash" in lower &&
            "pro" !in lower &&
            model !in sessionNoThinkingConfigModels
    }

    suspend fun generateJsonText(
        prompt: String,
        temperature: Double = 0.25,
        maxOutputTokens: Int = DEFAULT_MAX_OUTPUT_TOKENS
    ): String = withContext(Dispatchers.IO) {
        val apiKey = resolveApiKey()
        withTimeout(REQUEST_TIMEOUT_MS) {
            val triedInPass = mutableSetOf<String>()
            val busyModels = mutableListOf<String>()
            var lastTransientError: Throwable? = null
            var lastError: Throwable? = null
            var discoveryAttemptedThisCall = false

            // Pass 1: Walk known + cached models; dynamically discover live models on first failure.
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
                    lastWorkingModel = model
                    return@withTimeout result
                } catch (e: CancellationException) {
                    throw e
                } catch (e: GeminiEmptyResponseException) {
                    lastError = e
                    busyModels.add(model)
                    if (lastWorkingModel == model) lastWorkingModel = null
                    Log.w(TAG, "Empty/invalid response from $model (finishReason=${e.finishReason}): ${e.message}; rotating model.")
                    if (!discoveryAttemptedThisCall) {
                        discoveryAttemptedThisCall = true
                        discoverAndEnqueueLiveModels(apiKey, triedInPass, queue, index)
                    }
                    if (index < queue.size) {
                        delay(50L)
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
                        if (lastWorkingModel == model) lastWorkingModel = null
                        Log.w(TAG, "Model $model incompatible or unavailable (HTTP ${e.httpCode}); skipping.")
                    } else if (isTransientRestError(e)) {
                        lastTransientError = e
                        busyModels.add(model)
                        if (lastWorkingModel == model) lastWorkingModel = null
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
                        delay(50L)
                    }
                } catch (e: SocketTimeoutException) {
                    lastError = e
                    lastTransientError = e
                    busyModels.add(model)
                    if (lastWorkingModel == model) lastWorkingModel = null
                    Log.w(TAG, "Socket timeout on $model; rotating to next model.")
                    if (index < queue.size) {
                        delay(50L)
                    }
                }
            }

            // Pass 2: One quick retry on top busy model in case of brief spike.
            for (retryModel in busyModels.distinct().take(1)) {
                delay(400L)
                try {
                    val result = executeWithFallback(
                        model = retryModel,
                        apiKey = apiKey,
                        prompt = prompt,
                        temperature = temperature,
                        maxOutputTokens = maxOutputTokens
                    )
                    lastWorkingModel = retryModel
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
        maxOutputTokens: Int = 1024
    ): GeminiGroundedResponse = withContext(Dispatchers.IO) {
        val apiKey = resolveApiKey()
        withTimeout(REQUEST_TIMEOUT_MS) {
            val groundedQueue = LinkedHashSet<String>().apply {
                listOf(
                    "gemini-3.5-flash",
                    "gemini-3.5-flash-lite",
                    "gemini-flash-latest",
                    "gemini-flash-lite-latest",
                    "gemini-3-flash-preview"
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
                        enableGoogleSearch = true
                    )
                    lastWorkingModel = model
                    return@withTimeout result
                } catch (e: CancellationException) {
                    throw e
                } catch (e: GeminiRestException) {
                    lastError = e
                    if (isApiKeyOrAuthError(e)) throw e
                    val isModelMissing = e.httpCode == 404 ||
                        e.apiStatus.equals("NOT_FOUND", ignoreCase = true)
                    if (isModelMissing) {
                        sessionUnavailableModels.add(model)
                        if (lastWorkingModel == model) lastWorkingModel = null
                    }
                    Log.w(TAG, "Grounded search failed on $model (HTTP ${e.httpCode}): ${e.message}")
                    if (e.httpCode == 400) {
                        // Try once without google_search tool if model rejects search tool
                        try {
                            return@withTimeout executeGroundedGenerateContent(
                                model = model,
                                apiKey = apiKey,
                                prompt = prompt,
                                temperature = temperature,
                                maxOutputTokens = maxOutputTokens,
                                enableGoogleSearch = false
                            )
                        } catch (_: Exception) {
                            // Continue to next model
                        }
                    }
                    if (!discoveryAttempted) {
                        discoveryAttempted = true
                        discoverAndEnqueueLiveModels(apiKey, tried, groundedQueue, index)
                    }
                    delay(80L)
                } catch (e: Exception) {
                    lastError = e
                    Log.w(TAG, "Grounded search error on $model: ${e.message}")
                    delay(80L)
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
        enableGoogleSearch: Boolean
    ): GeminiGroundedResponse {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val endpoint = "$BASE_MODELS_URL/$model:generateContent"
        val url = URL("$endpoint?key=$encodedKey")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = 16_000
            doInput = true
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
        }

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

        val requestBody = JSONObject().apply {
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
                }
            )
        }.toString()

        try {
            OutputStreamWriter(connection.outputStream, StandardCharsets.UTF_8).use { writer ->
                writer.write(requestBody)
                writer.flush()
            }

            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = stream?.use { input ->
                BufferedReader(InputStreamReader(input, StandardCharsets.UTF_8)).readText()
            }.orEmpty()

            if (statusCode !in 200..299) {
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
        } finally {
            connection.disconnect()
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
        val url = URL("$BASE_MODELS_URL?pageSize=100&key=$encodedKey")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = DISCOVERY_TIMEOUT_MS
            readTimeout = DISCOVERY_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }

        return try {
            val statusCode = connection.responseCode
            if (statusCode !in 200..299) {
                Log.w(TAG, "Model discovery HTTP $statusCode; continuing with default list.")
                emptyList()
            } else {
                val body = connection.inputStream?.use { input ->
                    BufferedReader(InputStreamReader(input, StandardCharsets.UTF_8)).readText()
                }.orEmpty()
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

                // Prioritize stable flash -> flash-lite -> pro models (newest versions first)
                val ranked = candidates.distinct().sortedWith(
                    compareBy<String> { name ->
                        val l = name.lowercase()
                        when {
                            "flash" in l && "lite" !in l && "exp" !in l && "preview" !in l -> 0
                            "flash-lite" in l && "exp" !in l -> 1
                            "flash" in l -> 2
                            "pro" in l && "exp" !in l -> 3
                            else -> 4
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
        } finally {
            connection.disconnect()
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
        val endpoint = "$BASE_MODELS_URL/$model:generateContent"
        val url = URL("$endpoint?key=$encodedKey")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doInput = true
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
        }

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

        val requestBody = JSONObject().apply {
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

        try {
            OutputStreamWriter(connection.outputStream, StandardCharsets.UTF_8).use { writer ->
                writer.write(requestBody)
                writer.flush()
            }

            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseBody = stream?.use { input ->
                BufferedReader(InputStreamReader(input, StandardCharsets.UTF_8)).readText()
            }.orEmpty()

            if (statusCode !in 200..299) {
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
        } finally {
            connection.disconnect()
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
