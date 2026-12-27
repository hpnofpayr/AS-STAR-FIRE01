package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.LocalMusicLibraryStore
import com.example.audio.LocalMusicTrack
import com.example.audio.RoomAudioPlayerController
import com.example.data.SharedMusicTrack
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipEmptyStateCard
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldCard
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipGoldRoyal
import com.example.ui.components.VipGoldTopBar
import com.example.ui.components.VipLevelPill
import com.example.ui.components.VipObsidianBackdrop
import com.example.ui.components.VipTextMuted
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald
import kotlinx.coroutines.delay

@Composable
fun MusicLibraryScreen(
    sharedTracks: List<SharedMusicTrack>,
    currentUserName: String,
    isAdmin: Boolean,
    isBusy: Boolean,
    onAddSharedTrack: (title: String, artist: String, url: String, category: String, onDone: () -> Unit) -> Unit,
    onDeleteSharedTrack: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        LocalMusicLibraryStore.ensureLoaded(context)
    }

    val deviceTracks by LocalMusicLibraryStore.tracks.collectAsStateWithLifecycle()
    val playback by RoomAudioPlayerController.state.collectAsStateWithLifecycle()

    LaunchedEffect(playback.isPlaying) {
        while (playback.isPlaying) {
            RoomAudioPlayerController.pollProgress()
            delay(450L)
        }
    }

    var activeTab by remember { mutableStateOf(0) } // 0 = My Downloaded Songs, 1 = Shared App Music
    var showAddUrlDialog by remember { mutableStateOf(false) }

    val multiAudioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val added = LocalMusicLibraryStore.addDeviceUris(context, uris)
            if (added.isNotEmpty()) {
                onShowMessage("Added ${added.size} downloaded song(s) to your app library!")
                RoomAudioPlayerController.playTrack(
                    context = context,
                    track = added.first(),
                    currentQueue = LocalMusicLibraryStore.tracks.value,
                    onError = onShowMessage
                )
            } else {
                onShowMessage("Selected song(s) are already in your library.")
            }
        }
    }

    val sharedAsLocal = remember(sharedTracks) {
        sharedTracks.map {
            LocalMusicTrack(
                id = "shared_${it.id}",
                title = it.title,
                artist = it.artist.ifBlank { "AS Star Fire" },
                uriString = it.streamUrl,
                isRemoteUrl = true,
            )
        }
    }

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            VipGoldTopBar(
                title = "Music Library & Player",
                subtitle = "${deviceTracks.size} Device · ${sharedTracks.size} Shared Songs",
                onBack = onBack
            )

            // Action Buttons: Add Downloaded Songs + Add Stream URL
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Button(
                    onClick = { multiAudioPicker.launch(arrayOf("audio/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = VipGoldBright, contentColor = Color(0xFF1F1200)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("music_lib_add_files_btn")
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Phone Songs", fontWeight = FontWeight.Black, fontSize = 12.sp, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { showAddUrlDialog = true },
                    border = BorderStroke(1.2.dp, VipGoldHighlight),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("music_lib_add_url_btn")
                ) {
                    Icon(Icons.Rounded.AddLink, contentDescription = null, tint = VipGoldHighlight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Audio Link", color = VipGoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                }
            }

            // Now Playing Gold Card
            playback.activeTrack?.let { track ->
                VipGoldCard(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    contentPadding = 12.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(38.dp).clip(CircleShape).background(VipGoldRoyal.copy(alpha = 0.25f))
                                ) {
                                    if (playback.isPreparing) {
                                        CircularProgressIndicator(color = VipGoldHighlight, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                    } else {
                                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = VipGoldHighlight, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(track.title, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${track.artist} · ${if (track.isRemoteUrl) "ONLINE" else "DEVICE FILE"}", color = VipTextMuted, fontSize = 10.sp)
                                }
                            }
                            IconButton(onClick = { RoomAudioPlayerController.stop() }) {
                                Icon(Icons.Rounded.Stop, contentDescription = "Stop", tint = StarFireCoral)
                            }
                        }

                        if (playback.durationMs > 0) {
                            Slider(
                                value = playback.positionMs.toFloat().coerceIn(0f, playback.durationMs.toFloat()),
                                onValueChange = { RoomAudioPlayerController.seekTo(it.toInt()) },
                                valueRange = 0f..playback.durationMs.toFloat().coerceAtLeast(1f),
                                colors = SliderDefaults.colors(thumbColor = VipGoldHighlight, activeTrackColor = VipGoldBright, inactiveTrackColor = Color.White.copy(alpha = 0.16f)),
                                modifier = Modifier.height(26.dp)
                            )
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(formatDurationMs(playback.positionMs), fontSize = 10.sp, color = VipTextMuted)
                                Text(formatDurationMs(playback.durationMs), fontSize = 10.sp, color = VipTextMuted)
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(onClick = { RoomAudioPlayerController.toggleShuffle() }) {
                                Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (playback.shuffleEnabled) StarFireEmerald else VipTextMuted)
                            }
                            IconButton(onClick = { RoomAudioPlayerController.playPrevious(context, onShowMessage) }) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = VipGoldHighlight)
                            }
                            IconButton(
                                onClick = { RoomAudioPlayerController.togglePlayPause() },
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(VipGoldBright)
                            ) {
                                Icon(
                                    if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play or Pause",
                                    tint = Color(0xFF1F1200)
                                )
                            }
                            IconButton(onClick = { RoomAudioPlayerController.playNext(context, onShowMessage) }) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = VipGoldHighlight)
                            }
                            IconButton(onClick = { RoomAudioPlayerController.toggleLoop() }) {
                                Icon(Icons.Rounded.Repeat, contentDescription = "Repeat", tint = if (playback.loopEnabled) StarFireEmerald else VipTextMuted)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = VipGoldBright, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Slider(
                                value = playback.volume,
                                onValueChange = { RoomAudioPlayerController.setVolume(it) },
                                colors = SliderDefaults.colors(thumbColor = VipGoldBright, activeTrackColor = VipGoldBright),
                                modifier = Modifier.weight(1f).height(22.dp)
                            )
                            Text("${(playback.volume * 100).toInt()}%", fontSize = 10.sp, color = VipGoldHighlight, modifier = Modifier.width(34.dp))
                        }
                    }
                }
            }

            // Tabs: My Device Songs | Shared App Music
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                listOf(0 to "My Downloaded Songs (${deviceTracks.size})", 1 to "App Shared (${sharedTracks.size})").forEach { (idx, label) ->
                    val sel = activeTab == idx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) VipGoldRoyal.copy(alpha = 0.35f) else VipCardDarkElevated,
                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                        modifier = Modifier.weight(1f).height(42.dp).clickable { activeTab = idx }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(label, fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (activeTab == 0) {
                    if (deviceTracks.isEmpty()) {
                        item {
                            VipEmptyStateCard(
                                emoji = "🎵",
                                title = "No Downloaded Songs Added Yet",
                                subtitle = "Tap 'Add Phone Songs' above to pick any MP3, M4A, WAV, or OGG files from your Downloads/Files folder. They stay saved inside AS Star Fire and play in any Audio Room!"
                            )
                        }
                    } else {
                        items(deviceTracks, key = { it.id }) { track ->
                            val isActive = playback.activeTrack?.id == track.id
                            MusicTrackRowCard(
                                title = track.title,
                                subtitle = "${track.artist} · ${if (track.isRemoteUrl) "ONLINE" else "SAVED ON DEVICE"}",
                                isActive = isActive,
                                isPlaying = isActive && playback.isPlaying,
                                onPlayClick = {
                                    if (isActive) RoomAudioPlayerController.togglePlayPause()
                                    else RoomAudioPlayerController.playTrack(context, track, deviceTracks, onShowMessage)
                                },
                                canDelete = true,
                                onDeleteClick = {
                                    if (isActive) RoomAudioPlayerController.stop()
                                    LocalMusicLibraryStore.removeTrack(context, track.id)
                                    onShowMessage("Removed '${track.title}' from library.")
                                }
                            )
                        }
                    }
                } else {
                    if (sharedTracks.isEmpty()) {
                        item {
                            VipEmptyStateCard(
                                emoji = "🌐",
                                title = "Shared App Music Empty",
                                subtitle = "Add a direct MP3/M4A https:// audio link using 'Add Audio Link' and share it for all rooms!"
                            )
                        }
                    } else {
                        items(sharedTracks, key = { it.id }) { st ->
                            val mapped = sharedAsLocal.first { it.id == "shared_${st.id}" }
                            val isActive = playback.activeTrack?.id == mapped.id
                            MusicTrackRowCard(
                                title = st.title,
                                subtitle = "${st.artist} · ${st.category} · by ${st.addedByName.ifBlank { "Admin" }}",
                                isActive = isActive,
                                isPlaying = isActive && playback.isPlaying,
                                onPlayClick = {
                                    if (isActive) RoomAudioPlayerController.togglePlayPause()
                                    else RoomAudioPlayerController.playTrack(context, mapped, sharedAsLocal, onShowMessage)
                                },
                                canDelete = isAdmin || st.addedByName == currentUserName,
                                onDeleteClick = {
                                    if (isActive) RoomAudioPlayerController.stop()
                                    onDeleteSharedTrack(st.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddUrlDialog) {
        var title by remember { mutableStateOf("") }
        var artist by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Party") }
        var publishShared by remember { mutableStateOf(isAdmin) }

        AlertDialog(
            onDismissRequest = { showAddUrlDialog = false },
            containerColor = VipCardDarkElevated,
            title = { Text("Add Custom Music Link", color = VipGoldHighlight, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Paste any direct https:// MP3, M4A, AAC, or WAV audio URL.", fontSize = 11.sp, color = VipTextMuted)
                    OutlinedTextField(
                        value = title, onValueChange = { title = it.take(80) },
                        label = { Text("Song Title") }, singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VipGoldHighlight, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = artist, onValueChange = { artist = it.take(50) },
                        label = { Text("Artist (optional)") }, singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VipGoldHighlight, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = url, onValueChange = { url = it.take(500) },
                        label = { Text("Direct Audio URL (https://...)") }, singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VipGoldHighlight, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = publishShared, onCheckedChange = { publishShared = it })
                        Text("Also share to App Music Catalog", color = Color.White, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                VipGoldButton(
                    text = if (isBusy) "Saving…" else "Save & Play",
                    enabled = !isBusy && title.trim().length >= 2 && url.trim().startsWith("http"),
                    onClick = {
                        val addedLocal = LocalMusicLibraryStore.addRemoteTrack(context, title, artist, url)
                        if (addedLocal != null) {
                            RoomAudioPlayerController.playTrack(context, addedLocal, LocalMusicLibraryStore.tracks.value, onShowMessage)
                        }
                        if (publishShared) {
                            onAddSharedTrack(title, artist, url, category) { showAddUrlDialog = false }
                        } else {
                            onShowMessage("Added '$title' to your library!")
                            showAddUrlDialog = false
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddUrlDialog = false }) { Text("Cancel", color = VipTextMuted) }
            }
        )
    }
}

@Composable
private fun MusicTrackRowCard(
    title: String,
    subtitle: String,
    isActive: Boolean,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    canDelete: Boolean,
    onDeleteClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) Color(0xFF2B1C06) else VipCardDarkElevated,
        border = BorderStroke(1.dp, if (isActive) VipGoldHighlight else VipGoldDeep.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onPlayClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (isActive) VipGoldBright else VipGoldRoyal.copy(alpha = 0.25f))
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play",
                    tint = if (isActive) Color(0xFF1F1200) else VipGoldHighlight
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, color = if (isActive) VipGoldHighlight else Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    if (isPlaying) VipLevelPill("LIVE", StarFireEmerald)
                }
                Text(subtitle, color = VipTextMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (canDelete) {
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Remove song", tint = StarFireCoral, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
