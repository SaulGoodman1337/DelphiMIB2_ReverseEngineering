# Lüftersteuerung und Thermik des Radios (MIB2 Delphi 3Q0 035 874 C, MST2_EU_VW_P0879D)

Stand 04.12.2026, Thread „Lüftersteuerung des Radios anpassen“. Rein statische Analyse der Firmware
aus `mib2patch/firmware` (EXTBIN_APPS.bin, STDF.bin, VIP1.bin). Am Radio wurde nichts ausgeführt.

## Ergebnis (korrigiert 04.12., nachdem Daniel einen hörbar geregelten Lüfter bestätigt hat)

Der Lüfter ist da, wird aber **weder vom Hauptprozessor (QNX, AP) noch vom VIP** geregelt. Die
Regelung sitzt im dritten Prozessor des Geräts, dem **HKP** (Housekeeping-Prozessor, Standby- und
Stromversorgungs-Controller, eigene Firmware, Update über `HKPUpdate`). Belege in §5. Die einzige
Thermik-Regelung auf dem AP ist die **Taktabsenkung der CPU (DVFS) ab 80 °C Chiptemperatur**.

Die erste Fassung dieses Dokuments („keine Lüftersteuerung“) war falsch geschlossen: Gesucht wurde nur
in AP und VIP, der HKP war nicht im Blick.

## 1. Suche nach einem Lüfter

| Ort | Suche | Befund |
|---|---|---|
| EXTBIN_APPS (alle Programme, Bibliotheken, Konfigs, 480 MB entpackt) | `fan speed/ctrl/pwm/duty`, `FAN_SPEED/CTRL/PWM/ON/OFF`, `Luefter`, `cooling fan` | kein Treffer |
| STDF (IFS mit `procman_core.cfg`) | Prozessliste | kein Lüfter-Prozess. Thermik-Prozess ist nur `ThermalManager` (`-c0`, im Werkstattmodus `-a"-y"`) |
| VIP1.bin (VIP-Firmware SOP4.1) | `fan`, `pwm`, `cooling`, `ventil` | nur `FAN_` + `DEFECTIVE` in der **gemeinsamen VW-DTC-Namenstabelle** (bei 0x1C542C, mitten zwischen `OPTICAL_DRIVE`, `SDARS_TUNER`, `NAVIGATION_DATABASE_…`; diese Tabelle enthält Fehlertexte für alle MIB-Varianten, auch für Bauteile, die dieses Gerät nicht hat). `hw_map_pwm.c` ist der PWM-Treiber, dessen einziger belegter Nutzer die Displaydimmung ist (`COM_PROXY_EV_SYSTEM_DIMMING_PWM_REQ/CMD`); direkt hinter dem Dateinamen steht `Function NOT Implemented` |

**Begründung:** Ein Lüfter bräuchte einen PWM- oder GPIO-Ausgang samt Kennlinie (Temperatur → Drehzahl)
und meist eine Drehzahlrückmeldung. Nichts davon ist im Code; ein Steuerpfad müsste im AP (Prozess/
Treiber) oder im VIP (Temperatur-Handler) liegen, und an beiden Stellen gibt es nur Temperaturstufen und
Taktsteuerung. Der Steuerpfad liegt deshalb außerhalb von AP und VIP, nämlich im HKP (§5).

## 2. Was die Thermik tatsächlich regelt (AP-Seite)

Kette: `ThermalManager` (`/extbin/apps/bin/ThermalManager`, 11 875 Byte, Build 12.12.2019,
Quelle `AP_ThermalManager_DRA7xx/source/thermal_manager*.c`) → `dvfsmgr-j6` → MPU-Takt und Spannung.

1. ThermalManager startet beim Boot den I²C-Treiber `i2c_drax -p0x4807c000 -i92 --u5` (PMIC),
   kopiert `/extbin/apps/cfg/dvfs_j6.conf` und `dvfs_pwrtbl_j6.conf` nach `/ramdisk` und startet
   `dvfsmgr-j6 -c /ramdisk/dvfs_j6.conf -o /ramdisk/dvfs_pwrtbl_j6.conf -Di2c_dev=5`.
2. Danach `echo MS > /dev/dvfs_client_1` (Modus) und `echo PX > /dev/dvfs_client_1` (höchste Stufe).
   Die Option `-a` (Automatik nach Last) wird von procman **nicht** gesetzt, also fester Höchsttakt.
3. Die Option `-c <config>` ist auf J6 wirkungslos: `Trm_Parse_Config_File_J6` (0x1019D4) loggt nur
   ihren Namen und gibt 1 zurück (Disassemblierung, keine Auswertung einer Datei).
4. Thermikstatus kommt vom DVFS-Treiber (devctl 0x16B2): 1 NORMAL → `PX`; 2 HIGH bzw. 3 CRITICAL →
   bei passender Stufe `PU` (0x101850–0x101990). Daneben gibt es OVERHEATING (nur Logtext).

Die eigentliche Regelung macht `dvfsmgr-j6` in seinem Thermik-Thread (`dvfs_thermal_thread`), Sensor
ist `CONTROL_TEMP_SENSOR_MPU` (Chiptemperatur des A15-Clusters im DRA74x):

`dvfs_j6.conf` (Spalten: Stufe, Last hoch, Last runter, **max. Temperatur**, **Freigabetemperatur**):

| Stufe | Takt (`dvfs_pwrtbl_j6.conf`) | Spannung | gesperrt ab | wieder frei unter |
|---|---|---|---|---|
| 0 | 1000 MHz | 1,06 V | **80 °C** | 70 °C |
| 1 | 920 MHz | 1,06 V | 90 °C | 80 °C |
| 2 | 880 MHz | 1,06 V | 95 °C | 85 °C |
| 3 | 800 MHz | 1,06 V | 100 °C | 90 °C |
| 4 | 520 MHz | 1,06 V | 105 °C | 95 °C |

Belegende Logtexte in `dvfsmgr-j6`: „Maximum temperature (%d) of %d level has been exceeded“,
„level %d is reenabled (temperature %d)“, „Unable to set, level (%d) was locked by thermal monitor“.
Bedeutet: über 80 °C Chiptemperatur läuft die CPU nicht mehr mit 1 GHz, sondern mit 920 MHz, über
90 °C mit 880 MHz usw. Alle Stufen haben dieselbe Spannung, eine Absenkung spart also nur wenig Wärme.

## 3. VIP-Seite (Mikrocontroller)

Im VIP gibt es Temperaturstufen 0–3 (Debug-Shell `h <0-3>:Temp-Lvl`, Ereignis „set Temperature level“),
Notabschaltungen `TEMP_NORMAL_SHUTDOWN` und `TEMP_IMMEDIATELY_SHUTDOWN`, Funktionsbegrenzung
`FUNC_LIMIT_TEMP_PROTECTION` (DTC) und die Verstärker-Warnung `COM_PROXY_AMP_TEMP_WARN_LEVEL_REP_HKP`.
Das ist Schutzlogik (abschalten, Funktionen begrenzen), keine Kühlregelung. Ändern ginge nur per
VIP-Flash; das ist außerhalb des Projektrahmens (VIP-Flash, Debug-Lock, siehe `vip-firmware`-Befund).

## 4. Was man ändern könnte und was davon sinnvoll ist

| Möglichkeit | AP-Schutz | Bewertung |
|---|---|---|
| Lüfterkennlinie ändern | – | **nicht möglich**, es gibt keine Lüftersteuerung |
| Drosselschwellen (80/90/95/100/105 °C) anheben | unberührt (`/extbin/apps/cfg` wird nicht geändert; nur `/ramdisk`-Kopie und Prozessneustart) | technisch machbar: SD-Skript schreibt geänderte `/ramdisk/dvfs_j6.conf` und startet `dvfsmgr-j6` neu. **Risiko:** ThermalManager hält `/dev/dvfs_client_1` offen; ein Neustart des Treibers kann dessen Handle ungültig machen (ThermalManager meldet dann „Error reading DVFS driver“). Höhere Schwellen bedeuten bei passiver Kühlung länger hohe Chiptemperatur. Laut TI ist der DRA74x je nach Temperatursorte bis Tj 105 °C bzw. 125 °C spezifiziert (Sorte dieses Exemplars nicht geprüft); 80 °C ist also Reserve, nicht die Grenze. **Nur sinnvoll, wenn die Drosselung überhaupt auftritt.** |
| Höherer Takt als 1 GHz | – | verworfen: alle Stufen auf OPP_NOM 1,06 V, siehe `touch-latenz-hmi.md` §3 |
| Messen, ob gedrosselt wird | – | **empfohlen als nächster Schritt**: Chiptemperatur, Takt und Sperr-Ereignisse über eine Fahrt auf die SD loggen. Bisher gibt es keine einzige Temperaturmessung vom Radio (hmilat liest `CoreTemp`, lief aber nie über eine ganze Fahrt). |

**Einordnung für AA 60 fps:** Laut Messung vom 03.12. (docs/test-20261203-2233-jitter-rc48.md) braucht
das Radio 6,7 ms pro Bild und verliert keine Bilder; das Ruckeln kommt vom Dongle-Pfad. Eine Drosselung
auf 920 MHz würde das Dekodieren um höchstens ~8 % verlangsamen und wäre bei 6,7 ms von 16,7 ms Budget
unkritisch. Ein Thermik-Eingriff bringt für AA daher nur etwas, wenn die Messung im Sommer deutliche
Drosselung (Stufe 3/4) zeigt.

## Werkzeug

Disassemblierung mit capstone (ARM-Modus, Literal-Pool-Auflösung), Strings mit `strings -t x`.
Firmware-Bytes werden nicht ins Repo kopiert (proprietär); Offsets oben beziehen sich auf
`ThermalManager` (Ladeadresse 0x100000) und VIP1.bin (Dateioffset).

## 5. Der HKP regelt den Lüfter (Nachtrag 04.12.)

Daniel hört einen Lüfter, der seine Drehzahl ändert. AP und VIP enthalten keinen Lüftercode, also wurde
der dritte Rechner im Gerät untersucht, mit dem der VIP über HiSIP spricht.

| Beleg | Ort | Bedeutung |
|---|---|---|
| 227 HKP-Strings im VIP, u. a. „SysM- Pwr_Rep_System_Run_Level HKP“, „WdgS: … Request HKP Reset“, „AMP: request sent from VIP to HKP to exit STDBY“, „Time/Date requested from Hkp“, „received batt. voltage 0V from HKP“, „HKP Persistence Storage“ | VIP1.bin | HKP ist der Strom-, Standby-, Uhr- und Watchdog-Controller; er misst auch Batteriespannung |
| `COM_PROXY_EV_PWR_SYSTEM_TEMPERATURE_REQUEST_HKP`, `COM_PROXY_EV_PWR_TEMP_WARNING_LEVEL_REQUEST_HKP`, `COM_PROXY_AMP_TEMP_WARN_LEVEL_REP_HKP` | VIP1.bin, Ereignistabelle 0x16830B–0x168FFC | Die **Systemtemperatur misst der HKP** und meldet Temperatur und Warnstufe an den VIP. Der VIP hat selbst keinen Temperaturfühler-Code, nur die Stufen 0–3 und die Notabschaltung |
| Komplette Liste der VIP→HKP-Befehle (`COM_PROXY_EV_PWR_*_CMD_HKP`): Run-Level, Watchdog, Shutdown, Online-Timer, Standby-Timer, Target-Def-Timer, Phone-NAD | VIP1.bin 0x167EC7–0x168640 | **Es gibt keinen Lüfterbefehl.** Weder VIP noch AP können dem HKP eine Drehzahl vorgeben; der HKP regelt den Lüfter selbständig nach seiner eigenen Temperaturmessung |
| `COM_PROXY_DBG_SHELL_CMD_HKP`, AP-Programm `/extbin/apps/bin/HKPCmd` („Tool for Sending Shell Messages to HKP“, `HKPCmd help`, `HKPCmd trace 255 5`) | VIP1.bin, EXTBIN_APPS | Der HKP hat eine **Debug-Shell**, die man vom AP aus über den VIP erreicht. Ob sie Lüfter- oder Temperaturbefehle kennt, zeigt erst `HKPCmd help` am Radio |
| `HKPLogger -t` (läuft immer, `on -p 10`), Quelle `AP_Logger/HKPLogger`, Format „HKP: %s“ über DTS-Trace | EXTBIN_APPS, STDF `/etc` Startskript | HKP-Meldungen landen im Trace-System des AP |
| `HKPUpdate -s` (procman, `im_hkpupdate`), liest `metainfo2.txt` des Update-Pakets, AES/RSA | EXTBIN_APPS, STDF | Die **HKP-Firmware liegt im Update-Paket** auf Daniels PC (nicht in `mib2patch/firmware`). Erst mit ihr lassen sich Kennlinie, Fühler und PWM-Pin bestimmen |

### Beeinflussbarkeit, Stand jetzt

| Weg | Bewertung |
|---|---|
| AP-Software (ThermalManager, DVFS) | wirkt **nicht** auf den Lüfter, nur auf den CPU-Takt (und damit indirekt auf die Wärme) |
| VIP-Befehl an den HKP | gibt es nicht (keine Lüfter-Nachricht im HiSIP-Satz) |
| HKP-Debug-Shell über `HKPCmd` | **nächster Schritt**: `HKPCmd help` liest nur die Befehlsliste. Der VIP leitet Debug-Shell-Befehle möglicherweise nur bei freigeschaltetem Debug-Eingang weiter (wie bei `VIPCmd`, siehe VIP-Befund); dann bleibt die Liste leer. Ist ein Lüfter-/Temperaturbefehl dabei, kann man ihn gezielt testen |
| HKP-Firmware patchen (Kennlinie) | erst nach Analyse der HKP-Datei aus dem Update-Paket. Flashen des HKP ist der riskanteste Eingriff im Gerät (Standby/Strom/Watchdog, kein Rückweg über die SD-Karte, wenn der HKP nicht mehr startet). Nicht ohne ausdrückliches OK |
| Hardware | Lüfter am eigenen Regler/Thermistor vorbei an Festspannung legen: funktioniert immer, aber Dauerlauf, Garantie/Hardwareeingriff |

### Logger

SD-Baustein `therm` (Repo DelphiMIB2_AppConnectPlus `features/therm/`): MPU-Chiptemperatur je Minute
über das Register `CTRL_CORE_TEMP_SENSOR_MPU` 0x4A00232C (nur lesen, dieselbe Quelle wie `dvfsmgr-j6`,
kein DVFS-Client), Drossel-Ereignisse aus dem Systemlog, einmalig `HKPCmd help` → `mods/log/hkp.log`.
Mit Daniels Notiz, wann der Lüfter hörbar hoch- und runterregelt, ergibt sich die Kennlinie gegen die
AP-Temperatur (der HKP-Fühler sitzt woanders, die Werte sind also nur korreliert, nicht gleich).

## 6. Erste Messung (Fahrt 04.12. abends, rund 70 min, Logs `logs/fahrt-20261204-2209` im Projektordner)

- `therm.log`: MPU-Chiptemperatur 33,0 bis 37,4 °C über die ganze Fahrt (Minutenwerte, je 12 Messungen).
  Das ist weit unter der ersten Drosselschwelle von 80 °C; die CPU lief durchgehend mit 1 GHz, im
  Systemlog gibt es kein „exceeded“. **Eine Änderung der DVFS-Schwellen bringt nichts.**
- `hkp.log`: `HKPCmd help` endete sofort ohne Ausgabe, und im Systemlog kam in 8 s nichts nach.
  Wahrscheinlichste Erklärung: Wie bei `VIPCmd` leitet der VIP Debug-Shell-Befehle an den HKP nur bei
  freigeschaltetem Debug-Eingang weiter (Seriengerät). Möglich ist auch, dass die Antwort nur ins
  DTS-Trace von `HKPLogger` geht, das wir nicht mitschneiden. Der Weg über die HKP-Shell ist damit vorerst zu.
- Doppelte Köpfe in den Logs: zwei echte Starts (HMI-Installation, danach automatischer Neustart); die
  Radiouhr steht nach jedem Start wieder auf 07:00:13, daher gleiche Zeitstempel. Kein Doppelaufruf.
  therm hat trotzdem seit ACP a505bdb eine atomare Startsperre (`mkdir`).
- Verbleibender Weg zur Lüfterkennlinie: HKP-Firmware aus Daniels Update-Paket analysieren.

## 7. HKP identifiziert (metainfo2.txt des Update-Pakets MST2_EU_VW_P0879D, 06.12.)

Daniel hat die `metainfo2.txt` geliefert. Der Abschnitt `[78K0R]` beschreibt den HKP:

| Feld | Wert |
|---|---|
| Prozessor | **Renesas (ex NEC) 78K0R**, 16-Bit-Mikrocontroller (Abschnittsname `78K0R`, Dateien `m3poc_78k0r_*`) |
| Release | 0578, Hersteller Delphi |
| Bootloader | `m3poc_78k0r_BTL.bin`, 129 027 Byte, Startadresse 0x0, SHA-1 99a51110b64fbbd5c6c380c10dc8449a86171d16 |
| Anwendung | `m3poc_78k0r_APP.bin`, **90 112 Byte**, Startadresse 0x20000, SHA-1 01f898f1c83be6fa971245211f5341a4f8bf35f2 |

Die Datei enthält nur Verzeichnisdaten, keine Firmware und keinen Lüfterbezug (kein „fan“ in der Datei).
Die 90 KB Anwendung ist klein genug, um sie komplett statisch zu lesen; Lüfter-PWM, Fühler-ADC und
Kennlinie müssen dort stecken. Dafür wird `m3poc_78k0r_APP.bin` (und optional `_BTL.bin`) aus dem
Update-Paket benötigt (liegt im Paketordner neben `metainfo2.txt`). Prüfsumme gegen die SHA-1 oben.
Nur Analyse, kein Flash. Hinweis: Ghidra hat keinen offiziellen 78K0R-Prozessor, ein Disassembler muss
gesucht oder gebaut werden.

## 8. HKP-Firmware gelesen (06.12., `m3poc_78k0r_APP.bin` und `_BTL.bin` von Daniel, SHA-1 stimmen mit metainfo2.txt)

**Beleg, dass der Lüfter im HKP geregelt wird:** Die Anwendung (90 112 Byte, Basis 0x20000) enthält am Anfang
eine Zustandsnamen-Tabelle des Lüfters: `Fan_Unknown`, `Fan_Normal_Off`, `Fan_Normal_On`,
**`Fan_Override_Off`, `Fan_Override_On`**, `Fan_Defective`, `Fan_Disable`, `Fan_DTC_Obs`,
`Fan_Par_Defective`, `Fan_Cyclic_Obs` (0x20038–0x200FA). Das ist ein Lüfter-Zustandsautomat mit Normalbetrieb
(an/aus nach eigener Temperatur), **Übersteuerung (Override) an/aus**, Fehlerzuständen (defekt, Parameter
defekt) und Beobachtungs-/DTC-Zuständen. „Override“ heißt: Es gibt einen Auslöser von außen, der den Lüfter
unabhängig von der Temperatur erzwingt (typisch: Diagnose-Stellgliedtest oder Befehl des VIP/AP). Wer ihn
auslöst und über welche Nachricht, ist noch nicht gefunden.

Weitere Struktur: ab 0x20102 eine Dispatch-Tabelle mit 37 Einträgen (Nachrichten-ID → Handleradresse im
Bereich 0x26170–0x2808A, IDs u. a. 0x01–0x3E, 0x56–0x5D, 0x6E, 0xD6, 0xD7, 0xEF, 0xF3–0xFE, 0x80B1, 0x80EF).
Die ersten 56 Byte sind eine Tabelle mit Zeigern auf 0x1CF14–0x1E392 (liegt im Adressbereich des
Bootloaders, vermutlich vom Bootloader bereitgestellte Funktionen). Werkzeug: `tools/hkp/hkp_tables.py`.

**Stand und Grenzen:** Der Befehlssatz des 78K0R wird hier mit GNU binutils (rl78-elf, selbst gebaut aus
dem Ubuntu-Quellpaket) disassembliert. Der RL78-Befehlssatz stammt vom 78K0R ab, ist aber nicht belegt
vollständig identisch; Ergebnisse sind darum vorläufig. Bisher nicht gefunden: der Lüfter-PWM- oder
Port-Ausgang, die Temperaturschwellen, und die Nachricht, die „Override“ auslöst. Das bleibt der nächste
Arbeitsschritt (Handler der Dispatch-Tabelle einzeln durchgehen, Schreibzugriffe auf Port/Timer-SFR und
Vergleiche mit Temperaturwerten suchen, Zuordnung der IDs zu den VIP-Nachrichten
`COM_PROXY_EV_PWR_*_HKP` aus §5). Die Originalbinaries werden nicht ins Repo kopiert (proprietär), nur
SHA-1 und Werkzeug.

## 9. Lüfterlogik im HKP entschlüsselt (06.12., Disassembly mit rl78-objdump, vorläufig)

Adressen: Anwendung `app.bin` mit Basis 0x20000, Bootloader `btl.bin` mit Basis 0x0 (der Bootloader enthält
Gerätetreiber und Sprungstellen in die Anwendung). Alles aus statischer Disassemblierung, am Gerät nicht geprüft.

| Baustein | Adresse | Was er tut |
|---|---|---|
| **PWM-Treiber** `set_fan_pwm(pct)` | BTL 0xFE9B | Duty-Wert = `pct*240/100` in das Timer-Register **0xFFF72** (Periode 240 Zählschritte). 0 % = aus. Werte über 95 % werden auf **95 %** begrenzt. Ist die Bedingung aus 0xF081 wahr (Bedeutung offen, vermutlich Spannungs-/Boost-Zustand), wird vorher mit 86 % multipliziert |
| Stufen → Drehzahl | APP 0x22FD5 | Stufe 0 → 0 %, 1 → 40 %, 2 → 70 %, 3 und höher → 100 % |
| **Kennlinie je Fühler** | APP 0x22EC3 | Eingabe: Temperatur (vorzeichenbehaftetes Byte) und drei Schwellen p2 < p1 < p0. Unter p2: 0 % (mit 2-Schritt-Haltebereich, hält den vorigen Wert); p2…p1: linear **40 → 70 %**; p1…p0: linear **70 → 100 %**; ab p0: 100 % |
| Fühler und Schwellen | APP 0x22FEE | **Drei Fühler**, je eine eigene Schwellen-Dreiergruppe (RAM 0xF3BF–0xF3C1, 0xF3C2–0xF3C4, 0xF3C5–0xF3C7). Der höchste der drei Lüfterwerte gewinnt. Temperaturen kommen über 0x16B83 (ADC-Wandlung) |
| Schwellenquelle | APP 0x22E4A ff., 0x2F6FE ff. | Alle Schwellen und Zusatzwerte (0xF3BF–0xF3C9, weitere ab 0x2FC4D) werden aus **Konfigurationsblock 6** gelesen: RAM 0xFD1C4–0xFD200, 68 Byte, Beschreibertabelle BTL 0x18074 (Eintrag 6 bei 0x18128). Die Zahlen stehen **nicht in der Firmware**, sondern in den persistenten Kalibrierdaten (HKP-Datenflash, im VIP als `CUST_CAL_n_HKP` / `CUST_PS_HKP` geführt). Plausibilitätsfehler dort ergeben `Fan_Par_Defective` |
| Zustandsautomat | APP 0x2369B (Tick je Zustand), 0x23541 (Zustand lesen, RAM 0xFC2E7), BTL 0x16856 (Zustand setzen) | Zustände 0 Unknown, 1 Normal_Off, 2 Normal_On, 3 Override_Off, 4 Override_On, 5 Defective, 6 Disable, 7 DTC_Obs, 8 Par_Defective, 9 Cyclic_Obs. Zustandsname für den Trace aus der Tabelle bei 0x20038 (je 20 Byte) |
| Weiche Rampe | APP 0x23B60–0x23BEC | RAM 0xF3D1 zählt die Drehzahl schrittweise hoch und runter, es gibt keinen Sprung |
| **Override-Befehl** | APP 0x23C43–0x23D3A | Eine Nachricht vom Typ 0x14 mit Unterbefehl **1 → Override aus (0 %)**, **2 → Override an (100 %)**, **3 → zurück in den Normalbetrieb**. Die Antwort enthält den neuen Zustand |

Was daraus folgt, soweit es belegt ist:
- Der Lüfter ist **nie ganz aus ab Einschaltschwelle p2**: er springt auf 40 % und steigt dann linear. Darüber läuft die
  Kennlinie sichtbar in zwei Stücken (40–70 %, 70–100 %); 100 % ist über 95 % Duty hinaus nicht erreichbar (Deckel 95 %).
- Fester Eingriff von außen ist per **Override-Nachricht 0x14** vorgesehen (an/aus/normal). Wer diese Nachricht schickt
  (VIP aus der Diagnose, Stellgliedtest, AP), ist noch nicht gefunden. Die VIP-Nachrichtenliste (§5) enthält keinen
  eigenen Lüfterbefehl; die Nachricht läuft deshalb vermutlich über die allgemeine Diagnose-Tunnelung
  (`COM_PROXY_EV_DIAG_*_HKP`, `COM_PROXY_DBG_SHELL_CMD_HKP`).
- Zum **Ändern der Kennlinie** gibt es zwei Wege: (a) die Kalibrierdaten (Block 6) neu schreiben, (b) die HKP-Firmware
  patchen. (a) setzt voraus, dass der Block im Datenflash schreibbar ist und wer ihn liefert; (b) ist der riskanteste
  Eingriff im Gerät. Beides **nicht ohne ausdrückliches OK**.

Offen: die tatsächlichen Schwellwerte (stehen im Datenflash, nicht in der Firmware, nur über eine Diagnose-/Datenlesung
am Gerät zu bekommen), die Einheit der Temperaturbytes, der Absender des Override-Befehls, Bedeutung der Bedingung 0xF081.

## 10. Override-Befehl: Empfänger gefunden, Absender nicht (06.12.)

- Der Lüfter-Handler `0x23C05` der HKP-Anwendung steht in einer Handler-Tabelle im **Bootloader** (BTL 0x17BE2,
  Eintrag „Nachrichten-ID **0x9E** → 0x23C05“). Der HKP verteilt eingehende Nachrichten also nach einer ID;
  **ID 0x9E ist die Lüfternachricht**. Die Antwort trägt dieselbe ID (0x9E = 158 in `[Nachricht+0]`).
- Der Handler bekommt einen Zeiger auf die Nachricht. Das Feld `+60` wählt die Funktion: **4** = Zustand abfragen
  (Antwort: Zustand + zwei Zusatzbytes), **20 (0x14)** = Steuerung mit Unterbefehl in Feld `+8` (1 Override aus/0 %,
  2 Override an/100 %, 3 zurück in den Normalbetrieb), **6** = weitere Funktion (Antwort-ID 0x151, nicht entschlüsselt).
- Die Nachricht kommt über die HKP-eigene Verbindung zum VIP an. Welche HiSIP-Nachricht des VIP in die HKP-ID 0x9E
  umgesetzt wird, ist **nicht gefunden**. Kandidaten: der Diagnosekanal AID 0x06 (VIP→HKP: „Cust REQ/CMD“, „IRC“ =
  Stellgliedsteuerung `COM_PROXY_EV_DIAG_IRC_VALUE_CMD_HKP`, „MDiag“), oder der Debug-Tunnel AID 0xF1 FID 0x09/0x15
  (`HKPCmd`). Beides ist beim Seriengerät mit hoher Wahrscheinlichkeit gesperrt: `HKPCmd help` blieb stumm (§6), und
  der Debug-Eingang des VIP ist nach dem VIP-Befund nur bei Entwicklergeräten oder nach `dbg_unlock` offen.
- Heißt: Der Override ist im HKP vorhanden und gut zu erreichen, wenn man **eine HiSIP-Diagnosenachricht an den HKP
  schicken** kann. Dafür fehlt noch (1) die Abbildung HiSIP→HKP-ID 0x9E und (2) ein Weg, die Nachricht zu senden
  (Diagnose über OBD an das Radio, Adresse 5F, falls dessen Diagnosedienst Stellglied-/IRC-Funktionen anbietet; der
  Tester kommt über das Gateway ins Infotainment-CAN). Es wurde **nichts gesendet**.
