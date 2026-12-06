# QNX Software Development Platform 6.5.0 (DVD-ISO), geteilt

Original: `qnxsdp-6.5.0-201007091524-dvd.iso`
GrÃ¶ÃŸe: 3839135744 Bytes
SHA256: `030b3e69f136adab9ca1c6deaa645c28d2b3cd347ea37e12f803055b9dfa3081`
Teile: 92 StÃ¼ck zu je 41943040 Bytes (40 MiB; der letzte ist kleiner), `.part000` bis `.part091`

Wird gebraucht als QNX-6.5-Toolchain (qcc/ARM) fÃ¼r eigene MIB2-Binaries (MIB2 Delphi, QNX 6.5).

## Zusammensetzen

Linux/macOS/Git Bash:

```sh
cat qnxsdp-6.5.0-201007091524-dvd.iso.part* > qnxsdp-6.5.0-201007091524-dvd.iso
sha256sum -c SHA256SUMS --ignore-missing
```

Windows (cmd):

```bat
copy /b qnxsdp-6.5.0-201007091524-dvd.iso.part000+qnxsdp-6.5.0-201007091524-dvd.iso.part001+...+qnxsdp-6.5.0-201007091524-dvd.iso.part091 qnxsdp-6.5.0-201007091524-dvd.iso
```

PowerShell:

```powershell
$o=[IO.File]::Create('qnxsdp-6.5.0-201007091524-dvd.iso'); Get-ChildItem 'qnxsdp-6.5.0-201007091524-dvd.iso.part*' | Sort-Object Name | % { $b=[IO.File]::ReadAllBytes($_.FullName); $o.Write($b,0,$b.Length) }; $o.Close()
(Get-FileHash qnxsdp-6.5.0-201007091524-dvd.iso -Algorithm SHA256).Hash
```

Der Hash muss `030b3e69f136adab9ca1c6deaa645c28d2b3cd347ea37e12f803055b9dfa3081` sein.
