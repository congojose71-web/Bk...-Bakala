package com.example.ui.passenger

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.MockMobilityData
import com.example.model.*
import com.example.ui.components.BakalaActiveTripCard
import com.example.ui.components.BakalaBrandHeader
import com.example.ui.components.BakalaInteractiveMap
import com.example.ui.theme.*
import com.example.viewmodel.BakalaUiState
import com.example.viewmodel.BakalaViewModel

@Composable
fun PassengerRootScreen(
    viewModel: BakalaViewModel,
    uiState: BakalaUiState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BakalaObsidian)
    ) {
        when (uiState.passengerState) {
            PassengerScreenState.SPLASH -> {
                PassengerSplashScreen(
                    onProceed = { viewModel.setPassengerState(PassengerScreenState.HOME) }
                )
            }
            PassengerScreenState.LOGIN -> {
                PassengerLoginScreen(
                    phoneNumber = uiState.phoneNumberInput,
                    onPhoneChange = { viewModel.onPhoneNumberChange(it) },
                    onContinue = { viewModel.setPassengerState(PassengerScreenState.HOME) },
                    onDemoLogin = { viewModel.loginAsDemoUser() },
                    onStartRegister = { viewModel.startRegistrationFlow(fromScratch = true) }
                )
            }
            PassengerScreenState.REGISTER_CONTACT -> {
                PassengerRegistrationContactScreen(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
            PassengerScreenState.REGISTER_OTP -> {
                PassengerRegistrationOtpScreen(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
            PassengerScreenState.REGISTER_DETAILS -> {
                PassengerRegistrationDetailsScreen(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
            PassengerScreenState.HOME -> {
                PassengerHomeScreen(
                    uiState = uiState,
                    onSearchDestinationClick = { viewModel.setPassengerState(PassengerScreenState.SEARCH_DESTINATION) },
                    onCategorySelect = { viewModel.selectCategory(it) },
                    onProfileClick = { viewModel.setPassengerState(PassengerScreenState.PROFILE) },
                    onQuickDestinationSelect = { viewModel.selectDestination(it) }
                )
            }
            PassengerScreenState.SEARCH_DESTINATION -> {
                DestinationSearchScreen(
                    onBack = { viewModel.setPassengerState(PassengerScreenState.HOME) },
                    onSelectLocation = { viewModel.selectDestination(it) }
                )
            }
            PassengerScreenState.CONFIRM_RIDE -> {
                RideConfirmationScreen(
                    uiState = uiState,
                    onBack = { viewModel.setPassengerState(PassengerScreenState.HOME) },
                    onSelectCategory = { viewModel.selectCategory(it) },
                    onRequestRide = { viewModel.requestRide() }
                )
            }
            PassengerScreenState.SEARCHING_DRIVER -> {
                SearchingDriverScreen(
                    uiState = uiState,
                    onCancel = { viewModel.cancelActiveRide() }
                )
            }
            PassengerScreenState.DRIVER_ASSIGNED -> {
                DriverAssignedScreen(
                    uiState = uiState,
                    onCallDriver = { /* Demo phone intent */ },
                    onMessageDriver = { /* Demo chat */ },
                    onShareRide = { viewModel.toggleShareDialog(true) },
                    onSimulateStart = { viewModel.startTripProgressSimulation(); viewModel.setPassengerState(PassengerScreenState.RIDE_IN_PROGRESS) },
                    onCancel = { viewModel.cancelActiveRide() }
                )
            }
            PassengerScreenState.RIDE_IN_PROGRESS -> {
                RideInProgressScreen(
                    uiState = uiState,
                    onSos = { viewModel.toggleSosDialog(true) },
                    onShare = { viewModel.toggleShareDialog(true) },
                    onCancel = { viewModel.cancelActiveRide() },
                    onSimulateFinish = { viewModel.driverCompleteTrip() }
                )
            }
            PassengerScreenState.RIDE_COMPLETED -> {
                RideCompletedScreen(
                    uiState = uiState,
                    onComplete = { stars, comment -> viewModel.submitRating(stars, comment) }
                )
            }
            PassengerScreenState.PROFILE -> {
                PassengerProfileScreen(
                    uiState = uiState,
                    onBack = { viewModel.setPassengerState(PassengerScreenState.HOME) },
                    onHistoryClick = { viewModel.setPassengerState(PassengerScreenState.HISTORY) },
                    onEditRegister = { viewModel.startRegistrationFlow(fromScratch = false) },
                    onNewRegister = { viewModel.startRegistrationFlow(fromScratch = true) }
                )
            }
            PassengerScreenState.HISTORY -> {
                RideHistoryScreen(
                    historyItems = uiState.passengerHistory,
                    onBack = { viewModel.setPassengerState(PassengerScreenState.PROFILE) }
                )
            }
        }

        // Global Registration & Notification Toast Banner
        if (uiState.regSuccessToast != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 48.dp, start = 20.dp, end = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .testTag("reg_success_toast_banner"),
                shape = RoundedCornerShape(16.dp),
                color = BakalaEmerald,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = uiState.regSuccessToast,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                    IconButton(
                        onClick = { viewModel.clearRegToast() },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 1 — SPLASH SCREEN
// -------------------------------------------------------------
@Composable
fun PassengerSplashScreen(onProceed: () -> Unit) {
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(700))
        scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BakalaObsidian, Color(0xFF131A29), BakalaObsidian)
                )
            )
            .clickable { onProceed() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(listOf(BakalaAmber, BakalaAmberDark))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = "BAKALA Logo",
                    tint = BakalaObsidian,
                    modifier = Modifier.size(54.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "BAKALA",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )

            Text(
                text = "Mobilidade simples. Segura. Inteligente.",
                color = BakalaAmber,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            CircularProgressIndicator(
                color = BakalaAmber,
                strokeWidth = 3.dp,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// -------------------------------------------------------------
// TELA 2 — LOGIN
// -------------------------------------------------------------
@Composable
fun PassengerLoginScreen(
    phoneNumber: String,
    onPhoneChange: (String) -> Unit,
    onContinue: () -> Unit,
    onDemoLogin: () -> Unit,
    onStartRegister: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(40.dp))
            BakalaBrandHeader()

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Bem-vindo ao BAKALA",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Insira seu número de telefone para solicitar corridas em Luanda.",
                color = BakalaTextMutedDark,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = onPhoneChange,
                label = { Text("Número de telefone") },
                placeholder = { Text("+244 9XX XXX XXX") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = BakalaAmber
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_phone_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BakalaAmber,
                    unfocusedBorderColor = BakalaCardBorderDark,
                    focusedLabelColor = BakalaAmber,
                    unfocusedContainerColor = BakalaCardDark,
                    focusedContainerColor = BakalaCardDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("login_continue_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
            ) {
                Text(
                    text = "Continuar",
                    color = BakalaObsidian,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Create account button
            OutlinedButton(
                onClick = onStartRegister,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("login_create_account_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BakalaTechBlue),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = BakalaTechBlueLight
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = BakalaTechBlueLight,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Criar Nova Conta (Cadastro)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onDemoLogin() }
                    .testTag("login_demo_mode_button"),
                shape = RoundedCornerShape(16.dp),
                color = BakalaCardDark,
                border = BorderStroke(1.dp, BakalaAmber.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = null,
                        tint = BakalaAmber
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Continuar como demonstração (Deny)",
                        color = BakalaAmber,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Ao continuar, você aceita os Termos e Política de Privacidade do BAKALA Angola.",
                color = BakalaTextMutedDark,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// -------------------------------------------------------------
// TELA 4 — HOME DO PASSAGEIRO
// -------------------------------------------------------------
@Composable
fun PassengerHomeScreen(
    uiState: BakalaUiState,
    onSearchDestinationClick: () -> Unit,
    onCategorySelect: (RideCategory) -> Unit,
    onProfileClick: () -> Unit,
    onQuickDestinationSelect: (LuandaLocation) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Background Interactive Luanda Map
        BakalaInteractiveMap(
            modifier = Modifier.fillMaxSize(),
            appMode = AppMode.PASSENGER,
            nearbyVehicles = uiState.nearbyVehicles
        )

        // Gradient overlay for readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            BakalaObsidian.copy(alpha = 0.9f),
                            Color.Transparent,
                            BakalaObsidian.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp), // Space for top mode switcher
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Greeting + Profile
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Bom dia, Deny",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = BakalaEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "📍 Maianga, Luanda",
                            color = BakalaTextMutedDark,
                            fontSize = 13.sp
                        )
                    }
                }

                // Profile Avatar Button
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { onProfileClick() }
                        .testTag("home_avatar_button"),
                    shape = CircleShape,
                    border = BorderStroke(2.dp, BakalaAmber)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.avatar_deny_1788170418600),
                        contentDescription = "Perfil Deny",
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Bottom Panel: Search Destination + Categories + Quick Shortcuts
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                color = BakalaSurfaceDark.copy(alpha = 0.98f),
                tonalElevation = 8.dp,
                border = BorderStroke(1.dp, BakalaCardBorderDark)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Search Bar "Para onde vamos?"
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSearchDestinationClick() }
                            .testTag("where_to_search_box"),
                        color = BakalaCardDark,
                        border = BorderStroke(1.5.dp, BakalaAmber.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Pesquisar",
                                tint = BakalaAmber,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Para onde vamos?",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Escolher destino em Luanda...",
                                    color = BakalaTextMutedDark,
                                    fontSize = 12.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowForwardIos,
                                contentDescription = null,
                                tint = BakalaAmber,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Serviços BAKALA",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3 Category Cards: BAKALA Go, Comfort, Business
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryQuickCard(
                            title = "BAKALA Go",
                            price = "2.500 Kz",
                            icon = Icons.Default.DirectionsCar,
                            isSelected = uiState.selectedCategory == RideCategory.BAKALA_GO,
                            onClick = {
                                onCategorySelect(RideCategory.BAKALA_GO)
                                onSearchDestinationClick()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        CategoryQuickCard(
                            title = "Comfort",
                            price = "3.500 Kz",
                            icon = Icons.Default.AirportShuttle,
                            isSelected = uiState.selectedCategory == RideCategory.BAKALA_COMFORT,
                            onClick = {
                                onCategorySelect(RideCategory.BAKALA_COMFORT)
                                onSearchDestinationClick()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        CategoryQuickCard(
                            title = "Business",
                            price = "5.000 Kz",
                            icon = Icons.Default.ElectricCar,
                            isSelected = uiState.selectedCategory == RideCategory.BAKALA_BUSINESS,
                            onClick = {
                                onCategorySelect(RideCategory.BAKALA_BUSINESS)
                                onSearchDestinationClick()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Suggested Destinations
                    Text(
                        text = "Destinos Populares em Luanda",
                        color = BakalaTextMutedDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickDestinationChip(
                            name = "Talatona",
                            eta = "18 min",
                            onClick = { onQuickDestinationSelect(MockMobilityData.locations[1]) }
                        )
                        QuickDestinationChip(
                            name = "Ingombota",
                            eta = "10 min",
                            onClick = { onQuickDestinationSelect(MockMobilityData.locations[2]) }
                        )
                        QuickDestinationChip(
                            name = "Kilamba",
                            eta = "32 min",
                            onClick = { onQuickDestinationSelect(MockMobilityData.locations[3]) }
                        )
                        QuickDestinationChip(
                            name = "Aeroporto",
                            eta = "45 min",
                            onClick = { onQuickDestinationSelect(MockMobilityData.locations[5]) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryQuickCard(
    title: String,
    price: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("category_card_$title"),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) BakalaAmber.copy(alpha = 0.15f) else BakalaCardDark,
        border = BorderStroke(
            1.dp,
            if (isSelected) BakalaAmber else BakalaCardBorderDark
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) BakalaAmber else Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = price,
                color = BakalaAmber,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun QuickDestinationChip(name: String, eta: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("quick_dest_$name"),
        color = BakalaCardDark,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BakalaCardBorderDark)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = null,
                tint = BakalaAmber,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(text = name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(text = eta, color = BakalaTextMutedDark, fontSize = 10.sp)
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 5 — ESCOLHA DO DESTINO
// -------------------------------------------------------------
@Composable
fun DestinationSearchScreen(
    onBack: () -> Unit,
    onSelectLocation: (LuandaLocation) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(searchQuery) {
        if (searchQuery.isBlank()) MockMobilityData.locations
        else MockMobilityData.locations.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.municipality.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BakalaObsidian)
            .padding(top = 56.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        // Top Back Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BakalaCardDark)
                    .testTag("dest_search_back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Escolha seu Destino",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Digite seu destino em Luanda...") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = BakalaAmber)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Limpar", tint = BakalaTextMutedDark)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("destination_search_input"),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BakalaAmber,
                unfocusedBorderColor = BakalaCardBorderDark,
                focusedContainerColor = BakalaCardDark,
                unfocusedContainerColor = BakalaCardDark,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Destinos Sugeridos",
            color = BakalaAmber,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered) { location ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectLocation(location) }
                        .testTag("location_item_${location.id}"),
                    color = BakalaCardDark,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BakalaCardBorderDark)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BakalaAmber.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = BakalaAmber,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = location.name,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = location.municipality,
                                color = BakalaTextMutedDark,
                                fontSize = 12.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${location.etaMinutes} min",
                                color = BakalaEmerald,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${location.distanceKm} km",
                                color = BakalaTextMutedDark,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 6 & 7 — CONFIRMAÇÃO DA VIAGEM
// -------------------------------------------------------------
@Composable
fun RideConfirmationScreen(
    uiState: BakalaUiState,
    onBack: () -> Unit,
    onSelectCategory: (RideCategory) -> Unit,
    onRequestRide: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Interactive Map with Route
        BakalaInteractiveMap(
            modifier = Modifier.fillMaxSize(),
            appMode = AppMode.PASSENGER,
            activeRide = ActiveRide(
                driver = uiState.currentDriver,
                origin = uiState.selectedOrigin,
                destination = uiState.selectedDestination,
                status = RideStatus.IDLE
            )
        )

        // Top Back Action
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(top = 60.dp, start = 16.dp)
                .clip(CircleShape)
                .background(BakalaSurfaceDark)
                .testTag("confirm_back_button")
        ) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
        }

        // Bottom Sheet: Trip details & Categories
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
                Text(
                    text = "Confirmar Viagem",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Route summary box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = BakalaCardDark
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(BakalaEmerald))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = "Origem: ${uiState.selectedOrigin.name}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        Box(modifier = Modifier.padding(start = 4.dp).height(14.dp).width(2.dp).background(BakalaCardBorderDark))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(BakalaAmber))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = "Destino: ${uiState.selectedDestination.name}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }

                        Divider(color = BakalaCardBorderDark, modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Distância: ${uiState.selectedDestination.distanceKm} km",
                                color = BakalaTextMutedDark,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "Tempo estimado: ${uiState.selectedDestination.etaMinutes} min",
                                color = BakalaAmber,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Escolha a Categoria",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 3 Category Selector Rows
                CategorySelectRow(
                    category = RideCategory.BAKALA_GO,
                    price = "2.500 Kz",
                    isSelected = uiState.selectedCategory == RideCategory.BAKALA_GO,
                    onClick = { onSelectCategory(RideCategory.BAKALA_GO) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                CategorySelectRow(
                    category = RideCategory.BAKALA_COMFORT,
                    price = "3.500 Kz",
                    isSelected = uiState.selectedCategory == RideCategory.BAKALA_COMFORT,
                    onClick = { onSelectCategory(RideCategory.BAKALA_COMFORT) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                CategorySelectRow(
                    category = RideCategory.BAKALA_BUSINESS,
                    price = "5.000 Kz",
                    isSelected = uiState.selectedCategory == RideCategory.BAKALA_BUSINESS,
                    onClick = { onSelectCategory(RideCategory.BAKALA_BUSINESS) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Solicit Viagem CTA
                Button(
                    onClick = onRequestRide,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("request_ride_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.DirectionsCar, contentDescription = null, tint = BakalaObsidian)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SOLICITAR VIAGEM",
                            color = BakalaObsidian,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategorySelectRow(
    category: RideCategory,
    price: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("select_cat_${category.name}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) BakalaAmber.copy(alpha = 0.15f) else BakalaCardDark,
        border = BorderStroke(1.5.dp, if (isSelected) BakalaAmber else BakalaCardBorderDark)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) BakalaAmber else BakalaSurfaceDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = if (isSelected) BakalaObsidian else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = category.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = category.subtitle, color = BakalaTextMutedDark, fontSize = 11.sp)
            }
            Text(
                text = price,
                color = if (isSelected) BakalaAmber else Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// -------------------------------------------------------------
// TELA 8 — PROCURANDO MOTORISTA
// -------------------------------------------------------------
@Composable
fun SearchingDriverScreen(
    uiState: BakalaUiState,
    onCancel: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        BakalaInteractiveMap(
            modifier = Modifier.fillMaxSize(),
            appMode = AppMode.PASSENGER,
            activeRide = uiState.activeRide,
            isSearching = true
        )

        // Searching Overlay Card
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            color = BakalaSurfaceDark,
            tonalElevation = 10.dp,
            border = BorderStroke(1.dp, BakalaAmber.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    color = BakalaAmber,
                    strokeWidth = 4.dp,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Procurando motorista próximo...",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Conectando com motoristas disponíveis na Maianga e Luanda Sul.",
                    color = BakalaTextMutedDark,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                )

                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cancel_search_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BakalaCrimson),
                    border = BorderStroke(1.dp, BakalaCrimson)
                ) {
                    Text("Cancelar Solicitação")
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 9 — MOTORISTA ENCONTRADO
// -------------------------------------------------------------
@Composable
fun DriverAssignedScreen(
    uiState: BakalaUiState,
    onCallDriver: () -> Unit,
    onMessageDriver: () -> Unit,
    onShareRide: () -> Unit,
    onSimulateStart: () -> Unit,
    onCancel: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        BakalaInteractiveMap(
            modifier = Modifier.fillMaxSize(),
            appMode = AppMode.PASSENGER,
            activeRide = uiState.activeRide
        )

        // Bottom Active Trip Card Float
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            BakalaActiveTripCard(
                activeRide = uiState.activeRide,
                rideStatus = RideStatus.DRIVER_ASSIGNED,
                onCancelTrip = onCancel,
                onCallDriver = onCallDriver,
                onMessageDriver = onMessageDriver,
                onShareTrip = onShareRide
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Demo shortcut to trigger ride in progress
            Button(
                onClick = onSimulateStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("simulate_start_ride_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
            ) {
                Text(
                    text = "Embarcar & Iniciar Viagem",
                    color = BakalaObsidian,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------
// TELA 10 — CORRIDA EM ANDAMENTO
// -------------------------------------------------------------
@Composable
fun RideInProgressScreen(
    uiState: BakalaUiState,
    onSos: () -> Unit,
    onShare: () -> Unit,
    onCancel: () -> Unit = {},
    onSimulateFinish: () -> Unit
) {
    val ride = uiState.activeRide

    Box(modifier = Modifier.fillMaxSize()) {
        BakalaInteractiveMap(
            modifier = Modifier.fillMaxSize(),
            appMode = AppMode.PASSENGER,
            activeRide = ride
        )

        // Top Status Header
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 56.dp, start = 16.dp, end = 16.dp),
            shape = RoundedCornerShape(18.dp),
            color = BakalaSurfaceDark.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, BakalaEmerald.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(BakalaEmerald))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = "Viagem em Andamento", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Destino: ${ride?.destination?.name ?: "Talatona"}", color = BakalaAmber, fontSize = 12.sp)
                    }
                }

                // SOS Button
                Button(
                    onClick = onSos,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BakalaCrimson),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("sos_button")
                ) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "SOS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }

        // Bottom Active Trip Card & Actions
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            BakalaActiveTripCard(
                activeRide = ride,
                rideStatus = RideStatus.IN_PROGRESS,
                onCancelTrip = onCancel,
                onCallDriver = {},
                onMessageDriver = {},
                onShareTrip = onShare,
                onSosClick = onSos
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onSimulateFinish,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("finish_trip_sim_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakalaEmerald)
            ) {
                Text(
                    text = "Chegar ao Destino (Simular Conclusão)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun TelemetryStatItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(imageVector = icon, contentDescription = null, tint = BakalaAmber, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = BakalaTextMutedDark, fontSize = 11.sp)
    }
}

// -------------------------------------------------------------
// TELA 11 — FINAL DA VIAGEM
// -------------------------------------------------------------
@Composable
fun RideCompletedScreen(
    uiState: BakalaUiState,
    onComplete: (Int, String) -> Unit
) {
    var stars by remember { mutableStateOf(5) }
    var comment by remember { mutableStateOf("") }
    val ride = uiState.activeRide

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
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = BakalaEmerald,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Viagem Concluída!",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Valor: ${ride?.priceKz ?: 2500} Kz",
                color = BakalaAmber,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Trip Summary Card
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
                        Text(text = "Origem", color = BakalaTextMutedDark, fontSize = 12.sp)
                        Text(text = ride?.origin?.name ?: "Maianga", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Destino", color = BakalaTextMutedDark, fontSize = 12.sp)
                        Text(text = ride?.destination?.name ?: "Talatona", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Tempo Total", color = BakalaTextMutedDark, fontSize = 12.sp)
                        Text(text = "${ride?.estimatedMinutes ?: 18} min", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Distância", color = BakalaTextMutedDark, fontSize = 12.sp)
                        Text(text = "${ride?.distanceKm ?: 8.4} km", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Avalie sua viagem",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Star Rating Row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 1..5) {
                    IconButton(
                        onClick = { stars = i },
                        modifier = Modifier.size(40.dp).testTag("star_rate_$i")
                    ) {
                        Icon(
                            imageVector = if (i <= stars) Icons.Default.Star else Icons.Outlined.Star,
                            contentDescription = "Nota $i",
                            tint = if (i <= stars) BakalaAmber else BakalaTextMutedDark,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Comment Box
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                placeholder = { Text("Deixe um comentário sobre o motorista...") },
                modifier = Modifier.fillMaxWidth().testTag("rating_comment_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BakalaAmber,
                    unfocusedBorderColor = BakalaCardBorderDark,
                    focusedContainerColor = BakalaCardDark,
                    unfocusedContainerColor = BakalaCardDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                maxLines = 2
            )
        }

        Button(
            onClick = { onComplete(stars, comment) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("finish_rating_complete_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
        ) {
            Text(
                text = "CONCLUIR",
                color = BakalaObsidian,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        }
    }
}

// -------------------------------------------------------------
// TELA 12 & 13 — PERFIL E HISTÓRICO DO PASSAGEIRO
// -------------------------------------------------------------
@Composable
fun PassengerProfileScreen(
    uiState: BakalaUiState,
    onBack: () -> Unit,
    onHistoryClick: () -> Unit,
    onEditRegister: () -> Unit = {},
    onNewRegister: () -> Unit = {}
) {
    val user = uiState.currentPassenger

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BakalaObsidian)
            .padding(top = 56.dp, start = 20.dp, end = 20.dp, bottom = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.clip(CircleShape).background(BakalaCardDark).testTag("profile_back_btn")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Meu Perfil", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Profile Avatar Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = BakalaCardDark,
            border = BorderStroke(1.dp, BakalaCardBorderDark)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.avatar_deny_1788170418600),
                    contentDescription = user.name,
                    modifier = Modifier.size(60.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = user.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = user.phone, color = BakalaTextMutedDark, fontSize = 13.sp)
                    Text(text = user.email, color = BakalaTechBlueLight, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = BakalaAmber, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${user.rating} • ${user.totalTrips} viagens", color = BakalaAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Registered Address & Emergency Contact Highlight Cards
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = BakalaSurfaceDark,
            border = BorderStroke(1.dp, BakalaCardBorderDark)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Morada
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = BakalaAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Morada Cadastrada",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BakalaTextMutedDark
                        )
                        Text(
                            text = "${user.address} (${user.municipality})",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BakalaCardBorderDark)
                Spacer(modifier = Modifier.height(10.dp))

                // Emergência
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = BakalaCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Contacto de Emergência (SOS)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BakalaTextMutedDark
                        )
                        Text(
                            text = "${user.emergencyContactName}: ${user.emergencyContactPhone}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Menu items
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ProfileMenuItem(
                    icon = Icons.Default.Edit,
                    title = "Editar Dados de Cadastro",
                    subtitle = "Nome, Morada e Telefone de Emergência",
                    onClick = onEditRegister
                )
            }
            item {
                ProfileMenuItem(
                    icon = Icons.Default.PersonAdd,
                    title = "Criar Novo Registo / Conta",
                    subtitle = "Cadastrar outro passageiro na plataforma",
                    onClick = onNewRegister
                )
            }
            item {
                ProfileMenuItem(
                    icon = Icons.Default.History,
                    title = "Minhas Viagens",
                    subtitle = "Histórico completo em Luanda",
                    onClick = onHistoryClick
                )
            }
            item {
                ProfileMenuItem(
                    icon = Icons.Default.Payment,
                    title = "Métodos de Pagamento",
                    subtitle = "Multicaixa Express, Dinheiro, Cartão",
                    onClick = {}
                )
            }
            item {
                ProfileMenuItem(
                    icon = Icons.Default.Favorite,
                    title = "Locais Favoritos",
                    subtitle = "Casa, Trabalho, Aeroporto",
                    onClick = {}
                )
            }
            item {
                ProfileMenuItem(
                    icon = Icons.Default.Security,
                    title = "Segurança & SOS",
                    subtitle = "Contatos de emergência e PIN",
                    onClick = {}
                )
            }
            item {
                ProfileMenuItem(
                    icon = Icons.Default.Notifications,
                    title = "Notificações",
                    subtitle = "Alertas de viagens e promoções",
                    onClick = {}
                )
            }
            item {
                ProfileMenuItem(
                    icon = Icons.Default.Help,
                    title = "Ajuda & Suporte",
                    subtitle = "Fale com a equipe BAKALA",
                    onClick = {}
                )
            }
            item {
                ProfileMenuItem(
                    icon = Icons.Default.Description,
                    title = "Termos e Condições",
                    subtitle = "Regulamento da plataforma",
                    onClick = {}
                )
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("menu_item_$title"),
        shape = RoundedCornerShape(14.dp),
        color = BakalaCardDark,
        border = BorderStroke(1.dp, BakalaCardBorderDark)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(BakalaAmber.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = BakalaAmber, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = subtitle, color = BakalaTextMutedDark, fontSize = 11.sp)
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = BakalaTextMutedDark)
        }
    }
}

@Composable
fun RideHistoryScreen(
    historyItems: List<TripHistoryItem>,
    onBack: () -> Unit
) {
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
                modifier = Modifier.clip(CircleShape).background(BakalaCardDark).testTag("history_back_btn")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Histórico de Viagens", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(historyItems) { item ->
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
                            Text(text = "${item.origin} → ${item.destination}", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${item.priceKz} Kz", color = BakalaAmber, fontSize = 15.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = item.dateTime, color = BakalaTextMutedDark, fontSize = 12.sp)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BakalaEmerald.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = item.status,
                                    color = BakalaEmerald,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Divider(color = BakalaCardBorderDark, modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Motorista: ${item.driverName}", color = BakalaTextMutedDark, fontSize = 11.sp)
                            Text(text = item.category, color = BakalaAmber, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
