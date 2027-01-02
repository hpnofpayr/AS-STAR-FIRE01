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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

class SocialAppRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private fun requireUid(): String = auth.currentUser?.uid ?: throw IllegalStateException("Please sign in first.")

    private fun hashPin(raw: String): String {
        if (raw.isBlank()) return ""
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.trim().toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }.take(64)
    }

    // --- Banners (Admin Controlled) ---
    fun observeBanners(): Flow<List<PromoBanner>> =
        db.collection("banners").limit(30).snapshots()
            .map { snap ->
                snap.toObjects(PromoBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun saveBanner(banner: PromoBanner): Result<String> = runCatching {
        requireUid()
        val ref = if (banner.id.isNotBlank()) db.collection("banners").document(banner.id) else db.collection("banners").document()
        ref.set(
            mapOf(
                "title" to banner.title.trim().take(60),
                "subtitle" to banner.subtitle.trim().take(120),
                "category" to banner.safeCategory.name,
                "imageUrl" to banner.imageUrl.trim().take(500),
                "ctaLabel" to banner.ctaLabel.trim().ifBlank { "Explore" }.take(24),
                "startHex" to banner.startHex,
                "endHex" to banner.endHex,
                "active" to banner.active,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Banner published live!"
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("banners").document(bannerId).delete().await()
    }

    // --- Dynamic Events ---
    fun observeEvents(): Flow<List<DynamicEventRecord>> =
        db.collection("events").limit(30).snapshots()
            .map { snap -> snap.toObjects(DynamicEventRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun createEvent(title: String, category: String, description: String, rewards: String): Result<String> = runCatching {
        requireUid()
        db.collection("events").document().set(
            mapOf(
                "title" to title.trim().take(60),
                "category" to category.take(20),
                "description" to description.trim().take(180),
                "rewardSummary" to rewards.trim().take(80),
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Event created!"
    }

    // --- Full-Screen Create Room (reuses existing VoiceRoomScreen + rooms collection!) ---
    suspend fun createConfiguredRoom(
        req: CreateRoomRequest,
        hostProfile: UserProfile,
        isAdmin: Boolean = false,
    ): Result<String> = runCatching {
        val uid = requireUid()
        if (!isAdmin) {
            val existingAny = db.collection("rooms")
                .whereEqualTo("hostId", uid)
                .limit(1)
                .get()
                .await()
            val existingDoc = existingAny.documents.firstOrNull()
            if (existingDoc != null) {
                if (existingDoc.getString("status") != "LIVE") {
                    runCatching {
                        existingDoc.reference.update(
                            mapOf(
                                "status" to "LIVE",
                                "activeCount" to 1L,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        ).await()
                    }
                }
                return@runCatching existingDoc.id
            }
        }
        val cleanTitle = req.title.trim().take(60)
        require(cleanTitle.length >= 2) { "Room name must be at least 2 characters." }
        if (req.privacy == RoomPrivacy.PASSWORD) {
            require(req.password.trim().length >= 4) { "Password must be at least 4 characters." }
        }
        val safeSeats = when (req.seatCount) {
            16 -> 16
            12 -> 12
            else -> 8
        }
        val roomRef = db.collection("rooms").document()
        val roomId = roomRef.id
        val batch = db.batch()
        val roomPayload = buildMap<String, Any> {
            put("hostId", uid)
            put("hostName", hostProfile.displayName.take(40))
            if (hostProfile.avatarUrl.isNotBlank()) put("hostAvatarUrl", hostProfile.avatarUrl.take(500))
            put("title", cleanTitle)
            put("category", req.category.name)
            put("themeKey", req.themeKey.name)
            if (req.announcement.isNotBlank()) put("announcement", req.announcement.trim().take(160))
            put("status", "LIVE")
            put("activeCount", 1L)
            put("totalGiftValue", 0L)
            put("seatCount", safeSeats.toLong())
            put("pkActive", false)
            put("pkRedScore", 0L)
            put("pkBlueScore", 0L)
            put("country", req.country.name.take(40))
            put("countryFlag", req.country.flag.take(16))
            put("privacy", req.privacy.name)
            if (req.privacy == RoomPrivacy.PASSWORD) put("passwordHash", hashPin(req.password))
            if (req.welcomeMessage.isNotBlank()) put("welcomeMessage", req.welcomeMessage.trim().take(160))
            put("allowGuestJoin", req.allowGuestJoin)
            put("allowInvites", req.allowInvites)
            put("isOfficial", false)
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        batch.set(roomRef, roomPayload)
        for (idx in 0 until safeSeats) {
            val seatRef = roomRef.collection("seats").document("seat_$idx")
            val seatMap = buildMap<String, Any> {
                put("roomId", roomId)
                put("hostId", uid)
                put("seatIndex", idx.toLong())
                put("occupantId", if (idx == 0) uid else "")
                put("occupantName", if (idx == 0) hostProfile.displayName.take(40) else "")
                if (idx == 0 && hostProfile.avatarUrl.isNotBlank()) put("occupantAvatarUrl", hostProfile.avatarUrl.take(500))
                put("micMuted", true)
                put("seatLocked", false)
                put("speaking", false)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.set(seatRef, seatMap)
        }
        batch.set(
            roomRef.collection("messages").document(),
            mapOf(
                "roomId" to roomId,
                "senderId" to uid,
                "senderName" to hostProfile.displayName.take(40),
                "senderLevel" to hostProfile.safeLevel.toLong(),
                "msgType" to MessageType.SYSTEM.name,
                "text" to (req.welcomeMessage.trim().ifBlank { "Welcome to $cleanTitle! Grab a seat and enjoy!" }).take(240),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.update(
            db.collection("users").document(uid),
            mapOf("roomsHosted" to FieldValue.increment(1L), "xp" to FieldValue.increment(40L), "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
        roomId
    }

    // --- Followers ---
    fun observeFollowing(userId: String): Flow<List<FollowerEdge>> =
        db.collection("followers").whereEqualTo("followerId", userId).limit(100).snapshots()
            .map { it.toObjects(FollowerEdge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun toggleFollow(targetHostId: String, targetHostName: String, currentlyFollowing: Boolean): Result<String> = runCatching {
        val uid = requireUid()
        val edgeRef = db.collection("followers").document("${uid}_$targetHostId")
        if (currentlyFollowing) {
            edgeRef.delete().await()
            "Unfollowed $targetHostName"
        } else {
            edgeRef.set(
                mapOf(
                    "followerId" to uid,
                    "targetHostId" to targetHostId,
                    "targetHostName" to targetHostName.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            "Following $targetHostName!"
        }
    }

    // --- Moment Comments & Moderation Reports ---
    fun observeMomentComments(momentId: String): Flow<List<MomentComment>> =
        db.collection("moment_comments").whereEqualTo("momentId", momentId).limit(60).snapshots()
            .map { snap ->
                snap.toObjects(MomentComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun addMomentComment(momentId: String, authorName: String, text: String): Result<Unit> = runCatching {
        val uid = requireUid()
        val clean = text.trim().take(240)
        require(clean.isNotEmpty()) { "Comment cannot be empty." }
        db.collection("moment_comments").document().set(
            mapOf(
                "momentId" to momentId,
                "authorId" to uid,
                "authorName" to authorName.take(40),
                "text" to clean,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun submitReport(targetType: String, targetId: String, reason: String): Result<String> = runCatching {
        val uid = requireUid()
        db.collection("reports").document().set(
            mapOf(
                "reporterId" to uid,
                "targetType" to targetType.take(24),
                "targetId" to targetId.take(128),
                "reason" to reason.trim().ifBlank { "Inappropriate content" }.take(160),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Report submitted for moderation."
    }

    fun observeReports(): Flow<List<ContentReport>> =
        db.collection("reports").limit(60).snapshots()
            .map { snap -> snap.toObjects(ContentReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun resolveReport(reportId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("reports").document(reportId).update("status", "RESOLVED").await()
    }

    // --- Friends & Friend Requests ---
    fun observeFriendRequests(userId: String): Flow<List<FriendRequestRecord>> {
        val sentFlow = db.collection("friend_requests")
            .whereEqualTo("fromUserId", userId)
            .limit(40)
            .snapshots()
            .map { snap -> snap.toObjects(FriendRequestRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }
        val receivedFlow = db.collection("friend_requests")
            .whereEqualTo("toUserId", userId)
            .limit(40)
            .snapshots()
            .map { snap -> snap.toObjects(FriendRequestRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }
        return combine(sentFlow, receivedFlow) { sent, received ->
            (sent + received)
                .distinctBy { it.id }
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
    }

    suspend fun sendFriendRequest(profile: UserProfile, target: UserProfile): Result<String> = runCatching {
        val uid = requireUid()
        require(target.userId != uid) { "Cannot add yourself." }
        db.collection("friend_requests").document().set(
            mapOf(
                "fromUserId" to uid,
                "fromUserName" to profile.displayName.take(40),
                "fromAvatarUrl" to profile.avatarUrl.take(500),
                "toUserId" to target.userId,
                "toUserName" to target.displayName.take(40),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Friend request sent to ${target.displayName}!"
    }

    suspend fun respondFriendRequest(req: FriendRequestRecord, accept: Boolean): Result<String> = runCatching {
        requireUid()
        db.collection("friend_requests").document(req.id).update("status", if (accept) "ACCEPTED" else "REJECTED").await()
        if (accept) "You are now friends with ${req.fromUserName}!" else "Request declined."
    }

    // --- Direct Messages (Real-Time Scoped 1:1 Inbox Chat) ---
    fun observeDirectMessages(userId: String): Flow<List<DirectMessage>> {
        val sentFlow = db.collection("direct_messages")
            .whereEqualTo("senderId", userId)
            .limit(80)
            .snapshots()
            .map { snap -> snap.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }
        val receivedFlow = db.collection("direct_messages")
            .whereEqualTo("receiverId", userId)
            .limit(80)
            .snapshots()
            .map { snap -> snap.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }
        return combine(sentFlow, receivedFlow) { sent, received ->
            (sent + received)
                .distinctBy { it.id }
                .sortedBy { it.createdAt ?: Timestamp(0, 0) }
        }
    }

    suspend fun sendDirectMessage(
        senderName: String,
        receiverId: String,
        text: String,
        msgKind: String = "TEXT",
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val pair = listOf(uid, receiverId).sorted()
        val threadId = "${pair[0]}_${pair[1]}"
        val clean = text.trim().take(380)
        require(clean.isNotEmpty()) { "Message cannot be empty." }
        db.collection("direct_messages").document().set(
            mapOf(
                "threadId" to threadId,
                "senderId" to uid,
                "senderName" to senderName.take(40),
                "receiverId" to receiverId,
                "text" to clean,
                "msgKind" to msgKind,
                "reaction" to "",
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun reactDirectMessage(msgId: String, reaction: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("direct_messages").document(msgId).update("reaction", reaction.take(8)).await()
    }

    suspend fun deleteDirectMessage(msgId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("direct_messages").document(msgId).delete().await()
    }

    // --- Notifications & Official Broadcasts (Scoped to User + ALL) ---
    fun observeNotifications(userId: String): Flow<List<NotificationItem>> =
        db.collection("notifications")
            .whereIn("userId", listOf(userId, "ALL"))
            .limit(80)
            .snapshots()
            .map { snap ->
                snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun sendOfficialNotice(
        title: String,
        body: String,
        targetCategory: String = "ALL",
    ): Result<String> = runCatching {
        val uid = requireUid()
        db.collection("notifications").document().set(
            mapOf(
                "userId" to "ALL",
                "type" to "OFFICIAL",
                "channel" to NotificationChannel.OFFICIAL.name,
                "targetCategory" to targetCategory.uppercase().ifBlank { "ALL" },
                "targetCountry" to "GLOBAL",
                "senderId" to uid,
                "title" to title.trim().take(60),
                "body" to body.trim().take(240),
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Official notice sent to ${OfficialTargetCategories.firstOrNull { it.first == targetCategory.uppercase() }?.second ?: "All Users"}!"
    }

    suspend fun sendManagerNotice(
        title: String,
        body: String,
        targetCountry: String = "GLOBAL",
    ): Result<String> = runCatching {
        val uid = requireUid()
        val country = targetCountry.trim().ifBlank { "GLOBAL" }
        db.collection("notifications").document().set(
            mapOf(
                "userId" to "ALL",
                "type" to "MANAGER",
                "channel" to NotificationChannel.MANAGER.name,
                "targetCategory" to "ALL",
                "targetCountry" to country,
                "senderId" to uid,
                "title" to title.trim().take(60),
                "body" to body.trim().take(240),
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        val label = if (country.equals("GLOBAL", ignoreCase = true)) "Global (All Countries)" else country
        "Manager notice sent to $label!"
    }

    suspend fun sendSystemNotification(
        targetUserId: String,
        type: String,
        title: String,
        body: String,
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        if (targetUserId.isBlank()) return@runCatching
        db.collection("notifications").document().set(
            mapOf(
                "userId" to targetUserId,
                "type" to type.uppercase().take(24),
                "channel" to NotificationChannel.SYSTEM.name,
                "targetCategory" to "ALL",
                "targetCountry" to "GLOBAL",
                "senderId" to uid,
                "title" to title.trim().take(60),
                "body" to body.trim().take(240),
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }
}
