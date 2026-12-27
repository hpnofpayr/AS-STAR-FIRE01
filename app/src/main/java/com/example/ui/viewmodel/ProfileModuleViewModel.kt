package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuditLogEntry
import com.example.data.AvatarFrame
import com.example.data.CountryOption
import com.example.data.CpRelationshipRecord
import com.example.data.CpRequestRecord
import com.example.data.FamilyMemberRecord
import com.example.data.FamilyMessage
import com.example.data.FamilyRecord
import com.example.data.FamilyRole
import com.example.data.FamilyTaskItem
import com.example.data.InventoryEntry
import com.example.data.MembershipRecord
import com.example.data.PaymentMethodItem
import com.example.data.ProfileAssetItem
import com.example.data.ProfileBadge
import com.example.data.ProfileModuleRepository
import com.example.data.ProfileTag
import com.example.data.UserProfile
import com.example.data.VipTier
import com.example.data.WithdrawalMethod
import com.example.data.friendlyFirestoreMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileModuleViewModel(
    private val repo: ProfileModuleRepository,
    val currentUserId: String,
    private val isSuperAdmin: Boolean = false,
    private val onFeedback: (String) -> Unit,
) : ViewModel() {

    private val _busy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _busy.asStateFlow()

    val publicAssets: StateFlow<List<ProfileAssetItem>> =
        repo.observeProfileAssets(includeInactive = false)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminAllAssets: StateFlow<List<ProfileAssetItem>> =
        if (isSuperAdmin) {
            repo.observeProfileAssets(includeInactive = true)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    val inventory: StateFlow<List<InventoryEntry>> =
        repo.observeUserInventory(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val memberships: StateFlow<List<MembershipRecord>> =
        repo.observeMemberships(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val paymentMethods: StateFlow<List<PaymentMethodItem>> =
        repo.observePaymentMethods(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val families: StateFlow<List<FamilyRecord>> =
        repo.observeFamilies()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _activeFamilyId = MutableStateFlow("")
    fun bindActiveFamilyId(familyId: String) {
        if (_activeFamilyId.value != familyId) _activeFamilyId.value = familyId
    }

    val familyMembers: StateFlow<List<FamilyMemberRecord>> =
        _activeFamilyId.flatMapLatest { fid ->
            if (fid.isBlank()) flowOf(emptyList()) else repo.observeFamilyMembers(fid)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val familyMessages: StateFlow<List<FamilyMessage>> =
        _activeFamilyId.flatMapLatest { fid ->
            if (fid.isBlank()) flowOf(emptyList()) else repo.observeFamilyMessages(fid)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cpRequests: StateFlow<List<CpRequestRecord>> =
        repo.observeCpRequests(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cpRelationships: StateFlow<List<CpRelationshipRecord>> =
        repo.observeCpRelationships()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntry>> =
        if (isSuperAdmin) {
            repo.observeAuditLogs()
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    private fun runAction(block: suspend () -> Result<String>, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            val result = block()
            _busy.value = false
            result.onSuccess { msg ->
                if (msg.isNotBlank()) onFeedback(msg)
                onSuccess()
            }.onFailure { err ->
                onFeedback(friendlyFirestoreMessage(err, err.localizedMessage ?: "Action failed"))
            }
        }
    }

    fun purchaseExtendedAsset(profile: UserProfile?, asset: ProfileAssetItem) {
        val p = profile ?: return onFeedback("Profile is still loading.")
        runAction({ repo.purchaseExtendedAsset(p, asset) })
    }

    fun toggleEquipInventory(profile: UserProfile?, entry: InventoryEntry, equip: Boolean) {
        val p = profile ?: return
        runAction({ repo.toggleEquipInventoryItem(p, entry, equip) })
    }

    fun activateMembership(profile: UserProfile?, tier: VipTier, onDone: ((Boolean, String) -> Unit)? = null) {
        val p = profile ?: run {
            onDone?.invoke(false, "Profile is still loading.")
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val res = repo.activateOrRenewMembership(p, tier)
            _busy.value = false
            res.onSuccess { msg ->
                onFeedback(msg)
                onDone?.invoke(true, msg)
            }.onFailure { err ->
                val msg = friendlyFirestoreMessage(err, err.localizedMessage ?: "Could not activate tier.")
                onFeedback(msg)
                onDone?.invoke(false, msg)
            }
        }
    }

    fun updateFullProfile(
        displayName: String,
        bio: String,
        country: CountryOption,
        gender: String,
        profileBgKey: String,
        avatarUrl: String,
        frame: AvatarFrame,
        tag: ProfileTag,
        badge: ProfileBadge,
        onDone: () -> Unit = {},
    ) = runAction(
        { repo.updateFullProfile(displayName, bio, country, gender, profileBgKey, avatarUrl, frame, tag, badge) },
        onDone
    )

    fun addPaymentMethod(method: WithdrawalMethod, label: String, handle: String, onDone: () -> Unit = {}) =
        runAction({ repo.addPaymentMethod(method, label, handle) }, onDone)

    fun deletePaymentMethod(methodId: String) =
        runAction({ repo.deletePaymentMethod(methodId).map { "Payment method removed." } })

    fun createFamily(profile: UserProfile?, name: String, notice: String, logoEmoji: String, onDone: () -> Unit = {}) {
        val p = profile ?: return
        runAction({ repo.createFamily(p, name, notice, logoEmoji) }, onDone)
    }

    fun joinFamily(profile: UserProfile?, family: FamilyRecord) {
        val p = profile ?: return
        runAction({ repo.joinFamily(p, family) })
    }

    fun leaveFamily(profile: UserProfile?) {
        val p = profile ?: return
        runAction({ repo.leaveFamily(p) })
    }

    fun updateFamilyNotice(familyId: String, notice: String) =
        runAction({ repo.updateFamilyNotice(familyId, notice) })

    fun promoteFamilyMember(memberDocId: String, role: FamilyRole) =
        runAction({ repo.promoteFamilyMember(memberDocId, role) })

    fun sendFamilyMessage(familyId: String, senderName: String, role: FamilyRole, text: String) {
        viewModelScope.launch {
            repo.sendFamilyMessage(familyId, senderName, role, text).onFailure {
                onFeedback(friendlyFirestoreMessage(it, "Could not send message."))
            }
        }
    }

    fun contributeToFamily(profile: UserProfile?, family: FamilyRecord, coins: Long) {
        val p = profile ?: return
        runAction({ repo.contributeToFamily(p, family, coins) })
    }

    fun claimFamilyTask(profile: UserProfile?, family: FamilyRecord, task: FamilyTaskItem) {
        val p = profile ?: return
        runAction({ repo.claimFamilyTaskReward(p, family, task) })
    }

    fun sendCpRequest(profile: UserProfile?, target: UserProfile, message: String, onDone: () -> Unit = {}) {
        val p = profile ?: return
        runAction({ repo.sendCpRequest(p, target, message) }, onDone)
    }

    fun respondCpRequest(profile: UserProfile?, req: CpRequestRecord, accept: Boolean) {
        val p = profile ?: return
        runAction({ repo.respondCpRequest(p, req, accept) })
    }

    fun unbindCp(profile: UserProfile?, rel: CpRelationshipRecord) {
        val p = profile ?: return
        runAction({ repo.unbindCp(p, rel) })
    }

    fun sendCpGift(profile: UserProfile?, rel: CpRelationshipRecord, cost: Long) {
        val p = profile ?: return
        runAction({ repo.sendCpGift(p, rel, cost) })
    }

    fun publishAsset(item: ProfileAssetItem, onDone: () -> Unit = {}) =
        runAction({ repo.publishProfileAsset(item).map { "Asset '${item.name}' published live!" } }, onDone)

    fun toggleAssetActive(docId: String, active: Boolean) =
        runAction({ repo.toggleAssetActive(docId, active).map { if (active) "Asset activated." else "Asset paused." } })

    fun deleteAsset(docId: String) =
        runAction({ repo.deleteProfileAsset(docId).map { "Asset deleted." } })
}
