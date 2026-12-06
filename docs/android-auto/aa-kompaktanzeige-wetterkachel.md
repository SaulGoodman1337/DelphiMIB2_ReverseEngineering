# Kompaktanzeige über der AA-Wetterkachel (aakompakt)

Stand 03.12.2026, 22:10 MEZ. Thread „Kompaktanzeige über AA-Wetterkachel bauen“. Code:
DelphiMIB2_AppConnectPlus, Branch `claude/project-thread-myoaqe`, `features/aakompakt` (Commit f99a29e).
Paket: `/mnt/project-files/aakompakt/aakompakt-addon.zip`. Status: **gebaut, Host-Tests grün, am Radio ungetestet.**

## 1. Ziel und Ausgangslage

Daniel (03.12.): AA geteilt anzeigen, oben Navi, unten links eine Kompaktanzeige mit Fahrzeugwerten, unten
rechts Spotify. In Coolwalk kann eine Handy-App keine der kleinen Kacheln belegen (die Kachelplätze vergibt
Android Auto selbst an Medien, Navi-Vorschau, Wetter, Vorschläge). Deshalb zeichnet das **Radio** über die
Wetterkachel: ein eigenes natives screen-Fenster liegt an deren Stelle über dem AA-Bild.

Die Java-HMI kann das nicht: das AA-Video ist ein natives screen-Fenster des Prozesses AndroidAuto, die HMI
zeichnet in ihre eigenen Fenster (Hinweis HMI-Thread). Es bleibt ein nativer libscreen-Client wie rvcdyn.

## 2. Befunde aus der Firmware (P0879D)

### 2.1 Ebenen der Anzeige (`extbin/apps/usr/lib/graphics/jacinto6/graphics.conf`)

```
# gfx    (Pipeline = 4 ZOrder = 3)
# video1 (Pipeline = 1 ZOrder = 2)
# video2 (Pipeline = 2 ZOrder = 1)
# video3 (Pipeline = 3 ZOrder = 0)
gfx = 2, video1 = 2, video2 = 2, video3 = 2       (alle auf Display 2 = LCD1/LVDS)
begin display 2: formats rgba8888 rgbx8888 nv12, 800 x 480 @ 60
begin class framebuffer: display 2, pipeline 4, format rgba8888
```

Die DSS des Jacinto 6 mischt in Hardware: die gfx-Ebene (Pipeline 4) liegt **über** allen drei Video-Ebenen.
Ein Fenster ohne eigene Pipeline landet in der Klasse framebuffer = Pipeline 4 und wird dort vom
Compositor (pvr2d) zusammengesetzt.

### 2.2 Das OEM-AA-Fenster (Ghidra, `research/androidauto-oem/ghidra-output/decompiled.c`)

`FUN_0011ca74` legt das Fenster an: `screen_create_context(…,0)`, `screen_create_window`, ID_STRING (0x14),
Anzeige über `DISPLAY_COUNT` 0x3b / `DISPLAYS` 0x3c / `ID` 0x57, VISIBLE 0x33, ZORDER 0x36 (nur 0..255),
Hintergrund 0x5d = 0xff000000, USAGE 0x30 = 0x40c, FORMAT 0x0e = 0x0c (**NV12**), 8 = 3 oder 4, PIPELINE
0x11 aus einer Variablen (Konfiguration), BUFFER_SIZE, 2 Puffer.

Ein- und Ausblenden steuert die HMI über DSI: `FUN_00112e18(this, char visible, int zorder)` ruft
`FUN_0011d678(zorder)` (setzt 0x36) und `FUN_0011d590(visible)` (setzt 0x33, `screen_flush_context`) und
benachrichtigt danach die Listener. Das ist genau das Signal „AA-Bild liegt auf dem Display“.

Folgerung: Liegt das AA-Fenster auf einer Video-Pipeline, ist unser RGBA-Fenster in gfx sicher darüber.
Liegt es in gfx, entscheidet die Z-Order; wir nehmen 255 (Höchstwert, den auch die OEM zulässt).
rvcdyn Stufe 1 (Test 03.12.) hat bestätigt, dass ein iv-Fenster mit z=255 über der Rückfahrkamera sichtbar ist.

### 2.3 libscreen.so.1 exportiert (Auszug)

`screen_create_window_group`, `screen_join_window_group`, `screen_create_window_type`,
`screen_read_display`, `screen_read_window`, `screen_create_pixmap(_buffer)` sind vorhanden. Damit sind zwei
spätere Wege offen: (a) Bildschirmfoto der Komposition, (b) unser Fenster als Kind in eine Fenstergruppe des
AA-Fensters hängen (dann folgt es Sichtbarkeit und Lage automatisch; braucht `screen_create_window_group` im
AndroidAuto-Prozess).

### 2.4 Kontext-Flags

sloginfo zeigt „screen: process … connecting with flags 0x9“: ein OEM-Prozess (HMI) ist Window-Manager
(0x1) und Display-Manager (0x8). aakompakt nimmt deshalb **nie** einen Window-Manager-Kontext. Das
Bildschirmfoto versucht zuerst einen normalen Kontext, nur bei Fehler einen eigenen kurzlebigen Kontext mit
Flag 8, und nur auf GEM-Anforderung.

## 3. Sichtbarkeitssignal aa_vis (RC48-AA6S)

Beim RC-Thread angefragt und dort als RC48-AA6S gebaut (Branch `claude/project-thread-xrcoa7`, Commit
cd1a56d, PR #81, `release/rc48-aa6s/vis.c`). Datei `/ramdisk/sdmods/aa_vis`:

```
vis=<0|1>
z=<zorder>
t_ms=<monotonic ms>
```

vis=1 heißt: die HMI zeigt das AA-Fenster (Hooks an den Aufrufen in `FUN_00112e18`) **und** seit dem
letzten Dekoder-Abbau wurde ein Bild dekodiert. Geschrieben bei jedem Handler-Aufruf, beim ersten Bild,
bei `pipeline_uninit` (vis=0) und beim GalReceiver-Start (vis=0). AndroidAuto importiert kein `rename()`,
deshalb O_TRUNC plus ein einziges write() unter 64 Byte: aakompakt verwirft einen Lesestand ohne
`t_ms`-Zeile und behält den alten Zustand. t_ms ist kein Herzschlag, es wird nicht auf Alter geprüft.
Ohne Datei (AndroidAuto vor RC48) bleibt die Anzeige aus, außer im GEM-Test.

## 4. Aufbau aakompakt

| Teil | Inhalt |
|---|---|
| Fenster | RGBA8888, USAGE WRITE|NATIVE, ZORDER 255, Pipeline Standard, SENSITIVITY 2 (NEVER: Berührungen gehen an AA), 2 Puffer, unsichtbar angelegt |
| Zeichnen | Karte mit abgerundeten, kantengeglätteten Ecken (Farbe #202124 wie AA-Karten), 2x2 Felder: Beschriftung klein grau, Wert groß weiß, Einheit klein. Schrift Inter (SIL OFL 1.1) als 8-Bit-Alpha-Glyphen in `src/font.h` (normal 12–24 px, halbfett 16–48 px). Wertgröße passt sich der Zellbreite an |
| Schleife | alle 100 ms aa_vis und force prüfen; Werte alle 500 ms nur während sichtbar lesen; gezeichnet (Doppelpuffer, `screen_post_window`) nur bei Änderung; cfg alle 500 ms auf Änderung prüfen (mtime oder `/ramdisk/aakompakt/reload`), Fenster dann neu anlegen |
| Werte | `/ramdisk/sdmods/aaapp/values.txt`, Schlüssel `v.<name>` (oil, gbx, volt, out, cons, range, tank, brake, rpm, …), „--“ = fehlt; Rückfall aa_car (temp_c10, range_km, rpm) |
| Bildschirmfoto | screen_read_display in ein RGBA-Pixmap 800x480, BMP nach `mods/log/aakompakt-bild-N.bmp`, eigenes Fenster währenddessen kurz aus; Log zählt nicht schwarze Stichproben (fast schwarz = AA auf Video-Pipeline, nicht in der Komposition) |
| Rückfall | `mode=1`: BMP nach /ramdisk, Anzeige mit einer Kopie des OEM-Bildbetrachters iv (`aakview`, Weg aus rvcdyn Stufe 1). Automatisch, wenn libscreen nicht ladbar ist oder das Fenster scheitert |
| Logs | `mods/log/aakompakt.log` (nur Zustandswechsel, keine Zeile pro Bild) |

Vorschau (Host-Render): ![Karte](img/aakompakt-vorschau.png) ![Rahmen](img/aakompakt-rahmen.png)

## 5. Lage der Kachel

Die Kachelposition hängt vom Coolwalk-Layout ab (Auflösung, DPI, Handy). Belastbare Koordinaten für
800x480 gibt es öffentlich nicht. Stufe 1 setzt deshalb auf einstellbare Lage:
Vorlagen `ul` (x 88, y 300, w 340, h 168, Standard, Schätzung „unten links“), `ur`, `ro`, `ru`, dazu
10-px-Schritte und Größe im GEM. „Rahmen + Koordinaten“ zeigt die eingestellte Fläche rot umrandet mit
den Zahlen; jede GEM-Änderung wirkt sofort. „Bildschirmfoto in 10 s“ liefert, falls AA in der Komposition
liegt, das echte Layout zum exakten Ausmessen.

## 6. Bekannte Grenzen und Stufe 2

1. Wechselt Coolwalk das Layout (Vollbild-Karte, App-Liste, Tastatur, Anruf), deckt Stufe 1 trotzdem die
   eingestellte Fläche ab, solange AA sichtbar ist. Abhilfe Stufe 2: Kachel automatisch erkennen,
   entweder aus dem Bildschirmfoto (wenn AA in gfx liegt) oder im AndroidAuto-Blob über wenige Pixelproben
   am dekodierten Bild (der Blob hat die Puffer im Kopierpfad), Ergebnis als Feld in aa_vis.
2. Ob SENSITIVITY 2 auf 6.5 wirklich NEVER bedeutet, zeigt das Log (rc). Sonst schluckt die Karte Berührungen
   auf der Kachelfläche (harmlos: das ist die Wetterkachel).
3. Nicht am Radio getestet. Erster Test: GEM „Anzeige 60 s zeigen“, zu AA wechseln.

## 7. AP-Schutz

Schreibt nur `/ramdisk/aakompakt`, `mods/config/aakompakt.cfg`, `mods/log/aakompakt*`. Kein Pfad der
Schutzliste (`docs/p0-ap-protection-audit.md`), keine OEM-Datei, keine Änderung an AndroidAuto selbst
(aa_vis kommt aus dem RC-Blob des RC-Threads).

## 8. Tests (Host)

- `test/native_test.sh`: Hauptschleife gegen libscreen-Attrappe: unsichtbar angelegt, SENSITIVITY/ZORDER,
  kein Bild ohne aa_vis, halber aa_vis-Stand verworfen (beim Einblenden und während sichtbar), Bild bei
  vis=1, kein Neuzeichnen ohne Änderung, Werteänderung, Ausblenden, force/cal, Bildschirmfoto als BMP
  (Größe geprüft), cfg live nachgeladen mit neuem Fenster, sauberes Ende. OK.
- `test/host_test.sh`: Skript: set/get mit Prüfung, reload-Datei, Vorlagen, Verschieben/Größe mit
  Randbegrenzung, Feldsätze mit UTF-8 und „;“/„|“ im Wert, Kommentare bleiben, show/cal/stop/foto/status. OK.
- QNX-Bau: `ntoarmv7-gcc -marm -O2`, 265716 B, nur `libc.so.3`, sha256 `93630dcb…5ae65b52`.

## 9. Erster Radiotest 03.12.2026 (gesamttest mit RC48-AA6S) und Korrekturen

Logs: `/mnt/project-files/logs/daniel-20261203-2233/` (aakompakt.log, b2-slog.log, aa6.log).

1. **Fenster angelegt, aber nie sichtbar.** aakompakt.log: Fenster 340x168+88+300 ohne Fehler, GEM-Test
   07:01:27–07:02:27 mit 21 Bildern. b2-slog.log zeigt bei jedem Ein-/Ausblenden
   `screen: win_perm: unauthorized window request from pid <aakompakt>` und
   `unauthorized set property on win-3 pname 51` (VISIBLE) bzw. `pname 54` (ZORDER), dasselbe für rvcdyn.
   screen-cda lässt VISIBLE und ZORDER nur den Window-Manager setzen (HMI, Kontext-Flags 0x9).
   Korrektur (ACP 492abd6): kein VISIBLE/ZORDER mehr; das Fenster wird angelegt, solange die Kachel
   sichtbar sein soll, und sonst zerstört (beim Start einmal als Probe).
2. **Ebene über den Namen.** Befund des Rückfahrlinien-Threads (ACP b2dyn7 97916d9): screen-cda ordnet
   Fenster nach `SCREEN_PROPERTY_ID_STRING` einer Ebene zu. OEM iv setzt bei `-z=255` den Namen
   `<wname>_TOPMOST` (Standard `DPY_PUBLIC_SPLASHSCREEN_TOPMOST`) und keine Z-Order. Ein eigener Name lag
   unter dem Bild. Korrektur (ACP 6b39342): `win_name=DPY_PUBLIC_SPLASHSCREEN_TOPMOST`, `zorder=-1`.
3. **aa_vis blieb 0.** Die HMI ruft `FUN_00112e18` im Betrieb nie (aa6.log: zwölf Fokuswechsel, aa_vis
   unverändert). RC49-AA6T (PR #81, 5d47ca4) nimmt stattdessen den Videofokus (VideoFocusNotification
   0x8008 ans Handy, mode 1 = projiziert, Zeilen „F mode=“ in aa6.log): vis=1 = Fokus projiziert und
   Bild seit dem letzten Dekoder-Abbau dekodiert. Jede Änderung als Zeile „V vis= focus= video= z= why=“
   in aa6.log. aakompakt loggt ab ACP 28c4a65 jeden Schreibvorgang der Datei.

Paket nach den Korrekturen: `aakompakt-addon.zip` sha256 `0fd0bb19…`, Binary `00d9f899…`.

## 10. Entscheidung 03.12.2026 22:52: Overlay standardmäßig aus

Daniel nach dem Test mit gesamttest 00894ac1: Das Overlay liegt sichtbar über allem und ist nicht, was er
will. Wunsch: Wetter-Widget weg und die Kompaktanzeige nativ in AA. aakompakt ist ab ACP 323327e
standardmäßig aus (`enable=0`, GEM „Dienst aus (Standard)“), bleibt aber im Paket schaltbar.

Einschätzung nativer Wege:
- **Radio/Protokoll:** Coolwalk wird komplett auf dem Handy gerendert, das Radio bekommt fertiges H.264.
  Das AA-Protokoll hat keine Nachricht, mit der die Head Unit Karten der Startansicht wählt oder entfernt
  (UpdateUiConfig 0x8009 regelt nur Ränder/Insets/Thema). Vom Radio aus nicht machbar.
- **Car App Library:** Für Drittanbieter gibt es keine Coolwalk-Karte außer Medien- und Navigationskarte;
  die Wetterkarte gehört zu Google. Tarnung als Navi- oder Medien-App würde Maps bzw. Spotify verdrängen.
- **AA-Widgets (angekündigt Google I/O, Mai 2026):** Handy-Widgets sollen in einem eigenen Widget-Bereich
  von AA erscheinen, „ohne oder mit wenig Entwicklerarbeit“. Ob das in Daniels AA-Version schon da ist,
  ist nicht bestätigt. Weg dafür: ein normales Android-Startbildschirm-Widget in AppConnect+ mit den
  Fahrzeugwerten (die App hat sie schon über den Tunnel). Das ersetzt nicht die Wetterkachel, wäre aber nativ.

## 11. Verworfen 03.12.2026 22:55

Daniel: „Kannst du komplett ausbauen. Das ist so in der Form Quatsch.“ aakompakt wird aus dem gesamttest
entfernt (Binary, cfg, boot.sh-Zeile, GEM-Seiten; über den SD-Paket-Thread). Der Code bleibt nur als
Nachweis auf dem ACP-Branch `claude/project-thread-myoaqe` (PR #4 ungemergt geschlossen, weil das
öffentliche Repo nur enthält, was das SD-Image baut). Wiederverwendbar sind die Befunde in Abschnitt 2 und 9
(Fensterebene über den Namen `*_TOPMOST`, VISIBLE/ZORDER nur durch den Window-Manager, aa_vis über den
Videofokus in RC49-AA6T).

Möglicher späterer Weg: ein Startbildschirm-Widget in AppConnect+ für den angekündigten AA-Widget-Bereich
(Abschnitt 10), falls Google die Widgets in Daniels AA-Version freischaltet.
