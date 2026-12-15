# WLAN-Pause – Hinweise für Claude Code

Android-App (Kotlin, Jetpack Compose) mit einer Schnelleinstellungs-Kachel, die WLAN für
5 Minuten ausschaltet und per exaktem Alarm wieder einschaltet. Privater Gebrauch auf dem
Samsung Galaxy S26 Ultra, Installation per Obtainium. Oberfläche, Texte, Commits und Doku auf Deutsch.
Funktionen und Aufbau: `README.md`.

- **`targetSdk = 28` ist Absicht**: Ab targetSdk 29 ignoriert Android `WifiManager.setWifiEnabled()`.
  Nicht „modernisieren“. `compileSdk` 37, `minSdk` 33. Lint-Checks `ExpiredTargetSdkVersion`/`OldTargetApi`
  sind deshalb abgeschaltet.
- Am 2026-12-15 im Emulator mit Android 17 (API 37) geprüft (Kachel → WLAN aus → nach 5 Min an und
  verbunden). Auf dem Handy noch nicht bestätigt. Prüfen mit `adb shell cmd statusbar click-tile
  de.blaintino.wlanpause.debug/de.blaintino.wlanpause.WlanPauseKachel`, dabei muss der Bildschirm an sein.
- Toolchain wie `android-vorlage`: Gradle 9.8, AGP 9.4 mit eingebautem Kotlin, Versionen in
  `gradle/libs.versions.toml`, JDK 21 (lokal: Android-Studio-JBR als `JAVA_HOME`).
  Befehle: `./gradlew testDebugUnitTest lintDebug assembleDebug`.
- `.github/workflows/build-apk.yml`: signierte Release-APK aus den Repo-Secrets (gleicher Keystore wie
  Quälgeist/Chip/Launcher), nur auf `main` mit Secrets ein Release `v<run_number>`. Nie auf Debug-Signatur
  umstellen, Keystore nie einchecken oder neu erzeugen.
