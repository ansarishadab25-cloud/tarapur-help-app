package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

internal class MissingGeminiApiKeyException(message: String) : IllegalStateException(message)

internal class GeminiRestException(
    val httpCode: Int,
    val apiStatus: String?,
    message: String
) : Exception(message)

internal object GeminiRestClient {
    private const val TAG = "GeminiRestClient"
    private const val MODEL_ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"
    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 45_000
    private const val REQUEST_TIMEOUT_MS = 60_000L

    private fun resolveApiKey(): String {
        val key = BuildConfig.GEMINI_API_KEY.trim()
        val lower = key.lowercase()
        val isPlaceholder = key.isBlank() ||
            lower == "null" ||
            lower == "gemini_api_key_default_value" ||
            lower.startsWith("your_") ||
            "placeholder" in lower ||
            "replace_me" in lower
        if (isPlaceholder) {
            throw MissingGeminiApiKeyException(
                "Gemini API Key set nahi hai — kripya AI Studio ke Secrets panel me GEMINI_API_KEY add karke app dobara build karein."
            )
        }
        return key
    }

    suspend fun generateJsonText(
        prompt: String,
        temperature: Double = 0.25
    ): String {
        val apiKey = resolveApiKey()
        return withTimeout(REQUEST_TIMEOUT_MS) {
            withContext(Dispatchers.IO) {
                executeGenerateContent(
                    apiKey = apiKey,
                    prompt = prompt,
                    temperature = temperature
                )
            }
        }
    }

    private fun executeGenerateContent(
        apiKey: String,
        prompt: String,
        temperature: Double
    ): String {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val url = URL("$MODEL_ENDPOINT?key=$encodedKey")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doInput = true
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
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
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", temperature)
                    put("responseMimeType", "application/json")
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
                Log.e(
                    TAG,
                    "Gemini REST API failed with HTTP $statusCode (status=${apiStatus ?: "UNKNOWN"}): $apiMessage"
                )
                throw GeminiRestException(
                    httpCode = statusCode,
                    apiStatus = apiStatus,
                    message = apiMessage.ifBlank { "HTTP $statusCode" }
                )
            }

            val responseJson = JSONObject(responseBody)
            val candidates = responseJson.optJSONArray("candidates")
                ?: throw IllegalStateException("AI response me candidates nahi mile.")
            if (candidates.length() == 0) {
                val blockReason = responseJson.optJSONObject("promptFeedback")?.optString("blockReason", "")
                val detail = if (!blockReason.isNullOrBlank()) " ($blockReason)" else ""
                throw IllegalStateException("AI se koi jawab nahi mila$detail.")
            }

            val firstCandidate = candidates.optJSONObject(0)
            val parts = firstCandidate?.optJSONObject("content")?.optJSONArray("parts")
            val text = extractTextFromParts(parts).trim()
            if (text.isBlank()) {
                throw IllegalStateException("AI se khali response mila. Kripya dubara prayas karein.")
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
            return parts.optJSONObject(0)?.optString("text", "").orEmpty()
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

    val apiKey = BuildConfig.GEMINI_API_KEY.trim()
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
