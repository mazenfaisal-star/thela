package com.silah.app

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions

/** Captures in memory only. No image file is created or uploaded. */
@Composable
fun PrayerCameraScreen(onCancel: () -> Unit, onCaptured: () -> Unit, wakePhoto: Boolean = false) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var capture by remember { mutableStateOf<ImageCapture?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val labeler = remember {
        ImageLabeling.getClient(ImageLabelerOptions.Builder()
            .setConfidenceThreshold(0.65f)
            .build())
    }
    var labels by remember { mutableStateOf<List<String>?>(null) }
    DisposableEffect(labeler) { onDispose { labeler.close() } }
    BackHandler(onBack = onCancel)
    DisposableEffect(granted, previewView, owner) {
        val view = previewView
        var active = true
        val future = if (granted && view != null) ProcessCameraProvider.getInstance(context) else null
        if (future != null && view != null) {
            future.addListener({
                if (active) {
                    try {
                        val provider = future.get()
                        val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                        val shot = ImageCapture.Builder().build()
                        provider.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, shot)
                        capture = shot
                    } catch (e: Exception) {
                        error = "تعذر تشغيل الكاميرا على الجهاز"
                    }
                }
            }, ContextCompat.getMainExecutor(context))
        }
        onDispose {
            active = false
            capture = null
            if (future != null && future.isDone) {
                try { future.get().unbindAll() } catch (_: Exception) { }
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(Panel, RoundedCornerShape(14.dp)), contentAlignment=Alignment.Center) {
                SilahGlyph("camera", Mint, Modifier.size(25.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(if (wakePhoto) "صورة الاستيقاظ" else "إثبات الصلاة", color=Paper, fontSize=24.sp, fontWeight=FontWeight.Bold)
        }
        Text(if (wakePhoto) "صوّر أي شيء لإيقاف المنبه. الصورة لا تُحفظ ولا تُرسل." else "صوّر سجادة الصلاة أو شيئًا متعلقًا بالوضوء. الصورة لا تُحفظ ولا تُرسل.")
        if (labels != null) {
            Text("وصف الصورة: " + (labels!!.joinToString("، ").ifEmpty { "لم يتعرف النموذج على عناصر واضحة" }))
            Text("الوصف تقريبي ولا يثبت أداء الصلاة. راجعه قبل التأكيد.")
            Button(onClick = onCaptured) { Text("تأكيد صليت") }
            TextButton(onClick = { labels = null }) { Text("إعادة التصوير") }
        } else if (!granted) {
            Button(onClick = { permission.launch(Manifest.permission.CAMERA) }) { Text("السماح بالكاميرا") }
        } else {
            AndroidView(
                factory = { PreviewView(it).also { v -> previewView = v } },
                modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(22.dp))
            )
            Button(enabled = capture != null && !busy, onClick = {
                val shot = capture ?: return@Button
                busy = true
                error = null
                shot.takePicture(ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        if (wakePhoto) {
                            image.close()
                            busy = false
                            onCaptured()
                            return
                        }
                        val rotation = image.imageInfo.rotationDegrees
                        val bitmap = try {
                            image.toBitmap()
                        } catch (e: Exception) {
                            error = "تعذر تجهيز الصورة للفحص"
                            busy = false
                            return
                        } finally {
                            image.close()
                        }
                        val input = InputImage.fromBitmap(bitmap, rotation)
                        labeler.process(input)
                            .addOnSuccessListener { result ->
                                labels = result.sortedByDescending { it.confidence }.take(3).map { "${it.text} (${(it.confidence * 100).toInt()}%)" }
                            }
                            .addOnFailureListener {
                                error = "تعذر فحص الصورة. حاول مرة أخرى"
                            }
                            .addOnCompleteListener {
                                bitmap.recycle()
                                busy = false
                            }
                    }
                    override fun onError(exception: ImageCaptureException) {
                        busy = false
                        error = "تعذر التصوير. حاول مرة أخرى"
                    }
                })
            }) { Text(if (wakePhoto) "التقاط وإيقاف المنبه" else "التقاط وفحص") }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        TextButton(onClick = onCancel) { Text("رجوع") }
    }
}


