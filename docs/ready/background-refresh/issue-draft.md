<!-- Logged by the fork owner, 2026-12-25: https://github.com/jonzey231/AerioTV-Android/issues/250 -->
**Title:** [Bug]: Background playlist refresh never runs while the app is in memory, even with nothing playing

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Phone emulator, Android 14 (API 34). Also seen on a Pixel 8 emulator, Android 16.

**Detailed Description**

Once the app has been opened, the 6 hour background refresh is put off every time it comes due, until the
system closes the app. Nothing has to have been played.

**Steps to reproduce:**
1. Add an M3U playlist and open the app.
2. Press Home. Do not play anything.
3. Let the background refresh come due (I moved the clock on 6 hours and ran the due job, four times).

**Expected behavior:** The playlist refreshes in the background when nothing is playing.

**Actual behavior:** 0 of 4 refreshes ran. The same after watching a channel and closing the player. The next
time the app is opened it shows the old channel list for some seconds, then changes to the new one.

**Logs / screenshots:**
```
PlaylistRefreshWorker: Playback active; deferring background refresh   (4 times, 6 hours apart)
[REFRESH] resume: last refresh 24h21m > interval 360; refreshing
```

**Cause, as far as I can tell:** `PlaybackActivityTracker` counts the player when it is built, and it is built
with the first screen and kept, so `isPlaybackActive` stays true. Counting it only while it plays or buffers
gave 4 of 4 in both cases, and the refresh is still put off while a channel plays (4 of 4 put off).

**Testing:** Reproduced on a phone emulator. It is now being tested on a real TV (Chromecast HD) as well. I will add the result here.

**Apple app:** Not affected. It has no background playlist refresh, from reading its code.

I have a small fix with a test ready if you want it.
