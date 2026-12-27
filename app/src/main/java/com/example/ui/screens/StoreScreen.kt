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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AvatarFrame
import com.example.data.BuiltInExtendedStoreItems
import com.example.data.InventoryEntry
import com.example.data.ProfileAssetItem
import com.example.data.ProfileBadge
import com.example.data.ProfileTag
import com.example.data.RoomThemeKey
import com.example.data.SpecialIdItem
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
import com.example.ui.components.formatCompactNumber
import com.example.ui.components.formatExpiryDate
import com.example.ui.theme.StarFireEmerald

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
    var activeCategory by remember { mutableStateOf(StoreAssetCategory.FRAMES) }
    var previewAsset by remember { mutableStateOf<ProfileAssetItem?>(null) }
    val ownedLegacy = profile?.ownedItems.orEmpty()

    // Merge built-in catalog + live admin-published Firestore assets (instant availability, no release needed)
    val mergedAssets = remember(activeCategory, adminPublishedAssets) {
        val builtInsForCat = when (activeCategory) {
            StoreAssetCategory.FRAMES -> AvatarFrame.entries.filter { it != AvatarFrame.NONE }.map {
                ProfileAssetItem("frame_${it.name}", "frame_${it.name}", it.label, activeCategory.name, "PNG", it.coinCost, "COINS", 30L, 0L, 0L, it.isFree, true, "", "Exclusive profile avatar frame", it.colors.first())
            }
            StoreAssetCategory.BADGES -> ProfileBadge.entries.filter { it != ProfileBadge.NONE }.map {
                ProfileAssetItem("badge_${it.name}", "badge_${it.name}", "${it.iconEmoji} ${it.label}", activeCategory.name, "PNG", it.coinCost, "COINS", 30L, 0L, 0L, it.isFree, true, "", "Profile achievement badge", it.accentHex)
            }
            StoreAssetCategory.TAGS -> ProfileTag.entries.filter { it != ProfileTag.NONE }.map {
                ProfileAssetItem("tag_${it.name}", "tag_${it.name}", it.label, activeCategory.name, "PNG", it.coinCost, "COINS", 30L, 0L, 0L, it.isFree, true, "", "Glowing personal title tag", it.bgColorHex)
            }
            else -> BuiltInExtendedStoreItems.filter { it.safeCategory == activeCategory }
        }
        val remoteForCat = adminPublishedAssets.filter { it.safeCategory == activeCategory && it.active }
        remoteForCat + builtInsForCat
    }

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        Column(modifier = Modifier.fillMaxSize()) {
            VipGoldTopBar(
                title = "Royal Store",
                subtitle = "10 Categories · Preview · Buy · Equip",
                onBack = onBack,
                backTestTag = "store_back_button",
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VipCardDarkElevated,
                            border = BorderStroke(1.dp, VipGoldRoyal)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = VipGoldBright, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(formatCompactNumber(profile?.coins ?: 0L), fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                            }
                        }
                        IconButton(onClick = onOpenInventory, modifier = Modifier.testTag("store_open_inventory")) {
                            Icon(Icons.Rounded.Inventory2, contentDescription = "My Inventory", tint = VipGoldBright)
                        }
                    }
                }
            )

            // 10-Category Scrollable Pill Bar
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StoreAssetCategory.entries) { cat ->
                    val selected = cat == activeCategory
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) VipGoldRoyal.copy(alpha = 0.28f) else VipCardDarkElevated,
                        border = BorderStroke(1.dp, if (selected) VipGoldHighlight else VipGoldDeep),
                        modifier = Modifier.height(40.dp).clickable { activeCategory = cat }.testTag("store_cat_${cat.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(cat.label, fontSize = 12.sp, color = if (selected) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }

            if (mergedAssets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    VipEmptyStateCard("🛍️", "No items yet", "Admin can publish new ${activeCategory.label} live anytime.")
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 32.dp),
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

                        VipGoldCard(contentPadding = 12.dp, cornerRadius = 18.dp, borderWidth = if (isEquipped) 1.8.dp else 1.dp) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.radialGradient(listOf(Color(item.accentHex).copy(alpha = 0.4f), Color(0xFF0B0805))))
                                    .clickable { previewAsset = item }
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
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(Color(item.accentHex), VipGoldDeep)))
                                    ) {
                                        Icon(
                                            imageVector = if (isEquipped) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xCC07050A),
                                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                                ) {
                                    Text(item.safeFormat.label, fontSize = 8.sp, color = VipGoldBright, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(item.name, style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = when {
                                    invEntry != null && invEntry.expiresAtMs > 0 -> "Exp: ${formatExpiryDate(invEntry.expiresAtMs)}"
                                    item.validityDays > 0 -> "${item.validityDays} Days Validity"
                                    else -> "Permanent"
                                },
                                fontSize = 10.sp,
                                color = VipTextMuted,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                VipLevelPill(if (item.isFree || item.price == 0L) "FREE" else "${item.price} ${if (item.currency == "DIAMONDS") "💎" else "c"}", if (isOwned) StarFireEmerald else VipGoldBright)
                                if (item.vipReq > 0) VipLevelPill("VIP${item.vipReq}", Color(0xFFFFB74D))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                IconButton(onClick = { previewAsset = item }, modifier = Modifier.testTag("store_preview_${item.assetId}")) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = "Preview", tint = VipGoldBright, modifier = Modifier.size(18.dp))
                                }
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
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    previewAsset?.let { asset ->
        AlertDialog(
            onDismissRequest = { previewAsset = null },
            containerColor = VipCardDarkElevated,
            title = { Text(asset.name, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.radialGradient(listOf(Color(asset.accentHex).copy(alpha = 0.55f), Color(0xFF0A0704))))
                    ) {
                        if (asset.previewUrl.isNotBlank()) {
                            AsyncImage(model = asset.previewUrl, contentDescription = asset.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = VipGoldHighlight, modifier = Modifier.size(64.dp))
                        }
                    }
                    Text(asset.description.ifBlank { "Premium Royal Gold 3D asset for RIVA LIVE VIP profile." }, color = Color.White, style = MaterialTheme.typography.bodySmall)
                    Text("Category: ${asset.safeCategory.label} • Format: ${asset.safeFormat.label}", color = VipTextMuted, fontSize = 11.sp)
                    Text("Validity: ${if (asset.validityDays > 0) "${asset.validityDays} Days" else "Permanent"} • Req: VIP ${asset.vipReq} / SVIP ${asset.svipReq}", color = VipGoldBright, fontSize = 11.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { previewAsset = null }) { Text("Close", color = VipGoldBright) }
            }
        )
    }
}
