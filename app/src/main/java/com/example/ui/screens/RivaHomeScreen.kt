package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddHome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LibraryMusic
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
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
    roomRankFrames: com.example.data.RoomRankFramesConfig = com.example.data.RoomRankFramesConfig(),
    modifier: Modifier = Modifier,
) {
    var searchText by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }
    var selectedCountryCode by remember { mutableStateOf<String?>(null) } // null = Popular (All)
    var showCountryDialog by remember { mutableStateOf(false) }
    var previewRoom by remember { mutableStateOf<PartyRoom?>(null) }
    var topTabMine by remember { mutableStateOf(false) } // false = Popular, true = Mine

    val allRooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val followedIds = remember(following) { following.map { it.targetHostId }.toSet() }
    val activeBanners = remember(banners) {
        val live = banners.filter { it.active }
        live.ifEmpty { DefaultDemoBanners }
    }
    // Slide 0 = Weekly Star hero artwork matching the user's mockup + remaining event banners
    val totalBannerPages = 1 + activeBanners.size
    val pagerState = rememberPagerState(pageCount = { totalBannerPages })

    LaunchedEffect(totalBannerPages) {
        if (totalBannerPages > 1) {
            while (true) {
                delay(5500L)
                if (!pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage((pagerState.currentPage + 1) % totalBannerPages)
                }
            }
        }
    }

    val filteredRooms = remember(allRooms, topTabMine, selectedCountryCode, searchText, followedIds, profile?.userId) {
        val q = searchText.trim().lowercase()
        allRooms.filter { r ->
            val matchQuery = q.isEmpty() ||
                r.title.lowercase().contains(q) ||
                r.hostName.lowercase().contains(q) ||
                r.id.lowercase().contains(q) ||
                r.roomCode.lowercase().contains(q)
            val matchTop = if (topTabMine) {
                r.hostId == profile?.userId || followedIds.contains(r.hostId)
            } else true
            val matchCountry = if (selectedCountryCode == null) {
                true
            } else {
                val chip = HomeQuickCountryChips.firstOrNull { it.code == selectedCountryCode }
                val targetName = chip?.matchName ?: SupportedCountries.firstOrNull { it.code == selectedCountryCode }?.name
                r.country.equals(selectedCountryCode, ignoreCase = true) ||
                    (targetName != null && r.country.equals(targetName, ignoreCase = true))
            }
            matchQuery && matchTop && matchCountry
        }.sortedByDescending { it.totalGiftValue + it.activeCount * 100L }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // User's royal black-and-gold arch fireworks background at the top, fading smoothly into crisp white
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.TopCenter)
        ) {
            com.example.ui.components.LocalDrawableImage(
                resId = R.drawable.bg_royal_gold_arch,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFF0A0603).copy(alpha = 0.22f),
                            0.55f to Color(0xFF0A0603).copy(alpha = 0.08f),
                            0.80f to Color.White.copy(alpha = 0.72f),
                            1.0f to Color.White,
                        )
                    )
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 1. Clean Top Header: Mine | Popular  .........  Ranking | Create Room | Search
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { topTabMine = true }
                                .testTag("home_tab_mine")
                        ) {
                            Text(
                                text = labels.tabMine,
                                fontSize = if (topTabMine) 22.sp else 17.sp,
                                fontWeight = if (topTabMine) FontWeight.Black else FontWeight.SemiBold,
                                color = if (topTabMine) Color.White else Color.White.copy(alpha = 0.72f),
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { topTabMine = false; selectedCountryCode = null }
                                .testTag("home_tab_popular")
                        ) {
                            Text(
                                text = labels.tabPopular,
                                fontSize = if (!topTabMine) 22.sp else 17.sp,
                                fontWeight = if (!topTabMine) FontWeight.Black else FontWeight.SemiBold,
                                color = if (!topTabMine) Color.White else Color.White.copy(alpha = 0.72f),
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onOpenRankings, modifier = Modifier.testTag("home_ranking_button")) {
                            Image(
                                painter = painterResource(R.drawable.ic_star_level),
                                contentDescription = "Rankings",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        IconButton(onClick = onOpenCreateRoom, modifier = Modifier.testTag("home_create_room_button")) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Brush.linearGradient(listOf(Color(0xFFFFE57F), Color(0xFFFF9800))))
                            ) {
                                Icon(
                                    Icons.Rounded.AddHome,
                                    contentDescription = "Create Room",
                                    tint = Color(0xFF2B1800),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { showSearchBar = !showSearchBar; if (!showSearchBar) searchText = "" },
                            modifier = Modifier.testTag("home_search_toggle")
                        ) {
                            Icon(
                                if (showSearchBar) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = "Search Rooms",
                                tint = VipGoldHighlight,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            // Expandable Search Field (hidden by default for clean screenshot match)
            item {
                AnimatedVisibility(visible = showSearchBar) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VipGoldBright) },
                        placeholder = { Text(labels.searchRooms, color = VipTextMuted, fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VipGoldBright,
                            unfocusedBorderColor = VipGoldDeep,
                            focusedContainerColor = Color(0xE6181022),
                            unfocusedContainerColor = Color(0xE6181022),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )
                }
            }

            // 2. Weekly Star & Event Hero Carousel Banner with overlaid pagination dots
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                        if (page == 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable { onOpenEvents() }
                                    .testTag("home_banner_weekly_star")
                            ) {
                                com.example.ui.components.LocalDrawableImage(
                                    resId = R.drawable.img_banner_weekly_star,
                                    contentDescription = "Weekly Star Event",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        } else {
                            val b = activeBanners[page - 1]
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(Color(b.startHex), Color(b.endHex))))
                                    .clickable { onOpenEvents() }
                            ) {
                                if (b.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = b.imageUrl,
                                        contentDescription = b.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)))
                                        .padding(16.dp)
                                ) {
                                    VipLevelPill(b.safeCategory.label, VipGoldBright)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        b.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = VipGoldHighlight,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        b.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Overlaid Pagination Dots inside bottom edge of banner
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    ) {
                        repeat(totalBannerPages) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (pagerState.currentPage == idx) Color.White
                                        else Color.White.copy(alpha = 0.45f)
                                    )
                            )
                        }
                    }
                }
            }

            // 3. Popular + Country Flag Filter Chips Row (🔥 Popular | 🇧🇩 BD | 🇮🇳 IN | 🇵🇭 PH | 🇵🇰 PK)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        HomeRankedFilterChip(
                            label = "Popular",
                            flagEmoji = "🔥",
                            isPopularChip = true,
                            selected = selectedCountryCode == null && !topTabMine,
                            onClick = { topTabMine = false; selectedCountryCode = null },
                            testTag = "home_chip_popular"
                        )
                    }
                    items(HomeQuickCountryChips, key = { it.code }) { chip ->
                        HomeRankedFilterChip(
                            label = chip.code,
                            flagEmoji = chip.flag,
                            selected = selectedCountryCode == chip.code,
                            onClick = {
                                topTabMine = false
                                selectedCountryCode = if (selectedCountryCode == chip.code) null else chip.code
                            },
                            testTag = "home_chip_${chip.code.lowercase()}"
                        )
                    }
                    item {
                        HomeRankedFilterChip(
                            label = "More",
                            flagEmoji = "🌍",
                            selected = false,
                            onClick = { showCountryDialog = true },
                            testTag = "home_country_picker"
                        )
                    }
                }
            }

            // 4. Ranked Room List Cards (Gold #1, Silver #2, Bronze #3, Pearl #4+)
            if (filteredRooms.isEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFFFFBF0),
                        border = BorderStroke(1.2.dp, Color(0xFFE5C467)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 22.dp)
                        ) {
                            Text("🎙️", fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (topTabMine) "No Followed or Hosted Rooms" else "No Live Rooms Right Now",
                                fontSize = 16.sp,
                                color = Color(0xFF1F160A),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap the golden Create Room button to launch the first live voice party!",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    VipGoldButton("Create Room Now", onOpenCreateRoom, Modifier.fillMaxWidth())
                }
            } else {
                itemsIndexed(filteredRooms, key = { _, r -> r.id }) { idx, room ->
                    HomeRankedRoomCard(
                        rank = idx + 1,
                        room = room,
                        rankFrames = roomRankFrames,
                        onJoin = { previewRoom = room }
                    )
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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { selectedCountryCode = null; topTabMine = false; showCountryDialog = false }) {
                        Text("🌍 All Countries", color = VipGoldBright, fontWeight = FontWeight.Bold)
                    }
                    SupportedCountries.forEach { c ->
                        TextButton(onClick = { selectedCountryCode = c.code; topTabMine = false; showCountryDialog = false }) {
                            Text("${c.flag} ${c.name}", color = Color.White)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCountryDialog = false }) { Text("Close", color = VipGoldBright) } }
        )
    }

    // Join Room Preview Dialog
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(roomCardGradient(target.themeKey))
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("join_room_pin_input")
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
private fun HomeCompactQuickPill(
    iconRes: Int?,
    emoji: String?,
    label: String,
    onClick: () -> Unit,
    testTag: String,
) {
    VipGoldCard(
        contentPadding = 10.dp,
        cornerRadius = 14.dp,
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (iconRes != null) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(emoji.orEmpty(), fontSize = 16.sp)
            }
            Text(
                text = label,
                fontSize = 12.sp,
                color = VipGoldHighlight,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
