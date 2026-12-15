package de.blaintino.wlanpause

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/** Laufende Benachrichtigung mit Countdown und „Jetzt wieder an“-Knopf. */
object Benachrichtigung {
    private const val KANAL = "pause"
    private const val ID = 1

    /** Legt den Kanal an. Beim ersten Aufruf aus der App fragt Android 13+ nach der Erlaubnis. */
    fun kanalAnlegen(ctx: Context) {
        val kanal = NotificationChannel(KANAL, "Laufende WLAN-Pause", NotificationManager.IMPORTANCE_LOW)
        kanal.description = "Zeigt, wann das WLAN wieder angeht"
        manager(ctx).createNotificationChannel(kanal)
    }

    fun zeigen(ctx: Context, ende: Long) {
        kanalAnlegen(ctx)
        val jetztAn = PendingIntent.getBroadcast(
            ctx, 1, Intent(ctx, PauseEndeReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val appOeffnen = PendingIntent.getActivity(
            ctx, 2, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = Notification.Builder(ctx, KANAL)
            .setSmallIcon(R.drawable.ic_wlan_pause)
            .setContentTitle("WLAN-Pause")
            .setContentText("WLAN geht automatisch wieder an")
            .setWhen(ende)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOngoing(true)
            .setContentIntent(appOeffnen)
            .addAction(Notification.Action.Builder(null, "Jetzt wieder an", jetztAn).build())
            .build()
        runCatching { manager(ctx).notify(ID, n) } // ohne Benachrichtigungs-Erlaubnis einfach keine Anzeige
    }

    fun entfernen(ctx: Context) = manager(ctx).cancel(ID)

    private fun manager(ctx: Context) = ctx.getSystemService(NotificationManager::class.java)
}
