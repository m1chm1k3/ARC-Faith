package com.arc.faith

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

object C {
    val Deep = Color(0xFF0A3B2C)      // hijau tua
    val Deeper = Color(0xFF062A1F)
    val Card = Color(0xFF11503B)
    val CardHi = Color(0xFF186548)
    val Bulb = Color(0xFFFFC857)      // kuning lampu pijar
    val BulbSoft = Color(0xFFFFE6A8)
    val White = Color(0xFFF7F4EA)     // putih hangat
}

class Pal(
    val bg: Color, val card: Color, val cardHi: Color, val text: Color,
    val sub: Color, val accent: Color, val onAccent: Color, val line: Color
)

val DarkPal = Pal(C.Deep, C.Card, C.CardHi, C.White, Color(0xFFB9CFC4), C.Bulb, C.Deeper, Color(0x33FFFFFF))
val LightPal = Pal(C.White, Color.White, Color(0xFFE3EEE7), C.Deep, Color(0xFF4F6B5E), C.Deep, C.White, Color(0x220A3B2C))
val LocalPal = compositionLocalOf { DarkPal }

object L {
    var lang by mutableStateOf("id")
    var light by mutableStateOf(false)
    var name by mutableStateOf("Michael")
    var fontSize by mutableStateOf(17f)
    fun t(id: String, en: String): String = if (lang == "id") id else en
}

@Composable
fun ArcTheme(content: @Composable () -> Unit) {
    val pal = if (L.light) LightPal else DarkPal
    val scheme = if (L.light) {
        lightColorScheme(primary = C.Deep, onPrimary = C.White, background = C.White, surface = Color.White, onSurface = C.Deep)
    } else {
        darkColorScheme(primary = C.Bulb, onPrimary = C.Deeper, background = C.Deep, surface = C.Card, onSurface = C.White)
    }
    CompositionLocalProvider(LocalPal provides pal) {
        MaterialTheme(colorScheme = scheme) {
            Box(Modifier.fillMaxSize().background(pal.bg)) { content() }
        }
    }
}
