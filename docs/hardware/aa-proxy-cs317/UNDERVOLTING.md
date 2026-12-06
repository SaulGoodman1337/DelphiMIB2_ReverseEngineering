# CS317 Undervolting – Werte, Quellenlage, Testplan (2026-12-04)

## Quellenlage

Für RV1109/RV1126 gibt es **keine belastbaren, veröffentlichten Undervolting-Werte** aus der Community.
Die Suche (Foren, Datenblatt, Mainline-Patches) liefert nur das Datenblatt und allgemeine Anleitungen,
keine Erfahrungsberichte zu diesem SoC. Die einzige seriöse Referenz ist Rockchips eigene OPP-Tabelle in der
DTB. Sie *ist* bereits ein Binning-Undervolt: Pro Chip misst der Treiber beim Start Leckstrom und PVTM und
wählt eine von fünf Spannungsstufen L0…L4. Daniels Chip landet in **L4, der Stufe mit den niedrigsten
Spannungen**:

| OPP | L0 | L1 | L2 | L3 | **L4 (Daniel)** |
|---|---|---|---|---|---|
| 1008 MHz | 800 | 775 | 775 | 750 | **725** |
| 1200 MHz | 875 | 850 | 850 | 825 | **800** |
| 1296 MHz | 925 | 875 | 875 | 850 | **825** |
| 1416 MHz | 975 | 925 | 925 | 900 | **875** |
| 1512 MHz | – | 975 | 950 | 925 | **900** |

(mV; 1512 MHz hat kein L0, dafür gilt der Default 975 mV.) Alles unterhalb von L4 ist außerhalb dessen, was
Rockchip für irgendeinen Chip freigibt.

## Was es bringen kann (ehrlich)

Dynamische Leistung ∝ f·V². 900 → 850 mV ≈ −11 % CPU-Leistung bei 1512 MHz. Bei ~48 °C und ~23 % Last
ist der Nutzen für Ruckeln/Stabilität praktisch null. Es geht nur um etwas weniger Wärme im Sommer.
Risiko: Zu wenig Spannung führt nicht nur zum Absturz, sondern auch zu **stillen Rechenfehlern**
(kaputte Pakete, TLS-Fehler, Verbindungsabbrüche), die man nicht sofort einer Ursache zuordnet.

## Regeln

* Nur `opp-microvolt-L4` der Stufe 1512 MHz wird gesenkt (mit Governor `performance` läuft nur diese Stufe).
* `vdd-arm` regulator-min/max **nie** ändern (lineare PWM-Kennlinie).
* Nach jedem Boot `dmesg | grep pvtm-volt-sel` prüfen: Steht dort nicht 4, gilt die gesenkte Spannung nicht.
  PVTM wird temperaturabhängig gemessen und kann bei Kälte oder Hitze eine andere Stufe wählen.
* A/B-Rückfall während jedes Tests scharf (`upgrade_available=1`).

## Dateien (Basis opp950, nur 1512-L4 geändert)

| Datei | 1512 MHz L4 | md5 |
|---|---|---|
| `rv1109-cs317-opp950.dtb` | 900 mV (Referenz) | a0ae593ad66f8f50f97ab8e06af479ad |
| `rv1109-cs317-opp950-uv25.dtb` | 875 mV | 05cde652ef8e8933fc29c67b5b445c54 |
| `rv1109-cs317-opp950-uv50.dtb` | 850 mV | 12d26f25c571d03b95d9fcbcaaf21d1c |
| `rv1109-cs317-opp950-uv75.dtb` | 825 mV | d9fa3709317d54af83955dcdad5b216a |
| `rv1109-cs317-opp950-uv100.dtb` | 800 mV (auf Daniels Wunsch, 04.12. 21:48) | d9c1aa67ed8ab9a5240b540431349a74 |

## Testplan je Stufe

1. `scp rv1109-cs317-opp950-uv25.dtb uv-stabtest.sh root@10.0.0.1:/data/bak/`
2. Dongle: `cd /data/bak && md5sum rv1109-cs317-opp950-uv25.dtb && cp rv1109-cs317-opp950-uv25.dtb /boot/rv1109-cs317.dtb && sync && fw_setenv bootcount 0 && fw_setenv upgrade_available 1 && reboot`
3. Nach dem Boot: `dmesg | grep pvtm-volt-sel; cat /sys/devices/system/cpu/cpufreq/policy0/scaling_governor` (4 / performance)
4. `sh /data/bak/uv-stabtest.sh 30`: 30 min beide Kerne voll, feste Prüfsumme; 0 Fehler nötig.
5. Danach eine Fahrt mit AA (jitter=1). Keine Abbrüche, keine neuen Hänger.
6. Bestanden → nächste Stufe (uv50). Nicht bestanden → eine Stufe zurück, **plus 25 mV Sicherheitsabstand**
   zur letzten fehlerfreien Stufe (Alterung, Sommerhitze).
7. Endstand: `fw_setenv upgrade_available 0 && fw_setenv bootcount 0`.

Zurück jederzeit: `cp /data/bak/rv1109-cs317-opp950.dtb /boot/rv1109-cs317.dtb && sync && reboot`
(bzw. Original `/data/bak/rv1109-cs317.dtb`).

## Stand 04.12. 21:48 MEZ

Daniel hat uv50 (850 mV) eingespielt („sieht gut aus“) und will 800 mV. 800 mV bei 1512 MHz liegt
**100 mV unter Rockchips bester Stufe** (L4) und entspricht der L4-Spannung, die Rockchip für 1200 MHz vorsieht.
Der Regler kann bis 650 mV, eine Hardwaregrenze schützt also nicht. Empfehlung: 850er-Stabtest (30 min) zu Ende
laufen lassen, dann uv75 (825 mV) als Zwischenstufe, erst danach uv100.
Übertragung ohne scp (Windows cmd, binärsicher, kein `type`):
`ssh root@10.0.0.1 "cat > /data/bak/rv1109-cs317-opp950-uv100.dtb" < rv1109-cs317-opp950-uv100.dtb`

## Stand 04.12. 21:56 MEZ

Daniel: Dongle mit uv100 (800 mV @ 1512 MHz) „funktioniert perfekt“. Noch **nicht belegt**: 30-min-Stabtest
mit `fehler_gesamt=0`, Fahrt mit jitter=1 (Nachher-Messung), danach `upgrade_available=0`. Bis dahin gilt
uv100 als Test, nicht als Endstand.
