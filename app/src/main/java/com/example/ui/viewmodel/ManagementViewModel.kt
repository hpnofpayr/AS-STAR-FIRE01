package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ManagementPolicyConfig
import com.example.data.ManagementRepository
import com.example.data.ManagementWithdrawalRequest
import com.example.data.ManagerMember
import com.example.data.ManagerRole
import com.example.data.friendlyFirestoreMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ManagementViewModel(
    private val repo: ManagementRepository,
    private val currentUserId: String = "",
    private val isSuperAdmin: Boolean = false,
    private val onFeedback: (String) -> Unit,
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val policy: StateFlow<ManagementPolicyConfig> =
        repo.observePolicy()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ManagementPolicyConfig())

    val managementWithdrawals: StateFlow<List<ManagementWithdrawalRequest>> =
        repo.observeAllManagementWithdrawals(ownerId = currentUserId, isAdmin = isSuperAdmin)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private fun run(block: suspend () -> Result<String>, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                block()
                    .onSuccess { msg ->
                        onFeedback(msg)
                        onSuccess()
                    }
                    .onFailure { err ->
                        onFeedback(friendlyFirestoreMessage(err, "Operation failed"))
                    }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun savePolicy(config: ManagementPolicyConfig, onDone: () -> Unit = {}) {
        run({ repo.savePolicy(config) }, onDone)
    }

    fun createHierarchyMember(
        creatorRole: ManagerRole,
        parentId: String,
        targetRole: ManagerRole,
        memberCode: String,
        name: String,
        region: String,
        targetCoins: Long,
        linkedUserId: String = "",
        onDone: () -> Unit = {},
    ) {
        run({
            repo.createHierarchyMember(creatorRole, parentId, targetRole, memberCode, name, region, targetCoins, linkedUserId)
        }, onDone)
    }

    fun recordHostGiftCoins(hostId: String, coins: Long, onDone: () -> Unit = {}) {
        run({ repo.recordHostGiftCoins(hostId, coins) }, onDone)
    }

    fun updateMemberPermissions(
        memberId: String,
        banned: Boolean,
        canBanId: Boolean,
        canManageFrame: Boolean,
        canManageTag: Boolean,
        canManageBadge: Boolean,
        canManageSpecialId: Boolean,
        canManageVip: Boolean,
        canUploadBanner: Boolean,
        canCreateAdmin: Boolean,
        canCreateBd: Boolean,
        canCreateAgency: Boolean,
        onDone: () -> Unit = {},
    ) {
        run({
            repo.updateMemberPermissions(
                memberId, banned, canBanId, canManageFrame, canManageTag,
                canManageBadge, canManageSpecialId, canManageVip, canUploadBanner,
                canCreateAdmin, canCreateBd, canCreateAgency,
            )
        }, onDone)
    }

    fun replaceMemberIdentity(memberId: String, newCode: String, newName: String, onDone: () -> Unit = {}) {
        run({ repo.replaceMemberIdentity(memberId, newCode, newName) }, onDone)
    }

    fun requestWithdrawal(member: ManagerMember, diamondsAmount: Long, availableDiamonds: Long, onDone: () -> Unit = {}) {
        run({ repo.requestManagementWithdrawal(member, diamondsAmount, availableDiamonds, policy.value.diamondRatePerUsd) }, onDone)
    }

    fun resolveWithdrawal(req: ManagementWithdrawalRequest, approve: Boolean) {
        run({ repo.resolveManagementWithdrawal(req, approve) })
    }

    fun settleCycle10Days(memberId: String, bonusDiamonds: Long) {
        run({ repo.settleCycle10Days(memberId, bonusDiamonds) })
    }

    fun resetMonthlyCoins(memberId: String) {
        run({ repo.resetMonthlyCoins(memberId) })
    }

    fun removeMemberAndTransferTeam(memberId: String, memberName: String, onDone: () -> Unit = {}) {
        run({ repo.removeMemberAndTransferTeam(memberId, memberName) }, onDone)
    }

    fun assignRoleToIdentity(
        memberCode: String,
        name: String,
        linkedUserId: String,
        targetRole: ManagerRole,
        region: String = "India",
        targetCoins: Long = 100_000L,
        parentId: String = com.example.data.ManagementHierarchy.OFFICIAL_ROOT_ID,
        onDone: () -> Unit = {},
    ) {
        run({
            repo.assignRoleToIdentity(
                memberCode = memberCode,
                name = name,
                linkedUserId = linkedUserId,
                targetRole = targetRole,
                region = region,
                targetCoins = targetCoins,
                parentId = parentId,
            )
        }, onDone)
    }
}
