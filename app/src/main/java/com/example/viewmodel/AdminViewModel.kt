package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RewardRepository
import com.example.model.AppConfig
import com.example.model.RewardStatus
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

class AdminViewModel(
    private val repository: RewardRepository
) : ViewModel() {

    val appConfig: StateFlow<AppConfig> = repository.observeAppConfig()
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing config", error)
            emit(AppConfig())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AppConfig()
        )

    val allWithdrawals: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeAllWithdrawals()
            .map<List<WithdrawalRequest>, UiState<List<WithdrawalRequest>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing all withdrawals", rootError)
                emit(UiState.Error(rootError.message ?: "উইথড্রো তালিকা লোড করা যায়নি"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val allUsers: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllUsers()
            .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing users", rootError)
                emit(UiState.Error(rootError.message ?: "ইউজার তালিকা লোড করা যায়নি"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun saveConfig(config: AppConfig) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveAppConfig(config)
            _isBusy.value = false
            result.onSuccess {
                _messages.tryEmit("অ্যাপ ও Adsterra সেটিংস সফলভাবে আপডেট হয়েছে")
            }.onFailure { error ->
                _messages.tryEmit(error.localizedMessage ?: "সেটিংস সংরক্ষণ করা যায়নি")
            }
        }
    }

    fun updateWithdrawalStatus(
        request: WithdrawalRequest,
        newStatus: RewardStatus,
        note: String
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminUpdateWithdrawalStatus(request, newStatus, note)
            _isBusy.value = false
            result.onSuccess {
                val msg = when (newStatus) {
                    RewardStatus.COMPLETED -> "পেমেন্ট অনুমোদন করা হয়েছে (${request.referenceCode})"
                    RewardStatus.PROCESSING -> "স্ট্যাটাস প্রসেসিং করা হয়েছে"
                    RewardStatus.REJECTED -> "রিকোয়েস্ট বাতিল ও কয়েন রিফান্ড হয়েছে"
                    else -> "স্ট্যাটাস আপডেট হয়েছে"
                }
                _messages.tryEmit(msg)
            }.onFailure { error ->
                _messages.tryEmit(error.localizedMessage ?: "স্ট্যাটাস পরিবর্তন করা যায়নি")
            }
        }
    }

    fun adjustUserCoins(
        user: UserProfile,
        deltaCoins: Long,
        reason: String
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminAdjustUserCoins(user, deltaCoins, reason)
            _isBusy.value = false
            result.onSuccess {
                _messages.tryEmit("${user.displayName}-এর কয়েন ব্যালেন্স আপডেট হয়েছে")
            }.onFailure { error ->
                _messages.tryEmit(error.localizedMessage ?: "কয়েন আপডেট করা যায়নি")
            }
        }
    }

    fun toggleUserBlocks(
        user: UserProfile,
        withdrawBlocked: Boolean,
        accountBlocked: Boolean
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.adminSetUserBlocks(
                targetUserId = user.userId,
                withdrawBlocked = withdrawBlocked,
                accountBlocked = accountBlocked
            )
            _isBusy.value = false
            result.onSuccess {
                _messages.tryEmit("${user.displayName}-এর স্ট্যাটাস আপডেট হয়েছে")
            }.onFailure { error ->
                _messages.tryEmit(error.localizedMessage ?: "ব্লক স্ট্যাটাস পরিবর্তন করা যায়নি")
            }
        }
    }

    private companion object {
        const val TAG = "AdminViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
