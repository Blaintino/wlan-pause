# WLAN-Pause

Kachel für die Schnelleinstellungen, die das WLAN für **5 Minuten**
ausschaltet und danach wieder einschaltet.

Das Schalten selbst übernimmt eine **Samsung-Routine** („Modi und
Routinen“). Normale Apps dürfen WLAN seit Android 10 nicht mehr
schalten. Die App ist nur der Auslöser: Ein Tipp auf die Kachel öffnet
sie kurz, die Routine springt an („Wenn App geöffnet wird“), die App
meldet „WLAN aus – in 5 Minuten wieder an“ und schließt sich wieder.

Nur für den Eigengebrauch (Samsung Galaxy S26 Ultra, kein Play Store).

## Einrichtung

1. **App installieren** per Obtainium: Repo-URL
   `https://github.com/Blaintino/wlan-pause`, kein Token und kein Filter
   nötig (öffentliches Repo, Releases `v<Nummer>`).
2. **Routine anlegen**: Einstellungen → Modi und Routinen → Routinen → +
   - **Wenn:** „App geöffnet“ → *WLAN-Pause*
   - **Dann:** WLAN → Aus, dann Warten → 5 Minuten, dann WLAN → An
   - Beim Speichern bzw. in den Routinen-Optionen das automatische
     **Zurücksetzen beim Beenden ausschalten**. Sonst schaltet Samsung
     WLAN sofort wieder ein, sobald sich die App schließt.
3. **App einmal öffnen** (Symbol „WLAN-Pause“). Sie bietet dann an, die
   Kachel in die Schnelleinstellungen zu legen. Alternativ:
   Schnelleinstellungen → Bearbeiten → Kachel „WLAN-Pause“ hinzufügen.

Danach genügt ein Tipp auf die Kachel. Meldet die App „WLAN ist noch an“,
hat die Routine nicht ausgelöst: Routine und Bedingung prüfen.

Auch das App-Symbol auf dem Startbildschirm löst die Pause aus, denn das
Öffnen der App ist genau die Bedingung der Routine.

## Technik

- `WlanPauseKachel` (TileService): Tippen öffnet `AusloeserActivity`, die
  Kachel zeigt „WLAN aus“, solange WLAN aus ist.
- `AusloeserActivity`: durchsichtiger Bildschirm mit einer kleinen Karte.
  Sie wartet bis zu 4 s darauf, dass WLAN ausgeht (nur Lesen, Berechtigung
  `ACCESS_WIFI_STATE`), zeigt das Ergebnis und schließt sich. Beim ersten
  Start fragt sie per `requestAddTileService`, ob die Kachel hinzugefügt
  werden soll.
- `Meldung.kt`: welche Meldung wann, mit Unit-Test.
- `targetSdk` 37, `minSdk` 34. Keine Play-Protect-Warnung mehr.

Getestet am 2026-12-15 im Emulator (Android 17): Kachel öffnet den
Auslöser, Meldung bei WLAN aus bzw. noch an, Schließen. Die
Samsung-Routine selbst gibt es im Emulator nicht. Ob sie die 5 Minuten
zuverlässig durchläuft, auch nachdem die App wieder zu ist, zeigt erst
der Test am Handy.

Frühere Version (bis v4): Die App schaltete WLAN selbst, mit
`targetSdk 28` über `WifiManager.setWifiEnabled()`. Play Protect hat sie
deshalb wegen veralteter Android-Version blockiert.

## Bauen

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew installDebug        # aufs per USB verbundene Handy
```

## Automatischer Build

`.github/workflows/build-apk.yml` läuft bei jedem Push auf `main` und
`claude/**`: Unit-Tests und Lint, dann eine signierte Release-APK aus den
Repo-Secrets `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`,
`ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` (gleicher Schlüssel wie bei
den anderen eigenen Apps). Nur auf `main` entsteht zusätzlich ein GitHub
Release `v<run_number>`. Ohne Secrets wird nur eine Debug-APK gebaut, mit
Warnung.
