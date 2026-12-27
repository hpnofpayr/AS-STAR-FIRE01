package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import com.example.R
import com.example.ui.components.RoleIdentityBadgesRow
import com.example.ui.components.RoleMedalArtwork
import com.example.ui.components.RoleTagArtwork
import com.example.ui.components.roleMedalDrawableRes
import com.example.ui.components.roleTagDrawableRes
import androidx.compose.material3.TextButton
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AvatarFrame
import com.example.data.GiftDirection
import com.example.data.GiftTransaction
import com.example.data.UserProfile
import com.example.data.xpForNextLevel
import com.example.ui.components.AnimatedGoldFrameAvatar
import com.example.ui.components.GoldenCrownGraphic
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipGoldBorderBrush
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldCard
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipGoldRoyal
import com.example.ui.components.VipLevelPill
import com.example.ui.components.VipObsidianBackdrop
import com.example.ui.components.VipTextMuted
import com.example.ui.components.formatCompactNumber
import com.example.ui.components.formatExpiryDate
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    giftHistoryState: UiState<List<GiftTransaction>>,
    isBusy: Boolean,
    profileSyncing: Boolean = false,
    onRetryProfile: () -> Unit = {},
    onClaimDailyBonus: (((Boolean, String) -> Unit)?) -> Unit,
    onUpdateProfile: (String, String, () -> Unit) -> Unit,
    onSelectFrame: (AvatarFrame) -> Unit,
    onOpenStore: () -> Unit,
    onOpenVip: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenResellers: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenRanks: () -> Unit,
    onOpenMoments: () -> Unit,
    onOpenCp: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenManagerPanel: () -> Unit = {},
    onOpenEditProfile: () -> Unit = {},
    onOpenInventory: () -> Unit = {},
    onOpenAdminAssets: () -> Unit = {},
    onOpenHostRoom: () -> Unit = {},
    onOpenFaceVerify: () -> Unit = {},
    onBackToHome: () -> Unit,
    isAdmin: Boolean = false,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showGiftHistoryDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var notifEnabled by remember { mutableStateOf(true) }
    var soundEnabled by remember { mutableStateOf(true) }

    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val claimedToday = profile?.lastDailyClaimDay == today
    val activeFrame = profile?.safeFrame ?: AvatarFrame.GOLD
    val dailyBonus = profile?.dailyBonusCoins ?: 500L
    val displayId = profile?.displayId ?: "100001"
    val level = profile?.safeLevel ?: 1
    val xpProgress = ((profile?.xp ?: 0L) % 250L).toFloat() / 250f
    val wealthLv = profile?.computedWealthLevel ?: 1
    val charmLv = profile?.computedCharmLevel ?: 1
    val vipLevel = profile?.vipLevel ?: 0L
    val svipLevel = profile?.svipLevel ?: 0L
    val genderIcon = when (profile?.gender?.lowercase()) {
        "male" -> "♂"
        "female" -> "♀"
        else -> "✦"
    }

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().statusBarsPadding()
        ) {
            // 1. Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = onBackToHome, modifier = Modifier.testTag("profile_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VipGoldBright)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "VIP PROFILE",
                            style = MaterialTheme.typography.titleLarge,
                            color = VipGoldHighlight,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "RIVA LIVE · Royal Gold 3D",
                            fontSize = 10.sp,
                            color = VipTextMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = { showSettingsDialog = true }, modifier = Modifier.testTag("profile_settings_gear")) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = VipGoldBright)
                    }
                }
            }

            // 2. Main Hero Profile Card (Animated Frame + Crown + Username + ID + Flag + Gender + Bio)
            item {
                VipGoldCard(borderWidth = 1.6.dp, contentPadding = 16.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedGoldFrameAvatar(
                                avatarUrl = profile?.avatarUrl.orEmpty(),
                                name = profile?.displayName ?: "VIP Star",
                                frame = activeFrame,
                                size = 78.dp,
                                onClick = onOpenEditProfile
                            )
                            GoldenCrownGraphic(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-6).dp)
                                    .size(width = 44.dp, height = 26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile?.displayName ?: "VIP Star",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = VipGoldHighlight,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                IconButton(
                                    onClick = onOpenEditProfile,
                                    modifier = Modifier.testTag("profile_edit_name_button")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = VipGoldBright, modifier = Modifier.size(18.dp))
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        clipboard.setText(AnnotatedString(displayId))
                                        onShowMessage("User ID $displayId copied!")
                                    }
                                    .padding(vertical = 2.dp)
                                    .testTag("profile_copy_id")
                            ) {
                                Text("ID: $displayId", style = MaterialTheme.typography.labelMedium, color = VipGoldBright, fontWeight = FontWeight.Bold)
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy ID", tint = VipTextMuted, modifier = Modifier.size(13.dp))
                                Text("${profile?.countryFlag ?: "🇮🇳"} ${profile?.country ?: "India"}  $genderIcon", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                VipLevelPill("VIP $vipLevel", VipGoldBright)
                                VipLevelPill("SVIP $svipLevel", Color(0xFFFFB74D))
                                VipLevelPill("Lv.$level", Color(0xFFE5B84B))
                            }
                            RoleIdentityBadgesRow(
                                activeTag = profile?.activeTag,
                                activeBadge = profile?.activeBadge,
                                isOwnerOfficial = isAdmin,
                                tagHeight = 24.dp,
                                medalSize = 34.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = profile?.bio?.ifBlank { "Tap Edit Profile to add your royal biography ✨" }
                            ?: "Tap Edit Profile to add your royal biography ✨",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (profile?.bio.isNullOrBlank()) VipTextMuted else Color.White.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().clickable { onOpenEditProfile() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    // Wealth Level, Charm Level & User XP Progress
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        LevelStatPill("WEALTH", "Lv.$wealthLv", "💎", Color(0xFF4FC3F7), Modifier.weight(1f))
                        LevelStatPill("CHARM", "Lv.$charmLv", "🔥", Color(0xFFFF8A65), Modifier.weight(1f))
                        LevelStatPill(
                            "VIP EXP",
                            if (vipLevel > 0) formatExpiryDate(profile?.vipExpiryMs ?: 0L).take(6) else "Inactive",
                            "👑",
                            VipGoldBright,
                            Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.ic_star_level),
                                contentDescription = "Level",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Level $level Progress", fontSize = 11.sp, color = VipTextMuted, fontWeight = FontWeight.SemiBold)
                        }
                        Text("${profile?.xp ?: 0L} / ${xpForNextLevel(level)} XP", fontSize = 11.sp, color = VipGoldBright, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { xpProgress.coerceIn(0.05f, 1f) },
                        color = VipGoldBright,
                        trackColor = Color(0xFF2B2214),
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                    )
                }
            }

            // 3. Medals, Badges & Personal Tags Showcase
            item {
                VipGoldCard(contentPadding = 12.dp) {
                    Text("Medals · Badges · Personal Tags", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isAdmin) {
                            item { RoleMedalArtwork(medalKey = "OFFICIAL", size = 54.dp) }
                        }
                        if (roleMedalDrawableRes(profile?.activeBadge) != null &&
                            !(isAdmin && profile?.activeBadge.equals("OFFICIAL", ignoreCase = true))
                        ) {
                            item { RoleMedalArtwork(medalKey = profile?.activeBadge, size = 54.dp) }
                        }
                        if (roleTagDrawableRes(profile?.activeTag) != null) {
                            item { RoleTagArtwork(tagKey = profile?.activeTag, height = 34.dp) }
                        }
                        item { ShowcaseMedalChip("👑", "Gold Crown", VipGoldBright) }
                        item { ShowcaseMedalChip(profile?.safeBadge?.iconEmoji?.ifBlank { "🎙️" } ?: "🎙️", profile?.safeBadge?.label ?: "Mic Pro", Color(0xFF4FC3F7)) }
                        item { ShowcaseMedalChip("🏷️", profile?.safeTag?.label ?: "STAR HOST", Color(0xFFFF8A65)) }
                        item { ShowcaseMedalChip("🐉", "Dragon Tier", Color(0xFFE5B84B)) }
                        item { ShowcaseMedalChip("💎", "VIP Club", Color(0xFFBA68C8)) }
                    }
                }
            }

            // 4. Family & CP Relationship Dual Cards
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    VipGoldCard(
                        contentPadding = 12.dp,
                        onClick = onOpenFamily,
                        modifier = Modifier.weight(1f).testTag("profile_family_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(painter = painterResource(R.drawable.ic_star_family), contentDescription = "Family", contentScale = ContentScale.Fit, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Family", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = profile?.familyName?.ifBlank { "Join or Create" } ?: "Join or Create",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (profile?.familyId.isNullOrBlank()) "Tap to explore" else "View Hall & Chat ›",
                            fontSize = 10.sp,
                            color = VipTextMuted
                        )
                    }
                    VipGoldCard(
                        contentPadding = 12.dp,
                        onClick = onOpenCp,
                        modifier = Modifier.weight(1f).testTag("profile_cp_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(painter = painterResource(R.drawable.ic_star_cp), contentDescription = "CP", contentScale = ContentScale.Fit, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("CP Space", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = profile?.cpPartnerName?.ifBlank { "Find Partner" } ?: "Find Partner",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (profile?.cpPartnerId.isNullOrBlank()) "Send CP request" else "Couple Profile ›",
                            fontSize = 10.sp,
                            color = VipTextMuted
                        )
                    }
                }
            }

            // 5. Wallet Snapshot Bar + Daily Bonus Button
            item {
                VipGoldCard(contentPadding = 14.dp, onClick = onOpenWallet, modifier = Modifier.testTag("profile_wallet_card")) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = painterResource(R.drawable.ic_star_wallet),
                                contentDescription = "Royal Wallet",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Royal Wallet", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(painter = painterResource(R.drawable.ic_star_coins), contentDescription = "Coins", contentScale = ContentScale.Fit, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(formatCompactNumber(profile?.coins ?: 0L), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Diamond, contentDescription = "Diamonds", tint = Color(0xFF4FC3F7), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(formatCompactNumber(profile?.diamonds ?: 0L), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Image(
                                painter = painterResource(R.drawable.ic_star_task),
                                contentDescription = "Daily Bonus Task",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(28.dp)
                            )
                            VipGoldButton(
                                text = if (claimedToday) "Claimed ✓" else "+$dailyBonus",
                                enabled = !claimedToday && !isBusy,
                                testTag = "profile_daily_bonus_button",
                                onClick = { onClaimDailyBonus { _, msg -> onShowMessage(msg) } }
                            )
                        }
                    }
                }
            }

            // 6. Core Modules Grid (Custom 3D Purple & Gold Icons)
            item {
                VipGoldCard(contentPadding = 12.dp) {
                    Text("Profile Modules", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(10.dp))
                    data class ProfileModuleTile(
                        val iconRes: Int?,
                        val vectorIcon: ImageVector?,
                        val label: String,
                        val action: () -> Unit,
                    )
                    val tiles = listOf(
                        ProfileModuleTile(R.drawable.ic_star_wallet, null, "Wallet", onOpenWallet),
                        ProfileModuleTile(R.drawable.ic_star_level, null, "VIP 1-10", onOpenVip),
                        ProfileModuleTile(R.drawable.ic_star_store, null, "Store", onOpenStore),
                        ProfileModuleTile(null, Icons.Rounded.Inventory2, "Inventory", onOpenInventory),
                        ProfileModuleTile(null, Icons.Rounded.Edit, "Edit Profile", onOpenEditProfile),
                        ProfileModuleTile(R.drawable.ic_star_family, null, "Family", onOpenFamily),
                        ProfileModuleTile(R.drawable.ic_star_cp, null, "CP Couple", onOpenCp),
                        ProfileModuleTile(R.drawable.ic_star_party, null, "Rankings", onOpenRanks),
                    )
                    tiles.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            row.forEach { tile ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = VipCardDarkElevated,
                                    border = BorderStroke(1.dp, VipGoldDeep.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(74.dp)
                                        .clickable(onClick = tile.action)
                                        .testTag("profile_tile_${tile.label.lowercase().replace(" ", "_")}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxSize().padding(4.dp)
                                    ) {
                                        if (tile.iconRes != null) {
                                            Image(
                                                painter = painterResource(tile.iconRes),
                                                contentDescription = tile.label,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(34.dp)
                                            )
                                        } else if (tile.vectorIcon != null) {
                                            Icon(tile.vectorIcon, contentDescription = tile.label, tint = VipGoldBright, modifier = Modifier.size(26.dp))
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(tile.label, fontSize = 10.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. Management & Support Menu Rows
            item {
                VipGoldCard(contentPadding = 10.dp) {
                    ProfileGoldRow(Icons.Rounded.CardGiftcard, "Gift & Coin History", "View all records", { showGiftHistoryDialog = true }, "profile_row_gifts", iconRes = R.drawable.ic_star_coins)
                    ProfileGoldRow(Icons.Rounded.Redeem, "Events & Grand Fest", "Live rewards & PK", onOpenEvents, "profile_row_events", iconRes = R.drawable.ic_star_party)
                    ProfileGoldRow(Icons.Rounded.VerifiedUser, "Reseller Center", "Recharge & coin sellers", onOpenResellers, "profile_row_reseller", iconRes = R.drawable.ic_star_support)
                    ProfileGoldRow(Icons.Rounded.ManageAccounts, "Manager Panel", "Hierarchy & roles", onOpenManagerPanel, "profile_row_manager", iconRes = R.drawable.ic_star_family)
                    if (isAdmin) {
                        ProfileGoldRow(Icons.Rounded.AutoAwesome, "Admin Asset Studio", "Publish PNG/GIF/APNG/SVG live", onOpenAdminAssets, "profile_row_admin_assets", iconRes = R.drawable.ic_star_store)
                        ProfileGoldRow(Icons.Rounded.AdminPanelSettings, "Owner Panel (Admin)", "ID 100001 · Full control", onOpenAdminPanel, "profile_row_admin", iconRes = R.drawable.ic_star_system)
                    }
                    ProfileGoldRow(
                        icon = Icons.Rounded.VerifiedUser,
                        title = "Face Verification (Host KYC)",
                        subtitle = if (profile?.faceVerified == true) "Verified ✓ · 1 Face = 1 ID Locked" else "Required for Hosting · Verify Now",
                        onClick = onOpenFaceVerify,
                        tag = "profile_row_face_verify",
                        iconRes = R.drawable.ic_star_qr
                    )
                    ProfileGoldRow(Icons.Rounded.Settings, "Settings", "Security, audio & account", { showSettingsDialog = true }, "profile_row_settings", iconRes = R.drawable.ic_star_settings)
                    ProfileGoldRow(Icons.Rounded.Help, "Help & Support", "FAQ & assistance", { showHelpDialog = true }, "profile_row_help", iconRes = R.drawable.ic_star_help)
                }
            }
        }
    }

    if (showGiftHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showGiftHistoryDialog = false },
            containerColor = VipCardDarkElevated,
            title = { Text("Transaction & Gift History", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = {
                val items = (giftHistoryState as? UiState.Success)?.data.orEmpty()
                if (items.isEmpty()) {
                    Text("No records yet. Play games, send gifts, or claim daily bonus!", color = VipTextMuted)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items.take(8).forEach { tx ->
                            val isCredit = tx.direction in listOf(GiftDirection.BONUS.name, GiftDirection.GAME_WIN.name, GiftDirection.EXCHANGE_IN.name)
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(tx.giftName, color = Color.White, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text(
                                    text = "${if (isCredit) "+" else "-"}${tx.coinCost}",
                                    color = if (isCredit) StarFireEmerald else StarFireCoral,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGiftHistoryDialog = false }) { Text("Close", color = VipGoldBright) }
            }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = VipCardDarkElevated,
            title = { Text("Settings", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Notifications", color = Color.White)
                        Switch(checked = notifEnabled, onCheckedChange = { notifEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = VipGoldHighlight, checkedTrackColor = VipGoldRoyal))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Sound & Vibration", color = Color.White)
                        Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = VipGoldHighlight, checkedTrackColor = VipGoldRoyal))
                    }
                    OutlinedButton(
                        onClick = {
                            showSettingsDialog = false
                            onOpenEditProfile()
                        },
                        border = BorderStroke(1.dp, VipGoldRoyal),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Edit Profile Info", color = VipGoldBright) }
                    OutlinedButton(
                        onClick = {
                            showSettingsDialog = false
                            onShowMessage("Cache cleared successfully.")
                        },
                        border = BorderStroke(1.dp, VipGoldDeep),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Clear Cache", color = Color.White) }
                    Button(
                        onClick = {
                            showSettingsDialog = false
                            onSignOut()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StarFireCoral),
                        modifier = Modifier.fillMaxWidth().testTag("profile_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign Out", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) { Text("Done", color = VipGoldBright) }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = VipCardDarkElevated,
            title = { Text("Help & Support", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Need assistance with VIP/SVIP 1-10, Wallet withdrawals, Family roles, or CP relationships? Contact support via our official panel. Note: Real-money top-ups and withdrawals require server-side verification in production.",
                    color = VipTextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = { TextButton(onClick = { showHelpDialog = false }) { Text("OK", color = VipGoldBright) } }
        )
    }
}

@Composable
private fun LevelStatPill(label: String, value: String, emoji: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = VipCardDarkElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
            Text("$emoji $label", fontSize = 9.sp, color = VipTextMuted, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(value, fontSize = 12.sp, color = accent, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

@Composable
private fun ShowcaseMedalChip(emoji: String, label: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = VipCardDarkElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(emoji, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun ProfileGoldRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String,
    iconRes: Int? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.radialGradient(listOf(VipGoldRoyal.copy(alpha = 0.28f), Color.Transparent)))
        ) {
            if (iconRes != null) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(36.dp)
                )
            } else {
                Icon(icon, contentDescription = title, tint = VipGoldBright, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 11.sp, color = VipTextMuted)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = VipGoldRoyal)
    }
}
