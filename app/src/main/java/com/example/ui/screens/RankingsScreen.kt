package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserProfile
import com.example.ui.components.LevelBadge
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatCompactNumber
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireBg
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

import com.example.ui.components.GoldenCrownGraphic
import com.example.ui.components.RoyalCastleBackdrop

private enum class RankBoard(val label: String, val unit: String) {
    WEALTH("Wealth", "coins"),
    CHARM("Charm", "XP"),
    CP("CP", "gifts"),
    FAMILY("Family", "rooms"),
}

@Composable
fun RankingsScreen(
    leaderboardState: UiState<List<UserProfile>>,
    currentUserId: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var activeBoard by remember { mutableStateOf(RankBoard.WEALTH) }

    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    Box(modifier = modifier.fillMaxSize()) {
        RoyalCastleBackdrop()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ranks_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = StarFireTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Column {
                    Text(
                        text = stringResource(id = R.string.ranks_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = StarFireTextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = stringResource(id = R.string.ranks_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = StarFireTextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(StarFireSurface)
                    .padding(4.dp)
            ) {
                RankBoard.entries.forEach { board ->
                    val selected = activeBoard == board
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) Brush.horizontalGradient(listOf(StarFireCoral, StarFireFlame))
                                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .clickable { activeBoard = board }
                            .testTag("rank_tab_${board.name.lowercase()}")
                    ) {
                        Text(
                            text = board.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else StarFireTextSecondary
                        )
                    }
                }
            }
        }

        when (leaderboardState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = StarFireCoral)
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(leaderboardState.message, color = StarFireTextPrimary, style = MaterialTheme.typography.bodyMedium)
                }
            }
            is UiState.Success -> {
                val sorted = remember(leaderboardState.data, activeBoard) {
                    when (activeBoard) {
                        RankBoard.WEALTH -> leaderboardState.data.sortedByDescending { it.coins }
                        RankBoard.CHARM -> leaderboardState.data.sortedByDescending { it.xp }
                        RankBoard.CP -> leaderboardState.data.sortedByDescending { it.giftsSent + it.giftsReceived }
                        RankBoard.FAMILY -> leaderboardState.data.sortedByDescending { it.roomsHosted }
                    }
                }
                fun scoreOf(p: UserProfile): Long = when (activeBoard) {
                    RankBoard.WEALTH -> p.coins
                    RankBoard.CHARM -> p.xp
                    RankBoard.CP -> p.giftsSent + p.giftsReceived
                    RankBoard.FAMILY -> p.roomsHosted
                }

                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (sorted.isNotEmpty()) {
                        item {
                            TopPodiumSection(
                                topThree = sorted.take(3),
                                scoreOf = ::scoreOf,
                                unit = activeBoard.unit
                            )
                        }
                    }

                    val rest = sorted.drop(3)
                    itemsIndexed(rest, key = { idx, p -> p.userId.ifBlank { p.id.ifBlank { "rank_$idx" } } }) { idx, user ->
                        RankRowCard(
                            rank = idx + 4,
                            profile = user,
                            score = scoreOf(user),
                            unit = activeBoard.unit,
                            isMe = user.userId == currentUserId
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun TopPodiumSection(
    topThree: List<UserProfile>,
    scoreOf: (UserProfile) -> Long,
    unit: String,
) {
    val first = topThree.getOrNull(0)
    val second = topThree.getOrNull(1)
    val third = topThree.getOrNull(2)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(24.dp), ambientColor = StarFireViolet.copy(alpha = 0.16f), spotColor = StarFireCoral.copy(alpha = 0.16f))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(StarFireViolet, StarFireCoral, StarFireFlame)
                )
            )
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 22.dp)
        ) {
            if (second != null) {
                PodiumSpot(rank = 2, profile = second, score = scoreOf(second), unit = unit, accent = Color(0xFFE2E8F0), avatarSize = 58.dp, modifier = Modifier.weight(1f))
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (first != null) {
                PodiumSpot(rank = 1, profile = first, score = scoreOf(first), unit = unit, accent = Color(0xFFFFD166), avatarSize = 76.dp, modifier = Modifier.weight(1.15f))
            }

            if (third != null) {
                PodiumSpot(rank = 3, profile = third, score = scoreOf(third), unit = unit, accent = Color(0xFFFFB58A), avatarSize = 58.dp, modifier = Modifier.weight(1f))
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PodiumSpot(
    rank: Int,
    profile: UserProfile,
    score: Long,
    unit: String,
    accent: Color,
    avatarSize: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(horizontal = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.WorkspacePremium,
            contentDescription = "Rank $rank",
            tint = accent,
            modifier = Modifier.size(if (rank == 1) 28.dp else 22.dp)
        )
        UserAvatar(
            avatarUrl = profile.avatarUrl,
            name = profile.displayName,
            size = avatarSize,
            ringColors = listOf(accent, Color.White),
            ringWidth = if (rank == 1) 3.dp else 2.dp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = profile.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.22f)
        ) {
            Text(
                text = "${formatCompactNumber(score)} $unit",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun RankRowCard(
    rank: Int,
    profile: UserProfile,
    score: Long,
    unit: String,
    isMe: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isMe) StarFireSurfaceVariant else StarFireSurface,
        border = BorderStroke(1.dp, if (isMe) StarFireCoral else StarFireOutline),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (isMe) StarFireCoral else StarFireTextMuted,
                modifier = Modifier.width(34.dp)
            )
            UserAvatar(
                avatarUrl = profile.avatarUrl,
                name = profile.displayName,
                size = 44.dp,
                frame = profile.safeFrame
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isMe) "${profile.displayName} (You)" else profile.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = StarFireTextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    LevelBadge(level = profile.safeLevel)
                }
                Text(
                    text = "Rooms hosted: ${profile.roomsHosted}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StarFireTextMuted
                )
            }
            Text(
                text = "${formatCompactNumber(score)} $unit",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFFFE57F),
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
