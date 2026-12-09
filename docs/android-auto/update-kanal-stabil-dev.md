# Update-Kanal Stabil/Dev und Changelog in AppConnect+

Stand 09.12.2026, Thread „Update-Kanal stabil/dev in der App wählen“. Code im Repo
DelphiMIB2_AppConnectPlus (App 1.0.44), technische Kurzfassung dort in `app/android/README.md` 3.1a.

## Anforderungen (Daniel, 09.12.2026)
1. In der App nach stabilen und Dev-Updates filtern, für die App und für SD-Pakete.
2. Ein Dev-Update gehört zum Dev-Kanal, bis Daniel sagt, dass es stabil ist.
3. Wechsel Stabil → Dev und zurück muss funktionieren.
4. Ausführlicher Changelog in der App, Quelle ist der Text der GitHub-Releases.

## Entscheidungen und Begründung

**Kanal als Markierung am Release, nicht als eigener Tag.** Ein Bau erzeugt genau ein Release
(`app-v<version>` bzw. `sd-<n>-<datum>`) mit der Zeile `Kanal: dev` und dem GitHub-Flag prerelease.
Die Freigabe (Workflow `release-kanal`) ändert nur Kanalzeile, Flag und Titel. Vorteil: die
freigegebene Datei ist bitgleich mit der getesteten (keine zweite APK mit anderem Hash), und die
versionCode bleibt gleich, sodass ein Dev-Nutzer bei der Freigabe nichts neu installieren muss.
Verworfen: getrennte Tags `app-dev-…`/`app-v…` (doppelte Dateien, versionCode-Konflikt beim Wechsel).

**Dev zeigt alles, Stabil nur Stabiles.** Weil jede stabile Version vorher dev war, kann der
Dev-Kanal nie hinter Stabil zurückfallen; ein Dev-Nutzer bekommt deshalb auch stabile Stände.

**Rückwechsel App braucht Neuinstallation.** versionCode = a·10000+b·100+c (build.gradle). Der
PackageInstaller einer normalen App lehnt eine kleinere versionCode ab
(`INSTALL_FAILED_VERSION_DOWNGRADE`); `SessionParams.setRequestDowngrade` greift nur für
System-Apps oder debuggable-Pakete. Deshalb zwei Wege: warten (eine Version ≥ der installierten
wird stabil, dann normales Update ohne Datenverlust) oder Neuinstallation mit Einstellungs-
Sicherung (JSON + APK nach Download/AppConnectPlus über MediaStore, Deinstallationsdialog über
`ACTION_UNINSTALL_PACKAGE` mit `REQUEST_DELETE_PACKAGES`, danach Import per Dateiauswahl). Der
Import nach der Neuinstallation läuft über SAF, weil eine neu installierte App die MediaStore-
Dateien der alten Installation nicht mehr besitzt und ab Android 13 keine allgemeine
Leseberechtigung für JSON/APK in Downloads bekommt.

**Rückwechsel SD ist ein normales Angebot.** delphi.sh v2.1 tauscht jedes Paket mit Probelauf und
automatischem Rückfall, unabhängig von der Paketnummer. Ist der Kanal stabil und der Kartentag als
Dev-Release bekannt, bietet die App beim Verbinden das neueste stabile Paket an. Unbekannte Karten-
stände (eigene Baue, nicht in der Release-Liste) werden nicht abwärts angeboten.

**Changelog-Quelle.** App: `app/android/CHANGELOG.md`, `app-apk.yml` setzt alle Abschnitte seit
dem vorigen `app-v…`-Release in den Release-Text (so stehen auch nie veröffentlichte Prüfbau-
Versionen wie 1.0.42/1.0.43 im nächsten Release). SD: `build-sd.yml` nimmt die Zeilen, die seit
dem vorigen sd-Tag in `sd-karte/CHANGELOG.txt` dazugekommen sind (`git diff <tag>..HEAD`, Checkout
mit `fetch-depth: 0`). Die App blendet die Kopfzeilen Kanal/Paket/AA-Variante/SHA aus und zeigt im
Update-Dialog den Sammel-Changelog aller Stände zwischen installiert/Karte und Angebot.

## Bestand und Übergang
- Alte SD-Releases bis SD-68 tragen `Kanal: test` → zählen als dev. Alte `app-v…` bis 1.0.41 haben
  keine Kanalzeile und kein prerelease → stabil. Ihr Text bleibt kurz (kein Nachtrag).
- Apps vor 1.0.44 kennen keine Kanäle und bieten jedes `app-v…` an, also auch 1.0.44 (dev). Das ist
  der Einstieg; ab 1.0.44 gilt der gewählte Kanal.
- Standard in der App: beide Kanäle dev (der alte Schalter „Test“ war standardmäßig an).

## Drittes Produkt: Dongle-Image (Daniel, 09.12.2026 22:26)
Das aa-proxy-Image für den AAWireless CS317 (Buildroot-Board `aaw1-cs317`) ist neben App und SD-Paket das dritte Produkt.
- Quelle: Fork `SaulGoodman1337/buildroot`, Branch main, im ACP-Repo als Submodul `dongle/buildroot` eingebunden (ACP main bd0b070). Der Submodul-Zeiger legt fest, welcher Stand gebaut wird; vor jedem Bau wird er gebumpt und `dongle/CHANGELOG.txt` ergänzt.
- Bau: `.github/workflows/build-dongle.yml` (nur workflow_dispatch, Eingaben `nummer`, `quelle`, `kanal`). Er baut im Docker-Container von aa-proxy/buildroot (`docker-dev.sh aaw1-cs317`), Dauer ca. 1–2 h, und legt das Release `dongle-<n>-<yyyyMMdd>` mit Asset `aaw1-cs317-dongle-<n>.swu` an. Kein Download mehr über Artifacts (nur das Bau-Log bleibt Artifact).
- Release-Text: Kopfzeilen `Kanal: dev|stabil`, `Paket: Dongle-<n>`, `SWU-SHA-256: <hex>`, danach der Changelog aus `dongle/CHANGELOG.txt` (über `release_notes.py`). Die App prüft die SHA-256 vor dem Flashen.
- Kanäle wie bei SD: jeder neue Bau ist dev (prerelease). Stabil nur auf Daniels Wort über `release-kanal.yml` mit `dongle-<n>-<datum>:stabil`; das löst einen eigenen Stabil-Bau aus derselben Quelle aus, ohne Testwerkzeug (`BR2_PACKAGE_IPERF3=n`).
- Flashen aus der App (nächste App-Version nach 1.0.48, App-Thread): installierte Version über GET `/version` (Rückwärtsbrücke 9999 → Dongle :80), Upload über Brücke 9997 → swupdate-Webserver :8080 oder direkt `http://10.0.0.1:8080` im Dongle-WLAN. swupdate schreibt die inaktive Partition; U-Boot fällt über `altbootcmd` zurück, falls der neue Stand nicht bootet.
- Sammelbau: Der Paket-Thread führt das Dongle als dritten Posten; erster Lauf Dongle-1 (dev, buildroot 80636a4) ist Run 48409858983.

## Offene Punkte
- Gerätetest durch Daniel (Prüfplan im Backlog).
- Ausführliche Release-Texte entstehen erst ab den nächsten Bauten.
