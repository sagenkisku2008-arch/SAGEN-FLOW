package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [VideoCreationEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SagenDatabase : RoomDatabase() {
    abstract fun videoCreationDao(): VideoCreationDao

    companion object {
        @Volatile
        private var INSTANCE: SagenDatabase? = null

        fun getInstance(context: Context): SagenDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SagenDatabase::class.java,
                    "sagen_ai_video.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
