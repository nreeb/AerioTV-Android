<!-- Draft for the parent's bug form. Not logged. The fork owner decides when. -->
**Title:** [Bug]: A TV show opens on season 1 when a later season is being watched

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14 (API 34), Dispatcharr playlist (test server).

**Detailed Description**

The show page always lists the episodes of season 1, although its Play button names the right episode of a later
season. You have to pick the season by hand each time.

**Steps to reproduce:**
1. Open a show with several seasons and pick Season 2.
2. Long press its first episode and choose Mark as Watched.
3. Go back and open the show again, or restart the app and open it.

**Expected behavior:** The page opens on Season 2.

**Actual behavior:** The button says Play S2 E2, but Season 1 is shown. 12 of 12 times, 4 of them after a restart.

**Logs / screenshots:** screenshot `before-opened.png`.

**A possible fix:** the page picks the season before the watch history has arrived. If the season follows the history
until one is picked by hand, it opened on Season 2, 12 of 12 times.

I have it ready with a test if you want it. Not tried on a real TV or a phone.
