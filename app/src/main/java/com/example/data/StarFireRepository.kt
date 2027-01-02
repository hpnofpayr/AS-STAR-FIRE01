package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StarFireRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before continuing.")

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // --- Profile ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .catch { error ->
                logIfActiveFirestoreError(error, OperationType.GET, "users/$userId", userId)
                throw error
            }

    fun observeLeaderboardProfiles(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").limit(50).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, "users", uid)
                    throw error
                }
        )
    }

    fun observeGiftHistory(userId: String): Flow<List<GiftTransaction>> =
        db.collection("users").document(userId).collection("gifts")
            .limit(40).snapshots()
            .map { snapshot ->
                snapshot.toObjects(GiftTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveFirestoreError(error, OperationType.LIST, "users/$userId/gifts", userId)
                throw error
            }

    suspend fun ensureUserProfile(
        displayName: String,
        avatarUrl: String,
        localDeviceId: String,
        sessionValidUntilMs: Long,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val emailLower = auth.currentUser?.email?.trim()?.lowercase().orEmpty()
        val isVerifiedEmail = auth.currentUser?.isEmailVerified == true
        val isOwnerEmail = isVerifiedEmail &&
            (emailLower == "asfsocialdreamhubpvtltd@gmail.com" || emailLower == "hpnofpayr@gmail.com")
        val ownerReservedId = 100001L
        val firstRegularId = 100002L
        val docRef = db.collection("users").document(uid)
        val counterRef = db.collection("counters").document("user_id")
        return try {
            db.runTransaction { tx ->
                val userSnap = tx.get(docRef)
                val existingNumericId = userSnap.getLong("numericId") ?: 0L
                val needsOwnerLock = isOwnerEmail && existingNumericId != ownerReservedId
                val needsNewId = !userSnap.exists() || existingNumericId < firstRegularId
                val assignedId: Long = when {
                    isOwnerEmail -> {
                        val counterSnap = tx.get(counterRef)
                        val curNext = if (counterSnap.exists()) {
                            (counterSnap.getLong("nextId") ?: firstRegularId).coerceAtLeast(firstRegularId)
                        } else {
                            firstRegularId
                        }
                        if (!counterSnap.exists()) {
                            tx.set(counterRef, mapOf("nextId" to firstRegularId))
                        } else if (curNext < firstRegularId) {
                            tx.update(counterRef, "nextId", firstRegularId)
                        }
                        ownerReservedId
                    }
                    needsNewId -> {
                        val counterSnap = tx.get(counterRef)
                        val nextAvailable = if (counterSnap.exists()) {
                            (counterSnap.getLong("nextId") ?: firstRegularId).coerceAtLeast(firstRegularId)
                        } else {
                            firstRegularId
                        }
                        if (counterSnap.exists()) {
                            tx.update(counterRef, "nextId", nextAvailable + 1L)
                        } else {
                            tx.set(counterRef, mapOf("nextId" to (nextAvailable + 1L)))
                        }
                        nextAvailable
                    }
                    else -> existingNumericId
                }

                if (!userSnap.exists()) {
                    val safeName = displayName.trim().ifBlank { "Star Fire User" }.take(40)
                    val payload = buildMap<String, Any> {
                        put("userId", uid)
                        put("displayName", safeName)
                        if (avatarUrl.isNotBlank()) put("avatarUrl", avatarUrl.take(500))
                        put("bio", "Ready to light up the party on AS Star Fire!")
                        put("activeFrame", AvatarFrame.FLAME.name)
                        put("activeTag", if (isOwnerEmail) "OFFICIAL" else ProfileTag.HOST.name)
                        put("activeBadge", if (isOwnerEmail) "OFFICIAL" else ProfileBadge.MIC_PRO.name)
                        put("activeRoomTheme", RoomThemeKey.LION_KING.name)
                        put("vipLevel", 0L)
                        put("svipLevel", 0L)
                        put("ownedItems", emptyList<String>())
                        put("coins", 1500L)
                        put("diamonds", 0L)
                        put("numericId", assignedId)
                        put("activeDeviceId", localDeviceId.take(80))
                        put("sessionValidUntilMs", sessionValidUntilMs)
                        put("giftsSent", 0L)
                        put("giftsReceived", 0L)
                        put("xp", 0L)
                        put("level", 1L)
                        put("roomsHosted", 0L)
                        put("gamesWon", 0L)
                        put("createdAt", FieldValue.serverTimestamp())
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                    tx.set(docRef, payload)
                } else {
                    val updates = buildMap<String, Any> {
                        if (needsOwnerLock || existingNumericId < ownerReservedId) put("numericId", assignedId)
                        put("activeDeviceId", localDeviceId.take(80))
                        put("sessionValidUntilMs", sessionValidUntilMs)
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                    tx.update(docRef, updates)
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (txError: Exception) {
            // Fallback without counter doc so transient contention never locks the user out of the app.
            try {
                val userSnap = docRef.get().await()
                if (!userSnap.exists()) {
                    val safeName = displayName.trim().ifBlank { "Star Fire User" }.take(40)
                    val fallbackPayload = buildMap<String, Any> {
                        put("userId", uid)
                        put("displayName", safeName)
                        if (avatarUrl.isNotBlank()) put("avatarUrl", avatarUrl.take(500))
                        put("bio", "Ready to light up the party on AS Star Fire!")
                        put("activeFrame", AvatarFrame.FLAME.name)
                        put("activeTag", if (isOwnerEmail) "OFFICIAL" else ProfileTag.HOST.name)
                        put("activeBadge", if (isOwnerEmail) "OFFICIAL" else ProfileBadge.MIC_PRO.name)
                        put("activeRoomTheme", RoomThemeKey.LION_KING.name)
                        put("vipLevel", 0L)
                        put("svipLevel", 0L)
                        put("ownedItems", emptyList<String>())
                        put("coins", 1500L)
                        put("diamonds", 0L)
                        put("numericId", if (isOwnerEmail) ownerReservedId else firstRegularId)
                        put("activeDeviceId", localDeviceId.take(80))
                        put("sessionValidUntilMs", sessionValidUntilMs)
                        put("giftsSent", 0L)
                        put("giftsReceived", 0L)
                        put("xp", 0L)
                        put("level", 1L)
                        put("roomsHosted", 0L)
                        put("gamesWon", 0L)
                        put("createdAt", FieldValue.serverTimestamp())
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                    docRef.set(fallbackPayload).await()
                } else {
                    val updates = buildMap<String, Any> {
                        val existingNumericId = userSnap.getLong("numericId") ?: 0L
                        if (isOwnerEmail && existingNumericId != ownerReservedId) put("numericId", ownerReservedId)
                        put("activeDeviceId", localDeviceId.take(80))
                        put("sessionValidUntilMs", sessionValidUntilMs)
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                    docRef.update(updates).await()
                }
                Result.success(Unit)
            } catch (ce: CancellationException) {
                throw ce
            } catch (fallbackError: Exception) {
                handleFirestoreError(txError, OperationType.WRITE, docRef.path)
                handleFirestoreError(fallbackError, OperationType.WRITE, docRef.path)
                Result.failure(fallbackError)
            }
        }
    }

    suspend fun updateProfile(displayName: String, bio: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = displayName.trim().take(40)
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Display name cannot be empty"))
        val docRef = db.collection("users").document(uid)
        return try {
            docRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "bio" to bio.trim().take(160),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateActiveFrame(frame: AvatarFrame): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid)
        return try {
            docRef.update(
                mapOf("activeFrame" to frame.name, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyBonus(currentProfile: UserProfile): Result<Long> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val today = todayKey()
        if (currentProfile.lastDailyClaimDay == today) {
            return Result.failure(IllegalStateException("Daily bonus already claimed today!"))
        }
        val bonus = currentProfile.dailyBonusCoins
        val newXp = currentProfile.xp + 50L
        val userRef = db.collection("users").document(uid)
        val logRef = userRef.collection("gifts").document()
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to (currentProfile.coins + bonus),
                    "xp" to newXp,
                    "level" to maxOf(currentProfile.level, calculateLevel(newXp).toLong()),
                    "lastDailyClaimDay" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "roomId" to "daily_bonus",
                    "giftName" to "Daily Check-In",
                    "coinCost" to bonus,
                    "direction" to GiftDirection.BONUS.name,
                    "counterpartyName" to today,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(bonus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    // --- Store, VIP/SVIP, Wallet, Exchange & Withdrawals ---
    fun observeWithdrawals(userId: String): Flow<List<WithdrawalRequest>> =
        db.collection("users").document(userId).collection("withdrawals")
            .limit(30).snapshots()
            .map { snapshot ->
                snapshot.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveFirestoreError(error, OperationType.LIST, "users/$userId/withdrawals", userId)
                throw error
            }

    suspend fun equipProfileField(field: String, value: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid)
        return try {
            docRef.update(mapOf(field to value, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun purchaseOrEquipStoreItem(
        profile: UserProfile,
        itemId: String,
        label: String,
        coinCost: Long,
        equipField: String,
        equipValue: String,
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val alreadyOwned = coinCost <= 0L || profile.ownedItems.contains(itemId)
        val userRef = db.collection("users").document(uid)
        return try {
            if (alreadyOwned) {
                userRef.update(
                    mapOf(equipField to equipValue, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
                Result.success(false)
            } else {
                if (profile.coins < coinCost) {
                    return Result.failure(IllegalStateException("Need $coinCost Star Coins to unlock $label!"))
                }
                val logRef = userRef.collection("gifts").document()
                val nextOwned = (profile.ownedItems + itemId).distinct()
                val batch = db.batch()
                batch.update(
                    userRef,
                    mapOf(
                        "coins" to (profile.coins - coinCost),
                        "ownedItems" to nextOwned,
                        equipField to equipValue,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    logRef,
                    mapOf(
                        "userId" to uid,
                        "roomId" to "store",
                        "giftName" to label.take(48),
                        "coinCost" to coinCost,
                        "direction" to GiftDirection.STORE_BUY.name,
                        "counterpartyName" to "Store Unlock",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun activateVipTier(profile: UserProfile, tier: VipTier): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val currentLevel = if (tier.isSvip) profile.svipLevel else profile.vipLevel
        if (currentLevel >= tier.level) {
            return Result.failure(IllegalStateException("You already unlocked ${tier.title}!"))
        }
        if (profile.coins < tier.coinCost) {
            return Result.failure(IllegalStateException("Need ${tier.coinCost} Star Coins for ${tier.title}!"))
        }
        val userRef = db.collection("users").document(uid)
        val logRef = userRef.collection("gifts").document()
        val field = if (tier.isSvip) "svipLevel" else "vipLevel"
        return try {
            val batch = db.batch()
            val newXp = profile.xp + if (tier.isSvip) 250L else 120L
            batch.update(
                userRef,
                mapOf(
                    "coins" to (profile.coins - tier.coinCost),
                    field to tier.level.toLong(),
                    "xp" to newXp,
                    "level" to maxOf(profile.level, calculateLevel(newXp).toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "roomId" to "vip_club",
                    "giftName" to tier.title.take(48),
                    "coinCost" to tier.coinCost,
                    "direction" to GiftDirection.VIP_BUY.name,
                    "counterpartyName" to if (tier.isSvip) "SVIP Upgrade" else "VIP Upgrade",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun exchangeDiamondsToCoins(profile: UserProfile, pkg: ExchangePackage): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (profile.diamonds < pkg.diamondsCost) {
            return Result.failure(IllegalStateException("Not enough Diamonds! Receive gifts in rooms to earn Diamonds."))
        }
        val userRef = db.collection("users").document(uid)
        val logRef = userRef.collection("gifts").document()
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "diamonds" to (profile.diamonds - pkg.diamondsCost),
                    "coins" to (profile.coins + pkg.coinsReward),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "roomId" to "exchange",
                    "giftName" to "Exchange ${pkg.diamondsCost} Diamonds",
                    "coinCost" to pkg.coinsReward,
                    "direction" to GiftDirection.EXCHANGE_IN.name,
                    "counterpartyName" to "+${pkg.coinsReward} Coins",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawalRequest(
        profile: UserProfile,
        diamondsAmount: Long,
        method: WithdrawalMethod,
        accountHandle: String,
        dealerId: String = "",
        dealerName: String = "",
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanHandle = accountHandle.trim().take(80)
        if (diamondsAmount < 100_000L) {
            return Result.failure(IllegalStateException("Minimum withdrawal request is 100,000 Diamonds (₹34 · 2.5L = \$1 = ₹85)."))
        }
        if (cleanHandle.length < 3) {
            return Result.failure(IllegalStateException("Please enter a valid ${method.label}."))
        }
        if (profile.diamonds < diamondsAmount) {
            return Result.failure(IllegalStateException("Not enough Diamonds for this withdrawal request."))
        }
        val estimatedInr = estimateWithdrawalInr(diamondsAmount).coerceAtLeast(10L)
        val userRef = db.collection("users").document(uid)
        val reqRef = userRef.collection("withdrawals").document()
        val logRef = userRef.collection("gifts").document()
        return try {
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("diamondsAmount", diamondsAmount)
                put("estimatedInr", estimatedInr)
                put("method", method.name)
                put("accountHandle", cleanHandle)
                if (dealerId.isNotBlank()) put("dealerId", dealerId.take(128))
                if (dealerName.isNotBlank()) put("dealerName", dealerName.take(40))
                put("status", "PENDING")
                put("createdAt", FieldValue.serverTimestamp())
            }
            val who = if (dealerName.isNotBlank()) dealerName.take(18) else method.label
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "diamonds" to (profile.diamonds - diamondsAmount),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(reqRef, payload)
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "roomId" to "withdrawals",
                    "giftName" to "Withdrawal ($who)".take(48),
                    "coinCost" to diamondsAmount,
                    "direction" to GiftDirection.WITHDRAW_REQ.name,
                    "counterpartyName" to "Est. ₹$estimatedInr · Pending".take(40),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, reqRef.path)
            Result.failure(e)
        }
    }

    suspend fun cancelWithdrawalRequest(req: WithdrawalRequest): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (req.id.isBlank() || req.status != "PENDING") {
            return Result.failure(IllegalStateException("Only pending withdrawals can be cancelled."))
        }
        val userRef = db.collection("users").document(uid)
        val reqRef = userRef.collection("withdrawals").document(req.id)
        return try {
            db.runTransaction { tx ->
                val snap = tx.get(reqRef)
                val currentStatus = snap.getString("status") ?: ""
                if (currentStatus != "PENDING") {
                    throw IllegalStateException("This withdrawal is no longer pending.")
                }
                val refundDiamonds = snap.getLong("diamondsAmount") ?: req.diamondsAmount
                val userSnap = tx.get(userRef)
                val curDiamonds = userSnap.getLong("diamonds") ?: 0L
                tx.update(reqRef, mapOf("status" to "CANCELLED"))
                tx.update(
                    userRef,
                    mapOf(
                        "diamonds" to (curDiamonds + refundDiamonds),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, reqRef.path)
            Result.failure(e)
        }
    }

    // --- Coin Top-Up Requests ---
    fun observeTopUps(userId: String): Flow<List<TopUpRequest>> =
        db.collection("users").document(userId).collection("topups")
            .limit(30).snapshots()
            .map { snapshot ->
                snapshot.toObjects(TopUpRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveFirestoreError(error, OperationType.LIST, "users/$userId/topups", userId)
                throw error
            }

    suspend fun submitTopUpRequest(
        pkg: TopUpPackage,
        method: TopUpMethod,
        referenceNote: String,
        dealerId: String = "",
        dealerName: String = "",
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanNote = referenceNote.trim().take(80)
        val userRef = db.collection("users").document(uid)
        val reqRef = userRef.collection("topups").document()
        val logRef = userRef.collection("gifts").document()
        return try {
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("coinsAmount", pkg.coinsAmount)
                put("bonusCoins", pkg.bonusCoins)
                put("priceInr", pkg.priceInr)
                put("priceDisplay", pkg.priceDisplay.take(24))
                put("currency", pkg.currency.take(8))
                put("method", method.name)
                if (cleanNote.isNotBlank()) put("referenceNote", cleanNote)
                if (dealerId.isNotBlank()) put("dealerId", dealerId.take(128))
                if (dealerName.isNotBlank()) put("dealerName", dealerName.take(40))
                put("status", "PENDING")
                put("createdAt", FieldValue.serverTimestamp())
            }
            val batch = db.batch()
            batch.set(reqRef, payload)
            val who = if (dealerName.isNotBlank()) dealerName.take(18) else method.label
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "roomId" to "topups",
                    "giftName" to "Top-Up ${pkg.coinsAmount}c".take(48),
                    "coinCost" to pkg.coinsAmount,
                    "direction" to GiftDirection.TOPUP_REQ.name,
                    "counterpartyName" to "${pkg.priceDisplay} · $who".take(40),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, reqRef.path)
            Result.failure(e)
        }
    }

    // --- Real-Time In-App Coin Seller Chat ---
    fun observeDealerChat(dealerId: String, threadUserId: String): Flow<List<DealerChatMessage>> =
        db.collection("dealer_chats").document(dealerId).collection("messages")
            .whereEqualTo("threadUserId", threadUserId)
            .limit(80)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(DealerChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }

    suspend fun sendDealerChatMessage(
        dealerId: String,
        threadUserId: String,
        senderName: String,
        text: String,
        msgType: String = "TEXT",
        isFromDealer: Boolean = false,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(280)
        if (cleanText.isEmpty() || dealerId.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter a message."))
        }
        val msgRef = db.collection("dealer_chats").document(dealerId).collection("messages").document()
        return try {
            msgRef.set(
                mapOf(
                    "dealerId" to dealerId,
                    "threadUserId" to threadUserId,
                    "senderId" to uid,
                    "senderName" to senderName.trim().ifBlank { "User" }.take(40),
                    "isFromDealer" to isFromDealer,
                    "msgType" to msgType.take(20),
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    // --- Official Resellers Directory & Applications ---
    fun observeVerifiedResellers(): Flow<List<ResellerListing>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("resellers")
                .whereEqualTo("status", "VERIFIED")
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ResellerListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, "resellers", uid)
                    throw error
                }
        )
    }

    fun observeMyResellerApplications(userId: String): Flow<List<ResellerListing>> =
        db.collection("resellers")
            .whereEqualTo("ownerId", userId)
            .limit(20)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ResellerListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveFirestoreError(error, OperationType.LIST, "resellers", userId)
                throw error
            }

    suspend fun submitResellerApplication(
        name: String,
        region: String,
        contactType: ResellerContactType,
        contactHandle: String,
        languages: String,
        minPackCoins: Long,
        note: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = name.trim().take(40)
        val cleanRegion = region.trim().take(40)
        val cleanHandle = contactHandle.trim().take(60)
        val cleanLang = languages.trim().take(60)
        val cleanNote = note.trim().take(160)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Enter reseller or agency name."))
        if (cleanRegion.length < 2) return Result.failure(IllegalArgumentException("Enter your city or country."))
        if (cleanHandle.length < 3) return Result.failure(IllegalArgumentException("Enter a valid ${contactType.label} handle."))
        val safeMin = minPackCoins.coerceIn(100L, 100000L)
        val docRef = db.collection("resellers").document()
        return try {
            val payload = buildMap<String, Any> {
                put("ownerId", uid)
                put("name", cleanName)
                put("region", cleanRegion)
                put("contactType", contactType.name)
                put("contactHandle", cleanHandle)
                if (cleanLang.isNotBlank()) put("languages", cleanLang)
                put("minPackCoins", safeMin)
                if (cleanNote.isNotBlank()) put("note", cleanNote)
                put("status", "PENDING")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteResellerApplication(resellerId: String): Result<Unit> {
        val docRef = db.collection("resellers").document(resellerId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Social Moments Feed ---
    fun observeMoments(): Flow<List<MomentPost>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("moments")
                .whereEqualTo("visibility", "PUBLIC")
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MomentPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, "moments", uid)
                    throw error
                }
        )
    }

    suspend fun createMoment(profile: UserProfile, text: String, moodTag: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(280)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Write something before posting!"))
        val postRef = db.collection("moments").document()
        return try {
            val payload = buildMap<String, Any> {
                put("authorId", uid)
                put("authorName", profile.displayName.take(40))
                if (profile.avatarUrl.isNotBlank()) put("authorAvatarUrl", profile.avatarUrl.take(500))
                put("authorLevel", profile.safeLevel.toLong())
                put("authorFrame", profile.safeFrame.name)
                put("text", cleanText)
                put("moodTag", moodTag.take(24).ifBlank { "Party" })
                put("likeCount", 0L)
                put("likedBy", emptyList<String>())
                put("visibility", "PUBLIC")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            postRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, postRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikeMoment(post: MomentPost): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("moments").document(post.id)
        return try {
            val alreadyLiked = post.likedBy.contains(uid)
            val updatedList = if (alreadyLiked) {
                post.likedBy.filter { it != uid }
            } else {
                (post.likedBy + uid).distinct().take(200)
            }
            docRef.update(
                mapOf(
                    "likedBy" to updatedList,
                    "likeCount" to updatedList.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteMoment(momentId: String): Result<Unit> {
        val docRef = db.collection("moments").document(momentId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Party Rooms ---
    fun observeLiveRooms(): Flow<List<PartyRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms")
                .whereEqualTo("status", "LIVE")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PartyRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalGiftValue * 10L + it.activeCount }
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, "rooms", uid)
                    throw error
                }
        )
    }

    fun observeRoom(roomId: String): Flow<PartyRoom?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(PartyRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.GET, "rooms/$roomId", uid)
                    throw error
                }
        )
    }

    fun observeRoomSeats(roomId: String): Flow<List<RoomSeat>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("seats")
                .whereEqualTo("roomId", roomId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RoomSeat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.seatIndex }
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, "rooms/$roomId/seats", uid)
                    throw error
                }
        )
    }

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("messages")
                .whereEqualTo("roomId", roomId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RoomMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                        .takeLast(80)
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, "rooms/$roomId/messages", uid)
                    throw error
                }
        )
    }

    /**
     * Checks if the current user already owns a room (LIVE or ENDED).
     * Non-admin hosts are strictly limited to ONE room ever — ended rooms are reactivated automatically.
     */
    suspend fun findAndReactivateMyRoom(): String? {
        val uid = auth.currentUser?.uid ?: return null
        val snap = runCatching {
            db.collection("rooms")
                .whereEqualTo("hostId", uid)
                .limit(1)
                .get()
                .await()
        }.getOrNull() ?: return null
        val doc = snap.documents.firstOrNull() ?: return null
        if (doc.getString("status") != "LIVE") {
            runCatching {
                doc.reference.update(
                    mapOf(
                        "status" to "LIVE",
                        "activeCount" to 1L,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }
        return doc.id
    }

    fun observeRoomRankFrames(): Flow<RoomRankFramesConfig> =
        db.collection("room_settings")
            .document("rank_frames")
            .snapshots()
            .map { snap -> snap.toObject(RoomRankFramesConfig::class.java) ?: RoomRankFramesConfig() }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(RoomRankFramesConfig())
            }

    suspend fun saveRoomRankFrames(top1Url: String, top2Url: String, top3Url: String): Result<String> = runCatching {
        auth.currentUser?.uid ?: error("Not signed in")
        db.collection("room_settings")
            .document("rank_frames")
            .set(
                mapOf(
                    "top1FrameUrl" to top1Url.trim().take(500),
                    "top2FrameUrl" to top2Url.trim().take(500),
                    "top3FrameUrl" to top3Url.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            .await()
        "Top 1/2/3 room frames updated live!"
    }

    suspend fun createRoom(
        title: String,
        category: RoomCategory,
        themeKey: RoomThemeKey,
        announcement: String,
        hostProfile: UserProfile,
        isAdmin: Boolean = false,
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanTitle = title.trim().take(60)
        if (cleanTitle.length < 2) return Result.failure(IllegalArgumentException("Room title must be at least 2 characters"))
        val cleanAnnouncement = announcement.trim().take(160)
        // One Host = One Room Ever (multiple rooms allowed ONLY for Super Admin)
        if (!isAdmin) {
            val existingId = findAndReactivateMyRoom()
            if (!existingId.isNullOrBlank()) {
                return Result.success(existingId)
            }
        }
        val roomRef = db.collection("rooms").document()
        val roomId = roomRef.id
        return try {
            val batch = db.batch()
            val roomPayload = buildMap<String, Any> {
                put("hostId", uid)
                put("hostName", hostProfile.displayName.take(40))
                if (hostProfile.avatarUrl.isNotBlank()) put("hostAvatarUrl", hostProfile.avatarUrl.take(500))
                put("title", cleanTitle)
                put("category", category.name)
                put("themeKey", themeKey.name)
                if (cleanAnnouncement.isNotBlank()) put("announcement", cleanAnnouncement)
                put("status", "LIVE")
                put("activeCount", 1L)
                put("totalGiftValue", 0L)
                put("seatCount", 8L)
                put("pkActive", false)
                put("pkRedScore", 0L)
                put("pkBlueScore", 0L)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.set(roomRef, roomPayload)

            for (index in 0..7) {
                val seatRef = roomRef.collection("seats").document("seat_$index")
                val seatPayload = buildMap<String, Any> {
                    put("roomId", roomId)
                    put("hostId", uid)
                    put("seatIndex", index.toLong())
                    put("occupantId", if (index == 0) uid else "")
                    put("occupantName", if (index == 0) hostProfile.displayName.take(40) else "")
                    if (index == 0 && hostProfile.avatarUrl.isNotBlank()) put("occupantAvatarUrl", hostProfile.avatarUrl.take(500))
                    put("micMuted", true)
                    put("seatLocked", false)
                    put("speaking", false)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                batch.set(seatRef, seatPayload)
            }

            val welcomeRef = roomRef.collection("messages").document()
            batch.set(
                welcomeRef,
                mapOf(
                    "roomId" to roomId,
                    "senderId" to uid,
                    "senderName" to hostProfile.displayName.take(40),
                    "senderLevel" to hostProfile.safeLevel.toLong(),
                    "msgType" to MessageType.SYSTEM.name,
                    "text" to (cleanAnnouncement.ifBlank { "Welcome to $cleanTitle! Grab a mic seat and vibe!" }).take(240),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            val userRef = db.collection("users").document(uid)
            val newXp = hostProfile.xp + 40L
            batch.update(
                userRef,
                mapOf(
                    "roomsHosted" to (hostProfile.roomsHosted + 1L),
                    "xp" to newXp,
                    "level" to maxOf(hostProfile.level, calculateLevel(newXp).toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(roomId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, roomRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomTheme(roomId: String, themeKey: RoomThemeKey): Result<Unit> {
        val docRef = db.collection("rooms").document(roomId)
        return try {
            requireUserId()
            docRef.update(mapOf("themeKey" to themeKey.name, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun togglePkBattle(roomId: String, active: Boolean): Result<Unit> {
        val docRef = db.collection("rooms").document(roomId)
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "pkActive" to active,
                    "pkRedScore" to 0L,
                    "pkBlueScore" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun votePkTeam(roomId: String, isRed: Boolean, currentScore: Long): Result<Unit> {
        val docRef = db.collection("rooms").document(roomId)
        val key = if (isRed) "pkRedScore" else "pkBlueScore"
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    key to (currentScore + 10L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomMusic(roomId: String, title: String, playing: Boolean): Result<Unit> {
        val docRef = db.collection("rooms").document(roomId)
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "musicTitle" to title.trim().take(80),
                    "musicPlaying" to playing,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomYouTube(roomId: String, videoId: String, title: String): Result<Unit> {
        val docRef = db.collection("rooms").document(roomId)
        val cleanId = videoId.trim().take(16)
        if (cleanId.isNotEmpty() && !Regex("^[a-zA-Z0-9_-]{11}$").matches(cleanId)) {
            return Result.failure(IllegalArgumentException("Invalid YouTube link or video ID."))
        }
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "youtubeVideoId" to cleanId,
                    "youtubeTitle" to title.trim().take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomSeatCount(
        roomId: String,
        hostId: String,
        newSeatCount: Int,
        existingSeatIndices: Set<Int>,
    ): Result<Unit> {
        val safeCount = when (newSeatCount) {
            4 -> 4
            6 -> 6
            9 -> 9
            12 -> 12
            16 -> 16
            else -> 8
        }
        val roomRef = db.collection("rooms").document(roomId)
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                roomRef,
                mapOf("seatCount" to safeCount.toLong(), "updatedAt" to FieldValue.serverTimestamp())
            )
            for (idx in 0 until safeCount) {
                if (!existingSeatIndices.contains(idx)) {
                    val seatRef = roomRef.collection("seats").document("seat_$idx")
                    batch.set(
                        seatRef,
                        mapOf(
                            "roomId" to roomId,
                            "hostId" to hostId,
                            "seatIndex" to idx.toLong(),
                            "occupantId" to "",
                            "occupantName" to "",
                            "micMuted" to true,
                            "seatLocked" to false,
                            "speaking" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    suspend fun bulkSetSeatLock(roomId: String, seats: List<RoomSeat>, lock: Boolean): Result<Unit> {
        val targets = seats.filter { it.seatIndex > 0L && (!it.isOccupied || !lock) }
        if (targets.isEmpty()) return Result.success(Unit)
        return try {
            requireUserId()
            val batch = db.batch()
            targets.forEach { seat ->
                val ref = db.collection("rooms").document(roomId).collection("seats").document("seat_${seat.seatIndex}")
                batch.update(
                    ref,
                    mapOf("seatLocked" to lock, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats")
            Result.failure(e)
        }
    }

    suspend fun endRoom(roomId: String): Result<Unit> {
        val docRef = db.collection("rooms").document(roomId)
        return try {
            requireUserId()
            docRef.update(mapOf("status" to "ENDED", "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateActiveCount(roomId: String, delta: Long): Result<Unit> {
        val docRef = db.collection("rooms").document(roomId)
        return try {
            requireUserId()
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists() || snap.getString("status") != "LIVE") return@runTransaction
                val current = snap.getLong("activeCount") ?: 1L
                val next = (current + delta).coerceIn(0L, 500L)
                tx.update(docRef, mapOf("activeCount" to next, "updatedAt" to FieldValue.serverTimestamp()))
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Seat Management ---
    suspend fun takeSeat(roomId: String, seatIndex: Int, profile: UserProfile): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val seatRef = db.collection("rooms").document(roomId).collection("seats").document("seat_$seatIndex")
        return try {
            seatRef.update(
                mapOf(
                    "occupantId" to uid,
                    "occupantName" to profile.displayName.take(40),
                    "occupantAvatarUrl" to profile.avatarUrl.take(500),
                    "micMuted" to true,
                    "speaking" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    suspend fun leaveSeat(roomId: String, seatIndex: Int): Result<Unit> {
        val seatRef = db.collection("rooms").document(roomId).collection("seats").document("seat_$seatIndex")
        return try {
            requireUserId()
            seatRef.update(
                mapOf(
                    "occupantId" to "",
                    "occupantName" to "",
                    "occupantAvatarUrl" to "",
                    "micMuted" to true,
                    "speaking" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    suspend fun setSeatMicState(roomId: String, seatIndex: Int, micMuted: Boolean, speaking: Boolean): Result<Unit> {
        val seatRef = db.collection("rooms").document(roomId).collection("seats").document("seat_$seatIndex")
        return try {
            requireUserId()
            seatRef.update(
                mapOf("micMuted" to micMuted, "speaking" to speaking, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleSeatLock(roomId: String, seatIndex: Int, locked: Boolean): Result<Unit> {
        val seatRef = db.collection("rooms").document(roomId).collection("seats").document("seat_$seatIndex")
        return try {
            requireUserId()
            val update = buildMap<String, Any> {
                put("seatLocked", locked)
                if (locked) {
                    put("occupantId", "")
                    put("occupantName", "")
                    put("occupantAvatarUrl", "")
                    put("micMuted", true)
                    put("speaking", false)
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            seatRef.update(update).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    // --- Live Chat & Gifting ---
    suspend fun sendRoomMessage(
        roomId: String,
        profile: UserProfile,
        text: String,
        msgType: MessageType = MessageType.CHAT,
        giftName: String = "",
        giftCoins: Long = 0L,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = text.trim().take(240)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        val msgRef = db.collection("rooms").document(roomId).collection("messages").document()
        return try {
            val payload = buildMap<String, Any> {
                put("roomId", roomId)
                put("senderId", uid)
                put("senderName", profile.displayName.take(40))
                put("senderLevel", profile.safeLevel.toLong())
                put("msgType", msgType.name)
                put("text", cleanText)
                if (giftName.isNotBlank()) put("giftName", giftName.take(40))
                if (giftCoins > 0L) put("giftCoins", giftCoins)
                put("createdAt", FieldValue.serverTimestamp())
            }
            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendGift(
        room: PartyRoom,
        sender: UserProfile,
        gift: GiftCatalogItem,
        multiplier: Int,
        recipientId: String,
        recipientName: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeMult = multiplier.coerceIn(1, 10)
        val totalCost = gift.coinCost * safeMult
        if (sender.coins < totalCost) {
            return Result.failure(IllegalStateException("Not enough Star Coins! Claim daily bonus or play mini-games."))
        }
        val senderRef = db.collection("users").document(uid)
        val roomRef = db.collection("rooms").document(room.id)
        val msgRef = roomRef.collection("messages").document()
        val logRef = senderRef.collection("gifts").document()
        return try {
            val isSelfGift = recipientId.isBlank() || recipientId == uid
            val recipientSnap = if (!isSelfGift) {
                db.collection("users").document(recipientId).get().await()
            } else null

            val batch = db.batch()
            val newSenderXp = sender.xp + (totalCost / 2L).coerceAtLeast(10L)
            val senderUpdates = mutableMapOf<String, Any>(
                "coins" to (sender.coins - totalCost),
                "giftsSent" to (sender.giftsSent + totalCost),
                "xp" to newSenderXp,
                "level" to maxOf(sender.level, calculateLevel(newSenderXp).toLong()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isSelfGift) {
                senderUpdates["giftsReceived"] = sender.giftsReceived + totalCost
                senderUpdates["diamonds"] = sender.diamonds + totalCost
            }
            batch.update(senderRef, senderUpdates)
            batch.update(
                roomRef,
                mapOf(
                    "totalGiftValue" to (room.totalGiftValue + totalCost),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val label = if (safeMult > 1) "${gift.name} x$safeMult" else gift.name
            batch.set(
                msgRef,
                mapOf(
                    "roomId" to room.id,
                    "senderId" to uid,
                    "senderName" to sender.displayName.take(40),
                    "senderLevel" to sender.safeLevel.toLong(),
                    "msgType" to MessageType.GIFT.name,
                    "text" to "sent $label to $recipientName (+$totalCost)",
                    "giftName" to gift.name.take(40),
                    "giftCoins" to totalCost,
                    "recipientId" to recipientId.ifBlank { uid }.take(128),
                    "recipientName" to recipientName.take(40),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "roomId" to room.id,
                    "giftName" to label.take(40),
                    "coinCost" to totalCost,
                    "direction" to GiftDirection.SENT.name,
                    "counterpartyName" to recipientName.take(40),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            if (recipientSnap != null && recipientSnap.exists()) {
                val curReceived = recipientSnap.getLong("giftsReceived") ?: 0L
                val curDiamonds = recipientSnap.getLong("diamonds") ?: 0L
                val curXp = recipientSnap.getLong("xp") ?: 0L
                val safeBump = totalCost.coerceAtMost(500_000L)
                val safeXp = (safeBump / 2L).coerceAtLeast(10L).coerceAtMost(500_000L)
                batch.update(
                    recipientSnap.reference,
                    mapOf(
                        "giftsReceived" to (curReceived + safeBump),
                        "diamonds" to (curDiamonds + safeBump),
                        "xp" to (curXp + safeXp),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/${room.id}/gifts")
            Result.failure(e)
        }
    }

    // --- Mini-Games Economy ---
    suspend fun recordGameRound(
        profile: UserProfile,
        gameName: String,
        betCost: Long,
        rewardCoins: Long,
        won: Boolean,
    ): Result<Long> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeDelta = (rewardCoins - betCost).coerceIn(-500L, 500L)
        val nextCoins = (profile.coins + safeDelta).coerceAtLeast(0L)
        val nextXp = profile.xp + if (won) 35L else 10L
        val nextLevel = maxOf(profile.level, calculateLevel(nextXp).toLong())
        val userRef = db.collection("users").document(uid)
        val logRef = userRef.collection("gifts").document()
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to nextCoins,
                    "xp" to nextXp,
                    "level" to nextLevel,
                    "gamesWon" to (profile.gamesWon + if (won) 1L else 0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "roomId" to "games_hub",
                    "giftName" to gameName.take(40),
                    "coinCost" to kotlin.math.abs(safeDelta),
                    "direction" to (if (won) GiftDirection.GAME_WIN.name else GiftDirection.GAME_LOSS.name),
                    "counterpartyName" to (if (won) "+$safeDelta coins" else "$safeDelta coins"),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(nextCoins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    // --- Manager Panel Network Hierarchy ---
    fun observeManagerMembers(ownerId: String): Flow<List<ManagerMember>> {
        if (ownerId.isBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())
        val ownedFlow = db.collection("manager_network")
            .whereEqualTo("ownerId", ownerId)
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ManagerMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logIfActiveFirestoreError(error, OperationType.LIST, "manager_network", ownerId)
                emit(emptyList())
            }
        val linkedFlow = db.collection("manager_network")
            .whereEqualTo("linkedUserId", ownerId)
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ManagerMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logIfActiveFirestoreError(error, OperationType.LIST, "manager_network", ownerId)
                emit(emptyList())
            }
        return combine(ownedFlow, linkedFlow) { owned, linked ->
            (owned + linked)
                .distinctBy { it.id }
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
    }

    suspend fun createManagerMember(
        name: String,
        role: ManagerRole,
        region: String,
        targetCoins: Long,
        parentId: String = "",
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = name.trim().take(40)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Enter a valid name (min 2 chars)."))
        val docRef = db.collection("manager_network").document()
        return try {
            docRef.set(
                mapOf(
                    "ownerId" to uid,
                    "name" to cleanName,
                    "role" to role.name,
                    "parentId" to parentId.trim().take(128),
                    "region" to region.trim().ifBlank { "India" }.take(40),
                    "targetCoins" to targetCoins.coerceIn(0L, 100000000L),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleManagerMemberActive(memberId: String, active: Boolean): Result<Unit> {
        val docRef = db.collection("manager_network").document(memberId)
        return try {
            requireUserId()
            docRef.update(mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteManagerMember(memberId: String): Result<Unit> {
        val docRef = db.collection("manager_network").document(memberId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    private fun logIfActiveFirestoreError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
