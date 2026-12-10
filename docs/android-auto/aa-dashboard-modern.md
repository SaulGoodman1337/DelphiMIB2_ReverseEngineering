# AA-Dashboard „AC+ Dashboard“ modern überarbeitet (App 1.0.52)

Stand 10.12.2026. Auftrag Daniel (10.12., 09:01 MEZ, mit Foto der alten Seite „Temperaturen“: drei
Ringanzeigen Motoröl/Kühlmittel/DSG): „Moderner gestalten, weiche Übergänge. Viel Information auf kleinem
Raum. Eine extra Seite optional mit vielen Debug-Informationen als Text mit Icons.“

Code: ACP `app/android/app/src/main/java/de/mib2mods/aafahrzeug/dash/` (`DashRenderer.kt`, `DashIcons.kt`,
`DashDebug.kt`, `DashConfig.kt`), `car/DashboardCarService.kt`, `ui/DashboardTab.kt` (Cockpit).
Technische Beschreibung auch in ACP `app/android/README.md` Abschnitt 5.2.

## Ausgangslage (bis 1.0.51)

- AA-App in der Kategorie NAVIGATION mit eigener Surface (nur Navigations-Apps bekommen eine); ein
  Render-Thread zeichnet mit 30 Bildern/s auf `lockHardwareCanvas()` in den sichtbaren Bereich.
- Seiten mit 1–6 Instrumenten (Ring, Zeiger, Balken, Digital) aus der Cockpit-Konfiguration, Raster fest nach
  Anzahl (1/2/3/2×2/3×2), Name unter dem Instrument, Seitenpunkte unten.
- Seitenwechsel = harter Schnitt plus Vollausschlag aller Zeiger (1,2 s) bei jedem Blättern.
- Kompaktansicht (Fläche < 400 dp hoch oder < 520 dp breit) mit bis zu 8 Zahlenkacheln.

Befund am Foto: große Karten mit viel Leerraum, nur Name + Zahl je Karte, keine Zusatzinformation; die
Fläche unter der AA-Aktionsleiste blieb leer.

## Neu

1. **Kopfzeile** (12 % der Höhe): Seitenname links; rechts Chips (Icon + Wert + Einheit) mit den Werten der
   Kompaktauswahl, die die Seite nicht schon zeigt, so viele wie Platz haben. Schaltbar (`dash_header_vals`).
2. **Karten**: Kopf mit Material-Icon (`Icons.Rounded.*`, dieselben wie in der Handy-App) und Name, die
   Anzeige, darunter eine Infozeile mit Tiefst-/Höchstwert seit Seitenaufruf und Trend (Wert jetzt gegen
   den Wert vor 10 s aus dem 500-ms-Verlauf, Schwelle 1 % der Skala; ▲ gelb, ▼ cyan, ▬ gleich).
   Warnbereich ab `SignalDef.warn` außen am Ring als roter Bogen bzw. rote Striche/Segmente.
   Icons auf dem Surface-Canvas: `ImageVector` → `PathParser().addPathNodes()` → `asAndroidPath()`, je
   Teilpfad mit eigener Füllregel, in einer `ConcurrentHashMap` zwischengespeichert (Renderthread und
   UI-Thread der Vorschau greifen gleichzeitig zu).
3. **Raster**: Spaltenzahl mit kleinster Abweichung `|ln(Kartenformat / Ideal)|` (Ideal Ring/Zeiger 0,95,
   Balken/Digital 1,7, je Seite gemittelt), jeder leere Platz kostet 0,15. Beispiel 3 Ringe auf ≈ 700×310 px:
   3 Spalten (Format 0,73, Kosten 0,26) statt 2+1 (2,2 → 0,99).
4. **Fußzeile** (7,5 %): links Linkzustand aus `LinkManager.state` (Icon WLAN/Link/kein Link, „Tunnel · 2s“
   = Alter der Radiowerte), Mitte Seiten-Pillen; die aktive Pille wächst beim Wechsel mit.
5. **Weiche Übergänge**:
   - Seitenwechsel: alte und neue Seite gleiten um die volle Breite, 320 ms, kubisch abbremsend
     (`1-(1-t)³`), Richtung aus der Blätterrichtung (mit Umlauf letzte↔erste).
   - Die neue Seite setzt ihre Anzeigen auf die Skalenuntergrenze und füllt gedämpft (τ 0,22 s); die Zahl
     zählt getrennt gedämpft mit (τ 0,30 s).
   - Warnfarbe und das Abdunkeln veralteter Werte (> 10 s, `DataHub.STALE_MS`) blenden mit τ 0,35 s.
   - Startanimation (Vollausschlag) nur noch beim Öffnen (`restart()` in `onStart`), nicht bei jedem Blättern.
   - Renderthread: 16 ms je Bild während `animating()` (Gleiten, Startanimation), sonst 33 ms. Grund: die
     Bewegung ist der einzige Moment, in dem 60 Bilder/s sichtbar sind; ruhende Seiten brauchen sie nicht
     und das Handy spart Encoder-Last. Ob AA die 60 Bilder/s wirklich überträgt, hängt von der
     ausgehandelten Videorate ab (60-fps-Mod am Radio).
6. **Diagnose-Seite** (letzte Seite, Pref `dash_debug`, Standard an, Cockpit-Schalter): 2 oder 3 Spalten
   (ab Format 1,55:1) mit Zeilen „Icon in Ampelfarbe · Name · Wert“: Android Auto, Link zum Radio, Weg,
   WLAN direkt, Hook, Dongle + Brücke 9999, Alter der Radiowerte (grün ≤ 5 s, gelb ≤ 15 s, rot), SD-Paket ·
   RC (`UpdateLogic.cardLabel`, laufende Variante aus `ram/AndroidAuto.variant`), Radio, Dongle-Latenz
   (Handy-Ping p90 mit „döst“ ab 60 ms, Funk-Nachricht, USB-Schreiben, TCP-RTT, USB-Stau/Retransmits),
   OBD, GPS, App-Version, Surface (Größe/dpi) und gemessene Bildrate.
   Dazu Dongle-Systemwerte aus `GET /sysinfo` (ab Dongle-4): CPU-Takt, CPU-Last, Temperatur, WLAN
   (Band/Kanal/Breite), Handy-Funk (Signal, Bitraten, Retries), Text aus `DongleApi.sysLines`.
   Kein eigener Poller: `DongleApi.latency()`/`sysinfo()` legen jede Antwort in einen gemeinsamen Stand
   (`DongleApi.lastLatency`/`lastSysinfo`, StateFlow mit Zeitstempel und letztem Fehler), den Dongle-Seite und
   Diagnose-Seite lesen. Die Diagnose-Seite ruft nur `refreshIfStale(12 s)` (alle 5 s geprüft, nur solange sie
   gezeichnet wird und AA verbunden ist); läuft die Dongle-Seite live (alle 10 s), entsteht keine zusätzliche
   Anfrage (Abstimmung mit dem Dongle-Thread 10.12.).
7. **Kompaktansicht und Widget** im selben Stil (Icon, mitzählende Zahl, Trendpfeil).

## Prüfung ohne Auto

Workflow `dash-preview.yml` (Push auf `app/dashboard-**`): Robolectric 4.13 mit nativer Grafik (echtes Skia)
rendert alle Standardseiten, die Diagnose-Seite, die Mitte eines Seitenwechsels und die Kompaktansicht in
PNG-Dateien auf den Branch `ci/dash-preview`. Nur mit `-PdashPreview`; der normale App-Bau sieht weder Quelle
noch Abhängigkeit. Formate: 800×400 und 704×384 (geschätzte AA-Fläche bei 800×480 abzüglich AA-Leisten),
Dichte 0,75 (dpi 120 wie am Radio).

## Offen

- Test im Auto (Lesbarkeit bei dpi 120, Flüssigkeit des Gleitens, Latenzzeilen nur mit Dev-Dongle-Image).
- AA-Aktionsleiste (Pfeile) liegt außerhalb des sichtbaren Bereichs (`onVisibleAreaChanged`); falls die
  Kopf-Chips im Auto doch unter den Pfeilen liegen, rechten Rand der Kopfzeile freihalten.

## Vorschaubilder (Robolectric, Stand Merge 10.12.)

Werte im Bild sind Testwerte; ohne Android Auto zeigt die Fußzeile „offline“ und die Diagnose-Seite „getrennt“.

| Seite „Temperaturen“ | Seite „Fahrt“ (2×2, Zeiger mit Zahl daneben) |
|---|---|
| ![](img/aa-dashboard-modern/aa-seite0.png) | ![](img/aa-dashboard-modern/aa-seite1.png) |
| **Diagnose-Seite** | **Seitenwechsel nach 160 ms** |
| ![](img/aa-dashboard-modern/aa-seite3.png) | ![](img/aa-dashboard-modern/aa-wechsel-mitte.png) |

Kompaktansicht (geteilter Bildschirm): ![](img/aa-dashboard-modern/kompakt.png)

Befund aus der ersten Vorschau: `android.graphics.Paint` behält die Alpha der zuletzt gesetzten Farbe auch unter
einem Shader. Dadurch waren Hintergrund und Karten teilweise durchsichtig (Geisterbilder, ungleich helle Karten).
Behoben durch `p.color = Color.BLACK` vor jedem Verlaufs-Shader.
