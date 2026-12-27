package com.example.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AvatarFrame
import com.example.data.ProfileTag
import com.example.data.RoomThemeKey
import com.example.ui.state.MainTab
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireCyan
import com.example.ui.theme.StarFireDivider
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireGoldSoft
import com.example.ui.theme.StarFireSurface
import com.example.ui.theme.StarFireTextMuted
import com.example.ui.theme.StarFireTextPrimary
import com.example.ui.theme.StarFireViolet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object LocalDrawableCache {
    private val cache = LruCache<Int, ImageBitmap>(36)
    fun get(resId: Int): ImageBitmap? = cache.get(resId)
    fun put(resId: Int, bitmap: ImageBitmap) { cache.put(resId, bitmap) }
}

/**
 * Decodes bundled res/drawable-nodpi images asynchronously on Dispatchers.IO with an in-memory cache,
 * avoiding both main-thread bitmap stalls and premature Coil/OkHttp initialization on cold startup.
 */
@Composable
fun LocalDrawableImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = LocalDrawableCache.get(resId), key1 = resId) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                try {
                    BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()?.also {
                        LocalDrawableCache.put(resId, it)
                    }
                } catch (_: Throwable) {
                    null
                }
            }
        }
    }
    val ready = bitmap
    if (ready != null) {
        Image(
            bitmap = ready,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier)
    }
}

/**
 * Lightweight Royal Midnight Purple & Gold fantasy backdrop with subtle castle towers
 * and golden starlight glow drawn via Canvas (zero bitmap decode, instant Frame 0).
 */
@Composable
fun RoyalCastleBackdrop(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1F0D4A), Color(0xFF120830), Color(0xFF0A041C))
                )
            )
    ) {
        // Radiant top-center royal purple/gold aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55A855F7), Color(0x00000000)),
                center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.14f),
                radius = size.maxDimension * 0.45f
            ),
            radius = size.maxDimension * 0.45f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.14f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x33FFC107), Color(0x00000000)),
                center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.08f),
                radius = size.minDimension * 0.55f
            ),
            radius = size.minDimension * 0.55f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.08f)
        )
        // Subtle stylized castle skyline silhouettes along upper horizon
        val horizonY = size.height * 0.25f
        val spireColor = Color(0xFF2B125E).copy(alpha = 0.55f)
        val towerPositions = listOf(0.06f, 0.15f, 0.26f, 0.74f, 0.85f, 0.94f)
        towerPositions.forEachIndexed { idx, xFrac ->
            val tw = size.width * (if (idx == 1 || idx == 4) 0.085f else 0.06f)
            val th = size.height * (if (idx == 1 || idx == 4) 0.13f else 0.085f)
            val left = size.width * xFrac - tw / 2f
            drawRect(
                color = spireColor,
                topLeft = androidx.compose.ui.geometry.Offset(left, horizonY - th),
                size = androidx.compose.ui.geometry.Size(tw, th + 24f)
            )
            val roof = androidx.compose.ui.graphics.Path().apply {
                moveTo(left - tw * 0.15f, horizonY - th)
                lineTo(left + tw / 2f, horizonY - th - tw * 0.85f)
                lineTo(left + tw * 1.15f, horizonY - th)
                close()
            }
            drawPath(roof, color = spireColor)
        }
        // Subtle golden stardust sparkles
        val stars = listOf(
            0.12f to 0.08f, 0.24f to 0.14f, 0.36f to 0.06f, 0.64f to 0.09f,
            0.78f to 0.05f, 0.89f to 0.15f, 0.18f to 0.38f, 0.86f to 0.42f,
            0.09f to 0.68f, 0.92f to 0.74f
        )
        stars.forEachIndexed { idx, (xf, yf) ->
            drawCircle(
                color = if (idx % 2 == 0) Color(0xAAFFE57F) else Color(0x88E040FB),
                radius = if (idx % 3 == 0) 3.2f else 2f,
                center = androidx.compose.ui.geometry.Offset(size.width * xf, size.height * yf)
            )
        }
    }
}

/**
 * Maps photo-based FREE room background themes (from user attachments) to lightweight drawables.
 * Loaded lazily via LocalDrawableImage / Coil so startup stays instant.
 */
fun roomThemeDrawableRes(themeKey: String): Int? = when (RoomThemeKey.safeValueOf(themeKey)) {
    RoomThemeKey.LION_KING -> R.drawable.img_theme_lion_king
    RoomThemeKey.ROYAL_QUEEN -> R.drawable.img_theme_royal_queen
    RoomThemeKey.GOLDEN_KING -> R.drawable.img_theme_golden_king
    RoomThemeKey.ROYAL_CAPE -> R.drawable.img_theme_royal_cape
    RoomThemeKey.DRIVE_VIBE -> R.drawable.img_theme_drive_vibe
    else -> null
}

/**
 * Clean multi-stop silk aurora gradients for cards & non-photo stage backdrops.
 */
fun roomCardGradient(themeKey: String): Brush = when (RoomThemeKey.safeValueOf(themeKey)) {
    RoomThemeKey.LION_KING -> Brush.linearGradient(listOf(Color(0xFFB71C1C), Color(0xFFFF3868), Color(0xFFF5A600)))
    RoomThemeKey.ROYAL_QUEEN -> Brush.linearGradient(listOf(Color(0xFF4A148C), Color(0xFFAB47BC), Color(0xFFF5A600)))
    RoomThemeKey.GOLDEN_KING -> Brush.linearGradient(listOf(Color(0xFF3E2723), Color(0xFFB8860B), Color(0xFFFFD166)))
    RoomThemeKey.ROYAL_CAPE -> Brush.linearGradient(listOf(Color(0xFF2B1055), Color(0xFFC2185B), Color(0xFFF5A600)))
    RoomThemeKey.DRIVE_VIBE -> Brush.linearGradient(listOf(Color(0xFF1A2980), Color(0xFF26D0CE)))
    RoomThemeKey.FESTIVAL -> Brush.linearGradient(listOf(Color(0xFFFF3868), Color(0xFFFF7A30), Color(0xFFFFB703)))
    RoomThemeKey.MUSIC -> Brush.linearGradient(listOf(Color(0xFF7B4DFF), Color(0xFFFF3868), Color(0xFFFF8FAB)))
    RoomThemeKey.LUDO -> Brush.linearGradient(listOf(Color(0xFF00B4D8), Color(0xFF4361EE), Color(0xFF7B4DFF)))
    RoomThemeKey.ROYAL -> Brush.linearGradient(listOf(Color(0xFF481C8C), Color(0xFF9B2C99), Color(0xFFF5A600)))
    RoomThemeKey.EMERALD_PALACE -> Brush.linearGradient(listOf(Color(0xFF004D40), Color(0xFF00C853), Color(0xFFFFD600)))
    RoomThemeKey.NEON_GALAXY -> Brush.linearGradient(listOf(Color(0xFF0F0C29), Color(0xFF7B4DFF), Color(0xFF00E5FF)))
    RoomThemeKey.DIAMOND_STAGE -> Brush.linearGradient(listOf(Color(0xFF141E30), Color(0xFF243B55), Color(0xFF80D8FF)))
}

fun roomStageGradient(themeKey: String): Brush = when (RoomThemeKey.safeValueOf(themeKey)) {
    RoomThemeKey.LION_KING -> Brush.verticalGradient(listOf(Color(0xFF5C0D12), Color(0xFF2A0C18), Color(0xFF140919)))
    RoomThemeKey.ROYAL_QUEEN -> Brush.verticalGradient(listOf(Color(0xFF3E1263), Color(0xFF230C3B), Color(0xFF120822)))
    RoomThemeKey.GOLDEN_KING -> Brush.verticalGradient(listOf(Color(0xFF3B2806), Color(0xFF20160A), Color(0xFF120C14)))
    RoomThemeKey.ROYAL_CAPE -> Brush.verticalGradient(listOf(Color(0xFF3D0C26), Color(0xFF1F0C2E), Color(0xFF10081F)))
    RoomThemeKey.DRIVE_VIBE -> Brush.verticalGradient(listOf(Color(0xFF102A43), Color(0xFF162447), Color(0xFF0C1226)))
    RoomThemeKey.FESTIVAL -> Brush.verticalGradient(listOf(Color(0xFF4A1341), Color(0xFF28123D), Color(0xFF150E2B)))
    RoomThemeKey.MUSIC -> Brush.verticalGradient(listOf(Color(0xFF3E185C), Color(0xFF251442), Color(0xFF120C29)))
    RoomThemeKey.LUDO -> Brush.verticalGradient(listOf(Color(0xFF0B355C), Color(0xFF15224D), Color(0xFF0E112E)))
    RoomThemeKey.ROYAL -> Brush.verticalGradient(listOf(Color(0xFF3D240E), Color(0xFF2B1740), Color(0xFF150D29)))
    RoomThemeKey.EMERALD_PALACE -> Brush.verticalGradient(listOf(Color(0xFF004D40), Color(0xFF042925), Color(0xFF07161B)))
    RoomThemeKey.NEON_GALAXY -> Brush.verticalGradient(listOf(Color(0xFF1A0E4F), Color(0xFF100D33), Color(0xFF07091C)))
    RoomThemeKey.DIAMOND_STAGE -> Brush.verticalGradient(listOf(Color(0xFF0D324D), Color(0xFF162040), Color(0xFF0A0F24)))
}

@Composable
fun VipStatusBadge(vipLevel: Long, svipLevel: Long, modifier: Modifier = Modifier) {
    if (svipLevel <= 0L && vipLevel <= 0L) return
    val isSvip = svipLevel > 0L
    val label = if (isSvip) "SVIP $svipLevel" else "VIP $vipLevel"
    val brush = if (isSvip) {
        Brush.horizontalGradient(listOf(Color(0xFF004D40), Color(0xFF00C853), Color(0xFFFFD166)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFF5A600), Color(0xFFFF3868)))
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(brush)
            .border(0.75.dp, Color(0xFFFFE57F), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
fun ProfileTagChip(tag: ProfileTag, modifier: Modifier = Modifier) {
    if (tag == ProfileTag.NONE) return
    if (roleTagDrawableRes(tag.name) != null) {
        RoleTagArtwork(tagKey = tag.name, height = 22.dp, modifier = modifier)
        return
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(tag.bgColorHex))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = tag.label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
fun UserAvatar(
    avatarUrl: String,
    name: String,
    size: Dp = 44.dp,
    frame: AvatarFrame = AvatarFrame.FLAME,
    ringColors: List<Color>? = null,
    ringWidth: Dp = 2.5.dp,
    modifier: Modifier = Modifier,
) {
    val resolvedColors = ringColors ?: frame.colors.map { Color(it) }
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "SF" }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = ringWidth,
                brush = Brush.linearGradient(resolvedColors),
                shape = CircleShape
            )
            .padding(ringWidth + 1.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(listOf(StarFireViolet, StarFireCoral))
            )
    ) {
        if (avatarUrl.isNotBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = "$name avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                style = if (size >= 56.dp) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CoinPillBadge(
    coins: Long,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = StarFireGoldSoft,
        border = BorderStroke(1.dp, StarFireGold.copy(alpha = 0.55f)),
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "Star Coins",
                tint = StarFireGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = formatCompactNumber(coins),
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFFE57F),
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LevelBadge(level: Int, modifier: Modifier = Modifier) {
    val badgeBrush = when {
        level >= 20 -> Brush.horizontalGradient(listOf(Color(0xFFF5A600), Color(0xFFFF7A30)))
        level >= 10 -> Brush.horizontalGradient(listOf(StarFireViolet, StarFireCoral))
        else -> Brush.horizontalGradient(listOf(StarFireCyan, StarFireViolet))
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(badgeBrush)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = "LV.$level",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
fun LiveSoundBars(
    color: Color = Color.White,
    barHeight: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = modifier.height(barHeight)
    ) {
        Box(Modifier.width(2.5.dp).height(barHeight * 0.55f).clip(RoundedCornerShape(2.dp)).background(color))
        Box(Modifier.width(2.5.dp).height(barHeight * 0.95f).clip(RoundedCornerShape(2.dp)).background(color))
        Box(Modifier.width(2.5.dp).height(barHeight * 0.72f).clip(RoundedCornerShape(2.dp)).background(color))
    }
}

/**
 * AS Star Fire 5-tab bottom navigation bar matching the reference design:
 * Home | Audio | Game | Messages (with red unread badge) | Profile
 */
@Composable
fun StarFireBottomBar(
    currentTab: MainTab,
    unreadMessagesCount: Int = 0,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color(0xFF140933),
        shadowElevation = 0.dp,
        border = BorderStroke(1.2.dp, StarFireGold.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTabItem(
                selected = currentTab == MainTab.HOME,
                label = "Home",
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                tag = "tab_home",
                badgeCount = 0,
                onClick = { onSelectTab(MainTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            BottomTabItem(
                selected = currentTab == MainTab.AUDIO,
                label = "Audio",
                selectedIcon = Icons.Rounded.Headphones,
                unselectedIcon = Icons.Outlined.Headphones,
                tag = "tab_audio",
                badgeCount = 0,
                onClick = { onSelectTab(MainTab.AUDIO) },
                modifier = Modifier.weight(1f)
            )
            BottomTabItem(
                selected = currentTab == MainTab.GAME,
                label = "Game",
                selectedIcon = Icons.Rounded.SportsEsports,
                unselectedIcon = Icons.Outlined.SportsEsports,
                tag = "tab_game",
                badgeCount = 0,
                onClick = { onSelectTab(MainTab.GAME) },
                modifier = Modifier.weight(1f)
            )
            BottomTabItem(
                selected = currentTab == MainTab.MESSAGES,
                label = "Messages",
                selectedIcon = Icons.Rounded.Email,
                unselectedIcon = Icons.Outlined.Email,
                tag = "tab_messages",
                badgeCount = unreadMessagesCount,
                onClick = { onSelectTab(MainTab.MESSAGES) },
                modifier = Modifier.weight(1f)
            )
            BottomTabItem(
                selected = currentTab == MainTab.PROFILE,
                label = "Profile",
                selectedIcon = Icons.Rounded.Person,
                unselectedIcon = Icons.Outlined.Person,
                tag = "tab_profile",
                badgeCount = 0,
                onClick = { onSelectTab(MainTab.PROFILE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomTabItem(
    selected: Boolean,
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    tag: String,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) Brush.verticalGradient(
                    listOf(StarFireGold.copy(alpha = 0.22f), Color.Transparent)
                ) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = if (selected) StarFireGold else Color(0xFFD5C8F5),
                modifier = Modifier.size(24.dp)
            )
            if (badgeCount > 0) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(x = 8.dp, y = (-4).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF1744))
                        .border(1.dp, Color(0xFF140933), CircleShape)
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = androidx.compose.ui.unit.TextUnit(9f, androidx.compose.ui.unit.TextUnitType.Sp),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (selected) StarFireGold else Color(0xFFD5C8F5),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Ornate Golden Crown Vector drawn on Canvas for VIP/Profile/Winged Emblem visuals.
 */
@Composable
fun GoldenCrownGraphic(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(Color(0xFFFFF3C4), Color(0xFFFFC107), Color(0xFFFF8F00)),
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val crownPath = Path().apply {
            moveTo(w * 0.1f, h * 0.85f)
            lineTo(w * 0.05f, h * 0.25f)
            lineTo(w * 0.3f, h * 0.52f)
            lineTo(w * 0.5f, h * 0.08f)
            lineTo(w * 0.7f, h * 0.52f)
            lineTo(w * 0.95f, h * 0.25f)
            lineTo(w * 0.9f, h * 0.85f)
            close()
        }
        drawPath(
            path = crownPath,
            brush = Brush.verticalGradient(colors)
        )
        drawPath(
            path = crownPath,
            color = Color(0xFF7A4500),
            style = Stroke(width = (w * 0.04f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
        )
        // Crown jewels
        drawCircle(Color(0xFFFF1744), radius = w * 0.065f, center = Offset(w * 0.5f, h * 0.6f))
        drawCircle(Color(0xFF00E5FF), radius = w * 0.045f, center = Offset(w * 0.28f, h * 0.66f))
        drawCircle(Color(0xFF00E5FF), radius = w * 0.045f, center = Offset(w * 0.72f, h * 0.66f))
        drawRoundRect(
            brush = Brush.horizontalGradient(colors),
            topLeft = Offset(w * 0.08f, h * 0.8f),
            size = Size(w * 0.84f, h * 0.16f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

/**
 * Radiant Golden Winged Shield Emblem matching the AS Star Fire hero logo in the screenshot.
 */
@Composable
fun RoyalWingedEmblem(
    title: String = "AS",
    subtitle: String = "Star Fire",
    wingColors: List<Color> = listOf(Color(0xFFFFE57F), Color(0xFFFFC107), Color(0xFFFF6F00)),
    medallionColors: List<Color> = listOf(Color(0xFF4A148C), Color(0xFF1A0E3F)),
    modifier: Modifier = Modifier,
) {
    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.54f
            // Left wings (3 layered feathers)
            listOf(0.18f to 0.02f, 0.34f to 0.09f, 0.52f to 0.16f).forEachIndexed { idx, (topFrac, xStart) ->
                val feather = Path().apply {
                    moveTo(cx - w * 0.14f, cy - h * 0.06f + idx * h * 0.09f)
                    quadraticTo(w * (xStart + 0.12f), h * topFrac, w * xStart, h * (topFrac + 0.12f))
                    quadraticTo(w * (xStart + 0.10f), cy + idx * h * 0.08f, cx - w * 0.14f, cy + h * 0.09f + idx * h * 0.06f)
                    close()
                }
                drawPath(feather, Brush.horizontalGradient(wingColors))
            }
            // Right wings (mirrored)
            listOf(0.18f to 0.98f, 0.34f to 0.91f, 0.52f to 0.84f).forEachIndexed { idx, (topFrac, xEnd) ->
                val feather = Path().apply {
                    moveTo(cx + w * 0.14f, cy - h * 0.06f + idx * h * 0.09f)
                    quadraticTo(w * (xEnd - 0.12f), h * topFrac, w * xEnd, h * (topFrac + 0.12f))
                    quadraticTo(w * (xEnd - 0.10f), cy + idx * h * 0.08f, cx + w * 0.14f, cy + h * 0.09f + idx * h * 0.06f)
                    close()
                }
                drawPath(feather, Brush.horizontalGradient(wingColors.reversed()))
            }
            // Center medallion circle with radiant gold ring
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(wingColors.first().copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = h * 0.5f
                ),
                radius = h * 0.5f,
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.verticalGradient(medallionColors),
                radius = h * 0.34f,
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.linearGradient(wingColors),
                radius = h * 0.34f,
                center = Offset(cx, cy),
                style = Stroke(width = (h * 0.045f).coerceAtLeast(3f))
            )
        }
        GoldenCrownGraphic(
            colors = wingColors,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(width = 44.dp, height = 28.dp)
                .offset(y = (-2).dp)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = 6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = wingColors.first(),
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Animated segmented purple/magenta equalizer waveform bar with centered glowing music note,
 * matching the bottom strip of the Audio Room screen in the reference image.
 */
@Composable
fun AudioEqualizerStrip(
    modifier: Modifier = Modifier,
) {
    val phase = 1.15f
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val barCount = 26
            val gap = 4.dp.toPx()
            val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(3f)
            val segH = 3.5.dp.toPx()
            val segGap = 2.dp.toPx()
            val maxSegs = ((size.height) / (segH + segGap)).toInt().coerceAtLeast(2)
            for (i in 0 until barCount) {
                val wave = kotlin.math.abs(kotlin.math.sin(phase + i * 0.48f))
                val edgeBoost = if (i < 3 || i >= barCount - 3) 0.45f else 1f
                val activeSegs = ((0.22f + wave * 0.78f * edgeBoost) * maxSegs).toInt().coerceIn(1, maxSegs)
                val x = i * (barW + gap)
                for (s in 0 until activeSegs) {
                    val y = size.height - (s + 1) * segH - s * segGap
                    val t = s.toFloat() / maxSegs.toFloat()
                    val color = when {
                        t > 0.7f -> Color(0xFFF3E5F5)
                        t > 0.4f -> Color(0xFFE040FB)
                        else -> Color(0xFF7B1FA2)
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x, y),
                        size = Size(barW, segH),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }
            }
        }
        // Radiant centered music note glow
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFFE040FB).copy(alpha = 0.85f), Color(0xFF7B1FA2).copy(alpha = 0.4f), Color.Transparent)
                    )
                )
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

/**
 * Shiny stacked gold coins with floating glowing cyan diamond drawn on Canvas
 * matching the My Wallet hero card in the reference image.
 */
@Composable
fun CoinStackGraphic(
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Ambient golden glow behind stacks
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x66FFC107), Color(0x22E040FB), Color.Transparent),
                center = Offset(w * 0.56f, h * 0.56f),
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.56f, h * 0.56f)
        )

        fun drawCoinStack(cx: Float, bottomY: Float, count: Int, rx: Float, ry: Float, stepY: Float) {
            val rimBrush = Brush.horizontalGradient(
                listOf(Color(0xFFB45309), Color(0xFFFFCA28), Color(0xFFF57F17))
            )
            val faceBrush = Brush.verticalGradient(
                listOf(Color(0xFFFFF8E1), Color(0xFFFFD54F), Color(0xFFFFA000))
            )
            for (i in 0 until count) {
                val cy = bottomY - i * stepY
                drawOval(
                    brush = rimBrush,
                    topLeft = Offset(cx - rx, cy - ry + stepY * 0.15f),
                    size = Size(rx * 2f, ry * 2f)
                )
                drawOval(
                    brush = faceBrush,
                    topLeft = Offset(cx - rx, cy - ry - stepY * 0.28f),
                    size = Size(rx * 2f, ry * 2f)
                )
                drawOval(
                    color = Color(0xFF9A5B00).copy(alpha = 0.55f),
                    topLeft = Offset(cx - rx * 0.72f, cy - ry * 0.72f - stepY * 0.28f),
                    size = Size(rx * 1.44f, ry * 1.44f),
                    style = Stroke(width = 1.4f)
                )
            }
        }

        // Back tall stack
        drawCoinStack(cx = w * 0.76f, bottomY = h * 0.80f, count = 6, rx = w * 0.19f, ry = h * 0.085f, stepY = h * 0.088f)
        // Middle stack
        drawCoinStack(cx = w * 0.50f, bottomY = h * 0.84f, count = 4, rx = w * 0.19f, ry = h * 0.085f, stepY = h * 0.088f)
        // Front short stack
        drawCoinStack(cx = w * 0.28f, bottomY = h * 0.88f, count = 2, rx = w * 0.18f, ry = h * 0.08f, stepY = h * 0.082f)

        // Floating glowing cyan diamond top-left
        val dCx = w * 0.26f
        val dCy = h * 0.34f
        val dw = w * 0.22f
        val dh = h * 0.24f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x8840C4FF), Color.Transparent),
                center = Offset(dCx, dCy),
                radius = dw * 1.25f
            ),
            radius = dw * 1.25f,
            center = Offset(dCx, dCy)
        )
        val diamondPath = Path().apply {
            moveTo(dCx - dw * 0.5f, dCy - dh * 0.18f)
            lineTo(dCx - dw * 0.28f, dCy - dh * 0.5f)
            lineTo(dCx + dw * 0.28f, dCy - dh * 0.5f)
            lineTo(dCx + dw * 0.5f, dCy - dh * 0.18f)
            lineTo(dCx, dCy + dh * 0.55f)
            close()
        }
        drawPath(
            path = diamondPath,
            brush = Brush.linearGradient(
                listOf(Color(0xFFE0F7FA), Color(0xFF40C4FF), Color(0xFF2962FF))
            )
        )
        drawPath(
            path = diamondPath,
            color = Color.White.copy(alpha = 0.85f),
            style = Stroke(width = 1.6f)
        )
    }
}

/**
 * Radiant glowing concentric stage pedestal drawn on Canvas for VIP and SVIP showcase cards.
 */
@Composable
fun RoyalPedestalBackground(
    auraColor: Color,
    ringColors: List<Color>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Upper radial spotlight behind winged emblem
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = 0.55f), auraColor.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(cx, h * 0.34f),
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = Offset(cx, h * 0.34f)
        )

        // Concentric glowing pedestal discs at bottom
        val baseY = h * 0.82f
        val tiers = listOf(
            Triple(w * 0.44f, h * 0.15f, 0.35f),
            Triple(w * 0.36f, h * 0.12f, 0.55f),
            Triple(w * 0.28f, h * 0.09f, 0.8f),
        )
        tiers.forEachIndexed { idx, (rx, ry, alpha) ->
            val topY = baseY - idx * h * 0.045f
            drawOval(
                brush = Brush.horizontalGradient(ringColors.map { it.copy(alpha = alpha) }),
                topLeft = Offset(cx - rx, topY - ry),
                size = Size(rx * 2f, ry * 2f)
            )
            drawOval(
                color = Color.White.copy(alpha = alpha * 0.65f),
                topLeft = Offset(cx - rx, topY - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 2f)
            )
        }

        // Subtle stardust sparkles
        listOf(
            0.14f to 0.22f, 0.24f to 0.50f, 0.82f to 0.26f, 0.76f to 0.52f,
            0.12f to 0.68f, 0.88f to 0.64f, 0.34f to 0.14f, 0.68f to 0.16f
        ).forEachIndexed { idx, (xf, yf) ->
            drawCircle(
                color = if (idx % 2 == 0) Color.White.copy(alpha = 0.85f) else auraColor.copy(alpha = 0.9f),
                radius = if (idx % 3 == 0) 3.2f else 2f,
                center = Offset(w * xf, h * yf)
            )
        }
    }
}

/**
 * Reusable royal purple soundwave pill button shown on each Audio Room row.
 */
@Composable
fun SoundwaveJoinPill(
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF7B4DFF), Color(0xFFD500F9))))
            .border(1.dp, Color(0xFFFFE57F).copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        LiveSoundBars(color = Color.White, barHeight = 16.dp)
    }
}

fun formatCompactNumber(value: Long): String = when {
    value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
    value >= 10_000L -> String.format("%.1fK", value / 1_000.0)
    else -> value.toString()
}

