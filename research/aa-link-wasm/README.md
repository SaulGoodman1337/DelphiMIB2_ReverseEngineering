# mib2link: WASM-Hook für aa-proxy-rs (Dongle)

Binaries in `binaries/` (SHA256SUMS dort):
- `mib2link.wasm`: erste Fassung (72216 B)
- `mib2link-0.2.wasm`: Fassung 0.2 (76982 B), im Altrepo als `release/aa-link/mib2link.wasm` abgelegt

Quellen: `dongle-hook/` (Rust, Welt `packet-hook` in `wit/world.wit`), Host-Test: `hosttest/`. Bauen:
`rustup target add wasm32-wasip2 && cargo build --release --target wasm32-wasip2` in `dongle-hook/`.
Beschreibung des Weges App → Dongle → Radio: `README-aa-link-DE.md` und `docs/android-auto/aa-link-app-radio.md`.
Hinweis: Welche Quellfassung genau zu welchem Binary gehört, ist hier nicht per Hash belegt (die Binaries wurden nicht neu aus diesen Quellen gebaut).
