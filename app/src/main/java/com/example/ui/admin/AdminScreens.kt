package com.example.ui.admin

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MockMobilityData
import com.example.model.*
import com.example.ui.components.BakalaInteractiveMap
import com.example.ui.theme.*
import com.example.viewmodel.BakalaUiState
import com.example.viewmodel.BakalaViewModel

@Composable
fun AdminRootScreen(
    viewModel: BakalaViewModel,
    uiState: BakalaUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BakalaObsidian)
            .padding(top = 56.dp) // Space for top mode switcher
    ) {
        // Admin Navigation Tabs Bar
        AdminTabsScrollableRow(
            currentTab = uiState.adminTab,
            onTabSelected = { viewModel.setAdminTab(it) }
        )

        // Main Content by Tab
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
        ) {
            when (uiState.adminTab) {
                AdminTab.DASHBOARD -> AdminDashboardOverview(uiState = uiState)
                AdminTab.VIAGENS -> AdminTripsManagement(uiState = uiState)
                AdminTab.MOTORISTAS -> AdminDriversManagement(uiState = uiState)
                AdminTab.PASSAGEIROS -> AdminPassengersManagement(uiState = uiState)
                AdminTab.FINANCEIRO -> AdminFinancialScreen(uiState = uiState)
                AdminTab.TARIFAS -> AdminTariffsConfigScreen(
                    uiState = uiState,
                    onSaveTariffs = { base, km, min, comm, surge ->
                        viewModel.updateAdminTariffs(base, km, min, comm, surge)
                    }
                )
                AdminTab.SEGURANCA -> AdminSecurityScreen(uiState = uiState)
            }
        }
    }
}

@Composable
private fun AdminTabsScrollableRow(
    currentTab: AdminTab,
    onTabSelected: (AdminTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AdminTab.values().forEach { tab ->
            val isSelected = tab == currentTab
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onTabSelected(tab) }
                    .testTag("admin_tab_${tab.name}"),
                color = if (isSelected) BakalaAmber else BakalaCardDark,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isSelected) BakalaAmber else BakalaCardBorderDark)
            ) {
                Text(
                    text = tab.title,
                    color = if (isSelected) BakalaObsidian else Color.White,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 22 — DASHBOARD ADMINISTRATIVO
// -------------------------------------------------------------
@Composable
fun AdminDashboardOverview(uiState: BakalaUiState) {
    val metrics = uiState.adminMetrics

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Visão Geral da Operação • Luanda",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    title = "Viagens Hoje",
                    value = "${metrics.tripsToday}",
                    sub = "+12% vs ontem",
                    icon = Icons.Default.DirectionsCar,
                    tint = BakalaAmber,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = "Motoristas Online",
                    value = "${metrics.driversOnline}",
                    sub = "Em 5 municípios",
                    icon = Icons.Default.LocalTaxi,
                    tint = BakalaEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    title = "Passageiros Ativos",
                    value = "${metrics.activePassengers}",
                    sub = "Luanda & Sul",
                    icon = Icons.Default.People,
                    tint = BakalaBlue,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = "Taxa de Conclusão",
                    value = "${metrics.completionRatePercent}%",
                    sub = "Alta eficiência",
                    icon = Icons.Default.Verified,
                    tint = BakalaEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = BakalaCardDark,
                border = BorderStroke(1.dp, BakalaAmber.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Receita Bruta Hoje (GMV)", color = BakalaTextMutedDark, fontSize = 12.sp)
                        Text(text = "${metrics.revenueTodayKz} Kz", color = BakalaAmber, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BakalaEmerald.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "Comissão: 570.000 Kz (15%)",
                            color = BakalaEmerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Live Luanda Fleet Map
        item {
            Text(
                text = "Mapa de Monitorização da Frota em Luanda",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BakalaCardBorderDark)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    BakalaInteractiveMap(
                        modifier = Modifier.fillMaxSize(),
                        appMode = AppMode.ADMIN,
                        showAdminFleet = true
                    )

                    // Map legend badge
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = BakalaSurfaceDark.copy(alpha = 0.9f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MapLegendItem("Disponíveis", BakalaEmerald)
                            MapLegendItem("Em viagem", BakalaBlue)
                            MapLegendItem("Alta demanda", BakalaAmber)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, color = Color.White, fontSize = 10.sp)
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    value: String,
    sub: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = BakalaCardDark,
        border = BorderStroke(1.dp, BakalaCardBorderDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, color = BakalaTextMutedDark, fontSize = 11.sp)
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(text = sub, color = tint, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// -------------------------------------------------------------
// TELA 23 — GESTÃO DE MOTORISTAS
// -------------------------------------------------------------
@Composable
fun AdminDriversManagement(uiState: BakalaUiState) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Gestão de Motoristas Cadastrados",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.allDrivers) { driver ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = BakalaCardDark,
                    border = BorderStroke(1.dp, BakalaCardBorderDark)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(BakalaAmber.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = driver.name.take(2), color = BakalaAmber, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = driver.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(text = "${driver.vehicle} • ${driver.plate}", color = BakalaTextMutedDark, fontSize = 11.sp)
                                Text(text = "${driver.phone}", color = BakalaAmber, fontSize = 11.sp)
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = when (driver.status) {
                                        "Online" -> BakalaEmerald.copy(alpha = 0.15f)
                                        "Em viagem" -> BakalaBlue.copy(alpha = 0.15f)
                                        else -> BakalaCardBorderDark
                                    }
                                ) {
                                    Text(
                                        text = driver.status,
                                        color = when (driver.status) {
                                            "Online" -> BakalaEmerald
                                            "Em viagem" -> BakalaBlue
                                            else -> BakalaTextMutedDark
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "★ ${driver.rating}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = "${driver.completedTrips} viagens", color = BakalaTextMutedDark, fontSize = 10.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = BakalaCardBorderDark.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📍 ${driver.address} (${driver.municipality})",
                                style = MaterialTheme.typography.bodySmall,
                                color = BakalaTextMutedDark,
                                maxLines = 1
                            )
                            Text(
                                text = "SOS: ${driver.emergencyContactPhone}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = BakalaCrimson
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 24 — GESTÃO DE PASSAGEIROS
// -------------------------------------------------------------
@Composable
fun AdminPassengersManagement(uiState: BakalaUiState) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Gestão de Passageiros",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.allPassengers) { passenger ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = BakalaCardDark,
                    border = BorderStroke(1.dp, BakalaCardBorderDark)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BakalaBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = passenger.name.take(2), color = BakalaBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = passenger.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(text = passenger.phone, color = BakalaTextMutedDark, fontSize = 11.sp)
                            Text(text = "★ ${passenger.rating}", color = BakalaAmber, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "${passenger.totalSpentKz} Kz", color = BakalaEmerald, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${passenger.totalTrips} viagens", color = BakalaTextMutedDark, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 25 — GESTÃO DE VIAGENS EM TEMPO REAL
// -------------------------------------------------------------
@Composable
fun AdminTripsManagement(uiState: BakalaUiState) {
    var selectedFilter by remember { mutableStateOf("Todas") }
    val filters = listOf("Todas", "Em andamento", "Concluídas", "Canceladas")

    val filteredTrips = remember(selectedFilter, uiState.adminTrips) {
        if (selectedFilter == "Todas") uiState.adminTrips
        else uiState.adminTrips.filter { it.status.equals(selectedFilter, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Monitorização de Viagens em Tempo Real",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filter chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { filter ->
                val isSelected = filter == selectedFilter
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { selectedFilter = filter }
                        .testTag("trip_filter_$filter"),
                    color = if (isSelected) BakalaAmber else BakalaCardDark,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = filter,
                        color = if (isSelected) BakalaObsidian else Color.White,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filteredTrips) { trip ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = BakalaCardDark,
                    border = BorderStroke(1.dp, BakalaCardBorderDark)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = trip.id, color = BakalaAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when (trip.status) {
                                    "Em andamento" -> BakalaBlue.copy(alpha = 0.15f)
                                    "Concluída" -> BakalaEmerald.copy(alpha = 0.15f)
                                    else -> BakalaCrimson.copy(alpha = 0.15f)
                                }
                            ) {
                                Text(
                                    text = trip.status,
                                    color = when (trip.status) {
                                        "Em andamento" -> BakalaBlue
                                        "Concluída" -> BakalaEmerald
                                        else -> BakalaCrimson
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(text = "${trip.origin} → ${trip.destination}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Motorista: ${trip.driverName} • ${trip.category}", color = BakalaTextMutedDark, fontSize = 11.sp)

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Hora: ${trip.dateTime}", color = BakalaTextMutedDark, fontSize = 11.sp)
                            Text(text = "${trip.priceKz} Kz", color = BakalaAmber, fontSize = 14.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 26 — FINANCEIRO & GRÁFICO DE RECEITA
// -------------------------------------------------------------
@Composable
fun AdminFinancialScreen(uiState: BakalaUiState) {
    val metrics = uiState.adminMetrics

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Desempenho Financeiro & Modelo de Negócio",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = BakalaCardDark,
                border = BorderStroke(1.dp, BakalaAmber)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "Demonstrativo Diário (Kz)", color = BakalaAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    FinancialBreakdownRow("Receita Bruta Total (GMV)", "${metrics.revenueTodayKz} Kz", Color.White)
                    FinancialBreakdownRow("Comissão BAKALA (${metrics.bakalaCommissionPercent}%)", "570.000 Kz", BakalaEmerald)
                    FinancialBreakdownRow("Repasse aos Motoristas (85%)", "3.230.000 Kz", BakalaBlue)
                    FinancialBreakdownRow("Ticket Médio por Corrida", "2.959 Kz", BakalaAmber)
                }
            }
        }

        item {
            Text(
                text = "Evolução Mensal da Receita (Milhões Kz)",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = BakalaCardDark,
                border = BorderStroke(1.dp, BakalaCardBorderDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    MockMobilityData.monthlyRevenue.forEach { (month, value) ->
                        val inMillions = value / 1_000_000
                        val barRatio = inMillions / 80f

                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = month, color = Color.White, fontSize = 12.sp)
                                Text(text = "${inMillions}M Kz", color = BakalaAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BakalaSurfaceDark)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(barRatio)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            Brush.horizontalGradient(listOf(BakalaAmber, BakalaEmerald))
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinancialBreakdownRow(title: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = BakalaTextMutedDark, fontSize = 12.sp)
        Text(text = value, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

// -------------------------------------------------------------
// TELA 27 — CONFIGURADOR DE TARIFAS
// -------------------------------------------------------------
@Composable
fun AdminTariffsConfigScreen(
    uiState: BakalaUiState,
    onSaveTariffs: (Long, Long, Long, Int, Double) -> Unit
) {
    var baseFare by remember { mutableStateOf(uiState.adminMetrics.baseFareKz.toString()) }
    var pricePerKm by remember { mutableStateOf(uiState.adminMetrics.pricePerKmKz.toString()) }
    var pricePerMin by remember { mutableStateOf(uiState.adminMetrics.pricePerMinKz.toString()) }
    var commission by remember { mutableStateOf(uiState.adminMetrics.bakalaCommissionPercent.toString()) }
    var surge by remember { mutableStateOf(uiState.adminMetrics.dynamicSurgeMultiplier) }
    var savedSuccess by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Configuração de Tarifas & Comissões",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = BakalaCardDark,
                border = BorderStroke(1.dp, BakalaCardBorderDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    TariffInputField(
                        label = "Tarifa Base (Kz)",
                        value = baseFare,
                        onValueChange = { baseFare = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TariffInputField(
                        label = "Preço por Km (Kz)",
                        value = pricePerKm,
                        onValueChange = { pricePerKm = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TariffInputField(
                        label = "Preço por Minuto (Kz)",
                        value = pricePerMin,
                        onValueChange = { pricePerMin = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TariffInputField(
                        label = "Comissão BAKALA (%)",
                        value = commission,
                        onValueChange = { commission = it }
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = BakalaCardDark,
                border = BorderStroke(1.dp, BakalaCardBorderDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Tarifa Dinâmica (Surge)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${String.format("%.1f", surge)}x", color = BakalaAmber, fontSize = 14.sp, fontWeight = FontWeight.Black)
                    }

                    Slider(
                        value = surge.toFloat(),
                        onValueChange = { surge = it.toDouble() },
                        valueRange = 1.0f..2.5f,
                        steps = 5,
                        colors = SliderDefaults.colors(
                            thumbColor = BakalaAmber,
                            activeTrackColor = BakalaAmber
                        )
                    )
                    Text(
                        text = "Ajusta preços automaticamente durante horários de pico e chuva em Luanda.",
                        color = BakalaTextMutedDark,
                        fontSize = 11.sp
                    )
                }
            }
        }

        if (savedSuccess) {
            item {
                Text(
                    text = "✓ Tarifas atualizadas com sucesso na plataforma!",
                    color = BakalaEmerald,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Button(
                onClick = {
                    onSaveTariffs(
                        baseFare.toLongOrNull() ?: 500L,
                        pricePerKm.toLongOrNull() ?: 150L,
                        pricePerMin.toLongOrNull() ?: 50L,
                        commission.toIntOrNull() ?: 15,
                        surge
                    )
                    savedSuccess = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_tariffs_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
            ) {
                Text(
                    text = "SALVAR ALTERAÇÕES DE TARIFA",
                    color = BakalaObsidian,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
private fun TariffInputField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BakalaAmber,
            unfocusedBorderColor = BakalaCardBorderDark,
            focusedContainerColor = BakalaSurfaceDark,
            unfocusedContainerColor = BakalaSurfaceDark,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        singleLine = true
    )
}

// -------------------------------------------------------------
// TELA 28 — SEGURANÇA
// -------------------------------------------------------------
@Composable
fun AdminSecurityScreen(uiState: BakalaUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Centro de Segurança & Conformidade",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            SecurityModuleCard(
                title = "Verificação de Motoristas",
                desc = "Antecedentes criminais, carta de condução e inspeção veicular em Luanda.",
                status = "100% Verificados",
                icon = Icons.Default.VerifiedUser,
                statusColor = BakalaEmerald
            )
        }

        item {
            SecurityModuleCard(
                title = "Monitorização de Viagens",
                desc = "Telemetria ativa e desvio de rota monitorados 24/7 pela central de operações.",
                status = "Ativo",
                icon = Icons.Default.GpsFixed,
                statusColor = BakalaEmerald
            )
        }

        item {
            SecurityModuleCard(
                title = "Botão de Emergência SOS",
                desc = "Integração direta com o Serviço de Proteção Civil e Polícia Nacional (113).",
                status = "0 Alertas Pendentes",
                icon = Icons.Default.Warning,
                statusColor = BakalaAmber
            )
        }

        item {
            SecurityModuleCard(
                title = "Código de Embarque (PIN OTP)",
                desc = "Validação cruzada de 4 dígitos entre passageiro e motorista antes de cada viagem.",
                status = "Obrigatório",
                icon = Icons.Default.Pin,
                statusColor = BakalaBlue
            )
        }
    }
}

@Composable
private fun SecurityModuleCard(
    title: String,
    desc: String,
    status: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    statusColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = BakalaCardDark,
        border = BorderStroke(1.dp, BakalaCardBorderDark)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = statusColor, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Surface(shape = RoundedCornerShape(6.dp), color = statusColor.copy(alpha = 0.15f)) {
                        Text(
                            text = status,
                            color = statusColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = desc, color = BakalaTextMutedDark, fontSize = 11.sp)
            }
        }
    }
}
