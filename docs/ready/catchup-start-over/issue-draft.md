**Title:** [Feature]: Play a catch-up program from the beginning after watching part of it

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, Dispatcharr playlist from a made-up server

**Detailed Description**

**Problem / use case:** When I have watched part of a catch-up program, Watch always goes back to where I stopped. That is usually what I want. But if someone else wants to see it, or I want to start again, the only way is to rewind all the way.

**Proposed solution:** When a program has a saved position, add "Play from Beginning" under Watch in the guide and list menus. Movies and recordings already use those words. Watch stays as it is.

I watched a program for 100 seconds, closed it and opened its menu again, once on each build:

| | `main` | With my change |
|---|---|---|
| Menu | Watch | Watch, Play from Beginning |
| Watch goes to | 118 s | 111 s |
| Play from Beginning goes to | not there | 0 s |

**Alternatives considered:** Asking "Resume or start over?" at every Watch. That adds a step each time.

**Additional context:** I have this ready with tests if you want it. I tried it on the TV emulator only, not on a phone.

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/c476363aa2/docs/ready/catchup-start-over/before.png)

With my change:

![with my change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/c476363aa2/docs/ready/catchup-start-over/after.png)

**Apple app:** From reading its code, it resumes the same way and has no such button.
