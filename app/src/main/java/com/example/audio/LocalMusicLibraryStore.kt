package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class LocalMusicTrack(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val artist: String = "My Device",
    val uriString: String = "",
    val isRemoteUrl: Boolean = false,
    val addedAtMs: Long = System.currentTimeMillis(),
)

/**
 * Zero-permission persistent music library backed by Android Storage Access Framework (SAF)
 * persistable URI grants + SharedPreferences. Downloaded songs added from the user's Files/Downloads
 * remain playable across room switches and app restarts without requiring READ_MEDIA_AUDIO.
 */
object LocalMusicLibraryStore {
    private const val PREFS_NAME = "as_starfire_music_library"
    private const val KEY_TRACKS = "saved_tracks_json"

    private val _tracks = MutableStateFlow<List<LocalMusicTrack>>(emptyList())
    val tracks: StateFlow<List<LocalMusicTrack>> = _tracks.asStateFlow()

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context): List<LocalMusicTrack> {
        if (!loaded) {
            synchronized(this) {
                if (!loaded) {
                    _tracks.value = readFromPrefs(context.applicationContext)
                    loaded = true
                }
            }
        }
        return _tracks.value
    }

    fun addDeviceUris(context: Context, uris: List<Uri>): List<LocalMusicTrack> {
        val appCtx = context.applicationContext
        val current = ensureLoaded(appCtx).toMutableList()
        val added = mutableListOf<LocalMusicTrack>()
        for (uri in uris) {
            runCatching {
                appCtx.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val uriStr = uri.toString()
            if (current.any { it.uriString == uriStr }) continue
            val title = queryDisplayName(appCtx, uri)
            val track = LocalMusicTrack(
                id = UUID.randomUUID().toString(),
                title = title,
                artist = "Downloaded File",
                uriString = uriStr,
                isRemoteUrl = false,
                addedAtMs = System.currentTimeMillis(),
            )
            current.add(0, track)
            added.add(track)
        }
        _tracks.value = current
        writeToPrefs(appCtx, current)
        return added
    }

    fun addRemoteTrack(context: Context, title: String, artist: String, url: String): LocalMusicTrack? {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) return null
        val appCtx = context.applicationContext
        val current = ensureLoaded(appCtx).toMutableList()
        val existing = current.firstOrNull { it.uriString == cleanUrl }
        if (existing != null) return existing
        val track = LocalMusicTrack(
            id = UUID.randomUUID().toString(),
            title = title.trim().ifBlank { "Online Track" }.take(80),
            artist = artist.trim().ifBlank { "Online Stream" }.take(50),
            uriString = cleanUrl,
            isRemoteUrl = true,
            addedAtMs = System.currentTimeMillis(),
        )
        current.add(0, track)
        _tracks.value = current
        writeToPrefs(appCtx, current)
        return track
    }

    fun removeTrack(context: Context, trackId: String) {
        val appCtx = context.applicationContext
        val updated = ensureLoaded(appCtx).filterNot { it.id == trackId }
        _tracks.value = updated
        writeToPrefs(appCtx, updated)
    }

    fun queryDisplayName(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }?.substringBeforeLast('.')?.take(70)?.ifBlank { "Room Song" } ?: "Room Song"
        } catch (_: Exception) {
            "Room Song"
        }
    }

    private fun readFromPrefs(context: Context): List<LocalMusicTrack> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TRACKS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val uri = obj.optString("uriString")
                    if (uri.isBlank()) continue
                    add(
                        LocalMusicTrack(
                            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                            title = obj.optString("title").ifBlank { "Saved Song" },
                            artist = obj.optString("artist").ifBlank { "Downloaded File" },
                            uriString = uri,
                            isRemoteUrl = obj.optBoolean("isRemoteUrl", false),
                            addedAtMs = obj.optLong("addedAtMs", System.currentTimeMillis()),
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeToPrefs(context: Context, list: List<LocalMusicTrack>) {
        val arr = JSONArray()
        list.take(150).forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("artist", t.artist)
                    put("uriString", t.uriString)
                    put("isRemoteUrl", t.isRemoteUrl)
                    put("addedAtMs", t.addedAtMs)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TRACKS, arr.toString())
            .apply()
    }
}

data class PlaybackSnapshot(
    val activeTrack: LocalMusicTrack? = null,
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val volume: Float = 0.85f,
    val loopEnabled: Boolean = false,
    val shuffleEnabled: Boolean = false,
    val errorMessage: String? = null,
)

/**
 * Shared singleton audio player so songs picked from device storage or the shared app catalog
 * play smoothly inside Voice Rooms, Music Library, or anywhere in AS Star Fire.
 */
object RoomAudioPlayerController {
    private var mediaPlayer: MediaPlayer? = null
    private var queue: List<LocalMusicTrack> = emptyList()
    private var onTrackChangedListener: ((LocalMusicTrack?, Boolean) -> Unit)? = null

    private val _state = MutableStateFlow(PlaybackSnapshot())
    val state: StateFlow<PlaybackSnapshot> = _state.asStateFlow()

    fun setOnTrackChangedListener(listener: ((LocalMusicTrack?, Boolean) -> Unit)?) {
        onTrackChangedListener = listener
    }

    fun playTrack(
        context: Context,
        track: LocalMusicTrack,
        currentQueue: List<LocalMusicTrack> = queue.ifEmpty { listOf(track) },
        onError: ((String) -> Unit)? = null,
    ) {
        val appCtx = context.applicationContext
        queue = if (currentQueue.any { it.id == track.id }) currentQueue else listOf(track) + currentQueue
        releasePlayerOnly()
        _state.value = _state.value.copy(
            activeTrack = track,
            isPlaying = false,
            isPreparing = true,
            positionMs = 0,
            durationMs = 0,
            errorMessage = null,
        )
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                if (track.isRemoteUrl) {
                    setDataSource(track.uriString)
                } else {
                    setDataSource(appCtx, Uri.parse(track.uriString))
                }
                val vol = _state.value.volume
                setVolume(vol, vol)
                isLooping = _state.value.loopEnabled
                setOnPreparedListener { prepared ->
                    prepared.start()
                    _state.value = _state.value.copy(
                        isPlaying = true,
                        isPreparing = false,
                        durationMs = prepared.duration.coerceAtLeast(0),
                        positionMs = 0,
                        errorMessage = null,
                    )
                    onTrackChangedListener?.invoke(track, true)
                }
                setOnCompletionListener {
                    if (_state.value.loopEnabled) {
                        runCatching {
                            it.seekTo(0)
                            it.start()
                        }
                    } else {
                        playNext(appCtx, onError)
                    }
                }
                setOnErrorListener { _, _, _ ->
                    val msg = "Could not play '${track.title}'. Re-add the song or check link."
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isPreparing = false,
                        errorMessage = msg,
                    )
                    onTrackChangedListener?.invoke(track, false)
                    onError?.invoke(msg)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (se: SecurityException) {
            val msg = "File access expired for '${track.title}'. Please re-pick it from Files."
            _state.value = _state.value.copy(isPlaying = false, isPreparing = false, errorMessage = msg)
            onError?.invoke(msg)
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Audio file could not be opened."
            _state.value = _state.value.copy(isPlaying = false, isPreparing = false, errorMessage = msg)
            onError?.invoke(msg)
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = _state.value.copy(isPlaying = false)
                onTrackChangedListener?.invoke(_state.value.activeTrack, false)
            } else {
                mp.start()
                _state.value = _state.value.copy(isPlaying = true)
                onTrackChangedListener?.invoke(_state.value.activeTrack, true)
            }
        }
    }

    fun playNext(context: Context, onError: ((String) -> Unit)? = null) {
        val list = queue
        if (list.isEmpty()) {
            stop()
            return
        }
        val active = _state.value.activeTrack
        val next = if (_state.value.shuffleEnabled && list.size > 1) {
            list.filterNot { it.id == active?.id }.random()
        } else {
            val idx = list.indexOfFirst { it.id == active?.id }
            list[(idx + 1).mod(list.size)]
        }
        playTrack(context, next, list, onError)
    }

    fun playPrevious(context: Context, onError: ((String) -> Unit)? = null) {
        val list = queue
        if (list.isEmpty()) return
        val active = _state.value.activeTrack
        val idx = list.indexOfFirst { it.id == active?.id }
        val prev = list[(idx - 1 + list.size).mod(list.size)]
        playTrack(context, prev, list, onError)
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        runCatching {
            val safe = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(0))
            mp.seekTo(safe)
            _state.value = _state.value.copy(positionMs = safe)
        }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.value = _state.value.copy(volume = clamped)
        runCatching { mediaPlayer?.setVolume(clamped, clamped) }
    }

    fun toggleLoop() {
        val next = !_state.value.loopEnabled
        _state.value = _state.value.copy(loopEnabled = next)
        runCatching { mediaPlayer?.isLooping = next }
    }

    fun toggleShuffle() {
        _state.value = _state.value.copy(shuffleEnabled = !_state.value.shuffleEnabled)
    }

    fun pollProgress() {
        val mp = mediaPlayer ?: return
        runCatching {
            if (mp.isPlaying) {
                _state.value = _state.value.copy(
                    positionMs = mp.currentPosition.coerceAtLeast(0),
                    durationMs = mp.duration.coerceAtLeast(0),
                )
            }
        }
    }

    fun stop() {
        releasePlayerOnly()
        val prevTrack = _state.value.activeTrack
        _state.value = _state.value.copy(
            activeTrack = null,
            isPlaying = false,
            isPreparing = false,
            positionMs = 0,
            durationMs = 0,
            errorMessage = null,
        )
        if (prevTrack != null) {
            onTrackChangedListener?.invoke(null, false)
        }
    }

    private fun releasePlayerOnly() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
