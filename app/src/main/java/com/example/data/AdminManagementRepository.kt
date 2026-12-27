package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class SharedMusicTrack(
    @DocumentId val id: String = "",
    val title: String = "",
    val artist: String = "",
    val streamUrl: String = "",
    val category: String = "Party",
    val addedBy: String = "",
    val addedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

class AdminManagementRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first.")

    // --- Shared Online Music Library (Firestore) ---
    fun observeSharedMusicLibrary(): Flow<List<SharedMusicTrack>> =
        db.collection("music_library")
            .limit(100)
            .snapshots()
            .map { snap ->
                snap.toObjects(SharedMusicTrack::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun addSharedMusicTrack(
        title: String,
        artist: String,
        streamUrl: String,
        category: String,
        addedByName: String,
    ): Result<String> = runCatching {
        val uid = requireUid()
        val cleanTitle = title.trim().take(80)
        val cleanUrl = streamUrl.trim()
        require(cleanTitle.length >= 2) { "Enter a song title." }
        require(cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) {
            "Enter a valid https:// direct MP3/M4A/AAC audio link."
        }
        db.collection("music_library").document().set(
            mapOf(
                "title" to cleanTitle,
                "artist" to artist.trim().ifBlank { "AS Star Fire" }.take(50),
                "streamUrl" to cleanUrl.take(500),
                "category" to category.trim().ifBlank { "Party" }.take(24),
                "addedBy" to uid,
                "addedByName" to addedByName.trim().ifBlank { "Admin" }.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Added '$cleanTitle' to shared app music!"
    }

    suspend fun deleteSharedMusicTrack(trackId: String): Result<String> = runCatching {
        requireUid()
        db.collection("music_library").document(trackId).delete().await()
        "Removed track from shared music."
    }

    // --- Admin Global Manager Network ---
    fun observeAllManagerMembers(): Flow<List<ManagerMember>> =
        db.collection("manager_network")
            .limit(200)
            .snapshots()
            .map { snap ->
                snap.toObjects(ManagerMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun promoteUserToManagerNetwork(
        user: UserProfile,
        role: ManagerRole,
        region: String,
        targetCoins: Long,
    ): Result<String> = runCatching {
        val adminUid = requireUid()
        val targetUid = user.id.ifBlank { user.userId }
        val docId = "${role.name.lowercase()}_$targetUid"
        val cleanCode = user.displayId.trim().take(16).ifBlank { (1000..9999).random().toString() }
        db.collection("manager_network").document(docId).set(
            mapOf(
                "ownerId" to adminUid,
                "linkedUserId" to targetUid,
                "memberCode" to cleanCode,
                "name" to user.displayName.take(40).ifBlank { "User" },
                "role" to role.name,
                "parentId" to ManagementHierarchy.OFFICIAL_ROOT_ID,
                "region" to region.trim().ifBlank { user.country.ifBlank { "India" } }.take(40),
                "targetCoins" to targetCoins.coerceIn(0L, 100000000L),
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
        if (targetUid.isNotBlank() && targetUid != adminUid) {
            grantRoleBadges(targetUid = targetUid, tag = role.name, badge = role.name)
        }
        "Assigned ${user.displayName} as ${role.label}!"
    }

    private suspend fun grantRoleBadges(targetUid: String, tag: String, badge: String) {
        if (targetUid.isBlank()) return
        runCatching {
            db.collection("users").document(targetUid).update(
                mapOf(
                    "activeTag" to tag.take(24),
                    "activeBadge" to badge.take(24),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    // --- Admin User Management ---
    suspend fun updateUserByAdmin(
        userId: String,
        displayName: String,
        bio: String,
        coins: Long,
        vipLevel: Int,
        svipLevel: Int,
    ): Result<String> = runCatching {
        requireUid()
        val cleanName = displayName.trim().take(40)
        require(cleanName.isNotEmpty()) { "Name cannot be empty." }
        db.collection("users").document(userId).update(
            mapOf(
                "displayName" to cleanName,
                "bio" to bio.trim().take(160),
                "coins" to coins.coerceIn(0L, 10_000_000_000L),
                "vipLevel" to vipLevel.coerceIn(0, 10).toLong(),
                "svipLevel" to svipLevel.coerceIn(0, 10).toLong(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Updated $cleanName's account!"
    }

    // --- Admin Room Management ---
    suspend fun adminCloseRoom(roomId: String): Result<String> = runCatching {
        requireUid()
        db.collection("rooms").document(roomId).update(
            mapOf("status" to "ENDED", "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        "Room closed live."
    }

    // --- Admin Global Finance Desks (Top-Ups, Withdrawals, Resellers) ---
    fun observeAllResellers(): Flow<List<ResellerListing>> =
        db.collection("resellers")
            .limit(100)
            .snapshots()
            .map { snap ->
                snap.toObjects(ResellerListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun updateResellerStatus(resellerId: String, status: String): Result<String> = runCatching {
        val adminUid = requireUid()
        val ref = db.collection("resellers").document(resellerId)
        val ownerId = if (status == "VERIFIED") {
            runCatching { ref.get().await().getString("ownerId").orEmpty() }.getOrDefault("")
        } else ""
        ref.update(
            mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        if (status == "VERIFIED" && ownerId.isNotBlank() && ownerId != adminUid) {
            grantRoleBadges(targetUid = ownerId, tag = "COIN_SELLER", badge = "COIN_SELLER")
        }
        "Reseller marked as $status."
    }

    suspend fun deleteReseller(resellerId: String): Result<String> = runCatching {
        requireUid()
        db.collection("resellers").document(resellerId).delete().await()
        "Reseller removed."
    }

    suspend fun saveCoinDealer(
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
        status: String = "VERIFIED",
    ): Result<String> = runCatching {
        val adminUid = requireUid()
        val cleanName = name.trim().take(40)
        val cleanWa = whatsappNumber.trim().take(32)
        require(cleanName.length >= 2) { "Enter dealer name." }
        require(cleanWa.length >= 6) { "Enter a valid WhatsApp number." }
        val docRef = if (existingId.isNotBlank()) {
            db.collection("resellers").document(existingId)
        } else {
            db.collection("resellers").document()
        }
        val safeMethods = paymentMethods.map { it.uppercase() }.distinct().ifEmpty { listOf("UPI", "BANK", "GPAY") }
        val payload = buildMap<String, Any> {
            put("ownerId", adminUid)
            put("name", cleanName)
            put("region", region.trim().ifBlank { "India" }.take(40))
            put("countryFlag", countryFlag.trim().ifBlank { "🇮🇳" }.take(8))
            put("contactType", ResellerContactType.WHATSAPP.name)
            put("contactHandle", cleanWa)
            put("whatsappNumber", cleanWa)
            if (upiId.isNotBlank()) put("upiId", upiId.trim().take(80))
            put("languages", "Hindi, English")
            put("currencies", currencies.trim().ifBlank { "INR, USDT" }.take(40))
            put("paymentMethods", safeMethods)
            put("ordersLast3Days", ordersLast3Days.coerceAtLeast(0L))
            put("totalSoldLabel", totalSoldLabel.trim().ifBlank { "0+ coins" }.take(40))
            put("welcomeMessage", welcomeMessage.trim().ifBlank { "Welcome to my coin shop!" }.take(200))
            if (rateNote.isNotBlank()) put("rateNote", rateNote.trim().take(160))
            if (dealerCode.isNotBlank()) put("dealerCode", dealerCode.trim().take(16))
            put("isOfficial", isOfficial)
            put("minPackCoins", 500L)
            put("status", status)
            put("updatedAt", FieldValue.serverTimestamp())
            if (existingId.isBlank()) {
                put("createdAt", FieldValue.serverTimestamp())
            }
        }
        if (existingId.isBlank()) {
            docRef.set(payload).await()
        } else {
            docRef.update(payload).await()
        }
        if (existingId.isBlank()) "Added official Coin Dealer $cleanName!" else "Updated $cleanName!"
    }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> =
        db.collectionGroup("withdrawals")
            .limit(100)
            .snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun updateWithdrawalStatus(
        userId: String,
        withdrawalId: String,
        status: String,
        refundDiamonds: Long = 0L,
    ): Result<String> = runCatching {
        requireUid()
        val reqRef = db.collection("users").document(userId).collection("withdrawals").document(withdrawalId)
        val batch = db.batch()
        batch.update(reqRef, "status", status)
        if (status == "REJECTED" && refundDiamonds > 0L) {
            batch.update(
                db.collection("users").document(userId),
                mapOf("diamonds" to FieldValue.increment(refundDiamonds), "updatedAt" to FieldValue.serverTimestamp())
            )
        }
        batch.commit().await()
        "Withdrawal marked $status."
    }

    fun observeAllTopUps(): Flow<List<TopUpRequest>> =
        db.collectionGroup("topups")
            .limit(100)
            .snapshots()
            .map { snap ->
                snap.toObjects(TopUpRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun approveTopUp(req: TopUpRequest): Result<String> = runCatching {
        requireUid()
        val reqRef = db.collection("users").document(req.userId).collection("topups").document(req.id)
        val userRef = db.collection("users").document(req.userId)
        val totalCoins = (req.coinsAmount + req.bonusCoins).coerceAtLeast(0L)
        val batch = db.batch()
        batch.update(reqRef, "status", "APPROVED")
        batch.update(
            userRef,
            mapOf("coins" to FieldValue.increment(totalCoins), "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
        "Approved +$totalCoins coins for user!"
    }

    suspend fun rejectTopUp(req: TopUpRequest): Result<String> = runCatching {
        requireUid()
        db.collection("users").document(req.userId).collection("topups").document(req.id)
            .update("status", "REJECTED").await()
        "Top-up request rejected."
    }

    suspend fun adminDeleteMoment(momentId: String): Result<String> = runCatching {
        requireUid()
        db.collection("moments").document(momentId).delete().await()
        "Moment removed."
    }
}
