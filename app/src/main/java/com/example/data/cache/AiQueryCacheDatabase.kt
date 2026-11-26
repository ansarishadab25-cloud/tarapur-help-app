package com.example.data.cache

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AiQueryCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AiQueryCacheDatabase : RoomDatabase() {
    abstract fun aiQueryCacheDao(): AiQueryCacheDao

    companion object {
        @Volatile
        private var INSTANCE: AiQueryCacheDatabase? = null

        fun getInstance(context: Context): AiQueryCacheDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AiQueryCacheDatabase::class.java,
                    "tarapur_ai_query_cache.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
