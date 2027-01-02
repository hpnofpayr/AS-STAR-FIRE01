package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import com.example.R
import com.example.data.AvatarFrame
import com.example.data.ExtendedGiftItem
import com.example.data.PartyRoom
import com.example.data.ReactionTab
import com.example.data.RivaGiftCatalog
import com.example.data.RoomGiftCategory
import com.example.data.RoomInvitation
import com.example.data.RoomReactionCatalog
import com.example.data.RoomSeat
import com.example.ui.components.AnimatedGoldFrameAvatar
import com.example.ui.components.UserAvatar
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipGoldRoyal
import com.example.ui.components.VipLevelPill
import com.example.ui.components.VipTextMuted
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald
import kotlinx.coroutines.delay

@Composable
fun RoomRankFrameOverlay(
    rank: Int,
    customFrames: com.example.data.RoomRankFramesConfig = com.example.data.RoomRankFramesConfig(),
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    if (rank !in 1..3) return
    val drawableRes = when (rank) {
        1 -> com.example.R.drawable.img_room_frame_top1
        2 -> com.example.R.drawable.img_room_frame_top2
        else -> com.example.R.drawable.img_room_frame_top3
    }
    val overrideUrl = when (rank) {
        1 -> customFrames.top1FrameUrl
        2 -> customFrames.top2FrameUrl
        else -> customFrames.top3FrameUrl
    }.trim()
    val model: Any = if (overrideUrl.startsWith("https://")) overrideUrl else drawableRes
    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    coil.compose.AsyncImage(
        model = model,
        contentDescription = "Top $rank Room Frame",
        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
        placeholder = if (isPreview) androidx.compose.ui.res.painterResource(drawableRes) else null,
        error = if (isPreview) androidx.compose.ui.res.painterResource(drawableRes) else null,
        modifier = modifier.size(size)
    )
}

@Composable
fun RivaLiveRoomHeader(
    room: PartyRoom?,
    onlineCount: Int,
    isFollowingHost: Boolean,
    onBack: () -> Unit,
    onFollowHost: () -> Unit,
    onOpenOnlineUsers: () -> Unit,
    onShare: () -> Unit,
    onMoreOptions: () -> Unit,
    roomRank: Int = 0,
    roomRankFrames: com.example.data.RoomRankFramesConfig = com.example.data.RoomRankFramesConfig(),
    modifier: Modifier = Modifier,
) {
    val headerBgUrl = room?.hostAvatarUrl.orEmpty()
    val headerBorderBrush = when (roomRank) {
        1 -> Brush.horizontalGradient(listOf(Color(0xFFB45309), Color(0xFFFFF1A8), Color(0xFFF59E0B)))
        2 -> Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFFE0F2FE), Color(0xFF38BDF8)))
        3 -> Brush.horizontalGradient(listOf(Color(0xFF92400E), Color(0xFFFCD34D), Color(0xFFB45309)))
        else -> Brush.horizontalGradient(listOf(VipGoldDeep, VipGoldHighlight, VipGoldDeep))
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0D0818),
        border = BorderStroke(if (roomRank in 1..3) 1.6.dp else 1.dp, headerBorderBrush),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(18.dp))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle light-tinted room image stretched across the entire header strip
            if (headerBgUrl.isNotBlank()) {
                coil.compose.AsyncImage(
                    model = headerBgUrl,
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.30f)
                )
            }
            // Horizontal dark royal scrim for crisp contrast & soft tinted strip look
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xC90B0714),
                                Color(0x88150D26),
                                Color(0xC90B0714)
                            )
                        )
                    )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("room_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Leave", tint = VipGoldHighlight)
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(if (roomRank in 1..3) 50.dp else 40.dp)) {
                    AnimatedGoldFrameAvatar(
                        avatarUrl = headerBgUrl,
                        name = room?.hostName ?: "Host",
                        frame = if (roomRank in 1..3) AvatarFrame.NONE else AvatarFrame.GOLD,
                        size = 36.dp
                    )
                    if (roomRank in 1..3) {
                        RoomRankFrameOverlay(
                            rank = roomRank,
                            customFrames = roomRankFrames,
                            size = 50.dp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (roomRank in 1..3) {
                            VipLevelPill(
                                label = "TOP $roomRank",
                                accent = when (roomRank) {
                                    1 -> Color(0xFFFFD54F)
                                    2 -> Color(0xFF38BDF8)
                                    else -> Color(0xFFD97706)
                                }
                            )
                        }
                        Text(
                            text = room?.title ?: "AS Star Fire Audio Room",
                            style = MaterialTheme.typography.titleSmall,
                            color = VipGoldHighlight,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "ID: ${room?.roomCode?.ifBlank { room.id.take(6).uppercase() } ?: "—"} · ${room?.hostName.orEmpty()}",
                        fontSize = 10.sp,
                        color = VipTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Online Count Pill (clickable → Online Users sheet)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VipGoldRoyal.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, VipGoldBright),
                    modifier = Modifier
                        .clickable(onClick = onOpenOnlineUsers)
                        .testTag("room_online_count_pill")
                ) {
                    Text(
                        text = "👥 $onlineCount",
                        fontSize = 11.sp,
                        color = VipGoldHighlight,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isFollowingHost) StarFireEmerald.copy(alpha = 0.22f) else VipGoldBright,
                    modifier = Modifier
                        .clickable(onClick = onFollowHost)
                        .testTag("room_follow_host_button")
                ) {
                    Text(
                        text = if (isFollowingHost) "✓" else "+",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isFollowingHost) StarFireEmerald else Color(0xFF1F1200),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
                IconButton(onClick = onShare, modifier = Modifier.testTag("room_share_button")) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share Room", tint = VipGoldBright, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onMoreOptions, modifier = Modifier.testTag("room_more_button")) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = VipGoldHighlight, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

/**
 * Premium Chinese VIP Gold 3D circular avatar seat with diamond gold border.
 * Never shows textual "Seat Open" or "Seat Lock" labels — pure visual icons only.
 */
@Composable
private fun SpeakingPulseHalo(seatIndex: Long, amplitude: Float) {
    val pulseTransition = rememberInfiniteTransition(label = "vip_seat_pulse_$seatIndex")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f + (amplitude * 0.14f).coerceAtMost(0.14f),
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    Box(
        modifier = Modifier
            .size(62.dp)
            .scale(pulseScale)
            .clip(CircleShape)
            .background(StarFireEmerald.copy(alpha = pulseAlpha))
    )
}

@Composable
fun VipGoldSeatTile(
    seat: RoomSeat,
    isMe: Boolean,
    isHostSeat: Boolean,
    vipLabel: String,
    amplitude: Float,
    receivedDiamonds: Long = 0L,
    showDiamonds: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val speaking = seat.isOccupied && !seat.micMuted && (seat.speaking || amplitude > 0.08f)
    val isVipSeat = seat.seatIndex == 1L || seat.seatIndex == 2L
    val borderBrush = when {
        isHostSeat -> Brush.linearGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFFFE082), Color(0xFF8C5D00)))
        speaking -> Brush.linearGradient(listOf(StarFireEmerald, VipGoldHighlight, StarFireEmerald))
        isVipSeat -> Brush.linearGradient(listOf(Color(0xFFFFE082), Color(0xFFD4AF37), Color(0xFFFF6F00)))
        else -> Brush.linearGradient(listOf(VipGoldBright, VipGoldDeep, VipGoldHighlight))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("vip_seat_${seat.seatIndex}")
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(if (isHostSeat) 74.dp else 64.dp)) {
            if (speaking) {
                SpeakingPulseHalo(seatIndex = seat.seatIndex, amplitude = amplitude)
            }
            if (isHostSeat) {
                // Custom Royal Gold Winged Throne Chair Seat (Seat 0)
                Image(
                    painter = painterResource(id = R.drawable.ic_royal_throne_seat),
                    contentDescription = "Royal Throne Seat",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(74.dp)
                        .shadow(8.dp, CircleShape, spotColor = VipGoldBright)
                )
                when {
                    seat.isOccupied -> UserAvatar(
                        avatarUrl = seat.occupantAvatarUrl,
                        name = seat.occupantName,
                        frame = AvatarFrame.GOLD,
                        size = 42.dp,
                        ringWidth = 1.8.dp
                    )
                    seat.seatLocked -> Icon(
                        Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = Color.White,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA000000))
                            .padding(3.dp)
                    )
                }
            } else {
                // Gold 3D circular diamond seat ring
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .shadow(if (speaking) 6.dp else 2.dp, CircleShape, spotColor = VipGoldBright)
                        .clip(CircleShape)
                        .background(Color(0xCC120D07))
                        .border(width = if (isMe) 2.5.dp else 1.8.dp, brush = borderBrush, shape = CircleShape)
                ) {
                    when {
                        seat.isOccupied -> UserAvatar(
                            avatarUrl = seat.occupantAvatarUrl,
                            name = seat.occupantName,
                            frame = AvatarFrame.FLAME,
                            size = 48.dp,
                            ringWidth = 1.5.dp
                        )
                        seat.seatLocked -> Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = VipGoldBright, modifier = Modifier.size(22.dp))
                        else -> Icon(Icons.Rounded.Add, contentDescription = "Empty", tint = VipGoldHighlight.copy(alpha = 0.85f), modifier = Modifier.size(24.dp))
                    }
                }
            }
            // VIP / SVIP seat badge
            if (isVipSeat && !seat.isOccupied) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VipGoldBright,
                    modifier = Modifier.align(Alignment.TopCenter).offset(y = (-4).dp)
                ) {
                    Text(if (seat.seatIndex == 1L) "SVIP" else "VIP", fontSize = 7.sp, fontWeight = FontWeight.Black, color = Color(0xFF1F1200), modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                }
            }
            // Seat number badge (bottom-left)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 2.dp, y = 0.dp)
                    .size(17.dp)
                    .clip(CircleShape)
                    .background(Color(0xEE1F1406))
                    .border(1.dp, VipGoldBright, CircleShape)
            ) {
                Text("${seat.seatIndex + 1}", fontSize = 8.sp, fontWeight = FontWeight.Black, color = VipGoldHighlight)
            }
            // Mic status icon badge (bottom-right)
            if (seat.isOccupied) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-2).dp, y = 0.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (seat.micMuted) Color(0xFF4E1A22) else StarFireEmerald)
                        .border(1.dp, Color.Black, CircleShape)
                ) {
                    Icon(
                        imageVector = if (seat.micMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = if (seat.micMuted) "Muted" else "Live Mic",
                        tint = if (seat.micMuted) StarFireCoral else Color.Black,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
        // Only show occupant name + VIP tag when occupied (no textual Seat Open / Seat Lock!)
        if (seat.isOccupied) {
            Text(
                text = seat.occupantName,
                fontSize = 10.sp,
                color = if (isMe) VipGoldHighlight else Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
            )
            if (vipLabel.isNotBlank()) {
                Text(vipLabel, fontSize = 8.sp, color = VipGoldBright, fontWeight = FontWeight.ExtraBold)
            }
        } else {
            Text(
                text = if (isHostSeat) "Throne" else "${seat.seatIndex + 1}",
                fontSize = 9.sp,
                color = if (isHostSeat) VipGoldHighlight else VipTextMuted,
                fontWeight = FontWeight.Bold
            )
        }
        // Per-seat Diamond Received Counter (toggled ON/OFF cleanly by user)
        if (showDiamonds && (seat.isOccupied || isHostSeat)) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xCC1B1026),
                border = BorderStroke(0.8.dp, if (receivedDiamonds > 0L) Color(0xFFFFE57F) else VipGoldDeep.copy(alpha = 0.7f)),
                modifier = Modifier.padding(top = 2.dp).testTag("seat_diamonds_${seat.seatIndex}")
            ) {
                Text(
                    text = "💎 $receivedDiamonds",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (receivedDiamonds > 0L) Color(0xFFFFE57F) else Color(0xFFD9C7EE),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

/**
 * Gift Panel with EXACT category order:
 * 1. HOT GIFT  2. EVENTS  3. LUCKY  4. CP GIFT  5. LUXURY GIFT  6. COUNTRY FLAG
 */
@Composable
fun RivaGiftPanelSheet(
    userCoins: Long,
    hostId: String,
    hostName: String,
    occupiedSeats: List<RoomSeat>,
    currentUserId: String = "",
    currentUserName: String = "",
    disabledGiftIds: Set<String> = emptySet(),
    onOpenRecharge: () -> Unit,
    onSendGift: (ExtendedGiftItem, Int, String, String) -> Unit,
) {
    var selectedCat by remember { mutableStateOf(RoomGiftCategory.HOT_GIFT) }
    val catGifts = remember(selectedCat, disabledGiftIds) {
        RivaGiftCatalog.filter { it.category == selectedCat && it.id !in disabledGiftIds }
    }
    var selectedGift by remember(catGifts) { mutableStateOf(catGifts.firstOrNull() ?: RivaGiftCatalog.first()) }
    var quantity by remember { mutableIntStateOf(1) }
    val receivers = remember(hostId, hostName, occupiedSeats, currentUserId, currentUserName) {
        buildList {
            if (hostId.isNotBlank()) {
                val hostLabel = if (hostId == currentUserId) "$hostName (You)" else hostName
                add(hostId to hostLabel)
            }
            occupiedSeats.filter { it.occupantId.isNotBlank() && it.occupantId != hostId }.forEach {
                val seatLabel = if (it.occupantId == currentUserId) "${it.occupantName} (You)" else it.occupantName
                add(it.occupantId to seatLabel)
            }
            if (currentUserId.isNotBlank() && none { it.first == currentUserId }) {
                add(0, currentUserId to "${currentUserName.ifBlank { "Me" }} (You)")
            }
        }.distinctBy { it.first }
    }
    var selectedReceiver by remember(receivers) { mutableStateOf(receivers.firstOrNull() ?: (hostId to hostName)) }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF120C06))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // Header: Balance & Recharge Shortcut
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("🪙 $userCoins Coins", color = VipGoldHighlight, fontWeight = FontWeight.Black, fontSize = 15.sp)
            OutlinedButton(
                onClick = onOpenRecharge,
                border = BorderStroke(1.dp, VipGoldBright),
                modifier = Modifier.testTag("gift_recharge_shortcut")
            ) {
                Text("Recharge +", color = VipGoldBright, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        // Exact 6 Category Tabs
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(RoomGiftCategory.entries.sortedBy { it.order }) { cat ->
                val sel = selectedCat == cat
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (sel) VipGoldRoyal.copy(alpha = 0.4f) else VipCardDarkElevated,
                    border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                    modifier = Modifier.clickable { selectedCat = cat }.testTag("gift_cat_${cat.name.lowercase()}")
                ) {
                    Text(cat.label, fontSize = 10.sp, color = if (sel) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                }
            }
        }

        // Receiver Selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            item { Text("To:", color = VipTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            items(receivers, key = { it.first }) { pair ->
                val sel = selectedReceiver.first == pair.first
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (sel) VipGoldBright else VipCardDarkElevated,
                    modifier = Modifier.clickable { selectedReceiver = pair }
                ) {
                    Text(pair.second.take(12), fontSize = 10.sp, color = if (sel) Color(0xFF1F1200) else Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }
        }

        // Gift Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(170.dp)
        ) {
            items(catGifts, key = { it.id }) { g ->
                val sel = selectedGift.id == g.id
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (sel) Color(g.accentHex).copy(alpha = 0.25f) else VipCardDarkElevated,
                    border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                    modifier = Modifier.clickable { selectedGift = g }.testTag("gift_item_${g.id}")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(6.dp)) {
                        Text(g.emoji, fontSize = 26.sp)
                        Text(g.name, fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("🪙${g.coinCost}", fontSize = 9.sp, color = VipGoldBright, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Preview, Quantity & Send Button
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(1, 5, 10, 66).forEach { q ->
                    val sel = quantity == q
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) VipGoldBright else VipCardDarkElevated,
                        modifier = Modifier.clickable { quantity = q }.testTag("gift_qty_$q")
                    ) {
                        Text("x$q", fontSize = 11.sp, color = if (sel) Color(0xFF1F1200) else Color.White, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                    }
                }
            }
            VipGoldButton(
                text = "Send ${selectedGift.emoji} (${selectedGift.coinCost * quantity})",
                enabled = userCoins >= selectedGift.coinCost * quantity,
                testTag = "send_gift_confirm",
                onClick = { onSendGift(selectedGift, quantity, selectedReceiver.first, selectedReceiver.second) }
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
fun RivaReactionPickerSheet(
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var tab by remember { mutableStateOf(ReactionTab.NORMAL) }
    val emojis = RoomReactionCatalog[tab].orEmpty()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VipCardDarkElevated,
        title = { Text("Emojis & Reactions", color = VipGoldHighlight, fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ReactionTab.entries) { t ->
                        val sel = tab == t
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (sel) VipGoldBright else Color(0xFF1C1308),
                            modifier = Modifier.clickable { tab = t }
                        ) {
                            Text(t.label, fontSize = 10.sp, color = if (sel) Color(0xFF1F1200) else VipGoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
                LazyVerticalGrid(columns = GridCells.Fixed(4), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(140.dp)) {
                    items(emojis) { emoji ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1C1308),
                            border = BorderStroke(1.dp, VipGoldDeep),
                            modifier = Modifier.clickable { onPick(emoji); onDismiss() }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text(emoji, fontSize = 24.sp)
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
fun SeatInvitationBanner(
    invite: RoomInvitation,
    onAccept: () -> Unit,
    onReject: () -> Unit,
) {
    var secsLeft by remember(invite.id) { mutableIntStateOf(((invite.expiresAtMs - System.currentTimeMillis()) / 1000L).toInt().coerceIn(0, 30)) }
    LaunchedEffect(invite.id) {
        while (secsLeft > 0) {
            delay(1000L)
            secsLeft = ((invite.expiresAtMs - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
        }
    }
    if (secsLeft <= 0) return

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xEE221706),
        border = BorderStroke(1.5.dp, VipGoldBright),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                VipLevelPill("SEAT INVITE · ${secsLeft}s", VipGoldBright)
                Text("${invite.fromUserName} invited you to Seat #${invite.seatIndex + 1} in ${invite.roomTitle}", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onReject) { Text("No", color = StarFireCoral, fontWeight = FontWeight.Bold) }
            VipGoldButton("Join", onAccept)
        }
    }
}
