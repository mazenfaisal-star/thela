package com.silah.app

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val avatarColors = listOf(
    Color(0xFF9CE9BF), Color(0xFFF4CB84), Color(0xFF99B8F5),
    Color(0xFFB9A9F5), Color(0xFFF19883), Color(0xFF7ED8DA)
)
private val avatars = listOf("brand", "fajr", "dhuhr", "isha", "flame", "maghrib")

@Composable
fun ProfileAvatar(profile: SilahProfile, size: Dp, modifier: Modifier = Modifier) {
    val color = avatarColors[profile.color.coerceIn(avatarColors.indices)]
    Box(modifier.size(size).clip(CircleShape).background(color.copy(alpha=.16f))
        .border(1.dp,color.copy(alpha=.6f),CircleShape), contentAlignment=Alignment.Center) {
        SilahGlyph(profile.avatar,color,Modifier.size(size * .55f))
    }
}

/** The host receives a plain profile value when the user presses Save. */
@Composable
fun ProfileScreen(initial: SilahProfile, onBack: () -> Unit, onSave: (SilahProfile) -> Unit) {
    var draft by remember(initial) { mutableStateOf(initial) }
    var discard by remember { mutableStateOf(false) }
    var reset by remember { mutableStateOf(false) }
    val back = { if (draft == initial) onBack() else { discard=true; Unit } }
    BackHandler(onBack=back)
    Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement=Arrangement.spacedBy(18.dp)) {
        TextButton(onClick=back) { Text("رجوع") }
        Text("الملف الشخصي",color=Paper,fontSize=28.sp,fontWeight=FontWeight.ExtraBold)
        Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(24.dp))
            .border(1.dp,Line,RoundedCornerShape(24.dp)).padding(20.dp),
            horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(9.dp)) {
            ProfileAvatar(draft,84.dp)
            Text(draft.label,color=Paper,fontSize=22.sp,fontWeight=FontWeight.Bold)
            Text("ملف محفوظ على الجهاز",color=Muted,fontSize=13.sp)
        }
        OutlinedTextField(value=draft.displayName, onValueChange={ draft=draft.copy(displayName=it.take(32)) },
            modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("الاسم الظاهر")},
            supportingText={Text("${draft.displayName.length}/32")})
        Text("اختر رمزك",color=Paper,fontSize=18.sp,fontWeight=FontWeight.Bold)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly) {
            avatars.forEach { icon ->
                ProfileAvatar(draft.copy(avatar=icon),42.dp,
                    Modifier.clip(CircleShape).clickable { draft=draft.copy(avatar=icon) })
            }
        }
        Text("لون الرمز",color=Paper,fontSize=18.sp,fontWeight=FontWeight.Bold)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly) {
            avatarColors.forEachIndexed { index, color ->
                Box(Modifier.size(34.dp).clip(CircleShape).background(color)
                    .clickable { draft=draft.copy(color=index) },contentAlignment=Alignment.Center) {
                    if(draft.color==index) SilahGlyph("check",Ink,Modifier.size(20.dp))
                }
            }
        }
        Button(onClick={ onSave(draft.copy(displayName=draft.displayName.trim())) },
            modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Mint,contentColor=Ink)) {
            Text("حفظ الملف الشخصي")
        }
        if(initial != SilahProfile()) TextButton(onClick={reset=true}) { Text("مسح الملف المحلي") }
    }
    if(discard) AlertDialog(onDismissRequest={discard=false},title={Text("تجاهل التعديلات؟")},
        confirmButton={TextButton(onClick={discard=false; onBack()}) {Text("تجاهل")}},
        dismissButton={TextButton(onClick={discard=false}) {Text("رجوع")}})
    if(reset) AlertDialog(onDismissRequest={reset=false},title={Text("مسح الملف المحلي؟")},
        confirmButton={TextButton(onClick={reset=false; onSave(SilahProfile())}) {Text("مسح")}},
        dismissButton={TextButton(onClick={reset=false}) {Text("إلغاء")}})
}
