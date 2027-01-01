# Saving the guide takes minutes (issue 241)

Android: `ready/guide-save-plan`, one line in one query, logged as issue 241. `fix.patch` is the same change, used for the ledger's builds. No unit test: the parent has no test
library for the database. EnhancedMain reaches the same with an index instead (see the ledger, "ready branches").

| Device | Parent, refresh | With the fix |
|---|---|---|
| Phone emulator, 2026-12-23 | 14.5 and 15.3 s | 3.2 and 3.3 s |
| TV emulator, 2026-12-31 | 140 to 209 s | 15.7 to 19.6 s |
| **Chromecast HD, 2027-01-01** (4 refreshes) | 511 to 534 s | 29 to 32 s |

Evidence: `tv-test-7/guidesave` on `ledger-evidence`. Comment to post: `comment-241-tv.md`.

**Not tried:** a real server's guide, and how the app feels to use during a save.
