package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ManagementHierarchy
import com.example.data.ManagementPolicyConfig
import com.example.data.ManagerMember
import com.example.data.ManagerRole
import com.example.data.RoleMetrics
import com.example.data.computeRoleMetrics
import com.example.data.directChildrenOf
import com.example.data.formatIndianNumber
import com.example.data.formatUsdExact
import com.example.data.formatUsdWhole

internal object MgmtTheme {
    val BgTop = Color(0xFF1D0646)
    val BgMid = Color(0xFF2B0B63)
    val BgBottom = Color(0xFF12032D)
    val CardBg = Color(0xFF280D58)
    val CardBgAlt = Color(0xFF351370)
    val Gold = Color(0xFFFFC107)
    val GoldBright = Color(0xFFFFE066)
    val GoldBannerStart = Color(0xFFFFD54F)
    val GoldBannerEnd = Color(0xFFFFA000)
    val HeroGrad = listOf(Color(0xFF5D13B8), Color(0xFFC2185B), Color(0xFF6A1B9A))
    val Emerald = Color(0xFF00E676)
    val Coral = Color(0xFFFF5252)
    val Cyan = Color(0xFF40C4FF)
    val TextPrimary = Color.White
    val TextMuted = Color(0xFFD1C4E9)
    val InkDark = Color(0xFF200A42)
}

@Composable
internal fun MgmtGoldCard(
    borderColor: Color = MgmtTheme.Gold.copy(alpha = 0.85f),
    bgColor: Color = MgmtTheme.CardBg,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.3.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(modifier = Modifier.padding(12.dp)) { content() }
    }
}

@Composable
internal fun MgmtGoldStripHeader(text: String, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(MgmtTheme.GoldBannerStart, MgmtTheme.GoldBannerEnd)))
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            color = MgmtTheme.InkDark,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun MgmtKeyValueRow(label: String, value: String, valueColor: Color = MgmtTheme.GoldBright) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MgmtTheme.CardBgAlt,
        border = BorderStroke(1.dp, MgmtTheme.Gold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Text(label, color = MgmtTheme.TextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(value, color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.End)
        }
    }
}

/** Tab 3: Target List + "काम कहाँ से आया" breakdown + Commission Policy summary. */
@Composable
internal fun ManagerTargetPolicyView(
    activeNode: ManagerMember,
    allMembers: List<ManagerMember>,
    policy: ManagementPolicyConfig,
    metrics: RoleMetrics,
    onOpenMember: (ManagerMember) -> Unit,
) {
    val activeRole = activeNode.safeRole
    val slabs = policy.targetSlabs(activeRole)
    val children = directChildrenOf(activeNode.id, allMembers)

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MgmtGoldStripHeader("${activeRole.label} ${activeNode.name} - Target List")
                    MgmtKeyValueRow("महीने का काम", formatUsdWhole(metrics.totalUsd))
                    MgmtKeyValueRow("कम से कम target", formatUsdWhole(metrics.baseTargetUsd.toDouble()))
                    MgmtKeyValueRow("अभी commission (${metrics.commissionPct}%)", formatUsdWhole(metrics.commissionUsd.toDouble()), MgmtTheme.Emerald)
                    MgmtKeyValueRow("महीने के बाद diamonds", "${formatIndianNumber(metrics.commissionDiamonds)} 💎", MgmtTheme.Cyan)
                }
            }
        }

        if (slabs.isNotEmpty()) {
            item {
                MgmtGoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "🎯 ${activeRole.label} Target Slabs (${metrics.commissionPct}%)",
                            color = MgmtTheme.GoldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        TargetTableHeader(listOf("Target", "Coins", "Comm", "Diamonds", "Status"))
                        slabs.forEach { slab ->
                            val done = metrics.totalUsd >= slab.targetUsd.toDouble()
                            val missing = (slab.targetUsd - metrics.totalUsd.toLong()).coerceAtLeast(0L)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (done) Color(0xFF103F2A) else Color(0xFF1E0844))
                                    .border(0.7.dp, if (done) MgmtTheme.Emerald else MgmtTheme.Gold.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 7.dp)
                            ) {
                                TableCell("$${formatIndianNumber(slab.targetUsd)}", Modifier.weight(0.9f), MgmtTheme.GoldBright, true)
                                TableCell(formatIndianNumber(slab.coinsRequired), Modifier.weight(1.4f), Color.White)
                                TableCell("$${slab.commissionUsd}", Modifier.weight(0.7f), MgmtTheme.Emerald, true)
                                TableCell(formatIndianNumber(slab.diamonds), Modifier.weight(1.25f), MgmtTheme.Cyan)
                                TableCell(
                                    if (done) "✅ पूरा" else "बाकी\n$${formatIndianNumber(missing)}",
                                    Modifier.weight(0.9f),
                                    if (done) MgmtTheme.Emerald else MgmtTheme.Coral,
                                    true
                                )
                            }
                        }
                    }
                }
            }
        }

        // Work source breakdown ("काम कहाँ से आया")
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MgmtGoldStripHeader("📊 काम कहाँ से आया")
                    if (children.isEmpty()) {
                        Text("अभी इस टीम के नीचे कोई सदस्य नहीं जुड़ा है।", color = MgmtTheme.TextMuted, fontSize = 12.sp)
                    } else {
                        children.forEach { child ->
                            val childMetrics = computeRoleMetrics(child, allMembers, policy)
                            val share = if (metrics.totalUsd > 0) ((childMetrics.totalUsd / metrics.totalUsd) * 100).toInt().coerceIn(0, 100) else 0
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MgmtTheme.CardBgAlt,
                                border = BorderStroke(1.dp, MgmtTheme.Gold.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().clickable { onOpenMember(child) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                ) {
                                    Text("${child.safeRole.label} ${child.name} · ${child.displayCode}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("${formatUsdWhole(childMetrics.totalUsd)} · $share%", color = MgmtTheme.GoldBright, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Monthly Commission Policy overview
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MgmtGoldStripHeader("👑 Monthly Commission Policy")
                    PolicySummaryLine("Manager", "$${formatIndianNumber(policy.managerBaseTargetUsd)}", "${policy.managerCommissionPct}%")
                    PolicySummaryLine("Super Admin", "$${formatIndianNumber(policy.superAdminBaseTargetUsd)}", "${policy.superAdminCommissionPct}%")
                    PolicySummaryLine("Admin", "$${formatIndianNumber(policy.adminBaseTargetUsd)}", "${policy.adminCommissionPct}%")
                    PolicySummaryLine("BD", "$${formatIndianNumber(policy.bdBaseTargetUsd)}", "${policy.bdCommissionPct}%")
                    PolicySummaryLine("Agency", "${formatIndianNumber(policy.minAgencyCoins)}c+", "${policy.agencyInstantPct}% + 200% (11th day)")
                    PolicySummaryLine("Host", "${formatIndianNumber(policy.minHostCoins)}c+", "${policy.hostInstantPct}% + 200% (11th day)")
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Rate: \$1 = ${formatIndianNumber(policy.coinRatePerUsd)} coins · ${formatIndianNumber(policy.diamondRatePerUsd)} diamonds = \$1",
                        color = MgmtTheme.Cyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/** Tab 5: Full 13-Slide A–Z Management Guide & Agency Level 1–40 Table. */
@Composable
internal fun ManagerGuideView(policy: ManagementPolicyConfig) {
    val dRate = policy.diamondRatePerUsd.coerceAtLeast(1L).toDouble()
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            MgmtGoldCard(borderColor = MgmtTheme.GoldBright) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("AS Star Fire Management Guide", color = MgmtTheme.GoldBright, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Official → Manager → Super Admin → Admin → BD → Agency → Host", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text("पद, काम, target, commission और withdraw के पूरे नियम", color = MgmtTheme.TextMuted, fontSize = 11.sp)
                }
            }
        }
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MgmtGoldStripHeader("1. कौन किसको बना सकता है")
                    GuidePairRow("Official (Top)", "Manager, SA, Admin, BD, Agency, Host")
                    GuidePairRow("Manager", "Super Admin, Admin, BD, Agency")
                    GuidePairRow("Super Admin", "Admin, BD, Agency")
                    GuidePairRow("Admin", "BD, Agency")
                    GuidePairRow("BD", "Agency")
                    GuidePairRow("Agency", "Host")
                    GuidePairRow("Host", "किसी को नहीं")
                    Text("⚠ बराबर या ऊपर की पोस्ट कोई नहीं बना सकता।", color = MgmtTheme.Coral, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
                    Text("✅ किसी भी member को हटाने पर उसके नीचे की पूरी टीम सीधे Official के अंडर में चली जाती है।", color = MgmtTheme.Emerald, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 2.dp))
                }
            }
        }
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MgmtGoldStripHeader("2. कौन किसका data देखता है & 3. Permission")
                    BulletLine("हर पद सिर्फ अपने नीचे का data देखता है।")
                    BulletLine("टच करके drill-down: Admin → BD → Agency → Host")
                    BulletLine("Host का काम ऊपर Agency → BD → Admin → SA → Manager में जुड़ता है।")
                    BulletLine("Main Admin द्वारा ID से दी जाने वाली permission: ID Ban/Unban, Frame, Tag, Badge, Special ID, VIP, Country Banner Upload")
                }
            }
        }
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MgmtGoldStripHeader("4. महीने की policy & 9. Target नियम")
                    BulletLine("काम = पूरी team के महीने के coins")
                    BulletLine("\$1 = ${formatIndianNumber(policy.coinRatePerUsd)} coins · ${formatIndianNumber(policy.diamondRatePerUsd)} diamonds = \$1")
                    BulletLine("आधा target (50%) पूरा होने पर भी commission मिलता है।")
                    BulletLine("1 तारीख से काम शून्य (0) से शुरू होता है।")
                    BulletLine("पूरे हुए सबसे बड़े level पर commission मिलता है।")
                }
            }
        }
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MgmtGoldStripHeader("5–8. Role Target Lists")
                    listOf(ManagerRole.MANAGER, ManagerRole.SUPER_ADMIN, ManagerRole.ADMIN, ManagerRole.BD).forEach { role ->
                        Text("${role.label} (${policy.commissionPct(role)}%)", color = MgmtTheme.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        policy.targetSlabs(role).forEach { s ->
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                Text("$${formatIndianNumber(s.targetUsd)}${if (s.isHalfTarget) " (आधा)" else ""}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text("Comm: $${s.commissionUsd} · ${formatIndianNumber(s.diamonds)} 💎", color = MgmtTheme.Emerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MgmtGoldStripHeader("11. Agency Policy (10 दिन का cycle)")
                    BulletLine("कम से कम ${formatIndianNumber(policy.minAgencyCoins)} coins (उससे कम = कुछ नहीं)")
                    BulletLine("Level के coins का तुरंत ${policy.agencyInstantPct}% diamonds")
                    BulletLine("11वें दिन उसका ${policy.agencyBonusMultiplierPct}% बोनस अलग से (= कुल 36%)")
                    BulletLine("उदाहरण: 1,00,000 coins = 12,000 तुरंत + 24,000 बोनस = 36,000 💎")
                }
            }
        }
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MgmtGoldStripHeader("Agency Level 1 से 40")
                    TargetTableHeader(listOf("Lv", "Target Coins", "तुरंत 12%", "कुल 💎", "USD"))
                    ManagementHierarchy.agencyLevelTargets.forEach { (lv, coins) ->
                        val instant = (coins * (policy.agencyInstantPct / 100.0)).toLong()
                        val total = (instant + (instant * (policy.agencyBonusMultiplierPct / 100.0))).toLong()
                        val usd = total / dRate
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (lv % 2 == 0) Color(0xFF210A47) else Color(0xFF2C105B))
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            TableCell("$lv", Modifier.weight(0.45f), MgmtTheme.GoldBright, true)
                            TableCell(formatIndianNumber(coins), Modifier.weight(1.35f), Color.White)
                            TableCell(formatIndianNumber(instant), Modifier.weight(1.1f), MgmtTheme.Emerald)
                            TableCell(formatIndianNumber(total), Modifier.weight(1.2f), MgmtTheme.Cyan)
                            TableCell(formatUsdExact(usd), Modifier.weight(0.9f), MgmtTheme.GoldBright, true)
                        }
                    }
                }
            }
        }
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MgmtGoldStripHeader("12. Host Policy (10 दिन का cycle)")
                    BulletLine("Gift के coins = diamonds तुरंत (${policy.hostInstantPct}%)")
                    BulletLine("10 दिन में कम से कम ${formatIndianNumber(policy.minHostCoins)} coins")
                    BulletLine("11वें दिन ${policy.hostBonusPct}% बोनस अलग से (= कुल 300%)")
                    TargetTableHeader(listOf("10 दिन Coins", "तुरंत", "बाद में 200%", "कुल 💎"))
                    ManagementHierarchy.hostReferenceSlabs.forEach { c ->
                        Row(
                            modifier = Modifier.fillMaxWidth().background(Color(0xFF210A47)).padding(vertical = 4.dp, horizontal = 4.dp)
                        ) {
                            TableCell(formatIndianNumber(c), Modifier.weight(1f), Color.White, true)
                            TableCell(formatIndianNumber(c), Modifier.weight(1f), MgmtTheme.Emerald)
                            TableCell(formatIndianNumber(c * 2), Modifier.weight(1f), MgmtTheme.GoldBright)
                            TableCell(formatIndianNumber(c * 3), Modifier.weight(1f), MgmtTheme.Cyan, true)
                        }
                    }
                }
            }
        }
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MgmtGoldStripHeader("13. Withdraw के नियम")
                    BulletLine("${formatIndianNumber(policy.diamondRatePerUsd)} diamonds = \$1")
                    BulletLine("Host / Agency: diamonds से withdraw request भेजें।")
                    BulletLine("Manager / SA / Admin / BD: महीने के commission diamonds से request भेजें।")
                    BulletLine("Main Admin request को Approve या Reject करता है।")
                }
            }
        }
    }
}

@Composable
internal fun TargetTableHeader(cols: List<String>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MgmtTheme.Gold)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        cols.forEachIndexed { idx, label ->
            val w = when {
                cols.size == 5 && idx == 0 -> if (label == "Lv") 0.45f else 0.9f
                cols.size == 5 && idx == 1 -> 1.35f
                cols.size == 5 && idx == 2 -> if (label == "Comm") 0.7f else 1.1f
                cols.size == 5 && idx == 3 -> 1.25f
                cols.size == 5 && idx == 4 -> 0.9f
                else -> 1f
            }
            Text(
                text = label,
                color = MgmtTheme.InkDark,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(w)
            )
        }
    }
}

@Composable
internal fun TableCell(text: String, modifier: Modifier, color: Color, bold: Boolean = false) {
    Text(
        text = text,
        color = color,
        fontSize = 9.sp,
        fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        lineHeight = 11.sp,
        modifier = modifier
    )
}

@Composable
private fun PolicySummaryLine(role: String, min: String, comm: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MgmtTheme.CardBgAlt)
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(role, color = MgmtTheme.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Text(min, color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        Text(comm, color = MgmtTheme.Emerald, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.2f), textAlign = TextAlign.End)
    }
}

@Composable
private fun GuidePairRow(role: String, allowed: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MgmtTheme.CardBgAlt)
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(role, color = MgmtTheme.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, modifier = Modifier.weight(0.9f))
        Text(allowed, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.4f), textAlign = TextAlign.End)
    }
}

@Composable
private fun BulletLine(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MgmtTheme.CardBgAlt,
        border = BorderStroke(0.8.dp, MgmtTheme.Gold.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("• $text", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
    }
}
