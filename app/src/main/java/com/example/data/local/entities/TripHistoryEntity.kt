package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TripHistoryItem

/**
 * Room database entity storing trip history items locally for offline availability.
 */
@Entity(tableName = "trip_histories")
data class TripHistoryEntity(
    @PrimaryKey val id: String,
    val origin: String,
    val destination: String,
    val priceKz: Long,
    val dateTime: String,
    val status: String,
    val driverName: String,
    val category: String,
    val rating: Int = 5,
    val passengerName: String = "Deny",
    val paymentMethod: String = "Multicaixa Express",
    val distanceKm: Double = 8.4,
    val durationMinutes: Int = 18,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toTripHistoryItem(): TripHistoryItem {
        return TripHistoryItem(
            id = id,
            origin = origin,
            destination = destination,
            priceKz = priceKz,
            dateTime = dateTime,
            status = status,
            driverName = driverName,
            category = category,
            rating = rating,
            passengerName = passengerName,
            paymentMethod = paymentMethod,
            distanceKm = distanceKm,
            durationMinutes = durationMinutes
        )
    }

    companion object {
        fun fromTripHistoryItem(item: TripHistoryItem, timestamp: Long = System.currentTimeMillis()): TripHistoryEntity {
            return TripHistoryEntity(
                id = item.id,
                origin = item.origin,
                destination = item.destination,
                priceKz = item.priceKz,
                dateTime = item.dateTime,
                status = item.status,
                driverName = item.driverName,
                category = item.category,
                rating = item.rating,
                passengerName = item.passengerName,
                paymentMethod = item.paymentMethod,
                distanceKm = item.distanceKm,
                durationMinutes = item.durationMinutes,
                createdAt = timestamp
            )
        }
    }
}
