package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MeetingRoom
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
import com.example.data.DirectMessage
import com.example.data.FriendRequestRecord
import com.example.data.GiftTransaction
import com.example.data.NotificationItem
import com.example.data.UserProfile
import com.example.ui.components.AnimatedGoldFrameAvatar
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipEmptyStateCard
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldCard
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipGoldRoyal
import com.example.ui.components.VipLevelPill
import com.example.ui.components.VipObsidianBackdrop
import com.example.ui.components.VipTextMuted
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald

@Composable
fun RivaInboxScreen(
    profile: UserProfile?,
    leaderboardState: UiState<List<UserProfile>>,
    giftHistoryState: UiState<List<GiftTransaction>>,
    directMessages: List<DirectMessage>,
    friendRequests: List<FriendRequestRecord>,
    notifications: List<NotificationItem>,
    onSendFriendRequest: (UserProfile) -> Unit,
    onRespondFriendRequest: (FriendRequestRecord, Boolean) -> Unit,
    onSendMessage: (String, String, String, String) -> Unit,
    onReactMessage: (String, String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onReportMessage: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uid = profile?.userId.orEmpty()
    val tabs = listOf("Messages", "Friends", "Requests", "Notifications", "Official", "Interactions")
    var activeTab by remember { mutableStateOf(0) }
    var activeChatUser by remember { mutableStateOf<UserProfile?>(null) }

    val users = (leaderboardState as? UiState.Success)?.data.orEmpty().filter { it.userId != uid }
    val pendingReqs = friendRequests.filter { it.toUserId == uid && it.status == "PENDING" }
    val acceptedFriendIds = friendRequests.filter { it.status == "ACCEPTED" && (it.fromUserId == uid || it.toUserId == uid) }
        .map { if (it.fromUserId == uid) it.toUserId else it.fromUserId }.toSet()
    val officialNotifs = notifications.filter { it.type == "OFFICIAL" }
    val giftHistory = (giftHistoryState as? UiState.Success)?.data.orEmpty()

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Text(
                text = "Inbox",
                style = MaterialTheme.typography.headlineSmall,
                color = VipGoldHighlight,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )

            // 6 Top Tabs
            LazyRow(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs.indices.toList()) { idx ->
                    val sel = activeTab == idx
                    val label = if (idx == 2 && pendingReqs.isNotEmpty()) "${tabs[idx]} (${pendingReqs.size})" else tabs[idx]
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (sel) VipGoldRoyal.copy(alpha = 0.3f) else VipCardDarkElevated,
                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                        modifier = Modifier.height(38.dp).clickable { activeTab = idx }.testTag("inbox_tab_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(label, fontSize = 12.sp, color = if (sel) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                when (activeTab) {
                    0 -> {
                        if (users.isEmpty()) {
                            item { VipEmptyStateCard("💬", "No Chats Yet", "Tap any friend or star to start a real-time private chat.") }
                        } else {
                            items(users.take(20), key = { it.userId }) { peer ->
                                val lastMsg = directMessages.lastOrNull {
                                    (it.senderId == uid && it.receiverId == peer.userId) || (it.senderId == peer.userId && it.receiverId == uid)
                                }
                                VipGoldCard(contentPadding = 12.dp, onClick = { activeChatUser = peer }) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        AnimatedGoldFrameAvatar(peer.avatarUrl, peer.displayName, peer.safeFrame, 44.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(peer.displayName, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                            Text(lastMsg?.text ?: "Tap to start chatting…", fontSize = 11.sp, color = VipTextMuted, maxLines = 1)
                                        }
                                        VipLevelPill(if (peer.userId in acceptedFriendIds) "FRIEND" else "CHAT", if (peer.userId in acceptedFriendIds) StarFireEmerald else VipGoldBright)
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        if (users.isEmpty()) {
                            item { VipEmptyStateCard("👥", "No Friends Found", "Send friend requests to stars online!") }
                        } else {
                            items(users, key = { it.userId }) { u ->
                                val isFriend = u.userId in acceptedFriendIds
                                VipGoldCard(contentPadding = 12.dp) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        AnimatedGoldFrameAvatar(u.avatarUrl, u.displayName, u.safeFrame, 42.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(u.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                                            Text("ID: ${u.displayId} • ${if (isFriend) "Online Friend" else "Discover"}", fontSize = 10.sp, color = StarFireEmerald)
                                        }
                                        if (isFriend) {
                                            VipGoldButton("Message", { activeChatUser = u })
                                        } else {
                                            VipGoldButton("Add", { onSendFriendRequest(u) })
                                        }
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        if (pendingReqs.isEmpty()) {
                            item { VipEmptyStateCard("💌", "No Friend Requests", "Incoming requests appear here.") }
                        } else {
                            items(pendingReqs, key = { it.id }) { req ->
                                VipGoldCard(contentPadding = 12.dp) {
                                    Text("${req.fromUserName} sent you a friend request", color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        VipGoldButton("Accept", { onRespondFriendRequest(req, true) }, Modifier.weight(1f))
                                        OutlinedButton(onClick = { onRespondFriendRequest(req, false) }, border = BorderStroke(1.dp, StarFireCoral), modifier = Modifier.weight(1f).height(48.dp)) {
                                            Text("Reject", color = StarFireCoral)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        if (notifications.isEmpty()) {
                            item { VipEmptyStateCard("🔔", "All Caught Up", "Followers, gifts, CP & room invites show up here.") }
                        } else {
                            items(notifications, key = { it.id }) { n ->
                                VipGoldCard(contentPadding = 12.dp) {
                                    VipLevelPill(n.type, VipGoldBright)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(n.title, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                    Text(n.body, color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    4 -> {
                        if (officialNotifs.isEmpty()) {
                            item {
                                VipGoldCard {
                                    VipLevelPill("OFFICIAL", StarFireEmerald)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Welcome to RIVA LIVE • AS Star Fire!", color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                    Text("Explore VIP 1–10 rewards, host live audio rooms, and join daily Grand Events.", color = Color.White, fontSize = 12.sp)
                                }
                            }
                        } else {
                            items(officialNotifs, key = { it.id }) { n ->
                                VipGoldCard(contentPadding = 12.dp) {
                                    VipLevelPill("OFFICIAL", StarFireEmerald)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(n.title, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                    Text(n.body, color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    5 -> {
                        if (giftHistory.isEmpty()) {
                            item { VipEmptyStateCard("💝", "No Interactions Yet", "Likes, comments & gift interactions appear here.") }
                        } else {
                            items(giftHistory.take(15), key = { it.id }) { g ->
                                VipGoldCard(contentPadding = 12.dp) {
                                    Text("${g.giftName} • ${g.coinCost} coins", color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                    Text(g.counterpartyName.ifBlank { g.direction }, color = VipTextMuted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Real-Time 1:1 Private Chat Dialog
    activeChatUser?.let { peer ->
        val threadMsgs = directMessages.filter {
            (it.senderId == uid && it.receiverId == peer.userId) || (it.senderId == peer.userId && it.receiverId == uid)
        }
        var draft by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { activeChatUser = null },
            containerColor = VipCardDarkElevated,
            title = { Text("Chat with ${peer.displayName}", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (threadMsgs.isEmpty()) {
                        Text("Say hi to ${peer.displayName}!", color = VipTextMuted, fontSize = 12.sp)
                    } else {
                        threadMsgs.takeLast(6).forEach { m ->
                            val mine = m.senderId == uid
                            Surface(shape = RoundedCornerShape(10.dp), color = if (mine) VipGoldRoyal.copy(alpha = 0.25f) else Color(0xFF0E0B07)) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m.text, color = Color.White, fontSize = 12.sp)
                                        if (m.reaction.isNotBlank()) Text(m.reaction, fontSize = 12.sp)
                                    }
                                    if (!mine) {
                                        TextButton(onClick = { onReactMessage(m.id, "❤️") }) { Text("❤️", fontSize = 12.sp) }
                                    } else {
                                        IconButton(onClick = { onDeleteMessage(m.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = StarFireCoral, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // Quick rich-message chips (Gift / Voice / Room Invite)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(onClick = { onSendMessage(profile?.displayName ?: "Star", peer.userId, "🎁 Sent you a Royal Rose Gift!", "GIFT") }) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = "Send Gift", tint = VipGoldBright, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onSendMessage(profile?.displayName ?: "Star", peer.userId, "🎤 Voice Note (0:05)", "VOICE") }) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Voice", tint = VipGoldBright, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onSendMessage(profile?.displayName ?: "Star", peer.userId, "🏠 Join my Live Voice Room!", "ROOM_INVITE") }) {
                            Icon(Icons.Rounded.MeetingRoom, contentDescription = "Room Invite", tint = VipGoldBright, modifier = Modifier.size(18.dp))
                        }
                        TextButton(onClick = { onReportMessage(peer.userId, "Reported from private chat") }) {
                            Text("Report", color = StarFireCoral, fontSize = 10.sp)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = draft, onValueChange = { draft = it.take(300) }, placeholder = { Text("Message…") }, singleLine = true, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            if (draft.isNotBlank()) {
                                onSendMessage(profile?.displayName ?: "Star", peer.userId, draft, "TEXT")
                                draft = ""
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = VipGoldBright)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { activeChatUser = null }) { Text("Close", color = VipGoldBright) } }
        )
    }
}
