package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.audio.LocalMusicTrack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.RoomSeat
import com.example.data.extractYouTubeVideoId
import com.example.ui.theme.StageBorderGlass
import com.example.ui.theme.StageSurfaceGlass
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireCyan
import com.example.ui.theme.StarFireEmerald
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireOutline
import com.example.ui.theme.StarFireSurface
import com.example.ui.theme.StarFireSurfaceVariant
import com.example.ui.theme.StarFireTextSecondary
import com.example.ui.theme.StarFireViolet
import java.util.Locale

fun queryAudioDisplayName(context: android.content.Context, uri: Uri): String {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }?.substringBeforeLast('.')?.take(60)?.ifBlank { "Room Track" } ?: "Room Track"
    } catch (_: Exception) {
        "Room Track"
    }
}

fun formatDurationMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format(Locale.US, "%d:%02d", min, sec)
}

fun createRoomMediaPlayer(
    context: android.content.Context,
    uri: Uri,
    volume: Float,
    onPrepared: (MediaPlayer) -> Unit,
    onCompleted: () -> Unit,
    onError: (String) -> Unit,
): MediaPlayer? {
    return try {
        MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setDataSource(context, uri)
            setVolume(volume, volume)
            setOnPreparedListener { mp ->
                mp.start()
                onPrepared(mp)
            }
            setOnCompletionListener { onCompleted() }
            setOnErrorListener { _, _, _ ->
                onError("Could not play this audio file. Try MP3/M4A/WAV.")
                true
            }
            prepareAsync()
        }
    } catch (e: Exception) {
        onError(e.localizedMessage ?: "Audio file could not be opened.")
        null
    }
}

@Composable
fun RoomMediaToolbar(
    musicPlaying: Boolean,
    hasYouTube: Boolean,
    seatCount: Int,
    onMusicClick: () -> Unit,
    onYouTubeClick: () -> Unit,
    onSeatsClick: () -> Unit,
    onThemeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        RoomToolPill(
            icon = Icons.Rounded.MusicNote,
            label = if (musicPlaying) "Playing" else "Music",
            accent = if (musicPlaying) StarFireEmerald else StarFireGold,
            active = musicPlaying,
            tag = "room_music_button",
            onClick = onMusicClick,
            modifier = Modifier.weight(1f)
        )
        RoomToolPill(
            icon = Icons.Rounded.PlayCircle,
            label = "YouTube",
            accent = if (hasYouTube) Color(0xFFFF5252) else Color(0xFFFF8A80),
            active = hasYouTube,
            tag = "room_youtube_button",
            onClick = onYouTubeClick,
            modifier = Modifier.weight(1f)
        )
        RoomToolPill(
            icon = Icons.Rounded.Chair,
            label = "${seatCount} Seats",
            accent = StarFireCyan,
            active = false,
            tag = "room_seats_button",
            onClick = onSeatsClick,
            modifier = Modifier.weight(1f)
        )
        RoomToolPill(
            icon = Icons.Rounded.Palette,
            label = "BG",
            accent = Color(0xFFE040FB),
            active = false,
            tag = "room_bg_button",
            onClick = onThemeClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RoomToolPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    active: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) accent.copy(alpha = 0.24f) else StageSurfaceGlass,
        border = BorderStroke(1.dp, if (active) accent else StageBorderGlass),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RoomNowPlayingStrip(
    title: String,
    isPlaying: Boolean,
    onPrev: (() -> Unit)? = null,
    onTogglePlay: () -> Unit,
    onNext: (() -> Unit)? = null,
    onStop: () -> Unit,
    onOpenMusic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xCC1E0E4A),
        border = BorderStroke(1.dp, if (isPlaying) StarFireEmerald else StarFireGold.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 3.dp)
            .clickable(onClick = onOpenMusic)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
        ) {
            Icon(
                Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = if (isPlaying) StarFireEmerald else StarFireGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title.ifBlank { "Room Music" },
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (onPrev != null) {
                IconButton(onClick = onPrev, modifier = Modifier.testTag("room_music_strip_prev")) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color(0xFFFFE57F), modifier = Modifier.size(18.dp))
                }
            }
            IconButton(onClick = onTogglePlay, modifier = Modifier.testTag("room_music_strip_toggle")) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color(0xFFFFE57F),
                    modifier = Modifier.size(18.dp)
                )
            }
            if (onNext != null) {
                IconButton(onClick = onNext, modifier = Modifier.testTag("room_music_strip_next")) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = StarFireGold, modifier = Modifier.size(18.dp))
                }
            }
            IconButton(onClick = onStop, modifier = Modifier.testTag("room_music_strip_stop")) {
                Icon(Icons.Rounded.Close, contentDescription = "Stop music", tint = StarFireCoral, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RoomYouTubePlayerCard(
    videoId: String,
    videoTitle: String,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val safeVideoId = remember(videoId) { extractYouTubeVideoId(videoId) } ?: return
    val embedUrl = remember(safeVideoId) {
        "https://www.youtube-nocookie.com/embed/$safeVideoId?playsinline=1&rel=0"
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xE6140A2E),
        border = BorderStroke(1.2.dp, Color(0xFFFF5252).copy(alpha = 0.75f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = videoTitle.ifBlank { "YouTube Room Video" },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (expanded) "Playing inside room" else "Tap to expand player",
                        fontSize = 10.sp,
                        color = StarFireTextSecondary
                    )
                }
                TextButton(onClick = onToggleExpand, modifier = Modifier.testTag("youtube_expand_toggle")) {
                    Text(if (expanded) "Hide" else "Watch", color = Color(0xFFFFE57F), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$safeVideoId"))
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.testTag("youtube_open_external_button")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = "Open in YouTube", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onClear, modifier = Modifier.testTag("youtube_clear_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close YouTube", tint = StarFireCoral, modifier = Modifier.size(18.dp))
                }
            }

            if (expanded) {
                androidx.compose.runtime.key(safeVideoId) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    (185 * ctx.resources.displayMetrics.density).toInt()
                                )
                                setBackgroundColor(android.graphics.Color.BLACK)
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    mediaPlaybackRequiresUserGesture = false
                                    loadWithOverviewMode = true
                                    useWideViewPort = true
                                    cacheMode = WebSettings.LOAD_DEFAULT
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                        val uri = request?.url ?: return true
                                        val scheme = uri.scheme?.lowercase().orEmpty()
                                        val host = uri.host?.lowercase().orEmpty()
                                        if (scheme != "https") return true
                                        return host !in setOf(
                                            "www.youtube-nocookie.com",
                                            "www.youtube.com",
                                            "m.youtube.com",
                                            "youtube.com"
                                        )
                                    }
                                }
                                loadUrl(embedUrl, mapOf("Referer" to "https://www.youtube-nocookie.com"))
                            }
                        },
                        onRelease = { view ->
                            runCatching {
                                view.stopLoading()
                                view.loadUrl("about:blank")
                                view.destroy()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(185.dp)
                            .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun RoomMusicDialog(
    trackTitle: String,
    activeTrackId: String = "",
    savedTracks: List<LocalMusicTrack> = emptyList(),
    isPlaying: Boolean,
    hasLocalTrack: Boolean,
    positionMs: Int,
    durationMs: Int,
    volume: Float,
    onPickAudio: () -> Unit,
    onSelectTrack: (LocalMusicTrack) -> Unit = {},
    onDeleteTrack: (String) -> Unit = {},
    onOpenFullLibrary: () -> Unit = {},
    onPrev: () -> Unit = {},
    onNext: () -> Unit = {},
    onSeek: (Int) -> Unit = {},
    onTogglePlay: () -> Unit,
    onStop: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StarFireSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = StarFireGold, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Room Music Player", color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StarFireSurfaceVariant,
                    border = BorderStroke(1.dp, StarFireGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = trackTitle.ifBlank { "No song playing yet" },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hasLocalTrack && durationMs > 0) {
                            Slider(
                                value = positionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                                onValueChange = { onSeek(it.toInt()) },
                                valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = StarFireGold,
                                    activeTrackColor = StarFireGold,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.height(24.dp)
                            )
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(formatDurationMs(positionMs), fontSize = 10.sp, color = StarFireTextSecondary)
                                Text(formatDurationMs(durationMs), fontSize = 10.sp, color = StarFireTextSecondary)
                            }
                        } else {
                            Text(
                                text = "Add downloaded MP3/M4A/WAV songs from your phone (zero storage permission needed). Songs stay saved inside the app!",
                                style = MaterialTheme.typography.bodySmall,
                                color = StarFireTextSecondary
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onPickAudio,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StarFireViolet),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("music_pick_file_button")
                    ) {
                        Icon(Icons.Rounded.LibraryMusic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Songs", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    if (hasLocalTrack) {
                        IconButton(onClick = onPrev, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = StarFireGold)
                        }
                        IconButton(
                            onClick = onTogglePlay,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(StarFireGold)
                                .testTag("music_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color(0xFF2B1800)
                            )
                        }
                        IconButton(onClick = onNext, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = StarFireGold)
                        }
                        IconButton(
                            onClick = onStop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(StarFireCoral.copy(alpha = 0.25f))
                                .testTag("music_stop_button")
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = "Stop", tint = StarFireCoral, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (savedTracks.isNotEmpty()) {
                    Text(
                        text = "Saved Songs (${savedTracks.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = StarFireGold,
                        fontWeight = FontWeight.Bold
                    )
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth().height(126.dp)
                    ) {
                        items(savedTracks, key = { it.id }) { t ->
                            val selected = t.id == activeTrackId
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) Color(0xFF2B1C06) else StarFireSurfaceVariant,
                                border = BorderStroke(1.dp, if (selected) StarFireGold else Color.Transparent),
                                modifier = Modifier.fillMaxWidth().clickable { onSelectTrack(t) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
                                ) {
                                    Icon(
                                        if (selected && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = StarFireGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(t.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(if (t.isRemoteUrl) "Online" else "Device file", color = StarFireTextSecondary, fontSize = 9.sp)
                                    }
                                    if (!t.id.startsWith("shared_")) {
                                        IconButton(onClick = { onDeleteTrack(t.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = StarFireCoral, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = StarFireGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Volume ${(volume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    Slider(
                        value = volume,
                        onValueChange = onVolumeChange,
                        colors = SliderDefaults.colors(
                            thumbColor = StarFireGold,
                            activeTrackColor = StarFireGold,
                            inactiveTrackColor = StarFireSurfaceVariant
                        ),
                        modifier = Modifier.height(22.dp)
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onDismiss(); onOpenFullLibrary() }) {
                    Text("Full Library", color = StarFireCyan, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onDismiss) {
                    Text("Done", color = StarFireGold, fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

@Composable
fun RoomYouTubeDialog(
    activeVideoId: String,
    activeTitle: String,
    onShareVideo: (videoId: String, title: String) -> Unit,
    onClearVideo: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var urlInput by remember(activeVideoId) { mutableStateOf(if (activeVideoId.isNotBlank()) "https://youtu.be/$activeVideoId" else "") }
    var titleInput by remember(activeTitle) { mutableStateOf(activeTitle) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StarFireSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Room YouTube Player", color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Paste any YouTube video link or 11-character video ID to watch inside the room with everyone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StarFireTextSecondary
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it; errorMsg = null },
                    label = { Text("YouTube URL or Video ID") },
                    placeholder = { Text("https://youtu.be/...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFF5252),
                        unfocusedBorderColor = StarFireOutline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("youtube_url_input")
                )
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { if (it.length <= 60) titleInput = it },
                    label = { Text("Title (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StarFireGold,
                        unfocusedBorderColor = StarFireOutline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("youtube_title_input")
                )
                if (errorMsg != null) {
                    Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = StarFireCoral, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        val query = Uri.encode(titleInput.trim().ifBlank { "party music video" })
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$query"))
                        runCatching { context.startActivity(intent) }
                    },
                    border = BorderStroke(1.dp, StarFireGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("youtube_search_button")
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = StarFireGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Find Songs on YouTube", color = Color(0xFFFFE57F), fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val extracted = extractYouTubeVideoId(urlInput)
                    if (extracted == null) {
                        errorMsg = "Please enter a valid youtube.com or youtu.be link."
                    } else {
                        onShareVideo(extracted, titleInput.trim().ifBlank { "Room YouTube Video" })
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD50000)),
                modifier = Modifier.testTag("youtube_play_room_button")
            ) {
                Text("Play in Room", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                if (activeVideoId.isNotBlank()) {
                    TextButton(onClick = { onClearVideo(); onDismiss() }) {
                        Text("Clear", color = StarFireCoral, fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Close", color = StarFireTextSecondary)
                }
            }
        }
    )
}

@Composable
fun RoomSeatsControlDialog(
    isHost: Boolean,
    seatCount: Int,
    seats: List<RoomSeat>,
    onChangeSeatCount: (Int) -> Unit,
    onLockAllOpen: () -> Unit,
    onUnlockAll: () -> Unit,
    onTakeOpenSeat: () -> Unit,
    onDismiss: () -> Unit,
) {
    val occupiedCount = seats.count { it.isOccupied }
    val lockedCount = seats.count { it.seatLocked }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StarFireSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Chair, contentDescription = null, tint = StarFireCyan, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mic Seats & Layout", color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "$occupiedCount occupied • $lockedCount locked • $seatCount total seats",
                    style = MaterialTheme.typography.bodySmall,
                    color = StarFireTextSecondary
                )
                if (isHost) {
                    Text("Choose Seat Layout:", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(4, 6, 8, 9, 12).forEach { count ->
                            val selected = seatCount == count
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) Color.Transparent else StarFireSurfaceVariant,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) StarFireGold else StarFireOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) Brush.horizontalGradient(listOf(StarFireGold, StarFireFlame))
                                        else Brush.horizontalGradient(listOf(StarFireSurfaceVariant, StarFireSurfaceVariant))
                                    )
                                    .clickable { onChangeSeatCount(count) }
                                    .testTag("seat_layout_$count")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color(0xFF2B1800) else Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onLockAllOpen,
                            border = BorderStroke(1.dp, StarFireCoral),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("lock_all_seats_button")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = StarFireCoral, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Lock Open", color = StarFireCoral, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onUnlockAll,
                            border = BorderStroke(1.dp, StarFireEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("unlock_all_seats_button")
                        ) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = StarFireEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Unlock All", color = StarFireEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Button(
                        onClick = { onTakeOpenSeat(); onDismiss() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StarFireCyan),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quick_take_seat_button")
                    ) {
                        Icon(Icons.Rounded.Chair, contentDescription = null, tint = Color(0xFF06202E))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Take Next Open Seat", color = Color(0xFF06202E), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = StarFireGold, fontWeight = FontWeight.Bold)
            }
        }
    )
}
