package com.example.a209604_azamuddin_drrimaniza_project2

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a209604_azamuddin_drrimaniza_lab05.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────
// UI DATA CLASSES  (used by Compose UI layer)
// ─────────────────────────────────────────────


// ─────────────────────────────────────────────
// VIEW MODEL
// ─────────────────────────────────────────────
class AppViewModel(private val repository: AppRepository) : ViewModel() {

    // ── Theme & Settings (in-memory only — no need to persist) ──
    var isDarkMode by mutableStateOf(false)
    var notificationsEnabled by mutableStateOf(true)
    var locationEnabled by mutableStateOf(false)

    // ── Current booking form (in-memory, temp while filling) ──
    var currentBooking by mutableStateOf(BookingData())
        private set

    var lastConfirmedBooking by mutableStateOf(BookingData())
        private set

    // ── Booking History — persisted via Room ──────────────────
    val bookingHistory: StateFlow<List<BookingData>> =
        repository.allBookings
            .map { list -> list.map { it.toUiModel() } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    // ── Favourite Stations — persisted via Room ───────────────
    val favouriteStations: StateFlow<List<String>> =
        repository.allFavourites
            .map { list -> list.map { it.stationName } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    // ── User Profile — persisted via Room ────────────────────
    val userProfile: StateFlow<UserProfile> =
        repository.userProfile
            .map { it?.toUiModel() ?: UserProfile() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UserProfile()
            )

    // ── Profile ──────────────────────────────────────────────
    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.upsertProfile(profile.toEntity())
        }
    }

    // ── Favourites ───────────────────────────────────────────
    fun addFavourite(station: String) {
        viewModelScope.launch {
            repository.insertFavourite(station.trim())
        }
    }

    fun removeFavourite(station: String) {
        viewModelScope.launch {
            repository.deleteFavourite(station)
        }
    }

    // ── Booking ──────────────────────────────────────────────
    fun updateBooking(booking: BookingData) {
        viewModelScope.launch {
            repository.updateBooking(booking.toEntity())
        }
    }

    fun updateCurrentBooking(booking: BookingData) {
        currentBooking = booking
    }

    fun confirmBooking() {
        if (currentBooking.passengerName.isNotBlank()) {
            lastConfirmedBooking = currentBooking
            viewModelScope.launch {
                repository.insertBooking(currentBooking.toEntity())
            }
            currentBooking = BookingData()
        }
    }

    fun deleteBooking(booking: BookingData) {
        viewModelScope.launch {
            repository.deleteBooking(booking.toEntity())
        }
    }
}

// ─────────────────────────────────────────────
// MAPPING EXTENSIONS
// ─────────────────────────────────────────────
fun BookingEntity.toUiModel() = BookingData(
    id = id,
    passengerName = passengerName,
    from = from,
    to = to,
    date = date,
    time = time
)

fun BookingData.toEntity() = BookingEntity(
    id = id,
    passengerName = passengerName,
    from = from,
    to = to,
    date = date,
    time = time
)

fun UserProfileEntity.toUiModel() = UserProfile(
    name = name,
    email = email,
    phone = phone,
    homeStation = homeStation
)

fun UserProfile.toEntity() = UserProfileEntity(
    id = 1,
    name = name,
    email = email,
    phone = phone,
    homeStation = homeStation
)

// ─────────────────────────────────────────────
// VIEW MODEL FACTORY
// ─────────────────────────────────────────────
class AppViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
