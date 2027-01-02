package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.PartyRoom
import com.example.ui.components.roomCardGradient
import com.example.ui.components.roomThemeDrawableRes

internal data class HomeCountryChipData(
    val code: String,
    val matchName: String,
    val flag: String,
)

internal val HomeQuickCountryChips = listOf(
    HomeCountryChipData("BD", "Bangladesh", "🇧🇩"),
    HomeCountryChipData("IN", "India", "🇮🇳"),
    HomeCountryChipData("PH", "Philippines", "🇵🇭"),
    HomeCountryChipData("PK", "Pakistan", "🇵🇰"),
    HomeCountryChipData("AE", "UAE", "🇦🇪"),
)

private val HexagonBadgeShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    lineTo(w * 0.96f, h * 0.25f)
    lineTo(w * 0.96f, h * 0.75f)
    lineTo(w * 0.5f, h)
    lineTo(w * 0.04f, h * 0.75f)
    lineTo(w * 0.04f, h * 0.25f)
    close()
}

@Composable
internal fun HomeRankedFilterChip(
    label: String,
    flagEmoji: String,
    isPopularChip: Boolean = false,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val bgBrush = when {
        isPopularChip && selected -> Brush.horizontalGradient(listOf(Color(0xFFFFC93C), Color(0xFFFF9800)))
        selected -> Brush.horizontalGradient(listOf(Color(0xFFFFF3C4), Color(0xFFFFD54F)))
        else -> Brush.horizontalGradient(listOf(Color(0xFFFDFEFE), Color(0xFFF1F5F9)))
    }
    val borderColor = when {
        isPopularChip && selected -> Color(0xFFFFE57F)
        selected -> Color(0xFFF5B700)
        else -> Color(0xFFE2E8F0)
    }
    val textColor = if (isPopularChip && selected) Color.White else Color(0xFF1E293B)

    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(if (selected) 1.6.dp else 1.dp, borderColor),
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(50))
            .background(bgBrush)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
        ) {
            Text(flagEmoji, fontSize = 14.sp)
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun HomeRankedRoomCard(
    rank: Int,
    room: PartyRoom,
    onJoin: () -> Unit,
    rankFrames: com.example.data.RoomRankFramesConfig = com.example.data.RoomRankFramesConfig(),
    modifier: Modifier = Modifier,
) {
    val cardBrush = when (rank) {
        1 -> Brush.horizontalGradient(listOf(Color(0xFFFFFBE0), Color(0xFFFFF1AE), Color(0xFFFFE28A)))
        2 -> Brush.horizontalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0), Color(0xFFCBD5E1)))
        3 -> Brush.horizontalGradient(listOf(Color(0xFFFFF1E6), Color(0xFFF2D0B8), Color(0xFFE6B692)))
        else -> Brush.horizontalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC)))
    }
    val borderColor = when (rank) {
        1 -> Color(0xFFF5B700)
        2 -> Color(0xFF94A3B8)
        3 -> Color(0xFFC27B4E)
        else -> Color(0xFFE2E8F0)
    }
    val titleColor = Color(0xFF1F160A)
    val badgeBg = when (rank) {
        1 -> Brush.verticalGradient(listOf(Color(0xFFFFE57F), Color(0xFFF59E0B)))
        2 -> Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFF94A3B8)))
        3 -> Brush.verticalGradient(listOf(Color(0xFFF5CBA7), Color(0xFFB87333)))
        else -> Brush.verticalGradient(listOf(Color(0xFF7C3AED), Color(0xFF4C1D95)))
    }
    val badgeTextColor = if (rank <= 3) Color(0xFF2B1800) else Color.White

    val tagText = when {
        room.announcement.isNotBlank() -> room.announcement
        room.isOfficial -> "OFFICIAL"
        rank == 2 -> "hot"
        room.category.isNotBlank() -> room.category
        else -> room.hostName
    }
    val tagBg = when {
        rank == 1 -> Color(0xFFFFC107).copy(alpha = 0.72f)
        rank == 2 -> Color(0xFF7C4DFF).copy(alpha = 0.78f)
        rank == 3 -> Color(0xFFD97706).copy(alpha = 0.75f)
        else -> Color(0xFF6D28D9).copy(alpha = 0.68f)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(if (rank <= 2) 2.dp else 1.2.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cardBrush)
            .clickable(onClick = onJoin)
            .testTag("home_room_${room.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            // Left Room Square Artwork + Overlapping Rank Hexagon Badge
            Box(modifier = Modifier.size(78.dp)) {
                val themeRes = roomThemeDrawableRes(room.themeKey)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 2.dp, top = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(roomCardGradient(room.themeKey))
                        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                ) {
                    when {
                        room.hostAvatarUrl.isNotBlank() -> {
                            AsyncImage(
                                model = room.hostAvatarUrl,
                                contentDescription = room.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        themeRes != null -> {
                            com.example.ui.components.LocalDrawableImage(
                                resId = themeRes,
                                contentDescription = room.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> Text("🎙️", fontSize = 30.sp)
                    }
                    if (room.privacy == "PASSWORD" || room.privacy == "PRIVATE") {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(3.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = Color(0xFFFFE57F),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                if (rank in 1..3) {
                    RoomRankFrameOverlay(
                        rank = rank,
                        customFrames = rankFrames,
                        size = 86.dp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // Rank Number Hexagon Badge (1, 2, 3...)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .offset(x = (-3).dp, y = (-3).dp)
                        .clip(HexagonBadgeShape)
                        .background(badgeBg)
                        .border(1.dp, Color.White.copy(alpha = 0.85f), HexagonBadgeShape)
                ) {
                    Text(
                        text = "$rank",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = badgeTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Middle: Flag + Title + Tagline/Hot Pill
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(room.countryFlag.ifBlank { "🌍" }, fontSize = 16.sp)
                    Text(
                        text = room.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(tagBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tagText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (room.hostName.isNotBlank()) {
                    Text(
                        text = "Host: ${room.hostName}",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right Column: Diamond Score Pill (top) & Online Listeners Pill (bottom)
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.height(74.dp)
            ) {
                // Top-right pink diamond score pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.08f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("💎", fontSize = 11.sp)
                        Text(
                            text = formatCompactMetric(room.totalGiftValue),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569)
                        )
                    }
                }

                // Bottom-right online users count pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.10f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = "Listeners",
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${room.activeCount}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF334155)
                        )
                    }
                }
            }
        }
    }
}

private fun formatCompactMetric(value: Long): String = when {
    value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
    value >= 1_000L -> String.format("%.1fK", value / 1_000.0)
    else -> value.toString()
}
