<!-- Logged by the fork owner, 2026-12-25: https://github.com/jonzey231/AerioTV-Android/issues/246 -->
**Title:** [Bug]: A channel number above 9999 cannot be typed on the TV remote

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14 (API 34), M3U playlist.

**Detailed Description**

Typing a channel number stops at 4 digits and drops the rest, so a five digit channel cannot be reached. If a
channel has the first four digits as its number, that one plays instead.

**Steps to reproduce:**
1. Use a playlist with a channel 1241 and a channel 12417.
2. In the guide or in the player, type 12417 on the remote.
3. Press OK.

**Expected behavior:** Channel 12417 plays.

**Actual behavior:** The screen shows 1241 and channel 1241 plays, 5 of 5 times (3 in the guide, 2 in the player).

**Logs / screenshots:** screenshot `before-typed-12417.png`, taken after all five digits.

**A possible fix:** raise `MAX_DIGITS` in `ChannelNumberEntry.kt` from 4 to 6. With that channel 12417 played 5 of 5
times, and 1241 still worked.

**Testing:** Reproduced on an Android TV emulator. It is now being tested on a real TV (Chromecast HD) as well. I will add the result here.

**Apple app:** It stops at 4 digits too, from reading its code, but drops the first one, so 12417 becomes 2417. I will fix it there as well.

I have a fix with a test ready if you want it.
