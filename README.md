# ARC Faith

Build: push ke GitHub (branch main) -> Actions -> artifact "ARC-Faith-APK". Bisa juga: `gradle :app:assembleRelease`.
Keystore tetap di app/arc.keystore (password arcfaith, alias arc) supaya APK baru bisa di-install di atas yang lama.
Pakai keystore yang sama di semua app ARC supaya saling mengenali.

## Hubungan ke app utama ARC
content://com.arc.faith.summary/summary  (izin: com.arc.permission.READ_SUMMARY)
Kolom: streak, best_streak, level, xp, quests_done, quests_total, active_today, verse_ref
Deep link tab: Intent ke com.arc.faith.MainActivity dengan extra "tab" = home | faith | calendar | quest | settings

## Sumber data
Kalender, warna, dan bacaan: https://www.imankatolik.or.id/kalender.php?b=BULAN&t=TAHUN (Komisi Liturgi KWI), di-cache per bulan.
Teks Alkitab: https://www.imankatolik.or.id/alkitabq.php?q=...
Kalau offline dan belum ada cache, kalender dihitung otomatis oleh Liturgy.kt (sudah dites cocok dengan data 2026-2027).
