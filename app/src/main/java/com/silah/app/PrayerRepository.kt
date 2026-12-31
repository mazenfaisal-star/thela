package com.silah.app

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.util.Calendar
import java.util.Date

data class PrayerItem(
    val key: String,
    val name: String,
    val time: Date,
    val isPrayer: Boolean = true
)

object PrayerRepository {
    // القاهرة افتراضيًا. بعدين هنخلي المستخدم يختار مدينته.
    private val cairo = Coordinates(30.0444, 31.2357)

    val keys = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")

    fun today(date: Date = Date(), coords: Coordinates = cairo): List<PrayerItem> {
        val params = CalculationMethod.EGYPTIAN.parameters
        val t = PrayerTimes(coords, DateComponents.from(date), params)
        return listOf(
            PrayerItem("fajr", "الفجر", t.fajr),
            PrayerItem("sunrise", "الشروق", t.sunrise, isPrayer = false),
            PrayerItem("dhuhr", "الظهر", t.dhuhr),
            PrayerItem("asr", "العصر", t.asr),
            PrayerItem("maghrib", "المغرب", t.maghrib),
            PrayerItem("isha", "العشاء", t.isha),
        )
    }

    fun next(now: Date = Date(), coords: Coordinates = cairo): PrayerItem {
        today(now, coords).filter { it.isPrayer }.firstOrNull { it.time.after(now) }
            ?.let { return it }
        val tomorrow = Calendar.getInstance().apply { time = now; add(Calendar.DAY_OF_YEAR, 1) }.time
        return today(tomorrow, coords).first()
    }
}