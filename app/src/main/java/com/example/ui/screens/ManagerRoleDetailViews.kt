package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ManagementPolicyConfig
import com.example.data.ManagerMember
import com.example.data.ManagerRole
import com.example.data.collectSubtree
import com.example.data.computeAgencyMetrics
import com.example.data.computeHostMetrics
import com.example.data.computeRoleMetrics
import com.example.data.directChildrenOf
import com.example.data.formatIndianNumber
import com.example.data.formatUsdExact
import com.example.data.formatUsdWhole

/** Drill-down screen for any member: Manager/SA/Admin/BD, Agency (Lv 1–40), or Host (100%+200%). */
@Composable
internal fun MemberDrillDownView(
    member: ManagerMember,
    allMembers: List<ManagerMember>,
    policy: ManagementPolicyConfig,
    isBusy: Boolean,
    canManage: Boolean,
    onBack: () -> Unit,
    onSelectChild: (ManagerMember) -> Unit,
    onGiftHostCoins: (hostId: String, coins: Long, onDone: () -> Unit) -> Unit,
    onRequestWithdrawal: (member: ManagerMember, diamonds: Long, available: Long, onDone: () -> Unit) -> Unit,
    onSettle10Days: (memberId: String, bonusDiamonds: Long) -> Unit,
    onDeleteMember: (memberId: String) -> Unit,
) {
    val role = member.safeRole
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MgmtTheme.Gold,
                    modifier = Modifier.clickable(onClick = onBack)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MgmtTheme.InkDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("वापस", color = MgmtTheme.InkDark, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Text(
                    text = "${role.label} · ${member.name} (ID ${member.displayCode})",
                    color = MgmtTheme.GoldBright,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (role) {
            ManagerRole.AGENCY -> {
                val am = computeAgencyMetrics(member, allMembers, policy)
                val hosts = collectSubtree(member.id, allMembers).filter { it.safeRole == ManagerRole.HOST }
                item {
                    MgmtGoldCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MgmtGoldStripHeader("🏢 Agency ${member.name} · ID ${member.displayCode}")
                            MgmtKeyValueRow("कुल coins", formatIndianNumber(am.totalCoins), Color.White)
                            MgmtKeyValueRow("इस 10 दिन के coins", formatIndianNumber(am.cycle10Coins), Color.White)
                            MgmtKeyValueRow("Level (इस cycle)", "${am.level} / 40", MgmtTheme.GoldBright)
                            MgmtKeyValueRow("तुरंत commission (${policy.agencyInstantPct}%)", formatIndianNumber(am.instantDiamonds), MgmtTheme.Emerald)
                            MgmtKeyValueRow("आने वाला ${policy.agencyBonusMultiplierPct.toInt()}% bonus", formatIndianNumber(am.upcomingBonusDiamonds), MgmtTheme.GoldBright)
                            MgmtKeyValueRow("कुल diamonds", "${formatIndianNumber(am.totalDiamonds)} 💎", MgmtTheme.Cyan)
                            MgmtKeyValueRow("Dollar (USD)", formatUsdExact(am.totalUsd), MgmtTheme.Emerald)
                            MgmtKeyValueRow("Withdraw बाकी", formatUsdExact(am.availableDiamonds / policy.diamondRatePerUsd.coerceAtLeast(1L).toDouble()), MgmtTheme.GoldBright)
                        }
                    }
                }
                item {
                    MgmtWithdrawBox(
                        availableDiamonds = am.availableDiamonds,
                        diamondRatePerUsd = policy.diamondRatePerUsd,
                        isBusy = isBusy,
                        onWithdraw = { amt, done -> onRequestWithdrawal(member, amt, am.availableDiamonds, done) }
                    )
                }
                item {
                    MgmtGoldCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MgmtGoldStripHeader("🎙️ Hosts (${hosts.size})")
                            if (hosts.isEmpty()) {
                                Text("इस Agency में अभी कोई Host नहीं जुड़ा है।", color = MgmtTheme.TextMuted, fontSize = 12.sp)
                            } else {
                                TargetTableHeader(listOf("Host", "Coins", "कुल 💎", "Bonus", "USD"))
                                hosts.forEach { h ->
                                    val hm = computeHostMetrics(h, policy)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MgmtTheme.CardBgAlt)
                                            .clickable { onSelectChild(h) }
                                            .padding(horizontal = 4.dp, vertical = 7.dp)
                                    ) {
                                        TableCell("${h.name}\n${h.displayCode}", Modifier.weight(1.1f), MgmtTheme.GoldBright, true)
                                        TableCell(formatIndianNumber(hm.totalCoins), Modifier.weight(1f), Color.White)
                                        TableCell(formatIndianNumber(hm.totalDiamonds), Modifier.weight(1f), MgmtTheme.Cyan)
                                        TableCell(formatIndianNumber(hm.upcomingBonusDiamonds), Modifier.weight(0.9f), MgmtTheme.GoldBright)
                                        TableCell(formatUsdExact(hm.totalUsd), Modifier.weight(0.9f), MgmtTheme.Emerald, true)
                                    }
                                }
                            }
                        }
                    }
                }
                if (canManage && hosts.isNotEmpty()) {
                    items(hosts, key = { "gift_${it.id}" }) { h ->
                        val hm = computeHostMetrics(h, policy)
                        HostGiftActionCard(
                            host = h,
                            upcomingBonus = hm.upcomingBonusDiamonds,
                            availableDiamonds = hm.availableDiamonds,
                            diamondRatePerUsd = policy.diamondRatePerUsd,
                            isBusy = isBusy,
                            onGift = { coins, done -> onGiftHostCoins(h.id, coins, done) },
                            onSettle = { onSettle10Days(h.id, hm.upcomingBonusDiamonds) },
                            onDelete = { onDeleteMember(h.id) },
                            onWithdraw = { amt, done -> onRequestWithdrawal(h, amt, hm.availableDiamonds, done) },
                        )
                    }
                }
            }

            ManagerRole.HOST -> {
                val hm = computeHostMetrics(member, policy)
                item {
                    MgmtGoldCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MgmtGoldStripHeader("🎤 Host ${member.name} · ID ${member.displayCode}")
                            MgmtKeyValueRow("कुल coins", formatIndianNumber(hm.totalCoins), Color.White)
                            MgmtKeyValueRow("इस 10 दिन के coins", formatIndianNumber(hm.cycle10Coins), Color.White)
                            MgmtKeyValueRow("तुरंत (${policy.hostInstantPct}%)", formatIndianNumber(hm.instantDiamonds), MgmtTheme.Emerald)
                            MgmtKeyValueRow("मिल चुका bonus", formatIndianNumber(hm.receivedBonusDiamonds), MgmtTheme.Cyan)
                            MgmtKeyValueRow("आने वाला ${policy.hostBonusPct.toInt()}% bonus", formatIndianNumber(hm.upcomingBonusDiamonds), MgmtTheme.GoldBright)
                            MgmtKeyValueRow("कुल diamonds", "${formatIndianNumber(hm.totalDiamonds)} 💎", MgmtTheme.Cyan)
                            MgmtKeyValueRow("Dollar (USD)", formatUsdExact(hm.totalUsd), MgmtTheme.Emerald)
                            MgmtKeyValueRow("Withdraw बाकी", formatUsdExact(hm.availableDiamonds / policy.diamondRatePerUsd.coerceAtLeast(1L).toDouble()), MgmtTheme.GoldBright)
                        }
                    }
                }
                if (canManage) {
                    item {
                        HostGiftActionCard(
                            host = member,
                            upcomingBonus = hm.upcomingBonusDiamonds,
                            availableDiamonds = hm.availableDiamonds,
                            diamondRatePerUsd = policy.diamondRatePerUsd,
                            isBusy = isBusy,
                            onGift = { coins, done -> onGiftHostCoins(member.id, coins, done) },
                            onSettle = { onSettle10Days(member.id, hm.upcomingBonusDiamonds) },
                            onDelete = { onDeleteMember(member.id); onBack() },
                            onWithdraw = { amt, done -> onRequestWithdrawal(member, amt, hm.availableDiamonds, done) },
                        )
                    }
                }
            }

            else -> {
                // MANAGER, SUPER_ADMIN, ADMIN, BD
                val rm = computeRoleMetrics(member, allMembers, policy)
                val children = directChildrenOf(member.id, allMembers)
                item {
                    MgmtGoldCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MgmtGoldStripHeader("👑 ${role.label} ${member.name} · ID ${member.displayCode}")
                            MgmtKeyValueRow("महीने के coins", formatIndianNumber(rm.totalMonthlyCoins), Color.White)
                            MgmtKeyValueRow("काम (USD)", formatUsdWhole(rm.totalUsd), MgmtTheme.GoldBright)
                            MgmtKeyValueRow("Target", formatUsdWhole(rm.baseTargetUsd.toDouble()), Color.White)
                            MgmtKeyValueRow("Commission %", "${rm.commissionPct}%", MgmtTheme.Cyan)
                            MgmtKeyValueRow("Commission", formatUsdWhole(rm.commissionUsd.toDouble()), MgmtTheme.Emerald)
                            MgmtKeyValueRow("महीने के बाद diamonds", "${formatIndianNumber(rm.commissionDiamonds)} 💎", MgmtTheme.Cyan)
                            MgmtKeyValueRow(
                                "Status",
                                if (rm.totalUsd >= rm.baseTargetUsd) "✅ पूरा" else "बाकी ${formatUsdWhole(rm.remainingToBaseUsd.toDouble())}",
                                if (rm.totalUsd >= rm.baseTargetUsd) MgmtTheme.Emerald else MgmtTheme.Coral
                            )
                        }
                    }
                }
                item {
                    MgmtWithdrawBox(
                        availableDiamonds = rm.availableDiamonds,
                        diamondRatePerUsd = policy.diamondRatePerUsd,
                        isBusy = isBusy,
                        onWithdraw = { amt, done -> onRequestWithdrawal(member, amt, rm.availableDiamonds, done) }
                    )
                }
                item {
                    MgmtGoldCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MgmtGoldStripHeader("👥 नीचे की team (${children.size})")
                            if (children.isEmpty()) {
                                Text("अभी नीचे कोई सदस्य नहीं जुड़ा है।", color = MgmtTheme.TextMuted, fontSize = 12.sp)
                            } else {
                                children.forEach { child ->
                                    val cSub = collectSubtree(child.id, allMembers)
                                    val cm = computeRoleMetrics(child, allMembers, policy)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MgmtTheme.CardBgAlt,
                                        border = BorderStroke(1.dp, MgmtTheme.Gold.copy(alpha = 0.6f)),
                                        modifier = Modifier.fillMaxWidth().clickable { onSelectChild(child) }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${child.safeRole.label} ${child.name} · ID ${child.displayCode}", color = MgmtTheme.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                                Text("Team: ${cSub.size} · Coins: ${formatIndianNumber(cm.totalMonthlyCoins)} · ${formatUsdWhole(cm.totalUsd)}", color = Color.White, fontSize = 11.sp)
                                                Text(
                                                    if (child.safeRole == ManagerRole.AGENCY) "Level ${computeAgencyMetrics(child, allMembers, policy).level}"
                                                    else if (cm.totalUsd >= cm.baseTargetUsd) "✅ Target पूरा"
                                                    else "बाकी ${formatUsdWhole(cm.remainingToBaseUsd.toDouble())}",
                                                    color = if (cm.totalUsd >= cm.baseTargetUsd) MgmtTheme.Emerald else MgmtTheme.Coral,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            if (canManage) {
                                                IconButton(onClick = { onDeleteMember(child.id) }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = MgmtTheme.Coral)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MgmtWithdrawBox(
    availableDiamonds: Long,
    diamondRatePerUsd: Long,
    isBusy: Boolean,
    onWithdraw: (amount: Long, onDone: () -> Unit) -> Unit,
) {
    var input by remember { mutableStateOf("") }
    val usd = availableDiamonds / diamondRatePerUsd.coerceAtLeast(1L).toDouble()
    MgmtGoldCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MgmtGoldStripHeader("💎 Commission Diamonds Withdraw")
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("${formatIndianNumber(availableDiamonds)} 💎", color = MgmtTheme.Cyan, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("बाकी = ${formatUsdExact(usd)}", color = MgmtTheme.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.filter { c -> c.isDigit() }.take(12) },
                placeholder = { Text("Withdraw diamonds", color = MgmtTheme.TextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MgmtTheme.Gold,
                    unfocusedBorderColor = MgmtTheme.Gold.copy(alpha = 0.5f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val amt = input.toLongOrNull() ?: availableDiamonds
                    if (amt > 0L) onWithdraw(amt) { input = "" }
                },
                enabled = availableDiamonds > 0L && !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = MgmtTheme.Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Withdraw Request भेजें", color = MgmtTheme.InkDark, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun HostGiftActionCard(
    host: ManagerMember,
    upcomingBonus: Long,
    availableDiamonds: Long,
    diamondRatePerUsd: Long,
    isBusy: Boolean,
    onGift: (Long, () -> Unit) -> Unit,
    onSettle: () -> Unit,
    onDelete: () -> Unit,
    onWithdraw: (Long, () -> Unit) -> Unit,
) {
    var giftInput by remember { mutableStateOf("") }
    var withdrawInput by remember { mutableStateOf("") }
    MgmtGoldCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("🎤 ${host.name} · ID ${host.displayCode}", color = MgmtTheme.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Text("${formatIndianNumber(availableDiamonds)} 💎 (${formatUsdExact(availableDiamonds / diamondRatePerUsd.coerceAtLeast(1L).toDouble())})", color = MgmtTheme.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = giftInput,
                    onValueChange = { giftInput = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("Gift coins") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MgmtTheme.Gold, unfocusedBorderColor = MgmtTheme.Gold.copy(alpha = 0.4f), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val coins = giftInput.toLongOrNull() ?: 0L
                        if (coins > 0L) onGift(coins) { giftInput = "" }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = MgmtTheme.Gold),
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = MgmtTheme.InkDark, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Gift", color = MgmtTheme.InkDark, fontWeight = FontWeight.ExtraBold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = withdrawInput,
                    onValueChange = { withdrawInput = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("Withdraw 💎") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MgmtTheme.Gold, unfocusedBorderColor = MgmtTheme.Gold.copy(alpha = 0.4f), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val amt = withdrawInput.toLongOrNull() ?: availableDiamonds
                        if (amt > 0L) onWithdraw(amt) { withdrawInput = "" }
                    },
                    enabled = availableDiamonds > 0L && !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = MgmtTheme.Emerald),
                    modifier = Modifier.height(54.dp)
                ) {
                    Text("Withdraw", color = Color(0xFF042614), fontWeight = FontWeight.ExtraBold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onSettle,
                    enabled = upcomingBonus > 0L && !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E17EB)),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("10-Day Cycle Settle", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Button(
                    onClick = onDelete,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = MgmtTheme.Coral),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("हटाएं", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}
