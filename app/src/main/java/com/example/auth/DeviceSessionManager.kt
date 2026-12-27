package com.example.auth

import android.content.Context
import java.util.UUID

/**
 * Persists a stable install-scoped device ID and 1-year session expiry helper
 * for single-device login enforcement in AS Star Fire.
 */
object DeviceSessionManager {
    private const val PREFS_NAME = "starfire_device_session"
    private const val KEY_DEVICE_ID = "local_device_id"
    const val ONE_YEAR_MS: Long = 365L * 24L * 60L * 60L * 1000L

    fun getOrCreateDeviceId(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val fresh = "dev_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        prefs.edit().putString(KEY_DEVICE_ID, fresh).apply()
        return fresh
    }

    fun oneYearFromNowMs(): Long = System.currentTimeMillis() + ONE_YEAR_MS
}
