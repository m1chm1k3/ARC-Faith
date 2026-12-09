package com.arc.faith

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Logo kumbang (kumbang badak) */
@Composable
fun Beetle(modifier: Modifier, body: Color, line: Color) {
    Canvas(modifier) {
        val k = size.minDimension / 108f
        fun o(x: Float, y: Float) = Offset(x * k, y * k)
        fun leg(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(body, o(x1, y1), o(x2, y2), strokeWidth = 3.2f * k, cap = StrokeCap.Round)
        leg(37f, 50f, 24f, 43f); leg(36f, 62f, 22f, 62f); leg(38f, 74f, 25f, 83f)
        leg(71f, 50f, 84f, 43f); leg(72f, 62f, 86f, 62f); leg(70f, 74f, 83f, 83f)
        val shell = Path().apply {
            moveTo(54f * k, 38f * k)
            cubicTo(66f * k, 38f * k, 72f * k, 50f * k, 72f * k, 62f * k)
            cubicTo(72f * k, 76f * k, 64f * k, 84f * k, 54f * k, 84f * k)
            cubicTo(44f * k, 84f * k, 36f * k, 76f * k, 36f * k, 62f * k)
            cubicTo(36f * k, 50f * k, 42f * k, 38f * k, 54f * k, 38f * k)
            close()
        }
        drawPath(shell, body)
        drawCircle(body, 7f * k, o(54f, 31f))
        val horn = Path().apply {
            moveTo(52f * k, 26f * k)
            cubicTo(52f * k, 17f * k, 56f * k, 12f * k, 63f * k, 12f * k)
            cubicTo(59f * k, 16f * k, 58f * k, 20f * k, 57f * k, 26f * k)
            close()
        }
        drawPath(horn, body)
        drawLine(line, o(54f, 41f), o(54f, 84f), strokeWidth = 1.8f * k, cap = StrokeCap.Round)
    }
}

private fun flamePath(cx: Float, bottom: Float, w: Float, h: Float): Path = Path().apply {
    moveTo(cx, bottom - h)
    cubicTo(cx + w * 0.9f, bottom - h * 0.45f, cx + w, bottom, cx, bottom)
    cubicTo(cx - w, bottom, cx - w * 0.9f, bottom - h * 0.45f, cx, bottom - h)
    close()
}

/** Huruf "i" berupa lilin; lit 0..1 = nyala, flick = kedip api */
@Composable
fun CandleI(fontSize: TextUnit, lit: Float, flick: Float) {
    val d = LocalDensity.current
    val fs = with(d) { fontSize.toPx() }
    val wDp = with(d) { (fs * 0.36f).toDp() }
    val hDp = with(d) { (fs * 1.2f).toDp() }
    Canvas(Modifier.size(wDp, hDp)) {
        val cx = size.width / 2f
        val base = size.height - fs * 0.20f
        val xh = fs * 0.56f
        val stemW = fs * 0.17f
        val top = base - xh
        val flameBottom = top - fs * 0.07f

        if (lit > 0f) {
            val gc = Offset(cx, flameBottom - fs * 0.15f)
            drawCircle(
                brush = Brush.radialGradient(listOf(C.Bulb.copy(alpha = 0.5f * lit), Color.Transparent), center = gc, radius = fs * 1.5f),
                radius = fs * 1.5f, center = gc
            )
        }
        drawRoundRect(C.White, Offset(cx - stemW / 2f, top), Size(stemW, xh), CornerRadius(stemW * 0.3f))
        drawRoundRect(
            C.White.copy(alpha = 0.85f), Offset(cx + stemW / 2f - stemW * 0.3f, top),
            Size(stemW * 0.3f, xh * 0.5f), CornerRadius(stemW * 0.15f)
        )
        drawLine(Color(0xFF3A2A1A), Offset(cx, top), Offset(cx, flameBottom - fs * 0.02f), strokeWidth = fs * 0.03f, cap = StrokeCap.Round)
        if (lit > 0f) {
            val h = fs * 0.36f * lit * flick
            val w = fs * 0.105f * lit
            drawPath(flamePath(cx, flameBottom, w, h), C.Bulb)
            drawPath(flamePath(cx, flameBottom, w * 0.5f, h * 0.55f), C.BulbSoft)
        }
    }
}

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val appear = remember { Animatable(0f) }
    val lit = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    val inf = rememberInfiniteTransition(label = "flame")
    val flick by inf.animateFloat(
        0.9f, 1.08f,
        infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "f"
    )
    LaunchedEffect(Unit) {
        appear.animateTo(1f, tween(900))
        delay(450)
        lit.animateTo(1f, tween(1100))
        delay(1200)
        fade.animateTo(0f, tween(450))
        onDone()
    }
    val txt = lerpColor(C.White.copy(alpha = 0.7f), C.White, lit.value)
    Box(Modifier.fillMaxSize().background(C.Deep).alpha(fade.value), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Beetle(
                Modifier.size(150.dp).graphicsLayer {
                    alpha = appear.value
                    scaleX = 0.8f + 0.2f * appear.value
                    scaleY = 0.8f + 0.2f * appear.value
                },
                C.Bulb, C.Deep
            )
            Spacer(Modifier.height(14.dp))
            Text(
                "ARC", color = C.Bulb, fontSize = 18.sp, letterSpacing = 10.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.alpha(appear.value)
            )
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.alpha(appear.value)) {
                Text("Fa", color = txt, fontSize = 64.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                CandleI(64.sp, lit.value, flick)
                Text("th", color = txt, fontSize = 64.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                L.t("Berjalan dalam terang", "Walking in the light"),
                color = C.BulbSoft, fontSize = 14.sp, letterSpacing = 2.sp,
                modifier = Modifier.alpha(lit.value)
            )
        }
    }
}

private fun lerpColor(a: Color, b: Color, t: Float): Color =
    androidx.compose.ui.graphics.lerp(a, b, t.coerceIn(0f, 1f))
