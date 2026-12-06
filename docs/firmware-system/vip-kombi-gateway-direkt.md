# VIP dazu bringen, direkt mit Kombi/Gateway zu sprechen (Whitelist aus) – Wege und Risiken

Daniel (04.12.2026, 22:41 MEZ): Das VIP-Thema noch einmal angehen. Ziel: den VIP/IOC überreden, direkt mit dem
**Kombi** oder dem **Gateway** zu sprechen, und dabei die **Whitelist** auszuschalten.

Aufbauend auf `ioc-routing-pruefung.md` (PR #86): der VIP macht kein Frame-Routing, hat keine frei wählbaren
TX-IDs, keinen Raw-CAN-Pfad. Dieses Dokument prüft, wie man das gezielt aufbrechen könnte, mit ehrlicher
Risiko- und Machbarkeitsbewertung. **Nichts geflasht, nichts ausgeführt.** Standing-Regeln bleiben: AP-Schutz
nie auslösen, VIP-Firmware nicht ohne Daniels ausdrückliche Anweisung flashen.

## 0. Zwei Begriffe zuerst sauber trennen

Daniel sagt „Whitelist ausschalten". Im VIP gibt es aber **zwei verschiedene** feste Tabellen, und nur eine
davon ist eine Art Whitelist:

1. **RX-Acceptance (Empfang):** Die DCAN-Message-Objekte mit Arbitration-ID/Maske und die
   Diagnose-RX-Tabelle `0x801E1688` (25 IDs) plus die 419 logischen IL-Einträge. Das bestimmt, **welche
   Frames der VIP überhaupt annimmt**. Das ist die „Whitelist" im eigentlichen Sinn.
2. **TX (Senden):** **DCAN hat beim Senden keinen Filter.** Ein Message-Objekt mit Richtung TX und einer
   Arbitration-ID sendet genau diese ID – fertig. Es gibt also nichts „auszuschalten". Was den VIP
   einschränkt, ist allein, **welche Sende-Objekte/PDUs in der Firmware einkompiliert sind** (die eigenen
   Botschaften des Radios: NAV_*, TLO_*, PSD_*, BAP, Diagnose-Antwort-PDUs).

Daraus folgt direkt: „Whitelist aus, damit der VIP sendet" ist kein Schalter. Senden an den Kombi/Gateway heißt
**ein neues TX-Objekt mit der gewünschten ID in der VIP-Firmware anlegen**. Die RX-Whitelist müsste man nur
zusätzlich weiten, falls der VIP die **Antworten** des Kombis/Gateways auch **hören** soll (Tester-Rolle).

## 1. Die vier geprüften Wege

### Weg 1 – VIP-Firmware patchen (TX-Objekt/Tabelle) und flashen

**Machbarkeit: technisch ja. Status: gegen die Projektregel, hohes Risiko, nur mit ausdrücklicher Freigabe.**

Was nötig wäre:
- Ein **TX-Message-Objekt** auf dem richtigen DCAN (dem Bus, an dem Kombi/Gateway hängen) mit der gewünschten
  Arbitration-ID anlegen, und einen Weg schaffen, dem VIP ID+Daten vom AP zu übergeben (z. B. den Kanal
  `STD_CAN_MSG` so erweitern, dass er eine ID trägt – heute trägt er nur eine feste Kanalnummer, belegt in
  `ioc-routing-pruefung.md` §4.4).
- Optional die **RX-Acceptance** weiten, wenn der VIP Antworten (z. B. `0x77E` vom Kombi) empfangen soll.

Flash-Weg (belegt, PR #58 `docs/debug-unit/updater-pfad.md`): `/extbin/apps/bin/VIPUpdate -f <image> -p 1|2`
bzw. `-b` schreibt die VIP-Partition(en) direkt ins NOR `/dev/fs0`. **Braucht keinen offenen Debug-Eingang**,
Autorität liegt beim QNX-AP. A/B-Slots (VIP1/VIP2) bleiben als Rückfall, letzte Rettung EMB + UART3.

AP-Schutz-Bezug (belegt, `analysis/ap-protection-ausloeser.md`):
- Die AP-Protection-CRC32 läuft über **11 AP-Dateien** (u. a. `/ifs2/SWaP`=delphibin.ifs, `runHMI.sh`),
  **nicht über das VIP-Image**. Ein VIP-Patch ändert diese CRC also **nicht** und löst darüber **nicht** aus.
- **Aber:** Der VIP ist der Prüfer und hält die Referenz-CRCs in seinem Persistenzspeicher (PS). Ein
  VIP-Reflash darf `theft_sc_fsm` nicht beschädigen und sollte den PS nicht zurücksetzen (sonst neue
  Referenzwerte/Theft-Zustand). Auf einem Entwicklungsgerät wird ein Mismatch ohnehin ignoriert.

Risiken: Brick des Fahrzeug-Controllers, Bus-Off (wenn Init/Timing falsch), gestörter Klemmen-/Power-Pfad,
Watchdog-Reset durch den HKP. Der VIP steuert Diebstahlschutz, Klemmen, Tuner, Verstärker – ein Fehlpatch legt
mehr lahm als nur CAN.

**Verdikt:** Der einzige Weg, der den VIP wirklich frei senden/als Tester arbeiten lässt. Er verletzt die feste
Regel „VIP-Firmware nie ändern" und ist risikoreich. Nur mit Daniels ausdrücklicher Anweisung und einem
erprobten Rückweg (A/B + EMB), und dann zuerst am Tisch/Backup, nicht im Auto.

### Weg 2 – IPC-Befehl vom AP, der beliebige Frames sendet

**Machbarkeit: nein (ohne Firmware-Änderung).** Belegt:
- Der Kanal `STD_CAN_MSG CMD` (HiSIP AID 0x16 FID 0x08) trägt **keine Nutzdaten**: der Handler `0x8008897A`
  springt nach `0x8003DAF8` und published Ereignis `0x231 CAN_EV_SEND_CMR_STD_MSG_REQ` mit Puffer=NULL,
  Anzahl=1. Er fordert nur erneutes Senden der 38 festen Werte an, keine ID, keine Daten.
- Alle anderen AP→VIP-Kanäle sind zweckgebunden (Diagnose-/KS-Antwort auf feste PDUs, Persistenz, SWDL,
  Theft, Power-Sync). Kein Kanal nimmt eine CAN-ID + Rohdaten entgegen.
- Die Debug-Shell (`VIPCmd`) hat keinen Befehl mit frei wählbarer ID; `can-dummies` sendet feste Dummies.
  Und sie nähme Befehle nur bei offenem Debug-Eingang an (PR #57/#58).

### Weg 3 – UDS über den Diagnose-Tunnel des Radios

**Machbarkeit: nein für Kombi/Gateway.** Belegt (`ioc-routing-pruefung.md` §4.3):
- Der Tunnel (CMR) bedient nur die **eigenen UDS-Adressen des Radios** (RX-Tabelle: 0x773, 0x700, 0x76D/6F/70,
  0x280-Varianten, 29-bit-Komponentenschutz). Ein fremdes Steuergerät hört darauf nicht als Anfrage.
- Antworten anderer ECUs (z. B. `0x77E` Kombi, `0x77A/0x710` Gateway) stehen **nicht** in der RX-Tabelle –
  der VIP würde sie nicht annehmen.
- Es gibt keine Tester-Funktion im IL (kein freier Request-Sender). Der Tunnel sendet nur **Antworten** auf
  festen PDUs.

Für UDS an Kombi/Gateway bleibt der **externe Weg über OBDLink MX+** (Thread „VZE-Schild per Gateway und MX+",
`gateway-nachladbares-routing.md`) der richtige und funktionierende – dort schreiben wir bereits die
nachladbaren Routingregeln des Fahrzeug-Gateways J533 per UDS.

### Weg 4 – Erlaubte Radio-BAP-LSG für Kombi-BAP nutzen

**Machbarkeit: teils interessant, aber Senden an den Kombi = Firmware.** Belegt:
- Der VIP ist bereits ein **BAP-Teilnehmer** und hat sogar eine **TSD-App** (Traffic Sign Display /
  Verkehrszeichen): `bap_app_tsd.c`, Ereignisse `BAP_APP_EV_TSD_IND_INT8/16/32/BYTESEQ/ERROR/ACKN`,
  `BAP_COM_PROXY_TSD_CMD/REQ`, `COM_PROXY_BAP_CARMENU_TSD_REPORT`, Funktionseinheit `SIGN_DISP`.
- Rolle: der TSD-Handler `0x800F67CA` reagiert auf HiSIP-Req-IDs (0x8001) und meldet an das **CAR-Menü** des
  AP. Das Radio ist also **Senke/Anzeige (ASG)** für das Verkehrszeichen – es **empfängt** das Schild vom FSG
  (Kamera/Assistenz) und zeigt es im eigenen Menü. Es ist **nicht** der TSD-**FSG** (Quelle).
- Die Codierung schaltet nur, **welche** BAP-Einheiten aktiv sind, sie legt keine neue FSG-Funktion an
  (belegt PR #57). Damit das Radio das Schild **an den Kombi** sendet, müsste es als TSD-FSG auftreten – das
  ist wieder eine Firmware-Änderung.

Das ist dennoch der aufschlussreichste Punkt: das Radio sitzt **schon** mit legitimen BAP-IDs auf dem
Komfort-/Kombi-Bus (Kanal AID 0x55 BAP_KOMBI). Wer den VIP-Weg je ernsthaft gehen will, würde hier ansetzen
(eine zusätzliche FSG-Funktion registrieren), nicht bei rohem CAN.

## 2. Zusammenfassung und Empfehlung

| Weg | Ohne Firmware-Patch? | Erreicht Kombi/Gateway? | Bewertung |
|---|---|---|---|
| 1 VIP-Firmware patchen + flashen | nein | ja | technisch möglich, gegen Regel, hohes Risiko, Freigabe nötig |
| 2 IPC-Befehl für freie Frames | – | nein | existiert nicht |
| 3 UDS über Radio-Diag-Tunnel | ja | nein | Tunnel nur für eigene Radio-Adressen |
| 4 Radio-BAP-LSG für Kombi-BAP | nein (nur als Senke vorhanden) | nur als Quelle via Firmware | Radio ist TSD-Senke, nicht -Quelle |

**Kernaussage:** Jeder Weg, der den VIP eigenständig mit Kombi/Gateway sprechen lässt, endet bei einer
**Änderung der VIP-Firmware** (TX-Objekt/zusätzliche BAP-FSG) und einem VIP-Reflash. Das ist der
Fahrzeug-Controller des Radios; der Patch löst zwar die AP-Protection-CRC **nicht** aus (die prüft AP-Dateien,
nicht den VIP), ist aber risikoreich und steht unter der festen Projektregel „VIP-Firmware nie ändern".

**Empfehlung:** Für Daniels eigentliches Ziel (z. B. VZE-Schild in der MFA / mit dem Gateway sprechen) bleibt
der **externe Weg über den OBDLink MX+ und die nachladbaren Routingregeln des Gateways J533** der saubere,
rückbaubare und bereits laufende Weg (Thread „VZE-Schild per Gateway und MX+"). Den VIP-Firmware-Weg (Weg 1/4)
verfolge ich nur auf Daniels ausdrückliche Anweisung und erst mit einem erprobten Rückweg.

## 3. Wenn Daniel den VIP-Weg will – saubere, risikoarme Reihenfolge (noch nichts davon gemacht)

1. Am Tisch/Backup, nie zuerst im Auto. A/B-Strategie: nur eine Partition patchen, die andere als Rückfall.
2. Zuerst **passiv** klären, welcher DCAN der Kombi-/Komfort-Bus ist (Sniffer am Radio-Stecker) – statisch
   nicht entscheidbar.
3. Kleinster möglicher Eingriff: eine **zusätzliche BAP-FSG-Funktion** (Weg 4) statt rohem CAN, weil das Radio
   dort schon legitim auf dem Bus ist.
4. Vorher EMB-Recovery (ApUpdateLight) und UART3-Konsole bereitlegen.

## 4. Methode und Grenzen

Statische Analyse von `VIP1.bin` (sha256 `e1892b72…1716`) mit `tools/vip/vip_xref.py`; QNX-Seite aus
`EXTBIN_APPS.bin` (`MostCanRouter`). Keine Originalcode-Exporte eingecheckt, kein Gerätetest. Offen: physische
DCAN↔Bus-Zuordnung (nur mit Sniffer), und ob der BAP-Stack des VIP eine zusätzliche FSG-Registrierung über
Codierung überhaupt zulässt (bisher: nein, nur Firmware).
