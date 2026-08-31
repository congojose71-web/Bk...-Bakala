package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.TripHistoryDao
import com.example.data.local.dao.UserProfileDao
import com.example.data.local.entities.TripHistoryEntity
import com.example.data.local.entities.UserProfileEntity

/**
 * Local offline Room database for the BAKALA Mobility platform.
 * Persists user profiles, driver profiles, and trip histories.
 */
@Database(
    entities = [
        UserProfileEntity::class,
        TripHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BakalaDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao
    abstract fun tripHistoryDao(): TripHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: BakalaDatabase? = null

        fun getDatabase(context: Context): BakalaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BakalaDatabase::class.java,
                    "bakala_offline_mobility.db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
