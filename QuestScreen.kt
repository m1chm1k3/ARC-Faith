package com.arc.faith

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
fun QuestScreen(st: Store) {
    var part by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
            Segmented(listOf("Quest", L.t("Ringkasan", "Summary")), part) { part = it }
        }
        Box(Modifier.weight(1f)) { if (part == 0) QuestList(st) else SummaryView(st) }
    }
}

@Composable
private fun QuestList(st: Store) {
    val p = LocalPal.current
    st.rev.intValue
    val today = remember { LocalDate.now() }
    val qs = Quests.forDate(today)
    val daily = qs.filter { !it.weekly && !it.seasonal }
    val weekly = qs.filter { it.weekly && !it.seasonal }
    val seasonal = qs.filter { it.seasonal }
    val li = Liturgy.info(today)

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Muted(L.t("HARIAN", "DAILY"), 12) }
        items(daily.size) { i -> Reveal(i) { QuestCard(st, daily[i], today) } }
        item { Muted(L.t("MINGGUAN (tidak harus tiap hari)", "WEEKLY (not necessarily daily)"), 12) }
        items(weekly.size) { i -> QuestCard(st, weekly[i], today) }
        if (seasonal.isNotEmpty()) {
            item { Muted(L.t("MUSIM INI: ", "THIS SEASON: ") + L.t(li.season.idn, li.season.en).uppercase(), 12) }
            items(seasonal.size) { i -> QuestCard(st, seasonal[i], today) }
        }
        item { ManualLog(st) }
        item {
            Muted(
                L.t(
                    "Semua quest sengaja dibuat ringan dan tidak ada yang mewajibkan kamu hadir Misa. Rosario dan membaca Alkitab boleh dilakukan tanpa HP, lalu cukup dicatat di sini.",
                    "All quests are intentionally light and none requires attending Mass. You can pray the Rosary and read Scripture without a phone, then simply log it here."
                ), 12
            )
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun QuestCard(st: Store, q: Quest, today: LocalDate) {
    val p = LocalPal.current
    val c = st.count(q, today)
    val done = c >= q.target
    ArcCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(q.title, color = if (done) p.sub else p.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                Muted(q.desc, 13)
            }
            Spacer(Modifier.width(10.dp))
            if (done) {
                Box(Modifier.size(28.dp).clip(CircleShape).background(p.accent), contentAlignment = Alignment.Center) { Icon(Ic.CHECK, p.onAccent, 18.dp) }
            } else Text("$c/${q.target}", color = p.accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(Modifier.height(10.dp))
        AnimProgress(c.toFloat() / q.target)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Muted("+${q.xp} XP  |  " + if (q.weekly) L.t("mingguan", "weekly") else L.t("harian", "daily"), 12)
            if (!done) ArcButton(L.t("Tandai selesai", "Mark done"), ghost = true) { st.complete(q.id, today) }
        }
    }
}

/** Catat aktivitas yang dilakukan tanpa HP (hari ini atau 6 hari ke belakang). */
@Composable
private fun ManualLog(st: Store) {
    val p = LocalPal.current
    val today = remember { LocalDate.now() }
    var back by remember { mutableIntStateOf(0) }
    val d = today.minusDays(back.toLong())
    val qs = Quests.forDate(d)
    var msg by remember { mutableStateOf("") }
    ArcCard(hi = true) {
        Head(L.t("Catat tanpa HP", "Log without a phone"), 18)
        Spacer(Modifier.height(4.dp))
        Muted(
            L.t(
                "Berdoa Rosario atau membaca Alkitab di luar aplikasi? Catat di sini. Streak tetap menyala dan quest tetap selesai.",
                "Prayed the Rosary or read the Bible away from the app? Log it here. Your streak stays lit and the quest counts."
            ), 13
        )
        Spacer(Modifier.height(10.dp))
        Muted(L.t("Tanggal", "Date"), 12)
        Spacer(Modifier.height(4.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (i in 0..6) {
                val on = i == back
                Text(
                    when (i) { 0 -> L.t("Hari ini", "Today"); 1 -> L.t("Kemarin", "Yesterday"); else -> today.minusDays(i.toLong()).dayOfMonth.toString() + "/" + today.minusDays(i.toLong()).monthValue },
                    color = if (on) p.onAccent else p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) p.accent else p.card)
                        .clickable { back = i; msg = "" }.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Muted(L.t("Aktivitas", "Activity"), 12)
        Spacer(Modifier.height(4.dp))
        qs.forEach { q ->
            val done = st.isDone(q, d)
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp))
                    .background(p.card).clickable(enabled = !done) {
                        msg = if (st.complete(q.id, d)) L.t("Tercatat: ", "Logged: ") + q.title else L.t("Sudah tercatat", "Already logged")
                    }.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(20.dp).clip(CircleShape).background(if (done) p.accent else p.line), contentAlignment = Alignment.Center) {
                    if (done) Icon(Ic.CHECK, p.onAccent, 12.dp)
                }
                Spacer(Modifier.width(10.dp))
                Text(q.title, color = if (done) p.sub else p.text, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        ArcButton(L.t("Catat doa/ibadah lain", "Log other prayer"), Modifier.fillMaxWidth(), ghost = true) {
            st.logActivity(d)
            msg = L.t("Aktivitas hari itu dicatat untuk streak", "Activity logged for that day's streak")
        }
        if (msg.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(msg, color = p.accent, fontSize = 13.sp)
        }
    }
}

// ============================ RINGKASAN ============================

@Composable
private fun SummaryView(st: Store) {
    val p = LocalPal.current
    st.rev.intValue
    val today = remember { LocalDate.now() }
    val streak = st.streak(today)
    val best = st.bestStreak(today)
    val flick by rememberInfiniteTransition(label = "sf").animateFloat(
        0.94f, 1.1f, infiniteRepeatable(tween(560, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "f"
    )
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Reveal(0) {
                ArcCard(hi = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.graphicsLayer { scaleX = flick; scaleY = flick }) { Icon(Ic.FLAME, p.accent, 56.dp) }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("$streak", color = p.text, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                            Muted(L.t("hari beruntun", "day streak"))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Stat("$best", L.t("streak terbaik", "best streak"))
                        Stat("${st.activeDays()}", L.t("hari aktif", "active days"))
                        Stat("Lv ${st.level}", "${st.xp} XP")
                    }
                    Spacer(Modifier.height(12.dp))
                    AnimProgress((st.xp % 100) / 100f)
                    Spacer(Modifier.height(4.dp))
                    Muted(L.t("${100 - st.xp % 100} XP menuju level berikutnya", "${100 - st.xp % 100} XP to next level"), 12)
                }
            }
        }
        item {
            Reveal(1) {
                ArcCard {
                    Head(L.t("28 hari terakhir", "Last 28 days"), 16)
                    Spacer(Modifier.height(10.dp))
                    for (r in 0 until 4) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (c in 0 until 7) {
                                val d = today.minusDays((27 - (r * 7 + c)).toLong())
                                val on = st.isActive(d)
                                Box(
                                    Modifier.weight(1f).height(26.dp).clip(RoundedCornerShape(8.dp))
                                        .background(if (on) p.accent else p.line)
                                        .then(if (d == today) Modifier.border(1.5.dp, p.text, RoundedCornerShape(8.dp)) else Modifier)
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            ArcCard {
                Head(L.t("Total", "Totals"), 16)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Stat("${st.total("read")}", L.t("bacaan", "readings"))
                    Stat("${st.total("rosary")}", "Rosario")
                    Stat("${st.total("pray")}", L.t("doa", "prayers"))
                    Stat("${st.total("quest")}", "Quest")
                }
            }
        }
        item { Muted(L.t("PENCAPAIAN", "ACHIEVEMENTS"), 12) }
        val list = Achievements.all
        items((list.size + 1) / 2) { r ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (c in 0..1) {
                    val i = r * 2 + c
                    if (i < list.size) Badge(list[i], st, today, Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun Stat(big: String, small: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(big, color = LocalPal.current.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Muted(small, 12)
    }
}

@Composable
private fun Badge(a: Ach, st: Store, today: LocalDate, modifier: Modifier) {
    val p = LocalPal.current
    val v = a.value(st, today)
    val got = v >= a.goal
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(p.card).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(54.dp).clip(CircleShape)
                .background(if (got) p.accent else p.line)
                .border(2.dp, if (got) p.text.copy(alpha = 0.7f) else p.line, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(if (got) a.icon else Ic.LOCK, if (got) p.onAccent else p.sub, 26.dp) }
        Spacer(Modifier.height(8.dp))
        Text(L.t(a.idn, a.en), color = if (got) p.text else p.sub, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(2.dp))
        Muted(L.t(a.dIdn, a.dEn), 11)
        Spacer(Modifier.height(6.dp))
        AnimProgress(v.toFloat() / a.goal)
        Spacer(Modifier.height(2.dp))
        Muted("${minOf(v, a.goal)}/${a.goal}", 11)
    }
}
