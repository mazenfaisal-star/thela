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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var cancelLocation: (() -> Unit)? = null
    private val refreshLocation = object : Runnable {
        override fun run() {
            if (!PlaceStore.current(this@MainActivity).followDeviceZone || !LocationAccess.allowed(this@MainActivity)) {
                handler.postDelayed(this, 15 * 60_000L)
                return
            }
            cancelLocation?.invoke()
            cancelLocation = LocationAccess.request(this@MainActivity) { place ->
                if (place != null && PlaceStore.current(this@MainActivity).followDeviceZone) {
                    val old = PlaceStore.current(this@MainActivity)
                    val distance = FloatArray(1)
                    android.location.Location.distanceBetween(old.latitude, old.longitude, place.latitude, place.longitude, distance)
                    if (distance[0] > 2000 || old.country != place.country || old.zone != place.zone) {
                        PlaceStore.save(this@MainActivity, place)
                        AlarmScheduler.scheduleNext(this@MainActivity)
                    }
                }
            }
            handler.postDelayed(this, 15 * 60_000L)
        }
    }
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
        AlarmScheduler.scheduleNext(this)
        handler.post(refreshLocation)
    }

    override fun onPause() {
        handler.removeCallbacks(refreshLocation)
        cancelLocation?.invoke()
        cancelLocation = null
        super.onPause()
    }
}

@Composable
fun SilahScreen() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var update by remember { mutableStateOf<String?>(null) }
    var updateMessage by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }
    fun checkUpdate(manual: Boolean) {
        if (checking) return
        checking = true
        scope.launch {
            val result = UpdateChecker.check(ctx, force=manual)
            checking = false
            if (result.success) update = result.version
            if (manual) updateMessage = when {
                !result.success -> "تعذر فحص التحديثات. تحقق من الاتصال وحاول لاحقًا."
                result.version != null -> "الإصدار ${result.version} متاح للتنزيل."
                else -> "عندك أحدث إصدار منشور."
            }
        }
    }
    LaunchedEffect(Unit) { if (UpdateChecker.automatic(ctx)) checkUpdate(false) }
    var now by remember { mutableStateOf(Date()) }
    var tab by remember { mutableStateOf("home") }
    var intro by remember { mutableStateOf(!PlaceStore.introSeen(ctx)) }
    var wakeSettings by remember { mutableStateOf(false) }
    var locationSettings by remember { mutableStateOf(false) }
    var profileSettings by remember { mutableStateOf(false) }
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
            AlarmScheduler.scheduleNext(ctx)
            captureKey = null
            now = Date()
        })
        return
    }
    if (profileSettings) {
        ProfileScreen(initial=ProfileStore.load(ctx), onBack={profileSettings=false}, onSave={
            ProfileStore.save(ctx,it); profileSettings=false; now=Date()
        })
        return
    }
    if (locationSettings) {
        LocationScreen(onBack = { locationSettings = false; now = Date() })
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
        onPrayer = { key -> captureDate = PrayerRepository.dateKey(ctx, now); captureKey = key },
        onWake = { wakeSettings = true },
        onLocation = { locationSettings = true },
        onProfile = { profileSettings = true },
        updateVersion = update, onUpdate = { UpdateChecker.open(ctx) },
        onCheckUpdate = { checkUpdate(true) }, checkingUpdate = checking,
        onExact = {
            if (Build.VERSION.SDK_INT >= 31) ctx.startActivity(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
            )
        }
    )
    if (intro) AlertDialog(
        onDismissRequest = { intro=false; PlaceStore.setIntroSeen(ctx) },
        title = { Text("حدد موقعك") },
        text = { Text("مواعيد الصلاة بتختلف حسب المكان. اختار موقعك تلقائيًا أو ابحث عن مدينتك.") },
        confirmButton = { TextButton(onClick={
            intro=false; PlaceStore.setIntroSeen(ctx); locationSettings=true
        }) { Text("تحديد الموقع") } },
        dismissButton = { TextButton(onClick={
            intro=false; PlaceStore.setIntroSeen(ctx)
        }) { Text("القاهرة مؤقتًا") } }
    )
    updateMessage?.let { message ->
        AlertDialog(onDismissRequest={updateMessage=null}, title={Text("تحديثات صلة")}, text={Text(message)},
            confirmButton={
                TextButton(onClick={
                    if (update != null) UpdateChecker.open(ctx)
                    updateMessage=null
                }) { Text(if (update != null) "صفحة التحميل" else "تم") }
            },
            dismissButton={ if (update != null) TextButton(onClick={updateMessage=null}) { Text("لاحقًا") } })
    }
}
