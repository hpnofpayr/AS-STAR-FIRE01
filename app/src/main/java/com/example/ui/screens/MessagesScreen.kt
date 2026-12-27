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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GiftDirection
import com.example.data.GiftTransaction
import com.example.data.UserProfile
import com.example.ui.components.RoyalCastleBackdrop
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireCyan
import com.example.ui.theme.StarFireEmerald
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireOutline
import com.example.ui.theme.StarFireTextSecondary

enum class MessageCategory(val label: String) {
    OFFICIAL("Official Notification"),
    SYSTEM("System Notification"),
}

data class AppNoticeItem(
    val id: String,
    val category: MessageCategory,
    val title: String,
    val body: String,
    val timeLabel: String,
    val icon: ImageVector,
    val accent: Color,
    val actionTarget: NoticeAction = NoticeAction.NONE,
)

enum class NoticeAction { NONE, EVENTS, WALLET, VIP, FAMILY }

@Composable
fun MessagesScreen(
    profile: UserProfile?,
    giftHistoryState: UiState<List<GiftTransaction>>,
    readNoticeIds: Set<String>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: (List<String>) -> Unit,
    onOpenEvents: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenVip: () -> Unit,
    onOpenFamily: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(MessageCategory.OFFICIAL) }
    val txList = (giftHistoryState as? UiState.Success)?.data.orEmpty()
    val level = profile?.safeLevel ?: 1

    val notices = remember(level, txList) {
        buildList {
            add(
                AppNoticeItem(
                    id = "off_grand_event",
                    category = MessageCategory.OFFICIAL,
                    title = "Grand Event is Live Now!",
                    body = "Join New Year 2027 Grand Party and win big prizes, coins & SVIP perks.",
                    timeLabel = "2h ago",
                    icon = Icons.Rounded.Campaign,
                    accent = Color(0xFFFF8F00),
                    actionTarget = NoticeAction.EVENTS
                )
            )
            add(
                AppNoticeItem(
                    id = "off_vip_club",
                    category = MessageCategory.OFFICIAL,
                    title = "VIP & SVIP Privileges Active",
                    body = "Enjoy daily bonus coins up to +1,000, crown frames, and royal entry glows.",
                    timeLabel = "3h ago",
                    icon = Icons.Rounded.WorkspacePremium,
                    accent = StarFireGold,
                    actionTarget = NoticeAction.VIP
                )
            )
            add(
                AppNoticeItem(
                    id = "off_family_event",
                    category = MessageCategory.OFFICIAL,
                    title = "Family Event Starting Soon",
                    body = "Be ready with your Star Fire family for team PK showdowns!",
                    timeLabel = "1d ago",
                    icon = Icons.Rounded.Groups,
                    accent = Color(0xFFFFC107),
                    actionTarget = NoticeAction.FAMILY
                )
            )
            add(
                AppNoticeItem(
                    id = "sys_level_status",
                    category = MessageCategory.SYSTEM,
                    title = "Your Level: Lv.$level",
                    body = "Keep hosting rooms, sending gifts, and winning party games to level up faster!",
                    timeLabel = "Now",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = Color(0xFFE040FB),
                )
            )
            add(
                AppNoticeItem(
                    id = "sys_device_lock",
                    category = MessageCategory.SYSTEM,
                    title = "Account Security Active",
                    body = "Single-Device Login Protection & 1-Year Stay-Signed-In enabled via Google.",
                    timeLabel = "1d ago",
                    icon = Icons.Rounded.Security,
                    accent = StarFireEmerald,
                )
            )
            txList.take(5).forEachIndexed { idx, tx ->
                val dir = GiftDirection.safeValueOf(tx.direction)
                val isGain = dir == GiftDirection.BONUS || dir == GiftDirection.GAME_WIN || dir == GiftDirection.EXCHANGE_IN
                add(
                    AppNoticeItem(
                        id = "tx_${tx.id.ifBlank { idx.toString() }}",
                        category = MessageCategory.SYSTEM,
                        title = if (isGain) "You received ${tx.coinCost} Coins" else "${tx.giftName} (${tx.coinCost} Coins)",
                        body = if (tx.counterpartyName.isNotBlank()) "${tx.giftName} · ${tx.counterpartyName}" else "Recorded in My Wallet ledger",
                        timeLabel = "Recent",
                        icon = Icons.Rounded.MonetizationOn,
                        accent = if (isGain) StarFireGold else StarFireCyan,
                        actionTarget = NoticeAction.WALLET
                    )
                )
            }
            add(
                AppNoticeItem(
                    id = "sys_app_update",
                    category = MessageCategory.SYSTEM,
                    title = "AS Star Fire v1.0 Ready",
                    body = "All live rooms, Google Sign-In, wallet, VIP & games synced with cloud.",
                    timeLabel = "2d ago",
                    icon = Icons.Rounded.NotificationsActive,
                    accent = Color(0xFFFFB74D),
                )
            )
        }
    }

    val filtered = notices.filter { it.category == activeTab }
    val allIds = notices.map { it.id }

    Box(modifier = modifier.fillMaxSize()) {
        RoyalCastleBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header: Diamond | Messages | Mark All Read
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFFE040FB), modifier = Modifier.size(26.dp))
                Text(
                    text = "Messages",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(
                    onClick = { onMarkAllRead(allIds) },
                    modifier = Modifier.testTag("messages_mark_all_read")
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = "Mark all read", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            // Segmented Tabs: Official Notification | System Notification
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                MessageCategory.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                        border = BorderStroke(
                            width = if (selected) 1.4.dp else 1.dp,
                            color = if (selected) Color(0xFFFFE57F) else StarFireOutline.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) Brush.horizontalGradient(listOf(Color(0xFF7B1FA2), Color(0xFFD500F9)))
                                else Brush.horizontalGradient(listOf(Color(0xFF1D0E47), Color(0xFF170B38)))
                            )
                            .clickable { activeTab = tab }
                            .testTag("messages_tab_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { notice ->
                    val isRead = readNoticeIds.contains(notice.id)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(
                            1.2.dp,
                            if (isRead) StarFireOutline.copy(alpha = 0.55f) else StarFireGold.copy(alpha = 0.8f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF28125E), Color(0xFF180B3B))))
                            .clickable {
                                onMarkRead(notice.id)
                                when (notice.actionTarget) {
                                    NoticeAction.EVENTS -> onOpenEvents()
                                    NoticeAction.WALLET -> onOpenWallet()
                                    NoticeAction.VIP -> onOpenVip()
                                    NoticeAction.FAMILY -> onOpenFamily()
                                    NoticeAction.NONE -> Unit
                                }
                            }
                            .testTag("notice_item_${notice.id}")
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
                                    .background(notice.accent.copy(alpha = 0.22f))
                                    .border(1.dp, notice.accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            ) {
                                Icon(notice.icon, contentDescription = null, tint = notice.accent, modifier = Modifier.size(26.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = notice.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = notice.timeLabel,
                                        fontSize = 11.sp,
                                        color = StarFireTextSecondary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = notice.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StarFireTextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!isRead) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFFF1744))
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
}
