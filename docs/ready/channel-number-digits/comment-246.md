<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/246 -->
I tested this on a real TV as well: a Chromecast HD with Android 14, `main` at 75b8ca52 against a build with the fix, made-up test servers.

| | `main` | With the fix |
|---|---|---|
| 12417 typed on the remote, in the guide and in the player | **plays 1241**, 6 of 6 | plays 12417, 6 of 6 |

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-4/b-parent-guide-typed-12417.png)

With the fix:

![with the fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-4/b-fixes-guide-typed-12417.png)

The build with the fix also has my fixes for the other bugs I reported on 25 December.

Not tried: a real server, or numbers with a decimal point.
