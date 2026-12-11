# Anforderungen an die CI-Infrastruktur (für Daniels Infrastruktur-Thread)

Stand 10.12.2026, 23:00 MEZ. Grundlage: Prüfläufe auf `ghjit-sg1337-960..963` (zuletzt Lauf 48656399861,
22:54 MEZ) und Messungen der Dongle-Builds (Details: [self-hosted-runner.md](self-hosted-runner.md)).

**Ist-Stand (live geprüft 22:54):** 4 JIT-LXC, Debian 13, je 6 Kerne von 16 Host-Threads (i5-14400),
6 GiB RAM, **kein Swap**, 50 GB ZFS-Root, `/cache` = `rpool/ci-cache` mit Unterordner je Repo
(`SaulGoodman1337__DelphiMIB2_AppConnectPlus`), **Quota 100 GB** (15 GB belegt), schreibbar.
Docker, sudo ohne Passwort. Es fehlen gcc, Java, Rust, `gh`, `bc`, clang. Alle 4 nehmen Jobs an.

**Wo die Zeit steckt (build-dongle):** GitHub 64,7 min · eigener Runner Vollbau 37 min (Rust aa-proxy-rs
9 min, Kernel 2–5 min, Rest viele Host-Pakete mit seriellem `configure`) · inkrementell ohne Änderung
3,9 min, davon Docker-Image-Bau 1,2 min, Checkout + Submodul 0,5 min, Buildroot < 1 min.

Priorität: **P1** = großer Gewinn/Stabilität, **P2** = spürbar, **P3** = nice to have.

| # | Prio | Anforderung | Begründung | Erwarteter Gewinn |
|---|---|---|---|---|
| 1 | P1 | **RAM 12–16 GiB** für den Runner, der Dongle-Builds bekommt, plus **4–8 GiB Swap** (oder zram) in allen Runnern | rustc/LTO für aa-proxy-rs und der Kernel-Link brauchen je mehrere GiB; bei 6 GiB ohne Swap muss ich die Jobzahl auf 6 drosseln, ein OOM bricht den Lauf ab und erzwingt den nächsten Vollbau (≈ 37 min) | Stabilität; erlaubt mehr Parallelität (siehe 2) |
| 2 | P1 | **Großer Runner für Buildroot: 10–12 Threads** (P-Kerne bevorzugt), eigenes Label z. B. `buildroot`; dafür die übrigen kleiner (z. B. 3 × 4 Threads) | Rust- und Kernel-Kompilat skalieren mit Kernen; 4 × 6 = 24 vCPU auf 16 Host-Threads ist überbucht: zwei parallele Dongle-Läufe brauchten 56/51 min statt 37 min allein | Vollbau 37 → ca. 25 min; inkrementell unverändert |
| 3 | P1 | **Höchstens 2 schwere Jobs gleichzeitig** auf dem Host (oder CPU-Gewichte/`cpuunits` so, dass ein Buildroot-Job Vorrang hat) | siehe 2: Überbuchung frisst den Gewinn | parallele Builds je ~15 min schneller |
| 4 | P1 | **Runner-Verfügbarkeit überwachen** (Dienst neu starten, Alarm, wenn ein Job > 5 min `queued` bleibt) | Lauf 48606367508 hing am 10.12. ab 18:37 über 40 min in der Warteschlange; ein automatischer Rückfall auf GitHub ist mit dem Workflow-Token nicht möglich | verhindert hängende Bauaufträge |
| 5 | P2 | **Öffentlich lesbarer Status-Endpunkt** des Dispatchers (z. B. `https://…/status.json` mit Anzahl freier Runner) | dann kann ein Mini-Job auf ubuntu-latest vor dem Bau entscheiden: eigene Runner frei → self-hosted, sonst GitHub. Ersetzt die Handvariable `CI_RUNNER_DONGLE` | automatischer Rückfall statt Hängen |
| 6 | P2 | **Docker-Basisimage `aaproxybr` (debian:bookworm-slim + Buildroot-Pakete) im Template vorhalten** oder eine LAN-Registry/Pull-Through-Cache bereitstellen | jede JIT-LXC startet mit leerem `/var/lib/docker`, das Image wird in jedem Lauf neu gebaut (1,2 min inkl. apt-Downloads) | inkrementeller Dongle-Lauf 3,9 → ca. 2,7 min (−30 %) |
| 7 | P2 | **Pakete im Template vorinstallieren:** `gh`, `git-lfs`, `bc`, `file`, `unzip` (Wrapper-Fehler „both -n and -o“ beheben), `build-essential` | `gh` wird heute in jedem Dongle-Lauf per apt nachinstalliert (Nummernvergabe/Release); Rest für direkte Bauten ohne Docker | ~10–30 s je Lauf, weniger Ausfallrisiko bei apt-Störungen |
| 8 | P2 | **QNX-/SD-/Blob-Abhängigkeiten im Template:** `dpkg --add-architecture i386` + `libc6:i386 libstdc++6:i386`, `clang-18 lld-18 llvm-18`, `bison flex gettext pkg-config` | build-sd, build-blobs, gst-qnx installieren das heute bei jedem Lauf; erst damit lohnt es, sie auf eigene Runner zu legen | je Lauf 30–60 s; build-sd 1,4 → < 1 min |
| 9 | P2 | **App-Bau: JDK 17 (Temurin), Gradle 8.9, Android-SDK (platforms/build-tools wie in `app/android`) im Template**, `GRADLE_USER_HOME` auf `/cache/gradle` | app-apk lädt heute JDK, Gradle und alle Abhängigkeiten bei jedem Lauf; GitHub hat sie vorinstalliert, eine leere JIT-LXC wäre langsamer | App 3,2 → ca. 1,5 min (Gradle-Cache warm) |
| 10 | P3 | **Persistenter Actions-Tool-Cache**: `RUNNER_TOOL_CACHE` auf `/cache/_tool` (je Repo) | `setup-java`/`setup-gradle` laden sonst bei jedem Lauf neu | 20–40 s je App-Lauf |
| 11 | P3 | **ESP-IDF** (Version wie in `firmware/vze-weact`) als Docker-Image vorhalten | fw-vze-weact baut mit idf.py; bleibt wegen `pull_request`-Auslöser für PRs ohnehin auf GitHub, nur push/dispatch könnte wechseln | ~1 min je Lauf |
| 12 | P3 | **apt-cacher-ng** (oder Debian-Mirror-Proxy) im LAN, in Template und Docker-Build eingetragen | alle apt-Installationen (Template-Lücken, Docker-Image) ziehen sonst jedes Mal aus dem Internet | 10–60 s je Lauf mit apt |
| 13 | P3 | **ZFS-Eigenschaften für `rpool/ci-cache`:** `atime=off`, `compression=lz4` (oder zstd), `sync=disabled` (Cache ist verlierbar), `recordsize=128K` belassen | Buildroot/ccache erzeugen Hunderttausende kleine Dateien; sync/atime kosten IO | einige % beim Vollbau |
| 14 | P3 | **Quota beobachten**: 100 GB reichen für dl (7 GB) + ccache (≤ 20 GB) + output je Variante (≈ 7 GB × dev/stabil/mainline/rt ≈ 30 GB); bei weiteren Varianten auf 150 GB | heute 15 GB belegt | kein Ausfall durch volle Quota |

## Policy, Hooks, Sicherheit (bleibt so, Bestätigung)

- `gh-runner-dispatch` erzeugt `/etc/gh-jit/policy` aus `PUBLIC_REPOS`: ACP, buildroot, wican-fw dürfen push,
  workflow_dispatch und PRs aus dem eigenen Repo; **Fork-PRs verboten** (Dienst + Container). So lassen.
- Job-Started-Hook `/usr/local/lib/gh-jit/job-started.sh` funktioniert. Wunsch: Ablehnungsgrund und
  Policy-Version im Joblog ausgeben (war hilfreich bei der Fehlersuche).
- `/cache` je Repo getrennt (gut: kein Cache-Übergriff zwischen öffentlichen und privaten Repos).
- Ein Job-Completed-Hook ist bei JIT nicht nötig (Container wird verworfen).

## Labels (Vorschlag)

| Label | Runner | Workflows |
|---|---|---|
| `self-hosted`, `buildroot` | 1 großer (10–12 Threads, 16 GiB) | build-dongle, build-dongle-mainline |
| `self-hosted`, `klein` | 2–3 kleine (4 Threads, 4–6 GiB) | build-sd, build-blobs, gst-qnx, app-apk (nach 8/9) |

Die Workflows lesen die Labels aus Repo-Variablen (`CI_RUNNER_DONGLE` usw.); nach dem Umbau stelle ich sie um.

## Nachtrag 11.12.2026 (nach Umstellung der kleinen Workflows)

Neue Funde für die Vorlage „klein“: (a) `LANG=C.UTF-8`/`LC_ALL=C.UTF-8` setzen (javac fällt sonst auf US-ASCII),
(b) `python3-setuptools` installieren (GLib 2.56 braucht `distutils`), (c) `python3-venv`/pipx bereitstellen oder
PEP-668-Sperre per `PIP_BREAK_SYSTEM_PACKAGES=1` aufheben, (d) Docker-Image `aaproxybr` ist per Image-Cache nach
`/cache/images` erledigt (Punkt 6, Wirkung 53 s → 5 s). Punkte 7 bis 9 sind in der Vorlage erfüllt (gh, i386, clang-18, JDK, Gradle, SDK).
Offen: Wartezeit bis Jobstart 0,5 bis 6 min bei mehreren gleichzeitigen Jobs (nur 4 JIT-Runner), Punkte 2/3/4/5.
