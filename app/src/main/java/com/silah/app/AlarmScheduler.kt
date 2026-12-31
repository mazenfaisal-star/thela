package com.silah.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Date

object AlarmScheduler {
    data class Event(val type: String, val key: String, val name: String, val triggerAt: Long, val dateKey: String)
    fun nextEvent(c: Context, now: Date = Date()): Event? {
        if (!PlaceStore.notifications(c)) return null
        val today = PrayerRepository.localDate(c, now)
        val events = mutableListOf<Event>()
        // Include yesterday's late reminder and tomorrow's pre-prayer reminder near midnight.
        for (offset in -1L..2L) {
            val day = today.plusDays(offset)
            for (p in PrayerRepository.forDay(c, day).filter { it.isPrayer }) {
                val dk = day.toString()
                val times = mutableListOf("PRE" to -600_000L, "AT" to 0L)
                if (PlaceStore.late(c) && !Store.isPrayed(c, p.key, dk)) times += "LATE" to 1_200_000L
                for ((type, delta) in times) {
                    val at = p.time.time + delta
                    if (at > now.time) events += Event(type, p.key, p.name, at, dk)
                }
            }
        }
        return events.minByOrNull { it.triggerAt }
    }
    private fun pending(c: Context, e: Event? = null): PendingIntent {
        val i = Intent(c, AlarmReceiver::class.java)
        if (e != null) i.putExtra("type", e.type).putExtra("key", e.key)
            .putExtra("name", e.name).putExtra("dk", e.dateKey)
        return PendingIntent.getBroadcast(c, 1001, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
    fun scheduleNext(c: Context) {
        val am = c.getSystemService(AlarmManager::class.java)
        val e = nextEvent(c)
        if (e == null) { am.cancel(pending(c)); return }
        val pi = pending(c, e)
        val exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        if (exact) {
            try { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, e.triggerAt, pi); return }
            catch (_: SecurityException) { }
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, e.triggerAt, pi)
    }
}
