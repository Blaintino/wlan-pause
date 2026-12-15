package de.blaintino.wlanpause

import org.junit.Assert.assertEquals
import org.junit.Test

class RestzeitTest {
    @Test fun volleFuenfMinuten() = assertEquals("5:00", restzeitText(WlanPause.DAUER_MS))
    @Test fun angefangeneSekundeZaehltVoll() = assertEquals("4:07", restzeitText(246_001))
    @Test fun nullUndNegativ() {
        assertEquals("0:00", restzeitText(0))
        assertEquals("0:00", restzeitText(-5_000))
    }
}
