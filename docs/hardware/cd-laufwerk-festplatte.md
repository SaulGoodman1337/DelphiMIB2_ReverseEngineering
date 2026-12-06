# CD-Laufwerk durch Festplatte/SSD ersetzen – Stufe 1: Machbarkeit über den Port

Stand 04.12.2026, Thread „CD/DVD-Laufwerk durch Festplatte ersetzen“. Gerät MIB2 Standard Delphi
3Q0 035 874 C, Firmware MST2_EU_VW_P0879D. Reine statische Analyse, nichts gebaut, keine AP-Datei berührt.

## Kurzfassung

**Eine Festplatte/SSD lässt sich nicht direkt an den Laufwerksanschluss hängen.** Der Anschluss ist
weder SATA noch (P)ATA/ATAPI noch USB. Das Laufwerk ist ein Auto-CD-Laufwerksmodul („Deck“) mit eigenem
Servo/Decoder; der Hauptprozessor spricht es über **I²C3 (Befehle) + GPIO-Leitungen (Anforderung, Reset,
Stromversorgung) + McASP-Seriell-Schnittstelle mit EDMA (Sektordaten)** an. Das Wort „ATAPI/EIDE“ in der
Firmware ist nur Delphis Software-Abstraktion; der Treiber `devb-cd` ist ein **simulierter SCSI-Hostadapter**
(„Delphi SCSI HBA“), der SCSI-Befehle von `io-blk`/`cam-cdrom` in das proprietäre Deck-Protokoll übersetzt.

Ein Festplattenersatz ginge nur über einen **Deck-Emulator** (Mikrocontroller spielt das CD-Laufwerk und
liefert ein CD-Abbild von SSD/SD), mit harten Grenzen: nur lesend, **CD-Adressraum (≈ 700–870 MB je
„Scheibe“)**, **höchstens ~0,9 MB/s** (6-fach), Protokoll müsste erst mitgeschnitten werden. Für Massenspeicher
sind die vorhandenen Wege (USB-Buchse mit `devb-umass`, zwei SD-Schächte) technisch klar überlegen.

Korrektur zu einer früheren Randbemerkung (Thread Lüfter): Das Gerät **hat** ein CD-Laufwerk bzw. die
Firmware bedient eines aktiv. Belege unten (laufender `devb-cd`, `/dev/cdd0` in den Logs vom Radio).

## Belege

### 1. Treiber läuft auf Daniels Radio

`pidin ar` in jeder Startdiagnose (z. B. `logs/fahrt-20261202/b1-start.txt` Zeile 103):

```
devb-cd cdrom name=cdd blk cache=1M,ra=0 cdd spin=300,verify,no_init
```

Gestartet von procman (`/etc/procman_core.cfg` in STDF, Eintrag `-n"cddriver" -p22`; **AP-geschützt, nur
gelesen**). In den Logs taucht `/dev/cdd0` in `df` auf (Größe 0 = keine Scheibe eingelegt), sloginfo meldet
`cam-cdrom.so (Aug 15 2016)`.

Andere Blocktreiber in der Firmware: nur `devb-sd` (eMMC + SD-Karten), `devb-umass` (USB) und `devb-cd`.
**Kein `devb-ahci`/`devb-eide`/SATA-Treiber** in EXTBIN, STDF oder EMB.

### 2. `devb-cd` (carved aus EXTBIN_APPS.bin, sha256 `a192a9a2…`, 250 364 Byte, ARM, stripped)

Quellpfade im Binary (Delphi-Projekt `AP_CDDriver_MIB20_STD`): `cd_sim/cd_sim.c`, `cd_sim/cd_scsi.c`,
`cd_control/cd_control_HW.c`, `cd_control_cdm8.c`, `cd_control_dxm9000.c`, `cd_control_TOC.c`,
`cd_data/cd_cded.c`, `cd_data/cache.c`, `cd_mfs/*`, `eide_dev/eide_dev.c`. Auszug der Zeichenketten:
[`cd-laufwerk/devb-cd-strings.txt`](cd-laufwerk/devb-cd-strings.txt).

| Schicht | Beleg (Strings) | Bedeutung |
|---|---|---|
| SCSI nach oben | `Delphi SCSI HBA`, `xpt_bus_register`, `CD_Scsi_IO: SC_INQUIRY/SC_READ10/SC_RD_TOC/SC_READ_CD/SC_PLAY_MSF` | `devb-cd` ist selbst der „Hostadapter“ (CAM SIM). `cam-cdrom.so` sitzt darüber; es gibt **keinen** echten ATAPI-Bus |
| Befehle | `/dev/i2c3`, `CD_HW_Send_Cmd`, `CD_HW_Read_Message`, `cd_HW_Read_Message(): I2C error getting first byte`, `CD_HW_Set_Drive: not supported address 0x%2.2x`, `-p0x48060000` (Basisadresse I2C3 des DRA74x) | Steuerprotokoll des Decks läuft über I²C |
| Handshake/Strom | `CD_HW_Arm_CRQ_Int`, `CD_HW_Check_CRQ_Line`, `CD_HW_Check_8V_Line/_Status/_History`, `CD_HW_Drive_Reset`, `POWER EN turned ON for CD drive`, `mmap gpio` | GPIO-Leitungen: Command-Request-Interrupt (CRQ), Überwachung der 8-V-Versorgung, Reset, Power-Enable |
| Sektordaten | `CDED_Init: mmap MCASP failed`, `mmap EDMA failed`, `CDED_Start: SER on 0x%08X`, `EMR on`, `CDDM_ERROR_DMA_OVERFLOW` | Daten kommen als serieller Bitstrom über einen **McASP** (Audio-Serial-Port, SER = Serializer) per EDMA ins RAM |
| Deck-Protokolle | `CDM8_*`, `Deck_M8_*`, `DMX9000_*`, `M10 !!!! detected SW ver.`, `mech conf` | zwei Laufwerksfamilien unterstützt (CDM8/M8/M10 und DMX9000) |
| Medien | `mode 1 detected`, `mode 2F1 detected`, `1x CDDA`, `Map_MSF2Track`, `/dev/cdda0` | CD-ROM Mode 1/Mode 2 Form 1 und Audio-CD; Adressierung über MSF/TOC. **Kein DVD-Hinweis im Treiber** (kein „DVD“, „layer“) |
| Tempo | `speed=[1,2,4,6] set deck reading speed` | max. 6-fach = 6 × 75 × 2048 B ≈ **921 KB/s** |

### 3. MediaHandler/MediaServer (Einbindung)

Auszug: [`cd-laufwerk/mediahandler-cd-strings.txt`](cd-laufwerk/mediahandler-cd-strings.txt).

- Mount von `/dev/cdd0` mit `format=udf:joliet:rrip:iso9660e:iso9660:audio` (QNX `fs-cd`), Wiederholung
  „UDF → ISO“. Audio-CDs über `/dev/cdda0/Music` (`CDDAPlaybackHandler`).
- Prüfung auf `/cd/VIDEO_TS`, `/cd/VCD`, `/cd/AUDIO_TS` usw. – das ist gemeinsamer Code mehrerer
  Gerätevarianten („CD/DVD media Disk ID“), kein Beleg für ein DVD-Laufwerk in diesem Gerät.
- Auswurf und Laufwerksbesitz laufen über den **VIP**: `eject REQ from VIP`, `CD CONTROL request sent to VIP`,
  `HISIP version response`. Der Auswurfknopf geht also zum VIP, der dem AP Bescheid gibt.
- MediaHandler kennt für dieses Laufwerk nur den CD-Pfad (`MH_ATAPI_*`-Zustandsautomat: Media_In, Ready,
  Ejecting, Crank …). Massenspeicher mit FAT/exFAT behandelt er über die **USB**- (`devb-umass`,
  `IRC_USB_Insert_Event`) und **SD**-Zweige (`IRC_SD_Event`, zwei Schächte `if=0,if=1`).

## Bewertung der Wege

| Weg | Machbar? | Begründung |
|---|---|---|
| A. SATA-/IDE-SSD direkt an den Laufwerksstecker | **nein** | Am Stecker liegen nur I²C, GPIOs, McASP-Datenleitungen und 8 V. Keine SATA-Differenzpaare, kein ATA-Bus, kein USB. Die Firmware enthält auch keinen SATA/IDE-Treiber |
| B. SATA des DRA74x-SoC nutzen | **praktisch nein** | Der SoC hat zwar einen SATA-Controller, aber es gibt keinen Treiber in der Firmware und ob die Leitungen auf der Platine überhaupt geführt sind, ist unbekannt (Fotos nötig). Selbst mit Pads bräuchte es einen QNX-6.5-ARM-AHCI-Treiber (nicht im SDK-Subset vorhanden) und Löten am BGA-Umfeld. Kein sinnvoller Pfad |
| C. Deck-Emulator (MCU am Laufwerksstecker, Abbild auf SSD/SD) | **technisch möglich, aufwendig, stark begrenzt** | MCU als I²C-Slave mit CRQ-Leitung, spricht das CDM8- oder DMX9000-Protokoll, schiebt Sektoren im McASP-Format raus (wie I²S). Radio sieht eine CD: nur lesend, ≤ ~870 MB je Abbild (MSF-Adressraum), ≤ 0,92 MB/s, nur ISO9660/Joliet/UDF/Audio. Mehrere Abbilder per emuliertem Auswurf umschaltbar. Voraussetzung: Protokoll per Logic-Analyzer am echten Laufwerk mitschneiden (I²C + McASP-Takt/Frame/Daten) und gegen die `devb-cd`-Disassembly prüfen. Kein Eingriff in die Firmware nötig, also AP-Schutz unberührt |
| D. Laufwerksschacht nur als Einbauplatz für eine USB-SSD | **möglich** | Die SSD hängt dann elektrisch an einer vorhandenen USB-Leitung (z. B. intern zur USB-Buchse geführt), MediaHandler kennt USB-Massenspeicher bereits (FAT32/exFAT). Kein Treiber-, kein Firmwarepatch. Mechanisch/elektrisch erst nach Fotos bewertbar |

**Empfehlung:** Weg C nur verfolgen, wenn der Nutzen eine echte CD-Quelle wäre (z. B. „virtueller CD-Wechsler“).
Für „Festplatte im Radio“ ist Weg D (oder einfach USB/SD) der einzige mit vertretbarem Aufwand und ohne
Geschwindigkeits-/Größengrenze der CD-Emulation.

## Nachtrag 04.12. abends: Gibt es weitere USB-Leitungen?

Frage Daniel (19:15): Gibt es am Gerät außer der einen herausgeführten USB-Leitung weitere USB-Anschlüsse?
Antwort aus der Firmware: **Ja, das Gerät ist für zwei externe USB-Ports ausgelegt, und intern hängt ein
USB-Hub mit weiteren Ports.** Ob der zweite Port bei Daniel nach außen geführt ist, zeigt nur ein Foto der
Geräterückseite bzw. des Steckers.

### Belege

1. **Zwei USB-Controller des SoC in Betrieb** (`pidin ar`, `MHConfig.cfg`):
   `USB_BUS_DRIVER_OPTIONS="0:H:omap5-xhci:ioport=0x48890000…|1:H:omap5-xhci:ioport=0x488D0000…|1:D:omap543x-dwcotg3:ioport=0x488D0000…"`.
   Bus 0 (USB1 des DRA74x) arbeitet nur als Host. Bus 1 (USB2) kann Host **und Device**: das ist der
   Rollentausch für CarPlay (das iPhone wird Host, das Radio Gerät). `USB_SUPPORTED_BUS_BIT_MASK=0x3` = beide
   Busse von MediaHandler verwaltet.
2. **Hub hinter Bus 0:** `USB_ROLE_SWITCH_HUBS="0x0424:0x4503:0:1:/dev/i2c_usb0|0x0424:0x4504:0:1:/dev/i2c_usb0"`.
   Ein Microchip/SMSC-Hub (VID 0x0424) sitzt auf Bus 0, Topologie-Ebene 1, und wird über I²C
   (`/dev/i2c_usb0`, Prozess `i2c_usb_bridge`) zwischen Normal- und CarPlay-Modus umgeschaltet
   (`Switch_Hub_Port_To_CP` / `Switch_Hub_Port_To_Normal` in MediaHandler). Ignorierte interne Funktionen:
   `0x0424:0x4040` (Hub-Feature-Controller im Hub), `0x0424:0x2530`. Ältere Hardware hatte einen USB2640
   (`<CustomHUB item="0x0424|0x2640"/>`, „USB HUB gen 2.0“ im usbcert-Skript).
3. **Zwei externe Ports im Prüfprogramm:** STDF enthält `/ffs/sbin/usbcert_signalIntegrity_port1.sh`,
   `…_port2.sh`, `usbcert_testForceEnable_port1/2.sh`, `usbcert_testPacketMode_port1/2.sh`. Darin
   `MHUtil -c hub_device -h0 -b1` bzw. `-b2` = Hub 0, Port 1 bzw. Port 2 („USB 1“, „USB 2“). Die
   Werks-Zertifizierung prüft also **zwei** nach außen geführte Hub-Ports.
4. **Massenspeicher auf USB:** `devb-umass … automount=usb0@dos:/usb1:dos:exe=all` (STDF), MediaHandler
   `USB_MASS_STORAGE_MEDIA="ENABLE"`, `USB_MAX_LOGICAL_UNIT_COUNT="3"`, `fs-exfat` vorhanden. Jeder Port am
   Hub kann eine SSD bedienen, der Medienplayer braucht dafür keinen Patch.

### Einordnung

| Leitung | Zustand | Nutzbar für SSD? |
|---|---|---|
| Hub-Port 1 („USB 1“) | herausgeführt, das ist Daniels bekannter Port (Dongle/Handy) | ja, aber belegt |
| Hub-Port 2 („USB 2“) | in Firmware und Werkstest vorgesehen; ob am Gerätestecker belegt und im Auto verkabelt: **offen** | ja, wenn herausgeführt (oder mit Gegenstecker nachrüstbar) |
| Weiterer Hub-Port intern | der CarPlay-Rollentausch braucht eine interne Verbindung Hub ↔ Bus 1 (Device-Controller); Hubs dieser Familie haben bis zu 4 Downstream-Ports, ein freier Port ist möglich, aber **nicht belegt** | nur mit Löten an der Platine, erst nach Fotos |
| SoC-Ports USB3/USB4 des DRA74x | nicht gestartet, keine Konfiguration | nein |

Alles ist USB 2.0 High-Speed (der Hub ist USB 2.0), real ca. 30–35 MB/s, und Strom für eine SSD (bis 500 mA,
2,5"-HDD oft mehr) muss geprüft werden; im Zweifel externe 5-V-Versorgung.

**Nächster Schritt:** Foto der Geräterückseite (alle Stecker) bzw. des USB-Steckers am Radio. Ist die zweite
Position des USB-Steckers (HSD/Fakra, 4 Pins je Port) bestückt, ist das der einfachste Weg für eine SSD im
CD-Schacht oder hinter dem Radio, ganz ohne Eingriff in die Firmware.

## Offene Fragen an Daniel (für Stufe 2)

1. Foto vom Laufwerk mit Typenschild (Hersteller, Teilenummer, z. B. Panasonic/Hitachi/„M8“/„DMX“) und vom
   Flachbandkabel/Stecker auf der Hauptplatine (Pinzahl, Beschriftung).
2. Ist es wirklich DVD-fähig (Logo auf der Blende)? Der Treiber kennt nur CD.
3. Ziel: Musik als „CD“ abspielen, oder großer Speicher für Medien/Logs/Updates? Davon hängt ab, ob C oder D.

## Werkzeuge/Herkunft

`EXTBIN_APPS.bin` (mib2patch, LFS) entpackt (gzip → QNX6-Abbild 480 MB), ELF per Header-Suche ausgeschnitten
(Größe aus `e_shoff + e_shnum·e_shentsize`), `cam-cdrom.so` sha256 `4f9d1257…`. Keine Binärdateien eingecheckt,
nur Zeichenketten-Auszüge.
