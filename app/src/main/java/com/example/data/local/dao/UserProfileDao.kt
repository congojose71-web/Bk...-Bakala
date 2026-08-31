package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.UserProfileEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for User Profiles (Passenger and Driver).
 */
@Dao
interface UserProfileDao {

    @Query("SELECT * FROM user_profiles WHERE role = :role LIMIT 1")
    fun getProfileByRole(role: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE id = :id")
    suspend fun getProfileById(id: String): UserProfileEntity?

    @Query("SELECT * FROM user_profiles")
    fun getAllProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT COUNT(*) FROM user_profiles")
    suspend fun countProfiles(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<UserProfileEntity>)

    @Query("DELETE FROM user_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: String)

    @Query("DELETE FROM user_profiles")
    suspend fun clearAllProfiles()
}
