package de.blaintino.wlanpause

import android.app.StatusBarManager
import android.content.ComponentName
import android.graphics.drawable.Icon
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.blaintino.wlanpause.ui.theme.WlanPauseTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Kanal hier anlegen: Android 13+ fragt dann (bei targetSdk 28 automatisch)
        // nach der Benachrichtigungs-Erlaubnis – aus der Kachel heraus ginge das nicht.
        Benachrichtigung.kanalAnlegen(this)
        enableEdgeToEdge()
        setContent {
            WlanPauseTheme {
                Startseite(kachelHinzufuegen = ::kachelHinzufuegen)
            }
        }
    }

    private fun kachelHinzufuegen() {
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, WlanPauseKachel::class.java),
            "WLAN-Pause",
            Icon.createWithResource(this, R.drawable.ic_wlan_pause),
            mainExecutor,
        ) { }
    }
}

@Composable
fun Startseite(kachelHinzufuegen: () -> Unit) {
    val ctx = LocalContext.current
    var ende by remember { mutableStateOf(WlanPause.endeOderNull(ctx)) }
    var jetzt by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var fehler by remember { mutableStateOf(false) }

    // Jede Sekunde neu lesen: Kachel/Benachrichtigung/Alarm ändern den Stand von außen.
    LaunchedEffect(Unit) {
        while (true) {
            jetzt = System.currentTimeMillis()
            ende = WlanPause.endeOderNull(ctx)
            delay(1000)
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("WLAN-Pause", style = MaterialTheme.typography.headlineMedium)
            val e = ende
            if (e != null) {
                Text("WLAN wieder an in", style = MaterialTheme.typography.bodyLarge)
                Text(restzeitText(e - jetzt), style = MaterialTheme.typography.displayMedium)
                Button(onClick = { WlanPause.beenden(ctx); ende = null }) { Text("Jetzt wieder an") }
            } else {
                Button(onClick = {
                    fehler = !WlanPause.starten(ctx)
                    ende = WlanPause.endeOderNull(ctx)
                }) { Text("WLAN 5 Min pausieren") }
            }
            if (fehler) {
                Text(
                    "Android hat das Ausschalten verweigert.",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }
            OutlinedButton(onClick = kachelHinzufuegen) { Text("Kachel zu den Schnelleinstellungen") }
            Text(
                "Version ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
