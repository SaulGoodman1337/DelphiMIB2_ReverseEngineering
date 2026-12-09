# VZE-Kamera auf dem WeAct CAN485 direkt am Kombi-CAN

> **Überholt (09.12.2026):** Der hier beschriebene Quelltext wurde nie committet und ist verloren. Neu geschrieben als
> VZE-Responder mit OTA, siehe [`vze-weact-responder.md`](vze-weact-responder.md).

Stand 05.12.2026, Thread „VZE-Kamera auf WiCAN Pro umsetzen“. Daniel hat ein WeAct CAN485 bestellt (etwa 10 €)
und um eine fertige Firmware gebeten.

## Board (WeAct CAN485 DevBoard V1)
Pinbelegung laut Zephyr-Boarddoku `weact/can485dbv1`:
- CAN (TWAI) TX GPIO27, RX GPIO26; Transceiver CA-IS2062A, galvanisch isoliert (2,5 kV), **ohne Standby-/Weck-Pin**
- microSD per SPI: CS 13, SCK 14, MOSI 15, MISO 2
- Bordspannung: ADC1 CH0 = GPIO36, Teiler 1:12
- WS2812 an GPIO4 (ungenutzt), Taster BOOT an GPIO0, USB-UART CH343P
- Versorgung 5–36 V an der Schraubklemme

## Firmware
Quelle `firmware/vze-weact/` im Repo DelphiMIB2_AppConnectPlus (Zweig `claude/project-thread-lrvxu5`), Pipeline
`.github/workflows/fw-vze-weact.yml`, Releases `fw-vze-weact-<Datum>-<sha>` (die App ignoriert `fw-`).
- BAP-Antworten wie im WiCAN-Modul (am Auto bestätigt mit App 1.0.23).
- **Sitzung über Busverkehr statt Nachlauf-Timer.** Auf dem Kombi-CAN läuft im Wachzustand ständig Verkehr. Ablauf:
  - online ab der ersten Get-Anfrage des Kombis;
  - offline nach 2 s ohne fremden Frame oder ohne Quittung (error passive / bus off).
  - Offline wird nichts gesendet. Das ist wichtig, denn ein Frame auf dem schlafenden Bus würde ihn wecken.
- **Schlaf:** Nach 30 s Busruhe (und ohne BLE-Verbindung) werden TWAI und BLE abgeschaltet und das Board geht in den
  Leichtschlaf mit GPIO-Wakeup auf RX = low. Der erste dominante Pegel weckt, danach Neustart (etwa 0,5 s). Die
  verpasste erste Kombi-Anfrage kommt etwa 5 s später erneut.
- BLE: Gerät „VZE-Kamera“, Dienst 0xFFF0, Schreiben 0xFFF2, Antwort-Notify 0xFFF1, also dieselben UUIDs und Befehle wie
  beim WiCAN (`VZE <km/h>`, `VZE ?`, `VZE ON|OFF`, `VZE TTL <min>`). Kein Pairing, jeder in Reichweite könnte ein Schild
  setzen. Das bleibt ein offener Punkt, falls gewünscht: Bonding mit fester PIN.
- Log `vze.log` auf der microSD (alle 10 s, Rotation bei 1 MB), mit Spannung bei online/offline/Schlaf.
- Lokal mit ESP-IDF 6.0.2 fehlerfrei gebaut (`-Wall -Wextra`), App 0x89D30 Byte (63 % der Partition frei).

## Offene Punkte (erst am Board/Auto prüfbar)
1. **Ruhestrom im Leichtschlaf.** Der ESP32 braucht im Leichtschlaf etwa 1 mA. Der isolierte Transceiver hat aber einen
   eigenen DC/DC-Wandler, und dazu kommt der Spannungsregler des Boards. Beides ist unbekannt, **messen**. Ist es zu viel,
   wird über Klemme 15/75 versorgt (dann fehlt die Antwort beim Aufschließen vor der Zündung) oder ein Transceiver mit
   Standby nachgerüstet.
2. **RX-Pegel im Schlaf.** Weckt der RX-Low zuverlässig, auch wenn der Bus schläft? Der isolierte Transceiver muss dafür
   auf der Busseite versorgt bleiben.
3. **Abgriff Kombi-CAN.** Pins am Kombi- oder Gateway-Stecker aus dem Stromlaufplan, Abschluss offen lassen.
4. **Nie zwei Emulatoren gleichzeitig.** WiCAN `VZE OFF`, oder Gateway-Regel 0/1 zurücknehmen.
5. App: Tempo per BLE an `FFF2` senden. Die App kennt bisher nur die MX+ (BT-SPP), eine BLE-Anbindung fehlt noch.

## Flashen
Board per USB-C anstecken, in Chrome/Edge https://espressif.github.io/esptool-js/ öffnen, „Connect“, Datei
`*-komplett-0x0.bin` an Adresse `0x0`, „Program“. Alternativ: `esptool --chip esp32 write-flash 0x0 <datei>`.
