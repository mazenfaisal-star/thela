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
            MaterialTheme(colorScheme = darkColorScheme()) {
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
    LaunchedEffect(Unit) { while (true) { now = Date(); delay(1000) } }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    val am = remember { ctx.getSystemService(AlarmManager::class.java) }
    val canExact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()

    val dk = Store.dateKey(now)
    val prayers = PrayerRepository.today(now)
    val next = PrayerRepository.next(now)
    val streak = Store.streak(ctx, now)
    val fmt = remember { SimpleDateFormat("hh:mm a", Locale("ar")) }

    val secs = ((next.time.time - now.time) / 1000).coerceAtLeast(0)
    val countdown = "%02d:%02d:%02d".format(secs / 3600, (secs % 3600) / 60, secs % 60)

    var wakeSettings by remember { mutableStateOf(false) }
    if (wakeSettings) {
        WakeSettings(onBack = { wakeSettings = false })
        return
    }
    var captureKey by remember { mutableStateOf<String?>(null) }
    val selected = captureKey
    if (selected != null) {
        PrayerCameraScreen(onCancel = { captureKey = null }, onCaptured = {
            Store.markPrayed(ctx, selected, dk)
            captureKey = null
            now = Date()
        })
        return
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text("صلة", fontSize = 36.sp)
        Text("🔥 Streak: $streak يوم", fontSize = 18.sp)
        Spacer(Modifier.height(16.dp))
        Text("الصلاة الجاية: ${next.name}", fontSize = 20.sp)
        Text(countdown, fontSize = 48.sp)

        if (!canExact) {
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                ctx.startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
                )
            }) { Text("فعّل التنبيهات الدقيقة") }
        }

        TextButton(onClick = { wakeSettings = true }) { Text("منبه الاستيقاظ") }
        Spacer(Modifier.height(16.dp))
        prayers.forEach { p ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(p.name, fontSize = 18.sp)
                Text(fmt.format(p.time), fontSize = 18.sp)
                if (p.isPrayer) {
                    when {
                        Store.isPrayed(ctx, p.key, dk) -> Text("✅", fontSize = 18.sp)
                        now.after(p.time) -> Button(onClick = {
                            captureKey = p.key
                        }) { Text("صليت") }
                        else -> Text("⏳", fontSize = 18.sp)
                    }
                } else Spacer(Modifier.width(48.dp))
            }
            HorizontalDivider()
        }
    }
}
