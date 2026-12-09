package com.arc.faith

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

private data class RStep(
    val title: String,
    val text: String,
    val beads: Int = 0,
    val mystery: Int = -1,
    val ref: String = "",
    val hint: String = ""
)

private fun buildSteps(set: Int): List<RStep> {
    val l = ArrayList<RStep>()
    l.add(RStep("Tanda Salib", Data.SALIB))
    l.add(RStep("Aku Percaya", Data.AKU_PERCAYA))
    l.add(RStep("Bapa Kami", Data.BAPA_KAMI))
    l.add(RStep("Salam Maria", Data.SALAM_MARIA, beads = 3, hint = "Tiga kali: untuk iman, pengharapan, dan kasih"))
    l.add(RStep("Kemuliaan", Data.KEMULIAAN))
    for (k in 0 until 5) {
        val m = Data.mysteries[set][k]
        val n = "${k + 1}"
        l.add(RStep("Peristiwa ke-$n", m.note, mystery = set * 5 + k, ref = m.ref, hint = m.name))
        l.add(RStep("Bapa Kami", Data.BAPA_KAMI, mystery = set * 5 + k, hint = m.name))
        l.add(RStep("Salam Maria", Data.SALAM_MARIA, beads = 10, mystery = set * 5 + k, hint = m.name))
        l.add(RStep("Kemuliaan dan Doa Fatima", Data.KEMULIAAN + "\n\n" + Data.FATIMA, mystery = set * 5 + k, hint = m.name))
    }
    l.add(RStep("Salam Ratu", Data.SALAM_RATU))
    l.add(RStep("Doa Penutup", Data.PENUTUP_ROSARIO))
    l.add(RStep("Tanda Salib", Data.SALIB))
    return l
}

@Composable
fun RosaryScreen(st: Store, onBack: () -> Unit) {
    val today = remember { LocalDate.now() }
    val todaySet = remember { Data.todaysSet(today) }
    var set by remember { mutableIntStateOf(todaySet) }
    var guided by remember { mutableStateOf(false) }

    if (guided) {
        BackHandler { guided = false }
        Guided(set, st, onExit = { guided = false })
        return
    }
    BackHandler { onBack() }
    val p = LocalPal.current
    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TopBar(L.t("Doa Rosario", "The Rosary"), onBack) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0 until 4) {
                    val sel = i == set
                    Text(
                        L.t(Data.setNames[i].removePrefix("Peristiwa "), Data.setNamesEn[i].removeSuffix(" Mysteries")),
                        color = if (sel) p.onAccent else p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(50))
                            .background(if (sel) p.accent else p.card).clickable { set = i }.padding(vertical = 10.dp)
                    )
                }
            }
        }
        item {
            Muted(
                L.t(Data.setNames[set], Data.setNamesEn[set]) + " • " + L.t(Data.setDays[set], Data.setDaysEn[set]) +
                    if (set == todaySet) " • " + L.t("hari ini", "today") else ""
            )
        }
        items(5) { k ->
            val m = Data.mysteries[set][k]
            ArcCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MysteryArt(set * 5 + k, 64.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Muted("${k + 1}.  ${m.ref}", 12)
                        Spacer(Modifier.height(2.dp))
                        Text(m.name, color = p.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Muted(m.note, 13)
            }
        }
        item {
            ArcButton(L.t("Mulai berdoa (terpandu)", "Start guided prayer"), Modifier.fillMaxWidth()) { guided = true }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun Guided(set: Int, st: Store, onExit: () -> Unit) {
    val p = LocalPal.current
    val steps = remember(set) { buildSteps(set) }
    var i by remember { mutableIntStateOf(0) }
    var beads by remember(i) { mutableIntStateOf(0) }
    val s = steps[i]
    val last = i == steps.lastIndex

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.clip(CircleShape).clickable(onClick = onExit).padding(8.dp)) { Icon(Ic.CLOSE, p.accent, 22.dp) }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Progress((i + 1f) / steps.size)
                Spacer(Modifier.height(4.dp))
                Muted(L.t(Data.setNames[set], Data.setNamesEn[set]) + "  •  ${i + 1}/${steps.size}", 12)
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (s.mystery >= 0) {
                MysteryArt(s.mystery, 120.dp)
                Spacer(Modifier.height(12.dp))
            }
            if (s.hint.isNotEmpty() && s.ref.isNotEmpty()) {
                Muted(s.ref, 13)
                Spacer(Modifier.height(4.dp))
                Head(s.hint, 21)
                Spacer(Modifier.height(12.dp))
                Body(s.text, serif = true, size = L.fontSize)
            } else {
                Head(s.title, 24, p.accent)
                if (s.hint.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Muted(s.hint, 13)
                }
                Spacer(Modifier.height(14.dp))
                Body(s.text, serif = true, size = L.fontSize)
            }
            if (s.beads > 0) {
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (b in 0 until s.beads) {
                        Box(Modifier.size(if (s.beads > 5) 22.dp else 30.dp).clip(CircleShape).background(if (b < beads) p.accent else p.line))
                    }
                }
                Spacer(Modifier.height(14.dp))
                ArcButton("$beads / ${s.beads}  •  " + L.t("Salam Maria", "Hail Mary"), ghost = true) {
                    if (beads < s.beads) beads++
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ArcButton(L.t("Kembali", "Back"), Modifier.weight(1f), enabled = i > 0, ghost = true) { if (i > 0) i-- }
            ArcButton(
                if (last) L.t("Selesai", "Finish") else L.t("Lanjut", "Next"),
                Modifier.weight(1f)
            ) {
                if (last) { st.complete("rosary", LocalDate.now()); onExit() } else i++
            }
        }
    }
}
