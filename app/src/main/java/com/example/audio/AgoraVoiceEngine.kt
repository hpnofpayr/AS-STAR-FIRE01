package com.example.audio

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class VoiceNetworkQuality {
    UNKNOWN,
    EXCELLENT,
    GOOD,
    FAIR,
    POOR,
}

data class AgoraVoiceState(
    val isConfigured: Boolean = false,
    val isConnecting: Boolean = false,
    val isJoined: Boolean = false,
    val isBroadcaster: Boolean = false,
    val isMuted: Boolean = true,
    val isDeafened: Boolean = false,
    val speakerphoneOn: Boolean = true,
    val channelName: String = "",
    val localUid: Int = 0,
    val remoteUserUids: Set<Int> = emptySet(),
    val remoteMutedUids: Set<Int> = emptySet(),
    val activeSpeakerUids: Set<Int> = emptySet(),
    val localAudioLevel: Float = 0f,
    val networkQuality: VoiceNetworkQuality = VoiceNetworkQuality.UNKNOWN,
    val statusText: String = "",
    val errorMessage: String? = null,
) {
    val remoteUserCount: Int get() = remoteUserUids.size
    val totalParticipantCount: Int get() = if (isJoined) remoteUserUids.size + 1 else 0
}

/**
 * Thread-safe wrapper around Agora Voice SDK (RTC v4) for real-time audio party rooms.
 * Reads credentials strictly from BuildConfig (configured via AI Studio Secrets / .env).
 * Owned by RoomDetailViewModel so audio connections survive Compose recompositions & rotation.
 */
class AgoraVoiceEngine(context: Context) {

    private val appContext = context.applicationContext
    @Volatile private var rtcEngine: RtcEngine? = null
    @Volatile private var currentChannel: String? = null
    @Volatile private var lastUserId: String = ""
    @Volatile private var lastDesiredBroadcaster = false
    @Volatile private var lastDesiredMuted = true

    private val _state = MutableStateFlow(
        AgoraVoiceState(
            isConfigured = isConfigured(),
            statusText = if (isConfigured()) "Voice ready" else "Agora key pending"
        )
    )
    val state: StateFlow<AgoraVoiceState> = _state.asStateFlow()

    private val eventHandler = object : IRtcEngineEventHandler() {
        override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
            _state.update {
                it.copy(
                    isConnecting = false,
                    isJoined = true,
                    localUid = uid,
                    channelName = channel.orEmpty(),
                    statusText = "HD Voice Live",
                    errorMessage = null
                )
            }
            applyRoleAndMute(lastDesiredBroadcaster, lastDesiredMuted)
            if (_state.value.isDeafened) {
                runCatching { rtcEngine?.muteAllRemoteAudioStreams(true) }
            }
        }

        override fun onRejoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
            _state.update {
                it.copy(
                    isConnecting = false,
                    isJoined = true,
                    localUid = uid,
                    channelName = channel.orEmpty(),
                    statusText = "HD Voice Live",
                    errorMessage = null
                )
            }
            applyRoleAndMute(lastDesiredBroadcaster, lastDesiredMuted)
        }

        override fun onLeaveChannel(stats: RtcStats?) {
            _state.update {
                it.copy(
                    isConnecting = false,
                    isJoined = false,
                    channelName = "",
                    remoteUserUids = emptySet(),
                    remoteMutedUids = emptySet(),
                    activeSpeakerUids = emptySet(),
                    localAudioLevel = 0f,
                    networkQuality = VoiceNetworkQuality.UNKNOWN,
                    statusText = if (it.isConfigured) "Voice ready" else "Agora key pending"
                )
            }
        }

        override fun onUserJoined(uid: Int, elapsed: Int) {
            _state.update { it.copy(remoteUserUids = it.remoteUserUids + uid) }
        }

        override fun onUserOffline(uid: Int, reason: Int) {
            _state.update {
                it.copy(
                    remoteUserUids = it.remoteUserUids - uid,
                    remoteMutedUids = it.remoteMutedUids - uid,
                    activeSpeakerUids = it.activeSpeakerUids - uid
                )
            }
        }

        override fun onUserMuteAudio(uid: Int, muted: Boolean) {
            _state.update {
                val updated = if (muted) it.remoteMutedUids + uid else it.remoteMutedUids - uid
                it.copy(
                    remoteMutedUids = updated,
                    activeSpeakerUids = if (muted) it.activeSpeakerUids - uid else it.activeSpeakerUids
                )
            }
        }

        override fun onNetworkQuality(uid: Int, txQuality: Int, rxQuality: Int) {
            if (uid != 0) return
            val worst = maxOf(txQuality, rxQuality)
            val mapped = when (worst) {
                Constants.QUALITY_EXCELLENT -> VoiceNetworkQuality.EXCELLENT
                Constants.QUALITY_GOOD -> VoiceNetworkQuality.GOOD
                Constants.QUALITY_POOR, Constants.QUALITY_BAD -> VoiceNetworkQuality.FAIR
                Constants.QUALITY_VBAD, Constants.QUALITY_DOWN -> VoiceNetworkQuality.POOR
                else -> VoiceNetworkQuality.UNKNOWN
            }
            if (_state.value.networkQuality != mapped) {
                _state.update { it.copy(networkQuality = mapped) }
            }
        }

        override fun onAudioRouteChanged(routing: Int) {
            val isSpeaker = routing == Constants.AUDIO_ROUTE_SPEAKERPHONE
            _state.update { it.copy(speakerphoneOn = isSpeaker) }
        }

        override fun onAudioVolumeIndication(
            speakers: Array<out AudioVolumeInfo>?,
            totalVolume: Int
        ) {
            if (speakers == null) return
            val active = mutableSetOf<Int>()
            var localLevel = 0f
            for (info in speakers) {
                if (info.volume > 12) {
                    if (info.uid == 0) {
                        localLevel = (info.volume / 255f).coerceIn(0f, 1f)
                        active.add(_state.value.localUid)
                    } else {
                        active.add(info.uid)
                    }
                }
            }
            _state.update {
                it.copy(
                    activeSpeakerUids = active,
                    localAudioLevel = localLevel
                )
            }
        }

        override fun onConnectionStateChanged(state: Int, reason: Int) {
            val label = when (state) {
                Constants.CONNECTION_STATE_CONNECTED -> "HD Voice Live"
                Constants.CONNECTION_STATE_CONNECTING -> "Connecting voice…"
                Constants.CONNECTION_STATE_RECONNECTING -> "Reconnecting…"
                Constants.CONNECTION_STATE_FAILED -> "Voice failed ($reason)"
                Constants.CONNECTION_STATE_DISCONNECTED -> if (_state.value.isConfigured) "Voice ready" else "Agora key pending"
                else -> if (_state.value.isConfigured) "Voice ready" else "Agora key pending"
            }
            _state.update {
                it.copy(
                    isConnecting = state == Constants.CONNECTION_STATE_CONNECTING ||
                        state == Constants.CONNECTION_STATE_RECONNECTING,
                    isJoined = if (state == Constants.CONNECTION_STATE_FAILED || state == Constants.CONNECTION_STATE_DISCONNECTED) false else it.isJoined,
                    statusText = label,
                    errorMessage = if (state == Constants.CONNECTION_STATE_FAILED) {
                        "Agora connection failed (code $reason). Tap voice pill to retry."
                    } else if (state == Constants.CONNECTION_STATE_CONNECTED) {
                        null
                    } else it.errorMessage
                )
            }
        }

        override fun onTokenPrivilegeWillExpire(token: String?) {
            _state.update {
                it.copy(errorMessage = "Agora temp token expiring soon. Refresh it in Secrets.")
            }
        }

        override fun onError(err: Int) {
            Log.w(TAG, "Agora RTC error: $err")
            if (err == Constants.ERR_INVALID_APP_ID || err == Constants.ERR_INVALID_TOKEN || err == Constants.ERR_TOKEN_EXPIRED) {
                val msg = when (err) {
                    Constants.ERR_INVALID_APP_ID -> "Invalid AGORA_APP_ID. Update it in AI Studio Secrets."
                    Constants.ERR_TOKEN_EXPIRED -> "AGORA_TEMP_TOKEN expired. Refresh it in AI Studio Secrets."
                    else -> "Invalid Agora token. Enable App ID mode or set AGORA_TEMP_TOKEN."
                }
                _state.update {
                    it.copy(
                        isConnecting = false,
                        isJoined = false,
                        errorMessage = msg,
                        statusText = "Voice setup needed"
                    )
                }
            }
        }
    }

    @Synchronized
    private fun ensureEngine(): RtcEngine? {
        rtcEngine?.let { return it }
        val appId = safeAppId()
        if (appId == null) {
            _state.update {
                it.copy(
                    isConfigured = false,
                    isConnecting = false,
                    statusText = "Agora key pending",
                    errorMessage = null
                )
            }
            return null
        }
        return try {
            val config = RtcEngineConfig().apply {
                mContext = appContext
                mAppId = appId
                mEventHandler = eventHandler
            }
            val engine = RtcEngine.create(config)
            engine.setChannelProfile(Constants.CHANNEL_PROFILE_LIVE_BROADCASTING)
            engine.enableAudio()
            engine.setAudioProfile(Constants.AUDIO_PROFILE_MUSIC_STANDARD, Constants.AUDIO_SCENARIO_CHATROOM)
            engine.setDefaultAudioRoutetoSpeakerphone(true)
            engine.enableAudioVolumeIndication(250, 3, true)
            rtcEngine = engine
            _state.update { it.copy(isConfigured = true, errorMessage = null) }
            engine
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to initialize Agora RtcEngine", e)
            _state.update {
                it.copy(
                    isConfigured = false,
                    isConnecting = false,
                    statusText = "Voice unavailable",
                    errorMessage = "Audio engine unavailable on this device: ${e.message.orEmpty()}"
                )
            }
            null
        }
    }

    fun joinRoom(roomId: String, userId: String, asBroadcaster: Boolean, muted: Boolean) {
        val channel = sanitizeChannel(roomId)
        val uid = toAgoraUid(userId)
        lastUserId = userId
        lastDesiredBroadcaster = asBroadcaster
        lastDesiredMuted = muted

        if (currentChannel == channel && (_state.value.isJoined || _state.value.isConnecting)) {
            applyRoleAndMute(asBroadcaster, muted)
            return
        }

        // If switching rooms directly, cleanly leave the previous channel first.
        if (currentChannel != null && currentChannel != channel) {
            runCatching { rtcEngine?.leaveChannel() }
            _state.update {
                it.copy(
                    isJoined = false,
                    remoteUserUids = emptySet(),
                    remoteMutedUids = emptySet(),
                    activeSpeakerUids = emptySet(),
                    localAudioLevel = 0f
                )
            }
        }

        val engine = ensureEngine() ?: return
        val token = safeTempToken()
        currentChannel = channel

        val options = ChannelMediaOptions().apply {
            channelProfile = Constants.CHANNEL_PROFILE_LIVE_BROADCASTING
            clientRoleType = if (asBroadcaster) Constants.CLIENT_ROLE_BROADCASTER else Constants.CLIENT_ROLE_AUDIENCE
            autoSubscribeAudio = true
            publishMicrophoneTrack = asBroadcaster && !muted
        }

        val res = engine.joinChannel(token, channel, uid, options)
        if (res != 0) {
            Log.w(TAG, "joinChannel returned code $res")
            currentChannel = null
            _state.update {
                it.copy(
                    isConnecting = false,
                    isJoined = false,
                    statusText = "Join error ($res)",
                    errorMessage = "Could not join voice channel (code $res). Tap to retry."
                )
            }
        } else {
            _state.update {
                it.copy(
                    isConnecting = true,
                    localUid = uid,
                    channelName = channel,
                    isBroadcaster = asBroadcaster,
                    isMuted = muted || !asBroadcaster,
                    statusText = "Connecting voice…",
                    errorMessage = null
                )
            }
        }
    }

    fun retryJoin(roomId: String, userId: String = lastUserId) {
        if (userId.isBlank()) return
        currentChannel = null
        joinRoom(
            roomId = roomId,
            userId = userId,
            asBroadcaster = lastDesiredBroadcaster,
            muted = lastDesiredMuted
        )
    }

    fun applyRoleAndMute(asBroadcaster: Boolean, muted: Boolean) {
        lastDesiredBroadcaster = asBroadcaster
        lastDesiredMuted = muted
        val engine = rtcEngine ?: return
        val effectiveMuted = muted || !asBroadcaster
        val role = if (asBroadcaster) Constants.CLIENT_ROLE_BROADCASTER else Constants.CLIENT_ROLE_AUDIENCE
        try {
            engine.setClientRole(role)
            val opts = ChannelMediaOptions().apply {
                clientRoleType = role
                autoSubscribeAudio = true
                publishMicrophoneTrack = asBroadcaster && !muted
            }
            engine.updateChannelMediaOptions(opts)
            engine.muteLocalAudioStream(effectiveMuted)
            _state.update {
                it.copy(
                    isBroadcaster = asBroadcaster,
                    isMuted = effectiveMuted,
                    localAudioLevel = if (effectiveMuted) 0f else it.localAudioLevel
                )
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Failed updating role/mute", e)
        }
    }

    fun toggleSpeakerphone(): Boolean {
        val next = !_state.value.speakerphoneOn
        try {
            rtcEngine?.setEnableSpeakerphone(next)
            _state.update { it.copy(speakerphoneOn = next) }
        } catch (e: Throwable) {
            Log.w(TAG, "Failed toggling speakerphone", e)
        }
        return next
    }

    fun toggleDeafen(): Boolean {
        val next = !_state.value.isDeafened
        try {
            rtcEngine?.muteAllRemoteAudioStreams(next)
            _state.update {
                it.copy(
                    isDeafened = next,
                    activeSpeakerUids = if (next) emptySet() else it.activeSpeakerUids
                )
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Failed toggling remote audio mute", e)
        }
        return next
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun leaveRoom() {
        currentChannel = null
        try {
            rtcEngine?.leaveChannel()
        } catch (_: Throwable) {
        }
        _state.update {
            it.copy(
                isConnecting = false,
                isJoined = false,
                channelName = "",
                remoteUserUids = emptySet(),
                remoteMutedUids = emptySet(),
                activeSpeakerUids = emptySet(),
                localAudioLevel = 0f,
                networkQuality = VoiceNetworkQuality.UNKNOWN,
                statusText = if (it.isConfigured) "Voice ready" else "Agora key pending"
            )
        }
    }

    @Synchronized
    fun release() {
        leaveRoom()
        if (rtcEngine != null) {
            try {
                RtcEngine.destroy()
            } catch (_: Throwable) {
            }
            rtcEngine = null
        }
    }

    companion object {
        private const val TAG = "AgoraVoiceEngine"

        fun safeAppId(): String? {
            val raw = try {
                BuildConfig.AGORA_APP_ID.trim()
            } catch (_: Throwable) {
                ""
            }
            if (raw.isBlank() || raw.startsWith("YOUR_", ignoreCase = true) || raw.length < 16) {
                return null
            }
            return raw
        }

        fun safeTempToken(): String? {
            val raw = try {
                BuildConfig.AGORA_TEMP_TOKEN.trim()
            } catch (_: Throwable) {
                ""
            }
            if (raw.isBlank() || raw.startsWith("YOUR_", ignoreCase = true)) {
                return null
            }
            // Guard against accidentally pasting a private App Certificate or server key instead of an RTC token.
            if (com.example.security.SafeDataSanitizer.looksLikePrivateServerSecret(raw)) {
                Log.w(TAG, "AGORA_TEMP_TOKEN appears to be a private secret/App Certificate rather than an RTC token; joining in App ID mode.")
                return null
            }
            return raw
        }

        fun isConfigured(): Boolean = safeAppId() != null

        fun sanitizeChannel(roomId: String): String {
            return roomId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64).ifBlank { "starfire_lobby" }
        }

        fun toAgoraUid(userId: String): Int {
            val raw = userId.hashCode() and 0x7FFFFFFF
            return if (raw == 0) 1 else raw
        }
    }
}
