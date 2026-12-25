<!-- Logged by the fork owner, 2026-12-25: https://github.com/jonzey231/AerioTV-Android/issues/255 -->
**Title:** [Bug]: The remote waits 100 ms before it reaches the player's controls

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Chromecast HD, Android 14, made-up live channel.

**Detailed Description**

When the player's controls show or hide, focus moves only after a fixed 100 ms wait, on any device.

**Steps to reproduce:**
1. Play a live channel on a TV.
2. Press OK, then let the controls hide by themselves.
3. Time from the controls showing or hiding until the focus has moved. I added one log line for that.

**Expected behavior:** Focus moves as soon as the button is there.

**Actual behavior:** 101.5 ms when the controls show and 101 ms when they hide (middle of 20 each).

**A possible fix:** Ask for focus on the first frame the target exists, and try again for up to 12 frames. That took 7 ms
and 14 ms on the same device, and the screenshot shows focus on Pause as before.

**Testing:** Measured on a real TV, a Chromecast HD. The emulator is too slow to show it.

**Apple app:** I will check it for the same wait and fix it there as well if it has one.

It is a small delay, and I did not test whether it is noticeable. I have a fix ready if you want it.
