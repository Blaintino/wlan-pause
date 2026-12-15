package de.blaintino.wlanpause

import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.net.wifi.WifiManager
import android.os.Bundle
import android.app.StatusBarManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import de.blaintino.wlanpause.ui.theme.WlanPauseTheme
import kotlinx.coroutines.delay

/**
 * Auslöser für die Samsung-Routine "Wenn WLAN-Pause geöffnet wird".
 *
 * Die App schaltet WLAN nicht selbst. Sie ist nur kurz im Vordergrund, damit
 * die Routine anspringt, meldet, ob WLAN danach aus ist, und schließt sich.
 */
class AusloeserActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val ersterStart = getSharedPreferences("einstellungen", MODE_PRIVATE).getBoolean("erster_start", true)

        setContent {
            WlanPauseTheme {
                var meldung by remember { mutableStateOf(Meldung.WARTEN) }
                LaunchedEffect(Unit) {
                    val start = System.currentTimeMillis()
                    while (meldung == Meldung.WARTEN) {
                        delay(200)
                        meldung = meldungFuer(wifi.isWifiEnabled, System.currentTimeMillis() - start)
                    }
                    delay(meldung.anzeigeMs)
                    if (ersterStart) kachelAnbieten() else finish()
                }
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Card {
                        Text(
                            meldung.text,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }

    /** Beim ersten Öffnen einmal anbieten, die Kachel in die Schnelleinstellungen zu legen. */
    private fun kachelAnbieten() {
        getSharedPreferences("einstellungen", MODE_PRIVATE).edit { putBoolean("erster_start", false) }
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, WlanPauseKachel::class.java),
            "WLAN-Pause",
            Icon.createWithResource(this, R.drawable.ic_wlan_pause),
            mainExecutor,
        ) { finish() }
    }
}
