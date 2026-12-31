package com.silah.app

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.util.Calendar

object WakeAlarm {
    private fun prefs(c: Context) = c.getSharedPreferences("wake_alarm", Context.MODE_PRIVATE)
    fun prayerSoundEnabled(c: Context) = prefs(c).getBoolean("prayer_sound", false)
    fun setPrayerSoundEnabled(c: Context, enabled: Boolean) {
        prefs(c).edit().putBoolean("prayer_sound", enabled).apply()
    }
    fun startPrayerSound(c: Context, name: String): Boolean {
        val i = Intent(c, WakeService::class.java).setAction("PRAYER").putExtra("name", name)
        return try {
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i) else c.startService(i)
            true
        } catch (_: IllegalStateException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
    fun sound(c: Context): Uri = prefs(c).getString("sound", null)?.let { Uri.parse(it) }
        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
    fun setSound(c: Context, uri: Uri) { prefs(c).edit().putString("sound", uri.toString()).apply() }
    private fun pending(c: Context) = PendingIntent.getBroadcast(c, 2002,
        Intent(c, WakeReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    fun schedule(c: Context, hour: Int, minute: Int): Boolean {
        val am = c.getSystemService(AlarmManager::class.java)
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) return false
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        return try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending(c))
            prefs(c).edit().putLong("at", cal.timeInMillis).apply()
            true
        } catch (_: SecurityException) { false }
    }
    fun cancel(c: Context) {
        c.getSystemService(AlarmManager::class.java).cancel(pending(c))
        prefs(c).edit().remove("at").apply()
    }
    fun time(c: Context) = prefs(c).getLong("at", 0L)
    fun restore(c: Context) {
        val at = time(c)
        if (at <= System.currentTimeMillis()) return
        val am = c.getSystemService(AlarmManager::class.java)
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) return
        try { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(c)) }
        catch (_: SecurityException) { }
    }
    fun fired(c: Context) { prefs(c).edit().remove("at").apply() }
}

class WakeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        WakeAlarm.fired(context)
        if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(Intent(context, WakeService::class.java))
        else context.startService(Intent(context, WakeService::class.java))
    }
}

class WakeService : Service() {
    private var ringtone: Ringtone? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val timeout = Runnable { stopSelf() }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
            NotificationChannel("wake", "منبه الاستيقاظ", NotificationManager.IMPORTANCE_HIGH))
        val prayerName = if (intent?.action == "PRAYER") intent.getStringExtra("name") else null
        val openIntent = Intent(this, MainActivity::class.java)
        if (prayerName == null) openIntent.putExtra("wake_photo", true)
        val open = PendingIntent.getActivity(this, 2003, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this, 2004,
            Intent(this, WakeService::class.java).setAction("STOP"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(this, "wake")
            .setSmallIcon(R.drawable.ic_stat_silah)
            .setContentTitle(if (prayerName != null) "صلة — صلاة $prayerName" else "صلة — وقت الاستيقاظ")
            .setContentText("اضغط لإيقاف المنبه")
            .setContentIntent(open).setOngoing(true)
            .addAction(0, "إيقاف", stop).build()
        startForeground(2003, notification)
        if (intent?.action == "STOP") { stopSelf(); return START_NOT_STICKY }
        try {
            ringtone?.stop()
            ringtone = RingtoneManager.getRingtone(this, WakeAlarm.sound(this))
            if (Build.VERSION.SDK_INT >= 28) ringtone?.isLooping = true
            ringtone?.play()
            handler.removeCallbacks(timeout)
            handler.postDelayed(timeout, if (prayerName != null) 60_000L else 5 * 60_000L)
        } catch (_: Exception) { }
        return START_NOT_STICKY
    }
    override fun onDestroy() { handler.removeCallbacks(timeout); ringtone?.stop(); ringtone = null; super.onDestroy() }
}


