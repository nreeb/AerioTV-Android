<!-- Draft for the parent's bug form. Not logged. For open pull request 234, which has no issue. -->
**Title:** [Bug]: The player jumps back to an earlier channel when the playlist refresh finishes

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, M3U playlist from a made-up server

**Detailed Description**

**Steps to reproduce:**
1. Use a playlist that takes about 30 s to download. Open the app, so that it starts to refresh.
2. Open channel 3 full screen.
3. Change to channel 2 before the refresh is done.
4. Wait for the refresh to end.

**Expected behavior:** Channel 2 keeps playing.

**Actual behavior:** The player goes back to channel 3 by itself.

**Logs / screenshots:** What the test server saw on `main`:

```
12:06:43 list asked for
12:06:48 channel 3
12:06:57 channel 2
12:07:11 list sent
12:07:11 channel 3  <- by itself
```

**Cause:** The player remembers only the position in the list. When a new list arrives, it sets the position again from the channel it was opened on.

**Testing:** One run on `main`. With pull request 234, channel 2 stayed in 2 of 2 runs. Not tried on a real TV.

**Apple app:** I have not found this same fault there. Pull request 166 on the Apple side fixes related ones: a late recovery step that acts on the channel opened after it.

I opened pull request 234 for this before I knew that you want an issue first. It also held other changes, so I am closing it. A smaller version with only this fix is ready if you want it.
