# GStreamer auf QNX 6.5 (Delphi MIB2) und AA-Latenz: Evaluierung

Stand 07.12.2026, 23:55 (MEZ). Auftrag Daniel (07.12. 23:22): GStreamer auf QNX portieren und
nach Erfolg weitere Stellschrauben finden, um die AA-Latenz auf ein Minimum zu drücken.
Baucode: Repo DelphiMIB2_AppConnectPlus, Branch `gstreamer-qnx`, Ordner `features/gstreamer-qnx/`,
Workflow `.github/workflows/gst-qnx.yml` (nur Artefakt, kein Release).

## 1. Ergebnis in Kürze

1. **Die Portierung baut.** GLib 2.56.4, GStreamer 1.16.3 (Core), gst-plugins-base 1.16.3 und
   h264parse aus gst-plugins-bad 1.16.3 übersetzen mit der Original-Toolchain des Radios
   (ntoarmv7-gcc 4.4.2, `-marm`) in GitHub Actions. Ergebnis ist die statische Probe `gstprobe`
   (ARM EABI5, 4,99 MB gestrippt, sha256 `b538220e…49fc5`, Lauf 47938579573). Sie braucht vom
   Radio nur `libc.so.3`, `libm.so.2`, `libz.so.2` und `libsocket.so.3`. Alle vier liegen auf dem
   Radio (`libz.so.2` wird z. B. von OnlineServices und SpeechManager geladen).
2. **Am Radio noch nicht gelaufen.** QNX-Binaries laufen nicht unter QEMU-User; der erste echte
   Lauf (`gstprobe info`, `gstprobe lat`) braucht ein Testpaket.
3. **GStreamer allein senkt die AA-Latenz nicht.** Die Profiler-Logs aus vier Fahrten zeigen, dass
   der Radio-Anteil der Videokette heute schon fast nur aus dem Hardware-Decode besteht
   (Abschnitt 4). GStreamer hat für den MCP/IVA-HD-Decoder des Radios kein Element. Ein
   Software-Decoder wäre langsamer als die 6,7 ms der Hardware. Die großen Hebel liegen vor dem
   Radio (Handy, Dongle, Transport) und im Touch-Pfad (Abschnitt 5).

## 2. Ausgangslage in der Firmware (P0879D)

Geprüft in `EXTBIN_APPS.bin` (mib2patch, LFS), entpackt nach `extbin/apps.tmp/`:

- **Kein GStreamer, kein mm-renderer, kein libav/FFmpeg.** Multimedia läuft über eigene
  VW/Delphi-Stacks (MediaServer, mm-ipod, libautoreceiver, libScreenStream, ConnectMCP/mcp.bin).
- **GLib ist schon da:** `lib/libglib.so` (1 195 595 B) ist eine monolithische GLib **2.44.1**
  (gelesen aus `glib_major/minor/micro_version` = 2/44/1) mit glib + gobject + gthread, aber
  ohne gio, gmodule und GRegex. NEEDED: libiconv.so, libffi.so, libc.so.3. Einziger Nutzer:
  `lib/libpango.so`. `.comment` = `GCC: (GNU) 4.4.2`. Damit ist belegt, dass eine GLib der
  2.4x-Linie mit genau dieser Toolchain baubar ist.
- TI unterstützt GStreamer auf QNX nicht (TI E2E, TDA4VM: Abhängigkeiten fehlen, TI nutzt dort
  OMX-IL). Einen öffentlichen QNX-Port gibt es nicht (Anfrage auf gstreamer-embedded 01/2020 ohne
  Antwort).

## 3. Portierung: Entscheidungen und Befunde

### Versionswahl

| Baustein | Version | Begründung |
|---|---|---|
| GStreamer | 1.16.3 | letzte Linie mit autotools; ab 1.18 nur Meson. Braucht GLib ≥ 2.40 |
| GLib | 2.56.4 | autotools, neuer als die 2.44.1 des Radios (Fehlerbehebungen), voll kompatibel zu GStreamer 1.16 |
| libffi | 3.3 | gobject braucht libffi |
| libiconv | 1.17 | QNX 6.5 hat kein iconv in der libc |
| libintl | eigener Stub (`stub/libintl.c`) | keine Übersetzungen nötig; gibt Texte unverändert zurück |

Alles wird **statisch** gelinkt: keine Kollision mit `/extbin/apps/lib/libglib.so`, keine
Plugin-Registry, kein dlopen, keine Dateien außerhalb der SD-Karte bzw. `/ramdisk`. Kein
AP-geschützter Pfad ist betroffen.

### Portierungsprobleme und Lösungen (alle im Branch committet)

| Problem | Ursache | Lösung |
|---|---|---|
| `gunixmounts.c: #error No _g_get_unix_mounts() implementation` | QNX hat weder mntent noch getfsstat | `patches/glib/0001-gunixmounts-qnx.patch`: QNX-Zweig gibt leere Mount-Listen zurück (GStreamer braucht sie nicht) |
| `make install` von GLib bricht ab (`No module named 'imp'`) | automake-`py-compile` nutzt das in Python 3.12 entfernte `imp` | `py-compile` vor dem Install durch No-op ersetzen (nur Host-Bytecode der gdbus-codegen-Skripte) |
| `gstfilesink.c: expected ',' or ';' before numeric constant` | QNX: `<sys/target_nto.h>` definiert `_NULL` als `0`. `GST_ELEMENT_ERROR(..., NULL)` wird zu `_gst_element_error_printf 0` | `stub/qnx_null.h` per `-include`: `#define _NULL ((void *)0)` (nur C). Nebenbei korrekt für Vararg-Sentinels wie `g_object_new(..., NULL)` |
| `conditional "USE_WPE" was never defined` | Fehler in gst-plugins-bad 1.16 autotools bei `--disable-external` | `USE_WPE_*`/`USE_CAIRO_*` vor configure vorbelegen (aus) |
| `ntoarmv7-gcc: unrecognized option '-pthread'` | QNX braucht kein -pthread (pthreads in libc.so.3) | nur Warnung, harmlos |
| `lock-free atomic intrinsics... no` | gcc 4.4.2 hat für QNX keine `__sync_*`-Implementierung | GLib fällt auf eine globale Mutex für alle `g_atomic_*` zurück. Funktioniert, kostet aber bei jedem Ref/Unref eines Puffers einen Mutex-Zyklus. **Nächster Schritt:** `gatomic.c` mit ldrex/strex + dmb (ARMv7) patchen |

### Was gebaut wird

`gstprobe` enthält die Elemente aus coreelements (queue, fakesink, filesrc, …), app (appsrc,
appsink), typefindfunctions, videotestsrc, videoconvert, audioconvert, audiotestsrc und
videoparsersbad (h264parse u. a.). Befehle:

- `gstprobe info`: Versionen und alle eingebauten Elemente.
- `gstprobe lat [n] [bytes]`: Framework-Latenz `appsrc ! queue ! appsink` pro Puffer
  (Standard 600 Puffer à 32 KiB, also etwa ein AA-H.264-Frame). Liefert min/avg/max in µs.
  Das ist der Aufschlag, den GStreamer selbst pro Frame kosten würde (Threadwechsel an der
  queue, Mutex-Atomics, Caps/Segment-Logik).
- `gstprobe launch "<pipeline>"`: beliebige Pipeline wie gst-launch.

## 4. Wo die AA-Latenz heute entsteht (gemessen)

Quelle: `profile.log` (aa-profile v4) der Fahrten 03.12. 22:33, 04.12. 07:53, 04.12. 22:09 und
05.12., zusammen 121 075 Frames. `lat` misst in `pipeline.c` (RC50+) von der Ankunft des
Video-Pakets im AA-Videosink (`t_in`, nach USB-Empfang, Entschlüsselung und GAL-Demux in
libautoreceiver) bis nach `screen_post_window`.

| Fahrt | Frames | dec Ø | dec max | lat Ø | lat max | ren Ø | B-Frames |
|---|---|---|---|---|---|---|---|
| 03.12. 22:33 | 3 281 | 6,7 ms | 11 ms | 6,9 ms | 11 ms | 0,14 ms | 0 |
| 04.12. 07:53 | 22 285 | 6,7 ms | 17 ms | 6,9 ms | 18 ms | 0,14 ms | 0 |
| 04.12. 22:09 | 30 298 | 6,7 ms | 8 ms | 6,9 ms | 14 ms | 0,13 ms | 0 |
| 05.12. | 65 211 | 6,7 ms | 23 ms | 6,9 ms | 24 ms | 0,14 ms | 0 |

Folgerungen:

- **Der Radio-Anteil ab Videosink ist 6,9 ms, davon 6,7 ms Hardware-Decode.** (Korrektur 08.12.: Die 6,7 ms enthalten geschätzt 3–4 ms feste `Task_sleep(2)`-Wartezeiten in mcp.bin, siehe [decoder-latenz-iva-hd.md](decoder-latenz-iva-hd.md).) Mit Zero-Copy
  (copy=4), vsync=0 und 3 Puffern bleibt für Kopie und Anzeige-Übergabe 0,2 ms. Hier ist mit
  keiner Software, auch nicht mit GStreamer, nennenswert etwas zu holen.
- **Keine B-Frames** (B=0 in allen Fahrten): Der Decoder muss nicht umsortieren, es gibt keine
  Reorder-Verzögerung.
- **credits=4 erzeugt keinen Rückstau**, solange das Radio pro Frame (6,9 ms) schneller ist als
  der Frame-Abstand (16,7 ms bei 60 fps). Der Puffer füllt sich nur, wenn Frames in Schüben
  kommen (Dongle-Ruckeln, siehe BACKLOG A „AA ruckelt“).
- **Nicht gemessen** ist alles vor `t_in`: Touch-Erfassung, Handy (Rendern + Encoder),
  Transport (Dongle-WLAN, aa-proxy, USB), TLS-Entschlüsselung und Demux in libautoreceiver,
  sowie nach dem Post die Scanout-Zeit des Panels.

## 5. Stellschrauben, nach erwarteter Wirkung

Gefühlte Latenz ist **Touch-zu-Bild**: Finger → Radio-Touch → AA-Eingabekanal → Handy rendert
und kodiert → Transport → Radio decodiert → Panel. Der Radio-Decode ist davon ein kleiner Teil.

1. **Transport (Dongle).** Ruckeln und Schübe kommen nachweislich vom aa-proxy-Dongle-Pfad;
   der Kabel-Gegentest vom 03.12. war deutlich flüssiger. Hebel: kabelgebunden als Referenz
   messen; am Dongle WLAN-Powersave aus, TCP_NODELAY auf den AA-Sockets, CPU-Takt fest
   (OPP950 läuft schon), MITM aus (seit 04.12.).
2. **Touch-Pfad.** Laut Befund vom 30.11. läuft der Touch für AA über die Java-HMI
   (`DSIAndroidAuto2.postTouchEvent`), also durch den J9-UI-Thread, der im VW-Menü als träge
   bekannt ist. Hebel: erst messen (Zeitstempel im HMI-Hook gegen Ankunft in AndroidAuto),
   dann ggf. Touch-Ereignisse direkt im AndroidAuto-Prozess abgreifen und ohne Umweg über die
   HMI an den Eingabekanal geben.
3. **Unbekannten Abschnitt vor `t_in` messen.** Zeitstempel am USB-Lesepunkt in
   libautoreceiver und vor/nach der TLS-Entschlüsselung (Profiler-Erweiterung im nächsten RC).
   Erst danach ist klar, ob TLS (libssl.so.2 auf A15 ohne Krypto-Beschleunigung) messbar beiträgt.
4. **Frühere Bestätigung (Ack) an das Handy.** Das Handy schickt den nächsten Frame erst, wenn
   ein Credit frei ist. Ack direkt nach Empfang statt nach dem Decode verschiebt nichts am Bild,
   kann aber das Handy früher zum nächsten Frame bringen (Befund-Liste vom 30.11.,
   zurückgestellt). Nur zusammen mit Punkt 3 bewerten.
5. **Panel.** vsync=0 ist aktiv; der Rest ist Scanout (bis eine Bildperiode). Nicht veränderbar
   ohne Display-Timing-Eingriff.
6. **GStreamer selbst.** Nutzen nur dort, wo wir eine eigene Pipeline brauchen: Messwerkzeug,
   eigene Audio-/Videowege, oder ein eigener AA-Empfänger statt der VW-Binary. Für Letzteren
   fehlen zwei Elemente, die wir selbst schreiben müssten: ein Decoder-Element auf der
   MCP-Schnittstelle (VP_Open/VP_Decode über EasyLink, siehe `v0.2-latency-audit.md`) und eine
   Senke für libscreen. Das ist viel Arbeit und bringt gegenüber den 6,9 ms keinen Gewinn.

## 6. Nächste Schritte

1. Testpaket-Baustein `gstprobe` (Schalter, Log `mods/log/gstprobe.log`) beim Paket-Thread
   vormerken; gebaut wird nur auf Daniels Anweisung.
2. GLib-Atomics für ARMv7 (ldrex/strex) patchen und `gstprobe lat` vorher/nachher vergleichen.
3. Profiler-Erweiterung für den Abschnitt vor `t_in` (USB, TLS, Demux) und Touch-Zeitstempel.
4. Kabel-Referenzfahrt mit jitter.log und profile.log.

## 7. Ergebnis am Radio und Entscheidung (10.12.2026)

- `gst.log` aus den Logs 10.12. 09:06 (SD-76, Probe seit SD-70): gstprobe läuft (GStreamer 1.16.3, 38 statisch
  eingebaute Elemente), Framework-Latenz `appsrc ! queue ! appsink` im Mittel 143–160 µs. Es gibt **kein Element für
  den Hardware-Decoder** (MCP/IVA-HD); ein eigenes Element wäre ein Nachbau des AA-Decoderpfads ohne Zeitgewinn
  (Radio-Anteil nach mcpfast v3 ≈ 3,4 ms). Auswertung: `docs/fahrten-auswertung/test-20261210-0906-auswertung.md` §3.3.
- **Daniel 10.12. (Karte): Probe aus dem SD-Paket entfernen.** Ab SD-77 kein `mods/bin/gst`, kein Schalter
  `GST_PROBE`, kein GEM-Eintrag (ACP main 5e71a33). Quelle `features/gstreamer-qnx` und Workflow
  `gst-qnx` bleiben, falls GStreamer später für etwas anderes gebraucht wird. Die Schritte in §6 sind damit
  zurückgestellt.

## 8. Nachtrag 10.12.2026 (geplanter Arbeitsbeginn): Atomics und Stand der Latenzhebel

- **Lock-freie GLib-Atomics gebaut** (ACP `features/gstreamer-qnx/stub/qnx_sync.S`, Lauf 48575216205 grün,
  gstprobe sha256 `892baf95…5ed811d`): 15 Funktionen `__sync_*_4` (fetch_and_op, op_and_fetch, val/bool CAS,
  lock_test_and_set, lock_release, synchronize) mit ldrex/strex und `dmb sy` davor und danach, als ARM-Code.
  Damit besteht der Link-Test von GLib (`lock-free atomic intrinsics... yes`), `G_ATOMIC_LOCK_FREE` ist gesetzt,
  und jedes `g_atomic_*` (Refcount jedes GstBuffer) läuft ohne die globale Mutex. Neuer Selbsttest
  `gstprobe atomic [n]`: zwei Threads je n Inkremente plus CAS-Zähler, prüft das Endergebnis und misst ns/Operation.
  **Am Radio nicht gelaufen**, weil die Probe seit SD-77 nicht mehr im Paket ist (Daniel 10.12.). Wirkung auf die
  gemessenen 143–160 µs pro Puffer daher unbelegt. Nur relevant, falls GStreamer später gebraucht wird.
- **Latenzhebel**: Die in §5/§6 genannten Punkte sind inzwischen von anderen Threads bearbeitet und gemessen:
  Touch-Pfad und ABT-Einstellungen in [touch-latenz-aa.md](touch-latenz-aa.md) (H1 verworfen), Transport und
  Abschnitt vor `t_in` in [latenz-gesamtkette.md](latenz-gesamtkette.md) (RC64 `plat=1`, M1: Rundlauf
  Radio ↔ Handy Median 6 ms, Tipp-Ende → erstes Bewegungsbild Median 189 ms, also im Handy), Decoder in
  [decoder-latenz-iva-hd.md](decoder-latenz-iva-hd.md) (mcpfast, ≈3,5 ms), Dongle in
  [dongle-latenz-ausreizen.md](dongle-latenz-ausreizen.md). Zusätzlich geprüft: `decoder_additional_depth` im
  VideoConfiguration ist schon 0 ([v0.2.2-flow-control-quality.md](v0.2.2-flow-control-quality.md)), also kein
  Hebel. Offen sind nur noch Messungen ohne Bau: M4 (Zeitlupe Ende zu Ende, Kabel gegen Dongle) und M5
  (Handy-Einstellungen, andere App als Maps).

## Quellen

- TI E2E, TDA4VM GStreamer QNX: https://e2e.ti.com/support/processors-group/processors/f/processors-forum/1359691/tda4vm-gstreamer-qnx
- gstreamer-embedded, Anfrage QNX-Port 01/2020: https://lists.freedesktop.org/archives/gstreamer-embedded/2020-January/001137.html
- GStreamer: Wechsel auf Meson ab 1.18: https://lists.freedesktop.org/archives/gstreamer-devel/2019-October/073113.html
