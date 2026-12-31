package com.silah.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar
import java.util.Date

object AlarmScheduler {
    data class Event(
        val type: String, val key: String, val name: String,
        val triggerAt: Long, val dateKey: String
    )

    private const val PRE_MS = -10 * 60_000L
    private const val LATE_MS = 20 * 60_000L

    /** أقرب حدث جاي: قبل الأذان بـ١٠ دقايق، وقت الأذان، أو تأخير ٢٠ دقيقة. */
    fun nextEvent(now: Date = Date()): Event {
        val nowMs = now.time
        val all = mutableListOf<Event>()
        for (offset in 0..1) {
            val day = Calendar.getInstance().apply { time = now; add(Calendar.DAY_OF_YEAR, offset) }.time
            val dk = Store.dateKey(day)
            PrayerRepository.today(day).filter { it.isPrayer }.forEach { p ->
                listOf("PRE" to PRE_MS, "AT" to 0L, "LATE" to LATE_MS).forEach { (type, delta) ->
                    all += Event(type, p.key, p.name, p.time.time + delta, dk)
                }
            }
        }
        return all.filter { it.triggerAt > nowMs }.minBy { it.triggerAt }
    }

    fun scheduleNext(c: Context) {
        val e = nextEvent()
        val am = c.getSystemService(AlarmManager::class.java)
        val intent = Intent(c, AlarmReceiver::class.java)
            .putExtra("type", e.type).putExtra("key", e.key)
            .putExtra("name", e.name).putExtra("dk", e.dateKey)
        val pi = PendingIntent.getBroadcast(
            c, 1001, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val canExact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        if (canExact) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, e.triggerAt, pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, e.triggerAt, pi)
        }
    }
}