# AA-Tastatur zu schmal bei dpi 110: Ursache und Lösung (05.12.2026)

Thread „AA-Tastatur und Skalierung verbessern“. Daniel nutzt `dpi=110`, weil AA mit der Radio-Dichte 160
zu groß wirkt. Dabei ist die Tastatur schmal und schlecht zu treffen (Foto 05.12.2026 16:41: Tasten nur
etwa im mittleren 60-65 % der Breite, links und rechts leere Fläche). Vorgänger-Befund:
[`aa-keyboard-size.md`](https://github.com/SaulGoodman1337/Mib2DelphiAppconnect60fpsmod/blob/claude/project-thread-brde42/docs/aa-keyboard-size.md)
(30.11., „kein radio-seitiges Feld nur für die Tastatur“). Der bleibt richtig, hat aber die eigentliche
Ursache nicht gefunden.

## 1. Ursache: Gboard schaltet auf das Tablet-Layout

Die AA-Tastatur ist Gboard auf dem Handy. Sie läuft auf dem virtuellen AA-Display, das das Handy aus
unserer VideoConfiguration baut (800x480 px, Dichte = `dpi`). Android rechnet daraus die Größe in dp:

    Breite_dp = 800 * 160 / dpi        Höhe_dp = 480 * 160 / dpi      (smallest width sw = Höhe_dp)

Android-Apps, auch Gboard, wählen ab **sw >= 600 dp** ihre Tablet-Ressourcen (Standard-Qualifier `sw600dp`).
Bei dpi 110 ist sw = 698 dp, also „Tablet“. Das Foto zeigt genau das Gboard-Tablet-Layout:

- eigene Taste „Tastatur ausblenden“ unten links (gibt es nur im Tablet-Layout),
- eigene Tasten `!` und `?` rechts neben `m`,
- Zahlenreihe, Globus/Löschen/Suche als eigene rechte Spalte,
- Tastenblock zentriert mit begrenzter Breite, Rest der Tastaturfläche leer.

Das Tablet-Layout ist für große, physisch breite Bildschirme gedacht und begrenzt deshalb die Breite des
Tastenblocks. Auf unserem 800 px breiten Panel bleiben dadurch nur ca. 500 px für die Tasten. Je kleiner
`dpi`, desto mehr dp hat der Bildschirm, desto kleiner und relativ schmaler wird der Tastenblock.

## 2. Warum „höher auflösen“ das nicht löst

- **Layout hängt nur an dp, nicht an Pixeln.** 1200x720 mit dpi 165 ergibt dieselben 1164x698 dp wie
  800x480 mit dpi 110: gleiche Anordnung, gleiche Tastaturbreite, nur schärfer. Mehr Auflösung ändert
  an der Tastatur nichts.
- **Hardware:** Das Panel ist nativ 800x480 ohne Scaler (Gerätetest 30.11., ABT zeigt von 720p nur den
  Ausschnitt oben links). Der MCP-Decoder wird beim Booten fest mit 1024x480 aus dem IFS gestartet
  (`mcp.bin -dw 1024 -dh 480`, Block bei phys. 0x85ffffe0, nur einmal gelesen). 720p bräuchte einen
  Decoder-Neustart oder Software-Decodierung plus Herunterskalieren auf 800x480 bei 60 fps. Das schafft der
  A15 nicht neben dem Rest, und es brächte nur Schärfe. Siehe `mcp-decoder-limit`, `display-panel`, PR #68.
- **„Kleinere dpi fürs ganze Radio“:** Das VW-HMI hat keine DPI, Layout und Schriftgrößen stecken in
  `/ifs1/MIBHMI.jxe` (IFS, nicht änderbar, siehe `vw-hmi-skin`). Für AA ist `dpi` bereits genau diese
  Stellschraube.

## 3. Lösung: dpi zwischen 129 und 137

Zwei Schwellen bestimmen das Bild:

| Schwelle | Bedingung | dpi |
|---|---|---|
| Gboard Telefon-Layout (volle Breite, große Tasten) | sw < 600 dp | **> 128** |
| AA-Layoutklasse „Wide“ (930-1280 dp, Coolwalk wie heute bei 110) | Breite >= 930 dp | **<= 137** |

| dpi | dp (B x H) | Elemente größer als bei 110 | Gboard | AA-Klasse |
|---|---|---|---|---|
| 100 | 1280 x 768 | 0,91x | Tablet | Extra wide |
| 110 (heute) | 1164 x 698 | 1,00x | Tablet (Foto) | Wide |
| 120 | 1067 x 640 | 1,09x | Tablet | Wide |
| 128 | 1000 x 600 | 1,16x | Tablet (genau auf der Grenze) | Wide |
| **130** | 985 x 591 | 1,18x | **Telefon** | **Wide** |
| 135 | 948 x 569 | 1,23x | Telefon | Wide |
| 140 | 914 x 549 | 1,27x | Telefon | Standard |
| 160 (Radio) | 800 x 480 | 1,45x | Telefon | Standard |

**Empfehlung: `dpi=130`.** AA behält die Anordnung von heute (Klasse Wide, geteilte Ansicht), alles ist
nur 18 % größer statt 45 % wie bei 160, und Gboard nimmt das Telefon-Layout über die volle Breite. Die
Tasten werden dadurch etwa 1,6x breiter (Tastenblock ca. 800 statt ca. 500 px).

Kein Build nötig: `dpi` liest jede Variante ab RC8 aus `mods/config/aa.cfg`, das GEM-Menü bietet bereits
`AA Einstellungen > AA Bild und Leistung > DPI` mit 100/110/120/130/140/160. Wirkt nach Radio-Neustart.

**Unsicherheit:** Die 600-dp-Schwelle ist der Android-Standard. Ob AA die Höhe seiner eigenen Leiste (Dock
unten) von der Displaygröße abzieht, bevor Gboard sw sieht, ist nicht belegt. Falls ja, kippt das Layout
schon bei kleinerem dpi (dann reicht evtl. 120). Der Test unten klärt das.

### Testplan (Daniel)
1. GEM: DPI 130, Radio neu starten, AA verbinden, Suche in Maps öffnen.
   Erwartung: keine Taste „Tastatur ausblenden“, keine `!`/`?`-Tasten, Tasten über die volle Breite.
2. Falls noch Tablet-Layout: DPI 140 probieren (dann ist die Schwelle wegen der AA-Leiste verschoben).
3. Falls 130 schon Telefon-Layout zeigt: DPI 120 probieren. Kippt es auch dort, ist 120 der bessere
   Kompromiss. Foto der Tastatur je Stufe reicht.

Optional ohne Radio: Android Studio Desktop Head Unit (`resolution=800x480`, `dpi=110/120/130`) zeigt
dasselbe am PC mit Screenshot.

## 4. Weitere geprüfte Wege

| Weg | Ergebnis |
|---|---|
| Pixel-Aspect-Ratio (`pixelAspectRatioE4`) | OEM sendet 10000 (=1,0): `addSupportedConfiguration` bei 0x125010, Argument `[sp+0xc] = movw 0x2710` (0x124fa4). Unser Hook `cfg_video` bekommt `aspect` bereits übergeben, ein Schlüssel `par=` wäre eine Zeile. Wirkung: das Handy verzerrt das Bild waagerecht (z.B. 0,8 = alles 25 % breiter). sw (Höhe) bleibt gleich, Gboard bleibt also Tablet. Nur sinnvoll, falls dpi 130 nicht reicht; verzerrt Schrift und Kreise. Nicht gebaut. |
| Ränder `width_margin`/`height_margin`, `ui_t/ui_b` | Verkleinern die Fläche, auf der das Handy die Oberfläche zeichnet. Höhen-Rand würde sw unter 600 drücken, kostet aber echte Bildfläche (schwarze Streifen). Verworfen. |
| content_insets, stable_insets (`ui=1`, `ui_upd`) | Halten UI-Elemente aus Zonen heraus, ändern nicht die Displaygröße, die Gboard sieht. Keine Wirkung auf die Tastatur. |
| `real_density` (Feld 9) | OEM-Protobuf kennt es nicht. aa-proxy-rs setzt es (`dpi` setzt density und real_density gleich, SDR-UI-Profile auch getrennt), dafür muss MITM an sein. Keine belegte Nutzung durch Gboard. Nur Test, falls nötig. |
| Lupe im Radio nur bei offener Tastatur | Radio erfährt nicht, wann die Tastatur offen ist (kein IME-Ereignis im AA-Protokoll). Verworfen (wie 30.11.). |
| dpi umschalten per Taste („Tastaturmodus“) | Dichte gilt pro Sitzung; Umschalten heißt AA neu verbinden (5-10 s). Nur Notlösung. |
| Gboard-Einstellungen am Handy | „Tastaturhöhe“ wirkt auf das Telefon-Layout; Breite im Tablet-Layout nicht einstellbar. Mit dpi 130 nachrangig. |

## 5. Nachtrag 05.12. 17:00: RC55-AA6Z gebaut (Daniel: „Fix das dpi Problem irgendwie“, „Bau direkt was“)

Grenze, die kein Trick umgeht: Damit Gboard das Telefon-Layout nimmt, muss die Höhe unter 600 dp liegen.
Das Panel hat 480 px Höhe, also mindestens 0,8 px pro dp senkrecht (= dpi 128). Unverzerrt heißt das immer
„so groß wie dpi 130“. Ränder/Insets ändern daran nichts, sie nehmen nur Fläche weg.

Was RC55 macht: Breite und Höhe entkoppeln. `dpi=130` (Höhe 591 dp → Telefon-Tastatur) plus
`par=11800` (pixelAspectRatioE4): Das Handy legt waagerecht 1,18-mal mehr dp an, ca. 1160 dp wie bei dpi 110.
Elemente sind dann so breit wie heute und nur in der Höhe ca. 18 % größer. Umsetzung, Prüfungen, GEM und
Testplan: [`release/rc55-aa6z/README-DE.md`](../release/rc55-aa6z/README-DE.md). Offen ist, wie das Handy par
auslegt (Richtung). Deshalb bietet das GEM auch 8500 an.

## 6. Status
- RC55-AA6Z (= RC54 + par=) gebaut, Paket /mnt/project-files/rc55-aa6z/, beim Paket-Thread vorgemerkt.
  gesamttest-Standard: dpi=130, par=11800 (neue Funktion an).
- Wartet auf Daniels Test am Radio (Tastatur-Layout, Kreise rund, Touch an den Rändern).

## 7. Ergebnis am Radio 05.12. 23:11 (RC57-Image mit RC55-Standard dpi 130 + par 11800)
Daniel: „Das sieht ja furchtbar aus“. Standard zurück auf dpi=110 ohne par (RC53-Aussehen), in
`release/rc55-aa6z/aa.cfg` geändert und beim Paket-Thread fürs nächste Image vorgemerkt. Die par-Funktion
und die GEM-Einträge bleiben, Standard ist aus. Offen: ob das Bild verzerrt war (par falsch ausgelegt) oder
nur zu groß. Rückfrage an Daniel läuft.

Entscheidung Daniel 05.12. 23:23: Standard im nächsten Image **dpi=120, par=0** (aus). In
`release/rc55-aa6z/aa.cfg` gesetzt und beim Paket-Thread vorgemerkt (ersetzt die Meldung „dpi 110“).
