I tried this on a real Chromecast HD, Android 14, on top of `main` at 75b8ca52. It works with the remote:

| Step | What happened |
|---|---|
| Hold OK on Season 1 of a show with three seasons | "Mark Season 1 as Watched" and Cancel |
| Mark it | check marks on its episodes, Play goes from S1 E1 to S2 E1 |
| Close and open the app | still marked |
| Mark it as unwatched | asks "Clear all Season 1 progress?" first, with the remote on Cancel |
| Cancel, then the same again with Mark as Unwatched | nothing changes, then the check marks are gone |
| A show with one season | the same choice is in the menu of an episode |

![The menu](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d351963eeb86823345ab58b6ca8e66c3484f96fc/tv-test-6/season/after-season-2-menu.png)

![Marked](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d351963eeb86823345ab58b6ca8e66c3484f96fc/tv-test-6/season/after-season-3-marked.png)

After the restart the page opened on season 1 while Play said S2 E1. That is #248, which this change does not touch.

One run, with made-up shows.
