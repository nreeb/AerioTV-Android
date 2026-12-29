<!-- Draft for the parent's bug form. The fork owner logs it. Shown in a test only, not by steps in the app. -->
**Title:** [Bug]: Saved TMDB posters can be missing until the app is restarted

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Found in the code and shown with a unit test. The same log line came up once on a Sony TV with Android 9, on my own build

**Detailed Description**

**Steps to reproduce:** I don't have steps in the app that do it every time. It needs a TMDB key, artwork saved from an earlier run, and a movie or show library that is published again in the first seconds after launch, while the saved artwork is still being read.

**Expected behavior:** The posters saved earlier are there.

**Actual behavior:** The app takes the interrupted read for a finished one, with nothing in it. The saved posters stay away until the next launch, and the app looks the titles up at TMDB again.

**Cause:** `TmdbArtCache.enrich` cancels the pass before it. If that pass was inside `loadIfNeeded`, `runCatching` also catches the cancellation, logs "load failed" and goes on to `loaded = true`. The next pass sees `loaded` and does not read.

**What I saw:** A test that cancels the first read and then asks again:

| | `main` | With my fix |
|---|---|---|
| Times the saved artwork was read | 1 | 2 |
| The saved poster is there afterwards | no | yes |

**The fix:** Two lines. A cancellation is passed on, so the next pass reads the artwork.

**Not tried:** the app itself with the fix, on any device.

**Apple app:** Not needed there. From the code, it reads its file in one go.

I have the change ready if you want it.
