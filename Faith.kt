package com.arc.faith

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Tab "Sabda dan Doa": bagian Alkitab (bacaan hari ini + baca bebas) dan bagian Doa. */
@Composable
fun FaithScreen(st: Store) {
    var part by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
            Segmented(listOf(L.t("Alkitab", "Bible"), L.t("Doa", "Prayer")), part) { part = it }
        }
        Box(Modifier.weight(1f)) {
            if (part == 0) BibleSection(st) else PrayerSection(st)
        }
    }
}

// ============================ ALKITAB ============================

@Composable
private fun BibleSection(st: Store) {
    var mode by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeChip(L.t("Bacaan hari ini", "Today's readings"), mode == 0) { mode = 0 }
            ModeChip(L.t("Baca bebas", "Free reading"), mode == 1) { mode = 1 }
        }
        Box(Modifier.weight(1f)) {
            if (mode == 0) TodayReadings(st) else FreeReading()
        }
    }
}

@Composable
private fun ModeChip(label: String, on: Boolean, onClick: () -> Unit) {
    val p = LocalPal.current
    Text(
        label, color = if (on) p.onAccent else p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) p.accent else p.card)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
private fun TodayReadings(st: Store) {
    val p = LocalPal.current
    st.rev.intValue
    val ctx = LocalContext.current
    val uri = LocalUriHandler.current
    val date = st.readDate
    val today = LocalDate.now()
    var tick by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var force by remember { mutableStateOf(false) }

    LaunchedEffect(date.year * 100 + date.monthValue, tick) {
        loading = true
        val f = force
        force = false
        Repo.month(ctx, date.year, date.monthValue, f)
        loading = false
        st.rev.intValue++
    }
    val entry = Cal.entry(date)
    val li = Liturgy.info(date)
    val refl = remember(date) { Data.reflectionOf(li) }
    val q = Quests.forDate(date).first { it.id == "read" }
    val done = date == today && st.isDone(q, today)

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                NavBtn(Ic.BACK) { st.readDate = date.minusDays(1) }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Head(date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", locale())), 18)
                    if (date != today) {
                        Text(
                            L.t("Ke hari ini", "Go to today"), color = p.accent, fontSize = 13.sp,
                            modifier = Modifier.clickable { st.readDate = today }.padding(4.dp)
                        )
                    }
                }
                NavBtn(Ic.NEXT) { st.readDate = date.plusDays(1) }
            }
        }
        item {
            ArcCard(hi = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tag(L.t(li.color.idn, li.color.en), li.color.c(), if (li.color == LColor.WHITE) C.Deeper else C.White)
                    Spacer(Modifier.width(8.dp))
                    Muted(L.t(li.season.idn, li.season.en))
                }
                Spacer(Modifier.height(6.dp))
                Head(li.display, 19)
                Muted(L.t("Tahun ", "Year ") + li.cycle + "  |  " + L.t("Hari biasa tahun ", "Weekdays year ") + li.weekdayYear)
            }
        }
        if (entry != null && entry.readings.isNotEmpty()) {
            item { Tag(L.t("Sumber: Kalender Liturgi KWI", "Source: KWI Liturgical Calendar"), p.line, p.sub) }
            items(entry.readings.size) { i -> ReadingCard(entry.readings[i]) }
            if (entry.office.isNotEmpty()) {
                item { Muted(L.t("Bacaan ofisi (opsional): ", "Office reading (optional): ") + entry.office, 13) }
            }
        } else if (loading) {
            item { Muted(L.t("Memuat bacaan resmi...", "Loading official readings...")) }
        } else {
            item {
                ArcCard {
                    Head(L.t("Bacaan resmi belum bisa dimuat", "Official readings could not be loaded"), 17)
                    Spacer(Modifier.height(6.dp))
                    Body(
                        L.t(
                            "Sambungkan internet sekali. Setelah itu bacaan bulan ini tersimpan dan bisa dibaca offline. Kamu juga bisa membaca dari Alkitab atau buku misa sendiri lalu mencatatnya.",
                            "Connect to the internet once. After that this month's readings are saved for offline use. You can also read from your own Bible or missal and log it."
                        ), size = 15f
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ArcButton(L.t("Coba lagi", "Retry")) { force = true; tick++ }
                        ArcButton(L.t("Buka browser", "Open browser"), ghost = true) { uri.openUri(Repo.monthUrl(date.year, date.monthValue)) }
                    }
                }
            }
        }
        item {
            ArcCard {
                Muted(L.t("RENUNGAN", "REFLECTION"), 12)
                Spacer(Modifier.height(6.dp))
                Head(refl.first, 18)
                Spacer(Modifier.height(6.dp))
                Body(refl.second, serif = true, size = L.fontSize)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row {
                    TextBtn("A-") { L.fontSize = (L.fontSize - 1f).coerceAtLeast(14f); st.saveUi() }
                    TextBtn("A+") { L.fontSize = (L.fontSize + 1f).coerceAtMost(26f); st.saveUi() }
                }
                TextBtn(L.t("Muat ulang", "Refresh")) { force = true; tick++ }
            }
        }
        if (date == today) {
            item {
                ArcButton(
                    if (done) L.t("Sudah dicatat", "Logged") else L.t("Selesai membaca", "Mark as read"),
                    Modifier.fillMaxWidth(), enabled = !done
                ) { st.complete("read", today) }
                if (!done) {
                    Spacer(Modifier.height(6.dp))
                    Muted(L.t("Membaca dari Alkitab atau buku misa sendiri? Tekan tombol ini juga.", "Read from your own Bible or missal? Tap this too."), 12)
                }
            }
        }
    }
}

@Composable
private fun ReadingCard(r: Reading) {
    val p = LocalPal.current
    val ctx = LocalContext.current
    val uri = LocalUriHandler.current
    var text by remember(r.q) { mutableStateOf<String?>(null) }
    LaunchedEffect(r.q) { text = if (r.q.isEmpty()) "" else Repo.passage(ctx, r.q) }
    ArcCard {
        Muted(r.label.uppercase(), 12)
        Spacer(Modifier.height(4.dp))
        Head(r.ref, 19, p.accent)
        Spacer(Modifier.height(8.dp))
        val t = text
        when {
            t == null -> Muted(L.t("Memuat teks...", "Loading text..."))
            t.isNotEmpty() -> Body(t, serif = true, size = L.fontSize)
            else -> {
                Muted(L.t("Teks belum tersedia offline.", "Text not available offline."), 13)
                if (r.q.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    ArcButton(L.t("Buka teks lengkap", "Open full text"), ghost = true) { uri.openUri(Repo.openLink(r.q)) }
                }
            }
        }
    }
}

@Composable
private fun NavBtn(ic: Ic, onClick: () -> Unit) {
    Box(Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick).padding(14.dp)) {
        Icon(ic, LocalPal.current.accent, 24.dp)
    }
}

@Composable
private fun TextBtn(label: String, onClick: () -> Unit) {
    Text(
        label, color = LocalPal.current.accent, fontWeight = FontWeight.Bold, fontSize = 15.sp,
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(12.dp)
    )
}

@Composable
private fun FreeReading() {
    val p = LocalPal.current
    val ctx = LocalContext.current
    val uri = LocalUriHandler.current
    var book by remember { mutableStateOf<Data.Book?>(null) }
    var ch by remember { mutableIntStateOf(0) }
    val b = book

    if (b == null) {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Muted(L.t("PERJANJIAN LAMA (46 kitab)", "OLD TESTAMENT (46 books)"), 12) }
            items(Data.booksOT.size) { i -> BookRow(Data.booksOT[i]) { book = it; ch = 0 } }
            item { Spacer(Modifier.height(8.dp)); Muted(L.t("PERJANJIAN BARU (27 kitab)", "NEW TESTAMENT (27 books)"), 12) }
            items(Data.booksNT.size) { i -> BookRow(Data.booksNT[i]) { book = it; ch = 0 } }
        }
        return
    }
    BackHandler { if (ch > 0) ch = 0 else book = null }
    if (ch == 0) {
        Column(Modifier.fillMaxSize()) {
            TopBar(b.name, onBack = { book = null })
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
                Muted(L.t("Pilih pasal", "Choose a chapter"))
                Spacer(Modifier.height(10.dp))
                val rows = (b.ch + 5) / 6
                for (r in 0 until rows) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0 until 6) {
                            val n = r * 6 + c + 1
                            if (n <= b.ch) {
                                Box(
                                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(p.card)
                                        .clickable { ch = n }.padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text("$n", color = p.text, fontWeight = FontWeight.SemiBold) }
                            } else Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        return
    }
    val q = Repo.encodeQ(b.abbr, ch)
    var text by remember(q) { mutableStateOf<String?>(null) }
    LaunchedEffect(q) { text = Repo.passage(ctx, q) }
    Column(Modifier.fillMaxSize()) {
        TopBar("${b.name} $ch", onBack = { ch = 0 })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            ArcCard {
                val t = text
                when {
                    t == null -> Muted(L.t("Memuat teks...", "Loading text..."))
                    t.isNotEmpty() -> Body(t, serif = true, size = L.fontSize)
                    else -> {
                        Muted(L.t("Teks belum bisa dimuat. Coba lagi saat online.", "Text could not be loaded. Try again when online."))
                        Spacer(Modifier.height(8.dp))
                        ArcButton(L.t("Buka di browser", "Open in browser"), ghost = true) { uri.openUri(Repo.openLink(q)) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ArcButton(L.t("Pasal sebelumnya", "Previous"), Modifier.weight(1f), enabled = ch > 1, ghost = true) { if (ch > 1) ch-- }
            ArcButton(L.t("Pasal berikutnya", "Next"), Modifier.weight(1f), enabled = ch < b.ch) { if (ch < b.ch) ch++ }
        }
    }
}

@Composable
private fun BookRow(b: Data.Book, onClick: (Data.Book) -> Unit) {
    ArcCard(onClick = { onClick(b) }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(b.name, color = LocalPal.current.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Muted("${b.ch} " + L.t("pasal", "ch."), 12)
        }
    }
}

// ============================ DOA ============================

@Composable
private fun PrayerSection(st: Store) {
    val p = LocalPal.current
    var cat by remember { mutableIntStateOf(0) }
    var sel by remember { mutableStateOf<Prayer?>(null) }
    var rosary by remember { mutableStateOf(false) }
    val cur = sel

    if (rosary) {
        RosaryScreen(st, onBack = { rosary = false })
        return
    }
    if (cur != null) {
        BackHandler { sel = null }
        Column(Modifier.fillMaxSize()) {
            TopBar(cur.title, onBack = { sel = null })
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                ArcCard { Body(cur.text, serif = true, size = L.fontSize) }
            }
            Column(Modifier.padding(16.dp)) {
                ArcButton(L.t("Amin, saya sudah berdoa", "Amen, I have prayed"), Modifier.fillMaxWidth()) {
                    val d = LocalDate.now()
                    st.complete("pray", d)
                    if (cur.cat == "Arwah") st.complete("souls", d)
                    if (cur.cat == "Devosi" && cur.title.contains("Hati Kudus")) st.complete("heart", d)
                    sel = null
                }
            }
        }
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in Data.prayerCats.indices) ModeChip(L.t(Data.prayerCats[i], Data.prayerCatsEn[i]), i == cat) { cat = i }
            }
        }
        if (Data.prayerCats[cat] == "Rosario") {
            item {
                ArcCard(hi = true, onClick = { rosary = true }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Ic.BEADS, p.accent, 36.dp)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Head(L.t("Doa Rosario terpandu", "Guided Rosary"), 18)
                            Muted(L.t("Dengan gambar tiap peristiwa dan penghitung butir", "With an image for each mystery and a bead counter"), 12)
                        }
                    }
                }
            }
            item { Muted(L.t("JADWAL PERISTIWA", "MYSTERY SCHEDULE"), 12) }
            items(4) { i ->
                ArcCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MysteryArt(i * 5, 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(L.t(Data.setNames[i], Data.setNamesEn[i]), color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Muted(L.t(Data.setDays[i], Data.setDaysEn[i]), 12)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Data.mysteries[i].forEachIndexed { k, m -> Muted("${k + 1}. ${m.name}", 12) }
                }
            }
        }
        val list = Data.prayers.filter { it.cat == Data.prayerCats[cat] }
        items(list.size) { i ->
            val pr = list[i]
            ArcCard(onClick = { sel = pr }) {
                Text(pr.title, color = p.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Muted(pr.text.take(70).replace("\n", " ") + "...", 13)
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}
