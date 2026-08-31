package com.example.ui.passenger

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PassengerScreenState
import com.example.ui.components.BakalaBrandHeader
import com.example.ui.theme.*
import com.example.viewmodel.BakalaUiState
import com.example.viewmodel.BakalaViewModel

// -------------------------------------------------------------
// STEP INDICATOR COMPONENT
// -------------------------------------------------------------
@Composable
private fun RegistrationStepIndicator(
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
                color = BakalaTechBlueLight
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
                            if (active) BakalaTechBlue else BakalaCardBorderDark
                        )
                )
            }
        }
    }
}

// -------------------------------------------------------------
// ETAPA 1 — IDENTIFICAÇÃO (TELEFONE OU EMAIL)
// -------------------------------------------------------------
@Composable
fun PassengerRegistrationContactScreen(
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

            Spacer(modifier = Modifier.height(24.dp))

            RegistrationStepIndicator(
                currentStep = 1,
                totalSteps = 3,
                stepTitle = "Contacto e Acesso"
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Criar Conta BAKALA",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )

            Text(
                text = "Registe-se para viajar com segurança, rastreamento em tempo real e pagamentos integrados em Luanda.",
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
                        onClick = { viewModel.setRegUsePhone(true) },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("reg_tab_phone"),
                        color = if (uiState.regUsePhone) BakalaTechBlue else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = if (uiState.regUsePhone) Color.White else BakalaTextMutedDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Nº Telefone",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (uiState.regUsePhone) Color.White else BakalaTextMutedDark
                            )
                        }
                    }

                    Surface(
                        onClick = { viewModel.setRegUsePhone(false) },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("reg_tab_email"),
                        color = if (!uiState.regUsePhone) BakalaTechBlue else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = if (!uiState.regUsePhone) Color.White else BakalaTextMutedDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "E-mail",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (!uiState.regUsePhone) Color.White else BakalaTextMutedDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (uiState.regUsePhone) {
                OutlinedTextField(
                    value = uiState.regPhoneInput,
                    onValueChange = { viewModel.onRegPhoneChange(it) },
                    label = { Text("Número de Telefone Angolano") },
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
                        .testTag("reg_phone_input"),
                    shape = RoundedCornerShape(16.dp),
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
            } else {
                OutlinedTextField(
                    value = uiState.regEmailInput,
                    onValueChange = { viewModel.onRegEmailChange(it) },
                    label = { Text("Endereço de E-mail") },
                    placeholder = { Text("exemplo@bakala.ao") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AlternateEmail,
                            contentDescription = null,
                            tint = BakalaTechBlueLight
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_email_input"),
                    shape = RoundedCornerShape(16.dp),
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

            // Error display
            if (uiState.regFormError != null) {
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
                        text = uiState.regFormError,
                        style = MaterialTheme.typography.bodySmall,
                        color = BakalaCrimson
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Informational badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BakalaSurfaceDark,
                border = BorderStroke(1.dp, BakalaCardBorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = BakalaCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Um código de confirmação será enviado para verificar a titularidade do contacto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BakalaTextMutedDark
                    )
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
                onClick = { viewModel.sendRegistrationOtp() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("reg_send_otp_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakalaTechBlue)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Continuar & Receber Código",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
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
                    text = "Já possui uma conta?",
                    style = MaterialTheme.typography.bodySmall,
                    color = BakalaTextMutedDark
                )
                TextButton(
                    onClick = { viewModel.setPassengerState(PassengerScreenState.LOGIN) },
                    modifier = Modifier.testTag("reg_goto_login_button")
                ) {
                    Text(
                        text = "Fazer Login",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = BakalaAmber
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ETAPA 2 — CONFIRMAÇÃO DE CÓDIGO (OTP)
// -------------------------------------------------------------
@Composable
fun PassengerRegistrationOtpScreen(
    viewModel: BakalaViewModel,
    uiState: BakalaUiState,
    modifier: Modifier = Modifier
) {
    val destinationContact = if (uiState.regUsePhone) uiState.regPhoneInput else uiState.regEmailInput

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
                    onClick = { viewModel.setPassengerState(PassengerScreenState.REGISTER_CONTACT) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BakalaCardDark)
                        .testTag("otp_back_button")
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

            RegistrationStepIndicator(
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
                text = "Introduza o código de 4 dígitos enviado para $destinationContact para confirmar a sua identidade.",
                style = MaterialTheme.typography.bodyMedium,
                color = BakalaTextMutedDark,
                modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
            )

            // OTP Input Field
            OutlinedTextField(
                value = uiState.regOtpInput,
                onValueChange = { viewModel.onRegOtpChange(it) },
                label = { Text("Código de 4 Dígitos") },
                placeholder = { Text("Ex: ${uiState.regGeneratedOtp}") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Pin,
                        contentDescription = null,
                        tint = BakalaCyan
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_otp_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BakalaCyan,
                    unfocusedBorderColor = BakalaCardBorderDark,
                    focusedLabelColor = BakalaCyan,
                    unfocusedContainerColor = BakalaCardDark,
                    focusedContainerColor = BakalaCardDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true
            )

            // Quick Demo Hint Chip
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BakalaTechBlue.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, BakalaTechBlue.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.onRegOtpChange(uiState.regGeneratedOtp)
                    }
                    .testTag("otp_auto_fill_chip")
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
                            tint = BakalaTechBlueLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Código gerado para validação:",
                                style = MaterialTheme.typography.labelSmall,
                                color = BakalaTextMutedDark
                            )
                            Text(
                                text = uiState.regGeneratedOtp,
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
                        color = BakalaTechBlue
                    ) {
                        Text(
                            text = "Preencher",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // OTP Error display
            if (uiState.regOtpError != null) {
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
                        text = uiState.regOtpError,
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
                    onClick = { viewModel.resendRegistrationOtp() },
                    modifier = Modifier.testTag("otp_resend_button")
                ) {
                    Text(
                        text = "Reenviar Código",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = BakalaCyan
                    )
                }
            }
        }

        // Action Buttons
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.verifyRegistrationOtp() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("otp_confirm_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakalaCyan)
            ) {
                Text(
                    text = "Confirmar Código",
                    color = BakalaObsidian,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------
// ETAPA 3 — DADOS DO PERFIL, MORADA E NÚMERO DE EMERGÊNCIA
// -------------------------------------------------------------
@Composable
fun PassengerRegistrationDetailsScreen(
    viewModel: BakalaViewModel,
    uiState: BakalaUiState,
    modifier: Modifier = Modifier
) {
    val luandaMunicipalities = listOf(
        "Maianga", "Talatona", "Ingombota", "Kilamba", "Patriota", "Viana", "Cazenga", "Belas"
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
                    onClick = { viewModel.setPassengerState(PassengerScreenState.REGISTER_OTP) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BakalaCardDark)
                        .testTag("details_back_button")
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

            RegistrationStepIndicator(
                currentStep = 3,
                totalSteps = 3,
                stepTitle = "Perfil & Segurança"
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Complete os seus Dados",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )

            Text(
                text = "Preencha o seu nome, morada e o número de emergências para ativação imediata do botão SOS.",
                style = MaterialTheme.typography.bodyMedium,
                color = BakalaTextMutedDark,
                modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
            )

            // Primeiro e Último Nome (Row)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.regFirstName,
                    onValueChange = { viewModel.onRegFirstNameChange(it) },
                    label = { Text("Primeiro Nome") },
                    placeholder = { Text("Ex: Deny") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reg_first_name_input"),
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
                    value = uiState.regLastName,
                    onValueChange = { viewModel.onRegLastNameChange(it) },
                    label = { Text("Último Nome") },
                    placeholder = { Text("Ex: Kiala") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reg_last_name_input"),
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

            Spacer(modifier = Modifier.height(14.dp))

            // Morada / Endereço
            OutlinedTextField(
                value = uiState.regAddress,
                onValueChange = { viewModel.onRegAddressChange(it) },
                label = { Text("Morada / Rua em Luanda") },
                placeholder = { Text("Ex: Av. Revolução de Outubro, Edifício 14") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = BakalaAmber
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_address_input"),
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

            Spacer(modifier = Modifier.height(12.dp))

            // Município / Bairro Selector Chips
            Text(
                text = "Município de Residência",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = BakalaTextMutedDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(luandaMunicipalities) { mun ->
                    val isSelected = uiState.regMunicipality.contains(mun)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onRegMunicipalityChange("$mun, Luanda") },
                        label = { Text(mun) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BakalaTechBlue,
                            selectedLabelColor = Color.White,
                            containerColor = BakalaCardDark,
                            labelColor = BakalaTextMutedDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isSelected) BakalaTechBlue else BakalaCardBorderDark,
                            selectedBorderColor = BakalaTechBlueLight,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bloco de Segurança: Contacto de Emergência (SOS)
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
                            text = "Contacto de Emergências (SOS)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Caso ative o botão SOS em qualquer corrida, este contacto e as autoridades receberão a sua localização GPS em tempo real.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BakalaTextMutedDark
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = uiState.regEmergencyName,
                        onValueChange = { viewModel.onRegEmergencyNameChange(it) },
                        label = { Text("Nome do Contacto de Emergência") },
                        placeholder = { Text("Ex: Maria Kiala (Irmã / Cônjuge)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PersonOutline,
                                contentDescription = null,
                                tint = BakalaCrimson
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_emergency_name_input"),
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
                        value = uiState.regEmergencyPhone,
                        onValueChange = { viewModel.onRegEmergencyPhoneChange(it) },
                        label = { Text("Número de Emergência (+244)") },
                        placeholder = { Text("+244 912 345 678") },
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
                            .testTag("reg_emergency_phone_input"),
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

            // Error display
            if (uiState.regFormError != null) {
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
                        text = uiState.regFormError,
                        style = MaterialTheme.typography.bodySmall,
                        color = BakalaCrimson
                    )
                }
            }
        }

        // Complete Registration Button
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.completeRegistration() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("complete_registration_button"),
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
                        text = "FINALIZAR CADASTRO & ENTRAR",
                        color = BakalaObsidian,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}
