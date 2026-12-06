# VIP-Firmware-Weg: Vorbereitung und Recovery (noch kein Flashen)

Daniel hat am 04.12.2026 22:48 MEZ auf der Entscheidungskarte „VIP-Firmware-Weg vorbereiten" gewählt. Das
ist die Freigabe für **Planung und Vorbereitung**, ausdrücklich „erst nach weiterem Check" – **nicht** fürs
Flashen. Dieses Dokument legt den sicheren Weg fest. **Bis hierher ist nichts gebaut, nichts geflasht, nichts
am Gerät ausgeführt.** Vor jedem Schreibzugriff kommt ein separates, ausdrückliches „jetzt flashen" von Daniel
(Go/No-Go-Tor in §6).

Grundlage: `ioc-routing-pruefung.md` und `vip-kombi-gateway-direkt.md` (beide PR #86).

## 1. Was der Patch erreichen soll

Der VIP soll das Fahrzeug (Ziel zunächst: Kombi) mit einer Botschaft ansprechen, die er heute nicht sendet.
Zwei technische Varianten (Entscheidung erst nach der Bus-Messung, §5):
- **A (bevorzugt): zusätzliche BAP-Quelle (FSG).** Das Radio ist schon legitimer BAP-Teilnehmer auf dem
  Kombi-Bus (Kanal AID 0x55 BAP_KOMBI) und hat eine Verkehrszeichen-App (TSD/`SIGN_DISP`), aber nur als
  Anzeige/Senke. Der Patch würde eine FSG-Funktion registrieren, damit das Radio als Quelle sendet. Kleinster
  Eingriff am wenigsten fremden Code, weil das Radio dort schon spricht.
- **B: rohes TX-Objekt.** Ein DCAN-TX-Message-Objekt mit frei wählbarer ID anlegen und `STD_CAN_MSG` so
  erweitern, dass der AP ID+Daten übergeben kann. Flexibler, aber tieferer Eingriff in CAN-Treiber und IL.

In beiden Fällen ist es ein **Binär-Patch** von `VIP1.bin` (neu kompilieren geht nicht – TI SYS/BIOS, kein
Quellcode), danach Reflash **einer** Partition.

## 2. Image-Format und Prüfsumme (belegt, geprüft 04.12.)

| | |
|---|---|
| Datei | `firmware/VIP1.bin`/`VIP2.bin`, je 2 621 440 Byte. Nutzdaten identisch, nur 7 Byte Kopf unterschiedlich |
| Unterschiede VIP1↔VIP2 | 0x20–0x23 (CRC32) und 0xB8, 0xBB, 0xC0 (Slot-/Partitionskennung) |
| Magic | `22 66 88 55 33 CC` ab Offset **0x28** |
| **Kopf-Prüfsumme** | **CRC32 (IEEE/zlib) über Bytes 0x24 bis Dateiende, little-endian bei 0x20.** Für beide Images verifiziert: VIP1 `0x5FDC32F2`, VIP2 `0xC52C7417` = `crc32(bytes[0x24:])`. |

**Folge:** Ein Binär-Patch verändert die CRC. Sie ist mit einer Zeile neu berechenbar
(`struct.pack('<I', zlib.crc32(d[0x24:]))` an 0x20). Muss vor dem Flashen passieren, sonst scheitert die
Boot-Prüfung.

## 3. Flash-Mechanik (belegt)

`/extbin/apps/bin/VIPUpdate` (QNX): `-f <img> -p <1|2>` schreibt eine Partition, `-f <img> -b` beide. Es
eraset, schreibt Header und Image getrennt ins NOR `/dev/fs0`, prüft die Magic (`systeminfo: magic doesn't
match`). **Braucht keinen offenen Debug-Eingang.** Der VIP-Bootloader **BOOT1** prüft beim Start die Gültigkeit
der VIP-Partition (`IPL: No valid VIP1 image found`, `No valid VIP found, stop booting`, `[ConnectVIP] Loader
block …`). Deshalb muss der Loader-Block-Aufbau und die CRC intakt bleiben.

## 4. Recovery – Pflicht vor jedem Flash (Rückweg OHNE UART, belegt 04.12.)

Daniel hat berichtet: Als zuletzt nur noch die IFS-Partition startete, hat UART3 ihm nichts genützt. Das deckt
sich mit der Analyse: Die UART-Konsole hängt am **AP/QNX** (A15), nicht am VIP, und kann den VIP nicht
neu schreiben, wenn der Kern nicht sauber hochkommt. **UART3 ist deshalb kein verlässlicher Rückweg und wird
nicht als Recovery-Ebene eingeplant.** Der Rückweg muss ohne UART funktionieren. Zwei Ebenen, beide statisch
belegt:

### 4.1 BOOT1 A/B-Fallback (belegt per Disassemblierung von `BOOT1.bin`)

BOOT1 (Ladebasis `0x850FFE00`, Einsprung `0x200`) prüft die VIP-Partitionen in fester Reihenfolge:

- Es ruft `validate(ctx, 1)` (VIP1). Ergebnis 0 (ungültig) → es ruft `validate(ctx, 2)` (VIP2). Sind **beide**
  0 → `"IPL: PANIC!!! No valid VIP found, stop booting!!!"` und Endlosschleife (`b 0x31c`), also Hänger.
- **Folge:** Patcht man nur **eine** Partition und lässt die andere unverändert, fällt BOOT1 bei einer
  **ungültig erkannten** Partition automatisch auf die stock-Partition zurück. A/B-Fallback ist damit real.

**Wichtige Einschränkung (entscheidend fürs Risiko):** `validate` (Funktionen `0x4b4` / `0xc58`) prüft nur den
**Header/Container**: Magic `22 66 88 55 33 CC`, den 16-bit-Marker `0xFF0F` (geladen an Offset +0x1E bzw. +0x1A
je nach Slot-Flag), und die Loader-Block-Tabelle. Es prüft **nicht** das Laufzeitverhalten. Ein Image mit
sauberem Header, das erst im Betrieb abstürzt, gilt für BOOT1 als „valid" → **kein Fallback**. Dann greift nur
der HKP-Watchdog (Reset-Schleife), nicht A/B. Deshalb schützt A/B nur gegen *kaputte Images* (falsche
CRC/Magic/Struktur), nicht gegen *fehlerhafte, aber formal gültige* Firmware. Das ist der Grund, warum der
erste Flash zwingend am Tisch mit sofortiger Funktionsprüfung passiert, bevor überhaupt die zweite Partition
angefasst wird – nie beide Partitionen patchen.

### 4.2 EMB-Notupdate von SD, ohne laufenden VIP (belegt per IPL/BOOT1/EMB)

Der Boot-Modus wird **nicht** vom VIP-Zustand bestimmt, sondern von IPL:

- IPL (Ladebasis `0x402FFFF8`) liest einen Boot-Mode-Wert aus GPIO-Strap + Partitionszustand
  (`0x40301ecc`: Bits aus `0x48055138`/`0x4AE10138`) und legt ihn zusammen mit der gewählten BOOT-Partition in
  gemeinsame RAM-Zellen `0x85000008`/`0x8500000C`.
- BOOT1 liest diese Zellen (`sp#0x3c`, `sp#0x44`). Steht die Mode-Zelle auf **3**, druckt BOOT1
  `"Emergency boot"` und springt in den EMB-Loader (statt STDF/STDB).
- **EMB läuft auf dem A15, nicht auf dem VIP-M4.** EMB.bin enthält die VIP-Partitionsverwaltung
  (`name=vip1`/`vip2`/`vip3`, `0 && "bad VIP index"`, `ApUpdateLight J6`, `EMERGENCY UPDATE`, HKP-Routinen).

**Folge:** EMB kann die VIP-Partitionen von SD neu schreiben, **ohne dass der VIP selbst läuft**. Das ist der
belastbare, UART-freie Rückweg: Boot-Mode-Strap → Emergency-Boot → ApUpdateLight spielt das bekannt-gute
Update-Paket (bei Daniel: `C:\Users\israz\Documents\Delphi MIB2 Software Upgrade`) wieder ein.

**Noch zu klären, bevor das als „erprobt" gilt:**
- Wie der Emergency-Boot-Strap am 3Q0 praktisch ausgelöst wird (SD-Erkennung vs. Pin/Taster) – aus IPL weiter
  zu belegen bzw. aus Daniels letzter Recovery-Erfahrung.
- Dass das vorhandene SD-Paket einen vollständigen VIP1+VIP2-Stand enthält (metainfo2.txt / Modulindex prüfen).

Backup-Pflicht: vor dem ersten Schreiben beide Original-Partitionen mit `VIPUpdate -i` sichern; die
unveränderten `VIP1.bin`/`VIP2.bin` (im Repo, LFS) bleiben als Rückfall.

## 5. Blocker, die Daniel/Gerät brauchen (vor dem Bauen)

1. **Welcher DCAN ist der Kombi-/Komfort-Bus?** Statisch nicht fix (DCAN2 `0x48480000`, DCAN1 `0x4AE3C000`;
   MIBCAN=VW-Signale, ICAN=Audi-Pfad; die Zuordnung Controller↔Bus wählt der VIP zur Laufzeit über
   `Can_HW_Brand`). **Ohne Sniffer** (Daniel will keinen): Die Firmware benennt die Busse (MIBCAN/ICAN); welcher
   physische DCAN gerade aktiv/verkabelt ist, lässt sich mit **einem Aktivitäts-Lauf des passiven
   `dcan2read` auf SD** feststellen (liest `MSGVAL`/`INTPND`/`NWDAT` beider Controller → der mit Verkehr ist
   der angeschlossene Bus). Das nutzt den SD-Mechanismus, den Daniel schon hat; kein zusätzliches Gerät.
   Alternativ Bus-ID über OBDLink MX+ am bekannten Komfort-/Antriebs-CAN gegenprüfen.
   ⚠️ **BOOT-HANG-Lektion (01.12.):** Physische Registerlesezugriffe im Bootpfad haben das Radio aufgehängt
   (AA tot, Rettung nur ohne SD). `dcan2read` darf deshalb **nur auf Abruf** laufen – über einen GEM-Eintrag
   oder eine manuelle Shell **nach** dem Boot, **nie** aus `boot.sh`/Autostart. Der Baustein wird vom
   Paket-Thread gebaut, nicht hier.
2. **Recovery erprobt (ohne UART):** EMB-Emergency-Boot-Strap am 3Q0 bekannt + vollständiges VIP-SD-Paket
   bereit. A/B-Fallback ist belegt (§4.1), die EMB-Auslösung ist noch praktisch zu bestätigen.
3. **Entscheidung Variante A vs. B** (BAP-FSG vs. rohes TX) – fällt nach 1.

## 6. Go/No-Go-Tor

Ich baue **kein** flashbares Image und flashe **nichts**, bevor nicht
1. die Bus-Zuordnung feststeht (dcan2read-Lauf oder MX+-Gegenprobe, kein Sniffer nötig),
2. der **UART-freie** Rückweg steht (A/B-Fallback belegt + EMB-Emergency-Boot am 3Q0 bestätigt + VIP-SD-Paket
   vollständig), und
3. Daniel ausdrücklich „jetzt flashen" sagt.

Erster echter Schreibzugriff dann am Tisch/Backup, **nur eine Partition**, danach Funktionsprüfung, nie zuerst
im eingebauten Radio und nie beide Partitionen zugleich.

## 7. Nächste konkrete Schritte (keine Schreibzugriffe)

- [ ] Bus-ID ohne Sniffer: `dcan2read`-Aktivitätslauf auf SD (welcher DCAN hat Verkehr = angeschlossener Bus),
      optional MX+-Gegenprobe. **Nur auf Abruf (GEM/Shell nach Boot), nie aus boot.sh; Baustein → Paket-Thread.**
- [x] BOOT1-A/B-Fallback statisch belegt (VIP1→VIP2, sonst PANIC) – §4.1.
- [x] Geklärt, dass `validate` nur den Header prüft (kein Laufzeit-Check) – Risiko dokumentiert.
- [x] Geklärt, dass EMB auf dem A15 läuft und VIP ohne laufenden VIP neu schreibt – §4.2.
- [ ] Emergency-Boot-Strap am 3Q0 praktisch bestätigen; VIP-SD-Paket (metainfo2.txt) auf Vollständigkeit prüfen.
- [ ] Danach: Variante festlegen, Patch entwerfen (dann separates Go), bauen, CRC neu, am Tisch flashen.

## 8. Methode und Grenzen

CRC/Diff über `VIP1.bin`/`VIP2.bin` (sha256 VIP1 `e1892b72…1716`), VIPUpdate per `strings`. BOOT1 und IPL
sind **disassembliert** (capstone, ARM): BOOT1-Ladebasis `0x850FFE00` (aus den `movw/movt`-Stringzeigern auf
`0x8510xxxx` rekonstruiert), IPL-Ladebasis `0x402FFFF8`. Der A/B-Fallback (§4.1), der Header-only-`validate`
und der Boot-Mode-Pfad (§4.2) sind daraus belegt, nicht nur aus Strings. Kein Gerätetest, kein Schreibzugriff.
UART3 ist als Recovery-Ebene gestrichen (§4): Die Konsole hängt am AP/QNX, nicht am VIP, und hat Daniel beim
letzten Nur-IFS-Boot nicht geholfen. BAP-FSG-Registrierung und DCAN-TX-Setup sind als Weg beschrieben, aber
noch nicht als Patch-Bytes ausgearbeitet – das kommt erst nach dem Go-Tor.

Konform zu AGENTS.md: Diese Analyse deaktiviert/manipuliert keinen Watchdog, Bootloader oder Schutzmechanismus;
sie dokumentiert nur Boot- und Recovery-Verhalten, um einen sicheren Rückweg **vor** einem etwaigen Flash zu
belegen. Es wird nichts an den Original-Images geändert.
