<!-- Draft for the parent's bug form of the APPLE app. Not logged. -->
**Title:** [Bug]: Continue Watching on the Apple TV Top Shelf fills up with one series, and with titles that were never watched

**App Version:** 1.8.45 (main at 0b82d855)

**Device / Environment:** Apple TV 4K simulator, Xcode 26.6, made-up shows

**Detailed Description**

**Steps to reproduce:**
1. Watch part of episode 1 of a series, then part of episode 2, then part of episode 3.
2. Press Play on an episode of another series and leave before anything has played.
3. Look at Continue Watching on the Top Shelf.

**Expected behavior:** One card for the series, at the episode I watched last. No card for the title I never watched.

**Actual behavior:** A card for each of the three episodes, and one for the title at position 0. There is room for ten cards, so one series can push the others out.

I ran it 3 times on each version, with the same result each time:

| Cards on the Top Shelf | `main` | With my change |
|---|---|---|
| Part of episodes 1, 2 and 3 of one series watched | **3** | 1, episode 3 |
| Episode 1 of a second series finished | its episode 2 is added | the same |
| Play pressed on a third series, nothing watched | **a card is added** | no card |
| Part of a movie watched | the movie is added | the same |
| Total at the end | **6** | 3 |

**Testing:** I saved the progress with the app's own code, as the player does, and read the list the app hands to the Top Shelf. Not tried: playing real videos, or looking at the home screen of a real Apple TV.

**Android app:** Its Watch Next row has the same rule as my change in the version I have ready for issue 182 there.

I have this ready with tests if you want it.
