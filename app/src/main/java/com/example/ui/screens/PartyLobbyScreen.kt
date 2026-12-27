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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PartyRoom
import com.example.data.RoomCategory
import com.example.data.RoomThemeKey
import com.example.data.UserProfile
import com.example.ui.components.CoinPillBadge
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.RoyalCastleBackdrop
import com.example.ui.components.RoyalWingedEmblem
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatCompactNumber
import com.example.ui.components.roomCardGradient
import com.example.ui.components.roomThemeDrawableRes
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireOutline
import com.example.ui.theme.StarFireSurface
import com.example.ui.theme.StarFireSurfaceVariant
import com.example.ui.theme.StarFireTextMuted
import com.example.ui.theme.StarFireTextPrimary
import com.example.ui.theme.StarFireTextSecondary
import com.example.ui.theme.StarFireViolet

private enum class HomeFeedTab(val label: String, val icon: ImageVector) {
    FOLLOW("Follow", Icons.Rounded.Favorite),
    MINE("Mine", Icons.Rounded.Person),
    POPULAR("Popular", Icons.Rounded.Whatshot),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyLobbyScreen(
    profile: UserProfile?,
    roomsState: UiState<List<PartyRoom>>,
    selectedCategory: RoomCategory?,
    searchQuery: String,
    showCreateSheet: Boolean,
    unreadMessagesCount: Int = 0,
    onSetCreateSheetVisible: (Boolean) -> Unit,
    isBusy: Boolean,
    onSelectCategory: (RoomCategory?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    onOpenRanks: () -> Unit,
    onOpenCp: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAudioTab: () -> Unit,
    onCreateRoom: (String, RoomCategory, RoomThemeKey, String, (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeFeedTab by remember { mutableStateOf(HomeFeedTab.POPULAR) }
    val currentUserId = profile?.userId.orEmpty()

    Box(modifier = modifier.fillMaxSize()) {
        RoyalCastleBackdrop()

        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 1. Hero Header: Winged AS Star Fire Emblem + Notification Bell (exact reference)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 2.dp)
                ) {
                    RoyalWingedEmblem(
                        title = "AS",
                        subtitle = "Star Fire",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(width = 186.dp, height = 88.dp)
                    )

                    Box(
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        IconButton(
                            onClick = onOpenMessages,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        if (unreadMessagesCount > 0) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-6).dp, y = 6.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF1744))
                                    .border(1.dp, Color(0xFF140933), CircleShape)
                            ) {
                                Text(
                                    text = if (unreadMessagesCount > 9) "9+" else "$unreadMessagesCount",
                                    fontSize = 9.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // 2. Search ID / Name Bar
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF170B38),
                    border = BorderStroke(1.3.dp, StarFireGold.copy(alpha = 0.72f)),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
                        TextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = {
                                Text(
                                    "Search ID / Name...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StarFireTextSecondary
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
                                .testTag("room_search_input")
                        )
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = StarFireTextMuted)
                            }
                        }
                    }
                }
            }

            // 3. Grand Event Banner (Royal Queen left + Grand Event / Win Big Prizes / Join Now right)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4A148C), Color(0xFF8E24AA), Color(0xFFD81B60))
                            )
                        )
                        .border(
                            width = 1.6.dp,
                            brush = Brush.horizontalGradient(listOf(StarFireGold, Color(0xFFFF4081), StarFireGold)),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable(onClick = onOpenEvents)
                        .testTag("lobby_event_banner")
                ) {
                    LocalDrawableImage(
                        resId = R.drawable.img_theme_royal_queen,
                        contentDescription = "Grand Event Win Big Prizes",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color(0x11000000),
                                    0.38f to Color(0x334A148C),
                                    0.58f to Color(0xCC4A148C),
                                    1.0f to Color(0xE62E094E)
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxWidth(0.58f)
                            .padding(end = 14.dp)
                    ) {
                        Text(
                            text = "Grand Event",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFFFE57F),
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        Text(
                            text = "Win Big Prizes",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(Color(0xFFFFF176), StarFireGold, StarFireFlame)))
                                .border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(50))
                        ) {
                            Text(
                                text = "Join Now",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF2B1800),
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 4. Three Quick Royal Cards: Ranking | CP | Family
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HomeRoyalActionCard(
                        label = "Ranking",
                        icon = Icons.Rounded.EmojiEvents,
                        iconTint = Color(0xFFFFD166),
                        glowColors = listOf(Color(0xFF2E1466), Color(0xFF1A0B3D)),
                        borderColors = listOf(Color(0xFFFFE57F), Color(0xFF9C4DFF)),
                        tag = "home_card_ranking",
                        onClick = onOpenRanks,
                        modifier = Modifier.weight(1f)
                    )
                    HomeRoyalActionCard(
                        label = "CP",
                        icon = Icons.Rounded.Shield,
                        iconTint = Color(0xFFFFD166),
                        glowColors = listOf(Color(0xFF3E1259), Color(0xFF1A0B3D)),
                        borderColors = listOf(Color(0xFFFF4081), Color(0xFFFFD166)),
                        tag = "home_card_cp",
                        onClick = onOpenCp,
                        modifier = Modifier.weight(1f)
                    )
                    HomeRoyalActionCard(
                        label = "Family",
                        icon = Icons.Rounded.Groups,
                        iconTint = Color(0xFFFFD166),
                        glowColors = listOf(Color(0xFF2B1B68), Color(0xFF1A0B3D)),
                        borderColors = listOf(Color(0xFFFFD166), Color(0xFF00E5FF)),
                        tag = "home_card_family",
                        onClick = onOpenFamily,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 5. Three Segmented Tabs: Follow | Mine | Popular
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HomeFeedTab.entries.forEach { tab ->
                        val selected = activeFeedTab == tab
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                brush = if (selected) Brush.horizontalGradient(listOf(Color(0xFFE040FB), Color(0xFFFFE57F)))
                                else Brush.horizontalGradient(listOf(StarFireOutline.copy(alpha = 0.7f), StarFireOutline.copy(alpha = 0.7f)))
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) Brush.horizontalGradient(listOf(Color(0xFF7B1FA2), Color(0xFFD500F9)))
                                    else Brush.horizontalGradient(listOf(Color(0xFF1D0E47), Color(0xFF170B38)))
                                )
                                .clickable { activeFeedTab = tab }
                                .testTag("home_tab_${tab.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = if (tab == HomeFeedTab.POPULAR) Color(0xFFFF9100) else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 6. Live Rooms List
            when (roomsState) {
                is UiState.Loading -> {
                    item {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(150.dp)) {
                            CircularProgressIndicator(color = StarFireGold)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = StarFireSurface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                roomsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val q = searchQuery.trim()
                    val filtered = roomsState.data.filter { room ->
                        val catMatch = selectedCategory == null || RoomCategory.safeValueOf(room.category) == selectedCategory
                        val tabMatch = when (activeFeedTab) {
                            HomeFeedTab.MINE -> room.hostId == currentUserId
                            HomeFeedTab.FOLLOW -> true
                            HomeFeedTab.POPULAR -> true
                        }
                        val searchMatch = q.isEmpty() ||
                            room.title.contains(q, ignoreCase = true) ||
                            room.hostName.contains(q, ignoreCase = true) ||
                            room.id.contains(q, ignoreCase = true)
                        catMatch && tabMatch && searchMatch
                    }.let { list ->
                        if (activeFeedTab == HomeFeedTab.POPULAR) list.sortedByDescending { it.activeCount * 10L + it.totalGiftValue }
                        else list
                    }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyRoomsCard(
                                isMineTab = activeFeedTab == HomeFeedTab.MINE,
                                onHostClick = { onSetCreateSheetVisible(true) },
                                onBrowseAudio = onOpenAudioTab
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { room ->
                            HomeLiveRoomRow(room = room, onClick = { onOpenRoom(room.id) })
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { onSetCreateSheetVisible(false) },
            sheetState = sheetState,
            containerColor = StarFireSurface,
            contentColor = StarFireTextPrimary
        ) {
            CreateRoomSheetContent(
                isBusy = isBusy,
                onSubmit = { title, category, themeKey, announcement ->
                    onCreateRoom(title, category, themeKey, announcement) { newRoomId ->
                        onSetCreateSheetVisible(false)
                        onOpenRoom(newRoomId)
                    }
                }
            )
        }
    }
}

@Composable
private fun HomeRoyalActionCard(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    glowColors: List<Color>,
    borderColors: List<Color>,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, Brush.linearGradient(borderColors)),
        shadowElevation = 0.dp,
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(glowColors))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HomeLiveRoomRow(room: PartyRoom, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.4.dp,
            brush = Brush.horizontalGradient(listOf(StarFireGold.copy(alpha = 0.85f), Color(0xFF9C4DFF), StarFireGold.copy(alpha = 0.65f)))
        ),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF28125E), Color(0xFF1A0B3D), Color(0xFF240F52))))
            .clickable(onClick = onClick)
            .testTag("room_card_${room.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            // Host Avatar + Lv pill underneath
            Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.padding(bottom = 4.dp)) {
                UserAvatar(
                    avatarUrl = room.hostAvatarUrl,
                    name = room.hostName,
                    size = 62.dp,
                    ringColors = listOf(Color(0xFFFFF3C4), StarFireGold, Color(0xFFE040FB)),
                    ringWidth = 2.8.dp
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(y = 6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF9C4DFF), Color(0xFFE040FB))))
                        .border(1.dp, Color(0xFFFFE57F), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = RoomCategory.safeValueOf(room.category).label,
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = if (room.pkActive) Color(0xFFFF6D00) else Color(0xFFFF1744)
                ) {
                    Text(
                        text = if (room.pkActive) "PK LIVE" else "LIVE",
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.HeadsetMic, contentDescription = null, tint = Color(0xFFFFE57F), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = formatCompactNumber(room.activeCount.coerceAtLeast(1L)),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                    if (room.totalGiftValue > 0L) {
                        Text(
                            text = "★ ${formatCompactNumber(room.totalGiftValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFD166)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Glowing purple Join button matching screenshot
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF7B4DFF), Color(0xFFD500F9))))
                    .border(1.dp, Color(0xFFFFE57F).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Join",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun EmptyRoomsCard(
    isMineTab: Boolean,
    onHostClick: () -> Unit,
    onBrowseAudio: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = StarFireSurface,
        border = BorderStroke(1.2.dp, StarFireGold.copy(alpha = 0.45f)),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(StarFireViolet.copy(alpha = 0.25f))
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = null, tint = StarFireGold, modifier = Modifier.size(30.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isMineTab) "You haven't hosted a room yet" else stringResource(id = R.string.empty_rooms_title),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.empty_rooms_body),
                style = MaterialTheme.typography.bodySmall,
                color = StarFireTextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onHostClick,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.horizontalGradient(listOf(StarFireGold, StarFireFlame)))
                        .testTag("empty_host_room_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF2B1800), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Host Room", color = Color(0xFF2B1800), fontWeight = FontWeight.ExtraBold)
                }
                Button(
                    onClick = onBrowseAudio,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StarFireSurfaceVariant),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Audio Hub", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun CreateRoomSheetContent(
    isBusy: Boolean,
    onSubmit: (String, RoomCategory, RoomThemeKey, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var announcement by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(RoomCategory.PARTY) }
    var themeKey by remember { mutableStateOf(RoomThemeKey.LION_KING) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text("Host a Star Fire Audio Room", style = MaterialTheme.typography.headlineSmall, color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold)
        Text("Choose a royal stage theme, invite friends, and go LIVE!", style = MaterialTheme.typography.bodyMedium, color = StarFireTextSecondary)
        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { if (it.length <= 60) title = it; errorMsg = null },
            label = { Text("Room Title") },
            placeholder = { Text("e.g. Royal Music Room") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = StarFireGold,
                unfocusedBorderColor = StarFireOutline,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("room_title_input")
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = announcement,
            onValueChange = { if (it.length <= 160) announcement = it },
            label = { Text("Subtitle / Welcome Notice") },
            placeholder = { Text("e.g. Music · Fun · Friends") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = StarFireGold,
                unfocusedBorderColor = StarFireOutline,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("room_announcement_input")
        )
        Spacer(modifier = Modifier.height(14.dp))

        Text("Category", style = MaterialTheme.typography.labelLarge, color = StarFireTextSecondary)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoomCategory.entries.filter { it != RoomCategory.GAMES }.forEach { cat ->
                val selected = cat == category
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) StarFireViolet else StarFireSurfaceVariant,
                    border = if (selected) BorderStroke(1.dp, StarFireGold) else null,
                    modifier = Modifier
                        .height(48.dp)
                        .weight(1f)
                        .clickable { category = cat }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(cat.label, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Free Room Background Theme", style = MaterialTheme.typography.labelLarge, color = StarFireTextSecondary)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            items(RoomThemeKey.entries.filter { it.isFree }) { theme ->
                val selected = theme == themeKey
                val photoRes = roomThemeDrawableRes(theme.name)
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(roomCardGradient(theme.name))
                        .border(if (selected) 2.dp else 1.dp, if (selected) StarFireGold else StarFireOutline, RoundedCornerShape(14.dp))
                        .clickable { themeKey = theme }
                ) {
                    if (photoRes != null) {
                        LocalDrawableImage(
                            resId = photoRes,
                            contentDescription = theme.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
                        )
                    }
                    if (selected) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Selected",
                            tint = StarFireGold,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(18.dp)
                        )
                    }
                    Text(
                        theme.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                val clean = title.trim()
                if (clean.length < 2) errorMsg = "Please enter a room title (at least 2 characters)."
                else onSubmit(clean, category, themeKey, announcement.trim())
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFFFE57F), StarFireGold, StarFireFlame)))
                .testTag("launch_room_button")
        ) {
            if (isBusy) CircularProgressIndicator(color = Color(0xFF2B1800), modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            else Text("Go LIVE Now", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2B1800))
        }
    }
}
