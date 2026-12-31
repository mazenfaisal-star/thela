package com.silah.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** In-app information. The publisher must complete the public policy before release. */
@Composable
fun PolicyDialog(privacy: Boolean, onDismiss: () -> Unit) {
    val sections = if (privacy) listOf(
        "البيانات" to "يستخدم صلة موقعك المختار لحساب مواعيد الصلاة. يمكنك اختيار المدينة يدويًا. يحتفظ التطبيق بسجل الصلاة والستريك على الجهاز وفق إعدادات النسخة الحالية.",
        "الحساب" to "عند استخدام الحساب تُعالج بيانات البريد الإلكتروني والمصادقة عبر Supabase لتقديم خدمة الدخول.",
        "الكاميرا" to "تُستخدم الكاميرا عند اختيار التصوير. يُعرض وصف تقريبي للصورة، ولا يثبت الوصف أداء الصلاة.",
        "التحديثات" to "عند فحص التحديثات يتصل التطبيق بـ GitHub، وقد يتلقى GitHub عنوان IP الخاص بالاتصال.",
        "الأذونات" to "يمكنك إدارة أذونات الموقع والكاميرا والإشعارات من إعدادات Android.",
        "التواصل وحذف الحساب" to "تُستكمل وسيلة التواصل ومدة الاحتفاظ وطريقة طلب حذف الحساب في السياسة المنشورة قبل إطلاق التطبيق."
    ) else listOf(
        "الغرض" to "يساعدك صلة على متابعة مواعيد الصلاة وتنظيم التذكيرات وسجل المتابعة.",
        "المواعيد" to "قد تختلف المواعيد حسب الموقع وطريقة الحساب. راجع المرجع المحلي عند الحاجة.",
        "الاختيارات" to "يمكنك اختيار المدينة وتعديل التذكيرات وإدارة أذونات التطبيق من إعدادات الجهاز.",
        "التصوير" to "وصف الصورة الآلي تقريبي. راجع الوصف قبل تأكيد تسجيل الصلاة.",
        "الحساب والخصوصية" to "تخضع بيانات الحساب لسياسة الخصوصية. تُستكمل شروط الحساب والتواصل قبل النشر."
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (privacy) "معلومات الخصوصية" else "شروط الاستخدام") },
        text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                sections.forEach { (heading, body) ->
                    Text(heading, fontWeight = FontWeight.Bold)
                    Text(body)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } }
    )
}
