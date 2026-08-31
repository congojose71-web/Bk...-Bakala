package com.example.data.repository

import com.example.data.MockMobilityData
import com.example.data.local.dao.TripHistoryDao
import com.example.data.local.dao.UserProfileDao
import com.example.data.local.entities.TripHistoryEntity
import com.example.data.local.entities.UserProfileEntity
import com.example.model.DriverProfile
import com.example.model.PassengerProfile
import com.example.model.TripHistoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository pattern implementation for managing offline-first data in Room.
 * Handles Passenger Profile, Driver Profile, and Trip Histories with automatic seeding.
 */
class BakalaOfflineRepository(
    private val userProfileDao: UserProfileDao,
    private val tripHistoryDao: TripHistoryDao
) {

    val passengerProfile: Flow<PassengerProfile?> = userProfileDao
        .getProfileByRole("PASSENGER")
        .map { it?.toPassengerProfile() }

    val driverProfile: Flow<DriverProfile?> = userProfileDao
        .getProfileByRole("DRIVER")
        .map { it?.toDriverProfile() }

    val allTrips: Flow<List<TripHistoryItem>> = tripHistoryDao
        .getAllTrips()
        .map { list -> list.map { it.toTripHistoryItem() } }

    /**
     * Seeds initial default Luanda profiles and recent trips on first run if database is empty.
     */
    suspend fun seedInitialDataIfEmpty() {
        if (userProfileDao.countProfiles() == 0) {
            val defaultPassenger = MockMobilityData.allPassengers[0]
            val defaultDriver = MockMobilityData.defaultDriver

            userProfileDao.insertProfiles(
                listOf(
                    UserProfileEntity.fromPassengerProfile(defaultPassenger),
                    UserProfileEntity.fromDriverProfile(defaultDriver)
                )
            )
        }

        if (tripHistoryDao.countTrips() == 0) {
            val defaultTrips = MockMobilityData.defaultPassengerHistory.mapIndexed { index, item ->
                TripHistoryEntity.fromTripHistoryItem(
                    item = item,
                    timestamp = System.currentTimeMillis() - (index * 3600000L * 4)
                )
            }
            tripHistoryDao.insertTrips(defaultTrips)
        }
    }

    /**
     * Saves or updates a Passenger Profile offline in Room.
     */
    suspend fun savePassengerProfile(profile: PassengerProfile) {
        userProfileDao.insertOrUpdateProfile(UserProfileEntity.fromPassengerProfile(profile))
    }

    /**
     * Saves or updates a Driver Profile offline in Room.
     */
    suspend fun saveDriverProfile(profile: DriverProfile) {
        userProfileDao.insertOrUpdateProfile(UserProfileEntity.fromDriverProfile(profile))
    }

    /**
     * Saves a new completed trip history item offline in Room.
     */
    suspend fun saveTrip(trip: TripHistoryItem) {
        tripHistoryDao.insertTrip(TripHistoryEntity.fromTripHistoryItem(trip))
    }

    /**
     * Deletes a trip by id.
     */
    suspend fun deleteTrip(id: String) {
        tripHistoryDao.deleteTripById(id)
    }

    /**
     * Clears all trips.
     */
    suspend fun clearAllTrips() {
        tripHistoryDao.clearAllTrips()
    }
}
