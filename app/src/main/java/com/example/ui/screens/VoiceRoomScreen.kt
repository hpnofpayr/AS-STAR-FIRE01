package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import com.example.audio.AgoraVoiceEngine
import com.example.audio.VoiceNetworkQuality
import com.example.audio.LocalMusicLibraryStore
import com.example.audio.LocalMusicTrack
import com.example.audio.RoomAudioPlayerController
import com.example.data.SharedMusicTrack
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.LiveMicMonitor
import com.example.data.AvatarFrame
import com.example.data.MessageType
import com.example.data.PartyRoom
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.RoomThemeKey
import com.example.data.UserProfile
import com.example.ui.components.LevelBadge
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatCompactNumber
import com.example.ui.components.roomCardGradient
import com.example.ui.components.roomStageGradient
import com.example.ui.components.roomThemeDrawableRes
import com.example.ui.state.UiState
import com.example.ui.theme.StageBgDeep
import com.example.ui.theme.StageBorderGlass
import com.example.ui.theme.StageSurfaceGlass
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireCyan
import com.example.ui.theme.StarFireEmerald
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireOutline
import com.example.ui.theme.StarFireSurface
import com.example.ui.theme.StarFireTextMuted
import com.example.ui.theme.StarFireTextPrimary
import com.example.ui.theme.StarFireTextSecondary
import com.example.ui.theme.StarFireViolet
import com.example.ui.viewmodel.RoomDetailViewModel
import com.example.ui.viewmodel.RoomSystemViewModel
import com.example.data.RoomRole
import kotlin.math.roundToInt

private val QuickReactions = listOf("🔥", "❤️", "😂", "👏", "🎉", "👑")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceRoomScreen(
    viewModel: RoomDetailViewModel,
    userProfile: UserProfile?,
    roomSystemViewModel: RoomSystemViewModel? = null,
    followedIds: Set<String> = emptySet(),
    sharedMusicTracks: List<SharedMusicTrack> = emptyList(),
    onOpenMusicLibrary: () -> Unit = {},
    onToggleFollow: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onOpenRecharge: () -> Unit = {},
    roomRank: Int = 0,
    roomRankFrames: com.example.data.RoomRankFramesConfig = com.example.data.RoomRankFramesConfig(),
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val roomState by viewModel.roomState.collectAsStateWithLifecycle()
    val seatsState by viewModel.seatsState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val activeGiftBanner by viewModel.activeGiftBanner.collectAsStateWithLifecycle()
    val floatingEmoji by viewModel.floatingEmoji.collectAsStateWithLifecycle()

    val fallbackEmptyMembers = remember { MutableStateFlow(emptyList<com.example.data.RoomMemberRecord>()) }
    val fallbackEmptyMods = remember { MutableStateFlow(emptyList<com.example.data.RoomModeratorRecord>()) }
    val fallbackEmptyPlaylist = remember { MutableStateFlow(emptyList<com.example.data.MusicPlaylistItem>()) }
    val fallbackEmptyBlacklist = remember { MutableStateFlow(emptyList<com.example.data.RoomBlacklistEntry>()) }
    val fallbackEmptyGames = remember { MutableStateFlow(emptyList<com.example.data.GameSessionRecord>()) }
    val fallbackSettings = remember { MutableStateFlow(com.example.data.RoomSettingsConfig()) }
    val fallbackFalse = remember { MutableStateFlow(false) }
    val fallbackEmptyInvites = remember { MutableStateFlow(emptyList<com.example.data.RoomInvitation>()) }

    val sysMembers by (roomSystemViewModel?.roomMembers ?: fallbackEmptyMembers).collectAsStateWithLifecycle()
    val sysModerators by (roomSystemViewModel?.moderators ?: fallbackEmptyMods).collectAsStateWithLifecycle()
    val sysPlaylist by (roomSystemViewModel?.playlist ?: fallbackEmptyPlaylist).collectAsStateWithLifecycle()
    val sysBlacklist by (roomSystemViewModel?.blacklist ?: fallbackEmptyBlacklist).collectAsStateWithLifecycle()
    val sysGameHistory by (roomSystemViewModel?.gameHistory ?: fallbackEmptyGames).collectAsStateWithLifecycle()
    val sysSettings by (roomSystemViewModel?.settings ?: fallbackSettings).collectAsStateWithLifecycle()
    val sysBusy by (roomSystemViewModel?.isBusy ?: fallbackFalse).collectAsStateWithLifecycle()
    val sysInvites by (roomSystemViewModel?.incomingInvitations ?: fallbackEmptyInvites).collectAsStateWithLifecycle()

    var chatInput by remember { mutableStateOf("") }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showMusicDialog by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var showYouTubeDialog by remember { mutableStateOf(false) }
    var showSeatsDialog by remember { mutableStateOf(false) }
    var showToolboxSheet by remember { mutableStateOf(false) }
    var showOnlineSheet by remember { mutableStateOf(false) }
    var showRankingsDialog by remember { mutableStateOf(false) }
    var showGamesDialog by remember { mutableStateOf(false) }
    var showReactionPicker by remember { mutableStateOf(false) }
    var showEditRoomDialog by remember { mutableStateOf(false) }
    var youtubeExpanded by remember { mutableStateOf(true) }
    var customBackdropUri by remember { mutableStateOf<Uri?>(null) }
    var seatActionTarget by remember { mutableStateOf<RoomSeat?>(null) }
    val roomPrefs = remember(context) { context.getSharedPreferences("as_star_fire_prefs", Context.MODE_PRIVATE) }
    var showSeatDiamonds by remember { mutableStateOf(roomPrefs.getBoolean("show_seat_diamonds", true)) }
    var showEndDialog by remember { mutableStateOf(false) }

    // Persistent Local Music Library + Shared Room Audio Player
    LaunchedEffect(Unit) {
        LocalMusicLibraryStore.ensureLoaded(context)
    }
    val deviceTracks by LocalMusicLibraryStore.tracks.collectAsStateWithLifecycle()
    val playback by RoomAudioPlayerController.state.collectAsStateWithLifecycle()
    val allPlayableTracks = remember(deviceTracks, sharedMusicTracks) {
        deviceTracks + sharedMusicTracks.map {
            LocalMusicTrack(
                id = "shared_${it.id}",
                title = it.title,
                artist = it.artist.ifBlank { "AS Star Fire" },
                uriString = it.streamUrl,
                isRemoteUrl = true,
            )
        }
    }

    DisposableEffect(viewModel) {
        RoomAudioPlayerController.setOnTrackChangedListener { track, playing ->
            viewModel.setMusicState(track?.title.orEmpty(), playing)
        }
        onDispose {
            RoomAudioPlayerController.setOnTrackChangedListener(null)
        }
    }

    LaunchedEffect(playback.isPlaying) {
        while (playback.isPlaying) {
            RoomAudioPlayerController.pollProgress()
            delay(500L)
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val added = LocalMusicLibraryStore.addDeviceUris(context, uris)
            val toPlay = added.firstOrNull()
            if (toPlay != null) {
                val updatedQueue = LocalMusicLibraryStore.tracks.value + sharedMusicTracks.map {
                    LocalMusicTrack(
                        id = "shared_${it.id}",
                        title = it.title,
                        artist = it.artist.ifBlank { "AS Star Fire" },
                        uriString = it.streamUrl,
                        isRemoteUrl = true,
                    )
                }
                RoomAudioPlayerController.playTrack(context, toPlay, updatedQueue, onShowMessage)
                onShowMessage("Added ${added.size} song(s) & playing: ${toPlay.title}")
            } else {
                onShowMessage("Song(s) already in your saved library.")
            }
        }
    }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            customBackdropUri = uri
            onShowMessage("Custom room photo applied!")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (!granted) {
            onShowMessage(context.getString(R.string.no_mic_permission))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { onShowMessage(it) }
    }

    BackHandler {
        showEndDialog = true
    }

    val room = (roomState as? UiState.Success)?.data
    val seats = (seatsState as? UiState.Success)?.data.orEmpty()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val myUid = viewModel.currentUserId
    val isHost = room?.hostId == myUid
    val isModerator = remember(sysModerators, myUid) { sysModerators.any { it.userId == myUid } }
    val mySeat = seats.firstOrNull { it.occupantId == myUid }
    val micLive = mySeat != null && !mySeat.micMuted

    LaunchedEffect(room?.id, userProfile?.userId) {
        val r = room ?: return@LaunchedEffect
        val p = userProfile ?: return@LaunchedEffect
        roomSystemViewModel?.bindRoom(r.id)
        roomSystemViewModel?.joinPresence(r.id, p, r.hostId == p.userId)
    }

    // Voice channel lifecycle is owned safely inside RoomDetailViewModel (survives rotation & recomposition).
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()

    LaunchedEffect(voiceState.errorMessage) {
        val err = voiceState.errorMessage ?: return@LaunchedEffect
        onShowMessage(err)
        viewModel.consumeVoiceError()
    }

    // Join Agora channel when entering a room; auto-reconnects smoothly if room/mic readiness changes
    LaunchedEffect(room?.id, myUid, voiceState.isConfigured) {
        if (room != null && myUid.isNotBlank() && voiceState.isConfigured) {
            viewModel.connectVoiceChannel(hasMicPermission = hasMicPermission)
        }
    }

    // Sync seat role (BROADCASTER vs AUDIENCE) and mute state dynamically through ViewModel
    LaunchedEffect(mySeat?.seatIndex, mySeat?.micMuted, hasMicPermission, voiceState.isJoined) {
        viewModel.syncVoiceSeatAndMic(seat = mySeat, hasMicPermission = hasMicPermission)
    }

    // Auto-request RECORD_AUDIO when user sits on a mic seat with unmuted mic
    LaunchedEffect(mySeat?.seatIndex, mySeat?.micMuted) {
        val seat = mySeat ?: return@LaunchedEffect
        if (!seat.micMuted && !hasMicPermission) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Driving speaking pulse: use Agora volume indication when joined, else local AudioRecord fallback
    var liveMicAmplitude by remember { mutableStateOf(0f) }
    LaunchedEffect(micLive, hasMicPermission, mySeat?.seatIndex, voiceState.isJoined, voiceState.localAudioLevel) {
        if (voiceState.isJoined) {
            liveMicAmplitude = if (micLive) voiceState.localAudioLevel else 0f
            mySeat?.let { viewModel.updateSpeakingStatus(it, micLive && voiceState.localAudioLevel > 0.08f) }
        } else if (micLive && hasMicPermission && mySeat != null) {
            LiveMicMonitor.observeMicLevel(true).collect { level ->
                liveMicAmplitude = level
                viewModel.updateSpeakingStatus(mySeat, level > 0.08f)
            }
        } else {
            liveMicAmplitude = 0f
        }
    }

    val chatListState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            chatListState.animateScrollToItem(messages.lastIndex)
        }
    }

    val activeThemeKey = room?.themeKey ?: userProfile?.activeRoomTheme ?: RoomThemeKey.LION_KING.name
    val activePhotoRes = roomThemeDrawableRes(activeThemeKey)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(roomStageGradient(activeThemeKey))
    ) {
        // User-selected custom gallery photo OR bundled FREE royal photo theme loaded lazily via Coil
        val backdropModel: Any? = customBackdropUri ?: activePhotoRes
        if (backdropModel != null) {
            AsyncImage(
                model = backdropModel,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft dark scrim keeping mic seats & live chat crystal readable over any photo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.56f),
                            0.45f to Color.Black.copy(alpha = 0.42f),
                            1.0f to Color.Black.copy(alpha = 0.78f)
                        )
                    )
            )
        } else {
            // Subtle ambient aurora orbs for smooth gradient themes
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StarFireCoral.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.18f),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.15f, size.height * 0.18f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StarFireCyan.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.30f),
                        radius = size.minDimension * 0.55f
                    ),
                    radius = size.minDimension * 0.55f,
                    center = Offset(size.width * 0.88f, size.height * 0.30f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
        ) {
            // VIP Gold 3D Live Room Header
            RivaLiveRoomHeader(
                room = room,
                onlineCount = maxOf(sysMembers.count { it.online }, room?.activeCount?.toInt() ?: 1, 1),
                isFollowingHost = room != null && room.hostId in followedIds,
                onBack = { showEndDialog = true },
                onFollowHost = {
                    val r = room ?: return@RivaLiveRoomHeader
                    onToggleFollow(r.hostId, r.hostName, r.hostId in followedIds)
                },
                onOpenOnlineUsers = { showOnlineSheet = true },
                onShare = { onShowMessage("Room link copied: ID ${room?.roomCode?.ifBlank { room.id.take(6).uppercase() }.orEmpty()}") },
                onMoreOptions = { showToolboxSheet = true },
                roomRank = roomRank,
                roomRankFrames = roomRankFrames
            )

            // Compact Agora HD Voice Live status, network quality, deafen & speakerphone strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            ) {
                val qualityDotColor = when {
                    voiceState.isJoined && voiceState.networkQuality == VoiceNetworkQuality.POOR -> StarFireCoral
                    voiceState.isJoined && voiceState.networkQuality == VoiceNetworkQuality.FAIR -> StarFireGold
                    voiceState.isJoined -> StarFireEmerald
                    voiceState.isConnecting || voiceState.isConfigured -> StarFireGold
                    else -> StarFireTextMuted
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        voiceState.isJoined -> Color(0xCC0A3D29)
                        voiceState.isConfigured -> Color(0xCC3B2B00)
                        else -> Color(0xBB1F172E)
                    },
                    border = BorderStroke(1.dp, qualityDotColor.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            if (!voiceState.isJoined && !voiceState.isConnecting) {
                                viewModel.retryVoiceConnection(hasMicPermission)
                            }
                        }
                        .testTag("agora_voice_status_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(qualityDotColor)
                        )
                        Text(
                            text = when {
                                voiceState.isJoined -> "HD Voice · ${voiceState.totalParticipantCount}"
                                voiceState.isConnecting -> voiceState.statusText.ifBlank { "Connecting…" }
                                voiceState.isConfigured -> "${voiceState.statusText.ifBlank { "Voice ready" }} · Tap"
                                else -> "Add AGORA_APP_ID"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (voiceState.isJoined) StarFireEmerald else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (voiceState.isJoined) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (voiceState.isDeafened) Color(0xCC4A1414) else StageSurfaceGlass,
                        border = BorderStroke(1.dp, if (voiceState.isDeafened) StarFireCoral else StageBorderGlass),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { viewModel.toggleDeafen() }
                            .testTag("agora_deafen_toggle")
                    ) {
                        Text(
                            text = if (voiceState.isDeafened) "🔇" else "🎧",
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StageSurfaceGlass,
                        border = BorderStroke(1.dp, StageBorderGlass),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { viewModel.toggleSpeakerphone() }
                            .testTag("agora_speaker_toggle")
                    ) {
                        Text(
                            text = if (voiceState.speakerphoneOn) "🔊" else "📞",
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                // Compact Diamond Received Counter ON/OFF toggle pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (showSeatDiamonds) Color(0xCC2C1A00) else Color(0xBB1E1629),
                    border = BorderStroke(1.dp, if (showSeatDiamonds) StarFireGold else Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            showSeatDiamonds = !showSeatDiamonds
                            roomPrefs.edit().putBoolean("show_seat_diamonds", showSeatDiamonds).apply()
                            onShowMessage(if (showSeatDiamonds) "Seat Diamond Counter ON" else "Seat Diamond Counter Hidden")
                        }
                        .testTag("room_diamonds_toggle_button")
                ) {
                    Text(
                        text = if (showSeatDiamonds) "💎 ON" else "💎 OFF",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (showSeatDiamonds) Color(0xFFFFE57F) else StarFireTextMuted,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Incoming Seat Invitation Banner (30s live countdown)
            val activeInvite = sysInvites.firstOrNull()
            if (activeInvite != null && userProfile != null && roomSystemViewModel != null) {
                SeatInvitationBanner(
                    invite = activeInvite,
                    onAccept = { roomSystemViewModel.respondInvitation(activeInvite, true, userProfile) },
                    onReject = { roomSystemViewModel.respondInvitation(activeInvite, false, userProfile) }
                )
            }

            if (roomState is UiState.Loading) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = StarFireGold)
                }
            } else if (room == null) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "This party room has ended.",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(onClick = onBack) {
                            Text("Back to Lobby", color = StarFireGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Announcement marquee pill
                if (room.announcement.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StageSurfaceGlass,
                        border = BorderStroke(1.dp, StarFireGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = room.announcement,
                            style = MaterialTheme.typography.bodySmall,
                            color = StarFireGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Live PK Battle Meter Bar (when host enables PK mode)
                AnimatedVisibility(visible = room.pkActive) {
                    PkBattleMeterBar(
                        redScore = room.pkRedScore,
                        blueScore = room.pkBlueScore,
                        onCheerRed = { viewModel.votePk(isRed = true, currentScore = room.pkRedScore) },
                        onCheerBlue = { viewModel.votePk(isRed = false, currentScore = room.pkBlueScore) },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                val activeSeatCount = when (room.seatCount.toInt()) {
                    4 -> 4; 6 -> 6; 9 -> 9; 12 -> 12; 16 -> 16; else -> 8
                }
                val fullSeats = remember(seats, room.id, room.hostId, activeSeatCount) {
                    (0 until activeSeatCount).map { idx ->
                        seats.firstOrNull { it.seatIndex.toInt() == idx }
                            ?: RoomSeat(seatIndex = idx.toLong(), roomId = room.id, hostId = room.hostId)
                    }
                }

                // Music, YouTube, Seats & BG controls live cleanly inside Toolbox (🧰 Tools)
                // so the mic seats and Royal Throne sit right at the top of the stage!

                // Now Playing Music Strip (persistent local/shared library or room-synced status)
                val activeTitle = playback.activeTrack?.title.orEmpty()
                if (activeTitle.isNotBlank() || room.musicTitle.isNotBlank()) {
                    RoomNowPlayingStrip(
                        title = activeTitle.ifBlank { room.musicTitle },
                        isPlaying = playback.isPlaying || (activeTitle.isBlank() && room.musicPlaying),
                        onPrev = if (allPlayableTracks.isNotEmpty()) ({ RoomAudioPlayerController.playPrevious(context, onShowMessage) }) else null,
                        onTogglePlay = {
                            if (playback.activeTrack != null) {
                                RoomAudioPlayerController.togglePlayPause()
                            } else {
                                showMusicDialog = true
                            }
                        },
                        onNext = if (allPlayableTracks.isNotEmpty()) ({ RoomAudioPlayerController.playNext(context, onShowMessage) }) else null,
                        onStop = {
                            RoomAudioPlayerController.stop()
                            viewModel.setMusicState("", false)
                        },
                        onOpenMusic = { showMusicDialog = true }
                    )
                }

                // Shared In-Room YouTube Player Card
                if (room.youtubeVideoId.isNotBlank()) {
                    RoomYouTubePlayerCard(
                        videoId = room.youtubeVideoId,
                        videoTitle = room.youtubeTitle,
                        expanded = youtubeExpanded,
                        onToggleExpand = { youtubeExpanded = !youtubeExpanded },
                        onClear = { viewModel.setYouTubeVideo("", "") }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Dynamic Gold 3D Circular Avatar Mic Seat Grid (4 / 6 / 8 / 9 / 12 / 16 seats — no Seat Open/Lock text!)
                val seatDiamondsByUser = remember(messages) {
                    val totals = mutableMapOf<String, Long>()
                    messages.filter { it.msgType == MessageType.GIFT.name && it.giftCoins > 0L }.forEach { msg ->
                        val key = msg.recipientId.ifBlank { msg.recipientName }
                        if (key.isNotBlank()) {
                            totals[key] = (totals[key] ?: 0L) + msg.giftCoins
                        }
                    }
                    totals
                }
                val perRow = when (activeSeatCount) { 4 -> 2; 6, 9 -> 3; else -> 4 }
                val seatRows = remember(fullSeats, perRow) { fullSeats.chunked(perRow) }
                Column(
                    verticalArrangement = Arrangement.spacedBy(if (activeSeatCount >= 12) 2.dp else 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                ) {
                    seatRows.forEach { rowSeats ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowSeats.forEach { seat ->
                                val memberMeta = sysMembers.firstOrNull { it.userId == seat.occupantId }
                                val vipTag = when {
                                    memberMeta != null && memberMeta.svipLevel > 0 -> "SVIP ${memberMeta.svipLevel}"
                                    memberMeta != null && memberMeta.vipLevel > 0 -> "VIP ${memberMeta.vipLevel}"
                                    seat.occupantId == myUid && (userProfile?.svipLevel ?: 0) > 0 -> "SVIP ${userProfile?.svipLevel}"
                                    seat.occupantId == myUid && (userProfile?.vipLevel ?: 0) > 0 -> "VIP ${userProfile?.vipLevel}"
                                    else -> ""
                                }
                                val remoteSpeaking = voiceState.isJoined &&
                                    seat.occupantId.isNotBlank() &&
                                    AgoraVoiceEngine.toAgoraUid(seat.occupantId) in voiceState.activeSpeakerUids
                                val seatReceived = when {
                                    seat.occupantId.isNotBlank() ->
                                        seatDiamondsByUser[seat.occupantId] ?: seatDiamondsByUser[seat.occupantName] ?: 0L
                                    seat.seatIndex == 0L -> seatDiamondsByUser[room.hostId] ?: 0L
                                    else -> 0L
                                }
                                VipGoldSeatTile(
                                    seat = seat,
                                    isMe = seat.occupantId == myUid,
                                    isHostSeat = seat.seatIndex == 0L,
                                    vipLabel = vipTag,
                                    amplitude = when {
                                        seat.occupantId == myUid -> liveMicAmplitude
                                        remoteSpeaking -> 0.45f
                                        else -> 0f
                                    },
                                    receivedDiamonds = seatReceived,
                                    showDiamonds = showSeatDiamonds,
                                    onClick = {
                                        val profile = userProfile ?: run {
                                            onShowMessage("Profile still syncing — try again in a second.")
                                            return@VipGoldSeatTile
                                        }
                                        when {
                                            seat.occupantId == myUid -> seatActionTarget = seat
                                            isHost || isModerator -> seatActionTarget = seat
                                            !seat.isOccupied && !seat.seatLocked -> {
                                                if (roomSystemViewModel != null) {
                                                    roomSystemViewModel.atomicTakeSeat(room.id, seat.seatIndex.toInt(), profile)
                                                } else {
                                                    viewModel.takeSeat(seat.seatIndex.toInt(), profile, seats)
                                                }
                                            }
                                            seat.seatLocked -> onShowMessage("Locked seat")
                                            else -> showOnlineSheet = true
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Emerald & Gold Winged Royal Gift Banner (modeled after user's reference screenshot)
                AnimatedVisibility(
                    visible = activeGiftBanner != null,
                    enter = slideInHorizontally { -it } + fadeIn(),
                    exit = slideOutHorizontally { it } + fadeOut(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    activeGiftBanner?.let { giftMsg ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(2.dp, Brush.horizontalGradient(listOf(Color(0xFFFFD166), Color(0xFFFFE57F), Color(0xFFF5A600)))),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF004D40), Color(0xFF00A859), Color(0xFF00695C))
                                        )
                                    )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    UserAvatar(
                                        avatarUrl = "",
                                        name = giftMsg.senderName,
                                        size = 36.dp,
                                        frame = AvatarFrame.GOLD,
                                        ringWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "@${giftMsg.senderName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color(0xFFFFE57F),
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            LevelBadge(level = giftMsg.senderLevel.toInt().coerceIn(1, 100))
                                        }
                                        Text(
                                            text = giftMsg.text,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFFFD166).copy(alpha = 0.25f),
                                        border = BorderStroke(1.dp, Color(0xFFFFE57F))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CardGiftcard,
                                            contentDescription = null,
                                            tint = Color(0xFFFFE57F),
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Scrolling Chat Stream + Floating Reaction Overlay
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    LazyColumn(
                        state = chatListState,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(messages, key = { idx, it -> it.id.ifBlank { "${it.senderId}_${it.text.hashCode()}_$idx" } }) { _, msg ->
                            RoomChatBubble(msg)
                        }
                    }

                    // Rising Floating Emoji Burst
                    floatingEmoji?.let { emoji ->
                        FloatingEmojiBurst(
                            emoji = emoji,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 22.dp, bottom = 12.dp)
                        )
                    }
                }

                // Quick Emoji Reaction Bar + More Emojis / Toolbox Shortcut
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                ) {
                    items(QuickReactions) { emoji ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = StageSurfaceGlass,
                            border = BorderStroke(0.75.dp, StageBorderGlass),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    val profile = userProfile
                                    if (profile != null) viewModel.sendReaction(profile, emoji)
                                    else onShowMessage("Profile still syncing — try again in a second.")
                                }
                                .testTag("reaction_$emoji")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(text = emoji, fontSize = 18.sp)
                            }
                        }
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0x662B1C06),
                            border = BorderStroke(1.dp, StarFireGold),
                            modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(50)).clickable { showReactionPicker = true }
                        ) {
                            Text("😊+", fontSize = 13.sp, color = Color(0xFFFFE57F), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0x662B1C06),
                            border = BorderStroke(1.dp, StarFireGold),
                            modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(50)).clickable { showToolboxSheet = true }.testTag("room_toolbox_pill")
                        ) {
                            Text("🧰 Tools", fontSize = 12.sp, color = Color(0xFFFFE57F), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0x662B1C06),
                            border = BorderStroke(1.dp, StarFireGold),
                            modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(50)).clickable { showGamesDialog = true }.testTag("room_games_pill")
                        ) {
                            Text("🎮 Games", fontSize = 12.sp, color = Color(0xFFFFE57F), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                }

                // Bottom Control Dock
                RoomBottomDock(
                    chatInput = chatInput,
                    onChatChange = { if (it.length <= 240) chatInput = it },
                    onSendChat = {
                        val profile = userProfile ?: run {
                            onShowMessage("Profile still syncing — try again in a second.")
                            return@RoomBottomDock
                        }
                        viewModel.sendChat(profile, chatInput)
                        chatInput = ""
                    },
                    onMicClick = {
                        val seat = mySeat
                        if (seat == null) {
                            val maxCount = when (room.seatCount.toInt()) { 4 -> 4; 6 -> 6; 9 -> 9; 12 -> 12; 16 -> 16; else -> 8 }
                            val firstEmpty = (0 until maxCount).map { idx ->
                                seats.firstOrNull { it.seatIndex.toInt() == idx }
                                    ?: RoomSeat(seatIndex = idx.toLong(), roomId = room.id, hostId = room.hostId)
                            }.firstOrNull { !it.isOccupied && !it.seatLocked }
                            val profile = userProfile
                            if (firstEmpty != null && profile != null) {
                                if (roomSystemViewModel != null) {
                                    roomSystemViewModel.atomicTakeSeat(room.id, firstEmpty.seatIndex.toInt(), profile)
                                } else {
                                    viewModel.takeSeat(firstEmpty.seatIndex.toInt(), profile, seats)
                                }
                            } else if (profile == null) {
                                onShowMessage("Profile still syncing — try again in a second.")
                            } else {
                                onShowMessage("All mic seats are currently full or locked.")
                            }
                        } else {
                            if (seat.micMuted && !hasMicPermission) {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                            viewModel.toggleMic(seat)
                        }
                    },
                    micActive = micLive,
                    onDiceClick = {
                        val profile = userProfile
                        if (profile != null) viewModel.rollRoomDice(profile)
                        else onShowMessage("Profile still syncing — try again in a second.")
                    },
                    onGamesClick = { showGamesDialog = true },
                    onGiftClick = {
                        if (userProfile != null) showGiftSheet = true
                        else onShowMessage("Profile still syncing — try again in a second.")
                    }
                )
            }
        }
    }

    // Room Music Player Dialog (persistent downloaded songs + shared online catalog)
    if (showMusicDialog && room != null) {
        RoomMusicDialog(
            trackTitle = playback.activeTrack?.title.orEmpty().ifBlank { room.musicTitle },
            activeTrackId = playback.activeTrack?.id.orEmpty(),
            savedTracks = allPlayableTracks,
            isPlaying = playback.isPlaying,
            hasLocalTrack = playback.activeTrack != null,
            positionMs = playback.positionMs,
            durationMs = playback.durationMs,
            volume = playback.volume,
            onPickAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
            onSelectTrack = { track ->
                if (playback.activeTrack?.id == track.id) {
                    RoomAudioPlayerController.togglePlayPause()
                } else {
                    RoomAudioPlayerController.playTrack(context, track, allPlayableTracks, onShowMessage)
                }
            },
            onDeleteTrack = { id ->
                if (playback.activeTrack?.id == id) RoomAudioPlayerController.stop()
                LocalMusicLibraryStore.removeTrack(context, id)
                onShowMessage("Removed song from library.")
            },
            onOpenFullLibrary = onOpenMusicLibrary,
            onPrev = { RoomAudioPlayerController.playPrevious(context, onShowMessage) },
            onNext = { RoomAudioPlayerController.playNext(context, onShowMessage) },
            onSeek = { RoomAudioPlayerController.seekTo(it) },
            onTogglePlay = { RoomAudioPlayerController.togglePlayPause() },
            onStop = {
                RoomAudioPlayerController.stop()
                viewModel.setMusicState("", false)
            },
            onVolumeChange = { vol -> RoomAudioPlayerController.setVolume(vol) },
            onDismiss = { showMusicDialog = false }
        )
    }

    // Room YouTube Share & Player Dialog
    if (showYouTubeDialog && room != null) {
        RoomYouTubeDialog(
            activeVideoId = room.youtubeVideoId,
            activeTitle = room.youtubeTitle,
            onShareVideo = { videoId, title ->
                youtubeExpanded = true
                viewModel.setYouTubeVideo(videoId, title)
            },
            onClearVideo = { viewModel.setYouTubeVideo("", "") },
            onDismiss = { showYouTubeDialog = false }
        )
    }

    // Room Seats & Layout Dialog (4 / 6 / 8 / 9 / 12 / 16 seats + Lock/Unlock All)
    if (showSeatsDialog && room != null) {
        val currentCount = when (room.seatCount.toInt()) { 4 -> 4; 6 -> 6; 9 -> 9; 12 -> 12; 16 -> 16; else -> 8 }
        RoomSeatsControlDialog(
            isHost = isHost,
            seatCount = currentCount,
            seats = seats,
            onChangeSeatCount = { newCount ->
                viewModel.changeSeatCount(room.hostId, newCount, seats)
            },
            onLockAllOpen = { viewModel.bulkSetSeatLock(seats, lock = true) },
            onUnlockAll = { viewModel.bulkSetSeatLock(seats, lock = false) },
            onTakeOpenSeat = {
                val profile = userProfile ?: return@RoomSeatsControlDialog
                val firstOpen = (0 until currentCount).map { idx ->
                    seats.firstOrNull { it.seatIndex.toInt() == idx }
                        ?: RoomSeat(seatIndex = idx.toLong(), roomId = room.id, hostId = room.hostId)
                }.firstOrNull { !it.isOccupied && !it.seatLocked }
                if (firstOpen != null) {
                    if (roomSystemViewModel != null) {
                        roomSystemViewModel.atomicTakeSeat(room.id, firstOpen.seatIndex.toInt(), profile)
                    } else {
                        viewModel.takeSeat(firstOpen.seatIndex.toInt(), profile, seats)
                    }
                } else onShowMessage("All mic seats are currently full or locked.")
            },
            onDismiss = { showSeatsDialog = false }
        )
    }

    // Exact 6-Category Gift Panel Modal
    if (showGiftSheet && room != null && userProfile != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showGiftSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF120C06),
            contentColor = StarFireTextPrimary
        ) {
            RivaGiftPanelSheet(
                userCoins = userProfile.coins,
                hostId = room.hostId,
                hostName = room.hostName,
                occupiedSeats = seats.filter { it.isOccupied },
                currentUserId = myUid,
                currentUserName = userProfile.displayName,
                disabledGiftIds = sysSettings.disabledGiftIds.toSet(),
                onOpenRecharge = {
                    showGiftSheet = false
                    onOpenRecharge()
                },
                onSendGift = { gift, qty, receiverId, receiverName ->
                    if (roomSystemViewModel != null) {
                        roomSystemViewModel.sendExtendedGift(room, userProfile, gift, qty, receiverId, receiverName) {
                            showGiftSheet = false
                        }
                    } else {
                        showGiftSheet = false
                    }
                }
            )
        }
    }

    // Toolbox Sheet (Permission-Aware)
    if (showToolboxSheet && room != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showToolboxSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF120C06)
        ) {
            RoomToolboxSheet(
                isHost = isHost,
                isModerator = isModerator,
                showSeatDiamonds = showSeatDiamonds,
                onToggleSeatDiamonds = {
                    showSeatDiamonds = !showSeatDiamonds
                    roomPrefs.edit().putBoolean("show_seat_diamonds", showSeatDiamonds).apply()
                    showToolboxSheet = false
                    onShowMessage(if (showSeatDiamonds) "Seat Diamond Counter ON" else "Seat Diamond Counter Hidden")
                },
                onEditRoom = { showToolboxSheet = false; showEditRoomDialog = true },
                onOpenSeats = { showToolboxSheet = false; showSeatsDialog = true },
                onOpenOnlineUsers = { showToolboxSheet = false; showOnlineSheet = true },
                onOpenRankings = { showToolboxSheet = false; showRankingsDialog = true },
                onOpenGames = { showToolboxSheet = false; showGamesDialog = true },
                onOpenMusic = { showToolboxSheet = false; showPlaylistDialog = true },
                onOpenYouTube = { showToolboxSheet = false; showYouTubeDialog = true },
                onOpenThemes = { showToolboxSheet = false; showThemeDialog = true },
                onTogglePk = { showToolboxSheet = false; viewModel.togglePk(!room.pkActive) },
                onReportRoom = { showToolboxSheet = false; roomSystemViewModel?.reportRoom(room.id, "Reported via Toolbox") },
                onShareRoom = { showToolboxSheet = false; onShowMessage("Shared Room ID: ${room.roomCode.ifBlank { room.id.take(6).uppercase() }}") },
                onLeaveOrClose = { showToolboxSheet = false; showEndDialog = true }
            )
        }
    }

    // Online Users & Member Management Sheet
    if (showOnlineSheet && room != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showOnlineSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF120C06)
        ) {
            RoomOnlineUsersSheet(
                currentUserId = myUid,
                isHost = isHost,
                isModerator = isModerator,
                members = sysMembers,
                moderators = sysModerators,
                seats = seats,
                followedIds = followedIds,
                blacklist = sysBlacklist,
                onFollowToggle = onToggleFollow,
                onInviteSeat = { seatIdx, uid, name ->
                    val p = userProfile ?: return@RoomOnlineUsersSheet
                    roomSystemViewModel?.sendSeatInvitation(room.id, room.title, seatIdx, p, uid, name)
                },
                onAssignRole = { uid, name, role ->
                    roomSystemViewModel?.assignModerator(room.id, uid, name, role)
                },
                onTransferHost = { member ->
                    val p = userProfile ?: return@RoomOnlineUsersSheet
                    roomSystemViewModel?.transferHost(
                        room.id,
                        UserProfile(userId = member.userId, displayName = member.displayName, avatarUrl = member.avatarUrl),
                        p
                    )
                },
                onBlacklist = { uid, name -> roomSystemViewModel?.blacklistUser(room.id, uid, name, "Removed by host/mod") },
                onRemoveBlacklist = { docId -> roomSystemViewModel?.unblacklist(docId) }
            )
        }
    }

    if (showRankingsDialog && room != null) {
        RoomRankingsSheet(room = room, members = sysMembers, onDismiss = { showRankingsDialog = false })
    }

    if (showGamesDialog && room != null && userProfile != null) {
        RoomGameCenterSheet(
            userCoins = userProfile.coins,
            enabledGameNames = sysSettings.enabledGames.toSet(),
            history = sysGameHistory,
            isBusy = sysBusy,
            onPlay = { game, bet, onRes -> roomSystemViewModel?.playGame(room.id, userProfile, game, bet, onRes) },
            onDismiss = { showGamesDialog = false }
        )
    }

    if (showReactionPicker) {
        RivaReactionPickerSheet(
            onPick = { emoji -> userProfile?.let { viewModel.sendReaction(it, emoji) } },
            onDismiss = { showReactionPicker = false }
        )
    }

    if (showPlaylistDialog && room != null) {
        RoomPlaylistDialog(
            playlist = sysPlaylist,
            onRequestTrack = { title -> roomSystemViewModel?.requestTrack(room.id, title, userProfile?.displayName ?: "Guest") },
            onRemoveTrack = { id -> roomSystemViewModel?.removeTrack(id) },
            onOpenLocalAudio = { showMusicDialog = true },
            onDismiss = { showPlaylistDialog = false }
        )
    }

    if (showEditRoomDialog && room != null) {
        RoomEditSettingsDialog(
            room = room,
            onSave = { title, ann, welcome, priv, pin ->
                roomSystemViewModel?.updateRoomSettings(room.id, title, ann, welcome, priv, pin)
            },
            onDismiss = { showEditRoomDialog = false }
        )
    }

    // Open Room Theme Switcher Dialog (available to anyone + zero-permission gallery photo picker!)
    if (showThemeDialog && room != null) {
        val owned = userProfile?.ownedItems.orEmpty()
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            containerColor = StarFireSurface,
            titleContentColor = StarFireTextPrimary,
            title = { Text("Choose Room Background", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StarFireViolet.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, StarFireViolet.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                                showThemeDialog = false
                            }
                            .testTag("pick_custom_theme_photo")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = StarFireViolet, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pick Own Photo (Free)", style = MaterialTheme.typography.labelLarge, color = StarFireViolet, fontWeight = FontWeight.Bold)
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(310.dp)
                    ) {
                        items(RoomThemeKey.entries) { theme ->
                            val unlocked = theme.isFree || owned.contains("theme_${theme.name}")
                            val selected = customBackdropUri == null && room.themeKey == theme.name
                            val photoRes = roomThemeDrawableRes(theme.name)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Transparent,
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) StarFireCoral else StarFireOutline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(roomCardGradient(theme.name))
                                    .clickable {
                                        if (unlocked) {
                                            customBackdropUri = null
                                            viewModel.switchTheme(theme)
                                            showThemeDialog = false
                                        } else {
                                            onShowMessage("Unlock ${theme.label} inside Star Store (${theme.coinCost} coins)!")
                                        }
                                    }
                                    .testTag("theme_option_${theme.name.lowercase()}")
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (photoRes != null) {
                                        AsyncImage(
                                            model = photoRes,
                                            contentDescription = theme.label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.35f))
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = theme.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.align(Alignment.BottomStart)
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Active",
                                                tint = Color(0xFFFFE57F),
                                                modifier = Modifier.align(Alignment.TopEnd).size(18.dp)
                                            )
                                        } else if (!unlocked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "Locked",
                                                tint = Color.White,
                                                modifier = Modifier.align(Alignment.TopEnd).size(16.dp)
                                            )
                                        } else if (theme.isFree) {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = StarFireEmerald,
                                                modifier = Modifier.align(Alignment.TopStart)
                                            ) {
                                                Text("FREE", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Close", color = StarFireTextSecondary)
                }
            }
        )
    }

    // Seat Action Dialog (self or host)
    seatActionTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { seatActionTarget = null },
            containerColor = StarFireSurface,
            titleContentColor = StarFireTextPrimary,
            textContentColor = StarFireTextSecondary,
            title = { Text("Mic Seat ${target.seatIndex + 1}", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    when {
                        target.occupantId == myUid -> "Control your mic or step down to audience."
                        target.seatLocked -> "This seat is locked. Unlock it so guests can join?"
                        target.isOccupied -> "Host controls for ${target.occupantName}."
                        else -> "Lock this empty seat or take the mic yourself."
                    }
                )
            },
            confirmButton = {
                if (target.occupantId == myUid) {
                    TextButton(
                        onClick = {
                            if (target.micMuted && !hasMicPermission) {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                            viewModel.toggleMic(target)
                            seatActionTarget = null
                        }
                    ) {
                        Text(if (target.micMuted) "Unmute Mic" else "Mute Mic", color = StarFireCyan, fontWeight = FontWeight.Bold)
                    }
                } else if (isHost) {
                    Row {
                        if (!target.isOccupied && userProfile != null) {
                            TextButton(
                                onClick = {
                                    if (roomSystemViewModel != null) {
                                        roomSystemViewModel.atomicTakeSeat(target.roomId, target.seatIndex.toInt(), userProfile)
                                    } else {
                                        viewModel.takeSeat(target.seatIndex.toInt(), userProfile, seats)
                                    }
                                    seatActionTarget = null
                                }
                            ) {
                                Text("Sit Here", color = StarFireGold, fontWeight = FontWeight.Black)
                            }
                        }
                        TextButton(
                            onClick = {
                                viewModel.toggleSeatLock(target)
                                seatActionTarget = null
                            }
                        ) {
                            Text(if (target.seatLocked) "Unlock Seat" else "Lock Seat", color = StarFireViolet, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            dismissButton = {
                Row {
                    if (target.occupantId == myUid && target.seatIndex != 0L) {
                        TextButton(
                            onClick = {
                                viewModel.leaveSeat(target.seatIndex.toInt())
                                seatActionTarget = null
                            }
                        ) {
                            Text("Step Down", color = StarFireCoral, fontWeight = FontWeight.Bold)
                        }
                    } else if (isHost && target.isOccupied && target.occupantId != myUid) {
                        TextButton(
                            onClick = {
                                viewModel.leaveSeat(target.seatIndex.toInt())
                                seatActionTarget = null
                            }
                        ) {
                            Text("Remove", color = StarFireCoral, fontWeight = FontWeight.Bold)
                        }
                    }
                    TextButton(onClick = { seatActionTarget = null }) {
                        Text("Close", color = StarFireTextSecondary)
                    }
                }
            }
        )
    }

    // Leave / Close / Report Room Confirmation
    if (showEndDialog && room != null) {
        RoomLeaveConfirmDialog(
            isHost = isHost,
            onLeave = {
                showEndDialog = false
                mySeat?.let { roomSystemViewModel?.releaseSeatSession(room.id, it.seatIndex.toInt()) }
                roomSystemViewModel?.leavePresence(room.id)
                viewModel.leaveRoom()
                onBack()
            },
            onCloseRoom = {
                showEndDialog = false
                roomSystemViewModel?.leavePresence(room.id)
                viewModel.endRoom(onEnded = onBack)
            },
            onReport = { roomSystemViewModel?.reportRoom(room.id, "Reported on exit") },
            onDismiss = { showEndDialog = false }
        )
    }
}

@Composable
private fun RoomTopBar(
    room: PartyRoom?,
    isHost: Boolean,
    onBack: () -> Unit,
    onOpenThemes: () -> Unit,
    onTogglePk: () -> Unit,
    onEndRoom: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("room_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Leave room",
                tint = Color.White
            )
        }

        if (room != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = StageSurfaceGlass,
                border = BorderStroke(1.dp, StageBorderGlass),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    UserAvatar(
                        avatarUrl = room.hostAvatarUrl,
                        name = room.hostName,
                        size = 34.dp,
                        frame = AvatarFrame.GOLD,
                        ringWidth = 1.5.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.HeadsetMic,
                                contentDescription = null,
                                tint = StarFireCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${room.activeCount.coerceAtLeast(1L)} • ${formatCompactNumber(room.totalGiftValue)} gifts",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarFireGold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        if (room != null) {
            IconButton(
                onClick = onOpenThemes,
                modifier = Modifier.testTag("room_theme_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = "Change room theme",
                    tint = Color.White
                )
            }
        }
        if (isHost && room != null) {
            IconButton(
                onClick = onTogglePk,
                modifier = Modifier.testTag("room_pk_toggle_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = if (room.pkActive) "Stop PK Battle" else "Start PK Battle",
                    tint = if (room.pkActive) StarFireGold else Color.White
                )
            }
            IconButton(
                onClick = onEndRoom,
                modifier = Modifier.testTag("end_room_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "End room",
                    tint = StarFireCoral
                )
            }
        }
    }
}

@Composable
private fun PkBattleMeterBar(
    redScore: Long,
    blueScore: Long,
    onCheerRed: () -> Unit,
    onCheerBlue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val total = (redScore + blueScore).coerceAtLeast(1L)
    val rawRatio = if (redScore == 0L && blueScore == 0L) 0.5f else (redScore.toFloat() / total.toFloat()).coerceIn(0.15f, 0.85f)
    val animatedRatio by animateFloatAsState(targetValue = rawRatio, animationSpec = tween(420), label = "pk_ratio")

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = StageSurfaceGlass,
        border = BorderStroke(1.dp, StarFireGold.copy(alpha = 0.55f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(StarFireCoral.copy(alpha = 0.85f))
                        .clickable(onClick = onCheerRed)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("pk_cheer_red")
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = "Cheer Red Team", tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Red $redScore", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "PK BATTLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = StarFireGold,
                    fontWeight = FontWeight.ExtraBold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(StarFireCyan.copy(alpha = 0.85f))
                        .clickable(onClick = onCheerBlue)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("pk_cheer_blue")
                ) {
                    Text("Blue $blueScore", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Rounded.Bolt, contentDescription = "Cheer Blue Team", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(animatedRatio)
                        .background(Brush.horizontalGradient(listOf(StarFireCoral, StarFireFlame)))
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f - animatedRatio)
                        .background(Brush.horizontalGradient(listOf(StarFireViolet, StarFireCyan)))
                )
            }
        }
    }
}

@Composable
private fun FloatingEmojiBurst(
    emoji: String,
    modifier: Modifier = Modifier,
) {
    val rise = remember(emoji) { Animatable(0f) }
    LaunchedEffect(emoji) {
        rise.snapTo(0f)
        rise.animateTo(1f, animationSpec = tween(durationMillis = 1600, easing = FastOutSlowInEasing))
    }
    Text(
        text = emoji,
        fontSize = (32 + (rise.value * 14f)).sp,
        modifier = modifier
            .offset { IntOffset(0, -(rise.value * 210f).roundToInt()) }
            .alpha(1f - rise.value)
    )
}

@Composable
private fun SpeakingMicRing(amplitude: Float) {
    val pulse = rememberInfiniteTransition(label = "mic_pulse")
    val animScale by pulse.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale"
    )
    Box(
        modifier = Modifier
            .size(60.dp)
            .scale(if (amplitude > 0.05f) 1f + amplitude * 0.25f else animScale)
            .clip(CircleShape)
            .border(2.dp, StarFireCyan.copy(alpha = 0.85f), CircleShape)
    )
}

@Composable
private fun MicSeatTile(
    seat: RoomSeat,
    isMe: Boolean,
    isRoomHostSeat: Boolean,
    userFrame: AvatarFrame?,
    amplitude: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSpeakingVisual = seat.isOccupied && !seat.micMuted && (seat.speaking || amplitude > 0.08f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("mic_seat_${seat.seatIndex}")
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(66.dp)) {
            if (isSpeakingVisual) {
                SpeakingMicRing(amplitude = amplitude)
            }
            if (seat.isOccupied) {
                val frame = userFrame ?: if (isRoomHostSeat) AvatarFrame.GOLD else AvatarFrame.CYAN
                UserAvatar(
                    avatarUrl = seat.occupantAvatarUrl,
                    name = seat.occupantName,
                    size = 54.dp,
                    frame = frame,
                    ringWidth = 2.5.dp
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (seat.micMuted) StarFireCoral else StarFireEmerald)
                        .border(1.5.dp, StageBgDeep, CircleShape)
                ) {
                    Icon(
                        imageVector = if (seat.micMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
                if (isRoomHostSeat) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "Host",
                        tint = StarFireGold,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-2).dp)
                            .size(18.dp)
                    )
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = StageSurfaceGlass,
                    border = BorderStroke(
                        1.dp,
                        if (seat.seatLocked) StarFireCoral.copy(alpha = 0.65f) else StageBorderGlass
                    ),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (seat.seatLocked) Icons.Rounded.Lock else Icons.Rounded.Chair,
                            contentDescription = if (seat.seatLocked) "Locked seat" else "Open seat",
                            tint = if (seat.seatLocked) StarFireCoral else Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = when {
                seat.isOccupied -> if (isMe) "${seat.occupantName} (You)" else seat.occupantName
                seat.seatLocked -> "Locked"
                else -> "Seat ${seat.seatIndex + 1}"
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (seat.isOccupied) Color.White else Color.White.copy(alpha = 0.68f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RoomChatBubble(msg: RoomMessage) {
    val type = MessageType.safeValueOf(msg.msgType)
    val bgColor = when (type) {
        MessageType.GIFT -> StarFireCoral.copy(alpha = 0.34f)
        MessageType.SYSTEM -> StarFireGold.copy(alpha = 0.22f)
        MessageType.GAME -> StarFireCyan.copy(alpha = 0.24f)
        else -> Color.Black.copy(alpha = 0.34f)
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(
            width = 0.75.dp,
            color = when (type) {
                MessageType.GIFT -> StarFireGold.copy(alpha = 0.6f)
                MessageType.SYSTEM -> StarFireGold.copy(alpha = 0.4f)
                MessageType.GAME -> StarFireCyan.copy(alpha = 0.5f)
                else -> Color.White.copy(alpha = 0.14f)
            }
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            LevelBadge(level = msg.senderLevel.toInt().coerceIn(1, 100))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${msg.senderName}: ",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = StarFireGold
            )
            Text(
                text = msg.text,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}

@Composable
private fun RoomBottomDock(
    chatInput: String,
    onChatChange: (String) -> Unit,
    onSendChat: () -> Unit,
    onMicClick: () -> Unit,
    micActive: Boolean,
    onDiceClick: () -> Unit,
    onGamesClick: () -> Unit,
    onGiftClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.32f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StageSurfaceGlass,
            border = BorderStroke(1.dp, StageBorderGlass),
            modifier = Modifier.weight(1f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = chatInput,
                    onValueChange = onChatChange,
                    placeholder = {
                        Text(
                            stringResource(id = R.string.chat_placeholder),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("room_chat_input")
                )
                if (chatInput.isNotBlank()) {
                    IconButton(
                        onClick = onSendChat,
                        modifier = Modifier.testTag("room_send_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = StarFireGold
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = onMicClick,
            modifier = Modifier
                .clip(CircleShape)
                .background(if (micActive) StarFireEmerald else StageSurfaceGlass)
                .testTag("room_mic_toggle_button")
        ) {
            Icon(
                imageVector = if (micActive) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                contentDescription = if (micActive) "Mute mic" else "Turn on mic",
                tint = Color.White
            )
        }

        IconButton(
            onClick = onDiceClick,
            modifier = Modifier
                .clip(CircleShape)
                .background(StageSurfaceGlass)
                .testTag("room_dice_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Casino,
                contentDescription = "Roll dice",
                tint = StarFireCyan
            )
        }

        IconButton(
            onClick = onGamesClick,
            modifier = Modifier
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF6A1B9A), Color(0xFF8E24AA))))
                .testTag("room_games_bottom_button")
        ) {
            Text("🎮", fontSize = 18.sp)
        }

        IconButton(
            onClick = onGiftClick,
            modifier = Modifier
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(StarFireCoral, StarFireFlame, StarFireGold)))
                .testTag("room_gift_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = "Send gift",
                tint = Color.White
            )
        }
    }
}
