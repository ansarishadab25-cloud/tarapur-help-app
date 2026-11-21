package com.example.data.offline

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        OfflineContactEntity::class,
        OfflineGlossaryEntity::class,
        OfflineLandStepEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class OfflineGuideDatabase : RoomDatabase() {
    abstract fun offlineGuideDao(): OfflineGuideDao

    companion object {
        @Volatile
        private var INSTANCE: OfflineGuideDatabase? = null

        fun getInstance(context: Context): OfflineGuideDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OfflineGuideDatabase::class.java,
                    "tarapur_offline_guide.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
