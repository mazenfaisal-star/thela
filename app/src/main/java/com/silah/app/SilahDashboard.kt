package com.silah.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.time.format.DateTimeFormatter

private val prayerColors = mapOf(
    "fajr" to Color(0xFF99B8F5), "sunrise" to Color(0xFFF4CB84),
    "dhuhr" to Color(0xFFF2CE79), "asr" to Color(0xFFF0AB77),
    "maghrib" to Color(0xFFF19883), "isha" to Color(0xFFB9A9F5)
)
private val tabs = listOf(Triple("home","الرئيسية","home"), Triple("progress","التقدم","progress"), Triple("settings","الإعدادات","settings"))

@Composable
fun SilahDashboard(now: Date, tab: String, onTab: (String) -> Unit, canExact: Boolean,
                   onPrayer: (String) -> Unit, onWake: () -> Unit, onExact: () -> Unit, onLocation: () -> Unit,
                   updateVersion: String?, onUpdate: () -> Unit, onCheckUpdate: () -> Unit, checkingUpdate: Boolean,
                   onLoginPreview: () -> Unit) {
    val context = LocalContext.current
    var accepted by remember { mutableStateOf(TermsAcceptance.accepted(context)) }
    if (!accepted) {
        TermsWelcome(onAccepted = { accepted = true })
        return
    }
    PrayerReminderCard(now)
    Scaffold(containerColor = Ink, contentColor = Paper, bottomBar = {
        Surface(color = Panel, tonalElevation = 2.dp) {
            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal=12.dp, vertical=8.dp),
                horizontalArrangement=Arrangement.SpaceEvenly) {
                tabs.forEach { (id,label,icon) ->
                    val active = tab == id
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                        .clickable(role=Role.Tab) { onTab(id) }.padding(vertical=6.dp),
                        horizontalAlignment=Alignment.CenterHorizontally) {
                        Box(Modifier.size(width=48.dp,height=29.dp)
                            .background(if(active) Mint.copy(alpha=.16f) else Color.Transparent, RoundedCornerShape(16.dp)),
                            contentAlignment=Alignment.Center) {
                            SilahGlyph(icon, if(active) Mint else Muted, Modifier.size(21.dp))
                        }
                        Text(label, color=if(active) Mint else Muted, fontSize=12.sp,
                            fontWeight=if(active) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }) { insets ->
        key(tab) {
            Column(Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()),
                horizontalAlignment=Alignment.CenterHorizontally) {
                Column(Modifier.widthIn(max=680.dp).fillMaxWidth().padding(horizontal=20.dp, vertical=18.dp),
                    verticalArrangement=Arrangement.spacedBy(18.dp)) {
                    when(tab) {
                        "home" -> HomeContent(now, onPrayer, onLocation, updateVersion, onUpdate)
                        "progress" -> ProgressContent(now)
                        "settings" -> SettingsContent(canExact, onWake, onExact, onLocation, onCheckUpdate, checkingUpdate, onLoginPreview)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeContent(now: Date, onPrayer: (String) -> Unit, onLocation: () -> Unit, updateVersion: String?, onUpdate: () -> Unit) {
    val ctx = LocalContext.current
    var undo by remember { mutableStateOf<PrayerItem?>(null) }
    val next = PrayerRepository.next(ctx, now)
    val prayers = PrayerRepository.today(ctx, now)
    val place = PlaceStore.current(ctx)
    val dateKey = PrayerRepository.dateKey(ctx, now)
    val streak = Store.streak(ctx, now)
    val date = remember(dateKey, place.zoneId()) { SimpleDateFormat("EEEE، d MMMM", Locale("ar")).apply { timeZone=TimeZone.getTimeZone(place.zoneId().id) }.format(now) }
    Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
        Box(Modifier.size(52.dp).background(Color(0xFF20453C), RoundedCornerShape(17.dp))
            .border(1.dp, Color(0xFF477E68), RoundedCornerShape(17.dp)), contentAlignment=Alignment.Center) {
            SilahGlyph("brand", Mint, Modifier.size(32.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("صلة", color=Paper, fontSize=28.sp, fontWeight=FontWeight.ExtraBold, lineHeight=32.sp)
            Text(date, color=Muted, fontSize=13.sp)
        }
        Row(Modifier.background(Panel, RoundedCornerShape(24.dp)).border(1.dp, Line, RoundedCornerShape(24.dp))
            .padding(horizontal=12.dp, vertical=8.dp), verticalAlignment=Alignment.CenterVertically) {
            SilahGlyph("flame", Gold, Modifier.size(19.dp))
            Spacer(Modifier.width(5.dp))
            Text(streak.toString(), color=Gold, fontWeight=FontWeight.Bold, fontSize=16.sp)
        }
    }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).clickable(onClick=onLocation)
        .padding(horizontal=14.dp,vertical=10.dp), verticalAlignment=Alignment.CenterVertically) {
        SilahGlyph("location", Mint, Modifier.size(21.dp))
        Spacer(Modifier.width(8.dp))
        Text(place.name, Modifier.weight(1f), color=Paper, fontSize=14.sp)
        Text("تغيير", color=Mint, fontSize=12.sp)
    }
    if (updateVersion != null) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF23483D),RoundedCornerShape(16.dp)).padding(14.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Text("تحديث ${updateVersion} متاح",Modifier.weight(1f),color=Mint,fontWeight=FontWeight.Bold)
            TextButton(onClick=onUpdate) { Text("عرض التحديث") }
        }
    }
    NextPrayerCard(next?.name ?: "تعذر حساب المواعيد", next?.let { ((it.time.time-now.time)/1000).coerceAtLeast(0) })
    if (prayers.any { it.estimated }) Text("تقدير للمناطق القطبية. راجع التوقيت المحلي.", color=Gold, fontSize=13.sp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
        Text("مواعيد الصلاة", color=Paper, fontSize=21.sp, fontWeight=FontWeight.Bold)
        Text("اليوم", color=Mint, fontSize=13.sp, modifier=Modifier.background(Mint.copy(alpha=.11f), RoundedCornerShape(18.dp)).padding(horizontal=12.dp, vertical=5.dp))
    }
    Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
        prayers.forEach { prayer ->
            val done = prayer.isPrayer && Store.isPrayed(ctx, prayer.key, dateKey)
            val upcoming = prayer.isPrayer && prayer.key == next?.key && prayer.time.after(now)
            val color = prayerColors[prayer.key] ?: Mint
            val shape = RoundedCornerShape(18.dp)
            Row(Modifier.fillMaxWidth().clip(shape).background(if(upcoming) Color(0xFF1C3835) else Panel)
                .border(1.dp, if(upcoming) Color(0xFF43876C) else Line, shape)
                .padding(horizontal=14.dp, vertical=11.dp), verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).background(color.copy(alpha=.13f), RoundedCornerShape(13.dp)), contentAlignment=Alignment.Center) {
                    SilahGlyph(prayer.key, color, Modifier.size(25.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(prayer.name, color=Paper, fontSize=17.sp, fontWeight=FontWeight.Bold)
                    Text(SimpleDateFormat("hh:mm a", Locale("ar")).apply { timeZone=TimeZone.getTimeZone(place.zoneId().id) }.format(prayer.time), color=Muted, fontSize=13.sp)
                }
                when {
                    done -> Box(Modifier.size(36.dp).clip(CircleShape).background(Mint.copy(alpha=.16f)).clickable { undo=prayer }, contentAlignment=Alignment.Center) {
                        SilahGlyph("check", Mint, Modifier.size(18.dp))
                    }
                    upcoming -> Text("القادمة", color=Mint, fontSize=12.sp)
                    prayer.isPrayer && !prayer.time.after(now) -> Button(onClick={onPrayer(prayer.key)},
                        colors=ButtonDefaults.buttonColors(containerColor=Mint, contentColor=Ink),
                        contentPadding=PaddingValues(horizontal=14.dp,vertical=6.dp)) {
                        Text("صليت", fontSize=13.sp, fontWeight=FontWeight.Bold)
                    }
                    !prayer.isPrayer -> Text("الشروق", color=Muted, fontSize=12.sp)
                }
            }
        }
    }
    undo?.let { prayer ->
        AlertDialog(onDismissRequest={undo=null},title={Text("تراجع عن تسجيل ${prayer.name}؟")},
            confirmButton={TextButton(onClick={
                Store.unmarkPrayed(ctx,prayer.key,dateKey); AlarmScheduler.scheduleNext(ctx); undo=null
            }) { Text("تراجع") }},
            dismissButton={TextButton(onClick={undo=null}) { Text("إلغاء") }})
    }
}

@Composable
private fun NextPrayerCard(name: String, seconds: Long?) {
    val shape = RoundedCornerShape(26.dp)
    Box(Modifier.fillMaxWidth().height(184.dp).clip(shape)
        .background(Brush.linearGradient(listOf(Color(0xFF205D50),Color(0xFF183C39),Color(0xFF152C32))))
        .border(1.dp, Color(0xFF39735F), shape)) {
        MosqueIllustration(Modifier.align(Alignment.BottomEnd).padding(end=5.dp,bottom=9.dp).width(142.dp).height(120.dp))
        Column(Modifier.align(Alignment.CenterStart).padding(start=18.dp, end=8.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).background(Mint, CircleShape))
                Spacer(Modifier.width(7.dp))
                Text("الصلاة القادمة", color=Mint, fontSize=13.sp, fontWeight=FontWeight.Medium)
            }
            Spacer(Modifier.height(7.dp))
            Text(name, color=Paper, fontSize=24.sp, fontWeight=FontWeight.Bold)
            Text(if (seconds == null) "--:--:--" else "%02d:%02d:%02d".format(Locale.US,seconds/3600,(seconds%3600)/60,seconds%60),
                color=Paper, fontSize=29.sp, fontFamily=FontFamily.Monospace, fontWeight=FontWeight.Bold, maxLines=1)
        }
        Text("صلة • مواعيد الصلاة", color=Muted, fontSize=10.sp,
            modifier=Modifier.align(Alignment.TopEnd).padding(12.dp))
    }
}

@Composable
private fun ProgressContent(now: Date) {
    val ctx = LocalContext.current
    val streak = Store.streak(ctx, now)
    Text("تقدّمك", color=Paper, fontSize=28.sp, fontWeight=FontWeight.ExtraBold)
    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp)).border(1.dp,Line,RoundedCornerShape(22.dp)).padding(20.dp),
        verticalAlignment=Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).background(Gold.copy(alpha=.14f),RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center) {
            SilahGlyph("flame",Gold,Modifier.size(27.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text("$streak يوم", color=Gold, fontSize=25.sp, fontWeight=FontWeight.Bold)
            Text("أيام متتالية مكتملة", color=Muted, fontSize=14.sp)
        }
    }
    Text("آخر ٧ أيام", color=Paper, fontSize=20.sp, fontWeight=FontWeight.Bold)
    Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(20.dp)).padding(16.dp),
        verticalArrangement=Arrangement.spacedBy(10.dp)) {
        for (offset in 0..6) {
            val day = PrayerRepository.localDate(ctx, now).minusDays(offset.toLong())
            val key = day.toString()
            val count = PrayerRepository.keys.count { Store.isPrayed(ctx,it,key) }
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                Text(if(offset==0) "اليوم" else day.format(DateTimeFormatter.ofPattern("EEE",Locale("ar")) ),
                    color=Muted, fontSize=13.sp, modifier=Modifier.width(54.dp))
                LinearProgressIndicator(progress={count/5f}, modifier=Modifier.weight(1f).height(8.dp)
                    .clip(CircleShape), color=Mint, trackColor=Line)
                Spacer(Modifier.width(12.dp))
                Text("$count/5",color=Paper,fontSize=13.sp)
            }
        }
    }
}

