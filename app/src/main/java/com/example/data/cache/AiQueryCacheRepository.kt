package com.example.data.cache

import com.example.data.TarapurAiAssistantResult
import com.example.data.TarapurAiAssistantService
import kotlinx.coroutines.flow.Flow

/**
 * Repository abstracting Room DAO access for caching frequently searched AI Tarapur Sahayak
 * queries so repeat questions load instantaneously without a network call.
 */
class AiQueryCacheRepository(
    private val dao: AiQueryCacheDao
) {
    val frequentQueries: Flow<List<AiQueryCacheEntity>> = dao.observeFrequentQueries(limit = 6)
    val recentSearches: Flow<List<AiQueryCacheEntity>> = dao.observeRecentSearches(limit = 8)

    fun normalizeQuery(rawQuery: String): String {
        return rawQuery
            .trim()
            .lowercase()
            .replace(Regex("[?!.,।\"'()\\-_/]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(200)
    }

    suspend fun findCachedAnswer(rawQuery: String): TarapurAiAssistantResult? {
        val key = normalizeQuery(rawQuery)
        if (key.length < 3) return null
        val cached = dao.getCachedQuery(key) ?: return null
        val now = System.currentTimeMillis()
        dao.incrementHitCount(key, now)
        val department = TarapurAiAssistantService.findDepartment(cached.departmentId)
        return TarapurAiAssistantResult(
            userQuery = rawQuery.trim(),
            department = department,
            shortHindiAnswer = cached.shortHindiAnswer,
            emailSubject = cached.emailSubject,
            hindiApplication = "",
            isFromCache = true
        )
    }

    suspend fun saveAnswer(result: TarapurAiAssistantResult) {
        val key = normalizeQuery(result.userQuery)
        if (key.length < 3 || result.shortHindiAnswer.isBlank()) return
        val now = System.currentTimeMillis()
        val existing = dao.getCachedQuery(key)
        dao.upsertCachedQuery(
            AiQueryCacheEntity(
                normalizedQuery = key,
                originalQuery = result.userQuery.trim().take(200),
                departmentId = result.department.id,
                shortHindiAnswer = result.shortHindiAnswer.trim(),
                emailSubject = result.emailSubject.trim(),
                hitCount = (existing?.hitCount ?: 0) + 1,
                cachedAtMillis = existing?.cachedAtMillis ?: now,
                lastUsedAtMillis = now
            )
        )
        dao.pruneOldEntries(maxEntries = 60)
    }

    suspend fun deleteSearch(normalizedQuery: String) {
        dao.deleteCachedQuery(normalizedQuery)
    }

    suspend fun clearCache() {
        dao.clearAll()
    }
}
