package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AvatarFrame
import com.example.data.ProfileBackgroundCatalog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- Premium Chinese VIP Gold 3D Color Palette ---
val VipObsidianBg = Color(0xFF07050A)
val VipCardDark = Color(0xFF120E09)
val VipCardDarkElevated = Color(0xFF1D160B)
val VipGoldHighlight = Color(0xFFFFF3B0)
val VipGoldBright = Color(0xFFFFD54F)
val VipGoldRoyal = Color(0xFFD4AF37)
val VipGoldDeep = Color(0xFF8C6218)
val VipGoldBorderBrush = Brush.linearGradient(
    listOf(VipGoldHighlight, VipGoldRoyal, VipGoldDeep, VipGoldBright)
)
val VipGoldButtonBrush = Brush.horizontalGradient(
    listOf(Color(0xFFFDE68A), Color(0xFFD4AF37), Color(0xFFB47B1A))
)
val VipObsidianCardBrush = Brush.verticalGradient(
    listOf(Color(0xFF1E170C), Color(0xFF100C07), Color(0xFF0B0805))
)
val VipTextMuted = Color(0xFFCBB682)

fun formatExpiryDate(expiryMs: Long): String {
    if (expiryMs <= 0L) return "Permanent"
    return SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(expiryMs))
}

@Composable
fun VipObsidianBackdrop(
    bgKey: String = "GOLD_IMPERIAL",
    modifier: Modifier = Modifier,
) {
    val bgOption = ProfileBackgroundCatalog.firstOrNull { it.key == bgKey } ?: ProfileBackgroundCatalog.first()
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // User's royal black-and-gold arch fireworks artwork across top zone, fading smoothly into crisp white
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .align(Alignment.TopCenter)
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_royal_gold_arch),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(bgOption.startHex).copy(alpha = 0.16f),
                            0.52f to Color(0xFF0A0603).copy(alpha = 0.10f),
                            0.80f to Color.White.copy(alpha = 0.72f),
                            1.0f to Color.White,
                        )
                    )
            )
        }
    }
}

@Composable
fun VipGoldCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderWidth: Dp = 1.2.dp,
    contentPadding: Dp = 14.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(borderWidth, VipGoldBorderBrush),
        modifier = modifier
            .shadow(6.dp, shape, ambientColor = VipGoldRoyal.copy(alpha = 0.25f), spotColor = VipGoldDeep.copy(alpha = 0.35f))
            .clip(shape)
            .background(VipObsidianCardBrush)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun VipGoldTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    backTestTag: String = "vip_module_back_button",
    trailing: @Composable () -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag(backTestTag)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VipGoldBright)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = VipGoldHighlight,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = VipTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Box(modifier = Modifier.padding(end = 4.dp), contentAlignment = Alignment.CenterEnd) {
            trailing()
        }
    }
}

@Composable
fun VipGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "",
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (enabled) VipGoldButtonBrush else Brush.horizontalGradient(listOf(Color(0xFF3B352C), Color(0xFF28241E))))
            .border(1.dp, if (enabled) VipGoldHighlight.copy(alpha = 0.8f) else Color(0xFF4F4639), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) Color(0xFF1E1200) else Color(0xFF8E826E),
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
fun AnimatedGoldFrameAvatar(
    avatarUrl: String,
    name: String,
    frame: AvatarFrame,
    size: Dp = 88.dp,
    onClick: (() -> Unit)? = null,
    animate: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val ringColors = if (frame == AvatarFrame.NONE) {
        listOf(VipGoldDeep, VipGoldBright, VipGoldRoyal)
    } else {
        frame.colors.map { Color(it) } + VipGoldHighlight
    }

    val angle = if (animate) {
        val infinite = rememberInfiniteTransition(label = "gold_frame_spin")
        val value by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(6500, easing = LinearEasing), RepeatMode.Restart),
            label = "ring_angle"
        )
        value
    } else 0f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size + 18.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(listOf(VipGoldRoyal.copy(alpha = 0.36f), Color.Transparent)),
                    radius = this.size.minDimension * 0.56f
                )
                if (animate) {
                    rotate(degrees = angle) {
                        drawCircle(
                            brush = Brush.sweepGradient(ringColors + ringColors.first()),
                            radius = this.size.minDimension * 0.44f,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5.dp.toPx())
                        )
                    }
                } else {
                    drawCircle(
                        brush = Brush.linearGradient(ringColors + ringColors.first()),
                        radius = this.size.minDimension * 0.44f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
                    )
                }
            }
    ) {
        UserAvatar(
            avatarUrl = avatarUrl,
            name = name,
            size = size,
            frame = frame,
            ringColors = listOf(VipGoldHighlight, VipGoldRoyal, VipGoldDeep),
            ringWidth = 2.5.dp
        )
    }
}

@Composable
fun VipLevelPill(
    label: String,
    accent: Color = VipGoldBright,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.72f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun VipEmptyStateCard(
    emoji: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    VipGoldCard(modifier = modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp)
        ) {
            Text(emoji, fontSize = 36.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = VipTextMuted)
        }
    }
}

/**
 * Exact 5-item Premium Chinese VIP Gold 3D bottom navigation bar:
 * 1. HOME   2. MOMENTS   3. CREATE (+) [Raised large 3D gold button]   4. INBOX [Unread badge]   5. PROFILE
 */
@Composable
fun RivaGoldBottomBar(
    currentTab: com.example.ui.state.MainTab,
    labels: com.example.data.LocalizedLabels,
    unreadInboxCount: Int,
    onSelectTab: (com.example.ui.state.MainTab) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color.White,
        border = BorderStroke(1.2.dp, Color(0xFFE5C467)),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 4.dp, vertical = 6.dp)
        ) {
            RivaNavTabItem(
                selected = currentTab == com.example.ui.state.MainTab.HOME,
                label = labels.home,
                iconRes = R.drawable.ic_star_live,
                badge = 0,
                tag = "nav_home",
                onClick = { onSelectTab(com.example.ui.state.MainTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            RivaNavTabItem(
                selected = currentTab == com.example.ui.state.MainTab.MOMENTS,
                label = labels.moments,
                iconRes = R.drawable.ic_star_explore,
                badge = 0,
                tag = "nav_moments",
                onClick = { onSelectTab(com.example.ui.state.MainTab.MOMENTS) },
                modifier = Modifier.weight(1f)
            )
            // Center Large 3D Royal Gold CREATE (+) Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1.1f).padding(bottom = 2.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(10.dp, CircleShape, ambientColor = VipGoldBright, spotColor = VipGoldRoyal)
                        .clip(CircleShape)
                        .background(VipGoldButtonBrush)
                        .border(2.dp, VipGoldHighlight, CircleShape)
                        .clickable(onClick = onCreateClick)
                        .testTag("nav_create_room")
                ) {
                    Text("+", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color(0xFF1F1200))
                }
            }
            RivaNavTabItem(
                selected = currentTab == com.example.ui.state.MainTab.MESSAGES,
                label = labels.inbox,
                iconRes = R.drawable.ic_star_chat,
                badge = unreadInboxCount,
                tag = "nav_inbox",
                onClick = { onSelectTab(com.example.ui.state.MainTab.MESSAGES) },
                modifier = Modifier.weight(1f)
            )
            RivaNavTabItem(
                selected = currentTab == com.example.ui.state.MainTab.PROFILE,
                label = labels.profile,
                iconRes = R.drawable.ic_star_level,
                badge = 0,
                tag = "nav_profile",
                onClick = { onSelectTab(com.example.ui.state.MainTab.PROFILE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RivaNavTabItem(
    selected: Boolean,
    label: String,
    iconRes: Int,
    badge: Int,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xFFFFF4D1) else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box {
            Image(
                painter = painterResource(iconRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(if (selected) 30.dp else 26.dp)
                    .alpha(if (selected) 1f else 0.82f)
            )
            if (badge > 0) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFF3868),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = if (badge > 99) "99+" else "$badge",
                        fontSize = 8.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (selected) Color(0xFF9A6700) else Color(0xFF475569),
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
