package com.arc.faith

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class Ic { HOME, BIBLE, CALENDAR, QUEST, SETTINGS, CHECK, CLOSE, FLAME, BACK, NEXT, BEADS, CROSS, BELL, SUN, BOOK, SAVE, LOAD, EDIT, LOCK }

/** Ikon garis sederhana (tanpa emoji), digambar langsung dengan Canvas. */
@Composable
fun Icon(k: Ic, color: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 24f
        fun o(x: Float, y: Float) = Offset(x * u, y * u)
        val st = Stroke(2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun ln(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(color, o(x1, y1), o(x2, y2), strokeWidth = 2f * u, cap = StrokeCap.Round)
        fun poly(vararg p: Float) {
            val path = Path()
            path.moveTo(p[0] * u, p[1] * u)
            var i = 2
            while (i < p.size) { path.lineTo(p[i] * u, p[i + 1] * u); i += 2 }
            drawPath(path, color, style = st)
        }
        when (k) {
            Ic.HOME -> { poly(3f, 11f, 12f, 3f, 21f, 11f); poly(5f, 10f, 5f, 20f, 19f, 20f, 19f, 10f); poly(10f, 20f, 10f, 14f, 14f, 14f, 14f, 20f) }
            Ic.BIBLE -> {
                drawRoundRect(color, o(5f, 3f), Size(14f * u, 18f * u), CornerRadius(2f * u), style = st)
                ln(12f, 6.5f, 12f, 14.5f); ln(9f, 9.5f, 15f, 9.5f); ln(8.5f, 18f, 15.5f, 18f)
            }
            Ic.CALENDAR -> {
                drawRoundRect(color, o(4f, 5f), Size(16f * u, 15f * u), CornerRadius(2.5f * u), style = st)
                ln(4f, 10f, 20f, 10f); ln(8f, 3f, 8f, 7f); ln(16f, 3f, 16f, 7f)
                drawCircle(color, 1.4f * u, o(12f, 15f))
            }
            Ic.QUEST -> {
                val p = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) 9f else 4f
                    val a = -PI / 2 + i * PI / 5
                    val x = (12f + r * cos(a).toFloat()) * u
                    val y = (12.5f + r * sin(a).toFloat()) * u
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                drawPath(p, color, style = st)
            }
            Ic.SETTINGS -> {
                ln(4f, 7f, 20f, 7f); ln(4f, 12f, 20f, 12f); ln(4f, 17f, 20f, 17f)
                drawCircle(color, 2.2f * u, o(9f, 7f)); drawCircle(color, 2.2f * u, o(15f, 12f)); drawCircle(color, 2.2f * u, o(8f, 17f))
            }
            Ic.CHECK -> poly(5f, 13f, 10f, 18f, 19f, 7f)
            Ic.CLOSE -> { ln(6f, 6f, 18f, 18f); ln(18f, 6f, 6f, 18f) }
            Ic.FLAME -> {
                val p = Path()
                p.moveTo(12f * u, 2f * u)
                p.cubicTo(14f * u, 6f * u, 18f * u, 9f * u, 18f * u, 14.5f * u)
                p.cubicTo(18f * u, 18.5f * u, 15.5f * u, 21.5f * u, 12f * u, 21.5f * u)
                p.cubicTo(8.5f * u, 21.5f * u, 6f * u, 18.5f * u, 6f * u, 14.5f * u)
                p.cubicTo(6f * u, 10.5f * u, 9f * u, 8.5f * u, 10f * u, 5f * u)
                p.cubicTo(10.4f * u, 3.6f * u, 11f * u, 2.6f * u, 12f * u, 2f * u)
                p.close()
                drawPath(p, color, style = Fill)
            }
            Ic.BACK -> poly(15f, 5f, 8f, 12f, 15f, 19f)
            Ic.NEXT -> poly(9f, 5f, 16f, 12f, 9f, 19f)
            Ic.BEADS -> {
                for (i in 0 until 9) {
                    val a = i * 2 * PI / 9 - PI / 2
                    drawCircle(color, 1.5f * u, o(12f + 6.5f * cos(a).toFloat(), 9f + 6.5f * sin(a).toFloat()))
                }
                drawCircle(color, 1.4f * u, o(12f, 19f)); ln(12f, 20.5f, 12f, 23f); ln(10.5f, 21.5f, 13.5f, 21.5f)
            }
            Ic.CROSS -> { ln(12f, 3f, 12f, 21f); ln(6f, 9f, 18f, 9f) }
            Ic.BELL -> {
                poly(6f, 17f, 6f, 11f)
                val p = Path()
                p.moveTo(6f * u, 17f * u); p.lineTo(18f * u, 17f * u); p.lineTo(18f * u, 11f * u)
                p.cubicTo(18f * u, 5f * u, 6f * u, 5f * u, 6f * u, 11f * u)
                p.close()
                drawPath(p, color, style = st)
                ln(10f, 20f, 14f, 20f)
            }
            Ic.SUN -> {
                drawCircle(color, 4f * u, o(12f, 12f), style = st)
                for (i in 0 until 8) {
                    val a = i * PI / 4
                    ln(12f + 7f * cos(a).toFloat(), 12f + 7f * sin(a).toFloat(), 12f + 9.5f * cos(a).toFloat(), 12f + 9.5f * sin(a).toFloat())
                }
            }
            Ic.BOOK -> { poly(3f, 5f, 12f, 7f, 21f, 5f, 21f, 19f, 12f, 21f, 3f, 19f, 3f, 5f); ln(12f, 7f, 12f, 21f) }
            Ic.SAVE -> { ln(12f, 4f, 12f, 15f); poly(7f, 10f, 12f, 15f, 17f, 10f); ln(5f, 20f, 19f, 20f) }
            Ic.LOAD -> { ln(12f, 15f, 12f, 4f); poly(7f, 9f, 12f, 4f, 17f, 9f); ln(5f, 20f, 19f, 20f) }
            Ic.EDIT -> { poly(4f, 20f, 5f, 15f, 16f, 4f, 20f, 8f, 9f, 19f, 4f, 20f) }
            Ic.LOCK -> {
                drawRoundRect(color, o(5f, 11f), Size(14f * u, 9f * u), CornerRadius(2f * u), style = st)
                poly(8f, 11f, 8f, 8f, 12f, 4f, 16f, 8f, 16f, 11f)
            }
        }
    }
}
