package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

// --- Multilingual Architecture (English & Hindi) ---
enum class AppLanguage(val code: String, val label: String) {
    EN("en", "EN"),
    HI("hi", "हिं")
}

data class LocalizedLabels(
    val home: String,
    val moments: String,
    val create: String,
    val inbox: String,
    val profile: String,
    val searchRooms: String,
    val events: String,
    val ranking: String,
    val relationship: String,
    val tabCountry: String,
    val tabPopular: String,
    val tabHot: String,
    val tabMine: String,
    val tabFollowing: String,
    val recommended: String,
    val newRooms: String,
    val officialRooms: String,
    val friendsOnline: String,
    val trendingHosts: String,
    val joinRoom: String,
)

fun appLabelsFor(lang: AppLanguage): LocalizedLabels = when (lang) {
    AppLanguage.EN -> LocalizedLabels(
        home = "Home",
        moments = "Moments",
        create = "Create",
        inbox = "Inbox",
        profile = "Profile",
        searchRooms = "Search Room ID / Host / Name…",
        events = "Events",
        ranking = "Ranking",
        relationship = "CP Hub",
        tabCountry = "Country",
        tabPopular = "Popular",
        tabHot = "Hot",
        tabMine = "Mine",
        tabFollowing = "Following",
        recommended = "Recommended Rooms",
        newRooms = "New Rooms",
        officialRooms = "Official Rooms",
        friendsOnline = "Friends Online",
        trendingHosts = "Trending Hosts",
        joinRoom = "Join",
    )
    AppLanguage.HI -> LocalizedLabels(
        home = "होम",
        moments = "मोमेंट्स",
        create = "बनाएँ",
        inbox = "इनबॉक्स",
        profile = "प्रोफ़ाइल",
        searchRooms = "रूम ID / होस्ट / नाम खोजें…",
        events = "इवेंट्स",
        ranking = "रैंकिंग",
        relationship = "CP हब",
        tabCountry = "देश",
        tabPopular = "पॉपुलर",
        tabHot = "हॉट",
        tabMine = "मेरा",
        tabFollowing = "फ़ॉलोइंग",
        recommended = "सुझाए गए रूम",
        newRooms = "नए रूम",
        officialRooms = "ऑफ़िशियल रूम",
        friendsOnline = "ऑनलाइन दोस्त",
        trendingHosts = "ट्रेंडिंग होस्ट",
        joinRoom = "जुड़ें",
    )
}

// --- Promotional Banners (Admin Controlled) ---
enum class BannerCategory(val label: String) {
    OFFICIAL("Official Event"),
    RECHARGE("Recharge Event"),
    FESTIVAL("Festival Event"),
    VIP("VIP Promo"),
    SVIP("SVIP Promo"),
    ROOM("Special Room");

    companion object {
        fun safeValueOf(raw: String?): BannerCategory =
            entries.firstOrNull { it.name == raw } ?: OFFICIAL
    }
}

@Keep
@IgnoreExtraProperties
data class PromoBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = BannerCategory.OFFICIAL.name,
    val imageUrl: String = "",
    val ctaLabel: String = "Explore",
    val startHex: Long = 0xFF3E2607,
    val endHex: Long = 0xFF140D05,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val safeCategory: BannerCategory get() = BannerCategory.safeValueOf(category)
}

val DefaultDemoBanners = listOf(
    PromoBanner("b1", "Royal Gold Grand Fest", "Win 50,000 Coins, SVIP 10 Frame & Dragon Entry!", BannerCategory.OFFICIAL.name, "", "Join Event", 0xFF5A3806, 0xFF1A0E04, true),
    PromoBanner("b2", "VIP & SVIP 1–10 Carnival", "Unlock exclusive golden crowns & daily coin bonuses", BannerCategory.VIP.name, "", "Open VIP", 0xFF3B2609, 0xFF100B06, true),
    PromoBanner("b3", "First Recharge Bonus +30%", "Top up coins today for limited gold frames", BannerCategory.RECHARGE.name, "", "Recharge", 0xFF133A2A, 0xFF071711, true),
    PromoBanner("b4", "Festival Party Night", "Top voice rooms earn triple Spark ranking points", BannerCategory.FESTIVAL.name, "", "Explore", 0xFF4F1322, 0xFF17060A, true),
)

// --- Room Privacy & Create Config ---
enum class RoomPrivacy(val label: String) {
    PUBLIC("Public"),
    PRIVATE("Private"),
    PASSWORD("Password");

    companion object {
        fun safeValueOf(raw: String?): RoomPrivacy =
            entries.firstOrNull { it.name == raw } ?: PUBLIC
    }
}

data class CreateRoomRequest(
    val title: String,
    val announcement: String,
    val welcomeMessage: String,
    val category: RoomCategory,
    val themeKey: RoomThemeKey,
    val country: CountryOption,
    val privacy: RoomPrivacy,
    val password: String,
    val seatCount: Int,
    val allowGuestJoin: Boolean,
    val allowInvites: Boolean,
)

// --- Moment Comments & Social Reports ---
@Keep
@IgnoreExtraProperties
data class MomentComment(
    @DocumentId val id: String = "",
    val momentId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FollowerEdge(
    @DocumentId val id: String = "",
    val followerId: String = "",
    val targetHostId: String = "",
    val targetHostName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FriendRequestRecord(
    @DocumentId val id: String = "",
    val fromUserId: String = "",
    val fromUserName: String = "",
    val fromAvatarUrl: String = "",
    val toUserId: String = "",
    val toUserName: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val threadId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val receiverId: String = "",
    val text: String = "",
    val msgKind: String = "TEXT", // TEXT, VOICE, IMAGE, VIDEO, GIFT, ROOM_INVITE, CP_INVITE, PROFILE
    val reaction: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

enum class NotificationChannel(val label: String) {
    SYSTEM("System"),
    OFFICIAL("Official"),
    MANAGER("Manager"),
}

val OfficialTargetCategories = listOf(
    "ALL" to "All Users",
    "OFFICIAL" to "Officials",
    "HOST" to "Hosts",
    "AGENCY" to "Agencies",
    "COIN_SELLER" to "Coin Sellers",
    "VIP" to "VIP / SVIP",
)

val ManagerNotificationCountries = listOf(
    "GLOBAL" to "Global (All Countries)",
    "India" to "India",
    "Pakistan" to "Pakistan",
    "Bangladesh" to "Bangladesh",
    "UAE" to "UAE",
    "Saudi Arabia" to "Saudi Arabia",
    "USA" to "USA",
    "UK" to "UK",
    "Nepal" to "Nepal",
    "Indonesia" to "Indonesia",
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "OFFICIAL", // FOLLOWER, FRIEND, CP, FAMILY, ROOM_INVITE, GIFT, AGENCY, LIKE, OFFICIAL, MANAGER
    val channel: String = "", // SYSTEM, OFFICIAL, MANAGER (blank falls back based on type)
    val targetCategory: String = "ALL", // ALL, OFFICIAL, HOST, AGENCY, COIN_SELLER, VIP
    val targetCountry: String = "GLOBAL", // GLOBAL or exact country name
    val title: String = "",
    val body: String = "",
    val senderId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val resolvedChannel: NotificationChannel
        get() = when {
            channel.equals("MANAGER", ignoreCase = true) || type.equals("MANAGER", ignoreCase = true) -> NotificationChannel.MANAGER
            channel.equals("OFFICIAL", ignoreCase = true) || type.equals("OFFICIAL", ignoreCase = true) -> NotificationChannel.OFFICIAL
            else -> NotificationChannel.SYSTEM
        }

    fun isVisibleTo(
        userId: String,
        userCountry: String,
        userActiveTag: String,
        vipLevel: Long,
        svipLevel: Long,
        isAdmin: Boolean,
        isHost: Boolean = false,
        isAgency: Boolean = false,
    ): Boolean {
        if (isAdmin) return true
        // Direct user notifications are always visible to their owner
        if (this.userId == userId) return true
        if (this.userId != "ALL") return false

        return when (resolvedChannel) {
            NotificationChannel.MANAGER -> {
                val target = targetCountry.trim()
                target.isBlank() ||
                    target.equals("GLOBAL", ignoreCase = true) ||
                    target.equals(userCountry.trim(), ignoreCase = true)
            }
            NotificationChannel.OFFICIAL -> {
                when (targetCategory.uppercase()) {
                    "", "ALL" -> true
                    "OFFICIAL" -> userActiveTag.contains("OFFICIAL", ignoreCase = true) || userActiveTag.contains("ADMIN", ignoreCase = true)
                    "HOST" -> isHost || userActiveTag.contains("HOST", ignoreCase = true)
                    "AGENCY" -> isAgency || userActiveTag.contains("AGENCY", ignoreCase = true)
                    "COIN_SELLER" -> userActiveTag.contains("COIN_SELLER", ignoreCase = true) || userActiveTag.contains("SELLER", ignoreCase = true)
                    "VIP" -> vipLevel > 0L || svipLevel > 0L
                    else -> true
                }
            }
            NotificationChannel.SYSTEM -> this.userId == userId || this.userId == "ALL"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class ContentReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "MOMENT", // MOMENT, MESSAGE, ROOM, USER
    val targetId: String = "",
    val reason: String = "",
    val status: String = "OPEN", // OPEN, RESOLVED
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DynamicEventRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "DAILY", // DAILY, WEEKLY, SPECIAL, RECHARGE, GIFT
    val description: String = "",
    val rewardSummary: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)
