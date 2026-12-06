# Gateway J533: „Nachladbares Routing“ – VZE-Schild vom OBD-Stecker ins Kombi (03.12.2026)

Ziel (Daniel): Die BAP-Botschaften der Verkehrszeichenerkennung (VZA, LSG 0x21) vom OBD-Stecker aus
senden und vom Gateway zum Kombi weiterleiten lassen. Daniels Idee: das Gateway kann Routing-Regeln
nachladen. **Das stimmt, und der Weg ist jetzt vollständig aus der Firmware belegt.**

Analysiert wurde genau Daniels Gateway: **5Q0 907 530 AJ, HW F, SW 1244, „GW MQB High“, Lear**
(Autoscan 23.11.2026). Firmware: `FL_5Q0907530AJ_1244_S.frf` aus dem Gesamtarchiv, entschlüsselt mit
dem FRF-XOR-Verfahren aus bri3d/VW_Flash, Datenblock `FD_0DATA` 966 499 Byte, Format 00
(unkomprimiert), PowerPC VLE (e200, Big Endian), Ladeadresse 0x0000C000. Dekompiliert mit Ghidra
11.2.1 (Sprache `PowerPC:BE:64:VLE-32addr`, VLE-Kontext gesetzt, 6403 Funktionen). Alle Adressen
unten sind Laufzeitadressen (= Dateioffset + 0xC000).

Werkzeug: [`tools/gw-routing/gwroute.py`](../../tools/gw-routing/gwroute.py) erzeugt Regeln,
Prüfbyte und den Security-Key.

---

## 1. Ergebnis in einem Satz

Das Gateway hat **10 frei programmierbare Routing-Regeln**, die per **UDS WriteDataByIdentifier
0x2E auf DID 0x05F0–0x05F9** geschrieben werden (Security Access mit Login **20103**). Jede Regel
leitet eine CAN-ID von einem Bus auf einen anderen Bus weiter und kann die ID dabei umschreiben.
Damit lässt sich eine Regel **„Diagnose-CAN (OBD) → Komfort/Kombi-CAN, ID 0x17332110“** anlegen.
Was der MX+ dann am OBD-Stecker mit dieser ID sendet, landet beim Kombi so, als käme es von der
VZE-Kamera.

---

## 2. Die Routing-Komponente in der Firmware

| Adresse | Funktion | Bedeutung |
|---|---|---|
| 0x37060 | Konstruktor | Objekt „NachladbaresRouting“, 6 Kanal-Slots à 0x1C, NVM-Block-Objekt |
| 0x370EC | Init | liest **0x7C Byte aus EEPROM-Adresse 0x0C68** (`FUN_00037338` → `FUN_0007371c(..., 0x0C68)`) |
| 0x37190 | NVM-Callback (Ereignis 0x0B) | prüft **CRC-16/ARC** (Tabelle 0x6105A: 0000 C0C1 C181 …) über 0x78 Byte gegen gespeicherten Wert; bei Fehler Tabelle leeren, sonst anwenden |
| 0x36F58 | Anwenden | für jede aktive Regel: Empfangsfilter für die Empfangs-ID auf dem Quell-Controller anmelden |
| 0x36E28 | Empfang | Frame mit ID X auf Kanal K: jede aktive Regel mit Empfangs-ID X und Quellbus K → Frame auf dem Zielbus mit **Sende-ID** der Regel senden |
| 0x3737C | Buscode → Controller | 0x10…0x15 → FlexCAN-Objekt (siehe Abschnitt 4) |

Gespeichertes Format (EEPROM 0x0C68, 124 Byte): 10 Regeln à 12 Byte + 4 Byte (CRC-16 im unteren
Halbwort). Pro Regel intern: `+0 Sende-ID (u32)`, `+4 Empfangs-ID (u32)`, `+8 aktiv`, `+9 Zielbus`,
`+0xA Quellbus`, `+0xB Prüfbyte`.

Die Regeln werden beim Start des Gateways geladen. **Nach dem Schreiben wirkt eine Regel erst nach
einem Gateway-Neustart** (UDS 0x11 0x01 oder Zündung aus und Bus schlafen lassen).

## 3. Der Diagnosedienst (so schreibt man eine Regel)

DID-Tabelle bei 0xA6440 (Einträge `DID | Flags | Länge | Deskriptor`):

```
05F0 0500 000C -> 0xA7788  ...  05F9 0500 000C -> 0xA77D0
Deskriptor: Handler 0x000B4B40, Zugriff 03 (lesen+schreiben), Security 01, Sitzungsmaske 0C
```

`0xB4B40` verteilt auf Lesen (`0xB4970`, UDS 0x22) und Schreiben (`0xB4A30`, UDS 0x2E).
Prüfungen beim Schreiben (`0xB4A30` + `0xB4718`):

- Datenlänge muss **genau 12** sein, sonst NRC 0x13.
- DID muss 0x05F0…0x05F9 sein (Regel = DID − 0x05F0), sonst NRC 0x22.
- Quellbus und Zielbus müssen **0x10…0x15** und **verschieden** sein, sonst NRC 0x31.
- Beide CAN-IDs müssen **< 0x20000000** sein (29 Bit erlaubt), sonst NRC 0x31.
- Byte 11 muss das Prüfbyte sein, sonst NRC 0x31.

**Datenformat der 12 Byte im UDS-Request:**

| Byte | Inhalt |
|---|---|
| 0 | 0x01 aktiv / 0x00 inaktiv |
| 1 | Quellbus (0x10…0x15) |
| 2–5 | Empfangs-CAN-ID auf dem Quellbus, Big Endian |
| 6 | Zielbus (0x10…0x15) |
| 7–10 | Sende-CAN-ID auf dem Zielbus, Big Endian |
| 11 | Prüfbyte = **oberstes Byte der Standard-CRC-32** über Byte 1–10. FUN_00061020 gibt den CRC big-endian zurück, FUN_000b4718 nimmt dessen unterstes Byte = (crc>>24). Rule0 -> 0x0D. Das Gateway lehnte am Auto auch diesen Wert ab; die App sucht das Prüfbyte darum bei NRC 0x31 automatisch (0x00..0xFF). |

Das Prüfbyte ist aus `FUN_00061020` belegt: Init 0xFFFFFFFF, Tabelle bei 0x61316 (Eintrag 1 =
0x77073096, Standard-CRC-32), Endkomplement; verglichen wird das höchstwertige Byte.

Das Gateway berechnet danach selbst die CRC-16 über die ganze Tabelle und schreibt sie nach 0x0C68.

**Security Access** (`0xBAE2C`): `27 03` liefert einen 4-Byte-Seed, **Key = Seed + 0x4E87**
(0x4E87 = 20103, derselbe Login wie in den Parameterdatensätzen `LOGIN="20103"`), Antwort mit
`27 04 <Key>`. Falscher Key: NRC 0x35.

**Sitzung (belegt, 03.12.2026 abends):** Schreiben geht **nur in Sitzung 0x40 (EOL) oder 0x4F**.
Der 0x2E-Dispatcher `FUN_000bb004` (Diensttabelle 0xBABCC, Eintrag `2E -> 0x000BB004`) sucht den DID
in der Tabelle 0xA6268 und prüft vor dem Handler:

1. Zugriffsbyte des Deskriptors: `(Zugriff & 0x02)` = beschreibbar (0x03 erfüllt das).
2. Sitzungsmaske (Deskriptor +6) mit fest verdrahteten Bits: Bit0 = Sitzung 0x01, Bit1 = 0x03,
   Bit2 = 0x40, Bit3 = 0x4F. Passt die aktuelle Sitzung nicht: **NRC 0x31** – ohne den Regel-Handler
   aufzurufen. Maske 0x0C = 0x40 oder 0x4F. (Sitzungstabelle bei 0xF5168 = `01 02 03 40 41 4F`,
   r2 = 0xFCCAC, über den Funktionszeiger 0xBAD28 bei 0xF5170 gegengeprüft.)
3. Security-Typ (Deskriptor +5) = 0x01: `FUN_000b0350()` muss wahr sein, sonst **NRC 0x24**. Das Flag
   setzt nur der Schreib-Handler von **DID 0xF198 (Werkstattcode, 6 Byte)**, `FUN_000b0498`; er prüft
   den Inhalt nicht. Nach erfolgreichem Schreiben trägt das Gateway daraus F19A/F19B ein
   (`FUN_000b06d4`/`FUN_000b0068`), wie bei jeder VCDS-Anpassung.

Ein Sitzungswechsel löscht die Freischaltung (`FUN_000a7564`, `DAT_40014cd8 &= 0x4F`). Reihenfolge:
`10 40` → `27 03` → `27 04 <Key>` → `2E F1 98 00 00 00 00 00 00` → `2E 05Fx …`.
Der Handler kann beim EEPROM-Zugriff `7F 2E 78` (responsePending) senden, die Endantwort folgt.

Die Ablehnung aller 256 Prüfbytes in 1.0.13 (Sitzung 0x03) ist damit erklärt: Der Dispatcher hat in
Schritt 2 abgebrochen; die CRC wurde nie verglichen.

## 4. Welcher Buscode welcher Bus ist (belegt)

Zwei unabhängige Stellen der Firmware ergeben dieselbe Zuordnung:

1. `FUN_0003737c`: Buscode → Kanalobjekt im Small-Data-Bereich; der Kanal-Init (`~0x1B5xx`) bindet
   die Objekte an die FlexCAN-Module 0xFFFC0000…0xFFFD4000.
2. `FUN_0009edec`: Kanalobjekt → statische Routing-Tabelle (Deskriptor-Array 0xA1A6C). Der Inhalt
   jeder Tabelle verrät den Bus, weil dort steht, welche Botschaften **von diesem Bus kommen**
   (Zielmaske = 0x80 >> Tabellenindex, eine Tabelle routet nie auf ihren eigenen Bus).

| Buscode | FlexCAN | Statische Tabelle (Maskenbit) | Botschaften von diesem Bus | Bus |
|---|---|---|---|---|
| **0x10** | E 0xFFFD0000 | 0xA19D4 (0x04) | nur 0x1BFxxxxx-Diagnose | **Diagnose-CAN = OBD Pin 6/14**; einziger Kanal ohne Netzwerkmanagement |
| 0x11 | C 0xFFFC8000 | 0xA0CF8 (0x80) | Airbag_01 (0x040) | Antrieb/Fahrwerk |
| **0x12** | F 0xFFFD4000 | 0xA15DC (0x20) | **KOMBI_01 (0x30B)**, Klemmen_Status_01 (0x3C0), **VZA-ASG 0x17332101** | **Komfort-CAN mit dem Kombi** |
| 0x13 | D 0xFFFCC000 | 0xA17E8 (0x10) | PSD 0x462–0x465, **VZA-ASG 0x17332100** | Infotainment-CAN (Radio) |
| 0x14 | A 0xFFFC0000 | 0xA0FBC (0x40) | LH_EPS_03 (0x09F) | Antrieb/Fahrwerk (Lenkung) |
| 0x15 | B 0xFFFC4000 | 0xA1978 (0x08) | **VZA-FSG 0x17332110**, 0x17331910 | Extended-CAN (Kamera) |

Damit sind auch die VZA-Adressen bestätigt (aus der statischen Tabelle deines Gateways):

- **0x17332110** = VZA-FSG (Kamera), kommt vom Extended-CAN, wird werksseitig nach **0x30 = Infotainment
  + Kombi-Bus** verteilt.
- **0x17332100** = VZA-ASG Radio (Infotainment → Kamera).
- **0x17332101** = VZA-ASG **Kombi** (Kombi-Bus → Kamera). **Daniels Hypothese ist richtig.**

## 5. Die Regeln für das VZE-Schild

**Regel 0 – Hinweg (MX+ → Kombi):** Quelle Diagnose 0x10, Empfangs-ID 0x17332110, Ziel Kombi-Bus
0x12, Sende-ID 0x17332110:

```
2E 05 F0  01 10 17 33 21 10 12 17 33 21 10 0D
```

**Regel 1 – Rückweg (Kombi → MX+), zum Mitlesen der BAP-Anfragen des Kombis** (GetAll, Heartbeat-
Erwartung, Funktionsliste): Quelle Kombi-Bus 0x12, Empfangs-ID 0x17332101, Ziel Diagnose 0x10:

```
2E 05 F1  01 12 17 33 21 01 10 17 33 21 01 D1
```

Optional **Regel 2 – Radio**: dasselbe Schild auch ins Radio (Infotainment 0x13), dann zeigt die
VZE-Anzeige im Radio es ebenfalls: `python3 gwroute.py --slot 2 --dst info`.

**Rückweg / Abschalten** (Regel inaktiv, Format bleibt gültig, weil leere Regeln mit Quelle = Ziel
abgelehnt würden):

```
2E 05 F0  00 10 17 33 21 10 12 17 33 21 10 0D
2E 05 F1  00 12 17 33 21 01 10 17 33 21 01 D1
```

## 6. Ablauf mit dem OBDLink MX+ (nur nach Daniels Freigabe, Zündung an, Motor aus)

Gateway-Diagnose-IDs MQB: Anfrage **0x710**, Antwort **0x77A**.

```
ATZ
ATE0
ATH1
ATSP6                       ISO 15765, 11 Bit, 500 kBit/s
ATSH710
ATCRA77A                    nur Antworten des Gateways
ATFCSH710                   Flow Control an das Gateway (für mehrteilige Antworten)
ATFCSD300000
ATFCSM1
1040                        -> 50 40 ...   EOL-Sitzung (0x03 reicht NICHT, siehe Abschnitt 3)
2703                        -> 67 03 S1 S2 S3 S4
                            Key = Seed + 0x4E87:  python3 gwroute.py --seed S1S2S3S4
2704K1K2K3K4                -> 67 04
STPX h:710, d:2EF198000000000000, r:1                -> 6E F1 98   Werkstattcode
22 05F0 … 22 05F9           SICHERUNG: alle 10 Regeln auslesen und aufheben
STPX h:710, d:2E05F001101733211012173321100D, r:1      -> 6E 05 F0
STPX h:710, d:2E05F10112173321011017332101D1, r:1      -> 6E 05 F1
22 05F0, 22 05F1            Kontrolle
1101                        Gateway-Neustart (oder Zündung aus, ca. 1 min warten)
```

Danach im Monitor (`STP 34` bzw. Raw 29 Bit `STP 32`, `ATCAF0`, `STM`) prüfen, ob vom Kombi
0x17332101 ankommt (Rückweg-Regel), und dann als FSG 0x17332110 senden: Betriebszustand,
Funktionsliste, Heartbeat und das Schild (BAP-Inhalte wie bekannt, siehe
[`mfa-vze-schild-wege-stufenplan.md`](mfa-vze-schild-wege-stufenplan.md) und Kamera-Analyse).

## 7. Risiken und Rückweg

- Es wird **nur** die 124-Byte-Routingtabelle im EEPROM ab 0x0C68 geändert. Codierung,
  Verbauliste, Parameterdatensätze (0x0A80/0x1380/0x2380) und Firmware bleiben unberührt.
- Die Regeln leiten nur die eine ID weiter, die man angibt. Sendet der MX+ nichts, passiert nichts.
- **Vorher** alle 10 Regeln mit `22 05F0…05F9` sichern. Rückweg: Regeln mit Byte 0 = 0x00
  zurückschreiben (Abschnitt 5), Gateway neu starten.
- Ist die gespeicherte CRC-16 kaputt (z. B. Stromausfall beim Schreiben), **löscht das Gateway die
  Tabelle beim Start selbst** (`0x37190`) – der Fehlerfall ist also „keine Regeln“, nicht ein
  defektes Gateway.
- Nicht während der Fahrt testen. Die BAP-Sendung an den Kombi ist reine Anzeige.

## 8. Offene Punkte

1. ~~Sitzung~~ geklärt: 0x40 oder 0x4F, plus Werkstattcode F198 (Abschnitt 3).
2. **Kombi-Codierung:** belegt (04.12.2026): STG 17, lange Codierung Byte 5 Bit 2 =
   „Verkehrszeichenerkennung (VZE) verbaut/aktiv“, 80 → 84
   ([Anleitung](../anleitungen/vcds-kombi-vze-freischalten.md)).
3. Ob der Diagnose-CAN bei Zündung an immer aktiv ist (bei MQB üblich), zeigt der erste Monitor-Lauf.
4. Nicht verifiziert ist, ob das Gateway Frames auf dem Diagnose-CAN im Ruhezustand weckt (für den
   Test irrelevant, Zündung ist an).

## Umsetzung in der App (03.12.2026)

AppConnect+ 1.0.4 (Repo DelphiMIB2_AppConnectPlus, Branch `claude/project-thread-hqefem`, Commit 9fe7ec6),
Werkzeuge → „VZE über MX+“: Backup der 10 Regeln, Einrichten (Session 10 03, bei Ablehnung 10 40;
27 03/04; 2E + Gegenlesen), Zurücknehmen (enable=0), Testschild einmal/dauerhaft aus editierbarer
Frame-Vorlage, jede MX+-Zeile im debug.log. Alles nur „scharf geschaltet“ und mit Bestätigungsdialog.
Kombi-Freischaltung: [../anleitungen/vcds-kombi-vze-freischalten.md](../anleitungen/vcds-kombi-vze-freischalten.md).

## Fahrzeugtest 03.12.2026 (Daniel, OBDLink MX+ STN2255 v5.6.19)

- `22 05F0..05F9` liest ohne Login: alle 10 Regeln `00` (Tabelle leer = Originalzustand).
- `10 03` → `50 03 00 32 01 F4`; `27 03` → Seed `096E22BF`; Key `096E7146` → `67 04`: **Key-Formel bestätigt**.
- Mehrteiliges Schreiben braucht beim STN das Flow-Control-Paar `STCFCPA 710, 77A`, sonst `FC RX TIMEOUT`;
  eine normale Zeile > 7 Byte lehnt der Adapter mit `?` ab.
- Prüfbyte: `FUN_00061020` ist Standard-CRC-32 (Tabelle 0x61316, im Binary geprüft), big-endian
  zurückgegeben; `FUN_000b4718` nimmt `(crc>>24)` = `0x0D` für Regel 0. Das Gateway lehnte am Auto
  sowohl `0x0D` als auch `0x81` mit `7F 2E 31` ab, obwohl Felder und Länge gültig sind. Ab 1.0.13 sucht
  die App das Prüfbyte bei NRC 0x31 automatisch (0x00..0xFF, nicht-destruktiv) und protokolliert den Treffer.

### Ursache NRC 0x31 gefunden (03.12.2026, 23:10)

1.0.13 hat alle 256 Prüfbytes probiert, alle `7F 2E 31`. Ursache im Code: Sitzungsmaske 0x0C erlaubt
das Schreiben nur in Sitzung 0x40/0x4F (Abschnitt 3). **1.0.14** (AppConnect+ d21549d): `10 40`
(Fallback `10 4F`), Login, Werkstattcode `F198 = 00 00 00 00 00 00` (von Daniel freigegeben), dann die
Regeln; `7F 2E 78` wird übersprungen bzw. durch Zurücklesen bestätigt; Zurücknehmen übernimmt das
gelesene Prüfbyte. Die Prüfbyte-Suche bleibt als Rückfall an, das berechnete `0x0D` ist zuerst dran.

### Fahrzeugtest 1.0.14 (03.12.2026, 23:19) – Regeln geschrieben

`10 40 → 50 40 00 32 01 F4`, `27 03/04` ok, `2E F198 00×6 → 6E F1 98`, dann
`2E 05F0 01 10 17332110 12 17332110 0D → 7F 2E 78, 6E 05 F0` und
`2E 05F1 01 12 17332101 10 17332101 D1 → 7F 2E 78, 6E 05 F1`; beide Regeln zurückgelesen und bestätigt.
**Damit sind Sitzung 0x40, Werkstattcode-Pflicht und das Prüfbyte `(crc32 >> 24)` (0x0D / 0xD1) am Auto
bestätigt.** Die Regeln wirken nach dem Gateway-Neustart (Zündung aus/an). Nächster Schritt: Testschild.

### Testschild nach Gateway-Neustart (03.12.2026, 23:27) und nächste Schritte

Einzel- und Dauersenden laufen durch (STPX r:0 ohne Fehler), **MFA zeigt nichts**. Erwartet, denn:
1. VZE ist im Kombi noch nicht codiert (VCDS-Test am 04.12.).
2. Die Vorbelegung bis 1.0.14 war kein gültiges BAP. Ein BAP-CAN-Frame beginnt mit dem 16-Bit-Header
   `0 | Opcode(3) | LSG(6) | Funktion(6)` (Kamera-Analyse im Projektarchiv: HeartbeatStatus = 3,
   Status = 4; Standardfunktionen GetAll 01, BAP_Config 02, FunctionList 03, HeartBeat 04,
   FSG_Setup 0E, FSG_OperationState 0F). Für LSG 0x21: Status OperationState = `48 4F …`,
   HeartbeatStatus = `38 44 …`. Mehr als 6 Nutzbytes: Startframe `8L LL` + Header + 4 Byte,
   Folgeframes `Cs` + 7 Byte.

App 1.0.15: Vorlagenzeilen `BAP <Opcode> <Funktion> <Daten>` bauen den Header selbst; „Kombi mithören“
(ATSP7, Filter 0x17332100/0x1FFFFFF0, ATMA) zeigt die echten Anfragen des Kombis; MX+-Verbindung bleibt
90 s offen (die vielen „read failed“ kamen vom Neuverbinden direkt nach dem Trennen). Funktion und
Datenformat des Schildes (Kandidaten 0x10 / 0x17, RoadSigns-Serializer in der Kamera-FW) sind offen und
werden aus dem Mitschnitt bestimmt.

### Kombi-Codierbit belegt (04.12.2026)

Die Hilfe der langen Codierung (NE-Tech) zeigt für Kombi 5G1 920 757 A: Byte 5 Bit 2 = „Verkehrszeichenerkennung
(VZE) verbaut/aktiv“, Bit 3 SWA, Bit 4 PLA, Bit 7 Audiosystem (gesetzt). Daniels String entspricht dem Original
`07AD09082B80000801087A001400000000000000`. Daniel codiert 80 → 84, danach „Kombi mithören“ und Testschild.

### Kombi nach Codierung 84 (04.12.2026, 20:45)

MFA zeigt „Error: Dynamic Road Sign Display“ mit VZE-Symbol. Damit ist bestätigt: Byte 5 Bit 2 aktiviert
VZE im Kombi, und der Kombi überwacht das FSG (Kamera). Die Meldung kommt, weil kein gültiger BAP-Heartbeat/
OperationState von 0x17332110 ankommt. Nächster Schritt: „Kombi mithören“, um seine Anfragen (GetAll,
Heartbeat-Erwartung) zu sehen und den Heartbeat passend zu senden.

### Kombi-Anfragen mitgehört (04.12.2026, 20:46)

„Kombi mithören“ nach Codierung 84: 284 Frames in 15 s, alle `17332101: 18 42`. BAP-Header 0x1842 =
`0 | 001 | 100001 | 000010` = **Get, LSG 0x21, Funktion 0x02 (BAP_Config)**, in Schüben (Wiederholungen ohne
Antwort). Bestätigt: Headerformat 1+3+6+6 Bit, LSG 0x21, Regel 1 (Kombi → Diagnose-CAN) wirkt. Die Meldung
„Error: Dynamic Road Sign Display“ kommt, weil kein FSG auf BAP_Config antwortet.

App 1.0.16 „Kamera spielen“: antwortet mit `Status BAP_Config` (Header 0x4842 + 6 Byte: BAP-Version Maj/Min,
Klasse, Unterklasse, Datenformat Maj/Min; Belegung aus öffentlichem BAP-RE, unbestätigt) und probiert 36
Kandidaten; Annahme = Kombi fragt danach eine andere Funktion. Danach FunctionList (`78 03 80 00 00 00 00 00`
= Fkt 01–04, 0E, 0F, 10), Heartbeat `38 44 0A`, OperationState `48 4F 00`. Empfang per `STPX …, t:250, r:4`
mit `ATSP7`, `ATH1`, `ATCRA 17332101`.

### „Kamera spielen“ 1.0.17 (04.12.2026, 21:08) und BAP_Config aus der Kamera-Firmware

1.0.17 antwortete 1–5 ms (App-seitig) nach jeder Anfrage; 25 Kandidaten mit Klasse 0 ohne Reaktion, der Kombi
fragt unverändert alle ~5,1 s `Get BAP_Config`. Gateway-Code geprüft: `FUN_00036f58` meldet für jede aktive
Regel die Empfangs-ID am Quellkanal an, `FUN_00036e28` routet symmetrisch – Regel 0 (Diagnose → Kombi) ist
gleich aufgebaut wie die nachweislich wirkende Regel 1.

Kamera-Firmware 5Q0 980 653 G SW 0060, `FD_1DATA` Offset 0x8F04 (BAP-Konfigtabelle neben der CAN-ID-Tabelle
0x380–0x4B0): `03 00 19 00 04 01` und `03 00 21 00 03 04`. Gelesen als BAP_Config-Daten: BAP 3.0, Klasse =
LSG (0x19 bzw. 0x21), Unterklasse 0, Datenformat 4.1 bzw. **3.4**. Die Kamera bedient zwei LSGs (0x19 auf
0x17331910, 0x21 auf 0x17332110). App 1.0.18 probiert `03 00 21 00 03 04` zuerst.

### DURCHBRUCH: Kombi nimmt die emulierte Kamera an (04.12.2026, 21:22, App 1.0.18)

Ablauf laut Log (Kombi 0x17332101 → MX+, MX+ 0x17332110 → Kombi über Regel 0):
1. `18 42` Get BAP_Config → Antwort `48 42 03 00 21 00 03 04` → **angenommen** (Kombi wechselt die Frage).
2. `18 43` Get FunctionList → Antwort Mehrteiler `80 08 48 43 78 03 80 00` + `C0 00 00 00 00`.
3. `18 41` GetAll (5×, unbeantwortet) → 4. `18 4F` Get OperationState → `48 4F 00` → 5. `18 50` Get Fkt 0x10
   (unbeantwortet) → Kombi verstummt, MFA „Error: Dynamic Road Sign Display“ **mit Gong** (erstmals; vorher
   ohne Gong = Kamera nie gesehen, jetzt = Kamera gesehen und verloren).

Bestätigt: Regel 0 wirkt (Kombi reagiert auf unsere Frames), BAP_Config der Kamera = BAP 3.0, Klasse 0x21,
DF 3.4, FunctionList-Format (Bit 7 von Byte 0 = Fkt 0) wird akzeptiert. App 1.0.19: GetAll abwechselnd als
StatusAll (Fkt 01) und als Einzel-Status, Fkt 0x10 = `01` (Annahme: CBAPVzaOnSer = VZA ein), Antworten per
`ANTWORT <Fkt> <Daten>` in der Vorlage editierbar.

### Test App 1.0.19 (04.12.2026, abends)

BAP_Config wieder angenommen. GetAll 5× gefragt, weder StatusAll `48 41 00 01` noch Einzel-Status angenommen.
Get 04 → `48 44 0A` angenommen. Get 0x10 5× gefragt, `48 50 01` jedes Mal abgelehnt (erneute Frage), danach
Funkstille + Fehler. Ursache: falsche Datenlänge (siehe nächster Abschnitt, 0x10 = 120 Byte).

### Funktionstabelle LSG 0x21 aus der Kamera-Firmware (FD_1DATA, NEC-Teil)

Öffentliche Quellen (MIGINC/BAP_RE README) kennen für VZA nur die CAN-IDs. Die Kamera-Firmware
5Q0 980 653 G SW 0060 enthält die vollständige Deskriptortabelle (`FD_1DATA` ab 0x993C für LSG 0x19, ab
**0x9AC8 für LSG 0x21**, 36-Byte-Einträge `<LSG> <Fkt> .. 90 <Typ> 00 00 00 <Art> 00 <Länge16 LE> ..`) und
eine Längentabelle ab 0x9648 (`<ptr> <Länge16> <Flags16>`):

| Fkt | Länge | Typ (Byte 4) | Bedeutung (Standard bzw. Vermutung) |
|---|---:|---|---|
| 01 | 146 | 02 | GetAll (Pufferlänge für StatusAll) |
| 02 | 6 | 02 | BAP_Config (`03 00 21 00 03 04`, bestätigt) |
| 03 | 8 | 02 | FunctionList |
| 04 | 1 | 02 | HeartBeat |
| 0D | 1 | 06 (setzbar) | vermutl. VZA ein/aus (Kombi-Menü) |
| 0E | 1 | 02 | FSG_Setup |
| 0F | 1 | 02 | FSG_OperationState |
| **10** | **120** | 02 | **RoadSigns** (3 × 40 Byte) |
| 11 | 2 | 06 (setzbar) | Einstellung, 2 Byte (Filter/Anhänger?) |
| 12 | 1 | 02 | Status, 1 Byte (SystemMessage?) |
| 13 | 1 | 02 | Status, 1 Byte (Trailermode?) |

LSG 0x19 (zweite Kamera-LSG, 0x17331910): 01=26, 02=6, 03=8, 04=1, 0D..0F=1, 10..12=2. FunctionList der
Kamera für LSG 0x21 damit `78 07 F0 00 00 00 00 00` (Fkt 01–04, 0D–13).

### RoadSigns-Aufbau aus dem Kamera-ARM-Code (FD_3DATA, Thumb-2, Basis Datei 0x240000 = 0x80000000)

- `0x80094BCE` baut die 120 Byte: drei Schilder zu je 0x28 = 40 Byte, je Schild Byte 0 = Typ, Byte 1 = Wert,
  Byte 2 = Zusatzzeichen (aus Objekt +0x5A1..0x5A3), Byte 3..39 = `memcpy(…, 0x25)` aus einem genullten Puffer.
- Typ/Wert kommen aus `0x800D9B94` (interner Zeichencode → 2 Byte). Tabellen zur Laufzeit von `0x800D9C00`
  angelegt (mit unicorn emuliert): Code ≤ 0x7F: Typ = (Code >> 5) + 1, Wert = km/h aus Tabelle (Index Code & 0x1F:
  1→5, 2→10 … 15→75, 16→80, 17→90 … 24→160, 28→200, 30→250); Code > 0x7F: Typ 5..15 (Sonderzeichen wie Ende/
  Überholverbot), Wert 0.
- Tempolimit 50 km/h = Schild 1 `01 32 00` + 37 × `00`, Schild 2/3 genullt.
- `0x8009486A` baut daraus zusätzlich die 12-Byte-Form „Simple“ (3 × [Typ, Wert, Zusatz, 00]), die in der
  BAP-Tabelle von LSG 0x21 nicht vorkommt (intern).
- Die 40-Byte-Struktur wird vom Serializer `0x80691AA0` unverändert byteweise übertragen; die BAP-Länge der
  Fkt 0x10 ist ebenfalls 120 → sehr wahrscheinlich 1:1-Weitergabe. Nicht am Fahrzeug bestätigt.

App 1.0.20: Funktionsliste wie Kamera, Antworten mit den Längen der Tabelle (kürzere Vorlagen-Daten werden mit
00 aufgefüllt), 0x10 = `01 <km/h> 00` + Nullen, GetAll in fünf Formatvarianten nacheinander (Daten 0D–13 am
Stück, [Fkt][Länge][Daten], mit Heartbeat-Byte, beides mit 04, Einzel-Status), Mehrteiler-Sendedauer im Log.

### Test App 1.0.20 (04.12.2026, 21:49): Handshake vollständig, Fehler weg

Log: Get BAP_Config → `03 00 21 00 03 04` angenommen; Get FunctionList → `78 07 F0 00 00 00 00 00` angenommen;
Get GetAll → **Variante 0 beim ersten Versuch angenommen** (Status Fkt 01, 127 Byte = Daten 0D..13 am Stück:
`01 00 00` + 120 Byte RoadSigns `01 32 00 …` + `00 00 00 00`), 19 Frames in 576 ms gesendet. Danach keine
Anfrage mehr, nur noch Heartbeat `38 44 0A` jede Sekunde. **MFA-Fehler „Dynamic Road Sign Display“ ist weg.**
Kein Schild sichtbar (Fahrzeug stand). Damit bestätigt: StatusAll-Format = Daten aller Eigenschaften in
Funktionsreihenfolge ohne Zwischenbytes; Längen aus der Kamera-Tabelle stimmen.

App 1.0.21: nach dem Handshake alle 6 s Status Fkt 0x10 als eigene Nachricht (wie eine Kamera bei Schildwechsel),
abwechselnd Tempo und Tempo+10. Offene Punkte: MFA-Seite/-Haken für Verkehrszeichen, Anzeige ggf. erst ab
Fahrt, Typ-/Wert-Kodierung am Fahrzeug bestätigen.

### ERFOLG: Schild in der MFA (04.12.2026, 21:59, App 1.0.21)

Daniel: „Es funktioniert!!! So halb. Irgendwann kam 50 und später 60 Schild und dann irgendwann wieder road sign
error.“ Log (handy/debug.log, mib2-logs-20261204-220203):
- 21:59:52 Handshake: BAP_Config, FunctionList, GetAll Variante 0 (127 Byte) angenommen.
- Ab 21:59:54 alle ~6,5 s Status Fkt 0x10 (`80 78 48 50 01 32 00 00` + 17 Folgeframes, 0,7–1,2 s Sendedauer),
  abwechselnd `01 32 00` (50) und `01 3C 00` (60) → **MFA zeigt 50 bzw. 60 km/h**. Damit am Fahrzeug bestätigt:
  RoadSigns = 120 Byte, Schild 1 = [Typ 01 Tempolimit, Wert km/h, Zusatz 00], Rest 00; Anzeige auch im Stand.
- 22:00:43 Kombi beginnt den Handshake neu (Get BAP_Config, FunctionList, GetAll); App antwortete wegen eines
  Zählers mit GetAll-Variante 1 (TLV) – der Kombi fragte danach nicht erneut, das Schild lief weiter.
- 22:01:26 letzter Heartbeat, danach 13 s Bluetooth-Hänger → STPX-Zeitüberschreitung → App beendet „Kamera
  spielen“ und trennt den MX+ → Kombi verliert die Kamera → „Error: Dynamic Road Sign Display“.

App 1.0.22: „Kamera dauerhaft“ (bis Stopp, Neuverbindung nach 2 s bei Abriss), angenommene GetAll-Variante
bleibt erhalten (Wechsel nur, wenn der Kombi binnen 3 s erneut fragt), Dauerbetrieb zeigt das eingetragene Tempo.
Nächster Schritt: Tempo aus der App-Quelle (GPS/OSM-Limit) live ins Schild.

### Rückfall 1.0.22 und Lösung 1.0.23 (04.12.2026, 22:13–22:35)

1.0.22 „Kamera dauerhaft“ (70 km/h) und der 50/60-Test: Handshake angenommen, kein Fehler, aber **kein Schild**.
Vergleich aller Läufe: Schilder waren nur sichtbar, nachdem der Kombi beim zweiten Handshake GetAll im Format
**[Fkt][Länge][Daten] je Eigenschaft 0D..13** (Variante 1, 141 Byte) bekommen hatte. Variante 0 (Daten am Stück)
nimmt der Kombi ohne Nachfrage an, verwertet sie aber nicht. Statuswerte 0D/0E/0F = 0D/01/01 änderten nichts.
App 1.0.23 schickt GetAll fest als Variante 1 (Vorlagenzeile `GETALL 1`) → Daniel 22:35: **„Funktioniert!“**

**Bestätigt:** StatusAll (Antwort auf GetAll, Fkt 01) = für jede Eigenschaft `<Fkt> <Länge> <Daten>`, z. B.
`0D 01 01 0E 01 00 0F 01 00 10 78 <120 Byte> 11 02 00 00 12 01 00 13 01 00`.

### 1.0.23 voll bestätigt, 1.0.24 automatisch mit OpenStreetMap (04.12.2026, 22:38)

Daniel: 50/60-Test und „Kamera dauerhaft“ (festes Tempo) zeigen das Schild dauerhaft. Auftrag: Tempolimit aus
OpenStreetMap, MX+-Verbindung automatisch im Hintergrund.

App 1.0.24 „VZE automatisch“ (Werkzeuge > VZE, Abschnitt 4):
- `VzeAutoService` (Vordergrunddienst, Typ connectedDevice + location). Start: Bluetooth-Verbindung eines Geräts
  (Auto-Radio beim Einsteigen, Manifest-Empfänger `ACL_CONNECTED`), Android Auto (FahrzeugService), App-Start.
  Ende: Trennung genau des Geräts, das den Start ausgelöst hat (Radio aus), oder 10 min ohne MX+.
- Tempo aus `LimitService` (GPS + Overpass `maxspeed`, bestehender Code): Zahl → Schild, „frei“/unbekannt → kein
  Schild. `VzeMx.startCamera(speedNow)` fragt das Tempo laufend ab und sendet bei Änderung sofort Status Fkt 0x10.
- MX+-Verbindung: bei Fehler Neuverbindung nach 2, 4, 6 … bis 30 s.
- Voraussetzungen (einmalig): Akku-Optimierung für die App aus (sonst verbietet Android den Start eines
  Vordergrunddienstes aus dem Hintergrund), Standort „Immer erlauben“ (sonst kein GPS im Hintergrund).
- Bekannte Grenze: Nach Zündung aus sendet die App Heartbeats, bis das Radio-Bluetooth trennt; ohne Trennung
  endet der Dienst erst, wenn der MX+ nicht mehr erreichbar ist. Der Startfehler (Kombi fragt vor App-Verbindung)
  bleibt bis zum WiCAN-Pro-Emulator (firmware/wican-vze im App-Repo).

### Test 1.0.24 (04.12.2026, 22:48) und 1.0.25

Log mib2-logs-20261204-225118: „VZE automatisch“ startete nicht (keine Logzeile; Bedingung Schalter/scharf/MX+
nicht erfüllt, Abbruch war stumm). OSM: alle Overpass-Server „Binding socket to network 443 failed: EPERM“ =
Android verweigert die Bindung ans Mobilfunknetz (Datensparmodus/Hintergrunddaten). GPS gut (9 Sat., 10 m).
1.0.25: bei EPERM Wiederholung ohne Netzbindung (5 min gemerkt), VZE-auto schreibt den Grund für „kein Start“.
1.0.26: Im Heim-WLAN meldete 1.0.25 „Unable to resolve host overpass-api.de“ – `Net.internet()` band trotz WLAN
mit Internet an Mobilfunk. Jetzt keine Bindung, wenn das Standardnetz bestätigtes Internet hat; jeder Netz-/DNS-
Fehler wird ungebunden wiederholt.
1.0.27 (Logcat 05.12.2026 14:38): Absturz `SecurityException` in `LimitService.onCreate` – Android 14+ verbietet
`startForeground(type=location)` aus dem Hintergrund, solange Standort nicht „Immer erlauben“ ist. Jetzt Fallback auf
Typ dataSync (Log-Zeile mit Grund), scheitert auch das: Status + stopSelf statt Absturz. Gleiches Muster in
VzeAutoService (connectedDevice|location -> connectedDevice). GPS im Hintergrund braucht weiterhin „Immer erlauben“.

### Fahrt 05.12.2026 15:41–16:19 (Log mib2-logs-20261205-161942, App lief noch als 1.0.26)

- Alle Hintergrundstarts (11:13, 15:04, 15:30, 15:38) stürzten mit der `LimitService`-SecurityException ab (in 1.0.27
  behoben). Nur die Starts beim Öffnen der App (15:41, 16:16) liefen.
- Kamerakette einwandfrei: BAP_Config angenommen, GetAll Variante 1, Status Fkt 0x10 alle ~6 s (0,5–2,4 s Sendezeit über
  MX+). Schilder 30 / 70 / 50 km/h wurden 16:13–16:19 gesendet.
- Gefahren wurde nur 16:12–16:19 (GPS bis 67 km/h); 15:48–16:11 Stand. GPS stoppte 15:56–16:09 im Hintergrund
  (kein Standort „Immer“).
- OSM ist die Schwachstelle: overpass-api.de HTTP 502 / 15-s-Timeouts, overpass.private.coffee und overpass.kumi.systems
  liefern XML statt JSON, nur maps.mail.ru antwortete (7,6 s, später Timeout/504). Dadurch 16:14:31–16:18:34 kein Schild
  während der Fahrt. Wohnstraßen ohne `maxspeed` (residential) und tertiary ohne Tag ergeben „kein Schild“; „keine Straße in der
  Nähe“ löscht das Schild sofort.
- 15:30 startete VZE-auto durch ein anderes Bluetooth-Gerät (EE:9D:B1:97:CF:0E), nicht das Radio (FC:93:48:2F:98:ED).

Gesammelte App-Fixes (umgesetzt in App-Commit 6cd4986 mit [skip ci], nicht gebaut, Regel 05.12.; Host-Test OsmLimit grün):
1. OSM-Cache: größeres Gebiet (ca. 1–2 km) pro Abfrage laden und lokal auswerten, Server-Ausfall überbrücken; Ursache der XML-
   Antworten (Fehler-/Rate-Limit-Seite) prüfen und Server-Reihenfolge nach Erfolg sortieren.
2. Schild halten: bei OSM-Fehler, „keine Straße“ oder Abschnitt ohne Tag auf derselben Straße letztes Limit bis ca. 60 s behalten.
3. Implizite Limits DE: `maxspeed:type`/`zone:maxspeed`/`source:maxspeed` (DE:urban 50, DE:rural 100, DE:zone30 30)
   auswerten; residential ohne Tag = 50.
4. VZE-auto-Auslöser nur das Radio (gemerkte Adresse des Geräts, mit dem Android Auto lief), nicht jedes Bluetooth-Gerät.

### 1.0.28 (05.12.2026, gebaut auf Daniels Anweisung „Bau sie“)

Enthält die gesammelten Fixes (Cache 1,2 km, Schild 60 s halten, Start nur durchs gelernte Radio, Fehlerseiten im Log) und
die vollständige Regel für Straßen ohne `maxspeed` (Daniel: „Straßen ohne maxspeed werden nicht angezeigt“):
1. `maxspeed:type` / `zone:maxspeed` / `source:maxspeed` (DE:urban 50, DE:rural 100, DE:zone30 30 …).
2. residential = 50, living_street = Schritt (7, kein Schild), motorway = frei.
3. trunk/primary/secondary/tertiary/unclassified/road: 50 innerorts, 100 außerorts (StVO § 3).
   Innerorts = Position liegt in einem landuse-Polygon (residential/commercial/industrial/retail, in derselben Overpass-
   Abfrage geladen) oder mindestens zwei andere Wohnstraßen liegen innerhalb 120 m. Grund: Die Ortstafel-Grenze ist in OSM
   kaum gemappt, beide Ersatzsignale sind in Deutschland flächendeckend vorhanden.
Grenzen: Außerorts-Strecken ohne Tag mit tatsächlich 70/80 zeigen 100; ein Ortsrand ohne landuse-Fläche kann bis zu
120 m zu früh/spät umschalten. Host-Test OsmLimitTest deckt 50/100/landuse/Dichte ab.

### Log 05.12.2026 16:19–16:49 (noch 1.0.26)

- Alle vier Overpass-Server fielen 16:20–16:27 gleichzeitig aus (502/504/XML) – 1.0.28 überbrückt mit 1,2-km-Cache und
  60 s Halten und schreibt den Text der XML-Fehlerseiten ins Log.
- residential ohne Tag 16:25 → kein Schild: in 1.0.28 gelöst (50).
- NEU: Nach Zündung aus/an (16:28–16:39) verdrängten sich Dashboard-OBD und VZE-Kamera gegenseitig am MX+ (nur eine SPP-
  Verbindung): `closeLink` gab das OBD-Pollen frei, das Dashboard verband sofort, VZE schloss es wieder. Fix gesammelt
  (App-Commit 74ff598, [skip ci]): Pollen bleibt pausiert, solange die Kamera läuft.
- Kamera nach Neustart 16:39:46 verbunden, Handshake angenommen 16:39:53 – der Startfehler davor bleibt bis zum WiCAN-Modul.

### 1.0.29 (05.12.2026, Daniel: „OSM Stabilität verbessern“, „Bau direkt was“)

Screenshot 16:52 (1.0.28): „OSM nicht erreichbar (kein Mobilfunk-Internet: overpass-api.de HTTP 502 nach 369 ms …)“ – ein
502 nach 0,4 s ist eine Server-Antwort (Drosselung/Überlast), das Internet war da (5G). Änderungen (App-Commit 4dc0877):
- **Kacheln statt Umkreis:** feste Kacheln 0,02° × 0,03° (≈ 2,2 × 2,1 km), Overpass-Abfrage per bbox. Die Rohantwort wird im
  Handy gespeichert (`files/osm/<y>_<x>.json`, 30 Tage gültig, danach im Hintergrund erneuert, max. 60 MB, älteste zuerst
  gelöscht). Einmal gefahrene Strecken funktionieren danach ohne Server.
- **Vorab laden:** aktuelle Kachel, Kacheln 0,6 und 1,5 km voraus (Kurs), Nachbarkacheln näher als 400 m; Abgleich gegen alle
  geladenen Kacheln der 3×3-Umgebung.
- **Server:** overpass-api.de, lz4./z.overpass-api.de, overpass.private.coffee, overpass.kumi.systems, maps.mail.ru,
  overpass.openstreetmap.fr. Letzter funktionierender zuerst, je Server Backoff 1/2/4/8/15 min; liefert POST keine JSON,
  ein GET-Versuch; Fehlerseiten-Text im Log.
- **Meldung:** „OSM-Server überlastet, halte Cache“ wenn ein Server mit HTTP-Fehler/Fehlerseite antwortete.
- MX+-Konflikt (74ff598) enthalten. Host-Test OsmTilesTest (Schlüssel, bbox, Backoff, Cache nach Neustart, Kachel voraus).

### 1.0.30 (05.12.2026): Dongle-Tunnel über die Rückverbindung von aa-proxy-rs

Daniel unterwegs ohne Kartenleser, App fand den Dongle nicht. Ursache: Android Auto fordert das Dongle-WLAN per
WifiNetworkSpecifier an; andere Apps können dort keine Verbindungen öffnen. aa-proxy-rs (41e245a, src/proxy.rs `tcp_bridge`)
verbindet sich während einer AA-Sitzung selbst zu <Handy>:9998 und leitet reine TCP-Bytes an 127.0.0.1:80 (Web/WS) weiter,
genau eine Verbindung je Port, 1 s nach Ende neu. App-Commit 3d66c9f: `ReverseBridge` (Listener 0.0.0.0:9998 ab App-Start),
`WsLink(Socket, …)` (Upgrade über angenommenen Socket), `DongleLink` versucht zuerst die Rückverbindung, dann die WLAN-Suche.
Hält die aa-proxy Companion-App den Port, meldet die App „Port 9998 belegt“. Nachweis im Dongle-Log: `[ws] incoming ws message`.

### 1.0.31 und Flash-Kanal (05.12.2026)

Tunnel App→Dongle steht (1.0.30), Flashen scheitert: Hook meldet btx=8, brx=0 (Radio antwortet nicht). Karte: RC53-AA6X,
link=1, Protokoll 6.2 (GEM-Status). Statisch geprüft (aa-proxy-Thread): Dongle-Weg korrekt, Radio-Hookpfad (six_gal Schritt 3,
Controller::routeMessage-Wrapper, qout) für libautoreceiver v6/v61/v62/v7 korrekt; Ursache muss ein Laufzeitzustand sein
(aa6.log `I lib=… hooks=` Bit 0x4/0x2, `E hook not set, step N`). Menü-Patch `menu-linkdiag.patch` (Status zeigt AA-Hooks,
Hook-Fehler, App-Link-Zähler; Eintrag „Log aalink anzeigen“) an den Paket-Thread. App 1.0.31 (43d6892): klarere Fehlermeldung
bei btx>0/brx=0.

### Tempolimit-Quelle: Bewertung Google/HERE/TomTom (05.12.2026, Daniel: „Die Daten von osm sind nicht gut“)

| Quelle | Machbarkeit | Kosten | Bewertung |
|---|---|---|---|
| Google Roads API speedLimits | nur mit Asset-Tracking-Vertrag freigeschaltet | kostenpflichtig | nicht nutzbar |
| Schild aus Google Maps/Waze per AccessibilityService | unbelegt (Maps zeichnet bei AA auf virtuellen Bildschirm, Schild ist Grafik); bricht bei Updates; Waze-AGB | 0 | höchstens Experiment |
| HERE Map Attributes API (Tempolimit-Ebenen je Kachel) | passt zum Kachel-Cache (1 Anfrage je Feld), professionelle Daten (Quelle der VW-Navi-/VZE-Daten), implizite Limits enthalten | Gratiskontingent, API-Schlüssel nötig | **Empfehlung**, OSM als Rückfall |
| TomTom Reverse Geocode mit Tempolimit | einfach, 1 Anfrage je Position | ca. 2.500/Tag gratis | Alternative |

Umsetzung gesammelt (nicht gebaut): HERE als Hauptquelle mit Schlüsselfeld in der App (Schlüssel nie im Repo), OSM-Rückfall.

## HERE als Tempolimit-Hauptquelle (gesammelt, App-Commit 5208879, 05.12.2026)

Entscheidung Daniel 05.12. 17:35 ("Dann nimm here"): Google Maps liefert Drittanbietern keine Tempolimits
(Roads API speedLimits nur Asset-Tracking-Vertrag), HERE schon. Umsetzung `HereLimit.java`:

- Abfrage `https://revgeocode.search.hereapi.com/v1/revgeocode?at=<lat>,<lon>&types=street&limit=1&showNavAttributes=speedLimits&apiKey=<key>`.
- Ausgewertet: `items[0].navigationAttributes.speedLimits[]` (`maxSpeed`, `speedUnit`, `direction`). Bei mehreren
  Einträgen gewinnt der, dessen Kompassrichtung zur GPS-Fahrtrichtung passt; 0 = unbegrenzt.
- Neue Abfrage erst nach 120 m Bewegung oder 20 s, Wert gilt 250 m / 90 s → etwa 3-6 Abfragen pro Minute Fahrt
  (Freemium-Kontingent 30 000/Monat ≈ 80-160 Fahrstunden). Fehler: Backoff 15 s bis 10 min; 401/403/429 im Status.
- Kein HERE-Wert → bisherige OSM-Kette (Kacheln, Cache, implizite Limits) unverändert.
- Schlüssel: Eingabefeld (Passwort) in Werkzeuge > VZE > "4. Automatisch", nur in den SharedPreferences des Handys,
  nie im Repo, nie im Log (Exception-Texte werden davon bereinigt). Ohne Schlüssel läuft alles wie bisher mit OSM.
- Status: gesammelt, nicht gebaut (Regel 05.12. 15:48). Ungetestet gegen die echte API (Container hat keinen Zugang).

## Großflächiger Cache: HERE-Kacheln, Vorabbereich, Vorladen (gesammelt, App-Commit ac19b4c, 05.12.2026)

Daniel 05.12.: "Lässt sich großflächig cachen um Abfragen zu minimieren?" und "Mach mal mehr Cache, mit
Ablaufdatum und automatisch Erkennung wenn ein Bereich nicht im Cache liegt".

- **HERE-Kacheln statt Einzelabfragen** (`HereTiles.java`): Map Attributes API v8,
  `https://smap.hereapi.com/v8/maps/attributes?in=tile:<id>&layers=SPEED_LIMITS_FC<n>,ROAD_GEOM_FC<n>`.
  Kachelung laut HERE-Doku: Level = FC + 8, Größe = 180°/2^Level, tileY = trunc((lat+90)/Größe),
  tileX = trunc((lon+180)/Größe), ID = tileY·2·2^Level + tileX (Hosttest prüft das Doku-Beispiel 1371046).
  FC5 ≈ 2,4 × 1,6 km, FC1 ≈ 39 × 25 km. Zeilen beider Ebenen werden über LINK_ID verbunden;
  FROM_REF_SPEED_LIMIT gilt in Geometrierichtung (ab erstem Punkt), TO_REF entgegen; 999 = unbegrenzt,
  998 = variabel (ignoriert). Geometrie: 1e-5°, erster Wert absolut, Rest Deltas, leer = 0.
  Die Links werden zu `OsmLimit.Way` und laufen durch denselben Abgleich (Abstand + Fahrtrichtung).
  Reihenfolge: HERE-Kachel → HERE-Reverse-Geocoding (nur wo nicht alle 5 FC-Kacheln geladen sind) → OSM.
- **Ablaufdatum**: jede Kachel (OSM und HERE) gilt 30 Tage (Dateizeit). Abgelaufene Kacheln bleiben nutzbar
  und werden beim nächsten Vorbeifahren neu geladen. Grenze je Cache 200 MB, älteste Kacheln zuerst gelöscht.
- **Automatische Erkennung fehlender Bereiche**: bei jeder GPS-Position prüft `nextMissing`, welche Kacheln
  fehlen oder abgelaufen sind: eigene Kachel, Nachbarn bis 800 m (8 Richtungen), 0,6/1,5/3 km voraus,
  ab 80 km/h auch 5 km. Fehlende werden nacheinander geladen (Backoff 30 s bis 5 min pro Kachel).
- **Umgebung vorladen** (`CachePreload.java`, Knopf in Werkzeuge > VZE): alle Kacheln im Umkreis 15 km um die
  letzte Position, nächste zuerst, nur im unbegrenzten Netz (WLAN), überspringt aktuelle Kacheln, bricht bei
  WLAN-Verlust ab; bei HERE 401/403/429 nur HERE-Teil abbrechen. Overpass mit 1 s Pause pro Kachel.
- **Status in der App**: "Kartencache: OSM n Kacheln, x MB (k abgelaufen) · HERE …" plus Vorlade-Fortschritt.
- Offen/ungeprüft: echtes Antwortformat der Map Attributes API (Parser tolerant: Tiles/Rows groß oder klein),
  Freikontingent der Map Attributes API, HERE-Bedingungen zur Speicherdauer (allgemeine B2B-Bedingungen
  enthalten keine Grenze; plattformspezifische nicht gelesen). Nicht gebaut (Sammelregel).

## HERE-Rückfall auf OSM abgesichert (gesammelt, App-Commit 16eadc8, 05.12.2026)

Daniel 05.12. 21:07: "HERE-Tempolimits so einbauen, dass wenn HERE nicht benutzt werden kann, sei es aufgrund
fehlender API-Keys oder andere Fehler, ein Fallback auf OSM stattfindet." Umsetzung `HereGate.java`:
- Kein Schlüssel → nur OSM (wie bisher). HERE ohne Wert, Netzfehler, Timeout, HTTP 5xx, unlesbare Antwort →
  OSM für diese Position, HERE wird nach dem normalen Backoff wieder gefragt.
- HTTP 401/403 (Schlüssel abgelehnt / Dienst nicht freigeschaltet) und 429 (Kontingent) → HERE 10 min komplett aus
  (Einzelabfrage, Kacheln, Vorladen), Status "HERE-Fehler …, OSM aktiv (noch n min)". Neuer Schlüssel hebt die Sperre auf.
- Hosttest `HereGateTest` (21 Prüfungen). Nicht gebaut (Sammelregel), Sammelpunkt A1 für 1.0.32.

## HERE-Monatsgrenze aus dem HERE-Konto (gesammelt, App-Commit siehe Log, 05.12.2026)

Daniel 05.12. 21:51/21:52: Option, nicht über das Limit zu gehen; "zählen würd ich das nicht, sondern aus dem
Account extrahieren". HERE kann im Base Plan keine harte Transaktionsgrenze pro App setzen (HERE-KB
"cannot set transaction limit per HERE app id"), daher prüft die App selbst:
- `HereUsage.java`: Token per `POST https://account.api.here.com/oauth2/token` (grant_type=client_credentials,
  OAuth-1.0-Signatur HMAC-SHA256 mit Access Key ID/Secret; Signatur gegen Python-Referenz geprüft), dann
  `GET https://usage.bam.api.here.com/v2/usage/realms/{orgId}?startDate=<Monatsanfang UTC>&endDate=<jetzt>`
  (Bearer, X-Correlation-ID), Summe `usageValue` der Einträge mit valueDriver "Transactions" (sonst Kategorie
  LocationServices), Seiten über nextOffset. Abruf beim Fahren höchstens alle 30 min, Knopf "Verbrauch abrufen".
- `HereGate`: ab Grenze (Standard 25 000, einstellbar) bis Monatsende nur OSM; neuer Monat hebt die Sperre auf.
  Ohne Kontozugang keine Überwachung (Hinweis in der App). Hosttest erweitert.
- Zugangsdaten (Access Key ID, Secret, Org-ID) nur in den App-Einstellungen, nie in Chat, Repo, Log.
- Ungeprüft gegen die echte API; Datenverzögerung laut HERE stündliche Abrechnung.

## HERE-Kacheln abgeschaltet, Einzelabfragen mit Speicher (gesammelt, 05.12.2026)

- Die Map Attributes API (Kacheln) ist seit März 2025 nur im HERE-Enterprise-Plan (HERE-KB "cannot access
  HERE Route Matching or Map Attributes API"); mit Daniels Base-Plan-Schlüssel scheitert jede Kachelabfrage.
  `HereTiles.ENABLED = false`: keine HERE-Kacheln, kein HERE-Vorladen; "Umgebung vorladen" lädt nur OSM.
- Ersatz `HereCellCache`: jedes Ergebnis einer HERE-Einzelabfrage (revgeocode speedLimits) wird pro Zelle
  (0,0005° × 0,0008° ≈ 55 × 55 m) und Fahrtrichtungssektor (8 × 45°) 30 Tage gespeichert
  (files/here_cells.txt, nur anhängen, beim Laden verdichtet, max. 200 000 Einträge). Auch "kein Limit" wird
  gespeichert. Bekannte Strecken kosten keine Abfrage; Status zeigt Treffer/Abfragen.
- Vorher behoben (gleicher Tag): Vorladen zeigt HERE-/OSM-Fehler, überspringt Fehler, Pausen mit Countdown,
  Stopp per eigenem Flag; Kachelfehler sperren nur Kacheln; Knopf "HERE testen (ohne Fahrt)".
