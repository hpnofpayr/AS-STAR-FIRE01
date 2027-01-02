package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class RoomCategory(val label: String) {
    PARTY("Party"),
    MUSIC("Music"),
    GAMES("Games"),
    VIP("VIP");

    companion object {
        fun safeValueOf(raw: String?): RoomCategory =
            entries.firstOrNull { it.name == raw } ?: PARTY
    }
}

enum class RoomThemeKey(
    val label: String,
    val isFree: Boolean = true,
    val coinCost: Long = 0L,
    val isPhotoTheme: Boolean = false,
) {
    // FREE Photo Themes (User-provided royal & party backgrounds)
    LION_KING("Red Lion King", isFree = true, coinCost = 0L, isPhotoTheme = true),
    ROYAL_QUEEN("Royal Queen", isFree = true, coinCost = 0L, isPhotoTheme = true),
    GOLDEN_KING("Golden King", isFree = true, coinCost = 0L, isPhotoTheme = true),
    ROYAL_CAPE("Royal Cape", isFree = true, coinCost = 0L, isPhotoTheme = true),
    DRIVE_VIBE("Street Drive", isFree = true, coinCost = 0L, isPhotoTheme = true),

    // FREE Silk Aurora Gradient Themes
    FESTIVAL("Coral Pop", isFree = true, coinCost = 0L, isPhotoTheme = false),
    MUSIC("Sunset", isFree = true, coinCost = 0L, isPhotoTheme = false),
    LUDO("Ocean Neon", isFree = true, coinCost = 0L, isPhotoTheme = false),
    ROYAL("Royal Gold", isFree = true, coinCost = 0L, isPhotoTheme = false),

    // STORE Premium Unlockable Themes
    EMERALD_PALACE("Emerald Palace", isFree = false, coinCost = 350L, isPhotoTheme = false),
    NEON_GALAXY("Neon Galaxy", isFree = false, coinCost = 500L, isPhotoTheme = false),
    DIAMOND_STAGE("Diamond Stage", isFree = false, coinCost = 800L, isPhotoTheme = false);

    companion object {
        fun safeValueOf(raw: String?): RoomThemeKey =
            entries.firstOrNull { it.name == raw } ?: LION_KING
    }
}

enum class AvatarFrame(
    val label: String,
    val colors: List<Long>,
    val coinCost: Long = 0L,
    val isFree: Boolean = true,
) {
    NONE("Classic", listOf(0xFFE2DAF7, 0xFFC8BFE8), 0L, true),
    FLAME("Star Flame", listOf(0xFFFF3868, 0xFFFF9F1C), 0L, true),
    CYAN("Cyber Wave", listOf(0xFF00E5FF, 0xFF7B4DFF), 0L, true),
    GOLD("Royal Crown", listOf(0xFFFFD166, 0xFFF5A600), 150L, false),
    VIOLET("Neon Aurora", listOf(0xFFA855F7, 0xFFFF3868), 200L, false),
    EMERALD_DRAGON("Emerald Dragon", listOf(0xFF00C853, 0xFFFFD600), 400L, false),
    PHOENIX("Phoenix Fire", listOf(0xFFFF1744, 0xFFFF9100), 600L, false),
    DIAMOND_WINGS("Diamond Wings", listOf(0xFF80D8FF, 0xFFE040FB), 900L, false);

    companion object {
        fun safeValueOf(raw: String?): AvatarFrame =
            entries.firstOrNull { it.name == raw } ?: FLAME
    }
}

enum class ProfileTag(
    val label: String,
    val bgColorHex: Long,
    val coinCost: Long,
    val isFree: Boolean = false,
) {
    NONE("None", 0xFF8A7FA8, 0L, true),
    OFFICIAL("OFFICIAL", 0xFF1565C0, 0L, true),
    MANAGER("MANAGER", 0xFF6A1B9A, 0L, true),
    SUPER_ADMIN("SUPER ADMIN", 0xFFC62828, 0L, true),
    ADMIN("ADMIN", 0xFF4527A0, 0L, true),
    BD("BD", 0xFF0277BD, 0L, true),
    AGENCY("AGENCY", 0xFF283593, 0L, true),
    COIN_SELLER("COIN SELLER", 0xFFAD1457, 0L, true),
    CS("CS", 0xFF4A148C, 0L, true),
    HOST("HOST", 0xFFFF3868, 0L, true),
    KING("KING", 0xFFF5A600, 180L, false),
    QUEEN("QUEEN", 0xFFE040FB, 180L, false),
    OG("OG LEGEND", 0xFF00B4D8, 250L, false),
    GIFTER("TOP GIFTER", 0xFF10B981, 300L, false),
    VIP_FIRE("ROYAL FIRE", 0xFFD50000, 500L, false);

    companion object {
        fun safeValueOf(raw: String?): ProfileTag =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class ProfileBadge(
    val label: String,
    val iconEmoji: String,
    val accentHex: Long,
    val coinCost: Long,
    val isFree: Boolean = false,
) {
    NONE("None", "", 0xFF8A7FA8, 0L, true),
    OFFICIAL("Official", "👑", 0xFF1976D2, 0L, true),
    MANAGER("Manager", "🛡️", 0xFF1565C0, 0L, true),
    SUPER_ADMIN("Super Admin", "⚔️", 0xFFC62828, 0L, true),
    ADMIN("Admin", "🎖️", 0xFF1E88E5, 0L, true),
    BD("BD", "💠", 0xFF7B1FA2, 0L, true),
    AGENT("Agent", "⭐", 0xFF1565C0, 0L, true),
    AGENCY("Agency", "🏆", 0xFF1565C0, 0L, true),
    HOST("Host", "🎙️", 0xFF8E24AA, 0L, true),
    CS("CS", "🎧", 0xFF0288D1, 0L, true),
    COIN_SELLER("Coin Seller", "🪙", 0xFFD32F2F, 0L, true),
    MERCHANT("Merchant", "🛒", 0xFFD84315, 0L, true),
    MIC_PRO("Mic Pro", "🎙️", 0xFF00B4D8, 0L, true),
    PARTY_STAR("Party Star", "⭐", 0xFFF5A600, 120L, false),
    LION_KING("Lion King", "🦁", 0xFFFF6D00, 350L, false),
    DIAMOND("Diamond", "💎", 0xFF00E5FF, 500L, false),
    ROYAL_GUARD("Royal Guard", "🛡️", 0xFF7B4DFF, 650L, false);

    companion object {
        fun safeValueOf(raw: String?): ProfileBadge =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

data class SpecialIdItem(
    val idCode: String,
    val tierLabel: String,
    val coinCost: Long,
    val accentHex: Long,
)

val StoreSpecialIds = listOf(
    SpecialIdItem("100001", "Royal", 300L, 0xFF7B4DFF),
    SpecialIdItem("520520", "Love", 400L, 0xFFFF3868),
    SpecialIdItem("777777", "Lucky", 600L, 0xFFF5A600),
    SpecialIdItem("888888", "Golden", 800L, 0xFFFF8F00),
    SpecialIdItem("999999", "Supreme", 1000L, 0xFF10B981),
    SpecialIdItem("111111", "Legend", 1200L, 0xFFD50000),
)

data class VipTier(
    val level: Int,
    val title: String,
    val isSvip: Boolean,
    val coinCost: Long,
    val dailyBonusCoins: Long,
    val perks: List<String>,
    val gradientColors: List<Long>,
)

val VipTiers = listOf(
    VipTier(1, "VIP 1 · Star", false, 300L, 550L, listOf("Golden Name Glow", "+50 Daily Bonus", "VIP 1 Badge"), listOf(0xFF4A3310, 0xFFB8860B)),
    VipTier(2, "VIP 2 · Spark", false, 600L, 620L, listOf("Royal Crown Frame", "+120 Daily Bonus", "Priority Mic"), listOf(0xFF3E2B0E, 0xFFD4AF37)),
    VipTier(3, "VIP 3 · Flame", false, 1000L, 700L, listOf("Flame Entry Banner", "+200 Daily Bonus", "King/Queen Tag"), listOf(0xFF5A1A1A, 0xFFFF8F00)),
    VipTier(4, "VIP 4 · Royal", false, 1600L, 800L, listOf("Emerald Dragon Frame", "+300 Daily Bonus", "Room Gift Spotlight"), listOf(0xFF14382A, 0xFFD4AF37)),
    VipTier(5, "VIP 5 · Legend", false, 2400L, 900L, listOf("Diamond Wings Frame", "+400 Daily Bonus", "VIP Lounge Access"), listOf(0xFF332005, 0xFFFFD54F)),
    VipTier(6, "VIP 6 · Sovereign", false, 3400L, 1000L, listOf("Gold Dragon Chat Bubble", "Sparkle Entry FX", "Special Gift Unlock"), listOf(0xFF2B1C06, 0xFFE5B84B)),
    VipTier(7, "VIP 7 · Grand", false, 4600L, 1150L, listOf("Animated Crown Frame", "Gold Shimmer Name FX", "Priority Support"), listOf(0xFF3D2200, 0xFFFFC107)),
    VipTier(8, "VIP 8 · Celestial", false, 6000L, 1300L, listOf("Celestial Aurora Entry", "Royal Medal Set", "VIP 8 Chat Glow"), listOf(0xFF211738, 0xFFD4AF37)),
    VipTier(9, "VIP 9 · Imperial", false, 7800L, 1500L, listOf("Imperial Seal Frame", "Golden Mic Spotlight", "Exclusive Profile BG"), listOf(0xFF3B1510, 0xFFFFB300)),
    VipTier(10, "VIP 10 · Supreme", false, 10000L, 1800L, listOf("Supreme Gold 3D Aura", "All VIP Gifts & FX", "Crown Room Seat"), listOf(0xFF1A1204, 0xFFFFE082)),
)

val SvipTiers = listOf(
    VipTier(1, "SVIP 1 · Lion Duke", true, 1800L, 800L, listOf("Golden Lion Banner", "Custom Theme Access", "Special ID Discount"), listOf(0xFF1B1406, 0xFFD4AF37)),
    VipTier(2, "SVIP 2 · Royal Monarch", true, 3200L, 900L, listOf("Winged Gold Gift FX", "Phoenix Fire Frame", "Priority Support"), listOf(0xFF2A1208, 0xFFFFA000)),
    VipTier(3, "SVIP 3 · Supreme Emperor", true, 5000L, 1000L, listOf("Max Daily +1000 Coins", "All Royal Badges", "Imperial Throne Glow"), listOf(0xFF18141C, 0xFFFFD54F)),
    VipTier(4, "SVIP 4 · Dragon Lord", true, 7200L, 1200L, listOf("3D Dragon Entry Car", "Crimson Gold Bubble", "Exclusive Dragon Gift"), listOf(0xFF2D0A0A, 0xFFD4AF37)),
    VipTier(5, "SVIP 5 · Jade Immortal", true, 9800L, 1400L, listOf("Jade & Gold Frame", "Invisible Room Peek", "SVIP Nameplate FX"), listOf(0xFF0A241A, 0xFFFFC107)),
    VipTier(6, "SVIP 6 · Phoenix Prince", true, 13000L, 1650L, listOf("Phoenix Wing Entry FX", "Global Horn Priority", "Anti-Kick Shield"), listOf(0xFF361206, 0xFFFFB300)),
    VipTier(7, "SVIP 7 · Obsidian King", true, 17000L, 1900L, listOf("Black Gold 3D Crown", "VIP Room Decoration", "Golden Trail FX"), listOf(0xFF0E0B07, 0xFFE6BE5C)),
    VipTier(8, "SVIP 8 · Star Emperor", true, 22000L, 2200L, listOf("Starlight Meteor Entry", "Custom Room Cover", "Double Wealth XP"), listOf(0xFF140C24, 0xFFFFD700)),
    VipTier(9, "SVIP 9 · Heavenly Titan", true, 28000L, 2600L, listOf("Titan Golden Throne", "Exclusive Special Gift", "Dedicated Host Line"), listOf(0xFF2B1C00, 0xFFFFE57F)),
    VipTier(10, "SVIP 10 · Eternal Legend", true, 36000L, 3200L, listOf("Legendary 3D Halo", "Global Entry Broadcast", "All SVIP 1-10 Privileges"), listOf(0xFF050403, 0xFFFFE082)),
)

data class ExchangePackage(
    val id: String,
    val diamondsCost: Long,
    val coinsReward: Long,
    val bonusLabel: String,
)

// Official App Economy Policy Constants
const val POLICY_COINS_PER_USD = 250_000L
const val POLICY_DIAMONDS_PER_USD = 250_000L
const val POLICY_MARKET_INR_PER_USD = 95L
const val POLICY_EXCHANGE_INR_PER_USD = 85L
const val POLICY_ONE_LAKH_EXCHANGE_COINS = 82_000L

fun estimateWithdrawalInr(diamonds: Long): Long =
    ((diamonds * POLICY_EXCHANGE_INR_PER_USD) / POLICY_DIAMONDS_PER_USD)

val DiamondExchangePackages = listOf(
    ExchangePackage("ex_100k", 100_000L, 82_000L, "1 Lakh · ₹82 rate"),
    ExchangePackage("ex_250k", 250_000L, 223_684L, "$1 · ₹85 rate"),
    ExchangePackage("ex_1_25m", 1_250_000L, 1_118_420L, "$5 · ₹425 rate"),
    ExchangePackage("ex_2_5m", 2_500_000L, 2_236_840L, "$10 · ₹850 rate"),
    ExchangePackage("ex_12_5m", 12_500_000L, 11_184_210L, "$50 · ₹4,250 rate"),
    ExchangePackage("ex_25m", 25_000_000L, 22_368_420L, "$100 · ₹8,500 rate"),
)

enum class MessageType {
    CHAT,
    GIFT,
    SYSTEM,
    GAME,
    REACTION;

    companion object {
        fun safeValueOf(raw: String?): MessageType =
            entries.firstOrNull { it.name == raw } ?: CHAT
    }
}

enum class GiftDirection {
    SENT,
    BONUS,
    GAME_WIN,
    GAME_LOSS,
    STORE_BUY,
    VIP_BUY,
    EXCHANGE_IN,
    WITHDRAW_REQ,
    TOPUP_REQ;

    companion object {
        fun safeValueOf(raw: String?): GiftDirection =
            entries.firstOrNull { it.name == raw } ?: SENT
    }
}

enum class TopUpMethod(val label: String) {
    UPI("UPI"),
    GLOBAL_VISA("Global VISA"),
    GOOGLE_PAY("Google Pay"),
    PAYTM("Paytm"),
    RESELLER("Reseller"),
    COIN_DEALER("Coin Dealer"),
    FIRST_PACK("First $1 Pack");

    companion object {
        fun safeValueOf(raw: String?): TopUpMethod =
            entries.firstOrNull { it.name == raw } ?: UPI
    }
}

data class TopUpPackage(
    val id: String,
    val coinsAmount: Long,
    val bonusCoins: Long,
    val priceInr: Long,
    val tag: String,
    val priceDisplay: String = "INR $priceInr",
    val bonusPercentLabel: String = "",
    val currency: String = "INR",
    val method: TopUpMethod = TopUpMethod.UPI,
)

val GlobalVisaTopUpPackages = listOf(
    TopUpPackage("visa_1", 250_000L, 0L, 95L, "$1 Policy Rate", "USD 1", "", "USD", TopUpMethod.GLOBAL_VISA),
    TopUpPackage("visa_5", 1_250_000L, 0L, 475L, "$5", "USD 5", "", "USD", TopUpMethod.GLOBAL_VISA),
    TopUpPackage("visa_10", 2_500_000L, 0L, 950L, "$10", "USD 10", "", "USD", TopUpMethod.GLOBAL_VISA),
    TopUpPackage("visa_20", 5_000_000L, 0L, 1_900L, "$20", "USD 20", "", "USD", TopUpMethod.GLOBAL_VISA),
    TopUpPackage("visa_50", 12_500_000L, 0L, 4_750L, "$50", "USD 50", "", "USD", TopUpMethod.GLOBAL_VISA),
    TopUpPackage("visa_100", 25_000_000L, 0L, 9_500L, "$100", "USD 100", "", "USD", TopUpMethod.GLOBAL_VISA),
)

val UpiTopUpPackages = listOf(
    TopUpPackage("upi_95", 250_000L, 0L, 95L, "$1 · 2.5L", "INR 95", "", "INR", TopUpMethod.UPI),
    TopUpPackage("upi_190", 500_000L, 0L, 190L, "$2 · 5L", "INR 190", "", "INR", TopUpMethod.UPI),
    TopUpPackage("upi_475", 1_250_000L, 0L, 475L, "$5 · 12.5L", "INR 475", "", "INR", TopUpMethod.UPI),
    TopUpPackage("upi_950", 2_500_000L, 0L, 950L, "$10 · 25L", "INR 950", "", "INR", TopUpMethod.UPI),
    TopUpPackage("upi_4750", 12_500_000L, 0L, 4_750L, "$50", "INR 4,750", "", "INR", TopUpMethod.UPI),
    TopUpPackage("upi_9500", 25_000_000L, 0L, 9_500L, "$100", "INR 9,500", "", "INR", TopUpMethod.UPI),
)

val GooglePayTopUpPackages = listOf(
    TopUpPackage("gpay_95", 250_000L, 0L, 95L, "$1 · 2.5L", "₹95.00", "", "INR", TopUpMethod.GOOGLE_PAY),
    TopUpPackage("gpay_475", 1_250_000L, 0L, 475L, "$5 · 12.5L", "₹475.00", "", "INR", TopUpMethod.GOOGLE_PAY),
    TopUpPackage("gpay_950", 2_500_000L, 0L, 950L, "$10 · 25L", "₹950.00", "", "INR", TopUpMethod.GOOGLE_PAY),
)

val FirstRechargeGiftPackage = TopUpPackage(
    id = "first_usd_1",
    coinsAmount = 250_000L,
    bonusCoins = 0L,
    priceInr = 95L,
    tag = "$1 Gift Pack",
    priceDisplay = "USD 1 (₹95)",
    bonusPercentLabel = "VIP2 x5d",
    currency = "USD",
    method = TopUpMethod.FIRST_PACK,
)

val CoinTopUpPackages = UpiTopUpPackages

val DealerPaymentMethodCatalog = listOf(
    "BANK" to "Bank",
    "UPI" to "UPI",
    "GPAY" to "GPay",
    "PHONEPE" to "PhonePe",
    "PAYTM" to "Paytm",
    "BINANCE" to "Binance",
    "USDT" to "USDT",
    "CARD" to "Card",
)

enum class ResellerContactType(val label: String) {
    WHATSAPP("WhatsApp"),
    TELEGRAM("Telegram"),
    UPI("UPI"),
    PHONE("Phone");

    companion object {
        fun safeValueOf(raw: String?): ResellerContactType =
            entries.firstOrNull { it.name == raw } ?: WHATSAPP
    }
}

enum class WithdrawalMethod(val label: String) {
    UPI("UPI ID"),
    PAYTM("Paytm"),
    BANK("Bank Account"),
    USDT("USDT (TRC20)"),
    COIN_DEALER("Coin Seller");

    companion object {
        fun safeValueOf(raw: String?): WithdrawalMethod =
            entries.firstOrNull { it.name == raw } ?: UPI
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Star Guest",
    val avatarUrl: String = "",
    val bio: String = "",
    val activeFrame: String = AvatarFrame.FLAME.name,
    val activeTag: String = ProfileTag.HOST.name,
    val activeBadge: String = ProfileBadge.MIC_PRO.name,
    val activeRoomTheme: String = RoomThemeKey.LION_KING.name,
    val specialId: String = "",
    val vipLevel: Long = 0L,
    val svipLevel: Long = 0L,
    val ownedItems: List<String> = emptyList(),
    val coins: Long = 1500L,
    val diamonds: Long = 0L,
    val numericId: Long = 0L,
    val activeDeviceId: String = "",
    val sessionValidUntilMs: Long = 0L,
    val giftsSent: Long = 0L,
    val giftsReceived: Long = 0L,
    val xp: Long = 0L,
    val level: Long = 1L,
    val roomsHosted: Long = 0L,
    val gamesWon: Long = 0L,
    val lastDailyClaimDay: String = "",
    val country: String = "India",
    val countryFlag: String = "🇮🇳",
    val gender: String = "Prefer not to say",
    val wealthLevel: Long = 1L,
    val charmLevel: Long = 1L,
    val profileBgKey: String = "GOLD_IMPERIAL",
    val vipExpiryMs: Long = 0L,
    val svipExpiryMs: Long = 0L,
    val familyId: String = "",
    val familyName: String = "",
    val cpPartnerId: String = "",
    val cpPartnerName: String = "",
    val equippedEntryEffect: String = "",
    val equippedNameEffect: String = "",
    val equippedChatBubble: String = "",
    val faceVerified: Boolean = false,
    val faceHash: String = "",
    val faceVerifiedAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val safeLevel: Int get() = calculateLevel(xp).coerceIn(1, 100)
    val computedWealthLevel: Int get() = maxOf(wealthLevel.toInt(), (1 + (giftsSent / 300L).toInt()).coerceIn(1, 100))
    val computedCharmLevel: Int get() = maxOf(charmLevel.toInt(), (1 + (giftsReceived / 250L).toInt()).coerceIn(1, 100))
    val safeFrame: AvatarFrame get() = AvatarFrame.safeValueOf(activeFrame)
    val safeTag: ProfileTag get() = ProfileTag.safeValueOf(activeTag)
    val safeBadge: ProfileBadge get() = ProfileBadge.safeValueOf(activeBadge)
    val displayId: String
        get() = specialId.ifBlank {
            if (numericId >= 100001L) numericId.toString() else "100001"
        }
    val dailyBonusCoins: Long
        get() = when {
            svipLevel >= 1 -> SvipTiers.firstOrNull { it.level.toLong() == svipLevel }?.dailyBonusCoins ?: 1000L
            vipLevel >= 1 -> VipTiers.firstOrNull { it.level.toLong() == vipLevel }?.dailyBonusCoins ?: 900L
            else -> 500L
        }
}

@Keep
@IgnoreExtraProperties
data class PartyRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostAvatarUrl: String = "",
    val title: String = "",
    val category: String = RoomCategory.PARTY.name,
    val themeKey: String = RoomThemeKey.LION_KING.name,
    val announcement: String = "",
    val status: String = "LIVE",
    val activeCount: Long = 1L,
    val totalGiftValue: Long = 0L,
    val seatCount: Long = 8L,
    val pkActive: Boolean = false,
    val pkRedScore: Long = 0L,
    val pkBlueScore: Long = 0L,
    val musicTitle: String = "",
    val musicPlaying: Boolean = false,
    val youtubeVideoId: String = "",
    val youtubeTitle: String = "",
    val country: String = "India",
    val countryFlag: String = "🇮🇳",
    val privacy: String = "PUBLIC",
    val passwordHash: String = "",
    val welcomeMessage: String = "",
    val allowGuestJoin: Boolean = true,
    val allowInvites: Boolean = true,
    val isOfficial: Boolean = false,
    val description: String = "",
    val roomCode: String = "",
    val language: String = "English",
    val entryEffect: String = "Golden Dragon",
    val welcomeAnimation: String = "Gold Ribbon",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoomSeat(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val hostId: String = "",
    val seatIndex: Long = 0L,
    val occupantId: String = "",
    val occupantName: String = "",
    val occupantAvatarUrl: String = "",
    val micMuted: Boolean = true,
    val seatLocked: Boolean = false,
    val speaking: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val isOccupied: Boolean get() = occupantId.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderLevel: Long = 1L,
    val msgType: String = MessageType.CHAT.name,
    val text: String = "",
    val giftName: String = "",
    val giftCoins: Long = 0L,
    val recipientId: String = "",
    val recipientName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MomentPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatarUrl: String = "",
    val authorLevel: Long = 1L,
    val authorFrame: String = AvatarFrame.FLAME.name,
    val text: String = "",
    val moodTag: String = "Party",
    val likeCount: Long = 0L,
    val likedBy: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GiftTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val roomId: String = "",
    val giftName: String = "",
    val coinCost: Long = 0L,
    val direction: String = GiftDirection.SENT.name,
    val counterpartyName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userDisplayId: String = "",
    val txnId: String = "",
    val diamondsAmount: Long = 0L,
    val dollarValue: Double = 0.0,
    val estimatedInr: Long = 0L,
    val method: String = WithdrawalMethod.UPI.name,
    val accountHandle: String = "",
    val dealerId: String = "",
    val dealerName: String = "",
    val sellerNumericId: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CoinTradingRecord(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val counterpartyId: String = "",
    val counterpartyName: String = "",
    val counterpartyNumericId: String = "",
    val counterpartyAvatarUrl: String = "",
    val amount: Long = 0L,
    val direction: String = "OUT", // OUT | IN | ADMIN_ADD
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

const val CSW_MIN_WITHDRAWAL_DIAMONDS = 250_000L
const val CSW_DIAMONDS_PER_USD = 50_000.0

fun estimateCswDollars(diamonds: Long): Double =
    (diamonds.coerceAtLeast(0L) / CSW_DIAMONDS_PER_USD)

val CoinSellerWithdrawalPresets = listOf(
    250_000L to "250K (\$5)",
    500_000L to "500K (\$10)",
    1_000_000L to "1M (\$20)",
    2_500_000L to "2.5M (\$50)",
    5_000_000L to "5M (\$100)",
)

@Keep
@IgnoreExtraProperties
data class TopUpRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val coinsAmount: Long = 0L,
    val bonusCoins: Long = 0L,
    val priceInr: Long = 0L,
    val priceDisplay: String = "",
    val currency: String = "INR",
    val method: String = TopUpMethod.UPI.name,
    val referenceNote: String = "",
    val dealerId: String = "",
    val dealerName: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ResellerListing(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val region: String = "India",
    val countryFlag: String = "🇮🇳",
    val contactType: String = ResellerContactType.WHATSAPP.name,
    val contactHandle: String = "",
    val whatsappNumber: String = "",
    val upiId: String = "",
    val languages: String = "Hindi, English",
    val currencies: String = "INR, USDT",
    val paymentMethods: List<String> = listOf("BANK", "UPI", "GPAY", "PHONEPE", "PAYTM", "USDT"),
    val ordersLast3Days: Long = 0L,
    val totalSoldLabel: String = "0+ coins",
    val welcomeMessage: String = "Welcome to my coin shop! Send payment screenshot or tap Offline Top-Up below.",
    val rateNote: String = "",
    val dealerCode: String = "",
    val sellerNumericId: String = "",
    val tradingBalance: Long = 0L,
    val isOnline: Boolean = true,
    val avatarUrl: String = "",
    val isOfficial: Boolean = true,
    val minPackCoins: Long = 500L,
    val note: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val effectiveWhatsApp: String
        get() = whatsappNumber.ifBlank { contactHandle }
    val effectiveSellerId: String
        get() = sellerNumericId.ifBlank { dealerCode.ifBlank { id.take(6).uppercase() } }
}

@Keep
@IgnoreExtraProperties
data class DealerChatMessage(
    @DocumentId val id: String = "",
    val dealerId: String = "",
    val threadUserId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val isFromDealer: Boolean = false,
    val msgType: String = "TEXT",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class GiftCatalogItem(
    val id: String,
    val name: String,
    val coinCost: Long,
    val badge: String,
    val colorHex: Long,
)

val StarFireGiftCatalog = listOf(
    GiftCatalogItem("rose", "Spark Rose", 10L, "HOT", 0xFFFF3868),
    GiftCatalogItem("heart", "Fire Heart", 25L, "POP", 0xFFFF6B3D),
    GiftCatalogItem("mic", "Golden Mic", 60L, "LIVE", 0xFFF5A600),
    GiftCatalogItem("rocket", "Neon Rocket", 120L, "BOOM", 0xFF00B4D8),
    GiftCatalogItem("crown", "Star Crown", 250L, "VIP", 0xFF7B4DFF),
    GiftCatalogItem("sports_car", "Hyper Car", 500L, "LUXE", 0xFF10B981),
    GiftCatalogItem("castle", "Sky Palace", 1000L, "MEGA", 0xFFFF8F00),
    GiftCatalogItem("dragon", "Star Dragon", 2000L, "LEGEND", 0xFFE11D48),
)

val MomentMoodTags = listOf("Party", "Music", "Vibe", "Victory", "Friends", "VIP")

fun calculateLevel(xp: Long): Int {
    val computed = 1 + (xp / 250L).toInt()
    return computed.coerceIn(1, 100)
}

fun xpForNextLevel(level: Int): Long = level.coerceIn(1, 100) * 250L

// --- Events Demo Models (New Year 2027 & Royal PK Fest) ---
data class EventLeaderboardEntry(
    val rank: Int,
    val name: String,
    val userIdCode: String,
    val score: Long,
    val badgeLabel: String,
    val isVip: Boolean = false,
)

data class EventRewardTier(
    val rankTitle: String,
    val coinsReward: String,
    val diamondsReward: String,
    val exclusiveItem: String,
    val accentHex: Long,
)

data class PartyEventInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val dateRange: String,
    val statusBadge: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val scoreUnit: String,
    val rulesSummary: String,
    val leaderboard: List<EventLeaderboardEntry>,
    val rewards: List<EventRewardTier>,
)

val FeaturedEvents = listOf(
    PartyEventInfo(
        id = "ny_2027",
        title = "New Year 2027 Grand Party",
        subtitle = "Send festive gifts, host countdown rooms & win Royal 2027 rewards!",
        dateRange = "Dec 24 – Jan 5 · LIVE DEMO",
        statusBadge = "NEW YEAR LIVE",
        primaryHex = 0xFF004D40,
        secondaryHex = 0xFFF5A600,
        scoreUnit = "Spark Pts",
        rulesSummary = "Every 10 Star Coins gifted or received inside party rooms adds +10 Spark Pts. Top hosts & gifters unlock Special IDs, Diamond Wings & SVIP!",
        leaderboard = listOf(
            EventLeaderboardEntry(1, "Royal King AR", "100001", 128450L, "SVIP 3", true),
            EventLeaderboardEntry(2, "Queen Zara", "100002", 96200L, "SVIP 2", true),
            EventLeaderboardEntry(3, "Lion Heart", "100003", 81400L, "VIP 5", true),
            EventLeaderboardEntry(4, "Starlight Riya", "100004", 54800L, "VIP 4", true),
            EventLeaderboardEntry(5, "Golden Kabir", "100005", 47300L, "VIP 3", false),
            EventLeaderboardEntry(6, "Emerald Maya", "100006", 39150L, "VIP 2", false),
            EventLeaderboardEntry(7, "Neon Aman", "100007", 28900L, "HOST", false),
            EventLeaderboardEntry(8, "Sky Priya", "100008", 21400L, "STAR", false),
        ),
        rewards = listOf(
            EventRewardTier("Rank #1 Champion", "50,000 Coins", "20,000 💎", "ID 202701 + Diamond Wings + SVIP 3 (30d)", 0xFFF5A600),
            EventRewardTier("Rank #2 Runner-Up", "30,000 Coins", "12,000 💎", "Emerald Dragon Frame + SVIP 2 (15d)", 0xFF90A4AE),
            EventRewardTier("Rank #3 Bronze Star", "18,000 Coins", "7,000 💎", "Phoenix Fire Frame + VIP 5 (15d)", 0xFFD97706),
            EventRewardTier("Rank #4 – #10", "5,000 Coins", "2,000 💎", "Royal Crown Tag + Lion King Badge", 0xFF7B4DFF),
            EventRewardTier("Participation Bonus", "500 Coins", "100 💎", "New Year 2027 Party Frame (7d)", 0xFF10B981),
        )
    ),
    PartyEventInfo(
        id = "royal_pk_2027",
        title = "Royal Crown PK Fest",
        subtitle = "Battle host vs host in LIVE PK arenas & climb the Crown Ranking!",
        dateRange = "Dec 22 – Jan 2 · LIVE DEMO",
        statusBadge = "PK SHOWDOWN",
        primaryHex = 0xFF4A148C,
        secondaryHex = 0xFFFF3868,
        scoreUnit = "Crown Pts",
        rulesSummary = "Win PK battles or cheer Red/Blue teams in live voice rooms to earn Crown Points. Top 3 hosts take home Mega Gift Prizes!",
        leaderboard = listOf(
            EventLeaderboardEntry(1, "Fire Host Dev", "100011", 84600L, "SVIP 2", true),
            EventLeaderboardEntry(2, "Velvet Simran", "100012", 72900L, "VIP 5", true),
            EventLeaderboardEntry(3, "Boss Vicky", "100013", 61200L, "VIP 4", true),
            EventLeaderboardEntry(4, "Aanya Beats", "100014", 44800L, "VIP 3", false),
            EventLeaderboardEntry(5, "Midnight Raj", "100015", 33500L, "VIP 2", false),
            EventLeaderboardEntry(6, "Angel Sana", "100016", 27100L, "HOST", false),
        ),
        rewards = listOf(
            EventRewardTier("PK King / Queen #1", "35,000 Coins", "15,000 💎", "Royal Crown Frame + Special ID 777777", 0xFFFF3868),
            EventRewardTier("Rank #2 Duelist", "20,000 Coins", "8,000 💎", "Golden King Theme + VIP 4 (15d)", 0xFF7B4DFF),
            EventRewardTier("Rank #3 Challenger", "10,000 Coins", "4,000 💎", "Top Gifter Tag + Party Star Badge", 0xFF00B4D8),
            EventRewardTier("Rank #4 – #10", "3,000 Coins", "1,000 💎", "Neon Galaxy Room Theme (7d)", 0xFF10B981),
        )
    )
)

// --- Manager Panel Hierarchy Models (AS Star Fire) ---
enum class ManagerRole(val label: String, val pluralLabel: String) {
    OFFICIAL("Official", "Officials"),
    MANAGER("Manager", "Managers"),
    SUPER_ADMIN("Super Admin", "Super Admins"),
    ADMIN("Admin", "Admins"),
    BD("BD", "BDs"),
    AGENCY("Agency", "Agencies"),
    HOST("Host", "Hosts");

    companion object {
        fun safeValueOf(raw: String?): ManagerRole =
            entries.firstOrNull { it.name == raw } ?: HOST
    }
}

@Keep
@IgnoreExtraProperties
data class ManagerMember(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val linkedUserId: String = "",
    val memberCode: String = "",
    val name: String = "",
    val role: String = ManagerRole.HOST.name,
    val parentId: String = "",
    val region: String = "India",
    val targetCoins: Long = 50000L,
    val monthlyCoins: Long = 0L,
    val cycle10Coins: Long = 0L,
    val receivedBonusDiamonds: Long = 0L,
    val withdrawnDiamonds: Long = 0L,
    val active: Boolean = true,
    val banned: Boolean = false,
    val canBanId: Boolean = false,
    val canManageFrame: Boolean = false,
    val canManageTag: Boolean = false,
    val canManageBadge: Boolean = false,
    val canManageSpecialId: Boolean = false,
    val canManageVip: Boolean = false,
    val canUploadBanner: Boolean = false,
    val canCreateAdmin: Boolean = true,
    val canCreateBd: Boolean = true,
    val canCreateAgency: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val safeRole: ManagerRole get() = ManagerRole.safeValueOf(role)
    val displayCode: String get() = memberCode.ifBlank { id.take(6).uppercase() }
}

/**
 * Extracts a validated 11-character YouTube video ID from standard YouTube/youtu.be URLs
 * or raw 11-character IDs. Returns null for any untrusted or malformed input.
 */
fun extractYouTubeVideoId(input: String): String? {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return null
    val idPattern = Regex("^[a-zA-Z0-9_-]{11}$")
    if (idPattern.matches(trimmed)) return trimmed
    return try {
        val uri = android.net.Uri.parse(
            if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed else "https://$trimmed"
        )
        val host = uri.host?.lowercase().orEmpty()
        val candidate = when {
            host == "youtu.be" || host == "www.youtu.be" ->
                uri.pathSegments.firstOrNull()
            host in setOf("youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com") -> {
                uri.getQueryParameter("v")
                    ?: when (uri.pathSegments.firstOrNull()) {
                        "embed", "shorts", "live", "v" -> uri.pathSegments.getOrNull(1)
                        else -> null
                    }
            }
            else -> null
        }
        candidate?.takeIf { idPattern.matches(it) }
    } catch (_: Exception) {
        null
    }
}
