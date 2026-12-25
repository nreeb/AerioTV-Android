<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/248 -->
I tested this on a real TV as well: a Chromecast HD with Android 14, `main` at 75b8ca52 against a build with the fix, made-up test servers.

| | `main` | With the fix |
|---|---|---|
| Season shown when the show is opened again | **Season 1**, with "Play S2 E2" above it, 5 of 5 | Season 2, 5 of 5 |

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-4/a3-parent-opened-1.png)

With the fix:

![with the fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-4/a3-fixes-opened-1.png)

The build with the fix also has my fixes for the other bugs I reported on 25 December.

The episode was marked as watched from its menu, not played. Not tried: a real server.
