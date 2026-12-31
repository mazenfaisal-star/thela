package com.silah.app

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.HighLatitudeRule
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Date
import kotlin.math.abs

data class PrayerItem(val key: String, val name: String, val time: Date,
                      val isPrayer: Boolean = true, val estimated: Boolean = false)

object PrayerEngine {
    val keys = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
    val methods = linkedMapOf(
        "AUTO" to "تلقائي حسب البلد", "EGYPTIAN" to "الهيئة المصرية",
        "MUSLIM_WORLD_LEAGUE" to "رابطة العالم الإسلامي", "KARACHI" to "جامعة كراتشي",
        "UMM_AL_QURA" to "أم القرى", "DUBAI" to "دبي", "KUWAIT" to "الكويت",
        "QATAR" to "قطر", "SINGAPORE" to "سنغافورة", "NORTH_AMERICA" to "أمريكا الشمالية",
        "MOON_SIGHTING_COMMITTEE" to "لجنة رؤية الهلال"
    )
    fun methodFor(country: String, selection: String): CalculationMethod {
        val name = if (selection != "AUTO" && methods.containsKey(selection)) selection else when(country.uppercase()) {
            "EG", "LY", "SD" -> "EGYPTIAN"
            "SA" -> "UMM_AL_QURA"
            "AE" -> "DUBAI"
            "KW" -> "KUWAIT"
            "QA" -> "QATAR"
            "SG" -> "SINGAPORE"
            "PK", "IN", "BD", "AF" -> "KARACHI"
            "US", "CA" -> "NORTH_AMERICA"
            else -> "MUSLIM_WORLD_LEAGUE"
        }
        return runCatching { CalculationMethod.valueOf(name) }.getOrDefault(CalculationMethod.MUSLIM_WORLD_LEAGUE)
    }

    /** Returns absolute instants for the civil date at the selected location. */
    fun calculate(day: LocalDate, place: Place, method: String = "AUTO", hanafi: Boolean = false,
                  offsets: Map<String, Int> = emptyMap()): List<PrayerItem> {
        val zone = place.zoneId()
        val params = methodFor(place.country, method).parameters.apply {
            madhab = if (hanafi) Madhab.HANAFI else Madhab.SHAFI
            if (abs(place.latitude) > 48) highLatitudeRule = HighLatitudeRule.TWILIGHT_ANGLE
        }
        fun calculateAt(lat: Double): PrayerTimes? {
            var sourceDay = day
            repeat(3) {
                val t = runCatching {
                    PrayerTimes(Coordinates(lat, place.longitude),
                        DateComponents(sourceDay.year, sourceDay.monthValue, sourceDay.dayOfMonth), params)
                }.getOrNull() ?: return null
                val noon = t.dhuhr ?: return null
                if (t.fajr == null || t.sunrise == null || t.asr == null || t.maghrib == null || t.isha == null) return null
                val actual = noon.toInstant().atZone(zone).toLocalDate()
                val difference = ChronoUnit.DAYS.between(actual, day)
                if (difference == 0L) return t
                sourceDay = sourceDay.plusDays(difference)
            }
            return null
        }
        var estimated = false
        val t = calculateAt(place.latitude) ?: run {
            // Polar day/night has no sunrise or sunset. Clearly label the fallback.
            estimated = true
            calculateAt(if (place.latitude < 0) -48.5 else 48.5)
        } ?: return emptyList()
        fun adjusted(key: String, date: Date) =
            Date(Math.floorDiv(date.time, 60_000L) * 60_000L + (offsets[key] ?: 0).coerceIn(-30, 30) * 60_000L)
        return listOf(
            PrayerItem("fajr", "الفجر", adjusted("fajr", t.fajr), estimated=estimated),
            PrayerItem("sunrise", "الشروق", adjusted("sunrise", t.sunrise), false, estimated),
            PrayerItem("dhuhr", "الظهر", adjusted("dhuhr", t.dhuhr), estimated=estimated),
            PrayerItem("asr", "العصر", adjusted("asr", t.asr), estimated=estimated),
            PrayerItem("maghrib", "المغرب", adjusted("maghrib", t.maghrib), estimated=estimated),
            PrayerItem("isha", "العشاء", adjusted("isha", t.isha), estimated=estimated)
        )
    }
}
