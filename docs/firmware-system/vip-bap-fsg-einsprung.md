# VIP-Patch: Build-Harness und BAP-Funktionstabellen-Einsprung (Entwurf)

Stand 05.12.2026, 00:xx MEZ. Reine Host-Analyse, **kein Gerätezugriff, kein Flashen.** Fortsetzung von
`vip-firmware-weg-vorbereitung.md`. Alle Adressen gegen `VIP1.bin` Version 1251 (Whole-File-CRC32
`0x68563677`, deckungsgleich mit metainfo2.txt).

## 1. Build-Harness (fertig, verifiziert)

`tools/vip/vip_build.py` erzeugt aus einem geänderten VIP-Abbild wieder ein konsistentes Partitions-Image.
Die einzige container-weite Integritätsgröße, die beim Schreiben stimmen muss, ist die **Kopf-Prüfsumme bei
0x20** (CRC32/IEEE über 0x24..Ende, LE). Die Harness:

- prüft Größe (2 621 440), Magic `22 66 88 55 33 CC` bei 0x28 und die gespeicherte Kopf-CRC,
- berechnet die Kopf-CRC nach jeder Änderung neu (`reseal`),
- verweigert Schreibzugriffe in den Kopfbereich (<0x24) und auf die Magic.

**Verifiziert (`--selftest`):** Ohne Änderung ist die Ausgabe **byte-identisch** zum Stock (CRC unverändert);
ein geändertes Nutzdaten-Byte ändert die Kopf-CRC, Zurückpatchen reproduziert den Stock exakt. Für VIP1
(`0x5FDC32F2`) und VIP2 (`0xC52C7417`) bestanden.

**Flash-Weg (wichtig, aus metainfo2.txt):** Das OEM-Update-Paket trägt pro Modul CRC32 + SHA-1-Block­prüfsummen
und ist über `[Signature]` (8 Werte) signiert. Ein gepatchtes Image passt damit **nicht** in das signierte
Paket. Es wird ausschließlich über **`VIPUpdate -p 1|2`** geschrieben (prüft Magic, nicht die Paketsignatur);
die metainfo wird nie verändert. Das unveränderte, signierte Paket bleibt die Recovery-Quelle (EMB).

## 2. BAP-Com-Proxy-Tabelle (Einsprungpunkt lokalisiert)

Der VIP führt eine BAP-Com-Proxy-Namentabelle als paralleles CMD/REQ-Zeiger-Array ab **`0x801b3860`**. Jede
Zeile ist ein Proxy zwischen BAP-Bus und AP (über HiSIP). Reihenfolge (Index = Proxy):

| Idx | Proxy | CMD-Name @ |
|---|---|---|
| 0 | CHARISMA | 0x801b3860 |
| 1 | EXTLIGHT | 0x801b3868 |
| 2 | INTLIGHT | 0x801b3870 |
| 3 | NV | 0x801b3878 |
| **4** | **TSD** (Verkehrszeichen) | **0x801b3880** (`BAP_COM_PROXY_TSD_CMD`/`_REQ`) |
| 5 | BRAKE | 0x801b3888 |
| 6 | TAD | 0x801b3890 |
| 7 | ISAFETY | 0x801b3898 |
| 8 | HYBRID | 0x801b38a0 |
| 9 | REF | 0x801b38a8 |
| 10 | STST | 0x801b38b0 |
| 11 | SEAT | 0x801b38b8 |
| 12 | RD | 0x801b38c0 |
| 13 | PD_ASS | 0x801b38c8 |
| 14 | SEAT_PNEUMATIC | 0x801b38d0 … |

Zugehörige Code-/Dispatch-Stellen:
- TSD-App/Proxy-Code um `0x800f6a64`..`0x800f6b40` (`bap_app_tsd.c`, Init „Init Bap App TSD…" @`0x800f6a74`).
- Generischer BAP-Funktions-Dispatcher `BAP_REF, lsgId: %s fctId: 0x%02X ReqVoid Error` referenziert bei
  `0x80080444`; LSG-Liste über „LsgID 0x%02X is not on the list"/„Unkn LSG" (`bap_app_general.c`).

## 3. Rollen-Weiche FSG (Quelle) vs. ASG (Senke) – die eigentliche Entscheidung

Heute zeigt das Radio das Verkehrszeichen nur an (es **empfängt** von der Kombi, ist also ASG/Senke für TSD).
„Das Radio sendet zur Kombi" heißt: es muss für die TSD-Funktion als **FSG (Quelle)** auftreten.

Die Rollenbegriffe sind im VIP vorhanden: `FSGSetup not available in cache` (`bap_app_seat.c`),
`FASG_Capabilities on HMI ready set`. Die TSD-Anwendungslogik ist jedoch **geteilt**: der VIP ist für TSD nur
**Com-Proxy** (Transport), ein Teil der Logik liegt auf dem AP (`libTSD.so`, mit `SIG_VehicleSpeed` etc.).

**Daraus folgt die zu klärende Weiche, bevor ich Patch-Bytes festlege:**
- **(a) VIP-seitig:** Im VIP die FSG-Registrierung/`FSGSetup` für die TSD-LSG aktivieren, sodass der
  Com-Proxy die TSD-Funktion als Quelle Richtung `BAP_KOMBI` (AID 0x55) anbietet. Vorteil: nutzt den bereits
  korrekt an die Kombi gebundenen BAP-Kanal – die offene Bus-Zuordnung (welcher DCAN) entfällt für diesen Weg.
- **(b) AP-seitig:** Die Quelle in `libTSD.so` (AP/QNX) registrieren; der VIP-Com-Proxy transportiert nur.
  Dann wäre es **kein** VIP-Patch, sondern ein AP-Patch (anderes Image, andere Risiken, berührt ggf.
  AP-Protection-Dateien – zu prüfen).

Welcher der beiden Punkte die FSG-Rolle tatsächlich setzt, entscheidet der nächste Trace (FSGSetup-Pfad für die
TSD-LSG). Erst danach stehen konkrete Bytes fest.

## 4. Nächste Schritte (keine Schreibzugriffe)

- [ ] FSGSetup-Pfad für die TSD-LSG im VIP tracen → feststellen, ob die FSG-Rolle im VIP-Com-Proxy oder in
      `libTSD` (AP) gesetzt wird (Weiche §3a vs §3b).
- [ ] Ziel mit Daniel bestätigen: Soll im Kombi-MFA dasselbe erscheinen wie bei der externen App
      (Tempolimit-Verkehrszeichen)? Das legt die FSG-Funktion/Daten fest.
- [ ] Dann: Patch-Bytes entwerfen, mit `vip_build.py` ein VIP2-Image bauen (nur eine Partition!), CRC-Reseal,
      am Tisch gegen die Stock-Partition absichern.

## 5. Tor (unverändert)

Kein flashbares Image und kein Flashen, bevor nicht (1) der FSG-Einsprung belegt ist, (2) der UART-freie
Rückweg steht (A/B-Fallback belegt + vollständiges signiertes SD-Paket **vorhanden**, Version 1251) und
(3) Daniel ausdrücklich „jetzt flashen" sagt. Erster Schreibzugriff am Tisch, **nur eine Partition**.
