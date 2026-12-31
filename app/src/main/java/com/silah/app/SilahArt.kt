package com.silah.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

internal val Mint = Color(0xFF9CE9BF)
internal val Gold = Color(0xFFF4CB84)
internal val Ink = Color(0xFF101C24)
internal val Panel = Color(0xFF192932)
internal val Line = Color(0xFF30454C)
internal val Muted = Color(0xFFAAC0C2)
internal val Paper = Color(0xFFEDF5F0)

private fun pathOf(block: Path.() -> Unit) = Path().apply(block)

@Composable
fun SilahGlyph(name: String, tint: Color = Mint, modifier: Modifier = Modifier.size(24.dp)) {
    Canvas(modifier) {
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            val stroke = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            fun line(x: Float, y: Float, xx: Float, yy: Float) =
                drawLine(tint, Offset(x,y), Offset(xx,yy), 1.8f, StrokeCap.Round)
            fun outline(p: Path) = drawPath(p, tint, style = stroke)
            fun sun(y: Float, half: Boolean) {
                if (half) {
                    drawArc(tint, 180f, 180f, false, Offset(6f,y-6f), Size(12f,12f), style=stroke)
                    line(3f,y,21f,y)
                    line(6f,y+4f,18f,y+4f)
                    line(12f,y-9f,12f,y-11f)
                    line(5f,y-6f,3.5f,y-7.5f)
                    line(19f,y-6f,20.5f,y-7.5f)
                } else {
                    drawCircle(tint, 4.5f, Offset(12f,y), style=stroke)
                    for (i in 0..7) {
                        val a = i * PI / 4
                        line(12f + 7f*cos(a).toFloat(),y + 7f*sin(a).toFloat(),
                            12f + 9.5f*cos(a).toFloat(),y + 9.5f*sin(a).toFloat())
                    }
                }
            }
            when (name) {
                "home" -> outline(pathOf { moveTo(3f,11f); lineTo(12f,3f); lineTo(21f,11f); lineTo(19f,11f); lineTo(19f,21f); lineTo(14f,21f); lineTo(14f,15f); lineTo(10f,15f); lineTo(10f,21f); lineTo(5f,21f); lineTo(5f,11f); close() })
                "progress" -> { line(4f,20f,20f,20f); outline(pathOf { moveTo(6f,17f); lineTo(6f,12f); lineTo(10f,12f); lineTo(10f,17f) }); outline(pathOf { moveTo(14f,17f); lineTo(14f,5f); lineTo(18f,5f); lineTo(18f,17f) }) }
                "settings" -> {
                    drawCircle(tint, 6.3f, Offset(12f,12f), style=stroke)
                    drawCircle(tint, 2.3f, Offset(12f,12f), style=stroke)
                    for (i in 0..7) {
                        val a = i*PI/4
                        line(12f+6.5f*cos(a).toFloat(),12f+6.5f*sin(a).toFloat(),12f+9.5f*cos(a).toFloat(),12f+9.5f*sin(a).toFloat())
                    }
                }
                "fajr" -> sun(15f,true)
                "sunrise" -> { sun(16f,true); line(12f,3f,12f,6f) }
                "dhuhr" -> sun(12f,false)
                "asr" -> { sun(11f,false); line(5f,22f,19f,22f) }
                "maghrib" -> { sun(15f,true); line(12f,3f,12f,6f); line(10f,5f,12f,7f); line(12f,7f,14f,5f) }
                "isha" -> {
                    outline(pathOf { moveTo(15f,3f); cubicTo(5f,4f,3f,13f,8f,18f); cubicTo(13f,23f,20f,20f,22f,15f); cubicTo(13f,18f,9f,9f,15f,3f); close() })
                    line(19f,4f,19f,9f); line(16.5f,6.5f,21.5f,6.5f)
                }
                "flame" -> outline(pathOf { moveTo(12f,2f); cubicTo(14f,8f,20f,10f,19f,16f); cubicTo(18f,23f,6f,23f,5f,16f); cubicTo(4f,12f,8f,9f,9f,7f); cubicTo(9f,12f,12f,10f,12f,2f); close() })
                "location" -> {
                    outline(pathOf { moveTo(12f,22f); cubicTo(9f,17f,4f,13f,4f,9f); cubicTo(4f,0f,20f,0f,20f,9f); cubicTo(20f,13f,15f,17f,12f,22f); close() })
                    drawCircle(tint, 3f, Offset(12f,9f), style=stroke)
                }
                "camera" -> {
                    outline(pathOf { moveTo(3f,8f); lineTo(8f,8f); lineTo(10f,5f); lineTo(15f,5f); lineTo(17f,8f); lineTo(21f,8f); lineTo(21f,20f); lineTo(3f,20f); close() })
                    drawCircle(tint, 4f, Offset(12f,14f), style=stroke)
                }
                "alarm" -> { drawCircle(tint, 8f, Offset(12f,13f), style=stroke); line(12f,8f,12f,13f); line(12f,13f,16f,15f); line(3f,5f,6f,3f); line(18f,3f,21f,5f) }
                "check" -> outline(pathOf { moveTo(4f,12f); lineTo(10f,18f); lineTo(20f,6f) })
                "brand" -> {
                    outline(pathOf { moveTo(3f,20f); lineTo(21f,20f); moveTo(6f,18f); lineTo(6f,12f); cubicTo(6f,9f,10f,8f,12f,5f); cubicTo(14f,8f,18f,9f,18f,12f); lineTo(18f,18f); close() })
                    outline(pathOf { moveTo(10f,18f); lineTo(10f,15f); quadraticTo(12f,11f,14f,15f); lineTo(14f,18f) })
                    line(12f,2f,12f,4f)
                }
            }
        }
    }
}

/** A small, resolution-independent illustration of a mosque at dusk. */
@Composable
fun MosqueIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        scale(size.width / 180f, size.height / 150f, pivot = Offset.Zero) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFE4BF83).copy(alpha=.28f), Color.Transparent), Offset(108f,43f), 45f),45f,Offset(108f,43f))
            drawPath(pathOf { moveTo(115f,15f); cubicTo(91f,16f,86f,43f,105f,53f); cubicTo(117f,59f,129f,53f,135f,44f); cubicTo(114f,50f,100f,29f,115f,15f); close() }, Gold)
            for ((x,y,r) in listOf(Triple(21f,24f,2f),Triple(53f,13f,2.5f),Triple(151f,20f,2f),Triple(72f,35f,1.5f),Triple(164f,48f,1.5f))) {
                drawLine(Gold,Offset(x-r,y),Offset(x+r,y),1.1f)
                drawLine(Gold,Offset(x,y-r),Offset(x,y+r),1.1f)
            }
            val wall=Color(0xFF285B54)
            val shade=Color(0xFF1C4845)
            val rim=Color(0xFF76B59B)
            fun rect(c: Color,x: Float,y: Float,w: Float,h: Float) = drawRect(c,Offset(x,y),Size(w,h))
            fun tower(x: Float,y: Float) {
                rect(wall,x,y+15f,12f,117f-y)
                drawPath(pathOf { moveTo(x-3f,y+15f); lineTo(x+6f,y+1f); lineTo(x+15f,y+15f); close() }, rim)
                rect(shade,x-3f,y+16f,18f,4f)
                rect(Gold.copy(alpha=.8f),x+4f,y+25f,3f,9f)
                rect(rim,x-2f,y+38f,16f,3f)
            }
            tower(20f,28f); tower(148f,42f)
            rect(shade,34f,105f,115f,32f)
            drawPath(pathOf { moveTo(48f,105f); cubicTo(49f,88f,72f,80f,90f,63f); cubicTo(108f,80f,131f,88f,132f,105f); close() }, wall)
            drawPath(pathOf { moveTo(48f,105f); cubicTo(49f,88f,72f,80f,90f,63f) }, rim, style=Stroke(1.5f))
            rect(rim,46f,105f,88f,4f)
            rect(wall,42f,109f,96f,26f)
            for (x in listOf(51f,72f,107f,125f)) {
                drawPath(pathOf { moveTo(x,130f); lineTo(x,119f); quadraticTo(x+4f,110f,x+8f,119f); lineTo(x+8f,130f); close() },Gold.copy(alpha=.7f))
            }
            drawPath(pathOf { moveTo(83f,135f); lineTo(83f,120f); quadraticTo(90f,108f,97f,120f); lineTo(97f,135f); close() },Ink)
            rect(shade,8f,135f,164f,7f)
            rect(rim,4f,142f,172f,2f)
        }
    }
}
