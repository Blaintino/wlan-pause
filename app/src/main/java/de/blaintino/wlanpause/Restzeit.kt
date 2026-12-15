package de.blaintino.wlanpause

import java.util.Locale

/** "4:07" für 4 Minuten 7 Sekunden; angefangene Sekunden zählen voll. */
fun restzeitText(restMs: Long): String {
    val sekunden = ((restMs.coerceAtLeast(0L) + 999L) / 1000L)
    return String.format(Locale.ROOT, "%d:%02d", sekunden / 60, sekunden % 60)
}
