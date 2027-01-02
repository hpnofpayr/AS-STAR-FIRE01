package com.example

import com.example.data.BuiltInExtendedStoreItems
import com.example.data.MallWheelCategories
import com.example.data.ManagerNotificationCountries
import com.example.data.NotificationChannel
import com.example.data.NotificationItem
import com.example.data.OfficialTargetCategories
import com.example.data.RoomRankFramesConfig
import com.example.data.StoreAssetCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanFeaturesTest {

    @Test
    fun systemNotification_visibleOnlyToRecipientOrAdmin() {
        val notif = NotificationItem(
            id = "n1",
            userId = "user_a",
            type = "GIFT",
            channel = NotificationChannel.SYSTEM.name,
            title = "Rose received",
            body = "Sent 1 rose"
        )
        assertEquals(NotificationChannel.SYSTEM, notif.resolvedChannel)
        assertTrue(notif.isVisibleTo("user_a", "India", "", 0L, 0L, isAdmin = false))
        assertFalse(notif.isVisibleTo("user_b", "India", "", 0L, 0L, isAdmin = false))
        assertTrue(notif.isVisibleTo("admin_1", "USA", "", 0L, 0L, isAdmin = true))
    }

    @Test
    fun officialNotification_filtersByRoleCategory() {
        val vipNotice = NotificationItem(
            id = "o1",
            userId = "ALL",
            type = "OFFICIAL",
            channel = NotificationChannel.OFFICIAL.name,
            targetCategory = "VIP",
            title = "VIP Gala",
            body = "Bonus coins!"
        )
        assertTrue(vipNotice.isVisibleTo("u1", "India", "", vipLevel = 2L, svipLevel = 0L, isAdmin = false))
        assertTrue(vipNotice.isVisibleTo("u2", "India", "", vipLevel = 0L, svipLevel = 1L, isAdmin = false))
        assertFalse(vipNotice.isVisibleTo("u3", "India", "", vipLevel = 0L, svipLevel = 0L, isAdmin = false))
        assertTrue(vipNotice.isVisibleTo("admin", "India", "", vipLevel = 0L, svipLevel = 0L, isAdmin = true))

        val hostNotice = vipNotice.copy(targetCategory = "HOST")
        assertTrue(hostNotice.isVisibleTo("h1", "India", "OFFICIAL_HOST", 0L, 0L, isAdmin = false))
        assertFalse(hostNotice.isVisibleTo("u4", "India", "", 0L, 0L, isAdmin = false))

        val allNotice = vipNotice.copy(targetCategory = "ALL")
        assertTrue(allNotice.isVisibleTo("u5", "UAE", "", 0L, 0L, isAdmin = false))
    }

    @Test
    fun managerNotification_filtersByCountryAndGlobal() {
        val indiaNotice = NotificationItem(
            id = "m1",
            userId = "ALL",
            type = "MANAGER",
            channel = NotificationChannel.MANAGER.name,
            targetCountry = "India",
            title = "India Host Meet",
            body = "Starts at 8 PM IST"
        )
        assertEquals(NotificationChannel.MANAGER, indiaNotice.resolvedChannel)
        assertTrue(indiaNotice.isVisibleTo("u1", "India", "", 0L, 0L, isAdmin = false))
        assertTrue(indiaNotice.isVisibleTo("u2", "india", "", 0L, 0L, isAdmin = false))
        assertFalse(indiaNotice.isVisibleTo("u3", "Pakistan", "", 0L, 0L, isAdmin = false))
        assertTrue(indiaNotice.isVisibleTo("admin", "USA", "", 0L, 0L, isAdmin = true))

        val globalNotice = indiaNotice.copy(targetCountry = "GLOBAL")
        assertTrue(globalNotice.isVisibleTo("u4", "Saudi Arabia", "", 0L, 0L, isAdmin = false))
        assertTrue(globalNotice.isVisibleTo("u5", "Nepal", "", 0L, 0L, isAdmin = false))
    }

    @Test
    fun mallWheelCategories_includeAllSevenVideoCategoriesAndAllStoreCategories() {
        val expectedLabels = listOf(
            "Avatar Frame",
            "Rides",
            "Entry Banner",
            "Bubble",
            "ID Card",
            "Mic Wave",
            "Profile Card",
        )
        val wheelLabels = MallWheelCategories.map { it.label }
        expectedLabels.forEach { label ->
            assertTrue("Missing Mall category: $label", wheelLabels.contains(label))
        }
        assertEquals(StoreAssetCategory.entries.size, MallWheelCategories.size)
        assertTrue(BuiltInExtendedStoreItems.any { it.safeCategory == StoreAssetCategory.RIDES })
        assertTrue(BuiltInExtendedStoreItems.any { it.safeCategory == StoreAssetCategory.MIC_WAVE })
    }

    @Test
    fun notificationDropdowns_andRankFramesDefaults_areValid() {
        assertTrue(OfficialTargetCategories.any { it.first == "ALL" })
        assertTrue(ManagerNotificationCountries.any { it.first == "GLOBAL" })
        assertTrue(ManagerNotificationCountries.any { it.first == "India" })
        assertTrue(ManagerNotificationCountries.any { it.first == "Indonesia" })
        val cfg = RoomRankFramesConfig()
        assertEquals("", cfg.top1FrameUrl)
        assertEquals("", cfg.top2FrameUrl)
        assertEquals("", cfg.top3FrameUrl)
    }
}
