package com.arc.faith

import java.time.DayOfWeek
import java.time.LocalDate

enum class Season(val idn: String, val en: String) {
    ADVENT("Masa Adven", "Advent"),
    CHRISTMAS("Masa Natal", "Christmas"),
    ORDINARY("Masa Biasa", "Ordinary Time"),
    LENT("Masa Prapaskah", "Lent"),
    TRIDUUM("Trihari Suci", "Sacred Triduum"),
    EASTER("Masa Paskah", "Easter")
}

enum class LColor(val idn: String, val en: String, val argb: Long) {
    GREEN("Hijau", "Green", 0xFF2E9E5B),
    WHITE("Putih", "White", 0xFFF4F1E6),
    RED("Merah", "Red", 0xFFD64545),
    VIOLET("Ungu", "Violet", 0xFF8A5CC2),
    ROSE("Merah Muda", "Rose", 0xFFE58FB0)
}

enum class Rank { SOLEMNITY, FEAST, MEMORIAL, DAY }

data class Fx(val name: String, val rank: Rank, val color: LColor)

data class LitDay(
    val date: LocalDate,
    val season: Season,
    val title: String,
    val feast: String?,
    val rank: Rank,
    val color: LColor,
    val cycle: String,
    val weekdayYear: String,
    val kwi: Boolean = false
) {
    val display: String get() = feast ?: title
    val isSunday: Boolean get() = date.dayOfWeek == DayOfWeek.SUNDAY
}

object Liturgy {
    private val dn = arrayOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

    private val fixed: Map<Int, Fx> = mapOf(
        101 to Fx("Hari Raya Santa Perawan Maria Bunda Allah", Rank.SOLEMNITY, LColor.WHITE),
        128 to Fx("Peringatan Santo Thomas Aquinas", Rank.MEMORIAL, LColor.WHITE),
        202 to Fx("Pesta Yesus Dipersembahkan di Kenisah", Rank.FEAST, LColor.WHITE),
        319 to Fx("Hari Raya Santo Yosef", Rank.SOLEMNITY, LColor.WHITE),
        325 to Fx("Hari Raya Kabar Sukacita", Rank.SOLEMNITY, LColor.WHITE),
        429 to Fx("Peringatan Santa Katarina dari Siena", Rank.MEMORIAL, LColor.WHITE),
        531 to Fx("Pesta Santa Perawan Maria Mengunjungi Elisabet", Rank.FEAST, LColor.WHITE),
        613 to Fx("Peringatan Santo Antonius dari Padua", Rank.MEMORIAL, LColor.WHITE),
        624 to Fx("Hari Raya Kelahiran Santo Yohanes Pembaptis", Rank.SOLEMNITY, LColor.WHITE),
        629 to Fx("Hari Raya Santo Petrus dan Paulus", Rank.SOLEMNITY, LColor.RED),
        722 to Fx("Pesta Santa Maria Magdalena", Rank.FEAST, LColor.WHITE),
        725 to Fx("Pesta Santo Yakobus Rasul", Rank.FEAST, LColor.RED),
        731 to Fx("Peringatan Santo Ignasius dari Loyola", Rank.MEMORIAL, LColor.WHITE),
        806 to Fx("Pesta Yesus Menampakkan Kemuliaan-Nya", Rank.FEAST, LColor.WHITE),
        810 to Fx("Pesta Santo Laurensius", Rank.FEAST, LColor.RED),
        815 to Fx("Hari Raya Santa Perawan Maria Diangkat ke Surga", Rank.SOLEMNITY, LColor.WHITE),
        828 to Fx("Peringatan Santo Agustinus", Rank.MEMORIAL, LColor.WHITE),
        908 to Fx("Pesta Kelahiran Santa Perawan Maria", Rank.FEAST, LColor.WHITE),
        914 to Fx("Pesta Salib Suci", Rank.FEAST, LColor.RED),
        915 to Fx("Peringatan Santa Perawan Maria Berduka Cita", Rank.MEMORIAL, LColor.WHITE),
        929 to Fx("Pesta Santo Mikael, Gabriel, dan Rafael", Rank.FEAST, LColor.WHITE),
        1001 to Fx("Peringatan Santa Teresia dari Kanak-kanak Yesus", Rank.MEMORIAL, LColor.WHITE),
        1004 to Fx("Peringatan Santo Fransiskus dari Assisi", Rank.MEMORIAL, LColor.WHITE),
        1007 to Fx("Peringatan Santa Perawan Maria Ratu Rosario", Rank.MEMORIAL, LColor.WHITE),
        1101 to Fx("Hari Raya Semua Orang Kudus", Rank.SOLEMNITY, LColor.WHITE),
        1102 to Fx("Peringatan Arwah Semua Orang Beriman", Rank.MEMORIAL, LColor.VIOLET),
        1124 to Fx("Peringatan Santo Andreas Dung-Lac dan Kawan-kawan", Rank.MEMORIAL, LColor.RED),
        1203 to Fx("Pesta Santo Fransiskus Xaverius", Rank.FEAST, LColor.WHITE),
        1208 to Fx("Hari Raya Santa Perawan Maria Dikandung Tanpa Noda", Rank.SOLEMNITY, LColor.WHITE),
        1225 to Fx("Hari Raya Natal", Rank.SOLEMNITY, LColor.WHITE),
        1226 to Fx("Pesta Santo Stefanus, Martir Pertama", Rank.FEAST, LColor.RED),
        1227 to Fx("Pesta Santo Yohanes, Rasul dan Pengarang Injil", Rank.FEAST, LColor.WHITE),
        1228 to Fx("Pesta Kanak-kanak Suci, Martir", Rank.FEAST, LColor.RED)
    )

    fun roman(n: Int): String {
        val v = intArrayOf(10, 9, 5, 4, 1)
        val s = arrayOf("X", "IX", "V", "IV", "I")
        var x = n
        val sb = StringBuilder()
        for (i in v.indices) {
            while (x >= v[i]) { sb.append(s[i]); x -= v[i] }
        }
        return sb.toString()
    }

    private fun sunBefore(d: LocalDate): LocalDate = d.minusDays((d.dayOfWeek.value % 7).toLong())

    fun easter(y: Int): LocalDate {
        val a = y % 19
        val b = y / 100
        val c = y % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = (h + l - 7 * m + 114) % 31 + 1
        return LocalDate.of(y, month, day)
    }

    fun advent1(y: Int): LocalDate {
        val xmas = LocalDate.of(y, 12, 25)
        val dow = xmas.dayOfWeek.value % 7
        val fourth = xmas.minusDays(if (dow == 0) 7L else dow.toLong())
        return fourth.minusDays(21)
    }

    // Indonesia: Penampakan Tuhan dirayakan hari Minggu antara 2-8 Januari
    fun epiphany(y: Int): LocalDate {
        var d = LocalDate.of(y, 1, 2)
        while (d.dayOfWeek != DayOfWeek.SUNDAY) d = d.plusDays(1)
        return d
    }

    fun baptism(y: Int): LocalDate {
        val e = epiphany(y)
        return if (e.dayOfMonth >= 7) e.plusDays(1) else e.plusDays(7)
    }

    fun seasonOf(d: LocalDate): Season {
        val y = d.year
        val e = easter(y)
        return when {
            !d.isBefore(LocalDate.of(y, 12, 25)) -> Season.CHRISTMAS
            !d.isBefore(advent1(y)) -> Season.ADVENT
            !d.isAfter(baptism(y)) -> Season.CHRISTMAS
            d.isBefore(e.minusDays(46)) -> Season.ORDINARY
            d.isBefore(e.minusDays(3)) -> Season.LENT
            d.isBefore(e) -> Season.TRIDUUM
            !d.isAfter(e.plusDays(49)) -> Season.EASTER
            else -> Season.ORDINARY
        }
    }

    private fun movable(d: LocalDate): Fx? {
        val y = d.year
        val e = easter(y)
        when ((d.toEpochDay() - e.toEpochDay()).toInt()) {
            -46 -> return Fx("Rabu Abu", Rank.DAY, LColor.VIOLET)
            -7 -> return Fx("Minggu Palma: Sengsara Tuhan", Rank.DAY, LColor.RED)
            -3 -> return Fx("Kamis Putih", Rank.DAY, LColor.WHITE)
            -2 -> return Fx("Jumat Agung", Rank.DAY, LColor.RED)
            -1 -> return Fx("Sabtu Suci", Rank.DAY, LColor.VIOLET)
            0 -> return Fx("Hari Raya Paskah: Kebangkitan Tuhan", Rank.SOLEMNITY, LColor.WHITE)
            7 -> return Fx("Minggu Paskah II: Minggu Kerahiman Ilahi", Rank.DAY, LColor.WHITE)
            39 -> return Fx("Hari Raya Kenaikan Tuhan", Rank.SOLEMNITY, LColor.WHITE)
            49 -> return Fx("Hari Raya Pentakosta", Rank.SOLEMNITY, LColor.RED)
            50 -> return Fx("Peringatan Santa Perawan Maria Bunda Gereja", Rank.MEMORIAL, LColor.WHITE)
            56 -> return Fx("Hari Raya Tritunggal Mahakudus", Rank.SOLEMNITY, LColor.WHITE)
            63 -> return Fx("Hari Raya Tubuh dan Darah Kristus", Rank.SOLEMNITY, LColor.WHITE)
            68 -> return Fx("Hari Raya Hati Yesus Yang Mahakudus", Rank.SOLEMNITY, LColor.WHITE)
            69 -> return Fx("Peringatan Hati Santa Perawan Maria Yang Tak Bernoda", Rank.MEMORIAL, LColor.WHITE)
        }
        if (d == advent1(y).minusDays(7)) return Fx("Hari Raya Kristus Raja Semesta Alam", Rank.SOLEMNITY, LColor.WHITE)
        if (d == epiphany(y)) return Fx("Hari Raya Penampakan Tuhan", Rank.SOLEMNITY, LColor.WHITE)
        if (d == baptism(y)) return Fx("Pesta Pembaptisan Tuhan", Rank.FEAST, LColor.WHITE)
        val xmas = LocalDate.of(y, 12, 25)
        val holyFamily = if (xmas.dayOfWeek == DayOfWeek.SUNDAY) LocalDate.of(y, 12, 30)
        else LocalDate.of(y, 12, 26).let { s -> var x = s; while (x.dayOfWeek != DayOfWeek.SUNDAY) x = x.plusDays(1); x }
        if (d == holyFamily) return Fx("Pesta Keluarga Kudus: Yesus, Maria, dan Yosef", Rank.FEAST, LColor.WHITE)
        return null
    }

    fun info(d: LocalDate): LitDay {
        val y = d.year
        val e = easter(y)
        val s = seasonOf(d)
        val sun = d.dayOfWeek == DayOfWeek.SUNDAY
        val name = dn[d.dayOfWeek.value % 7]
        var color = when (s) {
            Season.ADVENT, Season.LENT -> LColor.VIOLET
            Season.CHRISTMAS, Season.EASTER, Season.TRIDUUM -> LColor.WHITE
            Season.ORDINARY -> LColor.GREEN
        }
        val title: String = when (s) {
            Season.ADVENT -> {
                val w = ((d.toEpochDay() - advent1(y).toEpochDay()) / 7 + 1).toInt()
                if (sun && w == 3) color = LColor.ROSE
                if (sun) "Hari Minggu Adven ${roman(w)}" + (if (w == 3) " (Gaudete)" else "")
                else "Hari $name Pekan Adven ${roman(w)}"
            }
            Season.CHRISTMAS -> {
                if (d.monthValue == 12 || (d.monthValue == 1 && d.dayOfMonth == 1)) {
                    if (sun) "Hari Minggu dalam Oktaf Natal" else "Hari $name dalam Oktaf Natal"
                } else if (d.isBefore(epiphany(y))) "Hari $name sebelum Penampakan Tuhan"
                else "Hari $name sesudah Penampakan Tuhan"
            }
            Season.ORDINARY -> {
                val w: Int = if (d.isBefore(e)) {
                    val start = baptism(y).plusDays(1)
                    1 + ((sunBefore(d).toEpochDay() - sunBefore(start).toEpochDay()) / 7).toInt()
                } else {
                    34 - (((advent1(y).toEpochDay() - sunBefore(d).toEpochDay()) / 7).toInt() - 1)
                }
                if (sun) "Hari Minggu Biasa ${roman(w)}" else "Hari $name Biasa Pekan ${roman(w)}"
            }
            Season.LENT -> {
                val lent1 = e.minusDays(42)
                if (d.isBefore(lent1)) "Hari $name sesudah Rabu Abu"
                else if (d.isAfter(e.minusDays(7))) "Hari $name dalam Pekan Suci"
                else {
                    val w = ((d.toEpochDay() - lent1.toEpochDay()) / 7 + 1).toInt()
                    if (sun && w == 4) color = LColor.ROSE
                    if (sun) "Hari Minggu Prapaskah ${roman(w)}" + (if (w == 4) " (Laetare)" else "")
                    else "Hari $name Pekan Prapaskah ${roman(w)}"
                }
            }
            Season.TRIDUUM -> "Trihari Suci"
            Season.EASTER -> {
                val w = ((d.toEpochDay() - e.toEpochDay()) / 7 + 1).toInt()
                if (sun) "Hari Minggu Paskah ${roman(w)}"
                else if (w == 1) "Hari $name dalam Oktaf Paskah" else "Hari $name Pekan Paskah ${roman(w)}"
            }
        }

        var feast: String? = null
        var rank = Rank.DAY
        val mv = movable(d)
        if (mv != null) {
            feast = mv.name; rank = mv.rank; color = mv.color
        } else {
            val fx = fixed[d.monthValue * 100 + d.dayOfMonth]
            val off = (d.toEpochDay() - e.toEpochDay()).toInt()
            val blocked = (sun && (s == Season.ADVENT || s == Season.LENT || s == Season.EASTER)) ||
                s == Season.TRIDUUM || (off in -7..7)
            if (fx != null && !blocked) {
                val optional = fx.rank == Rank.MEMORIAL && (s == Season.LENT ||
                    (s == Season.ADVENT && d.dayOfMonth >= 17 && d.monthValue == 12))
                if (optional) {
                    feast = fx.name + " (opsional)"
                } else {
                    feast = fx.name; rank = fx.rank; color = fx.color
                }
            }
        }
        val litYear = if (!d.isBefore(advent1(y))) y + 1 else y
        val cycle = when (litYear % 3) { 1 -> "A"; 2 -> "B"; else -> "C" }
        val wk = if (litYear % 2 == 1) "I" else "II"
        val base = LitDay(d, s, title, feast, rank, color, cycle, wk)
        val ent = Cal.entry(d) ?: return base
        val u = ent.title.uppercase()
        val rk = when {
            u.contains("HARI RAYA") -> Rank.SOLEMNITY
            u.startsWith("PESTA") -> Rank.FEAST
            u.startsWith("PERAYAAN WAJIB") || u.startsWith("PERINGATAN WAJIB") -> Rank.MEMORIAL
            else -> Rank.DAY
        }
        val c = ent.color.lowercase()
        val col = when {
            c.startsWith("merah muda") -> LColor.ROSE
            c.startsWith("hijau") -> LColor.GREEN
            c.startsWith("putih") -> LColor.WHITE
            c.startsWith("merah") -> LColor.RED
            c.startsWith("ungu") || c.startsWith("hitam") -> LColor.VIOLET
            else -> color
        }
        return base.copy(feast = pretty(ent.title), rank = rk, color = col, kwi = true)
    }

    private fun pretty(t: String): String {
        if (t != t.uppercase()) return t
        return t.lowercase().split(" ").joinToString(" ") { w ->
            if (w.length <= 2 && w != "di") w.uppercase() else w.replaceFirstChar { it.uppercase() }
        }
    }

    data class Flags(val gloria: Boolean, val credo: Boolean, val readings: Int, val alleluia: Boolean)

    fun flags(li: LitDay): Flags {
        val big = li.rank == Rank.SOLEMNITY
        val gloria = big || li.rank == Rank.FEAST ||
            (li.isSunday && li.season != Season.ADVENT && li.season != Season.LENT) ||
            (li.season == Season.EASTER && li.date.isBefore(easter(li.date.year).plusDays(8)))
        val credo = li.isSunday || big
        val readings = if (li.isSunday || big) 3 else 2
        val alleluia = li.season != Season.LENT && li.season != Season.TRIDUUM
        return Flags(gloria, credo, readings, alleluia)
    }

    /** Catatan bulan devosi (konteks Gereja Katolik Indonesia) */
    fun monthNote(m: Int): String? = when (m) {
        5 -> L.t("Bulan Maria", "Month of Mary")
        6 -> L.t("Bulan Hati Yesus Yang Mahakudus", "Month of the Sacred Heart")
        9 -> L.t("Bulan Kitab Suci Nasional", "National Bible Month")
        10 -> L.t("Bulan Rosario", "Month of the Rosary")
        11 -> L.t("Bulan Arwah", "Month of the Holy Souls")
        else -> null
    }
}
