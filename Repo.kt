package com.arc.faith

import android.content.Context
import android.net.Uri
import android.text.Html
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.YearMonth

data class Reading(val label: String, val ref: String, val q: String)
data class DayEntry(
    val day: Int,
    val title: String,
    val color: String,
    val readings: List<Reading>,
    val office: String
)

/**
 * Kalender Liturgi resmi (Komisi Liturgi KWI) dari imankatolik.or.id, di-cache per bulan.
 * Kalau belum ada data online, Liturgy.kt menghitung sendiri secara offline.
 */
object Cal {
    private val months = HashMap<String, List<DayEntry>>()
    private fun k(y: Int, m: Int) = "$y-$m"
    fun has(y: Int, m: Int) = months.containsKey(k(y, m))
    fun entry(d: LocalDate): DayEntry? = months[k(d.year, d.monthValue)]?.firstOrNull { it.day == d.dayOfMonth }
    fun put(y: Int, m: Int, l: List<DayEntry>) { months[k(y, m)] = l }
    fun monthEntries(y: Int, m: Int): List<DayEntry>? = months[k(y, m)]

    fun init(ctx: Context) {
        val sp = ctx.applicationContext.getSharedPreferences("arc_cache", Context.MODE_PRIVATE)
        for ((key, v) in sp.all) {
            if (key.startsWith("m_") && v is String) {
                val p = key.split("_")
                if (p.size == 3) Repo.decMonth(v)?.let { put(p[1].toInt(), p[2].toInt(), it) }
            }
        }
    }
}

object Repo {
    const val BASE = "https://www.imankatolik.or.id/"
    fun monthUrl(y: Int, m: Int) = "${BASE}kalender.php?b=$m&t=$y"
    fun passageUrl(q: String) = "${BASE}alkitabq.php?q=$q"

    private fun http(url: String): String? = try {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 12000
        c.readTimeout = 20000
        c.setRequestProperty("User-Agent", "ARCFaith/1.0 (Android)")
        if (c.responseCode != 200) null else c.inputStream.bufferedReader().use { it.readText() }
    } catch (e: Exception) {
        null
    }

    private const val SEP = "\u00A7\u00A7"

    /** HTML -> baris teks; sel tabel, <br>, baris dipisah supaya struktur tetap terbaca */
    fun toLines(html: String): List<String> {
        val s = html.replace(Regex("(?is)<(script|style)[^>]*>.*?</\\1>"), "")
            .replace(Regex("(?i)<br\\s*/?>"), SEP)
            .replace(Regex("(?i)</(td|th|tr|p|div|li|h[1-6])>"), SEP)
            .replace(Regex("<[^>]+>"), "")
        @Suppress("DEPRECATION")
        val t = Html.fromHtml(s, Html.FROM_HTML_MODE_LEGACY).toString()
        return t.split(SEP).map { it.replace(Regex("\\s+"), " ").trim() }.filter { it.isNotEmpty() }
    }

    private fun stripTags(s: String): String {
        @Suppress("DEPRECATION")
        return Html.fromHtml(s.replace(Regex("<[^>]+>"), ""), Html.FROM_HTML_MODE_LEGACY).toString()
            .replace(Regex("\\s+"), " ").trim()
    }

    private fun qFor(token: String, qmap: Map<String, String>): String {
        val t = token.removePrefix("MT").trim()
        qmap[t]?.let { return it }
        val hits = qmap.entries.filter { token.contains(it.key) }.sortedByDescending { it.key.length }
        val sb = StringBuilder()
        val seen = HashSet<String>()
        for (h in hits) if (seen.add(h.value)) sb.append(h.value)
        return sb.toString()
    }

    private fun readingsOf(main: String, qmap: Map<String, String>): List<Reading> {
        val clean = main.trim().trimEnd('.')
        if (clean.isEmpty()) return emptyList()
        if (Regex("(?i)(pagi:|sore:|siang:|fajar|malam:|vigili|bce)").containsMatchIn(clean)) {
            return listOf(Reading("Bacaan", clean, qFor(clean, qmap)))
        }
        val m = ArrayList<String>()
        for (raw in clean.split(";")) {
            val t = raw.trim().trimEnd('.')
            if (t.isEmpty()) continue
            if (m.isNotEmpty() && t[0].isDigit() && !Regex("^\\d[A-Za-z]").containsMatchIn(t)) {
                m[m.size - 1] = m.last() + "; " + t
            } else m.add(t)
        }
        val ps = m.indexOfFirst { it.startsWith("Mzm") || it.startsWith("MT") }
        val labels = when {
            m.size == 4 && ps == 1 -> listOf("Bacaan I", "Mazmur Tanggapan", "Bacaan II", "Bacaan Injil")
            m.size == 3 && ps == 1 -> listOf("Bacaan I", "Mazmur Tanggapan", "Bacaan Injil")
            else -> null
        }
        if (labels == null) return listOf(Reading("Bacaan", clean, qFor(clean, qmap)))
        return m.mapIndexed { i, t -> Reading(labels[i], t.removePrefix("MT").trim(), qFor(t, qmap)) }
    }

    fun parseMonth(html: String): List<DayEntry>? {
        val qmap = HashMap<String, String>()
        Regex("<a[^>]*href=[\"'][^\"']*alkitabq\\.php\\?q=([^\"']+)[\"'][^>]*>(.*?)</a>", RegexOption.DOT_MATCHES_ALL)
            .findAll(html).forEach {
                val t = stripTags(it.groupValues[2])
                if (t.isNotEmpty()) qmap[t.trimEnd('.')] = it.groupValues[1]
            }
        val lines = toLines(html)
        var i = lines.indexOfFirst { it.startsWith("Kalender Liturgi Bulan", true) } + 1
        var exp = 1
        val out = ArrayList<DayEntry>()
        while (i < lines.size) {
            if (lines[i] == exp.toString() && i + 1 < lines.size) {
                var j = i + 1
                val block = ArrayList<String>()
                while (j < lines.size && lines[j] != (exp + 1).toString() && !lines[j].startsWith("Diperkenankan")) {
                    block.add(lines[j]); j++
                }
                val title = block.firstOrNull() ?: ""
                val ci = block.indexOfFirst { it.startsWith("Warna Liturgi", true) }
                val color = if (ci >= 0) block[ci].substring(13).trim() else ""
                val body = block.drop(1).let { if (ci >= 1) block.subList(1, ci) else it }
                val main = StringBuilder()
                var office = ""
                for (ln in body) {
                    val bi = ln.indexOf("BcO")
                    if (bi >= 0) {
                        if (bi > 0) main.append(" ").append(ln.substring(0, bi))
                        office = ln.substring(bi + 3).trim()
                    } else main.append(" ").append(ln)
                }
                out.add(DayEntry(exp, title, color, readingsOf(main.toString().trim(), qmap), office))
                exp++
                i = j
            } else i++
        }
        return if (out.isEmpty()) null else out
    }

    fun encMonth(l: List<DayEntry>): String {
        val a = JSONArray()
        l.forEach { e ->
            val r = JSONArray()
            e.readings.forEach { r.put(JSONObject().put("l", it.label).put("r", it.ref).put("q", it.q)) }
            a.put(JSONObject().put("d", e.day).put("t", e.title).put("c", e.color).put("o", e.office).put("r", r))
        }
        return a.toString()
    }

    fun decMonth(s: String): List<DayEntry>? = try {
        val a = JSONArray(s)
        val l = ArrayList<DayEntry>()
        for (i in 0 until a.length()) {
            val o = a.getJSONObject(i)
            val r = o.getJSONArray("r")
            val rs = ArrayList<Reading>()
            for (j in 0 until r.length()) {
                val x = r.getJSONObject(j)
                rs.add(Reading(x.getString("l"), x.getString("r"), x.getString("q")))
            }
            l.add(DayEntry(o.getInt("d"), o.getString("t"), o.getString("c"), rs, o.optString("o")))
        }
        l
    } catch (e: Exception) {
        null
    }

    /** Pastikan data bulan ada. true = tersedia (dari cache atau online). */
    suspend fun month(ctx: Context, y: Int, m: Int, force: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        val sp = ctx.applicationContext.getSharedPreferences("arc_cache", Context.MODE_PRIVATE)
        val age = System.currentTimeMillis() - sp.getLong("mt_${y}_$m", 0L)
        if (!force && Cal.has(y, m) && age < 14L * 24 * 3600 * 1000) return@withContext true
        val html = http(monthUrl(y, m))
        val l = if (html != null) parseMonth(html) else null
        if (l == null || l.size != YearMonth.of(y, m).lengthOfMonth()) return@withContext Cal.has(y, m)
        Cal.put(y, m, l)
        sp.edit().putString("m_${y}_$m", encMonth(l)).putLong("mt_${y}_$m", System.currentTimeMillis()).apply()
        true
    }

    suspend fun prefetch(ctx: Context) {
        val now = YearMonth.now()
        for (i in 0..2) {
            val ym = now.plusMonths(i.toLong())
            month(ctx, ym.year, ym.monthValue)
        }
    }

    /** Teks bacaan dari Alkitab Katolik (imankatolik.or.id), di-cache untuk offline. */
    suspend fun passage(ctx: Context, q: String): String = withContext(Dispatchers.IO) {
        if (q.isEmpty()) return@withContext ""
        val sp = ctx.applicationContext.getSharedPreferences("arc_cache", Context.MODE_PRIVATE)
        val key = "p_" + q
        sp.getString(key, null)?.let { return@withContext it }
        val html = http(passageUrl(q)) ?: return@withContext ""
        val text = extractVerses(toLines(html))
        if (text.length > 20) sp.edit().putString(key, text).apply()
        text
    }

    private val junk = listOf("imankatolik", "Diperkenankan", "Katekese", "Kitab Suci Online", "Jadwal Misa", "Hubungi", "Home")

    fun extractVerses(lines: List<String>): String {
        val out = ArrayList<String>()
        var i = 0
        while (i < lines.size) {
            val ln = lines[i]
            val inline = Regex("^\\[?(\\d{1,3})\\]?[.)]?\\s+(\\S.{8,})$").find(ln)
            if (inline != null && junk.none { ln.contains(it) }) {
                out.add(inline.groupValues[1] + "  " + inline.groupValues[2])
            } else if (Regex("^\\d{1,3}$").matches(ln) && i + 1 < lines.size && lines[i + 1].length >= 15) {
                out.add(ln + "  " + lines[i + 1]); i++
            } else if (ln.length >= 70 && junk.none { ln.contains(it) }) {
                out.add(ln)
            }
            i++
        }
        return out.take(200).joinToString("\n")
    }

    fun encodeQ(abbr: String, ch: Int): String = "$abbr$ch:1-${if (abbr == "Mzm" && ch == 119) 176 else 99};"

    fun openLink(q: String): String = passageUrl(Uri.encode(q, ";:-,"))
}
