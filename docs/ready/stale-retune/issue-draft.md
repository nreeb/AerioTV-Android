<!-- Draft for the parent's bug form. Not logged. -->
**Title:** [Bug]: A closed channel starts again by itself and keeps its stream open

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, made-up Dispatcharr server

**Detailed Description**

**Steps to reproduce:**
1. Pick a channel while Dispatcharr answers 429 and asks the app to wait 45 seconds. The app shows "Trying again in 45 seconds."
2. Before that is over, press Back, then hold Right to close the small player.
3. Wait on the guide until the 45 seconds are over.

**Expected behavior:** The channel stays closed.

**Actual behavior:** The app asks for the channel again and takes its stream, with no player on screen. The server counts that as somebody watching, so it can use up a connection.

| | `main` | With my fix |
|---|---|---|
| Closed channel was asked for again | 3 of 3 | 0 of 3 |
| Its stream was still open 44 seconds later | 3 of 3 | 0 of 3 |

I stopped watching after those 44 seconds, so I don't know how long it stays open.

**Cause:** Closing the player does not cancel the waiting retry.

**Logs / screenshots:**

The countdown on `main`:

![The countdown](https://raw.githubusercontent.com/nreeb/AerioTV-Android/29c4318c/docs/ready/stale-retune/before-1-counting.png)

`main` while the stream is open, with no player on screen:

![Only the guide is on screen](https://raw.githubusercontent.com/nreeb/AerioTV-Android/29c4318c/docs/ready/stale-retune/before-4-stream-open.png)

**Not tried:** a phone, a real TV, a real server, or picking another channel during the countdown.

**Apple app:** From reading the code, it has a related fault: a late step of the search for a working stream can act on the channel opened after it. I have not run that yet.

I have a fix ready with tests if you want it.
