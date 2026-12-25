<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/249 -->
I tested this on a real TV as well: a Chromecast HD with Android 14, `main` at 75b8ca52 against a build with the fix, made-up test servers.

| | `main` | With the fix |
|---|---|---|
| One press reaches the season being shown | **0 of 12** | 12 of 12 |

With Season 1 shown, on `main`, 3 of 3 times each: Up from episode 1 goes to Play, Up from episode 3 to Season 3, Down from Trailer to Season 2 and Down from TMDB to Season 3.

Down from Trailer on `main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-4/a2-parent-down-from-trailer.png)

With the fix:

![with the fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-4/a2-fixes-down-from-trailer.png)

The build with the fix also has my fixes for the other bugs I reported on 25 December.

Not tried: a show with more seasons than fit on the screen.
