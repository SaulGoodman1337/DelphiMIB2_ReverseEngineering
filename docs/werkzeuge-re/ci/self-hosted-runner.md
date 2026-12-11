# Eigene CI-Worker (self-hosted GitHub-Actions-Runner)

Thread „Builds auf eigene CI-Worker umstellen“, Start 10.12.2026 13:47 MEZ.
Ziel: Builds (vor allem das Dongle-Buildroot-Image) deutlich beschleunigen, indem sie auf
Daniels eigenen Runnern mit dauerhaften Caches laufen statt auf `ubuntu-latest`.

## 1. Bestandsaufnahme 10.12. 13:48 MEZ

Die REST-Liste `repos/{repo}/actions/runners` ist aus der Cloud-Sitzung gesperrt (Proxy 403).
Deshalb Prüflauf: Workflow `ci-runner-probe.yml` auf Branch `ci/runner-probe` im Repo
DelphiMIB2_AppConnectPlus, 4 Matrix-Jobs mit `runs-on: self-hosted`, Lauf 48549473763.

Ergebnis:

| Feld | Wert |
|---|---|
| Runner | `ghjit-sg1337-960`, `-961`, `-962`, `-963` (4 gleichzeitig) |
| Art | JIT-Runner (Just-in-time, je Job frisch registriert, Präfix `ghjit-`), Gruppe `Default` |
| Runner-Version | 2.339.0 |
| Labels | mindestens `self-hosted` (weitere unbekannt) |
| Annahme | alle 4 Jobs innerhalb von ~1:40 min nach Push angenommen |
| **Fehler** | `##[error]/usr/local/lib/gh-jit/job-started is not a valid path to a script. Make sure it ends in '.sh', '.ps1' or '.js'.` |

**Bedeutung des Fehlers:** Der Runner hat einen „job started hook“ konfiguriert
(Umgebungsvariable `ACTIONS_RUNNER_HOOK_JOB_STARTED`, meist in der `.env` des Runners oder in
der Vorlage, die der JIT-Starter verwendet). Der Actions-Runner führt Hook-Skripte nur aus,
wenn die Dateiendung den Interpreter festlegt (`.sh` → bash, `.ps1` → pwsh, `.js` → node).
`/usr/local/lib/gh-jit/job-started` hat keine Endung, deshalb bricht **jeder** Job vor dem
ersten Schritt ab. Damit ist derzeit kein Workflow auf den eigenen Runnern lauffähig, und
Kerne/RAM/Platte/Werkzeuge der Runner konnten noch nicht ausgelesen werden.

**Behebung (auf dem Runner-Host / in der JIT-Vorlage):**
```sh
mv /usr/local/lib/gh-jit/job-started /usr/local/lib/gh-jit/job-started.sh
chmod +x /usr/local/lib/gh-jit/job-started.sh
# und überall, wo der Pfad gesetzt wird (Runner-.env, systemd-Unit, JIT-Starter):
ACTIONS_RUNNER_HOOK_JOB_STARTED=/usr/local/lib/gh-jit/job-started.sh
```
(Gleiches gilt für einen eventuellen `ACTIONS_RUNNER_HOOK_JOB_COMPLETED`.)
Alternativ die Variable entfernen, falls der Hook nicht gebraucht wird.

Geprüft und ausgeschlossen: Der Desktop-Commander-Rechner `optolink-splitter`
(Proxmox-LXC, Debian 13, 6 Kerne, 15 GiB) ist **nicht** der Runner-Host (kein `/usr/local/lib/gh-jit`).

### Prüflauf 2 (10.12. 14:10 MEZ, Lauf 48552951920)

Daniel hat den Hook umbenannt; `job-started.sh` wird jetzt ausgeführt. Er lehnt aber jeden
Job ab: `gh-runner-dispatch: Job abgelehnt: keine Regeln (/etc/gh-jit/policy fehlt)`.
Der Hook (Daniels eigener Dispatcher) erwartet eine Regeldatei `/etc/gh-jit/policy` auf den
JIT-Maschinen bzw. in deren Vorlage, die festlegt, welche Repos/Workflows/Ereignisse laufen
dürfen. Ohne sie läuft weiterhin kein Job. Benötigt für dieses Projekt: Repo
`SaulGoodman1337/DelphiMIB2_AppConnectPlus` (Ereignisse `push`, `workflow_dispatch`, kein
`pull_request` aus Forks), Branches `main` und eigene Arbeitsbranches; später ggf. `buildroot`.

### Prüflauf 3 (10.12. 14:55 MEZ, Re-run, Lauf 48552951920 Versuch 4) – Runner laufen

Daniel hat die Dienst-Vorlage korrigiert (`gh-runner-dispatch: Job erlaubt (…, push)`).

| Feld | Wert |
|---|---|
| Maschine | Proxmox-LXC `ghjit-sg1337-96x` (JIT, je Job frisch), Debian 13 trixie, Kernel 7.0.14-pve |
| Host-CPU | Intel Core i5-14400 (16 Threads); **pro Runner 6 Kerne** (`nproc`=6, `nproc --all`=16) |
| RAM | **6 GiB, kein Swap**; `/tmp` tmpfs (zählt gegen das Speicherlimit) |
| Platte | 50 GB ZFS (`rpool/data/subvol-96x-disk-0`) |
| Cache | `/cache` dauerhaft, `CI_CACHE_DIR=/cache`, Quelle laut `mount` `rpool/ROOT/pve-1` (Root-Dateisystem des Proxmox-Hosts, 466 GB frei) |
| Werkzeuge | git, make, python3, docker 26.1 (User in Gruppe docker), zstd, rsync, cpio, wget, curl, sudo ohne Passwort; **fehlen:** gcc/g++, cmake, java, cargo, ccache, bc, gh |
| Labels | `self-hosted` (weitere nicht nötig) |

Risiko: `/cache` liegt auf dem Root-Dateisystem des Hosts; volllaufender Cache füllt den Host.
Empfehlung an Daniel: eigenes ZFS-Dataset mit Quota (z. B. 100 GB).

## 2. Ausgangswerte auf ubuntu-latest (vorher)

Erfolgreiche Läufe im ACP-Repo bis 10.12. 12:00 UTC, Dauer = `updated_at − run_started_at`:

| Workflow | Läufe | Median | Min | Max |
|---|---|---|---|---|
| build-dongle | 3 | 64,7 min | 64,2 | 65,7 |
| build-dongle-mainline | 2 | 53,6 min | 44,9 | 53,6 |
| App APK (AppConnect+) | 69 | 3,2 min | 2,1 | 4,1 |
| fw-vze-weact | 4 | 3,1 min | 2,6 | 3,2 |
| gst-qnx | 1 | 3,0 min | – | – |
| build-sd | 19 | 1,4 min | 1,1 | 4,5 |
| build-blobs | 8 | 1,1 min | 0,6 | 1,4 |

Folgerung: Nennenswerten Gewinn gibt es nur bei den beiden Dongle-Builds (Buildroot baut bei
jedem Lauf Toolchain, Kernel, Rust/aa-proxy-rs und alle Pakete neu). Alle anderen Workflows
dauern 1–4 min, davon ist ein großer Teil Checkout/Setup; dort bringt ein eigener Runner
höchstens Sekunden bis eine Minute.

## 3. Umsetzung (ACP-Branch `ci/self-hosted`)

- `build-dongle.yml`, `build-dongle-mainline.yml`: `runs-on: ${{ fromJSON(vars.CI_RUNNER_DONGLE || '["self-hosted"]') }}`.
  Rückfall auf GitHub: Repo-Variable `CI_RUNNER_DONGLE` = `"ubuntu-latest"` (mit Anführungszeichen, JSON).
  Automatischer Offline-Rückfall geht mit dem Workflow-Token nicht (Runner-Liste braucht Admin-PAT).
- Schritt „Werkzeuge auf eigenem Runner“ installiert `gh` (Nummernvergabe, Release).
- „Platz schaffen“ nur auf GitHub-Runnern.
- `build-dongle.yml` neue Eingabe `release` (ja = Standard wie bisher, nein = Prüfbau mit .swu als Artefakt).
- `.github/scripts/br-build.sh`: auf GitHub unverändert `docker-dev.sh <board> --rmwork`; auf eigenen Runnern:
  - `BR2_DL_DIR` = `/cache/buildroot/dl` (7,2 GB nach dem ersten Lauf)
  - `BR2_CCACHE=y`, `BR2_CCACHE_DIR` = `/cache/buildroot/ccache` (0,6 GB, max 20 GB), `BR2_CCACHE_USE_BASEDIR`
  - `BR2_JLEVEL` und `make -j` = `nproc` (6) statt `nproc --all` (16 Host-Threads → OOM-Gefahr bei 6 GiB)
  - **dauerhaftes `output/`** je Board und Kanal unter `/cache/buildroot/output/<board>-<tag>` (6,7 GB),
    Sperre per `flock` (zwei Läufe derselben Variante warten aufeinander)
  - `br-keys.py` bildet Inhalts-Hashes: globaler Schlüssel (Buildroot-Commit, br-patches, defconfigs,
    Board-Skripte, Liste der Overlay-Dateien, …) → bei Änderung kompletter Neubau; Paket-Schlüssel
    (`external/package/<p>`, `external/patches/<p>`, `external/board/*/patches/<p>`, Kernel-Config → `linux`)
    → `make <p>-dirclean` für das Paket **und alle abhängigen** (`<p>-show-recursive-rdepends`).
    Overlay-Inhalte werden ohnehin bei jedem Bau neu kopiert, nur gelöschte Overlay-Dateien erzwingen Neubau.
  - alle Arbeitskopie-mtimes auf 2000-01-01 (sonst konfigurieren kconfig-Pakete wie linux/uboot bei jedem
    frischen Checkout neu; Änderungen erkennt der Inhalts-Hash)
  - Schlüsseldatei wird nur nach erfolgreichem Bau geschrieben; fehlgeschlagener Bau → nächster Lauf Vollbau
  - Kanal `stabil` baut immer sauber (`BR_INKREMENT=nein`), eigener Ordner `<board>-stabil`

## 3a. Ursprünglicher Plan


1. Prüflauf wiederholen → Kerne, RAM, Platte, Werkzeuge, persistente Pfade dokumentieren.
2. **JIT = flüchtig:** Jeder Job bekommt eine frische Maschine. Ein dauerhafter
   Buildroot-`dl/`-Ordner, ccache und cargo-Cache helfen nur, wenn die JIT-Vorlage ein
   **persistentes Verzeichnis** einhängt (z. B. Bind-Mount/NFS `/srv/ci-cache`). Ohne das bleibt
   nur `actions/cache` (10-GB-Grenze pro Repo, Hoch-/Runterladen über Daniels Leitung).
3. Dongle-Workflows: `BR2_DL_DIR=/srv/ci-cache/br-dl`, `BR2_CCACHE=y` mit
   `BR2_CCACHE_DIR=/srv/ci-cache/ccache`, `CARGO_HOME=/srv/ci-cache/cargo`; optional
   persistentes `output/` je Variante (inkrementell, mit `make <pkg>-dirclean` bei Paketänderung).
4. Runner-Wahl per Repo-Variable `CI_RUNNER` (JSON, z. B. `["self-hosted","linux"]`), Vorgabe
   `ubuntu-latest`: `runs-on: ${{ fromJSON(vars.CI_RUNNER || '"ubuntu-latest"') }}`. Ein
   automatischer Rückfall bei Offline-Runnern ist mit dem GITHUB_TOKEN nicht möglich (die
   Runner-Liste braucht einen PAT mit Admin-Recht); die Variable ist der Schalter.
5. Sicherheit (ACP ist öffentlich): Kein Workflow mit `pull_request`-Auslöser auf self-hosted
   (`fw-vze-weact.yml` bleibt für PRs auf ubuntu-latest), zusätzlich Job-Bedingung
   `github.event.pull_request.head.repo.full_name == github.repository`; Repo-Einstellung
   „Require approval for all outside collaborators“ aktivieren.
6. Messung vorher/nachher (Kaltstart mit leerem Cache und Warmstart) in Abschnitt 4.

## 4. Messung nachher (10.12., eigene Runner)

Gesamtdauer des Laufs (Start bis Ende), in Klammern reiner Buildroot-Schritt:

| Lauf | build-dongle | build-dongle-mainline |
|---|---|---|
| GitHub ubuntu-latest (Median vorher) | 64,7 min (56,6) | 53,6 min (56,5) |
| eigener Runner, kalt, beide parallel | 56 min | 51 min (48) |
| eigener Runner, nur ccache warm, parallel | 49 min (46) | 49 min (42) |
| eigener Runner, output/ wird erstmals gefüllt, allein | 37 min (34) | – |
| **eigener Runner, inkrementell, keine Änderung** | **3,9 min (< 1)** | – |
| **eigener Runner, inkrementell, nur aa-proxy-rs geändert** (dirclean aa-proxy-rs) | **9,9 min (7)** | – |

Warum ccache allein wenig bringt (Paketzeiten aus den `>>>`-Zeitstempeln, warmer Lauf): aa-proxy-rs
(Rust, cargo) 9 min, linux 2–5 min, danach viele Host-Pakete mit je 1–2 min, deren Zeit größtenteils in
seriellen `configure`-Läufen steckt (ccache hilft dort nicht). 68 % ccache-Treffer sparen nur ~7 min.
Der eigentliche Hebel ist das dauerhafte `output/`: unverändert nur Overlay, Rootfs, Image (< 1 min);
Container-Bau (1,2 min, Docker-Image ist in der JIT-LXC jedes Mal neu) und Checkout machen den Rest.

Image-Prüfung: Prüfbau-Artefakte (gezippte .swu) Vollbau 27 524 475 / 27 525 421 / 27 525 035 B,
inkrementell 27 524 544 B (Unterschied nur Zeitstempel/Kennung).

Stand 10.12. 23:10 MEZ:
- Live-Prüfung 22:54 (Lauf 48656399861): alle 4 Runner nehmen Jobs wieder an; `/cache` ist jetzt
  `rpool/ci-cache[/SaulGoodman1337__DelphiMIB2_AppConnectPlus]`, **Quota 100 GB**, 15 GB belegt (Caches
  übernommen); weiter 6 Kerne, 6 GiB, kein Swap. Der Lauf 48606367508 von 18:37 wurde abgebrochen.
- Dirclean-Test (Lauf 48656732849, Submodul temporär auf buildroot `ci-inkrement-test` = nur Kommentar in
  `aa-proxy-rs.mk`): „dirclean: aa-proxy-rs“, nur dieses Paket neu, 9,9 min gesamt, Image 27 524 079 B.
- Install-Race in dbus (Lauf 48598795031) → zweiter Versuch mit `-j1` in br-container.sh.
- **Gemergt: ACP main 1847dd5** (`[skip ci]`). Ab jetzt laufen build-dongle und build-dongle-mainline auf
  den eigenen Runnern; Rückfall per Repo-Variable `CI_RUNNER_DONGLE` = `"ubuntu-latest"`.
- buildroot-Branch `ci-inkrement-test` ließ sich aus der Sitzung nicht löschen (Push abgewiesen); kann weg.
- Anforderungen an die Infrastruktur: [anforderungen-infrastruktur-20261210.md](anforderungen-infrastruktur-20261210.md).

Kleine Workflows (App 3,2 min, SD 1,4 min, Blobs 1,1 min, gst 3 min, fw-vze 3 min) bleiben auf
`ubuntu-latest`: dort ist Android-SDK/Java/Toolchain vorinstalliert, auf den JIT-LXC müsste jeder Lauf
sie erst laden; Gewinn höchstens Sekunden, Risiko Mehrzeit. `fw-vze-weact.yml` hat zudem einen
`pull_request`-Auslöser und darf ohnehin nicht auf eigene Runner.


## 5. Kleine Workflows auf Vorlage „klein“ (11.12.2026, ACP main 6559c95)

Auftrag Daniel (aus dem Infrastruktur-Projekt): build-sd, build-blobs, gst-qnx, app-apk auf
`[self-hosted, klein]`, Image-Cache per `docker save/load` nach `/cache/images`, Rückfall prüfen.

**Vorlage „klein“ (Prüflauf 48749752990, 09:59 MEZ):** 4 Kerne (nproc), 6 GiB RAM + **4 GiB Swap**, JDK 17
(`JAVA_HOME=/usr/lib/jvm/temurin-17-jdk-amd64`), `ANDROID_HOME=/opt/android-sdk`, Gradle 8.9 in
`/opt/gradle-8.9`, `GRADLE_USER_HOME=/cache/gradle`, `RUNNER_TOOL_CACHE=/cache/_tool`, clang-18/lld, gcc 14,
bison/flex, i386-libc, `gh`, `bc`. Es fehlt: cmake, ninja, cargo, `unzip`-Wrapper stört nicht.

**Umstellung:** `runs-on: ${{ fromJSON(vars.CI_RUNNER_KLEIN || '["self-hosted","klein"]') }}` in build-sd,
build-blobs (2 Jobs), gst-qnx, qnx-probe, app-apk. Rückfall von Hand: Repo-Variable `CI_RUNNER_KLEIN` =
`"ubuntu-latest"` (JSON-String mit Anführungszeichen). Dongle-Workflows: `CI_RUNNER_DONGLE`.
- `.github/scripts/ensure-pkgs.sh`: installiert nur fehlende apt-Pakete (kein `apt-get update` mehr, wenn alles da ist).
- app-apk: `setup-java`/`setup-gradle` nur auf GitHub-Runnern; eigener Runner nutzt JDK/Gradle/SDK der Vorlage.
- build-sd: neue Eingabe `release` (ja/nein) für Prüfbauten ohne Release (ZIP als Artefakt).
- Kein Workflow hat einen `pull_request`-Auslöser auf eigenen Runnern; Dispatcher lässt Fork-PRs ohnehin nicht zu.

**Befunde auf Debian 13 (alle behoben):**
1. `pip install` gesperrt (PEP 668) → build-blobs installiert `unicorn` mit `--break-system-packages --target $RUNNER_TEMP/pylib`.
2. Keine Locale: `javac` fällt auf US-ASCII, Umlaute/° in `aacar/Component.java` scheitern → `LC_ALL=C.UTF-8` als Workflow-Env und `javac -encoding UTF-8` in `features/aa-hmi-ext/build.sh`. (Vorlage sollte zusätzlich `LANG=C.UTF-8` setzen.)
3. Python 3.13 ohne `distutils` → GLib-2.56-`gdbus-codegen` bricht ab → `python3-setuptools` (liefert distutils) in gst-qnx; gehört in die Vorlage.

**Ausgabe-Vergleich eigener Runner gegen ubuntu-latest (gleicher Quellstand):**
- build-blobs (`aa-blobs`): alle Dateien **bytegleich** (Debian clang 18.1.8 = Ubuntu-Ergebnis).
- build-sd: ZIP-Inhalt gleich bis auf Paketnummer/VERSION/SHA256SUMS, zufälliges `ssh/password` und die
  **HMI-Jar** `TestInterface-H29.319.115.jar` (631 684 B hosted, 631 575 B eigener Runner): reine
  Konstantenpool-Reihenfolge von javac (Patchstand OpenJDK 17.0.21 Debian gegenüber Temurin); keine `java/util/Objects`-
  Aufrufe in beiden. Die Jar ist also zwischen Runnern **nicht bitgleich**, funktional gleich. Da boot.sh die Jar-Größe
  gegen `sizes.txt` desselben Pakets prüft, ist das unkritisch; Stabil-Freigabe baut ohnehin neu.

**Laufzeiten (Lauf, ohne Wartezeit), GitHub → eigener Runner:** app-apk 3,8 → 3,5 min; build-sd 1,5 → 0,7 min;
build-blobs 2,2 → 1,3 min; gst-qnx 2,9 → 3,3 min; qnx-probe 0,4 → 0,1 min.
**Wartezeit bis Jobstart** auf eigenen Runnern 26–340 s, wenn viele Jobs gleichzeitig kommen (nur 4 JIT-Runner,
je Job frischer Container); auf GitHub 2 s. Fazit: Die kleinen Workflows gewinnen höchstens Sekunden bis eine halbe
Minute Laufzeit, verlieren bei Überlast Wartezeit. Nutzen: keine GitHub-Minuten, `/cache`-Warmhaltung (Gradle, Tool-Cache).

**Docker-Image-Cache (`.github/scripts/br-image.sh`, Punkt 6 der Anforderungen):** Schlüssel = Hash aus Dockerfile
+ UID/GID, Datei `/cache/images/aaproxybr-<key>.tar.zst` (≈ 200 MB, nur die 3 neuesten bleiben). Test (Lauf 48753419524):
Bau + Sicherung 53 s, danach `docker rmi` und Laden aus dem Cache **5 s**. In build-dongle und build-dongle-mainline eingebaut
(GitHub-Runner: weiter `docker-dev.sh build`).

### Automatischer Rückfall auf GitHub (Daniels Dienst, >5 min offline) – Schnittstelle und Testverfahren

Was die Workflows erwarten: `runs-on` wird **beim Einreihen des Jobs** aus den Repo-Variablen `CI_RUNNER_KLEIN` und
`CI_RUNNER_DONGLE` berechnet (leer = eigene Runner). Der Dienst kann den Rückfall daher nur über diese Variablen
(Wert `"ubuntu-latest"`, JSON) oder durch Abbrechen und Neustarten bereits wartender Läufe herbeiführen; ein
bereits eingereihter Job mit Label `self-hosted` wechselt nie von selbst den Runner-Typ. Wie der Dienst es macht, kann ich
von hier aus nicht prüfen (kein Zugriff auf Variablen-API/Dienst, Actions-Pfade sind für die Sitzung gesperrt).

Testverfahren (ca. 10 min, ohne Release, harmlos): 1) JIT-Bereitstellung/Runner-Dienst anhalten, 0 Runner online.
2) `qnx-probe` auf main starten (Actions → qnx-probe → Run workflow). 3) Erwartung: Job bleibt bis ca. 5 min
`queued`; danach setzt der Dienst die Variablen (oder bricht ab und startet neu), der Job läuft mit
`runner_name = GitHub Actions N`. 4) Dienst wieder starten, Variablen prüfen (zurück auf leer/gelöscht), nochmal
`qnx-probe` → Runner `ghjit-sg1337-96x`. Unklar ist, ob der Dienst die Variablen **zurücksetzt**; sonst bleibt alles
auf GitHub, bis jemand sie löscht.

## 6. Zielzustand Runner und Workflow-Anbindung (11.12.2026, ACP main ac0e7c5)

Vorgabe Daniel (Infrastruktur-Projekt): Label `gross` (2 parallel, je 8 vCPU, 12 GiB + 8 GiB Swap) für build-dongle
und build-dongle-mainline, Label `klein` (3 parallel, je 2 vCPU, 4 GiB + 2 GiB Swap) für app-apk, build-sd,
build-blobs, gst-qnx, qnx-probe. Der Runner-Dienst setzt die Repo-Variablen selbst:
`CI_RUNNER_DONGLE` = `["self-hosted","gross"]` und `CI_RUNNER_KLEIN` = `["self-hosted","klein"]`. Ist der Dienst
nicht bedienbar (Job wartet > 5 min), setzt er sie auf `"ubuntu-latest"`, startet wartende Läufe neu und stellt
sie danach zurück. Die Vorlage enthält inzwischen u. a. gh, git-lfs, bc, i386-Libs, clang/lld/llvm-18,
python3-setuptools, Temurin 17, Gradle 8.9, Android-SDK 34, `LANG=C.UTF-8`; das Buildroot-Docker-Image nicht.

Umsetzung in den Workflows: `runs-on: ${{ fromJSON(vars.CI_RUNNER_KLEIN || '"ubuntu-latest"') }}` (klein) und
`${{ fromJSON(vars.CI_RUNNER_DONGLE || '"ubuntu-latest"') }}` (Dongle). Ist die Variable nicht gesetzt, läuft alles
auf GitHub (Fallback jetzt `ubuntu-latest` statt `self-hosted`; vorher hing ein Job ohne Runner in der Warteschlange).
Prüflauf mit nicht gesetzten Variablen (qnx-probe, build-sd ohne Release, build-blobs auf Branch `ci/runner-vars`):
alle drei grün auf `GitHub Actions N`, also trägt der Fallbackpfad. Der Pfad mit gesetzten Variablen wird erst
getestet, wenn der Dienst sie setzt.

Image-Cache (`.github/scripts/br-image.sh`): Datei `/cache/images/aaproxybr-<Hash aus Dockerfile + UID/GID>.tar.zst`;
fehlt sie, wird gebaut und gesichert (`docker save | zstd`), alle Dateien anderer Staende werden gelöscht.

Nicht im Repo: Hostnamen, IPs, Webhooks der Infrastruktur (öffentliches Repo).

Offen, wartet auf Daniels Meldung: (4) Löschen der Test-Branches `ci/image-test`, `ci/klein`, `ci/klein-gh`,
`ci/runner-probe`, `ci/self-hosted`, `ci/skel-probe` (**nicht** `ci/app-build`, `ci/dash-preview`) nach dem Backup-Bundle;
(5) Rückfalltest mit `qnx-probe`: Dienst aus → muss auf GitHub laufen, Dienst an → muss auf `ghjit-*` laufen.
