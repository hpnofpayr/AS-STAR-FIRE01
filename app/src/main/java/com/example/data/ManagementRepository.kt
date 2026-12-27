package com.example.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ManagementRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first.")

    // --- Live Management Policy (editable by Main Admin) ---
    fun observePolicy(): Flow<ManagementPolicyConfig> =
        db.collection("management_policy").document("default")
            .snapshots()
            .map { snap ->
                snap.toObject(ManagementPolicyConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: ManagementPolicyConfig()
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(ManagementPolicyConfig())
            }

    suspend fun savePolicy(policy: ManagementPolicyConfig): Result<String> = runCatching {
        requireUid()
        db.collection("management_policy").document("default").set(
            mapOf(
                "coinRatePerUsd" to policy.coinRatePerUsd.coerceIn(1_000L, 100_000_000L),
                "diamondRatePerUsd" to policy.diamondRatePerUsd.coerceIn(1_000L, 100_000_000L),
                "minAgencyCoins" to policy.minAgencyCoins.coerceIn(1_000L, 100_000_000L),
                "minHostCoins" to policy.minHostCoins.coerceIn(1_000L, 100_000_000L),
                "managerBaseTargetUsd" to policy.managerBaseTargetUsd.coerceIn(100L, 1_000_000L),
                "managerCommissionPct" to policy.managerCommissionPct.coerceIn(0.0, 50.0),
                "superAdminBaseTargetUsd" to policy.superAdminBaseTargetUsd.coerceIn(100L, 1_000_000L),
                "superAdminCommissionPct" to policy.superAdminCommissionPct.coerceIn(0.0, 50.0),
                "adminBaseTargetUsd" to policy.adminBaseTargetUsd.coerceIn(100L, 1_000_000L),
                "adminCommissionPct" to policy.adminCommissionPct.coerceIn(0.0, 50.0),
                "bdBaseTargetUsd" to policy.bdBaseTargetUsd.coerceIn(100L, 1_000_000L),
                "bdCommissionPct" to policy.bdCommissionPct.coerceIn(0.0, 50.0),
                "agencyInstantPct" to policy.agencyInstantPct.coerceIn(0.0, 50.0),
                "agencyBonusMultiplierPct" to policy.agencyBonusMultiplierPct.coerceIn(0.0, 500.0),
                "hostInstantPct" to policy.hostInstantPct.coerceIn(0.0, 100.0),
                "hostBonusPct" to policy.hostBonusPct.coerceIn(0.0, 500.0),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
            SetOptions.merge(),
        ).await()
        "Policy, targets & rates saved live!"
    }

    // --- Strictly Hierarchy-Validated Member Creation ---
    suspend fun createHierarchyMember(
        creatorRole: ManagerRole,
        parentId: String,
        targetRole: ManagerRole,
        memberCode: String,
        name: String,
        region: String,
        targetCoins: Long,
        linkedUserId: String = "",
    ): Result<String> = runCatching {
        val uid = requireUid()
        require(ManagementHierarchy.canCreateRole(creatorRole, targetRole)) {
            "${creatorRole.label} cannot create ${targetRole.label}. Only lower positions are allowed."
        }
        val cleanName = name.trim().take(40)
        require(cleanName.length >= 2) { "Enter a valid name (min 2 chars)." }
        val cleanCode = memberCode.trim().take(16).ifBlank { (1000..9999).random().toString() }
        val docRef = db.collection("manager_network").document()
        docRef.set(
            mapOf(
                "ownerId" to uid,
                "linkedUserId" to linkedUserId.trim().take(128),
                "memberCode" to cleanCode,
                "name" to cleanName,
                "role" to targetRole.name,
                "parentId" to parentId.trim().take(128),
                "region" to region.trim().ifBlank { "India" }.take(40),
                "targetCoins" to targetCoins.coerceIn(0L, 100_000_000L),
                "monthlyCoins" to 0L,
                "cycle10Coins" to 0L,
                "receivedBonusDiamonds" to 0L,
                "withdrawnDiamonds" to 0L,
                "active" to true,
                "banned" to false,
                "canBanId" to false,
                "canManageFrame" to false,
                "canManageTag" to false,
                "canManageBadge" to false,
                "canManageSpecialId" to false,
                "canManageVip" to false,
                "canUploadBanner" to false,
                "canCreateAdmin" to true,
                "canCreateBd" to true,
                "canCreateAgency" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        val cleanLinked = linkedUserId.trim().take(128)
        if (cleanLinked.isNotBlank() && cleanLinked != uid) {
            runCatching {
                db.collection("users").document(cleanLinked).update(
                    mapOf(
                        "activeTag" to targetRole.name.take(24),
                        "activeBadge" to targetRole.name.take(24),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }
        "${targetRole.label} '$cleanName' (ID: $cleanCode) created!"
    }

    /** Records coins gifted to a Host (updates both monthly and 10-day cycle coins). */
    suspend fun recordHostGiftCoins(hostId: String, coins: Long): Result<String> = runCatching {
        requireUid()
        require(coins > 0L) { "Enter coins greater than 0." }
        db.collection("manager_network").document(hostId).update(
            mapOf(
                "monthlyCoins" to FieldValue.increment(coins),
                "cycle10Coins" to FieldValue.increment(coins),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Added ${formatIndianNumber(coins)} coins to Host!"
    }

    /** Main Admin updates a member's granular permissions by ID. */
    suspend fun updateMemberPermissions(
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
    ): Result<String> = runCatching {
        requireUid()
        db.collection("manager_network").document(memberId).update(
            mapOf(
                "banned" to banned,
                "canBanId" to canBanId,
                "canManageFrame" to canManageFrame,
                "canManageTag" to canManageTag,
                "canManageBadge" to canManageBadge,
                "canManageSpecialId" to canManageSpecialId,
                "canManageVip" to canManageVip,
                "canUploadBanner" to canUploadBanner,
                "canCreateAdmin" to canCreateAdmin,
                "canCreateBd" to canCreateBd,
                "canCreateAgency" to canCreateAgency,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Permissions saved!"
    }

    /** Main Admin replaces a position holder with a new ID and Name. */
    suspend fun replaceMemberIdentity(
        memberId: String,
        newCode: String,
        newName: String,
    ): Result<String> = runCatching {
        requireUid()
        val cleanName = newName.trim().take(40)
        val cleanCode = newCode.trim().take(16)
        require(cleanName.length >= 2) { "Enter a valid new name." }
        require(cleanCode.isNotEmpty()) { "Enter a valid new ID." }
        db.collection("manager_network").document(memberId).update(
            mapOf(
                "memberCode" to cleanCode,
                "name" to cleanName,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Replaced with $cleanName (ID: $cleanCode)!"
    }

    // --- Management Commission / Host / Agency Withdrawals ---
    fun observeAllManagementWithdrawals(
        ownerId: String = "",
        isAdmin: Boolean = false,
    ): Flow<List<ManagementWithdrawalRequest>> {
        val query = when {
            isAdmin -> db.collection("management_withdrawals").limit(150)
            ownerId.isNotBlank() -> db.collection("management_withdrawals")
                .whereEqualTo("ownerId", ownerId)
                .limit(100)
            else -> return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        return query
            .snapshots()
            .map { snap ->
                snap.toObjects(ManagementWithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }
    }

    suspend fun requestManagementWithdrawal(
        member: ManagerMember,
        diamondsAmount: Long,
        availableDiamonds: Long,
        diamondRatePerUsd: Long,
    ): Result<String> = runCatching {
        val uid = requireUid()
        require(diamondsAmount > 0L) { "Enter diamonds to withdraw." }
        require(diamondsAmount <= availableDiamonds) { "Insufficient available diamonds." }
        val rate = diamondRatePerUsd.coerceAtLeast(1L).toDouble()
        val usd = diamondsAmount / rate
        val batch = db.batch()
        val reqRef = db.collection("management_withdrawals").document()
        batch.set(
            reqRef,
            mapOf(
                "ownerId" to uid,
                "memberId" to member.id,
                "memberCode" to member.displayCode,
                "memberName" to member.name,
                "memberRole" to member.role,
                "diamondsAmount" to diamondsAmount,
                "estimatedUsd" to usd,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.update(
            db.collection("manager_network").document(member.id),
            mapOf(
                "withdrawnDiamonds" to FieldValue.increment(diamondsAmount),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.commit().await()
        "Withdraw request submitted (${formatIndianNumber(diamondsAmount)} 💎 ≈ ${formatUsdExact(usd)})!"
    }

    suspend fun resolveManagementWithdrawal(
        req: ManagementWithdrawalRequest,
        approve: Boolean,
    ): Result<String> = runCatching {
        requireUid()
        val status = if (approve) "APPROVED" else "REJECTED"
        val batch = db.batch()
        batch.update(
            db.collection("management_withdrawals").document(req.id),
            mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
        )
        if (!approve && req.memberId.isNotBlank() && req.diamondsAmount > 0L) {
            batch.update(
                db.collection("manager_network").document(req.memberId),
                mapOf(
                    "withdrawnDiamonds" to FieldValue.increment(-req.diamondsAmount),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
        }
        batch.commit().await()
        "Withdrawal marked $status."
    }

    /** Monthly rollover / cycle settlement helper for Admin testing (moves 10-day bonus to received & resets). */
    suspend fun settleCycle10Days(memberId: String, bonusDiamonds: Long): Result<String> = runCatching {
        requireUid()
        db.collection("manager_network").document(memberId).update(
            mapOf(
                "receivedBonusDiamonds" to FieldValue.increment(bonusDiamonds.coerceAtLeast(0L)),
                "cycle10Coins" to 0L,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "10-day cycle settled! Bonus credited."
    }

    /** Monthly reset for a member (1st of month rule). */
    suspend fun resetMonthlyCoins(memberId: String): Result<String> = runCatching {
        requireUid()
        db.collection("manager_network").document(memberId).update(
            mapOf(
                "monthlyCoins" to 0L,
                "cycle10Coins" to 0L,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Monthly coins reset to 0."
    }

    /**
     * Removes a member from ANY role and atomically transfers ALL direct children
     * (and therefore their entire sub-teams) directly under OFFICIAL (top root above Manager).
     */
    suspend fun removeMemberAndTransferTeam(
        memberId: String,
        memberName: String,
    ): Result<String> = runCatching {
        val uid = requireUid()
        require(memberId.isNotBlank() && memberId != ManagementHierarchy.OFFICIAL_ROOT_ID) {
            "Official root cannot be removed."
        }
        val childrenSnap = runCatching {
            db.collection("manager_network")
                .whereEqualTo("parentId", memberId)
                .get()
                .await()
        }.getOrElse {
            db.collection("manager_network")
                .whereEqualTo("ownerId", uid)
                .whereEqualTo("parentId", memberId)
                .get()
                .await()
        }

        val childDocs = childrenSnap.documents.filter { it.id != memberId }
        val targetDocRef = db.collection("manager_network").document(memberId)

        if (childDocs.size <= 400) {
            val batch = db.batch()
            for (doc in childDocs) {
                batch.update(
                    doc.reference,
                    mapOf(
                        "parentId" to ManagementHierarchy.OFFICIAL_ROOT_ID,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.delete(targetDocRef)
            batch.commit().await()
        } else {
            for (chunk in childDocs.chunked(400)) {
                val batch = db.batch()
                for (doc in chunk) {
                    batch.update(
                        doc.reference,
                        mapOf(
                            "parentId" to ManagementHierarchy.OFFICIAL_ROOT_ID,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                batch.commit().await()
            }
            targetDocRef.delete().await()
        }

        if (childDocs.isEmpty()) {
            "$memberName को हटा दिया गया।"
        } else {
            "$memberName को हटाया गया। नीचे की ${childDocs.size} team सीधे Official के अंडर में ट्रांसफर हो गई।"
        }
    }

    /**
     * Assigns an additional role panel directly onto the SAME ID (memberCode / linkedUserId).
     * Each role gets its own independent team, targets, commissions, and panel tab on that ID.
     */
    suspend fun assignRoleToIdentity(
        memberCode: String,
        name: String,
        linkedUserId: String,
        targetRole: ManagerRole,
        region: String = "India",
        targetCoins: Long = 100_000L,
        parentId: String = ManagementHierarchy.OFFICIAL_ROOT_ID,
    ): Result<String> = runCatching {
        val uid = requireUid()
        require(targetRole != ManagerRole.OFFICIAL) {
            "Official root is reserved for the platform owner."
        }
        val cleanName = name.trim().take(40)
        require(cleanName.length >= 2) { "Enter a valid name (min 2 chars)." }
        val cleanCode = memberCode.trim().take(16).ifBlank { (1000..9999).random().toString() }
        val cleanLinkedUid = linkedUserId.trim().take(128)

        val existingByCode = runCatching {
            db.collection("manager_network")
                .whereEqualTo("memberCode", cleanCode)
                .whereEqualTo("role", targetRole.name)
                .limit(1)
                .get()
                .await()
        }.getOrNull()
        if (existingByCode != null && !existingByCode.isEmpty) {
            return@runCatching "ID $cleanCode पर ${targetRole.label} पैनल पहले से जुड़ा है।"
        }

        val docRef = db.collection("manager_network").document()
        docRef.set(
            mapOf(
                "ownerId" to uid,
                "linkedUserId" to cleanLinkedUid,
                "memberCode" to cleanCode,
                "name" to cleanName,
                "role" to targetRole.name,
                "parentId" to parentId.trim().ifBlank { ManagementHierarchy.OFFICIAL_ROOT_ID }.take(128),
                "region" to region.trim().ifBlank { "India" }.take(40),
                "targetCoins" to targetCoins.coerceIn(0L, 100_000_000L),
                "monthlyCoins" to 0L,
                "cycle10Coins" to 0L,
                "receivedBonusDiamonds" to 0L,
                "withdrawnDiamonds" to 0L,
                "active" to true,
                "banned" to false,
                "canBanId" to false,
                "canManageFrame" to false,
                "canManageTag" to false,
                "canManageBadge" to false,
                "canManageSpecialId" to false,
                "canManageVip" to false,
                "canUploadBanner" to false,
                "canCreateAdmin" to true,
                "canCreateBd" to true,
                "canCreateAgency" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        if (cleanLinkedUid.isNotBlank() && cleanLinkedUid != uid) {
            runCatching {
                db.collection("users").document(cleanLinkedUid).update(
                    mapOf(
                        "activeTag" to targetRole.name.take(24),
                        "activeBadge" to targetRole.name.take(24),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }
        "ID $cleanCode पर ${targetRole.label} का अलग पैनल जोड़ दिया गया!"
    }
}
