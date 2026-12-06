# VCDS: Verkehrszeichenanzeige (VZE) im Kombi freischalten

Stand 04.12.2026. Fahrzeug: Golf 7 GTD VFL, Kombi **5G1 920 757 A** (SW 6420, analog mit MFA),
Gateway 5Q0 907 530 AJ SW 1244. Gehört zum Weg „Gateway-Routing + Schild per MX+“
([gateway-nachladbares-routing.md](../analysis/gateway-nachladbares-routing.md), App AppConnect+ ≥ 1.0.4).

## Wann ist das nötig?

Der Tacho zeigt BAP-Daten der Funktion VZA (LSG 0x21) nur an, wenn die Funktion in seiner
Codierung aktiv ist. Ist sie aus, ignoriert er die Frames, auch wenn das Gateway sie korrekt
auf den Kombi-Bus routet. **Reihenfolge:** erst Routing einrichten und ein Testschild senden.
Erscheint im MFA nichts (und das Debug-Log der App zeigt, dass die Frames rausgehen), dann
diese Codierung setzen und erneut testen.

## Das Bit (belegt 04.12.2026)

**STG 17, lange Codierung, Byte 5, Bit 2 = „Verkehrszeichenerkennung (VZE) verbaut/aktiv“.**
Belegt durch die Hilfe der langen Codierung (NE-Tech, Screenshot von Daniel am 04.12.2026) für
Daniels Kombi 5G1 920 757 A. Byte 5 im selben Dialog:

| Bit | Bedeutung | Daniel |
|---|---|---|
| 2 | Verkehrszeichenerkennung (VZE) verbaut/aktiv | 0 → **1** |
| 3 | Spurwechselassistent (SWA) verbaut | 0 |
| 4 | Parklenkassistent (PLA) verbaut | 0 |
| 7 | Audiosystem/-anzeige verbaut/aktiv | 1 |

Bits 0, 1, 5, 6 sind ohne Text. Original-String (= Autoscan 23.11.):
`07AD09082B80000801087A001400000000000000`, Byte 5 = `80`.
Neu: `07AD09082B84000801087A001400000000000000` (Byte 5 = `84`).
Rückweg: Byte 5 wieder auf `80`.

## Schritt für Schritt

1. Zündung an, Motor aus, Ladegerät oder Batterie gut (> 12,4 V).
2. VCDS → **Steuergerät auswählen** → **17 – Kombiinstrument**.
3. **Codierung – 07** → **Lange Codierung – Hilfe** öffnen.
4. **Backup:** den kompletten Codierstring abschreiben bzw. Screenshot machen.
   VCDS legt zusätzlich ein Log unter `VCDS\Logs\` an. Das ist dein Rückweg.
5. In der Hilfe Byte für Byte durchsehen und nach einem dieser Texte suchen:
   - „Verkehrszeichenerkennung“ / „Verkehrszeichenanzeige“
   - „VZE“ / „VZA“ / „Traffic sign recognition“
   - „Kamera“ / „Frontkamera“ (falls die Anzeige an die Kamera gekoppelt ist)
6. Byte 5 Bit 2 setzen (Haken), Byte 5 wird `84`.
7. Hilfe schließen → **Ausführen!** (Do It!). VCDS meldet „Codierung angenommen“.
8. Zündung aus, 10 s warten, Zündung an.
9. Im MFA-Menü nach einem neuen Punkt sehen (bei manchen Tachos unter
   „Assistenzsysteme“ / „Verkehrszeichen“) bzw. App → Werkzeuge → VZE → Testschild senden.

### Zusätzlich prüfen: Anpassung im Kombi

Manche MQB-Kombis haben einen Anpassungskanal statt eines Codierbits:
**17 → Anpassung – 10** → Liste nach „Verkehrszeichen“ / „VZE“ durchsuchen. Wenn es einen
Kanal gibt (z. B. „Verkehrszeichenerkennung, Menüanzeige“), auf „aktiv“ stellen und speichern.

## Fehlerspeicher ohne Kamera (Frage Daniel, 03.12.2026)

Kann das Freischalten ohne verbaute Kamera einen Fehler erzeugen? **Wahrscheinlich ja, harmlos.**
Nicht im Code belegt: Die einzige vorliegende Kombi-Firmware (5G0 920 871 SW 2170) ist verschlüsselt
und ohnehin nicht Daniels Teil 5G1 920 757 A. Nach üblichem MQB-Verhalten überwacht der Kombi mit
codierter VZE den BAP-Heartbeat des FSG (LSG 0x21, CAN 0x17332110). Fehlt er, legt der Kombi einen
Eintrag „Verkehrszeichenerkennung keine Kommunikation/kein Signal“ an, eventuell mit einer einmaligen
MFA-Meldung. Das betrifft nur die Anzeige. Rückweg: Byte zurückcodieren, Fehlerspeicher 17 löschen.
Sendet der MX+ den Heartbeat (App, Dauersenden), sollte der Fehler nicht aktiv werden.

## Nach dem Codieren: Kombi mithören (App ab 1.0.15)

Zündung aus (ca. 1 min), Zündung an, sofort Werkzeuge → „VZE über MX+“ → „15 s mithören“. Regel 1 des
Gateway-Routings leitet 0x17332101 (Kombi → Kamera) auf den Diagnose-CAN. Kommen Frames, fragt der
Kombi nach der Kamera (BAP GetAll/Heartbeat); ihr Inhalt zeigt Header-Format und Funktionsnummern,
daraus entstehen die Schild-Frames. Kommt nichts, ist VZE im Kombi nicht aktiv (anderes Bit/Byte).

## Was du NICHT ändern solltest

- **Gateway-Verbauliste (19 → Verbauliste) nicht um A5 (Frontkamera) erweitern.** Ohne echte Kamera
  setzt das Gateway dann „A5 keine Kommunikation“ als Fehler, und unser Weg braucht A5 nicht:
  das Routing leitet die Frames direkt weiter.
- Keine Codierung im Radio (5F) für diesen Test, das MIB2 ist hier nicht beteiligt.

## Rückweg

17 → Codierung – 07 → den gesicherten Originalstring eintragen → Ausführen. Danach Zündung aus/an.
Original (Autoscan 23.11.2026): `07AD09082B80000801087A001400000000000000`. Vor dem Ändern bitte
mit dem Wert im Auto vergleichen; der aktuelle Wert gilt.

## Wenn du das Bit nicht findest

Schick mir einen Screenshot der „Lange Codierung – Hilfe“ (alle Bytes durchgeblättert) oder die
VCDS-Logdatei. Dann nenne ich dir das Bit aus dem Klartext statt aus der Vermutung.
