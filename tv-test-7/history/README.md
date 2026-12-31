# history (issue 259): Catch-up History and Guide Days, and how much guide is stored

Real Chromecast HD, Android 14, 2026-12-31, 15:54 to 16:21 US Mountain. One run. Debuggable build from run 52963617431: parent main da8ce45f with only this change; the parent
has no such setting. Scripts of `ledger/tv-test-7`. A made-up Dispatcharr: 200 channels, 24 programs a day, 14 days back and ahead, catch-up on every other channel.

| Step | Past programs | To come | Database |
|---|---|---|---|
| As it comes, All | 67600 | 72200 | 58 MB |
| Catch-up History 3 Days | 14800 | 72400 | 34 MB |
| The app opened again | 14800 | 72400 | 34 MB |
| Guide Days 3 Days, saved | 14800 | 72400 | 34 MB |
| Catch-up History 14 Days, the app opened again | 14800 | 20000 | 15 MB |

- **Both settings work on a real TV, the same as on the emulators.** The past can be shorter without a shorter guide ahead. Guide Days gives its space back at the next start.
- With 14 Days chosen again, the older programs were not back when the count ended. The same as on the emulators.
- A first try the same afternoon stopped before anything was counted: the copy of the database was taken while the app was saving. The copy is now taken on the device first.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
