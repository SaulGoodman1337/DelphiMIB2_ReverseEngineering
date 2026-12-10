# AA-App per Radiotaste öffnen ohne vorherigen Handstart (Autostart)

Stand 10.12.2026. Auftrag Daniel (10.12. 10:29): „Einmal pro Fahrt die App im AA-Launcher öffnen, danach
funktionieren die Tasten — inakzeptabel. Find einen Weg, das automatisch zu machen“ und „mit Phone
funktioniert das doch auch?“. Umgesetzt in ACP: aakeys v4.5 (`features/aa-hmi-ext/src/aakeys/Launch.java`),
aaapp v9 (Befehl `sess`), App 1.0.52 (`car/CarOpen.kt`). Nicht gebaut, nicht am Auto getestet.

## 1. Befund: warum die Taste ohne Sitzung nur eine Benachrichtigung bringt

- Logs 10.12. 09:06: CAR (13:6) und SETUP (13:7) kommen an, aakeys schreibt `open.txt`, die App liest die
  Anfrage, hat aber keine Car-App-Sitzung → nur Heads-up-Benachrichtigung.
- Car App Library (androidx.car.app): Eine App bringt ihren Bildschirm nur mit `CarContext.startCarApp(Intent)`
  nach vorne. Einen `CarContext` gibt es nur innerhalb einer `Session`, und die legt der Host (Gearhead) nur an,
  wenn der Nutzer die App im AA-Launcher startet oder eine `CarAppExtender`-Benachrichtigung antippt
  (`CarPendingIntent.getCarApp` → Broadcast → der Host liefert dabei einen `IStartCarApp`-Binder mit). Eine
  Schnittstelle vom Handy aus („starte App X im Auto“) gibt es in der Bibliothek nicht.
- PHONE geht, weil aakeys `postButtonEvent(KEYCODE_CALL 5)` schickt und Gearhead diesen Code auf seine eigene
  Telefon-App abbildet. Für Fremd-Apps gibt es keinen Tastencode: MEDIA öffnet die zuletzt genutzte Medien-App,
  NAVIGATION (65538) die Standard-Navi (Google Maps), SEARCH den Assistenten. Ein Missbrauch als Navi-/Medien-App
  würde Maps bzw. Spotify verdrängen und scheidet aus.
- Bisher zählte nur eine Sitzung von `FahrzeugService` (AppConnect+); ein Start von „Fahrzeug-Einstellungen“ oder
  „Cockpit“ setzte `CarOpen.carContext` nicht. Behoben (alle drei Dienste zählen).
- Gearhead-Code (base.apk) liegt noch nicht vor (Aufgabe für Daniel: `adb pull`); der Befund stützt sich auf die
  öffentliche androidx-Quelle und das gemessene Verhalten.

## 2. Weg: das Radio tippt selbst

Das Radio ist die Head-Unit und liefert jeden Touch ans Handy. OEM-Pfad (Dekompilat
`research/aa-autostart/dekompilat/GestureHandler.java`, MIBHMI.jar P0879D, sha256 fd630fee377c19ac…):
`GestureHandler.handleGesturePressed/Release` → `DSIAndroidAuto2.postTouchEvent(1, TouchEvent[]{x,y,0}, action, 0)`
mit action 0 = Down, 1 = Up, Koordinaten in Bildschirmpixeln (800x480). Weiter wie in
`docs/android-auto/touch-latenz-aa.md` Schritt 7–8 (AndroidAutoServices → AndroidAuto `reportTouch`).
Dienstaufrufe gehören in den ASL-Thread (`DSIProxyTarget.handlerInvoke` meldet sonst „wrong thread“, läuft aber
weiter; Auszug `DSIProxyTarget-handlerInvoke.java`) → aakeys ruft über `getASLThreadSwitch().enqueue`.

Ablauf (aakeys v4.5, `Launch.request`), nur bei CAR/SETUP/SOUND (Aktionen setup, radiosetup, sound):
1. App-Sitzungsstand: die App meldet über aaapp v9 `sess 1 <launcher|intent> <setup|acp|dash>` bzw. `sess 0`.
   Bei `sess 1` nichts tun (startCarApp reicht). Bei 0 oder unbekannt (−1: neue AA-Verbindung, altes App) weiter.
2. Kein Anruf, Positionen bekannt, höchstens alle 4 s.
3. AA-Bild holen (wie bisher), warten `launch_wait` (900 ms, +1200 ms wenn AA nicht im Bild war).
4. Tipp Launcher-Knopf (Down, 80 ms, Up), warten `launch_wait`, Tipp App-Symbol.
5. AA startet die Sitzung, die App (`CarOpen.started`) meldet `sess 1 launcher …` und öffnet die wartende Seite
   per `startCarApp` (Wartezeit bis 7 s, danach Benachrichtigung wie bisher).
6. Kommt 4 s nach dem Tipp keine Sitzung, Logzeile „keine Sitzung 4 s nach dem Tipp“.

## 3. Positionen lernen

Launcher-Layout hängt von Handy/App-Anzahl/Reihenfolge ab, daher keine festen Werte. aakeys hört passiv auf
`postTouchEvent` (Service-Interceptor, ändert nichts) und merkt sich die letzten vier Touch-Downs des Fahrers
(eigene Tipps ausgenommen). Startet der Fahrer die App von Hand aus dem Launcher (Session ohne Seiten-Extra →
`launcher`), sind die zwei letzten Downs (höchstens 12 s alt, ≥ 30 px auseinander) Launcher-Knopf und Symbol.
Gespeichert in `mods/config/aakeys-launch.txt` (`btn=`, `setup=`, `acp=`). `aakeys.cfg` kann sie festlegen
(`launch_btn`, `launch_setup`, `launch_acp`) und alles abschalten (`launch=0`). Cockpit-Starts (`dash`) lernen nicht.
Fehlt das Symbol der gewünschten App, wird das der anderen getippt; die App leitet per startCarApp weiter.

## 4. Grenzen und Risiken

- Ändert sich die Launcher-Reihenfolge, trifft der Tipp etwas anderes (eine andere App startet). Einmal von Hand
  öffnen lernt neu. Empfehlung: „Fahrzeug-Einstellungen“ und „AppConnect+“ im AA-Launcher fest nach vorne sortieren
  (AA-Einstellungen → Launcher anpassen).
- Hat AA gerade ein Overlay (Heads-up, Sprachassistent), kann der erste Tipp darauf landen.
- Der Launcher-Knopf muss in der AA-Leiste sichtbar sein (Coolwalk-Leiste immer sichtbar außer im Vollbild einer App).
- Ob AA ein 80-ms-Down/Up als Klick nimmt, ist nicht gemessen (echte Taps 60–150 ms, `aatouch.log` P-Zeilen).

## 5. Test (Daniel)

1. Dev-SD mit HMI-Jar aakeys v4.5 + App 1.0.52.
2. Einmal „Fahrzeug-Einstellungen“ und einmal „AppConnect+“ von Hand im AA-Launcher öffnen (aakeys.log:
   `launch: gelernt btn=… setup=…`).
3. AA neu verbinden (Handy ab/an), ohne die App zu öffnen CAR drücken → App soll nach ~2–3 s auf der Startseite
   sein; SETUP → Radio-Einstellungen; SOUND → Sound-Seite.
4. Logs: aakeys.log `launch:`, Handy-Log „AA: … Autostart“.
