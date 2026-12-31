# backsearch (issue 244): is a movie search still there after Back from a title

Real Chromecast HD, Android 14, 2026-12-31, 16:22 to 16:53 US Mountain. Builds from run 52963617431 (parent main da8ce45f, and the same with only the fix), scripts of
`ledger/tv-test-7`. A made-up Dispatcharr with 40 movies. Search for one movie, open it, press Back. Three rounds on each build, another movie each time.

| After Back | Parent | With the fix |
|---|---|---|
| The search and its result are still there | 0 of 3 | 3 of 3 |
| What is shown | All Movies, the remote on that movie | the result, the remote on that movie |

- **The fault of issue 244 happens on a real TV, 3 of 3, and is gone with the fix.** The same on a TV emulator the same day (run 52995071515), 3 of 3 and 0 of 3.
- Not tried: TV shows, and playing the movie before going back.
- No crash while starting. The owner's app updated itself during this run (Android names the app as its own installer); the test did not touch it. The test app was removed.
