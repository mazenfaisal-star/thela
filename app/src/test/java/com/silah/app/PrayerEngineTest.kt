package com.silah.app

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class PrayerEngineTest {
    private val day = LocalDate.of(2026, 12, 31)
    @Test fun cairoUsesEgyptianAndValidLocalDate() {
        val place = Place("القاهرة","EG",30.0444,31.2357,"Africa/Cairo")
        val times = PrayerEngine.calculate(day, place)
        assertEquals(6,times.size)
        assertEquals("EGYPTIAN",PrayerEngine.methodFor("EG","AUTO").name)
        assertTrue(times.zipWithNext().all { (a,b) -> a.time.before(b.time) })
        assertEquals(day,times[0].time.toInstant().atZone(place.zoneId()).toLocalDate())
    }
    @Test fun dateLineUsesLocationCivilDate() {
        val place = Place("Apia","WS",-13.83,-171.76,"Pacific/Apia")
        val times = PrayerEngine.calculate(day,place)
        assertTrue(times.isNotEmpty())
        assertEquals(day,times.first { it.key=="dhuhr" }.time.toInstant().atZone(place.zoneId()).toLocalDate())
    }
    @Test fun offsetsAndAsrSchoolApply() {
        val place = Place("Cairo","EG",30.0444,31.2357,"Africa/Cairo")
        val base = PrayerEngine.calculate(day,place)
        val changed = PrayerEngine.calculate(day,place,hanafi=true,offsets=mapOf("fajr" to 5))
        assertEquals(base.first().time,PrayerEngine.calculate(day,place).first().time)
        assertEquals(300000L,changed.first().time.time-base.first().time.time)
        assertTrue(changed.first { it.key=="asr" }.time.after(base.first { it.key=="asr" }.time))
    }
    @Test fun polarFallbackIsLabeled() {
        val place = Place("Tromsø","NO",69.65,18.96,"Europe/Oslo")
        val times = PrayerEngine.calculate(LocalDate.of(2026,6,21),place)
        assertTrue(times.isNotEmpty())
        assertTrue(times.all { it.estimated })
    }
}
