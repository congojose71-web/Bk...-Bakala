package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.DriverProfile
import com.example.model.PassengerProfile

/**
 * Room database entity storing critical user profile details (both Passenger and Driver)
 * for offline persistence in the BAKALA ecosystem.
 */
@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val role: String, // "PASSENGER" or "DRIVER"
    val firstName: String,
    val lastName: String,
    val name: String,
    val phone: String,
    val email: String,
    val address: String,
    val municipality: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val rating: Double = 4.9,
    val totalTrips: Int = 0,
    val totalSpentKz: Long = 0L,
    val earningsTodayKz: Long = 0L,
    val preferredPayment: String = "Multicaixa Express",
    val memberSince: String = "Fev 2025",
    val vehicleModel: String = "",
    val vehiclePlate: String = "",
    val vehicleColor: String = "Prata",
    val vehicleYear: Int = 2021,
    val isOnline: Boolean = true,
    val documentStatus: String = "Verificado",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toPassengerProfile(): PassengerProfile {
        return PassengerProfile(
            id = id,
            firstName = firstName,
            lastName = lastName,
            name = name,
            phone = phone,
            email = email,
            address = address,
            municipality = municipality,
            emergencyContactName = emergencyContactName,
            emergencyContactPhone = emergencyContactPhone,
            rating = rating,
            totalTrips = totalTrips,
            totalSpentKz = totalSpentKz,
            preferredPayment = preferredPayment,
            memberSince = memberSince
        )
    }

    fun toDriverProfile(): DriverProfile {
        return DriverProfile(
            id = id,
            firstName = firstName,
            lastName = lastName,
            name = name,
            phone = phone,
            email = email,
            address = address,
            municipality = municipality,
            emergencyContactName = emergencyContactName,
            emergencyContactPhone = emergencyContactPhone,
            vehicle = vehicleModel.ifBlank { "Toyota Corolla" },
            plate = vehiclePlate.ifBlank { "LD-24-XX" },
            vehicleModel = vehicleModel.ifBlank { "Toyota Corolla" },
            vehicleColor = vehicleColor.ifBlank { "Prata" },
            vehicleYear = vehicleYear,
            rating = rating,
            completedTrips = totalTrips,
            earningsTodayKz = earningsTodayKz,
            isOnline = isOnline,
            status = if (isOnline) "Online" else "Offline",
            documentStatus = documentStatus,
            joinDate = memberSince
        )
    }

    companion object {
        fun fromPassengerProfile(profile: PassengerProfile): UserProfileEntity {
            return UserProfileEntity(
                id = profile.id,
                role = "PASSENGER",
                firstName = profile.firstName,
                lastName = profile.lastName,
                name = profile.name,
                phone = profile.phone,
                email = profile.email,
                address = profile.address,
                municipality = profile.municipality,
                emergencyContactName = profile.emergencyContactName,
                emergencyContactPhone = profile.emergencyContactPhone,
                rating = profile.rating,
                totalTrips = profile.totalTrips,
                totalSpentKz = profile.totalSpentKz,
                preferredPayment = profile.preferredPayment,
                memberSince = profile.memberSince,
                updatedAt = System.currentTimeMillis()
            )
        }

        fun fromDriverProfile(profile: DriverProfile): UserProfileEntity {
            return UserProfileEntity(
                id = profile.id,
                role = "DRIVER",
                firstName = profile.firstName,
                lastName = profile.lastName,
                name = profile.name,
                phone = profile.phone,
                email = profile.email,
                address = profile.address,
                municipality = profile.municipality,
                emergencyContactName = profile.emergencyContactName,
                emergencyContactPhone = profile.emergencyContactPhone,
                rating = profile.rating,
                totalTrips = profile.completedTrips,
                earningsTodayKz = profile.earningsTodayKz,
                vehicleModel = profile.vehicleModel,
                vehiclePlate = profile.plate,
                vehicleColor = profile.vehicleColor,
                vehicleYear = profile.vehicleYear,
                isOnline = profile.isOnline,
                documentStatus = profile.documentStatus,
                memberSince = profile.joinDate,
                updatedAt = System.currentTimeMillis()
            )
        }
    }
}
