package com.arc.faith

import java.time.DayOfWeek
import java.time.LocalDate

data class Quest(
    val id: String,
    val idn: String,
    val en: String,
    val dIdn: String,
    val dEn: String,
    val weekly: Boolean,
    val target: Int,
    val xp: Int,
    val seasonal: Boolean = false
) {
    val title: String get() = L.t(idn, en)
    val desc: String get() = L.t(dIdn, dEn)
}

object Quests {
    private fun q(id: String, idn: String, en: String, dIdn: String, dEn: String, weekly: Boolean = false, target: Int = 1, xp: Int = 10, seasonal: Boolean = false) =
        Quest(id, idn, en, dIdn, dEn, weekly, target, xp, seasonal)

    private val read = q(
        "read", "Bacaan harian", "Daily readings",
        "Baca bacaan Misa hari ini, dari aplikasi ini atau dari Alkitab dan buku misa di tanganmu. Tidak harus lewat HP.",
        "Read today's Mass readings in this app, or from your own Bible or missal. No phone needed.",
        xp = 10
    )
    private val rosary = q(
        "rosary", "Doa Rosario", "Pray the Rosary",
        "Satu kali minggu ini. Boleh dengan untaian rosario di tangan, tanpa HP, lalu catat di sini.",
        "Once this week. Use your own rosary beads, no phone needed, then log it here.",
        weekly = true, xp = 25
    )
    private val pray = q(
        "pray", "Doa pribadi", "Personal prayer",
        "Dua kali minggu ini, dengan kata-katamu sendiri atau doa dari aplikasi.",
        "Twice this week, in your own words or with a prayer from the app.",
        weekly = true, target = 2, xp = 15
    )

    private val pool = listOf(
        q("gratitude", "Tiga syukur", "Three thanks", "Sebutkan tiga hal yang kamu syukuri hari ini, dalam hati atau ditulis.", "Name three things you are grateful for today, silently or in writing."),
        q("angelus", "Doa Malaikat Tuhan", "The Angelus", "Doakan Malaikat Tuhan pada pagi, siang, atau sore. Teksnya ada di menu Doa.", "Pray the Angelus in the morning, at noon, or in the evening."),
        q("silence", "Hening lima menit", "Five minutes of silence", "Duduk tenang lima menit di hadapan Tuhan tanpa meminta apa-apa.", "Sit quietly for five minutes before God without asking for anything."),
        q("intercede", "Doakan satu orang", "Pray for one person", "Sebut nama satu orang dan doakan dia hari ini.", "Name one person and pray for them today."),
        q("kindness", "Kasih yang kecil", "A small kindness", "Lakukan satu hal baik tanpa diminta, sekecil apa pun.", "Do one good thing unasked, however small."),
        q("examen", "Tengok batin malam", "Evening examen", "Sebelum tidur, tengok hari ini: apa yang disyukuri dan apa yang disesali.", "Before sleep, look back on the day: what to thank for, what to regret."),
        q("psalm", "Satu Mazmur", "One Psalm", "Baca atau daraskan satu Mazmur pendek, misalnya Mzm 23 atau Mzm 121.", "Read or pray one short Psalm, for example Ps 23 or Ps 121."),
        q("ourfather", "Bapa Kami perlahan", "A slow Our Father", "Doakan Bapa Kami perlahan dan resapi tiap kalimatnya.", "Pray the Our Father slowly and dwell on each line."),
        q("forgive", "Pengampunan", "Forgiveness", "Ingat satu orang yang membuatmu kesal, lalu doakan kebaikannya.", "Remember someone who upset you and pray for their good."),
        q("offering", "Persembahan hari ini", "Morning offering", "Di awal hari, serahkan pekerjaan dan rencanamu kepada Tuhan.", "At the start of the day, offer your work and plans to God.")
    )

    fun forDate(d: LocalDate): List<Quest> {
        val li = Liturgy.info(d)
        val list = mutableListOf(read)
        val a = (d.dayOfYear * 3 + d.year) % pool.size
        val b = (a + 4) % pool.size
        list += pool[a]
        list += pool[b]
        list += rosary
        list += pray
        val e = Liturgy.easter(d.year)

        if (li.season == Season.LENT || li.season == Season.TRIDUUM) {
            if (d == e.minusDays(46) || d == e.minusDays(2)) {
                list += q("fast", "Puasa dan pantang", "Fast and abstain",
                    "Hari wajib puasa dan pantang. Lakukan sesuai kemampuanmu.",
                    "Obligatory day of fasting and abstinence. Do what you are able to.", xp = 20, seasonal = true)
            } else if (d.dayOfWeek == DayOfWeek.FRIDAY) {
                list += q("lent_fri", "Pantang hari Jumat", "Friday abstinence",
                    "Pantang daging atau pilih pantang kecil lain yang kamu mampu.",
                    "Abstain from meat, or choose another small sacrifice you can manage.", seasonal = true)
            }
            list += q("alms", "Sedekah kecil", "A small almsgiving",
                "Sisihkan sedikit uang atau bantu seseorang minggu ini.",
                "Set aside a little money or help someone this week.", weekly = true, xp = 15, seasonal = true)
        }
        when (d.monthValue) {
            10 -> list += q("mary_m", "Bulan Rosario", "Month of the Rosary",
                "Doakan Rosario atau satu dekade saja, dua kali minggu ini.",
                "Pray the Rosary or just one decade, twice this week.", weekly = true, target = 2, xp = 20, seasonal = true)
            5 -> list += q("mary_m", "Bulan Maria", "Month of Mary",
                "Ucapkan Salam Maria untuk Bunda Maria, tiga kali minggu ini.",
                "Say a Hail Mary for Our Lady three times this week.", weekly = true, target = 3, xp = 15, seasonal = true)
            6 -> list += q("heart", "Bulan Hati Kudus", "Month of the Sacred Heart",
                "Satu doa singkat kepada Hati Yesus minggu ini.",
                "One short prayer to the Sacred Heart this week.", weekly = true, xp = 15, seasonal = true)
            9 -> list += q("bible_month", "Bulan Kitab Suci", "Bible Month",
                "Baca Kitab Suci tiga kali minggu ini. Bacaan harian ikut dihitung.",
                "Read Scripture three times this week. The daily reading counts.", weekly = true, target = 3, xp = 20, seasonal = true)
            11 -> list += q("souls", "Bulan Arwah", "Month of the Holy Souls",
                "Doakan arwah satu kali minggu ini.",
                "Pray for the souls of the faithful departed once this week.", weekly = true, xp = 15, seasonal = true)
        }
        when (li.season) {
            Season.ADVENT -> list += q("adv", "Lilin Adven", "Advent candle",
                "Nyalakan satu lilin dan berdoa singkat, sendiri atau bersama keluarga.",
                "Light a candle and say a short prayer, alone or with family.", weekly = true, xp = 15, seasonal = true)
            Season.CHRISTMAS -> list += q("xmas", "Damai Natal", "Christmas peace",
                "Kirim salam Natal ke satu orang.", "Send a Christmas greeting to one person.", weekly = true, seasonal = true)
            Season.EASTER -> list += q("easter", "Sukacita Paskah", "Easter joy",
                "Kirim ucapan Paskah atau kabar baik ke satu orang.",
                "Send an Easter greeting or good news to one person.", weekly = true, seasonal = true)
            else -> {}
        }
        // Hari raya besar: satu perenungan ringan
        if (li.rank == Rank.SOLEMNITY && li.season != Season.TRIDUUM) {
            list += q("solemn", "Syukur hari raya", "Solemnity thanks",
                "Hari ini Hari Raya. Luangkan satu menit untuk bersyukur atas perayaan ini.",
                "Today is a Solemnity. Take one minute to give thanks for this celebration.", xp = 10, seasonal = true)
        }
        return list
    }
}
