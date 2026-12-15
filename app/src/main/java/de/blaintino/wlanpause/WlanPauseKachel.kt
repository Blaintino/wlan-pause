package de.blaintino.wlanpause

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import java.text.DateFormat
import java.util.Date

/** Kachel in den Schnelleinstellungen: Tippen = 5 Min WLAN-Pause bzw. Pause abbrechen. */
class WlanPauseKachel : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        aktualisieren()
    }

    override fun onClick() {
        super.onClick()
        if (WlanPause.endeOderNull(this) != null) {
            WlanPause.beenden(this)
        } else if (!WlanPause.starten(this)) {
            Toast.makeText(this, "Android lässt die App das WLAN nicht ausschalten.", Toast.LENGTH_LONG).show()
            wlanEinstellungenOeffnen()
        }
        aktualisieren()
    }

    private fun aktualisieren() {
        val tile = qsTile ?: return
        val ende = WlanPause.endeOderNull(this)
        tile.label = "WLAN-Pause"
        if (ende != null) {
            tile.state = Tile.STATE_ACTIVE
            tile.subtitle = "an um " + DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(ende))
        } else {
            tile.state = Tile.STATE_INACTIVE
            tile.subtitle = "5 Min"
        }
        tile.updateTile()
    }

    private fun wlanEinstellungenOeffnen() {
        val intent = Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(
                PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE),
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
