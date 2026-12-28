package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GiftCatalogItem
import com.example.data.RoomSeat
import com.example.data.StarFireGiftCatalog
import com.example.ui.components.CoinPillBadge
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireOutline
import com.example.ui.theme.StarFireSurfaceVariant
import com.example.ui.theme.StarFireTextMuted
import com.example.ui.theme.StarFireTextPrimary
import com.example.ui.theme.StarFireTextSecondary

fun giftIconForId(giftId: String): ImageVector = when (giftId) {
    "rose" -> Icons.Rounded.LocalFlorist
    "heart" -> Icons.Rounded.Favorite
    "mic" -> Icons.Rounded.Mic
    "rocket" -> Icons.Rounded.RocketLaunch
    "crown" -> Icons.Rounded.WorkspacePremium
    "sports_car" -> Icons.Rounded.DirectionsCar
    "castle" -> Icons.Rounded.Castle
    "dragon" -> Icons.Rounded.Whatshot
    else -> Icons.Rounded.AutoAwesome
}

@Composable
fun GiftDrawerSheetContent(
    userCoins: Long,
    hostId: String,
    hostName: String,
    occupiedSeats: List<RoomSeat>,
    currentUserId: String = "",
    currentUserName: String = "",
    onSendGift: (GiftCatalogItem, Int, String, String) -> Unit,
) {
    val recipients = remember(hostId, hostName, occupiedSeats, currentUserId, currentUserName) {
        val list = mutableListOf(hostId to if (hostId == currentUserId) "$hostName (You · Host)" else "$hostName (Host)")
        occupiedSeats.forEach { seat ->
            if (seat.occupantId.isNotBlank() && list.none { it.first == seat.occupantId }) {
                val label = if (seat.occupantId == currentUserId) "${seat.occupantName} (You)" else seat.occupantName
                list.add(seat.occupantId to label)
            }
        }
        if (currentUserId.isNotBlank() && list.none { it.first == currentUserId }) {
            list.add(0, currentUserId to "${currentUserName.ifBlank { "Me" }} (You)")
        }
        list
    }
    var selectedRecipient by remember(recipients) { mutableStateOf(recipients.firstOrNull() ?: (hostId to hostName)) }
    var selectedGift by remember { mutableStateOf(StarFireGiftCatalog.first()) }
    var multiplier by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 26.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Send Star Fire Gift", style = MaterialTheme.typography.titleLarge, color = StarFireTextPrimary, fontWeight = FontWeight.Bold)
                Text("Shower the stage with combos & earn XP", style = MaterialTheme.typography.bodySmall, color = StarFireTextSecondary)
            }
            CoinPillBadge(coins = userCoins)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("To:", style = MaterialTheme.typography.labelMedium, color = StarFireTextMuted)
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(recipients, key = { it.first }) { pair ->
                val isSelected = selectedRecipient.first == pair.first
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) StarFireCoral else StarFireSurfaceVariant,
                    modifier = Modifier.height(48.dp).clickable { selectedRecipient = pair }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(pair.second, style = MaterialTheme.typography.labelMedium, color = if (isSelected) Color.White else StarFireTextPrimary, maxLines = 1)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().height(216.dp)
        ) {
            items(StarFireGiftCatalog, key = { it.id }) { gift ->
                val isSelected = selectedGift.id == gift.id
                val accent = Color(gift.colorHex)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) accent.copy(alpha = 0.14f) else StarFireSurfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) accent else StarFireOutline),
                    modifier = Modifier
                        .height(100.dp)
                        .clickable { selectedGift = gift }
                        .testTag("gift_item_${gift.id}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(6.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.18f))
                        ) {
                            Icon(giftIconForId(gift.id), contentDescription = gift.name, tint = accent, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(gift.name, style = MaterialTheme.typography.labelSmall, color = StarFireTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = StarFireGold, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(gift.coinCost.toString(), style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE57F))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        // Combo Multiplier Row + Send Button
        val totalCost = selectedGift.coinCost * multiplier
        val canAfford = userCoins >= totalCost
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 5, 10).forEach { m ->
                val selected = multiplier == m
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) StarFireGold else StarFireSurfaceVariant,
                    modifier = Modifier
                        .height(50.dp)
                        .width(48.dp)
                        .clickable { multiplier = m }
                        .testTag("gift_mult_$m")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("x$m", style = MaterialTheme.typography.labelLarge, color = if (selected) Color(0xFF2B1A00) else StarFireTextPrimary, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Button(
                onClick = {
                    onSendGift(selectedGift, multiplier, selectedRecipient.first, selectedRecipient.second.removeSuffix(" (Host)"))
                },
                enabled = canAfford,
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = StarFireSurfaceVariant),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        if (canAfford) Brush.horizontalGradient(listOf(StarFireCoral, StarFireFlame, StarFireGold))
                        else Brush.horizontalGradient(listOf(StarFireSurfaceVariant, StarFireSurfaceVariant))
                    )
                    .testTag("confirm_send_gift_button")
            ) {
                Text(
                    text = if (canAfford) "Send ($totalCost)" else "Need ${totalCost - userCoins}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (canAfford) Color.White else StarFireTextMuted
                )
            }
        }
    }
}
