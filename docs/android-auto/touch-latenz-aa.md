# Touch-Latenz in Android Auto: Pfad, Budget, Hebel (Evaluierung 08.12.2026)

Firmware MST2_EU_VW_P0879D, HMI H29.319.115, AndroidAuto-OEM-Binary (P0879D), Dongle AAWireless CS317
mit aa-proxy-rs (Passthrough, 5 GHz, 1512 MHz/800 mV), Handy Pixel 8 Pro.
Auftrag Daniel 08.12.: „Als nächstes evaluierst du Touch-Latenz-Optimierung“. Reine Analyse,
**nichts gebaut** (Regel: Bau nur auf Daniels Anweisung).

Kennzeichnung: **belegt** = aus Binary/Bytecode/Log gelesen (Fundstelle steht dabei),
**Schätzung** = aus Architektur abgeleitet, am Gerät nicht gemessen.

Quellen:
- `MIBHMI.jar` aus `build-deps/hmi/MIBHMI.parts` (ACP, sha256 `fd630fee…`), mit `javap -c` gelesen.
- `EXTBIN_APPS.bin` aus `firmware/mib2/parts` (dieses Repo): `bin/SysServices`, `bin/AndroidAutoServices`, `bin/AndroidAuto`.
- AndroidAuto-Ghidra-Ausgabe `research/androidauto-oem/ghidra-output/decompiled.c`, Strings `04-strings.txt`.
- Logs `/mnt/project-files/logs/fahrt-20261204-0753/` (b1-event.txt, hmilat*) und `fahrt-20261205/` (boot.log, b*-mon.log).
- aa-proxy-rs Commit `35a266dd` (Pin im buildroot-Fork).

## 1. Ergebnis in Kürze

1. Der Touch für AA läuft auf dem Radio über **acht Übergaben** (Abschnitt 2). Drei davon sind
   Warteschlangen im J9-HMI mit Priorität 6 bis 8, eine davon ist der GUI-Thread des VW-HMI.
   Alle nativen AA-Threads laufen mit Priorität 16, das HMI darunter. Der unsichere Teil ist also das HMI.
2. Der Zeitstempel, den das Handy pro Touch bekommt, wird erst ganz am Ende gesetzt
   (`clock_gettime(CLOCK_MONOTONIC)` direkt vor `InputSource::reportTouch`, belegt 0x12b3d0/0x12ba38).
   Jede Verzögerung und jedes Zittern davor sieht das Handy nicht. Das verfälscht bei Wischgesten
   die Geschwindigkeit, aus der das Handy das Nachlaufen (Fling) berechnet.
3. Vom Radio aus nicht änderbar: Abtastung und Gestenerkennung im ABT-Touchcontroller, der Weg
   ABT → VIP → UART (HiSIP) → SysServices, und die Render/Encode-Zeit im Handy.
4. Änderbar ohne AP-Dateien: (a) ABT-Einstellungen zur Laufzeit über `DSIKeyPanel.setGenericSetting`
   (Drag-Schritt, Klickzeit, Mehrfachklick-Zeit, Gesten-Maske), (b) ein **Schnellweg**, der die
   HMI-Warteschlangen umgeht, als HMI-Erweiterung oder zusätzlich direkt in den RC-Blob,
   (c) Thread-Priorität des AA-Server-Threads im RC-Blob, (d) WMM-Priorität am Dongle.
5. Messen geht vollständig auf dem Radio, ohne Uhrenabgleich: Zeit zwischen `reportTouch` (DOWN)
   und dem nächsten eintreffenden Videobild = Rundlauf Dongle + Handy + Rückweg. Dazu ein
   HMI-Zeitstempel am frühesten Java-Punkt. Das alte Werkzeug `hmilat` taugt dafür nicht (Abschnitt 6).

## 2. Weg eines Fingertipps bis zum Handy (belegt)

| # | Station | Thread / Priorität | Beleg |
|---|---|---|---|
| 1 | ABT-Controller im Display tastet ab und klassifiziert (PRESS, DRAG, TAP, RELEASE, 2-Finger, RAW2) | ABT-Firmware | SysServices-Strings `ExecuteTSGesture2Event() - 1-Finger-Press/Drag/...` |
| 2 | VIP (V850) holt die Geste und schickt sie per HiSIP über UART an den AP | VIP-Firmware, `devc-seromap … 0x48020000 -opriority=26` | SysServices: `Hisip FID for HID-Command-Report from VIP detected!`, `HiSIP_Msg_Handler` |
| 3 | SysServices dekodiert (`Extract_Key_Information`, 7/8-Byte-Gestenformat mit `time`) und meldet per DSI `ATTR_GESTURE2` | SysServices | Strings `setNotification(): ATTR_GESTURE2 … GestureInfo.time` |
| 4 | J9: JDSI-Pool-Thread empfängt `DSIKeyPanelListener.updateGesture2(kbd=13, gesture, …, time)`; Listener-Interceptoren laufen hier | Pool thread, `JDSI_POOL_THREAD_PRIO=7` | runHMI-Argumente in b1-event.txt; Gerätebefund 30.11. „DSI-Aufrufe kommen auf Pool thread N“ (button-remapping.md) |
| 5 | Übergabe an den ASL-Thread: `TouchInputDeviceImpl$1.updateGesture2` → `TouchInputDeviceHandler.updateTouchInput` → `GestureEventDispatcherImpl.createAndSubmitTouchEvent` → `EventQueue.add` | ASL/HSM-Thread (HSM_Task 8) | javap |
| 6 | GUI-Thread des VW-HMI arbeitet die EventQueue ab, Zustandsmaschine `SmartPhoneIntegrationActivity` (Zustand `AndroidautoBridge`) baut ein GenericEvent `TOUCH_EVENT_GESTURE` (0x402C4022) mit posX/posY/Geste | UI/Main-Thread, `main.thread.prio=6` | `performInternalTransitionAction_SubIAndroidautoBridge00`, `ldc 1076641826` |
| 7 | ASL-Thread: `AndroidAutoTarget` → `ASLEventHandler.handleEvent` (case 1076641826) → `GestureHandler.handleTouchEventGesture` → `DSIAndroidAuto2.postTouchEvent(1, TouchEvent[], action, index)`; Dienstaufrufe dürfen nur vom ASL-Thread kommen (`DSIProxyTarget.handlerInvoke` wirft sonst `DSIProxyException`) | ASL-Thread | javap |
| 8 | JDSI → Prozess **AndroidAutoServices** (`SUAndroidAuto::postTouchEvent`) → `SAL_Send` → Prozess **AndroidAuto**, `Server::onMessage` Ereignis 0x1750 (`EV_AA_TOUCH_EVENT`) → `Server::processTouchEvent` (0x113104) → 0x119b60 → 0x11f964 → 0x12ba38: `t = clock_gettime(2)`, `InputSource::reportTouch(t, n, ids, xs, ys, action, index)` | AndroidAuto-Threads 10–16r, Render 21/22r | decompiled.c Zeilen 10007, 10993, 15254, 18334, 25253, 25431; Strings 0x684e8, 0x68d24 |
| 9 | libautoreceiver: Protobuf, TLS, AOAP-Bulk über USB an den Dongle | io-usb | – |
| 10 | Dongle: aa-proxy-rs reicht in Passthrough an den TCP-Socket zum Handy weiter (`set_nodelay(true)`, proxy.rs:590/640), WLAN 5 GHz | CS317 | aa-proxy-rs `35a266dd` |
| 11 | Handy: Eingabe → App zeichnet zum nächsten VSync → Compositor → virtuelles Display → H.264-Encoder → zurück über Dongle und USB → Radio-Decode 6,9 ms → Panel | Pixel 8 Pro | Radio-Anteil aus `gstreamer-qnx-portierung-latenz.md` |

Gesten-Abbildung im `GestureHandler` (belegt): PRESSED → `ACTION_DOWN` (0), DRAGGED → `ACTION_MOVE` (2),
RELEASED/CLICKED → `ACTION_UP` (1), PRESSED2 → DOWN + `POINTER_DOWN` (5, Index 1) + MOVE,
DRAGGED2/ZOOMED → MOVE mit zwei Zeigern um den Mittelpunkt (`calculateDistanceToMidPoint`,
120 px rechte Randleiste `ANDROID_AUTO_RIGHT_ICON_BAR_WIDTH`). Das DOWN geht also schon beim
Aufsetzen raus, nicht erst nach der Tap-Erkennung. Das UP hängt am TAP bzw. RELEASE des ABT.

DSI-Gestencodes (`org.dsi.ifc.keypanel.Constants`, belegt): 1 TAP, 2 DOUBLETAP, 3 RELEASE, 4 PRESS,
5 DRAG, 6 FLICK, 7 ROTATE, 8 PRESS2, 9 DRAG2, 10 FLICK2, 11 ZOOM, 12 RIGHTCLICK, 13 COORDINATES,
14 RAW2, 15 RAW2PLUS. Der letzte Parameter von `updateGesture2` ist die ABT-Zeit; das HMI
multipliziert sie mit `updateGesture2TimeScaleFactor=10` (runHMI-Argument), also vermutlich 10-ms-Einheiten.

Thread-Prioritäten AndroidAuto (belegt, `pidin` in fahrt-20261205/boot.log und b*-mon.log):
Thread 1 10r/12r RECEIVE, Thread 2 10r, Threads 3–20 16r, Render-Thread 21/22r.
Welcher Thread `Server::onMessage` ausführt, ist nicht belegt. Wenn es Thread 1 (10–12r) ist, wartet
jeder Touch hinter allen 16r-Threads des eigenen Prozesses.

## 3. Latenzbudget (Schätzung, bis zur Messung)

| Abschnitt | Schätzung | Begründung | änderbar? |
|---|---|---|---|
| 1 ABT abtasten + DOWN erkennen | 10–30 ms | übliche Abtastraten 60–120 Hz, 1–2 Abtastungen Entprellung | nur Einstellungen (Abschnitt 4, H1) |
| 2 VIP-Abfrage + HiSIP-UART | 2–10 ms | VIP-Zyklus, 115200 Baud ≈ 1 ms pro Meldung | nein (VIP-Flash tabu) |
| 3–4 SysServices → J9-Pool | 1–2 ms | eine DSI-Nachricht | nein |
| 5–7 drei HMI-Übergaben | 2–5 ms im Leerlauf, **10–50 ms und mehr** bei GC (46 MB Heap), Listen-Updates, Animationen | Prio 6–8 unter allem Nativen | **ja** (H2/H3) |
| 8 JDSI → AAS → SAL → AndroidAuto | 1–3 ms | zwei Prozesswechsel | ja (H3 umgeht ihn) |
| 9–10 USB + aa-proxy + WLAN | 2–8 ms | NODELAY schon an; WLAN teilt die Luft mit dem Video vom Handy | wenig (H5) |
| 11 Handy bis Bild im Encoder-Ausgang | 30–60 ms | VSync-Raster 16,7 ms, Zeichnen, Compositor, Encoder | nur indirekt |
| Rückweg + Radio-Decode + Scanout | 10–30 ms | 6,9 ms gemessen + Transport + bis eine Bildperiode | nein (Radio am Minimum) |

Summe Finger bis Bild grob 60–150 ms. Der Handy-Anteil ist vermutlich der größte Block, aber nicht
beeinflussbar. Der HMI-Anteil ist klein im Mittel, aber für die **Ausreißer** verantwortlich, die
man als „träge“ wahrnimmt. Dazu kommt das falsche Zeitstempeln (Punkt 1.2), das Wischen und
Nachlaufen ungleichmäßig macht.

## 4. Hebel, nach Nutzen pro Aufwand

### H0 Messen (Voraussetzung für alles andere)

Neues Werkzeug statt `hmilat`, zwei Teile, beide nur lesend, Schalter im GEM, Log auf SD:

- **HMI-Teil „touchlat“** (Komponente der HMI-Erweiterung):
  - `DSIProxy.addListenerInterceptor(DSIKeyPanelListener.class, …)` passiv (`before()` gibt `true`):
    pro `updateGesture2` Zeit `System.currentTimeMillis()`, Gestencode, x/y, ABT-Zeit.
  - `DSIProxy.addServiceInterceptor(DSIAndroidAuto2.class, …)` passiv: pro `postTouchEvent`
    Zeit und action. Die Differenz ist die Laufzeit durch die drei HMI-Warteschlangen (Schritte 5–7),
    beide Zeiten aus derselben Uhr.
  - Abstand der ABT-Zeiten gegen Abstand der Ankunftszeiten zeigt, wie viel Zittern vor dem HMI entsteht.
  - Rate der DRAG-Ereignisse pro Sekunde beim Wischen zeigt, ob der ABT zu grob meldet.
  - Einmal pro Start `DSIKeyPanel.requestGenericSetting(13, id)` für id 101–109 und die Antworten
    `genericSettingResponse` loggen (Klickzeit, Drag-Schritt, Flick-Schritt, Mehrfachklick-Schritt und -Zeit,
    Rotate, Rechtsklick-Dauer, Zoom, Gesten-Maske). Nur Lesen, keine Änderung.
- **RC-Teil** (nächste RC, laut Gedächtnis RC60): Ereignis im vorhandenen Profiler-Ring bei
  Eintritt 0x11f964 (Touch kommt aus dem Server) mit `CLOCK_MONOTONIC`, action und `getprio()`/tid
  des Threads; Markierung des ersten Videobilds (`t_in`) nach jedem DOWN und UP.
  Ergebnis: **Rundlauf Radio → Handy → Radio** pro Tipp, ohne Uhrenabgleich. Zusätzlich
  `CLOCK_REALTIME` in ms mitschreiben, damit die Zeilen grob zum HMI-Log passen.
- Gegenprobe ohne Dongle: dieselbe Messung einmal per USB-Kabel (Daniels Kabeltest vom 03.12.).
- Gesamt Finger → Bild nur extern: Zeitlupenvideo (240 fps) von Finger und Display mit einem
  zweiten Handy. Optional, die Radio-Messung reicht für den Vergleich vorher/nachher.

### H1 ABT-Einstellungen zur Laufzeit (klein, ohne Dateien)

`DSIKeyPanel.setGenericSetting(13, id, wert)` geht über SysServices per HiSIP an den ABT
(`HiSIP_Send_Property_msg: Send property key %x on HID`). Das HMI selbst setzt nur 109 (Maske 255
aus `abtMaskSetting`) und bei Bedarf 108 (Zoom). Kandidaten:

- 102 `TOUCHSCREEN_DRAGSTEP`: kleiner = mehr MOVE-Ereignisse und früherer Drag-Beginn = flüssigeres Wischen.
- 105 `TOUCHSCREEN_MCLICKTIME` und Maske 109: wenn DOUBLETAP aktiv ist, wartet der ABT nach einem Tipp
  womöglich auf einen zweiten, bevor er TAP meldet. Das verzögert das UP und damit jede Schaltfläche in AA.
  AA braucht keinen Doppeltipp vom ABT (das Handy erkennt Doppeltipps selbst).
- 101 `TOUCHSCREEN_CLICKTIME`.

Vorgehen: erst nur lesen (H0). Danach nur, solange AA im Vordergrund ist, ändern und beim Verlassen
den gelesenen Originalwert zurückschreiben. Die Werte liegen nach heutigem Wissen im RAM des ABT
(Schätzung: nach Neustart wieder Standard). Kein Flash, keine AP-Datei.
Risiko: Bedeutung der Bits in 109 unbekannt; falsche Werte können Gesten im VW-Menü stören.
Darum schaltbar und mit Rücksetzen.

**Verworfen 10.12.2026 (belegt aus dem Disassemblat von `SysServices`, EXTBIN_APPS `apps/bin/SysServices`,
sha256 c28c9e33…, .text ab 0x1029c8, nicht-PIC movw/movt):** H1 kann auf diesem Gerät nicht wirken, weil
SysServices die Schlüssel 101–108 für Tastatur 13 (`KBD_TOUCHSCREEN_FRONT`) gar nicht an den ABT weiterreicht.

- `requestGenericSetting` (0x10e3ec, r1 = Tastatur, r2 = Schlüssel): Schlüssel 109 wird sofort aus dem
  gemerkten Wert `[this+0x90]` beantwortet (Text 0x14dd98). Nur 115, 24, 114, 113 werden in einer
  `std::map` (`[this+0x10c]`, DSI-Ereignis → gemerkter Property-Wert, Text „Event %x Property value“
  0x14dde4) nachgeschlagen. Jeder andere Schlüssel landet bei 0x10e608 „Unexpected GenericSetting Request:
  ID = KBD_TOUCHSCREEN_FRONT, Key = %d“ (0x14de34) **ohne Antwort**. Das erklärt, warum aatouch in allen
  Logs nur `A 109=255` sieht und nie eine Zeile für 101–108 (zuletzt 8× „no ABT answer for 102/105“ im
  Log vom 10.12. 09:06).
- `setGenericSetting` (0x10bf64, r1 = Tastatur, r2 = Schlüssel, r3 = Wert): 109 baut eine feste
  14-Byte-HiSIP-Meldung (`02 01 10 14 e2 02 <wert> 00…`, Kanal 7, Meldung 0x175, Text „Init
  TS-GestureControlBits“ 0x14d130). 115, 24, 114, 113 und 34 werden über die Map `[this+0x118]`
  (DSI-Schlüssel → HID-Property-Schlüssel) per `HiSIP_Send_Property_msg` (0x10bc30) geschickt, 113/114 vorher
  durch 10 geteilt. Jeder andere Schlüssel: Warnung „Unexpected … Key = %d“ (0x14d21c) und danach nur das
  Echo `updateGenericSetting(13, schlüssel, wert)` an den Aufrufer (`[this+0x1c]`, vtable +0x18), **keine
  Meldung an den ABT**. Auch blindes Schreiben ohne vorheriges Lesen erreicht den Touchcontroller also nicht.
- Die durchgereichten Schlüssel sind Handschrifterkennung (113 STROKE_TIMER, 114 START_TIMER,
  115 CHARACTER_MAXIMUM_NUMBER, 24 CONFIDENCE_THRESHOLD, 34 ACCUMULATION_TIME), kein Hebel für Tipp- oder
  Wisch-Latenz. Die Konstanten 101–108 stehen zwar in der DSI-Schnittstelle (MIBHMI.jar), sind in der
  Delphi-SysServices aber nicht umgesetzt; es gibt weder eine andere Funktions-ID noch ein Get-All dafür.
- Folge: aatouch-Standard `abt=0` (ACP), Messung G/P/S bleibt. Ein Weg am SysServices vorbei (eigene
  HiSIP-Meldung an den VIP) wäre nötig und lohnt nicht: der Radio-Anteil liegt gemessen bei 2–4 ms, und die
  Abtastung 20 ms beim Wischen ist die Meldungsrate des ABT, die keiner der DSI-Schlüssel steuert (unbelegt,
  ob ein HID-Property sie steuert).

### H2 Java-Schnellweg in der HMI-Erweiterung (mittel)

Der Listener-Interceptor sieht die Geste schon auf dem Pool-Thread (Schritt 4). Von dort aus:
ein Ereignis direkt an den ASL-Thread, der sofort `postTouchEvent` aufruft (gleiche Abbildung wie
`GestureHandler`). Den OEM-Aufruf aus Schritt 7 verwirft ein Service-Interceptor
(`before()` gibt `false`, belegt in `Utils.before`), solange der Schnellweg aktiv ist.
Das VW-HMI bekommt die Geste weiter (Bildschirm wecken, Popups), nur die Weitergabe an AA ist ersetzt.
Gewinn: der Umweg über den GUI-Thread (Prio 6) und die zweite ASL-Runde fallen weg.
Offene Punkte: AA-Vordergrund sicher erkennen (Canvas, keine Popups, kein Rückfahrbild), Koordinaten
wie `GestureHandler` (Canvas-Größe, Skalierung `scaleX/scaleY`), Zustände actionDown/pointerDown.

### H3 Nativer Schnellweg in den RC-Blob (größter Gewinn, mehr Aufwand)

Wie H2, aber der Pool-Thread schickt die Geste als kleines Datagramm (lokal, z. B. UDP 127.0.0.1)
an einen eigenen Thread im AndroidAuto-Prozess, der `InputSource::reportTouch` selbst aufruft.
Dabei kann er als Zeitstempel die **ABT-Zeit** (umgerechnet auf CLOCK_MONOTONIC) einsetzen.
Gewinn: ASL-Thread, GUI-Thread, JDSI, AndroidAutoServices und SAL fallen alle weg, und das Handy
bekommt echte Zeitstempel (gleichmäßigeres Nachlaufen). Den OEM-Weg verwirft der Service-Interceptor.
Regeln aus der RC-Linie gelten: `report*` aus eigenem Thread nur mit Teardown-Gate, Threads in
`pipeline_flush/uninit` stilllegen, keine globalen Variablen im Blob.

### H4 Priorität des AA-Server-Threads (klein, nur falls H0 es zeigt)

Wenn der Thread, der 0x11f964 ausführt, 10–12r hat, ihn im RC auf 16r heben (wie die übrigen AA-Threads).
PrioWatchdog überwacht Stufen, die blockiert sind; ein einzelner Thread von 10 auf 16 ist unkritisch,
trotzdem schaltbar bauen.

### H5 Dongle: WMM-Klasse für die Richtung Radio → Handy (klein)

**Gestrichen 08.12.:** wirkungslos, weil aa-proxy-rs `35a266dd` schon `SO_PRIORITY 5` (AC_VI) setzt, dhd
DSCP nur bei Priorität 0 auswertet und `IP_TOS` 0xB8 unter Linux `sk_priority` auf 4 setzt (weiter AC_VI).
Begründung: [`aa-proxy-fork-evaluierung.md`](aa-proxy-fork-evaluierung.md) Abschnitt 3.4.
Ursprünglicher Plan: Zusätzlich `IP_TOS` 0xB8 (EF → WMM AC_VO) auf dem Socket zum Handy
setzen. Der Touch und die Steuerdaten bekommen dann am Access Point Vorrang, wenn die Luft mit dem
Video vom Handy belegt ist. Patch im buildroot-Fork neben `plain_link`. Wirkung nur bei Funkkonkurrenz,
daher erst nach H0 (Kabel gegen Dongle) entscheiden.

### H6 Eigene HMI-Last bei AA im Vordergrund (klein)

Unsere HMI-Komponenten laufen in derselben JVM: `aacar-rvc` alle 40 ms (MIN_PRIORITY+1, nur bei
`rvcOn()`), aanav/aaradio/aaapp alle 250 ms, passive Interceptoren auf hochfrequenten
Fahrzeugdaten. Einzeln leicht, aber jede Zuteilung kann GC auslösen. Bei AA im Vordergrund nur
das Nötige laufen lassen. Erst nach H0 bewerten.

### Nicht machbar / verworfen

- ABT-Abtastrate, Gestenerkennung, VIP-Abfrage: Firmware fremder Steuergeräte, Flashen tabu.
- J9-Optionen (Heap, JIT, Thread-Prioritäten der VM) stehen in `runHMI.sh` (AP-geschützt).
- SysServices umgehen und die HiSIP-Meldungen selbst lesen: der VIP-Kanal hat einen Leser, und
  SysServices ist eine OEM-Binary aus /extbin, die wir nicht ersetzen.
- RAW2-Modus (Maske 109 = 1, `TouchScreenFeatureSetter.activateRawGestures`) liefert Rohkoordinaten
  ohne Klassifizierung. Für AA reizvoll, aber das VW-HMI verliert dann alle Gesten, und das Format
  der RAW2-Meldungen ist ungeprüft. Erst nach H0/H1 und nur mit Rückschaltung beim Verlassen von AA.

## 5. Empfohlene Reihenfolge

1. H0 bauen lassen (HMI-Teil + RC60-Ereignisse), eine Fahrt bzw. 5 Minuten Tippen und Wischen im Stand,
   einmal Dongle, einmal Kabel.
2. Aus den Zahlen entscheiden: großer HMI-Anteil oder Ausreißer → H2, danach H3.
   Langsame UP-Meldung (TAP spät) → H1 (Mehrfachklick aus). Wenige DRAG pro Sekunde → H1 (Drag-Schritt).
   Server-Thread 10–12r → H4. Kabel deutlich besser → H5.
3. Jede Stufe einzeln schaltbar ins gesamttest (Standard an), Vergleich über dasselbe Log.

## 6. Befund zum alten Werkzeug hmilat

`hmilat` (für das VW-Menü gebaut) hat in keiner Fahrt Messwerte geliefert. Neu belegt aus
`fahrt-20261204-0753/hmilat-live.txt`: Die Vorbereitung macht pro Prozess einen `pidin`-Schnappschuss,
jeder dauert etwa 16 s (08:43:34 j9, 08:43:50 SysServices, … 08:45:10 PrioWatchdog), danach bricht
das Log ab. Die eigentliche Messung beginnt nie. Für AA misst es ohnehin nur Prozesslast im
Sekundenraster, keine Millisekunden pro Touch. Empfehlung: hmilat nicht weiter reparieren, durch
H0 ersetzen; der Schalter HMI_LAT bleibt aus.

## 7. Umsetzung H0 + H1 (gebaut 08.12., Daniels Wahl „Gleich H1 mitnehmen“)

Gebaut, Host-/Emulator-geprüft, **nicht am Radio**. Quellen im Repo DelphiMIB2_AppConnectPlus (Branch
`touch-messung`, danach main): `features/aa-hmi-ext/src/aatouch/`, `features/aa-rc/rc60-aa7e/`, GEM-Seite in
`sd-karte/mods/bin/menu/menu.sh`. Im SD-Paket erst nach Daniels Bauauftrag (beim Paket-Thread vorgemerkt).

**HMI-Komponente `aatouch`** (Name statt „touchlat“, weil alle Komponenten `aa*` heißen und `package.py` nur
diese Pakete zulässt):
- Passive Interceptoren wie in H0 geplant: `updateGesture2` (Zeit aus Argument 8 = ABT-Zeit, belegt aus dem
  Bytecode von `TouchInputDeviceImpl$1`; vorher fälschlich Argument 9 angenommen) und
  `DSIAndroidAuto2.postTouchEvent` (erkannt an 4 Argumenten mit `TouchEvent[]` an Stelle 1).
- Zuordnung P → G: nächstgelegene noch offene Geste (|dx|+|dy| ≤ 3) innerhalb 1,5 s, bei Gleichstand die ältere.
  Erste Fassung nahm die erste passende und ordnete beim Wischen den Nachbarpunkt zu (Host-Test rot) → korrigiert.
- Log `mods/log/aatouch.log`: `G`, `P` (q/ql), `A` (gelesene ABT-Werte 101–115), `W`/`R` (Schreiben/Rücksetzen),
  `F` (AA vorne ja/nein), `S` alle 10 s (q Mittel/p90/max, nomatch, drag_hz_max, jit). Ring 1024 Ereignisse,
  Schreiben alle 2 s, Deckel 2 MB.
- H1: nur solange AA vorne ist (`AndroidAutoTarget`: Gerät verbunden und `getVideoFocusState()==1`), 102 und
  105 auf 50 % des gelesenen Werts (mind. 1), 101 unverändert; beim Verlassen die gelesenen Werte zurück.
  Geschrieben wird nur eine ID, die beim Lesen geantwortet hat. Einstellungen `mods/config/aatouch.cfg`.
- Host-Test mit den echten OEM-Klassen aus MIBHMI.jar: 25 Prüfungen grün.

**RC60-AA7E `tlat=1`** (statt Ereignis bei 0x11f964 im Profiler-Ring, weil der vorhandene reportTouch-GOT-Hook
`six_touch` schon genau den Übergabepunkt an die Lib trifft und keine neue Aufrufstelle braucht):
- `T <us> a n x y mv tid` beim Aufruf von `InputSource::reportTouch` (DOWN/UP/POINTER, erste MOVE nach DOWN),
  `V <us> rt gap len` für das erste Videobild danach am Decoder-Eingang (`pipeline_decode`), `S` alle 10 s mit
  n/Summe/Maximum/miss. Übergabe zwischen Lib-Thread und Decode-Thread über ein Wort (atomarer Tausch).
- `gap` ≈ `rt` → das Bild ist sehr wahrscheinlich die Antwort auf den Touch; kleines `gap` → Strom lief ohnehin,
  `rt` ist Obergrenze. `getprio()` wurde weggelassen (keine PLT-Adresse geprüft, Code-Platz: aa.bin 81912 von
  81920 B; nächste RC muss die Grenze 0x14000 anheben).
- Emulator `emu_rc60.py` 17 Prüfungen, alle älteren Emulatortests (RC26..RC59) mit RC60 grün.

**Nebenbefund:** `mods/config/aa.cfg` war vor RC60 schon 16017 B groß, die Lesegrenze im Blob ist 16384 B
(`CFG_HEAP_SIZE`); Schlüssel hinter der Grenze würden still ignoriert. Mit `tlat` jetzt 16165 B. Nächste
Erweiterungen müssen Kommentare kürzen oder die Grenze anheben.

**Messablauf am Radio:** 1–2 Minuten im Stand mit AA vorne tippen und wischen, einmal `abt=0`, einmal `abt=1`
(GEM „AA Touch“), dann `aatouch.log` + `tlat.log` auswerten. Danach Entscheidung H2/H3/H4/H5 nach §5.
