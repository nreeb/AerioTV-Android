<!-- Logged by the fork owner, 2026-12-25: https://github.com/jonzey231/AerioTV-Android/issues/249 -->
**Title:** [Bug]: On a TV show page, Up from an episode lands on the wrong season or skips the seasons

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14 (API 34), Dispatcharr playlist.

**Detailed Description**

With the TV remote, Up from an episode does not go to the season being shown. From the first episode it skips the
season row and lands on Play. From the others it lands on the last season on screen.

**Steps to reproduce:**
1. Open a show with three seasons, with Season 1 being shown.
2. Go down to the third episode and press Up.
3. Go down to the first episode and press Up.

**Expected behavior:** Both land on Season 1.

**Actual behavior:** Step 2 lands on Season 3 and step 3 on Play. Out of 15 presses of Up from an episode none
reached Season 1. Down from Trailer and TMDB lands on Season 2 and Season 3.

**Logs / screenshots:** screenshots `before-up-from-episode-1.png` and `before-up-from-episode-3.png`.

**A possible fix:** name the row above and below for the remote, so Up and Down go to the season being shown. With
that all 24 presses reached Season 1.

**Testing:** Reproduced on an Android TV emulator. It is now being tested on a real TV (Chromecast HD) as well. I will add the result here.

**Apple app:** I will check the Apple TV app for the same and fix it there as well.

I have a fix ready if you want it.
