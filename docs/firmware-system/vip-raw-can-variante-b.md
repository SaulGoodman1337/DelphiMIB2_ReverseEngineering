# VIP-Patch Variante B: Roh-CAN über das Radio (Entwurf)

Stand 05.12.2026. Reine Host-Analyse, **kein Gerätezugriff, kein Flashen.** Daniel hat am 05.12. „Raw CAN"
gewählt (lesen **und** senden beliebiger Frames über das Radio). Dieses Dokument hält den belegten Einsprung
im DCAN-Treiber des VIP und den Patch-Entwurf fest. Fortsetzung von `vip-bap-fsg-einsprung.md` (Build-Harness)
und `vip-firmware-weg-vorbereitung.md` (Recovery/Flash-Tor). Adressen gegen `VIP1.bin` Version 1251.

## 0. Reichweite (physische Grenze, kein Software-Thema)

Das Radio erreicht nur die CAN-Segmente, an denen es angeklemmt ist (sein Infotainment-/Komfort-CAN) plus
das, was das Gateway (J533) dorthin routet. „Roh-CAN über das Radio" heißt: voller Lese-/Schreibzugriff auf
**dieses Segment**, nicht auf jeden Bus im Fahrzeug. Antrieb/Fahrwerk liegen hinterm Gateway. Beide
VIP-DCANs laufen mit 500 kbit/s (Live-Read 01.12.: CTL `0x0200140a`, Init=0, BTR `0x1643`), VIP-eigen.

## 1. DCAN-Treiber im VIP (belegt)

Peripherie-Basis-Tabelle bei **`0x801e6370`**: DCAN2 `0x48480000` (@+0), DCAN1 `0x4ae3c000` (@+4). Das
Treibermodul (Funktionscluster `0x80064b90`..`0x800669fc`) indiziert diese Tabelle. IF-Register-Zugriffe
(Bosch/TI D_CAN-Map, relativ zur Controller-Basis) belegt:

| Funktion | Rolle | IF-Register-Zugriffe |
|---|---|---|
| **`0x80064b90`** | Low-Level Message-Object R/W | IF1ARB `+0x108` (ID), IF1MCTL `+0x10C` (DLC/Ctrl), IF1DATA `+0x110`, IF1DATB `+0x114`, IF1CMD `+0x100` (Commit); IF2-Pfad identisch (`+0x120..`), TXRQ `+0x88` |
| **`0x80065900`** | PDU-Handle → MO senden | setzt ARB/MCTL/DATA/DATB, Commit IF1CMD; ruft `0x80064b84` (= Low-Level) auf; indiziert Status-Arrays `0x804185d8`, `0x801e7fc4`, `0x8041203c` |
| **`0x80066000`** | RX-MO-/Masken-Konfig | **IF1MSK `+0x104`** (Akzeptanzmaske), IF2-Pfad, TXRQ |

Aufrufer werden indirekt (Funktionszeiger im Treiber-/IL-Struct) erreicht – `callers()` liefert daher leer;
für den Einsprung irrelevant, die Low-Level-Routine ist eindeutig.

## 2. Patch-Entwurf (noch keine Bytes)

**(A) Senden beliebiger Frames (TX):** Ein neuer Handler übergibt `0x80064b90` ein {Bus, freies MO#, ID
(11/29 bit), DLC, Daten[0..8]} und löst den Commit + TXRQ aus. Der DCAN-TX hat ohnehin **keinen Filter** – die
„Whitelist" ist nur die RX-Akzeptanz. Senden = ein TX-MO mit frei wählbarer ID belegen.

**(B) Promiskuitiv mitlesen (RX):** Über den `0x80066000`-Pfad ein freies RX-MO mit **Maske `0`** (alle IDs
akzeptieren) und IE anlegen; bei INTPND das Frame aus NWDAT lesen und roh nach oben reichen. (Passives Lesen
nur auf Abruf, nie im Bootpfad – BOOT-HANG-Lektion.)

**(C) Transportkanal AP↔VIP (Mechanismus gefunden):** Heute trägt `STD_CAN_MSG` nur **dekodierte Werte**
(VIP→AP) und `FID 0x08` (AP→VIP) keine Nutzlast. Es gibt aber einen generischen Weg:

- **HiSIP-MPT (Multi-Packet-Transfer):** ein keyed Byte-Puffer-Transfer („New Send for HISIP key: %d; data
  len: %d", „MPT added to buf with HISIP key = %d", `0x8004d03d`-Umfeld). Trägt **beliebige** Nutzlast
  variabler Länge pro HISIP-Key – genau das, was `[Bus, ID, DLC, Daten]` braucht.
- **CMR-Com-Proxy** `com_proxy_can_most_rtr.c` (`0x800e9257`) + Callout-Tabelle `can_most_rtr_callouts.c`
  (`0x801310d4`): bridget heute den Diag-ISO-TP-Tunnel CAN↔HiSIP. Architektonisch der richtige Ort, einen
  Roh-Passthrough als zusätzlichen Callout/Key einzuhängen.
- **Dispatcher-Reserve:** der HiSIP-Kommando-Dispatcher hat einen Default-Zweig „Unknown HISIP command,
  0x%02x" (`0x801066a7`) – ein freier FID/Kommando-Slot lässt sich dort sauber ergänzen.

**Design:** AP→VIP neuer HISIP-Key „RawCanTx" `[Bus,ID,DLC,Daten]` → Handler ruft die Low-Level-Sendefunktion
`0x80064b90`. VIP→AP: promiskuitives RX-MO (§B) packt empfangene Frames und schiebt sie über einen HISIP-Key
„RawCanRx" per MPT hoch. Beides als neue Callouts im CMR-Com-Proxy.

## 3. Offen / Risiken (vor Patch-Bytes)

- **Freie Message-Object-Nummer – gelöst (zur Laufzeit).** `0x80064b90` ist die Gültigkeitsprüfung
  `IsMsgObjValid(ctrl, mo)`: sie liest die MSGVAL-Bitmap (`Basis+0x88` für MO 0..31, `+0x8c` für MO 32..63)
  und testet das MO-Bit. Der Handler kann damit beim Start selbst ein **freies** MO suchen (erstes Bit = 0),
  statt eine Nummer hart zu verdrahten – kein Geräte-Read, keine Kollision. Commit/Transfer eines MO:
  `0x80064be6` (pollt IF2CMD-Busy `+0x120`, setzt Command-Mask `+0x122=0x7F`, triggert `+0x120=mo+1`).
- **Bus-off-Risiko:** Init-Bit nie fälschlich setzen; TX aus eigenem Thread muss die Blob-Regeln einhalten
  (Teardown-Gate, Quiesce) – der VIP ist Sicherheits-Controller.
- **Transportkanal** (§2C) ist der größte offene Posten.
- **Hinweis:** Genau diesen Roh-CAN-Zugriff hat Daniel extern bereits (OBDLink MX+ STP31/32, WiCAN PRO) –
  reversibel, ohne Brick-Risiko. Der VIP-Weg ist der tiefste Eingriff; Nutzen v.a. Komfort, nicht neue
  Fähigkeit.

## 4. Nächste Schritte (keine Schreibzugriffe)

- [x] HiSIP-Transportkanal gefunden: MPT keyed Buffer + CMR-Com-Proxy-Callouts + Dispatcher-Reserve (§2C).
- [x] Freie Message-Object-Nummer: Handler sucht sie zur Laufzeit via `0x80064b90` (MSGVAL-Bitmap) – §3.
- [ ] Freien HISIP-Key/FID im CMR-Dispatcher festlegen (Default-Zweig `0x801066a7`).
- [ ] Handler-Code (ARM Thumb-2) schreiben: RawCanTx-Callout (freies MO suchen → ARB/MCTL/DATA setzen →
      `0x80064be6` committen); RawCanRx aus promisk. RX-MO → MPT. Platz in freiem Image-Bereich finden.
      Das ist der größte und riskanteste Schritt (Code in den Sicherheits-Controller einfügen).
- [ ] Mit `vip_build.py` ein VIP2-Image bauen (nur eine Partition!), CRC-Reseal, am Tisch absichern.

## 5. Tor (unverändert)

Kein flashbares Image und kein Flashen, bevor nicht (1) der komplette Pfad belegt ist (TX + RX + Transport),
(2) der UART-freie Rückweg steht (A/B-Fallback belegt + vollständiges signiertes SD-Paket, Version 1251) und
(3) Daniel ausdrücklich „jetzt flashen" sagt. Erster Schreibzugriff am Tisch, **nur eine Partition**.
