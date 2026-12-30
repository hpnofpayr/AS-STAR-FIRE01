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
import java.security.MessageDigest
import kotlin.random.Random

class RoomSystemRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private fun requireUid(): String = auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first.")

    fun hashRoomPassword(raw: String): String {
        if (raw.isBlank()) return ""
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.trim().toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }.take(64)
    }

    fun verifyPassword(raw: String, expectedHash: String): Boolean =
        expectedHash.isBlank() || hashRoomPassword(raw) == expectedHash

    // --- Global Admin-Controlled Room Settings ---
    fun observeRoomSettings(): Flow<RoomSettingsConfig> =
        db.collection("room_settings").document("global").snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(RoomSettingsConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: RoomSettingsConfig()
                } else {
                    RoomSettingsConfig()
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(RoomSettingsConfig())
            }

    suspend fun saveRoomSettings(config: RoomSettingsConfig): Result<String> = runCatching {
        requireUid()
        db.collection("room_settings").document("global").set(
            mapOf(
                "approvedSeatLayouts" to config.approvedSeatLayouts,
                "enabledGames" to config.enabledGames,
                "disabledGiftIds" to config.disabledGiftIds,
                "allowInviteOnlyRooms" to config.allowInviteOnlyRooms,
                "maxRoomUsers" to config.maxRoomUsers,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Room system settings saved live!"
    }

    // --- Full Create Room (9 categories, 4/6/8/9/12 seats, 4 privacy modes, entry/welcome FX) ---
    suspend fun createFullRoom(req: FullCreateRoomRequest, hostProfile: UserProfile): Result<String> = runCatching {
        val uid = requireUid()
        val existingLive = db.collection("rooms")
            .whereEqualTo("hostId", uid)
            .whereEqualTo("status", "LIVE")
            .limit(1)
            .get()
            .await()
        if (!existingLive.isEmpty) {
            return@runCatching existingLive.documents.first().id
        }
        val cleanTitle = req.title.trim().take(60)
        require(cleanTitle.length >= 2) { "Room name must be at least 2 characters." }
        if (req.privacy == ExtendedRoomPrivacy.PASSWORD) {
            require(req.password.trim().length >= 4) { "Password must be at least 4 characters." }
        }
        val safeSeats = req.seatCount.takeIf { it in listOf(4, 6, 8, 9, 12) } ?: 8
        val roomRef = db.collection("rooms").document()
        val roomId = roomRef.id
        val roomCode = (100000 + Random.nextInt(899999)).toString()
        val batch = db.batch()
        val roomPayload = buildMap<String, Any> {
            put("hostId", uid)
            put("hostName", hostProfile.displayName.take(40))
            if (hostProfile.avatarUrl.isNotBlank()) put("hostAvatarUrl", hostProfile.avatarUrl.take(500))
            put("title", cleanTitle)
            if (req.description.isNotBlank()) put("description", req.description.trim().take(240))
            put("roomCode", roomCode)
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
            put("language", req.language.take(24))
            put("privacy", req.privacy.name)
            if (req.privacy == ExtendedRoomPrivacy.PASSWORD) put("passwordHash", hashRoomPassword(req.password))
            if (req.welcomeMessage.isNotBlank()) put("welcomeMessage", req.welcomeMessage.trim().take(160))
            put("entryEffect", req.entryEffect.take(40))
            put("welcomeAnimation", req.welcomeAnimation.take(40))
            if (req.backgroundMusic.isNotBlank()) {
                put("musicTitle", req.backgroundMusic.trim().take(80))
                put("musicPlaying", false)
            }
            put("allowGuestJoin", req.allowGuestJoin)
            put("allowInvites", req.allowInvites)
            put("isOfficial", req.category == ExtendedRoomCategory.OFFICIAL)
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
        // Atomic seat session lock for host Seat #1
        batch.set(
            db.collection("room_seat_sessions").document(uid),
            mapOf(
                "userId" to uid,
                "roomId" to roomId,
                "seatIndex" to 0L,
                "active" to true,
                "expiresAtMs" to System.currentTimeMillis() + 3600_000L * 4,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.set(
            roomRef.collection("messages").document(),
            mapOf(
                "roomId" to roomId,
                "senderId" to uid,
                "senderName" to hostProfile.displayName.take(40),
                "senderLevel" to hostProfile.safeLevel.toLong(),
                "msgType" to MessageType.SYSTEM.name,
                "text" to (req.welcomeMessage.trim().ifBlank { "Welcome to $cleanTitle (ID: $roomCode)! Entry FX: ${req.entryEffect}." }).take(240),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.update(
            db.collection("users").document(uid),
            mapOf("roomsHosted" to FieldValue.increment(1L), "xp" to FieldValue.increment(40L), "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
        logActivity(roomId, hostProfile.displayName, "CREATE_ROOM", "Room $roomCode created with $safeSeats seats.")
        roomId
    }

    // --- Atomic Single-Seat Reservation Across the Entire App ---
    suspend fun atomicTakeSeat(roomId: String, seatIndex: Int, profile: UserProfile): Result<String> = runCatching {
        val uid = requireUid()
        val sessionRef = db.collection("room_seat_sessions").document(uid)
        val seatRef = db.collection("rooms").document(roomId).collection("seats").document("seat_$seatIndex")
        db.runTransaction { tx ->
            val sessionSnap = tx.get(sessionRef)
            val seatSnap = tx.get(seatRef)
            if (sessionSnap.exists()) {
                val active = sessionSnap.getBoolean("active") ?: false
                val otherRoom = sessionSnap.getString("roomId").orEmpty()
                val otherSeat = (sessionSnap.getLong("seatIndex") ?: -1L).toInt()
                val expires = sessionSnap.getLong("expiresAtMs") ?: 0L
                val stillValid = active && expires > System.currentTimeMillis()
                if (stillValid && otherRoom.isNotBlank() && (otherRoom != roomId || otherSeat != seatIndex)) {
                    // Release old seat atomically before claiming new seat if in the same room
                    if (otherRoom == roomId && otherSeat >= 0) {
                        val oldSeatRef = db.collection("rooms").document(roomId).collection("seats").document("seat_$otherSeat")
                        val oldSnap = tx.get(oldSeatRef)
                        if (oldSnap.exists() && oldSnap.getString("occupantId") == uid) {
                            tx.update(
                                oldSeatRef,
                                mapOf(
                                    "occupantId" to "",
                                    "occupantName" to "",
                                    "occupantAvatarUrl" to "",
                                    "micMuted" to true,
                                    "speaking" to false,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    } else {
                        throw IllegalStateException("You already occupy a seat in another live room. Leave it first.")
                    }
                }
            }
            if (!seatSnap.exists()) throw IllegalStateException("Seat is unavailable.")
            val locked = seatSnap.getBoolean("seatLocked") ?: false
            val currentOcc = seatSnap.getString("occupantId").orEmpty()
            if (locked && currentOcc != uid) throw IllegalStateException("This seat is locked by the host.")
            if (currentOcc.isNotBlank() && currentOcc != uid) throw IllegalStateException("This seat is already occupied.")

            tx.update(
                seatRef,
                mapOf(
                    "occupantId" to uid,
                    "occupantName" to profile.displayName.take(40),
                    "occupantAvatarUrl" to profile.avatarUrl.take(500),
                    "micMuted" to true,
                    "speaking" to false,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            tx.set(
                sessionRef,
                mapOf(
                    "userId" to uid,
                    "roomId" to roomId,
                    "seatIndex" to seatIndex.toLong(),
                    "active" to true,
                    "expiresAtMs" to System.currentTimeMillis() + 3600_000L * 4,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
        }.await()
        postSystemMessage(roomId, profile, "${profile.displayName} joined Mic Seat #${seatIndex + 1}")
        "You took Seat #${seatIndex + 1}"
    }

    suspend fun releaseSeatSession(roomId: String, seatIndex: Int): Result<Unit> = runCatching {
        val uid = requireUid()
        val batch = db.batch()
        batch.update(
            db.collection("rooms").document(roomId).collection("seats").document("seat_$seatIndex"),
            mapOf(
                "occupantId" to "",
                "occupantName" to "",
                "occupantAvatarUrl" to "",
                "micMuted" to true,
                "speaking" to false,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.set(
            db.collection("room_seat_sessions").document(uid),
            mapOf("userId" to uid, "roomId" to "", "seatIndex" to -1L, "active" to false, "expiresAtMs" to 0L, "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
    }

    // --- Room Members Presence ---
    fun observeRoomMembers(roomId: String): Flow<List<RoomMemberRecord>> =
        db.collection("room_members").whereEqualTo("roomId", roomId).limit(100).snapshots()
            .map { snap -> snap.toObjects(RoomMemberRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun joinRoomPresence(roomId: String, profile: UserProfile, isHost: Boolean): Result<Unit> = runCatching {
        val uid = requireUid()
        val role = if (isHost) RoomRole.HOST.name else RoomRole.USER.name
        db.collection("room_members").document("${roomId}_$uid").set(
            mapOf(
                "roomId" to roomId,
                "userId" to uid,
                "displayName" to profile.displayName.take(40),
                "avatarUrl" to profile.avatarUrl.take(500),
                "numericId" to profile.numericId.coerceAtLeast(100001L),
                "country" to profile.country,
                "countryFlag" to profile.countryFlag,
                "vipLevel" to profile.vipLevel,
                "svipLevel" to profile.svipLevel,
                "wealthLevel" to profile.computedWealthLevel.toLong(),
                "charmLevel" to profile.computedCharmLevel.toLong(),
                "role" to role,
                "online" to true,
                "muted" to false,
                "joinedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun leaveRoomPresence(roomId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("room_members").document("${roomId}_$uid").update(
            mapOf("online" to false, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    // --- Moderators & Roles ---
    fun observeModerators(roomId: String): Flow<List<RoomModeratorRecord>> =
        db.collection("room_moderators").whereEqualTo("roomId", roomId).limit(50).snapshots()
            .map { snap -> snap.toObjects(RoomModeratorRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun assignModerator(roomId: String, targetUserId: String, targetName: String, role: RoomRole): Result<String> = runCatching {
        val uid = requireUid()
        val docId = "${roomId}_$targetUserId"
        if (role == RoomRole.USER) {
            db.collection("room_moderators").document(docId).delete().await()
            "Removed moderator role for $targetName."
        } else {
            db.collection("room_moderators").document(docId).set(
                mapOf(
                    "roomId" to roomId,
                    "userId" to targetUserId,
                    "displayName" to targetName.take(40),
                    "role" to role.name,
                    "assignedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            "$targetName assigned as ${role.label}!"
        }
    }

    suspend fun transferHost(roomId: String, newHost: UserProfile, currentHost: UserProfile): Result<String> = runCatching {
        requireUid()
        val batch = db.batch()
        batch.update(
            db.collection("rooms").document(roomId),
            mapOf(
                "hostId" to newHost.userId,
                "hostName" to newHost.displayName.take(40),
                "hostAvatarUrl" to newHost.avatarUrl.take(500),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.update(
            db.collection("rooms").document(roomId).collection("seats").document("seat_0"),
            mapOf(
                "occupantId" to newHost.userId,
                "occupantName" to newHost.displayName.take(40),
                "occupantAvatarUrl" to newHost.avatarUrl.take(500),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.commit().await()
        postSystemMessage(roomId, currentHost, "Host transferred to ${newHost.displayName} 👑")
        logActivity(roomId, currentHost.displayName, "TRANSFER_HOST", "Transferred to ${newHost.displayName}")
        "Room host transferred to ${newHost.displayName}."
    }

    // --- Seat Invitations (with 30s expiry) ---
    fun observeIncomingInvitations(userId: String): Flow<List<RoomInvitation>> =
        db.collection("room_invitations").whereEqualTo("toUserId", userId).limit(20).snapshots()
            .map { snap ->
                val now = System.currentTimeMillis()
                snap.toObjects(RoomInvitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .filter { it.status == "PENDING" && it.expiresAtMs > now }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun sendSeatInvitation(roomId: String, roomTitle: String, seatIndex: Int, fromProfile: UserProfile, targetUserId: String, targetUserName: String): Result<String> = runCatching {
        val uid = requireUid()
        db.collection("room_invitations").document().set(
            mapOf(
                "roomId" to roomId,
                "roomTitle" to roomTitle.take(60),
                "seatIndex" to seatIndex.toLong(),
                "fromUserId" to uid,
                "fromUserName" to fromProfile.displayName.take(40),
                "toUserId" to targetUserId,
                "toUserName" to targetUserName.take(40),
                "status" to "PENDING",
                "expiresAtMs" to System.currentTimeMillis() + 30_000L,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Seat #${seatIndex + 1} invitation sent to $targetUserName!"
    }

    suspend fun respondSeatInvitation(invite: RoomInvitation, accept: Boolean, profile: UserProfile): Result<String> = runCatching {
        requireUid()
        db.collection("room_invitations").document(invite.id).update("status", if (accept) "ACCEPTED" else "REJECTED").await()
        if (accept) {
            atomicTakeSeat(invite.roomId, invite.seatIndex.toInt(), profile).getOrThrow()
            "Accepted invitation to Seat #${invite.seatIndex + 1}!"
        } else {
            "Invitation declined."
        }
    }

    // --- Extended Gift Sending (Exact 6 Categories + Server-Checked Coin Deduction) ---
    suspend fun sendExtendedGift(
        room: PartyRoom,
        sender: UserProfile,
        gift: ExtendedGiftItem,
        quantity: Int,
        recipientId: String,
        recipientName: String,
    ): Result<String> = runCatching {
        val uid = requireUid()
        val totalCost = gift.coinCost * quantity.coerceIn(1, 99)
        require(totalCost <= 500_000L) { "Maximum single gift combo is 500,000 Star Coins." }
        require(sender.coins >= totalCost) { "Not enough coins! Need $totalCost Star Coins." }
        val batch = db.batch()
        val newXp = sender.xp + (totalCost / 2L).coerceAtLeast(5L)
        val isSelfGift = recipientId.isBlank() || recipientId == uid
        val safeTargetId = recipientId.ifBlank { uid }
        val senderUpdates = mutableMapOf<String, Any>(
            "coins" to (sender.coins - totalCost),
            "giftsSent" to (sender.giftsSent + totalCost),
            "xp" to newXp,
            "level" to maxOf(sender.level, calculateLevel(newXp).toLong()),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (isSelfGift) {
            senderUpdates["giftsReceived"] = sender.giftsReceived + totalCost
            senderUpdates["diamonds"] = sender.diamonds + totalCost
        }
        batch.update(db.collection("users").document(uid), senderUpdates)
        if (!isSelfGift) {
            val recipientRef = db.collection("users").document(safeTargetId)
            val recipientSnap = runCatching { recipientRef.get().await() }.getOrNull()
            if (recipientSnap != null && recipientSnap.exists()) {
                val safeBump = totalCost.coerceAtMost(500_000L)
                val safeXp = (safeBump / 4L).coerceAtLeast(2L).coerceAtMost(500_000L)
                batch.update(
                    recipientRef,
                    mapOf(
                        "giftsReceived" to FieldValue.increment(safeBump),
                        "diamonds" to FieldValue.increment(safeBump),
                        "xp" to FieldValue.increment(safeXp),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
        }
        batch.update(
            db.collection("rooms").document(room.id),
            mapOf(
                "totalGiftValue" to (room.totalGiftValue + totalCost),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        val comboText = if (quantity > 1) "${gift.emoji} ${gift.name} x$quantity" else "${gift.emoji} ${gift.name}"
        batch.set(
            db.collection("rooms").document(room.id).collection("messages").document(),
            mapOf(
                "roomId" to room.id,
                "senderId" to uid,
                "senderName" to sender.displayName.take(40),
                "senderLevel" to sender.safeLevel.toLong(),
                "msgType" to MessageType.GIFT.name,
                "text" to "sent $comboText to $recipientName!".take(240),
                "giftName" to gift.name.take(40),
                "giftCoins" to totalCost,
                "recipientId" to safeTargetId.take(128),
                "recipientName" to recipientName.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.set(
            db.collection("gift_transactions").document(),
            mapOf(
                "roomId" to room.id,
                "senderId" to uid,
                "senderName" to sender.displayName.take(40),
                "receiverId" to recipientId,
                "receiverName" to recipientName.take(40),
                "giftId" to gift.id,
                "giftName" to gift.name,
                "category" to gift.category.name,
                "quantity" to quantity.toLong(),
                "coinCost" to totalCost,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.set(
            db.collection("users").document(uid).collection("gifts").document(),
            mapOf(
                "userId" to uid,
                "roomId" to room.id,
                "giftName" to comboText.take(48),
                "coinCost" to totalCost,
                "direction" to GiftDirection.SENT.name,
                "counterpartyName" to recipientName.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.commit().await()
        "Sent $comboText to $recipientName!"
    }

    // --- Room Games (Greedy, Teen Patti, Roulette, Fruit Party, Monkey King) ---
    fun observeGameHistory(roomId: String): Flow<List<GameSessionRecord>> =
        db.collection("game_sessions").whereEqualTo("roomId", roomId).limit(30).snapshots()
            .map { snap ->
                snap.toObjects(GameSessionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun playRoomGame(roomId: String, profile: UserProfile, game: RoomGameType, betCoins: Long): Result<GameSessionRecord> = runCatching {
        val uid = requireUid()
        require(betCoins >= game.minBet) { "Minimum bet for ${game.title} is ${game.minBet} coins." }
        require(profile.coins >= betCoins) { "Not enough coins for this bet." }
        val roll = Random.nextInt(100)
        val (won, mult, summary) = when (game) {
            RoomGameType.GREEDY -> when {
                roll < 5 -> Triple(true, 10L, "👑 Golden Crown HIT! 10x Jackpot")
                roll < 22 -> Triple(true, 3L, "🍗 Feast Winner! 3x Multiplier")
                roll < 42 -> Triple(true, 2L, "🥗 Fresh Win! 2x Coins")
                else -> Triple(false, 0L, "House caught the shark this round.")
            }
            RoomGameType.TEEN_PATTI -> when {
                roll < 10 -> Triple(true, 5L, "🃏 Trail of Aces! 5x Win")
                roll < 44 -> Triple(true, 2L, "🃏 Higher Hand beats Dealer! 2x")
                else -> Triple(false, 0L, "Dealer showed a stronger sequence.")
            }
            RoomGameType.ROULETTE -> when {
                roll < 8 -> Triple(true, 6L, "🟡 Gold 0 Jackpot! 6x Payout")
                roll < 45 -> Triple(true, 2L, "🔴 Crimson Sector hit! 2x")
                else -> Triple(false, 0L, "Wheel stopped on opposite sector.")
            }
            RoomGameType.FRUIT_PARTY -> when {
                roll < 7 -> Triple(true, 8L, "🍒🍒🍒 Triple Cherry Jackpot 8x!")
                roll < 43 -> Triple(true, 2L, "🍊🍋 Double Match! 2x")
                else -> Triple(false, 0L, "No matching fruit line.")
            }
            RoomGameType.MONKEY_KING -> when {
                roll < 4 -> Triple(true, 12L, "🐒 Staff of Legend! 12x Mega Win")
                roll < 38 -> Triple(true, 2L, "🐒 Beat the Palace Guard! 2x")
                else -> Triple(false, 0L, "The guard blocked the golden strike.")
            }
        }
        val payout = (betCoins * mult).coerceAtMost(betCoins + 1000L) // Respect Firestore coin update bound
        val nextCoins = (profile.coins - betCoins + payout).coerceAtLeast(0L)
        val batch = db.batch()
        batch.update(
            db.collection("users").document(uid),
            mapOf(
                "coins" to nextCoins,
                "gamesWon" to (if (won) profile.gamesWon + 1L else profile.gamesWon),
                "xp" to (profile.xp + if (won) 20L else 5L),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        val recRef = db.collection("game_sessions").document()
        val record = GameSessionRecord(
            id = recRef.id,
            roomId = roomId,
            userId = uid,
            userName = profile.displayName,
            gameType = game.name,
            betCoins = betCoins,
            payoutCoins = payout,
            won = won,
            resultSummary = summary,
        )
        batch.set(
            recRef,
            mapOf(
                "roomId" to roomId,
                "userId" to uid,
                "userName" to profile.displayName.take(40),
                "gameType" to game.name,
                "betCoins" to betCoins,
                "payoutCoins" to payout,
                "won" to won,
                "resultSummary" to summary,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.set(
            db.collection("game_transactions").document(),
            mapOf(
                "userId" to uid,
                "roomId" to roomId,
                "gameType" to game.name,
                "deltaCoins" to (payout - betCoins),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.commit().await()
        postSystemMessage(roomId, profile, "${game.emoji} ${game.title}: ${profile.displayName} ${if (won) "WON +${payout}!" else "played (${betCoins} coins)."}")
        record
    }

    // --- Playlist / Music Requests ---
    fun observePlaylist(roomId: String): Flow<List<MusicPlaylistItem>> =
        db.collection("music_playlists").whereEqualTo("roomId", roomId).limit(40).snapshots()
            .map { it.toObjects(MusicPlaylistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun requestPlaylistTrack(roomId: String, title: String, requestedBy: String): Result<String> = runCatching {
        requireUid()
        db.collection("music_playlists").document().set(
            mapOf(
                "roomId" to roomId,
                "title" to title.trim().take(80),
                "sourceUrl" to "",
                "requestedBy" to requestedBy.take(40),
                "approved" to true,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Added '$title' to the room playlist!"
    }

    suspend fun removePlaylistTrack(trackId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("music_playlists").document(trackId).delete().await()
    }

    // --- Room Settings Edit, Announcement, Blacklist, Reports ---
    suspend fun updateRoomMetadata(
        roomId: String,
        title: String,
        announcement: String,
        welcomeMessage: String,
        privacy: ExtendedRoomPrivacy,
        password: String,
    ): Result<String> = runCatching {
        requireUid()
        val updates = buildMap<String, Any> {
            put("title", title.trim().take(60))
            put("announcement", announcement.trim().take(160))
            put("welcomeMessage", welcomeMessage.trim().take(160))
            put("privacy", privacy.name)
            if (privacy == ExtendedRoomPrivacy.PASSWORD && password.isNotBlank()) {
                put("passwordHash", hashRoomPassword(password))
            }
            put("updatedAt", FieldValue.serverTimestamp())
        }
        db.collection("rooms").document(roomId).update(updates).await()
        db.collection("room_announcements").document().set(
            mapOf("roomId" to roomId, "authorId" to requireUid(), "text" to announcement.trim().take(160), "createdAt" to FieldValue.serverTimestamp())
        ).await()
        "Room settings updated!"
    }

    fun observeBlacklist(roomId: String): Flow<List<RoomBlacklistEntry>> =
        db.collection("room_blacklist").whereEqualTo("roomId", roomId).limit(50).snapshots()
            .map { it.toObjects(RoomBlacklistEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(emptyList())
            }

    suspend fun addToBlacklist(roomId: String, targetUserId: String, targetName: String, reason: String): Result<String> = runCatching {
        val uid = requireUid()
        db.collection("room_blacklist").document("${roomId}_$targetUserId").set(
            mapOf(
                "roomId" to roomId,
                "userId" to targetUserId,
                "displayName" to targetName.take(40),
                "reason" to reason.trim().ifBlank { "Violation of room rules" }.take(120),
                "addedBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "$targetName added to room blacklist."
    }

    suspend fun removeFromBlacklist(docId: String): Result<String> = runCatching {
        requireUid()
        db.collection("room_blacklist").document(docId).delete().await()
        "Removed from blacklist."
    }

    suspend fun submitRoomReport(roomId: String, reason: String): Result<String> = runCatching {
        val uid = requireUid()
        db.collection("room_reports").document().set(
            mapOf(
                "roomId" to roomId,
                "reporterId" to uid,
                "reason" to reason.trim().ifBlank { "Reported from live audio room" }.take(160),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        "Room report submitted to Admin Team."
    }

    suspend fun postSystemMessage(roomId: String, actor: UserProfile, text: String) {
        runCatching {
            db.collection("rooms").document(roomId).collection("messages").document().set(
                mapOf(
                    "roomId" to roomId,
                    "senderId" to actor.userId,
                    "senderName" to actor.displayName.take(40),
                    "senderLevel" to actor.safeLevel.toLong(),
                    "msgType" to MessageType.SYSTEM.name,
                    "text" to text.take(240),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    private suspend fun logActivity(roomId: String, actorName: String, action: String, detail: String) {
        runCatching {
            db.collection("room_activity_logs").document().set(
                mapOf(
                    "roomId" to roomId,
                    "actorId" to requireUid(),
                    "actorName" to actorName.take(40),
                    "action" to action.take(32),
                    "detail" to detail.take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }
}
