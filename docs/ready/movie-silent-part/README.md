# A movie frozen on a server that goes silent (issue 256)

Branch `ready/movie-silent-part`, cut from parent main 75b8ca52; `fix.patch` is its diff.
Seen once on parent main before, 2026-12: frozen for more than two minutes; with the fix it went on after 15.5 s in 2 of 2 runs (`ledger-evidence`, `pr-227`).
More runs, by script: `silentpart` in `.github/ledger/drive.py`, on the TV emulator first and then on a Chromecast. Results come here.
