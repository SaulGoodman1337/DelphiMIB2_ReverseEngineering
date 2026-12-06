# WiCAN Pro als VZE-Kamera: geht es ohne Firmware-Änderung?

Stand 04.12.2026, Thread „VZE-Kamera auf WiCAN Pro umsetzen“. Nur Auswertung: nichts gebaut, nichts geflasht.

## Ergebnis in einem Satz

**Ohne Firmware-Änderung bekommt man die Funktion nur halb.** Als „dummer“ CAN-Adapter mit der App als Antworter
(slcan oder ELM/STN-Durchreiche über BLE) kann der WiCAN Pro die MX+ 1:1 ersetzen: 29-Bit, Multiframe, Reaktionszeit
und Live-Tempo gehen. **Das eigentliche Ziel, nämlich ohne Handy ab dem Aufwachen des Kombis zu antworten, schafft die
Original-Firmware nicht**, weil sie keine Regel „empfange Frame X → sende Folge Y“ kennt und nur über die
Bordspannung aufwacht. Die einzige handylose Krücke (AutoPID als Blind-Sender) ist ungeeignet (Begründung unten).
Für den Zielzustand ist die minimale Erweiterung nötig, die schon als Entwurf existiert
(`firmware/wican-vze/` in DelphiMIB2_AppConnectPlus, Zweig `claude/project-thread-hqefem`), plus eine Lösung fürs Aufwachen.

## Untersuchte Quelle

- `github.com/meatpiHQ/wican-fw`, Zweig **`wican-pro`**, Commit **`e66db4c`** (28.11.2026). Das ist der Stand, aus dem
  die Pro-Firmware gebaut wird (`HARDWARE_VER == WICAN_PRO`, `sdkconfig.esp32s3`). Der Zweig `main` (b44b399) ist der
  ältere C3-Stand ohne Pro-Teile. Links unten zeigen auf `e66db4c`.
- Crowd-Supply-Seite (Pro-Datenblatt-Tabelle): ELM327 v2.3, ELM329 v2.2, „STN instruction: Yes“, „VT instruction: Yes“,
  slcan und RealDash auf Pin 6/14. https://www.crowdsupply.com/meatpi-electronics/wican-pro
- Doku im Repo: `docs/content/0.Config/5.Sleep-Mode.md`, `docs/content/0.Config/6.Automate/*`, `docs/content/7.MQTT/Usage.md`.

Basislink: `https://github.com/meatpiHQ/wican-fw/blob/e66db4c62f057d247817b4f2f3001433eb9f59b6/`

## Hardware-Architektur des Pro (aus dem Code)

Der Pro hat **zwei** Wege auf den CAN an Pin 6/14:

1. **ESP32-S3 TWAI** (eingebauter CAN-Controller), TX GPIO 2, RX GPIO 1, Transceiver-Standby GPIO 38
   (`main/hw_config.h` Z. 24–40). Wird von slcan, RealDash, SavvyCAN (GVRET) und MQTT benutzt
   (`main/main.c` Z. 285–318 TX, Z. 405–440 RX). TWAI-Treiber mit Filter „accept all“, 100er Queues (`main/can.c` Z. 76–85).
2. **OBD-Interpreter-Chip MIC3624** (meldet sich auf `VTVERS` mit „MIC3624 … V2.3.xx“, `main/elm327.c` Z. 2999;
   Chip-Firmware V2.3.24 liegt in `main/obd_fw/`). Er versteht ELM327-, VT- und einen Teil der ST-Befehle
   (`STSBR`, `STWBR`, `STSLEEP0` werden von der WiCAN-Firmware selbst benutzt, Z. 2051, 2068, 2332). UART zum ESP mit
   2 Mbit/s (`DESIRED_BAUD_RATE`, Z. 1319). Wird von den Protokollen `elm327` und `auto_pid` benutzt.

## Bordmittel einzeln geprüft

### 1. Automate / AutoPID (einziger Weg, der ohne Handy etwas sendet)

- AutoPID arbeitet Fahrzeugprofile ab: je PID ein `init`-String (ELM-Befehle, `;` wird zu `\r`,
  `components/autopid/autopid_config.c` Z. 105–129, `ATSP` wird dabei durch `ATTP` ersetzt, Z. 127), ein Befehl und eine
  Periode (Standard 5000 ms, Z. 1035–1038). Zufalls-Jitter ±100 ms pro Abfrage (`autopid.c` Z. 62, 4003).
- Die Init-Befehle gehen einzeln mit 2 ms Pause an den MIC3624 (`send_commands`, `autopid.c` Z. 2934–2985), der Hauptbefehl
  wartet bis 12 s auf eine Antwort (Z. 4020–4025).
- **Es gibt keine Auslösung durch empfangene Frames.** `can_filters` in AutoPID sind reines Mithören per `ATMA`
  im Zeitscheibenbetrieb (Z. 4159–4230), das Ergebnis geht nur an MQTT/Webhook/Logger. Eine Antwort-Regel existiert im
  gesamten Code nicht (Suche nach periodic/trigger/rule/script/respond: nur Sleep-Timer und GVRET-Zeitstempel).
- Theoretisch lässt sich ein „Blind-Sender“ bauen: ein Custom-PID, dessen `init` die komplette Kamera-Folge als rohe
  29-Bit-Frames enthält (`ATSP7`/`ATTP7`, `ATCAF0`, `ATR0`, `ATCP 17`, `ATSH 33 21 10`, danach je Frame eine Datenzeile:
  BAP_Config, FunctionList, GetAll 21 Frames, RoadSigns 18 Frames), alle ~1 s wiederholt.
- **Warum das nicht taugt:**
  1. *Kein Frage-Antwort.* Der Kombi fragt (Get 18 42 usw.) und erwartet die Antwort in seinem Zeitfenster. Ein Blind-
     Sender trifft das nur zufällig. Ob der Kombi unaufgeforderte Status-Nachrichten (BAP-Opcode 4) für BAP_Config und
     GetAll annimmt, ist **nicht belegt**. BAP sieht spontane Status-Meldungen bei Wertänderung zwar vor, aber der
     Handshake lief im Auto bisher immer als Antwort auf eine Anfrage.
  2. *Aufwecken des Autos.* Jeder Frame auf dem Diagnose-CAN weckt das Gateway J533, und Regel 0 leitet 0x17332110 an den
     Kombi-CAN weiter. Ein Dauersender hält also das Fahrzeugnetz wach (Batterie). Als Sperre gibt es nur Spannungsschwellen
     (`pid_polling_min_voltage`, `autopid.c` Z. 3687–3720, bzw. Sleep-Modus). Die unterscheiden aber nur „Motor läuft“
     (Lichtmaschine ≥ ~13,2 V) von „Motor aus“, nicht „Kombi wach“ von „Auto schläft“. Ergebnis: Senden erst ab Motorstart,
     der Road-Sign-Fehler nach dem Aufschließen bliebe.
  3. *Kein Live-Tempo.* Das Schild steht fest im Profil. Ändern geht nur über die Weboberfläche bzw. HTTP-Konfig mit
     Neuladen, und das Handy ist per WLAN am AA-Dongle und nicht am WiCAN-AP.
  4. *MIC3624 bei rohen 29-Bit-Frames* (`ATCAF0` + `ATCP`/`ATSH`) ist nicht getestet (siehe Testplan).

### 2. MQTT

- TX-Thema `wican/<id>/can/tx` mit JSON `{"bus":0,"type":"tx","frame":[{"id":…,"extd":true,"data":[…]}]}`
  (`main/mqtt.c` Z. 208–215, Abo nur wenn `mqtt_tx_en`, Z. 133–135). 29-Bit geht.
- Braucht einen Broker im selben Netz und eine stehende WLAN-Verbindung. Im Auto gibt es dafür kein Netz, das Handy hängt am
  AA-Dongle. Latenz und Verfügbarkeit sind schlechter als bei BLE. Keine Antwortlogik im Gerät. **Ungeeignet.**

### 3. slcan / RealDash 66 / SavvyCAN (GVRET) über BLE: App als Antworter

- slcan kennt `T` (29-Bit senden) und `O`/`C` (Kanal auf/zu) (`main/slcan.c` Z. 270–370). Über BLE wird geparst und
  gesendet (`main/main.c` Z. 290–294), Empfangsframes gehen an BLE (Z. 418–452).
- RealDash 66 ist binär, schaltet den TWAI schon beim Start ein (`main/main.c` Z. 860–872) und sendet jeden empfangenen
  Befehl sofort (`can_send`, Z. 303–313), unabhängig vom Kanal.
- BLE: SPP-artiger GATT-Dienst (FFF0/FFF1/FFF2), wird eingeschaltet, sobald BLE aktiviert ist und nicht SmartConnect läuft
  (`main/main.c` Z. 1014–1035). Bevorzugtes Verbindungsintervall in der Werbung 7,5–20 ms (`main/ble.c` Z. 251–252).
  Das echte Intervall setzt Android (mit `CONNECTION_PRIORITY_HIGH` 11,25–15 ms).
- Der Diagnose-CAN an der OBD-Buchse ist bei MQB praktisch leer (nur Diagnose und unsere geroutete 0x17332101). Die App
  bekommt also nur die Kombi-Anfragen, das ist BLE-tauglich.
- **Reaktionszeit (Abschätzung):** Kombi → Gateway → Diag-CAN → TWAI → BLE-Notify (≤ 1 Intervall) → App →
  Write-without-Response (≤ 1 Intervall) → TWAI. Das sind etwa 2 × 15 ms + Android-Planung, also **≈ 30–80 ms**.
  GetAll (141 Byte = 21 Frames) als slcan-Text sind 21 × 27 Byte ≈ 570 Byte, mit MTU 247 drei Pakete, also wenige
  Intervalle. Die MX+ über Bluetooth-Classic-SPP schafft mit `STPX` Frame für Frame (`VzeMx.kt` Z. 520, je Frame Warten
  auf Prompt) nachweislich genug. Der WiCAN-Weg ist eher schneller.

### 4. ELM327-Modus über BLE: Durchreiche zum MIC3624

- Beim Pro gehen BLE-Befehle im ELM-Modus **ungefiltert** an den MIC3624 (`elm327_send_cmd`, `main/main.c` Z. 336–341,
  `main/elm327.c` Z. 1704–1773). Ausnahme: `ATZ` wird durch `ATWS` ersetzt (Z. 1750). Die bestehende MX+-Logik der App
  (`ATSP7`, `ATH1`, `ATCRA`, `ATMA`, `STPX … r:n`) würde damit fast unverändert laufen, **sofern der MIC3624 `STPX` mit
  `t:`/`r:` und `ATCRA` mit 29-Bit kann**. Das ist nicht dokumentiert, Crowd Supply schreibt nur „STN instruction: Yes“.
- Nebeneffekt, den man nutzen kann: Jeder App-Befehl pausiert AutoPID für 10 s (`main/main.c` Z. 328–329,
  `autopid.c` Z. 3850 und Z. 4390–4408). Ein sauberer Übergabemechanismus zwischen Gerät und App wäre also da.
- Die App erkennt den Adapter heute über `STI` enthält „STN“ (`VzeMx.kt` Z. 411–413). Für den MIC3624 müsste nur diese
  Erkennung angepasst werden (App-Änderung, keine Firmware-Änderung).

### 5. Aufwachen / Autostart

- Der Sleep-Modus ist rein spannungsgesteuert: schlafen, wenn U < Schwelle (Standard 13,1 V) für `sleep_time`; wach, wenn
  U ≥ Schwelle + 0,1 V für 1 s (`main/sleep_mode.c` Z. 865, 940–1010). Im Schlaf ist der CAN-Transceiver auf Standby
  (GPIO 38 = 1, Z. 813/826/958), der TWAI ist aus, BLE/WLAN sind aus. Weckquelle des ESP ist nur der Timer (alle 2 s
  Spannung prüfen) bzw. `OBD_READY` vom MIC3624 (Z. 794, 1085–1090). **Ein Wecken durch CAN-Aktivität gibt es nicht.**
  Der IMU-Bewegungsmelder wird nur als Zustand gelesen (`main/vehicle.c` Z. 54–70) und weckt nicht.
- Folge: Mit Sleep an wacht der WiCAN erst bei laufendem Motor auf. Kombi-Aufwachen beim Aufschließen oder Zündung ohne
  Motor verpasst er (Road Sign Error). Mit Sleep aus ist er dauernd wach: ESP32-S3 mit BLE/WLAN, geschätzt einige
  10 mA an 12 V (nicht gemessen, Crowd Supply nennt keinen Wert). Über Tage ist das eine relevante Last, bei Start-Stopp-
  Batterie (BEM) nicht gewünscht.
- Klarstellung (Daniel, 04.12. 23:35): Das Fahrzeug-CAN wacht schon beim Aufschließen bzw. Türöffnen auf. Auch an
  Pin 6/14 kommt dann Verkehr an: Das Gateway ist wach, und Regel 1 leitet die Get-Anfragen des Kombis (0x17332101) auf den
  Diagnose-CAN. **Das Signal zum Wecken ist also da.** Die Original-Firmware wertet es nur nicht aus (Transceiver im
  Standby, Weckprüfung nur über die Spannung). Genau diese Lücke schließt Punkt 2(b) der Empfehlung.
- Zusätzliche Falle: Bei MQB mit Rekuperation schwankt die Spannung während der Fahrt (12,3–15 V). Mit Sleep an kann der
  WiCAN mitten in der Fahrt einschlafen, wenn die Spannung länger als `sleep_time` unter der Schwelle bleibt.

## Bewertung nach Daniels Kriterien

| Kriterium | AutoPID-Blindsender (ohne Handy) | WiCAN als Adapter + App (slcan/RealDash über BLE) | WiCAN ELM-Durchreiche + App | Minimale FW-Erweiterung (`vze_cam.c`) |
|---|---|---|---|---|
| Reaktion auf Kombi-Anfrage | ✗ keine, nur zeitgesteuert | ✓ ≈ 30–80 ms | ✓ wie MX+, sofern STPX auf MIC3624 geht | ✓ < 1 ms im Gerät |
| 29-Bit-TX | ? MIC3624 roh ungetestet | ✓ TWAI `T…` | ? MIC3624 ungetestet | ✓ TWAI |
| Multiframe/Sequenz | ✓ als Init-Folge, ohne Bezug zur Anfrage | ✓ App taktet | ✓ App taktet | ✓ |
| Autostart bei Kombi-Aufwachen | ✗ nur ab Motorstart (Spannung) | ✗ Handy, App und BLE müssen stehen; WiCAN-Wecken nur per Spannung | ✗ wie links | ◐ Antwortlogik ja, Wecken weiterhin nur per Spannung oder Sleep aus |
| Tempo-Update aus der App | ✗ nur Profiländerung | ✓ live | ✓ live | ✓ Textbefehl `VZE <km/h>` über BLE |
| Weckt das Auto ungewollt? | ✗ ja, Dauersender | ✓ nein, antwortet nur auf Anfrage | ✓ nein | ✓ nein, antwortet nur, Pause nach 30 s ohne Kombi |

## Was am nächsten an „ohne Firmware“ herankommt

**Original-Firmware im Modus slcan (oder RealDash 66) mit BLE, App als Antworter.** Das ersetzt die MX+ ohne jede
Firmware-Änderung und hat gegenüber der MX+ zwei echte Vorteile:
- BLE statt Bluetooth Classic, also kein Konkurrieren mit dem Radio-HFP/A2DP und der AA-Dongle-Verbindung um die
  Classic-Verbindung des Handys.
- Fest gesteckt, kein Umstecken, Gateway-Routing bleibt wie es ist.

Es bleibt aber genau der Fehler, den der WiCAN beheben sollte: Wenn der Kombi aufwacht und das Handy noch nicht verbunden ist
(App-Dienst startet erst bei BT-Verbindung zum Radio), kommt „Road Sign Error“. Dazu kommt das Wecken des WiCAN selbst.

## Empfehlung

1. **Eine minimale Firmware-Erweiterung ist nötig.** Die Antwortlogik (Get → Status, GetAll, Heartbeat, RoadSigns) muss im
   Gerät laufen, sonst hängt alles am Handy. Der Entwurf `vze_cam.c` (182 Zeilen, Haken in `can_rx_task` und `can_tx_task`)
   ist der richtige Umfang. Die Original-Funktionen (ELM, AutoPID, OTA) bleiben, zurück geht es jederzeit per OTA auf die
   MeatPi-Firmware.
2. **Den Entwurf um das Aufwachen ergänzen** (neuer Befund aus dieser Prüfung): `vze_cam_on_rx` hängt in `can_rx_task`, und
   die wartet auf `DEV_AWAKE_BIT` (`main/main.c` Z. 374). Bei Sleep an hört der Entwurf also im Schlaf nichts. Möglichkeiten:
   (a) Sleep aus und Ruhestrom messen; (b) eigener Leichtschlaf mit Transceiver wach und Wecken über RX-Flanke
   (GPIO 1) bei CAN-Aktivität, nur in der Erweiterung; (c) Schaltplan (`sch/wican_obd_pro_sch_v151.pdf`, nur Bild, Transceiver-Typ
   noch nicht abgelesen) prüfen, ob der Transceiver im Standby ein Wake-Signal ausgibt. Empfehlung (b), falls der Transceiver
   im Standby RX-Wake kann, sonst (a) mit Messung.
3. **Vorher ohne Gerät testbar (mit der MX+):** ein „Blind-Modus“ in der App, der die Kamera-Folge ohne Anfrage sendet. Wenn
   der Kombi das annimmt, ist der handylose AutoPID-Weg wenigstens für den Fall „Motor läuft“ eine Notlösung. Wenn nicht,
   ist er endgültig vom Tisch.
4. **Sobald der WiCAN da ist, ohne Flashen testen:** (i) Modus slcan + BLE, App-Antworter gegen den Kombi (Reaktionszeit
   loggen); (ii) im ELM-Modus `VTVERS`, `STI`, `STPX h:17332110, d:…, r:1` und `ATCRA 17332101` auf dem MIC3624 prüfen;
   (iii) Ruhestrom mit Sleep an und aus messen. Danach erst die Erweiterung bauen und per OTA aufspielen (nur auf Daniels
   Anweisung).
