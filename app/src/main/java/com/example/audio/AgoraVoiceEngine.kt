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

data class AgoraVoiceState(
    val isConfigured: Boolean = false,
    val isJoined: Boolean = false,
    val isBroadcaster: Boolean = false,
    val isMuted: Boolean = true,
    val speakerphoneOn: Boolean = true,
    val localUid: Int = 0,
    val remoteUserCount: Int = 0,
    val activeSpeakerUids: Set<Int> = emptySet(),
    val localAudioLevel: Float = 0f,
    val statusText: String = "",
    val errorMessage: String? = null,
)

/**
 * Wrapper around Agora Voice SDK (RTC v4) for real-time audio room voice chat.
 * Reads credentials strictly from BuildConfig (configured via AI Studio Secrets / .env).
 * Never crashes if AGORA_APP_ID is left as a placeholder or native libs fail to initialize.
 */
class AgoraVoiceEngine(context: Context) {

    private val appContext = context.applicationContext
    private var rtcEngine: RtcEngine? = null
    private var currentChannel: String? = null
    private var lastDesiredBroadcaster = false
    private var lastDesiredMuted = true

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
                    isJoined = true,
                    localUid = uid,
                    statusText = "HD Voice Live",
                    errorMessage = null
                )
            }
            applyRoleAndMute(lastDesiredBroadcaster, lastDesiredMuted)
        }

        override fun onLeaveChannel(stats: RtcStats?) {
            _state.update {
                it.copy(
                    isJoined = false,
                    remoteUserCount = 0,
                    activeSpeakerUids = emptySet(),
                    localAudioLevel = 0f,
                    statusText = if (it.isConfigured) "Voice ready" else "Agora key pending"
                )
            }
        }

        override fun onUserJoined(uid: Int, elapsed: Int) {
            _state.update { it.copy(remoteUserCount = it.remoteUserCount + 1) }
        }

        override fun onUserOffline(uid: Int, reason: Int) {
            _state.update {
                it.copy(
                    remoteUserCount = (it.remoteUserCount - 1).coerceAtLeast(0),
                    activeSpeakerUids = it.activeSpeakerUids - uid
                )
            }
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
                else -> if (_state.value.isConfigured) "Voice ready" else "Agora key pending"
            }
            _state.update {
                it.copy(
                    statusText = label,
                    errorMessage = if (state == Constants.CONNECTION_STATE_FAILED) {
                        "Agora connection failed (code $reason). Check App ID/Token."
                    } else null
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
                _state.update { it.copy(errorMessage = msg, statusText = "Voice setup needed") }
            }
        }
    }

    private fun ensureEngine(): RtcEngine? {
        if (rtcEngine != null) return rtcEngine
        val appId = safeAppId()
        if (appId == null) {
            _state.update {
                it.copy(
                    isConfigured = false,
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
        lastDesiredBroadcaster = asBroadcaster
        lastDesiredMuted = muted

        if (currentChannel == channel && _state.value.isJoined) {
            applyRoleAndMute(asBroadcaster, muted)
            return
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
            _state.update {
                it.copy(
                    statusText = "Join error ($res)",
                    errorMessage = "Could not join voice channel (code $res)."
                )
            }
        } else {
            _state.update {
                it.copy(
                    localUid = uid,
                    isBroadcaster = asBroadcaster,
                    isMuted = muted || !asBroadcaster,
                    statusText = "Connecting voice…"
                )
            }
        }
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
                    isMuted = effectiveMuted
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
        } catch (_: Throwable) {
        }
        return next
    }

    fun leaveRoom() {
        currentChannel = null
        try {
            rtcEngine?.leaveChannel()
        } catch (_: Throwable) {
        }
        _state.update {
            it.copy(
                isJoined = false,
                remoteUserCount = 0,
                activeSpeakerUids = emptySet(),
                localAudioLevel = 0f
            )
        }
    }

    fun release() {
        leaveRoom()
        try {
            RtcEngine.destroy()
        } catch (_: Throwable) {
        }
        rtcEngine = null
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
            // Guard against accidentally pasting a 32-hex App Certificate instead of an RTC token (006/007...).
            val looksLikeAppCertificate = raw.length == 32 && raw.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
            if (looksLikeAppCertificate) {
                Log.w(TAG, "AGORA_TEMP_TOKEN looks like a 32-hex App Certificate rather than an RTC token; joining with null token (App ID mode).")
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
