package com.example.model

import com.example.R

enum class AppMode {
    PASSENGER,
    DRIVER,
    ADMIN
}

enum class PassengerScreenState {
    SPLASH,
    LOGIN,
    REGISTER_CONTACT,
    REGISTER_OTP,
    REGISTER_DETAILS,
    HOME,
    SEARCH_DESTINATION,
    CONFIRM_RIDE,
    SEARCHING_DRIVER,
    DRIVER_ASSIGNED,
    RIDE_IN_PROGRESS,
    RIDE_COMPLETED,
    PROFILE,
    HISTORY
}

enum class DriverScreenState {
    REGISTER_CONTACT,
    REGISTER_OTP,
    REGISTER_DETAILS,
    HOME,
    INCOMING_REQUEST,
    EN_ROUTE,
    ENTER_PIN,
    TRIP_IN_PROGRESS,
    TRIP_COMPLETED,
    EARNINGS,
    PROFILE
}

enum class AdminTab(val title: String) {
    DASHBOARD("Dashboard"),
    VIAGENS("Viagens"),
    MOTORISTAS("Motoristas"),
    PASSAGEIROS("Passageiros"),
    FINANCEIRO("Financeiro"),
    TARIFAS("Tarifas"),
    SEGURANCA("Segurança")
}

enum class RideCategory(
    val title: String,
    val subtitle: String,
    val baseMultiplier: Double,
    val iconName: String
) {
    BAKALA_GO(
        title = "BAKALA Go",
        subtitle = "Econômico, rápido e diário",
        baseMultiplier = 1.0,
        iconName = "car"
    ),
    BAKALA_COMFORT(
        title = "BAKALA Comfort",
        subtitle = "Carros mais novos e espaço extra",
        baseMultiplier = 1.4,
        iconName = "car_comfort"
    ),
    BAKALA_BUSINESS(
        title = "BAKALA Business",
        subtitle = "Veículos executivos com motoristas top",
        baseMultiplier = 2.0,
        iconName = "car_business"
    )
}

data class LuandaLocation(
    val id: String,
    val name: String,
    val municipality: String,
    val distanceKm: Double,
    val etaMinutes: Int,
    val normX: Float, // Normalized 0..1 for visual Luanda canvas map
    val normY: Float
)

data class DriverProfile(
    val id: String,
    val firstName: String = "Carlos",
    val lastName: String = "Manuel",
    val name: String = "Carlos Manuel",
    val phone: String = "+244 924 112 334",
    val email: String = "carlos.manuel@bakala.ao",
    val address: String = "Rua N'gola Kiluanje, 88",
    val municipality: String = "Rangel, Luanda",
    val emergencyContactName: String = "Esperança Manuel (Esposa)",
    val emergencyContactPhone: String = "+244 923 111 222",
    val vehicle: String = "Toyota Corolla",
    val plate: String = "LD-24-XX",
    val vehicleModel: String = "Toyota Corolla",
    val vehicleColor: String = "Prata",
    val vehicleYear: Int = 2021,
    val rating: Double = 4.9,
    val photoDrawable: Int = R.drawable.avatar_carlos_1788170404621,
    val completedTrips: Int = 12,
    val earningsTodayKz: Long = 32500,
    val isOnline: Boolean = true,
    val status: String = "Online",
    val acceptanceRatePercent: Int = 96,
    val cancellationRatePercent: Int = 2,
    val documentStatus: String = "Verificado",
    val joinDate: String = "Jan 2025"
)

data class PassengerProfile(
    val id: String = "user_deny",
    val firstName: String = "Deny",
    val lastName: String = "Kiala",
    val name: String = "Deny Kiala",
    val phone: String = "+244 923 456 789",
    val email: String = "deny.kiala@bakala.ao",
    val address: String = "Av. Revolução de Outubro, 142",
    val municipality: String = "Maianga, Luanda",
    val emergencyContactName: String = "Maria Kiala (Irmã)",
    val emergencyContactPhone: String = "+244 912 345 678",
    val rating: Double = 4.9,
    val avatarDrawable: Int = R.drawable.avatar_deny_1788170418600,
    val totalTrips: Int = 38,
    val totalSpentKz: Long = 98500,
    val preferredPayment: String = "Multicaixa Express",
    val memberSince: String = "Fev 2025"
)

enum class RideStatus {
    IDLE,
    SEARCHING,
    DRIVER_ASSIGNED,
    DRIVER_ARRIVED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}

data class ActiveRide(
    val id: String = "#BK-7394",
    val passengerName: String = "Deny",
    val passengerPhone: String = "+244 923 456 789",
    val driver: DriverProfile,
    val origin: LuandaLocation,
    val destination: LuandaLocation,
    val category: RideCategory = RideCategory.BAKALA_GO,
    val distanceKm: Double = 8.4,
    val estimatedMinutes: Int = 18,
    val priceKz: Long = 2500,
    val commissionKz: Long = 375,
    val driverEarnKz: Long = 2125,
    val securityPin: String = "7394",
    val status: RideStatus = RideStatus.IDLE,
    val progress: Float = 0f, // 0.0 to 1.0 along route
    val timeRemainingMin: Int = 18,
    val distanceRemainingKm: Double = 8.4
)

data class TripHistoryItem(
    val id: String,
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
    val durationMinutes: Int = 18
)

data class CategoryTariffDetail(
    val category: RideCategory,
    val baseFareKz: Long,
    val pricePerKmKz: Long,
    val pricePerMinKz: Long,
    val minFareKz: Long,
    val cancellationFeeKz: Long = 500
)

data class RouteDemandStat(
    val routeName: String,
    val tripsCount: Int,
    val avgPriceKz: Long,
    val demandLevel: String
)

data class HourlyDemandStat(
    val hourRange: String,
    val tripsEstimate: Int,
    val isPeak: Boolean
)

data class PaymentDistributionStat(
    val method: String,
    val percentage: Int,
    val volumeKz: Long
)

data class AdminPlatformMetrics(
    val tripsToday: Int = 1284,
    val driversOnline: Int = 327,
    val activePassengers: Int = 4892,
    val revenueTodayKz: Long = 3800000,
    val completionRatePercent: Double = 94.7,
    val baseFareKz: Long = 500,
    val pricePerKmKz: Long = 150,
    val pricePerMinKz: Long = 50,
    val bakalaCommissionPercent: Int = 15,
    val dynamicSurgeMultiplier: Double = 1.0
)

data class NearbyVehicle(
    val id: String,
    val x: Float,
    val y: Float,
    val angle: Float,
    val category: RideCategory
)
