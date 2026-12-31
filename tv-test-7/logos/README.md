# logos (issue 284): channel logos after their server was down

Real Chromecast HD, Android 14, 2026-12-31, 13:46 to 14:18 US Mountain. Debuggable builds from run 52963617431 (parent main da8ce45f, and the same with only the fix),
scripts of `ledger/tv-test-7`. A made-up M3U playlist. The logo server refuses while the guide opens and is then good again. Three rounds each, the same every time.

| Logos on screen | Parent | With the fix |
|---|---|---|
| Server good again for 100 s, guide left alone | no | yes |
| After Settings and back to Live TV | no | yes |
| After the app was started again | yes | yes |
| Logos asked for again in the 100 s | 0 | 7, all on screen |

- **The fault of issue 284 happens on a real TV, 3 of 3, and is gone with the fix, 0 of 3.** The same as on the emulator.
- With the fix each logo was asked for twice before the server was good again (14 and not 7): that is the first try again, after 15 s.
- The test logo is a pink picture. No crash while starting. The owner's app was the same before and after, and the test app was removed.
