<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/247 -->
I tested this on a real TV as well: a Chromecast HD with Android 14, `main` at 75b8ca52 against a build with the fix, made-up test servers.

| | `main` | With the fix |
|---|---|---|
| Fifth button on a partly watched movie | **empty**, 4 of 4 | "TMDB", 4 of 4 |

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-4/a1-parent-fifth.png)

With the fix:

![with the fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-4/a1-fixes-fifth.png)

The build with the fix also has my fixes for the other bugs I reported on 25 December.

Not tried: a real server, or larger text.
