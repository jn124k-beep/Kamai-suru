package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.NotificationEntity
import com.example.data.local.OfferEntity
import com.example.data.local.SurveyEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawalRequestEntity
import com.example.data.repository.RewardHubRepository
import com.example.model.AccountStatus
import com.example.model.TransactionType
import com.example.model.WithdrawalMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppTab(val label: String, val testTag: String) {
    DASHBOARD("Dashboard", "tab_dashboard"),
    SURVEYS("Surveys", "tab_surveys"),
    OFFERWALL("Offerwall", "tab_offerwall"),
    ADS("Rewarded Ads", "tab_ads"),
    REFERRAL("Referral", "tab_referral"),
    WALLET("Wallet", "tab_wallet"),
    LEADERBOARD("Leaderboard", "tab_leaderboard"),
    PROFILE("Profile", "tab_profile"),
    ADMIN("Admin Panel", "tab_admin")
}

enum class AuthMode {
    LOGIN,
    REGISTER,
    FORGOT_PASSWORD,
    OTP_VERIFY
}

class RewardHubViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RewardHubRepository(application)

    private val _currentUserId = MutableStateFlow<Long?>(null)
    val currentUserId: StateFlow<Long?> = _currentUserId.asStateFlow()

    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _authMode = MutableStateFlow(AuthMode.LOGIN)
    val authMode: StateFlow<AuthMode> = _authMode.asStateFlow()

    private val _authErrorMessage = MutableStateFlow<String?>(null)
    val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

    private val _authSuccessMessage = MutableStateFlow<String?>(null)
    val authSuccessMessage: StateFlow<String?> = _authSuccessMessage.asStateFlow()

    private val _otpTargetEmail = MutableStateFlow("")
    val otpTargetEmail: StateFlow<String> = _otpTargetEmail.asStateFlow()

    private val _generatedOtpCode = MutableStateFlow<String?>(null)
    val generatedOtpCode: StateFlow<String?> = _generatedOtpCode.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = _currentUserId.flatMapLatest { id ->
        if (id != null) repository.getUserFlow(id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userTransactions: StateFlow<List<TransactionEntity>> = _currentUserId.flatMapLatest { id ->
        if (id != null) repository.getTransactionsForUser(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = _currentUserId.flatMapLatest { id ->
        if (id != null) repository.getWithdrawalsForUser(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = _currentUserId.flatMapLatest { id ->
        if (id != null) repository.getNotificationsForUser(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val surveys: StateFlow<List<SurveyEntity>> = repository.getSurveysFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val offers: StateFlow<List<OfferEntity>> = repository.getOffersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<UserEntity>> = repository.getLeaderboard()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.getAllUsersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = repository.getAllWithdrawalsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<TransactionEntity>> = repository.getAllTransactionsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adsWatchedToday: StateFlow<Int> = userTransactions.flatMapLatest { txList ->
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis
        val count = txList.count { it.type == TransactionType.REWARDED_AD && it.timestampMillis >= startOfDay }
        flowOf(count)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            _isLoading.value = true
            repository.seedInitialDataIfEmpty()
            val demo = repository.getUserByEmail("demo@rewardhub.pro")
            if (demo != null) {
                _currentUserId.value = demo.id
            }
            _isLoading.value = false
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setAuthMode(mode: AuthMode) {
        _authMode.value = mode
        _authErrorMessage.value = null
        _authSuccessMessage.value = null
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    // AUTH ACTIONS
    fun login(email: String, password: String, rememberMe: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            _authErrorMessage.value = null
            val result = repository.loginUser(email, password)
            result.onSuccess { user ->
                _currentUserId.value = user.id
                _authSuccessMessage.value = "Welcome back, ${user.name}!"
                _snackbarMessage.value = "Successfully logged in!"
            }.onFailure { err ->
                _authErrorMessage.value = err.message
            }
            _isLoading.value = false
        }
    }

    fun register(name: String, email: String, phone: String, country: String, password: String, referralCode: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authErrorMessage.value = null
            val result = repository.registerUser(name, email, phone, country, password, referralCode)
            result.onSuccess { user ->
                _currentUserId.value = user.id
                _authSuccessMessage.value = "Account created! $5.00 Welcome bonus added."
                _snackbarMessage.value = "Welcome to RewardHub Pro!"
            }.onFailure { err ->
                _authErrorMessage.value = err.message
            }
            _isLoading.value = false
        }
    }

    fun requestOtp(email: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authErrorMessage.value = null
            val result = repository.generateAndSendOtp(email)
            result.onSuccess { otp ->
                _otpTargetEmail.value = email.lowercase().trim()
                _generatedOtpCode.value = otp
                _authMode.value = AuthMode.OTP_VERIFY
                _authSuccessMessage.value = "OTP generated! For demo test use OTP: $otp"
                _snackbarMessage.value = "6-digit OTP code sent to $email"
            }.onFailure { err ->
                _authErrorMessage.value = err.message
            }
            _isLoading.value = false
        }
    }

    fun verifyOtpAndReset(otpCode: String, newPass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authErrorMessage.value = null
            val result = repository.verifyOtpAndResetPassword(_otpTargetEmail.value, otpCode, newPass)
            result.onSuccess {
                _authMode.value = AuthMode.LOGIN
                _authSuccessMessage.value = "Password reset successfully! Please log in."
                _snackbarMessage.value = "Password updated! You can now log in."
            }.onFailure { err ->
                _authErrorMessage.value = err.message
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        _currentUserId.value = null
        _authMode.value = AuthMode.LOGIN
        _isAdminAuthenticated.value = false
        _snackbarMessage.value = "Logged out successfully."
    }

    // EARNINGS & TASKS
    fun completeSurvey(surveyId: String) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.completeSurveyVerified(userId, surveyId)
            res.onSuccess { reward ->
                _snackbarMessage.value = "Verified! +$${String.format("%.2f", reward)} added to wallet!"
            }.onFailure { err ->
                _snackbarMessage.value = "Error: ${err.message}"
            }
            _isLoading.value = false
        }
    }

    fun completeOffer(offerId: String) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.completeOfferVerified(userId, offerId)
            res.onSuccess { reward ->
                _snackbarMessage.value = "Verified! +$${String.format("%.2f", reward)} added to wallet!"
            }.onFailure { err ->
                _snackbarMessage.value = "Error: ${err.message}"
            }
            _isLoading.value = false
        }
    }

    fun completeRewardedAd(networkName: String, rewardAmount: Double) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            val res = repository.completeRewardedAdVerified(userId, networkName, rewardAmount)
            res.onSuccess { amount ->
                _snackbarMessage.value = "Video Ad Completed! +$${String.format("%.2f", amount)} credited."
            }.onFailure { err ->
                _snackbarMessage.value = "Ad Reward Error: ${err.message}"
            }
        }
    }

    fun claimDailyStreak() {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            val res = repository.claimDailyStreakBonus(userId)
            res.onSuccess { amount ->
                _snackbarMessage.value = "Daily Check-in Bonus +$${String.format("%.2f", amount)} claimed!"
            }.onFailure { err ->
                _snackbarMessage.value = err.message
            }
        }
    }

    // REFERRALS
    fun applyReferralCode(code: String) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            val res = repository.applyReferralCode(userId, code)
            res.onSuccess { amount ->
                _snackbarMessage.value = "Success! Applied referral code. +$${String.format("%.2f", amount)} USD added to wallet!"
            }.onFailure { err ->
                _snackbarMessage.value = "Referral Code Error: ${err.message}"
            }
        }
    }

    fun simulateInviteFriend(friendName: String) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            val res = repository.simulateInviteFriend(userId, friendName)
            res.onSuccess { amount ->
                _snackbarMessage.value = "Awesome! Friend joined. +$${String.format("%.2f", amount)} USD Referral Reward credited!"
            }.onFailure { err ->
                _snackbarMessage.value = err.message
            }
        }
    }

    fun claimReferralMilestone(milestoneLevel: Int, bonusUsd: Double) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            val res = repository.claimReferralMilestone(userId, milestoneLevel, bonusUsd)
            res.onSuccess { amount ->
                _snackbarMessage.value = "Unlocked Level $milestoneLevel Bonus! +$${String.format("%.2f", amount)} USD credited!"
            }.onFailure { err ->
                _snackbarMessage.value = err.message
            }
        }
    }

    // WITHDRAWALS & QUOTATIONS
    fun getCryptoQuote(usdAmount: Double, network: com.example.model.CryptoNetwork): com.example.model.CryptoQuote {
        return repository.getCryptoQuote(usdAmount, network)
    }

    fun submitWithdrawal(
        amount: Double,
        method: WithdrawalMethod,
        destination: String,
        cryptoAsset: String? = null,
        cryptoNetwork: String? = null,
        memoOrTag: String? = null,
        quote: com.example.model.CryptoQuote? = null
    ) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.requestWithdrawal(
                userId = userId,
                amount = amount,
                method = method,
                destination = destination,
                cryptoAsset = cryptoAsset,
                cryptoNetwork = cryptoNetwork,
                memoOrTag = memoOrTag,
                quote = quote
            )
            res.onSuccess { req ->
                _snackbarMessage.value = "Withdrawal request ${req.id} submitted! Status: UNDER_REVIEW with payout provider."
                _currentTab.value = AppTab.WALLET
            }.onFailure { err ->
                _snackbarMessage.value = "Withdrawal Failed: ${err.message}"
            }
            _isLoading.value = false
        }
    }

    // ADMIN ACTIONS
    fun authenticateAdmin(pin: String): Boolean {
        return if (pin == "8888" || pin == "admin123") {
            _isAdminAuthenticated.value = true
            _snackbarMessage.value = "Admin access granted."
            true
        } else {
            _snackbarMessage.value = "Invalid Admin PIN code."
            false
        }
    }

    fun approveWithdrawal(withdrawalId: String, remarks: String) {
        viewModelScope.launch {
            val res = repository.approveWithdrawal(withdrawalId, remarks)
            res.onSuccess {
                _snackbarMessage.value = "Withdrawal $withdrawalId APPROVED & COMPLETED!"
            }.onFailure { err ->
                _snackbarMessage.value = "Error: ${err.message}"
            }
        }
    }

    fun rejectWithdrawal(withdrawalId: String, reason: String) {
        viewModelScope.launch {
            val res = repository.rejectWithdrawal(withdrawalId, reason)
            res.onSuccess {
                _snackbarMessage.value = "Withdrawal $withdrawalId REJECTED & Refunded!"
            }.onFailure { err ->
                _snackbarMessage.value = "Error: ${err.message}"
            }
        }
    }

    fun toggleUserLock(userId: Long, currentStatus: AccountStatus) {
        val newStatus = if (currentStatus == AccountStatus.LOCKED) AccountStatus.ACTIVE else AccountStatus.LOCKED
        viewModelScope.launch {
            val res = repository.setUserAccountStatus(userId, newStatus)
            res.onSuccess {
                _snackbarMessage.value = "User status updated to ${newStatus.name}"
            }
        }
    }
}
