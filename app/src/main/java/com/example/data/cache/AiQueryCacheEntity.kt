package com.example.data.cache

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_query_cache")
data class AiQueryCacheEntity(
    @PrimaryKey
    val normalizedQuery: String,
    val originalQuery: String,
    val departmentId: String,
    val shortHindiAnswer: String,
    val emailSubject: String,
    val hitCount: Int = 1,
    val cachedAtMillis: Long = System.currentTimeMillis(),
    val lastUsedAtMillis: Long = System.currentTimeMillis()
)
