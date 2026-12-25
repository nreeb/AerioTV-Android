<!-- Logged by the fork owner, 2026-12-25: https://github.com/jonzey231/AerioTV-Android/issues/247 -->
**Title:** [Bug]: The last button on a movie's page is empty on Android TV

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14 (API 34), 1920x1080, made-up Dispatcharr server.

**Detailed Description**

A partly watched movie can have five buttons: Resume, Play from Beginning, Version, Trailer and TMDB. They do not fit in
the width they are given, so the last one is drawn as an empty shape without an icon or words.

**Steps to reproduce:**
1. On a TV, open a movie that has two versions, a trailer and a TMDB number.
2. Play it for a minute and go back.
3. Open its page again.

**Expected behavior:** Every button shows what it does.

**Actual behavior:** The fifth button is empty. The remote can still go to it.

**Logs / screenshots:** `before.png`, and `after.png` with the fix.

**A possible fix:** Let the buttons use the full width of the page and go on to a second line. The text above keeps its
width.

**Testing:** Reproduced on an Android TV emulator, with a made-up server. It is now being tested on a real TV (Chromecast HD) as well. I will add the result here.

**Apple app:** Not affected, from reading its code. Its buttons keep their full width and run past the text beside them.

I have a fix ready if you want it.
