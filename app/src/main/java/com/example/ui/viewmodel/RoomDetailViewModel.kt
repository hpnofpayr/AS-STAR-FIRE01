package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AgoraVoiceEngine
import com.example.audio.AgoraVoiceState
import com.example.data.GiftCatalogItem
import com.example.data.MessageType
import com.example.data.PartyRoom
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.RoomThemeKey
import com.example.data.StarFireRepository
import com.example.data.UserProfile
import com.example.data.friendlyFirestoreMessage
import com.example.ui.state.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class RoomDetailViewModel(
    private val repository: StarFireRepository,
    val roomId: String,
    val currentUserId: String,
    private val voiceEngine: AgoraVoiceEngine? = null,
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _activeGiftBanner = MutableStateFlow<RoomMessage?>(null)
    val activeGiftBanner: StateFlow<RoomMessage?> = _activeGiftBanner.asStateFlow()

    private val _floatingEmoji = MutableStateFlow<String?>(null)
    val floatingEmoji: StateFlow<String?> = _floatingEmoji.asStateFlow()

    private val fallbackVoiceState = MutableStateFlow(
        AgoraVoiceState(
            isConfigured = AgoraVoiceEngine.isConfigured(),
            statusText = if (AgoraVoiceEngine.isConfigured()) "Voice ready" else "Agora key pending"
        )
    )

    /** Real-time Agora RTC voice connection, participant, speaker, and network quality state. */
    val voiceState: StateFlow<AgoraVoiceState> = voiceEngine?.state ?: fallbackVoiceState.asStateFlow()

    private val seenGiftIds = mutableSetOf<String>()
    private val seenReactionIds = mutableSetOf<String>()
    private var hasInitializedMessages = false
    private var lastSyncedSeat: RoomSeat? = null
    private var lastHasMicPermission = false

    val roomState: StateFlow<UiState<PartyRoom?>> =
        repository.observeRoom(roomId)
            .map<PartyRoom?, UiState<PartyRoom?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = StarFireViewModel.unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing room $roomId", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load room")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val seatsState: StateFlow<UiState<List<RoomSeat>>> =
        repository.observeRoomSeats(roomId)
            .map<List<RoomSeat>, UiState<List<RoomSeat>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = StarFireViewModel.unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing seats $roomId", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load mic seats")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val messagesState: StateFlow<UiState<List<RoomMessage>>> =
        repository.observeRoomMessages(roomId)
            .map<List<RoomMessage>, UiState<List<RoomMessage>>> { messages ->
                if (!hasInitializedMessages) {
                    hasInitializedMessages = true
                    messages.forEach {
                        if (it.msgType == MessageType.GIFT.name) seenGiftIds.add(it.id)
                        if (it.msgType == MessageType.REACTION.name) seenReactionIds.add(it.id)
                    }
                } else {
                    messages.lastOrNull {
                        it.msgType == MessageType.GIFT.name && it.id.isNotBlank() && seenGiftIds.add(it.id)
                    }?.let { showGiftBanner(it) }

                    messages.lastOrNull {
                        it.msgType == MessageType.REACTION.name && it.id.isNotBlank() && seenReactionIds.add(it.id)
                    }?.let { showFloatingEmoji(it.text) }
                }
                UiState.Success(messages.filter { it.msgType != MessageType.REACTION.name })
            }
            .catch { error ->
                val firestoreError = StarFireViewModel.unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing messages $roomId", firestoreError ?: error)
                emit(UiState.Error(friendlyFirestoreMessage(error, "Unable to load room chat")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    init {
        viewModelScope.launch { repository.updateActiveCount(roomId, +1L) }
    }

    // --- Agora Voice Channel Management (Lifecycle-Safe Inside ViewModel) ---

    fun connectVoiceChannel(hasMicPermission: Boolean) {
        lastHasMicPermission = hasMicPermission
        val engine = voiceEngine ?: return
        if (currentUserId.isBlank() || roomId.isBlank()) return
        if (!voiceState.value.isConfigured) return
        val seat = lastSyncedSeat
        val isSeated = seat != null
        val micLive = seat != null && !seat.micMuted
        engine.joinRoom(
            roomId = roomId,
            userId = currentUserId,
            asBroadcaster = isSeated && hasMicPermission,
            muted = !micLive || !hasMicPermission
        )
    }

    fun syncVoiceSeatAndMic(seat: RoomSeat?, hasMicPermission: Boolean) {
        lastSyncedSeat = seat
        lastHasMicPermission = hasMicPermission
        val engine = voiceEngine ?: return
        val isSeated = seat != null
        val micLive = seat != null && !seat.micMuted
        val canBroadcast = isSeated && hasMicPermission
        engine.applyRoleAndMute(asBroadcaster = canBroadcast, muted = !micLive || !hasMicPermission)
    }

    fun toggleSpeakerphone() {
        val engine = voiceEngine ?: return
        val speakerOn = engine.toggleSpeakerphone()
        _events.tryEmit(if (speakerOn) "Speakerphone ON" else "Earpiece ON")
    }

    fun toggleDeafen() {
        val engine = voiceEngine ?: return
        val deafened = engine.toggleDeafen()
        _events.tryEmit(if (deafened) "Room audio muted" else "Room audio restored")
    }

    fun retryVoiceConnection(hasMicPermission: Boolean) {
        lastHasMicPermission = hasMicPermission
        val engine = voiceEngine ?: return
        engine.clearError()
        if (!voiceState.value.isConfigured) {
            _events.tryEmit("Add AGORA_APP_ID in AI Studio Secrets to enable live voice.")
            return
        }
        engine.retryJoin(roomId = roomId, userId = currentUserId)
        _events.tryEmit("Reconnecting HD voice…")
    }

    fun consumeVoiceError() {
        voiceEngine?.clearError()
    }

    fun disconnectVoiceChannel() {
        voiceEngine?.leaveRoom()
    }

    // --- Live Room Effects & Chat ---

    private fun showGiftBanner(message: RoomMessage) {
        _activeGiftBanner.value = message
        viewModelScope.launch {
            delay(3200L)
            if (_activeGiftBanner.value?.id == message.id) _activeGiftBanner.value = null
        }
    }

    private fun showFloatingEmoji(emoji: String) {
        _floatingEmoji.value = emoji
        viewModelScope.launch {
            delay(1800L)
            if (_floatingEmoji.value == emoji) _floatingEmoji.value = null
        }
    }

    fun sendChat(profile: UserProfile, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.sendRoomMessage(roomId, profile, clean, MessageType.CHAT)
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Failed to send message")) }
        }
    }

    fun sendReaction(profile: UserProfile, emoji: String) {
        showFloatingEmoji(emoji)
        viewModelScope.launch {
            repository.sendRoomMessage(roomId, profile, emoji, MessageType.REACTION)
        }
    }

    fun rollRoomDice(profile: UserProfile) {
        val rolled = Random.nextInt(1, 7)
        viewModelScope.launch {
            repository.sendRoomMessage(roomId, profile, "rolled a Star Dice and got [$rolled]!", MessageType.GAME)
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Dice roll failed")) }
        }
    }

    fun switchTheme(themeKey: RoomThemeKey) {
        viewModelScope.launch {
            repository.updateRoomTheme(roomId, themeKey)
                .onSuccess { _events.tryEmit("Stage theme set to ${themeKey.label}") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Theme update failed")) }
        }
    }

    fun togglePk(active: Boolean) {
        viewModelScope.launch {
            repository.togglePkBattle(roomId, active)
                .onSuccess { _events.tryEmit(if (active) "PK Party Battle STARTED!" else "PK Battle ended.") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "PK update failed")) }
        }
    }

    fun votePk(isRed: Boolean, currentScore: Long) {
        viewModelScope.launch {
            repository.votePkTeam(roomId, isRed, currentScore)
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Cheer failed")) }
        }
    }

    fun takeSeat(seatIndex: Int, profile: UserProfile, currentSeats: List<RoomSeat>) {
        viewModelScope.launch {
            val previousSeat = currentSeats.firstOrNull { it.occupantId == currentUserId && it.seatIndex.toInt() != seatIndex }
            if (previousSeat != null) repository.leaveSeat(roomId, previousSeat.seatIndex.toInt())
            repository.takeSeat(roomId, seatIndex, profile)
                .onSuccess {
                    voiceEngine?.applyRoleAndMute(asBroadcaster = lastHasMicPermission, muted = true)
                    _events.tryEmit("You took Mic Seat ${seatIndex + 1}")
                }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not take seat")) }
        }
    }

    fun leaveSeat(seatIndex: Int) {
        // Immediately demote to audience on Agora before Firestore finishes
        voiceEngine?.applyRoleAndMute(asBroadcaster = false, muted = true)
        lastSyncedSeat = null
        viewModelScope.launch {
            repository.leaveSeat(roomId, seatIndex)
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not leave seat")) }
        }
    }

    fun toggleMic(seat: RoomSeat) {
        val nextMuted = !seat.micMuted
        // Optimistic instant Agora mic mute/unmute for zero latency
        voiceEngine?.applyRoleAndMute(
            asBroadcaster = lastHasMicPermission,
            muted = nextMuted || !lastHasMicPermission
        )
        viewModelScope.launch {
            repository.setSeatMicState(roomId, seat.seatIndex.toInt(), nextMuted, !nextMuted)
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Mic toggle failed")) }
        }
    }

    fun updateSpeakingStatus(seat: RoomSeat, isSpeakingNow: Boolean) {
        if (seat.micMuted || seat.speaking == isSpeakingNow) return
        viewModelScope.launch {
            repository.setSeatMicState(roomId, seat.seatIndex.toInt(), false, isSpeakingNow)
        }
    }

    fun toggleSeatLock(seat: RoomSeat) {
        viewModelScope.launch {
            val nextLocked = !seat.seatLocked
            repository.toggleSeatLock(roomId, seat.seatIndex.toInt(), nextLocked)
                .onSuccess { _events.tryEmit(if (nextLocked) "Seat locked" else "Seat unlocked") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not update seat")) }
        }
    }

    fun setMusicState(title: String, playing: Boolean) {
        viewModelScope.launch {
            repository.updateRoomMusic(roomId, title, playing)
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not sync room music")) }
        }
    }

    fun setYouTubeVideo(videoId: String, title: String) {
        viewModelScope.launch {
            repository.updateRoomYouTube(roomId, videoId, title)
                .onSuccess {
                    if (videoId.isBlank()) _events.tryEmit("YouTube cleared from room.")
                    else _events.tryEmit("YouTube video shared in room!")
                }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not share YouTube video")) }
        }
    }

    fun changeSeatCount(hostId: String, newSeatCount: Int, currentSeats: List<RoomSeat>) {
        viewModelScope.launch {
            repository.updateRoomSeatCount(
                roomId = roomId,
                hostId = hostId,
                newSeatCount = newSeatCount,
                existingSeatIndices = currentSeats.map { it.seatIndex.toInt() }.toSet()
            )
                .onSuccess { _events.tryEmit("Room updated to $newSeatCount seats!") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not change seat count")) }
        }
    }

    fun bulkSetSeatLock(seats: List<RoomSeat>, lock: Boolean) {
        viewModelScope.launch {
            repository.bulkSetSeatLock(roomId, seats, lock)
                .onSuccess { _events.tryEmit(if (lock) "All open seats locked." else "All seats unlocked.") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Seat update failed")) }
        }
    }

    fun sendGift(
        room: PartyRoom,
        sender: UserProfile,
        gift: GiftCatalogItem,
        multiplier: Int,
        recipientId: String,
        recipientName: String,
    ) {
        viewModelScope.launch {
            repository.sendGift(room, sender, gift, multiplier, recipientId, recipientName)
                .onSuccess {
                    val label = if (multiplier > 1) "${gift.name} x$multiplier" else gift.name
                    _events.tryEmit("Sent $label to $recipientName!")
                }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Gift could not be sent")) }
        }
    }

    fun endRoom(onEnded: () -> Unit) {
        disconnectVoiceChannel()
        viewModelScope.launch {
            repository.endRoom(roomId)
                .onSuccess {
                    _events.tryEmit("Room ended.")
                    onEnded()
                }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not end room")) }
        }
    }

    fun leaveRoom() {
        disconnectVoiceChannel()
        val currentSeats = (seatsState.value as? UiState.Success)?.data.orEmpty()
        val mySeat = currentSeats.firstOrNull { it.occupantId == currentUserId }
        viewModelScope.launch {
            if (mySeat != null && mySeat.seatIndex != 0L) repository.leaveSeat(roomId, mySeat.seatIndex.toInt())
            repository.updateActiveCount(roomId, -1L)
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine?.release()
    }

    companion object {
        private const val TAG = "RoomDetailVM"
    }
}
