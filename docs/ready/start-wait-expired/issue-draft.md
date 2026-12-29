<!-- Draft for the parent's bug form. The fork owner logs it. -->
**Title:** [Bug]: A channel's long start wait comes back after it has expired

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Phone emulator, Android 14, with a test playlist

**Detailed Description**

After a channel stalls, the app waits longer the next time it starts, up to 10 seconds. That is meant to expire after 30 minutes. It does, but the next stall brings the whole old wait back, even if that stall was short.

**Steps to reproduce:**

1. Watch a live channel whose feed goes silent for about 9 seconds, so that it stalls.
2. Leave it for more than 30 minutes.
3. Open the channel again. It starts quickly, as it should.
4. Let the feed go silent once more, for about 3 seconds.
5. Leave the channel and open it again.

**Expected behavior:** The wait fits the short stall that just happened.

**Actual behavior:** The app waits as long as it did for the old, long one.

**What I saw:** Three rounds, each on its own channel:

| | `main` | With my fix |
|---|---|---|
| Buffer the app waits for after the long silence | 5.1, 4.7, 4.7 s | 5.1, 4.8, 4.8 s |
| 40 minutes later | 1.2 s | 1.2 s |
| After the short silence | 5.1, 4.7, 4.7 s | 2.9, 2.7, 2.9 s |
| Time until the video moves, on the start after that | 3.3, 2.9, 3.0 s | 2.1, 2.5, 1.9 s |

**Cause:** Starting a channel ignores a learned value older than `HOLDBACK_LEARNED_TTL_MS`. `learnStartBuffer` does not look at the age. It keeps the old value if it is larger than the new one, and saves it as new.

**The fix:** One statement in `learnStartBuffer`: an expired value counts as 0.

**Not tried:** a real device.

**Apple app:** Not needed there. From the code, it forgets an expired value.

I have the change ready if you want it.
