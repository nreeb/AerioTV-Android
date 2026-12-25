<!-- Logged by the fork owner, 2026-12-25: https://github.com/jonzey231/AerioTV-Android/issues/248 -->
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

**Testing:** Reproduced on an Android TV emulator. It is now being tested on a real TV (Chromecast HD) as well. I will add the result here.

**Apple app:** From reading its code, the iPhone app always starts on the first season, and the Apple TV app should be right. I will fix the iPhone app as well.

I have a fix with a test ready if you want it.
