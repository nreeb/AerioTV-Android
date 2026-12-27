<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/249 -->
I tested the Apple TV app too. It has a similar fault, and I have a fix ready for it.

Apple TV 4K simulator, Xcode 26.6, `main` of the Apple app at 0b82d855 against the same code with the fix. A made-up show with 3 seasons of 10 episodes. One press of Up or Down on the remote, and the app started again for every press.

| Season being shown | Press | `main` lands on | With the fix |
|---|---|---|---|
| 1 | Up from episode 1 | **Season 2**, 3 of 3 | Season 1, 3 of 3 |
| 1 | Up from episodes 2 to 5 | **Season 3**, 11 of 11 | Season 1, 11 of 11 |
| 1 | Down from Play | Season 1, 3 of 3 | Season 1, 3 of 3 |
| 1 | Down from Trailer | **Season 2**, 2 of 2 | Season 1, 2 of 2 |
| 1 | Down from TMDB | **Season 3**, 2 of 2 | Season 1, 2 of 2 |
| 3 | Down from Play | **Season 1**, 3 of 3 | Season 3, 3 of 3 |
| 3 | Up from episode 1 | **Season 2**, 3 of 3 | Season 3, 3 of 3 |
| 3 | Up from episodes 2 and 3 | Season 3, 6 of 6 | Season 3, 6 of 6 |

In all, the season being shown was reached 9 of 33 times on `main` and 33 of 33 with the fix. Unlike on Android, Up from episode 1 does not skip the seasons.

`main`, Season 1 shown, after Up from episode 1:

![main lands on Season 2](https://raw.githubusercontent.com/nreeb/AerioTV/b5cbd562d34cef24ed9b1f3a25bdebfd0281eff5/evidence-show_rows/52138300297/tvOS-parent-round1-season1-Up-1.png)

With the fix:

![with the fix, Season 1](https://raw.githubusercontent.com/nreeb/AerioTV/b5cbd562d34cef24ed9b1f3a25bdebfd0281eff5/evidence-show_rows/52138300297/tvOS-fix-round1-season1-Up-1.png)

The presses were sent by Xcode's remote and not by hand. On 3 of 36 starts of each version the app did not open and only the background of the Home Screen was there, so those presses are missing. I did not look into why. To build with Xcode 26 I split one long expression on the main screen in both versions; it does not change what the app does.

Not tried: a real Apple TV, a show with more seasons than fit on the screen, a real server.
