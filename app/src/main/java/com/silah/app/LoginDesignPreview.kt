package com.silah.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Visual design preview. The sample fields do not collect any input. */
@Composable
fun LoginDesignPreview(onBack: () -> Unit) {
    BackHandler(onBack=onBack)
    Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement=Arrangement.spacedBy(16.dp)) {
        TextButton(onClick=onBack) { Text("رجوع") }
        Box(Modifier.fillMaxWidth().height(172.dp)
            .background(Brush.linearGradient(listOf(Color(0xFF205D50),Color(0xFF152C32))),RoundedCornerShape(24.dp))
            .border(1.dp,Line,RoundedCornerShape(24.dp))) {
            MosqueIllustration(Modifier.align(Alignment.BottomEnd).padding(8.dp).width(160.dp).height(134.dp))
            Column(Modifier.align(Alignment.CenterStart).padding(18.dp)) {
                SilahGlyph("brand",Mint,Modifier.size(35.dp))
                Text("صلة",color=Paper,fontSize=29.sp,fontWeight=FontWeight.ExtraBold)
            }
        }
        Text("تسجيل الدخول",color=Paper,fontSize=26.sp,fontWeight=FontWeight.Bold)
        Text("معاينة بصرية لشاشة الدخول",color=Muted,fontSize=14.sp)
        Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(22.dp))
            .border(1.dp,Line,RoundedCornerShape(22.dp)).padding(18.dp),
            verticalArrangement=Arrangement.spacedBy(14.dp)) {
            SampleField("البريد الإلكتروني","name@example.com")
            SampleField("كلمة المرور","••••••••")
            Button(onClick={},enabled=false,modifier=Modifier.fillMaxWidth()) { Text("تسجيل الدخول") }
            Text("الأزرار والحقول للعرض في هذه المعاينة.",color=Muted,fontSize=12.sp)
        }
    }
}

@Composable
private fun SampleField(label: String, example: String) {
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(label,color=Paper,fontSize=14.sp,fontWeight=FontWeight.Medium)
        Box(Modifier.fillMaxWidth().background(Ink,RoundedCornerShape(13.dp))
            .border(1.dp,Line,RoundedCornerShape(13.dp)).padding(horizontal=14.dp,vertical=15.dp)) {
            Text(example,color=Muted,fontSize=15.sp)
        }
    }
}
