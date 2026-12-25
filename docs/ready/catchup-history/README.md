# Catch-up History, and what Guide Days needs

Issue 259. Two branches on the fork, the second on top of the first: `ready/catchup-history` (the setting) and
`ready/guide-days-size` (sizes beside Guide Days, and lowering it gives the space back). `change.patch` is both.

**Tested so far:** the parent's full unit tests on both branches, 0 failed.

**In the queue, 2026-12-25:** `history` in `.github/ledger/drive.py`, on a phone and a TV emulator, this build only: the parent has no such setting.
The made-up server has 200 channels, 24 programs a day each, 14 days back and ahead; every other channel has 14 days of catch-up.
It counts what is stored as the app comes (All), after 3 Days of Catch-up History, after a new start, after 3 Guide Days, and after going
back to 14 Days, with pictures of both pages.

**Read, not seen:** on a TV the choices are in the page and the line under the setting's name, "Past programs kept on this device. Older ones are
removed.", is not drawn there. The pictures will show it.
