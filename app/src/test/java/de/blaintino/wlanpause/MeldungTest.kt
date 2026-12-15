package de.blaintino.wlanpause

import org.junit.Assert.assertEquals
import org.junit.Test

class MeldungTest {
    @Test fun wlanAusIstSofortErfolg() = assertEquals(Meldung.AUS, meldungFuer(wlanAn = false, gewartetMs = 0))
    @Test fun wlanAnWartetZunaechst() = assertEquals(Meldung.WARTEN, meldungFuer(wlanAn = true, gewartetMs = 1000))
    @Test fun wlanNachWartezeitNochAn() = assertEquals(Meldung.NOCH_AN, meldungFuer(wlanAn = true, gewartetMs = WARTEZEIT_MS))
}
