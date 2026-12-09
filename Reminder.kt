package com.arc.faith

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.Notification
import java.time.LocalDate
import java.util.Calendar

object Reminder {
    private fun pi(ctx: Context, id: Int): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, id, Intent(ctx, ReminderReceiver::class.java).putExtra("id", id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun schedule(ctx: Context, id: Int, on: Boolean, hour: Int) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi(ctx, id))
        if (!on) return
        val c = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, c.timeInMillis, AlarmManager.INTERVAL_DAY, pi(ctx, id))
    }

    fun apply(ctx: Context, st: Store) {
        schedule(ctx, 1, st.morningOn, st.morningH)
        schedule(ctx, 2, st.eveningOn, st.eveningH)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val id = intent.getIntExtra("id", 1)
        Cal.init(ctx)
        val st = Store(ctx)
        val today = LocalDate.now()
        val li = Liturgy.info(today)
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("daily", "ARC Faith", NotificationManager.IMPORTANCE_DEFAULT))

        val title: String
        val text: String
        if (id == 1) {
            title = li.display
            val extra = StringBuilder()
            if (st.isMarked(today)) extra.append(L.t("Penanda: hari ini kamu minta diingatkan. ", "Reminder: you asked to be reminded today. "))
            if (st.solemnityAlert && li.rank == Rank.SOLEMNITY) extra.append(L.t("Hari Raya, luangkan waktu untuk bersyukur. ", "A Solemnity, take a moment to give thanks. "))
            extra.append(L.t("Warna liturgi: ", "Liturgical colour: ") + L.t(li.color.idn, li.color.en) + ". ")
            extra.append(L.t("Bacaan hari ini sudah siap.", "Today's readings are ready."))
            text = extra.toString()
        } else {
            if (st.isActive(today)) return
            title = L.t("Sudah berdoa hari ini?", "Have you prayed today?")
            text = L.t("Catat doa atau bacaanmu, termasuk yang tanpa HP, supaya streak tetap menyala.", "Log your prayer or reading, including without a phone, to keep your streak lit.")
        }
        val open = PendingIntent.getActivity(
            ctx, id, Intent(ctx, MainActivity::class.java).putExtra("tab", if (id == 1) "faith" else "quest"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(ctx, "daily")
            .setSmallIcon(R.drawable.ic_notif).setContentTitle(title).setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text)).setContentIntent(open).setAutoCancel(true).build()
        try { nm.notify(id, n) } catch (e: SecurityException) { }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) Reminder.apply(ctx, Store(ctx))
    }
}
