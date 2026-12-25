<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/252 -->
I tested this on a real TV as well: a Chromecast HD with Android 14, `main` at 75b8ca52 against a build with the fix, made-up test servers.

| | `main` | With the fix |
|---|---|---|
| Channels without a guide | **four-hour blocks named after the channel** | empty row with the channel's name |

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-4/e-parent-guide-2.png)

With the fix:

![with the fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-4/e-fixes-guide-2.png)

The build with the fix also has my fixes for the other bugs I reported on 25 December.

This shows the screen only. What is stored was not counted on the TV; the numbers in the report are from the emulator. Not tried: a real server.
