package com.arc.faith

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun locale(): Locale = Locale.forLanguageTag(if (L.lang == "id") "id-ID" else "en-US")

@Composable
fun HomeScreen(st: Store, goTab: (Tab) -> Unit) {
    val p = LocalPal.current
    st.rev.intValue
    val today = remember { LocalDate.now() }
    val li = Liturgy.info(today)
    val hour = LocalTime.now().hour
    val greet = when {
        hour < 11 -> L.t("Selamat pagi", "Good morning")
        hour < 15 -> L.t("Selamat siang", "Good afternoon")
        hour < 18 -> L.t("Selamat sore", "Good evening")
        else -> L.t("Selamat malam", "Good night")
    }
    val verse = remember(today) { Data.verseOf(today) }
    val quests = Quests.forDate(today).filter { !it.weekly }
    val (done, total) = st.weekDone(today)
    val streak = st.streak(today)
    val flick by rememberInfiniteTransition(label = "fl").animateFloat(
        0.94f, 1.08f, infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "f"
    )

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Reveal(0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Beetle(Modifier.size(52.dp), p.accent, p.bg)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Muted(greet)
                        Head(L.name, 26)
                    }
                }
            }
        }
        item {
            Reveal(1) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).clip(CircleShape).background(li.color.c()))
                    Spacer(Modifier.width(8.dp))
                    Muted(li.display + "  |  " + L.t(li.season.idn, li.season.en), 13)
                }
            }
        }
        item {
            Reveal(2) {
                ArcCard(hi = true) {
                    Muted(L.t("AYAT HARIAN", "VERSE OF THE DAY"), 12)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        verse.text, color = p.text, fontSize = 19.sp, lineHeight = 28.sp,
                        fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(verse.ref, color = p.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
        item {
            Reveal(3) {
                ArcCard(onClick = { goTab(Tab.QUEST) }) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Head(L.t("Quest harian", "Daily quests"), 18)
                        Muted("$done/$total")
                    }
                    Spacer(Modifier.height(10.dp))
                    quests.forEach { q ->
                        val ok = st.isDone(q, today)
                        Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(22.dp).clip(CircleShape).background(if (ok) p.accent else p.line),
                                contentAlignment = Alignment.Center
                            ) { if (ok) Icon(Ic.CHECK, p.onAccent, 14.dp) }
                            Spacer(Modifier.width(12.dp))
                            Text(q.title, color = if (ok) p.sub else p.text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
        item {
            Reveal(4) {
                ArcCard(onClick = { goTab(Tab.QUEST) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.graphicsLayer { scaleX = flick; scaleY = flick }) {
                            Icon(Ic.FLAME, p.accent, 44.dp)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("$streak " + L.t("hari beruntun", "day streak"), color = p.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Muted(
                                if (streak == 0) L.t("Mulai hari ini. Doa tanpa HP juga dihitung.", "Start today. Prayer without a phone counts too.")
                                else L.t("Terus jaga apimu tetap menyala.", "Keep your flame burning.")
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        for (i in 6 downTo 0) {
                            val d = today.minusDays(i.toLong())
                            val ok = st.isActive(d)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier.size(24.dp).clip(CircleShape).background(if (ok) p.accent else p.line),
                                    contentAlignment = Alignment.Center
                                ) { if (ok) Icon(Ic.CHECK, p.onAccent, 14.dp) }
                                Spacer(Modifier.height(3.dp))
                                Muted(d.dayOfWeek.getDisplayName(java.time.format.TextStyle.NARROW, locale()), 11)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}
