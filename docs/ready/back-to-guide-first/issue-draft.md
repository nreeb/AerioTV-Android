<!-- Draft for the parent's bug form. The fork owner logs it. -->
**Title:** [Bug]: Back from a channel to the guide gets slower once other tabs have been opened

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 16, 3 GB memory, with a test server and 300 channels

**Detailed Description**

After I have opened Movies, TV Shows and Settings once, going back from a channel to the guide takes longer than before I opened them.

**Steps to reproduce:**

1. Start the app and open Movies, TV Shows and Settings once.
2. Go to Live TV and open a channel.
3. Press Back, and wait until the guide takes the buttons.

**Expected behavior:** The guide is as quick as when no other tab was opened.

**Actual behavior:** It is slower, because the other tabs are built again first.

**What I measured:** From the Back press until the guide has the focus, taken from the app's own log, middle of 8 rounds (fastest to slowest). 300 ms of each time is the deliberate wait for a second Back press.

| | `main` | With my fix |
|---|---|---|
| No other tab opened | 551 ms (505 to 593) | 541 ms (512 to 585) |
| Movies, TV Shows and Settings opened | 712 ms (641 to 789) | 467 ms (445 to 492) |

**Cause:** Opening a channel takes down the main screen. On Back, `MainScaffold` builds the guide and every other tab that was opened before, all at once.

**The fix:** Only the tab on screen is built at once. The others follow one at a time after the remote has been quiet for 2 seconds, or at once when one is opened.

**Not tried:** the timing on a real device.

**Apple app:** Not checked.

I have the change ready, with tests, if you want it.
