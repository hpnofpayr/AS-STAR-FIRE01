package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.ui.components.RoyalCastleBackdrop
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatCompactNumber
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireOutline
import com.example.ui.theme.StarFireSurface
import com.example.ui.theme.StarFireTextSecondary

@Composable
fun CpFamilyHubScreen(
    isFamilyMode: Boolean,
    profile: UserProfile?,
    leaderboardState: UiState<List<UserProfile>>,
    onOpenRoomHost: () -> Unit,
    onOpenRanks: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val players = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val title = if (isFamilyMode) "Star Fire Family" else "Royal CP Space"
    val subtitle = if (isFamilyMode) "Team up, host together & top the Family rankings" else "Partner up, share gifts & shine together"
    val accent = if (isFamilyMode) StarFireGold else Color(0xFFFF4081)

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        RoyalCastleBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("hub_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column {
                    Text(title, style = MaterialTheme.typography.headlineSmall, color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = StarFireTextSecondary)
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Hero Crest Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(StarFireGold, accent, StarFireGold))),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    if (isFamilyMode) listOf(Color(0xFF3E1866), Color(0xFF1F0C4A), Color(0xFF4A2500))
                                    else listOf(Color(0xFF4A0E4E), Color(0xFF280B42), Color(0xFF880E4F))
                                )
                            )
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.22f))
                                    .border(2.dp, accent, CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isFamilyMode) Icons.Rounded.Groups else Icons.Rounded.Favorite,
                                    contentDescription = title,
                                    tint = accent,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (isFamilyMode) "My Clan • ${profile?.displayName ?: "Star Host"}" else "CP Bond • ${profile?.displayName ?: "Star Host"}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isFamilyMode) "Level ${profile?.safeLevel ?: 1} · ${formatCompactNumber(profile?.xp ?: 0L)} Family XP"
                                else "Charm Power: ${formatCompactNumber(profile?.giftsReceived ?: 0L)} · Sent: ${formatCompactNumber(profile?.giftsSent ?: 0L)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFFE57F)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onOpenRoomHost,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Brush.horizontalGradient(listOf(Color(0xFFFFE57F), StarFireGold, StarFireFlame)))
                                ) {
                                    Text(
                                        text = if (isFamilyMode) "Host Family Party" else "Start CP Room",
                                        color = Color(0xFF2B1800),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Button(
                                    onClick = onOpenRanks,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B1462)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("View Ranks", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = if (isFamilyMode) "Active Star Fire Members" else "Top Hosts & Partners",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFFFE57F),
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (players.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = StarFireSurface,
                            border = BorderStroke(1.dp, StarFireOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Join live audio rooms and send gifts to connect with top Star Fire members!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StarFireTextSecondary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(players.take(15), key = { idx, p -> p.id.ifBlank { p.userId.ifBlank { idx.toString() } } }) { idx, player ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF1A0E3F),
                            border = BorderStroke(1.dp, if (idx < 3) StarFireGold.copy(alpha = 0.7f) else StarFireOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (idx < 3) StarFireGold else StarFireTextSecondary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.width(34.dp)
                                )
                                UserAvatar(
                                    avatarUrl = player.avatarUrl,
                                    name = player.displayName,
                                    size = 44.dp,
                                    frame = player.safeFrame,
                                    ringWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = player.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ID: ${player.displayId} • Lv.${player.safeLevel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StarFireTextSecondary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isFamilyMode) Icons.Rounded.Shield else Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = formatCompactNumber(if (isFamilyMode) player.xp else player.giftsReceived + player.giftsSent),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
