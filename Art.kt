package com.arc.faith

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Gambar kecil tiap peristiwa Rosario (0-19), digambar dengan Canvas. */
@Composable
fun MysteryArt(id: Int, box: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(box)) {
        val k = this.size.minDimension / 100f
        val y = C.Bulb
        val w = C.White
        fun o(x: Float, yy: Float) = Offset(x * k, yy * k)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, c: Color = w, sw: Float = 3f) =
            drawLine(c, o(x1, y1), o(x2, y2), strokeWidth = sw * k, cap = StrokeCap.Round)
        fun dot(x: Float, yy: Float, r: Float, c: Color = w) = drawCircle(c, r * k, o(x, yy))
        fun poly(c: Color, vararg p: Float) {
            val path = Path()
            path.moveTo(p[0] * k, p[1] * k)
            var i = 2
            while (i < p.size) { path.lineTo(p[i] * k, p[i + 1] * k); i += 2 }
            path.close()
            drawPath(path, c, style = Fill)
        }
        fun rays(cx: Float, cy: Float, r1: Float, r2: Float, n: Int, c: Color = y) {
            for (i in 0 until n) {
                val a = 2.0 * PI * i / n
                val ca = cos(a).toFloat()
                val sa = sin(a).toFloat()
                line(cx + ca * r1, cy + sa * r1, cx + ca * r2, cy + sa * r2, c, 2.6f)
            }
        }
        fun cloud(cy: Float) {
            dot(36f, cy, 10f); dot(50f, cy - 6f, 13f); dot(66f, cy, 10f)
            poly(w, 30f, cy, 72f, cy, 72f, cy + 10f, 30f, cy + 10f)
        }

        drawCircle(C.CardHi, 50f * k, o(50f, 50f))
        drawCircle(y, 48.5f * k, o(50f, 50f), style = Stroke(1.6f * k))

        when (id) {
            0 -> { // Kabar Sukacita: bunga lili + bintang
                line(50f, 84f, 50f, 50f, w, 3f)
                poly(w, 50f, 22f, 42f, 48f, 58f, 48f)
                poly(w, 32f, 30f, 38f, 52f, 48f, 48f)
                poly(w, 68f, 30f, 62f, 52f, 52f, 48f)
                line(50f, 70f, 36f, 62f, w, 2.5f); line(50f, 74f, 64f, 64f, w, 2.5f)
                rays(76f, 24f, 2f, 7f, 4)
            }
            1 -> { // Kunjungan
                dot(36f, 38f, 8f); dot(64f, 38f, 8f, y)
                poly(w, 24f, 80f, 28f, 50f, 44f, 50f, 48f, 80f)
                poly(y, 52f, 80f, 56f, 50f, 72f, 50f, 76f, 80f)
            }
            2 -> { // Kelahiran
                rays(50f, 24f, 4f, 11f, 8)
                poly(w, 26f, 76f, 74f, 76f, 66f, 58f, 34f, 58f)
                dot(50f, 52f, 7f, y)
                line(32f, 82f, 68f, 82f, y, 2.5f)
            }
            3 -> { // Persembahan di Bait Allah
                poly(y, 22f, 44f, 50f, 22f, 78f, 44f)
                line(32f, 48f, 32f, 74f); line(44f, 48f, 44f, 74f); line(56f, 48f, 56f, 74f); line(68f, 48f, 68f, 74f)
                line(22f, 78f, 78f, 78f, y, 4f)
            }
            4 -> { // Ditemukan di Bait Allah: kitab terbuka
                poly(w, 24f, 36f, 48f, 42f, 48f, 74f, 24f, 68f)
                poly(y, 52f, 42f, 76f, 36f, 76f, 68f, 52f, 74f)
                rays(50f, 24f, 4f, 10f, 6)
            }
            5 -> { // Pembaptisan: merpati + air
                dot(50f, 36f, 9f)
                poly(w, 50f, 36f, 26f, 26f, 40f, 44f)
                poly(w, 50f, 36f, 74f, 26f, 60f, 44f)
                dot(42f, 56f, 3f, y); dot(50f, 62f, 3f, y); dot(58f, 56f, 3f, y)
                line(24f, 78f, 36f, 72f, y); line(36f, 72f, 48f, 78f, y); line(48f, 78f, 60f, 72f, y); line(60f, 72f, 76f, 78f, y)
            }
            6 -> { // Kana: buyung
                poly(y, 38f, 40f, 62f, 40f, 70f, 56f, 62f, 78f, 38f, 78f, 30f, 56f)
                poly(y, 44f, 28f, 56f, 28f, 56f, 40f, 44f, 40f)
                line(42f, 50f, 42f, 68f, C.CardHi, 3f)
            }
            7 -> { // Pewartaan Kerajaan Allah: matahari
                dot(50f, 50f, 12f, y)
                rays(50f, 50f, 18f, 30f, 10, w)
            }
            8 -> { // Transfigurasi: gunung + cahaya
                poly(w, 20f, 78f, 50f, 38f, 80f, 78f)
                dot(50f, 26f, 5f, y)
                rays(50f, 26f, 8f, 14f, 8)
            }
            9 -> { // Ekaristi: hosti + piala
                dot(50f, 36f, 14f)
                line(50f, 27f, 50f, 45f, C.Deep, 3f); line(42f, 36f, 58f, 36f, C.Deep, 3f)
                poly(y, 32f, 54f, 68f, 54f, 60f, 70f, 40f, 70f)
                line(50f, 70f, 50f, 80f, y, 3f); line(40f, 82f, 60f, 82f, y, 4f)
            }
            10 -> { // Getsemani: bulan sabit
                dot(46f, 48f, 22f, y)
                dot(56f, 42f, 19f, C.CardHi)
                dot(72f, 30f, 3f); dot(76f, 52f, 2.5f); dot(68f, 68f, 2.5f)
                line(26f, 80f, 70f, 80f, w, 3f)
            }
            11 -> { // Didera: cambuk
                line(30f, 78f, 44f, 52f, w, 5f)
                line(44f, 52f, 64f, 36f, y); line(44f, 52f, 72f, 52f, y); line(44f, 52f, 66f, 70f, y)
            }
            12 -> { // Mahkota duri
                drawCircle(y, 20f * k, o(50f, 50f), style = Stroke(4f * k))
                rays(50f, 50f, 20f, 30f, 12, w)
            }
            13 -> { // Memanggul salib
                rotate(20f, o(50f, 50f)) {
                    line(50f, 20f, 50f, 80f, y, 7f); line(32f, 38f, 68f, 38f, y, 7f)
                }
            }
            14 -> { // Wafat di salib
                line(50f, 18f, 50f, 78f, y, 7f); line(33f, 36f, 67f, 36f, y, 7f)
                poly(w, 18f, 86f, 50f, 70f, 82f, 86f)
            }
            15 -> { // Kebangkitan: makam kosong
                poly(w, 32f, 80f, 32f, 52f, 40f, 40f, 60f, 40f, 68f, 52f, 68f, 80f)
                poly(C.Deep, 42f, 80f, 42f, 56f, 50f, 48f, 58f, 56f, 58f, 80f)
                dot(50f, 24f, 6f, y); rays(50f, 24f, 9f, 15f, 8)
            }
            16 -> { // Kenaikan: awan + panah naik
                cloud(70f)
                line(50f, 52f, 50f, 24f, y, 5f)
                poly(y, 39f, 34f, 50f, 16f, 61f, 34f)
            }
            17 -> { // Pentakosta: lidah api
                poly(y, 30f, 28f, 37f, 46f, 30f, 54f, 23f, 46f)
                poly(y, 50f, 20f, 58f, 40f, 50f, 50f, 42f, 40f)
                poly(y, 70f, 28f, 77f, 46f, 70f, 54f, 63f, 46f)
                dot(50f, 72f, 6f); line(36f, 80f, 64f, 80f, w, 3f)
            }
            18 -> { // Maria diangkat ke surga
                cloud(72f)
                poly(w, 50f, 32f, 40f, 62f, 60f, 62f)
                dot(50f, 28f, 6f, w)
                for (i in 0 until 5) {
                    val a = PI * (0.12 + 0.76 * i / 4.0)
                    dot(50f + cos(a).toFloat() * 30f, 50f - sin(a).toFloat() * 30f, 2.8f, y)
                }
            }
            else -> { // 19 Maria dimahkotai
                poly(y, 30f, 62f, 32f, 38f, 42f, 50f, 50f, 32f, 58f, 50f, 68f, 38f, 70f, 62f)
                line(30f, 70f, 70f, 70f, y, 5f)
                dot(26f, 28f, 2.6f); dot(74f, 28f, 2.6f); dot(50f, 20f, 2.6f)
            }
        }
    }
}
