# MIB2toDevUnit

Technische Forschungsnotizen zur Delphi MIB2 Standard NAV, Firmware **MST2_EU_VW_P0879D / MU 0879**. Stand: 28. November 2026.

**Status:** Forschungsprojekt, keine getestete Production-to-Development-Konvertierung und kein freigegebener AP-OFF-Patch. Alle Untersuchungen an Kopien der Firmware; keine Schreiboperation am Gerät. Befunde aus Zeichenketten sind von tatsächlich überprüften Instruktionen und von Hypothesen zu unterscheiden.

## 1. Ausgangslage

- Delphi MIB2, europäische Firmware, Upgrade von 2xx auf 0879D mit modifizierter metainfo2.txt.
- Das Radio funktionierte zunächst mit 0879D. Nach Installation von ProjectionKeys 0.10 trat zeitverzögert ein Neustart in den Emergency-Modus (EMB) auf.
- Bildschirm: EMERGENCY UPDATE / USB device not readable. / IML v.2.31 b.0A97, Datum 12.12.2019.
- Laut Gerätebesitzer war nach einem vollständigen Neustart erneut Normalbetrieb möglich, lange genug, um die originale runHMI.sh zurückzuspielen. Das Gerät funktioniert danach wieder.
- Die zeitverzögerte AP-Integritätsprüfung ist ein sehr plausibler Auslöser. Ein Laufzeitlog, der die konkrete Ursache eindeutig beweist, liegt bisher nicht vor.

## 2. Untersuchungsmaterial

| Datei | Inhalt |
|---|---|
| fs0.bin | 32 MiB NOR-Dump, 33.554.432 Bytes |
| metainfo2(8).txt | Modifiziertes Update-Manifest 0879D |
| ProjectionKeys_v0.10_Test.zip | Experimentelle HMI-Überlagerung |
| PK_Rescue.zip | Originale runHMI.sh und Rettungsskript |
| delphi.sh | Lesendes EMB-Diagnoseskript |

SHA-256 von fs0.bin: `ac68b359fb16b8644fa7074ac2a3ff01ac911394a18b0d920bb807cc315d7daa`.

Keine Firmware-Dumps, proprietären JARs, OTP-Inhalte oder individuellen Sicherheitsdaten werden in dieses Repository hochgeladen.

## 3. NOR-Layout

Aus dem Update-Manifest und dem vorliegenden Dump. Start inklusive, Ende exklusiv. Dateioffsets, keine RAM-Adressen.

| Partition | Start | Ende | Größe |
|---|---:|---:|---:|
| IPL | 0x000000 | 0x020000 | 128 KiB |
| BOOT1 | 0x020000 | 0x030000 | 64 KiB |
| BOOT2 | 0x030000 | 0x040000 | 64 KiB |
| VIP1 | 0x040000 | 0x2C0000 | 2560 KiB |
| VIP2 | 0x2C0000 | 0x540000 | 2560 KiB |
| DIAG | 0x540000 | 0x5C0000 | 512 KiB |
| EMB | 0x5C0000 | 0xB60000 | 5760 KiB |
| STDB | 0xB60000 | 0x15E0000 | 10752 KiB |
| STDF | 0x15E0000 | 0x1F80000 | 9856 KiB |
| HOME | 0x1F80000 | 0x2000000 | 512 KiB |

VIP1 und VIP2 unterscheiden sich im vorliegenden Dump an lediglich sieben Bytes, alle im frühen Headerbereich. Der relevante Security-FSM-Bereich ist identisch. Dies ist ein Binärvergleich, kein Nachweis identischer Laufzeitkonfiguration.

## 4. Firmwarevarianten und Emergency Update

Modifiziertes Manifest enthält Release MST2_EU_VW_P0879D, MUVersion 0879, Vendor DELPHI, Region Europe, Variant 17268, Variant2 17245, Variant3 17250, checkIfNotEqual=true und skipMetaChecksum=true.

Der Dump enthält Hinweise auf separate Prüfungen des Firmwarepakets:

- Board variant: %s
- Board region: %s
- Incorrect variant and/or region for: %s.
- Incorrect signature for: %s.

Eine erfolgreiche Installation von 0879D beweist nicht, dass die tatsächliche Board-Variante geändert wurde. Der originale Vanilla-Manifestinhalt und die aktuelle OTP-Board-Variante wurden nicht unabhängig verifiziert. Deshalb ist die Kompatibilität der unveränderten 0879D im EMB nicht sicher festgestellt. Die Laufzeitprüfung der Apps ist ein anderer Mechanismus als die Metainfo-Prüfung beim Update.

## 5. ProjectionKeys und reproduzierbarer Dateivergleich

Die beiden runHMI.sh-Dateien unterscheiden sich ausschließlich durch drei hinzugefügte Zeilen: einen Kommentar, eine Boot-Classpath-Überlagerung mit ProjectionKeysActive.jar und die VM-Property projectionkeys.modefile mit dem Pfad /sdc1/projectionkeys/mode.txt.

| Datei | Bytes | Standard-CRC32 |
|---|---:|---|
| runHMI.sh.orig | 12222 | 46C6D4CA |
| runHMI.sh.pk | 12435 | 16B80AEB |

SHA-256 Original: 915877546533cbac2c254e13cbd3d3f0f0fc573b44f5e55317edf4a7afbe83d1

SHA-256 Modifikation: ef955a522429ac85f563cdf0f88af0f24950ce3c2e4fe2f73249519693fa5bb9

Die Werte sind direkt aus den ZIP-Dateien berechnet. Es handelt sich nicht um die zusammengesetzte AP-Referenzprüfsumme.

Die Einstellung OFF oder das Entfernen der SD-Karte beseitigt die Boot-Classpath-Überlagerung nicht automatisch. Das Originalskript ist der bekannte Rückweg. Der ursprüngliche Rescue-Code prüft Kopier- und Mount-Fehler nicht ausreichend und kann auch bei Fehlern einen Erfolg suggerieren. Nicht ungeprüft verwenden.

Im EMB-Bereich ist der String /sdc1/delphi.sh vorhanden (Offset 0x6C6500). Seine bloße Existenz beweist nicht, dass der Autorun in jedem EMB-Zustand verfügbar ist. Der Besitzer konnte das Gerät nach vollständigem Neustart ohne erneuten Flash wiederherstellen.

## 6. AP Protection / Security Concept

Die bisherige Untersuchung spricht für eine getrennte Integritätsprüfung zur Laufzeit. Der AP-SystemManager berechnet Prüfsummen; die VIP-Sicherheitslogik verarbeitet die Ergebnisse und unterscheidet SWDL- und Apps-Prüfsummen.

Wörtliche Debugmeldungen aus dem NOR (Offsets der ASCII-Meldung einschließlich vorhandener Formatpräfixe; keine Funktionsadressen):

| Offset | Meldung, gekürzt |
|---|---|
| 0x85177 | theft_sc_fsm.c |
| 0x85A3C | TRANSITION FROM DEVELOPMENT UNIT TO PRODUCTION UNIT |
| 0x85C3C | EMB state, valid till next reboot |
| 0x85D5C | Negative verification - reset to EMB |
| 0x85E40 | SYS_RL_PWR_SAVE, verification allowed |
| 0x85E6C | SYS_RL_HMI_STANDBY, verification allowed |
| 0x85E98 | SYS_RL_FULL_ON, verification allowed |
| 0x85EC0 | Postponing verification to %d |
| 0x860A3 | Development Unit - ignore negative verification |
| 0x860D8 | Production Unit - negative verification |
| 0x86104 | Perform another verification attempt |
| 0x86D2C | SWDL checksums mismatch |
| 0x86D74 | Apps checksums mismatch |
| 0x86D90 | Both checksums match |
| 0x8701B | Checksums not matching - failed attempt |
| 0x878FC | Non-initial checksums detected - AP protection active |
| 0x87938 | Initial checksums detected - AP protection inactive |

Das erklärt plausibel, warum ein Gerät erst normal startet und anschließend in EMB zurückgesetzt werden kann. Die Meldungen zeigen Runlevel-Abhängigkeit, verzögerte Prüfung, Timeouts und Wiederholungsversuche. Konkrete Timerwerte und Fehlerlimits sind noch nicht verifiziert.

### Zustandsautomat

Beobachtete Namen: INIT, WAIT_VERIFICATION, WAIT_CHECKSUMS, POSITIVE, NEGATIVE, SWDL, REPLACE_CHECKSUMS, WAIT_ACTIVATION, STORE_ACTIVATION, WAIT_DIAG_VERIFICATION und EMB (jeweils SC_FSM_STATE_ als Präfix).

Die Meldungen zum Schreiben und Ersetzen der Checksummen in PS legen nahe, dass ein regulärer SWDL-Vorgang neue Referenzen verwalten kann. Die Voraussetzungen und die konkrete Autorisierung dieser Vorgänge sind nicht vollständig rekonstruiert.

### AP-seitige Prüfsummenberechnung

Im Dump bestätigt:

- SMCheckSumCalculation::obtainCRC (0x11D49F4)
- SMCheckSumCalculation::CalculateChecksum() (0x11D4AE8)
- In der Nähe stehen folgende Pfade:

| Offset | Pfad |
|---|---|
| 0x11D4F9C | /etc/rc |
| 0x11D4FA4 | /etc/procman_core.cfg |
| 0x11D4FBC | /ffs/sbin/InstallationManager |
| 0x11D4FDC | /ffs/sbin/APUpdate |
| 0x11D4FF0 | /extbin/apps/bin/AudioManager |
| 0x11D5010 | /ifs2/SWaP |
| 0x11D501C | /proc/boot/SystemManager |
| 0x11D5038 | /proc/boot/ConsoleManager |
| 0x11D5054 | /extbin/apps/GEM/OnlineCoreServices.esd |
| 0x11D507C | /extbin/apps/GEM/OnlineServices.esd |
| 0x11D50A0 | /extbin/apps/hmi/HMI/runHMI.sh |

Die räumliche Nähe macht diese Dateien zu plausiblen Prüfkandidaten. Sie ist allein kein Beweis für die vollständige Dateiliste oder die Reihenfolge der CRC-Berechnung. Eine Standard-CRC32-Tabelle mit dem reflektierten Polynom 0xEDB88320 ist im Dump vorhanden. Die genaue Zuordnung zur AP-Checksum-Routine und die Aggregation bleiben offen.

## 7. Development Unit vs. Production Unit

Zwei unterschiedliche Ebenen sind zu beachten:

**AP / OTP:** In OTPUtilities.c stehen folgende Meldungen (Beginn der vollständigen Meldung):

- 0x1139618: OTP_readRadioUnitType(). OTP not locked. Development Unit
- 0x1139658: OTP_readRadioUnitType(). OTP locked. Production Unit

**VIP / Security Concept:** Die oben genannten Meldungen unterscheiden zwischen initialen und nicht-initialen Prüfsummen, Development und Production sowie der Behandlung einer negativen Verifikation.

Eine frühere Untersuchung berichtete zwei 32-Bit-Initialwerte von 0xFFFFFFFF. Die vollständige Datenstruktur, deren physische Speicherung und die Umstellungslogik sind noch nicht unabhängig verifiziert. Aus einem Initialwert lässt sich keine sichere Rücksetzung eines aktivierten Geräts ableiten.

Weitere im Dump bestätigte Symbolnamen:

- theft_Activate_Ap_Protection
- theft_Get_Ap_Protection_Status
- Is_Ap_Protection_Active
- Theft_Diag_Manuf_Ap_Protection_Checksums_Verification
- Process_Ap_Protection_Verification_Request

Eine reguläre Deaktivierungsroutine oder eine Production-to-Development-Transition ist bislang nicht nachgewiesen. Das Developer-Menü allein entspricht nicht einer echten Development Unit. Eine irreversible OTP-Sperre kann nicht durch ein gewöhnliches Firmwareupdate zurückgenommen werden.

**Hypothese:** Wenn eine echte Development Unit im relevanten VIP-Zustand negative AP-Verifikationen ignoriert, könnte die HMI-Modifikation ohne diesen speziellen EMB-Reset laufen. Das garantiert weder Stabilität der HMI noch eine interaktive IPL-Konsole.

## 8. Persistente Security-Daten

Die Firmware enthält die Namen THEFT_AP_NV_BLOCK, THEFT_HKP_NV_BLOCK, Read_SC_Data_Blocks_Initialized und theft_Ps_Set_Security_Concept_Data.

In theft_sc_data.c finden sich Meldungen zur Entschlüsselung beider Blöcke, zum Rückgriff auf den jeweils intakten Block und zu Fehlern bei der Verschlüsselung. Das deutet auf verschlüsselte, redundante Sicherheitsdaten hin. Die genauen Beziehungen zwischen AP, HKP, VIP und den physischen Speichern müssen noch verifiziert werden.

Zusätzlich gibt es Funktionen mit Bezug auf Delivery-Werte. Damit bestehen mögliche Wechselwirkungen mit Fahrzeugindividualisierung und Komponentenschutz. Ein globaler Reset oder eine pauschale Veränderung dieser Daten ist nicht als isolierte AP-Protection-Maßnahme nachgewiesen.

## 9. IPL und UART RX

Die ersten 128 KiB des Dumps wurden separat als ARM little-endian disassembliert. Der IPL enthält die Zeichenketten Start IPL Boot for variant und IPL for J6 NAV hw revision sowie die Meldung zur Recovery-SD-Karte.

**Direkt in ARM-Instruktionen bestätigt:** Es existiert eine UART-Empfangsroutine, die das Data-Ready-Bit eines Statusregisters abfragt und anschließend ein Byte liest. Auch eine separate Sendefunktion mit Abfrage des Sendebereitschaftsbits sowie eine Initialisierungsroutine sind vorhanden.

Die UART-Hardware wird über einen gespeicherten Zeiger angesprochen. Die reine Existenz des RX-Codes beweist weder, dass der IPL im normalen Startpfad Eingaben annimmt, noch dass eine Development Unit den RX-Pfad automatisch aktiviert.

Frühere Notizen nannten UART-Basisadresse 0x48020000, 115200 Baud, 48 MHz Referenztakt und 8N1. Diese konkreten Parameter wurden bei der aktuellen Gegenprüfung nicht vollständig erneut hergeleitet und sind deshalb vorläufig.

Offene Fragen:

- Welche Call-Sites der RX-Routine sind im tatsächlichen IPL-Startpfad erreichbar?
- Gibt es eine autorisierte interaktive Bootkonsole für Development-Hardware?
- Ist der UART-Eingabepfad vom OTP-Status, einer Board-Konfiguration oder einer separat kompilierten IPL-Variante abhängig?
- Gibt es einen dokumentierten Herstellerservice für Development-Geräte?

## 10. Offene Untersuchungen und Sicherheitsgrenzen

| Thema | Status |
|---|---|
| NOR-Layout und VIP-Redundanz | Durch Manifest und Binärvergleich belegt |
| HMI-Dateidifferenz und individuelle CRC32 | Direkt berechnet |
| AP-Protection- und EMB-Meldungen | Direkt im Dump bestätigt |
| runHMI.sh im Umfeld des Prüfsummencodes | Direkt bestätigt |
| Ursache des konkreten Neustarts | Plausibel, kein Laufzeitlog |
| Zusammengesetzte Apps-CRC und exakte Dateiliste | Offen |
| Timer und Anzahl der Wiederholungsversuche | Offen |
| UART-RX-Code im IPL | Disassemblierung bestätigt |
| OTP-Abhängigkeit von interaktivem UART-RX | Offen |
| Reguläre DevUnit-Konvertierung | Nicht nachgewiesen |
| AP-OFF ohne Nebenwirkungen | Nicht nachgewiesen |

Das Projekt dient der Dokumentation und Diagnose eigener Hardware. Keine ungeprüften Schreibversuche an OTP, NOR-Bootloader, VIP oder Security-Daten; keine Änderung am Komponentenschutz. Backups schützen nicht automatisch vor irreversiblen Hardwareänderungen. Weitere Untersuchungen zunächst offline; Tests nur am stehenden Fahrzeug bzw. Prüfstand mit stabiler Spannungsversorgung.

## 11. Reproduzierbarkeit

Die aktuelle Gegenprüfung verwendet Python für Binärstrings, SHA-256, CRC32 und VIP-Vergleich sowie Clang/LLVM für die lesende ARM-Disassemblierung des IPL. Frühere Chat-Angaben, die nicht erneut direkt belegt werden konnten, sind ausdrücklich als vorläufig oder offen markiert. Rohdaten bleiben lokal beim Gerätebesitzer.
