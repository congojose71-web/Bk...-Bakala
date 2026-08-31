package com.example.ui.driver

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.*
import com.example.ui.components.BakalaInteractiveMap
import com.example.ui.theme.*
import com.example.viewmodel.BakalaUiState
import com.example.viewmodel.BakalaViewModel

@Composable
fun DriverRootScreen(
    viewModel: BakalaViewModel,
    uiState: BakalaUiState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BakalaObsidian)
    ) {
        when (uiState.driverState) {
            DriverScreenState.REGISTER_CONTACT -> {
                DriverRegistrationContactScreen(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
            DriverScreenState.REGISTER_OTP -> {
                DriverRegistrationOtpScreen(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
            DriverScreenState.REGISTER_DETAILS -> {
                DriverRegistrationDetailsScreen(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
            DriverScreenState.HOME -> {
                DriverHomeScreen(
                    uiState = uiState,
                    onToggleOnline = { viewModel.toggleDriverOnline() },
                    onOpenEarnings = { viewModel.setDriverState(DriverScreenState.EARNINGS) },
                    onOpenProfile = { viewModel.setDriverState(DriverScreenState.PROFILE) },
                    onOpenRegistration = { viewModel.startDriverRegistrationFlow(fromScratch = true) },
                    onSimulateIncomingRequest = { viewModel.requestRide() }
                )
            }
            DriverScreenState.PROFILE -> {
                DriverProfileScreen(
                    uiState = uiState,
                    onBack = { viewModel.setDriverState(DriverScreenState.HOME) },
                    onEditRegister = { viewModel.startDriverRegistrationFlow(fromScratch = false) },
                    onNewRegister = { viewModel.startDriverRegistrationFlow(fromScratch = true) }
                )
            }
            DriverScreenState.INCOMING_REQUEST -> {
                DriverIncomingRequestScreen(
                    uiState = uiState,
                    onAccept = { viewModel.driverAcceptRide() },
                    onDecline = { viewModel.driverDeclineRide() }
                )
            }
            DriverScreenState.EN_ROUTE -> {
                DriverEnRouteScreen(
                    uiState = uiState,
                    onArrived = { viewModel.driverArrivedAtPickup() }
                )
            }
            DriverScreenState.ENTER_PIN -> {
                DriverEnterPinScreen(
                    uiState = uiState,
                    onPinChange = { viewModel.onPinChange(it) },
                    onStartTrip = { viewModel.driverVerifyPinAndStartTrip() }
                )
            }
            DriverScreenState.TRIP_IN_PROGRESS -> {
                DriverTripInProgressScreen(
                    uiState = uiState,
                    onFinishTrip = { viewModel.driverCompleteTrip() }
                )
            }
            DriverScreenState.TRIP_COMPLETED -> {
                DriverTripCompletedScreen(
                    uiState = uiState,
                    onNextRide = { viewModel.resetDriverToHome() },
                    onViewEarnings = { viewModel.setDriverState(DriverScreenState.EARNINGS) }
                )
            }
            DriverScreenState.EARNINGS -> {
                DriverEarningsScreen(
                    uiState = uiState,
                    onBack = { viewModel.setDriverState(DriverScreenState.HOME) }
                )
            }
        }

        // Global Driver Registration Success Notification Toast
        if (uiState.driverRegSuccessToast != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 44.dp, start = 16.dp, end = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("driver_reg_toast_banner"),
                color = BakalaEmerald,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = BakalaObsidian,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = uiState.driverRegSuccessToast,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = BakalaObsidian,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { viewModel.clearDriverRegToast() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar",
                            tint = BakalaObsidian,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 14 — HOME DO MOTORISTA
// -------------------------------------------------------------
@Composable
fun DriverHomeScreen(
    uiState: BakalaUiState,
    onToggleOnline: () -> Unit,
    onOpenEarnings: () -> Unit,
    onOpenProfile: () -> Unit = {},
    onOpenRegistration: () -> Unit = {},
    onSimulateIncomingRequest: () -> Unit
) {
    val driver = uiState.currentDriver
    val isOnline = uiState.driverIsOnline

    Box(modifier = Modifier.fillMaxSize()) {
        BakalaInteractiveMap(
            modifier = Modifier.fillMaxSize(),
            appMode = AppMode.DRIVER,
            nearbyVehicles = uiState.nearbyVehicles
        )

        // Gradient top and bottom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            BakalaObsidian.copy(alpha = 0.85f),
                            Color.Transparent,
                            BakalaObsidian.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Driver Profile Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenProfile,
                    shape = RoundedCornerShape(16.dp),
                    color = BakalaObsidian.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, BakalaCardBorderDark),
                    modifier = Modifier.testTag("driver_profile_header")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.avatar_carlos_1788170404621),
                            contentDescription = driver.name,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(2.dp, BakalaAmber, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = driver.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = BakalaAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "${driver.vehicle} • ${driver.plate}",
                                color = BakalaTextMutedDark,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Earnings shortcut badge
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenEarnings() }
                        .testTag("driver_earnings_badge"),
                    color = BakalaCardDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BakalaAmber.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = BakalaAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${driver.earningsTodayKz} Kz",
                            color = BakalaAmber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Bottom Driver Control Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                color = BakalaSurfaceDark,
                tonalElevation = 8.dp,
                border = BorderStroke(1.dp, BakalaCardBorderDark)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Online / Offline Switch Row
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isOnline) BakalaEmerald.copy(alpha = 0.12f) else BakalaCardDark,
                        border = BorderStroke(
                            1.dp,
                            if (isOnline) BakalaEmerald else BakalaCardBorderDark
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(if (isOnline) BakalaEmerald else BakalaCrimson)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isOnline) "🟢 ONLINE" else "🔴 OFFLINE",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isOnline) "Você está pronto para receber viagens." else "Toque no botão para ficar online.",
                                        color = BakalaTextMutedDark,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Switch(
                                checked = isOnline,
                                onCheckedChange = { onToggleOnline() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BakalaEmerald,
                                    uncheckedThumbColor = BakalaTextMutedDark,
                                    uncheckedTrackColor = BakalaCardBorderDark
                                ),
                                modifier = Modifier.testTag("driver_online_switch")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Daily Stats Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DriverMetricBox(
                            title = "Ganhos de Hoje",
                            value = "${driver.earningsTodayKz} Kz",
                            icon = Icons.Default.Payments,
                            modifier = Modifier.weight(1.2f)
                        )
                        DriverMetricBox(
                            title = "Viagens",
                            value = "${driver.completedTrips}",
                            icon = Icons.Default.DirectionsCar,
                            modifier = Modifier.weight(0.9f)
                        )
                        DriverMetricBox(
                            title = "Avaliação",
                            value = "${driver.rating} ★",
                            icon = Icons.Default.Star,
                            modifier = Modifier.weight(0.9f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Driver Quick Access: Cadastro / Perfil & Novo Cadastro
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenProfile,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("driver_home_view_profile_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BakalaAmber.copy(alpha = 0.6f))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Badge,
                                    contentDescription = null,
                                    tint = BakalaAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Meu Cadastro",
                                    color = BakalaAmber,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenRegistration,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("driver_home_new_register_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BakalaTechBlue.copy(alpha = 0.6f))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PersonAdd,
                                    contentDescription = null,
                                    tint = BakalaTechBlueLight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Novo Registo",
                                    color = BakalaTechBlueLight,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Simulated Incoming Request Trigger (For Investor Demo)
                    Button(
                        onClick = onSimulateIncomingRequest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("simulate_incoming_order_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Sensors,
                                contentDescription = null,
                                tint = BakalaObsidian,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Simular Pedido de Viagem",
                                color = BakalaObsidian,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverMetricBox(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = BakalaCardDark,
        border = BorderStroke(1.dp, BakalaCardBorderDark)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = BakalaAmber, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(text = title, color = BakalaTextMutedDark, fontSize = 10.sp)
        }
    }
}

// -------------------------------------------------------------
// TELA 15 — PEDIDO DE VIAGEM (INCOMING REQUEST)
// -------------------------------------------------------------
@Composable
fun DriverIncomingRequestScreen(
    uiState: BakalaUiState,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val ride = uiState.activeRide
    var timerSeconds by remember { mutableStateOf(30) }

    LaunchedEffect(Unit) {
        while (timerSeconds > 0) {
            kotlinx.coroutines.delay(1000)
            timerSeconds--
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BakalaInteractiveMap(
            modifier = Modifier.fillMaxSize(),
            appMode = AppMode.DRIVER,
            activeRide = ride
        )

        // Incoming Alert Sheet
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            color = BakalaSurfaceDark,
            tonalElevation = 12.dp,
            border = BorderStroke(2.dp, BakalaAmber)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header with countdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(BakalaAmber))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NOVA VIAGEM DISPONÍVEL",
                            color = BakalaAmber,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BakalaAmber.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${timerSeconds}s",
                            color = BakalaAmber,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Passenger & Value Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = BakalaCardDark,
                    border = BorderStroke(1.dp, BakalaCardBorderDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.avatar_deny_1788170418600),
                                    contentDescription = "Passageiro",
                                    modifier = Modifier.size(44.dp).clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Passageiro: ${ride?.passengerName ?: "Deny"}",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "★ 4.9 • 38 viagens",
                                        color = BakalaAmber,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Text(
                                text = "${ride?.priceKz ?: 2500} Kz",
                                color = BakalaEmerald,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Divider(color = BakalaCardBorderDark, modifier = Modifier.padding(vertical = 12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, tint = BakalaEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Origem: ${ride?.origin?.name ?: "Maianga"}", color = Color.White, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Place, contentDescription = null, tint = BakalaAmber, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Destino: ${ride?.destination?.name ?: "Talatona"}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Distância: ${ride?.distanceKm ?: 8.4} km", color = BakalaTextMutedDark, fontSize = 12.sp)
                            Text(text = "Tempo até passageiro: 3 min", color = BakalaAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons: ACEITAR / RECUSAR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDecline,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("driver_decline_ride_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BakalaCrimson),
                        border = BorderStroke(1.5.dp, BakalaCrimson)
                    ) {
                        Text("RECUSAR", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Button(
                        onClick = onAccept,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(52.dp)
                            .testTag("driver_accept_ride_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BakalaEmerald)
                    ) {
                        Text(
                            text = "ACEITAR VIAGEM",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 16 — MOTORISTA A CAMINHO
// -------------------------------------------------------------
@Composable
fun DriverEnRouteScreen(
    uiState: BakalaUiState,
    onArrived: () -> Unit
) {
    val ride = uiState.activeRide

    Box(modifier = Modifier.fillMaxSize()) {
        BakalaInteractiveMap(
            modifier = Modifier.fillMaxSize(),
            appMode = AppMode.DRIVER,
            activeRide = ride
        )

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            color = BakalaSurfaceDark,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, BakalaCardBorderDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BakalaAmber.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "Status: A caminho do passageiro",
                        color = BakalaAmber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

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
                        Image(
                            painter = painterResource(id = R.drawable.avatar_deny_1788170418600),
                            contentDescription = "Passageiro",
                            modifier = Modifier.size(48.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Passageiro: ${ride?.passengerName ?: "Deny"}", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Localização: ${ride?.origin?.name ?: "Maianga"}", color = BakalaAmber, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onArrived,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("driver_arrived_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
                ) {
                    Text(
                        text = "CHEGUEI AO LOCAL DE EMBARQUE",
                        color = BakalaObsidian,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 17 — INICIAR VIAGEM (ENTER PIN OTP)
// -------------------------------------------------------------
@Composable
fun DriverEnterPinScreen(
    uiState: BakalaUiState,
    onPinChange: (String) -> Unit,
    onStartTrip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BakalaObsidian)
            .padding(top = 56.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(BakalaAmber.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Pin,
                    contentDescription = null,
                    tint = BakalaAmber,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Código da Viagem (OTP)",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Solicite o código de 4 dígitos informado no aplicativo do passageiro (Deny) para validar o embarque seguro.",
                color = BakalaTextMutedDark,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // PIN Input Field
            OutlinedTextField(
                value = uiState.enteredPin,
                onValueChange = onPinChange,
                placeholder = { Text("Ex: 7394") },
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    letterSpacing = 8.sp
                ),
                singleLine = true,
                isError = uiState.pinError,
                modifier = Modifier
                    .width(220.dp)
                    .testTag("driver_pin_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BakalaAmber,
                    unfocusedBorderColor = BakalaCardBorderDark,
                    focusedContainerColor = BakalaCardDark,
                    unfocusedContainerColor = BakalaCardDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            if (uiState.pinError) {
                Text(
                    text = "Código inválido! Tente '7394'",
                    color = BakalaCrimson,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Demo Auto-fill Helper
            TextButton(
                onClick = { onPinChange("7394") },
                modifier = Modifier.testTag("auto_fill_pin_btn")
            ) {
                Text(
                    text = "⚡ Preencher código da demo (7394)",
                    color = BakalaAmber,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Button(
            onClick = onStartTrip,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("driver_start_trip_btn"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BakalaEmerald)
        ) {
            Text(
                text = "INICIAR VIAGEM",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        }
    }
}

// -------------------------------------------------------------
// TELA 18 — VIAGEM EM ANDAMENTO (DRIVER)
// -------------------------------------------------------------
@Composable
fun DriverTripInProgressScreen(
    uiState: BakalaUiState,
    onFinishTrip: () -> Unit
) {
    val ride = uiState.activeRide

    Box(modifier = Modifier.fillMaxSize()) {
        BakalaInteractiveMap(
            modifier = Modifier.fillMaxSize(),
            appMode = AppMode.DRIVER,
            activeRide = ride
        )

        // Top Navigation HUD
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 56.dp, start = 16.dp, end = 16.dp),
            shape = RoundedCornerShape(18.dp),
            color = BakalaSurfaceDark.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, BakalaEmerald)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BakalaEmerald.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.TurnRight, contentDescription = null, tint = BakalaEmerald, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Rumo a Talatona", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Siga pela Av. 21 de Janeiro em Luanda", color = BakalaTextMutedDark, fontSize = 12.sp)
                }
            }
        }

        // Bottom Telemetry & Finish Button
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            color = BakalaSurfaceDark,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, BakalaCardBorderDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "${ride?.priceKz ?: 2500} Kz", color = BakalaAmber, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text(text = "Valor da Corrida", color = BakalaTextMutedDark, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "${ride?.timeRemainingMin ?: 8} min", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Tempo Restante", color = BakalaTextMutedDark, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "${ride?.distanceRemainingKm ?: 4.2} km", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Distância", color = BakalaTextMutedDark, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onFinishTrip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("driver_finalize_trip_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BakalaEmerald)
                ) {
                    Text(
                        text = "FINALIZAR VIAGEM",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 19 — VIAGEM FINALIZADA (RECIBO & COMISSÃO)
// -------------------------------------------------------------
@Composable
fun DriverTripCompletedScreen(
    uiState: BakalaUiState,
    onNextRide: () -> Unit,
    onViewEarnings: () -> Unit
) {
    val ride = uiState.activeRide
    val totalVal = ride?.priceKz ?: 2500L
    val commission = ride?.commissionKz ?: 375L
    val driverEarn = ride?.driverEarnKz ?: 2125L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BakalaObsidian)
            .padding(top = 56.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(BakalaEmerald.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = BakalaEmerald, modifier = Modifier.size(36.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Viagem Concluída com Sucesso!",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "+$driverEarn Kz",
                color = BakalaEmerald,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(vertical = 6.dp)
            )

            Text(
                text = "Adicionado ao saldo do motorista",
                color = BakalaTextMutedDark,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Breakdown Financial Card (Investor Pitch Highlight)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = BakalaCardDark,
                border = BorderStroke(1.dp, BakalaCardBorderDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Demonstração Financeira BAKALA",
                        color = BakalaAmber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Valor Bruto Recebido", color = BakalaTextMutedDark, fontSize = 13.sp)
                        Text(text = "$totalVal Kz", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Taxa BAKALA (15%)", color = BakalaTextMutedDark, fontSize = 13.sp)
                        Text(text = "-$commission Kz", color = BakalaCrimson, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Divider(color = BakalaCardBorderDark, modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Ganho Líquido do Motorista", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = "$driverEarn Kz", color = BakalaEmerald, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onViewEarnings,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("driver_view_earnings_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BakalaAmber),
                border = BorderStroke(1.dp, BakalaAmber)
            ) {
                Text("Ver Meus Ganhos Detalhados")
            }

            Button(
                onClick = onNextRide,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("driver_next_ride_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
            ) {
                Text(
                    text = "PRONTO PARA A PRÓXIMA CORRIDA",
                    color = BakalaObsidian,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 20 — GANHOS DO MOTORISTA
// -------------------------------------------------------------
@Composable
fun DriverEarningsScreen(
    uiState: BakalaUiState,
    onBack: () -> Unit
) {
    val driver = uiState.currentDriver

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BakalaObsidian)
            .padding(top = 56.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.clip(CircleShape).background(BakalaCardDark).testTag("driver_earnings_back_btn")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Carteira & Ganhos", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Total Balance Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = BakalaCardDark,
            border = BorderStroke(1.dp, BakalaAmber.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Saldo Disponível", color = BakalaTextMutedDark, fontSize = 13.sp)
                Text(
                    text = "${driver.earningsTodayKz} Kz",
                    color = BakalaAmber,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Text(text = "Transferência automática diária via Multicaixa", color = BakalaEmerald, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Time Period Breakdown
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PeriodEarningCard("Hoje", "${driver.earningsTodayKz} Kz", Modifier.weight(1f))
            PeriodEarningCard("Esta Semana", "187.500 Kz", Modifier.weight(1f))
            PeriodEarningCard("Este Mês", "742.000 Kz", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Ganhos da Semana (Kz)",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Visual Bar Chart
        WeeklyEarningsBarChart()
    }
}

@Composable
private fun PeriodEarningCard(period: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = BakalaCardDark,
        border = BorderStroke(1.dp, BakalaCardBorderDark)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = period, color = BakalaTextMutedDark, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WeeklyEarningsBarChart() {
    val days = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
    val heights = listOf(0.45f, 0.65f, 0.55f, 0.85f, 0.95f, 1.0f, 0.70f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = BakalaCardDark,
        border = BorderStroke(1.dp, BakalaCardBorderDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            days.forEachIndexed { index, day ->
                val ratio = heights[index]
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .fillMaxHeight(ratio)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(
                                if (index == 5 || index == 4) BakalaAmber
                                else BakalaEmerald
                            )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = day, color = BakalaTextMutedDark, fontSize = 10.sp)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA — PERFIL & DADOS CADASTRAIS DO MOTORISTA
// -------------------------------------------------------------
@Composable
fun DriverProfileScreen(
    uiState: BakalaUiState,
    onBack: () -> Unit,
    onEditRegister: () -> Unit = {},
    onNewRegister: () -> Unit = {}
) {
    val driver = uiState.currentDriver

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BakalaObsidian)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(52.dp))

        // Top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BakalaCardDark)
                    .testTag("driver_profile_back_btn")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Perfil do Motorista",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Profile Avatar Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = BakalaSurfaceDark,
            border = BorderStroke(1.dp, BakalaAmber.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.avatar_carlos_1788170404621),
                    contentDescription = driver.name,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(2.dp, BakalaAmber, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = driver.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = driver.phone,
                        color = BakalaTextMutedDark,
                        fontSize = 13.sp
                    )
                    Text(
                        text = driver.email,
                        color = BakalaTechBlueLight,
                        fontSize = 12.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BakalaAmber.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = BakalaAmber,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${driver.rating} • ${driver.completedTrips} viagens",
                                    color = BakalaAmber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Registered Address, Emergency & Vehicle Highlight Cards
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = BakalaSurfaceDark,
            border = BorderStroke(1.dp, BakalaCardBorderDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Morada
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = BakalaAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Morada Cadastrada",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BakalaTextMutedDark
                        )
                        Text(
                            text = "${driver.address} (${driver.municipality})",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BakalaCardBorderDark)
                Spacer(modifier = Modifier.height(10.dp))

                // Viatura
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = BakalaTechBlueLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Viatura Registada",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BakalaTextMutedDark
                        )
                        Text(
                            text = "${driver.vehicleModel} • ${driver.plate} (${driver.vehicleColor}, ${driver.vehicleYear})",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BakalaCardBorderDark)
                Spacer(modifier = Modifier.height(10.dp))

                // Contacto de Emergência
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = BakalaCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Contacto de Emergência do Motorista (SOS)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BakalaTextMutedDark
                        )
                        Text(
                            text = "${driver.emergencyContactName}: ${driver.emergencyContactPhone}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Menu List
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DriverProfileOptionItem(
                icon = Icons.Default.Edit,
                title = "Editar Dados de Cadastro",
                subtitle = "Atualizar Morada, Emergência e Viatura",
                onClick = onEditRegister,
                tag = "driver_edit_registration_btn"
            )

            DriverProfileOptionItem(
                icon = Icons.Default.PersonAdd,
                title = "Criar Novo Registo / Conta",
                subtitle = "Cadastrar outro motorista parceiro",
                onClick = onNewRegister,
                tag = "driver_new_registration_btn"
            )

            DriverProfileOptionItem(
                icon = Icons.Default.VerifiedUser,
                title = "Estado dos Documentos",
                subtitle = "Carta de Condução e Livrete: ${driver.documentStatus}",
                onClick = {},
                tag = "driver_doc_status_btn"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun DriverProfileOptionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag(tag),
        color = BakalaCardDark,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BakalaCardBorderDark)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(BakalaAmber.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = BakalaAmber, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = subtitle, color = BakalaTextMutedDark, fontSize = 11.sp)
                }
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = BakalaTextMutedDark, modifier = Modifier.size(18.dp))
        }
    }
}

