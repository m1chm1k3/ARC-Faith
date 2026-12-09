package com.arc.faith

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun LColor.c(): Color = Color(argb)

@Composable
fun ArcCard(
    modifier: Modifier = Modifier,
    hi: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalPal.current
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.97f else 1f, tween(120), label = "press")
    var m = modifier.fillMaxWidth().graphicsLayer { scaleX = sc; scaleY = sc }
        .clip(RoundedCornerShape(22.dp)).background(if (hi) p.cardHi else p.card)
    if (onClick != null) m = m.clickable(interactionSource = src, indication = null, onClick = onClick)
    Column(m.padding(16.dp), content = content)
}

@Composable
fun Head(text: String, size: Int = 22, color: Color? = null) {
    Text(
        text, color = color ?: LocalPal.current.text, fontSize = size.sp,
        fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif
    )
}

@Composable
fun Muted(text: String, size: Int = 13) {
    Text(text, color = LocalPal.current.sub, fontSize = size.sp)
}

@Composable
fun Body(text: String, serif: Boolean = false, size: Float = 16f) {
    Text(
        text, color = LocalPal.current.text, fontSize = size.sp, lineHeight = (size * 1.5f).sp,
        fontFamily = if (serif) FontFamily.Serif else FontFamily.Default
    )
}

@Composable
fun Tag(text: String, bg: Color, fg: Color) {
    Text(
        text, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun ArcButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, ghost: Boolean = false, onClick: () -> Unit) {
    val p = LocalPal.current
    val bg = if (!enabled) p.line else if (ghost) Color.Transparent else p.accent
    val fg = if (ghost) p.accent else p.onAccent
    var m = modifier.clip(RoundedCornerShape(50)).background(bg)
    if (ghost) m = m.border(1.5.dp, p.accent, RoundedCornerShape(50))
    Box(
        m.clickable(enabled = enabled, onClick = onClick).padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
}

@Composable
fun Progress(frac: Float, modifier: Modifier = Modifier) {
    val p = LocalPal.current
    Box(modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(p.line)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(frac.coerceIn(0f, 1f)).background(p.accent))
    }
}

@Composable
fun TopBar(title: String, onBack: (() -> Unit)?) {
    val p = LocalPal.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            Box(Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onBack).padding(12.dp)) { Icon(Ic.BACK, p.accent, 24.dp) }
        }
        Head(title, 22)
    }
}

/** Muncul bertahap: fade + naik. index menentukan jeda. */
@Composable
fun Reveal(index: Int = 0, content: @Composable () -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay((index * 70L).coerceAtMost(500L))
        a.animateTo(1f, tween(480))
    }
    Box(Modifier.graphicsLayer { alpha = a.value; translationY = (1f - a.value) * 36f }) { content() }
}

@Composable
fun AnimProgress(frac: Float, modifier: Modifier = Modifier) {
    val f by animateFloatAsState(frac.coerceIn(0f, 1f), tween(700), label = "prog")
    Progress(f, modifier)
}

@Composable
fun Segmented(options: List<String>, sel: Int, onSel: (Int) -> Unit) {
    val p = LocalPal.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(p.card).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { i, label ->
            val on = i == sel
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(50)).background(if (on) p.accent else Color.Transparent)
                    .clickable { onSel(i) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) { Text(label, color = if (on) p.onAccent else p.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
        }
    }
}
