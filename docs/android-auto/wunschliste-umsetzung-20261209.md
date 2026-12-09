# Wunschliste: Stand und Umsetzung (09.12.2026)

Auftrag Daniel 09.12. („dann bau mal“ auf die Liste mit Optimierungspotenzial): die offenen Punkte der
AA-Wunschliste vom 02.12. umsetzen: 1 Benachrichtigungen, 2 Playlist, 5 System-Audiokanal, 6 Piep,
7 Tastatur bei angezogener Feststellbremse, 8 Tank/Reichweite, 12 Koppelnavigation. Bauen (SD/APK)
nur auf Daniels Anweisung; alles Neue kommt in den Dev-Kanal.

## Kurzfassung

| Nr. | Wunsch | Ergebnis | Wo |
|---|---|---|---|
| 1 | Benachrichtigungen als Text in der MFA | **gebaut** (App + HMI, keine RC) | aanotif, App 1.0.48 |
| 2 | Playlist in der MFA, Auswahl per Lenkrad | **gebaut** (App + HMI, keine RC) | aanotif + aacar.Menu, App 1.0.48 |
| 6 | Piep (InputFeedback) | **gebaut** als VW-Klickton bei jeder AA-Berührung | aatouch `beep=1` |
| 7 | Volle Tastatur bei Feststellbremse | **läuft schon** seit RC54 (vim=2: immer UNRESTRICTED) und RC41 (Feststellbremse ans Handy) | – |
| 8 | Tank und Reichweite | **läuft schon** seit RC41 (Reichweite); Füllstand liefert das Kombi nicht | – |
| 5 | System-Audiokanal | **gebaut** (F5 c): eigener SYSTEM_AUDIO-Sink, im Blob in AA-Musik/Ansage gemischt | RC63-AA7H `sysaudio=1` |
| 12 | Koppelnavigation | **gebaut als Test-RC** (F4 b): Lenkradwinkel + Fahrzeugtempo für vier Räder | RC63-AA7H `dr=1` |

Nachtrag 09.12. abends (Daniels Antworten F1 a, F3 a, F4 b, F5 c, F7 c): 5 und 12 sind in **RC63-AA7H** gebaut
(Doku `features/aa-rc/rc63-aa7h/README-DE.md` im ACP-Repo), F7 = App-Auswahl der Benachrichtigungs-Apps in
AppConnect+ 1.0.48. Keine AP-geschützte Datei. Berührte Pfade auf dem Radio: HMI-Erweiterung
(`mods/bin/hmi-ext`, Jar über `bundles.properties`), `mods/config/aanotif.cfg`, `aatouch.cfg`,
`aacar.cfg`, GEM-Menü `menu.sh`, RAM-Dateien unter `/ramdisk/sdmods/aaapp/`.

## 1 und 2: warum über die App und nicht über das AA-Protokoll

Die Roadmap (`aa6-roadmap-vollausbau.md`, Stufe 3) sah `NotificationEndpoint` und
`MediaBrowserEndpoint` aus `libautoreceiver` vor. Dagegen spricht:

- Aktuelle Android-Auto-Versionen bedienen `generic_notification_service` und
  `media_browser_service` nicht mehr; Benachrichtigungen zeichnet das Handy selbst ins Bild, die
  Warteschlange zeigt die eigene Medienansicht. Gleiches Muster wie Radio v1 (RC34) und cmedia (RC33):
  Kanal öffnet, Handy schweigt. Ein Endpunkt im Blob wäre Aufwand ohne Daten.
- AppConnect+ läuft während der Fahrt ohnehin und hat einen fertigen Weg ins RAM des Radios
  (RC43 `link_bin` über Tunnel oder WLAN direkt, `RadioFiles.write("ram/...")`).
- `NotificationListenerService` liefert jede Benachrichtigung, und derselbe Zugriff erlaubt
  `MediaSessionManager.getActiveSessions()` → `MediaController.getQueue()` und
  `transportControls.skipToQueueItem()` für die Playlist.

### Datenweg

```
Handy: NotifyListener ──> MfaBridge ──(RadioFiles.write, 1/s)──> /ramdisk/sdmods/aaapp/notif.txt
       MediaController.getQueue() ─────────────────────────────> /ramdisk/sdmods/aaapp/queue.txt
       skipToQueueItem(id) <──(RadioFiles.readText + remove)──── /ramdisk/sdmods/aaapp/play.txt
Radio: aanotif.Component (0,5 s) ──> aamedia.ClusterHook.notify (Popup Audio-Seite MFA)
                                 └─> aacar.Menu Listen @msg / @queue (Telefonmenü Kombi)
```

Formate (Quelle der Wahrheit: `features/aa-hmi-ext/src/aanotif/Store.java`):

- `notif.txt`: `n <seq> <alter_s>` + bis 10 Zeilen `<App>\t<Titel>\t<Text>`, neueste zuerst.
  `alter_s` = Sekunden seit der neuesten Benachrichtigung (Handy-Uhr). Älter als `max_age_s` (120)
  → nur Liste, kein Popup (z. B. Nachrichten, die vor dem Verbindungsaufbau kamen).
- `queue.txt`: `q <seq> <aktive id>\t<App>` + bis 20 Zeilen `<id>\t<Titel>\t<Interpret>`; Fenster
  um den aktiven Titel (aktiver Titel möglichst an Position 3).
- `play.txt`: `<ms> <id>`, vom Radio; eine Datei, die beim Verbindungsaufbau schon liegt, löscht die
  App nur (gleiches Muster wie `open.txt` der SOUND-Taste).

### Anzeige im Kombi

- **Popup:** `ClusterHook.notify` hat Vorrang vor der Fahrzeugwerte-Seite (`override`) und vor dem
  AA-Titel und wirkt bei jeder Audioquelle; Rückweg wie bei aacar über `CurrentStationInfo.process(-1)`.
  Zeile 1 Absender (mit `app=1` „App: Absender“), Zeilen 2–4 Text. Zeichen pro Zeile der analogen MFA
  sind weiter unbekannt; `width=0` lässt den Text ungebrochen in Zeile 2 (Kombi schneidet),
  `width=20/24` bricht an Wortgrenzen. Jede Zeile ≤ 70 Byte UTF-8 (BAPString).
- **Listen:** `aacar.Menu` kennt zwei dynamische Listen. Ein Eintrag `@msg Name` bzw. `@queue Name`
  in einer aacar-Liste öffnet sie. Inhalte werden ohne Platzhalter-Ersetzung gezeigt (eine Nachricht
  mit `{oil}` bleibt Text). Auswahl eines Titels → `aanotif.Component.play(idx)` → `play.txt`; die
  Liste bleibt offen, der spielende Titel trägt `> `. Wie bei der Werteliste beendet das Radio den
  Wählvorgang sofort mit HMI-Ereignis 163, das Kombi zeigt „Anruf fehlgeschlagen“, gewählt wird nie
  (Kennung `AACxy` ohne Ziffern, `PhoneServiceWrapper` schluckt sie). Leere Listen zeigen
  „Keine Nachrichten“ / „Keine Playlist“.
- Daniels Werteliste bleibt flach; die zwei neuen Einträge stehen am Ende von list1 und lassen sich
  einfach löschen (Frage F1).

### Filter in der App

Nicht gesendet werden: laufende (`FLAG_ONGOING_EVENT`, Vordergrunddienste), Gruppen-Zusammenfassungen,
Medien-Steuerungen (`EXTRA_MEDIA_SESSION`), Kategorien transport/navigation/service/progress/sys/
status/recommendation/location_sharing/stopwatch/workout, Pakete android, systemui, Android Auto
(gearhead), Play-Dienste, Play Store, die App selbst. Gesammelt wird nur während einer AA-Verbindung.
MessagingStyle: Text der letzten Nachricht statt „2 neue Nachrichten“. Gleicher Schlüssel mit gleichem
Text wird nicht erneut gesendet.

### Datenschutz

Texte stehen nur im RAM des Radios (`/ramdisk`, weg nach Neustart) und in der App. Das hmi-ext-Log
schreibt mit `log=1` nur App-Name und Länge, Texte nur mit `log=2`.

## 6: Piep

- `InputFeedback` (0x8004 auf dem Eingabekanal) schickt das Handy nicht: im `aatrace.log` vom
  09.12. 08:37 (2618 Zeilen) gehen auf ch 2 nur die 90 `InputReport` (0x8001) des Radios zum Handy,
  vom Handy kommt auf ch 2 nichts. (Die 422× `ch=1 type=8004` im Trace sind Media-ACKs des Videokanals,
  nicht InputFeedback.)
- Der VW-Klickton ist aus der HMI auslösbar: `ASLSoundServices.createBeep(int)` (öffentliche Klasse
  `de.vw.mib.asl.internal.sound.api.impl.ASLSoundServices`, parameterloser Konstruktor) erzeugt
  Ereignis `ASL_SOUND_CREATE_BEEP` = 4000038 mit int0 = Ton-ID; der Empfänger ist der Wave-Player
  `HsmSoundWaveplayerHandling` („received CreateBeep ToneId“). Ton 4 benutzt `SensorKeyToneManager`
  (VW-Sensortasten), Ton 0 `BeepPlayer.playErrorBeep()` (PTT).
- Umsetzung in aatouch: im vorhandenen passiven `postTouchEvent`-Interceptor bei Aktion 0
  (Finger aufsetzen) `createBeep(beep_tone)`, Mindestabstand `beep_ms` (80). Läuft im ASL-Thread
  des OEM-Aufrufs und reiht nur ein Ereignis ein. Schalter `beep=1` in aatouch.cfg, GEM „AA Touch“.

## 7: Tastatur bei Feststellbremse

Android Auto sperrt die Tastatur über `DrivingStatus` (Bit NO_KEYBOARD_INPUT), nicht über die
Feststellbremse. RC54 `vim=2` (Standard) meldet dem Handy immer UNRESTRICTED, Gang P und
angezogene Feststellbremse; dazu meldet RC41 `car=1` die echte Feststellbremse (carsens.log 09.12.:
`pbrake=1/0` wechselt). Die volle Tastatur ist also schon immer frei, auch in Fahrt. Eine Variante
„nur bei angezogener Feststellbremse“ wäre eine neue RC-Option (vim=4); nur auf Wunsch (Frage F3).

## 8: Tank und Reichweite

RC41 meldet `reportFuelData(level_present=0, range=<m>, low=range<60 km)`. `aacar.log` vom 09.12.:
`BCViewOptions tankLevel1=ViewOption(state: 0)` = Kombi liefert keinen Tankinhalt über DSI;
`currentRange1` wechselt zwischen state 0 und 2 (nur mit Zündung). Ein Füllstand in Prozent ist im
Radio nicht zu haben; die Reichweite geht ans Handy, sobald das Kombi sie liefert.

## 5: System-Audiokanal (zurückgestellt)

Protokollseitig ist ein dritter `AudioSink` (SYSTEM_AUDIO) machbar. Ohne ihn mischt das Handy seine
Systemtöne in den Medien- bzw. Ansagestrom, sie sind also schon hörbar. Ein eigener Kanal bräuchte
einen dritten Weg zum VW-Audio-Management (kein neuer AudioManager wegen AP-Schutz) oder das
Mischen in den Ansagestrom im Blob (Weg A der Roadmap) – viel Aufwand, kaum hörbarer Unterschied.

## 12: Koppelnavigation (zurückgestellt)

`reportDeadReckoningData` (Protokoll: `steering_angle_e1`, `wheel_speed_e3[]`) braucht Lenkwinkel und
Raddrehzahlen. Stand im Radio (aacar.log 09.12. 08:37): `espWheelVelocity*` hat ViewOption state 0
(nicht vorhanden, Werte 0.0); vorhanden sind `wheelAngle` (Quelle der dynamischen Rückfahrlinien) und
`vehicleSpeed` (DynamicVehicleInfoHighFrequent). Machbar wäre also eine Teil-Koppelnavigation:
Lenkwinkel plus Fahrzeuggeschwindigkeit als gleiche Drehzahl für alle vier Räder (aacar `feed` um
`steer_deg10`/`speed` erweitern, neuer Report im Blob, Sensortyp 14 in die Dienstliste = neue RC).
Ob Android Auto damit im Tunnel besser rechnet als mit Pixel-Gyro/Beschleunigung plus der seit RC38
gemeldeten GPS-Position, ist offen; der Gewinn ist vermutlich klein. Nur auf Wunsch (Frage F4).

## Tests

- Hosttests: `features/aa-hmi-ext/test/aanotif/run.sh` (Formate, Popup-Umbruch, UTF-8-Kürzung,
  dynamische Listen inkl. Auswahl/Zurück/leer), `test/aatouch` (beep), alle übrigen HMI-Tests grün.
- App: JVM-Test `NotifFormatTest` (Filter, Liste, Dateiformate, Fenster, play.txt). Prüfbau in
  GitHub Actions (Branch `app/wunschliste` → app-dev).
- Am Auto ungetestet. Prüfen: hmi-ext.log `notif #`/`queue #`, Popup in der MFA, Telefonmenü
  „Nachrichten“/„Playlist“, Titelwahl, Klickton bei AA-Berührung (aatouch.log `beeps=`).

## Nachtrag 09.12. abends: F4, F5, F7 umgesetzt

- **F4 b, RC63 `dr=`**: `SensorSource::reportDeadReckoningData` (lib v62 0x87c74, Prolog `e92d47f0 e24ddfae`),
  Sensortyp 14 im SDR mit `car=1`. Lenkradwinkel aus `/ramdisk/sdmods/rvc` (aacar `rvc=1`) als `steering_angle_e1`,
  `wheel_speed_e3` ×4 = Fahrzeugtempo des OEM-Tempoberichts (mm/s). Aufruf aus `gps_tick` im live/busy-Gate (RC44-Regel),
  `gps_rate`/s. Abo-Slot SensorSource +0x90. `dr=2` spiegelt das Vorzeichen. carsens.log `D`-Zeilen.
- **F5 c, RC63 `sysaudio=`**: dritter AudioSink mit OEM-Konstruktor 0x1217e8; Felder aus OEM-Init 0x1283d4
  (+0x14 Codec 1, +0x1c max. unbestätigt 4, +0x48 StreamType 2, +0x30/+0x34 shared_ptr Callbacks), PLT 0x104b54
  addSupportedConfiguration(16000,16,1), PLT 0x104df4 registerService, PLT 0x1048cc ackFrames. Callback-Slots aus lib
  0x6dc34..0x6dcfc (+0xc Daten, +0x10 Codec-Config, +0x14 Setup, +0x18 Start, +0x1c Stop). Mischen in place vor
  `rx_media_data` (0x1276fc, 16k→48k Stereo) bzw. `rx_guid_data` (0x128b84). Ohne laufendes AA-Audio wird verworfen.
  Grund: kein dritter VW-Audioweg, `/extbin/apps/bin/AudioManager` ist AP-geschützt. sysaudio.log.
- **F7 c**: AppConnect+ 1.0.48 Werkzeuge → Benachrichtigungen: Vorauswahl Messenger/SMS/Telefon, Schalter „Alle Apps“,
  Auswahldialog startbarer Apps (`Prefs.notifApps`, `NotifFormat.allowed`).
- Emulator: emu_rc63 35 Checks + Regression (emu_radio 597, emu_rc41 165, emu_gps 69 u. a.) grün; am Radio ungetestet.
- Test am Radio: gps.log `P type=14`, carsens.log `D`, Lenkwinkel-Vorzeichen (Linkskurve positiv), sysaudio.log `O setup/start`, `S mixm=`.
