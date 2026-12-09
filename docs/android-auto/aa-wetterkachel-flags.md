# AA-Wetterkachel ersetzen: Phenotype-Flags, Widgets, AppConnect+

Stand 04.12.2026, Thread „AA-Wetterkachel per Flag ersetzen“. Frage von Daniel: Kann AppConnect+ die
Flags setzen, damit statt der Wetterkachel in Android Auto (Coolwalk) etwas Eigenes erscheint?

Ausgangslage: Das Radio-Overlay über der Kachel (aakompakt, ACP PR #4) ist **verworfen** (03.12., „so in der
Form Quatsch“). Es wird nie wieder etwas über das AA-Bild gelegt. Coolwalk wird vollständig auf dem Handy
gerendert und kommt als fertiges H.264-Bild am Radio an; das Radio kann den Inhalt einer Kachel nicht
beeinflussen. Der Weg muss also über das Handy laufen.

## 1. Was die Flags sind und wo sie liegen

Android Auto (Paket `com.google.android.projection.gearhead`) holt seine Funktionsschalter über das
Phenotype-System von Google Play-Dienste (GMS):

| Ort | Inhalt | Eigentümer |
|---|---|---|
| `/data/data/com.google.android.gms/databases/phenotype.db` | Tabellen `Flags` (Serverwerte je Konfigurationspaket) und `FlagOverrides` (lokale Überschreibungen: packageName, user, name, flagType, intVal/boolVal/floatVal/stringVal/extensionVal, committed) | UID von GMS, SELinux `app_data_file` |
| `/data/data/com.google.android.projection.gearhead/files/phenotype/…` bzw. neuere Heterodyne-Caches | von AA zwischengespeicherte, bereits ausgewertete Konfiguration | UID von AA |

Werkzeuge wie AA-Tweaker (Fork von „AA Phenotype Patcher“) schreiben per `su` + SQLite Zeilen in
`FlagOverrides`, beenden GMS und AA und lassen AA die Konfiguration neu lesen. „AA Experiments“ (LSPosed-Modul,
HighwindBR, Artikel Android Authority 02.11.2026) hakt sich stattdessen per Xposed in AA ein und bindet die
Overrides an die exakte AA-Build-Nummer. **Beide brauchen Root** (AA Experiments zusätzlich LSPosed).

## 2. Geht das ohne Root? Nein, Begründung

1. **Dateirechte:** Beide Speicherorte sind app-privat. Eine normale App (AppConnect+) läuft unter eigener UID
   und darf sie weder lesen noch schreiben; SELinux blockiert den Zugriff zusätzlich, selbst bei falsch
   gesetzten Unix-Rechten.
2. **ADB/Shizuku helfen nicht:** `adb shell` läuft als UID `shell` (2000). Die darf nicht in
   `/data/data/<fremdes Paket>`; `run-as` funktioniert nur für debuggable Apps, AA und GMS sind es nicht.
   Shizuku erbt genau diese Shell-Rechte, also gleiches Ergebnis.
3. **Kein offizielles API:** GMS bietet Apps kein API an, um Flags eines *anderen* Pakets zu überschreiben.
   Der Phenotype-Commit-/Override-Weg ist nach unserem Kenntnisstand durch eine Signatur-Berechtigung auf
   Google-signierte Apps beschränkt. (Nicht am Gerät nachgeprüft, aber jedes bekannte Tool geht deshalb über
   Root.)
4. **Server-Gating:** Selbst mit Root ist offen, ob ein lokaler Override reicht. Laut Android Sage
   (01.12.2026) sind die Widgets in AA 18.3 beta „server-gated“; die neue „Cielo“-Oberfläche hängt an der
   serverseitigen Heterodyne-Pipeline, lokales Umschalten fiel dort auf Coolwalk zurück oder stürzte ab
   (Android Sage 13.10.2026). Für die Widgets ist das noch nicht ausprobiert.

Ergebnis: **AppConnect+ kann die Flags ohne Root nicht setzen.** Mit Root ginge es technisch (siehe 4.).

## 3. Stand der AA-Widgets („Earth“ / „Car widgets“), Dezember 2026

| Datum | AA-Version | Befund | Quelle |
|---|---|---|---|
| 29.10.2025 | 15.6 beta (5.6.154404) | Codename „Earth“: normale Handy-Homescreen-Widgets in einer Seitenleiste (ca. 35–40 % Breite), ein Widget gleichzeitig, auf dem Platz der **Medienkarte**. Einstellungen > „Customize Earth“ > „Widget companion“. Antippen, das eine Handy-App öffnet: „can't be accessed“ | Android Authority, 9to5Google |
| 30.04.2026 | 16.8 | umbenannt in „Car widgets“, neuer Auswahldialog mit Suche, noch nicht live | Android Authority |
| 19.05.2026 | I/O | Google: die „Investitionen in Mobil-Widgets“ werden „dieses Jahr“ in AA nutzbar, also **bestehende Android-App-Widgets** (kein neues Car-API genannt) | Android Developers Blog |
| 13.10.2026 | 18.0 | keine Widgets live; `cielo_launcher` als Nachfolger von Coolwalk vorbereitet | 9to5Google, Android Sage |
| 21.11.2026 | 18.2 stabil | „Video und Widgets sind für später vorgesehen“ | Borncity |
| 01.12.2026 | 18.3 beta (18.3.164844) | `EarthPickerActivity` und `EarthCompanionActivity` exportiert, Widget belegt etwa ein Drittel neben der Karte, aber serverseitig noch aus | Android Sage |

Wichtig für Daniels Ziel:

* Die Widgets ersetzen nach allen Funden den Platz der Medien-/Seitenkarte, **nicht nachweislich die
  Wetterkachel**. Ob man damit die Wetteranzeige wegbekommt, ist offen. Die Wetterkachel selbst hat keinen
  bekannten Schalter, der einen anderen Inhalt hineinlegt; Drittanbieter-Apps bekommen im Coolwalk nur Navi-
  und Medienkarten (Car App Library).
* Weil Google normale App-Widgets wiederverwendet, ist ein **AppConnect+-Homescreen-Widget** (Glance bzw.
  AppWidget/RemoteViews) genau das, was AA anzeigen wird, sobald das Feature live ist. Das ist der einzige
  native Weg ohne Overlay und ohne Root.
* Die exakten Phenotype-Namen des Widget-Schalters standen in keiner Quelle. Sie sind jetzt aus der APK 18.3.165004 gelesen (Abschnitt 3a).

## 3a. Befund aus der APK: Android Auto 18.3.165004-release.daily (09.12.2026)

Quelle: apkm-Bundle von apkmirror (Versionscode 183165004, arm64, 05.12. gebaut/08.12. gepostet), von Daniel
geliefert. Statische Analyse der `classes*.dex` (androguard, Strings und Smali), nichts ausgeführt. Phenotype-Paket
laut `Laean.<clinit>`: **`com.google.android.projection.gearhead`** (Flag-Gruppen `CAR`, `GEARHEAD_ANDROID_PRIMES`).
Die Flag-Namen stehen genau so wie unten in `FlagOverrides.name`.

Klasse `Laecu` (Zugriff über Hüllklasse `Laect`, Dump in `Lduy.F`), Phenotype-Flags der Gruppe „CieloFeature“:

| Flag | Typ | Standard | Wirkung (aus dem Code) |
|---|---|---|---|
| `CieloFeature__earth_enabled` | bool | false | Hauptschalter der Widget-Funktion „Earth“ |
| `CieloFeature__earth_status` | String | "" | muss **`CAR.SYS`** sein, sonst aus |
| `CieloFeature__earth_dashboard_widget_combo_enabled` | bool | false | Dashboard + Widget gleichzeitig (`Lmsc.e`, nur wenn Earth aktiv) |
| `CieloFeature__earth_mini_dashboard_card_enabled` | bool | false | Mini-Dashboard-Karte (`Lmsc.h`, nur wenn combo aktiv) |
| `CieloFeature__earth_focus_enabled` | bool | false | Fokusverhalten, in `Ldgs.invoke` genutzt |
| `CieloFeature__earth_tilt` | long | 6 | Neigung/Layoutwert (`Lmsc.a`) |
| `CieloFeature__default_widgets_config` | String (base64, Proto) | siehe unten | vorbelegte Widgets |
| `CieloFeature__featured_widgets_config` | String (base64, Proto) | siehe unten | vorgeschlagene Widgets im Picker |
| `CieloFeature__use_draggable_dashboard`, `__dismissible_draggable_dashboard`, `__show_drag_handle_when_closed` (Standard true), `__drag_catchment_size_dp` (72), `__drag_handle_timeout_seconds` (5) | bool/long | – | ziehbares Dashboard (Shade) |
| `CieloFeature__cielo_status` | String | "" | `system_theme` schaltet Cielo-Verhalten (`Lelp.m`) |
| `CieloFeature__cielo_focus_enabled`, `__cielo_rail_nav_model` (0), `__cielo_startup_splash_screen_extra_delay_ms` (1000), `__cielo_onboarding_enabled_kill_switch` (Standard true) | – | – | neue Oberfläche „Cielo“ |
| `SystemUi__vertical_rail_widget_enabled`, `SystemUi__vertical_rail_widget_enabled_all` | bool | – | Widget in der senkrechten Leiste (Rail), anderes Feature |

**Freischaltbedingung** (Smali `Lmsc.d`, Offsets 0x00 bis 0x1f): Earth ist nur wirksam, wenn
`earth_enabled == true` **und** `earth_status == "CAR.SYS"` **und** `Build.VERSION.SDK_INT >= 37` (Android 17).
Ist eine der drei Bedingungen falsch, liefert die Methode 0. Folge: auf einem Handy mit Android 16 (API 36) bleibt
Earth trotz gesetzter Flags aus. Die Prüfung steht im Code, ob Google sie serverseitig zusätzlich lockert, ist offen.
Weitere Zweige (`Lmsc.g`) hängen an einem internen Eingabe-/Auto-Check (`Loab.q`), nicht an Flags.

**Ersetzt die Widget-Spalte die Wetterkachel? Ja, nach Datenlage.** `default_widgets_config` (base64-Proto,
dekodiert) enthält als vorbelegte Widgets: Samsung Wetter (`com.sec.android.daemonapp ... WeatherAppWidget`),
Samsung-Uhr, **Google Wetter `com.google.android.apps.weather.widget.CurrentForecastWidgetReceiver`** und
`com.android.alarmclock.AnalogAppWidgetProvider`. `featured_widgets_config`: Uhr, Google Wetter, Kontakte
(`SingleContactWidgetProvider`), Fotos, Google Home Favoriten (`FavoritesWidgetReceiver`). Das Standard-Widget
der Earth-Fläche ist also das Wetter-Widget; der Nutzer tauscht es im Picker (`EarthPickerActivity`,
`EarthCompanionActivity`, Einstellung `key_settings_customize_earth`) gegen ein anderes App-Widget, etwa das
AppConnect+-Widget `KompaktWidget`. Ob das Wetterkärtchen des heutigen Coolwalk damit verschwindet oder nur die
Spalte neben der Karte ersetzt wird, lässt sich statisch nicht zeigen, es braucht den Versuch am Handy.
Zusätzlich gibt es Strings `earth_dashboard_card`, `earth_minimized_card`, `EARTH_DASHBOARD_SHADE_*`.

Die Widget-Konfigs sind Protos (Feld 1 wiederholt: Paketname, Klassenname); eigene Widgets lassen sich also
über `default_widgets_config` vorbelegen (base64 des Protos mit `de.mib2mods.aafahrzeug` und
`de.mib2mods.aafahrzeug.widget.KompaktWidget`). Das Kodieren ist noch nicht umgesetzt.

## 4. Umsetzung in AppConnect+, falls das Pixel gerootet ist

Nur mit Daniels ausdrücklichem OK, nichts am Handy wird ohne Zustimmung verändert.

1. **APK lesen (kein Eingriff):** `adb shell pm path com.google.android.projection.gearhead`, `adb pull` der
   Base-APK, mit jadx nach den Flag-Namen des Earth/Car-widgets-Schalters suchen. Ergebnis hier dokumentieren.
2. **Werkzeugseite „AA-Flags (Root)“ in AppConnect+:** per libsu (`su`) eine Sicherung von `phenotype.db`
   auf den internen Speicher, dann
   `INSERT OR REPLACE INTO FlagOverrides(packageName,user,name,flagType,boolVal,committed) VALUES('com.google.android.projection.gearhead','',<flag>,0,1,0)`
   (bzw. `committed=1`, je nach GMS-Version beide Zeilen wie AA-Tweaker),
   anschließend `am force-stop com.google.android.gms` und `am force-stop com.google.android.projection.gearhead`.
3. **Rückweg:** Schaltfläche „Zurücksetzen“ löscht genau die eigenen Zeilen (`DELETE … WHERE name IN (…)`)
   und spielt notfalls die Sicherung zurück. Protokoll jeder Änderung in die App-Logs.
4. **Prüfung im Auto:** Erscheint im AA-Handy-Einstellungsmenü „Car widgets“/„Widget companion“? Wenn ja,
   AppConnect+-Widget auswählen.

Risiken mit Root: Bootloader-Entsperren löscht das Handy komplett; Play Integrity schlägt fehl (Google Wallet,
manche Banking-Apps); jedes AA-Update kann Flag-Namen ändern; der Server kann den Override überstimmen.

## 4a. Stand 09.12.2026: Root-Werkzeug eingebaut

Daniels Handy ist gerootet (AA 17.9, Test mit 18.3 beta geplant). AppConnect+ (ACP PR #3, Branch
`app/aa-flags-root`) hat unter Werkzeuge den Bereich „Android-Auto-Flags (Root)“
(`tools/PhenotypeFlags.kt`, `ui/AaFlagsSection.kt`). Ablauf wie in 4.: GMS/AA beenden, phenotype.db samt
-wal/-shm sichern, Arbeitskopie mit der App-eigenen SQLite bearbeiten (kein sqlite3-Binary nötig),
zurückschreiben, Besitzer und SELinux-Kontext wiederherstellen. flagType, user und packageName werden aus der
Server-Zeile in `Flags` übernommen; fehlt sie, wird der Typ nach dem Wert geraten.

Zusätzlich „Flags suchen“ (nur lesen): listet Namen aus `Flags` für AA, die Begriffe wie widget/earth/weather
enthalten, damit die Namen ohne APK-Zerlegung am Gerät gefunden werden. Die Flag-Liste ist ab 09.12. mit den Earth-Flags aus 3a vorbelegt (earth_enabled, earth_status=CAR.SYS; combo und mini-card als Kommentarzeilen).
Ungeprüfte Annahmen: Wert der Spalte `committed` (0), flagType-Ratewerte (0 Zahl, 1 Bool, 3 Text), und ob GMS
die Datei nach dem Zurückschreiben ohne Neustart neu liest. Kein Release, keine neue APK ohne Daniels Auftrag.

## 5. Empfehlung und nächste Schritte

* **Ohne Root (wahrscheinlich):** AppConnect+-Homescreen-Widget jetzt bauen (Fahrzeugwerte kompakt, gleiche
  Daten wie das Dashboard). Es funktioniert sofort auf dem Handy-Homescreen und erscheint in AA, sobald Google
  „Car widgets“ freischaltet. Die AA-Wetterkachel bleibt bis dahin, wie sie ist.
* **Mit Root:** zusätzlich Schritt 4.1 (Flag-Namen aus der APK), dann die Root-Werkzeugseite.
* Offen: Ist das Pixel 8 Pro gerootet? Welche AA-Version ist installiert (stabil 18.2 oder Beta 18.3)?

Quellen: [Android Authority 30.04.2026](https://www.androidauthority.com/android-auto-widgets-3662452/),
[Android Authority 29.10.2025](https://www.androidauthority.com/android-auto-home-screen-widgets-3611109/),
[Android Authority „AA Experiments“ 02.11.2026](https://androidauthority.com/android-auto-aa-experiments-hidden-flags-3730593),
[Android Developers Blog 19.05.2026](https://android-developers.googleblog.com/2026/05/android-for-cars-unifying-platforms-premium-experiences.html),
[9to5Google 29.10.2025](https://9to5google.com/2025/10/29/android-auto-prepares-support-for-app-widgets-as-latest-updates-roll-out-gallery/),
[9to5Google 13.10.2026](https://9to5google.com/2026/10/13/android-auto-18-0-update-starts-rolling-out-continues-to-gear-up-for-redesign/),
[Android Sage 18.0](https://www.androidsage.com/2026/10/13/major-android-auto-18-beta-new-ui-overhaul/),
[Android Sage 18.3](https://www.androidsage.com/2026/12/01/android-auto-18-3-update/),
[Borncity 18.2](https://borncity.com/news/android-auto-18-2-google-startet-rollout-fuer-alle-regulaeren-nutzer/),
[AA-Tweaker](https://github.com/shmykelsa/aa-tweaker).
