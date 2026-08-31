package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.TripHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for Trip History records.
 */
@Dao
interface TripHistoryDao {

    @Query("SELECT * FROM trip_histories ORDER BY createdAt DESC")
    fun getAllTrips(): Flow<List<TripHistoryEntity>>

    @Query("SELECT * FROM trip_histories WHERE id = :id")
    suspend fun getTripById(id: String): TripHistoryEntity?

    @Query("SELECT COUNT(*) FROM trip_histories")
    suspend fun countTrips(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrips(trips: List<TripHistoryEntity>)

    @Query("DELETE FROM trip_histories WHERE id = :id")
    suspend fun deleteTripById(id: String)

    @Query("DELETE FROM trip_histories")
    suspend fun clearAllTrips()
}
