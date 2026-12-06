# VZE-Kamera-Emulator mit ESP32 – Bauteilliste und Aufbau

Stand 04.12.2026. Zweck: Der Kombi (5G1 920 757 A, VZE codiert) fragt nach dem Aufwachen „Get BAP_Config“
(LSG 0x21, 0x17332101). Antwortet niemand rechtzeitig, kommt „Error: Dynamic Road Sign Display“. Die App über
MX+ ist dafür zu langsam (Handy, Bluetooth, App-Start). Ein fest eingebauter ESP32 ist mit der Zündung wach und
antwortet in Millisekunden. Er spielt die Kamera (Ablauf und Daten wie App 1.0.20–1.0.22, am Fahrzeug bestätigt,
siehe docs/analysis/gateway-nachladbares-routing.md); das Handy liefert nur noch das Tempo per Bluetooth LE.

## Anschluss: OBD-Buchse (Diagnose-CAN) über die vorhandene Gateway-Regel

Die Gateway-Regeln 0/1 (Diagnose ↔ Kombi für 0x17332110/0x17332101) sind geschrieben und wirken. Der ESP32 hängt
damit einfach an der OBD-Buchse – kein Eingriff am Kombi, steckbar, rückbaubar. Mit Y-Kabel bleibt der Platz für
MX+/VCDS frei.

| OBD-Pin | Signal | an |
|---|---|---|
| 6 | CAN-High (Diagnose, 500 kbit/s) | Transceiver CANH |
| 14 | CAN-Low | Transceiver CANL |
| 16 | +12 V Dauerplus (Kl. 30) | Sicherung → Verpolschutz → TVS → Spannungsregler |
| 4 und 5 | Masse | GND |

Später optional direkt am Kombi-CAN hinter dem Kombi (dann ohne Gateway-Regel); erst, wenn der OBD-Aufbau läuft.

## Fertig kaufen statt löten (Empfehlung)

Einen fertigen „VZE-Emulator“ für dieses Kombi gibt es nicht zu kaufen (nur Kamera-Nachrüstsätze). Es gibt aber
fertige ESP32-OBD-Stecker mit CAN, Spannungsversorgung und Gehäuse, auf die unsere eigene Firmware kommt:

| Gerät | Chip | Vorteil | Quelle |
|---|---|---|---|
| **MeatPi WiCAN OBD** (Empfehlung) | ESP32-C3, CAN, WLAN/BLE | offene Hard- und Firmware, eingebaute Schlafabschaltung, OBD-Stecker | https://www.crowdsupply.com/meatpi-electronics/wican , https://github.com/meatpiHQ/wican-fw , Tindie |
| Macchina A0 | ESP32, CAN | offenes Entwicklungsmodul im OBD-Stecker | https://sparkfun.com/products/17493 |
| LilyGO T-CAN485 | ESP32, CAN-Transceiver | günstiges Board, braucht eigenes Kabel/Gehäuse | – |

Dazu ein OBD-Y-Kabel, damit MX+/VCDS weiter steckbar bleiben.

### WiCAN Pro (MP-WICAN-PRO) – Prüfung 04.12.2026

Quellen: https://github.com/meatpiHQ/wican-fw (README), https://www.crowdsupply.com/meatpi-electronics/wican-pro ,
Crowd-Supply-Update „new firmware and features“ (25.06.2025), https://community.home-assistant.io/t/super-charged-wican-pro/1012782 .

- Hardware passt: ESP32-S3, Raw-CAN ISO 11898 an Pin 6/14 laut Vergleichstabelle, BLE + WLAN + USB, Schlafmodus
  < 1 mA mit Spannungsschwelle, Wecken über Spannung/Bewegung. Preis 89 USD + 18 USD Versand (Crowd Supply), auch
  meatpi.com und Mouser.
- Module/Skripte: Das README nennt „scripts and automation rules“, Sprache und Umfang sind dort nicht beschrieben.
  Dokumentiert sind Fahrzeugprofile (JSON, eigene PIDs → MQTT/HTTP), SavvyCAN/slcan über TCP, RealDash, ELM327.
  Ein Auto-Responder, der auf einen empfangenen Frame binnen Millisekunden eine 18-Frame-BAP-Antwort sendet, ist
  nicht dokumentiert → mit Bordmitteln der Original-Firmware nicht nachweisbar machbar.
- Weg ohne Komplett-Austausch: Firmware ist offen (GPL-3.0, ESP-IDF-Projekt). Die Kamera-Emulation kommt als
  zusätzliches Modul (eigener FreeRTOS-Task am CAN-Treiber) in die WiCAN-Firmware; Web-Oberfläche, OTA, MQTT und
  alle Originalfunktionen bleiben. Aufspielen per OTA über die Web-Oberfläche, zurück jederzeit per OTA mit der
  Original-Firmware oder per USB.
- Offen bis zum Blick in den Quellcode: wie der Pro Raw-CAN sendet (ESP32-TWAI direkt oder über den OBD-Chip) und
  ob 29-Bit-Frames im Raw-Modus frei sendbar sind (Vergleichstabelle nennt Raw-CAN und J1939 = 29 Bit).
- Gegenüber dem WiCAN OBD (ESP32-C3): mehr Protokolle, SD-Log, besseres Web-UI, USB-Host; für die Kamera-Emulation
  bringt der Pro keinen Vorteil, der C3 reicht. Der Pro ist die bessere Wahl, wenn er auch als allgemeiner
  Diagnose-/Logger-Stecker dienen soll. Die Selbstbau-Liste unten ist die Alternative.

## Bauteilliste Selbstbau (ca. 20–25 €)

| # | Teil | Typ / Beispiel | Wofür | ca. € |
|---|---|---|---|---:|
| 1 | Mikrocontroller | **ESP32-C3** Board (z. B. „ESP32-C3 SuperMini“), alternativ ESP32-S3 DevKit | eingebauter CAN-Controller (TWAI) + Bluetooth LE 5 | 3–8 |
| 2 | CAN-Transceiver | **SN65HVD230**-Modul (3,3 V), alternativ TJA1051T/3-Modul | CAN-Pegel; HVD230 hört im Standby (Rs high) weiter mit → Weckquelle | 2 |
| 3 | Spannungsregler | Step-down 12 V → 5 V, Eingang ≥ 28 V, Ruhestrom < 0,1 mA (z. B. MP1584-Modul) | Versorgung aus Kl. 30 | 2 |
| 4 | Sicherung | Flachsicherung/Feinsicherung 1 A mit Halter, oder Inline-Halter | Kabelschutz | 2 |
| 5 | Verpolschutz | Schottky-Diode SS34 (3 A, 40 V) | Verpolung | 0,5 |
| 6 | Überspannungsschutz | TVS-Diode SMBJ24A (unidirektional) hinter der Diode | Lastabwurf-Spitzen | 0,5 |
| 7 | Stecker | OBD-II-Stecker 16-polig mit Gehäuse **oder** OBD-Y-Kabel (1 Stecker → 2 Buchsen) | Anschluss, MX+ bleibt steckbar | 5–8 |
| 8 | Kleinteile | Lochrasterplatine, Litze 0,25 mm² (CAN verdrillt), Schrumpfschlauch, kleines Gehäuse | Aufbau | 3 |
| 9 | optional | 120-Ω-Widerstand **nicht** bestücken (Bus ist terminiert); Brücke am HVD230-Modul ggf. entfernen | – | – |

Werkzeug: Lötkolben, USB-C-Kabel zum Flashen. Kein Programmiergerät nötig.

## Verdrahtung

- 12 V (Pin 16) → Sicherung 1 A → SS34 (Anode zur Sicherung) → TVS gegen Masse → Regler IN; Regler OUT 5 V → ESP32 5V.
- ESP32 3V3 → HVD230 VCC; GND gemeinsam (OBD 4/5).
- ESP32 GPIO **4** → HVD230 **TX** (CTX), GPIO **5** → HVD230 **RX** (CRX); GPIO 5 ist zugleich Deep-Sleep-Weckpin.
- ESP32 GPIO **3** → HVD230 **Rs** (low = normal, high = Standby/nur Empfang). Falls das Modul Rs fest auf Masse
  hat: Leiterbahn/Brücke trennen.
- HVD230 CANH → OBD 6, CANL → OBD 14 (verdrillt, kurz halten).

## Verhalten der Firmware (wird als Nächstes geschrieben)

1. Zündung aus, Bus still: ESP32 Deep Sleep, HVD230 Standby → Ruhestrom ca. 0,5 mA (≈ 12 mAh/Tag, unkritisch).
2. Erstes CAN-Bit weckt den ESP32 (GPIO 5), TWAI 500 kbit/s, 29-Bit, Filter 0x17332101.
3. Antwortet wie die App: BAP_Config `03 00 21 00 03 04`, FunctionList `78 07 F0 00 00 00 00 00`, GetAll =
   Daten 0D..13 am Stück (127 Byte), Heartbeat `38 44 0A` jede Sekunde, Schild = Status Fkt 0x10 (120 Byte,
   `01 <km/h> 00` + 117 × `00`) bei jeder Änderung.
4. Tempo kommt per BLE vom Handy (AppConnect+ schreibt eine GATT-Characteristic); ohne Handy: kein Schild (alle
   Felder 0), aber auch kein Fehler. Optional zuletzt bekanntes Tempo nach X Minuten löschen.
5. 30 s ohne Kombi-Frames → Standby, Deep Sleep.

Sicherheit: Das Gerät sendet nur auf 0x17332110 (Kamera-ID) und nur Antworten/Heartbeat; kein UDS, kein Schreiben in
Steuergeräte. Rückbau = abziehen; Gateway-Regeln per App „Routing zurücknehmen“, Kombi-Codierung 84 → 80.
