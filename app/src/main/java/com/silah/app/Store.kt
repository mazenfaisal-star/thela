package com.silah.app

import android.content.Context
import java.util.Date

object Store {
    private fun prefs(c: Context) = c.getSharedPreferences("silah", Context.MODE_PRIVATE)
    fun markPrayed(c: Context, key: String, date: String) {
        val p = prefs(c)
        val set = (p.getStringSet("prayed", emptySet()) ?: emptySet()).toMutableSet()
        set.add("$date:$key")
        p.edit().putStringSet("prayed", set).apply()
        AlarmScheduler.scheduleNext(c)
    }
    fun unmarkPrayed(c: Context, key: String, date: String) {
        val p = prefs(c)
        val set = (p.getStringSet("prayed", emptySet()) ?: emptySet()).toMutableSet()
        set.remove("$date:$key")
        p.edit().putStringSet("prayed", set).apply()
        AlarmScheduler.scheduleNext(c)
    }
    fun isPrayed(c: Context, key: String, date: String) =
        (prefs(c).getStringSet("prayed", emptySet()) ?: emptySet()).contains("$date:$key")
    private fun complete(c: Context, day: String) = PrayerEngine.keys.all { isPrayed(c, it, day) }
    fun streak(c: Context, now: Date = Date()): Int {
        val today = PrayerRepository.localDate(c, now)
        var count = 0
        var day = today
        if (complete(c, day.toString())) { count++; day = day.minusDays(1) }
        else day = day.minusDays(1)
        while (complete(c, day.toString())) { count++; day = day.minusDays(1) }
        return count
    }
}
