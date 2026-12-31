package com.silah.app

import android.content.Context

/** Local display preferences. No remote account identifier is stored here. */
data class SilahProfile(
    val displayName: String = "",
    val avatar: String = "brand",
    val color: Int = 0
) {
    val label: String get() = displayName.ifBlank { "زائر صلة" }
}

object ProfileStore {
    private fun prefs(c: Context) = c.getSharedPreferences("silah_profile", Context.MODE_PRIVATE)
    fun load(c: Context): SilahProfile {
        val p = prefs(c)
        return SilahProfile(
            p.getString("name", "") ?: "",
            p.getString("avatar", "brand") ?: "brand",
            p.getInt("color", 0).coerceIn(0, 5)
        )
    }
    fun save(c: Context, profile: SilahProfile) {
        prefs(c).edit()
            .putString("name", profile.displayName.trim().take(32))
            .putString("avatar", profile.avatar)
            .putInt("color", profile.color.coerceIn(0, 5))
            .apply()
    }
    fun clear(c: Context) { prefs(c).edit().clear().apply() }
}
