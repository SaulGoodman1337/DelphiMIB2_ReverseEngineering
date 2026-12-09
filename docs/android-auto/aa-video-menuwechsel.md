# AA-Video beim Wechsel VW-Menü ↔ Android Auto: warum es neu aufgebaut wird und wie es weiterlaufen kann

Stand 08.12.2026, Thread „AA-Video beim Menüwechsel weiterlaufen lassen“. Status: **Daniel hat Variante A freigegeben (09.12., „Ja“). Umgesetzt als RC61-AA7F (`vkeep=`), Emulator
geprüft, nicht am Radio** (ACP `features/aa-rc/rc61-aa7f`, siehe §5). Firmware MST2_EU_VW_P0879D, AndroidAuto OEM sha256 797264de…1e0, Lib
`libautoreceiver.so.1` (Analyse an `.v62`, nur 2 Byte von OEM verschieden), HMI `MIBHMI.jar` fd630fee…

Daniels Frage: Beim Zurückwechseln vom VW-Menü zu AA wird das Video neu aufgebaut. Kann das Video im Hintergrund
weiterlaufen, damit der Wechsel schneller geht?

Kurzantwort: **Ja, machbar, nur im AndroidAuto-Binary (RC-Blob), ohne HMI- oder Lib-Änderung und ohne AP-geschützte
Datei.** Der Neuaufbau kommt nicht vom Radio allein: Das Radio meldet dem Handy „NATIVE“, das Handy stoppt daraufhin
den Videostrom (~0,5 s später), und das Radio baut beim Stop Decoder und Fenster ab. Wenn man dem Handy das NATIVE
nicht meldet und stattdessen nur das AA-Fenster unsichtbar schaltet, läuft der Strom weiter und die Rückkehr ist
praktisch sofort.

## 1. Ablauf heute (statisch belegt)

### 1.1 HMI (Java, `de.vw.mib.asl.internal.androidauto.target`)
- `ASLHandler.handleAslApiLeaveAndroidAutoCanvas()`: Ereignis 6200003, dann
  `DSIAndroidAuto2.videoFocusNotification(2, true)` (Mode 2 = NATIVE, unsolicited = true), `VideoFocusState=2`,
  Property 2910002 (videoStreamAvailable) = true.
- `ASLHandler.handleAslApiEnterAndroidAutoCanvas()`: Ereignis 6200002, `videoFocusNotification(1, true)`
  (PROJECTED), `VideoFocusState=1`; ist `isVideoStreamAvailable()` falsch, startet `AA_VIDEO_AVAILABLE_TIMER` (3000 ms,
  bei Ablauf 2910002 = false).
- `DisplayableListener.onDisplayableHidden/Shown(4)`: derselbe Fokuswechsel, wenn die Displayable 4 (AA) verdeckt bzw.
  gezeigt wird (z. B. Kamera, Pop-ups).
- Die HMI schickt also nur den Fokus. Sie versteckt das AA-Fenster nicht selbst.

### 1.2 Lib `libautoreceiver.so.1`
- `VideoSink::setVideoFocus(int mode, bool unsol)` (0x8db50): baut nur `VideoFocusNotification` {focus, unsolicited}
  und schickt sie als Nachricht 0x8008 aufs Videokanal. Keine weitere Logik.
- `VideoSink::playbackStart/playbackStop` (0x8dad4/0x8daec) reichen Start/Stop des Handys an die Callback-Tabelle des
  AndroidAuto-Binaries weiter (+0x18/+0x1c). `MediaSinkBase::handleStop` (0x7e634) → +0x30 → playbackStop.
- `VideoFocusMode_IsValid`: nur 1..3 (PROJECTED, NATIVE, NATIVE_TRANSIENT). Es gibt in GAL 1.3 **keine
  Keyframe-Anforderung**; einen neuen IDR bekommt man nur über Stop/Start (= Fokus-Wechsel).

### 1.3 AndroidAuto-Binary (Callback-Vtable `IVideoSinkCallbacks` bei 0x175d10)
| Offset | Funktion | Wirkung |
|---|---|---|
| +0x0c | 0x125200 dataAvailable | `0x126b88` decode (bei uns `pipeline_decode`), dann `ackFrames` |
| +0x10 | 0x125338 codecConfig | SPS/PPS in den Eingangspuffer (0x126a90) |
| +0x14 | 0x125420 setup | |
| +0x18 | 0x1254e4 **playbackStart** | `0x126334`: MCP-Proxy anlegen (`0x13e008`, Puffer), `0x1265b8`: Decoder konfigurieren (`0x13e7f4`) und Fenster anlegen (`0x11ca60`: screen_create_context/window, Eigenschaften, 2 Puffer) |
| +0x1c | 0x1255d0 **playbackStop** | `0x126864` flush, `0x126edc` deinit: `0x13e47c` Decoder/Proxy freigeben, `0x11d124` Puffer schwarz posten, Fenster + Kontext zerstören (`0x11cfb8`) |
| +0x24 | 0x125778 videoFocusCallback | Fokuswunsch des Handys (0x8007) |

Wichtig für den Plan:
- `0x11d590(int visible)` existiert im OEM-Code: setzt `SCREEN_PROPERTY_VISIBLE` (0x33) am AA-Fenster und ruft
  `screen_flush_context`. Den Wert speichert es im globalen Wort **0x1765c8**; `0x11ca60` wendet beim Anlegen des
  Fensters genau dieses Wort an. Ein verstecktes Fenster bleibt also auch nach einem Neuaufbau versteckt, wenn man den
  Wert nicht zurücksetzt.
- `0x112e18` (OEM-Sichtbarkeitshandler, ruft 0x11d590 und 0x11d678 zorder) wird von der HMI nie aufgerufen
  (RC48/RC49-Befund, vis.c). Die Sichtbarkeit entsteht heute allein durch Anlegen/Zerstören des Fensters.
- Unser RC-Blob hängt schon an `setVideoFocus` (GOT 0x17635c → `six_vfocus`, six.c) und an flush/uninit/blank
  (pipeline.c). Es braucht keine neue Aufrufstelle.

## 2. Messung aus vorhandenen Logs (aa6.log, V- und F-Zeilen, RC49+)
`V … why=F` = Fokus an das Handy, `why=D` = Decoder-Abbau (pipeline_uninit), `why=U` = erstes Bild nach dem Neustart.

| Fahrt | Verlassen: Fokus 2 → Abbau (s) | Rückkehr: Fokus 1 → erstes Bild (s) |
|---|---|---|
| 04.12. 07:53 | 0,49 · 0,57 · 0,60 · 0,70 | 0,22 · 0,29 · 0,35 · 0,35 · 0,39 · 0,39 · 0,41 · 0,42 · 0,44 |
| 04.12. 22:09 | 0,53 · 0,58 | 0,33 · 0,46 · 1,42 |
| 05.12. | 0,50 · 0,51 · 0,53 · 0,58 · 0,58 · 0,59 · 0,60 · 0,61 · 0,62 | 0,23 · 0,35 · 0,36 · 0,37 · 0,37 · 0,39 · 0,40 · 0,41 · 0,48 · 0,51 · 0,54 · 0,68 · 1,10 |

- Rückkehr im AA-Prozess: typisch **0,35–0,45 s** (Median ≈ 0,39 s), Ausreißer 1,1–1,4 s. Dazu kommt der
  HMI-Kontextwechsel vor dem Fokus-Aufruf (nicht gemessen).
- Der Abbau kommt 0,5–0,6 s **nach** dem NATIVE. Das ist die Reaktionszeit des Handys (Stop-Nachricht), nicht des
  Radios. Beleg: 05.12., 11,335 s Fokus 2, 11,567 s schon wieder Fokus 1, trotzdem Abbau bei 11,940 s und neues erstes
  Bild erst 12,296 s. Das Handy arbeitet den Stop ab, obwohl die Projektion schon zurück ist; ein kurzer Ausflug ins
  Menü kostet so knapp 1 s schwarzes Bild.
- Wie sich die 0,39 s auf Handy (Encoder-Neustart, SPS/PPS, IDR) und Radio (Proxy, Decoder-Konfiguration,
  Fenster) aufteilen, steht in keinem Log. Das misst Stufe M (unten) mit.

## 3. Optionen

### A. Fokus behalten, Fenster ausblenden (empfohlen)
In `six_vfocus`: Kommt von der HMI Mode 2, wird **nicht** an das Handy gesendet; stattdessen `0x11d590(0)` (Fenster
unsichtbar). Kommt Mode 1, `0x11d590(1)`; an das Handy geht nichts (es ist noch PROJECTED). Das Handy streamt weiter,
der Decoder läuft weiter (Referenzbilder bleiben gültig), beim Zurückkommen ist das aktuelle Bild sofort da.
Erwartete Rückkehr im AA-Prozess: ein Compositor-Frame (≤ 17 ms) statt ≈ 390 ms. Der kurze Menü-Ausflug ohne
schwarzes Bild ist ein Nebengewinn.

Pflichtteile:
1. **Zeitgrenze `vkeep=<s>`**: bleibt der Fokus länger als vkeep Sekunden NATIVE (Standby, Radio länger im
   VW-Menü), wird das echte NATIVE nachgeschickt → OEM-Verhalten (Handy stoppt, Abbau). Das begrenzt Akku/Wärme am
   Handy. Vorschlag Paketstandard 300 s, 0 = aus (OEM).
2. **Sichtbarkeit zurücksetzen**: vor jedem Neuaufbau muss 0x1765c8 wieder 1 sein, sonst bleibt AA nach der nächsten
   Sitzung unsichtbar. Stellen: nach dem OEM-Blank in `video_blank` (Fenster ist dann weg, `0x11d590(1)` speichert nur),
   bei Sitzungsstart (`vis_start`) und beim Nachschicken des NATIVE.
3. **Kamera/PDC/Pop-ups**: laufen über denselben Fokus 2 (`DisplayableListener`), das Fenster wird also auch dann
   versteckt, und zwar sofort statt erst nach dem Stop des Handys. Am Gerät trotzdem ausdrücklich prüfen
   (Rückwärtsgang mit AA vorne).
4. **NATIVE_TRANSIENT (3)** und alles außer 1/2 unverändert an das Handy durchreichen.
5. **nav_back (RC38)** bleibt: der Navi-Tastendruck nach 2 → 1 hängt am Fokuswechsel, nicht an der Handy-Meldung.

Kosten:
- **Radio**: Der Decoder (IVA-HD, 6,7 ms/Bild) und die Kopie/Anzeige laufen weiter wie bei AA im Vordergrund. Bei
  60 fps und bewegter Karte ≈ 40 % IVA-HD und je nach `copy=` ein paar ms ARM pro Bild (copy=4 Zero-Copy: nur Post).
  Wärme wie „AA vorne“, also kein neuer Höchststand. Möglicher Nebeneffekt: das VW-Menü teilt sich die CPU mit den
  AA-Threads (Touch-Trägheit im VW-Menü war schon vor allen Mods da, siehe touch-latenz-hmi). Ausbaustufe A2: im
  versteckten Zustand nur dekodieren, nicht kopieren/posten, beim Zeigen das letzte Bild einmal posten.
- **Handy**: Encoder (800×480, H.264, HW) und WLAN-Übertragung laufen weiter, solange das Menü offen ist, höchstens
  vkeep Sekunden. Größenordnung einige 100 mW (Schätzung, nicht gemessen).
- **Protokoll**: Das Handy hält die Projektion für sichtbar. Folge: Es schickt im VW-Menü keinen Fokuswunsch (0x8007)
  mehr, falls es das heute tut (z. B. um bei Anruf/Abbiegung nach vorne zu wollen; in den Logs bisher nicht gesehen).
  Touch geht im VW-Menü ohnehin an die HMI. Audio- und Navi-Fokus sind getrennte Kanäle und unberührt.
- **HMI**: `videoStreamAvailable` bleibt true, der 3-s-Timer startet nicht; der HMI-Zustand ist der eines schnell
  startenden Stroms.

### B. NATIVE senden, aber Radio-Abbau sparen
Bei playbackStop Decoder und Fenster behalten (nur verstecken), bei playbackStart wiederverwenden. Spart nur den
Radioanteil (Proxy, Decoder-Konfiguration, Fenster); Encoder-Neustart und IDR des Handys bleiben. Eingriff in die
OEM-Init/Deinit mit Proxy-Lebensdauer, deutlich riskanter als A, Nutzen unbekannt bis Stufe M misst. Nur als Rückfall,
falls A am Handy Probleme macht.

### C. Standbild
Mit B kombinierbar: beim Zurückkommen sofort das letzte Bild zeigen, bis das neue kommt. Wirkt schneller, zeigt aber
0,3–0,4 s eine alte Karte. Nicht empfohlen.

### D. Keyframe anfordern
Gibt es in GAL 1.3 nicht (s. 1.2). Der einzige Weg zu einem IDR ist Stop/Start, also genau der heutige Ablauf.
Verworfen.

## 4. Plan (RC61-AA7F, nur auf Daniels Anweisung)
- **M (Messung, im selben RC)**: aa6.log-Zeilen für playbackStart/Stop (Hook der Vtable-Einträge +0x18/+0x1c oder
  der Aufrufe 0x126334/0x1265b8), codecConfig und erstes Bild. Gibt die Aufteilung Handy/Radio und belegt die Wirkung
  von A mit Zahlen (`F` → `U` bzw. `F` → sichtbar).
- **A** wie oben, aa.cfg-Schlüssel `vkeep=` (Standard im Paket 300, 0 = OEM), GEM-Schalter „AA-Video im Hintergrund
  weiterlaufen“ (an/aus) im AA-Mods-Menü.
- Voraussetzungen: aa.bin ist voll (RC60: 8 B frei, Grenze 0x14000 in aa.ld/build_rc*.py) → Grenze anheben (hinter
  0x200000+0x14000 ist nichts gemappt, PT_LOAD wächst mit). aa.cfg 16165/16384 B → Kommentar knapp halten oder
  Altkommentare kürzen.
- Emulator: `emu_rc61.py` mit Fällen 2→1 schnell, 2 > vkeep, Kamera-Fokus, Sitzungsende im versteckten Zustand
  (Sichtbarkeit muss danach 1 sein), Mode 3 durchgereicht.
- Gerätetest: (1) AA → VW-Menü → AA, Zeit bis Bild; (2) 10 s im Menü, Karte bewegt sich weiter (sichtbar beim
  Zurückkommen); (3) Rückwärtsgang mit AA vorne: Kamerabild sofort, nichts von AA darüber; (4) > vkeep im Menü:
  aa6.log zeigt nachgeschicktes NATIVE + Abbau, danach Rückkehr normal; (5) Standby/Klemme 15 aus und wieder an;
  (6) Handy-Akku/Temperatur subjektiv.
- AP-Schutz: nur AndroidAuto-Variante auf der Karte/Ramdisk (erlaubt). Keine HMI-, Lib-, IFS- oder geschützte Datei.

## 5. Umsetzung RC61-AA7F (09.12.2026)
- AndroidAuto.RC61-AA7F sha256 `0f65bb60bcde3818eb61b79bfca36781c9f05d1afa026f36981831ff94f04daa` (566540 B), aus
  Quellen gebaut (build.sh-Kette, bitgleich), Code-Grenze auf 0x18000 angehoben (aa.bin 83212 B).
- `six_vfocus`: Mode 2 → `0x11d590(0)`, nichts ans Handy; Mode 1 → `0x11d590(1)`, nichts ans Handy; nach `vkeep` s
  versteckt sendet `vk_tick` im Empfangsthread das echte NATIVE (gemerkter VideoSink); Zustandsautomat
  SHOWN/HIDDEN/SENDING/NATIVE mit atomarem Tausch, damit nie ein NATIVE nach einem PROJECTED rausgeht.
- `vk_session` je GalReceiver-Start: Sichtbarkeit 0x1765c8 wieder 1.
- Messung: Vtable 0x175d28/0x175d2c → `vk_pstart`/`vk_pstop`, aa6.log `P start|ready|stop|down`.
- aa.cfg `vkeep=300` (Paket), GEM „AA-Video im VW-Menue weiterlaufen vkeep“ (0/60/300/900) auf der Seite
  „AA 6.x GPS und Karte“. aa.cfg jetzt 16313/16384 B.
- Emulator: emu_rc61 28 Prüfungen (Verstecken/Zeigen ohne Senden, Zeitgrenze einmalig, PROJECTED nach Zeitgrenze,
  Mode 3 durch, vkeep=0 = OEM, vk_session, Vtable und Rückgabewerte), Regression RC60/49/59/57/43/42/41/50/54/56/26/27.
- Offen: Gerätetest (Liste in §4), danach Werte aus `P`-Zeilen eintragen (Anteil Handy/Radio der alten 0,39 s).

## Quellen
- HMI: `MIBHMI.jar` (ACP build-deps/hmi), CFR 0.152: ASLHandler, RequestHandler, DSIHandler, DisplayableListener,
  TimerHandler, `org.dsi.ifc.androidauto2.DSIAndroidAuto2` (2.11.2).
- Lib: `llvm-objdump` von `libautoreceiver.so.1.v62` (0x8d9e0–0x8dc90, 0x7e5f0–0x7e744, 0x91b80).
- AndroidAuto: `research/androidauto-oem/ghidra-output/decompiled.c` (FUN_001254e4, 001255d0, 00126334, 001265b8,
  00126edc, 0011ca60, 0011d590, 00112e18), Vtable 0x175d10 aus dem OEM-ELF.
- RC-Blob: ACP `features/aa-rc/rc60-aa7e/six.c` (six_vfocus), `pipeline.c` (flush/uninit/video_blank), `vis.c`.
- Logs: `fahrt-20261204-0753/aa6.log`, `fahrt-20261204-2209/aa6.log`, `fahrt-20261205/aa6.log` (Projektdateien).
- Verwandt: [rc6-video-focus-capability-audit.md](rc6-video-focus-capability-audit.md),
  [../radio-hmi/hmi-autostart.md](../radio-hmi/hmi-autostart.md), [touch-latenz-aa.md](touch-latenz-aa.md).
- Die Protokollbeschreibung open-android-auto `docs/channels/video.md` konnte am 08.12. nicht abgerufen werden
  (Abruflimit); die Aussagen zu Stop/Start stützen sich auf die eigenen Logs und die Lib.
