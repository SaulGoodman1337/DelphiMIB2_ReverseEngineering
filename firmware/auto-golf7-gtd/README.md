# Firmware-Dateien Golf 7 GTD (OEM, in Teilen)

Jede Datei liegt in Teilen von höchstens 40 MB unter `<Dateiname>/part-00, part-01, ...`.
Je Ordner: `SHA256SUMS` (Teile), `GESAMT.sha256` (zusammengesetzte Datei).

Zusammensetzen und prüfen (Linux/macOS/Git-Bash):

    cd <Dateiname>
    sha256sum -c SHA256SUMS
    cat part-* > ../<Dateiname>
    cd .. && sha256sum -c <Dateiname>/GESAMT.sha256

| Datei | Inhalt |
|---|---|
| `FL_5F0920790A_1710___S.odx.gz` | Seat-Steuergerät 5F0 920 790 A, Version 1710 (ODX, gzip; nach dem Zusammensetzen `gunzip`) |
| `FL_5Q0980653G__0060.odx.gz` | Frontkamera MFK 5Q0 980 653 G, Version 0060 (ODX, gzip) |
| `Golf7_GTD_VZE_Seat_Firmware.zip` | Seat-Firmware-Archiv mit Originaldateien und SHA256SUMS |
| `Golf7_GTD_Gesamtarchiv_2026-12-03.zip` | Gesamtarchiv: Firmware-Vergleich (.frf/.odx), Analysen, Gateway-Archiv (`06_Fruehere_Analysearchive/Golf7_GTD_VZE_Gateway_Hauptarchiv.zip`, byteidentisch zum separaten Archiv, daher nicht doppelt abgelegt) |

SHA-256 der Originale (vor gzip): FL_5F0920790A_1710___S.odx `c51f91c1…88e8`, FL_5Q0980653G__0060.odx `dd7cdc67…916f`.
Herkunft: OEM-Dateien des Fahrzeugbesitzers, Stand 02./03.12.2026.

Sortierte, je Steuergerät zugeordnete und entschlüsselte Fassung (ODX, Flash-Blöcke, Steuergeräteliste aus dem VCDS-Autoscan):
[Golf7GTD_Steuerger-te_Firmwarefiles](https://github.com/SaulGoodman1337/Golf7GTD_Steuerger-te_Firmwarefiles).
