<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/248 -->
I tested the iPhone app too. It has the same fault, and I have a fix ready for it.

iPhone 18 Pro Max simulator, Xcode 27.3, `main` of the Apple app at 0b82d855 against the same code with the fix. A made-up show has three seasons, and season 2 episode 1 is marked as watched. I installed each version four times, and opened the show three times after each install.

| | `main` | With the fix |
|---|---|---|
| First opening after a start | **Season 1**, 4 of 4 | Season 2, 4 of 4 |
| Opened again | **Season 1**, 8 of 8 | Season 2, 8 of 8 |

`main`:

<img src="https://raw.githubusercontent.com/nreeb/AerioTV/f057c50273eba42638af7ff189272f376e512bb1/evidence-show_season/52009245649/iOS-parent-round1.png" width="300" alt="main, Season 1 is selected">

With the fix:

<img src="https://raw.githubusercontent.com/nreeb/AerioTV/f057c50273eba42638af7ff189272f376e512bb1/evidence-show_season/52009245649/iOS-fix-round1.png" width="300" alt="with the fix, Season 2 is selected">

The show was opened by test code and not by a finger, and the episode was marked as watched, not played.

Not tried: a real iPhone, an iPad, Apple TV, and a real server. From reading its code, Apple TV should not have this.
