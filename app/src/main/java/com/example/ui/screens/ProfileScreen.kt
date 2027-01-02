package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvatarFrame
import com.example.data.GiftDirection
import com.example.data.GiftTransaction
import com.example.data.UserProfile
import com.example.data.xpForNextLevel
import com.example.ui.components.AnimatedGoldFrameAvatar
import com.example.ui.components.RoleIdentityBadgesRow
import com.example.ui.components.RoleMedalArtwork
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipGoldRoyal
import com.example.ui.components.VipObsidianBackdrop
import com.example.ui.components.VipTextMuted
import com.example.ui.components.formatCompactNumber
import com.example.ui.components.roleMedalDrawableRes
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val RoyalGoldBorder = Color(0xFFF0C24B)
private val RoyalCardWhite = Color(0xFFFFFDF7)
private val RoyalInkDark = Color(0xFF1F1604)
private val RoyalInkMuted = Color(0xFF6B5D3F)

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    giftHistoryState: UiState<List<GiftTransaction>>,
    isBusy: Boolean,
    profileSyncing: Boolean = false,
    friendsCount: Int = 0,
    followingCount: Int = 0,
    followersCount: Int = 0,
    visitorsCount: Int = 0,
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
    onOpenCoinTrading: () -> Unit = {},
    isCoinSeller: Boolean = false,
    onOpenPrivacyCenter: () -> Unit = {},
    onBackToHome: () -> Unit,
    isAdmin: Boolean = false,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("as_star_fire_prefs", Context.MODE_PRIVATE) }
    var showGiftHistoryDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var notifEnabled by remember { mutableStateOf(prefs.getBoolean("notif_enabled", true)) }
    var soundEnabled by remember { mutableStateOf(prefs.getBoolean("sound_enabled", true)) }

    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val activeFrame = profile?.safeFrame ?: AvatarFrame.GOLD
    val displayId = profile?.displayId ?: "100001"
    val level = profile?.safeLevel ?: 1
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
        // Golden Palace Arch backdrop smoothly fading into crisp ivory/white
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 1. Royal Header ("My Profile" over golden palace top)
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, RoyalGoldBorder),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(onClick = onBackToHome, modifier = Modifier.testTag("profile_back_button")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RoyalInkDark)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "My Profile",
                            style = MaterialTheme.typography.headlineSmall,
                            color = RoyalInkDark,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.65f))
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, RoyalGoldBorder),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(onClick = { showSettingsDialog = true }, modifier = Modifier.testTag("profile_settings_gear")) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = RoyalInkDark)
                        }
                    }
                }
            }

            // 2. Royal White & Gold Bordered Profile Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = RoyalCardWhite,
                    border = BorderStroke(2.dp, Brush.linearGradient(listOf(Color(0xFFFFDF73), Color(0xFFD9A326), Color(0xFFFFEA9F)))),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth().testTag("profile_hero_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Top Row: Framed Avatar + Name + ID Pill + Chevron + Level Pills + Real Role Tags
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(92.dp)) {
                                AnimatedGoldFrameAvatar(
                                    avatarUrl = profile?.avatarUrl.orEmpty(),
                                    name = profile?.displayName ?: "Star Fire User",
                                    frame = activeFrame,
                                    size = 84.dp,
                                    onClick = onOpenEditProfile
                                )
                                if (svipLevel > 0 || vipLevel > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (svipLevel > 0) Color(0xFF6A1B9A) else Color(0xFFC77800),
                                        border = BorderStroke(1.2.dp, Color(0xFFFFE57F)),
                                        modifier = Modifier.align(Alignment.BottomCenter).offset(y = 2.dp)
                                    ) {
                                        Text(
                                            text = if (svipLevel > 0) "SVIP$svipLevel" else "VIP$vipLevel",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = profile?.displayName ?: "Star Fire User",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = RoyalInkDark,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = onOpenEditProfile,
                                        modifier = Modifier.testTag("profile_edit_name_button")
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = "Edit profile",
                                            tint = Color(0xFF7B2FF7),
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }

                                // Gold ID pill with copy button
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFFFFF1BD),
                                    border = BorderStroke(1.dp, Color(0xFFE5B53A)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            clipboard.setText(AnnotatedString(displayId))
                                            onShowMessage("User ID $displayId copied!")
                                        }
                                        .testTag("profile_copy_id")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "ID: $displayId",
                                            fontSize = 12.sp,
                                            color = Color(0xFF734800),
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            Icons.Rounded.ContentCopy,
                                            contentDescription = "Copy ID",
                                            tint = Color(0xFF9C6500),
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }

                                // Level Chips Row (Gender/Country + Lv.X + Wealth Lv.X)
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    CompactGradientPill(
                                        text = "$genderIcon ${profile?.countryFlag ?: "🇮🇳"}",
                                        colors = listOf(Color(0xFF9C27B0), Color(0xFF6A1B9A))
                                    )
                                    CompactGradientPill(
                                        text = "💎 Lv.$level",
                                        colors = listOf(Color(0xFF26C6DA), Color(0xFF00838F))
                                    )
                                    CompactGradientPill(
                                        text = "👑 W.Lv.$wealthLv",
                                        colors = listOf(Color(0xFFFFB300), Color(0xFF8C5D00))
                                    )
                                }

                                // Real Official / Role / Tag Artwork (zero fake Demo badges)
                                RoleIdentityBadgesRow(
                                    activeTag = profile?.activeTag,
                                    activeBadge = profile?.activeBadge,
                                    isOwnerOfficial = isAdmin,
                                    tagHeight = 22.dp,
                                    medalSize = 30.dp
                                )
                            }
                        }

                        // Colored Quick Tag Pills Row (Family, CP, Charm, Country, VIP)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                QuickActionPill(
                                    icon = Icons.Rounded.Groups,
                                    label = profile?.familyName?.takeIf { it.isNotBlank() }?.take(10) ?: "Family",
                                    colors = listOf(Color(0xFF9C27FF), Color(0xFF6200EA)),
                                    onClick = onOpenFamily,
                                    tag = "profile_family_card"
                                )
                            }
                            item {
                                QuickActionPill(
                                    icon = Icons.Rounded.Favorite,
                                    label = if (profile?.cpPartnerId.isNullOrBlank()) "CP" else profile?.cpPartnerName?.take(8) ?: "CP",
                                    colors = listOf(Color(0xFFFF4081), Color(0xFFD81B60)),
                                    onClick = onOpenCp,
                                    tag = "profile_cp_card"
                                )
                            }
                            item {
                                QuickActionPill(
                                    icon = Icons.Rounded.Star,
                                    label = "Charm $charmLv",
                                    colors = listOf(Color(0xFFD4A017), Color(0xFF9B6B00)),
                                    onClick = onOpenRanks,
                                    tag = "profile_charm_pill"
                                )
                            }
                            item {
                                QuickActionPill(
                                    icon = Icons.Rounded.Public,
                                    label = profile?.country?.ifBlank { "Global" }?.take(10) ?: "Global",
                                    colors = listOf(Color(0xFF2196F3), Color(0xFF1565C0)),
                                    onClick = onOpenEditProfile,
                                    tag = "profile_region_pill"
                                )
                            }
                            item {
                                QuickActionPill(
                                    icon = Icons.Rounded.WorkspacePremium,
                                    label = if (vipLevel > 0) "VIP $vipLevel" else "VIP",
                                    colors = listOf(Color(0xFFFF9800), Color(0xFFEF6C00)),
                                    onClick = onOpenVip,
                                    tag = "profile_vip_pill"
                                )
                            }
                        }

                        // 7-Slot Medal Showcase Strip (Real earned medals + golden + empty slots)
                        val earnedMedals = remember(isAdmin, profile?.activeBadge, svipLevel, vipLevel) {
                            buildList<String> {
                                if (isAdmin) add("OFFICIAL")
                                val activeKey = profile?.activeBadge.orEmpty()
                                if (activeKey.isNotBlank() && roleMedalDrawableRes(activeKey) != null && activeKey !in this) {
                                    add(activeKey)
                                }
                                if (svipLevel > 0) add("SVIP_$svipLevel")
                                if (vipLevel > 0) add("VIP_$vipLevel")
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (slotIdx in 0 until 7) {
                                val medal = earnedMedals.getOrNull(slotIdx)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (medal != null) Color(0xFFFFF8DC) else Color(0xFFFFF4CC),
                                    border = BorderStroke(1.dp, if (medal != null) Color(0xFFE5B53A) else Color(0xFFF3DC8D)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clickable { if (medal != null) onOpenInventory() else onOpenStore() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        when {
                                            medal != null && roleMedalDrawableRes(medal) != null ->
                                                RoleMedalArtwork(medalKey = medal, size = 38.dp)
                                            medal != null && medal.startsWith("SVIP_") ->
                                                Text("🛡️", fontSize = 20.sp)
                                            medal != null && medal.startsWith("VIP_") ->
                                                Text("👑", fontSize = 20.sp)
                                            else ->
                                                Icon(
                                                    Icons.Rounded.Add,
                                                    contentDescription = "Add medal",
                                                    tint = Color(0xFFC58A10),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                        }
                                    }
                                }
                            }
                        }

                        // 4-Column Social Stats (Friend | Follow | Followers | Visitors)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                        ) {
                            ProfileStatCol(friendsCount.toString(), "Friend", Modifier.weight(1f), onOpenCp)
                            StatDivider()
                            ProfileStatCol(followingCount.toString(), "Follow", Modifier.weight(1f), onOpenMoments)
                            StatDivider()
                            ProfileStatCol(followersCount.toString(), "Followers", Modifier.weight(1f), onOpenRanks)
                            StatDivider()
                            ProfileStatCol(visitorsCount.toString(), "Visitors", Modifier.weight(1f), onOpenMoments)
                        }
                    }
                }
            }

            // 3. Three Vibrant Feature Cards: Wallet (Gold) | Noble (Crimson) | SVIP (Emerald)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    VibrantFeatureSquare(
                        title = "Wallet",
                        badgeText = formatCompactNumber(profile?.coins ?: 0L),
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFD49613))),
                        iconRes = R.drawable.ic_star_coins,
                        fallbackIcon = Icons.Rounded.Star,
                        onClick = onOpenWallet,
                        tag = "profile_wallet_card",
                        modifier = Modifier.weight(1f)
                    )
                    VibrantFeatureSquare(
                        title = "Noble",
                        badgeText = if (vipLevel > 0) "Noble $vipLevel" else "Join VIP",
                        brush = Brush.verticalGradient(listOf(Color(0xFFFF3355), Color(0xFFB5001E))),
                        iconRes = R.drawable.ic_star_level,
                        fallbackIcon = Icons.Rounded.WorkspacePremium,
                        onClick = onOpenVip,
                        tag = "profile_noble_card",
                        modifier = Modifier.weight(1f)
                    )
                    VibrantFeatureSquare(
                        title = "SVIP",
                        badgeText = if (svipLevel > 0) "SVIP $svipLevel" else "Unlock",
                        brush = Brush.verticalGradient(listOf(Color(0xFF009B64), Color(0xFF005C3B))),
                        iconRes = R.drawable.ic_star_party,
                        fallbackIcon = Icons.Rounded.AutoAwesome,
                        onClick = onOpenVip,
                        tag = "profile_svip_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Four-Icon Rounded White/Gold Shortcut Bar (Ranking | My Store | Backpack | Referral)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = RoyalCardWhite,
                    border = BorderStroke(1.4.dp, Color(0xFFF3DFA2)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp)
                    ) {
                        QuickBarIcon(
                            icon = Icons.Rounded.EmojiEvents,
                            tint = Color(0xFFE69A00),
                            bg = Color(0xFFFFF3CC),
                            label = "Ranking",
                            tag = "profile_tile_rankings",
                            onClick = onOpenRanks,
                            modifier = Modifier.weight(1f)
                        )
                        QuickBarIcon(
                            icon = Icons.Rounded.Storefront,
                            tint = Color(0xFFFF6D00),
                            bg = Color(0xFFFFE5D4),
                            label = "My Store",
                            tag = "profile_tile_store",
                            onClick = onOpenStore,
                            modifier = Modifier.weight(1f)
                        )
                        QuickBarIcon(
                            icon = Icons.Rounded.Backpack,
                            tint = Color(0xFFFF1E8E),
                            bg = Color(0xFFFFDFF0),
                            label = "Backpack",
                            tag = "profile_tile_inventory",
                            onClick = onOpenInventory,
                            modifier = Modifier.weight(1f)
                        )
                        QuickBarIcon(
                            icon = Icons.Rounded.GroupAdd,
                            tint = Color(0xFFE91E63),
                            bg = Color(0xFFFFE0EA),
                            label = "Referral",
                            tag = "profile_tile_referral",
                            onClick = {
                                clipboard.setText(AnnotatedString(displayId))
                                onShowMessage("Referral ID $displayId copied! Share with friends.")
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 5. All Existing Management & Utility Rows (White & Gold Cards)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = RoyalCardWhite,
                    border = BorderStroke(1.2.dp, Color(0xFFEED282)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        ProfileLightRow(Icons.Rounded.CardGiftcard, "Gift & Coin History", "View all records", { showGiftHistoryDialog = true }, "profile_row_gifts", iconRes = R.drawable.ic_star_coins)
                        ProfileLightRow(Icons.Rounded.Redeem, "Events & Grand Fest", "Live rewards & PK", onOpenEvents, "profile_row_events", iconRes = R.drawable.ic_star_party)
                        ProfileLightRow(Icons.Rounded.VerifiedUser, "Reseller Center", "Recharge & coin sellers", onOpenResellers, "profile_row_reseller", iconRes = R.drawable.ic_star_support)
                        val showCoinTrading = isAdmin || isCoinSeller ||
                            profile?.activeTag?.equals("COIN_SELLER", ignoreCase = true) == true ||
                            profile?.activeBadge?.equals("COIN_SELLER", ignoreCase = true) == true
                        if (showCoinTrading) {
                            ProfileLightRow(
                                icon = Icons.Rounded.SwapHoriz,
                                title = "Coin Trading",
                                subtitle = "Send coins & review withdrawals",
                                onClick = onOpenCoinTrading,
                                tag = "profile_row_coin_trading",
                                iconRes = R.drawable.ic_star_coins
                            )
                        }
                        ProfileLightRow(Icons.Rounded.ManageAccounts, "Manager Panel", "Hierarchy & roles", onOpenManagerPanel, "profile_row_manager", iconRes = R.drawable.ic_star_family)
                        if (isAdmin) {
                            ProfileLightRow(Icons.Rounded.AutoAwesome, "Admin Asset Studio", "Publish PNG/GIF/APNG/SVG live", onOpenAdminAssets, "profile_row_admin_assets", iconRes = R.drawable.ic_star_store)
                            ProfileLightRow(Icons.Rounded.AdminPanelSettings, "Owner Panel (Admin)", "ID 100001 · Full control", onOpenAdminPanel, "profile_row_admin", iconRes = R.drawable.ic_star_system)
                        }
                        ProfileLightRow(
                            icon = Icons.Rounded.VerifiedUser,
                            title = "Face Verification (Host KYC)",
                            subtitle = if (profile?.faceVerified == true) "Verified ✓ · 1 Face = 1 ID Locked" else "Required for Hosting · Verify Now",
                            onClick = onOpenFaceVerify,
                            tag = "profile_row_face_verify",
                            iconRes = R.drawable.ic_star_qr
                        )
                        ProfileLightRow(
                            icon = Icons.Rounded.Shield,
                            title = "Privacy & DPDP Center",
                            subtitle = "Age Gate • Consent • 72h Breach",
                            onClick = onOpenPrivacyCenter,
                            tag = "profile_row_privacy_dpdp",
                            iconRes = R.drawable.ic_star_system
                        )
                        ProfileLightRow(Icons.Rounded.Settings, "Settings", "Security, audio & account", { showSettingsDialog = true }, "profile_row_settings", iconRes = R.drawable.ic_star_settings)
                        ProfileLightRow(Icons.Rounded.Help, "Help & Support", "FAQ & assistance", { showHelpDialog = true }, "profile_row_help", iconRes = R.drawable.ic_star_help)
                    }
                }
            }
        }
    }

    if (showGiftHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showGiftHistoryDialog = false },
            containerColor = RoyalCardWhite,
            title = { Text("Transaction & Gift History", color = RoyalInkDark, fontWeight = FontWeight.Black) },
            text = {
                val items = (giftHistoryState as? UiState.Success)?.data.orEmpty()
                if (items.isEmpty()) {
                    Text("No records yet. Play games or send gifts to see history!", color = RoyalInkMuted)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items.take(12).forEach { tx ->
                            val isCredit = tx.direction in listOf(GiftDirection.BONUS.name, GiftDirection.GAME_WIN.name, GiftDirection.EXCHANGE_IN.name)
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(tx.giftName, color = RoyalInkDark, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text(
                                    text = "${if (isCredit) "+" else "-"}${tx.coinCost}",
                                    color = if (isCredit) Color(0xFF0E7A4A) else StarFireCoral,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGiftHistoryDialog = false }) { Text("Close", color = Color(0xFF8C5D00), fontWeight = FontWeight.ExtraBold) }
            }
        )
    }

    if (showSettingsDialog) {
        ProfileSettingsDialog(
            displayId = displayId,
            notifEnabled = notifEnabled,
            soundEnabled = soundEnabled,
            onNotifChanged = {
                notifEnabled = it
                prefs.edit().putBoolean("notif_enabled", it).apply()
            },
            onSoundChanged = {
                soundEnabled = it
                prefs.edit().putBoolean("sound_enabled", it).apply()
            },
            onOpenEditProfile = onOpenEditProfile,
            onShowMessage = onShowMessage,
            onSignOut = onSignOut,
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = RoyalCardWhite,
            title = { Text("Help & Support", color = RoyalInkDark, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Need assistance with VIP/SVIP, Wallet withdrawals, Family roles, Live Voice Rooms, or CP relationships?",
                        color = RoyalInkMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Official Support: asfsocialdreamhubpvtltd@gmail.com",
                        color = Color(0xFF8C5D00),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showHelpDialog = false }) { Text("OK", color = Color(0xFF8C5D00), fontWeight = FontWeight.ExtraBold) } }
        )
    }
}

@Composable
private fun CompactGradientPill(text: String, colors: List<Color>) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(colors))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = text, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    colors: List<Color>,
    onClick: () -> Unit,
    tag: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(colors))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tag)
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun ProfileStatCol(value: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color(0xFF4321D6))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7B2FF7))
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(26.dp)
            .background(Color(0xFFF0DC9A))
    )
}

@Composable
private fun VibrantFeatureSquare(
    title: String,
    badgeText: String,
    brush: Brush,
    iconRes: Int,
    fallbackIcon: ImageVector,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.8.dp, Color(0xFFFFE57F)),
        shadowElevation = 5.dp,
        modifier = modifier
            .height(114.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(brush)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Black, maxLines = 1)
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickBarIcon(
    icon: ImageVector,
    tint: Color,
    bg: Color,
    label: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(bg)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF5D13E7),
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileLightRow(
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
                .background(Color(0xFFFFF5D6))
                .border(1.dp, Color(0xFFF0D47E), RoundedCornerShape(12.dp))
        ) {
            if (iconRes != null) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(34.dp)
                )
            } else {
                Icon(icon, contentDescription = title, tint = Color(0xFF9E6B00), modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = RoyalInkDark, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 11.sp, color = RoyalInkMuted)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFFC59318))
    }
}
