# WLAN-Pause – Hinweise für Claude Code

Android-App (Kotlin, Jetpack Compose) mit einer Schnelleinstellungs-Kachel, die WLAN für 5 Minuten
ausschaltet. Privater Gebrauch auf dem Samsung Galaxy S26 Ultra, Installation per Obtainium (öffentliches
Repo, Releases `v<N>`). Oberfläche, Texte, Commits und Doku auf Deutsch. Einrichtung und Aufbau: `README.md`.

- **Die App schaltet WLAN nicht selbst.** Sie ist nur der Auslöser für eine Samsung-Routine
  („Wenn App geöffnet wird“ → WLAN aus, 5 Min warten, WLAN an). Entscheidung des Nutzers am 2026-12-15,
  nachdem die `targetSdk 28`-Variante mit `setWifiEnabled()` (bis v4) von Play Protect wegen veralteter
  Android-Version blockiert wurde. Nicht zu `targetSdk 28` zurückkehren. Alternative, falls die Routine
  nicht zuverlässig ist: Shizuku (`svc wifi disable/enable`).
- `AusloeserActivity` muss das Launcher-Symbol bleiben (Samsungs App-Auswahl für Routinen zeigt nur startbare
  Apps) und kurz sichtbar sein, damit Samsung das Öffnen erkennt.
- `targetSdk` 37, `minSdk` 34 (`startActivityAndCollapse(PendingIntent)`).
- Emulator-Test (2026-12-15, API 37): Kachel → Auslöser → Meldung → schließt sich. Die Routine selbst gibt es
  nur auf dem Samsung; dort noch nicht bestätigt. Nach Neuinstallation einer bereits eingebundenen Kachel
  hängt sie im Emulator auf „nicht verfügbar“: Kachel per `cmd statusbar remove-tile`/`add-tile` neu
  einbinden. Klicks per `cmd statusbar click-tile` nur bei eingeschaltetem Bildschirm.
- Toolchain wie `android-vorlage`: Gradle 9.8, AGP 9.4 mit eingebautem Kotlin, Versionen in
  `gradle/libs.versions.toml`, JDK 21 (lokal: Android-Studio-JBR als `JAVA_HOME`).
  Befehle: `./gradlew testDebugUnitTest lintDebug assembleDebug`.
- `.github/workflows/build-apk.yml`: signierte Release-APK aus den Repo-Secrets (gleicher Keystore wie
  Quälgeist/Chip/Launcher), nur auf `main` mit Secrets ein Release `v<run_number>`. Nie auf Debug-Signatur
  umstellen, Keystore nie einchecken oder neu erzeugen.
