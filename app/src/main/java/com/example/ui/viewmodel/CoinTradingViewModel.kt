package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CoinTradingRecord
import com.example.data.CoinTradingRepository
import com.example.data.ResellerListing
import com.example.data.UserProfile
import com.example.data.WithdrawalMethod
import com.example.data.WithdrawalRequest
import com.example.data.friendlyFirestoreMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class CoinTradingViewModel(
    private val repo: CoinTradingRepository,
    private val currentUserId: String,
    private val isAdmin: Boolean,
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 12)
    val events = _events.asSharedFlow()

    val pickerUsers: StateFlow<List<UserProfile>> =
        repo.observeAllUsersForPicker()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val tradingLogs: StateFlow<List<CoinTradingRecord>> =
        repo.observeTradingLogs(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val incomingWithdrawals: StateFlow<List<WithdrawalRequest>> =
        repo.observeWithdrawalRequests(currentUserId, isAdmin)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private fun runAction(block: suspend () -> Result<String>, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = withTimeoutOrNull(15_000L) { block() }
                if (res == null) {
                    _events.tryEmit("Request timed out. Please check your connection.")
                } else {
                    res.onSuccess { msg ->
                        _events.tryEmit(msg)
                        onDone()
                    }.onFailure { err ->
                        _events.tryEmit(friendlyFirestoreMessage(err, "Action failed. Please try again."))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.tryEmit(friendlyFirestoreMessage(e, "Something went wrong."))
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun transferCoins(
        senderProfile: UserProfile,
        recipient: UserProfile,
        amount: Long,
        sellerListingId: String = "",
        onSuccess: () -> Unit = {},
    ) {
        runAction(
            block = { repo.transferCoins(senderProfile, recipient, amount, sellerListingId) },
            onDone = onSuccess,
        )
    }

    fun submitCoinSellerWithdrawal(
        profile: UserProfile,
        seller: ResellerListing,
        diamondsAmount: Long,
        method: WithdrawalMethod,
        paymentLabel: String,
        accountHandle: String,
        onSuccess: () -> Unit = {},
    ) {
        runAction(
            block = {
                repo.submitCoinSellerWithdrawal(
                    profile = profile,
                    seller = seller,
                    diamondsAmount = diamondsAmount,
                    method = method,
                    paymentLabel = paymentLabel,
                    accountHandle = accountHandle,
                )
            },
            onDone = onSuccess,
        )
    }

    fun respondWithdrawalRequest(request: WithdrawalRequest, accept: Boolean) {
        runAction(block = { repo.respondWithdrawalRequest(request, accept, isAdmin = isAdmin) })
    }

    class Factory(
        private val repo: CoinTradingRepository,
        private val currentUserId: String,
        private val isAdmin: Boolean,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CoinTradingViewModel(repo, currentUserId, isAdmin) as T
        }
    }
}
