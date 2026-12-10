# Decoder-Latenz im Radio: IVA-HD, MCP-Firmware und Low-Latency-Hebel

Stand 08.12.2026. **Update 23:55: mcpfast gebaut** (Daniels Auftrag), siehe §10. **Update 09.12. abends: Ursache des langsamen ersten Bildes und Fix v3**, siehe §12. Anlass: Daniels Frage, ob sich
der Videodecoder im Radio austauschen lässt, und der Auftrag, die Softwareseite (Decoder-Parameter,
Low-Latency-Modus, Codec-Firmware) mit Belegen aus dem Disassembly zu prüfen.

Grundlage: `profile.log` aus vier Fahrten (121k Frames, siehe
[gstreamer-qnx-portierung-latenz.md](gstreamer-qnx-portierung-latenz.md)): vom AA-Videosink bis
`screen_post_window` im Mittel 6,9 ms, davon 6,7 ms im Aufruf `VP_Decode` (AndroidAuto VA 0x126cc8,
synchron). Frühere Codec-Arbeiten: `research/video-codecs/`, [v0.2.1-mcp-decoder.md](v0.2.1-mcp-decoder.md),
PR #68 (H.265/VP9/AV1).

## 1. Kurzfassung

1. **Hardware tauschen: nein.** Der Decoder ist der IVA-HD-Block (HDVICP2) im Jacinto-6-SoC. Kein
   eigenes Bauteil.
2. **Die 6,7 ms sind nicht reine Decodierzeit.** Die MCP-Firmware (`/extbin/apps/bin/mcp.bin`, läuft
   auf dem Cortex-M4 IPU2) kopiert nach dem Decodieren jedes Bild per EDMA in den Ausgabepuffer des AP
   und wartet danach **zweimal fest `Task_sleep(2)`** (einmal nach der Luma-, einmal nach der
   Chroma-Ebene), statt auf das Ende der DMA zu prüfen. Bei der SYS/BIOS-Standard-Tickdauer von 1 ms
   sind das geschätzt **3–4 ms je Bild, also rund die Hälfte der 6,7 ms**. Die eigentliche Kopie dauert
   geschätzt 0,4–0,7 ms.
3. **Low-Latency-Parameter bringen nichts mehr:** `displayDelay=0` (Ausgabe in Decodier-Reihenfolge) ist
   schon gesetzt, B-Frames kommen keine. Slice- bzw. Datensync-Betrieb ist in dieser MCP-Firmware nicht
   implementiert (Stubs „DataSyncPutFxn() not implemented!“) und am Eingang ohnehin nutzlos, weil AA jedes
   Bild als vollständige Access Unit liefert.
4. **Codec-Firmware tauschen: nein.** Der TI-H.264-Decoder ist statisch in `mcp.bin` gelinkt
   (SYS/BIOS 6.37.00.20, XDC 3.25.04.88, Framework Components IRES HDVICP2). Ein Tausch hieße die ganze
   MCP-Firmware ohne Quellen neu zu linken. Für die Latenz brächte eine neuere TI-Version nichts, für
   HEVC/VP9 fehlt das Silizium.
5. **Der eigentliche Hebel ist ein kleiner Patch in `mcp.bin` („mcpfast“):** Sleep durch Abfrage des
   EDMA-Fertig-Bits ersetzen. Geschätzter Gewinn **≈ 2,8–3,6 ms je Bild** (dec von 6,7 auf ≈ 3,1–3,9 ms),
   wenn die Tickdauer 1 ms beträgt. Das ist nicht gemessen. Mit 0,5 ms Tick wären es nur ≈ 1,2 ms.
   `mcp.bin` steht nicht auf der AP-Protection-Liste; Laden flüchtig per SD möglich (§6).

Die Aussage aus der GStreamer-Evaluierung „Radio-Seite am Boden, 6,7 ms HW-Decode“ ist damit zu
korrigieren: ein großer Teil davon sind feste Wartezeiten in der Firmware.

## 2. Wo der Decoder sitzt (Belege)

| Komponente | Beleg |
|---|---|
| AP-Seite (QNX, A15) | AndroidAuto ruft `VP_Decode` (Proxy 0x13ed00) synchron bei 0x126cc8; Nachricht Kommando 3, 48 Byte, über EasyLink an MCP. CarPlay identisch über `libScreenStream.so`. |
| MCP-Firmware | `extbin/apps.tmp/bin/mcp.bin`, SHA256 `488588f4…43ab5`, aus `EXTBIN_APPS.bin` (SHA256 `4241058e…6346c`, mib2patch LFS). Container mit 7 Records, Record 2 = Code bei VA 0x85c72b00. String „CortexM4 (IPU2)“, „+ SYS/BIOS = v6.37.00.20“, „+ XDC Tools = v3.25.04.88“. |
| Lader | `ConnectMCP` (SHA256 `fec0e812…a27c`): „Initialize IPU2“, „Failed to put IPU2 into reset...“, „Releasing IPU, CPU0 and CPU1 from reset...“, „Initialize Ivahd“, Option `-CRC`. Start aus der STDF-IFS mit `-a 0x86000000 -s 32MiB -dw 1024 -dh 480 -ew 1024 -eh 480`. |
| Codec | Dispatch-Tabelle 0x85e0ea28: ID 1 = H.264 (`H264DecoderOpen`, 0x85e0f262), ID 2 = MPEG-4 Visual. Creation-Block an 0x85e26b42 (TI `IVIDDEC3_Params` + `IH264VDEC`-Erweiterung, siehe v0.2.1). |

Ablauf eines Bildes in MCP (Kommando-3-Handler 0x85e1b640 → synchroner Wrapper 0x85e265be → H.264
`process` 0x85e0f7d0):

1. 0x85e1b652: Zeitstempel Start (ctx+0x44, DMTimer, 20 MHz).
2. IVA-HD decodiert das Bild in seinen eigenen DPB-Puffer (`process()`-Aufruf, HDVICP2 wartet per
   Semaphore auf Mailbox-Interrupt).
3. Ausgabe 0x85e1026c–0x85e102a6: zwei EDMA-Kopien vom Decoder-DPB in den AP-Ausgabepuffer (Ziel aus der
   Anfrage, W+0xc), danach je `Task_sleep(2)`.
4. 0x85e265fa: Statistik (0x85e2651c, Endzeitstempel), Antwort an den AP.

## 3. Der Fund: feste Wartezeit statt DMA-Fertigmeldung

Disassembly (Record 2 als Thumb-ELF bei 0x85c72b00, `llvm-objdump --triple=thumbv7em-none-eabi`):

```
85e1027c  bl   0x85e1cf72        ; EDMA Luma: Deskriptor füllen + manuell auslösen (Event 0x10)
85e10280  movs r0, #0x2
85e10282  bl   0x85e2ddf4        ; Task_sleep(2)
85e102a0  bl   0x85e1cf72        ; EDMA Chroma (Event 0x11)
85e102a4  movs r0, #0x2
85e102a6  bl   0x85e2ddf4        ; Task_sleep(2)
85e102b8  str  r5, [r7, #0x18]   ; Bytes geschrieben = 1,5 x Fläche, danach Rückkehr und Antwort
```

**0x85e2ddf4 ist `Task_sleep`** (SYS/BIOS 6.37): Rückkehr bei Timeout 0 (`cbz`), Konstruktion eines
Clock-Objekts auf dem Stack mit Callback 0x85e2f5cd und dem übergebenen Timeout (0x85e303e4), Sperren per
`BASEPRI`, Task_self (0x85e30044), Einhängen, Scheduler (0x85e2e7f8), Freigabe. Das ist das typische
Muster von `Task_sleep(ticks)`.

**Die DMA meldet ihr Ende, MCP fragt es nur nicht ab:**

- 0x85e2219c schreibt `1<<event` nach Basis+0x2810 (EDMA3 Shadow Region 4, ESR = manueller Trigger).
- Kanal-Setup 0x85e1cf94 (Aufrufe 0x85e0f366/0x85e0f372 mit Kanal 0x10/0x11): OPT =
  0x0010000C | (Kanal<<12). Also **TCINTEN=1**, TCCMODE=0 (normale Fertigmeldung nach dem Schreiben),
  STATIC=1, AB-Sync, TCC = Kanal. Setup setzt außerdem IESR (0x85e221fa, Basis+0x2860).
- Damit setzt der EDMA-Controller nach Abschluss jeder Ebene das Bit in IPR (Basis+0x2868).
- 0x85e221dc liest IPR & (1<<event), 0x85e22232 löscht per ICR (Basis+0x2870).
- Die fertige Warteschleife 0x85e1d03c („Waiting for DMA completion on event %d...“, nach 1000 Abfragen
  neu auslösen) hat **keinen Aufrufer** (keine `bl`, kein Literal-Zeiger). ICR wird im Decodierpfad nie
  geschrieben (einzige Aufrufer von 0x85e22232: 0x85e1cf5a im Kanal-Freigabepfad und eben 0x85e1d080).

Die OEM nutzt also „auslösen + fest 2 Ticks schlafen“ als Fertigmeldung. Das ist langsamer und
gleichzeitig schwächer als die Hardware-Meldung.

**Kosten (Schätzung, nicht gemessen).** `Task_sleep(n)` endet am n-ten Tick-Rand nach dem Aufruf, wartet
also zwischen (n−1) und n Ticks. Der erste Sleep wartet 1–2 Ticks und endet auf einem Tick-Rand. Der
Chroma-Trigger folgt wenige Mikrosekunden danach, deshalb wartet der zweite Sleep fast genau 2 Ticks.
Summe ≈ 3–4 Ticks, Mittel ≈ 3,5 Ticks. Bei 1 ms Tick sind das **≈ 3,5 ms von 6,7 ms**.

Tickdauer: im Binary nicht direkt belegt. Timer ist ein DMTimer (Strings des Moduls
`ti.sysbios.timers.dmtimer`, Zeitstempel 0x85e2d410 liest Register bei 0x48034028), Takt 20 MHz (Literal
20000000 bei 0x85e1e9ac im Logger, Umrechnungsfaktor 0x3851b717 ≈ 1/20000 in 0x85e2651c). Eine
Periode von 1 ms (20000 Takte bzw. Reload 0xFFFFB1E0) steht nicht als Konstante im Image, wird also zur
Laufzeit aus `Clock.tickPeriod` gerechnet. 1000 µs ist der SYS/BIOS-Standard. **Offen, Messung M1 klärt
das.**

**Plausibilitätsprüfung.** Ohne die Sleeps blieben ≈ 3,2 ms für IVA-Decode + IPC. 800x480 sind 1500
Makroblöcke; der IVA-HD ist für 1080p60 (489.600 MB/s) ausgelegt, das entspricht ≈ 3,1 ms für 1500 MB bei
voller Last und hohen Bitraten. AA liefert deutlich niedrigere Bitraten, also passt das Budget, ist aber
knapp. Der Befund ist damit konsistent, aber erst die Messung zeigt die echte Aufteilung.

Die reale EDMA-Dauer: 384.000 B Luma + 192.000 B Chroma. Bei 0,8–1,5 GB/s DDR→DDR (Schätzung,
Jacinto-6-EDMA3-TC) sind das 0,4–0,7 ms.

## 4. Low-Latency-Parameter des TI-Decoders

Werte aus dem Creation-Block (Open-Funktion 0x85e0f262, siehe v0.2.1, hier nachgeprüft):

| Feld | Wert | Bedeutung | Hebel? |
|---|---|---|---|
| displayDelay | 0 | `IVIDDEC3_DECODE_ORDER`: Bild wird im selben `process()` ausgegeben | schon optimal |
| dpbSizeInFrames | −1 | `IH264VDEC_DPB_NUMFRAMES_AUTO` (aus Level) | bei Decode-Order ohne Wirkung auf Latenz |
| inputDataMode / outputDataMode | 3 / 3 | `IVIDEO_ENTIREFRAME` | siehe unten |
| maxFrameRate / maxBitRate | 30000 / 10 Mbit/s | laut TI-Guide für den Decoder irrelevant | nein |
| B-Frames | 0 (Fahrt-Logs) | keine Umsortierung | – |

**Slice- bzw. Datensync-Betrieb:**

- Eingang (`inputDataMode` = Slice): würde helfen, wenn ein Bild stückweise ankäme. AA schickt jedes Bild
  als eine vollständige Access Unit in einer AAP-Nachricht; sie liegt komplett im RAM, bevor
  `VP_Decode` überhaupt aufgerufen wird (memcpy ins Eingabefenster bei 0x126be8). Kein Gewinn.
- Ausgang (`outputDataMode` = Zeilen, `IVIDEO_NUMROWS`): der Decoder ruft je N Makroblockzeilen einen
  Callback, sodass Kopie und Anzeige überlappen könnten. MCP enthält dafür nur Stubs:
  „DataSyncPutFxn() not implemented!“ (ADR bei 0x85e10324), „DataSyncGetFxn() not implemented!“
  (0x85e10344). Man müsste Callbacks in der M4-Firmware schreiben, ein neues Teilbild-Protokoll über
  EasyLink bauen und den AA-Renderer umbauen. Gewinn höchstens die Überlappung von Kopie und Decode
  (< 1 ms nach dem mcpfast-Patch). **Nicht empfohlen.**

## 5. Codec-Firmware tauschen?

- Der H.264-Decoder ist als TI-Bibliothek statisch in `mcp.bin` gelinkt, zusammen mit SYS/BIOS, den
  Framework Components (`ti.sdo.fc.ires.hdvicp.hdvicp2`, `ti.sdo.fc.ires.tiledmemory`) und Delphis eigenem
  Code (EasyLink, VPlayer-Queues `VPlayerCmd_Ap2McpQueue`, Logger). Die ICONT-Firmware des IVA-HD steckt
  in der Codec-Bibliothek.
- Die Version steht nicht als Klartext im Image, MCP loggt sie nur zur Laufzeit
  („Version of H264 library: %s“ per `XDM_GETVERSION`). Auslesen per M1.
- Tausch = komplette M4-Firmware ohne Quellen neu linken oder eine Bibliothek binär transplantieren.
  Aufwand sehr hoch, Risiko hoch.
- Nutzen für die Latenz: keiner erkennbar. Die Decodierzeit hängt an der HDVICP2-Hardware-Pipeline, neuere
  TI-H264VDEC-Versionen bringen vor allem Fehlerbehebungen. HEVC/VP9/AV1 kann der IVA-HD nicht (PR #68).
- **Urteil: nicht verfolgen.**

## 6. Der Patch „mcpfast“ (Entwurf, nicht gebaut)

### 6.1 Änderung

Die tote Warteschleife bei 0x85e1d03c (76 Byte bis zu ihrem String bei 0x85e1d088) wird durch eine eigene
Schleife ohne Neu-Auslösen ersetzt, mit Rückfall auf das OEM-Verhalten:

```
85e1d03c: b530        push  {r4, r5, lr}
85e1d03e: 4605        mov   r5, r0              ; Event 0x10/0x11
85e1d040: f44f 2480   mov.w r4, #0x40000        ; Abbruch nach 262144 Abfragen
85e1d044: 4628        mov   r0, r5
85e1d046: f005 f8c9   bl    0x85e221dc          ; IPR-Bit gesetzt?
85e1d04a: b928        cbnz  r0, 0x85e1d058
85e1d04c: 1e64        subs  r4, r4, #1
85e1d04e: d1f9        bne   0x85e1d044
85e1d050: 2002        movs  r0, #2              ; Timeout: wie OEM Task_sleep(2)
85e1d052: f010 fecf   bl    0x85e2ddf4
85e1d056: bd30        pop   {r4, r5, pc}
85e1d058: 4628        mov   r0, r5
85e1d05a: f005 f8ea   bl    0x85e22232          ; ICR: Bit löschen
85e1d05e: bd30        pop   {r4, r5, pc}
```

Aufrufstellen (je 6 Byte, gleiche Länge wie vorher):

| Stelle | OEM | neu |
|---|---|---|
| 0x85e10280 (H.264 Luma) | `2002 f01d fdb7` | `2010 f00c fedb` (movs r0,#0x10; bl 0x85e1d03c) |
| 0x85e102a4 (H.264 Chroma) | `2002 f01d fda5` | `2011 f00c fec9` (movs r0,#0x11; bl 0x85e1d03c) |
| 0x85e18128 / 0x85e18144 (MPEG-4) | `Task_sleep(2)` | gleich, Event 0x10/0x11 (sonst bleiben dort IPR-Bits stehen) |
| 0x85e15342 / 0x85e1535e (Encoder, Kanal 0x12/0x13) | `Task_sleep(2)` | optional, für AA ohne Bedeutung |

Bytes mit clang/ld.lld (armv7em, `--defsym` auf die OEM-Adressen) erzeugt und zurück disassembliert.
Danach CRC32 von Record 2 im Container-Header neu setzen (ConnectMCP prüft mit `-CRC`, die CRC-Werte sind
mit zlib reproduzierbar, siehe v0.2.1).

### 6.2 Warum das sicher genug ist

- IPR wird mit TCCMODE=0 erst gesetzt, **nachdem** die Daten geschrieben sind. Das ist eine echte
  Fertigmeldung und strenger als die OEM-Wartezeit.
- IPR startet nach dem IPU2-Reset bei 0. Die neue Schleife löscht das Bit nach jeder Meldung. Deshalb
  bleibt kein Bit stehen, solange alle Stellen gepatcht sind, die die Kanäle 0x10/0x11 nutzen (H.264 und
  MPEG-4).
- Bleibt die Meldung aus, greift nach ≈ 262k Abfragen der OEM-Sleep. Schlimmster Fall: einmalig einige
  zehn ms Verzögerung, kein Hänger.
- Kein Eingriff in IVA-HD, Puffergrößen, Heap oder Protokoll. Die AP-Seite (AndroidAuto, CarPlay) bleibt
  unverändert.
- Restrisiko: ob ein anderer Programmteil (z. B. Framework Components) IPR-Bits 16/17 der Region 4 per
  Interrupt löscht. Statisch gibt es keinen zweiten ICR-Schreiber; ein Hwi über ein inline berechnetes
  Register ist nicht ausgeschlossen. Dann griffe der Timeout-Rückfall (≈ OEM-Verhalten plus
  Schleifenzeit). Der A/B-Test (dec-Spalte) zeigt das sofort.

### 6.3 Laden ohne Flash-Änderung (empfohlen) oder dauerhaft

`/extbin/apps/bin/mcp.bin` steht **nicht** auf der AP-Protection-Liste (siehe
`docs/firmware-system/ap-protection-ausloeser.md`, 11 geprüfte Dateien). Zwei Wege:

- **L2, flüchtig (empfohlen):** gepatchte Datei nach `/ramdisk`, dann aus `boot.sh` vor der ersten
  Projektion `ConnectMCP -b /ramdisk/mcp.bin -CRC -a 0x86000000 -s 33554432 -dw 1024 -dh 480 -ew 1024 -eh 480`.
  ConnectMCP setzt IPU2 selbst in Reset, lädt und gibt frei (Strings oben). AndroidAuto und CarPlay öffnen
  die MCP-Verbindung erst pro Sitzung (AA: Proxy-Init 0x126470 im Videosink-Setup, Uninit 0x126f30 am
  Sitzungsende; CarPlay: `ScreenStreamStart` → `VP_InitializeProxy`). Ohne Karte startet das Radio wieder
  mit der OEM-Firmware. Offen: ob der AP-seitige EasyLink-Zustand einen IPU2-Neustart übersteht. Das ist
  der erste Testpunkt; Schalter `MCP_FAST`, Standard an (Projektregel), GEM-schaltbar, Log nach
  `mods/log/mcp.log`.
- **L1, dauerhaft:** wie beim Starter `mcp.bin.oem` sichern und `mcp.bin` ersetzen. Einfacher, aber
  Flash-Änderung. Erst nach erfolgreichem L2-Test.

## 7. Messplan (trennt Messung und Schätzung)

| Schritt | Was | Ergebnis | Eingriff |
|---|---|---|---|
| M1 | `MCPUtility -log -get` während AA läuft, Ausgabe auf die Karte | MCP-intern „[Decoder] Avg: X ms, High: Y ms“ (Start bei Anfrage-Eingang 0x85e1b652, Ende nach DMA-Sleeps) und „Version of H264 library“. Differenz zu 6,7 ms = IPC-Anteil. Auflösung nur ganze ms | keiner am Decoder (eigener Logger-Kanal `McpLogger_Mcp2ApQueue`; **nicht** `-vp`, das sperrt den Decoder) |
| M2 | DPLL_IVA-Register lesen (eigenes Lese-Tool, `mmap_device_memory` nur lesend) | tatsächlicher IVA-HD-Takt (OPP_NOM 388 MHz oder höher?) | keiner |
| P1 | mcpfast über L2, A/B mit RC-Profiler (`profile=1`, Spalte dec) je 2 min | Gewinn je Bild gemessen | flüchtig |

Erwartung bei 1 ms Tick: dec 6,7 → ≈ 3,1–3,9 ms. Bleibt dec fast gleich, ist die Tickdauer kleiner oder
der Timeout-Rückfall greift (Log-Zähler in mcpfast-Variante mit Diagnose möglich).

## 8. Weitere Hebel im Videopfad (zur Einordnung)

- **IVA-HD-Takt** (nach M2): läuft der IVA unter OPP_HIGH (532 MHz), brächte Hochtakten ≈ 25 % der reinen
  Decodierzeit (≈ 0,8 ms). Braucht passende AVS-Spannung auf VDD_IVA über den PMIC, riskant. Nur nach
  Messung.
- **AP-Kopie im Renderer** (bekannt): memcpy 576 KB aus ungecachtem Decoder-Ausgang 3,7–3,8 ms, NEON
  (copy=3) 2,1 ms, Zero-Copy über libscreen ≈ 0. Das liegt nach dem Decoder und ist getrennt zu sehen.
- **Doppelte Kopie** (Decoder-DPB → AP-Ausgabe per EDMA → Screen-Puffer per memcpy): Direkt in einen
  Screen-Puffer decodieren ginge nur mit physisch zusammenhängendem, für MCP erreichbarem Screen-Puffer.
  Forschungsthema, nicht Teil dieses Patches.
- Bildrate bleibt durch vsync begrenzt (≈ 58–59 fps). mcpfast verkürzt die Latenz je Bild, nicht die fps.

## 9. Reproduktion

```
git -C mib2patch lfs pull --include=firmware/EXTBIN_APPS.bin
tar -xzf mib2patch/firmware/EXTBIN_APPS.bin extbin/apps.tmp/bin/{mcp.bin,ConnectMCP,MCPUtility}
dd if=mcp.bin of=seg2.bin bs=1 skip=632 count=$((0x1be742))
printf '.syntax unified\n.thumb\n.text\n.incbin "seg2.bin"\n' > w.s
clang -target armv7em-none-eabi -c w.s -o w.o && ld.lld -Ttext=0x85c72b00 w.o -o w.elf
llvm-objdump -d --triple=thumbv7em-none-eabi --start-address=0x85e10200 --stop-address=0x85e102d0 w.elf
```

Geprüfte Bereiche: 0x85e0f356–0x85e0f378 (Kanal-Setup), 0x85e10200–0x85e102d0 (Ausgabe), 0x85e1cf72–
0x85e1d088 (Deskriptor, tote Warteschleife), 0x85e2219c–0x85e2224c (EDMA-Register), 0x85e2ddf4–0x85e2de52
(Task_sleep), 0x85e2651c–0x85e26668 (Statistik, Wrapper), 0x85e14c0a/0x85e17a34/0x85e15330/0x85e18118
(weitere Kanäle und Sleeps). Keine OEM-Bytes im Repo außer den zitierten Befehlsworten.

## 10. Umsetzung (08.12.2026, 23:55)

Auf Daniels Anweisung gebaut, am Radio noch ungetestet.

- ACP main bf023e0: `features/mcpfast/patch_mcp.py` (prüft OEM-SHA256, OEM-Bytes jeder Stelle und alle Record-CRCs,
  setzt CRC32 Record 2 neu: 41c3846e → 51208ade), OEM-`mcp.bin` als Bauteil `build-deps/oem/mcp.bin`.
  Ausgabe `mods/bin/mcp/mcp.bin` SHA256 `33294fa6cb007d4ffc2a45e9bedc8271a6a152f4e3e46215046a642af8d48f9a`;
  zurück disassembliert, alle vier Aufrufstellen zeigen auf 0x85e1d03c, Poll-Funktion wie §6.1.
- `mods/bin/mcp/mcp.sh --boot` (aus boot.sh, früh): wartet bis der OEM-ConnectMCP fertig ist, lädt nur ohne USB-AOA-Sitzung
  (sonst nach dem Trennen), `ConnectMCP -b /ramdisk/sdmods/mcp.bin -CRC -a 2248146944 -s 33554432 -dw 1024 -dh 480 -ew 1024 -eh 480`,
  Log `mods/log/mcp.log`, Status `/ramdisk/sdmods/mcp.state`. `MCP_LOG`: `MCPUtility -log -get` → `mods/log/mcplog.log`.
- Schalter MCP_FAST und MCP_LOG standardmäßig an, GEM-Seite „AA Decoder (MCP)“.
- Paket SD-67 (Release sd-67-20261208, Kanal test, ZIP-SHA256 95179907…057a), Lauf 48178741292.

Prüfpunkte beim Test: (1) mcp.log zeigt „an: mcpfast geladen“ und ConnectMCP-Ausgabe ohne CRC FAIL; (2) AA-Bild kommt
(EasyLink übersteht IPU2-Neustart); (3) profile.log dec mit MCP_FAST an vs. aus; (4) mcplog.log „[Decoder] Avg“.
Bleibt das Bild schwarz: im GEM MCP_FAST aus und neu starten.

## 11. Erstes Bild 75–146 ms mit mcpfast v1 (Befund 09.12., Fix v2)

**Messung** (profile.log 09.12., Logs `test-20261209-0809`, Auswertung `docs/fahrten-auswertung/test-20261209-0809-auswertung.md`):
erste Sekunde jeder Sitzung, n=2 Bilder (IDR + P):

| Sitzung | Firmware | dec Summe/Max erste Sekunde | Folgebilder |
|---|---|---|---|
| 1–6 | OEM | 13–21 ms / **7–8 ms** | 6–8 ms |
| 7 (b9) | mcpfast v1 | 150 ms / **146 ms** | 4 ms |
| 8 | mcpfast v1 | 80 ms / **76 ms** | 4 ms |
| 9 | mcpfast v1 | 79 ms / **75 ms** | 4 ms |

Mit OEM ist das erste Bild nicht langsamer als die übrigen. Ein IVA-HD-Kaltstart scheidet damit als Ursache aus,
denn er träte mit beiden Firmwares auf.

**Herleitung (Schätzung aus den Zahlen, nicht direkt gemessen):** v1 fragt IPR bis zu 0x40000 = 262.144 Mal ab und fällt
erst dann auf `Task_sleep(2)` zurück. Ein Durchlauf (bl 0x85e221dc, Literal, RAM-Zugriff, Peripherie-Lesezugriff auf den
EDMA-TPCC über L3, Vergleich, Zähler) kostet auf dem M4 (IPU2, ca. 213 MHz) etwa 60 Takte ≈ 0,28–0,29 µs.
262.144 × 0,286 µs = **75 ms**, also genau der gemessene Wert. 146 ms ≈ 2 × 73 ms entspricht beiden Ebenen (Luma
und Chroma) im Timeout. Das erste Bild läuft also in den Timeout-Pfad, die Folgebilder nicht.

Warum das Fertig-Bit beim ersten Bild ausbleibt, ist statisch nicht eindeutig. Ausgeschlossen ist eine Altlast in
IPR/EMR, denn die DMA-Initialisierung 0x85e2224e löscht beim MCP-Start ECR/EECR/IECR/ICR (Region 4, je 0xFFFFFFFF) und
EMCR (0xF0000) und setzt DRAE4 |= 0xF0000 (Kanäle 16–19). Zwei Kandidaten bleiben:
1. **Verhungern:** v1 belegt die CPU bis zu 75 ms ohne Abgabe. Die OEM gibt nach jedem Trigger per `Task_sleep(2)` ab.
   Hängt das erste Bild einer Sitzung an Arbeit einer niedriger priorisierten MCP-Task (Erstzugriff, Logger-Task mit
   MCP_LOG, IVA-/Codec-Nacharbeit), kann die DMA erst nach dem Timeout fertig werden.
2. **MCP-Logger:** In allen drei mcpfast-Sitzungen lief zusätzlich `MCPUtility -log -get` (MCP_LOG), in den OEM-Sitzungen
   nicht. Beim Öffnen des Decoders loggt MCP viele INF-Zeilen; ein blockierender Logkanal würde das erste Bild bremsen.
   Gegen diese Erklärung spricht, dass 75/76 ms fast exakt dem Timeout entsprechen.

**Fix mcpfast v2** (ACP main 5386e35, `features/mcpfast/patch_mcp.py`, nicht gebaut): Abfrage in Runden zu 0x2000
Durchläufen (≈ 2,3 ms), danach `Task_sleep(1)` (CPU abgeben), höchstens 8 Runden (≈ 26 ms schlimmster Fall). 42 Byte
an 0x85e1d03c, zurück disassembliert, CRC Record 2 → f34f1e27, Ausgabe-SHA256
`f40e93ad3b55ffcdc037fb437214aa2acf39921923a1d284171eee0487df71d5`.

Die erste Sekunde im nächsten profile.log entscheidet:
- erstes Bild ≈ 4–7 ms: Verhungern war die Ursache, v2 behebt sie;
- ≈ 3–26 ms, abhängig von der Rundenzahl: das Fertig-Bit kommt beim ersten Bild spät oder gar nicht, v2 begrenzt den
  Schaden auf höchstens 26 ms (OEM-ähnliches Verhalten);
- weiter ≈ 75 ms: die Ursache liegt nicht in der Schleife (Logger), dann ein Lauf mit MCP_LOG aus.

Normale Bilder bleiben unverändert (Fertig-Bit nach 0,4–0,7 ms, weit unter 2,3 ms).

## 12. Ursache des langsamen ersten Bildes: OEM-ISR quittiert das Fertig-Bit (09.12. abends, Fix v3)

**Befund aus dem Disassembly** (Record 2 als Thumb, `llvm-objdump --triple=thumbv7em-none-eabi`):

1. **Kanal-Einrichtung 0x85e1cf94** (pro Decoder-Öffnung, also pro Sitzung; Aufrufer H.264 0x85e0f366/0x85e0f372,
   außerdem 0x85e14c0c/18 und 0x85e17a3a/46): `EECR` (0x2828) → `ECR`+`SECR` (0x85e2237e) → `EMCR` (0x85e2235c) →
   PaRAM-Satz = Kanal (0x85e2239c) → OPT 0x0010000C|ch<<12, CCNT=1, LINK=0xFFFF → Callback eintragen (0x85e221b8, nur
   wenn r2≠0) → `DCHMAP` (0x85e221c6) → `DMAQNUM` Queue 1 (0x85e22128) → `EESR` (0x85e22324) → **`IESR` (0x85e221fa)**.
   Der Abschluss-Interrupt der Kanäle 0x10/0x11 ist also in jeder Sitzung eingeschaltet. IPR wird beim Öffnen nicht
   gelöscht (nur beim Freigeben 0x85e1cf48: DCHMAP=0, ICR, IECR, PaRAM frei).
2. **Callbacks** (Literale 0x85e0f560/0x85e0f564): Kanal 0x10 → 0x85e0f151, Kanal 0x11 → 0x85e0f171. Beide loggen nur
   „Decoder dmaLumaCompleteIsr not implemented“ bzw. „Decoder dmaChromaCompleteIsr not implemented“ (0x85e1e81a).
   Nicht belegte Kanäle zeigen auf 0x85e220f9 („irq_not_handled“), Tabelle 0x85e3ff24 (64 Einträge, Init 0x85e2227c).
3. **EDMA-ISR 0x85e2c7a0** (als Handler registriert in der DMA-Init 0x85e2224e, Literal 0x85e223fc): liest Shadow-IPR/IPRH
   (Region 4, 0x2868/0x286c), ruft für jedes gesetzte Bit `table[ch]()` und **schreibt das Bit nach ICR (0x2870)**,
   Schleife bis IPR und IPRH 0 sind.

**Folge:** Die mcpfast-Abfrage und die ISR konkurrieren um dasselbe Bit. Gewinnt die ISR, ist IPR schon wieder 0,
bevor die Abfrage es liest, und die Abfrage läuft bis zum Timeout. Das erklärt die Messwerte exakt: v1 (0x40000
Durchläufe) = 75 ms je verpasster Ebene, 146 ms wenn beide Ebenen verpasst werden. Mit der OEM-Firmware war das ohne
Wirkung, weil sie ohnehin nicht abfragt, sondern fest schläft.

Belegt ist der Mechanismus (Code). **Nicht belegt** ist, warum die ISR fast nur beim ersten Bild einer Sitzung gewinnt
(13 von 13 Sitzungen mit mcpfast: nur Sekunde 1 betroffen, Folgebilder 3–4 ms). Kandidaten: Der Abschluss-Interrupt der
EDMA3-CC ist ein Puls beim Übergang IPR&IER 0→≠0; quittiert die Abfrage zuerst, findet die ISR IPR=0 vor. Beim ersten
Bild ist der Interrupt nach dem frischen `IESR` scharf und der Pfad zur IPU2 schneller als die Abfrage, danach
offenbar nicht mehr. Für den Fix ist das unerheblich.

**Fix mcpfast v3** (ACP `features/mcpfast/patch_mcp.py`, Quelle `poll_v3.s`, 46 Byte an 0x85e1d03c):

```
push {r4,r5,r6,lr}; mov r5,r0
bl   0x85e22216        ; IECR(ev) – Abschluss-Interrupt dieses Kanals aus (neu)
movs r6,#8
1: mov.w r4,#0x2000
2: mov r0,r5; bl 0x85e221dc (IPR&bit); cbnz r0,3f; subs r4,#1; bne 2b
   movs r0,#1; bl 0x85e2ddf4 (Task_sleep(1)); subs r6,#1; bne 1b; pop {r4,r5,r6,pc}
3: mov r0,r5; bl 0x85e22232 (ICR); pop {r4,r5,r6,pc}
```

- `IECR` wirkt ab dem ersten Aufruf pro Sitzung. Beim ersten Bild kommt es ca. 1 µs nach dem Auslösen, die Kopie dauert
  ≥ 0,4 ms, die ISR kann das Bit also nicht mehr vorher wegnehmen. Der nächste Sitzungsstart schaltet per `IESR` wieder
  ein, die Abfrage schaltet wieder aus.
- Nebenwirkungen: keine Funktion geht verloren, die Callbacks sind Log-Stubs. Es entfallen die zwei Logzeilen
  „…CompleteIsr not implemented“ je Bild (falls die ISR bei jedem Bild lief). Die ISR selbst bleibt für Kanäle 18/19
  aktiv; sie liest IPR ohne IER-Maske und würde ein gesetztes Bit 16/17 mitquittieren, wenn genau dann ein Interrupt
  der Kanäle 18/19 käme. Während AA sind 18/19 nach bisherigem Stand unbenutzt (Encoder), die Runden-Grenze von
  ca. 26 ms bleibt als Absicherung.
- Ausgabe: CRC32 Record 2 → `1b1884c7`, SHA256 `589d72a2d79d2c01fd17897c40de06026f2609c4ce3ccce5d46051827ef068ea`.
  Zurück disassembliert und die vier Aufrufstellen (0x85e10280/0x85e102a4/0x85e18128/0x85e18144 → `bl 0x85e1d03c`)
  geprüft. Nicht am Radio getestet.

**Erwartung im nächsten profile.log:** Sekunde 1 jeder Sitzung `dec` Max ≈ 4–7 ms (IDR braucht etwas länger als ein
P-Bild) statt 75/146 ms. Liegt sie bei ≈ 26 ms, kommt das Fertig-Bit wirklich nicht (dann Diagnose-Variante mit
Registerabzug ER/SER/EMR/CCSTAT beim Timeout). SD-73 enthält noch v1 und zeigt deshalb weiter 75 ms.

## 13. Gerätebestätigung v3 (10.12.2026)

Logs 10.12. 09:06, Paket SD-76 (`docs/fahrten-auswertung/test-20261210-0906-auswertung.md` §3.2/3.3): mcpfast v3 aktiv
seit SD-74. dec im Mittel ≈ 3,44 ms je Bild (OEM 6,72 ms), Maxima je Sitzung 7/9/30 ms statt 75/148 ms mit v1/v2.
Thema abgeschlossen.
