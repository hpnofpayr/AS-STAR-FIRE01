package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AvatarFrame
import com.example.data.DealerChatMessage
import com.example.data.ExchangePackage
import com.example.data.GiftTransaction
import com.example.data.ManagerMember
import com.example.data.ManagerRole
import com.example.data.MomentPost
import com.example.data.PartyRoom
import com.example.data.ProfileBadge
import com.example.data.ProfileTag
import com.example.data.ResellerContactType
import com.example.data.ResellerListing
import com.example.data.RoomCategory
import com.example.data.RoomRankFramesConfig
import com.example.data.RoomThemeKey
import com.example.data.SpecialIdItem
import com.example.data.StarFireRepository
import com.example.data.TopUpMethod
import com.example.data.TopUpPackage
import com.example.data.TopUpRequest
import com.example.data.UserProfile
import com.example.data.VipTier
import com.example.data.WithdrawalMethod
import com.example.data.WithdrawalRequest
import com.example.data.friendlyFirestoreMessage
import com.example.ui.state.UiState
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
import kotlinx.coroutines.withTimeoutOrNull

class StarFireViewModel(
    private val repository: StarFireRepository,
    val currentUserId: String,
    initialDisplayName: String,
    initialAvatarUrl: String,
    val localDeviceId: String,
) : ViewModel() {

    private val _sessionRegistered = MutableStateFlow(false)
    val sessionRegistered: StateFlow<Boolean> = _sessionRegistered.asStateFlow()

    private val _selectedCategory = MutableStateFlow<RoomCategory?>(null)
    val selectedCategory: StateFlow<RoomCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _profileSyncing = MutableStateFlow(false)
    val profileSyncing: StateFlow<Boolean> = _profileSyncing.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var profileInitJob: kotlinx.coroutines.Job? = null

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing profile", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load profile")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val liveRoomsState: StateFlow<UiState<List<PartyRoom>>> =
        repository.observeLiveRooms()
            .map<List<PartyRoom>, UiState<List<PartyRoom>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing rooms", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load party rooms")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val roomRankFrames: StateFlow<RoomRankFramesConfig> =
        repository.observeRoomRankFrames()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), RoomRankFramesConfig())

    val momentsState: StateFlow<UiState<List<MomentPost>>> =
        repository.observeMoments()
            .map<List<MomentPost>, UiState<List<MomentPost>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing moments", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load moments")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val leaderboardState: StateFlow<UiState<List<UserProfile>>> =
        repository.observeLeaderboardProfiles()
            .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing leaderboard", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load rankings")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val giftHistoryState: StateFlow<UiState<List<GiftTransaction>>> =
        repository.observeGiftHistory(currentUserId)
            .map<List<GiftTransaction>, UiState<List<GiftTransaction>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing gift history", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load coin history")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val withdrawalsState: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeWithdrawals(currentUserId)
            .map<List<WithdrawalRequest>, UiState<List<WithdrawalRequest>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing withdrawals", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load withdrawals")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val topUpsState: StateFlow<UiState<List<TopUpRequest>>> =
        repository.observeTopUps(currentUserId)
            .map<List<TopUpRequest>, UiState<List<TopUpRequest>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing top-ups", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load top-up requests")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val verifiedResellersState: StateFlow<UiState<List<ResellerListing>>> =
        repository.observeVerifiedResellers()
            .map<List<ResellerListing>, UiState<List<ResellerListing>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing verified resellers", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load resellers")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myResellerAppsState: StateFlow<UiState<List<ResellerListing>>> =
        repository.observeMyResellerApplications(currentUserId)
            .map<List<ResellerListing>, UiState<List<ResellerListing>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing my reseller applications", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load applications")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val managerMembersState: StateFlow<UiState<List<ManagerMember>>> =
        repository.observeManagerMembers(currentUserId)
            .map<List<ManagerMember>, UiState<List<ManagerMember>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing manager network", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load manager network")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val savedInitialDisplayName = initialDisplayName
    private val savedInitialAvatarUrl = initialAvatarUrl

    init {
        retryProfileInit()
    }

    fun retryProfileInit() {
        if (profileInitJob?.isActive == true) return
        profileInitJob = viewModelScope.launch {
            _profileSyncing.value = true
            try {
                val oneYearMs = System.currentTimeMillis() + (365L * 24L * 60L * 60L * 1000L)
                val result = withTimeoutOrNull(15_000L) {
                    repository.ensureUserProfile(savedInitialDisplayName, savedInitialAvatarUrl, localDeviceId, oneYearMs)
                }
                if (result == null) {
                    _events.tryEmit("Network slow while syncing profile. Tap Retry.")
                } else {
                    result
                        .onSuccess { _sessionRegistered.value = true }
                        .onFailure { error ->
                            _events.tryEmit(friendlyFirestoreMessage(error, "Could not initialize profile"))
                        }
                }
            } finally {
                _profileSyncing.value = false
            }
        }
    }

    private fun runBusy(timeoutMs: Long = 12_000L, block: suspend () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val finished = withTimeoutOrNull(timeoutMs) {
                    block()
                    true
                }
                if (finished == null) {
                    _events.tryEmit("Request timed out. Check your internet and try again.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.tryEmit(friendlyFirestoreMessage(e, "Something went wrong. Please try again."))
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun selectCategory(category: RoomCategory?) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun createRoom(
        title: String,
        category: RoomCategory,
        themeKey: RoomThemeKey,
        announcement: String,
        isAdmin: Boolean = false,
        onCreated: (String) -> Unit,
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: run {
            retryProfileInit()
            _events.tryEmit("Profile still syncing — tap Go LIVE again in a second.")
            return
        }
        runBusy {
            repository.createRoom(title, category, themeKey, announcement, profile, isAdmin = isAdmin)
                .onSuccess { roomId ->
                    _events.tryEmit("Your party room is LIVE!")
                    onCreated(roomId)
                }
                .onFailure { error ->
                    _events.tryEmit(friendlyFirestoreMessage(error, "Could not start room"))
                }
        }
    }

    fun findAndReactivateMyRoom(onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val roomId = repository.findAndReactivateMyRoom()
            onResult(roomId)
        }
    }

    fun saveRoomRankFrames(top1Url: String, top2Url: String, top3Url: String, onDone: () -> Unit = {}) {
        runBusy {
            repository.saveRoomRankFrames(top1Url, top2Url, top3Url)
                .onSuccess { msg ->
                    _events.tryEmit(msg)
                    onDone()
                }
                .onFailure { err ->
                    _events.tryEmit(friendlyFirestoreMessage(err, "Could not update rank frames"))
                }
        }
    }

    fun createMoment(text: String, moodTag: String, onDone: () -> Unit) {
        val profile = (profileState.value as? UiState.Success)?.data ?: run {
            retryProfileInit()
            _events.tryEmit("Profile still syncing — tap again in a second.")
            return
        }
        runBusy {
            repository.createMoment(profile, text, moodTag)
                .onSuccess {
                    _events.tryEmit("Moment shared with the party!")
                    onDone()
                }
                .onFailure { error ->
                    _events.tryEmit(friendlyFirestoreMessage(error, "Could not post moment"))
                }
        }
    }

    fun toggleLikeMoment(post: MomentPost) {
        viewModelScope.launch {
            repository.toggleLikeMoment(post)
                .onFailure { error ->
                    _events.tryEmit(friendlyFirestoreMessage(error, "Could not update like"))
                }
        }
    }

    fun deleteMoment(momentId: String) {
        viewModelScope.launch {
            repository.deleteMoment(momentId)
                .onSuccess { _events.tryEmit("Post deleted") }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Delete failed")) }
        }
    }

    fun selectFrame(frame: AvatarFrame) {
        purchaseOrEquipStoreItem(
            itemId = "frame_${frame.name}",
            label = "${frame.label} Frame",
            coinCost = if (frame.isFree) 0L else frame.coinCost,
            equipField = "activeFrame",
            equipValue = frame.name,
        )
    }

    fun selectTag(tag: ProfileTag) {
        purchaseOrEquipStoreItem(
            itemId = "tag_${tag.name}",
            label = "${tag.label} Tag",
            coinCost = if (tag.isFree) 0L else tag.coinCost,
            equipField = "activeTag",
            equipValue = tag.name,
        )
    }

    fun selectBadge(badge: ProfileBadge) {
        purchaseOrEquipStoreItem(
            itemId = "badge_${badge.name}",
            label = "${badge.label} Badge",
            coinCost = if (badge.isFree) 0L else badge.coinCost,
            equipField = "activeBadge",
            equipValue = badge.name,
        )
    }

    fun selectThemeItem(theme: RoomThemeKey) {
        purchaseOrEquipStoreItem(
            itemId = "theme_${theme.name}",
            label = "${theme.label} Theme",
            coinCost = if (theme.isFree) 0L else theme.coinCost,
            equipField = "activeRoomTheme",
            equipValue = theme.name,
        )
    }

    fun selectSpecialId(item: SpecialIdItem) {
        purchaseOrEquipStoreItem(
            itemId = "id_${item.idCode}",
            label = "ID ${item.idCode}",
            coinCost = item.coinCost,
            equipField = "specialId",
            equipValue = item.idCode,
        )
    }

    private fun purchaseOrEquipStoreItem(
        itemId: String,
        label: String,
        coinCost: Long,
        equipField: String,
        equipValue: String,
        profileOverride: UserProfile? = null,
    ) {
        val profile = profileOverride ?: (profileState.value as? UiState.Success)?.data ?: run {
            retryProfileInit()
            _events.tryEmit("Profile still syncing — tap again in a second.")
            return
        }
        runBusy {
            repository.purchaseOrEquipStoreItem(profile, itemId, label, coinCost, equipField, equipValue)
                .onSuccess { purchased ->
                    _events.tryEmit(if (purchased) "Unlocked & equipped $label!" else "Equipped $label!")
                }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Could not update item")) }
        }
    }

    fun activateVip(tier: VipTier, onFeedback: ((Boolean, String) -> Unit)? = null) {
        val profile = (profileState.value as? UiState.Success)?.data ?: run {
            retryProfileInit()
            val msg = "Profile still syncing — tap Retry or try again in a second."
            _events.tryEmit(msg)
            onFeedback?.invoke(false, msg)
            return
        }
        runBusy {
            repository.activateVipTier(profile, tier)
                .onSuccess {
                    val msg = "Welcome to ${tier.title}!"
                    _events.tryEmit(msg)
                    onFeedback?.invoke(true, msg)
                }
                .onFailure { error ->
                    val msg = friendlyFirestoreMessage(error, "Upgrade failed")
                    _events.tryEmit(msg)
                    onFeedback?.invoke(false, msg)
                }
        }
    }

    fun exchangeDiamonds(pkg: ExchangePackage) {
        val profile = (profileState.value as? UiState.Success)?.data ?: run {
            retryProfileInit()
            _events.tryEmit("Profile still syncing — tap again in a second.")
            return
        }
        runBusy {
            repository.exchangeDiamondsToCoins(profile, pkg)
                .onSuccess { _events.tryEmit("Exchanged ${pkg.diamondsCost} Diamonds → +${pkg.coinsReward} Coins!") }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Exchange failed")) }
        }
    }

    fun submitWithdrawal(
        diamondsAmount: Long,
        method: WithdrawalMethod,
        handle: String,
        dealerId: String = "",
        dealerName: String = "",
        onDone: () -> Unit = {},
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: run {
            retryProfileInit()
            _events.tryEmit("Profile still syncing — tap again in a second.")
            return
        }
        runBusy {
            repository.submitWithdrawalRequest(profile, diamondsAmount, method, handle, dealerId, dealerName)
                .onSuccess {
                    _events.tryEmit(
                        if (dealerName.isNotBlank()) "Withdrawal sent to $dealerName (Pending)!"
                        else "Withdrawal request submitted (Pending Review)!"
                    )
                    onDone()
                }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Request failed")) }
        }
    }

    fun cancelWithdrawal(req: WithdrawalRequest) {
        runBusy {
            repository.cancelWithdrawalRequest(req)
                .onSuccess { _events.tryEmit("Withdrawal cancelled & diamonds refunded!") }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Cancel failed")) }
        }
    }

    fun submitTopUp(
        pkg: TopUpPackage,
        method: TopUpMethod,
        referenceNote: String,
        dealerId: String = "",
        dealerName: String = "",
        onDone: () -> Unit = {},
    ) {
        runBusy {
            repository.submitTopUpRequest(pkg, method, referenceNote, dealerId, dealerName)
                .onSuccess {
                    _events.tryEmit("Top-up request for ${String.format(java.util.Locale.US, "%,d", pkg.coinsAmount)} Coins saved (Pending Verification)!")
                    onDone()
                }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Top-up request failed")) }
        }
    }

    fun observeDealerChat(dealerId: String): kotlinx.coroutines.flow.Flow<List<DealerChatMessage>> =
        repository.observeDealerChat(dealerId, currentUserId)

    fun sendDealerChatMessage(
        dealerId: String,
        senderName: String,
        text: String,
        msgType: String = "TEXT",
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            repository.sendDealerChatMessage(dealerId, currentUserId, senderName, text, msgType)
                .onSuccess { onDone() }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Message failed")) }
        }
    }

    fun submitResellerApplication(
        name: String,
        region: String,
        contactType: ResellerContactType,
        contactHandle: String,
        languages: String,
        minPackCoins: Long,
        note: String,
        onDone: () -> Unit,
    ) {
        runBusy {
            repository.submitResellerApplication(name, region, contactType, contactHandle, languages, minPackCoins, note)
                .onSuccess {
                    _events.tryEmit("Reseller application submitted (Pending Verification)!")
                    onDone()
                }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Application failed")) }
        }
    }

    fun deleteResellerApplication(resellerId: String) {
        runBusy {
            repository.deleteResellerApplication(resellerId)
                .onSuccess { _events.tryEmit("Application removed") }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Delete failed")) }
        }
    }

    fun claimDailyBonus(onFeedback: ((Boolean, String) -> Unit)? = null) {
        val profile = (profileState.value as? UiState.Success)?.data ?: run {
            retryProfileInit()
            val msg = "Profile still loading — tap Retry in a second."
            _events.tryEmit(msg)
            onFeedback?.invoke(false, msg)
            return
        }
        runBusy {
            repository.claimDailyBonus(profile)
                .onSuccess { bonus ->
                    val msg = "+$bonus Star Coins claimed!"
                    _events.tryEmit(msg)
                    onFeedback?.invoke(true, msg)
                }
                .onFailure { error ->
                    val msg = friendlyFirestoreMessage(error, "Already claimed today")
                    _events.tryEmit(msg)
                    onFeedback?.invoke(false, msg)
                }
        }
    }

    fun updateProfile(displayName: String, bio: String, onDone: () -> Unit) {
        runBusy {
            repository.updateProfile(displayName, bio)
                .onSuccess {
                    _events.tryEmit("Profile updated!")
                    onDone()
                }
                .onFailure { error ->
                    _events.tryEmit(friendlyFirestoreMessage(error, "Update failed"))
                }
        }
    }

    fun recordGameRound(
        gameName: String,
        betCost: Long,
        rewardCoins: Long,
        won: Boolean,
        resultMessage: String,
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: run {
            retryProfileInit()
            _events.tryEmit("Profile still syncing — tap again in a second.")
            return
        }
        viewModelScope.launch {
            repository.recordGameRound(profile, gameName, betCost, rewardCoins, won)
                .onSuccess { _events.tryEmit(resultMessage) }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Could not save game reward")) }
        }
    }

    fun createManagerMember(
        name: String,
        role: ManagerRole,
        region: String,
        targetCoins: Long,
        parentId: String = "",
        onDone: () -> Unit = {},
    ) {
        runBusy {
            repository.createManagerMember(name, role, region, targetCoins, parentId)
                .onSuccess {
                    _events.tryEmit("${role.label} '$name' added!")
                    onDone()
                }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Could not create member")) }
        }
    }

    fun toggleManagerMemberActive(memberId: String, active: Boolean) {
        viewModelScope.launch {
            repository.toggleManagerMemberActive(memberId, active)
                .onSuccess { _events.tryEmit(if (active) "Status set to Active" else "Status set to Inactive") }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Could not update status")) }
        }
    }

    fun deleteManagerMember(memberId: String) {
        runBusy {
            repository.deleteManagerMember(memberId)
                .onSuccess { _events.tryEmit("Member removed") }
                .onFailure { error -> _events.tryEmit(friendlyFirestoreMessage(error, "Delete failed")) }
        }
    }

    private fun currentProfileOrFallback(): UserProfile =
        (profileState.value as? UiState.Success)?.data
            ?: UserProfile(id = currentUserId, userId = currentUserId, displayName = "Star Host")

    companion object {
        private const val TAG = "StarFireVM"

        fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
            generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
    }
}
