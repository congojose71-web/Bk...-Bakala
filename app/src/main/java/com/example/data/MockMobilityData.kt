package com.example.data

import com.example.R
import com.example.model.*

/**
 * Mock data for the BAKALA Urban Mobility platform prototype in Luanda, Angola.
 * Contains mock records for drivers, recent trips, tariff policies, and admin dashboard statistics.
 */
object MockMobilityData {

    // -------------------------------------------------------------
    // LOCATIONS (LUANDA URBAN NETWORK)
    // -------------------------------------------------------------
    val locations = listOf(
        LuandaLocation(
            id = "loc_maianga",
            name = "Maianga",
            municipality = "Luanda Centro / Av. Revolução de Outubro",
            distanceKm = 0.0,
            etaMinutes = 0,
            normX = 0.46f,
            normY = 0.40f
        ),
        LuandaLocation(
            id = "loc_talatona",
            name = "Talatona",
            municipality = "Pólo Financeiro & Empresarial",
            distanceKm = 8.4,
            etaMinutes = 18,
            normX = 0.35f,
            normY = 0.70f
        ),
        LuandaLocation(
            id = "loc_ingombota",
            name = "Ingombota",
            municipality = "Centro Histórico & Marginal de Luanda",
            distanceKm = 4.2,
            etaMinutes = 10,
            normX = 0.48f,
            normY = 0.28f
        ),
        LuandaLocation(
            id = "loc_kilamba",
            name = "Kilamba",
            municipality = "Centralidade do Kilamba, Bloco A",
            distanceKm = 18.6,
            etaMinutes = 32,
            normX = 0.25f,
            normY = 0.88f
        ),
        LuandaLocation(
            id = "loc_morro_bento",
            name = "Morro Bento",
            municipality = "Avenida 21 de Janeiro",
            distanceKm = 6.8,
            etaMinutes = 14,
            normX = 0.40f,
            normY = 0.58f
        ),
        LuandaLocation(
            id = "loc_aeroporto",
            name = "Aeroporto Dr. Agostinho Neto",
            municipality = "Novo Aeroporto Internacional (Bom Jesus)",
            distanceKm = 42.0,
            etaMinutes = 45,
            normX = 0.82f,
            normY = 0.75f
        ),
        LuandaLocation(
            id = "loc_ilha",
            name = "Ilha do Cabo (Luanda)",
            municipality = "Av. Murtala Mohamed",
            distanceKm = 6.5,
            etaMinutes = 15,
            normX = 0.52f,
            normY = 0.18f
        ),
        LuandaLocation(
            id = "loc_viana",
            name = "Viana",
            municipality = "Estrada de Catete / Pólo Industrial",
            distanceKm = 16.2,
            etaMinutes = 28,
            normX = 0.65f,
            normY = 0.55f
        ),
        LuandaLocation(
            id = "loc_cazenga",
            name = "Cazenga",
            municipality = "Av. Hoji Ya Henda",
            distanceKm = 7.5,
            etaMinutes = 16,
            normX = 0.58f,
            normY = 0.36f
        ),
        LuandaLocation(
            id = "loc_patriota",
            name = "Patriota",
            municipality = "Largo do Patriota / Talatona Sul",
            distanceKm = 11.0,
            etaMinutes = 22,
            normX = 0.30f,
            normY = 0.78f
        )
    )

    val defaultOrigin = locations[0] // Maianga
    val defaultDestination = locations[1] // Talatona

    // -------------------------------------------------------------
    // MOTORISTAS (DRIVERS)
    // -------------------------------------------------------------
    val defaultDriver = DriverProfile(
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

    val allDrivers = listOf(
        defaultDriver,
        DriverProfile(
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
        ),
        DriverProfile(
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
        ),
        DriverProfile(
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
        ),
        DriverProfile(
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
        ),
        DriverProfile(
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
        ),
        DriverProfile(
            id = "drv_mateus",
            name = "Mateus Kiala",
            phone = "+244 937 221 990",
            vehicle = "Chevrolet Spark",
            plate = "LD-31-BP",
            rating = 4.75,
            completedTrips = 63,
            earningsTodayKz = 18500,
            isOnline = false,
            status = "Offline",
            acceptanceRatePercent = 90,
            cancellationRatePercent = 5,
            vehicleYear = 2018,
            vehicleColor = "Vermelho",
            documentStatus = "Verificado",
            joinDate = "Fev 2025"
        ),
        DriverProfile(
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
    )

    // -------------------------------------------------------------
    // PASSAGEIROS (PASSENGERS)
    // -------------------------------------------------------------
    val allPassengers = listOf(
        PassengerProfile(
            id = "user_deny",
            name = "Deny",
            phone = "+244 923 456 789",
            rating = 4.9,
            totalTrips = 38,
            totalSpentKz = 98500,
            preferredPayment = "Multicaixa Express",
            memberSince = "Jan 2025"
        ),
        PassengerProfile(
            id = "user_maria",
            name = "Maria Silva",
            phone = "+244 912 334 556",
            rating = 4.8,
            totalTrips = 24,
            totalSpentKz = 62000,
            preferredPayment = "Multicaixa Express",
            memberSince = "Fev 2025"
        ),
        PassengerProfile(
            id = "user_antonio",
            name = "António Costa",
            phone = "+244 934 887 112",
            rating = 5.0,
            totalTrips = 19,
            totalSpentKz = 49300,
            preferredPayment = "Carteira BAKALA",
            memberSince = "Jan 2025"
        ),
        PassengerProfile(
            id = "user_teresa",
            name = "Teresa Domingos",
            phone = "+244 945 102 993",
            rating = 4.7,
            totalTrips = 42,
            totalSpentKz = 115000,
            preferredPayment = "Multicaixa Express",
            memberSince = "Nov 2024"
        ),
        PassengerProfile(
            id = "user_paulo",
            name = "Paulo Kiala",
            phone = "+244 928 776 543",
            rating = 4.9,
            totalTrips = 7,
            totalSpentKz = 18200,
            preferredPayment = "Dinheiro",
            memberSince = "Mar 2025"
        ),
        PassengerProfile(
            id = "user_lucia",
            name = "Lúcia Fernandes",
            phone = "+244 931 229 804",
            rating = 5.0,
            totalTrips = 31,
            totalSpentKz = 84000,
            preferredPayment = "Multicaixa Express",
            memberSince = "Dez 2024"
        )
    )

    // -------------------------------------------------------------
    // HISTÓRICO DE VIAGENS DO PASSAGEIRO
    // -------------------------------------------------------------
    val defaultPassengerHistory = listOf(
        TripHistoryItem(
            id = "#BK-7394",
            origin = "Talatona (Pólo Financeiro)",
            destination = "Maianga (Av. Revolução de Outubro)",
            priceKz = 2500,
            dateTime = "Hoje — 09:42",
            status = "Concluída",
            driverName = "Carlos Manuel",
            category = "BAKALA Go",
            rating = 5,
            passengerName = "Deny",
            paymentMethod = "Multicaixa Express",
            distanceKm = 8.4,
            durationMinutes = 18
        ),
        TripHistoryItem(
            id = "#BK-6821",
            origin = "Maianga",
            destination = "Ingombota (Marginal)",
            priceKz = 1800,
            dateTime = "Ontem — 18:15",
            status = "Concluída",
            driverName = "João Pedro",
            category = "BAKALA Go",
            rating = 5,
            passengerName = "Deny",
            paymentMethod = "Multicaixa Express",
            distanceKm = 4.2,
            durationMinutes = 10
        ),
        TripHistoryItem(
            id = "#BK-5910",
            origin = "Kilamba (Bloco A)",
            destination = "Talatona",
            priceKz = 4500,
            dateTime = "28 Ago — 14:30",
            status = "Concluída",
            driverName = "Agostinho Neto Jr.",
            category = "BAKALA Comfort",
            rating = 5,
            passengerName = "Deny",
            paymentMethod = "Carteira BAKALA",
            distanceKm = 14.5,
            durationMinutes = 26
        ),
        TripHistoryItem(
            id = "#BK-4402",
            origin = "Aeroporto Dr. Agostinho Neto",
            destination = "Maianga",
            priceKz = 9500,
            dateTime = "25 Ago — 21:10",
            status = "Concluída",
            driverName = "António Sebastião",
            category = "BAKALA Business",
            rating = 5,
            passengerName = "Deny",
            paymentMethod = "Multicaixa Express",
            distanceKm = 42.0,
            durationMinutes = 45
        ),
        TripHistoryItem(
            id = "#BK-3912",
            origin = "Maianga",
            destination = "Ilha do Cabo",
            priceKz = 2100,
            dateTime = "22 Ago — 19:40",
            status = "Concluída",
            driverName = "Francisco Bento",
            category = "BAKALA Go",
            rating = 4,
            passengerName = "Deny",
            paymentMethod = "Dinheiro",
            distanceKm = 6.5,
            durationMinutes = 15
        )
    )

    // -------------------------------------------------------------
    // VIAGENS RECENTES (ADMIN DASHBOARD MONITORING)
    // -------------------------------------------------------------
    val adminRecentTrips = listOf(
        TripHistoryItem(
            id = "#BK-7394",
            origin = "Maianga",
            destination = "Talatona",
            priceKz = 2500,
            dateTime = "09:42",
            status = "Em andamento",
            driverName = "Carlos Manuel",
            category = "BAKALA Go",
            passengerName = "Deny",
            paymentMethod = "Multicaixa Express",
            distanceKm = 8.4,
            durationMinutes = 18
        ),
        TripHistoryItem(
            id = "#BK-7393",
            origin = "Ingombota",
            destination = "Ilha de Luanda",
            priceKz = 2200,
            dateTime = "09:40",
            status = "Em andamento",
            driverName = "João Pedro",
            category = "BAKALA Comfort",
            passengerName = "Maria Silva",
            paymentMethod = "Multicaixa Express",
            distanceKm = 5.2,
            durationMinutes = 12
        ),
        TripHistoryItem(
            id = "#BK-7392",
            origin = "Kilamba",
            destination = "Morro Bento",
            priceKz = 4200,
            dateTime = "09:35",
            status = "Concluída",
            driverName = "Agostinho Neto Jr.",
            category = "BAKALA Go",
            passengerName = "António Costa",
            paymentMethod = "Carteira BAKALA",
            distanceKm = 13.8,
            durationMinutes = 24
        ),
        TripHistoryItem(
            id = "#BK-7391",
            origin = "Talatona",
            destination = "Aeroporto Dr. Agostinho Neto",
            priceKz = 8900,
            dateTime = "09:28",
            status = "Concluída",
            driverName = "Francisco Bento",
            category = "BAKALA Business",
            passengerName = "Teresa Domingos",
            paymentMethod = "Multicaixa Express",
            distanceKm = 38.5,
            durationMinutes = 40
        ),
        TripHistoryItem(
            id = "#BK-7390",
            origin = "Maianga",
            destination = "Kilamba",
            priceKz = 4800,
            dateTime = "09:12",
            status = "Cancelada",
            driverName = "Manuel António",
            category = "BAKALA Go",
            passengerName = "Paulo Kiala",
            paymentMethod = "Dinheiro",
            distanceKm = 18.6,
            durationMinutes = 32
        ),
        TripHistoryItem(
            id = "#BK-7389",
            origin = "Viana",
            destination = "Ingombota",
            priceKz = 5400,
            dateTime = "09:05",
            status = "Concluída",
            driverName = "Eduardo Domingos",
            category = "BAKALA Comfort",
            passengerName = "Lúcia Fernandes",
            paymentMethod = "Multicaixa Express",
            distanceKm = 19.5,
            durationMinutes = 35
        ),
        TripHistoryItem(
            id = "#BK-7388",
            origin = "Patriota",
            destination = "Talatona",
            priceKz = 1900,
            dateTime = "08:58",
            status = "Concluída",
            driverName = "António Sebastião",
            category = "BAKALA Go",
            passengerName = "Manuel Kiala",
            paymentMethod = "Multicaixa Express",
            distanceKm = 4.8,
            durationMinutes = 11
        ),
        TripHistoryItem(
            id = "#BK-7387",
            origin = "Cazenga",
            destination = "Maianga",
            priceKz = 2600,
            dateTime = "08:45",
            status = "Concluída",
            driverName = "Carlos Manuel",
            category = "BAKALA Go",
            passengerName = "Esperança Pedro",
            paymentMethod = "Dinheiro",
            distanceKm = 7.5,
            durationMinutes = 16
        )
    )

    // -------------------------------------------------------------
    // TARIFAS & CONFIGURAÇÕES DE PREÇO (BUSINESS MODEL)
    // -------------------------------------------------------------
    val categoryTariffDetails = listOf(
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

    val commissionRatePercent = 15 // BAKALA 15% platform commission
    val driverPayoutRatePercent = 85 // Driver 85% payout

    // -------------------------------------------------------------
    // ESTATÍSTICAS DO DASHBOARD ADMINISTRATIVO
    // -------------------------------------------------------------
    val defaultAdminMetrics = AdminPlatformMetrics(
        tripsToday = 1284,
        driversOnline = 327,
        activePassengers = 4892,
        revenueTodayKz = 3800000,
        completionRatePercent = 94.7,
        baseFareKz = 500,
        pricePerKmKz = 150,
        pricePerMinKz = 50,
        bakalaCommissionPercent = 15,
        dynamicSurgeMultiplier = 1.0
    )

    val monthlyRevenue = listOf(
        "Janeiro" to 32_000_000L,
        "Fevereiro" to 41_000_000L,
        "Março" to 48_000_000L,
        "Abril" to 56_000_000L,
        "Maio" to 64_000_000L,
        "Junho (Proj.)" to 72_500_000L
    )

    val topLuandaRoutes = listOf(
        RouteDemandStat(
            routeName = "Talatona ↔ Maianga",
            tripsCount = 382,
            avgPriceKz = 2500,
            demandLevel = "Muito Alta"
        ),
        RouteDemandStat(
            routeName = "Kilamba ↔ Talatona",
            tripsCount = 265,
            avgPriceKz = 4500,
            demandLevel = "Alta"
        ),
        RouteDemandStat(
            routeName = "Ingombota ↔ Ilha de Luanda",
            tripsCount = 210,
            avgPriceKz = 2200,
            demandLevel = "Alta"
        ),
        RouteDemandStat(
            routeName = "Morro Bento ↔ Maianga",
            tripsCount = 178,
            avgPriceKz = 2000,
            demandLevel = "Média"
        ),
        RouteDemandStat(
            routeName = "Aeroporto ↔ Centro (Ingombota)",
            tripsCount = 144,
            avgPriceKz = 9500,
            demandLevel = "Média"
        ),
        RouteDemandStat(
            routeName = "Viana ↔ Maianga",
            tripsCount = 105,
            avgPriceKz = 5200,
            demandLevel = "Média"
        )
    )

    val hourlyDemandDistribution = listOf(
        HourlyDemandStat("06:00 - 09:00", 390, isPeak = true),
        HourlyDemandStat("09:00 - 12:00", 185, isPeak = false),
        HourlyDemandStat("12:00 - 14:00", 220, isPeak = true),
        HourlyDemandStat("14:00 - 17:00", 195, isPeak = false),
        HourlyDemandStat("17:00 - 20:30", 410, isPeak = true),
        HourlyDemandStat("20:30 - 00:00", 140, isPeak = false)
    )

    val paymentDistribution = listOf(
        PaymentDistributionStat("Multicaixa Express", 62, 2_356_000L),
        PaymentDistributionStat("Dinheiro Vivo", 28, 1_064_000L),
        PaymentDistributionStat("Carteira BAKALA (Saldo)", 10, 380_000L)
    )

    val securityAuditMetrics = mapOf(
        "motoristasVerificadosPercent" to 100,
        "viagensMonitoradasPercent" to 100,
        "alertasSosPendentes" to 0,
        "validacaoPinObrigatoria" to true,
        "inspecaoVeicularEmDiaPercent" to 98
    )

    val nearbyVehiclesInitial = listOf(
        NearbyVehicle("v1", 0.44f, 0.38f, 45f, RideCategory.BAKALA_GO),
        NearbyVehicle("v2", 0.49f, 0.42f, 135f, RideCategory.BAKALA_COMFORT),
        NearbyVehicle("v3", 0.42f, 0.44f, 220f, RideCategory.BAKALA_BUSINESS),
        NearbyVehicle("v4", 0.47f, 0.35f, 310f, RideCategory.BAKALA_GO),
        NearbyVehicle("v5", 0.38f, 0.62f, 90f, RideCategory.BAKALA_GO),
        NearbyVehicle("v6", 0.33f, 0.72f, 180f, RideCategory.BAKALA_COMFORT),
        NearbyVehicle("v7", 0.50f, 0.25f, 290f, RideCategory.BAKALA_BUSINESS)
    )
}
