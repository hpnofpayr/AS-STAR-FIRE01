package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

// --- Complete Room Categories (9 Official Types) ---
enum class ExtendedRoomCategory(val label: String, val emoji: String) {
    FRIENDSHIP("Friendship", "🤝"),
    MUSIC("Music", "🎵"),
    CP_LOVE("CP / Love", "💞"),
    PARTY("Party", "🎉"),
    GAMING("Gaming", "🎮"),
    FAMILY("Family", "👨‍👩‍👧‍👦"),
    CHATTING("Chatting", "💬"),
    ENTERTAINMENT("Entertainment", "🌟"),
    OFFICIAL("Official", "👑");

    companion object {
        fun safeValueOf(raw: String?): ExtendedRoomCategory =
            entries.firstOrNull { it.name == raw } ?: PARTY
    }
}

// --- Room Privacy (4 Modes) ---
enum class ExtendedRoomPrivacy(val label: String) {
    PUBLIC("Public"),
    PRIVATE("Private"),
    PASSWORD("Password"),
    INVITE_ONLY("Invite Only");

    companion object {
        fun safeValueOf(raw: String?): ExtendedRoomPrivacy =
            entries.firstOrNull { it.name == raw } ?: PUBLIC
    }
}

// --- Room Entry Effects & Welcome Animations ---
val RoomEntryEffects = listOf("Golden Dragon", "Royal Phoenix", "Diamond Spark", "Imperial Rose", "Star Fire")
val RoomWelcomeAnimations = listOf("Gold Ribbon", "Crown Drop", "Lotus Bloom", "Meteor Shower")
val ApprovedSeatLayoutsDefault = listOf(4, 6, 8, 9, 12)
val SupportedLanguages = listOf("English", "Hindi", "Hinglish", "Arabic", "Urdu", "Malay", "Turkish")

// --- Room Roles (Separate from Global Super Admin) ---
enum class RoomRole(val label: String) {
    HOST("Host"),
    ROOM_ADMIN("Room Admin"),
    MODERATOR("Moderator"),
    USER("Member");

    companion object {
        fun safeValueOf(raw: String?): RoomRole =
            entries.firstOrNull { it.name == raw } ?: USER
    }
}

// --- Exact 6 Gift Categories in Required Order ---
enum class RoomGiftCategory(val label: String, val order: Int) {
    HOT_GIFT("HOT GIFT", 0),
    EVENTS("EVENTS", 1),
    LUCKY("LUCKY", 2),
    CP_GIFT("CP GIFT", 3),
    LUXURY_GIFT("LUXURY GIFT", 4),
    COUNTRY_FLAG("COUNTRY FLAG", 5);
}

data class ExtendedGiftItem(
    val id: String,
    val name: String,
    val category: RoomGiftCategory,
    val coinCost: Long,
    val emoji: String,
    val badge: String,
    val accentHex: Long,
    val isCombo: Boolean = true,
)

val RivaGiftCatalog: List<ExtendedGiftItem> = listOf(
    // 1. HOT GIFT
    ExtendedGiftItem("hot_rose", "Spark Rose", RoomGiftCategory.HOT_GIFT, 10L, "🌹", "HOT", 0xFFFF3868),
    ExtendedGiftItem("hot_heart", "Golden Heart", RoomGiftCategory.HOT_GIFT, 25L, "💛", "POP", 0xFFFFB300),
    ExtendedGiftItem("hot_mic", "VIP Mic", RoomGiftCategory.HOT_GIFT, 60L, "🎤", "LIVE", 0xFFD4AF37),
    ExtendedGiftItem("hot_crown", "Gold Crown", RoomGiftCategory.HOT_GIFT, 150L, "👑", "HOT", 0xFFFFD54F),
    // 2. EVENTS
    ExtendedGiftItem("ev_ny", "2027 Star", RoomGiftCategory.EVENTS, 99L, "✨", "EVENT", 0xFF00E676),
    ExtendedGiftItem("ev_trophy", "Grand Trophy", RoomGiftCategory.EVENTS, 300L, "🏆", "FEST", 0xFFFFC107),
    ExtendedGiftItem("ev_lantern", "Royal Lantern", RoomGiftCategory.EVENTS, 180L, "🏮", "EVENT", 0xFFFF5252),
    ExtendedGiftItem("ev_firework", "Gold Firework", RoomGiftCategory.EVENTS, 500L, "🎆", "MEGA", 0xFFFF9100),
    // 3. LUCKY
    ExtendedGiftItem("lk_clover", "Lucky Clover", RoomGiftCategory.LUCKY, 20L, "🍀", "LUCKY", 0xFF10B981),
    ExtendedGiftItem("lk_dice", "Star Dice", RoomGiftCategory.LUCKY, 50L, "🎲", "x10", 0xFF00B4D8),
    ExtendedGiftItem("lk_gem", "Mystery Gem", RoomGiftCategory.LUCKY, 100L, "💎", "RARE", 0xFFE040FB),
    ExtendedGiftItem("lk_chest", "Gold Chest", RoomGiftCategory.LUCKY, 250L, "🧰", "JACKPOT", 0xFFFFD700),
    // 4. CP GIFT
    ExtendedGiftItem("cp_ring", "Promise Ring", RoomGiftCategory.CP_GIFT, 199L, "💍", "CP", 0xFFFF4081),
    ExtendedGiftItem("cp_rose", "520 Bouquet", RoomGiftCategory.CP_GIFT, 520L, "💐", "LOVE", 0xFFFF1744),
    ExtendedGiftItem("cp_swan", "Twin Swans", RoomGiftCategory.CP_GIFT, 888L, "🦢", "CP+", 0xFFFF80AB),
    ExtendedGiftItem("cp_castle", "Love Castle", RoomGiftCategory.CP_GIFT, 1999L, "🏰", "FOREVER", 0xFFE040FB),
    // 5. LUXURY GIFT
    ExtendedGiftItem("lx_car", "Gold Hypercar", RoomGiftCategory.LUXURY_GIFT, 1000L, "🏎️", "LUXE", 0xFFFFAB00),
    ExtendedGiftItem("lx_yacht", "Royal Yacht", RoomGiftCategory.LUXURY_GIFT, 2500L, "🛥️", "SVIP", 0xFF40C4FF),
    ExtendedGiftItem("lx_dragon", "Jade Dragon", RoomGiftCategory.LUXURY_GIFT, 5000L, "🐉", "LEGEND", 0xFF00E676),
    ExtendedGiftItem("lx_palace", "Imperial Palace", RoomGiftCategory.LUXURY_GIFT, 8888L, "🏯", "MYTHIC", 0xFFFFD700),
    // 6. COUNTRY FLAG
    ExtendedGiftItem("fl_in", "India Pride", RoomGiftCategory.COUNTRY_FLAG, 30L, "🇮🇳", "FLAG", 0xFFFF9933),
    ExtendedGiftItem("fl_pk", "Pakistan Star", RoomGiftCategory.COUNTRY_FLAG, 30L, "🇵🇰", "FLAG", 0xFF01411C),
    ExtendedGiftItem("fl_bd", "Bangladesh", RoomGiftCategory.COUNTRY_FLAG, 30L, "🇧🇩", "FLAG", 0xFF006A4E),
    ExtendedGiftItem("fl_ae", "UAE Gold", RoomGiftCategory.COUNTRY_FLAG, 50L, "🇦🇪", "FLAG", 0xFFEF4444),
    ExtendedGiftItem("fl_us", "USA Liberty", RoomGiftCategory.COUNTRY_FLAG, 50L, "🇺🇸", "FLAG", 0xFF3B82F6),
    ExtendedGiftItem("fl_gb", "UK Crown", RoomGiftCategory.COUNTRY_FLAG, 50L, "🇬🇧", "FLAG", 0xFF6366F1),
)

// --- Room Emoji & Reaction Categories ---
enum class ReactionTab(val label: String) {
    NORMAL("Normal"),
    LOVE("Love"),
    FUNNY("Funny"),
    STICKERS("Stickers"),
    VIP("VIP"),
    SVIP("SVIP"),
}

val RoomReactionCatalog: Map<ReactionTab, List<String>> = mapOf(
    ReactionTab.NORMAL to listOf("👏", "🎉", "🔥", "👍", "🙌", "✨", "🎵", "⭐"),
    ReactionTab.LOVE to listOf("❤️", "💖", "😘", "😍", "💕", "🥰", "💍", "🌹"),
    ReactionTab.FUNNY to listOf("😂", "🤣", "😜", "🤪", "🙈", "😎", "🥳", "🤯"),
    ReactionTab.STICKERS to listOf("🎁", "🍾", "🚀", "💫", "🎶", "💃", "🕺", "🏆"),
    ReactionTab.VIP to listOf("👑", "🦁", "💎", "🔱", "⚔️", "🛡️", "🌟", "⚜️"),
    ReactionTab.SVIP to listOf("🐉", "🦅", "🏯", "🌌", "☄️", "🧿", "👑✨", "💎🔥"),
)

// --- Room Game Catalog (5 Required Games) ---
enum class RoomGameType(
    val title: String,
    val emoji: String,
    val rules: String,
    val multiplierText: String,
    val minBet: Long,
) {
    GREEDY("Greedy", "🦈", "Pick a lucky food/crown slot. Match the spin to multiply your coins up to 10x!", "Up to 10x", 20L),
    TEEN_PATTI("Teen Patti", "🃏", "Draw 3 royal cards against the House dealer. Higher rank or Trail wins 2x!", "2x – 5x", 50L),
    ROULETTE("Roulette", "🎡", "Bet on Gold, Crimson, or Emerald sector on the royal wheel.", "2x – 6x", 25L),
    FRUIT_PARTY("Fruit Party", "🍒", "Spin 3 reels of royal fruits. Triple match triggers the Super Fruit Jackpot!", "2x – 8x", 20L),
    MONKEY_KING("Monkey King", "🐵", "Join the Golden Staff bonus quest. Beat the palace guard for coins!", "Up to 12x", 50L),
}

// --- Firestore Document Models for All Requested Collections ---
@Keep
@IgnoreExtraProperties
data class RoomMemberRecord(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val avatarUrl: String = "",
    val numericId: Long = 100001L,
    val country: String = "India",
    val countryFlag: String = "🇮🇳",
    val vipLevel: Long = 0L,
    val svipLevel: Long = 0L,
    val wealthLevel: Long = 1L,
    val charmLevel: Long = 1L,
    val role: String = RoomRole.USER.name,
    val online: Boolean = true,
    val muted: Boolean = false,
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val safeRole: RoomRole get() = RoomRole.safeValueOf(role)
}

@Keep
@IgnoreExtraProperties
data class RoomSeatSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val roomId: String = "",
    val seatIndex: Long = 0L,
    val active: Boolean = true,
    val expiresAtMs: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoomInvitation(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val roomTitle: String = "",
    val seatIndex: Long = 0L,
    val fromUserId: String = "",
    val fromUserName: String = "",
    val toUserId: String = "",
    val toUserName: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED, CANCELLED, EXPIRED
    val expiresAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoomModeratorRecord(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = RoomRole.MODERATOR.name, // ROOM_ADMIN or MODERATOR
    val assignedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoomSettingsConfig(
    @DocumentId val id: String = "global",
    val approvedSeatLayouts: List<Long> = listOf(4L, 6L, 8L, 9L, 12L),
    val enabledGames: List<String> = RoomGameType.entries.map { it.name },
    val disabledGiftIds: List<String> = emptyList(),
    val allowInviteOnlyRooms: Boolean = true,
    val maxRoomUsers: Long = 500L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoomBlacklistEntry(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val reason: String = "",
    val addedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MusicPlaylistItem(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val title: String = "",
    val sourceUrl: String = "",
    val requestedBy: String = "",
    val approved: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GameSessionRecord(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val userId: String = "",
    val userName: String = "",
    val gameType: String = RoomGameType.GREEDY.name,
    val betCoins: Long = 0L,
    val payoutCoins: Long = 0L,
    val won: Boolean = false,
    val resultSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoomActivityLog(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val action: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoomAnnouncementRecord(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val authorId: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

// --- Extended Create Room Request ---
data class FullCreateRoomRequest(
    val title: String,
    val description: String,
    val announcement: String,
    val welcomeMessage: String,
    val category: ExtendedRoomCategory,
    val themeKey: RoomThemeKey,
    val country: CountryOption,
    val language: String,
    val privacy: ExtendedRoomPrivacy,
    val password: String,
    val seatCount: Int,
    val entryEffect: String,
    val welcomeAnimation: String,
    val backgroundMusic: String,
    val allowGuestJoin: Boolean,
    val allowInvites: Boolean,
)

// --- Ranking Categories & Periods ---
enum class RoomRankingType(val label: String) {
    POPULARITY("Room Pop"),
    GIFT("Room Gift"),
    HOST("Host"),
    WEALTH("Wealth"),
    CHARM("Charm"),
    SENDER("Sender"),
    CP("CP"),
    FAMILY("Family"),
}

enum class RankingPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
}
