package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.CountryOption
import com.example.data.DefaultDemoBanners
import com.example.data.FollowerEdge
import com.example.data.LocalizedLabels
import com.example.data.PartyRoom
import com.example.data.PromoBanner
import com.example.data.SupportedCountries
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
import com.example.ui.components.roomCardGradient
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireEmerald
import kotlinx.coroutines.delay

@Composable
fun RivaHomeScreen(
    profile: UserProfile?,
    labels: LocalizedLabels,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    roomsState: UiState<List<PartyRoom>>,
    leaderboardState: UiState<List<UserProfile>>,
    banners: List<PromoBanner>,
    following: List<FollowerEdge>,
    unreadInboxCount: Int,
    onOpenRoom: (String) -> Unit,
    onOpenEvents: () -> Unit,
    onOpenRankings: () -> Unit,
    onOpenCpHub: () -> Unit,
    onOpenInbox: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenCreateRoom: () -> Unit,
    onRefresh: () -> Unit,
    isAdmin: Boolean = false,
    onOpenAdminPanel: () -> Unit = {},
    onOpenMusicLibrary: () -> Unit = {},
    verifyRoomPassword: (String, String) -> Boolean = { _, _ -> true },
    modifier: Modifier = Modifier,
) {
    var searchText by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf<CountryOption?>(null) } // null = All
    var showCountryDialog by remember { mutableStateOf(false) }
    var previewRoom by remember { mutableStateOf<PartyRoom?>(null) }
    var activeTab by remember { mutableStateOf(1) } // 0=Country, 1=Popular, 2=Hot, 3=Mine, 4=Following

    val allRooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val onlineUsers = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val followedIds = remember(following) { following.map { it.targetHostId }.toSet() }
    val activeBanners = remember(banners) {
        val live = banners.filter { it.active }
        live.ifEmpty { DefaultDemoBanners }
    }
    val pagerState = rememberPagerState(pageCount = { activeBanners.size })

    LaunchedEffect(activeBanners.size) {
        if (activeBanners.size > 1) {
            while (true) {
                delay(6000L)
                if (!pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage((pagerState.currentPage + 1) % activeBanners.size)
                }
            }
        }
    }

    val filteredRooms = remember(allRooms, activeTab, selectedCountry, searchText, followedIds, profile?.userId) {
        val q = searchText.trim().lowercase()
        allRooms.filter { r ->
            val matchQuery = q.isEmpty() ||
                r.title.lowercase().contains(q) ||
                r.hostName.lowercase().contains(q) ||
                r.id.lowercase().contains(q) ||
                r.roomCode.lowercase().contains(q)
            val matchTab = when (activeTab) {
                0 -> selectedCountry == null || r.country.equals(selectedCountry?.name, ignoreCase = true)
                3 -> r.hostId == profile?.userId
                4 -> followedIds.contains(r.hostId)
                else -> true
            }
            matchQuery && matchTab
        }.let { list ->
            when (activeTab) {
                1 -> list.sortedByDescending { it.totalGiftValue + it.activeCount * 10L }
                2 -> list.sortedByDescending { it.activeCount }
                else -> list
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().statusBarsPadding()
        ) {
            // 1. Top Header: Logo | Country | EN/HI | Online | Refresh | Notifications
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text("RIVA LIVE", style = MaterialTheme.typography.titleLarge, color = VipGoldHighlight, fontWeight = FontWeight.Black)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(StarFireEmerald))
                            Text("${maxOf(onlineUsers.size, allRooms.sumOf { it.activeCount.toInt() }, 1)} Online", fontSize = 10.sp, color = VipTextMuted, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VipCardDarkElevated,
                            border = BorderStroke(1.dp, VipGoldDeep),
                            modifier = Modifier.clickable { showCountryDialog = true }.testTag("home_country_picker")
                        ) {
                            Text(selectedCountry?.flag ?: "🌍", fontSize = 14.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VipCardDarkElevated,
                            border = BorderStroke(1.dp, VipGoldRoyal),
                            modifier = Modifier.clickable(onClick = onToggleLanguage).testTag("home_lang_toggle")
                        ) {
                            Text(language.label, fontSize = 10.sp, color = VipGoldBright, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
                        }
                        if (isAdmin) {
                            IconButton(onClick = onOpenAdminPanel, modifier = Modifier.testTag("home_admin_button")) {
                                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Admin Panel", tint = VipGoldHighlight, modifier = Modifier.size(22.dp))
                            }
                        }
                        IconButton(onClick = onOpenMusicLibrary, modifier = Modifier.testTag("home_music_button")) {
                            Icon(Icons.Rounded.LibraryMusic, contentDescription = "Music Library", tint = VipGoldBright, modifier = Modifier.size(21.dp))
                        }
                        IconButton(onClick = onRefresh, modifier = Modifier.testTag("home_refresh_button")) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = VipGoldBright, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onOpenInbox, modifier = Modifier.testTag("home_notif_button")) {
                            Box {
                                Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = VipGoldBright, modifier = Modifier.size(22.dp))
                                if (unreadInboxCount > 0) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFF3868)).align(Alignment.TopEnd))
                                }
                            }
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VipGoldBright) },
                    placeholder = { Text(labels.searchRooms, color = VipTextMuted, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VipGoldBright,
                        unfocusedBorderColor = VipGoldDeep,
                        focusedContainerColor = VipCardDarkElevated,
                        unfocusedContainerColor = VipCardDarkElevated,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("home_search_input")
                )
            }

            // 2. Dynamic Banner Carousel (Admin Controlled)
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                        val b = activeBanners[page]
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.5.dp, VipGoldBright.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Brush.horizontalGradient(listOf(Color(b.startHex), Color(b.endHex))))
                                .clickable { onOpenEvents() }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                if (b.imageUrl.isNotBlank()) {
                                    AsyncImage(model = b.imageUrl, contentDescription = b.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                }
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxSize().padding(16.dp)
                                ) {
                                    VipLevelPill(b.safeCategory.label, VipGoldBright)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(b.title, style = MaterialTheme.typography.titleMedium, color = VipGoldHighlight, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(b.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(activeBanners.size) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(width = if (pagerState.currentPage == idx) 18.dp else 6.dp, height = 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (pagerState.currentPage == idx) VipGoldBright else VipGoldDeep)
                            )
                        }
                    }
                }
            }

            // 3. Three Quick Access Icons (Event Center | Ranking Center | Relationship Center) + Games
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeQuickTile("🏆", labels.events, onOpenEvents, Modifier.weight(1f), "quick_events")
                    HomeQuickTile("👑", labels.ranking, onOpenRankings, Modifier.weight(1f), "quick_ranking")
                    HomeQuickTile("💞", labels.relationship, onOpenCpHub, Modifier.weight(1f), "quick_cp")
                    HomeQuickTile("🎮", "Games", onOpenGames, Modifier.weight(1f), "quick_games")
                }
            }

            // 4. Five Room Category Tabs (Country | Popular | Hot | Mine | Following)
            item {
                val tabs = listOf(labels.tabCountry, labels.tabPopular, labels.tabHot, labels.tabMine, labels.tabFollowing)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs.indices.toList()) { idx ->
                        val sel = activeTab == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (sel) VipGoldRoyal.copy(alpha = 0.3f) else VipCardDarkElevated,
                            border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                            modifier = Modifier.height(38.dp).clickable { activeTab = idx }.testTag("home_tab_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(tabs[idx], fontSize = 12.sp, color = if (sel) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 5. Online Friends / Trending Hosts Horizontal Strip
            if (onlineUsers.isNotEmpty()) {
                item {
                    Column {
                        Text("${labels.friendsOnline} & ${labels.trendingHosts}", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(onlineUsers.take(10), key = { it.userId }) { u ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(64.dp)) {
                                    AnimatedGoldFrameAvatar(u.avatarUrl, u.displayName, u.safeFrame, 46.dp)
                                    Text(u.displayName, fontSize = 10.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            // 6. Live Rooms List
            item {
                Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(labels.recommended, style = MaterialTheme.typography.titleMedium, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                    Text("${filteredRooms.size} LIVE", fontSize = 11.sp, color = StarFireEmerald, fontWeight = FontWeight.Bold)
                }
            }

            if (filteredRooms.isEmpty()) {
                item {
                    VipEmptyStateCard("🎙️", "No Matching Rooms", "Tap the Gold + button below to create your own VIP live room!")
                    Spacer(modifier = Modifier.height(8.dp))
                    VipGoldButton("Create Room Now", onOpenCreateRoom, Modifier.fillMaxWidth())
                }
            } else {
                items(filteredRooms, key = { it.id }) { room ->
                    RivaRoomCard(room = room, joinLabel = labels.joinRoom, onJoin = { previewRoom = room })
                }
            }
        }
    }

    if (showCountryDialog) {
        AlertDialog(
            onDismissRequest = { showCountryDialog = false },
            containerColor = VipCardDarkElevated,
            title = { Text("Select Country", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { selectedCountry = null; showCountryDialog = false }) {
                        Text("🌍 All Countries", color = VipGoldBright, fontWeight = FontWeight.Bold)
                    }
                    SupportedCountries.take(6).forEach { c ->
                        TextButton(onClick = { selectedCountry = c; activeTab = 0; showCountryDialog = false }) {
                            Text("${c.flag} ${c.name}", color = Color.White)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCountryDialog = false }) { Text("Close", color = VipGoldBright) } }
        )
    }

    // Join Room Preview Dialog (Shows Room Info + Password Input before entering full-screen room)
    previewRoom?.let { target ->
        val needsPin = target.privacy == "PASSWORD" && target.passwordHash.isNotBlank() && target.hostId != profile?.userId
        var pinInput by remember(target.id) { mutableStateOf("") }
        var pinError by remember(target.id) { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { previewRoom = null },
            containerColor = VipCardDarkElevated,
            title = { Text(target.title, color = VipGoldHighlight, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(14.dp)).background(roomCardGradient(target.themeKey))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎙️", fontSize = 28.sp)
                            Text("ID: ${target.roomCode.ifBlank { target.id.take(6).uppercase() }} · ${target.seatCount} Seats", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AnimatedGoldFrameAvatar(target.hostAvatarUrl, target.hostName, com.example.data.AvatarFrame.GOLD, 38.dp)
                        Column {
                            Text("Host: ${target.hostName}", color = VipGoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${target.countryFlag} ${target.country} · ${target.language} · ${target.privacy}", fontSize = 11.sp, color = VipTextMuted)
                        }
                    }
                    Text("👥 ${target.activeCount} Online • Gifts: ${target.totalGiftValue}", fontSize = 11.sp, color = StarFireEmerald, fontWeight = FontWeight.Bold)
                    if (target.description.isNotBlank()) {
                        Text(target.description, fontSize = 12.sp, color = Color.White)
                    }
                    if (needsPin) {
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { pinInput = it; pinError = null },
                            label = { Text("Enter Room Password") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("join_room_pin_input")
                        )
                        if (pinError != null) {
                            Text(pinError.orEmpty(), color = Color(0xFFFF5252), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                VipGoldButton(
                    text = labels.joinRoom,
                    onClick = {
                        if (target.privacy == "INVITE_ONLY" && target.hostId != profile?.userId) {
                            pinError = "This room is Invitation Only."
                        } else if (needsPin && !verifyRoomPassword(pinInput, target.passwordHash)) {
                            pinError = "Incorrect room password."
                        } else {
                            previewRoom = null
                            onOpenRoom(target.id)
                        }
                    },
                    testTag = "join_preview_confirm"
                )
            },
            dismissButton = {
                TextButton(onClick = { previewRoom = null }) { Text("Cancel", color = VipTextMuted) }
            }
        )
    }
}

@Composable
private fun HomeQuickTile(emoji: String, label: String, onClick: () -> Unit, modifier: Modifier, tag: String) {
    VipGoldCard(contentPadding = 10.dp, cornerRadius = 16.dp, onClick = onClick, modifier = modifier.testTag(tag)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(emoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, fontSize = 10.sp, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RivaRoomCard(room: PartyRoom, joinLabel: String, onJoin: () -> Unit) {
    VipGoldCard(contentPadding = 12.dp, cornerRadius = 18.dp, onClick = onJoin, modifier = Modifier.testTag("home_room_${room.id}")) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(roomCardGradient(room.themeKey))
            ) {
                Text("🎙️", fontSize = 26.sp)
                if (room.privacy == "PASSWORD" || room.privacy == "PRIVATE") {
                    Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = VipGoldHighlight, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(14.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(room.title, style = MaterialTheme.typography.titleSmall, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    if (room.isOfficial) VipLevelPill("OFFICIAL", StarFireEmerald)
                }
                Text("${room.countryFlag} ${room.hostName} • ID: ${room.id.take(6).uppercase()}", fontSize = 11.sp, color = Color.White, maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    VipLevelPill(room.category, VipGoldBright)
                    Text("👥 ${room.activeCount} Online", fontSize = 10.sp, color = StarFireEmerald, fontWeight = FontWeight.Bold)
                }
            }
            VipGoldButton(joinLabel, onJoin)
        }
    }
}
