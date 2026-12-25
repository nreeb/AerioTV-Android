<!-- Draft for the parent's bug form. Not logged. For open pull request 227, which has no issue. -->
**Title:** [Bug]: A movie stays frozen when the server goes silent on part of it

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, Xtream playlist from a made-up server. First seen on a Chromecast HD.

**Detailed Description**

**Steps to reproduce:**
1. Use a server that accepts requests for a movie but sends nothing for one stretch, here 60 to 75 s into it.
2. Play the movie and wait.

**Expected behavior:** The app tries again soon, or moves past the part that does not load.

**Actual behavior:** The picture freezes at 1:00. Each request waits 30 s and is then sent again for the same spot. After 1 minute 43 seconds the app shows "Playback Problem" and then tries the same spot again. Only skipping ahead by hand gets past it.

**Logs / screenshots:** `main`, more than two minutes after the freeze:

![Playback Problem](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/pr-227/before-196s.png)

**Testing:** One run on `main`. With pull request 227 playback went on after 15.5 s in 2 of 2 runs. The pause stays, and up to a minute can be skipped. Not tried with a real server that does this.

**Apple app:** Not affected in the same way, from reading its code: it stops the player before each jump. You declined Apple pull request 159 because this was not reported there, and I am not asking for it again.

I opened pull request 227 for this before I knew that you want an issue first. I am closing it for now, and can open it again if you want the fix.
