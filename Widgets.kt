package com.arc.faith

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.widget.RemoteViews
import java.time.LocalDate

object FaithWidgets {
    private fun open(ctx: Context, tab: String, code: Int): PendingIntent =
        PendingIntent.getActivity(
            ctx, code, Intent(ctx, MainActivity::class.java).putExtra("tab", tab).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun updateAll(ctx: Context) {
        val mgr = AppWidgetManager.getInstance(ctx)
        for (cls in listOf(StreakWidget::class.java, QuestWidget::class.java, VerseWidget::class.java)) {
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, cls))
            if (ids.isNotEmpty()) for (id in ids) mgr.updateAppWidget(id, build(ctx, cls))
        }
    }

    fun build(ctx: Context, cls: Class<*>): RemoteViews {
        Cal.init(ctx)
        val st = Store(ctx)
        val today = LocalDate.now()
        return when (cls) {
            StreakWidget::class.java -> {
                val v = RemoteViews(ctx.packageName, R.layout.widget_streak)
                val s = st.streak(today)
                v.setTextViewText(R.id.w_num, s.toString())
                v.setTextViewText(R.id.w_cap, L.t("hari beruntun", "day streak"))
                val dots = intArrayOf(R.id.d0, R.id.d1, R.id.d2, R.id.d3, R.id.d4, R.id.d5, R.id.d6)
                for (i in 0..6) {
                    val d = today.minusDays((6 - i).toLong())
                    v.setImageViewResource(dots[i], if (st.isActive(d)) R.drawable.dot_on else R.drawable.dot_off)
                }
                v.setOnClickPendingIntent(R.id.w_root, open(ctx, "quest", 11))
                v
            }
            QuestWidget::class.java -> {
                val v = RemoteViews(ctx.packageName, R.layout.widget_quest)
                val qs = Quests.forDate(today).filter { !it.weekly }
                val (done, total) = st.weekDone(today)
                v.setTextViewText(R.id.w_title, L.t("QUEST HARI INI", "TODAY'S QUESTS"))
                v.setTextViewText(R.id.w_count, "$done/$total")
                val rows = intArrayOf(R.id.q1, R.id.q2, R.id.q3, R.id.q4)
                val icons = intArrayOf(R.id.i1, R.id.i2, R.id.i3, R.id.i4)
                for (i in 0..3) {
                    val q = qs.getOrNull(i)
                    if (q == null) {
                        v.setTextViewText(rows[i], "")
                        v.setImageViewResource(icons[i], R.drawable.dot_off)
                    } else {
                        v.setTextViewText(rows[i], q.title)
                        v.setImageViewResource(icons[i], if (st.isDone(q, today)) R.drawable.dot_on else R.drawable.dot_off)
                    }
                }
                v.setOnClickPendingIntent(R.id.w_root, open(ctx, "quest", 12))
                v
            }
            else -> {
                val v = RemoteViews(ctx.packageName, R.layout.widget_verse)
                val verse = Data.verseOf(today)
                val li = Liturgy.info(today)
                v.setTextViewText(R.id.w_label, L.t("AYAT HARIAN", "VERSE OF THE DAY"))
                v.setTextViewText(R.id.w_verse, verse.text)
                v.setTextViewText(R.id.w_ref, verse.ref)
                v.setTextViewText(R.id.w_day, li.display + "  |  " + L.t(li.color.idn, li.color.en))
                v.setOnClickPendingIntent(R.id.w_root, open(ctx, "home", 13))
                v
            }
        }
    }
}

class StreakWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        for (id in ids) mgr.updateAppWidget(id, FaithWidgets.build(ctx, StreakWidget::class.java))
    }
}

class QuestWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        for (id in ids) mgr.updateAppWidget(id, FaithWidgets.build(ctx, QuestWidget::class.java))
    }
}

class VerseWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        for (id in ids) mgr.updateAppWidget(id, FaithWidgets.build(ctx, VerseWidget::class.java))
    }
}

/**
 * Jembatan ke aplikasi ARC utama:
 * content://com.arc.faith.summary/summary  (izin: com.arc.permission.READ_SUMMARY)
 * kolom: streak, best_streak, level, xp, quests_done, quests_total, active_today, verse_ref
 */
class SummaryProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor {
        val ctx = context!!
        Cal.init(ctx)
        val st = Store(ctx)
        val today = LocalDate.now()
        val (done, total) = st.weekDone(today)
        val c = MatrixCursor(arrayOf("streak", "best_streak", "level", "xp", "quests_done", "quests_total", "active_today", "verse_ref"))
        c.addRow(arrayOf<Any>(st.streak(today), st.bestStreak(today), st.level, st.xp, done, total, if (st.isActive(today)) 1 else 0, Data.verseOf(today).ref))
        return c
    }

    override fun getType(uri: Uri): String = "vnd.android.cursor.item/vnd.com.arc.faith.summary"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
