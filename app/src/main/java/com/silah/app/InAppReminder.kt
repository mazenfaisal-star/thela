package com.silah.app

import android.content.Context
import androidx.compose.material3.*
import androidx.compose.runtime.*
import java.util.Date

/** Optional reminder displayed only while the app is open. */
object InAppReminder {
    private fun prefs(context: Context) =
        context.getSharedPreferences("silah_in_app_reminder", Context.MODE_PRIVATE)

    fun enabled(context: Context) = prefs(context).getBoolean("enabled", false)
    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean("enabled", enabled).apply()
    }
    fun lastShown(context: Context) = prefs(context).getString("last_shown", "") ?: ""
    fun markShown(context: Context, key: String) {
        prefs(context).edit().putString("last_shown", key).apply()
    }
}

@Composable
fun PrayerReminderCard(now: Date) {
    val context = androidx.compose.ui.platform.LocalContext.current
    if (!InAppReminder.enabled(context)) return
    val prayer = PrayerRepository.today(context, now).firstOrNull {
        it.isPrayer && now.time - it.time.time in 0L..300_000L
    } ?: return
    val key = PrayerRepository.dateKey(context, now) + ":" + prayer.key
    var lastShown by remember { mutableStateOf(InAppReminder.lastShown(context)) }
    if (key == lastShown) return
    fun dismiss() {
        InAppReminder.markShown(context, key)
        lastShown = key
    }
    AlertDialog(
        onDismissRequest = { dismiss() },
        title = { Text("وقت صلاة ${prayer.name}") },
        text = { Text("الصلاة دخل وقتها. تقدر تراجع المواعيد من الصفحة الرئيسية.") },
        confirmButton = { TextButton(onClick = { dismiss() }) { Text("تم") } }
    )
}
