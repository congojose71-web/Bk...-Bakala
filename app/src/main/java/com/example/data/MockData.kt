package com.example.data

import com.example.R
import com.example.model.*

/**
 * MockData.kt — Dados fictícios centralizados para simulação da plataforma de mobilidade BAKALA (Luanda, Angola).
 * Contém objetos de dados detalhados para motoristas, viagens recentes, tarifas de serviço e estatísticas do dashboard administrativo em Kwanzas (Kz).
 */
object MockData {

    // =========================================================================
    // 1. MOTORISTAS (DRIVERS)
    // =========================================================================
    val carlosManuel = DriverProfile(
        id = "drv_carlos",
        name = "Carlos Manuel",
        phone = "+244 924 112 334",
        vehicle = "Toyota Corolla",
        plate = "LD-24-XX",
        rating = 4.9,
        photoDrawable = R.drawable.avatar_carlos_1788170404621,
        completedTrips = 142,
        earningsTodayKz = 32500,
        isOnline = true,
        status = "Online",
        acceptanceRatePercent = 98,
        cancellationRatePercent = 1,
        vehicleYear = 2021,
        vehicleColor = "Prata",
        documentStatus = "Verificado",
        joinDate = "Nov 2024"
    )

    val joaoPedro = DriverProfile(
        id = "drv_joao",
        name = "João Pedro",
        phone = "+244 912 884 100",
        vehicle = "Hyundai Accent",
        plate = "LD-18-AA",
        rating = 4.8,
        completedTrips = 118,
        earningsTodayKz = 41200,
        isOnline = true,
        status = "Em viagem",
        acceptanceRatePercent = 95,
        cancellationRatePercent = 3,
        vehicleYear = 2020,
        vehicleColor = "Branco",
        documentStatus = "Verificado",
        joinDate = "Dez 2024"
    )

    val manuelAntonio = DriverProfile(
        id = "drv_manuel",
        name = "Manuel António",
        phone = "+244 933 551 229",
        vehicle = "Toyota Vitz",
        plate = "LD-92-ZK",
        rating = 4.7,
        completedTrips = 84,
        earningsTodayKz = 21800,
        isOnline = false,
        status = "Offline",
        acceptanceRatePercent = 91,
        cancellationRatePercent = 4,
        vehicleYear = 2019,
        vehicleColor = "Azul Escuro",
        documentStatus = "Verificado",
        joinDate = "Jan 2025"
    )

    val agostinhoNeto = DriverProfile(
        id = "drv_agostinho",
        name = "Agostinho Neto Jr.",
        phone = "+244 944 601 773",
        vehicle = "Kia Cerato",
        plate = "LD-05-MK",
        rating = 5.0,
        completedTrips = 210,
        earningsTodayKz = 52000,
        isOnline = true,
        status = "Online",
        acceptanceRatePercent = 99,
        cancellationRatePercent = 0,
        vehicleYear = 2022,
        vehicleColor = "Preto",
        documentStatus = "Verificado",
        joinDate = "Out 2024"
    )

    val franciscoBento = DriverProfile(
        id = "drv_francisco",
        name = "Francisco Bento",
        phone = "+244 928 339 012",
        vehicle = "Suzuki Swift",
        plate = "LD-44-TY",
        rating = 4.9,
        completedTrips = 97,
        earningsTodayKz = 29400,
        isOnline = true,
        status = "Online",
        acceptanceRatePercent = 94,
        cancellationRatePercent = 2,
        vehicleYear = 2021,
        vehicleColor = "Cinzento",
        documentStatus = "Verificado",
        joinDate = "Jan 2025"
    )

    val eduardoDomingos = DriverProfile(
        id = "drv_eduardo",
        name = "Eduardo Domingos",
        phone = "+244 921 554 887",
        vehicle = "Toyota RAV4",
        plate = "LD-77-GH",
        rating = 4.95,
        completedTrips = 165,
        earningsTodayKz = 48600,
        isOnline = true,
        status = "Em viagem",
        acceptanceRatePercent = 97,
        cancellationRatePercent = 1,
        vehicleYear = 2023,
        vehicleColor = "Branco Pérola",
        documentStatus = "Verificado",
        joinDate = "Nov 2024"
    )

    val antonioSebastiao = DriverProfile(
        id = "drv_antonio",
        name = "António Sebastião",
        phone = "+244 946 778 332",
        vehicle = "Mercedes-Benz C200",
        plate = "LD-11-VIP",
        rating = 5.0,
        completedTrips = 189,
        earningsTodayKz = 67000,
        isOnline = true,
        status = "Online",
        acceptanceRatePercent = 100,
        cancellationRatePercent = 0,
        vehicleYear = 2022,
        vehicleColor = "Preto Obsidiana",
        documentStatus = "Verificado",
        joinDate = "Set 2024"
    )

    val driversList: List<DriverProfile> = listOf(
        carlosManuel,
        joaoPedro,
        manuelAntonio,
        agostinhoNeto,
        franciscoBento,
        eduardoDomingos,
        antonioSebastiao
    )

    // =========================================================================
    // 2. VIAGENS RECENTES (RECENT TRIPS)
    // =========================================================================
    val recentTrips: List<TripHistoryItem> = listOf(
        TripHistoryItem(
            id = "#BK-7394",
            origin = "Maianga (Av. Revolução de Outubro)",
            destination = "Talatona (Pólo Financeiro)",
            priceKz = 2500L,
            dateTime = "Hoje — 09:42",
            status = "Em andamento",
            driverName = "Carlos Manuel",
            category = "BAKALA Go",
            passengerName = "Deny",
            paymentMethod = "Multicaixa Express",
            distanceKm = 8.4,
            durationMinutes = 18,
            rating = 5
        ),
        TripHistoryItem(
            id = "#BK-7393",
            origin = "Ingombota (Marginal)",
            destination = "Ilha do Cabo (Av. Murtala Mohamed)",
            priceKz = 2200L,
            dateTime = "Hoje — 09:40",
            status = "Em andamento",
            driverName = "João Pedro",
            category = "BAKALA Comfort",
            passengerName = "Maria Silva",
            paymentMethod = "Multicaixa Express",
            distanceKm = 5.2,
            durationMinutes = 12,
            rating = 5
        ),
        TripHistoryItem(
            id = "#BK-7392",
            origin = "Centralidade do Kilamba (Bloco A)",
            destination = "Morro Bento (Av. 21 de Janeiro)",
            priceKz = 4200L,
            dateTime = "Hoje — 09:35",
            status = "Concluída",
            driverName = "Agostinho Neto Jr.",
            category = "BAKALA Go",
            passengerName = "António Costa",
            paymentMethod = "Carteira BAKALA",
            distanceKm = 13.8,
            durationMinutes = 24,
            rating = 5
        ),
        TripHistoryItem(
            id = "#BK-7391",
            origin = "Talatona",
            destination = "Aeroporto Dr. Agostinho Neto (Bom Jesus)",
            priceKz = 8900L,
            dateTime = "Hoje — 09:28",
            status = "Concluída",
            driverName = "Francisco Bento",
            category = "BAKALA Business",
            passengerName = "Teresa Domingos",
            paymentMethod = "Multicaixa Express",
            distanceKm = 38.5,
            durationMinutes = 40,
            rating = 5
        ),
        TripHistoryItem(
            id = "#BK-7390",
            origin = "Maianga",
            destination = "Centralidade do Kilamba",
            priceKz = 4800L,
            dateTime = "Hoje — 09:12",
            status = "Cancelada",
            driverName = "Manuel António",
            category = "BAKALA Go",
            passengerName = "Paulo Kiala",
            paymentMethod = "Dinheiro",
            distanceKm = 18.6,
            durationMinutes = 32,
            rating = 0
        ),
        TripHistoryItem(
            id = "#BK-7389",
            origin = "Viana (Pólo Industrial)",
            destination = "Ingombota (Centro Histórico)",
            priceKz = 5400L,
            dateTime = "Hoje — 09:05",
            status = "Concluída",
            driverName = "Eduardo Domingos",
            category = "BAKALA Comfort",
            passengerName = "Lúcia Fernandes",
            paymentMethod = "Multicaixa Express",
            distanceKm = 19.5,
            durationMinutes = 35,
            rating = 5
        ),
        TripHistoryItem(
            id = "#BK-7388",
            origin = "Largo do Patriota",
            destination = "Talatona Shopping",
            priceKz = 1900L,
            dateTime = "Hoje — 08:58",
            status = "Concluída",
            driverName = "António Sebastião",
            category = "BAKALA Go",
            passengerName = "Manuel Kiala",
            paymentMethod = "Multicaixa Express",
            distanceKm = 4.8,
            durationMinutes = 11,
            rating = 5
        ),
        TripHistoryItem(
            id = "#BK-7387",
            origin = "Cazenga (Av. Hoji Ya Henda)",
            destination = "Maianga Centro",
            priceKz = 2600L,
            dateTime = "Hoje — 08:45",
            status = "Concluída",
            driverName = "Carlos Manuel",
            category = "BAKALA Go",
            passengerName = "Esperança Pedro",
            paymentMethod = "Dinheiro",
            distanceKm = 7.5,
            durationMinutes = 16,
            rating = 4
        )
    )

    // =========================================================================
    // 3. TARIFAS (PRICING & TARIFFS MODEL)
    // =========================================================================
    val tariffsByCategory: List<CategoryTariffDetail> = listOf(
        CategoryTariffDetail(
            category = RideCategory.BAKALA_GO,
            baseFareKz = 500L,
            pricePerKmKz = 150L,
            pricePerMinKz = 50L,
            minFareKz = 1500L,
            cancellationFeeKz = 500L
        ),
        CategoryTariffDetail(
            category = RideCategory.BAKALA_COMFORT,
            baseFareKz = 750L,
            pricePerKmKz = 220L,
            pricePerMinKz = 75L,
            minFareKz = 2200L,
            cancellationFeeKz = 750L
        ),
        CategoryTariffDetail(
            category = RideCategory.BAKALA_BUSINESS,
            baseFareKz = 1200L,
            pricePerKmKz = 350L,
            pricePerMinKz = 120L,
            minFareKz = 3500L,
            cancellationFeeKz = 1200L
        )
    )

    val platformCommissionPercent: Int = 15 // 15% taxa da plataforma BAKALA
    val driverSharePercent: Int = 85        // 85% repasse líquido ao motorista

    // =========================================================================
    // 4. ESTATÍSTICAS DO DASHBOARD ADMINISTRATIVO
    // =========================================================================
    val adminPlatformMetrics = AdminPlatformMetrics(
        tripsToday = 1284,
        driversOnline = 327,
        activePassengers = 4892,
        revenueTodayKz = 3800000L,
        completionRatePercent = 94.7,
        baseFareKz = 500L,
        pricePerKmKz = 150L,
        pricePerMinKz = 50L,
        bakalaCommissionPercent = 15,
        dynamicSurgeMultiplier = 1.0
    )

    val monthlyRevenueGrowthKz = listOf(
        "Janeiro" to 32_000_000L,
        "Fevereiro" to 41_000_000L,
        "Março" to 48_000_000L,
        "Abril" to 56_000_000L,
        "Maio" to 64_000_000L,
        "Junho (Proj.)" to 72_500_000L
    )

    val topRoutesStats = listOf(
        RouteDemandStat("Talatona ↔ Maianga", 382, 2500L, "Muito Alta"),
        RouteDemandStat("Kilamba ↔ Talatona", 265, 4500L, "Alta"),
        RouteDemandStat("Ingombota ↔ Ilha do Cabo", 210, 2200L, "Alta"),
        RouteDemandStat("Morro Bento ↔ Maianga", 178, 2000L, "Média"),
        RouteDemandStat("Aeroporto ↔ Centro (Ingombota)", 144, 9500L, "Média"),
        RouteDemandStat("Viana ↔ Maianga", 105, 5200L, "Média")
    )

    val hourlyDemandStats = listOf(
        HourlyDemandStat("06:00 - 09:00", 390, isPeak = true),
        HourlyDemandStat("09:00 - 12:00", 185, isPeak = false),
        HourlyDemandStat("12:00 - 14:00", 220, isPeak = true),
        HourlyDemandStat("14:00 - 17:00", 195, isPeak = false),
        HourlyDemandStat("17:00 - 20:30", 410, isPeak = true),
        HourlyDemandStat("20:30 - 00:00", 140, isPeak = false)
    )

    val paymentMethodsDistribution = listOf(
        PaymentDistributionStat("Multicaixa Express", 62, 2_356_000L),
        PaymentDistributionStat("Dinheiro Vivo", 28, 1_064_000L),
        PaymentDistributionStat("Carteira BAKALA (Saldo)", 10, 380_000L)
    )
}
