# back (issue 282): Back from a channel to the guide

Real Chromecast HD (1.4 GB memory), Android 14, 2026-12-31, 09:59 to 10:31 US Mountain, on the TV's own network. Builds from run 52963617431, scripts of `ledger/tv-test-7`.
A made-up Dispatcharr server with 300 channels, 400 movies and 6 shows. From the Back press until the guide has the focus, from the app's own log, 8 rounds each. 300 ms of each
time is the app's deliberate wait for a second Back.

| Middle of 8 (fastest to slowest) | Parent | With the fix |
|---|---|---|
| No other tab opened | 439 ms (427 to 745) | 439 ms (425 to 495) |
| Movies, TV Shows and Settings opened | 602 ms (588 to 889) | 432 ms (422 to 514) |

- **The fault of issue 282 happens on a real TV: 163 ms slower once the other tabs were opened. With the fix it is as quick as without them.** Every round with the fix is
  quicker than every round without it. The same as on the emulator (712 and 467 ms there).
- The first round is the slowest in each of the four rows.
- Movies still opens afterwards on both builds.
- Not tried: a large library, or the fork owner's Sony, where this took 1.2 to 2.0 s.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
