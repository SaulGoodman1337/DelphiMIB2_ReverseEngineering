# VZE-Responder auf dem WeAct CAN485 (Stand 09.12.2026)

Auftrag Daniel (09.12.): Das Board soll ausschließlich die Startfehlermeldung „Dynamic Road Sign Display“ verhindern
und, solange keine Schilddaten über CAN kommen, ein Platzhalterschild setzen. Es muss im eingebauten Zustand
aktualisierbar sein.

Quelle: `firmware/vze-weact/` im Repo DelphiMIB2_AppConnectPlus, Pipeline `.github/workflows/fw-vze-weact.yml`,
Releases `fw-vze-weact-<Datum>-<sha>` (nur bei Push auf main oder Hand-Start).

## Befund vorab: Quelltext vom 05.12. war verloren

Die Firmware vom 05.12. (`vze-weact-kombi-can.md`) wurde nie committet. Commit 7c3a27b enthält nur den Workflow,
`firmware/vze-weact/` fehlte in allen Zweigen, auch das Release `fw-vze-weact-20261205-36e3d91c` existiert nach dem
Neuaufbau der Historie nicht mehr. Die Firmware ist deshalb neu geschrieben, mit dem BAP-Teil des WiCAN-Moduls
(`SaulGoodman1337/wican-fw`, Zweig `vze-pro`, `main/vze_cam.c`) als Vorlage.

## Protokoll (am Auto belegt, App 1.0.18 bis 1.0.23)

| Richtung | ID (29 Bit) | Inhalt |
|---|---|---|
| Kombi → Kamera | 0x17332101 | Get/SetGet, Header `0 | Op(3) | LSG 0x21 (6) | Fkt (6)`, z. B. `18 42` = Get BAP_Config |
| Kamera → Kombi | 0x17332110 | Status (Op 4) bzw. HeartbeatStatus (Op 3) |

Antworten (Kamera-FW 5Q0 980 653 G SW 0060): 02 `03 00 21 00 03 04`, 03 `78 07 F0 00 00 00 00 00`, 04 `0A`,
01 GetAll als TLV je Eigenschaft 0D..13 (141 Byte), 10 RoadSigns 120 Byte (3 × 40, `[Typ, Wert, Zusatz, 37 × 00]`).
Mehrteiler: Start `80|len>>8, len, Header, 4 Daten`, Folge `C0|seq, 7 Daten`. Hosttest `firmware/vze-weact/test/test_bap.c`
prüft genau die am Auto angenommenen Bytes (`48 42 03 00 21 00 03 04`, FunctionList `80 08 48 43 ..`).

## Verhalten der Firmware

1. **Antworten sofort.** Jede Get/SetGet-Anfrage des Kombis wird direkt im ESP32 beantwortet, ohne die Strecke
   Handy → Bluetooth → MX+ (2 ms Abstand je Folgeframe; die Antwortzeit am Bus ist noch nicht gemessen). Set auf 0D (VZA ein/aus) und 11
   wird übernommen und als Status bestätigt.
2. **Platzhalter.** Standard ist die leere Schildliste (120 Nullbytes, am Auto getestet, siehe
   `vze-platzhalterschild-werte.md`). Kein Dummy-Tempolimit. Einstellbar als `ph_type/ph_val/ph_extra`.
3. **Zyklisch,** solange aktiv: HeartbeatStatus `38 44 0A` jede Sekunde, RoadSigns bei Änderung und alle 6 s
   (`sign_rep_s`), wie App 1.0.21+.
4. **Vorrang für echte Daten.** Der ESP32-TWAI empfängt seine eigenen Frames nicht. Jeder empfangene Frame mit
   0x17332110 stammt also von einem zweiten Sender, in der Praxis von der App über MX+ und Gateway-Regel 0. Ab dem ersten
   solchen Frame sendet das Board gar nichts mehr (auch keine Antworten) und bricht einen laufenden Mehrteiler ab.
   8 s (`holdoff_s`) nach dem letzten App-Frame übernimmt es wieder und sendet sofort den Platzhalter, damit kein
   veraltetes App-Schild stehen bleibt. Begründung: zwei Sender mit derselben ID kollidieren in der Arbitrierung nicht
   sauber (gleiche ID, andere Daten = Bitfehler, Error-Frames), und verschachtelte Mehrteiler wären für das Kombi Müll.
   Die App sendet ihren Heartbeat jede Sekunde, 8 s Pause heißt also sicher „App weg“.
5. **Versorgung** (`pwr`): `0` = Klemme 15 (Standard, Empfehlung): aktiv, solange versorgt, kein Schlaf.
   `1` = Klemme 30: aktiv, wenn Klemmen_Status_01 (0x3C0, ZAS_Kl_15 = Byte 2 Bit 1) Klemme 15 meldet; fehlt 0x3C0 auf
   dem Bus, solange die letzte Kombi-Anfrage jünger als `idle_min` ist oder die Bordspannung ≥ 13,0 V. Nach 30 s ohne
   jeden Empfang Leichtschlaf mit GPIO-Wecken auf CAN-RX, danach Neustart. Ruhestrom von Regler und isoliertem
   Transceiver ist nicht gemessen.
6. **Schlafender Bus.** Ohne Quittung steigt der Sendefehlerzähler. Bei error passive oder bus off ohne Empfang in den
   letzten 500 ms: Warteschlange leeren, Treiber neu aufsetzen (Zähler 0), nicht mehr zyklisch senden. Neuer Versuch erst
   nach Empfang, bei Kl.15 nach 5 s. So hält das Board einen einschlafenden Bus nicht durch Wiederholungen wach.
7. **Testmodus** (`test=1`, Standard aus): Schild 0 durchläuft Typ 01..08 mit Wert 50, je 10 s; jeder Schritt steht
   im Log („TEST: Schild Typ 03 …“). Daneben `sign <typ> <wert>` für Einzelversuche. Zweck: herausfinden, ob es ein
   besseres Platzhaltersymbol gibt (Typen außer 01 sind unbelegt). Nur am Stand.

## Update, Einstellungen und Logs im eingebauten Zustand

- **WLAN-AP** „VZE-Kamera-XXXX“ (letzte 4 Hex der MAC), WPA2, Standardpasswort `golf7vze`, 192.168.4.1. Läuft
  standardmäßig, solange das Board versorgt ist (`wifi=1`; `2` = nur 15 min nach dem Einschalten, `0` = aus).
  BOOT-Taster 5 s halten = WLAN-Daten auf Standard.
- **Weboberfläche** `http://192.168.4.1/`: Status, Einstellungen, Firmware hochladen, Rollback, Neustart, Schild-Versuch, Log.
- **API**: `GET /api/status`, `GET/POST /api/config`, `GET /api/log` (RAM, 16 KiB), `GET /api/sdlog` (vze.log),
  `POST /api/ota[?reboot=0]`, `POST /api/cmd` (`reboot`, `rollback`, `defaults`, `sign <t> <w> [<z>]`, `sign off`).
- **OTA mit Rollback.** Partitionen `ota_0`/`ota_1` je 1,875 MiB, kein Factory-Image, `CONFIG_BOOTLOADER_APP_ROLLBACK_ENABLE`.
  Ablauf: Upload in die freie Partition, Prüfung Image-Magic und Projektname „vze-weact“ im ersten Block, SHA-256 durch
  `esp_ota_end`, Boot-Partition umstellen, Neustart (oder `reboot=0`: mit dem nächsten Einschalten, also nächste Zündung
  bei Kl.15). Das neue Image startet als „pending verify“ und bestätigt sich erst nach 30 s Lauf mit laufendem CAN.
  Stürzt es vorher ab oder resettet, stellt der Bootloader das alte Image her. Läuft CAN nach 60 s nicht, markiert es sich
  selbst ungültig. `rollback` schaltet jederzeit auf das Image der anderen Partition zurück.
- **AppConnect+** (vorbereitet, nicht gebaut): Werkzeuge > „VZE-Modul (WeAct)“, verbindet sich per
  `WifiNetworkSpecifier` nur für die App mit dem Modul-WLAN (Internet bleibt), holt das neueste Release
  `fw-vze-weact-*` (`*-app-0x10000.bin`) und spielt es per `/api/ota` auf; dazu Status, Log, Rollback, Testmodus.
  Kommt mit der nächsten von Daniel angeordneten APK.
- **Log** zusätzlich als `vze.log` auf der microSD (alle 10 s, Rotation bei 1 MB).
- Während eines Updates startet das Board neu (etwa 1–2 s ohne Heartbeat). Wenn das Kombi in der Zeit meckert,
  `reboot=0` nutzen; dann gilt die neue Firmware ab der nächsten Zündung.

## Einbau

- 120-Ω-Schalter am Board auf **OFF** (Bus ist bereits an beiden Enden terminiert).
- Versorgung über **Klemme 15** (5–36 V Eingang), Masse an Fahrzeugmasse.
- Anschluss, zwei Wege:
  1. **OBD-Buchse (Diagnose-CAN, Pin 6 High / 14 Low)** über die vorhandenen Gateway-Regeln 0/1. Kein Eingriff am Kombi,
     mit Y-Kabel steckbar; genau dieser Weg war mit der App am Auto erfolgreich. Klemme 15 liegt nicht an der Buchse,
     also separat (Sicherungshalter-Abgriff). Auf dem Diagnose-CAN gibt es keinen Klemmen_Status_01, deshalb dort `pwr=0`.
  2. **Kombi-CAN direkt** (ohne Gateway-Regel). Pins am Kombi- bzw. Gateway-Stecker sind **nicht belegt**: weder die
     Gateway-Archive noch eine Websuche lieferten eine verlässliche Pinbelegung für 5G1 920 7xx. Aus Stromlaufplan
     bzw. ElsaWin ablesen, bevor gelötet wird.
- **Nie zwei Emulatoren gleichzeitig** (WiCAN `VZE OFF`). Die App über MX+ darf parallel laufen, das Board weicht aus.

## Offen (erst mit Board prüfbar)

1. Pinbelegung WeAct (CAN 27/26, SD 13/14/15/2, ADC 36 1:12) am Board bestätigen (Log-Zeilen beim Start).
2. Kommt die Meldung bei Kl.15-Versorgung trotzdem, weil das Kombi schon beim Aufschließen fragt? Dann `pwr=1` an Kl.30.
3. Ruhestrom bei Kl.30 messen.
4. Testmodus Typ 02..08 am Stand, Anzeige notieren, Ergebnis in `vze-platzhalterschild-werte.md` eintragen.
5. App-Teil wird mit der nächsten angeordneten APK gebaut und erst dann geprüft.
