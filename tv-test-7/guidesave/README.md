# guidesave (issue 241): how long does it take to save the guide

Real Chromecast HD, Android 14, 2027-01-01, 08:13 to 09:32 US Mountain. Builds from run 52963617431 (parent main da8ce45f, and the same with only this change; the normal
builds, not the debuggable ones), scripts of `ledger/tv-test-7`. A made-up M3U playlist of 7,894 channels with a guide of 63,152 programs, its program times lined up in
groups of three channels. The guide is stored once and then again four times with the Refresh button. The times are the app's own, from its `[EPG] cache save` line.

| Save | Parent | With the change |
|---|---|---|
| First guide | 300.1 s | 31.5 s |
| Refresh 1 | 534.0 s | 30.4 s |
| Refresh 2 | 521.6 s | 32.2 s |
| Refresh 3 | 514.3 s | 28.9 s |
| Refresh 4 | 511.1 s | 29.6 s |

- **On this TV a refresh takes about 9 minutes to save on the parent and about 30 seconds with the change, 17 times less.** The emulator gave 140 to 209 s against 16 to 20 s.
- A run stopped the day before for another reason had 278.6 s for the parent's first guide.
- During the parent's first refresh the app used about one processor core (97% in `top`, one look). Not measured with the change.
- Not tried: a real server's guide, and how the app feels to use during a save.
- No crash while starting. The owner's app was the same before and after.
