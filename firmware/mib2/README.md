# MIB2 Delphi Update-Paket MST2_EU_VW_P0879D (Auszug)

Quelle: Original-Update-Paket `MST2_EU_VW_P0879D` (metainfo2.txt: MUVersion 0879), 709 Dateien, 2.323.900.701 Bytes.
Nicht enthalten: Geraete-Backups und -Dumps (fs0*.bin, mmc0t177.bin u. a.).

## Inhalt

- `parts/`: alle Paketdateien ueber 40 MiB, geteilt in Bloecke zu 41.943.040 Bytes (wie `split -b 40M`).
  Name: Paketpfad mit `__` statt `/`, Endung `.partNNN`.
- `whole/`: ungeteilte Kopien von `AP_ZR_NAV2` (IPL, EMB, BOOT1/2, DIAG, HOME, STDB, STDF, VIP1/2) und `metainfo2.txt`.
- `SHA256SUMS`: SHA256 je Teil, je whole-Datei und je Gesamtdatei (Zeilen `whole-file:<Paketpfad>`).
- `SPLIT_MANIFEST.txt`: je geteilter Datei Anzahl Teile, Groesse, SHA256, Paketpfad.
- `INVENTORY_sha256_size_path.txt`: SHA256, Groesse und Pfad aller 709 Paketdateien.

## Zusammensetzen

```sh
cd parts
cat MMC01__EXTBIN_APPS__1__default__EXTBIN_APPS.bin.part* > EXTBIN_APPS.bin
sha256sum EXTBIN_APPS.bin   # mit SPLIT_MANIFEST.txt vergleichen
cd .. && sha256sum -c SHA256SUMS 2>/dev/null | grep -v whole-file   # Teile + whole pruefen
```

Windows: `copy /b X.part000+X.part001+... X`

## Geteilte Dateien

| Paketpfad | Bytes | Teile | SHA256 |
|---|---:|---:|---|
| `MMC01/EXTBIN_APPS/1/default/EXTBIN_APPS.bin` | 289656457 | 7 | `4241058e0d69dfdfaf1b0d7569b5cd42cf8db9c57037d3d6da6e3fbf91d6346c` |
| `SpeechData/czc/0/default/speech/components/synth_iveta_dri80_1175mrf22_1175_02.dat` | 47100144 | 2 | `f937c8a3eecffa7640e64ee45030eb718bf2946b243ecc59a69ec05b360b714f` |
| `SpeechData/eng/0/default/speech/components/synth_oliver_dri80_1175mrf22_1175_02.dat` | 46308836 | 2 | `5126743963d363a7db1f0f33470d6d568b1163591efe6ebf26c671f7f40354dd` |
| `SpeechData/eng/0/default/speech/components/synth_ruby_dri80_1175mrf22_1175_02.dat` | 50088656 | 2 | `d9807d71c28c51284cdde0ee67872f0a0cb6d37d9bc494728edab7d33eb80ab5` |
| `SpeechData/enu/0/default/speech/components/synth_ava-ml_dri80_1175mrf22_1175_02.dat` | 70049492 | 2 | `3e7e2abb37f927f9393094de0559a6ff2016a935664da8ffd27829c965fec32a` |
| `SpeechData/frf/0/default/speech/components/synth_monique_dri80_1175mrf22_1175_02.dat` | 67096424 | 2 | `f589d92b177ae43c7b22fdc775d874f64b34457ba06c41f6e1007383c9300532` |
| `SpeechData/ged/0/default/speech/components/apdb_cs_ina_NAVI_f22.dat` | 48100720 | 2 | `b503d5da96635710c9d2da8bad1bd70da9d95d2240add21ae5b7bcee39f10231` |
| `SpeechData/ged/0/default/speech/components/synth_ina_dri80_1175mrf22_1175_02.dat` | 63335112 | 2 | `dc0cfbf9d87cc87553201e7d35cd723cc5cc25b4a7c8c0a031b0cc81da21c196` |
| `SpeechData/iti/0/default/speech/components/synth_alice-ml_dri80_1175mrf22_1175_02.dat` | 68088448 | 2 | `db0f57683bdc8c9afbbacb6fa17fc403738514fb49011c62e07bd4b115ce92ed` |
| `SpeechData/ptb/0/default/speech/components/synth_luciana_dri80_1175mrf22_1175_02.dat` | 42648480 | 2 | `a5d79ceb85b6db2c19cf2000b483ced86a1855f21ed276b2daff1f9d2019d271` |
| `SpeechData/spe/0/default/speech/components/synth_marisol_dri80_1175mrf22_1175_02.dat` | 54103272 | 2 | `519a865b409a579cf9af77104acc4cd645e8d1be556d007bd7221486e36f0fca` |
| `SpeechData/spm/0/default/speech/components/synth_angelica_dri80_1175mrf22_1175_02.dat` | 55822620 | 2 | `b91107f16add30737bc7e5d26c5ef3524e5954e9bc32fd63e8abb0c4dad5523c` |
| `StationLogo/StationLogo/0/default/STL_DB.sqlite` | 113930240 | 3 | `746710d65460f1e89923d8ebfb43257f517c28cabb0196346b4317a7aad223dd` |

## Ungeteilte Kerndateien

| Paketpfad | Bytes | SHA256 |
|---|---:|---|
| `AP_ZR_NAV2/BOOT1/1/default/BOOT1.bin` | 65536 | `fdc2e94507e588c656c1f512e49dcefe798c00832c90735922004a119f55295b` |
| `AP_ZR_NAV2/BOOT2/1/default/BOOT2.bin` | 65536 | `d338312d3341f172206b4637ca4819125c417368f6eba889b8964ffbbb8a6020` |
| `AP_ZR_NAV2/DIAG/1/default/DIAG.bin` | 524288 | `49842a8be214eb6a8f1e67b98d46eac2023691f7d190c60a051ca30ebc57027b` |
| `AP_ZR_NAV2/EMB/1/default/EMB.bin` | 5898240 | `849e786e1106f37a421037035fea5ef51869c259e73dd42501b06ef4183e2b63` |
| `AP_ZR_NAV2/HOME/1/default/HOME.bin` | 524288 | `52d0ffb91752cd004df2d30ff53a0f2e2a97608ab31ad40872942d223e437a25` |
| `AP_ZR_NAV2/IPL/1/default/IPL.bin` | 131072 | `de6a14debf005d99585a75279c722e4358c636169342e6a8f5f3ad0288c754c7` |
| `AP_ZR_NAV2/STDB/1/default/STDB.bin` | 11010048 | `98f5d8aa355866a5d5bdcf6f22de9a0432806a41a631ef50859c4638e376afad` |
| `AP_ZR_NAV2/STDF/1/default/STDF.bin` | 10092544 | `ca4f7ac7264d6fd604f8339ecbedc5793f901fe39ab61986bd89d59367512caf` |
| `AP_ZR_NAV2/VIP1/1/default/VIP1.bin` | 2621440 | `e1892b727050e11ae838a655f068e1bd9f4271fd6982d339611ab62fc0071716` |
| `AP_ZR_NAV2/VIP2/1/default/VIP2.bin` | 2621440 | `472a705499404ca38f9863d02b3b7c70f14cf195511db4ae95e75eda964f9ab9` |
| `metainfo2.txt` | 51344 | `3571250bf8f4667055670316b565d17c95b481cbc7f1595f5b7ba47115b6c84c` |
