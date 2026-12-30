package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExtendedRoomPrivacy
import com.example.data.GameSessionRecord
import com.example.data.MusicPlaylistItem
import com.example.data.PartyRoom
import com.example.data.RankingPeriod
import com.example.data.RoomBlacklistEntry
import com.example.data.RoomGameType
import com.example.data.RoomMemberRecord
import com.example.data.RoomModeratorRecord
import com.example.data.RoomRankingType
import com.example.data.RoomRole
import com.example.data.RoomSeat
import com.example.data.UserProfile
import com.example.ui.components.AnimatedGoldFrameAvatar
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldCard
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipGoldRoyal
import com.example.ui.components.VipLevelPill
import com.example.ui.components.VipTextMuted
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald

@Composable
fun RoomToolboxSheet(
    isHost: Boolean,
    isModerator: Boolean,
    showSeatDiamonds: Boolean = true,
    onToggleSeatDiamonds: () -> Unit = {},
    onEditRoom: () -> Unit,
    onOpenSeats: () -> Unit,
    onOpenOnlineUsers: () -> Unit,
    onOpenRankings: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenThemes: () -> Unit,
    onTogglePk: () -> Unit,
    onReportRoom: () -> Unit,
    onShareRoom: () -> Unit,
    onLeaveOrClose: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF120C06))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("VIP Room Toolbox", style = MaterialTheme.typography.titleMedium, color = VipGoldHighlight, fontWeight = FontWeight.Black)

        Text("Media, Seats & Stage", fontSize = 11.sp, color = VipGoldBright, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ToolTile("🎵", "Music", onOpenMusic, Modifier.weight(1f), "tool_music")
            ToolTile("▶️", "YouTube", onOpenYouTube, Modifier.weight(1f), "tool_youtube")
            ToolTile("🪑", "Seats", onOpenSeats, Modifier.weight(1f), "tool_seats")
            ToolTile("🎨", "Theme BG", onOpenThemes, Modifier.weight(1f), "tool_theme")
        }

        Text("Entertainment & Display", fontSize = 11.sp, color = VipGoldBright, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ToolTile("🎮", "Games", onOpenGames, Modifier.weight(1f), "tool_games")
            ToolTile("🏆", "Rankings", onOpenRankings, Modifier.weight(1f), "tool_rankings")
            ToolTile(
                "💎",
                if (showSeatDiamonds) "Dia: ON" else "Dia: OFF",
                onToggleSeatDiamonds,
                Modifier.weight(1f),
                "tool_toggle_diamonds"
            )
            if (isHost || isModerator) {
                ToolTile("⚔️", "PK Mode", onTogglePk, Modifier.weight(1f), "tool_pk")
            } else {
                ToolTile("👥", "Members", onOpenOnlineUsers, Modifier.weight(1f), "tool_members")
            }
        }

        Text("Social & Safety", fontSize = 11.sp, color = VipGoldBright, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (isHost || isModerator) {
                ToolTile("⚙️", "Settings", onEditRoom, Modifier.weight(1f), "tool_settings")
                ToolTile("👥", "Members", onOpenOnlineUsers, Modifier.weight(1f), "tool_members")
            } else {
                ToolTile("🔗", "Share", onShareRoom, Modifier.weight(1f), "tool_share")
            }
            if (isHost || isModerator) {
                ToolTile("🔗", "Share", onShareRoom, Modifier.weight(1f), "tool_share")
            } else {
                ToolTile("🚩", "Report", onReportRoom, Modifier.weight(1f), "tool_report")
            }
            ToolTile("🚪", if (isHost) "Close" else "Exit", onLeaveOrClose, Modifier.weight(1f), "tool_exit")
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun ToolTile(emoji: String, label: String, onClick: () -> Unit, modifier: Modifier, tag: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = VipCardDarkElevated,
        border = BorderStroke(1.dp, VipGoldDeep),
        modifier = modifier.height(68.dp).clickable(onClick = onClick).testTag(tag)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(emoji, fontSize = 20.sp)
            Text(label, fontSize = 10.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RoomOnlineUsersSheet(
    currentUserId: String,
    isHost: Boolean,
    isModerator: Boolean,
    members: List<RoomMemberRecord>,
    moderators: List<RoomModeratorRecord>,
    seats: List<RoomSeat>,
    followedIds: Set<String>,
    blacklist: List<RoomBlacklistEntry>,
    onFollowToggle: (String, String, Boolean) -> Unit,
    onInviteSeat: (Int, String, String) -> Unit,
    onAssignRole: (String, String, RoomRole) -> Unit,
    onTransferHost: (RoomMemberRecord) -> Unit,
    onBlacklist: (String, String) -> Unit,
    onRemoveBlacklist: (String) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(0) } // 0=All, 1=Following, 2=On Seat, 3=Blacklist
    val seatedIds = remember(seats) { seats.map { it.occupantId }.filter { it.isNotBlank() }.toSet() }
    val firstOpenSeat = remember(seats) { seats.firstOrNull { !it.isOccupied && !it.seatLocked }?.seatIndex?.toInt() ?: 1 }
    val modRoles = remember(moderators) { moderators.associate { it.userId to it.role } }

    val filtered = remember(members, search, filter, followedIds, seatedIds) {
        members.filter { m ->
            val matchQ = search.isBlank() || m.displayName.contains(search, true) || m.numericId.toString().contains(search)
            val matchF = when (filter) {
                1 -> m.userId in followedIds
                2 -> m.userId in seatedIds
                else -> true
            }
            matchQ && matchF
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().background(Color(0xFF120C06)).padding(14.dp)
    ) {
        Text("Online Members (${members.size})", style = MaterialTheme.typography.titleMedium, color = VipGoldHighlight, fontWeight = FontWeight.Black)
        OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Search name or ID…") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val labels = if (isHost || isModerator) listOf("All", "Following", "On Seat", "Blacklist (${blacklist.size})") else listOf("All", "Following", "On Seat")
            items(labels.indices.toList()) { i ->
                val sel = filter == i
                Surface(shape = RoundedCornerShape(50), color = if (sel) VipGoldBright else VipCardDarkElevated, modifier = Modifier.clickable { filter = i }) {
                    Text(labels[i], fontSize = 11.sp, color = if (sel) Color(0xFF1F1200) else VipGoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(290.dp)) {
            if (filter == 3) {
                items(blacklist, key = { it.id }) { b ->
                    VipGoldCard(contentPadding = 10.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(b.displayName, color = StarFireCoral, fontWeight = FontWeight.Bold)
                                Text(b.reason, fontSize = 10.sp, color = VipTextMuted)
                            }
                            TextButton(onClick = { onRemoveBlacklist(b.id) }) { Text("Unblock", color = StarFireEmerald) }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.userId }) { m ->
                    val roleLabel = modRoles[m.userId] ?: m.role
                    val isFollow = m.userId in followedIds
                    VipGoldCard(contentPadding = 10.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AnimatedGoldFrameAvatar(m.avatarUrl, m.displayName, com.example.data.AvatarFrame.GOLD, 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(m.displayName, color = VipGoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    if (roleLabel != RoomRole.USER.name) VipLevelPill(roleLabel.take(6), VipGoldBright)
                                }
                                Text("${m.countryFlag} ID: ${m.numericId} · W${m.wealthLevel} · C${m.charmLevel}", fontSize = 10.sp, color = VipTextMuted)
                            }
                            if (m.userId != currentUserId) {
                                TextButton(onClick = { onFollowToggle(m.userId, m.displayName, isFollow) }) {
                                    Text(if (isFollow) "Following" else "Follow", fontSize = 10.sp, color = if (isFollow) StarFireEmerald else VipGoldBright)
                                }
                            }
                        }
                        if ((isHost || isModerator) && m.userId != currentUserId) {
                            Spacer(modifier = Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item { SmallActionChip("Invite Seat #${firstOpenSeat + 1}") { onInviteSeat(firstOpenSeat, m.userId, m.displayName) } }
                                if (isHost) {
                                    item { SmallActionChip("Make Admin") { onAssignRole(m.userId, m.displayName, RoomRole.ROOM_ADMIN) } }
                                    item { SmallActionChip("Make Mod") { onAssignRole(m.userId, m.displayName, RoomRole.MODERATOR) } }
                                    item { SmallActionChip("Transfer Host") { onTransferHost(m) } }
                                }
                                item { SmallActionChip("Blacklist") { onBlacklist(m.userId, m.displayName) } }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallActionChip(text: String, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(50), color = VipGoldRoyal.copy(alpha = 0.25f), border = BorderStroke(1.dp, VipGoldDeep), modifier = Modifier.clickable(onClick = onClick)) {
        Text(text, fontSize = 10.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}

@Composable
fun RoomRankingsSheet(
    room: PartyRoom?,
    members: List<RoomMemberRecord>,
    onDismiss: () -> Unit,
) {
    var rType by remember { mutableStateOf(RoomRankingType.POPULARITY) }
    var period by remember { mutableStateOf(RankingPeriod.DAILY) }
    val ranked = remember(members, rType, period) {
        val factor = when (period) { RankingPeriod.DAILY -> 1L; RankingPeriod.WEEKLY -> 7L; RankingPeriod.MONTHLY -> 30L }
        members.sortedByDescending {
            when (rType) {
                RoomRankingType.CHARM -> it.charmLevel * 100L * factor
                RoomRankingType.WEALTH, RoomRankingType.SENDER -> it.wealthLevel * 120L * factor
                else -> (it.wealthLevel + it.charmLevel) * 100L * factor
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VipCardDarkElevated,
        title = { Text("🏆 ${room?.title.orEmpty()} Rankings", color = VipGoldHighlight, fontWeight = FontWeight.Black, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RankingPeriod.entries.forEach { p ->
                        val sel = period == p
                        Surface(shape = RoundedCornerShape(50), color = if (sel) VipGoldBright else Color(0xFF1D1408), modifier = Modifier.weight(1f).clickable { period = p }) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                                Text(p.label, fontSize = 11.sp, color = if (sel) Color(0xFF1F1200) else VipGoldHighlight, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RoomRankingType.entries) { t ->
                        val sel = rType == t
                        Surface(shape = RoundedCornerShape(50), color = if (sel) VipGoldRoyal.copy(alpha = 0.45f) else Color(0xFF1D1408), border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep), modifier = Modifier.clickable { rType = t }) {
                            Text(t.label, fontSize = 10.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.height(210.dp)) {
                    items(ranked.indices.toList()) { idx ->
                        val m = ranked[idx]
                        val medal = when (idx) { 0 -> "🥇"; 1 -> "🥈"; 2 -> "🥉"; else -> "#${idx + 1}" }
                        val factor = when (period) { RankingPeriod.DAILY -> 1L; RankingPeriod.WEEKLY -> 7L; RankingPeriod.MONTHLY -> 30L }
                        val score = when (rType) {
                            RoomRankingType.CHARM -> m.charmLevel * 100L * factor
                            RoomRankingType.WEALTH, RoomRankingType.SENDER -> m.wealthLevel * 120L * factor
                            else -> (m.wealthLevel + m.charmLevel) * 100L * factor
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF1B1308), border = BorderStroke(1.dp, VipGoldDeep)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                Text(medal, fontSize = 14.sp, color = VipGoldHighlight, fontWeight = FontWeight.Black, modifier = Modifier.width(34.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("ID: ${m.numericId} · VIP ${m.vipLevel}", color = VipTextMuted, fontSize = 10.sp)
                                }
                                Text("$score pts", color = VipGoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = VipGoldBright) } }
    )
}

@Composable
fun RoomGameCenterSheet(
    userCoins: Long,
    enabledGameNames: Set<String>,
    history: List<GameSessionRecord>,
    isBusy: Boolean,
    onPlay: (RoomGameType, Long, (GameSessionRecord) -> Unit) -> Unit,
    onDismiss: () -> Unit,
) {
    val available = remember(enabledGameNames) { RoomGameType.entries.filter { it.name in enabledGameNames }.ifEmpty { RoomGameType.entries } }
    var selectedGame by remember(available) { mutableStateOf(available.first()) }
    var bet by remember(selectedGame) { mutableLongStateOf(selectedGame.minBet) }
    var lastResult by remember { mutableStateOf<GameSessionRecord?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VipCardDarkElevated,
        title = { Text("🎮 Room Game Center (Coins: $userCoins)", color = VipGoldHighlight, fontWeight = FontWeight.Black, fontSize = 15.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(available) { g ->
                        val sel = selectedGame == g
                        Surface(shape = RoundedCornerShape(12.dp), color = if (sel) VipGoldBright else Color(0xFF1D1408), modifier = Modifier.clickable { selectedGame = g; bet = g.minBet; lastResult = null }.testTag("room_game_${g.name.lowercase()}")) {
                            Text("${g.emoji} ${g.title}", fontSize = 11.sp, color = if (sel) Color(0xFF1F1200) else VipGoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                        }
                    }
                }
                VipGoldCard(contentPadding = 10.dp) {
                    Text("${selectedGame.emoji} ${selectedGame.title} · ${selectedGame.multiplierText}", color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                    Text(selectedGame.rules, fontSize = 11.sp, color = Color.White)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(20L, 50L, 100L, 250L).filter { it >= selectedGame.minBet }.forEach { b ->
                        val sel = bet == b
                        Surface(shape = RoundedCornerShape(8.dp), color = if (sel) VipGoldBright else Color(0xFF1D1408), modifier = Modifier.weight(1f).clickable { bet = b }) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                                Text("$b", fontSize = 11.sp, color = if (sel) Color(0xFF1F1200) else Color.White, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                lastResult?.let { r ->
                    Surface(shape = RoundedCornerShape(12.dp), color = if (r.won) StarFireEmerald.copy(alpha = 0.22f) else StarFireCoral.copy(alpha = 0.22f)) {
                        Text(r.resultSummary + if (r.won) " (+${r.payoutCoins})" else "", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(8.dp))
                    }
                }
                VipGoldButton(if (isBusy) "Spinning…" else "Play ${selectedGame.title} ($bet Coins)", { onPlay(selectedGame, bet) { lastResult = it } }, Modifier.fillMaxWidth(), enabled = !isBusy && userCoins >= bet, testTag = "room_game_play_btn")
                if (history.isNotEmpty()) {
                    Text("Recent Room Results", fontSize = 10.sp, color = VipTextMuted, fontWeight = FontWeight.Bold)
                    history.take(3).forEach { h ->
                        Text("${h.userName}: ${h.gameType} ${if (h.won) "+${h.payoutCoins}" else "-${h.betCoins}"}", fontSize = 10.sp, color = if (h.won) StarFireEmerald else Color.LightGray)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = VipGoldBright) } }
    )
}

@Composable
fun RoomPlaylistDialog(
    playlist: List<MusicPlaylistItem>,
    onRequestTrack: (String) -> Unit,
    onRemoveTrack: (String) -> Unit,
    onOpenLocalAudio: () -> Unit,
    onDismiss: () -> Unit,
) {
    var trackInput by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VipCardDarkElevated,
        title = { Text("🎵 Playlist & Music Requests", color = VipGoldHighlight, fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VipGoldButton("Open Phone Audio Player (MP3/M4A)", { onDismiss(); onOpenLocalAudio() }, Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = trackInput, onValueChange = { trackInput = it }, label = { Text("Request song name") }, singleLine = true, modifier = Modifier.weight(1f))
                    VipGoldButton("Add", { if (trackInput.isNotBlank()) { onRequestTrack(trackInput); trackInput = "" } })
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.height(140.dp)) {
                    items(playlist, key = { it.id }) { item ->
                        Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF1D1408)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Req by ${item.requestedBy}", color = VipTextMuted, fontSize = 10.sp)
                                }
                                IconButton(onClick = { onRemoveTrack(item.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = StarFireCoral, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = VipGoldBright) } }
    )
}

@Composable
fun RoomEditSettingsDialog(
    room: PartyRoom,
    onSave: (String, String, String, ExtendedRoomPrivacy, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember { mutableStateOf(room.title) }
    var ann by remember { mutableStateOf(room.announcement) }
    var welcome by remember { mutableStateOf(room.welcomeMessage) }
    var privacy by remember { mutableStateOf(ExtendedRoomPrivacy.safeValueOf(room.privacy)) }
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VipCardDarkElevated,
        title = { Text("Edit Room Settings", color = VipGoldHighlight, fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it.take(60) }, label = { Text("Room Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ann, onValueChange = { ann = it.take(160) }, label = { Text("Announcement") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = welcome, onValueChange = { welcome = it.take(160) }, label = { Text("Welcome Message") }, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExtendedRoomPrivacy.entries) { p ->
                        val sel = privacy == p
                        Surface(shape = RoundedCornerShape(50), color = if (sel) VipGoldBright else Color(0xFF1D1408), modifier = Modifier.clickable { privacy = p }) {
                            Text(p.label, fontSize = 10.sp, color = if (sel) Color(0xFF1F1200) else VipGoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
                if (privacy == ExtendedRoomPrivacy.PASSWORD) {
                    OutlinedTextField(value = pin, onValueChange = { pin = it.take(16) }, label = { Text("New Room Password (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            VipGoldButton("Save", { onSave(title, ann, welcome, privacy, pin); onDismiss() }, enabled = title.trim().length >= 2)
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = VipTextMuted) } }
    )
}

@Composable
fun RoomLeaveConfirmDialog(
    isHost: Boolean,
    onLeave: () -> Unit,
    onCloseRoom: () -> Unit,
    onReport: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VipCardDarkElevated,
        title = { Text("Exit Audio Room?", color = VipGoldHighlight, fontWeight = FontWeight.Black) },
        text = { Text("Your mic seat session will be released safely so you can rejoin any room later.", color = Color.White, fontSize = 13.sp) },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isHost) {
                    OutlinedButton(onClick = onCloseRoom, border = BorderStroke(1.dp, StarFireCoral)) {
                        Text("Close Room", color = StarFireCoral, fontSize = 11.sp)
                    }
                }
                VipGoldButton("Leave", onLeave)
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onDismiss(); onReport() }) { Text("Report", color = StarFireCoral, fontSize = 11.sp) }
                TextButton(onClick = onDismiss) { Text("Stay", color = VipTextMuted) }
            }
        }
    )
}
