In a catch-up program, skipping ahead to a place the server can't play leaves the player at "Loading..." for good. There is no message, and nothing tries again. The same happens without a skip, when the program reaches the end of the part that is loaded and the next part is refused.

**Steps to reproduce:**

1. Play a program from the past on a channel with catch-up.
2. Skip ahead to a place the server has no recording for, or where it answers with an error.

**Expected behavior:** The message the app already has for this: "Not Available in the Archive".

**Actual behavior:** "Loading..." stays on the screen. I waited more than a minute each time.

**What I saw:** A program of 30 minutes, on a test server that plays the first 2 minutes and then answers as below. Two rounds of each, and one with error 502:

| The server | `main` | With my fix |
|---|---|---|
| Says "not found" (404) after a skip | Stuck at "Loading...", 2 of 2 | "Not Available in the Archive", 2 of 2 |
| Sends nothing after a skip | Stuck at "Loading...", 2 of 2 | "Not Available in the Archive", 2 of 2 |
| Says "not found" for the next part, without skipping onto it | Stuck at "Loading...", 2 of 2 | "Not Available in the Archive", 2 of 2 |
| Says error 502 after a skip | Stuck at "Loading...", 1 of 1 | "Reconnecting...", then "Server Busy", 1 of 1 |

With the fix, a skip to a place the server does have still plays on from there (1 of 1).

`main`, more than a minute after the skip:

![main](https://raw.githubusercontent.com/nreeb/AerioTV/926bdb1c6b3fb8e9b2cde10d98985a5527513334/evidence-catchup_skip/53168422500/tvOS-parent1-skip-404-5-after-66s.png)

With my fix:

![with my fix](https://raw.githubusercontent.com/nreeb/AerioTV/926bdb1c6b3fb8e9b2cde10d98985a5527513334/evidence-catchup_skip/53168422500/tvOS-fix1-skip-404-5-after-66s.png)

**Cause:** In `startCatchup`, a stream that fails counts as one that already played when the position is above zero. A skip sets the position to its target before anything has arrived, so the failure is never reported. A stream that ends without sending anything is not reported either.

**The fix:** Only a part that really had something to play counts as played. Everything else goes to the error handling that is already there. It never opened more than one connection at a time.

**Android app:** Not needed. From reading the code, it shows a failure message with Retry there.

Not tried: leaving the program and coming back to it, an iPhone, a real Apple TV, or a real provider.

I have the fix ready with a test if you want it: https://github.com/nreeb/AerioTV/tree/ready/catchup-skip-error
