# WLAN-Pause

Android-App mit einer **Kachel für die Schnelleinstellungen**: Ein Tipp
schaltet das WLAN für **5 Minuten** aus, danach geht es automatisch wieder
an und das Handy verbindet sich von selbst mit dem gespeicherten Netz.
Erneutes Tippen während der Pause bricht sie ab und schaltet WLAN sofort
wieder ein.

Gerüst aus der `android-vorlage` im Monorepo „Claude Code Projekte“.
Nur für den Eigengebrauch (kein Play Store, Installation per APK).

## Installation per Obtainium

Das Repo ist öffentlich, Obtainium braucht also kein Token. In Obtainium
die App mit der Repo-URL `https://github.com/Blaintino/wlan-pause` hinzufügen.
Ein Filter ist nicht nötig, denn das Repo enthält nur diese App
(Releases `v<Nummer>`).

## Bedienung

1. App einmal öffnen → Benachrichtigungen erlauben (für den Countdown).
2. „Kachel zu den Schnelleinstellungen“ tippen → Android fragt, ob die
   Kachel hinzugefügt werden soll. (Alternativ: Schnelleinstellungen →
   Bearbeiten → Kachel „WLAN-Pause“ hineinziehen.)
3. Kachel tippen: WLAN aus, Kachel leuchtet und zeigt „an um HH:MM“.
   Eine Benachrichtigung zählt herunter und hat einen „Jetzt wieder an“-Knopf.

## Warum `targetSdk = 28`?

Seit Android 10 ignoriert `WifiManager.setWifiEnabled()` Apps, die für
Android 10 oder neuer gebaut sind (`targetSdk` ≥ 29) – normale Apps
dürfen WLAN dann nicht mehr schalten, nur noch das Einstellungs-Panel
öffnen. Für Apps mit `targetSdk` 28 funktioniert es weiterhin. Kompiliert
wird trotzdem gegen API 37, `minSdk` ist 33 (nur fürs eigene S26 Ultra).

Getestet am 2026-12-15 im Emulator mit Android 17 (API 37): Kachel →
WLAN aus, nach exakt 5 Minuten wieder an und mit dem Netz verbunden.
Auf dem Samsung selbst noch nicht getestet. Sollte One UI das blockieren,
zeigt die Kachel einen Hinweis und öffnet das WLAN-Panel; Plan B wäre
dann Shizuku (`svc wifi disable/enable` mit ADB-Rechten).

Nachteil von targetSdk 28: Android zeigt beim Installieren evtl. eine
Warnung, die App sei „für eine ältere Android-Version entwickelt“ – das
ist hier gewollt und kann bestätigt werden.

## Technik

- `WlanPauseKachel` (TileService): Tippen startet/beendet die Pause.
- `WlanPause`: schaltet WLAN, merkt sich das Ende in den SharedPreferences
  und plant einen exakten Alarm (`setExactAndAllowWhileIdle`, greift auch
  im Doze-Modus).
- `PauseEndeReceiver`: Alarm bzw. „Jetzt wieder an“ → WLAN an.
- `NeustartReceiver`: Nach Neustart/Update wird eine laufende Pause neu
  geplant oder, falls schon vorbei, WLAN sofort wieder eingeschaltet.

## Bauen

```bash
./gradlew testDebugUnitTest assembleDebug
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
