package com.arc.faith

import android.content.Context
import androidx.compose.runtime.*
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate

class Store(ctx: Context) {
    val appCtx: Context = ctx.applicationContext
    private val sp = appCtx.getSharedPreferences("arc_faith", Context.MODE_PRIVATE)

    /** Dibaca di composable supaya UI ikut refresh saat data berubah */
    val rev = mutableIntStateOf(0)
    var readDate by mutableStateOf(LocalDate.now())

    init {
        L.lang = sp.getString("lang", "id") ?: "id"
        L.light = sp.getBoolean("light", false)
        L.name = sp.getString("name", "Michael") ?: "Michael"
        L.fontSize = sp.getFloat("fs", 17f)
    }

    fun saveUi() {
        sp.edit().putString("lang", L.lang).putBoolean("light", L.light)
            .putString("name", L.name).putFloat("fs", L.fontSize).apply()
        rev.intValue++
    }

    private fun bool(k: String, d: Boolean) = sp.getBoolean(k, d)
    var morningOn: Boolean
        get() = bool("mon", false)
        set(v) { sp.edit().putBoolean("mon", v).apply() }
    var morningH: Int
        get() = sp.getInt("mh", 6)
        set(v) { sp.edit().putInt("mh", v).apply() }
    var eveningOn: Boolean
        get() = bool("eon", false)
        set(v) { sp.edit().putBoolean("eon", v).apply() }
    var eveningH: Int
        get() = sp.getInt("eh", 20)
        set(v) { sp.edit().putInt("eh", v).apply() }
    var solemnityAlert: Boolean
        get() = bool("sol", true)
        set(v) { sp.edit().putBoolean("sol", v).apply() }

    val xp: Int get() = sp.getInt("xp", 0)
    val level: Int get() = xp / 100 + 1

    // ---------- Quest ----------
    private fun key(q: Quest, d: LocalDate): String =
        "q:${q.id}:" + (if (q.weekly) d.with(DayOfWeek.MONDAY).toString() else d.toString())

    fun count(q: Quest, d: LocalDate): Int = sp.getInt(key(q, d), 0)
    fun isDone(q: Quest, d: LocalDate): Boolean = count(q, d) >= q.target

    private fun n(name: String): Int = sp.getInt("n:$name", 0)
    fun total(name: String): Int = n(name)

    private fun inc(q: Quest, d: LocalDate): Boolean {
        val c = count(q, d)
        if (c >= q.target) return false
        val e = sp.edit().putInt(key(q, d), c + 1)
        if (c + 1 == q.target) {
            e.putInt("xp", xp + q.xp).putInt("n:quest", n("quest") + 1)
            if (q.seasonal) e.putInt("n:seasonal", n("seasonal") + 1)
        }
        e.apply()
        return true
    }

    // ---------- Hari aktif / streak ----------
    private fun actSet(): Set<String> = sp.getStringSet("act", emptySet()) ?: emptySet()
    fun isActive(d: LocalDate): Boolean = actSet().contains(d.toString())

    private fun markActive(d: LocalDate) {
        val s = HashSet(actSet())
        s.add(d.toString())
        sp.edit().putStringSet("act", s).apply()
    }

    fun activeDays(): Int = actSet().size

    fun streak(today: LocalDate): Int {
        val s = actSet()
        var d = if (s.contains(today.toString())) today else today.minusDays(1)
        var c = 0
        while (s.contains(d.toString())) { c++; d = d.minusDays(1) }
        return c
    }

    fun bestStreak(today: LocalDate): Int {
        val days = actSet().mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.sorted()
        var best = 0
        var cur = 0
        var prev: LocalDate? = null
        for (d in days) {
            cur = if (prev != null && prev.plusDays(1) == d) cur + 1 else 1
            if (cur > best) best = cur
            prev = d
        }
        return maxOf(best, streak(today))
    }

    /** Selesaikan quest. d boleh hari ini atau hari lalu (untuk doa/bacaan tanpa HP). */
    fun complete(id: String, d: LocalDate): Boolean {
        val qs = Quests.forDate(d)
        val q = qs.firstOrNull { it.id == id } ?: return false
        if (isDone(q, d) && (!q.weekly || q.target == 1)) return false
        if (!inc(q, d)) return false
        markActive(d)
        val e = sp.edit()
        if (id == "read") e.putInt("n:read", n("read") + 1)
        if (id == "rosary") e.putInt("n:rosary", n("rosary") + 1)
        if (id == "pray") e.putInt("n:pray", n("pray") + 1)
        e.apply()
        if (id == "read") qs.firstOrNull { it.id == "bible_month" }?.let { inc(it, d) }
        if (id == "rosary") qs.firstOrNull { it.id == "mary_m" }?.let { inc(it, d) }
        changed()
        return true
    }

    /** Catat aktivitas spiritual bebas (mis. doa tanpa quest tertentu) supaya streak tetap nyala. */
    fun logActivity(d: LocalDate) { markActive(d); changed() }

    private fun changed() {
        rev.intValue++
        FaithWidgets.updateAll(appCtx)
    }

    fun weekDone(today: LocalDate): Pair<Int, Int> {
        val qs = Quests.forDate(today)
        return Pair(qs.count { isDone(it, today) }, qs.size)
    }

    // ---------- Penanda kalender ----------
    private fun marks(): Set<String> = sp.getStringSet("marks", emptySet()) ?: emptySet()
    fun isMarked(d: LocalDate): Boolean = marks().contains(d.toString())
    fun toggleMark(d: LocalDate) {
        val s = HashSet(marks())
        if (!s.add(d.toString())) s.remove(d.toString())
        sp.edit().putStringSet("marks", s).apply()
        rev.intValue++
    }

    // ---------- Backup ----------
    fun exportJson(): String {
        val o = JSONObject()
        for ((k, v) in sp.all) {
            val e = JSONObject()
            when (v) {
                is Int -> e.put("t", "i").put("v", v)
                is Long -> e.put("t", "l").put("v", v)
                is Boolean -> e.put("t", "b").put("v", v)
                is Float -> e.put("t", "f").put("v", v.toDouble())
                is String -> e.put("t", "s").put("v", v)
                is Set<*> -> e.put("t", "x").put("v", JSONArray(v.map { it.toString() }))
                else -> continue
            }
            o.put(k, e)
        }
        return JSONObject().put("app", "ARC Faith").put("version", 1).put("data", o).toString(2)
    }

    fun importJson(text: String): Boolean = try {
        val data = JSONObject(text).getJSONObject("data")
        val e = sp.edit()
        e.clear()
        val it = data.keys()
        while (it.hasNext()) {
            val k = it.next()
            val x = data.getJSONObject(k)
            when (x.getString("t")) {
                "i" -> e.putInt(k, x.getInt("v"))
                "l" -> e.putLong(k, x.getLong("v"))
                "b" -> e.putBoolean(k, x.getBoolean("v"))
                "f" -> e.putFloat(k, x.getDouble("v").toFloat())
                "s" -> e.putString(k, x.getString("v"))
                "x" -> {
                    val a = x.getJSONArray("v")
                    val s = HashSet<String>()
                    for (i in 0 until a.length()) s.add(a.getString(i))
                    e.putStringSet(k, s)
                }
            }
        }
        e.apply()
        L.lang = sp.getString("lang", "id") ?: "id"
        L.light = sp.getBoolean("light", false)
        L.name = sp.getString("name", "Michael") ?: "Michael"
        L.fontSize = sp.getFloat("fs", 17f)
        changed()
        true
    } catch (e: Exception) {
        false
    }
}

class Ach(
    val id: String, val idn: String, val en: String, val dIdn: String, val dEn: String,
    val goal: Int, val icon: Ic, val value: (Store, LocalDate) -> Int
)

object Achievements {
    val all: List<Ach> = listOf(
        Ach("first", "Langkah Pertama", "First Step", "Catat aktivitas rohani pertamamu.", "Log your first spiritual activity.", 1, Ic.CROSS) { s, _ -> s.activeDays() },
        Ach("s3", "Tiga Hari", "Three Days", "Streak 3 hari.", "A 3 day streak.", 3, Ic.FLAME) { s, t -> s.bestStreak(t) },
        Ach("s7", "Satu Pekan Setia", "A Faithful Week", "Streak 7 hari.", "A 7 day streak.", 7, Ic.FLAME) { s, t -> s.bestStreak(t) },
        Ach("s14", "Dua Pekan", "Two Weeks", "Streak 14 hari.", "A 14 day streak.", 14, Ic.FLAME) { s, t -> s.bestStreak(t) },
        Ach("s30", "Satu Bulan", "One Month", "Streak 30 hari.", "A 30 day streak.", 30, Ic.FLAME) { s, t -> s.bestStreak(t) },
        Ach("s100", "Seratus Hari", "Hundred Days", "Streak 100 hari.", "A 100 day streak.", 100, Ic.FLAME) { s, t -> s.bestStreak(t) },
        Ach("r7", "Pembaca Sabda", "Reader of the Word", "Bacaan harian selesai 7 kali.", "Complete the daily reading 7 times.", 7, Ic.BIBLE) { s, _ -> s.total("read") },
        Ach("r30", "Sahabat Sabda", "Friend of the Word", "Bacaan harian selesai 30 kali.", "Complete the daily reading 30 times.", 30, Ic.BIBLE) { s, _ -> s.total("read") },
        Ach("r100", "Murid Sabda", "Disciple of the Word", "Bacaan harian selesai 100 kali.", "Complete the daily reading 100 times.", 100, Ic.BIBLE) { s, _ -> s.total("read") },
        Ach("ro1", "Rosario Pertama", "First Rosary", "Doa Rosario 1 kali.", "Pray the Rosary once.", 1, Ic.BEADS) { s, _ -> s.total("rosary") },
        Ach("ro5", "Peziarah Rosario", "Rosary Pilgrim", "Doa Rosario 5 kali.", "Pray the Rosary 5 times.", 5, Ic.BEADS) { s, _ -> s.total("rosary") },
        Ach("ro20", "Setia pada Maria", "Devoted to Mary", "Doa Rosario 20 kali.", "Pray the Rosary 20 times.", 20, Ic.BEADS) { s, _ -> s.total("rosary") },
        Ach("p10", "Tekun Berdoa", "Steady in Prayer", "Doa pribadi 10 kali.", "Personal prayer 10 times.", 10, Ic.SUN) { s, _ -> s.total("pray") },
        Ach("p50", "Hidup Doa", "A Life of Prayer", "Doa pribadi 50 kali.", "Personal prayer 50 times.", 50, Ic.SUN) { s, _ -> s.total("pray") },
        Ach("q25", "25 Quest", "25 Quests", "Selesaikan 25 quest.", "Complete 25 quests.", 25, Ic.QUEST) { s, _ -> s.total("quest") },
        Ach("q100", "100 Quest", "100 Quests", "Selesaikan 100 quest.", "Complete 100 quests.", 100, Ic.QUEST) { s, _ -> s.total("quest") },
        Ach("se1", "Mengikuti Musim", "Following the Season", "Selesaikan satu quest musim liturgi.", "Complete one seasonal quest.", 1, Ic.CALENDAR) { s, _ -> s.total("seasonal") },
        Ach("se10", "Anak Liturgi", "Child of the Liturgy", "Selesaikan 10 quest musim liturgi.", "Complete 10 seasonal quests.", 10, Ic.CALENDAR) { s, _ -> s.total("seasonal") },
        Ach("lv5", "Level 5", "Level 5", "Capai level 5.", "Reach level 5.", 5, Ic.QUEST) { s, _ -> s.level },
        Ach("lv10", "Level 10", "Level 10", "Capai level 10.", "Reach level 10.", 10, Ic.QUEST) { s, _ -> s.level }
    )
}
