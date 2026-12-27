package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

/** Maps role/tag keys to the user's transparent-background role tag PNG drawables. */
@DrawableRes
fun roleTagDrawableRes(key: String?): Int? = when (key?.trim()?.uppercase()) {
    "MANAGER" -> R.drawable.tag_manager
    "SUPER_ADMIN", "SUPER ADMIN" -> R.drawable.tag_super_admin
    "ADMIN" -> R.drawable.tag_admin
    "BD" -> R.drawable.tag_bd
    "AGENCY", "AGENT" -> R.drawable.tag_agency
    "COIN_SELLER", "COIN SELLER", "COINSELLER", "RESELLER" -> R.drawable.tag_coin_seller
    "CS" -> R.drawable.tag_cs
    "HOST" -> R.drawable.tag_host
    else -> null
}

/** Maps role/badge keys to the user's transparent-background role medal PNG drawables. */
@DrawableRes
fun roleMedalDrawableRes(key: String?): Int? = when (key?.trim()?.uppercase()) {
    "OFFICIAL" -> R.drawable.medal_official
    "MANAGER" -> R.drawable.medal_manager
    "SUPER_ADMIN", "SUPER ADMIN" -> R.drawable.medal_super_admin
    "ADMIN" -> R.drawable.medal_admin
    "BD" -> R.drawable.medal_bd
    "AGENCY", "AGENT" -> R.drawable.medal_agent
    "COIN_SELLER", "COIN SELLER", "COINSELLER", "RESELLER" -> R.drawable.medal_coin_seller
    "CS" -> R.drawable.medal_cs
    "HOST" -> R.drawable.medal_host
    "MERCHANT" -> R.drawable.medal_merchant
    else -> null
}

@Composable
fun RoleTagArtwork(
    tagKey: String?,
    height: Dp = 26.dp,
    modifier: Modifier = Modifier,
) {
    val res = roleTagDrawableRes(tagKey) ?: return
    LocalDrawableImage(
        resId = res,
        contentDescription = "${tagKey.orEmpty()} tag",
        contentScale = ContentScale.Fit,
        modifier = modifier.height(height)
    )
}

@Composable
fun RoleMedalArtwork(
    medalKey: String?,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val res = roleMedalDrawableRes(medalKey) ?: return
    LocalDrawableImage(
        resId = res,
        contentDescription = "${medalKey.orEmpty()} medal",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

/**
 * Displays the user's transparent role tag + medal strip (e.g. Official crest for the owner,
 * Manager/Super Admin/Admin/BD/Agency/Host/CS/Coin Seller/Merchant artwork).
 */
@Composable
fun RoleIdentityBadgesRow(
    activeTag: String?,
    activeBadge: String?,
    isOwnerOfficial: Boolean = false,
    tagHeight: Dp = 24.dp,
    medalSize: Dp = 30.dp,
    modifier: Modifier = Modifier,
) {
    val effectiveMedalKey = when {
        isOwnerOfficial -> "OFFICIAL"
        roleMedalDrawableRes(activeBadge) != null -> activeBadge
        else -> null
    }
    val effectiveTagKey = when {
        roleTagDrawableRes(activeTag) != null -> activeTag
        else -> null
    }
    if (effectiveMedalKey == null && effectiveTagKey == null) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        if (effectiveMedalKey != null) {
            RoleMedalArtwork(medalKey = effectiveMedalKey, size = medalSize)
        }
        if (effectiveTagKey != null) {
            RoleTagArtwork(tagKey = effectiveTagKey, height = tagHeight)
        }
    }
}
