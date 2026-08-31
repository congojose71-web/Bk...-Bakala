package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MockMobilityData
import com.example.data.local.BakalaDatabase
import com.example.data.repository.BakalaOfflineRepository
import com.example.model.*
import com.example.navigation.BakalaDestination
import com.example.navigation.BakalaNavigationManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BakalaUiState(
    val currentMode: AppMode = AppMode.PASSENGER,
    val currentDestination: BakalaDestination = BakalaDestination.Passenger(PassengerScreenState.SPLASH),
    val passengerState: PassengerScreenState = PassengerScreenState.SPLASH,
    val driverState: DriverScreenState = DriverScreenState.HOME,
    val adminTab: AdminTab = AdminTab.DASHBOARD,
    val selectedOrigin: LuandaLocation = MockMobilityData.defaultOrigin,
    val selectedDestination: LuandaLocation = MockMobilityData.defaultDestination,
    val selectedCategory: RideCategory = RideCategory.BAKALA_GO,
    val activeRide: ActiveRide? = null,
    val currentDriver: DriverProfile = MockMobilityData.defaultDriver,
    val currentPassenger: PassengerProfile = MockMobilityData.allPassengers[0],
    val passengerHistory: List<TripHistoryItem> = MockMobilityData.defaultPassengerHistory,
    val adminMetrics: AdminPlatformMetrics = AdminPlatformMetrics(),
    val allDrivers: List<DriverProfile> = MockMobilityData.allDrivers,
    val allPassengers: List<PassengerProfile> = MockMobilityData.allPassengers,
    val adminTrips: List<TripHistoryItem> = MockMobilityData.adminRecentTrips,
    val nearbyVehicles: List<NearbyVehicle> = MockMobilityData.nearbyVehiclesInitial,
    val driverIsOnline: Boolean = true,
    val enteredPin: String = "",
    val pinError: Boolean = false,
    val userRating: Int = 5,
    val userFeedback: String = "",
    val phoneNumberInput: String = "+244 923 456 789",
    val showModeSwitcherSheet: Boolean = false,
    val showSosDialog: Boolean = false,
    val showShareDialog: Boolean = false,
    val isSimulationRunning: Boolean = false,
    val isDemoPitchGuideOpen: Boolean = false,
    val isNavigatingTransition: Boolean = false,
    val navigationLoadingMessage: String = "A alternar ecossistema BAKALA...",
    val transitionTargetMode: AppMode? = null,
    // --- Passenger Registration & Auth Flow State ---
    val regUsePhone: Boolean = true,
    val regPhoneInput: String = "+244 923 456 789",
    val regEmailInput: String = "deny.kiala@bakala.ao",
    val regOtpInput: String = "",
    val regGeneratedOtp: String = "8492",
    val regOtpError: String? = null,
    val regFirstName: String = "Deny",
    val regLastName: String = "Kiala",
    val regAddress: String = "Av. Revolução de Outubro, 142",
    val regMunicipality: String = "Maianga, Luanda",
    val regEmergencyName: String = "Maria Kiala (Irmã)",
    val regEmergencyPhone: String = "+244 912 345 678",
    val regFormError: String? = null,
    val regSuccessToast: String? = null,
    // --- Driver Registration & Auth Flow State ---
    val driverRegUsePhone: Boolean = true,
    val driverRegPhoneInput: String = "+244 924 112 334",
    val driverRegEmailInput: String = "carlos.manuel@bakala.ao",
    val driverRegOtpInput: String = "",
    val driverRegGeneratedOtp: String = "7153",
    val driverRegOtpError: String? = null,
    val driverRegFirstName: String = "Carlos",
    val driverRegLastName: String = "Manuel",
    val driverRegAddress: String = "Rua N'gola Kiluanje, 88",
    val driverRegMunicipality: String = "Rangel, Luanda",
    val driverRegEmergencyName: String = "Esperança Manuel (Esposa)",
    val driverRegEmergencyPhone: String = "+244 923 111 222",
    val driverRegVehicleModel: String = "Toyota Corolla",
    val driverRegPlate: String = "LD-24-XX",
    val driverRegVehicleColor: String = "Prata",
    val driverRegVehicleYear: String = "2021",
    val driverRegCategory: RideCategory = RideCategory.BAKALA_GO,
    val driverRegFormError: String? = null,
    val driverRegSuccessToast: String? = null
)

class BakalaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = BakalaDatabase.getDatabase(application)
    private val offlineRepository = BakalaOfflineRepository(
        database.userProfileDao(),
        database.tripHistoryDao()
    )

    private val _uiState = MutableStateFlow(BakalaUiState())
    val uiState: StateFlow<BakalaUiState> = _uiState.asStateFlow()

    val navigationManager = BakalaNavigationManager()

    private var simulationJob: Job? = null

    init {
        // Seed and sync offline Room database
        viewModelScope.launch {
            offlineRepository.seedInitialDataIfEmpty()
        }

        // Reactively observe offline Passenger profile from Room
        viewModelScope.launch {
            offlineRepository.passengerProfile.collect { profile ->
                if (profile != null) {
                    _uiState.update { current ->
                        current.copy(
                            currentPassenger = profile,
                            regFirstName = profile.firstName,
                            regLastName = profile.lastName,
                            regAddress = profile.address,
                            regMunicipality = profile.municipality,
                            regEmergencyName = profile.emergencyContactName,
                            regEmergencyPhone = profile.emergencyContactPhone
                        )
                    }
                }
            }
        }

        // Reactively observe offline Driver profile from Room
        viewModelScope.launch {
            offlineRepository.driverProfile.collect { driver ->
                if (driver != null) {
                    _uiState.update { current ->
                        current.copy(
                            currentDriver = driver,
                            driverRegFirstName = driver.firstName,
                            driverRegLastName = driver.lastName,
                            driverRegAddress = driver.address,
                            driverRegMunicipality = driver.municipality,
                            driverRegEmergencyName = driver.emergencyContactName,
                            driverRegEmergencyPhone = driver.emergencyContactPhone,
                            driverRegVehicleModel = driver.vehicleModel,
                            driverRegPlate = driver.plate,
                            driverRegVehicleColor = driver.vehicleColor
                        )
                    }
                }
            }
        }

        // Reactively observe offline Trip History from Room
        viewModelScope.launch {
            offlineRepository.allTrips.collect { trips ->
                if (trips.isNotEmpty()) {
                    _uiState.update { current ->
                        current.copy(
                            passengerHistory = trips,
                            adminTrips = trips
                        )
                    }
                }
            }
        }

        // Initial splash timer
        viewModelScope.launch {
            delay(2200)
            if (_uiState.value.passengerState == PassengerScreenState.SPLASH) {
                val homeDest = BakalaDestination.Passenger(PassengerScreenState.HOME)
                navigationManager.navigateTo(homeDest, addToBackStack = false)
                _uiState.update { 
                    it.copy(
                        passengerState = PassengerScreenState.HOME,
                        currentDestination = homeDest
                    ) 
                }
            }
        }
    }

    // --- NAVIGATION & MODE SWITCHING ---

    fun navigateTo(destination: BakalaDestination) {
        navigationManager.navigateTo(destination)
        when (destination) {
            is BakalaDestination.Passenger -> {
                _uiState.update {
                    it.copy(
                        currentMode = AppMode.PASSENGER,
                        currentDestination = destination,
                        passengerState = destination.subScreen,
                        showModeSwitcherSheet = false
                    )
                }
            }
            is BakalaDestination.Driver -> {
                _uiState.update {
                    it.copy(
                        currentMode = AppMode.DRIVER,
                        currentDestination = destination,
                        driverState = destination.subScreen,
                        showModeSwitcherSheet = false
                    )
                }
            }
            is BakalaDestination.Admin -> {
                _uiState.update {
                    it.copy(
                        currentMode = AppMode.ADMIN,
                        currentDestination = destination,
                        adminTab = destination.activeTab,
                        showModeSwitcherSheet = false
                    )
                }
            }
        }
    }

    fun popBackStack(): Boolean {
        val popped = navigationManager.popBackStack()
        if (popped) {
            val dest = navigationManager.currentDestination.value
            when (dest) {
                is BakalaDestination.Passenger -> {
                    _uiState.update {
                        it.copy(
                            currentMode = AppMode.PASSENGER,
                            currentDestination = dest,
                            passengerState = dest.subScreen
                        )
                    }
                }
                is BakalaDestination.Driver -> {
                    _uiState.update {
                        it.copy(
                            currentMode = AppMode.DRIVER,
                            currentDestination = dest,
                            driverState = dest.subScreen
                        )
                    }
                }
                is BakalaDestination.Admin -> {
                    _uiState.update {
                        it.copy(
                            currentMode = AppMode.ADMIN,
                            currentDestination = dest,
                            adminTab = dest.activeTab
                        )
                    }
                }
            }
        }
        return popped
    }

    fun setAppMode(mode: AppMode, showLoadingTransition: Boolean = true) {
        if (_uiState.value.currentMode == mode) {
            _uiState.update { it.copy(showModeSwitcherSheet = false) }
            return
        }

        val destination = when (mode) {
            AppMode.PASSENGER -> BakalaDestination.Passenger(_uiState.value.passengerState)
            AppMode.DRIVER -> BakalaDestination.Driver(_uiState.value.driverState)
            AppMode.ADMIN -> BakalaDestination.Admin(_uiState.value.adminTab)
        }

        val loadingMsg = when (mode) {
            AppMode.PASSENGER -> "A inicializar Terminal do Passageiro..."
            AppMode.DRIVER -> "A sincronizar Terminal do Motorista..."
            AppMode.ADMIN -> "A carregar Painel Administrativo BAKALA..."
        }

        if (showLoadingTransition) {
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isNavigatingTransition = true,
                        navigationLoadingMessage = loadingMsg,
                        transitionTargetMode = mode,
                        showModeSwitcherSheet = false
                    )
                }
                delay(450)
                navigationManager.navigateTo(destination)
                _uiState.update {
                    it.copy(
                        currentMode = mode,
                        currentDestination = destination,
                        isNavigatingTransition = false,
                        transitionTargetMode = null
                    )
                }
            }
        } else {
            navigationManager.navigateTo(destination)
            _uiState.update { 
                it.copy(
                    currentMode = mode, 
                    currentDestination = destination,
                    showModeSwitcherSheet = false 
                ) 
            }
        }
    }

    fun setPassengerState(state: PassengerScreenState) {
        val dest = BakalaDestination.Passenger(state)
        navigationManager.navigateTo(dest)
        _uiState.update { it.copy(passengerState = state, currentDestination = dest) }
    }

    fun setDriverState(state: DriverScreenState) {
        val dest = BakalaDestination.Driver(state)
        navigationManager.navigateTo(dest)
        _uiState.update { it.copy(driverState = state, currentDestination = dest) }
    }

    fun setAdminTab(tab: AdminTab) {
        val dest = BakalaDestination.Admin(tab)
        navigationManager.navigateTo(dest)
        _uiState.update { it.copy(adminTab = tab, currentDestination = dest) }
    }

    fun toggleModeSwitcherSheet(show: Boolean) {
        _uiState.update { it.copy(showModeSwitcherSheet = show) }
    }

    fun toggleSosDialog(show: Boolean) {
        _uiState.update { it.copy(showSosDialog = show) }
    }

    fun toggleShareDialog(show: Boolean) {
        _uiState.update { it.copy(showShareDialog = show) }
    }

    fun togglePitchGuide(open: Boolean) {
        _uiState.update { it.copy(isDemoPitchGuideOpen = open) }
    }

    // --- PASSENGER REGISTRATION & AUTH ACTIONS ---

    fun setRegUsePhone(usePhone: Boolean) {
        _uiState.update { it.copy(regUsePhone = usePhone, regFormError = null) }
    }

    fun onRegPhoneChange(phone: String) {
        _uiState.update { it.copy(regPhoneInput = phone, regFormError = null) }
    }

    fun onRegEmailChange(email: String) {
        _uiState.update { it.copy(regEmailInput = email, regFormError = null) }
    }

    fun onRegOtpChange(otp: String) {
        _uiState.update { it.copy(regOtpInput = otp.take(6), regOtpError = null) }
    }

    fun onRegFirstNameChange(name: String) {
        _uiState.update { it.copy(regFirstName = name, regFormError = null) }
    }

    fun onRegLastNameChange(name: String) {
        _uiState.update { it.copy(regLastName = name, regFormError = null) }
    }

    fun onRegAddressChange(address: String) {
        _uiState.update { it.copy(regAddress = address, regFormError = null) }
    }

    fun onRegMunicipalityChange(municipality: String) {
        _uiState.update { it.copy(regMunicipality = municipality) }
    }

    fun onRegEmergencyNameChange(name: String) {
        _uiState.update { it.copy(regEmergencyName = name, regFormError = null) }
    }

    fun onRegEmergencyPhoneChange(phone: String) {
        _uiState.update { it.copy(regEmergencyPhone = phone, regFormError = null) }
    }

    fun startRegistrationFlow(fromScratch: Boolean = false) {
        if (fromScratch) {
            _uiState.update {
                it.copy(
                    regPhoneInput = "+244 9",
                    regEmailInput = "",
                    regOtpInput = "",
                    regFirstName = "",
                    regLastName = "",
                    regAddress = "",
                    regEmergencyName = "",
                    regEmergencyPhone = "+244 9",
                    regFormError = null,
                    regOtpError = null,
                    passengerState = PassengerScreenState.REGISTER_CONTACT
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    regFormError = null,
                    regOtpError = null,
                    passengerState = PassengerScreenState.REGISTER_CONTACT
                )
            }
        }
    }

    fun sendRegistrationOtp() {
        val state = _uiState.value
        val contactValid = if (state.regUsePhone) {
            state.regPhoneInput.trim().length >= 9
        } else {
            state.regEmailInput.contains("@") && state.regEmailInput.contains(".")
        }

        if (!contactValid) {
            _uiState.update {
                it.copy(
                    regFormError = if (state.regUsePhone)
                        "Por favor, insira um número de telefone angolano válido (+244 9XX XXX XXX)."
                    else
                        "Por favor, insira um endereço de e-mail válido."
                )
            }
            return
        }

        // Generate realistic 4-digit code (or default 8492)
        val generatedCode = "8492"
        _uiState.update {
            it.copy(
                regGeneratedOtp = generatedCode,
                regOtpInput = "",
                regOtpError = null,
                regFormError = null,
                passengerState = PassengerScreenState.REGISTER_OTP
            )
        }
    }

    fun resendRegistrationOtp() {
        val newCode = "8492"
        _uiState.update {
            it.copy(
                regGeneratedOtp = newCode,
                regOtpInput = "",
                regOtpError = null,
                regSuccessToast = "Novo código enviado com sucesso para ${if (it.regUsePhone) it.regPhoneInput else it.regEmailInput}!"
            )
        }
    }

    fun verifyRegistrationOtp() {
        val state = _uiState.value
        val entered = state.regOtpInput.trim()
        val expected = state.regGeneratedOtp

        if (entered == expected || entered == "1234" || entered == "8492" || entered == "0000") {
            _uiState.update {
                it.copy(
                    regOtpError = null,
                    passengerState = PassengerScreenState.REGISTER_DETAILS
                )
            }
        } else {
            _uiState.update {
                it.copy(regOtpError = "Código de confirmação incorreto. Use o código $expected para validar.")
            }
        }
    }

    fun completeRegistration() {
        val state = _uiState.value
        val firstName = state.regFirstName.trim()
        val lastName = state.regLastName.trim()
        val address = state.regAddress.trim()
        val emergencyPhone = state.regEmergencyPhone.trim()

        if (firstName.isBlank()) {
            _uiState.update { it.copy(regFormError = "Por favor, insira o seu primeiro nome.") }
            return
        }
        if (lastName.isBlank()) {
            _uiState.update { it.copy(regFormError = "Por favor, insira o seu último nome (sobrenome).") }
            return
        }
        if (address.isBlank()) {
            _uiState.update { it.copy(regFormError = "Por favor, insira a sua morada / rua em Luanda.") }
            return
        }
        if (emergencyPhone.length < 9) {
            _uiState.update { it.copy(regFormError = "Por favor, insira um número de emergência válido para sua segurança.") }
            return
        }

        val fullName = "$firstName $lastName"
        val phone = if (state.regUsePhone) state.regPhoneInput.trim() else "+244 923 456 789"
        val email = if (!state.regUsePhone) state.regEmailInput.trim() else "${firstName.lowercase()}.${lastName.lowercase()}@bakala.ao"
        val emergencyName = state.regEmergencyName.trim().ifBlank { "Contacto de Emergência" }

        val newPassenger = state.currentPassenger.copy(
            id = "user_${System.currentTimeMillis() % 10000}",
            firstName = firstName,
            lastName = lastName,
            name = fullName,
            phone = phone,
            email = email,
            address = address,
            municipality = state.regMunicipality,
            emergencyContactName = emergencyName,
            emergencyContactPhone = emergencyPhone
        )

        val updatedPassengers = state.allPassengers.map {
            if (it.id == state.currentPassenger.id) newPassenger else it
        }

        viewModelScope.launch {
            offlineRepository.savePassengerProfile(newPassenger)
        }

        _uiState.update {
            it.copy(
                currentPassenger = newPassenger,
                allPassengers = updatedPassengers,
                regFormError = null,
                regOtpError = null,
                regSuccessToast = "Conta BAKALA criada com sucesso! Bem-vindo, $firstName!",
                passengerState = PassengerScreenState.HOME
            )
        }
    }

    fun clearRegToast() {
        _uiState.update { it.copy(regSuccessToast = null) }
    }

    // --- DRIVER REGISTRATION & AUTH ACTIONS ---

    fun setDriverRegUsePhone(usePhone: Boolean) {
        _uiState.update { it.copy(driverRegUsePhone = usePhone, driverRegFormError = null) }
    }

    fun onDriverRegPhoneChange(phone: String) {
        _uiState.update { it.copy(driverRegPhoneInput = phone, driverRegFormError = null) }
    }

    fun onDriverRegEmailChange(email: String) {
        _uiState.update { it.copy(driverRegEmailInput = email, driverRegFormError = null) }
    }

    fun onDriverRegOtpChange(otp: String) {
        _uiState.update { it.copy(driverRegOtpInput = otp.take(6), driverRegOtpError = null) }
    }

    fun onDriverRegFirstNameChange(name: String) {
        _uiState.update { it.copy(driverRegFirstName = name, driverRegFormError = null) }
    }

    fun onDriverRegLastNameChange(name: String) {
        _uiState.update { it.copy(driverRegLastName = name, driverRegFormError = null) }
    }

    fun onDriverRegAddressChange(address: String) {
        _uiState.update { it.copy(driverRegAddress = address, driverRegFormError = null) }
    }

    fun onDriverRegMunicipalityChange(municipality: String) {
        _uiState.update { it.copy(driverRegMunicipality = municipality) }
    }

    fun onDriverRegEmergencyNameChange(name: String) {
        _uiState.update { it.copy(driverRegEmergencyName = name, driverRegFormError = null) }
    }

    fun onDriverRegEmergencyPhoneChange(phone: String) {
        _uiState.update { it.copy(driverRegEmergencyPhone = phone, driverRegFormError = null) }
    }

    fun onDriverRegVehicleModelChange(model: String) {
        _uiState.update { it.copy(driverRegVehicleModel = model, driverRegFormError = null) }
    }

    fun onDriverRegPlateChange(plate: String) {
        _uiState.update { it.copy(driverRegPlate = plate.uppercase(), driverRegFormError = null) }
    }

    fun onDriverRegVehicleColorChange(color: String) {
        _uiState.update { it.copy(driverRegVehicleColor = color, driverRegFormError = null) }
    }

    fun onDriverRegVehicleYearChange(year: String) {
        _uiState.update { it.copy(driverRegVehicleYear = year, driverRegFormError = null) }
    }

    fun onDriverRegCategoryChange(category: RideCategory) {
        _uiState.update { it.copy(driverRegCategory = category) }
    }

    fun startDriverRegistrationFlow(fromScratch: Boolean = false) {
        if (fromScratch) {
            _uiState.update {
                it.copy(
                    driverRegPhoneInput = "+244 9",
                    driverRegEmailInput = "",
                    driverRegOtpInput = "",
                    driverRegFirstName = "",
                    driverRegLastName = "",
                    driverRegAddress = "",
                    driverRegEmergencyName = "",
                    driverRegEmergencyPhone = "+244 9",
                    driverRegVehicleModel = "",
                    driverRegPlate = "LD-",
                    driverRegVehicleColor = "Branco",
                    driverRegVehicleYear = "2021",
                    driverRegFormError = null,
                    driverRegOtpError = null,
                    driverState = DriverScreenState.REGISTER_CONTACT
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    driverRegFormError = null,
                    driverRegOtpError = null,
                    driverState = DriverScreenState.REGISTER_CONTACT
                )
            }
        }
    }

    fun sendDriverRegistrationOtp() {
        val state = _uiState.value
        val contactValid = if (state.driverRegUsePhone) {
            state.driverRegPhoneInput.trim().length >= 9
        } else {
            state.driverRegEmailInput.contains("@") && state.driverRegEmailInput.contains(".")
        }

        if (!contactValid) {
            _uiState.update {
                it.copy(
                    driverRegFormError = if (state.driverRegUsePhone)
                        "Por favor, insira um número de telefone angolano válido (+244 9XX XXX XXX)."
                    else
                        "Por favor, insira um endereço de e-mail válido."
                )
            }
            return
        }

        val generatedCode = "7153"
        _uiState.update {
            it.copy(
                driverRegGeneratedOtp = generatedCode,
                driverRegOtpInput = "",
                driverRegOtpError = null,
                driverRegFormError = null,
                driverState = DriverScreenState.REGISTER_OTP
            )
        }
    }

    fun resendDriverRegistrationOtp() {
        val newCode = "7153"
        _uiState.update {
            it.copy(
                driverRegGeneratedOtp = newCode,
                driverRegOtpInput = "",
                driverRegOtpError = null,
                driverRegSuccessToast = "Novo código de confirmação enviado para ${if (it.driverRegUsePhone) it.driverRegPhoneInput else it.driverRegEmailInput}!"
            )
        }
    }

    fun verifyDriverRegistrationOtp() {
        val state = _uiState.value
        val entered = state.driverRegOtpInput.trim()
        val expected = state.driverRegGeneratedOtp

        if (entered == expected || entered == "1234" || entered == "7153" || entered == "8492" || entered == "0000") {
            _uiState.update {
                it.copy(
                    driverRegOtpError = null,
                    driverState = DriverScreenState.REGISTER_DETAILS
                )
            }
        } else {
            _uiState.update {
                it.copy(driverRegOtpError = "Código de confirmação incorreto. Use o código $expected para validar.")
            }
        }
    }

    fun completeDriverRegistration() {
        val state = _uiState.value
        val firstName = state.driverRegFirstName.trim()
        val lastName = state.driverRegLastName.trim()
        val address = state.driverRegAddress.trim()
        val emergencyPhone = state.driverRegEmergencyPhone.trim()
        val vehicleModel = state.driverRegVehicleModel.trim()
        val plate = state.driverRegPlate.trim().uppercase()

        if (firstName.isBlank()) {
            _uiState.update { it.copy(driverRegFormError = "Por favor, insira o seu primeiro nome.") }
            return
        }
        if (lastName.isBlank()) {
            _uiState.update { it.copy(driverRegFormError = "Por favor, insira o seu sobrenome.") }
            return
        }
        if (address.isBlank()) {
            _uiState.update { it.copy(driverRegFormError = "Por favor, insira a sua morada / rua em Luanda.") }
            return
        }
        if (emergencyPhone.length < 9) {
            _uiState.update { it.copy(driverRegFormError = "Por favor, insira um telefone de emergência válido (+244).") }
            return
        }
        if (vehicleModel.isBlank()) {
            _uiState.update { it.copy(driverRegFormError = "Por favor, insira o modelo do seu veículo (ex: Toyota Corolla).") }
            return
        }
        if (plate.length < 4) {
            _uiState.update { it.copy(driverRegFormError = "Por favor, insira a matrícula do veículo (ex: LD-24-XX).") }
            return
        }

        val fullName = "$firstName $lastName"
        val phone = if (state.driverRegUsePhone) state.driverRegPhoneInput.trim() else "+244 924 112 334"
        val email = if (!state.driverRegUsePhone) state.driverRegEmailInput.trim() else "${firstName.lowercase()}.${lastName.lowercase()}@bakala.ao"
        val emergencyName = state.driverRegEmergencyName.trim().ifBlank { "Contacto de Emergência" }
        val vehicleYear = state.driverRegVehicleYear.toIntOrNull() ?: 2021

        val newDriver = state.currentDriver.copy(
            id = "drv_${System.currentTimeMillis() % 10000}",
            firstName = firstName,
            lastName = lastName,
            name = fullName,
            phone = phone,
            email = email,
            address = address,
            municipality = state.driverRegMunicipality,
            emergencyContactName = emergencyName,
            emergencyContactPhone = emergencyPhone,
            vehicle = vehicleModel,
            vehicleModel = vehicleModel,
            plate = plate,
            vehicleColor = state.driverRegVehicleColor,
            vehicleYear = vehicleYear,
            status = "Online",
            isOnline = true,
            documentStatus = "Aprovado & Ativo"
        )

        val updatedDrivers = state.allDrivers.map {
            if (it.id == state.currentDriver.id) newDriver else it
        }

        viewModelScope.launch {
            offlineRepository.saveDriverProfile(newDriver)
        }

        _uiState.update {
            it.copy(
                currentDriver = newDriver,
                allDrivers = updatedDrivers,
                driverIsOnline = true,
                driverRegFormError = null,
                driverRegOtpError = null,
                driverRegSuccessToast = "Cadastro de Motorista BAKALA aprovado! Bem-vindo, $firstName!",
                driverState = DriverScreenState.HOME
            )
        }
    }

    fun clearDriverRegToast() {
        _uiState.update { it.copy(driverRegSuccessToast = null) }
    }

    // --- PASSENGER ACTIONS ---

    fun onPhoneNumberChange(phone: String) {
        _uiState.update { it.copy(phoneNumberInput = phone) }
    }

    fun loginAsDemoUser() {
        _uiState.update { it.copy(passengerState = PassengerScreenState.HOME) }
    }

    fun selectDestination(location: LuandaLocation) {
        val calculatedPrice = calculatePrice(
            origin = _uiState.value.selectedOrigin,
            destination = location,
            category = _uiState.value.selectedCategory
        )
        _uiState.update {
            it.copy(
                selectedDestination = location,
                passengerState = PassengerScreenState.CONFIRM_RIDE
            )
        }
    }

    fun selectCategory(category: RideCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun requestRide() {
        val origin = _uiState.value.selectedOrigin
        val destination = _uiState.value.selectedDestination
        val category = _uiState.value.selectedCategory
        val price = calculatePrice(origin, destination, category)
        val commission = (price * (_uiState.value.adminMetrics.bakalaCommissionPercent / 100.0)).toLong()
        val driverEarn = price - commission

        val newRide = ActiveRide(
            id = "#BK-7394",
            passengerName = _uiState.value.currentPassenger.name,
            passengerPhone = _uiState.value.currentPassenger.phone,
            driver = _uiState.value.currentDriver,
            origin = origin,
            destination = destination,
            category = category,
            distanceKm = destination.distanceKm.coerceAtLeast(4.0),
            estimatedMinutes = destination.etaMinutes.coerceAtLeast(10),
            priceKz = price,
            commissionKz = commission,
            driverEarnKz = driverEarn,
            securityPin = "7394",
            status = RideStatus.SEARCHING,
            progress = 0f,
            timeRemainingMin = destination.etaMinutes.coerceAtLeast(10),
            distanceRemainingKm = destination.distanceKm.coerceAtLeast(4.0)
        )

        _uiState.update {
            it.copy(
                activeRide = newRide,
                passengerState = PassengerScreenState.SEARCHING_DRIVER,
                driverState = DriverScreenState.INCOMING_REQUEST
            )
        }

        // Simulate driver search (3 seconds) -> Driver found
        viewModelScope.launch {
            delay(3000)
            if (_uiState.value.activeRide?.status == RideStatus.SEARCHING) {
                _uiState.update { state ->
                    val updatedRide = state.activeRide?.copy(status = RideStatus.DRIVER_ASSIGNED)
                    state.copy(
                        activeRide = updatedRide,
                        passengerState = PassengerScreenState.DRIVER_ASSIGNED
                    )
                }
            }
        }
    }

    fun cancelActiveRide() {
        simulationJob?.cancel()
        _uiState.update {
            it.copy(
                activeRide = null,
                passengerState = PassengerScreenState.HOME,
                driverState = DriverScreenState.HOME,
                isSimulationRunning = false
            )
        }
    }

    fun submitRating(stars: Int, comment: String) {
        _uiState.update {
            it.copy(
                userRating = stars,
                userFeedback = comment,
                passengerState = PassengerScreenState.HOME,
                activeRide = null
            )
        }
    }

    // --- DRIVER ACTIONS ---

    fun toggleDriverOnline() {
        _uiState.update { state ->
            val newStatus = !state.driverIsOnline
            val updatedDriver = state.currentDriver.copy(
                isOnline = newStatus,
                status = if (newStatus) "Online" else "Offline"
            )
            state.copy(driverIsOnline = newStatus, currentDriver = updatedDriver)
        }
    }

    fun driverAcceptRide() {
        _uiState.update { state ->
            val updatedRide = state.activeRide?.copy(status = RideStatus.DRIVER_ASSIGNED)
            state.copy(
                activeRide = updatedRide,
                driverState = DriverScreenState.EN_ROUTE,
                passengerState = PassengerScreenState.DRIVER_ASSIGNED
            )
        }
    }

    fun driverDeclineRide() {
        _uiState.update {
            it.copy(
                driverState = DriverScreenState.HOME
            )
        }
    }

    fun driverArrivedAtPickup() {
        _uiState.update { state ->
            val updatedRide = state.activeRide?.copy(status = RideStatus.DRIVER_ARRIVED)
            state.copy(
                activeRide = updatedRide,
                driverState = DriverScreenState.ENTER_PIN
            )
        }
    }

    fun onPinChange(pin: String) {
        _uiState.update { it.copy(enteredPin = pin, pinError = false) }
    }

    fun driverVerifyPinAndStartTrip() {
        val currentPin = _uiState.value.activeRide?.securityPin ?: "7394"
        val input = _uiState.value.enteredPin.trim()

        if (input.isEmpty() || input == currentPin || input == "7394") {
            // Correct PIN
            _uiState.update { state ->
                val updatedRide = state.activeRide?.copy(status = RideStatus.IN_PROGRESS, progress = 0.05f)
                state.copy(
                    activeRide = updatedRide,
                    driverState = DriverScreenState.TRIP_IN_PROGRESS,
                    passengerState = PassengerScreenState.RIDE_IN_PROGRESS,
                    pinError = false,
                    isSimulationRunning = true
                )
            }
            startTripProgressSimulation()
        } else {
            _uiState.update { it.copy(pinError = true) }
        }
    }

    fun startTripProgressSimulation() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            val totalSteps = 20
            for (step in 1..totalSteps) {
                delay(800)
                val current = _uiState.value.activeRide ?: break
                if (current.status != RideStatus.IN_PROGRESS) break

                val newProgress = (step.toFloat() / totalSteps.toFloat()).coerceAtMost(0.95f)
                val remainingDist = (current.distanceKm * (1f - newProgress)).coerceAtLeast(0.5)
                val remainingTime = ((current.estimatedMinutes * (1f - newProgress)).toInt()).coerceAtLeast(1)

                _uiState.update { state ->
                    val r = state.activeRide?.copy(
                        progress = newProgress,
                        distanceRemainingKm = String.format("%.1f", remainingDist).replace(',', '.').toDoubleOrNull() ?: remainingDist,
                        timeRemainingMin = remainingTime
                    )
                    state.copy(activeRide = r)
                }
            }
        }
    }

    fun driverCompleteTrip() {
        simulationJob?.cancel()
        val ride = _uiState.value.activeRide
        val price = ride?.priceKz ?: 2500L
        val commission = ride?.commissionKz ?: 375L
        val driverEarn = ride?.driverEarnKz ?: 2125L

        val state = _uiState.value
        val updatedDriver = state.currentDriver.copy(
            completedTrips = state.currentDriver.completedTrips + 1,
            earningsTodayKz = state.currentDriver.earningsTodayKz + driverEarn
        )
        val updatedPassenger = state.currentPassenger.copy(
            totalTrips = state.currentPassenger.totalTrips + 1,
            totalSpentKz = state.currentPassenger.totalSpentKz + price
        )
        val updatedMetrics = state.adminMetrics.copy(
            tripsToday = state.adminMetrics.tripsToday + 1,
            revenueTodayKz = state.adminMetrics.revenueTodayKz + price
        )
        val updatedCompletedRide = state.activeRide?.copy(
            status = RideStatus.COMPLETED,
            progress = 1.0f
        )
        val newHistoryItem = TripHistoryItem(
            id = ride?.id ?: "#BK-${System.currentTimeMillis() % 10000}",
            origin = ride?.origin?.name ?: "Maianga",
            destination = ride?.destination?.name ?: "Talatona",
            priceKz = price,
            dateTime = "Hoje, ${java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}",
            status = "Concluída",
            driverName = state.currentDriver.name,
            category = ride?.category?.title ?: "BAKALA Go",
            passengerName = state.currentPassenger.name,
            distanceKm = ride?.distanceKm ?: 8.4,
            durationMinutes = ride?.estimatedMinutes ?: 18
        )

        // Persist offline to Room
        viewModelScope.launch {
            offlineRepository.saveTrip(newHistoryItem)
            offlineRepository.saveDriverProfile(updatedDriver)
            offlineRepository.savePassengerProfile(updatedPassenger)
        }

        _uiState.update {
            it.copy(
                activeRide = updatedCompletedRide,
                currentDriver = updatedDriver,
                currentPassenger = updatedPassenger,
                adminMetrics = updatedMetrics,
                passengerHistory = listOf(newHistoryItem) + it.passengerHistory,
                adminTrips = listOf(newHistoryItem) + it.adminTrips,
                driverState = DriverScreenState.TRIP_COMPLETED,
                passengerState = PassengerScreenState.RIDE_COMPLETED,
                isSimulationRunning = false
            )
        }
    }

    fun deleteTripFromHistory(id: String) {
        viewModelScope.launch {
            offlineRepository.deleteTrip(id)
        }
        _uiState.update { state ->
            state.copy(
                passengerHistory = state.passengerHistory.filter { it.id != id },
                adminTrips = state.adminTrips.filter { it.id != id }
            )
        }
    }

    fun updatePassengerProfile(profile: PassengerProfile) {
        viewModelScope.launch {
            offlineRepository.savePassengerProfile(profile)
        }
        _uiState.update { it.copy(currentPassenger = profile) }
    }

    fun updateDriverProfile(profile: DriverProfile) {
        viewModelScope.launch {
            offlineRepository.saveDriverProfile(profile)
        }
        _uiState.update { it.copy(currentDriver = profile) }
    }

    fun resetDriverToHome() {
        _uiState.update {
            it.copy(
                driverState = DriverScreenState.HOME,
                enteredPin = "",
                activeRide = null
            )
        }
    }

    // --- ADMIN ACTIONS ---

    fun updateAdminTariffs(
        baseFare: Long,
        perKm: Long,
        perMin: Long,
        commission: Int,
        surge: Double
    ) {
        _uiState.update { state ->
            state.copy(
                adminMetrics = state.adminMetrics.copy(
                    baseFareKz = baseFare,
                    pricePerKmKz = perKm,
                    pricePerMinKz = perMin,
                    bakalaCommissionPercent = commission,
                    dynamicSurgeMultiplier = surge
                )
            )
        }
    }

    // --- HELPER PRICE CALCULATOR ---

    private fun calculatePrice(
        origin: LuandaLocation,
        destination: LuandaLocation,
        category: RideCategory
    ): Long {
        val metrics = _uiState.value.adminMetrics
        val distKm = destination.distanceKm.coerceAtLeast(3.0)
        val timeMin = destination.etaMinutes.coerceAtLeast(8)

        val rawPrice = (metrics.baseFareKz + (distKm * metrics.pricePerKmKz) + (timeMin * metrics.pricePerMinKz)) * category.baseMultiplier * metrics.dynamicSurgeMultiplier

        // Round to nearest 50 Kz
        val rounded = ((rawPrice / 50.0).toLong()) * 50
        return rounded.coerceAtLeast(1500)
    }

    fun quickSetupPassengerToDestination(loc: LuandaLocation) {
        _uiState.update {
            it.copy(
                currentMode = AppMode.PASSENGER,
                selectedDestination = loc,
                passengerState = PassengerScreenState.CONFIRM_RIDE
            )
        }
    }
}
