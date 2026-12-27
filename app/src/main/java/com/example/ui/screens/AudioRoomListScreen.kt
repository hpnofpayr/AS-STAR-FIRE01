package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PartyRoom
import com.example.data.RoomCategory
import com.example.ui.components.AudioEqualizerStrip
import com.example.ui.components.RoyalCastleBackdrop
import com.example.ui.components.SoundwaveJoinPill
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatCompactNumber
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireOutline
import com.example.ui.theme.StarFireSurface
import com.example.ui.theme.StarFireTextSecondary

private enum class AudioFilterChip(val label: String, val icon: ImageVector, val tint: Color) {
    HOT("Hot", Icons.Rounded.Whatshot, Color(0xFFFF9100)),
    NEW("New", Icons.Rounded.Star, Color(0xFFFFD166)),
    MUSIC("Music", Icons.Rounded.MusicNote, Color(0xFFE040FB)),
    GAME("Game", Icons.Rounded.SportsEsports, Color(0xFF40C4FF)),
}

@Composable
fun AudioRoomListScreen(
    roomsState: UiState<List<PartyRoom>>,
    onOpenRoom: (String) -> Unit,
    onHostRoom: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeFilter by remember { mutableStateOf(AudioFilterChip.HOT) }

    Box(modifier = modifier.fillMaxSize()) {
        RoyalCastleBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Bar: Back | Audio Room | Golden Music Note / Host
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(onClick = onBackToHome, modifier = Modifier.testTag("audio_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "Audio Room",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(onClick = onHostRoom, modifier = Modifier.testTag("audio_host_button")) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = "Create Audio Room", tint = StarFireGold, modifier = Modifier.size(28.dp))
                }
            }

            // Gold divider line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, StarFireGold.copy(alpha = 0.7f), Color.Transparent)))
            )

            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Welcome Hero Banner with golden microphone
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        border = BorderStroke(
                            1.5.dp,
                            Brush.horizontalGradient(listOf(StarFireGold, Color(0xFFE040FB), StarFireGold))
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF3E1266), Color(0xFF210B4A), Color(0xFF1A0938)))
                            )
                            .clickable(onClick = onHostRoom)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(listOf(StarFireGold.copy(alpha = 0.35f), Color.Transparent))
                                    )
                                    .border(2.dp, Brush.linearGradient(listOf(Color(0xFFFFF3C4), StarFireGold, StarFireFlame)), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Audio Mic",
                                    tint = Color(0xFFFFE57F),
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Welcome to",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "AS Star Fire",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color(0xFFFFE57F),
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Audio Room",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Sing • Talk • Make Friends",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFE57F)
                                )
                            }
                        }
                    }
                }

                // 4 Filter Chips: Hot | New | Music | Game
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AudioFilterChip.entries.filter { it != AudioFilterChip.GAME }.forEach { chip ->
                            val selected = activeFilter == chip
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Transparent,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) Color(0xFFFFE57F) else StarFireOutline.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) Brush.horizontalGradient(listOf(Color(0xFF7B1FA2), Color(0xFFD500F9)))
                                        else Brush.horizontalGradient(listOf(Color(0xFF1D0E47), Color(0xFF170B38)))
                                    )
                                    .clickable { activeFilter = chip }
                                    .testTag("audio_filter_${chip.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Icon(chip.icon, contentDescription = null, tint = chip.tint, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = chip.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Rooms List
                when (roomsState) {
                    is UiState.Loading -> {
                        item {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(160.dp)) {
                                CircularProgressIndicator(color = StarFireGold)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = StarFireSurface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(roomsState.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
                            }
                        }
                    }
                    is UiState.Success -> {
                        val filtered = when (activeFilter) {
                            AudioFilterChip.HOT -> roomsState.data.sortedByDescending { it.activeCount * 10L + it.totalGiftValue }
                            AudioFilterChip.NEW -> roomsState.data.sortedByDescending { it.createdAt?.seconds ?: 0L }
                            AudioFilterChip.MUSIC -> roomsState.data.filter { RoomCategory.safeValueOf(it.category) == RoomCategory.MUSIC }
                            AudioFilterChip.GAME -> roomsState.data.filter { RoomCategory.safeValueOf(it.category) == RoomCategory.GAMES }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = StarFireSurface,
                                    border = BorderStroke(1.dp, StarFireGold.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(24.dp)
                                    ) {
                                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = StarFireGold, modifier = Modifier.size(36.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "No ${activeFilter.label} rooms live yet",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Start your own AS Star Fire audio room and invite friends to sing & chat!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StarFireTextSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Button(
                                            onClick = onHostRoom,
                                            shape = RoundedCornerShape(24.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(24.dp))
                                                .background(Brush.horizontalGradient(listOf(Color(0xFFFFE57F), StarFireGold, StarFireFlame)))
                                                .testTag("audio_empty_host_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF2B1800), modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Start Audio Room", color = Color(0xFF2B1800), fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { room ->
                                AudioRoomDiscoveryRow(room = room, onClick = { onOpenRoom(room.id) })
                            }
                        }
                    }
                }
            }

            // Bottom Animated Equalizer Waveform Strip with centered music note (exact reference)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF170838)))
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                AudioEqualizerStrip()
            }
        }
    }
}

@Composable
private fun AudioRoomDiscoveryRow(room: PartyRoom, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.4.dp,
            brush = Brush.horizontalGradient(listOf(StarFireGold.copy(alpha = 0.8f), Color(0xFFE040FB).copy(alpha = 0.7f), StarFireGold.copy(alpha = 0.5f)))
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF2B1366), Color(0xFF180B3B))))
            .clickable(onClick = onClick)
            .testTag("audio_room_card_${room.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.padding(bottom = 4.dp)) {
                UserAvatar(
                    avatarUrl = room.hostAvatarUrl,
                    name = room.hostName,
                    size = 58.dp,
                    ringColors = listOf(Color(0xFFFFE57F), StarFireGold, Color(0xFF9C4DFF)),
                    ringWidth = 2.5.dp
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(y = 5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF1744), Color(0xFF9C4DFF))))
                        .border(0.8.dp, Color(0xFFFFE57F), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (room.pkActive) "PK" else "LIVE",
                        fontSize = 8.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = room.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = room.announcement.ifBlank { "${room.hostName} • ${RoomCategory.safeValueOf(room.category).label}" },
                    style = MaterialTheme.typography.bodySmall,
                    color = StarFireTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Group, contentDescription = null, tint = Color(0xFFE040FB), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatCompactNumber(room.activeCount.coerceAtLeast(1L)),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            SoundwaveJoinPill()
        }
    }
}
