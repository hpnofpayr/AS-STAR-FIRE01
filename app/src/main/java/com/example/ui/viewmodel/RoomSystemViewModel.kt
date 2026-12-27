package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExtendedGiftItem
import com.example.data.ExtendedRoomPrivacy
import com.example.data.FullCreateRoomRequest
import com.example.data.GameSessionRecord
import com.example.data.MusicPlaylistItem
import com.example.data.PartyRoom
import com.example.data.RoomBlacklistEntry
import com.example.data.RoomGameType
import com.example.data.RoomInvitation
import com.example.data.RoomMemberRecord
import com.example.data.RoomModeratorRecord
import com.example.data.RoomRole
import com.example.data.RoomSettingsConfig
import com.example.data.RoomSystemRepository
import com.example.data.UserProfile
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
class RoomSystemViewModel(
    private val repo: RoomSystemRepository,
    val currentUserId: String,
    private val onFeedback: (String) -> Unit,
) : ViewModel() {

    private val _busy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _activeRoomId = MutableStateFlow("")
    fun bindRoom(roomId: String) {
        _activeRoomId.value = roomId
    }

    val settings: StateFlow<RoomSettingsConfig> =
        repo.observeRoomSettings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), RoomSettingsConfig())

    val incomingInvitations: StateFlow<List<RoomInvitation>> =
        repo.observeIncomingInvitations(currentUserId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val roomMembers: StateFlow<List<RoomMemberRecord>> =
        _activeRoomId.flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeRoomMembers(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val moderators: StateFlow<List<RoomModeratorRecord>> =
        _activeRoomId.flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeModerators(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val playlist: StateFlow<List<MusicPlaylistItem>> =
        _activeRoomId.flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observePlaylist(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val blacklist: StateFlow<List<RoomBlacklistEntry>> =
        _activeRoomId.flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeBlacklist(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val gameHistory: StateFlow<List<GameSessionRecord>> =
        _activeRoomId.flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeGameHistory(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun verifyPassword(raw: String, hash: String): Boolean = repo.verifyPassword(raw, hash)

    private fun runMsg(block: suspend () -> Result<String>, onOk: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            val res = block()
            _busy.value = false
            res.onSuccess { msg ->
                if (msg.isNotBlank()) onFeedback(msg)
                onOk()
            }.onFailure { err ->
                onFeedback(friendlyFirestoreMessage(err, err.localizedMessage ?: "Action failed."))
            }
        }
    }

    fun createFullRoom(req: FullCreateRoomRequest, profile: UserProfile?, onCreated: (String) -> Unit) {
        val p = profile ?: return onFeedback("Profile is still syncing.")
        viewModelScope.launch {
            _busy.value = true
            val res = repo.createFullRoom(req, p)
            _busy.value = false
            res.onSuccess { id ->
                onFeedback("Room '${req.title}' is LIVE!")
                onCreated(id)
            }.onFailure { err ->
                onFeedback(friendlyFirestoreMessage(err, err.localizedMessage ?: "Could not create room."))
            }
        }
    }

    fun saveSettings(config: RoomSettingsConfig) = runMsg({ repo.saveRoomSettings(config) })

    fun joinPresence(roomId: String, profile: UserProfile, isHost: Boolean) {
        viewModelScope.launch { repo.joinRoomPresence(roomId, profile, isHost) }
    }

    fun leavePresence(roomId: String) {
        viewModelScope.launch { repo.leaveRoomPresence(roomId) }
    }

    fun atomicTakeSeat(roomId: String, seatIndex: Int, profile: UserProfile) =
        runMsg({ repo.atomicTakeSeat(roomId, seatIndex, profile) })

    fun releaseSeatSession(roomId: String, seatIndex: Int) {
        viewModelScope.launch { repo.releaseSeatSession(roomId, seatIndex) }
    }

    fun assignModerator(roomId: String, targetUserId: String, targetName: String, role: RoomRole) =
        runMsg({ repo.assignModerator(roomId, targetUserId, targetName, role) })

    fun transferHost(roomId: String, newHost: UserProfile, currentHost: UserProfile) =
        runMsg({ repo.transferHost(roomId, newHost, currentHost) })

    fun sendSeatInvitation(roomId: String, roomTitle: String, seatIndex: Int, from: UserProfile, targetId: String, targetName: String) =
        runMsg({ repo.sendSeatInvitation(roomId, roomTitle, seatIndex, from, targetId, targetName) })

    fun respondInvitation(invite: RoomInvitation, accept: Boolean, profile: UserProfile, onAcceptedRoom: (String) -> Unit = {}) {
        runMsg({ repo.respondSeatInvitation(invite, accept, profile) }) {
            if (accept) onAcceptedRoom(invite.roomId)
        }
    }

    fun sendExtendedGift(
        room: PartyRoom,
        sender: UserProfile,
        gift: ExtendedGiftItem,
        qty: Int,
        receiverId: String,
        receiverName: String,
        onDone: () -> Unit = {},
    ) = runMsg({ repo.sendExtendedGift(room, sender, gift, qty, receiverId, receiverName) }, onDone)

    fun playGame(roomId: String, profile: UserProfile, game: RoomGameType, bet: Long, onResult: (GameSessionRecord) -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            val res = repo.playRoomGame(roomId, profile, game, bet)
            _busy.value = false
            res.onSuccess { rec ->
                onResult(rec)
                onFeedback(if (rec.won) "${game.title}: Won +${rec.payoutCoins} coins!" else "${game.title}: ${rec.resultSummary}")
            }.onFailure { err ->
                onFeedback(friendlyFirestoreMessage(err, err.localizedMessage ?: "Game round failed."))
            }
        }
    }

    fun requestTrack(roomId: String, title: String, requestedBy: String) =
        runMsg({ repo.requestPlaylistTrack(roomId, title, requestedBy) })

    fun removeTrack(trackId: String) {
        viewModelScope.launch { repo.removePlaylistTrack(trackId) }
    }

    fun updateRoomSettings(roomId: String, title: String, announcement: String, welcome: String, privacy: ExtendedRoomPrivacy, pin: String) =
        runMsg({ repo.updateRoomMetadata(roomId, title, announcement, welcome, privacy, pin) })

    fun blacklistUser(roomId: String, userId: String, name: String, reason: String) =
        runMsg({ repo.addToBlacklist(roomId, userId, name, reason) })

    fun unblacklist(docId: String) = runMsg({ repo.removeFromBlacklist(docId) })

    fun reportRoom(roomId: String, reason: String) = runMsg({ repo.submitRoomReport(roomId, reason) })

    fun postSystemNotice(roomId: String, actor: UserProfile, text: String) {
        viewModelScope.launch { repo.postSystemMessage(roomId, actor, text) }
    }
}
