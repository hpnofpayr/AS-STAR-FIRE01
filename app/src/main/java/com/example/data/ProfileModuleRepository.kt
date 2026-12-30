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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Production Firestore repository for the extended VIP Gold Profile Module:
 * - Admin-published profile assets (`profile_assets`) merged live into Store
 * - User inventory & equipped slots (`user_inventory`, `user_equipped_assets`)
 * - VIP / SVIP 1-10 memberships (`memberships`)
 * - Wallet payment methods (`wallets/{uid}/payment_methods`)
 * - Families (`families`, `family_members`, `family_contributions`, `family_messages`)
 * - CP relationships & requests (`cp_relationships`, `cp_requests`)
 * - Immutable audit logs (`audit_logs`)
 */
class ProfileModuleRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private fun uidOrNull(): String? = auth.currentUser?.uid
    private fun requireUid(): String = uidOrNull() ?: throw IllegalStateException("Please sign in first.")

    private suspend fun writeAuditLog(action: String, target: String, detail: String, actorName: String = "") {
        val uid = uidOrNull() ?: return
        runCatching {
            db.collection("audit_logs").document().set(
                mapOf(
                    "actorId" to uid,
                    "actorName" to actorName.ifBlank { auth.currentUser?.displayName ?: "User" }.take(40),
                    "action" to action.take(40),
                    "target" to target.take(80),
                    "detail" to detail.take(180),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    // --- Admin-Published Profile Assets (available live with zero app release) ---
    fun observeProfileAssets(includeInactive: Boolean = false): Flow<List<ProfileAssetItem>> =
        db.collection("profile_assets")
            .limit(120)
            .snapshots()
            .map { snap ->
                snap.toObjects(ProfileAssetItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .filter { includeInactive || it.active }
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }

    suspend fun publishProfileAsset(item: ProfileAssetItem): Result<Unit> = runCatching {
        val uid = requireUid()
        val safeId = item.assetId.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "_").ifBlank {
            "asset_${System.currentTimeMillis()}"
        }.take(64)
        val cleanName = item.name.trim().take(48)
        require(cleanName.length >= 2) { "Asset name must be at least 2 characters." }
        db.collection("profile_assets").document(safeId).set(
            mapOf(
                "assetId" to safeId,
                "name" to cleanName,
                "category" to item.safeCategory.name,
                "format" to item.safeFormat.name,
                "price" to if (item.isFree) 0L else item.price.coerceIn(0L, 1_000_000L),
                "currency" to if (item.currency == "DIAMONDS") "DIAMONDS" else "COINS",
                "validityDays" to item.validityDays.coerceIn(0L, 3650L),
                "vipReq" to item.vipReq.coerceIn(0L, 10L),
                "svipReq" to item.svipReq.coerceIn(0L, 10L),
                "isFree" to item.isFree,
                "active" to item.active,
                "previewUrl" to item.previewUrl.trim().take(500),
                "description" to item.description.trim().take(160),
                "accentHex" to item.accentHex,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        writeAuditLog("PUBLISH_ASSET", safeId, "$cleanName (${item.safeCategory.label}, ${item.safeFormat.label})")
    }

    suspend fun toggleAssetActive(docId: String, active: Boolean): Result<Unit> = runCatching {
        requireUid()
        db.collection("profile_assets").document(docId).update(
            mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        writeAuditLog("TOGGLE_ASSET", docId, "active=$active")
    }

    suspend fun deleteProfileAsset(docId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("profile_assets").document(docId).delete().await()
        writeAuditLog("DELETE_ASSET", docId, "Deleted asset")
    }

    fun observeAuditLogs(): Flow<List<AuditLogEntry>> =
        db.collection("audit_logs")
            .limit(60)
            .snapshots()
            .map { snap ->
                snap.toObjects(AuditLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }

    // --- Inventory & Equipped Assets ---
    fun observeUserInventory(userId: String): Flow<List<InventoryEntry>> =
        db.collection("user_inventory")
            .whereEqualTo("userId", userId)
            .limit(120)
            .snapshots()
            .map { snap ->
                snap.toObjects(InventoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.acquiredAtMs }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }

    suspend fun purchaseExtendedAsset(profile: UserProfile, asset: ProfileAssetItem): Result<String> = runCatching {
        val uid = requireUid()
        require(profile.vipLevel >= asset.vipReq) { "Requires VIP ${asset.vipReq} to unlock." }
        require(profile.svipLevel >= asset.svipReq) { "Requires SVIP ${asset.svipReq} to unlock." }
        val cost = if (asset.isFree) 0L else asset.price.coerceAtLeast(0L)
        val useDiamonds = asset.currency == "DIAMONDS"
        val userRef = db.collection("users").document(uid)
        val safeAssetId = asset.assetId.ifBlank { asset.id }.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(48)
        val invRef = db.collection("user_inventory").document("${uid}_$safeAssetId")
        val nowMs = System.currentTimeMillis()
        val expiresMs = if (asset.validityDays > 0L) nowMs + asset.validityDays * 86_400_000L else 0L

        db.runTransaction { tx ->
            val snap = tx.get(userRef)
            val coins = snap.getLong("coins") ?: 0L
            val diamonds = snap.getLong("diamonds") ?: 0L
            if (useDiamonds) {
                if (diamonds < cost) throw IllegalStateException("Not enough Diamonds (need $cost).")
                tx.update(userRef, mapOf("diamonds" to (diamonds - cost), "updatedAt" to FieldValue.serverTimestamp()))
            } else {
                if (coins < cost) throw IllegalStateException("Not enough Coins (need $cost).")
                tx.update(userRef, mapOf("coins" to (coins - cost), "updatedAt" to FieldValue.serverTimestamp()))
            }
            tx.set(
                invRef,
                mapOf(
                    "userId" to uid,
                    "assetId" to safeAssetId,
                    "assetName" to asset.name.take(48),
                    "category" to asset.safeCategory.name,
                    "previewUrl" to asset.previewUrl.take(500),
                    "accentHex" to asset.accentHex,
                    "equipped" to false,
                    "acquiredAtMs" to nowMs,
                    "expiresAtMs" to expiresMs,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            val txRef = db.collection("transactions").document()
            tx.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "STORE_BUY",
                    "amount" to -cost,
                    "currency" to if (useDiamonds) "DIAMONDS" else "COINS",
                    "title" to asset.name.take(48),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
        }.await()
        writeAuditLog("BUY_ASSET", safeAssetId, "${asset.name} for $cost ${asset.currency}", profile.displayName)
        "${asset.name} added to My Inventory!"
    }

    suspend fun toggleEquipInventoryItem(profile: UserProfile, entry: InventoryEntry, equip: Boolean): Result<String> = runCatching {
        val uid = requireUid()
        if (equip && entry.isExpired()) throw IllegalStateException("This item has expired. Renew it in Store.")
        val docRef = db.collection("user_inventory").document(entry.id.ifBlank { "${uid}_${entry.assetId}" })
        docRef.update(mapOf("equipped" to equip, "updatedAt" to FieldValue.serverTimestamp())).await()

        val fieldToUpdate = when (entry.safeCategory) {
            StoreAssetCategory.ENTRY_EFFECTS -> "equippedEntryEffect"
            StoreAssetCategory.NAME_EFFECTS -> "equippedNameEffect"
            StoreAssetCategory.CHAT_BUBBLES -> "equippedChatBubble"
            else -> null
        }
        val equippedVal = if (equip) entry.assetName else ""
        if (fieldToUpdate != null) {
            db.collection("users").document(uid).update(
                mapOf(fieldToUpdate to equippedVal, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }
        db.collection("user_equipped_assets").document(uid).set(
            mapOf(
                "userId" to uid,
                entry.safeCategory.name.lowercase() to equippedVal,
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
            SetOptions.merge()
        ).await()
        if (equip) "Equipped ${entry.assetName}" else "Unequipped ${entry.assetName}"
    }

    // --- Memberships (VIP 1-10 & SVIP 1-10) ---
    fun observeMemberships(userId: String): Flow<List<MembershipRecord>> =
        db.collection("memberships")
            .whereEqualTo("userId", userId)
            .limit(10)
            .snapshots()
            .map { snap ->
                snap.toObjects(MembershipRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }

    suspend fun activateOrRenewMembership(profile: UserProfile, tier: VipTier): Result<String> = runCatching {
        val uid = requireUid()
        val nowMs = System.currentTimeMillis()
        val tierType = if (tier.isSvip) "SVIP" else "VIP"
        val currentExpiry = if (tier.isSvip) profile.svipExpiryMs else profile.vipExpiryMs
        val baseStart = if (currentExpiry > nowMs) currentExpiry else nowMs
        val newExpiry = baseStart + 30L * 86_400_000L
        val userRef = db.collection("users").document(uid)
        val membershipRef = db.collection("memberships").document("${uid}_$tierType")

        db.runTransaction { tx ->
            val snap = tx.get(userRef)
            val coins = snap.getLong("coins") ?: 0L
            if (coins < tier.coinCost) throw IllegalStateException("Need ${tier.coinCost} Coins (have $coins).")
            val userUpdates = mutableMapOf<String, Any>(
                "coins" to (coins - tier.coinCost),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (tier.isSvip) {
                userUpdates["svipLevel"] = tier.level.toLong()
                userUpdates["svipExpiryMs"] = newExpiry
            } else {
                userUpdates["vipLevel"] = tier.level.toLong()
                userUpdates["vipExpiryMs"] = newExpiry
            }
            tx.update(userRef, userUpdates)
            tx.set(
                membershipRef,
                mapOf(
                    "userId" to uid,
                    "tierType" to tierType,
                    "level" to tier.level.toLong(),
                    "startedAtMs" to nowMs,
                    "expiresAtMs" to newExpiry,
                    "autoRenew" to false,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            tx.set(
                userRef.collection("gifts").document(),
                mapOf(
                    "userId" to uid,
                    "roomId" to "vip_center",
                    "giftName" to tier.title.take(48),
                    "coinCost" to tier.coinCost,
                    "direction" to GiftDirection.VIP_BUY.name,
                    "counterpartyName" to "VIP Center",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            tx.set(
                db.collection("transactions").document(),
                mapOf(
                    "userId" to uid,
                    "type" to "VIP_BUY",
                    "amount" to -tier.coinCost,
                    "currency" to "COINS",
                    "title" to tier.title.take(48),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
        }.await()
        writeAuditLog("ACTIVATE_$tierType", "${tierType}_${tier.level}", "Activated ${tier.title} (30 days)", profile.displayName)
        "${tier.title} activated for 30 days!"
    }

    // --- Edit Profile (Full fields with validation) ---
    suspend fun updateFullProfile(
        displayName: String,
        bio: String,
        country: CountryOption,
        gender: String,
        profileBgKey: String,
        avatarUrl: String,
        frame: AvatarFrame,
        tag: ProfileTag,
        badge: ProfileBadge,
    ): Result<String> = runCatching {
        val uid = requireUid()
        val cleanName = displayName.trim().take(24)
        require(cleanName.length >= 3) { "Username must be at least 3 characters." }
        val updates = mutableMapOf<String, Any>(
            "displayName" to cleanName,
            "bio" to bio.trim().take(160),
            "country" to country.name.take(40),
            "countryFlag" to country.flag.take(16),
            "gender" to gender.trim().take(32),
            "profileBgKey" to profileBgKey.take(40),
            "activeFrame" to frame.name,
            "activeTag" to tag.name,
            "activeBadge" to badge.name,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (avatarUrl.isNotBlank() && avatarUrl.length <= 500) {
            updates["avatarUrl"] = avatarUrl.trim()
        }
        db.collection("users").document(uid).update(updates).await()
        writeAuditLog("EDIT_PROFILE", uid, "Updated profile ($cleanName, ${country.name})", cleanName)
        "Profile saved successfully!"
    }

    // --- Saved Wallet Payment Methods ---
    fun observePaymentMethods(userId: String): Flow<List<PaymentMethodItem>> =
        db.collection("wallets").document(userId).collection("payment_methods")
            .limit(20)
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentMethodItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }

    suspend fun addPaymentMethod(method: WithdrawalMethod, label: String, handle: String): Result<String> = runCatching {
        val uid = requireUid()
        val cleanHandle = handle.trim().take(80)
        require(cleanHandle.length >= 3) { "Enter a valid account / UPI handle." }
        val walletRef = db.collection("wallets").document(uid)
        walletRef.set(mapOf("userId" to uid, "updatedAt" to FieldValue.serverTimestamp()), SetOptions.merge()).await()
        walletRef.collection("payment_methods").document().set(
            mapOf(
                "userId" to uid,
                "methodType" to method.name,
                "label" to label.trim().ifBlank { method.label }.take(32),
                "accountHandle" to cleanHandle,
                "isDefault" to false,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Saved ${method.label} payment method."
    }

    suspend fun deletePaymentMethod(methodId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("wallets").document(uid).collection("payment_methods").document(methodId).delete().await()
    }

    // --- Family Module ---
    fun observeFamilies(): Flow<List<FamilyRecord>> =
        db.collection("families")
            .limit(50)
            .snapshots()
            .map { snap ->
                snap.toObjects(FamilyRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.contributionTotal }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }

    fun observeFamilyMembers(familyId: String): Flow<List<FamilyMemberRecord>> =
        db.collection("family_members")
            .whereEqualTo("familyId", familyId)
            .limit(100)
            .snapshots()
            .map { snap ->
                snap.toObjects(FamilyMemberRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<FamilyMemberRecord> { it.safeRole.rankOrder }.thenByDescending { it.contribution })
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }

    fun observeFamilyMessages(familyId: String): Flow<List<FamilyMessage>> =
        db.collection("family_messages")
            .whereEqualTo("familyId", familyId)
            .limit(80)
            .snapshots()
            .map { snap ->
                snap.toObjects(FamilyMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }

    suspend fun createFamily(profile: UserProfile, name: String, notice: String, logoEmoji: String): Result<String> = runCatching {
        val uid = requireUid()
        val cleanName = name.trim().take(40)
        require(cleanName.length >= 2) { "Family name must be at least 2 characters." }
        require(profile.familyId.isBlank()) { "Leave your current family before creating a new one." }
        val famRef = db.collection("families").document()
        val code = "FAM${(10000 + (System.currentTimeMillis() % 89999))}"
        val batch = db.batch()
        batch.set(
            famRef,
            mapOf(
                "familyCode" to code,
                "name" to cleanName,
                "notice" to notice.trim().ifBlank { "Welcome to $cleanName! Complete daily tasks together." }.take(160),
                "logoEmoji" to logoEmoji.ifBlank { "🐉" }.take(8),
                "leaderId" to uid,
                "leaderName" to profile.displayName.take(40),
                "level" to 1L,
                "contributionTotal" to 100L,
                "memberCount" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.set(
            db.collection("family_members").document("${famRef.id}_$uid"),
            mapOf(
                "familyId" to famRef.id,
                "userId" to uid,
                "displayName" to profile.displayName.take(40),
                "avatarUrl" to profile.avatarUrl.take(500),
                "role" to FamilyRole.LEADER.name,
                "contribution" to 100L,
                "joinedAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.update(
            db.collection("users").document(uid),
            mapOf("familyId" to famRef.id, "familyName" to cleanName, "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
        writeAuditLog("CREATE_FAMILY", famRef.id, "$cleanName ($code)", profile.displayName)
        "Family '$cleanName' created ($code)!"
    }

    suspend fun joinFamily(profile: UserProfile, family: FamilyRecord): Result<String> = runCatching {
        val uid = requireUid()
        require(profile.familyId.isBlank()) { "You are already in a family." }
        val batch = db.batch()
        batch.set(
            db.collection("family_members").document("${family.id}_$uid"),
            mapOf(
                "familyId" to family.id,
                "userId" to uid,
                "displayName" to profile.displayName.take(40),
                "avatarUrl" to profile.avatarUrl.take(500),
                "role" to FamilyRole.MEMBER.name,
                "contribution" to 0L,
                "joinedAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.update(
            db.collection("families").document(family.id),
            mapOf("memberCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.update(
            db.collection("users").document(uid),
            mapOf("familyId" to family.id, "familyName" to family.name.take(48), "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
        "Joined ${family.name}!"
    }

    suspend fun leaveFamily(profile: UserProfile): Result<String> = runCatching {
        val uid = requireUid()
        val famId = profile.familyId
        require(famId.isNotBlank()) { "Not in a family." }
        val batch = db.batch()
        batch.delete(db.collection("family_members").document("${famId}_$uid"))
        batch.update(
            db.collection("families").document(famId),
            mapOf("memberCount" to FieldValue.increment(-1L), "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.update(
            db.collection("users").document(uid),
            mapOf("familyId" to "", "familyName" to "", "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
        "Left family."
    }

    suspend fun updateFamilyNotice(familyId: String, notice: String): Result<String> = runCatching {
        requireUid()
        db.collection("families").document(familyId).update(
            mapOf("notice" to notice.trim().take(160), "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        "Family notice updated!"
    }

    suspend fun promoteFamilyMember(memberDocId: String, newRole: FamilyRole): Result<String> = runCatching {
        requireUid()
        db.collection("family_members").document(memberDocId).update("role", newRole.name).await()
        "Updated role to ${newRole.label}."
    }

    suspend fun sendFamilyMessage(familyId: String, senderName: String, role: FamilyRole, text: String): Result<Unit> = runCatching {
        val uid = requireUid()
        val clean = text.trim().take(240)
        require(clean.isNotEmpty()) { "Message cannot be empty." }
        db.collection("family_messages").document().set(
            mapOf(
                "familyId" to familyId,
                "senderId" to uid,
                "senderName" to senderName.take(40),
                "senderRole" to role.name,
                "text" to clean,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun contributeToFamily(profile: UserProfile, family: FamilyRecord, coinsAmount: Long): Result<String> = runCatching {
        val uid = requireUid()
        require(coinsAmount in 10L..50000L) { "Contribution must be 10–50,000 coins." }
        val userRef = db.collection("users").document(uid)
        val famRef = db.collection("families").document(family.id)
        val memRef = db.collection("family_members").document("${family.id}_$uid")
        val newTotal = family.contributionTotal + coinsAmount
        val newLevel = (1L + newTotal / 1000L).coerceAtMost(50L)

        db.runTransaction { tx ->
            val snap = tx.get(userRef)
            val coins = snap.getLong("coins") ?: 0L
            if (coins < coinsAmount) throw IllegalStateException("Not enough coins ($coins available).")
            tx.update(userRef, mapOf("coins" to (coins - coinsAmount), "xp" to FieldValue.increment(coinsAmount / 2), "updatedAt" to FieldValue.serverTimestamp()))
            tx.update(famRef, mapOf("contributionTotal" to newTotal, "level" to newLevel, "updatedAt" to FieldValue.serverTimestamp()))
            tx.update(memRef, mapOf("contribution" to FieldValue.increment(coinsAmount)))
            tx.set(
                db.collection("family_contributions").document(),
                mapOf(
                    "familyId" to family.id,
                    "userId" to uid,
                    "userName" to profile.displayName.take(40),
                    "coins" to coinsAmount,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
        }.await()
        "Contributed $coinsAmount coins to ${family.name}!"
    }

    suspend fun claimFamilyTaskReward(profile: UserProfile, family: FamilyRecord, task: FamilyTaskItem): Result<String> = runCatching {
        val uid = requireUid()
        val famRef = db.collection("families").document(family.id)
        val memRef = db.collection("family_members").document("${family.id}_$uid")
        val newTotal = family.contributionTotal + task.rewardContribution
        val batch = db.batch()
        batch.update(famRef, mapOf("contributionTotal" to newTotal, "level" to (1L + newTotal / 1000L).coerceAtMost(50L), "updatedAt" to FieldValue.serverTimestamp()))
        batch.update(memRef, mapOf("contribution" to FieldValue.increment(task.rewardContribution)))
        batch.update(db.collection("users").document(uid), mapOf("coins" to FieldValue.increment(task.coinReward.coerceAtMost(500L)), "updatedAt" to FieldValue.serverTimestamp()))
        batch.commit().await()
        "Claimed +${task.rewardContribution} Family Pts & +${task.coinReward} Coins!"
    }

    // --- CP Relationship Module (Only 1 active CP per user) ---
    fun observeCpRequests(userId: String): Flow<List<CpRequestRecord>> {
        val sentFlow = db.collection("cp_requests")
            .whereEqualTo("fromUserId", userId)
            .limit(30)
            .snapshots()
            .map { snap -> snap.toObjects(CpRequestRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }
        val receivedFlow = db.collection("cp_requests")
            .whereEqualTo("toUserId", userId)
            .limit(30)
            .snapshots()
            .map { snap -> snap.toObjects(CpRequestRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }
        return combine(sentFlow, receivedFlow) { sent, received ->
            (sent + received)
                .distinctBy { it.id }
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
    }

    fun observeCpRelationships(): Flow<List<CpRelationshipRecord>> =
        db.collection("cp_relationships")
            .limit(80)
            .snapshots()
            .map { snap ->
                snap.toObjects(CpRelationshipRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.coupleScore }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }

    suspend fun sendCpRequest(profile: UserProfile, target: UserProfile, message: String): Result<String> = runCatching {
        val uid = requireUid()
        require(target.userId != uid) { "You cannot send a CP request to yourself." }
        require(profile.cpPartnerId.isBlank()) { "Unbind your current CP before sending a new request." }
        require(target.cpPartnerId.isBlank()) { "${target.displayName} is already in a CP relationship." }
        db.collection("cp_requests").document().set(
            mapOf(
                "fromUserId" to uid,
                "fromUserName" to profile.displayName.take(40),
                "fromAvatarUrl" to profile.avatarUrl.take(500),
                "toUserId" to target.userId,
                "toUserName" to target.displayName.take(40),
                "message" to message.trim().ifBlank { "Will you be my Royal CP partner?" }.take(140),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "CP request sent to ${target.displayName}!"
    }

    suspend fun respondCpRequest(profile: UserProfile, request: CpRequestRecord, accept: Boolean): Result<String> = runCatching {
        val uid = requireUid()
        val reqRef = db.collection("cp_requests").document(request.id)
        if (!accept) {
            reqRef.update(mapOf("status" to "REJECTED", "updatedAt" to FieldValue.serverTimestamp())).await()
            return@runCatching "Rejected CP request."
        }
        require(profile.cpPartnerId.isBlank()) { "You already have an active CP relationship." }
        val batch = db.batch()
        batch.update(reqRef, mapOf("status" to "ACCEPTED", "updatedAt" to FieldValue.serverTimestamp()))
        val relRef = db.collection("cp_relationships").document()
        batch.set(
            relRef,
            mapOf(
                "userAId" to request.fromUserId,
                "userAName" to request.fromUserName.take(40),
                "userAAvatarUrl" to request.fromAvatarUrl.take(500),
                "userBId" to uid,
                "userBName" to profile.displayName.take(40),
                "userBAvatarUrl" to profile.avatarUrl.take(500),
                "status" to "ACTIVE",
                "coupleScore" to 100L,
                "coupleLevel" to 1L,
                "startedAtMs" to System.currentTimeMillis(),
                "unboundAtMs" to 0L,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.update(
            db.collection("users").document(uid),
            mapOf("cpPartnerId" to request.fromUserId, "cpPartnerName" to request.fromUserName.take(48), "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
        writeAuditLog("CP_ACCEPT", relRef.id, "${request.fromUserName} ♥ ${profile.displayName}", profile.displayName)
        "Congratulations! You are now CP with ${request.fromUserName}!"
    }

    suspend fun unbindCp(profile: UserProfile, rel: CpRelationshipRecord): Result<String> = runCatching {
        val uid = requireUid()
        val batch = db.batch()
        batch.update(
            db.collection("cp_relationships").document(rel.id),
            mapOf("status" to "UNBOUND", "unboundAtMs" to System.currentTimeMillis(), "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.update(
            db.collection("users").document(uid),
            mapOf("cpPartnerId" to "", "cpPartnerName" to "", "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
        writeAuditLog("CP_UNBIND", rel.id, "Unbound CP relationship", profile.displayName)
        "CP relationship unbound."
    }

    suspend fun sendCpGift(profile: UserProfile, rel: CpRelationshipRecord, costCoins: Long): Result<String> = runCatching {
        val uid = requireUid()
        val userRef = db.collection("users").document(uid)
        val relRef = db.collection("cp_relationships").document(rel.id)
        db.runTransaction { tx ->
            val snap = tx.get(userRef)
            val coins = snap.getLong("coins") ?: 0L
            if (coins < costCoins) throw IllegalStateException("Need $costCoins Coins for CP gift.")
            val newScore = rel.coupleScore + costCoins
            tx.update(userRef, mapOf("coins" to (coins - costCoins), "giftsSent" to FieldValue.increment(costCoins), "updatedAt" to FieldValue.serverTimestamp()))
            tx.update(relRef, mapOf("coupleScore" to newScore, "coupleLevel" to (1L + newScore / 500L).coerceAtMost(50L), "updatedAt" to FieldValue.serverTimestamp()))
        }.await()
        "Sent Royal Couple Gift (+$costCoins Couple Pts)!"
    }
}
