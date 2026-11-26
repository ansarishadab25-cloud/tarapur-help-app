package com.example.data.cache

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AiQueryCacheDao {

    @Query("SELECT * FROM ai_query_cache WHERE normalizedQuery = :normalizedQuery LIMIT 1")
    suspend fun getCachedQuery(normalizedQuery: String): AiQueryCacheEntity?

    @Query("SELECT * FROM ai_query_cache ORDER BY hitCount DESC, lastUsedAtMillis DESC LIMIT :limit")
    fun observeFrequentQueries(limit: Int = 6): Flow<List<AiQueryCacheEntity>>

    @Query("SELECT * FROM ai_query_cache ORDER BY lastUsedAtMillis DESC LIMIT :limit")
    fun observeRecentSearches(limit: Int = 8): Flow<List<AiQueryCacheEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedQuery(entity: AiQueryCacheEntity)

    @Query(
        "UPDATE ai_query_cache SET hitCount = hitCount + 1, lastUsedAtMillis = :nowMillis " +
            "WHERE normalizedQuery = :normalizedQuery"
    )
    suspend fun incrementHitCount(normalizedQuery: String, nowMillis: Long)

    @Query("DELETE FROM ai_query_cache WHERE normalizedQuery = :normalizedQuery")
    suspend fun deleteCachedQuery(normalizedQuery: String)

    @Query(
        "DELETE FROM ai_query_cache WHERE normalizedQuery NOT IN (" +
            "SELECT normalizedQuery FROM ai_query_cache ORDER BY hitCount DESC, lastUsedAtMillis DESC LIMIT :maxEntries)"
    )
    suspend fun pruneOldEntries(maxEntries: Int = 60)

    @Query("DELETE FROM ai_query_cache")
    suspend fun clearAll()
}
