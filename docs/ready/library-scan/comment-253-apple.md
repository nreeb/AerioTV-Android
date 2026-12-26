<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/253 -->
I tested the Apple app too. It has the same fault, but the wait is much shorter there. I have a fix with tests ready for it.

iPhone simulator (iOS), Xcode 27.3, `main` of the Apple app at 0b82d855 against the same code with the fix. This is the time from picking Group 03 until the grid holds its movies, 10 tries each, with the builds taking turns:

| Movies, sort | Picked | `main` | With the fix |
|---|---|---|---|
| 345,600, title | by itself | 1.02 s | 0.96 s |
| 345,600, title | just after All | **1.66 s** (1.14 to 2.24) | 0.96 s (0.78 to 3.43) |
| 345,600, newest year | by itself | 0.42 s | 0.50 s |
| 345,600, newest year | just after All | **0.92 s** (0.77 to 1.21) | 0.43 s (0.41 to 0.77) |
| 133,200, title | just after All | **0.62 s** (0.48 to 1.00) | 0.41 s (0.32 to 0.53) |
| 133,200, newest year | just after All | **0.38 s** (0.29 to 0.49) | 0.22 s (0.19 to 0.30) |

These are middle values, with the lowest and highest in brackets. "Just after All" means 0.1 s after All was picked. With the fix, a group opens about as fast as it does by itself. The 3.43 s was the first such pick after the app opened.

The movies are made up: copies of 3,600 that the app loaded itself, put into its own database. The picks were made by test code and not by a finger.

Not tried: Apple TV, a real iPhone, and a real server. A real device may be slower than a simulator on a Mac.
