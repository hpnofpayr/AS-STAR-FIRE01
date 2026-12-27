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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SvipTiers
import com.example.data.UserProfile
import com.example.data.VipTier
import com.example.data.VipTiers
import com.example.ui.components.VipCardDarkElevated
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
fun VipScreen(
    profile: UserProfile?,
    isBusy: Boolean,
    profileSyncing: Boolean = false,
    onRetryProfile: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onActivateTier: (VipTier, ((Boolean, String) -> Unit)?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSvip by remember { mutableStateOf(false) }
    var activatingKey by remember { mutableStateOf<String?>(null) }
    val currentVip = (profile?.vipLevel ?: 0L).toInt()
    val currentSvip = (profile?.svipLevel ?: 0L).toInt()
    val activeLevel = if (showSvip) currentSvip else currentVip
    val expiryMs = if (showSvip) (profile?.svipExpiryMs ?: 0L) else (profile?.vipExpiryMs ?: 0L)
    val tiers = if (showSvip) SvipTiers else VipTiers

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            VipGoldTopBar(
                title = if (showSvip) "SVIP 1–10" else "VIP 1–10",
                subtitle = "Exclusive Frames · Entry FX · Gifts",
                onBack = onBack,
                backTestTag = "vip_back_button",
                trailing = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VipCardDarkElevated,
                        border = BorderStroke(1.dp, VipGoldRoyal),
                        modifier = Modifier.clickable(onClick = onOpenWallet).testTag("vip_wallet_chip")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = VipGoldBright, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(formatCompactNumber(profile?.coins ?: 0L), fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )

            // VIP / SVIP Toggle Tabs
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                MembershipTogglePill("👑 VIP (1–10)", !showSvip, { showSvip = false }, Modifier.weight(1f), "tab_vip")
                MembershipTogglePill("🐉 SVIP (1–10)", showSvip, { showSvip = true }, Modifier.weight(1f), "tab_svip")
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Current Membership Progress Card
                item {
                    VipGoldCard(borderWidth = 1.6.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (activeLevel > 0) "${if (showSvip) "SVIP" else "VIP"} $activeLevel Active" else "No Active ${if (showSvip) "SVIP" else "VIP"}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = VipGoldHighlight,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (activeLevel > 0) "Expires: ${formatExpiryDate(expiryMs)} (30d renewable)" else "Unlock level 1–10 frames, name FX & entry cars",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VipTextMuted
                                )
                            }
                            Icon(
                                if (showSvip) Icons.Rounded.AutoAwesome else Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = VipGoldBright,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Progression", fontSize = 11.sp, color = VipTextMuted)
                            Text("Lv.$activeLevel / 10", fontSize = 11.sp, color = VipGoldBright, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (activeLevel / 10f).coerceIn(0.05f, 1f) },
                            color = VipGoldBright,
                            trackColor = Color(0xFF2B2214),
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                        )
                    }
                }

                items(tiers, key = { "${it.isSvip}_${it.level}" }) { tier ->
                    val tierKey = "${tier.isSvip}_${tier.level}"
                    val isCurrent = activeLevel == tier.level
                    val isUnlocked = activeLevel >= tier.level
                    val isLoadingThis = isBusy && activatingKey == tierKey

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(if (isCurrent) 1.8.dp else 1.1.dp, if (isCurrent) VipGoldHighlight else VipGoldDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(tier.gradientColors.map { Color(it) } + Color(0xFF0A0704)))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tier.title, style = MaterialTheme.typography.titleMedium, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                    Text("Daily Bonus: +${tier.dailyBonusCoins} Coins • 30 Days", fontSize = 11.sp, color = VipTextMuted)
                                }
                                VipLevelPill(
                                    label = if (isCurrent) "ACTIVE" else if (isUnlocked) "UNLOCKED" else "${tier.coinCost} c",
                                    accent = if (isUnlocked) StarFireEmerald else VipGoldBright
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            tier.perks.forEach { perk ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VipGoldBright, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(perk, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                if (isLoadingThis) {
                                    CircularProgressIndicator(color = VipGoldBright, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                }
                                VipGoldButton(
                                    text = when {
                                        isCurrent -> "Renew +30d (${tier.coinCost} c)"
                                        isUnlocked -> "Re-Activate (${tier.coinCost} c)"
                                        else -> "Unlock (${tier.coinCost} c)"
                                    },
                                    enabled = !isBusy,
                                    testTag = "vip_btn_${if (tier.isSvip) "svip" else "vip"}_${tier.level}",
                                    onClick = {
                                        activatingKey = tierKey
                                        onActivateTier(tier) { _, _ -> activatingKey = null }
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
}

@Composable
private fun MembershipTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) VipGoldRoyal.copy(alpha = 0.25f) else VipCardDarkElevated,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) VipGoldHighlight else VipGoldDeep),
        modifier = modifier.height(48.dp).clickable(onClick = onClick).testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = if (selected) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        }
    }
}
