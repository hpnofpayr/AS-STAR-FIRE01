package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.data.AvatarFrame
import com.example.data.CpRelationshipRecord
import com.example.data.CpRequestRecord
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
import com.example.ui.components.VipGoldTopBar
import com.example.ui.components.VipLevelPill
import com.example.ui.components.VipObsidianBackdrop
import com.example.ui.components.VipTextMuted
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald

@Composable
fun CpRelationshipScreen(
    profile: UserProfile?,
    leaderboardState: UiState<List<UserProfile>>,
    cpRequests: List<CpRequestRecord>,
    cpRelationships: List<CpRelationshipRecord>,
    isBusy: Boolean,
    onSendCpRequest: (UserProfile, String, () -> Unit) -> Unit,
    onRespondRequest: (CpRequestRecord, Boolean) -> Unit,
    onUnbindCp: (CpRelationshipRecord) -> Unit,
    onSendCpGift: (CpRelationshipRecord, Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uid = profile?.userId.orEmpty()
    val activeCp = remember(cpRelationships, uid) {
        cpRelationships.firstOrNull { it.status == "ACTIVE" && (it.userAId == uid || it.userBId == uid) }
    }
    val history = remember(cpRelationships, uid) {
        cpRelationships.filter { it.status == "UNBOUND" && (it.userAId == uid || it.userBId == uid) }
    }
    val incoming = remember(cpRequests, uid) {
        cpRequests.filter { it.toUserId == uid && it.status == "PENDING" }
    }
    val ranking = remember(cpRelationships) { cpRelationships.filter { it.status == "ACTIVE" } }
    val candidates = (leaderboardState as? UiState.Success)?.data.orEmpty().filter { it.userId != uid }

    var activeTab by remember { mutableStateOf(0) } // 0=Couple, 1=Requests, 2=Rank & Find, 3=History
    var showUnbindDialog by remember { mutableStateOf(false) }
    var targetUser by remember { mutableStateOf<UserProfile?>(null) }

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            VipGoldTopBar(
                title = "CP Relationship",
                subtitle = "Couple Profile · Badge · Level · Ranking",
                onBack = onBack,
                backTestTag = "cp_back_button"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)) {
                listOf(0 to "Couple", 1 to "Req (${incoming.size})", 2 to "Find", 3 to "History").forEach { (idx, lbl) ->
                    val sel = activeTab == idx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) VipGoldRoyal.copy(alpha = 0.28f) else VipCardDarkElevated,
                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                        modifier = Modifier.weight(1f).height(40.dp).clickable { activeTab = idx }
                    ) { Box(contentAlignment = Alignment.Center) { Text(lbl, fontSize = 11.sp, color = if (sel) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.Bold) } }
                }
            }

            when (activeTab) {
                0 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (activeCp == null) {
                        item {
                            VipEmptyStateCard("💞", "Single Royal Star", "Send a CP request to unlock Couple Frame, Couple Badge & Couple Level!")
                            Spacer(modifier = Modifier.height(10.dp))
                            VipGoldButton("Find a CP Partner", { activeTab = 2 }, Modifier.fillMaxWidth())
                        }
                    } else {
                        item {
                            VipGoldCard(borderWidth = 1.6.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        AnimatedGoldFrameAvatar(profile?.avatarUrl.orEmpty(), profile?.displayName ?: "You", AvatarFrame.PHOENIX, 64.dp)
                                        Text(profile?.displayName ?: "You", color = VipGoldHighlight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFFF4081), modifier = Modifier.size(32.dp))
                                        Text("${activeCp.daysTogether()} Days", color = VipGoldBright, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                        VipLevelPill("CP Lv.${activeCp.coupleLevel}", Color(0xFFFF80AB))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        AnimatedGoldFrameAvatar(activeCp.partnerAvatarFor(uid), activeCp.partnerNameFor(uid), AvatarFrame.DIAMOND_WINGS, 64.dp)
                                        Text(activeCp.partnerNameFor(uid), color = VipGoldHighlight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Couple Score: ${activeCp.coupleScore} Pts • Badge: Eternal Crown 💍", color = VipTextMuted, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    VipGoldButton("Send Ring (100 c)", { onSendCpGift(activeCp, 100L) }, Modifier.weight(1f), enabled = !isBusy)
                                    OutlinedButton(
                                        onClick = { showUnbindDialog = true },
                                        border = BorderStroke(1.dp, StarFireCoral),
                                        modifier = Modifier.height(48.dp).testTag("cp_unbind_button")
                                    ) {
                                        Icon(Icons.Rounded.HeartBroken, contentDescription = "Unbind", tint = StarFireCoral, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Unbind", color = StarFireCoral, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (incoming.isEmpty()) {
                        item { VipEmptyStateCard("💌", "No Pending Requests", "Incoming CP requests will appear here.") }
                    } else {
                        items(incoming, key = { it.id }) { req ->
                            VipGoldCard(contentPadding = 12.dp) {
                                Text("${req.fromUserName} wants to be your CP!", color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                Text(req.message, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    VipGoldButton("Accept", { onRespondRequest(req, true) }, Modifier.weight(1f), enabled = !isBusy && activeCp == null)
                                    OutlinedButton(onClick = { onRespondRequest(req, false) }, border = BorderStroke(1.dp, StarFireCoral), modifier = Modifier.weight(1f).height(48.dp)) {
                                        Text("Reject", color = StarFireCoral, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { Text("Send CP Request", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold) }
                    if (candidates.isEmpty()) {
                        item { VipEmptyStateCard("✨", "No Other Users Yet", "Invite friends to join AS Star Fire!") }
                    } else {
                        items(candidates.take(20), key = { it.userId }) { u ->
                            VipGoldCard(contentPadding = 12.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AnimatedGoldFrameAvatar(u.avatarUrl, u.displayName, u.safeFrame, 42.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("ID: ${u.displayId} • ${if (u.cpPartnerId.isBlank()) "Single" else "Taken"}", fontSize = 10.sp, color = VipTextMuted)
                                    }
                                    VipGoldButton(
                                        text = "Request",
                                        enabled = !isBusy && activeCp == null && u.cpPartnerId.isBlank(),
                                        onClick = { targetUser = u }
                                    )
                                }
                            }
                        }
                    }
                    if (ranking.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Couple Rankings", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                        }
                        itemsIndexed(ranking.take(10), key = { _, r -> r.id }) { idx, r ->
                            VipGoldCard(contentPadding = 10.dp) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("#${idx + 1}  ${r.userAName} ♥ ${r.userBName}", color = VipGoldHighlight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("Lv.${r.coupleLevel} • ${r.coupleScore} pts", color = StarFireEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                3 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (history.isEmpty()) {
                        item { VipEmptyStateCard("📜", "No Relationship History", "Past CP bonds will be archived here.") }
                    } else {
                        items(history, key = { it.id }) { h ->
                            VipGoldCard(contentPadding = 12.dp) {
                                Text("${h.userAName} ♥ ${h.userBName}", color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                Text("Ended • ${h.daysTogether()} days • Score: ${h.coupleScore}", fontSize = 11.sp, color = VipTextMuted)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUnbindDialog && activeCp != null) {
        AlertDialog(
            onDismissRequest = { showUnbindDialog = false },
            containerColor = VipCardDarkElevated,
            title = { Text("Unbind CP Relationship?", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to unbind from ${activeCp.partnerNameFor(uid)}? Your record will be moved to History.", color = Color.White) },
            confirmButton = {
                Button(
                    onClick = { onUnbindCp(activeCp); showUnbindDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = StarFireCoral)
                ) { Text("Unbind", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showUnbindDialog = false }) { Text("Cancel", color = VipTextMuted) } }
        )
    }

    targetUser?.let { target ->
        var msg by remember { mutableStateOf("Will you be my Royal CP partner? 💍") }
        AlertDialog(
            onDismissRequest = { targetUser = null },
            containerColor = VipCardDarkElevated,
            title = { Text("Send CP Request to ${target.displayName}", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(value = msg, onValueChange = { msg = it.take(140) }, label = { Text("Love Note") }, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = {
                    onSendCpRequest(target, msg) { targetUser = null }
                }) { Text("Send", color = VipGoldBright, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { targetUser = null }) { Text("Cancel", color = VipTextMuted) } }
        )
    }
}
