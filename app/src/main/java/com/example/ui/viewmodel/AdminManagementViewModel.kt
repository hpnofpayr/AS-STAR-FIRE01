package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminManagementRepository
import com.example.data.ManagerMember
import com.example.data.ManagerRole
import com.example.data.ResellerListing
import com.example.data.SharedMusicTrack
import com.example.data.TopUpRequest
import com.example.data.UserProfile
import com.example.data.WithdrawalRequest
import com.example.data.friendlyFirestoreMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminManagementViewModel(
    private val repo: AdminManagementRepository,
    val isSuperAdmin: Boolean,
    private val onFeedback: (String) -> Unit,
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val sharedMusicTracks: StateFlow<List<SharedMusicTrack>> =
        repo.observeSharedMusicLibrary()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allManagerMembers: StateFlow<List<ManagerMember>> =
        if (isSuperAdmin) {
            repo.observeAllManagerMembers()
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    val allResellers: StateFlow<List<ResellerListing>> =
        if (isSuperAdmin) {
            repo.observeAllResellers()
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    val allWithdrawals: StateFlow<List<WithdrawalRequest>> =
        if (isSuperAdmin) {
            repo.observeAllWithdrawals()
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    val allTopUps: StateFlow<List<TopUpRequest>> =
        if (isSuperAdmin) {
            repo.observeAllTopUps()
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    private fun runAction(block: suspend () -> Result<String>, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                block()
                    .onSuccess { msg ->
                        onFeedback(msg)
                        onSuccess()
                    }
                    .onFailure { err ->
                        onFeedback(friendlyFirestoreMessage(err, "Action failed"))
                    }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun addSharedMusicTrack(title: String, artist: String, url: String, category: String, addedByName: String, onDone: () -> Unit = {}) {
        runAction({ repo.addSharedMusicTrack(title, artist, url, category, addedByName) }, onDone)
    }

    fun deleteSharedMusicTrack(trackId: String) {
        runAction({ repo.deleteSharedMusicTrack(trackId) })
    }

    fun promoteUserToManager(user: UserProfile, role: ManagerRole, region: String, targetCoins: Long, onDone: () -> Unit = {}) {
        runAction({ repo.promoteUserToManagerNetwork(user, role, region, targetCoins) }, onDone)
    }

    fun updateUserByAdmin(userId: String, displayName: String, bio: String, coins: Long, vipLevel: Int, svipLevel: Int, onDone: () -> Unit = {}) {
        runAction({ repo.updateUserByAdmin(userId, displayName, bio, coins, vipLevel, svipLevel) }, onDone)
    }

    fun closeRoom(roomId: String) {
        runAction({ repo.adminCloseRoom(roomId) })
    }

    fun updateResellerStatus(resellerId: String, status: String) {
        runAction({ repo.updateResellerStatus(resellerId, status) })
    }

    fun deleteReseller(resellerId: String) {
        runAction({ repo.deleteReseller(resellerId) })
    }

    fun saveCoinDealer(
        existingId: String = "",
        name: String,
        region: String,
        countryFlag: String,
        whatsappNumber: String,
        upiId: String,
        currencies: String,
        paymentMethods: List<String>,
        ordersLast3Days: Long,
        totalSoldLabel: String,
        welcomeMessage: String,
        rateNote: String,
        dealerCode: String,
        isOfficial: Boolean,
        onDone: () -> Unit = {},
    ) {
        runAction({
            repo.saveCoinDealer(
                existingId = existingId,
                name = name,
                region = region,
                countryFlag = countryFlag,
                whatsappNumber = whatsappNumber,
                upiId = upiId,
                currencies = currencies,
                paymentMethods = paymentMethods,
                ordersLast3Days = ordersLast3Days,
                totalSoldLabel = totalSoldLabel,
                welcomeMessage = welcomeMessage,
                rateNote = rateNote,
                dealerCode = dealerCode,
                isOfficial = isOfficial,
            )
        }, onDone)
    }

    fun approveWithdrawal(req: WithdrawalRequest) {
        runAction({ repo.updateWithdrawalStatus(req.userId, req.id, "APPROVED") })
    }

    fun rejectWithdrawal(req: WithdrawalRequest) {
        runAction({ repo.updateWithdrawalStatus(req.userId, req.id, "REJECTED", req.diamondsAmount) })
    }

    fun approveTopUp(req: TopUpRequest) {
        runAction({ repo.approveTopUp(req) })
    }

    fun rejectTopUp(req: TopUpRequest) {
        runAction({ repo.rejectTopUp(req) })
    }

    fun deleteMoment(momentId: String) {
        runAction({ repo.adminDeleteMoment(momentId) })
    }
}
