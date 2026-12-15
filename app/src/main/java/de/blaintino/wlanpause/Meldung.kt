package de.blaintino.wlanpause

/** Was der Auslöser-Bildschirm gerade anzeigt. */
enum class Meldung(val text: String, val anzeigeMs: Long) {
    WARTEN("WLAN-Pause wird gestartet …", 0),
    AUS("WLAN aus – in 5 Minuten wieder an", 1500),
    NOCH_AN("WLAN ist noch an.\nIst die Samsung-Routine eingerichtet?", 3500),
}

/** Wie lange der Auslöser höchstens darauf wartet, dass die Routine WLAN ausschaltet. */
const val WARTEZEIT_MS = 4000L

/**
 * Ergebnis nach dem Warten: aus, sobald WLAN aus ist; nach Ablauf der
 * Wartezeit "noch an"; sonst weiter warten.
 */
fun meldungFuer(wlanAn: Boolean, gewartetMs: Long): Meldung = when {
    !wlanAn -> Meldung.AUS
    gewartetMs >= WARTEZEIT_MS -> Meldung.NOCH_AN
    else -> Meldung.WARTEN
}
