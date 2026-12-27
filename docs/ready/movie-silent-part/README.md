# A movie frozen on a server that goes silent (issue 256)

Branch `ready/movie-silent-part`, cut from parent main 75b8ca52; `fix.patch` is its diff.
Seen once on parent main before, 2026-12: frozen for more than two minutes; with the fix it went on after 15.5 s in 2 of 2 runs (`ledger-evidence`, `pr-227`).
Check: `silentpart` in `.github/ledger/drive.py`. A movie whose server accepts requests for second 60 to 75 and never answers them.

**TV emulator, Android 14, 2026-12-27** (run 52131684128, 3 rounds each; `before.txt`, `after.txt`):

| | Parent main | With the fix |
|---|---|---|
| Frozen at 1:00 | in 3 of 3 | in 3 of 3 |
| Then | "Playback Problem" after 106 to 107 s; still there at 230 s, and every new try asked for the same spot | goes on after 15.8 to 16.1 s |
| Part of the movie skipped | none, it never got past it | about 30 s |

Text to post: `comment-256.md`. Not tried: a real TV with the fix, a real server that does this. Next: the Chromecast.
