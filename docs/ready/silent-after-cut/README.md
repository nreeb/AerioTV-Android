# A channel that is cut off waits 50 s on a silent connection (bug 25)

Not logged, no fix yet. Being reproduced on parent main 75b8ca52 on the TV emulator: `cutoff` in `.github/ledger/drive.py`.
A channel plays, the made-up server cuts it off, the next connection stays silent and the one after it has video at once.
Seen once on a real TV, on the fork's build: 50.9 s on a connection that sent nothing.
