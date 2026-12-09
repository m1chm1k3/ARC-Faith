package com.arc.faith

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(st: Store, onRead: (LocalDate) -> Unit) {
    val p = LocalPal.current
    st.rev.intValue
    val ctx = LocalContext.current
    var ym by remember { mutableStateOf(YearMonth.now()) }
    var sel by remember { mutableStateOf(LocalDate.now()) }
    var tick by remember { mutableIntStateOf(0) }
    var mass by remember { mutableStateOf(false) }
    val today = LocalDate.now()

    LaunchedEffect(ym) {
        Repo.month(ctx, ym.year, ym.monthValue)
        tick++
    }
    if (mass) {
        BackHandler { mass = false }
        MassScreen(sel) { mass = false }
        return
    }
    tick
    val days = ym.lengthOfMonth()
    val lead = ym.atDay(1).dayOfWeek.value % 7
    val rows = (lead + days + 6) / 7
    val infos = (1..days).map { Liturgy.info(ym.atDay(it)) }
    val official = Cal.has(ym.year, ym.monthValue)
    val li = Liturgy.info(sel)
    val entry = Cal.entry(sel)
    val fl = Liturgy.flags(li)
    val wd = listOf("M", "S", "S", "R", "K", "J", "S").let {
        if (L.lang == "id") it else listOf("S", "M", "T", "W", "T", "F", "S")
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.clip(CircleShape).clickable { ym = ym.minusMonths(1) }.padding(12.dp)) { Icon(Ic.BACK, p.accent) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Head(ym.month.getDisplayName(java.time.format.TextStyle.FULL, locale()).replaceFirstChar { it.uppercase() } + " " + ym.year, 20)
                Liturgy.monthNote(ym.monthValue)?.let { Muted(it, 12) }
            }
            Box(Modifier.clip(CircleShape).clickable { ym = ym.plusMonths(1) }.padding(12.dp)) { Icon(Ic.NEXT, p.accent) }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            wd.forEach { Text(it, Modifier.weight(1f), color = p.sub, fontSize = 12.sp, textAlign = TextAlign.Center) }
        }
        Spacer(Modifier.height(4.dp))
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0..6) {
                    val n = r * 7 + c - lead + 1
                    if (n in 1..days) {
                        val d = ym.atDay(n)
                        val info = infos[n - 1]
                        val on = d == sel
                        Column(
                            Modifier.weight(1f).padding(2.dp).clip(RoundedCornerShape(12.dp))
                                .background(if (on) p.cardHi else Color.Transparent)
                                .then(if (d == today) Modifier.border(1.5.dp, p.accent, RoundedCornerShape(12.dp)) else Modifier)
                                .clickable { sel = d }.padding(vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("$n", color = p.text, fontSize = 14.sp, fontWeight = if (info.rank == Rank.SOLEMNITY || info.rank == Rank.FEAST) FontWeight.Bold else FontWeight.Normal)
                            Spacer(Modifier.height(3.dp))
                            Box(Modifier.size(if (info.rank == Rank.SOLEMNITY) 9.dp else 6.dp).clip(CircleShape).background(info.color.c()))
                            if (st.isMarked(d)) {
                                Spacer(Modifier.height(2.dp))
                                Box(Modifier.size(width = 10.dp, height = 2.dp).background(p.accent))
                            }
                        }
                    } else Spacer(Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf(LColor.GREEN, LColor.WHITE, LColor.RED, LColor.VIOLET, LColor.ROSE).forEach {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(it.c()))
                    Spacer(Modifier.width(4.dp))
                    Muted(L.t(it.idn, it.en), 11)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Muted(
            if (official) L.t("Sumber: Kalender Liturgi KWI (diperbarui otomatis tiap tahun)", "Source: KWI Liturgical Calendar (auto-updated yearly)")
            else L.t("Mode offline: dihitung dari aturan liturgi. Sambungkan internet untuk data resmi.", "Offline mode: computed from liturgical rules. Connect for official data."),
            11
        )
        Spacer(Modifier.height(12.dp))
        ArcCard(hi = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tag(L.t(li.color.idn, li.color.en), li.color.c(), if (li.color == LColor.WHITE) C.Deeper else C.White)
                Spacer(Modifier.width(8.dp))
                Muted(L.t(li.season.idn, li.season.en))
            }
            Spacer(Modifier.height(6.dp))
            Head(li.display, 19)
            Muted(sel.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", locale())) + "  |  " + L.t("Tahun ", "Year ") + li.cycle)
            if (entry != null && entry.readings.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                entry.readings.forEach { Muted(it.label + ": " + it.ref, 13) }
            }
            Spacer(Modifier.height(10.dp))
            Muted(
                L.t("Misa: ", "Mass: ") + (if (fl.gloria) "Gloria" else L.t("tanpa Gloria", "no Gloria")) + ", " +
                    (if (fl.credo) L.t("Syahadat", "Creed") else L.t("tanpa Syahadat", "no Creed")) + ", " +
                    fl.readings + " " + L.t("bacaan", "readings") + (if (!fl.alleluia) L.t(", tanpa Aleluya", ", no Alleluia") else ""), 12
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ArcButton(L.t("Baca", "Read"), Modifier.weight(1f)) { onRead(sel) }
                ArcButton(L.t("Urutan Misa", "Mass order"), Modifier.weight(1f), ghost = true) { mass = true }
            }
            Spacer(Modifier.height(8.dp))
            ArcButton(
                if (st.isMarked(sel)) L.t("Hapus pengingat hari ini", "Remove reminder") else L.t("Ingatkan saya hari ini", "Remind me on this day"),
                Modifier.fillMaxWidth(), ghost = true
            ) { st.toggleMark(sel) }
            Spacer(Modifier.height(4.dp))
            Muted(L.t("Pengingat muncul di notifikasi pagi (aktifkan di Pengaturan).", "Reminders show in the morning notification (enable in Settings)."), 11)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun MassScreen(date: LocalDate, onBack: () -> Unit) {
    val p = LocalPal.current
    val li = Liturgy.info(date)
    val fl = Liturgy.flags(li)
    Column(Modifier.fillMaxSize()) {
        TopBar(L.t("Urutan Misa", "Order of Mass"), onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ArcCard(hi = true) {
                Head(li.display, 18)
                Spacer(Modifier.height(6.dp))
                Muted(L.t("Pada hari ini: ", "On this day: ") + (if (fl.gloria) "Gloria, " else "") + (if (fl.credo) L.t("Syahadat, ", "Creed, ") else "") + fl.readings + " " + L.t("bacaan", "readings"), 13)
            }
            Data.mass.forEach { (title, parts) ->
                ArcCard {
                    Head(title, 18, p.accent)
                    Spacer(Modifier.height(8.dp))
                    parts.forEachIndexed { i, part ->
                        val skip = (part.name.startsWith("Kemuliaan") && !fl.gloria) || (part.name == "Syahadat" && !fl.credo) ||
                            (part.name == "Bacaan II" && fl.readings < 3)
                        Text(
                            part.name + if (skip) L.t(" (tidak hari ini)", " (not today)") else "",
                            color = if (skip) p.sub else p.text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp
                        )
                        Muted(part.desc, 13)
                        if (part.resp.isNotEmpty() && !skip) {
                            Spacer(Modifier.height(4.dp))
                            Text(part.resp, color = p.accent, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                        if (i < parts.lastIndex) Spacer(Modifier.height(10.dp))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
