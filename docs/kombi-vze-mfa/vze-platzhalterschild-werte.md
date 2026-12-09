# VZE-Platzhalterschild: mögliche Schildwerte (Stand 09.12.2026)

Frage (Daniel): Welches Dummy-Schild kann das CAN485-Board senden, solange keine echten Schilddaten kommen?

## Getestet (App 1.0.21 bis 1.0.41, Kombi mit VZE-Codierung Byte 5 Bit 2 = 84)
| Wert | Bytes in Fkt 0x10 (120 Byte, 3 Schilder x 40) | Anzeige |
|---|---|---|
| Tempolimit n km/h | `01 <n> 00 ...` (n = 5..250 dezimal), z. B. 50 = `01 32 00` | Schild n in der MFA (getestet 50/60) |
| Kein Schild | 120 Nullbytes | MFA ohne Schild (Fahrt 06.12., Dienst weg) |

## Nur abgeleitet / unbekannt
- Typ-Bytes ausser 01 (Ueberholverbot, Ende aller Beschraenkungen, Sondertypen) sind nicht belegt. Zusatzbyte hinter dem Wert unbekannt.
- DSI-Codes der HMI (TRAFFICSIGNTYPE: 2..21 = 5..100 km/h, 119 = Ende aller Beschraenkungen) sind HMI-Konstanten, nicht BAP-Bytes der Kamera.
- Wert 0 oder Typ 02..08 im BAP: ungetestet.

## Empfehlung
Platzhalter = leere Schildliste (Nullbytes). Kein Dummy-Tempolimit. Test mit Typ 02..08 am Stand, sobald das Board da ist. Responder stoppt das Senden von Fkt 0x10, sobald die App ueber den MX+ Daten liefert (sonst zwei Quellen).
Quellen: BapSign.kt (ACP app/android), Kamera-FW 5Q0 980 653 G SW 0060 FD_1DATA 0x9AC8, features/aa-hmi-ext Values.java.
