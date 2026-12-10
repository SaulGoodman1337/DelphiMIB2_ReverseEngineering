# SD-Einstellungen: Aufräumen, App-Seite und Livelog (10.12.2026)

Auftrag Daniel (09./10.12.2026): „Anständiges Setting-Tab für das SD-Image. Vollkommen neu aufarbeiten,
alles durchgehen und rauswerfen, was wir nicht mehr benutzen. Livelog auch einbauen.“ Dazu: „Schön
gestalten“ und „Anzeige, wenn ein Wert erfolgreich geschrieben wurde, gilt für alle Settings am Radio
sowie SD-Image“.

Code: ACP-Repo, Branch `app/sd-einstellungen` → main. Dateien:

| Teil | Datei |
|---|---|
| Einstellungskatalog (Gruppen, Schlüssel, Beschreibung, Wirkzeitpunkt) | `app/android/app/src/main/java/de/mib2mods/aafahrzeug/data/SdModel.kt` |
| cfg-Zeilen lesen/setzen (gleiche Semantik wie `menu.sh cfg_edit`) | `data/SdCfg.kt` |
| Laden, Schreiben mit Rücklesen, Varianten, Schalter, Neustart | `data/SdSettings.kt` |
| Seite „SD-Einstellungen“ | `ui/SdTab.kt` (`fun SdTab()`) |
| Livelog-Kern (Offset-Lesen, Zeilen, Module, HMI-Komponenten) | `data/LiveLogCore.kt` |
| Livelog-Seite | `ui/LiveLog.kt` (`fun LiveLogPage()`) |
| Dateigröße und Lesen ab Offset über das bestehende Dateiprotokoll | `RadioFiles.java` (`readAt`, `size`) |
| Tests | `app/src/test/.../SdSettingsTest.kt` (JVM), `hosttest/RadioFilesTest.java` |

Eingehängt werden die beiden Seiten vom Navigations-Thread („Werkzeuge-Tab neu ordnen“) als Vollseiten im
Tools-Bereich (`ToolPage.full`), die alten Editoren CfgSection/SwitchSection entfallen dort.

## 1. Bestand (vor dem Aufräumen)

Quellen, die Einstellungen lesen: AA-Blob RC64-AA7I (`features/aa-rc/rc64-aa7i/cfg.c`, Schlüsselliste
Zeile 103/104, Kopie im RAM über `cfg2ram.awk`, gelesen beim Prozessstart von AndroidAuto), die
HMI-Komponenten (je `Config.java`, lesen ihre cfg alle 10 s neu), `rvcdyn` (beim Dienststart), CarPlay
(`cp.cfg` beim CP-Start), `boot.sh`/`delphi.sh` (Schalterdateien in `mods/config/schalter`) und das GEM-Menü
`mods/bin/menu/menu.sh`.

## 2. Entfernt, mit Begründung

| Was | Begründung (Beleg) |
|---|---|
| aa.cfg `resolution=800x480` | Wert = Panelauflösung und eingebauter Standard des Parsers; die Zeile änderte nichts. Andere Auflösungen sind nie gelaufen (Panel 800×480). |
| aa.cfg `afocus=0` | 0 = Standard im Parser. afocus=2 hat am 01.12. den Absturz 19:04 verursacht (Backlog A); die App bietet den Schlüssel deshalb nicht mehr an. |
| aa.cfg `pace=0`, `par=0`, `phone_gps=0` | Jeweils = Standard (pace seit RC50 aus, par seit 05.12. aus, phone_gps nie benutzt). Der Parser kennt die Schlüssel weiter; ohne Zeile gilt 0. |
| aa.cfg `profile_log`, `navtrace_log`, `phonetrace_log`, `media_log` | Dateinamen gleich den eingebauten Standardnamen. |
| aa.cfg Kommentarblöcke (doppelte Kennungsbeispiele, alte RC-Historie) | aa.cfg war 16 332 von 16 384 B (Leselimit); jetzt 3,9 KB. Die Beschreibungen stehen in der App und hier. |
| Schalter `ENABLE_AAAPP`, `mods/bin/aaapp/aaapp.sh` (PAN-Weg) | Der App-Link läuft seit 1.0.30 über Reverse-Bridge/Tunnel bzw. aaappd (WLAN direkt); `aaapp.sh` (BT-PAN) wurde von boot.sh nicht mehr gestartet, PAN ist seit 04.12. verworfen (PR #84). |
| GEM-Seite „App“ alt (`$M/aaapp/aaapp.sh`) | Pfad existierte nicht mehr. Neu: Seite „AppConnect+ (Handy-App)“, die `mods/config/aaapp.cfg` (`on`, `rdk`) setzt. |
| GEM: afocus, phone_gps, pace, par, Tasten-Untermenü `kbd` | Zugehörige Schlüssel entfernt bzw. Untermenü ohne Empfänger. |
| rvcdyn.cfg Stufe-1-Schlüssel | Stufe 1 (PNG-Overlay über iv) wurde am 09.12. entfernt; der native Dienst liest sie nicht. |
| `BT_WIDEBAND` in boot.sh/btaudio.sh | Hook seit btaudio v2 (05.12.) entfernt, nur noch Reste im Skript. |
| `sd-karte/SHA256SUMS.txt` | Veraltet (Stand vor dem Aufräumen 09.12.), build-sd erzeugt keine Prüfliste daraus. |
| `sd-karte/mods/config/aacar.cfg`, `aakeys.cfg`, `aanav.cfg` | Identische Kopien; `features/aa-hmi-ext/build.sh` kopiert dieselben Dateien beim SD-Bau darüber. Einzige Quelle ist jetzt `features/aa-hmi-ext/*.cfg`. |

Behalten nach Daniels Entscheidungen vom 09.12. (siehe `sd-aufraeumen`): gstprobe, chipid, CarPlay,
dropbear, btpers, diaglog, backup. Entscheidungen zu `sdu`, `huui`, `cmedia` siehe Abschnitt 6.

## 3. Stabil-Bau

`build-sd.yml`, Schritt „Logging nur im Dev-Kanal“ (kanal=stabil): zusätzlich zu den bisherigen aa.cfg-Loggern
setzt er jetzt `log=0` in `aaapp`, `aacar`, `aakeys`, `aatouch`, `aasound`, `aanotif`, `aasetup` und
`profile=0` in `cp.cfg` und gibt die Zeilen zur Kontrolle im Build-Log aus. Dev bleibt unverändert.

## 4. App-Seite „SD-Einstellungen“

- **Katalog** `SdModel.GROUPS`: 16 Gruppen, rund 170 Einträge (Android Auto, Bild und Leistung, Ton,
  Dienste ans Handy, GPS und Karte, Touch und Layout, App/WLAN/Bluetooth, Kombi und MFA, Kombi-Navigation,
  Tasten und Touch, Benachrichtigungen und AA-Apps, Rückfahrkamera-Linien, CarPlay, HMI-Erweiterung,
  Einmalige Installationen, Protokolle (nur Dev)). Jeder Eintrag: Datei, Schlüssel, Art (Schalter, Auswahl,
  Zahl mit Vorgaben, Text, Kennungs-Voreinstellung, einmalige Aktion), Standard, Beschreibung und
  **Wirkzeitpunkt** (HMI ≤ 10 s, ab nächstem AA-Start, nach CarPlay-Start, nach Radio-Neustart, einmalig).
- **Immer sichtbar**: ohne Verbindung steht jeder Wert auf „unbekannt“ und die Bedienung ist gesperrt.
  Mit Tunnel oder WLAN direkt lädt die Seite alle cfg-Dateien, die Schalterliste, den Inhalt von `AA_PROTO`
  und die vorhandenen AA-Varianten (`mods/bin/aa`).
- **Variante**: Auswahl der AA-Variante beim Start (`AA_RC<n>`), andere `AA_RC*` werden entfernt.
- **Reste**: Schalterdateien, die der Katalog nicht kennt (z. B. alte `ENABLE_AAAPP` auf der Karte), werden
  aufgelistet und können gelöscht werden.
- **Experten**: Rohansicht jeder cfg-Datei mit Speichern (ganzer Text, Rücklesen).
- **Neustart-Hinweis**: Nach Änderungen, die einen Neustart brauchen, erscheint ein Banner mit
  „Radio neu starten“ (`ram/hmi_reboot.req` über aareboot, wie die Werkzeuge).
- Suche über Name, Schlüssel und Beschreibung; Filter „Nur Logger (Dev)“.

### Erfolgsanzeige (Rücklesen)

Jeder Schreibvorgang läuft so (`SdSettings.doWrite`/`writeSwitch`):
1. cfg frisch von der Karte lesen (nicht den Stand vom Laden), Zeile mit `SdCfg.set` ändern
   (erste aktive Zeile ersetzen, Doppel auskommentieren, `#key=` aktivieren, sonst anhängen; CRLF bleibt).
2. Alte Datei als `.bak` sichern, neue Datei schreiben.
3. Datei zurücklesen und den Wert vergleichen. Nur bei Gleichheit: „✓ gespeichert und geprüft“, sonst
   „✗ …“ mit Ist-Wert. Schalter: Ordnerliste bzw. Inhalt zurücklesen.
4. aa.cfg zusätzlich in der RAM-Kopie `ram/aa.cfg` setzen, damit GEM „Änderungen anwenden“ den neuen Wert hat.
Die Anzeige nutzt dieselbe Darstellung wie Fahrzeug/Sound (`WriteStatus`, `data/WriteCheck.kt`).

## 5. Livelog

Ohne neue Radio-Funktion: das Dateiprotokoll hat kein STAT, deshalb ermittelt `RadioFiles.size` die Größe durch
Sondieren (Einzelbyte-READ an verdoppelten Offsets, dann Halbierung bis unter eine READ-Länge, Rest lesen;
etwa 2·log2(Größe/4000)+2 Anfragen, bei 256 KB rund 14). Danach liest `LiveLogCore.tick` je Datei jede Sekunde
nur ab dem gemerkten Offset (höchstens 8 READs à 4000 B je Runde).

- Start: die letzten ~6 KB je Datei, erste angeschnittene Zeile wird verworfen.
- Halbe Zeilen warten auf ihr Zeilenende; Zeilen ohne Ende über 16 KB werden trotzdem gezeigt.
- Datei neu begonnen (kürzer als Offset, z. B. Rotation nach `.old`): nach 20 leeren Runden Größenprüfung,
  dann von vorn mit Hinweiszeile.
- Module = Logdateien in `mods/log`, gruppiert (AA, HMI, Verbindung, System, Sonstige), höchstens 8 gleichzeitig.
  In `hmi-ext.log` wird die Komponente aus dem Zeilenanfang erkannt (`<sek> [W|E] aaxxx`) und ist filterbar.
- Einfärbung: Fehler (FEHLER, error, exception, SIGSEGV, crash, fail) rot, Warnungen gelb.
- Pause, Leeren, Teilen (letzte 2000 Zeilen als Text), Textfilter, „Nur Warnungen/Fehler“, Mitlaufen.
- Gelesen wird nur, solange die Seite offen ist; der Puffer (4000 Zeilen) bleibt beim Verlassen erhalten.
- Stabil-Pakete haben kaum Logs; die Seite sagt das, statt leer zu bleiben.

## 6. Entscheidungen (Karten an Daniel, beantwortet 10.12.)

| Schlüssel | Frage | Empfehlung |
|---|---|---|
| `sdu=1` | Sensor-Dienst per ServiceDiscoveryUpdate nachmelden (seit RC39) behalten? | **entschieden 10.12. 07:16: behalten** (Daniel), bleibt unverändert in aa.cfg |
| `huui=2` | Antwort auf die Design-Anfrage 0x8011 des Handys behalten? | **entschieden 10.12. 07:16: behalten** (Daniel), bleibt unverändert in aa.cfg |
| `cmedia=1` | Dienst „Medien vom Auto“ (nur Anmeldung + Log, antwortet nie) entfernen? | **entschieden 10.12. 07:16: entfernt** (Daniel): Zeile aus aa.cfg (RC64 meldet den Dienst ohne Zeile nicht an, `c->num[K_CMEDIA]==0`), GEM-Auswahl und Log-Eintrag weg, build-sd und App-Katalog bereinigt (ACP 7994ac0) |

## 7. Tests

- `SdSettingsTest` (JVM, 7 Tests): cfg lesen/setzen (Doppel, aktivieren, anhängen, auskommentieren, CRLF),
  Katalog-Konsistenz (eindeutige ids und Schlüssel je Datei, Standardwerte und Vorgaben gültig), Livelog mit
  Fake-Quelle (Startausschnitt, halbe Zeilen, Rotation, HMI-Komponenten, fehlende Datei). Der Konsistenztest
  fand einen Fehler in der Zahlenprüfung (jede gültige Zahl wurde als „keine Zahl“ abgelehnt), behoben.
- `RadioFilesTest` (Hosttest): `size` und `readAt` gegen den Protokoll-Emulator.
- Gerätetest offen: Laden/Schreiben über Tunnel und WLAN direkt, Livelog während einer AA-Sitzung.
