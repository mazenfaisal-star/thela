package com.silah.app

import android.content.Context
import java.io.InputStreamReader
import java.text.Normalizer
import java.time.ZoneId
import java.util.Locale
import java.util.zip.GZIPInputStream
import kotlin.math.*

data class Place(
    val name: String, val country: String, val latitude: Double, val longitude: Double,
    val zone: String, val followDeviceZone: Boolean = false
) {
    fun zoneId(): ZoneId = if (followDeviceZone) ZoneId.systemDefault()
        else runCatching { ZoneId.of(zone) }.getOrDefault(ZoneId.systemDefault())
    fun countryName(): String = if (country.isBlank()) "" else
        Locale("", country).getDisplayCountry(Locale("ar"))
}

object PlaceStore {
    private const val PREF = "silah_location"
    val cairo = Place("القاهرة", "EG", 30.0444, 31.2357, "Africa/Cairo")
    private fun prefs(c: Context) = c.getSharedPreferences(PREF, Context.MODE_PRIVATE)
    fun introSeen(c: Context) = prefs(c).getBoolean("intro_seen", false)
    fun setIntroSeen(c: Context) { prefs(c).edit().putBoolean("intro_seen", true).apply() }
    fun current(c: Context): Place {
        val p = prefs(c)
        if (!p.contains("lat")) return cairo
        return Place(p.getString("name", "موقعي") ?: "موقعي", p.getString("country", "") ?: "",
            p.getString("lat", "")?.toDoubleOrNull() ?: cairo.latitude,
            p.getString("lon", "")?.toDoubleOrNull() ?: cairo.longitude,
            p.getString("zone", "Africa/Cairo") ?: "Africa/Cairo", p.getBoolean("follow", false))
    }
    fun save(c: Context, place: Place) {
        prefs(c).edit().putString("name", place.name).putString("country", place.country)
            .putString("lat", place.latitude.toString()).putString("lon", place.longitude.toString())
            .putString("zone", place.zone).putBoolean("follow", place.followDeviceZone).apply()
    }
    fun method(c: Context) = prefs(c).getString("method", "AUTO") ?: "AUTO"
    fun hanafi(c: Context) = prefs(c).getBoolean("hanafi", false)
    fun offsets(c: Context): Map<String, Int> = (PrayerEngine.keys + "sunrise").associateWith { prefs(c).getInt("offset_$it", 0) }
    fun setOffset(c: Context, key: String, value: Int) { prefs(c).edit().putInt("offset_$key", value.coerceIn(-30, 30)).apply() }
    fun setMethod(c: Context, v: String) { prefs(c).edit().putString("method", v).apply() }
    fun setHanafi(c: Context, v: Boolean) { prefs(c).edit().putBoolean("hanafi", v).apply() }

    fun notifications(c: Context) = prefs(c).getBoolean("notifications", true)
    fun setNotifications(c: Context, v: Boolean) { prefs(c).edit().putBoolean("notifications", v).apply() }
    fun late(c: Context) = prefs(c).getBoolean("late", true)
    fun setLate(c: Context, v: Boolean) { prefs(c).edit().putBoolean("late", v).apply() }
}

data class City(val native: String, val ascii: String, val arabic: String,
                val lat: Double, val lon: Double, val country: String, val zone: String) {
    val displayName get() = arabic.substringBefore('|').ifBlank { native }
    fun place() = Place(displayName, country, lat, lon, zone)
    val searchText by lazy { CityCatalog.normalize("$native $ascii $arabic $country") }
}

object CityCatalog {
    @Volatile private var cached: List<City>? = null
    fun load(c: Context): List<City> = cached ?: synchronized(this) {
        cached ?: c.assets.open("cities.tsv.gz").use { raw ->
            GZIPInputStream(raw).bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.mapNotNull { line ->
                    val f = line.split('\t')
                    if (f.size != 7) return@mapNotNull null
                    val lat = f[3].toDoubleOrNull() ?: return@mapNotNull null
                    val lon = f[4].toDoubleOrNull() ?: return@mapNotNull null
                    if (runCatching { ZoneId.of(f[6]) }.isFailure) return@mapNotNull null
                    City(f[0], f[1], f[2], lat, lon, f[5], f[6])
                }.toList()
            }
        }.also { cached = it }
    }
    fun normalize(s: String): String = Normalizer.normalize(s.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").replace(Regex("[أإآٱ]"), "ا").replace("ى", "ي").trim()
    fun search(cities: List<City>, query: String): List<City> {
        val q = normalize(query)
        if (q.length < 2) return emptyList()
        return cities.asSequence().filter { it.searchText.contains(q) }.take(40).toList()
    }
    fun nearest(cities: List<City>, lat: Double, lon: Double): City? {
        var best: City? = null
        var distance = Double.MAX_VALUE
        val rad = PI / 180
        for (city in cities) {
            val a = sin((city.lat-lat)*rad/2).pow(2) +
                cos(lat*rad)*cos(city.lat*rad)*sin((city.lon-lon)*rad/2).pow(2)
            if (a < distance) { distance = a; best = city }
        }
        // A nearby city supplies only a label and country, never the GPS coordinates.
        return if (distance < sin(100.0 / 6371.0 / 2).pow(2)) best else null
    }
}
