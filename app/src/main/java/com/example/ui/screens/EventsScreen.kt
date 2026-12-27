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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.EventLeaderboardEntry
import com.example.data.EventRewardTier
import com.example.data.FeaturedEvents
import com.example.data.PartyEventInfo
import com.example.data.UserProfile
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.StarFireBg
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireOutline
import com.example.ui.theme.StarFireSurface
import com.example.ui.theme.StarFireSurfaceVariant
import com.example.ui.theme.StarFireTextMuted
import com.example.ui.theme.StarFireTextPrimary
import com.example.ui.theme.StarFireTextSecondary
import com.example.ui.theme.StarFireViolet

private enum class EventTab(val label: String) {
    LEADERBOARD("Leaderboard"),
    RANKING("Ranking"),
    REWARDS("Rewards"),
}

@Composable
fun EventsScreen(
    profile: UserProfile?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedEvent by remember { mutableStateOf(FeaturedEvents.first()) }
    var activeTab by remember { mutableStateOf(EventTab.LEADERBOARD) }

    BackHandler(onBack = onBack)

    val bannerRes = if (selectedEvent.id == "ny_2027") {
        R.drawable.img_event_new_year_2027
    } else {
        R.drawable.img_event_royal_pk_fest
    }

    val userScore = ((profile?.giftsSent ?: 0L) + (profile?.giftsReceived ?: 0L)).coerceAtLeast(0L)

    Box(modifier = modifier.fillMaxSize()) {
        com.example.ui.components.RoyalCastleBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("events_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = StarFireTextPrimary)
            }
            Column {
                Text(
                    text = "Star Fire Events",
                    style = MaterialTheme.typography.headlineSmall,
                    color = StarFireTextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Leaderboard, Ranking & Rewards (Demo Preview)",
                    style = MaterialTheme.typography.bodySmall,
                    color = StarFireTextSecondary
                )
            }
        }

        // Event Selector Pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            items(FeaturedEvents, key = { it.id }) { event ->
                val isSelected = event.id == selectedEvent.id
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) Color(event.primaryHex) else StarFireSurface,
                    border = BorderStroke(1.dp, if (isSelected) Color(event.secondaryHex) else StarFireOutline),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { selectedEvent = event }
                        .testTag("event_chip_${event.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = if (event.id == "ny_2027") Icons.Rounded.AutoAwesome else Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = if (isSelected) Color(event.secondaryHex) else StarFireCoral,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) Color.White else StarFireTextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Hero Banner Card
            item {
                EventHeroBanner(event = selectedEvent, bannerRes = bannerRes)
            }

            // Tabs: Leaderboard | Ranking | Rewards
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(StarFireSurface)
                        .padding(4.dp)
                ) {
                    EventTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) Brush.horizontalGradient(
                                        listOf(Color(selectedEvent.primaryHex), Color(selectedEvent.secondaryHex))
                                    ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable { activeTab = tab }
                                .testTag("event_tab_${tab.name.lowercase()}")
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else StarFireTextSecondary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            when (activeTab) {
                EventTab.LEADERBOARD -> {
                    item {
                        EventTopPodium(entries = selectedEvent.leaderboard.take(3), unit = selectedEvent.scoreUnit)
                    }
                    items(selectedEvent.leaderboard.drop(3), key = { "${selectedEvent.id}_lb_${it.rank}" }) { entry ->
                        EventLeaderboardRow(entry = entry, unit = selectedEvent.scoreUnit)
                    }
                }

                EventTab.RANKING -> {
                    item {
                        UserRankingCard(
                            profile = profile,
                            userScore = userScore,
                            event = selectedEvent
                        )
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = StarFireSurface,
                            border = BorderStroke(1.dp, StarFireOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "How Ranking Works",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarFireTextPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = selectedEvent.rulesSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StarFireTextSecondary
                                )
                            }
                        }
                    }
                    items(selectedEvent.leaderboard, key = { "${selectedEvent.id}_rk_${it.rank}" }) { entry ->
                        RankingTierRow(entry = entry, unit = selectedEvent.scoreUnit)
                    }
                }

                EventTab.REWARDS -> {
                    item {
                        Text(
                            text = "Event Prizes & Exclusive Cosmetics",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarFireTextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    items(selectedEvent.rewards, key = { "${selectedEvent.id}_rw_${it.rankTitle}" }) { reward ->
                        EventRewardCard(reward = reward)
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun EventHeroBanner(event: PartyEventInfo, bannerRes: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(event.primaryHex), Color(event.secondaryHex))))
    ) {
        AsyncImage(
            model = bannerRes,
            contentDescription = event.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.78f))
                    )
                )
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(event.secondaryHex),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
        ) {
            Text(
                text = event.statusBadge,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF1F1200),
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = event.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = event.dateRange,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFFE57F),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EventTopPodium(entries: List<EventLeaderboardEntry>, unit: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.fillMaxWidth()
    ) {
        val ordered = listOfNotNull(entries.getOrNull(1), entries.getOrNull(0), entries.getOrNull(2))
        ordered.forEach { entry ->
            val isFirst = entry.rank == 1
            val medalColor = when (entry.rank) {
                1 -> Color(0xFFF5A600)
                2 -> Color(0xFF90A4AE)
                else -> Color(0xFFCD7F32)
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StarFireSurface,
                border = BorderStroke(if (isFirst) 2.dp else 1.dp, medalColor),
                shadowElevation = if (isFirst) 3.dp else 1.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = if (isFirst) 16.dp else 12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(if (isFirst) 48.dp else 40.dp)
                            .clip(CircleShape)
                            .background(medalColor.copy(alpha = 0.18f))
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = medalColor, modifier = Modifier.size(if (isFirst) 26.dp else 22.dp))
                    }
                    Text("#${entry.rank}", style = MaterialTheme.typography.labelLarge, color = medalColor, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = StarFireTextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("ID: ${entry.userIdCode}", style = MaterialTheme.typography.labelSmall, color = StarFireTextMuted, maxLines = 1)
                    Text(
                        text = "${formatCompactNumber(entry.score)} $unit",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarFireCoral,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun EventLeaderboardRow(entry: EventLeaderboardEntry, unit: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = StarFireSurface,
        border = BorderStroke(0.75.dp, StarFireOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(
                    text = "#${entry.rank}",
                    style = MaterialTheme.typography.titleMedium,
                    color = StarFireViolet,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(34.dp)
                )
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(entry.name, style = MaterialTheme.typography.titleSmall, color = StarFireTextPrimary, fontWeight = FontWeight.Bold)
                        Surface(shape = RoundedCornerShape(6.dp), color = if (entry.isVip) StarFireGold.copy(alpha = 0.2f) else StarFireSurfaceVariant) {
                            Text(
                                entry.badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (entry.isVip) Color(0xFF9C5E00) else StarFireTextSecondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text("ID: ${entry.userIdCode}", style = MaterialTheme.typography.labelSmall, color = StarFireTextMuted)
                }
            }
            Text(
                text = "${formatCompactNumber(entry.score)} $unit",
                style = MaterialTheme.typography.titleSmall,
                color = StarFireCoral,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun UserRankingCard(profile: UserProfile?, userScore: Long, event: PartyEventInfo) {
    val targetPts = 2000L
    val progress = (userScore.toFloat() / targetPts.toFloat()).coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(Color(event.primaryHex), StarFireViolet)))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Your Current Event Rank", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    Text(
                        text = "${profile?.displayName ?: "Star Guest"} · ID ${profile?.displayId ?: "100001"}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Icon(Icons.Rounded.MilitaryTech, contentDescription = null, tint = Color(0xFFFFD166), modifier = Modifier.size(34.dp))
            }
            Text(
                text = "${formatCompactNumber(userScore)} ${event.scoreUnit} · Next Prize Tier: $targetPts ${event.scoreUnit}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFFE57F),
                fontWeight = FontWeight.Bold
            )
            LinearProgressIndicator(
                progress = { progress },
                color = Color(0xFFFFD166),
                trackColor = Color.White.copy(alpha = 0.25f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
    }
}

@Composable
private fun RankingTierRow(entry: EventLeaderboardEntry, unit: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StarFireSurface,
        border = BorderStroke(0.75.dp, StarFireOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = if (entry.rank <= 3) StarFireGold else StarFireTextMuted, modifier = Modifier.size(18.dp))
                Text("Rank #${entry.rank} — ${entry.name}", style = MaterialTheme.typography.bodyMedium, color = StarFireTextPrimary, fontWeight = FontWeight.SemiBold)
            }
            Text(formatCompactNumber(entry.score) + " $unit", style = MaterialTheme.typography.labelMedium, color = StarFireEmerald, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EventRewardCard(reward: EventRewardTier) {
    val accent = Color(reward.accentHex)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StarFireSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = if (reward.rankTitle.contains("#1")) Icons.Rounded.WorkspacePremium else Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(reward.rankTitle, style = MaterialTheme.typography.titleSmall, color = StarFireTextPrimary, fontWeight = FontWeight.ExtraBold)
                Text("${reward.coinsReward} + ${reward.diamondsReward}", style = MaterialTheme.typography.labelMedium, color = StarFireCoral, fontWeight = FontWeight.Bold)
                Text(reward.exclusiveItem, style = MaterialTheme.typography.bodySmall, color = StarFireTextSecondary)
            }
        }
    }
}
