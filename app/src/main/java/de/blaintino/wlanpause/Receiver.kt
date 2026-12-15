package de.blaintino.wlanpause

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Vom Alarm nach Ablauf der Pause ausgelöst – und von „Jetzt wieder an“ in der Benachrichtigung. */
class PauseEndeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        WlanPause.beenden(context)
    }
}

/** Nach Neustart oder App-Update laufende Pause fortsetzen bzw. WLAN wieder einschalten. */
class NeustartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            WlanPause.wiederherstellen(context)
        }
    }
}
