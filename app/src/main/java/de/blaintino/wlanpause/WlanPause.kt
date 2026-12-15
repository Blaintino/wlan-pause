package de.blaintino.wlanpause

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.service.quicksettings.TileService
import android.util.Log
import androidx.core.content.edit

/**
 * Kernlogik: WLAN aus, nach [DAUER_MS] per Alarm wieder an.
 *
 * Das Ende der Pause steht in den SharedPreferences, damit Kachel, App,
 * Benachrichtigung und Neustart-Receiver denselben Stand sehen.
 */
object WlanPause {
    const val DAUER_MS = 5 * 60 * 1000L
    private const val TAG = "WlanPause"
    private const val PREFS = "wlan_pause"
    private const val KEY_ENDE = "ende"

    /** Zeitpunkt (ms seit Epoch), zu dem WLAN wieder angeht, oder null ohne laufende Pause. */
    fun endeOderNull(ctx: Context): Long? =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_ENDE, 0L).takeIf { it > 0L }

    /** Startet die Pause. Liefert false, wenn Android das Ausschalten verweigert. */
    fun starten(ctx: Context): Boolean {
        if (!wlanSchalten(ctx, an = false)) return false
        val ende = System.currentTimeMillis() + DAUER_MS
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putLong(KEY_ENDE, ende) }
        alarmPlanen(ctx, ende)
        Benachrichtigung.zeigen(ctx, ende)
        kachelAktualisieren(ctx)
        return true
    }

    /** Beendet die Pause (vorzeitig oder durch den Alarm) und schaltet WLAN wieder ein. */
    fun beenden(ctx: Context) {
        alarmManager(ctx).cancel(alarmIntent(ctx))
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { remove(KEY_ENDE) }
        // Beim Einschalten verbindet sich Android von selbst wieder mit dem
        // gespeicherten Netz, mit dem das Handy zuletzt verbunden war.
        if (!wlanSchalten(ctx, an = true)) Log.w(TAG, "WLAN konnte nicht wieder eingeschaltet werden")
        Benachrichtigung.entfernen(ctx)
        kachelAktualisieren(ctx)
    }

    /** Nach Neustart/Update: Alarme gehen dabei verloren, also neu planen bzw. nachholen. */
    fun wiederherstellen(ctx: Context) {
        val ende = endeOderNull(ctx) ?: return
        if (ende <= System.currentTimeMillis()) {
            beenden(ctx)
        } else {
            alarmPlanen(ctx, ende)
            Benachrichtigung.zeigen(ctx, ende)
        }
    }

    fun wlanIstAn(ctx: Context): Boolean = wifiManager(ctx).isWifiEnabled

    @Suppress("DEPRECATION") // Funktioniert nur dank targetSdk 28, s. app/build.gradle.kts.
    private fun wlanSchalten(ctx: Context, an: Boolean): Boolean =
        runCatching { wifiManager(ctx).setWifiEnabled(an) }
            .onFailure { Log.e(TAG, "setWifiEnabled($an) fehlgeschlagen", it) }
            .getOrDefault(false)

    private fun alarmPlanen(ctx: Context, ende: Long) {
        // Exakt und auch im Doze-Modus – sonst könnte das Wiedereinschalten
        // bei ruhendem Handy deutlich später als nach 5 Minuten passieren.
        // (Bei targetSdk < 31 braucht das keine Sonderberechtigung.)
        alarmManager(ctx).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ende, alarmIntent(ctx))
    }

    private fun alarmIntent(ctx: Context): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, 0, Intent(ctx, PauseEndeReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun kachelAktualisieren(ctx: Context) {
        TileService.requestListeningState(ctx, ComponentName(ctx, WlanPauseKachel::class.java))
    }

    private fun wifiManager(ctx: Context) =
        ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    private fun alarmManager(ctx: Context) = ctx.getSystemService(AlarmManager::class.java)
}
