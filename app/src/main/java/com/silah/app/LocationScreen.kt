package com.silah.app

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.ZoneId

@Composable
fun LocationScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var query by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var locating by remember { mutableStateOf(false) }
    var advanced by remember { mutableStateOf(false) }
    var manualName by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf("") }
    var lon by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var zone by remember { mutableStateOf(PlaceStore.current(ctx).zoneId().id) }
    var results by remember { mutableStateOf(emptyList<City>()) }
    val cities by produceState(initialValue = emptyList<City>()) {
        value = withContext(Dispatchers.IO) { runCatching { CityCatalog.load(ctx) }.getOrDefault(emptyList()) }
        if (value.isEmpty()) message = "تعذر تحميل قائمة المدن"
    }
    LaunchedEffect(query, cities) {
        delay(200)
        results = withContext(Dispatchers.Default) { CityCatalog.search(cities, query) }
    }
    fun save(place: Place) {
        PlaceStore.save(ctx, place)
        AlarmScheduler.scheduleNext(ctx)
        onBack()
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.any { it }) locating = true
        else message = "تقدر تختار مدينتك يدويًا من القائمة."
    }
    DisposableEffect(locating) {
        val cancel = if (locating) LocationAccess.request(ctx) { place ->
            locating = false
            if (place != null) save(place)
            else message = "تعذر تحديد الموقع. تأكد من تشغيل الموقع أو اختر مدينة يدويًا."
        } else null
        onDispose { cancel?.invoke() }
    }
    BackHandler(onBack = onBack)
    Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TextButton(onClick = onBack) { Text("رجوع") }
        Text("الموقع والمواعيد", color=Paper, fontSize=27.sp, fontWeight=FontWeight.Bold)
        Text("الموقع الحالي: ${PlaceStore.current(ctx).name}", color=Muted)
        Button(enabled=!locating, onClick = {
            message = ""
            if (LocationAccess.allowed(ctx)) locating = true
            else permission.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
        }, colors=ButtonDefaults.buttonColors(containerColor=Mint, contentColor=Ink)) {
            Text(if (locating) "جارٍ تحديد الموقع…" else "استخدم موقعي تلقائيًا")
        }
        Text("يستخدم الموقع أثناء فتح التطبيق ويحدّثه عند العودة إليه. التوقيت التلقائي يتبع توقيت الجهاز.",
            color=Muted, fontSize=13.sp)
        Text("أو ابحث عن مدينة", color=Paper, fontSize=19.sp, fontWeight=FontWeight.Bold)
        OutlinedTextField(query, { query=it }, modifier=Modifier.fillMaxWidth(), singleLine=true,
            label={ Text("اسم المدينة بالعربي أو الإنجليزي") })
        results.forEach { city ->
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp))
                .clickable { save(city.place()) }.padding(14.dp)) {
                Text(city.displayName, color=Paper, fontWeight=FontWeight.Bold)
                Text("${city.place().countryName()} · ${city.zone}", color=Muted, fontSize=12.sp)
            }
        }
        TextButton(onClick={ advanced=!advanced }) { Text(if(advanced) "إخفاء الإحداثيات اليدوية" else "إدخال الإحداثيات والتوقيت يدويًا") }
        if (advanced) {
            OutlinedTextField(manualName,{manualName=it},label={Text("اسم المكان")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(lat,{lat=it},label={Text("خط العرض من -90 إلى 90")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(lon,{lon=it},label={Text("خط الطول من -180 إلى 180")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(country,{country=it.uppercase().take(2)},label={Text("رمز البلد مثل EG (اختياري)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(zone,{zone=it.trim()},label={Text("المنطقة الزمنية مثل Africa/Cairo")},modifier=Modifier.fillMaxWidth())
            ZoneId.getAvailableZoneIds().asSequence().filter { zone.length >= 2 && it.contains(zone, ignoreCase=true) }
                .sorted().take(5).filter { it != zone }.forEach { id ->
                    Text(id, color=Mint, modifier=Modifier.clickable { zone=id }.padding(5.dp))
                }
            Button(onClick={
                val a=lat.replace(',','.').toDoubleOrNull()
                val b=lon.replace(',','.').toDoubleOrNull()
                if (a == null || b == null || a !in -90.0..90.0 || b !in -180.0..180.0 ||
                    runCatching { ZoneId.of(zone) }.isFailure ||
                    (country.isNotEmpty() && country !in java.util.Locale.getISOCountries())) {
                    message="راجع الإحداثيات ورمز البلد والمنطقة الزمنية."
                } else save(Place(manualName.ifBlank { "موقع يدوي" },country,a,b,zone))
            }) { Text("حفظ الموقع") }
        }
        if (message.isNotEmpty()) Text(message, color=Gold)
        Text("بيانات المدن من GeoNames (CC BY). الإحداثيات والتفضيلات محفوظة على الجهاز.",
            color=Muted,fontSize=12.sp)
    }
}
