package com.silah.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import java.time.ZoneId
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/** One foreground fix. The app never requests background location. */
object LocationAccess {
    private val worker = Executors.newSingleThreadExecutor()
    fun allowed(c: Context) = listOf(Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION).any {
        ContextCompat.checkSelfPermission(c, it) == PackageManager.PERMISSION_GRANTED
    }
    @Suppress("MissingPermission", "DEPRECATION")
    fun request(c: Context, onResult: (Place?) -> Unit): () -> Unit {
        val app = c.applicationContext
        val manager = app.getSystemService(LocationManager::class.java)
        val handler = Handler(Looper.getMainLooper())
        val cancelled = AtomicBoolean(false)
        var finished = false
        lateinit var listener: LocationListener
        lateinit var timeout: Runnable
        fun cleanup() {
            handler.removeCallbacks(timeout)
            runCatching { manager.removeUpdates(listener) }
        }
        fun complete(location: Location?) {
            if (finished || cancelled.get()) return
            finished = true
            cleanup()
            if (location == null) { onResult(null); return }
            worker.execute {
                val near = runCatching { CityCatalog.nearest(CityCatalog.load(app), location.latitude, location.longitude) }.getOrNull()
                val label = near?.let { "موقعي · ${it.displayName}" } ?: "موقعي الحالي"
                val place = Place(label, near?.country ?: "", location.latitude, location.longitude,
                    ZoneId.systemDefault().id, followDeviceZone = true)
                handler.post { if (!cancelled.get()) onResult(place) }
            }
        }
        listener = object : LocationListener {
            override fun onLocationChanged(location: Location) { complete(location) }
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
            @Deprecated("Deprecated in Android")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }
        timeout = Runnable { complete(null) }
        if (!allowed(app)) {
            handler.post { complete(null) }
        } else {
            var listening = false
            for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
                try {
                    if (manager.isProviderEnabled(provider)) {
                        manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                        listening = true
                    }
                } catch (_: Exception) { }
            }
            if (listening) handler.postDelayed(timeout, 25_000L)
            else handler.post { complete(null) }
        }
        return {
            cancelled.set(true)
            handler.post { finished = true; cleanup() }
        }
    }
}
