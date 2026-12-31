package com.silah.app

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object TermsAcceptance {
    private const val POLICY_VERSION = 1
    private fun prefs(context: Context) =
        context.getSharedPreferences("silah_terms", Context.MODE_PRIVATE)
    fun accepted(context: Context) = prefs(context).getInt("version", 0) == POLICY_VERSION
    fun accept(context: Context) {
        prefs(context).edit().putInt("version", POLICY_VERSION).apply()
    }
}

private tailrec fun activityFor(context: Context): Activity? = when (context) {
    is Activity -> context
    is ContextWrapper -> activityFor(context.baseContext)
    else -> null
}

@Composable
fun TermsWelcome(onAccepted: () -> Unit) {
    val context = LocalContext.current
    var agreed by remember { mutableStateOf(false) }
    var policy by remember { mutableStateOf<Boolean?>(null) }
    Surface(modifier = Modifier.fillMaxSize(), color = Ink, contentColor = Paper) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("أهلًا بيك في صلة", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("اقرأ شروط الاستخدام ومعلومات الخصوصية قبل المتابعة.", color = Muted)
            OutlinedButton(onClick = { policy = false }, modifier = Modifier.fillMaxWidth()) {
                Text("قراءة شروط الاستخدام")
            }
            OutlinedButton(onClick = { policy = true }, modifier = Modifier.fillMaxWidth()) {
                Text("قراءة معلومات الخصوصية")
            }
            Row {
                Checkbox(checked = agreed, onCheckedChange = { agreed = it })
                Text("أوافق على الشروط وأقرّ بقراءة معلومات الخصوصية",
                    modifier = Modifier.padding(8.dp))
            }
            Button(enabled = agreed, onClick = {
                TermsAcceptance.accept(context)
                onAccepted()
            }, modifier = Modifier.fillMaxWidth()) { Text("متابعة") }
            TextButton(onClick = { activityFor(context)?.finish() },
                modifier = Modifier.fillMaxWidth()) { Text("رفض والخروج") }
        }
    }
    policy?.let { PolicyDialog(privacy = it, onDismiss = { policy = null }) }
}
