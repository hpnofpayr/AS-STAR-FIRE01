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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.DefaultFamilyTasks
import com.example.data.FamilyMemberRecord
import com.example.data.FamilyMessage
import com.example.data.FamilyRecord
import com.example.data.FamilyRole
import com.example.data.FamilyTaskItem
import com.example.data.UserProfile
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

@Composable
fun FamilyModuleScreen(
    profile: UserProfile?,
    families: List<FamilyRecord>,
    members: List<FamilyMemberRecord>,
    messages: List<FamilyMessage>,
    isBusy: Boolean,
    onCreateFamily: (String, String, String, () -> Unit) -> Unit,
    onJoinFamily: (FamilyRecord) -> Unit,
    onLeaveFamily: () -> Unit,
    onUpdateNotice: (String, String) -> Unit,
    onPromoteMember: (String, FamilyRole) -> Unit,
    onSendChat: (String, String, FamilyRole, String) -> Unit,
    onContribute: (FamilyRecord, Long) -> Unit,
    onClaimTask: (FamilyRecord, FamilyTaskItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val myFamily = remember(profile?.familyId, families) {
        families.firstOrNull { it.id == profile?.familyId }
    }
    val myMember = remember(profile?.userId, members) {
        members.firstOrNull { it.userId == profile?.userId }
    }
    val myRole = myMember?.safeRole ?: FamilyRole.MEMBER
    val canManage = myRole == FamilyRole.LEADER || myRole == FamilyRole.VICE_LEADER || myRole == FamilyRole.ADMIN

    var activeTab by remember { mutableStateOf(0) } // 0=Overview, 1=Members, 2=Chat, 3=Tasks
    var showCreateDialog by remember { mutableStateOf(false) }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            VipGoldTopBar(
                title = myFamily?.name ?: "Royal Families",
                subtitle = if (myFamily != null) "${myFamily.familyCode} · Level ${myFamily.level}" else "Create or Join a Clan",
                onBack = onBack,
                backTestTag = "family_back_button",
                trailing = {
                    if (myFamily == null) {
                        IconButton(onClick = { showCreateDialog = true }, modifier = Modifier.testTag("family_create_icon")) {
                            Icon(Icons.Rounded.Add, contentDescription = "Create Family", tint = VipGoldBright)
                        }
                    } else {
                        IconButton(onClick = onLeaveFamily, modifier = Modifier.testTag("family_leave_icon")) {
                            Icon(Icons.Rounded.Logout, contentDescription = "Leave Family", tint = StarFireCoral)
                        }
                    }
                }
            )

            if (myFamily == null) {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        VipGoldCard {
                            Text("Start Your Dynasty", style = MaterialTheme.typography.titleMedium, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Create a Family to lead members, unlock ranking rewards, chat privately, and complete daily tasks.", style = MaterialTheme.typography.bodySmall, color = VipTextMuted)
                            Spacer(modifier = Modifier.height(10.dp))
                            VipGoldButton("Create New Family", { showCreateDialog = true }, Modifier.fillMaxWidth(), testTag = "family_create_button")
                        }
                    }
                    item {
                        Text("Family Rankings (${families.size})", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                    }
                    if (families.isEmpty()) {
                        item { VipEmptyStateCard("🐉", "No Families Yet", "Be the very first Leader to found a Royal Family!") }
                    } else {
                        itemsIndexed(families, key = { _, f -> f.id }) { idx, fam ->
                            VipGoldCard(contentPadding = 12.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("#${idx + 1}", color = VipGoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    Text(fam.logoEmoji, fontSize = 28.sp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fam.name, style = MaterialTheme.typography.titleSmall, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                        Text("${fam.familyCode} • Lv.${fam.level} • ${fam.memberCount} Members", fontSize = 10.sp, color = VipTextMuted)
                                        Text("Pts: ${fam.contributionTotal}", fontSize = 10.sp, color = StarFireEmerald, fontWeight = FontWeight.Bold)
                                    }
                                    VipGoldButton("Join", { onJoinFamily(fam) }, enabled = !isBusy)
                                }
                            }
                        }
                    }
                }
            } else {
                // In-Family Tabs
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)) {
                    listOf(0 to "Hall", 1 to "Members", 2 to "Chat", 3 to "Tasks").forEach { (idx, lbl) ->
                        val sel = activeTab == idx
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (sel) VipGoldRoyal.copy(alpha = 0.28f) else VipCardDarkElevated,
                            border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                            modifier = Modifier.weight(1f).height(40.dp).clickable { activeTab = idx }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(lbl, fontSize = 12.sp, color = if (sel) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                when (activeTab) {
                    0 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            val rank = families.indexOfFirst { it.id == myFamily.id }.let { if (it >= 0) it + 1 else 1 }
                            VipGoldCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(myFamily.logoEmoji, fontSize = 42.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(myFamily.name, style = MaterialTheme.typography.titleLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                        Text("ID: ${myFamily.familyCode} • Rank #$rank • Lv.${myFamily.level}", fontSize = 11.sp, color = VipTextMuted)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            VipLevelPill("${myFamily.memberCount} Members", VipGoldBright)
                                            VipLevelPill("Your Role: ${myRole.label}", StarFireEmerald)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Family Notice: ${myFamily.notice}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                if (canManage) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(onClick = { showNoticeDialog = true }, border = BorderStroke(1.dp, VipGoldRoyal)) {
                                        Text("Edit Notice", color = VipGoldBright, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        item {
                            VipGoldCard {
                                Text("Contribute to Family Level", style = MaterialTheme.typography.titleSmall, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                Text("Total Contribution: ${myFamily.contributionTotal} Pts", fontSize = 11.sp, color = VipTextMuted)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf(50L, 200L, 500L).forEach { amt ->
                                        VipGoldButton("+$amt c", { onContribute(myFamily, amt) }, Modifier.weight(1f), enabled = !isBusy)
                                    }
                                }
                            }
                        }
                    }

                    1 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(members, key = { it.id.ifBlank { it.userId } }) { mem ->
                            VipGoldCard(contentPadding = 12.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = VipGoldBright)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mem.displayName, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("Contribution: ${mem.contribution} Pts", fontSize = 10.sp, color = VipTextMuted)
                                    }
                                    VipLevelPill(mem.safeRole.label, if (mem.safeRole == FamilyRole.LEADER) VipGoldBright else StarFireEmerald)
                                    if (myRole == FamilyRole.LEADER && mem.userId != profile?.userId) {
                                        val nextRole = when (mem.safeRole) {
                                            FamilyRole.MEMBER -> FamilyRole.ADMIN
                                            FamilyRole.ADMIN -> FamilyRole.VICE_LEADER
                                            else -> FamilyRole.MEMBER
                                        }
                                        TextButton(onClick = { onPromoteMember(mem.id, nextRole) }) {
                                            Text("Set ${nextRole.label.take(5)}", fontSize = 10.sp, color = VipGoldBright)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (messages.isEmpty()) {
                                item { VipEmptyStateCard("💬", "Quiet Hall", "Say hello to your Family members!") }
                            } else {
                                items(messages, key = { it.id }) { m ->
                                    VipGoldCard(contentPadding = 10.dp) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(m.senderName, color = VipGoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            VipLevelPill(FamilyRole.safeValueOf(m.senderRole).label, VipGoldRoyal)
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(m.text, color = Color.White, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = chatDraft,
                                onValueChange = { chatDraft = it.take(200) },
                                placeholder = { Text("Message family…", color = VipTextMuted) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VipGoldBright, unfocusedBorderColor = VipGoldDeep, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    if (chatDraft.isNotBlank()) {
                                        onSendChat(myFamily.id, profile?.displayName ?: "Member", myRole, chatDraft)
                                        chatDraft = ""
                                    }
                                },
                                modifier = Modifier.testTag("family_chat_send")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = VipGoldBright)
                            }
                        }
                    }

                    3 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(DefaultFamilyTasks, key = { it.id }) { task ->
                            VipGoldCard(contentPadding = 12.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(task.title, style = MaterialTheme.typography.titleSmall, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                        Text(task.description, fontSize = 11.sp, color = VipTextMuted)
                                        Text("+${task.rewardContribution} Pts • +${task.coinReward} Coins", fontSize = 11.sp, color = StarFireEmerald, fontWeight = FontWeight.Bold)
                                    }
                                    VipGoldButton("Claim", { onClaimTask(myFamily, task) }, enabled = !isBusy)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var famName by remember { mutableStateOf("") }
        var famNotice by remember { mutableStateOf("") }
        var emoji by remember { mutableStateOf("🐉") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = VipCardDarkElevated,
            title = { Text("Create Royal Family", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("🐉", "👑", "🔥", "🦅", "💎").forEach { e ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (emoji == e) VipGoldRoyal.copy(alpha = 0.35f) else Color(0xFF0E0B07),
                                modifier = Modifier.size(40.dp).clickable { emoji = e }
                            ) { Box(contentAlignment = Alignment.Center) { Text(e, fontSize = 20.sp) } }
                        }
                    }
                    OutlinedTextField(value = famName, onValueChange = { famName = it.take(40) }, label = { Text("Family Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = famNotice, onValueChange = { famNotice = it.take(160) }, label = { Text("Notice / Motto") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = { onCreateFamily(famName, famNotice, emoji) { showCreateDialog = false } }) {
                    Text("Create", color = VipGoldBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel", color = VipTextMuted) } }
        )
    }

    if (showNoticeDialog && myFamily != null) {
        var newNotice by remember { mutableStateOf(myFamily.notice) }
        AlertDialog(
            onDismissRequest = { showNoticeDialog = false },
            containerColor = VipCardDarkElevated,
            title = { Text("Update Family Notice", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(value = newNotice, onValueChange = { newNotice = it.take(160) }, label = { Text("Announcement") }, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = { onUpdateNotice(myFamily.id, newNotice); showNoticeDialog = false }) {
                    Text("Save", color = VipGoldBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showNoticeDialog = false }) { Text("Cancel", color = VipTextMuted) } }
        )
    }
}
