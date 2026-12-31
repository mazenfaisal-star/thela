package com.silah.app

import android.content.Context
import java.time.LocalDate
import java.util.Date

object PrayerRepository {
    val keys = PrayerEngine.keys
    fun localDate(c: Context, date: Date = Date()): LocalDate =
        date.toInstant().atZone(PlaceStore.current(c).zoneId()).toLocalDate()
    fun dateKey(c: Context, date: Date = Date()) = localDate(c, date).toString()

    private data class CacheKey(val day: LocalDate, val place: Place, val method: String,
                                val hanafi: Boolean, val offsets: Map<String, Int>, val zone: String)
    private val cache = object : LinkedHashMap<CacheKey, List<PrayerItem>>(16, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<CacheKey, List<PrayerItem>>?) = size > 16
    }
    fun forDay(c: Context, day: LocalDate): List<PrayerItem> {
        val place = PlaceStore.current(c)
        val key = CacheKey(day, place, PlaceStore.method(c), PlaceStore.hanafi(c), PlaceStore.offsets(c), place.zoneId().id)
        return synchronized(cache) {
            cache.getOrPut(key) { PrayerEngine.calculate(day, place, key.method, key.hanafi, key.offsets) }
        }
    }
    fun today(c: Context, now: Date = Date()) = forDay(c, localDate(c, now))
    fun next(c: Context, now: Date = Date()): PrayerItem? {
        val day = localDate(c, now)
        for (offset in 0L..2L) {
            val p = forDay(c, day.plusDays(offset)).firstOrNull { it.isPrayer && it.time.after(now) }
            if (p != null) return p
        }
        return null
    }
}
