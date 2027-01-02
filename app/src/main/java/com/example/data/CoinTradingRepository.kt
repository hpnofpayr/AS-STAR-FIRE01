package com.example.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

/**
 * Backend repository for the Coin Seller Trading & Diamond Withdrawal system:
 * - Atomic 1:1 coin transfers from seller/admin to any user by numeric ID
 * - Real-time Coin Trading History (`coin_trading_logs`)
 * - Coin Seller Diamond Withdrawal submissions (`CSW-...` txn IDs)
 * - Seller / Admin Accept & Reject queue with atomic diamond refunds on reject
 */
class CoinTradingRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in first.")

    fun observeAllUsersForPicker(): Flow<List<UserProfile>> =
        db.collection("users")
            .limit(100)
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { if (it.numericId > 0L) it.numericId else Long.MAX_VALUE }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    fun observeTradingLogs(userId: String): Flow<List<CoinTradingRecord>> =
        db.collection("coin_trading_logs")
            .whereEqualTo("sellerId", userId)
            .limit(80)
            .snapshots()
            .map { snap ->
                snap.toObjects(CoinTradingRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    fun observeWithdrawalRequests(sellerId: String, isAdmin: Boolean): Flow<List<WithdrawalRequest>> {
        val query = if (isAdmin) {
            db.collectionGroup("withdrawals").limit(100)
        } else {
            db.collectionGroup("withdrawals")
                .whereEqualTo("dealerId", sellerId)
                .limit(100)
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }
    }

    /**
     * Atomically transfers coins 1:1 from sender to recipient and logs both sides.
     * Rules enforce that sender's balance drops by the exact amount added to recipient.
     */
    suspend fun transferCoins(
        senderProfile: UserProfile,
        recipient: UserProfile,
        amount: Long,
        sellerListingId: String = "",
    ): Result<String> = runCatching {
        val uid = requireUid()
        require(amount > 0L) { "Please enter a valid coin amount." }
        require(amount <= 10_000_000L) { "Maximum single transfer is 10,000,000 coins." }
        require(recipient.userId.isNotBlank() && recipient.userId != uid) {
            "Please select a different recipient user."
        }

        val senderRef = db.collection("users").document(uid)
        val recipientRef = db.collection("users").document(recipient.userId)
        val outLogRef = db.collection("coin_trading_logs").document()
        val inLogRef = db.collection("coin_trading_logs").document()
        val sellerRef = sellerListingId.takeIf { it.isNotBlank() }?.let { db.collection("resellers").document(it) }

        db.runTransaction { tx ->
            val senderSnap = tx.get(senderRef)
            val receiverSnap = tx.get(recipientRef)
            val senderCoins = senderSnap.getLong("coins") ?: 0L
            val receiverCoins = receiverSnap.getLong("coins") ?: 0L
            if (senderCoins < amount) {
                throw IllegalStateException("Insufficient coin balance (${senderCoins}).")
            }

            tx.update(
                senderRef,
                mapOf("coins" to (senderCoins - amount), "updatedAt" to FieldValue.serverTimestamp())
            )
            tx.update(
                recipientRef,
                mapOf("coins" to (receiverCoins + amount), "updatedAt" to FieldValue.serverTimestamp())
            )
            if (sellerRef != null) {
                val sellerSnap = tx.get(sellerRef)
                if (sellerSnap.exists()) {
                    val curBal = sellerSnap.getLong("tradingBalance") ?: senderCoins
                    tx.update(
                        sellerRef,
                        mapOf(
                            "tradingBalance" to (curBal - amount).coerceAtLeast(0L),
                            "ordersLast3Days" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }
            tx.set(
                outLogRef,
                mapOf(
                    "sellerId" to uid,
                    "sellerName" to senderProfile.displayName.take(40),
                    "counterpartyId" to recipient.userId,
                    "counterpartyName" to recipient.displayName.take(40),
                    "counterpartyNumericId" to recipient.displayId.take(24),
                    "counterpartyAvatarUrl" to recipient.avatarUrl.take(500),
                    "amount" to amount,
                    "direction" to "OUT",
                    "note" to "Transferred to ${recipient.displayName}".take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            tx.set(
                inLogRef,
                mapOf(
                    "sellerId" to recipient.userId,
                    "sellerName" to recipient.displayName.take(40),
                    "counterpartyId" to uid,
                    "counterpartyName" to senderProfile.displayName.take(40),
                    "counterpartyNumericId" to senderProfile.displayId.take(24),
                    "counterpartyAvatarUrl" to senderProfile.avatarUrl.take(500),
                    "amount" to amount,
                    "direction" to "IN",
                    "note" to "Added by Coin Seller ${senderProfile.displayName}".take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
        }.await()
        "Coins transferred to ${recipient.displayName}"
    }

    /**
     * Submits a Coin Seller Diamond Withdrawal request with CSW-... transaction ID
     * and atomically deducts the locked Diamonds from the user's account.
     */
    suspend fun submitCoinSellerWithdrawal(
        profile: UserProfile,
        seller: ResellerListing,
        diamondsAmount: Long,
        method: WithdrawalMethod,
        paymentLabel: String,
        accountHandle: String,
    ): Result<String> = runCatching {
        val uid = requireUid()
        val cleanHandle = accountHandle.trim().take(80)
        require(diamondsAmount >= CSW_MIN_WITHDRAWAL_DIAMONDS) {
            "Minimum withdrawal is 250,000 diamonds (\$5.00)."
        }
        require(cleanHandle.length >= 3) {
            "Please enter your $paymentLabel details."
        }
        val txnId = "CSW-${System.currentTimeMillis() / 1000L}-${Random.nextInt(1000, 9999)}"
        val dollarValue = estimateCswDollars(diamondsAmount)
        val estimatedInr = (dollarValue * POLICY_EXCHANGE_INR_PER_USD).toLong().coerceAtLeast(10L)
        val userRef = db.collection("users").document(uid)
        val reqRef = userRef.collection("withdrawals").document()
        val logRef = userRef.collection("gifts").document()
        val dealerUid = seller.ownerId.ifBlank { seller.id }

        db.runTransaction { tx ->
            val snap = tx.get(userRef)
            val currentDiamonds = snap.getLong("diamonds") ?: 0L
            if (currentDiamonds < diamondsAmount) {
                throw IllegalStateException("Not enough Diamonds (${currentDiamonds} available).")
            }
            tx.update(
                userRef,
                mapOf("diamonds" to (currentDiamonds - diamondsAmount), "updatedAt" to FieldValue.serverTimestamp())
            )
            tx.set(
                reqRef,
                mapOf(
                    "userId" to uid,
                    "userName" to profile.displayName.take(40),
                    "userDisplayId" to profile.displayId.take(24),
                    "txnId" to txnId,
                    "diamondsAmount" to diamondsAmount,
                    "dollarValue" to dollarValue,
                    "estimatedInr" to estimatedInr,
                    "method" to method.name,
                    "accountHandle" to cleanHandle,
                    "dealerId" to dealerUid.take(128),
                    "dealerName" to seller.name.take(40),
                    "sellerNumericId" to seller.effectiveSellerId.take(24),
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            tx.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "roomId" to "withdrawals",
                    "giftName" to "CSW to ${seller.name}".take(48),
                    "coinCost" to diamondsAmount,
                    "direction" to GiftDirection.WITHDRAW_REQ.name,
                    "counterpartyName" to "$txnId · Pending".take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
        }.await()
        "Withdrawal request submitted ($txnId)!"
    }

    /**
     * Accepts or Rejects a Coin Seller withdrawal request.
     * Rejecting atomically refunds the locked Diamonds back to the user.
     */
    suspend fun respondWithdrawalRequest(
        request: WithdrawalRequest,
        accept: Boolean,
        isAdmin: Boolean = false,
    ): Result<String> = runCatching {
        requireUid()
        require(request.id.isNotBlank() && request.userId.isNotBlank()) { "Invalid withdrawal request." }
        val reqRef = db.collection("users").document(request.userId).collection("withdrawals").document(request.id)
        val userRef = db.collection("users").document(request.userId)
        val targetStatus = if (accept) "APPROVED" else "REJECTED"

        db.runTransaction { tx ->
            val snap = tx.get(reqRef)
            val currentStatus = snap.getString("status").orEmpty()
            if (currentStatus != "PENDING") {
                throw IllegalStateException("This request is already $currentStatus.")
            }
            val refundAmount = snap.getLong("diamondsAmount") ?: request.diamondsAmount
            tx.update(reqRef, mapOf("status" to targetStatus))
            if (!accept && isAdmin && refundAmount > 0L) {
                val uSnap = tx.get(userRef)
                val curDiamonds = uSnap.getLong("diamonds") ?: 0L
                tx.update(
                    userRef,
                    mapOf("diamonds" to (curDiamonds + refundAmount), "updatedAt" to FieldValue.serverTimestamp())
                )
            }
        }.await()
        when {
            accept -> "Withdrawal ACCEPTED!"
            isAdmin -> "Withdrawal REJECTED & Diamonds refunded."
            else -> "Withdrawal REJECTED. Admin will finalize refund."
        }
    }
}
