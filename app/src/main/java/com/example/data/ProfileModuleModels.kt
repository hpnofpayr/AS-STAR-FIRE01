package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

// --- Store / Royal Mall & Admin Asset Management Models ---
enum class StoreAssetCategory(val label: String, val inventoryGroup: InventoryGroup) {
    FRAMES("Avatar Frame", InventoryGroup.FRAMES),
    RIDES("Rides", InventoryGroup.EFFECTS),
    ENTRY_EFFECTS("Entry Banner", InventoryGroup.EFFECTS),
    CHAT_BUBBLES("Bubble", InventoryGroup.EFFECTS),
    ID_CARD("ID Card", InventoryGroup.TAGS),
    MIC_WAVE("Mic Wave", InventoryGroup.EFFECTS),
    PROFILE_CARD("Profile Card", InventoryGroup.BACKGROUNDS),
    BADGES("Badges", InventoryGroup.BADGES),
    TAGS("Tags", InventoryGroup.TAGS),
    NAME_EFFECTS("Name Effects", InventoryGroup.EFFECTS),
    GIFTS("Gifts", InventoryGroup.GIFTS),
    BACKGROUNDS("Backgrounds", InventoryGroup.BACKGROUNDS),
    ROOM_DECORATIONS("Room Decor", InventoryGroup.BACKGROUNDS),
    SPECIAL_ITEMS("Special Items", InventoryGroup.FRAMES);

    companion object {
        fun safeValueOf(raw: String?): StoreAssetCategory =
            entries.firstOrNull { it.name == raw } ?: FRAMES
    }
}

/**
 * Exact Mall rotating wheel order matching the user's video, followed by
 * all existing Store categories so every published item remains live & synced.
 */
val MallWheelCategories: List<StoreAssetCategory> = listOf(
    StoreAssetCategory.FRAMES,
    StoreAssetCategory.RIDES,
    StoreAssetCategory.ENTRY_EFFECTS,
    StoreAssetCategory.CHAT_BUBBLES,
    StoreAssetCategory.ID_CARD,
    StoreAssetCategory.MIC_WAVE,
    StoreAssetCategory.PROFILE_CARD,
    StoreAssetCategory.BADGES,
    StoreAssetCategory.TAGS,
    StoreAssetCategory.NAME_EFFECTS,
    StoreAssetCategory.GIFTS,
    StoreAssetCategory.BACKGROUNDS,
    StoreAssetCategory.ROOM_DECORATIONS,
    StoreAssetCategory.SPECIAL_ITEMS,
)

@Keep
@IgnoreExtraProperties
data class RoomRankFramesConfig(
    val top1FrameUrl: String = "",
    val top2FrameUrl: String = "",
    val top3FrameUrl: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class InventoryGroup(val label: String) {
    FRAMES("My Frames"),
    BADGES("My Badges"),
    TAGS("My Tags"),
    EFFECTS("My Effects"),
    GIFTS("My Gifts"),
    BACKGROUNDS("My Backgrounds"),
}

enum class AssetFormat(val label: String) {
    PNG("PNG"),
    GIF("GIF"),
    APNG("APNG"),
    SVG("SVG");

    companion object {
        fun safeValueOf(raw: String?): AssetFormat =
            entries.firstOrNull { it.name == raw } ?: PNG
    }
}

@Keep
@IgnoreExtraProperties
data class ProfileAssetItem(
    @DocumentId val id: String = "",
    val assetId: String = "",
    val name: String = "",
    val category: String = StoreAssetCategory.FRAMES.name,
    val format: String = AssetFormat.PNG.name,
    val price: Long = 0L,
    val currency: String = "COINS", // COINS or DIAMONDS
    val validityDays: Long = 30L,
    val vipReq: Long = 0L,
    val svipReq: Long = 0L,
    val isFree: Boolean = false,
    val active: Boolean = true,
    val previewUrl: String = "",
    val description: String = "",
    val accentHex: Long = 0xFFD4AF37,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val safeCategory: StoreAssetCategory get() = StoreAssetCategory.safeValueOf(category)
    val safeFormat: AssetFormat get() = AssetFormat.safeValueOf(format)
}

@Keep
@IgnoreExtraProperties
data class InventoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val assetId: String = "",
    val assetName: String = "",
    val category: String = StoreAssetCategory.FRAMES.name,
    val previewUrl: String = "",
    val accentHex: Long = 0xFFD4AF37,
    val equipped: Boolean = false,
    val acquiredAtMs: Long = 0L,
    val expiresAtMs: Long = 0L, // 0 = permanent
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val safeCategory: StoreAssetCategory get() = StoreAssetCategory.safeValueOf(category)
    fun isExpired(nowMs: Long = System.currentTimeMillis()): Boolean =
        expiresAtMs in 1..nowMs
}

@Keep
@IgnoreExtraProperties
data class MembershipRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val tierType: String = "VIP", // VIP or SVIP
    val level: Long = 1L,
    val startedAtMs: Long = 0L,
    val expiresAtMs: Long = 0L,
    val autoRenew: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PaymentMethodItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val methodType: String = WithdrawalMethod.UPI.name,
    val label: String = "",
    val accountHandle: String = "",
    val isDefault: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

// --- Family Module Models ---
enum class FamilyRole(val label: String, val rankOrder: Int) {
    LEADER("Leader", 4),
    VICE_LEADER("Vice Leader", 3),
    ADMIN("Admin", 2),
    MEMBER("Member", 1);

    companion object {
        fun safeValueOf(raw: String?): FamilyRole =
            entries.firstOrNull { it.name == raw } ?: MEMBER
    }
}

@Keep
@IgnoreExtraProperties
data class FamilyRecord(
    @DocumentId val id: String = "",
    val familyCode: String = "",
    val name: String = "",
    val notice: String = "",
    val logoEmoji: String = "🐉",
    val leaderId: String = "",
    val leaderName: String = "",
    val level: Long = 1L,
    val contributionTotal: Long = 0L,
    val memberCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FamilyMemberRecord(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val avatarUrl: String = "",
    val role: String = FamilyRole.MEMBER.name,
    val contribution: Long = 0L,
    @ServerTimestamp val joinedAt: Timestamp? = null,
) {
    val safeRole: FamilyRole get() = FamilyRole.safeValueOf(role)
}

@Keep
@IgnoreExtraProperties
data class FamilyMessage(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: String = FamilyRole.MEMBER.name,
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class FamilyTaskItem(
    val id: String,
    val title: String,
    val description: String,
    val rewardContribution: Long,
    val coinReward: Long,
)

val DefaultFamilyTasks = listOf(
    FamilyTaskItem("daily_checkin", "Daily Royal Check-In", "Sign in to your Family hall today", 50L, 40L),
    FamilyTaskItem("voice_party", "Join a Voice Party", "Spend 10 mins in a live audio room", 120L, 80L),
    FamilyTaskItem("send_gift", "Gift Solidarity", "Send any gift to a fellow member", 200L, 120L),
    FamilyTaskItem("invite_friend", "Recruit a Member", "Invite a star to join your Family", 350L, 200L),
)

// --- CP Relationship Module Models ---
@Keep
@IgnoreExtraProperties
data class CpRequestRecord(
    @DocumentId val id: String = "",
    val fromUserId: String = "",
    val fromUserName: String = "",
    val fromAvatarUrl: String = "",
    val toUserId: String = "",
    val toUserName: String = "",
    val message: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED, CANCELLED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CpRelationshipRecord(
    @DocumentId val id: String = "",
    val userAId: String = "",
    val userAName: String = "",
    val userAAvatarUrl: String = "",
    val userBId: String = "",
    val userBName: String = "",
    val userBAvatarUrl: String = "",
    val status: String = "ACTIVE", // ACTIVE or UNBOUND
    val coupleScore: Long = 0L,
    val coupleLevel: Long = 1L,
    val startedAtMs: Long = 0L,
    val unboundAtMs: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun partnerIdFor(uid: String): String = if (uid == userAId) userBId else userAId
    fun partnerNameFor(uid: String): String = if (uid == userAId) userBName else userAName
    fun partnerAvatarFor(uid: String): String = if (uid == userAId) userBAvatarUrl else userAAvatarUrl
    fun daysTogether(nowMs: Long = System.currentTimeMillis()): Long {
        if (startedAtMs <= 0L) return 1L
        val endMs = if (unboundAtMs > startedAtMs) unboundAtMs else nowMs
        return (((endMs - startedAtMs) / 86_400_000L) + 1L).coerceAtLeast(1L)
    }
}

// --- Audit Log Model ---
@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val action: String = "",
    val target: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

// --- Profile Edit Options ---
data class CountryOption(val code: String, val name: String, val flag: String)

val SupportedCountries = listOf(
    CountryOption("IN", "India", "🇮🇳"),
    CountryOption("AE", "UAE", "🇦🇪"),
    CountryOption("SA", "Saudi Arabia", "🇸🇦"),
    CountryOption("CN", "China", "🇨🇳"),
    CountryOption("ID", "Indonesia", "🇮🇩"),
    CountryOption("MY", "Malaysia", "🇲🇾"),
    CountryOption("PK", "Pakistan", "🇵🇰"),
    CountryOption("BD", "Bangladesh", "🇧🇩"),
    CountryOption("US", "United States", "🇺🇸"),
    CountryOption("GB", "United Kingdom", "🇬🇧"),
)

data class ProfileBackgroundOption(
    val key: String,
    val label: String,
    val startHex: Long,
    val midHex: Long,
    val endHex: Long,
    val coinCost: Long = 0L,
)

val ProfileBackgroundCatalog = listOf(
    ProfileBackgroundOption("GOLD_IMPERIAL", "Imperial Black Gold", 0xFF07050A, 0xFF1F1607, 0xFF0D0A05, 0L),
    ProfileBackgroundOption("DRAGON_THRONE", "Dragon Ember", 0xFF0B0404, 0xFF33110A, 0xFF100704, 0L),
    ProfileBackgroundOption("JADE_PALACE", "Jade Dynasty", 0xFF040D0B, 0xFF0C2E24, 0xFF060B09, 200L),
    ProfileBackgroundOption("STARLIGHT_SILK", "Starlight Obsidian", 0xFF07060F, 0xFF1D1433, 0xFF0A0810, 350L),
    ProfileBackgroundOption("GOLDEN_PHOENIX", "Golden Phoenix", 0xFF140C03, 0xFF4A2E07, 0xFF0E0803, 500L),
)

// Built-in premium items for the extended 10-category store (merged live with admin-published profile_assets)
val BuiltInExtendedStoreItems = listOf(
    ProfileAssetItem("bi_entry_dragon", "entry_dragon_gold", "Golden Dragon Entry", StoreAssetCategory.ENTRY_EFFECTS.name, AssetFormat.APNG.name, 450L, "COINS", 30L, 1L, 0L, false, true, "", "Blazing 3D golden dragon announcement on room entry", 0xFFD4AF37),
    ProfileAssetItem("bi_entry_phoenix", "entry_phoenix_car", "Phoenix Sovereign Car", StoreAssetCategory.ENTRY_EFFECTS.name, AssetFormat.GIF.name, 900L, "COINS", 30L, 3L, 1L, false, true, "", "Wings of fire & royal gold sparks sweep the room", 0xFFFF8F00),
    ProfileAssetItem("bi_entry_lotus", "entry_gold_lotus", "Imperial Lotus Bloom", StoreAssetCategory.ENTRY_EFFECTS.name, AssetFormat.PNG.name, 0L, "COINS", 0L, 0L, 0L, true, true, "", "Graceful golden lotus petals greet the stage", 0xFFFFD54F),
    ProfileAssetItem("bi_name_gold", "name_royal_gold", "Royal Gold Glow", StoreAssetCategory.NAME_EFFECTS.name, AssetFormat.PNG.name, 220L, "COINS", 30L, 0L, 0L, false, true, "", "Metallic gold shimmering nameplate gradient", 0xFFFFD54F),
    ProfileAssetItem("bi_name_crimson", "name_crimson_dynasty", "Crimson Dynasty Name", StoreAssetCategory.NAME_EFFECTS.name, AssetFormat.GIF.name, 380L, "COINS", 30L, 2L, 0L, false, true, "", "Deep ruby & gold pulsing display name", 0xFFFF3868),
    ProfileAssetItem("bi_bubble_gold", "bubble_imperial_gold", "Imperial Gold Bubble", StoreAssetCategory.CHAT_BUBBLES.name, AssetFormat.PNG.name, 200L, "COINS", 30L, 0L, 0L, false, true, "", "Dark obsidian chat bubble with gilded corner trim", 0xFFD4AF37),
    ProfileAssetItem("bi_bubble_jade", "bubble_jade_crest", "Jade Crest Bubble", StoreAssetCategory.CHAT_BUBBLES.name, AssetFormat.PNG.name, 320L, "COINS", 30L, 1L, 0L, false, true, "", "Emerald-gold translucent chat frame", 0xFF00E676),
    ProfileAssetItem("bi_gift_throne", "gift_gold_throne", "Golden Dragon Throne", StoreAssetCategory.GIFTS.name, AssetFormat.APNG.name, 500L, "COINS", 0L, 0L, 0L, false, true, "", "Signature VIP keepsake gift stored in My Gifts", 0xFFFFC107),
    ProfileAssetItem("bi_gift_ring", "gift_cp_ring", "Eternal Couple Ring", StoreAssetCategory.GIFTS.name, AssetFormat.GIF.name, 350L, "COINS", 0L, 0L, 0L, false, true, "", "Golden diamond vow ring for CP couples", 0xFFFF4081),
    ProfileAssetItem("bi_bg_palace", "bg_imperial_hall", "Imperial Gold Hall", StoreAssetCategory.BACKGROUNDS.name, AssetFormat.PNG.name, 400L, "COINS", 60L, 0L, 0L, false, true, "", "3D black marble & gold arch profile canvas", 0xFFD4AF37),
    ProfileAssetItem("bi_decor_lantern", "decor_gold_lantern", "Royal Palace Lanterns", StoreAssetCategory.ROOM_DECORATIONS.name, AssetFormat.GIF.name, 280L, "COINS", 30L, 0L, 0L, false, true, "", "Floating glowing golden lanterns for party rooms", 0xFFFFB300),
    ProfileAssetItem("bi_decor_curtain", "decor_silk_drape", "Black Gold Silk Curtain", StoreAssetCategory.ROOM_DECORATIONS.name, AssetFormat.PNG.name, 480L, "COINS", 30L, 2L, 0L, false, true, "", "Velvet stage drapes lined with metallic gold", 0xFF9C4DFF),
    ProfileAssetItem("bi_special_seal", "special_imperial_seal", "Imperial Jade Seal", StoreAssetCategory.SPECIAL_ITEMS.name, AssetFormat.SVG.name, 1200L, "COINS", 90L, 4L, 1L, false, true, "", "Rare emblem showcasing supreme VIP prestige", 0xFFFFE082),
    ProfileAssetItem("bi_special_key", "special_vip_key", "Golden Throne Key", StoreAssetCategory.SPECIAL_ITEMS.name, AssetFormat.SVG.name, 850L, "COINS", 60L, 2L, 0L, false, true, "", "Collector token granting glowing badge priority", 0xFFD4AF37),
    // Mall wheel video-matched Rides & Mic Wave items
    ProfileAssetItem("bi_ride_eagle", "ride_flaming_eagle", "Flaming Eagle", StoreAssetCategory.RIDES.name, AssetFormat.GIF.name, 1000000L, "COINS", 30L, 2L, 0L, false, true, "", "Blazing phoenix eagle swoops across the stage on entry", 0xFFFF7043),
    ProfileAssetItem("bi_ride_transformers", "ride_transformers", "Transformers", StoreAssetCategory.RIDES.name, AssetFormat.APNG.name, 100000L, "COINS", 30L, 1L, 0L, false, true, "", "Electric cyber mecha arrival with lightning burst", 0xFF38BDF8),
    ProfileAssetItem("bi_ride_racing", "ride_racing_car", "Racing Car", StoreAssetCategory.RIDES.name, AssetFormat.GIF.name, 5000000L, "COINS", 30L, 5L, 1L, false, true, "", "Neon supercar hyper-drift across the live party room", 0xFFEC4899),
    ProfileAssetItem("bi_mic_blue_pulse", "mic_blue_pulse", "Blue Pulse", StoreAssetCategory.MIC_WAVE.name, AssetFormat.GIF.name, 300000L, "COINS", 30L, 0L, 0L, false, true, "", "Luminous electric-blue ripple ring around your mic seat", 0xFF60A5FA),
    ProfileAssetItem("bi_mic_golden_sound", "mic_golden_sound", "Golden Sound", StoreAssetCategory.MIC_WAVE.name, AssetFormat.GIF.name, 300000L, "COINS", 30L, 1L, 0L, false, true, "", "Radiant royal-gold acoustic wave around your mic seat", 0xFFFFD54F),
)
