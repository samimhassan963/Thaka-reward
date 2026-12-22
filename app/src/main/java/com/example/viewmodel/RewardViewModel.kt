package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RewardRepository
import com.example.model.AppConfig
import com.example.model.OfferTask
import com.example.model.PaymentMethod
import com.example.model.RewardTransaction
import com.example.model.TaskClaimLog
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WithdrawalRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RewardViewModel(
    private val repository: RewardRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String?
) : ViewModel() {

    val todayKey: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val appConfig: StateFlow<AppConfig> = repository.observeAppConfig()
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing appConfig", error)
            emit(AppConfig())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AppConfig()
        )

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "প্রোফাইল লোড করা যায়নি"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val transactionsState: StateFlow<UiState<List<RewardTransaction>>> =
        repository.observeTransactions(currentUserId)
            .map<List<RewardTransaction>, UiState<List<RewardTransaction>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing transactions", rootError)
                emit(UiState.Error(rootError.message ?: "লেনদেন ইতিহাস লোড করা যায়নি"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val withdrawalsState: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeWithdrawals(currentUserId)
            .map<List<WithdrawalRequest>, UiState<List<WithdrawalRequest>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing withdrawals", rootError)
                emit(UiState.Error(rootError.message ?: "উইথড্রো তালিকা লোড করা যায়নি"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val taskLogsState: StateFlow<UiState<List<TaskClaimLog>>> =
        repository.observeTaskLogs(currentUserId)
            .map<List<TaskClaimLog>, UiState<List<TaskClaimLog>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing task logs", rootError)
                emit(UiState.Error(rootError.message ?: "টাস্ক তথ্য লোড করা যায়নি"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    // Active mandatory ad viewer session (null = closed)
    private val _activeAdTask = MutableStateFlow<OfferTask?>(null)
    val activeAdTask: StateFlow<OfferTask?> = _activeAdTask.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile(
                userId = currentUserId,
                displayName = initialDisplayName,
                email = initialEmail
            )
            result.onFailure { error ->
                _messages.tryEmit(error.localizedMessage ?: "অ্যাকাউন্ট প্রস্তুত করা যায়নি")
            }
        }
    }

    fun openMandatoryAdTask(task: OfferTask) {
        val config = appConfig.value
        val profile = (profileState.value as? UiState.Success)?.data
        if (profile?.accountBlocked == true) {
            _messages.tryEmit("আপনার অ্যাকাউন্টটি সাময়িকভাবে ব্লক করা হয়েছে")
            return
        }
        if (!config.adsEnabled) {
            _messages.tryEmit("অ্যাডমিন সাময়িকভাবে বিজ্ঞাপন ও অফার টাস্ক বন্ধ রেখেছেন")
            return
        }
        _activeAdTask.value = task
    }

    fun dismissMandatoryAdTask(showWarning: Boolean = false) {
        _activeAdTask.value = null
        if (showWarning) {
            _messages.tryEmit("কাউন্টডাউন শেষ না হওয়ায় কোনো কয়েন যোগ হয়নি")
        }
    }

    fun claimMandatoryAdReward(task: OfferTask, coinsToAward: Long) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.claimOfferTask(currentUserId, task, coinsToAward)
            _isBusy.value = false
            result.onSuccess { coins ->
                _activeAdTask.value = null
                _messages.tryEmit("অভিনন্দন! +$coins কয়েন আপনার ওয়ালেটে যোগ হয়েছে")
            }.onFailure { error ->
                _messages.tryEmit(error.localizedMessage ?: "রিওয়ার্ড সংগ্রহ করা যায়নি")
            }
        }
    }

    fun claimDailyCheckIn() {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.claimDailyCheckIn(currentUserId)
            _isBusy.value = false
            result.onSuccess { coins ->
                _messages.tryEmit("অভিনন্দন! দৈনিক চেক-ইনে +$coins কয়েন যোগ হয়েছে")
            }.onFailure { error ->
                _messages.tryEmit(error.localizedMessage ?: "চেক-ইন সংগ্রহ করা যায়নি")
            }
        }
    }

    fun submitWithdrawal(
        method: PaymentMethod,
        accountInfo: String,
        accountName: String,
        coinsRequested: Long,
        onSuccess: (String) -> Unit
    ) {
        if (_isBusy.value) return
        val profile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitWithdrawal(
                userId = currentUserId,
                userName = profile?.displayName ?: initialDisplayName,
                userEmail = profile?.email ?: initialEmail.orEmpty(),
                method = method,
                accountInfo = accountInfo,
                accountName = accountName,
                coinsRequested = coinsRequested,
                appConfig = appConfig.value
            )
            _isBusy.value = false
            result.onSuccess { refCode ->
                _messages.tryEmit("উইথড্রো রিকোয়েস্ট সফল! রেফারেন্স: $refCode")
                onSuccess(refCode)
            }.onFailure { error ->
                _messages.tryEmit(error.localizedMessage ?: "উইথড্রো রিকোয়েস্ট পাঠানো যায়নি")
            }
        }
    }

    fun saveProfileDefaults(
        displayName: String,
        method: PaymentMethod,
        accountInfo: String
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateProfileDefaults(
                userId = currentUserId,
                displayName = displayName,
                method = method,
                accountInfo = accountInfo
            )
            _isBusy.value = false
            result.onSuccess {
                _messages.tryEmit("প্রোফাইল ও পেমেন্ট তথ্য সংরক্ষিত হয়েছে")
            }.onFailure { error ->
                _messages.tryEmit(error.localizedMessage ?: "তথ্য সংরক্ষণ করা যায়নি")
            }
        }
    }

    private companion object {
        const val TAG = "RewardViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
