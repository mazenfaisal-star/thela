package com.silah.app

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** تخزين محلي بسيط: إيه الصلوات اللي اتصلّت + حساب الـ Streak. كله على الجهاز. */
object Store {
    private fun sp(c: Context) = c.getSharedPreferences("silah", Context.MODE_PRIVATE)

    fun dateKey(d: Date): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d)

    fun markPrayed(c: Context, key: String, date: String) {
        val s = sp(c)
        val set = (s.getStringSet("prayed", emptySet()) ?: emptySet()).toMutableSet()
        set.add("$date:$key")
        s.edit().putStringSet("prayed", set).apply()
    }

    fun isPrayed(c: Context, key: String, date: String): Boolean =
        (sp(c).getStringSet("prayed", emptySet()) ?: emptySet()).contains("$date:$key")

    private fun dayComplete(c: Context, date: String) =
        PrayerRepository.keys.all { isPrayed(c, it, date) }

    /** عدد الأيام المتتالية اللي اتصلّت فيها الخمس صلوات (اليوم يتحسب لو خلص). */
    fun streak(c: Context, now: Date = Date()): Int {
        val cal = Calendar.getInstance().apply { time = now }
        var count = 0
        if (dayComplete(c, dateKey(cal.time))) count++
        cal.add(Calendar.DAY_OF_YEAR, -1)
        while (dayComplete(c, dateKey(cal.time))) {
            count++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return count
    }
}