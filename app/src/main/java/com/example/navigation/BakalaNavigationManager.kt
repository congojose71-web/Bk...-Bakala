package com.example.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.model.AdminTab
import com.example.model.AppMode
import com.example.model.DriverScreenState
import com.example.model.PassengerScreenState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Sealed class hierarchy representing all navigation destinations in the BAKALA ecosystem.
 * Enables type-safe and declarative switching between the Passenger interface,
 * Driver interface, and Administrative dashboard in Jetpack Compose.
 */
sealed class BakalaDestination {
    abstract val mode: AppMode
    abstract val routeTitle: String

    /**
     * Passenger module destination containing the specific active sub-screen.
     */
    data class Passenger(
        val subScreen: PassengerScreenState = PassengerScreenState.HOME
    ) : BakalaDestination() {
        override val mode: AppMode = AppMode.PASSENGER
        override val routeTitle: String = "Passageiro (${subScreen.name})"
    }

    /**
     * Driver module destination containing the specific active driver screen.
     */
    data class Driver(
        val subScreen: DriverScreenState = DriverScreenState.HOME
    ) : BakalaDestination() {
        override val mode: AppMode = AppMode.DRIVER
        override val routeTitle: String = "Motorista (${subScreen.name})"
    }

    /**
     * Admin dashboard module destination containing the active analytics/management tab.
     */
    data class Admin(
        val activeTab: AdminTab = AdminTab.DASHBOARD
    ) : BakalaDestination() {
        override val mode: AppMode = AppMode.ADMIN
        override val routeTitle: String = "Administrador (${activeTab.title})"
    }
}

/**
 * Navigation Manager for handling transitions between application modes (Passenger, Driver, Admin)
 * and sub-screens with internal backstack support.
 */
class BakalaNavigationManager(
    initialDestination: BakalaDestination = BakalaDestination.Passenger(PassengerScreenState.SPLASH)
) {
    private val _currentDestination = MutableStateFlow(initialDestination)
    val currentDestination: StateFlow<BakalaDestination> = _currentDestination.asStateFlow()

    private val backStack = mutableListOf<BakalaDestination>()

    /**
     * Navigates to a specific sealed destination (Passenger, Driver, or Admin).
     */
    fun navigateTo(destination: BakalaDestination, addToBackStack: Boolean = true) {
        if (addToBackStack && _currentDestination.value != destination) {
            backStack.add(_currentDestination.value)
        }
        _currentDestination.value = destination
    }

    /**
     * Switches high-level application mode directly.
     */
    fun navigateToMode(mode: AppMode) {
        val nextDestination = when (mode) {
            AppMode.PASSENGER -> BakalaDestination.Passenger(PassengerScreenState.HOME)
            AppMode.DRIVER -> BakalaDestination.Driver(DriverScreenState.HOME)
            AppMode.ADMIN -> BakalaDestination.Admin(AdminTab.DASHBOARD)
        }
        navigateTo(nextDestination)
    }

    /**
     * Navigates to a passenger sub-screen (e.g. Home, Search, Confirm, RideInProgress, Profile, History).
     */
    fun navigateToPassenger(screen: PassengerScreenState) {
        navigateTo(BakalaDestination.Passenger(screen))
    }

    /**
     * Navigates to a driver sub-screen (e.g. Home, IncomingRequest, EnRoute, TripCompleted, Earnings).
     */
    fun navigateToDriver(screen: DriverScreenState) {
        navigateTo(BakalaDestination.Driver(screen))
    }

    /**
     * Navigates to an admin dashboard tab (e.g. Dashboard, Trips, Drivers, Tariffs, LiveMap).
     */
    fun navigateToAdmin(tab: AdminTab) {
        navigateTo(BakalaDestination.Admin(tab))
    }

    /**
     * Returns to the previous destination in the backstack.
     * @return true if popped successfully, false if backstack was empty.
     */
    fun popBackStack(): Boolean {
        if (backStack.isNotEmpty()) {
            val previous = backStack.removeAt(backStack.size - 1)
            _currentDestination.value = previous
            return true
        }
        return false
    }

    /**
     * Checks if there is a previous destination to navigate back to.
     */
    fun canGoBack(): Boolean = backStack.isNotEmpty()

    /**
     * Clears all backstack history.
     */
    fun clearHistory() {
        backStack.clear()
    }
}

/**
 * Remember helper to create or retain a BakalaNavigationManager across recompositions.
 */
@Composable
fun rememberBakalaNavigationManager(
    initialDestination: BakalaDestination = BakalaDestination.Passenger(PassengerScreenState.SPLASH)
): BakalaNavigationManager {
    return remember { BakalaNavigationManager(initialDestination) }
}
