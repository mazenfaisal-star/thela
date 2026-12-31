package com.silah.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch

@Composable
fun LoginDesignPreview(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("رجوع") }
        Box(
            Modifier.fillMaxWidth().height(172.dp)
                .background(Brush.linearGradient(listOf(Color(0xFF205D50), Color(0xFF152C32))), RoundedCornerShape(24.dp))
                .border(1.dp, Line, RoundedCornerShape(24.dp))
        ) {
            MosqueIllustration(Modifier.align(Alignment.BottomEnd).padding(8.dp).width(160.dp).height(134.dp))
            Column(Modifier.align(Alignment.CenterStart).padding(18.dp)) {
                SilahGlyph("brand", Mint, Modifier.size(35.dp))
                Text("صلة", color = Paper, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Text(if (isSignUp) "إنشاء حساب جديد" else "تسجيل الدخول", color = Paper, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("سجّل دخولك لحسابك باستخدام Supabase.", color = Muted, fontSize = 14.sp)

        Column(
            Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp))
                .border(1.dp, Line, RoundedCornerShape(22.dp)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = email, onValueChange = { email = it; message = null },
                modifier = Modifier.fillMaxWidth(), label = { Text("البريد الإلكتروني") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            OutlinedTextField(
                value = password, onValueChange = { password = it; message = null },
                modifier = Modifier.fillMaxWidth(), label = { Text("كلمة المرور") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = { TextButton(onClick = { passwordVisible = !passwordVisible }) { Text(if (passwordVisible) "إخفاء" else "إظهار") } }
            )

            Button(
                onClick = {
                    if (!email.contains("@") || password.length < 6) {
                        isError = true
                        message = "اكتب بريدًا إلكترونيًا صحيحًا وكلمة مرور من ٦ أحرف على الأقل."
                    } else {
                        scope.launch {
                            loading = true
                            message = null
                            try {
                                if (isSignUp) {
                                    SupabaseClient.instance.auth.signUpWith(Email) {
                                        email = email.trim()
                                        password = password
                                    }
                                    isError = false
                                    message = "تم إرسال طلب إنشاء الحساب. إذا كان تأكيد البريد مفعّلًا، راجع بريدك الإلكتروني."
                                } else {
                                    SupabaseClient.instance.auth.signInWith(Email) {
                                        this.email = email.trim()
                                        this.password = password
                                    }
                                    isError = false
                                    message = "تم تسجيل الدخول بنجاح."
                                }
                            } catch (e: Exception) {
                                isError = true
                                message = e.message?.take(180) ?: "حصل خطأ أثناء الاتصال. حاول مرة أخرى."
                            } finally {
                                loading = false
                            }
                        }
                    }
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (loading) "جارٍ الاتصال…" else if (isSignUp) "إنشاء الحساب" else "تسجيل الدخول")
            }

            TextButton(
                onClick = { isSignUp = !isSignUp; message = null },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (isSignUp) "لديك حساب؟ سجّل الدخول" else "ليس لديك حساب؟ أنشئ حسابًا")
            }

            message?.let {
                Text(it, color = if (isError) Color(0xFFFF9A91) else Mint, fontSize = 13.sp)
            }
        }
    }
}
