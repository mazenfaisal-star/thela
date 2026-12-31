package com.silah.app

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifier.ensureChannel(this)
        AlarmScheduler.scheduleNext(this)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF95E8BE), background = androidx.compose.ui.graphics.Color(0xFF101D24), surface = androidx.compose.ui.graphics.Color(0xFF101D24))) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    var wakePhoto by remember { mutableStateOf(intent.getBooleanExtra("wake_photo", false)) }
                    Surface(Modifier.fillMaxSize()) {
                        if (wakePhoto) {
                            PrayerCameraScreen(
                                onCancel = { wakePhoto = false },
                                onCaptured = {
                                    stopService(Intent(this@MainActivity, WakeService::class.java))
                                    wakePhoto = false
                                },
                                wakePhoto = true
                            )
                        } else SilahScreen()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AlarmScheduler.scheduleNext(this) // لو المستخدم لسه مفعّل صلاحية التنبيه الدقيق
    }
}

@Composable
fun SilahScreen() {
    val ctx = LocalContext.current
    var now by remember { mutableStateOf(Date()) }
    var tab by remember { mutableStateOf("home") }
    var wakeSettings by remember { mutableStateOf(false) }
    var captureKey by remember { mutableStateOf<String?>(null) }
    var captureDate by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { while (true) { now = Date(); delay(1000) } }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            androidx.core.content.ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
            != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val selected = captureKey
    if (selected != null) {
        androidx.activity.compose.BackHandler { captureKey = null }
        PrayerCameraScreen(onCancel = { captureKey = null }, onCaptured = {
            Store.markPrayed(ctx, selected, captureDate)
            captureKey = null
            now = Date()
        })
        return
    }
    if (wakeSettings) {
        WakeSettings(onBack = { wakeSettings = false })
        return
    }
    val am = remember { ctx.getSystemService(AlarmManager::class.java) }
    val canExact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
    SilahDashboard(
        now = now, tab = tab, onTab = { tab = it },
        canExact = canExact,
        onPrayer = { key -> captureDate = Store.dateKey(now); captureKey = key },
        onWake = { wakeSettings = true },
        onExact = {
            if (Build.VERSION.SDK_INT >= 31) ctx.startActivity(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
            )
        }
    )
}
