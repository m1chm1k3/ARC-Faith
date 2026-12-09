package com.arc.faith

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(st: Store) {
    val p = LocalPal.current
    st.rev.intValue
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var msg by remember { mutableStateOf("") }
    var name by remember { mutableStateOf(L.name) }

    val notif = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    fun askNotif() { if (Build.VERSION.SDK_INT >= 33) notif.launch(Manifest.permission.POST_NOTIFICATIONS) }

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            msg = try {
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(st.exportJson().toByteArray()) }
                L.t("Backup tersimpan.", "Backup saved.")
            } catch (e: Exception) { L.t("Backup gagal.", "Backup failed.") }
        }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            msg = try {
                val t = ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                if (st.importJson(t)) { name = L.name; Reminder.apply(ctx, st); L.t("Data dipulihkan.", "Data restored.") }
                else L.t("File backup tidak valid.", "Invalid backup file.")
            } catch (e: Exception) { L.t("Gagal membaca file.", "Could not read the file.") }
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Head(L.t("Pengaturan", "Settings"), 26)

        ArcCard {
            Head(L.t("Profil", "Profile"), 17)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = name, onValueChange = { name = it; L.name = it.ifBlank { "Michael" }; st.saveUi() },
                label = { Text(L.t("Nama", "Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
        }

        ArcCard {
            Head(L.t("Tampilan", "Appearance"), 17)
            Spacer(Modifier.height(10.dp))
            Muted(L.t("Bahasa", "Language"), 12)
            Spacer(Modifier.height(4.dp))
            Segmented(listOf("Bahasa Indonesia", "English"), if (L.lang == "id") 0 else 1) { L.lang = if (it == 0) "id" else "en"; st.saveUi() }
            Spacer(Modifier.height(10.dp))
            Muted(L.t("Tema", "Theme"), 12)
            Spacer(Modifier.height(4.dp))
            Segmented(listOf(L.t("Hijau tua", "Deep green"), L.t("Terang", "Light")), if (L.light) 1 else 0) { L.light = it == 1; st.saveUi() }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Muted(L.t("Ukuran teks bacaan: ", "Reading text size: ") + L.fontSize.toInt())
                Spacer(Modifier.weight(1f))
                Step("-") { L.fontSize = (L.fontSize - 1f).coerceAtLeast(14f); st.saveUi() }
                Spacer(Modifier.width(8.dp))
                Step("+") { L.fontSize = (L.fontSize + 1f).coerceAtMost(26f); st.saveUi() }
            }
        }

        ArcCard {
            Head(L.t("Pengingat", "Reminders"), 17)
            Spacer(Modifier.height(6.dp))
            Muted(L.t("Notifikasi pagi menampilkan hari liturgi, hari raya, dan pengingat tanggal. Notifikasi malam mengingatkan mencatat doa, termasuk yang tanpa HP.", "The morning notification shows the liturgical day, solemnities and your date reminders. The evening one reminds you to log prayer, including prayer without a phone."), 12)
            Spacer(Modifier.height(10.dp))
            ToggleRow(L.t("Pagi", "Morning"), st.morningOn, st.morningH) { on, h ->
                st.morningOn = on; st.morningH = h; if (on) askNotif(); Reminder.apply(ctx, st); st.rev.intValue++
            }
            Spacer(Modifier.height(8.dp))
            ToggleRow(L.t("Malam (catat doa)", "Evening (log prayer)"), st.eveningOn, st.eveningH) { on, h ->
                st.eveningOn = on; st.eveningH = h; if (on) askNotif(); Reminder.apply(ctx, st); st.rev.intValue++
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(L.t("Ingatkan semua Hari Raya", "Alert on all Solemnities"), color = p.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Switch2(st.solemnityAlert) { st.solemnityAlert = it; st.rev.intValue++ }
            }
        }

        ArcCard {
            Head(L.t("Penyimpanan dan backup", "Storage and backup"), 17)
            Spacer(Modifier.height(6.dp))
            Muted(L.t("Streak, quest, dan pencapaian tersimpan di HP ini. Simpan backup ke file supaya aman saat ganti HP.", "Your streak, quests and achievements live on this phone. Save a backup file to stay safe when changing phones."), 12)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ArcButton(L.t("Simpan backup", "Save backup"), Modifier.weight(1f)) { export.launch("arc-faith-backup.json") }
                ArcButton(L.t("Pulihkan", "Restore"), Modifier.weight(1f), ghost = true) { import.launch(arrayOf("application/json", "text/plain", "*/*")) }
            }
        }

        ArcCard {
            Head(L.t("Kalender dan bacaan", "Calendar and readings"), 17)
            Spacer(Modifier.height(6.dp))
            Muted(L.t("Data diambil dari Kalender Liturgi KWI (imankatolik.or.id) dan disimpan untuk offline. Bacaan mengikuti kalender Gereja, jadi sama di mana pun kamu berada.", "Data comes from the KWI Liturgical Calendar (imankatolik.or.id) and is cached for offline use. Readings follow the Church calendar, the same everywhere."), 12)
            Spacer(Modifier.height(10.dp))
            ArcButton(L.t("Perbarui sekarang", "Update now"), Modifier.fillMaxWidth(), ghost = true) {
                scope.launch {
                    msg = L.t("Memperbarui...", "Updating...")
                    val now = java.time.YearMonth.now()
                    var ok = 0
                    for (i in 0..2) {
                        val ym = now.plusMonths(i.toLong())
                        if (Repo.month(ctx, ym.year, ym.monthValue, true)) ok++
                    }
                    st.rev.intValue++
                    msg = if (ok == 3) L.t("Kalender 3 bulan ke depan diperbarui.", "Next 3 months updated.")
                    else L.t("Berhasil $ok dari 3 bulan. Periksa koneksi internet.", "Updated $ok of 3 months. Check your connection.")
                }
            }
        }

        ArcCard {
            Head(L.t("Terhubung ke ARC", "Connected to ARC"), 17)
            Spacer(Modifier.height(6.dp))
            Muted(L.t("ARC Faith membagikan streak, level, dan quest hari ini ke aplikasi ARC utama lewat penyedia data com.arc.faith.summary. Tambahkan widget Streak, Quest, dan Ayat Harian dari layar utama HP.", "ARC Faith shares streak, level and today's quests with the main ARC app through the com.arc.faith.summary provider. Add the Streak, Quest and Verse widgets from your home screen."), 12)
        }

        if (msg.isNotEmpty()) Text(msg, color = p.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Muted("ARC Faith 1.0", 11)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Step(label: String, onClick: () -> Unit) {
    val p = LocalPal.current
    Box(
        Modifier.size(36.dp).clip(CircleShape).background(p.cardHi).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(label, color = p.accent, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
}

@Composable
private fun ToggleRow(label: String, on: Boolean, hour: Int, onChange: (Boolean, Int) -> Unit) {
    val p = LocalPal.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, color = p.text, fontSize = 15.sp)
            Muted(String.format("%02d:00", hour), 12)
        }
        Step("-") { onChange(on, (hour + 23) % 24) }
        Spacer(Modifier.width(6.dp))
        Step("+") { onChange(on, (hour + 1) % 24) }
        Spacer(Modifier.width(10.dp))
        Switch2(on) { onChange(it, hour) }
    }
}

@Composable
private fun Switch2(on: Boolean, onChange: (Boolean) -> Unit) {
    val p = LocalPal.current
    Box(
        Modifier.width(48.dp).height(28.dp).clip(RoundedCornerShape(50)).background(if (on) p.accent else p.line)
            .clickable { onChange(!on) }.padding(3.dp),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
    ) { Box(Modifier.size(22.dp).clip(CircleShape).background(if (on) p.onAccent else p.sub)) }
}
