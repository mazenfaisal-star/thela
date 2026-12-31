package com.silah.app

import android.app.AlarmManager
import android.content.Intent
import android.provider.Settings
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsContent(canExact: Boolean, onWake: () -> Unit, onExact: () -> Unit, onLocation: () -> Unit,
                    onCheckUpdate: () -> Unit, checkingUpdate: Boolean, onLoginPreview: () -> Unit) {
    val ctx = LocalContext.current
    var method by remember { mutableStateOf(PlaceStore.method(ctx)) }
    var hanafi by remember { mutableStateOf(PlaceStore.hanafi(ctx)) }
    var notifications by remember { mutableStateOf(PlaceStore.notifications(ctx)) }
    var late by remember { mutableStateOf(PlaceStore.late(ctx)) }
    var expanded by remember { mutableStateOf(false) }
    var offsets by remember { mutableStateOf(PlaceStore.offsets(ctx)) }
    var menu by remember { mutableStateOf(false) }
    var privacy by remember { mutableStateOf(false) }
    var terms by remember { mutableStateOf(false) }
    var inAppReminder by remember { mutableStateOf(InAppReminder.enabled(ctx)) }
    var prayerSound by remember { mutableStateOf(WakeAlarm.prayerSoundEnabled(ctx)) }
    var autoUpdate by remember { mutableStateOf(UpdateChecker.automatic(ctx)) }
    fun reschedule() { AlarmScheduler.scheduleNext(ctx) }
    Text("الإعدادات", color=Paper, fontSize=28.sp, fontWeight=FontWeight.ExtraBold)
    SettingsTile("brand", "الحساب وتسجيل الدخول", "تسجيل الدخول أو إنشاء حساب", onLoginPreview)
    SettingsTile("location", "الموقع والمواعيد", PlaceStore.current(ctx).name, onLocation)
    Text("حساب الصلاة", color=Mint, fontWeight=FontWeight.Bold, fontSize=18.sp)
    Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(18.dp)).padding(16.dp),
        verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text("طريقة الحساب", color=Muted, fontSize=13.sp)
        Box {
            OutlinedButton(onClick={menu=true}) { Text(PrayerEngine.methods[method] ?: "تلقائي") }
            DropdownMenu(expanded=menu,onDismissRequest={menu=false}) {
                PrayerEngine.methods.forEach { (key,label) ->
                    DropdownMenuItem(text={Text(label)}, onClick={
                        method=key; PlaceStore.setMethod(ctx,key); menu=false; reschedule()
                    })
                }
            }
        }
        SettingSwitch("المذهب الحنفي للعصر", hanafi) { hanafi=it; PlaceStore.setHanafi(ctx,it); reschedule() }
        TextButton(onClick={expanded=!expanded}) { Text(if(expanded) "إخفاء ضبط الدقائق" else "ضبط المواعيد بالدقائق") }
        if (expanded) {
            val labels=mapOf("fajr" to "الفجر","sunrise" to "الشروق","dhuhr" to "الظهر",
                "asr" to "العصر","maghrib" to "المغرب","isha" to "العشاء")
            for ((key,label) in labels) {
                val value=offsets[key] ?: 0
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Text(label,Modifier.weight(1f),color=Paper)
                    TextButton(onClick={
                        PlaceStore.setOffset(ctx,key,value-1); offsets=PlaceStore.offsets(ctx); reschedule()
                    }) { Text("−") }
                    Text("${if(value>0) "+" else ""}$value",color=Mint)
                    TextButton(onClick={
                        PlaceStore.setOffset(ctx,key,value+1); offsets=PlaceStore.offsets(ctx); reschedule()
                    }) { Text("+") }
                }
            }
            Text("التعديل من −٣٠ إلى +٣٠ دقيقة. راجع توقيت مسجدك، خصوصًا العشاء في رمضان.",
                color=Muted,fontSize=12.sp)
        }
    }
    Text("الإشعارات", color=Mint, fontWeight=FontWeight.Bold, fontSize=18.sp)
    Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(18.dp)).padding(16.dp),
        verticalArrangement=Arrangement.spacedBy(8.dp)) {
        SettingSwitch("تذكير داخل التطبيق", inAppReminder) {
            inAppReminder=it; InAppReminder.setEnabled(ctx,it)
        }
        Text("يظهر تذكير قابل للإغلاق أثناء فتح صلة فقط.", color=Muted, fontSize=12.sp)
        SettingSwitch("صوت الصلاة عند إطفاء الشاشة", prayerSound) {
            prayerSound=it; WakeAlarm.setPrayerSoundEnabled(ctx,it)
        }
        Text("اختياري. عند دخول وقت الصلاة والشاشة غير تفاعلية، يحاول صلة تشغيل صوت المنبّه لمدة دقيقة. لا يحدد التطبيق إن كنت نائمًا. يتطلب تفعيل تذكيرات الصلاة.", color=Muted, fontSize=12.sp)
        SettingSwitch("تذكيرات الصلاة", notifications) {
            notifications=it; PlaceStore.setNotifications(ctx,it); reschedule()
        }
        SettingSwitch("تذكير بعد ٢٠ دقيقة", late) {
            late=it; PlaceStore.setLate(ctx,it); reschedule()
        }
        TextButton(onClick={
            ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE,ctx.packageName))
        }) { Text("إعدادات إشعارات Android") }
        if (!canExact) Button(onClick=onExact) { Text("تفعيل التنبيهات الدقيقة") }
    }
    SettingsTile("alarm", "منبّه الاستيقاظ", "اختيار الوقت والصوت", onWake)
    Text("تحديثات التطبيق", color=Mint, fontWeight=FontWeight.Bold, fontSize=18.sp)
    Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(18.dp)).padding(16.dp),
        verticalArrangement=Arrangement.spacedBy(8.dp)) {
        SettingSwitch("فحص التحديثات تلقائيًا",autoUpdate) {
            autoUpdate=it; UpdateChecker.setAutomatic(ctx,it)
        }
        Text("يُفحص آخر إصدار على GitHub عند فتح التطبيق، مرة كل ٢٤ ساعة كحد أقصى.", color=Muted,fontSize=12.sp)
        OutlinedButton(onClick=onCheckUpdate,enabled=!checkingUpdate) {
            Text(if(checkingUpdate) "جارٍ الفحص…" else "فحص الآن")
        }
    }
    TextButton(onClick={privacy=true}) { Text("معلومات الخصوصية") }
    TextButton(onClick={terms=true}) { Text("شروط الاستخدام") }
    Text("صلة · الإصدار 0.7.0",color=Muted,fontSize=12.sp)
    if (privacy) PolicyDialog(privacy=true, onDismiss={privacy=false})
    if (terms) PolicyDialog(privacy=false, onDismiss={terms=false})
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Text(label,Modifier.weight(1f),color=Paper)
        Switch(checked=checked,onCheckedChange=change)
    }
}

@Composable
private fun SettingsTile(icon: String, title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(18.dp)).clickable(onClick=onClick).padding(16.dp),
        verticalAlignment=Alignment.CenterVertically) {
        SilahGlyph(icon,Mint,Modifier.size(29.dp))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title,color=Paper,fontWeight=FontWeight.Bold,fontSize=17.sp)
            Text(subtitle,color=Muted,fontSize=13.sp)
        }
    }
}
