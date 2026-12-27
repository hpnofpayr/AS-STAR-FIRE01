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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AvatarFrame
import com.example.data.InventoryEntry
import com.example.data.InventoryGroup
import com.example.data.ProfileBadge
import com.example.data.ProfileTag
import com.example.data.StoreAssetCategory
import com.example.data.UserProfile
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipEmptyStateCard
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldCard
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipGoldRoyal
import com.example.ui.components.VipGoldTopBar
import com.example.ui.components.VipLevelPill
import com.example.ui.components.VipObsidianBackdrop
import com.example.ui.components.VipTextMuted
import com.example.ui.components.formatExpiryDate
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald

@Composable
fun InventoryScreen(
    profile: UserProfile?,
    inventory: List<InventoryEntry>,
    isBusy: Boolean,
    onToggleEquip: (InventoryEntry, Boolean) -> Unit,
    onOpenStore: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeGroup by remember { mutableStateOf(InventoryGroup.FRAMES) }
    var statusTab by remember { mutableStateOf(0) } // 0=Owned, 1=Equipped, 2=Expired
    val nowMs = remember { System.currentTimeMillis() }

    // Combine Firestore inventory items with legacy owned AvatarFrames/Badges/Tags
    val combinedItems = remember(inventory, profile?.ownedItems, profile?.activeFrame, profile?.activeBadge, profile?.activeTag, activeGroup) {
        val fromDb = inventory.filter { it.safeCategory.inventoryGroup == activeGroup }
        val legacy = when (activeGroup) {
            InventoryGroup.FRAMES -> AvatarFrame.entries.filter {
                it != AvatarFrame.NONE && (it.isFree || profile?.ownedItems.orEmpty().contains("frame_${it.name}"))
            }.map {
                InventoryEntry("legacy_frame_${it.name}", profile?.userId.orEmpty(), "frame_${it.name}", it.label, StoreAssetCategory.FRAMES.name, "", it.colors.first(), profile?.activeFrame == it.name, 1L, 0L)
            }
            InventoryGroup.BADGES -> ProfileBadge.entries.filter {
                it != ProfileBadge.NONE && (it.isFree || profile?.ownedItems.orEmpty().contains("badge_${it.name}"))
            }.map {
                InventoryEntry("legacy_badge_${it.name}", profile?.userId.orEmpty(), "badge_${it.name}", "${it.iconEmoji} ${it.label}", StoreAssetCategory.BADGES.name, "", it.accentHex, profile?.activeBadge == it.name, 1L, 0L)
            }
            InventoryGroup.TAGS -> ProfileTag.entries.filter {
                it != ProfileTag.NONE && (it.isFree || profile?.ownedItems.orEmpty().contains("tag_${it.name}"))
            }.map {
                InventoryEntry("legacy_tag_${it.name}", profile?.userId.orEmpty(), "tag_${it.name}", it.label, StoreAssetCategory.TAGS.name, "", it.bgColorHex, profile?.activeTag == it.name, 1L, 0L)
            }
            else -> emptyList()
        }
        fromDb + legacy
    }

    val filtered = remember(combinedItems, statusTab) {
        when (statusTab) {
            1 -> combinedItems.filter { it.equipped && !it.isExpired(nowMs) }
            2 -> combinedItems.filter { it.isExpired(nowMs) }
            else -> combinedItems.filter { !it.isExpired(nowMs) }
        }
    }

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        Column(modifier = Modifier.fillMaxSize()) {
            VipGoldTopBar(
                title = "My Inventory",
                subtitle = "Owned · Equipped · Expired",
                onBack = onBack,
                backTestTag = "inventory_back_button"
            )

            // 6 Inventory Collections
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(InventoryGroup.entries) { grp ->
                    val sel = grp == activeGroup
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (sel) VipGoldRoyal.copy(alpha = 0.28f) else VipCardDarkElevated,
                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                        modifier = Modifier.height(38.dp).clickable { activeGroup = grp }.testTag("inv_group_${grp.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(grp.label, fontSize = 12.sp, color = if (sel) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Status filter tabs
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
                listOf(0 to "Owned", 1 to "Equipped", 2 to "Expired").forEach { (idx, label) ->
                    val sel = statusTab == idx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) VipGoldRoyal.copy(alpha = 0.25f) else VipCardDarkElevated,
                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                        modifier = Modifier.weight(1f).height(40.dp).clickable { statusTab = idx }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(label, fontSize = 12.sp, color = if (sel) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (filtered.isEmpty()) {
                    item {
                        VipEmptyStateCard(
                            emoji = if (statusTab == 2) "⏳" else "🎒",
                            title = if (statusTab == 2) "No Expired Items" else "No ${activeGroup.label}",
                            subtitle = "Visit the Royal Store to unlock frames, effects, gifts & backgrounds."
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        VipGoldButton("Open Royal Store", onOpenStore, Modifier.fillMaxWidth())
                    }
                } else {
                    items(filtered, key = { it.id.ifBlank { it.assetId } }) { entry ->
                        val expired = entry.isExpired(nowMs)
                        VipGoldCard(contentPadding = 12.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Brush.radialGradient(listOf(Color(entry.accentHex), Color(0xFF140D05))))
                                ) {
                                    Icon(
                                        imageVector = if (entry.equipped) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.assetName, style = MaterialTheme.typography.titleSmall, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        text = if (expired) "Expired on ${formatExpiryDate(entry.expiresAtMs)}" else "Validity: ${formatExpiryDate(entry.expiresAtMs)}",
                                        fontSize = 11.sp,
                                        color = if (expired) StarFireCoral else VipTextMuted
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    VipLevelPill(
                                        label = when {
                                            expired -> "EXPIRED"
                                            entry.equipped -> "EQUIPPED"
                                            else -> "OWNED"
                                        },
                                        accent = when {
                                            expired -> StarFireCoral
                                            entry.equipped -> StarFireEmerald
                                            else -> VipGoldBright
                                        }
                                    )
                                }
                                if (!entry.id.startsWith("legacy_")) {
                                    VipGoldButton(
                                        text = if (expired) "Renew" else if (entry.equipped) "Unequip" else "Use",
                                        enabled = !isBusy,
                                        onClick = {
                                            if (expired) onOpenStore() else onToggleEquip(entry, !entry.equipped)
                                        }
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
