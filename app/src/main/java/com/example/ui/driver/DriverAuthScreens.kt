package com.example.ui.driver

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DriverScreenState
import com.example.model.RideCategory
import com.example.ui.components.BakalaBrandHeader
import com.example.ui.theme.*
import com.example.viewmodel.BakalaUiState
import com.example.viewmodel.BakalaViewModel

// -------------------------------------------------------------
// STEP INDICATOR COMPONENT FOR DRIVERS
// -------------------------------------------------------------
@Composable
private fun DriverRegistrationStepIndicator(
    currentStep: Int,
    totalSteps: Int = 3,
    stepTitle: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PASSO $currentStep DE $totalSteps",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = BakalaAmber
            )
            Text(
                text = stepTitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = BakalaTextMutedDark
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (i in 1..totalSteps) {
                val active = i <= currentStep
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (active) BakalaAmber else BakalaCardBorderDark
                        )
                )
            }
        }
    }
}

// -------------------------------------------------------------
// ETAPA 1 — CADASTRO DE MOTORISTA: IDENTIFICAÇÃO (TELEFONE / EMAIL)
// -------------------------------------------------------------
@Composable
fun DriverRegistrationContactScreen(
    viewModel: BakalaViewModel,
    uiState: BakalaUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BakalaObsidian)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(28.dp))
            BakalaBrandHeader()

            Spacer(modifier = Modifier.height(14.dp))

            // Driver partner badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BakalaAmber.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, BakalaAmber.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = BakalaAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "PORTAL DO MOTORISTA PARCEIRO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = BakalaAmber
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            DriverRegistrationStepIndicator(
                currentStep = 1,
                totalSteps = 3,
                stepTitle = "Acesso & Validação"
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Cadastrar como Motorista",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )

            Text(
                text = "Conecte-se à maior rede de mobilidade urbana de Luanda com taxa transparente de apenas 15% e repasses diários.",
                style = MaterialTheme.typography.bodyMedium,
                color = BakalaTextMutedDark,
                modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
            )

            // Selector Tab: Telefone vs Email
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BakalaCardDark,
                border = BorderStroke(1.dp, BakalaCardBorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    Surface(
                        onClick = { viewModel.setDriverRegUsePhone(true) },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("driver_reg_tab_phone"),
                        color = if (uiState.driverRegUsePhone) BakalaAmber else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = if (uiState.driverRegUsePhone) BakalaObsidian else BakalaTextMutedDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Nº Telefone",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (uiState.driverRegUsePhone) BakalaObsidian else BakalaTextMutedDark
                            )
                        }
                    }

                    Surface(
                        onClick = { viewModel.setDriverRegUsePhone(false) },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("driver_reg_tab_email"),
                        color = if (!uiState.driverRegUsePhone) BakalaAmber else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = if (!uiState.driverRegUsePhone) BakalaObsidian else BakalaTextMutedDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "E-mail",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (!uiState.driverRegUsePhone) BakalaObsidian else BakalaTextMutedDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (uiState.driverRegUsePhone) {
                OutlinedTextField(
                    value = uiState.driverRegPhoneInput,
                    onValueChange = { viewModel.onDriverRegPhoneChange(it) },
                    label = { Text("Número de Telefone do Motorista") },
                    placeholder = { Text("+244 9XX XXX XXX") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.PhoneIphone,
                            contentDescription = null,
                            tint = BakalaAmber
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_reg_phone_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BakalaAmber,
                        unfocusedBorderColor = BakalaCardBorderDark,
                        focusedLabelColor = BakalaAmberLight,
                        unfocusedContainerColor = BakalaCardDark,
                        focusedContainerColor = BakalaCardDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            } else {
                OutlinedTextField(
                    value = uiState.driverRegEmailInput,
                    onValueChange = { viewModel.onDriverRegEmailChange(it) },
                    label = { Text("Endereço de E-mail do Motorista") },
                    placeholder = { Text("motorista@bakala.ao") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AlternateEmail,
                            contentDescription = null,
                            tint = BakalaAmber
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_reg_email_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BakalaAmber,
                        unfocusedBorderColor = BakalaCardBorderDark,
                        focusedLabelColor = BakalaAmberLight,
                        unfocusedContainerColor = BakalaCardDark,
                        focusedContainerColor = BakalaCardDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            }

            // Error display
            if (uiState.driverRegFormError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BakalaCrimson.copy(alpha = 0.15f))
                        .padding(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = BakalaCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.driverRegFormError,
                        style = MaterialTheme.typography.bodySmall,
                        color = BakalaCrimson
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Requirements Info Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BakalaSurfaceDark,
                border = BorderStroke(1.dp, BakalaCardBorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Requisitos em Luanda:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = BakalaEmerald, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Carta de Condução angolana válida", style = MaterialTheme.typography.bodySmall, color = BakalaTextMutedDark)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = BakalaEmerald, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Viatura ligeira com livrete ou título de propriedade", style = MaterialTheme.typography.bodySmall, color = BakalaTextMutedDark)
                    }
                }
            }
        }

        // Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.sendDriverRegistrationOtp() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("driver_reg_send_otp_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Continuar & Receber Código",
                        color = BakalaObsidian,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = BakalaObsidian,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Já é motorista cadastrado?",
                    style = MaterialTheme.typography.bodySmall,
                    color = BakalaTextMutedDark
                )
                TextButton(
                    onClick = { viewModel.setDriverState(DriverScreenState.HOME) },
                    modifier = Modifier.testTag("driver_reg_goto_home_button")
                ) {
                    Text(
                        text = "Ir para o Painel",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = BakalaAmber
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ETAPA 2 — CADASTRO DE MOTORISTA: CONFIRMAÇÃO (OTP)
// -------------------------------------------------------------
@Composable
fun DriverRegistrationOtpScreen(
    viewModel: BakalaViewModel,
    uiState: BakalaUiState,
    modifier: Modifier = Modifier
) {
    val destinationContact = if (uiState.driverRegUsePhone) uiState.driverRegPhoneInput else uiState.driverRegEmailInput

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BakalaObsidian)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(28.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { viewModel.setDriverState(DriverScreenState.REGISTER_CONTACT) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BakalaCardDark)
                        .testTag("driver_otp_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                BakalaBrandHeader()
            }

            Spacer(modifier = Modifier.height(24.dp))

            DriverRegistrationStepIndicator(
                currentStep = 2,
                totalSteps = 3,
                stepTitle = "Confirmação de Segurança"
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Código de Confirmação",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )

            Text(
                text = "Introduza o código de segurança de 4 dígitos enviado para $destinationContact para ativar a sua conta de motorista.",
                style = MaterialTheme.typography.bodyMedium,
                color = BakalaTextMutedDark,
                modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
            )

            // OTP Input Field
            OutlinedTextField(
                value = uiState.driverRegOtpInput,
                onValueChange = { viewModel.onDriverRegOtpChange(it) },
                label = { Text("Código de 4 Dígitos do Motorista") },
                placeholder = { Text("Ex: ${uiState.driverRegGeneratedOtp}") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Pin,
                        contentDescription = null,
                        tint = BakalaAmber
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("driver_reg_otp_input"),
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

            // Auto-fill Demo Chip
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BakalaAmber.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, BakalaAmber.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.onDriverRegOtpChange(uiState.driverRegGeneratedOtp)
                    }
                    .testTag("driver_otp_auto_fill_chip")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = BakalaAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Código gerado para validação:",
                                style = MaterialTheme.typography.labelSmall,
                                color = BakalaTextMutedDark
                            )
                            Text(
                                text = uiState.driverRegGeneratedOtp,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 3.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BakalaAmber
                    ) {
                        Text(
                            text = "Preencher",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = BakalaObsidian,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Error display
            if (uiState.driverRegOtpError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BakalaCrimson.copy(alpha = 0.15f))
                        .padding(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = BakalaCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.driverRegOtpError,
                        style = MaterialTheme.typography.bodySmall,
                        color = BakalaCrimson
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Resend link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Não recebeu o código?",
                    style = MaterialTheme.typography.bodySmall,
                    color = BakalaTextMutedDark
                )
                TextButton(
                    onClick = { viewModel.resendDriverRegistrationOtp() },
                    modifier = Modifier.testTag("driver_otp_resend_button")
                ) {
                    Text(
                        text = "Reenviar Código",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = BakalaAmber
                    )
                }
            }
        }

        // Action Buttons
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.verifyDriverRegistrationOtp() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("driver_otp_confirm_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
            ) {
                Text(
                    text = "Confirmar Código & Prosseguir",
                    color = BakalaObsidian,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------
// ETAPA 3 — CADASTRO DE MOTORISTA: DADOS, MORADA, EMERGÊNCIA E VIATURA
// -------------------------------------------------------------
@Composable
fun DriverRegistrationDetailsScreen(
    viewModel: BakalaViewModel,
    uiState: BakalaUiState,
    modifier: Modifier = Modifier
) {
    val luandaMunicipalities = listOf(
        "Rangel", "Maianga", "Talatona", "Ingombota", "Viana", "Cazenga", "Kilamba", "Belas"
    )

    val vehicleColors = listOf(
        "Branco", "Prata", "Preto", "Azul", "Cinzento", "Vermelho"
    )

    val vehicleYears = listOf(
        "2024", "2023", "2022", "2021", "2020", "2019", "2018"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BakalaObsidian)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(28.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { viewModel.setDriverState(DriverScreenState.REGISTER_OTP) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BakalaCardDark)
                        .testTag("driver_details_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                BakalaBrandHeader()
            }

            Spacer(modifier = Modifier.height(24.dp))

            DriverRegistrationStepIndicator(
                currentStep = 3,
                totalSteps = 3,
                stepTitle = "Perfil, Morada & Viatura"
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Dados do Motorista & Veículo",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )

            Text(
                text = "Preencha a sua morada em Luanda, contacto de emergência para assistência e os dados da sua viatura.",
                style = MaterialTheme.typography.bodyMedium,
                color = BakalaTextMutedDark,
                modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
            )

            // Bloco 1: Identificação Pessoal
            Text(
                text = "1. IDENTIFICAÇÃO PESSOAL",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = BakalaAmber
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.driverRegFirstName,
                    onValueChange = { viewModel.onDriverRegFirstNameChange(it) },
                    label = { Text("Primeiro Nome") },
                    placeholder = { Text("Ex: Carlos") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("driver_reg_first_name_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BakalaAmber,
                        unfocusedBorderColor = BakalaCardBorderDark,
                        focusedLabelColor = BakalaAmberLight,
                        unfocusedContainerColor = BakalaCardDark,
                        focusedContainerColor = BakalaCardDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = uiState.driverRegLastName,
                    onValueChange = { viewModel.onDriverRegLastNameChange(it) },
                    label = { Text("Último Nome") },
                    placeholder = { Text("Ex: Manuel") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("driver_reg_last_name_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BakalaAmber,
                        unfocusedBorderColor = BakalaCardBorderDark,
                        focusedLabelColor = BakalaAmberLight,
                        unfocusedContainerColor = BakalaCardDark,
                        focusedContainerColor = BakalaCardDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Morada / Endereço em Luanda
            OutlinedTextField(
                value = uiState.driverRegAddress,
                onValueChange = { viewModel.onDriverRegAddressChange(it) },
                label = { Text("Morada / Rua em Luanda") },
                placeholder = { Text("Ex: Rua N'gola Kiluanje, 88") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = BakalaAmber
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("driver_reg_address_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BakalaAmber,
                    unfocusedBorderColor = BakalaCardBorderDark,
                    focusedLabelColor = BakalaAmberLight,
                    unfocusedContainerColor = BakalaCardDark,
                    focusedContainerColor = BakalaCardDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Município Chips
            Text(
                text = "Município de Operação Principal",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = BakalaTextMutedDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(luandaMunicipalities) { mun ->
                    val isSelected = uiState.driverRegMunicipality.contains(mun)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onDriverRegMunicipalityChange("$mun, Luanda") },
                        label = { Text(mun) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BakalaAmber,
                            selectedLabelColor = BakalaObsidian,
                            containerColor = BakalaCardDark,
                            labelColor = BakalaTextMutedDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isSelected) BakalaAmber else BakalaCardBorderDark,
                            selectedBorderColor = BakalaAmberLight,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bloco 2: Contacto de Emergência (SOS & Apoio ao Motorista)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BakalaSurfaceDark,
                border = BorderStroke(1.dp, BakalaCrimson.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(BakalaCrimson.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = BakalaCrimson,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Contacto de Emergências do Motorista (SOS)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Em caso de incidentes na estrada ou acionamento do botão SOS pelo motorista, este número de apoio será notificado imediatamente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BakalaTextMutedDark
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uiState.driverRegEmergencyName,
                        onValueChange = { viewModel.onDriverRegEmergencyNameChange(it) },
                        label = { Text("Nome do Contacto de Emergência") },
                        placeholder = { Text("Ex: Esperança Manuel (Esposa)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PersonOutline,
                                contentDescription = null,
                                tint = BakalaCrimson
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_reg_emergency_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BakalaCrimson,
                            unfocusedBorderColor = BakalaCardBorderDark,
                            focusedLabelColor = BakalaCrimson,
                            unfocusedContainerColor = BakalaCardDark,
                            focusedContainerColor = BakalaCardDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = uiState.driverRegEmergencyPhone,
                        onValueChange = { viewModel.onDriverRegEmergencyPhoneChange(it) },
                        label = { Text("Telefone de Emergência (+244)") },
                        placeholder = { Text("+244 923 111 222") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PhoneCallback,
                                contentDescription = null,
                                tint = BakalaCrimson
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_reg_emergency_phone_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BakalaCrimson,
                            unfocusedBorderColor = BakalaCardBorderDark,
                            focusedLabelColor = BakalaCrimson,
                            unfocusedContainerColor = BakalaCardDark,
                            focusedContainerColor = BakalaCardDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bloco 3: Dados da Viatura
            Text(
                text = "2. DADOS DA VIATURA",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = BakalaTechBlueLight
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.driverRegVehicleModel,
                onValueChange = { viewModel.onDriverRegVehicleModelChange(it) },
                label = { Text("Marca e Modelo do Carro") },
                placeholder = { Text("Ex: Toyota Corolla, Hyundai Accent") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = BakalaTechBlueLight
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("driver_reg_vehicle_model_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BakalaTechBlue,
                    unfocusedBorderColor = BakalaCardBorderDark,
                    focusedLabelColor = BakalaTechBlueLight,
                    unfocusedContainerColor = BakalaCardDark,
                    focusedContainerColor = BakalaCardDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.driverRegPlate,
                    onValueChange = { viewModel.onDriverRegPlateChange(it) },
                    label = { Text("Matrícula (Placa)") },
                    placeholder = { Text("LD-24-XX") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Pin,
                            contentDescription = null,
                            tint = BakalaTechBlueLight
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("driver_reg_plate_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BakalaTechBlue,
                        unfocusedBorderColor = BakalaCardBorderDark,
                        focusedLabelColor = BakalaTechBlueLight,
                        unfocusedContainerColor = BakalaCardDark,
                        focusedContainerColor = BakalaCardDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = uiState.driverRegVehicleYear,
                    onValueChange = { viewModel.onDriverRegVehicleYearChange(it) },
                    label = { Text("Ano Fabrico") },
                    placeholder = { Text("2021") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("driver_reg_year_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BakalaTechBlue,
                        unfocusedBorderColor = BakalaCardBorderDark,
                        focusedLabelColor = BakalaTechBlueLight,
                        unfocusedContainerColor = BakalaCardDark,
                        focusedContainerColor = BakalaCardDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Cor da Viatura Chips
            Text(
                text = "Cor da Viatura",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = BakalaTextMutedDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(vehicleColors) { color ->
                    val isSelected = uiState.driverRegVehicleColor == color
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onDriverRegVehicleColorChange(color) },
                        label = { Text(color) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BakalaTechBlue,
                            selectedLabelColor = Color.White,
                            containerColor = BakalaCardDark,
                            labelColor = BakalaTextMutedDark
                        )
                    )
                }
            }

            // Error display
            if (uiState.driverRegFormError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BakalaCrimson.copy(alpha = 0.15f))
                        .padding(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = BakalaCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.driverRegFormError,
                        style = MaterialTheme.typography.bodySmall,
                        color = BakalaCrimson
                    )
                }
            }
        }

        // Final Submit Button
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.completeDriverRegistration() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("complete_driver_registration_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakalaAmber)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = BakalaObsidian,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "FINALIZAR CADASTRO DE MOTORISTA",
                        color = BakalaObsidian,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}
