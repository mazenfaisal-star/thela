package com.silah.app

import android.app.TimePickerDialog
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

@Composable
fun WakeSettings(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var at by remember { mutableLongStateOf(WakeAlarm.time(ctx)) }
    var message by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (uri != null) { WakeAlarm.setSound(ctx, uri); message = "تم اختيار الصوت" }
        }
    }
    BackHandler(onBack = onBack)
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(Panel, RoundedCornerShape(14.dp)), contentAlignment=Alignment.Center) {
                SilahGlyph("alarm", Gold, Modifier.size(25.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text("منبّه الاستيقاظ", color=Paper, fontSize=24.sp, fontWeight=FontWeight.Bold)
        }
        Text(if (at > 0) "موعد المنبه: " + DateFormat.getDateTimeInstance().format(Date(at)) else "المنبه غير مجدول")
        Button(onClick = {
            val cal = Calendar.getInstance()
            TimePickerDialog(ctx, { _, h, m ->
                if (WakeAlarm.schedule(ctx, h, m)) { at = WakeAlarm.time(ctx); message = "تم ضبط المنبه للموعد القادم" }
                else message = "فعّل التنبيهات الدقيقة من الشاشة الرئيسية أولًا"
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }) { Text("اختيار الوقت") }
        OutlinedButton(onClick = {
            val i = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, WakeAlarm.sound(ctx))
                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            try { picker.launch(i) } catch (_: Exception) { message = "اختيار الصوت غير متاح على الجهاز" }
        }) { Text("اختيار الصوت") }
        if (at > 0) TextButton(onClick = { WakeAlarm.cancel(ctx); at = 0; message = "تم إلغاء المنبه" }) { Text("إلغاء المنبه") }
        Text("المنبه يعمل مرة واحدة. يمكنك إيقافه من الإشعار.")
        if (message.isNotEmpty()) Text(message)
        TextButton(onClick = onBack) { Text("رجوع") }
    }
}
