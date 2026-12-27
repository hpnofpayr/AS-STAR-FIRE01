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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BannerCategory
import com.example.data.ContentReport
import com.example.data.DynamicEventRecord
import com.example.data.PromoBanner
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
fun AdminContentStudioScreen(
    banners: List<PromoBanner>,
    events: List<DynamicEventRecord>,
    reports: List<ContentReport>,
    isBusy: Boolean,
    onSaveBanner: (PromoBanner, () -> Unit) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onCreateEvent: (String, String, String, String, () -> Unit) -> Unit,
    onSendOfficialNotice: (String, String, () -> Unit) -> Unit,
    onResolveReport: (String) -> Unit,
    roomSettings: com.example.data.RoomSettingsConfig = com.example.data.RoomSettingsConfig(),
    onSaveRoomSettings: (com.example.data.RoomSettingsConfig) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by remember { mutableStateOf(0) } // 0=Banners, 1=Events, 2=Broadcast, 3=Reports, 4=Room Sys
    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop()

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            VipGoldTopBar("Admin Content Studio", "Banners · Events · Broadcasts · Moderation", onBack)

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
                listOf(0 to "Banners", 1 to "Events", 2 to "Official", 3 to "Reports", 4 to "Room Sys").forEach { (idx, lbl) ->
                    val sel = tab == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) VipGoldRoyal.copy(alpha = 0.3f) else VipCardDarkElevated,
                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                        modifier = Modifier.weight(1f).height(38.dp).clickable { tab = idx }
                    ) { Box(contentAlignment = Alignment.Center) { Text(lbl, fontSize = 10.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold) } }
                }
            }

            when (tab) {
                0 -> {
                    var title by remember { mutableStateOf("") }
                    var sub by remember { mutableStateOf("") }
                    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            VipGoldCard {
                                Text("Add Promotional Banner", color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Banner Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = sub, onValueChange = { sub = it }, label = { Text("Subtitle") }, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(8.dp))
                                VipGoldButton("Publish Banner", {
                                    onSaveBanner(PromoBanner(title = title, subtitle = sub, category = BannerCategory.OFFICIAL.name)) {
                                        title = ""; sub = ""
                                    }
                                }, Modifier.fillMaxWidth(), enabled = !isBusy && title.isNotBlank())
                            }
                        }
                        items(banners, key = { it.id }) { b ->
                            VipGoldCard(contentPadding = 12.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.title, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                        Text(b.subtitle, fontSize = 11.sp, color = VipTextMuted)
                                    }
                                    IconButton(onClick = { onDeleteBanner(b.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = StarFireCoral)
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    var eTitle by remember { mutableStateOf("") }
                    var eDesc by remember { mutableStateOf("") }
                    var eReward by remember { mutableStateOf("") }
                    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            VipGoldCard {
                                Text("Create Dynamic Event", color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                OutlinedTextField(value = eTitle, onValueChange = { eTitle = it }, label = { Text("Event Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = eDesc, onValueChange = { eDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = eReward, onValueChange = { eReward = it }, label = { Text("Reward Summary") }, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(8.dp))
                                VipGoldButton("Launch Event", {
                                    onCreateEvent(eTitle, "SPECIAL", eDesc, eReward) { eTitle = ""; eDesc = ""; eReward = "" }
                                }, Modifier.fillMaxWidth(), enabled = !isBusy && eTitle.isNotBlank())
                            }
                        }
                        items(events, key = { it.id }) { ev ->
                            VipGoldCard(contentPadding = 12.dp) {
                                Text(ev.title, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                Text(ev.description, fontSize = 11.sp, color = Color.White)
                                Text("Reward: ${ev.rewardSummary}", fontSize = 10.sp, color = StarFireEmerald)
                            }
                        }
                    }
                }
                2 -> {
                    var nTitle by remember { mutableStateOf("") }
                    var nBody by remember { mutableStateOf("") }
                    LazyColumn(contentPadding = PaddingValues(14.dp)) {
                        item {
                            VipGoldCard {
                                Text("Send Official Broadcast", color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                OutlinedTextField(value = nTitle, onValueChange = { nTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = nBody, onValueChange = { nBody = it }, label = { Text("Message Body") }, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(8.dp))
                                VipGoldButton("Send to All Users", {
                                    onSendOfficialNotice(nTitle, nBody) { nTitle = ""; nBody = "" }
                                }, Modifier.fillMaxWidth(), enabled = !isBusy && nTitle.isNotBlank())
                            }
                        }
                    }
                }
                3 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (reports.isEmpty()) {
                        item { VipEmptyStateCard("🛡️", "Zero Open Reports", "All clear!") }
                    } else {
                        items(reports, key = { it.id }) { r ->
                            VipGoldCard(contentPadding = 12.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        VipLevelPill("${r.targetType} • ${r.status}", if (r.status == "OPEN") StarFireCoral else StarFireEmerald)
                                        Text(r.reason, color = Color.White, fontSize = 12.sp)
                                    }
                                    if (r.status == "OPEN") {
                                        VipGoldButton("Resolve", { onResolveReport(r.id) })
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    var layouts by remember(roomSettings) { mutableStateOf(roomSettings.approvedSeatLayouts.toSet()) }
                    var games by remember(roomSettings) { mutableStateOf(roomSettings.enabledGames.toSet()) }
                    var allowInvite by remember(roomSettings) { mutableStateOf(roomSettings.allowInviteOnlyRooms) }
                    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            VipGoldCard {
                                Text("Approved Seat Layouts", color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf(4L, 6L, 8L, 9L, 12L).forEach { cnt ->
                                        val on = cnt in layouts
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (on) VipGoldBright else VipCardDarkElevated,
                                            modifier = Modifier.weight(1f).height(40.dp).clickable {
                                                layouts = if (on && layouts.size > 1) layouts - cnt else layouts + cnt
                                            }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("$cnt", color = if (on) Color(0xFF1F1200) else VipGoldHighlight, fontWeight = FontWeight.Black)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            VipGoldCard {
                                Text("Enabled Room Games", color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                com.example.data.RoomGameType.entries.forEach { g ->
                                    val on = g.name in games
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                        Text("${g.emoji} ${g.title}", color = Color.White, fontSize = 13.sp)
                                        androidx.compose.material3.Switch(checked = on, onCheckedChange = { chk ->
                                            games = if (chk) games + g.name else games - g.name
                                        })
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                                    Text("Allow Invite-Only Rooms", color = VipGoldHighlight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    androidx.compose.material3.Switch(checked = allowInvite, onCheckedChange = { allowInvite = it })
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                VipGoldButton("Save Room System Config", {
                                    onSaveRoomSettings(
                                        roomSettings.copy(
                                            approvedSeatLayouts = layouts.sorted(),
                                            enabledGames = games.toList(),
                                            allowInviteOnlyRooms = allowInvite
                                        )
                                    )
                                }, Modifier.fillMaxWidth(), enabled = !isBusy)
                            }
                        }
                    }
                }
            }
        }
    }
}
