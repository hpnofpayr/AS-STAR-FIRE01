package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContactPage
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoFilter
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AvatarFrame
import com.example.data.BuiltInExtendedStoreItems
import com.example.data.InventoryEntry
import com.example.data.MallWheelCategories
import com.example.data.ProfileAssetItem
import com.example.data.ProfileBadge
import com.example.data.ProfileTag
import com.example.data.RoomThemeKey
import com.example.data.SpecialIdItem
import com.example.data.StoreAssetCategory
import com.example.data.UserProfile
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipTextMuted
import com.example.ui.components.formatCompactNumber
import com.example.ui.components.formatExpiryDate
import com.example.ui.theme.StarFireEmerald
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt

private val MallNavyDeep = Color(0xFF071226)
private val MallNavyMid = Color(0xFF0D1F3E)
private val MallCardBg = Color(0xFF0B1A33)
private val MallGoldRim = Color(0xFFE5C158)
private val MallGoldGlow = Color(0xFFFFE082)

private fun categoryIcon(cat: StoreAssetCategory): ImageVector = when (cat) {
    StoreAssetCategory.FRAMES -> Icons.Rounded.PhotoFilter
    StoreAssetCategory.RIDES -> Icons.Rounded.DirectionsCar
    StoreAssetCategory.ENTRY_EFFECTS -> Icons.Rounded.AutoAwesome
    StoreAssetCategory.CHAT_BUBBLES -> Icons.Rounded.ChatBubble
    StoreAssetCategory.ID_CARD -> Icons.Rounded.Badge
    StoreAssetCategory.MIC_WAVE -> Icons.Rounded.GraphicEq
    StoreAssetCategory.PROFILE_CARD -> Icons.Rounded.ContactPage
    StoreAssetCategory.BADGES -> Icons.Rounded.WorkspacePremium
    StoreAssetCategory.TAGS -> Icons.Rounded.LocalOffer
    StoreAssetCategory.NAME_EFFECTS -> Icons.Rounded.TextFields
    StoreAssetCategory.GIFTS -> Icons.Rounded.CardGiftcard
    StoreAssetCategory.BACKGROUNDS -> Icons.Rounded.Wallpaper
    StoreAssetCategory.ROOM_DECORATIONS -> Icons.Rounded.Palette
    StoreAssetCategory.SPECIAL_ITEMS -> Icons.Rounded.Stars
}

private fun categoryTint(cat: StoreAssetCategory): Color = when (cat) {
    StoreAssetCategory.FRAMES -> Color(0xFFFFD54F)
    StoreAssetCategory.RIDES -> Color(0xFFFF7043)
    StoreAssetCategory.ENTRY_EFFECTS -> Color(0xFF38BDF8)
    StoreAssetCategory.CHAT_BUBBLES -> Color(0xFFF472B6)
    StoreAssetCategory.ID_CARD -> Color(0xFF60A5FA)
    StoreAssetCategory.MIC_WAVE -> Color(0xFF22D3EE)
    StoreAssetCategory.PROFILE_CARD -> Color(0xFFFB7185)
    StoreAssetCategory.BADGES -> Color(0xFFFFB74D)
    StoreAssetCategory.TAGS -> Color(0xFF34D399)
    StoreAssetCategory.NAME_EFFECTS -> Color(0xFFC084FC)
    StoreAssetCategory.GIFTS -> Color(0xFFFF5252)
    StoreAssetCategory.BACKGROUNDS -> Color(0xFF818CF8)
    StoreAssetCategory.ROOM_DECORATIONS -> Color(0xFFFBBF24)
    StoreAssetCategory.SPECIAL_ITEMS -> Color(0xFFFFE082)
}

@Composable
fun StoreScreen(
    profile: UserProfile?,
    isBusy: Boolean,
    adminPublishedAssets: List<ProfileAssetItem> = emptyList(),
    inventory: List<InventoryEntry> = emptyList(),
    onSelectFrame: (AvatarFrame) -> Unit,
    onSelectTag: (ProfileTag) -> Unit,
    onSelectBadge: (ProfileBadge) -> Unit,
    onSelectTheme: (RoomThemeKey) -> Unit,
    onSelectSpecialId: (SpecialIdItem) -> Unit,
    onPurchaseAsset: (ProfileAssetItem) -> Unit = {},
    onToggleEquipInventory: (InventoryEntry, Boolean) -> Unit = { _, _ -> },
    onOpenInventory: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wheelCategories = remember { MallWheelCategories }
    val count = wheelCategories.size
    // Continuous index so wheel spins seamlessly in either direction
    var targetIndex by remember { mutableIntStateOf(0) }
    var dragDeltaPx by remember { mutableFloatStateOf(0f) }

    val animatedIndex by animateFloatAsState(
        targetValue = targetIndex.toFloat() - (dragDeltaPx / 180f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "mall_wheel_spin"
    )

    val activeIdx = ((targetIndex % count) + count) % count
    val activeCategory = wheelCategories[activeIdx]

    var previewAsset by remember { mutableStateOf<ProfileAssetItem?>(null) }
    val ownedLegacy = profile?.ownedItems.orEmpty()
    val isPreview = LocalInspectionMode.current

    // Merge built-in catalog + live admin-published Firestore assets (instant sync with Admin Asset Studio)
    val mergedAssets = remember(activeCategory, adminPublishedAssets) {
        val builtInsForCat = when (activeCategory) {
            StoreAssetCategory.FRAMES -> AvatarFrame.entries.filter { it != AvatarFrame.NONE }.map {
                ProfileAssetItem(
                    id = "frame_${it.name}",
                    assetId = "frame_${it.name}",
                    name = it.label,
                    category = activeCategory.name,
                    format = "PNG",
                    price = it.coinCost,
                    currency = "COINS",
                    validityDays = 30L,
                    vipReq = 0L,
                    svipReq = 0L,
                    isFree = it.isFree,
                    active = true,
                    previewUrl = "",
                    description = "Exclusive profile avatar frame",
                    accentHex = it.colors.first()
                )
            }
            StoreAssetCategory.BADGES -> ProfileBadge.entries.filter { it != ProfileBadge.NONE }.map {
                ProfileAssetItem(
                    id = "badge_${it.name}",
                    assetId = "badge_${it.name}",
                    name = "${it.iconEmoji} ${it.label}",
                    category = activeCategory.name,
                    format = "PNG",
                    price = it.coinCost,
                    currency = "COINS",
                    validityDays = 30L,
                    vipReq = 0L,
                    svipReq = 0L,
                    isFree = it.isFree,
                    active = true,
                    previewUrl = "",
                    description = "Profile achievement badge",
                    accentHex = it.accentHex
                )
            }
            StoreAssetCategory.TAGS -> ProfileTag.entries.filter { it != ProfileTag.NONE }.map {
                ProfileAssetItem(
                    id = "tag_${it.name}",
                    assetId = "tag_${it.name}",
                    name = it.label,
                    category = activeCategory.name,
                    format = "PNG",
                    price = it.coinCost,
                    currency = "COINS",
                    validityDays = 30L,
                    vipReq = 0L,
                    svipReq = 0L,
                    isFree = it.isFree,
                    active = true,
                    previewUrl = "",
                    description = "Glowing personal title tag",
                    accentHex = it.bgColorHex
                )
            }
            else -> BuiltInExtendedStoreItems.filter { it.safeCategory == activeCategory }
        }
        val remoteForCat = adminPublishedAssets.filter { it.safeCategory == activeCategory && it.active }
        remoteForCat + builtInsForCat
    }

    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MallNavyDeep, MallNavyMid, MallNavyDeep)))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Royal Starry Palace Header + Curved Rotating 5-Slot Medallion Wheel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(258.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_mall_palace_header,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    placeholder = if (isPreview) painterResource(R.drawable.img_mall_palace_header) else null,
                    error = if (isPreview) painterResource(R.drawable.img_mall_palace_header) else null,
                    modifier = Modifier.fillMaxSize()
                )
                // Vertical twilight scrim fading cleanly into midnight-blue body
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x66060E1F),
                                    Color(0x22060E1F),
                                    MallNavyDeep.copy(alpha = 0.85f),
                                    MallNavyDeep
                                )
                            )
                        )
                )

                // Top Bar (< Mall   [Coins] [Bag])
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("store_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "Mall",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0x99071226),
                        border = BorderStroke(1.dp, MallGoldRim)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = MallGoldGlow,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatCompactNumber(profile?.coins ?: 0L),
                                fontSize = 12.sp,
                                color = MallGoldGlow,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenInventory,
                        modifier = Modifier.testTag("store_open_inventory")
                    ) {
                        Icon(
                            Icons.Rounded.Inventory2,
                            contentDescription = "My Inventory",
                            tint = MallGoldGlow
                        )
                    }
                }

                // Golden Curved Arc Guide + 5-Slot Rotating Medallion Carousel
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .align(Alignment.BottomCenter)
                        .pointerInput(count) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    val steps = (-dragDeltaPx / 120f).roundToInt()
                                    if (steps != 0) targetIndex += steps
                                    dragDeltaPx = 0f
                                },
                                onDragCancel = { dragDeltaPx = 0f },
                                onHorizontalDrag = { _, dragAmount ->
                                    dragDeltaPx = (dragDeltaPx + dragAmount).coerceIn(-360f, 360f)
                                }
                            )
                        }
                        .testTag("mall_rotating_wheel")
                ) {
                    // Display slots -2, -1, 0, +1, +2 around animatedIndex
                    val centerFloor = animatedIndex.roundToInt()
                    val slots = (-2..2).toList()
                    slots.sortedByDescending { abs(it) }.forEach { relativeSlot ->
                        val itemVirtIdx = centerFloor + relativeSlot
                        val itemRealIdx = ((itemVirtIdx % count) + count) % count
                        val cat = wheelCategories[itemRealIdx]
                        val dist = itemVirtIdx - animatedIndex
                        val absDist = abs(dist)
                        val isCenter = absDist < 0.35f

                        val xOffsetDp = (dist * 80f)
                        val yOffsetDp = (1f - cos((dist.coerceIn(-2.5f, 2.5f) * 0.48f))) * 85f
                        val scale = (1f - absDist * 0.19f).coerceIn(0.56f, 1.04f)
                        val alpha = (1f - absDist * 0.25f).coerceIn(0.38f, 1f)
                        val tint = categoryTint(cat)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (xOffsetDp * density).roundToInt(),
                                        y = (yOffsetDp * density).roundToInt()
                                    )
                                }
                                .scale(scale)
                                .alpha(alpha)
                                .clickable { targetIndex = itemVirtIdx }
                                .testTag("store_cat_${cat.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(if (isCenter) 84.dp else 64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                tint.copy(alpha = if (isCenter) 0.42f else 0.22f),
                                                Color(0xE608142C)
                                            )
                                        )
                                    )
                                    .border(
                                        width = if (isCenter) 3.dp else 1.5.dp,
                                        brush = if (isCenter) {
                                            Brush.linearGradient(listOf(MallGoldGlow, Color(0xFFB8860B), MallGoldGlow))
                                        } else {
                                            Brush.linearGradient(listOf(Color(0xFF8AA4D6), Color(0xFF3E5680)))
                                        },
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat),
                                    contentDescription = cat.label,
                                    tint = if (isCenter) MallGoldGlow else Color.White,
                                    modifier = Modifier.size(if (isCenter) 38.dp else 26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isCenter) Color(0xCC241806) else Color(0x88071226),
                                border = if (isCenter) BorderStroke(1.dp, MallGoldRim) else null
                            ) {
                                Text(
                                    text = cat.label,
                                    color = if (isCenter) MallGoldGlow else Color.White.copy(alpha = 0.88f),
                                    fontSize = if (isCenter) 11.sp else 9.sp,
                                    fontWeight = if (isCenter) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            if (isCenter) {
                                Text(
                                    text = "Icon",
                                    color = MallGoldRim.copy(alpha = 0.85f),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Wheel Progress Dots
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                wheelCategories.forEachIndexed { idx, _ ->
                    val selected = idx == activeIdx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(4.dp)
                            .width(if (selected) 16.dp else 5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) MallGoldGlow else Color.White.copy(alpha = 0.25f))
                    )
                }
            }

            // Items Grid OR Royal "No Data" Mascot State (matching video)
            if (mergedAssets.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AsyncImage(
                            model = R.drawable.img_mall_no_data,
                            contentDescription = "No Data",
                            contentScale = ContentScale.Crop,
                            placeholder = if (isPreview) painterResource(R.drawable.img_mall_no_data) else null,
                            error = if (isPreview) painterResource(R.drawable.img_mall_no_data) else null,
                            modifier = Modifier
                                .size(132.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No Data",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Admin can publish ${activeCategory.label} live anytime.",
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(mergedAssets, key = { it.id.ifBlank { it.assetId } }) { item ->
                        val invEntry = inventory.firstOrNull { it.assetId == item.assetId || it.assetId == item.id }
                        val legacyFrame = if (item.id.startsWith("frame_")) AvatarFrame.safeValueOf(item.id.removePrefix("frame_")) else null
                        val legacyBadge = if (item.id.startsWith("badge_")) ProfileBadge.safeValueOf(item.id.removePrefix("badge_")) else null
                        val legacyTag = if (item.id.startsWith("tag_")) ProfileTag.safeValueOf(item.id.removePrefix("tag_")) else null

                        val isEquipped = when {
                            legacyFrame != null -> profile?.activeFrame == legacyFrame.name
                            legacyBadge != null -> profile?.activeBadge == legacyBadge.name
                            legacyTag != null -> profile?.activeTag == legacyTag.name
                            else -> invEntry?.equipped == true
                        }
                        val isOwned = when {
                            legacyFrame != null -> legacyFrame.isFree || ownedLegacy.contains("frame_${legacyFrame.name}")
                            legacyBadge != null -> legacyBadge.isFree || ownedLegacy.contains("badge_${legacyBadge.name}")
                            legacyTag != null -> legacyTag.isFree || ownedLegacy.contains("tag_${legacyTag.name}")
                            else -> invEntry != null && !invEntry.isExpired()
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MallCardBg,
                            border = BorderStroke(
                                width = if (isEquipped) 2.dp else 1.2.dp,
                                brush = Brush.linearGradient(
                                    if (isEquipped) listOf(StarFireEmerald, MallGoldGlow)
                                    else listOf(MallGoldRim, Color(0xFF7B5B1E), MallGoldRim)
                                )
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { previewAsset = item }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(86.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.radialGradient(
                                                listOf(Color(item.accentHex).copy(alpha = 0.35f), MallNavyDeep)
                                            )
                                        )
                                ) {
                                    if (item.previewUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = item.previewUrl,
                                            contentDescription = item.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(listOf(Color(item.accentHex), VipGoldDeep))
                                                )
                                                .border(2.dp, MallGoldGlow.copy(alpha = 0.7f), CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = if (isEquipped) Icons.Rounded.CheckCircle else categoryIcon(item.safeCategory),
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xCC071226),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                                    ) {
                                        Text(
                                            text = item.safeFormat.label,
                                            fontSize = 8.sp,
                                            color = MallGoldGlow,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.name,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.MonetizationOn,
                                        contentDescription = null,
                                        tint = MallGoldGlow,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (item.isFree || item.price == 0L) "FREE" else formatCompactNumber(item.price),
                                        color = if (isOwned) StarFireEmerald else MallGoldGlow,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = when {
                                        invEntry != null && invEntry.expiresAtMs > 0 -> "Exp: ${formatExpiryDate(invEntry.expiresAtMs)}"
                                        item.validityDays > 0 -> "${item.validityDays} Days"
                                        else -> "Permanent"
                                    },
                                    fontSize = 9.sp,
                                    color = Color.White.copy(alpha = 0.55f),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                VipGoldButton(
                                    text = when {
                                        isEquipped -> "Unequip"
                                        isOwned -> "Use"
                                        else -> "Buy"
                                    },
                                    enabled = !isBusy,
                                    onClick = {
                                        when {
                                            legacyFrame != null -> onSelectFrame(if (isEquipped) AvatarFrame.NONE else legacyFrame)
                                            legacyBadge != null -> onSelectBadge(if (isEquipped) ProfileBadge.NONE else legacyBadge)
                                            legacyTag != null -> onSelectTag(if (isEquipped) ProfileTag.NONE else legacyTag)
                                            invEntry != null && !invEntry.isExpired() -> onToggleEquipInventory(invEntry, !isEquipped)
                                            else -> onPurchaseAsset(item)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    previewAsset?.let { asset ->
        val invEntry = inventory.firstOrNull { it.assetId == asset.assetId || it.assetId == asset.id }
        val legacyFrame = if (asset.id.startsWith("frame_")) AvatarFrame.safeValueOf(asset.id.removePrefix("frame_")) else null
        val legacyBadge = if (asset.id.startsWith("badge_")) ProfileBadge.safeValueOf(asset.id.removePrefix("badge_")) else null
        val legacyTag = if (asset.id.startsWith("tag_")) ProfileTag.safeValueOf(asset.id.removePrefix("tag_")) else null
        val isEquipped = when {
            legacyFrame != null -> profile?.activeFrame == legacyFrame.name
            legacyBadge != null -> profile?.activeBadge == legacyBadge.name
            legacyTag != null -> profile?.activeTag == legacyTag.name
            else -> invEntry?.equipped == true
        }
        val isOwned = when {
            legacyFrame != null -> legacyFrame.isFree || ownedLegacy.contains("frame_${legacyFrame.name}")
            legacyBadge != null -> legacyBadge.isFree || ownedLegacy.contains("badge_${legacyBadge.name}")
            legacyTag != null -> legacyTag.isFree || ownedLegacy.contains("tag_${legacyTag.name}")
            else -> invEntry != null && !invEntry.isExpired()
        }
        AlertDialog(
            onDismissRequest = { previewAsset = null },
            containerColor = MallCardBg,
            title = { Text(asset.name, color = MallGoldGlow, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.radialGradient(listOf(Color(asset.accentHex).copy(alpha = 0.5f), MallNavyDeep)))
                    ) {
                        if (asset.previewUrl.isNotBlank()) {
                            AsyncImage(
                                model = asset.previewUrl,
                                contentDescription = asset.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                categoryIcon(asset.safeCategory),
                                contentDescription = null,
                                tint = MallGoldGlow,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }
                    Text(
                        asset.description.ifBlank { "Premium Royal AS Star Fire item synced with Mall." },
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Category: ${asset.safeCategory.label} • Format: ${asset.safeFormat.label}",
                        color = VipTextMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        "Validity: ${if (asset.validityDays > 0) "${asset.validityDays} Days" else "Permanent"} • Price: ${if (asset.isFree || asset.price == 0L) "FREE" else "${formatCompactNumber(asset.price)} Coins"}",
                        color = VipGoldBright,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                VipGoldButton(
                    text = when {
                        isEquipped -> "Unequip"
                        isOwned -> "Use Now"
                        else -> "Buy Now"
                    },
                    enabled = !isBusy,
                    onClick = {
                        when {
                            legacyFrame != null -> onSelectFrame(if (isEquipped) AvatarFrame.NONE else legacyFrame)
                            legacyBadge != null -> onSelectBadge(if (isEquipped) ProfileBadge.NONE else legacyBadge)
                            legacyTag != null -> onSelectTag(if (isEquipped) ProfileTag.NONE else legacyTag)
                            invEntry != null && !invEntry.isExpired() -> onToggleEquipInventory(invEntry, !isEquipped)
                            else -> onPurchaseAsset(asset)
                        }
                        previewAsset = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { previewAsset = null }) {
                    Text("Close", color = VipGoldBright)
                }
            }
        )
    }
}
