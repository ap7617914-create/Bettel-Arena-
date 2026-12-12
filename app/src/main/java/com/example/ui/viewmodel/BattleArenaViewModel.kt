package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AddMoneyRequestEntity
import com.example.data.local.BannerEntity
import com.example.data.local.BattleArenaDatabase
import com.example.data.local.JoinedTournamentDetail
import com.example.data.local.SessionPreferences
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentPlayerEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawRequestEntity
import com.example.data.repository.BattleArenaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val phone: String = "",
    val otpSent: Boolean = false,
    val generatedOtp: String = "",
    val enteredOtp: String = "",
    val isNewUserSignup: Boolean = false,
    val name: String = "",
    val ffUid: String = "",
    val referralCode: String = "",
    val isAdminMode: Boolean = false,
    val adminPasscode: String = "",
    val isBusy: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class BattleArenaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BattleArenaRepository(
        db = BattleArenaDatabase.getInstance(application),
        prefs = SessionPreferences(application)
    )

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val loggedInUserId: StateFlow<Long?> = repository.loggedInUserId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentUser: StateFlow<UserEntity?> = loggedInUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(null) else repository.observeUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tournaments: StateFlow<List<TournamentEntity>> = repository.observeAllTournaments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeBanners: StateFlow<List<BannerEntity>> = repository.observeActiveBanners()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBanners: StateFlow<List<BannerEntity>> = repository.observeAllBanners()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val joinedTournamentIds: StateFlow<Set<Long>> = loggedInUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repository.observeJoinedTournamentIds(uid)
        }
        .flatMapLatest { ids -> flowOf(ids.toSet()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val joinedTournaments: StateFlow<List<JoinedTournamentDetail>> = loggedInUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repository.observeJoinedTournaments(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = loggedInUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repository.observeTransactions(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Settings
    val matchAlertsEnabled: StateFlow<Boolean> = repository.matchAlertsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val roomSoundEnabled: StateFlow<Boolean> = repository.roomSoundEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // Admin Data
    val totalUsersCount: StateFlow<Int> = repository.observeUserCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalEntryCollections: StateFlow<Int> = repository.observeTotalEntryCollections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val allUsers: StateFlow<List<UserEntity>> = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val addMoneyRequests: StateFlow<List<AddMoneyRequestEntity>> = repository.observeAllAddMoneyRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val withdrawRequests: StateFlow<List<WithdrawRequestEntity>> = repository.observeAllWithdrawRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observePlayersForTournament(tournamentId: Long): StateFlow<List<TournamentPlayerEntity>> =
        repository.observePlayersForTournament(tournamentId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Auth Actions ---
    fun onPhoneChanged(phone: String) {
        val digits = phone.filter { it.isDigit() }.take(10)
        _authState.value = _authState.value.copy(phone = digits)
    }

    fun onOtpChanged(otp: String) {
        val digits = otp.filter { it.isDigit() }.take(6)
        _authState.value = _authState.value.copy(enteredOtp = digits)
    }

    fun onSignupFieldsChanged(name: String, ffUid: String, referralCode: String) {
        _authState.value = _authState.value.copy(
            name = name,
            ffUid = ffUid.filter { it.isDigit() }.take(14),
            referralCode = referralCode.uppercase().take(12)
        )
    }

    fun toggleAdminLoginMode(enabled: Boolean) {
        _authState.value = _authState.value.copy(isAdminMode = enabled)
    }

    fun onAdminPasscodeChanged(passcode: String) {
        _authState.value = _authState.value.copy(adminPasscode = passcode.take(8))
    }

    fun sendOtp() {
        val phone = _authState.value.phone.trim()
        if (phone.length != 10) {
            _events.tryEmit("Enter a valid 10-digit mobile number.")
            return
        }
        viewModelScope.launch {
            val existing = repository.findUserByPhone(phone)
            val otp = (100000..999999).random().toString()
            _authState.value = _authState.value.copy(
                otpSent = true,
                generatedOtp = otp,
                enteredOtp = "",
                isNewUserSignup = existing == null
            )
            _events.emit("OTP sent to $phone: $otp")
        }
    }

    fun resetOtpStep() {
        _authState.value = _authState.value.copy(
            otpSent = false,
            generatedOtp = "",
            enteredOtp = "",
            isNewUserSignup = false
        )
    }

    fun verifyOtpAndProceed() {
        val state = _authState.value
        if (state.enteredOtp != state.generatedOtp) {
            _events.tryEmit("Incorrect OTP. Please enter ${state.generatedOtp}")
            return
        }
        viewModelScope.launch {
            _authState.value = state.copy(isBusy = true)
            val result = if (state.isNewUserSignup) {
                repository.registerUser(
                    phone = state.phone,
                    name = state.name,
                    ffUid = state.ffUid,
                    referredBy = state.referralCode
                )
            } else {
                repository.signInExistingUser(state.phone)
            }
            _authState.value = _authState.value.copy(isBusy = false)
            result.onSuccess {
                _authState.value = AuthUiState()
                _events.emit("Welcome to Battle Arena, ${it.name}!")
            }.onFailure {
                _events.emit(it.message ?: "Login failed")
            }
        }
    }

    fun loginAsAdmin() {
        val passcode = _authState.value.adminPasscode
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isBusy = true)
            val result = repository.signInAsAdmin(passcode)
            _authState.value = _authState.value.copy(isBusy = false)
            result.onSuccess {
                _authState.value = AuthUiState()
                _events.emit("Logged in to Pro Admin Mode")
            }.onFailure {
                _events.emit(it.message ?: "Admin login failed")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _authState.value = AuthUiState()
            _events.emit("Logged out safely.")
        }
    }

    // --- User Actions ---
    fun joinTournament(tournamentId: Long, onInsufficientBalance: () -> Unit) {
        val uid = loggedInUserId.value ?: return
        viewModelScope.launch {
            val result = repository.joinTournament(uid, tournamentId)
            result.onSuccess {
                _events.emit("Slot booked! Check My Matches for Room ID.")
            }.onFailure { err ->
                val msg = err.message ?: "Could not join match"
                _events.emit(msg)
                if (msg.contains("Insufficient", ignoreCase = true)) {
                    onInsufficientBalance()
                }
            }
        }
    }

    fun submitAddMoney(amount: Int, utrNumber: String, onSuccess: () -> Unit) {
        val uid = loggedInUserId.value ?: return
        viewModelScope.launch {
            repository.submitAddMoneyRequest(uid, amount, utrNumber)
                .onSuccess {
                    _events.emit("Add Money request submitted! Admin approval pending.")
                    onSuccess()
                }
                .onFailure {
                    _events.emit(it.message ?: "Request failed")
                }
        }
    }

    fun submitWithdraw(amount: Int, upiId: String, onSuccess: () -> Unit) {
        val uid = loggedInUserId.value ?: return
        viewModelScope.launch {
            repository.submitWithdrawRequest(uid, amount, upiId)
                .onSuccess {
                    _events.emit("Withdraw request submitted!")
                    onSuccess()
                }
                .onFailure {
                    _events.emit(it.message ?: "Withdraw failed")
                }
        }
    }

    fun setMatchAlerts(enabled: Boolean) {
        viewModelScope.launch { repository.setMatchAlerts(enabled) }
    }

    fun setRoomSound(enabled: Boolean) {
        viewModelScope.launch { repository.setRoomSound(enabled) }
    }

    // --- Admin Actions ---
    fun createTournament(
        matchName: String,
        mapName: String,
        matchTimeLabel: String,
        minutesFromNow: Int,
        entryFee: Int,
        perKill: Int,
        winnerPrize: Int,
        totalSlots: Int,
        status: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.createTournament(
                matchName = matchName,
                mapName = mapName,
                matchTimeLabel = matchTimeLabel,
                minutesFromNow = minutesFromNow,
                entryFee = entryFee,
                perKill = perKill,
                winnerPrize = winnerPrize,
                totalSlots = totalSlots,
                status = status
            ).onSuccess {
                _events.emit("Tournament '$matchName' created!")
                onSuccess()
            }.onFailure {
                _events.emit(it.message ?: "Failed to create tournament")
            }
        }
    }

    fun updateRoomDetails(tournamentId: Long, roomId: String, roomPassword: String, status: String) {
        viewModelScope.launch {
            repository.updateTournamentRoomAndStatus(tournamentId, roomId, roomPassword, status)
                .onSuccess { _events.emit("Room & status updated!") }
                .onFailure { _events.emit(it.message ?: "Update failed") }
        }
    }

    fun submitPlayerResult(tournamentId: Long, ffUid: String, kills: Int, isWinner: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.addResultForPlayer(tournamentId, ffUid, kills, isWinner)
                .onSuccess { prize ->
                    _events.emit("Result saved! Rs.$prize auto-credited to player wallet.")
                    onSuccess()
                }
                .onFailure {
                    _events.emit(it.message ?: "Failed to save result")
                }
        }
    }

    fun approveAddMoney(requestId: Long) {
        viewModelScope.launch {
            repository.approveAddMoneyRequest(requestId)
                .onSuccess { _events.emit("Add Money Approved & Credited!") }
                .onFailure { _events.emit(it.message ?: "Action failed") }
        }
    }

    fun rejectAddMoney(requestId: Long) {
        viewModelScope.launch {
            repository.rejectAddMoneyRequest(requestId)
                .onSuccess { _events.emit("Add Money Request Rejected.") }
                .onFailure { _events.emit(it.message ?: "Action failed") }
        }
    }

    fun approveWithdraw(requestId: Long) {
        viewModelScope.launch {
            repository.approveWithdrawRequest(requestId)
                .onSuccess { _events.emit("Withdraw Marked Approved!") }
                .onFailure { _events.emit(it.message ?: "Action failed") }
        }
    }

    fun rejectWithdraw(requestId: Long) {
        viewModelScope.launch {
            repository.rejectWithdrawRequest(requestId)
                .onSuccess { _events.emit("Withdraw Rejected & Refunded.") }
                .onFailure { _events.emit(it.message ?: "Action failed") }
        }
    }

    fun addBanner(title: String, subtitle: String, badgeText: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.saveBanner(title, subtitle, badgeText, isActive = true)
                .onSuccess {
                    _events.emit("Banner published to Home!")
                    onSuccess()
                }
                .onFailure { _events.emit(it.message ?: "Failed to add banner") }
        }
    }

    fun toggleBanner(banner: BannerEntity) {
        viewModelScope.launch { repository.toggleBannerActive(banner) }
    }

    fun deleteBanner(bannerId: Long) {
        viewModelScope.launch {
            repository.deleteBanner(bannerId)
            _events.emit("Banner deleted")
        }
    }
}
